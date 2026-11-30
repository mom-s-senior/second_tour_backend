package ru.nto.team

import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException
import java.time.format.ResolverStyle

object RequestValidation {
    private val formatter = DateTimeFormatter
        .ofPattern("uuuu-MM-dd'T'HH:mm:ss")
        .withResolverStyle(ResolverStyle.STRICT)

    fun validate(body: CreateRequestBody, now: LocalDateTime): ValidatedCreateRequest {
        val errors = mutableMapOf<String, String>()

        val fullName = body.fullName?.trim()
        val phone = body.phone?.trim()
        val organization = body.organization
            ?.trim()
            ?.takeIf { it.isNotEmpty() }
        val purpose = body.purpose?.trim()

        val validFrom = parseDate(body.validFrom?.trim(), "validFrom", errors)
        val validTo = parseDate(body.validTo?.trim(), "validTo", errors)

        if (validFrom != null && validFrom.isBefore(now)) {
            errors["validFrom"] = "Must not be in the past"
        }

        if (validFrom != null && validTo != null) {
            if (validFrom.toLocalDate() != validTo.toLocalDate()) {
                errors["validTo"] = "Must be on the same day as validFrom"
            } else if (!validTo.isAfter(validFrom)) {
                errors["validTo"] = "Must be later than validFrom"
            }
        }

        if (fullName.isNullOrBlank()) {
            errors["fullName"] = "Required field"
        } else if (fullName.length !in 5..150) {
            errors["fullName"] = "Invalid length"
        }

        if (phone.isNullOrBlank()) {
            errors["phone"] = "Required field"
        } else if (!phone.matches(Regex("^\\+7[0-9]{10}$"))) {
            errors["phone"] = "Invalid form"
        }

        if (organization != null && organization.length > 150) {
            errors["organization"] = "Invalid length"
        }

        if (purpose.isNullOrBlank()) {
            errors["purpose"] = "Required field"
        } else if (purpose.length !in 5..200) {
            errors["purpose"] = "Invalid length"
        }

        if (errors.isNotEmpty()) {
            throw RequestValidationException(errors)
        }

        return ValidatedCreateRequest(
            fullName!!,
            phone!!,
            organization,
            purpose!!,
            validFrom!!,
            validTo!!
        )
    }

    private fun parseDate(
        value: String?,
        field: String,
        errors: MutableMap<String, String>
    ): LocalDateTime? {
        if (value.isNullOrBlank()) {
            errors[field] = "Required field"
            return null
        }

        return try {
            LocalDateTime.parse(value, formatter)
        } catch (e: DateTimeParseException) {
            errors[field] = "Invalid date format"
            null
        }
    }
}