package com.mediscan.backend.seed

import com.mediscan.backend.model.Alert
import com.mediscan.backend.model.Batch
import com.mediscan.backend.model.Medicine
import com.mediscan.backend.model.Report
import com.mediscan.backend.model.Scan
import com.mediscan.backend.model.User
import com.mediscan.backend.repository.AlertRepository
import com.mediscan.backend.repository.BatchRepository
import com.mediscan.backend.repository.MedicineRepository
import com.mediscan.backend.repository.ReportRepository
import com.mediscan.backend.repository.ScanRepository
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
    private val reportRepository: ReportRepository,
    private val scanRepository: ScanRepository,
    private val passwordEncoder: PasswordEncoder,
    @Value("\${app.admin.email:admin@mediscan.com}") private val adminEmail: String,
    @Value("\${app.admin.password:Admin@123}") private val adminPassword: String
) : CommandLineRunner {

    private val logger = LoggerFactory.getLogger(DataSeeder::class.java)

    override fun run(vararg args: String?) {
        try {
            val users = seedUsers()
            val medicines = seedMedicines()
            val batches = if (medicines.isNotEmpty()) seedBatches(medicines) else emptyMap()
            seedAlerts()
            if (users.isNotEmpty()) {
                seedReports(users)
                if (batches.isNotEmpty()) {
                    seedScans(users, batches)
                }
            }
        } catch (e: Exception) {
            logger.warn("Seeding skipped or encountered DB connection note: ${e.message}")
        }
    }

    private fun seedUsers(): Map<String, User> {
        val accounts = listOf(
            Triple("System Administrator", adminEmail.lowercase(), "admin") to adminPassword,
            Triple("Visha Patel", "vishapatel70@gmail.com", "admin") to adminPassword,
            Triple("Test Consumer", "user@mediscan.com", "user") to "User@123",
            Triple("Harvi Patel", "harvi@mediscan.com", "user") to "User@123"
        )

        val result = mutableMapOf<String, User>()
        for ((info, rawPass) in accounts) {
            val (name, email, role) = info
            val existing = userRepository.findByEmail(email)
            val saved = if (existing.isPresent) {
                existing.get()
            } else {
                val created = userRepository.save(
                    User(
                        name = name,
                        email = email,
                        password = passwordEncoder.encode(rawPass),
                        role = role
                    )
                )
                logger.info("User account seeded: $email ($role)")
                created
            }
            result[email] = saved
        }
        return result
    }

    private fun seedMedicines(): Map<String, Medicine> {
        val existingByName = medicineRepository.findAll().associateBy { it.name }.toMutableMap()

        val desiredMedicines = listOf(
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
            ),
            Medicine(
                name = "Azithromycin 500mg",
                genericName = "Azithromycin Dihydrate",
                composition = "Azithromycin IP 500mg",
                manufacturer = "BioCure Laboratories",
                category = "Tablet",
                description = "Macrolide antibiotic indicated for respiratory and skin infections."
            ),
            Medicine(
                name = "Omeprazole 20mg",
                genericName = "Omeprazole Magnesium",
                composition = "Omeprazole IP 20mg (Delayed-Release)",
                manufacturer = "Zenith Pharmaceuticals",
                category = "Capsule",
                description = "Proton pump inhibitor for gastroesophageal reflux and ulcers."
            ),
            Medicine(
                name = "Insulin Glargine 100 IU/ml",
                genericName = "Insulin Glargine",
                composition = "Insulin Glargine rDNA 100 IU/ml",
                manufacturer = "MedVantage Healthcare",
                category = "Injection",
                description = "Long-acting basal insulin analog for glycemic control."
            ),
            Medicine(
                name = "Hydrocortisone Cream 1%",
                genericName = "Hydrocortisone Acetate",
                composition = "Hydrocortisone Acetate USP 1% w/w",
                manufacturer = "DermaCare Pharma",
                category = "Topical",
                description = "Topical corticosteroid for inflammation and allergic dermatitis."
            ),
            Medicine(
                name = "Cetirizine 10mg",
                genericName = "Cetirizine Hydrochloride",
                composition = "Cetirizine HCl IP 10mg",
                manufacturer = "Apex Health Pharma",
                category = "Tablet",
                description = "Second-generation antihistamine for seasonal allergic rhinitis."
            )
        ) + listOf(
            Triple("Ibuprofen 400mg", "Ibuprofen", "Tablet") to "Apex Health Pharma",
            Triple("Atorvastatin 20mg", "Atorvastatin Calcium", "Tablet") to "Zenith Pharmaceuticals",
            Triple("Ciprofloxacin 500mg", "Ciprofloxacin HCl", "Tablet") to "BioCure Laboratories",
            Triple("Pantoprazole 40mg", "Pantoprazole Sodium", "Tablet") to "MedCore Lifesciences",
            Triple("Losartan 50mg", "Losartan Potassium", "Tablet") to "Zenith Pharmaceuticals",
            Triple("Amlodipine 5mg", "Amlodipine Besylate", "Tablet") to "Apex Health Pharma",
            Triple("Doxycycline 100mg", "Doxycycline Hyclate", "Capsule") to "BioCure Laboratories",
            Triple("Clopidogrel 75mg", "Clopidogrel Bisulfate", "Tablet") to "Zenith Pharmaceuticals",
            Triple("Montelukast 10mg", "Montelukast Sodium", "Tablet") to "NovaCare Remedies",
            Triple("Levocetirizine 5mg", "Levocetirizine HCl", "Tablet") to "NovaCare Remedies",
            Triple("Diclofenac 50mg", "Diclofenac Sodium", "Tablet") to "Apex Health Pharma",
            Triple("Ranitidine 150mg", "Ranitidine HCl", "Tablet") to "MedCore Lifesciences",
            Triple("Salbutamol Inhaler 100mcg", "Salbutamol Sulfate", "Inhaler") to "NovaCare Remedies",
            Triple("Budesonide Inhaler 200mcg", "Budesonide", "Inhaler") to "NovaCare Remedies",
            Triple("Cefixime 200mg", "Cefixime Trihydrate", "Tablet") to "BioCure Laboratories",
            Triple("Ceftriaxone 1g Injection", "Ceftriaxone Sodium", "Injection") to "BioCure Laboratories",
            Triple("Ondansetron 4mg", "Ondansetron HCl", "Tablet") to "MedCore Lifesciences",
            Triple("Domperidone 10mg", "Domperidone", "Tablet") to "MedCore Lifesciences",
            Triple("Glimepiride 2mg", "Glimepiride", "Tablet") to "Zenith Pharmaceuticals",
            Triple("Sitagliptin 100mg", "Sitagliptin Phosphate", "Tablet") to "Zenith Pharmaceuticals",
            Triple("Rosuvastatin 10mg", "Rosuvastatin Calcium", "Tablet") to "Apex Health Pharma",
            Triple("Telmisartan 40mg", "Telmisartan", "Tablet") to "Zenith Pharmaceuticals",
            Triple("Furosemide 40mg", "Furosemide", "Tablet") to "MedCore Lifesciences",
            Triple("Spironolactone 25mg", "Spironolactone", "Tablet") to "MedCore Lifesciences",
            Triple("Levothyroxine 50mcg", "Levothyroxine Sodium", "Tablet") to "Apex Health Pharma",
            Triple("Prednisolone 10mg", "Prednisolone", "Tablet") to "NovaCare Remedies",
            Triple("Fluconazole 150mg", "Fluconazole", "Capsule") to "BioCure Laboratories",
            Triple("Albendazole 400mg", "Albendazole", "Tablet") to "BioCure Laboratories",
            Triple("Acyclovir 400mg", "Acyclovir", "Tablet") to "BioCure Laboratories",
            Triple("Gabapentin 300mg", "Gabapentin", "Capsule") to "MedCore Lifesciences",
            Triple("Pregabalin 75mg", "Pregabalin", "Capsule") to "MedCore Lifesciences",
            Triple("Sertraline 50mg", "Sertraline HCl", "Tablet") to "Zenith Pharmaceuticals",
            Triple("Alprazolam 0.5mg", "Alprazolam", "Tablet") to "Zenith Pharmaceuticals",
            Triple("Vitamin D3 60000 IU", "Cholecalciferol", "Capsule") to "NovaCare Remedies",
            Triple("Calcium + Vitamin D3", "Calcium Carbonate", "Tablet") to "NovaCare Remedies",
            Triple("Ferrous Sulfate 200mg", "Ferrous Sulfate", "Tablet") to "Apex Health Pharma",
            Triple("Folic Acid 5mg", "Folic Acid", "Tablet") to "Apex Health Pharma",
            Triple("Cough Syrup Dextromethorphan", "Dextromethorphan HBr", "Syrup") to "NovaCare Remedies",
            Triple("Lactulose Solution 10g/15ml", "Lactulose", "Syrup") to "MedCore Lifesciences",
            Triple("Moxifloxacin Eye Drops 0.5%", "Moxifloxacin HCl", "Drops") to "BioCure Laboratories",
            Triple("Timolol Eye Drops 0.5%", "Timolol Maleate", "Drops") to "Zenith Pharmaceuticals",
            Triple("Clotrimazole Cream 1%", "Clotrimazole", "Cream") to "NovaCare Remedies"
        ).map { (info, mfg) ->
            val (name, generic, category) = info
            Medicine(
                name = name,
                genericName = generic,
                composition = "$generic IP",
                manufacturer = mfg,
                category = category,
                description = "Standard $category formulation of $generic manufactured by $mfg."
            )
        }

        var added = 0
        for (med in desiredMedicines) {
            if (!existingByName.containsKey(med.name)) {
                val saved = medicineRepository.save(med)
                existingByName[saved.name] = saved
                added++
            }
        }
        if (added > 0) {
            logger.info("Seeded $added new medicines (total: ${existingByName.size}).")
        }
        return existingByName
    }

    private fun seedBatches(medicines: Map<String, Medicine>): Map<String, Batch> {
        val now = Instant.now()
        val existingByNumber = batchRepository.findAll().associateBy { it.batchNumber }.toMutableMap()

        fun medId(name: String): String = medicines[name]?.id ?: medicines.values.first().id!!

        val desiredBatches = listOf(
            // Active genuine batches
            Batch(
                medicine = medId("Paracetamol 500mg"),
                batchNumber = "BATCH-PCM-001",
                verificationCode = "MED-PCM-2024-01",
                manufacturingDate = now.minus(180, ChronoUnit.DAYS),
                expiryDate = now.plus(540, ChronoUnit.DAYS),
                status = "active",
                scanCount = 12
            ),
            Batch(
                medicine = medId("Amoxicillin 250mg"),
                batchNumber = "BATCH-AMX-101",
                verificationCode = "MED-AMX-2024-02",
                manufacturingDate = now.minus(90, ChronoUnit.DAYS),
                expiryDate = now.plus(450, ChronoUnit.DAYS),
                status = "active",
                scanCount = 5
            ),
            Batch(
                medicine = medId("Metformin 500mg"),
                batchNumber = "BATCH-MET-202",
                verificationCode = "MED-MET-2024-03",
                manufacturingDate = now.minus(60, ChronoUnit.DAYS),
                expiryDate = now.plus(600, ChronoUnit.DAYS),
                status = "active",
                scanCount = 3
            ),
            Batch(
                medicine = medId("Azithromycin 500mg"),
                batchNumber = "BATCH-AZI-301",
                verificationCode = "MED-AZI-2025-01",
                manufacturingDate = now.minus(45, ChronoUnit.DAYS),
                expiryDate = now.plus(680, ChronoUnit.DAYS),
                status = "active",
                scanCount = 19
            ),
            Batch(
                medicine = medId("Omeprazole 20mg"),
                batchNumber = "BATCH-OME-401",
                verificationCode = "MED-OME-2025-02",
                manufacturingDate = now.minus(30, ChronoUnit.DAYS),
                expiryDate = now.plus(700, ChronoUnit.DAYS),
                status = "active",
                scanCount = 8
            ),
            Batch(
                medicine = medId("Insulin Glargine 100 IU/ml"),
                batchNumber = "BATCH-INS-501",
                verificationCode = "MED-INS-2025-03",
                manufacturingDate = now.minus(20, ChronoUnit.DAYS),
                expiryDate = now.plus(345, ChronoUnit.DAYS),
                status = "active",
                scanCount = 11
            ),

            // Expired batches
            Batch(
                medicine = medId("Paracetamol 500mg"),
                batchNumber = "BATCH-PCM-EXP",
                verificationCode = "MED-PCM-EXP-01",
                manufacturingDate = now.minus(800, ChronoUnit.DAYS),
                expiryDate = now.minus(60, ChronoUnit.DAYS),
                status = "active",
                scanCount = 20
            ),
            Batch(
                medicine = medId("Amoxicillin 250mg"),
                batchNumber = "BATCH-AMX-EXP",
                verificationCode = "MED-AMX-EXP-02",
                manufacturingDate = now.minus(750, ChronoUnit.DAYS),
                expiryDate = now.minus(30, ChronoUnit.DAYS),
                status = "active",
                scanCount = 14
            ),
            Batch(
                medicine = medId("Azithromycin 500mg"),
                batchNumber = "BATCH-AZI-EXP",
                verificationCode = "MED-AZI-EXP-03",
                manufacturingDate = now.minus(760, ChronoUnit.DAYS),
                expiryDate = now.minus(15, ChronoUnit.DAYS),
                status = "active",
                scanCount = 9
            ),

            // Recalled batches
            Batch(
                medicine = medId("Amoxicillin 250mg"),
                batchNumber = "BATCH-AMX-REC",
                verificationCode = "MED-AMX-REC-99",
                manufacturingDate = now.minus(120, ChronoUnit.DAYS),
                expiryDate = now.plus(360, ChronoUnit.DAYS),
                status = "recalled",
                scanCount = 48
            ),
            Batch(
                medicine = medId("Hydrocortisone Cream 1%"),
                batchNumber = "BATCH-HYD-601",
                verificationCode = "MED-HYD-2025-04",
                manufacturingDate = now.minus(100, ChronoUnit.DAYS),
                expiryDate = now.plus(420, ChronoUnit.DAYS),
                status = "recalled",
                scanCount = 27
            ),

            // Suspicious batches
            Batch(
                medicine = medId("Lisinopril 10mg"),
                batchNumber = "BATCH-LIS-SUS",
                verificationCode = "MED-LIS-SUS-88",
                manufacturingDate = now.minus(100, ChronoUnit.DAYS),
                expiryDate = now.plus(400, ChronoUnit.DAYS),
                status = "suspicious",
                scanCount = 32
            ),
            Batch(
                medicine = medId("Cetirizine 10mg"),
                batchNumber = "BATCH-CET-701",
                verificationCode = "MED-CET-2025-05",
                manufacturingDate = now.minus(75, ChronoUnit.DAYS),
                expiryDate = now.plus(500, ChronoUnit.DAYS),
                status = "suspicious",
                scanCount = 41
            ),

            // High scan count (clone warning test)
            Batch(
                medicine = medId("Paracetamol 500mg"),
                batchNumber = "BATCH-PCM-CLN",
                verificationCode = "MED-PCM-CLN-77",
                manufacturingDate = now.minus(150, ChronoUnit.DAYS),
                expiryDate = now.plus(500, ChronoUnit.DAYS),
                status = "active",
                scanCount = 1250
            )
        ) + run {
            val allMedNames = medicines.keys.toList()
            (1..125).map { idx ->
                val medName = allMedNames[(idx - 1) % allMedNames.size]
                val status = when {
                    idx % 15 == 0 -> "recalled"
                    idx % 17 == 0 -> "suspicious"
                    else -> "active"
                }
                val isExpired = idx % 20 == 0 && status == "active"
                val padded = idx.toString().padStart(3, '0')
                Batch(
                    medicine = medId(medName),
                    batchNumber = "BATCH-BLK-$padded",
                    verificationCode = "MED-BLK-2026-$padded",
                    manufacturingDate = if (isExpired) now.minus(800, ChronoUnit.DAYS) else now.minus((20 + idx).toLong(), ChronoUnit.DAYS),
                    expiryDate = if (isExpired) now.minus((10 + idx % 40).toLong(), ChronoUnit.DAYS) else now.plus((200 + idx * 3).toLong(), ChronoUnit.DAYS),
                    status = status,
                    scanCount = ((idx * 7) % 120).toLong()
                )
            }
        }

        var added = 0
        for (batch in desiredBatches) {
            if (!existingByNumber.containsKey(batch.batchNumber) &&
                !batchRepository.existsByVerificationCode(batch.verificationCode)
            ) {
                val saved = batchRepository.save(batch)
                existingByNumber[saved.batchNumber] = saved
                added++
            }
        }
        if (added > 0) {
            logger.info("Seeded $added new test batches (total: ${existingByNumber.size}).")
        }
        return existingByNumber
    }

    private fun seedAlerts() {
        val existingTitles = alertRepository.findAll().map { it.title }.toSet()

        val desiredAlerts = listOf(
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
            ),
            Alert(
                title = "Recall Notice: Hydrocortisone Cream 1% (BATCH-HYD-601)",
                message = "DermaCare Pharma recalled batch BATCH-HYD-601 due to inconsistent active ingredient potency. Return unused tubes to your pharmacy.",
                severity = "critical",
                isActive = true
            ),
            Alert(
                title = "Counterfeit Alert: Cetirizine 10mg (BATCH-CET-701)",
                message = "Multiple mismatched blister packs detected for Cetirizine 10mg batch BATCH-CET-701. Verify QR codes before purchase.",
                severity = "warning",
                isActive = true
            )
        )

        var added = 0
        for (alert in desiredAlerts) {
            if (!existingTitles.contains(alert.title)) {
                alertRepository.save(alert)
                added++
            }
        }
        if (added > 0) {
            logger.info("Seeded $added new public alerts.")
        }
    }

    private fun seedReports(users: Map<String, User>) {
        if (reportRepository.count() > 0) return

        val testUserId = users["user@mediscan.com"]?.id ?: users.values.first().id!!
        val harviId = users["harvi@mediscan.com"]?.id ?: testUserId

        val reports = listOf(
            Report(
                user = testUserId,
                medicineName = "Cetirizine 10mg",
                batchNumber = "BATCH-CET-701",
                storeName = "City Care Medical Store, Ahmedabad",
                description = "Blister pack font looks smudged and holographic seal is peeling off.",
                status = "pending"
            ),
            Report(
                user = harviId,
                medicineName = "Lisinopril 10mg",
                batchNumber = "BATCH-LIS-SUS",
                storeName = "HealthPlus Pharmacy, Surat",
                description = "QR code failed to match printed batch number on outer carton.",
                status = "valid",
                adminNotes = "Confirmed counterfeit packaging. Batch flagged as suspicious."
            ),
            Report(
                user = testUserId,
                medicineName = "Paracetamol 500mg",
                batchNumber = "BATCH-PCM-001",
                storeName = "Apollo Wellness Mart",
                description = "Checked outer box seal; minor scuffing during transit.",
                status = "rejected",
                adminNotes = "Verified genuine batch; minor transit wear only."
            )
        )

        reportRepository.saveAll(reports)
        logger.info("Seeded ${reports.size} sample counterfeit reports.")
    }

    private fun seedScans(users: Map<String, User>, batches: Map<String, Batch>) {
        if (scanRepository.count() > 0) return

        val testUserId = users["user@mediscan.com"]?.id ?: users.values.first().id!!
        val harviId = users["harvi@mediscan.com"]?.id ?: testUserId

        val scans = listOf(
            Scan(
                user = testUserId,
                batch = batches["BATCH-PCM-001"]?.id,
                scannedCode = "MED-PCM-2024-01",
                result = "genuine",
                deviceInfo = "Android Test Device"
            ),
            Scan(
                user = testUserId,
                batch = batches["BATCH-AZI-301"]?.id,
                scannedCode = "MED-AZI-2025-01",
                result = "genuine",
                deviceInfo = "Android Test Device"
            ),
            Scan(
                user = harviId,
                batch = batches["BATCH-AMX-REC"]?.id,
                scannedCode = "MED-AMX-REC-99",
                result = "suspicious",
                deviceInfo = "Android Test Device"
            ),
            Scan(
                user = harviId,
                batch = batches["BATCH-PCM-EXP"]?.id,
                scannedCode = "MED-PCM-EXP-01",
                result = "expired",
                deviceInfo = "Android Test Device"
            ),
            Scan(
                user = testUserId,
                batch = null,
                scannedCode = "FAKE-UNREGISTERED-999",
                result = "not_found",
                deviceInfo = "Android Test Device"
            )
        )

        scanRepository.saveAll(scans)
        logger.info("Seeded ${scans.size} sample verification scans.")
    }
}
