package ru.nto.team

import jakarta.persistence.Id
import org.springframework.data.jpa.repository.JpaRepository
import java.time.LocalDateTime

// TODO: extend JpaRepository only after the corresponding JPA model is connected.
// These interfaces are intentionally not active Spring Data repositories yet.
interface StaffRepository : JpaRepository<Staff, Long> {
    fun findByCode(code: String): Staff?
}

interface PassRequestRepository : JpaRepository<PassRequest, Long> {
    fun findByHostOrderByValidFromAscIdAsc(host: Staff): List<PassRequest>

    fun findByHostAndStatusOrderByValidFromAscIdAsc(
        host: Staff,
        status: RequestStatus,
    ): List<PassRequest>

    fun findByIdAndHost_Code(id: Long, code: String): PassRequest?

    fun existsByHostAndPhoneAndStatusInAndValidFromLessThanAndValidToGreaterThan(
        host: Staff,
        phone: String?,
        status: Collection<RequestStatus>,
        validTo: LocalDateTime?,
        validFrom: LocalDateTime?,
        ): Boolean
}