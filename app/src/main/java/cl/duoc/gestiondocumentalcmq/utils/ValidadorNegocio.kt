package cl.duoc.gestiondocumentalcmq.utils

import java.util.Locale

/**
 * Funciones puras de lógica de negocio y validación independientes para pruebas unitarias.
 */
object ValidadorNegocio {

    /**
     * FUNCIÓN 1: Validación de RUT Chileno con algoritmo Módulo 11.
     * Soporta formatos con o sin puntos y guión (ej: "12.345.678-5", "19876543K", "19876543k").
     */
    fun validarRutChileno(rut: String): Boolean {
        if (rut.isBlank()) return false

        // Limpiar puntos y guiones, convertir a mayúsculas
        val rutLimpio = rut.replace(".", "").replace("-", "").trim().uppercase(Locale.ROOT)
        if (rutLimpio.length < 2 || rutLimpio.length > 9) return false

        val cuerpo = rutLimpio.dropLast(1)
        val dvIngresado = rutLimpio.last()

        // Validar que el cuerpo sea puramente numérico
        val cuerpoNumero = cuerpo.toIntOrNull() ?: return false

        // Algoritmo Módulo 11
        var suma = 0
        var multiplicador = 2
        var temp = cuerpoNumero

        while (temp > 0) {
            val digito = temp % 10
            suma += digito * multiplicador
            multiplicador = if (multiplicador == 7) 2 else multiplicador + 1
            temp /= 10
        }

        val resto = suma % 11
        val resultado = 11 - resto

        val dvEsperado = when (resultado) {
            11 -> '0'
            10 -> 'K'
            else -> resultado.toString()[0]
        }

        return dvIngresado == dvEsperado
    }

    /**
     * FUNCIÓN 2: Determinación de la prioridad de una solicitud según regla de negocio.
     * - Días de espera negativos -> "INVÁLIDA" (Caso de borde)
     * - Si esUrgente o diasEspera >= 5 -> "ALTA"
     * - Si diasEspera entre 2 y 4 -> "MEDIA"
     * - Si diasEspera es 0 o 1 -> "BAJA"
     */
    fun evaluarPrioridadSolicitud(diasEspera: Int, esUrgente: Boolean): String {
        if (diasEspera < 0) return "INVÁLIDA"
        if (esUrgente || diasEspera >= 5) return "ALTA"
        if (diasEspera in 2..4) return "MEDIA"
        return "BAJA"
    }

    /**
     * FUNCIÓN 3: Transformación/Formato de tamaño de archivo en bytes a texto legible.
     *
     * [CORREGIDO POSTERIOR AL BUG REPORTADO EN TEST UNITARIO]
     * Error corregido: Anteriormente se realizaba división entera (bytes / 1024), perdiendo
     * decimales precisos (ej: 1536 bytes resultaba en "1 KB" en lugar de "1.5 KB").
     * Además se añadió protección para tamaños negativos o cero.
     */
    fun formatearTamanoArchivo(bytes: Long): String {
        if (bytes <= 0L) return "0 B"
        if (bytes < 1024L) return "$bytes B"
        if (bytes < 1024L * 1024L) {
            val kb = bytes / 1024.0
            return String.format(Locale.US, "%.1f KB", kb)
        }
        val mb = bytes / (1024.0 * 1024.0)
        return String.format(Locale.US, "%.1f MB", mb)
    }

    /**
     * FUNCIÓN 4: Validar correo institucional de la institución (@cmq.cl)
     */
    fun validarCorreoInstitucional(correo: String): Boolean {
        if (correo.isBlank()) return false
        val correoMinuscula = correo.trim().lowercase(Locale.ROOT)
        return correoMinuscula.endsWith("@cmq.cl") && correoMinuscula.indexOf('@') > 0
    }
}
