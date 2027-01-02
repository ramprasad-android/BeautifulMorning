plugins {
    alias(libs.plugins.application)
    alias(libs.plugins.android)
    alias(libs.plugins.compose)
    alias(libs.plugins.kapt)
    alias(libs.plugins.hilt)
    id("goodmorningalarm.android")
}

// Exclude the entire advertising SDK from unconfigured production builds.
val productionAppId = providers.gradleProperty("ADMOB_APP_ID").orNull?.trim().orEmpty()
val productionBannerId = providers.gradleProperty("ADMOB_HOME_BANNER_ID").orNull?.trim().orEmpty()
val releaseAds = productionAppId.isNotEmpty() && productionBannerId.isNotEmpty()
if (releaseAds) {
    require(productionAppId.matches(Regex("ca-app-pub-[0-9]{16}~[0-9]{10}")))
    require(productionBannerId.matches(Regex("ca-app-pub-[0-9]{16}/[0-9]{10}")))
    require(listOf(productionAppId, productionBannerId).none { it.startsWith("ca-app-pub-3940256099942544") })
}

android {
    namespace = "online.ramprasad.goodmorningalarm"
    defaultConfig {
        applicationId = "online.ramprasad.goodmorningalarm"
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
            if (releaseAds) {
                manifestPlaceholders["admobAppId"] = productionAppId
                resValue("string", "home_banner_id", productionBannerId)
            }
        }
    }
    sourceSets {
        getByName("debug").java.srcDir("src/withAds/java")
        getByName("release").java.srcDir(if (releaseAds) "src/withAds/java" else "src/withoutAds/java")
    }
}

dependencies {
    implementation(project(":core:sensors"))
    debugImplementation(project(":core:ads"))
    if (releaseAds) releaseImplementation(project(":core:ads"))
    implementation(libs.activity)
    implementation(libs.splashscreen)
    implementation(project(":core:designsystem"))
    implementation(project(":data:alarm"))
    implementation(project(":feature:home"))
    implementation(project(":feature:ring"))
}
