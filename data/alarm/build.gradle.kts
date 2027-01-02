plugins {
    alias(libs.plugins.library)
    alias(libs.plugins.android)
    alias(libs.plugins.kapt)
    alias(libs.plugins.hilt)
    id("goodmorningalarm.android")
}

android {
    namespace = "online.ramprasad.goodmorningalarm.data.alarm"
}

dependencies {
    api(project(":core:model"))
    api(libs.coroutines)
}
