plugins {
    alias(libs.plugins.application)
    alias(libs.plugins.android)
    alias(libs.plugins.compose)
    alias(libs.plugins.kapt)
    alias(libs.plugins.hilt)
    id("morning.android")
}

android {
    namespace = "com.beautifulmorning.alarm"
    defaultConfig {
        applicationId = "com.beautifulmorning.alarm"
        targetSdk = 36
        versionCode = providers.gradleProperty("PLAY_VERSION_CODE").map { it.toInt() }.getOrElse(1)
        versionName = "1.0"
    }
    buildTypes {
        val sampleApp = "ca-app-pub-3940256099942544~3347511713"
        getByName("debug") {
            manifestPlaceholders["admobAppId"] = sampleApp
            resValue("string", "home_banner_id", "ca-app-pub-3940256099942544/6300978111")
        }
        getByName("release") {
            val appId = providers.gradleProperty("ADMOB_APP_ID").orNull
            val bannerId = providers.gradleProperty("ADMOB_HOME_BANNER_ID").orNull
            manifestPlaceholders["admobAppId"] = appId?.takeIf { it.isNotBlank() } ?: sampleApp
            resValue("string", "home_banner_id", if (appId.isNullOrBlank() || bannerId.isNullOrBlank()) "disabled" else bannerId)
        }
    }
}

dependencies {
    implementation(project(":core:sensors"))
    implementation(project(":core:ads"))
    implementation(libs.activity)
    implementation(libs.splashscreen)
    implementation(project(":core:designsystem"))
    implementation(project(":data:alarm"))
    implementation(project(":feature:home"))
    implementation(project(":feature:ring"))
}
