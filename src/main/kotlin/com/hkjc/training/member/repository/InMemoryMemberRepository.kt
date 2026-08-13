package com.hkjc.training.member.repository

import com.hkjc.training.member.domain.Member
import com.hkjc.training.member.domain.Tier
import org.springframework.stereotype.Repository
import java.math.BigDecimal
import java.time.LocalDate
import java.util.concurrent.ConcurrentHashMap

/**
 * A map, not a database: this service must run on a laptop with no infrastructure. The seed
 * members are fixed so that every exercise starts from the same observable state.
 */
@Repository
class InMemoryMemberRepository : MemberRepository {
    private val members = ConcurrentHashMap<String, Member>()

    init {
        listOf(
            Member(
                id = "M-100",
                name = "Chan Tai Man",
                tier = Tier.GOLD,
                pointsBalance = 2_400,
                annualSpend = BigDecimal("48000"),
                joinedAt = LocalDate.parse("2021-03-14"),
            ),
            Member(
                id = "M-200",
                name = "Wong Siu Ling",
                tier = Tier.SILVER,
                pointsBalance = 860,
                annualSpend = BigDecimal("15600"),
                joinedAt = LocalDate.parse("2023-11-02"),
            ),
            Member(
                id = "M-300",
                name = "Lee Ka Ho",
                tier = Tier.BRONZE,
                pointsBalance = 0,
                annualSpend = BigDecimal("1200"),
                joinedAt = LocalDate.parse("2026-01-20"),
            ),
        ).forEach { members[it.id] = it }
    }

    override fun findById(memberId: String): Member? = members[memberId]

    override fun save(member: Member): Member {
        members[member.id] = member
        return member
    }

    override fun findAll(): List<Member> = members.values.sortedBy { it.id }
}
