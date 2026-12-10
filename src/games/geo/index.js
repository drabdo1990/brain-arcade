import {questionGame} from '../../kit/ask.js';
import {genGeo} from './generator.js';

const line=(x1,y1,x2,y2,cls='geo-shape')=>`<line class="${cls}" x1="${x1}" y1="${y1}" x2="${x2}" y2="${y2}"/>`;
const rect=(x,y,w,h,cls='geo-shape')=>`<rect class="${cls}" x="${x}" y="${y}" width="${w}" height="${h}"/>`;
const poly=(pts,cls='geo-shape geo-fill')=>`<polygon class="${cls}" points="${pts}"/>`;
const path=(d,cls='geo-arc')=>`<path class="${cls}" d="${d}"/>`;
const lbl=(x,y,txt,cls='geo-lbl')=>`<text class="${cls}" x="${x}" y="${y}">${txt}</text>`;

export function renderSvg(q){
  const p=q.params;
  let body='';
  if(q.kind==='rect_area'||q.kind==='rect_perim'){
    const sc=Math.min(132/p.w,84/p.h);
    const rw=Math.max(64,Math.round(p.w*sc)),rh=Math.max(48,Math.round(p.h*sc));
    const x=Math.round((240-rw)/2)-8,y=Math.round((160-rh)/2)-6;
    const cls=q.kind==='rect_area'?'geo-shape geo-fill':'geo-shape geo-perim';
    body=rect(x,y,rw,rh,cls)+lbl(x+rw/2,y+rh+16,p.w)+lbl(x+rw+18,y+rh/2,p.h);
  }else if(q.kind==='line_ang'){
    const rad=p.a*Math.PI/180,rx=(120+82*Math.cos(rad)).toFixed(1),ry=(120-82*Math.sin(rad)).toFixed(1);
    const ax=(120+28*Math.cos(rad)).toFixed(1),ay=(120-28*Math.sin(rad)).toFixed(1);
    const m1=rad/2,m2=(Math.PI+rad)/2;
    body=line(28,120,212,120)+line(120,120,rx,ry)
      +path(`M 148 120 A 28 28 0 0 0 ${ax} ${ay}`)
      +path(`M ${ax} ${ay} A 28 28 0 0 0 92 120`,'geo-aux')
      +lbl((120+48*Math.cos(m1)).toFixed(1),Math.min(104,120-48*Math.sin(m1)).toFixed(1),`${p.a}°`)
      +lbl((120+48*Math.cos(m2)).toFixed(1),Math.min(104,120-48*Math.sin(m2)).toFixed(1),'?','geo-lbl-q');
  }else if(q.kind==='tri_ang'){
    body=poly('48,132 192,132 114,30')
      +lbl(76,118,`${p.a}°`)+lbl(162,118,`${p.b}°`)+lbl(114,54,'?','geo-lbl-q');
  }else if(q.kind==='right_tri'){
    body=poly('72,126 178,126 72,30')+rect(72,112,14,14,'geo-aux')
      +lbl(54,78,p.a)+lbl(125,144,p.b);
  }else if(q.kind==='grid_frac'){
    const sz=Math.min(Math.floor(176/p.cols),Math.floor(112/p.rows));
    const ox=Math.round((240-sz*p.cols)/2),oy=Math.round((160-sz*p.rows)/2);
    for(let r=0;r<p.rows;r++){
      for(let c=0;c<p.cols;c++){
        const on=r*p.cols+c<p.shaded;
        body+=rect(ox+c*sz,oy+r*sz,sz,sz,on?'geo-cell on':'geo-cell');
      }
    }
  }else if(q.kind==='ext_ang'){
    body=poly('38,124 146,124 96,36')+line(146,124,212,124)
      +path('M 170 124 A 24 24 0 0 0 134.1 103.1')
      +lbl(95,62,`${p.a}°`)+lbl(64,110,`${p.b}°`)+lbl(174,104,'?','geo-lbl-q');
  }else if(q.kind==='iso_ang'){
    body=poly('58,134 182,134 120,26')
      +line(83,76,95,84,'geo-aux')+line(157,76,145,84,'geo-aux')
      +lbl(120,56,`${p.v}°`)+lbl(86,120,'?','geo-lbl-q');
  }else if(q.kind==='par_ang'){
    body=line(28,48,212,48)+line(28,112,212,112)+line(74,144,166,16)
      +path('M 46 44 L 54 48 L 46 52','geo-aux')+path('M 46 108 L 54 112 L 46 116','geo-aux');
    if(p.rel==='alt'){
      body+=path('M 119 48 A 24 24 0 0 0 129 67.5')
        +path('M 121 112 A 24 24 0 0 0 111 92.5','geo-aux')
        +lbl(116,62,`${p.a}°`)+lbl(124,98,'?','geo-lbl-q');
    }else{
      body+=path('M 121 112 A 24 24 0 0 0 111 92.5')
        +path('M 129 67.5 A 24 24 0 0 0 167 48','geo-aux')
        +lbl(124,98,`${p.a}°`)+lbl(162,68,'?','geo-lbl-q');
    }
  }else if(q.kind==='frame'){
    body=rect(42,30,156,100,'geo-shape geo-fill')+rect(78,56,84,48,'geo-cut')
      +lbl(120,18,p.W)+lbl(26,80,p.H)+lbl(120,68,p.w)+lbl(148,80,p.h);
  }else if(q.kind==='pyth'){
    body=poly('68,128 176,128 68,32')+rect(68,114,14,14,'geo-aux')
      +lbl(50,80,p.a)+lbl(122,144,p.b)+lbl(134,70,'?','geo-lbl-q');
  }else if(q.kind==='inscribed_tri'){
    body=rect(45,32,150,96,'geo-shape')+poly('45,128 195,128 135,32')
      +lbl(120,144,p.w)+lbl(28,80,p.h);
  }else{
    body=rect(74,24,92,92,'geo-shape')
      +'<circle class="geo-shape geo-fill" cx="120" cy="70" r="46"/>'
      +lbl(120,134,p.s);
  }
  return `<svg class="geo-svg" viewBox="0 0 240 160" dir="ltr" aria-hidden="true">${body}</svg>`;
}

export default {
  id:'geo',zone:'logic',name:'game.geo.name',icon:'📐',color:'#6366f1',trains:'game.geo.trains',how:'game.geo.how',
  start:questionGame({
    max:12,sel:'.ob2',
    info:(n,max,t)=>t('geo.round',{n,max}),
    generate:genGeo,
    say:(_,t)=>[t('geo.say')],
    render:(stage,q,ctx)=>{
      const prompt=ctx.t(q.promptKey,q.promptVars);
      stage.innerHTML=`<div class="geo-card"><p class="geo-prompt">${prompt}</p>${renderSvg(q)}</div><div class="opts4" dir="ltr">${q.options.map((o,i)=>`<button class="ob2" data-i="${i}">${o}</button>`).join('')}</div>`;
    },
    answerIndex:q=>q.options.indexOf(q.answer),
    time:sk=>Math.max(8000,20000-sk*850),
    msgs:t=>({yes:t('msg.yes'),slow:t('msg.timesUp'),no:t('msg.notQuite')}),
    holds:{hold:550,holdNo:1000},
    tip:(q,t)=>t(q.tipKey,q.tipVars)
  })
};
