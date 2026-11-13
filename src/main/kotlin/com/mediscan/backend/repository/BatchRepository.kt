package com.mediscan.backend.repository

import com.mediscan.backend.model.Batch
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.mongodb.repository.MongoRepository
import org.springframework.data.mongodb.repository.Query
import org.springframework.stereotype.Repository
import java.util.Optional

@Repository
interface BatchRepository : MongoRepository<Batch, String> {
    fun findByBatchNumber(batchNumber: String): Optional<Batch>
    fun findByVerificationCode(verificationCode: String): Optional<Batch>

    @Query("{ '\$or': [ { 'verificationCode': ?0 }, { 'batchNumber': ?0 } ] }")
    fun findByCodeOrBatchNumber(code: String): Optional<Batch>

    fun findByStatus(status: String, pageable: Pageable): Page<Batch>

    @Query("{ 'status': ?0, '\$or': [ { 'batchNumber': { '\$regex': ?1, '\$options': 'i' } }, { 'verificationCode': { '\$regex': ?1, '\$options': 'i' } } ] }")
    fun findByStatusAndSearch(status: String, search: String, pageable: Pageable): Page<Batch>

    @Query("{ '\$or': [ { 'batchNumber': { '\$regex': ?0, '\$options': 'i' } }, { 'verificationCode': { '\$regex': ?0, '\$options': 'i' } } ] }")
    fun findBySearch(search: String, pageable: Pageable): Page<Batch>

    fun countByStatus(status: String): Long
    fun existsByBatchNumber(batchNumber: String): Boolean
    fun existsByVerificationCode(verificationCode: String): Boolean
}
