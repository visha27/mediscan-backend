package com.mediscan.backend.dto

data class ApiResponse<T>(
    val success: Boolean,
    val message: String? = null,
    val data: T? = null
)

data class PaginationMeta(
    val page: Int,
    val limit: Int,
    val total: Long,
    val totalPages: Int
)

data class PaginatedResponse<T>(
    val success: Boolean,
    val data: List<T>,
    val pagination: PaginationMeta
)
