package com.hkjc.training.member.exception

class MemberNotFoundException(
    memberId: String,
) : RuntimeException("Member $memberId was not found")

class InsufficientPointsException(
    message: String,
) : RuntimeException(message)
