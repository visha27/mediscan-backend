package com.mediscan.backend.service

import com.mediscan.backend.dto.ReportCreateRequest
import com.mediscan.backend.model.Report
import com.mediscan.backend.model.User
import com.mediscan.backend.repository.ReportRepository
import com.mediscan.backend.repository.UserRepository
import org.springframework.beans.factory.annotation.Value
import org.springframework.data.domain.Page
import org.springframework.data.domain.PageImpl
import org.springframework.data.domain.PageRequest
import org.springframework.stereotype.Service
import org.springframework.web.multipart.MultipartFile
import java.io.File
import java.time.Instant
import java.util.UUID

data class UserSummary(
    val id: String?,
    val name: String,
    val email: String
)

data class EnrichedReport(
    val id: String?,
    val user: UserSummary?,
    val medicineName: String,
    val batchNumber: String,
    val storeName: String,
    val description: String,
    val imageUrl: String?,
    val status: String,
    val adminNotes: String?,
    val createdAt: Instant,
    val updatedAt: Instant
)

@Service
class ReportService(
    private val reportRepository: ReportRepository,
    private val userRepository: UserRepository,
    @Value("\${app.upload.dir:uploads}") private val uploadDir: String
) {

    fun createReport(
        userId: String,
        request: ReportCreateRequest,
        imageFile: MultipartFile?
    ): Report {
        var imageUrl: String? = null

        if (imageFile != null && !imageFile.isEmpty) {
            val originalFilename = imageFile.originalFilename ?: "upload.jpg"
            val ext = originalFilename.substringAfterLast('.', "jpg")
            val allowedExtensions = listOf("jpg", "jpeg", "png", "webp")
            if (!allowedExtensions.contains(ext.lowercase())) {
                throw IllegalArgumentException("Only JPG, PNG, and WebP images are allowed")
            }

            val dir = File(uploadDir)
            if (!dir.exists()) {
                dir.mkdirs()
            }

            val filename = "report_${UUID.randomUUID()}.$ext"
            val destination = File(dir, filename)
            imageFile.transferTo(destination)
            imageUrl = "/uploads/$filename"
        }

        val report = Report(
            user = userId,
            medicineName = request.medicineName.trim(),
            batchNumber = request.batchNumber.trim().uppercase(),
            storeName = request.storeName.trim(),
            description = request.description.trim(),
            imageUrl = imageUrl,
            status = "pending"
        )

        return reportRepository.save(report)
    }

    fun getMyReports(userId: String): List<Report> {
        return reportRepository.findByUserOrderByCreatedAtDesc(userId)
    }

    fun getAllReports(page: Int, limit: Int, status: String?): Page<EnrichedReport> {
        val pageable = PageRequest.of(page - 1, limit)

        val reportPage = if (!status.isNullOrBlank()) {
            reportRepository.findByStatusOrderByCreatedAtDesc(status.trim().lowercase(), pageable)
        } else {
            reportRepository.findAllByOrderByCreatedAtDesc(pageable)
        }

        val enriched = reportPage.content.map { r ->
            val uOpt = userRepository.findById(r.user)
            val userSummary = uOpt.map { UserSummary(it.id, it.name, it.email) }.orElse(null)

            EnrichedReport(
                id = r.id,
                user = userSummary,
                medicineName = r.medicineName,
                batchNumber = r.batchNumber,
                storeName = r.storeName,
                description = r.description,
                imageUrl = r.imageUrl,
                status = r.status,
                adminNotes = r.adminNotes,
                createdAt = r.createdAt,
                updatedAt = r.updatedAt
            )
        }

        return PageImpl(enriched, pageable, reportPage.totalElements)
    }

    fun updateReportStatus(id: String, status: String, adminNotes: String?): Report {
        val validStatuses = listOf("pending", "valid", "rejected")
        if (!validStatuses.contains(status.lowercase())) {
            throw IllegalArgumentException("Status must be one of: pending, valid, rejected")
        }

        val existing = reportRepository.findById(id)
            .orElseThrow { IllegalArgumentException("Report not found with id: $id") }

        existing.status = status.lowercase()
        if (adminNotes != null) {
            existing.adminNotes = adminNotes.trim()
        }
        existing.updatedAt = Instant.now()

        return reportRepository.save(existing)
    }
}
