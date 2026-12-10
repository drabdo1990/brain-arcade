# Brain Arcade — Sub-project 1: modules, Arabic, UI foundation, start-level picker
(subagent-driven implementation, orchestrated by the main session)

## Context
Brain Arcade (`drabdo1990/brain-arcade`, live at https://drabdo1990.github.io/brain-arcade/) is one
~685-line `index.html` with 8 mini-games, plus `test.js`. The goal is to grow it to many games
(language & words, maths & logic, memory & spatial, speed & reaction) under a game-world-map home.
This sub-project builds the foundation so a new game = one folder + one registry line, and adds:
**Arabic (full RTL) alongside English**, a **start-level picker**, and the **UI foundation** flagged
by the ui-ux-pro-max checklist. No new games; the 8 games must play exactly as before.

Decisions (from the user): goal = more games; no build step (native ES modules on GitHub Pages);
one folder per game + shared kit + `questionGame()`; player picks a start level (auto-adjust continues);
UI direction = game-world map (sub-project 2, needs the `zone` field added here); add Arabic;
implementation is subagent-driven with the main session orchestrating.

Assumptions to confirm on review: one player per browser; existing `brainarcade.v1` saves must load;
in Arabic mode puzzles keep **Western digits (0-9)** so maths stays identical (UI text is Arabic);
font = **Baloo Bhaijaan 2** (OFL, rounded, covers Arabic + Latin), self-hosted.

## Target structure
```
index.html                 shell: markup, <link> CSS, <script type="module" src="src/main.js">
styles/tokens.css base.css games.css rtl.css
assets/fonts/*.woff2       Baloo Bhaijaan 2 (400/700/800)
assets/icons.svg           inline-able SVG sprite (close, back, sound-on/off, sun, moon, auto, copy, reset, globe, check, x)
src/main.js                boot + wiring
src/core/store.js          load/persist 'brainarcade.v1' (+ v:2, lang), defaults from registry
src/core/run.js            run state, good/bad/soft, adjust, multiplier, finish (+ race/quit fixes)
src/core/ui.js             screens, modal, say, hud, home cards, results, level picker
src/core/audio.js          ac/beep/sfx/vib (iOS-safe)
src/core/progress.js       parent/teacher screen + summary
src/i18n/index.js en.js ar.js   t(key, vars), setLang(), dir/lang on <html>, locale dates
src/kit/util.js timer.js ask.js  rnd/pick/shuffle/clamp/sleep/numOpts; timers + hidden⇒quit; ask()+questionGame()
src/games/registry.js      ordered game list
src/games/<id>/index.js    {id, zone, name, icon, color, trains, how, start(ctx)} (texts are i18n keys)
src/games/<id>/generator.js pure, DOM-free, node-testable
test/generators.test.js    node --test (ports test.js; imports generators directly)
test/smoke.js              browser play-through harness (run by the orchestrator via the Browser pane)
```
Game contract: `start(ctx)` with `ctx = {stage, skill(), alive(), wait, say, setInfo, good, bad, soft,
startTimer, stopTimer, beep, t, lang}`. Games never touch storage or other screens.
Level picker: Easy = 1.5, Medium = 3.5 (today's default), Hard = 7; sets `save.skill[id]` only.

## Orchestration (main session)
- Work in `E:/coding-agents-files/CLAUDE-cowork/projects/learning-games/brain-arcade`, turned into a git
  clone of the repo (`git init`, add remote, fetch, `reset --soft origin/main`, so the unpushed
  `ask()` loop merge in `index.html` stays as a local change). Branch `feat/foundation`.
- Step 0: commit this plan as `docs/superpowers/specs/2026-12-09-foundation-design.md`.
- Run tasks 1→5 **sequentially** (each touches shared files), one fresh `general-purpose` subagent each,
  using the prompts below. After each task: orchestrator reviews the diff, runs `node --test`,
  runs the browser smoke test, then a review subagent (prompt R) checks spec compliance + quality;
  fixes go back to the same task agent via SendMessage before the next task starts.
- Font download (Task 4) needs the user's OK first: orchestrator asks before fetching the
  Baloo Bhaijaan 2 woff2 files from the official google/fonts GitHub repo (OFL); fallback is system fonts.
- End: push branch, open a PR, let the user check the PR preview/diff, merge to `main` on their OK
  (Pages redeploys from `main`).

## Agent prompts

### Task 1 — Pure modules + node tests
```
You are working in E:/coding-agents-files/CLAUDE-cowork/projects/learning-games/brain-arcade
(git branch feat/foundation). The game is a single index.html; read it fully first, and read test.js.
Goal: extract the DOM-free logic into ES modules WITHOUT changing index.html yet.
Create:
- src/kit/util.js: export rnd, pick, shuffle, clamp, sleep, numOpts (bodies copied verbatim).
- src/games/pattern/generator.js: export SYM, ARW, GEN, TYPES, generatePattern(sk) (picks a type
  valid for sk exactly like patternGame does).
- src/games/math/generator.js: export genMath.
- src/games/mirror/generator.js: export rot, mir, rotN, pkey, chiral, mirrorPuzzle.
- src/games/lights/generator.js: export lightsToggle, lightsPuzzle.
- src/games/clash/data.js: export COL. src/games/odd/data.js: export ODD.
- test/generators.test.js using node:test + node:assert, importing these modules directly (no DOM stub),
  porting every check in test.js (4 distinct options incl. answer, sum correct, exactly one rotated
  mirror option, light boards solvable within k+2 taps for n<=4, board not pre-solved).
- package.json with only {"type":"module","scripts":{"test":"node --test test/"}} (no dependencies).
Rules: copy function bodies verbatim; only add import/export lines. Do not edit index.html.
Prove the tests bite: temporarily break genMath (a=x+y+1) and confirm a failure, then revert.
Done when `npm test` passes. Report files created, test output, and the mutation result. Do not commit.
```

### Task 2 — Core, kit, shell, port the 8 games
```
Same folder/branch. Task 1 created src/kit/util.js, generators, and tests (read them).
Goal: replace the single-file app with native ES modules that behave IDENTICALLY.
1. Move CSS out of index.html into styles/base.css (screens, HUD, modal, progress) and
   styles/games.css (per-game). index.html keeps only markup + <link>s + <script type="module" src="src/main.js">.
2. Create src/core/{store,run,ui,audio,progress}.js, src/kit/{timer,ask}.js, src/games/registry.js,
   src/main.js by moving the existing code. Keep every behaviour, including the recent fixes:
   hidden page quits the run (visibilitychange), finish() only shows results if the same run is
   current, quit restores R.startSkill for an active run and clears R, ac() resumes audio and the
   first click unlocks it. ask() already exists in index.html: move it to src/kit/ask.js and add
   questionGame({generate(sk), render(stage,q), sel, answerIndex(q), time(sk), msgs, holds}) used by
   clash, pattern, odd, mirror, math. memory, catch, lights keep their own start(ctx).
3. Each game: src/games/<id>/index.js exporting {id, zone, name, icon, color, trains, how, start(ctx)}.
   zones: mem,mirror -> 'memory'; clash,catch,odd -> 'focus'; pattern,math,lights -> 'logic'.
4. store.js: same key 'brainarcade.v1'; skill/best/runs defaults built from the registry; add v:2.
   An existing v1 save must load unchanged.
5. Keep window.__BA (now built in main.js) exposing generators + save for tests.
Same timers, texts, scoring, difficulty formulas — this is a move, not a redesign.
Verify: `npm test` passes; serve with `python -m http.server 8765` and open each game once in a
browser if you can, checking the console is clean. ES modules do not load from file://.
Report: file list, anything you could not keep identical and why. Do not commit.
```

### Task 3 — Arabic + RTL (i18n)
```
Same folder/branch; the app is now ES modules (read src/ fully).
Goal: full English/Arabic support.
1. src/i18n/index.js: t(key, vars) with {name} interpolation, setLang('en'|'ar'), getLang();
   setLang sets <html lang> and dir ("rtl" for ar), saves to store (save.lang, default from
   navigator.language starting with 'ar', else 'en'), and re-renders the current screen.
   src/i18n/en.js and ar.js: every user-visible string (home, HUD, banners, results, how-to texts,
   level picker, progress screen, summary, footer, aria-labels). Natural Modern Standard Arabic
   for children 8–15; keep emoji. Missing ar key falls back to en and console.warn's once.
2. Replace every literal UI string in src/ with t(...). Games get ctx.t.
3. Language switch on the home screen next to the theme switch: "English | العربية"
   (button group with aria-pressed, like the theme group).
4. RTL: convert CSS to logical properties (margin-inline, inset-inline, text-align:start, etc.)
   and add styles/rtl.css only for what logical properties cannot cover. Game boards whose
   geometry matters (memory grid, mirror grids, lights grid, sequence row, arrows) get dir="ltr"
   so puzzles are not mirrored.
5. Content: Color Clash colour words in Arabic (أحمر أزرق أخضر أصفر بنفسجي), same ink colours.
   Odd One Out 'hard' tier in Arabic uses look-alike Arabic letter pairs: ب/ت, ت/ث, ج/ح, ح/خ, د/ذ,
   ر/ز, س/ش, ص/ض, ط/ظ, ع/غ, ف/ق. Puzzle numbers stay Western digits (0-9) in both languages.
6. Dates in progress use toLocaleDateString(getLang()==='ar'?'ar':undefined).
Add test/i18n.test.js: en and ar have exactly the same keys; every t('...') key used in src exists.
Verify `npm test`, then open the app in both languages and check layout mirrors and nothing overflows
at 375 px wide. Report screenshots/notes of anything you were unsure how to translate. Do not commit.
```

### Task 4 — UI foundation (ui-ux-pro-max checklist)
```
Same folder/branch; app is modular and bilingual (read src/ and styles/).
Goal: apply the UI foundation without changing gameplay.
1. styles/tokens.css: semantic tokens for both themes (surface, surface-2, on-surface, muted,
   primary, primary-2, success, danger, warn, scrim, zone-memory/focus/logic/words/speed),
   spacing scale 4/8/12/16/24/32, radius scale, 3-step elevation, motion tokens (150/220/300 ms,
   ease-out in, faster exits). Replace every raw hex/rgba in components with tokens
   (game content colours such as Clash ink colours stay as data).
2. assets/icons.svg sprite (Lucide-style, 24px grid, 2px stroke): close, back, sound-on, sound-off,
   sun, moon, monitor, copy, reset, globe, check, x. Replace emoji used as CONTROL icons
   (✕ ← 🔊 🔇 📋 ☀️ 🌙 💻) with <svg><use href="assets/icons.svg#..."></svg> plus aria-label.
   Game emoji (🎹 🎨 …) stay as mascots.
3. Accessibility: :focus-visible ring (3px, primary, offset 2px) on every interactive element;
   all controls >= 44x44 px with >= 8 px gaps; body text 16 px, nothing below 13 px; right/wrong
   answers also show a ✓/✗ icon (not colour only); contrast >= 4.5:1 for text in both themes
   (check the muted colour); keep prefers-reduced-motion.
4. Font: the orchestrator will place Baloo Bhaijaan 2 woff2 files in assets/fonts/ (or tell you to
   skip). If present, add @font-face with font-display:swap and use it for headings/buttons; body
   keeps system-ui fallback stack. Must render Arabic and Latin.
Verify: `npm test`; in the browser check light+dark, en+ar, 375 px portrait and landscape,
keyboard Tab through home -> game -> results. Report any contrast pair you had to change. Do not commit.
```

### Task 5 — Start-level picker
```
Same folder/branch. Read src/core/ui.js, store.js, run.js, src/i18n/.
Goal: player chooses a starting difficulty; auto-adjust continues from it.
- Choices: Easy (skill 1.5), Medium (3.5), Hard (7). Shown in the first-time how-to dialog
  (Medium preselected) and from a "Level" chip on each home game card that opens a small dialog.
- Picking sets save.skill[id] and persists; best score, runs and log are untouched.
- Use a radiogroup (role=radiogroup, arrow-key support), i18n strings in en and ar, tokens/icons
  from Task 4, 44 px targets, dialog closable by button and Escape, focus returns to the chip.
- Unit test: a pure function levelToSkill(level) in src/core/levels.js with node:test coverage.
Verify `npm test` and the flow in the browser in both languages. Report. Do not commit.
```

### Review prompt R (after each task)
```
Review the uncommitted changes in E:/coding-agents-files/CLAUDE-cowork/projects/learning-games/brain-arcade
(`git diff`, plus new files) against Task <N> in docs/superpowers/specs/2026-12-09-foundation-design.md.
Check: (1) every requirement of the task is met, nothing extra added; (2) behaviour parity of the 8
games (timers, texts, scoring, difficulty formulas) unless the task changes it; (3) bugs: async
run/quit races, missing awaits, broken imports/paths for GitHub Pages (relative paths, case-sensitive
names), RTL/LTR mistakes, missing i18n keys; (4) no dependencies, no build step. Run `npm test`.
Report findings ranked, each with file:line and a concrete failing case. Do not edit files.
```

## Verification (orchestrator, before the PR)
- `npm test` (generators, i18n keys, levels) passes; the 4 generator mutations still fail it.
- Browser smoke (`python -m http.server 8765`): every game in en and ar — correct answer scores,
  wrong answer and timeout cost a life, game over shows results, quit restores level, hidden page
  quits, level picker works; zero console errors; light/dark; 375 px and landscape; keyboard Tab path.
- An existing v1 save (copied from the live site's localStorage format) loads with progress intact.
- Push `feat/foundation`, open the PR; after merge confirm the Pages build is `built` and the URL is 200.

## Next sub-projects (own spec each)
2. Game-world map home (Memory Isle, Focus Forest, Logic Mountain, Word Woods, Speed Track), both languages.
3–6. Content: maths & logic, memory & spatial, speed & reaction, words (separate en/ar word lists).
