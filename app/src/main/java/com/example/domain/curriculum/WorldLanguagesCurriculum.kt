package com.example.domain.curriculum

import com.example.domain.model.CourseUnit
import com.example.domain.model.Exercise
import com.example.domain.model.LearningTrack
import com.example.domain.model.LessonMemoryGuide
import com.example.domain.model.LessonNode
import com.example.domain.model.MemoryCardItem
import com.example.domain.model.TrackCategory
import com.example.domain.model.TrackColorToken

private data class LanguageMnemonics(
    val helloHook: String,
    val thanksHook: String,
    val numberHook: String,
    val sceneStory: String
)

data class LanguageSeed(
    val id: String,
    val title: String,
    val nativeTitle: String,
    val emoji: String,
    val ttsLocaleTag: String,
    val colorToken: TrackColorToken,
    val hello: String,
    val thankYou: String,
    val goodMorning: String,
    val water: String,
    val friend: String,
    val iLearn: String,
    val howAreYou: String,
    val yes: String,
    val no: String,
    val oneTwoThree: String,
    val sentenceWords: List<String>,
    val sentenceTranslation: String
)

object WorldLanguagesCurriculum {

    private val mnemonicByLanguageId: Map<String, LanguageMnemonics> = mapOf(
        "english" to LanguageMnemonics(
            helloHook = "'Hello' derken elini sallayan neşeli bir yüz hayal et — 'Hel-lo' melodisi kapıyı açar!",
            thanksHook = "'Thank you' ifadesindeki 'th' sesini dilini dişlerinin arasına hafifçe dokundurarak çıkar.",
            numberHook = "One-Two-Three ritmi tıpkı dans adımı sayar gibi: 1-2-3!",
            sceneStory = "Londra'da güneşli bir kafeye girdiğini hayal et! Baristaya gülümseyip 'Hello' dediğin an buzlar erir; kahveni alırken 'Thank you' demek ise günü güzelleştirir."
        ),
        "spanish" to LanguageMnemonics(
            helloHook = "'Hola' yazılır ama baştaki H sessizdir — doğrudan sıcak bir 'O-la!' diye okunur!",
            thanksHook = "'Gracias' kelimesi 'zarafet/lütuf' (grace) kökünden gelir: zarif bir 'Gras-yas!'",
            numberHook = "Uno (tek/1) kart oyununu düşün! Sonra Dos (2) ve Tres (3) gelir.",
            sceneStory = "Madrid'de sıcak bir meydana adım attığını düşün! Herkes neşeyle 'Hola!' diye selamlaşıyor, H harfi ise güneşin altında görünmez oluyor."
        ),
        "french" to LanguageMnemonics(
            helloHook = "'Bonjour' = Bon (iyi) + Jour (gün)! Yani kelimesi kelimesine 'İyi günler' demek.",
            thanksHook = "'Merci' zaten Türkçemize 'Mersi' olarak geçmiş en tanıdık dost kelimemiz!",
            numberHook = "Un (1), Deux (2), Trois (3) — sondaki harfler Fransızcada genelde fısıltı gibi sessiz kalır.",
            sceneStory = "Paris'te taze kruvasan kokulu bir fırına giriyorsun! Fırıncıya 'Bonjour' deyip ekmeğini aldığında 'Merci beaucoup' demek bütün kapıları açar."
        ),
        "german" to LanguageMnemonics(
            helloHook = "'Hallo' ile 'Merhaba' derken 'Guten Morgen' ise 'İyi Sabahlar' (Good Morning ikizi) demek!",
            thanksHook = "'Danke' İngilizce 'Thank' ile aynı kökten gelir; 'şön' (schön) ise 'güzel/çok' anlamı katar.",
            numberHook = "Eins-Zwei-Drei (Ayns-Zvay-Dray) — yürüyüş marşı gibi güçlü ve ritmik!",
            sceneStory = "Berlin'de bir arkadaşınla buluştuğunu hayal et! Almanca ve İngilizce kuzen dillerdir: 'Wasser = Water', 'Freund = Friend', 'Hallo = Hello' — yarısını şimdiden biliyorsun!"
        ),
        "japanese" to LanguageMnemonics(
            helloHook = "'Konnichiwa' = 'Kon-ni-çi-va': gün ortası selamı! Sabahları ise enerjik 'Ohayō!' denir.",
            thanksHook = "'Arigatō' kelimesini 'Ağrı dağı kadar teşekkürler!' diye kodlarsan bir daha asla unutmazsın!",
            numberHook = "İçi (1), Ni (2), San (3) — 3 kısa ve net heceyle sayılır.",
            sceneStory = "Tokyo'da sakura ağaçlarının altında yürüdüğünü hayal et! Eğilip nazikçe 'Konnichiwa' dediğinde ve 'Arigatō' ile teşekkür ettiğinde yüzlerde hemen bir gülümseme belirir."
        ),
        "korean" to LanguageMnemonics(
            helloHook = "'An-nyeong-ha-se-yo' 5 hecelik saygılı ve melodik bir selamdır; arkadaşlara kısaca 'Annyeong!' denir.",
            thanksHook = "'Gamsahamnida' duyduğunda 'Gam-sa-ham-ni-da' ritmini alkışlayarak tekrarla!",
            numberHook = "Hana (1), Dul (2), Set (3) — tekvando sayımından tanıdık gelir: Hana-Dul-Set!",
            sceneStory = "Seul'de canlı bir sokak lezzetleri durağındasın! Başını hafifçe eğerek 'Annyeonghaseyo' demek Kore kültüründe büyük saygı ve sıcaklık gösterir."
        ),
        "arabic" to LanguageMnemonics(
            helloHook = "'Marhaban' Türkçedeki 'Merhaba' ile aynı kökten! Zaten kalbinde bildiğin kelime.",
            thanksHook = "'Shukran' (Şükran) Türkçedeki 'şükür/şükran' kelimesiyle birebir aynı köktendir!",
            numberHook = "Vahid (1), İsnan (2), Selase (3) — sağdan sola akan zarif hat yazısıyla sayılır.",
            sceneStory = "Türkçedeki pek çok sıcak kelime Arapça ile akrabadır: Merhaba ↔ Marhaban, Şükür ↔ Shukran, Sabah ↔ Sabah al-khair!"
        ),
        "italian" to LanguageMnemonics(
            helloHook = "'Ciao' (Çav) hem 'Merhaba' hem 'Hoşça kal' yerine geçen sihirli joker kelimedir!",
            thanksHook = "'Grazie' (Gratsi-ye) el hareketleriyle söylenen melodik bir teşekkürdür.",
            numberHook = "Uno (1), Due (2), Tre (3) — müzik notaları gibi akıcı!",
            sceneStory = "Roma'da bir dondurmacıdasın! İçeri girerken de çıkarken de gülümseyerek 'Ciao!' diyebilir, dondurmanı alınca 'Grazie!' ile teşekkür edebilirsin."
        ),
        "chinese" to LanguageMnemonics(
            helloHook = "'Nǐ hǎo' (Ni hao) kelimesi 'Sen iyi (misin)' anlamından doğmuş sıcacık bir selamdır.",
            thanksHook = "'Xièxie' (Şye-şye) iki kez tekrar edilen kibar bir teşekkürdür — tıpkı 'çok çok sağ ol' gibi!",
            numberHook = "Çince 1-2-3 yazımı en kolayıdır: 一 (1 çizgi), 二 (2 çizgi), 三 (3 çizgi)!",
            sceneStory = "Çin rakamları çizgi sayısı kadar nettir: 1 için bir çizgi (一), 2 için iki çizgi (二), 3 için üç çizgi (三)!"
        ),
        "russian" to LanguageMnemonics(
            helloHook = "'Privet' (Privyet) arkadaşça 'Selam!' demektir — 'P' harfiyle başlar, enerjiktir!",
            thanksHook = "'Spasibo' (Spasiba) kelimesini 'Sağ ol, pas geçme, teşekkür et!' çağrışımıyla hatırla.",
            numberHook = "Odin (1), Dva (2), Tri (3) — son iki sayı 'iki-üç' sesine çok benzer!",
            sceneStory = "Moskova'da karlı bir günde sıcak çay içtiğini hayal et! Arkadaşına 'Privet!' diye seslenip sıcak çay için 'Spasibo!' diyorsun."
        )
    )

