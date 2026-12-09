import {GAMES} from '../games/registry.js';
/* saved progress (this device only) */
export const KEY='brainarcade.v1';
const per=v=>Object.fromEntries(GAMES.map(g=>[g.id,v]));
const defaultLang=()=>typeof navigator!=='undefined'&&((navigator.language||'').toLowerCase().startsWith('ar'))?'ar':'en';
export const def=()=>({v:2,lang:defaultLang(),skill:per(3.5),best:per(0),runs:per(0),seen:{},sound:true,theme:'system',log:[]});
export function load(){
  const d=def();
  if(typeof localStorage==='undefined')return d;
  try{const s=JSON.parse(localStorage.getItem(KEY)||'null');
    if(s&&typeof s==='object'){for(const k of Object.keys(d)){if(s[k]!==undefined){d[k]=Array.isArray(d[k])?(Array.isArray(s[k])?s[k]:d[k]):(typeof d[k]==='object')?Object.assign({},d[k],s[k]):s[k]}}}}catch(e){}
  return d;
}
export let save=load();
export const resetSave=()=>{const lang=save.lang;save=def();save.lang=lang};
export function persist(){if(typeof localStorage==='undefined')return;try{localStorage.setItem(KEY,JSON.stringify(save))}catch(e){}}
