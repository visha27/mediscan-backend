package com.mediscan.backend.service

import com.mediscan.backend.dto.AuthResponse
import com.mediscan.backend.dto.LoginRequest
import com.mediscan.backend.dto.RegisterRequest
import com.mediscan.backend.dto.UserDto
import com.mediscan.backend.model.User
import com.mediscan.backend.repository.UserRepository
import com.mediscan.backend.security.JwtService
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.stereotype.Service

@Service
class AuthService(
    private val userRepository: UserRepository,
    private val passwordEncoder: PasswordEncoder,
    private val jwtService: JwtService
) {

    fun register(request: RegisterRequest): AuthResponse {
        val trimmedEmail = request.email.trim().lowercase()

        if (userRepository.existsByEmail(trimmedEmail)) {
            throw IllegalArgumentException("A user with this email address already exists")
        }

        val newUser = User(
            name = request.name.trim(),
            email = trimmedEmail,
            password = passwordEncoder.encode(request.password),
            role = "user"
        )

        val savedUser = userRepository.save(newUser)
        val token = jwtService.generateToken(savedUser.id!!, savedUser.email, savedUser.role)

        return AuthResponse(
            token = token,
            user = UserDto(
                id = savedUser.id,
                name = savedUser.name,
                email = savedUser.email,
                role = savedUser.role
            )
        )
    }

    fun login(request: LoginRequest): AuthResponse {
        val trimmedEmail = request.email.trim().lowercase()

        val user = userRepository.findByEmail(trimmedEmail)
            .orElseThrow { IllegalArgumentException("Invalid email or password") }

        if (!passwordEncoder.matches(request.password, user.password)) {
            throw IllegalArgumentException("Invalid email or password")
        }

        val token = jwtService.generateToken(user.id!!, user.email, user.role)

        return AuthResponse(
            token = token,
            user = UserDto(
                id = user.id,
                name = user.name,
                email = user.email,
                role = user.role
            )
        )
    }

    fun getMe(userId: String): UserDto {
        val user = userRepository.findById(userId)
            .orElseThrow { IllegalArgumentException("User not found") }

        return UserDto(
            id = user.id!!,
            name = user.name,
            email = user.email,
            role = user.role
        )
    }
}
