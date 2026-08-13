package com.hkjc.training.member.controller

import com.hkjc.training.member.dto.EarnPointsRequest
import com.hkjc.training.member.dto.EarnPointsResponse
import com.hkjc.training.member.dto.MemberResponse
import com.hkjc.training.member.service.MemberPointsService
import jakarta.validation.Valid
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/v1/members")
class MemberController(
    private val memberPointsService: MemberPointsService,
) {
    /** 200 with the profile, or 404 MEMBER_NOT_FOUND. */
    @GetMapping("/{memberId}")
    fun getMember(
        @PathVariable memberId: String,
    ): ResponseEntity<MemberResponse> = ResponseEntity.ok(memberPointsService.getMember(memberId))

    /** 200 with the points awarded at the member's tier rate; 400 on a non-positive amount. */
    @PostMapping("/{memberId}/points")
    fun earnPoints(
        @PathVariable memberId: String,
        @Valid @RequestBody request: EarnPointsRequest,
    ): ResponseEntity<EarnPointsResponse> =
        ResponseEntity.ok(
            memberPointsService.earnPoints(
                memberId = memberId,
                amount = request.amount,
            ),
        )
}
