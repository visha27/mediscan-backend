package com.mediscan.backend.controller

import com.mediscan.backend.dto.ApiResponse
import com.mediscan.backend.dto.ReportCreateRequest
import com.mediscan.backend.model.Report
import com.mediscan.backend.security.UserPrincipal
import com.mediscan.backend.service.ReportService
import org.springframework.http.HttpStatus
import org.springframework.http.MediaType
import org.springframework.http.ResponseEntity
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.web.bind.annotation.*
import org.springframework.web.multipart.MultipartFile

@RestController
@RequestMapping("/api/reports")
class ReportController(
    private val reportService: ReportService
) {

    @PostMapping(consumes = [MediaType.MULTIPART_FORM_DATA_VALUE, MediaType.APPLICATION_JSON_VALUE])
    fun createReport(
        @AuthenticationPrincipal principal: UserPrincipal,
        @RequestParam("medicineName") medicineName: String,
        @RequestParam("batchNumber") batchNumber: String,
        @RequestParam("storeName") storeName: String,
        @RequestParam("description") description: String,
        @RequestPart(value = "image", required = false) image: MultipartFile?
    ): ResponseEntity<ApiResponse<Report>> {
        val request = ReportCreateRequest(
            medicineName = medicineName,
            batchNumber = batchNumber,
            storeName = storeName,
            description = description
        )
        val created = reportService.createReport(principal.id, request, image)

        return ResponseEntity.status(HttpStatus.CREATED).body(
            ApiResponse(
                success = true,
                message = "Counterfeit report submitted successfully",
                data = created
            )
        )
    }

    @GetMapping("/my-reports")
    fun getMyReports(
        @AuthenticationPrincipal principal: UserPrincipal
    ): ResponseEntity<ApiResponse<List<Report>>> {
        val reports = reportService.getMyReports(principal.id)
        return ResponseEntity.ok(
            ApiResponse(
                success = true,
                data = reports
            )
        )
    }
}
