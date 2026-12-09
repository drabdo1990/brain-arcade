import {rnd,pick,icon} from '../kit/util.js';
import {save,persist} from './store.js';
import {GAMES} from '../games/registry.js';
import {t,getLang} from '../i18n/index.js';
import {levelToSkill,skillToLevel} from './levels.js';
import {ZONES,zoneById,gamesIn,zoneStats} from './zones.js';
export const $=(s,r=document)=>r.querySelector(s);

let currentZone=null,lastZone=null,pushedHash=false;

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
  const map=$('#map');if(map)map.setAttribute('aria-label',t('aria.map'));
  const zback=$('#zback');
  if(zback){
    zback.innerHTML=icon('back','flip-rtl');
    zback.setAttribute('aria-label',t('aria.backToMap'));
  }
  $('#toProg').textContent=t('home.progressBtn');
  const disc=$('#disclaimer');if(disc)disc.textContent=t('home.disclaimer');
  $('#reset').innerHTML=`${icon('reset')}<span>${t('home.reset')}</span>`;
  const priv=$('#privacy');if(priv)priv.textContent=t('home.privacy');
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
let modalDone=null;
function modalEsc(e){if(e.key==='Escape'&&modalDone){e.preventDefault();modalDone()}}
export function hideModal(){$('#modal').classList.remove('on');const c=$('#modal .conf');if(c)c.remove();document.removeEventListener('keydown',modalEsc);modalDone=null}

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
    const sk=levelToSkill(inp.value);
    save.skill[id]=sk;
    persist();
    const chip=$(`.lvl[data-lvl="${id}"]`);
    if(chip){
      chip.textContent=t('home.level',{n:Math.floor(sk)});
      chip.setAttribute('aria-label',`${t('level.pick')}: ${levelLabel(skillToLevel(sk))}`);
      const card=chip.closest('.gc');
      const bar=card?card.querySelector('.lv i'):null;
      if(bar)bar.style.width=`${(sk-1)/13*100}%`;
    }
    if(currentZone){
      const zs=$('#zstats');
      if(zs)zs.textContent=zoneStatsText(zoneStats(currentZone,GAMES,save));
    }
    renderMap();
  }));
}
export function openLevel(id,chip){
  const g=GAMES.find(x=>x.id===id);if(!g)return;
  showModal(`<div class="ico">${g.icon}</div><h2>${t('level.pick')}</h2><p>${t(g.name)}</p>${levelPicker(id)}<button class="btn" id="lvd">${t('level.close')}</button>`);
  bindLevel($('#mc'),id);
  $('#mc input:checked').focus();
  const done=()=>{hideModal();if(chip)chip.focus()};
  $('#lvd').onclick=done;
  modalDone=done;
  document.addEventListener('keydown',modalEsc);
}
export function say(txt,c=''){const b=$('#banner');b.textContent=txt;b.className=c;void b.offsetWidth;b.className=c+' pulse'}
export function confetti(){
  const c=document.createElement('div');c.className='conf';
  c.innerHTML=Array.from({length:22},()=>`<span style="left:${rnd(0,96)}%;animation-delay:${(Math.random()*.8).toFixed(2)}s;font-size:${rnd(18,32)}px">${pick(['🎉','✨','⭐','🎊','💫'])}</span>`).join('');
  $('#modal').appendChild(c);setTimeout(()=>c.remove(),3000);
}

function zoneStatsText(st){
  if(!st.total)return t('zone.soon');
  if(!st.played)return t('zone.new');
  return t('zone.stats',{lv:st.level,played:st.played,total:st.total});
}

function renderMap(){
  const map=$('#map');if(!map)return;
  map.innerHTML=ZONES.map((z,i)=>{
    const st=zoneStats(z.id,GAMES,save),locked=st.total===0;
    return `<button class="znode${locked?' locked':''}" data-zone="${z.id}" style="--c:${z.color};animation-delay:${i*60}ms"${locked?' aria-disabled="true"':''}><span class="zic" aria-hidden="true">${z.icon}</span><span class="ztx"><b>${t(z.name)}</b><small>${t(z.blurb)}</small><span class="zst">${locked?`${icon('lock')}<span>${t('zone.soon')}</span>`:zoneStatsText(st)}</span></span></button>`;
  }).join('');
}

