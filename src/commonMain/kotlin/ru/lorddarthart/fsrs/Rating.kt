package ru.lorddarthart.fsrs

/**
 * The grade a learner assigns after seeing a card, following the FSRS convention.
 * The ordinal [value] is meaningful to the algorithm (it drives every formula).
 */
enum class Rating(val value: Int) {
    Again(1),
    Hard(2),
    Good(3),
    Easy(4);

    companion object {
        fun fromValue(value: Int): Rating =
            entries.firstOrNull { it.value == value }
                ?: throw IllegalArgumentException("Unknown rating value: $value")
    }
}
