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
 */
data class BypassUiState(
    val input: String = "",
    val inputError: String? = null,
    val loading: Boolean = false,
    val resultText: String = "",
    val isError: Boolean = false
)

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
            it.copy(loading = true, inputError = null, resultText = "正在请求，请稍候...", isError = false)
        }

        viewModelScope.launch {
            val outcome = repository.bypass(link)
            _uiState.update { state ->
                outcome.fold(
                    onSuccess = { result ->
                        state.copy(
                            loading = false,
                            resultText = result.render(),
                            isError = !result.isSuccess
                        )
                    },
                    onFailure = { error ->
                        state.copy(
                            loading = false,
                            resultText = "请求失败\n\n" + (error.message ?: error.javaClass.simpleName),
                            isError = true
                        )
                    }
                )
            }
        }
    }
}
