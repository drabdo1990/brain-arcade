import {rnd} from '../../kit/util.js';
/* Game 1: Memory Echo (working memory) */
async function start(ctx){
  const {alive,wait:w,stage,beep}=ctx,MAXR=15;let round=0;
  while(alive()&&round<MAXR){
    round++;ctx.setInfo(`Round ${round}/${MAXR}`);
    const sk=ctx.skill(),n=sk<4?3:4,cells=n*n,len=Math.min(2+Math.floor(sk/1.2),10),back=sk>=6&&round%3===0;
    const seq=[];for(let i=0;i<len;i++){let t;do{t=rnd(0,cells-1)}while(i&&t===seq[i-1]);seq.push(t)}
    stage.innerHTML=`<div class="mgrid" style="--n:${n}">`+Array.from({length:cells},(_,i)=>`<button class="mt" data-i="${i}" style="--h:${Math.round(i*360/cells)}" aria-label="Tile ${i+1}"></button>`).join('')+'</div>';
    const grid=stage.querySelector('.mgrid'),tiles=[...grid.children];
    grid.classList.add('wait');ctx.say('👀 Watch closely…');
    if(!await w(700))return;
    const on=Math.max(200,540-sk*28),off=Math.max(110,200-sk*8);
    for(const t of seq){tiles[t].classList.add('lit');beep(260+t*40,.15);if(!await w(on))return;tiles[t].classList.remove('lit');if(!await w(off))return}
    grid.classList.remove('wait');ctx.say(back?'↩️ Now BACKWARDS!':'👆 Your turn!',back?'warn':'');
    const exp=back?seq.slice().reverse():seq;let idx=0;
    const res=await new Promise(r=>{grid.onclick=e=>{
      const b=e.target.closest('.mt');if(!b)return;const i=+b.dataset.i;
      b.classList.add('lit');setTimeout(()=>b.classList.remove('lit'),160);
      if(i===exp[idx]){beep(260+i*40,.12);idx++;if(idx===exp.length){grid.onclick=null;r({ok:true})}}
      else{grid.onclick=null;r({ok:false,i})}}});
    if(!alive())return;
    if(res.ok){ctx.good(len);ctx.say('✅ Perfect!','ok');if(!await w(800))return}
    else{tiles[res.i].classList.add('wrong');tiles[exp[idx]].classList.add('hint');ctx.say('❌ It was the glowing one','bad');if(ctx.bad())return;if(!await w(1300))return}
  }
  if(alive())ctx.finish();
}
export default {id:'mem',zone:'memory',name:'Memory Echo',icon:'🎹',color:'#7c5cff',trains:'Working memory',how:'Tiles light up one by one. Watch the order, then tap the same tiles in the same order. Later rounds sometimes ask for the order <b>backwards</b>!',start};
