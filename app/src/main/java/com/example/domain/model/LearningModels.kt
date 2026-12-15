package com.example.domain.model

enum class TrackCategory(val labelTr: String) {
    LANGUAGE("Dünya Dilleri"),
    MATHEMATICS("Matematik"),
    CHESS("Satranç")
}

enum class TrackColorToken {
    EMERALD,
    COBALT,
    TANGERINE,
    PLUM,
    TEAL,
    GOLD
}

enum class ChessColor { WHITE, BLACK }

enum class ChessPieceType(val whiteSymbol: String, val blackSymbol: String, val nameTr: String) {
    KING("♔", "♚", "Şah"),
    QUEEN("♕", "♛", "Vezir"),
    ROOK("♖", "♜", "Kale"),
    BISHOP("♗", "♝", "Fil"),
    KNIGHT("♘", "♞", "At"),
    PAWN("♙", "♟", "Piyon");

    fun symbol(color: ChessColor): String = if (color == ChessColor.WHITE) whiteSymbol else blackSymbol
}

data class ChessPiece(
    val type: ChessPieceType,
    val color: ChessColor
)

data class LearningTrack(
    val id: String,
    val title: String,
    val nativeTitle: String,
    val emoji: String,
    val category: TrackCategory,
    val colorToken: TrackColorToken,
    val ttsLocaleTag: String? = null,
    val units: List<CourseUnit>,
    val isCustom: Boolean = false
)

data class CourseUnit(
    val id: String,
    val title: String,
    val subtitle: String,
    val lessons: List<LessonNode>
)

data class MemoryCardItem(
    val term: String,
    val meaning: String,
    val memoryTrick: String,
    val speakText: String? = null
)

data class LessonMemoryGuide(
    val hookTitle: String,
    val storyIntro: String,
    val visualAnchor: String,
    val goldenRule: String,
    val keyCards: List<MemoryCardItem>
)

data class LessonNode(
    val id: String,
    val title: String,
    val description: String,
    val xpReward: Int = 25,
    val memoryGuide: LessonMemoryGuide? = null,
    val exercises: List<Exercise>
)

sealed interface Exercise {
    val prompt: String
    val explanation: String
    val memoryHook: String

    data class MultipleChoice(
        override val prompt: String,
        val highlightText: String,
        val speakText: String? = null,
        val options: List<String>,
        val correctIndex: Int,
        override val explanation: String,
        override val memoryHook: String = ""
    ) : Exercise

    data class WordOrder(
        override val prompt: String,
        val sourceSentence: String,
        val speakText: String? = null,
        val wordBank: List<String>,
        val correctWords: List<String>,
        override val explanation: String,
        override val memoryHook: String = ""
    ) : Exercise

    data class MatchPairs(
        override val prompt: String,
        val pairs: List<Pair<String, String>>,
        override val explanation: String,
        override val memoryHook: String = ""
    ) : Exercise

    data class MathInput(
        override val prompt: String,
        val equationDisplay: String,
        val hint: String,
        val correctAnswer: String,
        val quickChoices: List<String>,
        override val explanation: String,
        override val memoryHook: String = ""
    ) : Exercise

    data class ChessPuzzle(
        override val prompt: String,
        val subtitle: String,
        val boardPieces: Map<String, ChessPiece>,
        val expectedFrom: String,
        val expectedTo: String,
        val playerTurn: ChessColor = ChessColor.WHITE,
        val hint: String,
        override val explanation: String,
        override val memoryHook: String = ""
    ) : Exercise
}
