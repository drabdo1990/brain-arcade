// Run: node test.js   (no dependencies; loads index.html's script against a stub DOM)
// Checks the puzzle generators: every question has 4 distinct options, exactly one right answer,
// and every Light Switch board can be cleared inside its tap budget.
const fs = require('fs'), path = require('path');
const html = fs.readFileSync(process.argv[2] || path.join(__dirname, 'index.html'), 'utf8');
const stub = () => new Proxy(function () {}, {
  get: (t, k) => (k === Symbol.toPrimitive ? () => '' : k === 'forEach' ? () => {} : stub()),
  set: () => true, apply: () => stub(),
});
global.window = global;
global.document = { querySelector: stub, querySelectorAll: () => [], documentElement: { dataset: {} }, createElement: stub, addEventListener() {} };
global.localStorage = { getItem: () => null, setItem() {} };
(0, eval)(html.match(/<script>([\s\S]*?)<\/script>/)[1]);
const B = window.__BA, fails = {};
const check = (ok, name) => { if (!ok) fails[name] = (fails[name] || 0) + 1; };
const four = (opts, ans) => opts.length === 4 && new Set(opts).size === 4 && opts.includes(ans);
const levels = [1, 2, 3, 3.5, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14];

for (const sk of levels) {
  for (let i = 0; i < 300; i++) {
    for (const t of B.TYPES.filter(t => sk >= t[1] && sk <= t[2]).map(t => t[0])) {
      const p = B.GEN[t](sk);
      check(four(p.options, p.answer), `Pattern Pop (${t}): 4 distinct options incl. the answer`);
    }
    const m = B.genMath(sk), v = Function('return ' + m.q.replace(/×/g, '*').replace(/÷/g, '/').replace(/−/g, '-'))();
    check(v === m.a, 'Number Dash: stored answer equals the sum');
    check(four(m.options, String(m.a)), 'Number Dash: 4 distinct options incl. the answer');
  }
  for (let i = 0; i < 200; i++) {
    const z = B.mirrorPuzzle(sk), rots = new Set([0, 1, 2, 3].map(k => B.pkey(B.rotN(z.p, z.g, k))));
    const right = z.opts.filter(o => rots.has(B.pkey(o.p)));
    check(z.opts.length === 4, 'Mirror Match: 4 options');
    check(right.length === 1 && right[0].ok, 'Mirror Match: exactly one option is the turned shape');
  }
  for (let i = 0; i < 30; i++) { // brute force is 2^(n*n): 3x3 and 4x4 only
    const { n, k, board } = B.lightsPuzzle(sk);
    check(board.some(Boolean), 'Light Switch: board is not already solved');
    if (n > 4) continue;
    let ok = false;
    for (let mask = 0; mask < 1 << (n * n) && !ok; mask++) {
      if (mask.toString(2).split('1').length - 1 > k + 2) continue; // tap budget is k+2
      const b = board.slice();
      for (let j = 0; j < n * n; j++) if (mask >> j & 1) B.lightsToggle(b, j, n);
      ok = b.every(x => !x);
    }
    check(ok, 'Light Switch: solvable within the tap budget');
  }
}
const names = Object.keys(fails);
console.log(names.length ? 'FAIL\n' + names.map(n => `  ${n} (${fails[n]}x)`).join('\n') : 'PASS: all generators OK');
process.exitCode = names.length ? 1 : 0;
