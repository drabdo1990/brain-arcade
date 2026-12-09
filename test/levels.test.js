import {test} from 'node:test';
import assert from 'node:assert/strict';
import {LEVELS,levelToSkill,skillToLevel} from '../src/core/levels.js';

test('levelToSkill maps the three start levels to the spec skills',()=>{
  assert.equal(levelToSkill('easy'),1.5);
  assert.equal(levelToSkill('medium'),3.5);
  assert.equal(levelToSkill('hard'),7);
  assert.equal(levelToSkill('nope'),undefined);
});

test('skillToLevel picks the nearest start level, medium on ties',()=>{
  assert.equal(skillToLevel(1),'easy');
  assert.equal(skillToLevel(1.5),'easy');
  assert.equal(skillToLevel(2.5),'medium');
  assert.equal(skillToLevel(3.5),'medium');
  assert.equal(skillToLevel(6),'hard');
  assert.equal(skillToLevel(7),'hard');
  assert.equal(skillToLevel(14),'hard');
});

test('start levels are ordered and inside the 1–14 skill range',()=>{
  const vals=Object.values(LEVELS);
  assert.deepEqual([...vals].sort((a,b)=>a-b),vals);
  for(const v of vals)assert.ok(v>=1&&v<=14,v);
});
