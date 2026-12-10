import {test} from 'node:test';
import assert from 'node:assert/strict';
import {genCompare} from '../src/games/compare/generator.js';
import compare from '../src/games/compare/index.js';
import en from '../src/i18n/en.js';
import ar from '../src/i18n/ar.js';

const cmp=(a,b)=>Math.abs(a-b)<1e-9?2:a>b?0:1;
const levels=[1,2,3,3.5,4,5,6,7,8,9,10,11,12,13,14];
const interp=(str,vars)=>vars?str.replace(/\{(\w+)\}/g,(_,k)=>vars[k]!==undefined?String(vars[k]):`{${k}}`):str;

function parseCompareExpr(expr){
  assert.equal(typeof expr,'string',`expected string expr, got ${expr}`);
  if(expr==='compare.val.area')return {kind:'area'};
  if(expr==='x<sup>2</sup>')return {kind:'alg',form:'x2',eval:x=>x*x};
  if(expr==='x')return {kind:'alg',form:'x',eval:x=>x};
  if(expr==='2x')return {kind:'alg',form:'2x',eval:x=>2*x};
  if(expr==='a<sup>2</sup>')return {kind:'alg',form:'a2'};
  if(expr==='b<sup>2</sup>')return {kind:'alg',form:'b2'};
  let m;
  if((m=expr.match(/^x \+ (\d+)$/))){
    const k=Number(m[1]);
    return {kind:'alg',form:'x+k',k,eval:x=>x+k};
  }
  if((m=expr.match(/^1\/2 × (\d+)$/))){
    return {kind:'num',tag:'half',val:0.5*Number(m[1])};
  }
  if((m=expr.match(/^(\d+)% × (\d+)$/))){
    return {kind:'num',tag:'pct',val:(Number(m[1])*Number(m[2]))/100};
  }
  if((m=expr.match(/^(\d+) × (\d+)$/))){
    return {kind:'num',tag:'mul',val:Number(m[1])*Number(m[2])};
  }
  if((m=expr.match(/^(\d+) \+ (\d+)$/))){
    return {kind:'num',tag:'sum',val:Number(m[1])+Number(m[2])};
  }
  if((m=expr.match(/^(\d+)\/(\d+)$/))){
    return {kind:'num',tag:'frac',n:Number(m[1]),d:Number(m[2]),val:Number(m[1])/Number(m[2])};
  }
  if((m=expr.match(/^√(\d+)$/))){
    return {kind:'num',tag:'root',n:Number(m[1]),val:Math.sqrt(Number(m[1]))};
  }
  if((m=expr.match(/^\((-?\d+)\)<sup>(\d+)<\/sup>$/))){
    const base=Number(m[1]),exp=Number(m[2]);
    return {kind:'num',tag:'pow',base,exp,val:Math.pow(base,exp)};
  }
  if((m=expr.match(/^(-?\d+)<sup>(\d+)<\/sup>$/))){
    const base=Number(m[1]),exp=Number(m[2]);
    return {kind:'num',tag:'pow',base,exp,val:Math.pow(base,exp)};
  }
  if(/^-?\d+(?:\.\d+)?$/.test(expr)){
    return {kind:'num',tag:'lit',val:Number(expr)};
  }
  assert.fail(`unrecognized compare expression: ${expr}`);
}

