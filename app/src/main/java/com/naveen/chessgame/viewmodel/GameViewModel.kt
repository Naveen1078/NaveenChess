package com.naveen.chessgame.viewmodel

import androidx.lifecycle.ViewModel
import com.naveen.chessgame.engine.ChessRules
import com.naveen.chessgame.model.BoardState
import com.naveen.chessgame.model.GameStatus
import com.naveen.chessgame.model.Move
import com.naveen.chessgame.model.PieceColor
import com.naveen.chessgame.model.PieceType
import com.naveen.chessgame.model.Square
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class GameUiState(
    val boardState: BoardState = BoardState.initial(),
    val selectedSquare: Square? = null,
    val legalMoves: List<Move> = emptyList(),
    val status: GameStatus = GameStatus.IN_PROGRESS,
    val kingInCheckSquare: Square? = null,
    val pendingPromotionMoves: List<Move> = emptyList(),
    val canUndo: Boolean = false,
    val showResultDialog: Boolean = false,
    val statusMessage: String = "White's turn"
) {
    val winner: PieceColor?
        get() = if (status == GameStatus.CHECKMATE) boardState.turn.opposite() else null

    val lastMoveText: String?
        get() = boardState.lastMove?.toReadableNotation()
}

class GameViewModel : ViewModel() {

    private val history = ArrayDeque<BoardState>()

    private val _uiState = MutableStateFlow(buildUiState(BoardState.initial()))
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    fun onSquareTapped(square: Square) {
        val current = _uiState.value
        if (current.pendingPromotionMoves.isNotEmpty()) return
        if (current.status == GameStatus.CHECKMATE || current.status == GameStatus.STALEMATE) return

        val board = current.boardState
        val tappedPiece = board.pieceAt(square)

        // Check if tapping a legal destination for the currently selected piece
        val matchingMoves = current.legalMoves.filter { it.to == square }
        if (current.selectedSquare != null && matchingMoves.isNotEmpty()) {
            val isPromotion = matchingMoves.any { it.promotion != null }
            if (isPromotion) {
                _uiState.value = current.copy(pendingPromotionMoves = matchingMoves)
            } else {
                executeMove(matchingMoves.first())
            }
            return
        }

        // Tapping the same selected square deselects it
        if (current.selectedSquare == square) {
            _uiState.value = current.copy(selectedSquare = null, legalMoves = emptyList())
            return
        }

        // Selecting a friendly piece shows its legal moves
        if (tappedPiece != null && tappedPiece.color == board.turn) {
            val moves = ChessRules.generateLegalMoves(board, square)
            _uiState.value = current.copy(
                selectedSquare = square,
                legalMoves = moves
            )
        } else {
            _uiState.value = current.copy(selectedSquare = null, legalMoves = emptyList())
        }
    }

    fun onPromotionSelected(pieceType: PieceType) {
        val current = _uiState.value
        val chosenMove = current.pendingPromotionMoves.firstOrNull { it.promotion == pieceType }
            ?: return
        executeMove(chosenMove)
    }

    fun onPromotionDismissed() {
        val current = _uiState.value
        if (current.pendingPromotionMoves.isNotEmpty()) {
            _uiState.value = current.copy(pendingPromotionMoves = emptyList())
        }
    }

    fun onUndo() {
        if (history.isEmpty()) return
        val previousBoard = history.removeLast()
        _uiState.value = buildUiState(previousBoard)
    }

    fun onNewGame() {
        history.clear()
        _uiState.value = buildUiState(BoardState.initial())
    }

    fun onDismissResultDialog() {
        _uiState.value = _uiState.value.copy(showResultDialog = false)
    }

    private fun executeMove(move: Move) {
        val currentBoard = _uiState.value.boardState
        history.addLast(currentBoard)
        val nextBoard = ChessRules.applyMove(currentBoard, move)
        _uiState.value = buildUiState(nextBoard)
    }

    private fun buildUiState(board: BoardState): GameUiState {
        val status = ChessRules.evaluateStatus(board)
        val checkSquare = if (status == GameStatus.CHECK || status == GameStatus.CHECKMATE) {
            ChessRules.findKing(board, board.turn)
        } else {
            null
        }
        val message = when (status) {
            GameStatus.CHECKMATE -> "Checkmate! ${board.turn.opposite().displayName} wins"
            GameStatus.STALEMATE -> "Stalemate! Draw"
            GameStatus.CHECK -> "${board.turn.displayName} is in check!"
            GameStatus.IN_PROGRESS -> "${board.turn.displayName}'s turn"
        }
        val showDialog = status == GameStatus.CHECKMATE || status == GameStatus.STALEMATE
        return GameUiState(
            boardState = board,
            selectedSquare = null,
            legalMoves = emptyList(),
            status = status,
            kingInCheckSquare = checkSquare,
            pendingPromotionMoves = emptyList(),
            canUndo = history.isNotEmpty(),
            showResultDialog = showDialog,
            statusMessage = message
        )
    }
}
