package top.app.market.ui.miuix

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import top.yukonga.miuix.kmp.basic.InputField

/** 顶栏内嵌搜索框，放在 TopAppBar 的 bottomContent 里。 */
@Composable
fun TopAppBarSearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    expanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    cancelText: String,
    modifier: Modifier = Modifier,
    onSearch: (String) -> Unit = {},
    label: String = "",
) {
    Row(
        modifier = modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        InputField(
            query = query,
            onQueryChange = onQueryChange,
            onSearch = onSearch,
            expanded = expanded,
            onExpandedChange = onExpandedChange,
            label = label,
            modifier = Modifier.weight(1f),
        )
        if (expanded) {
            CancelButton(onClick = { onExpandedChange(false) }, text = cancelText)
        }
    }
}
