package dev.jason.gboardpatches.patches.gboard.shared.runtimeabi

import com.android.tools.smali.dexlib2.*
import com.android.tools.smali.dexlib2.dexbacked.DexBackedDexFile
import java.io.File

internal class DexRuntimeArtifactInventory private constructor(methods: List<RuntimeArtifactMethod>) : RuntimeArtifactInventory {
    private val byOwnerAndName = methods.groupBy { it.owner to it.name }
    override fun methods(owner: String, name: String): List<RuntimeArtifactMethod> = byOwnerAndName[owner to name].orEmpty()

    companion object {
        fun read(artifact: File): DexRuntimeArtifactInventory {
            require(artifact.isFile) { "Runtime extension artifact not found: $artifact" }
            val dex = artifact.inputStream().buffered().use { DexBackedDexFile.fromInputStream(Opcodes.getDefault(), it) }
            return DexRuntimeArtifactInventory(dex.classes.flatMap { cls ->
                cls.methods.map { m ->
                    RuntimeArtifactMethod(
                        cls.type, m.name, m.parameterTypes.joinToString(prefix = "(", postfix = ")${m.returnType}", separator = ""),
                        AccessFlags.STATIC.isSet(m.accessFlags),
                    )
                }
            })
        }
    }
}
