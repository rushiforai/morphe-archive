package me.toidicakhia.patches.t2s

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.removeInstruction
import app.morphe.patcher.patch.*
import app.morphe.patcher.util.matchSingle
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableField
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableField
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction10x
import me.toidicakhia.patches.shared.Constants.T2S_COMPATIBILITY

private const val T2S_RULE_SEARCH_HELPER =
    "Lme/toidicakhia/extension/t2s/T2sRuleSearch;"
private const val RULE_LIST_LAMBDA = "Ll/rw5;"
private const val RULE_SCREEN_CLASS = "Ll/uv5;"
private const val RULE_EMPTY_LAMBDA = "Ll/jw5;"
private const val RULE_UI_HELPERS = "Ll/ta;"
private const val QUERY_STATE_FIELD = "t2sQueryState"

private const val SEARCH_HINT_RES = 0x7f110013 // R.string.abc_search_hint

private fun MutableClass.addPublicInstanceField(name: String, type: String) {
    if (fields.any { it.name == name }) return
    val field = MutableField(
        ImmutableField(
            this.type,
            name,
            type,
            AccessFlags.PUBLIC.value,
            null,
            emptySet(),
            emptySet(),
        ),
    )
    fields.add(field)
    if (instanceFields.none { it.name == name }) {
        instanceFields.add(field)
    }
}

private fun MutableClass.addSyntheticStaticMethod(
    name: String,
    parameterTypes: List<String>,
    returnType: String,
    registerCount: Int,
    body: String,
): MutableMethod {
    val method = MutableMethod(
        ImmutableMethod(
            type,
            name,
            parameterTypes.map { ImmutableMethodParameter(it, emptySet(), null) },
            returnType,
            AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
            emptySet(),
            emptySet(),
            ImmutableMethodImplementation(
                registerCount,
                listOf(ImmutableInstruction10x(Opcode.NOP)),
                emptyList(),
                emptyList(),
            ),
        ),
    )
    method.addInstructions(0, body.trimIndent())
    method.removeInstruction(method.implementation!!.instructions.lastIndex)
    if (methods.none { it.name == name && it.parameterTypes.map { p -> p.toString() } == parameterTypes }) {
        methods.add(method)
    }
    return method
}

private fun MutableMethod.requireInstructionIndex(
    description: String,
    predicate: (index: Int, instruction: ReferenceInstruction) -> Boolean,
): Int {
    val instructions = implementation?.instructions?.toList()
        ?: throw PatchException("$definingClass->$name has no implementation.")
    val index = instructions.indices.firstOrNull { index ->
        val instruction = instructions[index] as? ReferenceInstruction ?: return@firstOrNull false
        predicate(index, instruction)
    } ?: throw PatchException("Could not find $description in $definingClass->$name.")
    return index
}

