# GAT Quantitative Games — Web Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Add 4 adaptive (Levels 1–14) bilingual EN/AR GAT Quantitative mini-games (`compare`, `ratio`, `geo`, `power`) into Brain Arcade's `logic` zone with a 1-line mistake-tip + Next flow.

**Architecture:** Extend `src/core/run.js` (`bad(deferFinish)`) and `src/kit/ask.js` (`tip` callback + `.tip-box` / `#tipNext` flow) without changing any existing game's behavior. Each new game lives in `src/games/<id>/{generator.js, index.js}` with a pure DOM-free generator emitting structured i18n keys/vars and an `index.js` using `questionGame()`. All 4 register in `src/games/registry.js` under `zone: 'logic'` and expose generators on `window.__BA`.

**Tech Stack:** Vanilla ES Modules (no build step, zero npm dependencies), CSS Custom Properties (`styles/tokens.css`), Inline SVG, Node built-in `node:test` + `node:assert/strict`.

**Spec:** [docs/superpowers/specs/2026-12-09-gat-quant-design.md](../specs/2026-12-09-gat-quant-design.md)

## Global Constraints

- Native ES modules with explicit `.js` extensions and exact-case file names (GitHub Pages is case-sensitive).
- Zero dependencies, no build step (`package.json` stays `{"type":"module","scripts":{"test":"node --test test/*.test.js"}}`).
- Older mobile browser JS compatibility: avoid `??`, `?.`, `??=`, `.at()`, `replaceAll`, `Object.hasOwn` inside `src/` (tests may use Node 22 features, `src/` must stay ES2019-safe).
- Western digits `0–9` in math expressions and numeric options in both EN and AR; `dir="ltr"` on formulas, option grids, and SVG diagrams.
- Tokens-only CSS (`styles/base.css`, `styles/games.css`, `styles/rtl.css`): zero raw hex or `rgba()`, `>= 44×44 px` interactive controls with `>= 8 px` gaps, `>= 13 px` text, `>= 4.5:1` contrast in light & dark themes, `:focus-visible` ring, `prefers-reduced-motion` preserved.
- Existing 8 games and existing `brainarcade.v1` saves remain untouched and compatible.

## Review Focus

1. **Final-life mistake tip + mid-tip quit race:** Losing the 3rd life with `tip` enabled must deduct the heart, show the tip with button labeled `"See results"` / `"عرض النتيجة"`, defer `finish()` until `#tipNext` is clicked, and if `#quit` / `visibilitychange` / `hashchange` fires mid-tip, `abortRun()` restores `startSkill` and must NEVER fire `finish()` or show results (`test/ask.test.js` pins this).
2. **NEI (`ans === 3`) soundness in `compare`:** Every `"Not enough info"` puzzle must include explicit witness inputs `(w1, w2)` that satisfy the `given` condition while flipping `A > B` vs `B > A` (or `A = B`), preventing false-NEI or contradictory traps (`test/compare.test.js` verifies both witnesses).
3. **Exact integer arithmetic & 4 unique options in `ratio` / `power`:** Division, percentages, averages, successive changes, and inverse proportions must always produce clean integer (or clean `%`) answers with 4 distinct options and zero floating-point drift (`test/ratio.test.js`, `test/power.test.js`).
4. **Valid geometry & landscape fit in `geo`:** Triangle angles must satisfy `a + b < 180` and positive sides; Pythagorean triples must satisfy `a² + b² === c²`; `.geo-svg` must stay `<= 30dvh` so `812×375` landscape never clips (`test/geo.test.js` + browser check).
5. **Dynamic i18n key & placeholder coverage:** Every `promptKey`, `givenKey`, and `tipKey` emitted across levels `1..14` must exist in both `en.js` and `ar.js` and interpolate cleanly with zero `{...}` leftovers (`test/gat.test.js` runs 300 iterations/level across both languages).

## File Structure Map

| File | Responsibility | Task |
|---|---|---|
| `src/core/run.js` | Add `deferFinish = false` parameter to `bad()` | W1 |
| `src/kit/ask.js` | Add optional `tip` UI + deferred finish to `ask()` & `questionGame()` | W1 |
| `styles/games.css` | Token-only styles for `.tip-box`, `.cmp-*`, `.ratio-*`, `.geo-svg`, `.pow-expr` | W1–W5 |
| `styles/rtl.css` | `letter-spacing: 0` on RTL GAT prompt/label/tip selectors | W1–W5 |
| `src/i18n/en.js`, `src/i18n/ar.js` | `gat.next`, `gat.seeResults`, and per-game keys (`compare`, `ratio`, `geo`, `power`) | W1–W5 |
| `test/ask.test.js` | Unit tests for `ask()` / `questionGame()` tip & final-life & abort flows | W1 |
| `src/games/compare/{generator.js, index.js}` + `test/compare.test.js` | Compare Clash Lv 1–14 generator, UI, oracle & NEI witness tests | W2 |
| `src/games/ratio/{generator.js, index.js}` + `test/ratio.test.js` | Ratio Rush Lv 1–14 generator, UI, oracle tests | W3 |
| `src/games/geo/{generator.js, index.js}` + `test/geo.test.js` | Shape Sense Lv 1–14 generator, inline SVG renderer, geometry oracle tests | W4 |
| `src/games/power/{generator.js, index.js}` + `test/power.test.js` | Power Trick Lv 1–14 generator, UI, `BigInt` modular oracle tests | W5 |
| `src/games/registry.js`, `src/main.js`, `test/zones.test.js`, `test/gat.test.js` | Register 4 games in `logic`, expose on `__BA`, umbrella i18n/static tests | W6 |

---

### Task W1: Shared Mistake-Tip Kit (`run.js`, `ask.js`, shared styles & i18n)

**Files:**
- Modify: `src/core/run.js:30`
- Modify: `src/kit/ask.js:1-30`
- Modify: `styles/games.css:48-49`
- Modify: `styles/rtl.css:1-6`
- Modify: `src/i18n/en.js:167-169`, `src/i18n/ar.js:167-169`
- Test: `test/ask.test.js` (create)

**Interfaces:**
- Consumes: `ctx.bad(deferFinish)`, `ctx.finish()`, `ctx.alive()`, `ctx.t(key)`
- Produces:
  - `bad(deferFinish = false) -> boolean` (`true` if `R.lives <= 0`)
  - `ask(ctx, sel, ans, ms, {yes='', slow, no, hold, holdNo, tip=null, nextLabel='Next', finalLabel='See results'}) -> Promise<boolean>`
  - `questionGame({generate, render, sel, answerIndex, time, msgs, holds, max, info, say, tip=null}) -> start(ctx)`

- [ ] **Step 1: Write the failing test `test/ask.test.js`**

