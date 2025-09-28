package org.example.main

open class Libro (
    val titulo : String,
    val autor : String,
    val precioBase : Double,
    val diasPrestamo : Int
) {
    init {
        require(precioBase >= 0.0) { "Precio no puede ser menor a $0. Valor ingresado: $precioBase" }
        require(diasPrestamo >= 0) {"Días de préstamo deben ser mayor a 0 días. Días ingresados: $diasPrestamo"}
    }

    open fun costoFinal(): Double = precioBase

    open fun disponibilidad(): Boolean = true

    open fun mostrarinfo(): String {
        println("----")
        println("Título: $titulo - Autor: $autor || Precio Base : $precioBase | Días de Préstamo: $diasPrestamo")
        return ""
    }

}