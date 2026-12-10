package com.example.core

import android.app.Application
import android.os.SystemClock
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.games.ArrowGenerator
import com.example.games.ClashGenerator
import com.example.games.ClashQuestion
import com.example.games.ClashRule
import com.example.games.CompareGenerator
import com.example.games.CompareQuestion
import com.example.games.FlashGenerator
import com.example.games.GameUtil
import com.example.games.GeoGenerator
import com.example.games.GeoQuestion
import com.example.games.LightsGenerator
import com.example.games.MathGenerator
import com.example.games.MathQuestion
import com.example.games.MirrorGenerator
import com.example.games.MirrorPuzzle
import com.example.games.MissingLetterGenerator
import com.example.games.OddGenerator
import com.example.games.OddQuestion
import com.example.games.OddWordGenerator
import com.example.games.OppositeGenerator
import com.example.games.PatternGenerator
import com.example.games.PatternPuzzle
import com.example.games.PowerGenerator
import com.example.games.PowerQuestion
import com.example.games.RatioGenerator
import com.example.games.RatioQuestion
import com.example.games.ReactionRules
import com.example.games.SpeedKind
import com.example.games.SpeedMatchGenerator
import com.example.games.SpeedQuestion
import com.example.games.SynonymGenerator
import com.example.games.WordQuestion
import com.example.i18n.Strings
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.random.Random

sealed interface AppScreen {
    data object Home : AppScreen
    data class Zone(val zoneId: String) : AppScreen
    data class Play(val gameId: String) : AppScreen
    data object Progress : AppScreen
}

sealed interface ActiveModal {
    data class HowToPlay(val gameId: String) : ActiveModal
    data class LevelPicker(val gameId: String) : ActiveModal
    data class ComingSoon(val zoneId: String) : ActiveModal
    data class Results(
        val gameId: String,
        val stars: Int,
        val score: Int,
        val newBest: Boolean,
        val accuracyPct: Int,
        val maxCombo: Int,
        val startLevel: Int,
        val endLevel: Int,
        val confettiNonce: Int,
    ) : ActiveModal
}

enum class BannerStyle { DEFAULT, OK, BAD, WARN, RULE_INK, RULE_WORD }

enum class ResetButtonState { IDLE, CONFIRM, DONE }

enum class ReactPhase { WAIT, GO, EARLY, SLOW, HIT }

data class FallingItem(
    val id: Long,
    val emoji: String,
    val xFraction: Float, // 0f..1f within (width - itemSize)
    val yFraction: Float, // -0.15f..1.1f relative to sky height
    val speedFracPerSec: Float,
)

data class CatchPopup(
    val id: Long,
    val xFraction: Float,
    val yFraction: Float,
    val text: String,
    val isGood: Boolean,
)

sealed interface StageState {
    data object Empty : StageState

    data class Memory(
        val gridSize: Int,
        val litIndex: Int? = null,
        val wrongIndex: Int? = null,
        val hintIndex: Int? = null,
        val isWatching: Boolean = true,
    ) : StageState

    data class Clash(
        val question: ClashQuestion,
        val selectedIndex: Int? = null,
        val revealAnswer: Boolean = false,
    ) : StageState

    data class Pattern(
        val puzzle: PatternPuzzle,
        val selectedIndex: Int? = null,
        val revealAnswer: Boolean = false,
    ) : StageState

    data class Catch(
        val rule: String,
        val items: List<FallingItem>,
        val popups: List<CatchPopup>,
        val shakeNonce: Int,
    ) : StageState

    data class Odd(
        val question: OddQuestion,
        val selectedIndex: Int? = null,
        val revealAnswer: Boolean = false,
    ) : StageState

    data class Mirror(
        val puzzle: MirrorPuzzle,
        val selectedIndex: Int? = null,
        val revealAnswer: Boolean = false,
    ) : StageState

    data class Math(
        val question: MathQuestion,
        val selectedIndex: Int? = null,
        val revealAnswer: Boolean = false,
    ) : StageState

    data class Lights(
        val gridSize: Int,
        val board: List<Boolean>,
        val locked: Boolean = false,
    ) : StageState

    data class Compare(
        val question: CompareQuestion,
        val selectedIndex: Int? = null,
        val revealAnswer: Boolean = false,
    ) : StageState

    data class Ratio(
        val question: RatioQuestion,
        val selectedIndex: Int? = null,
        val revealAnswer: Boolean = false,
    ) : StageState

    data class Geo(
        val question: GeoQuestion,
        val selectedIndex: Int? = null,
        val revealAnswer: Boolean = false,
    ) : StageState

    data class Power(
        val question: PowerQuestion,
        val selectedIndex: Int? = null,
        val revealAnswer: Boolean = false,
    ) : StageState

    data class Word(
        val question: WordQuestion,
        val selectedIndex: Int? = null,
        val revealAnswer: Boolean = false,
    ) : StageState

    data class Speed(
        val question: SpeedQuestion,
        val selectedIndex: Int? = null,
        val revealAnswer: Boolean = false,
        val dotsVisible: Boolean = true,
    ) : StageState

    data class React(
        val phase: ReactPhase,
        val reactMs: Long? = null,
    ) : StageState
}

data class RunUiState(
    val gameId: String,
    val active: Boolean = true,
    val score: Int = 0,
    val lives: Int = 3,
    val combo: Int = 0,
    val maxCombo: Int = 0,
    val good: Int = 0,
    val bad: Int = 0,
    val total: Int = 0,
    val startSkill: Double = 3.5,
    val info: String = "",
    val bannerText: String = "",
    val bannerStyle: BannerStyle = BannerStyle.DEFAULT,
    val bannerPulseNonce: Int = 0,
    val timerProgress: Float = 1f,
    val timerLow: Boolean = false,
    val stage: StageState = StageState.Empty,
    val tipText: String? = null,
    val tipIsFinal: Boolean = false,
) {
    val multiplier: Int get() = 1 + min(4, combo / 3)
}

data class AppUiState(
    val save: SaveData,
    val screen: AppScreen = AppScreen.Home,
    val modal: ActiveModal? = null,
    val run: RunUiState? = null,
    val resetState: ResetButtonState = ResetButtonState.IDLE,
    val copiedFeedback: Boolean = false,
)

class BrainArcadeViewModel(application: Application) : AndroidViewModel(application) {
    private val store = GameStore(application)
    val sound = SoundEngine(application)

    private val _uiState = MutableStateFlow(
        AppUiState(save = store.load()).also { sound.soundEnabled = it.save.sound }
    )
    val uiState: StateFlow<AppUiState> = _uiState.asStateFlow()

