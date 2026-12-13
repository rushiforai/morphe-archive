package app.hushmessenger.patches.controls

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.*
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

internal const val EPHEMERAL_VIEWER = "Lcom/facebook/messaging/media/ephemeralmedia/viewer/EphemeralMediaViewerFragment;"
internal const val QUICKSNAP_VIEWER = "Lcom/facebook/messaging/quicksnap/consumption/viewer/MsgrQuicksnapViewerFragment;"
/** "Generate AI stickers" in Messenger 590's string pack (0x7f14055c in 589). Each release renumbers it. */
internal const val GENERATE_AI_LABEL = 0x7f14054c
/**
 * "Generate" in 590's string pack on 348023523, 348023594 and 348023597 (0x7f141c8c in 589): the same cell when an
 * account gets more than one sticker maker.
 * Its tap opens a menu of custom, AI and music stickers, so it fronts the AI maker too.
 */
internal const val GENERATE_MENU_LABEL = 0x7f141cad
/** "Generate" in 590's 348023504 string pack, three resources past the other builds' (589's armv7 pack was two past). */
internal const val GENERATE_MENU_LABEL_504 = 0x7f141cb0
/**
 * The viewer's onCreateDialog override, A1Z in 590 (589 named it A1O, 588 A1N on arm64 and A1L on armv7, 587 A1L,
 * 586 A1K). Older releases used other names for this body, so the name is what keeps their viewers out.
 */
internal const val EPHEMERAL_DIALOG = "A1Z"
internal val EPHEMERAL_DIALOGS = setOf(EPHEMERAL_DIALOG)
/** The Quicksnap viewer's onCreateView frame in 590 and 589 (588's arm64 builds had 39, its armv7 ones 40). */
internal const val QUICKSNAP_REGISTERS = 40
internal val QUICKSNAP_FRAMES = setOf(QUICKSNAP_REGISTERS)
private const val WINDOW = "Landroid/view/Window;"
private const val SET_FLAGS = "$WINDOW->setFlags(II)V"
private const val ADD_FLAGS = "$WINDOW->addFlags(I)V"
private const val CLEAR_FLAGS = "$WINDOW->clearFlags(I)V"
private const val SECURE = 0x2000
/** What 588's secure-window helper takes: the window, the account and yes to flag it, no to clear the flag. */
internal val QUICKSNAP_SECURE_PARAMS = listOf(WINDOW, FB_USER_SESSION, "Z")

/** The (Window)V instance helper protected chats' photo and media viewers lock their window through (5rb.A00 in 588). */
internal fun Method.isProtectedViewerWindow() = returnType == "V" && !AccessFlags.STATIC.isSet(accessFlags) &&
    parameterTypes.map { it.toString() } == listOf(WINDOW)

/**
 * Hands the helper's window to Settings, which offers the view-once Save button and answers whether to skip the lock.
 * The encrypted view-once viewer (MediaViewFragment) only locks through here, so a plain switch left it without Save.
 */
internal fun MutableMethod.injectProtectedViewerWindow() {
    validateScratch()
    addInstructionsWithLabels(0, """
        invoke-static {p1}, $SETTINGS->protectedViewerWindow(${WINDOW})Z
        move-result v0
        if-eqz v0, :stock_behavior
        return-void
    """.trimIndent(), ExternalLabel("stock_behavior", getInstruction(0)))
}

internal fun screenshotViewerHooks() = setOf(
    "$EPHEMERAL_VIEWER->$EPHEMERAL_DIALOG(Landroid/os/Bundle;)Landroid/app/Dialog;",
    "$EPHEMERAL_VIEWER->onResume()V",
    "$QUICKSNAP_VIEWER->onCreateView(Landroid/view/LayoutInflater;Landroid/view/ViewGroup;Landroid/os/Bundle;)Landroid/view/View;",
)

private fun Instruction.mediaArgs(): List<Int> = when (this) {
    is FiveRegisterInstruction -> listOf(registerC, registerD, registerE, registerF, registerG).take(registerCount)
    is RegisterRangeInstruction -> (startRegister until startRegister + registerCount).toList()
    else -> emptyList()
}
private fun Instruction.mediaRef() = (this as? ReferenceInstruction)?.reference.toString()
private fun Instruction.mediaRegister() = (this as? OneRegisterInstruction)?.registerA
private fun Instruction.writes(register: Int) = opcode.setsRegister() &&
    (mediaRegister() == register || ("WIDE" in opcode.toString() && mediaRegister()?.plus(1) == register))
