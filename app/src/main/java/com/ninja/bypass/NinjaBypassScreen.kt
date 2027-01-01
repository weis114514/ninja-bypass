package com.ninja.bypass

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import top.yukonga.miuix.kmp.basic.BasicComponent
import top.yukonga.miuix.kmp.basic.BasicComponentDefaults
import top.yukonga.miuix.kmp.basic.Button
import top.yukonga.miuix.kmp.basic.ButtonDefaults
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.CircularProgressIndicator
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.IconButton
import top.yukonga.miuix.kmp.basic.MiuixScrollBehavior
import top.yukonga.miuix.kmp.basic.ProgressIndicatorDefaults
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.basic.ScrollBehavior
import top.yukonga.miuix.kmp.basic.SmallTitle
import top.yukonga.miuix.kmp.basic.Surface
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TextField
import top.yukonga.miuix.kmp.basic.TextFieldDefaults
import top.yukonga.miuix.kmp.blur.layerBackdrop
import top.yukonga.miuix.kmp.blur.rememberLayerBackdrop
import top.yukonga.miuix.kmp.glass.GlassNavigationBar
import top.yukonga.miuix.kmp.glass.GlassNavigationItem
import top.yukonga.miuix.kmp.glass.GlassTopAppBar
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.InfoFill
import top.yukonga.miuix.kmp.icon.symbol.SecurityBolt
import top.yukonga.miuix.kmp.material.isRuntimeShaderSupported
import top.yukonga.miuix.kmp.symbol.toImageVector
import top.yukonga.miuix.kmp.theme.MiuixTheme

private const val TAB_BYPASS = 0
private const val TAB_ABOUT = 1

/**
 * 忍者绕过主界面（MIUIX 0.9.5 原生风格）。
 */
