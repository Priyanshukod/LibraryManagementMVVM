package com.tejpriya.librarymanagement.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.tejpriya.librarymanagement.data.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class StudentViewModel(
    private val repository: LibraryRepository,
    private val authRepository: AuthRepository
) : ViewModel() {
    var name = MutableStateFlow("")
    var email = MutableStateFlow("")
    var password = MutableStateFlow("")
    var phone = MutableStateFlow("")
    var age = MutableStateFlow("")
    var seat = MutableStateFlow("")
    var libraryCode = MutableStateFlow("")
    var imageUri = MutableStateFlow<String?>(null)

    private val _libraries = MutableStateFlow<List<LibraryAdmin>>(emptyList())
    val libraries: StateFlow<List<LibraryAdmin>> = _libraries.asStateFlow()

    private val _loading = MutableStateFlow(false)
    val loading: StateFlow<Boolean> = _loading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    private val _registered = MutableStateFlow<Student?>(null)
    val registered: StateFlow<Student?> = _registered.asStateFlow()

    private val _studentProfile = MutableStateFlow<Student?>(null)
    val studentProfile: StateFlow<Student?> = _studentProfile.asStateFlow()

    fun loadProfile(uid: String) {
        viewModelScope.launch {
            _studentProfile.value = repository.getStudent(uid)
        }
    }

    fun loadLibraries() {
        viewModelScope.launch {
            _libraries.value = repository.getAllLibraries()
        }
    }

    fun register() {
        val userName = name.value.trim()
        val userEmail = email.value.trim()
        val userPassword = password.value
        val phoneNum = phone.value.trim()
        val userAge = age.value.toIntOrNull()
        val seatNumber = seat.value.trim()
        val libId = libraryCode.value.trim()

        if (userName.isBlank() || userEmail.isBlank() || userPassword.isBlank() || phoneNum.isBlank() || userAge == null || seatNumber.isBlank() || libId.isBlank()) {
            _error.value = "Please fill all required fields."
            return
        }
        if (userName.length < 3) {
            _error.value = "Name must be at least 3 characters long."
            return
        }
        if (!userEmail.matches(Regex("[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}"))) {
            _error.value = "Please enter a valid email address."
            return
        }
        if (userPassword.length < 6) {
            _error.value = "Password must be at least 6 characters long."
            return
        }
        if (phoneNum.length != 10) {
            _error.value = "Phone number must contain 10 digits."
            return
        }
        if (userAge <= 0) {
            _error.value = "Please enter a valid age."
            return
        }
        viewModelScope.launch {
            _loading.value = true
            _error.value = null
            
            authRepository.signUp(userEmail, userPassword)
                .onSuccess { user ->
                    repository.registerStudent(user.uid, userName, userEmail, phoneNum, userAge, seatNumber, libId, imageUri.value)
                        .onSuccess { _registered.value = it }
                        .onFailure { _error.value = it.message }
                }
                .onFailure { _error.value = it.message }
                
            _loading.value = false
        }
    }
}

class AdminViewModel(
    private val repository: LibraryRepository,
    private val authRepository: AuthRepository
) : ViewModel() {
    private val _students = MutableStateFlow<List<Student>>(emptyList())
    val students: StateFlow<List<Student>> = _students.asStateFlow()

    private val _adminProfile = MutableStateFlow<LibraryAdmin?>(null)
    val adminProfile: StateFlow<LibraryAdmin?> = _adminProfile.asStateFlow()

    private val _query = MutableStateFlow("")
    val query: StateFlow<String> = _query.asStateFlow()

    private val _loading = MutableStateFlow(false)
    val loading: StateFlow<Boolean> = _loading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    fun login(email: String, password: String, onSuccess: () -> Unit) {
        if (email.isBlank() || password.isBlank()) {
            _error.value = "Please enter both email and password."
            return
        }
        viewModelScope.launch {
            _loading.value = true
            _error.value = null
            authRepository.signIn(email.trim(), password)
                .onSuccess { user ->
                    val admin = repository.getAdmin(user.uid)
                    if (admin != null) {
                        _adminProfile.value = admin
                        onSuccess()
                    } else {
                        authRepository.signOut()
                        _error.value = "Access denied. You are not an admin."
                    }
                }
                .onFailure { _error.value = it.message }
            _loading.value = false
        }
    }

    fun register(email: String, password: String, libraryName: String, libraryId: String, onSuccess: () -> Unit) {
        if (email.isBlank() || password.isBlank() || libraryName.isBlank() || libraryId.isBlank()) {
            _error.value = "Please fill all fields."
            return
        }
        viewModelScope.launch {
            _loading.value = true
            _error.value = null
            authRepository.signUp(email.trim(), password)
                .onSuccess { user ->
                    repository.registerAdmin(user.uid, email.trim(), libraryName.trim(), libraryId.trim())
                        .onSuccess {
                            _adminProfile.value = LibraryAdmin(user.uid, email, libraryId, libraryName)
                            onSuccess()
                        }
                        .onFailure { _error.value = it.message }
                }
                .onFailure { _error.value = it.message }
            _loading.value = false
        }
    }

    fun loadStudents() {
        viewModelScope.launch {
            _loading.value = true
            
            // If profile is missing (e.g. on app restart), load it first
            if (_adminProfile.value == null) {
                authRepository.currentUser?.uid?.let { uid ->
                    _adminProfile.value = repository.getAdmin(uid)
                }
            }

            val libId = _adminProfile.value?.libraryId
            if (libId != null) {
                _students.value = repository.getStudents(libId)
            }
            
            _loading.value = false
        }
    }

    fun search(query: String) {
        _query.value = query
        viewModelScope.launch {
            if (_adminProfile.value == null) {
                authRepository.currentUser?.uid?.let { uid ->
                    _adminProfile.value = repository.getAdmin(uid)
                }
            }
            val libId = _adminProfile.value?.libraryId
            if (libId != null) {
                _students.value = repository.searchStudents(query, libId)
            }
        }
    }

    suspend fun getStudent(id: String) = repository.getStudent(id)

    suspend fun updateStudent(student: Student): Result<Student> = repository.updateStudent(student)
}

class PlannerViewModel(private val repository: LibraryRepository) : ViewModel() {
    private val _tasks = MutableStateFlow<List<StudyTask>>(emptyList())
    val tasks: StateFlow<List<StudyTask>> = _tasks.asStateFlow()

    fun load(libraryId: String) {
        viewModelScope.launch { _tasks.value = repository.getStudyTasks(libraryId) }
    }
}

class AppViewModelFactory(
    private val repository: LibraryRepository,
    private val authRepository: AuthRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return when {
            modelClass.isAssignableFrom(StudentViewModel::class.java) ->
                StudentViewModel(repository, authRepository) as T
            modelClass.isAssignableFrom(AdminViewModel::class.java) ->
                AdminViewModel(repository, authRepository) as T
            modelClass.isAssignableFrom(PlannerViewModel::class.java) ->
                PlannerViewModel(repository) as T
            modelClass.isAssignableFrom(AuthViewModel::class.java) ->
                AuthViewModel(authRepository) as T
            else -> throw IllegalArgumentException("Unknown ViewModel: ${modelClass.name}")
        }
    }
}
