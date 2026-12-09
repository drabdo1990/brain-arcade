import en from './en.js';
import ar from './ar.js';
import {save,persist} from '../core/store.js';

const DICTS={en,ar};
const warned=new Set();
const listeners=new Set();

export const getLang=()=>save.lang==='ar'?'ar':'en';

export function t(key,vars){
  const lang=getLang();
  let str=DICTS[lang][key];
  if(str===undefined){
    if(lang==='ar'&&!warned.has(key)){
      warned.add(key);
      console.warn(`[i18n] Missing ar key: ${key}`);
    }
    str=en[key];
  }
  if(str===undefined)return key;
  if(!vars)return str;
  return str.replace(/\{(\w+)\}/g,(_,k)=>vars[k]!==undefined?String(vars[k]):`{${k}}`);
}

export function applyLang(){
  if(typeof document==='undefined')return;
  const lang=getLang();
  document.documentElement.lang=lang;
  document.documentElement.dir=lang==='ar'?'rtl':'ltr';
}

export function onLangChange(fn){
  listeners.add(fn);
  return ()=>listeners.delete(fn);
}

export function setLang(lang){
  save.lang=lang==='ar'?'ar':'en';
  persist();
  applyLang();
  for(const fn of listeners)fn(save.lang);
}
