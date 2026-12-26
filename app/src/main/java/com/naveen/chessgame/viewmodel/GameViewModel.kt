package com.naveen.chessgame.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.naveen.chessgame.engine.AiDifficulty
import com.naveen.chessgame.engine.ChessAI
import com.naveen.chessgame.engine.ChessRules
import com.naveen.chessgame.model.BoardState
import com.naveen.chessgame.model.GameStatus
import com.naveen.chessgame.model.Move
import com.naveen.chessgame.model.PieceColor
import com.naveen.chessgame.model.PieceType
import com.naveen.chessgame.model.Square
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

enum class GameMode(val displayName: String) {
    VS_AI("vs AI"),
    LOCAL_2P("2 Players")
}

data class GameUiState(
    val boardState: BoardState = BoardState.initial(),
    val selectedSquare: Square? = null,
    val legalMoves: List<Move> = emptyList(),
    val status: GameStatus = GameStatus.IN_PROGRESS,
    val kingInCheckSquare: Square? = null,
    val pendingPromotionMoves: List<Move> = emptyList(),
    val canUndo: Boolean = false,
    val showResultDialog: Boolean = false,
    val statusMessage: String = "Your turn (White)",
    val gameMode: GameMode = GameMode.VS_AI,
    val aiDifficulty: AiDifficulty = AiDifficulty.MEDIUM,
    val playerColor: PieceColor = PieceColor.WHITE,
    val isAiThinking: Boolean = false
) {
    val winner: PieceColor?
        get() = if (status == GameStatus.CHECKMATE) boardState.turn.opposite() else null

    val lastMoveText: String?
        get() = boardState.lastMove?.toReadableNotation()
}

class GameViewModel : ViewModel() {

    private val history = ArrayDeque<BoardState>()
    private var aiJob: Job? = null

    private var currentMode: GameMode = GameMode.VS_AI
    private var currentDifficulty: AiDifficulty = AiDifficulty.MEDIUM
    private var currentPlayerColor: PieceColor = PieceColor.WHITE

    private val _uiState = MutableStateFlow(buildUiState(BoardState.initial()))
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    fun onGameModeChanged(mode: GameMode) {
        if (currentMode == mode) return
        currentMode = mode
        startFreshGame()
    }

    fun onDifficultyChanged(difficulty: AiDifficulty) {
        if (currentDifficulty == difficulty) return
        currentDifficulty = difficulty
        if (currentMode == GameMode.VS_AI) {
            _uiState.value = _uiState.value.copy(aiDifficulty = difficulty)
        }
    }

    fun onSquareTapped(square: Square) {
        val current = _uiState.value
        if (current.isAiThinking) return
        if (current.pendingPromotionMoves.isNotEmpty()) return
        if (current.status == GameStatus.CHECKMATE || current.status == GameStatus.STALEMATE) return
        if (current.gameMode == GameMode.VS_AI && current.boardState.turn != current.playerColor) return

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
        val wasAiThinking = _uiState.value.isAiThinking
        cancelAiJob()

        val previousBoard = if (currentMode == GameMode.VS_AI) {
            if (!wasAiThinking && history.size >= 2 && _uiState.value.boardState.turn == currentPlayerColor) {
                // Undo both AI's response and player's last move
                history.removeLast()
                history.removeLast()
            } else {
                history.removeLast()
            }
        } else {
            history.removeLast()
        }

        _uiState.value = buildUiState(previousBoard)
        // Only trigger AI if undo somehow left it on AI's turn (e.g., player playing Black)
        maybeTriggerAiMove()
    }

    fun onNewGame() {
        startFreshGame()
    }

    fun onDismissResultDialog() {
        _uiState.value = _uiState.value.copy(showResultDialog = false)
    }

    private fun startFreshGame() {
        cancelAiJob()
        history.clear()
        _uiState.value = buildUiState(BoardState.initial())
        maybeTriggerAiMove()
    }

    private fun executeMove(move: Move) {
        val currentBoard = _uiState.value.boardState
        history.addLast(currentBoard)
        val nextBoard = ChessRules.applyMove(currentBoard, move)
        _uiState.value = buildUiState(nextBoard)
        maybeTriggerAiMove()
    }

    private fun maybeTriggerAiMove() {
        val current = _uiState.value
        if (current.gameMode != GameMode.VS_AI) return
        if (current.status == GameStatus.CHECKMATE || current.status == GameStatus.STALEMATE) return
        if (current.boardState.turn == current.playerColor) return

        cancelAiJob()
        val boardSnapshot = current.boardState
        val difficulty = currentDifficulty

        _uiState.value = current.copy(
            isAiThinking = true,
            statusMessage = "AI (${difficulty.displayName}) is thinking..."
        )

        aiJob = viewModelScope.launch {
            delay(320L)
            val bestMove = withContext(Dispatchers.Default) {
                ChessAI.chooseBestMove(boardSnapshot, difficulty)
            }
            if (bestMove != null && _uiState.value.boardState == boardSnapshot) {
                history.addLast(boardSnapshot)
                val nextBoard = ChessRules.applyMove(boardSnapshot, bestMove)
                _uiState.value = buildUiState(nextBoard)
            } else {
                _uiState.value = _uiState.value.copy(isAiThinking = false)
            }
        }
    }

    private fun cancelAiJob() {
        aiJob?.cancel()
        aiJob = null
    }

    private fun buildUiState(board: BoardState): GameUiState {
        val status = ChessRules.evaluateStatus(board)
        val checkSquare = if (status == GameStatus.CHECK || status == GameStatus.CHECKMATE) {
            ChessRules.findKing(board, board.turn)
        } else {
            null
        }
        val isVsAi = currentMode == GameMode.VS_AI
        val isAiTurn = isVsAi && board.turn != currentPlayerColor

        val message = when (status) {
            GameStatus.CHECKMATE -> {
                val winnerColor = board.turn.opposite()
                if (isVsAi) {
                    if (winnerColor == currentPlayerColor) "Checkmate! You win!" else "Checkmate! AI wins"
                } else {
                    "Checkmate! ${winnerColor.displayName} wins"
                }
            }
            GameStatus.STALEMATE -> "Stalemate! Draw"
            GameStatus.CHECK -> {
                if (isVsAi) {
                    if (isAiTurn) "AI is in check!" else "Your king is in check!"
                } else {
                    "${board.turn.displayName} is in check!"
                }
            }
            GameStatus.IN_PROGRESS -> {
                if (isVsAi) {
                    if (isAiTurn) "AI's turn" else "Your turn (${board.turn.displayName})"
                } else {
                    "${board.turn.displayName}'s turn"
                }
            }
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
            statusMessage = message,
            gameMode = currentMode,
            aiDifficulty = currentDifficulty,
            playerColor = currentPlayerColor,
            isAiThinking = false
        )
    }

    override fun onCleared() {
        super.onCleared()
        cancelAiJob()
    }
}
