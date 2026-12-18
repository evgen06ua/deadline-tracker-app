# DeadlineTracker

Students lose track of deadlines spread across many courses, and DeadlineTracker gives them one clear, always-available overview.

## Team
Solo team: Yevhenii Lebediev (58798), who holds all roles (Product Owner, Tech Lead, Developer, QA/DevOps).

## Definition of Done
A story is done when it is merged to main through a reviewed PR and works on a second device. It must not crash on wrong input. Its issue must be closed.

## Tech stack
| Part | Technology |
|---|---|
| App framework | Kotlin with Jetpack Compose |
| Backend | Firebase |
| Database | Cloud Firestore in an EU region |
| Auth | Firebase Authentication with email and password |
| Test tools | JUnit (Lab 3) |

## MVP features
Sprint 1:
- Register and log in with email and password
- Add a deadline
- List deadlines sorted by due date
- Edit and delete a deadline
- Mark a deadline as done

Later: filter by course, reminders, file attachments.

## Data model (Cloud Firestore)

Main collection: deadlines

| Field | Type | Set by |
|---|---|---|
| ownerId | string | app (from the login) |
| courseId | string | user (picked from the list) |
| courseName | string | app (copied from the course) |
| title | string | user |
| dueDate | timestamp | user |
| priority | string | user |
| done | boolean | user |
| createdAt | timestamp | server |
| updatedAt | timestamp | server |

Reference collection: courses (read only)

| Field | Type | Set by |
|---|---|---|
| name | string | admin in the console |
| code | string | admin in the console |
| ects | number | admin in the console |
## Architecture

```mermaid
flowchart LR
A[Android app<br/>Kotlin + Compose] -->|Auth SDK| B[Firebase Authentication]
A -->|Firestore SDK| C[(Cloud Firestore)]
D[Cloud Functions<br/>Lab 3] --> C
```

## How to run
1. Clone the repository and open it in Android Studio.
2. Wait for the Gradle sync.
3. Run the app on an emulator or phone. `google-services.json` is already in `app/`.
## How to run

Needs Node.js LTS, JDK 21 and firebase-tools (`npm install -g firebase-tools`).

1. `npm --prefix functions install`
2. `npm --prefix functions run build`
3. Terminal 1: `firebase emulators:start`
4. Terminal 2: `node functions/seed.js` (creates the courses and the test users user1@test.com and user2@test.com, password test1234)
5. Open the project in Android Studio and run the debug build on an emulator. Debug builds use the emulators, release builds use the cloud project.

Emulator UI: http://localhost:4000. The cloud project runs on the free plan, so the Cloud Function runs only in the emulator.

## How to run the tests
`./gradlew testDebugUnitTest` (on Windows `.\gradlew testDebugUnitTest`)

## Server logic
A Cloud Function (functions/src/index.ts) checks every pending deadline. It rejects a duplicate title from the same user within 24 hours and more than 5 deadlines per day. Otherwise it confirms it. The app can only create pending records. Firestore rules (firestore.rules) stop the client from setting confirmed or rejected.
## Access rules
The rules are in firestore.rules. Only the owner can read, change or delete a deadline. A new deadline must be pending, and the app can never set confirmed or rejected. The owner id and the created time cannot be changed. Courses can be read by signed in users and cannot be written from the app.

## Known limitations
- Due dates are typed as yyyy-mm-dd, there is no date picker.
- The Cloud Function runs only in the Firebase emulator, because the free plan has no Cloud Functions.
- The save screen can wait a few seconds when the server is slow.