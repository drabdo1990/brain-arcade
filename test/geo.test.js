import {test} from 'node:test';
import assert from 'node:assert/strict';
import {genGeo} from '../src/games/geo/generator.js';
import geo,{renderSvg} from '../src/games/geo/index.js';
import en from '../src/i18n/en.js';
import ar from '../src/i18n/ar.js';

const levels=[1,2,3,3.5,4,5,6,7,8,9,10,11,12,13,14];
const interp=(str,vars)=>vars?str.replace(/\{(\w+)\}/g,(_,k)=>vars[k]!==undefined?String(vars[k]):`{${k}}`):str;

const EXPECTED_KINDS=[
  'rect_area','rect_perim','line_ang',
  'tri_ang','right_tri','grid_frac',
  'ext_ang','iso_ang','par_ang','frame',
  'pyth','inscribed_tri','circle_sq'
];

function verifyKind(q,sk){
  const p=q.params;
  let expected,suffix='';
  switch(q.kind){
    case 'rect_area':
      assert.ok(p.w>0&&p.h>0,`bad rect_area @${sk}`);
      expected=p.w*p.h;
      break;
    case 'rect_perim':
      assert.ok(p.w>0&&p.h>0,`bad rect_perim @${sk}`);
      expected=2*(p.w+p.h);
      break;
    case 'line_ang':
      assert.ok(p.a>10&&p.a<170,`bad line_ang @${sk}: ${p.a}`);
      expected=180-p.a;
      suffix='°';
      break;
    case 'tri_ang':
      assert.ok(p.a>0&&p.b>0&&p.a+p.b<180,`bad tri_ang @${sk}: ${p.a},${p.b}`);
      expected=180-p.a-p.b;
      suffix='°';
      break;
    case 'right_tri':
      assert.ok(p.a>0&&p.b>0&&(p.a*p.b)%2===0,`bad right_tri @${sk}`);
      expected=(p.a*p.b)/2;
      break;
    case 'grid_frac':{
      const total=p.rows*p.cols;
      assert.ok([4,5,10].includes(total),`bad grid total @${sk}: ${total}`);
      assert.ok(p.shaded>0&&p.shaded<total,`bad shaded @${sk}: ${p.shaded}/${total}`);
      expected=(p.shaded*100)/total;
      suffix='%';
      break;
    }
    case 'ext_ang':
      assert.ok(p.a>0&&p.b>0&&p.a+p.b<180,`bad ext_ang @${sk}`);
      expected=p.a+p.b;
      suffix='°';
      break;
    case 'iso_ang':
      assert.ok(p.v>0&&p.v<180&&p.v%2===0,`bad iso_ang @${sk}: ${p.v}`);
      expected=(180-p.v)/2;
      suffix='°';
      break;
    case 'par_ang':
      assert.ok(p.a>0&&p.a<180,`bad par_ang @${sk}: ${p.a}`);
      assert.ok(p.rel==='alt'||p.rel==='co',`bad par_ang rel @${sk}: ${p.rel}`);
      expected=p.rel==='alt'?p.a:180-p.a;
      suffix='°';
      break;
    case 'frame':
      assert.ok(p.w>0&&p.h>0&&p.W>p.w&&p.H>p.h,`bad frame @${sk}`);
      expected=p.W*p.H-p.w*p.h;
      break;
    case 'pyth':
      assert.ok(p.a>0&&p.b>0&&p.c>0,`bad pyth @${sk}`);
      assert.equal(p.a*p.a+p.b*p.b,p.c*p.c,`invalid triple @${sk}`);
      expected=p.c;
      break;
    case 'inscribed_tri':
      assert.ok(p.w>0&&p.h>0&&(p.w*p.h)%2===0,`bad inscribed_tri @${sk}`);
      expected=(p.w*p.h)/2;
      break;
    case 'circle_sq':
      assert.ok(p.r>0&&p.s===2*p.r,`bad circle_sq @${sk}`);
      expected=p.r*p.r;
      suffix='π';
      break;
    default:
      assert.fail(`unexpected kind ${q.kind}`);
  }
  assert.ok(Number.isInteger(expected),`non-integer expected for ${q.kind} @${sk}`);
  assert.equal(q.check.kind,q.kind);
  assert.equal(q.check.expected,expected,`oracle mismatch for ${q.kind} @${sk}`);
  assert.equal(q.answer,`${expected}${suffix}`,`answer format mismatch for ${q.kind} @${sk}`);
}

test('genGeo emits valid geometry puzzles, oracle checks, 4 distinct options, and i18n keys across levels 1..14',()=>{
  const seenKinds=new Set();
  for(const sk of levels){
    for(let i=0;i<200;i++){
      const q=genGeo(sk);
      seenKinds.add(q.kind);
      assert.equal(q.options.length,4);
      assert.equal(new Set(q.options).size,4,`dup opts @${sk}: ${q.options}`);
      assert.ok(q.options.includes(q.answer),`ans missing @${sk}: ${q.answer} not in ${q.options}`);
      verifyKind(q,sk);
      assert.ok(Object.hasOwn(en,q.promptKey)&&Object.hasOwn(ar,q.promptKey),`missing promptKey ${q.promptKey}`);
      assert.ok(Object.hasOwn(en,q.tipKey)&&Object.hasOwn(ar,q.tipKey),`missing tipKey ${q.tipKey}`);
      assert.ok(!/\{\w+\}/.test(interp(en[q.promptKey],q.promptVars)),`unfilled en prompt ${q.promptKey}`);
      assert.ok(!/\{\w+\}/.test(interp(ar[q.promptKey],q.promptVars)),`unfilled ar prompt ${q.promptKey}`);
      assert.ok(!/\{\w+\}/.test(interp(en[q.tipKey],q.tipVars)),`unfilled en tip ${q.tipKey}`);
      assert.ok(!/\{\w+\}/.test(interp(ar[q.tipKey],q.tipVars)),`unfilled ar tip ${q.tipKey}`);
    }
  }
  for(const k of EXPECTED_KINDS){
    assert.ok(seenKinds.has(k),`missing kind ${k}`);
  }
  assert.equal(seenKinds.size,13,'expected all 13 geo kinds');
});

test('geo module metadata and SVG renderer produce token-only viewBox 240x160 SVGs for all 13 kinds',()=>{
  assert.equal(geo.id,'geo');
  assert.equal(geo.zone,'logic');
  assert.equal(typeof geo.start,'function');
  assert.ok(Object.hasOwn(en,geo.name)&&Object.hasOwn(ar,geo.name));
  assert.ok(Object.hasOwn(en,geo.trains)&&Object.hasOwn(ar,geo.trains));
  assert.ok(Object.hasOwn(en,geo.how)&&Object.hasOwn(ar,geo.how));

  const seen=new Set();
  for(const sk of [1,4,7,10]){
    for(let i=0;i<80;i++){
      const q=genGeo(sk);
      seen.add(q.kind);
      const svg=renderSvg(q);
      assert.ok(svg.startsWith('<svg class="geo-svg" viewBox="0 0 240 160" dir="ltr" aria-hidden="true">'));
      assert.ok(svg.endsWith('</svg>'));
      assert.ok(!/#[0-9a-f]/i.test(svg)&&!/rgba?\(/i.test(svg),`raw color in SVG for ${q.kind}`);
      assert.ok(!/undefined|NaN/.test(svg),`bad SVG value for ${q.kind}: ${svg}`);
    }
  }
  assert.equal(seen.size,13);
});
