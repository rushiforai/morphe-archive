package app.morphe.patches.youtube.layout.fullscreen

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.string
import app.morphe.patcher.util.getReference
import app.morphe.patcher.xml.XmlElement
import app.morphe.patches.youtube.shared.Constants.COMPATIBILITY_YOUTUBE
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

internal const val EXTENSION_CLASS =
    "Lapp/morphe/extension/youtube/patches/fullscreen/YouTubeFullscreenFilter;"

internal const val TABLET_WATCH_EXTENSION_CLASS =
    "Lapp/morphe/extension/youtube/patches/fullscreen/YouTubeTabletWatchLayout;"

internal const val SLEEP_TIMER_EXTENSION_CLASS =
    "Lapp/morphe/extension/youtube/patches/fullscreen/YouTubeSleepTimerHelper;"

internal const val YOUTUBE_MAIN_ACTIVITY_CLASS =
    "Lcom/google/android/apps/youtube/app/watchwhile/MainActivity;"

internal const val PIVOT_BAR_CLASS =
    "Lcom/google/android/libraries/youtube/rendering/ui/pivotbar/PivotBar;"

/**
 * Version-agnostic YouTube compatibility matching any supported release
 * (including Morphe v2.5.0 recommended YouTube v21.35.448 and newer).
 */
internal val COMPATIBILITY_YOUTUBE_ANY = Compatibility(
    name = "YouTube",
    packageName = "com.google.android.youtube",
    apkFileType = ApkFileType.APK_REQUIRED,
    appIconColor = 0xFF0033,
    signatures = COMPATIBILITY_YOUTUBE.signatures,
    targets = listOf(
        AppTarget(
            version = null,
            minSdk = 26
        )
    )
)

internal object YtFullscreenMainActivityOnCreateFingerprint : Fingerprint(
    definingClass = YOUTUBE_MAIN_ACTIVITY_CLASS,
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;")
)

internal object YtFullscreenStatusBarBackgroundShowFingerprint : Fingerprint(
    classFingerprint = Fingerprint(
        accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
        returnType = "V",
        parameters = listOf(),
        filters = listOf(
            methodCall(smali = "Landroid/view/View;->bringToFront()V"),
            methodCall(smali = "Landroid/view/View;->getParent()Landroid/view/ViewParent;"),
            methodCall(smali = "Landroid/view/View;->bringToFront()V")
        )
    ),
    accessFlags = listOf(AccessFlags.PRIVATE, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf("I"),
    filters = listOf(
        methodCall(smali = "Landroid/view/View;->setVisibility(I)V"),
        methodCall(smali = "Landroid/view/View;->setBackgroundColor(I)V")
    )
)

private object YtPivotBarConstructorFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR),
    filters = listOf(
        string("com.google.android.apps.youtube.app.endpoint.flags")
    )
)

private object YtInitializeButtonsFingerprint : Fingerprint(
    classFingerprint = YtPivotBarConstructorFingerprint,
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    filters = listOf(
        string("FEvideo_picker")
    )
)

private object YtNavigationEnumFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.STATIC, AccessFlags.CONSTRUCTOR),
    strings = listOf(
        "PIVOT_HOME",
        "TAB_SHORTS",
        "CREATION_TAB_LARGE",
        "PIVOT_SUBSCRIPTIONS",
        "TAB_ACTIVITY",
        "VIDEO_LIBRARY_WHITE",
        "INCOGNITO_CIRCLE"
    ),
    custom = { _, classDef ->
        !classDef.type.startsWith("Lapp/morphe")
    }
)

private object YtPivotBarSetSelectedFingerprint : Fingerprint(
    definingClass = PIVOT_BAR_CLASS,
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf("I", "Z"),
    filters = listOf(
        methodCall(name = "setSelected")
    )
)

