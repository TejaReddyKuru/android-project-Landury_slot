package com.example.project_for_ca4.data.model

data class User(
    val uid: String = "",
    val name: String = "",
    val email: String = "",
    val hostelBlock: String = "",
    val roomNumber: String = "",
    val studentId: String = "",
    val role: String = ROLE_STUDENT, // STUDENT or ADMIN
    val profileImage: String = "",
    val createdAt: Long = System.currentTimeMillis()
) {
    companion object {
        const val ROLE_STUDENT = "STUDENT"
        const val ROLE_ADMIN = "ADMIN"
    }

    val isAdmin: Boolean get() = role.uppercase() == ROLE_ADMIN
}
