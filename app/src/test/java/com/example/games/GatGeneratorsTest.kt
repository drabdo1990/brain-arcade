package com.example.games

import com.example.core.AppLang
import com.example.core.GameRegistry
import com.example.core.SaveData
import com.example.core.ThemeMode
import com.example.i18n.Strings
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test
import java.math.BigInteger
import kotlin.math.abs
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sqrt

class GatGeneratorsTest {

    private val levels = listOf(1.0, 2.0, 3.0, 3.5, 4.0, 5.0, 6.0, 7.0, 8.0, 9.0, 10.0, 11.0, 12.0, 13.0, 14.0)
    private val iterationsPerLevel = 200
    private val placeholderRegex = Regex("\\{(\\w+)\\}")
    private val htmlTagRegex = Regex("</?[a-zA-Z][a-zA-Z0-9]*\\b[^>]*>")
    private val htmlEntityRegex = Regex("&(?:[a-zA-Z]+|#\\d+|#x[0-9a-fA-F]+);")

    private fun emptySave(): SaveData = SaveData(
        lang = AppLang.EN,
        skill = emptyMap(),
        best = emptyMap(),
        runs = emptyMap(),
        seen = emptySet(),
        sound = true,
        theme = ThemeMode.SYSTEM,
        log = emptyList(),
    )

    private fun assertResolved(key: String, vars: Map<String, Any>, context: String) {
        assertTrue("Missing EN key '$key' ($context)", Strings.en.containsKey(key))
        assertTrue("Missing AR key '$key' ($context)", Strings.ar.containsKey(key))
        val enText = Strings.t(AppLang.EN, key, vars)
        val arText = Strings.t(AppLang.AR, key, vars)
        assertFalse("Unresolved placeholder in EN '$key': $enText ($context)", placeholderRegex.containsMatchIn(enText))
        assertFalse("Unresolved placeholder in AR '$key': $arText ($context)", placeholderRegex.containsMatchIn(arText))
    }

    private fun assertBalancedIsolates(text: String, context: String) {
        var depth = 0
        for (ch in text) {
            when (ch) {
                '\u2066' -> depth++
                '\u2069' -> {
                    depth--
                    assertTrue("Unmatched PDI (\\u2069) in $context: $text", depth >= 0)
                }
            }
        }
        assertEquals("Unclosed LRI (\\u2066) in $context: $text", 0, depth)
    }

    @Test
    fun registry_containsAll20GamesAnd7LogicGames() {
        assertEquals(20, GameRegistry.games.size)
        assertEquals(
            listOf("pattern", "math", "lights", "compare", "ratio", "geo", "power"),
            GameRegistry.gamesIn("logic").map { it.id },
        )
        assertEquals(7, GameRegistry.zoneStats("logic", emptySave()).total)
        assertEquals(
            listOf("letter", "opposite", "oddword", "synonym"),
            GameRegistry.gamesIn("words").map { it.id },
        )
        assertEquals(
            listOf("arrows", "flash", "match", "react"),
            GameRegistry.gamesIn("speed").map { it.id },
        )

        for (game in GameRegistry.games) {
            assertTrue("Missing EN nameKey ${game.nameKey}", Strings.en.containsKey(game.nameKey))
            assertTrue("Missing AR nameKey ${game.nameKey}", Strings.ar.containsKey(game.nameKey))
            assertTrue("Missing EN trainsKey ${game.trainsKey}", Strings.en.containsKey(game.trainsKey))
            assertTrue("Missing AR trainsKey ${game.trainsKey}", Strings.ar.containsKey(game.trainsKey))
            assertTrue("Missing EN howKey ${game.howKey}", Strings.en.containsKey(game.howKey))
            assertTrue("Missing AR howKey ${game.howKey}", Strings.ar.containsKey(game.howKey))
        }
    }

    @Test
    fun strings_enAndArParityPlaceholdersAndMarkupHygiene() {
        assertEquals(Strings.en.keys, Strings.ar.keys)

        val allowedTagKeys = setOf("modal.livesRule", "prog.empty")
        for ((key, enVal) in Strings.en) {
            val arVal = Strings.ar.getValue(key)
            assertTrue("Blank EN value for '$key'", enVal.isNotBlank())
            assertTrue("Blank AR value for '$key'", arVal.isNotBlank())

            val enVars = placeholderRegex.findAll(enVal).map { it.groupValues[1] }.sorted().toList()
            val arVars = placeholderRegex.findAll(arVal).map { it.groupValues[1] }.sorted().toList()
            assertEquals("Placeholder mismatch on '$key'", enVars, arVars)

            assertBalancedIsolates(enVal, "EN[$key]")
            assertBalancedIsolates(arVal, "AR[$key]")

            for ((langLabel, v) in listOf("EN" to enVal, "AR" to arVal)) {
                assertFalse("Forbidden <bdi> in $langLabel[$key]", v.contains("<bdi", ignoreCase = true))
                assertFalse("Forbidden <sup> in $langLabel[$key]", v.contains("<sup", ignoreCase = true))
                assertFalse("Forbidden HTML entity in $langLabel[$key]: $v", htmlEntityRegex.containsMatchIn(v))

                val tags = htmlTagRegex.findAll(v).map { it.value }.toList()
                if (tags.isNotEmpty()) {
                    val isHow = key.startsWith("game.") && key.endsWith(".how")
                    assertTrue("Unexpected HTML tag $tags in $langLabel[$key]", isHow || key in allowedTagKeys)
                    if (isHow || key == "modal.livesRule") {
                        assertTrue("Only <b>/</b> allowed in $langLabel[$key]: $tags", tags.all { it == "<b>" || it == "</b>" })
                    }
                }
            }
        }
    }

