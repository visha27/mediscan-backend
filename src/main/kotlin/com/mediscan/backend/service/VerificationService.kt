package com.mediscan.backend.service

import com.mediscan.backend.dto.BatchDetailDto
import com.mediscan.backend.dto.MedicineDetailDto
import com.mediscan.backend.dto.VerifyResponse
import com.mediscan.backend.model.Batch
import com.mediscan.backend.model.Medicine
import com.mediscan.backend.model.Scan
import com.mediscan.backend.repository.BatchRepository
import com.mediscan.backend.repository.MedicineRepository
import com.mediscan.backend.repository.ScanRepository
import org.springframework.stereotype.Service
import java.time.Instant

@Service
class VerificationService(
    private val batchRepository: BatchRepository,
    private val medicineRepository: MedicineRepository,
    private val scanRepository: ScanRepository
) {

    fun verify(code: String, userId: String, deviceInfo: String? = null): VerifyResponse {
        val trimmedCode = code.trim()

        val batchOpt = batchRepository.findByCodeOrBatchNumber(trimmedCode)

        if (batchOpt.isEmpty) {
            // Save scan record as not_found
            scanRepository.save(
                Scan(
                    user = userId,
                    scannedCode = trimmedCode,
                    result = "not_found",
                    deviceInfo = deviceInfo
                )
            )
            return VerifyResponse(
                status = "not_found",
                message = "Medicine batch not found in the MediScan database. Caution: Could be unregistered or counterfeit."
            )
        }

        val batch = batchOpt.get()
        val medicine = medicineRepository.findById(batch.medicine).orElse(null)

        // Increment scan count
        batch.scanCount += 1
        batch.updatedAt = Instant.now()
        batchRepository.save(batch)

        val isExpired = batch.expiryDate.isBefore(Instant.now())
        val hasHighScanCount = batch.scanCount > 1000

        val (status, reason, warning) = when {
            batch.status.equals("recalled", ignoreCase = true) -> Triple(
                "suspicious",
                "recalled",
                "CRITICAL ALERT: This batch has been officially RECALLED by health authorities. Do NOT sell or consume!"
            )
            batch.status.equals("suspicious", ignoreCase = true) -> Triple(
                "suspicious",
                "flagged",
                "WARNING: This batch has been flagged as suspicious by regulatory inspectors."
            )
            isExpired -> Triple(
                "expired",
                null,
                "ALERT: This medicine batch has passed its official expiration date. Do NOT consume."
            )
            else -> Triple("genuine", null, null)
        }
        val disclaimer = "This verification confirms that this batch is registered in the MediScan database. It does not scientifically certify physical chemical composition."

        // Check duplicate/clone warning
        val cloneWarning = hasHighScanCount && status == "genuine"
        val finalWarning = when {
            cloneWarning -> "CAUTION: This QR/Batch code has been scanned unusually frequently (${batch.scanCount} times). There is a high risk of cloned/counterfeit packaging!"
            else -> warning
        }

        // Record scan
        scanRepository.save(
            Scan(
                user = userId,
                batch = batch.id,
                scannedCode = trimmedCode,
                result = status,
                deviceInfo = deviceInfo
            )
        )

        val batchDetail = BatchDetailDto(
            id = batch.id,
            batchNumber = batch.batchNumber,
            verificationCode = batch.verificationCode,
            manufacturingDate = batch.manufacturingDate,
            expiryDate = batch.expiryDate,
            status = batch.status,
            scanCount = batch.scanCount
        )

        val medicineDetail = medicine?.let {
            MedicineDetailDto(
                id = it.id,
                name = it.name,
                genericName = it.genericName,
                composition = it.composition,
                manufacturer = it.manufacturer,
                category = it.category,
                description = it.description
            )
        }

        val message = when (status) {
            "genuine" -> "Medicine batch is registered and active in the MediScan database."
            "expired" -> "Medicine batch is expired."
            "suspicious" -> warning ?: "Medicine batch flagged as suspicious."
            else -> "Verification processed."
        }

        return VerifyResponse(
            status = status,
            message = message,
            reason = reason,
            warning = finalWarning,
            disclaimer = disclaimer,
            cloneWarning = cloneWarning,
            batch = batchDetail,
            medicine = medicineDetail
        )
    }
}
