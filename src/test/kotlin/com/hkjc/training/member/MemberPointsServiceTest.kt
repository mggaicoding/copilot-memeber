package com.hkjc.training.member

import com.hkjc.training.member.exception.InsufficientPointsException
import com.hkjc.training.member.exception.MemberNotFoundException
import com.hkjc.training.member.domain.Member
import com.hkjc.training.member.domain.Tier
import com.hkjc.training.member.repository.MemberRepository
import com.hkjc.training.member.service.MemberPointsService
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.mockk.clearAllMocks
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import java.math.BigDecimal
import java.time.LocalDate

/**
 * THE TEST PATTERN FOR THIS REPOSITORY. Four things make the shape worth copying:
 *
 *  1. Kotest [FunSpec], one behaviour per `test(...)`, named as a sentence about behaviour.
 *  2. The service boundary only: MockK for collaborators, no Spring context, no HTTP.
 *  3. Given / When / Then sections, so the arrangement is separable from the assertion.
 *  4. Fixture builders at the bottom, so a test reads as its scenario and not as setup.
 */
class MemberPointsServiceTest :
    FunSpec({
        val repository = mockk<MemberRepository>()
        val service = MemberPointsService(repository)

        // Shared mocks would otherwise leak call counts between tests.
        beforeTest { clearAllMocks() }

        test("unknown member raises the domain exception") {
            // Given
            every { repository.findById("M-404") } returns null

            // When / Then
            shouldThrow<MemberNotFoundException> { service.getMember("M-404") }

            verify(exactly = 1) { repository.findById("M-404") }
        }

        test("earning points applies the tier multiplier and adds to the balance") {
            // Given
            every { repository.findById("M-100") } returns member(tier = Tier.GOLD, pointsBalance = 2_400)
            every { repository.save(any()) } answers { firstArg() }

            // When
            val response = service.earnPoints("M-100", BigDecimal("200"))

            // Then — GOLD earns 1.5x, so 200 spend is 300 points on top of 2400
            response.pointsEarned shouldBe 300
            response.pointsBalance shouldBe 2_700
            verify(exactly = 1) { repository.save(match { it.pointsBalance == 2_700 }) }
        }

        test("a partial point is truncated rather than rounded up") {
            // Given
            every { repository.findById("M-200") } returns member(tier = Tier.SILVER, pointsBalance = 0)
            every { repository.save(any()) } answers { firstArg() }

            // When — SILVER earns 1.2x, so 10.75 spend is 12.9 points
            val response = service.earnPoints("M-200", BigDecimal("10.75"))

            // Then — the member is credited 12, never 13
            response.pointsEarned shouldBe 12
        }

        test("redeeming more points than the balance is rejected") {
            // Given
            every { repository.findById("M-300") } returns member(tier = Tier.BRONZE, pointsBalance = 50)

            // When / Then
            shouldThrow<InsufficientPointsException> { service.redeemPoints("M-300", 51) }

            // The balance must not be touched by a rejected redemption.
            verify(exactly = 0) { repository.save(any()) }
        }

        test("redeeming the exact balance is allowed and leaves zero") {
            // Given
            every { repository.findById("M-300") } returns member(tier = Tier.BRONZE, pointsBalance = 50)
            every { repository.save(any()) } answers { firstArg() }

            // When
            val response = service.redeemPoints("M-300", 50)

            // Then
            response.pointsBalance shouldBe 0
        }

        test("redeeming a non-positive amount is rejected") {
            // Given
            every { repository.findById("M-100") } returns member(tier = Tier.GOLD, pointsBalance = 2_400)

            // When / Then
            shouldThrow<InsufficientPointsException> { service.redeemPoints("M-100", 0) }

            verify(exactly = 0) { repository.save(any()) }
        }
    })

private fun member(
    id: String = "M-100",
    tier: Tier = Tier.GOLD,
    pointsBalance: Int = 0,
) = Member(
    id = id,
    name = "Chan Tai Man",
    tier = tier,
    pointsBalance = pointsBalance,
    annualSpend = BigDecimal("48000"),
    joinedAt = LocalDate.parse("2021-03-14"),
)
