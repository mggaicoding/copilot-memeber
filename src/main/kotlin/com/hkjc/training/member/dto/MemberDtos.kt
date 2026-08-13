package com.hkjc.training.member.dto

import com.hkjc.training.member.domain.Tier
import jakarta.validation.constraints.DecimalMin
import jakarta.validation.constraints.NotNull
import java.math.BigDecimal

data class MemberResponse(
    val memberId: String,
    val name: String,
    val tier: Tier,
    val pointsBalance: Int,
)

data class EarnPointsRequest(
    @field:NotNull
    @field:DecimalMin("0.01")
    val amount: BigDecimal,
)

data class EarnPointsResponse(
    val memberId: String,
    val pointsEarned: Int,
    val pointsBalance: Int,
)
