/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavinhoque33, 2026-12-02.
 * Modified by lavin33, 2026-12-04
 * Written by lavinhoque33, 2026-11-29.
 */
package app.morphe.patches.music.navigation.components

import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patches.music.interaction.downloads.addDownloadsBridge
import app.morphe.patches.shared.misc.fix.proto.parseByteArrayMethodRef
import app.morphe.util.Utils.printInfo
import app.morphe.util.Utils.printWarn
import com.android.tools.smali.dexlib2.AccessFlags

private const val PIVOT_TAB_FACTORY =
    $$"Lapp/morphe/extension/music/patches/navigation/SamplesTab$PivotTabFactory;"
private const val REGISTRY = "Lcom/google/protobuf/ExtensionRegistryLite;"

/**
 * Music versions whose app opens the Samples feed from a seedless reel command and tells the feed of the tab apart
 * from the preview of a song, album or playlist by the tab the command names. The 8.x builds share the pivot item,
 * the reel command and the tab handling of 9.15 apart from their obfuscated names. Music 6.20 has no Samples feed
 * at all, so it never gets a restored Samples tab.
 */
private val SAMPLES_TAB_VERSIONS =
    setOf("8.12.54", "8.28.54", "8.30.54", "9.15.51", "9.40.51", "9.45.51", "9.50.51")

/** Whether the app of this version has the Samples feed the restored Samples tab opens. */
internal fun BytecodePatchContext.supportsSamplesTab(): Boolean {
    val version = packageMetadata.versionName
    if (version in SAMPLES_TAB_VERSIONS) return true

    printInfo(
        "Restore Samples button: skipped, it is available on ${SAMPLES_TAB_VERSIONS.joinToString()}, not on $version."
    )
    return false
}

private fun skip(reason: String): Boolean {
    printWarn("Navigation bar Settings button and restored Samples button: skipped, $reason")
    return false
}

/**
 * Lets the extension build tabs of the pivot item class of the app: the Samples tab and the Settings button. A tab is
 * a serialized pivot item the item class parses itself, so the app sees a tab like the ones the server sends. Returns
 * false, and leaves the item class alone, when the class has no default instance or no parser the bridge can call.
 */
internal fun BytecodePatchContext.installPivotTabFactory(item: MutableClass): Boolean {
    val default = item.fields.singleOrNull { it.type == item.type && AccessFlags.STATIC.isSet(it.accessFlags) }
        ?: return skip("the pivot item has no default instance.")
    val parserOwner = parseByteArrayMethodRef.get()?.definingClass
        ?: return skip("the protobuf byte parser is unavailable.")
    val parser = mutableClassDefBy(parserOwner).methods.singleOrNull {
        it.name == "parseFrom" && it.parameterTypes == listOf(parserOwner, "[B", REGISTRY)
    } ?: return skip("the pivot item has no byte parser.")

    item.interfaces.add(PIVOT_TAB_FACTORY)
    item.addDownloadsBridge("rvxPivotTabFromBytes", listOf("[B"), "Ljava/lang/Object;", 4, """
        sget-object v0, $default
        invoke-static {}, $REGISTRY->getGeneratedRegistry()$REGISTRY
        move-result-object v1
        invoke-static {v0, p1, v1}, $parser
        move-result-object v0
        return-object v0
    """)
    return true
}
