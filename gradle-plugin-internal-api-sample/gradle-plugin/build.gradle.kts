plugins {
    `kotlin-dsl`
}

kotlin {
    jvmToolchain(17)
}

gradlePlugin {
    plugins {
        register("BuildOperationsPlugin") {
            id = "build-operations-plugin"
            implementationClass = "BuildOperationsPlugin"
        }
    }
}
