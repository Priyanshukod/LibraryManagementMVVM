package com.tejpriya.librarymanagement.data

data class Student(
    val id: String = "",
    val name: String = "",
    val email: String = "",
    val phone: String = "",
    val age: Int = 0,
    val seatNumber: String = "",
    val libraryId: String = "",
    val imageUri: String? = null,
    val joinedAt: String = ""
)

data class StudyTask(
    val id: String = "",
    val title: String = "",
    val subject: String = "",
    val startTime: String = "",
    val endTime: String = "",
    val completed: Boolean = false
)

data class LibraryAdmin(
    val adminId: String = "",
    val email: String = "",
    val libraryId: String = "",
    val libraryName: String = "",
    val role: String = "admin"
)
