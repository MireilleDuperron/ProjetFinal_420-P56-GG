package gg.techinfo.p56.ui.films

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import gg.techinfo.p56.data.Film

/** Écran de détail utilisé sur téléphone (route films/{filmId}). */
@Composable
fun EcranDetailFilm(viewModel: FilmsViewModel, filmId: Int, modifier: Modifier = Modifier) {
    val etat by viewModel.etat.collectAsStateWithLifecycle()
    val film = etat.tousLesFilms.firstOrNull { it.id == filmId }
    when {
        film != null -> DetailFilmContenu(film, modifier)
        etat.statut == Statut.CHARGEMENT -> Text("Chargement…", modifier.padding(16.dp))
        else -> Text("Film introuvable.", modifier.padding(16.dp))
    }
}

/** Contenu réutilisé : écran de détail (téléphone) ET volet de droite (tablette / paysage). */
@Composable
fun DetailFilmContenu(film: Film, modifier: Modifier = Modifier) {
    Column(
        modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Text(film.titreFrancais, style = MaterialTheme.typography.headlineMedium)
        if (film.estQuebecois) {
            Text(
                "Film québécois",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.secondary,
            )
        }
        InfoLigne("Titre original", film.titreOriginal)
        film.titreAnglais?.takeIf { it != film.titreOriginal && it != film.titreFrancais }
            ?.let { InfoLigne("Titre anglais", it) }
        InfoLigne("Année", film.annee?.toString() ?: "Inconnue")
        InfoLigne("Genre", film.genre)
        InfoLigne("Pays", film.listePays.joinToString(", ").ifBlank { "Inconnu" })
    }
}

@Composable
private fun InfoLigne(libelle: String, valeur: String) {
    Column(horizontalAlignment = Alignment.Start) {
        Text(libelle, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
        Text(valeur, style = MaterialTheme.typography.bodyLarge)
    }
}