package com.example.games

import kotlin.math.abs
import kotlin.math.pow
import kotlin.random.Random

/* ---------- 1. Compare Clash ---------- */

data class CompareCheck(
    val isNei: Boolean,
    val aVal: Double = 0.0,
    val bVal: Double = 0.0,
    val w1: Pair<Double, Double> = 0.0 to 0.0,
    val w2: Pair<Double, Double> = 0.0 to 0.0,
)

data class CompareQuestion(
    val aText: String?,
    val bText: String?,
    val aKey: String? = null,
    val bKey: String? = null,
    val givenKey: String? = null,
    val givenVars: Map<String, Any> = emptyMap(),
    val answerIndex: Int,
    val tipKey: String,
    val tipVars: Map<String, Any> = emptyMap(),
    val check: CompareCheck,
)

object CompareGenerator {
    private fun ansOf(a: Int, b: Int): Int = when {
        a > b -> 0
        b > a -> 1
        else -> 2
    }

    private fun toSuperscript(exp: Int): String = exp.toString().map { ch ->
        when (ch) {
            '0' -> '\u2070'
            '1' -> '\u00B9'
            '2' -> '\u00B2'
            '3' -> '\u00B3'
            '4' -> '\u2074'
            '5' -> '\u2075'
            '6' -> '\u2076'
            '7' -> '\u2077'
            '8' -> '\u2078'
            '9' -> '\u2079'
            '-' -> '\u207B'
            else -> ch
        }
    }.joinToString("")

    private fun sup(base: Any, exp: Int): String = "$base${toSuperscript(exp)}"

    private data class BigPowCase(
        val aText: String,
        val bText: String,
        val aVal: Int,
        val bVal: Int,
        val lhs: String,
        val rhs: String,
    )

    private val bigPowCases = listOf(
        BigPowCase(sup(2, 30), sup(3, 20), 8, 9, "8", "9"),
        BigPowCase(sup(2, 40), sup(3, 30), 16, 27, "16", "27"),
        BigPowCase(sup(4, 15), sup(2, 30), 1, 1, "4\u00B9\u2075", "2\u00B3\u2070"),
        BigPowCase(sup(9, 10), sup(3, 20), 1, 1, "9\u00B9\u2070", "3\u00B2\u2070"),
        BigPowCase(sup(5, 20), sup(2, 40), 25, 16, "25", "16"),
    )

    private val decFractions = listOf(
        Triple(1, 2, 50),
        Triple(1, 4, 25),
        Triple(3, 4, 75),
        Triple(1, 5, 20),
        Triple(2, 5, 40),
        Triple(3, 5, 60),
        Triple(4, 5, 80),
    )

