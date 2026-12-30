import com.android.build.gradle.internal.cxx.configure.gradleLocalProperties
import java.util.Properties
import org.gradle.kotlin.dsl.androidTestImplementation
import org.gradle.kotlin.dsl.grunt
import org.gradle.kotlin.dsl.project

plugins {
    alias(grunt.plugins.android.application)
    alias(grunt.plugins.jetbrains.kotlin.android)
    alias(grunt.plugins.jetbrains.kotlin.compose)
    alias(grunt.plugins.jetbrains.kotlin.serialization)
    // Google Services / Crashlytics plugins stay disabled for self-custodial standalone build
    alias(grunt.plugins.ksp)
    alias(grunt.plugins.buildlogic.test)
    alias(grunt.plugins.buildlogic.detekt)
}

val localProperties = gradleLocalProperties(rootDir, providers)
val keystoreProperties = Properties().apply {
    val file = rootProject.file("keystore.properties")
    if (file.exists()) {
        file.inputStream().use { load(it) }
    }
}

fun releaseConfigValue(propKey: String, localKey: String, vararg envKeys: String): String? {
    keystoreProperties.getProperty(propKey)?.trim()?.takeIf { it.isNotEmpty() }?.let { return it }
    localProperties.getProperty(localKey)?.trim()?.takeIf { it.isNotEmpty() }?.let { return it }
    for (envKey in envKeys) {
        System.getenv(envKey)?.trim()?.takeIf { it.isNotEmpty() }?.let { return it }
    }
    return null
}

val releaseStorePath = releaseConfigValue("storeFile", "RELEASE_STORE_FILE", "WW3_KEYSTORE_FILE", "RELEASE_STORE_FILE")
val releaseStorePass = releaseConfigValue("storePassword", "RELEASE_STORE_PASSWORD", "WW3_KEYSTORE_PASSWORD", "RELEASE_STORE_PASSWORD")
val releaseKeyAlias = releaseConfigValue("keyAlias", "RELEASE_KEY_ALIAS", "WW3_KEY_ALIAS", "RELEASE_KEY_ALIAS")
val releaseKeyPass = releaseConfigValue("keyPassword", "RELEASE_KEY_PASSWORD", "WW3_KEY_PASSWORD", "RELEASE_KEY_PASSWORD")
val hasValidReleaseKeystore = !releaseStorePath.isNullOrBlank() &&
    !releaseStorePass.isNullOrBlank() &&
    !releaseKeyAlias.isNullOrBlank() &&
    !releaseKeyPass.isNullOrBlank() &&
    rootProject.file(releaseStorePath).exists()

