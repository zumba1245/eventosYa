package com.example.eventosya.ui.screens.admin

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.eventosya.data.model.Event
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

data class CreateEventUiState(
    val title: String = "",
    val description: String = "",
    val location: String = "",
    val category: String = "",
    val isLoading: Boolean = false,
    val isSuccess: Boolean = false,
    val errorMessage: String? = null
)

class CreateEventViewModel : ViewModel() {
    var uiState by mutableStateOf(CreateEventUiState())
        private set

    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    fun onTitleChange(value: String) = run { uiState = uiState.copy(title = value) }
    fun onDescriptionChange(value: String) = run { uiState = uiState.copy(description = value) }
    fun onLocationChange(value: String) = run { uiState = uiState.copy(location = value) }
    fun onCategoryChange(value: String) = run { uiState = uiState.copy(category = value) }

    fun createEvent() {
        if (uiState.title.isBlank()) {
            uiState = uiState.copy(errorMessage = "El título es obligatorio")
            return
        }

        viewModelScope.launch {
            uiState = uiState.copy(isLoading = true, errorMessage = null)
            try {
                val currentUserId = auth.currentUser?.uid ?: throw Exception("No hay sesión activa")
                val eventRef = db.collection("events").document()
                val event = Event(
                    id = eventRef.id,
                    title = uiState.title,
                    description = uiState.description,
                    location = uiState.location,
                    category = uiState.category,
                    organizerId = currentUserId
                )
                
                eventRef.set(event).await()
                uiState = uiState.copy(isLoading = false, isSuccess = true)
            } catch (e: Exception) {
                uiState = uiState.copy(
                    isLoading = false,
                    errorMessage = e.localizedMessage ?: "Error al crear evento"
                )
            }
        }
    }
}
