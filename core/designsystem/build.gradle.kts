plugins {
    alias(libs.plugins.library)
    alias(libs.plugins.android)
    alias(libs.plugins.compose)
    id("morning.android")
}

android {
    namespace = "com.beautifulmorning.alarm.core.designsystem"
}

