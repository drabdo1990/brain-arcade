# GAT Quantitative Games — Android Implementation Plan (`F:\brain-arcade`)

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Add the 4 adaptive (Levels 1–14) bilingual EN/AR GAT Quantitative mini-games (`compare`, `ratio`, `geo`, `power`) and the 1-line mistake-tip + Next flow into the native Kotlin + Jetpack Compose Android app at `F:\brain-arcade`, matching the Web version (`feat/gat-quant`) in `logic` zone (`Logic Mountain`).

**Architecture:** Extend `BrainArcadeViewModel.kt` (`RunUiState` tip fields, `scoreBad(..., deferFinish)`, `askTimedOption(..., tipText)`, `onTipNextTapped()`) and `PlayScreen.kt` (`GatTipBar`). Place the 4 pure Kotlin generators in `com.example.games.GatGenerators.kt`, Compose stages (including `Canvas` geometry diagrams) in `com.example.ui.screens.GatStages.kt`, EN/AR strings in `Strings.kt`, and register all 4 games under `"logic"` in `GameRegistry.kt`.

**Tech Stack:** Kotlin 2.2.21, Jetpack Compose BOM `2024.09.00`, Material 3, Android Gradle Plugin `9.1.1`, Gradle `9.3.1` (`java -jar F:\brain-arcade\gradle\wrapper\gradle-wrapper.jar -p F:\brain-arcade ...`), JVM `junit4` unit tests (`app/src/test/`).

**Spec:** [docs/superpowers/specs/2026-12-09-gat-quant-design.md](../specs/2026-12-09-gat-quant-design.md)

## Global Constraints

- Exact parity with Web GAT Quantitative spec: same IDs (`compare`, `ratio`, `geo`, `power`), same `"logic"` zone, same Lv 1–14 difficulty ladders, same timers and scoring, and identical EN/AR string keys/placeholders.
- Western digits `0–9` in math expressions and numeric options in both EN and AR (`CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr)` on math expressions, option grids, and `Canvas` diagrams).
- Use `LocalBrainColors` tokens only inside composables (no hardcoded UI colors); `>= 48.dp` touch targets (`>= 44.dp` minimum), `>= 13.sp` readable text, `>= 4.5:1` contrast in light & dark themes.
- Existing 8 games (`mem`, `clash`, `pattern`, `catch`, `odd`, `mirror`, `math`, `lights`) keep their exact behavior; `GameStore.kt` loads existing `brainarcade.v1` `SharedPreferences` saves unchanged and defaults new games to `skill = 3.5, best = 0, runs = 0`.
- Gradle commands run against `F:\brain-arcade` via `java -jar F:\brain-arcade\gradle\wrapper\gradle-wrapper.jar -p F:\brain-arcade <task>`.

## Review Focus

1. **Final-life mistake tip + coroutine cancellation on quit/background:** `scoreBad(token, deferFinish = true)` must deduct the heart without calling `finishRun()` yet, wait on `tipNextDeferred` (button shows `"See results"` / `"عرض النتيجة"`), call `finishRun(token)` only when `onTipNextTapped()` resolves while `isAlive(token)` is true, and cancel cleanly with `startSkill` restored on `quitRun()` / `onAppBackgrounded()` (`BrainArcadeViewModel.kt`).
2. **NEI (`answerIndex == 3`) soundness in `CompareGenerator`:** Every `"Not enough info"` puzzle must carry valid witnesses `(w1, w2)` satisfying the `given` constraint with opposite comparisons (`GatGeneratorsTest.kt` checks all 200×14 samples).
3. **Exact integer arithmetic & 4 unique options in `RatioGenerator` / `PowerGenerator`:** No division remainder or floating-point rounding drift; always 4 distinct option strings containing `answer` (`GatGeneratorsTest.kt`).
4. **Valid geometry & landscape `Canvas` fit in `GeoGenerator` / `GeoStage`:** `a + b < 180` for triangles, `a*a + b*b == c*c` for Pythagorean triples, and `GeoStage` `Canvas` caps height (`heightIn(max = 170.dp)` / proportional `BoxWithConstraints`) so `2×2` option buttons stay on-screen in landscape (`GatStages.kt` + `GatGeneratorsTest.kt`).
5. **EN/AR `Strings.kt` parity & placeholder completeness:** Every `promptKey`, `givenKey`, and `tipKey` emitted across `sk = 1..14` exists in both `Strings.en` and `Strings.ar` with zero unresolved `{var}` placeholders (`GatGeneratorsTest.kt`).

