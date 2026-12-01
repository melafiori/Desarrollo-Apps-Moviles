package cl.duoc.gestiondocumentalcmq.model.remote

import retrofit2.http.GET
import retrofit2.http.Query

/**
 * Interface de Retrofit que define las operaciones remotas (endpoints)
 */
interface DocumentoApiService {

    /**
     * Endpoint GET /documentos
     * Retorna el listado de documentos remotos en formato JSON mapeados a [DocumentoDto]
     */
    @GET("documentos")
    suspend fun obtenerDocumentos(): List<DocumentoDto>

    /**
     * Endpoint GET /documentos con filtro por funcionario
     */
    @GET("documentos")
    suspend fun obtenerDocumentosPorCorreo(
        @Query("correo") correo: String
    ): List<DocumentoDto>
}
