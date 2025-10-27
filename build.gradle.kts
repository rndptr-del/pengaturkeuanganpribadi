// build.gradle.kts (Project-level)

buildscript {
    dependencies {
        classpath("com.google.gms:google-services:4.4.2") // Versi terbaru
    }
}

plugins {
    // Tidak perlu alias() kalau tidak pakai version catalog
    id("com.android.application") version "8.8.0" apply false
    id("org.jetbrains.kotlin.android") version "1.9.0" apply false
}

