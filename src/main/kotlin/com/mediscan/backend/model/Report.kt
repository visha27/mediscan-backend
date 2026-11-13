package com.mediscan.backend.model

import org.springframework.data.annotation.CreatedDate
import org.springframework.data.annotation.Id
import org.springframework.data.annotation.LastModifiedDate
import org.springframework.data.mongodb.core.mapping.Document
import java.time.Instant

@Document(collection = "reports")
data class Report(
    @Id
    val id: String? = null,
    val user: String, // User ID reference
    val medicineName: String,
    val batchNumber: String,
    val storeName: String,
    val description: String,
    val imageUrl: String? = null,
    var status: String = "pending", // "pending", "valid", "rejected"
    var adminNotes: String? = null,
    @CreatedDate
    var createdAt: Instant = Instant.now(),
    @LastModifiedDate
    var updatedAt: Instant = Instant.now()
)
