package com.focuslearn.app.updater

import android.app.DownloadManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.Settings
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import com.focuslearn.app.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

data class AppUpdateInfo(
    val versionCode: Int,
    val versionName: String,
    val releaseNotes: String,
    val apkDownloadUrl: String,
    val htmlReleaseUrl: String
)

sealed class UpdateCheckResult {
    data class UpdateAvailable(val info: AppUpdateInfo) : UpdateCheckResult()
    data class UpToDate(val currentVersion: String) : UpdateCheckResult()
    data class Error(val message: String) : UpdateCheckResult()
}

object AppUpdater {

    private const val LATEST_RELEASE_API =
        "https://api.github.com/repos/Himanshu2k24/FocusLearn/releases/latest"

    suspend fun checkForUpdate(): UpdateCheckResult = withContext(Dispatchers.IO) {
        runCatching {
            val connection = (URL(LATEST_RELEASE_API).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 8000
                readTimeout = 8000
                setRequestProperty("Accept", "application/vnd.github+json")
                setRequestProperty("User-Agent", "FocusLearn-Android/${BuildConfig.VERSION_NAME}")
            }

            val body = try {
                val code = connection.responseCode
                if (code == 404) {
                    return@withContext UpdateCheckResult.UpToDate(BuildConfig.VERSION_NAME)
                }
                if (code !in 200..299) {
                    return@withContext UpdateCheckResult.Error("GitHub returned HTTP $code")
                }
                connection.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
            } finally {
                connection.disconnect()
            }

            val json = JSONObject(body)
            val tagName = json.optString("tag_name").trim() // e.g. "v1.0.5"
            val remoteCode = parseBuildNumber(tagName)
            val notes = json.optString("body").ifBlank { "Bug fixes and improvements." }.trim()
            val htmlUrl = json.optString("html_url")

            var apkUrl = ""
            val assets = json.optJSONArray("assets")
            if (assets != null) {
                for (i in 0 until assets.length()) {
                    val asset = assets.optJSONObject(i) ?: continue
                    val name = asset.optString("name")
                    if (name.endsWith(".apk", ignoreCase = true)) {
                        apkUrl = asset.optString("browser_download_url")
                        break
                    }
                }
            }

            if (remoteCode > BuildConfig.VERSION_CODE && apkUrl.isNotBlank()) {
                UpdateCheckResult.UpdateAvailable(
                    AppUpdateInfo(
                        versionCode = remoteCode,
                        versionName = tagName.removePrefix("v").ifBlank { "1.0.$remoteCode" },
                        releaseNotes = notes,
                        apkDownloadUrl = apkUrl,
                        htmlReleaseUrl = htmlUrl
                    )
                )
            } else {
                UpdateCheckResult.UpToDate(BuildConfig.VERSION_NAME)
            }
        }.getOrElse { ex ->
            UpdateCheckResult.Error(ex.message ?: "Could not check for updates.")
        }
    }

    /**
     * Parses the trailing build number from tags like "v1.0.5" -> 5.
     */
    private fun parseBuildNumber(tag: String): Int {
        val cleaned = tag.trim().removePrefix("v")
        val lastPart = cleaned.substringAfterLast('.', missingDelimiterValue = cleaned)
        return lastPart.filter(Char::isDigit).toIntOrNull() ?: 0
    }

    fun downloadAndInstall(context: Context, info: AppUpdateInfo) {
        val appContext = context.applicationContext

        // On Android 8+, ensure user has allowed "Install unknown apps" for FocusLearn
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O &&
            !appContext.packageManager.canRequestPackageInstalls()
        ) {
            Toast.makeText(
                appContext,
                "Allow 'Install unknown apps' for FocusLearn, then tap Update again.",
                Toast.LENGTH_LONG
            ).show()
            val settingsIntent = Intent(
                Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                Uri.parse("package:${appContext.packageName}")
            ).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            runCatching { appContext.startActivity(settingsIntent) }
            return
        }

        val fileName = "FocusLearn-v${info.versionName}.apk"
        val dir = appContext.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS)
        val outFile = if (dir != null) File(dir, fileName) else null
        if (outFile != null && outFile.exists()) {
            outFile.delete()
        }

        val request = DownloadManager.Request(Uri.parse(info.apkDownloadUrl))
            .setTitle("FocusLearn Update v${info.versionName}")
            .setDescription("Downloading newest APK from GitHub Releases...")
            .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
            .setMimeType("application/vnd.android.package-archive")
            .setAllowedOverMetered(true)
            .setAllowedOverRoaming(true)

        if (dir != null) {
            request.setDestinationInExternalFilesDir(appContext, Environment.DIRECTORY_DOWNLOADS, fileName)
        } else {
            request.setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, fileName)
        }

        val dm = appContext.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
        val downloadId = runCatching { dm.enqueue(request) }.getOrNull()
        if (downloadId == null) {
            Toast.makeText(appContext, "Download failed. Opening GitHub release...", Toast.LENGTH_SHORT).show()
            openReleasePage(appContext, info.htmlReleaseUrl)
            return
        }

        Toast.makeText(appContext, "Downloading update v${info.versionName}...", Toast.LENGTH_SHORT).show()

        val receiver = object : BroadcastReceiver() {
            override fun onReceive(ctx: Context, intent: Intent) {
                val id = intent.getLongExtra(DownloadManager.EXTRA_DOWNLOAD_ID, -1L)
                if (id != downloadId) return
                runCatching { appContext.unregisterReceiver(this) }

                val targetFile = if (outFile != null && outFile.exists()) {
                    outFile
                } else {
                    null
                }
                if (targetFile != null) {
                    launchInstaller(appContext, targetFile)
                } else {
                    val uri = dm.getUriForDownloadedFile(downloadId)
                    if (uri != null) {
                        val installIntent = Intent(Intent.ACTION_VIEW).apply {
                            setDataAndType(uri, "application/vnd.android.package-archive")
                            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_GRANT_READ_URI_PERMISSION)
                        }
                        runCatching { appContext.startActivity(installIntent) }
                    }
                }
            }
        }

        ContextCompat.registerReceiver(
            appContext,
            receiver,
            IntentFilter(DownloadManager.ACTION_DOWNLOAD_COMPLETE),
            ContextCompat.RECEIVER_EXPORTED
        )
    }

    private fun launchInstaller(context: Context, apkFile: File) {
        val apkUri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            apkFile
        )
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(apkUri, "application/vnd.android.package-archive")
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        runCatching { context.startActivity(intent) }
            .onFailure {
                Toast.makeText(context, "Could not launch installer. Open Downloads to install.", Toast.LENGTH_LONG).show()
            }
    }

    fun openReleasePage(context: Context, url: String) {
        if (url.isBlank()) return
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { context.startActivity(intent) }
    }
}