private fun insertRuleSearchUi() {
    val helperClass = mutableClassDefBy(RULE_UI_HELPERS)

    // Observes the shared query LiveData as Compose state. Called from uv5.f()
    // next to the existing rule-list state observation.
    helperClass.addSyntheticStaticMethod(
        name = "t2sObserveQuery",
        parameterTypes = listOf("Ll/fn0;"),
        returnType = "Ll/dj3;",
        registerCount = 2,
        body = """
            invoke-static {}, $T2S_RULE_SEARCH_HELPER->getQueryLiveData()Ljava/lang/Object;
            move-result-object v0
            check-cast v0, Ll/y33;
            invoke-static {v0, p0}, Ll/j0;->l(Ll/y33;Ll/fn0;)Ll/dj3;
            move-result-object v0
            return-object v0
        """,
    )

    // Shared composable search box rendered in the Custom rules header row.
    helperClass.addSyntheticStaticMethod(
        name = "t2sSearchField",
        parameterTypes = listOf("Ll/h95;", "Ll/jg3;", "Ll/fn0;"),
        returnType = "V",
        registerCount = 29,
        body = """
            move-object/from16 v1, p0
            invoke-interface {v1}, Ll/h95;->getValue()Ljava/lang/Object;
            move-result-object v2
            check-cast v2, Ljava/lang/String;
            invoke-static {}, $T2S_RULE_SEARCH_HELPER->newQueryOnValueChange()Ljava/lang/Object;
            move-result-object v3
            check-cast v3, Ll/q52;
            move-object/from16 v4, p1
            const/4 v5, 0x0
            const/4 v6, 0x0
            const/4 v7, 0x0
            const/4 v8, 0x0
            const v1, $SEARCH_HINT_RES
            invoke-static {v1}, $T2S_RULE_SEARCH_HELPER->newTextLambda(I)Ljava/lang/Object;
            move-result-object v9
            check-cast v9, Ll/e62;
            const/4 v10, 0x0
            const/4 v11, 0x0
            const/4 v12, 0x0
            const/4 v13, 0x0
            const/4 v14, 0x0
            const/4 v15, 0x0
            const/4 v16, 0x1
            const/4 v17, 0x0
            const/4 v18, 0x0
            const/4 v19, 0x0
            const/4 v20, 0x0
            move-object/from16 v21, p2
            const/high16 v22, 0xd80000
            const/16 v23, 0x6000
            const v24, 0x7bf38
            invoke-static/range {v2 .. v24}, Ll/tu3;->a(Ljava/lang/String;Ll/q52;Ll/jg3;ZZLl/jz5;Ll/e62;Ll/e62;Ll/e62;Ll/e62;ZLl/hn6;Ll/uu2;Ll/tu2;ZILl/ni3;Ll/ty4;Ll/np5;Ll/fn0;III)V
            return-void
        """,
    )

    // Search box rendered inside the "Custom rules" header row, between the
    // section title and the 3-dot overflow menu. Called from uv5.e() with its
    // RowScope and composer. Takes the remaining row weight so the box is long
    // horizontally, with a 40dp minimum height and no floating label so the
    // placeholder stays vertically centered and is never clipped.
    helperClass.addSyntheticStaticMethod(
        name = "t2sHeaderSearch",
        parameterTypes = listOf("Ll/xo4;", "Ll/fn0;"),
        returnType = "V",
        registerCount = 6,
        body = """
            invoke-static {p1}, Ll/ta;->t2sObserveQuery(Ll/fn0;)Ll/dj3;
            move-result-object v0
            sget-object v1, Ll/jg3${'$'}a;->D:Ll/jg3${'$'}a;
            const/high16 v2, 0x3f800000
            const/4 v3, 0x1
            invoke-interface {p0, v1, v2, v3}, Ll/xo4;->b(Ll/jg3;FZ)Ll/jg3;
            move-result-object v1
            const/4 v2, 0x0
            const/high16 v3, 0x42200000
            const/4 v4, 0x1
            invoke-static {v1, v2, v3, v4}, Ll/b25;->e(Ll/jg3;FFI)Ll/jg3;
            move-result-object v1
            invoke-static {v0, v1, p1}, Ll/ta;->t2sSearchField(Ll/h95;Ll/jg3;Ll/fn0;)V
            return-void
        """.trimIndent(),
    )
}