    /* ---------- CompareGenerator independent oracle ---------- */

    private sealed class ParsedCompare {
        data object Area : ParsedCompare()
        data class Num(val tag: String, val valDouble: Double, val bigPow: BigInteger? = null, val exp: Int = 0) : ParsedCompare()
        data class Alg(val form: String, val k: Int = 0) : ParsedCompare() {
            fun eval(x: Double): Double = when (form) {
                "x2" -> x * x
                "x" -> x
                "2x" -> 2.0 * x
                "x+k" -> x + k
                else -> error("Cannot evaluate single-var $form")
            }
        }
    }

    private fun decodeSuperscript(s: String): Int {
        val ascii = s.map { ch ->
            when (ch) {
                '\u2070' -> '0'
                '\u00B9' -> '1'
                '\u00B2' -> '2'
                '\u00B3' -> '3'
                '\u2074' -> '4'
                '\u2075' -> '5'
                '\u2076' -> '6'
                '\u2077' -> '7'
                '\u2078' -> '8'
                '\u2079' -> '9'
                '\u207B' -> '-'
                else -> error("Invalid superscript char '$ch' in '$s'")
            }
        }.joinToString("")
        return ascii.toInt()
    }

    private val supChars = "\u2070\u00B9\u00B2\u00B3\u2074\u2075\u2076\u2077\u2078\u2079\u207B"

    private fun parseCompareExpr(expr: String): ParsedCompare {
        if (expr == "compare.val.area") return ParsedCompare.Area
        if (expr == "x\u00B2") return ParsedCompare.Alg("x2")
        if (expr == "x") return ParsedCompare.Alg("x")
        if (expr == "2x") return ParsedCompare.Alg("2x")
        if (expr == "a\u00B2") return ParsedCompare.Alg("a2")
        if (expr == "b\u00B2") return ParsedCompare.Alg("b2")

        Regex("^x \\+ (\\d+)$").matchEntire(expr)?.let {
            return ParsedCompare.Alg("x+k", it.groupValues[1].toInt())
        }
        Regex("^(\\d+) ÷ 2$").matchEntire(expr)?.let {
            return ParsedCompare.Num("half", it.groupValues[1].toDouble() / 2.0)
        }
        Regex("^\\((-?\\d+)\\)\\^(\\d+)$").matchEntire(expr)?.let {
            val base = it.groupValues[1].toInt()
            val exp = it.groupValues[2].toInt()
            return ParsedCompare.Num("pow", base.toDouble().pow(exp), bigPow = BigInteger.valueOf(base.toLong()).pow(exp), exp = exp)
        }
        Regex("^(-?\\d+)\\^(\\d+)$").matchEntire(expr)?.let {
            val base = it.groupValues[1].toInt()
            val exp = it.groupValues[2].toInt()
            return ParsedCompare.Num("pow", base.toDouble().pow(exp), bigPow = BigInteger.valueOf(base.toLong()).pow(exp), exp = exp)
        }
        Regex("^1/2 × (\\d+)$").matchEntire(expr)?.let {
            return ParsedCompare.Num("half", 0.5 * it.groupValues[1].toDouble())
        }
        Regex("^(\\d+)% × (\\d+)$").matchEntire(expr)?.let {
            return ParsedCompare.Num("pct", (it.groupValues[1].toDouble() * it.groupValues[2].toDouble()) / 100.0)
        }
        Regex("^(\\d+) × (\\d+)$").matchEntire(expr)?.let {
            return ParsedCompare.Num("mul", it.groupValues[1].toDouble() * it.groupValues[2].toDouble())
        }
        Regex("^(\\d+) \\+ (\\d+)$").matchEntire(expr)?.let {
            return ParsedCompare.Num("sum", it.groupValues[1].toDouble() + it.groupValues[2].toDouble())
        }
        Regex("^(\\d+)/(\\d+)$").matchEntire(expr)?.let {
            return ParsedCompare.Num("frac", it.groupValues[1].toDouble() / it.groupValues[2].toDouble())
        }
        Regex("^√(\\d+)$").matchEntire(expr)?.let {
            return ParsedCompare.Num("root", sqrt(it.groupValues[1].toDouble()))
        }
        Regex("^\\((-?\\d+)\\)([$supChars]+)$").matchEntire(expr)?.let {
            val base = it.groupValues[1].toInt()
            val exp = decodeSuperscript(it.groupValues[2])
            val big = if (exp >= 0) BigInteger.valueOf(base.toLong()).pow(exp) else null
            return ParsedCompare.Num("pow", base.toDouble().pow(exp), bigPow = big, exp = exp)
        }
        Regex("^(-?\\d+)([$supChars]+)$").matchEntire(expr)?.let {
            val base = it.groupValues[1].toInt()
            val exp = decodeSuperscript(it.groupValues[2])
            val big = if (exp >= 0) BigInteger.valueOf(base.toLong()).pow(exp) else null
            return ParsedCompare.Num("pow", base.toDouble().pow(exp), bigPow = big, exp = exp)
        }
        Regex("^-?\\d+(?:\\.\\d+)?$").matchEntire(expr)?.let {
            return ParsedCompare.Num("lit", expr.toDouble())
        }
        fail("Unrecognized compare expression: '$expr'")
        error("unreachable")
    }

