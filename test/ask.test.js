import {test} from 'node:test';
import assert from 'node:assert/strict';
import {ask,questionGame} from '../src/kit/ask.js';

function makeBtn(i){
  const classes=new Set();
  return {
    dataset:{i:String(i)},
    classList:{add:c=>classes.add(c),contains:c=>classes.has(c)},
    querySelector:()=>null,
    insertAdjacentHTML:()=>{},
    closest(sel){return sel==='.opt'?this:null}
  };
}

function makeHarness({lives=3,aliveInit=true}={}){
  let alive=aliveInit,livesLeft=lives,badCalls=[],finished=0,timeoutFn=null;
  const btns=[0,1,2,3].map(makeBtn);
  let nextBtn={onclick:null,textContent:'',focusCalled:false,focus(){this.focusCalled=true}};
  const tipChildren=[];
  const stage={
    innerHTML:'',
    onclick:null,
    querySelectorAll:()=>btns,
    querySelector:s=>s==='#tipNext'?nextBtn:null,
    insertAdjacentHTML:(_,html)=>{tipChildren.push(html)}
  };
  const ctx={
    stage,
    alive:()=>alive,
    skill:()=>3.5,
    setInfo:()=>{},
    say:()=>{},
    startTimer:(_,fn)=>{timeoutFn=fn},
    stopTimer:()=>{},
    good:()=>10,
    bad:(defer=false)=>{livesLeft--;badCalls.push(defer);if(!defer&&livesLeft<=0)finished++;return livesLeft<=0},
    finish:()=>{finished++},
    t:k=>({ 'gat.next':'Next', 'gat.seeResults':'See results' }[k]||k)
  };
  return {ctx,btns,nextBtn,tipChildren,triggerTimeout:()=>timeoutFn(),setAlive:v=>{alive=v},getBadCalls:()=>badCalls,getFinished:()=>finished};
}

test('ask() without tip calls bad(false) on mistake (parity for existing games)',async()=>{
  const h=makeHarness({lives:1});
  const p=ask(h.ctx,'.opt',0,1000,{slow:'s',no:'n',hold:0,holdNo:0});
  h.ctx.stage.onclick({target:h.btns[2]});
  const keep=await p;
  assert.equal(keep,false);
  assert.deepEqual(h.getBadCalls(),[false]);
  assert.equal(h.getFinished(),1);
  assert.equal(h.tipChildren.length,0);
});

test('ask() with tip pauses on wrong answer and advances only after #tipNext click',async()=>{
  const h=makeHarness({lives:3});
  const p=ask(h.ctx,'.opt',1,1000,{slow:'s',no:'n',hold:0,holdNo:0,tip:'Use trick X',nextLabel:'Next',finalLabel:'See results'});
  h.ctx.stage.onclick({target:h.btns[0]});
  await new Promise(r=>setTimeout(r,15));
  assert.deepEqual(h.getBadCalls(),[true]);
  assert.equal(h.tipChildren.length,1);
  assert.ok(h.tipChildren[0].includes('Use trick X'));
  assert.ok(h.tipChildren[0].includes('Next'));
  assert.equal(h.nextBtn.focusCalled,true);
  h.nextBtn.onclick();
  assert.equal(await p,true);
  assert.equal(h.getFinished(),0);
});

test('ask() with tip on final life defers finish() until #tipNext (See results) is clicked',async()=>{
  const h=makeHarness({lives:1});
  const p=ask(h.ctx,'.opt',1,1000,{slow:'s',no:'n',hold:0,holdNo:0,tip:'Final tip',nextLabel:'Next',finalLabel:'See results'});
  h.triggerTimeout();
  await new Promise(r=>setTimeout(r,15));
  assert.deepEqual(h.getBadCalls(),[true]);
  assert.equal(h.getFinished(),0);
  assert.ok(h.tipChildren[0].includes('See results'));
  h.nextBtn.onclick();
  assert.equal(await p,false);
  assert.equal(h.getFinished(),1);
});

test('ask() with tip does not call finish() if player quits mid-tip',async()=>{
  const h=makeHarness({lives:1});
  const p=ask(h.ctx,'.opt',1,1000,{slow:'s',no:'n',hold:0,holdNo:0,tip:'Mid-quit tip',nextLabel:'Next',finalLabel:'See results'});
  h.ctx.stage.onclick({target:h.btns[0]});
  await new Promise(r=>setTimeout(r,15));
  h.setAlive(false);
  h.nextBtn.onclick();
  assert.equal(await p,false);
  assert.equal(h.getFinished(),0);
});

test('questionGame() skips tip when answer is correct',async()=>{
  const h=makeHarness({lives:3});
  const start=questionGame({
    max:1,sel:'.opt',
    info:()=>'1/1',
    generate:()=>({ans:2,tip:'Should not show'}),
    say:()=>['Go'],
    render:()=>{},
    answerIndex:q=>q.ans,
    time:()=>1000,
    msgs:()=>({slow:'s',no:'n'}),
    holds:{hold:0,holdNo:0},
    tip:q=>q.tip
  });
  const run=start(h.ctx);
  await new Promise(r=>setTimeout(r,10));
  h.ctx.stage.onclick({target:h.btns[2]});
  await run;
  assert.equal(h.tipChildren.length,0);
  assert.equal(h.getFinished(),1);
});

test('ask() calls scrollIntoView({block:"nearest"}) on #tipNext when available',async()=>{
  const h=makeHarness({lives:3});
  let scrolledArg=null;
  h.nextBtn.scrollIntoView=arg=>{scrolledArg=arg};
  const p=ask(h.ctx,'.opt',1,1000,{slow:'s',no:'n',hold:0,holdNo:0,tip:'Check scroll',nextLabel:'Next',finalLabel:'See results'});
  h.ctx.stage.onclick({target:h.btns[0]});
  await new Promise(r=>setTimeout(r,15));
  assert.equal(h.nextBtn.focusCalled,true);
  assert.deepEqual(scrolledArg,{block:'nearest'});
  h.nextBtn.onclick();
  assert.equal(await p,true);
});
