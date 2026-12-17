package com.example.projetdevmobile.ui.taches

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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun TachesRoute(
    viewModel: TachesViewModel
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    TachesScreen(
        uiState = uiState,
        onAjouterTache = viewModel::ajouterTache,
        onBasculerTache = viewModel::basculerTache,
        onSupprimerTache = viewModel::supprimerTache,
        onEffacerErreur = viewModel::effacerErreur
    )
}

@Composable
fun TachesScreen(
    uiState: TachesUiState,
    onAjouterTache: (String, Long?, Int, Boolean) -> Unit,
    onBasculerTache: (Long) -> Unit,
    onSupprimerTache: (Long) -> Unit,
    onEffacerErreur: () -> Unit
) {
    // État du formulaire, conservé lors d'une rotation d'écran
    var titre by rememberSaveable { mutableStateOf("") }
    var assigneId by rememberSaveable { mutableStateOf<Long?>(null) }
    var joursEcheance by rememberSaveable { mutableIntStateOf(0) }
    var recurrente by rememberSaveable { mutableStateOf(false) }

    // Sélectionne automatiquement le premier colocataire si personne n'est choisi
    LaunchedEffect(uiState.colocataires) {
        if (uiState.colocataires.none { it.id == assigneId }) {
            assigneId = uiState.colocataires.firstOrNull()?.id
        }
    }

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
                text = "Tâches ménagères",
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

        // Résumé
        item {
            ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "À faire : ${uiState.nombreAFaire}",
                        style = MaterialTheme.typography.titleMedium
                    )
                    if (uiState.nombreEnRetard > 0) {
                        Text(
                            text = "En retard : ${uiState.nombreEnRetard}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
        }

        // Formulaire d'ajout
        item {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Nouvelle tâche",
                        style = MaterialTheme.typography.titleMedium
                    )

                    if (uiState.colocataires.isEmpty()) {
                        Text(
                            text = "Ajoute d'abord des colocataires dans l'onglet Membres.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        OutlinedTextField(
                            value = titre,
                            onValueChange = { titre = it },
                            label = { Text("Tâche (ex. Sortir les poubelles)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Text("Qui s'en occupe :", style = MaterialTheme.typography.labelLarge)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(
                                items = uiState.colocataires,
                                key = { it.id }
                            ) { coloc ->
                                FilterChip(
                                    selected = coloc.id == assigneId,
                                    onClick = { assigneId = coloc.id },
                                    label = { Text(coloc.nom) }
                                )
                            }
                        }

                        Text("Pour quand :", style = MaterialTheme.typography.labelLarge)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            ChoixEcheance("Aujourd'hui", joursEcheance == 0) { joursEcheance = 0 }
                            ChoixEcheance("Demain", joursEcheance == 1) { joursEcheance = 1 }
                            ChoixEcheance("Dans 7 jours", joursEcheance == 7) { joursEcheance = 7 }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Chaque semaine", style = MaterialTheme.typography.bodyLarge)
                                Text(
                                    text = "La tâche passe au colocataire suivant une fois faite",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = recurrente,
                                onCheckedChange = { recurrente = it }
                            )
                        }

                        Button(
                            onClick = {
                                if (titre.isNotBlank()) {
                                    onAjouterTache(titre, assigneId, joursEcheance, recurrente)
                                    titre = ""
                                    recurrente = false
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Ajouter la tâche")
                        }
                    }
                }
            }
        }

        item {
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Liste (${uiState.taches.size})",
                style = MaterialTheme.typography.titleMedium
            )
        }

        if (uiState.taches.isEmpty()) {
            item {
                Text(
                    text = "Aucune tâche pour l'instant.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            items(
                items = uiState.taches,
                key = { it.tache.id }
            ) { ligne ->
                CarteTache(
                    ligne = ligne,
                    onBasculer = { onBasculerTache(ligne.tache.id) },
                    onSupprimer = { onSupprimerTache(ligne.tache.id) }
                )
            }
        }
    }
}

@Composable
private fun ChoixEcheance(texte: String, selectionne: Boolean, onClick: () -> Unit) {
    FilterChip(
        selected = selectionne,
        onClick = onClick,
        label = { Text(texte) }
    )
}

@Composable
private fun CarteTache(
    ligne: TacheLigne,
    onBasculer: () -> Unit,
    onSupprimer: () -> Unit
) {
    val tache = ligne.tache
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = tache.faite,
                onCheckedChange = { onBasculer() }
            )
            Spacer(Modifier.width(8.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = tache.titre,
                    style = MaterialTheme.typography.bodyLarge,
                    textDecoration = if (tache.faite) TextDecoration.LineThrough else TextDecoration.None
                )
                Text(
                    text = "${ligne.nomAssigne} · ${formaterDate(tache.echeanceMillis)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = if (ligne.enRetard) {
                        MaterialTheme.colorScheme.error
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    }
                )
                if (ligne.enRetard) {
                    Text(
                        text = "En retard",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
            if (tache.recurrente) {
                Icon(
                    imageVector = Icons.Default.Refresh,
                    contentDescription = "Tâche hebdomadaire avec rotation",
                    tint = MaterialTheme.colorScheme.primary
                )
            }
            IconButton(onClick = onSupprimer) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Supprimer ${tache.titre}",
                    tint = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}

private fun formaterDate(millis: Long): String {
    val format = SimpleDateFormat("EEE d MMM", Locale.CANADA_FRENCH)
    return format.format(Date(millis))
}
