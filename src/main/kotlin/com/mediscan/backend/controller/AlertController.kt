package com.mediscan.backend.controller

import com.mediscan.backend.dto.ApiResponse
import com.mediscan.backend.model.Alert
import com.mediscan.backend.service.AlertService
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/alerts")
class AlertController(
    private val alertService: AlertService
) {

    @GetMapping
    fun getActiveAlerts(): ResponseEntity<ApiResponse<List<Alert>>> {
        val alerts = alertService.getActiveAlerts()
        return ResponseEntity.ok(
            ApiResponse(
                success = true,
                data = alerts
            )
        )
    }
}
