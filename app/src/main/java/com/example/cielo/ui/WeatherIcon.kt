package com.example.cielo.ui

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import com.example.cielo.domain.WeatherCondition
import com.example.cielo.ui.theme.CloudWhite
import com.example.cielo.ui.theme.Lavender
import com.example.cielo.ui.theme.SunYellow

private val CloudGrey = Color(0xFFB8BED6)
private val StormGrey = Color(0xFF8C92AC)

/**
 * Icono propio dibujado con formas simples (sin librerías de iconos).
 * Es decorativo: el texto del estado del cielo ya va al lado, así que
 * no lleva contentDescription.
 */
@Composable
fun WeatherIcon(condition: WeatherCondition, modifier: Modifier = Modifier) {
    Canvas(modifier) {
        when (condition) {
            WeatherCondition.CLEAR -> sun(center, size.minDimension / 2)
            WeatherCondition.PARTLY_CLOUDY -> {
                sun(Offset(size.width * 0.62f, size.height * 0.38f), size.minDimension * 0.36f)
                cloud(CloudWhite)
            }
            WeatherCondition.CLOUDY, WeatherCondition.UNKNOWN -> cloud(CloudGrey)
            WeatherCondition.FOG -> fog()
            WeatherCondition.DRIZZLE -> { cloud(CloudGrey); drops(count = 2) }
            WeatherCondition.RAIN -> { cloud(CloudGrey); drops(count = 3) }
            WeatherCondition.SNOW -> { cloud(CloudGrey); flakes() }
            WeatherCondition.STORM -> { cloud(StormGrey); bolt() }
        }
    }
}

private fun DrawScope.sun(c: Offset, r: Float) = drawCircle(SunYellow, r, c)

/** Nube: tres círculos y una base redondeada, como en el diseño. */
private fun DrawScope.cloud(color: Color) {
    val w = size.width
    val h = size.height
    drawCircle(color, w * 0.17f, Offset(w * 0.36f, h * 0.55f))
    drawCircle(color, w * 0.22f, Offset(w * 0.58f, h * 0.47f))
    drawRoundRect(
        color = color,
        topLeft = Offset(w * 0.12f, h * 0.52f),
        size = Size(w * 0.76f, h * 0.24f),
        cornerRadius = androidx.compose.ui.geometry.CornerRadius(h * 0.12f),
    )
}

private fun DrawScope.drops(count: Int) {
    val w = size.width
    val h = size.height
    repeat(count) { i ->
        val x = w * (0.32f + i * 0.18f)
        drawLine(Lavender, Offset(x, h * 0.82f), Offset(x - w * 0.04f, h * 0.95f), w * 0.05f, StrokeCap.Round)
    }
}

private fun DrawScope.flakes() {
    val w = size.width
    val h = size.height
    repeat(3) { i -> drawCircle(Lavender, w * 0.035f, Offset(w * (0.32f + i * 0.18f), h * 0.88f)) }
}

private fun DrawScope.bolt() {
    val w = size.width
    val h = size.height
    val path = Path().apply {
        moveTo(w * 0.52f, h * 0.70f)
        lineTo(w * 0.42f, h * 0.86f)
        lineTo(w * 0.52f, h * 0.86f)
        lineTo(w * 0.46f, h * 1.0f)
        lineTo(w * 0.62f, h * 0.80f)
        lineTo(w * 0.52f, h * 0.80f)
        close()
    }
    drawPath(path, SunYellow)
}

private fun DrawScope.fog() {
    val w = size.width
    val h = size.height
    repeat(3) { i ->
        val y = h * (0.35f + i * 0.17f)
        drawLine(CloudGrey, Offset(w * 0.15f, y), Offset(w * 0.85f, y), h * 0.08f, StrokeCap.Round)
    }
}