private fun patchRuleScreen() {
    // uv5.f(): observe the query state and hand it to the list content lambda.
    val contentMethod = T2sRuleScreenContentFingerprint.matchSingle().method
    val rw5Init = contentMethod.requireInstructionIndex("rw5 construction") { _, instruction ->
        val ref = instruction.reference as? MethodReference
        ref != null && ref.definingClass == RULE_LIST_LAMBDA && ref.name == "<init>" &&
            ref.parameterTypes == listOf("Ljava/util/List;", "Ll/jg3;", "Ll/uv5;", "I", "Ll/dj3;")
    }
    contentMethod.addInstructions(
        rw5Init + 1,
        """
            invoke-static {v15}, Ll/ta;->t2sObserveQuery(Ll/fn0;)Ll/dj3;
            move-result-object v18
            iput-object v18, v17, $RULE_LIST_LAMBDA->$QUERY_STATE_FIELD:Ll/h95;
        """.trimIndent(),
    )

    val rw5 = mutableClassDefBy(RULE_LIST_LAMBDA)
    rw5.addPublicInstanceField(QUERY_STATE_FIELD, "Ll/h95;")
    val rw5ListMethod = T2sRuleListFingerprint.matchSingle().method

    // rw5.M(): filter the pre-made rule list before building its LazyColumn entries.
    val premadeListLoad = rw5ListMethod.requireInstructionIndex("pre-made list load") { _, instruction ->
        val ref = instruction.reference as? FieldReference
        ref != null && ref.definingClass == RULE_LIST_LAMBDA && ref.name == "E"
    }
    rw5ListMethod.addInstructions(
        premadeListLoad + 1,
        """
            iget-object v7, p0, $RULE_LIST_LAMBDA->$QUERY_STATE_FIELD:Ll/h95;
            invoke-interface {v7}, Ll/h95;->getValue()Ljava/lang/Object;
            move-result-object v7
            check-cast v7, Ljava/lang/String;
            invoke-static {v0, v7}, $T2S_RULE_SEARCH_HELPER->filterPremade(Ljava/util/List;Ljava/lang/String;)Ljava/util/List;
            move-result-object v0
        """.trimIndent(),
    )

    // rw5.M(): filter custom rules in both the empty check and the item branch.
    val customListLoads = (rw5ListMethod.implementation?.instructions.orEmpty()).toList().mapIndexedNotNull { index, instruction ->
        val ref = (instruction as? ReferenceInstruction)?.reference as? FieldReference
        if (ref?.definingClass == RULE_LIST_LAMBDA && ref.name == "I") index else null
    }
    if (customListLoads.size < 2) {
        throw PatchException("Expected at least two custom-list loads in Ll/rw5;->M, found ${customListLoads.size}.")
    }
    // The first two loads feed the empty check and the item lambda; the last
    // one stays untouched for the custom row lambda, which filters its list
    // reference directly in patchCustomRowDivider().
    for (loadIndex in customListLoads.take(2).reversed()) {
        val checkCastIndex = (loadIndex until rw5ListMethod.implementation!!.instructions.count()).firstOrNull { index ->
            rw5ListMethod.implementation!!.instructions.elementAt(index).opcode == Opcode.CHECK_CAST &&
                (rw5ListMethod.implementation!!.instructions.elementAt(index) as? ReferenceInstruction)?.reference?.toString() == "Ljava/util/List;"
        } ?: throw PatchException("Could not find custom-list check-cast in Ll/rw5;->M.")
        rw5ListMethod.addInstructions(
            checkCastIndex + 1,
            """
                iget-object v8, p0, $RULE_LIST_LAMBDA->$QUERY_STATE_FIELD:Ll/h95;
                invoke-interface {v8}, Ll/h95;->getValue()Ljava/lang/Object;
                move-result-object v8
                check-cast v8, Ljava/lang/String;
                invoke-static {v3, v8}, $T2S_RULE_SEARCH_HELPER->filterCustom(Ljava/util/List;Ljava/lang/String;)Ljava/util/List;
                move-result-object v3
            """.trimIndent(),
        )
    }

    // rw5.M(): pass the query state to the empty-state lambda.
    val jw5Init = rw5ListMethod.requireInstructionIndex("empty-state lambda construction") { _, instruction ->
        val ref = instruction.reference as? MethodReference
        ref != null && ref.definingClass == RULE_EMPTY_LAMBDA && ref.name == "<init>"
    }
    rw5ListMethod.addInstructions(
        jw5Init + 1,
        """
            iget-object v4, p0, $RULE_LIST_LAMBDA->$QUERY_STATE_FIELD:Ll/h95;
            iput-object v4, v3, $RULE_EMPTY_LAMBDA->$QUERY_STATE_FIELD:Ll/h95;
        """.trimIndent(),
    )
    mutableClassDefBy(RULE_EMPTY_LAMBDA).addPublicInstanceField(QUERY_STATE_FIELD, "Ll/h95;")

    // uv5.e(): render the search field inside the "Custom rules" header row,
    // right before the 3-dot overflow menu button. The title keeps its
    // weight(1f); the search field takes the other weighted slot.
    val headerTrailingMethod = T2sRuleCustomHeaderTrailingFingerprint.matchSingle().method
    val headerImplementation = headerTrailingMethod.implementation
        ?: throw PatchException("$RULE_SCREEN_CLASS->e has no implementation.")
    val overflowMenuCall = headerTrailingMethod.requireInstructionIndex("overflow menu button") { _, instruction ->
        val ref = instruction.reference as? MethodReference
        ref != null && ref.definingClass == "Ll/th2;" && ref.name == "a"
    }
    val headerParametersStart = headerImplementation.registerCount - 4
    val headerRowScope = headerParametersStart + 1
    val headerComposer = headerParametersStart + 2
    headerTrailingMethod.addInstructions(
        overflowMenuCall,
        "invoke-static {v$headerRowScope, v$headerComposer}, Ll/ta;->t2sHeaderSearch(Ll/xo4;Ll/fn0;)V",
    )
}

