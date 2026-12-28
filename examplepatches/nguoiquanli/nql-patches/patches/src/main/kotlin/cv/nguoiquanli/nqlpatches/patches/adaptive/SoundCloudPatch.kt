package cv.nguoiquanli.nqlpatches.patches.adaptive

import cv.nguoiquanli.nqlpatches.patches.soundcloud.offlineButtons
import cv.nguoiquanli.nqlpatches.patches.soundcloud.profileMessage
import cv.nguoiquanli.nqlpatches.patches.soundcloud.installSoundCloudOption
import cv.nguoiquanli.nqlpatches.patches.soundcloud.addLocalizedLabel

import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resource.resourceId
import cv.nguoiquanli.nqlpatches.patches.soundcloud.soundcloud
import cv.nguoiquanli.nqlpatches.patches.soundcloud.soundCloudExtension
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.*
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import org.w3c.dom.Element

private const val HOOK = "Lcv/nguoiquanli/nqlpatches/extension/soundcloud/MenuBridge;"
private fun Method.ops() = implementation?.instructions?.toList().orEmpty()
private fun Instruction.call() = (this as? ReferenceInstruction)?.reference as? MethodReference
private fun Method.calls(anchor: String) = implementation?.instructions?.any { (it as? ReferenceInstruction)?.reference?.toString()?.contains(anchor) == true } == true
private fun Method.id() = "$definingClass->$name(${parameterTypes.joinToString("")})$returnType"
private fun <T> List<T>.one(label: String): T = singleOrNull()
    ?: error("SoundCloud: $label: expected one anchor, found $size; APK structure unsupported")
private fun BytecodePatchContext.mutable(m: Method): MutableMethod = mutableClassDefBy(m.definingClass).methods
    .filter { it.name == m.name && it.returnType == m.returnType && it.parameterTypes == m.parameterTypes }.one(m.id())
private fun Instruction.registers(): List<Int> = when (this) {
    is RegisterRangeInstruction -> (startRegister until startRegister + registerCount).toList()
    is FiveRegisterInstruction -> listOf(registerC, registerD, registerE, registerF, registerG).take(registerCount)
    else -> error("Unsupported invocation encoding: $opcode")
}
private data class Edit(val method: Method, val index: Int, val code: String)
private fun BytecodePatchContext.applyEdits(edits: List<Edit>) {
    edits.groupBy { it.method }.forEach { (method, changes) ->
        val target = mutable(method)
        changes.groupBy { it.index }.toSortedMap(reverseOrder()).forEach { (i, group) ->
            target.addInstructions(i, group.joinToString("\n") { it.code })
        }
    }
}
private fun BytecodePatchContext.allClasses(): List<ClassDef> {
    val found = mutableListOf<ClassDef>()
    classDefForEach { found.add(it) }
    return found
}
private fun callOne(reg: Int, name: String, signature: String) =
    "invoke-static/range {v$reg .. v$reg}, $HOOK->$name$signature"

private val labels = resourcePatch {
    execute {
        document("res/values/strings.xml").use { doc ->
            val nodes = doc.getElementsByTagName("string")
            val entries = (0 until nodes.length).mapNotNull { nodes.item(it) as? Element }
            require(entries.count { it.getAttribute("name") == "menu_add_to_downloads" } == 1) {
                "SoundCloud: native Download resource missing or ambiguous"
            }
            // Use dedicated strings so other SoundCloud UI and locale qualifiers stay untouched.
            if (entries.none { it.getAttribute("name") == "menu_download_offline_patch" }) {
                val item = doc.createElement("string")
                item.setAttribute("name", "menu_download_offline_patch")
                item.textContent = "Download offline"
                doc.documentElement.appendChild(item)
            }
            if (entries.none { it.getAttribute("name") == "menu_download_file_lucida" }) {
                val item = doc.createElement("string")
                item.setAttribute("name", "menu_download_file_lucida")
                item.textContent = "Download file"
                doc.documentElement.appendChild(item)
            }
        }
        addLocalizedLabel("vi", "menu_download_offline_patch", "Tải ngoại tuyến")
        addLocalizedLabel("vi", "menu_download_file_lucida", "Tải tệp")
        addLocalizedLabel("ru", "menu_download_offline_patch", "Скачать офлайн")
        addLocalizedLabel("ru", "menu_download_file_lucida", "Скачать файл")
    }
}

