package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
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
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.chess.ChessPiece
import com.example.chess.PieceColor
import com.example.chess.PieceType

@Composable
fun ChessPieceGraphic(
    piece: ChessPiece,
    modifier: Modifier = Modifier,
    size: Dp? = null
) {
    val sizedModifier = if (size != null) modifier.size(size) else modifier
    val fillColor = if (piece.color == PieceColor.WHITE) Color(0xFFFFFDF7) else Color(0xFF232B3B)
    val strokeColor = if (piece.color == PieceColor.WHITE) Color(0xFF232B3B) else Color(0xFF0E131D)
    val detailColor = if (piece.color == PieceColor.WHITE) Color(0xFF3E4B63) else Color(0xFFE6ECF5)
    val highlightColor = if (piece.color == PieceColor.WHITE) Color(0xFFEADBC0) else Color(0xFF3A465C)

    Canvas(modifier = sizedModifier) {
        val w = this.size.width
        val h = this.size.height
        val strokeW = (w * 0.052f).coerceAtLeast(1.8f)

        // Subtle drop shadow under base
        drawOval(
            color = Color.Black.copy(alpha = 0.18f),
            topLeft = Offset(w * 0.18f, h * 0.84f),
            size = Size(w * 0.64f, h * 0.10f)
        )

        when (piece.type) {
            PieceType.PAWN -> drawPawn(w, h, fillColor, strokeColor, highlightColor, strokeW)
            PieceType.ROOK -> drawRook(w, h, fillColor, strokeColor, highlightColor, detailColor, strokeW)
            PieceType.KNIGHT -> drawKnight(w, h, fillColor, strokeColor, highlightColor, detailColor, strokeW)
            PieceType.BISHOP -> drawBishop(w, h, fillColor, strokeColor, highlightColor, detailColor, strokeW)
            PieceType.QUEEN -> drawQueen(w, h, fillColor, strokeColor, highlightColor, detailColor, strokeW)
            PieceType.KING -> drawKing(w, h, fillColor, strokeColor, highlightColor, detailColor, strokeW)
        }
    }
}

private fun DrawScope.drawStandardBase(
    w: Float,
    h: Float,
    yTop: Float,
    fill: Color,
    stroke: Color,
    strokeW: Float,
    widthFactor: Float = 0.58f
) {
    val left = w * (1f - widthFactor) / 2f
    val rectW = w * widthFactor
    drawRoundRect(
        color = fill,
        topLeft = Offset(left, h * yTop),
        size = Size(rectW, h * (0.88f - yTop)),
        cornerRadius = CornerRadius(w * 0.06f, w * 0.06f)
    )
    drawRoundRect(
        color = stroke,
        topLeft = Offset(left, h * yTop),
        size = Size(rectW, h * (0.88f - yTop)),
        cornerRadius = CornerRadius(w * 0.06f, w * 0.06f),
        style = Stroke(width = strokeW)
    )
}

private fun DrawScope.drawPawn(
    w: Float,
    h: Float,
    fill: Color,
    stroke: Color,
    highlight: Color,
    strokeW: Float
) {
    // Body stem
    val body = Path().apply {
        moveTo(w * 0.38f, h * 0.44f)
        quadraticTo(w * 0.36f, h * 0.64f, w * 0.27f, h * 0.78f)
        lineTo(w * 0.73f, h * 0.78f)
        quadraticTo(w * 0.64f, h * 0.64f, w * 0.62f, h * 0.44f)
        close()
    }
    drawPath(body, color = fill)
    drawPath(body, color = stroke, style = Stroke(strokeW, join = StrokeJoin.Round))

    // Collar ring
    drawRoundRect(
        color = highlight,
        topLeft = Offset(w * 0.33f, h * 0.41f),
        size = Size(w * 0.34f, h * 0.07f),
        cornerRadius = CornerRadius(w * 0.04f, w * 0.04f)
    )
    drawRoundRect(
        color = stroke,
        topLeft = Offset(w * 0.33f, h * 0.41f),
        size = Size(w * 0.34f, h * 0.07f),
        cornerRadius = CornerRadius(w * 0.04f, w * 0.04f),
        style = Stroke(strokeW * 0.85f)
    )

    // Head circle
    drawCircle(color = fill, radius = w * 0.16f, center = Offset(w * 0.50f, h * 0.27f))
    drawCircle(color = stroke, radius = w * 0.16f, center = Offset(w * 0.50f, h * 0.27f), style = Stroke(strokeW))

    drawStandardBase(w, h, 0.76f, fill, stroke, strokeW, 0.54f)
}

