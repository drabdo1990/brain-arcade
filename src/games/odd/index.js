import {rnd,pick} from '../../kit/util.js';
import {questionGame} from '../../kit/ask.js';
import {ODD} from './data.js';
/* Game 5: Odd One Out (visual search & selective attention) */
export default {id:'odd',zone:'focus',name:'Odd One Out',icon:'🔍',color:'#f43f5e',trains:'Visual search & focus',how:'A grid of look-alike symbols hides <b>one that is different</b>. Spot it and tap it before time runs out. The grid grows and the symbols get more alike as you improve!',
  start:questionGame({
    max:15,label:'Round',sel:'.oc',
    generate(sk){
      const n=sk<3?3:sk<6?4:sk<10?5:6,cells=n*n,pr=pick(sk<4?ODD.easy:sk<8?ODD.mid:ODD.hard),flip=Math.random()<.5,base=pr[flip?1:0],odd=pr[flip?0:1],oi=rnd(0,cells-1);
      return {n,cells,base,odd,oi};
    },
    say:()=>['🔍 Find the one that is different!'],
    render:(stage,q)=>{stage.innerHTML=`<div class="ogrid" style="--n:${q.n}">`+Array.from({length:q.cells},(_,i)=>`<button class="oc" data-i="${i}">${i===q.oi?q.odd:q.base}</button>`).join('')+'</div>'},
    answerIndex:q=>q.oi,
    time:(sk,q)=>Math.max(4500,5000+q.cells*250-Math.round(sk*150)),
    msgs:{slow:'⏰ Time’s up!',no:'❌ Not that one'},holds:{hold:450,holdNo:1100}
  })};
