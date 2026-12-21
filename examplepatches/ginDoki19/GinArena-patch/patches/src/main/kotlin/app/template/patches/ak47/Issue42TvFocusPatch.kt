package app.template.patches.ak47

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.template.patches.shared.Constants.COMPATIBILITY_AK47
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

/**
 * AK47 Sports 1.7 (versionCode 8) - improve Android TV playback controls.
 *
 * Port of the cricfy/playfy Issue #42 recipe: on Android TV, when the controls open,
 * prefer the seekbar over play/pause for initial focus. Seeking depends on the stream.
 *
 * Anchors, read off THIS app's disassembly:
 *
 *   1. androidx/media3/ui/PlayerView;->h(Z)V  - show(boolean): the native focus sequence
 *      `iget m4/p;->o:View` -> `if-eqz` -> `requestFocus` (the play/pause button) is
 *      replaced with the helper call.
 *   2. m4/p.<init>(Context, AttributeSet)V     - the controller constructor proves both
 *      lookups: `exo_play_pause` (0x7f0a0131) is stored into focus field `o`, and
 *      `exo_progress` (0x7f0a0135) is the timebar stored into field `E` (m4/q0, a
 *      DefaultTimeBar subclass - built programmatically over the placeholder when the
 *      layout has none, but always findable by the exo_progress id).
 *   3. The helper walks the button's ancestry to the PlayerView (id `player_view` =
 *      0x7f0a02fd), accepts either PlayerActivity or TvActivity as the host, checks TV
 *      mode (uiMode or leanback), then focuses the timebar when it is shown, enabled and
 *      focusable. Any failed guard falls through to the original requestFocus.
 *
 * The cricfy-only "keep progress" half of Issue42 hooks a selected-chip focus callback
 * that exists only in that build; playfy never had it either, and AK47 doesn't - so this
 * port is the PreferProgress half alone, same as playfy's row.
 */
private fun method(i: com.android.tools.smali.dexlib2.iface.instruction.Instruction) =
    (i as? ReferenceInstruction)?.reference as? MethodReference
private fun field(i: com.android.tools.smali.dexlib2.iface.instruction.Instruction) =
    (i as? ReferenceInstruction)?.reference as? FieldReference
private fun a(i: com.android.tools.smali.dexlib2.iface.instruction.Instruction) =
    (i as? OneRegisterInstruction)?.registerA
private fun hex(i: Int) = "0x" + i.toUInt().toString(16)

/** `PlayerView.h(Z)V` - show(boolean). */
private val ak47Show = Fingerprint(
    definingClass = "Landroidx/media3/ui/PlayerView;",
    name = "h",
    returnType = "V",
    parameters = listOf("Z"),
)

/** `m4/p.<init>(Context, AttributeSet)V` - the player controller. */
private val ak47Ctor = Fingerprint(
    definingClass = "Lm4/p;",
    name = "<init>",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;", "Landroid/util/AttributeSet;"),
)

private const val AK47_CONTROLLER = "Lm4/p;"
private const val AK47_FOCUS_FIELD = "o"
private const val AK47_FOCUS_TYPE = "Landroid/view/View;"
private const val AK47_PROGRESS_FIELD = "E"
private const val AK47_COMBINED_ID = 0x7f0a0131 // exo_play_pause
private const val AK47_PROGRESS_ID = 0x7f0a0135 // exo_progress
private const val AK47_PLAYER_ID = 0x7f0a02fd // player_view

/**
 * Structural proof inside the controller constructor: the R id is loaded from the R$id
 * class (`sget Lm4/e0;-><name>:I` - AK47 keeps resource names), findViewById consumes
 * that register, and the result lands in the named field. Ids here are names, not
 * literals, so the check walks sget -> findViewById -> [check-cast] -> iput.
 */