android {
    namespace = "com.brainwallet"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.ww3.wallet"
        minSdk = 29
        targetSdk = 36
        versionCode = 202506365
        versionName = "4.14.0"
        multiDexEnabled = true
        base.archivesName.set("WW3-Wallet-${defaultConfig.versionName}(${defaultConfig.versionCode})")
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

        ndk {
            abiFilters.addAll(setOf("armeabi-v7a", "arm64-v8a"))
        }
        ndkVersion = "25.1.8937393"
        externalNativeBuild {
            cmake {
                version = "3.22.1"
                arguments("-DANDROID_TOOLCHAIN=clang")
            }
        }
    }

    signingConfigs {
        getByName("debug") {
            val debugStoreFile = localProperties.getProperty("DEBUG_STORE_FILE")
            if (debugStoreFile != null) {
                storeFile = file(debugStoreFile)
                storePassword = localProperties.getProperty("DEBUG_STORE_PASSWORD")
                keyAlias = localProperties.getProperty("DEBUG_KEY_ALIAS")
                keyPassword = localProperties.getProperty("DEBUG_KEY_PASSWORD")
            }
        }
        val release by creating {
            if (hasValidReleaseKeystore) {
                storeFile = rootProject.file(releaseStorePath!!)
                storePassword = releaseStorePass
                keyAlias = releaseKeyAlias
                keyPassword = releaseKeyPass
            }
        }
    }

    buildTypes {
        val debug by getting {
            isDebuggable = true
            isMinifyEnabled = false
            enableUnitTestCoverage = false
            enableAndroidTestCoverage = false
            ndk {
                isDebuggable = true
                isMinifyEnabled = false
            }
        }
        val release by getting {
            signingConfig = if (hasValidReleaseKeystore) {
                signingConfigs.getByName("release")
            } else {
                logger.warn("WW3 Wallet: keystore.properties / RELEASE_* not configured yet; release artifacts temporarily use debug signing.")
                signingConfigs.getByName("debug")
            }
            isDebuggable = false
            isMinifyEnabled = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            ndk {
                isDebuggable = false
                isMinifyEnabled = true
                debugSymbolLevel = "SYMBOL_TABLE"
            }
        }
    }

    externalNativeBuild {
        cmake {
            path("CMakeLists.txt")
        }
    }

    flavorDimensions.addAll(listOf("mode", "channel"))
    productFlavors {
        create("brainwallet") {
            dimension = "mode"

            applicationId = "com.ww3.wallet"
            resValue("string", "app_name", "WW3 Wallet")

            externalNativeBuild {
                cmake {
                    cFlags("-DLITECOIN_TESTNET=0")
                    targets("core-lib")
                }
            }
        }
        create("play") {
            dimension = "channel"
            buildConfigField("boolean", "ENABLE_GITHUB_UPDATER", "false")
        }
        create("github") {
            dimension = "channel"
            buildConfigField("boolean", "ENABLE_GITHUB_UPDATER", "true")
        }
    }

    testOptions {
        unitTests.isReturnDefaultValues = true
        unitTests.isIncludeAndroidResources = true
    }

    bundle {
        language {
            enableSplit = false
        }
    }

    buildFeatures {
        buildConfig = true
        dataBinding = true
        viewBinding = true
        compose = true
    }
    compileOptions {
        sourceCompatibility = JavaVersion.valueOf("VERSION_${grunt.versions.jvm.target.get()}")
        targetCompatibility = JavaVersion.valueOf("VERSION_${grunt.versions.jvm.target.get()}")
        isCoreLibraryDesugaringEnabled = true
    }
    kotlin {
        jvmToolchain(grunt.versions.jvm.target.get().toInt())
        compilerOptions {
            jvmTarget.set(
                org.jetbrains.kotlin.gradle.dsl.JvmTarget.fromTarget(grunt.versions.jvm.target.get())
            )
        }
    }

    packaging {
        resources {
            pickFirsts.add("protobuf.meta")
            excludes += setOf(
                "META-INF/LICENSE.md",
                "META-INF/LICENSE-notice.md",
                "META-INF/NOTICE.md",
                "META-INF/NOTICE",
                "META-INF/LICENSE"
            )
        }
    }
        testFixtures {
            enable = true
        }
    //TODO: rename output apk/bundle
}

androidComponents {
    beforeVariants { variantBuilder ->
        (variantBuilder as? com.android.build.api.variant.HasHostTestsBuilder)
            ?.hostTests
            ?.get(com.android.build.api.variant.HostTestBuilder.UNIT_TEST_TYPE)
            ?.apply {
                enable = true
                includeAndroidResources = true
            }
    }
}

