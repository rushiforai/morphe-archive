package hooman.morphe.patches.swiftkey.layout

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import hooman.morphe.patches.swiftkey.mods.modsSettingsScreenPatch
import hooman.morphe.patches.swiftkey.swiftKeyCompatibility
import java.io.File
import java.util.zip.ZipInputStream

private const val RUNTIME_CLASS = "Lapp/morphe/extension/swiftkey/ChykSymbolsRuntime;"

private val chykSymbolsResourcesPatch = resourcePatch(
    description = "Добавляет файлы цифровой и символьной панелей 123 / ¿↔ из мода kureichyk (типографика, ударение, неразрывный пробел, BB-коды).",
) {
    compatibleWith(swiftKeyCompatibility)

    execute {
        val cl = object {}.javaClass.classLoader
        val stream = cl.getResourceAsStream("swiftkey/chyk-symbols.zip")
            ?: error("Missing bundled chyk symbols archive: swiftkey/chyk-symbols.zip")
        ZipInputStream(stream).use { zip ->
            var entry = zip.nextEntry
            while (entry != null) {
                val name = entry.name
                if (!entry.isDirectory) {
                    val outFile: File = get(name)
                    outFile.parentFile?.mkdirs()
                    outFile.outputStream().use { out -> zip.copyTo(out) }
                }
                zip.closeEntry()
                entry = zip.nextEntry
            }
        }
    }
}

@Suppress("unused")
val chykSymbolsPatch = bytecodePatch(
    name = "Цифровая панель 123 (типографика, ударение, BB-коды)",
    description = "Добавляет в «Настройки мода» переключатель (выключен по умолчанию) для цифровой и символьной панелей 123 / ¿↔ из мода kureichyk: цифры по центру, кнопка неразрывного пробела, знак ударения по долгому нажатию на точку, полный набор тире/кавычек/валют и шаблоны BB-кодов для 4PDA.",
    default = false,
) {
    compatibleWith(swiftKeyCompatibility)
    dependsOn(chykSymbolsResourcesPatch, modsSettingsScreenPatch)
    extendWith("extensions/swiftkey.mpe")

    execute {
        // Find raw layout resource stream wrapper: <init>(I, Resources) calling openRawResourceFd + openRawResource.
        var targetType: String? = null
        classDefForEach { cls ->
            if (targetType != null) return@classDefForEach
            for (m in cls.methods) {
                if (m.name != "<init>") continue
                if (m.parameterTypes.size != 2 ||
                    m.parameterTypes[0].toString() != "I" ||
                    m.parameterTypes[1].toString() != "Landroid/content/res/Resources;"
                ) continue
                val impl = m.implementation ?: continue
                var hasFd = false
                var hasOpen = false
                for (insn in impl.instructions) {
                    val ref = (insn as? ReferenceInstruction)?.reference?.toString() ?: continue
                    if (ref == "Landroid/content/res/Resources;->openRawResourceFd(I)Landroid/content/res/AssetFileDescriptor;") {
                        hasFd = true
                    } else if (ref == "Landroid/content/res/Resources;->openRawResource(I)Ljava/io/InputStream;") {
                        hasOpen = true
                    }
                }
                if (hasFd && hasOpen) {
                    targetType = cls.type
                    break
                }
            }
        }

        val resolvedType = targetType
            ?: throw PatchException("Could not find raw layout resource wrapper <init>(I, Resources)")

        val ctor = mutableClassDefBy(resolvedType).methods.first {
            it.name == "<init>" &&
                it.parameterTypes.size == 2 &&
                it.parameterTypes[0].toString() == "I" &&
                it.parameterTypes[1].toString() == "Landroid/content/res/Resources;"
        }
        val superIdx = ctor.implementation!!.instructions.indexOfFirst {
            it.opcode == Opcode.INVOKE_DIRECT
        }
        if (superIdx < 0) {
            throw PatchException("Could not find super.<init>() in $resolvedType.<init>(I, Resources)")
        }

        // Insert right after super.<init>() so p1 (resId) is remapped before storing/opening.
        ctor.addInstructions(
            superIdx + 1,
            """
                invoke-static {p2, p1}, $RUNTIME_CLASS->resolveRawId(Landroid/content/res/Resources;I)I
                move-result p1
            """.trimIndent(),
        )
    }
}