    /** Generates one quantitative comparison puzzle calibrated to skill `sk` (1..14). */
    fun generate(sk: Double): CompareQuestion {
        val tier = when {
            sk < 4 -> GameUtil.pick(listOf("mul", "half", "sum"))
            sk < 7 -> GameUtil.pick(listOf("frac", "pct", "dec"))
            sk < 10 -> GameUtil.pick(listOf("root", "pow", "nei_alg", "frac"))
            else -> GameUtil.pick(listOf("bigpow", "nei_trap", "alg_bound", "rect_trap", "root"))
        }

        return when (tier) {
            "mul" -> {
                val x = GameUtil.rnd(3, 9)
                val y = GameUtil.rnd(3, 9)
                val p = x * y
                val d = GameUtil.pick(listOf(-4, -2, -1, 0, 1, 2, 4))
                val b = p + d
                CompareQuestion(
                    aText = "$x × $y",
                    bText = "$b",
                    answerIndex = ansOf(p, b),
                    tipKey = "compare.tip.mul",
                    tipVars = mapOf("x" to x, "y" to y, "p" to p),
                    check = CompareCheck(isNei = false, aVal = p.toDouble(), bVal = b.toDouble()),
                )
            }

            "half" -> {
                val h = GameUtil.rnd(6, 24)
                val w = h * 2
                val d = GameUtil.pick(listOf(-3, -1, 0, 2, 3))
                val b = h + d
                CompareQuestion(
                    aText = "1/2 × $w",
                    bText = "$b",
                    answerIndex = ansOf(h, b),
                    tipKey = "compare.tip.half",
                    tipVars = mapOf("w" to w, "h" to h),
                    check = CompareCheck(isNei = false, aVal = h.toDouble(), bVal = b.toDouble()),
                )
            }

            "sum" -> {
                val x = GameUtil.rnd(12, 38)
                val y = GameUtil.rnd(11, 39)
                val p = x + y
                val d = GameUtil.pick(listOf(-3, -1, 0, 1, 3))
                val b = p + d
                CompareQuestion(
                    aText = "$x + $y",
                    bText = "$b",
                    answerIndex = ansOf(p, b),
                    tipKey = "compare.tip.sum",
                    tipVars = mapOf("x" to x, "y" to y, "p" to p),
                    check = CompareCheck(isNei = false, aVal = p.toDouble(), bVal = b.toDouble()),
                )
            }

            "frac" -> {
                val d1 = GameUtil.rnd(3, 8)
                val n1 = GameUtil.rnd(1, d1 - 1)
                val d2 = GameUtil.rnd(3, 9)
                val n2 = GameUtil.rnd(1, d2 - 1)
                val lVal = n1 * d2
                val rVal = n2 * d1
                CompareQuestion(
                    aText = "$n1/$d1",
                    bText = "$n2/$d2",
                    answerIndex = ansOf(lVal, rVal),
                    tipKey = "compare.tip.cross",
                    tipVars = mapOf("n1" to n1, "d2" to d2, "n2" to n2, "d1" to d1, "L" to lVal, "R" to rVal),
                    check = CompareCheck(isNei = false, aVal = lVal.toDouble(), bVal = rVal.toDouble()),
                )
            }

            "dec" -> {
                val fr = GameUtil.pick(decFractions)
                val d = GameUtil.pick(listOf(-10, -5, 0, 5, 10))
                val bPct = fr.third + d
                val bDec = if (bPct % 10 == 0) {
                    "0.${bPct / 10}"
                } else {
                    "0.${bPct.toString().padStart(2, '0')}"
                }
                CompareQuestion(
                    aText = "${fr.first}/${fr.second}",
                    bText = bDec,
                    answerIndex = ansOf(fr.third, bPct),
                    tipKey = "compare.tip.dec",
                    tipVars = mapOf("n" to fr.first, "d" to fr.second, "pct" to fr.third),
                    check = CompareCheck(isNei = false, aVal = fr.third.toDouble(), bVal = bPct.toDouble()),
                )
            }

            "pct" -> {
                val p1 = GameUtil.pick(listOf(10, 20, 25, 50))
                val w1 = GameUtil.rnd(2, 9) * 20
                val v1 = (p1 * w1) / 100
                val p2 = GameUtil.pick(listOf(10, 20, 25, 50))
                val w2 = GameUtil.rnd(2, 9) * 20
                val v2 = (p2 * w2) / 100
                CompareQuestion(
                    aText = "$p1% × $w1",
                    bText = "$p2% × $w2",
                    answerIndex = ansOf(v1, v2),
                    tipKey = "compare.tip.pct",
                    tipVars = mapOf("v1" to v1, "v2" to v2),
                    check = CompareCheck(isNei = false, aVal = v1.toDouble(), bVal = v2.toDouble()),
                )
            }

            "root" -> {
                val r = GameUtil.rnd(4, 12)
                val off = GameUtil.pick(listOf(-3, -1, 0, 1, 3))
                val n = r * r + off
                val rSq = r * r
                CompareQuestion(
                    aText = "√$n",
                    bText = "$r",
                    answerIndex = ansOf(n, rSq),
                    tipKey = "compare.tip.squareBoth",
                    tipVars = mapOf("a" to n, "b" to rSq),
                    check = CompareCheck(isNei = false, aVal = n.toDouble(), bVal = rSq.toDouble()),
                )
            }

            "pow" -> {
                if (Random.nextDouble() < 0.5) {
                    val b = GameUtil.pick(listOf(2, 3, 4, 5))
                    val e = GameUtil.rnd(2, 4)
                    val v = b.toDouble().pow(e).toInt()
                    val d = GameUtil.pick(listOf(-4, 0, 4))
                    val rhs = v + d
                    CompareQuestion(
                        aText = sup(b, e),
                        bText = "$rhs",
                        answerIndex = ansOf(v, rhs),
                        tipKey = "compare.tip.powVal",
                        tipVars = mapOf("b" to b, "e" to e, "v" to v),
                        check = CompareCheck(isNei = false, aVal = v.toDouble(), bVal = rhs.toDouble()),
                    )
                } else {
                    val base = -GameUtil.rnd(2, 3)
                    val e1 = GameUtil.pick(listOf(2, 4))
                    val e2 = GameUtil.pick(listOf(3, 5))
                    val v1 = base.toDouble().pow(e1).toInt()
                    val v2 = base.toDouble().pow(e2).toInt()
                    CompareQuestion(
                        aText = sup("($base)", e1),
                        bText = sup("($base)", e2),
                        answerIndex = ansOf(v1, v2),
                        tipKey = "compare.tip.evenOddPow",
                        check = CompareCheck(isNei = false, aVal = v1.toDouble(), bVal = v2.toDouble()),
                    )
                }
            }

            "nei_alg" -> {
                if (Random.nextDouble() < 0.5) {
                    CompareQuestion(
                        aText = sup("x", 2),
                        bText = "x",
                        answerIndex = 3,
                        tipKey = "compare.tip.try01",
                        check = CompareCheck(isNei = true, w1 = 4.0 to 2.0, w2 = 0.25 to 0.5),
                    )
                } else {
                    val k = GameUtil.rnd(2, 5)
                    val x2 = k + 2
                    CompareQuestion(
                        aText = "2x",
                        bText = "x + $k",
                        answerIndex = 3,
                        tipKey = "compare.tip.tryPlug",
                        tipVars = mapOf("a" to 0, "b" to k, "c" to x2),
                        check = CompareCheck(
                            isNei = true,
                            w1 = 0.0 to k.toDouble(),
                            w2 = (2 * x2).toDouble() to (x2 + k).toDouble(),
                        ),
                    )
                }
            }

            "bigpow" -> {
                val p = GameUtil.pick(bigPowCases)
                CompareQuestion(
                    aText = p.aText,
                    bText = p.bText,
                    answerIndex = ansOf(p.aVal, p.bVal),
                    tipKey = "compare.tip.sameExp",
                    tipVars = mapOf("lhs" to p.lhs, "rhs" to p.rhs),
                    check = CompareCheck(isNei = false, aVal = p.aVal.toDouble(), bVal = p.bVal.toDouble()),
                )
            }

            "alg_bound" -> {
                if (Random.nextDouble() < 0.5) {
                    CompareQuestion(
                        aText = sup("x", 2),
                        bText = "x",
                        givenKey = "compare.given.gt1",
                        answerIndex = 0,
                        tipKey = "compare.tip.gt1",
                        check = CompareCheck(isNei = false, aVal = 4.0, bVal = 2.0),
                    )
                } else {
                    CompareQuestion(
                        aText = sup("x", 2),
                        bText = "x",
                        givenKey = "compare.given.bt01",
                        answerIndex = 1,
                        tipKey = "compare.tip.bt01",
                        check = CompareCheck(isNei = false, aVal = 0.25, bVal = 0.5),
                    )
                }
            }

            "rect_trap" -> {
                val p = GameUtil.rnd(4, 7) * 4
                val sq = (p / 4) * (p / 4)
                val target = sq - 1
                CompareQuestion(
                    aText = null,
                    aKey = "compare.val.area",
                    bText = "$target",
                    bKey = null,
                    givenKey = "compare.given.perim",
                    givenVars = mapOf("p" to p),
                    answerIndex = 3,
                    tipKey = "compare.tip.rectArea",
                    tipVars = mapOf("p" to p),
                    check = CompareCheck(
                        isNei = true,
                        w1 = sq.toDouble() to target.toDouble(),
                        w2 = (p / 2 - 1).toDouble() to target.toDouble(),
                    ),
                )
            }

            else -> {
                // nei_trap: a > b => a² vs b²
                CompareQuestion(
                    aText = sup("a", 2),
                    bText = sup("b", 2),
                    givenKey = "compare.given.agtb",
                    answerIndex = 3,
                    tipKey = "compare.tip.negSq",
                    check = CompareCheck(isNei = true, w1 = 9.0 to 4.0, w2 = 1.0 to 4.0),
                )
            }
        }
    }
}

