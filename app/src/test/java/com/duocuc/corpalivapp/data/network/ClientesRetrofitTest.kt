package com.duocuc.corpalivapp.data.network // Paquete de las pruebas de la capa de red.

import io.mockk.every // Configura respuestas simuladas.
import io.mockk.mockk // Crea la cadena simulada de OkHttp.
import io.mockk.slot // Captura la petición que sale del interceptor.
import okhttp3.Interceptor // Interfaz del interceptor que se prueba.
import okhttp3.Protocol // Protocolo de la respuesta simulada.
import okhttp3.Request // Petición HTTP.
import okhttp3.Response // Respuesta HTTP simulada.
import org.junit.Assert.assertEquals // Compara el valor esperado con el obtenido.
import org.junit.Assert.assertNull // Comprueba que un valor sea nulo.
import org.junit.Assert.assertNotNull // Comprueba que el servicio se haya creado.
import org.junit.Assert.assertSame // Comprueba que se reutiliza la misma instancia.
import org.junit.Test // Marca cada método como prueba de JUnit.

/**
 * Clientes Retrofit: los servicios se crean en el primer uso (by lazy) y se reutilizan.
 * Crear el servicio no abre conexiones, por eso se prueba en la JVM sin servidor.
 */
class ClientesRetrofitTest {

    @Test
    fun servicioDeOportunidades_seCreaUnaSolaVez() {
        val servicio = RetrofitClient.apiService // Primer uso: Retrofit implementa ApiService.

        assertNotNull(servicio)
        assertSame(servicio, RetrofitClient.apiService) // El segundo uso entrega la misma instancia.
    }

    @Test
    fun serviciosDeAuthYAportes_seCreanConElMismoCliente() {
        assertNotNull(RetrofitClient.authApi) // auth-service (puerto 8083).
        assertNotNull(RetrofitClient.aportesApi) // aportes-service (puerto 8082).
    }

    @Test
    fun apiExterna_seCreaSeparadaDelBackend() {
        val servicio = WikipediaApiClient.api // Wikipedia en español, sin el token de Corpaliv.

        assertNotNull(servicio)
        assertSame(servicio, WikipediaApiClient.api)
    }

    @Test
    fun userAgentInterceptor_identificaLaAppAnteWikimedia() {
        val cadena = mockk<Interceptor.Chain>()
        val peticionEnviada = slot<Request>()
        every { cadena.request() } returns Request.Builder()
            .url("https://es.wikipedia.org/w/api.php")
            .header("User-Agent", "okhttp/4.12.0") // Wikimedia responde 403 a este valor.
            .build()
        every { cadena.proceed(capture(peticionEnviada)) } answers {
            Response.Builder().request(peticionEnviada.captured).protocol(Protocol.HTTP_1_1)
                .code(200).message("OK").build()
        }

        UserAgentInterceptor().intercept(cadena)

        assertEquals(UserAgentInterceptor.USER_AGENT, peticionEnviada.captured.header("User-Agent"))
        assertNull(peticionEnviada.captured.header("Authorization")) // Nunca envía el token JWT.
    }
}
