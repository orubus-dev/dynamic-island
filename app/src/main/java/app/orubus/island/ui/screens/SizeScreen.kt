package app.orubus.island.ui.screens

import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.OpenInFull
import androidx.compose.material.icons.rounded.RoundedCorner
import androidx.compose.material.icons.rounded.AspectRatio
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Height
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.Straighten
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.orubus.island.core.IslandBus
import app.orubus.island.core.tr
import app.orubus.island.data.IslandSettings
import app.orubus.island.data.SettingsRepo
import app.orubus.island.island.ISLAND_PAD_DP
import app.orubus.island.island.rememberHaptic
import app.orubus.island.ui.CutoutBounds
import app.orubus.island.ui.Group
import app.orubus.island.ui.GroupStepSlider
import app.orubus.island.ui.GroupToggle
import app.orubus.island.ui.Page
import app.orubus.island.ui.PillAction
import app.orubus.island.ui.PlacementOffsets
import app.orubus.island.ui.Pos
import app.orubus.island.ui.Tile
import app.orubus.island.ui.Ui
import app.orubus.island.ui.cutoutPlacement
import app.orubus.island.ui.horizontalOffsetRange
import app.orubus.island.ui.verticalOffsetRange

@Composable
private fun cameraPlacement(s: IslandSettings): PlacementOffsets? {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.P) return null
    val root = LocalView.current.rootView
    val cutout = root.rootWindowInsets?.displayCutout ?: return null
    return cutoutPlacement(
        root.width, root.height, LocalDensity.current.density, cutout.safeInsetTop,
        cutout.boundingRects.map { CutoutBounds(it.left, it.top, it.right, it.bottom) },
        s.width, s.height, ISLAND_PAD_DP, s.notch,
    )
}

/**
 * Положение и размер острова: сдвиг по горизонтали, отступ сверху, ширина и высота пустой капсулы.
 * Пока экран открыт, остров на телефоне красный с белым ободком — так видно, где он стоит
 * относительно камеры. «Сохранить» оставляет новые значения, «назад» возвращает прежние.
 */
@Composable
fun SizeScreen(onBack: () -> Unit) {
    val s by SettingsRepo.state.collectAsState()
    val original = remember { SettingsRepo.current }
    val haptic = rememberHaptic()
    val camera = cameraPlacement(s)

    DisposableEffect(Unit) {
        IslandBus.calibrating.value = true
        onDispose { IslandBus.calibrating.value = false }
    }

    val cancel = {
        SettingsRepo.update {
            withPlacement(original)
        }
        onBack()
    }
    BackHandler(onBack = cancel)

    fun set(block: IslandSettings.() -> IslandSettings) = SettingsRepo.update(block)

    Box(Modifier.fillMaxSize()) {
        Page(
            tr("Положение и размер", "Position and size"),
            onBack = cancel,
            action = {
                Box(
                    Modifier.size(48.dp).clip(CircleShape).background(Ui.Card).clickable {
                        val d = IslandSettings()
                        set { withPlacement(IslandSettings()) }
                    },
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.Rounded.Restore, tr("Сбросить", "Reset"), tint = Ui.Text)
                }
            },
        ) {
            if (camera != null) {
                PillAction(tr("Выровнять по камере", "Align to camera")) {
                    haptic()
                    // Leave the saved capsule height offset intact in notch mode.
                    set { copy(offsetX = camera.x, offsetY = if (notch) offsetY else camera.y) }
                }
            }
            Group {
                // Камера слева или справа — сдвиньте капсулу к ней; широкие плашки всё равно остаются на экране
                GroupStepSlider(
                    Pos.First, Icons.Rounded.SwapHoriz, tr("По горизонтали", "Horizontal"), s.offsetX, horizontalOffsetRange,
                    action = tr("Центр", "Center") to { set { copy(offsetX = 0) } }, color = Tile.Blue,
                ) { v -> set { copy(offsetX = v) } }
                if (!s.notch) {
                    GroupStepSlider(Pos.Middle, Icons.Rounded.SwapVert, tr("Отступ сверху", "Top offset"), s.offsetY, verticalOffsetRange, color = Tile.Indigo) { v ->
                        set { copy(offsetY = v) }
                    }
                }
                GroupToggle(
                    Pos.Last, Icons.Rounded.WaterDrop, tr("Как вырез", "Like a notch"),
                    tr("Для камеры-капли: остров прилегает к верху экрана и закрывает вырез",
                        "For a waterdrop camera: the island sits against the top of the screen and covers the notch"),
                    s.notch, color = Tile.Teal,
                ) { v -> set { copy(notch = v) } }
            }
            Spacer(Modifier.height(16.dp))
            Group {
                GroupStepSlider(Pos.First, Icons.Rounded.Straighten, tr("Ширина", "Width"), s.width, 70..170, color = Tile.Purple) { v ->
                    set { copy(width = v) }
                }
                GroupStepSlider(Pos.Last, Icons.Rounded.Height, tr("Высота", "Height"), s.height, 22..46, color = Tile.Pink) { v ->
                    set { copy(height = v) }
                }
            }

            // Раскрытый остров: своя высота, углы и ширина — «форма и размер большого острова»
            Spacer(Modifier.height(16.dp))
            Group {
                GroupStepSlider(
                    Pos.First, Icons.Rounded.OpenInFull, tr("Раскрытый: высота", "Expanded: height"),
                    s.bigHeight, 80..180, unit = "%", color = Tile.Blue,
                ) { v -> set { copy(bigHeight = v) } }
                GroupStepSlider(
                    Pos.Middle, Icons.Rounded.RoundedCorner, tr("Раскрытый: углы", "Expanded: corners"),
                    s.radiusBig, 12..56, color = Tile.Indigo,
                ) { v -> set { copy(radiusBig = v) } }
                GroupStepSlider(
                    Pos.Last, Icons.Rounded.AspectRatio, tr("Раскрытый: ширина", "Expanded: width"),
                    s.maxWidthPct, 60..100, unit = "%", color = Tile.Teal,
                ) { v -> set { copy(maxWidthPct = v) } }
            }
            Text(
                tr(
                    "Форма и размер раскрытого острова: высота плашек в процентах, скругление больших углов и до какой ширины экрана раскрывается",
                    "Shape and size of the expanded island: notice height in percent, the big corner radius and how far across the screen it opens",
                ),
                color = Ui.Sub.copy(alpha = 0.7f), fontSize = 12.sp,
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 8.dp),
            )
        }

        Row(
            Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 116.dp)
                .shadow(12.dp, CircleShape)
                .clip(CircleShape)
                .background(Ui.Primary)
                .clickable { haptic(); onBack() }
                .padding(horizontal = 30.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(Icons.Rounded.Check, null, tint = Ui.OnPrimary, modifier = Modifier.size(22.dp))
            Spacer(Modifier.width(8.dp))
            Text(tr("Сохранить", "Save"), color = Ui.OnPrimary, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}

/** Всё, что настраивается на этом экране, — из [from]: для «назад» и «Сбросить». */
private fun IslandSettings.withPlacement(from: IslandSettings) =
    copy(
        offsetX = from.offsetX, offsetY = from.offsetY, width = from.width, height = from.height, notch = from.notch,
        bigHeight = from.bigHeight, radiusBig = from.radiusBig, maxWidthPct = from.maxWidthPct,
    )
