package top.app.market.ui.component

import top.app.market.ui.miuix.responseSpring
import top.app.market.ui.miuix.isDark
import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.layoutId
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.constrainHeight
import androidx.compose.ui.unit.constrainWidth
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.fastFirst
import androidx.compose.ui.util.fastRoundToInt
import top.app.market.resources.Res
import top.app.market.resources.back
import top.app.market.ui.component.blur.BlurredBar
import top.app.market.ui.component.blur.LocalPageBackdrop
import top.app.market.ui.component.blur.progressiveBarBlur
import top.app.market.ui.component.blur.progressiveBottomBarBlur
import top.app.market.ui.component.blur.rememberBlurBackdrop
import top.app.market.ui.util.rememberIsWideScreen
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource
import top.yukonga.miuix.kmp.basic.MiuixScrollBehavior
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.IconButton
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.basic.ScrollBehavior
import top.yukonga.miuix.kmp.basic.SmallTitle
import top.yukonga.miuix.kmp.basic.SmallTopAppBar
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TopAppBar
import top.yukonga.miuix.kmp.basic.TopAppBarDefaults
import top.yukonga.miuix.kmp.basic.VerticalScrollBar
import top.yukonga.miuix.kmp.basic.rememberScrollBarAdapter
import top.yukonga.miuix.kmp.blur.LayerBackdrop
import top.yukonga.miuix.kmp.blur.layerBackdrop
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.app.market.ui.miuix.Back
import top.yukonga.miuix.kmp.interfaces.ExperimentalScrollBarApi
import top.yukonga.miuix.kmp.theme.MiuixTheme

/**
 * Large collapsible top bar on phones; pinned [SmallTopAppBar] on wide screens where the side
 * navigation rail replaces the bottom bar and vertical space is scarce.
 */
@Composable
fun AdaptiveTopAppBar(
    title: String,
    scrollBehavior: ScrollBehavior,
    color: Color = MiuixTheme.colorScheme.surface,
    navigationIcon: @Composable () -> Unit = {},
    actions: @Composable RowScope.() -> Unit = {},
    settingsHomeStyle: Boolean = false,
    bottomContent: @Composable () -> Unit = {},
) {
    if (rememberIsWideScreen()) {
        SmallTopAppBar(
            title = title,
            color = color,
            scrollBehavior = scrollBehavior,
            navigationIcon = navigationIcon,
            actions = actions,
            bottomContent = bottomContent,
        )
    } else {
        TopAppBar(
            title = title,
            color = color,
            scrollBehavior = scrollBehavior,
            navigationIcon = navigationIcon,
            actions = actions,
            titlePadding = if (settingsHomeStyle) 24.dp else TopAppBarDefaults.TitlePadding,
            bottomContent = bottomContent,
        )
    }
}

/**
 * Top app bar variant whose expanded title area accepts arbitrary content. The measurement
 * and placement rules mirror TopAppBarLayout so the compact title stays centered while the
 * expanded content drives the collapse range.
 */