private fun Method.mediaCode() = implementation?.instructions?.toList().orEmpty()
private fun mediaFailure(method: Method): Nothing = throw PatchException("Messenger controls: native media contract changed in ${method.hookId()}")

/**
 * 588's Quicksnap viewer no longer flags its window itself: onCreateView hands its dialog's window to a helper with yes,
 * and the helper adds the flag for yes and clears it for no. The helper's id when the viewer has no window flag call of
 * its own and makes that one call, on the window `Dialog.getWindow()` gave it (590: a static helper given the viewer)
 * and a yes every path sets, or null. A missing dialog's tail hands it a null window instead, which the helper checks
 * before anything else.
 */
internal fun Method.quicksnapSecureHelper(): String? {
    val code = mediaCode()
    if (code.any { it.mediaRef() in setOf(SET_FLAGS, ADD_FLAGS, CLEAR_FLAGS) }) return null
    val calls = code.indices.filter { i ->
        val ref = (code[i] as? ReferenceInstruction)?.reference as? MethodReference
        ref != null && ref.returnType == "V" && ref.parameterTypes.map { it.toString() } == QUICKSNAP_SECURE_PARAMS
    }
    val call = calls.singleOrNull() ?: return null
    val args = code[call].mediaArgs()
    if (code[call].opcode != Opcode.INVOKE_VIRTUAL || args.size != 4) return null
    val flow = runCatching { ReadFlow(this) }.getOrNull() ?: return null
    val windows = runCatching { flow.definitionsAt(call, args[1]) }.getOrNull() ?: return null
    val yeses = runCatching { flow.definitionsAt(call, args[3]) }.getOrNull() ?: return null
    fun dialogWindow(at: Int) = at >= 1 && code[at].opcode == Opcode.MOVE_RESULT_OBJECT &&
        code[at - 1].mediaRef() == "Landroid/app/Dialog;->getWindow()$WINDOW"
    // The viewer itself: this, read where the call is or through the one copy the body made of it (590 copies it to v5).
    val viewer = parameterRegister(0)
    fun holdsViewer(at: Int, register: Int): Boolean {
        val defs = runCatching { flow.definitionsAt(at, register) }.getOrNull() ?: return false
        if (register == viewer) return defs == setOf(-1)
        val copy = defs.singleOrNull()?.takeIf { it >= 0 } ?: return false
        return code[copy].opcode in setOf(Opcode.MOVE_OBJECT, Opcode.MOVE_OBJECT_FROM16, Opcode.MOVE_OBJECT_16) &&
            (code[copy] as TwoRegisterInstruction).registerB == viewer && runCatching { flow.definitionsAt(copy, viewer) }.getOrNull() == setOf(-1)
    }
    // 590 asks a static helper for it instead (QHC.A0C: the fragment's dialog's window, or null without a dialog).
    fun helperWindow(at: Int) = at >= 1 && code[at].opcode == Opcode.MOVE_RESULT_OBJECT && code[at - 1].opcode == Opcode.INVOKE_STATIC &&
        ((code[at - 1] as? ReferenceInstruction)?.reference as? MethodReference)?.let { it.returnType == WINDOW && it.parameterTypes.size == 1 } == true &&
        code[at - 1].mediaArgs().singleOrNull()?.let { holdsViewer(at - 1, it) } == true
    fun noWindow(at: Int) = at >= 0 && code[at].opcode == Opcode.CONST_4 && (code[at] as NarrowLiteralInstruction).narrowLiteral == 0
    if (windows.none { dialogWindow(it) || helperWindow(it) } || windows.any { !dialogWindow(it) && !helperWindow(it) && !noWindow(it) }) return null
    if (yeses.isEmpty() || yeses.any { it < 0 || code[it].opcode != Opcode.CONST_4 || (code[it] as NarrowLiteralInstruction).narrowLiteral != 1 }) return null
    return code[call].mediaRef()
}

