package org.example.main

import jdk.javadoc.internal.doclets.formats.html.markup.HtmlStyle

class LibroFisico (
    titulo: String,
    autor: String,
    precioBase: Double,
    diasPrestamo: Int,
    val esReferencia : Boolean
) : Libro(titulo, autor, precioBase, diasPrestamo) {

    override fun mostrarinfo(): String {
        val tipo = if (esReferencia) "Referencia (no se presta)" else "Físico"
        return "Título: $titulo - Autor: $autor || Precio Base: $precioBase | Días de Préstamo: $diasPrestamo"
    }

    override fun disponibilidad(): Boolean = !esReferencia

    override fun costoFinal(): Double = precioBase

}