package app.tweakbox.patches.reddit.recovery

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.checkCast
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.tweakbox.patches.reddit.signedout.replaceSignedOutBridge
import app.tweakbox.patches.shared.body
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

/** Bit of the Compose defaults mask (bit 29) that says the feed's refresh indicator offset was left to its default. */
private const val OFFSET_DEFAULT_MASK = 0x20000000

/** The float 4.0 (`4.dp`) as raw bits: the space Comments leaves above its rows. */
private const val SPACE_4_DP = 0x40800000

/** Lets our buttons use the scrolling row of the Feed Options bar, and gives that bar History's strip on a profile. Returns Reddit's surface. */
internal fun installScrollRow(composer: String): MethodReference {
    val bar = FlairFilterBarFingerprint.match().method
    val insns = bar.instructions.toList()
    fun call(index: Int) = (insns[index] as? ReferenceInstruction)?.reference as? MethodReference
    fun params(index: Int) = call(index)?.parameterTypes?.map(CharSequence::toString).orEmpty()
    val tag = insns.indexOfFirst {
        it.opcode == Opcode.CONST_STRING && (it as ReferenceInstruction).reference.toString() == "scrollable_tab_row"
    }
    check(tag > 0) { "Feed options scrolling row not found" }
    val row = (tag until insns.size).first { params(it).let { p -> p.size == 5 && p[0] == "I" && p[1] == "I" && p[2] == composer } }
    val content = (tag until row).last { params(it).let { p -> p.size == 3 && p[0] == "I" && p[2] == composer } }
    val weight = (tag until row).first { call(it)?.name == "<init>" && params(it) == listOf("F", "Z") }
    val rowCall = call(row)!!
    val contentCall = call(content)!!
    check(contentCall.returnType == rowCall.parameterTypes[4].toString()) { "Feed options scrolling row changed shape" }
    // The weight dwarfs that of the spacer Reddit puts after its sort button, so the row gets all the free width.
    replaceSignedOutBridge(PILLS, "scrollRow", locals = 6) {
        """
            check-cast p0, $composer
            check-cast p1, ${contentCall.parameterTypes[1]}
            new-instance v0, ${call(weight)!!.definingClass}
            const/high16 v1, 0x447a0000
            const/4 v2, 0x1
            invoke-direct {v0, v1, v2}, ${call(weight)}
            const v1, 0x74626672
            invoke-static {v1, p1, p0}, $contentCall
            move-result-object v1
            const/4 v2, -0x1
            const/16 v3, 0x180
            invoke-static {v2, v3, p0, v0, v1}, $rowCall
            return-void
        """
    }

    // The row paints Reddit's default surface over its bar. Every bar paints itself, so let that show.
    val rowMethod = Fingerprint(
        definingClass = rowCall.definingClass, name = rowCall.name,
        parameters = rowCall.parameterTypes.map(CharSequence::toString), returnType = "V",
    ).match().method
    val surface = rowMethod.instructions.toList()
    val paint = surface.indexOfFirst { insn ->
        ((insn as? ReferenceInstruction)?.reference as? MethodReference)?.parameterTypes?.getOrNull(3)?.toString() == "J"
    }
    val defaults = (paint downTo 0).first {
        surface[it].opcode == Opcode.CONST_16 && (surface[it] as NarrowLiteralInstruction).narrowLiteral == 0x1e
    }
    val transparent = surface.subList(0, paint).any { it.opcode == Opcode.CONST_WIDE_16 }
    check(paint > 0 && transparent) { "Feed options scrolling row surface changed shape" }
    rowMethod.replaceInstruction(defaults, "const/16 v${(surface[defaults] as OneRegisterInstruction).registerA}, 0x16")

    val composerImpl = (insns.last { insn ->
        ((insn as? ReferenceInstruction)?.reference as? MethodReference)?.parameterTypes?.map(CharSequence::toString) == listOf("Z")
    } as ReferenceInstruction).let { (it.reference as MethodReference).definingClass }
    // Draw the line right after the bar itself, on the path that did not skip it.
    val skip = insns.indexOfLast { insn ->
        val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
        insn.opcode == Opcode.INVOKE_VIRTUAL && ref?.definingClass == composerImpl &&
            ref.parameterTypes.isEmpty() && ref.returnType == "V"
    }
    val done = (skip downTo 0).first { insns[it].opcode == Opcode.GOTO || insns[it].opcode == Opcode.GOTO_16 }
    val ended = insns[done - 1]
    check(((ended as? ReferenceInstruction)?.reference as? MethodReference)?.parameterTypes?.map(CharSequence::toString) == listOf("Z")) {
        "Feed options bar ends differently"
    }
    val composerEnd = (ended as FiveRegisterInstruction).registerC
    val selectedTabReg = (insns[row] as FiveRegisterInstruction).registerC
    check(selectedTabReg <= 15 && row < done) { "Feed options tab index register unsupported" }
    bar.addInstructions(done, "invoke-static {v$composerEnd}, $PILLS->feedBarLine(Ljava/lang/Object;)V")
    // Suppress ScrollableTabRow selected-index auto-scroll on profile Posts so pill 0 never clips on the left.
    bar.addInstructions(
        row,
        """
            invoke-static {v$selectedTabReg}, $PILLS->postsTabIndex(I)I
            move-result v$selectedTabReg
        """.trimIndent(),
    )
    bar.addInstructions(
        0,
        "invoke-static/range {p4 .. p6}, $PILLS->feedBar(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)V",
    )
    return (surface[paint] as ReferenceInstruction).reference as MethodReference
}

