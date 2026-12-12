package com.duocuc.corpalivapp.ui.viewmodel // Ubica este archivo dentro del paquete que agrupa su responsabilidad en la aplicación.

import androidx.lifecycle.ViewModel // Importa ViewModel: conserva la lógica y el estado de una pantalla durante cambios de configuración.
import androidx.lifecycle.viewModelScope // Importa viewModelScope: limita las corrutinas al ciclo de vida del ViewModel.
import com.duocuc.corpalivapp.data.model.ArticuloInclusion // Importa ArticuloInclusion: modelo de cada tarjeta de la pantalla.
import com.duocuc.corpalivapp.data.repository.ArticulosInclusionRepository // Importa el Repository que consulta Wikipedia.
import kotlinx.coroutines.CancellationException // Importa CancellationException: distingue la cancelación de una corrutina de un error de red.
import kotlinx.coroutines.Job // Importa Job: permite saber si una carga sigue ejecutándose.
import kotlinx.coroutines.flow.MutableStateFlow // Importa MutableStateFlow: almacena un estado modificable y observable.
import kotlinx.coroutines.flow.StateFlow // Importa StateFlow: expone el estado observable sin permitir modificarlo desde la pantalla.
import kotlinx.coroutines.flow.asStateFlow // Importa asStateFlow: publica una vista de solo lectura del estado mutable.
import kotlinx.coroutines.launch // Importa launch: inicia una corrutina sin bloquear el hilo que la llama.

data class ArticulosInclusionUiState( // Reúne los datos, la carga y el error que necesita dibujar la pantalla.
    val articulos: List<ArticuloInclusion> = emptyList(), // La lista comienza vacía hasta recibir una respuesta.
    val cargando: Boolean = false, // Indica si debe mostrarse el indicador de carga.
    val error: String? = null // Guarda un mensaje de error; null significa que no hay error.
)

class ArticulosInclusionViewModel( // Coordina la consulta al Repository y actualiza el estado de la pantalla.
    private val repository: ArticulosInclusionRepository = // Recibe el Repository; se puede reemplazar por un mock durante las pruebas.
        ArticulosInclusionRepository() // Construye el Repository real cuando la pantalla crea el ViewModel.
) : ViewModel() {

    private val _uiState = MutableStateFlow(ArticulosInclusionUiState()) // Estado mutable privado.
    private var cargaActual: Job? = null // Conserva la tarea activa para impedir solicitudes superpuestas.

    val uiState: StateFlow<ArticulosInclusionUiState> = _uiState.asStateFlow() // Estado de solo lectura para la pantalla.

    init {
        cargarArticulos() // Inicia automáticamente la primera carga.
    }

    fun cargarArticulos() { // Carga, actualiza o reintenta desde los botones de la pantalla.
        if (cargaActual?.isActive == true) return // Ignora otro clic si todavía hay una petición en curso.
        cargaActual = viewModelScope.launch {
            _uiState.value = ArticulosInclusionUiState(cargando = true) // Limpia datos y errores anteriores y muestra la carga.
            try {
                val articulos = repository.obtenerArticulos() // Espera la respuesta del Repository.
                _uiState.value = ArticulosInclusionUiState(articulos = articulos) // Publica el resultado (puede ser una lista vacía).
            } catch (e: CancellationException) {
                throw e // Propaga la cancelación para respetar el funcionamiento de las corrutinas.
            } catch (e: Exception) {
                _uiState.value = ArticulosInclusionUiState(
                    error = e.message ?: MENSAJE_ERROR // Usa el mensaje recibido o uno predeterminado.
                )
            } finally {
                _uiState.value = _uiState.value.copy(cargando = false) // Asegura que el indicador no quede activo.
            }
        }
    }

    companion object {
        const val MENSAJE_ERROR = "No se pudieron cargar los artículos" // Mensaje cuando la excepción no trae uno.
    }
}
