package com.duocuc.corpalivapp.data.network // Ubica este archivo dentro del paquete que agrupa su responsabilidad en la aplicación.

import com.duocuc.corpalivapp.data.model.WikipediaRespuesta // Importa WikipediaRespuesta: refleja el JSON de la API de MediaWiki.
import retrofit2.http.GET // Importa GET: identifica una petición HTTP de lectura.
import retrofit2.http.Query // Importa Query: agrega un parámetro a la URL de la petición.

/** Endpoint de la API de Wikipedia en español (MediaWiki Action API, sin clave). */
interface WikipediaApiService { // Declara las operaciones que Retrofit implementará para la API externa.

    /**
     * Pide en una sola petición el resumen, la imagen y el enlace de varios artículos.
     * - prop=extracts|pageimages|info: resumen, miniatura y URL del artículo.
     * - exintro + explaintext + exsentences=3: solo las 3 primeras oraciones, en texto plano.
     * - redirects=1: sigue las redirecciones (por ejemplo RSE → Responsabilidad social corporativa).
     */
    @GET(
        "w/api.php?action=query&format=json&formatversion=2&redirects=1" +
            "&prop=extracts%7Cpageimages%7Cinfo&inprop=url" +
            "&exintro=1&explaintext=1&exsentences=3&exlimit=20" +
            "&piprop=thumbnail&pithumbsize=480"
    )
    suspend fun obtenerArticulos(
        @Query("titles") titulos: String // Títulos separados por "|" (máximo 20 por petición).
    ): WikipediaRespuesta // Devuelve la respuesta sin bloquear el hilo mientras espera la red.
}
