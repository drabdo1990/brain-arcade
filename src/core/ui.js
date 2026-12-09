import {rnd,pick} from '../kit/util.js';
import {save} from './store.js';
import {GAMES} from '../games/registry.js';
import {t,getLang} from '../i18n/index.js';
export const $=(s,r=document)=>r.querySelector(s);

/* theme: light / dark / follow the device */
const mq=window.matchMedia?matchMedia('(prefers-color-scheme: light)'):null;
export function applyTheme(){
  const th=save.theme,light=th==='light'||(th!=='dark'&&!!mq&&mq.matches);
  document.documentElement.dataset.mode=light?'light':'dark';
  const m=$('meta[name=theme-color]');if(m)m.content=light?'#f4f1ff':'#0f1226';
  document.querySelectorAll('.seg.theme button').forEach(b=>b.setAttribute('aria-pressed',String(b.dataset.t===th)));
}
if(mq&&mq.addEventListener)mq.addEventListener('change',applyTheme);

export function renderChrome(){
  const lang=getLang();
  document.title=t('app.title');
  const h1=$('.hh h1');if(h1)h1.innerHTML=`${t('app.brand1')}<span>${t('app.brand2')}</span>`;
  const tag=$('.hh p');if(tag)tag.textContent=t('home.tagline');
  $('#snd').setAttribute('aria-label',t('aria.toggleSound'));
  const thGroup=$('.seg.theme');
  if(thGroup){
    thGroup.setAttribute('aria-label',t('aria.theme'));
    $('[data-t="light"]',thGroup).textContent=t('theme.light');
    $('[data-t="dark"]',thGroup).textContent=t('theme.dark');
    $('[data-t="system"]',thGroup).textContent=t('theme.system');
  }
  const langGroup=$('.seg.lang');
  if(langGroup){
    langGroup.setAttribute('aria-label',t('aria.language'));
    $('[data-l="en"]',langGroup).textContent=t('lang.en');
    $('[data-l="ar"]',langGroup).textContent=t('lang.ar');
    langGroup.querySelectorAll('button').forEach(b=>b.setAttribute('aria-pressed',String(b.dataset.l===lang)));
  }
  $('#toProg').textContent=t('home.progressBtn');
  const disc=$('#disclaimer');if(disc)disc.textContent=t('home.disclaimer');
  $('#reset').textContent=t('home.reset');
  $('#quit').setAttribute('aria-label',t('aria.quit'));
  const scLbl=$('.hs small');if(scLbl)scLbl.textContent=t('hud.score');
  $('#lives').setAttribute('aria-label',t('aria.lives'));
  $('#pback').setAttribute('aria-label',t('aria.back'));
  const ph2=$('.ph h2');if(ph2)ph2.textContent=t('prog.title');
  $('#pcopy').textContent=t('prog.copy');
}

/* screens & dialogs */
export function go(s){document.querySelectorAll('.screen').forEach(e=>e.classList.toggle('on',e.id===s))}
export function showModal(h){$('#mc').innerHTML=h;$('#modal').classList.add('on')}
export function hideModal(){$('#modal').classList.remove('on');const c=$('#modal .conf');if(c)c.remove()}
export function say(txt,c=''){const b=$('#banner');b.textContent=txt;b.className=c;void b.offsetWidth;b.className=c+' pulse'}
export function confetti(){
  const c=document.createElement('div');c.className='conf';
  c.innerHTML=Array.from({length:22},()=>`<span style="left:${rnd(0,96)}%;animation-delay:${(Math.random()*.8).toFixed(2)}s;font-size:${rnd(18,32)}px">${pick(['🎉','✨','⭐','🎊','💫'])}</span>`).join('');
  $('#modal').appendChild(c);setTimeout(()=>c.remove(),3000);
}
export function renderHome(){
  $('#snd').textContent=save.sound?'🔊':'🔇';
  $('#cards').innerHTML=GAMES.map((g,i)=>{const sk=save.skill[g.id];
    return `<button class="gc" data-id="${g.id}" style="--c:${g.color};animation-delay:${i*70}ms"><span class="ic">${g.icon}</span><span class="tx"><b>${t(g.name)}</b><small>${t(g.trains)}</small><span class="lv"><i style="width:${(sk-1)/13*100}%"></i></span></span><span class="rt"><em>${t('home.level',{n:Math.floor(sk)})}</em><small>${t('home.best',{n:save.best[g.id]})}</small></span></button>`}).join('');
}
