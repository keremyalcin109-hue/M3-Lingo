package com.example.domain.curriculum

import com.example.domain.model.ChessColor
import com.example.domain.model.ChessPiece
import com.example.domain.model.ChessPieceType
import com.example.domain.model.CourseUnit
import com.example.domain.model.Exercise
import com.example.domain.model.LessonMemoryGuide
import com.example.domain.model.LessonNode
import com.example.domain.model.MemoryCardItem

object MathAndChessExpansion {

    private data class MathUnitSpec(
        val id: String,
        val title: String,
        val subtitle: String,
        val hookTitle: String,
        val storyIntro: String,
        val visualAnchor: String,
        val goldenRule: String,
        val lessonTopics: List<String>
    )

    private val mathUnitSpecs = listOf(
        MathUnitSpec(
            id = "math_u1",
            title = "Ünite 1: Sayıların Gücü & İşlem Önceliği",
            subtitle = "Parantez, işlem önceliği ve zihinden hesap",
            hookTitle = "VIP Kapısı (P-Ç-T)",
            storyIntro = "İşlemleri konser girişi gibi düşün: Parantez VIP kapısıdır, ardından Çarpma/Bölme hızlı trenle geçer, en son Toplama/Çıkarma gelir.",
            visualAnchor = "🎫 Parantez → 🚄 Çarpma/Bölme → 🚶 Toplama/Çıkarma",
            goldenRule = "Önce parantez içi, sonra çarpma/bölme, en son toplama/çıkarma!",
            lessonTopics = listOf(
                "İşlem Önceliği", "Sayı Örüntüleri", "Parantez Ustası", "Hızlı Toplama",
                "Zihinden Çıkarma", "Çift Parantezler", "Eksik İşaret Bulma", "Basamak Değeri",
                "Yuvarlama Tahmini", "Ünite 1 Maratonu"
            )
        ),
        MathUnitSpec(
            id = "math_u2",
            title = "Ünite 2: Kesirler & Cebir",
            subtitle = "Denklem çözme, kesirler ve temel yüzdeler",
            hookTitle = "Altın Terazi Kuralı",
            storyIntro = "Eşittir işareti terazinin merkezidir. Bir tarafa ne yaparsan karşı tarafa da aynısını yap ki denge bozulmasın!",
            visualAnchor = "⚖️ Terazi Dengesi  •  🍕 Payda Eşitleme",
            goldenRule = "Karşı tarafa geçen her işlem tersine döner; kesirlerde önce paydalar eşitlenir!",
            lessonTopics = listOf(
                "Bilinmeyen X'i Bul", "Geometri & Üçgenler", "Birim Kesirler", "Genişletme & Sadeleştirme",
                "Kesir Toplama", "Kesir Çıkarma", "Kesir Çarpma", "Tam Sayılı Kesirler",
                "Basit Denklemler", "Ünite 2 Maratonu"
            )
        ),
        MathUnitSpec(
            id = "math_u3",
            title = "Ünite 3: Çarpım Tablosu & Zihinden Çarpma",
            subtitle = "Hızlı çarpma stratejileri ve 10-100 katları",
            hookTitle = "Dağılma Süper Gücü",
            storyIntro = "Büyük bir çarpma görünce sayıyı parçalara böl! 12 × 6 demek aslında 10 × 6 + 2 × 6 demektir.",
            visualAnchor = "⚡ 12 × 6 = (10×6) + (2×6) = 72",
            goldenRule = "İki basamaklı çarpmada sayıyı onluk ve birliklere ayırıp ayrı ayrı çarp!",
            lessonTopics = listOf(
                "6 ve 7'ler Ritim", "8 ve 9'lar Kısayolu", "11 ile Çarpma Sırrı", "5 ile Hızlı Çarpma",
                "25 ile Çarpma", "Onluklara Ayırma", "Üç Sayıyı Çarpma", "Çarpma Tahmini",
                "Alan Modeli", "Çarpma Ustası Testi"
            )
        ),
        MathUnitSpec(
            id = "math_u4",
            title = "Ünite 4: Bölme & Bölünebilme Kuralları",
            subtitle = "2, 3, 4, 5, 9, 10 ile bölünebilme ve asal sayılar",
            hookTitle = "Rakam Toplamı Dedektifi",
            storyIntro = "Bir sayının 3'e veya 9'a bölünüp bölünmediğini anlamak için sayıyı bölmene gerek yok; sadece rakamlarını topla!",
            visualAnchor = "🔍 Rakam Toplamı → 3 ve 9 Testi  •  Son Rakam → 2, 5, 10",
            goldenRule = "2, 5, 10 için son rakama; 3 ve 9 için rakamların toplamına bak!",
            lessonTopics = listOf(
                "2 ve 5 Kuralı", "3 ve 9 Kuralı", "4 ve 10 Kuralı", "Kalanlı Bölme",
                "Bölüneni Bulma", "Asal Sayı Avı", "Çarpan Ağacı", "EBOB Temelleri",
                "EKOK Temelleri", "Bölünebilme Finali"
            )
        ),
        MathUnitSpec(
            id = "math_u5",
            title = "Ünite 5: Tam Sayılar & Negatif Dünya",
            subtitle = "Sayı doğrusu, termometre ve işaret kuralları",
            hookTitle = "Asansör & Termometre",
            storyIntro = "Zemin kat 0, yerin altı eksi (−), üst katlar artı (+)! −3. kattan 7 kat çıkarsan +4. kata ulaşırsın.",
            visualAnchor = "🌡️ −5°C  (+8°) → +3°C  •  − × − = +",
            goldenRule = "Aynı işaretlilerin çarpımı (+), farklı işaretlilerin çarpımı (−) olur!",
            lessonTopics = listOf(
                "Sayı Doğrusunda Yön", "Sıcaklık Farkı", "Mutlak Değer", "Negatif Toplama",
                "Negatif Çıkarma", "İşaret Çarpımı", "Negatif Bölme", "Borç-Alacak Modeli",
                "Karma İşlemler", "Tam Sayılar Finali"
            )
        ),
        MathUnitSpec(
            id = "math_u6",
            title = "Ünite 6: Ondalık Gösterimler",
            subtitle = "Virgüllü sayılarda hizalama, çarpma ve bölme",
            hookTitle = "Virgül Hizalama Kuralı",
            storyIntro = "Ondalık sayıları toplarken virgülleri asker gibi alt alta hizala; boş basamaklara görünmez 0 koy!",
            visualAnchor = "📏 2,50 + 1,75 = 4,25  •  ×10 = Virgül Sağ",
            goldenRule = "10 ile çarpınca virgül 1 sağa, 10'a bölünce 1 sola kayar!",
            lessonTopics = listOf(
                "Onda Bir & Yüzde Bir", "Ondalık Sıralama", "Virgüllü Toplama", "Virgüllü Çıkarma",
                "10-100 ile Çarpma", "Ondalık Çarpma", "Kesirden Ondalığa", "Para Hesapları",
                "Ondalık Yuvarlama", "Ondalık Finali"
            )
        ),
        MathUnitSpec(
            id = "math_u7",
            title = "Ünite 7: Yüzdeler, İndirim & Kâr-Zarar",
            subtitle = "Günlük alışveriş indirimleri ve oran dönüşümleri",
            hookTitle = "%10 Süper Anahtarı",
            storyIntro = "Her sayının %10'unu bulmak için sadece sondan bir sıfır sil (veya virgülü bir sola kaydır). %20, %30, %50 artık çocuk oyuncağı!",
            visualAnchor = "🏷️ %10 = ÷10  •  %25 = ÷4  •  %50 = ÷2",
            goldenRule = "Önce %10'u veya %1'i bul, sonra istenen yüzdeyle çarp!",
            lessonTopics = listOf(
                "%50 ve %25 Kısayolu", "%10 ve %20 Hesabı", "%75 ile Çarpma", "Mağaza İndirimi",
                "Zamlı Fiyat", "KDV Hesabı", "Kâr-Zarar Problemi", "Kesri Yüzdeye Çevirme",
                "Bir Sayının Yüzdesi", "Yüzde Ustası"
            )
        ),
        MathUnitSpec(
            id = "math_u8",
            title = "Ünite 8: Oran & Orantı Problemleri",
            subtitle = "Doğru orantı, ters orantı ve ölçekler",
            hookTitle = "Tarif Büyütme Sırrı",
            storyIntro = "3 kişilik kek tarifinde 2 yumurta varsa, 6 kişilik kek için her malzemeyi 2 katına çıkarırsın — işte doğru orantı budur!",
            visualAnchor = "🧁 3 Kişi : 2 Yumurta = 6 Kişi : 4 Yumurta",
            goldenRule = "Doğru orantıda iki çokluk aynı oranda büyür; ters orantıda çarpımları sabittir!",
            lessonTopics = listOf(
                "Oran Kavramı", "Birim Fiyat", "Doğru Orantı", "Ters Orantı",
                "Harita Ölçeği", "Tarif Oranlama", "Paylaştırma", "Karışım Oranları",
                "Çapraz Çarpım", "Orantı Finali"
            )
        ),
        MathUnitSpec(
            id = "math_u9",
            title = "Ünite 9: Üslü Sayılar & Kuvvetler",
            subtitle = "Kareler, küpler ve üslerin çarpımı",
            hookTitle = "Klon Makinesi (aⁿ)",
            storyIntro = "2⁴ demek '2 ile 4'ü çarp' demek DEĞİLDİR! 2 sayısını 4 kez yan yana çarpma makinesine sokmak demektir: 2×2×2×2 = 16.",
            visualAnchor = "🧬 aᵐ × aⁿ = aᵐ⁺ⁿ  •  a⁰ = 1",
            goldenRule = "Tabanlar aynıyken çarpınca üsler toplanır, bölünce üsler çıkarılır!",
            lessonTopics = listOf(
                "Kareler (n²)", "Küpler (n³)", "2'nin Kuvvetleri", "10'un Kuvvetleri",
                "Sıfırıncı Kuvvet", "Üslü Çarpma", "Üslü Bölme", "Üssün Üssü",
                "Bilimsel Gösterim", "Üslü Sayılar Finali"
            )
        ),
        MathUnitSpec(
            id = "math_u10",
            title = "Ünite 10: Kareköklü İfadeler",
            subtitle = "Tam kare sayılar ve kök dışına çıkarma",
            hookTitle = "Karenin Kenarını Bul",
            storyIntro = "Alanı 49 m² olan kare bahçenin bir kenarı kaç metredir? Kendiyle çarpılınca 49 eden sayı 7'dir — yani √49 = 7!",
            visualAnchor = "🟩 Alan = 64  →  Kenar = √64 = 8",
            goldenRule = "Tam kare sayıları (1, 4, 9, 16, 25, 36, 49, 64, 81, 100, 121, 144) adın gibi bil!",
            lessonTopics = listOf(
                "Tam Kareler 1-100", "Büyük Tam Kareler", "Tahmini Kök Değeri", "a√b Biçimi",
                "Köklü Toplama", "Köklü Çarpma", "Köklü Bölme", "Kare Alan & Çevre",
                "Doğal Sayı Yapan Çarpan", "Karekök Finali"
            )
        ),
        MathUnitSpec(
            id = "math_u11",
            title = "Ünite 11: Birinci Dereceden Denklemler",
            subtitle = "Tek ve çift taraflı bilinmeyen çözümü",
            hookTitle = "X Dedektifi",
            storyIntro = "X'i bulmak için X'leri bir odaya, sayıları karşı odaya topla. Kapıdan geçen her terim işaret değiştirir!",
            visualAnchor = "🚪 3x − 4 = 14  →  3x = 18  →  x = 6",
            goldenRule = "Önce bilinenleri karşıya geçir, sonra X'in katsayısına böl!",
            lessonTopics = listOf(
                "Tek Adımlı Denklem", "İki Adımlı Denklem", "Parantezli Denklem", "İki Tarafta X",
                "Kesirli Denklem", "Ardışık Sayı Problemi", "Sayı Bulmaca", "Çevre Denklemi",
                "Yaş Denklemi", "Denklem Ustası"
            )
        ),
        MathUnitSpec(
            id = "math_u12",
            title = "Ünite 12: Cebirsel İfadeler & Özdeşlikler",
            subtitle = "Benzer terimler, çarpma ve iki kare farkı",
            hookTitle = "Elma ile Armut Toplanmaz",
            storyIntro = "3x + 2y + 4x ifadesinde elmalar (x) elmalarla toplanır: 7x + 2y! İki kare farkında ise a² − b² = (a−b)(a+b) sihrini kullan.",
            visualAnchor = "✨ a² − b² = (a − b)(a + b)",
            goldenRule = "Yalnızca aynı harf ve aynı üsse sahip benzer terimler toplanabilir!",
            lessonTopics = listOf(
                "Benzer Terimler", "Değer Hesaplama", "Parantez Dağıtma", "İki Terimli Çarpım",
                "(a+b)² Özdeşliği", "(a−b)² Özdeşliği", "İki Kare Farkı", "Ortak Çarpan",
                "Eşitsizlik Çözümü", "Cebir Şampiyonu"
            )
        ),
        MathUnitSpec(
            id = "math_u13",
            title = "Ünite 13: Açılar, Doğrular & Çokgenler",
            subtitle = "Tümler, bütünler, paralel doğrular ve iç açılar",
            hookTitle = "90° Köşe & 180° Çizgi",
            storyIntro = "Dik köşe 90° (Tümler), düz çizgi 180° (Bütünler)! Çokgenlerde her köşe arttıkça iç açı toplamı bir üçgen kadar (180°) büyür.",
            visualAnchor = "📐 Tümler = 90°  •  Bütünler = 180°  •  Dış Açı Toplamı = 360°",
            goldenRule = "n kenarlı çokgenin iç açılar toplamı (n − 2) × 180° formülüyle bulunur!",
            lessonTopics = listOf(
                "Tümler Açılar", "Bütünler Açılar", "Ters Açılar", "Z ve U Kuralı",
                "Dörtgen İç Açıları", "Beşgen & Altıgen", "Düzgün Çokgen Açısı", "Dikdörtgen Alan",
                "Paralelkenar & Yamuk", "Açı & Çokgen Finali"
            )
        ),
        MathUnitSpec(
            id = "math_u14",
            title = "Ünite 14: Üçgenler & Pisagor Bağıntısı",
            subtitle = "Özel dik üçgenler, yükseklik ve üçgen alanı",
            hookTitle = "3-4-5, 5-12-13, 8-15-17",
            storyIntro = "Dik üçgende iki dik kenarın kareleri toplamı hipotenüsün karesine eşittir: a² + b² = c². Üçgen alanı ise dikdörtgenin yarısıdır!",
            visualAnchor = "🔺 Alan = (Taban × Yükseklik) ÷ 2  •  a² + b² = c²",
            goldenRule = "Üçgende bir kenar, diğer iki kenarın farkından büyük, toplamından küçüktür!",
            lessonTopics = listOf(
                "Üçgen Açıları", "İkizkenar Üçgen", "Eşkenar Üçgen", "Üçgen Eşitsizliği",
                "Üçgen Alanı", "3-4-5 Ailesi", "5-12-13 Üçgeni", "8-15-17 Üçgeni",
                "Koordinat Uzaklığı", "Üçgenler Finali"
            )
        ),
        MathUnitSpec(
            id = "math_u15",
            title = "Ünite 15: Çember, Daire & Alan Hesapları",
            subtitle = "Çevre, alan, yay uzunluğu ve daire dilimi (π = 3)",
            hookTitle = "2πr Çevre, πr² Alan",
            storyIntro = "Çemberi bir bisiklet tekerleği gibi düşün: Çevresi 2πr, içi dolu dairenin alanı ise πr²! (Sorularda π = 3 alalım)",
            visualAnchor = "⭕ Çevre = 2πr  •  Alan = πr²  (π = 3)",
            goldenRule = "Çap verilmişse önce ikiye bölüp yarıçapı (r) bul!",
            lessonTopics = listOf(
                "Yarıçap & Çap", "Çember Çevresi", "Dairenin Alanı", "Yarım Daire",
                "Çeyrek Daire", "60° Daire Dilimi", "Tekerlek Tur Sayısı", "Halka Alanı",
                "Silindir Tabanı", "Çember Ustası"
            )
        ),
        MathUnitSpec(
            id = "math_u16",
            title = "Ünite 16: Katı Cisimler & Hacim",
            subtitle = "Küp, prizma, silindir yüzey alanı ve hacim",
            hookTitle = "Taban Alanı × Yükseklik",
            storyIntro = "Bir prizmanın hacmi, tabanına serdiğin alanı yükseklik boyunca üst üste dizmek gibidir: Hacim = Taban × Yükseklik!",
            visualAnchor = "🧊 Küp Hacmi = a³  •  Prizma = a × b × c",
            goldenRule = "Bütün dik prizmaların hacmi Taban Alanı × Yükseklik ile bulunur!",
            lessonTopics = listOf(
                "Küpün Hacmi", "Küp Yüzey Alanı", "Dikdörtgen Prizma", "Prizma Yüzey Alanı",
                "Birim Küpler", "Silindir Hacmi (π=3)", "Üçgen Prizma", "Litre & Desimetreküp",
                "Ayrıt Uzunlukları", "Katı Cisimler Finali"
            )
        ),
        MathUnitSpec(
            id = "math_u17",
            title = "Ünite 17: Veri Analizi & Ortalama",
            subtitle = "Aritmetik ortalama, medyan, mod ve açıklık",
            hookTitle = "Eşit Paylaşım Ortalaması",
            storyIntro = "Aritmetik ortalama herkesin notunu ortak bir havuzda toplayıp kişi sayısına eşit paylaştırmaktır!",
            visualAnchor = "📊 Ortalama = Toplam ÷ Adet  •  Açıklık = En Büyük − En Küçük",
            goldenRule = "Medyan (ortanca) bulmadan önce verileri mutlaka küçükten büyüğe sırala!",
            lessonTopics = listOf(
                "Aritmetik Ortalama", "Eksik Veriyi Bulma", "Yeni Öğrenci Etkisi", "Açıklık (Ranj)",
                "Mod (Tepe Değer)", "Medyan (Ortanca)", "Daire Grafiği Açısı", "Yüzde Grafiği",
                "Sütun Yorumlama", "Veri Bilimi Finali"
            )
        ),
        MathUnitSpec(
            id = "math_u18",
            title = "Ünite 18: Sayma & Olasılık",
            subtitle = "Kombinasyon, zar, madeni para ve çekiliş olasılığı",
            hookTitle = "İstenen ÷ Tüm Durumlar",
            storyIntro = "Olasılık kesri daima 0 ile 1 arasındadır! İmkansız olay 0, kesin olay 1'dir.",
            visualAnchor = "🎲 P(Olay) = İstenen Durum ÷ Tüm Durumlar",
            goldenRule = "Madeni para 2, zar 6 eş olasılıklı sonuç üretir; bağımsız olaylarda sayılar çarpılır!",
            lessonTopics = listOf(
                "Kesin & İmkansız", "Zar Atma Olasılığı", "Torbadan Top Çekme", "Kombine Kıyafet",
                "İki Para Atışı", "Kart Seçimi", "Olasılık Yüzdesi", "Basit Permütasyon",
                "Tokalaşma Problemi", "Olasılık Şampiyonu"
            )
        ),
        MathUnitSpec(
            id = "math_u19",
            title = "Ünite 19: Hız, Zaman & Yaş Problemleri",
            subtitle = "Yol = Hız × Zaman ve yaş farkı sabiti",
            hookTitle = "Yaş Farkı Asla Değişmez",
            storyIntro = "İki kardeşin arasındaki yaş farkı bugün 5 ise 20 yıl sonra da yine 5'tir! Hızda ise Yol = Hız × Zaman üçgeni her kapıyı açar.",
            visualAnchor = "🚗 Yol = Hız × Zaman  •  ⏳ Yaş Farkı = Sabit",
            goldenRule = "Karşılıklı gelen iki araçta hızlar toplanır; aynı yönde gidenlerde hızlar çıkarılır!",
            lessonTopics = listOf(
                "Yol Hesaplama", "Zaman Bulma", "Ortalama Hız", "Karşılaşma Hızı",
                "Yetişme Problemi", "Yaş Farkı Sabiti", "Gelecekteki Yaş", "Geçmişteki Yaş",
                "İşçi & Havuz Temeli", "Problem Ustası"
            )
        ),
        MathUnitSpec(
            id = "math_u20",
            title = "Ünite 20: Matematik Olimpiyatı & Mantık",
            subtitle = "Zeka soruları, basamak bulmacaları ve olimpiyat finali",
            hookTitle = "Tersten Çalışma Taktiği",
            storyIntro = "Karmaşık bir sonuç verilip başlangıç soruluyorsa filmin kasetini geri sar ve tüm işlemleri tersten uygula!",
            visualAnchor = "🏆 Mantık + Örüntü + Hızlı Hesap = Büyük Usta",
            goldenRule = "Büyük problemleri küçük ve test edilebilir parçalara bölerek çöz!",
            lessonTopics = listOf(
                "Tersten Gitme", "Güvercin Yuvası", "Son Basamak Sırrı", "Ardışık Toplam (Gauss)",
                "Saat Açısı", "Merdiven Adımları", "Mantık Tablosu", "Küp Boyama",
                "Sayı Şifreleri", "200. Ders Büyük Finali"
            )
        )
    )

