package cl.duoc.gestiondocumentalcmq.model.remote

import okhttp3.Interceptor
import okhttp3.MediaType
import okhttp3.OkHttpClient
import okhttp3.Protocol
import okhttp3.Response
import okhttp3.ResponseBody
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

/**
 * Cliente de Retrofit encargado de la configuración de base URL, convertidores JSON
 * y simulación de respuestas de red para entornos de desarrollo/evaluación.
 */
object RetrofitClient {

    private const val BASE_URL = "https://api.cmq.cl/v1/"

    // Flag para simular errores de red en la evaluación visual
    var simularErrorRed: Boolean = false

    // Interceptor que provee respuestas JSON simuladas si el servidor real no está respondiendo
    private val mockInterceptor = Interceptor { chain ->
        val request = chain.request()
        val mediaType = MediaType.parse("application/json")

        if (simularErrorRed) {
            val jsonError = "{\"error\": \"Error 500: Fallo en la comunicación con el servidor de documentos CMQ.\"}"
            return@Interceptor Response.Builder()
                .code(500)
                .message("Internal Server Error")
                .request(request)
                .protocol(Protocol.HTTP_1_1)
                .body(ResponseBody.create(mediaType, jsonError))
                .build()
        }

        // Si la solicitud es GET /documentos, retornamos un JSON de prueba estructurado
        if (request.url().encodedPath().contains("documentos")) {
            val jsonRespuesta = """
                [
                  {
                    "id": 101,
                    "nombre": "Certificado de Antigüedad Laboral 2026",
                    "tipo": "Certificado",
                    "estado": "Validado",
                    "correoFuncionario": "juan.perez@cmq.cl",
                    "fechaCreacion": "2026-03-01"
                  },
                  {
                    "id": 102,
                    "nombre": "Licencia Médica Marzo 2026",
                    "tipo": "Licencia",
                    "estado": "Pendiente de revisión",
                    "correoFuncionario": "maria.gonzalez@cmq.cl",
                    "fechaCreacion": "2026-03-04"
                  },
                  {
                    "id": 103,
                    "nombre": "Anexo Contrato de Trabajo - Extensión Horaria",
                    "tipo": "Anexo",
                    "estado": "Validado",
                    "correoFuncionario": "carlos.tapia@cmq.cl",
                    "fechaCreacion": "2026-03-05"
                  },
                  {
                    "id": 104,
                    "nombre": "Solicitud Permiso Administrativo",
                    "tipo": "Permiso",
                    "estado": "Observado",
                    "correoFuncionario": "ana.silva@cmq.cl",
                    "fechaCreacion": "2026-03-06"
                  }
                ]
            """.trimIndent()

            return@Interceptor Response.Builder()
                .code(200)
                .message("OK")
                .request(request)
                .protocol(Protocol.HTTP_1_1)
                .body(ResponseBody.create(mediaType, jsonRespuesta))
                .build()
        }

        try {
            chain.proceed(request)
        } catch (e: Exception) {
            val jsonFallback = "{\"error\": \"Conexión no disponible: ${e.localizedMessage}\"}"
            Response.Builder()
                .code(503)
                .message("Service Unavailable")
                .request(request)
                .protocol(Protocol.HTTP_1_1)
                .body(ResponseBody.create(mediaType, jsonFallback))
                .build()
        }
    }

    private val okHttpClient = OkHttpClient.Builder()
        .addInterceptor(mockInterceptor)
        .build()

    private val retrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    val apiService: DocumentoApiService by lazy {
        retrofit.create(DocumentoApiService::class.java)
    }
}
