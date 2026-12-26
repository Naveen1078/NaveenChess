package com.naveen.chessgame.model

enum class PieceColor {
    WHITE,
    BLACK;

    fun opposite(): PieceColor = if (this == WHITE) BLACK else WHITE

    val displayName: String
        get() = if (this == WHITE) "White" else "Black"
}

enum class PieceType(val value: Int, val symbol: String) {
    PAWN(1, ""),
    KNIGHT(3, "N"),
    BISHOP(3, "B"),
    ROOK(5, "R"),
    QUEEN(9, "Q"),
    KING(0, "K");

    companion object {
        val promotionOptions: List<PieceType> = listOf(QUEEN, ROOK, BISHOP, KNIGHT)
    }
}

data class ChessPiece(
    val type: PieceType,
    val color: PieceColor
) {
    val unicodeSymbol: String
        get() = when (color) {
            PieceColor.WHITE -> when (type) {
                PieceType.KING -> "♔"
                PieceType.QUEEN -> "♕"
                PieceType.ROOK -> "♖"
                PieceType.BISHOP -> "♗"
                PieceType.KNIGHT -> "♘"
                PieceType.PAWN -> "♙"
            }
            PieceColor.BLACK -> when (type) {
                PieceType.KING -> "♚"
                PieceType.QUEEN -> "♛"
                PieceType.ROOK -> "♜"
                PieceType.BISHOP -> "♝"
                PieceType.KNIGHT -> "♞"
                PieceType.PAWN -> "♟"
            }
        }
}

/**
 * Board coordinate where:
 * - row 0 is rank 8 (Black's back rank)
 * - row 7 is rank 1 (White's back rank)
 * - col 0 is file 'a'
 * - col 7 is file 'h'
 */
data class Square(val row: Int, val col: Int) {
    fun isValid(): Boolean = row in 0..7 && col in 0..7

    fun toAlgebraic(): String {
        val file = ('a' + col)
        val rank = 8 - row
        return "$file$rank"
    }

    companion object {
        fun fromAlgebraic(notation: String): Square {
            require(notation.length == 2) { "Invalid square notation: $notation" }
            val col = notation[0].lowercaseChar() - 'a'
            val row = 8 - notation[1].digitToInt()
            return Square(row, col).also {
                require(it.isValid()) { "Square out of bounds: $notation" }
            }
        }
    }
}
