# Brain Arcade (Android): 4 word games for Word Woods
(agent-run tasks, orchestrated by the main session)

## Context
Word Woods (zone `words`) in the Android app at `F:\brain-arcade` (Kotlin + Jetpack Compose) has no games,
so tapping it shows "Coming soon". The user wants four 4-choice word games, each in English and Arabic
(RTL) with adaptive difficulty: **Missing Letter, Opposites, Odd Word Out, Synonym Match**. The target is
Android only. The user runs each task prompt below on their own agent; the main session orchestrates:
it sets up, reviews each diff, sends fixes back, and does the final verification.

What exists and gets reused: every question game follows generator → `StageState` → `run*Game` loop
using `askTimedOption` (`core/BrainArcadeViewModel.kt`, e.g. `runOddGame` ~l.1011) → stage composable
built on `OptionsGrid2x2` (`ui/screens/GameStages.kt` ~l.724). `GameRegistry` drives save defaults
(`GameStore.kt` l.66), zone stats, the progress screen, the level picker and the how-to modal, so new games
appear there automatically. `OddGenerator.generate(sk, lang)` (`games/GameGenerators.kt` l.250) is the
model for tiering by skill and for language-aware content.

## Design (the contract between tasks)
**Game ids:** `letter` 🔤, `opposite` ↔️, `oddword` 🧺, `synonym` 🤝. All have `zoneId = "words"`.

**Shared question type** (in `games/WordGenerators.kt`):
```kotlin
enum class WordKind { LETTER, OPPOSITE, SYNONYM, ODD_WORD }
data class WordQuestion(
    val kind: WordKind,
    val prompt: String?,      // word shown for OPPOSITE/SYNONYM; null otherwise
    val emoji: String?,       // hint for LETTER; null otherwise
    val tiles: List<String>,  // LETTER: one letter per tile, "_" at the gap; empty otherwise
    val options: List<String>,// exactly 4, distinct
    val answerIndex: Int,
)
object MissingLetterGenerator { fun generate(sk: Double, lang: AppLang): WordQuestion }
object OppositeGenerator      { fun generate(sk: Double, lang: AppLang): WordQuestion }
object SynonymGenerator       { fun generate(sk: Double, lang: AppLang): WordQuestion }
object OddWordGenerator       { fun generate(sk: Double, lang: AppLang): WordQuestion }
```
**Tiers:** `sk < 4` → tier 1, `sk < 8` → tier 2, otherwise tier 3 (same as `OddGenerator`).

**Content** (`games/WordData.kt`, public so tests can read it). EN and AR lists are separate. Arabic has no
diacritics. Audience is ages 8–15.
- `WordTriple(word, synonym, opposite, tier)`: about 40 per language, used by Opposites and Synonym Match.
  A word appears in only one triple, in any field, so distractors are never secretly correct.
- `EmojiWord(emoji, word, tier)`: about 40 per language, used by Missing Letter.
- `WordCategory(name, words, tier)`: about 12 per language, each with 5 or more words, used by Odd Word Out.
  No word is in two categories. Tier 3 pairs close categories (fruit vs vegetables); tiers 1–2 pair distant ones.

**Generator rules**
- Missing Letter: on tier 1 the blank is never index 0. Distractors are random letters on tier 1 and look-alikes on tiers 2–3
  (EN b/d/p/q, m/n/u, i/l/t…; AR reuses `OddGenerator.hardAr`-style groups ب/ت/ث/ن, ج/ح/خ, د/ذ, ر/ز, س/ش, ص/ض, ط/ظ, ع/غ, ف/ق).
  A distractor that would spell another word in the same language's list is not allowed.
- Opposites / Synonym: answer plus 3 distractors taken from other triples in the same language. On tier 3 the
  opposites game includes the word's synonym as one distractor, and the synonym game includes its opposite.
- Odd Word Out: 3 words from category A and 1 from category B, shuffled. The answer is the B word.

