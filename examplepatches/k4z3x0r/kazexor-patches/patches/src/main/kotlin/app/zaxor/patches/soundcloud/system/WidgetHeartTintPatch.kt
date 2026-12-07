// patches/src/main/kotlin/app/zaxor/patches/soundcloud/system/WidgetHeartTintPatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Dynamic album-art contrast-fitted tint on player widget heart
// Derived from Allvoid/arsound PlayerWidgetHeartPatch (GPL-3.0).

package app.zaxor.patches.soundcloud.system

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.patch
import app.zaxor.patches.soundcloud.settings.soundCloudSettingsMenuPatch
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.CATEGORY_SYSTEM
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.COMPATIBILITY_SOUNDCLOUD
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.SC_ROOT
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.WIDGET_HEART_CLASS
import app.zaxor.patches.soundcloud.shared.SoundCloudFeatureId
import app.zaxor.patches.soundcloud.shared.exactMethod
import app.zaxor.patches.soundcloud.shared.indexOfFirstOrThrow
import app.zaxor.patches.soundcloud.shared.markSoundCloudFeatureApplied
import app.zaxor.patches.soundcloud.shared.methodRefOrNull
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

@Suppress("unused")
val widgetHeartTintPatch = patch(
    name = "Dynamic cover-tinted widget heart",
    description = "Extracts a contrast-fitted accent color from the playing track's album cover and dynamically tints the home screen player widget heart icon.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_SOUNDCLOUD)
    category(CATEGORY_SYSTEM)
    dependsOn(soundCloudSettingsMenuPatch)

    execute {
        markSoundCloudFeatureApplied(SoundCloudFeatureId.WIDGET_HEART_TINT)

        val builderType = "${SC_ROOT}playback/widget/PlayerWidgetRemoteViewsBuilder;"
        val bitmapFields = classDefBy(builderType).fields.count { it.type == "Landroid/graphics/Bitmap;" }
        if (bitmapFields != 1) {
            throw PatchException("SoundCloud $builderType holds $bitmapFields Bitmap fields (expected 1)")
        }

        val buildMethod = exactMethod(
            builderType,
            returnType = "${SC_ROOT}playback/widget/PlayerWidgetRemoteViews;",
            parameters = listOf(
                "Landroid/content/Context;",
                "${SC_ROOT}playback/widget/WidgetIntentFactory;",
                "${SC_ROOT}playback/widget/WidgetResourceProvider;",
            ),
        )
        buildMethod.indexOfFirstOrThrow(what = "RemoteViews.setImageViewBitmap") { insn ->
            insn.opcode == Opcode.INVOKE_VIRTUAL && insn.methodRefOrNull()?.let {
                it.definingClass == "Landroid/widget/RemoteViews;" && it.name == "setImageViewBitmap"
            } == true
        }
        val returnIndices = buildMethod.instructions.withIndex()
            .filter { it.value.opcode == Opcode.RETURN_OBJECT }
            .map { it.index }
            .sortedDescending()
        if (returnIndices.isEmpty()) {
            throw PatchException("SoundCloud PlayerWidgetRemoteViewsBuilder has no return-object exits")
        }
        for (idx in returnIndices) {
            val reg = (buildMethod.getInstruction(idx) as OneRegisterInstruction).registerA
            buildMethod.addInstructions(
                idx,
                "invoke-static/range { v$reg .. v$reg }, $WIDGET_HEART_CLASS->tint(Landroid/widget/RemoteViews;)V",
            )
        }
        buildMethod.addInstructions(
            0,
            "invoke-static { p0, p1 }, $WIDGET_HEART_CLASS->begin(Ljava/lang/Object;Landroid/content/Context;)V",
        )
    }
}
