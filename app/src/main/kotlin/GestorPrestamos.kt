package org.example.main

import kotlinx.coroutines.delay

enum class TipoUsuario(val descuentoPorcentaje : Double) {
    ESTUDIANTE(0.10),
    DOCENTE(0.15),
    EXTERNO(0.0);

    companion object {
        fun fromString(valor : String): TipoUsuario? {
            return when (valor.trim().lowercase()) {
                "estudiante" -> ESTUDIANTE
                "docente" -> DOCENTE
                "externo" -> EXTERNO
                else -> null
            }
        }
    }
}

object GestorPrestamos {

    fun inicializarCatalogo(): List<Libro> = listOf(
        LibroFisico("Estructuras de Datos", "Goodrich", 12990.0, 7, false),
        LibroFisico("Diccionario Enciclopédico", "Varios", 15990.0, 0, true),
        LibroDigital("Programación en Kotlin", "JetBrains", 9990.0, 10, true),
        LibroDigital("Algoritmos Básicos", "Cormen", 11990.0, 10, drm = false)
    )

    fun calcularMulta(diasRetraso: Int): Double {
        if (diasRetraso <= 0) return 0.0
        val tarifaPorDia = 1000.0
        return tarifaPorDia * diasRetraso
    }

    fun aplicarDescuento(
        subtotal: Double,
        tipo: TipoUsuario
    ) : Double = subtotal * tipo.descuentoPorcentaje

    suspend fun  procesarSolicitud(
        libro: Libro,
        diasSolicitados: Int
    ) : EstadoPrestamo {
        if(diasSolicitados <= 0) {
            return EstadoPrestamo.Error("Días solicitados inválidos: $diasSolicitados")
        }
        if(!libro.disponibilidad()) {
            return EstadoPrestamo.Error("El libro '${libro.titulo}' no se encuentra disponible por el momento.")
        }

        delay(3000L)
        return EstadoPrestamo.EnPrestamo
    }

    suspend fun procesarDevolucion(libro: Libro): EstadoPrestamo {
        delay(1500L)
        return EstadoPrestamo.Devuelto
    }

    fun generarReportePrestamos(prestamos: List<Pair<Libro, Int>>, tipoUsuario: TipoUsuario, diasRetraso: Int): String {
        val subtotal = prestamos.sumOf { it.first.costoFinal() }
        val descuento = aplicarDescuento(subtotal, tipoUsuario)
        val multa = calcularMulta(diasRetraso)
        val total = subtotal - descuento + multa

        val lineas = prestamos.joinToString("\n") { (libro, dias) ->
            "- ${libro.mostrarinfo()} | Costo final: ${"%.2f".format(libro.costoFinal())} | Días solicitados: $dias"
        }

        return buildString {
            appendLine("REPORTE DE PRÉSTAMOS")
            appendLine("-------------------------------")
            appendLine("Tipo de Usuario: $tipoUsuario")
            appendLine("Libros prestados:")
            appendLine(lineas)
            appendLine()
            appendLine("Subtotal: $subtotal")
            appendLine("Descuento (${(tipoUsuario.descuentoPorcentaje * 100).toInt()}%): -${"%.2f".format(descuento)}")
            appendLine("Multa por retraso: (días: $diasRetraso): +${"%.2f".format(multa)}")
            appendLine()
            appendLine("TOTAL A PAGAR: ${"%.2f".format(total)}")
        }
    }
}