**Gameplay** (copy `runOddGame`): 15 rounds, `timeMs = max(5000L, (12000 - sk*500).toLong())`,
`yesMsg = tr("msg.yes")`, `slowMsg = tr("msg.timesUp")`, `noMsg = tr("msg.notQuite")`, `holdOkMs = 550`,
`holdNoMs = 1000`, no tip bar.

**UI:** add one `StageState.Word(question, selectedIndex = null, revealAnswer = false)` and one
`WordStage(state, lang, onOptionTap)`. The prompt area shows the emoji with letter tiles (LETTER), "word ↔ ?"
(OPPOSITE), "word = ?" (SYNONYM), or 🧺 (ODD_WORD), with `OptionsGrid2x2` below. It does **not** force LTR, so
Arabic flows RTL; each letter tile is its own box, so Arabic letters render in isolated form.

**Strings** (`i18n/Strings.kt`, in both `en` and `ar`): for each id, `game.<id>.name`, `game.<id>.trains`, `game.<id>.how`
(only `<b>` tags), `<id>.round` ("Round {n}/{max}"), and `<id>.say`.

## Tasks
Order: **0 → (1 ∥ 2) → 3 → final check.** Tasks 1 and 2 touch different files and can run at the same time.

### Task 0: Orchestrator setup (main session, no agent)
- `git init` in `F:\brain-arcade`, add a `.gitignore` (`build/`, `.gradle/`, `local.properties`, `*.keystore`,
  `.idea/`), and make a baseline commit so each task's diff can be reviewed.
- Save this spec to `docs/superpowers/specs/2026-12-10-word-woods-design.md` and commit it.
- Run `./gradlew testDebugUnitTest` once to record the baseline.

### Task 1 prompt: word data + generators + tests
```
Repo: F:\brain-arcade, an Android app (Kotlin, Jetpack Compose). Read
docs/superpowers/specs/2026-12-10-word-woods-design.md, sections "Design", "Content" and "Generator rules".
Then read app/src/main/java/com/example/games/GameGenerators.kt (GameUtil, OddGenerator) for the style.

Goal: the pure, UI-free content and question generators for 4 word games, English and Arabic.
Create:
- app/src/main/java/com/example/games/WordData.kt: the EN and AR lists described in the spec
  (WordTriple, EmojiWord, WordCategory), with tiers 1-3 all populated in both languages.
  Use common, child-appropriate words. Arabic is Modern Standard Arabic without diacritics.
- app/src/main/java/com/example/games/WordGenerators.kt: WordKind, WordQuestion and the 4 generator
  objects with exactly the signatures in the spec. Use GameUtil.pick/shuffle.
- app/src/test/java/com/example/games/WordGeneratorsTest.kt (JUnit4, like GatGeneratorsTest.kt): for each
  generator, levels 1..14, 200 iterations, both AppLang.EN and AppLang.AR:
  4 distinct options, answerIndex points at the answer; Missing Letter: replacing "_" in tiles with
  the answer gives the source word, and no distractor gives another word in that language's list;
  Opposites/Synonym: the answer is the triple's opposite/synonym and is never the prompt;
  Odd Word Out: exactly one option is outside the majority category. Data hygiene: no word in two
  triples or two categories, every category has 5 or more words, every tier is non-empty per language.

Do not edit any other file. Tasks running in parallel own Strings.kt, GameRegistry.kt and the UI.

Done when this passes (Git Bash; the system JAVA_HOME is broken, so override it):
  export JAVA_HOME="C:\\Program Files\\Eclipse Adoptium\\jdk-17.0.21.9-hotspot"
  ./gradlew testDebugUnitTest --tests "com.example.games.WordGeneratorsTest"
Prove the tests catch bugs: temporarily make one generator return a wrong answerIndex, confirm a failure,
then revert. Report the files created, the test output, the mutation result, and any Arabic words you
were unsure about. Do not commit.
```

