package gg.techinfo.p56.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverter

enum class Role(val libelle: String) {
    CINEPHILE("Cinéphile"),
    CRITIQUE("Critique"),
    REALISATEUR("Réalisateur"),
    ETUDIANT("Étudiant"),
    ENSEIGNANT("Enseignant")
}

// Room (table profils)
// Photo (image JPEG)
// Rôles (un profil peut avoir plusieurs rôles)
@Entity(tableName = "profils")
data class Profil(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val nom: String,
    val photo: String,
    val roles: Set<Role>,
) {
    val rolesEnTexte: String
        get() = roles.sortedBy { it.ordinal }.joinToString(" • ") { it.libelle }
}

// Stocker types simples
class Convertisseurs {
    @TypeConverter
    fun rolesVersTexte(roles: Set<Role>): String = roles.joinToString(",") { it.name }

    @TypeConverter
    fun texteVersRoles(texte: String): Set<Role> =
        if (texte.isBlank()) {
            emptySet()
        } else {
            texte.split(",").mapNotNull { nom -> Role.values().firstOrNull { it.name == nom } }.toSet()
        }
}