package com.example.games

import androidx.compose.ui.graphics.Color
import com.example.core.AppLang
import kotlin.math.abs
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.random.Random

object GameUtil {
    fun rnd(a: Int, b: Int): Int = if (b <= a) a else Random.nextInt(a, b + 1)
    fun <T> pick(list: List<T>): T = list[Random.nextInt(list.size)]
    fun <T> shuffle(list: List<T>): List<T> = list.shuffled(Random)

    fun numOpts(ans: Int, step: Int): List<Int> {
        val set = linkedSetOf(ans)
        val offsets = shuffle(listOf(1, -1, 2, -2, 3, -3, 5, -5, 10, -10, step, -step).filter { it != 0 })
        for (o in offsets) {
            if (set.size >= 4) break
            val v = ans + o
            if (v >= 0 || ans < 0) set.add(v)
        }
        var e = 1
        while (set.size < 4) {
            set.add(ans + e * 7)
            e++
        }
        return shuffle(set.toList())
    }
}

/* ---------- Color Clash ---------- */
data class ClashColor(
    val en: String,
    val ar: String,
    val color: Color,
    val symbol: String,
)

enum class ClashRule { INK, WORD }

data class ClashQuestion(
    val k: Int,
    val rule: ClashRule,
    val word: ClashColor,
    val ink: ClashColor,
    val order: List<ClashColor>,
    val answerIndex: Int,
)

object ClashGenerator {
    val colors = listOf(
        ClashColor("RED", "أحمر", Color(0xFFEF4444), "●"),
        ClashColor("BLUE", "أزرق", Color(0xFF3B82F6), "■"),
        ClashColor("GREEN", "أخضر", Color(0xFF22C55E), "▲"),
        ClashColor("YELLOW", "أصفر", Color(0xFFFACC15), "◆"),
        ClashColor("PURPLE", "بنفسجي", Color(0xFFA855F7), "★"),
    )

    fun generate(sk: Double, prevRule: ClashRule, prevLeft: Int): Triple<ClashQuestion, ClashRule, Int> {
        val k = when {
            sk < 3 -> 3
            sk < 6 -> 4
            else -> 5
        }
        val cols = colors.take(k)
        var rule = prevRule
        var left = prevLeft
        if (sk < 4) {
            rule = ClashRule.INK
            left = 0
        } else {
            if (left <= 0) {
                rule = if (rule == ClashRule.INK) ClashRule.WORD else ClashRule.INK
                left = GameUtil.rnd(3, 5)
            }
            left--
        }
        val cong = max(0.05, 0.5 - sk * 0.05)
        val word = GameUtil.pick(cols)
        val ink = if (Random.nextDouble() < cong) word else GameUtil.pick(cols.filter { it != word })
        val order = GameUtil.shuffle(cols)
        val target = if (rule == ClashRule.INK) ink else word
        val q = ClashQuestion(
            k = k,
            rule = rule,
            word = word,
            ink = ink,
            order = order,
            answerIndex = order.indexOf(target),
        )
        return Triple(q, rule, left)
    }
}

/* ---------- Pattern Pop ---------- */
data class PatternPuzzle(
    val shown: List<String>,
    val answer: String,
    val options: List<String>,
) {
    val answerIndex: Int get() = options.indexOf(answer)
}

object PatternGenerator {
    private val SYM = listOf("🔴", "🟦", "🔺", "⭐", "🟢", "🟣", "🔶", "🍀")
    private val ARW = listOf("↑", "↗", "→", "↘", "↓", "↙", "←", "↖")

    private fun num(shown: List<Int>, ans: Int, step: Int): PatternPuzzle = PatternPuzzle(
        shown = shown.map { it.toString() },
        answer = ans.toString(),
        options = GameUtil.numOpts(ans, step).map { it.toString() },
    )

    private fun genAdd(sk: Double): PatternPuzzle {
        val maxStep = when {
            sk < 3 -> 5
            sk < 6 -> 9
            else -> 14
        }
        val sign = if (sk >= 5 && Random.nextDouble() < 0.4) -1 else 1
        val step = GameUtil.rnd(2, maxStep) * sign
        val st = if (step < 0) GameUtil.rnd(40, 90) else GameUtil.rnd(1, 20)
        val s = (0..4).map { st + step * it }
        return num(s.take(4), s[4], abs(step))
    }

    private fun genAltAdd(): PatternPuzzle {
        val a = GameUtil.rnd(1, 5)
        val b = GameUtil.rnd(2, 8)
        var v = GameUtil.rnd(1, 15)
        val s = mutableListOf(v)
        for (i in 0 until 5) {
            v += if (i % 2 == 1) b else a
            s.add(v)
        }
        return num(s.take(5), s[5], max(a, b))
    }

