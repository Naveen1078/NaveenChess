package com.naveen.chessgame.model

data class Move(
    val from: Square,
    val to: Square,
    val piece: ChessPiece,
    val capturedPiece: ChessPiece? = null,
    val isEnPassant: Boolean = false,
    val isCastleKingside: Boolean = false,
    val isCastleQueenside: Boolean = false,
    val promotion: PieceType? = null
) {
    val isCapture: Boolean
        get() = capturedPiece != null

    fun toReadableNotation(): String {
        if (isCastleKingside) return "O-O"
        if (isCastleQueenside) return "O-O-O"
        val captureMark = if (isCapture) "x" else "→"
        val promoMark = if (promotion != null) "=${promotion.symbol}" else ""
        return "${piece.type.symbol}${from.toAlgebraic()}$captureMark${to.toAlgebraic()}$promoMark"
    }
}
