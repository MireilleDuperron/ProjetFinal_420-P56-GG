package gg.techinfo.p56.ui.profils

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import gg.techinfo.p56.FilmsApplication
import gg.techinfo.p56.data.local.Profil
import gg.techinfo.p56.data.local.ProfilRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

// ViewModel de la liste des profils
class ProfilsViewModel(private val profilRepository: ProfilRepository) : ViewModel() {

    val profils: StateFlow<List<Profil>> = profilRepository.profils
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(TIMEOUT_MS), emptyList())

    fun supprimer(profil: Profil) {
        viewModelScope.launch { profilRepository.supprimer(profil) }
    }

    // Construit ProfilsViewModel correctement en lui fournissant ProfilsRepository
    companion object {
        private const val TIMEOUT_MS = 5_000L

        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val application = this[APPLICATION_KEY] as FilmsApplication
                ProfilsViewModel(application.container.profilRepository)
            }
        }
    }
}