    private var runJob: Job? = null
    private var timerJob: Job? = null
    private var resetTimerJob: Job? = null
    private var copyFeedbackJob: Job? = null
    private var runToken: Long = 0L
    private var runStartMs: Long = 0L

    // Deferred bridges for user taps during coroutine-driven game loops
    private var optionAnswerDeferred: CompletableDeferred<Int>? = null
    private var tipNextDeferred: CompletableDeferred<Unit>? = null
    private var memoryTapHandler: ((Int) -> Unit)? = null
    private var lightsTapHandler: ((Int) -> Unit)? = null
    private var catchTapHandler: ((Long) -> Unit)? = null
    private var reactTapHandler: (() -> Unit)? = null

    private fun lang(): AppLang = _uiState.value.save.lang
    private fun tr(key: String, params: Map<String, Any> = emptyMap()): String = Strings.t(lang(), key, params)

    private fun updateSave(transform: (SaveData) -> SaveData) {
        val next = transform(_uiState.value.save)
        store.persist(next)
        sound.soundEnabled = next.sound
        _uiState.update { it.copy(save = next) }
    }

    /* ---------- Top-level navigation & settings ---------- */
    fun toggleSound() {
        updateSave { it.copy(sound = !it.sound) }
        sound.beep(600.0)
    }

    fun setTheme(mode: ThemeMode) {
        updateSave { it.copy(theme = mode) }
    }

    fun setLang(lang: AppLang) {
        resetTimerJob?.cancel()
        _uiState.update { it.copy(resetState = ResetButtonState.IDLE) }
        updateSave { it.copy(lang = lang) }
    }

    fun openZone(zoneId: String) {
        val zone = GameRegistry.zoneById(zoneId) ?: return
        if (GameRegistry.gamesIn(zoneId).isEmpty()) {
            _uiState.update { it.copy(modal = ActiveModal.ComingSoon(zone.id)) }
        } else {
            _uiState.update { it.copy(screen = AppScreen.Zone(zoneId), modal = null) }
        }
    }

    fun leaveZone() {
        _uiState.update { it.copy(screen = AppScreen.Home, modal = null) }
    }

    fun openProgress() {
        _uiState.update { it.copy(screen = AppScreen.Progress, modal = null, copiedFeedback = false) }
    }

    fun leaveProgress() {
        _uiState.update { it.copy(screen = AppScreen.Home, modal = null) }
    }

    fun onSummaryCopied() {
        copyFeedbackJob?.cancel()
        _uiState.update { it.copy(copiedFeedback = true) }
        copyFeedbackJob = viewModelScope.launch {
            delay(1800)
            _uiState.update { it.copy(copiedFeedback = false) }
        }
    }

    fun openLevelPicker(gameId: String) {
        _uiState.update { it.copy(modal = ActiveModal.LevelPicker(gameId)) }
    }

    fun setStartLevel(gameId: String, level: StartLevel) {
        updateSave { s ->
            val m = s.skill.toMutableMap()
            m[gameId] = level.skill
            s.copy(skill = m)
        }
    }

    fun dismissModal() {
        _uiState.update { it.copy(modal = null) }
    }

    fun onResetClick() {
        val cur = _uiState.value.resetState
        if (cur == ResetButtonState.CONFIRM) {
            resetTimerJob?.cancel()
            val preservedLang = _uiState.value.save.lang
            val fresh = store.defaultSave(preservedLang)
            store.persist(fresh)
            sound.soundEnabled = fresh.sound
            _uiState.update { it.copy(save = fresh, resetState = ResetButtonState.DONE) }
            resetTimerJob = viewModelScope.launch {
                delay(2500)
                _uiState.update { it.copy(resetState = ResetButtonState.IDLE) }
            }
        } else {
            resetTimerJob?.cancel()
            _uiState.update { it.copy(resetState = ResetButtonState.CONFIRM) }
            resetTimerJob = viewModelScope.launch {
                delay(3000)
                _uiState.update { it.copy(resetState = ResetButtonState.IDLE) }
            }
        }
    }

    /* ---------- Launching, quitting & pausing runs ---------- */
    fun launchGame(gameId: String) {
        val g = GameRegistry.gameById(gameId) ?: return
        if (!_uiState.value.save.seen.contains(gameId)) {
            _uiState.update { it.copy(modal = ActiveModal.HowToPlay(g.id)) }
        } else {
            startRun(gameId)
        }
    }

    fun confirmHowToPlayAndStart(gameId: String) {
        updateSave { it.copy(seen = it.seen + gameId) }
        startRun(gameId)
    }

    fun startRun(gameId: String) {
        val g = GameRegistry.gameById(gameId) ?: return
        stopActiveRunInternal(restoreSkillIfActive = false)
        val token = ++runToken
        runStartMs = System.currentTimeMillis()
        val startSkill = _uiState.value.save.skill[g.id] ?: 3.5

        _uiState.update {
            it.copy(
                screen = AppScreen.Play(g.id),
                modal = null,
                run = RunUiState(
                    gameId = g.id,
                    active = true,
                    startSkill = startSkill,
                    timerProgress = 1f,
                    timerLow = false,
                ),
            )
        }

        runJob = viewModelScope.launch {
            when (g.id) {
                "mem" -> runMemoryGame(token)
                "clash" -> runClashGame(token)
                "pattern" -> runPatternGame(token)
                "catch" -> runCatchGame(token)
                "odd" -> runOddGame(token)
                "mirror" -> runMirrorGame(token)
                "math" -> runMathGame(token)
                "lights" -> runLightsGame(token)
                "compare" -> runCompareGame(token)
                "ratio" -> runRatioGame(token)
                "geo" -> runGeoGame(token)
                "power" -> runPowerGame(token)
                "letter" -> runLetterGame(token)
                "opposite" -> runOppositeGame(token)
                "oddword" -> runOddWordGame(token)
                "synonym" -> runSynonymGame(token)
                "arrows" -> runArrowsGame(token)
                "flash" -> runFlashGame(token)
                "match" -> runMatchGame(token)
                "react" -> runReactGame(token)
            }
        }
    }

    fun quitRun() {
        val gameId = _uiState.value.run?.gameId
        stopActiveRunInternal(restoreSkillIfActive = true)
        backToMenu(gameId)
    }

    fun onAppBackgrounded() {
        val run = _uiState.value.run
        if (run != null && run.active) {
            quitRun()
        }
    }

