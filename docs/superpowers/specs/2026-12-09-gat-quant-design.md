# Brain Arcade — Sub-project 3: GAT Quantitative Games (`feat/gat-quant`)

## Context & Design Brief
Brain Arcade (`drabdo1990/brain-arcade`, live on GitHub Pages) currently has 8 mini-games across a 5-zone world map (`memory`, `focus`, `logic`, `words`, `speed`), full English/Arabic RTL support, semantic CSS tokens, Lucide-style SVG icons, and an adaptive `1–14` skill system with a start-level picker.

This sub-project adds **4 GAT Quantitative (اختبار القدرات العامة — القسم الكمي) mini-games** inside the existing **Logic Mountain (`logic`)** zone (growing Logic Mountain from 3 to 7 games while keeping the 5-zone world map unchanged).

### Goals & Constraints
- **Audience & adaptive bridge (Levels 1–14):** Levels 1–5 are approachable for learners aged 11–14 using friendly numbers and intuitive visuals; Levels 8–14 scale smoothly to authentic high-school Qiyas GAT Quantitative speed, traps, and mental shortcuts (ages 15–18).
- **Learning feedback on mistakes:** Correct answers auto-advance briskly as today. On a wrong answer or timeout, the round pauses to show a concise **1-line EN/AR GAT shortcut tip** and a **Next** button (or **See results** on the 3rd life) so players actually learn the technique.
- **Non-regression:** Existing 8 games keep their exact behavior (none pass a tip callback, so their `ask()` flow is unchanged). Existing `brainarcade.v1` saves load seamlessly because `store.js` merges missing game keys with defaults (`skill: 3.5`, `best: 0`, `runs: 0`).
- **Technical constraints:** Native ES modules with explicit `.js` extensions and exact-case filenames (GitHub Pages), zero dependencies, no build step, no `??` / `?.` / `??=` syntax (older mobile browser compatibility), Western digits `0–9` in math expressions/options, `dir="ltr"` on formulas/diagrams, tokens-only CSS (zero raw hex/rgba), `>= 44×44 px` touch targets with `>= 8 px` gaps, `>= 13 px` text, `>= 4.5:1` contrast, and pure DOM-free `generator.js` modules verified by `node:test`.

---

## Architecture

### Module Layout
Each new game follows the existing 1-folder-per-game structure:
```text
src/games/compare/{generator.js, index.js}   Compare Clash / المقارنة الكمية (⚖️)
src/games/ratio/{generator.js, index.js}     Ratio Rush / النسب والمئوية (🥧)
src/games/geo/{generator.js, index.js}       Shape Sense / الهندسة السريعة (📐)
src/games/power/{generator.js, index.js}     Power Trick / الأسس والجذور (⚡)
```
All 4 games register with `zone: 'logic'` in `src/games/registry.js` right after `lights` (`pattern`, `math`, `lights`, `compare`, `ratio`, `geo`, `power`). `src/core/zones.js` automatically picks up all 7 games in Logic Mountain and reports `Lv X · Y/7 played`.

`src/main.js` exposes `genCompare`, `genRatio`, `genGeo`, and `genPower` on `window.__BA` for debugging alongside the existing generator exports.

### Pure Generator Contract
Every `generator.js` is 100% pure and DOM-free (Node-testable without mocks). Generators never emit raw English or Arabic prose; instead they return structured i18n keys and interpolation variables:
- `promptKey`, `promptVars` (for question wording)
- `givenKey`, `givenVars` (optional condition line in `compare`, e.g., `x > 1`)
- `tipKey`, `tipVars` (1-line GAT shortcut shown on mistakes/timeouts)
- `options` / `answer` / `ans` / SVG `kind` + `params` (rendered cleanly by `index.js`)

### Shared Mistake-Tip & "Next" Flow (`src/core/run.js`, `src/kit/ask.js`)
1. **`src/core/run.js` — `bad(deferFinish = false)`:**
   - Default `deferFinish = false` keeps all existing callers (`ask()` without tip, `mem`, `catch`, `lights`) identical.
   - When `deferFinish === true`, `bad(true)` increments `total`/`bad`, resets `combo`, lowers skill, decrements `R.lives`, plays `no` + vibrates, and updates `hud()` — but does **not** call `finish()` on `R.lives <= 0`, returning whether `R.lives <= 0` (`outOfLives = R.lives <= 0`).