    private fun cmpDoubles(a: Double, b: Double): Int = when {
        abs(a - b) < 1e-9 -> 2
        a > b -> 0
        else -> 1
    }

    @Test
    fun compareGenerator_validAnswersAndNeiWitnessesAcrossAllLevels() {
        var neiCount = 0
        for (sk in levels) {
            repeat(iterationsPerLevel) {
                val q = CompareGenerator.generate(sk)
                assertTrue("Bad answerIndex ${q.answerIndex} @$sk", q.answerIndex in 0..3)
                assertTrue("Missing A content @$sk", q.aText != null || q.aKey != null)
                assertTrue("Missing B content @$sk", q.bText != null || q.bKey != null)

                q.aKey?.let { assertResolved(it, emptyMap(), "compare aKey @$sk") }
                q.bKey?.let { assertResolved(it, emptyMap(), "compare bKey @$sk") }
                q.givenKey?.let { assertResolved(it, q.givenVars, "compare givenKey @$sk") }
                assertResolved(q.tipKey, q.tipVars, "compare tipKey @$sk")

                val a = parseCompareExpr(q.aKey ?: q.aText!!)
                val b = parseCompareExpr(q.bKey ?: q.bText!!)

                if (q.answerIndex < 3) {
                    assertFalse("Expected isNei=false @$sk", q.check.isNei)
                    assertEquals("Check mismatch @$sk", q.answerIndex, cmpDoubles(q.check.aVal, q.check.bVal))

                    if (a is ParsedCompare.Num && b is ParsedCompare.Num) {
                        val expectedAns = if (a.bigPow != null && b.bigPow != null) {
                            when {
                                a.bigPow > b.bigPow -> 0
                                b.bigPow > a.bigPow -> 1
                                else -> 2
                            }
                        } else {
                            cmpDoubles(a.valDouble, b.valDouble)
                        }
                        assertEquals("Parsed mismatch @$sk: ${q.aText} vs ${q.bText}", expectedAns, q.answerIndex)

                        when {
                            a.tag == "pow" && b.tag == "pow" && (a.exp >= 10 || b.exp >= 10) -> {
                                assertEquals("BigPow check mismatch @$sk", expectedAns, cmpDoubles(q.check.aVal, q.check.bVal))
                            }
                            else -> {
                                assertTrue(
                                    "Numeric check mismatch @$sk: ${q.aText} vs ${q.bText}",
                                    abs(a.valDouble - q.check.aVal) < 1e-9 && abs(b.valDouble - q.check.bVal) < 1e-9,
                                )
                            }
                        }
                    } else if (a is ParsedCompare.Alg && b is ParsedCompare.Alg) {
                        when (q.givenKey) {
                            "compare.given.gt1" -> {
                                assertEquals("x2", a.form)
                                assertEquals("x", b.form)
                                for (x in listOf(1.5, 2.0, 10.0)) {
                                    assertEquals(q.answerIndex, cmpDoubles(a.eval(x), b.eval(x)))
                                }
                                assertTrue(q.check.bVal > 1.0 && abs(q.check.aVal - a.eval(q.check.bVal)) < 1e-9)
                            }
                            "compare.given.bt01" -> {
                                assertEquals("x", a.form)
                                assertEquals("x2", b.form)
                                for (x in listOf(0.1, 0.5, 0.9)) {
                                    assertEquals(q.answerIndex, cmpDoubles(a.eval(x), b.eval(x)))
                                }
                                assertTrue(q.check.aVal > 0.0 && q.check.aVal < 1.0 && abs(q.check.bVal - b.eval(q.check.aVal)) < 1e-9)
                            }
                            else -> fail("Unexpected givenKey ${q.givenKey} for alg @$sk")
                        }
                    } else {
                        fail("Unexpected non-NEI combination @$sk: $a vs $b")
                    }
                } else {
                    neiCount++
                    assertTrue("Expected isNei=true @$sk", q.check.isNei)
                    val c1 = cmpDoubles(q.check.sample1!!.first, q.check.sample1!!.second)
                    val c2 = cmpDoubles(q.check.sample2!!.first, q.check.sample2!!.second)
                    assertNotEquals("NEI witnesses did not differ @$sk", c1, c2)

                    when {
                        a is ParsedCompare.Alg && b is ParsedCompare.Alg && a.form == "x2" && b.form == "x" && q.givenKey == null -> {
                            assertNotEquals(cmpDoubles(a.eval(2.0), b.eval(2.0)), cmpDoubles(a.eval(0.5), b.eval(0.5)))
                            for (w in listOf(q.check.sample1!!, q.check.sample2!!)) {
                                assertTrue(abs(w.first - a.eval(w.second)) < 1e-9)
                            }
                        }
                        a is ParsedCompare.Alg && b is ParsedCompare.Alg && a.form == "2x" && b.form == "x+k" && q.givenKey == null -> {
                            assertNotEquals(
                                cmpDoubles(a.eval(0.0), b.eval(0.0)),
                                cmpDoubles(a.eval(b.k + 2.0), b.eval(b.k + 2.0)),
                            )
                            for (w in listOf(q.check.sample1!!, q.check.sample2!!)) {
                                assertTrue(abs(w.second - b.eval(w.first / 2.0)) < 1e-9)
                            }
                        }
                        a is ParsedCompare.Area && b is ParsedCompare.Num && q.givenKey == "compare.given.perim" -> {
                            val p = (q.givenVars["p"] as Number).toDouble()
                            val w1 = 1.0
                            val h1 = p / 2.0 - 1.0
                            val w2 = p / 4.0
                            val h2 = p / 4.0
                            assertEquals(p, 2.0 * (w1 + h1), 1e-9)
                            assertEquals(p, 2.0 * (w2 + h2), 1e-9)
                            assertNotEquals(cmpDoubles(w1 * h1, b.valDouble), cmpDoubles(w2 * h2, b.valDouble))
                            for (w in listOf(q.check.sample1!!, q.check.sample2!!)) {
                                assertTrue(abs(w.second - b.valDouble) < 1e-9 && w.first > 0.0 && w.first <= (p / 4.0) * (p / 4.0) + 1e-9)
                            }
                        }
                        a is ParsedCompare.Alg && b is ParsedCompare.Alg && a.form == "a2" && b.form == "b2" && q.givenKey == "compare.given.agtb" -> {
                            assertTrue(3 > 2 && 1 > -2)
                            assertNotEquals(cmpDoubles(3.0 * 3.0, 2.0 * 2.0), cmpDoubles(1.0 * 1.0, (-2.0) * (-2.0)))
                            for (w in listOf(q.check.sample1!!, q.check.sample2!!)) {
                                assertTrue(w.first >= 0.0 && w.second >= 0.0)
                            }
                        }
                        else -> fail("Unexpected NEI shape @$sk: a=$a b=$b given=${q.givenKey}")
                    }
                }
            }
        }
        assertTrue("Expected > 50 NEI questions across levels, saw $neiCount", neiCount > 50)
    }

