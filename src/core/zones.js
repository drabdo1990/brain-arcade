/* World map zones (order on map). Pure and DOM-free. */
export const ZONES=[
  {id:'memory',icon:'🏝️',color:'var(--zone-memory)',name:'zone.memory.name',blurb:'zone.memory.blurb'},
  {id:'focus',icon:'🌲',color:'var(--zone-focus)',name:'zone.focus.name',blurb:'zone.focus.blurb'},
  {id:'logic',icon:'⛰️',color:'var(--zone-logic)',name:'zone.logic.name',blurb:'zone.logic.blurb'},
  {id:'words',icon:'🌳',color:'var(--zone-words)',name:'zone.words.name',blurb:'zone.words.blurb'},
  {id:'speed',icon:'🏁',color:'var(--zone-speed)',name:'zone.speed.name',blurb:'zone.speed.blurb'}
];

export const zoneById=id=>ZONES.find(z=>z.id===id)||null;

export const gamesIn=(zoneId,games)=>games.filter(g=>g.zone===zoneId);

export function zoneStats(zoneId,games,save){
  const list=gamesIn(zoneId,games),total=list.length;
  if(!total)return {total:0,played:0,level:null};
  const runs=(save&&save.runs)||{},skill=(save&&save.skill)||{};
  let played=0,sum=0;
  for(const g of list){
    if((runs[g.id]||0)>0)played++;
    const sk=typeof skill[g.id]==='number'?skill[g.id]:3.5;
    sum+=sk;
  }
  return {total,played,level:Math.floor(sum/total)};
}
