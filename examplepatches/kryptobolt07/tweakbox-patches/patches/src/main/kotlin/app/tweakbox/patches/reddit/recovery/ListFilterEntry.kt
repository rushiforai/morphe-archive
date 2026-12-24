package app.tweakbox.patches.reddit.recovery

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.newInstance
import app.morphe.patcher.util.smali.ExternalLabel
import app.tweakbox.patches.reddit.settings.kotlinUnitField
import app.tweakbox.patches.reddit.signedout.replaceSignedOutBridge
import app.tweakbox.patches.shared.body
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

internal const val PILLS = "Lapp/tweakbox/extension/reddit/FilterPills;"
internal const val FILTER_FUNCTION0 = "Lkotlin/jvm/functions/Function0;"
internal const val FILTER_FUNCTION1 = "Lkotlin/jvm/functions/Function1;"
private const val SORT_CLICKED = "Lcom/reddit/feeds/impl/ui/events/sort/OnSortDropdownClicked;"
private const val SORT_TYPE_CLASS = "Lcom/reddit/listing/model/sort/SortType;"
private const val FEED_REFRESH = "Lcom/reddit/feeds/ui/events/OnFeedRefresh;"
private const val REFRESH_TYPE = "Lcom/reddit/feeds/ui/events/FeedRefreshType;"
private const val REFRESH_MODE = "Lcom/reddit/feeds/ui/events/FeedRefreshInteractionMode;"
internal const val SORT_BUTTON = "Lcom/reddit/feeds/impl/ui/composables/sort/SortDropdownButton;"
internal const val VIEW_MODE_BUTTON = "Lcom/reddit/feeds/impl/ui/composables/sort/ListingViewModeButton;"
internal const val SAVED_TAB = "Lcom/reddit/profile/savedcontent/impl/ui/viewmodel/SavedContentViewModel\$SavedContentTabType;"
internal const val SAVED_POSTS_SCREEN = "Lcom/reddit/feeds/savedposts/impl/screen/SavedPostsFeedScreen;"
internal const val SAVED_COMMENTS_SCREEN = "Lcom/reddit/feeds/savedcomments/impl/ui/SavedCommentsFeedScreen;"
internal const val DIVIDER_STYLE = "Lcom/reddit/feeds/ui/composables/PostDividerStyle;"
internal const val DIVIDER_COLOR = "Lcom/reddit/ui/compose/ds/DividerColor;"
internal const val SAVED_BUTTON = "Lcom/reddit/profile/savedcontent/impl/ui/composables/SavedDropdownButton;"
private const val SAVED_MODEL = "Lcom/reddit/profile/savedcontent/impl/ui/viewmodel/SavedContentViewModel;"
private const val SAVED_PAGER = "Lcom/reddit/profile/savedcontent/impl/ui/viewmodel/SavedContentViewModel\$generatePagerUiModel\$1;"
private const val SHEET_SCREEN = "Lcom/reddit/screens/feedoptions/SubredditFeedOptionsBottomSheetScreen;"

/** The tap on a feed's sort header, which sends Reddit's sort-dropdown event to the feed. */
private object SortHeaderTapFingerprint : Fingerprint(
    name = "invoke",
    returnType = "Ljava/lang/Object;",
    filters = listOf(newInstance(SORT_CLICKED)),
)

private object SavedModelInitFingerprint : Fingerprint(definingClass = SAVED_MODEL, name = "<init>")

/** Reddit's helper that adds a plain list group to a Feed options menu. */
private object ListGroupFingerprint : Fingerprint(
    parameters = listOf("I", "Ljava/util/ArrayList;", "Ljava/util/List;"), returnType = "V",
    filters = listOf(
        fieldAccess(opcode = Opcode.SGET_OBJECT),
        methodCall(name = "<init>", parameters = listOf("I", "Ljava/lang/String;", "L", "Ljava/util/ArrayList;")),
        methodCall(definingClass = "Ljava/util/List;", name = "add"),
    ),
)

/** History's rows start with Reddit's sort header element; we build the same element for the Comments tab. */
private object HeaderElementFingerprint : Fingerprint(
    strings = listOf("history_sort_header"),
    returnType = "Ljava/lang/Object;",
)

