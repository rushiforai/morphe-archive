package app.czyeru.patches.tiktok.misc.playlists

import app.czyeru.patches.shared.compat.AppCompatibilities
import app.czyeru.patches.tiktok.misc.extension.sharedExtensionPatch
import app.czyeru.patches.tiktok.misc.settings.SettingsStatusLoadFingerprint
import app.czyeru.util.getReference
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val EXTENSION_CLASS_DESCRIPTOR =
    "Lapp/czyeru/extension/tiktok/playlists/CollectionVideosPatch;"

private const val SETTINGS_STATUS_DESCRIPTOR =
    "Lapp/czyeru/extension/tiktok/settings/SettingsStatus;"

@Suppress("unused")
val sortCollectionVideosPatch = bytecodePatch(
    name = "Sort collection videos",
    description = "Adds an option to sort the loaded videos inside a collection by oldest, most liked, " +
        "longest or creator. Choose the order in Erudite settings > Collections.",
    default = true,
) {
    dependsOn(sharedExtensionPatch)

    compatibleWith(*AppCompatibilities.tiktok48())

    execute {
        SettingsStatusLoadFingerprint.method.addInstruction(
            0,
            "invoke-static {}, $SETTINGS_STATUS_DESCRIPTOR->enableCollectionVideoSort()V",
        )

        CollectionVideosPageLoadedFingerprint.method.apply {
            val code = implementation!!.instructions.toList()
            // The old videos and then the new page are added to one list.
            val lastAdd = code.indexOfLast {
                it.opcode == Opcode.INVOKE_VIRTUAL && it.getReference<MethodReference>()?.name == "addAll"
            }
            if (lastAdd < 0) throw PatchException("Sort collection videos: the list was not found.")
            val list = (code[lastAdd] as FiveRegisterInstruction).registerC
            // That list is then wrapped for the state. Every path to it passes this call.
            val wrap = (lastAdd + 1 until code.size).firstOrNull { index ->
                code[index].opcode == Opcode.INVOKE_DIRECT &&
                    code[index].getReference<MethodReference>()!!.let {
                        it.name == "<init>" && it.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/Object;")
                    } && (code[index] as FiveRegisterInstruction).registerD == list
            } ?: throw PatchException("Sort collection videos: the state list was not found.")
            addInstruction(wrap, "invoke-static {v$list}, $EXTENSION_CLASS_DESCRIPTOR->onVideosLoaded(Ljava/util/List;)V")
        }
    }
}

/** Where the buttons of an opened collection are added. Shared, so it is hooked once. */
internal val collectionContentButtonsPatch = bytecodePatch {
    dependsOn(sharedExtensionPatch)

    execute {
        CollectionContentViewCreatedFingerprint.method.addInstruction(
            0,
            "invoke-static/range {p1 .. p1}, $EXTENSION_CLASS_DESCRIPTOR->onListViewCreated(Landroid/view/View;)V",
        )

        CollectionContentBindViewHolderFingerprint.method.addInstruction(
            0,
            "invoke-static/range {p0 .. p2}, $EXTENSION_CLASS_DESCRIPTOR->" +
                "onBind(Ljava/lang/Object;Ljava/lang/Object;I)V",
        )
    }
}

@Suppress("unused")
val randomCollectionVideoPatch = bytecodePatch(
    name = "Random collection video",
    description = "Adds a button inside a collection that opens a random loaded video. On by default. " +
        "Turn it off in Erudite settings > Collections.",
    default = true,
) {
    dependsOn(collectionContentButtonsPatch)

    compatibleWith(*AppCompatibilities.tiktok48())

    execute {
        SettingsStatusLoadFingerprint.method.addInstruction(
            0,
            "invoke-static {}, $SETTINGS_STATUS_DESCRIPTOR->enableRandomCollectionVideo()V",
        )
    }
}
