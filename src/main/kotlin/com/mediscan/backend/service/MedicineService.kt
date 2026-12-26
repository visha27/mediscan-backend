package com.mediscan.backend.service

import com.mediscan.backend.dto.MedicineCreateRequest
import com.mediscan.backend.dto.MedicineUpdateRequest
import com.mediscan.backend.model.Medicine
import com.mediscan.backend.repository.MedicineRepository
import org.springframework.data.domain.Page
import org.springframework.data.domain.PageRequest
import org.springframework.data.domain.Sort
import org.springframework.stereotype.Service
import java.time.Instant

@Service
class MedicineService(
    private val medicineRepository: MedicineRepository
) {

    fun getMedicines(page: Int, limit: Int, search: String?): Page<Medicine> {
        val pageable = PageRequest.of(page - 1, limit, Sort.by(Sort.Direction.DESC, "createdAt"))

        return if (!search.isNullOrBlank()) {
            medicineRepository.searchMedicines(search.trim(), pageable)
        } else {
            medicineRepository.findByIsActiveTrue(pageable)
        }
    }

    fun getMedicineById(id: String): Medicine {
        return medicineRepository.findById(id)
            .orElseThrow { IllegalArgumentException("Medicine not found with id: $id") }
    }

    fun createMedicine(request: MedicineCreateRequest): Medicine {
        val medicine = Medicine(
            name = request.name.trim(),
            genericName = request.genericName.trim(),
            composition = request.composition.trim(),
            manufacturer = request.manufacturer.trim(),
            category = request.category.trim(),
            description = request.description?.trim() ?: "",
            isActive = true
        )
        return medicineRepository.save(medicine)
    }

    fun updateMedicine(id: String, request: MedicineUpdateRequest): Medicine {
        val existing = getMedicineById(id)

        val updated = existing.copy(
            name = request.name?.trim() ?: existing.name,
            genericName = request.genericName?.trim() ?: existing.genericName,
            composition = request.composition?.trim() ?: existing.composition,
            manufacturer = request.manufacturer?.trim() ?: existing.manufacturer,
            category = request.category?.trim() ?: existing.category,
            description = request.description?.trim() ?: existing.description,
            isActive = request.isActive ?: existing.isActive,
            updatedAt = Instant.now()
        )

        return medicineRepository.save(updated)
    }

    fun deleteMedicine(id: String) {
        val existing = getMedicineById(id)
        val deactivated = existing.copy(isActive = false, updatedAt = Instant.now())
        medicineRepository.save(deactivated)
    }

    fun bulkCreateSampleMedicines(count: Int): Int {
        val safeCount = count.coerceIn(1, 1000)
        val baseTemplates = listOf(
            Triple("Paracetamol", "Acetaminophen", "Tablet"),
            Triple("Amoxicillin", "Amoxicillin Trihydrate", "Capsule"),
            Triple("Metformin", "Metformin Hydrochloride", "Tablet"),
            Triple("Azithromycin", "Azithromycin Dihydrate", "Tablet"),
            Triple("Omeprazole", "Omeprazole Magnesium", "Capsule"),
            Triple("Cetirizine", "Cetirizine Hydrochloride", "Tablet"),
            Triple("Ibuprofen", "Ibuprofen USP", "Tablet"),
            Triple("Ciprofloxacin", "Ciprofloxacin HCl", "Tablet"),
            Triple("Dextromethorphan Syrup", "Dextromethorphan HBr", "Syrup"),
            Triple("Insulin Glargine", "Insulin Glargine rDNA", "Injection"),
            Triple("Hydrocortisone Cream", "Hydrocortisone Acetate", "Topical"),
            Triple("Vitamin D3 Drops", "Cholecalciferol", "Other")
        )
        val strengths = listOf("50mg", "100mg", "200mg", "250mg", "500mg", "10mg/5ml", "1%")
        val manufacturers = listOf(
            "Apex Health Pharma",
            "BioCure Laboratories",
            "Zenith Pharmaceuticals",
            "MedVantage Healthcare",
            "DermaCare Pharma",
            "NovaLife Sciences"
        )

        val existingCount = medicineRepository.count()
        val medicines = (1..safeCount).map { idx ->
            val template = baseTemplates[(idx - 1) % baseTemplates.size]
            val strength = strengths[(idx - 1) % strengths.size]
            val manufacturer = manufacturers[(idx - 1) % manufacturers.size]
            val seq = existingCount + idx
            Medicine(
                name = "${template.first} $strength #$seq",
                genericName = template.second,
                composition = "${template.second} IP $strength",
                manufacturer = manufacturer,
                category = template.third,
                description = "Bulk-registered ${template.third.lowercase()} formulation (#$seq) for testing.",
                isActive = true
            )
        }

        medicineRepository.saveAll(medicines)
        return medicines.size
    }
}