## File Structure Map (`F:\brain-arcade`)

| File | Responsibility | Task |
|---|---|---|
| `app/src/main/java/com/example/core/BrainArcadeViewModel.kt` | `RunUiState` tip state, `tipNextDeferred`, `scoreBad(deferFinish)`, `askTimedOption` tip flow, 4 GAT game loops | A1–A5 |
| `app/src/main/java/com/example/ui/screens/PlayScreen.kt` | `GatTipBar` composable, `onTipNext` callback, `when (stage)` branches for GAT stages | A1–A5 |
| `app/src/main/java/com/example/MainActivity.kt` | Pass `onTipNext = vm::onTipNextTapped` to `PlayScreen` | A1 |
| `app/src/main/java/com/example/i18n/Strings.kt` | `gat.next`, `gat.seeResults`, and EN/AR keys for `compare`, `ratio`, `geo`, `power` | A1–A5 |
| `app/src/main/java/com/example/games/GatGenerators.kt` | Pure generators (`CompareGenerator`, `RatioGenerator`, `GeoGenerator`, `PowerGenerator`) + data classes | A2–A5 |
| `app/src/main/java/com/example/ui/screens/GatStages.kt` | Compose UIs (`CompareStage`, `RatioStage`, `GeoStage` Canvas, `PowerStage`) | A2–A5 |
| `app/src/main/java/com/example/core/GameRegistry.kt` | Register `compare`, `ratio`, `geo`, `power` in `"logic"` zone | A6 |
| `app/build.gradle.kts` + `app/src/test/java/com/example/games/GatGeneratorsTest.kt` | Add JUnit 4 test dependency + JVM oracle/i18n unit test suite | A6 |

---

### Task A1: Android Mistake-Tip Kit (`BrainArcadeViewModel.kt`, `PlayScreen.kt`, `MainActivity.kt`, `Strings.kt`)

**Files:**
- Modify: `F:\brain-arcade\app\src\main\java\com\example\core\BrainArcadeViewModel.kt`
- Modify: `F:\brain-arcade\app\src\main\java\com\example\ui\screens\PlayScreen.kt`
- Modify: `F:\brain-arcade\app\src\main\java\com\example\MainActivity.kt`
- Modify: `F:\brain-arcade\app\src\main\java\com\example\i18n\Strings.kt`

**Interfaces:**
- Consumes: `RunUiState`, `Strings.t`
- Produces:
  - `RunUiState(tipText: String? = null, tipIsFinal: Boolean = false)`
  - `BrainArcadeViewModel.onTipNextTapped()`
  - `scoreBad(token: Long, deferFinish: Boolean = false): Boolean`
  - `askTimedOption(..., tipText: String? = null, ...): Boolean`

- [ ] **Step 1: Add `gat.next` and `gat.seeResults` to `Strings.kt`**
In `Strings.en`:
```kotlin
        "gat.next" to "Next",
        "gat.seeResults" to "See results",
```
In `Strings.ar`:
```kotlin
        "gat.next" to "التالي",
        "gat.seeResults" to "عرض النتيجة",
```

