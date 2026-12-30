package top.app.market.ui.miuix

import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.spring
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.Back as BackSymbol
import top.yukonga.miuix.kmp.icon.symbol.Close2 as CloseSymbol
import top.yukonga.miuix.kmp.icon.symbol.Create as CreateSymbol
import top.yukonga.miuix.kmp.icon.symbol.Delete as DeleteSymbol
import top.yukonga.miuix.kmp.icon.symbol.More as MoreSymbol
import top.yukonga.miuix.kmp.icon.symbol.Pause as PauseSymbol
import top.yukonga.miuix.kmp.icon.symbol.Play as PlaySymbol
import top.yukonga.miuix.kmp.icon.symbol.Search as SearchSymbol
import top.yukonga.miuix.kmp.icon.symbol.Settings as SettingsSymbol
import top.yukonga.miuix.kmp.icon.symbol.Store as StoreSymbol
import top.yukonga.miuix.kmp.icon.symbol.Update as UpdateSymbol
import top.yukonga.miuix.kmp.icon.symbol.VolumeOff as VolumeOffSymbol
import top.yukonga.miuix.kmp.icon.symbol.VolumeUp as VolumeUpSymbol
import top.yukonga.miuix.kmp.symbol.toImageVector
import top.yukonga.miuix.kmp.theme.Colors
import kotlin.math.PI

/** miuix Symbol 是可变字形，这里按默认字重转成 ImageVector 并缓存。 */
val MiuixIcons.Back: ImageVector by lazy { MiuixIcons.Symbol.BackSymbol.toImageVector() }
val MiuixIcons.Close: ImageVector by lazy { MiuixIcons.Symbol.CloseSymbol.toImageVector() }
val MiuixIcons.Create: ImageVector by lazy { MiuixIcons.Symbol.CreateSymbol.toImageVector() }
val MiuixIcons.Delete: ImageVector by lazy { MiuixIcons.Symbol.DeleteSymbol.toImageVector() }
val MiuixIcons.More: ImageVector by lazy { MiuixIcons.Symbol.MoreSymbol.toImageVector() }
val MiuixIcons.Pause: ImageVector by lazy { MiuixIcons.Symbol.PauseSymbol.toImageVector() }
val MiuixIcons.Play: ImageVector by lazy { MiuixIcons.Symbol.PlaySymbol.toImageVector() }
val MiuixIcons.Search: ImageVector by lazy { MiuixIcons.Symbol.SearchSymbol.toImageVector() }
val MiuixIcons.Settings: ImageVector by lazy { MiuixIcons.Symbol.SettingsSymbol.toImageVector() }
val MiuixIcons.Store: ImageVector by lazy { MiuixIcons.Symbol.StoreSymbol.toImageVector() }
val MiuixIcons.Update: ImageVector by lazy { MiuixIcons.Symbol.UpdateSymbol.toImageVector() }
val MiuixIcons.VolumeOff: ImageVector by lazy { MiuixIcons.Symbol.VolumeOffSymbol.toImageVector() }
val MiuixIcons.VolumeUp: ImageVector by lazy { MiuixIcons.Symbol.VolumeUpSymbol.toImageVector() }

val Colors.isDark: Boolean get() = surface.luminance() < 0.5f

/** response 为无阻尼周期（秒），bounce = 1 - 阻尼比。 */
fun <T> responseSpring(response: Float, bounce: Float = 0f): FiniteAnimationSpec<T> {
    val omega = (2.0 * PI / response).toFloat()
    return spring(dampingRatio = 1f - bounce, stiffness = omega * omega)
}
