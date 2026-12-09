import {rnd,pick,shuffle} from '../../kit/util.js';
export const rot=(p,g)=>{const r=Array(g*g);for(let y=0;y<g;y++)for(let x=0;x<g;x++)r[x*g+(g-1-y)]=p[y*g+x];return r};
export const mir=(p,g)=>{const r=Array(g*g);for(let y=0;y<g;y++)for(let x=0;x<g;x++)r[y*g+(g-1-x)]=p[y*g+x];return r};
export const rotN=(p,g,k)=>{for(let i=0;i<k;i++)p=rot(p,g);return p};
export const pkey=p=>p.map(v=>v?1:0).join('');
/* a pattern that looks different under every turn AND differs from its mirror image, so only one option can be right */
export function chiral(g,cnt){
  for(let t=0;t<600;t++){
    const p=Array(g*g).fill(0);shuffle([...Array(g*g).keys()]).slice(0,cnt+(t>300?1:0)).forEach(i=>p[i]=1);
    const rs=[0,1,2,3].map(k=>pkey(rotN(p,g,k)));
    if(new Set(rs).size<4||rs.includes(pkey(mir(p,g))))continue;
    return p;
  }
  return [1,1,0,0,1,0,0,0,0].slice(0,g*g).concat(Array(Math.max(0,g*g-9)).fill(0));
}
export function mirrorPuzzle(sk){
  const g=sk<4?3:sk<9?4:5,cnt=g===3?rnd(4,5):g===4?rnd(6,8):rnd(9,12),p=chiral(g,cnt),k=pick([1,2,3]),ans=rotN(p,g,k);
  const bannedKeys=new Set([0,1,2,3].map(i=>pkey(rotN(p,g,i)))),seen=new Set([pkey(ans)]),opts=[{p:ans,ok:true}];
  for(let t=0;t<300&&opts.length<4;t++){
    let d;
    if(sk>=4&&Math.random()<.5)d=mir(rotN(p,g,rnd(0,3)),g);
    else{d=ans.slice();const tog=sk<6?2:1;for(const i of shuffle([...Array(g*g).keys()]).slice(0,tog))d[i]=d[i]?0:1}
    const kk=pkey(d);if(seen.has(kk)||bannedKeys.has(kk))continue;seen.add(kk);opts.push({p:d,ok:false});
  }
  return {g,p,opts:shuffle(opts)};
}