@Composable
fun CollapsibleContentTopAppBar(
    title: String,
    scrollBehavior: ScrollBehavior,
    modifier: Modifier = Modifier,
    color: Color = MiuixTheme.colorScheme.surface,
    navigationIcon: @Composable () -> Unit = {},
    actions: @Composable RowScope.() -> Unit = {},
    expandedContentBehindToolbar: Boolean = false,
    applyWindowInsets: Boolean = true,
    expandedContent: @Composable () -> Unit,
) {
    val density = LocalDensity.current
    val toolbarHeightPx = with(density) { TopAppBarDefaults.CollapsedHeight.roundToPx() }
    val topInsetPx = if (expandedContentBehindToolbar && applyWindowInsets) {
        WindowInsets.systemBars.getTop(density)
    } else {
        0
    }
    val collapsedHeightPx = toolbarHeightPx + topInsetPx
    val heightOffset = remember(scrollBehavior) { { scrollBehavior.state.heightOffset } }
    val collapsedFraction = remember(scrollBehavior) { { scrollBehavior.state.collapsedFraction } }
    val expandedAlpha = remember(scrollBehavior) {
        { 1f - (collapsedFraction() * 3f).coerceIn(0f, 1f) }
    }
    val compactContentVisible by remember(scrollBehavior) {
        derivedStateOf { scrollBehavior.state.collapsedFraction * 3f >= 1f }
    }
    val compactTitleAlpha = remember { Animatable(if (compactContentVisible) 1f else 0f) }
    val compactTitleTranslationY = remember {
        Animatable(if (compactContentVisible) 0f else 20f)
    }

    LaunchedEffect(compactContentVisible) {
        if (compactContentVisible) {
            val showSpec = responseSpring<Float>(response = 0.3f, bounce = 0f)
            launch { compactTitleAlpha.animateTo(1f, showSpec) }
            launch { compactTitleTranslationY.animateTo(0f, showSpec) }
        } else {
            val hideSpec = responseSpring<Float>(response = 0.15f, bounce = 0f)
            launch { compactTitleAlpha.animateTo(0f, hideSpec) }
            launch { compactTitleTranslationY.animateTo(20f, hideSpec) }
        }
    }

    Layout(
        content = {
            Box(
                Modifier
                    .layoutId("navigationIcon")
                    .padding(start = 16.dp),
            ) {
                navigationIcon()
            }
            Box(
                Modifier
                    .layoutId("title")
                    .padding(horizontal = 16.dp)
                    .graphicsLayer {
                        alpha = compactTitleAlpha.value
                        translationY = compactTitleTranslationY.value
                    },
            ) {
                Text(
                    text = title,
                    color = MiuixTheme.colorScheme.onBackground,
                    fontSize = MiuixTheme.textStyles.title4.fontSize,
                    fontWeight = FontWeight.Medium,
                    overflow = TextOverflow.Ellipsis,
                    softWrap = false,
                )
            }
            Box(
                Modifier
                    .layoutId("actions")
                    .padding(end = 16.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (compactContentVisible) actions()
                }
            }
            Box(
                Modifier
                    .layoutId("expandedContent")
                    .then(
                        if (expandedContentBehindToolbar) {
                            Modifier
                        } else {
                            Modifier.padding(top = TopAppBarDefaults.CollapsedHeight)
                        },
                    )
                    .graphicsLayer { alpha = expandedAlpha() },
            ) {
                Box(
                    modifier = Modifier
                        .offset { IntOffset(0, heightOffset().fastRoundToInt()) }
                        .onSizeChanged { size ->
                            val expansionHeight = if (expandedContentBehindToolbar) {
                                (size.height - collapsedHeightPx).coerceAtLeast(0)
                            } else {
                                size.height
                            }
                            val limit = -expansionHeight.toFloat()
                            if (scrollBehavior.state.heightOffsetLimit != limit) {
                                scrollBehavior.state.heightOffsetLimit = limit
                            }
                        },
                ) {
                    expandedContent()
                }
            }
        },
        modifier = modifier
            .background(color)
            .then(
                if (!applyWindowInsets) {
                    Modifier
                } else {
                    Modifier
                        .windowInsetsPadding(
                            WindowInsets.displayCutout.only(WindowInsetsSides.Horizontal),
                        )
                        .windowInsetsPadding(
                            WindowInsets.navigationBars.only(WindowInsetsSides.Horizontal),
                        )
                        .then(
                            if (expandedContentBehindToolbar) {
                                Modifier
                            } else {
                                Modifier.windowInsetsPadding(
                                    WindowInsets.systemBars.only(WindowInsetsSides.Top),
                                )
                            },
                        )
                },
            )
            .clipToBounds()
            .pointerInput(Unit) { detectTapGestures { } },
    ) { measurables, constraints ->
        val navigation = measurables.fastFirst { it.layoutId == "navigationIcon" }
            .measure(constraints.copy(minWidth = 0, minHeight = 0))
        val actionIcons = measurables.fastFirst { it.layoutId == "actions" }
            .measure(constraints.copy(minWidth = 0, minHeight = 0))
        val availableTitleWidth = if (constraints.maxWidth == Constraints.Infinity) {
            constraints.maxWidth
        } else {
            (constraints.maxWidth - navigation.width - actionIcons.width).coerceAtLeast(0)
        }
        val title = measurables.fastFirst { it.layoutId == "title" }
            .measure(
                constraints.copy(
                    minWidth = 0,
                    maxWidth = if (availableTitleWidth == Constraints.Infinity) {
                        availableTitleWidth
                    } else {
                        (availableTitleWidth * 0.7f).fastRoundToInt()
                    },
                    minHeight = 0,
                ),
            )
        val expanded = measurables.fastFirst { it.layoutId == "expandedContent" }
            .measure(
                constraints.copy(
                    minWidth = 0,
                    minHeight = 0,
                    maxHeight = Constraints.Infinity,
                ),
            )
        val expansion = (expanded.height - collapsedHeightPx).coerceAtLeast(0)
        val barHeight = (collapsedHeightPx + expansion + heightOffset().fastRoundToInt())
            .coerceIn(collapsedHeightPx, collapsedHeightPx + expansion)
        val verticalCenter = topInsetPx + toolbarHeightPx / 2

        layout(constraints.maxWidth, barHeight) {
            expanded.placeRelative(x = 0, y = 0)
            navigation.placeRelative(
                x = 0,
                y = verticalCenter - navigation.height / 2,
            )
            var titleX = (constraints.maxWidth - title.width) / 2
            if (titleX < navigation.width) {
                titleX = navigation.width
            } else if (titleX + title.width > constraints.maxWidth - actionIcons.width) {
                titleX = constraints.maxWidth - actionIcons.width - title.width
            }
            title.placeRelative(
                x = titleX,
                y = verticalCenter - title.height / 2,
            )
            actionIcons.placeRelative(
                x = constraints.maxWidth - actionIcons.width,
                y = verticalCenter - actionIcons.height / 2,
            )
        }
    }
}

