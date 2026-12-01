package cl.duoc.gestiondocumentalcmq.model.repository

import cl.duoc.gestiondocumentalcmq.model.remote.DocumentoApiService
import cl.duoc.gestiondocumentalcmq.model.remote.DocumentoDto
import cl.duoc.gestiondocumentalcmq.model.remote.RetrofitClient

/**
 * Repositorio remoto para gestionar la obtención de documentos desde la API mediante Retrofit.
 */
class DocumentoRemoteRepository(
    private val apiService: DocumentoApiService = RetrofitClient.apiService
) {

    /**
     * Realiza la llamada HTTP a través de Retrofit (GET /documentos)
     */
    suspend fun obtenerDocumentos(): List<DocumentoDto> {
        return apiService.obtenerDocumentos()
    }

    /**
     * Realiza la llamada HTTP a través de Retrofit con filtro por correo
     */
    suspend fun obtenerDocumentosPorCorreo(correo: String): List<DocumentoDto> {
        return apiService.obtenerDocumentosPorCorreo(correo)
    }
}
