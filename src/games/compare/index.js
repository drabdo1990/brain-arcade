import {questionGame} from '../../kit/ask.js';
import {genCompare} from './generator.js';

const CHOICE_KEYS=['compare.opt.a','compare.opt.b','compare.opt.eq','compare.opt.nei'];

export default {
  id:'compare',zone:'logic',name:'game.compare.name',icon:'⚖️',color:'#06b6d4',trains:'game.compare.trains',how:'game.compare.how',
  start:questionGame({
    max:15,sel:'.ob2',
    info:(n,max,t)=>t('compare.round',{n,max}),
    generate:genCompare,
    say:(_,t)=>[t('compare.say')],
    render:(stage,q,ctx)=>{
      const t=ctx.t;
      const given=q.givenKey?`<div class="cmp-given">${t(q.givenKey,q.givenVars)}</div>`:'';
      const aTxt=q.aKey?t(q.aKey):q.aHtml;
      const bTxt=q.bKey?t(q.bKey):q.bHtml;
      stage.innerHTML=`${given}<div class="cmp-wrap"><div class="cmp-box"><small>${t('compare.valA')}</small><b class="cmp-val" dir="ltr">${aTxt}</b></div><div class="cmp-box"><small>${t('compare.valB')}</small><b class="cmp-val" dir="ltr">${bTxt}</b></div></div><div class="opts4">${CHOICE_KEYS.map((k,i)=>`<button class="ob2 cmp-opt" data-i="${i}">${t(k)}</button>`).join('')}</div>`;
    },
    answerIndex:q=>q.ans,
    time:sk=>Math.max(7000,18000-sk*800),
    msgs:t=>({yes:t('msg.yes'),slow:t('msg.timesUp'),no:t('msg.notQuite')}),
    holds:{hold:550,holdNo:1000},
    tip:(q,t)=>t(q.tipKey,q.tipVars)
  })
};
