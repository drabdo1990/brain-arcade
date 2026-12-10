package com.example.core

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.util.Locale
import kotlin.math.abs

enum class ThemeMode(val key: String) {
    LIGHT("light"),
    DARK("dark"),
    SYSTEM("system");

    companion object {
        fun fromKey(k: String?): ThemeMode = entries.find { it.key == k } ?: SYSTEM
    }
}

enum class AppLang(val key: String) {
    EN("en"),
    AR("ar");

    companion object {
        fun fromKey(k: String?): AppLang = if (k == "ar") AR else EN
        fun deviceDefault(): AppLang =
            if (Locale.getDefault().language.lowercase(Locale.ROOT).startsWith("ar")) AR else EN
    }
}

enum class StartLevel(val key: String, val skill: Double) {
    EASY("easy", 1.5),
    MEDIUM("medium", 3.5),
    HARD("hard", 7.0);

    companion object {
        fun fromSkill(sk: Double): StartLevel =
            entries.minByOrNull { abs(it.skill - sk) } ?: MEDIUM
    }
}

data class RunLogEntry(
    val timestamp: Long,
    val gameId: String,
    val score: Int,
    val accuracy: Int,
    val level: Double,
    val durationSec: Int,
)

data class SaveData(
    val lang: AppLang,
    val skill: Map<String, Double>,
    val best: Map<String, Int>,
    val runs: Map<String, Int>,
    val seen: Set<String>,
    val sound: Boolean,
    val theme: ThemeMode,
    val log: List<RunLogEntry>,
)

class GameStore(context: Context) {
    private val prefs = context.getSharedPreferences("brain_arcade_prefs", Context.MODE_PRIVATE)
    private val key = "brainarcade.v1"

    fun defaultSave(lang: AppLang = AppLang.deviceDefault()): SaveData {
        val ids = GameRegistry.games.map { it.id }
        return SaveData(
            lang = lang,
            skill = ids.associateWith { 3.5 },
            best = ids.associateWith { 0 },
            runs = ids.associateWith { 0 },
            seen = emptySet(),
            sound = true,
            theme = ThemeMode.SYSTEM,
            log = emptyList(),
        )
    }

    fun load(): SaveData {
        val d = defaultSave()
        val raw = prefs.getString(key, null) ?: return d
        return try {
            val obj = JSONObject(raw)
            val lang = AppLang.fromKey(obj.optString("lang", d.lang.key))
            val sound = obj.optBoolean("sound", true)
            val theme = ThemeMode.fromKey(obj.optString("theme", "system"))

            val skillMap = d.skill.toMutableMap()
            obj.optJSONObject("skill")?.let { s ->
                skillMap.keys.forEach { id ->
                    if (s.has(id)) skillMap[id] = s.optDouble(id, 3.5).coerceIn(1.0, 14.0)
                }
            }

            val bestMap = d.best.toMutableMap()
            obj.optJSONObject("best")?.let { b ->
                bestMap.keys.forEach { id ->
                    if (b.has(id)) bestMap[id] = b.optInt(id, 0).coerceAtLeast(0)
                }
            }

            val runsMap = d.runs.toMutableMap()
            obj.optJSONObject("runs")?.let { r ->
                runsMap.keys.forEach { id ->
                    if (r.has(id)) runsMap[id] = r.optInt(id, 0).coerceAtLeast(0)
                }
            }

            val seenSet = mutableSetOf<String>()
            obj.optJSONObject("seen")?.let { sn ->
                val it = sn.keys()
                while (it.hasNext()) {
                    val k = it.next()
                    if (sn.optBoolean(k, false)) seenSet.add(k)
                }
            }

            val logs = mutableListOf<RunLogEntry>()
            obj.optJSONArray("log")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val e = arr.optJSONObject(i) ?: continue
                    logs.add(
                        RunLogEntry(
                            timestamp = e.optLong("t", System.currentTimeMillis()),
                            gameId = e.optString("g", ""),
                            score = e.optInt("s", 0),
                            accuracy = e.optInt("a", 0),
                            level = e.optDouble("l", 3.5),
                            durationSec = e.optInt("m", 1),
                        )
                    )
                }
            }

            SaveData(
                lang = lang,
                skill = skillMap,
                best = bestMap,
                runs = runsMap,
                seen = seenSet,
                sound = sound,
                theme = theme,
                log = logs.takeLast(300),
            )
        } catch (_: Throwable) {
            d
        }
    }

    fun persist(data: SaveData) {
        try {
            val root = JSONObject().apply {
                put("v", 2)
                put("lang", data.lang.key)
                put("sound", data.sound)
                put("theme", data.theme.key)
                put("skill", JSONObject().apply {
                    data.skill.forEach { (k, v) -> put(k, v) }
                })
                put("best", JSONObject().apply {
                    data.best.forEach { (k, v) -> put(k, v) }
                })
                put("runs", JSONObject().apply {
                    data.runs.forEach { (k, v) -> put(k, v) }
                })
                put("seen", JSONObject().apply {
                    data.seen.forEach { k -> put(k, true) }
                })
                put("log", JSONArray().apply {
                    data.log.takeLast(300).forEach { e ->
                        put(JSONObject().apply {
                            put("t", e.timestamp)
                            put("g", e.gameId)
                            put("s", e.score)
                            put("a", e.accuracy)
                            put("l", e.level)
                            put("m", e.durationSec)
                        })
                    }
                })
            }
            prefs.edit().putString(key, root.toString()).apply()
        } catch (_: Throwable) {
        }
    }
}
