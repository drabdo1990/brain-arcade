import {rnd,pick} from '../kit/util.js';
import {save} from './store.js';
import {GAMES} from '../games/registry.js';
export const $=(s,r=document)=>r.querySelector(s);

/* theme: light / dark / follow the device */
const mq=window.matchMedia?matchMedia('(prefers-color-scheme: light)'):null;
export function applyTheme(){
  const t=save.theme,light=t==='light'||(t!=='dark'&&!!mq&&mq.matches);
  document.documentElement.dataset.mode=light?'light':'dark';
  const m=$('meta[name=theme-color]');if(m)m.content=light?'#f4f1ff':'#0f1226';
  document.querySelectorAll('.seg button').forEach(b=>b.setAttribute('aria-pressed',String(b.dataset.t===t)));
}
if(mq&&mq.addEventListener)mq.addEventListener('change',applyTheme);

/* screens & dialogs */
export function go(s){document.querySelectorAll('.screen').forEach(e=>e.classList.toggle('on',e.id===s))}
export function showModal(h){$('#mc').innerHTML=h;$('#modal').classList.add('on')}
export function hideModal(){$('#modal').classList.remove('on');const c=$('#modal .conf');if(c)c.remove()}
export function say(t,c=''){const b=$('#banner');b.textContent=t;b.className=c;void b.offsetWidth;b.className=c+' pulse'}
export function confetti(){
  const c=document.createElement('div');c.className='conf';
  c.innerHTML=Array.from({length:22},()=>`<span style="left:${rnd(0,96)}%;animation-delay:${(Math.random()*.8).toFixed(2)}s;font-size:${rnd(18,32)}px">${pick(['🎉','✨','⭐','🎊','💫'])}</span>`).join('');
  $('#modal').appendChild(c);setTimeout(()=>c.remove(),3000);
}
export function renderHome(){
  $('#snd').textContent=save.sound?'🔊':'🔇';
  $('#cards').innerHTML=GAMES.map((g,i)=>{const sk=save.skill[g.id];
    return `<button class="gc" data-id="${g.id}" style="--c:${g.color};animation-delay:${i*70}ms"><span class="ic">${g.icon}</span><span class="tx"><b>${g.name}</b><small>${g.trains}</small><span class="lv"><i style="width:${(sk-1)/13*100}%"></i></span></span><span class="rt"><em>Lv ${Math.floor(sk)}</em><small>Best ${save.best[g.id]}</small></span></button>`}).join('');
}
