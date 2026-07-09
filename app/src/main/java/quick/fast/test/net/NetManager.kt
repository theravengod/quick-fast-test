package quick.fast.test.net

import io.ktor.client.HttpClient
import io.ktor.client.engine.okhttp.OkHttp
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.serialization.kotlinx.json.json
import org.koin.core.annotation.Single
import okhttp3.OkHttpClient
import kotlin.time.Duration.Companion.seconds

@Single
class NetManager {
    private val okHttpClient = OkHttpClient.Builder()
        .callTimeout(40.seconds)
        .readTimeout(40.seconds)
        .writeTimeout(40.seconds)
        .connectTimeout(20.seconds)
        .followRedirects(true)
        .build()

    val client = HttpClient(OkHttp) {
        engine {
            preconfigured = okHttpClient
        }

        install(ContentNegotiation) {
            json(
                kotlinx.serialization.json.Json {
                    prettyPrint = true
                    isLenient = true
                    ignoreUnknownKeys = true
                }
            )
        }
    }
}