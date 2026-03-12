package com.example.eventosya.ui.screens.admin

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.eventosya.data.model.User
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

data class AdminProfileUiState(
    val user: User? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

class AdminProfileViewModel : ViewModel() {
    var uiState by mutableStateOf(AdminProfileUiState())
        private set

    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()

    init {
        loadUserProfile()
    }

    private fun loadUserProfile() {
        val currentUser = auth.currentUser ?: return
        
        viewModelScope.launch {
            uiState = uiState.copy(isLoading = true)
            try {
                val snapshot = db.collection("users").document(currentUser.uid).get().await()
                val user = snapshot.toObject(User::class.java)
                uiState = uiState.copy(user = user, isLoading = false)
            } catch (e: Exception) {
                uiState = uiState.copy(
                    isLoading = false, 
                    errorMessage = e.localizedMessage ?: "Error al cargar perfil"
                )
            }
        }
    }

    fun logout() {
        auth.signOut()
    }
}
