package com.naveen.chessgame

import com.naveen.chessgame.engine.ChessRules
import com.naveen.chessgame.model.BoardState
import com.naveen.chessgame.model.CastlingRights
import com.naveen.chessgame.model.ChessPiece
import com.naveen.chessgame.model.GameStatus
import com.naveen.chessgame.model.PieceColor
import com.naveen.chessgame.model.PieceType
import com.naveen.chessgame.model.Square
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ChessRulesTest {

    private fun playMove(state: BoardState, fromAlg: String, toAlg: String, promo: PieceType? = null): BoardState {
        val from = Square.fromAlgebraic(fromAlg)
        val to = Square.fromAlgebraic(toAlg)
        val move = ChessRules.generateLegalMoves(state, from)
            .firstOrNull { it.to == to && it.promotion == promo }
            ?: error("Illegal move $fromAlg -> $toAlg (promo=$promo)")
        return ChessRules.applyMove(state, move)
    }

    @Test
    fun initialPosition_hasTwentyLegalMovesForWhite() {
        val board = BoardState.initial()
        val moves = ChessRules.generateAllLegalMoves(board, PieceColor.WHITE)
        assertEquals(20, moves.size)
        assertEquals(GameStatus.IN_PROGRESS, ChessRules.evaluateStatus(board))
    }

    @Test
    fun basicMoves_pawnAndKnightMoveCorrectly() {
        var board = BoardState.initial()

        val e2Moves = ChessRules.generateLegalMoves(board, Square.fromAlgebraic("e2"))
            .map { it.to.toAlgebraic() }
            .toSet()
        assertEquals(setOf("e3", "e4"), e2Moves)

        val g1Moves = ChessRules.generateLegalMoves(board, Square.fromAlgebraic("g1"))
            .map { it.to.toAlgebraic() }
            .toSet()
        assertEquals(setOf("f3", "h3"), g1Moves)

        board = playMove(board, "e2", "e4")
        assertEquals(PieceColor.BLACK, board.turn)
        assertNull(board.pieceAt(Square.fromAlgebraic("e2")))
        assertEquals(ChessPiece(PieceType.PAWN, PieceColor.WHITE), board.pieceAt(Square.fromAlgebraic("e4")))
        assertEquals(Square.fromAlgebraic("e3"), board.enPassantTarget)
    }

    @Test
    fun check_isDetectedAndPinnedPieceCannotExposeKing() {
        // White king on e1, White rook on e2, Black rook on e8 -> White rook is pinned vertically
        val board = BoardState.empty(turn = PieceColor.WHITE)
            .withPiece(Square.fromAlgebraic("e1"), ChessPiece(PieceType.KING, PieceColor.WHITE))
            .withPiece(Square.fromAlgebraic("e2"), ChessPiece(PieceType.ROOK, PieceColor.WHITE))
            .withPiece(Square.fromAlgebraic("e8"), ChessPiece(PieceType.ROOK, PieceColor.BLACK))
            .withPiece(Square.fromAlgebraic("a8"), ChessPiece(PieceType.KING, PieceColor.BLACK))

        assertFalse(ChessRules.isInCheck(board, PieceColor.WHITE))

        val rookDestinations = ChessRules.generateLegalMoves(board, Square.fromAlgebraic("e2"))
            .map { it.to.toAlgebraic() }
            .toSet()
        // Can only move along the e-file, not horizontally
        assertFalse(rookDestinations.contains("d2"))
        assertFalse(rookDestinations.contains("f2"))
        assertTrue(rookDestinations.contains("e3"))
        assertTrue(rookDestinations.contains("e8"))

        // If white rook is removed, king is in check
        val checkedBoard = board.withPiece(Square.fromAlgebraic("e2"), null)
        assertTrue(ChessRules.isInCheck(checkedBoard, PieceColor.WHITE))
        assertEquals(GameStatus.CHECK, ChessRules.evaluateStatus(checkedBoard))
    }

    @Test
    fun checkmate_foolsMateDetected() {
        var board = BoardState.initial()
        board = playMove(board, "f2", "f3")
        board = playMove(board, "e7", "e5")
        board = playMove(board, "g2", "g4")
        board = playMove(board, "d8", "h4")

        assertTrue(ChessRules.isInCheck(board, PieceColor.WHITE))
        assertEquals(GameStatus.CHECKMATE, ChessRules.evaluateStatus(board))
        assertTrue(ChessRules.generateAllLegalMoves(board).isEmpty())
    }

    @Test
    fun checkmate_scholarsMateDetected() {
        var board = BoardState.initial()
        board = playMove(board, "e2", "e4")
        board = playMove(board, "e7", "e5")
        board = playMove(board, "d1", "h5")
        board = playMove(board, "b8", "c6")
        board = playMove(board, "f1", "c4")
        board = playMove(board, "g8", "f6")
        board = playMove(board, "h5", "f7")

        assertEquals(GameStatus.CHECKMATE, ChessRules.evaluateStatus(board))
    }

    @Test
    fun stalemate_isDetected() {
        // Black king trapped on h8 by White queen on g6 and White king on f7
        val board = BoardState.empty(turn = PieceColor.BLACK)
            .withPiece(Square.fromAlgebraic("h8"), ChessPiece(PieceType.KING, PieceColor.BLACK))
            .withPiece(Square.fromAlgebraic("g6"), ChessPiece(PieceType.QUEEN, PieceColor.WHITE))
            .withPiece(Square.fromAlgebraic("f7"), ChessPiece(PieceType.KING, PieceColor.WHITE))

        assertFalse(ChessRules.isInCheck(board, PieceColor.BLACK))
        assertEquals(GameStatus.STALEMATE, ChessRules.evaluateStatus(board))
    }

    @Test
    fun castling_kingsideAndQueensideWorkWhenLegal() {
        val board = BoardState.empty(
            turn = PieceColor.WHITE,
            castlingRights = CastlingRights(whiteKingside = true, whiteQueenside = true, blackKingside = false, blackQueenside = false)
        )
            .withPiece(Square.fromAlgebraic("e1"), ChessPiece(PieceType.KING, PieceColor.WHITE))
            .withPiece(Square.fromAlgebraic("h1"), ChessPiece(PieceType.ROOK, PieceColor.WHITE))
            .withPiece(Square.fromAlgebraic("a1"), ChessPiece(PieceType.ROOK, PieceColor.WHITE))
            .withPiece(Square.fromAlgebraic("e8"), ChessPiece(PieceType.KING, PieceColor.BLACK))

        val kingMoves = ChessRules.generateLegalMoves(board, Square.fromAlgebraic("e1"))
        val kingsideCastle = kingMoves.firstOrNull { it.isCastleKingside }
        val queensideCastle = kingMoves.firstOrNull { it.isCastleQueenside }

        assertNotNull(kingsideCastle)
        assertNotNull(queensideCastle)

        // Apply kingside castle
        val afterKs = ChessRules.applyMove(board, kingsideCastle!!)
        assertEquals(ChessPiece(PieceType.KING, PieceColor.WHITE), afterKs.pieceAt(Square.fromAlgebraic("g1")))
        assertEquals(ChessPiece(PieceType.ROOK, PieceColor.WHITE), afterKs.pieceAt(Square.fromAlgebraic("f1")))
        assertNull(afterKs.pieceAt(Square.fromAlgebraic("e1")))
        assertNull(afterKs.pieceAt(Square.fromAlgebraic("h1")))
        assertFalse(afterKs.castlingRights.whiteKingside)
        assertFalse(afterKs.castlingRights.whiteQueenside)

        // Apply queenside castle
        val afterQs = ChessRules.applyMove(board, queensideCastle!!)
        assertEquals(ChessPiece(PieceType.KING, PieceColor.WHITE), afterQs.pieceAt(Square.fromAlgebraic("c1")))
        assertEquals(ChessPiece(PieceType.ROOK, PieceColor.WHITE), afterQs.pieceAt(Square.fromAlgebraic("d1")))
        assertNull(afterQs.pieceAt(Square.fromAlgebraic("e1")))
        assertNull(afterQs.pieceAt(Square.fromAlgebraic("a1")))
    }

    @Test
    fun castling_isBlockedWhenPassingThroughAttackedSquare() {
        val board = BoardState.empty(
            turn = PieceColor.WHITE,
            castlingRights = CastlingRights(whiteKingside = true, whiteQueenside = false, blackKingside = false, blackQueenside = false)
        )
            .withPiece(Square.fromAlgebraic("e1"), ChessPiece(PieceType.KING, PieceColor.WHITE))
            .withPiece(Square.fromAlgebraic("h1"), ChessPiece(PieceType.ROOK, PieceColor.WHITE))
            .withPiece(Square.fromAlgebraic("f8"), ChessPiece(PieceType.ROOK, PieceColor.BLACK))
            .withPiece(Square.fromAlgebraic("a8"), ChessPiece(PieceType.KING, PieceColor.BLACK))

        val kingMoves = ChessRules.generateLegalMoves(board, Square.fromAlgebraic("e1"))
        assertFalse(kingMoves.any { it.isCastleKingside })
    }

    @Test
    fun enPassant_capturesAdjacentPawnCorrectly() {
        var board = BoardState.initial()
        board = playMove(board, "e2", "e4")
        board = playMove(board, "a7", "a6")
        board = playMove(board, "e4", "e5")
        board = playMove(board, "d7", "d5")

        val enPassantMove = ChessRules.generateLegalMoves(board, Square.fromAlgebraic("e5"))
            .firstOrNull { it.to == Square.fromAlgebraic("d6") && it.isEnPassant }
        assertNotNull(enPassantMove)

        val afterEp = ChessRules.applyMove(board, enPassantMove!!)
        assertEquals(ChessPiece(PieceType.PAWN, PieceColor.WHITE), afterEp.pieceAt(Square.fromAlgebraic("d6")))
        assertNull(afterEp.pieceAt(Square.fromAlgebraic("d5")))
        assertEquals(1, afterEp.capturedByWhite.size)
    }

    @Test
    fun pawnPromotion_promotesToSelectedPiece() {
        val board = BoardState.empty(turn = PieceColor.WHITE)
            .withPiece(Square.fromAlgebraic("a7"), ChessPiece(PieceType.PAWN, PieceColor.WHITE))
            .withPiece(Square.fromAlgebraic("e1"), ChessPiece(PieceType.KING, PieceColor.WHITE))
            .withPiece(Square.fromAlgebraic("h8"), ChessPiece(PieceType.KING, PieceColor.BLACK))

        val promoMoves = ChessRules.generateLegalMoves(board, Square.fromAlgebraic("a7"))
            .filter { it.to == Square.fromAlgebraic("a8") }
        assertEquals(4, promoMoves.size)

        val afterQueenPromo = playMove(board, "a7", "a8", PieceType.QUEEN)
        assertEquals(ChessPiece(PieceType.QUEEN, PieceColor.WHITE), afterQueenPromo.pieceAt(Square.fromAlgebraic("a8")))
    }
}
