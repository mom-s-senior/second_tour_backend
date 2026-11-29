package ru.nto.team

import com.fasterxml.jackson.annotation.JsonFormat
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.Pattern
import jakarta.validation.constraints.Size
import java.time.LocalDateTime

// TODO: implement the exact response DTOs from specification §5.5 (Long IDs, null fields, dates).
class ProfileDto(
    val id: Long,
    val fullName: String
)

class RequestListDto(
    val id: Long,
    val fullName: String,
    @field:JsonFormat("yyyy-MM-dd'T'HH:mm:ss ") val validFrom: LocalDateTime,
    @field:JsonFormat("yyyy-MM-dd'T'HH:mm:ss ") val validTo: LocalDateTime,
    val status: RequestStatus
)

class RequestDetailsDto(
    val id: Long,
    val fullName: String?,
    val phone: String?,
    val organization: String?,
    val purpose: String?,
    @field:JsonFormat("yyyy-MM-dd'T'HH:mm:ss")
    val validFrom: LocalDateTime,
    @field:JsonFormat("yyyy-MM-dd'T'HH:mm:ss")
    val validTo: LocalDateTime,
    val status: RequestStatus,
    val comment: String?,
    @field:JsonFormat("yyyy-MM-dd'T'HH:mm:ss")
    val createdAt: LocalDateTime,
    @field:JsonFormat("yyyy-MM-dd'T'HH:mm:ss")
    val updatedAt: LocalDateTime
)