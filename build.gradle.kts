import com.vanniktech.maven.publish.SonatypeHost
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.androidLibrary)
    alias(libs.plugins.mavenPublish)
}

group = "ru.lorddarthart.fsrs"
version = "0.1.0"

kotlin {
    androidTarget {
        compilerOptions { jvmTarget.set(JvmTarget.JVM_17) }
        publishLibraryVariants("release")
    }

    jvm()

    iosX64()
    iosArm64()
    iosSimulatorArm64()

    sourceSets {
        // Intentionally NO dependencies: the scheduler is pure Kotlin + kotlin.math.
        commonTest.dependencies {
            implementation(kotlin("test"))
        }
    }
}

android {
    namespace = "ru.lorddarthart.fsrs"
    compileSdk = libs.versions.androidCompileSdk.get().toInt()
    defaultConfig {
        minSdk = libs.versions.androidMinSdk.get().toInt()
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

mavenPublishing {
    // New Sonatype Central Portal (OSSRH was shut down 2025-06-30). automaticRelease=false
    // uploads a deployment you review + release from central.sonatype.com.
    publishToMavenCentral(SonatypeHost.CENTRAL_PORTAL, automaticRelease = false)
    signAllPublications()

    coordinates("ru.lorddarthart.fsrs", "fsrs", version.toString())

    pom {
        name.set("fsrs-kotlin")
        description.set(
            "A dependency-free Kotlin Multiplatform implementation of the FSRS-5 " +
                "(Free Spaced Repetition Scheduler) algorithm.",
        )
        inceptionYear.set("2026")
        url.set("https://github.com/LordDarthArt/fsrs-kotlin")
        licenses {
            license {
                name.set("The Apache License, Version 2.0")
                url.set("https://www.apache.org/licenses/LICENSE-2.0.txt")
                distribution.set("https://www.apache.org/licenses/LICENSE-2.0.txt")
            }
        }
        developers {
            developer {
                id.set("lorddarthart")
                name.set("LordDarthArt")
                url.set("https://github.com/LordDarthArt")
            }
        }
        scm {
            url.set("https://github.com/LordDarthArt/fsrs-kotlin")
            connection.set("scm:git:git://github.com/LordDarthArt/fsrs-kotlin.git")
            developerConnection.set("scm:git:ssh://git@github.com/LordDarthArt/fsrs-kotlin.git")
        }
    }
}
