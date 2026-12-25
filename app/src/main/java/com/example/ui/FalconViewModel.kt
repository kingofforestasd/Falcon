package com.example.ui

import android.app.Application
import android.content.Intent
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppLanguage
import com.example.data.FalconContainer
import com.example.data.MainTab
import com.example.data.SavedItemEntity
import com.example.data.ShareHandleResult
import com.example.data.ThemeMode
import com.example.ui.i18n.stringsFor
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed class FalconEvent {
    data class ShowMessage(val text: String) : FalconEvent()
}

class FalconViewModel(application: Application) : AndroidViewModel(application) {

    private val container = FalconContainer.getInstance(application)
    private val mediaRepo = container.mediaRepository
    private val prefsRepo = container.preferencesRepository

    val themeMode: StateFlow<ThemeMode> = prefsRepo.themeMode.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = ThemeMode.SYSTEM,
    )

    val appLanguage: StateFlow<AppLanguage> = prefsRepo.appLanguage.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = AppLanguage.EN,
    )

    private val _activeTab = MutableStateFlow(MainTab.SOCIAL)
    val activeTab: StateFlow<MainTab> = _activeTab.asStateFlow()

    private val _showAboutScreen = MutableStateFlow(false)
    val showAboutScreen: StateFlow<Boolean> = _showAboutScreen.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _pendingDeleteItem = MutableStateFlow<SavedItemEntity?>(null)
    val pendingDeleteItem: StateFlow<SavedItemEntity?> = _pendingDeleteItem.asStateFlow()

    private val _previewItem = MutableStateFlow<SavedItemEntity?>(null)
    val previewItem: StateFlow<SavedItemEntity?> = _previewItem.asStateFlow()

    private val _showAddLinkDialog = MutableStateFlow(false)
    val showAddLinkDialog: StateFlow<Boolean> = _showAddLinkDialog.asStateFlow()

    private val _isProcessingShare = MutableStateFlow(false)
    val isProcessingShare: StateFlow<Boolean> = _isProcessingShare.asStateFlow()

    private val _events = MutableSharedFlow<FalconEvent>(extraBufferCapacity = 4)
    val events = _events.asSharedFlow()

    val socialItems: StateFlow<List<SavedItemEntity>> = combine(
        mediaRepo.socialItems,
        _searchQuery,
    ) { items, query ->
        filterItems(items, query)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList(),
    )

    val mediaItems: StateFlow<List<SavedItemEntity>> = combine(
        mediaRepo.mediaItems,
        _searchQuery,
    ) { items, query ->
        filterItems(items, query)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList(),
    )

    val allSocialCount: StateFlow<Int> = mediaRepo.socialCount.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = 0,
    )

    val allMediaCount: StateFlow<Int> = mediaRepo.mediaCount.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = 0,
    )

    private fun filterItems(items: List<SavedItemEntity>, query: String): List<SavedItemEntity> {
        val q = query.trim().lowercase()
        if (q.isEmpty()) return items
        return items.filter { item ->
            item.title.lowercase().contains(q) ||
                item.description.lowercase().contains(q) ||
                item.platform.lowercase().contains(q) ||
                (item.sourceUrl?.lowercase()?.contains(q) == true) ||
                item.mediaType.lowercase().contains(q)
        }
    }

    fun selectTab(tab: MainTab) {
        _activeTab.value = tab
        if (tab != MainTab.SETTINGS) {
            _showAboutScreen.value = false
        }
    }

    fun openAbout() {
        _showAboutScreen.value = true
    }

    fun closeAbout() {
        _showAboutScreen.value = false
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch {
            prefsRepo.setThemeMode(mode)
        }
    }

    fun setLanguage(language: AppLanguage) {
        viewModelScope.launch {
            prefsRepo.setAppLanguage(language)
        }
    }

    fun openAddLinkDialog() {
        _showAddLinkDialog.value = true
    }

    fun closeAddLinkDialog() {
        _showAddLinkDialog.value = false
    }

    fun saveManualLink(url: String, title: String) {
        val strings = stringsFor(appLanguage.value)
        viewModelScope.launch {
            val savedId = mediaRepo.saveSocialLink(rawUrl = url, customTitle = title)
            if (savedId != null) {
                _showAddLinkDialog.value = false
                _showAboutScreen.value = false
                _activeTab.value = MainTab.SOCIAL
                _events.emit(FalconEvent.ShowMessage(strings.savedSocialToast(1)))
            } else {
                _events.emit(FalconEvent.ShowMessage(strings.invalidLinkError))
            }
        }
    }

    fun importLocalMediaUris(uris: List<Uri>) {
        if (uris.isEmpty()) return
        val strings = stringsFor(appLanguage.value)
        viewModelScope.launch {
            _isProcessingShare.value = true
            when (val result = mediaRepo.saveLocalMediaUris(uris)) {
                is ShareHandleResult.SavedMedia -> {
                    _showAboutScreen.value = false
                    _activeTab.value = MainTab.MEDIA
                    _events.emit(FalconEvent.ShowMessage(strings.savedMediaToast(result.count)))
                }
                is ShareHandleResult.Failed -> {
                    _events.emit(FalconEvent.ShowMessage(strings.saveMediaError))
                }
                else -> Unit
            }
            _isProcessingShare.value = false
        }
    }

    fun handleIncomingShareIntent(intent: Intent) {
        val strings = stringsFor(appLanguage.value)
        viewModelScope.launch {
            _isProcessingShare.value = true
            when (val result = mediaRepo.handleIncomingIntent(intent)) {
                is ShareHandleResult.SavedSocial -> {
                    _showAboutScreen.value = false
                    _activeTab.value = MainTab.SOCIAL
                    _events.emit(FalconEvent.ShowMessage(strings.savedSocialToast(result.count)))
                }
                is ShareHandleResult.SavedMedia -> {
                    _showAboutScreen.value = false
                    _activeTab.value = MainTab.MEDIA
                    _events.emit(FalconEvent.ShowMessage(strings.savedMediaToast(result.count)))
                }
                is ShareHandleResult.Failed -> {
                    val msg = when (result.reason) {
                        "invalid_link" -> strings.invalidLinkError
                        "save_error" -> strings.saveMediaError
                        else -> strings.unsupportedShareError
                    }
                    _events.emit(FalconEvent.ShowMessage(msg))
                }
                ShareHandleResult.Ignored -> Unit
            }
            _isProcessingShare.value = false
        }
    }

    fun requestDelete(item: SavedItemEntity) {
        _pendingDeleteItem.value = item
    }

    fun cancelDelete() {
        _pendingDeleteItem.value = null
    }

    fun confirmDelete() {
        val item = _pendingDeleteItem.value ?: return
        val strings = stringsFor(appLanguage.value)
        _pendingDeleteItem.value = null
        if (_previewItem.value?.id == item.id) {
            _previewItem.value = null
        }
        viewModelScope.launch {
            mediaRepo.deleteItem(item)
            _events.emit(FalconEvent.ShowMessage(strings.deletedSuccess))
        }
    }

    fun openMediaPreview(item: SavedItemEntity) {
        _previewItem.value = item
    }

    fun closeMediaPreview() {
        _previewItem.value = null
    }

    fun buildShareIntent(item: SavedItemEntity): Intent? = mediaRepo.buildShareIntent(item)

    fun buildExternalOpenIntent(item: SavedItemEntity): Intent? = mediaRepo.buildExternalOpenIntent(item)

    fun emitMessage(text: String) {
        viewModelScope.launch {
            _events.emit(FalconEvent.ShowMessage(text))
        }
    }
}
