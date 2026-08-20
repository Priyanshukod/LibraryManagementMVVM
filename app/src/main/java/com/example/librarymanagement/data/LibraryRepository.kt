package com.example.librarymanagement.data

import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

interface LibraryRepository {
    suspend fun registerStudent(
        name: String,
        email: String,
        phone: String,
        age: Int,
        seatNumber: String,
        imageUri: String?
    ): Result<Student>

    suspend fun loginAdmin(email: String, password: String): Result<Boolean>
    suspend fun getStudents(): List<Student>
    suspend fun getStudent(id: String): Student?
    suspend fun updateStudent(student: Student): Result<Student>
    suspend fun searchStudents(query: String): List<Student>
    suspend fun getStudyTasks(): List<StudyTask>
}

class InMemoryLibraryRepository : LibraryRepository {
    private val students = mutableListOf(
        Student("1", "Tejasvini Priya", "tejasvini.priya@gmail.com", "9876543210", 21, "23", joinedAt = "17 May 2026, 10:30 AM"),
        Student("2", "Rahul Sharma", "rahul.sharma@gmail.com", "9123456780", 22, "24", joinedAt = "18 May 2026, 09:15 AM"),
        Student("3", "Ananya Patil", "ananya.patil@gmail.com", "9988776655", 20, "25", joinedAt = "19 May 2026, 11:20 AM"),
        Student("4", "Siddharth Rao", "siddharth.rao@gmail.com", "9001122334", 23, "26", joinedAt = "20 May 2026, 08:40 AM"),
        Student("5", "Kavya Desai", "kavya.desai@gmail.com", "9898989898", 21, "27", joinedAt = "21 May 2026, 10:00 AM")
    )

    override suspend fun registerStudent(
        name: String, email: String, phone: String, age: Int,
        seatNumber: String, imageUri: String?
    ): Result<Student> {
        delay(500)
        if (students.any { it.phone == phone || it.email.equals(email, true) || it.seatNumber == seatNumber }) {
            return Result.failure(IllegalArgumentException("Phone, email or seat number already exists."))
        }
        val student = Student(
            id = UUID.randomUUID().toString(),
            name = name, email = email, phone = phone, age = age,
            seatNumber = seatNumber, imageUri = imageUri,
            joinedAt = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(Date())
        )
        students.add(0, student)
        return Result.success(student)
    }

    override suspend fun loginAdmin(email: String, password: String): Result<Boolean> {
        delay(400)
        // Demo credentials. Replace this repository with Firebase/REST authentication.
        return if (email == "admin@library.com" && password == "admin123") {
            Result.success(true)
        } else Result.failure(IllegalArgumentException("Invalid admin email or password."))
    }

    override suspend fun getStudents(): List<Student> {
        delay(250)
        return students.toList()
    }

    override suspend fun getStudent(id: String): Student? = students.find { it.id == id }

    override suspend fun updateStudent(student: Student): Result<Student> {
        delay(400)
        val index = students.indexOfFirst { it.id == student.id }
        if (index == -1) return Result.failure(IllegalArgumentException("Student not found."))
        students[index] = student
        return Result.success(student)
    }

    override suspend fun searchStudents(query: String): List<Student> {
        delay(150)
        if (query.isBlank()) return students.toList()
        val q = query.trim().lowercase()
        return students.filter {
            it.name.lowercase().contains(q) ||
            it.email.lowercase().contains(q) ||
            it.phone.contains(q) ||
            it.seatNumber.contains(q)
        }
    }

    override suspend fun getStudyTasks(): List<StudyTask> = listOf(
        StudyTask("1", "Maths - Practice Set", "Mathematics", "10:00 AM", "11:00 AM"),
        StudyTask("2", "Physics - Chapter 5", "Physics", "12:00 PM", "01:00 PM"),
        StudyTask("3", "Chemistry - Notes Revision", "Chemistry", "04:00 PM", "05:00 PM"),
        StudyTask("4", "English Reading", "English", "06:00 PM", "07:00 PM")
    )
}
