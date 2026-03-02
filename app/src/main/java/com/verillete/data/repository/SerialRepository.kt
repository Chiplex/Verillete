package com.verillete.data.repository

import com.verillete.data.model.SerialRange
import com.verillete.data.source.SerialDataSource

class SerialRepository(
    private val dataSource: SerialDataSource
) {
    fun isInhabilitated(denomination: String, serial: Long): Boolean {
        val ranges = dataSource.getRanges(denomination)
        // Búsqueda optimizada para listas grandes de rangos ordenados.
        return ranges.containsByBinarySearch(serial)
    }

    private fun List<SerialRange>.containsByBinarySearch(serial: Long): Boolean {
        var left = 0
        var right = lastIndex

        // Complejidad O(log n): reduce el espacio de búsqueda a la mitad en cada iteración.
        while (left <= right) {
            val middle = (left + right) ushr 1
            val range = this[middle]

            when {
                serial < range.from -> right = middle - 1
                serial > range.to -> left = middle + 1
                else -> return true
            }
        }
        return false
    }
}