/* ---------- 2. Ratio Rush ---------- */

data class RatioQuestion(
    val promptKey: String,
    val promptVars: Map<String, Any>,
    val barFraction: Float?,
    val suffix: String,
    val answer: String,
    val options: List<String>,
    val tipKey: String,
    val tipVars: Map<String, Any>,
    val expectedInt: Int,
) {
    val answerIndex: Int get() = options.indexOf(answer)
}

object RatioGenerator {
    private val invPropPairs = listOf(
        listOf(6, 8, 4, 12),
        listOf(4, 9, 6, 6),
        listOf(3, 8, 6, 4),
        listOf(5, 6, 3, 10),
        listOf(8, 6, 12, 4),
    )

    private fun fmt(valInt: Int, step: Int, suffix: String = ""): Pair<String, List<String>> {
        val opts = GameUtil.numOpts(valInt, step).map { "$it$suffix" }
        return "$valInt$suffix" to opts
    }

    /** Generates one GAT percentage, ratio, or average problem at skill `sk` (1..14). */
    fun generate(sk: Double): RatioQuestion {
        val kind = when {
            sk < 4 -> GameUtil.pick(listOf("pctOf", "avg3"))
            sk < 7 -> GameUtil.pick(listOf("discount", "split", "whatPct"))
            sk < 10 -> GameUtil.pick(listOf("prop", "missingAvg", "revPct"))
            else -> GameUtil.pick(listOf("succPct", "invProp", "ratioDiff"))
        }

        return when (kind) {
            "pctOf" -> {
                val p = GameUtil.pick(listOf(10, 20, 25, 50, 75))
                val base = if (p == 25 || p == 75) GameUtil.rnd(1, 6) * 20 else GameUtil.rnd(2, 12) * 10
                val ans = (p * base) / 100
                val (answer, options) = fmt(ans, 5)
                RatioQuestion(
                    promptKey = "ratio.q.pctOf",
                    promptVars = mapOf("p" to p, "w" to base),
                    barFraction = p / 100f,
                    suffix = "",
                    answer = answer,
                    options = options,
                    tipKey = "ratio.tip.pctOf",
                    tipVars = mapOf("p" to p, "w" to base, "ans" to ans),
                    expectedInt = ans,
                )
            }

            "avg3" -> {
                val m = GameUtil.rnd(6, 25)
                val d1 = GameUtil.rnd(1, 5)
                val d2 = GameUtil.rnd(1, 5)
                val a = m - d1
                val b = m + d2
                val c = m * 3 - a - b
                val (answer, options) = fmt(m, 2)
                RatioQuestion(
                    promptKey = "ratio.q.avg3",
                    promptVars = mapOf("a" to a, "b" to b, "c" to c),
                    barFraction = null,
                    suffix = "",
                    answer = answer,
                    options = options,
                    tipKey = "ratio.tip.avg3",
                    tipVars = mapOf("sum" to (a + b + c), "ans" to m),
                    expectedInt = m,
                )
            }

            "discount" -> {
                val p = GameUtil.pick(listOf(10, 20, 25, 30))
                val w = GameUtil.rnd(2, 10) * 20
                val off = (p * w) / 100
                val ans = w - off
                val (answer, options) = fmt(ans, 10)
                RatioQuestion(
                    promptKey = "ratio.q.discount",
                    promptVars = mapOf("p" to p, "w" to w),
                    barFraction = (100 - p) / 100f,
                    suffix = "",
                    answer = answer,
                    options = options,
                    tipKey = "ratio.tip.discount",
                    tipVars = mapOf("p" to p, "w" to w, "off" to off, "ans" to ans),
                    expectedInt = ans,
                )
            }

            "split" -> {
                val a = GameUtil.rnd(1, 5)
                var b: Int
                do {
                    b = GameUtil.rnd(2, 6)
                } while (a == b)
                val unit = GameUtil.rnd(2, 9)
                val tot = (a + b) * unit
                val ans = a * unit
                val (answer, options) = fmt(ans, unit)
                RatioQuestion(
                    promptKey = "ratio.q.split",
                    promptVars = mapOf("a" to a, "b" to b, "tot" to tot),
                    barFraction = a.toFloat() / (a + b).toFloat(),
                    suffix = "",
                    answer = answer,
                    options = options,
                    tipKey = "ratio.tip.split",
                    tipVars = mapOf("a" to a, "b" to b, "sum" to (a + b), "unit" to unit, "ans" to ans),
                    expectedInt = ans,
                )
            }

            "whatPct" -> {
                var w: Int
                var p: Int
                do {
                    w = GameUtil.pick(listOf(20, 25, 40, 50, 80, 100))
                    p = GameUtil.pick(listOf(10, 15, 20, 25, 30, 40, 50, 60, 75, 80))
                } while ((p * w) % 100 != 0)
                val part = (p * w) / 100
                val (answer, options) = fmt(p, 5, "%")
                RatioQuestion(
                    promptKey = "ratio.q.whatPct",
                    promptVars = mapOf("part" to part, "w" to w),
                    barFraction = p / 100f,
                    suffix = "%",
                    answer = answer,
                    options = options,
                    tipKey = "ratio.tip.whatPct",
                    tipVars = mapOf("part" to part, "w" to w, "p" to p),
                    expectedInt = p,
                )
            }

            "prop" -> {
                val a = GameUtil.rnd(2, 6)
                val k = GameUtil.rnd(3, 9)
                val b = a * k
                val c = GameUtil.rnd(a + 1, a + 6)
                val ans = c * k
                val (answer, options) = fmt(ans, k)
                RatioQuestion(
                    promptKey = "ratio.q.prop",
                    promptVars = mapOf("a" to a, "b" to b, "c" to c),
                    barFraction = null,
                    suffix = "",
                    answer = answer,
                    options = options,
                    tipKey = "ratio.tip.prop",
                    tipVars = mapOf("a" to a, "b" to b, "k" to k, "c" to c, "ans" to ans),
                    expectedInt = ans,
                )
            }

            "missingAvg" -> {
                val m = GameUtil.rnd(10, 25)
                val a = GameUtil.rnd(m - 6, m + 4)
                val b = GameUtil.rnd(m - 6, m + 4)
                val c = m * 3 - a - b
                val (answer, options) = fmt(c, 3)
                RatioQuestion(
                    promptKey = "ratio.q.missingAvg",
                    promptVars = mapOf("a" to a, "b" to b, "m" to m),
                    barFraction = null,
                    suffix = "",
                    answer = answer,
                    options = options,
                    tipKey = "ratio.tip.missingAvg",
                    tipVars = mapOf("m" to m, "sum3" to (m * 3), "sum2" to (a + b), "ans" to c),
                    expectedInt = c,
                )
            }

            "revPct" -> {
                val p = GameUtil.pick(listOf(20, 25, 50))
                val ans = if (p == 25) GameUtil.rnd(1, 6) * 20 else GameUtil.rnd(2, 12) * 10
                val part = (p * ans) / 100
                val (answer, options) = fmt(ans, 10)
                RatioQuestion(
                    promptKey = "ratio.q.revPct",
                    promptVars = mapOf("p" to p, "part" to part),
                    barFraction = p / 100f,
                    suffix = "",
                    answer = answer,
                    options = options,
                    tipKey = "ratio.tip.revPct",
                    tipVars = mapOf("p" to p, "part" to part, "mult" to (100 / p), "ans" to ans),
                    expectedInt = ans,
                )
            }

            "succPct" -> {
                val p = GameUtil.pick(listOf(10, 20, 30))
                val net = (100 + p) * (100 - p) / 100 - 100
                val (answer, options) = fmt(net, 2, "%")
                RatioQuestion(
                    promptKey = "ratio.q.succPct",
                    promptVars = mapOf("p" to p),
                    barFraction = null,
                    suffix = "%",
                    answer = answer,
                    options = options,
                    tipKey = "ratio.tip.succPct",
                    tipVars = mapOf("p" to p, "afterUp" to (100 + p), "afterDown" to (100 + net), "net" to net),
                    expectedInt = net,
                )
            }

            "invProp" -> {
                val (w1, d1, w2, d2) = GameUtil.pick(invPropPairs)
                val (answer, options) = fmt(d2, 2)
                RatioQuestion(
                    promptKey = "ratio.q.invProp",
                    promptVars = mapOf("w1" to w1, "d1" to d1, "w2" to w2),
                    barFraction = null,
                    suffix = "",
                    answer = answer,
                    options = options,
                    tipKey = "ratio.tip.invProp",
                    tipVars = mapOf("w1" to w1, "d1" to d1, "prod" to (w1 * d1), "w2" to w2, "ans" to d2),
                    expectedInt = d2,
                )
            }

            else -> {
                // ratioDiff
                val a = GameUtil.rnd(2, 5)
                val b = a + GameUtil.rnd(1, 4)
                val unit = GameUtil.rnd(3, 9)
                val diff = (b - a) * unit
                val ans = a * unit
                val (answer, options) = fmt(ans, unit)
                RatioQuestion(
                    promptKey = "ratio.q.ratioDiff",
                    promptVars = mapOf("a" to a, "b" to b, "diff" to diff),
                    barFraction = a.toFloat() / (a + b).toFloat(),
                    suffix = "",
                    answer = answer,
                    options = options,
                    tipKey = "ratio.tip.ratioDiff",
                    tipVars = mapOf("a" to a, "b" to b, "d" to (b - a), "unit" to unit, "ans" to ans),
                    expectedInt = ans,
                )
            }
        }
    }
}

