package com.mediscan.backend.controller

import com.mediscan.backend.dto.ApiResponse
import com.mediscan.backend.dto.AuthResponse
import com.mediscan.backend.dto.LoginRequest
import com.mediscan.backend.dto.RegisterRequest
import com.mediscan.backend.dto.UserDto
import com.mediscan.backend.security.UserPrincipal
import com.mediscan.backend.service.AuthService
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/auth")
class AuthController(
    private val authService: AuthService
) {

    @PostMapping("/register")
    fun register(@Valid @RequestBody request: RegisterRequest): ResponseEntity<ApiResponse<AuthResponse>> {
        val authResponse = authService.register(request)
        return ResponseEntity.status(HttpStatus.CREATED).body(
            ApiResponse(
                success = true,
                message = "Registration successful",
                data = authResponse
            )
        )
    }

    @PostMapping("/login")
    fun login(@Valid @RequestBody request: LoginRequest): ResponseEntity<ApiResponse<AuthResponse>> {
        val authResponse = authService.login(request)
        return ResponseEntity.ok(
            ApiResponse(
                success = true,
                message = "Login successful",
                data = authResponse
            )
        )
    }

    @GetMapping("/me")
    fun getMe(@AuthenticationPrincipal principal: UserPrincipal): ResponseEntity<ApiResponse<UserDto>> {
        val user = authService.getMe(principal.id)
        return ResponseEntity.ok(
            ApiResponse(
                success = true,
                data = user
            )
        )
    }
}
