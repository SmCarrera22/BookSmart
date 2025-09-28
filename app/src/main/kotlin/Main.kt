package org.example

import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.runBlocking
import org.example.main.EstadoPrestamo
import org.example.main.GestorPrestamos
import org.example.main.Libro
import org.example.main.TipoUsuario


fun main() = runBlocking {
    println("=== Bienvenido a BookSmart (Simulación consola) ===")
    val catalogo = GestorPrestamos.inicializarCatalogo()

    // Mostrar catálogo
    println("\nCatálogo disponible:")
    catalogo.forEachIndexed { idx, libro ->
        println("${idx + 1}. ${libro.mostrarinfo()}")
    }

    // Entrada: selección de libros (ej: "1,3")
    println("\nIngrese números de libros a solicitar (ej: 1,3). Presione Enter para usar selección por defecto (1 y 3).")
    val inputSelec = readLine()?.trim()
    val indicesSeleccionados: List<Int> = if (inputSelec.isNullOrEmpty()) {
        listOf(0, 2) // selección por defecto (ejemplo)
    } else {
        try {
            inputSelec.split(",")
                .mapNotNull { it.trim().toIntOrNull()?.let { n -> n - 1 } } // convertir a 0-based
                .filter { it in catalogo.indices }
                .distinct()
        } catch (e: Exception) {
            println("Entrada inválida, usando selección por defecto.")
            listOf(0, 2)
        }
    }

    if (indicesSeleccionados.isEmpty()) {
        println("No se seleccionaron libros válidos. Fin.")
        return@runBlocking
    }

    // Para cada libro preguntamos días solicitados (si el usuario pulsa Enter se usa diasPrestamo por defecto)
    val diasPorSelec = mutableMapOf<Int, Int>()
    for (idx in indicesSeleccionados) {
        val libro = catalogo[idx]
        println("\nIngresa días solicitados para '${libro.titulo}' (por defecto ${libro.diasPrestamo}):")
        val inDias = readLine()?.trim()
        val dias = inDias?.toIntOrNull() ?: libro.diasPrestamo
        diasPorSelec[idx] = dias
    }

    // Tipo de usuario
    println("\nIngrese tipo de usuario (estudiante/docente/externo). Enter para 'estudiante' por defecto:")
    val tipoInput = readLine()?.trim()
    val tipoUsuario = if (tipoInput.isNullOrEmpty()) {
        TipoUsuario.ESTUDIANTE
    } else {
        TipoUsuario.fromString(tipoInput) ?: run {
            println("Tipo no reconocido, usando ESTUDIANTE por defecto.")
            TipoUsuario.ESTUDIANTE
        }
    }

    // Días de retraso para cálculo de multa (puede ser 0)
    println("\nIngrese días de retraso para calcular multa (Enter para 0):")
    val diasRetraso = readLine()?.trim()?.toIntOrNull() ?: 0

    // Procesar solicitudes asincrónicamente
    println("\nProcesando solicitudes (simulación asincrónica, ~3s por solicitud)...")
    val deferreds = indicesSeleccionados.map { idx ->
        val libro = catalogo[idx]
        val dias = diasPorSelec[idx] ?: libro.diasPrestamo
        async {
            try {
                val estado = GestorPrestamos.procesarSolicitud(libro, dias)
                Triple(libro, dias, estado)
            } catch (e: Exception) {
                Triple(libro, dias, EstadoPrestamo.Error("Excepción: ${e.message}"))
            }
        }
    }

    val resultados = deferreds.awaitAll()

    // Preparar lista de préstamos válidos
    val prestamosAceptados = mutableListOf<Pair<Libro, Int>>()
    println()
    resultados.forEach { (libro, dias, estado) ->
        when (estado) {
            is EstadoPrestamo.EnPrestamo -> {
                prestamosAceptados.add(libro to dias)
                println("OK: '${libro.titulo}' -> En préstamo (días solicitados: $dias).")
            }
            is EstadoPrestamo.Pendiente -> println("Pendiente: '${libro.titulo}'.")
            is EstadoPrestamo.Devuelto -> println("Info (devuelto): '${libro.titulo}'.")
            is EstadoPrestamo.Error -> println("ERROR al procesar '${libro.titulo}': ${estado.msg}")
        }
    }

    if (prestamosAceptados.isEmpty()) {
        println("\nNo se procesaron préstamos válidos. Fin.")
        return@runBlocking
    }

    // Generar reporte final
    val reporte = GestorPrestamos.generarReportePrestamos(prestamosAceptados, tipoUsuario, diasRetraso)
    println("\n$reporte")

    // Simular devoluciones asincrónicas (opcional)
    println("\nSimulando devoluciones (opcional)...")
    val devoluciones = prestamosAceptados.map { (libro, _) ->
        async {
            val estado = GestorPrestamos.procesarDevolucion(libro)
            libro to estado
        }
    }.awaitAll()

    devoluciones.forEach { (libro, estado) ->
        if (estado is EstadoPrestamo.Devuelto) {
            println("Devolución completada: '${libro.titulo}'")
        } else {
            println("Estado devolución: $estado")
        }
    }

    println("\nGracias por usar BookSmart (simulación).")
}