/** The helper [quicksnapSecureHelper] names, with its window flag site checked. */
internal fun resolveQuicksnapSecureHelper(classes: Iterable<ClassDef>, id: String): Method {
    val helper = classes.firstOrNull { it.type == id.substringBefore("->") }?.methods?.singleOrNull { it.hookId() == id }
        ?: throw PatchException("Messenger controls: native media contract changed in $id")
    helper.screenshotViewerSites()
    return helper
}

/**
 * Exact native window operations, with their actual constants and null-checked receivers. No try block may cover a
 * guarded prefix: the Ephemeral viewer's bodies have none, and the Quicksnap viewer's all start past its site.
 */
internal fun Method.screenshotViewerSites(): List<Int> {
    val code = mediaCode()
    if (AccessFlags.STATIC.isSet(accessFlags) || implementation == null) mediaFailure(this)
    val tries = implementation!!.tryBlocks
    fun coveredThrough(last: Int) = code.take(last + 1).sumOf { it.codeUnits }.let { end -> tries.any { it.startCodeAddress < end } }
    fun op(at: Int, opcode: Opcode) = code.getOrNull(at)?.opcode == opcode
    fun reg(at: Int) = code.getOrNull(at)?.mediaRegister()
    fun call(at: Int, reference: String, args: List<Int>) = op(at, Opcode.INVOKE_VIRTUAL) &&
        code[at].mediaRef() == reference && code[at].mediaArgs() == args
    fun literal(at: Int, register: Int) = op(at, Opcode.CONST_16) && reg(at) == register &&
        (code[at] as? NarrowLiteralInstruction)?.narrowLiteral == SECURE
    fun result(at: Int, type: String, register: Int) = op(at, Opcode.MOVE_RESULT_OBJECT) && reg(at) == register &&
        code.getOrNull(at - 1)?.opcode?.toString()?.startsWith("INVOKE") == true &&
        ((code[at - 1] as? ReferenceInstruction)?.reference as? MethodReference)?.returnType == type
    fun nullCheck(at: Int, register: Int, target: Int) = op(at, Opcode.IF_EQZ) && reg(at) == register && code.branchTarget(at) == target
    fun window(at: Int, owner: String, source: Int, result: Int, target: Int) =
        call(at, "$owner->getWindow()$WINDOW", listOf(source)) && op(at + 1, Opcode.MOVE_RESULT_OBJECT) &&
            reg(at + 1) == result && nullCheck(at + 2, result, target)
    val sites: List<Int>
    val allowedJumps: Set<Int>
    var jumpSources = emptySet<Int>()
    var clears = emptyList<Int>()
    val valid = when {
        definingClass != EPHEMERAL_VIEWER && definingClass != QUICKSNAP_VIEWER && returnType == "V" &&
            parameterTypes.map { it.toString() } == QUICKSNAP_SECURE_PARAMS -> {
            // 588's secure-window helper: the flag constant, then yes adds it and no clears it, each followed by the return.
            //     const/16 vK, 0x2000
            //     if-eqz pYes, :clear
            //     invoke-virtual {pWindow, vK}, Window->addFlags(I)V
            //     return-void
            //     :clear
            //     invoke-virtual {pWindow, vK}, Window->clearFlags(I)V
            //     return-void
            val window = parameterRegister(1)
            val site = code.indices.singleOrNull { code[it].mediaRef() == ADD_FLAGS } ?: mediaFailure(this)
            val flag = reg(site - 2) ?: mediaFailure(this)
            sites = listOf(site); allowedJumps = emptySet(); clears = listOf(site + 2)
            tries.isEmpty() && site >= 2 && literal(site - 2, flag) && nullCheck(site - 1, parameterRegister(3), site + 2) &&
                call(site, ADD_FLAGS, listOf(window, flag)) && op(site + 1, Opcode.RETURN_VOID) &&
                call(site + 2, CLEAR_FLAGS, listOf(window, flag)) && op(site + 3, Opcode.RETURN_VOID) && code.size == site + 4 &&
                code.none { it.writes(window) }
        }
        definingClass == EPHEMERAL_VIEWER && name in EPHEMERAL_DIALOGS &&
            parameterTypes.map { it.toString() } == listOf("Landroid/os/Bundle;") && returnType == "Landroid/app/Dialog;" -> {
            sites = listOf(9); allowedJumps = emptySet()
            tries.isEmpty() && implementation!!.registerCount == 5 && code.size == 15 && result(4, "Landroid/app/Dialog;", 2) && window(5, "Landroid/app/Dialog;", 2, 1, 10) &&
                literal(8, 0) && call(9, SET_FLAGS, listOf(1, 0, 0))
        }
        definingClass == EPHEMERAL_VIEWER && name == "onResume" && parameterTypes.isEmpty() && returnType == "V" -> {
            // 590 casts the activity holder once more than 589 did, so each piece sits one later (47 instructions, 589 had 46).
            sites = listOf(15, 22); allowedJumps = setOf(16); jumpSources = setOf(11, 14)
            tries.isEmpty() && implementation!!.registerCount == 5 && code.size == 47 && result(9, "Landroid/app/Activity;", 0) && literal(10, 1) &&
                nullCheck(11, 0, 16) && window(12, "Landroid/app/Activity;", 0, 0, 16) && call(15, SET_FLAGS, listOf(0, 1, 1)) &&
                op(16, Opcode.INVOKE_VIRTUAL) && code[16].mediaArgs() == listOf(4) &&
                ((code[16] as? ReferenceInstruction)?.reference as? MethodReference)?.returnType == "Landroid/app/Dialog;" &&
                op(17, Opcode.MOVE_RESULT_OBJECT) && reg(17) == 0 && nullCheck(18, 0, 23) &&
                window(19, "Landroid/app/Dialog;", 0, 0, 23) && call(22, SET_FLAGS, listOf(0, 1, 1)) &&
                (11..22).none { code[it].writes(1) }
        }
        definingClass == QUICKSNAP_VIEWER && name == "onCreateView" &&
            parameterTypes.map { it.toString() } == listOf("Landroid/view/LayoutInflater;", "Landroid/view/ViewGroup;", "Landroid/os/Bundle;") &&
            returnType == "Landroid/view/View;" -> {
            // Builds move the flag between 29 and 32 with their setup code, so the one window flag call is the site.
            val site = code.indices.singleOrNull { code[it].mediaRef() == ADD_FLAGS } ?: mediaFailure(this)
            sites = listOf(site)
            // 587 checks the session between loading the window and checking it, and sends a missing dialog to a tail that
            // nulls the window and jumps back to that session check. Nothing between may write the window or leave.
            val tail = code.branchTarget(site - 8)
            val hoisted = site >= 9 && tail > site && result(site - 9, "Landroid/app/Dialog;", 0) && nullCheck(site - 8, 0, tail) &&
                call(site - 7, "Landroid/app/Dialog;->getWindow()$WINDOW", listOf(0)) && result(site - 6, WINDOW, 1) &&
                (site - 5..site - 3).none { code[it].writes(1) || code[it] is OffsetInstruction || code[it].opcode == Opcode.THROW || code[it].opcode.toString().startsWith("RETURN") } &&
                nullCheck(site - 2, 1, site + 1) && op(tail, Opcode.CONST_4) && reg(tail) == 1 &&
                (code[tail] as? NarrowLiteralInstruction)?.narrowLiteral == 0 &&
                code.getOrNull(tail + 1)?.opcode in setOf(Opcode.GOTO, Opcode.GOTO_16, Opcode.GOTO_32) && code.branchTarget(tail + 1) == site - 5
            allowedJumps = if (hoisted) setOf(site - 5) else emptySet()
            if (hoisted) jumpSources = setOf(tail + 1)
            site >= 6 && !coveredThrough(site) && implementation!!.registerCount in QUICKSNAP_FRAMES &&
                (hoisted || result(site - 6, "Landroid/app/Dialog;", 0) && nullCheck(site - 5, 0, site + 1) &&
                    window(site - 4, "Landroid/app/Dialog;", 0, 1, site + 1)) && literal(site - 1, 0) && call(site, ADD_FLAGS, listOf(1, 0))
        }
        else -> mediaFailure(this)
    }
    val setters = code.indices.filter { code[it].mediaRef() in setOf(SET_FLAGS, ADD_FLAGS, CLEAR_FLAGS) }
    // A branch/switch may not enter the guarded prefix halfway through a value definition.
    if (!valid || setters != sites + clears || jumpTargets().any { it in 1..sites.last() && it !in allowedJumps } ||
        (allowedJumps.isNotEmpty() && code.any { "SWITCH" in it.opcode.toString() || "PAYLOAD" in it.opcode.toString() }) ||
        (allowedJumps.isNotEmpty() && jumpTargets(branches = false).any { it in allowedJumps }) ||
        (allowedJumps.isNotEmpty() && code.indices.any { it !in jumpSources && code[it] is OffsetInstruction && code.branchTarget(it) in allowedJumps })) mediaFailure(this)
    return sites
}

