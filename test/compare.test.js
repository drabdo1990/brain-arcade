import {test} from 'node:test';
import assert from 'node:assert/strict';
import {genCompare} from '../src/games/compare/generator.js';
import en from '../src/i18n/en.js';
import ar from '../src/i18n/ar.js';

const cmp=(a,b)=>a>b?0:b>a?1:2;
const levels=[1,2,3,3.5,4,5,6,7,8,9,10,11,12,13,14];
const interp=(str,vars)=>vars?str.replace(/\{(\w+)\}/g,(_,k)=>vars[k]!==undefined?String(vars[k]):`{${k}}`):str;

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
      if(q.ans<3){
        assert.equal(q.check.type,'num',`expected num check @${sk}`);
        assert.equal(cmp(q.check.aVal,q.check.bVal),q.ans,`mismatch @${sk}: ${q.aHtml} vs ${q.bHtml}`);
      }else{
        neiCount++;
        assert.equal(q.check.type,'nei',`expected nei check @${sk}`);
        const c1=cmp(q.check.w1[0],q.check.w1[1]);
        const c2=cmp(q.check.w2[0],q.check.w2[1]);
        assert.notEqual(c1,c2,`NEI witnesses did not differ @${sk}: ${JSON.stringify(q)}`);
      }
    }
  }
  assert.ok(neiCount>50,'expected NEI traps at sk >= 7');
});