    fun backToMenu(gameId: String?) {
        val g = gameId?.let { GameRegistry.gameById(it) }
        val zoneId = g?.zoneId
        val nextScreen = if (zoneId != null && GameRegistry.gamesIn(zoneId).isNotEmpty()) {
            AppScreen.Zone(zoneId)
        } else {
            AppScreen.Home
        }
        _uiState.update { it.copy(screen = nextScreen, modal = null, run = null) }
    }

    private fun stopActiveRunInternal(restoreSkillIfActive: Boolean) {
        runToken++
        runJob?.cancel()
        runJob = null
        timerJob?.cancel()
        timerJob = null
        optionAnswerDeferred?.cancel()
        optionAnswerDeferred = null
        tipNextDeferred?.cancel()
        tipNextDeferred = null
        memoryTapHandler = null
        lightsTapHandler = null
        catchTapHandler = null
        reactTapHandler = null

        val curRun = _uiState.value.run
        if (restoreSkillIfActive && curRun != null && curRun.active) {
            updateSave { s ->
                val m = s.skill.toMutableMap()
                m[curRun.gameId] = curRun.startSkill
                s.copy(skill = m)
            }
        }
    }

    /* ---------- Run state helpers ---------- */
    private fun isAlive(token: Long): Boolean {
        val r = _uiState.value.run
        return r != null && r.active && token == runToken
    }

    private fun currentSkill(gameId: String): Double = _uiState.value.save.skill[gameId] ?: 3.5

    private fun adjustSkill(gameId: String, delta: Double) {
        updateSave { s ->
            val fast = (s.runs[gameId] ?: 0) < 2
            val step = if (delta > 0) delta * (if (fast) 1.6 else 1.0) else delta * (if (fast) 0.8 else 1.0)
            val nextVal = ((s.skill[gameId] ?: 3.5) + step).coerceIn(1.0, 14.0)
            val m = s.skill.toMutableMap()
            m[gameId] = nextVal
            s.copy(skill = m)
        }
    }

    private fun setInfo(token: Long, text: String) {
        if (!isAlive(token)) return
        _uiState.update { st -> st.copy(run = st.run?.copy(info = text)) }
    }

    private fun say(token: Long, text: String, style: BannerStyle = BannerStyle.DEFAULT) {
        if (!isAlive(token)) return
        _uiState.update { st ->
            st.copy(
                run = st.run?.copy(
                    bannerText = text,
                    bannerStyle = style,
                    bannerPulseNonce = (st.run.bannerPulseNonce + 1),
                )
            )
        }
    }

    private fun setStage(token: Long, stage: StageState) {
        if (!isAlive(token)) return
        _uiState.update { st -> st.copy(run = st.run?.copy(stage = stage)) }
    }

    private fun scoreGood(token: Long, bonus: Int = 0): Int {
        if (!isAlive(token)) return 0
        val run = _uiState.value.run ?: return 0
        val newCombo = run.combo + 1
        val newMaxCombo = max(run.maxCombo, newCombo)
        val mult = 1 + min(4, newCombo / 3)
        val pts = (10 + bonus) * mult
        adjustSkill(run.gameId, 0.3)
        sound.sfx(SfxKind.OK)
        _uiState.update { st ->
            st.copy(
                run = st.run?.copy(
                    total = st.run.total + 1,
                    good = st.run.good + 1,
                    combo = newCombo,
                    maxCombo = newMaxCombo,
                    score = st.run.score + pts,
                )
            )
        }
        return pts
    }

    private fun scoreBad(token: Long, deferFinish: Boolean = false): Boolean {
        if (!isAlive(token)) return true
        val run = _uiState.value.run ?: return true
        val newLives = run.lives - 1
        adjustSkill(run.gameId, -0.6)
        sound.sfx(SfxKind.NO)
        sound.vibrate()
        _uiState.update { st ->
            st.copy(
                run = st.run?.copy(
                    total = st.run.total + 1,
                    bad = st.run.bad + 1,
                    combo = 0,
                    lives = newLives,
                )
            )
        }
        if (newLives <= 0) {
            if (!deferFinish) finishRun(token)
            return true
        }
        return false
    }

    private fun scoreSoft(token: Long) {
        if (!isAlive(token)) return
        val run = _uiState.value.run ?: return
        adjustSkill(run.gameId, -0.3)
        sound.sfx(SfxKind.SOFT)
        _uiState.update { st ->
            st.copy(
                run = st.run?.copy(
                    total = st.run.total + 1,
                    bad = st.run.bad + 1,
                    combo = 0,
                )
            )
        }
    }

    private fun startTimer(token: Long, durationMs: Long, onTimeout: () -> Unit) {
        stopTimer()
        val startElapsed = SystemClock.elapsedRealtime()
        timerJob = viewModelScope.launch {
            while (isActive && isAlive(token)) {
                val elapsed = SystemClock.elapsedRealtime() - startElapsed
                val p = (elapsed.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f)
                _uiState.update { st ->
                    st.copy(run = st.run?.copy(timerProgress = 1f - p, timerLow = p > 0.7f))
                }
                if (p >= 1f) {
                    onTimeout()
                    return@launch
                }
                delay(16L)
            }
        }
    }

    private fun stopTimer() {
        timerJob?.cancel()
        timerJob = null
    }

    private fun finishRun(token: Long) {
        if (!isAlive(token)) return
        stopTimer()
        optionAnswerDeferred?.cancel()
        optionAnswerDeferred = null
        tipNextDeferred?.cancel()
        tipNextDeferred = null
        memoryTapHandler = null
        lightsTapHandler = null
        catchTapHandler = null
        reactTapHandler = null

        val run = _uiState.value.run ?: return
        _uiState.update { st -> st.copy(run = st.run?.copy(active = false)) }

        val id = run.gameId
        val prevBest = _uiState.value.save.best[id] ?: 0
        val newBest = run.score > prevBest
        val acc = if (run.total > 0) run.good.toDouble() / run.total.toDouble() else 0.0
        val accPct = (acc * 100.0).roundToInt()
        val endSkill = _uiState.value.save.skill[id] ?: 3.5
        val durationSec = max(1, ((System.currentTimeMillis() - runStartMs) / 1000.0).roundToInt())

        updateSave { s ->
            val runs = s.runs.toMutableMap()
            runs[id] = (runs[id] ?: 0) + 1
            val best = s.best.toMutableMap()
            if (newBest) best[id] = run.score
            val entry = RunLogEntry(
                timestamp = System.currentTimeMillis(),
                gameId = id,
                score = run.score,
                accuracy = accPct,
                level = (endSkill * 100.0).roundToInt() / 100.0,
                durationSec = durationSec,
            )
            s.copy(
                runs = runs,
                best = best,
                log = (s.log + entry).takeLast(300),
            )
        }

        val capturedToken = token
        viewModelScope.launch {
            delay(700L)
            if (capturedToken != runToken) return@launch
            var stars = when {
                run.total == 0 -> 0
                acc >= 0.85 -> 3
                acc >= 0.65 -> 2
                else -> 1
            }
            if (run.good < 3) stars = min(stars, 1)
            if (stars >= 2) sound.sfx(SfxKind.WIN)

            _uiState.update { st ->
                st.copy(
                    modal = ActiveModal.Results(
                        gameId = id,
                        stars = stars,
                        score = run.score,
                        newBest = newBest,
                        accuracyPct = accPct,
                        maxCombo = run.maxCombo,
                        startLevel = floor(run.startSkill).toInt(),
                        endLevel = floor(endSkill).toInt(),
                        confettiNonce = if (stars >= 2) (System.currentTimeMillis() % 100000).toInt() else 0,
                    )
                )
            }
        }
    }