internal fun MutableMethod.validateScreenshotViewer() {
    if (hookId() !in activeProfile.hooks.getValue("screenshot_viewers")) mediaFailure(this)
    screenshotViewerSites()
}

internal fun MutableMethod.injectScreenshotViewer() {
    validateScreenshotViewer()
    for (at in screenshotViewerSites()) {
        val old = getInstruction(at)
        // Whole references, so each sits in the patcher DEX as one string the catalog check can find.
        val setter = if (old.mediaRef() == SET_FLAGS) "$SETTINGS->setScreenshotFlags(${WINDOW}II)V" else "$SETTINGS->addScreenshotFlags(${WINDOW}I)V"
        replaceInstruction(at, "invoke-static {${old.mediaArgs().joinToString(", ") { "v$it" }}}, $setter")
    }
}

/**
 * The AI sticker cell as discovery found it: its class, the Litho base it extends, its render's scope and component
 * types, and the [AiCellShape] numbers it matched.
 */
internal data class AiCell(
    val type: String, val superclass: String, val scope: String, val component: String,
    val label: Int = GENERATE_AI_LABEL, val sources: Int = AI_CELL_SOURCES, val size: Int = AI_CELL_SIZE,
    val menu: Int = GENERATE_MENU_LABEL, val menuSources: Int = AI_MENU_SOURCES, val registers: Int = AI_CELL_REGISTERS,
) {
    val render = "$type->render($scope)$component"
}

