import {clamp,sleep} from '../kit/util.js';
import {startTimer,stopTimer} from '../kit/timer.js';
import {save,persist} from './store.js';
import {beep,sfx,vib} from './audio.js';
import {$,go,showModal,hideModal,confetti,say,renderHome} from './ui.js';
import {GAMES} from '../games/registry.js';

/* run state, scoring, adaptive difficulty */
export let R=null;
export const skillNow=()=>save.skill[R.g.id];
function newRun(g){R={g,token:Math.random(),active:true,score:0,lives:3,combo:0,maxCombo:0,good:0,bad:0,total:0,startSkill:save.skill[g.id],info:'',raf:0,t0:Date.now()}}
/* Skill moves up a little on success and down more on a mistake: it settles where the player succeeds about two times in three.
   The first two runs of each game move faster so older kids reach a fitting level quickly. */
function adjust(d){
  const id=R.g.id,fast=save.runs[id]<2;
  const step=d>0?d*(fast?1.6:1):d*(fast?.8:1);
  save.skill[id]=clamp(save.skill[id]+step,1,14);
}
const mult=()=>1+Math.min(4,Math.floor(R.combo/3));
export function hud(){
  if(!R)return;
  $('#sc').textContent=R.score;
  $('#lives').textContent='❤️'.repeat(Math.max(0,R.lives))+'🖤'.repeat(Math.max(0,3-R.lives));
  const m=mult();
  $('#mid').innerHTML=`${R.info||''}${m>1?`<span class="cmb">🔥 ×${m}</span>`:''}`;
}
export function setInfo(t){R.info=t;hud()}
export function good(bonus=0){R.total++;R.good++;R.combo++;R.maxCombo=Math.max(R.maxCombo,R.combo);const p=(10+bonus)*mult();R.score+=p;adjust(.3);sfx('ok');hud();return p}
export function bad(){R.total++;R.bad++;R.combo=0;adjust(-.6);R.lives--;sfx('no');vib();hud();if(R.lives<=0){finish();return true}return false}
export function soft(){R.total++;R.bad++;R.combo=0;adjust(-.3);sfx('soft');hud()}
export function finish(){
  if(!R||!R.active)return;
  R.active=false;stopTimer();cancelAnimationFrame(R.raf);
  const id=R.g.id,nb=R.score>save.best[id];
  save.runs[id]++;if(nb)save.best[id]=R.score;
  save.log.push({t:Date.now(),g:id,s:R.score,a:R.total?Math.round(100*R.good/R.total):0,l:Math.round(save.skill[id]*100)/100,m:Math.max(1,Math.round((Date.now()-R.t0)/1000))});
  if(save.log.length>300)save.log=save.log.slice(-300);
  persist();
  const run=R;setTimeout(()=>{if(R===run)showResults(nb)},700); /* skipped if the player quit or started another run meanwhile */
}

/* What a game's start(ctx) gets: everything it needs from the current run, so games never import core/. */
function makeCtx(){
  const tok=R.token,alive=()=>R&&R.active&&R.token===tok;
  return {R,alive,stage:$('#stage'),skill:skillNow,setInfo,say,good,bad,soft,finish,startTimer,stopTimer,beep,sfx,sleep,
    wait:async ms=>{await sleep(ms);return alive()}};
}
export function launch(id){
  const g=GAMES.find(x=>x.id===id);
  if(!save.seen[id]){
    showModal(`<div class="ico">${g.icon}</div><h2>${g.name}</h2><p>${g.how}</p><p><b>3 lives.</b> Keep a streak going for bonus points!</p><button class="btn" id="go">Let’s go!</button>`);
    $('#go').onclick=()=>{save.seen[id]=true;persist();hideModal();startRun(g)};
  }else startRun(g);
}
function startRun(g){
  newRun(g);go('play');hideModal();
  $('#stage').innerHTML='';$('#stage').onclick=null;
  $('#timer i').style.width='100%';$('#timer i').className='';
  say('');hud();
  g.start(makeCtx()).catch(e=>{console.error(e)});
}
export function quitRun(){
  if(R){if(R.active)save.skill[R.g.id]=R.startSkill;R.active=false;stopTimer();cancelAnimationFrame(R.raf)}
  R=null;hideModal();$('#stage').innerHTML='';renderHome();go('home');
}
function showResults(nb){
  if(!R)return;
  const acc=R.total?R.good/R.total:0;
  let stars=!R.total?0:acc>=.85?3:acc>=.65?2:1;if(R.good<3)stars=Math.min(stars,1);
  const t=['Give it another go!','Good try!','Nice work!','Brilliant!'][stars];
  const a=Math.floor(R.startSkill),b=Math.floor(save.skill[R.g.id]);
  if(stars>=2){sfx('win');setTimeout(confetti,60)}
  showModal(`<h2>${t}</h2><div class="stars">${'⭐'.repeat(stars)}${'☆'.repeat(3-stars)}</div><div class="big">${R.score}</div>${nb?'<div class="nb">🏆 NEW BEST!</div>':''}
  <div class="st"><div><b>${Math.round(acc*100)}%</b>accuracy</div><div><b>${R.maxCombo}</b>best streak</div><div><b>Lv ${b}</b>${b>a?'⬆️ level up!':b<a?'a bit easier':'your level'}</div></div>
  <button class="btn" id="again">Play again</button><button class="btn alt" id="menu">Menu</button>`);
  const g=R.g;
  $('#again').onclick=()=>startRun(g);
  $('#menu').onclick=()=>{hideModal();renderHome();go('home')};
}