/* ---------- 3. Shape Sense ---------- */

enum class GeoKind {
    RECT_AREA,
    RECT_PERIM,
    LINE_ANG,
    TRI_ANG,
    RIGHT_TRI,
    GRID_FRAC,
    EXT_ANG,
    ISO_ANG,
    PAR_ANG,
    FRAME,
    PYTH,
    INSCRIBED_TRI,
    CIRCLE_SQ,
}

data class GeoQuestion(
    val kind: GeoKind,
    val params: Map<String, Int>,
    val promptKey: String,
    val promptVars: Map<String, Any>,
    val answer: String,
    val options: List<String>,
    val tipKey: String,
    val tipVars: Map<String, Any>,
    val expectedDisplay: String,
) {
    val answerIndex: Int get() = options.indexOf(answer)
}

object GeoGenerator {
    private val pythTriples = listOf(
        Triple(3, 4, 5),
        Triple(6, 8, 10),
        Triple(5, 12, 13),
        Triple(9, 12, 15),
        Triple(8, 15, 17),
    )

    private fun mk(
        kind: GeoKind,
        params: Map<String, Int>,
        promptKey: String,
        promptVars: Map<String, Any>,
        ans: Int,
        step: Int,
        suffix: String,
        tipKey: String,
        tipVars: Map<String, Any>,
    ): GeoQuestion {
        val opts = GameUtil.numOpts(ans, step).map { "$it$suffix" }
        val display = "$ans$suffix"
        return GeoQuestion(
            kind = kind,
            params = params,
            promptKey = promptKey,
            promptVars = promptVars,
            answer = display,
            options = opts,
            tipKey = tipKey,
            tipVars = tipVars,
            expectedDisplay = display,
        )
    }

