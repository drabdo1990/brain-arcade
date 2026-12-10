package com.example.games

import com.example.core.AppLang

enum class WordKind { LETTER, OPPOSITE, SYNONYM, ODD_WORD }

data class WordTriple(
    val word: String,
    val synonym: String,
    val opposite: String,
    val tier: Int,
)

data class EmojiWord(
    val emoji: String,
    val word: String,
    val tier: Int,
)

data class WordCategory(
    val name: String,
    val words: List<String>,
    val tier: Int,
)

data class WordQuestion(
    val kind: WordKind,
    val prompt: String? = null,
    val emoji: String? = null,
    val tiles: List<String> = emptyList(),
    val options: List<String>,
    val answerIndex: Int,
)

private fun wordTier(sk: Double): Int = when {
    sk < 4.0 -> 1
    sk < 8.0 -> 2
    else -> 3
}

object WordData {
    private val triplesEn: List<WordTriple> = listOf(
        WordTriple("big", "large", "small", 1),
        WordTriple("happy", "glad", "sad", 1),
        WordTriple("fast", "quick", "slow", 1),
        WordTriple("warm", "heated", "cool", 1),
        WordTriple("wet", "damp", "dry", 1),
        WordTriple("loud", "noisy", "quiet", 1),
        WordTriple("old", "aged", "new", 1),
        WordTriple("clean", "tidy", "dirty", 1),
        WordTriple("begin", "start", "end", 1),
        WordTriple("day", "daylight", "night", 1),
        WordTriple("rich", "wealthy", "poor", 1),
        WordTriple("brave", "bold", "afraid", 1),
        WordTriple("full", "packed", "empty", 1),
        WordTriple("difficult", "hard", "easy", 2),
        WordTriple("smart", "clever", "foolish", 2),
        WordTriple("always", "constantly", "never", 2),
        WordTriple("above", "over", "below", 2),
        WordTriple("buy", "purchase", "sell", 2),
        WordTriple("friend", "pal", "enemy", 2),
        WordTriple("question", "query", "answer", 2),
        WordTriple("strange", "weird", "normal", 2),
        WordTriple("remember", "recall", "forget", 2),
        WordTriple("tired", "weary", "rested", 2),
        WordTriple("victory", "triumph", "defeat", 2),
        WordTriple("throw", "toss", "catch", 2),
        WordTriple("light", "glowing", "dark", 2),
        WordTriple("rude", "impolite", "polite", 3),
        WordTriple("generous", "charitable", "selfish", 3),
        WordTriple("careful", "cautious", "careless", 3),
        WordTriple("huge", "enormous", "tiny", 3),
        WordTriple("modern", "recent", "ancient", 3),
        WordTriple("narrow", "tight", "wide", 3),
        WordTriple("shiny", "glossy", "dull", 3),
        WordTriple("valuable", "precious", "worthless", 3),
        WordTriple("arrive", "reach", "depart", 3),
        WordTriple("accept", "agree", "refuse", 3),
        WordTriple("whisper", "murmur", "shout", 3),
        WordTriple("hide", "conceal", "reveal", 3),
        WordTriple("simple", "plain", "complex", 3),
        WordTriple("strong", "powerful", "weak", 3),
    )

