package app.template.patches.zalo

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

// Delete all media (issue 91): a "Delete all ..." entry in the Media Store's three-dots menu (conversation info),
// right under "Select". It deletes every item of the current tab (Media / Link / File / Voice), read from the local
// DB in pages through Zalo's own loader so the Media tab's filter applies, from the chat for the current user only.
// The extension (deleteall/) owns the confirmation, batching (50 per batch, 1 s apart) and progress; this patch only
// hooks the Media Store and fills the extension's bridge.
//
// Hooks, all in the Media Store (26.12.01 names in brackets):
//  - MediaStoreView.n5(ActionBarMenu)  menu creation: add the entry after Zalo's own entries.
//  - d7g.L()                           the menu state update (Select's label and visibility): the entry is synced
//                                      at every return (the presenter is captured at entry: L reuses p0).
//  - MediaStoreView.x5(I)Z             menu click: claim our id before Zalo's handler.
//  - MediaStoreView.r5()               onViewFinished: stop a running deletion.
// Deletion path (open point resolved): ezz.c(b2g, j8g, List<ihf>, forEveryone = false, jhf), the same call
// Select -> Delete reaches through f.C(...) once rrr.f() (undo enabled) is false. Calling it directly takes the
// non-undo branch for this action only, with no change to the global undo setting, the selection cap or any
// other flow. Enumeration (open point resolved): b2g.q(vqe, offset, limit) in pages, the very call Zalo's own
// DB loader makes (fif case 5), so filter, sender and expiry handling are Zalo's own; cloud loading is never
// triggered. Evidence: analysis/zalo-26.12.01/notes/delete-all-media.md.

private const val MEDIA_STORE_VIEW = "Lcom/zing/zalo/ui/mediastore/MediaStoreView;"
private const val MEDIA_STORE_BASE_PAGE = "Lcom/zing/zalo/ui/mediastore/MediaStoreBasePage;"
private const val MEDIA_STORE_SEARCH_PAGE = "Lcom/zing/zalo/ui/mediastore/search/MediaStoreSearchPage;"
private const val PAGE_CONTROLLER_INTERFACE = "Lcom/zing/zalo/ui/mediastore/d;"
private const val PAGE_CONTROLLER = "Lcom/zing/zalo/ui/mediastore/f;"
private const val ACTION_BAR_MENU = "Lcom/zing/zalo/zview/actionbar/ActionBarMenu;"
private const val ACTION_BAR_MENU_ITEM = "Lcom/zing/zalo/zview/actionbar/ActionBarMenuItem;"
private const val RED_DOT_TEXT_VIEW = "Lcom/zing/zalo/uicomponents/reddot/RedDotRobotoTextView;"
private const val CREATE_MEDIA_STORE_PARAM = "Lcom/zing/zalo/control/mediastore/CreateMediaStoreParam;"
private const val MEDIA_STORE_ITEM = "Lcom/zing/zalo/control/MediaStoreItem;"
private const val DA_MESSAGE_ID = "Lcom/zing/zalo/data/entity/chat/message/MessageId;"

// Obfuscated 26.12.01 members the bridge calls; verified at patch time by [verifyDeleteAllMembers].
private const val SEARCH_BASE_VIEW = "Ltfw;" // MediaStoreView.R6() return, MediaStoreView's base class
private const val STORE = "Lb2g;" // data model: .a CreateMediaStoreParam, .q(vqe, I, I) one DB page
private const val MEDIA_TYPE = "Lj8g;" // enum MEDIA_STORE_TYPE_*
private const val FILTER = "Lega;" // enum NO_FILTER / FILTER_BY_PHOTO / FILTER_BY_VIDEO / FILTER_BY_SENDER
private const val LOAD_PARAM = "Lvqe;" // load request, <init>(j8g, Z, I)
private const val DB_PAGE = "Lq5;" // page result: .b offset after the page, .c items
private const val DELETE_ADAPTER = "Lihf;" // ghf adapter around a MediaStoreItem
private const val DELETER = "Lezz;" // ezz.c: the delete routine
private const val DELETE_CALLBACK = "Ljhf;"
private const val DA_MESSAGE = "Lh04;" // chat message; .b MessageId
private const val PRESENTER_BASE = "Lrm1;" // d7g's base presenter; .a its view
private const val PRESENTER_BASE_VIEW_FIELD = "$PRESENTER_BASE->a:Lvjh;"

