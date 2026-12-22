/*
 * Copyright 2026 Hushfeed contributors
 * https://github.com/SysAdminDoc/hushfeed
 *
 * Built on icysymmetra/tiktok-patches-for-morphe (GPL-3.0).
 */
package app.morphe.patches.pinedrama.interaction.authorregion

import app.morphe.patcher.Fingerprint
import app.morphe.patches.pinedrama.interaction.blockauthor.currentVideoPatch
import app.morphe.patches.pinedrama.misc.extension.MainActivityOnCreateFingerprint
import app.morphe.patches.pinedrama.misc.extension.sharedExtensionPatch
import app.morphe.patches.pinedrama.misc.settings.SettingsStatusLoadFingerprint
import app.morphe.patches.pinedrama.misc.settings.configurableBytecodePatch as bytecodePatch
import app.morphe.patches.pinedrama.misc.settings.settingsPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.util.addInstruction
import app.morphe.util.getReference
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

internal const val AUTHOR_REGION_CLASS = "Lapp/morphe/extension/pinedrama/feed/AuthorRegion;"
internal const val VIDEO_AUTHOR_ROW_ASSEM =
    "Lcom/ss/android/ugc/aweme/feed/assem/videoauthorinfo/VideoAuthorInfoRelationAssem;"

/**
 * A video opened from a profile, a sound or search plays in DetailActivity, with the feed's own
 * author row, and a process restored with one open starts there with no main feed behind it.
 */
internal object DetailActivityOnCreateFingerprint : Fingerprint(
    definingClass = "Lcom/ss/android/ugc/aweme/detail/ui/DetailActivity;",
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
)

/**
 * The bind of the creator's row: the row component's one method taking an Object that isn't the
 * bridge, which reads it as the bound VideoItemParams first thing (`LLLLLJIL` on 48.2.3).
 * Every feed cell has its own row, so the bind says which video each row is showing.
 */
internal object AuthorRowBindFingerprint : Fingerprint(
    definingClass = VIDEO_AUTHOR_ROW_ASSEM,
    returnType = "V",
    parameters = listOf("Ljava/lang/Object;"),
    custom = { method, _ ->
        !AccessFlags.BRIDGE.isSet(method.accessFlags) && !AccessFlags.SYNTHETIC.isSet(method.accessFlags) &&
            method.implementation?.instructions?.take(3)?.any {
                it.opcode == Opcode.CHECK_CAST &&
                    it.getReference<TypeReference>()?.type == "Lcom/ss/android/ugc/aweme/feed/model/VideoItemParams;"
            } == true
    },
)

/**
 * Installs the creator's row decoration in both windows a video plays in, and hands the
 * extension each row as it's bound. Show author region and Show engagement rate share it, so a
 * build with both installs the row once and each adds its part. The row decorated is the one
 * bound to the video the player names, which the current video patch tracks.
 */
internal val authorRowPatch = bytecodePatch {
    dependsOn(sharedExtensionPatch, currentVideoPatch)

    execute {
        // p0 is the activity. /range because a parameter register is usually above v15.
        listOf(MainActivityOnCreateFingerprint, DetailActivityOnCreateFingerprint).forEach {
            it.method.addInstruction(
                0,
                "invoke-static/range { p0 .. p0 }, $AUTHOR_REGION_CLASS->install(Landroid/app/Activity;)V",
            )
        }
        // An instance method taking one Object: p0 is the row, p1 the VideoItemParams.
        AuthorRowBindFingerprint.method.addInstruction(
            0,
            "invoke-static/range { p0 .. p1 }, $AUTHOR_REGION_CLASS->onRowBound(Ljava/lang/Object;Ljava/lang/Object;)V",
        )
    }
}

@Suppress("unused")
val showAuthorRegionPatch = bytecodePatch(
    name = "Show author region",
    description = "Shows the country a video was posted from next to the creator's name. " +
        "Starts off. Turn it on in HushPine settings > Feed screen.",
) {
    category("Feed")
    dependsOn(settingsPatch, sharedExtensionPatch, authorRowPatch)

    compatibleWith(*AppCompatibilities.pineDrama())

    execute {
        SettingsStatusLoadFingerprint.method.addInstruction(
            0,
            "invoke-static {}, Lapp/morphe/extension/pinedrama/settings/SettingsStatus;->enableAuthorRegion()V",
        )
    }
}
