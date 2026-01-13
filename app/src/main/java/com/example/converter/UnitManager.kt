package com.example.converter

class UnitManager {
    companion object {
        const val LENGTH_CAT = "length"
        const val WEIGHT_CAT = "weight"
        const val TEMP_CAT = "temperature"
        const val AREA_CAT = "area"
        const val CURRENCY_CAT = "currency"

        val m = Unit("meters", "Метры", 1.0)
        val km = Unit("kilometers", "Километры", 1000.0)
        val cm = Unit("centimeters", "Сантиметры", 0.01)
        val mm = Unit("millimeters", "Миллиметры", 0.001)
        val in_unit = Unit("inches", "Дюймы", 0.0254)
        val ft = Unit("feet", "Футы", 0.3048)

        val g = Unit("grams", "Граммы", 1.0)
        val kg = Unit("kilograms", "Килограммы", 1000.0)
        val lbs = Unit("pounds", "Фунты", 453.592)
        val oz = Unit("ounces", "Унции", 28.3495)
        val t = Unit("tons", "Тонны", 1000000.0)

        val c = Unit("celsius", "Цельсий", 0.0)
        val f = Unit("fahrenheit", "Фаренгейт", 0.0)
        val k = Unit("kelvin", "Кельвин", 0.0)

        val sqm = Unit("sq_meters", "Кв. метры", 1.0)
        val sqkm = Unit("sq_kilometers", "Кв. километры", 1000000.0)
        val ha = Unit("hectares", "Гектары", 10000.0)
        val ac = Unit("acres", "Акры", 4046.86)
        val sqft = Unit("sq_feet", "Кв. футы", 0.092903)

        val rub = Unit("rubles", "Рубли", 1.0)
        val usd = Unit("dollars", "Доллары", 90.0)
        val eur = Unit("euros", "Евро", 98.0)
        val cny = Unit("yuan", "Юань", 12.5)

        fun getUnitsForCategory(cat: String): List<Unit> {
            return when (cat) {
                LENGTH_CAT -> listOf(m, km, cm, mm, in_unit, ft)
                WEIGHT_CAT -> listOf(g, kg, lbs, oz, t)
                TEMP_CAT -> listOf(c, f, k)
                AREA_CAT -> listOf(sqm, sqkm, ha, ac, sqft)
                CURRENCY_CAT -> listOf(rub, usd, eur, cny)
                else -> emptyList()
            }
        }

        fun getAvailableCategories(): List<UnitCategory> {
            return listOf(
                UnitCategory(LENGTH_CAT, "Длина"),
                UnitCategory(WEIGHT_CAT, "Вес"),
                UnitCategory(TEMP_CAT, "Температура"),
                UnitCategory(AREA_CAT, "Площадь"),
                UnitCategory(CURRENCY_CAT, "Валюта")
            )
        }

        fun convertValue(val1: Double, from: Unit, to: Unit, cat: String): Double {
            return when (cat) {
                TEMP_CAT -> convertTemp(val1, from, to)
                else -> {
                    if (to.conversionFactor == 0.0) {
                        throw IllegalArgumentException("Cannot convert: division by zero")
                    }
                    val baseVal = val1 * from.conversionFactor

                    baseVal / to.conversionFactor
                }
            }
        }

        private fun convertTemp(val1: Double, from: Unit, to: Unit): Double {
            var celsiusVal = when (from.id) {
                "celsius" -> val1
                "fahrenheit" -> (val1 - 32) * 5.0/9.0
                "kelvin" -> val1 - 273.15
                else -> val1
            }

            return when (to.id) {
                "celsius" -> celsiusVal
                "fahrenheit" -> celsiusVal * 9.0/5.0 + 32
                "kelvin" -> celsiusVal + 273.15
                else -> celsiusVal
            }
        }
    }
}