@Composable
fun CollapsibleMarketScaffold(
    title: String,
    onBack: () -> Unit,
    actions: @Composable RowScope.() -> Unit = {},
    expandedContentBehindToolbar: Boolean = false,
    expandedNavigationIconTint: Color = MiuixTheme.colorScheme.onBackground,
    showNavigationIcon: Boolean = true,
    applyWindowInsets: Boolean = true,
    expandedContent: @Composable () -> Unit,
    content: @Composable (
        innerPadding: PaddingValues,
        backdropModifier: Modifier,
        scrollBehavior: ScrollBehavior,
    ) -> Unit,
) {
    val scrollBehavior = MiuixScrollBehavior()
    val backdrop = rememberBlurBackdrop()
    val blurActive = backdrop != null
    val barColor = if (blurActive) Color.Transparent else MiuixTheme.colorScheme.surface
    val navigationIconTint = if (expandedContentBehindToolbar) {
        lerp(
            expandedNavigationIconTint,
            MiuixTheme.colorScheme.onBackground,
            (scrollBehavior.state.collapsedFraction * 3f).coerceIn(0f, 1f),
        )
    } else {
        MiuixTheme.colorScheme.onBackground
    }

    Scaffold(
        topBar = {
            CompositionLocalProvider(
                LocalPageBackdrop provides backdrop,
            ) {
                BlurredBar(backdrop = backdrop, blurActive = blurActive) {
                    CollapsibleContentTopAppBar(
                        title = title,
                        color = barColor,
                        scrollBehavior = scrollBehavior,
                        navigationIcon = {
                            if (showNavigationIcon) {
                                val layoutDirection = LocalLayoutDirection.current
                                IconButton(onClick = onBack) {
                                    Icon(
                                        imageVector = MiuixIcons.Back,
                                        contentDescription = stringResource(Res.string.back),
                                        tint = navigationIconTint,
                                        modifier = Modifier.graphicsLayer {
                                            scaleX = if (layoutDirection == LayoutDirection.Rtl) -1f else 1f
                                        },
                                    )
                                }
                            }
                        },
                        actions = actions,
                        expandedContentBehindToolbar = expandedContentBehindToolbar,
                        applyWindowInsets = applyWindowInsets,
                        expandedContent = expandedContent,
                    )
                }
            }
        },
        contentWindowInsets = if (applyWindowInsets) {
            WindowInsets.systemBars.union(WindowInsets.displayCutout)
        } else {
            WindowInsets(0)
        },
    ) { innerPadding ->
        val backdropModifier = if (backdrop != null) Modifier.layerBackdrop(backdrop) else Modifier
        CompositionLocalProvider(
            LocalPageBackdrop provides backdrop,
        ) {
            content(innerPadding, backdropModifier, scrollBehavior)
        }
    }
}

