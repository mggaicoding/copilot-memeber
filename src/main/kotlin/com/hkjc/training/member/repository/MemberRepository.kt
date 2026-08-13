package com.hkjc.training.member.repository

import com.hkjc.training.member.domain.Member

interface MemberRepository {
    fun findById(memberId: String): Member?

    fun save(member: Member): Member

    fun findAll(): List<Member>
}
