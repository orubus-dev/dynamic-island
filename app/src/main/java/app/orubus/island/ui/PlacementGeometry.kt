package app.orubus.island.ui

internal fun needsPlacementPreview(hideInApp: Boolean, enabled: Boolean, running: Boolean) =
    hideInApp || !enabled || !running

/** Horizontal offsets are physical coordinates, independent of reading direction. */
internal fun previewOffset(screen: Float, width: Int, padding: Int, requested: Int): Float {
    val room = ((screen - width) / 2f - padding).coerceAtLeast(0f)
    return requested.toFloat().coerceIn(-room, room)
}
