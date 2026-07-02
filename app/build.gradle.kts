import java.util.Properties

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.plugin.compose")
}

val releaseKeystorePropertiesFile = rootProject.file("keystore.properties")
val releaseKeystoreProperties = Properties().apply {
    if (releaseKeystorePropertiesFile.isFile) {
        releaseKeystorePropertiesFile.inputStream().use(::load)
    }
}
val releaseSigningPropertyNames = listOf("storeFile", "storePassword", "keyAlias", "keyPassword")
val releaseSigningProperties = releaseSigningPropertyNames.associateWith { name ->
    releaseKeystoreProperties.getProperty(name)?.trim()?.takeIf { it.isNotEmpty() }
        ?: providers.gradleProperty(name).orNull?.trim()?.takeIf { it.isNotEmpty() }
}
val hasReleaseSigningProperties = releaseSigningPropertyNames.all { releaseSigningProperties[it] != null }

android {
    namespace = "com.kjyeop.quickappdrawer"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.kjyeop.quickappdrawer"
        minSdk = 29
        targetSdk = 33
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    signingConfigs {
        getByName("debug") {
            storeFile = rootProject.file("debug.keystore")
            storePassword = "android"
            keyAlias = "androiddebugkey"
            keyPassword = "android"
        }
        create("release") {
            if (hasReleaseSigningProperties) {
                storeFile = rootProject.file(releaseSigningProperties.getValue("storeFile")!!)
                storePassword = releaseSigningProperties.getValue("storePassword")
                keyAlias = releaseSigningProperties.getValue("keyAlias")
                keyPassword = releaseSigningProperties.getValue("keyPassword")
            }
        }
    }

    buildTypes {
        release {
            signingConfig = signingConfigs.getByName("release")
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }

    buildFeatures {
        compose = true
    }

    lint {
        disable += "OldTargetApi"
    }
}

dependencies {
    implementation(platform("androidx.compose:compose-bom:2024.02.02"))
    implementation("androidx.activity:activity-compose:1.8.2")
    implementation("androidx.core:core-ktx:1.16.0")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")

    debugImplementation("androidx.compose.ui:ui-tooling")

    testImplementation("junit:junit:4.13.2")
}

val validateReleaseSigning = tasks.register("validateReleaseSigning") {
    group = "verification"
    description = "Validates release signing configuration before creating release artifacts."

    doLast {
        val missingProperties = releaseSigningPropertyNames.filter { releaseSigningProperties[it] == null }
        if (missingProperties.isNotEmpty()) {
            throw GradleException(
                "Missing release signing properties: ${missingProperties.joinToString(", ")}. " +
                    "Create keystore.properties from keystore.properties.example."
            )
        }

        val configuredStoreFile = rootProject.file(releaseSigningProperties.getValue("storeFile")!!)
        if (!configuredStoreFile.isFile) {
            throw GradleException("Release keystore file does not exist: ${configuredStoreFile.absolutePath}")
        }
    }
}

tasks.configureEach {
    if (name in setOf("assembleRelease", "bundleRelease", "installRelease", "packageRelease")) {
        dependsOn(validateReleaseSigning)
    }
}