/** Draws the sort header over Comments, History and the pinned lists on scroll up, the way Posts shows its bar. */
internal fun installStrip(composer: String, modifier: String, modifierCompanion: FieldReference, surface: MethodReference) {
    val posts = Fingerprint(strings = listOf("submitted_posts_screen_surface")).match().method.instructions.toList()
    fun MethodReference.params() = parameterTypes.map(CharSequence::toString)
    fun call(insns: List<Instruction>, index: Int) = (insns[index] as? ReferenceInstruction)?.reference as? MethodReference

    // Posts: AnimatedVisibility(shown, modifier, enter, exit, label, content, composer, changed, default).
    val animate = posts.indices.first { i ->
        call(posts, i)?.params()?.let { it.size == 9 && it[0] == "Z" && it[1] == modifier && it[4] == "Ljava/lang/String;" } == true
    }
    val animated = call(posts, animate)!!
    val slides = (0 until animate).filter { call(posts, it)?.params() == listOf("I", "Lkotlin/jvm/functions/Function1;") }
        .map { call(posts, it)!! }
    check(slides.size == 2) { "Posts bar slides moved" }
    val (enter, exit) = slides
    val align = (animate downTo 0).first { call(posts, it)?.params()?.let { p -> p.size == 2 && p[0] == modifier } == true &&
        posts[it].opcode == Opcode.INVOKE_VIRTUAL }
    val top = (align downTo 0).filter { posts[it].opcode == Opcode.SGET_OBJECT }
        .map { (posts[it] as ReferenceInstruction).reference as FieldReference }.first { it.type != it.definingClass }

    val bar = FlairFilterBarFingerprint.match().method.instructions.toList()
    val lambda = bar.firstNotNullOf { insn ->
        ((insn as? ReferenceInstruction)?.reference as? MethodReference)?.takeIf {
            it.params().size == 3 && it.params()[0] == "I" && it.params()[2] == composer && it.returnType.contains("/runtime/internal/")
        }
    }
    val sizes = bar.firstNotNullOf { insn ->
        ((insn as? ReferenceInstruction)?.reference as? MethodReference)?.takeIf {
            it.params() == listOf(modifier, "F") && it.returnType == modifier
        }
    }.definingClass
    // wrapContentSize(modifier, alignment, default): the feed's surface makes its children fill it.
    val wrap = Fingerprint(
        definingClass = sizes, parameters = listOf(modifier, top.type, "I"), returnType = modifier,
    ).match().method

    replaceSignedOutBridge(PILLS, "compose", locals = 3) {
        """
            check-cast p0, $composer
            check-cast p1, ${lambda.parameterTypes[1]}
            const v0, 0x74627374
            invoke-static {v0, p1, p0}, $lambda
            move-result-object v0
            const/4 v1, 0x6
            invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;
            move-result-object v1
            check-cast v0, Lkotlin/jvm/functions/Function2;
            invoke-interface {v0, p0, v1}, Lkotlin/jvm/functions/Function2;->invoke(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
            return-void
        """
    }
    replaceSignedOutBridge(PILLS, "slotType", locals = 1) {
        """
            const-class v0, ${animated.parameterTypes[5]}
            return-object v0
        """
    }
    replaceSignedOutBridge(PILLS, "slide", locals = 10) {
        """
            check-cast p0, $composer
            check-cast p2, Lkotlin/jvm/functions/Function1;
            check-cast p3, ${lambda.parameterTypes[1]}
            const v0, 0x7462736c
            invoke-static {v0, p3, p0}, $lambda
            move-result-object v5
            const/4 v0, 0x1
            invoke-static {v0, p2}, $enter
            move-result-object v2
            invoke-static {v0, p2}, $exit
            move-result-object v3
            sget-object v1, $modifierCompanion
            check-cast v1, $modifier
            sget-object v4, $top
            const/4 v0, 0x2
            invoke-static {v1, v4, v0}, $wrap
            move-result-object v1
            move v0, p1
            const/4 v4, 0x0
            move-object v6, p0
            const v7, 0x30000
            const/16 v8, 0x10
            invoke-static/range {v0 .. v8}, $animated
            return-void
        """
    }

    // Reddit's own divider between posts, moved down and across the width.
    val divider = Fingerprint(
        returnType = "V",
        parameters = listOf("L", DIVIDER_STYLE, composer, "I", "I"),
    ).match().method.instructions.firstNotNullOf { insn ->
        ((insn as? ReferenceInstruction)?.reference as? MethodReference)?.takeIf {
            it.params() == listOf(modifier, DIVIDER_COLOR, composer, "I", "I")
        }
    }
    val pad = bar.firstNotNullOf { insn ->
        ((insn as? ReferenceInstruction)?.reference as? MethodReference)?.takeIf {
            it.params() == listOf(modifier, "F", "F", "F", "F", "I") && it.returnType == modifier
        }
    }
    // background(modifier, colour, shape) as the bar paints itself. Dividers are translucent, so ours needs one.
    val paint = bar.indexOfFirst { insn ->
        ((insn as? ReferenceInstruction)?.reference as? MethodReference)?.let {
            it.params().size == 3 && it.params()[0] == modifier && it.params()[1] == "J" && it.returnType == modifier
        } == true
    }
    val background = call(bar, paint)!!
    val shape = (paint downTo 0).first { bar[it].opcode == Opcode.SGET_OBJECT }
        .let { (bar[it] as ReferenceInstruction).reference as FieldReference }
    // height(modifier, dp), as the sort bar sizes itself: the last sizing call that is not its width.
    val sized = SortBarFingerprint.match().method.instructions.mapNotNull {
        ((it as? ReferenceInstruction)?.reference as? MethodReference)?.takeIf { ref ->
            ref.definingClass == sizes && ref.params() == listOf(modifier, "F") && ref.returnType == modifier
        }
    }.take(2)
    check(sized.size == 2 && sized[0].name != sized[1].name) { "Sort bar sizing moved" }
    val (width, height) = sized
    replaceSignedOutBridge(PILLS, "line", locals = 6) {
        """
            check-cast p0, $composer
            sget-object v0, $modifierCompanion
            check-cast v0, $modifier
            sget-object v1, $top
            const/4 v2, 0x2
            invoke-static {v0, v1, v2}, $wrap
            move-result-object v0
            const/4 v1, 0x0
            move v2, p1
            const/4 v3, 0x0
            const/4 v4, 0x0
            const/16 v5, 0xd
            invoke-static/range {v0 .. v5}, $pad
            move-result-object v0
            const/high16 v1, 0x3f800000
            invoke-static {v0, v1}, $width
            move-result-object v0
            invoke-static {v0, v1}, $height
            move-result-object v0
            invoke-static {}, $PILLS->pageColour()J
            move-result-wide v1
            sget-object v3, $shape
            invoke-static {v0, v1, v2, v3}, $background
            move-result-object v0
            sget-object v1, $DIVIDER_COLOR->Weak:$DIVIDER_COLOR
            const/4 v2, 0x0
            invoke-static {v0, v1, p0, v2, v2}, $divider
            return-void
        """
    }

    // Surface(modifier, shape, elevation, colour, border, content, composer, changed, default), its middle ones default.
    check(surface.params().let { p -> p.size == 9 && p[0] == modifier && p[2] == "F" && p[3] == "J" && p[6] == composer }) {
        "Reddit's surface changed shape"
    }
    replaceSignedOutBridge(PILLS, "panel", locals = 10) {
        """
            check-cast p0, $composer
            check-cast p2, ${lambda.parameterTypes[1]}
            const v0, 0x7462706e
            invoke-static {v0, p2, p0}, $lambda
            move-result-object v6
            check-cast v6, Lkotlin/jvm/functions/Function2;
            sget-object v0, $modifierCompanion
            check-cast v0, $modifier
            const/high16 v1, 0x3f800000
            invoke-static {v0, v1}, $width
            move-result-object v0
            invoke-static {v0, p1}, $PILLS->barHeightIn(Ljava/lang/Object;F)Ljava/lang/Object;
            move-result-object v0
            check-cast v0, $modifier
            invoke-static {}, $PILLS->pageColour()J
            move-result-wide v3
            const/4 v1, 0x0
            const/4 v2, 0x0
            const/4 v5, 0x0
            move-object v7, p0
            const/high16 v8, 0x30000
            const/16 v9, 0x16
            invoke-static/range {v0 .. v9}, $surface
            return-void
        """
    }

    // The header section draws itself with the feed's context.
    val section = Fingerprint(strings = listOf("sort_bar_section_"), returnType = "Ljava/lang/String;", parameters = emptyList()).match()
    val draw = section.classDef.methods.single { it.returnType == "V" && it.parameterTypes.size == 3 && it.parameterTypes[1].toString() == composer }
    val context = draw.parameterTypes[0].toString()
    replaceSignedOutBridge(PILLS, "drawHeader", locals = 1) {
        """
            check-cast p0, ${section.classDef.type}
            check-cast p1, $context
            check-cast p2, $composer
            const/4 v0, 0x0
            invoke-virtual {p0, p1, p2, v0}, $draw
            return-void
        """
    }
    val sectionId = "${section.classDef.type}->${section.method.name}()Ljava/lang/String;"
    section.classDef.methods.single { it.name == draw.name && it.parameterTypes == draw.parameterTypes }.let { method ->
        check(method.body.registerCount - 4 >= 3) { "Sort header section has too few registers" }
        method.addInstructions(
            0,
            """
                move-object/from16 v0, p0
                invoke-virtual {v0}, $sectionId
                move-result-object v2
                move-object/from16 v1, p1
                invoke-static {v0, v1, v2}, $PILLS->header(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/String;)V
            """.trimIndent(),
        )
    }

    // The context is copied with other handlers, but its first callback, the feed's refresh, is never replaced.
    val contextInit = Fingerprint(
        definingClass = context, name = "<init>", returnType = "V",
        filters = listOf(fieldAccess(type = FILTER_FUNCTION0, opcode = Opcode.IPUT_OBJECT)),
    ).match().method
    check(contextInit.parameterTypes.take(2).map(CharSequence::toString) == listOf(FILTER_FUNCTION1, FILTER_FUNCTION0))
    val second = contextInit.body.registerCount - contextInit.parameterTypes.size + 1
    val key = contextInit.instructions.first { insn ->
        insn.opcode == Opcode.IPUT_OBJECT && (insn as TwoRegisterInstruction).registerA == second
    }.let { (it as ReferenceInstruction).reference as FieldReference }
    replaceSignedOutBridge(PILLS, "feedKey", locals = 1) {
        """
            check-cast p0, $context
            iget-object v0, p0, $key
            return-object v0
        """
    }

    val sink = contextInit.instructions.first { insn ->
        insn.opcode == Opcode.IPUT_OBJECT && (insn as TwoRegisterInstruction).registerA == second - 1
    }.let { (it as ReferenceInstruction).reference as FieldReference }
    replaceSignedOutBridge(PILLS, "feedSink", locals = 1) {
        """
            check-cast p0, $context
            iget-object v0, p0, $sink
            return-object v0
        """
    }

    val listType = "Landroidx/compose/foundation/lazy/b;"
    val (row, offset) = Fingerprint(definingClass = listType, name = "<init>", parameters = listOf("I", "I")).match().classDef.methods
        .filter { it.returnType == "I" && it.parameterTypes.isEmpty() }.sortedBy { it.name }.also { check(it.size == 2) { "List position moved" } }
    for ((bridge, method) in listOf("firstRow" to row, "firstRowOffset" to offset)) {
        replaceSignedOutBridge(PILLS, bridge, locals = 1) {
            """
                check-cast p0, $listType
                invoke-virtual {p0}, $listType->${method.name}()I
                move-result v0
                return v0
            """
        }
    }

    /** Adds hooks after a screen draws its feed; {@code hooks} name the argument each takes. */
    fun afterFeed(method: MutableMethod, hooks: List<Pair<String, String>>): Int {
        val insns = method.instructions.toList()
        val feed = insns.indices.single { call(insns, it)?.params()?.let { p -> listType in p && context in p && composer in p } == true }
        val params = call(insns, feed)!!.params()
        check(params.none { it == "J" || it == "D" }) { "Feed call changed shape" }
        val first = (insns[feed] as RegisterRangeInstruction).startRegister
        method.addInstructions(
            feed + 1,
            hooks.joinToString("\n") { (hook, type) ->
                val register = first + params.indexOf(type)
                "invoke-static/range {v$register .. v$register}, $PILLS->$hook(Ljava/lang/Object;)V"
            },
        )
        return feed
    }
    val strip = listOf("stripList" to listType, "stripFeed" to context, "strip" to composer)
    val comments = Fingerprint(strings = listOf("submitted_comments_screen_surface")).match().method
    val feed = afterFeed(comments, strip)
    val history = Fingerprint(strings = listOf("history_screen_surface")).match().method
    val historyFeed = afterFeed(history, strip)

    // Offset the pull-to-refresh indicator by our 52dp strip height on Comments and History so it drops cleanly below
    // the filter buttons (matching Posts) instead of colliding with or hiding behind them.
    val feedRef = call(comments.instructions.toList(), feed)!!
    val feedParams = feedRef.params()
    val composerIdx = feedParams.indexOf(composer)
    val dpType = feedParams[composerIdx + 2]
    check(feedParams[composerIdx + 1] == dpType && feedParams[composerIdx - 2] == "I") {
        "Feed refresh indicator offset parameters changed shape"
    }
    val feedMethod = Fingerprint(
        definingClass = feedRef.definingClass,
        name = feedRef.name,
        parameters = feedParams,
        returnType = "V",
    ).match().method
    check(feedMethod.instructions.any { (it as? NarrowLiteralInstruction)?.narrowLiteral == OFFSET_DEFAULT_MASK }) {
        "Feed refresh indicator offset default mask changed"
    }
    replaceSignedOutBridge(PILLS, "newDp", locals = 1) {
        """
            new-instance v0, $dpType
            invoke-direct {v0, p0}, $dpType-><init>(F)V
            return-object v0
        """
    }
    fun offsetRefresh(method: MutableMethod, feedIdx: Int, hook: String) {
        val first = (method.getInstruction(feedIdx) as RegisterRangeInstruction).startRegister
        val maskReg = first + composerIdx - 2
        val dpReg = first + composerIdx + 2
        check(maskReg <= 255 && dpReg <= 255) { "Feed refresh offset registers unsupported" }
        method.addInstructions(
            feedIdx,
            """
                const v$dpReg, 0xdfffffff
                and-int v$maskReg, v$maskReg, v$dpReg
                invoke-static {}, $PILLS->$hook()Ljava/lang/Object;
                move-result-object v$dpReg
                check-cast v$dpReg, $dpType
            """.trimIndent(),
        )
    }
    offsetRefresh(comments, feed, "commentsRefreshOffset")
    offsetRefresh(history, historyFeed, "historyRefreshOffset")

    for ((screen, hook) in listOf(SAVED_POSTS_SCREEN to "savedPosts", SAVED_COMMENTS_SCREEN to "savedComments")) {
        val method = Fingerprint(
            strings = listOf("saved_screen_surface"),
            filters = listOf(fieldAccess(type = screen, opcode = Opcode.IGET_OBJECT)),
        ).match().method
        val index = afterFeed(method, listOf("savedList" to listType, hook to context))
        // The feed's first parameter is the room above its rows. Saved leaves it out, so its default bit goes too.
        val first = (method.getInstruction(index) as RegisterRangeInstruction).startRegister
        val mask = first + composerIdx - 2
        check(feedParams[0] == "F" && first <= 255 && mask <= 255) { "Saved feed changed shape" }
        method.addInstructions(
            index,
            """
                const v$first, 0xffffffbf
                and-int v$mask, v$mask, v$first
                invoke-static {}, $PILLS->savedTop()F
                move-result v$first
            """.trimIndent(),
        )
        offsetRefresh(method, index + 4, "savedRefreshOffset")
    }

    // Comments leaves 4dp above its rows, which would put our buttons lower than on every other tab.
    val space = comments.instructions.toList().subList(0, feed).indexOfLast {
        it.opcode == Opcode.CONST_HIGH16 && (it as NarrowLiteralInstruction).narrowLiteral == SPACE_4_DP
    }
    val spaceReg = (comments.getInstruction(space) as OneRegisterInstruction).registerA
    comments.addInstructions(
        space + 1,
        """
            invoke-static/range {v$spaceReg .. v$spaceReg}, $PILLS->commentsTop(F)F
            move-result v$spaceReg
        """.trimIndent(),
    )

    // Saved's strip goes over each of its pages, right after Reddit draws the page.
    val lambdas = SavedBarFingerprint.match().method.instructions.filter { it.opcode == Opcode.NEW_INSTANCE }
        .map { ((it as ReferenceInstruction).reference as TypeReference).type }.toSet()
    val pager = Fingerprint(
        returnType = "Ljava/lang/Object;",
        parameters = List(4) { "Ljava/lang/Object;" },
        filters = listOf(checkCast(SAVED_TAB)),
    ).match().method
    check(pager.definingClass in lambdas) { "Saved pager no longer belongs to the Saved bar" }
    val pages = pager.instructions.toList()
    val tab = pages.indexOfFirst { it.opcode == Opcode.CHECK_CAST && (it as ReferenceInstruction).reference.toString() == SAVED_TAB }
    val host = (tab until pages.size).first {
        val params = call(pages, it)?.params()
        pages[it].opcode == Opcode.INVOKE_STATIC_RANGE && params != null && params[0] == "Ljava/lang/String;" && composer in params
    }
    val hostComposer = (pages[host] as RegisterRangeInstruction).startRegister + call(pages, host)!!.params().indexOf(composer)
    pager.addInstructions(
        host + 1,
        "invoke-static/range {v$hostComposer .. v$hostComposer}, $PILLS->savedStrip(Ljava/lang/Object;)V",
    )
    val tabReg = (pages[tab] as OneRegisterInstruction).registerA
    pager.addInstructions(tab + 1, "invoke-static/range {v$tabReg .. v$tabReg}, $PILLS->savedTab(Ljava/lang/Object;)V")
}
