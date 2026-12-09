import {questionGame} from '../../kit/ask.js';
import {generatePattern} from './generator.js';
/* Game 3: Pattern Pop (reasoning) */
export default {id:'pattern',zone:'logic',name:'game.pattern.name',icon:'🧩',color:'#34d399',trains:'game.pattern.trains',how:'game.pattern.how',
  start:questionGame({
    max:15,sel:'.ob2',
    info:(n,max,t)=>t('pattern.puzzle',{n,max}),
    generate:generatePattern,
    say:(_,t)=>[t('pattern.say')],
    render:(stage,p)=>{stage.innerHTML=`<div class="seq" dir="ltr">${p.shown.map(x=>`<span class="sq">${x}</span>`).join('')}<span class="sq q">?</span></div><div class="opts4" dir="ltr">${p.options.map((o,i)=>`<button class="ob2" data-i="${i}">${o}</button>`).join('')}</div>`},
    answerIndex:p=>p.options.indexOf(p.answer),
    time:sk=>Math.max(6000,18000-sk*1100),
    msgs:t=>({yes:t('msg.yes'),slow:t('msg.timesUp'),no:t('msg.notQuite')}),holds:{hold:600,holdNo:1300}
  })};
