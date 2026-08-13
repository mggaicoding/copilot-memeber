package com.hkjc.training.member.service

import org.springframework.stereotype.Service
import java.time.LocalDate
import java.time.temporal.ChronoUnit

/**
 * Points expire 24 months after they were earned, on the last day of that month.
 *
 * Also unreachable and untested. Note what it takes as input: a single `earnedOn` date. The
 * member record has no such date — it carries one aggregate `pointsBalance` — so nothing can
 * currently call this with a real value. See the new requirement in README.md.
 */
@Service
class PointsExpiryService {
    fun expiryDate(earnedOn: LocalDate): LocalDate =
        earnedOn
            .plusMonths(VALIDITY_MONTHS)
            .withDayOfMonth(earnedOn.plusMonths(VALIDITY_MONTHS).lengthOfMonth())

    fun isExpired(
        earnedOn: LocalDate,
        asOf: LocalDate,
    ): Boolean = asOf.isAfter(expiryDate(earnedOn))

    fun daysUntilExpiry(
        earnedOn: LocalDate,
        asOf: LocalDate,
    ): Long = ChronoUnit.DAYS.between(asOf, expiryDate(earnedOn))

    private companion object {
        private const val VALIDITY_MONTHS = 24L
    }
}