dependencies {
    if (findProject(":iap") != null) {
        implementation(project(":iap"))
    }
    if (findProject(":core") != null) {
        implementation(project(":core"))
    }
    implementation("androidx.webkit:webkit:1.9.0")
    implementation(libs.keepsafe.relinker)
    implementation(libs.androidx.benchmark.traceprocessor)
    implementation(libs.androidx.ui.graphics)
    testImplementation(testFixtures(project(":app")))
    androidTestImplementation(testFixtures(project(":app")))
    implementation(grunt.androidx.core.ktx)
    implementation(grunt.app.startup)
    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.legacy.support)
    implementation(libs.androidx.recyclerview)
    implementation(libs.androidx.constraintlayout)
    implementation(libs.androidx.gridlayout)
    implementation(libs.androidx.cardview)
    implementation(libs.bundles.androidx.navigation)
    implementation(libs.androidx.preference)
    implementation(libs.androidx.lifecycle.runtime)
    implementation(libs.bundles.androidx.lifecycle)
    implementation(libs.androidx.work)
    implementation(libs.androidx.browser)
    implementation(platform(grunt.androidx.compose.bom))
    implementation(grunt.bundles.androidx.compose)
    implementation(grunt.kotlin.immutable)
    implementation(grunt.material)
    implementation(libs.google.material)
    implementation(libs.google.zxing)
    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.analytics)
    implementation(libs.firebase.crashlytics)
    implementation(libs.firebase.config)
    implementation(libs.firebase.messaging)
    implementation(libs.bundles.google.play.review)
    implementation(libs.kotlinx.serialization.json)
    implementation(libs.kotlinx.coroutines.android)
    implementation(platform(grunt.koin.bom))
    implementation(grunt.bundles.koin)
    implementation(platform(grunt.koin.annotation.bom))
    implementation(grunt.koin.annotation)
    implementation("androidx.compose.material:material-icons-extended:1.7.8")
    implementation(libs.androidx.junit.ktx)
    implementation(libs.androidx.espresso.core)
    implementation(libs.androidx.runtime)
    implementation(libs.androidx.foundation)
    ksp(grunt.koin.annotation.compiler)
    implementation(platform(libs.squareup.okhttp.bom))
    implementation(libs.bundles.squareup.okhttp)
    implementation(libs.bundles.squareup.retrofit)
    implementation(libs.jakewarthon.timber)
    implementation(libs.commons.io)
    implementation(libs.bundles.eclipse.jetty)
    implementation(libs.slf4j)
    implementation(libs.org.json)
    implementation(libs.sigpipe.jbsdiff)
    implementation(libs.unstoppable.domain)
    implementation(libs.razir.progressbutton)
    implementation(libs.androidx.material3)
    testImplementation(libs.junit)
    testImplementation(libs.mockk)
    testImplementation(libs.turbine)
    testImplementation(libs.slf4j.android)
    testImplementation(libs.kotlinx.coroutines.tests)
    implementation("androidx.compose.animation:animation:1.10.6")
    implementation("org.jetbrains.kotlinx:kotlinx-collections-immutable:0.3.7")
    implementation("io.coil-kt:coil-compose:2.0.0-rc01")
    implementation("androidx.emoji2:emoji2-emojipicker:1.6.0")
    testImplementation("io.mockk:mockk:1.13.5")
    testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:1.7.3")
    testImplementation("app.cash.turbine:turbine:1.0.0")
    implementation("androidx.core:core-splashscreen:1.0.1")
    androidTestImplementation(platform(grunt.androidx.compose.bom))
    androidTestImplementation("androidx.test:core-ktx:1.5.0")
    androidTestImplementation(grunt.bundles.androidx.compose.ui.test)
    androidTestImplementation(libs.bundles.android.test)
    androidTestImplementation(libs.fastlane.screengrab)
    androidTestImplementation(libs.slf4j.android)
    androidTestImplementation("androidx.test.ext:junit:1.1.5")
    androidTestImplementation("androidx.test:runner:1.5.2")
    androidTestImplementation("androidx.test:rules:1.5.0")
    androidTestImplementation("io.mockk:mockk-android:1.13.8")
    androidTestImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:1.7.3")
    implementation(grunt.bundles.orbit)
    coreLibraryDesugaring("com.android.tools:desugar_jdk_libs:2.1.5")


}

tasks.withType<Test> {
    jvmArgs("-XX:+EnableDynamicAgentLoading")
}