```js
import {test} from 'node:test';
import assert from 'node:assert/strict';
import {ask,questionGame} from '../src/kit/ask.js';

function makeBtn(i){
  const classes=new Set();
  return {
    dataset:{i:String(i)},
    classList:{add:c=>classes.add(c),contains:c=>classes.has(c)},
    querySelector:()=>null,
    insertAdjacentHTML:()=>{},
    closest(sel){return sel==='.opt'?this:null}
  };
}

function makeHarness({lives=3,aliveInit=true}={}){
  let alive=aliveInit,livesLeft=lives,badCalls=[],finished=0,timeoutFn=null;
  const btns=[0,1,2,3].map(makeBtn);
  let nextBtn={onclick:null,textContent:'',focusCalled:false,focus(){this.focusCalled=true}};
  const tipChildren=[];
  const stage={
    innerHTML:'',
    onclick:null,
    querySelectorAll:()=>btns,
    querySelector:s=>s==='#tipNext'?nextBtn:null,
    insertAdjacentHTML:(_,html)=>{tipChildren.push(html)}
  };
  const ctx={
    stage,
    alive:()=>alive,
    skill:()=>3.5,
    setInfo:()=>{},
    say:()=>{},
    startTimer:(_,fn)=>{timeoutFn=fn},
    stopTimer:()=>{},
    good:()=>10,
    bad:(defer=false)=>{livesLeft--;badCalls.push(defer);if(!defer&&livesLeft<=0)finished++;return livesLeft<=0},
    finish:()=>{finished++},
    t:k=>({ 'gat.next':'Next', 'gat.seeResults':'See results' }[k]||k)
  };
  return {ctx,btns,nextBtn,tipChildren,triggerTimeout:()=>timeoutFn(),setAlive:v=>{alive=v},getBadCalls:()=>badCalls,getFinished:()=>finished};
}

test('ask() without tip calls bad(false) on mistake (parity for existing games)',async()=>{
  const h=makeHarness({lives:1});
  const p=ask(h.ctx,'.opt',0,1000,{slow:'s',no:'n',hold:0,holdNo:0});
  h.ctx.stage.onclick({target:h.btns[2]});
  const keep=await p;
  assert.equal(keep,false);
  assert.deepEqual(h.getBadCalls(),[false]);
  assert.equal(h.getFinished(),1);
  assert.equal(h.tipChildren.length,0);
});

test('ask() with tip pauses on wrong answer and advances only after #tipNext click',async()=>{
  const h=makeHarness({lives:3});
  const p=ask(h.ctx,'.opt',1,1000,{slow:'s',no:'n',hold:0,holdNo:0,tip:'Use trick X',nextLabel:'Next',finalLabel:'See results'});
  h.ctx.stage.onclick({target:h.btns[0]});
  await new Promise(r=>setTimeout(r,15));
  assert.deepEqual(h.getBadCalls(),[true]);
  assert.equal(h.tipChildren.length,1);
  assert.ok(h.tipChildren[0].includes('Use trick X'));
  assert.ok(h.tipChildren[0].includes('Next'));
  assert.equal(h.nextBtn.focusCalled,true);
  h.nextBtn.onclick();
  assert.equal(await p,true);
  assert.equal(h.getFinished(),0);
});

test('ask() with tip on final life defers finish() until #tipNext (See results) is clicked',async()=>{
  const h=makeHarness({lives:1});
  const p=ask(h.ctx,'.opt',1,1000,{slow:'s',no:'n',hold:0,holdNo:0,tip:'Final tip',nextLabel:'Next',finalLabel:'See results'});
  h.triggerTimeout();
  await new Promise(r=>setTimeout(r,15));
  assert.deepEqual(h.getBadCalls(),[true]);
  assert.equal(h.getFinished(),0);
  assert.ok(h.tipChildren[0].includes('See results'));
  h.nextBtn.onclick();
  assert.equal(await p,false);
  assert.equal(h.getFinished(),1);
});

test('ask() with tip does not call finish() if player quits mid-tip',async()=>{
  const h=makeHarness({lives:1});
  const p=ask(h.ctx,'.opt',1,1000,{slow:'s',no:'n',hold:0,holdNo:0,tip:'Mid-quit tip',nextLabel:'Next',finalLabel:'See results'});
  h.ctx.stage.onclick({target:h.btns[0]});
  await new Promise(r=>setTimeout(r,15));
  h.setAlive(false);
  h.nextBtn.onclick();
  assert.equal(await p,false);
  assert.equal(h.getFinished(),0);
});

test('questionGame() skips tip when answer is correct',async()=>{
  const h=makeHarness({lives:3});
  const start=questionGame({
    max:1,sel:'.opt',
    info:()=>'1/1',
    generate:()=>({ans:2,tip:'Should not show'}),
    say:()=>['Go'],
    render:()=>{},
    answerIndex:q=>q.ans,
    time:()=>1000,
    msgs:()=>({slow:'s',no:'n'}),
    holds:{hold:0,holdNo:0},
    tip:q=>q.tip
  });
  const run=start(h.ctx);
  await new Promise(r=>setTimeout(r,10));
  h.ctx.stage.onclick({target:h.btns[2]});
  await run;
  assert.equal(h.tipChildren.length,0);
  assert.equal(h.getFinished(),1);
});
```

- [ ] **Step 2: Run test to verify it fails**

Run: `node --test test/ask.test.js`
Expected: FAIL (`h.tipChildren.length` is `0`, `badCalls` is `[undefined]` instead of `[false]`/`[true]`).

- [ ] **Step 3: Implement `bad(deferFinish)` in `src/core/run.js`, `tip` support in `src/kit/ask.js`, styles, and i18n keys**

Edit `src/core/run.js` line 30:
```js
export function bad(deferFinish=false){R.total++;R.bad++;R.combo=0;adjust(-.6);R.lives--;sfx('no');vib();hud();if(R.lives<=0){if(!deferFinish)finish();return true}return false}
```

Edit `src/kit/ask.js`:
```js
import {sleep,markBtn} from './util.js';
/* One timed multiple-choice question: waits for a tap on `sel` or the timeout, marks right/wrong, scores it,
   shows the banner text and holds `hold`/`holdNo` ms (or pauses on `tip` with a Next button). */
export async function ask(ctx,sel,ans,ms,{yes='',slow,no,hold,holdNo,tip=null,nextLabel='Next',finalLabel='See results'}){
  const {stage,alive:live}=ctx,t0=performance.now();
  const res=await new Promise(r=>{ctx.startTimer(ms,()=>r(-1));stage.onclick=e=>{const b=e.target.closest(sel);if(b)r(+b.dataset.i)}});
  stage.onclick=null;ctx.stopTimer();if(!live())return false;
  const btns=[...stage.querySelectorAll(sel)];btns[ans].classList.add('right');markBtn(btns[ans],true);
  if(res===ans){ctx.good(Math.round(10*(1-(performance.now()-t0)/ms)));if(yes)ctx.say(yes,'ok');await sleep(hold);return live()}
  if(res>=0){btns[res].classList.add('wrong');markBtn(btns[res],false)}
  ctx.say(res<0?slow:no,'bad');
  if(!tip){if(ctx.bad(false))return false;await sleep(holdNo);return live()}
  const out=ctx.bad(true);
  stage.insertAdjacentHTML('beforeend',`<div class="tip-box" role="status" aria-live="polite"><p class="tip-txt">${tip}</p><button class="btn tip-next" id="tipNext">${out?finalLabel:nextLabel}</button></div>`);
  const next=stage.querySelector('#tipNext');
  if(next){next.focus();await new Promise(r=>{next.onclick=()=>{next.onclick=null;r()}})}
  if(!live())return false;
  if(out){ctx.finish();return false}
  return true;
}

/* The loop shared by question games. tip(q,t) optionally returns a 1-line shortcut string shown on mistakes/timeouts. */
export function questionGame({generate,render,sel,answerIndex,time,msgs,holds,max,info,say,tip=null}){
  return async function start(ctx){
    const {stage,alive,t}=ctx,st={};let n=0;
    while(alive()&&n<max){
      n++;ctx.setInfo(info(n,max,t));
      const sk=ctx.skill(),q=generate(sk,st,ctx);
      ctx.say(...say(q,t));
      render(stage,q,ctx);
      const m=typeof msgs==='function'?msgs(t):msgs;
      const tipStr=tip?tip(q,t):null;
      if(!await ask(ctx,sel,answerIndex(q),time(sk,q),{...m,...holds,tip:tipStr,nextLabel:t('gat.next'),finalLabel:t('gat.seeResults')}))return;
    }
    if(alive())ctx.finish();
  };
}
```

Add to `src/i18n/en.js`:
```js
  'gat.next': 'Next',
  'gat.seeResults': 'See results',
```
Add to `src/i18n/ar.js`:
```js
  'gat.next': 'التالي',
  'gat.seeResults': 'عرض النتيجة',
```

Add to `styles/games.css` (before the `@media (max-height:480px)` rule):
```css
.tip-box{display:flex;flex-direction:column;gap:var(--space-2);background:var(--surface);border:1px solid var(--border);border-inline-start:4px solid var(--warn);border-radius:var(--radius-md);padding:var(--space-3);box-shadow:var(--elev-2);animation:rise var(--dur-med) var(--ease-in) both}
.tip-txt{margin:0;color:var(--on-surface);font-size:14px;line-height:1.45;font-weight:700}
.tip-next{margin-block-start:0;min-height:44px;padding:var(--space-2) var(--space-4);font-size:16px}
```
And in `styles/rtl.css`:
```css
[dir=rtl] .tip-txt{letter-spacing:0}
```

- [ ] **Step 4: Run `npm test` to verify all tests pass**