/** `MediaStoreView.n5(ActionBarMenu)`: builds the three-dots menu (search, more, Select, change layout). */
private object MediaStoreMenuCreateFingerprint : Fingerprint(
    definingClass = MEDIA_STORE_VIEW,
    name = "n5",
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = listOf(ACTION_BAR_MENU),
    filters = listOf(
        fieldAccess(opcode = Opcode.SGET, name = "action_bar_menu_more", type = "I"),
        fieldAccess(opcode = Opcode.SGET, name = "menu_multi_select", type = "I"),
        fieldAccess(opcode = Opcode.SGET, name = "menu_change_layout_sub", type = "I"),
    ),
)

/** `MediaStoreView.x5(I)Z`: the menu click handler (search, change layout, Select, more, upload to ZCloud). */
private object MediaStoreMenuClickFingerprint : Fingerprint(
    definingClass = MEDIA_STORE_VIEW,
    name = "x5",
    returnType = "Z",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = listOf("I"),
    filters = listOf(
        fieldAccess(opcode = Opcode.SGET, name = "menu_change_layout_sub", type = "I"),
        fieldAccess(opcode = Opcode.SGET, name = "menu_multi_select", type = "I"),
        fieldAccess(opcode = Opcode.SGET, name = "action_bar_menu_more", type = "I"),
        fieldAccess(opcode = Opcode.SGET, name = "menu_item_upload_zcloud", type = "I"),
    ),
)

/**
 * `d7g.L()`: the presenter's menu state update. Sets Select's label per tab (voice items string first) and the
 * visibility of the more / Select / change layout entries.
 */
private object MediaStoreMenuStateFingerprint : Fingerprint(
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = emptyList(),
    filters = listOf(
        fieldAccess(opcode = Opcode.SGET, name = "str_ms_multi_select_voice_items", type = "I"),
        fieldAccess(opcode = Opcode.SGET, name = "action_bar_menu_more", type = "I"),
        fieldAccess(opcode = Opcode.SGET, name = "menu_multi_select", type = "I"),
        fieldAccess(opcode = Opcode.SGET, name = "menu_change_layout_sub", type = "I"),
    ),
)

/** `MediaStoreView.r5()`: onViewFinished, logs "[MS]- MSPresenter" / "onViewFinished(". */
private object MediaStoreFinishedFingerprint : Fingerprint(
    definingClass = MEDIA_STORE_VIEW,
    name = "r5",
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = emptyList(),
    filters = listOf(
        string("onViewFinished("),
        string("[MS]- MSPresenter"),
    ),
)

private val Instruction.methodRef get() = (this as? ReferenceInstruction)?.reference as? MethodReference
private val Instruction.fieldRef get() = (this as? ReferenceInstruction)?.reference as? FieldReference

private fun MethodReference.smali() = "$definingClass->$name(${parameterTypes.joinToString("")})$returnType"
private fun FieldReference.smali() = "$definingClass->$name:$type"

private fun requireMethod(owner: String, name: String, parameters: List<String>, returnType: String) {
    check(classDefBy(owner).methods.any {
        it.name == name && it.returnType == returnType && it.parameterTypes.map(CharSequence::toString) == parameters
    }) { "Delete all media: $owner->$name(${parameters.joinToString("")})$returnType not found" }
}

private fun requireField(owner: String, name: String, type: String) {
    check(classDefBy(owner).fields.any { it.name == name && it.type == type }) {
        "Delete all media: $owner->$name:$type not found"
    }
}

/** Fails the patch, naming the member, when a 26.12.01 member the bridge calls is not as the bridge expects. */
private fun verifyDeleteAllMembers() {
    classDefBy(MEDIA_STORE_SEARCH_PAGE)
    requireMethod(MEDIA_STORE_VIEW, "R6", emptyList(), SEARCH_BASE_VIEW)
    requireMethod(MEDIA_STORE_BASE_PAGE, "Z6", emptyList(), PAGE_CONTROLLER_INTERFACE)
    requireMethod(PAGE_CONTROLLER, "S", emptyList(), STORE)
    requireMethod(PAGE_CONTROLLER, "U", emptyList(), MEDIA_TYPE)
    requireField(STORE, "a", CREATE_MEDIA_STORE_PARAM)
    requireField(CREATE_MEDIA_STORE_PARAM, "b", FILTER)
    requireMethod(STORE, "q", listOf(LOAD_PARAM, "I", "I"), DB_PAGE)
    requireMethod(LOAD_PARAM, "<init>", listOf(MEDIA_TYPE, "Z", "I"), "V")
    requireField(DB_PAGE, "b", "I")
    requireField(DB_PAGE, "c", "Ljava/lang/Object;")
    requireField(MEDIA_STORE_ITEM, "q", DA_MESSAGE)
    requireField(DA_MESSAGE, "b", DA_MESSAGE_ID)
    requireMethod(DELETE_ADAPTER, "<init>", listOf(MEDIA_STORE_ITEM), "V")
    requireMethod(DELETER, "c", listOf(STORE, MEDIA_TYPE, "Ljava/util/List;", "Z", DELETE_CALLBACK), "Z")
    // The callback is an interface (g(String), j(Z), m(MessageId, Z)); the extension proxies it.
    check(AccessFlags.INTERFACE.isSet(classDefBy(DELETE_CALLBACK).accessFlags)) { "Delete all media: $DELETE_CALLBACK is not an interface" }
}