2. **`src/kit/ask.js` — `questionGame()` & `ask()`:**
   - `questionGame()` accepts an optional `tip(q, t)` function and passes `tip: tip ? q => tip(q, t) : null`, `nextLabel: t('gat.next')`, and `finalLabel: t('gat.seeResults')` into `ask()`.
   - When the player answers **correctly**: marks button `.right` + `markBtn(btn, true)`, scores with speed bonus, shows optional `yes` banner, sleeps `hold` ms, returns `live()`. Identical to today.
   - When the player answers **wrongly or times out** and `tip` is **null/unset**: runs the exact existing path (`ctx.bad()`, `sleep(holdNo)`).
   - When the player answers **wrongly or times out** and `tip` **is set**:
     1. Marks the correct button (`.right` + ✓) and, if `res >= 0`, the tapped wrong button (`.wrong` + ✗); sets the `bad` banner (`slow` or `no`).
     2. Calls `const out = ctx.bad(true)`.
     3. Renders `.tip-box` at the bottom of `#stage` with `role="status"` / `aria-live="polite"`, the localized 1-line shortcut (`tip(q)`), and a `>= 44 px` `#tipNext` button labeled `out ? finalLabel : nextLabel`, moving focus to `#tipNext` so keyboard users can advance with `Enter` or `Space`.
     4. Awaits a click on `#tipNext`. If the player quits mid-tip via `#quit`, `visibilitychange`, or `hashchange`, `abortRun()` / `quitRun()` sets `R = null` and clears `#stage`, dropping `#tipNext` from the DOM with zero leaked global listeners.
     5. Once `#tipNext` is clicked: if `!live()` returns `false`; if `out`, calls `ctx.finish()` and returns `false`; otherwise returns `true` for the next question.

---

## Game Specifications

All 4 games set `dir="ltr"` on formulas, option grids, and diagrams, while keeping Arabic prompts, compare labels, and tip sentences in natural RTL Modern Standard Arabic (`letter-spacing: 0`).

### 1. `compare` — Compare Clash / المقارنة الكمية (`⚖️`)
- **Metadata:** `id: 'compare'`, `zone: 'logic'`, `icon: '⚖️'`, `color: '#06b6d4'`, `max: 15`, `time: sk => Math.max(7000, 18000 - sk * 800)`.
- **UI & Fixed Choices:** Optional condition pill (`.cmp-given`) + side-by-side **Value A / القيمة الأولى** and **Value B / القيمة الثانية** cards (`.cmp-wrap`, values in `dir="ltr"`) + 4 fixed buttons (`.opts4`):
  - `0`: **A > B** (`القيمة الأولى أكبر`)
  - `1`: **B > A** (`القيمة الثانية أكبر`)
  - `2`: **A = B** (`القيمتان متساويتان`)
  - `3`: **Not enough info** (`المعطيات غير كافية`)
- **Level 1–14 Ladder:**
  - **Lv 1–3:** Quick arithmetic & halves (`7 × 8` vs `54`, `1/2 of 36` vs `19`, `15 + 28` vs `43`).
  - **Lv 4–6:** Fractions via cross-multiplication (`3/4` vs `5/7`), fraction vs decimal (`0.65` vs `3/5`), clean percentages (`20% of 80` vs `15% of 100`).
  - **Lv 7–9:** Roots (`√50` vs `7`), powers (`3⁴` vs `4³`, `(−2)⁴` vs `(−2)³`), first **Not enough info** traps (`x²` vs `x` with no constraint; `2x` vs `x + 3` for any `x`).
  - **Lv 10–14:** Authentic Qiyas comparisons — common-exponent scaling (`2³⁰` vs `3²⁰` via `(2³)¹⁰` vs `(3²)¹⁰`), constrained vs unconstrained algebra (`x > 1: x² vs x` → A > B; `x ≠ 0: x² vs x` → Not enough info; `a > b: a² vs b²` → Not enough info via `a = 1, b = −2` vs `a = 3, b = 2`), and perimeter/area traps (e.g., two rectangles with equal perimeter `20` having unknown or differing areas).

