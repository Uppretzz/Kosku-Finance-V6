package com.example.data.repository

sealed interface CelebrationEvent {
    data class WishlistAchieved(
        val goalId: Long,
        val goalName: String,
        val targetAmount: Long,
        val savedAmount: Long,
    ) : CelebrationEvent

    data class BalanceMilestone(
        val milestoneAmount: Long,
        val totalBalance: Long,
    ) : CelebrationEvent
}

object BalanceMilestones {
    val BASE_TIERS: List<Long> = listOf(
        10_000L,
        25_000L,
        50_000L,
        100_000L,
        250_000L,
        500_000L,
        1_000_000L,
        2_500_000L,
        5_000_000L,
        10_000_000L,
        25_000_000L,
        50_000_000L,
        100_000_000L,
        250_000_000L,
        500_000_000L,
    )

    /**
     * Generates all configured milestones up to maxBalance (with dynamic 1B/2.5B/5B/10B... expansion
     * for arbitrarily large balances without requiring code edits).
     */
    fun tiersUpTo(maxBalance: Long): List<Long> {
        if (maxBalance <= 500_000_000L) return BASE_TIERS
        val result = BASE_TIERS.toMutableList()
        var scale = 1_000_000_000L
        val multipliers = longArrayOf(1L, 25L, 50L) // 1x, 2.5x (/10), 5x (/10)
        while (scale <= maxBalance && scale > 0L) {
            for (m in multipliers) {
                val candidate = if (m == 1L) scale else (scale / 10L) * m
                if (candidate > 0L) result.add(candidate)
            }
            if (scale > Long.MAX_VALUE / 10L) break
            scale *= 10L
        }
        return result
    }

    /**
     * Returns newly crossed milestones when moving strictly upward from [previousBalance] to [newBalance],
     * excluding any already present in [alreadyCelebrated].
     */
    fun findNewlyCrossedMilestones(
        previousBalance: Long,
        newBalance: Long,
        alreadyCelebrated: Set<Long>,
    ): List<Long> {
        if (newBalance <= previousBalance) return emptyList()
        return tiersUpTo(newBalance).filter { tier ->
            previousBalance < tier && newBalance >= tier && tier !in alreadyCelebrated
        }
    }
}
