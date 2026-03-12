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
import java.util.UUID

sealed class AdminHomeUiState {
    object Loading : AdminHomeUiState()
    data class Success(val events: List<Event>) : AdminHomeUiState()
    data class Error(val message: String) : AdminHomeUiState()
    object Empty : AdminHomeUiState()
}

class AdminHomeViewModel : ViewModel() {
    var uiState by mutableStateOf<AdminHomeUiState>(AdminHomeUiState.Loading)
        private set

    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    var purchaseSuccessMessage by mutableStateOf<String?>(null)
        private set
    
    var purchaseErrorMessage by mutableStateOf<String?>(null)
        private set

    init {
        loadEvents()
    }

    fun loadEvents() {
        viewModelScope.launch {
            uiState = AdminHomeUiState.Loading
            try {
                val snapshot = db.collection("events").get().await()
                val eventsList = snapshot.toObjects(Event::class.java)
                
                uiState = if (eventsList.isEmpty()) AdminHomeUiState.Empty 
                else AdminHomeUiState.Success(eventsList)
            } catch (e: Exception) {
                uiState = AdminHomeUiState.Error(e.localizedMessage ?: "Error al cargar")
            }
        }
    }

    fun buyTicket(event: Event) {
        val uid = auth.currentUser?.uid ?: return
        
        viewModelScope.launch {
            try {
                // GENERAR DATOS PARA CUMPLIR CON LAS REGLAS DE FIREBASE
                val dummyOrderId = "ORD-${UUID.randomUUID().toString().take(8).uppercase()}"
                val ticketCode = "TKT-${UUID.randomUUID().toString().take(12).uppercase()}"
                
                val ticketData = mapOf(
                    "userId" to uid,
                    "eventId" to event.id,
                    "eventTitle" to event.title,
                    "eventLocation" to event.location,
                    "orderId" to dummyOrderId,
                    "ticketTypeId" to "standard",
                    "code" to ticketCode,
                    "status" to "ISSUED",
                    "purchaseDate" to com.google.firebase.Timestamp.now()
                )
                
                db.collection("tickets").add(ticketData).await()
                purchaseSuccessMessage = "¡Ticket adquirido con éxito!"
                purchaseErrorMessage = null
            } catch (e: Exception) {
                purchaseErrorMessage = "Error: ${e.localizedMessage}"
                purchaseSuccessMessage = null
            }
        }
    }

    fun clearPurchaseMessage() {
        purchaseSuccessMessage = null
        purchaseErrorMessage = null
    }
}
