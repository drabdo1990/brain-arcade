import {rnd} from '../../kit/util.js';
/* Game 4: Star Catcher (sustained attention & impulse control) */
async function start(ctx){
  const {alive,stage,R}=ctx;
  stage.innerHTML='<div class="sky"></div>';
  const sky=stage.querySelector('.sky'),items=new Set(),DUR=60;
  let rule='⭐',tLeft=DUR,spawn=.4,ruleT=12,last=performance.now(),shownSec=-1;
  const bar=document.querySelector('#timer i');
  ctx.say('Catch ⭐ — avoid 💣','');
  function pop(x,y,txt,c){const d=document.createElement('div');d.className='pop';d.textContent=txt;d.style.cssText=`left:${x}px;top:${y}px;color:${c}`;sky.appendChild(d);setTimeout(()=>d.remove(),700)}
  sky.onpointerdown=e=>{
    const el=e.target.closest('.it');if(!el||!alive())return;const it=el._it;if(!it||it.done)return;
    it.done=true;items.delete(it);el.remove();
    if(it.k===rule){const p=ctx.good();pop(it.x,it.y,'+'+p,'#34d399')}
    else{pop(it.x,it.y,it.k==='💣'?'💥':'✖','#fb7185');sky.classList.add('shake');setTimeout(()=>sky.classList.remove('shake'),300);ctx.bad()}
  };
  function frame(now){
    if(!alive())return;
    const dt=Math.min(.05,(now-last)/1000);last=now;
    const sk=ctx.skill(),H=sky.clientHeight,W=sky.clientWidth;
    tLeft-=dt;spawn-=dt;
    if(sk>=5){ruleT-=dt;if(ruleT<=0){rule=rule==='⭐'?'💎':'⭐';ruleT=12;ctx.say(`Now catch ${rule}!`,'warn');ctx.sfx('soft')}}else if(rule!=='⭐'){rule='⭐';ctx.say('Catch ⭐ — avoid 💣','')}
    if(spawn<=0){
      spawn=Math.max(.4,1.1-sk*.07)*(.8+Math.random()*.4);
      const bombP=Math.min(.5,.22+sk*.03);let k;
      if(Math.random()<bombP)k='💣';else if(sk>=5&&Math.random()<.35)k=rule==='⭐'?'💎':'⭐';else k=rule;
      const el=document.createElement('div');el.className='it';el.textContent=k;
      const it={el,k,x:rnd(0,Math.max(0,W-64)),y:-70,vy:(H+80)/Math.max(1.3,3.8-sk*.22),done:false};el._it=it;sky.appendChild(el);items.add(it);
    }
    for(const it of items){
      it.y+=it.vy*dt;it.el.style.transform=`translate(${it.x}px,${it.y}px)`;
      if(it.y>H){items.delete(it);it.el.remove();if(it.k===rule&&!it.done)ctx.soft()}
    }
    const sec=Math.max(0,Math.ceil(tLeft));if(sec!==shownSec){shownSec=sec;ctx.setInfo(`⏱ ${sec}s`)}
    bar.style.width=(100*Math.max(0,tLeft)/DUR)+'%';bar.classList.toggle('low',tLeft<10);
    if(tLeft<=0){ctx.finish();return}
    R.raf=requestAnimationFrame(frame);
  }
  R.raf=requestAnimationFrame(frame);
}
export default {id:'catch',zone:'focus',name:'Star Catcher',icon:'⭐',color:'#fbbf24',trains:'Focus & impulse control',how:'Tap the falling ⭐ before they land. <b>Never</b> tap the 💣! Watch the top of the screen: the thing to catch can change.',start};
