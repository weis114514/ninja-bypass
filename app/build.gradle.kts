plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
}

android {
    namespace = "com.ninja.bypass"
    compileSdk {
        version = release(37) {
            minorApiLevel = 2
        }
    }
    buildToolsVersion = "37.0.0"

    defaultConfig {
        applicationId = "com.ninja.bypass"
        minSdk = 24
        targetSdk = 35
        versionCode = 1
        versionName = "1.0.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        vectorDrawables {
            useSupportLibrary = true
        }
    }

    signingConfigs {
        /**
         * release 签名。密钥来源优先级：
         *   1) 环境变量（GitHub Actions 用 Secrets 注入）
         *      KEYSTORE_PATH / KEYSTORE_PASSWORD / KEY_ALIAS / KEY_PASSWORD
         *   2) gradle 属性 keystore.* （本地可从 local.properties 读）
         * 找不到密钥文件时该 config 保持未配置，release 构建会退化为未签名包
         * （本地调试够用；正式发布一定会在 CI 注入 Secrets）。
         */
        create("release") {
            val storeFilePath = System.getenv("KEYSTORE_PATH")
                ?: providers.gradleProperty("keystore.path").orNull
            val storePwd = System.getenv("KEYSTORE_PASSWORD")
                ?: providers.gradleProperty("keystore.password").orNull
            val alias = System.getenv("KEY_ALIAS")
                ?: providers.gradleProperty("keystore.alias").orNull
            val keyPwd = System.getenv("KEY_PASSWORD")
                ?: providers.gradleProperty("keystore.keyPassword").orNull

            if (storeFilePath != null && file(storeFilePath).exists()
                && storePwd != null && alias != null) {
                storeFile = file(storeFilePath)
                storePassword = storePwd
                keyAlias = alias
                // PKCS12/JKS 的 store 密码与 key 密码可相同；若未单独提供则沿用 store 密码
                keyPassword = keyPwd ?: storePwd
                enableV1Signing = true
                enableV2Signing = true
            } else {
                logger.info("[signing] release keystore 未配置，release 将产出未签名包")
            }
        }
    }

    buildTypes {
        debug {
            // 本地快速迭代：不要 R8 混淆/压缩
            isMinifyEnabled = false
            isShrinkResources = false
        }
        release {
            // 不用 R8：交由第三方加固渠道自行处理，避免与其混淆规则冲突
            isMinifyEnabled = false
            isShrinkResources = false
            // 有密钥才启用签名；否则构建未签名包（本地无密钥时不会报错）
            val releaseSigning = signingConfigs.findByName("release")
            if (releaseSigning?.storeFile != null) {
                signingConfig = releaseSigning
            }
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }


    buildFeatures {
        compose = true
    }

    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.core.splashscreen)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.ui)
    implementation(libs.androidx.ui.graphics)
    implementation(libs.androidx.ui.tooling.preview)
    implementation(libs.androidx.material3)
    implementation(libs.androidx.material.icons.extended)
    implementation(libs.miuix.ui)
    implementation(libs.miuix.glass)
    implementation(libs.miuix.blur)
    implementation(libs.miuix.material)
    implementation(libs.miuix.icons.symbol)

    testImplementation(libs.junit)
    testImplementation(libs.org.json)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.ui.test.junit4)
    debugImplementation(libs.androidx.ui.tooling)
    debugImplementation(libs.androidx.ui.test.manifest)
}



