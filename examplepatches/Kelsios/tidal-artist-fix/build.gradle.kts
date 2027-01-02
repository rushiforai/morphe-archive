import org.gradle.api.tasks.Copy

tasks.register<Copy>("copyMppToDist") {
    group = "distribution"
    description = "Copies the compiled .mpp patch bundle to dist/"
    dependsOn(":patches:buildAndroid")

    from(layout.projectDirectory.dir("patches/build/libs")) {
        include("patches-${project.version}.mpp")
        rename { "tidal-artist-fix-${project.version}.mpp" }
    }
    into(layout.projectDirectory.dir("dist"))
}