@Suppress("unused")
val downloadFilePatch = bytecodePatch(
    name = "Download tracks from anywhere",
    description = "Adds offline controls and a native Download file dialog for Original, WAV, FLAC and MP3 without playback effects.",
    default = true,
) {
    compatibleWith(soundcloud)
    category("Playback & Features")
    dependsOn(offlineButtons, labels, cv.nguoiquanli.nqlpatches.patches.soundcloud.soundCloudDialogObserver, cv.nguoiquanli.nqlpatches.patches.soundcloud.advancedAudioSettingsPatch)
    execute {
        val classes = allClasses()
        val methods = classes.asSequence().flatMap { it.methods.asSequence() }
            .filter { it.implementation != null && (it.name == "invoke" ||
                it.definingClass.contains("bottomsheet/track/") || it.calls("TrackMenuItem\$SelectiveDownload;-><init>")) }
            .toList()
        require(methods.none { it.definingClass.startsWith("Lcom/soundcloud/") && it.calls("$HOOK->ensureTrackMenu") }) {
            "SoundCloud: APK already contains this patch; use the original APK"
        }
        val mapper = methods.filter { it.calls("TrackMenuItem\$SelectiveDownload;-><init>") &&
            it.calls("BottomSheetViewModel\$MenuData;-><init>") }.one("track menu mapper")
        val click = methods.filter { it.name == "invoke" && it.parameterTypes.isEmpty() &&
            it.returnType == "Ljava/lang/Object;" && it.calls("TrackMenuItem\$SelectiveDownload;->") &&
            it.calls("TrackMenuItem\$RemoveFromDownload;->") }.one("track menu click")
        val playlistClick = methods.filter { it.name == "invoke" && it.parameterTypes.isEmpty() &&
            it.returnType == "Ljava/lang/Object;" && it.calls("PlaylistMenuItem\$Download;->") &&
            it.calls("PlaylistMenuItem\$Downloaded;->") }.one("playlist menu click")
        val ops = mapper.ops()
        val newIndex = ops.indices.filter { (ops[it] as? ReferenceInstruction)?.reference.toString()
            .endsWith("BottomSheetViewModel\$MenuData;") && ops[it].opcode == Opcode.NEW_INSTANCE }.one("menu allocation")
        val trackCall = ops.indices.filter { it > newIndex && ops[it].call()?.let { r ->
            r.definingClass.endsWith("/TrackItem;") && r.name == "getTrack" && r.parameterTypes.isEmpty()
        } == true }.one("track model")
        // Capture at the actual getter call, where its receiver is live; list rewrite follows it.
        require(ops.getOrNull(trackCall + 1)?.opcode == Opcode.MOVE_RESULT_OBJECT) { "SoundCloud: Track result missing" }
        val trackReg = (ops[trackCall + 1] as OneRegisterInstruction).registerA
        val itemReg = ops[trackCall].registers().first()
        val ctor = ops.indices.filter { it > trackCall && ops[it].call()?.let { r ->
            r.definingClass.endsWith("BottomSheetViewModel\$MenuData;") && r.name == "<init>"
        } == true }.one("menu constructor")
        // The last List parameter holds the actions; an earlier List holds share options.
        // Kotlin may build the actions with plus(), j0(), or another collection helper.
        val ctorRef = ops[ctor].call()!!
        val listArgs = ctorRef.parameterTypes.indices.filter { ctorRef.parameterTypes[it] == "Ljava/util/List;" }
        require(listArgs.size >= 2) { "SoundCloud: menu action List missing" }
        val listArg = listArgs.last()
        require(ctorRef.parameterTypes.none { it == "J" || it == "D" }) { "SoundCloud: wide menu constructor unsupported" }
        val liveList = ops[ctor].registers()[listArg + 1]
        require(liveList <= 255 && trackReg <= 255 && itemReg <= 255) { "SoundCloud: result register exceeds DEX encoding" }
        require((trackCall + 2 until ctor).none { ops[it].opcode in setOf(Opcode.IF_EQ, Opcode.IF_NE, Opcode.IF_LT, Opcode.IF_GE, Opcode.IF_GT, Opcode.IF_LE, Opcode.IF_EQZ, Opcode.IF_NEZ, Opcode.IF_LTZ, Opcode.IF_GEZ, Opcode.IF_GTZ, Opcode.IF_LEZ, Opcode.GOTO, Opcode.GOTO_16, Opcode.GOTO_32, Opcode.PACKED_SWITCH, Opcode.SPARSE_SWITCH) }) {
            "SoundCloud: branched model construction requires review"
        }
        require(click.accessFlags and 8 == 0 && click.implementation!!.registerCount >= 2) { "SoundCloud: click has no scratch register" }
        val unitField = click.ops().filter { it.opcode == Opcode.SGET_OBJECT }
            .mapNotNull { (it as? ReferenceInstruction)?.reference as? FieldReference }
            .filter { it.definingClass == "Lkotlin/Unit;" && it.type == "Lkotlin/Unit;" }
            .map { it.toString() }.distinct().one("Kotlin Unit singleton in click handler")
        val superTypes = classes.associate { it.type to it.superclass }
        val activities = classes.filter { it.type.startsWith("Lcom/soundcloud/") }.flatMap { c ->
            c.methods.filter { it.name == "onResume" && it.parameterTypes.isEmpty() && it.returnType == "V" &&
                it.implementation != null && it.ops().any { i -> i.opcode == Opcode.INVOKE_SUPER || i.opcode == Opcode.INVOKE_SUPER_RANGE } }
        }.filter { m ->
            var type = m.definingClass
            val seen = mutableSetOf<String>()
            var activity = false
            while (seen.add(type)) {
                if (type == "Landroid/app/Activity;" || type == "Landroidx/appcompat/app/AppCompatActivity;" ||
                    type == "Landroidx/fragment/app/FragmentActivity;" || type == "Landroidx/activity/ComponentActivity;") { activity = true; break }
                type = superTypes[type] ?: break
            }
            activity
        }
        require(activities.isNotEmpty()) { "SoundCloud: Activity lifecycle anchor missing" }
        val edits = mutableListOf<Edit>()
        edits += Edit(playlistClick, 0, "invoke-static/range {p0 .. p0}, $HOOK->tapPlaylistMenu(Ljava/lang/Object;)V")
        edits += Edit(mapper, trackCall, callOne(itemReg, "setTrackItemForMenu", "(Ljava/lang/Object;)V"))
        edits += Edit(mapper, trackCall + 2, callOne(trackReg, "setTrackForMenu", "(Ljava/lang/Object;)V"))
        edits += Edit(mapper, ctor, callOne(liveList, "ensureTrackMenu", "(Ljava/util/List;)Ljava/util/List;") + "\nmove-result-object v$liveList")
        activities.forEach { edits += Edit(it, 0, "invoke-static/range {p0 .. p0}, $HOOK->onResume(Landroid/app/Activity;)V") }
        // Preflight every required anchor above before the first bytecode edit.
        applyEdits(edits)
        mutable(click).apply {
            val original = implementation!!.instructions.first()
            addInstructionsWithLabels(0, """
                invoke-static/range {p0 .. p0}, $HOOK->handleMenuTap(Ljava/lang/Object;)Z
                move-result v0
                if-eqz v0, :native_click
                sget-object v0, $unitField
                return-object v0
            """.trimIndent(), ExternalLabel("native_click", original))
        }
    }
}

