package com.example.domain.curriculum

import com.example.domain.model.ChessColor
import com.example.domain.model.ChessPiece
import com.example.domain.model.ChessPieceType
import com.example.domain.model.CourseUnit
import com.example.domain.model.Exercise
import com.example.domain.model.LearningTrack
import com.example.domain.model.LessonMemoryGuide
import com.example.domain.model.LessonNode
import com.example.domain.model.MemoryCardItem
import com.example.domain.model.TrackCategory
import com.example.domain.model.TrackColorToken

object MathAndChessCurriculum {

    internal val baseMathUnits: List<CourseUnit> = listOf(
            CourseUnit(
                id = "math_u1",
                title = "Ünite 1: Sayıların Gücü",
                subtitle = "İşlem önceliği, zihinden hesap ve örüntüler",
                lessons = listOf(
                    LessonNode(
                        id = "math_l1",
                        title = "İşlem Önceliği",
                        description = "Parantez, çarpma ve toplama sırasını ustalaş",
                        xpReward = 25,
                        memoryGuide = LessonMemoryGuide(
                            hookTitle = "VIP Kapısı Hikayesi (P-Ç-T)",
                            storyIntro = "İşlemleri bir konser girişi gibi hayal et! Parantez ( ) VIP kapısıdır; içeride kim varsa en önce onlar girer. Ardından Çarpma/Bölme hızlı trenle geçer; Toplama ve Çıkarma ise el ele yürüyerek en son gelir.",
                            visualAnchor = "🎫 Parantez → 🚄 Çarpma/Bölme → 🚶 Toplama/Çıkarma",
                            goldenRule = "Soldan sağa giderken önce parantez içi, sonra çarpma/bölme, en son toplama/çıkarma yapılır!",
                            keyCards = listOf(
                                MemoryCardItem(
                                    term = "( 8 + 4 )",
                                    meaning = "Önce Parantez İçi",
                                    memoryTrick = "VIP odası kilitli kutudur; dışarı çıkmadan içerideki 12 hesabını bitir!"
                                ),
                                MemoryCardItem(
                                    term = "× ve ÷",
                                    meaning = "Hızlı Tren Önceliği",
                                    memoryTrick = "Çarpma sayıları hızla büyütür, toplama yanına gelince öncelik her zaman çarpmanındır."
                                ),
                                MemoryCardItem(
                                    term = "+ ve −",
                                    meaning = "Final Yürüyüşü",
                                    memoryTrick = "Tüm hızlı işlemler bitince kalanları soldan sağa sakince toplayıp çıkar."
                                )
                            )
                        ),
                        exercises = listOf(
                            Exercise.MathInput(
                                prompt = "İfadenin sonucunu bul",
                                equationDisplay = "4 + 3 × 5 = ?",
                                hint = "Önce çarpma işlemi yapılır!",
                                correctAnswer = "19",
                                quickChoices = listOf("35", "19", "20", "12"),
                                explanation = "Önce hızlı tren geçer: 3 × 5 = 15. Sonra 4 eklenir: 4 + 15 = 19!",
                                memoryHook = "4 + 3'ü hemen toplarsan tuzak! Çarpma her zaman + işaretinden güçlüdür."
                            ),
                            Exercise.MultipleChoice(
                                prompt = "Parantezler sonucu nasıl değiştirir?",
                                highlightText = "(8 + 4) ÷ 3 = ?",
                                options = listOf("4", "9", "12", "3"),
                                correctIndex = 0,
                                explanation = "VIP kapısı olan parantez içini çözelim: 8 + 4 = 12. Sonra 12 ÷ 3 = 4.",
                                memoryHook = "Parantez duvarı kırılmadan dışarıdaki bölme işlemine dokunamazsın!"
                            ),
                            Exercise.MathInput(
                                prompt = "Doğru sonucu seç",
                                equationDisplay = "20 - 2 × (3 + 4) = ?",
                                hint = "Parantez içini topla, 2 ile çarp, 20'den çıkar.",
                                correctAnswer = "6",
                                quickChoices = listOf("6", "10", "126", "14"),
                                explanation = "Adım adım: (3 + 4) = 7 → 2 × 7 = 14 → 20 - 14 = 6.",
                                memoryHook = "İçeriden dışarıya doğru soğan kabuğu soyar gibi çöz!"
                            ),
                            Exercise.MatchPairs(
                                prompt = "İfadeleri sonuçlarıyla eşleştir",
                                pairs = listOf(
                                    "6 × 7" to "42",
                                    "81 ÷ 9" to "9",
                                    "15 + 28" to "43",
                                    "100 - 37" to "63"
                                ),
                                explanation = "Zihinden 10'luklara tamamlayarak hesaplamak hızını ikiye katlar!",
                                memoryHook = "100 - 37 için 100'den önce 30 çıkar (70), sonra 7 çıkar (63)!"
                            )
                        )
                    ),
                    LessonNode(
                        id = "math_l2",
                        title = "Sayı Örüntüleri",
                        description = "Dizilerdeki gizli kuralı keşfet",
                        xpReward = 30,
                        memoryGuide = LessonMemoryGuide(
                            hookTitle = "Dedektif Köprüleri Yöntemi",
                            storyIntro = "Bir sayı dizisinin şifresini kırmak için sayılara değil, iki sayı arasındaki BOŞLUKLARA bak! Boşlukların üzerine küçük köprüler çizip farkı yazdığında gizli kural bir anda parlar.",
                            visualAnchor = "2 —(+4)→ 6 —(+6)→ 12 —(+8)→ 20",
                            goldenRule = "Önce artma/azalma farklarına bak; farklar sabit değilse çarpma veya iki önceki terimin toplamını dene!",
                            keyCards = listOf(
                                MemoryCardItem(
                                    term = "Artan Köprüler",
                                    meaning = "+4, +6, +8...",
                                    memoryTrick = "Her adımda zıplama mesafesi 2 artıyorsa sıradaki köprüyü kendin kurabilirsin."
                                ),
                                MemoryCardItem(
                                    term = "Fibonacci",
                                    meaning = "1, 1, 2, 3, 5, 8...",
                                    memoryTrick = "Doğanın şifresi! Ayçiçeği ve çam kozalağı gibi her sayı önceki iki komşusunun toplamıdır."
                                ),
                                MemoryCardItem(
                                    term = "Katlanarak Büyüme",
                                    meaning = "×2 veya ×3",
                                    memoryTrick = "Sayılar roket gibi hızlı büyüyorsa toplama değil çarpma köprüsü ara!"
                                )
                            )
                        ),
                        exercises = listOf(
                            Exercise.MultipleChoice(
                                prompt = "Sıradaki sayı hangisi?",
                                highlightText = "2, 6, 12, 20, 30, ?",
                                options = listOf("40", "42", "38", "44"),
                                correctIndex = 1,
                                explanation = "Köprüler: +4, +6, +8, +10... Sıradaki köprü +12 olur → 30 + 12 = 42.",
                                memoryHook = "Farkların kendisi 2'şer artıyor: 4, 6, 8, 10, sıradaki 12!"
                            ),
                            Exercise.MathInput(
                                prompt = "Fibonacci dizisini tamamla",
                                equationDisplay = "1, 1, 2, 3, 5, 8, ?",
                                hint = "Son iki sayıyı topla!",
                                correctAnswer = "13",
                                quickChoices = listOf("11", "12", "13", "15"),
                                explanation = "Son iki arkadaş el ele tutuşur: 5 + 8 = 13!",
                                memoryHook = "Fibonacci'de ileri gitmek için hep arkandaki son 2 sayıyı topla."
                            ),
                            Exercise.MultipleChoice(
                                prompt = "Eksik terimi bul",
                                highlightText = "3, 9, 27, ?, 243",
                                options = listOf("54", "81", "72", "90"),
                                correctIndex = 1,
                                explanation = "Roket hızında büyüme: her adım ×3! 27 × 3 = 81 ve 81 × 3 = 243.",
                                memoryHook = "3'ün kuvvetleri: 3, 9, 27, 81, 243 — her adımda 3 ile çarp."
                            )
                        )
                    )
                )
            ),
            CourseUnit(
                id = "math_u2",
                title = "Ünite 2: Kesirler & Cebir",
                subtitle = "Denklem çözme, oran-orantı ve bilinmeyen X",
                lessons = listOf(
                    LessonNode(
                        id = "math_l3",
                        title = "Bilinmeyen X'i Bul",
                        description = "Birinci dereceden denklemlerle denge kur",
                        xpReward = 30,
                        memoryGuide = LessonMemoryGuide(
                            hookTitle = "Altın Terazi Kuralı",
                            storyIntro = "Eşittir (=) işaretini tam ortadaki bir terazi ibresi gibi düşün! Bir kefeden ne kadar ağırlık indirirsen, dengenin bozulmaması için karşı kefeden de tam o kadar indirmelisin.",
                            visualAnchor = "⚖️ 2x + 5  =  17  →  (-5)  →  2x = 12",
                            goldenRule = "X'i yalnız bırakmak için karşı tarafa geçen her işlem TERSİNE döner (+ ise −, × ise ÷)!",
                            keyCards = listOf(
                                MemoryCardItem(
                                    term = "Ters İşlem Köprüsü",
                                    meaning = "+5 ↔ −5  |  ×2 ↔ ÷2",
                                    memoryTrick = "Eşittir köprüsünden karşıya atlayan sayı şapkasını ters çevirir!"
                                ),
                                MemoryCardItem(
                                    term = "Pizza Paylaşımı",
                                    meaning = "1/3 + 1/6",
                                    memoryTrick = "Dilim boyutları aynı olmadan toplanamaz; 1/3 dilimi ortadan ikiye kes → 2/6!"
                                ),
                                MemoryCardItem(
                                    term = "%20 Kısayolu",
                                    meaning = "Beşte Biri (÷ 5)",
                                    memoryTrick = "100'ün içinde beş tane 20 vardır; yani %20 bulmak demek sayıyı 5'e bölmektir!"
                                )
                            )
                        ),
                        exercises = listOf(
                            Exercise.MathInput(
                                prompt = "Denklemde X kaçtır?",
                                equationDisplay = "2x + 5 = 17",
                                hint = "İki taraftan 5 çıkar, sonra 2'ye böl.",
                                correctAnswer = "6",
                                quickChoices = listOf("5", "6", "7", "11"),
                                explanation = "+5 karşıya -5 geçer: 2x = 12. ×2 karşıya ÷2 geçer: x = 6!",
                                memoryHook = "Terazi dengesi: önce uzak sayı (+5) gider, en son X'e yapışık katsayı (2) bölünür."
                            ),
                            Exercise.MultipleChoice(
                                prompt = "Kesirlerin toplamı nedir?",
                                highlightText = "1/3 + 1/6 = ?",
                                options = listOf("2/9", "1/2", "1/3", "2/6"),
                                correctIndex = 1,
                                explanation = "Pizza dilimlerini eşitle: 1/3 = 2/6 olur. 2/6 + 1/6 = 3/6, o da yarım pizza yani 1/2!",
                                memoryHook = "Kesirlerde paydaları ASLA doğrudan toplama; önce dilim boylarını eşitle!"
                            ),
                            Exercise.MathInput(
                                prompt = "Yüzdeyi hesapla",
                                equationDisplay = "250'nin %20'si = ?",
                                hint = "%20 demek sayıyı 5'e bölmek demektir.",
                                correctAnswer = "50",
                                quickChoices = listOf("25", "40", "50", "75"),
                                explanation = "250 ÷ 5 = 50! İstersen önce %10'unu (25) bulup 2 ile de çarpabilirsin.",
                                memoryHook = "%10 için bir sıfır sil (25), %20 için ikiyle çarp (50)!"
                            )
                        )
                    ),
                    LessonNode(
                        id = "math_l4",
                        title = "Geometri & Üçgenler",
                        description = "Açılar, alan hesapları ve Pisagor",
                        xpReward = 35,
                        memoryGuide = LessonMemoryGuide(
                            hookTitle = "3-4-5 Kardeşliği ve 180° Şapkası",
                            storyIntro = "Kağıttan bir üçgen kesip üç köşesini de yırtıp yan yana dizdiğini hayal et: her zaman dümdüz bir çizgi (180°) elde edersin! Dik üçgenlerde ise 3-4-5 kenarları en ünlü kardeş takımıdır.",
                            visualAnchor = "📐 3-4-5  ×2 →  6-8-10  |  🔺 Köşeler = 180°",
                            goldenRule = "Üçgen iç açıları toplamı daima 180°, daire ise tam tur 360°'dir!",
                            keyCards = listOf(
                                MemoryCardItem(
                                    term = "6 - 8 - 10",
                                    meaning = "Özel Dik Üçgen",
                                    memoryTrick = "3-4-5 özel üçgeninin iki katı! 6² + 8² = 36 + 64 = 100 = 10²."
                                ),
                                MemoryCardItem(
                                    term = "πr²",
                                    meaning = "Dairenin Alanı",
                                    memoryTrick = "'Pi re kare' — kare kelimesi sana alan (m²) olduğunu hemen hatırlatır!"
                                ),
                                MemoryCardItem(
                                    term = "180° vs 360°",
                                    meaning = "Yarım Tur vs Tam Tur",
                                    memoryTrick = "Üçgen yarım daire kadar (180°), tam dönüş veya dörtgen ise tam daire (360°)!"
                                )
                            )
                        ),
                        exercises = listOf(
                            Exercise.MultipleChoice(
                                prompt = "Bir dik üçgende hipotenüsü bul",
                                highlightText = "a = 6, b = 8 → c = ?",
                                options = listOf("10", "12", "14", "9"),
                                correctIndex = 0,
                                explanation = "3-4-5'in 2 katı olan 6-8-10 özel üçgeni! 36 + 64 = 100 → √100 = 10.",
                                memoryHook = "3-4-5 kardeşlerini hatırla: (×2) → 6-8-10!"
                            ),
                            Exercise.MatchPairs(
                                prompt = "Geometrik kavramları eşleştir",
                                pairs = listOf(
                                    "Üçgen iç açılar toplamı" to "180°",
                                    "Dairenin alanı" to "πr²",
                                    "Kare çevresi (kenar a)" to "4a",
                                    "Tam açı" to "360°"
                                ),
                                explanation = "Görsel şifrelerle geometri formüllerini hafızana kazıdın!",
                                memoryHook = "Çevre = kenarları yürü (a+a+a+a = 4a), Alan = kareli ifade (πr²)!"
                            )
                        )
                    )
                )
            )
    )

