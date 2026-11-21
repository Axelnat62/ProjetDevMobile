package com.example.projetdevmobile.ui.groupe

import android.content.Intent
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
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilledTonalButton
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun GroupeRoute(
    viewModel: GroupeViewModel
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    GroupeScreen(
        uiState = uiState,
        onEnregistrerGroupe = viewModel::enregistrerGroupe,
        onAjouterColocataire = viewModel::ajouterColocataire,
        onSupprimerColocataire = viewModel::supprimerColocataire,
        onEffacerErreur = viewModel::effacerErreur,
        onPartagerCode = { nomGroupe, code ->
            val message = "Rejoins notre colocation \"$nomGroupe\" sur ColocSync avec le code : $code"
            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, message)
            }
            val chooser = Intent.createChooser(sendIntent, "Partager le code d'invitation")
            context.startActivity(chooser)
        }
    )
}

@Composable
fun GroupeScreen(
    uiState: GroupeUiState,
    onEnregistrerGroupe: (String, String) -> Unit,
    onAjouterColocataire: (String) -> Unit,
    onSupprimerColocataire: (Long) -> Unit,
    onEffacerErreur: () -> Unit,
    onPartagerCode: (String, String) -> Unit
) {
    var nomGroupe by rememberSaveable { mutableStateOf("") }
    var codeInvitation by rememberSaveable { mutableStateOf("") }
    var nouveauColoc by rememberSaveable { mutableStateOf("") }

    LaunchedEffect(uiState.groupe) {
        uiState.groupe?.let { groupe ->
            if (nomGroupe.isBlank()) nomGroupe = groupe.nom
            if (codeInvitation.isBlank()) codeInvitation = groupe.codeInvitation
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
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = "Mon groupe de colocation",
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
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = if (uiState.groupe == null) "Créer la colocation" else "Informations du groupe",
                        style = MaterialTheme.typography.titleMedium
                    )

                    OutlinedTextField(
                        value = nomGroupe,
                        onValueChange = { nomGroupe = it },
                        label = { Text("Nom de la colocation (ex. Appart 4B)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = codeInvitation,
                        onValueChange = { codeInvitation = it },
                        label = { Text("Code d'invitation (ex. COLOC2026)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { onEnregistrerGroupe(nomGroupe, codeInvitation) },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Enregistrer")
                        }

                        if (uiState.groupe != null) {
                            FilledTonalButton(
                                onClick = {
                                    onPartagerCode(uiState.groupe.nom, uiState.groupe.codeInvitation)
                                }
                            ) {
                                Icon(Icons.Default.Share, contentDescription = "Partager")
                                Spacer(Modifier.width(6.dp))
                                Text("Inviter")
                            }
                        }
                    }
                }
            }
        }

        item {
            HorizontalDivider()
            Spacer(Modifier.height(8.dp))
            Text(
                text = "Colocataires (${uiState.colocataires.size})",
                style = MaterialTheme.typography.titleMedium
            )
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = nouveauColoc,
                    onValueChange = { nouveauColoc = it },
                    label = { Text("Prénom du colocataire") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                Button(
                    onClick = {
                        if (nouveauColoc.isNotBlank()) {
                            onAjouterColocataire(nouveauColoc)
                            nouveauColoc = ""
                        }
                    }
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Ajouter")
                }
            }
        }

        if (uiState.colocataires.isEmpty()) {
            item {
                Text(
                    text = "Aucun colocataire pour l'instant. Ajoute les membres pour pouvoir partager les dépenses.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            items(
                items = uiState.colocataires,
                key = { it.id }
            ) { coloc ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Person,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(Modifier.width(12.dp))
                            Text(
                                text = coloc.nom,
                                style = MaterialTheme.typography.bodyLarge
                            )
                        }
                        IconButton(onClick = { onSupprimerColocataire(coloc.id) }) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "Supprimer ${coloc.nom}",
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }
            }
        }
    }
}