@Suppress("unused")
val hideCastIconPatch = bytecodePatch(
    name = "Hide Cast icon", description = "Hide SoundCloud Cast menu and player controls", default = true,
) {
    compatibleWith(soundcloud)
    category("Interface")
    dependsOn(soundCloudExtension)
    execute {
        installSoundCloudOption("Cast")
        val classes = allClasses()
        val edits = mutableListOf<Edit>()
        var menus = 0; var views = 0
        classes.filter { it.type.startsWith("Lcom/soundcloud/android/cast/") }.flatMap { it.methods }.forEach { m ->
            val ops = m.ops()
            ops.forEachIndexed { index, op ->
                val r = op.call() ?: return@forEachIndexed
                if (r.definingClass == "Landroid/view/MenuItem;" && r.name == "setVisible" && r.parameterTypes == listOf("Z")) {
                    val receiver = op.registers().first()
                    var at = index + 1
                    if (ops.getOrNull(at)?.opcode == Opcode.MOVE_RESULT_OBJECT) at++
                    edits += Edit(m, at, callOne(receiver, "hideMenu", "(Landroid/view/MenuItem;)V")); menus++
                }
                if (r.definingClass.endsWith("MediaRouteButton;") && r.name == "setDialogFactory") {
                    require(r.returnType == "V") { "SoundCloud: Cast fluent return changed" }
                    edits += Edit(m, index + 1, callOne(op.registers().first(), "hideView", "(Landroid/view/View;)V")); views++
                }
            }
        }
        require(menus > 0 && views > 0) { "SoundCloud: Cast anchors incomplete: menu=$menus, view=$views" }
        applyEdits(edits)
    }
}


// Share only class names, never mutable instruction indices across patches.
private var toolbarCandidates: List<String> = emptyList()
private val toolbarIndex = bytecodePatch {
    dependsOn(soundCloudExtension)
    execute {
        val candidates = mutableListOf<String>()
        classDefForEach { cls ->
            if (cls.methods.any { method ->
                method.implementation?.instructions?.any { op ->
                    val ref = op.call()
                    ref?.name == "setVisible" && ref.definingClass == "Landroid/view/MenuItem;"
                } == true
            }) candidates += cls.type
        }
        toolbarCandidates = candidates
    }
}

