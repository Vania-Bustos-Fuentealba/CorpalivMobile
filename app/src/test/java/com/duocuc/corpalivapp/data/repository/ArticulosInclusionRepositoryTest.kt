package com.duocuc.corpalivapp.data.repository // Paquete de las pruebas de la capa de datos.

import com.duocuc.corpalivapp.data.model.WikipediaConsulta // JSON "query" de la respuesta.
import com.duocuc.corpalivapp.data.model.WikipediaMiniatura // Imagen del artículo.
import com.duocuc.corpalivapp.data.model.WikipediaPagina // Página de la respuesta.
import com.duocuc.corpalivapp.data.model.WikipediaRedireccion // Redirección de un título pedido.
import com.duocuc.corpalivapp.data.model.WikipediaRespuesta // Raíz de la respuesta.
import com.duocuc.corpalivapp.data.network.WikipediaApiService // Servicio que se simula.
import com.google.gson.Gson // Convierte un JSON real de ejemplo a las clases del modelo.
import io.mockk.coEvery // Configura respuestas simuladas para funciones suspendidas.
import io.mockk.coVerify // Comprueba cuántas veces se llamó a una función suspendida.
import io.mockk.mockk // Crea un objeto simulado en lugar de la dependencia real.
import kotlinx.coroutines.runBlocking // Ejecuta una función suspendida dentro de assertThrows.
import kotlinx.coroutines.test.runTest // Ejecuta un test de corrutinas con tiempo controlado.
import org.junit.Assert.assertEquals // Compara el valor esperado con el obtenido.
import org.junit.Assert.assertNull // Comprueba que un valor sea nulo.
import org.junit.Assert.assertThrows // Comprueba que el bloque lance la excepción esperada.
import org.junit.Assert.assertTrue // Comprueba que una condición sea verdadera.
import org.junit.Before // Preparación antes de cada prueba.
import org.junit.Test // Marca un método como prueba de JUnit.

/**
 * PRUEBAS DEL REPOSITORY DE LA API EXTERNA (Wikipedia en español).
 * Se usa MockK para simular el servicio sin hacer peticiones reales a Internet.
 */
class ArticulosInclusionRepositoryTest {

    private lateinit var apiService: WikipediaApiService
    private lateinit var repository: ArticulosInclusionRepository
    private val temas = listOf("Braille", "Responsabilidad social empresarial", "Perro guía")

    private fun pagina(id: Int, titulo: String, resumen: String = "Resumen de $titulo") =
        WikipediaPagina(
            pageid = id,
            title = titulo,
            extract = resumen,
            thumbnail = WikipediaMiniatura("https://upload.wikimedia.org/$id.jpg"),
            fullurl = "https://es.wikipedia.org/wiki/$id"
        )

    @Before
    fun configurar() {
        apiService = mockk()
        repository = ArticulosInclusionRepository(apiService = apiService, temas = temas)
    }

    @Test
    fun obtenerArticulos_pideTodosLosTemasEnUnaSolaPeticion() = runTest {
        coEvery { apiService.obtenerArticulos(any()) } returns WikipediaRespuesta(
            WikipediaConsulta(pages = listOf(pagina(1, "Braille")))
        )

        val resultado = repository.obtenerArticulos()

        assertEquals(1, resultado.size)
        assertEquals("Braille", resultado[0].titulo)
        assertEquals("Resumen de Braille", resultado[0].resumen)
        assertEquals("https://upload.wikimedia.org/1.jpg", resultado[0].imagenUrl)
        assertEquals("https://es.wikipedia.org/wiki/1", resultado[0].enlace)
        coVerify(exactly = 1) {
            apiService.obtenerArticulos("Braille|Responsabilidad social empresarial|Perro guía")
        }
    }

