import {sleep} from './util.js';
/* One timed multiple-choice question: waits for a tap on `sel` or the timeout, marks right/wrong, scores it,
   shows the banner text and holds `hold`/`holdNo` ms. Returns false when the run is over (quit or out of lives). */
export async function ask(ctx,sel,ans,ms,{yes='',slow,no,hold,holdNo}){
  const {stage,alive:live}=ctx,t0=performance.now();
  const res=await new Promise(r=>{ctx.startTimer(ms,()=>r(-1));stage.onclick=e=>{const b=e.target.closest(sel);if(b)r(+b.dataset.i)}});
  stage.onclick=null;ctx.stopTimer();if(!live())return false;
  const btns=[...stage.querySelectorAll(sel)];btns[ans].classList.add('right');
  if(res===ans){ctx.good(Math.round(10*(1-(performance.now()-t0)/ms)));if(yes)ctx.say(yes,'ok');await sleep(hold);return live()}
  if(res>=0)btns[res].classList.add('wrong');
  ctx.say(res<0?slow:no,'bad');if(ctx.bad())return false;await sleep(holdNo);return live();
}

/* The loop shared by the five question games. generate(sk,st) makes one question (st is per-run scratch state),
   say(q) -> [text,cssClass?] sets the banner, render(stage,q) draws it, answerIndex(q) is the right button, time(sk,q) the limit in ms. */
export function questionGame({generate,render,sel,answerIndex,time,msgs,holds,max,label,say}){
  return async function start(ctx){
    const {stage,alive}=ctx,st={};let n=0;
    while(alive()&&n<max){
      n++;ctx.setInfo(`${label} ${n}/${max}`);
      const sk=ctx.skill(),q=generate(sk,st);
      ctx.say(...say(q));
      render(stage,q);
      if(!await ask(ctx,sel,answerIndex(q),time(sk,q),{...msgs,...holds}))return;
    }
    if(alive())ctx.finish();
  };
}
