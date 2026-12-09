import {lightsPuzzle,lightsToggle} from './generator.js';
/* Game 8: Light Switch (planning & problem solving) */
async function start(ctx){
  const {alive,wait:w,stage,beep}=ctx,MAX=10;let q=0;
  while(alive()&&q<MAX){
    q++;
    const sk=ctx.skill(),{n,k,board}=lightsPuzzle(sk);let budget=k+2;
    const info=()=>ctx.setInfo(`Puzzle ${q}/${MAX} · 👆 ${budget} taps left`);info();
    ctx.say('💡 Turn every light OFF. Tapping a light flips it and its neighbours.');
    stage.innerHTML=`<div class="lgrid" style="--n:${n}">`+board.map((v,i)=>`<button class="lb${v?' on':''}" data-i="${i}" aria-label="Light ${i+1}"></button>`).join('')+'</div>';
    const grid=stage.querySelector('.lgrid'),btns=[...grid.children],ms=20000+k*4000;
    const res=await new Promise(r=>{ctx.startTimer(ms,()=>r('time'));grid.onclick=e=>{
      const b=e.target.closest('.lb');if(!b)return;
      lightsToggle(board,+b.dataset.i,n);budget--;board.forEach((v,i)=>btns[i].classList.toggle('on',!!v));beep(board.some(Boolean)?420:700,.08);info();
      if(board.every(v=>!v))r('win');else if(budget<=0)r('out')}});
    grid.onclick=null;ctx.stopTimer();if(!alive())return;
    if(res==='win'){ctx.good(k*2);ctx.say('🌙 All dark! Great planning!','ok');if(!await w(900))return}
    else{ctx.say(res==='time'?'⏰ Time’s up!':'🔋 Out of taps!','bad');if(ctx.bad())return;if(!await w(1300))return}
  }
  if(alive())ctx.finish();
}
export default {id:'lights',zone:'logic',name:'Light Switch',icon:'💡',color:'#84cc16',trains:'Planning & problem solving',how:'Turn <b>every light off</b>. Tapping a light flips it <b>and its neighbours</b> (up, down, left, right). Plan your taps: you only have a few!',start};
