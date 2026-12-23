package com.example.engine

import kotlin.math.abs

enum class UnitSystem(val labelEs: String, val badge: String) {
    SI("Sistema Internacional (SI)", "SI"),
    IMPERIAL("Sistema Inglés", "INGLÉS")
}

enum class UnitCategory(val labelEs: String, val shortLabel: String) {
    LENGTH("Longitud", "Longitud"),
    MASS("Masa", "Masa"),
    VOLUME("Volumen", "Volumen"),
    TEMPERATURE("Temperatura", "Temp."),
    AREA("Área", "Área"),
    SPEED("Velocidad", "Veloc."),
    PRESSURE("Presión", "Presión"),
    ENERGY("Energía", "Energía")
}

/**
 * Defines a unit inside a category.
 * For linear units: toBase(x) = x * factorToBase, fromBase(y) = y / factorToBase.
 * Temperature uses explicit non-linear conversion formulas.
 */
data class MeasureUnit(
    val id: String,
    val symbol: String,
    val nameEs: String,
    val system: UnitSystem,
    val category: UnitCategory,
    val factorToBase: Double = 1.0
)

object UnitConverterEngine {

    val allUnits: List<MeasureUnit> = listOf(
        // --- LONGITUD (base: metro) ---
        MeasureUnit("mm", "mm", "Milímetro", UnitSystem.SI, UnitCategory.LENGTH, 0.001),
        MeasureUnit("cm", "cm", "Centímetro", UnitSystem.SI, UnitCategory.LENGTH, 0.01),
        MeasureUnit("m", "m", "Metro", UnitSystem.SI, UnitCategory.LENGTH, 1.0),
        MeasureUnit("km", "km", "Kilómetro", UnitSystem.SI, UnitCategory.LENGTH, 1000.0),
        MeasureUnit("in", "in", "Pulgada", UnitSystem.IMPERIAL, UnitCategory.LENGTH, 0.0254),
        MeasureUnit("ft", "ft", "Pie", UnitSystem.IMPERIAL, UnitCategory.LENGTH, 0.3048),
        MeasureUnit("yd", "yd", "Yarda", UnitSystem.IMPERIAL, UnitCategory.LENGTH, 0.9144),
        MeasureUnit("mi", "mi", "Milla", UnitSystem.IMPERIAL, UnitCategory.LENGTH, 1609.344),
        MeasureUnit("nmi", "nmi", "Milla náutica", UnitSystem.IMPERIAL, UnitCategory.LENGTH, 1852.0),

        // --- MASA (base: kilogramo) ---
        MeasureUnit("mg", "mg", "Miligramo", UnitSystem.SI, UnitCategory.MASS, 1e-6),
        MeasureUnit("g", "g", "Gramo", UnitSystem.SI, UnitCategory.MASS, 0.001),
        MeasureUnit("kg", "kg", "Kilogramo", UnitSystem.SI, UnitCategory.MASS, 1.0),
        MeasureUnit("t", "t", "Tonelada métrica", UnitSystem.SI, UnitCategory.MASS, 1000.0),
        MeasureUnit("oz", "oz", "Onza", UnitSystem.IMPERIAL, UnitCategory.MASS, 0.028349523125),
        MeasureUnit("lb", "lb", "Libra", UnitSystem.IMPERIAL, UnitCategory.MASS, 0.45359237),
        MeasureUnit("st", "st", "Stone", UnitSystem.IMPERIAL, UnitCategory.MASS, 6.35029318),
        MeasureUnit("ton_us", "ton", "Tonelada corta", UnitSystem.IMPERIAL, UnitCategory.MASS, 907.18474),

        // --- VOLUMEN (base: litro) ---
        MeasureUnit("ml", "mL", "Mililitro", UnitSystem.SI, UnitCategory.VOLUME, 0.001),
        MeasureUnit("cl", "cL", "Centilitro", UnitSystem.SI, UnitCategory.VOLUME, 0.01),
        MeasureUnit("l", "L", "Litro", UnitSystem.SI, UnitCategory.VOLUME, 1.0),
        MeasureUnit("m3", "m³", "Metro cúbico", UnitSystem.SI, UnitCategory.VOLUME, 1000.0),
        MeasureUnit("fl_oz", "fl oz", "Onza líquida (US)", UnitSystem.IMPERIAL, UnitCategory.VOLUME, 0.0295735295625),
        MeasureUnit("cup", "cup", "Taza (US)", UnitSystem.IMPERIAL, UnitCategory.VOLUME, 0.2365882365),
        MeasureUnit("pt", "pt", "Pinta (US)", UnitSystem.IMPERIAL, UnitCategory.VOLUME, 0.473176473),
        MeasureUnit("qt", "qt", "Cuarto (US)", UnitSystem.IMPERIAL, UnitCategory.VOLUME, 0.946352946),
        MeasureUnit("gal", "gal", "Galón (US)", UnitSystem.IMPERIAL, UnitCategory.VOLUME, 3.785411784),
        MeasureUnit("gal_uk", "gal UK", "Galón (Imperial)", UnitSystem.IMPERIAL, UnitCategory.VOLUME, 4.54609),

        // --- TEMPERATURA (fórmulas exactas; base lógica: Celsius) ---
        MeasureUnit("c", "°C", "Celsius", UnitSystem.SI, UnitCategory.TEMPERATURE),
        MeasureUnit("k", "K", "Kelvin", UnitSystem.SI, UnitCategory.TEMPERATURE),
        MeasureUnit("f", "°F", "Fahrenheit", UnitSystem.IMPERIAL, UnitCategory.TEMPERATURE),
        MeasureUnit("r", "°R", "Rankine", UnitSystem.IMPERIAL, UnitCategory.TEMPERATURE),

        // --- ÁREA (base: metro cuadrado) ---
        MeasureUnit("cm2", "cm²", "Centímetro cuadrado", UnitSystem.SI, UnitCategory.AREA, 1e-4),
        MeasureUnit("m2", "m²", "Metro cuadrado", UnitSystem.SI, UnitCategory.AREA, 1.0),
        MeasureUnit("ha", "ha", "Hectárea", UnitSystem.SI, UnitCategory.AREA, 10_000.0),
        MeasureUnit("km2", "km²", "Kilómetro cuadrado", UnitSystem.SI, UnitCategory.AREA, 1_000_000.0),
        MeasureUnit("in2", "in²", "Pulgada cuadrada", UnitSystem.IMPERIAL, UnitCategory.AREA, 0.00064516),
        MeasureUnit("ft2", "ft²", "Pie cuadrado", UnitSystem.IMPERIAL, UnitCategory.AREA, 0.09290304),
        MeasureUnit("yd2", "yd²", "Yarda cuadrada", UnitSystem.IMPERIAL, UnitCategory.AREA, 0.83612736),
        MeasureUnit("ac", "ac", "Acre", UnitSystem.IMPERIAL, UnitCategory.AREA, 4046.8564224),
        MeasureUnit("mi2", "mi²", "Milla cuadrada", UnitSystem.IMPERIAL, UnitCategory.AREA, 2_589_988.110336),

        // --- VELOCIDAD (base: m/s) ---
        MeasureUnit("ms", "m/s", "Metro por segundo", UnitSystem.SI, UnitCategory.SPEED, 1.0),
        MeasureUnit("kmh", "km/h", "Kilómetro por hora", UnitSystem.SI, UnitCategory.SPEED, 1.0 / 3.6),
        MeasureUnit("mph", "mph", "Milla por hora", UnitSystem.IMPERIAL, UnitCategory.SPEED, 0.44704),
        MeasureUnit("fts", "ft/s", "Pie por segundo", UnitSystem.IMPERIAL, UnitCategory.SPEED, 0.3048),
        MeasureUnit("kn", "kn", "Nudo", UnitSystem.IMPERIAL, UnitCategory.SPEED, 1852.0 / 3600.0),

        // --- PRESIÓN (base: Pascal) ---
        MeasureUnit("pa", "Pa", "Pascal", UnitSystem.SI, UnitCategory.PRESSURE, 1.0),
        MeasureUnit("kpa", "kPa", "Kilopascal", UnitSystem.SI, UnitCategory.PRESSURE, 1000.0),
        MeasureUnit("bar", "bar", "Bar", UnitSystem.SI, UnitCategory.PRESSURE, 100_000.0),
        MeasureUnit("atm", "atm", "Atmósfera", UnitSystem.SI, UnitCategory.PRESSURE, 101_325.0),
        MeasureUnit("psi", "psi", "Libra/pulgada² (PSI)", UnitSystem.IMPERIAL, UnitCategory.PRESSURE, 6894.757293168),
        MeasureUnit("inhg", "inHg", "Pulgada de mercurio", UnitSystem.IMPERIAL, UnitCategory.PRESSURE, 3386.389),

        // --- ENERGÍA (base: Joule) ---
        MeasureUnit("j", "J", "Julio (Joule)", UnitSystem.SI, UnitCategory.ENERGY, 1.0),
        MeasureUnit("kj", "kJ", "Kilojulio", UnitSystem.SI, UnitCategory.ENERGY, 1000.0),
        MeasureUnit("kwh", "kWh", "Kilovatio-hora", UnitSystem.SI, UnitCategory.ENERGY, 3_600_000.0),
        MeasureUnit("kcal", "kcal", "Kilocaloría", UnitSystem.SI, UnitCategory.ENERGY, 4184.0),
        MeasureUnit("btu", "BTU", "Unidad térmica británica", UnitSystem.IMPERIAL, UnitCategory.ENERGY, 1055.05585262),
        MeasureUnit("ftlb", "ft·lb", "Pie-libra fuerza", UnitSystem.IMPERIAL, UnitCategory.ENERGY, 1.35581794833)
    )

