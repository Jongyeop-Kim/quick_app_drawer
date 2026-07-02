package com.kjyeop.quickappdrawer

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.LaunchedEffect
import com.kjyeop.quickappdrawer.data.AppRepository
import com.kjyeop.quickappdrawer.data.FavoritesStore
import com.kjyeop.quickappdrawer.data.InstalledApp
import com.kjyeop.quickappdrawer.data.RecentAppsStore
import com.kjyeop.quickappdrawer.launcher.AppLauncher
import com.kjyeop.quickappdrawer.launcher.FileOpenLauncher
import com.kjyeop.quickappdrawer.launcher.LaunchResult
import com.kjyeop.quickappdrawer.notification.AppNotificationManager
import com.kjyeop.quickappdrawer.ui.AppDrawerScreen
import com.kjyeop.quickappdrawer.ui.theme.QuickAppDrawerTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : ComponentActivity() {
    private val notificationManager by lazy { AppNotificationManager(this) }
    private val appRepository by lazy { AppRepository(packageManager) }
    private val appLauncher by lazy { AppLauncher(this) }
    private val fileOpenLauncher by lazy { FileOpenLauncher(this) }
    private val favoritesStore by lazy { FavoritesStore(this) }
    private val recentAppsStore by lazy { RecentAppsStore(this) }

    private lateinit var notificationPermissionLauncher: ActivityResultLauncher<String>
    private var autoRequestedNotificationPermission = false
    private var hasNotificationPermission by mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        notificationPermissionLauncher = registerForActivityResult(
            ActivityResultContracts.RequestPermission()
        ) { granted ->
            hasNotificationPermission = notificationManager.canPostNotifications()
            if (granted) {
                notificationManager.showEntryNotification()
            }
        }

        notificationManager.createNotificationChannel()
        hasNotificationPermission = notificationManager.canPostNotifications()

        setContent {
            QuickAppDrawerTheme {
                val scope = rememberCoroutineScope()
                val snackbarHostState = remember { SnackbarHostState() }

                var apps by remember { mutableStateOf(emptyList<InstalledApp>()) }
                var favorites by remember { mutableStateOf(favoritesStore.load()) }
                var recentPackages by remember { mutableStateOf(recentAppsStore.load()) }
                var query by rememberSaveable { mutableStateOf("") }
                var isLoading by remember { mutableStateOf(true) }

                fun refreshApps() {
                    scope.launch {
                        isLoading = true
                        val result = runCatching {
                            withContext(Dispatchers.IO) {
                                appRepository.loadLaunchableApps()
                            }
                        }
                        result
                            .onSuccess { apps = it }
                            .onFailure {
                                snackbarHostState.showSnackbar("앱 목록을 불러올 수 없습니다.")
                            }
                        isLoading = false
                    }
                }

                LaunchedEffect(Unit) {
                    refreshApps()
                }

                AppDrawerScreen(
                    apps = apps,
                    favorites = favorites,
                    recentPackageNames = recentPackages,
                    query = query,
                    isLoading = isLoading,
                    hasNotificationPermission = hasNotificationPermission,
                    canRequestNotificationPermission = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU,
                    snackbarHostState = snackbarHostState,
                    onQueryChange = { query = it },
                    onRefresh = ::refreshApps,
                    onRequestNotificationPermission = ::requestNotificationPermission,
                    onOpenNotificationSettings = ::openNotificationSettings,
                    onOpenFile = {
                        when (fileOpenLauncher.open()) {
                            LaunchResult.Success -> Unit
                            is LaunchResult.Failure -> scope.launch {
                                snackbarHostState.showSnackbar("파일을 열 수 있는 앱을 찾을 수 없습니다.")
                            }
                        }
                    },
                    onLaunchApp = { app ->
                        when (appLauncher.launch(app)) {
                            LaunchResult.Success -> {
                                recentPackages = recentAppsStore.record(app.packageName)
                            }
                            is LaunchResult.Failure -> scope.launch {
                                snackbarHostState.showSnackbar("앱을 실행할 수 없습니다.")
                            }
                        }
                    },
                    onToggleFavorite = { app ->
                        favorites = favoritesStore.toggle(app.packageName)
                    }
                )
            }
        }

        ensureNotificationEntryPoint()
    }

    override fun onResume() {
        super.onResume()
        hasNotificationPermission = notificationManager.canPostNotifications()
        if (hasNotificationPermission) {
            notificationManager.showEntryNotification()
        }
    }

    private fun ensureNotificationEntryPoint() {
        hasNotificationPermission = notificationManager.canPostNotifications()
        if (hasNotificationPermission) {
            notificationManager.showEntryNotification()
            return
        }

        if (
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            !autoRequestedNotificationPermission
        ) {
            autoRequestedNotificationPermission = true
            requestNotificationPermission()
        }
    }

    private fun requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    private fun openNotificationSettings() {
        val notificationSettingsIntent = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
            .putExtra(Settings.EXTRA_APP_PACKAGE, packageName)

        val fallbackIntent = Intent(
            Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
            Uri.parse("package:$packageName")
        )

        runCatching {
            startActivity(notificationSettingsIntent)
        }.onFailure {
            startActivity(fallbackIntent)
        }
    }
}
