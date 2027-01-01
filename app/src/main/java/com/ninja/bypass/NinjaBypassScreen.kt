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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
import top.yukonga.miuix.kmp.basic.Button
import top.yukonga.miuix.kmp.basic.ButtonDefaults
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.CardDefaults
import top.yukonga.miuix.kmp.basic.CircularProgressIndicator
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.IconButton
import top.yukonga.miuix.kmp.basic.ProgressIndicatorDefaults
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.basic.SmallTopAppBar
import top.yukonga.miuix.kmp.basic.Surface
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TextField
import top.yukonga.miuix.kmp.basic.TextFieldDefaults
import top.yukonga.miuix.kmp.blur.layerBackdrop
import top.yukonga.miuix.kmp.blur.rememberLayerBackdrop
import top.yukonga.miuix.kmp.glass.GlassNavigationBar
import top.yukonga.miuix.kmp.glass.GlassNavigationItem
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.InfoFill
import top.yukonga.miuix.kmp.icon.symbol.SecurityBolt
import top.yukonga.miuix.kmp.material.isRuntimeShaderSupported
import top.yukonga.miuix.kmp.symbol.toImageVector
import top.yukonga.miuix.kmp.theme.MiuixTheme

private const val TAB_BYPASS = 0
private const val TAB_ABOUT = 1

/**
 * 忍者绕过主界面（MIUIX 0.9.5）。
 * 顶部小标题栏 + 分页内容 + 底部悬浮液态玻璃导航栏（GlassNavigationBar）。
 */
@Composable
fun NinjaBypassScreen(
    viewModel: BypassViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val keyboard = LocalSoftwareKeyboardController.current
    val clipboard = LocalClipboardManager.current

    val colors = MiuixTheme.colorScheme
    var selectedTab by remember { mutableIntStateOf(TAB_BYPASS) }

    // 给玻璃导航栏做背景采样的图层（模糊需要跑马灯 shader，低端机自动降级）
    val backdrop = rememberLayerBackdrop(backgroundColor = colors.surface)
    val blurEnabled = remember { isRuntimeShaderSupported() }

    Scaffold(
        containerColor = colors.background,
        topBar = {
            SmallTopAppBar(
                title = if (selectedTab == TAB_BYPASS) "忍者绕过" else "关于",
                navigationIcon = {
                    Icon(
                        imageVector = MiuixIcons.Symbol.SecurityBolt.toImageVector(),
                        contentDescription = null,
                        tint = colors.primary,
                        modifier = Modifier.padding(start = 16.dp, end = 4.dp)
                    )
                }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // 内容层（玻璃栏从这一层采样）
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
                        clipboard = clipboard
                    )
                    else -> AboutPage()
                }
            }

            // 悬浮液态玻璃底部导航栏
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
    clipboard: androidx.compose.ui.platform.ClipboardManager
) {
    val colors = MiuixTheme.colorScheme
    val textStyles = MiuixTheme.textStyles

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
    ) {
        Spacer(Modifier.height(8.dp))

        // ============ 输入卡片 ============
        Card(
            modifier = Modifier.fillMaxWidth(),
            cornerRadius = 16.dp,
            insideMargin = PaddingValues(16.dp),
            colors = CardDefaults.defaultColors(
                color = colors.surfaceContainer,
                contentColor = colors.onSurfaceContainer
            )
        ) {
            Text(
                text = "目标链接",
                style = textStyles.subtitle,
                color = colors.onSurfaceVariantSummary
            )
            Spacer(Modifier.height(8.dp))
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

        Spacer(Modifier.height(16.dp))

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

        Spacer(Modifier.height(16.dp))

        // ============ 结果区 ============
        Card(
            modifier = Modifier.fillMaxWidth(),
            cornerRadius = 16.dp,
            insideMargin = PaddingValues(16.dp),
            colors = CardDefaults.defaultColors(
                color = colors.surfaceContainer,
                contentColor = colors.onSurfaceContainer
            )
        ) {
            Text(
                text = "结果",
                style = textStyles.title4,
                color = colors.onSurface
            )
            Spacer(Modifier.height(12.dp))

            when {
                state.loading -> LoadingIndicator()

                state.failureMessage != null -> Text(
                    text = state.failureMessage ?: "",
                    style = textStyles.body1,
                    color = colors.error
                )

                state.result != null -> {
                    val result = state.result
                    if (result != null) ResultContent(
                        result = result,
                        onCopy = { text -> clipboard.setText(AnnotatedString(text)) }
                    )
                }

                else -> Text(
                    text = "等待输入…",
                    style = textStyles.body1,
                    color = colors.onSurfaceVariantSummary
                )
            }
        }

        // 给悬浮玻璃栏留出空间
        Spacer(Modifier.height(110.dp))
        Spacer(Modifier.navigationBarsPadding())
    }
}