    private fun genMul(sk: Double): PatternPuzzle {
        val m = if (sk < 5) 2 else GameUtil.pick(listOf(2, 3))
        val st = GameUtil.rnd(1, if (m == 2) 5 else 3)
        val s = (0..4).map { i -> st * m.toDouble().pow(i).toInt() }
        return num(s.take(4), s[4], s[3])
    }

    private fun genSquare(): PatternPuzzle {
        val k = GameUtil.rnd(1, 5)
        val s = (0..4).map { i -> (k + i) * (k + i) }
        return num(s.take(4), s[4], 2 * (k + 4) + 1)
    }

    private fun genTri(): PatternPuzzle {
        val k = GameUtil.rnd(1, 3)
        fun tri(n: Int) = n * (n + 1) / 2
        val s = (0..4).map { i -> tri(k + i) }
        return num(s.take(4), s[4], k + 4)
    }

    private fun genFib(): PatternPuzzle {
        val s = mutableListOf(GameUtil.rnd(1, 4), GameUtil.rnd(1, 5))
        while (s.size < 6) s.add(s[s.size - 1] + s[s.size - 2])
        return num(s.take(5), s[5], s[4])
    }

    private fun genInter(): PatternPuzzle {
        val a = GameUtil.rnd(1, 10)
        val sa = GameUtil.rnd(1, 4)
        val b = GameUtil.rnd(25, 45)
        val sb = -GameUtil.rnd(1, 4)
        val s = (0..5).map { i -> if (i % 2 == 1) b + sb * ((i - 1) / 2) else a + sa * (i / 2) }
        return num(s.take(5), s[5], abs(sb))
    }

    private fun genShape(sk: Double): PatternPuzzle {
        val pool = when {
            sk < 2 -> listOf("AB", "AAB")
            sk < 5 -> listOf("AAB", "ABB", "ABC", "AB")
            else -> listOf("ABC", "ABCB", "AABC", "ABAC", "ABCC", "AABB")
        }
        val pat = GameUtil.pick(pool)
        val u = pat.length
        val syms = GameUtil.shuffle(SYM)
        val map = mutableMapOf<Char, String>()
        pat.toSet().forEachIndexed { i, ch -> map[ch] = syms[i] }
        val full = (0 until u * 4).map { i -> map[pat[i % u]]!! }
        val cnt = if (u <= 3) u * 3 - 1 else u * 2 - 1
        val shown = full.take(cnt)
        val answer = full[cnt]
        val opts = shown.distinct().toMutableList()
        for (s in syms) {
            if (opts.size >= 4) break
            if (!opts.contains(s)) opts.add(s)
        }
        return PatternPuzzle(shown, answer, GameUtil.shuffle(opts))
    }

    private fun genRotate(sk: Double): PatternPuzzle {
        val st = (if (sk < 7) 2 else 1) * (if (Random.nextDouble() < 0.5) 1 else -1)
        val s0 = GameUtil.rnd(0, 7)
        fun at(i: Int) = ARW[((s0 + st * i) % 8 + 8) % 8]
        val answer = at(4)
        val opts = mutableListOf(answer)
        for (d in GameUtil.shuffle(ARW)) {
            if (opts.size >= 4) break
            if (!opts.contains(d)) opts.add(d)
        }
        return PatternPuzzle((0..3).map(::at), answer, GameUtil.shuffle(opts))
    }

    private val types = listOf(
        Triple("shape", 1.0, 14.0),
        Triple("add", 1.0, 9.0),
        Triple("rotate", 3.0, 14.0),
        Triple("altadd", 2.0, 14.0),
        Triple("mul", 3.0, 14.0),
        Triple("square", 4.0, 14.0),
        Triple("tri", 5.0, 14.0),
        Triple("fib", 5.0, 14.0),
        Triple("inter", 6.0, 14.0),
    )

    fun generate(sk: Double): PatternPuzzle {
        val eligible = types.filter { sk >= it.second && sk <= it.third }.map { it.first }
        return when (GameUtil.pick(eligible)) {
            "shape" -> genShape(sk)
            "add" -> genAdd(sk)
            "rotate" -> genRotate(sk)
            "altadd" -> genAltAdd()
            "mul" -> genMul(sk)
            "square" -> genSquare()
            "tri" -> genTri()
            "fib" -> genFib()
            else -> genInter()
        }
    }
}

/* ---------- Odd One Out ---------- */
data class OddQuestion(
    val n: Int,
    val cells: Int,
    val base: String,
    val odd: String,
    val oddIndex: Int,
)

