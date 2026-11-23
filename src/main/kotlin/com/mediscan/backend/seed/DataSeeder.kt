package com.mediscan.backend.seed

import com.mediscan.backend.model.Alert
import com.mediscan.backend.model.Batch
import com.mediscan.backend.model.Medicine
import com.mediscan.backend.model.User
import com.mediscan.backend.repository.AlertRepository
import com.mediscan.backend.repository.BatchRepository
import com.mediscan.backend.repository.MedicineRepository
import com.mediscan.backend.repository.UserRepository
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Value
import org.springframework.boot.CommandLineRunner
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.stereotype.Component
import java.time.Instant
import java.time.temporal.ChronoUnit

@Component
class DataSeeder(
    private val userRepository: UserRepository,
    private val medicineRepository: MedicineRepository,
    private val batchRepository: BatchRepository,
    private val alertRepository: AlertRepository,
    private val passwordEncoder: PasswordEncoder,
    @Value("\${app.admin.email:admin@mediscan.com}") private val adminEmail: String,
    @Value("\${app.admin.password:Admin@123}") private val adminPassword: String
) : CommandLineRunner {

    private val logger = LoggerFactory.getLogger(DataSeeder::class.java)

    override fun run(vararg args: String?) {
        try {
            seedAdmin()
            val medicines = seedMedicines()
            if (medicines.isNotEmpty()) {
                seedBatches(medicines)
            }
            seedAlerts()
        } catch (e: Exception) {
            logger.warn("Seeding skipped or encountered DB connection note: ${e.message}")
        }
    }

    private fun seedAdmin() {
        if (!userRepository.existsByEmail(adminEmail.lowercase())) {
            val admin = User(
                name = "System Administrator",
                email = adminEmail.lowercase(),
                password = passwordEncoder.encode(adminPassword),
                role = "admin"
            )
            userRepository.save(admin)
            logger.info("Admin account seeded: $adminEmail")
        }

        val customEmail = "vishapatel70@gmail.com"
        if (!userRepository.existsByEmail(customEmail)) {
            val customAdmin = User(
                name = "Visha Patel",
                email = customEmail,
                password = passwordEncoder.encode(adminPassword),
                role = "admin"
            )
            userRepository.save(customAdmin)
            logger.info("Admin account seeded: $customEmail")
        }
    }

    private fun seedMedicines(): List<Medicine> {
        if (medicineRepository.count() > 0) {
            return medicineRepository.findAll()
        }

        val meds = listOf(
            Medicine(
                name = "Paracetamol 500mg",
                genericName = "Acetaminophen",
                composition = "Paracetamol IP 500mg",
                manufacturer = "Apex Health Pharma",
                category = "Tablet",
                description = "Analgesic and antipyretic for mild-to-moderate pain and fever reduction."
            ),
            Medicine(
                name = "Amoxicillin 250mg",
                genericName = "Amoxicillin Trihydrate",
                composition = "Amoxicillin IP 250mg",
                manufacturer = "BioCure Laboratories",
                category = "Capsule",
                description = "Broad-spectrum beta-lactam antibiotic used to treat bacterial infections."
            ),
            Medicine(
                name = "Metformin 500mg",
                genericName = "Metformin Hydrochloride",
                composition = "Metformin HCl IP 500mg",
                manufacturer = "Zenith Pharmaceuticals",
                category = "Tablet",
                description = "First-line medication for the treatment of type 2 diabetes."
            ),
            Medicine(
                name = "Lisinopril 10mg",
                genericName = "Lisinopril Dihydrate",
                composition = "Lisinopril USP 10mg",
                manufacturer = "Apex Health Pharma",
                category = "Tablet",
                description = "ACE inhibitor for hypertension and heart failure."
            ),
            Medicine(
                name = "Cough Relief Plus",
                genericName = "Dextromethorphan HBr",
                composition = "Dextromethorphan HBr 10mg, Chlorpheniramine 2mg per 5ml",
                manufacturer = "MedVantage Healthcare",
                category = "Syrup",
                description = "Antitussive formulation for temporary relief of cough and bronchial irritation."
            )
        )

        val saved = medicineRepository.saveAll(meds)
        logger.info("Seeded ${saved.size} standard medicines.")
        return saved
    }

    private fun seedBatches(medicines: List<Medicine>) {
        if (batchRepository.count() > 0) return

        val now = Instant.now()
        val medPcm = medicines[0].id!!
        val medAmx = medicines[1].id!!
        val medMet = medicines[2].id!!
        val medLis = medicines[3].id!!

        val batches = listOf(
            // Active genuine batches
            Batch(
                medicine = medPcm,
                batchNumber = "BATCH-PCM-001",
                verificationCode = "MED-PCM-2024-01",
                manufacturingDate = now.minus(180, ChronoUnit.DAYS),
                expiryDate = now.plus(540, ChronoUnit.DAYS),
                status = "active",
                scanCount = 12
            ),
            Batch(
                medicine = medAmx,
                batchNumber = "BATCH-AMX-101",
                verificationCode = "MED-AMX-2024-02",
                manufacturingDate = now.minus(90, ChronoUnit.DAYS),
                expiryDate = now.plus(450, ChronoUnit.DAYS),
                status = "active",
                scanCount = 5
            ),
            Batch(
                medicine = medMet,
                batchNumber = "BATCH-MET-202",
                verificationCode = "MED-MET-2024-03",
                manufacturingDate = now.minus(60, ChronoUnit.DAYS),
                expiryDate = now.plus(600, ChronoUnit.DAYS),
                status = "active",
                scanCount = 3
            ),

            // Expired batches
            Batch(
                medicine = medPcm,
                batchNumber = "BATCH-PCM-EXP",
                verificationCode = "MED-PCM-EXP-01",
                manufacturingDate = now.minus(800, ChronoUnit.DAYS),
                expiryDate = now.minus(60, ChronoUnit.DAYS),
                status = "active",
                scanCount = 20
            ),
            Batch(
                medicine = medAmx,
                batchNumber = "BATCH-AMX-EXP",
                verificationCode = "MED-AMX-EXP-02",
                manufacturingDate = now.minus(750, ChronoUnit.DAYS),
                expiryDate = now.minus(30, ChronoUnit.DAYS),
                status = "active",
                scanCount = 14
            ),

            // Recalled batches
            Batch(
                medicine = medAmx,
                batchNumber = "BATCH-AMX-REC",
                verificationCode = "MED-AMX-REC-99",
                manufacturingDate = now.minus(120, ChronoUnit.DAYS),
                expiryDate = now.plus(360, ChronoUnit.DAYS),
                status = "recalled",
                scanCount = 48
            ),

            // Suspicious batches
            Batch(
                medicine = medLis,
                batchNumber = "BATCH-LIS-SUS",
                verificationCode = "MED-LIS-SUS-88",
                manufacturingDate = now.minus(100, ChronoUnit.DAYS),
                expiryDate = now.plus(400, ChronoUnit.DAYS),
                status = "suspicious",
                scanCount = 32
            ),

            // High scan count (clone warning test)
            Batch(
                medicine = medPcm,
                batchNumber = "BATCH-PCM-CLN",
                verificationCode = "MED-PCM-CLN-77",
                manufacturingDate = now.minus(150, ChronoUnit.DAYS),
                expiryDate = now.plus(500, ChronoUnit.DAYS),
                status = "active",
                scanCount = 1250
            )
        )

        val saved = batchRepository.saveAll(batches)
        logger.info("Seeded ${saved.size} test batches across all statuses.")
    }

    private fun seedAlerts() {
        if (alertRepository.count() > 0) return

        val alerts = listOf(
            Alert(
                title = "Emergency Recall: Amoxicillin Batch BATCH-AMX-REC",
                message = "Apex BioCure has issued an immediate voluntary recall of Amoxicillin 250mg Batch BATCH-AMX-REC due to packaging contamination. Do not dispense or consume.",
                severity = "critical",
                isActive = true
            ),
            Alert(
                title = "Suspicious Distribution Notice: Lisinopril 10mg",
                message = "Substandard packaging reported across regional distributors for Lisinopril 10mg. Inspect holographic seal prior to purchase.",
                severity = "warning",
                isActive = true
            ),
            Alert(
                title = "Public Health Advisory: Verify Barcodes Before Consumption",
                message = "Always use the MediScan mobile app to verify medicine codes against the national registry before starting medication.",
                severity = "info",
                isActive = true
            )
        )

        val saved = alertRepository.saveAll(alerts)
        logger.info("Seeded ${saved.size} public alerts.")
    }
}