    private fun mnemonicsFor(seed: LanguageSeed): LanguageMnemonics {
        return mnemonicByLanguageId[seed.id] ?: LanguageMnemonics(
            helloHook = "'${seed.hello}' ifadesini sesli söyleyip el sallama hareketiyle eşleştir!",
            thanksHook = "'${seed.thankYou}' kelimesini gülümseyerek 2 kez yüksek sesle tekrarla; kas hafızan hemen yakalar.",
            numberHook = "${seed.oneTwoThree} ritmini parmaklarınla 1-2-3 diye sayarak melodikleştir.",
            sceneStory = "Yeni bir ülkede ilk günün olduğunu hayal et! ${seed.title} konuşan biriyle göz göze gelip '${seed.hello}' dediğin an ortak bir köprü kurarsın."
        )
    }

    private val languageSeeds = listOf(
        LanguageSeed(
            id = "english",
            title = "İngilizce",
            nativeTitle = "English",
            emoji = "🇬🇧",
            ttsLocaleTag = "en-US",
            colorToken = TrackColorToken.EMERALD,
            hello = "Hello",
            thankYou = "Thank you",
            goodMorning = "Good morning",
            water = "Water",
            friend = "Friend",
            iLearn = "I am learning English",
            howAreYou = "How are you?",
            yes = "Yes",
            no = "No",
            oneTwoThree = "One, two, three",
            sentenceWords = listOf("I", "love", "learning", "new", "languages"),
            sentenceTranslation = "Yeni diller öğrenmeyi seviyorum"
        ),
        LanguageSeed(
            id = "turkish",
            title = "Türkçe",
            nativeTitle = "Türkçe",
            emoji = "🇹🇷",
            ttsLocaleTag = "tr-TR",
            colorToken = TrackColorToken.TANGERINE,
            hello = "Merhaba",
            thankYou = "Teşekkür ederim",
            goodMorning = "Günaydın",
            water = "Su",
            friend = "Arkadaş",
            iLearn = "Türkçe öğreniyorum",
            howAreYou = "Nasılsın?",
            yes = "Evet",
            no = "Hayır",
            oneTwoThree = "Bir, iki, üç",
            sentenceWords = listOf("Bugün", "yeni", "kelimeler", "öğreniyorum"),
            sentenceTranslation = "Today I am learning new words"
        ),
        LanguageSeed(
            id = "spanish",
            title = "İspanyolca",
            nativeTitle = "Español",
            emoji = "🇪🇸",
            ttsLocaleTag = "es-ES",
            colorToken = TrackColorToken.GOLD,
            hello = "Hola",
            thankYou = "Gracias",
            goodMorning = "Buenos días",
            water = "Agua",
            friend = "Amigo",
            iLearn = "Estoy aprendiendo español",
            howAreYou = "¿Cómo estás?",
            yes = "Sí",
            no = "No",
            oneTwoThree = "Uno, dos, tres",
            sentenceWords = listOf("Yo", "bebo", "agua", "fresca"),
            sentenceTranslation = "Ben taze su içiyorum"
        ),
        LanguageSeed(
            id = "german",
            title = "Almanca",
            nativeTitle = "Deutsch",
            emoji = "🇩🇪",
            ttsLocaleTag = "de-DE",
            colorToken = TrackColorToken.PLUM,
            hello = "Hallo",
            thankYou = "Danke schön",
            goodMorning = "Guten Morgen",
            water = "Wasser",
            friend = "Freund",
            iLearn = "Ich lerne Deutsch",
            howAreYou = "Wie geht es dir?",
            yes = "Ja",
            no = "Nein",
            oneTwoThree = "Eins, zwei, drei",
            sentenceWords = listOf("Ich", "trinke", "gerne", "Kaffee"),
            sentenceTranslation = "Kahve içmeyi severim"
        ),
        LanguageSeed(
            id = "french",
            title = "Fransızca",
            nativeTitle = "Français",
            emoji = "🇫🇷",
            ttsLocaleTag = "fr-FR",
            colorToken = TrackColorToken.COBALT,
            hello = "Bonjour",
            thankYou = "Merci beaucoup",
            goodMorning = "Bon matin",
            water = "Eau",
            friend = "Ami",
            iLearn = "J'apprends le français",
            howAreYou = "Comment ça va ?",
            yes = "Oui",
            no = "Non",
            oneTwoThree = "Un, deux, trois",
            sentenceWords = listOf("Je", "parle", "un", "peu", "français"),
            sentenceTranslation = "Biraz Fransızca konuşuyorum"
        ),
        LanguageSeed(
            id = "japanese",
            title = "Japonca",
            nativeTitle = "日本語 (Nihongo)",
            emoji = "🇯🇵",
            ttsLocaleTag = "ja-JP",
            colorToken = TrackColorToken.TANGERINE,
            hello = "こんにちは (Konnichiwa)",
            thankYou = "ありがとう (Arigatō)",
            goodMorning = "おはよう (Ohayō)",
            water = "みず (Mizu)",
            friend = "ともだち (Tomodachi)",
            iLearn = "日本語を勉強しています",
            howAreYou = "お元気ですか？",
            yes = "はい (Hai)",
            no = "いいえ (Iie)",
            oneTwoThree = "いち、に、さん",
            sentenceWords = listOf("わたしは", "にほんごを", "べんきょうします"),
            sentenceTranslation = "Ben Japonca çalışıyorum"
        ),
        LanguageSeed(
            id = "korean",
            title = "Korece",
            nativeTitle = "한국어 (Hangugeo)",
            emoji = "🇰🇷",
            ttsLocaleTag = "ko-KR",
            colorToken = TrackColorToken.COBALT,
            hello = "안녕하세요 (Annyeonghaseyo)",
            thankYou = "감사합니다 (Gamsahamnida)",
            goodMorning = "좋은 아침 (Joheun achim)",
            water = "물 (Mul)",
            friend = "친구 (Chingu)",
            iLearn = "한국어를 배우고 있어요",
            howAreYou = "잘 지내세요?",
            yes = "네 (Ne)",
            no = "아니요 (Aniyo)",
            oneTwoThree = "하나, 둘, 셋",
            sentenceWords = listOf("저는", "한국어를", "사랑해요"),
            sentenceTranslation = "Koreceyi seviyorum"
        ),
        LanguageSeed(
            id = "arabic",
            title = "Arapça",
            nativeTitle = "العربية (Al-Arabiyya)",
            emoji = "🇸🇦",
            ttsLocaleTag = "ar-SA",
            colorToken = TrackColorToken.EMERALD,
            hello = "مرحباً (Marhaban)",
            thankYou = "شكراً (Shukran)",
            goodMorning = "صباح الخير (Sabah al-khair)",
            water = "ماء (Ma')",
            friend = "صديق (Sadiq)",
            iLearn = "أنا أتعلم العربية",
            howAreYou = "كيف حالك؟",
            yes = "نعم (Na'am)",
            no = "لا (La)",
            oneTwoThree = "واحد، اثنان، ثلاثة",
            sentenceWords = listOf("أنا", "أحب", "تعلم", "اللغات"),
            sentenceTranslation = "Dilleri öğrenmeyi seviyorum"
        ),
        LanguageSeed(
            id = "italian",
            title = "İtalyanca",
            nativeTitle = "Italiano",
            emoji = "🇮🇹",
            ttsLocaleTag = "it-IT",
            colorToken = TrackColorToken.TEAL,
            hello = "Ciao",
            thankYou = "Grazie",
            goodMorning = "Buongiorno",
            water = "Acqua",
            friend = "Amico",
            iLearn = "Sto imparando l'italiano",
            howAreYou = "Come stai?",
            yes = "Sì",
            no = "No",
            oneTwoThree = "Uno, due, tre",
            sentenceWords = listOf("Mi", "piace", "parlare", "italiano"),
            sentenceTranslation = "İtalyanca konuşmayı seviyorum"
        ),
        LanguageSeed(
            id = "chinese",
            title = "Çince (Mandarin)",
            nativeTitle = "中文 (Zhōngwén)",
            emoji = "🇨🇳",
            ttsLocaleTag = "zh-CN",
            colorToken = TrackColorToken.TANGERINE,
            hello = "你好 (Nǐ hǎo)",
            thankYou = "谢谢 (Xièxie)",
            goodMorning = "早上好 (Zǎoshang hǎo)",
            water = "水 (Shuǐ)",
            friend = "朋友 (Péngyou)",
            iLearn = "我在学中文",
            howAreYou = "你好吗？",
            yes = "是 (Shì)",
            no = "不是 (Bú shì)",
            oneTwoThree = "一、二、三",
            sentenceWords = listOf("我", "喜欢", "学习", "中文"),
            sentenceTranslation = "Çince öğrenmeyi seviyorum"
        ),
        LanguageSeed(
            id = "portuguese",
            title = "Portekizce",
            nativeTitle = "Português",
            emoji = "🇧🇷",
            ttsLocaleTag = "pt-BR",
            colorToken = TrackColorToken.EMERALD,
            hello = "Olá",
            thankYou = "Obrigado",
            goodMorning = "Bom dia",
            water = "Água",
            friend = "Amigo",
            iLearn = "Eu estou aprendendo português",
            howAreYou = "Tudo bem?",
            yes = "Sim",
            no = "Não",
            oneTwoThree = "Um, dois, três",
            sentenceWords = listOf("Eu", "gosto", "de", "aprender"),
            sentenceTranslation = "Öğrenmekten hoşlanıyorum"
        ),
        LanguageSeed(
            id = "russian",
            title = "Rusça",
            nativeTitle = "Русский (Russkiy)",
            emoji = "🇷🇺",
            ttsLocaleTag = "ru-RU",
            colorToken = TrackColorToken.PLUM,
            hello = "Привет (Privet)",
            thankYou = "Спасибо (Spasibo)",
            goodMorning = "Доброе утро",
            water = "Вода (Voda)",
            friend = "Друг (Drug)",
            iLearn = "Я учу русский язык",
            howAreYou = "Как дела?",
            yes = "Да (Da)",
            no = "Нет (Net)",
            oneTwoThree = "Один, два, три",
            sentenceWords = listOf("Я", "изучаю", "новый", "язык"),
            sentenceTranslation = "Yeni bir dil öğreniyorum"
        )
    )

