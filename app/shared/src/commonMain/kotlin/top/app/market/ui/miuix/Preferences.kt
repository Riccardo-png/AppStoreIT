package top.app.market.ui.miuix

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import top.yukonga.miuix.kmp.basic.HorizontalDivider
import top.yukonga.miuix.kmp.basic.SmallTitle

object PreferenceCategoryDefaults {
    val TitleMarginStartLarge = 32.dp
    val TopMarginLarge = 8.dp
}

@Composable
fun PreferenceCategory(title: String, modifier: Modifier = Modifier) {
    SmallTitle(text = title, modifier = modifier)
}

class CardListGroupScope {
    internal class Entry(val key: Any?, val content: @Composable () -> Unit)

    internal val entries = mutableListOf<Entry>()

    fun item(key: Any? = null, content: @Composable () -> Unit) {
        entries += Entry(key, content)
    }
}

/** 卡片内的分组列表：条目之间自动插入分隔线。[content] 内请勿调用 Composable。 */
@Composable
fun CardListGroup(content: CardListGroupScope.() -> Unit) {
    val scope = CardListGroupScope().apply(content)
    Column {
        scope.entries.forEachIndexed { index, entry ->
            androidx.compose.runtime.key(entry.key ?: index) {
                if (index > 0) HorizontalDivider(Modifier.padding(horizontal = 16.dp))
                entry.content()
            }
        }
    }
}
