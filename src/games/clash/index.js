import {rnd,pick,shuffle} from '../../kit/util.js';
import {questionGame} from '../../kit/ask.js';
import {COL} from './data.js';
/* Game 2: Color Clash (attention control & switching) */
export default {id:'clash',zone:'focus',name:'game.clash.name',icon:'🎨',color:'#22d3ee',trains:'game.clash.trains',how:'game.clash.how',
  start:questionGame({
    max:30,sel:'.ob',
    info:(n,max,t)=>t('clash.trial',{n,max}),
    generate(sk,st){
      const k=sk<3?3:sk<6?4:5,cols=COL.slice(0,k);
      st.rule=st.rule||'ink';st.left=st.left||0; /* the rule persists across trials within a run */
      if(sk<4){st.rule='ink';st.left=0}else{if(st.left<=0){st.rule=st.rule==='ink'?'word':'ink';st.left=rnd(3,5)}st.left--}
      const cong=Math.max(.05,.5-sk*.05),word=pick(cols),ink=Math.random()<cong?word:pick(cols.filter(c=>c!==word));
      const order=shuffle(cols);
      return {k,rule:st.rule,word,ink,order,ans:order.indexOf(st.rule==='ink'?ink:word)};
    },
    say:(q,t)=>[q.rule==='ink'?t('clash.sayInk'):t('clash.sayWord'),'r-'+q.rule],
    render:(stage,q,ctx)=>{
      const w=ctx.lang==='ar'?q.word.ar:q.word.n;
      stage.innerHTML=`<div class="word" style="color:${q.ink.c}">${w}</div><div class="opts k${q.k}">`+q.order.map((c,i)=>`<button class="ob" data-i="${i}" style="background:${c.c}" aria-label="${ctx.lang==='ar'?c.ar:c.n}">${c.s}</button>`).join('')+'</div>';
    },
    answerIndex:q=>q.ans,
    time:sk=>Math.max(900,3600-sk*230),
    msgs:t=>({slow:t('msg.tooSlow'),no:t('msg.oops')}),holds:{hold:450,holdNo:1000}
  })};
