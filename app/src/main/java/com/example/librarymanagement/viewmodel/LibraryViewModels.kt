package com.example.librarymanagement.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.librarymanagement.data.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class StudentViewModel(private val repository: LibraryRepository) : ViewModel() {
    var name = MutableStateFlow("")
    var email = MutableStateFlow("")
    var phone = MutableStateFlow("")
    var age = MutableStateFlow("")
    var seat = MutableStateFlow("")
    var imageUri = MutableStateFlow<String?>(null)

    private val _loading = MutableStateFlow(false)
    val loading: StateFlow<Boolean> = _loading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    private val _registered = MutableStateFlow<Student?>(null)
    val registered: StateFlow<Student?> = _registered.asStateFlow()

    fun register() {
        val n = name.value.trim()
        val e = email.value.trim()
        val p = phone.value.trim()
        val a = age.value.toIntOrNull()
        val s = seat.value.trim()
        if (n.isBlank() || e.isBlank() || p.isBlank() || a == null || s.isBlank()) {
            _error.value = "Please fill all required fields."
            return
        }
        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(e).matches()) {
            _error.value = "Please enter a valid email address."
            return
        }
        if (p.length != 10) {
            _error.value = "Phone number must contain 10 digits."
            return
        }
        viewModelScope.launch {
            _loading.value = true
            _error.value = null
            repository.registerStudent(n, e, p, a, s, imageUri.value)
                .onSuccess { _registered.value = it }
                .onFailure { _error.value = it.message }
            _loading.value = false
        }
    }
}

class AdminViewModel(private val repository: LibraryRepository) : ViewModel() {
    private val _students = MutableStateFlow<List<Student>>(emptyList())
    val students: StateFlow<List<Student>> = _students.asStateFlow()

    private val _query = MutableStateFlow("")
    val query: StateFlow<String> = _query.asStateFlow()

    private val _loading = MutableStateFlow(false)
    val loading: StateFlow<Boolean> = _loading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    fun login(email: String, password: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _loading.value = true
            _error.value = null
            repository.loginAdmin(email.trim(), password)
                .onSuccess { onSuccess() }
                .onFailure { _error.value = it.message }
            _loading.value = false
        }
    }

    fun loadStudents() {
        viewModelScope.launch {
            _loading.value = true
            _students.value = repository.getStudents()
            _loading.value = false
        }
    }

    fun search(query: String) {
        _query.value = query
        viewModelScope.launch { _students.value = repository.searchStudents(query) }
    }

    suspend fun getStudent(id: String) = repository.getStudent(id)

    suspend fun updateStudent(student: Student): Result<Student> = repository.updateStudent(student)
}

class PlannerViewModel(private val repository: LibraryRepository) : ViewModel() {
    private val _tasks = MutableStateFlow<List<StudyTask>>(emptyList())
    val tasks: StateFlow<List<StudyTask>> = _tasks.asStateFlow()

    fun load() {
        viewModelScope.launch { _tasks.value = repository.getStudyTasks() }
    }
}

class AppViewModelFactory(private val repository: LibraryRepository) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return when {
            modelClass.isAssignableFrom(StudentViewModel::class.java) ->
                StudentViewModel(repository) as T
            modelClass.isAssignableFrom(AdminViewModel::class.java) ->
                AdminViewModel(repository) as T
            modelClass.isAssignableFrom(PlannerViewModel::class.java) ->
                PlannerViewModel(repository) as T
            else -> throw IllegalArgumentException("Unknown ViewModel: ${modelClass.name}")
        }
    }
}