    /** Generates one GAT geometry shortcut problem at skill `sk` (1..14). */
    fun generate(sk: Double): GeoQuestion {
        val kind = when {
            sk < 4 -> GameUtil.pick(listOf(GeoKind.RECT_AREA, GeoKind.RECT_PERIM, GeoKind.LINE_ANG))
            sk < 7 -> GameUtil.pick(listOf(GeoKind.TRI_ANG, GeoKind.RIGHT_TRI, GeoKind.GRID_FRAC))
            sk < 10 -> GameUtil.pick(listOf(GeoKind.EXT_ANG, GeoKind.ISO_ANG, GeoKind.PAR_ANG, GeoKind.FRAME))
            else -> GameUtil.pick(listOf(GeoKind.PYTH, GeoKind.INSCRIBED_TRI, GeoKind.CIRCLE_SQ))
        }

        return when (kind) {
            GeoKind.RECT_AREA -> {
                val w = GameUtil.rnd(4, 12)
                val h = GameUtil.rnd(3, 9)
                val ans = w * h
                mk(
                    kind = kind,
                    params = mapOf("w" to w, "h" to h),
                    promptKey = "geo.q.rectArea",
                    promptVars = mapOf("w" to w, "h" to h),
                    ans = ans,
                    step = w,
                    suffix = "",
                    tipKey = "geo.tip.rectArea",
                    tipVars = mapOf("w" to w, "h" to h, "ans" to ans),
                )
            }

            GeoKind.RECT_PERIM -> {
                val w = GameUtil.rnd(4, 12)
                val h = GameUtil.rnd(3, 9)
                val sum = w + h
                val ans = 2 * sum
                mk(
                    kind = kind,
                    params = mapOf("w" to w, "h" to h),
                    promptKey = "geo.q.rectPerim",
                    promptVars = mapOf("w" to w, "h" to h),
                    ans = ans,
                    step = 2,
                    suffix = "",
                    tipKey = "geo.tip.rectPerim",
                    tipVars = mapOf("w" to w, "h" to h, "sum" to sum, "ans" to ans),
                )
            }

            GeoKind.LINE_ANG -> {
                val a = GameUtil.rnd(25, 155)
                val ans = 180 - a
                mk(
                    kind = kind,
                    params = mapOf("a" to a),
                    promptKey = "geo.q.lineAng",
                    promptVars = mapOf("a" to a),
                    ans = ans,
                    step = 10,
                    suffix = "°",
                    tipKey = "geo.tip.lineAng",
                    tipVars = mapOf("a" to a, "ans" to ans),
                )
            }

            GeoKind.TRI_ANG -> {
                val a = GameUtil.rnd(30, 80)
                val b = GameUtil.rnd(30, 150 - a)
                val sum = a + b
                val ans = 180 - sum
                mk(
                    kind = kind,
                    params = mapOf("a" to a, "b" to b),
                    promptKey = "geo.q.triAng",
                    promptVars = mapOf("a" to a, "b" to b),
                    ans = ans,
                    step = 10,
                    suffix = "°",
                    tipKey = "geo.tip.triAng",
                    tipVars = mapOf("a" to a, "b" to b, "sum" to sum, "ans" to ans),
                )
            }

            GeoKind.RIGHT_TRI -> {
                val a = GameUtil.rnd(2, 7) * 2
                val b = GameUtil.rnd(3, 12)
                val prod = a * b
                val ans = prod / 2
                mk(
                    kind = kind,
                    params = mapOf("a" to a, "b" to b),
                    promptKey = "geo.q.rightTri",
                    promptVars = mapOf("a" to a, "b" to b),
                    ans = ans,
                    step = b,
                    suffix = "",
                    tipKey = "geo.tip.rightTri",
                    tipVars = mapOf("a" to a, "b" to b, "prod" to prod, "ans" to ans),
                )
            }

            GeoKind.GRID_FRAC -> {
                val (rows, cols) = GameUtil.pick(listOf(2 to 2, 1 to 5, 2 to 5))
                val total = rows * cols
                val shaded = GameUtil.rnd(1, total - 1)
                val ans = (shaded * 100) / total
                mk(
                    kind = kind,
                    params = mapOf("rows" to rows, "cols" to cols, "shaded" to shaded, "total" to total),
                    promptKey = "geo.q.gridFrac",
                    promptVars = mapOf("shaded" to shaded, "total" to total),
                    ans = ans,
                    step = 10,
                    suffix = "%",
                    tipKey = "geo.tip.gridFrac",
                    tipVars = mapOf("shaded" to shaded, "total" to total, "ans" to ans),
                )
            }

            GeoKind.EXT_ANG -> {
                val a = GameUtil.rnd(25, 80)
                val b = GameUtil.rnd(25, 80)
                val ans = a + b
                mk(
                    kind = kind,
                    params = mapOf("a" to a, "b" to b),
                    promptKey = "geo.q.extAng",
                    promptVars = mapOf("a" to a, "b" to b),
                    ans = ans,
                    step = 10,
                    suffix = "°",
                    tipKey = "geo.tip.extAng",
                    tipVars = mapOf("a" to a, "b" to b, "ans" to ans),
                )
            }

            GeoKind.ISO_ANG -> {
                val v = GameUtil.rnd(15, 70) * 2
                val rem = 180 - v
                val ans = rem / 2
                mk(
                    kind = kind,
                    params = mapOf("v" to v),
                    promptKey = "geo.q.isoAng",
                    promptVars = mapOf("v" to v),
                    ans = ans,
                    step = 5,
                    suffix = "°",
                    tipKey = "geo.tip.isoAng",
                    tipVars = mapOf("v" to v, "rem" to rem, "ans" to ans),
                )
            }

            GeoKind.PAR_ANG -> {
                val a = GameUtil.rnd(35, 75)
                val isAlt = GameUtil.pick(listOf(true, false))
                val relFlag = if (isAlt) 1 else 0
                if (isAlt) {
                    mk(
                        kind = kind,
                        params = mapOf("a" to a, "isAlt" to relFlag),
                        promptKey = "geo.q.parAlt",
                        promptVars = mapOf("a" to a),
                        ans = a,
                        step = 10,
                        suffix = "°",
                        tipKey = "geo.tip.parAlt",
                        tipVars = mapOf("a" to a),
                    )
                } else {
                    val ans = 180 - a
                    mk(
                        kind = kind,
                        params = mapOf("a" to a, "isAlt" to relFlag),
                        promptKey = "geo.q.parCo",
                        promptVars = mapOf("a" to a),
                        ans = ans,
                        step = 10,
                        suffix = "°",
                        tipKey = "geo.tip.parCo",
                        tipVars = mapOf("a" to a, "ans" to ans),
                    )
                }
            }

            GeoKind.FRAME -> {
                val w = GameUtil.rnd(3, 8)
                val h = GameUtil.rnd(3, 7)
                val bigW = w + GameUtil.rnd(2, 5)
                val bigH = h + GameUtil.rnd(2, 5)
                val big = bigW * bigH
                val small = w * h
                val ans = big - small
                mk(
                    kind = kind,
                    params = mapOf("W" to bigW, "H" to bigH, "w" to w, "h" to h),
                    promptKey = "geo.q.frame",
                    promptVars = mapOf("W" to bigW, "H" to bigH, "w" to w, "h" to h),
                    ans = ans,
                    step = 4,
                    suffix = "",
                    tipKey = "geo.tip.frame",
                    tipVars = mapOf("W" to bigW, "H" to bigH, "w" to w, "h" to h, "big" to big, "small" to small, "ans" to ans),
                )
            }

            GeoKind.PYTH -> {
                val (a, b, c) = GameUtil.pick(pythTriples)
                mk(
                    kind = kind,
                    params = mapOf("a" to a, "b" to b, "c" to c),
                    promptKey = "geo.q.pyth",
                    promptVars = mapOf("a" to a, "b" to b),
                    ans = c,
                    step = 2,
                    suffix = "",
                    tipKey = "geo.tip.pyth",
                    tipVars = mapOf("a" to a, "b" to b, "a2" to a * a, "b2" to b * b, "c2" to c * c, "ans" to c),
                )
            }

            GeoKind.INSCRIBED_TRI -> {
                val w = GameUtil.rnd(3, 8) * 2
                val h = GameUtil.rnd(4, 10)
                val area = w * h
                val ans = area / 2
                mk(
                    kind = kind,
                    params = mapOf("w" to w, "h" to h),
                    promptKey = "geo.q.inscribedTri",
                    promptVars = mapOf("w" to w, "h" to h),
                    ans = ans,
                    step = h,
                    suffix = "",
                    tipKey = "geo.tip.inscribedTri",
                    tipVars = mapOf("w" to w, "h" to h, "area" to area, "ans" to ans),
                )
            }

            GeoKind.CIRCLE_SQ -> {
                val r = GameUtil.rnd(2, 9)
                val s = 2 * r
                val ans = r * r
                mk(
                    kind = kind,
                    params = mapOf("r" to r, "s" to s),
                    promptKey = "geo.q.circleSq",
                    promptVars = mapOf("s" to s),
                    ans = ans,
                    step = r,
                    suffix = "π",
                    tipKey = "geo.tip.circleSq",
                    tipVars = mapOf("s" to s, "r" to r, "ans" to ans),
                )
            }
        }
    }
}

