package com.naveen.chessgame.engine

import com.naveen.chessgame.model.BoardState
import com.naveen.chessgame.model.GameStatus
import com.naveen.chessgame.model.Move
import com.naveen.chessgame.model.PieceColor
import com.naveen.chessgame.model.PieceType
import kotlin.math.max
import kotlin.math.min
import kotlin.random.Random

enum class AiDifficulty(val displayName: String, val depth: Int) {
    EASY("Easy", 1),
    MEDIUM("Medium", 2),
    HARD("Hard", 3)
}

/**
 * Pure Kotlin offline chess AI using Minimax with Alpha-Beta pruning,
 * move ordering (MVV-LVA + promotions), and positional piece-square tables.
 */
object ChessAI {

    private const val MATE_SCORE = 100_000
    private const val INF = 1_000_000

    private val PAWN_TABLE = intArrayOf(
        0,  0,  0,  0,  0,  0,  0,  0,
        50, 50, 50, 50, 50, 50, 50, 50,
        10, 10, 20, 30, 30, 20, 10, 10,
        5,  5, 10, 27, 27, 10,  5,  5,
        0,  0,  0, 24, 24,  0,  0,  0,
        5, -5,-10,  0,  0,-10, -5,  5,
        5, 10, 10,-20,-20, 10, 10,  5,
        0,  0,  0,  0,  0,  0,  0,  0
    )

    private val KNIGHT_TABLE = intArrayOf(
        -50,-40,-30,-30,-30,-30,-40,-50,
        -40,-20,  0,  0,  0,  0,-20,-40,
        -30,  0, 10, 15, 15, 10,  0,-30,
        -30,  5, 15, 20, 20, 15,  5,-30,
        -30,  0, 15, 20, 20, 15,  0,-30,
        -30,  5, 10, 15, 15, 10,  5,-30,
        -40,-20,  0,  5,  5,  0,-20,-40,
        -50,-40,-30,-30,-30,-30,-40,-50
    )

    private val BISHOP_TABLE = intArrayOf(
        -20,-10,-10,-10,-10,-10,-10,-20,
        -10,  0,  0,  0,  0,  0,  0,-10,
        -10,  0,  5, 10, 10,  5,  0,-10,
        -10,  5,  5, 10, 10,  5,  5,-10,
        -10,  0, 10, 10, 10, 10,  0,-10,
        -10, 10, 10, 10, 10, 10, 10,-10,
        -10,  5,  0,  0,  0,  0,  5,-10,
        -20,-10,-10,-10,-10,-10,-10,-20
    )

    private val ROOK_TABLE = intArrayOf(
        0,  0,  0,  0,  0,  0,  0,  0,
        5, 10, 10, 10, 10, 10, 10,  5,
        -5,  0,  0,  0,  0,  0,  0, -5,
        -5,  0,  0,  0,  0,  0,  0, -5,
        -5,  0,  0,  0,  0,  0,  0, -5,
        -5,  0,  0,  0,  0,  0,  0, -5,
        -5,  0,  0,  0,  0,  0,  0, -5,
        0,  0,  0,  5,  5,  0,  0,  0
    )

    private val QUEEN_TABLE = intArrayOf(
        -20,-10,-10, -5, -5,-10,-10,-20,
        -10,  0,  0,  0,  0,  0,  0,-10,
        -10,  0,  5,  5,  5,  5,  0,-10,
        -5,  0,  5,  5,  5,  5,  0, -5,
        0,  0,  5,  5,  5,  5,  0, -5,
        -10,  5,  5,  5,  5,  5,  0,-10,
        -10,  0,  5,  0,  0,  0,  0,-10,
        -20,-10,-10, -5, -5,-10,-10,-20
    )

    private val KING_TABLE = intArrayOf(
        -30,-40,-40,-50,-50,-40,-40,-30,
        -30,-40,-40,-50,-50,-40,-40,-30,
        -30,-40,-40,-50,-50,-40,-40,-30,
        -30,-40,-40,-50,-50,-40,-40,-30,
        -20,-30,-30,-40,-40,-30,-30,-20,
        -10,-20,-20,-20,-20,-20,-20,-10,
        20, 20,  0,  0,  0,  0, 20, 20,
        20, 30, 10,  0,  0, 10, 30, 20
    )

    private fun pieceValue(type: PieceType): Int = when (type) {
        PieceType.PAWN -> 100
        PieceType.KNIGHT -> 320
        PieceType.BISHOP -> 330
        PieceType.ROOK -> 500
        PieceType.QUEEN -> 900
        PieceType.KING -> 20_000
    }

