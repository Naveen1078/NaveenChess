package com.naveen.chessgame.engine

import com.naveen.chessgame.model.BoardState
import com.naveen.chessgame.model.CastlingRights
import com.naveen.chessgame.model.ChessPiece
import com.naveen.chessgame.model.GameStatus
import com.naveen.chessgame.model.Move
import com.naveen.chessgame.model.PieceColor
import com.naveen.chessgame.model.PieceType
import com.naveen.chessgame.model.Square

/**
 * Pure Kotlin chess rules engine implementing all standard FIDE rules:
 * - Legal moves for all pieces
 * - Check, checkmate, and stalemate detection
 * - Kingside and queenside castling (with attack and path checks)
 * - En passant captures
 * - Pawn promotion
 */
object ChessRules {

    private val KNIGHT_OFFSETS = listOf(
        -2 to -1, -2 to 1, -1 to -2, -1 to 2,
        1 to -2, 1 to 2, 2 to -1, 2 to 1
    )

    private val BISHOP_DIRS = listOf(-1 to -1, -1 to 1, 1 to -1, 1 to 1)
    private val ROOK_DIRS = listOf(-1 to 0, 1 to 0, 0 to -1, 0 to 1)
    private val QUEEN_DIRS = BISHOP_DIRS + ROOK_DIRS

    private val KING_OFFSETS = listOf(
        -1 to -1, -1 to 0, -1 to 1,
        0 to -1, 0 to 1,
        1 to -1, 1 to 0, 1 to 1
    )

    fun findKing(state: BoardState, color: PieceColor): Square? {
        for (row in 0..7) {
            for (col in 0..7) {
                val piece = state.squares[row][col]
                if (piece != null && piece.type == PieceType.KING && piece.color == color) {
                    return Square(row, col)
                }
            }
        }
        return null
    }

    fun isSquareAttacked(state: BoardState, target: Square, byColor: PieceColor): Boolean {
        // Pawn attacks
        val pawnSourceRow = if (byColor == PieceColor.WHITE) target.row + 1 else target.row - 1
        for (dc in listOf(-1, 1)) {
            val pawnSquare = Square(pawnSourceRow, target.col + dc)
            val piece = state.pieceAt(pawnSquare)
            if (piece != null && piece.color == byColor && piece.type == PieceType.PAWN) {
                return true
            }
        }

        // Knight attacks
        for ((dr, dc) in KNIGHT_OFFSETS) {
            val sq = Square(target.row + dr, target.col + dc)
            val piece = state.pieceAt(sq)
            if (piece != null && piece.color == byColor && piece.type == PieceType.KNIGHT) {
                return true
            }
        }

        // Diagonal attacks (Bishop / Queen)
        for ((dr, dc) in BISHOP_DIRS) {
            var r = target.row + dr
            var c = target.col + dc
            while (r in 0..7 && c in 0..7) {
                val piece = state.squares[r][c]
                if (piece != null) {
                    if (piece.color == byColor &&
                        (piece.type == PieceType.BISHOP || piece.type == PieceType.QUEEN)
                    ) {
                        return true
                    }
                    break
                }
                r += dr
                c += dc
            }
        }

        // Orthogonal attacks (Rook / Queen)
        for ((dr, dc) in ROOK_DIRS) {
            var r = target.row + dr
            var c = target.col + dc
            while (r in 0..7 && c in 0..7) {
                val piece = state.squares[r][c]
                if (piece != null) {
                    if (piece.color == byColor &&
                        (piece.type == PieceType.ROOK || piece.type == PieceType.QUEEN)
                    ) {
                        return true
                    }
                    break
                }
                r += dr
                c += dc
            }
        }

        // King attacks
        for ((dr, dc) in KING_OFFSETS) {
            val sq = Square(target.row + dr, target.col + dc)
            val piece = state.pieceAt(sq)
            if (piece != null && piece.color == byColor && piece.type == PieceType.KING) {
                return true
            }
        }

        return false
    }

    fun isInCheck(state: BoardState, color: PieceColor): Boolean {
        val kingSquare = findKing(state, color) ?: return false
        return isSquareAttacked(state, kingSquare, color.opposite())
    }

