package com.hkjc.training.member.domain

import java.math.BigDecimal

/**
 * Earning multiplier is a property of the tier, not a `when` branch scattered across services:
 * adding a tier must not require finding every place that maps tier to rate.
 */
enum class Tier(
    val earnMultiplier: BigDecimal,
) {
    BRONZE(BigDecimal("1.0")),
    SILVER(BigDecimal("1.2")),
    GOLD(BigDecimal("1.5")),
    DIAMOND(BigDecimal("2.0")),
}
