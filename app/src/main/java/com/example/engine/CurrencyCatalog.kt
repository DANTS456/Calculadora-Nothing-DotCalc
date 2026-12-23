package com.example.engine

data class CurrencyMeta(
    val code: String,
    val nameEs: String,
    val symbol: String,
    val flag: String
)

object CurrencyCatalog {
    val all: List<CurrencyMeta> = listOf(
        CurrencyMeta("USD", "Dólar estadounidense", "$", "🇺🇸"),
        CurrencyMeta("EUR", "Euro", "€", "🇪🇺"),
        CurrencyMeta("MXN", "Peso mexicano", "$", "🇲🇽"),
        CurrencyMeta("GBP", "Libra esterlina", "£", "🇬🇧"),
        CurrencyMeta("JPY", "Yen japonés", "¥", "🇯🇵"),
        CurrencyMeta("ARS", "Peso argentino", "$", "🇦🇷"),
        CurrencyMeta("COP", "Peso colombiano", "$", "🇨🇴"),
        CurrencyMeta("CLP", "Peso chileno", "$", "🇨🇱"),
        CurrencyMeta("PEN", "Sol peruano", "S/", "🇵🇪"),
        CurrencyMeta("BRL", "Real brasileño", "R$", "🇧🇷"),
        CurrencyMeta("CAD", "Dólar canadiense", "C$", "🇨🇦"),
        CurrencyMeta("CHF", "Franco suizo", "CHF", "🇨🇭"),
        CurrencyMeta("CNY", "Yuan chino", "¥", "🇨🇳"),
        CurrencyMeta("KRW", "Won surcoreano", "₩", "🇰🇷"),
        CurrencyMeta("AUD", "Dólar australiano", "A$", "🇦🇺"),
        CurrencyMeta("NZD", "Dólar neozelandés", "NZ$", "🇳🇿"),
        CurrencyMeta("UYU", "Peso uruguayo", "\$U", "🇺🇾"),
        CurrencyMeta("DOP", "Peso dominicano", "RD$", "🇩🇴"),
        CurrencyMeta("CRC", "Colón costarricense", "₡", "🇨🇷"),
        CurrencyMeta("GTQ", "Quetzal guatemalteco", "Q", "🇬🇹"),
        CurrencyMeta("BOB", "Boliviano", "Bs", "🇧🇴"),
        CurrencyMeta("PYG", "Guaraní paraguayo", "₲", "🇵🇾"),
        CurrencyMeta("INR", "Rupia india", "₹", "🇮🇳"),
        CurrencyMeta("RUB", "Rublo ruso", "₽", "🇷🇺"),
        CurrencyMeta("TRY", "Lira turca", "₺", "🇹🇷"),
        CurrencyMeta("SEK", "Corona sueca", "kr", "🇸🇪"),
        CurrencyMeta("NOK", "Corona noruega", "kr", "🇳🇴"),
        CurrencyMeta("PLN", "Złoty polaco", "zł", "🇵🇱"),
        CurrencyMeta("HKD", "Dólar de Hong Kong", "HK$", "🇭🇰"),
        CurrencyMeta("SGD", "Dólar de Singapur", "S$", "🇸🇬")
    )

    val quickBoardCodes = listOf("USD", "EUR", "MXN", "GBP", "JPY", "BRL", "COP", "ARS")

    private val byCode = all.associateBy { it.code }

    fun get(code: String): CurrencyMeta =
        byCode[code.uppercase()] ?: CurrencyMeta(code.uppercase(), code.uppercase(), code.uppercase(), "🌐")
}
