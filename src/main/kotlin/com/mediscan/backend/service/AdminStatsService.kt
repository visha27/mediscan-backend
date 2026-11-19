package com.mediscan.backend.service

import com.mediscan.backend.dto.*
import com.mediscan.backend.repository.*
import org.springframework.stereotype.Service

@Service
class AdminStatsService(
    private val medicineRepository: MedicineRepository,
    private val batchRepository: BatchRepository,
    private val userRepository: UserRepository,
    private val scanRepository: ScanRepository,
    private val reportRepository: ReportRepository
) {

    fun getDashboardStats(): DashboardStatsDto {
        val totalMedicines = medicineRepository.count()
        val totalBatches = batchRepository.count()
        val totalUsers = userRepository.count()
        val totalScans = scanRepository.count()

        val genuineScans = scanRepository.countByResult("genuine")
        val suspiciousScans = scanRepository.countByResult("suspicious")
        val expiredScans = scanRepository.countByResult("expired")
        val notFoundScans = scanRepository.countByResult("not_found")

        val activeBatches = batchRepository.countByStatus("active")
        val recalledBatches = batchRepository.countByStatus("recalled")
        val suspiciousBatches = batchRepository.countByStatus("suspicious")

        val pendingReports = reportRepository.countByStatus("pending")
        val validReports = reportRepository.countByStatus("valid")
        val rejectedReports = reportRepository.countByStatus("rejected")

        return DashboardStatsDto(
            totalMedicines = totalMedicines,
            totalBatches = totalBatches,
            totalUsers = totalUsers,
            totalScans = totalScans,
            genuineScans = genuineScans,
            suspiciousScans = suspiciousScans,
            expiredScans = expiredScans,
            pendingReports = pendingReports,
            scans = ScansStats(
                total = totalScans,
                byResult = ScanResultBreakdown(
                    genuine = genuineScans,
                    suspicious = suspiciousScans,
                    expired = expiredScans,
                    not_found = notFoundScans
                )
            ),
            medicines = TotalCountStats(total = totalMedicines),
            batches = BatchesStats(
                total = totalBatches,
                byStatus = BatchStatusBreakdown(
                    active = activeBatches,
                    recalled = recalledBatches,
                    suspicious = suspiciousBatches
                )
            ),
            reports = ReportsStats(
                total = pendingReports + validReports + rejectedReports,
                byStatus = ReportStatusBreakdown(
                    pending = pendingReports,
                    valid = validReports,
                    rejected = rejectedReports
                )
            ),
            users = TotalCountStats(total = totalUsers)
        )
    }
}
