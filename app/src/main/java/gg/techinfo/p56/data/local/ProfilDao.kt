package gg.techinfo.p56.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

// CRUD
@Dao
interface ProfilDao {

    @Insert
    suspend fun inserer(profil: Profil)

    @Update
    suspend fun modifier(profil: Profil)

    @Delete
    suspend fun supprimer(profil: Profil)

    @Query("SELECT * FROM profils ORDER BY nom COLLATE NOCASE ASC")
    fun tousLesProfils(): Flow<List<Profil>>

    @Query("SELECT * FROM profils WHERE id = :id")
    suspend fun trouver(id: Int): Profil?
}