    private val triplesAr: List<WordTriple> = listOf(
        WordTriple("كبير", "ضخم", "صغير", 1),
        WordTriple("سعيد", "مسرور", "حزين", 1),
        WordTriple("جميل", "بديع", "قبيح", 1),
        WordTriple("حار", "ساخن", "بارد", 1),
        WordTriple("نظيف", "مرتب", "وسخ", 1),
        WordTriple("طويل", "ممتد", "قصير", 1),
        WordTriple("سهل", "بسيط", "صعب", 1),
        WordTriple("قوي", "متين", "ضعيف", 1),
        WordTriple("جديد", "حديث", "قديم", 1),
        WordTriple("صحيح", "سليم", "خطأ", 1),
        WordTriple("بداية", "مطلع", "نهاية", 1),
        WordTriple("غني", "ثري", "فقير", 1),
        WordTriple("شجاع", "جسور", "خائف", 1),
        WordTriple("ممتلئ", "مليء", "فارغ", 1),
        WordTriple("ذكي", "لبيب", "أحمق", 2),
        WordTriple("دائما", "باستمرار", "أبدا", 2),
        WordTriple("بعيد", "قصي", "قريب", 2),
        WordTriple("صديق", "رفيق", "عدو", 2),
        WordTriple("سؤال", "استفسار", "جواب", 2),
        WordTriple("غريب", "عجيب", "عادي", 2),
        WordTriple("تذكر", "استذكر", "نسي", 2),
        WordTriple("متعب", "مرهق", "مرتاح", 2),
        WordTriple("فاز", "انتصر", "خسر", 2),
        WordTriple("رمى", "قذف", "أمسك", 2),
        WordTriple("مظلم", "معتم", "مضيء", 2),
        WordTriple("هادئ", "ساكن", "صاخب", 2),
        WordTriple("آمن", "سالم", "خطير", 2),
        WordTriple("كثير", "وفير", "قليل", 2),
        WordTriple("وقح", "فظ", "مهذب", 3),
        WordTriple("كريم", "جواد", "بخيل", 3),
        WordTriple("حذر", "يقظ", "متهور", 3),
        WordTriple("عظيم", "هائل", "ضئيل", 3),
        WordTriple("نائم", "راقد", "مستيقظ", 3),
        WordTriple("لامع", "براق", "باهت", 3),
        WordTriple("ثمين", "نفيس", "رخيص", 3),
        WordTriple("وصل", "بلغ", "غادر", 3),
        WordTriple("قبل", "رضي", "رفض", 3),
        WordTriple("ضحك", "قهقه", "بكى", 3),
        WordTriple("أخفى", "كتم", "أظهر", 3),
        WordTriple("واسع", "رحب", "ضيق", 3),
        WordTriple("زاد", "نما", "نقص", 3),
        WordTriple("مدح", "أثنى", "ذم", 3),
    )

    private val emojiEn: List<EmojiWord> = listOf(
        EmojiWord("🐱", "cat", 1),
        EmojiWord("🐶", "dog", 1),
        EmojiWord("🐟", "fish", 1),
        EmojiWord("🐦", "bird", 1),
        EmojiWord("🍎", "apple", 1),
        EmojiWord("🍌", "banana", 1),
        EmojiWord("🌞", "sun", 1),
        EmojiWord("🌙", "moon", 1),
        EmojiWord("⭐", "star", 1),
        EmojiWord("🏠", "house", 1),
        EmojiWord("🚗", "car", 1),
        EmojiWord("🚲", "bike", 1),
        EmojiWord("📚", "book", 1),
        EmojiWord("🌳", "tree", 1),
        EmojiWord("🐘", "elephant", 2),
        EmojiWord("🦒", "giraffe", 2),
        EmojiWord("🐢", "turtle", 2),
        EmojiWord("🦋", "butterfly", 2),
        EmojiWord("🍇", "grapes", 2),
        EmojiWord("🚂", "train", 2),
        EmojiWord("🚀", "rocket", 2),
        EmojiWord("🍕", "pizza", 2),
        EmojiWord("🎸", "guitar", 2),
        EmojiWord("📱", "phone", 2),
        EmojiWord("🏰", "castle", 2),
        EmojiWord("🐍", "snake", 2),
        EmojiWord("🐸", "frog", 2),
        EmojiWord("🧀", "cheese", 2),
        EmojiWord("🌋", "volcano", 3),
        EmojiWord("🦕", "dinosaur", 3),
        EmojiWord("🐊", "crocodile", 3),
        EmojiWord("🦩", "flamingo", 3),
        EmojiWord("🏍️", "motorcycle", 3),
        EmojiWord("🧭", "compass", 3),
        EmojiWord("🔭", "telescope", 3),
        EmojiWord("🌪️", "tornado", 3),
        EmojiWord("🎻", "violin", 3),
        EmojiWord("🐙", "octopus", 3),
        EmojiWord("🦘", "kangaroo", 3),
        EmojiWord("☂️", "umbrella", 3),
        EmojiWord("⛰️", "mountain", 3),
    )

