@file:OptIn(ExperimentalMaterial3Api::class)
package com.tejpriya.librarymanagement.ui

import androidx.compose.material3.ExperimentalMaterial3Api
import android.net.Uri
import android.util.Patterns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import com.tejpriya.librarymanagement.data.*
import com.tejpriya.librarymanagement.viewmodel.*
import kotlinx.coroutines.launch

private val Blue = Color(0xFF1258D8)
private val libraryRepository = FirestoreLibraryRepository()
private val authRepository = FirebaseAuthRepository()
private val factory = AppViewModelFactory(libraryRepository, authRepository)

private object Routes {
    const val ROLE = "role"
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val REGISTER_SUCCESS = "register_success"
    const val STUDENT_HOME = "student_home"
    const val ADMIN_LOGIN = "admin_login"
    const val ADMIN_REGISTER = "admin_register"
    const val USERS = "users"
    const val USER_DETAILS = "user_details"
    const val EDIT_USER = "edit_user"
}

@Composable
fun LibraryApp() {
    val nav = rememberNavController()
    val authVm: AuthViewModel = viewModel(factory = factory)
    val user by authVm.user.collectAsState()

    LaunchedEffect(user) {
        if (user != null) {
            val admin = libraryRepository.getAdmin(user?.uid ?: "")
            if (admin != null) {
                nav.navigate(Routes.USERS) {
                    popUpTo(Routes.ROLE) { inclusive = true }
                }
            } else {
                // If not admin, check if student profile exists
                val student = libraryRepository.getStudent(user?.uid ?: "")
                if (student != null) {
                    nav.navigate(Routes.STUDENT_HOME) {
                        popUpTo(Routes.ROLE) { inclusive = true }
                    }
                }
            }
        }
    }

    NavHost(navController = nav, startDestination = Routes.ROLE) {
        composable(Routes.ROLE) {
            RoleScreen(
                onStudent = { nav.navigate(Routes.LOGIN) },
                onAdmin = { nav.navigate(Routes.ADMIN_LOGIN) }
            )
        }
        composable(Routes.LOGIN) {
            LoginScreen(
                vm = authVm,
                onSignUp = { nav.navigate(Routes.REGISTER) },
                onLoginSuccess = { 
                    // Redirect will be handled by LaunchedEffect above
                },
                onBack = { nav.popBackStack() }
            )
        }
        composable(Routes.REGISTER) {
            val vm: StudentViewModel = viewModel(factory = factory)
            RegisterScreen(vm, onBack = { nav.popBackStack() }) {
                nav.navigate(Routes.REGISTER_SUCCESS) { popUpTo(Routes.REGISTER) { inclusive = true } }
            }
        }
        composable(Routes.REGISTER_SUCCESS) {
            SuccessScreen("Registration Successful!", "Your profile has been created successfully. You can now access your dashboard.") {
                nav.navigate(Routes.STUDENT_HOME) { popUpTo(Routes.ROLE) { inclusive = true } }
            }
        }

        composable(Routes.LOGIN) {
            LoginScreen(
                vm = authVm,
                onSignUp = { nav.navigate(Routes.REGISTER) },
                onLoginSuccess = {
                    // FIXED: Now correctly navigates to Student Home
                    nav.navigate(Routes.STUDENT_HOME) {
                        popUpTo(Routes.ROLE) { inclusive = true }
                    }
                },
                onBack = { nav.popBackStack() }
            )
        }

        composable(Routes.STUDENT_HOME) {
            val studentVm: StudentViewModel = viewModel(factory = factory)
            val plannerVm: PlannerViewModel = viewModel(factory = factory)
            StudentHomeScreen(studentVm, plannerVm, authVm, onSignOut = {
                nav.navigate(Routes.ROLE) { popUpTo(0) }
            })
        }
        composable(Routes.ADMIN_LOGIN) {
            val vm: AdminViewModel = viewModel(factory = factory)
            AdminLoginScreen(
                vm = vm,
                onBack = { nav.popBackStack() },
                onSignUp = { nav.navigate(Routes.ADMIN_REGISTER) },
                onSuccess = {
                    nav.navigate(Routes.USERS) { popUpTo(Routes.ADMIN_LOGIN) { inclusive = true } }
                }
            )
        }
        composable(Routes.ADMIN_REGISTER) {
            val vm: AdminViewModel = viewModel(factory = factory)
            AdminRegisterScreen(vm, onBack = { nav.popBackStack() }) {
                nav.navigate(Routes.USERS) { popUpTo(Routes.ROLE) { inclusive = true } }
            }
        }
        composable(Routes.USERS) {
            val vm: AdminViewModel = viewModel(factory = factory)
            UsersScreen(vm, authVm, onBack = { nav.navigate(Routes.ROLE) { popUpTo(0) } }, onSignOut = {
                nav.navigate(Routes.ROLE) { popUpTo(0) }
            }) { id ->
                nav.navigate("${Routes.USER_DETAILS}/$id")
            }
        }
        composable(
            "${Routes.USER_DETAILS}/{id}",
            arguments = listOf(navArgument("id") { type = NavType.StringType })
        ) { entry ->
            val id = entry.arguments?.getString("id").orEmpty()
            val vm: AdminViewModel = viewModel(factory = factory)
            UserDetailsScreen(vm, id, onBack = { nav.popBackStack() }) {
                nav.navigate("${Routes.EDIT_USER}/$id")
            }
        }
        composable(
            "${Routes.EDIT_USER}/{id}",
            arguments = listOf(navArgument("id") { type = NavType.StringType })
        ) { entry ->
            val id = entry.arguments?.getString("id").orEmpty()
            val vm: AdminViewModel = viewModel(factory = factory)
            EditUserScreen(vm, id, onBack = { nav.popBackStack() }) {
                nav.popBackStack()
            }
        }
    }
}