    /* ---------- RatioGenerator independent oracle ---------- */

    private fun intVar(vars: Map<String, Any>, key: String): Int =
        (vars[key] as? Number)?.toInt() ?: error("Missing int var '$key' in $vars")

    private fun expectedRatioAnswer(q: RatioQuestion): Int {
        val v = q.promptVars
        return when (q.promptKey) {
            "ratio.q.pctOf" -> {
                val p = intVar(v, "p")
                val w = intVar(v, "w")
                assertEquals(0, (p * w) % 100)
                (p * w) / 100
            }
            "ratio.q.avg3" -> {
                val sum = intVar(v, "a") + intVar(v, "b") + intVar(v, "c")
                assertEquals(0, sum % 3)
                sum / 3
            }
            "ratio.q.discount" -> {
                val p = intVar(v, "p")
                val w = intVar(v, "w")
                assertEquals(0, (p * w) % 100)
                w - (p * w) / 100
            }
            "ratio.q.split" -> {
                val a = intVar(v, "a")
                val b = intVar(v, "b")
                val tot = intVar(v, "tot")
                assertEquals(0, (tot * a) % (a + b))
                (tot * a) / (a + b)
            }
            "ratio.q.whatPct" -> {
                val part = intVar(v, "part")
                val w = intVar(v, "w")
                assertEquals(0, (part * 100) % w)
                (part * 100) / w
            }
            "ratio.q.prop" -> {
                val a = intVar(v, "a")
                val b = intVar(v, "b")
                val c = intVar(v, "c")
                assertEquals(0, (b * c) % a)
                (b * c) / a
            }
            "ratio.q.missingAvg" -> intVar(v, "m") * 3 - intVar(v, "a") - intVar(v, "b")
            "ratio.q.revPct" -> {
                val p = intVar(v, "p")
                val part = intVar(v, "part")
                assertEquals(0, (part * 100) % p)
                (part * 100) / p
            }
            "ratio.q.succPct" -> {
                val p = intVar(v, "p")
                val num = (100 + p) * (100 - p)
                assertEquals(0, num % 100)
                num / 100 - 100
            }
            "ratio.q.invProp" -> {
                val w1 = intVar(v, "w1")
                val d1 = intVar(v, "d1")
                val w2 = intVar(v, "w2")
                assertEquals(0, (w1 * d1) % w2)
                (w1 * d1) / w2
            }
            "ratio.q.ratioDiff" -> {
                val a = intVar(v, "a")
                val b = intVar(v, "b")
                val diff = intVar(v, "diff")
                assertTrue(b > a)
                assertEquals(0, diff % (b - a))
                (diff / (b - a)) * a
            }
            else -> fail("Unexpected ratio promptKey: ${q.promptKey}").let { 0 }
        }
    }

