package app.morphe.patches.brave

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.BytecodePatch
import app.morphe.patcher.patch.ResourcePatch
import app.morphe.patcher.patch.ResourcePatchContext
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

internal const val MORPHE_SETTINGS_PATCH_NAME = "Morphe Patches Settings"
internal const val MORPHE_SETTINGS_CLASS = "Lapp/morphe/extension/brave/MorpheSettings;"
internal const val MORPHE_PREFS_CLASS = "Lapp/morphe/extension/brave/MorphePrefs;"
internal const val BRAVE_MAIN_PREFS_CLASS =
    "Lorg/chromium/chrome/browser/settings/BraveMainPreferencesBase;"
internal const val BRAVE_SETTINGS_ACTIVITY_CLASS =
    "Lorg/chromium/chrome/browser/settings/BraveSettingsActivity;"
internal const val MORPHE_MARKERS_ASSET_DIR = "assets/morphe_patches"

/** Writes an empty marker file under `assets/morphe_patches/<patchId>` with zero cross-patch conflict. */
internal fun ResourcePatchContext.writeMorphePatchMarker(patchId: String) {
    val marker = get("$MORPHE_MARKERS_ASSET_DIR/$patchId")
    marker.parentFile?.mkdirs()
    marker.writeText("1")
}

private val braveMorpheSettingsResourcePatch: ResourcePatch = resourcePatch(
    name = "$MORPHE_SETTINGS_PATCH_NAME resources",
    description = "Prepares the Morphe Patches marker directory inside Brave assets.",
    default = true,
) {
    compatibleWith(*braveCompatibilities(stableExperimental = false, betaNightlyExperimental = false).toTypedArray())
    execute {
        val dir = get(MORPHE_MARKERS_ASSET_DIR)
        dir.mkdirs()
    }
}

@Suppress("unused")
val braveMorpheSettingsPatch: BytecodePatch = bytecodePatch(
    name = MORPHE_SETTINGS_PATCH_NAME,
    description = "Adds a native-styled \"Morphe Patches\" section at the very top of Brave's " +
        "Settings page with live toggles for installed patches and their features. " +
        "Matches Brave light, dark, and AMOLED themes.",
    default = true,
) {
    dependsOn(braveMorpheSettingsResourcePatch)
    extendWith("extensions/extension.mpe")
    compatibleWith(*braveCompatibilities(stableExperimental = false, betaNightlyExperimental = false).toTypedArray())

    execute {
        val classesByType = mutableMapOf<String, com.android.tools.smali.dexlib2.iface.ClassDef>()
        classDefForEach { classesByType[it.type] = it }

        val activityType = if (BRAVE_SETTINGS_ACTIVITY_CLASS in classesByType) {
            BRAVE_SETTINGS_ACTIVITY_CLASS
        } else {
            error("Unable to locate $BRAVE_SETTINGS_ACTIVITY_CLASS in target Brave APK")
        }

        fun findLifecycleOwner(startType: String, methodName: String): com.android.tools.smali.dexlib2.iface.ClassDef? {
            val visited = mutableSetOf<String>()
            var cursor: String? = startType
            while (cursor != null &&
                !cursor.startsWith("Landroid/") &&
                !cursor.startsWith("Landroidx/") &&
                visited.add(cursor)
            ) {
                val cls = classesByType[cursor] ?: break
                val match = cls.methods.firstOrNull {
                    it.name == methodName &&
                        it.parameterTypes.isEmpty() &&
                        it.returnType == "V" &&
                        it.implementation != null &&
                        !com.android.tools.smali.dexlib2.AccessFlags.ABSTRACT.isSet(it.accessFlags)
                }
                if (match != null) return cls
                cursor = cls.superclass
            }
            return null
        }

        fun hookLifecycle(methodName: String, helperMethod: String, afterSuper: Boolean): String {
            val existingOwner = findLifecycleOwner(activityType, methodName)
            if (existingOwner != null) {
                val method = mutableClassDefBy(existingOwner).methods.first {
                    it.name == methodName && it.parameterTypes.isEmpty() && it.returnType == "V"
                }
                val insertAt = if (afterSuper) {
                    val superIdx = method.implementation!!.instructions.toList().indexOfFirst { insn ->
                        (insn.opcode == Opcode.INVOKE_SUPER || insn.opcode == Opcode.INVOKE_SUPER_RANGE) &&
                            ((insn as? ReferenceInstruction)?.reference as? MethodReference)?.name == methodName
                    }
                    if (superIdx >= 0) superIdx + 1 else 0
                } else {
                    0
                }
                method.addInstructions(
                    insertAt,
                    "invoke-static/range {p0 .. p0}, $MORPHE_SETTINGS_CLASS->$helperMethod(Landroid/app/Activity;)V",
                )
                return "hooked:${existingOwner.type}->$methodName()V@$insertAt"
            }

            val targetClass = mutableClassDefBy(activityType)
            val superType = targetClass.superclass
                ?: error("Target settings activity $activityType has no superclass")
            val newMethod = app.morphe.patcher.util.proxy.mutableTypes.MutableMethod(
                com.android.tools.smali.dexlib2.immutable.ImmutableMethod(
                    activityType,
                    methodName,
                    emptyList(),
                    "V",
                    com.android.tools.smali.dexlib2.AccessFlags.PUBLIC.value,
                    emptySet(),
                    emptySet(),
                    com.android.tools.smali.dexlib2.builder.MutableMethodImplementation(1),
                ),
            )
            val body = if (afterSuper) {
                """
                    invoke-super/range {p0 .. p0}, $superType->$methodName()V
                    invoke-static/range {p0 .. p0}, $MORPHE_SETTINGS_CLASS->$helperMethod(Landroid/app/Activity;)V
                    return-void
                """.trimIndent()
            } else {
                """
                    invoke-static/range {p0 .. p0}, $MORPHE_SETTINGS_CLASS->$helperMethod(Landroid/app/Activity;)V
                    invoke-super/range {p0 .. p0}, $superType->$methodName()V
                    return-void
                """.trimIndent()
            }
            newMethod.addInstructions(0, body)
            targetClass.methods.add(newMethod)
            return "synthesized:$activityType->$methodName()V"
        }

        val resumeInfo = hookLifecycle("onResume", "attachToActivity", afterSuper = true)
        val pauseInfo = hookLifecycle("onPause", "detachFromActivity", afterSuper = false)
        println("[Morphe Settings] $resumeInfo, $pauseInfo")
    }
}
