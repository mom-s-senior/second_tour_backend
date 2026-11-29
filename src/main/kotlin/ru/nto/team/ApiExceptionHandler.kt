package ru.nto.team

import org.springframework.http.ResponseEntity
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.*

// TODO: implement domain errors and validation errors. This only makes unfinished routes usable.
class ApiException(val status: Int, message: String) : RuntimeException(message)
class StaffNotFoundException(val code: String) : RuntimeException("Staff with code '$code' not found")
class ConstraintViolationException(message: String) : RuntimeException(message)
class RequestNotFoundException(val id: Long, val code: String?) : RuntimeException("Request not found")
class InvalidStatusException() : RuntimeException("Invalid status")
class RequestValidationException(val errors: Map<String, String>) : RuntimeException("Validation error")
class DuplicateException() : RuntimeException("Duplicate request")
class InvalidStatusTransitionException() : RuntimeException("Invalid status transition")
class DecisionValidationException(val errors: Map<String, String>) : RuntimeException("Validation error")

@RestControllerAdvice
class ApiExceptionHandler {
    @ExceptionHandler(ApiException::class)
    fun unfinished(error: ApiException): ResponseEntity<Map<String, String>> =
        ResponseEntity.status(error.status).body(mapOf("error" to error.message!!))

    @ExceptionHandler(StaffNotFoundException::class)
    fun handleStaffNotFound(error: StaffNotFoundException): ResponseEntity<Map<String, String>> =
        ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(mapOf("error" to error.message!!))

    @ExceptionHandler(ConstraintViolationException::class)
    fun handleValidationError(error: ConstraintViolationException): ResponseEntity<Map<String, String>> =
        ResponseEntity.status(HttpStatus.BAD_REQUEST).body(mapOf("error" to error.message!!))

    @ExceptionHandler(RequestNotFoundException::class)
    fun handleRequestNotFound(error: RequestNotFoundException): ResponseEntity<Map<String, String>> =
        ResponseEntity.status(HttpStatus.NOT_FOUND).body(mapOf("error" to error.message!!))

    @ExceptionHandler(InvalidStatusException::class)
    fun handleInvalidStatus(error: InvalidStatusException): ResponseEntity<Map<String, String>> =
        ResponseEntity.status(HttpStatus.BAD_REQUEST).body(mapOf("error" to error.message!!))

    @ExceptionHandler(RequestValidationException::class)
    fun handleRequestValidationError(error: RequestValidationException):
            ResponseEntity<Map<String, Map<String, String>>> =
        ResponseEntity.status(HttpStatus.BAD_REQUEST).body(mapOf("error" to error.errors!!))

    @ExceptionHandler(DuplicateException::class)
    fun handleDuplicateException(error: DuplicateException): ResponseEntity<Map<String, String>> =
        ResponseEntity.status(HttpStatus.CONFLICT).body(mapOf("error" to error.message!!))

    @ExceptionHandler(InvalidStatusTransitionException::class)
    fun handleInvalidTransition(error: InvalidStatusTransitionException): ResponseEntity<Map<String, String>> =
        ResponseEntity.status(HttpStatus.CONFLICT).body(mapOf("error" to error.message!!))

    @ExceptionHandler(DecisionValidationException::class)
    fun handleDecisionValidationException(error: DecisionValidationException):
            ResponseEntity<Map<String, Map<String, String>>> =
        ResponseEntity.status(HttpStatus.BAD_REQUEST).body(mapOf("error" to error.errors))
}
