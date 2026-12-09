export const rnd=(a,b)=>a+Math.floor(Math.random()*(b-a+1));
export const pick=a=>a[Math.floor(Math.random()*a.length)];
export const shuffle=a=>{a=a.slice();for(let i=a.length-1;i>0;i--){const j=Math.floor(Math.random()*(i+1));[a[i],a[j]]=[a[j],a[i]]}return a};
export const clamp=(v,a,b)=>Math.max(a,Math.min(b,v));
export const sleep=ms=>new Promise(r=>setTimeout(r,ms));
export const icon=(name,cls='')=>`<svg class="ico-svg${cls?' '+cls:''}" aria-hidden="true" focusable="false"><use href="assets/icons.svg#${name}"></use></svg>`;
export function markBtn(el,ok){
  if(!el||el.querySelector('.mark'))return;
  el.insertAdjacentHTML('beforeend',`<span class="mark ${ok?'mark-ok':'mark-bad'}" aria-hidden="true">${icon(ok?'check':'x')}</span>`);
}
export function numOpts(ans,step){
  const set=new Set([ans]);
  for(const o of shuffle([1,-1,2,-2,3,-3,5,-5,10,-10,step,-step].filter(x=>x))){if(set.size>=4)break;const v=ans+o;if(v>=0||ans<0)set.add(v)}
  let e=1;while(set.size<4){set.add(ans+e*7);e++}
  return shuffle([...set]);
}
