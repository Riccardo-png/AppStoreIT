package top.app.market.ui.component.blur

import top.app.market.ui.miuix.isDark
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import top.app.market.ui.theme.LocalEnableBlur
import top.yukonga.miuix.kmp.blur.Backdrop
import top.yukonga.miuix.kmp.blur.BlendColorEntry
import top.yukonga.miuix.kmp.blur.BlurColors
import top.yukonga.miuix.kmp.blur.LayerBackdrop
import top.yukonga.miuix.kmp.blur.ProgressiveBlur
import top.yukonga.miuix.kmp.material.isRuntimeShaderSupported
import top.yukonga.miuix.kmp.blur.progressiveTextureBlur
import top.yukonga.miuix.kmp.blur.rememberLayerBackdrop
import top.yukonga.miuix.kmp.blur.textureBlur
import top.yukonga.miuix.kmp.theme.MiuixTheme

/** 當前頁面的背景錄製層，由各頁面 Scaffold 提供給同頁 OverlayDialog / OverlayBottomSheet 使用。 */
val LocalPageBackdrop = staticCompositionLocalOf<LayerBackdrop?> { null }

@Composable
fun Modifier.defaultBlurEffect(
    backdrop: LayerBackdrop,
): Modifier = this.textureBlur(
    backdrop = backdrop,
    shape = RectangleShape,
    blurRadius = 25f,
    colors = BlurColors(
        blendColors = listOf(
            BlendColorEntry(color = MiuixTheme.colorScheme.surface.copy(0.8f)),
        ),
    ),
)

@Composable
fun Modifier.progressiveBarBlur(
    backdrop: LayerBackdrop,
): Modifier = this.progressiveTextureBlur(
    backdrop = backdrop,
    shape = RectangleShape,
    blurRadius = 10f,
    gradient = ProgressiveBlur.Top.copy(curve = 2.2f),
    colors = BlurColors(
        blendColors = listOf(
            BlendColorEntry(color = MiuixTheme.colorScheme.surface.copy(0.3f)),
        ),
    ),
)

@Composable
fun Modifier.progressiveBottomBarBlur(
    backdrop: LayerBackdrop,
): Modifier = this.progressiveTextureBlur(
    backdrop = backdrop,
    shape = RectangleShape,
    blurRadius = 10f,
    gradient = ProgressiveBlur.Bottom.copy(curve = 2.2f),
    colors = BlurColors(
        blendColors = listOf(
            BlendColorEntry(color = MiuixTheme.colorScheme.surface.copy(0.3f)),
        ),
    ),
)

@Composable
fun rememberBlurEnabled(): State<Boolean> {
    val enabled = LocalEnableBlur.current
    return remember(enabled) { mutableStateOf(enabled && isRuntimeShaderSupported()) }
}

@Composable
fun rememberBlurBackdrop(): LayerBackdrop? {
    if (!rememberBlurEnabled().value || !isRuntimeShaderSupported()) return null
    val surfaceColor = MiuixTheme.colorScheme.surface
    return rememberLayerBackdrop(backgroundColor = surfaceColor)
}

@Composable
fun BlurredBar(
    backdrop: LayerBackdrop?,
    blurActive: Boolean = rememberBlurEnabled().value,
    content: @Composable () -> Unit,
) {
    Box(
        modifier = if (blurActive && backdrop != null) {
            Modifier.defaultBlurEffect(backdrop)
        } else {
            Modifier
        },
    ) {
        content()
    }
}
