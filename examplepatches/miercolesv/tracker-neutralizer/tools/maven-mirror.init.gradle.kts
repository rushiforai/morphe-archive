// Gradle init script: resolve Maven Central artifacts from Google's mirror.
// Used when repo.maven.apache.org rate-limits the build (HTTP 429). Gradle stops at a 429
// instead of trying the next repository, so every Maven Central URL is rewritten to the
// mirror and Google Maven is tried right after it (the plugin portal would otherwise
// redirect Google artifacts to Maven Central).
// Install: copy to ~/.gradle/init.d/ (tools/setup_build_env.sh does this), or pass
// --init-script tools/maven-mirror.init.gradle.kts.

val mirror = "https://maven-central.storage-download.googleapis.com/maven2/"
val googleMaven = "https://dl.google.com/dl/android/maven2/"
val centralHosts = setOf("repo.maven.apache.org", "repo1.maven.org")

fun RepositoryHandler.rewriteCentral() {
    all {
        if (this is MavenArtifactRepository && url.host in centralHosts) setUrl(mirror)
    }
}

fun RepositoryHandler.useMirror() {
    rewriteCentral()
    if (none { it is MavenArtifactRepository && it.name == "MirrorGoogle" }) {
        val g = maven { setUrl(googleMaven); name = "MirrorGoogle" }
        remove(g); addFirst(g)
        val m = maven { setUrl(mirror); name = "MirrorCentral" }
        remove(m); addFirst(m)
    }
}

beforeSettings {
    pluginManagement.repositories.useMirror()
    dependencyResolutionManagement.repositories.useMirror()
}

// Projects only get their own Maven Central entries rewritten: adding repositories to a
// project would make Gradle ignore the repositories declared in settings.
allprojects {
    buildscript.repositories.rewriteCentral()
    repositories.rewriteCentral()
}