    fun unitsFor(category: UnitCategory): List<MeasureUnit> =
        allUnits.filter { it.category == category }

    fun unitsFor(category: UnitCategory, system: UnitSystem): List<MeasureUnit> =
        allUnits.filter { it.category == category && it.system == system }

    fun defaultPair(category: UnitCategory): Pair<MeasureUnit, MeasureUnit> {
        val (fromId, toId) = when (category) {
            UnitCategory.LENGTH -> "m" to "ft"
            UnitCategory.MASS -> "kg" to "lb"
            UnitCategory.VOLUME -> "l" to "gal"
            UnitCategory.TEMPERATURE -> "c" to "f"
            UnitCategory.AREA -> "m2" to "ft2"
            UnitCategory.SPEED -> "kmh" to "mph"
            UnitCategory.PRESSURE -> "bar" to "psi"
            UnitCategory.ENERGY -> "kj" to "btu"
        }
        return findById(fromId) to findById(toId)
    }

    fun findById(id: String): MeasureUnit =
        allUnits.firstOrNull { it.id == id } ?: allUnits.first()

    fun convert(value: Double, from: MeasureUnit, to: MeasureUnit): Double {
        if (from.category != to.category) return value
        if (from.id == to.id) return value
        return if (from.category == UnitCategory.TEMPERATURE) {
            val celsius = when (from.id) {
                "c" -> value
                "k" -> value - 273.15
                "f" -> (value - 32.0) * (5.0 / 9.0)
                "r" -> (value - 491.67) * (5.0 / 9.0)
                else -> value
            }
            when (to.id) {
                "c" -> celsius
                "k" -> celsius + 273.15
                "f" -> celsius * (9.0 / 5.0) + 32.0
                "r" -> (celsius + 273.15) * (9.0 / 5.0)
                else -> celsius
            }
        } else {
            val inBase = value * from.factorToBase
            inBase / to.factorToBase
        }
    }

    fun formatValue(value: Double): String {
        if (value.isNaN() || value.isInfinite()) return "—"
        val clean = if (abs(value) < 1e-12) 0.0 else value
        return MathEvaluator.formatNumber(clean)
    }
}
