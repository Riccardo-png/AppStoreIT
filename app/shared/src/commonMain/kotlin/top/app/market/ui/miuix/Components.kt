package top.app.market.ui.miuix

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import top.yukonga.miuix.kmp.basic.Button
import top.yukonga.miuix.kmp.basic.ButtonColors
import top.yukonga.miuix.kmp.basic.ButtonDefaults
import top.yukonga.miuix.kmp.basic.InfiniteProgressIndicator
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TextButton
import top.yukonga.miuix.kmp.theme.MiuixTheme

@Composable
fun EmptyState(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    actionText: String? = null,
    onActionClick: (() -> Unit)? = null,
    illustration: (@Composable () -> Unit)? = null,
) {
    Column(
        modifier = modifier.padding(horizontal = 32.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterVertically),
    ) {
        illustration?.invoke()
        Text(
            text = title,
            style = MiuixTheme.textStyles.headline2,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )
        if (subtitle != null) {
            Text(
                text = subtitle,
                style = MiuixTheme.textStyles.body2,
                color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
        }
        if (actionText != null && onActionClick != null) {
            TextButton(text = actionText, onClick = onActionClick)
        }
    }
}

@Composable
fun TagView(
    text: String,
    containerColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier,
) {
    Text(
        text = text,
        color = contentColor,
        fontSize = 10.sp,
        maxLines = 1,
        modifier = modifier
            .clip(CircleShape)
            .background(containerColor)
            .padding(horizontal = 5.dp, vertical = 1.dp),
    )
}

@Composable
fun Chip(selected: Boolean, onClick: () -> Unit, label: String, modifier: Modifier = Modifier) {
    val colors = MiuixTheme.colorScheme
    Box(
        modifier = modifier
            .clip(CircleShape)
            .background(if (selected) colors.primary else colors.surfaceContainerHigh)
            .clickable(onClick = onClick)
            .heightIn(min = 32.dp)
            .padding(horizontal = 14.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            style = MiuixTheme.textStyles.body2,
            color = if (selected) colors.onPrimary else colors.onBackground,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
fun ColorSwatchPicker(
    colors: List<Color>,
    selectedIndex: Int,
    onSwatchSelected: (Int) -> Unit,
    modifier: Modifier = Modifier,
    swatchSize: Dp = 30.dp,
    cellSize: Dp = 40.dp,
) {
    FlowRow(modifier = modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        colors.forEachIndexed { index, color ->
            Box(
                modifier = Modifier
                    .size(cellSize)
                    .clip(CircleShape)
                    .clickable { onSwatchSelected(index) }
                    .then(
                        if (index == selectedIndex) {
                            Modifier.border(2.dp, MiuixTheme.colorScheme.primary, CircleShape)
                        } else {
                            Modifier
                        },
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Box(Modifier.size(swatchSize).clip(CircleShape).background(color))
            }
        }
    }
}

@Composable
fun LoadingButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isLoading: Boolean = false,
    colors: ButtonColors = ButtonDefaults.buttonColors(),
) {
    Button(
        onClick = { if (!isLoading) onClick() },
        modifier = modifier,
        colors = colors,
    ) {
        if (isLoading) {
            InfiniteProgressIndicator(color = colors.contentColor)
        } else {
            Text(text = text, color = colors.contentColor, style = MiuixTheme.textStyles.button)
        }
    }
}

enum class InstallLoadState { Loading, Paused }

/** 胶囊进度按钮：已完成部分填充 [progressColor]，其上的文字改用 [onProgressContentColor]。 */
@Composable
fun InstallLoadProgress(
    text: String,
    onClick: () -> Unit,
    progress: Float,
    progressColor: Color,
    trackColor: Color,
    contentColor: Color,
    onProgressContentColor: Color,
    modifier: Modifier = Modifier,
    state: InstallLoadState = InstallLoadState.Loading,
    enabled: Boolean = true,
) {
    val fill = if (state == InstallLoadState.Paused) progressColor.copy(alpha = 0.6f) else progressColor
    Box(
        modifier = modifier
            .clip(CircleShape)
            .background(trackColor)
            .clickable(enabled = enabled, onClick = onClick),
    ) {
        // 未覆盖的底层文字决定按钮尺寸
        InstallLoadLabel(
            text = text,
            color = contentColor,
            modifier = Modifier.align(Alignment.Center).padding(horizontal = 12.dp, vertical = 6.dp),
        )
        InstallLoadLabel(
            text = text,
            color = onProgressContentColor,
            modifier = Modifier
                .matchParentSize()
                .drawWithContent {
                    val width = size.width * progress.coerceIn(0f, 1f)
                    val left = if (layoutDirection == LayoutDirection.Rtl) size.width - width else 0f
                    clipRect(left = left, right = left + width) {
                        drawRect(fill)
                        this@drawWithContent.drawContent()
                    }
                },
        )
    }
}

@Composable
private fun InstallLoadLabel(text: String, color: Color, modifier: Modifier) {
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Text(text = text, color = color, style = MiuixTheme.textStyles.footnote1, maxLines = 1)
    }
}

object SearchHistoryDefaults {
    val TopPadding = 8.dp
    val BottomPadding = 8.dp
}

@Composable
fun SearchHistory(
    title: String,
    items: List<String>,
    onItemClick: (String) -> Unit,
    onClear: () -> Unit,
    clearContentDescription: String,
    modifier: Modifier = Modifier,
    insideMargin: PaddingValues = PaddingValues(0.dp),
) {
    if (items.isEmpty()) return
    Column(modifier = modifier.padding(insideMargin), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(text = title, style = MiuixTheme.textStyles.headline2, modifier = Modifier.weight(1f))
            top.yukonga.miuix.kmp.basic.IconButton(onClick = onClear) {
                top.yukonga.miuix.kmp.basic.Icon(
                    imageVector = top.yukonga.miuix.kmp.icon.MiuixIcons.Delete,
                    contentDescription = clearContentDescription,
                )
            }
        }
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items.forEach { item ->
                Chip(
                    selected = false,
                    onClick = { onItemClick(item) },
                    label = item,
                    modifier = Modifier.widthIn(max = 240.dp),
                )
            }
        }
    }
}

@Composable
fun CancelButton(onClick: () -> Unit, text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        color = MiuixTheme.colorScheme.primary,
        style = MiuixTheme.textStyles.button,
        modifier = modifier.clickable(onClick = onClick).padding(horizontal = 12.dp, vertical = 8.dp),
    )
}

@Composable
fun BadgeBox(badge: @Composable () -> Unit, content: @Composable BoxScope.() -> Unit) {
    Box {
        content()
        Box(Modifier.align(Alignment.TopEnd).offset(x = 8.dp, y = (-4).dp)) { badge() }
    }
}
