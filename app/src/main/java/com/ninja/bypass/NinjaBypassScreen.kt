package com.ninja.bypass

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.basic.SmallTopAppBar
import top.yukonga.miuix.kmp.basic.Surface
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TextField
import top.yukonga.miuix.kmp.theme.MiuixTheme

/**
 * 忍者绕过主界面（MIUIX）。
 * Scaffold + SmallTopAppBar -> 输入卡片 -> 按钮 -> 结果区
 */
@Composable
fun NinjaBypassScreen(
    viewModel: BypassViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val keyboard = LocalSoftwareKeyboardController.current
    val clipboard = LocalClipboardManager.current

    val colors = MiuixTheme.colorScheme
    val textStyles = MiuixTheme.textStyles

    Scaffold(
        containerColor = colors.background,
        topBar = {
            SmallTopAppBar(
                title = "忍者绕过",
                navigationIcon = {
                    Icon(
                        imageVector = Icons.Filled.Bolt,
                        contentDescription = null,
                        tint = colors.primary,
                        modifier = Modifier.padding(start = 16.dp, end = 4.dp)
                    )
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.Top
        ) {
            Spacer(Modifier.height(8.dp))

            // ============ 输入卡片 ============
            Card(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 16.dp,
                insideMargin = androidx.compose.foundation.layout.PaddingValues(16.dp),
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
                    backgroundColor = colors.secondaryContainer,
                    borderColor = if (state.inputError != null) colors.error else colors.primary,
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

            // ============ 绕过按钮（加载时转圈） ============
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
                        colors = top.yukonga.miuix.kmp.basic.ProgressIndicatorDefaults.progressIndicatorColors(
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
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                cornerRadius = 16.dp,
                insideMargin = androidx.compose.foundation.layout.PaddingValues(16.dp),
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

                Box(modifier = Modifier.fillMaxSize()) {
                    when {
                        // --- 加载中：转圈动画 ---
                        state.loading -> LoadingIndicator()

                        // --- 网络/参数错误 ---
                        state.failureMessage != null -> Text(
                            text = state.failureMessage ?: "",
                            style = textStyles.body1,
                            color = colors.error
                        )

                        // --- 成功（含服务端返回 error 字段的情况） ---
                        // 注意：state.result 是 delegated property（by 委托），无法 smart cast，
                        // 必须先取到局部变量再判断/使用
                        state.result != null -> {
                            val result = state.result
                            if (result != null) ResultContent(
                                result = result,
                                onCopy = { text ->
                                    clipboard.setText(AnnotatedString(text))
                                }
                            )
                        }

                        // --- 空态 ---
                        else -> Text(
                            text = "等待输入…",
                            style = textStyles.body1,
                            color = colors.onSurfaceVariantSummary
                        )
                    }
                }
            }

            Spacer(Modifier.height(16.dp))
        }
    }
}

/** 加载中的转圈指示器 */
@Composable
private fun LoadingIndicator() {
    Column(
        modifier = Modifier.fillMaxSize(),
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
            color = MiuixTheme.colorScheme.onSurfaceVariantSummary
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

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        // 服务端返回错误（链接无效等）时，key 为 null
        val error = result.error
        if (!error.isNullOrEmpty()) {
            Text(
                text = error,
                style = textStyles.body1,
                color = colors.error
            )
            Spacer(Modifier.height(12.dp))
        }

        // ============ 卡密（重点展示） ============
        val key = result.key
        if (key.isNullOrEmpty()) {
            Surface(
                color = colors.surfaceContainerHigh,
                shape = androidx.compose.foundation.shape.RoundedCornerShape(12.dp),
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
                shape = androidx.compose.foundation.shape.RoundedCornerShape(12.dp),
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

        // ============ 作者 / QQ群（次要） ============
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "作者",
                style = textStyles.footnote1,
                color = colors.onSurfaceVariantSummary
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = result.author,
                style = textStyles.body2,
                color = colors.onSurface
            )
        }

        Spacer(Modifier.height(6.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "QQ群",
                style = textStyles.footnote1,
                color = colors.onSurfaceVariantSummary
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = result.qqGroup,
                style = textStyles.body2,
                color = colors.onSurface
            )
            Spacer(Modifier.width(4.dp))
            // 群号单独复制按钮（小图标）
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