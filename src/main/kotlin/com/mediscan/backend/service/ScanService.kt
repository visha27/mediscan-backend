package com.mediscan.backend.service

import com.mediscan.backend.model.Batch
import com.mediscan.backend.model.Medicine
import com.mediscan.backend.model.Scan
import com.mediscan.backend.repository.BatchRepository
import com.mediscan.backend.repository.MedicineRepository
import com.mediscan.backend.repository.ScanRepository
import org.springframework.data.domain.Page
import org.springframework.data.domain.PageImpl
import org.springframework.data.domain.PageRequest
import org.springframework.stereotype.Service
import java.time.Instant

data class EnrichedBatchInfo(
    val batchNumber: String,
    val medicine: Medicine?
)

data class EnrichedScan(
    val id: String?,
    val user: String,
    val scannedCode: String,
    val result: String,
    val deviceInfo: String?,
    val batch: EnrichedBatchInfo?,
    val createdAt: Instant
)

@Service
class ScanService(
    private val scanRepository: ScanRepository,
    private val batchRepository: BatchRepository,
    private val medicineRepository: MedicineRepository
) {

    fun getUserScanHistory(userId: String, page: Int, limit: Int): Page<EnrichedScan> {
        val pageable = PageRequest.of(page - 1, limit)
        val scanPage = scanRepository.findByUserOrderByCreatedAtDesc(userId, pageable)

        val enriched = scanPage.content.map { scan ->
            var batchInfo: EnrichedBatchInfo? = null
            if (scan.batch != null) {
                val bOpt = batchRepository.findById(scan.batch)
                if (bOpt.isPresent) {
                    val b = bOpt.get()
                    val med = medicineRepository.findById(b.medicine).orElse(null)
                    batchInfo = EnrichedBatchInfo(batchNumber = b.batchNumber, medicine = med)
                }
            }
            EnrichedScan(
                id = scan.id,
                user = scan.user,
                scannedCode = scan.scannedCode,
                result = scan.result,
                deviceInfo = scan.deviceInfo,
                batch = batchInfo,
                createdAt = scan.createdAt
            )
        }

        return PageImpl(enriched, pageable, scanPage.totalElements)
    }
}