@Suppress("unused")
val hideInboxIconPatch = bytecodePatch(
    name = "Hide Inbox icon",
    description = "Hides Inbox in the toolbar and Message on artist and user profiles.",
    default = true,
) {
    compatibleWith(soundcloud)
    category("Interface")
    dependsOn(toolbarIndex, profileMessage)
    execute {
        installSoundCloudOption("Inbox")
        data class Replacement(val method: Method, val index: Int, val code: String)
        val replacements = mutableListOf<Replacement>()
        val inboxId = resourceId(ResourceType.ID, "inbox_menu_item").toInt()
        val methods = toolbarCandidates.mapNotNull { classDefByOrNull(it) }.flatMap { it.methods }
        // Anchors describe the Inbox menu item's provider or resource field, not its class name.
        methods.filter { it.calls("InboxMenuItemProvider;->get(") || it.calls("->inbox_menu_item:") ||
            it.ops().any { op -> (op as? NarrowLiteralInstruction)?.narrowLiteral == inboxId } }.forEach { m ->
            val ops = m.ops()
            val inboxRegisters = mutableSetOf<Int>()
            val idRegisters = mutableSetOf<Int>()
            val inboxResults = mutableSetOf<Int>()
            ops.forEachIndexed { i, op ->
                val ref = op.call()
                val provider = ref?.definingClass?.endsWith("InboxMenuItemProvider;") == true && ref.name == "get"
                val directLookup = ref?.definingClass == "Landroid/view/Menu;" && ref.name == "findItem" &&
                    op.registers().getOrNull(1) in idRegisters
                if((provider || directLookup) && ref?.returnType == "Landroid/view/MenuItem;") inboxResults.add(i + 1)
                val sourceInbox = op is TwoRegisterInstruction && op.registerB in inboxRegisters &&
                    op.opcode in setOf(Opcode.MOVE_OBJECT, Opcode.MOVE_OBJECT_FROM16, Opcode.MOVE_OBJECT_16)
                val sourceId = op is TwoRegisterInstruction && op.registerB in idRegisters &&
                    op.opcode in setOf(Opcode.MOVE, Opcode.MOVE_FROM16, Opcode.MOVE_16)
                if(op is OneRegisterInstruction && op.opcode.setsRegister()) {
                    inboxRegisters.remove(op.registerA); idRegisters.remove(op.registerA)
                    if(sourceInbox || (op.opcode == Opcode.MOVE_RESULT_OBJECT && i in inboxResults)) inboxRegisters.add(op.registerA)
                    if(sourceId || (op as? NarrowLiteralInstruction)?.narrowLiteral == inboxId ||
                        (op.opcode == Opcode.SGET && (op as? ReferenceInstruction)?.reference?.toString()
                        ?.contains("->inbox_menu_item:") == true)) idRegisters.add(op.registerA)
                }
                if(op.opcode in setOf(Opcode.GOTO, Opcode.GOTO_16, Opcode.GOTO_32, Opcode.PACKED_SWITCH, Opcode.SPARSE_SWITCH,
                    Opcode.IF_EQ, Opcode.IF_NE, Opcode.IF_LT, Opcode.IF_GE, Opcode.IF_GT, Opcode.IF_LE,
                    Opcode.IF_EQZ, Opcode.IF_NEZ, Opcode.IF_LTZ, Opcode.IF_GEZ, Opcode.IF_GTZ, Opcode.IF_LEZ)) {
                    inboxRegisters.clear(); idRegisters.clear()
                }
                if(ref?.definingClass == "Landroid/view/MenuItem;" && ref.name == "setVisible" && ref.parameterTypes == listOf("Z")) {
                    val regs = op.registers()
                    if(regs.first() in inboxRegisters) {
                        val args = if(op is RegisterRangeInstruction)
                            "invoke-static/range {v${regs[0]} .. v${regs[1]}}"
                        else "invoke-static {v${regs[0]}, v${regs[1]}}"
                        replacements.add(Replacement(m, i,
                            "$args, $HOOK->forceInboxHidden(Landroid/view/MenuItem;Z)Landroid/view/MenuItem;"))
                    }
                }
            }
        }
        require(replacements.isNotEmpty()) { "SoundCloud: cannot prove the toolbar Inbox visibility anchor; APK structure unsupported" }
        replacements.groupBy { it.method }.forEach { (m, edits) ->
            val target = mutable(m)
            edits.sortedByDescending { it.index }.forEach { target.replaceInstruction(it.index, it.code) }
        }
    }
}

