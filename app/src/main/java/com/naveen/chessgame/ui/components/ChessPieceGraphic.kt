package com.naveen.chessgame.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import com.naveen.chessgame.model.ChessPiece
import com.naveen.chessgame.model.PieceColor
import com.naveen.chessgame.model.PieceType

/**
 * Draws crisp, classic Staunton-inspired vector chess pieces on a 100x100 logical coordinate space.
 * Using vector Canvas paths ensures consistent, razor-sharp rendering across all Android phones
 * regardless of system font emoji/Unicode support.
 */
@Composable
fun ChessPieceGraphic(
    piece: ChessPiece,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val fill = if (piece.color == PieceColor.WHITE) Color(0xFFFAF8F5) else Color(0xFF1F262E)
        val stroke = if (piece.color == PieceColor.WHITE) Color(0xFF1C252E) else Color(0xFFE0E6ED)
        val accent = if (piece.color == PieceColor.WHITE) Color(0xFFD5DCE3) else Color(0xFF394654)
        val strokeWidth = size.minDimension * 0.042f

        when (piece.type) {
            PieceType.PAWN -> drawPawn(fill, stroke, accent, strokeWidth)
            PieceType.ROOK -> drawRook(fill, stroke, accent, strokeWidth)
            PieceType.KNIGHT -> drawKnight(fill, stroke, accent, strokeWidth)
            PieceType.BISHOP -> drawBishop(fill, stroke, accent, strokeWidth)
            PieceType.QUEEN -> drawQueen(fill, stroke, accent, strokeWidth)
            PieceType.KING -> drawKing(fill, stroke, accent, strokeWidth)
        }
    }
}

private fun DrawScope.sx(v: Float): Float = v / 100f * size.width
private fun DrawScope.sy(v: Float): Float = v / 100f * size.height

private fun DrawScope.drawStyledPath(
    path: Path,
    fill: Color,
    stroke: Color,
    strokeWidth: Float
) {
    drawPath(path = path, color = fill)
    drawPath(
        path = path,
        color = stroke,
        style = Stroke(width = strokeWidth, cap = StrokeCap.Round, join = StrokeJoin.Round)
    )
}

private fun DrawScope.drawBase(fill: Color, stroke: Color, accent: Color, strokeWidth: Float) {
    drawRoundRect(
        color = fill,
        topLeft = Offset(sx(22f), sy(81f)),
        size = Size(sx(56f), sy(9f)),
        cornerRadius = CornerRadius(sx(3f), sy(3f))
    )
    drawRoundRect(
        color = stroke,
        topLeft = Offset(sx(22f), sy(81f)),
        size = Size(sx(56f), sy(9f)),
        cornerRadius = CornerRadius(sx(3f), sy(3f)),
        style = Stroke(width = strokeWidth)
    )
    drawLine(
        color = accent,
        start = Offset(sx(28f), sy(85.5f)),
        end = Offset(sx(72f), sy(85.5f)),
        strokeWidth = strokeWidth * 0.55f,
        cap = StrokeCap.Round
    )
}

private fun DrawScope.drawPawn(fill: Color, stroke: Color, accent: Color, sw: Float) {
    val body = Path().apply {
        moveTo(sx(29f), sy(81f))
        cubicTo(sx(30f), sy(64f), sx(38f), sy(52f), sx(41f), sy(45f))
        lineTo(sx(59f), sy(45f))
        cubicTo(sx(62f), sy(52f), sx(70f), sy(64f), sx(71f), sy(81f))
        close()
    }
    drawStyledPath(body, fill, stroke, sw)

    // Collar
    val collar = Path().apply {
        moveTo(sx(35f), sy(45f))
        lineTo(sx(65f), sy(45f))
        lineTo(sx(62f), sy(40f))
        lineTo(sx(38f), sy(40f))
        close()
    }
    drawStyledPath(collar, fill, stroke, sw * 0.9f)

    // Head
    drawCircle(color = fill, radius = sx(14.5f), center = Offset(sx(50f), sy(28f)))
    drawCircle(
        color = stroke,
        radius = sx(14.5f),
        center = Offset(sx(50f), sy(28f)),
        style = Stroke(width = sw)
    )

    drawBase(fill, stroke, accent, sw)
}

