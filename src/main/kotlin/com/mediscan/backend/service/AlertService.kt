package com.mediscan.backend.service

import com.mediscan.backend.dto.AlertCreateRequest
import com.mediscan.backend.dto.AlertUpdateRequest
import com.mediscan.backend.model.Alert
import com.mediscan.backend.repository.AlertRepository
import org.springframework.stereotype.Service
import java.time.Instant

@Service
class AlertService(
    private val alertRepository: AlertRepository
) {

    fun getActiveAlerts(): List<Alert> {
        return alertRepository.findByIsActiveTrueOrderByCreatedAtDesc()
    }

    fun getAllAlerts(): List<Alert> {
        return alertRepository.findAllByOrderByCreatedAtDesc()
    }

    fun createAlert(adminUserId: String, request: AlertCreateRequest): Alert {
        val validSeverities = listOf("info", "warning", "critical")
        val severity = request.severity.lowercase()
        if (!validSeverities.contains(severity)) {
            throw IllegalArgumentException("Severity must be one of: info, warning, critical")
        }

        val alert = Alert(
            title = request.title.trim(),
            message = request.message.trim(),
            severity = severity,
            isActive = request.isActive,
            createdBy = adminUserId
        )
        return alertRepository.save(alert)
    }

    fun updateAlert(id: String, request: AlertUpdateRequest): Alert {
        val existing = alertRepository.findById(id)
            .orElseThrow { IllegalArgumentException("Alert not found with id: $id") }

        val severity = request.severity?.lowercase() ?: existing.severity
        val validSeverities = listOf("info", "warning", "critical")
        if (!validSeverities.contains(severity)) {
            throw IllegalArgumentException("Severity must be one of: info, warning, critical")
        }

        val updated = existing.copy(
            title = request.title?.trim() ?: existing.title,
            message = request.message?.trim() ?: existing.message,
            severity = severity,
            isActive = request.isActive ?: existing.isActive,
            updatedAt = Instant.now()
        )
        return alertRepository.save(updated)
    }

    fun deleteAlert(id: String) {
        if (!alertRepository.existsById(id)) {
            throw IllegalArgumentException("Alert not found with id: $id")
        }
        alertRepository.deleteById(id)
    }
}
