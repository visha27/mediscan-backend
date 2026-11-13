package com.mediscan.backend.model

import org.springframework.data.annotation.CreatedDate
import org.springframework.data.annotation.Id
import org.springframework.data.annotation.LastModifiedDate
import org.springframework.data.mongodb.core.index.Indexed
import org.springframework.data.mongodb.core.mapping.Document
import java.time.Instant

@Document(collection = "batches")
data class Batch(
    @Id
    val id: String? = null,
    val medicine: String, // Medicine ID reference
    @Indexed(unique = true)
    val batchNumber: String,
    @Indexed(unique = true)
    val verificationCode: String,
    val manufacturingDate: Instant,
    val expiryDate: Instant,
    var status: String = "active", // "active", "recalled", "suspicious"
    var scanCount: Long = 0,
    @CreatedDate
    var createdAt: Instant = Instant.now(),
    @LastModifiedDate
    var updatedAt: Instant = Instant.now()
)
