package ru.lorddarthart.fsrs

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class FsrsTest {

    private val fsrs = Fsrs()
    private val eps = 1e-9

    // --- Forgetting curve -----------------------------------------------------

    @Test
    fun retrievability_is_one_when_no_time_has_passed() {
        assertEquals(1.0, fsrs.retrievability(elapsedDays = 0.0, stability = 10.0), eps)
    }

    @Test
    fun retrievability_equals_target_retention_after_one_stability_of_time() {
        // Stability is *defined* as the number of days for retrievability to fall to 0.9.
        val s = 12.34
        assertEquals(0.9, fsrs.retrievability(elapsedDays = s, stability = s), eps)
    }

    @Test
    fun retrievability_decays_monotonically() {
        val s = 10.0
        val early = fsrs.retrievability(1.0, s)
        val late = fsrs.retrievability(30.0, s)
        assertTrue(late < early, "retrievability should decay: early=$early late=$late")
    }

    // --- Intervals ------------------------------------------------------------

    @Test
    fun next_interval_at_default_retention_equals_stability() {
        val s = 42.0
        assertEquals(s, fsrs.nextInterval(s), eps)
    }

    // --- New cards ------------------------------------------------------------

    @Test
    fun new_card_initial_stability_equals_the_weight_for_its_rating() {
        val w = FsrsParameters.Default
        for (rating in Rating.entries) {
            val result = fsrs.review(current = null, rating = rating)
            assertEquals(
                w[rating.value - 1], result.memory.stability, eps,
                "initial stability for $rating should equal w[${rating.value - 1}]",
            )
        }
    }

    @Test
    fun new_card_stability_increases_with_a_better_rating() {
        val again = fsrs.review(null, Rating.Again).memory.stability
        val hard = fsrs.review(null, Rating.Hard).memory.stability
        val good = fsrs.review(null, Rating.Good).memory.stability
        val easy = fsrs.review(null, Rating.Easy).memory.stability
        assertTrue(
            again < hard && hard < good && good < easy,
            "expected again<hard<good<easy, got $again,$hard,$good,$easy",
        )
    }

    // --- Difficulty invariants ------------------------------------------------

    @Test
    fun difficulty_stays_within_one_to_ten() {
        var state: MemoryState? = null
        val ratings = listOf(Rating.Again, Rating.Again, Rating.Easy, Rating.Easy, Rating.Good, Rating.Again)
        for (r in ratings) {
            state = fsrs.review(state, r, elapsedDays = 5.0).memory
            assertTrue(state.difficulty in 1.0..10.0, "difficulty out of bounds: ${state.difficulty}")
        }
    }

    // --- Review transitions ---------------------------------------------------

    @Test
    fun lapsing_yields_lower_stability_than_recalling() {
        val card = fsrs.review(null, Rating.Good).memory
        val elapsed = 10.0
        val lapsed = fsrs.review(card, Rating.Again, elapsed).memory.stability
        val recalled = fsrs.review(card, Rating.Good, elapsed).memory.stability
        assertTrue(lapsed < recalled, "lapsed=$lapsed recalled=$recalled")
    }

    @Test
    fun a_better_rating_never_shortens_the_next_interval() {
        val card = fsrs.review(null, Rating.Good).memory
        val elapsed = 10.0
        val hard = fsrs.review(card, Rating.Hard, elapsed).intervalDays
        val good = fsrs.review(card, Rating.Good, elapsed).intervalDays
        val easy = fsrs.review(card, Rating.Easy, elapsed).intervalDays
        assertTrue(hard <= good && good <= easy, "hard=$hard good=$good easy=$easy")
    }

    @Test
    fun recalling_a_fresh_card_does_not_shrink_stability() {
        val card = MemoryState(stability = 10.0, difficulty = 5.0)
        val after = fsrs.review(card, Rating.Good, elapsedDays = 1.0).memory.stability
        assertTrue(after >= card.stability, "after=$after before=${card.stability}")
    }
}