/**
 * What tells the cell apart in each of 590's builds: the AI label it shows, how many renders offer that label,
 * how many instructions and registers its own render has, its Generate menu label and how many renders offer that.
 * Four renders offer the AI label and one the menu label. Every build names the cell and its types differently, so
 * discovery reads those off the class whose numbers match.
 */
internal data class AiCellShape(
    val label: Int, val sources: Int, val size: Int, val menu: Int, val menuSources: Int, val registers: Int = AI_CELL_REGISTERS,
)
internal val aiCellShapes = listOf(
    AiCellShape(GENERATE_AI_LABEL, AI_CELL_SOURCES, AI_CELL_SIZE, GENERATE_MENU_LABEL, AI_MENU_SOURCES),
    // 590's 348023504: its own Generate label, the same render.
    AiCellShape(GENERATE_AI_LABEL, AI_CELL_SOURCES, AI_CELL_SIZE, GENERATE_MENU_LABEL_504, AI_MENU_SOURCES),
)
/** 590's cell render: 124 instructions in 33 registers (589's had 107 in 24). */
internal const val AI_CELL_SIZE = 124
internal const val AI_CELL_REGISTERS = 33
/**
 * The cell constructor's parameters, the label resource last (590 added a float and an Integer; 589 took 11). Its body
 * is the two null checks, the super call, the label store fourth among the field stores, and the return.
 */
internal const val AI_CELL_PARAMETERS = 13
/** The cell's label resource field: A01 in 590, where A00 is a new float (589 kept the label in A00). */
internal const val AI_CELL_LABEL_FIELD = "A01"
internal const val AI_CELL_SOURCES = 4
internal const val AI_MENU_SOURCES = 1

/** The cells the last discovery found, which the cell and grid switches check their method against. */
internal var aiStickerCells: List<AiCell> = emptyList()

/**
 * This is a single icon/click prefix cell, not the result grid. [AI_CELL_LABEL_FIELD] is its label resource. The cell is
 * the one class of its name whose constructor stores its last argument as that label, whose render overrides the abstract render of the
 * Litho base it extends, and whose labels and render size match one of [aiCellShapes].
 */
