package com.example.data.model

enum class AppDestination(val routeKey: String, val labelEs: String, val shortLabel: String) {
    CALCULATOR("calc", "Calculadora", "Calc"),
    DIVISAS("divisas", "Divisas", "Divisas"),
    PROPINAS("propinas", "Propinas", "Propina"),
    DESCUENTOS("descuentos", "Descuentos", "Desc."),
    MEDIAS("medias", "Medias", "Medias"),
    IMC("imc", "IMC", "IMC"),
    UNIDADES("unidades", "Medidas", "Medidas");

    companion object {
        fun fromKey(key: String?): AppDestination =
            entries.find { it.routeKey.equals(key, ignoreCase = true) } ?: CALCULATOR
    }
}

enum class CalculatorTool(
    val destination: AppDestination,
    val titleEs: String,
    val shortTitle: String,
    val descriptionEs: String
) {
    DIVISAS(
        destination = AppDestination.DIVISAS,
        titleEs = "Divisas",
        shortTitle = "Divisas",
        descriptionEs = "Conversor automático con tasas en vivo"
    ),
    PROPINAS(
        destination = AppDestination.PROPINAS,
        titleEs = "Propinas",
        shortTitle = "Propina",
        descriptionEs = "Divide cuenta, porcentaje y persona"
    ),
    DESCUENTOS(
        destination = AppDestination.DESCUENTOS,
        titleEs = "Descuentos",
        shortTitle = "Desc.",
        descriptionEs = "Rebajas dobles, ahorro e IVA"
    ),
    MEDIAS(
        destination = AppDestination.MEDIAS,
        titleEs = "Medias",
        shortTitle = "Medias",
        descriptionEs = "Media, mediana, moda y desviación"
    ),
    IMC(
        destination = AppDestination.IMC,
        titleEs = "IMC",
        shortTitle = "IMC",
        descriptionEs = "Índice de masa corporal y rango ideal"
    ),
    UNIDADES(
        destination = AppDestination.UNIDADES,
        titleEs = "Medidas",
        shortTitle = "Medidas",
        descriptionEs = "Conversor SI e Inglés por categoría"
    );

    companion object {
        fun fromNameOrNull(name: String?): CalculatorTool? {
            if (name.isNullOrBlank()) return null
            return entries.find { it.name.equals(name, ignoreCase = true) }
        }
    }
}

enum class HistoryCategory(val code: String, val labelEs: String) {
    ALL("ALL", "Todo"),
    CALC("CALC", "Estándar"),
    SCI("SCI", "Científica");

    companion object {
        fun labelFor(code: String): String = entries.find { it.code == code }?.labelEs ?: code
    }
}
