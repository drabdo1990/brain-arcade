import {save} from './store.js';
/* sound & buzz */
let actx=null;
/* iOS Safari leaves a context suspended unless resume() runs inside a tap, so also call ac() from the first click (see main.js). */
export function ac(){actx=actx||new(window.AudioContext||window.webkitAudioContext)();if(actx.state==='suspended')actx.resume();return actx}
export function beep(f,d=.12,type='sine',v=.05){
  if(!save.sound)return;
  try{ac();
    const o=actx.createOscillator(),g=actx.createGain();o.type=type;o.frequency.value=f;g.gain.value=v;
    o.connect(g);g.connect(actx.destination);o.start();g.gain.exponentialRampToValueAtTime(.0001,actx.currentTime+d);o.stop(actx.currentTime+d)}catch(e){}
}
export function sfx(k){
  if(k==='ok'){beep(660,.1);setTimeout(()=>beep(880,.14),90)}
  else if(k==='no'){beep(160,.3,'sawtooth',.06)}
  else if(k==='soft'){beep(300,.12,'triangle')}
  else if(k==='win'){[523,659,784,1046].forEach((f,i)=>setTimeout(()=>beep(f,.18),i*120))}
}
export const vib=()=>{try{navigator.vibrate&&navigator.vibrate(60)}catch(e){}};