@Composable
fun NinjaBypassScreen(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    onThemeModeChange: (ThemeMode) -> Unit = {},
    viewModel: BypassViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val keyboard = LocalSoftwareKeyboardController.current
    val clipboard = LocalClipboardManager.current

    val colors = MiuixTheme.colorScheme
    var selectedTab by remember { mutableIntStateOf(TAB_BYPASS) }
    val scrollBehavior = MiuixScrollBehavior()

    val backdrop = rememberLayerBackdrop(backgroundColor = colors.surface)
    val blurEnabled = remember { isRuntimeShaderSupported() }

    Scaffold(
        containerColor = colors.background,
        topBar = {
            GlassTopAppBar(
                title = if (selectedTab == TAB_BYPASS) "忍者绕过" else "关于",
                subtitle = state.quotaText ?: if (selectedTab == TAB_BYPASS) "仅支持 DELTA" else "Shuang",
                scrollBehavior = scrollBehavior,
                backdrop = if (blurEnabled) backdrop else null,
                actions = {
                    // 右上角：深浅色切换
                    IconButton(
                        onClick = {
                            onThemeModeChange(
                                when (themeMode) {
                                    ThemeMode.SYSTEM -> ThemeMode.DARK
                                    ThemeMode.DARK -> ThemeMode.LIGHT
                                    ThemeMode.LIGHT -> ThemeMode.SYSTEM
                                }
                            )
                        },
                        modifier = Modifier.size(40.dp),
                        cornerRadius = 20.dp
                    ) {
                        Icon(
                            imageVector = when (themeMode) {
                                ThemeMode.DARK -> Icons.Filled.DarkMode
                                ThemeMode.LIGHT -> Icons.Filled.LightMode
                                ThemeMode.SYSTEM -> Icons.Filled.WbSunny
                            },
                            contentDescription = "切换主题",
                            tint = colors.onSurface,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        Box(modifier = Modifier.fillMaxSize()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .then(if (blurEnabled) Modifier.layerBackdrop(backdrop) else Modifier)
            ) {
                when (selectedTab) {
                    TAB_BYPASS -> BypassPage(
                        state = state,
                        viewModel = viewModel,
                        keyboard = keyboard,
                        clipboard = clipboard,
                        scrollBehavior = scrollBehavior,
                        contentPadding = innerPadding
                    )
                    else -> AboutPage(scrollBehavior = scrollBehavior, contentPadding = innerPadding)
                }
            }

            GlassNavigationBar(
                items = listOf(
                    GlassNavigationItem(
                        icon = MiuixIcons.Symbol.SecurityBolt.toImageVector(),
                        label = "绕过"
                    ),
                    GlassNavigationItem(
                        icon = MiuixIcons.Symbol.InfoFill.toImageVector(),
                        label = "关于"
                    )
                ),
                selectedIndex = selectedTab,
                onSelect = { selectedTab = it },
                backdrop = if (blurEnabled) backdrop else null,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(horizontal = 24.dp)
            )
        }
    }
}

/** 绕过页 */
@Composable
private fun BypassPage(
    state: BypassUiState,
    viewModel: BypassViewModel,
    keyboard: androidx.compose.ui.platform.SoftwareKeyboardController?,
    clipboard: androidx.compose.ui.platform.ClipboardManager,
    scrollBehavior: ScrollBehavior,
    contentPadding: PaddingValues
) {
    val colors = MiuixTheme.colorScheme
    val textStyles = MiuixTheme.textStyles

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .nestedScroll(scrollBehavior.nestedScrollConnection),
        contentPadding = PaddingValues(
            start = 12.dp,
            end = 12.dp,
            top = contentPadding.calculateTopPadding() + 8.dp,
            bottom = contentPadding.calculateBottomPadding() + 110.dp
        )
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {

                // ============ 链接输入 ============
                SmallTitle(text = "目标链接")
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        TextField(
                            value = state.input,
                            onValueChange = viewModel::onInputChange,
                            modifier = Modifier.fillMaxWidth(),
                            label = "粘贴链接",
                            useLabelAsPlaceholder = true,
                            colors = TextFieldDefaults.textFieldColors(
                                backgroundColor = colors.secondaryContainer,
                                labelColor = colors.onSecondaryContainer,
                                borderColor = if (state.inputError != null) colors.error else colors.primary
                            ),
                            singleLine = true,
                            trailingIcon = {
                                // 一键清空
                                if (state.input.isNotEmpty()) {
                                    IconButton(
                                        onClick = viewModel::onClearInput,
                                        modifier = Modifier.size(36.dp),
                                        cornerRadius = 18.dp
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Close,
                                            contentDescription = "清空输入",
                                            tint = colors.onSurfaceVariantSummary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            },
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                            keyboardActions = KeyboardActions(
                                onDone = {
                                    keyboard?.hide()
                                    viewModel.onBypassClick()
                                }
                            )
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = state.inputError ?: "仅支持 DELTA",
                            style = textStyles.footnote1,
                            color = if (state.inputError != null) colors.error else colors.onSurfaceVariantSummary
                        )
                    }
                }

                // ============ 绕过按钮 ============
                Button(
                    onClick = {
                        keyboard?.hide()
                        viewModel.onBypassClick()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    enabled = !state.loading,
                    cornerRadius = 16.dp,
                    colors = ButtonDefaults.buttonColorsPrimary()
                ) {
                    if (state.loading) {
                        CircularProgressIndicator(
                            size = 18.dp,
                            strokeWidth = 2.dp,
                            colors = ProgressIndicatorDefaults.progressIndicatorColors(
                                foregroundColor = colors.onPrimary,
                                backgroundColor = colors.onPrimary.copy(alpha = 0.25f)
                            )
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(text = "请求中…", color = colors.onPrimary)
                    } else {
                        Text(
                            text = "绕  过",
                            color = colors.onPrimary,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 3.sp
                        )
                    }
                }

                // ============ 结果 ============
                if (state.loading || state.failureMessage != null || state.result != null) {
                    SmallTitle(text = "结果")
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(vertical = 4.dp)) {
                            when {
                                state.loading -> LoadingIndicator()

                                state.failureMessage != null -> BasicComponent(
                                    title = "请求失败",
                                    summary = state.failureMessage ?: "",
                                    titleColor = BasicComponentDefaults.titleColor(colors.error),
                                    summaryColor = BasicComponentDefaults.summaryColor(colors.error)
                                )

                                state.result != null -> {
                                    val result = state.result
                                    if (result != null) ResultContent(result = result, onCopy = { text ->
                                        clipboard.setText(AnnotatedString(text))
                                    })
                                }
                            }
                        }
                    }
                }

                // ============ 历史记录 ============
                if (state.history.isNotEmpty()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        SmallTitle(text = "历史记录")
                        Spacer(Modifier.weight(1f))
                        Text(
                            text = "清空",
                            style = textStyles.footnote1,
                            color = colors.primary,
                            modifier = Modifier.padding(end = 14.dp)
                        )
                    }
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column {
                            state.history.forEach { entry ->
                                HistoryRow(
                                    entry = entry,
                                    onClick = { viewModel.onSelectHistory(entry) },
                                    onRemove = { viewModel.onRemoveHistory(entry) }
                                )
                            }
                        }
                    }
                } else {
                    SmallTitle(text = "历史记录")
                    Card(modifier = Modifier.fillMaxWidth()) {
                        BasicComponent(
                            title = "暂无记录",
                            summary = "成功获取的卡密会保存在这里"
                        )
                    }
                }
            }
        }
    }
}