private fun BytecodePatchContext.verifyLookup(
    ctor: Fingerprint,
    idName: String,
    fieldName: String,
    fieldType: String,
    castTo: String? = null,
) {
    val xs = ctor.originalMethod.implementation?.instructions?.toList()
        ?: error("Missing controller constructor")
    fun sgetAt(i: Int): String? {
        val r = (xs[i] as? ReferenceInstruction)?.reference ?: return null
        if (xs[i].opcode != Opcode.SGET) return null
        val parts = r.toString().split("->")
        return if (parts.size == 2 && parts[0] == "Lm4/e0;" && parts[1] == "$idName:I") parts[1] else null
    }
    val hits = xs.indices.filter { i ->
        if (sgetAt(i) == null) return@filter false
        val idReg = a(xs[i])
        val inv = xs.getOrNull(i + 1)
        val r = method(inv ?: return@filter false)
        // `invoke-virtual {root, idReg}, View.findViewById(I)` - the id travels in D.
        val find = inv?.opcode == Opcode.INVOKE_VIRTUAL && r?.name == "findViewById" &&
            r.definingClass == "Landroid/view/View;" &&
            r.parameterTypes.map { it.toString() } == listOf("I") &&
            (inv as? FiveRegisterInstruction)?.let { it.registerCount == 2 && it.registerD == idReg } == true
        val mr = xs.getOrNull(i + 2)
        val valueReg = if (find && mr?.opcode == Opcode.MOVE_RESULT_OBJECT) a(mr) else null
        valueReg != null &&
            (i + 3 until minOf(i + 12, xs.size)).any { j ->
                val f = field(xs[j])
                val castOk = castTo == null || xs[j].opcode != Opcode.CHECK_CAST ||
                    (xs[j] as? ReferenceInstruction)?.reference?.toString() == castTo
                xs[j].opcode == Opcode.IPUT_OBJECT && castOk &&
                    f?.definingClass == AK47_CONTROLLER && f.name == fieldName &&
                    f.type == fieldType &&
                    (xs[j] as? OneRegisterInstruction)?.registerA == valueReg
            }
    }
    check(hits.isNotEmpty()) {
        "Controller constructor does not map $idName -> $AK47_CONTROLLER.$fieldName:$fieldType; " +
            "refusing to patch."
    }
}

/**
 * `ginIssue42PreferProgress(View)Z` - added to PlayerView. Walks the button's ancestry,
 * and on a TV host redirects focus to the timebar instead. Always falls through to the
 * original requestFocus on any failed guard.
 */
private fun MutableClass.addFocusHelper() {
    val name = "ginIssue42PreferProgress"
    check(methods.none { it.name == name }) { "Helper already exists" }
    val args = listOf("Landroid/view/View;")
        .map { ImmutableMethodParameter(it, emptySet(), null) }
    val helper = ImmutableMethod(type, name, args, "Z", 0x9, emptySet(), emptySet(), MutableMethodImplementation(8)).toMutable()
    // p0 is the original non-null button. Both native methods reuse their registers, so do
    // not assume the original PlayerView parameter survives. Walk the button's actual
    // ancestry, bounded to avoid unexpected cycles. AK47 accepts either PlayerActivity or
    // TvActivity as the host, because TV builds can run the player from either screen.
    helper.addInstructionsWithLabels(0, """
        move-object v3, p0
        const/16 v4, 0x10
        :parent_loop
        if-eqz v4, :native
        add-int/lit8 v4, v4, -0x1
        invoke-virtual {v3}, Landroid/view/View;->getParent()Landroid/view/ViewParent;
        move-result-object v3
        instance-of v0, v3, Landroid/view/View;
        if-eqz v0, :native
        check-cast v3, Landroid/view/View;
        instance-of v0, v3, Landroidx/media3/ui/PlayerView;
        if-eqz v0, :parent_loop
        invoke-virtual {v3}, Landroid/view/View;->getId()I
        move-result v0
        const v1, ${hex(AK47_PLAYER_ID)}
        if-ne v0, v1, :native
        invoke-virtual {v3}, Landroid/view/View;->hasFocus()Z
        move-result v0
        if-eqz v0, :native
        invoke-virtual {v3}, Landroid/view/View;->getContext()Landroid/content/Context;
        move-result-object v0
        instance-of v1, v0, Lapp/aksports/live/activities/PlayerActivity;
        if-nez v1, :ctx_ok
        instance-of v1, v0, Lapp/aksports/live/activities/TvActivity;
        if-eqz v1, :native
        :ctx_ok
        invoke-virtual {v0}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;
        move-result-object v1
        invoke-virtual {v1}, Landroid/content/res/Resources;->getConfiguration()Landroid/content/Configuration;
        move-result-object v1
        iget v1, v1, Landroid/content/Configuration;->uiMode:I
        and-int/lit8 v1, v1, 0xf
        const/4 v2, 0x4
        if-eq v1, v2, :tv
        invoke-virtual {v0}, Landroid/content/Context;->getPackageManager()Landroid/content/PackageManager;
        move-result-object v1
        const-string v2, "android.software.leanback"
        invoke-virtual {v1, v2}, Landroid/content/PackageManager;->hasSystemFeature(Ljava/lang/String;)Z
        move-result v1
        if-eqz v1, :native
        :tv
        const v1, ${hex(AK47_PROGRESS_ID)}
        invoke-virtual {v3, v1}, Landroid/view/View;->findViewById(I)Landroid/view/View;
        move-result-object v1
        if-eqz v1, :native
        invoke-virtual {v1}, Landroid/view/View;->isShown()Z
        move-result v2
        if-eqz v2, :native
        invoke-virtual {v1}, Landroid/view/View;->isEnabled()Z
        move-result v2
        if-eqz v2, :native
        invoke-virtual {v1}, Landroid/view/View;->isFocusable()Z
        move-result v2
        if-eqz v2, :native
        invoke-virtual {v1}, Landroid/view/View;->requestFocus()Z
        move-result v2
        if-eqz v2, :native
        return v2
        :native
        invoke-virtual {p0}, Landroid/view/View;->requestFocus()Z
        move-result v0
        return v0
    """.trimIndent())
    check(methods.add(helper)) { "Cannot add focus helper" }
}

