import {questionGame} from '../../kit/ask.js';
import {genMath} from './generator.js';
/* Game 7: Number Dash (mental maths speed) */
export default {id:'math',zone:'logic',name:'Number Dash',icon:'🔢',color:'#f97316',trains:'Mental maths speed',how:'Solve each sum in your head and tap the right answer before the bar runs out. Sums get trickier as you level up, including <b>order of operations</b> (× before +).',
  start:questionGame({
    max:20,label:'Sum',sel:'.ob2',
    generate:genMath,
    say:()=>['⚡ Solve it fast!'],
    render:(stage,m)=>{stage.innerHTML=`<div class="eq">${m.q} = ?</div><div class="opts4">${m.options.map((o,i)=>`<button class="ob2" data-i="${i}">${o}</button>`).join('')}</div>`},
    answerIndex:m=>m.options.indexOf(String(m.a)),
    time:sk=>Math.max(3500,9000-sk*450),
    msgs:{slow:'⏰ Too slow!',no:'❌ Oops!'},holds:{hold:400,holdNo:1000}
  })};
