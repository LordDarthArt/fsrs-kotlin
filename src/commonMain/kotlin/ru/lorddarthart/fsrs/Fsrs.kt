package ru.lorddarthart.fsrs

import kotlin.math.exp
import kotlin.math.pow

/**
 * FSRS-5 (Free Spaced Repetition Scheduler) — a pure, side-effect-free scheduler.
 *
 * Uses the power forgetting curve introduced in FSRS-4.5:
 *
 *     R(t, S) = (1 + FACTOR * t / S) ^ DECAY
 *
 * with DECAY = -0.5 and FACTOR chosen so that R(S, S) = 0.9. In other words,
 * stability S is (by definition) the number of days until retrievability decays
 * to 90%. The scheduler is deliberately free of any I/O, clock, or platform code
 * so the whole thing is trivially unit-testable and identical on every target.
 */
class Fsrs(
    private val w: FsrsParameters = FsrsParameters.Default,
    val desiredRetention: Double = 0.9,
) {

    /** Probability of recall after [elapsedDays] given a card's [stability]. */
    fun retrievability(elapsedDays: Double, stability: Double): Double {
        require(stability > 0.0) { "stability must be > 0, was $stability" }
        return (1.0 + FACTOR * elapsedDays / stability).pow(DECAY)
    }

    /** Days until retrievability falls to [retention] for a card of the given [stability]. */
    fun nextInterval(stability: Double, retention: Double = desiredRetention): Double =
        (stability / FACTOR) * (retention.pow(1.0 / DECAY) - 1.0)

    /**
     * Apply a [rating] to a card. Pass `null` as [current] for the card's very first
     * review; otherwise pass its stored [MemoryState] and the [elapsedDays] since it
     * was last seen. Returns the updated memory state and the next interval in days.
     */
    fun review(current: MemoryState?, rating: Rating, elapsedDays: Double = 0.0): SchedulingResult {
        val memory = if (current == null) {
            initialState(rating)
        } else {
            nextState(current, rating, elapsedDays)
        }
        return SchedulingResult(memory, nextInterval(memory.stability))
    }

    // --- New card -------------------------------------------------------------

    private fun initialState(rating: Rating): MemoryState =
        MemoryState(
            stability = w[rating.value - 1].coerceAtLeast(S_MIN),
            difficulty = initialDifficulty(rating),
        )

    private fun initialDifficulty(rating: Rating): Double =
        clampDifficulty(w[4] - exp(w[5] * (rating.value - 1)) + 1.0)

    // --- Existing card --------------------------------------------------------

    private fun nextState(current: MemoryState, rating: Rating, elapsedDays: Double): MemoryState {
        val r = retrievability(elapsedDays, current.stability)
        val difficulty = nextDifficulty(current.difficulty, rating)
        val stability = if (rating == Rating.Again) {
            forgetStability(current.difficulty, current.stability, r)
        } else {
            recallStability(current.difficulty, current.stability, r, rating)
        }
        return MemoryState(stability.coerceAtLeast(S_MIN), difficulty)
    }

    /** Difficulty update with FSRS-5 linear damping and mean reversion toward the "Easy" baseline. */
    private fun nextDifficulty(difficulty: Double, rating: Rating): Double {
        val deltaD = -w[6] * (rating.value - 3)
        val damped = difficulty + deltaD * (10.0 - difficulty) / 9.0
        val reverted = w[7] * initialDifficulty(Rating.Easy) + (1.0 - w[7]) * damped
        return clampDifficulty(reverted)
    }

    /** Stability growth after a successful recall (Hard/Good/Easy). */
    private fun recallStability(d: Double, s: Double, r: Double, rating: Rating): Double {
        val hardPenalty = if (rating == Rating.Hard) w[15] else 1.0
        val easyBonus = if (rating == Rating.Easy) w[16] else 1.0
        return s * (
            1.0 + exp(w[8]) *
                (11.0 - d) *
                s.pow(-w[9]) *
                (exp(w[10] * (1.0 - r)) - 1.0) *
                hardPenalty *
                easyBonus
            )
    }

    /** Post-lapse stability after a failed recall (Again). */
    private fun forgetStability(d: Double, s: Double, r: Double): Double =
        w[11] *
            d.pow(-w[12]) *
            ((s + 1.0).pow(w[13]) - 1.0) *
            exp(w[14] * (1.0 - r))

    private fun clampDifficulty(d: Double): Double = d.coerceIn(1.0, 10.0)

    companion object {
        /** Power-law decay exponent of the forgetting curve. */
        const val DECAY: Double = -0.5

        /** Chosen so that R(S, S) = 0.9; equals 19/81 ≈ 0.2345679. */
        val FACTOR: Double = 0.9.pow(1.0 / DECAY) - 1.0

        /** Floor to keep stability strictly positive and the curve well-defined. */
        const val S_MIN: Double = 0.01
    }
}

data class SchedulingResult(
    val memory: MemoryState,
    val intervalDays: Double,
)