    private val emojiAr: List<EmojiWord> = listOf(
        EmojiWord("🐱", "قط", 1),
        EmojiWord("🐶", "كلب", 1),
        EmojiWord("🐟", "سمك", 1),
        EmojiWord("🐦", "عصفور", 1),
        EmojiWord("🍎", "تفاح", 1),
        EmojiWord("🍌", "موز", 1),
        EmojiWord("🌞", "شمس", 1),
        EmojiWord("🌙", "قمر", 1),
        EmojiWord("⭐", "نجم", 1),
        EmojiWord("🏠", "بيت", 1),
        EmojiWord("🚗", "سيارة", 1),
        EmojiWord("🚲", "دراجة", 1),
        EmojiWord("📚", "كتاب", 1),
        EmojiWord("🌳", "شجرة", 1),
        EmojiWord("🐘", "فيل", 2),
        EmojiWord("🦒", "زرافة", 2),
        EmojiWord("🐢", "سلحفاة", 2),
        EmojiWord("🦋", "فراشة", 2),
        EmojiWord("🍇", "عنب", 2),
        EmojiWord("🚂", "قطار", 2),
        EmojiWord("🚀", "صاروخ", 2),
        EmojiWord("🍕", "بيتزا", 2),
        EmojiWord("🎸", "غيتار", 2),
        EmojiWord("📱", "هاتف", 2),
        EmojiWord("🏰", "قلعة", 2),
        EmojiWord("🐍", "ثعبان", 2),
        EmojiWord("🐸", "ضفدع", 2),
        EmojiWord("🧀", "جبن", 2),
        EmojiWord("🌋", "بركان", 3),
        EmojiWord("🦕", "ديناصور", 3),
        EmojiWord("🐊", "تمساح", 3),
        EmojiWord("🦉", "بومة", 3),
        EmojiWord("🚁", "مروحية", 3),
        EmojiWord("🧭", "بوصلة", 3),
        EmojiWord("🔭", "تلسكوب", 3),
        EmojiWord("🌪️", "إعصار", 3),
        EmojiWord("🎻", "كمان", 3),
        EmojiWord("🐙", "أخطبوط", 3),
        EmojiWord("🦘", "كنغر", 3),
        EmojiWord("☂️", "مظلة", 3),
        EmojiWord("⛰️", "جبل", 3),
        EmojiWord("🐪", "جمل", 3),
    )

    private val categoriesEn: List<WordCategory> = listOf(
        WordCategory("Animals", listOf("horse", "cow", "sheep", "goat", "rabbit"), 1),
        WordCategory("Colors", listOf("red", "blue", "green", "yellow", "black"), 1),
        WordCategory("Vehicles", listOf("bus", "boat", "plane", "truck", "ship"), 1),
        WordCategory("Furniture", listOf("chair", "table", "bed", "sofa", "shelf"), 1),
        WordCategory("Weather", listOf("rain", "snow", "wind", "storm", "fog"), 2),
        WordCategory("Sports", listOf("football", "tennis", "swimming", "running", "boxing"), 2),
        WordCategory("Body parts", listOf("hand", "foot", "nose", "ear", "knee"), 2),
        WordCategory("Tools", listOf("hammer", "screwdriver", "wrench", "drill", "saw"), 2),
        WordCategory("Fruit", listOf("apple", "banana", "orange", "grape", "lemon"), 3),
        WordCategory("Vegetables", listOf("carrot", "potato", "onion", "tomato", "cucumber"), 3),
        WordCategory("Birds", listOf("eagle", "parrot", "sparrow", "pigeon", "crow"), 3),
        WordCategory("Fish", listOf("salmon", "tuna", "shark", "trout", "sardine"), 3),
    )

