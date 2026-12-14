package gg.techinfo.p56.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

// Gère et crée la BD locale
@Database(entities = [Profil::class], version = 1, exportSchema = false)
@TypeConverters(Convertisseurs::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun profilDao(): ProfilDao

    companion object {
        @Volatile
        private var instance: AppDatabase? = null

        // La base est sauvegardée dans un fichier
        fun getDatabase(context: Context): AppDatabase =
            instance ?: synchronized(this) {
                Room.databaseBuilder(context.applicationContext, AppDatabase::class.java, "cinequebec.db")
                    .fallbackToDestructiveMigration() // pratique en développement si le schéma change
                    .build()
                    .also { instance = it }
            }
    }
}