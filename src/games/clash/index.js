import {rnd,pick,shuffle} from '../../kit/util.js';
import {questionGame} from '../../kit/ask.js';
import {COL} from './data.js';
/* Game 2: Color Clash (attention control & switching) */
export default {id:'clash',zone:'focus',name:'Color Clash',icon:'🎨',color:'#22d3ee',trains:'Attention control & switching',how:'A colour word appears in a different ink colour. Follow the rule at the top: tap the <b>INK</b> colour, or tap the colour the <b>WORD</b> says. Be quick before the bar runs out!',
  start:questionGame({
    max:30,label:'Trial',sel:'.ob',
    generate(sk,st){
      const k=sk<3?3:sk<6?4:5,cols=COL.slice(0,k);
      st.rule=st.rule||'ink';st.left=st.left||0; /* the rule persists across trials within a run */
      if(sk<4){st.rule='ink';st.left=0}else{if(st.left<=0){st.rule=st.rule==='ink'?'word':'ink';st.left=rnd(3,5)}st.left--}
      const cong=Math.max(.05,.5-sk*.05),word=pick(cols),ink=Math.random()<cong?word:pick(cols.filter(c=>c!==word));
      const order=shuffle(cols);
      return {k,rule:st.rule,word,ink,order,ans:order.indexOf(st.rule==='ink'?ink:word)};
    },
    say:q=>[q.rule==='ink'?'🎨 Tap the INK colour':'🔤 Tap the colour the WORD says','r-'+q.rule],
    render:(stage,q)=>{stage.innerHTML=`<div class="word" style="color:${q.ink.c}">${q.word.n}</div><div class="opts k${q.k}">`+q.order.map((c,i)=>`<button class="ob" data-i="${i}" style="background:${c.c}" aria-label="${c.n}">${c.s}</button>`).join('')+'</div>'},
    answerIndex:q=>q.ans,
    time:sk=>Math.max(900,3600-sk*230),
    msgs:{slow:'⏰ Too slow!',no:'❌ Oops!'},holds:{hold:450,holdNo:1000}
  })};
