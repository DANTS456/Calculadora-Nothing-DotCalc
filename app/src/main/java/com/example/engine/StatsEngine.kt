package com.example.engine

import kotlin.math.abs
import kotlin.math.pow
import kotlin.math.sqrt

data class StatsResult(
    val count: Int,
    val sum: Double,
    val mean: Double,
    val median: Double,
    val modeLabel: String,
    val geometricMean: Double?,
    val harmonicMean: Double?,
    val min: Double,
    val max: Double,
    val range: Double,
    val variancePop: Double,
    val stdDevPop: Double,
    val stdDevSample: Double?,
    val sortedValues: List<Double>
)

object StatsEngine {
    fun compute(values: List<Double>): StatsResult? {
        if (values.isEmpty()) return null
        val sorted = values.sorted()
        val n = sorted.size
        val sum = sorted.sum()
        val mean = sum / n
        val median = if (n % 2 == 1) {
            sorted[n / 2]
        } else {
            (sorted[n / 2 - 1] + sorted[n / 2]) / 2.0
        }

        val freq = sorted.groupingBy { it }.eachCount()
        val maxFreq = freq.values.maxOrNull() ?: 1
        val modeLabel = if (maxFreq <= 1) {
            "Sin moda"
        } else {
            val modes = freq.filterValues { it == maxFreq }.keys.sorted()
            if (modes.size > 3) {
                "${modes.take(3).joinToString(", ") { MathEvaluator.formatNumber(it) }}…"
            } else {
                modes.joinToString(", ") { MathEvaluator.formatNumber(it) }
            }
        }

        val allPositive = sorted.all { it > 0.0 }
        val geometricMean = if (allPositive) {
            kotlin.math.exp(sorted.sumOf { kotlin.math.ln(it) } / n)
        } else null

        val noneZero = sorted.all { abs(it) > 1e-12 }
        val harmonicMean = if (noneZero) {
            val denom = sorted.sumOf { 1.0 / it }
            if (abs(denom) > 1e-12) n / denom else null
        } else null

        val min = sorted.first()
        val max = sorted.last()
        val range = max - min
        val variancePop = sorted.sumOf { (it - mean).pow(2) } / n
        val stdDevPop = sqrt(variancePop)
        val stdDevSample = if (n > 1) sqrt(sorted.sumOf { (it - mean).pow(2) } / (n - 1)) else null

        return StatsResult(
            count = n,
            sum = sum,
            mean = mean,
            median = median,
            modeLabel = modeLabel,
            geometricMean = geometricMean,
            harmonicMean = harmonicMean,
            min = min,
            max = max,
            range = range,
            variancePop = variancePop,
            stdDevPop = stdDevPop,
            stdDevSample = stdDevSample,
            sortedValues = sorted
        )
    }

    fun parseBulkNumbers(raw: String): List<Double> {
        return raw.split(Regex("[,;\\s\\n]+"))
            .mapNotNull { token ->
                token.trim().replace(",", ".").toDoubleOrNull()
            }
            .filter { it.isFinite() }
    }
}
