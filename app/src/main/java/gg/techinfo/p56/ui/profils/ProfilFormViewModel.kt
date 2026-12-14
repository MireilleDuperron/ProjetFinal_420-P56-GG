package gg.techinfo.p56.ui.profils

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import gg.techinfo.p56.FilmsApplication
import gg.techinfo.p56.data.local.Profil
import gg.techinfo.p56.data.local.ProfilRepository
import gg.techinfo.p56.data.local.Role
import gg.techinfo.p56.ui.navigation.Routes
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class FormulaireProfil(
    val id: Int = 0,
    val nom: String = "",
    val photo: String = "",
    val roles: Set<Role> = emptySet(),
) {
    // Le profil est valide s'il a un nom, une photo et au moins un rôle
    val estValide: Boolean get() = nom.isNotBlank() && photo.isNotBlank() && roles.isNotEmpty()
}

// ViewModel du formulaire CRUD de profil
class ProfilFormViewModel(
    savedStateHandle: SavedStateHandle,
    private val profilRepository: ProfilRepository,
) : ViewModel() {
    private val profilId: Int = savedStateHandle[Routes.ARG_PROFIL_ID] ?: NOUVEAU

    val estEdition: Boolean = profilId != NOUVEAU

    private val _formulaire = MutableStateFlow(FormulaireProfil())

    val formulaire: StateFlow<FormulaireProfil> = _formulaire.asStateFlow()

    init {
        if (estEdition) {
            viewModelScope.launch {
                profilRepository.trouver(profilId)?.let { p -> _formulaire.value = FormulaireProfil(p.id, p.nom, p.photo, p.roles)
                }
            }
        }
    }

    fun modifierNom(nom: String) = _formulaire.update { it.copy(nom = nom) }

    fun definirPhoto(photoBase64: String) = _formulaire.update { it.copy(photo = photoBase64) }

    fun basculerRole(role: Role) = _formulaire.update {
        it.copy(roles = if (role in it.roles) it.roles - role else it.roles + role)
    }

    fun sauvegarder(onTermine: () -> Unit) {
        val f = _formulaire.value

        if (!f.estValide) {
            return
        }

        viewModelScope.launch {
            val profil = Profil(id = f.id, nom = f.nom.trim(), photo = f.photo, roles = f.roles)

            if (estEdition) {
                profilRepository.modifier(profil)
            } else {
                profilRepository.ajouter(profil)
            }

            onTermine()
        }
    }

    companion object {
        const val NOUVEAU = -1

        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val application = this[APPLICATION_KEY] as FilmsApplication
                ProfilFormViewModel(createSavedStateHandle(), application.container.profilRepository)
            }
        }
    }
}