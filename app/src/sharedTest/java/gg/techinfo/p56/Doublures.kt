package gg.techinfo.p56

import gg.techinfo.p56.data.Film
import gg.techinfo.p56.data.FilmsRepository
import gg.techinfo.p56.data.ResultatFilms
import gg.techinfo.p56.data.local.Profil
import gg.techinfo.p56.data.local.ProfilRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update

// Doublures partagées par les tests unitaires etinstrumentés
// Aucun réseau et aucune base de données (les tests sont rapides et prévisibles)

object FilmsDeTest {
    val liste = listOf(
        Film(0, "Chien 51", 2025, "Drame / Drama", "Chien 51 / Dog 51", "France"),
        Film(1, "The Choral", 2024, "Comédie / Comedy", "La Chorale / The Choral", "United Kingdom"),
        Film(2, "Capitaine", 2025, "Drame / Drama", "Capitaine / Captain", "Canada / Quebec"),
        Film(3, "Arco", 2025, "Animation", "Arco", "France"),
    )
}

// Films
class FakeFilmsRepository(
    var films: List<Film> = FilmsDeTest.liste,
    var depuisSecours: Boolean = false,
    var erreur: Exception? = null,
) : FilmsRepository {
    override suspend fun obtenirFilms(): ResultatFilms {
        erreur?.let { throw it }
        return ResultatFilms(films, depuisSecours)
    }
}

// Profils
class FakeProfilRepository(initiaux: List<Profil> = emptyList()) : ProfilRepository {
    private val liste = MutableStateFlow(initiaux)

    private var prochainId = (initiaux.maxOfOrNull { it.id } ?: 0) + 1

    override val profils: Flow<List<Profil>> = liste

    // Retourne profil ou null
    override suspend fun trouver(id: Int): Profil? = liste.value.firstOrNull { it.id == id }

    override suspend fun ajouter(profil: Profil) {
        liste.update { it + profil.copy(id = prochainId++) }
    }

    override suspend fun modifier(profil: Profil) {
        liste.update { l -> l.map { if (it.id == profil.id) profil else it } }
    }

    override suspend fun supprimer(profil: Profil) {
        liste.update { l -> l.filterNot { it.id == profil.id } }
    }

    fun contenu(): List<Profil> = liste.value
}
