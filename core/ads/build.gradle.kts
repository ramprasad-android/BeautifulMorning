plugins {
    alias(libs.plugins.library)
    alias(libs.plugins.android)
    alias(libs.plugins.compose)
    id("goodmorningalarm.android")
}

android {
    namespace = "com.ramprasad.core.ads"
}

dependencies {
    implementation(libs.ads)
    implementation(libs.consent)
    implementation(libs.coroutines)
}
