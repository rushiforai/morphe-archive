package app.template.patches.firefox

import app.template.patches.shared.Constants.APP_FIREFOX
import app.template.patches.shared.Constants.APP_NIGHTLY
import app.morphe.patcher.extensions.InstructionExtensions.instructionsOrNull
import app.morphe.patcher.extensions.InstructionExtensions.removeInstruction
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByStrings
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.listDecodableFiles
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

// Test tag that Firefox puts on the toolbar divider (TopDividerColumn.kt).
private const val DIVIDER_TAG = "bottom_chrome_divider"

private val FIREFOX = Compatibility(
    name = "Firefox",
    packageName = "org.mozilla.firefox",
    apkFileType = ApkFileType.APK,
    appIconColor = 0xFF7139,
    targets = listOf(
        AppTarget(version = "162.0.3", isExperimental = true),
        AppTarget(version = "161.0.1", isExperimental = true),
    ),
)

// Settings screens are not Compose. AndroidX Preference draws their lines with this drawable.
private const val SETTINGS_DIVIDER = "preference_list_divider_material"

private val EMPTY_DIVIDER = """<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android">
    <size android:height="0dp" />
    <solid android:color="#00000000" />
</shape>
"""

private fun Instruction.string() =
    ((this as? ReferenceInstruction)?.reference as? StringReference)?.string

private fun Instruction.staticCall(): MethodReference? {
    if (opcode != Opcode.INVOKE_STATIC && opcode != Opcode.INVOKE_STATIC_RANGE) return null
    return (this as? ReferenceInstruction)?.reference as? MethodReference
}

private fun MethodReference.key() =
    "$definingClass->$name(${parameterTypes.joinToString("")})$returnType"

// A Compose divider returns nothing and takes a Modifier, a Color (long) and a Composer.
private fun MethodReference.looksLikeDivider(): Boolean {
    val types = parameterTypes.map { it.toString() }
    return returnType == "V" && "J" in types && "I" in types && types.any { it.startsWith("L") }
}

@Suppress("unused")
val removeDividersPatch = patch(
    name = "Remove divider lines",
    description = "Removes the gray lines in Settings, on the toolbars and in other Compose screens.",
    default = true,
) {
    compatibleWith(APP_FIREFOX, APP_NIGHTLY)

    execute {
        // Settings: make every version of the divider drawable empty.
        val settingsDividers = listDecodableFiles("res/**").filter {
            it.startsWith("res/drawable") &&
                it.substringAfterLast('/') == "$SETTINGS_DIVIDER.xml"
        }
        if (settingsDividers.isEmpty()) {
            throw PatchException("Settings divider drawable not found: $SETTINGS_DIVIDER")
        }
        settingsDividers.forEach { resourceFile(it).writeText(EMPTY_DIVIDER) }

        // 1. Find the divider function through the one call that is easy to identify.
        val dividers = mutableSetOf<String>()
        classDefByStrings(DIVIDER_TAG).forEach { classDef ->
            classDef.methods.forEach methods@{ method ->
                val code = method.implementation?.instructions?.toList() ?: return@methods
                val tagIndex = code.indexOfFirst { it.string() == DIVIDER_TAG }
                if (tagIndex < 0) return@methods
                code.drop(tagIndex + 1)
                    .mapNotNull { it.staticCall() }
                    .firstOrNull { it.looksLikeDivider() }
                    ?.let { dividers += it.key() }
            }
        }
        if (dividers.size != 1) {
            throw PatchException("Expected one divider function, found ${dividers.size}: $dividers")
        }

        // 2. Find every class that calls it.
        val callers = mutableListOf<String>()
        classDefForEach { classDef ->
            val calls = classDef.methods.any { method ->
                method.implementation?.instructions?.any { it.staticCall()?.key() in dividers } == true
            }
            if (calls) callers += classDef.type
        }

        // 3. Delete the calls.
        callers.forEach { type ->
            val classDef = mutableClassDefBy(type)
            classDef.methods.forEach methods@{ method ->
                val code = method.instructionsOrNull ?: return@methods
                for (index in code.indices.reversed()) {
                    if (code[index].staticCall()?.key() in dividers) method.removeInstruction(index)
                }
            }
        }
    }
}