private fun MutableMethod.locals(): Int {
    val parameters = (if (AccessFlags.STATIC.isSet(accessFlags)) 0 else 1) +
        parameterTypes.sumOf { if (it.toString() == "J" || it.toString() == "D") 2.toInt() else 1.toInt() }
    return implementation!!.registerCount - parameters
}

@Suppress("unused")
val deleteAllMediaPatch = patch(
    name = "Delete all media",
    description = "Adds a Delete all item to the Media Store menu in chat info, per tab (photos & videos, links, " +
        "files, voice messages), that deletes every item of the tab from the chat for you, in batches, " +
        "after a confirmation.",
    default = true,
) {
    compatibleWith(Compatibility(
        name = "Zalo",
        packageName = "com.zing.zalo",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x0068FF,
        targets = listOf(AppTarget(version = "26.12.01")),
    ))

    dependsOn(nativeSignaturePatch)
    extendWith("extensions/extension.mpe")

    execute {
        registerApplied(PatchId.DELETE_ALL_MEDIA)
        verifyDeleteAllMembers()

        // ---------- menu creation: add the entry; resolve what the bridge needs from Zalo's own code ----------
        check(MediaStoreMenuCreateFingerprint.matchAll(1..1).size == 1)
        val create = MediaStoreMenuCreateFingerprint.method
        val createCode = create.implementation!!.instructions.toList()

        // Select is `y1t.f(ctx, menu_multi_select, str, 0)` added with ActionBarMenuItem.c(RedDotRobotoTextView);
        // its entry field is the first RedDotRobotoTextView put, the last one is "change layout".
        val selectIndex = createCode.indexOfFirst {
            it.opcode == Opcode.SGET && it.fieldRef?.name == "menu_multi_select"
        }
        check(selectIndex > 0)
        val itemFieldGet = createCode.take(selectIndex).last {
            it.opcode == Opcode.IGET_OBJECT && it.fieldRef?.definingClass == MEDIA_STORE_VIEW &&
                it.fieldRef?.type == ACTION_BAR_MENU_ITEM
        }
        val menuItemField = itemFieldGet.fieldRef!!
        val redDotPuts = createCode.withIndex().filter {
            it.value.opcode == Opcode.IPUT_OBJECT && it.value.fieldRef?.definingClass == MEDIA_STORE_VIEW &&
                it.value.fieldRef?.type == RED_DOT_TEXT_VIEW
        }
        check(redDotPuts.size == 2) { "expected the Select and change layout entry fields" }
        val selectField = redDotPuts.first().value.fieldRef!!
        val lastPut = redDotPuts.last()
        val hookIndex = lastPut.index + 1
        val stateUpdate = createCode[hookIndex].methodRef
        check(createCode[hookIndex].opcode == Opcode.INVOKE_VIRTUAL && stateUpdate != null &&
            stateUpdate.returnType == "V" && stateUpdate.parameterTypes.isEmpty()) {
            "the menu build does not end with the presenter's state update"
        }
        val viewRegister = (createCode[lastPut.index] as TwoRegisterInstruction).registerB

        val getContext = createCode.firstNotNullOf {
            it.methodRef?.takeIf { ref -> ref.name == "getContext" && ref.returnType == "Landroid/content/Context;" }
        }
        val itemFactoryCall = createCode.firstNotNullOf {
            it.methodRef?.takeIf { ref ->
                it.opcode == Opcode.INVOKE_STATIC && ref.returnType == RED_DOT_TEXT_VIEW &&
                    ref.parameterTypes.map(CharSequence::toString) == listOf("Landroid/content/Context;", "I", "I", "I")
            }
        }
        val textItemFactory = classDefBy(itemFactoryCall.definingClass).methods.single {
            AccessFlags.STATIC.isSet(it.accessFlags) && it.returnType == RED_DOT_TEXT_VIEW &&
                it.parameterTypes.map(CharSequence::toString) ==
                listOf("Landroid/content/Context;", "I", "Ljava/lang/String;", "Landroid/graphics/drawable/Drawable;")
        }
        val addToMenu = createCode.firstNotNullOf {
            it.methodRef?.takeIf { ref ->
                it.opcode == Opcode.INVOKE_VIRTUAL && ref.definingClass == ACTION_BAR_MENU_ITEM &&
                    ref.parameterTypes.map(CharSequence::toString) == listOf(RED_DOT_TEXT_VIEW)
            }
        }
        val factoryRef = "${textItemFactory.definingClass}->${textItemFactory.name}" +
            "(Landroid/content/Context;ILjava/lang/String;Landroid/graphics/drawable/Drawable;)$RED_DOT_TEXT_VIEW"

        create.addInstruction(hookIndex, "invoke-static {v$viewRegister}, $DELETE_ALL_MEDIA->onMenuCreated(Ljava/lang/Object;)V")
        registerHooks(PatchId.DELETE_ALL_MEDIA, create)

        // ---------- menu state: sync the entry at each return of the presenter's state update ----------
        check(MediaStoreMenuStateFingerprint.matchAll(1..1).size == 1)
        val state = MediaStoreMenuStateFingerprint.method
        check(state.definingClass == stateUpdate.definingClass) { "state update is not the method the menu build calls" }
        check(state.name == stateUpdate.name) { "state update is not the method the menu build calls" }
        val presenterViewField = state.getInstruction(0).fieldRef
        check(state.getInstruction(0).opcode == Opcode.IGET_OBJECT && presenterViewField?.smali() == PRESENTER_BASE_VIEW_FIELD) {
            "the state update no longer starts by reading the presenter's view"
        }
        val returns = state.implementation!!.instructions.withIndex()
            .filter { it.value.opcode == Opcode.RETURN_VOID }.map { it.index }
        check(returns.isNotEmpty())
        // The method reuses `this` (p0) as a scratch register before most returns, and has no spare register,
        // so the presenter is handed over at entry and the returns call a no-argument hook. A branch to a return
        // lands on the inserted call. Last first, so the earlier indexes stay valid.
        returns.asReversed().forEach { index ->
            state.addInstruction(index, "invoke-static {}, $DELETE_ALL_MEDIA->endMenuSync()V")
        }
        state.addInstruction(0, "invoke-static {p0}, $DELETE_ALL_MEDIA->beginMenuSync(Ljava/lang/Object;)V")
        registerHooks(PatchId.DELETE_ALL_MEDIA, state)

        // ---------- menu click: claim our id first ----------
        check(MediaStoreMenuClickFingerprint.matchAll(1..1).size == 1)
        val click = MediaStoreMenuClickFingerprint.method
        check(click.locals() >= 1) { "no free register at the start of the menu click handler" }
        click.addInstructionsWithLabels(0, """
            invoke-static {p0, p1}, $DELETE_ALL_MEDIA->onMenuClick(Ljava/lang/Object;I)Z
            move-result v0
            if-eqz v0, :nezumi_delete_all_not_ours
            return v0
        """.trimIndent(), ExternalLabel("nezumi_delete_all_not_ours", click.getInstruction(0)))
        registerHooks(PatchId.DELETE_ALL_MEDIA, click)

        // ---------- screen closed ----------
        check(MediaStoreFinishedFingerprint.matchAll(1..1).size == 1)
        val finished = MediaStoreFinishedFingerprint.method
        finished.addInstruction(0, "invoke-static {p0}, $DELETE_ALL_MEDIA->onScreenClosed(Ljava/lang/Object;)V")
        registerHooks(PatchId.DELETE_ALL_MEDIA, finished)

        // ---------- bridge ----------
        fun bridge(name: String, locals: Int, body: String) = rewriteBridge(name, locals, body, DELETE_ALL_BRIDGE)

        bridge("controller", 2, """
            check-cast p0, $MEDIA_STORE_VIEW
            invoke-virtual {p0}, $MEDIA_STORE_VIEW->R6()$SEARCH_BASE_VIEW
            move-result-object v0
            instance-of v1, v0, $MEDIA_STORE_SEARCH_PAGE
            if-nez v1, :none
            instance-of v1, v0, $MEDIA_STORE_BASE_PAGE
            if-eqz v1, :none
            check-cast v0, $MEDIA_STORE_BASE_PAGE
            invoke-virtual {v0}, $MEDIA_STORE_BASE_PAGE->Z6()$PAGE_CONTROLLER_INTERFACE
            move-result-object v0
            instance-of v1, v0, $PAGE_CONTROLLER
            if-eqz v1, :none
            return-object v0
            :none
            const/4 v0, 0x0
            return-object v0
        """)
        bridge("viewOfPresenter", 1, """
            check-cast p0, $PRESENTER_BASE
            iget-object v0, p0, $PRESENTER_BASE_VIEW_FIELD
            check-cast v0, $MEDIA_STORE_VIEW
            return-object v0
        """)
        bridge("selectItem", 1, """
            check-cast p0, $MEDIA_STORE_VIEW
            iget-object v0, p0, ${selectField.smali()}
            return-object v0
        """)
        bridge("contextOf", 1, """
            check-cast p0, $MEDIA_STORE_VIEW
            invoke-virtual {p0}, ${getContext.smali()}
            move-result-object v0
            return-object v0
        """)
        bridge("addMenuItem", 3, """
            check-cast p0, $MEDIA_STORE_VIEW
            invoke-virtual {p0}, ${getContext.smali()}
            move-result-object v0
            if-eqz v0, :none
            iget-object v1, p0, ${menuItemField.smali()}
            if-eqz v1, :none
            const/4 v2, 0x0
            invoke-static {v0, p1, p2, v2}, $factoryRef
            move-result-object v0
            invoke-virtual {v1, v0}, ${addToMenu.smali()}
            return-object v0
            :none
            const/4 v0, 0x0
            return-object v0
        """)
        bridge("mediaType", 1, """
            check-cast p0, $PAGE_CONTROLLER
            invoke-virtual {p0}, $PAGE_CONTROLLER->U()$MEDIA_TYPE
            move-result-object v0
            return-object v0
        """)
        bridge("store", 1, """
            check-cast p0, $PAGE_CONTROLLER
            invoke-virtual {p0}, $PAGE_CONTROLLER->S()$STORE
            move-result-object v0
            return-object v0
        """)
        bridge("filter", 1, """
            check-cast p0, $STORE
            iget-object v0, p0, $STORE->a:$CREATE_MEDIA_STORE_PARAM
            iget-object v0, v0, $CREATE_MEDIA_STORE_PARAM->b:$FILTER
            return-object v0
        """)
        bridge("newParam", 2, """
            check-cast p0, $MEDIA_TYPE
            new-instance v0, $LOAD_PARAM
            const/4 v1, 0x0
            invoke-direct {v0, p0, v1, v1}, $LOAD_PARAM-><init>(${MEDIA_TYPE}ZI)V
            return-object v0
        """)
        bridge("loadPage", 1, """
            check-cast p0, $STORE
            check-cast p1, $LOAD_PARAM
            invoke-virtual {p0, p1, p2, p3}, $STORE->q(${LOAD_PARAM}II)$DB_PAGE
            move-result-object v0
            return-object v0
        """)
        bridge("pageOffset", 1, """
            check-cast p0, $DB_PAGE
            iget v0, p0, $DB_PAGE->b:I
            return v0
        """)
        bridge("pageItems", 1, """
            check-cast p0, $DB_PAGE
            iget-object v0, p0, $DB_PAGE->c:Ljava/lang/Object;
            return-object v0
        """)
        bridge("messageId", 1, """
            check-cast p0, $MEDIA_STORE_ITEM
            iget-object v0, p0, $MEDIA_STORE_ITEM->q:$DA_MESSAGE
            if-eqz v0, :none
            iget-object v0, v0, $DA_MESSAGE->b:$DA_MESSAGE_ID
            return-object v0
            :none
            const/4 v0, 0x0
            return-object v0
        """)
        bridge("wrap", 1, """
            check-cast p0, $MEDIA_STORE_ITEM
            new-instance v0, $DELETE_ADAPTER
            invoke-direct {v0, p0}, $DELETE_ADAPTER-><init>($MEDIA_STORE_ITEM)V
            return-object v0
        """)
        // forEveryone = false: "delete for me" only, and (unlike f.C) never the undo window.
        bridge("deleteWrapped", 1, """
            check-cast p0, $STORE
            check-cast p1, $MEDIA_TYPE
            check-cast p3, $DELETE_CALLBACK
            const/4 v0, 0x0
            invoke-static {p0, p1, p2, v0, p3}, $DELETER->c($STORE${MEDIA_TYPE}Ljava/util/List;Z${DELETE_CALLBACK})Z
            move-result v0
            return v0
        """)
        bridge("callbackType", 1, """
            const-class v0, $DELETE_CALLBACK
            return-object v0
        """)
    }
}