test('genCompare produces valid comparison answers and NEI witnesses across levels 1..14',()=>{
  let neiCount=0;
  for(const sk of levels){
    for(let i=0;i<200;i++){
      const q=genCompare(sk);
      assert.ok([0,1,2,3].includes(q.ans),`bad ans ${q.ans} @${sk}`);
      assert.ok((q.aHtml||q.aKey)&&(q.bHtml||q.bKey),`missing content @${sk}`);
      if(q.aKey){assert.ok(Object.hasOwn(en,q.aKey)&&Object.hasOwn(ar,q.aKey),`missing aKey ${q.aKey}`)}
      if(q.bKey){assert.ok(Object.hasOwn(en,q.bKey)&&Object.hasOwn(ar,q.bKey),`missing bKey ${q.bKey}`)}
      assert.ok(Object.hasOwn(en,q.tipKey)&&Object.hasOwn(ar,q.tipKey),`missing tipKey ${q.tipKey}`);
      assert.ok(!/\{\w+\}/.test(interp(en[q.tipKey],q.tipVars)),`unfilled en tip ${q.tipKey}`);
      assert.ok(!/\{\w+\}/.test(interp(ar[q.tipKey],q.tipVars)),`unfilled ar tip ${q.tipKey}`);
      if(q.givenKey){
        assert.ok(Object.hasOwn(en,q.givenKey)&&Object.hasOwn(ar,q.givenKey),`missing givenKey ${q.givenKey}`);
        assert.ok(!/\{\w+\}/.test(interp(en[q.givenKey],q.givenVars)),`unfilled en given ${q.givenKey}`);
        assert.ok(!/\{\w+\}/.test(interp(ar[q.givenKey],q.givenVars)),`unfilled ar given ${q.givenKey}`);
      }
      const a=parseCompareExpr(q.aKey||q.aHtml);
      const b=parseCompareExpr(q.bKey||q.bHtml);
      if(q.ans<3){
        assert.equal(q.check.type,'num',`expected num check @${sk}`);
        assert.equal(cmp(q.check.aVal,q.check.bVal),q.ans,`check mismatch @${sk}: ${q.aHtml} vs ${q.bHtml}`);
        if(a.kind==='num'&&b.kind==='num'){
          assert.equal(cmp(a.val,b.val),q.ans,`parsed mismatch @${sk}: ${q.aHtml} vs ${q.bHtml}`);
          if(a.tag==='frac'&&b.tag==='frac'){
            assert.ok(Math.abs(a.val*q.check.bVal-b.val*q.check.aVal)<1e-9,`frac check mismatch @${sk}`);
          }else if(a.tag==='frac'&&b.tag==='lit'){
            assert.ok(Math.abs(a.val*100-q.check.aVal)<1e-9&&Math.abs(b.val*100-q.check.bVal)<1e-9,`dec check mismatch @${sk}`);
          }else if(a.tag==='root'&&b.tag==='lit'){
            assert.ok(Math.abs(a.val*a.val-q.check.aVal)<1e-9&&Math.abs(b.val*b.val-q.check.bVal)<1e-9,`root check mismatch @${sk}`);
          }else if(a.tag==='pow'&&b.tag==='pow'&&(a.exp>=10||b.exp>=10)){
            assert.equal(cmp(q.check.aVal,q.check.bVal),cmp(a.val,b.val),`bigpow check mismatch @${sk}`);
          }else{
            assert.ok(Math.abs(a.val-q.check.aVal)<1e-9&&Math.abs(b.val-q.check.bVal)<1e-9,`val check mismatch @${sk}: ${q.aHtml} vs ${q.bHtml}`);
          }
        }else{
          assert.equal(a.form,'x2',`unexpected alg A @${sk}`);
          assert.equal(b.form,'x',`unexpected alg B @${sk}`);
          if(q.givenKey==='compare.given.gt1'){
            for(const x of [1.5,2,10])assert.equal(cmp(a.eval(x),b.eval(x)),q.ans);
            assert.ok(q.check.bVal>1&&Math.abs(q.check.aVal-a.eval(q.check.bVal))<1e-9);
          }else if(q.givenKey==='compare.given.bt01'){
            for(const x of [0.1,0.5,0.9])assert.equal(cmp(a.eval(x),b.eval(x)),q.ans);
            assert.ok(q.check.bVal>0&&q.check.bVal<1&&Math.abs(q.check.aVal-a.eval(q.check.bVal))<1e-9);
          }else{
            assert.fail(`unexpected givenKey ${q.givenKey} for alg @${sk}`);
          }
        }
      }else{
        neiCount++;
        assert.equal(q.check.type,'nei',`expected nei check @${sk}`);
        const c1=cmp(q.check.w1[0],q.check.w1[1]);
        const c2=cmp(q.check.w2[0],q.check.w2[1]);
        assert.notEqual(c1,c2,`NEI witnesses did not differ @${sk}: ${JSON.stringify(q)}`);
        if(a.form==='x2'&&b.form==='x'&&!q.givenKey){
          assert.notEqual(cmp(a.eval(2),b.eval(2)),cmp(a.eval(0.5),b.eval(0.5)));
          for(const w of [q.check.w1,q.check.w2])assert.ok(Math.abs(w[0]-a.eval(w[1]))<1e-9);
        }else if(a.form==='2x'&&b.form==='x+k'&&!q.givenKey){
          assert.notEqual(cmp(a.eval(0),b.eval(0)),cmp(a.eval(b.k+2),b.eval(b.k+2)));
          for(const w of [q.check.w1,q.check.w2])assert.ok(Math.abs(w[1]-b.eval(w[0]/2))<1e-9);
        }else if(a.kind==='area'&&b.kind==='num'&&q.givenKey==='compare.given.perim'){
          const p=q.givenVars.p,w1=1,h1=p/2-1,w2=p/4,h2=p/4;
          assert.equal(2*(w1+h1),p);
          assert.equal(2*(w2+h2),p);
          assert.notEqual(cmp(w1*h1,b.val),cmp(w2*h2,b.val));
          for(const w of [q.check.w1,q.check.w2]){
            assert.ok(Math.abs(w[1]-b.val)<1e-9&&w[0]>0&&w[0]<=(p/4)*(p/4)+1e-9);
          }
        }else if(a.form==='a2'&&b.form==='b2'&&q.givenKey==='compare.given.agtb'){
          assert.ok(3>2&&1>-2);
          assert.notEqual(cmp(3*3,2*2),cmp(1*1,(-2)*(-2)));
          for(const w of [q.check.w1,q.check.w2])assert.ok(w[0]>=0&&w[1]>=0);
        }else{
          assert.fail(`unexpected NEI shape @${sk}: ${JSON.stringify(q)}`);
        }
      }
    }
  }
  assert.ok(neiCount>50,'expected NEI traps at sk >= 7');
});

test('compare game module exports valid metadata and start function',()=>{
  assert.equal(compare.id,'compare');
  assert.equal(compare.zone,'logic');
  assert.equal(compare.name,'game.compare.name');
  assert.equal(compare.icon,'⚖️');
  assert.equal(compare.color,'#06b6d4');
  assert.equal(typeof compare.start,'function');
  assert.ok(Object.hasOwn(en,compare.name)&&Object.hasOwn(ar,compare.name));
  assert.ok(Object.hasOwn(en,compare.trains)&&Object.hasOwn(ar,compare.trains));
  assert.ok(Object.hasOwn(en,compare.how)&&Object.hasOwn(ar,compare.how));
});