    fun generateLegalMoves(state: BoardState, from: Square): List<Move> {
        val piece = state.pieceAt(from) ?: return emptyList()
        if (piece.color != state.turn) return emptyList()

        val pseudoLegal = generatePseudoLegalMoves(state, from, piece)
        return pseudoLegal.filter { move ->
            val next = applyMoveUnchecked(state, move)
            !isInCheck(next, piece.color)
        }
    }

    fun generateAllLegalMoves(state: BoardState, color: PieceColor = state.turn): List<Move> {
        val workingState = if (state.turn == color) state else state.copy(turn = color)
        val moves = mutableListOf<Move>()
        for (row in 0..7) {
            for (col in 0..7) {
                val piece = workingState.squares[row][col]
                if (piece != null && piece.color == color) {
                    moves.addAll(generateLegalMoves(workingState, Square(row, col)))
                }
            }
        }
        return moves
    }

    fun evaluateStatus(state: BoardState): GameStatus {
        val inCheck = isInCheck(state, state.turn)
        val hasLegalMoves = hasAnyLegalMove(state)
        return when {
            inCheck && !hasLegalMoves -> GameStatus.CHECKMATE
            !inCheck && !hasLegalMoves -> GameStatus.STALEMATE
            inCheck -> GameStatus.CHECK
            else -> GameStatus.IN_PROGRESS
        }
    }

    private fun hasAnyLegalMove(state: BoardState): Boolean {
        for (row in 0..7) {
            for (col in 0..7) {
                val piece = state.squares[row][col]
                if (piece != null && piece.color == state.turn) {
                    if (generateLegalMoves(state, Square(row, col)).isNotEmpty()) {
                        return true
                    }
                }
            }
        }
        return false
    }

    fun applyMove(state: BoardState, move: Move): BoardState {
        return applyMoveUnchecked(state, move)
    }

    private fun applyMoveUnchecked(state: BoardState, move: Move): BoardState {
        val grid = state.squares.map { it.toMutableList() }
        val movingPiece = move.piece
        val promotedPiece = if (move.promotion != null) {
            ChessPiece(move.promotion, movingPiece.color)
        } else {
            movingPiece
        }

        // Clear source square
        grid[move.from.row][move.from.col] = null

        // Handle en passant capture
        var captured: ChessPiece? = move.capturedPiece
        if (move.isEnPassant) {
            val capturedRow = if (movingPiece.color == PieceColor.WHITE) move.to.row + 1 else move.to.row - 1
            captured = grid[capturedRow][move.to.col]
            grid[capturedRow][move.to.col] = null
        } else if (captured == null) {
            captured = grid[move.to.row][move.to.col]
        }

        // Place moved (or promoted) piece
        grid[move.to.row][move.to.col] = promotedPiece

        // Handle castling rook move
        if (move.isCastleKingside) {
            val row = move.from.row
            val rook = grid[row][7]
            grid[row][7] = null
            grid[row][5] = rook
        } else if (move.isCastleQueenside) {
            val row = move.from.row
            val rook = grid[row][0]
            grid[row][0] = null
            grid[row][3] = rook
        }

        // Update castling rights
        val updatedCastling = updateCastlingRights(state.castlingRights, move)

        // Update en passant target square
        val newEnPassantTarget = if (
            movingPiece.type == PieceType.PAWN &&
            kotlin.math.abs(move.to.row - move.from.row) == 2
        ) {
            Square((move.from.row + move.to.row) / 2, move.from.col)
        } else {
            null
        }

        val updatedCapturedByWhite = if (captured != null && movingPiece.color == PieceColor.WHITE) {
            state.capturedByWhite + captured
        } else {
            state.capturedByWhite
        }

        val updatedCapturedByBlack = if (captured != null && movingPiece.color == PieceColor.BLACK) {
            state.capturedByBlack + captured
        } else {
            state.capturedByBlack
        }

        val newHalfMove = if (movingPiece.type == PieceType.PAWN || captured != null) {
            0
        } else {
            state.halfMoveClock + 1
        }

        val newFullMove = if (movingPiece.color == PieceColor.BLACK) {
            state.fullMoveNumber + 1
        } else {
            state.fullMoveNumber
        }

        return BoardState(
            squares = grid.map { it.toList() },
            turn = state.turn.opposite(),
            castlingRights = updatedCastling,
            enPassantTarget = newEnPassantTarget,
            halfMoveClock = newHalfMove,
            fullMoveNumber = newFullMove,
            lastMove = move.copy(capturedPiece = captured),
            capturedByWhite = updatedCapturedByWhite,
            capturedByBlack = updatedCapturedByBlack
        )
    }

