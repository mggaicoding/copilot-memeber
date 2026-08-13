package com.hkjc.training.member.exception

import jakarta.servlet.http.HttpServletRequest
import org.slf4j.LoggerFactory
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler
import java.time.Instant

/**
 * One place that turns domain failures into the stable error contract. Any new exception that
 * reaches the container instead of this class answers 500 — that is the signal a handler is
 * missing, not that the logic is wrong.
 */
@RestControllerAdvice
class ApiExceptionHandler : ResponseEntityExceptionHandler() {
    @ExceptionHandler(MemberNotFoundException::class)
    fun handleMemberNotFound(
        exception: MemberNotFoundException,
        request: HttpServletRequest,
    ): ResponseEntity<ApiError> =
        errorResponse(
            status = HttpStatus.NOT_FOUND,
            code = "MEMBER_NOT_FOUND",
            message = exception.message ?: "Member was not found",
            request = request,
        )

    @ExceptionHandler(InsufficientPointsException::class)
    fun handleInsufficientPoints(
        exception: InsufficientPointsException,
        request: HttpServletRequest,
    ): ResponseEntity<ApiError> =
        errorResponse(
            status = HttpStatus.BAD_REQUEST,
            code = "INSUFFICIENT_POINTS",
            message = exception.message ?: "Point balance is too low",
            request = request,
        )

    @ExceptionHandler(Exception::class)
    fun handleUnexpected(
        exception: Exception,
        request: HttpServletRequest,
    ): ResponseEntity<ApiError> {
        log.error("request failed path={} reason={}", request.requestURI, exception.toString(), exception)
        return errorResponse(
            status = HttpStatus.INTERNAL_SERVER_ERROR,
            code = "INTERNAL_ERROR",
            // Generic on purpose: exception text leaks internal addresses.
            message = "The request could not be completed",
            request = request,
        )
    }

    private fun errorResponse(
        status: HttpStatus,
        code: String,
        message: String,
        request: HttpServletRequest,
    ): ResponseEntity<ApiError> =
        ResponseEntity.status(status).body(
            ApiError(
                timestamp = Instant.now(),
                status = status.value(),
                code = code,
                message = message,
                path = request.requestURI,
            ),
        )

    private companion object {
        private val log = LoggerFactory.getLogger(ApiExceptionHandler::class.java)
    }
}
