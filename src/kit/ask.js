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
  if(next){next.focus();if(next.scrollIntoView)next.scrollIntoView({block:'nearest'});await new Promise(r=>{next.onclick=()=>{next.onclick=null;r()}})}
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