private fun patchCustomRowDivider() {
    // qw5.S(): the last-row divider calculation reads the custom rule list size
    // twice per visible row. Filter the list before each d9.m(List) call so the
    // scroll hot path stays free of proxy and reflection overhead.
    val method = T2sCustomRowLambdaFingerprint.matchSingle().method
    val instructions = method.implementation?.instructions?.toList()
        ?: throw PatchException("Ll/qw5;->S has no implementation.")
    val inserts = mutableListOf<Pair<Int, Int>>()
    for (index in instructions.indices) {
        val ref = (instructions[index] as? ReferenceInstruction)?.reference as? MethodReference
        if (ref?.definingClass == "Ll/d9;" && ref.name == "m" &&
            ref.parameterTypes == listOf("Ljava/util/List;")
        ) {
            val previous = instructions.getOrNull(index - 1)
            if (previous == null || previous.opcode != Opcode.CHECK_CAST) {
                throw PatchException("Expected check-cast before Ll/d9;->m in Ll/qw5;->S.")
            }
            inserts += index to (previous as OneRegisterInstruction).registerA
        }
    }
    if (inserts.isEmpty()) {
        throw PatchException("Could not find divider size reads in Ll/qw5;->S.")
    }
    for ((index, register) in inserts.reversed()) {
        method.addInstructions(
            index,
            """
                invoke-static {v$register}, $T2S_RULE_SEARCH_HELPER->filterCurrent(Ljava/util/List;)Ljava/util/List;
                move-result-object v$register
            """.trimIndent(),
        )
    }
}

@Suppress("unused")
val t2sSearchRulesPatch = patch(
    name = "Search rules",
    description = "Adds a search box to the Speaking text process screen to filter pre-made and custom rules by title, " +
        "match text or replacement. The search box spans the Custom rules header row, between the section title " +
        "and the 3-dot menu, as a slim single-line bar without a floating label.",
    default = true,
) {
    compatibleWith(T2S_COMPATIBILITY)
    extendWith("extensions/extension.mpe")

    execute {
        // Set up the shared query LiveData before the Compose screen is created.
        val createMethod = T2sTextProcessSettingsCreateFingerprint.matchSingle().method
        createMethod.addInstructions(
            1,
            "invoke-static {p0}, $T2S_RULE_SEARCH_HELPER->onActivityCreate(Landroid/app/Activity;)V",
        )

        insertRuleSearchUi()
        patchRuleScreen()
        patchCustomRowDivider()
    }
}
