package cl.duoc.gestiondocumentalcmq.model.remote

import com.google.gson.annotations.SerializedName

/**
 * Data class que representa la estructura del JSON recibido desde el endpoint GET /documentos
 */
data class DocumentoDto(
    @SerializedName("id")
    val id: Int,

    @SerializedName("nombre")
    val nombre: String,

    @SerializedName("tipo")
    val tipo: String,

    @SerializedName("estado")
    val estado: String,

    @SerializedName("correoFuncionario")
    val correoFuncionario: String,

    @SerializedName("fechaCreacion")
    val fechaCreacion: String
)