export function renderZone(zoneId){
  const z=zoneById(zoneId);if(!z)return;
  const list=gamesIn(zoneId,GAMES),st=zoneStats(zoneId,GAMES,save);
  const screen=$('#zone');
  if(screen)screen.style.setProperty('--c',z.color);
  const zi=$('#zicon');if(zi)zi.textContent=z.icon;
  const zt=$('#ztitle');if(zt)zt.textContent=t(z.name);
  const zs=$('#zstats');if(zs)zs.textContent=zoneStatsText(st);
  $('#cards').innerHTML=list.map((g,i)=>{const sk=save.skill[g.id];
    return `<div class="gc" style="--c:${g.color};animation-delay:${i*70}ms"><button class="gcb" data-id="${g.id}"><span class="ic">${g.icon}</span><span class="tx"><b>${t(g.name)}</b><small>${t(g.trains)}</small><span class="lv"><i style="width:${(sk-1)/13*100}%"></i></span></span></button><span class="rt"><button class="lvl" data-lvl="${g.id}" aria-haspopup="dialog" aria-label="${t('level.pick')}: ${levelLabel(skillToLevel(sk))}">${t('home.level',{n:Math.floor(sk)})}</button><small>${t('home.best',{n:save.best[g.id]})}</small></span></div>`}).join('');
}

export function renderHome(){
  const snd=$('#snd');
  snd.innerHTML=icon(save.sound?'sound-on':'sound-off');
  snd.setAttribute('aria-pressed',String(save.sound));
  renderMap();
  if(currentZone)renderZone(currentZone);
}

export function openZone(zoneId,triggerEl){
  const z=zoneById(zoneId);if(!z)return;
  if(!gamesIn(zoneId,GAMES).length){
    showModal(`<div class="ico">${z.icon}</div><h2>${t(z.name)}</h2><p>${t('zone.soonBody',{name:t(z.name)})}</p><button class="btn" id="zok">${t('zone.ok')}</button>`);
    const done=()=>{hideModal();if(triggerEl)triggerEl.focus()};
    $('#zok').onclick=done;
    modalDone=done;
    document.addEventListener('keydown',modalEsc);
    return;
  }
  pushedHash=true;
  const target='#zone='+zoneId;
  if(location.hash===target)route(true);
  else location.hash=target;
}

export function leaveZone(){
  if(pushedHash){pushedHash=false;history.back();return}
  if(location.hash)location.hash='';
  else route(true);
}

export function route(fromNav=false){
  const m=/^#zone=([a-z0-9_-]+)$/i.exec(location.hash||'');
  const zid=m?m[1]:null,z=zid?zoneById(zid):null;
  if(z&&gamesIn(z.id,GAMES).length>0){
    currentZone=z.id;
    lastZone=z.id;
    renderHome();
    go('zone');
    if(fromNav){const b=$('#zback');if(b)b.focus()}
    return;
  }
  if(location.hash)history.replaceState(null,'',location.pathname+location.search);
  const prev=currentZone;
  currentZone=null;
  pushedHash=false;
  renderHome();
  go('home');
  const ret=prev||(fromNav?lastZone:null);
  if(ret){const node=$(`.znode[data-zone="${ret}"]`);if(node)node.focus()}
}

export function backToMenu(gameId){
  const g=gameId?GAMES.find(x=>x.id===gameId):null;
  const zid=g?g.zone:currentZone;
  if(zid&&zoneById(zid)&&gamesIn(zid,GAMES).length>0){
    currentZone=zid;
    lastZone=zid;
    const target='#zone='+zid;
    if(location.hash!==target)history.replaceState(null,'',target);
    renderHome();
    go('zone');
    const b=$('#zback');if(b)b.focus();
    return;
  }
  currentZone=null;
  if(location.hash)history.replaceState(null,'',location.pathname+location.search);
  renderHome();
  go('home');
}
