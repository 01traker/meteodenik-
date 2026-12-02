package cz.utb.meteodenik.data.remote
/*
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory

object Sit {

    private val json = Json {
        ignoreUnknownKeys = true
    }

    val api: MeteoApi = Retrofit.Builder()
        .baseUrl("https://api.open-meteo.com/")
        .addConverterFactory(
            json.asConverterFactory("application/json".toMediaType())
        )
        .build()
        .create(MeteoApi::class.java)
}
*/