package com.example.domain.curriculum

import com.example.domain.model.CourseUnit
import com.example.domain.model.Exercise
import com.example.domain.model.LessonMemoryGuide
import com.example.domain.model.LessonNode
import com.example.domain.model.MemoryCardItem

object LanguageCurriculumExpansion {

    private data class LanguageUnitBlueprint(
        val title: String,
        val subtitle: String,
        val themeIdx: Int,
        val lessonCount: Int,
        val lessonTitles: List<String>
    )

    private val extraUnitBlueprints = listOf(
        LanguageUnitBlueprint(
            title = "Ünite 3: Günlük Yaşam & Zaman",
            subtitle = "Saatler, günler ve sabah-akşam rutinleri",
            themeIdx = 0,
            lessonCount = 7,
            lessonTitles = listOf("Akşam Selamları", "Bugün ve Yarın", "Sabah Rutini", "Haftanın Günleri", "Zaman İfadeleri", "Randevu Planı", "Zaman Pratiği")
        ),
        LanguageUnitBlueprint(
            title = "Ünite 4: Yiyecek, İçecek & Kafe",
            subtitle = "Kafede sipariş verme, meyveler ve günlük lezzetler",
            themeIdx = 1,
            lessonCount = 7,
            lessonTitles = listOf("Kahvaltı Sofrası", "Kahve ve İçecekler", "Taze Meyveler", "Kafede Sipariş", "Restoran Nezaketi", "Hesap İsteme", "Lezzet İncelemesi")
        ),
        LanguageUnitBlueprint(
            title = "Ünite 5: Seyahat, Şehir & Yönler",
            subtitle = "Tren, havalimanı, bilet alma ve şehir içi ulaşım",
            themeIdx = 2,
            lessonCount = 7,
            lessonTitles = listOf("Tren İstasyonu", "Bilet Alma", "Havalimanında", "Yön Sorma", "Şehir Turu", "Otel Girişi", "Yolculuk Diyaloğu")
        ),
        LanguageUnitBlueprint(
            title = "Ünite 6: Okul, Bilim & Teknoloji",
            subtitle = "Dersler, kitaplar, sınıf içi diyaloglar ve öğrenme",
            themeIdx = 3,
            lessonCount = 7,
            lessonTitles = listOf("Okul ve Sınıf", "Kitaplarım", "Öğretmenle Sohbet", "Kütüphane", "Sınav Hazırlığı", "Bilim Terimleri", "Okul Diyaloğu")
        ),
        LanguageUnitBlueprint(
            title = "Ünite 7: Doğa, Hayvanlar & Renkler",
            subtitle = "Renk paleti, güneşli hava ve doğa kelimeleri",
            themeIdx = 4,
            lessonCount = 7,
            lessonTitles = listOf("Güneş ve Gökyüzü", "Renkler Dünyası", "Mavi ve Kırmızı", "Doğa Yürüyüşü", "Mevsimler", "Çevre Bilinci", "Doğa Kartları")
        ),
        LanguageUnitBlueprint(
            title = "Ünite 8: Alışveriş, Giyim & Ev",
            subtitle = "Ev yaşamı, pazar alışverişi ve fiyat sorma",
            themeIdx = 5,
            lessonCount = 7,
            lessonTitles = listOf("Evim ve Odalar", "Pazarda Alışveriş", "Fiyat Sorma", "İhtiyaç Listesi", "Günlük Eşyalar", "Mağaza Sohbeti", "Alışveriş Finali")
        ),
        LanguageUnitBlueprint(
            title = "Ünite 9: Sağlık, Spor & Müzik",
            subtitle = "Doktor ziyareti, hobiler ve müzik keyfi",
            themeIdx = 6,
            lessonCount = 7,
            lessonTitles = listOf("Sağlık & Doktor", "Müzik Keyfi", "Spor ve Enerji", "Hafta Sonu Planı", "Duygularımız", "İlgi Alanları", "Hobi Sohbeti")
        ),
        LanguageUnitBlueprint(
            title = "Ünite 10: Fiiller & Cümle Ustası",
            subtitle = "Temel fiiller, konuşma kalıpları ve cümle kurma",
            themeIdx = 7,
            lessonCount = 7,
            lessonTitles = listOf("Öğrenmek Fiili", "Konuşmak Fiili", "Soru Cümleleri", "Olumlu İfadeler", "Günlük Eylemler", "Sıfatlarla Cümle", "Dilbilgisi Maratonu")
        ),
        LanguageUnitBlueprint(
            title = "Ünite 11: Kültür, Misafirperverlik & Sohbet",
            subtitle = "Karşılama kalıpları, arkadaşlık ve kültürel ifadeler",
            themeIdx = 8,
            lessonCount = 7,
            lessonTitles = listOf("Hoş Geldiniz!", "Dostluk Köprüsü", "Teşekkür Çeşitleri", "Kibar Rica", "Kültürel İpuçları", "Sohbet Başlatma", "Kültür Turu")
        ),
        LanguageUnitBlueprint(
            title = "Ünite 12: Ustalık & ÇYD İleri Pratik",
            subtitle = "Aile, sayılar, hızlı okuma ve büyük tekrar",
            themeIdx = 9,
            lessonCount = 8,
            lessonTitles = listOf("Aile Bağları", "4 ve 5 Sayıları", "Hızlı Eşleştirme", "Karma Çeviri", "Diyalog Ustası", "Kelime Hazinesi+", "ÇYD İleri Test", "80. Ders Büyük Finali")
        )
    )

