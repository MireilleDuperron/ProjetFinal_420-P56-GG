package gg.techinfo.p56.ui.films

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import gg.techinfo.p56.data.Film
import gg.techinfo.p56.ui.TypeEcran

// Version avec ViewModel (branche l'état du ViewModel sur le contenu sans état)
@Composable
fun EcranFilms(
    viewModel: FilmsViewModel,
    typeEcran: TypeEcran,
    onFilmClick: (Film) -> Unit,
    modifier: Modifier = Modifier
) {
    val etat by viewModel.etat.collectAsStateWithLifecycle()

    ListeFilmsContenu(
        etat = etat,
        typeEcran = typeEcran,
        onRecherche = viewModel::modifierRecherche,
        onGenre = viewModel::choisirGenre,
        onQuebecois = viewModel::basculerQuebecois,
        onFilmClick = onFilmClick,
        onReessayer = viewModel::charger,
        modifier = modifier
    )
}

// Contenu SANS état (reçoit tout en paramètres / facile à tester et à prévisualiser)
@Composable
fun ListeFilmsContenu(
    etat: FilmsUiState,
    typeEcran: TypeEcran,
    onRecherche: (String) -> Unit,
    onGenre: (String?) -> Unit,
    onQuebecois: () -> Unit,
    onFilmClick: (Film) -> Unit,
    onReessayer: () -> Unit,
    modifier: Modifier = Modifier
) {
    when (etat.statut) {
        Statut.CHARGEMENT -> Chargement(modifier)
        Statut.ERREUR -> ErreurChargement(onReessayer, modifier)
        Statut.SUCCES ->
            if (typeEcran == TypeEcran.LARGE) {
                Row(modifier.fillMaxSize()) {
                    ColonneListe(
                        etat, onRecherche, onGenre, onQuebecois, onFilmClick,
                        Modifier.weight(0.45f).fillMaxHeight()
                    )
                    Box(
                        Modifier
                            .fillMaxHeight()
                            .width(1.dp)
                            .background(MaterialTheme.colorScheme.outlineVariant)
                    )
                    Box(Modifier.weight(0.55f).fillMaxHeight()) {
                        val film = etat.filmSelectionne

                        if (film != null) {
                            DetailFilmContenu(film)
                        } else {
                            Text(
                                "Sélectionnez un film pour voir ses détails.",
                                modifier = Modifier.align(Alignment.Center).padding(24.dp),
                                textAlign = TextAlign.Center,
                                style = MaterialTheme.typography.titleMedium
                            )
                        }
                    }
                }
            } else {
                ColonneListe(etat, onRecherche, onGenre, onQuebecois, onFilmClick, modifier.fillMaxSize())
            }
    }
}

// Écran de chargement
@Composable
private fun Chargement(modifier: Modifier = Modifier) {
    Column(
        modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        CircularProgressIndicator()
        Spacer(Modifier.height(16.dp))
        Text("Chargement des films…")
    }
}

@Composable
private fun ErreurChargement(onReessayer: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            "Impossible de charger les films.",
            style = MaterialTheme.typography.titleMedium,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(16.dp))
        Button(onClick = onReessayer) { Text("Réessayer") }
    }
}

@Composable
private fun ColonneListe(
    etat: FilmsUiState,
    onRecherche: (String) -> Unit,
    onGenre: (String?) -> Unit,
    onQuebecois: () -> Unit,
    onFilmClick: (Film) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier) {
        if (etat.depuisSecours) {
            BandeauSecours()
        }
        BarreFiltres(etat, onRecherche, onGenre, onQuebecois)
        Text(
            "${etat.filmsAffiches.size} film(s)",
            style = MaterialTheme.typography.labelLarge,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
        )
        if (etat.filmsAffiches.isEmpty()) {
            Text(
                "Aucun film ne correspond à votre recherche.",
                modifier = Modifier.padding(16.dp)
            )
        } else {
            LazyColumn(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(etat.filmsAffiches, key = { it.id }) { film ->
                    CarteFilm(film, selectionne = film.id == etat.filmSelectionneId, onClick = { onFilmClick(film) })
                }
            }
        }
    }
}

@Composable
private fun BandeauSecours() {
    Surface(color = MaterialTheme.colorScheme.secondaryContainer, modifier = Modifier.fillMaxWidth()) {
        Text(
            "Mode hors ligne : extrait de secours (le site Données Québec est inaccessible).",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSecondaryContainer,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BarreFiltres(
    etat: FilmsUiState,
    onRecherche: (String) -> Unit,
    onGenre: (String?) -> Unit,
    onQuebecois: () -> Unit,
) {
    Column(Modifier.padding(top = 8.dp)) {
        OutlinedTextField(
            value = etat.filtres.recherche,
            onValueChange = onRecherche,
            label = { Text("Rechercher un film") },
            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
            trailingIcon = {
                if (etat.filtres.recherche.isNotEmpty()) {
                    IconButton(onClick = { onRecherche("") }) {
                        Icon(Icons.Filled.Clear, contentDescription = "Effacer la recherche")
                    }
                }
            },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
        )
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                FilterChip(
                    selected = etat.filtres.seulementQuebecois,
                    onClick = onQuebecois,
                    label = { Text("Québécois") }
                )
            }
            item {
                FilterChip(
                    selected = etat.filtres.genre == null,
                    onClick = { onGenre(null) },
                    label = { Text("Tous les genres") }
                )
            }
            items(etat.genres) { genre ->
                FilterChip(
                    selected = etat.filtres.genre == genre,
                    onClick = { onGenre(genre) },
                    label = { Text(genre) }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CarteFilm(film: Film, selectionne: Boolean, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = if (selectionne) {
                MaterialTheme.colorScheme.primaryContainer
            } else {
                MaterialTheme.colorScheme.surfaceVariant
            }
        )
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(film.titreFrancais, style = MaterialTheme.typography.titleMedium)
            if (film.titreOriginal != film.titreFrancais) {
                Text(
                    film.titreOriginal,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(Modifier.height(4.dp))
            Text(
                listOfNotNull(film.annee?.toString(), film.genre).joinToString(" • "),
                style = MaterialTheme.typography.bodyMedium
            )
            if (film.estQuebecois) {
                Text(
                    "Film québécois",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}