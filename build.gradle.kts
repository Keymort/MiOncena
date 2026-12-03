// Archivo de nivel superior.
// Con el plugin de Android 9 ya no se aplica "org.jetbrains.kotlin.android": Kotlin viene integrado.
buildscript {
    repositories {
        google()
        mavenCentral()
    }
    dependencies {
        // Fija la versión de Kotlin para que coincida con el plugin de Compose (misma versión que "kotlin" en libs.versions.toml)
        classpath("org.jetbrains.kotlin:kotlin-gradle-plugin:2.4.0")
    }
}

plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.ksp) apply false
}
