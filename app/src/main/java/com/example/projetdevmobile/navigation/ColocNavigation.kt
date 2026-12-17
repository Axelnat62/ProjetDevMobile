package com.example.projetdevmobile.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.example.projetdevmobile.data.ColocRepository
import com.example.projetdevmobile.ui.accueil.AccueilRoute
import com.example.projetdevmobile.ui.accueil.AccueilViewModel
import com.example.projetdevmobile.ui.courses.CoursesRoute
import com.example.projetdevmobile.ui.courses.CoursesViewModel
import com.example.projetdevmobile.ui.depenses.DepensesRoute
import com.example.projetdevmobile.ui.depenses.DepensesViewModel
import com.example.projetdevmobile.ui.evenements.EvenementsRoute
import com.example.projetdevmobile.ui.evenements.EvenementsViewModel
import com.example.projetdevmobile.ui.groupe.GroupeRoute
import com.example.projetdevmobile.ui.groupe.GroupeViewModel
import com.example.projetdevmobile.ui.taches.TachesRoute
import com.example.projetdevmobile.ui.taches.TachesViewModel
import kotlinx.serialization.Serializable

@Serializable
data object AccueilDestination

@Serializable
data class GroupeDetailDestination(val groupeId: Long)

@Composable
fun ColocNavigation(
    repository: ColocRepository
) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = AccueilDestination
    ) {
        composable<AccueilDestination> {
            val factory = viewModelFactory {
                initializer { AccueilViewModel(repository) }
            }
            val vm: AccueilViewModel = viewModel(factory = factory)
            AccueilRoute(
                viewModel = vm,
                onOuvrirGroupe = { groupeId ->
                    navController.navigate(GroupeDetailDestination(groupeId))
                }
            )
        }

        composable<GroupeDetailDestination> { backStackEntry ->
            val route = backStackEntry.toRoute<GroupeDetailDestination>()
            EspaceGroupe(
                repository = repository,
                groupeId = route.groupeId,
                onRetourAccueil = { navController.popBackStack() }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun EspaceGroupe(
    repository: ColocRepository,
    groupeId: Long,
    onRetourAccueil: () -> Unit
) {
    var ongletSelectionne by rememberSaveable { mutableIntStateOf(0) }

    val factory = viewModelFactory {
        initializer { GroupeViewModel(repository, groupeId) }
        initializer { CoursesViewModel(repository, groupeId) }
        initializer { DepensesViewModel(repository, groupeId) }
        initializer { TachesViewModel(repository, groupeId) }
        initializer { EvenementsViewModel(repository, groupeId) }
    }

    val groupeVm: GroupeViewModel = viewModel(factory = factory)
    val coursesVm: CoursesViewModel = viewModel(factory = factory)
    val depensesVm: DepensesViewModel = viewModel(factory = factory)
    val tachesVm: TachesViewModel = viewModel(factory = factory)
    val evenementsVm: EvenementsViewModel = viewModel(factory = factory)

    val groupeState by groupeVm.uiState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(groupeState.groupe?.nom ?: "ColocSync") },
                navigationIcon = {
                    IconButton(onClick = onRetourAccueil) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Retour aux groupes"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        },
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = ongletSelectionne == 0,
                    onClick = { ongletSelectionne = 0 },
                    icon = { Icon(Icons.Default.Group, contentDescription = "Membres") },
                    label = { Text("Membres") }
                )
                NavigationBarItem(
                    selected = ongletSelectionne == 1,
                    onClick = { ongletSelectionne = 1 },
                    icon = { Icon(Icons.Default.ShoppingCart, contentDescription = "Courses") },
                    label = { Text("Courses") }
                )
                NavigationBarItem(
                    selected = ongletSelectionne == 2,
                    onClick = { ongletSelectionne = 2 },
                    icon = { Icon(Icons.Default.AccountBalanceWallet, contentDescription = "Dépenses") },
                    label = { Text("Dépenses") }
                )
                NavigationBarItem(
                    selected = ongletSelectionne == 3,
                    onClick = { ongletSelectionne = 3 },
                    icon = { Icon(Icons.Default.Checklist, contentDescription = "Tâches") },
                    label = { Text("Tâches") }
                )
                NavigationBarItem(
                    selected = ongletSelectionne == 4,
                    onClick = { ongletSelectionne = 4 },
                    icon = { Icon(Icons.Default.Event, contentDescription = "Événements") },
                    label = { Text("Agenda") }
                )
            }
        }
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding)) {
            when (ongletSelectionne) {
                0 -> GroupeRoute(viewModel = groupeVm)
                1 -> CoursesRoute(viewModel = coursesVm)
                2 -> DepensesRoute(viewModel = depensesVm)
                3 -> TachesRoute(viewModel = tachesVm)
                4 -> EvenementsRoute(viewModel = evenementsVm)
            }
        }
    }
}
