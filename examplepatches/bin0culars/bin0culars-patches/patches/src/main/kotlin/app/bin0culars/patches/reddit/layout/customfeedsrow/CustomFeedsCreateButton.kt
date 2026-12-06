package app.bin0culars.patches.reddit.layout.customfeedsrow

import app.bin0culars.patches.reddit.layout.fullscreenreply.RedditButtonFingerprint
import app.bin0culars.patches.reddit.layout.fullscreenreply.fail
import app.bin0culars.patches.reddit.layout.fullscreenreply.findButtonStyleFieldByName
import app.bin0culars.patches.reddit.layout.fullscreenreply.findDrawIconRef
import app.bin0culars.patches.reddit.layout.fullscreenreply.findEmptyModifierField
import app.bin0culars.patches.reddit.layout.glassnav.orThrow
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

private const val CUSTOM_FEED_MINE_PREFIX = "Lcom/reddit/screen/customfeed/mine/"
private const val CREATE_SCREEN_TYPE = "Lcom/reddit/screen/customfeed/create/compose/CreateCustomFeedScreen;"
private const val CONTEXT_TYPE = "Landroid/content/Context;"
private const val BASE_SCREEN_TYPE = "Lcom/reddit/screen/BaseScreen;"

internal fun hookCreateButton() {
    val headerMethod = DrawerHeaderComposableFingerprint.method
    val instructions = headerMethod.instructions

    val drawIconRef = findDrawIconRef(instructions)
    val drawIconParams = drawIconRef.parameterTypes.map { it.toString() }
    val iconType = drawIconParams[0]
    val modifierType = drawIconParams[2]
    val composerType = drawIconParams[5]

    val emptyModifierField = findEmptyModifierField(instructions, modifierType)
    val buttonRef = RedditButtonFingerprint.method
    val plainStyleField = findButtonStyleFieldByName("Plain")
    val navigatorRef = resolveNavigatorRef()

    fillDrawIconBridge(drawIconRef, iconType, modifierType, composerType)
    fillEmptyModifierBridge(emptyModifierField)
    fillDrawButtonBridge(buttonRef, emptyModifierField, plainStyleField)
    fillOpenCreateScreenBridge(navigatorRef)

    injectHeaderHook(headerMethod, instructions, drawIconRef)
}

private fun injectHeaderHook(
    method: MutableMethod,
    instructions: List<Instruction>,
    drawIconRef: MethodReference,
) {
    val drawIconSmali = drawIconRef.toSmali()
    val drawIconIdx = instructions.indexOfFirst { instr ->
        instr.invokeRefOrNull(Opcode.INVOKE_STATIC_RANGE, Opcode.INVOKE_STATIC_RANGE)?.toSmali() == drawIconSmali
    }
    if (drawIconIdx == -1) {
        fail("Could not find drawIcon call in ${method.name}")
    }
    val vC = (instructions[drawIconIdx] as RegisterRangeInstruction).startRegister + 6
    val injectIdx = (0 until drawIconIdx).lastOrNull { instructions[it].opcode == Opcode.NEW_INSTANCE }
        .orThrow("Could not find NEW_INSTANCE before drawIcon call in ${method.name}")

    val scratch = instructions.subList(injectIdx + 1, drawIconIdx)
        .filter { it.opcode == Opcode.CONST_16 }
        .take(2)
        .map { (it as OneRegisterInstruction).registerA }
    if (scratch.size < 2) {
        fail("Could not find two CONST_16 scratch registers in ${method.name}")
    }
    val (vA, vB) = scratch
    val regs = listOf(vC, vA, vB)
    if (regs.any { it < 0 || it >= 16 } || regs.toSet().size != 3) {
        fail("Invalid header hook registers in ${method.name}: $regs")
    }

    val startGroup = instructions.firstNotNullOfOrNull { instr ->
        instr.invokeRefOrNull(Opcode.INVOKE_VIRTUAL, Opcode.INVOKE_VIRTUAL)
            ?.takeIf { it.returnType == "V" && it.parameterTypes.map { p -> p.toString() } == listOf("I") }
    }.orThrow("Could not find Compose startGroup in ${method.name}")

    val endGroup = instructions.firstNotNullOfOrNull { instr ->
        instr.invokeRefOrNull(Opcode.INVOKE_VIRTUAL, Opcode.INVOKE_VIRTUAL)
            ?.takeIf {
                it.definingClass == startGroup.definingClass &&
                    it.returnType == "V" &&
                    it.parameterTypes.map { p -> p.toString() } == listOf("Z")
            }
    }.orThrow("Could not find Compose endGroup in ${method.name}")

    method.addInstructions(
        injectIdx,
        """
            const v$vB, 0x62696e30
            invoke-virtual { v$vC, v$vB }, ${startGroup.toSmali()}
            move-object/from16 v$vA, p0
            invoke-static { v$vA, v$vC }, $EXTENSION_CLASS->drawCreateButton(Ljava/lang/String;Ljava/lang/Object;)V
            const/4 v$vB, 0x0
            invoke-virtual { v$vC, v$vB }, ${endGroup.toSmali()}
        """.trimIndent(),
    )
}