/**
 * 推進子頁面共用的可折疊磨砂頂欄腳手架。
 */
@Composable
fun MarketScaffold(
    title: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    actions: @Composable RowScope.() -> Unit = {},
    bottomContent: @Composable (ScrollBehavior) -> Unit = {},
    content: @Composable (innerPadding: PaddingValues, backdropModifier: Modifier, scrollBehavior: ScrollBehavior) -> Unit,
) {
    val scrollBehavior = MiuixScrollBehavior()
    val backdrop = rememberBlurBackdrop()
    val blurActive = backdrop != null
    val barColor = if (blurActive) Color.Transparent else MiuixTheme.colorScheme.surface

    Scaffold(
        modifier = modifier,
        topBar = {
            CompositionLocalProvider(
                LocalPageBackdrop provides backdrop,
            ) {
                AdaptiveTopAppBar(
                    title = title,
                    color = barColor,
                    scrollBehavior = scrollBehavior,
                    navigationIcon = {
                        val layoutDirection = LocalLayoutDirection.current
                        IconButton(onClick = onBack) {
                            Icon(
                                imageVector = MiuixIcons.Back,
                                contentDescription = stringResource(Res.string.back),
                                tint = MiuixTheme.colorScheme.onBackground,
                                modifier = Modifier.graphicsLayer {
                                    scaleX = if (layoutDirection == LayoutDirection.Rtl) -1f else 1f
                                },
                            )
                        }
                    },
                    actions = actions,
                    bottomContent = { bottomContent(scrollBehavior) },
                )
            }
        },
    ) { innerPadding ->
        val backdropModifier = if (backdrop != null) Modifier.layerBackdrop(backdrop) else Modifier
        CompositionLocalProvider(
            LocalPageBackdrop provides backdrop,
        ) {
            content(innerPadding, backdropModifier, scrollBehavior)
        }
    }
}

/**
 * 底部導航各分頁共用的無返回鈕折疊頂欄腳手架。
 */
@Composable
fun MainTabScaffold(
    title: String,
    actions: @Composable RowScope.() -> Unit = {},
    settingsHomeStyle: Boolean = false,
    bottomContent: @Composable () -> Unit = {},
    content: @Composable (topPadding: Dp, backdropModifier: Modifier, scrollBehavior: ScrollBehavior) -> Unit,
) {
    val scrollBehavior = MiuixScrollBehavior()
    val backdrop = rememberBlurBackdrop()
    val blurActive = backdrop != null
    val barColor = if (blurActive) Color.Transparent else MiuixTheme.colorScheme.surface

    Scaffold(
        topBar = {
            CompositionLocalProvider(
                LocalPageBackdrop provides backdrop,
            ) {
                AdaptiveTopAppBar(
                    title = title,
                    color = barColor,
                    scrollBehavior = scrollBehavior,
                    actions = actions,
                    settingsHomeStyle = settingsHomeStyle,
                    bottomContent = bottomContent,
                )
            }
        },
    ) { innerPadding ->
        val backdropModifier = if (backdrop != null) Modifier.layerBackdrop(backdrop) else Modifier
        CompositionLocalProvider(
            LocalPageBackdrop provides backdrop,
        ) {
            content(innerPadding.calculateTopPadding(), backdropModifier, scrollBehavior)
        }
    }
}

