import {questionGame} from '../../kit/ask.js';
import {genPower} from './generator.js';

export default {
  id:'power',zone:'logic',name:'game.power.name',icon:'⚡',color:'#f59e0b',trains:'game.power.trains',how:'game.power.how',
  start:questionGame({
    max:15,sel:'.ob2',
    info:(n,max,t)=>t('power.round',{n,max}),
    generate:genPower,
    say:(_,t)=>[t('power.say')],
    render:(stage,q,ctx)=>{
      const prompt=ctx.t(q.promptKey,q.promptVars);
      stage.innerHTML=`<div class="pow-card"><p class="pow-prompt">${prompt}</p><div class="pow-expr" dir="ltr">${q.exprHtml}</div></div><div class="opts4" dir="ltr">${q.options.map((o,i)=>`<button class="ob2" data-i="${i}">${o}</button>`).join('')}</div>`;
    },
    answerIndex:q=>q.options.indexOf(q.answer),
    time:sk=>Math.max(8000,20000-sk*850),
    msgs:t=>({yes:t('msg.yes'),slow:t('msg.timesUp'),no:t('msg.notQuite')}),
    holds:{hold:550,holdNo:1000},
    tip:(q,t)=>t(q.tipKey,q.tipVars)
  })
};
