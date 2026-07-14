package ru.lorddarthart.fsrs

/**
 * The tunable weights of the FSRS-5 scheduler. FSRS-5 uses 19 weights (w0..w18);
 * they can later be re-optimised per user from their own review history.
 */
class FsrsParameters(val weights: DoubleArray) {

    init {
        require(weights.size >= REQUIRED_WEIGHTS) {
            "FSRS-5 requires at least $REQUIRED_WEIGHTS weights, got ${weights.size}"
        }
    }

    operator fun get(index: Int): Double = weights[index]

    companion object {
        const val REQUIRED_WEIGHTS = 19

        /** Community-optimised FSRS-5 defaults (matches py-fsrs / Anki). */
        val Default = FsrsParameters(
            doubleArrayOf(
                0.40255, 1.18385, 3.173, 15.69105, 7.1949, 0.5345, 1.4604, 0.0046,
                1.54575, 0.1192, 1.01925, 1.9395, 0.11, 0.29605, 2.2698, 0.2315,
                2.9898, 0.51655, 0.6621,
            ),
        )
    }
}