    /* ---------- User tap dispatchers from Compose stages ---------- */
    fun onOptionTapped(index: Int) {
        optionAnswerDeferred?.complete(index)
    }

    fun onMemoryTileTapped(index: Int) {
        memoryTapHandler?.invoke(index)
    }

    fun onLightTileTapped(index: Int) {
        lightsTapHandler?.invoke(index)
    }

    fun onCatchItemTapped(itemId: Long) {
        catchTapHandler?.invoke(itemId)
    }

    fun onTipNextTapped() {
        tipNextDeferred?.complete(Unit)
    }

    fun onReactTapped() {
        reactTapHandler?.invoke()
    }

    /* ---------- Shared timed multiple-choice helper (matches kit/ask.js) ---------- */
    private suspend fun askTimedOption(
        token: Long,
        answerIndex: Int,
        timeMs: Long,
        yesMsg: String?,
        slowMsg: String,
        noMsg: String,
        holdOkMs: Long,
        holdNoMs: Long,
        tipText: String? = null,
        onReveal: (selectedIndex: Int?) -> Unit,
    ): Boolean {
        val deferred = CompletableDeferred<Int>()
        optionAnswerDeferred = deferred
        val t0 = SystemClock.elapsedRealtime()
        startTimer(token, timeMs) {
            deferred.complete(-1)
        }
        val res = try {
            deferred.await()
        } catch (_: Throwable) {
            return false
        } finally {
            optionAnswerDeferred = null
            stopTimer()
        }
        if (!isAlive(token)) return false

        onReveal(if (res >= 0) res else null)
        if (res == answerIndex) {
            val elapsed = (SystemClock.elapsedRealtime() - t0).toDouble()
            val bonus = (10.0 * (1.0 - elapsed / timeMs.toDouble())).roundToInt().coerceAtLeast(0)
            scoreGood(token, bonus)
            if (!yesMsg.isNullOrEmpty()) say(token, yesMsg, BannerStyle.OK)
            delay(holdOkMs)
            return isAlive(token)
        } else {
            say(token, if (res < 0) slowMsg else noMsg, BannerStyle.BAD)
            if (tipText.isNullOrEmpty()) {
                if (scoreBad(token)) return false
                delay(holdNoMs)
                return isAlive(token)
            } else {
                val out = scoreBad(token, deferFinish = true)
                val tipDef = CompletableDeferred<Unit>()
                tipNextDeferred = tipDef
                _uiState.update { st ->
                    st.copy(run = st.run?.copy(tipText = tipText, tipIsFinal = out))
                }
                try {
                    tipDef.await()
                } catch (_: Throwable) {
                    return false
                } finally {
                    if (tipNextDeferred === tipDef) tipNextDeferred = null
                }
                if (!isAlive(token)) return false
                _uiState.update { st ->
                    st.copy(run = st.run?.copy(tipText = null, tipIsFinal = false))
                }
                if (out) {
                    finishRun(token)
                    return false
                }
                return true
            }
        }
    }

    /* ---------- Game 1: Memory Echo ---------- */
    private suspend fun runMemoryGame(token: Long) {
        val maxRounds = 15
        var round = 0
        while (isAlive(token) && round < maxRounds) {
            round++
            setInfo(token, tr("mem.round", mapOf("n" to round, "max" to maxRounds)))
            val sk = currentSkill("mem")
            val n = if (sk < 4) 3 else 4
            val cells = n * n
            val len = min(2 + floor(sk / 1.2).toInt(), 10)
            val backwards = sk >= 6 && round % 3 == 0
            val seq = mutableListOf<Int>()
            for (i in 0 until len) {
                var x: Int
                do {
                    x = GameUtil.rnd(0, cells - 1)
                } while (i > 0 && x == seq[i - 1])
                seq.add(x)
            }

            setStage(token, StageState.Memory(gridSize = n, isWatching = true))
            say(token, tr("mem.watch"))
            delay(700L)
            if (!isAlive(token)) return

            val onMs = max(200L, (540.0 - sk * 28.0).toLong())
            val offMs = max(110L, (200.0 - sk * 8.0).toLong())
            for (x in seq) {
                if (!isAlive(token)) return
                setStage(token, StageState.Memory(gridSize = n, litIndex = x, isWatching = true))
                sound.beep(260.0 + x * 40.0, 0.15)
                delay(onMs)
                if (!isAlive(token)) return
                setStage(token, StageState.Memory(gridSize = n, litIndex = null, isWatching = true))
                delay(offMs)
            }
            if (!isAlive(token)) return

            setStage(token, StageState.Memory(gridSize = n, isWatching = false))
            say(
                token,
                if (backwards) tr("mem.backwards") else tr("mem.yourTurn"),
                if (backwards) BannerStyle.WARN else BannerStyle.DEFAULT,
            )

            val expected = if (backwards) seq.reversed() else seq
            var idx = 0
            val resultDeferred = CompletableDeferred<Pair<Boolean, Int>>()
            memoryTapHandler = { tapped ->
                if (isAlive(token) && !resultDeferred.isCompleted) {
                    setStage(token, StageState.Memory(gridSize = n, litIndex = tapped, isWatching = false))
                    viewModelScope.launch {
                        delay(160L)
                        val cur = _uiState.value.run?.stage as? StageState.Memory
                        if (cur != null && cur.litIndex == tapped && cur.wrongIndex == null) {
                            setStage(token, cur.copy(litIndex = null))
                        }
                    }
                    if (tapped == expected[idx]) {
                        sound.beep(260.0 + tapped * 40.0, 0.12)
                        idx++
                        if (idx == expected.size) {
                            memoryTapHandler = null
                            resultDeferred.complete(true to tapped)
                        }
                    } else {
                        memoryTapHandler = null
                        resultDeferred.complete(false to tapped)
                    }
                }
            }

            val (ok, tappedIndex) = try {
                resultDeferred.await()
            } catch (_: Throwable) {
                return
            } finally {
                memoryTapHandler = null
            }
            if (!isAlive(token)) return

            if (ok) {
                scoreGood(token, len)
                say(token, tr("mem.perfect"), BannerStyle.OK)
                delay(800L)
            } else {
                setStage(
                    token,
                    StageState.Memory(
                        gridSize = n,
                        wrongIndex = tappedIndex,
                        hintIndex = expected[idx],
                        isWatching = true,
                    ),
                )
                say(token, tr("mem.wrong"), BannerStyle.BAD)
                if (scoreBad(token)) return
                delay(1300L)
            }
        }
        if (isAlive(token)) finishRun(token)
    }

