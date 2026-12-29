import org.gradle.jvm.tasks.Jar

group = "app.vibegram"

patches {
    about {
        name = "VibeGram Patches"
        description = "A small set of independently developed patches."
        source = "https://github.com/AlexRahvalov/VibeGram-Patches"
        author = "Alex Rahvalov"
        contact = "GitHub: AlexRahvalov"
        license = "GPL-3.0-only"
        website = "https://github.com/AlexRahvalov/VibeGram-Patches"
    }
}

// Keep a non-release CI suffix only when no project version is assigned.
if (version.toString() == "unspecified") {
    tasks.named<Jar>("jar") {
        archiveVersion.set("ci")
    }
}
