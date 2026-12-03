# 📚Library Management with Study Tracker Android App — MVVM

A starter Android project built with **Kotlin + Jetpack Compose + MVVM + Navigation Compose**📑.

## Included flows

### Student
1. Role selection
2. Student registration
3. Name, email, phone, age, seat number
4. Gallery image selection    // In Progress
5. Registration validation
6. Registration success
7. Student dashboard          // In Progress
8. Basic study planner/task list

### Admin
1. Admin login
2. User list
3. Search by name, phone, email, or seat number
4. User details
5. Edit user
6. Update confirmation through navigation

## Demo admin credentials

- Email: `admin@library.com`
- Password: `admin123`

## Architecture

```text
ui/
  LibraryApp.kt
  theme/
viewmodel/
  LibraryViewModels.kt
data/
  Models.kt
  LibraryRepository.kt
```

The UI talks to ViewModels, and ViewModels talk to `LibraryRepository`. The current repository is an in-memory implementation so the project can run immediately without a backend.

## Connecting a real server

Replace `InMemoryLibraryRepository` with an implementation such as:

```kotlin
class ApiLibraryRepository(...) : LibraryRepository {
    // Retrofit / REST API calls
}
```

or a Firebase implementation:

- Firebase Authentication for admin login
- Firestore for student/user records
- Firebase Storage for profile images

The ViewModels and UI do not need to know whether the data comes from memory, REST, or Firebase.

## Important next steps

1. Add a real backend/Firebase.
2. Store student profiles in the server.
3. Upload profile images to cloud storage and store their URL.
4. Add student login/session if required.
5. Add books, issue/return history, notifications, and study-plan CRUD.
6. Add proper admin authorization/security rules.
7. Replace demo admin credentials with secure authentication.
8. Implement camera capture using `TakePicture` with a FileProvider; the current starter uses the gallery picker for both image-selection buttons so it remains dependency-light.

## Import

Open the unzipped folder in Android Studio and let Gradle sync. Use JDK 17.

Package:
`com.tejpriya.librarymanagement`

## Play Store link of the application

'https://play.google.com/store/apps/details?id=com.tejpriya.librarymanagement&pcampaignid=web_share'
