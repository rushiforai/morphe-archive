package app.yologurt.patches.rsexplorer.sidebar

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.yologurt.patches.rsexplorer.shared.Constants.COMPATIBILITY_RS_EXPLORER
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

private const val SECTION_LIST = "Ljava/util/concurrent/CopyOnWriteArrayList;"
private const val SECTION_INDEX_MAP = "Ljava/util/concurrent/ConcurrentHashMap;"
private const val ITEM_LIST = "Ljava/util/ArrayList;"
private const val ITEM_CONSTRUCTOR_PARAMETERS = "Ljava/lang/String;Landroid/view/View\$OnClickListener;Ljava/lang/String;"
private const val FILTER_METHOD = "hideSidebarItems"

/**
 * A sidebar section. RS keeps a map from this number to where the section is in the list.
 */
private class Section(val key: String, val title: String, val type: Int)

/**
 * A sidebar entry, found by the path RS opens for it.
 */
private class Item(val key: String, val title: String, val section: String, val path: String, val default: Boolean = false)

private val sections = listOf(
    Section("storageSection", "Storage", 0),
    Section("networkSection", "Network", 1),
    Section("bookmarksSection", "Bookmarks", 2),
    Section("typeSection", "Type", 3),
    Section("toolsSection", "Tools", 4),
    Section("autoCleanup", "Auto cleanup", 5),
    Section("ignoreNomedia", "Ignore .nomedia", 6),
    Section("showHiddenFiles", "Show hidden files", 8),
    Section("shareWithFriends", "Share with friends", 9),
)

private val items = listOf(
    Item("home", "Home", "Storage", "#home_page#"),
    Item("system", "System", "Storage", "/system"),
    Item("root", "Root", "Storage", "/"),
    Item("cloudDrive", "Cloud Drive", "Network", "net://"),
    Item("lan", "LAN", "Network", "smb://"),
    Item("ftp", "FTP", "Network", "ftp://"),
    Item("connectToTv", "Connect to TV", "Network", "rstv://"),
    Item("shareViaBrowser", "Share via browser", "Network", "sharebrowser://"),
    Item("viewOnPc", "View on PC", "Network", "remote://"),
    Item("webDav", "WebDAV", "Network", "webdav://"),
    Item("rsBrowser", "RS Browser", "Network", "http://"),
    Item("flashAir", "FlashAir", "Network", "flashair://"),
    Item("bluetooth", "Bluetooth", "Network", "bt://"),
    Item("images", "Images", "Type", "gallery://local/buckets/"),
    Item("audio", "Audio", "Type", "music://"),
    Item("videos", "Videos", "Type", "video://"),
    Item("documents", "Documents", "Type", "book://"),
    Item("compressed", "Compressed", "Type", "archive://"),
    Item("recent", "Recent", "Tools", "log://"),
    Item("recycleBin", "Recycle Bin", "Tools", "recycle://"),
    Item("encrypted", "Encrypted", "Tools", "encrypt://"),
    Item("rsDownloader", "RS Downloader", "Tools", "downloader", default = true),
    Item("analyze", "Analyze", "Tools", "fileanalyze"),
    Item("hideList", "Hide List", "Tools", "hiddenfiles://"),
    Item("rsTextEditor", "RS Text Editor", "Tools", "noteeditor"),
    Item("rootExplorer", "Root Explorer", "Tools", "root"),
)

/**
 * Builds the sidebar. Each section is added to a list and its place in the list is saved in a
 * map by section number. The sidebar adapter is saved in a field at the end.
 */
internal object SidebarBuilderFingerprint : Fingerprint(
    name = "<init>",
    returnType = "V",
    parameters = listOf("Lcom/edili/filemanager/MainActivity;", "Landroid/view/View;"),
    filters = listOf(
        string("#home_page#"),
        string("sharebrowser://"),
        string("gallery://local/buckets/"),
    )
)

private val Instruction.fieldReference get() = (this as? ReferenceInstruction)?.reference as? FieldReference

private fun invokeStatic(register: Int) =
    if (register < 16) "invoke-static { v$register }" else "invoke-static/range { v$register .. v$register }"

