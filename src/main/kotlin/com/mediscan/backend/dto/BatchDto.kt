package com.mediscan.backend.dto

import jakarta.validation.constraints.NotBlank
import java.time.Instant

data class BatchCreateRequest(
    @field:NotBlank(message = "Medicine reference is required")
    val medicine: String,

    @field:NotBlank(message = "Batch number is required")
    val batchNumber: String,

    @field:NotBlank(message = "Verification code is required")
    val verificationCode: String,

    val manufacturingDate: Instant,
    val expiryDate: Instant,
    val status: String? = "active"
)

data class BatchUpdateRequest(
    val medicine: String?,
    val batchNumber: String?,
    val verificationCode: String?,
    val manufacturingDate: Instant?,
    val expiryDate: Instant?,
    val status: String?
)

data class BatchStatusRequest(
    @field:NotBlank(message = "Status is required")
    val status: String // "active", "recalled", "suspicious"
)
