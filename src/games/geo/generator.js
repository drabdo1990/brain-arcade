import {rnd,pick,numOpts} from '../../kit/util.js';

const fmt=(val,step,suffix='')=>{
  const opts=numOpts(val,step).map(v=>`${v}${suffix}`);
  return {answer:`${val}${suffix}`,options:opts};
};

const mk=(kind,params,promptKey,promptVars,ans,step,suffix,tipKey,tipVars)=>({
  kind,params,promptKey,promptVars,
  ...fmt(ans,step,suffix),
  tipKey,tipVars,
  check:{kind,expected:ans}
});

/* Generate one GAT geometry shortcut problem at skill `sk` (1..14). */
export function genGeo(sk){
  const kind=sk<4?pick(['rect_area','rect_perim','line_ang'])
    :sk<7?pick(['tri_ang','right_tri','grid_frac'])
    :sk<10?pick(['ext_ang','iso_ang','par_ang','frame'])
    :pick(['pyth','inscribed_tri','circle_sq']);

  if(kind==='rect_area'){
    const w=rnd(4,12),h=rnd(3,9),ans=w*h;
    return mk(kind,{w,h},'geo.q.rectArea',{w,h},ans,w,'','geo.tip.rectArea',{w,h,ans});
  }
  if(kind==='rect_perim'){
    const w=rnd(4,12),h=rnd(3,9),sum=w+h,ans=2*sum;
    return mk(kind,{w,h},'geo.q.rectPerim',{w,h},ans,2,'','geo.tip.rectPerim',{w,h,sum,ans});
  }
  if(kind==='line_ang'){
    const a=rnd(25,155),ans=180-a;
    return mk(kind,{a},'geo.q.lineAng',{a},ans,10,'°','geo.tip.lineAng',{a,ans});
  }
  if(kind==='tri_ang'){
    const a=rnd(30,80),b=rnd(30,150-a),sum=a+b,ans=180-sum;
    return mk(kind,{a,b},'geo.q.triAng',{a,b},ans,10,'°','geo.tip.triAng',{a,b,sum,ans});
  }
  if(kind==='right_tri'){
    const a=rnd(2,7)*2,b=rnd(3,12),prod=a*b,ans=prod/2;
    return mk(kind,{a,b},'geo.q.rightTri',{a,b},ans,b,'','geo.tip.rightTri',{a,b,prod,ans});
  }
  if(kind==='grid_frac'){
    const [rows,cols]=pick([[2,2],[1,5],[2,5]]),total=rows*cols,shaded=rnd(1,total-1),ans=(shaded*100)/total;
    return mk(kind,{rows,cols,shaded,total},'geo.q.gridFrac',{shaded,total},ans,10,'%','geo.tip.gridFrac',{shaded,total,ans});
  }
  if(kind==='ext_ang'){
    const a=rnd(25,80),b=rnd(25,80),ans=a+b;
    return mk(kind,{a,b},'geo.q.extAng',{a,b},ans,10,'°','geo.tip.extAng',{a,b,ans});
  }
  if(kind==='iso_ang'){
    const v=rnd(15,70)*2,rem=180-v,ans=rem/2;
    return mk(kind,{v},'geo.q.isoAng',{v},ans,5,'°','geo.tip.isoAng',{v,rem,ans});
  }
  if(kind==='par_ang'){
    const a=rnd(35,75),rel=pick(['alt','co']);
    if(rel==='alt'){
      return mk(kind,{a,rel},'geo.q.parAlt',{a},a,10,'°','geo.tip.parAlt',{a});
    }
    const ans=180-a;
    return mk(kind,{a,rel},'geo.q.parCo',{a},ans,10,'°','geo.tip.parCo',{a,ans});
  }
  if(kind==='frame'){
    const w=rnd(3,8),h=rnd(3,7),W=w+rnd(2,5),H=h+rnd(2,5),big=W*H,small=w*h,ans=big-small;
    return mk(kind,{W,H,w,h},'geo.q.frame',{W,H,w,h},ans,4,'','geo.tip.frame',{W,H,w,h,big,small,ans});
  }
  if(kind==='pyth'){
    const [a,b,c]=pick([[3,4,5],[6,8,10],[5,12,13],[9,12,15],[8,15,17]]);
    return mk(kind,{a,b,c},'geo.q.pyth',{a,b},c,2,'','geo.tip.pyth',{a,b,a2:a*a,b2:b*b,c2:c*c,ans:c});
  }
  if(kind==='inscribed_tri'){
    const w=rnd(3,8)*2,h=rnd(4,10),area=w*h,ans=area/2;
    return mk(kind,{w,h},'geo.q.inscribedTri',{w,h},ans,h,'','geo.tip.inscribedTri',{w,h,area,ans});
  }
  const r=rnd(2,9),s=2*r,ans=r*r;
  return mk('circle_sq',{r,s},'geo.q.circleSq',{s},ans,r,'π','geo.tip.circleSq',{s,r,ans});
}
