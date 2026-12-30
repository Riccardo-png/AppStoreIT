package top.app.market.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import top.yukonga.miuix.kmp.basic.CardDefaults
import top.yukonga.miuix.kmp.basic.DividerDefaults
import top.yukonga.miuix.kmp.basic.HorizontalDivider
import top.yukonga.miuix.kmp.squircle.squircleSurface
import top.yukonga.miuix.kmp.theme.LocalContentColor

/**
 * 將大型 LazyColumn 項目切分成單列卡片切片，維持虛擬化效能的同時視覺上讀起來像一張整卡。
 * 對齊標準 16.dp 頁邊距與行間 `0.33.dp` 分割線。
 */
@Composable
fun CardSegmentContainer(
    isFirst: Boolean,
    isLast: Boolean,
    modifier: Modifier = Modifier,
    horizontalPadding: Dp = PageHorizontalPadding,
    showDivider: Boolean = !isLast,
    dividerStartPadding: Dp = 16.dp,
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors = CardDefaults.defaultColors()
    val topCorner = if (isFirst) CardDefaults.CornerRadius else 0.dp
    val bottomCorner = if (isLast) CardDefaults.CornerRadius else 0.dp
    val surfaceModifier = if (topCorner == 0.dp && bottomCorner == 0.dp) {
        Modifier.background(colors.color)
    } else {
        Modifier.squircleSurface(colors.color, topCorner, topCorner, bottomCorner, bottomCorner)
    }
    CompositionLocalProvider(LocalContentColor provides colors.contentColor) {
        Column(
            modifier = modifier
                .fillMaxWidth()
                .padding(horizontal = horizontalPadding)
                .then(surfaceModifier),
        ) {
            content()
            if (showDivider) {
                HorizontalDivider(
                    modifier = Modifier.padding(
                        start = dividerStartPadding,
                        end = 16.dp,
                    ),
                    thickness = DividerDefaults.Thickness,
                    color = DividerDefaults.DividerColor,
                )
            }
        }
    }
}
