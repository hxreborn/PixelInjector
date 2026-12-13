package eu.hxreborn.pixelinjector.ui.component

import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.toPath
import androidx.compose.ui.geometry.center
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Matrix
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.graphics.shapes.Morph
import androidx.graphics.shapes.RoundedPolygon
import kotlin.math.floor
import kotlin.math.max

internal const val COOKIE_SPIN_MS = 8_000
internal const val FULL_TURN = 360f

class PolygonRing private constructor(
    private val morphs: List<Morph>,
    private val scaleFactor: Float,
) {
    constructor(polygons: List<RoundedPolygon>) : this(buildMorphs(polygons), rotationSafeScale(polygons))

    private val path = Path()
    private val scaleMatrix = Matrix()

    val size: Int get() = morphs.size

    fun shareMorphs() = PolygonRing(morphs, scaleFactor)

    @OptIn(ExperimentalMaterial3ExpressiveApi::class)
    fun draw(
        scope: DrawScope,
        progress: Float,
        color: Color,
        turnDegreesPerStep: Float = 0f,
    ) = with(scope) {
        val whole = floor(progress)
        val morph = morphs[Math.floorMod(whole.toInt(), morphs.size)]
        morph.toPath(progress - whole, path)
        scaleMatrix.reset()
        scaleMatrix.scale(x = size.width * scaleFactor, y = size.height * scaleFactor)
        path.transform(scaleMatrix)
        path.translate(size.center - path.getBounds().center)
        rotate(progress * turnDegreesPerStep) { drawPath(path, color) }
    }
}

private fun buildMorphs(polygons: List<RoundedPolygon>): List<Morph> =
    polygons.indices.map { Morph(polygons[it].normalized(), polygons[(it + 1) % polygons.size].normalized()) }

private fun rotationSafeScale(polygons: List<RoundedPolygon>): Float {
    val bounds = FloatArray(4)
    val maxBounds = FloatArray(4)
    return polygons.minOf { polygon ->
        polygon.calculateBounds(bounds)
        polygon.calculateMaxBounds(maxBounds)
        max((bounds[2] - bounds[0]) / (maxBounds[2] - maxBounds[0]), (bounds[3] - bounds[1]) / (maxBounds[3] - maxBounds[1]))
    }
}