object OddGenerator {
    private val easy = listOf("🍎" to "🍌", "🐶" to "🐱", "⭐" to "🌙", "🚗" to "🚲", "🔴" to "🔵", "🌞" to "🌧️")
    private val mid = listOf("🔴" to "🟠", "🔵" to "🟣", "🙂" to "🙃", "🐟" to "🐠", "🍎" to "🍅", "🟩" to "🟢", "🕐" to "🕑")
    private val hard = listOf("b" to "d", "p" to "q", "O" to "Q", "E" to "F", "6" to "9", "2" to "5", "M" to "W", "u" to "n", "0" to "O")
    private val hardAr = listOf(
        "ب" to "ت", "ت" to "ث", "ج" to "ح", "ح" to "خ", "د" to "ذ",
        "ر" to "ز", "س" to "ش", "ص" to "ض", "ط" to "ظ", "ع" to "غ", "ف" to "ق",
    )

    fun generate(sk: Double, lang: AppLang): OddQuestion {
        val n = when {
            sk < 3 -> 3
            sk < 6 -> 4
            sk < 10 -> 5
            else -> 6
        }
        val cells = n * n
        val pool = when {
            sk < 4 -> easy
            sk < 8 -> mid
            lang == AppLang.AR -> hardAr
            else -> hard
        }
        val pair = GameUtil.pick(pool)
        val flip = Random.nextDouble() < 0.5
        val base = if (flip) pair.second else pair.first
        val odd = if (flip) pair.first else pair.second
        val oi = GameUtil.rnd(0, cells - 1)
        return OddQuestion(n, cells, base, odd, oi)
    }
}

/* ---------- Mirror Match ---------- */
data class MirrorOption(
    val cells: List<Boolean>,
    val isCorrect: Boolean,
)

data class MirrorPuzzle(
    val g: Int,
    val target: List<Boolean>,
    val options: List<MirrorOption>,
) {
    val answerIndex: Int get() = options.indexOfFirst { it.isCorrect }
}

object MirrorGenerator {
    fun rot(p: List<Boolean>, g: Int): List<Boolean> {
        val r = BooleanArray(g * g)
        for (y in 0 until g) {
            for (x in 0 until g) {
                r[x * g + (g - 1 - y)] = p[y * g + x]
            }
        }
        return r.toList()
    }

    fun mir(p: List<Boolean>, g: Int): List<Boolean> {
        val r = BooleanArray(g * g)
        for (y in 0 until g) {
            for (x in 0 until g) {
                r[y * g + (g - 1 - x)] = p[y * g + x]
            }
        }
        return r.toList()
    }

    fun rotN(p: List<Boolean>, g: Int, k: Int): List<Boolean> {
        var cur = p
        repeat(k) { cur = rot(cur, g) }
        return cur
    }

    fun pkey(p: List<Boolean>): String = p.joinToString("") { if (it) "1" else "0" }

    private fun chiral(g: Int, cnt: Int): List<Boolean> {
        val allIdx = (0 until g * g).toList()
        for (t in 0 until 600) {
            val arr = BooleanArray(g * g)
            val takeCnt = (cnt + if (t > 300) 1 else 0).coerceAtMost(g * g)
            GameUtil.shuffle(allIdx).take(takeCnt).forEach { arr[it] = true }
            val p = arr.toList()
            val rs = (0..3).map { k -> pkey(rotN(p, g, k)) }
            if (rs.toSet().size < 4 || rs.contains(pkey(mir(p, g)))) continue
            return p
        }
        val fallback = listOf(true, true, false, false, true, false, false, false, false)
        return (fallback.take(g * g) + List(max(0, g * g - 9)) { false })
    }

    fun generate(sk: Double): MirrorPuzzle {
        val g = when {
            sk < 4 -> 3
            sk < 9 -> 4
            else -> 5
        }
        val cnt = when (g) {
            3 -> GameUtil.rnd(4, 5)
            4 -> GameUtil.rnd(6, 8)
            else -> GameUtil.rnd(9, 12)
        }
        val p = chiral(g, cnt)
        val k = GameUtil.pick(listOf(1, 2, 3))
        val ans = rotN(p, g, k)
        val bannedKeys = (0..3).map { i -> pkey(rotN(p, g, i)) }.toSet()
        val seen = mutableSetOf(pkey(ans))
        val opts = mutableListOf(MirrorOption(ans, true))
        val allIdx = (0 until g * g).toList()

        for (t in 0 until 300) {
            if (opts.size >= 4) break
            val d = if (sk >= 4 && Random.nextDouble() < 0.5) {
                mir(rotN(p, g, GameUtil.rnd(0, 3)), g)
            } else {
                val copy = ans.toMutableList()
                val tog = if (sk < 6) 2 else 1
                GameUtil.shuffle(allIdx).take(tog).forEach { i -> copy[i] = !copy[i] }
                copy
            }
            val kk = pkey(d)
            if (seen.contains(kk) || bannedKeys.contains(kk)) continue
            seen.add(kk)
            opts.add(MirrorOption(d, false))
        }
        return MirrorPuzzle(g, p, GameUtil.shuffle(opts))
    }
}

