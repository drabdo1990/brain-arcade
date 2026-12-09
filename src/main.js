import {save,persist,resetSave} from './core/store.js';
import {ac,beep} from './core/audio.js';
import {$,go,hideModal,renderHome,applyTheme} from './core/ui.js';
import {launch,quitRun,R} from './core/run.js';
import {renderProg,copySummary} from './core/progress.js';
import {GAMES} from './games/registry.js';
import {GEN,TYPES} from './games/pattern/generator.js';
import {genMath} from './games/math/generator.js';
import {mirrorPuzzle,rotN,mir,pkey} from './games/mirror/generator.js';
import {lightsPuzzle,lightsToggle} from './games/lights/generator.js';

/* wiring */
$('#cards').addEventListener('click',e=>{const b=e.target.closest('.gc');if(b)launch(b.dataset.id)});
$('.seg').addEventListener('click',e=>{const b=e.target.closest('button');if(!b)return;save.theme=b.dataset.t;persist();applyTheme()});
$('#toProg').onclick=()=>{renderProg();go('prog')};
$('#pback').onclick=()=>go('home');
$('#pcopy').onclick=copySummary;
$('#snd').onclick=()=>{save.sound=!save.sound;persist();renderHome();beep(600)};
$('#quit').onclick=quitRun;
/* Timers keep counting while the page is hidden but frames stop, so a phone lock would time out the question: end the run instead. */
document.addEventListener('visibilitychange',()=>{if(document.hidden&&R&&R.active)quitRun()});
document.addEventListener('click',()=>{try{if(save.sound)ac()}catch(e){}},{once:true});
let rt=0;
$('#reset').onclick=e=>{
  const b=e.currentTarget;
  if(rt){clearTimeout(rt);rt=0;resetSave();persist();renderHome();applyTheme();b.textContent='Progress reset'}
  else{b.textContent='Tap again to erase all progress';rt=setTimeout(()=>{rt=0;b.textContent='Reset progress'},3000)}
};
renderHome();applyTheme();
window.__BA={GEN,TYPES,genMath,mirrorPuzzle,lightsPuzzle,lightsToggle,rotN,mir,pkey,get save(){return save},GAMES};
