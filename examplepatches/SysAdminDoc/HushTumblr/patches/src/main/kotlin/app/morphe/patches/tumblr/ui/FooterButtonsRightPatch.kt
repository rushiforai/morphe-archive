/*
 * Copyright 2026 HushTumblr contributors
 * https://github.com/SysAdminDoc/HushTumblr
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.tumblr.ui

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.tumblr.lookup.appClassesWithString
import app.morphe.patches.tumblr.lookup.fieldRef
import app.morphe.patches.tumblr.lookup.instructionList
import app.morphe.patches.tumblr.lookup.isStatic
import app.morphe.patches.tumblr.lookup.methodRef
import app.morphe.patches.tumblr.lookup.mutableOf
import app.morphe.patches.tumblr.lookup.only
import app.morphe.patches.tumblr.lookup.requireExtensionHook
import app.morphe.patches.tumblr.lookup.requireShape
import app.morphe.patches.tumblr.misc.extension.EXTENSION_PACKAGE
import app.morphe.patches.tumblr.misc.extension.enableCapability
import app.morphe.patches.tumblr.misc.extension.enableStatus
import app.morphe.patches.tumblr.misc.extension.freeLocalsAt
import app.morphe.patches.tumblr.misc.extension.requireStatusMethod
import app.morphe.patches.tumblr.misc.extension.tumblrExtensionPatch
import app.morphe.patches.tumblr.misc.settings.settingsPatch
import app.morphe.util.isJumpTarget
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

private const val PATCH = "Footer buttons on the right"
private const val FOOTER_BUTTONS = "$EXTENSION_PACKAGE/ui/FooterButtons;"

internal const val FOOTER_ARRANGE_HOOK = "$FOOTER_BUTTONS->arrangement(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;"
internal const val FOOTER_WIDTH_HOOK = "$FOOTER_BUTTONS->width(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;"

/** What Compose's `Arrangement.Start` and `Arrangement.End` answer from `toString`. Compose keeps both. */
internal const val ARRANGEMENT_START = "Arrangement#Start"
internal const val ARRANGEMENT_END = "Arrangement#End"

/** The footer's row: the Compose function whose note names the split notes count footer. */
internal const val FOOTER_ROW_CONTROL = "PostFooterSplitNotesCountContent"

/** How many of the footer's buttons get a share of the row: reply, reblog and like. */
private const val WEIGHTED_BUTTONS = 3

/**
 * Tumblr's post footer is one Compose `Row` started with `Arrangement.Start`, in which reply, reblog
 * and like each get `Modifier.weight(1f)` (Compose's synthetic `weight$default`), so they spread
 * across the row, and save and share follow at their own size. This hands the arrangement to
 * [FOOTER_ARRANGE_HOOK] with `Arrangement.End` beside it, and each weighted modifier to
 * [FOOTER_WIDTH_HOOK] with the plain modifier it was made from. While the switch is on the row is
 * packed against its right edge with every button at its own width. The rule is in `FooterButtons`.
 */
@Suppress("unused")
val footerButtonsRightPatch = bytecodePatch(
    name = PATCH,
    description = "Groups the reply, reblog and like buttons together at the right of the footer under posts, the way" +
        " older Tumblr versions did, instead of spreading them across it. Starts off. Turn it on in Tumblr settings >" +
        " HushTumblr > Posts.",
    default = true,
) {
    category("Posts")
    dependsOn(settingsPatch, tumblrExtensionPatch)
    compatibleWith(*AppCompatibilities.tumblr())

    execute {
        requireStatusMethod("footerButtonsRight")
        requireStatusMethod("footerLayout")
        // Found and checked before the edit, so a refusal leaves the APK as it was.
        val plan = resolveFooterLayout()
        // Bottom up, so each index still points where it was found.
        plan.widths.sortedByDescending { it.at }.forEach { width ->
            plan.footer.addInstructions(
                width.at,
                """
                    move-object/from16 v${width.scratch}, v${width.plain}
                    invoke-static { v${width.result}, v${width.scratch} }, $FOOTER_WIDTH_HOOK
                    move-result-object v${width.result}
                    check-cast v${width.result}, ${plan.modifier}
                """,
            )
        }
        plan.footer.addInstructions(
            plan.arrangeAt,
            """
                invoke-virtual { v${plan.holder} }, ${plan.endGetter}
                move-result-object v${plan.scratch}
                invoke-static { v${plan.start}, v${plan.scratch} }, $FOOTER_ARRANGE_HOOK
                move-result-object v${plan.start}
                check-cast v${plan.start}, ${plan.arrangement}
            """,
        )
        enableCapability("footerLayout")
        enableStatus("footerButtonsRight")
    }
}

/**
 * One weighted button's modifier: right at [at] it has been made into [result], from the plain
 * modifier still in [plain], and [scratch] is free to carry [plain] down to a register the hook can
 * name.
 */
internal class FooterWidth(val at: Int, val result: Int, val plain: Int, val scratch: Int)

/**
 * Where the hooks go in [footer]. At [arrangeAt] the row's `Arrangement.Start`, of type
 * [arrangement], is in [start], with the arrangement holder still in [holder]; [endGetter] reads
 * `Arrangement.End` from it into the free [scratch]. [widths] are the three weighted modifiers, of
 * type [modifier].
 */
internal class FooterLayoutPlan(
    val footer: MutableMethod,
    val arrangeAt: Int, val start: Int, val holder: Int, val scratch: Int,
    val endGetter: String, val arrangement: String,
    val widths: List<FooterWidth>, val modifier: String,
)

