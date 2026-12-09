import {save} from './store.js';
import {$} from './ui.js';
import {icon} from '../kit/util.js';
import {GAMES} from '../games/registry.js';
import {t,getLang} from '../i18n/index.js';

/* ---------- parent / teacher progress view ---------- */
const loc=()=>getLang()==='ar'?'ar':undefined;
const dayKey=ts=>{const d=new Date(ts);return d.getFullYear()+'-'+d.getMonth()+'-'+d.getDate()};
const fmtTime=sec=>sec<=0?'—':sec<90?t('prog.sec',{n:Math.round(sec)}):t('prog.min',{n:Math.round(sec/60)});
const fmtWhen=ts=>new Date(ts).toLocaleDateString(loc(),{month:'short',day:'numeric'})+' '+new Date(ts).toLocaleTimeString(loc(),{hour:'2-digit',minute:'2-digit'});
function progStats(){
  const log=save.log,now=Date.now();
  const totalRuns=Object.values(save.runs).reduce((a,b)=>a+b,0),totalSec=log.reduce((a,e)=>a+e.m,0);
  const days=[];for(let i=6;i>=0;i--){const ts=now-i*864e5;days.push({k:dayKey(ts),t:ts,sec:0})}
  const ix={};days.forEach((d,i)=>ix[d.k]=i);
  log.forEach(e=>{const i=ix[dayKey(e.t)];if(i!==undefined)days[i].sec+=e.m});
  const set=new Set(log.map(e=>dayKey(e.t)));let streak=0,ts=now;if(!set.has(dayKey(ts)))ts-=864e5;while(set.has(dayKey(ts))){streak++;ts-=864e5}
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
  if(pts.length<2)return `<span class="nt">${t('prog.moreRounds')}</span>`;
  const W=120,H=34,xy=pts.map((v,i)=>((i/(pts.length-1))*W).toFixed(1)+','+(H-2-((v-1)/13)*(H-4)).toFixed(1)).join(' ');
  return `<svg class="sp" viewBox="0 0 ${W} ${H}" preserveAspectRatio="none" aria-hidden="true"><polyline fill="none" stroke="${color}" stroke-width="2.5" stroke-linejoin="round" stroke-linecap="round" points="${xy}"/></svg>`;
}
export function renderProg(){
  const st=progStats(),b=$('#pbody');
  if(!st.totalRuns){b.innerHTML=`<div class="empty">${t('prog.empty')}</div><pre id="sum"></pre>`;return}
  const maxSec=Math.max(60,...st.days.map(d=>d.sec));
  const bars=st.days.map((d,i)=>`<div class="bc${i===6?' t':''}"><small>${d.sec?t('prog.minShort',{n:Math.max(1,Math.round(d.sec/60))}):''}</small><i class="${d.sec?'':'z'}" style="height:${d.sec?Math.max(6,Math.round(d.sec/maxSec*72)):4}px"></i><small>${new Date(d.t).toLocaleDateString(loc(),{weekday:'short'})}</small></div>`).join('');
  const cards=st.games.map(x=>{
    if(!x.runs)return `<div class="pg" style="--c:${x.g.color}"><div class="top"><span class="ic">${x.g.icon}</span><div><b>${t(x.g.name)}</b><small>${t(x.g.trains)}</small></div><span class="nt">${t('prog.notPlayed')}</span></div></div>`;
    const tr=x.trend===null?'':x.trend>=.5?`<span class="tr" style="color:var(--success)">${t('prog.rising')}</span>`:x.trend<=-.5?`<span class="tr" style="color:var(--warn)">${t('prog.eased')}</span>`:`<span class="tr" style="color:var(--muted)">${t('prog.steady')}</span>`;
    return `<div class="pg" style="--c:${x.g.color}"><div class="top"><span class="ic">${x.g.icon}</span><div><b>${t(x.g.name)}</b><small>${t(x.g.trains)}</small></div><span class="lv2">${t('prog.level',{n:x.level})}</span></div>
      <div class="meter"><i style="width:${(x.sk-1)/13*100}%"></i></div>
      <div class="st2"><span><b>${x.runs}</b>${t('prog.plays')}</span><span><b>${x.best}</b>${t('prog.bestScore')}</span><span><b>${x.acc===null?'—':x.acc+'%'}</b>${t('prog.accuracyStar')}</span></div>
      ${spark(x.pts,x.g.color)}${tr}</div>`}).join('');
  const rec=st.log.slice(-8).reverse().map(e=>{const g=GAMES.find(x=>x.id===e.g);return `<li><span>${g.icon}</span><span><b>${t(g.name)}</b><br>${t('prog.recentItem',{s:e.s,a:e.a})}</span><span class="d">${fmtWhen(e.t)}<br>${fmtTime(e.m)}</span></li>`}).join('');
  b.innerHTML=`<div class="tiles"><div class="tile"><b>${st.totalRuns}</b><small>${t('prog.gamesPlayed')}</small></div><div class="tile"><b>${fmtTime(st.totalSec)}</b><small>${t('prog.playTime')}</small></div><div class="tile"><b>${st.streak}${st.streak?' 🔥':''}</b><small>${t('prog.dayStreak')}</small></div><div class="tile"><b>${st.avg===null?'—':st.avg+'%'}</b><small>${t('prog.recentAcc')}</small></div></div>
  <h3>${t('prog.last7Days')}</h3><div class="bars">${bars}</div>
  <h3>${t('prog.eachGame')}</h3>${cards}
  ${rec?`<h3>${t('prog.recentGames')}</h3><ul class="rec">${rec}</ul>`:''}
  <p class="note">${t('prog.note')}</p><pre id="sum"></pre>`;
}
export function summaryText(){
  const st=progStats(),lines=[t('summary.header',{date:new Date().toLocaleDateString(loc())}),t('summary.stats',{totalRuns:st.totalRuns,time:fmtTime(st.totalSec),streak:st.streak,avg:st.avg===null?t('summary.na'):st.avg+'%'}),''];
  st.games.forEach(x=>lines.push(x.runs?t('summary.game',{name:t(x.g.name),trains:t(x.g.trains),level:x.level,best:x.best,runs:x.runs,acc:x.acc===null?t('summary.na'):x.acc+'%'}):t('summary.gameUnplayed',{name:t(x.g.name)})));
  lines.push('',t('summary.footer'));
  return lines.join('\n');
}
export function copySummary(){
  const txt=summaryText(),btn=$('#pcopy'),show=()=>{const el=$('#sum');if(el){el.textContent=txt;el.style.display='block'}btn.innerHTML=`${icon('copy')}<span>${t('prog.copy')}</span>`};
  const ok=()=>{btn.innerHTML=`${icon('check')}<span>${t('prog.copied')}</span>`;setTimeout(()=>{btn.innerHTML=`${icon('copy')}<span>${t('prog.copy')}</span>`},1800)};
  try{navigator.clipboard.writeText(txt).then(ok,show)}catch(e){show()}
}