    fun expandLanguageUnits(seed: LanguageSeed, baseUnits: List<CourseUnit>): List<CourseUnit> {
        val isTurkishCourse = seed.id == "turkish"
        val corePool = buildCoreVocabPool(seed, isTurkishCourse)
        val extraPool = LanguageExpansionData.thematicVocabByLanguageId[seed.id].orEmpty()
        val fullPool = (extraPool + corePool).distinctBy { it.term }

        val baseUnit1 = baseUnits[0]
        val baseUnit2 = baseUnits[1]

        // Expand Unit 2 from 1 lesson -> 7 lessons (adds 6 new lessons)
        val unit2ExtraTitles = listOf(
            "4 ve 5 Sayıları", "Aile Tanıtımı", "Hızlı Selamlaşma",
            "Arkadaşlık İfadeleri", "Temel Sorular", "Ünite 2 Tekrarı"
        )
        val expandedUnit2 = baseUnit2.copy(
            lessons = baseUnit2.lessons + unit2ExtraTitles.mapIndexed { idx, lTitle ->
                buildVocabLesson(
                    seed = seed,
                    lessonId = "${seed.id}_u2_l${idx + 2}",
                    title = lTitle,
                    unitTitle = baseUnit2.title,
                    themeIdx = 9,
                    lessonOffset = idx,
                    pool = fullPool,
                    isTurkishCourse = isTurkishCourse
                )
            }
        )

        // Build Units 3..12 (9 * 7 + 8 = 71 lessons -> 2 + 7 + 71 = 80 total lessons per language!)
        val expandedExtraUnits = extraUnitBlueprints.mapIndexed { uIdx, bp ->
            val unitNumber = uIdx + 3
            val unitId = "${seed.id}_u$unitNumber"
            val lessons = (0 until bp.lessonCount).map { lIdx ->
                buildVocabLesson(
                    seed = seed,
                    lessonId = "${unitId}_l${lIdx + 1}",
                    title = bp.lessonTitles[lIdx],
                    unitTitle = bp.title,
                    themeIdx = bp.themeIdx,
                    lessonOffset = uIdx * 7 + lIdx,
                    pool = fullPool,
                    isTurkishCourse = isTurkishCourse
                )
            }
            CourseUnit(
                id = unitId,
                title = bp.title,
                subtitle = bp.subtitle,
                lessons = lessons
            )
        }

        return listOf(baseUnit1, expandedUnit2) + expandedExtraUnits
    }

    private fun buildCoreVocabPool(seed: LanguageSeed, isTurkishCourse: Boolean): List<VocabItem> {
        return if (isTurkishCourse) {
            listOf(
                VocabItem(seed.hello, "Merhaba", "Hello", 8),
                VocabItem(seed.thankYou, "Teşekkür ederim", "Thank you", 8),
                VocabItem(seed.goodMorning, "Günaydın", "Good morning", 0),
                VocabItem(seed.water, "Su", "Water", 1),
                VocabItem(seed.friend, "Arkadaş", "Friend", 9),
                VocabItem(seed.howAreYou, "Nasılsın?", "How are you?", 8),
                VocabItem(seed.yes, "Evet", "Yes", 7),
                VocabItem(seed.no, "Hayır", "No", 7),
                VocabItem(seed.oneTwoThree, "1, 2, 3", "1, 2, 3", 9)
            )
        } else {
            listOf(
                VocabItem(seed.hello, "Merhaba", "Hello", 8),
                VocabItem(seed.thankYou, "Teşekkür ederim", "Thank you", 8),
                VocabItem(seed.goodMorning, "Günaydın", "Good morning", 0),
                VocabItem(seed.water, "Su", "Water", 1),
                VocabItem(seed.friend, "Arkadaş", "Friend", 9),
                VocabItem(seed.howAreYou, "Nasılsın?", "How are you?", 8),
                VocabItem(seed.yes, "Evet", "Yes", 7),
                VocabItem(seed.no, "Hayır", "No", 7),
                VocabItem(seed.oneTwoThree, "1, 2, 3", "1, 2, 3", 9)
            )
        }
    }

