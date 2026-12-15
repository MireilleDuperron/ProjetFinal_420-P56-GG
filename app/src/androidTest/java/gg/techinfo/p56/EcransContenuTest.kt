package gg.techinfo.p56

import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import gg.techinfo.p56.data.Film
import gg.techinfo.p56.data.local.Profil
import gg.techinfo.p56.data.local.Role
import gg.techinfo.p56.ui.TypeEcran
import gg.techinfo.p56.ui.films.FilmsUiState
import gg.techinfo.p56.ui.films.ListeFilmsContenu
import gg.techinfo.p56.ui.films.Statut
import gg.techinfo.p56.ui.profils.FormulaireProfil
import gg.techinfo.p56.ui.profils.FormulaireProfilContenu
import gg.techinfo.p56.ui.profils.ProfilsContenu
import gg.techinfo.p56.ui.theme.ProjetFinalTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

// Tests écrans (composables sans état, sans réseau ni base de données)
class EcransContenuTest {

    @get:Rule
    val regle = createComposeRule()

    private fun etat(
        statut: Statut = Statut.SUCCES,
        films: List<Film> = FilmsDeTest.liste,
        depuisSecours: Boolean = false,
        selectionId: Int? = null,
    ) = FilmsUiState(
        statut = statut,
        tousLesFilms = films,
        filmsAffiches = films,
        genres = listOf("Animation", "Comédie / Comedy", "Drame / Drama"),
        depuisSecours = depuisSecours,
        filmSelectionneId = selectionId,
    )

    private fun afficherListe(
        etat: FilmsUiState,
        typeEcran: TypeEcran = TypeEcran.COMPACT,
        onRecherche: (String) -> Unit = {},
        onFilmClick: (Film) -> Unit = {},
        onReessayer: () -> Unit = {},
    ) = regle.setContent {
        ProjetFinalTheme {
            ListeFilmsContenu(etat, typeEcran, onRecherche, {}, {}, onFilmClick, onReessayer)
        }
    }

    // Films
    @Test
    fun liste_affiche_les_films_et_le_compteur() {
        afficherListe(etat())
        regle.onNodeWithText("Chien 51").assertExists()
        regle.onNodeWithText("La Chorale").assertExists()
        regle.onNodeWithText("4 film(s)").assertExists()
    }

    @Test
    fun etat_chargement_affiche_un_message() {
        afficherListe(etat(statut = Statut.CHARGEMENT, films = emptyList()))
        regle.onNodeWithText("Chargement des films…").assertExists()
    }

    @Test
    fun etat_erreur_propose_de_reessayer() {
        var reessaye = false
        afficherListe(etat(statut = Statut.ERREUR, films = emptyList()), onReessayer = { reessaye = true })
        regle.onNodeWithText("Impossible de charger les films.").assertExists()
        regle.onNodeWithText("Réessayer").performClick()
        assertTrue(reessaye)
    }

    @Test
    fun mode_secours_affiche_un_bandeau() {
        afficherListe(etat(depuisSecours = true))
        regle.onNodeWithText("Mode hors ligne", substring = true).assertExists()
    }

    @Test
    fun liste_vide_affiche_un_message() {
        afficherListe(etat(films = emptyList()))
        regle.onNodeWithText("Aucun film ne correspond à votre recherche.").assertExists()
    }

    @Test
    fun saisie_dans_la_recherche_appelle_le_ecouteur() {
        var recherche = ""
        afficherListe(etat(), onRecherche = { recherche = it })
        regle.onNodeWithText("Rechercher un film").performTextInput("arco")
        assertEquals("arco", recherche)
    }

    @Test
    fun clic_sur_un_film_appelle_le_ecouteur() {
        var clique: Film? = null
        afficherListe(etat(), onFilmClick = { clique = it })
        regle.onNodeWithText("Capitaine").performClick()
        assertEquals("Capitaine", clique?.titreOriginal)
    }

    @Test
    fun tablette_sans_selection_invite_a_choisir_un_film() {
        afficherListe(etat(), TypeEcran.LARGE)
        regle.onNodeWithText("Sélectionnez un film pour voir ses détails.").assertExists()
    }