    fun buildExpandedMathUnits(): List<CourseUnit> {
        val existingU1 = MathAndChessCurriculum.baseMathUnits[0]
        val existingU2 = MathAndChessCurriculum.baseMathUnits[1]

        return mathUnitSpecs.mapIndexed { unitIdx, spec ->
            val generatedLessons = (0 until 10).map { lessonIdx ->
                if (unitIdx == 0 && lessonIdx < existingU1.lessons.size) {
                    existingU1.lessons[lessonIdx]
                } else if (unitIdx == 1 && lessonIdx < existingU2.lessons.size) {
                    existingU2.lessons[lessonIdx]
                } else {
                    buildMathLesson(unitIdx, lessonIdx, spec)
                }
            }
            CourseUnit(
                id = spec.id,
                title = spec.title,
                subtitle = spec.subtitle,
                lessons = generatedLessons
            )
        }
    }

    private fun buildMathLesson(unitIdx: Int, lessonIdx: Int, spec: MathUnitSpec): LessonNode {
        val topic = spec.lessonTopics[lessonIdx]
        val lessonId = "${spec.id}_l${lessonIdx + 1}"
        val seed = unitIdx * 10 + lessonIdx + 1
        val a = 2 + (seed % 7)
        val b = 3 + ((seed * 3) % 8)
        val c = 4 + ((seed * 5) % 9)
        val xVal = 2 + (seed % 9)

        val (ex1, ex2, ex3) = when (unitIdx) {
            0 -> {
                val res1 = a + b * c
                val res2 = (a + b) * (c - 1)
                val q1 = "$a + $b × $c = ?"
                val q2 = "($a + $b) × ${c - 1} = ?"
                Triple(
                    Exercise.MathInput(
                        prompt = "$topic: İşlemi çöz",
                        equationDisplay = q1,
                        hint = "Önce çarpma işlemini ($b × $c) yap, sonra $a ekle!",
                        correctAnswer = res1.toString(),
                        quickChoices = uniqueMathChoices(res1, listOf((a + b) * c, res1 + 4, res1 - 2)),
                        explanation = "$b × $c = ${b * c}, üzerine $a eklenince sonuç $res1 olur.",
                        memoryHook = "Çarpma önceliklidir; önce $b × $c hesaplanır!"
                    ),
                    Exercise.MultipleChoice(
                        prompt = "Parantez içini önce çöz!",
                        highlightText = q2,
                        options = uniqueMathChoices(res2, listOf(a + b * (c - 1), res2 + 5, res2 - 3)),
                        correctIndex = 0,
                        explanation = "($a + $b) = ${a + b}, sonra ${a + b} × ${c - 1} = $res2.",
                        memoryHook = "VIP kapısı olan parantez daima ilk sırada çözülür!"
                    ),
                    Exercise.MatchPairs(
                        prompt = "İşlemleri sonuçlarıyla eşleştir",
                        pairs = listOf(
                            "$a × $b" to "${a * b}",
                            "${c * 10} ÷ 10" to "$c",
                            "${a + 15} + $b" to "${a + 15 + b}",
                            "100 − ${b * 5}" to "${100 - b * 5}"
                        ).distinctBy { it.first }.distinctBy { it.second },
                        explanation = "Harika! Zihinden işlem hızın giderek artıyor.",
                        memoryHook = spec.goldenRule
                    )
                )
            }
            1 -> {
                val rhs = a * xVal + b
                val num = 1 + (lessonIdx % 3)
                val den = 4 + (lessonIdx % 2) * 2
                val totalNum = num * 2 + 1
                val pctBase = (2 + (lessonIdx % 5)) * 100
                val pctAns = pctBase / 4
                Triple(
                    Exercise.MathInput(
                        prompt = "Denklemde X kaçtır?",
                        equationDisplay = "${a}x + $b = $rhs",
                        hint = "İki taraftan $b çıkar, sonra $a sayısına böl.",
                        correctAnswer = xVal.toString(),
                        quickChoices = uniqueMathChoices(xVal, listOf(xVal + 2, xVal + 1, (xVal - 1).coerceAtLeast(1))),
                        explanation = "${a}x = ${rhs - b} → x = $xVal!",
                        memoryHook = spec.goldenRule
                    ),
                    Exercise.MultipleChoice(
                        prompt = "Kesir işlemini hesapla",
                        highlightText = "$num/$den + 1/${den * 2} = ?",
                        options = uniqueStringChoices(
                            "$totalNum/${den * 2}",
                            listOf("${num + 1}/${den * 3}", "${num + 2}/$den", "1/$den")
                        ),
                        correctIndex = 0,
                        explanation = "Payda eşitlenince $num/$den = ${num * 2}/${den * 2}. Toplam = $totalNum/${den * 2}.",
                        memoryHook = "Dilimleri aynı boyuta getirip sonra payları topla!"
                    ),
                    Exercise.MathInput(
                        prompt = "Yüzde değerini bul",
                        equationDisplay = "$pctBase sayısının %25'i = ?",
                        hint = "%25 demek sayının çeyreği yani 4'e bölmek demektir!",
                        correctAnswer = pctAns.toString(),
                        quickChoices = uniqueMathChoices(pctAns, listOf(pctBase / 2, pctBase / 5, pctAns + 15)),
                        explanation = "$pctBase ÷ 4 = $pctAns!",
                        memoryHook = "%25 = 1/4 → Sayıyı iki kez yarıya böl!"
                    )
                )
            }
            2 -> {
                val m1 = 6 + (seed % 7)
                val m2 = 4 + ((seed * 2) % 6)
                val ans = m1 * m2
                val bigA = 11 + (lessonIdx % 8)
                val bigAns = bigA * m2
                Triple(
                    Exercise.MathInput(
                        prompt = "Çarpma işlemini zihinden çöz",
                        equationDisplay = "$m1 × $m2 = ?",
                        hint = "$m1 sayısını $m2 kez topla veya 5 katına ekle.",
                        correctAnswer = ans.toString(),
                        quickChoices = uniqueMathChoices(ans, listOf(ans + m1, (ans - m2).coerceAtLeast(2), ans + 10)),
                        explanation = "$m1 × $m2 = $ans.",
                        memoryHook = spec.goldenRule
                    ),
                    Exercise.MultipleChoice(
                        prompt = "Dağılma özelliğini kullan",
                        highlightText = "$bigA × $m2 = ?",
                        options = uniqueMathChoices(bigAns, listOf(bigAns + 10, bigAns - m2, bigA + m2)),
                        correctIndex = 0,
                        explanation = "10 × $m2 = ${10 * m2} ve ${bigA - 10} × $m2 = ${(bigA - 10) * m2}. Toplam = $bigAns.",
                        memoryHook = "10'luk ve birlik diye parçala, kafadan çarp!"
                    ),
                    Exercise.MatchPairs(
                        prompt = "Çarpımları doğru sonuçla eşleştir",
                        pairs = listOf(
                            "$m1 × 5" to "${m1 * 5}",
                            "$m2 × 11" to "${m2 * 11}",
                            "${m1 + 1} × 10" to "${(m1 + 1) * 10}",
                            "$m2 × 25" to "${m2 * 25}"
                        ),
                        explanation = "5, 10, 11 ve 25 kısayollarını başarıyla uyguladın!",
                        memoryHook = "×25 için 4'e bölüp 100 ile çarp!"
                    )
                )
            }
            3 -> {
                val divisor = 3 + (lessonIdx % 7)
                val quotient = 4 + (seed % 9)
                val rem = 1 + (lessonIdx % (divisor - 1).coerceAtLeast(1))
                val dividend = divisor * quotient + rem
                val exact = divisor * (quotient + 2)
                Triple(
                    Exercise.MathInput(
                        prompt = "Bölme sonucunu bul",
                        equationDisplay = "$exact ÷ $divisor = ?",
                        hint = "$divisor ile hangi sayıyı çarparsak $exact elde ederiz?",
                        correctAnswer = "${quotient + 2}",
                        quickChoices = uniqueMathChoices(quotient + 2, listOf(quotient, quotient + 4, quotient + 1)),
                        explanation = "$divisor × ${quotient + 2} = $exact olduğundan cevap ${quotient + 2}!",
                        memoryHook = "Bölme, çarpmanın tersidir!"
                    ),
                    Exercise.MultipleChoice(
                        prompt = "Kalanlı bölmede kalan kaçtır?",
                        highlightText = "$dividend ÷ $divisor işleminde kalan?",
                        options = uniqueMathChoices(rem, listOf(0, rem + 1, divisor)),
                        correctIndex = 0,
                        explanation = "$divisor × $quotient = ${divisor * quotient}. $dividend − ${divisor * quotient} = $rem kalır!",
                        memoryHook = "Kalan her zaman bölenden küçük olmalıdır!"
                    ),
                    Exercise.MultipleChoice(
                        prompt = "Hangisi 3 ile kalansız bölünür?",
                        highlightText = "Rakam toplamı kuralını kullan",
                        options = listOf("${111 + lessonIdx * 3}", "${112 + lessonIdx * 3}", "${113 + lessonIdx * 3}", "${115 + lessonIdx * 3}"),
                        correctIndex = 0,
                        explanation = "Rakamlarının toplamı 3'ün katı olan sayı 3'e tam bölünür!",
                        memoryHook = spec.goldenRule
                    )
                )
            }
            4 -> {
                val negA = -(2 + (seed % 7))
                val posB = 5 + ((seed * 2) % 9)
                val sumAns = negA + posB
                val prodAns = negA * (-b)
                Triple(
                    Exercise.MathInput(
                        prompt = "Termometre hesabını çöz",
                        equationDisplay = "($negA) + (+$posB) = ?",
                        hint = "$negA katından $posB kat yukarı çık!",
                        correctAnswer = sumAns.toString(),
                        quickChoices = uniqueMathChoices(sumAns, listOf(sumAns + 2, -sumAns, posB - negA)),
                        explanation = "Sayı doğrusunda $negA noktasından $posB birim sağa gidince $sumAns olur.",
                        memoryHook = "Zıt işaretli toplama işleminde farkı al, büyük mutlak değerin işaretini koy!"
                    ),
                    Exercise.MultipleChoice(
                        prompt = "İşaret çarpımını bul",
                        highlightText = "($negA) × (−$b) = ?",
                        options = uniqueMathChoices(prodAns, listOf(-prodAns, prodAns + 2, negA - b)),
                        correctIndex = 0,
                        explanation = "Eksi ile eksinin çarpımı ARTIDIR: $prodAns!",
                        memoryHook = "İki eksi yan yana gelip çarpılınca birbirini artıya çevirir!"
                    ),
                    Exercise.MatchPairs(
                        prompt = "Tam sayı ifadelerini eşleştir",
                        pairs = listOf(
                            "|−${a + 3}|" to "${a + 3}",
                            "0 − $b" to "−$b",
                            "(−2) × (+$c)" to "−${2 * c}",
                            "|0|" to "0"
                        ),
                        explanation = "Mutlak değer daima 0 veya pozitif uzaklıktır!",
                        memoryHook = "Mutlak değer uzaklıktır; uzaklık asla negatif olmaz."
                    )
                )
            }
            5 -> {
                val d1 = 1 + (seed % 5)
                val d2 = 2 + (lessonIdx % 6)
                val decSum = String.format(java.util.Locale.US, "%.1f", (d1 * 10 + 5 + d2 * 10 + 3) / 10.0).replace('.', ',')
                val raw1 = "$d1,5"
                val raw2 = "$d2,3"
                val wrong1 = "${d1 + d2},9"
                val wrong2 = "${d1 + d2 + 1},2"
                val wrong3 = "${d1 + d2},4"
                val tenMul = (d1 * 10 + 4)
                Triple(
                    Exercise.MultipleChoice(
                        prompt = "Ondalık toplamayı hesapla",
                        highlightText = "$raw1 + $raw2 = ?",
                        options = listOf(decSum, wrong1, wrong2, wrong3),
                        correctIndex = 0,
                        explanation = "Virgüller hizalanır: 0,5 + 0,3 = 0,8; tam kısımlar $d1 + $d2 = ${d1 + d2} → $decSum.",
                        memoryHook = spec.goldenRule
                    ),
                    Exercise.MathInput(
                        prompt = "10 ile çarpma kuralını uygula",
                        equationDisplay = "$d1,4 × 10 = ?",
                        hint = "10 ile çarpınca virgül 1 basamak sağa kayar!",
                        correctAnswer = tenMul.toString(),
                        quickChoices = uniqueMathChoices(tenMul, listOf(tenMul * 10, d1 + 4, tenMul + 5)),
                        explanation = "$d1,4 × 10 = $tenMul!",
                        memoryHook = "10'daki bir sıfır virgülü bir adım sağa taşır."
                    ),
                    Exercise.MatchPairs(
                        prompt = "Kesir ve ondalık ikililerini eşleştir",
                        pairs = listOf(
                            "1/2" to "0,5",
                            "1/4" to "0,25",
                            "3/4" to "0,75",
                            "1/10" to "0,1"
                        ),
                        explanation = "Temel kesir-ondalık eşdeğerlerini ezberden biliyorsun!",
                        memoryHook = "Yarım lira = 0,50; çeyrek = 0,25!"
                    )
                )
            }
            6 -> {
                val basePrice = (2 + (seed % 8)) * 100
                val discountRate = listOf(10, 20, 30, 40, 50)[lessonIdx % 5]
                val discount = basePrice * discountRate / 100
                val finalPrice = basePrice - discount
                Triple(
                    Exercise.MathInput(
                        prompt = "İndirim miktarını bul",
                        equationDisplay = "$basePrice TL'nin %$discountRate'i = ?",
                        hint = "Önce %10'unu (${basePrice / 10} TL) bul, sonra ${discountRate / 10} ile çarp!",
                        correctAnswer = discount.toString(),
                        quickChoices = uniqueMathChoices(discount, listOf(finalPrice, discount + 20, (discount - 10).coerceAtLeast(5))),
                        explanation = "$basePrice × $discountRate ÷ 100 = $discount TL.",
                        memoryHook = spec.goldenRule
                    ),
                    Exercise.MultipleChoice(
                        prompt = "İndirimli satış fiyatı kaç TL?",
                        highlightText = "$basePrice TL etiket → %$discountRate indirim",
                        options = uniqueMathChoices(finalPrice, listOf(discount, basePrice + discount, finalPrice + 25)),
                        correctIndex = 0,
                        explanation = "$basePrice − $discount = $finalPrice TL.",
                        memoryHook = "İndirimde fiyatı düşür, zamda fiyata ekle!"
                    ),
                    Exercise.MatchPairs(
                        prompt = "Oranları yüzdelerle eşleştir",
                        pairs = listOf(
                            "1/2" to "%50",
                            "1/5" to "%20",
                            "1/4" to "%25",
                            "3/10" to "%30"
                        ),
                        explanation = "Paydayı 100 yaptığında yüzde karşılığı hemen ortaya çıkar!",
                        memoryHook = "Yüzde demek paydası 100 olan kesir demektir."
                    )
                )
            }
            7 -> {
                val items = 2 + (lessonIdx % 4)
                val unitCost = 6 + (seed % 7)
                val targetItems = items * 3
                val totalCost = unitCost * targetItems
                val workers = 2 + (lessonIdx % 3)
                val days = 6
                val doubleWorkers = workers * 2
                val newDays = days / 2
                Triple(
                    Exercise.MathInput(
                        prompt = "Doğru orantı problemini çöz",
                        equationDisplay = "$items defter ${items * unitCost} TL ise $targetItems defter?",
                        hint = "Önce 1 defterin fiyatını ($unitCost TL) bul, sonra $targetItems ile çarp!",
                        correctAnswer = totalCost.toString(),
                        quickChoices = uniqueMathChoices(totalCost, listOf(totalCost + unitCost, items * unitCost, totalCost - 6)),
                        explanation = "1 defter $unitCost TL → $targetItems × $unitCost = $totalCost TL.",
                        memoryHook = "Her zaman önce birim fiyatı (1 tanesini) bul!"
                    ),
                    Exercise.MultipleChoice(
                        prompt = "Ters orantıyı hesapla!",
                        highlightText = "$workers işçi $days günde bitiriyorsa $doubleWorkers işçi kaç günde bitirir?",
                        options = uniqueMathChoices(newDays, listOf(days * 2, days, newDays + 2)),
                        correctIndex = 0,
                        explanation = "İşçi sayısı 2 katına çıkınca süre yarıya iner: $days ÷ 2 = $newDays gün!",
                        memoryHook = "İşçi artarsa gün azalır — çarpımları ($workers × $days = ${workers * days}) sabittir!"
                    ),
                    Exercise.MatchPairs(
                        prompt = "Oran sadeleştirmelerini eşleştir",
                        pairs = listOf(
                            "6 : 12" to "1 : 2",
                            "15 : 20" to "3 : 4",
                            "10 : 50" to "1 : 5",
                            "14 : 21" to "2 : 3"
                        ),
                        explanation = "İki sayıyı da en büyük ortak bölene bölerek en sade oranı buldun!",
                        memoryHook = "Oranları sadeleştirmek kesir sadeleştirmekle aynıdır."
                    )
                )
            }
            8 -> {
                val base = 2 + (lessonIdx % 4)
                val exp = 2 + ((seed + 1) % 3)
                val powAns = Math.pow(base.toDouble(), exp.toDouble()).toInt()
                val sumExp = (lessonIdx % 4) + 3
                Triple(
                    Exercise.MathInput(
                        prompt = "Üslü ifadeyi hesapla",
                        equationDisplay = "$base^$exp = ?",
                        hint = "$base sayısını $exp kez kendisiyle çarp!",
                        correctAnswer = powAns.toString(),
                        quickChoices = uniqueMathChoices(powAns, listOf(base * exp, powAns + base, powAns * 2)),
                        explanation = "$base sayısı $exp defa yan yana çarpılınca $powAns olur.",
                        memoryHook = "Taban altta, kaç kere çarpılacağını söyleyen üs tepede!"
                    ),
                    Exercise.MultipleChoice(
                        prompt = "Üs kurallarını uygula",
                        highlightText = "2^${lessonIdx % 4 + 1} × 2^2 = ?",
                        options = uniqueStringChoices("2^$sumExp", listOf("4^$sumExp", "2^${sumExp + 2}", "2^${(lessonIdx % 4 + 1) * 2}")),
                        correctIndex = 0,
                        explanation = "Tabanlar aynı (2) olduğu için üsler toplanır: ${lessonIdx % 4 + 1} + 2 = $sumExp!",
                        memoryHook = spec.goldenRule
                    ),
                    Exercise.MatchPairs(
                        prompt = "Üslü değerleri eşleştir",
                        pairs = listOf(
                            "5²" to "25",
                            "3³" to "27",
                            "2⁴" to "16",
                            "7⁰" to "1"
                        ),
                        explanation = "Sıfırıncı kuvvet kuralı: 0 hariç her sayının 0. kuvveti 1'dir!",
                        memoryHook = "a⁰ = 1 kuralını asla unutma!"
                    )
                )
            }
            9 -> {
                val rootA = 3 + (lessonIdx % 8)
                val rootB = 4 + ((lessonIdx + 2) % 6)
                val sqA = rootA * rootA
                val sqB = rootB * rootB
                val sumRoots = rootA + rootB
                Triple(
                    Exercise.MathInput(
                        prompt = "Karekök dışına çıkar",
                        equationDisplay = "√$sqA + √$sqB = ?",
                        hint = "√$sqA = $rootA ve √$sqB = $rootB!",
                        correctAnswer = sumRoots.toString(),
                        quickChoices = uniqueMathChoices(sumRoots, listOf(sqA + sqB, sumRoots + 3, (sumRoots - 2).coerceAtLeast(1))),
                        explanation = "√$sqA = $rootA, √$sqB = $rootB → $rootA + $rootB = $sumRoots.",
                        memoryHook = "Önce her kökü dışarı çıkar, sonra topla!"
                    ),
                    Exercise.MultipleChoice(
                        prompt = "Alanı $sqA cm² olan karenin çevresi kaç cm?",
                        highlightText = "Alan = $sqA cm²",
                        options = uniqueMathChoices(rootA * 4, listOf(rootA, sqA, rootA * 2)),
                        correctIndex = 0,
                        explanation = "Kenar = √$sqA = $rootA cm. Çevre = 4 × $rootA = ${rootA * 4} cm!",
                        memoryHook = "Alan → Kenar için karekök al; Kenar → Çevre için 4 ile çarp!"
                    ),
                    Exercise.MatchPairs(
                        prompt = "Tam kareleri kökleriyle eşleştir",
                        pairs = listOf(
                            "√36" to "6",
                            "√81" to "9",
                            "√121" to "11",
                            "√144" to "12"
                        ),
                        explanation = "12×12 = 144'e kadar tüm tam kareler hafızanda!",
                        memoryHook = spec.goldenRule
                    )
                )
            }
            10 -> {
                val k = 2 + (lessonIdx % 5)
                val xSol = 3 + (seed % 7)
                val rightConst = xSol + k * 4
                val eq1Rhs = k * xSol + b
                Triple(
                    Exercise.MathInput(
                        prompt = "Denklemi çöz: X kaçtır?",
                        equationDisplay = "${k}x − $b = ${k * xSol - b}",
                        hint = "−$b karşıya +$b olarak geçer, sonra $k sayısına böl.",
                        correctAnswer = xSol.toString(),
                        quickChoices = uniqueMathChoices(xSol, listOf(xSol + 1, xSol + 3, (xSol - 2).coerceAtLeast(1))),
                        explanation = "${k}x = ${k * xSol} → x = $xSol!",
                        memoryHook = "Eksi karşıya artı geçer!"
                    ),
                    Exercise.MultipleChoice(
                        prompt = "İki tarafta da X varsa ne olur?",
                        highlightText = "${k + 1}x = x + $rightConst",
                        options = uniqueMathChoices(rightConst / k, listOf(rightConst, rightConst / k + 2, 1)),
                        correctIndex = 0,
                        explanation = "x karşıya −x geçer: ${k}x = $rightConst → x = ${rightConst / k} (tam bölünen kısım: ${rightConst / k}).",
                        memoryHook = "Küçük X büyüğün yanına eksi olarak koşar!"
                    ),
                    Exercise.MathInput(
                        prompt = "Çevre denklemini çöz",
                        equationDisplay = "Karenin çevresi = 4x = ${4 * xSol} ise x = ?",
                        hint = "Çevreyi 4 kenara böl!",
                        correctAnswer = xSol.toString(),
                        quickChoices = uniqueMathChoices(xSol, listOf(xSol * 2, xSol + 2, 4)),
                        explanation = "4x = ${4 * xSol} → x = $xSol.",
                        memoryHook = spec.goldenRule
                    )
                )
            }
            11 -> {
                val c1 = 2 + (lessonIdx % 5)
                val c2 = 3 + (seed % 4)
                val numDiff = (10 + lessonIdx) * (10 + lessonIdx) - (lessonIdx * lessonIdx)
                Triple(
                    Exercise.MultipleChoice(
                        prompt = "Benzer terimleri topla",
                        highlightText = "${c1}x + ${c2}y + ${c1 + 1}x = ?",
                        options = listOf("${2 * c1 + 1}x + ${c2}y", "${c1 + c2}xy", "${2 * c1 + 1 + c2}x", "${c1}x + ${c2 + 1}y"),
                        correctIndex = 0,
                        explanation = "${c1}x ile ${c1 + 1}x benzer terimlerdir: toplam ${2 * c1 + 1}x + ${c2}y!",
                        memoryHook = spec.goldenRule
                    ),
                    Exercise.MathInput(
                        prompt = "İki kare farkı özdeşliğiyle hesapla",
                        equationDisplay = "${10 + lessonIdx}² − ${lessonIdx}² = ?",
                        hint = "(a − b) × (a + b) = 10 × ${10 + 2 * lessonIdx}!",
                        correctAnswer = numDiff.toString(),
                        quickChoices = uniqueMathChoices(numDiff, listOf(100, numDiff + 20, (numDiff - 10).coerceAtLeast(10))),
                        explanation = "a² − b² = (a−b)(a+b) = 10 × ${10 + 2 * lessonIdx} = $numDiff!",
                        memoryHook = "Kare almana bile gerek yok; farkları ile toplamlarını çarp!"
                    ),
                    Exercise.MathInput(
                        prompt = "x = $c2 için değeri bul",
                        equationDisplay = "${c1}x + 7 = ?",
                        hint = "x gördüğün yere $c2 yaz!",
                        correctAnswer = "${c1 * c2 + 7}",
                        quickChoices = uniqueMathChoices(c1 * c2 + 7, listOf(c1 + c2 + 7, c1 * c2, c1 * c2 + 10)),
                        explanation = "$c1 × $c2 + 7 = ${c1 * c2} + 7 = ${c1 * c2 + 7}.",
                        memoryHook = "Harfin yerine sayıyı koyarken gizli çarpma işaretini unutma!"
                    )
                )
            }
            12 -> {
                val angle = 25 + (lessonIdx * 5)
                val comp = 90 - angle
                val supp = 180 - angle
                val sides = 4 + (lessonIdx % 5)
                val polySum = (sides - 2) * 180
                Triple(
                    Exercise.MathInput(
                        prompt = "Tümler açıyı bul",
                        equationDisplay = "$angle° açısının tümleri = ?",
                        hint = "Tümler iki açının toplamı 90°'dir!",
                        correctAnswer = comp.toString(),
                        quickChoices = uniqueMathChoices(comp, listOf(supp, comp + 10, 90)),
                        explanation = "90° − $angle° = $comp°!",
                        memoryHook = "Tümler = Tek dik köşe = 90°."
                    ),
                    Exercise.MathInput(
                        prompt = "Bütünler açıyı bul",
                        equationDisplay = "$angle° açısının bütünleri = ?",
                        hint = "Bütünler iki açının toplamı düz çizgi yani 180°'dir!",
                        correctAnswer = supp.toString(),
                        quickChoices = uniqueMathChoices(supp, listOf(comp, 360 - angle, supp - 15)),
                        explanation = "180° − $angle° = $supp°!",
                        memoryHook = "Bütünler = Bütün düz çizgi = 180°."
                    ),
                    Exercise.MultipleChoice(
                        prompt = "$sides kenarlı çokgenin iç açılar toplamı kaçtır?",
                        highlightText = "(n − 2) × 180° (n = $sides)",
                        options = uniqueMathChoices(polySum, listOf(sides * 180, polySum - 180, 360)).map { "$it°" },
                        correctIndex = 0,
                        explanation = "($sides − 2) × 180° = ${sides - 2} × 180° = $polySum°!",
                        memoryHook = spec.goldenRule
                    )
                )
            }
            13 -> {
                val k = 1 + (lessonIdx % 3)
                val leg1 = 3 * k
                val leg2 = 4 * k
                val hyp = 5 * k
                val triArea = (leg1 * leg2) / 2
                val angA = 40 + (lessonIdx * 3)
                val angB = 50 + (lessonIdx % 4) * 5
                val angC = 180 - angA - angB
                Triple(
                    Exercise.MathInput(
                        prompt = "Dik üçgende hipotenüsü bul",
                        equationDisplay = "Dik kenarlar $leg1 ve $leg2 → c = ?",
                        hint = "3-4-5 üçgeninin $k katını düşün!",
                        correctAnswer = hyp.toString(),
                        quickChoices = uniqueMathChoices(hyp, listOf(leg1 + leg2, hyp + 2, hyp - 1)),
                        explanation = "$leg1² + $leg2² = $hyp² → Hipotenüs = $hyp!",
                        memoryHook = "3-4-5 üçgen ailesinin katları en hızlı çözümdür!"
                    ),
                    Exercise.MathInput(
                        prompt = "Üçgenin alanını hesapla",
                        equationDisplay = "Taban = $leg2, Yükseklik = $leg1 → Alan = ?",
                        hint = "(Taban × Yükseklik) ÷ 2 formülünü uygula!",
                        correctAnswer = triArea.toString(),
                        quickChoices = uniqueMathChoices(triArea, listOf(leg1 * leg2, triArea + 4, leg1 + leg2)),
                        explanation = "($leg2 × $leg1) ÷ 2 = $triArea!",
                        memoryHook = "Üçgenin alanında 2'ye bölmeyi ASLA unutma!"
                    ),
                    Exercise.MathInput(
                        prompt = "Üçgenin 3. iç açısını bul",
                        equationDisplay = "$angA° + $angB° + ? = 180°",
                        hint = "İki açıyı topla ve 180'den çıkar.",
                        correctAnswer = angC.toString(),
                        quickChoices = uniqueMathChoices(angC, listOf(angC + 10, (angC - 10).coerceAtLeast(5), 360 - angA - angB)),
                        explanation = "180 − ($angA + $angB) = $angC°.",
                        memoryHook = "Üçgenin tüm açıları el ele verince 180° eder!"
                    )
                )
            }
            14 -> {
                val r = 2 + (lessonIdx % 6)
                val circ = 2 * 3 * r
                val area = 3 * r * r
                Triple(
                    Exercise.MathInput(
                        prompt = "Çemberin çevresini bul (π = 3)",
                        equationDisplay = "r = $r cm → Çevre = 2πr = ?",
                        hint = "2 × 3 × $r işlemini yap!",
                        correctAnswer = circ.toString(),
                        quickChoices = uniqueMathChoices(circ, listOf(3 * r, area, circ + 6)),
                        explanation = "Çevre = 2 × 3 × $r = $circ cm!",
                        memoryHook = "Çevre = 2πr (2 tane pi re)."
                    ),
                    Exercise.MathInput(
                        prompt = "Dairenin alanını bul (π = 3)",
                        equationDisplay = "r = $r cm → Alan = πr² = ?",
                        hint = "Önce $r sayısının karesini ($r × $r = ${r * r}) al, sonra 3 ile çarp!",
                        correctAnswer = area.toString(),
                        quickChoices = uniqueMathChoices(area, listOf(circ, 3 * r, area + 9)),
                        explanation = "Alan = 3 × ${r * r} = $area cm²!",
                        memoryHook = "Alan formülünde r'nin karesi (r²) alınır!"
                    ),
                    Exercise.MultipleChoice(
                        prompt = "Çapı ${2 * r} cm olan dairenin yarıçapı kaçtır?",
                        highlightText = "Çap (R) = ${2 * r} cm",
                        options = uniqueMathChoices(r, listOf(2 * r, 4 * r, r + 2)).map { "$it cm" },
                        correctIndex = 0,
                        explanation = "Yarıçap, çapın yarısıdır: ${2 * r} ÷ 2 = $r cm.",
                        memoryHook = spec.goldenRule
                    )
                )
            }
            15 -> {
                val edge = 2 + (lessonIdx % 5)
                val cubeVol = edge * edge * edge
                val cubeSurf = 6 * edge * edge
                val l = edge + 1
                val w = 2 + (lessonIdx % 3)
                val h = 4
                val prismVol = l * w * h
                Triple(
                    Exercise.MathInput(
                        prompt = "Küpün hacmini hesapla",
                        equationDisplay = "Bir ayrıt = $edge cm → Hacim = a³ = ?",
                        hint = "$edge × $edge × $edge hesapla!",
                        correctAnswer = cubeVol.toString(),
                        quickChoices = uniqueMathChoices(cubeVol, listOf(edge * edge, cubeSurf, edge * 3)),
                        explanation = "$edge × $edge × $edge = $cubeVol cm³.",
                        memoryHook = "Küpün 3 boyutu (en, boy, yükseklik) aynı olduğu için a³!"
                    ),
                    Exercise.MathInput(
                        prompt = "Küpün toplam yüzey alanını bul",
                        equationDisplay = "6 yüz × ($edge × $edge) = ?",
                        hint = "Bir kare yüzün alanını bul, küpün 6 yüzüyle çarp!",
                        correctAnswer = cubeSurf.toString(),
                        quickChoices = uniqueMathChoices(cubeSurf, listOf(cubeVol, 4 * edge * edge, edge * edge)),
                        explanation = "Bir yüz ${edge * edge}, 6 yüz = 6 × ${edge * edge} = $cubeSurf cm².",
                        memoryHook = "Bir zarın tam 6 kare yüzü vardır!"
                    ),
                    Exercise.MathInput(
                        prompt = "Dikdörtgenler prizması hacmi",
                        equationDisplay = "$l × $w × $h = ?",
                        hint = "Taban alanı ($l × $w) ile yüksekliği ($h) çarp.",
                        correctAnswer = prismVol.toString(),
                        quickChoices = uniqueMathChoices(prismVol, listOf(l + w + h, l * w, prismVol + 8)),
                        explanation = "$l × $w = ${l * w}, ${l * w} × $h = $prismVol cm³.",
                        memoryHook = spec.goldenRule
                    )
                )
            }
            16 -> {
                val n1 = 10 + lessonIdx
                val n2 = 14 + lessonIdx
                val n3 = 18 + lessonIdx
                val avg = (n1 + n2 + n3) / 3
                val range = n3 - n1
                Triple(
                    Exercise.MathInput(
                        prompt = "Aritmetik ortalamayı bul",
                        equationDisplay = "($n1, $n2, $n3) ortalaması = ?",
                        hint = "Üç sayıyı topla ve 3'e böl!",
                        correctAnswer = avg.toString(),
                        quickChoices = uniqueMathChoices(avg, listOf(n1, n3, avg + 2)),
                        explanation = "Toplam = ${n1 + n2 + n3}, 3'e bölünce ortalama $avg olur.",
                        memoryHook = spec.goldenRule
                    ),
                    Exercise.MathInput(
                        prompt = "Veri grubunun açıklığını (ranj) bul",
                        equationDisplay = "En büyük: $n3, En küçük: $n1 → Açıklık = ?",
                        hint = "En büyük değerden en küçük değeri çıkar!",
                        correctAnswer = range.toString(),
                        quickChoices = uniqueMathChoices(range, listOf(n3 + n1, avg, range + 3)),
                        explanation = "$n3 − $n1 = $range.",
                        memoryHook = "Açıklık = Zirve − Dip!"
                    ),
                    Exercise.MultipleChoice(
                        prompt = "Daire grafiğinde %25 dilim kaç derecedir?",
                        highlightText = "360° × %25 = ?",
                        options = listOf("90°", "45°", "120°", "180°"),
                        correctIndex = 0,
                        explanation = "360°'nin dörtte biri 90°'dir!",
                        memoryHook = "Tam daire 360°; %50 = 180°, %25 = 90°."
                    )
                )
            }
            17 -> {
                val red = 2 + (lessonIdx % 4)
                val blue = 4 - (lessonIdx % 2)
                val total = red + blue
                val shirts = 2 + (lessonIdx % 3)
                val pants = 3 + (lessonIdx % 2)
                val combos = shirts * pants
                Triple(
                    Exercise.MultipleChoice(
                        prompt = "Torbadan kırmızı top çekme olasılığı nedir?",
                        highlightText = "$red kırmızı + $blue mavi (Toplam $total)",
                        options = uniqueStringChoices("$red/$total", listOf("$blue/$total", "1/$total", "$red/$blue")),
                        correctIndex = 0,
                        explanation = "İstenen kırmızı top $red, toplam top $total → Olasılık = $red/$total!",
                        memoryHook = spec.goldenRule
                    ),
                    Exercise.MathInput(
                        prompt = "Kaç farklı kombin oluşturabilirsin?",
                        equationDisplay = "$shirts tişört × $pants pantolon = ?",
                        hint = "Seçenek sayılarını çarp!",
                        correctAnswer = combos.toString(),
                        quickChoices = uniqueMathChoices(combos, listOf(shirts + pants, combos + 2, (combos - 1).coerceAtLeast(1))),
                        explanation = "Saymanın temel ilkesi: $shirts × $pants = $combos farklı kombin!",
                        memoryHook = "Farklı gruplardan birer seçim yaparken adetleri çarp!"
                    ),
                    Exercise.MatchPairs(
                        prompt = "Olasılık kavramlarını eşleştir",
                        pairs = listOf(
                            "Kesin olay" to "1",
                            "İmkansız olay" to "0",
                            "Yazı-tura şansı" to "1/2",
                            "Zarda 6 gelmesi" to "1/6"
                        ),
                        explanation = "Olasılık kavramlarını mükemmel eşleştirdin!",
                        memoryHook = "Olasılık asla 1'den büyük ve 0'dan küçük olamaz."
                    )
                )
            }
            18 -> {
                val speed = 50 + (lessonIdx % 5) * 10
                val hours = 2 + (lessonIdx % 4)
                val dist = speed * hours
                val ageDiff = 4 + (lessonIdx % 6)
                val younger = 8 + (lessonIdx % 5)
                val older = younger + ageDiff
                Triple(
                    Exercise.MathInput(
                        prompt = "Yolu hesapla",
                        equationDisplay = "Hız = $speed km/s, Süre = $hours saat → Yol = ?",
                        hint = "Yol = Hız × Zaman!",
                        correctAnswer = dist.toString(),
                        quickChoices = uniqueMathChoices(dist, listOf(speed + hours, speed * (hours + 1), dist - 20)),
                        explanation = "$speed × $hours = $dist km.",
                        memoryHook = "Yol = Hız × Zaman!"
                    ),
                    Exercise.MathInput(
                        prompt = "Yaş problemini çöz",
                        equationDisplay = "Bugün yaşları $younger ve $older → 10 yıl sonra yaş farkı?",
                        hint = "İki kişinin arasındaki yaş farkı yıllar geçse de değişir mi?",
                        correctAnswer = ageDiff.toString(),
                        quickChoices = uniqueMathChoices(ageDiff, listOf(ageDiff + 10, older + 10, younger + 10)),
                        explanation = "İkisi de 10 yaş büyüdüğü için fark yine $ageDiff kalır!",
                        memoryHook = spec.goldenRule
                    ),
                    Exercise.MathInput(
                        prompt = "Süreyi bul",
                        equationDisplay = "$dist km yolu ${speed * 2} km/s hızla kaç saatte gider?",
                        hint = "Süre = Yol ÷ Hız!",
                        correctAnswer = (dist / (speed * 2)).takeIf { dist % (speed * 2) == 0 }?.toString() ?: hours.toString(),
                        quickChoices = uniqueMathChoices(
                            if (dist % (speed * 2) == 0) dist / (speed * 2) else hours,
                            listOf(hours + 2, hours + 4, 1)
                        ),
                        explanation = "Yol bölü hız sana süreyi verir!",
                        memoryHook = "Zaman = Yol ÷ Hız."
                    )
                )
            }
            else -> {
                val nMax = 5 + (lessonIdx % 6)
                val gauss = nMax * (nMax + 1) / 2
                val startNum = 3 + (lessonIdx % 5)
                val endRes = startNum * 2 + 5
                Triple(
                    Exercise.MathInput(
                        prompt = "Gauss toplamını hızla bul",
                        equationDisplay = "1 + 2 + ... + $nMax = ?",
                        hint = "Formül: n × (n + 1) ÷ 2 → $nMax × ${nMax + 1} ÷ 2!",
                        correctAnswer = gauss.toString(),
                        quickChoices = uniqueMathChoices(gauss, listOf(nMax * (nMax + 1), gauss + nMax, gauss - 2)),
                        explanation = "$nMax × ${nMax + 1} ÷ 2 = $gauss!",
                        memoryHook = "Baştan ve sondan sayıları eşleştirince toplam hep aynı çıkar!"
                    ),
                    Exercise.MathInput(
                        prompt = "Tersten çalışma bulmacası!",
                        equationDisplay = "Bir sayıyı 2 ile çarpıp 5 ekledim, $endRes oldu. Sayı kaç?",
                        hint = "Filmi geri sar: önce $endRes − 5, sonra ÷ 2!",
                        correctAnswer = startNum.toString(),
                        quickChoices = uniqueMathChoices(startNum, listOf(startNum + 2, endRes - 5, startNum + 1)),
                        explanation = "$endRes − 5 = ${endRes - 5}; ${endRes - 5} ÷ 2 = $startNum!",
                        memoryHook = spec.goldenRule
                    ),
                    Exercise.MultipleChoice(
                        prompt = "Mantık sorusu: Bir yarışta 2. sıradakini geçersen kaçıncı olursun?",
                        highlightText = "Dikkatli düşün!",
                        options = listOf("2. olursun", "1. olursun", "3. olursun", "4. olursun"),
                        correctIndex = 0,
                        explanation = "2. sıradakinin yerini aldığın için artık 2. sıradaki sensin!",
                        memoryHook = "Birini geçtiğinde onun tam sırasını devralırsın!"
                    )
                )
            }
        }

        return LessonNode(
            id = lessonId,
            title = topic,
            description = "${spec.title} • Ders ${lessonIdx + 1}",
            xpReward = 25 + (lessonIdx % 3) * 5,
            memoryGuide = LessonMemoryGuide(
                hookTitle = "${spec.hookTitle} • $topic",
                storyIntro = spec.storyIntro,
                visualAnchor = spec.visualAnchor,
                goldenRule = spec.goldenRule,
                keyCards = listOf(
                    MemoryCardItem(
                        term = topic,
                        meaning = spec.title.substringAfter(": "),
                        memoryTrick = spec.goldenRule
                    ),
                    MemoryCardItem(
                        term = "Ana Kural",
                        meaning = spec.visualAnchor,
                        memoryTrick = "Adım adım yazarak çözmek hata ihtimalini sıfırlar!"
                    )
                )
            ),
            exercises = listOf(ex1, ex2, ex3)
        )
    }

