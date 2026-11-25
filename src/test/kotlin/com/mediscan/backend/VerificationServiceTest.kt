package com.mediscan.backend

import com.mediscan.backend.model.Batch
import com.mediscan.backend.model.Medicine
import com.mediscan.backend.model.Scan
import com.mediscan.backend.repository.BatchRepository
import com.mediscan.backend.repository.MedicineRepository
import com.mediscan.backend.repository.ScanRepository
import com.mediscan.backend.service.VerificationService
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.ArgumentMatchers.any
import org.mockito.Mock
import org.mockito.Mockito.`when`
import org.mockito.junit.jupiter.MockitoExtension
import java.time.Instant
import java.time.temporal.ChronoUnit
import java.util.Optional

@ExtendWith(MockitoExtension::class)
class VerificationServiceTest {

    @Mock
    private lateinit var batchRepository: BatchRepository

    @Mock
    private lateinit var medicineRepository: MedicineRepository

    @Mock
    private lateinit var scanRepository: ScanRepository

    private lateinit var verificationService: VerificationService

    private val sampleMedicine = Medicine(
        id = "med-1",
        name = "Paracetamol 500mg",
        genericName = "Acetaminophen",
        composition = "Paracetamol 500mg",
        manufacturer = "Apex Health Pharma",
        category = "Tablet"
    )

    @BeforeEach
    fun setUp() {
        verificationService = VerificationService(batchRepository, medicineRepository, scanRepository)
        `when`(scanRepository.save(any(Scan::class.java))).thenAnswer { it.arguments[0] }
    }

    @Test
    fun `when code not found, returns not_found status`() {
        `when`(batchRepository.findByCodeOrBatchNumber("UNKNOWN-999")).thenReturn(Optional.empty())

        val result = verificationService.verify("UNKNOWN-999", "user-1")

        assertEquals("not_found", result.status)
        assertNull(result.batch)
        assertNull(result.medicine)
    }

    @Test
    fun `when batch is active and unexpired, returns genuine status with disclaimer`() {
        val now = Instant.now()
        val batch = Batch(
            id = "batch-1",
            medicine = "med-1",
            batchNumber = "BATCH-001",
            verificationCode = "CODE-001",
            manufacturingDate = now.minus(30, ChronoUnit.DAYS),
            expiryDate = now.plus(365, ChronoUnit.DAYS),
            status = "active",
            scanCount = 5
        )

        `when`(batchRepository.findByCodeOrBatchNumber("CODE-001")).thenReturn(Optional.of(batch))
        `when`(batchRepository.save(any(Batch::class.java))).thenAnswer { it.arguments[0] }
        `when`(medicineRepository.findById("med-1")).thenReturn(Optional.of(sampleMedicine))

        val result = verificationService.verify("CODE-001", "user-1")

        assertEquals("genuine", result.status)
        assertNotNull(result.batch)
        assertEquals("BATCH-001", result.batch?.batchNumber)
        assertNotNull(result.medicine)
        assertEquals("Paracetamol 500mg", result.medicine?.name)
        assertNotNull(result.disclaimer)
        assertFalse(result.cloneWarning)
    }

    @Test
    fun `when batch is recalled, returns suspicious status with recalled reason`() {
        val now = Instant.now()
        val batch = Batch(
            id = "batch-2",
            medicine = "med-1",
            batchNumber = "BATCH-REC",
            verificationCode = "CODE-REC",
            manufacturingDate = now.minus(30, ChronoUnit.DAYS),
            expiryDate = now.plus(365, ChronoUnit.DAYS),
            status = "recalled",
            scanCount = 10
        )

        `when`(batchRepository.findByCodeOrBatchNumber("CODE-REC")).thenReturn(Optional.of(batch))
        `when`(batchRepository.save(any(Batch::class.java))).thenAnswer { it.arguments[0] }
        `when`(medicineRepository.findById("med-1")).thenReturn(Optional.of(sampleMedicine))

        val result = verificationService.verify("CODE-REC", "user-1")

        assertEquals("suspicious", result.status)
        assertEquals("recalled", result.reason)
        assertNotNull(result.warning)
    }

    @Test
    fun `when batch is expired, returns expired status`() {
        val now = Instant.now()
        val batch = Batch(
            id = "batch-3",
            medicine = "med-1",
            batchNumber = "BATCH-EXP",
            verificationCode = "CODE-EXP",
            manufacturingDate = now.minus(400, ChronoUnit.DAYS),
            expiryDate = now.minus(10, ChronoUnit.DAYS),
            status = "active",
            scanCount = 8
        )

        `when`(batchRepository.findByCodeOrBatchNumber("CODE-EXP")).thenReturn(Optional.of(batch))
        `when`(batchRepository.save(any(Batch::class.java))).thenAnswer { it.arguments[0] }
        `when`(medicineRepository.findById("med-1")).thenReturn(Optional.of(sampleMedicine))

        val result = verificationService.verify("CODE-EXP", "user-1")

        assertEquals("expired", result.status)
        assertNotNull(result.warning)
    }

    @Test
    fun `when batch has unusually high scan count, triggers cloneWarning`() {
        val now = Instant.now()
        val batch = Batch(
            id = "batch-4",
            medicine = "med-1",
            batchNumber = "BATCH-CLN",
            verificationCode = "CODE-CLN",
            manufacturingDate = now.minus(30, ChronoUnit.DAYS),
            expiryDate = now.plus(365, ChronoUnit.DAYS),
            status = "active",
            scanCount = 1050
        )

        `when`(batchRepository.findByCodeOrBatchNumber("CODE-CLN")).thenReturn(Optional.of(batch))
        `when`(batchRepository.save(any(Batch::class.java))).thenAnswer { it.arguments[0] }
        `when`(medicineRepository.findById("med-1")).thenReturn(Optional.of(sampleMedicine))

        val result = verificationService.verify("CODE-CLN", "user-1")

        assertEquals("genuine", result.status)
        assertTrue(result.cloneWarning)
        assertTrue(result.warning?.contains("cloned") == true)
    }
}
