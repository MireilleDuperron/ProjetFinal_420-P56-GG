package gg.techinfo.p56.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Person
import androidx.compose.ui.graphics.vector.ImageVector

object Routes {
    const val ARG_FILM_ID = "filmId"
    const val ARG_PROFIL_ID = "profilId"

    const val FILMS = "films"
    const val DETAIL_FILM = "films/{$ARG_FILM_ID}"
    const val PROFILS = "profils"
    const val FORM_PROFIL = "profil_form/{$ARG_PROFIL_ID}"

    fun detailFilm(id: Int) = "films/$id"
    fun formProfil(id: Int) = "profil_form/$id"
}

// Écrans de la barre de navigation
enum class OngletRacine(val route: String, val titre: String, val icone: ImageVector) {
    FILMS(Routes.FILMS, "Films", Icons.Filled.List),
    PROFILS(Routes.PROFILS, "Profils", Icons.Filled.Person)
}