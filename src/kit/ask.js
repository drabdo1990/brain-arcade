import {sleep,markBtn} from './util.js';
/* One timed multiple-choice question: waits for a tap on `sel` or the timeout, marks right/wrong, scores it,
   shows the banner text and holds `hold`/`holdNo` ms. Returns false when the run is over (quit or out of lives). */
export async function ask(ctx,sel,ans,ms,{yes='',slow,no,hold,holdNo}){
  const {stage,alive:live}=ctx,t0=performance.now();
  const res=await new Promise(r=>{ctx.startTimer(ms,()=>r(-1));stage.onclick=e=>{const b=e.target.closest(sel);if(b)r(+b.dataset.i)}});
  stage.onclick=null;ctx.stopTimer();if(!live())return false;
  const btns=[...stage.querySelectorAll(sel)];btns[ans].classList.add('right');markBtn(btns[ans],true);
  if(res===ans){ctx.good(Math.round(10*(1-(performance.now()-t0)/ms)));if(yes)ctx.say(yes,'ok');await sleep(hold);return live()}
  if(res>=0){btns[res].classList.add('wrong');markBtn(btns[res],false)}
  ctx.say(res<0?slow:no,'bad');if(ctx.bad())return false;await sleep(holdNo);return live();
}

/* The loop shared by the five question games. generate(sk,st,ctx) makes one question (st is per-run scratch state),
   info(n,max,t) builds the HUD label, say(q,t) -> [text,cssClass?] sets the banner, render(stage,q,ctx) draws it,
   answerIndex(q) is the right button, time(sk,q) the limit in ms, msgs(t) returns banner strings. */
export function questionGame({generate,render,sel,answerIndex,time,msgs,holds,max,info,say}){
  return async function start(ctx){
    const {stage,alive,t}=ctx,st={};let n=0;
    while(alive()&&n<max){
      n++;ctx.setInfo(info(n,max,t));
      const sk=ctx.skill(),q=generate(sk,st,ctx);
      ctx.say(...say(q,t));
      render(stage,q,ctx);
      const m=typeof msgs==='function'?msgs(t):msgs;
      if(!await ask(ctx,sel,answerIndex(q),time(sk,q),{...m,...holds}))return;
    }
    if(alive())ctx.finish();
  };
}
