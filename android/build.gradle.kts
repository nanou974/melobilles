plugins {
    id("com.android.application")
    kotlin("android")
}

val gdxVersion: String by rootProject.extra
val natives: Configuration by configurations.creating
val nativeAbis = listOf("armeabi-v7a", "arm64-v8a", "x86", "x86_64")

android {
    namespace = "fr.nanou974.melobilles"
    compileSdk = 36

    defaultConfig {
        applicationId = "fr.nanou974.melobilles"
        minSdk = 26
        targetSdk = 36
        versionCode = 8
        versionName = "0.5.0"
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    sourceSets["main"].jniLibs.srcDir("libs")

    buildTypes {
        release {
            isMinifyEnabled = false
        }
    }
}

kotlin {
    compilerOptions {
        jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17)
    }
}

dependencies {
    implementation(project(":game"))
    implementation("com.badlogicgames.gdx:gdx-backend-android:$gdxVersion")
    nativeAbis.forEach { abi ->
        natives("com.badlogicgames.gdx:gdx-platform:$gdxVersion:natives-$abi")
        natives("com.badlogicgames.gdx:gdx-box2d-platform:$gdxVersion:natives-$abi")
    }
}

// Extrait les bibliothèques natives de libGDX vers android/libs/<abi>/ avant l'empaquetage.
val copyAndroidNatives by tasks.registering {
    val nativeFiles = natives
    val libsDir = layout.projectDirectory.dir("libs")
    inputs.files(nativeFiles)
    outputs.dir(libsDir)
    doLast {
        nativeFiles.files.forEach { jar ->
            val abi = nativeAbis.firstOrNull { name -> jar.name.endsWith("natives-$name.jar") } ?: return@forEach
            val target = libsDir.dir(abi).asFile
            target.mkdirs()
            project.copy {
                from(project.zipTree(jar))
                into(target)
                include("*.so")
            }
        }
    }
}

tasks.matching { it.name.startsWith("merge") && it.name.endsWith("JniLibFolders") }.configureEach {
    dependsOn(copyAndroidNatives)
}
