import com.reandroid.apk.ApkModule
import com.reandroid.arsc.chunk.xml.ResXmlElement
import java.io.File

fun main(args: Array<String>) {
    val vendor = if (args.firstOrNull() == "--morphe8") "app.morphe" else "app.revanced"
    val apk = ApkModule.loadApkFile(File(args.dropWhile { it == "--morphe8" }.single()))
    try {
        val manifest = apk.androidManifest
        check(manifest.packageName == "com.google.android.apps.bard.morphe")
        val queries = manifest.manifestElement.getElements("queries").asSequence().toList()
        val packages = queries.flatMap { q -> (q as ResXmlElement).getElements("package").asSequence().toList() }
        val names = packages.map { (it as ResXmlElement).searchAttributeByName("name")?.dataAsString }
        for (target in listOf("com.google.android.googlequicksearchbox.morphe", "$vendor.android.gms")) {
            check(names.count { it == target } == 1) { "Gemini must explicitly query $target exactly once: $names" }
        }
        println("Gemini manifest verified: Google clone and microG visible exactly once")
    } finally { apk.close() }
}
