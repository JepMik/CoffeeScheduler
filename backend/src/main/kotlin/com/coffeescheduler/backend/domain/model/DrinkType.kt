package com.coffeescheduler.backend.domain.model

/**
 * DOMAIN MODEL - Drink Type Enum
 */
enum class DrinkType {
    COFFEE,
    TEA,
    JUICE,
    SODA,
    WATER;
    
    companion object {
        /**
         * Convert string to DrinkType, case-insensitive
         */
        fun fromString(value: String): DrinkType? {
            return entries.find { it.name.equals(value, ignoreCase = true) }
        }
    }
}
