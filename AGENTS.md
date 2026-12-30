# AGENTS.md

## Layout
- Two Gradle modules: `:app` (Android Compose app; entrypoint `ui/MainActivity.kt` → `ui/MainScreen.kt`) and `:server-access` (pure JVM Kotlin WebDAV client using Basic auth; entrypoint `server/TrackService.kt`). `:app` depends on `:server-access`.
- UI terminology: **Sender** = tracked phone uploading locations; **Receiver** = map view reading them from the server. Navigation routes and test tags live in `ui/Navigation.kt`.
- All tests are local JVM unit tests; there is no `androidTest` suite.

## Build & local setup
- Gradle 9.9.4 wrapper (`./gradlew`), AGP 9.5.3 (built-in Kotlin support — do not apply `org.jetbrains.kotlin.android`), Kotlin 2.5.0, `compileSdk 37.2` (set via `compileSdk = 37` + `compileSdkMinor = 2`, required by Compose 1.13.1 / maps-compose 10.1.0), `targetSdk 35`, `minSdk 24` (required by maps-compose 10.1.0), Java 17 bytecode. Builds on the default JDK 25 (JDK 21 also works); no `JAVA_HOME` override is needed. No custom lint, typecheck, or formatter tasks are configured.
- Android SDK path belongs in gitignored `local.properties` (`sdk.dir=...`).
- `AndroidManifest.xml` references `@string/google_maps_key`, which is not checked in: provide `app/src/main/res/values/google_maps_api.xml` defining that string resource (or `:app` resource processing fails); a debug-only key overrides it at `app/src/debug/res/values/google_maps_api.xml` (build-type resources win over `main`). `.gitignore` ignores only the exact name `google_maps_api.xml`, so add any differently named key file to `.gitignore` or `.git/info/exclude` to avoid committing a key.
- Dependency versions are `version*` properties in root `gradle.properties`, not a version catalog: `$versionX` in `app/build.gradle` (Groovy) and `providers.gradleProperty("versionX").get()` in `server-access/build.gradle.kts` (Kotlin DSL). Keep each build script's DSL; Jetifier is disabled (`android.useAndroidX=true` only). `material-icons-core` is pinned to `versionComposeIcons=1.7.8` — its final release, while other Compose artifacts use `versionCompose=1.13.1`.
- `app/build.gradle` configures Kotlin in the top-level `kotlin { compilerOptions { ... } }` block (opt-ins for `ObsoleteCoroutinesApi`, `ExperimentalCoroutinesApi`, `ExperimentalPermissionsApi`, and `-jvm-default=no-compatibility`; `jvmTarget` comes from `compileOptions`), and disables `compileReleaseUnitTest` because some release test dependencies cannot be resolved — use debug unit tests.
- New Kotlin sources carry the `Copyright 2019-2022 The Developers.` Apache-2.0 header used throughout the repo.

## Commands
- `./gradlew :app:assembleDebug` — build the app (requires SDK + Maps key).
- `./gradlew :server-access:test` — WebDAV/server-access tests.
- `./gradlew :app:testDebugUnitTest` — app unit tests.
- Single spec: `./gradlew :server-access:test --tests "*DavClientSpec"` (same `--tests` form for `:app:testDebugUnitTest`).

## Testing quirks
- Both modules use Kotest 6.3.0 on JUnit Platform (`StringSpec` / `WordSpec`, mostly `*Spec.kt`); spec-level listeners are registered via `override val extensions = listOf(...)` and `TestResult` lives in `io.kotest.engine.test`. `server-access` HTTP tests use `org.wiremock:wiremock` 3.9.2 on a dynamic port via the `WireMockSupport` Kotest extension, with PROPFIND XML fixtures in `server-access/src/test/resources/__files`.
- `:app` also runs JUnit4/Robolectric (`versionRobolectric` = 4.18) Compose UI tests through `junit-vintage-engine`: `@RunWith(AndroidJUnit4::class)`, `@Config(instrumentedPackages = ["androidx.loader.content"])`, `createComposeRule()`, and node lookup via `Modifier.testTag` constants. `app/build.gradle` sets `includeAndroidResources = true` and `returnDefaultValues = true` for these.

## Runtime invariants
- `LocationTellerService` is a foreground service woken once per interval by `AlarmManager.setAlarmClock` via a `PendingIntent`, not a continuous loop: each run retrieves one location, uploads it, and schedules the next alarm (or stops if tracking is disabled/unconfigured). Inject the `*Factory` classes in `track/Factories.kt` when testing it.
- `ConfigManager` is a main-thread-only, non-thread-safe singleton that caches configs loaded through `PreferencesHandler`; settings screens are disabled while tracking is active.
- `server-access` `TrackService` is not thread-safe and lazily caches server state; locations are stored on WebDAV as date-named folders containing time-derived file names.
