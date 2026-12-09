import {rnd,pick} from '../../kit/util.js';
import {questionGame} from '../../kit/ask.js';
import {ODD} from './data.js';
/* Game 5: Odd One Out (visual search & selective attention) */
export default {id:'odd',zone:'focus',name:'game.odd.name',icon:'🔍',color:'#f43f5e',trains:'game.odd.trains',how:'game.odd.how',
  start:questionGame({
    max:15,sel:'.oc',
    info:(n,max,t)=>t('odd.round',{n,max}),
    generate(sk,st,ctx){
      const n=sk<3?3:sk<6?4:sk<10?5:6,cells=n*n,hard=ctx.lang==='ar'?ODD.hardAr:ODD.hard,pr=pick(sk<4?ODD.easy:sk<8?ODD.mid:hard),flip=Math.random()<.5,base=pr[flip?1:0],odd=pr[flip?0:1],oi=rnd(0,cells-1);
      return {n,cells,base,odd,oi};
    },
    say:(_,t)=>[t('odd.say')],
    render:(stage,q)=>{stage.innerHTML=`<div class="ogrid" dir="ltr" style="--n:${q.n}">`+Array.from({length:q.cells},(_,i)=>`<button class="oc" data-i="${i}">${i===q.oi?q.odd:q.base}</button>`).join('')+'</div>'},
    answerIndex:q=>q.oi,
    time:(sk,q)=>Math.max(4500,5000+q.cells*250-Math.round(sk*150)),
    msgs:t=>({slow:t('msg.timesUp'),no:t('msg.notThatOne')}),holds:{hold:450,holdNo:1100}
  })};
