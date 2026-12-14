package gg.techinfo.p56.data

import android.content.Context
import com.google.gson.Gson
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.IOException
import kotlin.coroutines.cancellation.CancellationException

// Liste des films obtenus et indicateur du fichier de secour (true si on a dû utiliser le fichier de secours)
data class ResultatFilms(val films: List<Film>, val depuisSecours: Boolean)

interface FilmsRepository {
    suspend fun obtenirFilms(): ResultatFilms
}

// Si URL bloqué au cégep
fun interface FilmsSecours {
    fun charger(): List<Film>
}

// Récupère les données du CSV de données Québec
class NetworkFilmsRepository(
    private val api: FilmsApiService,
    private val secours: FilmsSecours,
) : FilmsRepository {
    override suspend fun obtenirFilms(): ResultatFilms = withContext(Dispatchers.IO) {
        // Essaye de télécharger le fichier CSV
        try {
            val texte = api.telechargerCsv().use { it.string() }

            val films = FilmCsvParser.parser(texte)

            // Réponse vide ou qui n'est pas le CSV attendu
            if (films.isEmpty()) {
                throw IOException("CSV vide ou invalide")
            }

            ResultatFilms(films, depuisSecours = false)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            // Fichier JSON local si erreur de téléchargement
            ResultatFilms(secours.charger(), depuisSecours = true)
        }
    }
}

// Lit assets/films_secours.json
class FilmsSecoursAssets(private val context: Context) : FilmsSecours {
    override fun charger(): List<Film> =
        context.assets.open("films_secours.json").bufferedReader().use {
            lecteur -> Gson().fromJson(lecteur, Array<Film>::class.java).mapIndexed { index, film -> film.copy(id = index) }
        }
}