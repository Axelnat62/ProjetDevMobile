package com.example.projetdevmobile.ui.evenements

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.projetdevmobile.model.Evenement
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

@Composable
fun EvenementsRoute(
    viewModel: EvenementsViewModel
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    EvenementsScreen(
        uiState = uiState,
        onAjouterEvenement = viewModel::ajouterEvenement,
        onSupprimerEvenement = viewModel::supprimerEvenement,
        onEffacerErreur = viewModel::effacerErreur
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EvenementsScreen(
    uiState: EvenementsUiState,
    onAjouterEvenement: (String, String, Long, Int, Int) -> Unit,
    onSupprimerEvenement: (Long) -> Unit,
    onEffacerErreur: () -> Unit
) {
    var titre by rememberSaveable { mutableStateOf("") }
    var description by rememberSaveable { mutableStateOf("") }
    var dateUtc by rememberSaveable { mutableStateOf<Long?>(null) }
    var heure by rememberSaveable { mutableIntStateOf(19) }
    var minute by rememberSaveable { mutableIntStateOf(0) }
    var afficherDate by rememberSaveable { mutableStateOf(false) }
    var afficherHeure by rememberSaveable { mutableStateOf(false) }

    if (uiState.chargement) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            CircularProgressIndicator()
        }
        return
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = "Événements",
                style = MaterialTheme.typography.headlineSmall
            )
        }

        if (uiState.erreur != null) {
            item {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = uiState.erreur,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.weight(1f)
                        )
                        TextButton(onClick = onEffacerErreur) {
                            Text("OK")
                        }
                    }
                }
            }
        }

        item {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Nouvel événement",
                        style = MaterialTheme.typography.titleMedium
                    )
                    OutlinedTextField(
                        value = titre,
                        onValueChange = { titre = it },
                        label = { Text("Événement (ex. Soirée de coloc)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = description,
                        onValueChange = { description = it },
                        label = { Text("Détails (facultatif)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = { afficherDate = true },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.CalendarMonth, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text(dateUtc?.let { formaterDateUtc(it) } ?: "Date")
                        }
                        OutlinedButton(
                            onClick = { afficherHeure = true },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.Schedule, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text("%02dh%02d".format(heure, minute))
                        }
                    }
                    Button(
                        onClick = {
                            val date = dateUtc
                            if (titre.isNotBlank() && date != null) {
                                onAjouterEvenement(titre, description, date, heure, minute)
                                titre = ""
                                description = ""
                                dateUtc = null
                            }
                        },
                        enabled = titre.isNotBlank() && dateUtc != null,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Ajouter l'événement")
                    }
                }
            }
        }

        item {
            Spacer(Modifier.height(4.dp))
            Text(
                text = "À venir",
                style = MaterialTheme.typography.titleMedium
            )
        }

        if (uiState.aVenir.isEmpty()) {
            item {
                Text(
                    text = "Aucun événement prévu.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            uiState.aVenir.forEach { jour ->
                item(key = "jour_${jour.libelle}") {
                    Text(
                        text = jour.libelle,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                items(
                    items = jour.evenements,
                    key = { it.id }
                ) { evenement ->
                    CarteEvenement(
                        evenement = evenement,
                        passe = false,
                        onSupprimer = { onSupprimerEvenement(evenement.id) }
                    )
                }
            }
        }

        if (uiState.passes.isNotEmpty()) {
            item {
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Passés",
                    style = MaterialTheme.typography.titleMedium
                )
            }
            items(
                items = uiState.passes,
                key = { it.id }
            ) { evenement ->
                CarteEvenement(
                    evenement = evenement,
                    passe = true,
                    onSupprimer = { onSupprimerEvenement(evenement.id) }
                )
            }
        }
    }

    if (afficherDate) {
        val etatDate = rememberDatePickerState(
            initialSelectedDateMillis = dateUtc ?: System.currentTimeMillis()
        )
        DatePickerDialog(
            onDismissRequest = { afficherDate = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        dateUtc = etatDate.selectedDateMillis
                        afficherDate = false
                    }
                ) {
                    Text("OK")
                }
            },
            dismissButton = {
                TextButton(onClick = { afficherDate = false }) {
                    Text("Annuler")
                }
            }
        ) {
            DatePicker(state = etatDate)
        }
    }

    if (afficherHeure) {
        val etatHeure = rememberTimePickerState(
            initialHour = heure,
            initialMinute = minute,
            is24Hour = true
        )
        AlertDialog(
            onDismissRequest = { afficherHeure = false },
            title = { Text("Heure de l'événement") },
            text = { TimePicker(state = etatHeure) },
            confirmButton = {
                TextButton(
                    onClick = {
                        heure = etatHeure.hour
                        minute = etatHeure.minute
                        afficherHeure = false
                    }
                ) {
                    Text("OK")
                }
            },
            dismissButton = {
                TextButton(onClick = { afficherHeure = false }) {
                    Text("Annuler")
                }
            }
        )
    }
}

@Composable
private fun CarteEvenement(
    evenement: Evenement,
    passe: Boolean,
    onSupprimer: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .alpha(if (passe) 0.6f else 1f)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, top = 8.dp, bottom = 8.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = evenement.titre,
                    style = MaterialTheme.typography.bodyLarge
                )
                Text(
                    text = formaterDateHeure(evenement.dateMillis),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (evenement.description.isNotBlank()) {
                    Text(
                        text = evenement.description,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
            IconButton(onClick = onSupprimer) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Supprimer ${evenement.titre}",
                    tint = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}

private fun formaterDateUtc(millis: Long): String =
    SimpleDateFormat("EEE d MMM", Locale.CANADA_FRENCH).apply {
        timeZone = TimeZone.getTimeZone("UTC")
    }.format(Date(millis))

private fun formaterDateHeure(millis: Long): String =
    SimpleDateFormat("EEE d MMM 'à' HH'h'mm", Locale.CANADA_FRENCH).format(Date(millis))