Run: `npm test`
Expected: PASS (all existing 16 tests + 5 new tests in `test/ask.test.js` = 21/21 pass).

- [ ] **Step 5: Commit**

```bash
git add src/core/run.js src/kit/ask.js styles/games.css styles/rtl.css src/i18n/en.js src/i18n/ar.js test/ask.test.js
git commit -m "Add shared mistake-tip and Next button kit for GAT games"
```

#### Agent Prompt — Task W1
```text
Work in E:/coding-agents-files/CLAUDE-cowork/projects/learning-games/brain-arcade (branch feat/gat-quant).
Implement Task W1 in docs/superpowers/plans/2026-12-09-gat-quant-web.md:
- Update bad(deferFinish=false) in src/core/run.js.
- Update ask() and questionGame() in src/kit/ask.js to support optional tip + #tipNext + deferred finish on final life (existing callers with no tip keep identical behavior).
- Add token-only .tip-box/.tip-txt/.tip-next CSS in styles/games.css + RTL rule in styles/rtl.css, and gat.next / gat.seeResults in src/i18n/{en,ar}.js.
- Add test/ask.test.js and verify `npm test` passes with zero raw hex/rgba in CSS and no ??/?. in src/.
Do not modify unrelated files. Commit Task W1 when green.
```

---

### Task W2: Compare Clash (`src/games/compare/*`)

**Files:**
- Create: `src/games/compare/generator.js`
- Create: `src/games/compare/index.js`
- Create: `test/compare.test.js`
- Modify: `styles/games.css`, `styles/rtl.css`, `src/i18n/en.js`, `src/i18n/ar.js`

**Interfaces:**
- Consumes: `rnd, pick, shuffle` (`src/kit/util.js`), `questionGame` (`src/kit/ask.js`)
- Produces:
  - `genCompare(sk) -> { aHtml, bHtml, givenKey, givenVars, ans, tipKey, tipVars, check }`
    - `ans`: `0` (`A > B`), `1` (`B > A`), `2` (`A = B`), `3` (`Not enough info`)
    - `check`: `{ type: 'num', aVal, bVal }` or `{ type: 'nei', w1: [a1, b1], w2: [a2, b2] }`
  - `export default { id:'compare', zone:'logic', name:'game.compare.name', icon:'⚖️', color:'#06b6d4', trains:'game.compare.trains', how:'game.compare.how', start }`

- [ ] **Step 1: Write the failing test `test/compare.test.js`**

```js
import {test} from 'node:test';
import assert from 'node:assert/strict';
import {genCompare} from '../src/games/compare/generator.js';
import en from '../src/i18n/en.js';
import ar from '../src/i18n/ar.js';

const cmp=(a,b)=>a>b?0:b>a?1:2;
const levels=[1,2,3,3.5,4,5,6,7,8,9,10,11,12,13,14];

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
      if(q.givenKey){assert.ok(Object.hasOwn(en,q.givenKey)&&Object.hasOwn(ar,q.givenKey),`missing givenKey ${q.givenKey}`)}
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
```

- [ ] **Step 2: Run test to verify it fails**

Run: `node --test test/compare.test.js`
Expected: FAIL (`ERR_MODULE_NOT_FOUND` for `src/games/compare/generator.js`).

- [ ] **Step 3: Implement `src/games/compare/generator.js`, `src/games/compare/index.js`, i18n keys, and CSS**

Create `src/games/compare/generator.js`:
```js
import {rnd,pick} from '../../kit/util.js';

const ansOf=(a,b)=>a>b?0:b>a?1:2;
const sup=(b,e)=>`${b}<sup>${e}</sup>`;

export function genCompare(sk){
  const tier=sk<4?pick(['mul','half','sum']):sk<7?pick(['frac','pct','dec']):sk<10?pick(['root','pow','nei_alg','frac']):pick(['bigpow','nei_trap','alg_bound','rect_trap','root']);

  if(tier==='mul'){
    const x=rnd(3,9),y=rnd(3,9),p=x*y,d=pick([-4,-2,-1,0,1,2,4]),b=p+d;
    return {aHtml:`${x} × ${y}`,bHtml:`${b}`,givenKey:null,givenVars:null,ans:ansOf(p,b),tipKey:'compare.tip.mul',tipVars:{x,y,p},check:{type:'num',aVal:p,bVal:b}};
  }
  if(tier==='half'){
    const h=rnd(6,24),w=h*2,d=pick([-3,-1,0,2,3]),b=h+d;
    return {aHtml:`1/2 × ${w}`,bHtml:`${b}`,givenKey:null,givenVars:null,ans:ansOf(h,b),tipKey:'compare.tip.half',tipVars:{w,h},check:{type:'num',aVal:h,bVal:b}};
  }
  if(tier==='sum'){
    const x=rnd(12,38),y=rnd(11,39),p=x+y,d=pick([-3,-1,0,1,3]),b=p+d;
    return {aHtml:`${x} + ${y}`,bHtml:`${b}`,givenKey:null,givenVars:null,ans:ansOf(p,b),tipKey:'compare.tip.sum',tipVars:{x,y,p},check:{type:'num',aVal:p,bVal:b}};
  }
  if(tier==='frac'){
    const d1=rnd(3,8),n1=rnd(1,d1-1),d2=rnd(3,9),n2=rnd(1,d2-1);
    const L=n1*d2,R=n2*d1;
    return {aHtml:`${n1}/${d1}`,bHtml:`${n2}/${d2}`,givenKey:null,givenVars:null,ans:ansOf(L,R),tipKey:'compare.tip.cross',tipVars:{n1,d2,n2,d1,L,R},check:{type:'num',aVal:L,bVal:R}};
  }
  if(tier==='dec'){
    const fr=pick([[1,2,50],[1,4,25],[3,4,75],[1,5,20],[2,5,40],[3,5,60],[4,5,80]]);
    const d=pick([-10,-5,0,5,10]),bPct=fr[2]+d,bDec=(bPct/100).toFixed(2).replace(/0$/,'');
    return {aHtml:`${fr[0]}/${fr[1]}`,bHtml:`${bDec}`,givenKey:null,givenVars:null,ans:ansOf(fr[2],bPct),tipKey:'compare.tip.dec',tipVars:{n:fr[0],d:fr[1],pct:fr[2]},check:{type:'num',aVal:fr[2],bVal:bPct}};
  }
  if(tier==='pct'){
    const p1=pick([10,20,25,50]),w1=rnd(2,9)*20,v1=(p1*w1)/100;
    const p2=pick([10,20,25,50]),w2=rnd(2,9)*20,v2=(p2*w2)/100;
    return {aHtml:`${p1}% × ${w1}`,bHtml:`${p2}% × ${w2}`,givenKey:null,givenVars:null,ans:ansOf(v1,v2),tipKey:'compare.tip.pct',tipVars:{v1,v2},check:{type:'num',aVal:v1,bVal:v2}};
  }
  if(tier==='root'){
    const r=rnd(4,12),off=pick([-3,-1,0,1,3]),n=r*r+off;
    return {aHtml:`√${n}`,bHtml:`${r}`,givenKey:null,givenVars:null,ans:ansOf(n,r*r),tipKey:'compare.tip.squareBoth',tipVars:{a:n,b:r*r},check:{type:'num',aVal:n,bVal:r*r}};
  }
  if(tier==='pow'){
    if(Math.random()<.5){
      const b=pick([2,3,4,5]),e=rnd(2,4),v=Math.pow(b,e),d=pick([-4,0,4]),rhs=v+d;
      return {aHtml:sup(b,e),bHtml:`${rhs}`,givenKey:null,givenVars:null,ans:ansOf(v,rhs),tipKey:'compare.tip.powVal',tipVars:{b,e,v},check:{type:'num',aVal:v,bVal:rhs}};
    }
    const base=-rnd(2,3),e1=pick([2,4]),e2=pick([3,5]),v1=Math.pow(base,e1),v2=Math.pow(base,e2);
    return {aHtml:sup(`(${base})`,e1),bHtml:sup(`(${base})`,e2),givenKey:null,givenVars:null,ans:ansOf(v1,v2),tipKey:'compare.tip.evenOddPow',tipVars:{},check:{type:'num',aVal:v1,bVal:v2}};
  }
  if(tier==='nei_alg'){
    const k=rnd(2,5);
    if(Math.random()<.5){
      return {aHtml:sup('x',2),bHtml:'x',givenKey:null,givenVars:null,ans:3,tipKey:'compare.tip.try01',tipVars:{},check:{type:'nei',w1:[4,2],w2:[0.25,0.5]}};
    }
    return {aHtml:`2x`,bHtml:`x + ${k}`,givenKey:null,givenVars:null,ans:3,tipKey:'compare.tip.tryPlug',tipVars:{a:0,b:k,c:k+2},check:{type:'nei',w1:[0,k],w2:[2*(k+2),(k+2)+k]}};
  }
  if(tier==='bigpow'){
    const p=pick([
      [sup(2,30),sup(3,20),8,9,'2³⁰ = (2³)¹⁰ = 8¹⁰, 3²⁰ = 9¹⁰','8','9'],
      [sup(2,40),sup(3,30),16,27,'2⁴⁰ = 16¹⁰, 3³⁰ = 27¹⁰','16','27'],
      [sup(4,15),sup(2,30),1,1,'4¹⁵ = (2²)¹⁵ = 2³⁰','4¹⁵','2³⁰'],
      [sup(9,10),sup(3,20),1,1,'9¹⁰ = (3²)¹⁰ = 3²⁰','9¹⁰','3²⁰'],
      [sup(5,20),sup(2,40),25,16,'5²⁰ = 25¹⁰, 2⁴⁰ = 16¹⁰','25','16']
    ]);
    return {aHtml:p[0],bHtml:p[1],givenKey:null,givenVars:null,ans:ansOf(p[2],p[3]),tipKey:'compare.tip.sameExp',tipVars:{lhs:p[5],rhs:p[6]},check:{type:'num',aVal:p[2],bVal:p[3]}};
  }
  if(tier==='alg_bound'){
    if(Math.random()<.5){
      return {aHtml:sup('x',2),bHtml:'x',givenKey:'compare.given.gt1',givenVars:null,ans:0,tipKey:'compare.tip.gt1',tipVars:{},check:{type:'num',aVal:4,bVal:2}};
    }
    return {aHtml:sup('x',2),bHtml:'x',givenKey:'compare.given.bt01',givenVars:null,ans:1,tipKey:'compare.tip.bt01',tipVars:{},check:{type:'num',aVal:0.25,bVal:0.5}};
  }
  if(tier==='rect_trap'){
    const p=rnd(4,7)*4;
    return {aHtml:null,aKey:'compare.val.area',bHtml:`${(p/4)*(p/4)-1}`,bKey:null,givenKey:'compare.given.perim',givenVars:{p},ans:3,tipKey:'compare.tip.rectArea',tipVars:{p},check:{type:'nei',w1:[(p/4)*(p/4),(p/4)*(p/4)-1],w2:[p/2-1,(p/4)*(p/4)-1]}};
  }
  // nei_trap: a > b => a^2 vs b^2
  return {aHtml:sup('a',2),aKey:null,bHtml:sup('b',2),bKey:null,givenKey:'compare.given.agtb',givenVars:null,ans:3,tipKey:'compare.tip.negSq',tipVars:{},check:{type:'nei',w1:[9,4],w2:[1,4]}};
}
```

