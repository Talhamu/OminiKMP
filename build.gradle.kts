plugins {
    // this is necessary to avoid the plugins to be loaded multiple times
    // in each subproject's classloader
    alias(libs.plugins.androidApplication) apply false
    alias(libs.plugins.androidTest) apply false
    alias(libs.plugins.baselineprofile) apply false
    alias(libs.plugins.androidMultiplatformLibrary) apply false
    alias(libs.plugins.composeMultiplatform) apply false
    alias(libs.plugins.composeCompiler) apply false
    alias(libs.plugins.kotlinMultiplatform) apply false
}

// Both Android modules share this local development key. It is excluded from Git.
tasks.register<Exec>("prepareDebugKeystore") {
    val debugKeystore = rootProject.layout.projectDirectory.file(".android/debug.keystore").asFile
    outputs.file(debugKeystore)
    onlyIf { !debugKeystore.isFile }
    doFirst { debugKeystore.parentFile.mkdirs() }
    executable = file("${System.getProperty("java.home")}/bin/keytool").absolutePath
    args(
        "-genkeypair", "-keystore", debugKeystore.absolutePath,
        "-storetype", "JKS", "-storepass", "android",
        "-alias", "androiddebugkey", "-keypass", "android",
        "-dname", "CN=Android Debug,O=Android,C=US",
        "-keyalg", "RSA", "-keysize", "2048", "-validity", "10000",
    )
}