@Composable
private fun RoleScreen(onStudent: () -> Unit, onAdmin: () -> Unit) {
    Scaffold { pad ->
        Column(
            Modifier.fillMaxSize().padding(pad).padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(Icons.Default.MenuBook, null, Modifier.size(88.dp), tint = Blue)
            Spacer(Modifier.height(16.dp))
            Text("Library Management", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, color = Blue)
            Text("Smart Library. Better Learning.", color = Color.Gray)
            Spacer(Modifier.height(12.dp))
            Text("Choose your role to continue")
            Spacer(Modifier.height(24.dp))
            RoleButton(Icons.Default.School, "I am a Student", onStudent)
            Spacer(Modifier.height(14.dp))
            RoleButton(Icons.Default.AdminPanelSettings, "I am an Admin", onAdmin)
        }
    }
}

@Composable
private fun RoleButton(icon: androidx.compose.ui.graphics.vector.ImageVector, title: String, onClick: () -> Unit) {
    OutlinedButton(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().height(64.dp),
        shape = RoundedCornerShape(14.dp)
    ) {
        Icon(icon, null)
        Spacer(Modifier.width(12.dp))
        Text(title, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun RegisterScreen(vm: StudentViewModel, onBack: () -> Unit, onSuccess: () -> Unit) {
    val name by vm.name.collectAsState()
    val email by vm.email.collectAsState()
    val password by vm.password.collectAsState()
    val phone by vm.phone.collectAsState()
    val age by vm.age.collectAsState()
    val seat by vm.seat.collectAsState()
    val libCode by vm.libraryCode.collectAsState()
    val libraries by vm.libraries.collectAsState()
    val imageUri by vm.imageUri.collectAsState()
    val loading by vm.loading.collectAsState()
    val error by vm.error.collectAsState()
    val registered by vm.registered.collectAsState()

    var expanded by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) { vm.loadLibraries() }
    LaunchedEffect(registered) { if (registered != null) onSuccess() }

    val gallery = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        vm.imageUri.value = uri?.toString()
    }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Student Registration") }, navigationIcon = { IconButton(onBack) { Icon(Icons.Default.ArrowBack, null) } }) }
    ) { pad ->
        LazyColumn(Modifier.fillMaxSize().padding(pad).padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            item {
                Spacer(Modifier.height(8.dp))
                Field("Full Name", name) { vm.name.value = it }
                Field("Email ID", email, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)) { vm.email.value = it }
                OutlinedTextField(
                    value = password,
                    onValueChange = { vm.password.value = it },
                    label = { Text("Create Password") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation()
                )
                Field("Phone Number", phone, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone)) { vm.phone.value = it }
                Field("Age", age, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)) { vm.age.value = it }
                
                // Library Dropdown
                ExposedDropdownMenuBox(
                    expanded = expanded,
                    onExpandedChange = { expanded = !expanded }
                ) {
                    val selectedLibrary = libraries.find { it.libraryId == libCode }
                    OutlinedTextField(
                        value = if (selectedLibrary != null) "${selectedLibrary.libraryName} (${selectedLibrary.libraryId})" else "Select Library",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Select Library") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                        modifier = Modifier.menuAnchor().fillMaxWidth()
                    )
                    ExposedDropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false }
                    ) {
                        libraries.forEach { lib ->
                            DropdownMenuItem(
                                text = { Text("${lib.libraryName} (${lib.libraryId})") },
                                onClick = {
                                    vm.libraryCode.value = lib.libraryId
                                    expanded = false
                                }
                            )
                        }
                    }
                }

                Field("Seat Number", seat) { vm.seat.value = it }
                Spacer(Modifier.height(4.dp))
                Text("Profile Image", fontWeight = FontWeight.SemiBold)
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(onClick = { gallery.launch("image/*") }, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Default.PhotoLibrary, null); Spacer(Modifier.width(6.dp)); Text(if (imageUri == null) "Gallery" else "Selected")
                    }
                    OutlinedButton(onClick = { gallery.launch("image/*") }, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Default.CameraAlt, null); Spacer(Modifier.width(6.dp)); Text("Camera")
                    }
                }
                if (error != null) {
                    Spacer(Modifier.height(6.dp))
                    Text(error.orEmpty(), color = MaterialTheme.colorScheme.error)
                }
                Spacer(Modifier.height(8.dp))
                Button(onClick = vm::register, enabled = !loading, modifier = Modifier.fillMaxWidth().height(52.dp)) {
                    if (loading) CircularProgressIndicator(Modifier.size(20.dp), color = Color.White)
                    else Text("Submit")
                }
                Spacer(Modifier.height(20.dp))
            }
        }
    }
}

