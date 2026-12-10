import {test} from 'node:test';
import assert from 'node:assert/strict';
import {genPower} from '../src/games/power/generator.js';
import power from '../src/games/power/index.js';
import en from '../src/i18n/en.js';
import ar from '../src/i18n/ar.js';

const modPow=(b,e,m)=>{let r=1n,x=BigInt(b)%BigInt(m),p=BigInt(e);while(p>0n){if(p&1n)r=(r*x)%BigInt(m);x=(x*x)%BigInt(m);p>>=1n}return Number(r)};
const levels=[1,2,3,3.5,4,5,6,7,8,9,10,11,12,13,14];
const interp=(str,vars)=>vars?str.replace(/\{(\w+)\}/g,(_,k)=>vars[k]!==undefined?String(vars[k]):`{${k}}`):str;

function verifyExprAndOracle(q,sk){
  const e=q.exprHtml;
  let m;
  if(q.check.type==='div'){
    m=e.match(/^÷ (\d+)$/);
    assert.ok(m,`bad div expr @${sk}: ${e}`);
    assert.equal(Number(m[1]),q.check.divisor);
    const ansNum=Number(q.answer);
    assert.equal(ansNum%q.check.divisor,0);
    for(const o of q.options){
      if(o!==q.answer)assert.notEqual(Number(o)%q.check.divisor,0,`distractor ${o} divisible by ${q.check.divisor}`);
    }
    return 'div';
  }
  if(q.check.type==='modpow'){
    m=e.match(/^(\d+)<sup>(\d+)<\/sup>$/);
    assert.ok(m,`bad modpow expr @${sk}: ${e}`);
    const b=Number(m[1]),exp=Number(m[2]);
    assert.equal(b,q.check.base);
    assert.equal(exp,q.check.exp);
    const expected=modPow(b,exp,q.check.mod);
    assert.equal(Number(q.answer),expected,`modpow mismatch @${sk}: ${e} mod ${q.check.mod}`);
    return q.promptKey==='power.q.units'?'units':'mod_rem_pow';
  }
  if(q.check.type==='mulmod'){
    m=e.match(/^(\d+) × (\d+)$/);
    assert.ok(m,`bad mulmod expr @${sk}: ${e}`);
    const a=Number(m[1]),b=Number(m[2]);
    assert.equal(a,q.check.a);
    assert.equal(b,q.check.b);
    assert.equal(q.promptVars.m,q.check.mod);
    const expected=(a*b)%q.check.mod;
    assert.equal(Number(q.answer),expected,`mulmod mismatch @${sk}: ${e} mod ${q.check.mod}`);
    return 'mod_rem_mul';
  }

  assert.equal(q.check.type,'val',`unknown check type @${sk}`);
  assert.equal(q.answer,String(q.check.expected),`expected mismatch @${sk}`);

  if((m=e.match(/^(\d+)<sup>2<\/sup>$/))){
    const n=Number(m[1]);
    assert.equal(Number(q.answer),n*n,`sq mismatch @${sk}: ${e}`);
    return 'sq';
  }
  if((m=e.match(/^√(\d+)$/))){
    const s=Number(m[1]),r=Math.round(Math.sqrt(s));
    assert.equal(r*r,s,`non-square sqrt @${sk}: ${e}`);
    assert.equal(Number(q.answer),r,`sqrt mismatch @${sk}: ${e}`);
    return 'sqrt';
  }
  if((m=e.match(/^(\d+)<sup>2<\/sup> \+ (\d+)<sup>2<\/sup>$/))){
    const a=Number(m[1]),b=Number(m[2]);
    assert.equal(Number(q.answer),a*a+b*b,`sq_sum mismatch @${sk}: ${e}`);
    return 'sq_sum_pow';
  }
  if((m=e.match(/^√(\d+) \+ √(\d+)$/))){
    const a2=Number(m[1]),b2=Number(m[2]),a=Math.round(Math.sqrt(a2)),b=Math.round(Math.sqrt(b2));
    assert.equal(a*a,a2);assert.equal(b*b,b2);
    assert.equal(Number(q.answer),a+b,`sqrt_sum mismatch @${sk}: ${e}`);
    return 'sq_sum_root';
  }
  if((m=e.match(/^(\d+)<sup>(\d+)<\/sup> ([×÷]) \1<sup>(\d+)<\/sup>$/))){
    const b=Number(m[1]),a=Number(m[2]),op=m[3],c=Number(m[4]);
    const exp=op==='×'?a+c:a-c;
    assert.ok(exp>=1,`non-positive exp @${sk}: ${e}`);
    assert.equal(q.answer,`${b}<sup>${exp}</sup>`,`exp_law mismatch @${sk}: ${e}`);
    for(const o of q.options)assert.match(o,/^\d+<sup>\d+<\/sup>$/,`bad exp option ${o}`);
    return 'exp_law';
  }
  if((m=e.match(/^(\d+)<sup>2<\/sup> − (\d+)<sup>2<\/sup>$/))){
    const a=Number(m[1]),b=Number(m[2]);
    assert.ok(a-b===1||a-b===2,`diff_sq gap @${sk}: ${e}`);
    assert.equal(Number(q.answer),a*a-b*b,`diff_sq mismatch @${sk}: ${e}`);
    return 'diff_sq';
  }
  if((m=e.match(/^2<sup>(\d+)<\/sup> \+ 2<sup>\1<\/sup>$/))){
    const n=Number(m[1]);
    assert.equal(q.answer,`2<sup>${n+1}</sup>`,`add_pow mismatch @${sk}: ${e}`);
    for(const o of q.options)assert.match(o,/^2<sup>\d+<\/sup>$/,`bad add_pow option ${o}`);
    return 'add_pow';
  }
  if((m=e.match(/^√(\d+) ÷ √(\d+)$/))){
    const rad=Number(m[1]),d=Number(m[2]);
    assert.equal(rad%d,0);
    const q2=rad/d,r=Math.round(Math.sqrt(q2));
    assert.equal(r*r,q2);
    assert.equal(Number(q.answer),r,`root_div mismatch @${sk}: ${e}`);
    return 'root_simp_div';
  }
  if((m=e.match(/^√\((\d+) × (\d+)\)$/))){
    const a2=Number(m[1]),b2=Number(m[2]),a=Math.round(Math.sqrt(a2)),b=Math.round(Math.sqrt(b2));
    assert.equal(a*a,a2);assert.equal(b*b,b2);
    assert.equal(Number(q.answer),a*b,`root_mul mismatch @${sk}: ${e}`);
    return 'root_simp_mul';
  }
  if((m=e.match(/^\(2<sup>(\d+)<\/sup> \+ 2<sup>\1<\/sup>\) ÷ 2<sup>(\d+)<\/sup>$/))){
    const n=Number(m[1]),k=Number(m[2]);
    assert.equal(Number(q.answer),2**(n+1-k),`factor2 mismatch @${sk}: ${e}`);
    return 'factor_pow_2';
  }
  if((m=e.match(/^\(3<sup>(\d+)<\/sup> \+ 3<sup>\1<\/sup> \+ 3<sup>\1<\/sup>\) ÷ 3<sup>(\d+)<\/sup>$/))){
    const n=Number(m[1]),k=Number(m[2]);
    assert.equal(Number(q.answer),3**(n+1-k),`factor3 mismatch @${sk}: ${e}`);
    return 'factor_pow_3';
  }
  if((m=e.match(/^(\d+)<sup>2<\/sup> \+ 2×\1×(\d+) \+ \2<sup>2<\/sup>$/))){
    const a=Number(m[1]),b=Number(m[2]);
    assert.equal(Number(q.answer),(a+b)**2,`sq_id mismatch @${sk}: ${e}`);
    return 'sq_id';
  }
  assert.fail(`unrecognized exprHtml @${sk}: ${e}`);
}

