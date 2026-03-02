package com.verillete.data.source

import com.verillete.data.model.SerialRange

interface SerialDataSource {
    fun getRanges(denomination: String): List<SerialRange>
}
