val versionCoroutines = providers.gradleProperty("versionCoroutines").get()
val versionHttpClient = providers.gradleProperty("versionHttpClient").get()
val versionSlf4j = providers.gradleProperty("versionSlf4j").get()

val versionCommonsCodec = providers.gradleProperty("versionCommonsCodec").get()
val versionCommonsLang = providers.gradleProperty("versionCommonsLang").get()
val versionKoTest = providers.gradleProperty("versionKoTest").get()
val versionMockK = providers.gradleProperty("versionMockK").get()
val versionWiremock = providers.gradleProperty("versionWiremock").get()

plugins {
    id("java-library")
    kotlin("jvm")
}

dependencies {
    implementation(fileTree(mapOf("dir" to "libs", "include" to  listOf("*.jar"))))
    implementation("com.squareup.okhttp3:okhttp:$versionHttpClient")
    implementation("org.slf4j:slf4j-simple:$versionSlf4j")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:$versionCoroutines")

    testImplementation("commons-codec:commons-codec:$versionCommonsCodec")
    testImplementation("org.apache.commons:commons-lang3:$versionCommonsLang")
    testImplementation("io.kotest:kotest-runner-junit5:$versionKoTest")
    testImplementation("io.kotest:kotest-assertions-core:$versionKoTest")
    testImplementation("org.wiremock:wiremock:$versionWiremock")
    testImplementation("io.mockk:mockk:$versionMockK")
}

tasks.withType<Test>().configureEach {
    useJUnitPlatform()
}

java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}

kotlin {
    compilerOptions {
        jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17)
    }
}