@Suppress("unused")
val hideNotificationsIconPatch = bytecodePatch(
    name = "Hide Notifications icon",
    description = "Hide the toolbar Notifications action next to Cast, including its reserved toolbar space",
    default = true,
) {
    compatibleWith(soundcloud)
    category("Interface")
    dependsOn(toolbarIndex)
    execute {
        installSoundCloudOption("Notifications")
        data class Replacement(val method: Method, val index: Int, val code: String)
        val replacements = mutableListOf<Replacement>()
        val notificationsId = resourceId(ResourceType.ID, "activity_feed_menu_item").toInt()
        val methods = toolbarCandidates.mapNotNull { classDefByOrNull(it) }.flatMap { it.methods }
        // Anchors describe the Inbox menu item's provider or resource field, not its class name.
        methods.filter { it.calls("ActivityFeedMenuItemProvider;->get(") || it.calls("->activity_feed_menu_item:") ||
            it.ops().any { op -> (op as? NarrowLiteralInstruction)?.narrowLiteral == notificationsId } }.forEach { m ->
            val ops = m.ops()
            val notificationsRegisters = mutableSetOf<Int>()
            val idRegisters = mutableSetOf<Int>()
            val notificationsResults = mutableSetOf<Int>()
            ops.forEachIndexed { i, op ->
                val ref = op.call()
                val provider = ref?.definingClass?.endsWith("ActivityFeedMenuItemProvider;") == true && ref.name == "get"
                val directLookup = ref?.definingClass == "Landroid/view/Menu;" && ref.name == "findItem" &&
                    op.registers().getOrNull(1) in idRegisters
                if((provider || directLookup) && ref?.returnType == "Landroid/view/MenuItem;") notificationsResults.add(i + 1)
                val sourceInbox = op is TwoRegisterInstruction && op.registerB in notificationsRegisters &&
                    op.opcode in setOf(Opcode.MOVE_OBJECT, Opcode.MOVE_OBJECT_FROM16, Opcode.MOVE_OBJECT_16)
                val sourceId = op is TwoRegisterInstruction && op.registerB in idRegisters &&
                    op.opcode in setOf(Opcode.MOVE, Opcode.MOVE_FROM16, Opcode.MOVE_16)
                if(op is OneRegisterInstruction && op.opcode.setsRegister()) {
                    notificationsRegisters.remove(op.registerA); idRegisters.remove(op.registerA)
                    if(sourceInbox || (op.opcode == Opcode.MOVE_RESULT_OBJECT && i in notificationsResults)) notificationsRegisters.add(op.registerA)
                    if(sourceId || (op as? NarrowLiteralInstruction)?.narrowLiteral == notificationsId ||
                        (op.opcode == Opcode.SGET && (op as? ReferenceInstruction)?.reference?.toString()
                        ?.contains("->activity_feed_menu_item:") == true)) idRegisters.add(op.registerA)
                }
                if(op.opcode in setOf(Opcode.GOTO, Opcode.GOTO_16, Opcode.GOTO_32, Opcode.PACKED_SWITCH, Opcode.SPARSE_SWITCH,
                    Opcode.IF_EQ, Opcode.IF_NE, Opcode.IF_LT, Opcode.IF_GE, Opcode.IF_GT, Opcode.IF_LE,
                    Opcode.IF_EQZ, Opcode.IF_NEZ, Opcode.IF_LTZ, Opcode.IF_GEZ, Opcode.IF_GTZ, Opcode.IF_LEZ)) {
                    notificationsRegisters.clear(); idRegisters.clear()
                }
                if(ref?.definingClass == "Landroid/view/MenuItem;" && ref.name == "setVisible" && ref.parameterTypes == listOf("Z")) {
                    val regs = op.registers()
                    if(regs.first() in notificationsRegisters) {
                        val args = if(op is RegisterRangeInstruction)
                            "invoke-static/range {v${regs[0]} .. v${regs[1]}}"
                        else "invoke-static {v${regs[0]}, v${regs[1]}}"
                        replacements.add(Replacement(m, i,
                            "$args, $HOOK->forceNotificationsHidden(Landroid/view/MenuItem;Z)Landroid/view/MenuItem;"))
                    }
                }
            }
        }
        require(replacements.isNotEmpty()) { "SoundCloud: cannot prove the toolbar Notifications visibility anchor; APK structure unsupported" }
        replacements.groupBy { it.method }.forEach { (m, edits) ->
            val target = mutable(m)
            edits.sortedByDescending { it.index }.forEach { target.replaceInstruction(it.index, it.code) }
        }
    }
}