/* ---------- 4. Power Trick ---------- */

data class PowerCheck(
    val type: String,
    val expected: String,
    val base: Int = 0,
    val exp: Int = 0,
    val mod: Int = 1,
    val divisor: Int = 1,
)

data class PowerQuestion(
    val expr: String,
    val promptKey: String,
    val promptVars: Map<String, Any>,
    val answer: String,
    val options: List<String>,
    val tipKey: String,
    val tipVars: Map<String, Any>,
    val check: PowerCheck,
) {
    val answerIndex: Int get() = options.indexOf(answer)
}

object PowerGenerator {
    private fun sup(b: Int, e: Int): String = "$b^$e"

    private fun modPow(b: Int, e: Int, m: Int): Int {
        var r = 1 % m
        var x = b % m
        var p = e
        while (p > 0) {
            if ((p and 1) == 1) r = (r * x) % m
            x = (x * x) % m
            p = p shr 1
        }
        return r
    }

    private fun expOpts(b: Int, e: Int, traps: List<Int>): List<String> {
        val s = linkedSetOf(e)
        for (v in traps) {
            if (s.size < 4 && v >= 1) s.add(v)
        }
        for (o in GameUtil.shuffle(listOf(1, -1, 2, -2, 3, -3, 4, -4))) {
            if (s.size >= 4) break
            if (e + o >= 1) s.add(e + o)
        }
        var k = 1
        while (s.size < 4) {
            if (e + k >= 1) s.add(e + k)
            k++
        }
        return GameUtil.shuffle(s.toList()).map { sup(b, it) }
    }

    private fun pickFrom(ans: Int, pool: List<Int>): List<String> {
        val distractors = GameUtil.shuffle(pool.filter { it != ans }).take(3)
        return GameUtil.shuffle(listOf(ans) + distractors).map { it.toString() }
    }

    private fun digitSum(n: Int): Int {
        var s = 0
        var x = n
        while (x > 0) {
            s += x % 10
            x /= 10
        }
        return s
    }

    private fun valQ(
        expr: String,
        promptKey: String,
        promptVars: Map<String, Any>,
        ans: Int,
        step: Int,
        tipKey: String,
        tipVars: Map<String, Any>,
    ): PowerQuestion = PowerQuestion(
        expr = expr,
        promptKey = promptKey,
        promptVars = promptVars,
        answer = ans.toString(),
        options = GameUtil.numOpts(ans, step).map { it.toString() },
        tipKey = tipKey,
        tipVars = tipVars,
        check = PowerCheck(type = "val", expected = ans.toString()),
    )

