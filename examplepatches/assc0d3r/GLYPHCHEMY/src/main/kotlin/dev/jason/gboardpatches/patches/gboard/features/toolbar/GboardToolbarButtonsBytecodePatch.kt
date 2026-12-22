package dev.jason.gboardpatches.patches.gboard.features.toolbar

import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.packageMetadata
import dev.jason.gboardpatches.patches.gboard.shared.gboardPatchesExtensionCarrierPatch
import dev.jason.gboardpatches.patches.gboard.shared.gboardCompatibility18_8Release

internal const val TEXT_ACTION_SELECT_ALL = 0
internal const val TEXT_ACTION_COPY = 1
internal const val TEXT_ACTION_PASTE = 2

private const val TEXT_ACTION_CTOR = "Ldev/jason/gboardpatches/extension/textaction/TextAction;-><init>(I)V"

@Suppress("unused")
internal val gboardToolbarButtonsBytecodePatch = bytecodePatch(
    name = "Toolbar Text Action Buttons",
    description = "Add Select all, Copy and Paste buttons to the toolbar.",
    default = true,
) {
    compatibleWith(gboardCompatibility18_8Release())
    dependsOn(gboardPatchesExtensionCarrierPatch)
    dependsOn(gboardToolbarIdAdmissionPatch)
    // The buttons' actions work on the live InputConnection, which they reach through ImeService;
    // without the capture patch TextAction finds no service and every tap is a silent no-op.
    dependsOn(gboardImeServiceCapturePatch)

    execute {
        val builder = resolveAccessPointBuilder()
        // Resource IDs moved in 18.8.3. The old IDs now point at long error strings and empty
        // layer-list drawables, which show up as clipped messages and blank icons in the menu.
        val buttons = if (packageMetadata.versionName.startsWith("18.8.3")) {
            BUTTONS_18_8_3
        } else {
            BUTTONS
        }
        emitNativeToolbarButtons(builder, buttons)
    }
}

private val BUTTONS_18_8_3 = listOf(
    NativeToolbarButton(
        id = TOOLBAR_SELECT_ALL_ID,
        icon = "0x7f0804d1",
        labelRes = "0x7f140504",
        actionCtor = TEXT_ACTION_CTOR,
        actionArgs = listOf(TEXT_ACTION_SELECT_ALL),
    ),
    NativeToolbarButton(
        id = TOOLBAR_COPY_ID,
        icon = "0x7f080435",
        labelRes = "0x7f1404ee",
        actionCtor = TEXT_ACTION_CTOR,
        actionArgs = listOf(TEXT_ACTION_COPY),
    ),
    NativeToolbarButton(
        id = TOOLBAR_PASTE_ID,
        icon = "0x7f080438",
        labelRes = "0x7f1404fe",
        actionCtor = TEXT_ACTION_CTOR,
        actionArgs = listOf(TEXT_ACTION_PASTE),
    ),
)

private val BUTTONS = listOf(
    NativeToolbarButton(
        id = TOOLBAR_SELECT_ALL_ID,
        icon = "0x7f080218",
        labelRes = "0x7f140576",
        actionCtor = TEXT_ACTION_CTOR,
        actionArgs = listOf(TEXT_ACTION_SELECT_ALL),
    ),
    NativeToolbarButton(
        id = TOOLBAR_COPY_ID,
        icon = "0x7f080214",
        labelRes = "0x7f140560",
        actionCtor = TEXT_ACTION_CTOR,
        actionArgs = listOf(TEXT_ACTION_COPY),
    ),
    NativeToolbarButton(
        id = TOOLBAR_PASTE_ID,
        icon = "0x7f080217",
        labelRes = "0x7f140570",
        actionCtor = TEXT_ACTION_CTOR,
        actionArgs = listOf(TEXT_ACTION_PASTE),
    ),
)