package com.naveen.chessgame

import com.naveen.chessgame.engine.AiDifficulty
import com.naveen.chessgame.engine.ChessAI
import com.naveen.chessgame.engine.ChessRules
import com.naveen.chessgame.model.BoardState
import com.naveen.chessgame.model.ChessPiece
import com.naveen.chessgame.model.GameStatus
import com.naveen.chessgame.model.PieceColor
import com.naveen.chessgame.model.PieceType
import com.naveen.chessgame.model.Square
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class ChessAiTest {

    @Test
    fun chooseBestMove_returnsLegalMoveFromInitialPosition() {
        val board = BoardState.initial()
        val legalMoves = ChessRules.generateAllLegalMoves(board, PieceColor.WHITE)
        val move = ChessAI.chooseBestMove(board, AiDifficulty.EASY, Random(42))
        assertNotNull(move)
        assertTrue(legalMoves.contains(move))
    }

    @Test
    fun chooseBestMove_capturesHangingQueen() {
        // Black rook on e8 can capture undefended White queen on e4
        val board = BoardState.empty(turn = PieceColor.BLACK)
            .withPiece(Square.fromAlgebraic("a8"), ChessPiece(PieceType.KING, PieceColor.BLACK))
            .withPiece(Square.fromAlgebraic("e8"), ChessPiece(PieceType.ROOK, PieceColor.BLACK))
            .withPiece(Square.fromAlgebraic("e4"), ChessPiece(PieceType.QUEEN, PieceColor.WHITE))
            .withPiece(Square.fromAlgebraic("h1"), ChessPiece(PieceType.KING, PieceColor.WHITE))

        val move = ChessAI.chooseBestMove(board, AiDifficulty.MEDIUM, Random(1))
        assertNotNull(move)
        assertEquals(Square.fromAlgebraic("e8"), move!!.from)
        assertEquals(Square.fromAlgebraic("e4"), move.to)
    }

    @Test
    fun chooseBestMove_findsMateInOne() {
        // Back-rank mate in 1: White rook on a1 can move to a8 for checkmate
        val board = BoardState.empty(turn = PieceColor.WHITE)
            .withPiece(Square.fromAlgebraic("g8"), ChessPiece(PieceType.KING, PieceColor.BLACK))
            .withPiece(Square.fromAlgebraic("f7"), ChessPiece(PieceType.PAWN, PieceColor.BLACK))
            .withPiece(Square.fromAlgebraic("g7"), ChessPiece(PieceType.PAWN, PieceColor.BLACK))
            .withPiece(Square.fromAlgebraic("h7"), ChessPiece(PieceType.PAWN, PieceColor.BLACK))
            .withPiece(Square.fromAlgebraic("a1"), ChessPiece(PieceType.ROOK, PieceColor.WHITE))
            .withPiece(Square.fromAlgebraic("e1"), ChessPiece(PieceType.KING, PieceColor.WHITE))

        val move = ChessAI.chooseBestMove(board, AiDifficulty.MEDIUM, Random(7))
        assertNotNull(move)
        val after = ChessRules.applyMove(board, move!!)
        assertEquals(GameStatus.CHECKMATE, ChessRules.evaluateStatus(after))
    }

    @Test
    fun chooseBestMove_returnsNullOnStalemate() {
        val board = BoardState.empty(turn = PieceColor.BLACK)
            .withPiece(Square.fromAlgebraic("h8"), ChessPiece(PieceType.KING, PieceColor.BLACK))
            .withPiece(Square.fromAlgebraic("g6"), ChessPiece(PieceType.QUEEN, PieceColor.WHITE))
            .withPiece(Square.fromAlgebraic("f7"), ChessPiece(PieceType.KING, PieceColor.WHITE))

        assertNull(ChessAI.chooseBestMove(board, AiDifficulty.HARD))
    }
}
