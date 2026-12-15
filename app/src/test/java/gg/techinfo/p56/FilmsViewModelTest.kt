package gg.techinfo.p56

import gg.techinfo.p56.ui.films.FilmsViewModel
import gg.techinfo.p56.ui.films.Statut
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.io.IOException

class FilmsViewModelTest {

    @get:Rule
    val mainRule = MainDispatcherRule()

    @Test
    fun chargement_reussi_trie_par_titre_et_calcule_les_genres() {
        // Crée fausse instances vm films
        val vm = FilmsViewModel(FakeFilmsRepository())
        val etat = vm.etat.value
        assertEquals(Statut.SUCCES, etat.statut)
        assertEquals(listOf("Arco", "Capitaine", "Chien 51", "La Chorale"), etat.filmsAffiches.map { it.titreFrancais })
        assertEquals(listOf("Animation", "Comédie / Comedy", "Drame / Drama"), etat.genres)
    }

    @Test
    fun erreur_puis_reessayer() {
        val depot = FakeFilmsRepository(erreur = IOException("réseau"))
        val vm = FilmsViewModel(depot)
        assertEquals(Statut.ERREUR, vm.etat.value.statut)

        depot.erreur = null
        vm.charger()
        assertEquals(Statut.SUCCES, vm.etat.value.statut)
        assertEquals(4, vm.etat.value.filmsAffiches.size)
    }

    @Test
    fun indique_quand_les_donnees_viennent_du_fichier_de_secours() {
        val vm = FilmsViewModel(FakeFilmsRepository(depuisSecours = true))
        assertTrue(vm.etat.value.depuisSecours)
    }

    @Test
    fun recherche_filtre_la_liste_et_se_reinitialise() {
        val vm = FilmsViewModel(FakeFilmsRepository())
        vm.modifierRecherche("chorale")
        assertEquals(listOf("La Chorale"), vm.etat.value.filmsAffiches.map { it.titreFrancais })
        vm.modifierRecherche("")
        assertEquals(4, vm.etat.value.filmsAffiches.size)
    }

    @Test
    fun filtre_par_genre() {
        val vm = FilmsViewModel(FakeFilmsRepository())
        vm.choisirGenre("Drame / Drama")
        assertEquals(listOf("Capitaine", "Chien 51"), vm.etat.value.filmsAffiches.map { it.titreFrancais })
        vm.choisirGenre(null)
        assertEquals(4, vm.etat.value.filmsAffiches.size)
    }

    @Test
    fun filtre_quebecois_se_bascule() {
        val vm = FilmsViewModel(FakeFilmsRepository())
        vm.basculerQuebecois()
        assertEquals(listOf("Capitaine"), vm.etat.value.filmsAffiches.map { it.titreFrancais })
        vm.basculerQuebecois()
        assertEquals(4, vm.etat.value.filmsAffiches.size)
    }

    @Test
    fun filtres_combines() {
        val vm = FilmsViewModel(FakeFilmsRepository())
        vm.choisirGenre("Drame / Drama")
        vm.modifierRecherche("chien")
        assertEquals(listOf("Chien 51"), vm.etat.value.filmsAffiches.map { it.titreFrancais })
    }

    @Test
    fun selection_d_un_film() {
        val vm = FilmsViewModel(FakeFilmsRepository())
        vm.selectionnerFilm(2)
        assertEquals("Capitaine", vm.etat.value.filmSelectionne?.titreOriginal)
        vm.selectionnerFilm(null)
        assertNull(vm.etat.value.filmSelectionne)
    }
}