private fun resolveNavigatorRef(): MethodReference {
    val matches = mutableListOf<MethodReference>()
    classDefForEach { classDef ->
        if (!classDef.type.startsWith(CUSTOM_FEED_MINE_PREFIX)) return@classDefForEach
        classDef.methods.mapNotNullTo(matches) { method -> findNavigatorCall(method) }
    }
    val distinct = matches.distinctBy { it.toSmali() }
    if (distinct.size != 1) {
        fail("Expected 1 distinct CreateCustomFeedScreen navigator ref, found ${distinct.size}")
    }
    return distinct.first()
}

private fun findNavigatorCall(method: Method): MethodReference? {
    val instrs = method.implementation?.instructions?.toList() ?: return null
    val newIdx = instrs.indexOfFirst { instr ->
        instr.opcode == Opcode.NEW_INSTANCE &&
            ((instr as? ReferenceInstruction)?.reference as? TypeReference)?.type == CREATE_SCREEN_TYPE
    }
    return newIdx.takeIf { it != -1 }?.let { idx ->
        instrs.drop(idx + 1).firstNotNullOfOrNull { instr ->
            instr.invokeRefOrNull(Opcode.INVOKE_STATIC, Opcode.INVOKE_STATIC_RANGE)?.takeIf { ref ->
                val params = ref.parameterTypes.map { it.toString() }
                ref.returnType == "V" &&
                    params.size == 3 &&
                    params[0] == CONTEXT_TYPE &&
                    params[1] == BASE_SCREEN_TYPE &&
                    params[2].startsWith("L")
            }
        }
    }
}

private fun fillDrawIconBridge(
    drawIconRef: MethodReference,
    iconType: String,
    modifierType: String,
    composerType: String,
) {
    // 0x18 defaults the colour and tint params so the icon inherits the button's content colour.
    fillBridge(
        "drawIcon",
        locals = 9,
        smali = """
            check-cast p0, $iconType
            check-cast p2, $modifierType
            check-cast p5, $composerType
            move-object v0, p0
            move-object v1, p1
            move-object v2, p2
            move-wide v3, p3
            const/4 v5, 0x0
            move-object v6, p5
            const/4 v7, 0x0
            const/16 v8, 0x18
            invoke-static/range { v0 .. v8 }, ${drawIconRef.toSmali()}
            return-void
        """,
    )
}

private fun fillEmptyModifierBridge(emptyModifierField: FieldReference) {
    fillBridge(
        "emptyModifier",
        locals = 1,
        smali = """
            sget-object v0, ${emptyModifierField.toSmali()}
            return-object v0
        """,
    )
}

private fun fillDrawButtonBridge(
    buttonRef: MethodReference,
    emptyModifierField: FieldReference,
    plainStyleField: FieldReference,
) {
    val params = buttonRef.parameterTypes.map { it.toString() }
    fillBridge(
        "drawButton",
        locals = 17,
        smali = """
            check-cast p0, Lkotlin/jvm/functions/Function0;
            check-cast p1, Lkotlin/jvm/functions/Function2;
            check-cast p2, ${params[13]}
            move-object/from16 v0, p0
            sget-object v1, ${emptyModifierField.toSmali()}
            const/4 v2, 0x0
            move-object/from16 v3, p1
            const/4 v4, 0x0
            const/4 v5, 0x0
            const/4 v6, 0x0
            const/4 v7, 0x0
            const/4 v8, 0x0
            sget-object v9, ${plainStyleField.toSmali()}
            sget-object v10, Lcom/reddit/ui/compose/ds/ButtonSize;->XSmall:Lcom/reddit/ui/compose/ds/ButtonSize;
            const/4 v11, 0x0
            const/4 v12, 0x0
            move-object/from16 v13, p2
            const/4 v14, 0x0
            const/4 v15, 0x0
            const/16 v16, 0x19f0
            invoke-static/range { v0 .. v16 }, ${buttonRef.toSmali()}
            return-void
        """,
    )
}

private fun fillOpenCreateScreenBridge(navigatorRef: MethodReference) {
    fillBridge(
        "openCreateScreen",
        locals = 2,
        smali = """
            new-instance v0, $CREATE_SCREEN_TYPE
            invoke-direct { v0 }, $CREATE_SCREEN_TYPE-><init>()V
            const/4 v1, 0x0
            invoke-static { p0, v0, v1 }, ${navigatorRef.toSmali()}
            return-void
        """,
    )
}