    @Test
    fun ratioGenerator_exactIntegers4DistinctOptionsAll11KindsAndI18n() {
        val seenKinds = mutableSetOf<String>()
        for (sk in levels) {
            repeat(iterationsPerLevel) {
                val q = RatioGenerator.generate(sk)
                seenKinds.add(q.promptKey)

                assertEquals("Options length @$sk", 4, q.options.size)
                assertEquals("Duplicate options @$sk: ${q.options}", 4, q.options.toSet().size)
                assertTrue("Answer '${q.answer}' missing from ${q.options} @$sk", q.answer in q.options)
                assertEquals("answerIndex mismatch @$sk", q.options.indexOf(q.answer), q.answerIndex)

                val expected = expectedRatioAnswer(q)
                assertEquals("expectedInt mismatch for ${q.promptKey} @$sk", expected, q.expectedInt)
                assertEquals("answer formatting mismatch @$sk", "$expected${q.suffix}", q.answer)

                q.barFraction?.let { frac ->
                    assertTrue("barFraction out of range: $frac @$sk", frac in 0f..1f)
                }

                assertResolved(q.promptKey, q.promptVars, "ratio prompt @$sk")
                assertResolved(q.tipKey, q.tipVars, "ratio tip @$sk")
            }
        }
        assertEquals("Expected all 11 ratio kinds, saw $seenKinds", 11, seenKinds.size)
    }

    /* ---------- GeoGenerator independent oracle ---------- */

