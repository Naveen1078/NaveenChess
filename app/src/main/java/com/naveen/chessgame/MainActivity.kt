package com.naveen.chessgame

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import android.graphics.Color
import com.naveen.chessgame.ui.ChessScreen
import com.naveen.chessgame.ui.theme.NaveenChessTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.parseColor("#0F1419")),
            navigationBarStyle = SystemBarStyle.dark(Color.parseColor("#0F1419"))
        )
        setContent {
            NaveenChessTheme {
                ChessScreen()
            }
        }
    }
}
