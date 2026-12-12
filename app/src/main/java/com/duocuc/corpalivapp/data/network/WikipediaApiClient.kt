package com.duocuc.corpalivapp.data.network // Ubica este archivo dentro del paquete que agrupa su responsabilidad en la aplicación.

import okhttp3.Interceptor // Importa Interceptor: modifica cada petición antes de enviarla.
import okhttp3.OkHttpClient // Importa OkHttpClient: cliente HTTP que usa Retrofit por debajo.
import okhttp3.Response // Importa Response: respuesta HTTP que devuelve el interceptor.
import retrofit2.Retrofit // Importa Retrofit: construye la implementación del servicio HTTP.
import retrofit2.converter.gson.GsonConverterFactory // Importa GsonConverterFactory: convierte las respuestas JSON en objetos Kotlin.
import java.util.concurrent.TimeUnit // Importa TimeUnit: unidades de los tiempos de espera.

/**
 * Wikimedia rechaza (HTTP 403) las peticiones con el User-Agent genérico de OkHttp,
 * por eso cada petición se identifica con el nombre de la app.
 */
class UserAgentInterceptor( // Interceptor separado para poder probarlo en la JVM.
    private val userAgent: String = USER_AGENT // Valor de la cabecera User-Agent.
) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response { // Se ejecuta en cada petición saliente.
        val peticion = chain.request().newBuilder() // Copia la petición original.
            .header("User-Agent", userAgent) // Reemplaza el User-Agent genérico por el de la app.
            .build()
        return chain.proceed(peticion) // Envía la petición modificada.
    }

    companion object {
        const val USER_AGENT = "CorpalivApp/1.0 (Android; proyecto academico DuocUC)" // Identificación de la app ante Wikimedia.
    }
}

/** Cliente separado del backend: nunca envía el token de Corpaliv a la API externa. */
object WikipediaApiClient { // Define un único cliente compartido para la API externa.
    private const val BASE_URL = "https://es.wikipedia.org/" // Dirección base; la barra final es necesaria para resolver las rutas de Retrofit.

    private val clienteHttp: OkHttpClient by lazy { // Cliente propio: sin el interceptor del token JWT.
        OkHttpClient.Builder()
            .connectTimeout(10, TimeUnit.SECONDS) // Máximo de espera para conectar.
            .readTimeout(10, TimeUnit.SECONDS) // Máximo de espera para recibir la respuesta.
            .addInterceptor(UserAgentInterceptor()) // Identifica la app ante Wikimedia.
            .build()
    }

    val api: WikipediaApiService by lazy { // Crea el servicio solamente cuando se utiliza por primera vez.
        Retrofit.Builder() // Empieza la configuración del cliente HTTP.
            .baseUrl(BASE_URL) // Establece la dirección a la que se añadirán los endpoints.
            .client(clienteHttp) // Usa el cliente con User-Agent propio y sin token.
            .addConverterFactory(GsonConverterFactory.create()) // Activa la conversión automática entre JSON y objetos Kotlin.
            .build() // Construye Retrofit con las opciones configuradas.
            .create(WikipediaApiService::class.java) // Genera la implementación HTTP de la interfaz.
    }
}
