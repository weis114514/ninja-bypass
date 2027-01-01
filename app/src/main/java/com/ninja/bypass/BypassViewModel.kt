package com.ninja.bypass

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * 界面状态。所有字段都由 ViewModel 独占，Composable 只读。
 * result 持有结构化数据（而非渲染好的字符串），便于 key/作者/群 分块展示。
 */
data class BypassUiState(
    val input: String = "",
    val inputError: String? = null,
    val loading: Boolean = false,
    val result: BypassResult? = null,
    val failureMessage: String? = null,
    /** 历史记录（最新在前） */
    val history: List<HistoryEntry> = emptyList(),
    /** 最近一次请求得到的公益剩余文案，接口没返回则为 null */
    val quotaText: String? = null
) {
    /** 是否显示错误样式 */
    val isError: Boolean get() = failureMessage != null || (result != null && !result.isSuccess)
}

class BypassViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = BypassRepository()
    private val historyStore = HistoryStore(application)
    private val downloader = AppDownloader(application)

    private val _uiState = MutableStateFlow(BypassUiState(history = historyStore.load()))
    val uiState: StateFlow<BypassUiState> = _uiState.asStateFlow()

    /** Delta 安装包的下载状态 */
    val downloadState: StateFlow<DownloadState> = downloader.state

    private var polling = false

    /** 点「下载」：交给系统 DownloadManager 在应用内下载 Delta 安装包 */
    fun onDownloadClick() {
        val started = downloader.start()
        if (started) startPolling()
    }

    /** 取消下载 */
    fun onCancelDownload() {
        downloader.cancel()
    }

    /** 下载完成后调起安装器 */
    fun onInstallClick() {
        downloader.install()
    }

    /** 轮询下载进度（DownloadManager 没有回调，只能查） */
    private fun startPolling() {
        if (polling) return
        polling = true
        viewModelScope.launch {
            try {
                while (downloader.isDownloading) {
                    downloader.poll()
                    delay(400L)
                }
                // 收尾再查一次，避免刚好错过最后一次状态
                downloader.poll()
            } finally {
                polling = false
            }
        }
    }

    fun onInputChange(value: String) {
        _uiState.update {
            it.copy(input = value, inputError = null)
        }
    }

    /** 一键清空输入框 */
    fun onClearInput() {
        _uiState.update { it.copy(input = "", inputError = null) }
    }

    /** 从历史记录回填输入框 */
    fun onSelectHistory(entry: HistoryEntry) {
        _uiState.update { it.copy(input = entry.link, inputError = null) }
    }

    fun onRemoveHistory(entry: HistoryEntry) {
        val left = historyStore.remove(entry.link)
        _uiState.update { it.copy(history = left) }
    }

    fun onClearHistory() {
        val left = historyStore.clear()
        _uiState.update { it.copy(history = left) }
    }

    fun onBypassClick() {
        val link = _uiState.value.input.trim()

        if (link.isEmpty()) {
            _uiState.update { it.copy(inputError = "请输入链接") }
            return
        }
        if (!LinkValidator.isValid(link)) {
            _uiState.update {
                it.copy(inputError = "链接不合法，必须以 ${LinkValidator.VALID_PREFIX} 开头")
            }
            return
        }

        _uiState.update {
            it.copy(loading = true, inputError = null, result = null, failureMessage = null)
        }

        viewModelScope.launch {
            val outcome = repository.bypass(link)
            _uiState.update { state ->
                outcome.fold(
                    onSuccess = { result ->
                        // 只有真的拿到卡密才写历史
                        val newHistory = if (!result.key.isNullOrEmpty()) {
                            historyStore.add(
                                HistoryEntry(
                                    link = link,
                                    author = result.author,
                                    key = result.key,
                                    qqGroup = result.qqGroup,
                                    timestamp = System.currentTimeMillis()
                                )
                            )
                        } else state.history
                        state.copy(
                            loading = false,
                            result = result,
                            failureMessage = null,
                            history = newHistory,
                            quotaText = result.remainingText
                        )
                    },
                    onFailure = { error ->
                        state.copy(
                            loading = false,
                            result = null,
                            failureMessage = error.message ?: error.javaClass.simpleName
                        )
                    }
                )
            }
        }
    }
}
