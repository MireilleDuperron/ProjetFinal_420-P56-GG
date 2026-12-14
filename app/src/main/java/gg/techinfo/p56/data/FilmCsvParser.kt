package gg.techinfo.p56.data

// Lit le CSV de Données Québec
// Retourne une liste VIDE si l'en-tête attendu est absent

object FilmCsvParser {
    fun parser(texte: String): List<Film> {
        val lignes = lireLignes(texte.removePrefix("\uFEFF")) // Espaces vides

        if (lignes.isEmpty()) {
            return emptyList()
        }

        val entete = lignes.first().map { it.trim().lowercase() }

        val iTitre = entete.indexOf("titre_original")

        val iAnnee = entete.indexOf("annee")

        val iGenre = entete.indexOf("genre")

        val iTraduction = entete.indexOf("traduction")

        val iPays = entete.indexOf("country")

        if (iTitre < 0) {
            return emptyList()
        }

        // Ignore 1ere ligne de la liste
        return (lignes.drop(1)
            // Si le titre existe ou n'est pas vide
            .filter { it.getOrNull(iTitre)?.isNotBlank() == true }
            // Transforme la ligne en objet Film
            .mapIndexed { index, c ->
                Film(
                    id = index,
                    titreOriginal = c[iTitre].trim(),
                    annee = c.getOrNull(iAnnee)?.trim()?.toIntOrNull(),
                    genre = c.getOrNull(iGenre)?.trim().orEmpty(),
                    traduction = c.getOrNull(iTraduction)?.trim().orEmpty(),
                    pays = c.getOrNull(iPays)?.trim().orEmpty(),
                )
            })
    }

    // Lit le CSV de Données Québec et retourne une liste de lignes
    internal fun lireLignes(texte: String): List<List<String>> {
        val lignes = mutableListOf<List<String>>()

        var champs = mutableListOf<String>()

        val champ = StringBuilder()

        var entreGuillemets = false

        var i = 0

        while (i < texte.length) {
            val caractere = texte[i]

            if (entreGuillemets) {
                // Enlève 2e ""
                if (caractere == '"' && i + 1 < texte.length && texte[i + 1] == '"') {
                    champ.append('"')
                    i++
                } else if (caractere == '"') { // Fin de la chaîne
                    entreGuillemets = false
                } else { // Ajoute caractère à la chaîne
                    champ.append(caractere)
                }
            } else if (caractere == '"') { // Début de la chaîne
                entreGuillemets = true
            } else if (caractere == ',') { // Fin de champ
                champs.add(champ.toString())
                champ.clear()
            } else if (caractere == '\n' || caractere == '\r') { // Fin de ligne
                if (caractere == '\r' && i + 1 < texte.length && texte[i + 1] == '\n') {
                    i++
                }
                champs.add(champ.toString())
                champ.clear()
                if (champs.any { it.isNotEmpty() }) { // Ignore les lignes vides
                    lignes.add(champs)
                }
                champs = mutableListOf()
            } else { // Ajoute caractère au champ
                champ.append(caractere)
            }
            i++
        }
        champs.add(champ.toString())
        if (champs.any { it.isNotEmpty() }) { // Dernière ligne sans saut de ligne
            lignes.add(champs)
        }
        return lignes
    }
}