Create `src/games/compare/index.js`:
```js
import {questionGame} from '../../kit/ask.js';
import {genCompare} from './generator.js';

const CHOICE_KEYS=['compare.opt.a','compare.opt.b','compare.opt.eq','compare.opt.nei'];

export default {
  id:'compare',zone:'logic',name:'game.compare.name',icon:'⚖️',color:'#06b6d4',trains:'game.compare.trains',how:'game.compare.how',
  start:questionGame({
    max:15,sel:'.ob2',
    info:(n,max,t)=>t('compare.round',{n,max}),
    generate:genCompare,
    say:(_,t)=>[t('compare.say')],
    render:(stage,q,ctx)=>{
      const t=ctx.t;
      const given=q.givenKey?`<div class="cmp-given">${t(q.givenKey,q.givenVars)}</div>`:'';
      const aTxt=q.aKey?t(q.aKey):q.aHtml;
      const bTxt=q.bKey?t(q.bKey):q.bHtml;
      stage.innerHTML=`${given}<div class="cmp-wrap"><div class="cmp-box"><small>${t('compare.valA')}</small><b class="cmp-val" dir="ltr">${aTxt}</b></div><div class="cmp-box"><small>${t('compare.valB')}</small><b class="cmp-val" dir="ltr">${bTxt}</b></div></div><div class="opts4">${CHOICE_KEYS.map((k,i)=>`<button class="ob2 cmp-opt" data-i="${i}">${t(k)}</button>`).join('')}</div>`;
    },
    answerIndex:q=>q.ans,
    time:sk=>Math.max(7000,18000-sk*800),
    msgs:t=>({yes:t('msg.yes'),slow:t('msg.timesUp'),no:t('msg.notQuite')}),
    holds:{hold:550,holdNo:1000},
    tip:(q,t)=>t(q.tipKey,q.tipVars)
  })
};
```

Add `compare.*` keys to `src/i18n/en.js` and `src/i18n/ar.js`:
- `game.compare.name`: `'Compare Clash'` / `'المقارنة الكمية'`
- `game.compare.trains`: `'GAT quantitative comparison'` / `'المقارنة الكمية (قدرات)'`
- `game.compare.how`: `'Compare <b>Value A</b> and <b>Value B</b>. Pick which is greater, whether they are equal, or if there is <b>not enough info</b> to decide.'` / `'قارن بين <b>القيمة الأولى</b> و<b>القيمة الثانية</b>. اختر أيهما أكبر، أم متساويتان، أم أن <b>المعطيات غير كافية</b>.'`
- `compare.round`: `'Round {n}/{max}'` / `'الجولة {n}/{max}'`
- `compare.say`: `'⚖️ Compare Value A and Value B'` / `'⚖️ قارن بين القيمة الأولى والثانية'`
- `compare.valA`: `'Value A'` / `'القيمة الأولى'`
- `compare.valB`: `'Value B'` / `'القيمة الثانية'`
- `compare.val.area`: `'Area'` / `'المساحة'`
- `compare.opt.a`: `'A > B'` / `'الأولى أكبر'`
- `compare.opt.b`: `'B > A'` / `'الثانية أكبر'`
- `compare.opt.eq`: `'A = B'` / `'متساويتان'`
- `compare.opt.nei`: `'Not enough info'` / `'المعطيات غير كافية'`
- `compare.given.gt1`: `'Given: x > 1'` / `'المعطى: x > 1'`
- `compare.given.bt01`: `'Given: 0 < x < 1'` / `'المعطى: 0 < x < 1'`
- `compare.given.agtb`: `'Given: a > b'` / `'المعطى: a > b'`
- `compare.given.perim`: `'Rectangle perimeter = {p}'` / `'محيط المستطيل = {p}'`
- `compare.tip.mul`: `'Shortcut: {x} × {y} = {p}'` / `'تلميح: {x} × {y} = {p}'`
- `compare.tip.half`: `'Half of {w} is {h}'` / `'نصف {w} يساوي {h}'`
- `compare.tip.sum`: `'{x} + {y} = {p}'` / `'{x} + {y} = {p}'`
- `compare.tip.cross`: `'Cross-multiply: {n1}×{d2} = {L} vs {n2}×{d1} = {R}'` / `'اضرب تبادلياً: {n1}×{d2} = {L} مقابل {n2}×{d1} = {R}'`
- `compare.tip.dec`: `'{n}/{d} = {pct}%'` / `'{n}/{d} = {pct}%'`
- `compare.tip.pct`: `'Compare values: {v1} vs {v2}'` / `'قارن القيمتين: {v1} مقابل {v2}'`
- `compare.tip.squareBoth`: `'Square both positive sides: {a} vs {b}'` / `'ربّع الطرفين الموجبين: {a} مقابل {b}'`
- `compare.tip.powVal`: `'{b}^{e} = {v}'` / `'{b}^{e} = {v}'`
- `compare.tip.evenOddPow`: `'Even power of a negative number is positive; odd power stays negative.'` / `'الأس الزوجي للسالب موجب، والأس الفردي يبقى سالباً.'`
- `compare.tip.try01`: `'Try x = 2 (A > B) and x = 0.5 (B > A) → Not enough info.'` / `'جرّب x = 2 و x = 0.5 ← تختلف النتيجة، فالمعطيات غير كافية.'`
- `compare.tip.tryPlug`: `'Try x = {a} (B > A) and x = {c} (A > B) → Not enough info.'` / `'جرّب x = {a} و x = {c} ← تتغير الإجابة، فالمعطيات غير كافية.'`
- `compare.tip.sameExp`: `'Match exponents: compare bases {lhs} vs {rhs}'` / `'وحّد الأسس ثم قارن الأساسين: {lhs} مقابل {rhs}'`
- `compare.tip.gt1`: `'When x > 1, multiplying by x makes x² strictly larger than x.'` / `'عندما x > 1 فإن x² أكبر دائماً من x.'`
- `compare.tip.bt01`: `'For fractions between 0 and 1, squaring makes the number smaller (0.5² = 0.25).'` / `'للكسور بين 0 و 1، التربيع يصغّر القيمة (0.5² = 0.25).'`
- `compare.tip.rectArea`: `'Same perimeter {p} can give thin rectangles with tiny area or nearly square ones.'` / `'نفس المحيط {p} يعطي مساحات مختلفة حسب الأبعاد.'`
- `compare.tip.negSq`: `'Try (a=3, b=2) vs (a=1, b=-2) → Not enough info.'` / `'جرّب (3 و 2) ثم (1 و 2-) ← تتبدل المقارنة، فالمعطيات غير كافية.'`

