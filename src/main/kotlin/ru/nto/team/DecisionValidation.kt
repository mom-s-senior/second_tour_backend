package ru.nto.team

object DecisionValidation {
    fun validate(body: DecisionBody): ValidatedDecisionRequest{
        val errors = mutableMapOf<String, String>()

        val status = body.status?.trim()
        val comment = body.comment?.trim()

        if (status !in listOf("APPROVED", "REJECTED")) {
            errors["status"] = "Invalid status"
        }

        if (status == "REJECTED") {
            if (comment.isNullOrBlank()) {
                errors["comment"] = "Required field"
            } else if (comment.length !in 1..500) {
                errors["comment"] = "Invalid length"
            }
        }

        if (errors.isNotEmpty()) {
            throw DecisionValidationException(errors)
        }

        return ValidatedDecisionRequest(
            status = RequestStatus.valueOf(status!!),
            comment = if (status == "REJECTED") comment else null
        )
    }
}