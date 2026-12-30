package top.app.market.ui.miuix

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import top.yukonga.miuix.kmp.basic.ButtonDefaults
import top.yukonga.miuix.kmp.basic.InfiniteProgressIndicator
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TextButton
import top.yukonga.miuix.kmp.basic.TextButtonColors
import top.yukonga.miuix.kmp.basic.TextField
import top.yukonga.miuix.kmp.preference.RadioButtonPreference
import top.yukonga.miuix.kmp.overlay.OverlayDialog as MiuixOverlayDialog
import top.yukonga.miuix.kmp.window.WindowDialog as MiuixWindowDialog

/** miuix 对话框只有一个 content 槽，这里拆成正文 [customContent] 与按钮栏 [content]。 */
@Composable
fun OverlayDialog(
    show: Boolean,
    modifier: Modifier = Modifier,
    title: String? = null,
    summary: String? = null,
    onDismissRequest: (() -> Unit)? = null,
    customContent: (@Composable () -> Unit)? = null,
    content: @Composable () -> Unit = {},
) {
    MiuixOverlayDialog(
        show = show,
        modifier = modifier,
        title = title,
        summary = summary,
        onDismissRequest = onDismissRequest,
    ) {
        DialogBody(customContent, content)
    }
}

@Composable
fun WindowDialog(
    show: Boolean,
    modifier: Modifier = Modifier,
    title: String? = null,
    summary: String? = null,
    onDismissRequest: (() -> Unit)? = null,
    customContent: (@Composable () -> Unit)? = null,
    content: @Composable () -> Unit = {},
) {
    MiuixWindowDialog(
        show = show,
        modifier = modifier,
        title = title,
        summary = summary,
        onDismissRequest = onDismissRequest,
    ) {
        DialogBody(customContent, content)
    }
}

@Composable
private fun DialogBody(
    body: (@Composable () -> Unit)?,
    buttons: @Composable () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        body?.invoke()
        buttons()
    }
}

class DialogButtonBarAction(
    val text: String,
    val enabled: Boolean = true,
    val recommended: Boolean = false,
    val onClick: () -> Unit,
)

@Composable
fun DialogButtonBar(
    negative: DialogButtonBarAction?,
    positive: DialogButtonBarAction?,
    modifier: Modifier = Modifier,
    neutral: DialogButtonBarAction? = null,
    neutralColors: TextButtonColors? = null,
) {
    val destructive = ButtonDefaults.textButtonColors(
        textColor = top.yukonga.miuix.kmp.theme.MiuixTheme.colorScheme.error,
    )
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        if (neutral != null) {
            BarButton(neutral, neutralColors ?: destructive, Modifier.fillMaxWidth())
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            listOfNotNull(negative, positive).forEach { action ->
                BarButton(
                    action = action,
                    colors = if (action.recommended) {
                        ButtonDefaults.textButtonColorsPrimary()
                    } else {
                        ButtonDefaults.textButtonColors()
                    },
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun BarButton(action: DialogButtonBarAction, colors: TextButtonColors, modifier: Modifier) {
    TextButton(
        text = action.text,
        onClick = action.onClick,
        modifier = modifier,
        enabled = action.enabled,
        colors = colors,
    )
}

@Composable
fun OverlayInputDialog(
    show: Boolean,
    value: String,
    onValueChange: (String) -> Unit,
    title: String? = null,
    label: String = "",
    negative: DialogButtonBarAction? = null,
    positive: DialogButtonBarAction? = null,
    onDismissRequest: (() -> Unit)? = null,
) {
    OverlayDialog(
        show = show,
        title = title,
        onDismissRequest = onDismissRequest,
        customContent = {
            TextField(
                value = value,
                onValueChange = onValueChange,
                label = label,
                useLabelAsPlaceholder = true,
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
        },
    ) {
        DialogButtonBar(negative = negative, positive = positive)
    }
}

class ListDialogItem(
    val text: String,
    val summary: String? = null,
)

@Composable
fun OverlaySingleChoiceDialog(
    show: Boolean,
    items: List<ListDialogItem>,
    selectedIndex: Int,
    onSelectedIndexChange: (Int) -> Unit,
    title: String? = null,
    negative: DialogButtonBarAction? = null,
    onDismissRequest: (() -> Unit)? = null,
) {
    OverlayDialog(
        show = show,
        title = title,
        onDismissRequest = onDismissRequest,
        customContent = {
            LazyColumn(Modifier.fillMaxWidth().heightIn(max = 360.dp)) {
                itemsIndexed(items) { index, item ->
                    RadioButtonPreference(
                        title = item.text,
                        summary = item.summary,
                        selected = index == selectedIndex,
                        onClick = { onSelectedIndexChange(index) },
                    )
                }
            }
        },
    ) {
        DialogButtonBar(negative = negative, positive = null)
    }
}

@Composable
fun OverlayLoadingDialog(
    show: Boolean,
    title: String? = null,
    text: String = "",
    onDismissRequest: (() -> Unit)? = null,
) {
    OverlayDialog(
        show = show,
        title = title,
        onDismissRequest = onDismissRequest,
        customContent = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
            ) {
                InfiniteProgressIndicator()
                Text(text = text)
            }
        },
    )
}
