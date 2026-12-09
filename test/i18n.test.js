import {test} from 'node:test';
import assert from 'node:assert/strict';
import fs from 'node:fs';
import path from 'node:path';
import {fileURLToPath} from 'node:url';
import en from '../src/i18n/en.js';
import ar from '../src/i18n/ar.js';
import {t,setLang,getLang} from '../src/i18n/index.js';
import {GAMES} from '../src/games/registry.js';
import {COL} from '../src/games/clash/data.js';
import {ODD} from '../src/games/odd/data.js';

const ROOT=path.resolve(path.dirname(fileURLToPath(import.meta.url)),'..');

function walkJs(dir,out=[]){
  for(const ent of fs.readdirSync(dir,{withFileTypes:true})){
    const p=path.join(dir,ent.name);
    if(ent.isDirectory())walkJs(p,out);
    else if(ent.name.endsWith('.js'))out.push(p);
  }
  return out;
}

const varsOf=s=>[...s.matchAll(/\{(\w+)\}/g)].map(m=>m[1]).sort();

test('en and ar dictionaries have identical keys, non-empty strings, and matching placeholders',()=>{
  const enKeys=Object.keys(en).sort();
  const arKeys=Object.keys(ar).sort();
  assert.deepEqual(arKeys,enKeys);
  for(const k of enKeys){
    assert.equal(typeof en[k],'string',`en[${k}]`);
    assert.equal(typeof ar[k],'string',`ar[${k}]`);
    assert.ok(en[k].trim().length>0,`empty en[${k}]`);
    assert.ok(ar[k].trim().length>0,`empty ar[${k}]`);
    assert.deepEqual(varsOf(ar[k]),varsOf(en[k]),`placeholder mismatch on ${k}`);
  }
});

test('every t(...) key used in src/ and in GAMES metadata exists in en and ar',()=>{
  const files=walkJs(path.join(ROOT,'src'));
  const used=new Set();
  for(const f of files){
    const src=fs.readFileSync(f,'utf8');
    for(const m of src.matchAll(/\b(?:ctx\.)?(?:t|tr)\(\s*['"]([^'"]+)['"]/g)){
      used.add(m[1]);
    }
  }
  for(const g of GAMES){
    used.add(g.name);
    used.add(g.trains);
    used.add(g.how);
  }
  assert.ok(used.size>30,'expected to find i18n keys in src/');
  for(const k of used){
    assert.ok(Object.hasOwn(en,k),`missing en key: ${k}`);
    assert.ok(Object.hasOwn(ar,k),`missing ar key: ${k}`);
  }
});

test('t() interpolates variables, switches languages, and warns once on missing ar key',()=>{
  const prevLang=getLang();
  const prevWarn=console.warn;
  const savedVal=ar['msg.yes'];
  const warnings=[];
  console.warn=msg=>warnings.push(String(msg));
  try{
    setLang('en');
    assert.equal(getLang(),'en');
    assert.equal(t('home.level',{n:5}),'Lv 5');

    setLang('ar');
    assert.equal(getLang(),'ar');
    assert.equal(t('home.level',{n:5}),'مستوى 5');

    delete ar['msg.yes'];
    assert.equal(t('msg.yes'),en['msg.yes']);
    assert.equal(t('msg.yes'),en['msg.yes']);
    assert.equal(warnings.length,1);
  }finally{
    ar['msg.yes']=savedVal;
    console.warn=prevWarn;
    setLang(prevLang);
  }
});

test('Arabic game content: Color Clash words and Odd One Out hardAr pairs',()=>{
  assert.deepEqual(COL.map(c=>c.ar),['أحمر','أزرق','أخضر','أصفر','بنفسجي']);
  assert.equal(ODD.hardAr.length,11);
  for(const pair of ODD.hardAr){
    assert.equal(pair.length,2);
    assert.notEqual(pair[0],pair[1]);
  }
});
