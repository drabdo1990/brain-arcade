package com.example.core

import androidx.compose.ui.graphics.Color
import com.example.i18n.Strings
import com.example.ui.theme.BrainArcadeColors
import java.text.DateFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.floor
import kotlin.math.roundToInt

data class ZoneDef(
    val id: String,
    val icon: String,
    val nameKey: String,
    val blurbKey: String,
    val accent: (BrainArcadeColors) -> Color,
)

data class GameDef(
    val id: String,
    val zoneId: String,
    val icon: String,
    val color: Color,
    val nameKey: String,
    val trainsKey: String,
    val howKey: String,
)

data class ZoneStats(
    val total: Int,
    val played: Int,
    val level: Int?,
)

object GameRegistry {
    val zones: List<ZoneDef> = listOf(
        ZoneDef("memory", "🏝️", "zone.memory.name", "zone.memory.blurb") { it.zoneMemory },
        ZoneDef("focus", "🌲", "zone.focus.name", "zone.focus.blurb") { it.zoneFocus },
        ZoneDef("logic", "⛰️", "zone.logic.name", "zone.logic.blurb") { it.zoneLogic },
        ZoneDef("words", "🌳", "zone.words.name", "zone.words.blurb") { it.zoneWords },
        ZoneDef("speed", "🏁", "zone.speed.name", "zone.speed.blurb") { it.zoneSpeed },
    )

    val games: List<GameDef> = listOf(
        GameDef("mem", "memory", "🎹", Color(0xFF7C5CFF), "game.mem.name", "game.mem.trains", "game.mem.how"),
        GameDef("clash", "focus", "🎨", Color(0xFF22D3EE), "game.clash.name", "game.clash.trains", "game.clash.how"),
        GameDef("pattern", "logic", "🧩", Color(0xFF34D399), "game.pattern.name", "game.pattern.trains", "game.pattern.how"),
        GameDef("catch", "focus", "⭐", Color(0xFFFBBF24), "game.catch.name", "game.catch.trains", "game.catch.how"),
        GameDef("odd", "focus", "🔍", Color(0xFFF43F5E), "game.odd.name", "game.odd.trains", "game.odd.how"),
        GameDef("mirror", "memory", "🪞", Color(0xFFE879F9), "game.mirror.name", "game.mirror.trains", "game.mirror.how"),
        GameDef("math", "logic", "🔢", Color(0xFFF97316), "game.math.name", "game.math.trains", "game.math.how"),
        GameDef("lights", "logic", "💡", Color(0xFF84CC16), "game.lights.name", "game.lights.trains", "game.lights.how"),
        GameDef("compare", "logic", "⚖️", Color(0xFF06B6D4), "game.compare.name", "game.compare.trains", "game.compare.how"),
        GameDef("ratio", "logic", "🥧", Color(0xFF14B8A6), "game.ratio.name", "game.ratio.trains", "game.ratio.how"),
        GameDef("geo", "logic", "📐", Color(0xFF6366F1), "game.geo.name", "game.geo.trains", "game.geo.how"),
        GameDef("power", "logic", "⚡", Color(0xFFF59E0B), "game.power.name", "game.power.trains", "game.power.how"),
        GameDef("letter", "words", "🔤", Color(0xFF0EA5E9), "game.letter.name", "game.letter.trains", "game.letter.how"),
        GameDef("opposite", "words", "↔️", Color(0xFFE11D48), "game.opposite.name", "game.opposite.trains", "game.opposite.how"),
        GameDef("oddword", "words", "🧺", Color(0xFFA855F7), "game.oddword.name", "game.oddword.trains", "game.oddword.how"),
        GameDef("synonym", "words", "🤝", Color(0xFF65A30D), "game.synonym.name", "game.synonym.trains", "game.synonym.how"),
        GameDef("arrows", "speed", "🏹", Color(0xFF2563EB), "game.arrows.name", "game.arrows.trains", "game.arrows.how"),
        GameDef("flash", "speed", "👀", Color(0xFFEC4899), "game.flash.name", "game.flash.trains", "game.flash.how"),
        GameDef("match", "speed", "🔁", Color(0xFF059669), "game.match.name", "game.match.trains", "game.match.how"),
        GameDef("react", "speed", "🎯", Color(0xFFB45309), "game.react.name", "game.react.trains", "game.react.how"),
    )

    fun zoneById(id: String): ZoneDef? = zones.find { it.id == id }
    fun gameById(id: String): GameDef? = games.find { it.id == id }
    fun gamesIn(zoneId: String): List<GameDef> = games.filter { it.zoneId == zoneId }

    fun zoneStats(zoneId: String, save: SaveData): ZoneStats {
        val list = gamesIn(zoneId)
        if (list.isEmpty()) return ZoneStats(0, 0, null)
        var played = 0
        var sum = 0.0
        for (g in list) {
            if ((save.runs[g.id] ?: 0) > 0) played++
            sum += save.skill[g.id] ?: 3.5
        }
        return ZoneStats(list.size, played, floor(sum / list.size).toInt())
    }

    fun zoneStatsText(stats: ZoneStats, lang: AppLang): String = when {
        stats.total == 0 -> Strings.t(lang, "zone.soon")
        stats.played == 0 -> Strings.t(lang, "zone.new")
        else -> Strings.t(
            lang,
            "zone.stats",
            mapOf("lv" to (stats.level ?: 1), "played" to stats.played, "total" to stats.total),
        )
    }
}

data class DayActivity(
    val dayKey: String,
    val timestamp: Long,
    val seconds: Int,
    val weekdayShort: String,
    val isToday: Boolean,
)

