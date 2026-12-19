package com.example.data

import com.example.data.local.FlashcardEntity
import java.time.LocalDate
import kotlin.math.max
import kotlin.math.roundToInt

/**
 * Kotlin port of FreeLingo's backend SM-2 scheduler (`backend/app/services/flashcard_sm2.py`).
 * Quality ratings: 1 = Again, 3 = Hard, 4 = Good, 5 = Easy.
 */
object Sm2Scheduler {
    fun update(card: FlashcardEntity, quality: Int, today: LocalDate = LocalDate.now()): FlashcardEntity {
        val clampedQuality = quality.coerceIn(0, 5)
        val newRepetitions: Int
        val newInterval: Int

        if (clampedQuality < 3) {
            newRepetitions = 0
            newInterval = 1
        } else {
            newInterval = when (card.repetitions) {
                0 -> 1
                1 -> 6
                else -> (card.intervalDays * card.easeFactor).roundToInt().coerceAtLeast(1)
            }
            newRepetitions = card.repetitions + 1
        }

        val delta = 0.1 - (5 - clampedQuality) * (0.08 + (5 - clampedQuality) * 0.02)
        val newEase = max(1.3, card.easeFactor + delta)
        val nextReviewDay = today.plusDays(newInterval.toLong()).toEpochDay()

        return card.copy(
            repetitions = newRepetitions,
            intervalDays = newInterval,
            easeFactor = newEase,
            nextReviewEpochDay = nextReviewDay
        )
    }

    fun isDue(card: FlashcardEntity, today: LocalDate = LocalDate.now()): Boolean {
        return card.nextReviewEpochDay <= today.toEpochDay()
    }
}
