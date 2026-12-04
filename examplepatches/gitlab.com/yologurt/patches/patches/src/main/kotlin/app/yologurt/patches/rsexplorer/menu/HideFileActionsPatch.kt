package app.yologurt.patches.rsexplorer.menu

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.yologurt.patches.rsexplorer.shared.Constants.COMPATIBILITY_RS_EXPLORER
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

private const val STRING_ARRAY = "[Ljava/lang/String;"
private const val FILTER_METHOD = "hideFileActions"

/**
 * An action in the file actions bar and its More menu.
 *
 * @param ids The ids RS uses for the action. Some actions have a separate id for apps or
 *            other kinds of items, with the same label.
 */
private class FileAction(
    val key: String,
    val title: String,
    val ids: List<String>,
    val default: Boolean = false,
)

private val fileActions = listOf(
    FileAction("copy", "Copy", listOf("copy")),
    FileAction("cut", "Cut", listOf("cut")),
    FileAction("delete", "Delete", listOf("delete")),
    FileAction("rename", "Rename", listOf("rename")),
    FileAction("share", "Share", listOf("share", "app_share")),
    FileAction("shareViaBrowser", "Share via browser", listOf("transfer"), default = true),
    FileAction("sendToTv", "Send to TV", listOf("send_tv")),
    FileAction("copyTo", "Copy to", listOf("copy_to")),
    FileAction("moveTo", "Move to", listOf("move_to")),
    FileAction("open", "Open", listOf("open")),
    FileAction("openAs", "Open As", listOf("open_as")),
    FileAction("play", "Play", listOf("play", "video_playing"), default = true),
    FileAction("addToPlaying", "Add to playing", listOf("playing"), default = true),
    FileAction("jumpTo", "Jump to", listOf("media_jump_to", "open_file")),
    FileAction("install", "Install", listOf("install")),
    FileAction("compress", "Compress", listOf("compression")),
    FileAction("extract", "Extract", listOf("compression_extract")),
    FileAction("extractTo", "Extract to", listOf("extract_to")),
    FileAction("encrypt", "Encrypt", listOf("encrypt")),
    FileAction("decrypt", "Decrypt", listOf("decrypt")),
    FileAction("hide", "Hide", listOf("hide")),
    FileAction("addToDesktop", "Add to desktop", listOf("shortcut")),
    FileAction("addBookmark", "Add bookmark", listOf("add_to_favorite")),
    FileAction("pinToTop", "Pin to top", listOf("pin", "cancel_pin")),
    FileAction("webSearch", "Web Search", listOf("web_search"), default = true),
    FileAction("properties", "Properties", listOf("property", "app_property")),
    FileAction("analyze", "Analyze", listOf("app_analyze")),
    FileAction("uninstall", "Uninstall", listOf("app_uninstall")),
    FileAction("backupTo", "Backup to", listOf("app_backup")),
    FileAction("restore", "Restore", listOf("restore")),
    FileAction("stopShare", "Stop Share", listOf("stop_share", "pcs_stop_share")),
    FileAction("editServer", "Edit Server", listOf("edit_server")),
    FileAction("addToServerList", "Add to server list", listOf("add_to_server_list")),
)

/**
 * Sets up the lists of action ids shown for each kind of item (files, folders, servers, apps...).
 * The lists are saved in fields of another class, which picks the list to show.
 */
internal object FileActionListsFingerprint : Fingerprint(
    name = "<init>",
    returnType = "V",
    filters = listOf(
        string("send_tv"),
        string("pcs_stop_share"),
        string("image_edit"),
    )
)

