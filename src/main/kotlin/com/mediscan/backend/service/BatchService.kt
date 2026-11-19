package com.mediscan.backend.service

import com.mediscan.backend.dto.BatchCreateRequest
import com.mediscan.backend.dto.BatchUpdateRequest
import com.mediscan.backend.model.Batch
import com.mediscan.backend.model.Medicine
import com.mediscan.backend.repository.BatchRepository
import com.mediscan.backend.repository.MedicineRepository
import org.springframework.data.domain.Page
import org.springframework.data.domain.PageImpl
import org.springframework.data.domain.PageRequest
import org.springframework.data.domain.Sort
import org.springframework.stereotype.Service
import java.time.Instant

data class BatchWithMedicine(
    val id: String?,
    val medicine: Medicine?,
    val batchNumber: String,
    val verificationCode: String,
    val manufacturingDate: Instant,
    val expiryDate: Instant,
    val status: String,
    val scanCount: Long,
    val createdAt: Instant,
    val updatedAt: Instant
)

@Service
class BatchService(
    private val batchRepository: BatchRepository,
    private val medicineRepository: MedicineRepository
) {

    fun getBatches(page: Int, limit: Int, status: String?, search: String?): Page<BatchWithMedicine> {
        val pageable = PageRequest.of(page - 1, limit, Sort.by(Sort.Direction.DESC, "createdAt"))

        val trimmedStatus = status?.trim()?.ifBlank { null }
        val trimmedSearch = search?.trim()?.ifBlank { null }

        val batchPage: Page<Batch> = when {
            trimmedStatus != null && trimmedSearch != null ->
                batchRepository.findByStatusAndSearch(trimmedStatus, trimmedSearch, pageable)
            trimmedStatus != null ->
                batchRepository.findByStatus(trimmedStatus, pageable)
            trimmedSearch != null ->
                batchRepository.findBySearch(trimmedSearch, pageable)
            else ->
                batchRepository.findAll(pageable)
        }

        val enriched = batchPage.content.map { batch ->
            val med = medicineRepository.findById(batch.medicine).orElse(null)
            BatchWithMedicine(
                id = batch.id,
                medicine = med,
                batchNumber = batch.batchNumber,
                verificationCode = batch.verificationCode,
                manufacturingDate = batch.manufacturingDate,
                expiryDate = batch.expiryDate,
                status = batch.status,
                scanCount = batch.scanCount,
                createdAt = batch.createdAt,
                updatedAt = batch.updatedAt
            )
        }

        return PageImpl(enriched, pageable, batchPage.totalElements)
    }

    fun getBatchById(id: String): Batch {
        return batchRepository.findById(id)
            .orElseThrow { IllegalArgumentException("Batch not found with id: $id") }
    }

    fun createBatch(request: BatchCreateRequest): Batch {
        val trimmedBatchNo = request.batchNumber.trim().uppercase()
        val trimmedCode = request.verificationCode.trim()

        if (batchRepository.existsByBatchNumber(trimmedBatchNo)) {
            throw IllegalArgumentException("A batch with number '$trimmedBatchNo' already exists")
        }
        if (batchRepository.existsByVerificationCode(trimmedCode)) {
            throw IllegalArgumentException("Verification code '$trimmedCode' is already assigned")
        }

        if (!medicineRepository.existsById(request.medicine)) {
            throw IllegalArgumentException("Referenced medicine ID '${request.medicine}' does not exist")
        }

        val batch = Batch(
            medicine = request.medicine,
            batchNumber = trimmedBatchNo,
            verificationCode = trimmedCode,
            manufacturingDate = request.manufacturingDate,
            expiryDate = request.expiryDate,
            status = request.status ?: "active"
        )
        return batchRepository.save(batch)
    }

    fun updateBatch(id: String, request: BatchUpdateRequest): Batch {
        val existing = getBatchById(id)

        val updated = existing.copy(
            medicine = request.medicine ?: existing.medicine,
            batchNumber = request.batchNumber?.trim()?.uppercase() ?: existing.batchNumber,
            verificationCode = request.verificationCode?.trim() ?: existing.verificationCode,
            manufacturingDate = request.manufacturingDate ?: existing.manufacturingDate,
            expiryDate = request.expiryDate ?: existing.expiryDate,
            status = request.status ?: existing.status,
            updatedAt = Instant.now()
        )

        return batchRepository.save(updated)
    }

    fun updateStatus(id: String, status: String): Batch {
        val validStatuses = listOf("active", "recalled", "suspicious")
        if (!validStatuses.contains(status.lowercase())) {
            throw IllegalArgumentException("Status must be one of: active, recalled, suspicious")
        }

        val existing = getBatchById(id)
        existing.status = status.lowercase()
        existing.updatedAt = Instant.now()
        return batchRepository.save(existing)
    }
}
