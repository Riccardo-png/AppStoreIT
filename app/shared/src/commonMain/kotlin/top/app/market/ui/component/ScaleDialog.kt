package top.app.market.ui.component

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import top.app.market.resources.Res
import top.app.market.resources.cancel
import top.app.market.resources.confirm
import top.app.market.resources.theme_page_scale
import top.app.market.resources.theme_page_scale_range
import org.jetbrains.compose.resources.stringResource
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TextField
import top.app.market.ui.miuix.DialogButtonBar
import top.app.market.ui.miuix.DialogButtonBarAction
import top.yukonga.miuix.kmp.layout.DialogDefaults
import top.app.market.ui.miuix.OverlayDialog
import top.yukonga.miuix.kmp.theme.MiuixTheme

@Composable
fun ScaleDialog(
    show: Boolean,
    onDismissRequest: () -> Unit,
    scaleProvider: () -> Float,
    onScaleChange: (Float) -> Unit,
) {
    var text by remember(show) { mutableStateOf((scaleProvider() * 100).toInt().toString()) }
    OverlayDialog(
        show = show,
        title = stringResource(Res.string.theme_page_scale),
        summary = stringResource(Res.string.theme_page_scale_range),
        onDismissRequest = onDismissRequest,
        customContent = {
            TextField(
                modifier = Modifier
                    .fillMaxWidth(),
                value = text,
                maxLines = 1,
                trailingIcon = {
                    Text(
                        text = "%",
                        modifier = Modifier.padding(horizontal = 16.dp),
                        color = MiuixTheme.colorScheme.onSurfaceVariantActions,
                    )
                },
                onValueChange = { newValue ->
                    if (newValue.isEmpty() || newValue.all(Char::isDigit)) text = newValue
                },
            )
        },
    ) {
        DialogButtonBar(
            negative = DialogButtonBarAction(
                text = stringResource(Res.string.cancel),
                onClick = onDismissRequest,
            ),
            positive = DialogButtonBarAction(
                text = stringResource(Res.string.confirm),
                recommended = true,
                onClick = {
                    val value = text.toIntOrNull()?.coerceIn(80, 110)
                        ?: (scaleProvider() * 100).toInt()
                    onScaleChange(value / 100f)
                    onDismissRequest()
                },
            ),
        )
    }
}