/**
 * Tumblr 47.7.0.108: the footer is `blg.d`, whose note is [FOOTER_ROW_CONTROL]. At index 254 it asks
 * the arrangement holder `ks0` (Compose's `Arrangement`, its instance in `ks0.a`) for `j()`, Start,
 * and hands it to the row (`sxi.b`); `f()` beside it answers End, both `ks0$e`. The three
 * `vxi.b(RowScope, Modifier, F, Z, I, Object)` calls at 314, 329 and 376 are `weight$default` for
 * reply (`ji4.c`), reblog (`n2i.k`) and like (`tjc.f`), each on the plain modifier in v22, each kept
 * in a low register. Found by reading 47.7.0.108 (2026-12-28).
 */
internal fun BytecodePatchContext.resolveFooterLayout(): FooterLayoutPlan {
    requireExtensionHook(PATCH, FOOTER_ARRANGE_HOOK)
    requireExtensionHook(PATCH, FOOTER_WIDTH_HOOK)
    val startType = appClassesWithString(ARRANGEMENT_START).only(PATCH, "Compose's Arrangement.Start").type
    val endType = appClassesWithString(ARRANGEMENT_END).only(PATCH, "Compose's Arrangement.End").type
    // Read from the method as other patches have left it, since Dark background hooks it too.
    val footer = mutableOf(resolveFooterControl(PATCH, FOOTER_ROW_CONTROL))
    requireShape(PATCH, footer.parameterTypes.size >= 2, "the footer takes no modifier")
    val modifier = footer.parameterTypes[1].toString()
    val body = footer.instructionList()

    // The arrangement: one call of a getter answering Start, from a holder that also answers End.
    val starts = body.indices.filter { at ->
        val ref = body[at].methodRef()
        body[at].opcode == Opcode.INVOKE_VIRTUAL && ref != null && ref.parameterTypes.isEmpty() &&
            classDefByOrNull(ref.definingClass)?.let { arrangementMade(it, ref.name, ref.returnType) } == startType
    }
    val call = starts.only(PATCH, "the footer's Arrangement.Start")
    val startRef = body[call].methodRef()!!
    val holderClass = classDefBy(startRef.definingClass)
    val end = holderClass.methods.filter { method ->
        !method.isStatic() && method.parameterTypes.isEmpty() && method.returnType == startRef.returnType &&
            arrangementMade(holderClass, method.name, method.returnType) == endType
    }.only(PATCH, "the Arrangement.End getter beside Start")
    val moved = body.getOrNull(call + 1)
    requireShape(PATCH, moved?.opcode == Opcode.MOVE_RESULT_OBJECT, "the footer doesn't keep its arrangement")
    val start = (moved as OneRegisterInstruction).registerA
    val holder = (body[call] as FiveRegisterInstruction).registerC
    val arrangeAt = call + 2
    requireShape(PATCH, start != holder && maxOf(start, holder) <= 15 && !footer.isJumpTarget(arrangeAt),
        "the footer's arrangement can't take the hook")
    val scratch = footer.freeLocalsAt(PATCH, arrangeAt, 1, reads = listOf(start, holder)).single()

    // The widths: weight$default, static (scope, modifier, F, Z, I, Object) -> modifier, on a range.
    val shape = listOf(modifier, "F", "Z", "I", "Ljava/lang/Object;")
    val weights = body.indices.filter { at ->
        val ref = body[at].methodRef()
        body[at].opcode == Opcode.INVOKE_STATIC_RANGE && ref != null && ref.returnType == modifier &&
            ref.parameterTypes.size == 6 && ref.parameterTypes.drop(1).map(CharSequence::toString) == shape
    }
    requireShape(PATCH, weights.size == WEIGHTED_BUTTONS,
        "the footer gives ${weights.size} buttons a share of the row instead of $WEIGHTED_BUTTONS")
    val widths = weights.map { at ->
        val kept = body.getOrNull(at + 1)
        requireShape(PATCH, kept?.opcode == Opcode.MOVE_RESULT_OBJECT, "a button's share of the row isn't kept")
        val result = (kept as OneRegisterInstruction).registerA
        val plain = (body[at] as RegisterRangeInstruction).startRegister + 1
        val after = at + 2
        requireShape(PATCH, result <= 15 && result != plain && !footer.isJumpTarget(after),
            "a button's share of the row can't take the hook")
        FooterWidth(after, result, plain, footer.freeLocalsAt(PATCH, after, 1, reads = listOf(result, plain)).single())
    }
    return FooterLayoutPlan(
        footer, arrangeAt, start, holder, scratch,
        "${holderClass.type}->${end.name}()${end.returnType}", startRef.returnType, widths, modifier,
    )
}

/**
 * The class [holder]'s getter [name] answers an instance of: the getter reads one static field and
 * returns it, and the holder's static initializer puts a new instance of that class there. Null for
 * any other getter.
 */
private fun arrangementMade(holder: ClassDef, name: String, returnType: String): String? {
    val getter = holder.methods.singleOrNull { it.name == name && it.parameterTypes.isEmpty() && it.returnType == returnType }
        ?: return null
    val steps = getter.instructionList()
    if (steps.size != 2 || steps[0].opcode != Opcode.SGET_OBJECT || steps[1].opcode != Opcode.RETURN_OBJECT) return null
    val field = steps[0].fieldRef() ?: return null
    val init: Method = holder.methods.singleOrNull { it.name == "<clinit>" } ?: return null
    val made = mutableMapOf<Int, String>()
    var answer: String? = null
    init.instructionList().forEach { step ->
        when (step.opcode) {
            Opcode.NEW_INSTANCE ->
                made[(step as OneRegisterInstruction).registerA] = ((step as ReferenceInstruction).reference as TypeReference).type
            Opcode.SPUT_OBJECT -> if (step.fieldRef() == field) answer = made[(step as OneRegisterInstruction).registerA]
            else -> {}
        }
    }
    return answer
}