Add token-only `.cmp-*` styles to `styles/games.css`:
```css
.cmp-given{align-self:center;padding:var(--space-1) var(--space-3);border-radius:var(--radius-pill);background:var(--surface-2);border:1px solid var(--border);color:var(--on-surface);font-size:14px;font-weight:800;text-align:center}
.cmp-wrap{display:grid;grid-template-columns:1fr 1fr;gap:var(--space-3);margin-block:auto}
.cmp-box{display:flex;flex-direction:column;align-items:center;justify-content:center;gap:var(--space-2);padding:var(--space-4) var(--space-2);border-radius:var(--radius-lg);background:var(--surface);border:1px solid var(--border);box-shadow:var(--elev-2);min-height:112px;text-align:center}
.cmp-box small{color:var(--muted);font-size:13px;font-weight:700}
.cmp-val{font-size:clamp(24px,7vw,38px);font-weight:900;color:var(--on-surface)}
.cmp-opt{font-size:clamp(16px,4.4vw,22px);padding:var(--space-2);line-height:1.2}
```
And in `styles/rtl.css`:
```css
[dir=rtl] .cmp-given,[dir=rtl] .cmp-box small,[dir=rtl] .cmp-opt{letter-spacing:0}
```

- [ ] **Step 4: Run `npm test` + verify mutation bites**
Temporarily change `ansOf(p,b)` in `mul` to `0`, run `node --test test/compare.test.js` (must fail), revert, then run `npm test`.
Expected: PASS (22/22).

- [ ] **Step 5: Commit**
```bash
git add src/games/compare/ styles/games.css styles/rtl.css src/i18n/en.js src/i18n/ar.js test/compare.test.js
git commit -m "Add Compare Clash GAT quantitative comparison game"
```

#### Agent Prompt — Task W2
```text
Work in E:/coding-agents-files/CLAUDE-cowork/projects/learning-games/brain-arcade (branch feat/gat-quant).
Implement Task W2 in docs/superpowers/plans/2026-12-09-gat-quant-web.md:
- Create src/games/compare/generator.js and src/games/compare/index.js (pure generator returning i18n keys + check oracle/NEI witnesses; index.js uses questionGame with tip).
- Add compare.* keys to src/i18n/en.js and src/i18n/ar.js, token-only .cmp-* CSS in styles/games.css + RTL rules in styles/rtl.css.
- Create test/compare.test.js, confirm a broken formula fails the test, revert, and verify `npm test` passes.
Commit Task W2 when green.
```

---

### Task W3: Ratio Rush (`src/games/ratio/*`)

**Files:**
- Create: `src/games/ratio/generator.js`
- Create: `src/games/ratio/index.js`
- Create: `test/ratio.test.js`
- Modify: `styles/games.css`, `styles/rtl.css`, `src/i18n/en.js`, `src/i18n/ar.js`

**Interfaces:**
- Consumes: `rnd, pick, numOpts` (`src/kit/util.js`), `questionGame` (`src/kit/ask.js`)
- Produces:
  - `genRatio(sk) -> { promptKey, promptVars, visual: {pct, a, b}|null, suffix, answer, options, tipKey, tipVars, check }`
  - `export default { id:'ratio', zone:'logic', name:'game.ratio.name', icon:'🥧', color:'#14b8a6', trains:'game.ratio.trains', how:'game.ratio.how', start }`

- [ ] **Step 1: Write the failing test `test/ratio.test.js`**

```js
import {test} from 'node:test';
import assert from 'node:assert/strict';
import {genRatio} from '../src/games/ratio/generator.js';
import en from '../src/i18n/en.js';
import ar from '../src/i18n/ar.js';

const levels=[1,2,3,3.5,4,5,6,7,8,9,10,11,12,13,14];

test('genRatio generates 4 distinct options and exact integer answers across levels 1..14',()=>{
  for(const sk of levels){
    for(let i=0;i<200;i++){
      const q=genRatio(sk);
      assert.equal(q.options.length,4);
      assert.equal(new Set(q.options).size,4,`dup opts @${sk}: ${q.options}`);
      assert.ok(q.options.includes(q.answer),`ans missing @${sk}`);
      assert.ok(Number.isInteger(q.check.expected),`non-integer @${sk}: ${q.check.expected}`);
      assert.equal(String(q.check.expected)+(q.suffix||''),q.answer);
      assert.ok(Object.hasOwn(en,q.promptKey)&&Object.hasOwn(ar,q.promptKey),`missing promptKey ${q.promptKey}`);
      assert.ok(Object.hasOwn(en,q.tipKey)&&Object.hasOwn(ar,q.tipKey),`missing tipKey ${q.tipKey}`);
    }
  }
});
```

- [ ] **Step 2: Run test to verify it fails**

Run: `node --test test/ratio.test.js`
Expected: FAIL (`ERR_MODULE_NOT_FOUND`).

- [ ] **Step 3: Implement `src/games/ratio/generator.js`, `src/games/ratio/index.js`, i18n keys, and CSS**

