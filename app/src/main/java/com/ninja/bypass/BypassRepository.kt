package com.ninja.bypass

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

/**
 * 绕过接口的数据模型。
 * 接口返回字段：author / key / qq_group / error
 */
data class BypassResult(
    val author: String,
    val key: String?,
    val qqGroup: String,
    val error: String?,
    /** 公益剩余描述，如 “公益剩余 89 条” */
    val remainingText: String? = null,
    /** 公益剩余条数 */
    val quotaLeft: Int? = null
) {
    val isSuccess: Boolean get() = error.isNullOrEmpty()

    /** 渲染为可读文本 */
    fun render(): String = buildString {
        append("作者: ").append(author)
        append('\n')
        append("卡密: ").append(key ?: "(服务端未返回)")
        append('\n')
        append("QQ群: ").append(qqGroup)
        if (!error.isNullOrEmpty()) {
            append("\n\n错误信息:\n").append(error)
        }
    }

    companion object {
        fun parse(raw: String): BypassResult {
            val json = JSONObject(raw)
            val author = json.optString("author", "-").ifEmpty { "-" }
            val key = when {
                json.isNull("key") -> null
                else -> json.optString("key").ifEmpty { null }
            }
            val qqGroup = json.optString("qq_group", "-").ifEmpty { "-" }
            val error = json.optString("error").ifEmpty { null }
            val remainingText = if (json.isNull("remaining_text")) null
                else json.optString("remaining_text").ifEmpty { null }
            val quotaLeft = if (json.isNull("quota_left")) null else json.optInt("quota_left", -1).let {
                if (it >= 0) it else null
            }
            return BypassResult(author, key, qqGroup, error, remainingText, quotaLeft)
        }
    }
}

/**
 * 只放行 auth.platorelay.com 的链接，其他一律拒绝，不发起请求。
 */
object LinkValidator {
    const val VALID_PREFIX = "https://auth.platorelay.com/a?d="

    fun isValid(link: String): Boolean = link.startsWith(VALID_PREFIX)
}

/**
 * 使用系统 HttpURLConnection 发起请求（无第三方依赖，混淆友好）。
 */
class BypassRepository(
    private val endpoint: String = "https://arkhub.asia/delta?url="
) {

    suspend fun bypass(link: String): Result<BypassResult> = withContext(Dispatchers.IO) {
        if (!LinkValidator.isValid(link)) {
            return@withContext Result.failure(
                IllegalArgumentException("链接不合法，必须以 ${LinkValidator.VALID_PREFIX} 开头")
            )
        }

        var connection: HttpURLConnection? = null
        try {
            val encoded = URLEncoder.encode(link, "UTF-8")
            val requestUrl = endpoint + encoded
            connection = (URL(requestUrl).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 15_000
                readTimeout = 15_000
                instanceFollowRedirects = true
                setRequestProperty("User-Agent", "Mozilla/5.0 (Linux; Android 14) AppleWebKit/537.36")
                setRequestProperty("Accept", "application/json")
            }

            val code = connection.responseCode
            if (code !in 200..299) {
                return@withContext Result.failure(IOException("HTTP $code ${connection.responseMessage}"))
            }

            val body = connection.inputStream.bufferedReader().use { it.readText() }
            Result.success(BypassResult.parse(body))
        } catch (e: Exception) {
            Result.failure(e)
        } finally {
            connection?.disconnect()
        }
    }
}
