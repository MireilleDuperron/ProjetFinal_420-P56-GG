package gg.techinfo.p56.ui.films

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import gg.techinfo.p56.FilmsApplication
import gg.techinfo.p56.data.Film
import gg.techinfo.p56.data.FilmsRepository
import gg.techinfo.p56.data.FiltresFilms
import gg.techinfo.p56.data.filtrer
import gg.techinfo.p56.data.normaliser
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class Statut { CHARGEMENT, SUCCES, ERREUR }

// Tout ce dont l'interface a besoin pour dessiner les écrans
data class FilmsUiState(
    val statut: Statut = Statut.CHARGEMENT,
    val tousLesFilms: List<Film> = emptyList(),
    val filmsAffiches: List<Film> = emptyList(),
    val genres: List<String> = emptyList(),
    val filtres: FiltresFilms = FiltresFilms(),
    val depuisSecours: Boolean = false,
    val filmSelectionneId: Int? = null,
) {
    val filmSelectionne: Film? get() = tousLesFilms.firstOrNull { it.id == filmSelectionneId }

    fun avecFiltresAppliques(): FilmsUiState = copy(filmsAffiches = tousLesFilms.filtrer(filtres))
}

class FilmsViewModel(private val filmsRepository: FilmsRepository) : ViewModel() {

    private val _etat = MutableStateFlow(FilmsUiState())
    val etat: StateFlow<FilmsUiState> = _etat.asStateFlow()

    init {
        charger()
    }

    fun charger() {
        viewModelScope.launch {
            _etat.update { it.copy(statut = Statut.CHARGEMENT) }

            try {
                val resultat = filmsRepository.obtenirFilms()

                val films = resultat.films.sortedBy { it.titreFrancais.normaliser() }

                _etat.update {
                    it.copy(
                        statut = Statut.SUCCES,
                        tousLesFilms = films,
                        genres = films.map { f -> f.genre }.distinct().sorted(),
                        depuisSecours = resultat.depuisSecours,
                    ).avecFiltresAppliques()
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _etat.update { it.copy(statut = Statut.ERREUR) }
            }
        }
    }

    fun modifierRecherche(texte: String) = modifierFiltres { it.copy(recherche = texte) }

    fun choisirGenre(genre: String?) = modifierFiltres { it.copy(genre = genre) }

    fun basculerQuebecois() = modifierFiltres { it.copy(seulementQuebecois = !it.seulementQuebecois) }

    fun selectionnerFilm(id: Int?) = _etat.update { it.copy(filmSelectionneId = id) }

    private fun modifierFiltres(transformation: (FiltresFilms) -> FiltresFilms) {
        _etat.update { it.copy(filtres = transformation(it.filtres)).avecFiltresAppliques() }
    }

    // Construit FilmsViewModel correctement en lui fournissant FilmsRepository
    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val application = this[APPLICATION_KEY] as FilmsApplication
                FilmsViewModel(application.container.filmsRepository)
            }
        }
    }
}