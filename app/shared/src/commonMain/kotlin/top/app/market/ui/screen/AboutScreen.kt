package top.app.market.ui.screen

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.gestures.ScrollableDefaults
import top.app.market.ui.miuix.isDark
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.add
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.windowInsetsBottomHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.compose.koinInject
import top.app.market.platform.UiPlatform
import top.app.market.resources.Res
import top.app.market.resources.about_aurora_summary
import top.app.market.resources.about_open_source_licenses
import top.app.market.resources.about_project
import top.app.market.resources.about_title
import top.app.market.resources.already_latest_version
import top.app.market.resources.back
import top.app.market.resources.check_for_updates
import top.app.market.resources.check_for_updates_summary
import top.app.market.resources.check_update_failed
import top.app.market.resources.checking_for_updates
import top.app.market.resources.ic_launcher
import top.app.market.viewmodel.AppUpdateEvent
import top.app.market.viewmodel.AppUpdateViewModel
import top.app.market.ui.component.MiuixVerticalScrollBar
import top.app.market.ui.component.PageHorizontalPadding
import top.app.market.ui.component.PageVerticalPadding
import top.app.market.ui.component.blur.BlurredBar
import top.app.market.ui.component.blur.ColorBlendToken
import top.app.market.ui.component.blur.LocalPageBackdrop
import top.app.market.ui.component.blur.rememberBlurBackdrop
import top.app.market.ui.component.blur.rememberBlurEnabled
import top.app.market.ui.component.effect.BgEffectBackground
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.CardDefaults
import top.app.market.ui.miuix.CardListGroup
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.IconButton
import top.yukonga.miuix.kmp.basic.MiuixScrollBehavior
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.basic.ScrollBehavior
import top.yukonga.miuix.kmp.basic.SmallTopAppBar
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.blur.BlendColorEntry
import top.yukonga.miuix.kmp.blur.BlurBlendMode
import top.yukonga.miuix.kmp.blur.BlurColors
import top.yukonga.miuix.kmp.blur.BlurDefaults
import top.yukonga.miuix.kmp.material.isRuntimeShaderSupported
import top.yukonga.miuix.kmp.blur.layerBackdrop
import top.yukonga.miuix.kmp.blur.textureBlur
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.app.market.ui.miuix.Back
import top.yukonga.miuix.kmp.preference.ArrowPreference
import top.app.market.ui.miuix.PreferenceCategory
import top.app.market.ui.miuix.PreferenceCategoryDefaults
import top.yukonga.miuix.kmp.squircle.squircleClip
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.theme.MiuixTheme.colorScheme
import top.yukonga.miuix.kmp.utils.overScrollVertical
import top.yukonga.miuix.kmp.utils.scrollEndHaptic

@Composable
fun AboutScreen(
    updateViewModel: AppUpdateViewModel,
    onBack: () -> Unit = {},
    onOpenUrl: (String) -> Unit = {},
) {
    val scrollBehavior = MiuixScrollBehavior()
    val lazyListState = rememberLazyListState()
    // 视差进度逐帧变化：只以 State 传递，读取下沉到顶栏槽位与 graphicsLayer
    val scrollProgress = remember {
        derivedStateOf {
            when {
                lazyListState.firstVisibleItemIndex > 0 -> 1f
                else -> {
                    val spacer = lazyListState.layoutInfo.visibleItemsInfo.firstOrNull { it.key == "logoSpacer" }
                    if (spacer != null && spacer.size > 0) {
                        (lazyListState.firstVisibleItemScrollOffset.toFloat() / spacer.size).coerceIn(0f, 1f)
                    } else {
                        0f
                    }
                }
            }
        }
    }
    val collapsed by remember { derivedStateOf { scrollProgress.value == 1f } }

    val backdrop = rememberBlurBackdrop()
    val blurActive = backdrop != null && collapsed

    Scaffold(
        topBar = {
            CompositionLocalProvider(
                LocalPageBackdrop provides backdrop,
            ) {
                BlurredBar(backdrop = backdrop, blurActive = blurActive) {
                    SmallTopAppBar(
                        title = stringResource(Res.string.about_title),
                        scrollBehavior = scrollBehavior,
                        color = if (blurActive || !collapsed) Color.Transparent else colorScheme.surface,
                        titleColor = colorScheme.onBackground.copy(
                            alpha = ((scrollProgress.value - 0.35f) / 0.65f).coerceIn(0f, 1f)
                        ),
                        navigationIcon = {
                            val layoutDirection = LocalLayoutDirection.current
                            IconButton(onClick = onBack) {
                                Icon(
                                    imageVector = MiuixIcons.Back,
                                    contentDescription = stringResource(Res.string.back),
                                    tint = colorScheme.onBackground,
                                    modifier = Modifier.graphicsLayer {
                                        scaleX = if (layoutDirection == LayoutDirection.Rtl) -1f else 1f
                                    },
                                )
                            }
                        },
                    )
                }
            }
        },
        contentWindowInsets = WindowInsets.systemBars
            .add(WindowInsets.displayCutout)
            .only(WindowInsetsSides.Horizontal),
    ) { innerPadding ->
        CompositionLocalProvider(
            LocalPageBackdrop provides backdrop,
        ) {
            Box(modifier = if (backdrop != null) Modifier.layerBackdrop(backdrop) else Modifier) {
                AboutContent(
                    updateViewModel = updateViewModel,
                    innerPadding = innerPadding,
                    scrollBehavior = scrollBehavior,
                    lazyListState = lazyListState,
                    scrollProgress = scrollProgress,
                    onOpenUrl = onOpenUrl,
                )
            }
        }
    }
}