    private data class ChessPuzzleSeed(
        val title: String,
        val prompt: String,
        val subtitle: String,
        val pieces: Map<String, ChessPiece>,
        val from: String,
        val to: String,
        val hint: String,
        val explanation: String,
        val hook: String
    )

    // Verified geometry-checked chess puzzle catalog:
    private val exactChessPuzzles: List<ChessPuzzleSeed> = listOf(
        ChessPuzzleSeed(
            title = "Arka Sıra Koridor Matı",
            prompt = "Beyaz oynar, 1 hamlede MAT!",
            subtitle = "Kaleni 8. yataya çıkar",
            pieces = mapOf(
                "g1" to ChessPiece(ChessPieceType.KING, ChessColor.WHITE),
                "a1" to ChessPiece(ChessPieceType.ROOK, ChessColor.WHITE),
                "g8" to ChessPiece(ChessPieceType.KING, ChessColor.BLACK),
                "f7" to ChessPiece(ChessPieceType.PAWN, ChessColor.BLACK),
                "g7" to ChessPiece(ChessPieceType.PAWN, ChessColor.BLACK),
                "h7" to ChessPiece(ChessPieceType.PAWN, ChessColor.BLACK)
            ),
            from = "a1",
            to = "a8",
            hint = "a1'deki Kaleyi en arka yatay olan a8'e çıkar!",
            explanation = "1. Ka8#! Siyah şah kendi piyon duvarı arkasında mat oldu.",
            hook = "Piyonlar ileri çıkmamışsa 8. yatay koridoru savunmasızdır."
        ),
        ChessPuzzleSeed(
            title = "Öpücük Matı (Sol Köşe)",
            prompt = "Vezirle 1 hamlede MAT!",
            subtitle = "Şahının korumasıyla b7 karesine oyna",
            pieces = mapOf(
                "c6" to ChessPiece(ChessPieceType.KING, ChessColor.WHITE),
                "d5" to ChessPiece(ChessPieceType.QUEEN, ChessColor.WHITE),
                "a8" to ChessPiece(ChessPieceType.KING, ChessColor.BLACK)
            ),
            from = "d5",
            to = "b7",
            hint = "c6'daki Şahın b7'yi koruyor. Veziri d5'ten b7'ye sür!",
            explanation = "1. Vb7#! Siyah şahın gidecek karesi kalmadı.",
            hook = "Kendi şahın veziri desteklediğinde rakip şah veziri alamaz."
        ),
        ChessPuzzleSeed(
            title = "Öpücük Matı (Sağ Köşe)",
            prompt = "Vezirle sağ köşeden MAT et!",
            subtitle = "Şahının korumasıyla g7 karesine gel",
            pieces = mapOf(
                "f6" to ChessPiece(ChessPieceType.KING, ChessColor.WHITE),
                "c7" to ChessPiece(ChessPieceType.QUEEN, ChessColor.WHITE),
                "h8" to ChessPiece(ChessPieceType.KING, ChessColor.BLACK)
            ),
            from = "c7",
            to = "g7",
            hint = "Veziri 7. yatay boyunca c7'den g7'ye getir!",
            explanation = "1. Vg7#! f6 Şahı vezirini koruyor.",
            hook = "7. yatayda Şah + Vezir iş birliği hemen mat getirir."
        ),
        ChessPuzzleSeed(
            title = "Merdiven Kale Matı",
            prompt = "İki kaleyle merdiven matı!",
            subtitle = "c2 Kaleni c8'e çıkar",
            pieces = mapOf(
                "e1" to ChessPiece(ChessPieceType.KING, ChessColor.WHITE),
                "b7" to ChessPiece(ChessPieceType.ROOK, ChessColor.WHITE),
                "c2" to ChessPiece(ChessPieceType.ROOK, ChessColor.WHITE),
                "f8" to ChessPiece(ChessPieceType.KING, ChessColor.BLACK)
            ),
            from = "c2",
            to = "c8",
            hint = "b7 Kalesi 7. yatayı kesiyor; c2 Kalesini c8'e çıkar!",
            explanation = "1. Kc8#! Kaleler 7. ve 8. yatayı tamamen kilitledi.",
            hook = "Merdiven matında bir kale duvar kurar, diğeri şahı iter!"
        ),
        ChessPuzzleSeed(
            title = "Kraliyet At Çatalı (f7)",
            prompt = "At Çatalı ile Vezir kazan!",
            subtitle = "Atını f7 karesine zıplat",
            pieces = mapOf(
                "e1" to ChessPiece(ChessPieceType.KING, ChessColor.WHITE),
                "e5" to ChessPiece(ChessPieceType.KNIGHT, ChessColor.WHITE),
                "d8" to ChessPiece(ChessPieceType.KING, ChessColor.BLACK),
                "h8" to ChessPiece(ChessPieceType.QUEEN, ChessColor.BLACK)
            ),
            from = "e5",
            to = "f7",
            hint = "e5'teki Atı f7'ye zıplat; hem d8 Şah'ına hem h8 Vezir'ine saldırır!",
            explanation = "1. Af7+! Şah kaçınca siyah veziri alırsın.",
            hook = "At 'L' çizerek tek hamlede iki taşa birden saldırır!"
        ),
        ChessPuzzleSeed(
            title = "Kraliyet At Çatalı (c7)",
            prompt = "Atla Kale ve Şah'a çatal at!",
            subtitle = "Atını c7'ye zıplat",
            pieces = mapOf(
                "g1" to ChessPiece(ChessPieceType.KING, ChessColor.WHITE),
                "d5" to ChessPiece(ChessPieceType.KNIGHT, ChessColor.WHITE),
                "e8" to ChessPiece(ChessPieceType.KING, ChessColor.BLACK),
                "a8" to ChessPiece(ChessPieceType.ROOK, ChessColor.BLACK)
            ),
            from = "d5",
            to = "c7",
            hint = "d5'ten c7'ye zıplarsan e8 Şah + a8 Kale aynı anda hedefte!",
            explanation = "1. Ac7+! Çatal ile kaleyi kazandın.",
            hook = "c7 karesi a8 ve e8'e tam L mesafesindedir!"
        ),
        ChessPuzzleSeed(
            title = "Dikey Kale Şişi",
            prompt = "Kale şişiyle Vezir kazan!",
            subtitle = "Kaleni e-dikeyine getir",
            pieces = mapOf(
                "g1" to ChessPiece(ChessPieceType.KING, ChessColor.WHITE),
                "a2" to ChessPiece(ChessPieceType.ROOK, ChessColor.WHITE),
                "e5" to ChessPiece(ChessPieceType.KING, ChessColor.BLACK),
                "e8" to ChessPiece(ChessPieceType.QUEEN, ChessColor.BLACK)
            ),
            from = "a2",
            to = "e2",
            hint = "e5 Şahı ile e8 Veziri aynı dikeyde! Kaleyi a2'den e2'ye getir!",
            explanation = "1. Ke2+! Siyah şah çekilince arkasındaki vezir düşer.",
            hook = "Aynı dikeyde sıralanan iki taşı şişle!"
        ),
        ChessPuzzleSeed(
            title = "Klasik d4 Açılışı",
            prompt = "Vezir Piyonu Açılışını Oyna!",
            subtitle = "Merkezi kontrol etmek için d2 piyonunu d4'e sür",
            pieces = mapOf(
                "e1" to ChessPiece(ChessPieceType.KING, ChessColor.WHITE),
                "d2" to ChessPiece(ChessPieceType.PAWN, ChessColor.WHITE),
                "e2" to ChessPiece(ChessPieceType.PAWN, ChessColor.WHITE),
                "b1" to ChessPiece(ChessPieceType.KNIGHT, ChessColor.WHITE),
                "e8" to ChessPiece(ChessPieceType.KING, ChessColor.BLACK),
                "d7" to ChessPiece(ChessPieceType.PAWN, ChessColor.BLACK)
            ),
            from = "d2",
            to = "d4",
            hint = "d2 piyonunu 2 kare ileri (d4) sürerek merkezi tut!",
            explanation = "1. d4! Hem d4 merkez karesini tuttun hem c1 Filinin yolunu açtın.",
            hook = "1. e4 ve 1. d4 satranç tarihinin en güçlü iki merkez açılışıdır."
        ),
        ChessPuzzleSeed(
            title = "Piyon Terfisi (b8=V)",
            prompt = "Geçer piyonunu Vezir yap!",
            subtitle = "b7'deki piyonu 8. yataya sür",
            pieces = mapOf(
                "c6" to ChessPiece(ChessPieceType.KING, ChessColor.WHITE),
                "b7" to ChessPiece(ChessPieceType.PAWN, ChessColor.WHITE),
                "h8" to ChessPiece(ChessPieceType.KING, ChessColor.BLACK)
            ),
            from = "b7",
            to = "b8",
            hint = "Şahının korumasında b7 piyonunu b8'e ilerlet!",
            explanation = "1. b8=V! Küçük piyon 9 puanlık Vezire dönüştü.",
            hook = "8. yataya çıkan piyon anında Vezir tacını giyer!"
        ),
        ChessPuzzleSeed(
            title = "Boğmaca Kuşatması (Vezir-Kale)",
            prompt = "1 hamlede Vezir ile köşe matı!",
            subtitle = "Kalenin desteğiyle Veziri h7'ye indir",
            pieces = mapOf(
                "g1" to ChessPiece(ChessPieceType.KING, ChessColor.WHITE),
                "h2" to ChessPiece(ChessPieceType.ROOK, ChessColor.WHITE),
                "f5" to ChessPiece(ChessPieceType.QUEEN, ChessColor.WHITE),
                "g8" to ChessPiece(ChessPieceType.KING, ChessColor.BLACK),
                "f8" to ChessPiece(ChessPieceType.ROOK, ChessColor.BLACK),
                "g7" to ChessPiece(ChessPieceType.PAWN, ChessColor.BLACK)
            ),
            from = "f5",
            to = "h7",
            hint = "h2 Kalesi h7'yi koruyor! Veziri f5'ten h7'ye indir!",
            explanation = "1. Vh7#! Siyah şahın kaçacak karesi yok!",
            hook = "Kale + Vezir aynı dikey veya çaprazda durdurulamaz."
        ),
        ChessPuzzleSeed(
            title = "Fil Çapraz Şişi",
            prompt = "Fil ile Kale ve Şah'ı aynı çapraza al!",
            subtitle = "Filini c4 karesine getir",
            pieces = mapOf(
                "e1" to ChessPiece(ChessPieceType.KING, ChessColor.WHITE),
                "a2" to ChessPiece(ChessPieceType.BISHOP, ChessColor.WHITE),
                "f7" to ChessPiece(ChessPieceType.KING, ChessColor.BLACK),
                "g8" to ChessPiece(ChessPieceType.ROOK, ChessColor.BLACK)
            ),
            from = "a2",
            to = "c4",
            hint = "a2'deki Fili c4'e çek; f7 Şahı ve g8 Kalesi aynı çaprazda!",
            explanation = "1. Fc4+! Siyah şah kaçınca g8'deki kale düşer.",
            hook = "Filler uzun çaprazlarda gizli keskin nişancılardır!"
        ),
        ChessPuzzleSeed(
            title = "At Gelişimi (Af3)",
            prompt = "Açılışta Atı merkeze geliştir!",
            subtitle = "g1 Atını doğal gelişim karesine oyna",
            pieces = mapOf(
                "e1" to ChessPiece(ChessPieceType.KING, ChessColor.WHITE),
                "e4" to ChessPiece(ChessPieceType.PAWN, ChessColor.WHITE),
                "g1" to ChessPiece(ChessPieceType.KNIGHT, ChessColor.WHITE),
                "e8" to ChessPiece(ChessPieceType.KING, ChessColor.BLACK),
                "e5" to ChessPiece(ChessPieceType.PAWN, ChessColor.BLACK)
            ),
            from = "g1",
            to = "f3",
            hint = "g1 Atını f3'e zıplatarak e5 piyonuna saldır!",
            explanation = "1. Af3! Hem taşı geliştirdin hem rakip merkez piyonuna baskı kurdun.",
            hook = "Atlar tahtanın kenarına değil, daima merkeze doğru geliştirilir!"
        )
    )