/** The Comments tab's page of rows: its profile banner joined with the comment rows. */
private object CommentsPageFingerprint : Fingerprint(
    filters = listOf(
        newInstance(
            "Lcom/reddit/profile/submittedcommentsfeed/data/SubmittedCommentsFeedPagingDataSource\$getPagedData\$1;",
        ),
        methodCall(
            definingClass = "Lkotlin/collections/CollectionsKt;",
            parameters = listOf("Ljava/util/Collection;", "Ljava/lang/Iterable;"),
            returnType = "Ljava/util/ArrayList;",
        ),
    ),
)

/** A place that opens Reddit's Feed options sheet: builds the screen, sets its arguments and pushes it. */
private object OpenFeedOptionsFingerprint : Fingerprint(
    name = "emit",
    filters = listOf(
        newInstance(SHEET_SCREEN),
        fieldAccess(
            opcode = Opcode.SGET_OBJECT,
            definingClass = "Lcom/reddit/profile/submittedpostsfeed/analytics/PageType;",
            name = "ProfileTab",
        ),
    ),
)

/**
 * The filter buttons in every profile tab's header, drawn with Reddit's Feed Options pill in place of the single
 * dropdown, or around that pill on Posts. They open Reddit's own Feed options sheet.
 */
internal fun installListFilterEntry() {
    installSortTap()
    installPill()
    installBarChrome()
    installSheet()
    installPostsButtons()
    installSaved()
    installCommentsHeader()
}

/** Puts our sort header first on each page of the Comments tab, so Reddit draws a row for the pill. */
private fun installCommentsHeader() {
    val history = HeaderElementFingerprint.match().method.instructions.toList()
    val label = history.indexOfFirst {
        it.opcode == Opcode.CONST_STRING && (it as ReferenceInstruction).reference.toString() == "history_sort_header"
    }
    val header = (label - 1 downTo 0).first { history[it].opcode == Opcode.NEW_INSTANCE }
        .let { ((history[it] as ReferenceInstruction).reference as TypeReference).type }
    replaceSignedOutBridge(PILLS, "newHeader", locals = 8) {
        """
            new-instance v0, $header
            move-object v1, p0
            move-object v2, p0
            const/4 v3, 0x0
            move-object v4, p0
            const/4 v5, 0x0
            const/4 v6, 0x0
            const/4 v7, 0x0
            invoke-direct/range {v0 .. v7}, $header-><init>(Ljava/lang/String;Ljava/lang/String;ZLjava/lang/String;ZZZ)V
            return-object v0
        """
    }

    val page = CommentsPageFingerprint.match()
    val insns = page.method.instructions.toList()
    val isOwnerMethod = page.classDef.methods.single {
        it.parameterTypes.isEmpty() && it.returnType == "Z"
    }
    val ownerInsns = isOwnerMethod.body.instructions.toList()
    val getUsernameIdx = ownerInsns.indexOfFirst { insn ->
        insn.opcode == Opcode.INVOKE_INTERFACE &&
            ((insn as ReferenceInstruction).reference as? MethodReference)?.let {
                it.definingClass == "Lcom/reddit/session/Session;" && it.name == "getUsername"
            } == true
    }
    check(getUsernameIdx > 1) { "Comments data source owner check changed shape" }
    val usernameField = (getUsernameIdx - 1 downTo 0).firstNotNullOf { i ->
        val insn = ownerInsns[i]
        if (insn.opcode == Opcode.IGET_OBJECT) {
            ((insn as ReferenceInstruction).reference as FieldReference).takeIf { it.type == "Ljava/lang/String;" }
        } else {
            null
        }
    }
    val userParamField = (getUsernameIdx - 1 downTo 0).firstNotNullOf { i ->
        val insn = ownerInsns[i]
        if (insn.opcode == Opcode.IGET_OBJECT) {
            ((insn as ReferenceInstruction).reference as FieldReference).takeIf {
                it.definingClass == page.classDef.type && it.type == usernameField.definingClass
            }
        } else {
            null
        }
    }

    val emptyCall = insns.indexOfFirst { insn ->
        insn.opcode == Opcode.INVOKE_STATIC &&
            ((insn as ReferenceInstruction).reference as? MethodReference)?.let {
                it.parameterTypes.map(CharSequence::toString) == listOf("[Ljava/lang/Object;") &&
                    it.returnType == "Ljava/util/List;"
            } == true
    }
    check(emptyCall >= 0) { "Comments empty page rows not found" }
    val join = page.instructionMatches[1].index

    fun listHook(callIndex: Int, description: String): Pair<Int, String> {
        val call = insns[callIndex] as FiveRegisterInstruction
        val scratch = call.registerC
        val result = insns[callIndex + 1]
        check(result.opcode == Opcode.MOVE_RESULT_OBJECT) { "$description changed shape" }
        val rows = (result as OneRegisterInstruction).registerA
        check(scratch <= 15 && rows <= 15 && scratch != rows) { "$description registers unsupported" }
        return callIndex + 2 to """
            move-object/from16 v$scratch, p0
            iget-object v$scratch, v$scratch, $userParamField
            iget-object v$scratch, v$scratch, $usernameField
            invoke-static {v$scratch, v$rows}, $PILLS->commentsHeader(Ljava/lang/String;Ljava/util/List;)Ljava/util/List;
            move-result-object v$rows
        """.trimIndent()
    }

    listOf(
        listHook(emptyCall, "Comments empty page rows"),
        listHook(join, "Comments page rows"),
    ).sortedByDescending { it.first }.forEach { (index, code) ->
        page.method.addInstructions(index, code)
    }
}

