package com.naveen.chessgame.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SmartToy
import androidx.compose.material.icons.rounded.People
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.naveen.chessgame.engine.AiDifficulty
import com.naveen.chessgame.model.ChessPiece
import com.naveen.chessgame.model.GameStatus
import com.naveen.chessgame.model.PieceColor
import com.naveen.chessgame.ui.components.ChessBoard
import com.naveen.chessgame.ui.components.ChessPieceGraphic
import com.naveen.chessgame.ui.components.GameResultDialog
import com.naveen.chessgame.ui.components.PromotionDialog
import com.naveen.chessgame.ui.theme.AccentGold
import com.naveen.chessgame.ui.theme.BackgroundDark
import com.naveen.chessgame.ui.theme.BorderSubtle
import com.naveen.chessgame.ui.theme.CheckRed
import com.naveen.chessgame.ui.theme.CheckRedContainer
import com.naveen.chessgame.ui.theme.SurfaceDark
import com.naveen.chessgame.ui.theme.SurfaceElevated
import com.naveen.chessgame.ui.theme.TextPrimary
import com.naveen.chessgame.ui.theme.TextSecondary
import com.naveen.chessgame.viewmodel.GameMode
import com.naveen.chessgame.viewmodel.GameViewModel

@Composable
fun ChessScreen(viewModel: GameViewModel = viewModel()) {
    val uiState by viewModel.uiState.collectAsState()
    val board = uiState.boardState
    val isVsAi = uiState.gameMode == GameMode.VS_AI

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundDark)
            .safeDrawingPadding()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Header, Mode Selector & Turn Status
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Naveen Chess",
                        style = MaterialTheme.typography.headlineSmall,
                        color = TextPrimary
                    )
                    Text(
                        text = if (isVsAi) "Play vs Computer AI" else "2-Player Local Match",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary
                    )
                }

                // Active Turn Pill
                TurnIndicatorBadge(
                    turn = board.turn,
                    isAiThinking = uiState.isAiThinking,
                    isGameOver = uiState.status == GameStatus.CHECKMATE ||
                        uiState.status == GameStatus.STALEMATE
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Mode & Difficulty Selector Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Mode toggle chips
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(SurfaceDark)
                        .border(1.dp, BorderSubtle, RoundedCornerShape(10.dp))
                        .padding(3.dp),
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    GameMode.entries.forEach { mode ->
                        val selected = uiState.gameMode == mode
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (selected) AccentGold else Color.Transparent)
                                .clickable { viewModel.onGameModeChanged(mode) }
                                .padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = if (mode == GameMode.VS_AI) Icons.Rounded.SmartToy else Icons.Rounded.People,
                                contentDescription = null,
                                tint = if (selected) BackgroundDark else TextSecondary,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = mode.displayName,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (selected) BackgroundDark else TextSecondary
                            )
                        }
                    }
                }

                // AI Difficulty chips (shown when in vs AI mode)
                if (isVsAi) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(SurfaceDark)
                            .border(1.dp, BorderSubtle, RoundedCornerShape(10.dp))
                            .padding(3.dp),
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        AiDifficulty.entries.forEach { level ->
                            val selected = uiState.aiDifficulty == level
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(7.dp))
                                    .background(if (selected) SurfaceElevated else Color.Transparent)
                                    .border(
                                        width = if (selected) 1.dp else 0.dp,
                                        color = if (selected) AccentGold.copy(alpha = 0.7f) else Color.Transparent,
                                        shape = RoundedCornerShape(7.dp)
                                    )
                                    .clickable { viewModel.onDifficultyChanged(level) }
                                    .padding(horizontal = 8.dp, vertical = 5.dp)
                            ) {
                                Text(
                                    text = level.displayName,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (selected) AccentGold else TextSecondary
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Check / Status Message Banner
            AnimatedVisibility(visible = uiState.status == GameStatus.CHECK) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(CheckRedContainer)
                        .border(1.dp, CheckRed.copy(alpha = 0.6f), RoundedCornerShape(10.dp))
                        .padding(horizontal = 12.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Warning,
                        contentDescription = null,
                        tint = CheckRed,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = uiState.statusMessage,
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary
                    )
                }
            }

            if (uiState.status != GameStatus.CHECK) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(SurfaceDark)
                        .border(1.dp, BorderSubtle, RoundedCornerShape(10.dp))
                        .padding(horizontal = 12.dp, vertical = 7.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = uiState.statusMessage,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = if (uiState.status == GameStatus.CHECKMATE || uiState.status == GameStatus.STALEMATE) {
                            AccentGold
                        } else {
                            TextPrimary
                        }
                    )
                    uiState.lastMoveText?.let { lastMove ->
                        Text(
                            text = "Last: $lastMove",
                            style = MaterialTheme.typography.labelSmall,
                            color = AccentGold
                        )
                    }
                }
            }
        }

        // Board & Captured Trays
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.Center
        ) {
            CapturedPiecesRow(
                playerLabel = if (isVsAi) "AI (Black)" else "Black",
                playerColor = PieceColor.BLACK,
                capturedPieces = board.capturedByBlack,
                isActiveTurn = board.turn == PieceColor.BLACK
            )

            Spacer(modifier = Modifier.height(6.dp))

            ChessBoard(
                boardState = board,
                selectedSquare = uiState.selectedSquare,
                legalMoves = uiState.legalMoves,
                kingInCheckSquare = uiState.kingInCheckSquare,
                onSquareTapped = viewModel::onSquareTapped
            )

            Spacer(modifier = Modifier.height(6.dp))

            CapturedPiecesRow(
                playerLabel = if (isVsAi) "You (White)" else "White",
                playerColor = PieceColor.WHITE,
                capturedPieces = board.capturedByWhite,
                isActiveTurn = board.turn == PieceColor.WHITE
            )
        }

        // Action Controls
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedButton(
                onClick = viewModel::onUndo,
                enabled = uiState.canUndo,
                modifier = Modifier
                    .weight(1f)
                    .height(50.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.Undo,
                    contentDescription = "Undo move",
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Undo",
                    style = MaterialTheme.typography.labelLarge
                )
            }

            Button(
                onClick = viewModel::onNewGame,
                modifier = Modifier
                    .weight(1f)
                    .height(50.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = AccentGold,
                    contentColor = BackgroundDark
                )
            ) {
                Icon(
                    imageVector = Icons.Rounded.Refresh,
                    contentDescription = "Start new game",
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "New Game",
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }

    // Promotion picker dialog
    if (uiState.pendingPromotionMoves.isNotEmpty()) {
        val promotingColor = uiState.pendingPromotionMoves.first().piece.color
        PromotionDialog(
            color = promotingColor,
            onSelect = viewModel::onPromotionSelected,
            onDismiss = viewModel::onPromotionDismissed
        )
    }

    // Checkmate / Stalemate result dialog
    if (uiState.showResultDialog) {
        GameResultDialog(
            status = uiState.status,
            winner = uiState.winner,
            onNewGame = viewModel::onNewGame,
            onDismiss = viewModel::onDismissResultDialog
        )
    }
}