/** 動態頁專屬頂欄：只顯示折疊大標題，頂部與底部使用漸層模糊過渡。 */
@Composable
fun HidingMainTabScaffold(
    title: String,
    modifier: Modifier = Modifier,
    bottomTransitionHeight: Dp = 0.dp,
    actions: @Composable RowScope.() -> Unit = {},
    content: @Composable (topPadding: Dp, backdropModifier: Modifier, scrollBehavior: ScrollBehavior) -> Unit,
) {
    val scrollBehavior = MiuixScrollBehavior()
    val density = LocalDensity.current
    val surfaceColor = MiuixTheme.colorScheme.surface
    val statusBarGradientHeight = with(density) {
        (WindowInsets.statusBars.getTop(density).toDp() * 2).coerceAtLeast(56.dp)
    }
    val backdrop = rememberBlurBackdrop()
    val useProgressiveBlur = backdrop != null

    Scaffold(
        modifier = modifier,
        topBar = {
            CompositionLocalProvider(
                LocalPageBackdrop provides backdrop,
            ) {
                Box {
                    TopAppBar(
                        title = "",
                        largeTitle = title,
                        color = Color.Transparent,
                        scrollBehavior = scrollBehavior,
                        actions = actions,
                    )
                    if (useProgressiveBlur) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(statusBarGradientHeight)
                                .graphicsLayer { alpha = scrollBehavior.state.collapsedFraction }
                                .progressiveBarBlur(backdrop),
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(statusBarGradientHeight)
                                .graphicsLayer { alpha = scrollBehavior.state.collapsedFraction }
                                .background(
                                    Brush.verticalGradient(
                                        0f to surfaceColor.copy(alpha = 0.8f),
                                        1f to surfaceColor.copy(alpha = 0f),
                                    )
                                ),
                        )
                    }
                }
            }
        },
    ) { innerPadding ->
        val backdropModifier = if (backdrop != null) Modifier.layerBackdrop(backdrop) else Modifier
        CompositionLocalProvider(
            LocalPageBackdrop provides backdrop,
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                content(innerPadding.calculateTopPadding(), backdropModifier, scrollBehavior)
                if (bottomTransitionHeight > 0.dp) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .height(bottomTransitionHeight)
                            .then(
                                if (useProgressiveBlur) {
                                    Modifier.progressiveBottomBarBlur(backdrop)
                                } else {
                                    Modifier.background(
                                        Brush.verticalGradient(
                                            0f to surfaceColor.copy(alpha = 0f),
                                            1f to surfaceColor.copy(alpha = 0.8f),
                                        ),
                                    )
                                },
                            ),
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalScrollBarApi::class)
@Composable
fun BoxScope.MiuixVerticalScrollBar(
    listState: LazyListState,
    trackPadding: PaddingValues = PaddingValues(0.dp),
    modifier: Modifier = Modifier,
) {
    VerticalScrollBar(
        adapter = rememberScrollBarAdapter(listState),
        modifier = modifier.align(Alignment.CenterEnd).fillMaxHeight(),
        trackPadding = trackPadding,
    )
}

@OptIn(ExperimentalScrollBarApi::class)
@Composable
fun BoxScope.MiuixVerticalScrollBar(
    gridState: LazyGridState,
    trackPadding: PaddingValues = PaddingValues(0.dp),
    modifier: Modifier = Modifier,
) {
    VerticalScrollBar(
        adapter = rememberScrollBarAdapter(gridState),
        modifier = modifier.align(Alignment.CenterEnd).fillMaxHeight(),
        trackPadding = trackPadding,
    )
}

fun Modifier.deferredTopPadding(top: () -> Dp): Modifier = layout { measurable, constraints ->
    val topPx = top().roundToPx().coerceAtLeast(0)
    val placeable = measurable.measure(
        Constraints(
            minWidth = constraints.minWidth,
            maxWidth = constraints.maxWidth,
            minHeight = (constraints.minHeight - topPx).coerceAtLeast(0),
            maxHeight = if (constraints.maxHeight == Constraints.Infinity) {
                Constraints.Infinity
            } else {
                (constraints.maxHeight - topPx).coerceAtLeast(0)
            },
        ),
    )
    val width = constraints.constrainWidth(placeable.width)
    val height = constraints.constrainHeight(placeable.height + topPx)
    layout(width, height) {
        placeable.place(0, topPx)
    }
}

/** 標準頁面卡片外距。 */
val PageHorizontalPadding = 16.dp

/** 頁面與頂/底欄間的標準垂直間隙。 */
val PageVerticalPadding = 12.dp

/**
 * 全專案通用的分組標題。搭配 16.dp 頁邊距與 16.dp 卡片內邊距使用 32.dp 水平縮排
 * （對齊 `PreferenceCategoryDefaults.TitleMarginStartLarge`）。
 */
@Composable
fun SectionTitle(
    text: String,
    modifier: Modifier = Modifier,
    topPadding: Dp = 20.dp,
) {
    SmallTitle(
        text = text,
        modifier = modifier,
        insideMargin = PaddingValues(start = 32.dp, top = topPadding, end = 32.dp, bottom = 8.dp),
    )
}
