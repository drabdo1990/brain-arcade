import {rnd,pick,numOpts} from '../../kit/util.js';
export function genMath(sk){
  const tier=sk<3?pick([1,2]):sk<5?pick([1,2,3]):sk<8?pick([3,4,8,4]):sk<11?pick([5,6,7,8]):pick([6,7,9,5]);
  let q,a,step=2;
  if(tier===1){const x=rnd(2,sk<2?9:15),y=rnd(2,sk<2?9:15);q=`${x} + ${y}`;a=x+y}
  else if(tier===2){const x=rnd(8,sk<3?20:30),y=rnd(2,x-1);q=`${x} − ${y}`;a=x-y}
  else if(tier===3){const x=rnd(2,6),y=rnd(2,9);q=`${x} × ${y}`;a=x*y;step=x}
  else if(tier===4){const x=rnd(12,60),y=rnd(12,60);q=`${x} + ${y}`;a=x+y;step=10}
  else if(tier===5){const x=rnd(6,12),y=rnd(6,12+Math.min(4,Math.floor(sk-8)));q=`${x} × ${y}`;a=x*y;step=x}
  else if(tier===6){const x=rnd(2,9),y=rnd(2,9),z=rnd(2,9);q=`${x} + ${y} × ${z}`;a=x+y*z;step=y}
  else if(tier===7){const x=rnd(12,29),y=rnd(3,9);q=`${x} × ${y}`;a=x*y;step=10}
  else if(tier===8){const y=rnd(2,sk<8?9:12),r=rnd(2,sk<8?9:12);q=`${y*r} ÷ ${y}`;a=r;step=y}
  else{const x=rnd(3,9),y=rnd(3,9),z=rnd(1,x*y-1);q=`${x} × ${y} − ${z}`;a=x*y-z;step=x}
  return {q,a,options:numOpts(a,step).map(String)};
}
