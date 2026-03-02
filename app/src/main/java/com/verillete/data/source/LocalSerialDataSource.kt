package com.verillete.data.source

import com.verillete.data.model.SerialRange

class LocalSerialDataSource : SerialDataSource {

    private val localRanges: Map<String, List<SerialRange>> = mapOf(
        "10" to listOf(
            SerialRange(67250001L, 67700000L),
            SerialRange(69050001L, 69500000L),
            SerialRange(69500001L, 69950000L),
            SerialRange(69950001L, 70400000L),
            SerialRange(70400001L, 70850000L),
            SerialRange(70850001L, 71300000L),
            SerialRange(76310012L, 85139995L),
            SerialRange(86400001L, 86850000L),
            SerialRange(90900001L, 91350000L),
            SerialRange(91800001L, 92250000L)
        ),
        "20" to listOf(
            SerialRange(87280145L, 91646549L),
            SerialRange(96650001L, 97100000L),
            SerialRange(99800001L, 100250000L),
            SerialRange(100250001L, 100700000L),
            SerialRange(109250001L, 109700000L),
            SerialRange(110600001L, 111050000L),
            SerialRange(111050001L, 111500000L),
            SerialRange(111950001L, 112400000L),
            SerialRange(112400001L, 112850000L),
            SerialRange(112850001L, 113300000L),
            SerialRange(114200001L, 114650000L),
            SerialRange(114650001L, 115100000L),
            SerialRange(115100001L, 115550000L),
            SerialRange(118700001L, 119150000L),
            SerialRange(119150001L, 119600000L),
            SerialRange(120500001L, 120950000L)
        ),
        "50" to listOf(
            SerialRange(77100001L, 77550000L),
            SerialRange(78000001L, 78450000L),
            SerialRange(78900001L, 96350000L),
            SerialRange(96350001L, 96800000L),
            SerialRange(96800001L, 97250000L),
            SerialRange(98150001L, 98600000L),
            SerialRange(104900001L, 105350000L),
            SerialRange(105350001L, 105800000L),
            SerialRange(106700001L, 107150000L),
            SerialRange(107600001L, 108050000L),
            SerialRange(108050001L, 108500000L),
            SerialRange(109400001L, 109850000L)
        )
    )

    override fun getRanges(denomination: String): List<SerialRange> {
        // TODO: extender soporte de series por prefijo (A, B, C...) por denominación.
        return localRanges[denomination].orEmpty().sortedBy { it.from }
    }
}
