package com.mediscan.backend.model

import org.springframework.data.annotation.CreatedDate
import org.springframework.data.annotation.Id
import org.springframework.data.annotation.LastModifiedDate
import org.springframework.data.mongodb.core.mapping.Document
import java.time.Instant

@Document(collection = "medicines")
data class Medicine(
    @Id
    val id: String? = null,
    val name: String,
    val genericName: String,
    val composition: String,
    val manufacturer: String,
    val category: String, // "Tablet", "Capsule", "Syrup", "Injection", "Topical", "Other"
    val description: String = "",
    val isActive: Boolean = true,
    @CreatedDate
    var createdAt: Instant = Instant.now(),
    @LastModifiedDate
    var updatedAt: Instant = Instant.now()
)
