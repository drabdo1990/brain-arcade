import {questionGame} from '../../kit/ask.js';
import {mirrorPuzzle} from './generator.js';
/* Game 6: Mirror Match (spatial reasoning / mental rotation) */
const miniGrid=(p,g,cls='')=>`<div class="mg ${cls}" style="--n:${g}">${p.map(v=>`<i class="${v?'f':''}"></i>`).join('')}</div>`;
export default {id:'mirror',zone:'memory',name:'Mirror Match',icon:'🪞',color:'#e879f9',trains:'Spatial reasoning',how:'Look at the shape at the top. Which option is the <b>same shape, just turned</b> around? Beware of mirror images and shapes with one square changed!',
  start:questionGame({
    max:15,label:'Puzzle',sel:'.mo',
    generate:mirrorPuzzle,
    say:()=>['🔄 Which one is the SAME shape, just turned?'],
    render:(stage,pz)=>{stage.innerHTML=`<div class="mtarget">${miniGrid(pz.p,pz.g)}</div><div class="mopts">${pz.opts.map((o,i)=>`<button class="mo" data-i="${i}">${miniGrid(o.p,pz.g)}</button>`).join('')}</div>`},
    answerIndex:pz=>pz.opts.findIndex(o=>o.ok),
    time:sk=>Math.max(6000,20000-sk*1000),
    msgs:{yes:'✅ Yes!',slow:'⏰ Time’s up!',no:'❌ Not quite'},holds:{hold:600,holdNo:1300}
  })};