    /* ---------- Game 2: Color Clash ---------- */
    private suspend fun runClashGame(token: Long) {
        val maxTrials = 30
        var rule = ClashRule.INK
        var left = 0
        for (n in 1..maxTrials) {
            if (!isAlive(token)) return
            setInfo(token, tr("clash.trial", mapOf("n" to n, "max" to maxTrials)))
            val sk = currentSkill("clash")
            val (q, nextRule, nextLeft) = ClashGenerator.generate(sk, rule, left)
            rule = nextRule
            left = nextLeft
            say(
                token,
                if (q.rule == ClashRule.INK) tr("clash.sayInk") else tr("clash.sayWord"),
                if (q.rule == ClashRule.INK) BannerStyle.RULE_INK else BannerStyle.RULE_WORD,
            )
            setStage(token, StageState.Clash(q))
            val timeMs = max(900L, (3600.0 - sk * 230.0).toLong())
            val keepGoing = askTimedOption(
                token = token,
                answerIndex = q.answerIndex,
                timeMs = timeMs,
                yesMsg = null,
                slowMsg = tr("msg.tooSlow"),
                noMsg = tr("msg.oops"),
                holdOkMs = 450L,
                holdNoMs = 1000L,
            ) { sel ->
                setStage(token, StageState.Clash(q, selectedIndex = sel, revealAnswer = true))
            }
            if (!keepGoing) return
        }
        if (isAlive(token)) finishRun(token)
    }

    /* ---------- Game 3: Pattern Pop ---------- */
    private suspend fun runPatternGame(token: Long) {
        val maxPuzzles = 15
        for (n in 1..maxPuzzles) {
            if (!isAlive(token)) return
            setInfo(token, tr("pattern.puzzle", mapOf("n" to n, "max" to maxPuzzles)))
            val sk = currentSkill("pattern")
            val p = PatternGenerator.generate(sk)
            say(token, tr("pattern.say"))
            setStage(token, StageState.Pattern(p))
            val timeMs = max(6000L, (18000.0 - sk * 1100.0).toLong())
            val keepGoing = askTimedOption(
                token = token,
                answerIndex = p.answerIndex,
                timeMs = timeMs,
                yesMsg = tr("msg.yes"),
                slowMsg = tr("msg.timesUp"),
                noMsg = tr("msg.notQuite"),
                holdOkMs = 600L,
                holdNoMs = 1300L,
            ) { sel ->
                setStage(token, StageState.Pattern(p, selectedIndex = sel, revealAnswer = true))
            }
            if (!keepGoing) return
        }
        if (isAlive(token)) finishRun(token)
    }

    /* ---------- Game 4: Star Catcher ---------- */
    private suspend fun runCatchGame(token: Long) {
        val duration = 60.0
        var rule = "⭐"
        var tLeft = duration
        var spawnTimer = 0.4
        var ruleTimer = 12.0
        var shownSec = -1
        var nextItemId = 1L
        var nextPopupId = 1L
        var shakeNonce = 0

        val items = mutableListOf<FallingItem>()
        val popups = mutableListOf<Pair<CatchPopup, Long>>() // popup -> expireAtMs

        say(token, tr("catch.sayStart"))
        setStage(token, StageState.Catch(rule, emptyList(), emptyList(), shakeNonce))

        catchTapHandler = { itemId ->
            if (isAlive(token)) {
                val idx = items.indexOfFirst { it.id == itemId }
                if (idx >= 0) {
                    val tapped = items.removeAt(idx)
                    val nowMs = SystemClock.elapsedRealtime()
                    if (tapped.emoji == rule) {
                        val pts = scoreGood(token)
                        popups.add(
                            CatchPopup(nextPopupId++, tapped.xFraction, tapped.yFraction, "+$pts", true) to (nowMs + 700L)
                        )
                    } else {
                        popups.add(
                            CatchPopup(
                                nextPopupId++,
                                tapped.xFraction,
                                tapped.yFraction,
                                if (tapped.emoji == "💣") "💥" else "✖",
                                false,
                            ) to (nowMs + 700L)
                        )
                        shakeNonce++
                        scoreBad(token)
                    }
                    setStage(token, StageState.Catch(rule, items.toList(), popups.map { it.first }, shakeNonce))
                }
            }
        }

        var lastElapsed = SystemClock.elapsedRealtime()
        while (isAlive(token)) {
            delay(16L)
            if (!isAlive(token)) break
            val now = SystemClock.elapsedRealtime()
            val dt = min(0.05, (now - lastElapsed) / 1000.0)
            lastElapsed = now

            val sk = currentSkill("catch")
            tLeft -= dt
            spawnTimer -= dt

            if (sk >= 5) {
                ruleTimer -= dt
                if (ruleTimer <= 0) {
                    rule = if (rule == "⭐") "💎" else "⭐"
                    ruleTimer = 12.0
                    say(token, tr("catch.saySwitch", mapOf("item" to rule)), BannerStyle.WARN)
                    sound.sfx(SfxKind.SOFT)
                }
            } else if (rule != "⭐") {
                rule = "⭐"
                say(token, tr("catch.sayStart"))
            }

            if (spawnTimer <= 0) {
                spawnTimer = max(0.4, 1.1 - sk * 0.07) * (0.8 + Random.nextDouble() * 0.4)
                val bombP = min(0.5, 0.22 + sk * 0.03)
                val emoji = when {
                    Random.nextDouble() < bombP -> "💣"
                    sk >= 5 && Random.nextDouble() < 0.35 -> if (rule == "⭐") "💎" else "⭐"
                    else -> rule
                }
                val fallDurationSec = max(1.3, 3.8 - sk * 0.22)
                items.add(
                    FallingItem(
                        id = nextItemId++,
                        emoji = emoji,
                        xFraction = Random.nextFloat().coerceIn(0.02f, 0.98f),
                        yFraction = -0.14f,
                        speedFracPerSec = (1.18 / fallDurationSec).toFloat(),
                    )
                )
            }

            val iter = items.listIterator()
            while (iter.hasNext()) {
                val it = iter.next()
                val nextY = it.yFraction + (it.speedFracPerSec * dt).toFloat()
                if (nextY > 1.02f) {
                    iter.remove()
                    if (it.emoji == rule) scoreSoft(token)
                } else {
                    iter.set(it.copy(yFraction = nextY))
                }
            }

            popups.removeAll { it.second <= now }

            val sec = max(0, ceil(tLeft).toInt())
            if (sec != shownSec) {
                shownSec = sec
                setInfo(token, tr("catch.timer", mapOf("sec" to sec)))
            }

            _uiState.update { st ->
                st.copy(
                    run = st.run?.copy(
                        timerProgress = (max(0.0, tLeft) / duration).toFloat(),
                        timerLow = tLeft < 10.0,
                        stage = StageState.Catch(rule, items.toList(), popups.map { it.first }, shakeNonce),
                    )
                )
            }

            if (tLeft <= 0) {
                catchTapHandler = null
                finishRun(token)
                return
            }
        }
        catchTapHandler = null
    }

