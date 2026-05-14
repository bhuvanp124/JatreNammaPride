package com.example.jatrenammapride.viewmodel
import com.example.jatrenammapride.model.FairLocation
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.jatrenammapride.model.Event
import com.example.jatrenammapride.model.Jatre
import com.example.jatrenammapride.model.LostItem
import com.example.jatrenammapride.repository.JatreRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class JatreViewModel : ViewModel() {

    private val repository = JatreRepository()

    // All jatres
    private val _jatres = MutableStateFlow<List<Jatre>>(emptyList())
    val jatres: StateFlow<List<Jatre>> = _jatres

    // Selected jatre
    private val _selectedJatre = MutableStateFlow<Jatre?>(null)
    val selectedJatre: StateFlow<Jatre?> = _selectedJatre

    // Events for selected jatre
    private val _events = MutableStateFlow<List<Event>>(emptyList())
    val events: StateFlow<List<Event>> = _events

    // Lost items for selected jatre
    private val _lostItems = MutableStateFlow<List<LostItem>>(emptyList())
    val lostItems: StateFlow<List<LostItem>> = _lostItems

    // Loading states
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _isUploading = MutableStateFlow(false)
    val isUploading: StateFlow<Boolean> = _isUploading

    init {
        fetchJatres()
    }

    private fun fetchJatres() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                repository.getJatres().collect { jatreList ->
                    _jatres.value = jatreList
                    _isLoading.value = false
                }
            } catch (e: Exception) {
                _isLoading.value = false
            }
        }
    }

    fun selectJatre(jatre: Jatre) {
        _selectedJatre.value = jatre
        fetchEvents(jatre.id)
        fetchLostItems(jatre.id)
        fetchLocations(jatre.id)
    }

    private fun fetchEvents(jatreId: String) {
        viewModelScope.launch {
            try {
                repository.getEvents(jatreId).collect { eventList ->
                    _events.value = eventList
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    private fun fetchLostItems(jatreId: String) {
        viewModelScope.launch {
            try {
                repository.getLostItems(jatreId).collect { items ->
                    _lostItems.value = items
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun uploadLostItem(
        title: String,
        description: String,
        contactNumber: String
    ) {
        val jatreId = _selectedJatre.value?.id ?: return
        viewModelScope.launch {
            _isUploading.value = true
            try {
                repository.uploadLostItem(jatreId, title, description, contactNumber)
            } catch (e: Exception) {
                e.printStackTrace()
            } finally {
                _isUploading.value = false
            }
        }
    }

    fun markAsResolved(itemId: String) {
        val jatreId = _selectedJatre.value?.id ?: return
        viewModelScope.launch {
            try {
                repository.markAsResolved(jatreId, itemId)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun isEventOngoing(event: Event): Boolean {
        val currentTime = System.currentTimeMillis()
        return currentTime in event.startTime..event.endTime
    }
    private val _locations = MutableStateFlow<List<FairLocation>>(emptyList())
    val locations: StateFlow<List<FairLocation>> = _locations

    fun fetchLocations(jatreId: String) {
        viewModelScope.launch {
            try {
                repository.getLocations(jatreId).collect { locationList ->
                    _locations.value = locationList
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun saveLocation(location: FairLocation) {
        val jatreId = _selectedJatre.value?.id ?: return
        viewModelScope.launch {
            try {
                repository.saveLocation(jatreId, location)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
    fun addJatre(jatre: Jatre) {
        viewModelScope.launch {
            try {
                repository.addJatre(jatre)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun updateJatre(jatre: Jatre) {
        viewModelScope.launch {
            try {
                repository.updateJatre(jatre)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun deleteJatre(jatreId: String) {
        viewModelScope.launch {
            try {
                repository.deleteJatre(jatreId)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun addEvent(event: Event) {
        val jatreId = _selectedJatre.value?.id ?: return
        viewModelScope.launch {
            try {
                repository.addEvent(jatreId, event)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun deleteEvent(eventId: String) {
        val jatreId = _selectedJatre.value?.id ?: return
        viewModelScope.launch {
            try {
                repository.deleteEvent(jatreId, eventId)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}