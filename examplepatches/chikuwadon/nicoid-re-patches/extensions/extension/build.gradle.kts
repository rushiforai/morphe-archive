extension {
    name = "extensions/extension.mpe"
}

android {
    namespace = "app.nicoid.extension"
}



// AGP resolves lint in its own JRE configuration, independently from the
// settings classpath. Reuse only the compatibility-tested host-tool versions.
// Do not replace AGP's lint-gradle dependency or alter application/Patcher
// runtime configurations; these are ordinary, non-forcing constraints.
val lintToolCompatibility = listOf(
    "com.google.code.gson:gson:2.15.0",
    "com.google.errorprone:error_prone_annotations:2.54.0",
    "com.google.jimfs:jimfs:1.3.2",
    "com.google.protobuf:protobuf-java:3.25.9",
    "commons-codec:commons-codec:1.23.0",
    "commons-io:commons-io:2.22.0",
    "commons-logging:commons-logging:1.4.0",
    "org.apache.commons:commons-compress:1.28.0",
    "org.apache.httpcomponents:httpmime:4.5.14",
    "org.jetbrains:annotations:26.1.0",
    "org.ow2.asm:asm:9.11.1",
    "org.ow2.asm:asm-analysis:9.11.1",
    "org.ow2.asm:asm-commons:9.11.1",
    "org.ow2.asm:asm-tree:9.11.1"
)
configurations.configureEach {
    if (name == "androidLintTool") {
        check(isCanBeDeclared && isCanBeResolved && !isCanBeConsumed) {
            "AGP changed the lint tool configuration role; review its dependency constraints"
        }
        lintToolCompatibility.forEach { coordinate ->
            dependencyConstraints.add(
                project.dependencies.constraints.create(coordinate).apply {
                    because("Compatible isolated lint-tool update; keep AGP as the owning dependency")
                }
            )
        }
    }
}
