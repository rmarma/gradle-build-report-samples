plugins {
    application
    alias(libs.plugins.kotlin.jvm)
}

kotlin {
    jvmToolchain(17)
}

application {
    mainClass.set("MainKt")
}

dependencies {
    implementation(libs.gradle.tooling.api)
    runtimeOnly(libs.slf4j.simple)
}
