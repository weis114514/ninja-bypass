package com.ninja.bypass

import android.app.DownloadManager
import android.content.Context
import android.net.Uri
import android.os.Environment
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/** 要下载的 Delta 安装包地址 */
object DeltaLinks {
    const val APK_URL = "https://delta.filenetwork.vip/file/Delta-2.750.2046-03.apk"
    const val FILE_NAME = "Delta-2.750.2046-03.apk"
    const val DISPLAY_NAME = "Delta 2.750.2046-03"
}

/** 下载状态 */
data class DownloadState(
    val downloading: Boolean = false,
    /** 0f..1f */
    val progress: Float = 0f,
    /** 已下载字节 */
    val downloadedBytes: Long = 0L,
    /** 总字节，<=0 未知 */
    val totalBytes: Long = 0L,
    val message: String? = null,
    val error: String? = null,
    /** 某次下载是否已完成 */
    val done: Boolean = false
) {
    val percent: Int get() = (progress.coerceIn(0f, 1f) * 100).toInt()
}

/**
 * 用系统 DownloadManager 在应用内发起下载。
 *
 * 请求是交给系统的 DownloadManager 处理的：点击后系统直接开始拉取，
 * 通知栏会显示进度，文件落到 /sdcard/Download/，完成后可直接安装。
 */
class AppDownloader(context: Context) {

    private val appContext = context.applicationContext
    private val dm = appContext.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager

    private val _state = MutableStateFlow(DownloadState())
    val state: StateFlow<DownloadState> = _state.asStateFlow()

    private var downloadId: Long = -1L

    /** 是否已经有下载在跑 */
    val isDownloading: Boolean get() = _state.value.downloading

    /**
     * 发起下载。重复点击会先取消旧的。
     * @return 是否成功提交给 DownloadManager
     */
    fun start(): Boolean {
        if (_state.value.downloading) return false

        return try {
            val request = DownloadManager.Request(Uri.parse(DeltaLinks.APK_URL))
                .setTitle(DeltaLinks.FILE_NAME)
                .setDescription("正在下载 Delta 安装包")
                .setNotificationVisibility(
                    DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED
                )
                .setMimeType("application/vnd.android.package-archive")
                .setAllowedOverMetered(true)
                .setAllowedOverRoaming(true)
                .setDestinationInExternalPublicDir(
                    Environment.DIRECTORY_DOWNLOADS,
                    DeltaLinks.FILE_NAME
                )

            downloadId = dm.enqueue(request)
            _state.value = DownloadState(
                downloading = true,
                message = "已开始下载"
            )
            true
        } catch (e: Exception) {
            _state.value = DownloadState(error = e.message ?: e.javaClass.simpleName)
            false
        }
    }

    /** 取消当前下载 */
    fun cancel() {
        if (downloadId != -1L) {
            runCatching { dm.remove(downloadId) }
        }
        downloadId = -1L
        _state.value = DownloadState(message = "已取消")
    }

    /**
     * 轮询 DownloadManager 的进度。ViewModel 在协程里每几百毫秒调一次。
     */
    fun poll() {
        val id = downloadId
        if (id == -1L || !_state.value.downloading) return

        val cursor = runCatching {
            dm.query(DownloadManager.Query().setFilterById(id))
        }.getOrNull() ?: return

        cursor.use { c ->
            if (!c.moveToFirst()) return
            val statusIdx = c.getColumnIndex(DownloadManager.COLUMN_STATUS)
            val totalIdx = c.getColumnIndex(DownloadManager.COLUMN_TOTAL_SIZE_BYTES)
            val soFarIdx = c.getColumnIndex(DownloadManager.COLUMN_BYTES_DOWNLOADED_SO_FAR)
            val reasonIdx = c.getColumnIndex(DownloadManager.COLUMN_REASON)

            val status = if (statusIdx >= 0) c.getInt(statusIdx) else -1
            val total = if (totalIdx >= 0) c.getLong(totalIdx) else -1L
            val soFar = if (soFarIdx >= 0) c.getLong(soFarIdx) else 0L
            val reason = if (reasonIdx >= 0) c.getInt(reasonIdx) else 0

            when (status) {
                DownloadManager.STATUS_RUNNING, DownloadManager.STATUS_PENDING -> {
                    val p = if (total > 0) (soFar.toFloat() / total).coerceIn(0f, 1f) else 0f
                    _state.update {
                        it.copy(
                            downloading = true,
                            progress = p,
                            downloadedBytes = soFar,
                            totalBytes = total,
                            error = null,
                            done = false
                        )
                    }
                }

                DownloadManager.STATUS_PAUSED -> {
                    _state.update { it.copy(message = "已暂停（等待网络）") }
                }

                DownloadManager.STATUS_SUCCESSFUL -> {
                    _state.value = DownloadState(
                        downloading = false,
                        progress = 1f,
                        downloadedBytes = total.coerceAtLeast(soFar),
                        totalBytes = total,
                        done = true,
                        message = "下载完成，文件在 Download 目录"
                    )
                    // downloadId 保留，供“安装”按钮打开安装器
                }

                DownloadManager.STATUS_FAILED -> {
                    _state.value = DownloadState(
                        downloading = false,
                        error = "下载失败（原因码 $reason）"
                    )
                    downloadId = -1L
                }
            }
        }
    }

    /**
     * 下载完成后打开安装器。用 DownloadManager 自带的 content URI，
     * 不需要 FileProvider，也不需要存储权限。
     */
    fun install(): Boolean {
        val id = downloadId
        if (id == -1L) return false
        return try {
            val uri = dm.getUriForDownloadedFile(id) ?: return false
            val intent = android.content.Intent(android.content.Intent.ACTION_VIEW).apply {
                setDataAndType(uri, "application/vnd.android.package-archive")
                addFlags(android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION)
                addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            appContext.startActivity(intent)
            true
        } catch (e: Exception) {
            _state.update { it.copy(error = "无法打开安装器：${e.message ?: e.javaClass.simpleName}") }
            false
        }
    }
}