internal fun hookPivotBarEnumTrackingIfNeeded() {
    YtNavigationEnumFingerprint.clearMatch()
    val navigationEnumClassName = YtNavigationEnumFingerprint.matchOrNull()?.originalClassDef?.type ?: return

    YtPivotBarConstructorFingerprint.clearMatch()
    YtInitializeButtonsFingerprint.clearMatch()
    YtInitializeButtonsFingerprint.matchOrNull()?.method?.apply {
        val instrs = implementation?.instructions?.toList() ?: return@apply
        val alreadyHooked = instrs.any { insn ->
            val ref = (insn as? ReferenceInstruction)?.getReference<MethodReference>()
            ref != null && ref.definingClass == EXTENSION_CLASS && ref.name == "onNavigationEnumLoaded"
        }
        if (alreadyHooked) {
            return@apply
        }

        for (i in instrs.indices.reversed()) {
            if (i + 1 >= instrs.size || instrs[i + 1].opcode != Opcode.MOVE_RESULT_OBJECT) {
                continue
            }
            val insn = instrs[i]
            val ref = (insn as? ReferenceInstruction)?.getReference<MethodReference>() ?: continue
            val resultReg = (instrs[i + 1] as OneRegisterInstruction).registerA

            if ((insn.opcode == Opcode.INVOKE_STATIC || insn.opcode == Opcode.INVOKE_STATIC_RANGE)
                && ref.definingClass == navigationEnumClassName
                && ref.returnType == navigationEnumClassName
            ) {
                addInstruction(
                    i + 2,
                    "invoke-static/range { v$resultReg .. v$resultReg }, " +
                        "$EXTENSION_CLASS->onNavigationEnumLoaded(Ljava/lang/Enum;)V"
                )
            } else if ((insn.opcode == Opcode.INVOKE_VIRTUAL || insn.opcode == Opcode.INVOKE_VIRTUAL_RANGE)
                && ref.definingClass == PIVOT_BAR_CLASS
                && ref.returnType == "Landroid/view/View;"
            ) {
                val params = ref.parameterTypes
                val isImageResourceStyledTab = params.size == 4
                    && params[1].toString() == "Z"
                    && params[2].toString() == "I"
                val isStandardTab = params.firstOrNull()?.toString() == "Landroid/graphics/drawable/Drawable;"
                    || params.firstOrNull()?.toString() == "I"

                if (isImageResourceStyledTab) {
                    addInstruction(
                        i + 2,
                        "invoke-static/range { v$resultReg .. v$resultReg }, " +
                            "$EXTENSION_CLASS->onImageResourceTabLoaded(Landroid/view/View;)V"
                    )
                } else if (isStandardTab) {
                    addInstruction(
                        i + 2,
                        "invoke-static/range { v$resultReg .. v$resultReg }, " +
                            "$EXTENSION_CLASS->onNavigationTabLoaded(Landroid/view/View;)V"
                    )
                }
            }
        }
    }
}

internal fun hookPivotBarTabSelectedIfNeeded() {
    YtPivotBarSetSelectedFingerprint.clearMatch()
    YtPivotBarSetSelectedFingerprint.matchOrNull()?.let { match ->
        match.method.apply {
            val instrs = implementation?.instructions?.toList() ?: return@apply
            val alreadyHooked = instrs.any { insn ->
                val ref = (insn as? ReferenceInstruction)?.getReference<MethodReference>()
                ref != null && ref.definingClass == EXTENSION_CLASS && ref.name == "onPivotTabSelected"
            }
            if (alreadyHooked) {
                return@apply
            }

            val index = match.instructionMatches.first().index
            val call = getInstruction<FiveRegisterInstruction>(index)
            val viewRegister = call.registerC
            val selectedRegister = call.registerD

            addInstruction(
                index + 1,
                "invoke-static { v$viewRegister, v$selectedRegister }, " +
                    "$EXTENSION_CLASS->onPivotTabSelected(Landroid/view/View;Z)V"
            )
        }
    }
}

internal fun XmlElement.findByKey(key: String): XmlElement? {
    children.forEach { element ->
        val elementKey = element.attribute("android:key").orEmpty()
        if (elementKey == key || elementKey.startsWith("${key}_sort_by")) {
            return element
        }
        element.findByKey(key)?.let { return it }
    }
    return null
}

internal fun XmlElement.findParentOfKey(key: String): XmlElement? {
    children.forEach { element ->
        val elementKey = element.attribute("android:key").orEmpty()
        if (elementKey == key) {
            return this
        }
        element.findParentOfKey(key)?.let { return it }
    }
    return null
}
