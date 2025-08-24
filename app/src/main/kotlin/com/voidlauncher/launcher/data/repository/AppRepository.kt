package com.voidlauncher.launcher.data.repository

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import com.voidlauncher.launcher.domain.model.AppInfo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object AppRepository {
    private var cachedApps: List<AppInfo>? = null
    private var lastCacheTime: Long = 0
    private const val CACHE_DURATION = 5 * 60 * 1000 // 5 minutes

    suspend fun getInstalledApps(context: Context): List<AppInfo> = withContext(Dispatchers.IO) {
        // Return cached apps if still valid
        val currentTime = System.currentTimeMillis()
        if (cachedApps != null && (currentTime - lastCacheTime) < CACHE_DURATION) {
            return@withContext cachedApps!!
        }

        val packageManager = context.packageManager
        val apps = mutableListOf<AppInfo>()

        val intent = Intent(Intent.ACTION_MAIN, null).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }

        // Load apps in parallel batches for better performance
        val resolveInfos = packageManager.queryIntentActivities(intent, PackageManager.GET_META_DATA)
        val chunkSize = 20 // Process in chunks to avoid overwhelming the system

        resolveInfos.chunked(chunkSize).forEach { chunk ->
            val chunkApps = chunk.mapNotNull { resolveInfo ->
                try {
                    val packageName = resolveInfo.activityInfo.packageName
                    val label = resolveInfo.loadLabel(packageManager).toString()
                    val icon = resolveInfo.loadIcon(packageManager)
                    AppInfo(label, packageName, icon)
                } catch (e: Exception) {
                    null
                }
            }
            apps.addAll(chunkApps)
        }

        // Cache the result
        val sortedApps = apps.sortedBy { it.label.lowercase() }
        cachedApps = sortedApps
        lastCacheTime = currentTime

        sortedApps
    }

    fun clearCache() {
        cachedApps = null
        lastCacheTime = 0
    }
}