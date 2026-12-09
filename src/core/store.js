import {GAMES} from '../games/registry.js';
/* saved progress (this device only) */
export const KEY='brainarcade.v1';
const per=v=>Object.fromEntries(GAMES.map(g=>[g.id,v]));
export const def=()=>({v:2,skill:per(3.5),best:per(0),runs:per(0),seen:{},sound:true,theme:'system',log:[]});
export function load(){
  const d=def();
  try{const s=JSON.parse(localStorage.getItem(KEY)||'null');
    if(s&&typeof s==='object'){for(const k of Object.keys(d)){if(s[k]!==undefined){d[k]=Array.isArray(d[k])?(Array.isArray(s[k])?s[k]:d[k]):(typeof d[k]==='object')?Object.assign({},d[k],s[k]):s[k]}}}}catch(e){}
  return d;
}
export let save=load();
export const resetSave=()=>{save=def()};
export function persist(){try{localStorage.setItem(KEY,JSON.stringify(save))}catch(e){}}