/** 历史记录一行 */
@Composable
private fun HistoryRow(
    entry: HistoryEntry,
    onClick: () -> Unit,
    onRemove: () -> Unit
) {
    val colors = MiuixTheme.colorScheme
    BasicComponent(
        title = entry.key ?: "无卡密",
        summary = entry.shortLink,
        onClick = onClick,
        endActions = {
            IconButton(
                onClick = onRemove,
                modifier = Modifier.size(36.dp),
                cornerRadius = 18.dp
            ) {
                Icon(
                    imageVector = Icons.Filled.Close,
                    contentDescription = "删除这条记录",
                    tint = colors.onSurfaceVariantSummary,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    )
}

/** 加载中的转圈指示器 */
@Composable
private fun LoadingIndicator() {
    val colors = MiuixTheme.colorScheme
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 20.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        CircularProgressIndicator(size = 30.dp, strokeWidth = 3.dp)
        Spacer(Modifier.height(12.dp))
        Text(
            text = "正在请求接口…",
            style = MiuixTheme.textStyles.footnote1,
            color = colors.onSurfaceVariantSummary
        )
    }
}

/**
 * 结构化结果：
 *  - 卡密(key)：独立高亮块 + 复制按钮
 *  - 作者 / QQ群 / 公益剩余：BasicComponent 行
 */
@Composable
private fun ResultContent(
    result: BypassResult,
    onCopy: (String) -> Unit
) {
    val colors = MiuixTheme.colorScheme
    val textStyles = MiuixTheme.textStyles

    val error = result.error
    if (!error.isNullOrEmpty()) {
        BasicComponent(
            title = "接口返回错误",
            summary = error,
            titleColor = BasicComponentDefaults.titleColor(colors.error),
            summaryColor = BasicComponentDefaults.summaryColor(colors.error)
        )
    }

    val key = result.key
    if (key.isNullOrEmpty()) {
        BasicComponent(title = "卡密", summary = "未获取到卡密")
    } else {
        Surface(
            color = colors.primaryContainer,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 6.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 8.dp, top = 14.dp, bottom = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "卡密",
                        style = textStyles.footnote2,
                        color = colors.onPrimaryContainer.copy(alpha = 0.75f)
                    )
                    Spacer(Modifier.height(4.dp))
                    SelectionContainer {
                        Text(
                            text = key,
                            style = textStyles.body1,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Medium,
                            color = colors.onPrimaryContainer,
                            maxLines = 1,
                            overflow = TextOverflow.Visible
                        )
                    }
                }
                Spacer(Modifier.width(8.dp))
                IconButton(
                    onClick = { onCopy(key) },
                    modifier = Modifier.size(40.dp),
                    backgroundColor = colors.primary,
                    cornerRadius = 20.dp
                ) {
                    Icon(
                        imageVector = Icons.Filled.ContentCopy,
                        contentDescription = "复制卡密",
                        tint = colors.onPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }

    BasicComponent(title = "作者", summary = result.author)

    BasicComponent(
        title = "QQ群",
        summary = result.qqGroup,
        endActions = {
            if (result.qqGroup.isNotEmpty() && result.qqGroup != "-") {
                IconButton(
                    onClick = { onCopy(result.qqGroup) },
                    modifier = Modifier.size(36.dp),
                    cornerRadius = 18.dp
                ) {
                    Icon(
                        imageVector = Icons.Filled.ContentCopy,
                        contentDescription = "复制QQ群",
                        tint = colors.onSurfaceVariantSummary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    )

    val quota = result.remainingText
    if (!quota.isNullOrEmpty()) {
        BasicComponent(title = "公益剩余", summary = quota)
    }
}

/** 关于页 */
@Composable
private fun AboutPage(
    scrollBehavior: ScrollBehavior,
    contentPadding: PaddingValues
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .nestedScroll(scrollBehavior.nestedScrollConnection),
        contentPadding = PaddingValues(
            start = 12.dp,
            end = 12.dp,
            top = contentPadding.calculateTopPadding() + 8.dp,
            bottom = contentPadding.calculateBottomPadding() + 110.dp
        )
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                SmallTitle(text = "信息")
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column {
                        BasicComponent(title = "作者", summary = "Shuang")
                        BasicComponent(title = "版本", summary = "1.0.0")
                        BasicComponent(title = "接口", summary = "https://arkhub.asia/delta")
                    }
                }
            }
        }
    }
}
