package com.mediscan.backend.model

import org.springframework.data.annotation.CreatedDate
import org.springframework.data.annotation.Id
import org.springframework.data.mongodb.core.mapping.Document
import java.time.Instant

@Document(collection = "scans")
data class Scan(
    @Id
    val id: String? = null,
    val user: String, // User ID reference
    val batch: String? = null, // Batch ID reference (optional if not found)
    val scannedCode: String,
    val result: String, // "genuine", "suspicious", "expired", "not_found"
    val deviceInfo: String? = null,
    @CreatedDate
    var createdAt: Instant = Instant.now()
)
