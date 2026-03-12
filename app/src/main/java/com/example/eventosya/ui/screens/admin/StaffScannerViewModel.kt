package com.example.eventosya.ui.screens.admin

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

sealed class ScannerUiState {
    object Idle : ScannerUiState()
    object Processing : ScannerUiState()
    data class Success(val eventTitle: String) : ScannerUiState()
    data class Error(val message: String) : ScannerUiState()
}

class StaffScannerViewModel : ViewModel() {
    var uiState by mutableStateOf<ScannerUiState>(ScannerUiState.Idle)
        private set

    private val db = FirebaseFirestore.getInstance()

    fun validateTicket(ticketId: String) {
        if (uiState is ScannerUiState.Processing) return

        viewModelScope.launch {
            uiState = ScannerUiState.Processing
            try {
                val docRef = db.collection("tickets").document(ticketId)
                val snapshot = docRef.get().await()

                if (!snapshot.exists()) {
                    uiState = ScannerUiState.Error("Ticket no válido o inexistente")
                    return@launch
                }

                val status = snapshot.getString("status") ?: ""
                val eventTitle = snapshot.getString("eventTitle") ?: "Evento"

                if (status == "USED") {
                    uiState = ScannerUiState.Error("Este ticket ya fue utilizado para: $eventTitle")
                } else {
                    // Marcar como usado
                    docRef.update("status", "USED").await()
                    uiState = ScannerUiState.Success(eventTitle)
                }
            } catch (e: Exception) {
                uiState = ScannerUiState.Error(e.localizedMessage ?: "Error al validar ticket")
            }
        }
    }

    fun resetScanner() {
        uiState = ScannerUiState.Idle
    }
}