    private fun verifyGeoQuestion(q: GeoQuestion, sk: Double) {
        val p = q.params
        val (expected, suffix) = when (q.kind) {
            GeoKind.RECT_AREA -> {
                val w = p.getValue("w")
                val h = p.getValue("h")
                assertTrue("Bad rect_area dims @$sk", w > 0 && h > 0)
                (w * h) to ""
            }
            GeoKind.RECT_PERIM -> {
                val w = p.getValue("w")
                val h = p.getValue("h")
                assertTrue("Bad rect_perim dims @$sk", w > 0 && h > 0)
                (2 * (w + h)) to ""
            }
            GeoKind.LINE_ANG -> {
                val a = p.getValue("a")
                assertTrue("line_ang out of 25..155 @$sk: $a", a in 25..155)
                (180 - a) to "°"
            }
            GeoKind.TRI_ANG -> {
                val a = p.getValue("a")
                val b = p.getValue("b")
                assertTrue("Invalid tri_ang @$sk: $a, $b", a > 0 && b > 0 && a + b < 180)
                (180 - a - b) to "°"
            }
            GeoKind.RIGHT_TRI -> {
                val a = p.getValue("a")
                val b = p.getValue("b")
                assertTrue("Bad right_tri @$sk", a > 0 && b > 0 && (a * b) % 2 == 0)
                ((a * b) / 2) to ""
            }
            GeoKind.GRID_FRAC -> {
                val rows = p.getValue("rows")
                val cols = p.getValue("cols")
                val total = rows * cols
                val shaded = p.getValue("shaded")
                assertTrue("Bad grid total @$sk: $total", total in 4..12)
                assertTrue("Bad shaded @$sk: $shaded/$total", shaded in 1 until total)
                assertEquals(0, (shaded * 100) % total)
                ((shaded * 100) / total) to "%"
            }
            GeoKind.EXT_ANG -> {
                val a = p.getValue("a")
                val b = p.getValue("b")
                assertTrue("Bad ext_ang @$sk: $a, $b", a > 0 && b > 0 && a + b < 180)
                (a + b) to "°"
            }
            GeoKind.ISO_ANG -> {
                val v = p.getValue("v")
                assertTrue("Bad iso_ang @$sk: $v", v > 0 && v < 180 && v % 2 == 0)
                ((180 - v) / 2) to "°"
            }
            GeoKind.PAR_ANG -> {
                val a = p.getValue("a")
                val isAlt = p.getValue("isAlt")
                assertTrue("Bad par_ang angle @$sk: $a", a in 1..179)
                assertTrue("Bad par_ang isAlt @$sk: $isAlt", isAlt == 0 || isAlt == 1)
                (if (isAlt == 1) a else 180 - a) to "°"
            }
            GeoKind.FRAME -> {
                val w = p.getValue("w")
                val h = p.getValue("h")
                val bigW = p.getValue("W")
                val bigH = p.getValue("H")
                assertTrue("Bad frame dims @$sk", w > 0 && h > 0 && bigW > w && bigH > h)
                (bigW * bigH - w * h) to ""
            }
            GeoKind.PYTH -> {
                val a = p.getValue("a")
                val b = p.getValue("b")
                val c = p.getValue("c")
                assertTrue("Bad pyth dims @$sk", a > 0 && b > 0 && c > 0)
                assertEquals("Invalid Pythagorean triple @$sk", c * c, a * a + b * b)
                c to ""
            }
            GeoKind.INSCRIBED_TRI -> {
                val w = p.getValue("w")
                val h = p.getValue("h")
                assertTrue("Bad inscribed_tri @$sk", w > 0 && h > 0 && (w * h) % 2 == 0)
                ((w * h) / 2) to ""
            }
            GeoKind.CIRCLE_SQ -> {
                val r = p.getValue("r")
                val s = p.getValue("s")
                assertTrue("Bad circle_sq @$sk: r=$r s=$s", r > 0 && s == 2 * r)
                (r * r) to "π"
            }
        }
        val expectedDisplay = "$expected$suffix"
        assertEquals("expectedDisplay mismatch for ${q.kind} @$sk", expectedDisplay, q.expectedDisplay)
        assertEquals("answer mismatch for ${q.kind} @$sk", expectedDisplay, q.answer)
        for ((k, paramVal) in p) {
            if (k in q.promptVars) {
                assertEquals(
                    "param/promptVar mismatch for '$k' in ${q.kind} @$sk",
                    paramVal,
                    (q.promptVars.getValue(k) as Number).toInt(),
                )
            }
        }
    }

    @Test
    fun geoGenerator_invariants4DistinctOptionsAll13KindsAndI18n() {
        val seenKinds = mutableSetOf<GeoKind>()
        for (sk in levels) {
            repeat(iterationsPerLevel) {
                val q = GeoGenerator.generate(sk)
                seenKinds.add(q.kind)

                assertEquals("Options length @$sk", 4, q.options.size)
                assertEquals("Duplicate options @$sk: ${q.options}", 4, q.options.toSet().size)
                assertTrue("Answer '${q.answer}' missing from ${q.options} @$sk", q.answer in q.options)
                assertEquals("answerIndex mismatch @$sk", q.options.indexOf(q.answer), q.answerIndex)

                verifyGeoQuestion(q, sk)

                assertResolved(q.promptKey, q.promptVars, "geo prompt ${q.kind} @$sk")
                assertResolved(q.tipKey, q.tipVars, "geo tip ${q.kind} @$sk")
            }
        }
        assertEquals("Expected all 13 GeoKind values", GeoKind.entries.toSet(), seenKinds)
    }

    /* ---------- PowerGenerator independent oracle ---------- */

    private fun powValue(s: String): BigInteger {
        val (b, e) = s.split("^")
        return BigInteger.valueOf(b.toLong()).pow(e.toInt())
    }

    private fun assertNoEquivalentPowOptions(q: PowerQuestion, sk: Double) {
        val answerValue = powValue(q.answer)
        for (opt in q.options) {
            assertTrue("Bad pow option '$opt' @$sk", Regex("^\\d+\\^\\d+$").matches(opt))
            if (opt != q.answer) {
                assertNotEquals("Option '$opt' equals the answer '${q.answer}' numerically @$sk (${q.expr})", answerValue, powValue(opt))
            }
        }
    }