### Task 2 prompt: registry entries + EN/AR strings
```
Repo: F:\brain-arcade, an Android app (Kotlin, Jetpack Compose). Read
docs/superpowers/specs/2026-12-10-word-woods-design.md, sections "Game ids" and "Strings".

Goal: register the 4 Word Woods games and add all their text in English and Arabic.
- app/src/main/java/com/example/core/GameRegistry.kt: append 4 GameDef entries (ids letter, opposite,
  oddword, synonym; zoneId "words"; the spec's emoji; a distinct Color each, readable on light and dark).
- app/src/main/java/com/example/i18n/Strings.kt: add every key from the spec to both `en` and `ar`,
  next to the existing game blocks. The tone matches the existing texts. `.how` texts explain the rules
  in 1-2 sentences and may only use <b>. Arabic is natural Modern Standard Arabic for ages 8-15, keeping the emoji.
- app/src/test/java/com/example/games/GatGeneratorsTest.kt: the registry test expects 12 games. Update it to
  16, rename it to match, and assert gamesIn("words") == listOf("letter","opposite","oddword","synonym").

Do not touch the ViewModel, UI or games/ files; parallel tasks own them. Until Task 3 lands, the new games
have no run loop. That is expected.

Done when this passes (Git Bash; the system JAVA_HOME is broken, so override it):
  export JAVA_HOME="C:\\Program Files\\Eclipse Adoptium\\jdk-17.0.21.9-hotspot"
  ./gradlew testDebugUnitTest --tests "com.example.games.GatGeneratorsTest"
(the EN/AR key-parity and placeholder tests in that file cover your strings). Report the keys added and
any translation you were unsure about. Do not commit.
```

### Task 3 prompt: wire the games into the app (after Tasks 1 and 2 are merged)
```
Repo: F:\brain-arcade, an Android app (Kotlin, Jetpack Compose). Read
docs/superpowers/specs/2026-12-10-word-woods-design.md, sections "Gameplay" and "UI". WordGenerators.kt,
WordData.kt, the registry entries and the strings already exist (read them).

Goal: make the 4 Word Woods games playable, following the existing pattern exactly.
- core/BrainArcadeViewModel.kt: add StageState.Word; add the 4 ids to the `when (g.id)` in startRun;
  add runLetterGame/runOppositeGame/runOddWordGame/runSynonymGame modeled on runOddGame, using the
  spec's timing and messages, and passing lang() to the generators.
- ui/screens/GameStages.kt: add WordStage per the spec, reusing OptionsGrid2x2 and the theme's
  LocalBrainColors. Do not wrap it in LayoutDirection.Ltr. Handle compact height the way MathStage does.
- ui/screens/PlayScreen.kt: add the `is StageState.Word ->` branch.

Done when (Git Bash; override the broken system JAVA_HOME):
  export JAVA_HOME="C:\\Program Files\\Eclipse Adoptium\\jdk-17.0.21.9-hotspot"
  ./gradlew testDebugUnitTest assembleDebug
passes. If `adb devices` lists a device or emulator, install app/build/outputs/apk/debug/app-debug.apk and play
each new game once in English and once in Arabic; otherwise say the on-device check was not done.
Report the files changed and the build/test output. Do not commit.
```

## Orchestration (main session)
- After each task: read the diff (`git diff` plus new files) against the spec and run the task's test command.
  Fix requests go back to the same agent, with the failing case quoted. Once a task passes, commit it on the branch
  `feat/word-woods` (one commit per task).
- Content review: the orchestrator spot-checks the EN lists. The **Arabic word lists and strings get a skim from
  the user** (native-speaker review) before the final build, because this is learning content for children.
- Tasks 1 and 2 both edit nothing shared, so they can run at the same time. Task 3 starts only after both are committed.

## Final verification (main session)
1. `./gradlew testDebugUnitTest` passes in full (the existing GAT tests plus the new word tests).
2. `./gradlew assembleDebug` succeeds, and `apksigner verify` passes on `app/build/outputs/apk/debug/app-debug.apk`.
3. On a device or emulator if one is attached: Word Woods opens a zone (no "Coming soon"), each of the 4 games plays
   to the results screen in EN and AR, RTL renders correctly, progress shows the runs. Otherwise report that it was skipped.
4. Hand the user the new APK path.
