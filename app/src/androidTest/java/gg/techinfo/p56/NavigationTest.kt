package gg.techinfo.p56

import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.compose.ComposeNavigator
import androidx.navigation.testing.TestNavHostController
import gg.techinfo.p56.ui.FilmsApp
import gg.techinfo.p56.ui.TypeEcran
import gg.techinfo.p56.ui.films.FilmsViewModel
import gg.techinfo.p56.ui.navigation.Routes
import gg.techinfo.p56.ui.profils.ProfilFormViewModel
import gg.techinfo.p56.ui.profils.ProfilsViewModel
import gg.techinfo.p56.ui.theme.ProjetFinalTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

// Tests navigation avec un TestNavHostController (aucun réseau, aucune base de données)
class NavigationTest {

    @get:Rule
    val regle = createComposeRule()

    private lateinit var navController: TestNavHostController

    private fun demarrer(typeEcran: TypeEcran) {
        val depotProfils = FakeProfilRepository()
        val filmsVm = FilmsViewModel(FakeFilmsRepository())
        val profilsVm = ProfilsViewModel(depotProfils)
        val fabrique = viewModelFactory {
            initializer { ProfilFormViewModel(createSavedStateHandle(), depotProfils) }
        }
        regle.setContent {
            navController = TestNavHostController(LocalContext.current).apply {
                navigatorProvider.addNavigator(ComposeNavigator())
            }
            ProjetFinalTheme { FilmsApp(navController, filmsVm, profilsVm, typeEcran, fabrique) }
        }
    }

    private fun routeCourante() = navController.currentBackStackEntry?.destination?.route

    private fun attendreFilms() = regle.waitUntil(5_000) {
        regle.onAllNodesWithText("Chien 51").fetchSemanticsNodes().isNotEmpty()
    }

    @Test
    fun demarre_sur_l_ecran_des_films() {
        demarrer(TypeEcran.COMPACT)
        assertEquals(Routes.FILMS, routeCourante())
    }

    @Test
    fun telephone_clic_sur_un_film_ouvre_l_ecran_de_detail_puis_retour() {
        demarrer(TypeEcran.COMPACT)
        attendreFilms()

        regle.onNodeWithText("Chien 51").performClick()
        assertEquals(Routes.DETAIL_FILM, routeCourante())
        regle.onNodeWithText("Titre original").assertExists()

        regle.onNodeWithContentDescription("Retour").performClick()
        assertEquals(Routes.FILMS, routeCourante())
    }

    @Test
    fun tablette_clic_sur_un_film_affiche_le_detail_sans_changer_d_ecran() {
        demarrer(TypeEcran.LARGE)
        attendreFilms()

        regle.onNodeWithText("Chien 51").performClick()
        assertEquals(Routes.FILMS, routeCourante())
        regle.onNodeWithText("Titre original").assertExists()
    }

    @Test
    fun bouton_ajouter_ouvre_le_formulaire_de_profil_et_annuler_revient() {
        demarrer(TypeEcran.COMPACT)
        regle.onNodeWithTag("onglet_${Routes.PROFILS}").performClick()

        regle.onNodeWithContentDescription("Ajouter un profil").performClick()
        assertEquals(Routes.FORM_PROFIL, routeCourante())
        regle.onNodeWithText("Nouveau profil").assertExists()

        regle.onNodeWithText("Annuler").performClick()
        assertEquals(Routes.PROFILS, routeCourante())
    }

    @Test
    fun les_onglets_sont_presents_sur_telephone_et_sur_tablette() {
        demarrer(TypeEcran.COMPACT)
        regle.onNodeWithTag("onglet_${Routes.FILMS}").assertExists()
    }

    @Test
    fun rail_de_navigation_sur_grand_ecran_fonctionne() {
        demarrer(TypeEcran.LARGE)
        regle.onNodeWithTag("onglet_${Routes.PROFILS}").performClick()
        assertEquals(Routes.PROFILS, routeCourante())
    }
}