@Composable
private fun Field(
    label: String,
    value: String,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    onValueChange: (String) -> Unit
) {
    OutlinedTextField(
        value,
        onValueChange,
        label = { Text(label) },
        modifier = Modifier.fillMaxWidth(),
        singleLine = true,
        keyboardOptions = keyboardOptions
    )
}

@Composable
private fun SuccessScreen(title: String, message: String, onContinue: () -> Unit) {
    Column(Modifier.fillMaxSize().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
        Icon(Icons.Default.CheckCircle, null, Modifier.size(100.dp), tint = Color(0xFF22B573))
        Spacer(Modifier.height(18.dp))
        Text(title, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        Text(message, color = Color.Gray)
        Spacer(Modifier.height(30.dp))
        Button(onClick = onContinue, modifier = Modifier.fillMaxWidth().height(52.dp)) { Text("Go to Dashboard") }
    }
}

@Composable
private fun StudentHomeScreen(studentVm: StudentViewModel, plannerVm: PlannerViewModel, authVm: AuthViewModel, onSignOut: () -> Unit) {
    val tasks by plannerVm.tasks.collectAsState()
    val user by authVm.user.collectAsState()
    val profile by studentVm.studentProfile.collectAsState()
    
    LaunchedEffect(user) {
        user?.uid?.let { studentVm.loadProfile(it) }
    }
    
    LaunchedEffect(profile) {
        profile?.libraryId?.let { plannerVm.load(it) }
    }
    
    Scaffold(
        topBar = { 
            TopAppBar(
                title = { Text("Library Dashboard") }, 
                navigationIcon = { Icon(Icons.Default.Menu, null, Modifier.padding(start = 16.dp)) },
                actions = {
                    IconButton(onClick = { 
                        authVm.signOut()
                        onSignOut()
                    }) {
                        Icon(Icons.Default.Logout, "Sign Out")
                    }
                }
            ) 
        },
        bottomBar = { NavigationBar { NavigationBarItem(true, {}, { Icon(Icons.Default.Home, null) }, label = { Text("Home") }); NavigationBarItem(false, {}, { Icon(Icons.Default.MenuBook, null) }, label = { Text("Books") }); NavigationBarItem(false, {}, { Icon(Icons.Default.CalendarMonth, null) }, label = { Text("Planner") }); NavigationBarItem(false, {}, { Icon(Icons.Default.Person, null) }, label = { Text("Profile") }) } }
    ) { pad ->
        LazyColumn(Modifier.fillMaxSize().padding(pad).padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            item {
                Text("Hello, ${profile?.name ?: user?.email?.substringBefore("@") ?: "Student"} 👋", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                Text("Library: ${profile?.libraryId ?: "Default"}", color = Color.Gray)
            }
            item {
                Card(colors = CardDefaults.cardColors(containerColor = Color(0xFFF3F7FF)), modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(18.dp)) {
                        Text("Today's Plan", fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(8.dp))
                        Text("2 / ${tasks.size} Tasks Completed")
                        Spacer(Modifier.height(8.dp))
                        LinearProgressIndicator(progress = { if (tasks.isEmpty()) 0f else 2f / tasks.size }, modifier = Modifier.fillMaxWidth())
                    }
                }
            }
            item {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    DashboardTile("My Study Plan", Icons.Default.MenuBook, Modifier.weight(1f))
                    DashboardTile("My Books", Icons.Default.Book, Modifier.weight(1f))
                    DashboardTile("Profile", Icons.Default.Person, Modifier.weight(1f))
                }
            }
            item { Text("Upcoming Tasks", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold) }
            items(tasks) { task ->
                Card(Modifier.fillMaxWidth()) {
                    Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(task.completed, {})
                        Column(Modifier.weight(1f)) {
                            Text(task.title, fontWeight = FontWeight.SemiBold)
                            Text("${task.startTime} - ${task.endTime}", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                        }
                        Icon(Icons.Default.ChevronRight, null)
                    }
                }
            }
        }
    }
}