    val additionalWorldLanguages: List<LanguageSeed> = listOf(
        LanguageSeed("dutch", "Hollandaca", "Nederlands", "🇳🇱", "nl-NL", TrackColorToken.TANGERINE, "Hallo", "Dank je wel", "Goedemorgen", "Water", "Vriend", "Ik leer Nederlands", "Hoe gaat het?", "Ja", "Nee", "Een, twee, drie", listOf("Ik", "leer", "graag", "talen"), "Dilleri severek öğreniyorum"),
        LanguageSeed("greek", "Yunanca", "Ελληνικά", "🇬🇷", "el-GR", TrackColorToken.COBALT, "Γεια σου (Yia sou)", "Ευχαριστώ (Efharisto)", "Καλημέρα (Kalimera)", "Νερό (Nero)", "Φίλος (Filos)", "Μαθαίνω ελληνικά", "Τι κάνεις;", "Ναι (Nai)", "Όχι (Ohi)", "Ένα, δύο, τρία", listOf("Μαθαίνω", "νέες", "λέξεις"), "Yeni kelimeler öğreniyorum"),
        LanguageSeed("swedish", "İsveççe", "Svenska", "🇸🇪", "sv-SE", TrackColorToken.GOLD, "Hej", "Tack", "God morgon", "Vatten", "Vän", "Jag lär mig svenska", "Hur mår du?", "Ja", "Nej", "Ett, två, tre", listOf("Jag", "älskar", "att", "lära"), "Öğrenmeyi seviyorum"),
        LanguageSeed("hindi", "Hintçe", "हिन्दी (Hindi)", "🇮🇳", "hi-IN", TrackColorToken.TANGERINE, "नमस्ते (Namaste)", "धन्यवाद (Dhanyavaad)", "सुप्रभात (Suprabhat)", "पानी (Paani)", "दोस्त (Dost)", "मैं हिन्दी सीख रहा हूँ", "आप कैसे हैं?", "हाँ (Haan)", "नहीं (Nahin)", "एक, दो, तीन", listOf("मैं", "हिन्दी", "सीखता", "हूँ"), "Hintçe öğreniyorum"),
        LanguageSeed("azerbaijani", "Azerbaycan Türkçesi", "Azərbaycan dili", "🇦🇿", "az-AZ", TrackColorToken.EMERALD, "Salam", "Təşəkkür edirəm", "Sabahınız xeyir", "Su", "Dost", "Mən öyrənirəm", "Necəsən?", "Bəli", "Xeyr", "Bir, iki, üç", listOf("Mən", "yeni", "dil", "öyrənirəm"), "Yeni dil öğreniyorum"),
        LanguageSeed("persian", "Farsça", "فارسی (Farsi)", "🇮🇷", "fa-IR", TrackColorToken.PLUM, "سلام (Salam)", "ممنون (Mamnoon)", "صبح بخیر (Sobh bekheir)", "آب (Ab)", "دوست (Doost)", "من فارسی یاد می‌گیرم", "حالت چطوره؟", "بله (Bale)", "نه (Na)", "یک، دو، سه", listOf("من", "زبان", "یاد", "می‌گیرم"), "Dil öğreniyorum"),
        LanguageSeed("polish", "Lehçe", "Polski", "🇵🇱", "pl-PL", TrackColorToken.TANGERINE, "Cześć", "Dziękuję", "Dzień dobry", "Woda", "Przyjaciel", "Uczę się polskiego", "Jak się masz?", "Tak", "Nie", "Jeden, dwa, trzy", listOf("Lubię", "uczyć", "się", "języków"), "Dil öğrenmeyi seviyorum"),
        LanguageSeed("latin", "Latince", "Latina", "🏛️", "la", TrackColorToken.GOLD, "Salve", "Gratias tibi", "Bonum mane", "Aqua", "Amicus", "Linguam Latinam disco", "Quid agis?", "Ita", "Non", "Unus, duo, tres", listOf("Ego", "linguam", "Latinam", "disco"), "Latince öğreniyorum"),
        LanguageSeed("swahili", "Svahili", "Kiswahili", "🇰🇪", "sw-KE", TrackColorToken.TEAL, "Jambo / Habari", "Asante", "Habari za asubuhi", "Maji", "Rafiki", "Ninajifunza Kiswahili", "Habari yako?", "Ndiyo", "Hapana", "Moja, mbili, tatu", listOf("Ninapenda", "kujifunza", "lugha"), "Dil öğrenmeyi seviyorum"),
        LanguageSeed("indonesian", "Endonezce", "Bahasa Indonesia", "🇮🇩", "id-ID", TrackColorToken.TANGERINE, "Halo", "Terima kasih", "Selamat pagi", "Air", "Teman", "Saya belajar bahasa", "Apa kabar?", "Ya", "Tidak", "Satu, dua, tiga", listOf("Saya", "suka", "belajar", "bahasa"), "Dil öğrenmeyi seviyorum")
    )

