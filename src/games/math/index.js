import {questionGame} from '../../kit/ask.js';
import {genMath} from './generator.js';
/* Game 7: Number Dash (mental maths speed) */
export default {id:'math',zone:'logic',name:'game.math.name',icon:'🔢',color:'#f97316',trains:'game.math.trains',how:'game.math.how',
  start:questionGame({
    max:20,sel:'.ob2',
    info:(n,max,t)=>t('math.sum',{n,max}),
    generate:genMath,
    say:(_,t)=>[t('math.say')],
    render:(stage,m)=>{stage.innerHTML=`<div class="eq" dir="ltr">${m.q} = ?</div><div class="opts4" dir="ltr">${m.options.map((o,i)=>`<button class="ob2" data-i="${i}">${o}</button>`).join('')}</div>`},
    answerIndex:m=>m.options.indexOf(String(m.a)),
    time:sk=>Math.max(3500,9000-sk*450),
    msgs:t=>({slow:t('msg.tooSlow'),no:t('msg.oops')}),holds:{hold:400,holdNo:1000}
  })};
