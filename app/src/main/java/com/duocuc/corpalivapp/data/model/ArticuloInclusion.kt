package com.duocuc.corpalivapp.data.model // Ubica este archivo dentro del paquete que agrupa su responsabilidad en la aplicación.

/**
 * API externa: artículos de Wikipedia en español sobre discapacidad visual,
 * accesibilidad e inclusión (pantalla «Aprende sobre inclusión»).
 *
 * Las clases Wikipedia* reflejan el JSON de la API de MediaWiki (formatversion=2).
 * Todos sus campos son nulables porque Gson no aplica los valores por defecto de Kotlin.
 */
data class WikipediaRespuesta( // Raíz del JSON que devuelve GET /w/api.php.
    val query: WikipediaConsulta? = null // Resultado de la consulta; null si la API no devolvió datos.
)

data class WikipediaConsulta( // Contenido del objeto "query" de la respuesta.
    val pages: List<WikipediaPagina>? = null, // Páginas pedidas, en un orden que define Wikipedia.
    val redirects: List<WikipediaRedireccion>? = null // Títulos pedidos que Wikipedia redirigió a otro artículo.
)

data class WikipediaRedireccion( // Indica que un título pedido corresponde a otro artículo.
    val from: String? = null, // Título que pidió la app.
    val to: String? = null // Título real del artículo que devolvió Wikipedia.
)

data class WikipediaPagina( // Una página de la respuesta.
    val pageid: Int? = null, // Identificador del artículo; null cuando la página no existe.
    val title: String? = null, // Título del artículo.
    val extract: String? = null, // Resumen en texto plano (primeras oraciones de la introducción).
    val thumbnail: WikipediaMiniatura? = null, // Imagen principal del artículo, si tiene.
    val fullurl: String? = null, // Enlace al artículo completo en es.wikipedia.org.
    val missing: Boolean? = null // true cuando el artículo pedido no existe.
)

data class WikipediaMiniatura( // Imagen reducida del artículo.
    val source: String? = null // URL de la imagen.
)

/** Modelo que usa la pantalla: un artículo listo para mostrar en una tarjeta. */
data class ArticuloInclusion(
    val id: Int, // Identificador del artículo en Wikipedia (clave estable de la lista).
    val titulo: String, // Título visible de la tarjeta.
    val resumen: String, // Resumen en español del artículo.
    val imagenUrl: String?, // Imagen del artículo; null si no tiene.
    val enlace: String // Enlace para leer el artículo completo.
)