    val allBuiltInTracks: List<LearningTrack> by lazy {
        val primary = languageSeeds.map { buildTrackFromSeed(it) }
        val extra = additionalWorldLanguages.map { buildTrackFromSeed(it) }
        listOf(
            primary.first { it.id == "english" },
            MathAndChessCurriculum.mathTrack,
            MathAndChessCurriculum.chessTrack
        ) + primary.filter { it.id != "english" } + extra
    }

    val totalLessonCount: Int by lazy {
        allBuiltInTracks.sumOf { track -> track.units.sumOf { it.lessons.size } }
    }

    fun getTrackById(id: String, customTitle: String? = null): LearningTrack {
        allBuiltInTracks.firstOrNull { it.id == id }?.let { return it }
        val title = customTitle ?: id.removePrefix("custom_").replaceFirstChar { it.uppercase() }
        return buildCustomLanguageTrack(trackId = id, languageName = title)
    }

    fun buildCustomLanguageTrack(trackId: String, languageName: String): LearningTrack {
        val cleanName = languageName.trim().ifBlank { "Evrensel Dil" }
        return LearningTrack(
            id = trackId,
            title = cleanName,
            nativeTitle = "$cleanName (Özel Dil Kursu)",
            emoji = "🌐",
            category = TrackCategory.LANGUAGE,
            colorToken = TrackColorToken.PLUM,
            ttsLocaleTag = null,
            isCustom = true,
            units = listOf(
                CourseUnit(
                    id = "${trackId}_u1",
                    title = "Ünite 1: $cleanName Temelleri",
                    subtitle = "Selamlaşma, temel ifadeler ve kelime pratiği",
                    lessons = listOf(
                        LessonNode(
                            id = "${trackId}_l1",
                            title = "İlk Adımlar ($cleanName)",
                            description = "Her dilde iletişimin altın anahtarları",
                            xpReward = 25,
                            memoryGuide = LessonMemoryGuide(
                                hookTitle = "3 Altın Kelime Kuralı",
                                storyIntro = "$cleanName öğrenirken ilk gün 100 kelime ezberlemene gerek yok! Bir kapıdan içeri girerken yalnızca 'Merhaba', 'Teşekkür ederim' ve 'Evet/Hayır' üçlüsünü bilmen sohbeti başlatmaya yeter.",
                                visualAnchor = "👋 Selamlaşma → 🙏 Teşekkür → 💬 İlk Cümle",
                                goldenRule = "Her yeni kelimeyi bir jestle (el sallama, baş sallama) eşleştirirsen 3 kat daha kalıcı olur!",
                                keyCards = listOf(
                                    MemoryCardItem(
                                        term = "Selamlaşma",
                                        meaning = "Merhaba / Günaydın",
                                        memoryTrick = "El sallama hareketiyle birlikte sesli söyle!"
                                    ),
                                    MemoryCardItem(
                                        term = "Nezaket",
                                        meaning = "Teşekkür ederim",
                                        memoryTrick = "Gülümseyerek söylenen her teşekkür hemen samimiyet kurar."
                                    )
                                )
                            ),
                            exercises = listOf(
                                Exercise.MultipleChoice(
                                    prompt = "Yeni bir dil öğrenirken ilk öğrenilen sosyal ifade hangisidir?",
                                    highlightText = "$cleanName • Selamlaşma",
                                    options = listOf("Merhaba / Günaydın", "Hesap lütfen", "Tren nerede?", "Saat kaç?"),
                                    correctIndex = 0,
                                    explanation = "Tüm dillerde sıcak bir merhaba ile başlamak iletişimin kapısını açar!",
                                    memoryHook = "İlk karşılaşmada önce göz teması ve sıcak bir selam!"
                                ),
                                Exercise.MatchPairs(
                                    prompt = "Temel iletişim kavramlarını eşleştir",
                                    pairs = listOf(
                                        "Selamlaşma" to "Merhaba",
                                        "Nezaket" to "Teşekkür ederim",
                                        "Onay" to "Evet",
                                        "Veda" to "Görüşürüz"
                                    ),
                                    explanation = "$cleanName pratiğin harika ilerliyor!",
                                    memoryHook = "Selamlaşma ile başla, nezaketle devam et, vedayla bitir."
                                ),
                                Exercise.WordOrder(
                                    prompt = "Öğrenme cümlesini sıraya diz",
                                    sourceSentence = "$cleanName öğrenmeye bugün başlıyorum",
                                    wordBank = listOf("başlıyorum", cleanName, "bugün", "öğrenmeye"),
                                    correctWords = listOf(cleanName, "öğrenmeye", "bugün", "başlıyorum"),
                                    explanation = "Mükemmel! M3-Lingo ile her gün $cleanName pratiği yapabilirsin.",
                                    memoryHook = "Önce neyi ($cleanName), sonra ne zaman (bugün), en sonda eylemi (başlıyorum) koy!"
                                )
                            )
                        ),
                        LessonNode(
                            id = "${trackId}_l2",
                            title = "Günlük İletişim",
                            description = "Temel sorular ve pratik diyaloglar",
                            xpReward = 30,
                            memoryGuide = LessonMemoryGuide(
                                hookTitle = "Sohbet Köprüsü: Soru + Nezaket",
                                storyIntro = "Sadece tek kelimeler söylemek yerine karşındakine halini sorup kibar bir cevap verdiğinde sohbet canlı bir oyuna dönüşür!",
                                visualAnchor = "😊 Nasılsın? → 🙏 Teşekkür → 🌟 Rica ederim",
                                goldenRule = "Karşılık verme kalıplarını çiftler halinde öğren: Teşekkür → Rica ederim!",
                                keyCards = listOf(
                                    MemoryCardItem(
                                        term = "Hal Hatır",
                                        meaning = "Nasılsın?",
                                        memoryTrick = "Soru işaretiyle ses tonunu hafifçe yukarı kaldır!"
                                    ),
                                    MemoryCardItem(
                                        term = "Nezaket Zinciri",
                                        meaning = "Rica ederim",
                                        memoryTrick = "Teşekkür duyar duymaz otomatik refleks olarak gelsin."
                                    )
                                )
                            ),
                            exercises = listOf(
                                Exercise.MultipleChoice(
                                    prompt = "Birine halini hatırını sormak için hangi kalıp kullanılır?",
                                    highlightText = "$cleanName • Günlük Sohbet",
                                    options = listOf("Nasılsın?", "Dün yağmur yağdı", "Mavi kitap", "Üç elma"),
                                    correctIndex = 0,
                                    explanation = "Günlük sohbette 'Nasılsın?' sorusu her dilde en temel köprüdür.",
                                    memoryHook = "Karşındaki kişiyi merak ettiğini gösteren tek soru kalıbı!"
                                ),
                                Exercise.MultipleChoice(
                                    prompt = "Kibar bir teşekkürden sonra ne söylenir?",
                                    highlightText = "$cleanName • Nezaket",
                                    options = listOf("Rica ederim", "Hoşça kal", "Pardon", "Yarın"),
                                    correctIndex = 0,
                                    explanation = "Harika! Nezaket ifadeleri tüm kültürlerde aynı sıcaklığı taşır.",
                                    memoryHook = "'Teşekkür' ile 'Rica ederim' ayrılmaz ikilidir."
                                )
                            )
                        )
                    )
                )
            )
        )
    }