- [ ] **Step 2: Update `BrainArcadeViewModel.kt` for deferred finish and `tipNextDeferred`**
1. Add `val tipText: String? = null, val tipIsFinal: Boolean = false` to `RunUiState` (around line 153).
2. Add `private var tipNextDeferred: CompletableDeferred<Unit>? = null` (around line 185).
3. Cancel and clear `tipNextDeferred` in `stopActiveRunInternal` and `finishRun`.
4. Add `fun onTipNextTapped() { tipNextDeferred?.complete(Unit) }`.
5. Update `scoreBad(token: Long, deferFinish: Boolean = false): Boolean` so `if (newLives <= 0) { if (!deferFinish) finishRun(token); return true }`.
6. Update `askTimedOption(..., tipText: String? = null, ...)`:
   - On wrong/timeout:
     - If `tipText == null`: existing behavior (`if (scoreBad(token)) return false; delay(holdNoMs); return isAlive(token)`).
     - If `tipText != null`:
       ```kotlin
       val out = scoreBad(token, deferFinish = true)
       val tipDef = CompletableDeferred<Unit>()
       tipNextDeferred = tipDef
       _uiState.update { st -> st.copy(run = st.run?.copy(tipText = tipText, tipIsFinal = out)) }
       try {
           tipDef.await()
       } catch (_: Throwable) {
           return false
       } finally {
           tipNextDeferred = null
       }
       if (!isAlive(token)) return false
       _uiState.update { st -> st.copy(run = st.run?.copy(tipText = null, tipIsFinal = false)) }
       if (out) {
           finishRun(token)
           return false
       }
       return true
       ```

- [ ] **Step 3: Render `GatTipBar` in `PlayScreen.kt` and wire `onTipNext` in `MainActivity.kt`**
In `PlayScreen.kt`:
- Add `onTipNext: () -> Unit` parameter to `PlayScreen(...)`.
- Below the stage `Box(modifier = Modifier.weight(1f)...)`, when `run.tipText != null`, render a `GatTipBar(text = run.tipText, buttonLabel = tr(if (run.tipIsFinal) "gat.seeResults" else "gat.next", emptyMap()), onClick = onTipNext)` styled with `colors.surface`, `colors.warn` start accent border, `colors.onSurface` text (`14.sp`), and `ArcadePrimaryButton(..., modifier = Modifier.defaultMinSize(minHeight = 48.dp))`.
- In `MainActivity.kt`, pass `onTipNext = vm::onTipNextTapped` to `PlayScreen(...)`.

- [ ] **Step 4: Compile Android debug build to verify Task A1**
Run (`BypassSandbox: true`):
`java -jar "F:\brain-arcade\gradle\wrapper\gradle-wrapper.jar" -p "F:\brain-arcade" :app:compileDebugKotlin`
Expected: `BUILD SUCCESSFUL` with zero errors.

#### Agent Prompt — Task A1
```text
Work in F:\brain-arcade (referencing docs/superpowers/plans/2026-12-09-gat-quant-android.md).
Implement Task A1:
- Add gat.next and gat.seeResults (EN & AR) to app/src/main/java/com/example/i18n/Strings.kt.
- Update BrainArcadeViewModel.kt: RunUiState(tipText, tipIsFinal), tipNextDeferred + onTipNextTapped(), scoreBad(token, deferFinish=false), askTimedOption(..., tipText=null) with deferred finish on last life and clean cancellation on quit/background.
- Update PlayScreen.kt (GatTipBar using LocalBrainColors tokens) and MainActivity.kt (onTipNext = vm::onTipNextTapped).
Verify with: java -jar "F:\brain-arcade\gradle\wrapper\gradle-wrapper.jar" -p "F:\brain-arcade" :app:compileDebugKotlin.
```

---

### Task A2: Android Compare Clash (`CompareGenerator` + `CompareStage`)

**Files:**
- Create: `F:\brain-arcade\app\src\main\java\com\example\games\GatGenerators.kt`
- Create: `F:\brain-arcade\app\src\main\java\com\example\ui\screens\GatStages.kt`
- Modify: `BrainArcadeViewModel.kt`, `PlayScreen.kt`, `Strings.kt`

