import java.net.URI

plugins {
    alias(libs.plugins.android.application)
}

android {
    androidResources.noCompress += "twpack"
    namespace = "com.sazzeb.tavelwisemobile"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.sazzeb.tavelwisemobile"
        minSdk = 24
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    val productionUrl = providers.gradleProperty("travelWiseProductionUrl")
        .orElse(providers.environmentVariable("TRAVELWISE_PRODUCTION_URL"))
    buildTypes {
        debug {
            manifestPlaceholders["travelWiseApiUrl"] = "http://10.0.2.2:8000"
        }
        release {
            productionUrl.orNull?.let { address ->
                val uri = URI(address)
                require(uri.scheme == "https" && uri.host != null && uri.userInfo == null &&
                    uri.query == null && uri.fragment == null) { "Expected an HTTPS Travel Wise API base URL" }
                manifestPlaceholders["travelWiseApiUrl"] = address.trimEnd('/')
            }
            optimization {
                enable = false
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

dependencies {
    implementation("androidx.credentials:credentials:1.5.0")
    implementation("androidx.credentials:credentials-play-services-auth:1.5.0")
    implementation(libs.activity.ktx)
    constraints { implementation(libs.constraintlayout) }
    implementation(libs.material)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
}
