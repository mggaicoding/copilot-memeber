package com.hkjc.training.member.domain

import java.math.BigDecimal
import java.time.LocalDate

data class Member(
    val id: String,
    val name: String,
    val tier: Tier,
    val pointsBalance: Int,
    val annualSpend: BigDecimal,
    val joinedAt: LocalDate,
)
