# School Schedule Manager 🎓

A full-featured Android application designed to help students manage their academic life efficiently. This project demonstrates modern Android development techniques including MVVM architecture, local data persistence with Room, network synchronization with Retrofit, and system-level integration with Broadcast Receivers and Alarms.

## 🚀 Setup Steps

To run this project on your local machine, follow these steps:

1.  **Clone the Repository**: Download or clone the project files to your computer.
2.  **Open in Android Studio**: Launch Android Studio and select "Open," then navigate to the project folder.
3.  **Gradle Sync**: Wait for Android Studio to finish indexing and syncing the Gradle files. (Requires Internet connection).
4.  **SDK Requirements**: Ensure you have the Android SDK for API 34+ installed. The minimum supported version is API 24 (Android 7.0).
5.  **Build & Run**:
    *   Connect an Android device via USB or start an Emulator (Android 13+ is recommended for testing all notification features).
    *   Click the **Run** button (green play icon) in the toolbar.

---

## 🛠 API Reference

### Local Database (Room)
The app uses a Room database named `school_database` with the following entities:
*   **User**: Handles authentication and profile data.
*   **ClassSchedule**: Stores course details, timings, and locations.
*   **Assignment**: Tracks pending tasks and priorities.
*   **Exam**: Manages upcoming exam dates.
*   **StudyMaterial**: Stores links or local file paths for class resources.
*   **NotificationItem**: Keeps a history of triggered reminders.

### Online Sync (Retrofit)
The application uses **Retrofit 2** for REST API interaction.
*   **Base URL**: `https://jsonplaceholder.typicode.com/` (Used for mock synchronization demonstrations).
*   **Endpoint Examples**:
    *   `POST /schedules`: Simulates backing up a local schedule to the cloud.
    *   `POST /assignments`: Simulates syncing tasks across devices.
*   **Interface**: See `com.example.schoolschedulemanager.network.ApiService` for method signatures.

---

## 📱 Usage Instructions

### 1. Authentication
*   **Register**: Create a new account with a unique username and password.
*   **Login**: Use your credentials to access your private workspace.
*   **Data Isolation**: Every piece of data you save is linked to your username. If you logout and log in as another user, your data remains hidden and safe.

### 2. Managing Schedules & Alarms
*   Go to the **Schedule** tab and click the **+** button.
*   Fill in your class details and set a time.
*   **Loud Notifications**: The app will automatically schedule a high-priority alarm. Even if your phone is locked, a full-screen reminder will pop up with sound when the class is starting.

### 3. Study Materials
*   Go to the **Materials** tab.
*   You can add materials by entering a URL or by clicking **Pick File** to upload a document directly from your device.
*   Files are copied to the app's internal storage for permanent offline access.

### 4. Search & Filter
*   Open the sidebar and select **Search & Filter**.
*   Type any keyword to search across **both** your Schedules and Assignments simultaneously.

### 5. Profile Management
*   Edit your name, email, or major in the **Edit Profile** screen.
*   Changes are updated instantly across the Home screen and navigation drawer.

---

## 🏗 Architecture
*   **Pattern**: MVVM (Model-View-ViewModel).
*   **Language**: Java.
*   **UI**: Material Design 3 components.
*   **Concurrency**: Background operations handled via `ExecutorService` and `LiveData` for reactive UI updates.
