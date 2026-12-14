package gg.techinfo.p56.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalConfiguration

// Téléphone ou tablette, portrait ou paysage.
// COMPACT (< 600 dp) : barre de navigation en bas, un seul volet
// LARGE (>= 600 dp) : rail de navigation à gauche, deux volets

enum class TypeEcran { COMPACT, LARGE }

const val LARGEUR_MIN_ECRAN_LARGE_DP = 600

@Composable
fun typeEcranActuel(): TypeEcran =
    if (LocalConfiguration.current.screenWidthDp >= LARGEUR_MIN_ECRAN_LARGE_DP) {
        TypeEcran.LARGE
    } else {
        TypeEcran.COMPACT
    }