Create `src/games/ratio/generator.js`:
```js
import {rnd,pick,numOpts} from '../../kit/util.js';

const fmt=(val,step,suffix='')=>{
  const opts=numOpts(val,step).map(v=>`${v}${suffix}`);
  return {answer:`${val}${suffix}`,options:opts};
};

export function genRatio(sk){
  const kind=sk<4?pick(['pctOf','avg3']):sk<7?pick(['discount','split','whatPct']):sk<10?pick(['prop','missingAvg','revPct']):pick(['succPct','invProp','ratioDiff']);

  if(kind==='pctOf'){
    const p=pick([10,20,25,50,75]),base=p===75?rnd(1,6)*20:rnd(2,12)*10,ans=(p*base)/100;
    return {promptKey:'ratio.q.pctOf',promptVars:{p,w:base},visual:{pct:p},suffix:'',...fmt(ans,5),tipKey:'ratio.tip.pctOf',tipVars:{p,w:base,ans},check:{expected:ans}};
  }
  if(kind==='avg3'){
    const m=rnd(6,25),d1=rnd(1,5),d2=rnd(1,5),a=m-d1,b=m+d2,c=m*3-a-b;
    return {promptKey:'ratio.q.avg3',promptVars:{a,b,c},visual:null,suffix:'',...fmt(m,2),tipKey:'ratio.tip.avg3',tipVars:{sum:a+b+c,ans:m},check:{expected:m}};
  }
  if(kind==='discount'){
    const p=pick([10,20,25,30]),w=rnd(2,10)*20,off=(p*w)/100,ans=w-off;
    return {promptKey:'ratio.q.discount',promptVars:{p,w},visual:{pct:100-p},suffix:'',...fmt(ans,10),tipKey:'ratio.tip.discount',tipVars:{p,w,off,ans},check:{expected:ans}};
  }
  if(kind==='split'){
    const a=rnd(1,5),b=rnd(2,6);if(a===b)return genRatio(sk);
    const unit=rnd(2,9),tot=(a+b)*unit,ans=a*unit;
    return {promptKey:'ratio.q.split',promptVars:{a,b,tot},visual:{a,b},suffix:'',...fmt(ans,unit),tipKey:'ratio.tip.split',tipVars:{a,b,sum:a+b,unit,ans},check:{expected:ans}};
  }
  if(kind==='whatPct'){
    const w=pick([20,25,40,50,80,100]),p=pick([10,15,20,25,30,40,50,60,75,80]);
    if((p*w)%100!==0)return genRatio(sk);
    const part=(p*w)/100;
    return {promptKey:'ratio.q.whatPct',promptVars:{part,w},visual:{pct:p},suffix:'%',...fmt(p,5,'%'),tipKey:'ratio.tip.whatPct',tipVars:{part,w,p},check:{expected:p}};
  }
  if(kind==='prop'){
    const a=rnd(2,6),k=rnd(3,9),b=a*k,c=rnd(a+1,a+6),ans=c*k;
    return {promptKey:'ratio.q.prop',promptVars:{a,b,c},visual:null,suffix:'',...fmt(ans,k),tipKey:'ratio.tip.prop',tipVars:{a,b,k,c,ans},check:{expected:ans}};
  }
  if(kind==='missingAvg'){
    const m=rnd(10,25),a=rnd(m-6,m+4),b=rnd(m-6,m+4),c=m*3-a-b;
    return {promptKey:'ratio.q.missingAvg',promptVars:{a,b,m},visual:null,suffix:'',...fmt(c,3),tipKey:'ratio.tip.missingAvg',tipVars:{m,sum3:m*3,sum2:a+b,ans:c},check:{expected:c}};
  }
  if(kind==='revPct'){
    const p=pick([20,25,50]),ans=rnd(2,12)*10,part=(p*ans)/100;
    return {promptKey:'ratio.q.revPct',promptVars:{p,part},visual:{pct:p},suffix:'',...fmt(ans,10),tipKey:'ratio.tip.revPct',tipVars:{p,part,mult:100/p,ans},check:{expected:ans}};
  }
  if(kind==='succPct'){
    const p=pick([10,20,30]),net=(100+p)*(100-p)/100-100;
    return {promptKey:'ratio.q.succPct',promptVars:{p},visual:null,suffix:'%',...fmt(net,2,'%'),tipKey:'ratio.tip.succPct',tipVars:{p,afterUp:100+p,afterDown:100+net,net},check:{expected:net}};
  }
  if(kind==='invProp'){
    const pairs=[[6,8,4,12],[4,9,6,6],[3,8,6,4],[5,6,3,10],[8,6,12,4]];
    const [w1,d1,w2,d2]=pick(pairs);
    return {promptKey:'ratio.q.invProp',promptVars:{w1,d1,w2},visual:null,suffix:'',...fmt(d2,2),tipKey:'ratio.tip.invProp',tipVars:{w1,d1,prod:w1*d1,w2,ans:d2},check:{expected:d2}};
  }
  // ratioDiff
  const a=rnd(2,5),b=a+rnd(1,4),unit=rnd(3,9),diff=(b-a)*unit,ans=a*unit;
  return {promptKey:'ratio.q.ratioDiff',promptVars:{a,b,diff},visual:{a,b},suffix:'',...fmt(ans,unit),tipKey:'ratio.tip.ratioDiff',tipVars:{a,b,d:b-a,unit,ans},check:{expected:ans}};
}
```

Create `src/games/ratio/index.js`:
```js
import {questionGame} from '../../kit/ask.js';
import {genRatio} from './generator.js';

function renderVisual(v){
  if(!v)return '';
  if(typeof v.pct==='number'){
    return `<div class="ratio-bar" dir="ltr"><i style="width:${Math.max(0,Math.min(100,v.pct))}%"></i></div>`;
  }
  const tot=v.a+v.b;
  return `<div class="ratio-bar" dir="ltr"><i style="width:${(v.a/tot*100).toFixed(1)}%"></i></div>`;
}

export default {
  id:'ratio',zone:'logic',name:'game.ratio.name',icon:'🥧',color:'#14b8a6',trains:'game.ratio.trains',how:'game.ratio.how',
  start:questionGame({
    max:15,sel:'.ob2',
    info:(n,max,t)=>t('ratio.round',{n,max}),
    generate:genRatio,
    say:(_,t)=>[t('ratio.say')],
    render:(stage,q,ctx)=>{
      const prompt=ctx.t(q.promptKey,q.promptVars);
      stage.innerHTML=`<div class="ratio-card"><p class="ratio-prompt">${prompt}</p>${renderVisual(q.visual)}</div><div class="opts4" dir="ltr">${q.options.map((o,i)=>`<button class="ob2" data-i="${i}">${o}</button>`).join('')}</div>`;
    },
    answerIndex:q=>q.options.indexOf(q.answer),
    time:sk=>Math.max(8000,20000-sk*850),
    msgs:t=>({yes:t('msg.yes'),slow:t('msg.timesUp'),no:t('msg.notQuite')}),
    holds:{hold:550,holdNo:1000},
    tip:(q,t)=>t(q.tipKey,q.tipVars)
  })
};
```

Add `ratio.*` keys to `src/i18n/en.js` and `src/i18n/ar.js` (and `.ratio-*` styles to `styles/games.css` + `styles/rtl.css`).

- [ ] **Step 4: Run `npm test` + verify mutation bites**
Temporarily change `ans=(p*base)/100` to `+1`, verify `node --test test/ratio.test.js` fails, revert, run `npm test`.

- [ ] **Step 5: Commit**
```bash
git add src/games/ratio/ styles/games.css styles/rtl.css src/i18n/en.js src/i18n/ar.js test/ratio.test.js
git commit -m "Add Ratio Rush GAT percentages, ratios and proportions game"
```

#### Agent Prompt — Task W3
```text
Work in E:/coding-agents-files/CLAUDE-cowork/projects/learning-games/brain-arcade (branch feat/gat-quant).
Implement Task W3 in docs/superpowers/plans/2026-12-09-gat-quant-web.md:
- Create src/games/ratio/generator.js and src/games/ratio/index.js (all 4 Lv 1–14 tiers, integer answers, 4 distinct options, .ratio-card/.ratio-bar, tip callback).
- Add all ratio.* keys to src/i18n/en.js and src/i18n/ar.js, token-only .ratio-* styles in styles/games.css + styles/rtl.css.
- Create test/ratio.test.js, verify mutation check fails & reverts, run `npm test`.
Commit Task W3 when green.
```

---

### Task W4: Shape Sense (`src/games/geo/*`)

**Files:**
- Create: `src/games/geo/generator.js`
- Create: `src/games/geo/index.js`
- Create: `test/geo.test.js`
- Modify: `styles/games.css`, `styles/rtl.css`, `src/i18n/en.js`, `src/i18n/ar.js`

**Interfaces:**
- Consumes: `rnd, pick, numOpts` (`src/kit/util.js`), `questionGame` (`src/kit/ask.js`)
- Produces:
  - `genGeo(sk) -> { kind, params, promptKey, promptVars, answer, options, tipKey, tipVars, check }`
  - `export default { id:'geo', zone:'logic', name:'game.geo.name', icon:'📐', color:'#6366f1', trains:'game.geo.trains', how:'game.geo.how', start }`

- [ ] **Step 1: Write the failing test `test/geo.test.js`**

