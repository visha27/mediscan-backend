package com.mediscan.backend.dto

import jakarta.validation.constraints.NotBlank

data class AlertCreateRequest(
    @field:NotBlank(message = "Title is required")
    val title: String,

    @field:NotBlank(message = "Message is required")
    val message: String,

    val severity: String = "warning", // "info", "warning", "critical"
    val isActive: Boolean = true
)

data class AlertUpdateRequest(
    val title: String?,
    val message: String?,
    val severity: String?,
    val isActive: Boolean?
)
