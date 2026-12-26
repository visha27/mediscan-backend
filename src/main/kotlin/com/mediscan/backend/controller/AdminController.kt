package com.mediscan.backend.controller

import com.mediscan.backend.dto.*
import com.mediscan.backend.model.Alert
import com.mediscan.backend.model.Batch
import com.mediscan.backend.model.Medicine
import com.mediscan.backend.model.Report
import com.mediscan.backend.security.UserPrincipal
import com.mediscan.backend.service.*
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/admin")
class AdminController(
    private val adminStatsService: AdminStatsService,
    private val medicineService: MedicineService,
    private val batchService: BatchService,
    private val reportService: ReportService,
    private val alertService: AlertService
) {

    // --- Statistics ---
    @GetMapping("/stats")
    fun getStats(): ResponseEntity<ApiResponse<DashboardStatsDto>> {
        val stats = adminStatsService.getDashboardStats()
        return ResponseEntity.ok(
            ApiResponse(
                success = true,
                data = stats
            )
        )
    }

    // --- Medicines CRUD ---
    @GetMapping("/medicines")
    fun getMedicines(
        @RequestParam(defaultValue = "1") page: Int,
        @RequestParam(defaultValue = "10") limit: Int,
        @RequestParam(required = false) search: String?
    ): ResponseEntity<PaginatedResponse<Medicine>> {
        val medicinePage = medicineService.getMedicines(page, limit, search)
        return ResponseEntity.ok(
            PaginatedResponse(
                success = true,
                data = medicinePage.content,
                pagination = PaginationMeta(
                    page = page,
                    limit = limit,
                    total = medicinePage.totalElements,
                    totalPages = medicinePage.totalPages
                )
            )
        )
    }

    @PostMapping("/medicines")
    fun createMedicine(@Valid @RequestBody request: MedicineCreateRequest): ResponseEntity<ApiResponse<Medicine>> {
        val created = medicineService.createMedicine(request)
        return ResponseEntity.status(HttpStatus.CREATED).body(
            ApiResponse(
                success = true,
                message = "Medicine formulation created successfully",
                data = created
            )
        )
    }

    @PostMapping("/medicines/bulk")
    fun bulkCreateMedicines(
        @RequestParam(defaultValue = "500") count: Int
    ): ResponseEntity<ApiResponse<Map<String, Int>>> {
        val inserted = medicineService.bulkCreateSampleMedicines(count)
        return ResponseEntity.status(HttpStatus.CREATED).body(
            ApiResponse(
                success = true,
                message = "$inserted medicines added successfully",
                data = mapOf("inserted" to inserted)
            )
        )
    }

    @PutMapping("/medicines/{id}")
    fun updateMedicine(
        @PathVariable id: String,
        @RequestBody request: MedicineUpdateRequest
    ): ResponseEntity<ApiResponse<Medicine>> {
        val updated = medicineService.updateMedicine(id, request)
        return ResponseEntity.ok(
            ApiResponse(
                success = true,
                message = "Medicine updated successfully",
                data = updated
            )
        )
    }

    @DeleteMapping("/medicines/{id}")
    fun deleteMedicine(@PathVariable id: String): ResponseEntity<ApiResponse<Nothing>> {
        medicineService.deleteMedicine(id)
        return ResponseEntity.ok(
            ApiResponse(
                success = true,
                message = "Medicine formulation deactivated"
            )
        )
    }

    // --- Batches CRUD ---
    @GetMapping("/batches")
    fun getBatches(
        @RequestParam(defaultValue = "1") page: Int,
        @RequestParam(defaultValue = "10") limit: Int,
        @RequestParam(required = false) status: String?,
        @RequestParam(required = false) search: String?
    ): ResponseEntity<PaginatedResponse<BatchWithMedicine>> {
        val batchPage = batchService.getBatches(page, limit, status, search)
        return ResponseEntity.ok(
            PaginatedResponse(
                success = true,
                data = batchPage.content,
                pagination = PaginationMeta(
                    page = page,
                    limit = limit,
                    total = batchPage.totalElements,
                    totalPages = batchPage.totalPages
                )
            )
        )
    }

    @PostMapping("/batches")
    fun createBatch(@Valid @RequestBody request: BatchCreateRequest): ResponseEntity<ApiResponse<Batch>> {
        val created = batchService.createBatch(request)
        return ResponseEntity.status(HttpStatus.CREATED).body(
            ApiResponse(
                success = true,
                message = "Batch registered successfully",
                data = created
            )
        )
    }

    @PutMapping("/batches/{id}")
    fun updateBatch(
        @PathVariable id: String,
        @RequestBody request: BatchUpdateRequest
    ): ResponseEntity<ApiResponse<Batch>> {
        val updated = batchService.updateBatch(id, request)
        return ResponseEntity.ok(
            ApiResponse(
                success = true,
                message = "Batch updated successfully",
                data = updated
            )
        )
    }

    @PatchMapping("/batches/{id}/status")
    fun updateBatchStatus(
        @PathVariable id: String,
        @Valid @RequestBody request: BatchStatusRequest
    ): ResponseEntity<ApiResponse<Batch>> {
        val updated = batchService.updateStatus(id, request.status)
        return ResponseEntity.ok(
            ApiResponse(
                success = true,
                message = "Batch status updated to ${request.status}",
                data = updated
            )
        )
    }

    // --- Reports Management ---
    @GetMapping("/reports")
    fun getReports(
        @RequestParam(defaultValue = "1") page: Int,
        @RequestParam(defaultValue = "10") limit: Int,
        @RequestParam(required = false) status: String?
    ): ResponseEntity<PaginatedResponse<EnrichedReport>> {
        val reportPage = reportService.getAllReports(page, limit, status)
        return ResponseEntity.ok(
            PaginatedResponse(
                success = true,
                data = reportPage.content,
                pagination = PaginationMeta(
                    page = page,
                    limit = limit,
                    total = reportPage.totalElements,
                    totalPages = reportPage.totalPages
                )
            )
        )
    }

    @PatchMapping("/reports/{id}/status")
    fun updateReportStatus(
        @PathVariable id: String,
        @Valid @RequestBody request: ReportStatusRequest
    ): ResponseEntity<ApiResponse<Report>> {
        val updated = reportService.updateReportStatus(id, request.status, request.adminNotes)
        return ResponseEntity.ok(
            ApiResponse(
                success = true,
                message = "Report status updated to ${request.status}",
                data = updated
            )
        )
    }

    // --- Alerts Management ---
    @GetMapping("/alerts")
    fun getAlerts(): ResponseEntity<ApiResponse<List<Alert>>> {
        val alerts = alertService.getAllAlerts()
        return ResponseEntity.ok(
            ApiResponse(
                success = true,
                data = alerts
            )
        )
    }

    @PostMapping("/alerts")
    fun createAlert(
        @AuthenticationPrincipal principal: UserPrincipal,
        @Valid @RequestBody request: AlertCreateRequest
    ): ResponseEntity<ApiResponse<Alert>> {
        val created = alertService.createAlert(principal.id, request)
        return ResponseEntity.status(HttpStatus.CREATED).body(
            ApiResponse(
                success = true,
                message = "Alert published successfully",
                data = created
            )
        )
    }

    @PutMapping("/alerts/{id}")
    fun updateAlert(
        @PathVariable id: String,
        @RequestBody request: AlertUpdateRequest
    ): ResponseEntity<ApiResponse<Alert>> {
        val updated = alertService.updateAlert(id, request)
        return ResponseEntity.ok(
            ApiResponse(
                success = true,
                message = "Alert updated successfully",
                data = updated
            )
        )
    }

    @DeleteMapping("/alerts/{id}")
    fun deleteAlert(@PathVariable id: String): ResponseEntity<ApiResponse<Nothing>> {
        alertService.deleteAlert(id)
        return ResponseEntity.ok(
            ApiResponse(
                success = true,
                message = "Alert removed successfully"
            )
        )
    }
}
