package com.mediscan.backend.repository

import com.mediscan.backend.model.Report
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.mongodb.repository.MongoRepository
import org.springframework.stereotype.Repository

@Repository
interface ReportRepository : MongoRepository<Report, String> {
    fun findByUserOrderByCreatedAtDesc(user: String): List<Report>
    fun findByStatusOrderByCreatedAtDesc(status: String, pageable: Pageable): Page<Report>
    fun findAllByOrderByCreatedAtDesc(pageable: Pageable): Page<Report>
    fun countByStatus(status: String): Long
}
