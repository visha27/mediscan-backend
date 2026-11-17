package com.mediscan.backend.dto

import jakarta.validation.constraints.NotBlank
import java.time.Instant

data class VerifyRequest(
    @field:NotBlank(message = "Code or batch number is required")
    val code: String
)

data class MedicineDetailDto(
    val id: String?,
    val name: String,
    val genericName: String,
    val composition: String,
    val manufacturer: String,
    val category: String,
    val description: String? = null
)

data class BatchDetailDto(
    val id: String?,
    val batchNumber: String,
    val verificationCode: String,
    val manufacturingDate: Instant,
    val expiryDate: Instant,
    val status: String,
    val scanCount: Long
)

data class VerifyResponse(
    val status: String, // "genuine", "suspicious", "expired", "not_found"
    val message: String,
    val reason: String? = null,
    val warning: String? = null,
    val disclaimer: String? = null,
    val cloneWarning: Boolean = false,
    val batch: BatchDetailDto? = null,
    val medicine: MedicineDetailDto? = null
)
