plugins {
    alias(libs.plugins.library)
    alias(libs.plugins.android)
    alias(libs.plugins.compose)
    alias(libs.plugins.kapt)
    alias(libs.plugins.hilt)
    id("goodmorningalarm.android")
}

android {
    namespace = "online.ramprasad.goodmorningalarm.feature.ring"
}

