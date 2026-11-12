package com.mediscan.backend

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication

@SpringBootApplication
class MediScanBackendApplication

fun main(args: Array<String>) {
    runApplication<MediScanBackendApplication>(*args)
}