test('genPower produces exact answers, BigInt-verified modular/units problems, 4 unique options, and valid EN/AR i18n',()=>{
  const seen=new Set();
  for(const sk of levels){
    for(let i=0;i<200;i++){
      const q=genPower(sk);
      assert.equal(typeof q.exprHtml,'string');
      assert.equal(q.options.length,4);
      assert.equal(new Set(q.options).size,4,`dup opts @${sk}: ${q.options}`);
      assert.ok(q.options.includes(q.answer),`ans missing @${sk}: ${q.answer} not in ${q.options}`);
      assert.ok(Object.hasOwn(en,q.promptKey)&&Object.hasOwn(ar,q.promptKey),`missing promptKey ${q.promptKey}`);
      assert.ok(Object.hasOwn(en,q.tipKey)&&Object.hasOwn(ar,q.tipKey),`missing tipKey ${q.tipKey}`);
      assert.ok(!/\{\w+\}/.test(interp(en[q.promptKey],q.promptVars)),`unfilled en prompt ${q.promptKey}`);
      assert.ok(!/\{\w+\}/.test(interp(ar[q.promptKey],q.promptVars)),`unfilled ar prompt ${q.promptKey}`);
      assert.ok(!/\{\w+\}/.test(interp(en[q.tipKey],q.tipVars)),`unfilled en tip ${q.tipKey}`);
      assert.ok(!/\{\w+\}/.test(interp(ar[q.tipKey],q.tipVars)),`unfilled ar tip ${q.tipKey}`);
      seen.add(verifyExprAndOracle(q,sk));
    }
  }
  for(const k of ['sq','sqrt','exp_law','div','diff_sq','add_pow','units','sq_id']){
    assert.ok(seen.has(k),`missing kind ${k}`);
  }
  assert.ok(seen.has('sq_sum_pow')||seen.has('sq_sum_root'));
  assert.ok(seen.has('root_simp_div')||seen.has('root_simp_mul'));
  assert.ok(seen.has('factor_pow_2')||seen.has('factor_pow_3'));
  assert.ok(seen.has('mod_rem_pow')&&seen.has('mod_rem_mul'));
});

test('power game module exports valid metadata and start function',()=>{
  assert.equal(power.id,'power');
  assert.equal(power.zone,'logic');
  assert.equal(typeof power.start,'function');
  assert.ok(Object.hasOwn(en,power.name)&&Object.hasOwn(ar,power.name));
  assert.ok(Object.hasOwn(en,power.trains)&&Object.hasOwn(ar,power.trains));
  assert.ok(Object.hasOwn(en,power.how)&&Object.hasOwn(ar,power.how));
});
