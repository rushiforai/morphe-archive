package app.southstar21.patches.youtubemusic.layout.library

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.southstar21.patches.youtubemusic.misc.extension.youTubeMusicPatch
import app.southstar21.patches.youtubemusic.misc.extension.youTubeMusicSharedExtensionPatch
import app.southstar21.patches.youtubemusic.misc.navigation.TabNavigationFingerprint
import app.southstar21.patches.youtubemusic.misc.navigation.bridgeBrowseId
import app.southstar21.util.extensionMethod
import app.southstar21.util.markExtensionIncluded
import app.southstar21.util.optionalHook
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val PATCH_NAME = "Library tweaks"

private const val EXTENSION_CLASS =
    "Lapp/southstar21/extension/youtubemusic/library/LibraryTweaksPatch;"

/**
 * LocalSearchUtils' check for searching your downloads: a server setting (read by the method it
 * calls first), and being signed in.
 */
internal object LocalSearchEnabledFingerprint : Fingerprint(
    returnType = "Z",
    parameters = listOf(),
    custom = { method, classDef ->
        method.name != "<clinit>" && classDef.methods.any { other ->
            other.name == "<clinit>" && other.implementation?.instructions?.any {
                ((it as? ReferenceInstruction)?.reference)?.toString() ==
                    "com/google/android/apps/youtube/music/search/LocalSearchUtils"
            } == true
        }
    },
)

/**
 * Fills in search's tabs as the results come: the Downloads tab gets its results from the phone if
 * the servers sent one, and is added only if the search failed.
 */
internal object SearchTabsFingerprint : Fingerprint(
    returnType = "V",
    strings = listOf("reload_token_"),
    custom = { method, _ ->
        method.parameterTypes.size == 1 &&
            searchStateIndex(method.implementation?.instructions?.toList().orEmpty()) >= 0
    },
)

/** Puts a grid's items together from what the servers sent. */
internal object GridItemsFingerprint : Fingerprint(
    returnType = "Ljava/util/List;",
    strings = listOf("Unsupported renderer in GridRenderer"),
)

/** The presenter of lists of rows (a shelf), which does the same in one of its static methods. */
internal object ListItemsFingerprint : Fingerprint(
    name = "handleMusicReloadShelfEvent",
)

/** Where the results' state and the failed one are read, before the check for a tab the servers sent. */
internal fun searchStateIndex(list: List<Instruction>) = list.indices.firstOrNull { i ->
    val state = list[i].takeIf { it.opcode == Opcode.IGET_OBJECT } as? ReferenceInstruction
    val failed = list.getOrNull(i + 1)?.takeIf { it.opcode == Opcode.SGET_OBJECT } as? ReferenceInstruction
    state != null && failed != null && list.getOrNull(i + 2)?.opcode == Opcode.IF_EQZ &&
        list.getOrNull(i + 3)?.opcode == Opcode.SGET_OBJECT &&
        (state.reference as FieldReference).type == (failed.reference as FieldReference).definingClass
} ?: -1

