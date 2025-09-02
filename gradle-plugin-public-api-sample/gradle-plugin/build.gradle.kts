plugins {
    `kotlin-dsl`
}

kotlin {
    jvmToolchain(17)
}

gradlePlugin {
    plugins {
        register("BuildEventsPlugin") {
            id = "build-events-plugin"
            implementationClass = "BuildEventsPlugin"
        }
    }
}
