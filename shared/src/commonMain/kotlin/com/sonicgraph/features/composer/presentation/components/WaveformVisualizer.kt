package com.sonicgraph.features.composer.presentation.components

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke

@Composable
fun WaveformVisualizer(
    buffer: FloatArray,
    modifier: Modifier = Modifier,
    strokeWidth: Float = 4f,
    brush: Brush? = null,
    color: Color = Color.Unspecified
) {
    Canvas(modifier = modifier) {
        if (buffer.isEmpty()) return@Canvas

        val path = Path()
        val width = size.width
        val height = size.height
        val midY = height / 2f

        val step = 10 // Draw every 10th sample to improve performance
        val filteredBufferSize = buffer.size / step
        val stepX = width / filteredBufferSize.toFloat()

        path.moveTo(0f, midY)

        for (i in 0 until filteredBufferSize) {
            val index = i * step
            if (index < buffer.size) {
                val x = i * stepX
                val y = midY - (buffer[index] * midY)
                path.lineTo(x, y)
            }
        }

        if (brush != null) {
            drawPath(
                path = path,
                brush = brush,
                style = Stroke(width = strokeWidth)
            )
        } else {
            drawPath(
                path = path,
                color = color,
                style = Stroke(width = strokeWidth)
            )
        }
    }
}