    @Test
    fun obtenerArticulos_respetaElOrdenDeLosTemas_inclusoConRedirecciones() = runTest {
        coEvery { apiService.obtenerArticulos(any()) } returns WikipediaRespuesta(
            WikipediaConsulta(
                pages = listOf( // Wikipedia los devuelve desordenados.
                    pagina(3, "Perro guía"),
                    pagina(2, "Responsabilidad social corporativa"),
                    pagina(1, "Braille")
                ),
                redirects = listOf(
                    WikipediaRedireccion("Responsabilidad social empresarial", "Responsabilidad social corporativa")
                )
            )
        )

        val titulos = repository.obtenerArticulos().map { it.titulo }

        assertEquals(listOf("Braille", "Responsabilidad social corporativa", "Perro guía"), titulos)
    }

    @Test
    fun obtenerArticulos_descartaPaginasInexistentesOSinResumen() = runTest {
        coEvery { apiService.obtenerArticulos(any()) } returns WikipediaRespuesta(
            WikipediaConsulta(
                pages = listOf(
                    WikipediaPagina(title = "Perro guía", missing = true), // No existe.
                    pagina(5, "Braille", resumen = "   "), // Sin resumen.
                    WikipediaPagina(pageid = null, title = "Sin id", extract = "x"), // Sin id.
                    pagina(6, "Desconocido") // Título no pedido: queda al final.
                )
            )
        )

        val resultado = repository.obtenerArticulos()

        assertEquals(listOf("Desconocido"), resultado.map { it.titulo })
    }

    @Test
    fun obtenerArticulos_sinImagenNiEnlace_usaValoresPorDefecto() = runTest {
        coEvery { apiService.obtenerArticulos(any()) } returns WikipediaRespuesta(
            WikipediaConsulta(pages = listOf(WikipediaPagina(pageid = 7, title = "Perro guía", extract = "Texto")))
        )

        val articulo = repository.obtenerArticulos().single()

        assertNull(articulo.imagenUrl)
        assertEquals("https://es.wikipedia.org/wiki/Perro_guía", articulo.enlace)
    }

    @Test
    fun obtenerArticulos_respuestaSinQuery_devuelveListaVacia() = runTest {
        coEvery { apiService.obtenerArticulos(any()) } returns WikipediaRespuesta(query = null)

        assertTrue(repository.obtenerArticulos().isEmpty())
    }

    @Test
    fun obtenerArticulos_errorDeConexion_sePropaga() {
        coEvery { apiService.obtenerArticulos(any()) } throws RuntimeException("Error de conexión")

        val error = assertThrows(RuntimeException::class.java) {
            runBlocking { repository.obtenerArticulos() }
        }

        assertEquals("Error de conexión", error.message)
    }

    @Test
    fun convertir_leeElJsonRealDeWikipedia() {
        // Fragmento real de la respuesta (formatversion=2), recortado.
        val json = """
            {"batchcomplete":true,"query":{
              "redirects":[{"from":"Responsabilidad social empresarial","to":"Responsabilidad social corporativa"}],
              "pages":[
                {"ns":0,"title":"Inclusión laboral","missing":true},
                {"pageid":29557,"ns":0,"title":"Braille","extract":"El braille es un sistema de lectura y escritura táctil.",
                 "thumbnail":{"source":"https://upload.wikimedia.org/braille.jpg","width":363,"height":489},
                 "fullurl":"https://es.wikipedia.org/wiki/Braille"},
                {"pageid":252771,"ns":0,"title":"Responsabilidad social corporativa","extract":"La RSC o RSE es un concepto de gestión.",
                 "fullurl":"https://es.wikipedia.org/wiki/Responsabilidad_social_corporativa"}
              ]}}
        """.trimIndent()
        val respuesta = Gson().fromJson(json, WikipediaRespuesta::class.java)

        val resultado = repository.convertir(respuesta)

        assertEquals(listOf(29557, 252771), resultado.map { it.id })
        assertEquals("https://upload.wikimedia.org/braille.jpg", resultado[0].imagenUrl)
        assertNull(resultado[1].imagenUrl)
    }

    @Test
    fun temasPorDefecto_noSuperanElLimiteDeLaApi() {
        val temas = ArticulosInclusionRepository.TEMAS

        assertTrue(temas.size in 1..20) // exlimit=20: la API entrega como máximo 20 resúmenes.
        assertEquals(temas.size, temas.distinct().size) // Sin temas repetidos.
    }
}
