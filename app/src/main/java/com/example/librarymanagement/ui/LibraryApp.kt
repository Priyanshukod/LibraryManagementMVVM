@file:OptIn(ExperimentalMaterial3Api::class)
package com.example.librarymanagement.ui

import androidx.compose.material3.ExperimentalMaterial3Api
import android.net.Uri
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import com.example.librarymanagement.data.*
import com.example.librarymanagement.viewmodel.*
import kotlinx.coroutines.launch

private val Blue = Color(0xFF1258D8)
private val factory = AppViewModelFactory(InMemoryLibraryRepository())

private object Routes {
    const val ROLE = "role"
    const val REGISTER = "register"
    const val REGISTER_SUCCESS = "register_success"
    const val STUDENT_HOME = "student_home"
    const val ADMIN_LOGIN = "admin_login"
    const val USERS = "users"
    const val USER_DETAILS = "user_details"
    const val EDIT_USER = "edit_user"
}

@Composable
fun LibraryApp() {
    val nav = rememberNavController()
    NavHost(navController = nav, startDestination = Routes.ROLE) {
        composable(Routes.ROLE) {
            RoleScreen(
                onStudent = { nav.navigate(Routes.REGISTER) },
                onAdmin = { nav.navigate(Routes.ADMIN_LOGIN) }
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
        composable(Routes.STUDENT_HOME) {
            val vm: PlannerViewModel = viewModel(factory = factory)
            StudentHomeScreen(vm)
        }
        composable(Routes.ADMIN_LOGIN) {
            val vm: AdminViewModel = viewModel(factory = factory)
            AdminLoginScreen(vm, onBack = { nav.popBackStack() }) {
                nav.navigate(Routes.USERS) { popUpTo(Routes.ADMIN_LOGIN) { inclusive = true } }
            }
        }
        composable(Routes.USERS) {
            val vm: AdminViewModel = viewModel(factory = factory)
            UsersScreen(vm, onBack = { nav.navigate(Routes.ROLE) { popUpTo(0) } }) { id ->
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
    val phone by vm.phone.collectAsState()
    val age by vm.age.collectAsState()
    val seat by vm.seat.collectAsState()
    val imageUri by vm.imageUri.collectAsState()
    val loading by vm.loading.collectAsState()
    val error by vm.error.collectAsState()
    val registered by vm.registered.collectAsState()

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
                Field("Email ID", email) { vm.email.value = it }
                Field("Phone Number", phone) { vm.phone.value = it }
                Field("Age", age) { vm.age.value = it }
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
private fun Field(label: String, value: String, onValueChange: (String) -> Unit) {
    OutlinedTextField(value, onValueChange, label = { Text(label) }, modifier = Modifier.fillMaxWidth(), singleLine = true)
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
private fun StudentHomeScreen(vm: PlannerViewModel) {
    val tasks by vm.tasks.collectAsState()
    LaunchedEffect(Unit) { vm.load() }
    Scaffold(
        topBar = { TopAppBar(title = { Text("Library Dashboard") }, navigationIcon = { Icon(Icons.Default.Menu, null, Modifier.padding(start = 16.dp)) }) },
        bottomBar = { NavigationBar { NavigationBarItem(true, {}, { Icon(Icons.Default.Home, null) }, label = { Text("Home") }); NavigationBarItem(false, {}, { Icon(Icons.Default.MenuBook, null) }, label = { Text("Books") }); NavigationBarItem(false, {}, { Icon(Icons.Default.CalendarMonth, null) }, label = { Text("Planner") }); NavigationBarItem(false, {}, { Icon(Icons.Default.Person, null) }, label = { Text("Profile") }) } }
    ) { pad ->
        LazyColumn(Modifier.fillMaxSize().padding(pad).padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            item {
                Text("Hello, Student 👋", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                Text("Let's plan your studies today!", color = Color.Gray)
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
private fun AdminLoginScreen(vm: AdminViewModel, onBack: () -> Unit, onSuccess: () -> Unit) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    val loading by vm.loading.collectAsState()
    val error by vm.error.collectAsState()
    Scaffold(topBar = { TopAppBar(title = { Text("Admin Login") }, navigationIcon = { IconButton(onBack) { Icon(Icons.Default.ArrowBack, null) } }) }) { pad ->
        Column(Modifier.fillMaxSize().padding(pad).padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            Icon(Icons.Default.AccountCircle, null, Modifier.size(90.dp), tint = Blue)
            Spacer(Modifier.height(20.dp))
            Field("Email ID", email) { email = it }
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(password, { password = it }, label = { Text("Password") }, visualTransformation = PasswordVisualTransformation(), modifier = Modifier.fillMaxWidth(), singleLine = true)
            if (error != null) { Spacer(Modifier.height(8.dp)); Text(error.orEmpty(), color = MaterialTheme.colorScheme.error) }
            Spacer(Modifier.height(22.dp))
            Button(onClick = { vm.login(email, password, onSuccess) }, enabled = !loading, modifier = Modifier.fillMaxWidth().height(52.dp)) {
                if (loading) CircularProgressIndicator(Modifier.size(20.dp), color = Color.White) else Text("Login")
            }
            Spacer(Modifier.height(10.dp))
            Text("Demo: admin@library.com / admin123", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
        }
    }
}

@Composable
private fun UsersScreen(vm: AdminViewModel, onBack: () -> Unit, onUser: (String) -> Unit) {
    val students by vm.students.collectAsState()
    val query by vm.query.collectAsState()
    LaunchedEffect(Unit) { vm.loadStudents() }
    Scaffold(
        topBar = { TopAppBar(title = { Text("Users") }, navigationIcon = { IconButton(onBack) { Icon(Icons.Default.Menu, null) } }, actions = { IconButton({}) { Icon(Icons.Default.Add, null) } }) }
    ) { pad ->
        Column(Modifier.fillMaxSize().padding(pad).padding(16.dp)) {
            OutlinedTextField(query, vm::search, modifier = Modifier.fillMaxWidth(), singleLine = true, placeholder = { Text("Search by name, phone, email or seat no.") }, leadingIcon = { Icon(Icons.Default.Search, null) })
            Spacer(Modifier.height(10.dp))
            Text("${students.size} user(s) found", color = Color.Gray, style = MaterialTheme.typography.bodySmall)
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
                Field("Email ID", email) { email = it }
                Field("Phone Number", phone) { phone = it }
                Field("Age", age) { age = it }
                Field("Seat Number", seat) { seat = it }
                if (error != null) Text(error.orEmpty(), color = MaterialTheme.colorScheme.error)
                Spacer(Modifier.weight(1f))
                Button(
                    onClick = {
                        val updated = s.copy(name = name, email = email, phone = phone, age = age.toIntOrNull() ?: s.age, seatNumber = seat)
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
