package gg.techinfo.p56.data

import java.text.Normalizer

data class Film(
    val id: Int = 0,
    val titreOriginal : String,
    val annee: Int?,
    val genre: String,
    val traduction: String,
    val pays: String
) {
    val titreFrancais: String get() = parties(traduction).firstOrNull() ?: titreOriginal

    val titreAnglais: String? get() = parties(traduction).getOrNull(1)

    val listePays: List<String> get() = parties(pays).map { TRADUCTION_PAYS[it] ?: it }

    val estQuebecois: Boolean get() =parties(pays).any { it.equals("Quebec", true) || it.equals("Québec", true) }

    val texteRecherche: String get() = "$titreOriginal $traduction".normaliser()

    private fun parties(texte: String): List<String> = texte.split(SEPARATEUR).map {it.trim() }.filter { it.isNotEmpty() }

    companion object {
        const val SEPARATEUR = " / "

        private val TRADUCTION_PAYS = mapOf(
            "United States" to "États-Unis", "United Kingdom" to "Royaume-Uni",
            "Germany" to "Allemagne", "Spain" to "Espagne", "Italy" to "Italie",
            "Belgium" to "Belgique", "Japan" to "Japon", "South Korea" to "Corée du Sud",
            "China" to "Chine", "Australia" to "Australie", "Switzerland" to "Suisse",
            "Netherlands" to "Pays-Bas", "Quebec" to "Québec", "Brazil" to "Brésil",
            "Mexico" to "Mexique", "Ireland" to "Irlande", "Denmark" to "Danemark",
            "Poland" to "Pologne", "Sweden" to "Suède", "Norway" to "Norvège"
        )
    }
}

// Pour faciliter les recherches (minuscules, sans accents, apostrophe droite : « L’Étranger » devient « l'etranger »)
fun String.normaliser(): String =
    Normalizer.normalize(this, Normalizer.Form.NFD)
        .replace(Regex("\\p{InCombiningDiacriticalMarks}+"), "")
        .replace('’', '\'')
        .lowercase()

// Filtre choisi par l'utilisateur pour l'affichage des films
data class FiltresFilms(
    val recherche: String = "",
    val genre: String? = null,
    val seulementQuebecois: Boolean = false,
)

fun List<Film>.filtrer(filtres: FiltresFilms): List<Film> {
    val terme = filtres.recherche.trim().normaliser()
    return filter { film ->
        (filtres.genre == null || film.genre == filtres.genre) &&
                (!filtres.seulementQuebecois || film.estQuebecois) &&
                (terme.isEmpty() || film.texteRecherche.contains(terme))
    }
}
