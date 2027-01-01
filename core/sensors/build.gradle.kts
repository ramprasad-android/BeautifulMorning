plugins {
    alias(libs.plugins.library)
    alias(libs.plugins.android)
    id("morning.android")
}

android {
    namespace = "com.ramprasad.core.sensors"
}
