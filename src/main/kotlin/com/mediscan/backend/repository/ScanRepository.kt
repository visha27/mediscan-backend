package com.mediscan.backend.repository

import com.mediscan.backend.model.Scan
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.mongodb.repository.MongoRepository
import org.springframework.stereotype.Repository

@Repository
interface ScanRepository : MongoRepository<Scan, String> {
    fun findByUserOrderByCreatedAtDesc(user: String, pageable: Pageable): Page<Scan>
    fun countByResult(result: String): Long
}