/** Lets the sort header tap of a pinned list open its sheet. Every other tap keeps Reddit's own event. */
private fun installSortTap() {
    val match = SortHeaderTapFingerprint.match()
    val insns = match.method.body.instructions.toList()
    val created = insns.indexOfFirst {
        it.opcode == Opcode.NEW_INSTANCE && ((it as ReferenceInstruction).reference as TypeReference).type == SORT_CLICKED
    }
    check(created > 0) { "Sort header tap not found" }
    val element = insns[created + 1] as TwoRegisterInstruction
    val elementField = (insns[created + 2] as ReferenceInstruction).reference as FieldReference
    val sortHolder = insns[created + 3] as TwoRegisterInstruction
    val sortHolderField = (sortHolder as ReferenceInstruction).reference as FieldReference
    check(element.opcode == Opcode.IGET_OBJECT && sortHolder.opcode == Opcode.IGET_OBJECT)
    val headerField = (element as ReferenceInstruction).reference as FieldReference
    val send = insns.drop(created).first { it.opcode == Opcode.INVOKE_INTERFACE } as FiveRegisterInstruction
    val sink = send.registerC
    val scratch = (insns[created] as OneRegisterInstruction).registerA
    val id = element.registerA
    val owner = element.registerB

    val sortHolderClass = Fingerprint(
        definingClass = sortHolderField.type,
        name = "<init>",
        parameters = listOf(SORT_TYPE_CLASS, "Lcom/reddit/listing/model/sort/SortTimeFrame;"),
    ).match().classDef
    val sortField = sortHolderClass.fields.single { it.type == SORT_TYPE_CLASS }
    val unit = kotlinUnitField()

    match.method.addInstructions(
        created,
        """
            iget-object v$id, v$owner, $headerField
            iget-object v$id, v$id, $elementField
            iget-object v$scratch, v$owner, $sortHolderField
            iget-object v$scratch, v$scratch, $sortField
            invoke-virtual {v$scratch}, Ljava/lang/Enum;->name()Ljava/lang/String;
            move-result-object v$scratch
            invoke-static {v$sink, v$id, v$scratch}, $PILLS->sortClicked(Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;)Z
            move-result v$scratch
            if-eqz v$scratch, :tweakbox_native_sort
            sget-object v$sink, $unit
            return-object v$sink
        """.trimIndent(),
        ExternalLabel("tweakbox_native_sort", insns[created]),
    )

    val lambdaHolderField = match.classDef.fields.single { it.type == headerField.definingClass }
    replaceSignedOutBridge(PILLS, "elementId", locals = 1) {
        """
            instance-of v0, p0, ${match.classDef.type}
            if-eqz v0, :tweakbox_no_element
            check-cast p0, ${match.classDef.type}
            iget-object v0, p0, $lambdaHolderField
            if-eqz v0, :tweakbox_no_element
            iget-object v0, v0, $headerField
            if-eqz v0, :tweakbox_no_element
            iget-object v0, v0, $elementField
            return-object v0
            :tweakbox_no_element
            const/4 v0, 0x0
            return-object v0
        """
    }

    replaceSignedOutBridge(PILLS, "refreshFeed", locals = 4) {
        """
            new-instance v0, $FEED_REFRESH
            sget-object v1, $REFRESH_TYPE->PULL_TO_REFRESH:$REFRESH_TYPE
            sget-object v2, $REFRESH_MODE->MANUAL:$REFRESH_MODE
            const/4 v3, 0x0
            invoke-direct {v0, v1, v2, v3}, $FEED_REFRESH-><init>($REFRESH_TYPE${REFRESH_MODE}Z)V
            check-cast p0, Lkotlin/jvm/functions/Function1;
            invoke-interface {p0, v0}, Lkotlin/jvm/functions/Function1;->invoke(Ljava/lang/Object;)Ljava/lang/Object;
            return-void
        """
    }
}

