package util

import app.morphe.patcher.patch.loadPatchesFromJar
import com.google.gson.GsonBuilder
import com.google.gson.JsonArray
import com.google.gson.JsonObject
import java.io.File
import java.util.jar.JarFile

fun main(args: Array<String>) {
    require(args.size == 1) { "Expected a patch bundle path." }
    val bundle = File(args[0])
    val version = JarFile(bundle).use { it.manifest?.mainAttributes?.getValue("Version") }
        ?: error("Patch bundle has no Version in its manifest: $bundle")
    val patches = loadPatchesFromJar(setOf(bundle)).sortedBy { it.name }
    val arr = JsonArray()
    for (patch in patches) {
        val obj = JsonObject()
        obj.addProperty("name", patch.name)
        obj.addProperty("description", patch.description)
        obj.addProperty("default", patch.default)
        obj.addProperty("category", patch.category)
        val compatArr = JsonArray()
        patch.compatibility?.forEach { compat ->
            val c = JsonObject()
            c.addProperty("packageName", compat.packageName)
            c.addProperty("name", compat.name)
            c.addProperty("description", compat.description)
            c.addProperty("apkFileType", compat.apkFileType?.name)
            c.addProperty("appIconColor", compat.appIconColor?.let { "#%06X".format(it) })
            val sigs = JsonArray(); compat.signatures?.forEach { sigs.add(it) }
            c.add("signatures", sigs)
            c.addProperty("formFactor", compat.formFactor?.name)
            val targets = JsonArray()
            compat.targets.forEach { t ->
                val to = JsonObject()
                to.addProperty("version", t.version)
                val vc = JsonObject(); t.versionCodes?.forEach { (k, v) -> vc.addProperty(k.name, v) }
                to.add("versionCodes", if (t.versionCodes == null) null else vc)
                to.addProperty("isExperimental", t.isExperimental)
                to.addProperty("minSdk", t.minSdk)
                to.addProperty("description", t.description)
                targets.add(to)
            }
            c.add("targets", targets)
            compatArr.add(c)
        }
        obj.add("compatiblePackages", if (patch.compatibility == null) null else compatArr)
        val opts = JsonArray()
        patch.options.values.forEach { o ->
            val oo = JsonObject()
            oo.addProperty("key", o.key)
            oo.addProperty("title", o.title)
            oo.addProperty("description", o.description)
            oo.addProperty("required", o.required)
            oo.addProperty("type", o.type.toString())
            oo.add("default", GsonBuilder().create().toJsonTree(o.default))
            oo.add("values", GsonBuilder().create().toJsonTree(o.values))
            opts.add(oo)
        }
        obj.add("options", opts)
        arr.add(obj)
    }
    val root = JsonObject()
    root.addProperty("NOTE", "Do NOT manually edit this file. Regenerate with ./gradlew generatePatchesList on every release.")
    root.addProperty("version", version)
    root.add("patches", arr)
    File("../patches-list.json").writeText(
        GsonBuilder().serializeNulls().disableHtmlEscaping().setPrettyPrinting().create().toJson(root) + "\n"
    )
}
