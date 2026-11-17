package com.mediscan.backend.controller

import com.mediscan.backend.dto.PaginatedResponse
import com.mediscan.backend.dto.PaginationMeta
import com.mediscan.backend.security.UserPrincipal
import com.mediscan.backend.service.EnrichedScan
import com.mediscan.backend.service.ScanService
import org.springframework.http.ResponseEntity
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/scans")
class ScanController(
    private val scanService: ScanService
) {

    @GetMapping("/history")
    fun getScanHistory(
        @AuthenticationPrincipal principal: UserPrincipal,
        @RequestParam(defaultValue = "1") page: Int,
        @RequestParam(defaultValue = "20") limit: Int
    ): ResponseEntity<PaginatedResponse<EnrichedScan>> {
        val scansPage = scanService.getUserScanHistory(principal.id, page, limit)

        return ResponseEntity.ok(
            PaginatedResponse(
                success = true,
                data = scansPage.content,
                pagination = PaginationMeta(
                    page = page,
                    limit = limit,
                    total = scansPage.totalElements,
                    totalPages = scansPage.totalPages
                )
            )
        )
    }
}
