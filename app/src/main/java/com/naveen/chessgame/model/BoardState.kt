package com.naveen.chessgame.model

data class CastlingRights(
    val whiteKingside: Boolean = true,
    val whiteQueenside: Boolean = true,
    val blackKingside: Boolean = true,
    val blackQueenside: Boolean = true
)

enum class GameStatus {
    IN_PROGRESS,
    CHECK,
    CHECKMATE,
    STALEMATE
}

data class BoardState(
    val squares: List<List<ChessPiece?>>,
    val turn: PieceColor = PieceColor.WHITE,
    val castlingRights: CastlingRights = CastlingRights(),
    val enPassantTarget: Square? = null,
    val halfMoveClock: Int = 0,
    val fullMoveNumber: Int = 1,
    val lastMove: Move? = null,
    val capturedByWhite: List<ChessPiece> = emptyList(),
    val capturedByBlack: List<ChessPiece> = emptyList()
) {
    fun pieceAt(square: Square): ChessPiece? {
        if (!square.isValid()) return null
        return squares[square.row][square.col]
    }

    fun withPiece(square: Square, piece: ChessPiece?): BoardState {
        val newBoard = squares.mapIndexed { r, rowList ->
            if (r == square.row) {
                rowList.mapIndexed { c, existing ->
                    if (c == square.col) piece else existing
                }
            } else {
                rowList
            }
        }
        return copy(squares = newBoard)
    }

    companion object {
        fun empty(
            turn: PieceColor = PieceColor.WHITE,
            castlingRights: CastlingRights = CastlingRights(false, false, false, false)
        ): BoardState {
            val emptyGrid = List(8) { List<ChessPiece?>(8) { null } }
            return BoardState(
                squares = emptyGrid,
                turn = turn,
                castlingRights = castlingRights
            )
        }

        fun initial(): BoardState {
            val backRank = listOf(
                PieceType.ROOK,
                PieceType.KNIGHT,
                PieceType.BISHOP,
                PieceType.QUEEN,
                PieceType.KING,
                PieceType.BISHOP,
                PieceType.KNIGHT,
                PieceType.ROOK
            )

            val grid = List(8) { row ->
                List(8) { col ->
                    when (row) {
                        0 -> ChessPiece(backRank[col], PieceColor.BLACK)
                        1 -> ChessPiece(PieceType.PAWN, PieceColor.BLACK)
                        6 -> ChessPiece(PieceType.PAWN, PieceColor.WHITE)
                        7 -> ChessPiece(backRank[col], PieceColor.WHITE)
                        else -> null
                    }
                }
            }

            return BoardState(
                squares = grid,
                turn = PieceColor.WHITE,
                castlingRights = CastlingRights()
            )
        }
    }
}