### 2. `ratio` — Ratio Rush / النسب والمئوية (`🥧`)
- **Metadata:** `id: 'ratio'`, `zone: 'logic'`, `icon: '🥧'`, `color: '#14b8a6'`, `max: 15`, `time: sk => Math.max(8000, 20000 - sk * 850)`.
- **UI:** Prompt card (`.ratio-card`) showing concise text + large math expression (`dir="ltr"`) and optional token-styled percentage/ratio bar (`.ratio-bar`), followed by 4 clean numeric/percentage choices (`.opts4`).
- **Level 1–14 Ladder:**
  - **Lv 1–3:** Benchmark percentages (`10%`, `20%`, `25%`, `50%` of clean multiples) and 3-number averages.
  - **Lv 4–6:** Percent discounts (`20% off 150`), splitting a total by ratio (`3 : 5` of `40`), `"What % of 50 is 15?"`.
  - **Lv 7–9:** Direct proportion (`3 → 24, so 7 → ?`), missing value from a target average, reverse percent (`25% of ? = 18`).
  - **Lv 10–14:** Successive percent changes (`+20% then −20%` → `−4%` or new price), inverse proportion (`6 workers · 8 days → 4 workers · ?`), and ratio-difference problems (`A : B = 3 : 5` and `B − A = 14`, find `A` or `A + B`).

### 3. `geo` — Shape Sense / الهندسة السريعة (`📐`)
- **Metadata:** `id: 'geo'`, `zone: 'logic'`, `icon: '📐'`, `color: '#6366f1'`, `max: 12`, `time: sk => Math.max(8000, 20000 - sk * 850)`.
- **UI:** Pure `generator.js` outputs `{kind, params, answer, options, promptKey, promptVars, tipKey, tipVars}`. `index.js` renders a crisp inline SVG (`viewBox="0 0 240 160"`, class `.geo-svg`, `dir="ltr"`, capped at `max-height: 30dvh` so `812×375` landscape never clips) styled exclusively via CSS custom properties (`--on-surface`, `--primary`, `--primary-2`, `--surface-2`, `--muted`) + short localized question + `.opts4`.
- **Level 1–14 Ladder:**
  - **Lv 1–3:** Rectangle/square perimeter & area; supplementary angle on a straight line (`180° − a`).
  - **Lv 4–6:** Missing angle in a triangle (`180° − a − b`), right-triangle area (`½bh`), shaded fraction of a rectangular grid.
  - **Lv 7–9:** Exterior angle of a triangle (`a + b`), isosceles triangle angles (find base or vertex angle), parallel lines transversal angle, frame/border area (`outer − inner`).
  - **Lv 10–14:** Pythagorean triples (`3-4-5`, `5-12-13`, `8-15-17` and scaled multiples `6-8-10`, `9-12-15`), triangle inscribed in a rectangle (`½ × b × h`), circle-in-square area/diameter shortcuts (clean `π` answers like `16π`, `25π`).

### 4. `power` — Power Trick / الأسس والجذور (`⚡`)
- **Metadata:** `id: 'power'`, `zone: 'logic'`, `icon: '⚡'`, `color: '#f59e0b'`, `max: 15`, `time: sk => Math.max(7000, 18000 - sk * 800)`.
- **UI:** Large expression card (`.pow-expr`, `dir="ltr"`) using crisp HTML `<sup>` exponents and `√` radicals, short localized prompt, and 4 choices (`.opts4`).
- **Level 1–14 Ladder:**
  - **Lv 1–3:** Squares (`2²`..`12²`), square roots (`√16`..`√144`), simple sums/differences of squares/roots.
  - **Lv 4–6:** Exponent laws (`2ᵃ × 2ᵇ = 2^?`, `3ᵃ ÷ 3ᵇ = 3^?`), divisibility shortcuts (`÷3`, `÷9`, `÷4` — e.g., `"Which number is divisible by 9?"`).
  - **Lv 7–9:** Difference of squares (`51² − 49² = (51−49)(51+49)`), adding equal powers (`2⁸ + 2⁸ = 2⁹` — classic Qiyas trap), root arithmetic (`√50 + √8` or `√(36 × 4)`).
  - **Lv 10–14:** Units-digit cycles (`7²³` units digit), factoring powers (`(2¹⁰ + 2¹⁰) ÷ 2⁹`), modular remainders (`(102 × 104) mod 5`, `3¹⁵ mod 5`), and `(a ± b)²` mental-math identities (`17² + 2×17×3 + 3² = 400`).

---