internal fun discoverAiCells(classes: Iterable<ClassDef>): List<Pair<AiCell, Method>> {
    val all = classes.toList()
    val byType = all.groupBy { it.type }
    val renders = all.flatMap { it.methods }.filter { it.name == "render" }
    val found = mutableListOf<Pair<AiCell, Method>>()
    for (cls in all) {
        if (cls.fields.count { it.name == AI_CELL_LABEL_FIELD && it.type == "I" && !AccessFlags.STATIC.isSet(it.accessFlags) } != 1) continue
        val ctor = cls.methods.singleOrNull { it.name == "<init>" && it.parameterTypes.size == AI_CELL_PARAMETERS &&
            it.parameterTypes.first().toString() == FB_USER_SESSION && it.parameterTypes.last().toString() == "I" &&
            it.parameterTypes.slice(8..9).map { p -> p.toString() } == List(2) { "Lkotlin/jvm/functions/Function0;" } } ?: continue
        val body = ctor.mediaCode()
        val store = body.getOrNull(5) as? TwoRegisterInstruction
        val label = "${cls.type}->$AI_CELL_LABEL_FIELD:I"
        val last = AI_CELL_PARAMETERS
        if (AccessFlags.STATIC.isSet(ctor.accessFlags) || ctor.implementation?.registerCount != last + 1 || body.size != AI_CELL_PARAMETERS + 4 ||
            body[5].opcode != Opcode.IPUT || store?.registerA != last || store.registerB != 0 || body[5].mediaRef() != label ||
            body.count { it.mediaRef() == label } != 1 || body.take(5).any { it.writes(0) || it.writes(last) } ||
            body.any { it is OffsetInstruction } || ctor.implementation!!.tryBlocks.isNotEmpty()) continue
        if (byType.getValue(cls.type).size != 1) continue
        val render = cls.methods.singleOrNull { it.name == "render" } ?: continue
        val scope = render.parameterTypes.singleOrNull()?.toString() ?: continue
        val base = cls.superclass?.let { byType[it] }?.singleOrNull() ?: continue
        if (!AccessFlags.ABSTRACT.isSet(base.accessFlags) || base.superclass != render.returnType || base.methods.none {
                it.name == "render" && AccessFlags.ABSTRACT.isSet(it.accessFlags) && it.returnType == render.returnType &&
                    it.parameterTypes.map { p -> p.toString() } == listOf(scope) }) continue
        if (AccessFlags.STATIC.isSet(render.accessFlags) || render.implementation == null ||
            render.implementation!!.tryBlocks.size != 4) continue
        // Each label constant that reaches the constructor's label argument, in a straight run.
        val labels = mutableListOf<Int>()
        val straight = mutableListOf<Int>()
        for (source in renders) {
            val code = source.mediaCode()
            for (at in code.indices) {
                if (code[at].opcode !in setOf(Opcode.INVOKE_DIRECT, Opcode.INVOKE_DIRECT_RANGE) || code[at].mediaRef() != ctor.hookId()) continue
                val arg = code[at].mediaArgs().lastOrNull() ?: continue
                val literal = (at - 1 downTo maxOf(0, at - 24)).firstOrNull { code[it].writes(arg) } ?: continue
                val value = (code[literal] as? NarrowLiteralInstruction)?.narrowLiteral ?: continue
                if ((literal + 1 until at).any { code[it] is OffsetInstruction }) continue
                labels += value
                if (source.jumpTargets().none { it in literal + 1..at }) straight += value
            }
        }
        val size = render.mediaCode().size
        val registers = render.implementation!!.registerCount
        // The music sticker branch jumps into the menu cell's constructor call, so the menu label counts either way.
        val shape = aiCellShapes.firstOrNull { shape ->
            shape.size == size && shape.registers == registers && straight.count { it == shape.label } == shape.sources &&
                labels.count { it == shape.menu } == shape.menuSources
        } ?: continue
        found += AiCell(cls.type, base.type, scope, render.returnType, shape.label, shape.sources, shape.size, shape.menu,
            shape.menuSources, shape.registers) to render
    }
    return found
}

internal fun findAiStickerCells(classes: Iterable<ClassDef>): List<Method> {
    val found = discoverAiCells(classes)
    aiStickerCells = found.map { it.first }
    return found.map { it.second }
}