    /* ---------- Game 5: Odd One Out ---------- */
    private suspend fun runOddGame(token: Long) {
        val maxRounds = 15
        for (n in 1..maxRounds) {
            if (!isAlive(token)) return
            setInfo(token, tr("odd.round", mapOf("n" to n, "max" to maxRounds)))
            val sk = currentSkill("odd")
            val q = OddGenerator.generate(sk, lang())
            say(token, tr("odd.say"))
            setStage(token, StageState.Odd(q))
            val timeMs = max(4500L, (5000 + q.cells * 250 - (sk * 150.0).roundToInt()).toLong())
            val keepGoing = askTimedOption(
                token = token,
                answerIndex = q.oddIndex,
                timeMs = timeMs,
                yesMsg = null,
                slowMsg = tr("msg.timesUp"),
                noMsg = tr("msg.notThatOne"),
                holdOkMs = 450L,
                holdNoMs = 1100L,
            ) { sel ->
                setStage(token, StageState.Odd(q, selectedIndex = sel, revealAnswer = true))
            }
            if (!keepGoing) return
        }
        if (isAlive(token)) finishRun(token)
    }

    /* ---------- Game 6: Mirror Match ---------- */
    private suspend fun runMirrorGame(token: Long) {
        val maxPuzzles = 15
        for (n in 1..maxPuzzles) {
            if (!isAlive(token)) return
            setInfo(token, tr("mirror.puzzle", mapOf("n" to n, "max" to maxPuzzles)))
            val sk = currentSkill("mirror")
            val pz = MirrorGenerator.generate(sk)
            say(token, tr("mirror.say"))
            setStage(token, StageState.Mirror(pz))
            val timeMs = max(6000L, (20000.0 - sk * 1000.0).toLong())
            val keepGoing = askTimedOption(
                token = token,
                answerIndex = pz.answerIndex,
                timeMs = timeMs,
                yesMsg = tr("msg.yes"),
                slowMsg = tr("msg.timesUp"),
                noMsg = tr("msg.notQuite"),
                holdOkMs = 600L,
                holdNoMs = 1300L,
            ) { sel ->
                setStage(token, StageState.Mirror(pz, selectedIndex = sel, revealAnswer = true))
            }
            if (!keepGoing) return
        }
        if (isAlive(token)) finishRun(token)
    }

    /* ---------- Game 7: Number Dash ---------- */
    private suspend fun runMathGame(token: Long) {
        val maxSums = 20
        for (n in 1..maxSums) {
            if (!isAlive(token)) return
            setInfo(token, tr("math.sum", mapOf("n" to n, "max" to maxSums)))
            val sk = currentSkill("math")
            val m = MathGenerator.generate(sk)
            say(token, tr("math.say"))
            setStage(token, StageState.Math(m))
            val timeMs = max(3500L, (9000.0 - sk * 450.0).toLong())
            val keepGoing = askTimedOption(
                token = token,
                answerIndex = m.answerIndex,
                timeMs = timeMs,
                yesMsg = null,
                slowMsg = tr("msg.tooSlow"),
                noMsg = tr("msg.oops"),
                holdOkMs = 400L,
                holdNoMs = 1000L,
            ) { sel ->
                setStage(token, StageState.Math(m, selectedIndex = sel, revealAnswer = true))
            }
            if (!keepGoing) return
        }
        if (isAlive(token)) finishRun(token)
    }

    /* ---------- Game 8: Light Switch ---------- */
    private suspend fun runLightsGame(token: Long) {
        val maxPuzzles = 10
        for (q in 1..maxPuzzles) {
            if (!isAlive(token)) return
            val sk = currentSkill("lights")
            val pz = LightsGenerator.generate(sk)
            val board = pz.board.toMutableList()
            var budget = pz.k + 2

            fun updateInfo() = setInfo(
                token,
                tr("lights.info", mapOf("n" to q, "max" to maxPuzzles, "budget" to budget)),
            )
            updateInfo()
            say(token, tr("lights.say"))
            setStage(token, StageState.Lights(pz.n, board.toList(), locked = false))

            val ms = 20000L + pz.k * 4000L
            val resultDeferred = CompletableDeferred<String>()
            startTimer(token, ms) { resultDeferred.complete("time") }

            lightsTapHandler = { idx ->
                if (isAlive(token) && !resultDeferred.isCompleted) {
                    LightsGenerator.toggle(board, idx, pz.n)
                    budget--
                    sound.beep(if (board.any { it }) 420.0 else 700.0, 0.08)
                    updateInfo()
                    setStage(token, StageState.Lights(pz.n, board.toList(), locked = false))
                    if (board.none { it }) {
                        resultDeferred.complete("win")
                    } else if (budget <= 0) {
                        resultDeferred.complete("out")
                    }
                }
            }

            val res = try {
                resultDeferred.await()
            } catch (_: Throwable) {
                return
            } finally {
                lightsTapHandler = null
                stopTimer()
            }
            if (!isAlive(token)) return
            setStage(token, StageState.Lights(pz.n, board.toList(), locked = true))

            if (res == "win") {
                scoreGood(token, pz.k * 2)
                say(token, tr("lights.win"), BannerStyle.OK)
                delay(900L)
            } else {
                say(token, if (res == "time") tr("msg.timesUp") else tr("lights.outOfTaps"), BannerStyle.BAD)
                if (scoreBad(token)) return
                delay(1300L)
            }
        }
        if (isAlive(token)) finishRun(token)
    }