    private val categoriesAr: List<WordCategory> = listOf(
        WordCategory("حيوانات", listOf("حصان", "بقرة", "خروف", "عنزة", "أرنب"), 1),
        WordCategory("ألوان", listOf("أحمر", "أزرق", "أخضر", "أصفر", "أسود"), 1),
        WordCategory("مركبات", listOf("حافلة", "مترو", "طائرة", "قارب", "شاحنة"), 1),
        WordCategory("أثاث", listOf("كرسي", "طاولة", "سرير", "أريكة", "خزانة"), 1),
        WordCategory("طقس", listOf("مطر", "ثلج", "ريح", "عاصفة", "ضباب"), 2),
        WordCategory("رياضة", listOf("تنس", "سباحة", "جري", "ملاكمة", "مبارزة"), 2),
        WordCategory("أعضاء الجسم", listOf("يد", "قدم", "أنف", "أذن", "ركبة"), 2),
        WordCategory("أدوات", listOf("مطرقة", "مفك", "منشار", "مثقاب", "كماشة"), 2),
        WordCategory("فواكه", listOf("برتقال", "ليمون", "مانجو", "أناناس", "فراولة"), 3),
        WordCategory("خضروات", listOf("جزر", "بطاطس", "بصل", "طماطم", "خيار"), 3),
        WordCategory("طيور", listOf("نسر", "ببغاء", "حمامة", "غراب", "صقر"), 3),
        WordCategory("أسماك", listOf("سلمون", "تونة", "قرش", "سردين", "بلطي"), 3),
    )

    fun triples(lang: AppLang): List<WordTriple> = if (lang == AppLang.AR) triplesAr else triplesEn

    fun emojiWords(lang: AppLang): List<EmojiWord> = if (lang == AppLang.AR) emojiAr else emojiEn

    fun categories(lang: AppLang): List<WordCategory> = if (lang == AppLang.AR) categoriesAr else categoriesEn

    fun allWords(lang: AppLang): Set<String> = buildSet {
        for (e in emojiWords(lang)) add(e.word)
        for (t in triples(lang)) {
            add(t.word)
            add(t.synonym)
            add(t.opposite)
        }
        for (c in categories(lang)) addAll(c.words)
    }
}

private fun wordDistractors(
    lang: AppLang,
    tier: Int,
    triple: WordTriple,
    answer: String,
    trap: String? = null,
): List<String> {
    val result = mutableListOf<String>()
    if (trap != null) result.add(trap)
    val forbidden = setOf(triple.word, triple.synonym, triple.opposite)
    val pool = GameUtil.shuffle(WordData.triples(lang).filter { it.tier == tier })
    for (other in pool) {
        if (result.size >= 3) break
        if (other === triple) continue
        for (cand in listOf(other.word, other.synonym, other.opposite)) {
            if (result.size >= 3) break
            if (cand !in forbidden && cand != answer && cand !in result) {
                result.add(cand)
            }
        }
    }
    return result
}

object MissingLetterGenerator {
    private val alphabetEn: List<String> = "abcdefghijklmnopqrstuvwxyz".map { it.toString() }
    private val alphabetAr: List<String> = listOf(
        "ا", "ب", "ت", "ث", "ج", "ح", "خ", "د", "ذ", "ر", "ز", "س", "ش", "ص",
        "ض", "ط", "ظ", "ع", "غ", "ف", "ق", "ك", "ل", "م", "ن", "ه", "و", "ي",
    )

    private val lookGroupsEn: List<List<String>> = listOf(
        listOf("b", "d", "p", "q"),
        listOf("m", "n", "u"),
        listOf("i", "l", "t", "j"),
        listOf("c", "e", "o", "a"),
        listOf("g", "q", "y"),
        listOf("f", "t"),
        listOf("v", "w"),
    )

