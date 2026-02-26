# AGENTS.md

## Cursor Cloud specific instructions

### Project overview

SeasonvarTV is a dual-app repository:
- **Android TV app** (`app/`) — Kotlin, Leanback UI, Gradle build
- **Python desktop app** (`Example/`) — CustomTkinter GUI, reference/prototype

Both apps are stateless clients that scrape `seasonvar.ru` for TV series catalog data. No backend, no database, no Docker.

### Environment variables

The following must be set for Android builds:
```
export JAVA_HOME=/usr/lib/jvm/java-17-openjdk-amd64
export ANDROID_HOME=/opt/android-sdk
```

### Building the Android app

The Unix `gradlew` wrapper is not committed to the repo. It must be generated before first build:
```
java -cp gradle/wrapper/gradle-wrapper.jar org.gradle.wrapper.GradleWrapperMain wrapper
```
Then:
```
./gradlew assembleDebug
```
APK output: `app/build/outputs/apk/debug/app-debug.apk`

### Lint

```
./gradlew lint
```
Report: `app/build/reports/lint-results-debug.html`

### Running the Python desktop app

```
cd Example && python3 main.py
```
Requires `DISPLAY` environment variable (X11). The app loads the catalog from `seasonvar.ru` on startup.

### Tests

No automated test suite exists in the repository. Validation is done via manual build + lint + running the apps.

### Key gotchas

- The Gradle daemon JVM config (`gradle/gradle-daemon-jvm.properties`) requires JDK 17 toolchain; JDK 21 will not work for the daemon.
- AGP 8.13.2 auto-downloads `build-tools;35.0.0` during first build; the SDK directory must be writable by the current user (`chown` if installed under `/opt`).
- `python3-tk` system package is required for CustomTkinter but is not installed by `pip install -r requirements.txt`.