    /* ---------- Game 9: Compare Clash ---------- */
    private suspend fun runCompareGame(token: Long) {
        val maxRounds = 15
        for (n in 1..maxRounds) {
            if (!isAlive(token)) return
            setInfo(token, tr("compare.round", mapOf("n" to n, "max" to maxRounds)))
            val sk = currentSkill("compare")
            val q = CompareGenerator.generate(sk)
            say(token, tr("compare.say"))
            setStage(token, StageState.Compare(q))
            val timeMs = max(7000L, (18000.0 - sk * 800.0).toLong())
            val keepGoing = askTimedOption(
                token = token,
                answerIndex = q.answerIndex,
                timeMs = timeMs,
                yesMsg = tr("msg.yes"),
                slowMsg = tr("msg.timesUp"),
                noMsg = tr("msg.notQuite"),
                holdOkMs = 550L,
                holdNoMs = 1000L,
                tipText = tr(q.tipKey, q.tipVars),
            ) { sel ->
                setStage(token, StageState.Compare(q, selectedIndex = sel, revealAnswer = true))
            }
            if (!keepGoing) return
        }
        if (isAlive(token)) finishRun(token)
    }

    /* ---------- Game 10: Ratio Rush ---------- */
    private suspend fun runRatioGame(token: Long) {
        val maxRounds = 15
        for (n in 1..maxRounds) {
            if (!isAlive(token)) return
            setInfo(token, tr("ratio.round", mapOf("n" to n, "max" to maxRounds)))
            val sk = currentSkill("ratio")
            val q = RatioGenerator.generate(sk)
            say(token, tr("ratio.say"))
            setStage(token, StageState.Ratio(q))
            val timeMs = max(8000L, (20000.0 - sk * 850.0).toLong())
            val keepGoing = askTimedOption(
                token = token,
                answerIndex = q.answerIndex,
                timeMs = timeMs,
                yesMsg = tr("msg.yes"),
                slowMsg = tr("msg.timesUp"),
                noMsg = tr("msg.notQuite"),
                holdOkMs = 550L,
                holdNoMs = 1000L,
                tipText = tr(q.tipKey, q.tipVars),
            ) { sel ->
                setStage(token, StageState.Ratio(q, selectedIndex = sel, revealAnswer = true))
            }
            if (!keepGoing) return
        }
        if (isAlive(token)) finishRun(token)
    }

    /* ---------- Game 11: Shape Sense ---------- */
    private suspend fun runGeoGame(token: Long) {
        val maxRounds = 12
        for (n in 1..maxRounds) {
            if (!isAlive(token)) return
            setInfo(token, tr("geo.round", mapOf("n" to n, "max" to maxRounds)))
            val sk = currentSkill("geo")
            val q = GeoGenerator.generate(sk)
            say(token, tr("geo.say"))
            setStage(token, StageState.Geo(q))
            val timeMs = max(8000L, (20000.0 - sk * 850.0).toLong())
            val keepGoing = askTimedOption(
                token = token,
                answerIndex = q.answerIndex,
                timeMs = timeMs,
                yesMsg = tr("msg.yes"),
                slowMsg = tr("msg.timesUp"),
                noMsg = tr("msg.notQuite"),
                holdOkMs = 550L,
                holdNoMs = 1000L,
                tipText = tr(q.tipKey, q.tipVars),
            ) { sel ->
                setStage(token, StageState.Geo(q, selectedIndex = sel, revealAnswer = true))
            }
            if (!keepGoing) return
        }
        if (isAlive(token)) finishRun(token)
    }

    /* ---------- Game 12: Power Trick ---------- */
    private suspend fun runPowerGame(token: Long) {
        val maxRounds = 15
        for (n in 1..maxRounds) {
            if (!isAlive(token)) return
            setInfo(token, tr("power.round", mapOf("n" to n, "max" to maxRounds)))
            val sk = currentSkill("power")
            val q = PowerGenerator.generate(sk)
            say(token, tr("power.say"))
            setStage(token, StageState.Power(q))
            val timeMs = max(7000L, (18000.0 - sk * 800.0).toLong())
            val keepGoing = askTimedOption(
                token = token,
                answerIndex = q.answerIndex,
                timeMs = timeMs,
                yesMsg = tr("msg.yes"),
                slowMsg = tr("msg.timesUp"),
                noMsg = tr("msg.notQuite"),
                holdOkMs = 550L,
                holdNoMs = 1000L,
                tipText = tr(q.tipKey, q.tipVars),
            ) { sel ->
                setStage(token, StageState.Power(q, selectedIndex = sel, revealAnswer = true))
            }
            if (!keepGoing) return
        }
        if (isAlive(token)) finishRun(token)
    }

    /* ---------- Word Woods shared loop (Games 13–16) ---------- */
    private suspend fun runWordGame(
        token: Long,
        gameId: String,
        roundKey: String,
        sayKey: String,
        generate: (Double, AppLang) -> WordQuestion,
    ) {
        val maxRounds = 15
        for (n in 1..maxRounds) {
            if (!isAlive(token)) return
            setInfo(token, tr(roundKey, mapOf("n" to n, "max" to maxRounds)))
            val sk = currentSkill(gameId)
            val q = generate(sk, lang())
            say(token, tr(sayKey))
            setStage(token, StageState.Word(q))
            val timeMs = max(5000L, (12000.0 - sk * 500.0).toLong())
            val keepGoing = askTimedOption(
                token = token,
                answerIndex = q.answerIndex,
                timeMs = timeMs,
                yesMsg = tr("msg.yes"),
                slowMsg = tr("msg.timesUp"),
                noMsg = tr("msg.notQuite"),
                holdOkMs = 550L,
                holdNoMs = 1000L,
            ) { sel ->
                setStage(token, StageState.Word(q, selectedIndex = sel, revealAnswer = true))
            }
            if (!keepGoing) return
        }
        if (isAlive(token)) finishRun(token)
    }

    /* ---------- Game 13: Missing Letter ---------- */
    private suspend fun runLetterGame(token: Long) =
        runWordGame(token, "letter", "letter.round", "letter.say", MissingLetterGenerator::generate)