    private fun updateCastlingRights(rights: CastlingRights, move: Move): CastlingRights {
        var wk = rights.whiteKingside
        var wq = rights.whiteQueenside
        var bk = rights.blackKingside
        var bq = rights.blackQueenside

        // King moved
        if (move.piece.type == PieceType.KING) {
            if (move.piece.color == PieceColor.WHITE) {
                wk = false
                wq = false
            } else {
                bk = false
                bq = false
            }
        }

        // Rook moved from starting corner
        if (move.from == Square(7, 7)) wk = false
        if (move.from == Square(7, 0)) wq = false
        if (move.from == Square(0, 7)) bk = false
        if (move.from == Square(0, 0)) bq = false

        // Rook captured on starting corner
        if (move.to == Square(7, 7)) wk = false
        if (move.to == Square(7, 0)) wq = false
        if (move.to == Square(0, 7)) bk = false
        if (move.to == Square(0, 0)) bq = false

        return CastlingRights(
            whiteKingside = wk,
            whiteQueenside = wq,
            blackKingside = bk,
            blackQueenside = bq
        )
    }

    private fun generatePseudoLegalMoves(
        state: BoardState,
        from: Square,
        piece: ChessPiece
    ): List<Move> {
        return when (piece.type) {
            PieceType.PAWN -> generatePawnMoves(state, from, piece)
            PieceType.KNIGHT -> generateOffsetMoves(state, from, piece, KNIGHT_OFFSETS)
            PieceType.BISHOP -> generateSlidingMoves(state, from, piece, BISHOP_DIRS)
            PieceType.ROOK -> generateSlidingMoves(state, from, piece, ROOK_DIRS)
            PieceType.QUEEN -> generateSlidingMoves(state, from, piece, QUEEN_DIRS)
            PieceType.KING -> generateKingMoves(state, from, piece)
        }
    }

    private fun generatePawnMoves(
        state: BoardState,
        from: Square,
        piece: ChessPiece
    ): List<Move> {
        val moves = mutableListOf<Move>()
        val direction = if (piece.color == PieceColor.WHITE) -1 else 1
        val startRow = if (piece.color == PieceColor.WHITE) 6 else 1
        val promotionRow = if (piece.color == PieceColor.WHITE) 0 else 7

        // Single step forward
        val oneStep = Square(from.row + direction, from.col)
        if (oneStep.isValid() && state.pieceAt(oneStep) == null) {
            if (oneStep.row == promotionRow) {
                for (promoType in PieceType.promotionOptions) {
                    moves.add(Move(from, oneStep, piece, promotion = promoType))
                }
            } else {
                moves.add(Move(from, oneStep, piece))
            }

            // Double step from starting rank
            if (from.row == startRow) {
                val twoSteps = Square(from.row + 2 * direction, from.col)
                if (twoSteps.isValid() && state.pieceAt(twoSteps) == null) {
                    moves.add(Move(from, twoSteps, piece))
                }
            }
        }

        // Diagonal captures and en passant
        for (dc in listOf(-1, 1)) {
            val diag = Square(from.row + direction, from.col + dc)
            if (!diag.isValid()) continue

            val targetPiece = state.pieceAt(diag)
            if (targetPiece != null && targetPiece.color != piece.color) {
                if (diag.row == promotionRow) {
                    for (promoType in PieceType.promotionOptions) {
                        moves.add(
                            Move(
                                from = from,
                                to = diag,
                                piece = piece,
                                capturedPiece = targetPiece,
                                promotion = promoType
                            )
                        )
                    }
                } else {
                    moves.add(Move(from, diag, piece, capturedPiece = targetPiece))
                }
            } else if (state.enPassantTarget == diag) {
                val enPassantPawn = state.pieceAt(Square(from.row, diag.col))
                if (enPassantPawn != null &&
                    enPassantPawn.type == PieceType.PAWN &&
                    enPassantPawn.color != piece.color
                ) {
                    moves.add(
                        Move(
                            from = from,
                            to = diag,
                            piece = piece,
                            capturedPiece = enPassantPawn,
                            isEnPassant = true
                        )
                    )
                }
            }
        }

        return moves
    }

