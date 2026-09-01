package com.tejpriya.librarymanagement.data

import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

interface LibraryRepository {
    suspend fun registerStudent(
        uid: String,
        name: String,
        email: String,
        phone: String,
        age: Int,
        seatNumber: String,
        libraryId: String,
        imageUri: String?
    ): Result<Student>

    suspend fun loginAdmin(email: String, password: String): Result<Boolean>
    suspend fun isAdmin(uid: String): Boolean
    suspend fun getAdmin(uid: String): LibraryAdmin?
    suspend fun getAllLibraries(): List<LibraryAdmin>
    suspend fun registerAdmin(uid: String, email: String, libraryName: String, libraryId: String): Result<Boolean>
    suspend fun getStudents(libraryId: String): List<Student>
    suspend fun getStudent(id: String): Student?
    suspend fun updateStudent(student: Student): Result<Student>
    suspend fun searchStudents(query: String, libraryId: String): List<Student>
    suspend fun getStudyTasks(libraryId: String): List<StudyTask>
}

class FirestoreLibraryRepository(private val db: FirebaseFirestore = FirebaseFirestore.getInstance()) : LibraryRepository {
    private val usersCollection = db.collection("users")
    private val librariesCollection = db.collection("libraries")

    override suspend fun registerStudent(
        uid: String, name: String, email: String, phone: String, age: Int,
        seatNumber: String, libraryId: String, imageUri: String?
    ): Result<Student> {
        return try {
            val student = Student(
                id = uid,
                name = name, email = email, phone = phone, age = age,
                seatNumber = seatNumber, libraryId = libraryId, imageUri = imageUri,
                joinedAt = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(Date())
            )
            usersCollection.document(student.id).set(student).await()
            Result.success(student)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun loginAdmin(email: String, password: String): Result<Boolean> {
        return Result.success(true)
    }

    override suspend fun isAdmin(uid: String): Boolean {
        return try {
            val doc = librariesCollection.document(uid).get().await()
            doc.exists()
        } catch (e: Exception) {
            false
        }
    }

    override suspend fun getAdmin(uid: String): LibraryAdmin? {
        return try {
            librariesCollection.document(uid).get().await().toObject(LibraryAdmin::class.java)
        } catch (e: Exception) {
            null
        }
    }

    override suspend fun getAllLibraries(): List<LibraryAdmin> {
        return try {
            librariesCollection.get().await().toObjects(LibraryAdmin::class.java)
        } catch (e: Exception) {
            emptyList()
        }
    }

    override suspend fun registerAdmin(uid: String, email: String, libraryName: String, libraryId: String): Result<Boolean> {
        return try {
            val adminData = LibraryAdmin(
                adminId = uid,
                email = email,
                libraryName = libraryName,
                libraryId = libraryId,
                role = "admin"
            )
            librariesCollection.document(uid).set(adminData).await()
            Result.success(true)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getStudents(libraryId: String): List<Student> {
        return try {
            usersCollection.whereEqualTo("libraryId", libraryId).get().await().toObjects(Student::class.java)
        } catch (e: Exception) {
            emptyList()
        }
    }

    override suspend fun getStudent(id: String): Student? {
        return try {
            usersCollection.document(id).get().await().toObject(Student::class.java)
        } catch (e: Exception) {
            null
        }
    }

    override suspend fun updateStudent(student: Student): Result<Student> {
        return try {
            usersCollection.document(student.id).set(student).await()
            Result.success(student)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun searchStudents(query: String, libraryId: String): List<Student> {
        val students = getStudents(libraryId)
        if (query.isBlank()) return students
        val q = query.trim().lowercase()
        return students.filter {
            it.name.lowercase().contains(q) ||
            it.email.lowercase().contains(q) ||
            it.phone.contains(q) ||
            it.seatNumber.contains(q)
        }
    }

    override suspend fun getStudyTasks(libraryId: String): List<StudyTask> {
        return try {
            db.collection("libraries").document(libraryId).collection("tasks").get().await().toObjects(StudyTask::class.java)
        } catch (e: Exception) {
            listOf(
                StudyTask("1", "Maths - Practice Set", "Mathematics", "10:00 AM", "11:00 AM"),
                StudyTask("2", "Physics - Chapter 5", "Physics", "12:00 PM", "01:00 PM")
            )
        }
    }
}

class InMemoryLibraryRepository : LibraryRepository {
    private val students = mutableListOf<Student>()

    override suspend fun registerStudent(
        uid: String, name: String, email: String, phone: String, age: Int,
        seatNumber: String, libraryId: String, imageUri: String?
    ): Result<Student> {
        val student = Student(uid, name, email, phone, age, seatNumber, libraryId, imageUri, joinedAt = "Today")
        students.add(student)
        return Result.success(student)
    }

    override suspend fun loginAdmin(email: String, password: String): Result<Boolean> = Result.success(true)
    override suspend fun isAdmin(uid: String): Boolean = true
    override suspend fun getAdmin(uid: String): LibraryAdmin? = LibraryAdmin(uid, "admin@test.com", "L1", "Lib 1")
    override suspend fun getAllLibraries(): List<LibraryAdmin> = listOf(LibraryAdmin("uid", "admin@test.com", "L1", "Lib 1"))
    override suspend fun registerAdmin(uid: String, email: String, libraryName: String, libraryId: String): Result<Boolean> = Result.success(true)
    override suspend fun getStudents(libraryId: String): List<Student> = students.filter { it.libraryId == libraryId }
    override suspend fun getStudent(id: String): Student? = students.find { it.id == id }
    override suspend fun updateStudent(student: Student): Result<Student> = Result.success(student)
    override suspend fun searchStudents(query: String, libraryId: String): List<Student> = students.filter { it.libraryId == libraryId }
    override suspend fun getStudyTasks(libraryId: String): List<StudyTask> = emptyList()
}
