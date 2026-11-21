package com.example.projetdevmobile.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.projetdevmobile.data.ColocRepository
import com.example.projetdevmobile.ui.courses.CoursesRoute
import com.example.projetdevmobile.ui.courses.CoursesViewModel
import com.example.projetdevmobile.ui.depenses.DepensesRoute
import com.example.projetdevmobile.ui.depenses.DepensesViewModel
import com.example.projetdevmobile.ui.groupe.GroupeRoute
import com.example.projetdevmobile.ui.groupe.GroupeViewModel
import kotlinx.serialization.Serializable

@Serializable
data object GroupeDestination

@Serializable
data object CoursesDestination

@Serializable
data object DepensesDestination

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ColocNavigation(
    repository: ColocRepository
) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    // Factory pour injecter le même Repository dans chaque ViewModel
    val factory = viewModelFactory {
        initializer { GroupeViewModel(repository) }
        initializer { CoursesViewModel(repository) }
        initializer { DepensesViewModel(repository) }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("ColocSync") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        },
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = currentDestination?.hasRoute(GroupeDestination::class) == true,
                    onClick = {
                        navController.navigate(GroupeDestination) {
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    icon = { Icon(Icons.Default.Group, contentDescription = "Groupe") },
                    label = { Text("Groupe") }
                )

                NavigationBarItem(
                    selected = currentDestination?.hasRoute(CoursesDestination::class) == true,
                    onClick = {
                        navController.navigate(CoursesDestination) {
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    icon = { Icon(Icons.Default.ShoppingCart, contentDescription = "Courses") },
                    label = { Text("Courses") }
                )

                NavigationBarItem(
                    selected = currentDestination?.hasRoute(DepensesDestination::class) == true,
                    onClick = {
                        navController.navigate(DepensesDestination) {
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    icon = { Icon(Icons.Default.AccountBalanceWallet, contentDescription = "Dépenses") },
                    label = { Text("Dépenses") }
                )
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = GroupeDestination,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable<GroupeDestination> {
                val vm: GroupeViewModel = viewModel(factory = factory)
                GroupeRoute(viewModel = vm)
            }

            composable<CoursesDestination> {
                val vm: CoursesViewModel = viewModel(factory = factory)
                CoursesRoute(viewModel = vm)
            }

            composable<DepensesDestination> {
                val vm: DepensesViewModel = viewModel(factory = factory)
                DepensesRoute(viewModel = vm)
            }
        }
    }
}