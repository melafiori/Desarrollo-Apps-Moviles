package cl.duoc.gestiondocumentalcmq.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.duoc.gestiondocumentalcmq.model.remote.DocumentoDto
import cl.duoc.gestiondocumentalcmq.model.remote.RetrofitClient
import cl.duoc.gestiondocumentalcmq.model.repository.DocumentoRemoteRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * Estados de la interfaz para la integración con la API remota.
 * Representa los 3 estados solicitados: Cargando, Datos (Éxito) y Error.
 */
sealed interface DocumentosApiUiState {
    object Idle : DocumentosApiUiState
    object Cargando : DocumentosApiUiState
    data class Exito(val documentos: List<DocumentoDto>) : DocumentosApiUiState
    data class Error(val mensaje: String) : DocumentosApiUiState
}

/**
 * ViewModel que conecta la UI con el Repositorio de la API remota utilizando StateFlow.
 * Flujo: Compose → ViewModel → Repository → ApiService → Retrofit → API
 */
class DocumentosApiViewModel(
    private val repository: DocumentoRemoteRepository = DocumentoRemoteRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow<DocumentosApiUiState>(DocumentosApiUiState.Idle)
    val uiState: StateFlow<DocumentosApiUiState> = _uiState.asStateFlow()

    init {
        cargarDocumentosApi()
    }

    /**
     * Carga el listado de documentos desde la API mediante Retrofit GET /documentos.
     * Modifica las variables de estado para transicionar entre Cargando -> Exito / Error.
     */
    fun cargarDocumentosApi(simularError: Boolean = false) {
        viewModelScope.launch {
            _uiState.value = DocumentosApiUiState.Cargando
            RetrofitClient.simularErrorRed = simularError

            try {
                // Pequeño retardo adicional para que la UI refleje el indicador de carga si la respuesta es veloz
                delay(600)
                val listaResultados = repository.obtenerDocumentos()

                if (simularError) {
                    _uiState.value = DocumentosApiUiState.Error(
                        "Error 500: Fallo en la comunicación con la API HTTP remota."
                    )
                } else {
                    _uiState.value = DocumentosApiUiState.Exito(listaResultados)
                }
            } catch (e: Exception) {
                _uiState.value = DocumentosApiUiState.Error(
                    e.localizedMessage ?: "Ocurrió un error inesperado al consultar la API"
                )
            }
        }
    }
}
