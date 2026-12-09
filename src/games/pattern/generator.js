import {rnd,pick,shuffle,numOpts} from '../../kit/util.js';
export const SYM=['🔴','🟦','🔺','⭐','🟢','🟣','🔶','🍀'];
export const ARW=['↑','↗','→','↘','↓','↙','←','↖'];
const num=(shown,ans,step)=>({shown:shown.map(String),answer:String(ans),options:numOpts(ans,step).map(String)});
export const GEN={
  add(sk){const step=rnd(2,sk<3?5:sk<6?9:14)*(sk>=5&&Math.random()<.4?-1:1),st=step<0?rnd(40,90):rnd(1,20),s=[0,1,2,3,4].map(i=>st+step*i);return num(s.slice(0,4),s[4],Math.abs(step))},
  altadd(){const a=rnd(1,5),b=rnd(2,8);let v=rnd(1,15);const s=[v];for(let i=0;i<5;i++){v+=i%2?b:a;s.push(v)}return num(s.slice(0,5),s[5],Math.max(a,b))},
  mul(sk){const m=sk<5?2:pick([2,3]),st=rnd(1,m===2?5:3),s=[0,1,2,3,4].map(i=>st*m**i);return num(s.slice(0,4),s[4],s[3])},
  square(){const k=rnd(1,5),s=[0,1,2,3,4].map(i=>(k+i)**2);return num(s.slice(0,4),s[4],2*(k+4)+1)},
  tri(){const k=rnd(1,3),T=n=>n*(n+1)/2,s=[0,1,2,3,4].map(i=>T(k+i));return num(s.slice(0,4),s[4],k+4)},
  fib(){const s=[rnd(1,4),rnd(1,5)];while(s.length<6)s.push(s[s.length-1]+s[s.length-2]);return num(s.slice(0,5),s[5],s[4])},
  inter(){const a=rnd(1,10),sa=rnd(1,4),b=rnd(25,45),sb=-rnd(1,4),s=[0,1,2,3,4,5].map(i=>i%2?b+sb*((i-1)/2):a+sa*(i/2));return num(s.slice(0,5),s[5],Math.abs(sb))},
  shape(sk){
    const pool=sk<2?['AB','AAB']:sk<5?['AAB','ABB','ABC','AB']:['ABC','ABCB','AABC','ABAC','ABCC','AABB'];
    const pat=pick(pool),u=pat.length,syms=shuffle(SYM),map={};[...new Set(pat)].forEach((l,i)=>map[l]=syms[i]);
    const full=[];for(let i=0;i<u*4;i++)full.push(map[pat[i%u]]);
    const cnt=u<=3?u*3-1:u*2-1,shown=full.slice(0,cnt),answer=full[cnt];
    const used=[...new Set(shown)],opts=used.slice();for(const s of syms){if(opts.length>=4)break;if(!opts.includes(s))opts.push(s)}
    return {shown,answer,options:shuffle(opts)};
  },
  rotate(sk){
    const st=(sk<7?2:1)*(Math.random()<.5?1:-1),s0=rnd(0,7),at=i=>ARW[((s0+st*i)%8+8)%8];
    const answer=at(4),opts=[answer];for(const d of shuffle(ARW)){if(opts.length>=4)break;if(!opts.includes(d))opts.push(d)}
    return {shown:[0,1,2,3].map(at),answer,options:shuffle(opts)};
  }
};
export const TYPES=[['shape',1,14],['add',1,9],['rotate',3,14],['altadd',2,14],['mul',3,14],['square',4,14],['tri',5,14],['fib',5,14],['inter',6,14]];
export function generatePattern(sk){const types=TYPES.filter(t=>sk>=t[1]&&sk<=t[2]).map(t=>t[0]);return GEN[pick(types)](sk)}
