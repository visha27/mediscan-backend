package com.mediscan.backend.dto

data class ScanResultBreakdown(
    val genuine: Long,
    val suspicious: Long,
    val expired: Long,
    val not_found: Long
)

data class ScansStats(
    val total: Long,
    val byResult: ScanResultBreakdown
)

data class BatchStatusBreakdown(
    val active: Long,
    val recalled: Long,
    val suspicious: Long
)

data class BatchesStats(
    val total: Long,
    val byStatus: BatchStatusBreakdown
)

data class ReportStatusBreakdown(
    val pending: Long,
    val valid: Long,
    val rejected: Long
)

data class ReportsStats(
    val total: Long,
    val byStatus: ReportStatusBreakdown
)

data class TotalCountStats(
    val total: Long
)

data class DashboardStatsDto(
    val totalMedicines: Long,
    val totalBatches: Long,
    val totalUsers: Long,
    val totalScans: Long,
    val genuineScans: Long,
    val suspiciousScans: Long,
    val expiredScans: Long,
    val pendingReports: Long,
    // Detailed nested structure for admin panel compatibility
    val scans: ScansStats,
    val medicines: TotalCountStats,
    val batches: BatchesStats,
    val reports: ReportsStats,
    val users: TotalCountStats
)
