// Avenger EV battery bridge: runtime half of the "Avenger EV battery bridge" patch.
// Plain Java, no dependencies; compiled to extensions/avenger.mpe and merged into Maps.
extension { name = "extensions/avenger.mpe" }

android {
    namespace = "it.jeep.avenger.maps"
    defaultConfig { minSdk = 29 }
}

configurations.configureEach {
    exclude(group = "org.jetbrains.kotlin", module = "kotlin-stdlib")
    exclude(group = "org.jetbrains", module = "annotations")
}

// Embeds a default Avenger energy model (serialized cbrq, base64) when one is available at build time.
// Source: -PavengerVem=<file>, else extensions/avenger/vem/avenger_vem.b64, else maps-patch/vem/avenger_vem.b64 (next to the morphe/ folder), else none.
// Generated at configuration time so every build picks up the current file.
val generatedDir = layout.buildDirectory.dir("generated/avengerVem/java").get().asFile
val vemFile = providers.gradleProperty("avengerVem").orNull?.let { file(it) }
    ?: file("vem/avenger_vem.b64").takeIf { it.exists() }      // public repo: model built by vem/build_vem.py
    ?: rootProject.file("../../vem-live/avenger_vem_src1.b64").takeIf { it.exists() }
    ?: rootProject.file("../../../vem/avenger_vem.b64")
run {
    val b64 = if (vemFile.exists()) vemFile.readText().filterNot { it.isWhitespace() } else ""
    require(b64.all { it.isLetterOrDigit() || it == '+' || it == '/' || it == '=' }) { "$vemFile is not base64" }
    val dir = generatedDir.resolve("it/jeep/avenger/maps").apply { mkdirs() }
    // javac limits one string constant to 65535 bytes: split.
    val chunks = b64.chunked(30000).joinToString(",\n        ") { "\"$it\"" }
    val text = """
        |package it.jeep.avenger.maps;
        |
        |/** Generated from ${vemFile.name}: ${if (b64.isEmpty()) "absent, no default VEM" else "${b64.length} base64 chars"}. */
        |final class DefaultVem {
        |    private DefaultVem() {}
        |    static final String[] B64 = {${if (chunks.isEmpty()) "" else "\n        $chunks\n    "}};
        |}
        |""".trimMargin()
    val out = dir.resolve("DefaultVem.java")
    if (!out.exists() || out.readText() != text) out.writeText(text)
    logger.lifecycle("Avenger default VEM: " + if (b64.isEmpty()) "none ($vemFile missing)" else "${b64.length} chars from $vemFile")
}
android.sourceSets.getByName("main").java.srcDir(generatedDir)
