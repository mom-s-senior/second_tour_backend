package ru.nto.team

data class ValidatedCreateResponse(
    val fullName: String,
    val phone: String,
    val organization: String,
    val purpose: String,
    val validFrom: String,
    val validTo: String
)