private fun DrawScope.drawRook(fill: Color, stroke: Color, accent: Color, sw: Float) {
    val tower = Path().apply {
        // Battlements
        moveTo(sx(24f), sy(18f))
        lineTo(sx(34f), sy(18f))
        lineTo(sx(34f), sy(28f))
        lineTo(sx(43f), sy(28f))
        lineTo(sx(43f), sy(18f))
        lineTo(sx(57f), sy(18f))
        lineTo(sx(57f), sy(28f))
        lineTo(sx(66f), sy(28f))
        lineTo(sx(66f), sy(18f))
        lineTo(sx(76f), sy(18f))
        lineTo(sx(76f), sy(35f))
        lineTo(sx(67f), sy(43f))
        lineTo(sx(70f), sy(72f))
        lineTo(sx(75f), sy(81f))
        lineTo(sx(25f), sy(81f))
        lineTo(sx(30f), sy(72f))
        lineTo(sx(33f), sy(43f))
        lineTo(sx(24f), sy(35f))
        close()
    }
    drawStyledPath(tower, fill, stroke, sw)

    // Accent lines
    drawLine(stroke, Offset(sx(33f), sy(43f)), Offset(sx(67f), sy(43f)), strokeWidth = sw * 0.65f)
    drawLine(accent, Offset(sx(30f), sy(72f)), Offset(sx(70f), sy(72f)), strokeWidth = sw * 0.65f)

    drawBase(fill, stroke, accent, sw)
}

private fun DrawScope.drawKnight(fill: Color, stroke: Color, accent: Color, sw: Float) {
    val path = Path().apply {
        moveTo(sx(27f), sy(81f))
        cubicTo(sx(27f), sy(64f), sx(33f), sy(52f), sx(41f), sy(44f))
        // Chin / muzzle
        lineTo(sx(27f), sy(51f))
        cubicTo(sx(20f), sy(53f), sx(17f), sy(44f), sx(23f), sy(37f))
        lineTo(sx(38f), sy(22f))
        // Ear
        lineTo(sx(41f), sy(13f))
        lineTo(sx(50f), sy(19f))
        // Mane curve
        cubicTo(sx(68f), sy(20f), sx(78f), sy(38f), sx(74f), sy(81f))
        close()
    }
    drawStyledPath(path, fill, stroke, sw)

    // Eye & nostril
    drawCircle(color = stroke, radius = sx(3.2f), center = Offset(sx(43f), sy(29f)))
    drawCircle(color = stroke, radius = sx(2.2f), center = Offset(sx(27f), sy(42f)))

    // Mane detail
    val mane = Path().apply {
        moveTo(sx(54f), sy(26f))
        cubicTo(sx(66f), sy(32f), sx(69f), sy(48f), sx(64f), sy(74f))
    }
    drawPath(mane, color = accent, style = Stroke(width = sw * 0.6f, cap = StrokeCap.Round))

    drawBase(fill, stroke, accent, sw)
}

private fun DrawScope.drawBishop(fill: Color, stroke: Color, accent: Color, sw: Float) {
    // Top finial
    drawCircle(color = fill, radius = sx(5.5f), center = Offset(sx(50f), sy(14f)))
    drawCircle(
        color = stroke,
        radius = sx(5.5f),
        center = Offset(sx(50f), sy(14f)),
        style = Stroke(width = sw * 0.9f)
    )

    // Mitre & body
    val body = Path().apply {
        moveTo(sx(28f), sy(81f))
        cubicTo(sx(30f), sy(65f), sx(36f), sy(55f), sx(41f), sy(50f))
        cubicTo(sx(28f), sy(42f), sx(31f), sy(25f), sx(50f), sy(19f))
        cubicTo(sx(69f), sy(25f), sx(72f), sy(42f), sx(59f), sy(50f))
        cubicTo(sx(64f), sy(55f), sx(70f), sy(65f), sx(72f), sy(81f))
        close()
    }
    drawStyledPath(body, fill, stroke, sw)

    // Collar line
    drawLine(stroke, Offset(sx(37f), sy(51f)), Offset(sx(63f), sy(51f)), strokeWidth = sw * 0.8f, cap = StrokeCap.Round)

    // Cross slash on mitre
    drawLine(stroke, Offset(sx(50f), sy(28f)), Offset(sx(50f), sy(42f)), strokeWidth = sw * 0.85f, cap = StrokeCap.Round)
    drawLine(stroke, Offset(sx(43f), sy(35f)), Offset(sx(57f), sy(35f)), strokeWidth = sw * 0.85f, cap = StrokeCap.Round)

    drawBase(fill, stroke, accent, sw)
}