data class GameProgressItem(
    val game: GameDef,
    val level: Int,
    val skill: Double,
    val best: Int,
    val runs: Int,
    val accuracy: Int?,
    val trend: Double?,
    val points: List<Double>,
)

data class ProgressSnapshot(
    val totalRuns: Int,
    val totalSec: Int,
    val days: List<DayActivity>,
    val streak: Int,
    val recentAvg: Int?,
    val games: List<GameProgressItem>,
    val recentLogs: List<RunLogEntry>,
)

object ProgressCalculator {
    private fun dayKey(ts: Long): String {
        val cal = Calendar.getInstance().apply { timeInMillis = ts }
        return "${cal.get(Calendar.YEAR)}-${cal.get(Calendar.MONTH)}-${cal.get(Calendar.DAY_OF_MONTH)}"
    }

    fun localeFor(lang: AppLang): Locale = if (lang == AppLang.AR) Locale("ar") else Locale.getDefault()

    fun formatDuration(sec: Int, lang: AppLang): String = when {
        sec <= 0 -> "—"
        sec < 90 -> Strings.t(lang, "prog.sec", mapOf("n" to sec))
        else -> Strings.t(lang, "prog.min", mapOf("n" to (sec / 60.0).roundToInt()))
    }

    fun formatWhen(ts: Long, lang: AppLang): String {
        val loc = localeFor(lang)
        val dateFmt = SimpleDateFormat("MMM d", loc)
        val timeFmt = SimpleDateFormat("HH:mm", loc)
        val d = Date(ts)
        return "${dateFmt.format(d)} ${timeFmt.format(d)}"
    }

    fun compute(save: SaveData, lang: AppLang): ProgressSnapshot {
        val loc = localeFor(lang)
        val now = System.currentTimeMillis()
        val log = save.log
        val totalRuns = save.runs.values.sum()
        val totalSec = log.sumOf { it.durationSec }

        val weekdayFmt = SimpleDateFormat("EEE", loc)
        val dayBuckets = (6 downTo 0).map { i ->
            val ts = now - i * 86_400_000L
            Triple(dayKey(ts), ts, i == 0)
        }
        val secByDay = mutableMapOf<String, Int>()
        for (e in log) {
            val k = dayKey(e.timestamp)
            secByDay[k] = (secByDay[k] ?: 0) + e.durationSec
        }
        val days = dayBuckets.map { (k, ts, isToday) ->
            DayActivity(
                dayKey = k,
                timestamp = ts,
                seconds = secByDay[k] ?: 0,
                weekdayShort = weekdayFmt.format(Date(ts)),
                isToday = isToday,
            )
        }

        val playedDays = log.map { dayKey(it.timestamp) }.toSet()
        var streak = 0
        var cursor = now
        if (!playedDays.contains(dayKey(cursor))) cursor -= 86_400_000L
        while (playedDays.contains(dayKey(cursor))) {
            streak++
            cursor -= 86_400_000L
        }

        val last20 = log.takeLast(20)
        val recentAvg = if (last20.isNotEmpty()) {
            last20.map { it.accuracy }.average().roundToInt()
        } else null

        val games = GameRegistry.games.map { g ->
            val gLogs = log.filter { it.gameId == g.id }
            val recent12 = gLogs.takeLast(12)
            val last5 = gLogs.takeLast(5)
            val sk = save.skill[g.id] ?: 3.5
            GameProgressItem(
                game = g,
                level = floor(sk).toInt(),
                skill = sk,
                best = save.best[g.id] ?: 0,
                runs = save.runs[g.id] ?: 0,
                accuracy = if (last5.isNotEmpty()) last5.map { it.accuracy }.average().roundToInt() else null,
                trend = if (recent12.size >= 2) recent12.last().level - recent12.first().level else null,
                points = recent12.map { it.level },
            )
        }

        return ProgressSnapshot(
            totalRuns = totalRuns,
            totalSec = totalSec,
            days = days,
            streak = streak,
            recentAvg = recentAvg,
            games = games,
            recentLogs = log.takeLast(8).reversed(),
        )
    }

    fun summaryText(save: SaveData, lang: AppLang): String {
        val snap = compute(save, lang)
        val dateStr = DateFormat.getDateInstance(DateFormat.SHORT, localeFor(lang)).format(Date())
        val lines = mutableListOf(
            Strings.t(lang, "summary.header", mapOf("date" to dateStr)),
            Strings.t(
                lang,
                "summary.stats",
                mapOf(
                    "totalRuns" to snap.totalRuns,
                    "time" to formatDuration(snap.totalSec, lang),
                    "streak" to snap.streak,
                    "avg" to (snap.recentAvg?.let { "$it%" } ?: Strings.t(lang, "summary.na")),
                ),
            ),
            "",
        )
        for (item in snap.games) {
            val gName = Strings.t(lang, item.game.nameKey)
            if (item.runs > 0) {
                lines.add(
                    Strings.t(
                        lang,
                        "summary.game",
                        mapOf(
                            "name" to gName,
                            "trains" to Strings.t(lang, item.game.trainsKey),
                            "level" to item.level,
                            "best" to item.best,
                            "runs" to item.runs,
                            "acc" to (item.accuracy?.let { "$it%" } ?: Strings.t(lang, "summary.na")),
                        ),
                    )
                )
            } else {
                lines.add(Strings.t(lang, "summary.gameUnplayed", mapOf("name" to gName)))
            }
        }
        lines.add("")
        lines.add(Strings.t(lang, "summary.footer"))
        return lines.joinToString("\n")
    }
}
