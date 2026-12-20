package oto.patches

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.folderOption
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.morphe.patcher.patch.resourceXml
import java.io.File

private const val LAUNCHER_ICON = "oto_custom_launcher"
private const val BACKGROUND = "morphe_adaptive_background_custom.png"
private const val FOREGROUND = "morphe_adaptive_foreground_custom.png"
private const val MONOCHROME = "morphe_adaptive_monochrome_custom.xml"
private val densities = listOf("mdpi", "hdpi", "xhdpi", "xxhdpi", "xxxhdpi")

@Suppress("unused")
val customAppIconPatch = patch(
    name = "Icona app personalizzata",
    description = "Usa un’icona adattiva esportata dall’editor di Morphe Manager.",
    default = false,
) {
    compatibleWith(otoTarget)
    val customIcon by folderOption(
        key = "customIcon",
        title = "Cartella dell’icona",
        description = "Seleziona la cartella esportata da Morphe che contiene le sottocartelle mipmap e, se presente, drawable.",
        required = true,
    )
    execute {
        verifyTarget()
        val directory = customIcon?.takeIf { it.isNotBlank() }?.let(::File)
            ?: throw PatchException("Seleziona la cartella dell’icona esportata da Morphe.")
        if (!directory.isDirectory) throw PatchException("La cartella dell’icona non è accessibile.")

        val layers = densities.mapNotNull { density ->
            val folder = directory.resolve("mipmap-$density")
            if (!folder.exists()) return@mapNotNull null
            val background = folder.resolve(BACKGROUND)
            val foreground = folder.resolve(FOREGROUND)
            if (!background.isFile || !foreground.isFile) {
                throw PatchException("Icona incompleta in mipmap-$density: servono $BACKGROUND e $FOREGROUND.")
            }
            Triple(density, background, foreground)
        }
        if (layers.isEmpty()) throw PatchException("Seleziona la cartella che contiene le sottocartelle mipmap dell’icona.")

        val monochrome = directory.resolve("drawable/$MONOCHROME").takeIf(File::isFile)
        for ((density, background, foreground) in layers) {
            copyIconFile(background, "mipmap-$density/${LAUNCHER_ICON}_background.png")
            copyIconFile(foreground, "mipmap-$density/${LAUNCHER_ICON}_foreground.png")
        }
        writeAdaptiveIcon("v26")
        if (monochrome != null) {
            copyIconFile(monochrome, "drawable/${LAUNCHER_ICON}_monochrome.xml")
            writeAdaptiveIcon("v33")
        }

        resourceXml("AndroidManifest.xml").use { manifest ->
            val application = manifest.root.children("application").singleOrNull()
                ?: throw PatchException("Icona app personalizzata: elemento application assente o ambiguo.")
            if (!application.hasAttribute("android:icon") || !application.hasAttribute("android:roundIcon")) {
                throw PatchException("Icona app personalizzata: riferimenti all’icona di Oto assenti.")
            }
            application.setAttribute("android:icon", "@mipmap/$LAUNCHER_ICON")
            application.setAttribute("android:roundIcon", "@mipmap/$LAUNCHER_ICON")
        }
    }
}

private fun copyIconFile(source: File, path: String) {
    val target = resourceFile("res/$path")
    target.parentFile.mkdirs()
    source.copyTo(target, overwrite = true)
}

private fun writeAdaptiveIcon(version: String) {
    val target = resourceFile("res/mipmap-anydpi-$version/$LAUNCHER_ICON.xml")
    target.parentFile.mkdirs()
    val monochrome = if (version == "v33") """
        <monochrome android:drawable="@drawable/${LAUNCHER_ICON}_monochrome" />
    """.trimIndent() else ""
    target.writeText("""
        <adaptive-icon xmlns:android="http://schemas.android.com/apk/res/android">
            <background android:drawable="@mipmap/${LAUNCHER_ICON}_background" />
            <foreground android:drawable="@mipmap/${LAUNCHER_ICON}_foreground" />
            $monochrome
        </adaptive-icon>
    """.trimIndent())
}
