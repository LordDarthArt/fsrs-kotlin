package ru.lorddarthart.fsrs

/**
 * The two latent variables FSRS tracks for every card.
 *
 * @param stability days until retrievability decays to the target retention (0.9 by default).
 * @param difficulty intrinsic hardness on a 1..10 scale (1 = trivial, 10 = very hard).
 */
data class MemoryState(
    val stability: Double,
    val difficulty: Double,
)
