// The Morphe Gradle plugin includes a :patches project by convention for every build that applies
// it. This nested build only produces the extension dex, so the directory exists with no sources;
// the patch sources themselves live in the Kotlin project at the repository root and are compiled
// by build.sh.
patches {
    about {
        name = "GLYPHCHEMY"
        description = "A Morphe patch collection for Gboard."
        source = "https://github.com/assc0d3r/GLYPHCHEMY"
        author = "assc0d3r"
        contact = "https://github.com/assc0d3r/GLYPHCHEMY/issues"
        website = "https://github.com/assc0d3r/GLYPHCHEMY"
        license = "GPL-3.0-or-later"
    }
}
