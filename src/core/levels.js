/* Start-level choices. Skill stays a continuous 1–14 number; these are just the pickable starting points. */
export const LEVELS={easy:1.5,medium:3.5,hard:7};
export const levelToSkill=level=>LEVELS[level];
export function skillToLevel(sk){
  return Object.keys(LEVELS).reduce((a,b)=>Math.abs(LEVELS[b]-sk)<Math.abs(LEVELS[a]-sk)?b:a,'medium');
}
