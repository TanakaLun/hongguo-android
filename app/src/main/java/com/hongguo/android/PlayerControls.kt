package com.hongguo.android

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import top.yukonga.miuix.kmp.basic.Slider
import top.yukonga.miuix.kmp.basic.SliderDefaults

internal val PlaybackSpeeds = listOf(.5f, .75f, 1f, 1.25f, 1.5f, 2f, 2.5f, 3f)

internal fun playbackSpeedLabel(speed: Float): String = "${speed.toString().removeSuffix(".0")}×"

internal val PlaybackQualities = listOf("", "480p", "720p", "1080p")

internal fun playbackQualityLabel(quality: String): String = quality.ifEmpty { "自动" }

/** Notice when a manually chosen quality had to fall back to a nearby available track. */
internal fun qualityFallbackNotice(requested: String, actualDefinition: String): String? {
    if (requested.isEmpty() || actualDefinition.isBlank()) return null
    val wantedPx = com.hongguo.api.service.AppSource.pixelsOf(requested)
    val actualPx = com.hongguo.api.service.AppSource.pixelsOf(actualDefinition)
    if (wantedPx <= 0 || actualPx <= 0 || kotlin.math.abs(actualPx - wantedPx) <= 48) return null
    val display = if (actualDefinition.matches(Regex("\\d+"))) "${actualDefinition}p" else actualDefinition
    return "本集无 $requested，已自动切换为 $display"
}

/** One track owns all three progress layers, aligned to the slider's circular thumb. */
@Composable
internal fun PlayerSeekBar(
    value: Float,
    bufferedFraction: Float,
    onValueChange: (Float) -> Unit,
    onValueChangeFinished: () -> Unit,
    enabled: Boolean,
    modifier: Modifier = Modifier,
) {
    Box(modifier.fillMaxWidth().height(48.dp), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxWidth().height(4.dp)) {
            val cornerRadius = CornerRadius(size.height / 2)
            drawRoundRect(Color.White.copy(alpha = .2f), cornerRadius = cornerRadius)
            drawRoundRect(
                Color.White.copy(alpha = if (enabled) .42f else .18f),
                size = Size(size.width * bufferedFraction.coerceIn(0f, 1f), size.height),
                cornerRadius = cornerRadius,
            )
        }
        Slider(
            value = value.coerceIn(0f, 1f),
            onValueChange = onValueChange,
            onValueChangeFinished = onValueChangeFinished,
            enabled = enabled,
            modifier = Modifier.fillMaxSize(),
            height = 48.dp,
            colors = SliderDefaults.sliderColors(
                foregroundColor = if (enabled) Orange else Color.White.copy(alpha = .3f),
                backgroundColor = Color.Transparent,
                thumbColor = Color.White,
                disabledThumbColor = Color.White.copy(alpha = .35f),
            ),
        )
    }
}
