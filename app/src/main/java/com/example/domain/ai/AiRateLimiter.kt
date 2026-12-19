package com.example.domain.ai

/**
 * Sliding-window client-side request limiter to protect users and backend quotas.
 * Persists epoch-millisecond timestamps in UserPreferences via simple CSV serialization.
 */
class AiRateLimiter(
    private val maxPerMinute: Int = DEFAULT_MAX_PER_MINUTE,
    private val maxPerHour: Int = DEFAULT_MAX_PER_HOUR,
    private val clock: () -> Long = { System.currentTimeMillis() }
) {
    sealed interface Decision {
        data class Allowed(val remainingThisMinute: Int, val remainingThisHour: Int) : Decision
        data class RateLimited(val retryAfterSeconds: Int, val reason: String) : Decision
    }

    private val timestamps = mutableListOf<Long>()

    @Synchronized
    fun hydrate(csv: String?) {
        timestamps.clear()
        val now = clock()
        csv?.split(",")
            ?.mapNotNull { it.trim().toLongOrNull() }
            ?.filter { now - it in 0L..ONE_HOUR_MS }
            ?.sorted()
            ?.let { timestamps.addAll(it) }
    }

    @Synchronized
    fun serialize(): String {
        prune(clock())
        return timestamps.joinToString(",")
    }

    @Synchronized
    fun checkAndRecord(): Decision {
        val now = clock()
        prune(now)

        val recentMinute = timestamps.filter { now - it < ONE_MINUTE_MS }
        if (recentMinute.size >= maxPerMinute) {
            val oldest = recentMinute.minOrNull() ?: now
            val retrySec = (((oldest + ONE_MINUTE_MS) - now) / 1000L).toInt().coerceAtLeast(1)
            return Decision.RateLimited(
                retryAfterSeconds = retrySec,
                reason = "Request limit reached ($maxPerMinute per minute). Please wait ${retrySec}s — offline Bible reading remains available."
            )
        }

        if (timestamps.size >= maxPerHour) {
            val oldest = timestamps.minOrNull() ?: now
            val retrySec = (((oldest + ONE_HOUR_MS) - now) / 1000L).toInt().coerceAtLeast(1)
            val mins = (retrySec + 59) / 60
            return Decision.RateLimited(
                retryAfterSeconds = retrySec,
                reason = "Hourly AI limit reached ($maxPerHour per hour). Try again in ~${mins} min. Offline Scripture study is uninterrupted."
            )
        }

        timestamps.add(now)
        return Decision.Allowed(
            remainingThisMinute = (maxPerMinute - recentMinute.size - 1).coerceAtLeast(0),
            remainingThisHour = (maxPerHour - timestamps.size).coerceAtLeast(0)
        )
    }

    @Synchronized
    fun status(): Decision.Allowed {
        val now = clock()
        prune(now)
        val recentMinute = timestamps.count { now - it < ONE_MINUTE_MS }
        return Decision.Allowed(
            remainingThisMinute = (maxPerMinute - recentMinute).coerceAtLeast(0),
            remainingThisHour = (maxPerHour - timestamps.size).coerceAtLeast(0)
        )
    }

    private fun prune(now: Long) {
        timestamps.removeAll { now - it >= ONE_HOUR_MS || it > now + 5_000L }
    }

    companion object {
        const val DEFAULT_MAX_PER_MINUTE = 12
        const val DEFAULT_MAX_PER_HOUR = 60
        private const val ONE_MINUTE_MS = 60_000L
        private const val ONE_HOUR_MS = 3_600_000L
    }
}
