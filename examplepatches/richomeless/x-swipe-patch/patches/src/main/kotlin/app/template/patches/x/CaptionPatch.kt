package app.template.patches.x

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

/**
 * Exact post time in the timeline header and the immersive video caption
 * (right-align RTL text and always show the date there). A gear option
 * switches the video surface at patch time; the timeline surface is
 * always on (see execute).
 *
 * Verified in X 12.53.0-prod.01 and 12.54.3-prod.01 (classes3.dex in both).
 * The author+caption column is com.x.video.tab.l5.j in 12.53 and
 * com.x.video.tab.z5.v in 12.54, with identical parameter shapes. It is the
 * only method in either dex set containing both the composer group key
 * -1040693757 and the rich-text $default mask 1877208, so those two
 * constants are the fingerprint; class and method names are never used.
 *
 * Why Arabic sits on the left when collapsed: there is no TextAlign or
 * LayoutDirection handling in this code at all. The collapsed caption calls
 * the rich-text composable with a null (defaulted) modifier, so the text
 * wraps to its content width inside a fillMaxWidth Box pinned to TopStart;
 * Arabic lines are RTL inside a left-pinned block. The expanded caption
 * passes Modifier.fillMaxWidth explicitly, so the full-width RTL paragraph
 * right-aligns. Giving the collapsed call the same fillMaxWidth modifier
 * (and clearing bit 3 of its $default mask, 1877208 -> 1877200) therefore
 * right-aligns Arabic while English stays left in an LTR locale, exactly
 * like the expanded state. The author row already has fillMaxWidth and is
 * untouched, matching the expanded look.
 *
 * The date is a sibling composable in the same class
 * (l5.g in 12.53, z5.q in 12.54; group key -922806991) that stock X only
 * composes in the expanded container, below the full text. Calling that
 * same composable in the collapsed branch, right after the caption Box
 * closes and still inside the Start-aligned column, shows the date in the
 * same place and style above the action bar without forcing the expanded
 * state (no scrim dimming, no height cap, no scrolling, tap still expands).
 * The post model holds the date in field `i` (kotlin.time.Instant) in both
 * versions.
 *
 * Inside that composable the string comes from one formatter call,
 * (Instant, Resources, clock, Boolean) -> String (utils/r2.e in 12.53,
 * utils/w2.e in 12.54, same registers in both), remembered per Instant and
 * drawn with the stock color and text style. Replacing that single call
 * with the extension's VideoExactTime.format(Instant) therefore changes
 * only the string, in collapsed and expanded alike, to the exact two-line
 * form: "6d 2h 48m ago" then "Dec 23, 1:47 PM" (relative on top, exact
 * date below). Like stock, the relative line is computed once per post
 * and does not tick while watching.
 *
 * The text itself is made slightly smaller in both states by passing an
 * explicit 13.sp fontSize to the stock Text call (its fontSize parameter
 * is defaulted, so the size otherwise comes from the theme's subtext1
 * style, 15.sp at phone widths around 400dp). Color, weight, family and
 * line height still come from that stock style; only the glyph size
 * shrinks. TextUnit packing, verified in both versions' ui-unit code:
 * low 32 bits are the float value bits, bit 32 set marks Sp, so
 * 13.sp = (1L shl 32) or 0x41500000. The $default mask bit for the
 * fontSize parameter (bit 4) is cleared so the value is honoured.
 *
 * Collapsed, only the relative line shows; expanded shows both lines. The
 * date composable is shared, so the collapsed call site sets
 * VideoExactTime's collapsed flag around its call (composition is
 * synchronous on the main thread, and the two call sites are different
 * composer groups, so each remembers its own string).
 *
 * Spacing, verified in both versions: the column is spacedBy(14.dp)
 * (qg.d / de.d), and the collapsed caption Box carries a bottom padding
 * of f = 14.dp (expanded passes f = 8.dp), so the injected date sat
 * 28.dp below the caption and flush against the action bar, making the
 * collapsed block taller than the expanded one. The patch therefore
 * zeroes that bottom padding in the collapsed branch (its register is a
 * copy of the f parameter in both versions, v27 in 12.54 and v8 in
 * 12.53, rewritten before any later use) and appends a zero-size Spacer
 * after the date, so spacedBy puts the same 14.dp below the date as
 * above it. Net: caption-to-date 14.dp, date-to-actions 14.dp plus the
 * stock parent gap, and the collapsed block ends up shorter than the
 * expanded one (one line instead of two).
 */
