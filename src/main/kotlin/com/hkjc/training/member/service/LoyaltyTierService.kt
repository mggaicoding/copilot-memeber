package com.hkjc.training.member.service

import com.hkjc.training.member.domain.Tier
import org.springframework.stereotype.Service
import java.math.BigDecimal

/**
 * Decides which tier a member belongs to at the annual review.
 *
 * Not reachable over HTTP: no controller calls it, and it has no tests. It was written for a
 * batch review that was never built. Treat the thresholds below as the agreed rules and
 * everything else — negative spend, zero tenure, who triggers a review — as undecided.
 */
@Service
class LoyaltyTierService {
    /**
     * Tier thresholds are inclusive lower bounds on the annual spend, with a tenure gate on the
     * top two tiers: a member who spent enough but joined last month is not a Diamond.
     */
    fun evaluateTier(
        annualSpend: BigDecimal,
        activeMonths: Int,
    ): Tier =
        when {
            annualSpend >= DIAMOND_THRESHOLD && activeMonths >= 24 -> Tier.DIAMOND
            annualSpend >= GOLD_THRESHOLD && activeMonths >= 12 -> Tier.GOLD
            annualSpend >= SILVER_THRESHOLD -> Tier.SILVER
            else -> Tier.BRONZE
        }

    /**
     * Average monthly spend, used by the retention report to rank members inside a tier.
     */
    fun averageMonthlySpend(
        annualSpend: BigDecimal,
        activeMonths: Int,
    ): BigDecimal = annualSpend.divide(BigDecimal(activeMonths), 2, java.math.RoundingMode.HALF_UP)

    /**
     * A member keeps the higher of the newly evaluated tier and the current one for one review
     * cycle, so a single quiet year does not cost them their benefits immediately.
     */
    fun applyDowngradeGrace(
        currentTier: Tier,
        evaluatedTier: Tier,
    ): Tier = if (evaluatedTier.ordinal < currentTier.ordinal) currentTier else evaluatedTier

    private companion object {
        private val SILVER_THRESHOLD = BigDecimal("10000")
        private val GOLD_THRESHOLD = BigDecimal("40000")
        private val DIAMOND_THRESHOLD = BigDecimal("100000")
    }
}