    @Test
    fun tablette_avec_selection_affiche_le_detail_a_cote_de_la_liste() {
        afficherListe(etat(selectionId = 0), TypeEcran.LARGE)
        regle.onNodeWithText("Titre original").assertExists()
        regle.onNodeWithText("Titre anglais").assertExists()
        assertTrue(regle.onAllNodesWithText("La Chorale").fetchSemanticsNodes().isNotEmpty())
    }

    @Test
    fun telephone_n_affiche_pas_le_volet_de_detail() {
        afficherListe(etat(selectionId = 1), TypeEcran.COMPACT)
        assertEquals(0, regle.onAllNodesWithText("Titre original").fetchSemanticsNodes().size)
    }

    // Profils
    private val alice = Profil(1, "Alice", "abc", setOf(Role.CRITIQUE, Role.CINEPHILE))

    @Test
    fun profils_liste_vide_propose_d_en_creer_un() {
        regle.setContent { ProjetFinalTheme { ProfilsContenu(emptyList(), {}, {}, {}) } }
        regle.onNodeWithText("Aucun profil enregistré.").assertExists()
        regle.onNodeWithText("Créer un profil").assertExists()
    }

    @Test
    fun profils_affiche_le_nom_et_les_roles() {
        regle.setContent { ProjetFinalTheme { ProfilsContenu(listOf(alice), {}, {}, {}) } }
        regle.onNodeWithText("Alice").assertExists()
        regle.onNodeWithText("Cinéphile • Critique").assertExists()
    }

    @Test
    fun profils_supprimer_demande_une_confirmation() {
        var supprime: Profil? = null
        regle.setContent { ProjetFinalTheme { ProfilsContenu(listOf(alice), {}, {}, { supprime = it }) } }

        regle.onNodeWithContentDescription("Supprimer Alice").performClick()
        regle.onNodeWithText("Supprimer ce profil ?").assertExists()
        assertEquals(null, supprime) // rien n'est effacé avant la confirmation

        regle.onNodeWithText("Supprimer").performClick()
        assertEquals(alice, supprime)
    }

    @Test
    fun profils_modifier_appelle_le_ecouteur() {
        var modifie: Profil? = null
        regle.setContent { ProjetFinalTheme { ProfilsContenu(listOf(alice), {}, { modifie = it }, {}) } }
        regle.onNodeWithContentDescription("Modifier Alice").performClick()
        assertEquals(alice, modifie)
    }

    // Formulaire profil

    private fun afficherFormulaire(
        formulaire: FormulaireProfil,
        onRole: (Role) -> Unit = {},
        onNom: (String) -> Unit = {},
        onSauvegarder: () -> Unit = {},
    ) = regle.setContent {
        ProjetFinalTheme { FormulaireProfilContenu(formulaire, onNom, onRole, {}, onSauvegarder, {}) }
    }

    @Test
    fun formulaire_incomplet_desactive_le_bouton_sauvegarder() {
        afficherFormulaire(FormulaireProfil(nom = "Alice"))
        regle.onNodeWithText("Sauvegarder").assertIsNotEnabled()
        regle.onNodeWithText("Un nom, une photo et au moins un rôle sont obligatoires.").assertExists()
    }

    @Test
    fun formulaire_complet_active_le_bouton_sauvegarder() {
        var sauvegarde = false
        afficherFormulaire(FormulaireProfil(nom = "Alice", photo = "abc", roles = setOf(Role.CRITIQUE)), onSauvegarder = { sauvegarde = true })
        regle.onNodeWithText("Sauvegarder").assertIsEnabled().performClick()
        assertTrue(sauvegarde)
    }

    @Test
    fun formulaire_transmet_les_roles_et_le_nom_saisis() {
        var role: Role? = null
        var nom = ""
        afficherFormulaire(FormulaireProfil(), onRole = { role = it }, onNom = { nom = it })
        regle.onNodeWithText("Critique").performClick()
        regle.onNodeWithText("Nom").performTextInput("Bob")
        assertEquals(Role.CRITIQUE, role)
        assertEquals("Bob", nom)
    }
}