```js
import {test} from 'node:test';
import assert from 'node:assert/strict';
import {genGeo} from '../src/games/geo/generator.js';
import en from '../src/i18n/en.js';
import ar from '../src/i18n/ar.js';

const levels=[1,2,3,3.5,4,5,6,7,8,9,10,11,12,13,14];

test('genGeo emits valid geometry puzzles, 4 distinct options, and i18n keys across levels 1..14',()=>{
  for(const sk of levels){
    for(let i=0;i<200;i++){
      const q=genGeo(sk);
      assert.equal(q.options.length,4);
      assert.equal(new Set(q.options).size,4,`dup opts @${sk}: ${q.options}`);
      assert.ok(q.options.includes(q.answer),`ans missing @${sk}`);
      assert.ok(Object.hasOwn(en,q.promptKey)&&Object.hasOwn(ar,q.promptKey),`missing promptKey ${q.promptKey}`);
      assert.ok(Object.hasOwn(en,q.tipKey)&&Object.hasOwn(ar,q.tipKey),`missing tipKey ${q.tipKey}`);
      if(q.kind==='tri_ang'){assert.ok(q.params.a>0&&q.params.b>0&&q.params.a+q.params.b<180)}
      if(q.kind==='pyth'){assert.equal(q.params.a*q.params.a+q.params.b*q.params.b,q.params.c*q.params.c)}
      if(q.kind==='line_ang'){assert.ok(q.params.a>10&&q.params.a<170)}
    }
  }
});
```

- [ ] **Step 2: Run test to verify it fails**

Run: `node --test test/geo.test.js`
Expected: FAIL (`ERR_MODULE_NOT_FOUND`).

- [ ] **Step 3: Implement `src/games/geo/generator.js`, `src/games/geo/index.js`, i18n keys, and CSS**

- Kinds in `generator.js`:
  - Lv 1–3: `rect_area`, `rect_perim`, `line_ang` (`180 - a`)
  - Lv 4–6: `tri_ang` (`180 - a - b`), `right_tri` (`a*b/2`, even `a`), `grid_frac` (`shaded` of `rows*cols` -> clean `%` via `rows*cols` in `{4, 5, 10}`)
  - Lv 7–9: `ext_ang` (`a + b`), `iso_ang` (vertex `v` given, find base `(180 - v)/2` with even `v`), `par_ang` (alternate/co-interior `a` or `180 - a`), `frame` (`W*H - w*h` with `W > w`, `H > h`)
  - Lv 10–14: `pyth` (`[3,4,5],[6,8,10],[5,12,13],[9,12,15],[8,15,17]`), `inscribed_tri` (`w*h/2` inside `w×h` rectangle), `circle_sq` (circle radius `r` inscribed in `2r×2r` square → area `r*r + 'π'`)
- Inline SVG renderer in `index.js`: renders `<svg class="geo-svg" viewBox="0 0 240 160" dir="ltr" aria-hidden="true">...</svg>` using CSS classes `.geo-shape`, `.geo-fill`, `.geo-lbl`, `.geo-aux` styled via `--on-surface`, `--primary`, `--primary-2`, `--surface-2` tokens, and `max-height: 30dvh` so landscape `812×375` stays unclipped.
- Add `geo.*` keys to `en.js` and `ar.js`.

- [ ] **Step 4: Run `npm test` + verify mutation bites**
Break `180 - a` in `line_ang`, verify `test/geo.test.js` or assertion fails (add numeric check `q.check.expected === 180 - q.params.a` in `test/geo.test.js` so mutation is guaranteed to bite), revert, run `npm test`.

- [ ] **Step 5: Commit**
```bash
git add src/games/geo/ styles/games.css styles/rtl.css src/i18n/en.js src/i18n/ar.js test/geo.test.js
git commit -m "Add Shape Sense GAT geometry shortcuts game"
```

#### Agent Prompt — Task W4
```text
Work in E:/coding-agents-files/CLAUDE-cowork/projects/learning-games/brain-arcade (branch feat/gat-quant).
Implement Task W4 in docs/superpowers/plans/2026-12-09-gat-quant-web.md:
- Create src/games/geo/generator.js (all 4 Lv 1–14 tiers with check values) and src/games/geo/index.js (inline SVG viewBox="0 0 240 160" dir="ltr" using CSS tokens only, max-height 30dvh, tip callback).
- Add all geo.* keys to src/i18n/en.js and src/i18n/ar.js, token-only .geo-* CSS in styles/games.css + styles/rtl.css.
- Create test/geo.test.js verifying geometry bounds, oracle answers, and i18n keys; prove mutation bites; run `npm test`.
Commit Task W4 when green.
```

---

### Task W5: Power Trick (`src/games/power/*`)

**Files:**
- Create: `src/games/power/generator.js`
- Create: `src/games/power/index.js`
- Create: `test/power.test.js`
- Modify: `styles/games.css`, `styles/rtl.css`, `src/i18n/en.js`, `src/i18n/ar.js`

**Interfaces:**
- Consumes: `rnd, pick, shuffle, numOpts` (`src/kit/util.js`), `questionGame` (`src/kit/ask.js`)
- Produces:
  - `genPower(sk) -> { exprHtml, promptKey, promptVars, answer, options, tipKey, tipVars, check }`
  - `export default { id:'power', zone:'logic', name:'game.power.name', icon:'⚡', color:'#f59e0b', trains:'game.power.trains', how:'game.power.how', start }`

- [ ] **Step 1: Write the failing test `test/power.test.js`**

```js
import {test} from 'node:test';
import assert from 'node:assert/strict';
import {genPower} from '../src/games/power/generator.js';
import en from '../src/i18n/en.js';
import ar from '../src/i18n/ar.js';

const modPow=(b,e,m)=>{let r=1n,x=BigInt(b)%BigInt(m),p=BigInt(e);while(p>0n){if(p&1n)r=(r*x)%BigInt(m);x=(x*x)%BigInt(m);p>>=1n}return Number(r)};
const levels=[1,2,3,3.5,4,5,6,7,8,9,10,11,12,13,14];

test('genPower produces exact answers, BigInt-verified modular/units problems, and 4 unique options',()=>{
  for(const sk of levels){
    for(let i=0;i<200;i++){
      const q=genPower(sk);
      assert.equal(q.options.length,4);
      assert.equal(new Set(q.options).size,4,`dup opts @${sk}: ${q.options}`);
      assert.ok(q.options.includes(q.answer),`ans missing @${sk}`);
      assert.ok(Object.hasOwn(en,q.promptKey)&&Object.hasOwn(ar,q.promptKey),`missing promptKey ${q.promptKey}`);
      assert.ok(Object.hasOwn(en,q.tipKey)&&Object.hasOwn(ar,q.tipKey),`missing tipKey ${q.tipKey}`);
      if(q.check.type==='modpow'){
        assert.equal(Number(q.answer),modPow(q.check.base,q.check.exp,q.check.mod));
      }else if(q.check.type==='div'){
        const ansNum=Number(q.answer);
        assert.equal(ansNum%q.check.divisor,0);
        for(const o of q.options){
          if(o!==q.answer)assert.notEqual(Number(o)%q.check.divisor,0);
        }
      }else{
        assert.equal(q.answer,String(q.check.expected));
      }
    }
  }
});
```

- [ ] **Step 2: Run test to verify it fails**

Run: `node --test test/power.test.js`
Expected: FAIL (`ERR_MODULE_NOT_FOUND`).

- [ ] **Step 3: Implement `src/games/power/generator.js`, `src/games/power/index.js`, i18n keys, and CSS**

- Kinds in `generator.js`:
  - Lv 1–3: `sq` (`n²` for `2..12`), `sqrt` (`√(n²)`), `sq_sum` (`a² + b²` or `√a² + √b²`)
  - Lv 4–6: `exp_law` (`bᵃ × bᶜ = b^?` or `bᵃ ÷ bᶜ = b^?`, answer `b^(a±c)` formatted with `<sup>`), `div` ("Which number is divisible by 9 / 3 / 4?" — 1 divisible + 3 non-divisible)
  - Lv 7–9: `diff_sq` (`a² − b²` where `a − b ∈ {1, 2}`), `add_pow` (`2ⁿ + 2ⁿ = 2^(n+1)`), `root_simp` (`√(k²·m) ÷ √m = k` or `√(a²·b²) = a·b`)
  - Lv 10–14: `units` (units digit of `b^e`, verified by `modPow(b, e, 10)`), `factor_pow` (`(2ⁿ + 2ⁿ) ÷ 2^(n-1) = 4` or `(3ⁿ + 3ⁿ + 3ⁿ) ÷ 3^(n-1) = 9`), `mod_rem` (`b^e mod 5` or `(102 × 104) mod 5`), `sq_id` (`a² + 2ab + b² = (a+b)²`)