    private fun verifyPowerExpr(q: PowerQuestion, sk: Double): String {
        val e = q.expr
        assertEquals("answer != check.expected @$sk", q.check.expected, q.answer)

        when (q.check.type) {
            "div" -> {
                val m = Regex("^÷ (\\d+)$").matchEntire(e) ?: error("Bad div expr @$sk: '$e'")
                val d = m.groupValues[1].toInt()
                assertEquals(q.check.divisor, d)
                assertEquals("Answer not divisible by $d @$sk", 0, q.answer.toInt() % d)
                for (opt in q.options) {
                    if (opt != q.answer) {
                        assertNotEquals("Distractor $opt is divisible by $d @$sk", 0, opt.toInt() % d)
                    }
                }
                return "div"
            }
            "units" -> {
                val m = Regex("^(\\d+)\\^(\\d+)$").matchEntire(e) ?: error("Bad units expr @$sk: '$e'")
                val b = m.groupValues[1].toInt()
                val exp = m.groupValues[2].toInt()
                assertEquals(q.check.base, b)
                assertEquals(q.check.exp, exp)
                assertEquals("power.q.units", q.promptKey)
                val expected = BigInteger.valueOf(b.toLong()).modPow(BigInteger.valueOf(exp.toLong()), BigInteger.TEN).toInt()
                assertEquals("units oracle mismatch @$sk: $e", expected, q.answer.toInt())
                return "units"
            }
            "mod" -> {
                val m = Regex("^(\\d+)\\^(\\d+) mod (\\d+)$").matchEntire(e) ?: error("Bad mod expr @$sk: '$e'")
                val b = m.groupValues[1].toInt()
                val exp = m.groupValues[2].toInt()
                val mod = m.groupValues[3].toInt()
                assertEquals(q.check.base, b)
                assertEquals(q.check.exp, exp)
                assertEquals(q.check.mod, mod)
                assertEquals("power.q.mod", q.promptKey)
                assertEquals("modpow mod var mismatch @$sk", mod, (q.promptVars["m"] as Number).toInt())
                val expected = BigInteger.valueOf(b.toLong()).modPow(BigInteger.valueOf(exp.toLong()), BigInteger.valueOf(mod.toLong())).toInt()
                assertEquals("modPow oracle mismatch @$sk: $e", expected, q.answer.toInt())
                return "mod_rem_pow"
            }
            "pow" -> {
                Regex("^(\\d+)\\^(\\d+) ([×÷]) \\1\\^(\\d+)$").matchEntire(e)?.let {
                    val b = it.groupValues[1].toInt()
                    val a = it.groupValues[2].toInt()
                    val c = it.groupValues[4].toInt()
                    val exp = if (it.groupValues[3] == "×") a + c else a - c
                    assertTrue("Non-positive exp @$sk: $e", exp >= 1)
                    assertEquals("exp_law mismatch @$sk", "$b^$exp", q.answer)
                    assertEquals(b, q.check.base)
                    assertEquals(exp, q.check.exp)
                    assertNoEquivalentPowOptions(q, sk)
                    return "exp_law"
                }
                Regex("^2\\^(\\d+) \\+ 2\\^\\1$").matchEntire(e)?.let {
                    val n = it.groupValues[1].toInt()
                    assertEquals("add_pow mismatch @$sk", "2^${n + 1}", q.answer)
                    assertNoEquivalentPowOptions(q, sk)
                    return "add_pow"
                }
                fail("Unrecognized pow expr @$sk: '$e'")
            }
            "int" -> {
                val ans = q.answer.toInt()
                Regex("^\\((\\d+) × (\\d+)\\) mod (\\d+)$").matchEntire(e)?.let {
                    val a = it.groupValues[1].toInt()
                    val b = it.groupValues[2].toInt()
                    val m = it.groupValues[3].toInt()
                    assertEquals("power.q.mod", q.promptKey)
                    assertEquals(m, (q.promptVars["m"] as Number).toInt())
                    assertEquals("mulmod oracle mismatch @$sk: $e", (a * b) % m, ans)
                    return "mod_rem_mul"
                }
                Regex("^(\\d+)²$").matchEntire(e)?.let {
                    val n = it.groupValues[1].toInt()
                    assertEquals("sq mismatch @$sk", n * n, ans)
                    return "sq"
                }
                Regex("^√(\\d+)$").matchEntire(e)?.let {
                    val sq = it.groupValues[1].toInt()
                    val r = sqrt(sq.toDouble()).roundToInt()
                    assertEquals("Non-square sqrt @$sk: $e", sq, r * r)
                    assertEquals("sqrt mismatch @$sk", r, ans)
                    return "sqrt"
                }
                Regex("^(\\d+)² \\+ (\\d+)²$").matchEntire(e)?.let {
                    val a = it.groupValues[1].toInt()
                    val b = it.groupValues[2].toInt()
                    assertEquals("sq_sum mismatch @$sk", a * a + b * b, ans)
                    return "sq_sum_pow"
                }
                Regex("^√(\\d+) \\+ √(\\d+)$").matchEntire(e)?.let {
                    val a2 = it.groupValues[1].toInt()
                    val b2 = it.groupValues[2].toInt()
                    val a = sqrt(a2.toDouble()).roundToInt()
                    val b = sqrt(b2.toDouble()).roundToInt()
                    assertEquals(a2, a * a)
                    assertEquals(b2, b * b)
                    assertEquals("sqrt_sum mismatch @$sk", a + b, ans)
                    return "sq_sum_root"
                }
                Regex("^(\\d+)² − (\\d+)²$").matchEntire(e)?.let {
                    val a = it.groupValues[1].toInt()
                    val b = it.groupValues[2].toInt()
                    assertTrue("diff_sq needs a > b @$sk", a > b)
                    assertEquals("diff_sq mismatch @$sk", a * a - b * b, ans)
                    return "diff_sq"
                }
                Regex("^√(\\d+) ÷ √(\\d+)$").matchEntire(e)?.let {
                    val rad = it.groupValues[1].toInt()
                    val d = it.groupValues[2].toInt()
                    assertEquals(0, rad % d)
                    val quo = rad / d
                    val r = sqrt(quo.toDouble()).roundToInt()
                    assertEquals(quo, r * r)
                    assertEquals("root_div mismatch @$sk", r, ans)
                    return "root_simp_div"
                }
                Regex("^√\\((\\d+) × (\\d+)\\)$").matchEntire(e)?.let {
                    val a2 = it.groupValues[1].toInt()
                    val b2 = it.groupValues[2].toInt()
                    val a = sqrt(a2.toDouble()).roundToInt()
                    val b = sqrt(b2.toDouble()).roundToInt()
                    assertEquals(a2, a * a)
                    assertEquals(b2, b * b)
                    assertEquals("root_mul mismatch @$sk", a * b, ans)
                    return "root_simp_mul"
                }
                Regex("^\\(2\\^(\\d+) \\+ 2\\^\\1\\) ÷ 2\\^(\\d+)$").matchEntire(e)?.let {
                    val n = it.groupValues[1].toInt()
                    val nk = it.groupValues[2].toInt()
                    assertEquals("factor2 mismatch @$sk", BigInteger.valueOf(2).pow(n + 1 - nk).toInt(), ans)
                    return "factor_pow_2"
                }
                Regex("^\\(3\\^(\\d+) \\+ 3\\^\\1 \\+ 3\\^\\1\\) ÷ 3\\^(\\d+)$").matchEntire(e)?.let {
                    val n = it.groupValues[1].toInt()
                    val nk = it.groupValues[2].toInt()
                    assertEquals("factor3 mismatch @$sk", BigInteger.valueOf(3).pow(n + 1 - nk).toInt(), ans)
                    return "factor_pow_3"
                }
                Regex("^(\\d+)² \\+ 2×\\1×(\\d+) \\+ \\2²$").matchEntire(e)?.let {
                    val a = it.groupValues[1].toInt()
                    val b = it.groupValues[2].toInt()
                    assertEquals("sq_id mismatch @$sk", (a + b) * (a + b), ans)
                    return "sq_id"
                }
                fail("Unrecognized int expr @$sk: '$e'")
            }
            else -> fail("Unexpected check.type '${q.check.type}' @$sk")
        }
        error("unreachable")
    }