private fun BytecodePatchContext.applyAk47Issue42() {
    check(
        packageMetadata.packageName == "app.aksports.live" &&
            packageMetadata.versionName == "1.7" && packageMetadata.versionCode == "8"
    ) { "Unsupported issue 42 target" }
    verifyLookup(ak47Ctor, "exo_play_pause", AK47_FOCUS_FIELD, AK47_FOCUS_TYPE)
    verifyLookup(ak47Ctor, "exo_progress", AK47_PROGRESS_FIELD, "Lm4/q0;", castTo = "Lm4/q0;")
    val m = ak47Show.method
    val xs = m.instructions.toList()
    // The helper call below is this patch's own output and stock has none, so finding it
    // means the work is already done. No-op rather than abort: re-running a bundle over
    // its own output is a normal workflow, not an error.
    if (xs.any { method(it)?.let { r -> r.definingClass == "Landroidx/media3/ui/PlayerView;" && r.name == "ginIssue42PreferProgress" } == true }) return
    val regs = m.implementation?.registerCount ?: error("Missing show registers")
    check(regs == 5) { "Unexpected show registers" }
    val sites = xs.indices.filter { i ->
        if (i < 2) false else {
            val f = field(xs[i - 2]); val invoke = xs[i] as? FiveRegisterInstruction; val r = method(xs[i])
            xs[i - 2].opcode == Opcode.IGET_OBJECT && f?.definingClass == AK47_CONTROLLER &&
                f.name == AK47_FOCUS_FIELD && f.type == AK47_FOCUS_TYPE &&
                xs[i - 1].opcode == Opcode.IF_EQZ && a(xs[i - 1]) == a(xs[i - 2]) &&
                xs[i].opcode == Opcode.INVOKE_VIRTUAL && invoke?.registerCount == 1 &&
                invoke.registerC == a(xs[i - 2]) &&
                r?.definingClass == "Landroid/view/View;" && r.name == "requestFocus" &&
                r.returnType == "Z" && r.parameterTypes.isEmpty()
        }
    }
    check(sites.size == 1) { "Unexpected native focus sequence; refusing to patch" }
    val at = sites.single()
    val button = (xs[at] as FiveRegisterInstruction).registerC
    check(button < 16 && (at + 1 < xs.size) && xs[at + 1].opcode != Opcode.MOVE_RESULT) {
        "Unexpected native focus result/registers"
    }
    val owner = mutableClassDefBy("Landroidx/media3/ui/PlayerView;")
    if (owner.methods.none { it.name == "ginIssue42PreferProgress" }) owner.addFocusHelper()
    m.replaceInstruction(at, "invoke-static {v$button}, Landroidx/media3/ui/PlayerView;->ginIssue42PreferProgress(Landroid/view/View;)Z")
}

@Suppress("unused")
val issue42TvFocusPatch = bytecodePatch(
    name = "Improve Android TV playback controls",
    description = "On Android TV, prefers the seekbar over play/pause when controls open. Seeking depends on the stream.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_AK47)
    dependsOn(hidePlaybackControlsPatch)
    execute { applyAk47Issue42() }
}