@Suppress("unused")
val youTubeMusicLibraryTweaksPatch = youTubeMusicPatch(
    name = PATCH_NAME,
    description = "Adds a Downloads tab to search, to find songs, albums and playlists among your downloads, " +
        "offline too, and makes the Library open with the filter you last picked. It can also hide your past searches " +
        "and Liked songs. Each has its switch in the southstar21 Patches menu in the top bar.",
    default = false,
) {
    dependsOn(youTubeMusicSharedExtensionPatch)

    execute {
        // The server setting behind searching downloads. YouTube Music checks it for the search
        // tab and for indexing the downloads, so the extension answers it for both.
        val setting = LocalSearchEnabledFingerprint.method.instructions.firstNotNullOfOrNull {
            ((it as? ReferenceInstruction)?.reference as? MethodReference)
                ?.takeIf { reference -> it.opcode == Opcode.INVOKE_VIRTUAL && reference.returnType == "Z" }
        } ?: throw PatchException("Couldn't find the downloads search setting")
        mutableClassDefBy(setting.definingClass).methods.single {
            it.name == setting.name && it.parameterTypes.isEmpty() && it.returnType == "Z"
        }.apply {
            instructions.withIndex().filter { it.value.opcode == Opcode.RETURN }.map { it.index }
                .reversed().forEach { index ->
                    val register = (instructions[index] as OneRegisterInstruction).registerA
                    addInstructions(
                        index,
                        """
                            invoke-static { v$register }, $EXTENSION_CLASS->searchDownloads(Z)Z
                            move-result v$register
                        """,
                    )
                }
        }

        // The Downloads tab online, where the servers don't send one.
        optionalHook(PATCH_NAME, "downloads tab") { addDownloadsTab() }

        // The Library's playlists, as a grid and as a list: both are YouTube Music's own views, made
        // from a list of items each builds first. The extension may take Liked songs out of it.
        optionalHook(PATCH_NAME, "library items") {
            val list = mutableClassDefBy(ListItemsFingerprint.originalClassDef).methods.filter {
                AccessFlags.STATIC.isSet(it.accessFlags) && it.returnType == "Ljava/util/List;" && it.parameterTypes.size == 1
            }.maxByOrNull { it.instructions.size } ?: throw PatchException("Couldn't find where lists get their items")
            listOf(GridItemsFingerprint.method, list).forEach { method ->
                val returns = method.instructions.withIndex().filter { it.value.opcode == Opcode.RETURN_OBJECT }.map { it.index }
                if (returns.isEmpty()) throw PatchException("Couldn't find where a page's items are ready")
                returns.asReversed().forEach { index ->
                    val items = method.getInstruction<OneRegisterInstruction>(index).registerA
                    // In place of the return, so jumps to it land here too.
                    method.replaceInstruction(
                        index,
                        "invoke-static/range { v$items .. v$items }, $EXTENSION_CLASS->pageItems(Ljava/util/List;)Ljava/util/List;",
                    )
                    method.addInstructions(
                        index + 1,
                        """
                            move-result-object v$items
                            return-object v$items
                        """,
                    )
                }
            }
        }

        // A bridge for the extension to read a command's browse id, as YouTube Music does.
        bridgeBrowseId(EXTENSION_CLASS)

        // Opening a page from the bottom bar or a link: notes when it's the Library.
        TabNavigationFingerprint.method.addInstructions(
            0,
            "invoke-static/range { p1 .. p1 }, $EXTENSION_CLASS->onNavigate(Ljava/lang/Object;)V",
        )

        markExtensionIncluded(EXTENSION_CLASS)
    }
}

/** Has results without a Downloads tab get YouTube Music's own, as a failed search does. */
context(_: BytecodePatchContext)
private fun addDownloadsTab() {
    val method = SearchTabsFingerprint.method
    val list = method.instructions.toList()
    val stateIndex = searchStateIndex(list)
    val state = (list[stateIndex] as TwoRegisterInstruction).registerA
    val results = (list[stateIndex] as TwoRegisterInstruction).registerB
    val failed = (list[stateIndex + 1] as OneRegisterInstruction).registerA
    val stateType = ((list[stateIndex] as ReferenceInstruction).reference as FieldReference).type
    val tab = (list[stateIndex + 3] as ReferenceInstruction).reference as FieldReference
    val hasTab = list.firstNotNullOf {
        ((it as? ReferenceInstruction)?.reference as? MethodReference)?.takeIf { call ->
            it.opcode == Opcode.INVOKE_VIRTUAL && call.returnType == "Z" &&
                call.parameterTypes.map { type -> type.toString() } == listOf(tab.type)
        }
    }

    extensionMethod(
        EXTENSION_CLASS,
        "hasSearchTab",
        "Z",
        listOf("Ljava/lang/Object;", "Ljava/lang/Object;"),
    ).method.addInstructions(
        0,
        """
            check-cast p0, ${hasTab.definingClass}
            check-cast p1, ${tab.type}
            invoke-virtual { p0, p1 }, $hasTab
            move-result p0
            return p0
        """,
    )
    extensionMethod(EXTENSION_CLASS, "downloadsTab", "Ljava/lang/Object;").method.addInstructions(
        0,
        """
            sget-object v0, $tab
            return-object v0
        """,
    )
    // After both are read, which no jump comes between.
    method.addInstructions(
        stateIndex + 2,
        """
            invoke-static { v$state, v$failed, v$results }, $EXTENSION_CLASS->searchTabState(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
            move-result-object v$state
            check-cast v$state, $stateType
        """,
    )
}