**Interfaces:**
- Produces:
  - `data class CompareCheck(val isNei: Boolean, val aVal: Double = 0.0, val bVal: Double = 0.0, val w1: Pair<Double, Double> = 0.0 to 0.0, val w2: Pair<Double, Double> = 0.0 to 0.0)`
  - `data class CompareQuestion(val aText: String?, val bText: String?, val aKey: String? = null, val bKey: String? = null, val givenKey: String? = null, val givenVars: Map<String, Any> = emptyMap(), val answerIndex: Int, val tipKey: String, val tipVars: Map<String, Any> = emptyMap(), val check: CompareCheck)`
  - `object CompareGenerator { fun generate(sk: Double): CompareQuestion }`
  - `StageState.Compare(question: CompareQuestion, selectedIndex: Int? = null, revealAnswer: Boolean = false)`

- [ ] **Step 1: Add `CompareGenerator` to `GatGenerators.kt` (exact Lv 1–14 parity with Web Task W2)**
Implement all tiers (`mul`, `half`, `sum`, `frac`, `dec`, `pct`, `root`, `pow`, `nei_alg`, `bigpow`, `alg_bound`, `rect_trap`, `nei_trap`), using Unicode superscripts (`²`, `³`, `⁴`, `¹⁰`, `¹⁵`, `²⁰`, `³⁰`, `⁴⁰`) or structured `PowText` helper so exponents render crisply in Compose.

- [ ] **Step 2: Add `CompareStage` to `GatStages.kt` + `StageState.Compare` + `runCompareGame` in `BrainArcadeViewModel.kt`**
- `CompareStage` renders optional `given` pill, side-by-side **Value A / القيمة الأولى** and **Value B / القيمة الثانية** cards (`LocalLayoutDirection provides LayoutDirection.Ltr` on values), and 2×2 `.opts4` buttons (`compare.opt.a`, `compare.opt.b`, `compare.opt.eq`, `compare.opt.nei`) with `FeedbackMarkBadge` and `>= 64.dp` height.
- `runCompareGame(token)`: 15 rounds, `timeMs = max(7000L, (18000.0 - sk * 800.0).toLong())`, passes `tipText = tr(q.tipKey, q.tipVars)` into `askTimedOption`.
- Wire `StageState.Compare` in `PlayScreen.kt` and `"compare" -> runCompareGame(token)` in `BrainArcadeViewModel.kt`.
- Add all `compare.*` EN & AR keys to `Strings.kt`.

- [ ] **Step 3: Compile check**
Run: `java -jar "F:\brain-arcade\gradle\wrapper\gradle-wrapper.jar" -p "F:\brain-arcade" :app:compileDebugKotlin`
Expected: `BUILD SUCCESSFUL`.

#### Agent Prompt — Task A2
```text
Work in F:\brain-arcade (Task A2 in docs/superpowers/plans/2026-12-09-gat-quant-android.md).
Create GatGenerators.kt (CompareGenerator matching Web Task W2 Lv 1–14 + CompareCheck) and GatStages.kt (CompareStage with LTR values, localized labels/choices, FeedbackMarkBadge).
Add StageState.Compare + runCompareGame in BrainArcadeViewModel.kt, wire in PlayScreen.kt, add compare.* EN/AR keys in Strings.kt.
Verify :app:compileDebugKotlin succeeds.
```

---

### Task A3: Android Ratio Rush (`RatioGenerator` + `RatioStage`)

**Files:**
- Modify: `GatGenerators.kt`, `GatStages.kt`, `BrainArcadeViewModel.kt`, `PlayScreen.kt`, `Strings.kt`

**Interfaces:**
- Produces:
  - `data class RatioQuestion(val promptKey: String, val promptVars: Map<String, Any>, val barFraction: Float?, val suffix: String, val answer: String, val options: List<String>, val tipKey: String, val tipVars: Map<String, Any>, val expectedInt: Int)`
  - `object RatioGenerator { fun generate(sk: Double): RatioQuestion }`
  - `StageState.Ratio(question: RatioQuestion, selectedIndex: Int? = null, revealAnswer: Boolean = false)`

