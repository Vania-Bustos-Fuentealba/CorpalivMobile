package com.duocuc.corpalivapp.data.repository // Ubica este archivo dentro del paquete que agrupa su responsabilidad en la aplicación.

import com.duocuc.corpalivapp.data.model.ArticuloInclusion // Importa ArticuloInclusion: modelo de cada tarjeta de la pantalla.
import com.duocuc.corpalivapp.data.model.WikipediaRespuesta // Importa WikipediaRespuesta: JSON de la API de MediaWiki.
import com.duocuc.corpalivapp.data.network.WikipediaApiClient // Importa WikipediaApiClient: instancia Retrofit de la API externa.
import com.duocuc.corpalivapp.data.network.WikipediaApiService // Importa WikipediaApiService: endpoint de artículos.

/**
 * Consulta en Wikipedia en español los artículos relacionados con la misión de CORPALIV
 * y los convierte en tarjetas listas para la pantalla.
 */
class ArticulosInclusionRepository( // Aísla el acceso a datos para que el ViewModel no dependa directamente de Retrofit.
    private val apiService: WikipediaApiService = // Permite inyectar un servicio simulado en las pruebas.
        WikipediaApiClient.api, // Usa el servicio real cuando no se proporciona uno explícitamente.
    private val temas: List<String> = TEMAS // Títulos de los artículos a mostrar, en el orden de la pantalla.
) {
    suspend fun obtenerArticulos(): List<ArticuloInclusion> { // Expone la consulta a la capa de presentación.
        val respuesta = apiService.obtenerArticulos(temas.joinToString("|")) // Una sola petición para todos los temas.
        return convertir(respuesta) // Los errores de red llegan al ViewModel, que los muestra.
    }

    /** Descarta páginas inexistentes o sin resumen y respeta el orden de [temas]. */
    internal fun convertir(respuesta: WikipediaRespuesta): List<ArticuloInclusion> {
        val consulta = respuesta.query ?: return emptyList() // Sin "query" no hay artículos que mostrar.
        val tituloPedido = consulta.redirects.orEmpty() // Título real → título que pidió la app.
            .mapNotNull { r -> if (r.from != null && r.to != null) r.to to r.from else null }
            .toMap()

        return consulta.pages.orEmpty()
            .filter { it.missing != true } // Quita los artículos que no existen.
            .mapNotNull { pagina ->
                val id = pagina.pageid ?: return@mapNotNull null // Sin id no hay artículo real.
                val titulo = pagina.title?.trim().orEmpty()
                val resumen = pagina.extract?.trim().orEmpty()
                if (titulo.isEmpty() || resumen.isEmpty()) return@mapNotNull null // Una tarjeta vacía no aporta.
                ArticuloInclusion(
                    id = id,
                    titulo = titulo,
                    resumen = resumen,
                    imagenUrl = pagina.thumbnail?.source,
                    enlace = pagina.fullurl ?: "https://es.wikipedia.org/wiki/${titulo.replace(' ', '_')}"
                )
            }
            .sortedBy { articulo -> // Wikipedia devuelve las páginas en otro orden: se restaura el de la lista.
                val indice = temas.indexOf(tituloPedido[articulo.titulo] ?: articulo.titulo)
                if (indice >= 0) indice else Int.MAX_VALUE // Un título desconocido queda al final.
            }
    }

    companion object {
        /** Temas elegidos por su relación con CORPALIV, la Escuela Jan Van Dijk y Alba Lab. */
        val TEMAS = listOf(
            "Discapacidad visual",
            "Baja visión",
            "Braille",
            "Louis Braille",
            "Bastón blanco",
            "Perro guía",
            "Tiflotecnología",
            "Lector de pantalla",
            "Accesibilidad web",
            "Educación especial",
            "Responsabilidad social empresarial",
            "Voluntariado"
        )
    }
}
