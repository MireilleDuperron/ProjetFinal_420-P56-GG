package gg.techinfo.p56.data

import okhttp3.ResponseBody
import retrofit2.http.GET

// Appel d'un API avec Retrofit
// Fichier CSV de données Québec : https://www.donneesquebec.ca/recherche/dataset/longs-metrages-sortis-au-quebec

interface FilmsApiService {
    @GET("longs-metrages-sortis-au-quebec-en-2026.csv")
    suspend fun telechargerCsv(): ResponseBody

    companion object {
        const val BASE_URL = "https://www.donneesquebec.ca/recherche/dataset/e535fac3-17e7-42f2-855f-a4c8e581b7e0/resource/e8079fca-c4ec-40b3-b468-e6cb0c4bcc70/download/"
    }
}