/** 加载中的转圈指示器 */
@Composable
private fun LoadingIndicator() {
    val colors = MiuixTheme.colorScheme
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        CircularProgressIndicator(
            size = 32.dp,
            strokeWidth = 3.dp
        )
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
 *  - 卡密(key)：独立卡片 + 右侧复制按钮（重点）
 *  - 作者 / QQ群：次要信息
 */
@Composable
private fun ResultContent(
    result: BypassResult,
    onCopy: (String) -> Unit
) {
    val colors = MiuixTheme.colorScheme
    val textStyles = MiuixTheme.textStyles

    Column {
        val error = result.error
        if (!error.isNullOrEmpty()) {
            Text(
                text = error,
                style = textStyles.body1,
                color = colors.error
            )
            Spacer(Modifier.height(12.dp))
        }

        val key = result.key
        if (key.isNullOrEmpty()) {
            Surface(
                color = colors.surfaceContainerHigh,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "未获取到卡密",
                    style = textStyles.body2,
                    color = colors.onSurfaceVariantSummary,
                    modifier = Modifier.padding(16.dp)
                )
            }
        } else {
            Surface(
                color = colors.primaryContainer,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 8.dp, top = 12.dp, bottom = 12.dp),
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

        Spacer(Modifier.height(12.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(text = "作者", style = textStyles.footnote1, color = colors.onSurfaceVariantSummary)
            Spacer(Modifier.width(8.dp))
            Text(text = result.author, style = textStyles.body2, color = colors.onSurface)
        }

        Spacer(Modifier.height(6.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(text = "QQ群", style = textStyles.footnote1, color = colors.onSurfaceVariantSummary)
            Spacer(Modifier.width(8.dp))
            Text(text = result.qqGroup, style = textStyles.body2, color = colors.onSurface)
            Spacer(Modifier.width(4.dp))
            if (result.qqGroup.isNotEmpty() && result.qqGroup != "-") {
                IconButton(
                    onClick = { onCopy(result.qqGroup) },
                    modifier = Modifier.size(28.dp),
                    cornerRadius = 14.dp
                ) {
                    Icon(
                        imageVector = Icons.Filled.ContentCopy,
                        contentDescription = "复制QQ群",
                        tint = colors.onSurfaceVariantSummary,
                        modifier = Modifier.size(15.dp)
                    )
                }
            }
        }
    }
}

/** 关于页 */
@Composable
private fun AboutPage() {
    val colors = MiuixTheme.colorScheme
    val textStyles = MiuixTheme.textStyles

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
    ) {
        Spacer(Modifier.height(8.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            cornerRadius = 16.dp,
            insideMargin = PaddingValues(16.dp),
            colors = CardDefaults.defaultColors(
                color = colors.surfaceContainer,
                contentColor = colors.onSurfaceContainer
            )
        ) {
            Text(text = "忍者绕过", style = textStyles.title4, color = colors.onSurface)
            Spacer(Modifier.height(8.dp))
            Text(
                text = "接口：https://arkhub.asia/delta",
                style = textStyles.body2,
                color = colors.onSurfaceVariantSummary
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "仅支持 DELTA 链接（https://auth.platorelay.com/a?d= 开头）",
                style = textStyles.body2,
                color = colors.onSurfaceVariantSummary
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "版本 1.0.0 · MIUIX 0.9.5 · Kotlin 2.5.0 · compileSdk 37.2",
                style = textStyles.footnote1,
                color = colors.onSurfaceVariantSummary
            )
        }

        Spacer(Modifier.height(110.dp))
        Spacer(Modifier.navigationBarsPadding())
    }
}
