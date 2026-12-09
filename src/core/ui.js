import {rnd,pick,icon} from '../kit/util.js';
import {save,persist} from './store.js';
import {GAMES} from '../games/registry.js';
import {t,getLang} from '../i18n/index.js';
import {levelToSkill,skillToLevel} from './levels.js';
export const $=(s,r=document)=>r.querySelector(s);

/* theme: light / dark / follow the device */
const mq=window.matchMedia?matchMedia('(prefers-color-scheme: light)'):null;
export function applyTheme(){
  const th=save.theme,light=th==='light'||(th!=='dark'&&!!mq&&mq.matches);
  document.documentElement.dataset.mode=light?'light':'dark';
  const m=$('meta[name=theme-color]');
  if(m){
    const bg=getComputedStyle(document.documentElement).getPropertyValue('--bg').trim();
    m.content=bg||(light?'#f4f1ff':'#0f1226');
  }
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
    $('[data-t="light"]',thGroup).innerHTML=`${icon('sun')}<span>${t('theme.light')}</span>`;
    $('[data-t="dark"]',thGroup).innerHTML=`${icon('moon')}<span>${t('theme.dark')}</span>`;
    $('[data-t="system"]',thGroup).innerHTML=`${icon('monitor')}<span>${t('theme.system')}</span>`;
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
  $('#reset').innerHTML=`${icon('reset')}<span>${t('home.reset')}</span>`;
  $('#quit').innerHTML=icon('close');
  $('#quit').setAttribute('aria-label',t('aria.quit'));
  const scLbl=$('.hs small');if(scLbl)scLbl.textContent=t('hud.score');
  $('#lives').setAttribute('aria-label',t('aria.lives'));
  $('#pback').innerHTML=icon('back','flip-rtl');
  $('#pback').setAttribute('aria-label',t('aria.back'));
  const ph2=$('.ph h2');if(ph2)ph2.textContent=t('prog.title');
  $('#pcopy').innerHTML=`${icon('copy')}<span>${t('prog.copy')}</span>`;
}

/* screens & dialogs */
export function go(s){document.querySelectorAll('.screen').forEach(e=>e.classList.toggle('on',e.id===s))}
export function showModal(h){$('#mc').innerHTML=h;$('#modal').classList.add('on');const b=$('#mc button');if(b)b.focus()}
let levelDone=null;
function levelEsc(e){if(e.key==='Escape'&&levelDone){e.preventDefault();levelDone()}}
export function hideModal(){$('#modal').classList.remove('on');const c=$('#modal .conf');if(c)c.remove();document.removeEventListener('keydown',levelEsc);levelDone=null}

/* start-level picker: native radios give radiogroup semantics and arrow-key selection */
const LEVELS=['easy','medium','hard'];
const LEVEL_KEY={easy:'level.easy',medium:'level.medium',hard:'level.hard'};
const levelLabel=v=>t(LEVEL_KEY[v]);
export function levelPicker(id){
  const sel=skillToLevel(save.skill[id]);
  return `<div class="lvg" role="radiogroup" aria-label="${t('level.pick')}">${LEVELS.map(v=>
    `<label class="lvo"><input type="radio" name="lvl" value="${v}"${v===sel?' checked':''}><span>${levelLabel(v)}</span><span class="lck">${icon('check')}</span></label>`).join('')}</div><p class="lvh">${t('level.hint')}</p>`;
}
export function bindLevel(root,id){
  root.querySelectorAll('.lvo input').forEach(inp=>inp.addEventListener('change',()=>{
    if(!inp.checked)return;
    save.skill[id]=levelToSkill(inp.value);
    persist();
    const chip=$(`.lvl[data-lvl="${id}"]`);
    if(chip){
      chip.textContent=t('home.level',{n:Math.floor(save.skill[id])});
      chip.setAttribute('aria-label',`${t('level.pick')}: ${levelLabel(skillToLevel(save.skill[id]))}`);
    }
  }));
}
export function openLevel(id,chip){
  const g=GAMES.find(x=>x.id===id);if(!g)return;
  showModal(`<div class="ico">${g.icon}</div><h2>${t('level.pick')}</h2><p>${t(g.name)}</p>${levelPicker(id)}<button class="btn" id="lvd">${t('level.close')}</button>`);
  bindLevel($('#mc'),id);
  $('#mc input:checked').focus();
  const done=()=>{hideModal();chip.focus()};
  $('#lvd').onclick=done;
  levelDone=done;
  document.addEventListener('keydown',levelEsc);
}
export function say(txt,c=''){const b=$('#banner');b.textContent=txt;b.className=c;void b.offsetWidth;b.className=c+' pulse'}
export function confetti(){
  const c=document.createElement('div');c.className='conf';
  c.innerHTML=Array.from({length:22},()=>`<span style="left:${rnd(0,96)}%;animation-delay:${(Math.random()*.8).toFixed(2)}s;font-size:${rnd(18,32)}px">${pick(['🎉','✨','⭐','🎊','💫'])}</span>`).join('');
  $('#modal').appendChild(c);setTimeout(()=>c.remove(),3000);
}
export function renderHome(){
  const snd=$('#snd');
  snd.innerHTML=icon(save.sound?'sound-on':'sound-off');
  snd.setAttribute('aria-pressed',String(save.sound));
  $('#cards').innerHTML=GAMES.map((g,i)=>{const sk=save.skill[g.id];
    return `<div class="gc" style="--c:${g.color};animation-delay:${i*70}ms"><button class="gcb" data-id="${g.id}"><span class="ic">${g.icon}</span><span class="tx"><b>${t(g.name)}</b><small>${t(g.trains)}</small><span class="lv"><i style="width:${(sk-1)/13*100}%"></i></span></span></button><span class="rt"><button class="lvl" data-lvl="${g.id}" aria-haspopup="dialog" aria-label="${t('level.pick')}: ${levelLabel(skillToLevel(sk))}">${t('home.level',{n:Math.floor(sk)})}</button><small>${t('home.best',{n:save.best[g.id]})}</small></span></div>`}).join('');
}