private fun DrawScope.drawRook(
    w: Float,
    h: Float,
    fill: Color,
    stroke: Color,
    highlight: Color,
    detail: Color,
    strokeW: Float
) {
    // Tower body + battlements
    val path = Path().apply {
        moveTo(w * 0.26f, h * 0.16f)
        lineTo(w * 0.36f, h * 0.16f)
        lineTo(w * 0.36f, h * 0.24f)
        lineTo(w * 0.45f, h * 0.24f)
        lineTo(w * 0.45f, h * 0.16f)
        lineTo(w * 0.55f, h * 0.16f)
        lineTo(w * 0.55f, h * 0.24f)
        lineTo(w * 0.64f, h * 0.24f)
        lineTo(w * 0.64f, h * 0.16f)
        lineTo(w * 0.74f, h * 0.16f)
        lineTo(w * 0.74f, h * 0.34f)
        lineTo(w * 0.66f, h * 0.40f)
        lineTo(w * 0.69f, h * 0.76f)
        lineTo(w * 0.31f, h * 0.76f)
        lineTo(w * 0.34f, h * 0.40f)
        lineTo(w * 0.26f, h * 0.34f)
        close()
    }
    drawPath(path, color = fill)
    drawPath(path, color = stroke, style = Stroke(strokeW, join = StrokeJoin.Round))

    // Brick detail line
    drawLine(
        color = detail.copy(alpha = 0.55f),
        start = Offset(w * 0.34f, h * 0.40f),
        end = Offset(w * 0.66f, h * 0.40f),
        strokeWidth = strokeW * 0.8f
    )
    drawRoundRect(
        color = highlight,
        topLeft = Offset(w * 0.45f, h * 0.50f),
        size = Size(w * 0.10f, h * 0.15f),
        cornerRadius = CornerRadius(w * 0.04f, w * 0.04f)
    )

    drawStandardBase(w, h, 0.76f, fill, stroke, strokeW, 0.60f)
}

private fun DrawScope.drawKnight(
    w: Float,
    h: Float,
    fill: Color,
    stroke: Color,
    highlight: Color,
    detail: Color,
    strokeW: Float
) {
    val horse = Path().apply {
        moveTo(w * 0.27f, h * 0.77f)
        quadraticTo(w * 0.28f, h * 0.54f, w * 0.40f, h * 0.44f)
        lineTo(w * 0.26f, h * 0.46f)
        quadraticTo(w * 0.19f, h * 0.42f, w * 0.23f, h * 0.33f)
        lineTo(w * 0.39f, h * 0.21f)
        lineTo(w * 0.41f, h * 0.12f)
        lineTo(w * 0.50f, h * 0.18f)
        quadraticTo(w * 0.71f, h * 0.20f, w * 0.75f, h * 0.46f)
        quadraticTo(w * 0.77f, h * 0.64f, w * 0.71f, h * 0.77f)
        close()
    }
    drawPath(horse, color = fill)
    drawPath(horse, color = stroke, style = Stroke(strokeW, join = StrokeJoin.Round))

    // Mane stripe
    val mane = Path().apply {
        moveTo(w * 0.52f, h * 0.22f)
        quadraticTo(w * 0.67f, h * 0.28f, w * 0.69f, h * 0.62f)
    }
    drawPath(mane, color = highlight, style = Stroke(strokeW * 1.4f, cap = StrokeCap.Round))

    // Eye & nostril
    drawCircle(color = detail, radius = w * 0.036f, center = Offset(w * 0.42f, h * 0.29f))
    drawCircle(color = detail, radius = w * 0.024f, center = Offset(w * 0.28f, h * 0.38f))

    drawStandardBase(w, h, 0.76f, fill, stroke, strokeW, 0.60f)
}

