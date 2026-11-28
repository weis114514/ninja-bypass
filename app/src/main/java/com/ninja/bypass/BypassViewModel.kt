package com.ninja.bypass

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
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
    val failureMessage: String? = null
) {
    /** 是否显示错误样式 */
    val isError: Boolean get() = failureMessage != null || (result != null && !result.isSuccess)
}

class BypassViewModel(
    private val repository: BypassRepository = BypassRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(BypassUiState())
    val uiState: StateFlow<BypassUiState> = _uiState.asStateFlow()

    fun onInputChange(value: String) {
        _uiState.update {
            it.copy(
                input = value,
                inputError = null
            )
        }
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
                        state.copy(loading = false, result = result, failureMessage = null)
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