- Add `power.*` keys to `en.js` and `ar.js`, `.pow-expr` styles to `styles/games.css` and `styles/rtl.css`.

- [ ] **Step 4: Run `npm test` + verify mutation bites**
Break `diff_sq`, run `node --test test/power.test.js` (must fail), revert, run `npm test`.

- [ ] **Step 5: Commit**
```bash
git add src/games/power/ styles/games.css styles/rtl.css src/i18n/en.js src/i18n/ar.js test/power.test.js
git commit -m "Add Power Trick GAT exponents, roots and number-sense game"
```

#### Agent Prompt — Task W5
```text
Work in E:/coding-agents-files/CLAUDE-cowork/projects/learning-games/brain-arcade (branch feat/gat-quant).
Implement Task W5 in docs/superpowers/plans/2026-12-09-gat-quant-web.md:
- Create src/games/power/generator.js (all 4 Lv 1–14 tiers with check objects) and src/games/power/index.js (questionGame with tip).
- Add all power.* keys to src/i18n/en.js and src/i18n/ar.js, token-only .pow-expr CSS in styles/games.css + styles/rtl.css.
- Create test/power.test.js (incl. BigInt modPow oracle and divisibility uniqueness), confirm mutation bites, run `npm test`.
Commit Task W5 when green.
```

---

### Task W6: Registry, `__BA`, Cross-Game Audit & Full Verification

**Files:**
- Modify: `src/games/registry.js`
- Modify: `src/main.js`
- Modify: `test/zones.test.js:21,33`
- Create: `test/gat.test.js`

**Interfaces:**
- Consumes: `compare`, `ratio`, `geo`, `power` default exports + `genCompare`, `genRatio`, `genGeo`, `genPower`
- Produces: Logic Mountain = 7 games (`['pattern','math','lights','compare','ratio','geo','power']`), `window.__BA` includes all 4 generators

- [ ] **Step 1: Write `test/gat.test.js` and update `test/zones.test.js`**

Update `test/zones.test.js` lines 21 and 33:
```js
  assert.deepEqual(gamesIn('logic',GAMES).map(g=>g.id),['pattern','math','lights','compare','ratio','geo','power']);
...
  assert.deepEqual(zoneStats('logic',GAMES,{skill:{},runs:{}}),{total:7,played:0,level:3});
```

Create `test/gat.test.js` checking all 4 generators across levels `1..14` (`300` runs/level) interpolate `promptKey`, `givenKey`, and `tipKey` cleanly in BOTH `en` and `ar` with zero unresolved `{...}` tokens, plus checking `src/` has zero `??`/`?.`/`??=` and `styles/*.css` (except `tokens.css`) have zero raw hex/rgba:
```js
import {test} from 'node:test';
import assert from 'node:assert/strict';
import fs from 'node:fs';
import path from 'node:path';
import {fileURLToPath} from 'node:url';
import {genCompare} from '../src/games/compare/generator.js';
import {genRatio} from '../src/games/ratio/generator.js';
import {genGeo} from '../src/games/geo/generator.js';
import {genPower} from '../src/games/power/generator.js';
import {t,setLang,getLang} from '../src/i18n/index.js';

const ROOT=path.resolve(path.dirname(fileURLToPath(import.meta.url)),'..');
const levels=[1,2,3,3.5,4,5,6,7,8,9,10,11,12,13,14];

test('all 4 GAT generators emit complete EN and AR i18n keys with no unresolved placeholders',()=>{
  const prev=getLang();
  try{
    for(const lang of ['en','ar']){
      setLang(lang);
      for(const sk of levels){
        for(let i=0;i<50;i++){
          for(const [name,q] of [['compare',genCompare(sk)],['ratio',genRatio(sk)],['geo',genGeo(sk)],['power',genPower(sk)]]){
            if(q.promptKey){const s=t(q.promptKey,q.promptVars);assert.ok(!/\{\w+\}/.test(s),`${name} ${lang} prompt ${q.promptKey}: ${s}`)}
            if(q.givenKey){const s=t(q.givenKey,q.givenVars);assert.ok(!/\{\w+\}/.test(s),`${name} ${lang} given ${q.givenKey}: ${s}`)}
            const tip=t(q.tipKey,q.tipVars);
            assert.ok(tip&&!/\{\w+\}/.test(tip),`${name} ${lang} tip ${q.tipKey}: ${tip}`);
          }
        }
      }
    }
  }finally{setLang(prev)}
});

test('styles (except tokens.css) contain no raw hex/rgba and src/ avoids modern ES2020+ nullish/optional chaining',()=>{
  for(const f of ['styles/base.css','styles/games.css','styles/rtl.css']){
    const s=fs.readFileSync(path.join(ROOT,f),'utf8');
    assert.equal(s.match(/#[0-9a-fA-F]{3,8}|rgba?\([^)]+\)/g),null,`raw color in ${f}`);
  }
  const stack=[path.join(ROOT,'src')];
  while(stack.length){
    const dir=stack.pop();
    for(const e of fs.readdirSync(dir,{withFileTypes:true})){
      const p=path.join(dir,e.name);
      if(e.isDirectory())stack.push(p);
      else if(e.name.endsWith('.js')){
        const s=fs.readFileSync(p,'utf8');
        assert.equal(/\?\?=|\?\.[a-zA-Z_$(\[]|\?\?[^=]/.test(s),false,`unsupported syntax in ${p}`);
      }
    }
  }
});
```

- [ ] **Step 2: Run tests to verify `test/zones.test.js` fails before registration**

Run: `npm test`
Expected: FAIL (`gamesIn('logic', GAMES)` still returns 3 games).

- [ ] **Step 3: Register games in `src/games/registry.js` and expose generators in `src/main.js`**

Update `src/games/registry.js`: import `compare`, `ratio`, `geo`, `power` and append them to `GAMES` (`[mem,clash,pattern,catchGame,odd,mirror,math,lights,compare,ratio,geo,power]`).
Update `src/main.js`: import `genCompare`, `genRatio`, `genGeo`, `genPower` and include them on `window.__BA`.

- [ ] **Step 4: Run `npm test` and browser verification**

Run: `npm test` (Expected: ALL suites pass).
Serve with `python -m http.server 8765`, open in Chrome if remote debugging is enabled, and verify:
- Logic Mountain displays 7 games (`Y/7 played` updates accurately)
- Play each of the 4 games in EN & AR, light & dark, `375×812` portrait & `812×375` landscape
- Mistake shows `.tip-box` + `#tipNext`, final life shows `See results` / `عرض النتيجة` before results modal, `#quit` mid-tip restores `startSkill`
- Zero horizontal scroll, `>= 44×44 px` controls, zero console errors.

- [ ] **Step 5: Commit**
```bash
git add src/games/registry.js src/main.js test/zones.test.js test/gat.test.js
git commit -m "Register 4 GAT Quantitative games in Logic Mountain and add cross-game tests"
```

#### Agent Prompt — Task W6
```text
Work in E:/coding-agents-files/CLAUDE-cowork/projects/learning-games/brain-arcade (branch feat/gat-quant).
Implement Task W6 in docs/superpowers/plans/2026-12-09-gat-quant-web.md:
- Update src/games/registry.js (add compare, ratio, geo, power) and src/main.js (expose genCompare, genRatio, genGeo, genPower on window.__BA).
- Update test/zones.test.js for 7 Logic Mountain games and add test/gat.test.js.
- Run `npm test` (confirm all suites pass) and verify in browser if Chrome DevTools is available.
Commit Task W6 when green.
```

---

### Shared Orchestrator Review Prompt (run between every task)
```text
Review uncommitted/latest changes for Task <N> in E:/coding-agents-files/CLAUDE-cowork/projects/learning-games/brain-arcade against docs/superpowers/specs/2026-12-09-gat-quant-design.md and docs/superpowers/plans/2026-12-09-gat-quant-web.md.
Check: (1) requirements & interfaces match; (2) existing 8 games untouched; (3) async run/quit races, NEI witness soundness, integer/BigInt accuracy, SVG landscape cap, missing i18n keys, explicit .js exact-case imports, no ??/?. syntax, zero raw hex/rgba in CSS; (4) `npm test` passes.
Report ranked findings with file:line and a concrete failing case. Do not edit files.
```
