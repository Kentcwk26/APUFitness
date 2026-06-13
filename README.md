# APUFitness

APUFitness is a mobile fitness application developed for students and fitness enthusiasts to manage workouts, explore exercise plans, track workout history, and maintain fitness-related information through a modern Android experience.

The application is built using Kotlin and Jetpack Compose, leveraging cloud-based services and REST APIs for authentication, data storage, and workout management.

---

## Features

a) User Authentication

* Firebase Authentication integration
* Secure login and account management
* Student profile identification

b) Workout Management

* Browse available exercises
* Filter exercises by category and target muscle groups
* View workout recommendations
* Track completed workouts

c) Workout History

* Record completed workout sessions
* View historical workout activities
* Store workout-related data for future reference

d) User Profile

* Manage personal information
* View fitness-related account details

e) FAQ & Help

* Built-in FAQ section
* Guidance for common application usage scenarios

---

## Technologies Used

1) Frontend

* Kotlin
* Jetpack Compose
* Material 3 Design
* Navigation Compose

2) Backend & Cloud Services

* Firebase Authentication
* Cloud Firestore

3) Networking

* Retrofit
* Kotlinx Serialization
* ReqRes API
* Workout API

4) Image Loading

* Coil
* Coil SVG Support

---

## Architecture

The application follows a modern Android architecture using:

* Jetpack Compose for UI rendering
* Retrofit for API communication
* Firebase services for authentication and cloud data storage
* Kotlin Serialization for JSON parsing
* Repository-style networking modules for external API access

---

## APIs Used

i. Workout API

Used to:

* Retrieve exercise information
* Filter exercises based on user preferences
* Fetch exercise-related resources

Example endpoints:

* `GET /exercises`
* `POST /exercises/filter`
* `GET /exercises/{id}/image`

ii. ReqRes API

Used as a mock REST service for:

* Posting workout logs
* Testing API communication workflows

Example endpoint:

* `POST /api/users`

---

## Dependencies

Key libraries used in the project:

* AndroidX Compose BOM
* Material 3
* Navigation Compose
* Firebase Authentication
* Firebase Firestore
* Retrofit
* Kotlinx Serialization
* Coil
* Google Play Services Authentication

## Setup Instructions

1. Prerequisites

* Android Studio
* JDK 11 or later
* Android SDK
* Firebase Project

2. Installation

(a) Clone the repository

```bash
git clone https://github.com/your-username/APUFitness.git
```

(b) Open the project in Android Studio

(c) Configure Firebase

* Create a Firebase project
* Enable Authentication
* Enable Cloud Firestore
* Download `google-services.json`
* Place the file inside:

```text
app/google-services.json
```

(d) Sync Gradle

(e) Build and run the application

---

## Authors

Developed as part of an Android application project using Kotlin, Jetpack Compose, Firebase, and RESTful APIs.

---

## License

This project is intended for educational and academic purposes.
