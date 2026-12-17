package com.example.projetdevmobile.ui.courses

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.projetdevmobile.model.ArticleCourse

@Composable
fun CoursesRoute(
    viewModel: CoursesViewModel
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    CoursesScreen(
        uiState = uiState,
        onAjouterArticle = viewModel::ajouterArticle,
        onBasculerAchete = viewModel::basculerAchete,
        onSupprimerArticle = viewModel::supprimerArticle,
        onNettoyerAchetes = viewModel::nettoyerAchetes,
        onEffacerErreur = viewModel::effacerErreur
    )
}

@Composable
fun CoursesScreen(
    uiState: CoursesUiState,
    onAjouterArticle: (String) -> Unit,
    onBasculerAchete: (ArticleCourse) -> Unit,
    onSupprimerArticle: (Long) -> Unit,
    onNettoyerAchetes: () -> Unit,
    onEffacerErreur: () -> Unit
) {
    var nouvelArticle by rememberSaveable { mutableStateOf("") }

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
                text = "Liste de courses",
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
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "À acheter : ${uiState.nombreRestants}",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = "Dans le panier : ${uiState.nombreAchetes}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    if (uiState.nombreAchetes > 0) {
                        OutlinedButton(onClick = onNettoyerAchetes) {
                            Text("Vider achetés")
                        }
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = nouvelArticle,
                    onValueChange = { nouvelArticle = it },
                    label = { Text("Ajouter un article (ex. Lait, Pain)") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                Button(
                    onClick = {
                        if (nouvelArticle.isNotBlank()) {
                            onAjouterArticle(nouvelArticle)
                            nouvelArticle = ""
                        }
                    }
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Ajouter")
                }
            }
        }

        if (uiState.articles.isEmpty()) {
            item {
                Text(
                    text = "La liste de courses est vide.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            items(
                items = uiState.articles,
                key = { it.id }
            ) { article ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onBasculerAchete(article) }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = article.achete,
                            onCheckedChange = { onBasculerAchete(article) }
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = article.nom,
                            style = MaterialTheme.typography.bodyLarge,
                            textDecoration = if (article.achete) TextDecoration.LineThrough else TextDecoration.None,
                            color = if (article.achete) {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            } else {
                                MaterialTheme.colorScheme.onSurface
                            },
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(onClick = { onSupprimerArticle(article.id) }) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "Supprimer ${article.nom}",
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }
            }
        }
    }
}
