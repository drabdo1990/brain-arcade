import {test} from 'node:test';
import assert from 'node:assert/strict';
import fs from 'node:fs';
import path from 'node:path';
import {fileURLToPath} from 'node:url';
import {genCompare} from '../src/games/compare/generator.js';
import {genRatio} from '../src/games/ratio/generator.js';
import {genGeo} from '../src/games/geo/generator.js';
import {genPower} from '../src/games/power/generator.js';
import {t,setLang,getLang} from '../src/i18n/index.js';

const ROOT=path.resolve(path.dirname(fileURLToPath(import.meta.url)),'..');
const levels=[1,2,3,3.5,4,5,6,7,8,9,10,11,12,13,14];

test('all 4 GAT generators emit complete EN and AR i18n keys with no unresolved placeholders',()=>{
  const prev=getLang();
  try{
    for(const lang of ['en','ar']){
      setLang(lang);
      for(const sk of levels){
        for(let i=0;i<200;i++){
          for(const [name,q] of [['compare',genCompare(sk)],['ratio',genRatio(sk)],['geo',genGeo(sk)],['power',genPower(sk)]]){
            if(q.promptKey){
              const s=t(q.promptKey,q.promptVars);
              assert.ok(s&&!/\{\w+\}/.test(s),`${name} ${lang} prompt ${q.promptKey}: ${s}`);
            }
            if(q.givenKey){
              const s=t(q.givenKey,q.givenVars);
              assert.ok(s&&!/\{\w+\}/.test(s),`${name} ${lang} given ${q.givenKey}: ${s}`);
            }
            if(q.aKey){
              const s=t(q.aKey);
              assert.ok(s&&!/\{\w+\}/.test(s),`${name} ${lang} aKey ${q.aKey}: ${s}`);
            }
            if(q.bKey){
              const s=t(q.bKey);
              assert.ok(s&&!/\{\w+\}/.test(s),`${name} ${lang} bKey ${q.bKey}: ${s}`);
            }
            const tip=t(q.tipKey,q.tipVars);
            assert.ok(tip&&!/\{\w+\}/.test(tip),`${name} ${lang} tip ${q.tipKey}: ${tip}`);
          }
        }
      }
    }
  }finally{setLang(prev)}
});

test('styles (except tokens.css) contain no raw hex/rgb/rgba and src/ stays ES2019-safe',()=>{
  for(const f of ['styles/base.css','styles/games.css','styles/rtl.css']){
    const s=fs.readFileSync(path.join(ROOT,f),'utf8');
    assert.equal(s.match(/#[0-9a-fA-F]{3,8}(?![a-zA-Z0-9_-])|\brgba?\([^)]+\)/g),null,`raw color in ${f}`);
  }
  const stack=[path.join(ROOT,'src')];
  while(stack.length){
    const dir=stack.pop();
    for(const e of fs.readdirSync(dir,{withFileTypes:true})){
      const p=path.join(dir,e.name);
      if(e.isDirectory())stack.push(p);
      else if(e.name.endsWith('.js')){
        const s=fs.readFileSync(p,'utf8');
        assert.equal(/\?\?=|\?\.[a-zA-Z_$(\[]|\?\?[^=]|\.at\(|replaceAll|Object\.hasOwn/.test(s),false,`unsupported syntax in ${p}`);
      }
    }
  }
});
