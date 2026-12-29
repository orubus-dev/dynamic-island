package app.orubus.island.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.absoluteOffset
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import app.orubus.island.core.IslandBus
import app.orubus.island.data.SettingsRepo
import app.orubus.island.island.CalibrationRed
import app.orubus.island.island.ISLAND_PAD_DP
import app.orubus.island.island.islandShape

/** An in-app silhouette gives live feedback without exposing hidden notifications. */
@Composable
internal fun PlacementPreview(calibrating: Boolean) {
    val s by SettingsRepo.state.collectAsState()
    val running by IslandBus.serviceRunning.collectAsState()
    if (!needsPlacementPreview(s.hideWhileForeground, s.enabled, running)) return

    BoxWithConstraints(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        val width = s.width.dp
        val height = s.height.dp
        val shape = islandShape(s.radiusSmall.dp.coerceAtMost(height / 2), s)
        val offset = previewOffset(maxWidth.value, s.width, ISLAND_PAD_DP, s.offsetX)
        val fill = if (calibrating) CalibrationRed else Color(s.color)
        val stroke = when {
            calibrating -> Modifier.border(2.dp, Color.White, shape)
            s.outline && s.borderSmall -> Modifier.border(s.outlineWidth.dp, Color(s.outlineColor), shape)
            // The default black fill otherwise blends into the settings background.
            else -> Modifier.border(1.dp, Color.White.copy(alpha = 0.30f), shape)
        }
        Box(
            Modifier
                .absoluteOffset(x = offset.dp, y = s.topOffset.dp)
                .size(width, height)
                .background(fill, shape)
                .then(stroke),
        )
    }
}
