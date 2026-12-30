# AppMarket 设计与开发规范

Kotlin Multiplatform（Android + Desktop）跨平台应用商店客户端，包名根路径为 `top.app.market`，UI 基于 **Compose Multiplatform 1.13.0 + miuix 0.9.5-rc07（`top.yukonga.miuix.kmp.*`）**。

项目架构、模块边界与安装管线说明见 [ARCHITECTURE.md](ARCHITECTURE.md)。

---

## 一、UI 设计规范：布局与间距

全局布局常量定义在 [MarketScaffold.kt](app/shared/src/commonMain/kotlin/top/app/market/ui/component/MarketScaffold.kt)：

- **页面水平边距 `PageHorizontalPadding = 16.dp`**：所有卡片与独立区块的左右外距一律引用该常量，不写字面量。
- **页面垂直出入距 `PageVerticalPadding = 12.dp`**：所有滚动页面「顶栏底部 → 内容顶部」「内容末尾 → 页面底部」的额外留白一律引用该常量。
  - 出入距统一通过列表 `contentPadding` 实现（顶部 `顶栏 padding + PageVerticalPadding`、底部 `innerPadding/bottomPadding + PageVerticalPadding`），不用首 / 末 `Spacer` item 承载。
  - `bottomPadding: Dp` 参数只出现在主 Tab 页签名里（外层 `MainPage` 持有底栏，需透传其高度）；二级推入页一律使用自身脚手架的 `innerPadding`，签名不带 `bottomPadding`。
- **卡片 / 区块垂直间距**：普通列表 / 卡片间距为 `12.dp`～`20.dp`（设置卡片区块与详情主列表为 `16.dp`～`20.dp`），卡片自身不携带外部垂直边距，垂直节奏统一由列表 `verticalArrangement` 或分节标题控制。
- **分组标题与对齐规则**：
  - **设置 / 偏好页面**：使用 `PreferenceCategory`搭配 `Card { CardListGroup { ... } }`；此时 `LazyColumn` 的 `contentPadding` **不要叠加 `PageHorizontalPadding`**，而是给每张 `Card` 加 `.padding(horizontal = PageHorizontalPadding)`，避免 `PreferenceCategory` 产生双重缩排（`16dp + 32dp`）。非首个分节使用 `Modifier.padding(top = PreferenceCategoryDefaults.TopMarginLarge)`。
  - **常规内容页**：使用 `SectionTitle`（封装 miuix `SmallTitle`，水平内边距 `32.dp` = `16.dp` 卡片外距 + `16.dp` 卡片内距；上方默认 `20.dp`，紧贴顶栏时传 `topPadding = 0.dp`；标题与下方内容间距 `8.dp`）。
- **视觉连续分段列表**：`LazyColumn` 禁止单 item 内塞入整卡多行；动态长列表统一拆成独立 item，并用 [SegmentedCard.kt](app/shared/src/commonMain/kotlin/top/app/market/ui/component/SegmentedCard.kt) 的 `CardSegmentContainer(isFirst, isLast, dividerStartPadding)` 无缝拼接（列表 `spacedBy(0.dp)`），保证回收性能与 `HorizontalDivider` 一致性。
- **特例页面**：关于页（视差背景）、今日文章页（沉浸式卡片）、悬浮液态玻璃底栏（`FloatingBottomBar.kt`、`ui/component/liquid/*`、`ui/component/animation/*` 为独立保留特效，未经明确要求不改动）。

---

## 二、UI 设计规范：miuix 组件

- 全面使用 miuix 0.9.5-rc07（`top.yukonga.miuix.kmp.*`）组件与 `MiuixTheme.colorScheme` / `textStyles`，图标用 `MiuixIcons`。
- miuix 没有的组件放在 [ui/miuix](app/shared/src/commonMain/kotlin/top/app/market/ui/miuix)（对话框按钮栏、分组列表、空态、Chip、搜索历史、安装进度按钮等），业务页不要重复实现。
- 页内弹窗与底部抽屉使用 `Overlay*`，Scaffold 外的全局弹窗使用 `WindowDialog`。
- 自定义圆角优先使用 `top.yukonga.miuix.kmp.squircle.*`。
- 背景模糊统一封装在 [BlurExt.kt](app/shared/src/commonMain/kotlin/top/app/market/ui/component/blur/BlurExt.kt)，同一 `layerBackdrop` 只挂载在一个容器上。

---

## 三、UI 设计规范：按钮

- 常规操作按钮统一使用 [AppButton.kt](app/shared/src/commonMain/kotlin/top/app/market/ui/component/AppButton.kt) 中的 `AppButton` / `AppTextButton` / `AppCompactButton` / `AppActionButton`（异步提交按钮可使用 `LoadingButton`），避免在业务页直接散写原生 `Button`。
- `AppActionButton` 的下载 / 安装进度态使用 `InstallLoadProgress`，同时保留莫奈取色下的 WCAG 对比度自适应（`contrastColor` / `contrastRatio`）。
- 按钮文字经由 `AppButtonText`：默认采用 `MiuixTheme.textStyles.body2`，窄按钮超宽时按 `0.5.sp` 步进自动缩字至最小 `8.sp` 再省略号。
- 按钮样式调整集中在 `AppButton.kt` 一处完成，不通过覆盖主题 `textStyles` 实现。

---

## 四、通用编码约束

- **用户反馈**：轻量提示统一调用 `uiPlatform.showToast(message)`。
- **国际化（i18n）**：所有用户可见字符串必须定义在四份 Compose Resources `strings.xml`（`values`、`values-zh`、`values-zh-rTW`、`values-zh-rHK`）并通过 `stringResource(Res.string.xxx)` 引用，禁止硬编码；日志用英文，代码注释用中文。
- **状态收集**：Composable 中收集 `Flow` 一律使用 `collectAsStateWithLifecycle()`，禁止 `collectAsState()`。
- **可复用组件 API**：`ui/component/*` 中的可复用 Composable 将 `modifier: Modifier = Modifier` 暴露为首个可选参数并应用到根节点。
- **主色与深色模式**：AMOLED 纯黑仅覆写底层与顶/底栏背景为 `Color.Black`，保留 miuix 原生浮层与卡片层次；禁止按 `amoledDark` 手动把弹窗或卡片背景强改成不透明纯色。

---

## 五、构建与测试验证

构建不绑定单一 JDK 版本，本机（JDK 21–25）与 CI（Microsoft Build of OpenJDK 25）均可直接编译；所有模块的字节码输出目标固定为 `ProjectConfig.JVM_TARGET = 21`（Desktop 端额外启用 `-Xjdk-release=21`），避免 Android 产物出现 D8/R8 不兼容的高版本字节码。Android 最低支持版本为 Android 9.0（`ProjectConfig.Android.MIN_SDK = 28`），APK 签名统一采用 v3（并保留 v4 `.idsig` 增量校验，禁用 v1/v2）。

修改代码后，至少执行受影响模块的测试与双平台编译；涉及 UI / miuix 变更时需同步验证 Desktop ProGuard：

```bash
# 全套测试 + Android / Desktop 编译 + Desktop ProGuard（Linux / macOS）
./gradlew :domain:desktopTest :data:desktopTest :app:shared:desktopTest \
  :app:shared:compileAndroidMain :app:shared:compileKotlinDesktop \
  :app:android:compileDebugKotlin :app:desktop:proguardReleaseJars

# Windows PowerShell
.\gradlew.bat :app:shared:compileKotlinDesktop :app:shared:compileAndroidMain :app:shared:desktopTest
```
