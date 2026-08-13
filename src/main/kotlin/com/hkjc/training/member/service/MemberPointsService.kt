package com.hkjc.training.member.service

import com.hkjc.training.member.exception.InsufficientPointsException
import com.hkjc.training.member.exception.MemberNotFoundException
import com.hkjc.training.member.domain.Member
import com.hkjc.training.member.dto.EarnPointsResponse
import com.hkjc.training.member.dto.MemberResponse
import com.hkjc.training.member.repository.MemberRepository
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import java.math.BigDecimal
import java.math.RoundingMode

/**
 * Membership point ledger — the only part of this service reachable over HTTP, and the only
 * part with tests. `MemberPointsServiceTest` is the test pattern the rest of the codebase is
 * expected to follow.
 */
@Service
class MemberPointsService(
    private val repository: MemberRepository,
) {
    private val logger = LoggerFactory.getLogger(javaClass)

    fun getMember(memberId: String): MemberResponse {
        val member = requireMember(memberId)
        return MemberResponse(
            memberId = member.id,
            name = member.name,
            tier = member.tier,
            pointsBalance = member.pointsBalance,
        )
    }

    /**
     * Points are the spend times the tier multiplier, truncated down: a partial point is not
     * awarded. Rounding half-up here would hand out a point the member did not earn.
     */
    fun earnPoints(
        memberId: String,
        amount: BigDecimal,
    ): EarnPointsResponse {
        val member = requireMember(memberId)
        val pointsEarned =
            amount
                .multiply(member.tier.earnMultiplier)
                .setScale(0, RoundingMode.DOWN)
                .toInt()

        val updated = repository.save(member.copy(pointsBalance = member.pointsBalance + pointsEarned))

        logger.info(
            "points earned memberId={} tier={} amount={} pointsEarned={} balance={}",
            updated.id,
            updated.tier,
            amount,
            pointsEarned,
            updated.pointsBalance,
        )
        return EarnPointsResponse(
            memberId = updated.id,
            pointsEarned = pointsEarned,
            pointsBalance = updated.pointsBalance,
        )
    }

    fun redeemPoints(
        memberId: String,
        points: Int,
    ): MemberResponse {
        val member = requireMember(memberId)
        if (points <= 0) {
            throw InsufficientPointsException("Redeemed points must be positive")
        }
        if (member.pointsBalance < points) {
            throw InsufficientPointsException(
                "Member $memberId has ${member.pointsBalance} points, cannot redeem $points",
            )
        }

        val updated = repository.save(member.copy(pointsBalance = member.pointsBalance - points))
        return MemberResponse(
            memberId = updated.id,
            name = updated.name,
            tier = updated.tier,
            pointsBalance = updated.pointsBalance,
        )
    }

    private fun requireMember(memberId: String): Member =
        repository.findById(memberId) ?: throw MemberNotFoundException(memberId)
}
