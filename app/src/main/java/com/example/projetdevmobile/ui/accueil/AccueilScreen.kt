package com.example.projetdevmobile.ui.accueil

import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.GroupAdd
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun AccueilRoute(
    viewModel: AccueilViewModel,
    onOuvrirGroupe: (Long) -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    AccueilScreen(
        uiState = uiState,
        onCreerGroupe = viewModel::creerGroupe,
        onRejoindreGroupe = viewModel::rejoindreGroupe,
        onSupprimerGroupe = viewModel::supprimerGroupe,
        onOuvrirGroupe = onOuvrirGroupe,
        onEffacerErreur = viewModel::effacerErreur
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AccueilScreen(
    uiState: AccueilUiState,
    onCreerGroupe: (String, String) -> Unit,
    onRejoindreGroupe: (String, String) -> Unit,
    onSupprimerGroupe: (Long) -> Unit,
    onOuvrirGroupe: (Long) -> Unit,
    onEffacerErreur: () -> Unit
) {
    var afficherCreation by rememberSaveable { mutableStateOf(false) }
    var afficherRejoindre by rememberSaveable { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("ColocSync") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                ),
                actions = {
                    IconButton(onClick = { afficherRejoindre = true }) {
                        Icon(
                            imageVector = Icons.Default.GroupAdd,
                            contentDescription = "Rejoindre un groupe avec un code"
                        )
                    }
                    IconButton(onClick = { afficherCreation = true }) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "Créer un groupe"
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        if (uiState.chargement) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                CircularProgressIndicator()
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Text(
                        text = "Mes groupes",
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

                if (uiState.groupes.isEmpty()) {
                    item {
                        Spacer(Modifier.height(24.dp))
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "Aucun groupe pour l'instant.",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = "Appuie sur le bouton + en haut à droite pour créer ta première colocation.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                } else {
                    items(
                        items = uiState.groupes,
                        key = { it.id }
                    ) { groupe ->
                        ElevatedCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onOuvrirGroupe(groupe.id) }
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Group,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                    Spacer(Modifier.width(12.dp))
                                    Column {
                                        Text(
                                            text = groupe.nom,
                                            style = MaterialTheme.typography.titleMedium
                                        )
                                        Text(
                                            text = "Code : ${groupe.codeInvitation}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                IconButton(onClick = { onSupprimerGroupe(groupe.id) }) {
                                    Icon(
                                        imageVector = Icons.Default.Delete,
                                        contentDescription = "Supprimer ${groupe.nom}",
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

    if (afficherCreation) {
        DialogueDeuxChamps(
            titre = "Nouveau groupe",
            libelle1 = "Nom du groupe (ex. Appart 4B)",
            libelle2 = "Ton prénom",
            texteBouton = "Créer",
            onValider = { nom, prenom ->
                onCreerGroupe(nom, prenom)
                afficherCreation = false
            },
            onAnnuler = { afficherCreation = false }
        )
    }

    if (afficherRejoindre) {
        DialogueDeuxChamps(
            titre = "Rejoindre un groupe",
            libelle1 = "Code d'invitation (ex. A7K9P2)",
            libelle2 = "Ton prénom",
            texteBouton = "Rejoindre",
            onValider = { code, prenom ->
                onRejoindreGroupe(code, prenom)
                afficherRejoindre = false
            },
            onAnnuler = { afficherRejoindre = false }
        )
    }
}

/** Petite fenêtre réutilisée pour "Créer" et "Rejoindre". */
@Composable
private fun DialogueDeuxChamps(
    titre: String,
    libelle1: String,
    libelle2: String,
    texteBouton: String,
    onValider: (String, String) -> Unit,
    onAnnuler: () -> Unit
) {
    var champ1 by rememberSaveable { mutableStateOf("") }
    var champ2 by rememberSaveable { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onAnnuler,
        title = { Text(titre) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = champ1,
                    onValueChange = { champ1 = it },
                    label = { Text(libelle1) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = champ2,
                    onValueChange = { champ2 = it },
                    label = { Text(libelle2) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { if (champ1.isNotBlank()) onValider(champ1, champ2) },
                enabled = champ1.isNotBlank()
            ) {
                Text(texteBouton)
            }
        },
        dismissButton = {
            TextButton(onClick = onAnnuler) {
                Text("Annuler")
            }
        }
    )
}
