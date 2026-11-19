package com.mediscan.backend.controller

import com.mediscan.backend.dto.ApiResponse
import com.mediscan.backend.model.Medicine
import com.mediscan.backend.service.MedicineService
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/medicines")
class PublicMedicineController(
    private val medicineService: MedicineService
) {

    @GetMapping("/{id}")
    fun getMedicineById(@PathVariable id: String): ResponseEntity<ApiResponse<Medicine>> {
        val medicine = medicineService.getMedicineById(id)
        return ResponseEntity.ok(
            ApiResponse(
                success = true,
                data = medicine
            )
        )
    }
}