@Composable
private fun DashboardTile(title: String, icon: androidx.compose.ui.graphics.vector.ImageVector, modifier: Modifier) {
    Card(modifier.height(95.dp)) {
        Column(modifier.padding(8.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            Icon(icon, null, tint = Blue)
            Spacer(Modifier.height(4.dp))
            Text(title, style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
private fun AdminLoginScreen(vm: AdminViewModel, onBack: () -> Unit, onSignUp: () -> Unit, onSuccess: () -> Unit) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    val loading by vm.loading.collectAsState()
    val error by vm.error.collectAsState()
    Scaffold(topBar = { TopAppBar(title = { Text("Admin Login") }, navigationIcon = { IconButton(onBack) { Icon(Icons.Default.ArrowBack, null) } }) }) { pad ->
        Column(Modifier.fillMaxSize().padding(pad).padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            Icon(Icons.Default.AccountCircle, null, Modifier.size(90.dp), tint = Blue)
            Spacer(Modifier.height(20.dp))
            Field("Email ID", email, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)) { email = it }
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(password, { password = it }, label = { Text("Password") }, visualTransformation = PasswordVisualTransformation(), modifier = Modifier.fillMaxWidth(), singleLine = true)
            if (error != null) { Spacer(Modifier.height(8.dp)); Text(error.orEmpty(), color = MaterialTheme.colorScheme.error) }
            Spacer(Modifier.height(22.dp))
            Button(onClick = { vm.login(email, password, onSuccess) }, enabled = !loading, modifier = Modifier.fillMaxWidth().height(52.dp)) {
                if (loading) CircularProgressIndicator(Modifier.size(20.dp), color = Color.White) else Text("Login")
            }
            Spacer(Modifier.height(16.dp))
            TextButton(onClick = onSignUp) { Text("New Admin? Create Library Account") }
        }
    }
}

@Composable
private fun AdminRegisterScreen(vm: AdminViewModel, onBack: () -> Unit, onSuccess: () -> Unit) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var libName by remember { mutableStateOf("") }
    var libId by remember { mutableStateOf("") }
    val loading by vm.loading.collectAsState()
    val error by vm.error.collectAsState()

    Scaffold(topBar = { TopAppBar(title = { Text("Admin Registration") }, navigationIcon = { IconButton(onBack) { Icon(Icons.Default.ArrowBack, null) } }) }) { pad ->
        Column(Modifier.fillMaxSize().padding(pad).padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            Icon(Icons.Default.AdminPanelSettings, null, Modifier.size(80.dp), tint = Blue)
            Spacer(Modifier.height(16.dp))
            Field("Library Name", libName) { libName = it }
            Spacer(Modifier.height(8.dp))
            Field("Library Unique Code", libId) { libId = it }
            Spacer(Modifier.height(8.dp))
            Field("Email ID", email, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)) { email = it }
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(password, { password = it }, label = { Text("Create Password") }, visualTransformation = PasswordVisualTransformation(), modifier = Modifier.fillMaxWidth(), singleLine = true)
            
            if (error != null) {
                Spacer(Modifier.height(8.dp));
                Text(error.orEmpty(), color = MaterialTheme.colorScheme.error)
            }

            Spacer(Modifier.height(22.dp))
            Button(onClick = { vm.register(email, password, libName, libId, onSuccess) },
                enabled = !loading, modifier = Modifier.fillMaxWidth().height(52.dp)) {
                if (loading) CircularProgressIndicator(Modifier.size(20.dp), color = Color.White) else Text("Register Admin")
            }
        }
    }
}

@Composable
private fun UsersScreen(vm: AdminViewModel, authVm: AuthViewModel, onBack: () -> Unit, onSignOut: () -> Unit, onUser: (String) -> Unit) {
    val students by vm.students.collectAsState()
    val query by vm.query.collectAsState()
    val admin by vm.adminProfile.collectAsState()
    
    LaunchedEffect(Unit) { vm.loadStudents() }
    
    Scaffold(
        topBar = { 
            TopAppBar(
                title = { Text(admin?.libraryName ?: "Users") }, 
                navigationIcon = { IconButton(onBack) { Icon(Icons.Default.Menu, null) } }, 
                actions = { 
                    IconButton(onClick = { 
                        authVm.signOut()
                        onSignOut()
                    }) { 
                        Icon(Icons.Default.Logout, "Sign Out") 
                    } 
                }
            ) 
        }
    ) { pad ->
        Column(Modifier.fillMaxSize().padding(pad).padding(16.dp)) {
            OutlinedTextField(query, vm::search, modifier = Modifier.fillMaxWidth(), singleLine = true, placeholder = { Text("Search by name, phone, email or seat no.") }, leadingIcon = { Icon(Icons.Default.Search, null) })
            Spacer(Modifier.height(10.dp))
            Text("${students.size} user(s) found in ${admin?.libraryName}", color = Color.Gray, style = MaterialTheme.typography.bodySmall)
            Spacer(Modifier.height(6.dp))
            LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                items(students) { student ->
                    Card(Modifier.fillMaxWidth().clickable { onUser(student.id) }) {
                        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Avatar(student.name)
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text(student.name, fontWeight = FontWeight.Bold)
                                Text("Seat: ${student.seatNumber}", style = MaterialTheme.typography.bodySmall, color = Blue)
                                Text("Phone: ${student.phone}", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                            }
                            Icon(Icons.Default.ChevronRight, null)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun Avatar(name: String) {
    Box(Modifier.size(52.dp).clip(CircleShape).background(Color(0xFFE7EDF8)), contentAlignment = Alignment.Center) {
        Text(name.take(1).uppercase(), color = Blue, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun UserDetailsScreen(vm: AdminViewModel, id: String, onBack: () -> Unit, onEdit: () -> Unit) {
    var student by remember { mutableStateOf<Student?>(null) }
    LaunchedEffect(id) { student = vm.getStudent(id) }
    Scaffold(topBar = { TopAppBar(title = { Text("User Details") }, navigationIcon = { IconButton(onBack) { Icon(Icons.Default.ArrowBack, null) } }) }) { pad ->
        student?.let { s ->
            Column(Modifier.fillMaxSize().padding(pad).padding(20.dp)) {
                Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                    Avatar(s.name)
                    Spacer(Modifier.height(8.dp))
                    Text(s.name, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Text("Seat Number: ${s.seatNumber}", color = Blue, fontWeight = FontWeight.SemiBold)
                }
                Spacer(Modifier.height(20.dp))
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        DetailRow(Icons.Default.Email, "Email ID", s.email)
                        DetailRow(Icons.Default.Phone, "Phone Number", s.phone)
                        DetailRow(Icons.Default.Person, "Age", s.age.toString())
                        DetailRow(Icons.Default.EventSeat, "Seat Number", s.seatNumber)
                        DetailRow(Icons.Default.CalendarMonth, "Joined On", s.joinedAt)
                    }
                }
                Spacer(Modifier.weight(1f))
                Button(onClick = onEdit, modifier = Modifier.fillMaxWidth().height(52.dp)) { Text("Edit User") }
            }
        } ?: Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
    }
}

@Composable
private fun DetailRow(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, value: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, null, tint = Blue, modifier = Modifier.size(22.dp))
        Spacer(Modifier.width(12.dp))
        Column {
            Text(label, style = MaterialTheme.typography.labelSmall, color = Color.Gray)
            Text(value, fontWeight = FontWeight.Medium)
        }
    }
}

@Composable
private fun EditUserScreen(vm: AdminViewModel, id: String, onBack: () -> Unit, onSaved: () -> Unit) {
    var student by remember { mutableStateOf<Student?>(null) }
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var age by remember { mutableStateOf("") }
    var seat by remember { mutableStateOf("") }
    var saving by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(id) {
        student = vm.getStudent(id)
        student?.let {
            name = it.name; email = it.email; phone = it.phone
            age = it.age.toString(); seat = it.seatNumber
        }
    }

    Scaffold(topBar = { TopAppBar(title = { Text("Edit User") }, navigationIcon = { IconButton(onBack) { Icon(Icons.Default.ArrowBack, null) } }) }) { pad ->
        Column(Modifier.fillMaxSize().padding(pad).padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            student?.let { s ->
                Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) { Avatar(s.name) }
                Field("Full Name", name) { name = it }
                Field("Email ID", email, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)) { email = it }
                Field("Phone Number", phone, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone)) { phone = it }
                Field("Age", age, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)) { age = it }
                Field("Seat Number", seat) { seat = it }
                if (error != null) Text(error.orEmpty(), color = MaterialTheme.colorScheme.error)
                Spacer(Modifier.weight(1f))
                Button(
                    onClick = {
                        val trimmedName = name.trim()
                        val trimmedEmail = email.trim()
                        val trimmedPhone = phone.trim()
                        val ageInt = age.toIntOrNull()
                        val trimmedSeat = seat.trim()

                        if (trimmedName.isEmpty() || trimmedEmail.isEmpty() || trimmedPhone.isEmpty() || ageInt == null || trimmedSeat.isEmpty()) {
                            error = "Please fill all required fields."
                            return@Button
                        }
                        if (trimmedName.length < 3) {
                            error = "Name must be at least 3 characters long."
                            return@Button
                        }
                        if (!Patterns.EMAIL_ADDRESS.matcher(trimmedEmail).matches()) {
                            error = "Please enter a valid email address."
                            return@Button
                        }
                        if (trimmedPhone.length != 10) {
                            error = "Phone number must be 10 digits."
                            return@Button
                        }
                        if (ageInt <= 0) {
                            error = "Please enter a valid age."
                            return@Button
                        }

                        val updated = s.copy(
                            name = trimmedName,
                            email = trimmedEmail,
                            phone = trimmedPhone,
                            age = ageInt,
                            seatNumber = trimmedSeat
                        )
                        scope.launch {
                            saving = true
                            vm.updateStudent(updated).onSuccess { onSaved() }.onFailure { error = it.message }
                            saving = false
                        }
                    },
                    enabled = !saving,
                    modifier = Modifier.fillMaxWidth().height(52.dp)
                ) { if (saving) CircularProgressIndicator(Modifier.size(20.dp), color = Color.White) else Text("Update") }
            } ?: Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
        }
    }
}

@Composable
private fun LoginScreen(vm: AuthViewModel, onSignUp: () -> Unit, onLoginSuccess: () -> Unit, onBack: () -> Unit) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    val loading by vm.loading.collectAsState()
    val error by vm.error.collectAsState()
    val user by vm.user.collectAsState()

    LaunchedEffect(user) { if (user != null) onLoginSuccess() }

    Scaffold(topBar = { TopAppBar(title = { Text("Login") }, navigationIcon = { IconButton(onBack) { Icon(Icons.Default.ArrowBack, null) } }) }) { pad ->
        Column(Modifier.fillMaxSize().padding(pad).padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            Icon(Icons.Default.Lock, null, Modifier.size(90.dp), tint = Blue)
            Spacer(Modifier.height(20.dp))
            Field("Email ID", email, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)) { email = it }
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(password, { password = it }, label = { Text("Password") }, visualTransformation = PasswordVisualTransformation(), modifier = Modifier.fillMaxWidth(), singleLine = true)
            if (error != null) { Spacer(Modifier.height(8.dp)); Text(error.orEmpty(), color = MaterialTheme.colorScheme.error) }
            Spacer(Modifier.height(22.dp))
            Button(onClick = { vm.signIn(email, password) }, enabled = !loading, modifier = Modifier.fillMaxWidth().height(52.dp)) {
                if (loading) CircularProgressIndicator(Modifier.size(20.dp), color = Color.White) else Text("Login")
            }
            Spacer(Modifier.height(16.dp))
            TextButton(onClick = onSignUp) { Text("Don't have an account? Sign Up") }
        }
    }
}
