package gg.techinfo.p56.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import gg.techinfo.p56.ui.films.FilmsViewModel
import gg.techinfo.p56.ui.navigation.FilmsNavHost
import gg.techinfo.p56.ui.navigation.OngletRacine
import gg.techinfo.p56.ui.navigation.Routes
import gg.techinfo.p56.ui.profils.ProfilFormViewModel
import gg.techinfo.p56.ui.profils.ProfilsViewModel

/**
 * Racine de l'interface : barre du haut + navigation + graphe.
 *  - COMPACT : NavigationBar (en bas)
 *  - LARGE   : NavigationRail (à gauche)
 * Le NavController et les ViewModels sont reçus en paramètres (facile à remplacer dans les tests).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FilmsApp(
    navController: NavHostController,
    filmsViewModel: FilmsViewModel,
    profilsViewModel: ProfilsViewModel,
    typeEcran: TypeEcran = typeEcranActuel(),
    formViewModelFactory: ViewModelProvider.Factory = ProfilFormViewModel.Factory,
) {
    val entree by navController.currentBackStackEntryAsState()
    val route = entree?.destination?.route
    val profilId = entree?.arguments?.getInt(Routes.ARG_PROFIL_ID)
    val estRacine = OngletRacine.values().any { it.route == route }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(titreEcran(route, profilId)) },
                navigationIcon = {
                    if (route != null && !estRacine) {
                        IconButton(onClick = { navController.navigateUp() }) {
                            Icon(Icons.Filled.ArrowBack, contentDescription = "Retour")
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    navigationIconContentColor = MaterialTheme.colorScheme.onPrimary,
                ),
            )
        },
        bottomBar = {
            if (typeEcran == TypeEcran.COMPACT && estRacine) {
                NavigationBar {
                    OngletRacine.values().forEach { onglet ->
                        NavigationBarItem(
                            selected = route == onglet.route,
                            onClick = { allerA(navController, onglet.route) },
                            icon = { Icon(onglet.icone, contentDescription = null) },
                            label = { Text(onglet.titre) },
                            modifier = Modifier.testTag("onglet_${onglet.route}"),
                        )
                    }
                }
            }
        },
    ) { marges ->
        Row(Modifier.padding(marges).fillMaxSize()) {
            if (typeEcran == TypeEcran.LARGE && estRacine) {
                NavigationRail {
                    OngletRacine.values().forEach { onglet ->
                        NavigationRailItem(
                            selected = route == onglet.route,
                            onClick = { allerA(navController, onglet.route) },
                            icon = { Icon(onglet.icone, contentDescription = null) },
                            label = { Text(onglet.titre) },
                            modifier = Modifier.testTag("onglet_${onglet.route}"),
                        )
                    }
                }
            }
            FilmsNavHost(
                navController = navController,
                filmsViewModel = filmsViewModel,
                profilsViewModel = profilsViewModel,
                typeEcran = typeEcran,
                formViewModelFactory = formViewModelFactory,
                modifier = Modifier.weight(1f).fillMaxHeight(),
            )
        }
    }
}

private fun titreEcran(route: String?, profilId: Int?): String = when (route) {
    Routes.FILMS -> "Films en salle"
    Routes.DETAIL_FILM -> "Détail du film"
    Routes.PROFILS -> "Profils"
    Routes.FORM_PROFIL ->
        if (profilId == ProfilFormViewModel.NOUVEAU) "Nouveau profil" else "Modifier le profil"
    else -> "ProjetFinal"
}

/** Navigation entre onglets : une seule copie de chaque onglet, état conservé quand on y revient. */
private fun allerA(navController: NavHostController, route: String) {
    navController.navigate(route) {
        popUpTo(Routes.FILMS) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}