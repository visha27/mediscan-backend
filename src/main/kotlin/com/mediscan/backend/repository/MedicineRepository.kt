package com.mediscan.backend.repository

import com.mediscan.backend.model.Medicine
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.mongodb.repository.MongoRepository
import org.springframework.data.mongodb.repository.Query
import org.springframework.stereotype.Repository

@Repository
interface MedicineRepository : MongoRepository<Medicine, String> {
    fun findByIsActiveTrue(pageable: Pageable): Page<Medicine>

    @Query("{ '\$or': [ { 'name': { '\$regex': ?0, '\$options': 'i' } }, { 'genericName': { '\$regex': ?0, '\$options': 'i' } }, { 'manufacturer': { '\$regex': ?0, '\$options': 'i' } } ] }")
    fun searchMedicines(query: String, pageable: Pageable): Page<Medicine>
}