/** Answers the Posts tab's own sheet request when one of our buttons beside its pill sent it. */
private fun installPostsButtons() {
    val opener = OpenFeedOptionsFingerprint.match().method
    val insns = opener.instructions.toList()
    val created = insns.indexOfFirst {
        it.opcode == Opcode.NEW_INSTANCE && ((it as ReferenceInstruction).reference as TypeReference).type == SHEET_SCREEN
    }
    val push = (created until insns.size).first { i ->
        val ref = (insns[i] as? ReferenceInstruction)?.reference as? MethodReference
        insns[i].opcode == Opcode.INVOKE_STATIC && ref != null && ref.parameterTypes.size == 3 &&
            ref.parameterTypes[0].toString() == "Landroid/content/Context;"
    }
    // The screen takes its arguments, then the listener that reloads the feed.
    val listener = insns.subList(created, push).last {
        it.opcode == Opcode.IPUT_OBJECT && ((it as ReferenceInstruction).reference as FieldReference).definingClass == SHEET_SCREEN
    } as TwoRegisterInstruction
    // The push's last argument is null. False leaves the same zero in it.
    val spare = (insns[push] as FiveRegisterInstruction).registerE
    opener.addInstructions(
        push,
        """
            invoke-static {v${listener.registerA}}, $PILLS->postsTapped(Ljava/lang/Object;)Z
            move-result v$spare
            if-nez v$spare, :tweakbox_posts_answered
            const/4 v$spare, 0x0
        """.trimIndent(),
        ExternalLabel("tweakbox_posts_answered", insns[push + 1]),
    )
}

/** Opens Reddit's Feed options sheet with menus of our own, with Reddit's list group style. */
private fun installSheet() {
    val style = ListGroupFingerprint.match().method.instructions.first { it.opcode == Opcode.SGET_OBJECT }
        .let { (it as ReferenceInstruction).reference as FieldReference }
    replaceSignedOutBridge(PILLS, "listStyle", locals = 1) {
        """
            sget-object v0, $style
            return-object v0
        """
    }

    val opener = OpenFeedOptionsFingerprint.match()
    val insns = opener.method.instructions.toList()
    val created = insns.indexOfFirst {
        it.opcode == Opcode.NEW_INSTANCE && ((it as ReferenceInstruction).reference as TypeReference).type == SHEET_SCREEN
    }
    val stores = insns.drop(created).take(12).filter {
        it.opcode == Opcode.IPUT_OBJECT && ((it as ReferenceInstruction).reference as FieldReference).definingClass == SHEET_SCREEN
    }.map { (it as ReferenceInstruction).reference as FieldReference }
    val argsField = stores.first { field ->
        runCatching {
            Fingerprint(
                definingClass = field.type, name = "<init>",
                parameters = listOf(SUBREDDIT_MODEL, "Ljava/util/List;"),
            ).match()
        }.isSuccess
    }
    val push = insns.drop(created).first { insn ->
        val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
        insn.opcode == Opcode.INVOKE_STATIC && ref != null && ref.parameterTypes.size == 3 &&
            ref.parameterTypes[0].toString() == "Landroid/content/Context;"
    }.let { (it as ReferenceInstruction).reference as MethodReference }
    replaceSignedOutBridge(PILLS, "openSheet", locals = 3) {
        """
            new-instance v0, $SHEET_SCREEN
            invoke-direct {v0}, $SHEET_SCREEN-><init>()V
            new-instance v1, ${argsField.type}
            const/4 v2, 0x0
            invoke-direct {v1, v2, p1}, ${argsField.type}-><init>(${SUBREDDIT_MODEL}Ljava/util/List;)V
            iput-object v1, v0, $argsField
            invoke-static {p0, v0, v2}, $push
            return-void
        """
    }
}