    /** Generates one GAT powers, roots, or divisibility shortcut puzzle at skill `sk` (1..14). */
    fun generate(sk: Double): PowerQuestion {
        val kind = when {
            sk < 4 -> GameUtil.pick(listOf("sq", "sqrt", "sq_sum"))
            sk < 7 -> GameUtil.pick(listOf("exp_law", "div"))
            sk < 10 -> GameUtil.pick(listOf("diff_sq", "add_pow", "root_simp"))
            else -> GameUtil.pick(listOf("units", "factor_pow", "mod_rem", "sq_id"))
        }

        return when (kind) {
            "sq" -> {
                val n = GameUtil.rnd(2, 12)
                val ans = n * n
                valQ(sup(n, 2), "power.q.eval", emptyMap(), ans, n, "power.tip.sq", mapOf("n" to n, "ans" to ans))
            }

            "sqrt" -> {
                val n = GameUtil.rnd(2, 12)
                val sq = n * n
                valQ("√$sq", "power.q.eval", emptyMap(), n, 2, "power.tip.sqrt", mapOf("sq" to sq, "n" to n))
            }

            "sq_sum" -> {
                if (Random.nextDouble() < 0.5) {
                    val a = GameUtil.rnd(2, 7)
                    val b = GameUtil.rnd(2, 7)
                    val a2 = a * a
                    val b2 = b * b
                    val ans = a2 + b2
                    valQ(
                        "${sup(a, 2)} + ${sup(b, 2)}",
                        "power.q.eval",
                        emptyMap(),
                        ans,
                        3,
                        "power.tip.sqSum",
                        mapOf("a" to a, "b" to b, "a2" to a2, "b2" to b2, "ans" to ans),
                    )
                } else {
                    val a = GameUtil.rnd(2, 9)
                    val b = GameUtil.rnd(2, 9)
                    val a2 = a * a
                    val b2 = b * b
                    val ans = a + b
                    valQ(
                        "√$a2 + √$b2",
                        "power.q.eval",
                        emptyMap(),
                        ans,
                        2,
                        "power.tip.sqrtSum",
                        mapOf("a2" to a2, "b2" to b2, "a" to a, "b" to b, "ans" to ans),
                    )
                }
            }

            "exp_law" -> {
                val b = GameUtil.pick(listOf(2, 3, 5, 7))
                if (Random.nextDouble() < 0.5) {
                    val a = GameUtil.rnd(2, 6)
                    val c = GameUtil.rnd(2, 5)
                    val e = a + c
                    val ans = sup(b, e)
                    PowerQuestion(
                        expr = "${sup(b, a)} × ${sup(b, c)}",
                        promptKey = "power.q.simplify",
                        promptVars = emptyMap(),
                        answer = ans,
                        options = expOpts(b, e, listOf(a * c, abs(a - c))),
                        tipKey = "power.tip.expMul",
                        tipVars = mapOf("b" to b, "a" to a, "c" to c, "e" to e),
                        check = PowerCheck(type = "val", expected = ans),
                    )
                } else {
                    val c = GameUtil.rnd(2, 5)
                    val e = GameUtil.rnd(2, 6)
                    val a = c + e
                    val ans = sup(b, e)
                    PowerQuestion(
                        expr = "${sup(b, a)} ÷ ${sup(b, c)}",
                        promptKey = "power.q.simplify",
                        promptVars = emptyMap(),
                        answer = ans,
                        options = expOpts(b, e, listOf(a + c, a / c)),
                        tipKey = "power.tip.expDiv",
                        tipVars = mapOf("b" to b, "a" to a, "c" to c, "e" to e),
                        check = PowerCheck(type = "val", expected = ans),
                    )
                }
            }

            "div" -> {
                val d = GameUtil.pick(listOf(3, 4, 9))
                val ans = when (d) {
                    9 -> GameUtil.rnd(12, 99) * 9
                    4 -> GameUtil.rnd(26, 249) * 4
                    else -> GameUtil.rnd(34, 330) * 3
                }
                val offs = GameUtil.shuffle(
                    listOf(1, -1, 2, -2, 4, -4, 5, -5, 7, -7, 8, -8, 10, -10, 11, -11),
                ).filter { it % d != 0 }
                val opts = mutableListOf(ans)
                for (o in offs) {
                    if (opts.size >= 4) break
                    val v = ans + o
                    if (v > 0 && v % d != 0 && v !in opts) opts.add(v)
                }
                val tipKey = when (d) {
                    9 -> "power.tip.div9"
                    4 -> "power.tip.div4"
                    else -> "power.tip.div3"
                }
                val tipVars: Map<String, Any> = if (d == 4) {
                    mapOf("ans" to ans, "last2" to (ans % 100).toString().padStart(2, '0'))
                } else {
                    mapOf("ans" to ans, "dsum" to digitSum(ans))
                }
                PowerQuestion(
                    expr = "÷ $d",
                    promptKey = "power.q.div",
                    promptVars = mapOf("d" to d),
                    answer = ans.toString(),
                    options = GameUtil.shuffle(opts).map { it.toString() },
                    tipKey = tipKey,
                    tipVars = tipVars,
                    check = PowerCheck(type = "div", expected = ans.toString(), divisor = d),
                )
            }

            "diff_sq" -> {
                val d = GameUtil.pick(listOf(1, 2))
                val b = GameUtil.rnd(8, 25)
                val a = b + d
                val ans = (a - b) * (a + b)
                valQ(
                    "${sup(a, 2)} − ${sup(b, 2)}",
                    "power.q.eval",
                    emptyMap(),
                    ans,
                    if (d == 1) 2 else 4,
                    "power.tip.diffSq",
                    mapOf("a" to a, "b" to b, "diff" to d, "sum" to (a + b), "ans" to ans),
                )
            }

            "add_pow" -> {
                val n = GameUtil.rnd(3, 12)
                val e = n + 1
                val ans = sup(2, e)
                PowerQuestion(
                    expr = "${sup(2, n)} + ${sup(2, n)}",
                    promptKey = "power.q.simplify",
                    promptVars = emptyMap(),
                    answer = ans,
                    options = expOpts(2, e, listOf(2 * n, n)),
                    tipKey = "power.tip.addPow",
                    tipVars = mapOf("n" to n, "e" to e),
                    check = PowerCheck(type = "val", expected = ans),
                )
            }

            "root_simp" -> {
                if (Random.nextDouble() < 0.5) {
                    val k = GameUtil.rnd(2, 9)
                    val m = GameUtil.pick(listOf(2, 3, 5, 7))
                    val k2 = k * k
                    val rad = k2 * m
                    valQ(
                        "√$rad ÷ √$m",
                        "power.q.eval",
                        emptyMap(),
                        k,
                        2,
                        "power.tip.rootDiv",
                        mapOf("rad" to rad, "m" to m, "k2" to k2, "ans" to k),
                    )
                } else {
                    val a = GameUtil.rnd(2, 8)
                    val b = GameUtil.rnd(2, 8)
                    val a2 = a * a
                    val b2 = b * b
                    val ans = a * b
                    valQ(
                        "√($a2 × $b2)",
                        "power.q.eval",
                        emptyMap(),
                        ans,
                        a,
                        "power.tip.rootMul",
                        mapOf("a2" to a2, "b2" to b2, "a" to a, "b" to b, "ans" to ans),
                    )
                }
            }

            "units" -> {
                val b = GameUtil.pick(listOf(2, 3, 4, 7, 8, 9))
                val e = GameUtil.rnd(12, 49)
                val ans = modPow(b, e, 10)
                val cyc = if (b == 4 || b == 9) 2 else 4
                val rem = ((e - 1) % cyc) + 1
                PowerQuestion(
                    expr = sup(b, e),
                    promptKey = "power.q.units",
                    promptVars = emptyMap(),
                    answer = ans.toString(),
                    options = pickFrom(ans, (1..9).toList()),
                    tipKey = "power.tip.units",
                    tipVars = mapOf("cyc" to cyc, "b" to b, "rem" to rem, "ans" to ans),
                    check = PowerCheck(type = "modpow", expected = ans.toString(), base = b, exp = e, mod = 10),
                )
            }

            "factor_pow" -> {
                if (Random.nextDouble() < 0.5) {
                    val n = GameUtil.rnd(5, 14)
                    val k = GameUtil.pick(listOf(1, 2, 3))
                    val nk = n - k
                    val e = k + 1
                    val ans = 2.0.pow(e).toInt()
                    valQ(
                        "(${sup(2, n)} + ${sup(2, n)}) ÷ ${sup(2, nk)}",
                        "power.q.eval",
                        emptyMap(),
                        ans,
                        2,
                        "power.tip.factor2",
                        mapOf("n" to n, "n1" to (n + 1), "nk" to nk, "e" to e, "ans" to ans),
                    )
                } else {
                    val n = GameUtil.rnd(5, 12)
                    val k = GameUtil.pick(listOf(1, 2))
                    val nk = n - k
                    val e = k + 1
                    val ans = 3.0.pow(e).toInt()
                    valQ(
                        "(${sup(3, n)} + ${sup(3, n)} + ${sup(3, n)}) ÷ ${sup(3, nk)}",
                        "power.q.eval",
                        emptyMap(),
                        ans,
                        3,
                        "power.tip.factor3",
                        mapOf("n" to n, "n1" to (n + 1), "nk" to nk, "e" to e, "ans" to ans),
                    )
                }
            }

            "mod_rem" -> {
                if (Random.nextDouble() < 0.5) {
                    val m = if (Random.nextDouble() < 0.5) 5 else GameUtil.pick(listOf(4, 5, 7, 9))
                    val b = if (m == 5 && Random.nextDouble() < 0.5) {
                        GameUtil.pick(listOf(2, 3, 7, 8))
                    } else {
                        m * GameUtil.rnd(1, 2) + GameUtil.pick(listOf(1, m - 1))
                    }
                    val e = GameUtil.rnd(4, 15)
                    val ans = modPow(b, e, m)
                    val r = b % m
                    val pool = (0 until m).toList()
                    PowerQuestion(
                        expr = sup(b, e),
                        promptKey = "power.q.mod",
                        promptVars = mapOf("m" to m),
                        answer = ans.toString(),
                        options = pickFrom(ans, pool),
                        tipKey = "power.tip.modPow",
                        tipVars = mapOf("m" to m, "b" to b, "r" to r, "e" to e, "ans" to ans),
                        check = PowerCheck(type = "modpow", expected = ans.toString(), base = b, exp = e, mod = m),
                    )
                } else {
                    val m = GameUtil.pick(listOf(4, 5, 7, 9))
                    val a = GameUtil.rnd(10, 25) * m + GameUtil.rnd(1, m - 1)
                    val b = GameUtil.rnd(10, 25) * m + GameUtil.rnd(1, m - 1)
                    val ra = a % m
                    val rb = b % m
                    val prod = ra * rb
                    val ans = prod % m
                    val pool = (0 until m).toList()
                    PowerQuestion(
                        expr = "$a × $b",
                        promptKey = "power.q.mod",
                        promptVars = mapOf("m" to m),
                        answer = ans.toString(),
                        options = pickFrom(ans, pool),
                        tipKey = "power.tip.mulMod",
                        tipVars = mapOf("m" to m, "ra" to ra, "rb" to rb, "prod" to prod, "ans" to ans),
                        check = PowerCheck(type = "mulmod", expected = ans.toString(), base = a, exp = b, mod = m),
                    )
                }
            }

            else -> {
                // sq_id
                val s = GameUtil.pick(listOf(20, 30, 40, 50))
                val b = GameUtil.rnd(2, 9)
                val a = s - b
                val ans = s * s
                valQ(
                    "${sup(a, 2)} + 2×$a×$b + ${sup(b, 2)}",
                    "power.q.eval",
                    emptyMap(),
                    ans,
                    10,
                    "power.tip.sqId",
                    mapOf("a" to a, "b" to b, "s" to s, "ans" to ans),
                )
            }
        }
    }
}
