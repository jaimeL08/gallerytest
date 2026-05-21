package com.gallery.app.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.gallery.app.data.MediaBucket
import com.gallery.app.data.MediaItem
import com.gallery.app.data.MediaRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class MediaUiState {
    object Loading : MediaUiState()
    data class Success(val items: List<MediaItem>) : MediaUiState()
    data class Error(val message: String) : MediaUiState()
}

enum class MediaFilter { ALL, IMAGES, VIDEOS }

class GalleryViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = MediaRepository(application)

    private val _uiState = MutableStateFlow<MediaUiState>(MediaUiState.Loading)
    val uiState: StateFlow<MediaUiState> = _uiState.asStateFlow()

    private val _albums = MutableStateFlow<List<MediaBucket>>(emptyList())
    val albums: StateFlow<List<MediaBucket>> = _albums.asStateFlow()

    private val _currentFilter = MutableStateFlow(MediaFilter.ALL)
    val currentFilter: StateFlow<MediaFilter> = _currentFilter.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private var allItems: List<MediaItem> = emptyList()

    init {
        loadMedia()
    }

    /**
     * Loads all media from device storage asynchronously.
     * Called on init and after permission grant.
     */
    fun loadMedia() {
        viewModelScope.launch {
            _uiState.value = MediaUiState.Loading
            try {
                repository.getAllMediaFlow().collect { items ->
                    allItems = items
                    applyFilter()
                }
                loadAlbums()
            } catch (e: Exception) {
                _uiState.value = MediaUiState.Error(e.message ?: "Unknown error")
            }
        }
    }

    private suspend fun loadAlbums() {
        try {
            _albums.value = repository.getAlbums()
        } catch (_: Exception) { }
    }

    fun setFilter(filter: MediaFilter) {
        _currentFilter.value = filter
        applyFilter()
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
        applyFilter()
    }

    private fun applyFilter() {
        val query = _searchQuery.value.lowercase()
        val filtered = allItems
            .filter { item ->
                when (_currentFilter.value) {
                    MediaFilter.ALL -> true
                    MediaFilter.IMAGES -> item.isImage
                    MediaFilter.VIDEOS -> item.isVideo
                }
            }
            .filter { item ->
                if (query.isEmpty()) true
                else item.name.lowercase().contains(query) ||
                        item.bucketName.lowercase().contains(query)
            }
        _uiState.value = MediaUiState.Success(filtered)
    }

    fun getItemById(id: Long): MediaItem? {
        return allItems.find { it.id == id }
    }
}