/** Keeps Saved's view model so the first button can show its Posts or Comments page. */
private fun installSaved() {
    SavedModelInitFingerprint.match().method.let { init ->
        // Hook right after super.<init>(...) so p0 is initialized and not yet overwritten by R8 register reuse.
        val superCall = init.instructions.indexOfFirst { insn ->
            insn.opcode == Opcode.INVOKE_DIRECT &&
                ((insn as ReferenceInstruction).reference as MethodReference).name == "<init>"
        }
        check(superCall >= 0) { "SavedContentViewModel super.<init> not found" }
        init.addInstructions(superCall + 1, "invoke-static/range {p0 .. p0}, $PILLS->savedModel(Ljava/lang/Object;)V")
    }
    // The constructor makes the page state as loading, then sets it to the posts page. Set either page on demand.
    val insns = SavedModelInitFingerprint.originalMethod.body.instructions.toList()
    fun reference(index: Int) = (insns[index] as ReferenceInstruction).reference
    val posts = insns.indices.first {
        insns[it].opcode == Opcode.SGET_OBJECT && (reference(it) as FieldReference).name == "POSTS"
    }
    val tabs = reference(posts) as FieldReference
    val stateOf = (posts downTo 0).first {
        insns[it].opcode == Opcode.INVOKE_STATIC &&
            (reference(it) as MethodReference).parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/Object;")
    }
    val state = reference((stateOf until posts).first { insns[it].opcode == Opcode.IPUT_OBJECT }) as FieldReference
    val makers = (posts until insns.size).filter { insns[it].opcode == Opcode.INVOKE_DIRECT }.take(3)
        .map { reference(it) as MethodReference }
    val (screens, page, loaded) = makers
    check(screens.definingClass == SAVED_PAGER && loaded.parameterTypes.single().toString() == page.definingClass) {
        "Saved page state changed shape"
    }
    // Reddit keeps the page factory to its own package, and we make one too.
    Fingerprint(definingClass = SAVED_PAGER, name = "<init>").match().classDef.let {
        it.setAccessFlags(it.accessFlags or AccessFlags.PUBLIC.value)
    }
    installStateBridges(PILLS, reference(stateOf) as MethodReference)
    replaceSignedOutBridge(PILLS, "showSaved", locals = 4) {
        """
            check-cast p0, $SAVED_MODEL
            sget-object v0, ${tabs.definingClass}->POSTS:${tabs.type}
            if-eqz p1, :tab
            sget-object v0, ${tabs.definingClass}->COMMENTS:${tabs.type}
            :tab
            new-instance v1, ${screens.definingClass}
            invoke-direct {v1, p0}, $screens
            new-instance v2, ${page.definingClass}
            invoke-direct {v2, v0, v1}, $page
            new-instance v3, ${loaded.definingClass}
            invoke-direct {v3, v2}, $loaded
            iget-object p0, p0, $state
            invoke-static {p0, v3}, $PILLS->writeMutableState(Ljava/lang/Object;Ljava/lang/Object;)V
            return-void
        """
    }
}