@Suppress("unused")
val hideSidebarItemsPatch = patch(
    name = "Hide sidebar items",
    description = "Choose which sections and entries show in the slide out menu.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_RS_EXPLORER)
    category("Other")

    val sectionOptions = sections.associateWith { section ->
        booleanOption(
            key = section.key,
            default = false,
            title = "Hide ${section.title}",
            description = "Removes \"${section.title}\" and everything in it from the sidebar.",
        )
    }
    val itemOptions = items.associateWith { item ->
        booleanOption(
            key = item.key,
            default = item.default,
            title = "Hide ${item.title}",
            description = "Removes \"${item.title}\" from the ${item.section} section of the sidebar.",
        )
    }

    execute {
        val hiddenSections = sections.filter { sectionOptions[it]!!.value == true }
        val hiddenPaths = items.filter { itemOptions[it]!!.value == true }.map { it.path }
        if (hiddenSections.isEmpty() && hiddenPaths.isEmpty()) return@execute

        val builder = SidebarBuilderFingerprint.method
        val code = builder.implementation!!.instructions.toList()

        // The adapter holds the section list and the map of section number to list index.
        val sectionList = code.firstNotNullOfOrNull { instruction ->
            instruction.fieldReference?.takeIf { instruction.opcode == Opcode.IPUT_OBJECT && it.type == SECTION_LIST }
        } ?: throw PatchException("Could not find the sidebar section list")
        val adapter = sectionList.definingClass
        val indexMap = code.firstNotNullOfOrNull { instruction ->
            instruction.fieldReference?.takeIf { it.definingClass == adapter && it.type == SECTION_INDEX_MAP }
        } ?: throw PatchException("Could not find the sidebar section map")

        // Each section keeps its entries in a list, each entry has the path it opens.
        val itemListField = code.firstNotNullOfOrNull { instruction ->
            instruction.fieldReference?.takeIf {
                instruction.opcode == Opcode.IPUT_OBJECT && it.type == ITEM_LIST && it.definingClass != adapter
            }
        } ?: throw PatchException("Could not find the sidebar entry list")
        val section = itemListField.definingClass

        val item = code.firstNotNullOfOrNull { instruction ->
            ((instruction as? ReferenceInstruction)?.reference as? MethodReference)?.takeIf {
                instruction.opcode == Opcode.INVOKE_DIRECT && it.name == "<init>" &&
                    it.parameterTypes.joinToString("") == ITEM_CONSTRUCTOR_PARAMETERS
            }?.definingClass
        } ?: throw PatchException("Could not find the sidebar entry class")
        val itemConstructor = classDefBy(item).methods.first {
            it.name == "<init>" && it.parameterTypes.joinToString("") == ITEM_CONSTRUCTOR_PARAMETERS
        }
        // The path is the last parameter, so it is in the last register.
        val pathRegister = itemConstructor.implementation!!.registerCount - 1
        val pathField = itemConstructor.implementation!!.instructions.firstNotNullOfOrNull { instruction ->
            instruction.fieldReference?.takeIf {
                instruction.opcode == Opcode.IPUT_OBJECT && (instruction as TwoRegisterInstruction).registerA == pathRegister
            }
        } ?: throw PatchException("Could not find the sidebar entry path")

        // Where the finished adapter is saved, before the sidebar shows it.
        val adapterSaveIndex = code.indexOfFirst { instruction ->
            instruction.opcode == Opcode.IPUT_OBJECT && instruction.fieldReference?.let {
                it.definingClass == builder.definingClass && it.type == adapter
            } == true
        }
        if (adapterSaveIndex < 0) throw PatchException("Could not find where the sidebar is finished")
        val adapterRegister = (code[adapterSaveIndex] as TwoRegisterInstruction).registerA

        // Removes a section, and moves the sections after it up in the map.
        val removeSections = hiddenSections.joinToString("\n") { hidden ->
            val label = "section_${hidden.type}"
            """
                const/16 v2, ${hidden.type}
                invoke-static { v2 }, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;
                move-result-object v2
                invoke-virtual { v1, v2 }, $SECTION_INDEX_MAP->remove(Ljava/lang/Object;)Ljava/lang/Object;
                move-result-object v2
                if-eqz v2, :${label}_end
                check-cast v2, Ljava/lang/Integer;
                invoke-virtual { v2 }, Ljava/lang/Integer;->intValue()I
                move-result v2
                invoke-virtual { v0, v2 }, $SECTION_LIST->remove(I)Ljava/lang/Object;
                invoke-virtual { v1 }, $SECTION_INDEX_MAP->entrySet()Ljava/util/Set;
                move-result-object v3
                invoke-interface { v3 }, Ljava/util/Set;->iterator()Ljava/util/Iterator;
                move-result-object v3
                :${label}_loop
                invoke-interface { v3 }, Ljava/util/Iterator;->hasNext()Z
                move-result v4
                if-eqz v4, :${label}_end
                invoke-interface { v3 }, Ljava/util/Iterator;->next()Ljava/lang/Object;
                move-result-object v4
                check-cast v4, Ljava/util/Map${'$'}Entry;
                invoke-interface { v4 }, Ljava/util/Map${'$'}Entry;->getValue()Ljava/lang/Object;
                move-result-object v5
                check-cast v5, Ljava/lang/Integer;
                invoke-virtual { v5 }, Ljava/lang/Integer;->intValue()I
                move-result v5
                if-le v5, v2, :${label}_loop
                add-int/lit8 v5, v5, -0x1
                invoke-static { v5 }, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;
                move-result-object v5
                invoke-interface { v4, v5 }, Ljava/util/Map${'$'}Entry;->setValue(Ljava/lang/Object;)Ljava/lang/Object;
                goto :${label}_loop
                :${label}_end
            """
        }

        val pathChecks = hiddenPaths.joinToString("\n") { path ->
            """
                const-string v5, "$path"
                invoke-virtual { v5, v4 }, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
                move-result v5
                if-nez v5, :remove_item
            """
        }
        // Goes through each section's entries from the end, removing the hidden ones.
        val removeItems = if (hiddenPaths.isEmpty()) "" else """
            invoke-virtual { v0 }, $SECTION_LIST->iterator()Ljava/util/Iterator;
            move-result-object v1
            :section_loop
            invoke-interface { v1 }, Ljava/util/Iterator;->hasNext()Z
            move-result v2
            if-eqz v2, :items_done
            invoke-interface { v1 }, Ljava/util/Iterator;->next()Ljava/lang/Object;
            move-result-object v2
            instance-of v3, v2, $section
            if-eqz v3, :section_loop
            check-cast v2, $section
            iget-object v2, v2, $itemListField
            if-eqz v2, :section_loop
            invoke-virtual { v2 }, $ITEM_LIST->size()I
            move-result v3
            :item_loop
            add-int/lit8 v3, v3, -0x1
            if-ltz v3, :section_loop
            invoke-virtual { v2, v3 }, $ITEM_LIST->get(I)Ljava/lang/Object;
            move-result-object v4
            instance-of v5, v4, $item
            if-eqz v5, :item_loop
            check-cast v4, $item
            iget-object v4, v4, $pathField
            $pathChecks
            goto/32 :item_loop
            :remove_item
            invoke-virtual { v2, v3 }, $ITEM_LIST->remove(I)Ljava/lang/Object;
            goto/32 :item_loop
            :items_done
        """

        val adapterClass = mutableClassDefBy(adapter)
        adapterClass.methods.add(
            ImmutableMethod(
                adapter,
                FILTER_METHOD,
                listOf(ImmutableMethodParameter(adapter, null, null)),
                "V",
                AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
                null,
                null,
                MutableMethodImplementation(7),
            ).toMutable().apply {
                addInstructions(
                    0,
                    """
                        iget-object v0, p0, $sectionList
                        iget-object v1, p0, $indexMap
                        $removeSections
                        $removeItems
                        return-void
                    """
                )
            }
        )

        builder.addInstructions(
            adapterSaveIndex,
            "${invokeStatic(adapterRegister)}, $adapter->$FILTER_METHOD($adapter)V",
        )
    }
}
