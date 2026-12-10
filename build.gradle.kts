// Top-level build file for the Duja UI boilerplate (no secrets, no Firebase).
// Kotlin plugin comes via the buildscript classpath (same pattern as
// app-live-cricket-android) so no plugin-portal lookup is needed.
plugins {
    id("com.android.application") version "8.13.2" apply false
    id("org.jetbrains.kotlin.plugin.compose") version "2.3.21" apply false
}

buildscript {
    val kotlin_version by extra("2.3.21")
    repositories {
        mavenCentral()
    }
    dependencies {
        classpath("org.jetbrains.kotlin:kotlin-gradle-plugin:$kotlin_version")
    }
}
