import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.androidTest)
    alias(libs.plugins.baselineprofile)
}

android {
    signingConfigs.getByName("debug") {
        storeFile = rootProject.layout.projectDirectory.file(".android/debug.keystore").asFile
    }

    namespace = "com.fitfat.user.baselineprofile"
    compileSdk = libs.versions.android.compileSdk.get().toInt()
    targetProjectPath = ":androidApp"

    defaultConfig {
        minSdk = 28
        targetSdk = libs.versions.android.targetSdk.get().toInt()
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

kotlin {
    compilerOptions { jvmTarget = JvmTarget.JVM_11 }
}

dependencies {
    implementation(libs.androidx.benchmark.macro)
    implementation(libs.androidx.uiautomator)
    implementation(libs.androidx.testExt.junit)
    implementation(libs.androidx.testRunner)
}

baselineProfile {
    useConnectedDevices = true
}

tasks.matching { it.name.startsWith("validateSigning") }.configureEach {
    dependsOn(rootProject.tasks.named("prepareDebugKeystore"))
}
