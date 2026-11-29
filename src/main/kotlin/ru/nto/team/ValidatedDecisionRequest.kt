package ru.nto.team

data class ValidatedDecisionRequest(
    val status: RequestStatus,
    val comment: String?
)