private fun DrawScope.drawQueen(fill: Color, stroke: Color, accent: Color, sw: Float) {
    val crown = Path().apply {
        moveTo(sx(28f), sy(81f))
        lineTo(sx(24f), sy(68f))
        lineTo(sx(17f), sy(31f))
        lineTo(sx(34f), sy(49f))
        lineTo(sx(36f), sy(23f))
        lineTo(sx(46f), sy(46f))
        lineTo(sx(50f), sy(19f))
        lineTo(sx(54f), sy(46f))
        lineTo(sx(64f), sy(23f))
        lineTo(sx(66f), sy(49f))
        lineTo(sx(83f), sy(31f))
        lineTo(sx(76f), sy(68f))
        lineTo(sx(72f), sy(81f))
        close()
    }
    drawStyledPath(crown, fill, stroke, sw)

    // Crown jewels
    val tips = listOf(
        Offset(sx(16f), sy(28f)),
        Offset(sx(35f), sy(20f)),
        Offset(sx(50f), sy(16f)),
        Offset(sx(65f), sy(20f)),
        Offset(sx(84f), sy(28f))
    )
    for (tip in tips) {
        drawCircle(color = fill, radius = sx(4.2f), center = tip)
        drawCircle(color = stroke, radius = sx(4.2f), center = tip, style = Stroke(width = sw * 0.8f))
    }

    drawLine(stroke, Offset(sx(26f), sy(70f)), Offset(sx(74f), sy(70f)), strokeWidth = sw * 0.7f, cap = StrokeCap.Round)
    drawBase(fill, stroke, accent, sw)
}

private fun DrawScope.drawKing(fill: Color, stroke: Color, accent: Color, sw: Float) {
    // Cross on top
    drawLine(stroke, Offset(sx(50f), sy(8f)), Offset(sx(50f), sy(28f)), strokeWidth = sw * 1.15f, cap = StrokeCap.Round)
    drawLine(stroke, Offset(sx(41f), sy(16f)), Offset(sx(59f), sy(16f)), strokeWidth = sw * 1.15f, cap = StrokeCap.Round)

    // Crown lobes
    val body = Path().apply {
        moveTo(sx(28f), sy(81f))
        lineTo(sx(25f), sy(66f))
        cubicTo(sx(15f), sy(52f), sx(17f), sy(33f), sx(35f), sy(31f))
        cubicTo(sx(42f), sy(31f), sx(47f), sy(36f), sx(50f), sy(43f))
        cubicTo(sx(53f), sy(36f), sx(58f), sy(31f), sx(65f), sy(31f))
        cubicTo(sx(83f), sy(33f), sx(85f), sy(52f), sx(75f), sy(66f))
        lineTo(sx(72f), sy(81f))
        close()
    }
    drawStyledPath(body, fill, stroke, sw)

    // Center rib
    drawLine(stroke, Offset(sx(50f), sy(43f)), Offset(sx(50f), sy(66f)), strokeWidth = sw * 0.65f)
    drawLine(stroke, Offset(sx(27f), sy(67f)), Offset(sx(73f), sy(67f)), strokeWidth = sw * 0.75f, cap = StrokeCap.Round)
    drawBase(fill, stroke, accent, sw)
}
