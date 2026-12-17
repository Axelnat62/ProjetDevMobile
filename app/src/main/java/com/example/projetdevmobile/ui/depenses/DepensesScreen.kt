package com.example.projetdevmobile.ui.depenses

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import java.util.Locale

@Composable
fun DepensesRoute(
    viewModel: DepensesViewModel
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    DepensesScreen(
        uiState = uiState,
        onAjouterDepense = viewModel::ajouterDepense,
        onSupprimerDepense = viewModel::supprimerDepense,
        onEffacerErreur = viewModel::effacerErreur
    )
}

@Composable
fun DepensesScreen(
    uiState: DepensesUiState,
    onAjouterDepense: (String, String, Long?) -> Unit,
    onSupprimerDepense: (Long) -> Unit,
    onEffacerErreur: () -> Unit
) {
    var titre by rememberSaveable { mutableStateOf("") }
    var montantTexte by rememberSaveable { mutableStateOf("") }
    var payeurIdSelectionne by rememberSaveable { mutableStateOf<Long?>(null) }

    LaunchedEffect(uiState.colocataires) {
        if (uiState.colocataires.none { it.id == payeurIdSelectionne }) {
            payeurIdSelectionne = uiState.colocataires.firstOrNull()?.id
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
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(
                text = "Dépenses & soldes",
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
            ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("Total dépensé", style = MaterialTheme.typography.labelMedium)
                            Text(
                                text = formaterMontant(uiState.totalDepenses),
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("Part / personne", style = MaterialTheme.typography.labelMedium)
                            Text(
                                text = formaterMontant(uiState.partParPersonne),
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }

                    HorizontalDivider(Modifier.padding(vertical = 4.dp))

                    Text(
                        text = "Qui doit combien ?",
                        style = MaterialTheme.typography.titleSmall
                    )

                    if (uiState.colocataires.size < 2) {
                        Text(
                            text = "Ajoute au moins 2 colocataires dans l'onglet Groupe pour calculer les soldes.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else if (uiState.remboursements.isEmpty()) {
                        Text(
                            text = "Tout le monde est quitte !",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    } else {
                        uiState.remboursements.forEach { r ->
                            Text(
                                text = "• ${r.debiteur} doit ${formaterMontant(r.montant)} à ${r.creancier}",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Medium
                            )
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
                        text = "Nouvelle dépense",
                        style = MaterialTheme.typography.titleMedium
                    )

                    if (uiState.colocataires.isEmpty()) {
                        Text(
                            text = "Commence par ajouter des colocataires dans l'onglet Groupe.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        OutlinedTextField(
                            value = titre,
                            onValueChange = { titre = it },
                            label = { Text("Description (ex. Épicerie, Internet)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )

                        OutlinedTextField(
                            value = montantTexte,
                            onValueChange = { montantTexte = it },
                            label = { Text("Montant ($)") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.fillMaxWidth()
                        )

                        Text(
                            text = "Payé par :",
                            style = MaterialTheme.typography.labelLarge
                        )

                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(
                                items = uiState.colocataires,
                                key = { it.id }
                            ) { coloc ->
                                FilterChip(
                                    selected = coloc.id == payeurIdSelectionne,
                                    onClick = { payeurIdSelectionne = coloc.id },
                                    label = { Text(coloc.nom) }
                                )
                            }
                        }

                        Button(
                            onClick = {
                                onAjouterDepense(titre, montantTexte, payeurIdSelectionne)
                                if (titre.isNotBlank() && montantTexte.replace(',', '.').toDoubleOrNull() != null) {
                                    titre = ""
                                    montantTexte = ""
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Ajouter la dépense")
                        }
                    }
                }
            }
        }

        item {
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Historique (${uiState.depenses.size})",
                style = MaterialTheme.typography.titleMedium
            )
        }

        if (uiState.depenses.isEmpty()) {
            item {
                Text(
                    text = "Aucune dépense enregistrée.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            items(
                items = uiState.depenses,
                key = { it.depense.id }
            ) { ligne ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = ligne.depense.titre,
                                style = MaterialTheme.typography.titleSmall
                            )
                            Text(
                                text = "Payé par ${ligne.nomPayeur}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = formaterMontant(ligne.depense.montant),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            IconButton(onClick = { onSupprimerDepense(ligne.depense.id) }) {
                                Icon(
                                    imageVector = Icons.Default.Delete,
                                    contentDescription = "Supprimer ${ligne.depense.titre}",
                                    tint = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun formaterMontant(montant: Double): String {
    return String.format(Locale.getDefault(), "%.2f $", montant)
}
