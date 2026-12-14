package gg.techinfo.p56.data

import android.content.Context
import gg.techinfo.p56.data.local.AppDatabase
import gg.techinfo.p56.data.local.ProfilRepository
import gg.techinfo.p56.data.local.RoomProfilRepository
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import java.util.concurrent.TimeUnit

// Injection de dépendances manuelle
interface AppContainer {
    val filmsRepository: FilmsRepository
    val profilRepository: ProfilRepository
}

class DefaultAppContainer(private val context: Context) : AppContainer {
    // Délais courts pour vite basculer sur le fichier de secours si l'URL est bloqué au cégep
    private val client = OkHttpClient.Builder()
        .connectTimeout(8, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .build()

    // Retrofit est une bibliothèque Android qui facilite les communications avec des API
    private val retrofit = Retrofit.Builder()
        .baseUrl(FilmsApiService.BASE_URL)
        .client(client)
        .build() // Lit du CSV brut (ResponseBody)

    // Crée le service API
    private val apiService: FilmsApiService by lazy { retrofit.create(FilmsApiService::class.java) }

    // Crée le repository films
    override val filmsRepository: FilmsRepository by lazy {
        NetworkFilmsRepository(apiService, FilmsSecoursAssets(context))
    }

    // Crée le repository profil
    override val profilRepository: ProfilRepository by lazy {
        RoomProfilRepository(AppDatabase.getDatabase(context).profilDao())
    }
}
