package ru.nto.team

import org.springframework.stereotype.Service

@Service
class StaffService(private val staffRepository: StaffRepository) {
    fun profile(code: String): ProfileDto {
        if (!code.matches(Regex("^[A-Za-z0-9]{4}$"))) {
            throw ConstraintViolationException("Invalid code format")
        }
        val staff = staffRepository.findByCode(code) ?: throw StaffNotFoundException(code)

        return ProfileDto(staff.fullName)
    }
}