@Suppress("unused")
val hideFileActionsPatch = patch(
    name = "Hide file actions",
    description = "Choose which actions show in the bar and More menu when files are selected.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_RS_EXPLORER)
    category("Other")

    val options = fileActions.associateWith { action ->
        booleanOption(
            key = action.key,
            default = action.default,
            title = "Hide ${action.title}",
            description = "Removes \"${action.title}\" from the actions for selected files.",
        )
    }

    execute {
        val hiddenIds = fileActions.filter { options[it]!!.value == true }.flatMap { it.ids }
        if (hiddenIds.isEmpty()) return@execute

        val menuClass = FileActionListsFingerprint.classDef

        // The class holding the lists, and its method that picks the list to show.
        val listsClass = FileActionListsFingerprint.method.implementation!!.instructions
            .filter { it.opcode == Opcode.IPUT_OBJECT }
            .map { ((it as ReferenceInstruction).reference as FieldReference) }
            .firstOrNull { it.type == STRING_ARRAY }
            ?.definingClass
            ?: throw PatchException("Could not find the class with the action lists")

        val listFields = classDefBy(listsClass).fields.filter { it.type == STRING_ARRAY }.map { it.name }.toSet()
        val pickList = classDefBy(listsClass).methods.firstOrNull { method ->
            method.returnType == STRING_ARRAY &&
                method.parameterTypes.size == 1 &&
                AccessFlags.STATIC.value and method.accessFlags == 0 &&
                (method.implementation?.instructions?.count { instruction ->
                    instruction.opcode == Opcode.IGET_OBJECT &&
                        ((instruction as ReferenceInstruction).reference as FieldReference).let {
                            it.definingClass == listsClass && it.name in listFields
                        }
                } ?: 0) >= 5
        } ?: throw PatchException("Could not find the method that picks the action list")

        // Copies the list without the hidden ids.
        val checks = hiddenIds.joinToString("\n") { id ->
            """
                const-string v3, "$id"
                invoke-virtual { v3, v2 }, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
                move-result v3
                if-nez v3, :next
            """
        }
        menuClass.methods.add(
            ImmutableMethod(
                menuClass.type,
                FILTER_METHOD,
                listOf(ImmutableMethodParameter(STRING_ARRAY, null, null)),
                STRING_ARRAY,
                AccessFlags.PRIVATE.value or AccessFlags.STATIC.value,
                null,
                null,
                MutableMethodImplementation(5),
            ).toMutable().apply {
                addInstructions(
                    0,
                    """
                        if-nez p0, :start
                        return-object p0
                        :start
                        new-instance v0, Ljava/util/ArrayList;
                        invoke-direct { v0 }, Ljava/util/ArrayList;-><init>()V
                        const/4 v1, 0x0
                        :loop
                        array-length v2, p0
                        if-ge v1, v2, :done
                        aget-object v2, p0, v1
                        $checks
                        invoke-virtual { v0, v2 }, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z
                        :next
                        add-int/lit8 v1, v1, 0x1
                        goto/32 :loop
                        :done
                        const/4 v1, 0x0
                        new-array v1, v1, $STRING_ARRAY
                        invoke-virtual { v0, v1 }, Ljava/util/ArrayList;->toArray([Ljava/lang/Object;)[Ljava/lang/Object;
                        move-result-object v1
                        check-cast v1, $STRING_ARRAY
                        return-object v1
                    """
                )
            }
        )

        // Filter the list wherever the menu gets it.
        var hooked = 0
        menuClass.methods.filter { it.name != FILTER_METHOD }.forEach { method ->
            val instructions = method.implementation?.instructions?.toList() ?: return@forEach
            instructions.indices.reversed().forEach { index ->
                val reference = (instructions[index] as? ReferenceInstruction)?.reference as? MethodReference
                    ?: return@forEach
                if (reference.definingClass != listsClass || reference.name != pickList.name ||
                    reference.returnType != STRING_ARRAY || reference.parameterTypes.size != 1
                ) return@forEach
                val result = instructions.getOrNull(index + 1)
                if (result?.opcode != Opcode.MOVE_RESULT_OBJECT) return@forEach
                val register = (result as OneRegisterInstruction).registerA
                val invoke = if (register < 16) "invoke-static { v$register }" else "invoke-static/range { v$register .. v$register }"
                method.addInstructions(
                    index + 2,
                    """
                        $invoke, ${menuClass.type}->$FILTER_METHOD($STRING_ARRAY)$STRING_ARRAY
                        move-result-object v$register
                    """
                )
                hooked++
            }
        }
        if (hooked == 0) throw PatchException("Could not find where the menu gets its action list")
    }
}
