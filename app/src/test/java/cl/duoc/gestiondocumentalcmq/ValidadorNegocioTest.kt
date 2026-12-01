package cl.duoc.gestiondocumentalcmq

import cl.duoc.gestiondocumentalcmq.utils.ValidadorNegocio
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Pruebas unitarias con JUnit para verificar las funciones y reglas de negocio del proyecto.
 *
 * Cada prueba sigue la estructura:
 * Entrada conocida → Ejecución de la función → Resultado esperado → Comparación mediante Assert.
 */
class ValidadorNegocioTest {

    // =========================================================================
    // PRUEBA 1: Validación de RUT Chileno (Casos Válidos e Inválidos)
    // =========================================================================

    @Test
    fun testValidarRutChileno_casosValidos() {
        // Entrada conocida
        val rutConPuntosYGuion = "12.345.678-5"
        val rutSinFormatoK = "12345670K"
        val rutMinusculaK = "12345670k"

        // Ejecución de la función
        val resultado1 = ValidadorNegocio.validarRutChileno(rutConPuntosYGuion)
        val resultado2 = ValidadorNegocio.validarRutChileno(rutSinFormatoK)
        val resultado3 = ValidadorNegocio.validarRutChileno(rutMinusculaK)

        // Comparación con assert (Resultado esperado: true)
        assertTrue("El RUT 12.345.678-5 debe ser válido", resultado1)
        assertTrue("El RUT 12345670K con K mayúscula debe ser válido", resultado2)
        assertTrue("El RUT 12345670k con k minúscula debe ser válido", resultado3)
    }

    @Test
    fun testValidarRutChileno_casosInvalidos() {
        // Entradas conocidas (Inválidos o casos de borde)
        val rutDVIncorrecto = "12.345.678-0"
        val rutVacio = ""
        val rutTextoInvalido = "ABCDEF-K"

        // Ejecución
        val resDV = ValidadorNegocio.validarRutChileno(rutDVIncorrecto)
        val resVacio = ValidadorNegocio.validarRutChileno(rutVacio)
        val resTexto = ValidadorNegocio.validarRutChileno(rutTextoInvalido)

        // Comparación con assert (Resultado esperado: false)
        assertFalse("Un RUT con dígito verificador incorrecto debe retornar false", resDV)
        assertFalse("Un RUT vacío debe retornar false", resVacio)
        assertFalse("Un texto no numérico debe retornar false", resTexto)
    }

    // =========================================================================
    // PRUEBA 2: Determinación de la Prioridad de Solicitudes (Regla de Negocio)
    // =========================================================================

    @Test
    fun testEvaluarPrioridadSolicitud_casosBordeYReglas() {
        // Caso de borde: días negativos
        val prioridadNegativa = ValidadorNegocio.evaluarPrioridadSolicitud(-1, false)
        assertEquals("Días negativos deben retornar INVÁLIDA", "INVÁLIDA", prioridadNegativa)

        // Caso normal bajo: 0 días y no urgente
        val prioridadBaja = ValidadorNegocio.evaluarPrioridadSolicitud(0, false)
        assertEquals("0 días de espera debe ser BAJA", "BAJA", prioridadBaja)

        // Caso medio: 3 días
        val prioridadMedia = ValidadorNegocio.evaluarPrioridadSolicitud(3, false)
        assertEquals("3 días de espera debe ser MEDIA", "MEDIA", prioridadMedia)

        // Caso alto por días: 5 días
        val prioridadAltaPorDias = ValidadorNegocio.evaluarPrioridadSolicitud(5, false)
        assertEquals("5 o más días de espera debe ser ALTA", "ALTA", prioridadAltaPorDias)

        // Caso alto por flag urgente (independiente de días)
        val prioridadUrgente = ValidadorNegocio.evaluarPrioridadSolicitud(1, true)
        assertEquals("Cualquier solicitud marcada urgente debe ser ALTA", "ALTA", prioridadUrgente)
    }

    // =========================================================================
    // PRUEBA 3: Transformación de Tamaño de Archivo (Exposición de Bug y Corrección)
    // =========================================================================

    /**
     * Esta prueba originalmente identificaba un error en la conversión de bytes:
     * La función anterior realizaba una división entera (1536 / 1024 = 1), generando
     * "1 KB" en lugar de "1.5 KB", perdiendo precisión en la pantalla de documentos.
     *
     * Tras la corrección implementando división con flotantes y formateo con 1 decimal,
     * la prueba comprueba la salida esperada.
     */
    @Test
    fun testFormatearTamanoArchivo_identificaYCorrigeBugCalculoDecimal() {
        // Entrada conocida: 1536 bytes (exactamente 1.5 KB)
        val bytesPrecision = 1536L
        val bytesMegas = 2621440L // 2.5 MB
        val bytesCero = 0L
        val bytesNegativo = -50L

        // Ejecución
        val formatoKB = ValidadorNegocio.formatearTamanoArchivo(bytesPrecision)
        val formatoMB = ValidadorNegocio.formatearTamanoArchivo(bytesMegas)
        val formatoCero = ValidadorNegocio.formatearTamanoArchivo(bytesCero)
        val formatoNegativo = ValidadorNegocio.formatearTamanoArchivo(bytesNegativo)

        // Assert
        assertEquals("1536 bytes debe formatearse con precisión decimal a '1.5 KB'", "1.5 KB", formatoKB)
        assertEquals("2621440 bytes debe formatearse a '2.5 MB'", "2.5 MB", formatoMB)
        assertEquals("0 bytes debe formatearse a '0 B'", "0 B", formatoCero)
        assertEquals("Bytes negativos deben responder de forma segura '0 B'", "0 B", formatoNegativo)
    }

    // =========================================================================
    // PRUEBA 4: Validación de Correo Institucional
    // =========================================================================

    @Test
    fun testValidarCorreoInstitucional_casosValidosEInvalidos() {
        assertTrue("Correo terminado en @cmq.cl debe ser válido", ValidadorNegocio.validarCorreoInstitucional("juan.perez@cmq.cl"))
        assertFalse("Correo personal de otro dominio debe ser inválido", ValidadorNegocio.validarCorreoInstitucional("juan@gmail.com"))
        assertFalse("Correo sin usuario antes de @ debe ser inválido", ValidadorNegocio.validarCorreoInstitucional("@cmq.cl"))
        assertFalse("String vacío debe ser inválido", ValidadorNegocio.validarCorreoInstitucional(""))
    }
}
