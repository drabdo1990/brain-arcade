import {questionGame} from '../../kit/ask.js';
import {genRatio} from './generator.js';

function renderVisual(v){
  if(!v)return '';
  if(typeof v.pct==='number'){
    return `<div class="ratio-bar" dir="ltr"><i style="width:${Math.max(0,Math.min(100,v.pct))}%"></i></div>`;
  }
  const tot=v.a+v.b;
  return `<div class="ratio-bar" dir="ltr"><i style="width:${(v.a/tot*100).toFixed(1)}%"></i></div>`;
}

export default {
  id:'ratio',zone:'logic',name:'game.ratio.name',icon:'🥧',color:'#14b8a6',trains:'game.ratio.trains',how:'game.ratio.how',
  start:questionGame({
    max:15,sel:'.ob2',
    info:(n,max,t)=>t('ratio.round',{n,max}),
    generate:genRatio,
    say:(_,t)=>[t('ratio.say')],
    render:(stage,q,ctx)=>{
      const prompt=ctx.t(q.promptKey,q.promptVars);
      stage.innerHTML=`<div class="ratio-card"><p class="ratio-prompt">${prompt}</p>${renderVisual(q.visual)}</div><div class="opts4" dir="ltr">${q.options.map((o,i)=>`<button class="ob2" data-i="${i}">${o}</button>`).join('')}</div>`;
    },
    answerIndex:q=>q.options.indexOf(q.answer),
    time:sk=>Math.max(8000,20000-sk*850),
    msgs:t=>({yes:t('msg.yes'),slow:t('msg.timesUp'),no:t('msg.notQuite')}),
    holds:{hold:550,holdNo:1000},
    tip:(q,t)=>t(q.tipKey,q.tipVars)
  })
};
