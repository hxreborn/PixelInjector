package eu.hxreborn.pixelinjector.ui.util

import android.graphics.RenderEffect
import android.graphics.RuntimeShader
import androidx.compose.animation.core.Animatable
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.GraphicsLayerScope
import androidx.compose.ui.graphics.asComposeRenderEffect

private const val SHEEN_AGSL = """
uniform shader content;
uniform float2 size;
uniform float progress;

half4 main(float2 coord) {
    half4 color = content.eval(coord);
    float slant = size.y * 0.35;
    float band = (coord.x + coord.y * 0.35) / (size.x + slant);
    float center = progress * 1.4 - 0.2;
    float glow = smoothstep(0.18, 0.0, abs(band - center));
    half lift = half(glow * 0.14) * color.a;
    return half4(min(color.rgb + half3(lift), half3(color.a)), color.a);
}
"""

@Composable
fun rememberSheenLayer(): GraphicsLayerScope.() -> Unit {
    var played by rememberSaveable { mutableStateOf(false) }
    val progress = remember { Animatable(if (played) 1f else 0f) }
    val sweep = MaterialTheme.motionScheme.slowEffectsSpec<Float>()
    LaunchedEffect(Unit) {
        if (played) return@LaunchedEffect
        progress.animateTo(1f, sweep)
        played = true
    }
    val shader = remember { RuntimeShader(SHEEN_AGSL) }
    return remember(shader, progress) {
        {
            val swept = progress.value
            renderEffect =
                if (swept < 1f) {
                    shader.setFloatUniform("size", size.width, size.height)
                    shader.setFloatUniform("progress", swept)
                    RenderEffect.createRuntimeShaderEffect(shader, "content").asComposeRenderEffect()
                } else {
                    null
                }
        }
    }
}
