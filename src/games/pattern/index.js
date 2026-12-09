import {questionGame} from '../../kit/ask.js';
import {generatePattern} from './generator.js';
/* Game 3: Pattern Pop (reasoning) */
export default {id:'pattern',zone:'logic',name:'Pattern Pop',icon:'🧩',color:'#34d399',trains:'Logic & pattern reasoning',how:'Find the rule hidden in the pattern of numbers, shapes or arrows, then tap what comes next.',
  start:questionGame({
    max:15,label:'Puzzle',sel:'.ob2',
    generate:generatePattern,
    say:()=>['🧩 What comes next?'],
    render:(stage,p)=>{stage.innerHTML=`<div class="seq">${p.shown.map(x=>`<span class="sq">${x}</span>`).join('')}<span class="sq q">?</span></div><div class="opts4">${p.options.map((o,i)=>`<button class="ob2" data-i="${i}">${o}</button>`).join('')}</div>`},
    answerIndex:p=>p.options.indexOf(p.answer),
    time:sk=>Math.max(6000,18000-sk*1100),
    msgs:{yes:'✅ Yes!',slow:'⏰ Time’s up!',no:'❌ Not quite'},holds:{hold:600,holdNo:1300}
  })};