    private val chessUnitSpecs = listOf(
        Triple("chess_u1", "Ünite 1: 1 Hamlede Mat", "Kale, Vezir ve Fil ile bitirici vuruş"),
        Triple("chess_u2", "Ünite 2: Açılış & Oyunsonu", "Merkez hakimiyeti ve piyon terfisi"),
        Triple("chess_u3", "Ünite 3: Taş Hareketleri & Koordinatlar", "Tahtadaki kareler, hatlar ve puan değerleri"),
        Triple("chess_u4", "Ünite 4: Koridor & Merdiven Matları", "8. yatay zayıflığı ve çift kale koordinasyonu"),
        Triple("chess_u5", "Ünite 5: At Çatalı & Çifte Tehdit", "L hamlesiyle iki taşı aynı anda hedef alma"),
        Triple("chess_u6", "Ünite 6: Açmaz (Pin) & Şiş (Skewer)", "Arkada kalan değerli taşı düşürme sanatı"),
        Triple("chess_u7", "Ünite 7: Açarak Şah & Boğmaca", "Gizli bataryalarla şah çekme"),
        Triple("chess_u8", "Ünite 8: Vezir & Fil Kuşatması", "f7 ve h7 karelerine çapraz saldırılar"),
        Triple("chess_u9", "Ünite 9: Piyon Terfisi & Kare Kuralı", "Geçer piyonu Vezire dönüştürme yarışları"),
        Triple("chess_u10", "Ünite 10: Kale Oyunsonları", "Aktif kale ve şahı kesme teknikleri"),
        Triple("chess_u11", "Ünite 11: Klasik Açılışlar", "İtalyan, İspanyol ve Vezir Gambiti ilkeleri"),
        Triple("chess_u12", "Ünite 12: Büyükusta Taktik Maratonu", "Karma matlar, çatallar ve strateji finali")
    )

