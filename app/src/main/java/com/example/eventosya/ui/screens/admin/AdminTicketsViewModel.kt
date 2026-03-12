package com.example.eventosya.ui.screens.admin

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.eventosya.data.model.User
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

data class Ticket(
    val id: String = "",
    val eventTitle: String = "",
    val eventLocation: String = "",
    val status: String = "",
    val userId: String = "",
    val userName: String = "", // Agregado para el Admin
    val purchaseDate: com.google.firebase.Timestamp? = null
)

sealed class AdminTicketsUiState {
    object Loading : AdminTicketsUiState()
    object Empty : AdminTicketsUiState()
    data class Success(val tickets: List<Ticket>, val isAdmin: Boolean) : AdminTicketsUiState()
    data class Error(val message: String) : AdminTicketsUiState()
}

class AdminTicketsViewModel : ViewModel() {
    var uiState by mutableStateOf<AdminTicketsUiState>(AdminTicketsUiState.Loading)
        private set

    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    init {
        loadTickets()
    }

    fun loadTickets() {
        val uid = auth.currentUser?.uid ?: return
        
        viewModelScope.launch {
            uiState = AdminTicketsUiState.Loading
            try {
                val userDoc = db.collection("users").document(uid).get().await()
                val role = userDoc.getString("role") ?: "user"
                val isAdmin = role == "admin"

                val baseQuery = db.collection("tickets")
                
                val finalQuery = if (isAdmin) {
                    baseQuery.orderBy("purchaseDate", Query.Direction.DESCENDING)
                } else {
                    baseQuery.whereEqualTo("userId", uid)
                        .orderBy("purchaseDate", Query.Direction.DESCENDING)
                }

                val snapshot = finalQuery.get().await()
                
                val ticketsList = snapshot.documents.map { doc ->
                    val buyerId = doc.getString("userId") ?: ""
                    
                    // Si soy Admin, busco el nombre del comprador
                    var buyerName = "Usuario desconocido"
                    if (isAdmin && buyerId.isNotEmpty()) {
                        val buyerDoc = db.collection("users").document(buyerId).get().await()
                        buyerName = buyerDoc.getString("name") ?: buyerDoc.getString("email") ?: buyerName
                    }

                    Ticket(
                        id = doc.id,
                        eventTitle = doc.getString("eventTitle") ?: "",
                        eventLocation = doc.getString("eventLocation") ?: "",
                        status = doc.getString("status") ?: "",
                        userId = buyerId,
                        userName = buyerName,
                        purchaseDate = doc.getTimestamp("purchaseDate")
                    )
                }

                uiState = if (ticketsList.isEmpty()) {
                    AdminTicketsUiState.Empty
                } else {
                    AdminTicketsUiState.Success(ticketsList, isAdmin)
                }
            } catch (e: Exception) {
                uiState = AdminTicketsUiState.Error(e.localizedMessage ?: "Error al cargar tickets")
            }
        }
    }
}