    /* ---------- Game 14: Opposite Pairs ---------- */
    private suspend fun runOppositeGame(token: Long) =
        runWordGame(token, "opposite", "opposite.round", "opposite.say", OppositeGenerator::generate)

    /* ---------- Game 15: Odd Word Out ---------- */
    private suspend fun runOddWordGame(token: Long) =
        runWordGame(token, "oddword", "oddword.round", "oddword.say", OddWordGenerator::generate)

    /* ---------- Game 16: Synonym Match ---------- */
    private suspend fun runSynonymGame(token: Long) =
        runWordGame(token, "synonym", "synonym.round", "synonym.say", SynonymGenerator::generate)

    /* ---------- Speed Track shared loop (Arrows & Speed Match) ---------- */
    private suspend fun runSpeedRounds(
        token: Long,
        gameId: String,
        roundKey: String,
        sayKey: String,
        generate: (Double) -> SpeedQuestion,
    ) {
        val maxRounds = 20
        for (n in 1..maxRounds) {
            if (!isAlive(token)) return
            setInfo(token, tr(roundKey, mapOf("n" to n, "max" to maxRounds)))
            val sk = currentSkill(gameId)
            val q = generate(sk)
            say(token, tr(sayKey))
            setStage(token, StageState.Speed(q))
            val keepGoing = askTimedOption(
                token = token,
                answerIndex = q.answerIndex,
                timeMs = q.timeMs,
                yesMsg = tr("msg.yes"),
                slowMsg = tr("msg.timesUp"),
                noMsg = tr("msg.notQuite"),
                holdOkMs = 550L,
                holdNoMs = 1000L,
            ) { sel ->
                setStage(token, StageState.Speed(q, selectedIndex = sel, revealAnswer = true))
            }
            if (!keepGoing) return
        }
        if (isAlive(token)) finishRun(token)
    }

    /* ---------- Game 17: Arrow Rush ---------- */
    private suspend fun runArrowsGame(token: Long) =
        runSpeedRounds(token, "arrows", "arrows.round", "arrows.say", ArrowGenerator::generate)

    /* ---------- Game 18: Flash Count ---------- */
    private suspend fun runFlashGame(token: Long) {
        val maxRounds = 12
        for (n in 1..maxRounds) {
            if (!isAlive(token)) return
            setInfo(token, tr("flash.round", mapOf("n" to n, "max" to maxRounds)))
            val sk = currentSkill("flash")
            val q = FlashGenerator.generate(sk)
            say(token, tr("flash.say"))
            setStage(token, StageState.Speed(q, dotsVisible = true))
            delay(q.flashMs)
            if (!isAlive(token)) return
            setStage(token, StageState.Speed(q, dotsVisible = false))
            val keepGoing = askTimedOption(
                token = token,
                answerIndex = q.answerIndex,
                timeMs = q.timeMs,
                yesMsg = tr("msg.yes"),
                slowMsg = tr("msg.timesUp"),
                noMsg = tr("msg.notQuite"),
                holdOkMs = 550L,
                holdNoMs = 1000L,
            ) { sel ->
                setStage(token, StageState.Speed(q, selectedIndex = sel, revealAnswer = true, dotsVisible = true))
            }
            if (!keepGoing) return
        }
        if (isAlive(token)) finishRun(token)
    }

    /* ---------- Game 19: Speed Match ---------- */
    private suspend fun runMatchGame(token: Long) {
        var previous = SpeedMatchGenerator.first(currentSkill("match"))
        say(token, tr("match.first"))
        setStage(
            token,
            StageState.Speed(
                question = SpeedQuestion(
                    kind = SpeedKind.MATCH,
                    items = listOf(previous),
                    options = emptyList(),
                    answerIndex = -1,
                    timeMs = 0L,
                ),
            ),
        )
        delay(1000L)
        if (!isAlive(token)) return
        runSpeedRounds(token, "match", "match.round", "match.say") { sk ->
            SpeedMatchGenerator.next(sk, previous).also { q ->
                previous = q.items.first()
            }
        }
    }

    /* ---------- Game 20: Reaction Tap ---------- */
    private suspend fun runReactGame(token: Long) {
        val maxRounds = 8
        for (n in 1..maxRounds) {
            if (!isAlive(token)) return
            setInfo(token, tr("react.round", mapOf("n" to n, "max" to maxRounds)))
            val sk = currentSkill("react")
            val windowMs = ReactionRules.windowMs(sk)
            val tapDef = CompletableDeferred<Long>()
            var phase = ReactPhase.WAIT
            var goAt = 0L

            reactTapHandler = {
                if (isAlive(token) && !tapDef.isCompleted) {
                    when (phase) {
                        ReactPhase.WAIT -> tapDef.complete(-1L)
                        ReactPhase.GO -> tapDef.complete((SystemClock.elapsedRealtime() - goAt).coerceAtLeast(0L))
                        else -> Unit
                    }
                }
            }

            say(token, tr("react.wait"))
            setStage(token, StageState.React(ReactPhase.WAIT))
            _uiState.update { st -> st.copy(run = st.run?.copy(timerProgress = 1f, timerLow = false)) }

            val early = withTimeoutOrNull(ReactionRules.waitMs(sk)) { tapDef.await() }
            if (!isAlive(token)) {
                reactTapHandler = null
                return
            }
            if (early != null) {
                reactTapHandler = null
                setStage(token, StageState.React(ReactPhase.EARLY))
                say(token, tr("react.early"), BannerStyle.BAD)
                if (scoreBad(token)) return
                delay(1000L)
                continue
            }

            phase = ReactPhase.GO
            goAt = SystemClock.elapsedRealtime()
            say(token, tr("react.go"))
            setStage(token, StageState.React(ReactPhase.GO))
            startTimer(token, windowMs) { tapDef.complete(-2L) }

            val rt = try {
                tapDef.await()
            } catch (_: Throwable) {
                return
            } finally {
                reactTapHandler = null
                stopTimer()
            }
            if (!isAlive(token)) return

            if (rt < 0L) {
                setStage(token, StageState.React(ReactPhase.SLOW))
                say(token, tr("react.slow"), BannerStyle.BAD)
                if (scoreBad(token)) return
                delay(1000L)
            } else {
                val bonus = ReactionRules.bonus(rt, windowMs)
                scoreGood(token, bonus)
                say(token, tr("react.ms", mapOf("ms" to rt)), BannerStyle.OK)
                setStage(token, StageState.React(ReactPhase.HIT, reactMs = rt))
                delay(700L)
            }
        }
        if (isAlive(token)) finishRun(token)
    }
}
