package ru.nto.team

import org.springframework.data.jpa.repository.JpaRepository
import java.time.LocalDateTime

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