<p align="center">
  <img src="docs/screenshots/app-icon.png" width="128" alt="VolunteerME app icon" />
</p>

<h1 align="center">VolunteerME 🌱🐼</h1>

A native Android app that connects volunteers with organizations. Volunteers discover and apply to activities, earn XP that grows their bamboo companion, and collect verifiable certificates they can export as PDFs. Organizations create and manage volunteering activities and reach motivated helpers.

Built with Java, Room (SQLite), and Material Design — fully offline-first, no backend required.

## Features

### For volunteers
- **Browse & search** volunteering activities by name or description
- **Pin favorites** to keep interesting opportunities at hand
- **Apply and enroll** in activities, track application status (applied / enrolled / completed)
- **Gamified progress** — completing activities earns XP that levels up your bamboo plant 🎋
- **Certificates** — receive certificates from organizations or add external ones manually, then **export them as PDF** (iText)
- **Explore the web** — generate targeted web searches for volunteering opportunities in any location

### For organizations
- **Create and manage activities** — location, dates, hours, max volunteers, team leader contact, skills gained
- **Organization profile** with description, website, and verification status

## Screenshots

| Login | Home | Explore |
|-------|------|---------|
| ![Login screen](docs/screenshots/01-login.png) | ![Volunteer home screen](docs/screenshots/02-home.png) | ![Explore activities](docs/screenshots/03-explore.png) |

| Certificates | Certificate details | Exported PDF |
|--------------|---------------------|--------------|
| ![Certificate list](docs/screenshots/04-certificates.png) | ![Certificate details](docs/screenshots/06-certificate-detail.png) | ![Generated PDF certificate](docs/screenshots/07-pdf.png) |

| Volunteer profile | Organization view |
|-------------------|-------------------|
| ![Profile with bamboo growth](docs/screenshots/05-profile.png) | ![Manage activities](docs/screenshots/08-organization.png) |

## Tech stack

- **Language:** Java 11
- **UI:** XML layouts, Material Components, RecyclerView, Fragments + bottom navigation
- **Persistence:** Room 2.6 (SQLite) with LiveData
- **PDF generation:** iText 7
- **Image loading:** Glide
- **Build:** Gradle (Kotlin DSL) with version catalog, AGP 8.8
- **Testing:** JUnit 4, Mockito

## Architecture

```
app/src/main/java/.../projectpmd_volunteerme/
├── data/
│   ├── dao/        # Room DAOs (users, activities, certificates, ...)
│   ├── db/         # AppDatabase (singleton) + demo DataSeeder
│   └── model/      # Room entities (User, Volunteer, Organization, ...)
├── ui/
│   ├── auth/       # Login & registration
│   ├── activities/ # Home, Explore, activity details
│   ├── certificates/ # Certificate list, details, PDF export, manual entry
│   ├── organization/ # Activity management for organizations
│   ├── profile/    # Profile view & editing
│   └── splash/     # Animated splash screen
└── util/           # PreferenceManager (session), PasswordHasher
```

- **Role-based navigation:** the bottom navigation adapts to the logged-in user's role (volunteer vs. organization).
- **Seeded demo data:** on first launch the database is populated with demo users, organizations, activities, and certificates so the app is immediately explorable.
- **Sessions** are stored in `SharedPreferences`; **passwords are hashed** (SHA-256) before storage.

## Getting started

### Requirements
- [Android Studio](https://developer.android.com/studio) (Ladybug or newer recommended)
- JDK 11+ (bundled with Android Studio)
- Android SDK 35, emulator or device with Android 7.0 (API 24) or higher

### Run
1. Clone the repository:
   ```bash
   git clone https://github.com/HelgaIngridHochbauer/VolunteerME.git
   ```
2. Open the project in Android Studio and let Gradle sync.
3. Select an emulator or device and press **Run** ▶.

### Run without Android Studio

The app builds and runs entirely from the command line, which is much lighter than the full IDE. You need only the Android SDK command-line tools and an existing AVD:

```bash
# 1. Build the debug APK
./gradlew :app:assembleDebug

# 2. Boot an emulator (replace with your AVD name; list them with: emulator -list-avds)
emulator -avd Medium_Phone_API_35 -no-boot-anim -memory 2048 -cores 4

# 3. Install and launch
adb install -r app/build/outputs/apk/debug/app-debug.apk
adb shell am start -n com.example.projectpmd_volunteerme/.ui.splash.SplashActivity
```

Useful extras:

```bash
adb shell pm clear com.example.projectpmd_volunteerme   # reset the app and re-seed demo data
adb shell screencap -p /sdcard/s.png && adb pull /sdcard/s.png   # take a screenshot
```

### Demo accounts

| Role | Email | Password |
|------|-------|----------|
| Volunteer | `volunteer@test.com` | `password` |
| Organization | `org@test.com` | `password` |
| Volunteer (with history) | `john.doe@example.com` | `password123` |

You can also register a fresh account from the app.

> If you previously installed an older build, clear the app's data (or uninstall/reinstall) so the demo database is re-seeded.

## Testing

Run the unit tests (auth logic, password hashing, model validation):

```bash
./gradlew :app:testDebugUnitTest
```

## Known limitations

This is a portfolio/student project, and a few things are intentionally demo-grade:

- **Authentication is local-only** — SHA-256 password hashing without salt; a production app would use bcrypt/Argon2 and a real backend.
- **Web explore** builds curated web-search links rather than calling a search API.
- The database uses destructive migrations (`fallbackToDestructiveMigration`), which is fine for a demo but would lose data in production.

## License

This project is licensed under the [MIT License](LICENSE).
