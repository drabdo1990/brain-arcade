import {clamp} from './util.js';
import {$} from '../core/ui.js';
import {R} from '../core/run.js';
let tmr=0;
export function startTimer(ms,onEnd){
  stopTimer();const bar=$('#timer i'),t0=performance.now(),tok=R.token;
  (function f(now){
    if(!R||R.token!==tok||!R.active)return;
    const p=clamp((now-t0)/ms,0,1);bar.style.width=(100*(1-p))+'%';bar.classList.toggle('low',p>.7);
    if(p>=1){tmr=0;onEnd();return}
    tmr=requestAnimationFrame(f);
  })(t0);
}
export function stopTimer(){cancelAnimationFrame(tmr);tmr=0}
