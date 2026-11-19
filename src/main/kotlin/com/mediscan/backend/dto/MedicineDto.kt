package com.mediscan.backend.dto

import jakarta.validation.constraints.NotBlank

data class MedicineCreateRequest(
    @field:NotBlank(message = "Medicine name is required")
    val name: String,

    @field:NotBlank(message = "Generic name is required")
    val genericName: String,

    @field:NotBlank(message = "Composition is required")
    val composition: String,

    @field:NotBlank(message = "Manufacturer is required")
    val manufacturer: String,

    @field:NotBlank(message = "Category is required")
    val category: String,

    val description: String? = ""
)

data class MedicineUpdateRequest(
    val name: String?,
    val genericName: String?,
    val composition: String?,
    val manufacturer: String?,
    val category: String?,
    val description: String?,
    val isActive: Boolean?
)
