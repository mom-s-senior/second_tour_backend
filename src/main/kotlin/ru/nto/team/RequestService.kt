package ru.nto.team

import jakarta.transaction.Transactional
import org.springframework.stereotype.Service
import java.time.Clock
import java.time.LocalDateTime

@Service
class RequestService(private val staffRepository: StaffRepository, private val passRequestRepository: PassRequestRepository, val clock: Clock) {
    private fun validateCode(code: String) {
        if (!code.matches(Regex("^[A-Za-z0-9]{4}$"))) {
            throw ApiException(400, "Invalid code format")
        }
    }

    fun list(code: String, status: String?): List<RequestListDto> {
        validateCode(code)
        val staff = staffRepository.findByCode(code) ?: throw StaffNotFoundException(code)

        val requests = if (status == null) {
            passRequestRepository.findByHostOrderByValidFromAscIdAsc(staff)
        } else {
            val requestStatus = if (RequestStatus.entries.any { it.name == status }) {
                RequestStatus.valueOf(status)
            } else {
                throw InvalidStatusException()
            }
            passRequestRepository.findByHostAndStatusOrderByValidFromAscIdAsc(staff, requestStatus)
        }

        return requests.map { request ->
            RequestListDto(
                request.id,
                request.fullName,
                request.validFrom,
                request.validTo,
                request.status
            )
        }
    }

    fun details(code: String, id: Long): RequestDetailsDto {
        validateCode(code)

        staffRepository.findByCode(code)
            ?: throw StaffNotFoundException(code)

        val request = passRequestRepository.findByIdAndHost_Code(id, code)
            ?: throw RequestNotFoundException(id, code)

        return RequestDetailsDto(
            request.id,
            request.fullName,
            request.phone,
            request.organization,
            request.purpose,
            request.validFrom,
            request.validTo,
            request.status,
            request.comment,
            request.createdAt,
            request.updatedAt
        )
    }
    @Transactional
    fun create(code: String, body: CreateRequestBody): RequestDetailsDto {
        validateCode(code)
        val staff = staffRepository.findByCode(code) ?: throw StaffNotFoundException(code)
        val validated = RequestValidation.validate(body)
        val now = LocalDateTime.now(clock)

        if (validated.validFrom.isBefore(now)) {
            throw RequestValidationException(mapOf("validFrom" to "Must be in past"))
        }

        val duplicate = passRequestRepository
            .existsByHostAndPhoneAndStatusInAndValidFromLessThanAndValidToGreaterThan(
            host = staff,
            phone = validated.phone,
            status = listOf(RequestStatus.PENDING, RequestStatus.APPROVED),
            validTo = validated.validTo,
            validFrom = validated.validFrom
        )

        if (duplicate) {
            throw DuplicateException()
        }

        val request = PassRequest(
            host = staff,
            fullName = validated.fullName,
            phone = validated.phone,
            organization = validated.organization,
            purpose = validated.purpose,
            validFrom = validated.validFrom,
            validTo = validated.validTo,
            status = RequestStatus.PENDING,
            comment = null,
            createdAt = now.withNano(0),
            updatedAt = now.withNano(0)
        )

        val saved: PassRequest = passRequestRepository.save(request)

        return RequestDetailsDto(
            saved.id,
            saved.fullName,
            saved.phone,
            saved.organization,
            saved.purpose,
            saved.validFrom,
            saved.validTo,
            saved.status,
            saved.comment,
            saved.createdAt,
            saved.updatedAt
        )
    }
    @Transactional
    fun cancel(code: String, id: Long): RequestDetailsDto{
        validateCode(code)

        staffRepository.findByCode(code)
            ?: throw StaffNotFoundException(code)

        val request = passRequestRepository.findByIdAndHost_Code(id, code)
            ?: throw RequestNotFoundException(id, code)

        if (request.status != RequestStatus.PENDING) {
            throw InvalidStatusTransitionException()
        }

        request.status = RequestStatus.CANCELLED
        request.updatedAt = LocalDateTime.now(clock).withNano(0)

        val saved = passRequestRepository.save(request)

        return RequestDetailsDto(
            saved.id,
            saved.fullName,
            saved.phone,
            saved.organization,
            saved.purpose,
            saved.validFrom,
            saved.validTo,
            saved.status,
            saved.comment,
            saved.createdAt,
            saved.updatedAt
        )
    }
    @Transactional
    fun decide(id: Long, body: DecisionBody): RequestDetailsDto {
        val request = passRequestRepository.findById(id).orElseThrow { RequestNotFoundException(id, null) }
        val validated = DecisionValidation.validate(body)

        if (request.status != RequestStatus.PENDING) {
            throw InvalidStatusTransitionException()
        }

        request.status = validated.status
        request.comment = validated.comment
        request.updatedAt = LocalDateTime.now(clock).withNano(0)

        val saved = passRequestRepository.save(request)

        return RequestDetailsDto(
            saved.id,
            saved.fullName,
            saved.phone,
            saved.organization,
            saved.purpose,
            saved.validFrom,
            saved.validTo,
            saved.status,
            saved.comment,
            saved.createdAt,
            saved.updatedAt
        )
    }
}
