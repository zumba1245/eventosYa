package com.example.eventosya.ui.screens.admin

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.eventosya.data.model.Event
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

data class EditEventUiState(
    val title: String = "",
    val description: String = "",
    val location: String = "",
    val category: String = "",
    val isLoading: Boolean = false,
    val isSuccess: Boolean = false,
    val errorMessage: String? = null
)

class EditEventViewModel : ViewModel() {
    var uiState by mutableStateOf(EditEventUiState())
        private set

    private val db = FirebaseFirestore.getInstance()
    private var eventId: String? = null

    fun loadEvent(id: String) {
        if (eventId == id) return
        eventId = id
        
        viewModelScope.launch {
            uiState = uiState.copy(isLoading = true)
            try {
                val doc = db.collection("events").document(id).get().await()
                val event = doc.toObject(Event::class.java)
                if (event != null) {
                    uiState = uiState.copy(
                        title = event.title,
                        description = event.description,
                        location = event.location,
                        category = event.category,
                        isLoading = false
                    )
                }
            } catch (e: Exception) {
                uiState = uiState.copy(
                    isLoading = false,
                    errorMessage = e.localizedMessage ?: "Error al cargar evento"
                )
            }
        }
    }

    fun onTitleChange(value: String) = run { uiState = uiState.copy(title = value) }
    fun onDescriptionChange(value: String) = run { uiState = uiState.copy(description = value) }
    fun onLocationChange(value: String) = run { uiState = uiState.copy(location = value) }
    fun onCategoryChange(value: String) = run { uiState = uiState.copy(category = value) }

    fun updateEvent() {
        val id = eventId ?: return
        if (uiState.title.isBlank()) {
            uiState = uiState.copy(errorMessage = "El título es obligatorio")
            return
        }

        viewModelScope.launch {
            uiState = uiState.copy(isLoading = true, errorMessage = null)
            try {
                val updates = mapOf(
                    "title" to uiState.title,
                    "description" to uiState.description,
                    "location" to uiState.location,
                    "category" to uiState.category
                )
                
                db.collection("events").document(id).update(updates).await()
                uiState = uiState.copy(isLoading = false, isSuccess = true)
            } catch (e: Exception) {
                uiState = uiState.copy(
                    isLoading = false,
                    errorMessage = e.localizedMessage ?: "Error al actualizar evento"
                )
            }
        }
    }
}