    private val lookGroupsAr: List<List<String>> = listOf(
        listOf("ب", "ت", "ث", "ن", "ي"),
        listOf("ج", "ح", "خ"),
        listOf("د", "ذ"),
        listOf("ر", "ز"),
        listOf("س", "ش"),
        listOf("ص", "ض"),
        listOf("ط", "ظ"),
        listOf("ع", "غ"),
        listOf("ف", "ق"),
        listOf("ة", "ه", "ت"),
        listOf("أ", "إ", "ا"),
        listOf("ى", "ي"),
    )

    fun generate(sk: Double, lang: AppLang): WordQuestion {
        val tier = wordTier(sk)
        val item = GameUtil.pick(WordData.emojiWords(lang).filter { it.tier == tier })
        val letters = item.word.map { it.toString() }
        val gap = if (tier == 1) GameUtil.rnd(1, letters.lastIndex) else GameUtil.rnd(0, letters.lastIndex)
        val answer = letters[gap]
        val tiles = letters.toMutableList().apply { this[gap] = "_" }

        val dictionary = WordData.allWords(lang)
        val alphabet = if (lang == AppLang.EN) alphabetEn else alphabetAr
        val lookGroups = if (lang == AppLang.EN) lookGroupsEn else lookGroupsAr

        fun spells(ch: String): String =
            letters.toMutableList().apply { this[gap] = ch }.joinToString("")

        fun allowed(ch: String): Boolean = ch != answer && spells(ch) !in dictionary

        val matchingLook = lookGroups.filter { answer in it }.flatten()
        val orderedCandidates = if (tier == 1 || matchingLook.isEmpty()) {
            GameUtil.shuffle(alphabet)
        } else {
            val otherLook = lookGroups.filter { answer !in it }.flatten()
            GameUtil.shuffle(matchingLook) + GameUtil.shuffle(otherLook)
        }

        val primary = orderedCandidates.distinct().filter(::allowed).take(3)
        val fallback = GameUtil.shuffle(alphabet).filter(::allowed)
        val distractors = (primary + fallback).distinct().take(3)
        val options = GameUtil.shuffle(distractors + answer)

        return WordQuestion(
            kind = WordKind.LETTER,
            prompt = null,
            emoji = item.emoji,
            tiles = tiles,
            options = options,
            answerIndex = options.indexOf(answer),
        )
    }
}

object OppositeGenerator {
    fun generate(sk: Double, lang: AppLang): WordQuestion {
        val tier = wordTier(sk)
        val triple = GameUtil.pick(WordData.triples(lang).filter { it.tier == tier })
        val answer = triple.opposite
        val trap = if (tier == 3) triple.synonym else null
        val distractors = wordDistractors(lang, tier, triple, answer, trap)
        val options = GameUtil.shuffle(distractors + answer)
        return WordQuestion(
            kind = WordKind.OPPOSITE,
            prompt = triple.word,
            options = options,
            answerIndex = options.indexOf(answer),
        )
    }
}

object SynonymGenerator {
    fun generate(sk: Double, lang: AppLang): WordQuestion {
        val tier = wordTier(sk)
        val triple = GameUtil.pick(WordData.triples(lang).filter { it.tier == tier })
        val answer = triple.synonym
        val trap = if (tier == 3) triple.opposite else null
        val distractors = wordDistractors(lang, tier, triple, answer, trap)
        val options = GameUtil.shuffle(distractors + answer)
        return WordQuestion(
            kind = WordKind.SYNONYM,
            prompt = triple.word,
            options = options,
            answerIndex = options.indexOf(answer),
        )
    }
}

object OddWordGenerator {
    fun generate(sk: Double, lang: AppLang): WordQuestion {
        val tier = wordTier(sk)
        val cats = WordData.categories(lang).filter { it.tier == tier }
        val mainCat = GameUtil.pick(cats)
        val otherCat = GameUtil.pick(cats.filter { it !== mainCat })
        val oddWord = GameUtil.pick(otherCat.words)
        val trio = GameUtil.shuffle(mainCat.words).take(3)
        val options = GameUtil.shuffle(trio + oddWord)
        return WordQuestion(
            kind = WordKind.ODD_WORD,
            options = options,
            answerIndex = options.indexOf(oddWord),
        )
    }
}