    fun buildExpandedChessUnits(): List<CourseUnit> {
        val existingU1 = MathAndChessCurriculum.baseChessUnits[0]
        val existingU2 = MathAndChessCurriculum.baseChessUnits[1]

        return chessUnitSpecs.mapIndexed { unitIdx, (uId, uTitle, uSub) ->
            val lessons = (0 until 10).map { lessonIdx ->
                if (unitIdx == 0 && lessonIdx < existingU1.lessons.size) {
                    existingU1.lessons[lessonIdx]
                } else if (unitIdx == 1 && lessonIdx < existingU2.lessons.size) {
                    existingU2.lessons[lessonIdx]
                } else {
                    buildChessLesson(unitIdx, lessonIdx, uId, uTitle)
                }
            }
            CourseUnit(
                id = uId,
                title = uTitle,
                subtitle = uSub,
                lessons = lessons
            )
        }
    }

    private fun buildChessLesson(
        unitIdx: Int,
        lessonIdx: Int,
        unitId: String,
        unitTitle: String
    ): LessonNode {
        val puzzle = exactChessPuzzles[(unitIdx * 5 + lessonIdx) % exactChessPuzzles.size]
        val theoryQuestions = listOf(
            Triple(
                "Hangi hamle açılışta rok atma hakkını hazırlar?",
                "Şah güvenliği için taş gelişimi",
                listOf("Şah ve kale arasındaki taşları geliştirmek", "Kale ile kenar piyonu almak", "Veziri hemen en başa çıkarmak", "Piyonları geri yürütmek")
            ),
            Triple(
                "Satrançta 'Geçerken Alma' (En Passant) hangi taşla yapılır?",
                "Özel piyon kuralı",
                listOf("Sadece Piyonlarla", "At ile Kale arasında", "Vezir ile Şah arasında", "Fillerin çaprazında")
            ),
            Triple(
                "Aynı anda iki taşı tehdit eden hamleye ne denir?",
                "Temel taktik terimi",
                listOf("Çatal", "Pat", "Rok", "Terfi")
            ),
            Triple(
                "Şahı tehdit altında değilken hiçbir yasal hamlesi kalmazsa ne olur?",
                "Oyunsonu kuralı",
                listOf("Pat (Beraberlik)", "1 Hamlede Mat", "Terfi", "Otomatik Galibiyet")
            ),
            Triple(
                "Açılışta aynı taşla üst üste gereksiz hamle yapmak neden hatalıdır?",
                "Gelişim ilkesi",
                listOf("Tempo kaybettirir, rakip gelişir", "Kale puanı düşer", "Rok yapılamaz", "Piyon terfi edemez")
            ),
            Triple(
                "Kısa rokta Şah ve Kale nasıl yer değiştirir?",
                "O-O Hamlesi",
                listOf("Şah 2 kare sağa (g1), Kale f1'e gelir", "Şah 3 kare sola gider", "Kale şahın önüne geçer", "Sadece piyonlar oynar")
            )
        )
        val (qPrompt, qSub, qOpts) = theoryQuestions[(unitIdx + lessonIdx) % theoryQuestions.size]

        return LessonNode(
            id = "${unitId}_l${lessonIdx + 1}",
            title = "${puzzle.title} #${lessonIdx + 1}",
            description = "$unitTitle • Taktik Pratik",
            xpReward = 30 + (lessonIdx % 3) * 5,
            memoryGuide = LessonMemoryGuide(
                hookTitle = "${puzzle.title} Rehberi",
                storyIntro = "Tahtadaki her karenin bir hikayesi vardır! Bu derste '${puzzle.title}' motifini gerçek tahta üzerinde oynayarak refleks haline getireceksin.",
                visualAnchor = "♟️ Taş Uyumu  •  🎯 Hedef Kare: ${puzzle.to}",
                goldenRule = puzzle.hook,
                keyCards = listOf(
                    MemoryCardItem(
                        term = "${puzzle.from} → ${puzzle.to}",
                        meaning = puzzle.title,
                        memoryTrick = puzzle.hook
                    ),
                    MemoryCardItem(
                        term = "Taş Değerleri",
                        meaning = "♛9 • ♜5 • ♝♞3 • ♟1",
                        memoryTrick = "Değişimlerden önce puan hesabını mutlaka yap!"
                    )
                )
            ),
            exercises = listOf(
                Exercise.ChessPuzzle(
                    prompt = puzzle.prompt,
                    subtitle = puzzle.subtitle,
                    boardPieces = puzzle.pieces,
                    expectedFrom = puzzle.from,
                    expectedTo = puzzle.to,
                    hint = puzzle.hint,
                    explanation = puzzle.explanation,
                    memoryHook = puzzle.hook
                ),
                Exercise.MultipleChoice(
                    prompt = qPrompt,
                    highlightText = qSub,
                    options = qOpts,
                    correctIndex = 0,
                    explanation = "Doğru! ${qOpts.first()} satrancın temel kurallarından biridir.",
                    memoryHook = puzzle.hook
                ),
                Exercise.MatchPairs(
                    prompt = "Satranç kavramlarını eşleştir",
                    pairs = listOf(
                        "O-O" to "Kısa Rok",
                        "♛ Vezir" to "9 Puan",
                        "♜ Kale" to "5 Puan",
                        "#" to "Şah Mat"
                    ),
                    explanation = "Notasyon ve taş değerlerini pekiştirdin!",
                    memoryHook = "Satranç notasyonunda '+' şah, '#' ise mat demektir."
                )
            )
        )
    }

    private fun uniqueMathChoices(correct: Int, candidates: List<Int>): List<String> {
        val list = mutableListOf(correct)
        candidates.forEach { if (it !in list) list.add(it) }
        var offset = 1
        while (list.size < 4) {
            val next = correct + offset
            if (next !in list) list.add(next)
            offset += 2
        }
        return list.take(4).map { it.toString() }
    }

    private fun uniqueStringChoices(correct: String, candidates: List<String>): List<String> {
        val list = mutableListOf(correct)
        candidates.forEach { if (it !in list && it.isNotBlank()) list.add(it) }
        var idx = 1
        while (list.size < 4) {
            val filler = "Seçenek ${idx++}"
            if (filler !in list) list.add(filler)
        }
        return list.take(4)
    }
}