@Composable
private fun TurnIndicatorBadge(
    turn: PieceColor,
    isAiThinking: Boolean,
    isGameOver: Boolean
) {
    val swatchColor = if (turn == PieceColor.WHITE) Color(0xFFFAF8F5) else Color(0xFF1F262E)
    val swatchBorder = if (turn == PieceColor.WHITE) Color(0xFF2E3B4A) else Color(0xFFDDE2E8)

    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(SurfaceElevated)
            .border(1.dp, if (isGameOver) BorderSubtle else AccentGold.copy(alpha = 0.65f), RoundedCornerShape(50))
            .padding(horizontal = 12.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (isAiThinking) {
            CircularProgressIndicator(
                modifier = Modifier.size(13.dp),
                strokeWidth = 2.dp,
                color = AccentGold
            )
        } else {
            Box(
                modifier = Modifier
                    .size(14.dp)
                    .clip(CircleShape)
                    .background(swatchColor)
                    .border(1.5.dp, swatchBorder, CircleShape)
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = when {
                isGameOver -> "Game Over"
                isAiThinking -> "Thinking..."
                else -> "${turn.displayName} to move"
            },
            style = MaterialTheme.typography.labelLarge,
            color = TextPrimary
        )
    }
}

@Composable
private fun CapturedPiecesRow(
    playerLabel: String,
    playerColor: PieceColor,
    capturedPieces: List<ChessPiece>,
    isActiveTurn: Boolean
) {
    val swatchColor = if (playerColor == PieceColor.WHITE) Color(0xFFFAF8F5) else Color(0xFF1F262E)
    val swatchBorder = if (playerColor == PieceColor.WHITE) Color(0xFF2E3B4A) else Color(0xFFDDE2E8)
    val sortedCaptured = capturedPieces.sortedByDescending { it.type.value }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(34.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(if (isActiveTurn) SurfaceElevated else SurfaceDark)
            .border(
                width = 1.dp,
                color = if (isActiveTurn) AccentGold.copy(alpha = 0.55f) else BorderSubtle,
                shape = RoundedCornerShape(10.dp)
            )
            .padding(horizontal = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(swatchColor)
                .border(1.dp, swatchBorder, CircleShape)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = playerLabel,
            style = MaterialTheme.typography.labelLarge,
            color = if (isActiveTurn) AccentGold else TextSecondary
        )
        Spacer(modifier = Modifier.width(10.dp))
        LazyRow(
            modifier = Modifier.weight(1f),
            horizontalArrangement = Arrangement.spacedBy(2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            items(sortedCaptured) { piece ->
                ChessPieceGraphic(
                    piece = piece,
                    modifier = Modifier.size(21.dp)
                )
            }
        }
    }
}