    private fun pieceSquareBonus(type: PieceType, color: PieceColor, row: Int, col: Int): Int {
        // Tables are oriented from White's perspective (row 0 = rank 8, row 7 = rank 1)
        val tableRow = if (color == PieceColor.WHITE) row else 7 - row
        val idx = tableRow * 8 + col
        return when (type) {
            PieceType.PAWN -> PAWN_TABLE[idx]
            PieceType.KNIGHT -> KNIGHT_TABLE[idx]
            PieceType.BISHOP -> BISHOP_TABLE[idx]
            PieceType.ROOK -> ROOK_TABLE[idx]
            PieceType.QUEEN -> QUEEN_TABLE[idx]
            PieceType.KING -> KING_TABLE[idx]
        }
    }

    /**
     * Selects the best move for the side to move in [state] at the given [difficulty].
     * Returns null if there are no legal moves (checkmate or stalemate).
     */
    fun chooseBestMove(
        state: BoardState,
        difficulty: AiDifficulty,
        random: Random = Random.Default
    ): Move? {
        val legalMoves = ChessRules.generateAllLegalMoves(state, state.turn)
        if (legalMoves.isEmpty()) return null

        val orderedMoves = orderMoves(legalMoves)
        val maximizing = state.turn == PieceColor.WHITE

        val scoredMoves = orderedMoves.map { move ->
            val nextState = ChessRules.applyMove(state, move)
            val score = minimax(
                state = nextState,
                depth = difficulty.depth - 1,
                alpha = -INF,
                beta = INF,
                maximizingWhite = !maximizing
            )
            move to score
        }

        // Add subtle variety so games don't always play identically
        return when (difficulty) {
            AiDifficulty.EASY -> {
                val sorted = if (maximizing) {
                    scoredMoves.sortedByDescending { it.second }
                } else {
                    scoredMoves.sortedBy { it.second }
                }
                // If mate in 1 exists, still play it; otherwise pick from top 4 moves
                val topScore = sorted.first().second
                if (kotlin.math.abs(topScore) > MATE_SCORE - 10) {
                    sorted.first().first
                } else {
                    val pool = sorted.take(min(4, sorted.size))
                    pool[random.nextInt(pool.size)].first
                }
            }
            AiDifficulty.MEDIUM, AiDifficulty.HARD -> {
                val bestScore = if (maximizing) {
                    scoredMoves.maxOf { it.second }
                } else {
                    scoredMoves.minOf { it.second }
                }
                val bestMoves = scoredMoves.filter { it.second == bestScore }.map { it.first }
                bestMoves[random.nextInt(bestMoves.size)]
            }
        }
    }

    private fun minimax(
        state: BoardState,
        depth: Int,
        alpha: Int,
        beta: Int,
        maximizingWhite: Boolean
    ): Int {
        val legalMoves = ChessRules.generateAllLegalMoves(state, state.turn)
        if (legalMoves.isEmpty()) {
            return if (ChessRules.isInCheck(state, state.turn)) {
                // Checkmate: side to move loses; add depth so faster mates score higher
                if (state.turn == PieceColor.WHITE) -(MATE_SCORE + depth) else (MATE_SCORE + depth)
            } else {
                // Stalemate: draw
                0
            }
        }

        if (depth <= 0) {
            return evaluateBoard(state)
        }

        val orderedMoves = orderMoves(legalMoves)
        var a = alpha
        var b = beta

        if (maximizingWhite) {
            var maxEval = -INF
            for (move in orderedMoves) {
                val next = ChessRules.applyMove(state, move)
                val eval = minimax(next, depth - 1, a, b, maximizingWhite = false)
                maxEval = max(maxEval, eval)
                a = max(a, eval)
                if (b <= a) break
            }
            return maxEval
        } else {
            var minEval = INF
            for (move in orderedMoves) {
                val next = ChessRules.applyMove(state, move)
                val eval = minimax(next, depth - 1, a, b, maximizingWhite = true)
                minEval = min(minEval, eval)
                b = min(b, eval)
                if (b <= a) break
            }
            return minEval
        }
    }

    private fun orderMoves(moves: List<Move>): List<Move> {
        return moves.sortedByDescending { move ->
            var score = 0
            if (move.capturedPiece != null) {
                // MVV-LVA: prioritize capturing high-value pieces with low-value pieces
                score += 10 * pieceValue(move.capturedPiece.type) - pieceValue(move.piece.type)
            }
            if (move.promotion != null) {
                score += pieceValue(move.promotion)
            }
            if (move.isCastleKingside || move.isCastleQueenside) {
                score += 60
            }
            score
        }
    }

    /**
     * Static evaluation from White's perspective (positive = White advantage, negative = Black advantage).
     */
    fun evaluateBoard(state: BoardState): Int {
        var score = 0
        for (row in 0..7) {
            for (col in 0..7) {
                val piece = state.squares[row][col] ?: continue
                val value = pieceValue(piece.type) + pieceSquareBonus(piece.type, piece.color, row, col)
                score += if (piece.color == PieceColor.WHITE) value else -value
            }
        }
        return score
    }
}
