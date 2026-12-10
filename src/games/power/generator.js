import {rnd,pick,shuffle,numOpts} from '../../kit/util.js';

const sup=(b,e)=>`${b}<sup>${e}</sup>`;

function modPow(b,e,m){
  let r=1%m,x=b%m,p=e;
  while(p>0){if(p&1)r=(r*x)%m;x=(x*x)%m;p>>=1}
  return r;
}

function expOpts(b,e,traps){
  const s=new Set([e]);
  for(const v of traps)if(s.size<4&&v>=1)s.add(v);
  for(const o of shuffle([1,-1,2,-2,3,-3,4,-4])){if(s.size>=4)break;if(e+o>=1)s.add(e+o)}
  let k=1;while(s.size<4){if(e+k>=1)s.add(e+k);k++}
  return shuffle([...s]).map(v=>sup(b,v));
}

function pickFrom(ans,pool){
  return shuffle([ans].concat(shuffle(pool.filter(v=>v!==ans)).slice(0,3))).map(String);
}

function digitSum(n){
  let s=0,x=n;
  while(x>0){s+=x%10;x=Math.floor(x/10)}
  return s;
}

const valQ=(exprHtml,promptKey,promptVars,ans,step,tipKey,tipVars)=>({
  exprHtml,promptKey,promptVars,
  answer:String(ans),
  options:numOpts(ans,step).map(String),
  tipKey,tipVars,
  check:{type:'val',expected:ans}
});

