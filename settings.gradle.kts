pluginManagement {
    repositories { google(); mavenCentral(); gradlePluginPortal() }
}
dependencyResolutionManagement {
    // JitPack: NewPipeExtractor is published only there.
    repositories { google(); mavenCentral(); maven("https://jitpack.io") }
}
rootProject.name = "yt-auto"
include(":app")
