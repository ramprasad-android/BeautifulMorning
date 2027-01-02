plugins {
    alias(libs.plugins.library)
    alias(libs.plugins.android)
    alias(libs.plugins.compose)
    id("goodmorningalarm.android")
}

android {
    namespace = "online.ramprasad.goodmorningalarm.core.designsystem"
}

