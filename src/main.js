import {save,persist,resetSave} from './core/store.js';
import {ac,beep} from './core/audio.js';
import {$,go,renderHome,renderChrome,applyTheme,openLevel,openZone,leaveZone,route} from './core/ui.js';
import {launch,quitRun,abortRun,hud,R} from './core/run.js';
import {renderProg,copySummary} from './core/progress.js';
import {t,setLang,getLang,applyLang,onLangChange} from './i18n/index.js';
import {icon} from './kit/util.js';
import {ZONES,gamesIn,zoneStats} from './core/zones.js';
import {GAMES} from './games/registry.js';
import {GEN,TYPES} from './games/pattern/generator.js';
import {genMath} from './games/math/generator.js';
import {mirrorPuzzle,rotN,mir,pkey} from './games/mirror/generator.js';
import {lightsPuzzle,lightsToggle} from './games/lights/generator.js';
import {genCompare} from './games/compare/generator.js';
import {genRatio} from './games/ratio/generator.js';
import {genGeo} from './games/geo/generator.js';
import {genPower} from './games/power/generator.js';

/* wiring */
$('#map').addEventListener('click',e=>{const b=e.target.closest('.znode');if(b)openZone(b.dataset.zone,b)});
$('#zback').onclick=leaveZone;
$('#cards').addEventListener('click',e=>{const l=e.target.closest('.lvl');if(l){openLevel(l.dataset.lvl,l);return}const b=e.target.closest('[data-id]');if(b)launch(b.dataset.id)});
$('.seg.theme').addEventListener('click',e=>{const b=e.target.closest('button');if(!b)return;save.theme=b.dataset.t;persist();applyTheme()});
$('.seg.lang').addEventListener('click',e=>{const b=e.target.closest('button');if(!b)return;setLang(b.dataset.l)});
$('#toProg').onclick=()=>{renderProg();go('prog')};
$('#pback').onclick=()=>go('home');
$('#pcopy').onclick=copySummary;
$('#snd').onclick=()=>{save.sound=!save.sound;persist();renderHome();beep(600)};
$('#quit').onclick=quitRun;
window.addEventListener('hashchange',()=>{if(R)abortRun();route(true)});
/* Timers keep counting while the page is hidden but frames stop, so a phone lock would time out the question: end the run instead. */
document.addEventListener('visibilitychange',()=>{if(document.hidden&&R&&R.active)quitRun()});
document.addEventListener('click',()=>{try{if(save.sound)ac()}catch(e){}},{once:true});
let rt=0;
$('#reset').onclick=e=>{
  const b=e.currentTarget;
  if(rt){clearTimeout(rt);rt=0;resetSave();persist();renderHome();applyTheme();b.innerHTML=`${icon('reset')}<span>${t('home.resetDone')}</span>`}
  else{b.innerHTML=`${icon('reset')}<span>${t('home.resetConfirm')}</span>`;rt=setTimeout(()=>{rt=0;b.innerHTML=`${icon('reset')}<span>${t('home.reset')}</span>`},3000)}
};
onLangChange(()=>{
  clearTimeout(rt);rt=0;
  renderChrome();
  renderHome();
  if($('#prog').classList.contains('on'))renderProg();
  if(R&&R.active)hud();
});
applyLang();renderChrome();applyTheme();route(false);
window.__BA={GEN,TYPES,genMath,genCompare,genRatio,genGeo,genPower,mirrorPuzzle,lightsPuzzle,lightsToggle,rotN,mir,pkey,get save(){return save},GAMES,ZONES,gamesIn,zoneStats,t,setLang,getLang};