    private fun generateOffsetMoves(
        state: BoardState,
        from: Square,
        piece: ChessPiece,
        offsets: List<Pair<Int, Int>>
    ): List<Move> {
        val moves = mutableListOf<Move>()
        for ((dr, dc) in offsets) {
            val dest = Square(from.row + dr, from.col + dc)
            if (!dest.isValid()) continue
            val occupant = state.pieceAt(dest)
            if (occupant == null || occupant.color != piece.color) {
                moves.add(Move(from, dest, piece, capturedPiece = occupant))
            }
        }
        return moves
    }

    private fun generateSlidingMoves(
        state: BoardState,
        from: Square,
        piece: ChessPiece,
        directions: List<Pair<Int, Int>>
    ): List<Move> {
        val moves = mutableListOf<Move>()
        for ((dr, dc) in directions) {
            var r = from.row + dr
            var c = from.col + dc
            while (r in 0..7 && c in 0..7) {
                val dest = Square(r, c)
                val occupant = state.squares[r][c]
                if (occupant == null) {
                    moves.add(Move(from, dest, piece))
                } else {
                    if (occupant.color != piece.color) {
                        moves.add(Move(from, dest, piece, capturedPiece = occupant))
                    }
                    break
                }
                r += dr
                c += dc
            }
        }
        return moves
    }

    private fun generateKingMoves(
        state: BoardState,
        from: Square,
        piece: ChessPiece
    ): List<Move> {
        val moves = generateOffsetMoves(state, from, piece, KING_OFFSETS).toMutableList()
        val enemy = piece.color.opposite()
        val homeRow = if (piece.color == PieceColor.WHITE) 7 else 0

        // Castling requires king on home square and not currently in check
        if (from != Square(homeRow, 4) || isSquareAttacked(state, from, enemy)) {
            return moves
        }

        val canKingside = if (piece.color == PieceColor.WHITE) {
            state.castlingRights.whiteKingside
        } else {
            state.castlingRights.blackKingside
        }

        val canQueenside = if (piece.color == PieceColor.WHITE) {
            state.castlingRights.whiteQueenside
        } else {
            state.castlingRights.blackQueenside
        }

        if (canKingside) {
            val fSquare = Square(homeRow, 5)
            val gSquare = Square(homeRow, 6)
            val rook = state.pieceAt(Square(homeRow, 7))
            if (rook != null &&
                rook.type == PieceType.ROOK &&
                rook.color == piece.color &&
                state.pieceAt(fSquare) == null &&
                state.pieceAt(gSquare) == null &&
                !isSquareAttacked(state, fSquare, enemy) &&
                !isSquareAttacked(state, gSquare, enemy)
            ) {
                moves.add(Move(from, gSquare, piece, isCastleKingside = true))
            }
        }

        if (canQueenside) {
            val dSquare = Square(homeRow, 3)
            val cSquare = Square(homeRow, 2)
            val bSquare = Square(homeRow, 1)
            val rook = state.pieceAt(Square(homeRow, 0))
            if (rook != null &&
                rook.type == PieceType.ROOK &&
                rook.color == piece.color &&
                state.pieceAt(dSquare) == null &&
                state.pieceAt(cSquare) == null &&
                state.pieceAt(bSquare) == null &&
                !isSquareAttacked(state, dSquare, enemy) &&
                !isSquareAttacked(state, cSquare, enemy)
            ) {
                moves.add(Move(from, cSquare, piece, isCastleQueenside = true))
            }
        }

        return moves
    }
}