    private fun buildTrackFromSeed(seed: LanguageSeed): LearningTrack {
        val isTurkishCourse = seed.id == "turkish"
        val helloMeaning = if (isTurkishCourse) "Hello" else "Merhaba"
        val thanksMeaning = if (isTurkishCourse) "Thank you" else "Teşekkür ederim"
        val morningMeaning = if (isTurkishCourse) "Good morning" else "Günaydın"
        val waterMeaning = if (isTurkishCourse) "Water" else "Su"
        val friendMeaning = if (isTurkishCourse) "Friend" else "Arkadaş"
        val howAreYouMeaning = if (isTurkishCourse) "How are you?" else "Nasılsın?"
        val yesMeaning = if (isTurkishCourse) "Yes" else "Evet"
        val noMeaning = if (isTurkishCourse) "No" else "Hayır"
        val mnemonics = mnemonicsFor(seed)

        val baseUnits = listOf(
                CourseUnit(
                    id = "${seed.id}_u1",
                    title = "Ünite 1: Selamlaşma & İlk Sözcükler",
                    subtitle = "${seed.nativeTitle} ile tanış ve temel ifadeleri kur",
                    lessons = listOf(
                        LessonNode(
                            id = "${seed.id}_l1",
                            title = "Merhaba & Nezaket",
                            description = "İlk selamlaşma ve teşekkür ifadeleri",
                            xpReward = 25,
                            memoryGuide = LessonMemoryGuide(
                                hookTitle = "${seed.title} İlk Buluşma Sahnesi",
                                storyIntro = mnemonics.sceneStory,
                                visualAnchor = "${seed.emoji} ${seed.hello}  •  🙏 ${seed.thankYou}",
                                goldenRule = "Kelimeleri sessiz okuma; hoparlör simgesine basıp sesini taklit ederek 2 kez tekrar et!",
                                keyCards = listOf(
                                    MemoryCardItem(
                                        term = seed.hello,
                                        meaning = helloMeaning,
                                        memoryTrick = mnemonics.helloHook,
                                        speakText = seed.hello.substringBefore(" (")
                                    ),
                                    MemoryCardItem(
                                        term = seed.thankYou,
                                        meaning = thanksMeaning,
                                        memoryTrick = mnemonics.thanksHook,
                                        speakText = seed.thankYou.substringBefore(" (")
                                    ),
                                    MemoryCardItem(
                                        term = "${seed.yes} / ${seed.no}",
                                        meaning = "$yesMeaning / $noMeaning",
                                        memoryTrick = "Başını olumlu sallarken '${seed.yes}', olumsuz sallarken '${seed.no}' de!"
                                    )
                                )
                            ),
                            exercises = listOf(
                                Exercise.MultipleChoice(
                                    prompt = "Bu ifadenin anlamı nedir?",
                                    highlightText = seed.hello,
                                    speakText = seed.hello.substringBefore(" ("),
                                    options = listOf(helloMeaning, waterMeaning, noMeaning, friendMeaning),
                                    correctIndex = 0,
                                    explanation = "'${seed.hello}' = '$helloMeaning'! ${mnemonics.helloHook}",
                                    memoryHook = mnemonics.helloHook
                                ),
                                Exercise.MultipleChoice(
                                    prompt = "'$thanksMeaning' nasıl söylenir?",
                                    highlightText = thanksMeaning,
                                    speakText = seed.thankYou.substringBefore(" ("),
                                    options = listOf(seed.goodMorning, seed.thankYou, seed.water, seed.no),
                                    correctIndex = 1,
                                    explanation = "'$thanksMeaning' için '${seed.thankYou}'! ${mnemonics.thanksHook}",
                                    memoryHook = mnemonics.thanksHook
                                ),
                                Exercise.MatchPairs(
                                    prompt = "Kelimeleri anlamlarıyla eşleştir",
                                    pairs = listOf(
                                        seed.hello to helloMeaning,
                                        seed.goodMorning to morningMeaning,
                                        seed.yes to yesMeaning,
                                        seed.no to noMeaning
                                    ),
                                    explanation = "Süper! Selamlaşma + Günaydın + Evet/Hayır dörtlüsünü zihnine kilitledin.",
                                    memoryHook = "'${seed.goodMorning}' sadece sabah güneş doğarken, '${seed.hello}' ise her saat kullanılır!"
                                )
                            )
                        ),
                        LessonNode(
                            id = "${seed.id}_l2",
                            title = "Günlük Yaşam & Cümle Kurma",
                            description = "Soru sorma ve kelime sırasıyla cümle kurma",
                            xpReward = 30,
                            memoryGuide = LessonMemoryGuide(
                                hookTitle = "Günlük Sohbet & Su Molası",
                                storyIntro = "En yakın arkadaşınla (${seed.friend}) buluşup birer bardak ${seed.water} ($waterMeaning) içtiğinizi hayal et! Sohbete '${seed.howAreYou}' diyerek başlıyorsun.",
                                visualAnchor = "💬 ${seed.howAreYou}  •  💧 ${seed.water}  •  🤝 ${seed.friend}",
                                goldenRule = "Tek tek kelime yerine kısa kalıpları ('${seed.howAreYou}') bütün olarak hatırla!",
                                keyCards = listOf(
                                    MemoryCardItem(
                                        term = seed.howAreYou,
                                        meaning = howAreYouMeaning,
                                        memoryTrick = "Arkadaşını görünce yüzüne gülümseme yerleştir ve bu kalıbı tek nefesle söyle.",
                                        speakText = seed.howAreYou.substringBefore(" (")
                                    ),
                                    MemoryCardItem(
                                        term = seed.water,
                                        meaning = waterMeaning,
                                        memoryTrick = "Bir bardak soğuk suyu içerken '${seed.water}' kelimesini aklından geçir!",
                                        speakText = seed.water.substringBefore(" (")
                                    ),
                                    MemoryCardItem(
                                        term = seed.friend,
                                        meaning = friendMeaning,
                                        memoryTrick = "'${seed.friend}' kelimesini en yakın arkadaşının adıyla eşleştir!"
                                    )
                                )
                            ),
                            exercises = listOf(
                                Exercise.MultipleChoice(
                                    prompt = "Doğru çeviriyi seç",
                                    highlightText = seed.howAreYou,
                                    speakText = seed.howAreYou.substringBefore(" ("),
                                    options = listOf(friendMeaning, howAreYouMeaning, morningMeaning, waterMeaning),
                                    correctIndex = 1,
                                    explanation = "'${seed.howAreYou}' → '$howAreYouMeaning'. Sonundaki '?' işareti zaten sana bunun bir hal-hatır sorusu olduğunu fısıldıyor!",
                                    memoryHook = "Selamlaştıktan hemen sonra gelen klasik ikinci cümle!"
                                ),
                                Exercise.WordOrder(
                                    prompt = "Kelimeleri doğru sıraya diz",
                                    sourceSentence = seed.sentenceTranslation,
                                    speakText = seed.sentenceWords.joinToString(" "),
                                    wordBank = seed.sentenceWords.reversed(),
                                    correctWords = seed.sentenceWords,
                                    explanation = "Doğru cümle: ${seed.sentenceWords.joinToString(" ")}",
                                    memoryHook = "İlk kelime genellikle özne ('Ben'), ardından eylem gelir — kulak ritmine güven!"
                                ),
                                Exercise.MatchPairs(
                                    prompt = "Son eşleştirme turu!",
                                    pairs = listOf(
                                        seed.water to waterMeaning,
                                        seed.friend to friendMeaning,
                                        seed.thankYou to thanksMeaning,
                                        seed.oneTwoThree to "1, 2, 3"
                                    ),
                                    explanation = "Harika! Kelimeleri görsel sahnelerle birbirine bağladın.",
                                    memoryHook = "Su ($waterMeaning) + Arkadaş ($friendMeaning) + Teşekkür ($thanksMeaning) + Sayılar!"
                                )
                            )
                        )
                    )
                ),
                CourseUnit(
                    id = "${seed.id}_u2",
                    title = "Ünite 2: Akıcı İfade & Sayılar",
                    subtitle = "Sayılar, arkadaşlık ve özgüvenli cümleler",
                    lessons = listOf(
                        LessonNode(
                            id = "${seed.id}_l3",
                            title = "Sayılar & Kendini Tanıtma",
                            description = "1-2-3 sayma ve öğrenme motivasyonunu ifade etme",
                            xpReward = 35,
                            memoryGuide = LessonMemoryGuide(
                                hookTitle = "1-2-3 Ritmi & Kimlik Cümlen",
                                storyIntro = "Yeni bir dilde sayı saymaya başlamak müzikte tempo tutmaya benzer! Üstelik '${seed.iLearn}' cümlesini bildiğinde tanıştığın herkese gururla ne öğrendiğini söyleyebilirsin.",
                                visualAnchor = "🔢 ${seed.oneTwoThree}  •  🌟 ${seed.iLearn}",
                                goldenRule = "Rakamları tek tek değil 1-2-3 şarkı ritmiyle birlikte ezberle!",
                                keyCards = listOf(
                                    MemoryCardItem(
                                        term = seed.oneTwoThree,
                                        meaning = "1, 2, 3",
                                        memoryTrick = mnemonics.numberHook,
                                        speakText = seed.oneTwoThree.substringBefore(" (")
                                    ),
                                    MemoryCardItem(
                                        term = seed.iLearn,
                                        meaning = "Ben ${seed.title} öğreniyorum",
                                        memoryTrick = "Bu cümle senin süper gücün! Yerel halk bu cümleyi duyunca sana hemen yardımcı olur.",
                                        speakText = seed.iLearn
                                    )
                                )
                            ),
                            exercises = listOf(
                                Exercise.MultipleChoice(
                                    prompt = "'1, 2, 3' sayıları hangisidir?",
                                    highlightText = "1 • 2 • 3",
                                    speakText = seed.oneTwoThree.substringBefore(" ("),
                                    options = listOf(seed.oneTwoThree, seed.hello, seed.water, seed.friend),
                                    correctIndex = 0,
                                    explanation = "${seed.title} dilinde 1, 2, 3 → ${seed.oneTwoThree}. ${mnemonics.numberHook}",
                                    memoryHook = mnemonics.numberHook
                                ),
                                Exercise.MultipleChoice(
                                    prompt = "Bu cümle ne anlatıyor?",
                                    highlightText = seed.iLearn,
                                    speakText = seed.iLearn,
                                    options = listOf(
                                        "Ben ${seed.title} öğreniyorum",
                                        "Bugün hava çok güzel",
                                        "Bir bardak su istiyorum",
                                        "Yarın görüşürüz"
                                    ),
                                    correctIndex = 0,
                                    explanation = "Tam isabet! '${seed.iLearn}' kendini tanıtırken en akılda kalıcı giriş cümlendir.",
                                    memoryHook = "İçinde 'Ben' ve '${seed.nativeTitle}' geçen uzun kimlik cümlesi!"
                                )
                            )
                        )
                    )
                )
            )

        return LearningTrack(
            id = seed.id,
            title = seed.title,
            nativeTitle = seed.nativeTitle,
            emoji = seed.emoji,
            category = TrackCategory.LANGUAGE,
            colorToken = seed.colorToken,
            ttsLocaleTag = seed.ttsLocaleTag,
            units = LanguageCurriculumExpansion.expandLanguageUnits(seed, baseUnits)
        )
    }
}