- [ ] **Step 1: Add `RatioGenerator` to `GatGenerators.kt` (exact Lv 1–14 parity with Web Task W3)**
Implement `pctOf`, `avg3`, `discount`, `split`, `whatPct`, `prop`, `missingAvg`, `revPct`, `succPct`, `invProp`, `ratioDiff`.

- [ ] **Step 2: Add `RatioStage` to `GatStages.kt` + `runRatioGame` + `Strings.kt` keys**
- `RatioStage` displays the prompt card + optional progress bar (`colors.primary` -> `colors.primary2` inside `colors.surface2`) and calls `OptionsGrid2x2` (change `private fun OptionsGrid2x2` to `fun OptionsGrid2x2` in `GameStages.kt:715` so `GatStages.kt` reuses it directly without duplication).
- `runRatioGame(token)`: 15 rounds, `timeMs = max(8000L, (20000.0 - sk * 850.0).toLong())`, passes `tipText = tr(q.tipKey, q.tipVars)`.

- [ ] **Step 3: Compile check**
Run: `java -jar "F:\brain-arcade\gradle\wrapper\gradle-wrapper.jar" -p "F:\brain-arcade" :app:compileDebugKotlin`
Expected: `BUILD SUCCESSFUL`.

#### Agent Prompt — Task A3
```text
Work in F:\brain-arcade (Task A3 in docs/superpowers/plans/2026-12-09-gat-quant-android.md).
Add RatioGenerator to GatGenerators.kt, RatioStage to GatStages.kt, StageState.Ratio + runRatioGame to BrainArcadeViewModel.kt, wire in PlayScreen.kt, and add ratio.* EN/AR keys to Strings.kt.
Verify :app:compileDebugKotlin succeeds.
```

---

### Task A4: Android Shape Sense (`GeoGenerator` + `GeoStage` Compose `Canvas`)

**Files:**
- Modify: `GatGenerators.kt`, `GatStages.kt`, `BrainArcadeViewModel.kt`, `PlayScreen.kt`, `Strings.kt`

**Interfaces:**
- Produces:
  - `enum class GeoKind { RECT_AREA, RECT_PERIM, LINE_ANG, TRI_ANG, RIGHT_TRI, GRID_FRAC, EXT_ANG, ISO_ANG, PAR_ANG, FRAME, PYTH, INSCRIBED_TRI, CIRCLE_SQ }`
  - `data class GeoQuestion(val kind: GeoKind, val params: Map<String, Int>, val promptKey: String, val promptVars: Map<String, Any>, val answer: String, val options: List<String>, val tipKey: String, val tipVars: Map<String, Any>, val expectedDisplay: String)`
  - `object GeoGenerator { fun generate(sk: Double): GeoQuestion }`
  - `StageState.Geo(question: GeoQuestion, selectedIndex: Int? = null, revealAnswer: Boolean = false)`

- [ ] **Step 1: Add `GeoGenerator` to `GatGenerators.kt` (exact Lv 1–14 parity with Web Task W4)**
Implement all 13 geometry kinds with clean integer or `Nπ` / `N%` answers and `GameUtil.numOpts`.

- [ ] **Step 2: Add `GeoStage` (Compose `Canvas` diagram renderer) to `GatStages.kt` + `runGeoGame` + `Strings.kt`**
- Render each `GeoKind` inside a `CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr)` `Box` capped cleanly (`heightIn(min = 130.dp, max = 180.dp)`) using `Canvas` + `drawText` (`TextMeasurer` / `drawIntoCanvas`) with `colors.onSurface`, `colors.primary`, `colors.primary2`, and `colors.surface2` (high contrast in both light & dark themes).
- `runGeoGame(token)`: 12 rounds, `timeMs = max(8000L, (20000.0 - sk * 850.0).toLong())`, passes `tipText = tr(q.tipKey, q.tipVars)`.

- [ ] **Step 3: Compile check**
Run: `java -jar "F:\brain-arcade\gradle\wrapper\gradle-wrapper.jar" -p "F:\brain-arcade" :app:compileDebugKotlin`
Expected: `BUILD SUCCESSFUL`.

