import {shuffle} from '../../kit/util.js';
export function lightsToggle(b,i,n){const y=Math.floor(i/n),x=i%n;for(const [dy,dx] of [[0,0],[1,0],[-1,0],[0,1],[0,-1]]){const yy=y+dy,xx=x+dx;if(yy>=0&&yy<n&&xx>=0&&xx<n)b[yy*n+xx]^=1}}
export function lightsPuzzle(sk){
  const n=sk<5?3:sk<10?4:5,k=Math.min(2+Math.floor(sk/2.5),n*n-3);let b;
  do{b=Array(n*n).fill(0);shuffle([...Array(n*n).keys()]).slice(0,k).forEach(i=>lightsToggle(b,i,n))}while(b.every(v=>!v));
  return {n,k,board:b};
}
