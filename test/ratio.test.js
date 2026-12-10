import {test} from 'node:test';
import assert from 'node:assert/strict';
import {genRatio} from '../src/games/ratio/generator.js';
import ratio from '../src/games/ratio/index.js';
import en from '../src/i18n/en.js';
import ar from '../src/i18n/ar.js';

const levels=[1,2,3,3.5,4,5,6,7,8,9,10,11,12,13,14];
const interp=(str,vars)=>vars?str.replace(/\{(\w+)\}/g,(_,k)=>vars[k]!==undefined?String(vars[k]):`{${k}}`):str;

function expectedFromPrompt(q){
  const v=q.promptVars;
  switch(q.promptKey){
    case 'ratio.q.pctOf': return (v.p*v.w)/100;
    case 'ratio.q.avg3': return (v.a+v.b+v.c)/3;
    case 'ratio.q.discount': return v.w-(v.p*v.w)/100;
    case 'ratio.q.split': return (v.tot*v.a)/(v.a+v.b);
    case 'ratio.q.whatPct': return (v.part*100)/v.w;
    case 'ratio.q.prop': return (v.b*v.c)/v.a;
    case 'ratio.q.missingAvg': return v.m*3-v.a-v.b;
    case 'ratio.q.revPct': return (v.part*100)/v.p;
    case 'ratio.q.succPct': return ((100+v.p)*(100-v.p))/100-100;
    case 'ratio.q.invProp': return (v.w1*v.d1)/v.w2;
    case 'ratio.q.ratioDiff': return (v.diff/(v.b-v.a))*v.a;
    default: assert.fail(`unexpected promptKey ${q.promptKey}`);
  }
}

test('genRatio generates 4 distinct options, exact integer answers, and valid i18n across levels 1..14',()=>{
  const seenKinds=new Set();
  for(const sk of levels){
    for(let i=0;i<200;i++){
      const q=genRatio(sk);
      seenKinds.add(q.promptKey);
      assert.equal(q.options.length,4);
      assert.equal(new Set(q.options).size,4,`dup opts @${sk}: ${q.options}`);
      assert.ok(q.options.includes(q.answer),`ans missing @${sk}: ${q.answer} not in ${q.options}`);
      assert.ok(Number.isInteger(q.check.expected),`non-integer @${sk}: ${q.check.expected}`);
      assert.equal(q.check.expected,expectedFromPrompt(q),`math mismatch for ${q.promptKey} @${sk}`);
      assert.equal(String(q.check.expected)+(q.suffix||''),q.answer);
      if(q.visual!==null){
        if(typeof q.visual.pct==='number'){
          assert.ok(q.visual.pct>=0&&q.visual.pct<=100,`bad pct @${sk}: ${q.visual.pct}`);
        }else{
          assert.ok(q.visual.a>0&&q.visual.b>0,`bad ratio visual @${sk}`);
        }
      }
      assert.ok(Object.hasOwn(en,q.promptKey)&&Object.hasOwn(ar,q.promptKey),`missing promptKey ${q.promptKey}`);
      assert.ok(Object.hasOwn(en,q.tipKey)&&Object.hasOwn(ar,q.tipKey),`missing tipKey ${q.tipKey}`);
      assert.ok(!/\{\w+\}/.test(interp(en[q.promptKey],q.promptVars)),`unfilled en prompt ${q.promptKey}`);
      assert.ok(!/\{\w+\}/.test(interp(ar[q.promptKey],q.promptVars)),`unfilled ar prompt ${q.promptKey}`);
      assert.ok(!/\{\w+\}/.test(interp(en[q.tipKey],q.tipVars)),`unfilled en tip ${q.tipKey}`);
      assert.ok(!/\{\w+\}/.test(interp(ar[q.tipKey],q.tipVars)),`unfilled ar tip ${q.tipKey}`);
    }
  }
  assert.equal(seenKinds.size,11,'expected all 11 ratio question kinds');
});

test('ratio game module exports valid metadata and start function',()=>{
  assert.equal(ratio.id,'ratio');
  assert.equal(ratio.zone,'logic');
  assert.equal(ratio.name,'game.ratio.name');
  assert.equal(ratio.icon,'🥧');
  assert.equal(ratio.color,'#14b8a6');
  assert.equal(typeof ratio.start,'function');
  assert.ok(Object.hasOwn(en,ratio.name)&&Object.hasOwn(ar,ratio.name));
  assert.ok(Object.hasOwn(en,ratio.trains)&&Object.hasOwn(ar,ratio.trains));
  assert.ok(Object.hasOwn(en,ratio.how)&&Object.hasOwn(ar,ratio.how));
});
