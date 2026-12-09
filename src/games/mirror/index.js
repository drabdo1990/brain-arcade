import {questionGame} from '../../kit/ask.js';
import {mirrorPuzzle} from './generator.js';
/* Game 6: Mirror Match (spatial reasoning / mental rotation) */
const miniGrid=(p,g,cls='')=>`<div class="mg ${cls}" dir="ltr" style="--n:${g}">${p.map(v=>`<i class="${v?'f':''}"></i>`).join('')}</div>`;
export default {id:'mirror',zone:'memory',name:'game.mirror.name',icon:'🪞',color:'#e879f9',trains:'game.mirror.trains',how:'game.mirror.how',
  start:questionGame({
    max:15,sel:'.mo',
    info:(n,max,t)=>t('mirror.puzzle',{n,max}),
    generate:mirrorPuzzle,
    say:(_,t)=>[t('mirror.say')],
    render:(stage,pz)=>{stage.innerHTML=`<div class="mtarget" dir="ltr">${miniGrid(pz.p,pz.g)}</div><div class="mopts" dir="ltr">${pz.opts.map((o,i)=>`<button class="mo" data-i="${i}">${miniGrid(o.p,pz.g)}</button>`).join('')}</div>`},
    answerIndex:pz=>pz.opts.findIndex(o=>o.ok),
    time:sk=>Math.max(6000,20000-sk*1000),
    msgs:t=>({yes:t('msg.yes'),slow:t('msg.timesUp'),no:t('msg.notQuite')}),holds:{hold:600,holdNo:1300}
  })};
