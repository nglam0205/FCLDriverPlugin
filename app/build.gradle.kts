plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.jetbrains.kotlin.android)
}

val signingEnvironment = listOf(
    "ANDROID_KEYSTORE_PATH",
    "ANDROID_KEYSTORE_PASSWORD",
    "ANDROID_KEY_ALIAS",
    "ANDROID_KEY_PASSWORD",
).associateWith { System.getenv(it) }
val hasSigningEnvironment = signingEnvironment.values.any { !it.isNullOrBlank() }
require(!hasSigningEnvironment || signingEnvironment.values.all { !it.isNullOrBlank() }) {
    "All Android signing environment variables must be set together."
}

android {
    namespace = "com.mio.plugin.renderer"
    compileSdk = 34

    signingConfigs {
        if (hasSigningEnvironment) {
            create("release") {
                storeFile = file(requireNotNull(signingEnvironment["ANDROID_KEYSTORE_PATH"]))
                storePassword = requireNotNull(signingEnvironment["ANDROID_KEYSTORE_PASSWORD"])
                keyAlias = requireNotNull(signingEnvironment["ANDROID_KEY_ALIAS"])
                keyPassword = requireNotNull(signingEnvironment["ANDROID_KEY_PASSWORD"])
            }
        }
    }

    defaultConfig {
        applicationId = "com.mio.plugin.renderer"
        minSdk = 26
        targetSdk = 34
        versionCode = 1
        versionName = "1.0"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            if (hasSigningEnvironment) {
                signingConfig = signingConfigs.getByName("release")
            }
        }
        configureEach {
            //应用名
            //app name
            resValue("string","app_name","Turnip 24.3.2")
            //包名后缀
            //package name Suffix
            applicationIdSuffix = ".turnip2432"

            //驱动在启动器内显示的名称
            //The name displayed by the driver in the launcher
            manifestPlaceholders["driver"] = "Turnip 24.3.2"
            //驱动库文件名（须存在于 src/main/jniLibs/<abi>/ 下）
            //Driver library file name (must exist under src/main/jniLibs/<abi>/)
            manifestPlaceholders["driverLib"] = "libvulkan_freedreno.so"
            //驱动适配的 GPU 家族：adreno / mali / any
            //The GPU family the driver targets: adreno / mali / any
            manifestPlaceholders["driverGpu"] = "adreno"
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_1_8
        targetCompatibility = JavaVersion.VERSION_1_8
    }
    kotlinOptions {
        jvmTarget = "1.8"
    }
}

dependencies {
}