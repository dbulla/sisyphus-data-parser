import com.github.benmanes.gradle.versions.updates.DependencyUpdatesTask
import org.gradle.internal.jvm.Jvm
import org.gradle.kotlin.dsl.withType

plugins {
    // Apply the org.jetbrains.kotlin.jvm Plugin to add support for Kotlin.
//    alias(libs.plugins.kotlin.jvm)

    // Apply the application plugin to add support for building a CLI application in Java.
    application
    id("com.github.ben-manes.versions") version "0.53.0"
    id("com.dorongold.task-tree") version "4.0.1"
    id("com.gradleup.shadow") version "9.4.1"
    kotlin("jvm") version "2.3.20"
    id("org.openjfx.javafxplugin") version "0.1.0"
}
group = "com.nurflugel"
version = "1.0-SNAPSHOT"

repositories {
    mavenCentral()
}

dependencies {
    // This dependency is used by the application.
//    implementation(libs.guava)
    implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.11.0")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.10.2")
    implementation("org.controlsfx:controlsfx:11.2.3")
//    implementation(files("/Users/douglasbullard/dev/github/douglasBullard/ShowTHR/build/libs/ShowTHR-1.1.1-SNAPSHOT-all.jar"))
//    implementation(files("/Users/douglasbullard/dev/github/douglasBullard/ShowTHR/build/libs/ShowTHR-1.1.1-SNAPSHOT-sources.jar"))
    implementation("com.nurflugel:ShowTHR:1.0.0")

}

testing {
    suites {
        // Configure the built-in test suite
        val test by getting(JvmTestSuite::class) {
            // Use JUnit Jupiter test framework
            useJUnitJupiter("6.0.3")
        }
    }
}

// Apply a specific Java toolchain to ease working on different environments.
java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(21)
    }
}

application {
    // Define the main class for the application.
    mainClass = "com.nurflugel.sisyphus.Display"
    group = "com.nurflugel"
    version = "0.0.1-SNAPSHOT"
}


javafx {
    version = "23.0.1"
    modules = listOf("javafx.controls", "javafx.fxml")
}

tasks.test {
    useJUnitPlatform()
}


// Only use stable APIs - per https://github.com/ben-manes/gradle-versions-plugin
tasks.withType<DependencyUpdatesTask> {
    rejectVersionIf {
        isNonStable(candidate.version)
    }
}

fun isNonStable(version: String): Boolean {
    val stableKeyword = listOf("RELEASE", "FINAL", "GA").any { version.uppercase().contains(it) }
    val regex = "^[0-9,.v-]+(-r)?$".toRegex()
    val isStable = stableKeyword || regex.matches(version)
    return isStable.not()
}


println("""
             ========================================================================================================
             Welcome to Gradle version:          ${project.gradle.gradleVersion}
             Java version:                       ${Jvm.current()}
             Java home:                          ${Jvm.current().javaHome}
             Gradle user directory is set to:    ${project.gradle.gradleUserHomeDir}
             Project directory:                  ${project.projectDir}
             Running build script:               ${project.buildFile}
             Subprojects:                        ${project.subprojects.map { it.name }}
             """.trimIndent()
)

