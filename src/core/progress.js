import {save} from './store.js';
import {$} from './ui.js';
import {GAMES} from '../games/registry.js';

/* ---------- parent / teacher progress view ---------- */
const dayKey=t=>{const d=new Date(t);return d.getFullYear()+'-'+d.getMonth()+'-'+d.getDate()};
const fmtTime=sec=>sec<=0?'—':sec<90?`${Math.round(sec)} s`:`${Math.round(sec/60)} min`;
const fmtWhen=t=>new Date(t).toLocaleDateString(undefined,{month:'short',day:'numeric'})+' '+new Date(t).toLocaleTimeString(undefined,{hour:'2-digit',minute:'2-digit'});
function progStats(){
  const log=save.log,now=Date.now();
  const totalRuns=Object.values(save.runs).reduce((a,b)=>a+b,0),totalSec=log.reduce((a,e)=>a+e.m,0);
  const days=[];for(let i=6;i>=0;i--){const t=now-i*864e5;days.push({k:dayKey(t),t,sec:0})}
  const ix={};days.forEach((d,i)=>ix[d.k]=i);
  log.forEach(e=>{const i=ix[dayKey(e.t)];if(i!==undefined)days[i].sec+=e.m});
  const set=new Set(log.map(e=>dayKey(e.t)));let streak=0,t=now;if(!set.has(dayKey(t)))t-=864e5;while(set.has(dayKey(t))){streak++;t-=864e5}
  const last20=log.slice(-20),avg=last20.length?Math.round(last20.reduce((a,e)=>a+e.a,0)/last20.length):null;
  const games=GAMES.map(g=>{
    const L=log.filter(e=>e.g===g.id),recent=L.slice(-12),a5=L.slice(-5);
    return {g,level:Math.floor(save.skill[g.id]),sk:save.skill[g.id],best:save.best[g.id],runs:save.runs[g.id],
      acc:a5.length?Math.round(a5.reduce((a,e)=>a+e.a,0)/a5.length):null,
      trend:recent.length>=2?recent[recent.length-1].l-recent[0].l:null,pts:recent.map(e=>e.l)};
  });
  return {totalRuns,totalSec,days,streak,avg,games,log};
}
function spark(pts,color){
  if(pts.length<2)return '<span class="nt">Play a few more rounds to see a trend</span>';
  const W=120,H=34,xy=pts.map((v,i)=>((i/(pts.length-1))*W).toFixed(1)+','+(H-2-((v-1)/13)*(H-4)).toFixed(1)).join(' ');
  return `<svg class="sp" viewBox="0 0 ${W} ${H}" preserveAspectRatio="none" aria-hidden="true"><polyline fill="none" stroke="${color}" stroke-width="2.5" stroke-linejoin="round" stroke-linecap="round" points="${xy}"/></svg>`;
}
export function renderProg(){
  const st=progStats(),b=$('#pbody');
  if(!st.totalRuns){b.innerHTML='<div class="empty">🎮<br>No games played yet.<br>Play a few rounds and progress will appear here.</div><pre id="sum"></pre>';return}
  const maxSec=Math.max(60,...st.days.map(d=>d.sec));
  const bars=st.days.map((d,i)=>`<div class="bc${i===6?' t':''}"><small>${d.sec?Math.max(1,Math.round(d.sec/60))+'m':''}</small><i class="${d.sec?'':'z'}" style="height:${d.sec?Math.max(6,Math.round(d.sec/maxSec*72)):4}px"></i><small>${new Date(d.t).toLocaleDateString(undefined,{weekday:'short'})}</small></div>`).join('');
  const cards=st.games.map(x=>{
    if(!x.runs)return `<div class="pg" style="--c:${x.g.color}"><div class="top"><span class="ic">${x.g.icon}</span><div><b>${x.g.name}</b><small>${x.g.trains}</small></div><span class="nt">Not played yet</span></div></div>`;
    const tr=x.trend===null?'':x.trend>=.5?'<span class="tr" style="color:var(--ok)">▲ Level rising</span>':x.trend<=-.5?'<span class="tr" style="color:var(--warn)">▼ Level eased</span>':'<span class="tr" style="color:var(--mute)">● Level steady</span>';
    return `<div class="pg" style="--c:${x.g.color}"><div class="top"><span class="ic">${x.g.icon}</span><div><b>${x.g.name}</b><small>${x.g.trains}</small></div><span class="lv2">Level ${x.level}</span></div>
      <div class="meter"><i style="width:${(x.sk-1)/13*100}%"></i></div>
      <div class="st2"><span><b>${x.runs}</b>plays</span><span><b>${x.best}</b>best score</span><span><b>${x.acc===null?'—':x.acc+'%'}</b>accuracy*</span></div>
      ${spark(x.pts,x.g.color)}${tr}</div>`}).join('');
  const rec=st.log.slice(-8).reverse().map(e=>{const g=GAMES.find(x=>x.id===e.g);return `<li><span>${g.icon}</span><span><b>${g.name}</b><br>${e.s} pts · ${e.a}% correct</span><span class="d">${fmtWhen(e.t)}<br>${fmtTime(e.m)}</span></li>`}).join('');
  b.innerHTML=`<div class="tiles"><div class="tile"><b>${st.totalRuns}</b><small>games played</small></div><div class="tile"><b>${fmtTime(st.totalSec)}</b><small>play time recorded</small></div><div class="tile"><b>${st.streak}${st.streak?' 🔥':''}</b><small>day streak</small></div><div class="tile"><b>${st.avg===null?'—':st.avg+'%'}</b><small>recent accuracy</small></div></div>
  <h3>Last 7 days (minutes)</h3><div class="bars">${bars}</div>
  <h3>Each game</h3>${cards}
  ${rec?`<h3>Recent games</h3><ul class="rec">${rec}</ul>`:''}
  <p class="note">* Accuracy is averaged over the last 5 plays of that game. Levels adjust automatically (1 to 14) so they show growth over time. They can’t be compared between games or with other children, and this is not a medical or diagnostic tool. Progress is saved only on this device and browser, and earlier plays may lack time details.</p><pre id="sum"></pre>`;
}
export function summaryText(){
  const st=progStats(),lines=[`Brain Arcade progress (${new Date().toLocaleDateString()})`,`Games played: ${st.totalRuns} | Play time recorded: ${fmtTime(st.totalSec)} | Day streak: ${st.streak} | Recent accuracy: ${st.avg===null?'n/a':st.avg+'%'}`,''];
  st.games.forEach(x=>lines.push(x.runs?`${x.g.name} (${x.g.trains}): level ${x.level}, best ${x.best}, ${x.runs} plays, accuracy ${x.acc===null?'n/a':x.acc+'%'}`:`${x.g.name}: not played yet`));
  lines.push('','Levels adjust automatically and are not comparable between games or children.');
  return lines.join('\n');
}
export function copySummary(){
  const t=summaryText(),btn=$('#pcopy'),show=()=>{const el=$('#sum');if(el){el.textContent=t;el.style.display='block'}btn.textContent='📋 Copy summary'};
  const ok=()=>{btn.textContent='✅ Copied';setTimeout(()=>btn.textContent='📋 Copy summary',1800)};
  try{navigator.clipboard.writeText(t).then(ok,show)}catch(e){show()}
}
