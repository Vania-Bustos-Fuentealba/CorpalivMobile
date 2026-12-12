package com.duocuc.corpalivapp.ui.screens // Ubica este archivo dentro del paquete que agrupa su responsabilidad en la aplicación.

import androidx.compose.foundation.layout.* // Contenedores, espacios y modificadores de distribución de Compose.
import androidx.compose.foundation.lazy.LazyColumn // Lista vertical que crea los elementos conforme se necesitan.
import androidx.compose.foundation.lazy.items // Agrega a la lista los elementos de una colección.
import androidx.compose.foundation.shape.RoundedCornerShape // Esquinas redondeadas de la imagen.
import androidx.compose.material3.* // Textos, botones, tarjetas e indicadores de Material 3.
import androidx.compose.runtime.Composable // Marca una función que describe interfaz con Jetpack Compose.
import androidx.compose.runtime.collectAsState // Convierte el flujo del ViewModel en un estado observado por Compose.
import androidx.compose.runtime.getValue // Habilita la lectura delegada con by del estado de Compose.
import androidx.compose.ui.Alignment // Define cómo alinear los elementos dentro de un contenedor.
import androidx.compose.ui.Modifier // Encadena cambios de tamaño, separación y aspecto de la interfaz.
import androidx.compose.ui.draw.clip // Recorta la imagen con una forma.
import androidx.compose.ui.layout.ContentScale // Escala de la imagen dentro de su espacio.
import androidx.compose.ui.platform.LocalUriHandler // Abre enlaces en el navegador del teléfono.
import androidx.compose.ui.semantics.heading // Marca los títulos para los lectores de pantalla (TalkBack).
import androidx.compose.ui.semantics.semantics // Permite agregar información de accesibilidad.
import androidx.compose.ui.text.style.TextAlign // Alineación del texto de los estados vacío y error.
import androidx.compose.ui.unit.dp // Tamaños en unidades independientes de la densidad de pantalla.
import androidx.lifecycle.viewmodel.compose.viewModel // Obtiene un ViewModel asociado a la pantalla.
import coil.compose.AsyncImage // Carga la imagen del artículo desde Internet.
import com.duocuc.corpalivapp.data.model.ArticuloInclusion // Modelo de cada tarjeta.
import com.duocuc.corpalivapp.ui.viewmodel.ArticulosInclusionViewModel // Estado y acciones de la pantalla.

/** API externa: artículos de Wikipedia en español sobre discapacidad visual e inclusión. */
@Composable
fun ArticulosInclusionScreen(
    viewModel: ArticulosInclusionViewModel = viewModel() // Obtiene el ViewModel de la pantalla o permite recibir uno desde fuera.
) {
    val estado by viewModel.uiState.collectAsState() // Observa los cambios para actualizar automáticamente la interfaz.

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text(
            text = "Aprende sobre inclusión",
            style = MaterialTheme.typography.headlineSmall,
            modifier = Modifier.semantics { heading() } // TalkBack lo anuncia como título.
        )
        Text(
            text = "Discapacidad visual, accesibilidad y vinculación social, desde Wikipedia en español.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedButton(
            onClick = { viewModel.cargarArticulos() }, // El ViewModel se encarga de consultar los datos.
            enabled = !estado.cargando // Deshabilitado mientras hay una petición pendiente.
        ) {
            Text("Actualizar artículos")
        }

        Spacer(modifier = Modifier.height(12.dp))

        when {
            estado.cargando -> { // Estado de carga.
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }

            estado.error != null -> { // Estado de error con reintento.
                MensajeCentrado(
                    texto = "No pudimos cargar los artículos.\n${estado.error}",
                    esError = true,
                    textoBoton = "Reintentar",
                    onBoton = { viewModel.cargarArticulos() }
                )
            }

            estado.articulos.isEmpty() -> { // Estado vacío: la consulta salió bien pero no trajo artículos.
                MensajeCentrado(
                    texto = "Por ahora no hay artículos disponibles.",
                    esError = false,
                    textoBoton = "Volver a cargar",
                    onBoton = { viewModel.cargarArticulos() }
                )
            }

            else -> { // Estado con datos.
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    items(estado.articulos, key = { it.id }) { articulo ->
                        TarjetaArticulo(articulo)
                    }
                    item {
                        Text( // Atribución que exige la licencia del contenido de Wikipedia.
                            text = "Contenido de Wikipedia en español, disponible bajo licencia CC BY-SA 4.0.",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(vertical = 8.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TarjetaArticulo(articulo: ArticuloInclusion) {
    val abrirEnlace = LocalUriHandler.current // Abre el artículo en el navegador.
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            if (articulo.imagenUrl != null) {
                AsyncImage(
                    model = articulo.imagenUrl,
                    contentDescription = "Imagen del artículo ${articulo.titulo}",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(160.dp)
                        .clip(RoundedCornerShape(8.dp))
                )
                Spacer(modifier = Modifier.height(10.dp))
            }
            Text(
                text = articulo.titulo,
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.semantics { heading() }
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(text = articulo.resumen, style = MaterialTheme.typography.bodyMedium)
            TextButton(onClick = { abrirEnlace.openUri(articulo.enlace) }) {
                Text("Leer en Wikipedia")
            }
        }
    }
}

@Composable
private fun MensajeCentrado(texto: String, esError: Boolean, textoBoton: String, onBoton: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = texto,
            textAlign = TextAlign.Center,
            color = if (esError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface
        )
        Spacer(modifier = Modifier.height(12.dp))
        Button(onClick = onBoton) { Text(textoBoton) }
    }
}