    @Test
    fun powerGenerator_bigIntegerModPowDivisibilityAndAll12Kinds() {
        val seen = mutableSetOf<String>()
        for (sk in levels) {
            repeat(iterationsPerLevel) {
                val q = PowerGenerator.generate(sk)
                assertEquals("Options length @$sk: ${q.expr} -> ${q.options} (answer ${q.answer})", 4, q.options.size)
                assertEquals("Duplicate options @$sk: ${q.options}", 4, q.options.toSet().size)
                assertTrue("Answer '${q.answer}' missing from ${q.options} @$sk", q.answer in q.options)
                assertEquals("answerIndex mismatch @$sk", q.options.indexOf(q.answer), q.answerIndex)

                assertResolved(q.promptKey, q.promptVars, "power prompt @$sk")
                assertResolved(q.tipKey, q.tipVars, "power tip @$sk")

                seen.add(verifyPowerExpr(q, sk))
            }
        }
        for (k in listOf("sq", "sqrt", "exp_law", "div", "diff_sq", "add_pow", "units", "sq_id")) {
            assertTrue("Missing power kind '$k' (saw $seen)", k in seen)
        }
        assertTrue("Missing sq_sum kind (saw $seen)", "sq_sum_pow" in seen && "sq_sum_root" in seen)
        assertTrue("Missing root_simp kind (saw $seen)", "root_simp_div" in seen && "root_simp_mul" in seen)
        assertTrue("Missing factor_pow kind (saw $seen)", "factor_pow_2" in seen && "factor_pow_3" in seen)
        assertTrue("Missing mod_rem kinds (saw $seen)", "mod_rem_pow" in seen && "mod_rem_mul" in seen)
    }
}
