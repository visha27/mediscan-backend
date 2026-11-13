package com.mediscan.backend.repository

import com.mediscan.backend.model.Alert
import org.springframework.data.mongodb.repository.MongoRepository
import org.springframework.stereotype.Repository

@Repository
interface AlertRepository : MongoRepository<Alert, String> {
    fun findByIsActiveTrueOrderByCreatedAtDesc(): List<Alert>
    fun findAllByOrderByCreatedAtDesc(): List<Alert>
}
