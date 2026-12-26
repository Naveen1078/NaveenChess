package com.naveen.chessgame.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Handshake
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.naveen.chessgame.model.GameStatus
import com.naveen.chessgame.model.PieceColor
import com.naveen.chessgame.ui.theme.SurfaceDark
import com.naveen.chessgame.ui.theme.VictoryGold

@Composable
fun GameResultDialog(
    status: GameStatus,
    winner: PieceColor?,
    onNewGame: () -> Unit,
    onDismiss: () -> Unit
) {
    val isCheckmate = status == GameStatus.CHECKMATE
    val title = if (isCheckmate) "Checkmate!" else "Stalemate!"
    val description = if (isCheckmate && winner != null) {
        "${winner.displayName} wins the game by checkmate."
    } else {
        "The game ends in a draw because the current player has no legal moves and is not in check."
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SurfaceDark,
        icon = {
            Icon(
                imageVector = if (isCheckmate) Icons.Rounded.EmojiEvents else Icons.Rounded.Handshake,
                contentDescription = null,
                tint = VictoryGold,
                modifier = Modifier.size(40.dp)
            )
        },
        title = {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineSmall,
                textAlign = TextAlign.Center
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(4.dp))
            }
        },
        confirmButton = {
            Button(onClick = onNewGame) {
                Text("New Game")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Review Board")
            }
        }
    )
}