/* ---------- Number Dash (Math) ---------- */
data class MathQuestion(
    val expression: String,
    val answer: Int,
    val options: List<String>,
) {
    val answerIndex: Int get() = options.indexOf(answer.toString())
}

object MathGenerator {
    fun generate(sk: Double): MathQuestion {
        val tier = when {
            sk < 3 -> GameUtil.pick(listOf(1, 2))
            sk < 5 -> GameUtil.pick(listOf(1, 2, 3))
            sk < 8 -> GameUtil.pick(listOf(3, 4, 8, 4))
            sk < 11 -> GameUtil.pick(listOf(5, 6, 7, 8))
            else -> GameUtil.pick(listOf(6, 7, 9, 5))
        }
        var q: String
        var a: Int
        var step = 2
        when (tier) {
            1 -> {
                val hi = if (sk < 2) 9 else 15
                val x = GameUtil.rnd(2, hi)
                val y = GameUtil.rnd(2, hi)
                q = "$x + $y"
                a = x + y
            }
            2 -> {
                val x = GameUtil.rnd(8, if (sk < 3) 20 else 30)
                val y = GameUtil.rnd(2, x - 1)
                q = "$x − $y"
                a = x - y
            }
            3 -> {
                val x = GameUtil.rnd(2, 6)
                val y = GameUtil.rnd(2, 9)
                q = "$x × $y"
                a = x * y
                step = x
            }
            4 -> {
                val x = GameUtil.rnd(12, 60)
                val y = GameUtil.rnd(12, 60)
                q = "$x + $y"
                a = x + y
                step = 10
            }
            5 -> {
                val x = GameUtil.rnd(6, 12)
                val y = GameUtil.rnd(6, 12 + min(4, floor(sk - 8).toInt().coerceAtLeast(0)))
                q = "$x × $y"
                a = x * y
                step = x
            }
            6 -> {
                val x = GameUtil.rnd(2, 9)
                val y = GameUtil.rnd(2, 9)
                val z = GameUtil.rnd(2, 9)
                q = "$x + $y × $z"
                a = x + y * z
                step = y
            }
            7 -> {
                val x = GameUtil.rnd(12, 29)
                val y = GameUtil.rnd(3, 9)
                q = "$x × $y"
                a = x * y
                step = 10
            }
            8 -> {
                val hi = if (sk < 8) 9 else 12
                val y = GameUtil.rnd(2, hi)
                val r = GameUtil.rnd(2, hi)
                q = "${y * r} ÷ $y"
                a = r
                step = y
            }
            else -> {
                val x = GameUtil.rnd(3, 9)
                val y = GameUtil.rnd(3, 9)
                val z = GameUtil.rnd(1, x * y - 1)
                q = "$x × $y − $z"
                a = x * y - z
                step = x
            }
        }
        return MathQuestion(q, a, GameUtil.numOpts(a, step).map { it.toString() })
    }
}

/* ---------- Light Switch ---------- */
data class LightsPuzzle(
    val n: Int,
    val k: Int,
    val board: List<Boolean>,
)

object LightsGenerator {
    fun toggle(board: MutableList<Boolean>, index: Int, n: Int) {
        val y = index / n
        val x = index % n
        val dirs = listOf(0 to 0, 1 to 0, -1 to 0, 0 to 1, 0 to -1)
        for ((dy, dx) in dirs) {
            val yy = y + dy
            val xx = x + dx
            if (yy in 0 until n && xx in 0 until n) {
                board[yy * n + xx] = !board[yy * n + xx]
            }
        }
    }

    fun generate(sk: Double): LightsPuzzle {
        val n = when {
            sk < 5 -> 3
            sk < 10 -> 4
            else -> 5
        }
        val k = min(2 + floor(sk / 2.5).toInt(), n * n - 3)
        val allIdx = (0 until n * n).toList()
        var board: MutableList<Boolean>
        do {
            board = MutableList(n * n) { false }
            GameUtil.shuffle(allIdx).take(k).forEach { i -> toggle(board, i, n) }
        } while (board.none { it })
        return LightsPuzzle(n, k, board.toList())
    }
}
