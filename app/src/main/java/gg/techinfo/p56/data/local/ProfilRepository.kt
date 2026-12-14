package gg.techinfo.p56.data.local

import kotlinx.coroutines.flow.Flow

// Les ViewModels dépendent de cette interface (on peut remplacer par doublure dans les tests)
interface ProfilRepository {
    val profils: Flow<List<Profil>>
    suspend fun trouver(id: Int): Profil?
    suspend fun ajouter(profil: Profil)
    suspend fun modifier(profil: Profil)
    suspend fun supprimer(profil: Profil)
}

class RoomProfilRepository(private val dao: ProfilDao) : ProfilRepository {
    override val profils: Flow<List<Profil>> = dao.tousLesProfils()
    override suspend fun trouver(id: Int): Profil? = dao.trouver(id)
    override suspend fun ajouter(profil: Profil) = dao.inserer(profil)
    override suspend fun modifier(profil: Profil) = dao.modifier(profil)
    override suspend fun supprimer(profil: Profil) = dao.supprimer(profil)
}