package com.example.mioncena.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.BoxWithConstraintsScope
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.example.mioncena.ui.theme.LineaCancha
import com.example.mioncena.ui.theme.PastoA
import com.example.mioncena.ui.theme.PastoB

/** Proporción ancho/alto de la cancha (68 m x 105 m más un pequeño margen). */
const val FIELD_RATIO = 0.671f

/** Margen alrededor de las líneas, como fracción del ancho. */
private const val PAD_FRACTION = 0.05f

/**
 * Cancha de fútbol 11 vertical (portería propia abajo).
 * El [content] se dibuja encima, y puede usar maxWidth/maxHeight para colocar a los jugadores.
 */
@Composable
fun SoccerField(
    modifier: Modifier = Modifier,
    content: @Composable BoxWithConstraintsScope.() -> Unit = {}
) {
    val shape = RoundedCornerShape(14.dp)
    BoxWithConstraints(
        modifier
            .aspectRatio(FIELD_RATIO)
            .shadow(6.dp, shape)
            .clip(shape)
            .background(PastoA)
    ) {
        Canvas(Modifier.fillMaxSize()) { drawPitch() }
        content()
    }
}

private fun DrawScope.drawPitch() {
    // Franjas del pasto
    val stripes = 14
    val stripeH = size.height / stripes
    for (i in 0 until stripes) {
        drawRect(
            color = if (i % 2 == 0) PastoA else PastoB,
            topLeft = Offset(0f, i * stripeH),
            size = Size(size.width, stripeH + 1f)
        )
    }

    val pad = size.width * PAD_FRACTION
    val left = pad
    val top = pad
    val right = size.width - pad
    val bottom = size.height - pad
    val fw = right - left
    val fh = bottom - top
    val sx = fw / 68f          // pixeles por metro (ancho)
    val sy = fh / 105f         // pixeles por metro (largo)
    val line = LineaCancha
    val strokePx = 2.dp.toPx()
    val stroke = Stroke(width = strokePx)
    val cx = left + fw / 2f
    val cy = top + fh / 2f

    // Contorno, medio campo y círculo central
    drawRect(line, topLeft = Offset(left, top), size = Size(fw, fh), style = stroke)
    drawLine(line, Offset(left, cy), Offset(right, cy), strokeWidth = strokePx)
    drawCircle(line, radius = 9.15f * sx, center = Offset(cx, cy), style = stroke)
    drawCircle(line, radius = 3.dp.toPx(), center = Offset(cx, cy))

    // Áreas de las dos porterías
    for (isTop in listOf(true, false)) {
        val dir = if (isTop) 1f else -1f
        val baseY = if (isTop) top else bottom

        val paW = 40.32f * sx
        val paH = 16.5f * sy
        drawRect(
            line, topLeft = Offset(cx - paW / 2, if (isTop) top else bottom - paH),
            size = Size(paW, paH), style = stroke
        )

        val gaW = 18.32f * sx
        val gaH = 5.5f * sy
        drawRect(
            line, topLeft = Offset(cx - gaW / 2, if (isTop) top else bottom - gaH),
            size = Size(gaW, gaH), style = stroke
        )

        val spot = Offset(cx, baseY + dir * 11f * sy)
        drawCircle(line, radius = 2.5.dp.toPx(), center = spot)

        // Media luna del área
        val r = 9.15f * sx
        drawArc(
            color = line,
            startAngle = if (isTop) 36.87f else 216.87f,
            sweepAngle = 106.26f,
            useCenter = false,
            topLeft = Offset(spot.x - r, spot.y - r),
            size = Size(2 * r, 2 * r),
            style = stroke
        )

        // Portería
        val gW = 7.32f * sx
        val gD = pad * 0.7f
        drawRect(
            line, topLeft = Offset(cx - gW / 2, if (isTop) top - gD else bottom),
            size = Size(gW, gD), style = Stroke(width = strokePx * 1.4f)
        )
    }

    // Banderines de esquina
    val cr = 1.5f * sx
    val cornerSize = Size(2 * cr, 2 * cr)
    drawArc(line, 0f, 90f, false, Offset(left - cr, top - cr), cornerSize, style = stroke)
    drawArc(line, 90f, 90f, false, Offset(right - cr, top - cr), cornerSize, style = stroke)
    drawArc(line, 270f, 90f, false, Offset(left - cr, bottom - cr), cornerSize, style = stroke)
    drawArc(line, 180f, 90f, false, Offset(right - cr, bottom - cr), cornerSize, style = stroke)
}
