package app.orubus.island.ui

import kotlin.math.roundToInt

internal val horizontalOffsetRange = -200..200
internal val verticalOffsetRange = -10..120

internal fun needsPlacementPreview(hideInApp: Boolean, enabled: Boolean, running: Boolean) =
    hideInApp || !enabled || !running

/** Horizontal offsets are physical coordinates, independent of reading direction. */
internal fun previewOffset(screen: Float, width: Int, padding: Int, requested: Int): Float {
    val room = ((screen - width) / 2f - padding).coerceAtLeast(0f)
    return requested.toFloat().coerceIn(-room, room)
}

internal data class CutoutBounds(val left: Int, val top: Int, val right: Int, val bottom: Int)
internal data class PlacementOffsets(val x: Int, val y: Int)

/** Only offer alignment for a single top cutout the current capsule can cover. */
internal fun cutoutPlacement(
    screenWidthPx: Int, screenHeightPx: Int, density: Float, safeTopPx: Int,
    bounds: List<CutoutBounds>, width: Int, height: Int, padding: Int, notch: Boolean,
): PlacementOffsets? {
    if (screenWidthPx <= 0 || screenHeightPx <= screenWidthPx || safeTopPx !in 1..screenHeightPx ||
        !density.isFinite() || density <= 0f) return null
    val camera = bounds.singleOrNull {
        it.left >= 0 && it.right > it.left && it.right <= screenWidthPx &&
            it.top >= 0 && it.bottom > it.top && it.bottom <= safeTopPx
    } ?: return null
    val screen = screenWidthPx / density
    val centerX = (camera.left + camera.right.toFloat()) / (2f * density)
    val centerY = (camera.top + camera.bottom.toFloat()) / (2f * density)
    val desired = (centerX - screen / 2f).roundToInt().coerceIn(horizontalOffsetRange)
    val x = previewOffset(screen, width, padding, desired).toInt()
    val y = if (notch) 0 else (centerY - height / 2f).roundToInt().coerceIn(verticalOffsetRange)
    val left = (screen - width) / 2f + x
    if (left > camera.left / density || left + width < camera.right / density ||
        y > camera.top / density || y + height < camera.bottom / density) return null
    return PlacementOffsets(x, y)
}