private const val CAPTION_GROUP_KEY = -1040693757
private const val CAPTION_DEFAULT_MASK = 1877208
private const val DATE_GROUP_KEY = -922806991
private const val COMPOSER_TYPE = "Landroidx/compose/runtime/Composer;"
private const val MODIFIER_TYPE = "Landroidx/compose/ui/Modifier;"
private const val INSTANT_TYPE = "Lkotlin/time/Instant;"
private const val EXACT_TIME_CLASS = "Lapp/template/extension/xswipe/VideoExactTime;"
// 13.sp as a packed TextUnit: Sp marker (1L shl 32) or float bits of 13f.
private const val DATE_FONT_SIZE_SP = 5390729216L
// Stock Text $default mask in the date composable, and the fontSize bit.
private const val TEXT_DEFAULT_MASK = 131066
private const val TEXT_FONT_SIZE_BIT = 16

@Suppress("unused")
val videoExactTimePatch = bytecodePatch(
    name = "Exact post time",
    description = "Post times show the exact age instead of one rounded unit: " +
        "5h 23m in the timeline header, and in the video viewer the exact time " +
        "is always shown under the caption (for example 6d 2h 48m ago, then Dec 23, 1:47 PM).",
    default = true
) {
    category("Interface")
    compatibleWith(COMPATIBILITY_X)

    // Brings in the shared extension code (VideoExactTime).
    dependsOn(xExtensionPatch)

    // Gear options, both on by default. Read at patch time: each surface's
    // hooks are simply not applied when its option is off, so no runtime
    // setting needs wiring into the extension. Delegated like the withheld
    // patch's options: the delegate reads null when the user never opened
    // the gear, despite the declared default, so null must mean on. Reading
    // the Option object's value directly and comparing to true silently
    // skipped both surfaces on device while the patch reported success.
    // Keys carry a V2 suffix because that first build could also persist an
    // explicit false for anyone who opened the gear while the value was
    // still null; fresh keys discard that saved false and start from the
    // declared default again.
    val enableInVideo by booleanOption(
        key = "enableInVideoV2",
        default = true,
        title = "Enable in video",
        description = "Show the exact time under the caption in the video viewer.",
    )

    execute {
        // Timeline: hook the short relative formatter itself
        // (utils/w2.j in 12.54, utils/r2.j in 12.53), not one call site.
        // The header-call-site version reported success on device yet the
        // header kept showing stock "3h" through dev.13, so the surface
        // that actually renders the header time is not (only) that call.
        // The formatter body is the single choke point every short
        // relative time goes through, header and quoted post included.
        // Fingerprint by shape + body: (Instant, Resources, clock) ->
        // String with exactly four getQuantityString calls (seconds,
        // minutes, hours, days) and a call to the 4-arg date formatter
        // for the >= 7 days branch. Its siblings with the same signature
        // have one (k) and two (l) quantity calls, so this is unique in
        // both versions. No gear option gates this: a saved option value
        // silently disabling the surface is exactly what burned dev.9-13.
        val formatterMatches = mutableListOf<Triple<String, String, List<String>>>()
        classDefForEach { classDef ->
            for (method in classDef.methods) {
                val parameters = method.parameterTypes.map { it.toString() }
                if (method.returnType.toString() != "Ljava/lang/String;" ||
                    parameters != listOf(
                        INSTANT_TYPE,
                        "Landroid/content/res/Resources;",
                        "Lcom/x/clock/c;"
                    )
                ) {
                    continue
                }
                val references = method.implementation?.instructions
                    ?.mapNotNull { instruction ->
                        (instruction as? ReferenceInstruction)?.reference
                            as? MethodReference
                    }.orEmpty()
                val quantityCalls = references.count { it.name == "getQuantityString" }
                val dateCalls = references.count { reference ->
                    reference.returnType.toString() == "Ljava/lang/String;" &&
                        reference.parameterTypes.map { it.toString() } == listOf(
                            INSTANT_TYPE,
                            "Landroid/content/res/Resources;",
                            "Lcom/x/clock/c;",
                            "Z"
                        )
                }
                if (quantityCalls == 4 && dateCalls == 1) {
                    formatterMatches += Triple(classDef.type, method.name, parameters)
                }
            }
        }
        check(formatterMatches.size == 1) {
            "Exact post time: expected one short formatter, found ${formatterMatches.size}"
        }
        val (formatterClass, formatterName, formatterParameters) =
            formatterMatches.single()
        val formatter = mutableClassDefBy(formatterClass).methods.single { method ->
            method.name == formatterName &&
                method.parameterTypes.map { it.toString() } == formatterParameters
        }
        // p0 is the Instant; p1 (Resources) is dead scratch once we return.
        formatter.addInstructions(
            0,
            """
                invoke-static { p0 }, $EXACT_TIME_CLASS->formatTimeline(Ljava/lang/Object;)Ljava/lang/String;
                move-result-object p1
                return-object p1
            """
        )

        if (enableInVideo == false) return@execute

        // The author+caption column, by its two unique constants.
        val matches = mutableListOf<Triple<String, String, List<String>>>()
        classDefForEach { classDef ->
            for (method in classDef.methods) {
                val literals = method.implementation?.instructions
                    ?.filterIsInstance<NarrowLiteralInstruction>()
                    ?.map { it.narrowLiteral }
                    .orEmpty()
                if (CAPTION_GROUP_KEY in literals && CAPTION_DEFAULT_MASK in literals) {
                    matches += Triple(
                        classDef.type,
                        method.name,
                        method.parameterTypes.map { it.toString() }
                    )
                }
            }
        }
        check(matches.size == 1) {
            "Exact post time: expected one caption column, found ${matches.size}"
        }
        val (captionClass, captionName, captionParameters) = matches.single()
        val postType = captionParameters[6]

        // The stock date composable in the same class, by shape and group key.
        var dateMethodName: String? = null
        classDefForEach { classDef ->
            if (classDef.type != captionClass) return@classDefForEach
            for (method in classDef.methods) {
                val parameters = method.parameterTypes.map { it.toString() }
                if (method.returnType.toString() == "V" &&
                    parameters == listOf(INSTANT_TYPE, COMPOSER_TYPE, "I") &&
                    method.implementation?.instructions
                        ?.filterIsInstance<NarrowLiteralInstruction>()
                        ?.any { it.narrowLiteral == DATE_GROUP_KEY } == true
                ) {
                    check(dateMethodName == null) {
                        "Exact post time: more than one date composable"
                    }
                    dateMethodName = method.name
                }
            }
        }
        val dateName = checkNotNull(dateMethodName) {
            "Exact post time: date composable not found"
        }

        // Exact time: replace the stock relative-date formatter call inside
        // the date composable with the extension formatter. Matched by shape
        // only: (Instant, Resources, clock, Boolean) -> String.
        val dateMethod = mutableClassDefBy(captionClass).methods.single { method ->
            method.name == dateName &&
                method.parameterTypes.map { it.toString() } ==
                listOf(INSTANT_TYPE, COMPOSER_TYPE, "I")
        }
        val dateCode = dateMethod.implementation!!.instructions.toList()
        val formatterCalls = dateCode.indices.filter { index ->
            val reference = (dateCode[index] as? ReferenceInstruction)?.reference
                as? MethodReference ?: return@filter false
            val parameters = reference.parameterTypes.map { it.toString() }
            reference.returnType.toString() == "Ljava/lang/String;" &&
                parameters.size == 4 &&
                parameters[0] == INSTANT_TYPE &&
                parameters[1] == "Landroid/content/res/Resources;" &&
                parameters[3] == "Z"
        }
        check(formatterCalls.size == 1) {
            "Exact post time: expected one date formatter call, found ${formatterCalls.size}"
        }
        val formatterCall = formatterCalls.single()
        val instantRegister =
            (dateCode[formatterCall] as FiveRegisterInstruction).registerC
        dateMethod.replaceInstruction(
            formatterCall,
            "invoke-static { v$instantRegister }, " +
                "$EXACT_TIME_CLASS->format(Ljava/lang/Object;)Ljava/lang/String;"
        )

        // Slightly smaller date text in both states: pass an explicit
        // 13.sp fontSize to the stock material3 Text call, whose fontSize
        // parameter is defaulted (size otherwise from the subtext1 style).
        // Matched by shape: 22 parameters, 26 register slots, String text,
        // Modifier, long color, long fontSize at parameter 4, Composer at
        // parameter 18, three trailing ints ($changed, $changed, $default).
        // Identical shape and registers (v2..v27) in both versions.
        val textCalls = dateCode.indices.filter { index ->
            val reference = (dateCode[index] as? ReferenceInstruction)?.reference
                as? MethodReference ?: return@filter false
            val instruction = dateCode[index] as? RegisterRangeInstruction
                ?: return@filter false
            val parameters = reference.parameterTypes.map { it.toString() }
            reference.returnType.toString() == "V" &&
                parameters.size == 22 &&
                parameters[0] == "Ljava/lang/String;" &&
                parameters[1] == MODIFIER_TYPE &&
                parameters[2] == "J" &&
                parameters[4] == "J" &&
                parameters[18] == COMPOSER_TYPE &&
                parameters[21] == "I" &&
                instruction.registerCount == 26
        }
        check(textCalls.size == 1) {
            "Exact post time: expected one date Text call, found ${textCalls.size}"
        }
        val textCall = textCalls.single()
        val textStart = (dateCode[textCall] as RegisterRangeInstruction).startRegister
        // Slot offsets: text, modifier, color (wide), autoSize, then the
        // wide fontSize; $default is the last slot.
        val fontSizeRegister = textStart + 5
        val textDefaultRegister = textStart + 25
        dateMethod.addInstructions(
            textCall,
            """
                const-wide v$fontSizeRegister, ${DATE_FONT_SIZE_SP}L
                const v$textDefaultRegister, ${TEXT_DEFAULT_MASK - TEXT_FONT_SIZE_BIT}
            """
        )

        val caption = mutableClassDefBy(captionClass).methods.single { method ->
            method.name == captionName &&
                method.parameterTypes.map { it.toString() } == captionParameters
        }
        val code = caption.implementation!!.instructions.toList()

        fun methodRef(index: Int): MethodReference? =
            (code[index] as? ReferenceInstruction)?.reference as? MethodReference

        // The collapsed rich-text call: the only invoke whose last argument
        // register was just loaded with the $default mask constant.
        val maskLoad = code.indexOfFirst { instruction ->
            instruction is NarrowLiteralInstruction &&
                instruction.narrowLiteral == CAPTION_DEFAULT_MASK
        }
        val maskRegister = (code[maskLoad] as OneRegisterInstruction).registerA
        val richText = code.indices.firstOrNull { index ->
            val reference = methodRef(index) ?: return@firstOrNull false
            val instruction = code[index] as? RegisterRangeInstruction
                ?: return@firstOrNull false
            reference.returnType.toString() == "V" &&
                reference.parameterTypes.map { it.toString() }.let { parameters ->
                    parameters.size == 26 &&
                        parameters[0] == "Ljava/lang/String;" &&
                        parameters[3] == MODIFIER_TYPE &&
                        parameters[21] == COMPOSER_TYPE
                } &&
                instruction.startRegister + instruction.registerCount - 1 == maskRegister
        } ?: error("Exact post time: collapsed caption call not found")
        val richTextInstruction = code[richText] as RegisterRangeInstruction
        val modifierRegister = richTextInstruction.startRegister + 3
        // The argument after the modifier is a defaulted null; borrow its
        // register for the 1.0f fraction, then restore the null.
        val fractionRegister = modifierRegister + 1

        // fillMaxWidth and the Modifier companion, discovered from the
        // author row's own fillMaxWidth call earlier in this method
        // (foundation/layout/v3.g + ui/q.a in 12.53,
        //  foundation/layout/s3.g + ui/r.a in 12.54).
        val fillMaxWidth = code.indices.firstOrNull { index ->
            val reference = methodRef(index) ?: return@firstOrNull false
            reference.returnType.toString() == MODIFIER_TYPE &&
                reference.parameterTypes.map { it.toString() } == listOf(MODIFIER_TYPE, "F")
        } ?: error("Exact post time: fillMaxWidth not found")
        val fillReference = methodRef(fillMaxWidth)!!
        val companion = (fillMaxWidth - 1 downTo 0).firstNotNullOfOrNull { index ->
            val reference = (code[index] as? ReferenceInstruction)?.reference
                as? FieldReference ?: return@firstNotNullOfOrNull null
            reference.takeIf {
                it.type == it.definingClass &&
                    it.definingClass.startsWith("Landroidx/compose/ui/")
            }
        } ?: error("Exact post time: Modifier companion not found")

        // The post parameter register itself (index 6; static method, so
        // parameters sit at the top of the register file). A local copy
        // cannot be trusted here: in 12.54 the first caption-string read
        // (post.j) sources v1, a copy of the post, but v1 is overwritten
        // with the caption String itself before the injection point, which
        // crashed with a VerifyError (field i read from a String). The
        // parameter register (v54 in both versions) is never written.
        val paramSlots = captionParameters.sumOf { if (it == "J" || it == "D") 2 else 1 }
        val postRegister = caption.implementation!!.registerCount - paramSlots +
            captionParameters.take(6).sumOf { if (it == "J" || it == "D") 2 else 1 }

        // Right after the caption call the composer is moved to a low
        // register and the caption Box group is closed with u(true).
        // Injecting the date after that close keeps it inside the column,
        // below the caption and above the action bar.
        val composerRegister = (code[richText + 1] as TwoRegisterInstruction).registerA
        val boxClose = (richText + 1 until code.size).firstOrNull { index ->
            val reference = methodRef(index) ?: return@firstOrNull false
            reference.name == "u" &&
                reference.parameterTypes.map { it.toString() } == listOf("Z")
        } ?: error("Exact post time: caption box close not found")

        // The collapsed caption Box's padding call, the only
        // (Modifier, F, F, F, F, I) -> Modifier invoke in the method
        // (foundation/layout/c.I in both versions). Its bottom argument
        // register is a copy of the f parameter, never the parameter
        // itself, so zeroing it cannot disturb the restart lambda.
        val paddingCalls = code.indices.filter { index ->
            val reference = methodRef(index) ?: return@filter false
            reference.returnType.toString() == MODIFIER_TYPE &&
                reference.parameterTypes.map { it.toString() } ==
                listOf(MODIFIER_TYPE, "F", "F", "F", "F", "I")
        }
        check(paddingCalls.size == 1) {
            "Exact post time: expected one caption padding call, found ${paddingCalls.size}"
        }
        val paddingCall = paddingCalls.single()
        check(paddingCall < richText) {
            "Exact post time: caption padding call is not in the collapsed branch"
        }
        val paddingClass = methodRef(paddingCall)!!.definingClass
        val paddingInstruction = code[paddingCall] as RegisterRangeInstruction
        val paddingBottomRegister = paddingInstruction.startRegister + 4
        val fRegister = caption.implementation!!.registerCount - paramSlots
        check(paddingBottomRegister != fRegister) {
            "Exact post time: caption padding bottom aliases the f parameter"
        }

        // Spacer(Modifier) in the same layout class as the padding call:
        // the only (Composer, Modifier) -> V method there in both versions.
        fun spacerMethodName(layoutClass: String): String {
            var name: String? = null
            classDefForEach { classDef ->
                if (classDef.type != layoutClass) return@classDefForEach
                for (method in classDef.methods) {
                    if (method.returnType.toString() == "V" &&
                        method.parameterTypes.map { it.toString() } ==
                        listOf(COMPOSER_TYPE, MODIFIER_TYPE)
                    ) {
                        check(name == null) {
                            "Exact post time: more than one Spacer in $layoutClass"
                        }
                        name = method.name
                    }
                }
            }
            return checkNotNull(name) { "Exact post time: Spacer not found" }
        }

        // Date first, so the rich-text index below stays valid.
        // Scratch is v3/v6: both are overwritten after the branch join and
        // unread by the exception handler in both versions. v0 must not be
        // touched: in 12.54 it holds the boolean true consumed by the
        // u(Z) group close right after the injection point.
        // The collapsed flag makes the shared date composable render only
        // the relative line here; the stock expanded call keeps both.
        // The trailing zero-size Spacer lets the column's spacedBy(14.dp)
        // separate the date from the action bar below it.
        val spacerName = spacerMethodName(paddingClass)
        caption.addInstructions(
            boxClose + 1,
            """
                const/4 v6, 0x1
                invoke-static { v6 }, $EXACT_TIME_CLASS->setCollapsedOnly(Z)V
                iget-object v3, v$postRegister, $postType->i:$INSTANT_TYPE
                const/4 v6, 0x0
                invoke-static { v3, v$composerRegister, v6 }, $captionClass->$dateName($INSTANT_TYPE$COMPOSER_TYPE${"I"})V
                const/4 v6, 0x0
                invoke-static { v6 }, $EXACT_TIME_CLASS->setCollapsedOnly(Z)V
                sget-object v3, ${companion.definingClass}->${companion.name}:${companion.type}
                invoke-static { v$composerRegister, v3 }, $paddingClass->$spacerName($COMPOSER_TYPE$MODIFIER_TYPE)V
            """
        )

        // Full-width collapsed caption, like the expanded one.
        caption.addInstructions(
            richText,
            """
                sget-object v$modifierRegister, ${companion.definingClass}->${companion.name}:${companion.type}
                const/high16 v$fractionRegister, 0x3f800000
                invoke-static { v$modifierRegister, v$fractionRegister }, ${fillReference.definingClass}->${fillReference.name}($MODIFIER_TYPE${"F"})$MODIFIER_TYPE
                move-result-object v$modifierRegister
                const/16 v$fractionRegister, 0x0
                const v$maskRegister, ${CAPTION_DEFAULT_MASK - 8}
            """
        )

        // No bottom padding on the collapsed caption Box: with the date
        // below it, the stock 14.dp would double the column spacing.
        // Last, because its index precedes the rich-text call above.
        caption.addInstructions(
            paddingCall,
            "const/4 v$paddingBottomRegister, 0x0"
        )
    }
}
