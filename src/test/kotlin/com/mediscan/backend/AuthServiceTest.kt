package com.mediscan.backend

import com.mediscan.backend.dto.LoginRequest
import com.mediscan.backend.dto.RegisterRequest
import com.mediscan.backend.model.User
import com.mediscan.backend.repository.UserRepository
import com.mediscan.backend.security.JwtService
import com.mediscan.backend.service.AuthService
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.ArgumentMatchers.any
import org.mockito.Mock
import org.mockito.Mockito.`when`
import org.mockito.junit.jupiter.MockitoExtension
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder
import java.util.Optional

@ExtendWith(MockitoExtension::class)
class AuthServiceTest {

    @Mock
    private lateinit var userRepository: UserRepository

    @Mock
    private lateinit var jwtService: JwtService

    private val passwordEncoder = BCryptPasswordEncoder()
    private lateinit var authService: AuthService

    @BeforeEach
    fun setUp() {
        authService = AuthService(userRepository, passwordEncoder, jwtService)
    }

    @Test
    fun `register successfully creates user and returns token`() {
        val request = RegisterRequest("Alice", "alice@example.com", "Password123")

        `when`(userRepository.existsByEmail("alice@example.com")).thenReturn(false)
        `when`(userRepository.save(any(User::class.java))).thenAnswer {
            val u = it.arguments[0] as User
            u.copy(id = "user-123")
        }
        `when`(jwtService.generateToken("user-123", "alice@example.com", "user")).thenReturn("mock-jwt-token")

        val response = authService.register(request)

        assertEquals("mock-jwt-token", response.token)
        assertEquals("Alice", response.user.name)
        assertEquals("alice@example.com", response.user.email)
        assertEquals("user", response.user.role)
    }

    @Test
    fun `register throws error if email already exists`() {
        val request = RegisterRequest("Alice", "alice@example.com", "Password123")
        `when`(userRepository.existsByEmail("alice@example.com")).thenReturn(true)

        val exception = assertThrows(IllegalArgumentException::class.java) {
            authService.register(request)
        }
        assertTrue(exception.message?.contains("already exists") == true)
    }

    @Test
    fun `login fails with invalid password`() {
        val hashedPassword = passwordEncoder.encode("CorrectPassword")
        val user = User(
            id = "user-1",
            name = "Bob",
            email = "bob@example.com",
            password = hashedPassword,
            role = "user"
        )

        `when`(userRepository.findByEmail("bob@example.com")).thenReturn(Optional.of(user))

        val request = LoginRequest("bob@example.com", "WrongPassword")
        assertThrows(IllegalArgumentException::class.java) {
            authService.login(request)
        }
    }
}