private fun DrawScope.drawBishop(
    w: Float,
    h: Float,
    fill: Color,
    stroke: Color,
    highlight: Color,
    detail: Color,
    strokeW: Float
) {
    // Top finial orb
    drawCircle(color = fill, radius = w * 0.06f, center = Offset(w * 0.50f, h * 0.15f))
    drawCircle(color = stroke, radius = w * 0.06f, center = Offset(w * 0.50f, h * 0.15f), style = Stroke(strokeW * 0.85f))

    // Mitre head + body
    val body = Path().apply {
        moveTo(w * 0.50f, h * 0.20f)
        quadraticTo(w * 0.70f, h * 0.34f, w * 0.62f, h * 0.54f)
        lineTo(w * 0.69f, h * 0.76f)
        lineTo(w * 0.31f, h * 0.76f)
        lineTo(w * 0.38f, h * 0.54f)
        quadraticTo(w * 0.30f, h * 0.34f, w * 0.50f, h * 0.20f)
        close()
    }
    drawPath(body, color = fill)
    drawPath(body, color = stroke, style = Stroke(strokeW, join = StrokeJoin.Round))

    // Diagonal bishop sash cut
    drawLine(
        color = detail,
        start = Offset(w * 0.43f, h * 0.35f),
        end = Offset(w * 0.57f, h * 0.45f),
        strokeWidth = strokeW,
        cap = StrokeCap.Round
    )
    drawRoundRect(
        color = highlight,
        topLeft = Offset(w * 0.35f, h * 0.53f),
        size = Size(w * 0.30f, h * 0.06f),
        cornerRadius = CornerRadius(w * 0.03f, w * 0.03f)
    )

    drawStandardBase(w, h, 0.76f, fill, stroke, strokeW, 0.60f)
}

private fun DrawScope.drawQueen(
    w: Float,
    h: Float,
    fill: Color,
    stroke: Color,
    highlight: Color,
    detail: Color,
    strokeW: Float
) {
    val crown = Path().apply {
        moveTo(w * 0.30f, h * 0.76f)
        lineTo(w * 0.19f, h * 0.30f)
        lineTo(w * 0.36f, h * 0.47f)
        lineTo(w * 0.39f, h * 0.21f)
        lineTo(w * 0.50f, h * 0.44f)
        lineTo(w * 0.61f, h * 0.21f)
        lineTo(w * 0.64f, h * 0.47f)
        lineTo(w * 0.81f, h * 0.30f)
        lineTo(w * 0.70f, h * 0.76f)
        close()
    }
    drawPath(crown, color = fill)
    drawPath(crown, color = stroke, style = Stroke(strokeW, join = StrokeJoin.Round))

    // Crown jewels on tips
    val tips = listOf(
        Offset(w * 0.19f, h * 0.26f),
        Offset(w * 0.39f, h * 0.17f),
        Offset(w * 0.61f, h * 0.17f),
        Offset(w * 0.81f, h * 0.26f)
    )
    for (tip in tips) {
        drawCircle(color = Color(0xFFE5A12B), radius = w * 0.045f, center = tip)
        drawCircle(color = stroke, radius = w * 0.045f, center = tip, style = Stroke(strokeW * 0.75f))
    }

    drawLine(
        color = detail.copy(alpha = 0.5f),
        start = Offset(w * 0.31f, h * 0.66f),
        end = Offset(w * 0.69f, h * 0.66f),
        strokeWidth = strokeW * 0.8f
    )
    drawStandardBase(w, h, 0.76f, fill, stroke, strokeW, 0.62f)
}

private fun DrawScope.drawKing(
    w: Float,
    h: Float,
    fill: Color,
    stroke: Color,
    highlight: Color,
    detail: Color,
    strokeW: Float
) {
    // Royal Cross on top
    drawLine(
        color = stroke,
        start = Offset(w * 0.50f, h * 0.10f),
        end = Offset(w * 0.50f, h * 0.29f),
        strokeWidth = strokeW * 1.4f,
        cap = StrokeCap.Round
    )
    drawLine(
        color = stroke,
        start = Offset(w * 0.40f, h * 0.18f),
        end = Offset(w * 0.60f, h * 0.18f),
        strokeWidth = strokeW * 1.4f,
        cap = StrokeCap.Round
    )

    // Crown dome
    val body = Path().apply {
        moveTo(w * 0.31f, h * 0.76f)
        lineTo(w * 0.23f, h * 0.42f)
        quadraticTo(w * 0.24f, h * 0.27f, w * 0.42f, h * 0.31f)
        quadraticTo(w * 0.50f, h * 0.23f, w * 0.58f, h * 0.31f)
        quadraticTo(w * 0.76f, h * 0.27f, w * 0.77f, h * 0.42f)
        lineTo(w * 0.69f, h * 0.76f)
        close()
    }
    drawPath(body, color = fill)
    drawPath(body, color = stroke, style = Stroke(strokeW, join = StrokeJoin.Round))

    drawLine(
        color = detail.copy(alpha = 0.55f),
        start = Offset(w * 0.31f, h * 0.62f),
        end = Offset(w * 0.69f, h * 0.62f),
        strokeWidth = strokeW * 0.9f
    )
    drawCircle(
        color = Color(0xFFE5A12B),
        radius = w * 0.042f,
        center = Offset(w * 0.50f, h * 0.46f)
    )
    drawStandardBase(w, h, 0.76f, fill, stroke, strokeW, 0.62f)
}
