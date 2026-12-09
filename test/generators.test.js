import {test} from 'node:test';
import assert from 'node:assert/strict';
import {TYPES,GEN,generatePattern} from '../src/games/pattern/generator.js';
import {genMath} from '../src/games/math/generator.js';
import {mirrorPuzzle,pkey,rotN} from '../src/games/mirror/generator.js';
import {lightsPuzzle,lightsToggle} from '../src/games/lights/generator.js';

const four=(opts,ans)=>opts.length===4&&new Set(opts).size===4&&opts.includes(ans);
const levels=[1,2,3,3.5,4,5,6,7,8,9,10,11,12,13,14];

test('Pattern Pop: 4 distinct options incl. the answer, for every valid type',()=>{
  for(const sk of levels)for(let i=0;i<300;i++){
    for(const t of TYPES.filter(t=>sk>=t[1]&&sk<=t[2]).map(t=>t[0])){
      const p=GEN[t](sk);
      assert.ok(four(p.options,p.answer),`${t} @${sk}: ${JSON.stringify(p)}`);
    }
    const p=generatePattern(sk);
    assert.ok(four(p.options,p.answer),`generatePattern @${sk}: ${JSON.stringify(p)}`);
  }
});

test('Number Dash: stored answer equals the sum, 4 distinct options incl. the answer',()=>{
  for(const sk of levels)for(let i=0;i<300;i++){
    const m=genMath(sk),v=Function('return '+m.q.replace(/×/g,'*').replace(/÷/g,'/').replace(/−/g,'-'))();
    assert.equal(v,m.a,`${m.q} @${sk}`);
    assert.ok(four(m.options,String(m.a)),`${m.q} @${sk}: ${m.options}`);
  }
});

test('Mirror Match: 4 options, exactly one is the turned shape',()=>{
  for(const sk of levels)for(let i=0;i<200;i++){
    const z=mirrorPuzzle(sk),rots=new Set([0,1,2,3].map(k=>pkey(rotN(z.p,z.g,k))));
    const right=z.opts.filter(o=>rots.has(pkey(o.p)));
    assert.equal(z.opts.length,4,`@${sk}`);
    assert.ok(right.length===1&&right[0].ok,`@${sk}`);
  }
});

test('Light Switch: not pre-solved; n<=4 solvable within k+2 taps',()=>{
  for(const sk of levels)for(let i=0;i<30;i++){
    const {n,k,board}=lightsPuzzle(sk);
    assert.ok(board.some(Boolean),`pre-solved @${sk}`);
    if(n>4)continue; // brute force is 2^(n*n)
    let ok=false;
    for(let mask=0;mask<1<<(n*n)&&!ok;mask++){
      if(mask.toString(2).split('1').length-1>k+2)continue;
      const b=board.slice();
      for(let j=0;j<n*n;j++)if(mask>>j&1)lightsToggle(b,j,n);
      ok=b.every(x=>!x);
    }
    assert.ok(ok,`unsolvable within ${k+2} taps @${sk}: n=${n} ${board}`);
  }
});
