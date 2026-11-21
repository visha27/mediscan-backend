package com.mediscan.backend.dto

import jakarta.validation.constraints.NotBlank

data class ReportCreateRequest(
    @field:NotBlank(message = "Medicine name is required")
    val medicineName: String,

    @field:NotBlank(message = "Batch number is required")
    val batchNumber: String,

    @field:NotBlank(message = "Store name is required")
    val storeName: String,

    @field:NotBlank(message = "Description is required")
    val description: String
)

data class ReportStatusRequest(
    @field:NotBlank(message = "Status is required")
    val status: String, // "valid", "rejected", "pending"
    val adminNotes: String? = null
)
