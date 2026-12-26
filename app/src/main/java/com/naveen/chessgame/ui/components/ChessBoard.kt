package com.naveen.chessgame.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.naveen.chessgame.model.BoardState
import com.naveen.chessgame.model.Move
import com.naveen.chessgame.model.Square
import com.naveen.chessgame.ui.theme.BoardDarkSquare
import com.naveen.chessgame.ui.theme.BoardFrame
import com.naveen.chessgame.ui.theme.BoardLightSquare
import com.naveen.chessgame.ui.theme.BorderSubtle
import com.naveen.chessgame.ui.theme.CheckSquareColor
import com.naveen.chessgame.ui.theme.LastMoveOverlay
import com.naveen.chessgame.ui.theme.LegalCaptureRingColor
import com.naveen.chessgame.ui.theme.LegalMoveDotColor
import com.naveen.chessgame.ui.theme.SelectedSquareOverlay

@Composable
fun ChessBoard(
    boardState: BoardState,
    selectedSquare: Square?,
    legalMoves: List<Move>,
    kingInCheckSquare: Square?,
    onSquareTapped: (Square) -> Unit,
    modifier: Modifier = Modifier
) {
    val legalTargets = remember(legalMoves) {
        legalMoves.associateBy { it.to }
    }
    val lastMove = boardState.lastMove

    Box(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .shadow(12.dp, RoundedCornerShape(14.dp))
            .clip(RoundedCornerShape(14.dp))
            .background(BoardFrame)
            .border(1.5.dp, BorderSubtle, RoundedCornerShape(14.dp))
            .padding(4.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(10.dp))
        ) {
            for (row in 0..7) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) {
                    for (col in 0..7) {
                        val square = Square(row, col)
                        val isLight = (row + col) % 2 == 0
                        val piece = boardState.pieceAt(square)
                        val isSelected = selectedSquare == square
                        val isLastMoveSquare = lastMove != null &&
                            (lastMove.from == square || lastMove.to == square)
                        val isCheckSquare = kingInCheckSquare == square
                        val legalMove = legalTargets[square]
                        val isLegalTarget = legalMove != null
                        val isCaptureTarget = legalMove?.isCapture == true

                        val baseColor = if (isLight) BoardLightSquare else BoardDarkSquare
                        val coordColor = if (isLight) BoardDarkSquare else BoardLightSquare

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(1f)
                                .background(baseColor)
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null,
                                    onClick = { onSquareTapped(square) }
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            // Highlight: last move
                            if (isLastMoveSquare) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(LastMoveOverlay)
                                )
                            }

                            // Highlight: selected piece
                            if (isSelected) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(SelectedSquareOverlay)
                                )
                            }

                            // Highlight: king in check
                            if (isCheckSquare) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(CheckSquareColor)
                                )
                            }

                            // Rank coordinate on file 'a'
                            if (col == 0) {
                                Text(
                                    text = (8 - row).toString(),
                                    color = coordColor.copy(alpha = 0.85f),
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier
                                        .align(Alignment.TopStart)
                                        .padding(start = 2.dp, top = 1.dp)
                                )
                            }

                            // File coordinate on rank '1'
                            if (row == 7) {
                                Text(
                                    text = ('a' + col).toString(),
                                    color = coordColor.copy(alpha = 0.85f),
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier
                                        .align(Alignment.BottomEnd)
                                        .padding(end = 2.dp, bottom = 0.dp)
                                )
                            }

                            // Piece graphic
                            if (piece != null) {
                                ChessPieceGraphic(
                                    piece = piece,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(3.dp)
                                )
                            }

                            // Legal move indicator: ring for capture, dot for quiet move
                            if (isLegalTarget) {
                                if (isCaptureTarget) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(3.dp)
                                            .border(3.5.dp, LegalCaptureRingColor, CircleShape)
                                    )
                                } else {
                                    Box(
                                        modifier = Modifier
                                            .size(14.dp)
                                            .clip(CircleShape)
                                            .background(LegalMoveDotColor)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