internal fun MutableMethod.validateAiStickerCell(): AiCell {
    val cell = aiStickerCells.singleOrNull { it.render == hookId() }
    if (cell == null || hookId() !in activeProfile.hooks.getValue("ai_sticker_cell") ||
        AccessFlags.STATIC.isSet(accessFlags) || implementation?.registerCount != cell.registers || mediaCode().size != cell.size ||
        implementation!!.tryBlocks.size != 4) mediaFailure(this)
    return cell
}

internal fun MutableMethod.injectAiStickerCell() {
    val cell = validateAiStickerCell()
    addInstructionsWithLabels(0, """
        move-object/from16 v0, p0
        iget v0, v0, $definingClass->$AI_CELL_LABEL_FIELD:I
        const v1, 0x${cell.label.toString(16)}
        if-eq v0, v1, :ai_cell
        const v1, 0x${cell.menu.toString(16)}
        if-ne v0, v1, :stock_behavior
        :ai_cell
        const-string v0, "ai_stickers"
        invoke-static {v0}, $SETTINGS->enabled(Ljava/lang/String;)Z
        move-result v0
        if-eqz v0, :stock_behavior
        const/4 v0, 0x0
        return-object v0
    """.trimIndent(), ExternalLabel("stock_behavior", getInstruction(0)))
}

private val GOTOS = setOf(Opcode.GOTO, Opcode.GOTO_16, Opcode.GOTO_32)
private val EXITS = setOf(Opcode.RETURN_VOID, Opcode.RETURN, Opcode.RETURN_WIDE, Opcode.RETURN_OBJECT, Opcode.THROW)
private const val HAS_NEXT = "Ljava/util/Iterator;->hasNext()Z"
private const val NEXT = "Ljava/util/Iterator;->next()Ljava/lang/Object;"

/**
 * The Suggested sticker grid around [AiCell]. Its render loops over the grid items and sends each through an instance-of
 * chain; the Generate menu item's branch builds the cell, and so does the Generate AI item's where a build still lists it
 * (584 did; 586 doesn't). [sites] are where those branch bodies start, [skip] is the loop head every item goes
 * back to and [flag] is the register the chain's instance-of results land in.
 */
internal data class AiGrid(val sites: List<Int>, val skip: Int, val flag: Int)

/** Whether the label constant at [at] reaches [cell]'s constructor as its label, following plain gotos only. */
private fun List<Instruction>.feedsAiCell(at: Int, cell: AiCell): Boolean {
    val register = this[at].mediaRegister() ?: return false
    var i = at + 1
    repeat(48) {
        val instruction = getOrNull(i) ?: return false
        if (instruction.opcode in GOTOS) { i = branchTarget(i).takeIf { it >= 0 } ?: return false; return@repeat }
        val ref = (instruction as? ReferenceInstruction)?.reference as? MethodReference
        if (instruction.opcode in setOf(Opcode.INVOKE_DIRECT, Opcode.INVOKE_DIRECT_RANGE) && ref?.definingClass == cell.type && ref.name == "<init>")
            return ref.parameterTypes.size == AI_CELL_PARAMETERS && ref.parameterTypes.last().toString() == "I" && instruction.mediaArgs().lastOrNull() == register
        if (instruction is OffsetInstruction || instruction.writes(register) || instruction.opcode in EXITS) return false
        i++
    }
    return false
}