    private fun buildVocabLesson(
        seed: LanguageSeed,
        lessonId: String,
        title: String,
        unitTitle: String,
        themeIdx: Int,
        lessonOffset: Int,
        pool: List<VocabItem>,
        isTurkishCourse: Boolean
    ): LessonNode {
        fun meaningOf(item: VocabItem): String = if (isTurkishCourse) item.meaningEn else item.meaningTr

        val themed = pool.filter { it.themeIdx == themeIdx }.ifEmpty { pool }
        val focus1 = themed[lessonOffset % themed.size]
        val focus2 = themed[(lessonOffset + 1) % themed.size]
        val focus3 = pool[(themeIdx * 3 + lessonOffset + 2) % pool.size]

        val otherPool = pool.filter { it.term != focus1.term && meaningOf(it) != meaningOf(focus1) }
        val distractorMeanings1 = otherPool.map { meaningOf(it) }.distinct().take(3)
        val distractorTerms2 = pool.filter { it.term != focus2.term }.map { it.term }.distinct().take(3)

        val ex1 = Exercise.MultipleChoice(
            prompt = "'${focus1.term}' ifadesinin anlamı nedir?",
            highlightText = focus1.term,
            speakText = focus1.speakForm,
            options = listOf(meaningOf(focus1)) + distractorMeanings1,
            correctIndex = 0,
            explanation = "${seed.title}: '${focus1.term}' → '${meaningOf(focus1)}'.",
            memoryHook = "'${focus1.term}' kelimesini sesli söyleyerek '${meaningOf(focus1)}' görseliyle eşleştir!"
        )

        val ex2 = Exercise.MultipleChoice(
            prompt = "'${meaningOf(focus2)}' nasıl söylenir?",
            highlightText = meaningOf(focus2),
            speakText = focus2.speakForm,
            options = listOf(focus2.term) + distractorTerms2,
            correctIndex = 0,
            explanation = "'${meaningOf(focus2)}' ifadesinin ${seed.title} karşılığı '${focus2.term}'!",
            memoryHook = "Hoparlör düğmesine basıp '${focus2.speakForm}' telaffuzunu 2 kez tekrarla."
        )

        val pairCandidates = (listOf(focus1, focus2, focus3) + pool)
            .distinctBy { it.term }
            .distinctBy { meaningOf(it) }
            .take(4)

        val uniqueWords = seed.sentenceWords.distinct()
        val ex3: Exercise = if (lessonOffset % 3 == 0 && uniqueWords.size >= 3 && uniqueWords.size == seed.sentenceWords.size) {
            Exercise.WordOrder(
                prompt = "Cümleyi doğru sıraya diz",
                sourceSentence = seed.sentenceTranslation,
                speakText = uniqueWords.joinToString(" "),
                wordBank = uniqueWords.reversed(),
                correctWords = uniqueWords,
                explanation = "Harika! Doğru cümle: ${uniqueWords.joinToString(" ")}",
                memoryHook = "Özneyle başla ve cümlenin akışını sesli oku!"
            )
        } else {
            Exercise.MatchPairs(
                prompt = "$title: Kelimeleri anlamlarıyla eşleştir",
                pairs = pairCandidates.map { it.term to meaningOf(it) },
                explanation = "Süper! $unitTitle kelimelerini hafızana sabitledin.",
                memoryHook = "Her kelimeyi günlük hayatında bir nesneyle bağla!"
            )
        }

        return LessonNode(
            id = lessonId,
            title = title,
            description = "$unitTitle • ${seed.nativeTitle}",
            xpReward = 25 + (lessonOffset % 3) * 5,
            memoryGuide = LessonMemoryGuide(
                hookTitle = "${seed.title} • $title",
                storyIntro = "$unitTitle kapsamında '${focus1.term}' (${meaningOf(focus1)}) ve '${focus2.term}' (${meaningOf(focus2)}) kalıplarını gerçek sahnede kullanmaya hazırlan!",
                visualAnchor = "${seed.emoji} ${focus1.term} = ${meaningOf(focus1)}  •  ${focus2.term} = ${meaningOf(focus2)}",
                goldenRule = "Yeni öğrendiğin iki kelimeyi tek bir kısa hikaye içinde birleştir!",
                keyCards = listOf(
                    MemoryCardItem(
                        term = focus1.term,
                        meaning = meaningOf(focus1),
                        memoryTrick = "Sesli telaffuz ederek zihninde canlandır!",
                        speakText = focus1.speakForm
                    ),
                    MemoryCardItem(
                        term = focus2.term,
                        meaning = meaningOf(focus2),
                        memoryTrick = "Günlük konuşmada mutlaka bir kez kullan!",
                        speakText = focus2.speakForm
                    )
                )
            ),
            exercises = listOf(ex1, ex2, ex3)
        )
    }
}
