package com.example.eventosya.ui.screens.admin

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.eventosya.R
import com.example.eventosya.data.model.Event
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

@Composable
fun AdminHomeScreen(
    viewModel: AdminHomeViewModel,
    onNavigateToEdit: (String) -> Unit = {}
) {
    val state = viewModel.uiState
    var userRole by remember { mutableStateOf("user") }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        val uid = FirebaseAuth.getInstance().currentUser?.uid
        if (uid != null) {
            val doc = FirebaseFirestore.getInstance().collection("users").document(uid).get().await()
            userRole = doc.getString("role") ?: "user"
        }
    }

    LaunchedEffect(viewModel.purchaseSuccessMessage) {
        viewModel.purchaseSuccessMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearPurchaseMessage()
        }
    }

    val isAdmin = userRole == "admin"

    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { padding ->
        BoxWithConstraints(modifier = Modifier.fillMaxSize().padding(padding)) {
            val isExpanded = maxWidth >= 840.dp
            
            AnimatedContent(targetState = state, label = "AdminHomeContent") { targetState ->
                when (targetState) {
                    is AdminHomeUiState.Loading -> {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator()
                        }
                    }
                    is AdminHomeUiState.Empty -> {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text(if (isAdmin) "No hay eventos disponibles" else "No hay eventos para ti", style = MaterialTheme.typography.bodyLarge)
                        }
                    }
                    is AdminHomeUiState.Error -> {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text("Error: ${targetState.message}", color = MaterialTheme.colorScheme.error)
                        }
                    }
                    is AdminHomeUiState.Success -> {
                        if (isExpanded) {
                            ListDetailLayout(
                                events = targetState.events, 
                                isAdmin = isAdmin,
                                onBuyTicket = { viewModel.buyTicket(it) },
                                onNavigateToEdit = onNavigateToEdit
                            )
                        } else {
                            var selectedEvent by remember { mutableStateOf<Event?>(null) }
                            
                            if (selectedEvent == null) {
                                Column(modifier = Modifier.fillMaxSize()) {
                                    Text(
                                        text = if (isAdmin) "Gestión de Eventos" else "Eventos Disponibles",
                                        modifier = Modifier.padding(24.dp),
                                        style = MaterialTheme.typography.headlineMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    EventList(
                                        events = targetState.events, 
                                        isAdmin = isAdmin,
                                        onEventClick = { selectedEvent = it }
                                    )
                                }
                            } else {
                                EventDetailPane(
                                    event = selectedEvent!!, 
                                    isAdmin = isAdmin,
                                    onBack = { selectedEvent = null },
                                    onBuyTicket = { viewModel.buyTicket(it) },
                                    onNavigateToEdit = onNavigateToEdit
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ListDetailLayout(
    events: List<Event>, 
    isAdmin: Boolean,
    onBuyTicket: (Event) -> Unit,
    onNavigateToEdit: (String) -> Unit
) {
    var selectedEvent by remember { mutableStateOf<Event?>(events.firstOrNull()) }
    
    Row(modifier = Modifier.fillMaxSize()) {
        Box(modifier = Modifier.weight(1f)) {
            EventList(
                events = events, 
                onEventClick = { selectedEvent = it }, 
                selectedEventId = selectedEvent?.id, 
                isAdmin = isAdmin
            )
        }
        VerticalDivider()
        Box(modifier = Modifier.weight(1.5f)) {
            selectedEvent?.let { event ->
                EventDetailPane(
                    event = event, 
                    isAdmin = isAdmin,
                    onBuyTicket = onBuyTicket,
                    onNavigateToEdit = onNavigateToEdit
                )
            }
        }
    }
}

@Composable
fun EventList(
    events: List<Event>,
    onEventClick: (Event) -> Unit = {},
    selectedEventId: String? = null,
    isAdmin: Boolean
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(events) { event ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onEventClick(event) },
                colors = CardDefaults.cardColors(
                    containerColor = if (selectedEventId == event.id) 
                        MaterialTheme.colorScheme.primaryContainer 
                    else MaterialTheme.colorScheme.surfaceVariant
                ),
                shape = RoundedCornerShape(16.dp)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = event.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(text = event.location, style = MaterialTheme.typography.bodySmall)
                    }
                    Surface(
                        color = MaterialTheme.colorScheme.primary,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = event.category,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun EventDetailPane(
    event: Event, 
    isAdmin: Boolean, 
    onBack: (() -> Unit)? = null,
    onBuyTicket: (Event) -> Unit = {},
    onNavigateToEdit: (String) -> Unit = {}
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
    ) {
        if (onBack != null) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null)
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
        
        // Cabecera estilizada
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
            shape = RoundedCornerShape(24.dp)
        ) {
            Column(modifier = Modifier.padding(24.dp)) {
                Text(
                    text = event.category.uppercase(),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = event.title,
                    style = MaterialTheme.typography.displaySmall,
                    fontWeight = FontWeight.Black,
                    lineHeight = 36.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(32.dp))
        
        // Detalles con iconos
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.LocationOn, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text(text = event.location, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
        }
        
        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Sobre este evento",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = event.description,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            lineHeight = 24.sp
        )
        
        Spacer(modifier = Modifier.weight(1f))
        
        if (isAdmin) {
            Button(
                onClick = { onNavigateToEdit(event.id) },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text("EDITAR EVENTO", fontWeight = FontWeight.Bold)
            }
        } else {
            Button(
                onClick = { onBuyTicket(event) },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
            ) {
                Text("ADQUIRIR TICKET", fontWeight = FontWeight.Bold)
            }
        }
    }
}
