# Brain Arcade (Android): 4 speed games for Speed Track
(agent-run tasks, orchestrated by the main session; same process as Word Woods)

## Context
Speed Track (zone `speed`, "Lightning reflexes & timing") in the Android app at `F:\brain-arcade` has no games,
so it shows "Coming soon". Word Woods was just added the same way: branch `feat/word-woods`, commits
`02d0232`, `9afe113` and `621866c`. The user picked four speed games: **Arrow Rush, Flash Count, Speed Match,
Reaction Tap**. They should be in English and Arabic, with difficulty that adapts like the other games. The user runs each task prompt on
their own agent; the main session reviews each diff, sends fixes back, commits, and does the final check.

What gets reused:
- **`askTimedOption`** (`core/BrainArcadeViewModel.kt` ~l.660): runs the countdown bar and gives a speed bonus
  `10 × (1 − elapsed/timeMs)`. With short timers it is already a speed mechanic, so Arrow Rush, Flash Count and Speed
  Match are timed option games.
- **`runWordGame`** (end of `BrainArcadeViewModel.kt`): a shared round loop, and the model for the new loops.
- **Light Switch** (`runLightsGame`, `lightsTapHandler`): the model for Reaction Tap's custom tap loop. Its handler is
  cleared in `stopActiveRunInternal` and `finishRun`.
- **Shared helpers:** `OptionsGrid2x2` (`ui/screens/GameStages.kt`) draws 2 or 4 options and skips missing slots;
  `GameUtil` (`games/GameGenerators.kt`) provides rnd, pick and shuffle; `scoreGood(token, bonus)`, `scoreBad` and `startTimer` are in the ViewModel.
- **Automatic:** `GameRegistry` provides save defaults, zone stats, the progress screen, the level picker and the how-to modal.

## Design (the contract between tasks)
**Game ids** (all with `zoneId = "speed"`): `arrows` 🏹 Arrow Rush, `flash` 👀 Flash Count, `match` 🔁 Speed Match,
`react` 🎯 Reaction Tap.

**Tiers:** `sk < 4` → tier 1, `sk < 8` → tier 2, otherwise tier 3.

**Pure logic** (new file `games/SpeedGenerators.kt`):
```kotlin
enum class SpeedKind { ARROWS, FLASH, MATCH }
data class SpeedQuestion(
    val kind: SpeedKind,
    val symbols: List<String>,          // ARROWS: the arrow row; MATCH: [current symbol]; FLASH: empty
    val previous: String?,              // MATCH tier 1 only: previous symbol shown faded as a hint; else null
    val dots: List<Pair<Float, Float>>, // FLASH: dot centres, each coordinate in 0.08..0.92; empty otherwise
    val flashMs: Long,                  // FLASH: how long the dots stay visible; 0 otherwise
    val options: List<String>,          // ARROWS: arrows; FLASH: numbers; MATCH: i18n keys "match.yes","match.no"
    val answerIndex: Int,
    val timeMs: Long,                   // answer window for askTimedOption
)
object ArrowGenerator      { fun generate(sk: Double): SpeedQuestion }
object FlashGenerator      { fun generate(sk: Double): SpeedQuestion }
object SpeedMatchGenerator { fun first(sk: Double): String; fun next(sk: Double, previous: String): SpeedQuestion }
object ReactionRules       { fun waitMs(sk: Double): Long; fun windowMs(sk: Double): Long; fun bonus(reactMs: Long, windowMs: Long): Int }
```
**Game rules**
- **Arrow Rush** (flanker task). Options are always `← → ↑ ↓`, and the answer is the middle arrow's direction.
  - Tier 1: 5 identical arrows, horizontal only.
  - Tier 2: 5 arrows; the flankers are the opposite horizontal direction about half the time.
  - Tier 3: 7 arrows, any of the 4 directions; the flankers differ from the middle.
  - `timeMs = max(1000, 3200 − sk·160)`. 20 rounds.
- **Flash Count**. Number of dots: tier 1 3–5, tier 2 5–8, tier 3 7–12. Dots are spaced at least 0.12 apart so they never overlap.
  - `flashMs = max(350, 1300 − sk·70)`. Options are 4 distinct numbers ≥ 1 within ±3 of the answer.
  - `timeMs = 4000`. 12 rounds. The answer timer starts only after the dots hide.
- **Speed Match**. Symbols:
  - Tier 1: `● ■ ▲`, with the previous symbol shown faded.
  - Tier 2: `● ■ ▲ ◆ ★`, no hint.
  - Tier 3: look-alikes `◆ ◇ ♦ ■ □`, no hint.
  - The current symbol equals the previous one 50% of the time. `answerIndex` is 0 ("yes") exactly when they match.
  - `timeMs = max(900, 3000 − sk·150)`. 20 rounds, after an unscored first card shown for 1 s.