@Composable
private fun AboutContent(
    updateViewModel: AppUpdateViewModel,
    innerPadding: PaddingValues,
    scrollBehavior: ScrollBehavior,
    lazyListState: LazyListState,
    scrollProgress: State<Float>,
    onOpenUrl: (String) -> Unit,
) {
    val uiPlatform = koinInject<UiPlatform>()
    val isChecking by updateViewModel.isChecking.collectAsStateWithLifecycle()

    LaunchedEffect(updateViewModel) {
        updateViewModel.events.collect { event ->
            when (event) {
                is AppUpdateEvent.AlreadyLatest -> uiPlatform.showToast(getString(Res.string.already_latest_version))
                is AppUpdateEvent.CheckFailed -> uiPlatform.showToast(getString(Res.string.check_update_failed))
            }
        }
    }

    val layoutDirection = LocalLayoutDirection.current
    val density = LocalDensity.current

    // 内容区至少铺满一屏（LazyColumn 视口高），内容更高时按内容增长——横屏矮视口下用固定高会把超出部分裁掉
    val viewportHeight by remember {
        derivedStateOf { lazyListState.layoutInfo.viewportSize.height }
    }

    val backdrop = rememberBlurBackdrop()

    val isDark = colorScheme.isDark
    val blurEnabled by rememberBlurEnabled()
    val effectBackground = remember { isRuntimeShaderSupported() }

    val cardBlendColors = remember(isDark) {
        if (isDark) ColorBlendToken.Overlay_Extra_Thin_Dark else ColorBlendToken.Pured_Regular_Light
    }
    val logoBlend = remember(isDark) {
        if (isDark) {
            listOf(
                BlendColorEntry(Color(0xe6a1a1a1.toInt()), BlurBlendMode.ColorDodge),
                BlendColorEntry(Color(0x4de6e6e6), BlurBlendMode.LinearLight),
                BlendColorEntry(Color(0xff1af500.toInt()), BlurBlendMode.Lab),
            )
        } else {
            listOf(
                BlendColorEntry(Color(0xcc4a4a4a.toInt()), BlurBlendMode.ColorBurn),
                BlendColorEntry(Color(0xff4f4f4f.toInt()), BlurBlendMode.LinearLight),
                BlendColorEntry(Color(0xff1af200.toInt()), BlurBlendMode.Lab),
            )
        }
    }

    var logoHeightDp by remember { mutableStateOf(300.dp) }

    fun versionCodeProgress() = ((scrollProgress.value - 0.05f) / 0.15f).coerceIn(0f, 1f)
    fun projectNameProgress() = ((scrollProgress.value - 0.20f) / 0.15f).coerceIn(0f, 1f)
    fun iconProgress() = ((scrollProgress.value - 0.35f) / 0.15f).coerceIn(0f, 1f)

    val scrollPadding = PaddingValues(
        top = innerPadding.calculateTopPadding(),
        start = innerPadding.calculateStartPadding(layoutDirection),
        end = innerPadding.calculateEndPadding(layoutDirection),
    )
    val logoPadding = PaddingValues(
        top = innerPadding.calculateTopPadding() + 40.dp,
        start = innerPadding.calculateStartPadding(layoutDirection),
        end = innerPadding.calculateEndPadding(layoutDirection),
    )

    BgEffectBackground(
        dynamicBackground = effectBackground,
        modifier = Modifier.fillMaxSize(),
        bgModifier = backdrop?.let { Modifier.layerBackdrop(it) } ?: Modifier,
        effectBackground = effectBackground,
        alpha = { 1f - scrollProgress.value },
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    top = logoPadding.calculateTopPadding() + 52.dp,
                    start = logoPadding.calculateStartPadding(layoutDirection),
                    end = logoPadding.calculateEndPadding(layoutDirection),
                )
                .onSizeChanged { size -> with(density) { logoHeightDp = size.height.toDp() } },
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(88.dp)
                    .graphicsLayer {
                        alpha = 1 - iconProgress()
                        scaleX = 1 - iconProgress() * 0.05f
                        scaleY = 1 - iconProgress() * 0.05f
                    },
            ) {
                Box(
                    modifier = Modifier
                        .size(88.dp)
                        .squircleClip(24.dp)
                        .background(Color.White),
                ) {
                    Image(
                        modifier = Modifier.size(88.dp),
                        painter = painterResource(Res.drawable.ic_launcher),
                        contentDescription = "icon",
                    )
                }
            }
            Text(
                modifier = Modifier
                    .padding(top = 12.dp, bottom = 5.dp)
                    .graphicsLayer {
                        alpha = 1 - projectNameProgress()
                        scaleX = 1 - projectNameProgress() * 0.05f
                        scaleY = 1 - projectNameProgress() * 0.05f
                    }
                    .then(
                        if (backdrop != null) {
                            Modifier.textureBlur(
                                backdrop = backdrop,
                                shape = RoundedCornerShape(CardDefaults.CornerRadius),
                                blurRadius = 150f,
                                noiseCoefficient = BlurDefaults.NoiseCoefficient,
                                colors = BlurColors(blendColors = logoBlend),
                                contentBlendMode = BlendMode.DstIn,
                                enabled = true,
                            )
                        } else Modifier
                    ),
                text = misc.VersionInfo.APP_NAME,
                color = colorScheme.onBackground,
                style = MiuixTheme.textStyles.title1,
                fontWeight = FontWeight.Bold,
            )
            Text(
                modifier = Modifier
                    .fillMaxWidth()
                    .graphicsLayer {
                        alpha = 1 - versionCodeProgress()
                        scaleX = 1 - versionCodeProgress() * 0.05f
                        scaleY = 1 - versionCodeProgress() * 0.05f
                    },
                color = colorScheme.onSurfaceVariantSummary,
                text = "v${misc.VersionInfo.VERSION_NAME} (${misc.VersionInfo.VERSION_CODE})",
                style = MiuixTheme.textStyles.body2,
                textAlign = TextAlign.Center,
            )
        }

        Box(modifier = Modifier.fillMaxSize()) {
            LazyColumn(
                state = lazyListState,
                modifier = Modifier
                    .fillMaxSize()
                    .scrollEndHaptic()
                    .overScrollVertical()
                    .nestedScroll(scrollBehavior.nestedScrollConnection),
                flingBehavior = ScrollableDefaults.flingBehavior(),
                contentPadding = PaddingValues(
                    top = scrollPadding.calculateTopPadding(),
                    start = scrollPadding.calculateStartPadding(layoutDirection),
                    end = scrollPadding.calculateEndPadding(layoutDirection),
                ),
            ) {
                item(key = "logoSpacer") {
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .height(logoHeightDp + 52.dp + logoPadding.calculateTopPadding() - scrollPadding.calculateTopPadding() + 126.dp),
                        contentAlignment = Alignment.TopCenter,
                        content = { },
                    )
                }

                item(key = "about") {
                    Column(
                        modifier = Modifier
                            .heightIn(min = with(density) { viewportHeight.toDp() })
                            .padding(bottom = PageVerticalPadding),
                    ) {
                        val cardModifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = PageHorizontalPadding)
                            .then(
                                if (backdrop != null) {
                                    Modifier.textureBlur(
                                        backdrop = backdrop,
                                        shape = RoundedCornerShape(CardDefaults.CornerRadius),
                                        blurRadius = 60f,
                                        noiseCoefficient = BlurDefaults.NoiseCoefficient,
                                        colors = BlurColors(blendColors = cardBlendColors),
                                        enabled = true,
                                    )
                                } else Modifier
                            )
                        val cardColors = CardDefaults.defaultColors(
                            color = if (backdrop != null && blurEnabled) Color.Transparent else colorScheme.surfaceContainer,
                        )
                        PreferenceCategory(title = stringResource(Res.string.about_project))
                        Card(modifier = cardModifier, colors = cardColors) {
                            CardListGroup {
                                item(key = "check-updates") {
                                    ArrowPreference(
                                        title = stringResource(Res.string.check_for_updates),
                                        summary = if (isChecking) {
                                            stringResource(Res.string.checking_for_updates)
                                        } else {
                                            stringResource(Res.string.check_for_updates_summary)
                                        },
                                        onClick = {
                                            if (!isChecking) {
                                                updateViewModel.checkForUpdate(misc.VersionInfo.VERSION_NAME, manual = true)
                                            }
                                        },
                                    )
                                }
                                item(key = "github") {
                                    ArrowPreference(
                                        title = "GitHub",
                                        summary = "github.com/HSSkyBoy/AppMarket",
                                        onClick = { onOpenUrl("https://github.com/HSSkyBoy/AppMarket") },
                                    )
                                }
                            }
                        }
                        PreferenceCategory(
                            title = stringResource(Res.string.about_open_source_licenses),
                            modifier = Modifier.padding(top = PreferenceCategoryDefaults.TopMarginLarge),
                        )
                        Card(modifier = cardModifier, colors = cardColors) {
                            val auroraSummary = stringResource(Res.string.about_aurora_summary)
                            val licenses = remember(auroraSummary) {
                                listOf(
                                    Triple("AndroidX Activity", "developer.android.com/jetpack/androidx/releases/activity", "https://developer.android.com/jetpack/androidx/releases/activity"),
                                    Triple("AndroidX Core", "developer.android.com/jetpack/androidx/releases/core", "https://developer.android.com/jetpack/androidx/releases/core"),
                                    Triple("AndroidX DataStore", "developer.android.com/jetpack/androidx/releases/datastore", "https://developer.android.com/jetpack/androidx/releases/datastore"),
                                    Triple("AndroidX Lifecycle", "developer.android.com/jetpack/androidx/releases/lifecycle", "https://developer.android.com/jetpack/androidx/releases/lifecycle"),
                                    Triple("AndroidX Navigation Event", "developer.android.com/jetpack/androidx/releases/navigationevent", "https://developer.android.com/jetpack/androidx/releases/navigationevent"),
                                    Triple("AndroidX SplashScreen", "developer.android.com/jetpack/androidx/releases/core", "https://developer.android.com/jetpack/androidx/releases/core"),
                                    Triple("Aurora Store", auroraSummary, "https://auroraoss.com"),
                                    Triple("coil", "github.com/coil-kt/coil", "https://github.com/coil-kt/coil"),
                                    Triple("Compose Media Player", "github.com/kdroidFilter/ComposeMediaPlayer", "https://github.com/kdroidFilter/ComposeMediaPlayer"),
                                    Triple("Compose Multiplatform", "github.com/JetBrains/compose-multiplatform", "https://github.com/JetBrains/compose-multiplatform"),
                                    Triple("HDiffPatch", "github.com/sisong/HDiffPatch", "https://github.com/sisong/HDiffPatch"),
                                    Triple("HiddenApiBypass", "github.com/LSPosed/AndroidHiddenApiBypass", "https://github.com/LSPosed/AndroidHiddenApiBypass"),
                                    Triple("HyperNotification", "github.com/xzakota/HyperNotification", "https://github.com/xzakota/HyperNotification"),
                                    Triple("Koin", "github.com/InsertKoinIO/koin", "https://github.com/InsertKoinIO/koin"),
                                    Triple("kotlinx-datetime", "github.com/Kotlin/kotlinx-datetime", "https://github.com/Kotlin/kotlinx-datetime"),
                                    Triple("kotlinx.collections.immutable", "github.com/Kotlin/kotlinx.collections.immutable", "https://github.com/Kotlin/kotlinx.collections.immutable"),
                                    Triple("kotlinx.coroutines", "github.com/Kotlin/kotlinx.coroutines", "https://github.com/Kotlin/kotlinx.coroutines"),
                                    Triple("kotlinx.serialization", "github.com/Kotlin/kotlinx.serialization", "https://github.com/Kotlin/kotlinx.serialization"),
                                    Triple("ktor", "github.com/ktorio/ktor", "https://github.com/ktorio/ktor"),
                                    Triple("Miuix", "github.com/compose-miuix-ui/miuix", "https://github.com/compose-miuix-ui/miuix"),
                                    Triple("Shizuku", "github.com/HSSkyBoy/Shizuku", "https://github.com/HSSkyBoy/Shizuku"),
                                )
                            }
                            CardListGroup {
                                licenses.forEach { (title, summary, url) ->
                                    item(key = title) {
                                        ArrowPreference(
                                            title = title,
                                            summary = summary,
                                            onClick = { onOpenUrl(url) },
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(Modifier.windowInsetsBottomHeight(WindowInsets.systemBars))
                    }
                }
            }
            MiuixVerticalScrollBar(
                listState = lazyListState,
                trackPadding = PaddingValues(top = scrollPadding.calculateTopPadding()),
            )
        }
    }
}