#### Agent Prompt — Task A4
```text
Work in F:\brain-arcade (Task A4 in docs/superpowers/plans/2026-12-09-gat-quant-android.md).
Add GeoGenerator to GatGenerators.kt, GeoStage with Compose Canvas diagrams (LTR, LocalBrainColors, capped height) to GatStages.kt, StageState.Geo + runGeoGame to BrainArcadeViewModel.kt, wire in PlayScreen.kt, and add geo.* EN/AR keys to Strings.kt.
Verify :app:compileDebugKotlin succeeds.
```

---

### Task A5: Android Power Trick (`PowerGenerator` + `PowerStage`)

**Files:**
- Modify: `GatGenerators.kt`, `GatStages.kt`, `BrainArcadeViewModel.kt`, `PlayScreen.kt`, `Strings.kt`

**Interfaces:**
- Produces:
  - `data class PowerCheck(val type: String, val expected: String, val base: Int = 0, val exp: Int = 0, val mod: Int = 1, val divisor: Int = 1)`
  - `data class PowerQuestion(val expr: String, val promptKey: String, val promptVars: Map<String, Any>, val answer: String, val options: List<String>, val tipKey: String, val tipVars: Map<String, Any>, val check: PowerCheck)`
  - `object PowerGenerator { fun generate(sk: Double): PowerQuestion }`
  - `StageState.Power(question: PowerQuestion, selectedIndex: Int? = null, revealAnswer: Boolean = false)`

- [ ] **Step 1: Add `PowerGenerator` to `GatGenerators.kt` (exact Lv 1–14 parity with Web Task W5)**
Implement `sq`, `sqrt`, `sq_sum`, `exp_law`, `div`, `diff_sq`, `add_pow`, `root_simp`, `units`, `factor_pow`, `mod_rem`, `sq_id`. Use clean `b^e` notation formatted with a small `richExponent(str)` helper (`BaselineShift.Superscript`) in `GatStages.kt` so exponents render crisply on every Android font (`Outfit` and `Cairo`).

- [ ] **Step 2: Add `PowerStage` to `GatStages.kt` + `runPowerGame` + `Strings.kt`**
- `PowerStage` renders the prompt and large LTR `.pow-expr` card + 2×2 options grid.
- `runPowerGame(token)`: 15 rounds, `timeMs = max(7000L, (18000.0 - sk * 800.0).toLong())`, passes `tipText = tr(q.tipKey, q.tipVars)`.

- [ ] **Step 3: Compile check**
Run: `java -jar "F:\brain-arcade\gradle\wrapper\gradle-wrapper.jar" -p "F:\brain-arcade" :app:compileDebugKotlin`
Expected: `BUILD SUCCESSFUL`.

#### Agent Prompt — Task A5
```text
Work in F:\brain-arcade (Task A5 in docs/superpowers/plans/2026-12-09-gat-quant-android.md).
Add PowerGenerator to GatGenerators.kt, PowerStage (with superscript rendering + LTR expression) to GatStages.kt, StageState.Power + runPowerGame to BrainArcadeViewModel.kt, wire in PlayScreen.kt, and add power.* EN/AR keys to Strings.kt.
Verify :app:compileDebugKotlin succeeds.
```

---

### Task A6: Android Registry, JVM Unit Tests & Gradle Build Verification

**Files:**
- Modify: `F:\brain-arcade\app\src\main\java\com\example\core\GameRegistry.kt`
- Modify: `F:\brain-arcade\app\build.gradle.kts`
- Create: `F:\brain-arcade\app\src\test\java\com\example\games\GatGeneratorsTest.kt`

**Interfaces:**
- Produces: `GameRegistry.games` contains 12 games (7 in `"logic"` zone); `GatGeneratorsTest` verifies all 4 generators + `Strings` key/placeholder parity + `GameRegistry` zone counts.