- **Reaction Tap**. 8 rounds.
  - The pad waits `waitMs` (random 1200–3500) while red, then turns green.
  - A tap during red counts as early: `scoreBad`, with a "Too early!" banner.
  - No tap within `windowMs = max(450, 1500 − sk·70)` counts as slow: `scoreBad`.
  - A tap on green counts as a hit: `scoreGood(token, bonus)` with `bonus = round(20 × (1 − reactMs/windowMs))` clamped to 0..20. The reaction time shows in ms for 700 ms.

**UI**
- `StageState.Speed(question, selectedIndex = null, revealAnswer = false, dotsVisible = true)` → `SpeedStage`.
  - **ARROWS:** the arrow row in large text, then `OptionsGrid2x2`.
  - **FLASH:** dots drawn in a square box while `dotsVisible`, then the options. The answer buttons are disabled until the dots hide.
  - **MATCH:** the big current symbol, an optional faded `previous`, then 2 options translated with `Strings.t`.
  - Wrap in `LayoutDirection.Ltr`, as `MathStage` does, so arrows and dot positions are never mirrored in Arabic.
- `StageState.React(phase: ReactPhase, reactMs: Long? = null)` with `enum class ReactPhase { WAIT, GO, EARLY, SLOW, HIT }` → `ReactStage`.
  - One big pad: red on WAIT, green on GO, with a label for the phase and the ms on HIT. A tap anywhere on it calls `onReactTap()`.
  - New `reactTapHandler` in the ViewModel, cleared everywhere `lightsTapHandler` is. New `onReactTapped()` dispatcher, wired through
    `PlayScreen` exactly like `onLightTileTap`.

**Strings** (`i18n/Strings.kt`, in both `en` and `ar`):
- For each id: `game.<id>.name`, `game.<id>.trains`, `game.<id>.how` (only `<b>` tags), `<id>.round` ("Round {n}/{max}"), `<id>.say`.
- Extra keys: `match.yes`, `match.no`, `match.first` ("Remember this one!"), `react.wait` ("Wait for green…"), `react.go` ("TAP!"),
  `react.early` ("Too early!"), `react.slow` ("Too slow!"), `react.ms` ("{ms} ms").

## Tasks
Order: **0 → (1 ∥ 2) → 3 → final check.**

### Task 0: Orchestrator setup (main session, no agent)
- Create branch `feat/speed-track` from `feat/word-woods`.
- Save this spec to `docs/superpowers/specs/2026-12-10-speed-track-design.md` and commit it.
- Confirm `./gradlew testDebugUnitTest` is green as a baseline.

### Task 1 prompt: speed generators + tests
```
Repo: F:\brain-arcade (Android, Kotlin + Jetpack Compose), branch feat/speed-track. Read
docs/superpowers/specs/2026-12-10-speed-track-design.md, sections "Design", "Pure logic" and "Game rules".
Look at app/src/main/java/com/example/games/WordGenerators.kt and GameGenerators.kt (GameUtil) for the style.

Goal: the pure, UI-free logic for 4 speed games.
- Create app/src/main/java/com/example/games/SpeedGenerators.kt with SpeedKind, SpeedQuestion, ArrowGenerator,
  FlashGenerator, SpeedMatchGenerator and ReactionRules, exactly as the spec defines them (signatures, tiers, formulas).
- Create app/src/test/java/com/example/games/SpeedGeneratorsTest.kt (JUnit4, like WordGeneratorsTest.kt), covering levels 1..14 with
  200 iterations each:
  ARROWS: middle arrow = options[answerIndex]; options are exactly ← → ↑ ↓; row length 5 (tiers 1-2) / 7 (tier 3);
  tier 1 all arrows identical; tier 3 flankers differ from the middle; timeMs matches the formula.
  FLASH: dot count = the answer; count range per tier; all coordinates in 0.08..0.92; pairwise distance >= 0.12;
  4 distinct options >= 1 within ±3, containing the answer; flashMs matches the formula and is within 350..1300.
  MATCH: answerIndex == 0 exactly when symbols[0] == previous; options == ["match.yes","match.no"]; the symbol is from that
  tier's set; previous hint present only on tier 1; over 2000 calls the match rate is between 40% and 60%.
  ReactionRules: waitMs within 1200..3500; windowMs matches the formula and never drops below 450; bonus is 20 at 0 ms,
  0 at >= windowMs, and never increases as reactMs grows.
Do not edit any other file (parallel tasks own Strings.kt, GameRegistry.kt and the UI).

Done when this passes (Git Bash; the system JAVA_HOME is broken, so override it):
  export JAVA_HOME="C:\\Program Files\\Eclipse Adoptium\\jdk-17.0.21.9-hotspot"
  ./gradlew testDebugUnitTest --tests "com.example.games.SpeedGeneratorsTest"
Prove the tests catch bugs: temporarily make ArrowGenerator answer with the first arrow instead of the middle one, confirm a
failure, then revert. Report the files created, the test output and the mutation result. Do not commit.
```

