package com.example.ui

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.PermMedia
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.PermMedia
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.MainTab
import com.example.data.MediaSection
import com.example.data.SavedItemEntity
import com.example.ui.components.AddLinkDialog
import com.example.ui.components.DeleteConfirmDialog
import com.example.ui.components.LocalMediaViewerDialog
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.i18n.stringsFor
import com.example.ui.screens.AboutScreen
import com.example.ui.screens.MediaGridScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.FalconVideoSaverTheme

private data class NavDestination(
    val tab: MainTab,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String,
)

@Composable
fun FalconApp(viewModel: FalconViewModel) {
    val context = LocalContext.current
    val themeMode by viewModel.themeMode.collectAsStateWithLifecycle()
    val appLanguage by viewModel.appLanguage.collectAsStateWithLifecycle()
    val activeTab by viewModel.activeTab.collectAsStateWithLifecycle()
    val showAbout by viewModel.showAboutScreen.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val socialItems by viewModel.socialItems.collectAsStateWithLifecycle()
    val mediaItems by viewModel.mediaItems.collectAsStateWithLifecycle()
    val socialCount by viewModel.allSocialCount.collectAsStateWithLifecycle()
    val mediaCount by viewModel.allMediaCount.collectAsStateWithLifecycle()
    val isProcessing by viewModel.isProcessingShare.collectAsStateWithLifecycle()
    val pendingDelete by viewModel.pendingDeleteItem.collectAsStateWithLifecycle()
    val previewItem by viewModel.previewItem.collectAsStateWithLifecycle()
    val showAddLinkDialog by viewModel.showAddLinkDialog.collectAsStateWithLifecycle()

    val strings = remember(appLanguage) { stringsFor(appLanguage) }
    val snackbarHostState = remember { SnackbarHostState() }

    // Zero-permission Android Storage Access Framework picker for images, videos, and audio
    val mediaPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenMultipleDocuments(),
    ) { uris ->
        if (uris.isNotEmpty()) {
            viewModel.importLocalMediaUris(uris)
        }
    }

    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                is FalconEvent.ShowMessage -> {
                    snackbarHostState.showSnackbar(event.text)
                }
            }
        }
    }

    val openShareSheet: (SavedItemEntity) -> Unit = { item ->
        val intent = viewModel.buildShareIntent(item)
        if (intent != null) {
            runCatching {
                context.startActivity(Intent.createChooser(intent, strings.actionShare))
            }.onFailure {
                viewModel.emitMessage(strings.openFileError)
            }
        } else {
            viewModel.emitMessage(strings.fileMissingError)
        }
    }

    val openExternalItem: (SavedItemEntity) -> Unit = { item ->
        val intent = viewModel.buildExternalOpenIntent(item)
        if (intent != null) {
            runCatching {
                context.startActivity(intent)
            }.onFailure {
                val msg = if (item.sectionEnum == MediaSection.SOCIAL) {
                    strings.openLinkError
                } else {
                    strings.openFileError
                }
                viewModel.emitMessage(msg)
            }
        } else {
            val msg = if (item.sectionEnum == MediaSection.SOCIAL) {
                strings.invalidLinkError
            } else {
                strings.fileMissingError
            }
            viewModel.emitMessage(msg)
        }
    }

    val handleCardClick: (SavedItemEntity) -> Unit = { item ->
        if (item.sectionEnum == MediaSection.SOCIAL) {
            openExternalItem(item)
        } else {
            viewModel.openMediaPreview(item)
        }
    }

    FalconVideoSaverTheme(
        themeMode = themeMode,
        language = appLanguage,
    ) {
        CompositionLocalProvider(LocalAppStrings provides strings) {
            val destinations = listOf(
                NavDestination(
                    tab = MainTab.SOCIAL,
                    label = strings.navSocial,
                    selectedIcon = Icons.Rounded.Public,
                    unselectedIcon = Icons.Outlined.Public,
                    testTag = "nav_social",
                ),
                NavDestination(
                    tab = MainTab.MEDIA,
                    label = strings.navMedia,
                    selectedIcon = Icons.Rounded.PermMedia,
                    unselectedIcon = Icons.Outlined.PermMedia,
                    testTag = "nav_media",
                ),
                NavDestination(
                    tab = MainTab.SETTINGS,
                    label = strings.navSettings,
                    selectedIcon = Icons.Rounded.Settings,
                    unselectedIcon = Icons.Outlined.Settings,
                    testTag = "nav_settings",
                ),
            )

            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val useNavRail = maxWidth >= 600.dp

                Scaffold(
                    containerColor = MaterialTheme.colorScheme.background,
                    contentWindowInsets = WindowInsets.safeDrawing,
                    snackbarHost = {
                        SnackbarHost(hostState = snackbarHostState) { data ->
                            Snackbar(
                                snackbarData = data,
                                shape = RoundedCornerShape(14.dp),
                                containerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                                contentColor = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                    },
                    bottomBar = {
                        if (!useNavRail) {
                            NavigationBar(
                                containerColor = MaterialTheme.colorScheme.surface,
                                tonalElevation = 2.dp,
                                windowInsets = WindowInsets.navigationBars,
                            ) {
                                destinations.forEach { dest ->
                                    val selected = activeTab == dest.tab
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = { viewModel.selectTab(dest.tab) },
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                                contentDescription = dest.label,
                                            )
                                        },
                                        label = {
                                            Text(
                                                text = dest.label,
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                                maxLines = 1,
                                            )
                                        },
                                        colors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = MaterialTheme.colorScheme.primary,
                                            selectedTextColor = MaterialTheme.colorScheme.primary,
                                            indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                        ),
                                        modifier = Modifier.testTag(dest.testTag),
                                    )
                                }
                            }
                        }
                    },
                ) { innerPadding ->
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding),
                    ) {
                        if (useNavRail) {
                            NavigationRail(
                                containerColor = MaterialTheme.colorScheme.surface,
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .windowInsetsPadding(WindowInsets.navigationBars),
                            ) {
                                Spacer(modifier = Modifier.weight(1f))
                                destinations.forEach { dest ->
                                    val selected = activeTab == dest.tab
                                    NavigationRailItem(
                                        selected = selected,
                                        onClick = { viewModel.selectTab(dest.tab) },
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                                contentDescription = dest.label,
                                            )
                                        },
                                        label = {
                                            Text(
                                                text = dest.label,
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                            )
                                        },
                                        colors = NavigationRailItemDefaults.colors(
                                            selectedIconColor = MaterialTheme.colorScheme.primary,
                                            selectedTextColor = MaterialTheme.colorScheme.primary,
                                            indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                        ),
                                        modifier = Modifier.testTag(dest.testTag),
                                    )
                                }
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight(),
                            contentAlignment = Alignment.TopCenter,
                        ) {
                            val currentKey = when {
                                activeTab == MainTab.SETTINGS && showAbout -> "about"
                                else -> activeTab.name
                            }

                            Crossfade(
                                targetState = currentKey,
                                animationSpec = tween(durationMillis = 200),
                                label = "main_tab_transition",
                            ) { key ->
                                when (key) {
                                    MainTab.SOCIAL.name -> {
                                        MediaGridScreen(
                                            isSocialTab = true,
                                            items = socialItems,
                                            totalCount = socialCount,
                                            searchQuery = searchQuery,
                                            isProcessing = isProcessing,
                                            onSearchQueryChange = viewModel::updateSearchQuery,
                                            onAddClick = viewModel::openAddLinkDialog,
                                            onCardClick = handleCardClick,
                                            onShareClick = openShareSheet,
                                            onDeleteClick = viewModel::requestDelete,
                                        )
                                    }

                                    MainTab.MEDIA.name -> {
                                        MediaGridScreen(
                                            isSocialTab = false,
                                            items = mediaItems,
                                            totalCount = mediaCount,
                                            searchQuery = searchQuery,
                                            isProcessing = isProcessing,
                                            onSearchQueryChange = viewModel::updateSearchQuery,
                                            onAddClick = {
                                                mediaPickerLauncher.launch(
                                                    arrayOf("image/*", "video/*", "audio/*"),
                                                )
                                            },
                                            onCardClick = handleCardClick,
                                            onShareClick = openShareSheet,
                                            onDeleteClick = viewModel::requestDelete,
                                        )
                                    }

                                    "about" -> {
                                        AboutScreen(onBack = viewModel::closeAbout)
                                    }

                                    else -> {
                                        SettingsScreen(
                                            selectedLanguage = appLanguage,
                                            selectedTheme = themeMode,
                                            onSelectLanguage = viewModel::setLanguage,
                                            onSelectTheme = viewModel::setThemeMode,
                                            onOpenAbout = viewModel::openAbout,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Dialogs & Viewers
                if (showAddLinkDialog) {
                    AddLinkDialog(
                        onDismiss = viewModel::closeAddLinkDialog,
                        onSave = viewModel::saveManualLink,
                    )
                }

                pendingDelete?.let { item ->
                    DeleteConfirmDialog(
                        item = item,
                        onDismiss = viewModel::cancelDelete,
                        onConfirm = viewModel::confirmDelete,
                    )
                }

                previewItem?.let { item ->
                    LocalMediaViewerDialog(
                        item = item,
                        onDismiss = viewModel::closeMediaPreview,
                        onShare = { openShareSheet(item) },
                        onOpenExternal = { openExternalItem(item) },
                    )
                }
            }
        }
    }
}
