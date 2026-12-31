import org.jetbrains.kotlin.gradle.tasks.KotlinCompile

plugins {
    kotlin("jvm") version "2.1.0"
}

val sharedDir = layout.buildDirectory.dir("generated/shared")

// The desktop app reads the exact same lesson, quiz, combo, scenario and math
// files as the Android app, copied in from ../app before compiling.
val syncShared by tasks.registering(Copy::class) {
    from("../app/src/main/java/com/ace/maceacademy") {
        include("Models.kt", "Lessons.kt", "QuizData.kt", "CombosScenarios.kt", "ExtraData.kt", "MaceMath.kt")
        into("com/ace/maceacademy")
    }
    into(sharedDir)
}

kotlin {
    jvmToolchain(17)
    sourceSets {
        named("main") {
            kotlin.srcDir(sharedDir)
        }
    }
}

tasks.withType<KotlinCompile>().configureEach {
    dependsOn(syncShared)
}

tasks.register<Jar>("fatJar") {
    group = "distribution"
    description = "Single runnable jar with the Kotlin runtime, used by jpackage for the Windows exe."
    archiveFileName.set("macecraft-desktop.jar")
    manifest {
        attributes["Main-Class"] = "com.ace.macecraft.desktop.MainKt"
    }
    duplicatesStrategy = DuplicatesStrategy.EXCLUDE
    from(sourceSets["main"].output)
    dependsOn(configurations.getByName("runtimeClasspath"))
    from({
        configurations.getByName("runtimeClasspath")
            .filter { it.name.endsWith(".jar") }
            .map { project.zipTree(it) }
    }) {
        exclude("META-INF/*.SF", "META-INF/*.DSA", "META-INF/*.RSA", "META-INF/MANIFEST.MF", "module-info.class")
    }
}