### Task 2 prompt: registry entries + EN/AR strings
```
Repo: F:\brain-arcade (Android, Kotlin + Jetpack Compose), branch feat/speed-track. Read
docs/superpowers/specs/2026-12-10-speed-track-design.md, sections "Game ids" and "Strings".

Goal: register the 4 Speed Track games and add all their text in English and Arabic.
- app/src/main/java/com/example/core/GameRegistry.kt: append 4 GameDef entries (ids arrows, flash, match, react; zoneId "speed";
  the spec's emoji; a distinct Color each, not reusing an existing game's color, readable on light and dark).
- app/src/main/java/com/example/i18n/Strings.kt: add every key the spec lists to both `en` and `ar`, next to the Word Woods
  blocks. The tone matches the existing texts. `.how` texts explain the rules in 1-2 sentences and may only use <b>.
  Arabic is natural Modern Standard Arabic for ages 8-15, keeping the emoji. {ms} stays a placeholder in both languages.
- app/src/test/java/com/example/games/GatGeneratorsTest.kt: the registry test expects 16 games. Update it to 20, rename it to
  match, and assert gamesIn("speed") == listOf("arrows","flash","match","react").
Do not touch the ViewModel, UI or games/ files; parallel tasks own them.

Done when this passes (Git Bash; override the broken system JAVA_HOME):
  export JAVA_HOME="C:\\Program Files\\Eclipse Adoptium\\jdk-17.0.21.9-hotspot"
  ./gradlew testDebugUnitTest --tests "com.example.games.GatGeneratorsTest"
Report the keys added and any translation you were unsure about. Do not commit.
```

### Task 3 prompt: wire the games into the app (after Tasks 1 and 2 are committed)
```
Repo: F:\brain-arcade (Android, Kotlin + Jetpack Compose), branch feat/speed-track. Read
docs/superpowers/specs/2026-12-10-speed-track-design.md, sections "Game rules" and "UI". SpeedGenerators.kt, the registry
entries and the strings already exist and are committed (read them). Read how runWordGame, runLightsGame/lightsTapHandler and
MathStage/WordStage work in the existing code first; follow those patterns.

Goal: make the 4 Speed Track games playable.
- core/BrainArcadeViewModel.kt:
  - Add StageState.Speed and StageState.React with ReactPhase, as the spec defines them.
  - Add the 4 ids to the `when (g.id)` in startRun.
  - Arrow Rush and Speed Match: a shared timed loop like runWordGame, using the question's timeMs.
  - Flash Count: show the dots, delay(flashMs), hide them, then askTimedOption.
  - Speed Match: show the unscored first card (match.first) for 1 s.
  - Reaction Tap: a custom loop with reactTapHandler, modeled on runLightsGame. A tap during WAIT counts as early; startTimer
    with windowMs on GO; HIT shows the ms. Use ReactionRules for all numbers. Clear reactTapHandler wherever lightsTapHandler
    is cleared, and add a public onReactTapped().
- ui/screens/GameStages.kt: SpeedStage and ReactStage per the spec. SpeedStage is wrapped in LayoutDirection.Ltr. Handle compact
  height like MathStage. Use LocalBrainColors (success/danger or similar for green/red).
- ui/screens/PlayScreen.kt (and the call site that passes tap callbacks into PlayScreen): add both stage branches and an
  onReactTap callback wired to viewModel.onReactTapped(), exactly like onLightTileTap.
Do not edit files outside these (plus the PlayScreen call site).

Done when (Git Bash; override the broken system JAVA_HOME):
  export JAVA_HOME="C:\\Program Files\\Eclipse Adoptium\\jdk-17.0.21.9-hotspot"
  ./gradlew testDebugUnitTest assembleDebug
passes. If `adb devices` lists a device or emulator, install app/build/outputs/apk/debug/app-debug.apk and play each new game once in
English and once in Arabic; otherwise say the on-device check was not done. Report the files changed and the build/test output.
Do not commit.
```

## Orchestration (main session)
- After each task: review the diff against this spec, run the task's test command, send specific failures back to the same agent,
  and commit once it passes (one commit per task on `feat/speed-track`).
- Watch in review for:
  - any tap handler or timer that isn't cleared on quit or finish (`stopActiveRunInternal`, `finishRun`);
  - arrows mirrored in Arabic;
  - Flash Count answers being accepted while the dots are still visible;
  - Reaction Tap early taps not costing a life.

## Final verification (main session)
1. `./gradlew testDebugUnitTest` passes in full (GAT, word and speed tests).
2. `./gradlew assembleDebug` succeeds, and `apksigner verify` passes; hand over the APK as `brain-arcade-speed-debug.apk`.
3. On a device or emulator if one is attached: Speed Track opens a zone, each game plays to the results screen in EN and AR,
   quitting mid-game during Reaction Tap's WAIT leaves no stray timer. Otherwise report that it was skipped, as last time.
