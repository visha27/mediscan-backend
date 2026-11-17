package com.mediscan.backend.controller

import com.mediscan.backend.dto.ApiResponse
import com.mediscan.backend.dto.VerifyRequest
import com.mediscan.backend.dto.VerifyResponse
import com.mediscan.backend.security.UserPrincipal
import com.mediscan.backend.service.VerificationService
import jakarta.servlet.http.HttpServletRequest
import jakarta.validation.Valid
import org.springframework.http.ResponseEntity
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/verify")
class VerificationController(
    private val verificationService: VerificationService
) {

    @PostMapping
    fun verify(
        @Valid @RequestBody request: VerifyRequest,
        @AuthenticationPrincipal principal: UserPrincipal?,
        servletRequest: HttpServletRequest
    ): ResponseEntity<ApiResponse<VerifyResponse>> {
        val deviceInfo = servletRequest.getHeader("User-Agent")
        val userId = principal?.id ?: "guest_consumer"
        val result = verificationService.verify(request.code, userId, deviceInfo)
        return ResponseEntity.ok(
            ApiResponse(
                success = true,
                message = result.message,
                data = result
            )
        )
    }
}