/** Generate one GAT powers, roots, or divisibility shortcut puzzle at skill `sk` (1..14). */
export function genPower(sk){
  const kind=sk<4?pick(['sq','sqrt','sq_sum'])
    :sk<7?pick(['exp_law','div'])
    :sk<10?pick(['diff_sq','add_pow','root_simp'])
    :pick(['units','factor_pow','mod_rem','sq_id']);

  if(kind==='sq'){
    const n=rnd(2,12),ans=n*n;
    return valQ(sup(n,2),'power.q.eval',{},ans,n,'power.tip.sq',{n,ans});
  }
  if(kind==='sqrt'){
    const n=rnd(2,12),sq=n*n;
    return valQ(`√${sq}`,'power.q.eval',{},n,2,'power.tip.sqrt',{sq,n});
  }
  if(kind==='sq_sum'){
    if(Math.random()<.5){
      const a=rnd(2,7),b=rnd(2,7),a2=a*a,b2=b*b,ans=a2+b2;
      return valQ(`${sup(a,2)} + ${sup(b,2)}`,'power.q.eval',{},ans,3,'power.tip.sqSum',{a,b,a2,b2,ans});
    }
    const a=rnd(2,9),b=rnd(2,9),a2=a*a,b2=b*b,ans=a+b;
    return valQ(`√${a2} + √${b2}`,'power.q.eval',{},ans,2,'power.tip.sqrtSum',{a2,b2,a,b,ans});
  }
  if(kind==='exp_law'){
    const b=pick([2,3,5,7]);
    if(Math.random()<.5){
      const a=rnd(2,6),c=rnd(2,5),e=a+c,ans=sup(b,e);
      return {exprHtml:`${sup(b,a)} × ${sup(b,c)}`,promptKey:'power.q.simplify',promptVars:{},answer:ans,options:expOpts(b,e,[a*c,Math.abs(a-c)]),tipKey:'power.tip.expMul',tipVars:{b,a,c,e},check:{type:'val',expected:ans}};
    }
    const c=rnd(2,5),e=rnd(2,6),a=c+e,ans=sup(b,e);
    return {exprHtml:`${sup(b,a)} ÷ ${sup(b,c)}`,promptKey:'power.q.simplify',promptVars:{},answer:ans,options:expOpts(b,e,[a+c,Math.floor(a/c)]),tipKey:'power.tip.expDiv',tipVars:{b,a,c,e},check:{type:'val',expected:ans}};
  }
  if(kind==='div'){
    const d=pick([3,4,9]);
    const ans=d===9?rnd(12,99)*9:d===4?rnd(26,249)*4:rnd(34,330)*3;
    const offs=shuffle([1,-1,2,-2,4,-4,5,-5,7,-7,8,-8,10,-10,11,-11]).filter(o=>o%d!==0);
    const opts=[ans];
    for(const o of offs){if(opts.length>=4)break;const v=ans+o;if(v>0&&v%d!==0&&opts.indexOf(v)<0)opts.push(v)}
    const tipKey=d===9?'power.tip.div9':d===4?'power.tip.div4':'power.tip.div3';
    const tipVars=d===4?{ans,last2:('0'+(ans%100)).slice(-2)}:{ans,dsum:digitSum(ans)};
    return {exprHtml:`÷ ${d}`,promptKey:'power.q.div',promptVars:{d},answer:String(ans),options:shuffle(opts).map(String),tipKey,tipVars,check:{type:'div',divisor:d}};
  }
  if(kind==='diff_sq'){
    const d=pick([1,2]),b=rnd(8,25),a=b+d,ans=(a-b)*(a+b);
    return valQ(`${sup(a,2)} − ${sup(b,2)}`,'power.q.eval',{},ans,d===1?2:4,'power.tip.diffSq',{a,b,diff:d,sum:a+b,ans});
  }
  if(kind==='add_pow'){
    const n=rnd(3,12),e=n+1,ans=sup(2,e);
    return {exprHtml:`${sup(2,n)} + ${sup(2,n)}`,promptKey:'power.q.simplify',promptVars:{},answer:ans,options:expOpts(2,e,[2*n,n]),tipKey:'power.tip.addPow',tipVars:{n,e},check:{type:'val',expected:ans}};
  }
  if(kind==='root_simp'){
    if(Math.random()<.5){
      const k=rnd(2,9),m=pick([2,3,5,7]),k2=k*k,rad=k2*m;
      return valQ(`√${rad} ÷ √${m}`,'power.q.eval',{},k,2,'power.tip.rootDiv',{rad,m,k2,ans:k});
    }
    const a=rnd(2,8),b=rnd(2,8),a2=a*a,b2=b*b,ans=a*b;
    return valQ(`√(${a2} × ${b2})`,'power.q.eval',{},ans,a,'power.tip.rootMul',{a2,b2,a,b,ans});
  }
  if(kind==='units'){
    const b=pick([2,3,4,7,8,9]),e=rnd(12,49),ans=modPow(b,e,10);
    const cyc=(b===4||b===9)?2:4,rem=((e-1)%cyc)+1;
    return {exprHtml:sup(b,e),promptKey:'power.q.units',promptVars:{},answer:String(ans),options:pickFrom(ans,[1,2,3,4,5,6,7,8,9]),tipKey:'power.tip.units',tipVars:{cyc,b,rem,ans},check:{type:'modpow',base:b,exp:e,mod:10}};
  }
  if(kind==='factor_pow'){
    if(Math.random()<.5){
      const n=rnd(5,14),k=pick([1,2,3]),nk=n-k,e=k+1,ans=Math.pow(2,e);
      return valQ(`(${sup(2,n)} + ${sup(2,n)}) ÷ ${sup(2,nk)}`,'power.q.eval',{},ans,2,'power.tip.factor2',{n,n1:n+1,nk,e,ans});
    }
    const n=rnd(5,12),k=pick([1,2]),nk=n-k,e=k+1,ans=Math.pow(3,e);
    return valQ(`(${sup(3,n)} + ${sup(3,n)} + ${sup(3,n)}) ÷ ${sup(3,nk)}`,'power.q.eval',{},ans,3,'power.tip.factor3',{n,n1:n+1,nk,e,ans});
  }
  if(kind==='mod_rem'){
    if(Math.random()<.5){
      const m=Math.random()<.5?5:pick([4,5,7,9]);
      const b=(m===5&&Math.random()<.5)?pick([2,3,7,8]):m*rnd(1,2)+pick([1,m-1]);
      const e=rnd(4,15),ans=modPow(b,e,m),r=b%m;
      const pool=[];for(let i=0;i<m;i++)pool.push(i);
      return {exprHtml:sup(b,e),promptKey:'power.q.mod',promptVars:{m},answer:String(ans),options:pickFrom(ans,pool),tipKey:'power.tip.modPow',tipVars:{m,b,r,e,ans},check:{type:'modpow',base:b,exp:e,mod:m}};
    }
    const m=pick([4,5,7,9]),a=rnd(10,25)*m+rnd(1,m-1),b=rnd(10,25)*m+rnd(1,m-1);
    const ra=a%m,rb=b%m,prod=ra*rb,ans=prod%m;
    const pool=[];for(let i=0;i<m;i++)pool.push(i);
    return {exprHtml:`${a} × ${b}`,promptKey:'power.q.mod',promptVars:{m},answer:String(ans),options:pickFrom(ans,pool),tipKey:'power.tip.mulMod',tipVars:{m,ra,rb,prod,ans},check:{type:'mulmod',a,b,mod:m}};
  }
  const s=pick([20,30,40,50]),b=rnd(2,9),a=s-b,ans=s*s;
  return valQ(`${sup(a,2)} + 2×${a}×${b} + ${sup(b,2)}`,'power.q.eval',{},ans,10,'power.tip.sqId',{a,b,s,ans});
}
