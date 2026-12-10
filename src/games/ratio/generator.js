import {rnd,pick,numOpts} from '../../kit/util.js';

const fmt=(val,step,suffix='')=>{
  const opts=numOpts(val,step).map(v=>`${v}${suffix}`);
  return {answer:`${val}${suffix}`,options:opts};
};

/* Generate one GAT percentage, ratio, or average problem at skill `sk` (1..14). */
export function genRatio(sk){
  const kind=sk<4?pick(['pctOf','avg3']):sk<7?pick(['discount','split','whatPct']):sk<10?pick(['prop','missingAvg','revPct']):pick(['succPct','invProp','ratioDiff']);

  if(kind==='pctOf'){
    const p=pick([10,20,25,50,75]),base=(p===25||p===75)?rnd(1,6)*20:rnd(2,12)*10,ans=(p*base)/100;
    return {promptKey:'ratio.q.pctOf',promptVars:{p,w:base},visual:{pct:p},suffix:'',...fmt(ans,5),tipKey:'ratio.tip.pctOf',tipVars:{p,w:base,ans},check:{expected:ans}};
  }
  if(kind==='avg3'){
    const m=rnd(6,25),d1=rnd(1,5),d2=rnd(1,5),a=m-d1,b=m+d2,c=m*3-a-b;
    return {promptKey:'ratio.q.avg3',promptVars:{a,b,c},visual:null,suffix:'',...fmt(m,2),tipKey:'ratio.tip.avg3',tipVars:{sum:a+b+c,ans:m},check:{expected:m}};
  }
  if(kind==='discount'){
    const p=pick([10,20,25,30]),w=rnd(2,10)*20,off=(p*w)/100,ans=w-off;
    return {promptKey:'ratio.q.discount',promptVars:{p,w},visual:{pct:100-p},suffix:'',...fmt(ans,10),tipKey:'ratio.tip.discount',tipVars:{p,w,off,ans},check:{expected:ans}};
  }
  if(kind==='split'){
    const a=rnd(1,5),b=rnd(2,6);if(a===b)return genRatio(sk);
    const unit=rnd(2,9),tot=(a+b)*unit,ans=a*unit;
    return {promptKey:'ratio.q.split',promptVars:{a,b,tot},visual:{a,b},suffix:'',...fmt(ans,unit),tipKey:'ratio.tip.split',tipVars:{a,b,sum:a+b,unit,ans},check:{expected:ans}};
  }
  if(kind==='whatPct'){
    const w=pick([20,25,40,50,80,100]),p=pick([10,15,20,25,30,40,50,60,75,80]);
    if((p*w)%100!==0)return genRatio(sk);
    const part=(p*w)/100;
    return {promptKey:'ratio.q.whatPct',promptVars:{part,w},visual:{pct:p},suffix:'%',...fmt(p,5,'%'),tipKey:'ratio.tip.whatPct',tipVars:{part,w,p},check:{expected:p}};
  }
  if(kind==='prop'){
    const a=rnd(2,6),k=rnd(3,9),b=a*k,c=rnd(a+1,a+6),ans=c*k;
    return {promptKey:'ratio.q.prop',promptVars:{a,b,c},visual:null,suffix:'',...fmt(ans,k),tipKey:'ratio.tip.prop',tipVars:{a,b,k,c,ans},check:{expected:ans}};
  }
  if(kind==='missingAvg'){
    const m=rnd(10,25),a=rnd(m-6,m+4),b=rnd(m-6,m+4),c=m*3-a-b;
    return {promptKey:'ratio.q.missingAvg',promptVars:{a,b,m},visual:null,suffix:'',...fmt(c,3),tipKey:'ratio.tip.missingAvg',tipVars:{m,sum3:m*3,sum2:a+b,ans:c},check:{expected:c}};
  }
  if(kind==='revPct'){
    const p=pick([20,25,50]),ans=p===25?rnd(1,6)*20:rnd(2,12)*10,part=(p*ans)/100;
    return {promptKey:'ratio.q.revPct',promptVars:{p,part},visual:{pct:p},suffix:'',...fmt(ans,10),tipKey:'ratio.tip.revPct',tipVars:{p,part,mult:100/p,ans},check:{expected:ans}};
  }
  if(kind==='succPct'){
    const p=pick([10,20,30]),net=(100+p)*(100-p)/100-100;
    return {promptKey:'ratio.q.succPct',promptVars:{p},visual:null,suffix:'%',...fmt(net,2,'%'),tipKey:'ratio.tip.succPct',tipVars:{p,afterUp:100+p,afterDown:100+net,net},check:{expected:net}};
  }
  if(kind==='invProp'){
    const pairs=[[6,8,4,12],[4,9,6,6],[3,8,6,4],[5,6,3,10],[8,6,12,4]];
    const [w1,d1,w2,d2]=pick(pairs);
    return {promptKey:'ratio.q.invProp',promptVars:{w1,d1,w2},visual:null,suffix:'',...fmt(d2,2),tipKey:'ratio.tip.invProp',tipVars:{w1,d1,prod:w1*d1,w2,ans:d2},check:{expected:d2}};
  }
  const a=rnd(2,5),b=a+rnd(1,4),unit=rnd(3,9),diff=(b-a)*unit,ans=a*unit;
  return {promptKey:'ratio.q.ratioDiff',promptVars:{a,b,diff},visual:{a,b},suffix:'',...fmt(ans,unit),tipKey:'ratio.tip.ratioDiff',tipVars:{a,b,d:b-a,unit,ans},check:{expected:ans}};
}
