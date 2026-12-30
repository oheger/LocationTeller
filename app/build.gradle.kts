/*
 * Copyright 2019-2022 The Developers.
 *
 * Licensed under the Apache License, Version 2.0 (the "License")
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

val versionAccompanist = providers.gradleProperty("versionAccompanist").get()
val versionCompose = providers.gradleProperty("versionCompose").get()
val versionComposeActivity = providers.gradleProperty("versionComposeActivity").get()
val versionComposeIcons = providers.gradleProperty("versionComposeIcons").get()
val versionComposeMaps = providers.gradleProperty("versionComposeMaps").get()
val versionComposeNavigation = providers.gradleProperty("versionComposeNavigation").get()
val versionComposeViewModel = providers.gradleProperty("versionComposeViewModel").get()
val versionCoroutines = providers.gradleProperty("versionCoroutines").get()
val versionJUnit5 = providers.gradleProperty("versionJUnit5").get()
val versionKoTest = providers.gradleProperty("versionKoTest").get()
val versionMockK = providers.gradleProperty("versionMockK").get()
val versionPlayServicesLocation = providers.gradleProperty("versionPlayServicesLocation").get()
val versionPlayServicesMaps = providers.gradleProperty("versionPlayServicesMaps").get()
val versionRobolectric = providers.gradleProperty("versionRobolectric").get()

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.plugin.compose")
}

android {
    namespace = "com.github.oheger.locationteller"
    compileSdk = 37
    compileSdkMinor = 2

    defaultConfig {
        applicationId = "com.github.oheger.locationteller"
        minSdk = 24
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        multiDexEnabled = true
    }

    packaging {
        resources {
            excludes += "META-INF/*.kotlin_module"
        }
    }

    testOptions {
        unitTests {
            isReturnDefaultValues = true
            isIncludeAndroidResources = true
            all { test ->
                test.useJUnitPlatform()
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

kotlin {
    compilerOptions {
        optIn.addAll(
            listOf(
                "kotlinx.coroutines.ObsoleteCoroutinesApi",
                "kotlinx.coroutines.ExperimentalCoroutinesApi",
                "com.google.accompanist.permissions.ExperimentalPermissionsApi"
            )
        )
        freeCompilerArgs.addAll(listOf("-jvm-default=no-compatibility"))
    }
}

dependencies {
    implementation(fileTree(mapOf("dir" to "libs", "include" to listOf("*.jar"))))
    implementation("androidx.activity:activity-compose:$versionComposeActivity")
    implementation("androidx.compose.animation:animation:$versionCompose")
    implementation("androidx.compose.material:material:$versionCompose")
    implementation("androidx.compose.material:material-icons-core:$versionComposeIcons")
    implementation("androidx.compose.ui:ui-tooling:$versionCompose")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:$versionComposeViewModel")
    implementation("androidx.multidex:multidex:2.0.1")
    implementation("androidx.navigation:navigation-compose:$versionComposeNavigation")
    implementation("androidx.preference:preference-ktx:1.2.1")
    implementation("com.google.accompanist:accompanist-permissions:$versionAccompanist")
    implementation("com.google.android.gms:play-services-location:$versionPlayServicesLocation")
    implementation("com.google.android.gms:play-services-maps:$versionPlayServicesMaps")
    implementation("com.google.maps.android:maps-compose:$versionComposeMaps")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:$versionCoroutines")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:$versionCoroutines")

    implementation(project(":server-access"))

    debugImplementation("androidx.compose.ui:ui-test-manifest:$versionCompose")
    testImplementation("androidx.compose.ui:ui-test-junit4:$versionCompose")
    testImplementation("androidx.test:core-ktx:1.7.0")
    testImplementation("androidx.test.espresso:espresso-core:3.7.0")
    testImplementation("androidx.test.ext:junit:1.3.0")
    testImplementation("androidx.test:rules:1.7.0")
    testImplementation("io.kotest:kotest-assertions-core:$versionKoTest")
    testImplementation("io.kotest:kotest-runner-junit5:$versionKoTest")
    testImplementation("io.mockk:mockk:$versionMockK")
    testImplementation("org.jetbrains.kotlin:kotlin-reflect")
    testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:$versionCoroutines")
    testImplementation("org.robolectric:robolectric:$versionRobolectric")
    testImplementation("org.junit.vintage:junit-vintage-engine:$versionJUnit5")
}

// Disable release test execution for now because some dependencies cannot be resolved.
tasks.whenTaskAdded {
    if (name.contains("compileReleaseUnitTest")) {
        enabled = false
    }
}
