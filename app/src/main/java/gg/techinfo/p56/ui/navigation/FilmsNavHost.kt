package gg.techinfo.p56.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import gg.techinfo.p56.ui.TypeEcran
import gg.techinfo.p56.ui.films.EcranDetailFilm
import gg.techinfo.p56.ui.films.EcranFilms
import gg.techinfo.p56.ui.films.FilmsViewModel
import gg.techinfo.p56.ui.profils.EcranFormulaireProfil
import gg.techinfo.p56.ui.profils.EcranProfils
import gg.techinfo.p56.ui.profils.ProfilFormViewModel
import gg.techinfo.p56.ui.profils.ProfilsViewModel

@Composable
fun FilmsNavHost(
    navController: NavHostController,
    filmsViewModel: FilmsViewModel,
    profilsViewModel: ProfilsViewModel,
    typeEcran: TypeEcran,
    modifier: Modifier = Modifier,
    // Paramètre les tests de navigation
    formViewModelFactory: ViewModelProvider.Factory = ProfilFormViewModel.Factory,
) {
    // Le type d'écran change à la rotation
    val typeEcranCourant = rememberUpdatedState(typeEcran)

    NavHost(navController = navController, startDestination = Routes.FILMS, modifier = modifier) {

        composable(Routes.FILMS) {
            EcranFilms(
                viewModel = filmsViewModel,
                typeEcran = typeEcranCourant.value,
                onFilmClick = { film ->
                    if (typeEcranCourant.value == TypeEcran.LARGE) {
                        // Deux volets : on ne change pas d'écran, on met le détail à droite
                        filmsViewModel.selectionnerFilm(film.id)
                    } else {
                        navController.navigate(Routes.detailFilm(film.id))
                    }
                },
            )
        }

        composable(
            route = Routes.DETAIL_FILM,
            arguments = listOf(navArgument(Routes.ARG_FILM_ID) { type = NavType.IntType }),
        ) { entree ->
            val filmId = entree.arguments?.getInt(Routes.ARG_FILM_ID) ?: -1
            if (typeEcranCourant.value == TypeEcran.LARGE) {
                // Rotation vers un grand écran pendant qu'on regardait le détail :
                // on revient à la liste, qui affiche déjà ce film dans son volet de droite.
                LaunchedEffect(filmId) {
                    filmsViewModel.selectionnerFilm(filmId)
                    navController.popBackStack()
                }
            } else {
                EcranDetailFilm(viewModel = filmsViewModel, filmId = filmId)
            }
        }

        composable(Routes.PROFILS) {
            EcranProfils(
                viewModel = profilsViewModel,
                onAjouter = { navController.navigate(Routes.formProfil(ProfilFormViewModel.NOUVEAU)) },
                onModifier = { profil -> navController.navigate(Routes.formProfil(profil.id)) },
            )
        }

        composable(
            route = Routes.FORM_PROFIL,
            arguments = listOf(navArgument(Routes.ARG_PROFIL_ID) { type = NavType.IntType }),
        ) {
            // ViewModel lié à CETTE entrée de navigation (créé avec l'argument profilId)
            val formViewModel: ProfilFormViewModel = viewModel(factory = formViewModelFactory)
            EcranFormulaireProfil(
                viewModel = formViewModel,
                onTermine = { navController.popBackStack() },
            )
        }
    }
}
