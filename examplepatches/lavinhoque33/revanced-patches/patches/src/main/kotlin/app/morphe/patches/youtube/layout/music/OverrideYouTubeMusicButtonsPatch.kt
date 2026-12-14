/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 * Modified by lavinhoque33, 2026-11-13
 * Modified by lavin33, 2026-12-04
 */

package app.morphe.patches.youtube.layout.music

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patches.youtube.utils.compatibility.Constants.COMPATIBILITY_YOUTUBE
import app.morphe.patches.youtube.utils.patch.PatchList.OVERRIDE_YOUTUBE_MUSIC_BUTTONS
import app.morphe.patches.youtube.utils.settings.ResourceUtils.addPreference
import app.morphe.patches.youtube.utils.settings.settingsPatch
import app.morphe.util.findMutableMethodOf
import app.morphe.util.getFiveRegisters
import app.morphe.util.setExtensionIsPatchIncluded
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val EXTENSION_CLASS = "Lapp/morphe/extension/youtube/patches/OverrideYouTubeMusicButtonsPatch;"
private const val MUSIC_TARGET_PROTOCOL_CLASS = "Lapp/morphe/extension/shared/runtime/MusicTargetProtocol;"

private fun overrideYouTubeMusicManifestPatch() = resourcePatch {
    compatibleWith(COMPATIBILITY_YOUTUBE)

    execute {
        val manifestFile = get("AndroidManifest.xml")
        val manifestContent = manifestFile.readText()

        // Installed builds query launcher apps directly; a mounted build keeps the stock manifest.
        // QUERY_ALL_PACKAGES also exposes OEM media route providers that crash when unmarshalled.
        val queryTag = "<intent><action android:name=\"android.intent.action.MAIN\"/>" +
                "<category android:name=\"android.intent.category.LAUNCHER\"/></intent>"

        if (!manifestContent.contains(queryTag)) {
            manifestFile.writeText(
                if (manifestContent.contains("</queries>")) {
                    manifestContent.replace("</queries>", "$queryTag</queries>")
                } else {
                    manifestContent.replace(
                        "<application",
                        "<queries>$queryTag</queries>\n    <application"
                    )
                }
            )
        }
    }
}

@Suppress("unused")
val overrideYouTubeMusicButtonsPatch = bytecodePatch(
    OVERRIDE_YOUTUBE_MUSIC_BUTTONS.title,
    OVERRIDE_YOUTUBE_MUSIC_BUTTONS.summary,
) {
    dependsOn(settingsPatch)
    dependsOn(overrideYouTubeMusicManifestPatch())
    compatibleWith(COMPATIBILITY_YOUTUBE)

    execute {
        setExtensionIsPatchIncluded(EXTENSION_CLASS)
        addPreference(
            arrayOf(
                "PREFERENCE_SCREEN: GENERAL",
                "SETTINGS: HOOK_BUTTONS",
                "SETTINGS: OVERRIDE_YOUTUBE_MUSIC_BUTTONS"
            ),
            OVERRIDE_YOUTUBE_MUSIC_BUTTONS
        )

        // Android 10 and older check the original package before dispatching a deep link.
        AppDeepLinkEndpointFingerprint.let {
            it.method.apply {
                val index = it.instructionMatches[1].index
                replaceInstruction(
                    index,
                    "invoke-static { ${getFiveRegisters(index)} }, $EXTENSION_CLASS->" +
                            "getApplicationInfo(Landroid/content/pm/PackageManager;Ljava/lang/String;I)" +
                            "Landroid/content/pm/ApplicationInfo;"
                )
            }
        }

        classDefForEach { classDef ->
            if (classDef.type == EXTENSION_CLASS || classDef.type == MUSIC_TARGET_PROTOCOL_CLASS) {
                return@classDefForEach
            }
            var needsPatch = false
            classDef.methods.forEach { method ->
                if (method.implementation?.instructions?.any {
                        it.opcode == Opcode.INVOKE_VIRTUAL &&
                                (it as? ReferenceInstruction)?.reference?.let { ref ->
                                    val mRef = ref as? MethodReference
                                    mRef?.definingClass == "Landroid/content/Intent;" &&
                                            (mRef.name == "setPackage" || mRef.name == "setData" || mRef.name == "setComponent")
                                } == true
                    } == true) {
                    needsPatch = true
                }
            }

            if (needsPatch) {
                val mutableClass = mutableClassDefBy(classDef.type)
                classDef.methods.forEach { method ->
                    val instructions = method.implementation?.instructions?.toList() ?: return@forEach
                    val targetIndices = instructions.mapIndexedNotNull { index, instruction ->
                        if (instruction.opcode == Opcode.INVOKE_VIRTUAL) {
                            val ref = (instruction as? ReferenceInstruction)?.reference as? MethodReference
                            if (ref?.definingClass == "Landroid/content/Intent;") {
                                if (ref.name == "setPackage" && ref.parameterTypes == listOf("Ljava/lang/String;")) {
                                    index to "overrideSetPackage(Landroid/content/Intent;Ljava/lang/String;)Landroid/content/Intent;"
                                } else if (ref.name == "setData" && ref.parameterTypes == listOf("Landroid/net/Uri;")) {
                                    index to "overrideSetData(Landroid/content/Intent;Landroid/net/Uri;)Landroid/content/Intent;"
                                } else if (ref.name == "setComponent" && ref.parameterTypes == listOf("Landroid/content/ComponentName;")) {
                                    index to "overrideSetComponent(Landroid/content/Intent;Landroid/content/ComponentName;)Landroid/content/Intent;"
                                } else null
                            } else null
                        } else null
                    }

                    if (targetIndices.isNotEmpty()) {
                        val mutableMethod = mutableClass.findMutableMethodOf(method)
                        targetIndices.reversed().forEach { (index, methodDescriptor) ->
                            val instruction = instructions[index]
                            val invokeString = if (instruction is RegisterRangeInstruction) {
                                "invoke-static/range {v${instruction.startRegister} .. v${instruction.startRegister + instruction.registerCount - 1}}"
                            } else {
                                val i = instruction as FiveRegisterInstruction
                                "invoke-static {v${i.registerC}, v${i.registerD}}"
                            }

                            mutableMethod.replaceInstruction(
                                index,
                                "$invokeString, $EXTENSION_CLASS->$methodDescriptor"
                            )
                        }
                    }
                }
            }
        }
    }
}