## UI, RTL, Accessibility & i18n Details
- **CSS (`styles/games.css`, `styles/rtl.css`):**
  - Tokens only (`--surface`, `--surface-2`, `--on-surface`, `--muted`, `--primary`, `--primary-2`, `--warn`, `--border`, `--elev-*`, `--space-*`, `--radius-*`). Zero raw hex or `rgba()`.
  - `.tip-box`: compact card at the bottom of `#stage` with `border-inline-start: 4px solid var(--warn)`, `14 px` tip text, and a `min-height: 44px` `#tipNext` button.
  - `.cmp-wrap`: 2-column grid (`1fr 1fr`) on all widths, wrapping cleanly at `375 px`; `.opts4` buttons allow wrapping (`min-height: clamp(64px, 12dvh, 92px)`) with `font-size: clamp(16px, 4.5vw, 22px)` when displaying text choices like `"Not enough info"` / `"المعطيات غير كافية"` so nothing overflows at `375 px`.
  - `.geo-svg`: `width: 100%; max-height: 30dvh; display: block;` with SVG stroke/fill classes referencing CSS tokens so light and dark themes both maintain high contrast.
  - RTL: `[dir=rtl] .cmp-labels, [dir=rtl] .tip-box, [dir=rtl] .ratio-prompt` keep `letter-spacing: 0` and natural RTL flow; math formulas, numeric options, `.cmp-vals`, and `.geo-svg` keep `dir="ltr"`.
- **i18n (`src/i18n/en.js`, `src/i18n/ar.js`):**
  - Identical keys and matching `{var}` placeholders across `en.js` and `ar.js`.
  - Shared keys: `gat.next`, `gat.seeResults`.
  - Per-game keys: `game.<id>.name`, `game.<id>.trains`, `game.<id>.how`, round counter, prompt templates, and 1-line shortcut templates.

---

## Testing & Verification Plan
- **`test/gat.test.js`:** Pure `node:test` + `node:assert/strict` suite covering all 4 generators across all 14 skill levels (`200+` iterations per level per game):
  1. **Mathematical correctness oracles:**
     - `compare`: independent numeric/algebraic evaluator verifies the chosen comparison index; `"Not enough info"` cases include explicit witness pairs `(a1, a2)` yielding opposite comparison directions.
     - `ratio`: independent evaluator verifies every percent, discount, ratio split, proportion, average, successive change, and inverse proportion answer.
     - `geo`: verifies positive valid geometry dimensions/angles (e.g., `a + b < 180`, valid Pythagorean relation `a² + b² === c²`, valid grid `shaded/total`) and exact computed answer.
     - `power`: independent evaluator (using `BigInt` modular exponentiation for units-digit/remainder questions) verifies every answer.
  2. **Option uniqueness:** 4 distinct options including the exact answer for `ratio`, `geo`, `power`; `ans` in `0..3` for `compare`.
  3. **i18n completeness:** Every `promptKey`, `givenKey`, and `tipKey` emitted across levels `1..14` exists in both `en` and `ar` and leaves zero unresolved `{...}` placeholders after interpolation.
- **Mutation checks:** Break one formula in each generator during implementation/verification, confirm `test/gat.test.js` fails, then revert.
- **Browser verification:** `npm test` passes; Logic Mountain shows 7 games (`Y/7 played`); play each of the 4 games in EN & AR, light & dark, `375×812` & `812×375`; verify mistake tip + **Next** / **See results** on final life and quitting mid-tip restoring `startSkill`; zero horizontal scroll, `>= 44×44 px` controls, zero console errors.

---

## Multi-Task Decomposition Overview
The implementation plan (`writing-plans`) will break this spec into 6 sequential orchestrated tasks, each with its own copy-pasteable agent prompt and verification gate:
1. **Task 1 — Shared mistake-tip kit (`src/core/run.js`, `src/kit/ask.js`, `styles/games.css`, `src/i18n/{en,ar}.js`)**: `bad(deferFinish)`, `.tip-box` + `#tipNext` flow in `ask()` / `questionGame()`, shared CSS, and `gat.next` / `gat.seeResults`.
2. **Task 2 — Compare Clash (`src/games/compare/*`)**: Pure generator + Lv 1–14 ladder + UI + EN/AR keys + tests.
3. **Task 3 — Ratio Rush (`src/games/ratio/*`)**: Pure generator + Lv 1–14 ladder + UI + EN/AR keys + tests.
4. **Task 4 — Shape Sense (`src/games/geo/*`)**: Pure generator + SVG diagram renderer + Lv 1–14 ladder + EN/AR keys + tests.
5. **Task 5 — Power Trick (`src/games/power/*`)**: Pure generator + Lv 1–14 ladder + UI + EN/AR keys + tests.
6. **Task 6 — Registry, `__BA`, `test/gat.test.js` full oracle/i18n suite & end-to-end verification**: Register all 4 games in `logic` zone, expose generators on `__BA`, run full `node:test` + mutation proofs + browser verification.
