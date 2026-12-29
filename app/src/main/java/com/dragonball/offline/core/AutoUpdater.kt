package com.dragonball.offline.core

import android.content.Context
import android.content.Intent
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.util.Locale

data class ReleaseCheckResult(
    val currentVersion: String,
    val latestTag: String?,
    val hasUpdate: Boolean,
    val releaseNotes: String,
    val downloadUrl: String,
    val error: String? = null
)

object AutoUpdater {
    const val REPO = "duykhang020806/DragonBallOffline"
    const val CURRENT_VERSION = "v1.0.32"
    private const val API_URL = "https://api.github.com/repos/$REPO/releases/latest"

    suspend fun checkLatestRelease(): ReleaseCheckResult = withContext(Dispatchers.IO) {
        var conn: HttpURLConnection? = null
        try {
            val url = URL(API_URL)
            conn = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 6000
                readTimeout = 6000
                instanceFollowRedirects = true
                setRequestProperty("User-Agent", "DragonBallOffline-Updater")
                setRequestProperty("Accept", "application/vnd.github+json")
            }
            val code = conn.responseCode
            if (code != 200) {
                ModLog.log("AutoUpdater: HTTP $code")
                return@withContext ReleaseCheckResult(
                    currentVersion = CURRENT_VERSION,
                    latestTag = null,
                    hasUpdate = false,
                    releaseNotes = "",
                    downloadUrl = "https://github.com/$REPO/releases/latest",
                    error = "HTTP $code từ GitHub Releases"
                )
            }
            val bodyText = conn.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
            val obj = JSONObject(bodyText)
            val tagName = obj.optString("tag_name", "").trim()
            val body = obj.optString("body", "").trim()
            val htmlUrl = obj.optString("html_url", "https://github.com/$REPO/releases/latest")
            var apkUrl: String? = null
            val assets = obj.optJSONArray("assets")
            if (assets != null) {
                for (i in 0 until assets.length()) {
                    val asset = assets.optJSONObject(i) ?: continue
                    val name = asset.optString("name", "")
                    if (name.lowercase(Locale.US).endsWith(".apk")) {
                        val dl = asset.optString("browser_download_url", "").trim()
                        if (dl.isNotEmpty()) {
                            apkUrl = dl
                            break
                        }
                    }
                }
            }
            val newer = isNewer(tagName, CURRENT_VERSION)
            ModLog.log("AutoUpdater: current=$CURRENT_VERSION remote=$tagName hasUpdate=$newer")
            ReleaseCheckResult(
                currentVersion = CURRENT_VERSION,
                latestTag = tagName.ifEmpty { CURRENT_VERSION },
                hasUpdate = newer,
                releaseNotes = if (body.length > 600) body.substring(0, 600) + "..." else body,
                downloadUrl = apkUrl ?: htmlUrl
            )
        } catch (t: Throwable) {
            ModLog.logError("AutoUpdater", t)
            ReleaseCheckResult(
                currentVersion = CURRENT_VERSION,
                latestTag = null,
                hasUpdate = false,
                releaseNotes = "",
                downloadUrl = "https://github.com/$REPO/releases/latest",
                error = "Không thể kết nối GitHub: ${t.localizedMessage ?: t.javaClass.simpleName}"
            )
        } finally {
            try {
                conn?.disconnect()
            } catch (_: Throwable) {
            }
        }
    }

    fun openReleaseUrl(ctx: Context, url: String) {
        try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            ctx.startActivity(intent)
        } catch (t: Throwable) {
            ModLog.logError("AutoUpdater.openUrl", t)
        }
    }

    fun isNewer(remoteTag: String?, localTag: String?): Boolean {
        if (remoteTag.isNullOrEmpty()) return false
        if (localTag.isNullOrEmpty()) return true
        val r = stripVersion(remoteTag).split('.')
        val l = stripVersion(localTag).split('.')
        val max = maxOf(r.size, l.size)
        return try {
            for (i in 0 until max) {
                val rv = if (i < r.size) r[i].toInt() else 0
                val lv = if (i < l.size) l[i].toInt() else 0
                if (rv != lv) return rv > lv
            }
            false
        } catch (_: NumberFormatException) {
            !remoteTag.equals(localTag, ignoreCase = true)
        }
    }

    private fun stripVersion(tag: String): String {
        var s = tag.trim()
        if (s.startsWith("v", ignoreCase = true)) s = s.substring(1)
        val dash = s.indexOf('-')
        if (dash >= 0) s = s.substring(0, dash)
        return s.trim()
    }
}
