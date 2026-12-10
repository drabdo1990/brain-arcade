import {rnd,pick} from '../../kit/util.js';

const ansOf=(a,b)=>a>b?0:b>a?1:2;
const sup=(b,e)=>`${b}<sup>${e}</sup>`;

/** Generates one quantitative comparison puzzle calibrated to skill `sk` (1..14). */
export function genCompare(sk){
  const tier=sk<4?pick(['mul','half','sum']):sk<7?pick(['frac','pct','dec']):sk<10?pick(['root','pow','nei_alg','frac']):pick(['bigpow','nei_trap','alg_bound','rect_trap','root']);

  if(tier==='mul'){
    const x=rnd(3,9),y=rnd(3,9),p=x*y,d=pick([-4,-2,-1,0,1,2,4]),b=p+d;
    return {aHtml:`${x} × ${y}`,bHtml:`${b}`,givenKey:null,givenVars:null,ans:ansOf(p,b),tipKey:'compare.tip.mul',tipVars:{x,y,p},check:{type:'num',aVal:p,bVal:b}};
  }
  if(tier==='half'){
    const h=rnd(6,24),w=h*2,d=pick([-3,-1,0,2,3]),b=h+d;
    return {aHtml:`1/2 × ${w}`,bHtml:`${b}`,givenKey:null,givenVars:null,ans:ansOf(h,b),tipKey:'compare.tip.half',tipVars:{w,h},check:{type:'num',aVal:h,bVal:b}};
  }
  if(tier==='sum'){
    const x=rnd(12,38),y=rnd(11,39),p=x+y,d=pick([-3,-1,0,1,3]),b=p+d;
    return {aHtml:`${x} + ${y}`,bHtml:`${b}`,givenKey:null,givenVars:null,ans:ansOf(p,b),tipKey:'compare.tip.sum',tipVars:{x,y,p},check:{type:'num',aVal:p,bVal:b}};
  }
  if(tier==='frac'){
    const d1=rnd(3,8),n1=rnd(1,d1-1),d2=rnd(3,9),n2=rnd(1,d2-1);
    const L=n1*d2,R=n2*d1;
    return {aHtml:`${n1}/${d1}`,bHtml:`${n2}/${d2}`,givenKey:null,givenVars:null,ans:ansOf(L,R),tipKey:'compare.tip.cross',tipVars:{n1,d2,n2,d1,L,R},check:{type:'num',aVal:L,bVal:R}};
  }
  if(tier==='dec'){
    const fr=pick([[1,2,50],[1,4,25],[3,4,75],[1,5,20],[2,5,40],[3,5,60],[4,5,80]]);
    const d=pick([-10,-5,0,5,10]),bPct=fr[2]+d,bDec=(bPct/100).toFixed(2).replace(/0$/,'');
    return {aHtml:`${fr[0]}/${fr[1]}`,bHtml:`${bDec}`,givenKey:null,givenVars:null,ans:ansOf(fr[2],bPct),tipKey:'compare.tip.dec',tipVars:{n:fr[0],d:fr[1],pct:fr[2]},check:{type:'num',aVal:fr[2],bVal:bPct}};
  }
  if(tier==='pct'){
    const p1=pick([10,20,25,50]),w1=rnd(2,9)*20,v1=(p1*w1)/100;
    const p2=pick([10,20,25,50]),w2=rnd(2,9)*20,v2=(p2*w2)/100;
    return {aHtml:`${p1}% × ${w1}`,bHtml:`${p2}% × ${w2}`,givenKey:null,givenVars:null,ans:ansOf(v1,v2),tipKey:'compare.tip.pct',tipVars:{v1,v2},check:{type:'num',aVal:v1,bVal:v2}};
  }
  if(tier==='root'){
    const r=rnd(4,12),off=pick([-3,-1,0,1,3]),n=r*r+off;
    return {aHtml:`√${n}`,bHtml:`${r}`,givenKey:null,givenVars:null,ans:ansOf(n,r*r),tipKey:'compare.tip.squareBoth',tipVars:{a:n,b:r*r},check:{type:'num',aVal:n,bVal:r*r}};
  }
  if(tier==='pow'){
    if(Math.random()<.5){
      const b=pick([2,3,4,5]),e=rnd(2,4),v=Math.pow(b,e),d=pick([-4,0,4]),rhs=v+d;
      return {aHtml:sup(b,e),bHtml:`${rhs}`,givenKey:null,givenVars:null,ans:ansOf(v,rhs),tipKey:'compare.tip.powVal',tipVars:{b,e,v},check:{type:'num',aVal:v,bVal:rhs}};
    }
    const base=-rnd(2,3),e1=pick([2,4]),e2=pick([3,5]),v1=Math.pow(base,e1),v2=Math.pow(base,e2);
    return {aHtml:sup(`(${base})`,e1),bHtml:sup(`(${base})`,e2),givenKey:null,givenVars:null,ans:ansOf(v1,v2),tipKey:'compare.tip.evenOddPow',tipVars:{},check:{type:'num',aVal:v1,bVal:v2}};
  }
  if(tier==='nei_alg'){
    const k=rnd(2,5);
    if(Math.random()<.5){
      return {aHtml:sup('x',2),bHtml:'x',givenKey:null,givenVars:null,ans:3,tipKey:'compare.tip.try01',tipVars:{},check:{type:'nei',w1:[4,2],w2:[0.25,0.5]}};
    }
    return {aHtml:'2x',bHtml:`x + ${k}`,givenKey:null,givenVars:null,ans:3,tipKey:'compare.tip.tryPlug',tipVars:{a:0,b:k,c:k+2},check:{type:'nei',w1:[0,k],w2:[2*(k+2),(k+2)+k]}};
  }
  if(tier==='bigpow'){
    const p=pick([
      [sup(2,30),sup(3,20),8,9,'8','9'],
      [sup(2,40),sup(3,30),16,27,'16','27'],
      [sup(4,15),sup(2,30),1,1,'4¹⁵','2³⁰'],
      [sup(9,10),sup(3,20),1,1,'9¹⁰','3²⁰'],
      [sup(5,20),sup(2,40),25,16,'25','16']
    ]);
    return {aHtml:p[0],bHtml:p[1],givenKey:null,givenVars:null,ans:ansOf(p[2],p[3]),tipKey:'compare.tip.sameExp',tipVars:{lhs:p[4],rhs:p[5]},check:{type:'num',aVal:p[2],bVal:p[3]}};
  }
  if(tier==='alg_bound'){
    if(Math.random()<.5){
      return {aHtml:sup('x',2),bHtml:'x',givenKey:'compare.given.gt1',givenVars:null,ans:0,tipKey:'compare.tip.gt1',tipVars:{},check:{type:'num',aVal:4,bVal:2}};
    }
    return {aHtml:sup('x',2),bHtml:'x',givenKey:'compare.given.bt01',givenVars:null,ans:1,tipKey:'compare.tip.bt01',tipVars:{},check:{type:'num',aVal:0.25,bVal:0.5}};
  }
  if(tier==='rect_trap'){
    const p=rnd(4,7)*4;
    return {aHtml:null,aKey:'compare.val.area',bHtml:`${(p/4)*(p/4)-1}`,bKey:null,givenKey:'compare.given.perim',givenVars:{p},ans:3,tipKey:'compare.tip.rectArea',tipVars:{p},check:{type:'nei',w1:[(p/4)*(p/4),(p/4)*(p/4)-1],w2:[p/2-1,(p/4)*(p/4)-1]}};
  }
  // nei_trap: a > b => a^2 vs b^2
  return {aHtml:sup('a',2),aKey:null,bHtml:sup('b',2),bKey:null,givenKey:'compare.given.agtb',givenVars:null,ans:3,tipKey:'compare.tip.negSq',tipVars:{},check:{type:'nei',w1:[9,4],w2:[1,4]}};
}