- [ ] **Step 1: Register the 4 GAT games in `GameRegistry.kt`**
Append to `GameRegistry.games` after `"lights"`:
```kotlin
        GameDef("compare", "logic", "⚖️", Color(0xFF06B6D4), "game.compare.name", "game.compare.trains", "game.compare.how"),
        GameDef("ratio", "logic", "🥧", Color(0xFF14B8A6), "game.ratio.name", "game.ratio.trains", "game.ratio.how"),
        GameDef("geo", "logic", "📐", Color(0xFF6366F1), "game.geo.name", "game.geo.trains", "game.geo.how"),
        GameDef("power", "logic", "⚡", Color(0xFFF59E0B), "game.power.name", "game.power.trains", "game.power.how"),
```

- [ ] **Step 2: Add JUnit 4 `testImplementation` in `app/build.gradle.kts` and create `GatGeneratorsTest.kt`**
Add `testImplementation("junit:junit:4.13.2")` (if cached; fallback to `kotlin("test")` if offline) in `app/build.gradle.kts`.
In `GatGeneratorsTest.kt`:
- Verify `GameRegistry.gamesIn("logic").map { it.id } == listOf("pattern", "math", "lights", "compare", "ratio", "geo", "power")`.
- Verify `Strings.en.keys == Strings.ar.keys` and matching `{var}` placeholders across all entries.
- Loop `sk` over `[1.0, 2.0, 3.0, 3.5, 4.0, 5.0, 6.0, 7.0, 8.0, 9.0, 10.0, 11.0, 12.0, 13.0, 14.0]` × 200 iterations for `CompareGenerator`, `RatioGenerator`, `GeoGenerator`, `PowerGenerator`:
  - Assert `CompareGenerator` answers & NEI witness pairs (`w1` vs `w2`).
  - Assert 4 distinct options containing `answer` for `RatioGenerator`, `GeoGenerator`, `PowerGenerator`.
  - Assert `BigInteger.modPow` matches `PowerGenerator` modular/units questions and divisibility distractors are not divisible.
  - Assert geometry invariants (`tri_ang`, `pyth`, `line_ang`).
  - Assert every emitted `promptKey`, `givenKey`, and `tipKey` resolves in both `AppLang.EN` and `AppLang.AR` with zero `{...}` placeholders left over.

- [ ] **Step 3: Run Gradle unit tests and debug APK assembly**
Run (`BypassSandbox: true`):
```powershell
java -jar "F:\brain-arcade\gradle\wrapper\gradle-wrapper.jar" -p "F:\brain-arcade" :app:testDebugUnitTest :app:assembleDebug
```
Expected: `testDebugUnitTest` ALL PASS, `assembleDebug` `BUILD SUCCESSFUL` producing `app/build/outputs/apk/debug/app-debug.apk`.

#### Agent Prompt — Task A6
```text
Work in F:\brain-arcade (Task A6 in docs/superpowers/plans/2026-12-09-gat-quant-android.md).
- Register compare, ratio, geo, power in GameRegistry.kt under "logic".
- Add unit test dependency in app/build.gradle.kts and create app/src/test/java/com/example/games/GatGeneratorsTest.kt covering all 4 generators (200x14 oracles, NEI witnesses, BigInteger modPow, geometry invariants, Strings EN/AR key & placeholder parity).
- Run :app:testDebugUnitTest and :app:assembleDebug via gradle-wrapper.jar and confirm both pass cleanly.
```

---

### Shared Android Review Prompt (run between every task)
```text
Review changes for Task <N> in F:\brain-arcade against docs/superpowers/specs/2026-12-09-gat-quant-design.md and docs/superpowers/plans/2026-12-09-gat-quant-android.md.
Check: (1) parity with Web GAT spec (IDs, Lv 1–14 ladders, timers, scoring, EN/AR strings); (2) existing 8 games unchanged; (3) coroutine cancellation / deferred finish on final life / quit mid-tip restoring startSkill; (4) LTR on math/diagrams, LocalBrainColors only, >= 48.dp targets, Canvas height fit in landscape; (5) :app:testDebugUnitTest and :app:compileDebugKotlin pass.
Report ranked findings with file:line and concrete failing cases. Do not edit files.
```