    val mathTrack: LearningTrack by lazy {
        LearningTrack(
            id = "mathematics",
            title = "Matematik",
            nativeTitle = "∑ Aritmetik, Cebir & Geometri",
            emoji = "🧮",
            category = TrackCategory.MATHEMATICS,
            colorToken = TrackColorToken.COBALT,
            units = MathAndChessExpansion.buildExpandedMathUnits()
        )
    }

    internal val baseChessUnits: List<CourseUnit> = listOf(
            CourseUnit(
                id = "chess_u1",
                title = "Ünite 1: 1 Hamlede Mat",
                subtitle = "Tahtadaki öldürücü bitirici hamleyi gör",
                lessons = listOf(
                    LessonNode(
                        id = "chess_l1",
                        title = "Arka Sıra Matı",
                        description = "Kale ile rakip şahı 8. yatayda sıkıştır",
                        xpReward = 30,
                        memoryGuide = LessonMemoryGuide(
                            hookTitle = "Cam Kavanoz Tuzağı",
                            storyIntro = "Rakip şahı önündeki kendi 3 piyonunun arkasında saklanırken hayal et. O piyonlar aslında kendi şahını cam bir kavanoza hapsetmiş duvar gibidir! Senin Kalen en arka sıraya indiğinde kavanozun kapağı kapanır ve MAT olur.",
                            visualAnchor = "🏰 Kale 8. yataya iner + ♟♟♟ piyon duvarı = MAT!",
                            goldenRule = "Rakip şah kendi piyon duvarının arkasındaysa, Kale veya Vezir'i en son yataya indir!",
                            keyCards = listOf(
                                MemoryCardItem(
                                    term = "Arka Sıra (8. Yatay)",
                                    meaning = "Koridor Matı",
                                    memoryTrick = "Kale bütün 8. yatayı bir lazer ışını gibi boydan boya keser!"
                                ),
                                MemoryCardItem(
                                    term = "Öpücük Matı",
                                    meaning = "Şah Destekli Vezir",
                                    memoryTrick = "Vezir düşman şahın tam burnunun dibine konar; kendi şahın ise arkasından onu korur!"
                                ),
                                MemoryCardItem(
                                    term = "f7 Karesi",
                                    meaning = "Başlangıcın Aşil Topuğu",
                                    memoryTrick = "Oyunun başında f7'yi yalnızca tek başına Şah korur — Çoban Matı hep orayı vurur."
                                )
                            )
                        ),
                        exercises = listOf(
                            Exercise.ChessPuzzle(
                                prompt = "Beyaz oynar, 1 hamlede MAT!",
                                subtitle = "Kaleni seç ve mat karesine dokun",
                                boardPieces = mapOf(
                                    "g1" to ChessPiece(ChessPieceType.KING, ChessColor.WHITE),
                                    "e1" to ChessPiece(ChessPieceType.ROOK, ChessColor.WHITE),
                                    "g8" to ChessPiece(ChessPieceType.KING, ChessColor.BLACK),
                                    "f7" to ChessPiece(ChessPieceType.PAWN, ChessColor.BLACK),
                                    "g7" to ChessPiece(ChessPieceType.PAWN, ChessColor.BLACK),
                                    "h7" to ChessPiece(ChessPieceType.PAWN, ChessColor.BLACK)
                                ),
                                expectedFrom = "e1",
                                expectedTo = "e8",
                                hint = "Siyah şah kendi piyonlarının arkasında sıkışmış! Kaleyi en üst yataya çıkar.",
                                explanation = "1. Ke8# Arka Sıra Matı! Kendi piyon duvarı yüzünden siyah şah yukarı çıkamıyor.",
                                memoryHook = "Piyonlar ilerlememişse 8. yatay her zaman zayıf koridordur!"
                            ),
                            Exercise.ChessPuzzle(
                                prompt = "Vezirle yakın destekli mat!",
                                subtitle = "Şahının korumasıyla Veziri g7'ye getir",
                                boardPieces = mapOf(
                                    "f6" to ChessPiece(ChessPieceType.KING, ChessColor.WHITE),
                                    "e5" to ChessPiece(ChessPieceType.QUEEN, ChessColor.WHITE),
                                    "h8" to ChessPiece(ChessPieceType.KING, ChessColor.BLACK)
                                ),
                                expectedFrom = "e5",
                                expectedTo = "g7",
                                hint = "Veziri siyah şahın hemen çaprazındaki g7 karesine götür, beyaz şah onu korur!",
                                explanation = "1. Vg7#! f6'daki şahın g7'ye kalkan olduğu için siyah şah vezirini alamaz.",
                                memoryHook = "Şah + Vezir ikilisinde Vezir'i rakip şaha yaklaştırırken kendi Şah'ını kalkan yap!"
                            ),
                            Exercise.MultipleChoice(
                                prompt = "Satrançta 'Çoban Matı' hangi kareye yapılan saldırıyla olur?",
                                highlightText = "Beyaz Vezir + Fil iş birliği",
                                options = listOf("f7 karesi", "e5 karesi", "h7 karesi", "c7 karesi"),
                                correctIndex = 0,
                                explanation = "f7 karesi başlangıçta yalnızca tek korumasız Şah tarafından tutulur!",
                                memoryHook = "f2 (Beyaz) ve f7 (Siyah) oyunun başında en savunmasız iki karedir."
                            )
                        )
                    ),
                    LessonNode(
                        id = "chess_l2",
                        title = "Çatal & Şah Çekme",
                        description = "At ve Vezir ile aynı anda iki taşı tehdit et",
                        xpReward = 35,
                        memoryGuide = LessonMemoryGuide(
                            hookTitle = "Çift Kanca: At Çatalı!",
                            storyIntro = "At satranç tahtasının akrobatıdır — taşların üzerinden 'L' çizerek atlayabilir! Rakibin Şah'ı ile Vezir'i birbirine yakınsa, At öyle bir kareye zıplar ki aynı anda ikisini birden şişler. Rakip Şah'ını kurtarmak zorunda kalır, Vezir senin olur!",
                            visualAnchor = "♞ 'L' Zıplaması → ♚ Şah + ♛ Vezir aynı anda hedefte!",
                            goldenRule = "At sadece ZIPLADIĞI rengi değiştirir: beyaz kareden zıplarsa mutlaka siyah kareye konar!",
                            keyCards = listOf(
                                MemoryCardItem(
                                    term = "At Çatalı",
                                    meaning = "Aynı Anda 2 Tehdit",
                                    memoryTrick = "Özellikle Kraliyet Çatalı (Şah + Vezir) oyunu anında kazandırır!"
                                ),
                                MemoryCardItem(
                                    term = "Taş Değerleri",
                                    meaning = "♛9 • ♜5 • ♝♞3 • ♟1",
                                    memoryTrick = "Telefon numarası gibi ezberle: 9 - 5 - 3 - 1!"
                                )
                            )
                        ),
                        exercises = listOf(
                            Exercise.ChessPuzzle(
                                prompt = "At Çatalı ile Vezir kazan!",
                                subtitle = "Atını öyle bir kareye zıplat ki hem Şah'a hem Vezir'e saldırsın",
                                boardPieces = mapOf(
                                    "e1" to ChessPiece(ChessPieceType.KING, ChessColor.WHITE),
                                    "d5" to ChessPiece(ChessPieceType.KNIGHT, ChessColor.WHITE),
                                    "e8" to ChessPiece(ChessPieceType.KING, ChessColor.BLACK),
                                    "g8" to ChessPiece(ChessPieceType.QUEEN, ChessColor.BLACK)
                                ),
                                expectedFrom = "d5",
                                expectedTo = "f6",
                                hint = "At 'L' şeklinde hareket eder. e8 ve g8 karelerine aynı anda ulaşan kare neresi?",
                                explanation = "1. Af6+! At, f6'dan hem e8 Şah'ına hem g8 Vezir'ine aynı anda L-çatalı attı!",
                                memoryHook = "İki taşın tam ortasının 2 adım altına veya üstüne bak — f6 tam merkezde!"
                            ),
                            Exercise.MatchPairs(
                                prompt = "Satranç taşlarının puan değerlerini eşleştir",
                                pairs = listOf(
                                    "♛ Vezir" to "9 Puan",
                                    "♜ Kale" to "5 Puan",
                                    "♝ Fil / ♞ At" to "3 Puan",
                                    "♟ Piyon" to "1 Puan"
                                ),
                                explanation = "9-5-3-1 şifresiyle hangi taş değişiminin karlı olduğunu anında hesaplarsın!",
                                memoryHook = "1 Kale (5) vermek yerine 1 At+Fil (3+3=6) almak kârlıdır!"
                            )
                        )
                    )
                )
            ),
            CourseUnit(
                id = "chess_u2",
                title = "Ünite 2: Açılış & Oyunsonu",
                subtitle = "Merkez hakimiyeti, rok ve piyon terfisi",
                lessons = listOf(
                    LessonNode(
                        id = "chess_l3",
                        title = "Merkez Hakimiyeti",
                        description = "Klasik açılış ilkelerini tahtada uygula",
                        xpReward = 30,
                        memoryGuide = LessonMemoryGuide(
                            hookTitle = "Tahtanın Tepesi & Piyonun Taç Giyişi",
                            storyIntro = "Satranç tahtasının ortasındaki 4 kare (e4, d4, e5, d5) yüksek bir tepedir. Tepeyi tutan ordu tahtanın her yerine kolayca iner! Oyunsonunda ise 8. yataya varan küçücük bir Piyon bile taç giyerek Vezir'e dönüşebilir.",
                            visualAnchor = "⛰️ Merkez (e4-d4-e5-d5)  •  ♟ → 8. Yatay = ♛ Vezir!",
                            goldenRule = "Açılışta piyonla merkezi tut, taşlarını geliştir; oyunsonunda geçer piyonunu 8. yataya koştur!",
                            keyCards = listOf(
                                MemoryCardItem(
                                    term = "1. e4",
                                    meaning = "Merkez Kapısı",
                                    memoryTrick = "Hem merkez kareyi tutar hem de Fil ile Vezir'e çıkış yolu açar!"
                                ),
                                MemoryCardItem(
                                    term = "Piyon Terfisi",
                                    meaning = "1 Puan → 9 Puan",
                                    memoryTrick = "Yolun sonuna sabırla yürüyen piyon 8. yatayda Vezir tacını takar!"
                                )
                            )
                        ),
                        exercises = listOf(
                            Exercise.ChessPuzzle(
                                prompt = "Klasik Şah Piyonu Açılışını Oyna!",
                                subtitle = "Merkezi kontrol etmek için e2 piyonunu iki kare ilerlet",
                                boardPieces = mapOf(
                                    "e1" to ChessPiece(ChessPieceType.KING, ChessColor.WHITE),
                                    "e2" to ChessPiece(ChessPieceType.PAWN, ChessColor.WHITE),
                                    "d2" to ChessPiece(ChessPieceType.PAWN, ChessColor.WHITE),
                                    "g1" to ChessPiece(ChessPieceType.KNIGHT, ChessColor.WHITE),
                                    "e8" to ChessPiece(ChessPieceType.KING, ChessColor.BLACK),
                                    "e7" to ChessPiece(ChessPieceType.PAWN, ChessColor.BLACK)
                                ),
                                expectedFrom = "e2",
                                expectedTo = "e4",
                                hint = "e2'deki piyonu e4'e sürerek hem merkezi tut hem fil ile vezirin önünü aç.",
                                explanation = "1. e4! Bir taşla iki kuş: hem merkez kontrolü hem de Fil + Vezir yolu açıldı.",
                                memoryHook = "Şahının önündeki piyonu 2 kare sürmek en hızlı gelişim yoludur!"
                            ),
                            Exercise.ChessPuzzle(
                                prompt = "Piyon Terfisi ile Kazan!",
                                subtitle = "Son yataya ulaşan piyonu 8. yataya sür",
                                boardPieces = mapOf(
                                    "c6" to ChessPiece(ChessPieceType.KING, ChessColor.WHITE),
                                    "d7" to ChessPiece(ChessPieceType.PAWN, ChessColor.WHITE),
                                    "a8" to ChessPiece(ChessPieceType.KING, ChessColor.BLACK)
                                ),
                                expectedFrom = "d7",
                                expectedTo = "d8",
                                hint = "d7'deki piyonu d8'e ilerleterek Vezire terfi ettir!",
                                explanation = "1. d8=V+! Küçük piyon 8. yatayda dev bir Vezir'e dönüştü!",
                                memoryHook = "Piyonlar asla geri gitmez, hep ileri gider ve 8. yatayda taç giyer!"
                            )
                        )
                    )
                )
            )
    )

    val chessTrack: LearningTrack by lazy {
        LearningTrack(
            id = "chess",
            title = "Satranç",
            nativeTitle = "♟️ Taktikler, Matlar & Açılışlar",
            emoji = "♟️",
            category = TrackCategory.CHESS,
            colorToken = TrackColorToken.TEAL,
            units = MathAndChessExpansion.buildExpandedChessUnits()
        )
    }
}