internal fun Method.aiStickerGrid(cell: AiCell): AiGrid? {
    if (name != "render" || AccessFlags.STATIC.isSet(accessFlags)) return null
    val code = mediaCode()
    fun labelled(at: Int) = code[at].opcode == Opcode.CONST && (code[at] as NarrowLiteralInstruction).narrowLiteral in setOf(cell.menu, cell.label)
    val labels = code.indices.filter(::labelled)
    if (labels.isEmpty() || code.none { it.mediaRef() == HAS_NEXT }) return null
    fun op(at: Int, vararg opcodes: Opcode) = code.getOrNull(at)?.opcode in opcodes
    fun reg(at: Int) = code.getOrNull(at)?.mediaRegister()
    val found = mutableListOf<AiGrid>()
    for (head in code.indices) {
        if (!op(head, Opcode.INVOKE_INTERFACE, Opcode.INVOKE_INTERFACE_RANGE) || code[head].mediaRef() != HAS_NEXT) continue
        val iterator = code[head].mediaArgs().singleOrNull() ?: continue
        val more = reg(head + 1)
        val item = reg(head + 4)
        if (!op(head + 1, Opcode.MOVE_RESULT) || !op(head + 2, Opcode.IF_EQZ) || reg(head + 2) != more ||
            !op(head + 3, Opcode.INVOKE_INTERFACE, Opcode.INVOKE_INTERFACE_RANGE) || code[head + 3].mediaRef() != NEXT ||
            code[head + 3].mediaArgs() != listOf(iterator) || !op(head + 4, Opcode.MOVE_RESULT_OBJECT) ||
            !op(head + 5, Opcode.CHECK_CAST) || reg(head + 5) != item) continue
        // Every item goes back to the head through a plain goto.
        val backs = code.indices.filter { code[it] is OffsetInstruction && code.branchTarget(it) == head }
        if (backs.isEmpty() || backs.any { code[it].opcode !in GOTOS }) continue
        var link = head + 6
        var flag: Int? = null
        val menus = mutableListOf<Int>()
        val ais = mutableListOf<Int>()
        val bodies = mutableListOf<IntRange>()
        while (op(link, Opcode.INSTANCE_OF)) {
            val test = code[link] as TwoRegisterInstruction
            if (test.registerB != item || (flag != null && test.registerA != flag)) break
            flag = test.registerA
            val end = code.branchTarget(link + 1)
            if (!op(link + 1, Opcode.IF_EQZ) || reg(link + 1) != flag || end <= link + 2) break
            val body = link + 2 until end
            for (at in body.filter(::labelled)) {
                if (!code.feedsAiCell(at, cell)) continue
                if ((code[at] as NarrowLiteralInstruction).narrowLiteral == cell.menu) menus += link + 2 else ais += link + 2
                bodies += body
            }
            link = end
        }
        val sites = (menus + ais).sorted()
        // One menu branch and at most one AI branch, each entered only from its own instance-of test, and no label outside them.
        if (flag == null || flag > 15 || menus.size != 1 || ais.size > 1 || menus == ais ||
            flag in setOf(item, iterator) || sites.any { it in jumpTargets() } ||
            labels.any { at -> bodies.none { at in it } }) continue
        found += AiGrid(sites, head, flag)
    }
    return found.singleOrNull()
}

/**
 * The Suggested grid renders that skip the Generate items, found by the loop around the cell rather than by name. The
 * grid runs its own cell discovery, so it doesn't depend on the cell finder having run first.
 */
internal fun findAiStickerGrids(classes: Iterable<ClassDef>): List<Method> {
    val cells = discoverAiCells(classes).map { it.first }
    aiStickerCells = cells
    return classes.flatMap { it.methods }.filter { method -> cells.any { method.aiStickerGrid(it) != null } }
}

internal fun MutableMethod.validateAiStickerGrid(): AiGrid {
    if (hookId() !in activeProfile.hooks.getValue("ai_sticker_grid")) mediaFailure(this)
    return aiStickerCells.mapNotNull { aiStickerGrid(it) }.singleOrNull() ?: mediaFailure(this)
}

/**
 * Skips a Generate item before the grid gets it, so the stickers after it move up instead of leaving its slot blank.
 * The flag register is the branch's own instance-of result: zero on the way out (a zero merges with whatever the other
 * items leave there), and back to the one it held on the way in.
 */
internal fun MutableMethod.injectAiStickerGrid() {
    val grid = validateAiStickerGrid()
    val skip = getInstruction(grid.skip)
    val flag = "v${grid.flag}"
    for (at in grid.sites.sortedDescending()) addInstructionsWithLabels(at, """
        const-string $flag, "ai_stickers"
        invoke-static {$flag}, $SETTINGS->enabled(Ljava/lang/String;)Z
        move-result $flag
        if-eqz $flag, :stock_behavior
        const/4 $flag, 0x0
        goto/16 :skip_item
        :stock_behavior
        const/4 $flag, 0x1
    """.trimIndent(), ExternalLabel("skip_item", skip))
}
