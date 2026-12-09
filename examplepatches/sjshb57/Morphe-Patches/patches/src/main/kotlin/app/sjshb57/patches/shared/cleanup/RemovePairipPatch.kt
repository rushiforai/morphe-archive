package app.sjshb57.patches.shared.cleanup

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.removeClasses
import app.morphe.patcher.patch.resourceXml
import app.sjshb57.patches.shared.compat.AppCompatibilities
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.DualReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.Reference
import java.util.logging.Logger

private const val PAIRIP_PREFIX = "Lcom/pairip/"
private const val PAIRIP_PACKAGE = "com.pairip."
private const val DEFAULT_APPLICATION = "Landroid/app/Application;"

private val logger = Logger.getLogger("RemovePairip")

private fun isReferencedOutsidePairip(type: String): Boolean {
    val javaName = type.removePrefix("L").removeSuffix(";").replace('/', '.')
    fun Any?.referencesType() = this?.toString()?.let { type in it || javaName in it } == true

    fun Reference?.referencesClass() = when (this) {
        is FieldReference -> definingClass.referencesType() || this.type.referencesType()
        is MethodReference -> definingClass.referencesType() || returnType.referencesType() ||
            parameterTypes.any { it.referencesType() }
        is TypeReference -> this.type.referencesType()
        is StringReference -> string.referencesType()
        else -> referencesType()
    }

    var referenced = false
    classDefForEach { classDef ->
        if (referenced || classDef.type == type || classDef.type.startsWith(PAIRIP_PREFIX))
            return@classDefForEach

        referenced = classDef.superclass.referencesType() ||
            classDef.interfaces.any { it.referencesType() } ||
            classDef.annotations.any { it.referencesType() } ||
            classDef.fields.any { field ->
                field.type.referencesType() || field.initialValue.referencesType() ||
                    field.annotations.any { it.referencesType() }
            } || classDef.methods.any { method ->
                method.returnType.referencesType() ||
                    method.parameterTypes.any { it.referencesType() } ||
                    method.annotations.any { it.referencesType() } ||
                    method.parameters.any { parameter -> parameter.annotations.any { it.referencesType() } } ||
                    method.implementation?.let { implementation ->
                        implementation.tryBlocks.any { block ->
                            block.exceptionHandlers.any { it.exceptionType.referencesType() }
                        } || implementation.instructions.any { instruction ->
                            (instruction as? ReferenceInstruction)?.reference.referencesClass() ||
                                (instruction as? DualReferenceInstruction)?.reference2.referencesClass()
                        }
                    } == true
            }
    }
    return referenced
}

private fun findConstantClass(): String? {
    val candidates = mutableListOf<String>()
    classDefForEach { classDef ->
        if (classDef.type.startsWith(PAIRIP_PREFIX) || classDef.superclass != "Ljava/lang/Object;" ||
            classDef.annotations.any() || classDef.methods.any() || classDef.instanceFields.any()
        ) return@classDefForEach

        val name = classDef.type.substringAfterLast('/').removeSuffix(";")
        if (name.length < 24 || !name.all { it in 'a'..'z' }) return@classDefForEach

        val fields = classDef.staticFields.toList()
        if (fields.size >= 2 && fields.all {
                it.type == "I" && AccessFlags.STATIC.isSet(it.accessFlags) &&
                    AccessFlags.FINAL.isSet(it.accessFlags)
            }) candidates += classDef.type
    }

    val unreferenced = candidates.filterNot(::isReferencedOutsidePairip)
    if (unreferenced.size > 1) logger.warning("Multiple unused constant class candidates; skipping removal.")
    return unreferenced.singleOrNull()
}

@Suppress("unused")
val removePairipPatch = patch(
    name = "Remove pairip protection",
    description = "Removes Pairip classes and unused constant holder, and restores the original Application.",
    default = true
) {
    compatibleWith(AppCompatibilities.NEAT_READER)
    category("Cleanup")

    execute {
        resourceXml("AndroidManifest.xml").use { manifest ->
            val root = manifest.root
            val application = root.children("application").single()
            val packageName = root.attribute("package").orEmpty()

            fun resolve(name: String?): String = when {
                name.isNullOrEmpty() -> ""
                name.startsWith('.') -> packageName + name
                '.' !in name -> "$packageName.$name"
                else -> name
            }

            val name = resolve(application.attribute("android:name"))
            if (name.startsWith(PAIRIP_PACKAGE)) {
                var type = "L${name.replace('.', '/')};"
                val visited = mutableSetOf<String>()
                while (type.startsWith(PAIRIP_PREFIX)) {
                    if (!visited.add(type)) throw PatchException("Cyclic Application hierarchy: $type")
                    type = classDefByOrNull(type)?.superclass
                        ?: throw PatchException("Could not resolve the original Application: $type")
                }
                if (type == DEFAULT_APPLICATION) {
                    application.removeAttribute("android:name")
                } else {
                    if (classDefByOrNull(type) == null) throw PatchException("Missing Application class: $type")
                    application.setAttribute("android:name", type.removePrefix("L").removeSuffix(";").replace('/', '.'))
                }
            }

            listOf("android:appComponentFactory", "android:backupAgent").forEach { attr ->
                if (resolve(application.attribute(attr)).startsWith(PAIRIP_PACKAGE)) application.removeAttribute(attr)
            }
            val componentTags = setOf("activity", "activity-alias", "service", "receiver", "provider")
            application.children.filter { element ->
                element.tag in componentTags && listOf("android:name", "android:targetActivity").any { attr ->
                    resolve(element.attribute(attr)).startsWith(PAIRIP_PACKAGE)
                }
            }.forEach { it.remove() }
            root.children("uses-permission").filter {
                it.attribute("android:name") == "com.android.vending.CHECK_LICENSE"
            }.forEach { it.remove() }
        }

        val constantClass = findConstantClass()
        removeClasses { it.type.startsWith(PAIRIP_PREFIX) || it.type == constantClass }
    }
}
