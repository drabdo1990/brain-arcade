import {test} from 'node:test';
import assert from 'node:assert/strict';
import {ZONES,zoneById,gamesIn,zoneStats} from '../src/core/zones.js';
import {GAMES} from '../src/games/registry.js';
import en from '../src/i18n/en.js';
import ar from '../src/i18n/ar.js';

test('ZONES order is memory, focus, logic, words, speed',()=>{
  assert.deepEqual(ZONES.map(z=>z.id),['memory','focus','logic','words','speed']);
  assert.equal(zoneById('logic').id,'logic');
  assert.equal(zoneById('missing'),null);
});

test('every game in GAMES belongs to a zone in ZONES',()=>{
  const ids=new Set(ZONES.map(z=>z.id));
  for(const g of GAMES){
    assert.ok(ids.has(g.zone),`${g.id} has unknown zone ${g.zone}`);
  }
  assert.deepEqual(gamesIn('memory',GAMES).map(g=>g.id),['mem','mirror']);
  assert.deepEqual(gamesIn('focus',GAMES).map(g=>g.id),['clash','catch','odd']);
  assert.deepEqual(gamesIn('logic',GAMES).map(g=>g.id),['pattern','math','lights','compare','ratio','geo','power']);
  assert.deepEqual(gamesIn('words',GAMES),[]);
  assert.deepEqual(gamesIn('speed',GAMES),[]);
});

test('zoneStats counts total/played and floors the mean skill',()=>{
  const save={
    skill:{mem:3.8,mirror:3.9,clash:5.0,catch:7.9,odd:2.0},
    runs:{mem:2,mirror:0,clash:1,catch:0,odd:3}
  };
  assert.deepEqual(zoneStats('memory',GAMES,save),{total:2,played:1,level:3});
  assert.deepEqual(zoneStats('focus',GAMES,save),{total:3,played:2,level:4});
  assert.deepEqual(zoneStats('logic',GAMES,{skill:{},runs:{}}),{total:7,played:0,level:3});
});

test('zoneStats returns total 0, played 0, level null for empty zones',()=>{
  const save={skill:{mem:10},runs:{mem:5}};
  assert.deepEqual(zoneStats('words',GAMES,save),{total:0,played:0,level:null});
  assert.deepEqual(zoneStats('speed',GAMES,save),{total:0,played:0,level:null});
});

test('every zone name and blurb key exists in en and ar',()=>{
  for(const z of ZONES){
    assert.ok(Object.hasOwn(en,z.name),`missing en ${z.name}`);
    assert.ok(Object.hasOwn(ar,z.name),`missing ar ${z.name}`);
    assert.ok(Object.hasOwn(en,z.blurb),`missing en ${z.blurb}`);
    assert.ok(Object.hasOwn(ar,z.blurb),`missing ar ${z.blurb}`);
  }
});
