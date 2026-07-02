package com.kjyeop.quickappdrawer.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.FolderOpen
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.kjyeop.quickappdrawer.data.AppListLogic
import com.kjyeop.quickappdrawer.data.InstalledApp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppDrawerScreen(
    apps: List<InstalledApp>,
    favorites: Set<String>,
    recentPackageNames: List<String>,
    query: String,
    isLoading: Boolean,
    hasNotificationPermission: Boolean,
    canRequestNotificationPermission: Boolean,
    snackbarHostState: SnackbarHostState,
    onQueryChange: (String) -> Unit,
    onRefresh: () -> Unit,
    onRequestNotificationPermission: () -> Unit,
    onOpenNotificationSettings: () -> Unit,
    onOpenFile: () -> Unit,
    onLaunchApp: (InstalledApp) -> Unit,
    onToggleFavorite: (InstalledApp) -> Unit
) {
    val filteredApps = remember(apps, query) {
        AppListLogic.filterApps(apps, query)
    }
    val searchResults = remember(filteredApps, favorites) {
        AppListLogic.sortApps(filteredApps, favorites)
    }
    val favoriteApps = remember(apps, favorites) {
        AppListLogic.favoriteApps(apps, favorites)
    }
    val nonFavoriteApps = remember(apps, favorites) {
        AppListLogic.nonFavoriteApps(apps, favorites)
    }
    val recentApps = remember(apps, recentPackageNames) {
        AppListLogic.recentApps(apps, recentPackageNames)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Quick App Drawer",
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                actions = {
                    IconButton(onClick = onRefresh) {
                        Icon(
                            imageVector = Icons.Filled.Refresh,
                            contentDescription = "새로고침"
                        )
                    }
                    IconButton(onClick = onOpenNotificationSettings) {
                        Icon(
                            imageVector = Icons.Filled.Settings,
                            contentDescription = "알림 설정"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        },
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState)
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                PermissionNotice(
                    hasNotificationPermission = hasNotificationPermission,
                    canRequestNotificationPermission = canRequestNotificationPermission,
                    onRequestNotificationPermission = onRequestNotificationPermission,
                    onOpenNotificationSettings = onOpenNotificationSettings
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Button(
                        onClick = onOpenFile,
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.FolderOpen,
                            contentDescription = null
                        )
                        Spacer(modifier = Modifier.height(0.dp))
                        Text(
                            text = "파일 열기",
                            modifier = Modifier.padding(start = 8.dp)
                        )
                    }
                    Text(
                        text = "${apps.size}개 앱",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                OutlinedTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("앱 이름 또는 패키지 검색") },
                    singleLine = true,
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Filled.Search,
                            contentDescription = null
                        )
                    }
                )
            }

            if (isLoading) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            }

            val isSearching = query.isNotBlank()
            val listIsEmpty = if (isSearching) searchResults.isEmpty() else apps.isEmpty()

            if (!isLoading && listIsEmpty) {
                EmptyState(
                    text = if (isSearching) "검색 결과가 없습니다." else "표시할 앱이 없습니다."
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(bottom = 16.dp)
                ) {
                    if (isSearching) {
                        sectionHeader("검색 결과", searchResults.size)
                        appRows(
                            apps = searchResults,
                            favorites = favorites,
                            onLaunchApp = onLaunchApp,
                            onToggleFavorite = onToggleFavorite
                        )
                    } else {
                        if (recentApps.isNotEmpty()) {
                            sectionHeader("최근 실행", recentApps.size)
                            appRows(
                                apps = recentApps,
                                favorites = favorites,
                                onLaunchApp = onLaunchApp,
                                onToggleFavorite = onToggleFavorite
                            )
                        }

                        if (favoriteApps.isNotEmpty()) {
                            sectionHeader("즐겨찾기", favoriteApps.size)
                            appRows(
                                apps = favoriteApps,
                                favorites = favorites,
                                onLaunchApp = onLaunchApp,
                                onToggleFavorite = onToggleFavorite
                            )
                        }

                        sectionHeader("앱 목록", nonFavoriteApps.size)
                        appRows(
                            apps = nonFavoriteApps,
                            favorites = favorites,
                            onLaunchApp = onLaunchApp,
                            onToggleFavorite = onToggleFavorite
                        )
                    }
                }
            }
        }
    }
}

private fun androidx.compose.foundation.lazy.LazyListScope.sectionHeader(
    title: String,
    count: Int
) {
    item(key = "header-$title") {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = " $count",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

private fun androidx.compose.foundation.lazy.LazyListScope.appRows(
    apps: List<InstalledApp>,
    favorites: Set<String>,
    onLaunchApp: (InstalledApp) -> Unit,
    onToggleFavorite: (InstalledApp) -> Unit
) {
    items(
        items = apps,
        key = { app -> "${app.packageName}/${app.activityName.orEmpty()}" }
    ) { app ->
        AppRow(
            app = app,
            isFavorite = favorites.contains(app.packageName),
            onClick = { onLaunchApp(app) },
            onToggleFavorite = { onToggleFavorite(app) }
        )
    }
}

@Composable
private fun EmptyState(text: String) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
