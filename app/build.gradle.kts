import java.io.File
import java.security.KeyStore
import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
}

android {
    namespace = "com.example"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.aistudio.brainarcade.qvxrkm"
        minSdk = 24
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"
    }

    signingConfigs {
        create("debugConfig") {
            storeFile = file("${rootDir}/debug.keystore")
            storePassword = "android"
            keyAlias = "androiddebugkey"
            keyPassword = "android"
        }
        create("release") {
            val keystorePropsFile = file("${rootDir}/keystore.properties")
            val props = Properties().apply {
                if (keystorePropsFile.exists()) {
                    keystorePropsFile.inputStream().use { load(it) }
                }
            }
            fun resolveVal(vararg names: String): String? {
                for (name in names) {
                    val v = System.getenv(name)?.takeIf { it.isNotBlank() }
                        ?: (project.findProperty(name) as? String)?.takeIf { it.isNotBlank() }
                        ?: props.getProperty(name)?.takeIf { it.isNotBlank() }
                    if (v != null) return v
                }
                return null
            }

            val storePath = resolveVal(
                "RELEASE_STORE_FILE",
                "RELEASE_KEYSTORE_FILE",
                "RELEASE_KEYSTORE_PATH",
                "KEYSTORE_PATH",
                "KEYSTORE_FILE",
                "ANDROID_KEYSTORE_PATH",
                "ANDROID_KEYSTORE_FILE",
                "UPLOAD_KEYSTORE_PATH",
                "UPLOAD_KEYSTORE_FILE",
                "SIGNING_STORE_FILE",
                "STORE_FILE",
                "storeFile",
                "keystoreFile",
                "keystorePath",
                "signing.storeFile",
            )
            val resolvedStorePass = resolveVal(
                "RELEASE_STORE_PASSWORD",
                "RELEASE_KEYSTORE_PASSWORD",
                "KEYSTORE_PASSWORD",
                "KEYSTORE_PASS",
                "STORE_PASSWORD",
                "STORE_PASS",
                "ANDROID_KEYSTORE_PASSWORD",
                "UPLOAD_KEYSTORE_PASSWORD",
                "SIGNING_STORE_PASSWORD",
                "storePassword",
                "keystorePassword",
                "signing.storePassword",
            )
            var resolvedKeyAlias = resolveVal(
                "RELEASE_KEY_ALIAS",
                "KEY_ALIAS",
                "KEYSTORE_ALIAS",
                "KEYSTORE_KEY_ALIAS",
                "ANDROID_KEY_ALIAS",
                "UPLOAD_KEY_ALIAS",
                "SIGNING_KEY_ALIAS",
                "keyAlias",
                "keystoreAlias",
                "signing.keyAlias",
            )
            val resolvedKeyPass = resolveVal(
                "RELEASE_KEY_PASSWORD",
                "KEY_PASSWORD",
                "KEYSTORE_KEY_PASSWORD",
                "KEY_PASS",
                "ANDROID_KEY_PASSWORD",
                "UPLOAD_KEY_PASSWORD",
                "SIGNING_KEY_PASSWORD",
                "keyPassword",
                "signing.keyPassword",
            ) ?: resolvedStorePass

            if (!storePath.isNullOrBlank()) {
                val ksFile = File(storePath).let { f ->
                    when {
                        f.isAbsolute -> f
                        rootProject.file(storePath).exists() -> rootProject.file(storePath)
                        else -> file(storePath)
                    }
                }
                if (ksFile.exists() && !resolvedStorePass.isNullOrEmpty()) {
                    if (resolvedKeyAlias.isNullOrBlank()) {
                        resolvedKeyAlias = runCatching {
                            val ks = KeyStore.getInstance(ksFile, resolvedStorePass.toCharArray())
                            ks.aliases().toList().firstOrNull()
                        }.getOrNull()
                    }
                    if (!resolvedKeyAlias.isNullOrBlank() && !resolvedKeyPass.isNullOrEmpty()) {
                        storeFile = ksFile
                        storePassword = resolvedStorePass
                        keyAlias = resolvedKeyAlias
                        keyPassword = resolvedKeyPass
                    }
                }
            }
        }
    }

    buildTypes {
        debug {
            signingConfig = signingConfigs.getByName("debugConfig")
        }
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            val releaseSigning = signingConfigs.getByName("release")
            if (releaseSigning.storeFile != null &&
                !releaseSigning.storePassword.isNullOrEmpty() &&
                !releaseSigning.keyAlias.isNullOrEmpty() &&
                !releaseSigning.keyPassword.isNullOrEmpty()
            ) {
                signingConfig = releaseSigning
            }
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures {
        compose = true
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.ui)
    implementation(libs.androidx.ui.graphics)
    implementation(libs.androidx.ui.tooling.preview)
    implementation(libs.androidx.material3)
    implementation(libs.androidx.material.icons.extended)
    testImplementation("junit:junit:4.13.2")
}
