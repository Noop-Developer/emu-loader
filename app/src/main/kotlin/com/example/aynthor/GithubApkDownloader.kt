package com.example.aynthor

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

object GithubApkDownloader {

    suspend fun downloadAndInstall(context: Context, emulatorName: String, repoUrl: String): Boolean = withContext(Dispatchers.IO) {
        try {
            var directApkUrl: String? = null

            if (repoUrl.contains("github.com")) {
                val parts = repoUrl.removeSuffix("/").split("/")
                val repoIndex = parts.indexOf("github.com")
                if (repoIndex != -1 && parts.size > repoIndex + 2) {
                    val owner = parts[repoIndex + 1]
                    val repo = parts[repoIndex + 2]
                    val apiUrl = "https://api.github.com/repos/$owner/$repo/releases/latest"
                    directApkUrl = fetchApkUrlFromApi(apiUrl)
                }
            } else if (repoUrl.contains("git.eden-emu.dev")) {
                val apiUrl = "https://git.eden-emu.dev/api/v1/repos/eden-ci/nightly/releases/latest"
                directApkUrl = fetchApkUrlFromApi(apiUrl)
            }

            // Fallback to HTML scraping if API didn't yield an APK URL
            if (directApkUrl == null) {
                directApkUrl = fetchApkUrlFromHtml(repoUrl)
            }

            val downloadTarget = directApkUrl ?: repoUrl
            val url = URL(downloadTarget)
            val connection = url.openConnection() as HttpURLConnection
            connection.setRequestProperty("User-Agent", "AYNThorEmulatorSetup")
            connection.connect()

            val file = File(context.cacheDir, "$emulatorName.apk")
            connection.inputStream.use { input ->
                file.outputStream().use { output ->
                    input.copyTo(output)
                }
            }

            // Validate if file is a valid APK (ZIP magic bytes PK: 0x50, 0x4B)
            if (file.length() > 4) {
                val header = ByteArray(4)
                file.inputStream().use { it.read(header) }
                if (header[0] != 0x50.toByte() || header[1] != 0x4B.toByte()) {
                    file.delete()
                    return@withContext false
                }
            } else {
                file.delete()
                return@withContext false
            }

            withContext(Dispatchers.Main) {
                val apkUri: Uri = FileProvider.getUriForFile(
                    context,
                    "${context.packageName}.fileprovider",
                    file,
                )
                val intent = Intent(Intent.ACTION_VIEW).apply {
                    setDataAndType(apkUri, "application/vnd.android.package-archive")
                    flags = Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK
                }
                context.startActivity(intent)
            }
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    private fun fetchApkUrlFromApi(apiUrl: String): String? {
        try {
            val apiConn = URL(apiUrl).openConnection() as HttpURLConnection
            apiConn.setRequestProperty("User-Agent", "AYNThorEmulatorSetup")
            apiConn.connect()
            if (apiConn.responseCode == 200) {
                val jsonStr = apiConn.inputStream.bufferedReader().use { it.readText() }
                val json = JSONObject(jsonStr)
                val assets = json.optJSONArray("assets")
                if (assets != null) {
                    for (i in 0 until assets.length()) {
                        val asset = assets.getJSONObject(i)
                        val name = asset.optString("name", "")
                        if (name.endsWith(".apk", ignoreCase = true)) {
                            return asset.optString("browser_download_url")
                        }
                    }
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return null
    }

    private fun fetchApkUrlFromHtml(pageUrl: String): String? {
        try {
            val conn = URL(pageUrl).openConnection() as HttpURLConnection
            conn.setRequestProperty("User-Agent", "AYNThorEmulatorSetup")
            conn.connect()
            if (conn.responseCode == 200) {
                val html = conn.inputStream.bufferedReader().use { it.readText() }
                val regex = Regex("href=\"([^\"]+\\.apk)\"")
                val match = regex.find(html)
                if (match != null) {
                    var link = match.groupValues[1]
                    if (link.startsWith("/")) {
                        val base = URL(pageUrl)
                        link = "${base.protocol}://${base.host}$link"
                    }
                    return link
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return null
    }
}
