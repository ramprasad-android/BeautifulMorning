plugins {
    alias(libs.plugins.library)
    alias(libs.plugins.android)
    alias(libs.plugins.compose)
    alias(libs.plugins.kapt)
    alias(libs.plugins.hilt)
    id("morning.android")
}

android {
    namespace = "com.beautifulmorning.alarm.feature.ring"
}

