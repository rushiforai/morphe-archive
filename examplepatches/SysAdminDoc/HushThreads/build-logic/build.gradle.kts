plugins {
    `java-gradle-plugin`
}

tasks.withType<JavaCompile>().configureEach {
    options.release.set(17)
    options.encoding = "UTF-8"
    options.compilerArgs.addAll(listOf("-Xlint:all", "-Werror"))
}

gradlePlugin {
    plugins {
        create("buildLogic") {
            id = "hushthreads.build-logic"
            implementationClass = "app.morphe.hushthreads.buildlogic.BuildLogicPlugin"
        }
    }
}
