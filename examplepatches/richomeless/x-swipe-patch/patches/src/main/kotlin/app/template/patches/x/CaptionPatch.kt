package app.template.patches.x

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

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

    val enableInTimeline by booleanOption(
        key = "enableInTimelineV2",
        default = true,
        title = "Enable in timeline",
        description = "Show the exact age (for example 5h 23m) in the timeline header.",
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
        if (enableInTimeline != false) {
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

        // 1. Strip the "· " prefix inside timestampLayoutId composable (e0.k / attribution.k.S).
        val tsDotMatches = mutableListOf<Triple<String, String, List<String>>>()
        classDefForEach { classDef ->
            for (method in classDef.methods) {
                val insns = method.implementation?.instructions ?: continue
                val hasTsId = insns.any {
                    ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == "timestampLayoutId"
                }
                val callsFmt = insns.any {
                    val ref = (it as? ReferenceInstruction)?.reference as? MethodReference
                    ref?.definingClass == formatterClass && ref.name == formatterName
                }
                if (hasTsId && callsFmt) {
                    tsDotMatches += Triple(classDef.type, method.name, method.parameterTypes.map { it.toString() })
                }
            }
        }
        check(tsDotMatches.size == 1) { "Exact post time: expected one timestampLayoutId composable, found ${tsDotMatches.size}" }
        val (tsClass, tsName, tsParams) = tsDotMatches.single()
        val tsMethod = mutableClassDefBy(tsClass).methods.single { method ->
            method.name == tsName && method.parameterTypes.map { it.toString() } == tsParams
        }
        val tsCode = tsMethod.implementation!!.instructions.toList()
        val dotIdx = tsCode.indices.firstOrNull { i ->
            val ref = (tsCode[i] as? ReferenceInstruction)?.reference as? StringReference
            ref?.string == "· "
        } ?: error("Exact post time: '· ' prefix not found in $tsClass->$tsName")
        val dotReg = (tsCode[dotIdx] as OneRegisterInstruction).registerA
        // The "· " separator stays here; headerText() drops it while the time is pinned.

        // Smaller, lighter minutes in "13h 32m". Kept stock if the shapes are not found.
        shrinkHeaderMinutes(tsClass, tsName, tsParams)

        // 2. Find header MeasurePolicy (r0.a / q0.a).
        val mpMatches = mutableListOf<Triple<String, String, List<String>>>()
        classDefForEach { classDef ->
            for (method in classDef.methods) {
                val insns = method.implementation?.instructions ?: continue
                val strs = insns.mapNotNull { ((it as? ReferenceInstruction)?.reference as? StringReference)?.string }.toSet()
                if ("timestampLayoutId" in strs && "displayNameId" in strs && "usernameId" in strs) {
                    mpMatches += Triple(classDef.type, method.name, method.parameterTypes.map { it.toString() })
                }
            }
        }
        check(mpMatches.size == 1) { "Exact post time: expected one header MeasurePolicy, found ${mpMatches.size}" }
        val (mpClass, mpName, mpParams) = mpMatches.single()
        val mpMutableClass = mutableClassDefBy(mpClass)
        val mpMethod = mpMutableClass.methods.single { method ->
            method.name == mpName && method.parameterTypes.map { it.toString() } == mpParams
        }
        val mpCode = mpMethod.implementation!!.instructions.toList()
        val getMaxWidthRef = mpCode.firstNotNullOfOrNull { insn ->
            val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
            ref?.takeIf { it.returnType.toString() == "I" && it.parameterTypes.map { p -> p.toString() } == listOf("J") }
        } ?: error("Exact post time: getMaxWidth(J)I not found")
        val hasBoundedRef = mpCode.firstNotNullOfOrNull { insn ->
            val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
            ref?.takeIf { it.returnType.toString() == "Z" && it.parameterTypes.map { p -> p.toString() } == listOf("J") }
        } ?: error("Exact post time: hasBoundedWidth(J)Z not found")
        val u0Idx = mpCode.indices.lastOrNull { i ->
            val ref = (mpCode[i] as? ReferenceInstruction)?.reference as? MethodReference
            ref?.parameterTypes?.map { it.toString() } == listOf("I", "I", "Ljava/util/Map;", "Lkotlin/jvm/functions/Function1;")
        } ?: error("Exact post time: MeasureScope.layout not found")
        val u0Ref = (mpCode[u0Idx] as ReferenceInstruction).reference as MethodReference
        val u0Insn = mpCode[u0Idx] as FiveRegisterInstruction
        val lambdaClass = (u0Idx - 1 downTo 0).firstNotNullOfOrNull { i ->
            val ref = (mpCode[i] as? ReferenceInstruction)?.reference as? TypeReference
            ref?.type?.takeIf { it.startsWith("Lcom/x/ui/common/") }
        } ?: error("Exact post time: placement lambda class not found")

        val xsCapName = "xsCaptureMaxWidth"
        if (mpMutableClass.methods.none { it.name == xsCapName }) {
            val cap = ImmutableMethod(mpClass, xsCapName, listOf(ImmutableMethodParameter("J", null, null)), "V", AccessFlags.PUBLIC.value or AccessFlags.STATIC.value, null, null, ImmutableMethodImplementation(3, emptyList(), emptyList(), emptyList())).toMutable()
            cap.addInstructions(0, """
                invoke-static { v1, v2 }, ${hasBoundedRef.definingClass}->${hasBoundedRef.name}(J)Z
                move-result v0
                if-eqz v0, :xs_unbounded
                invoke-static { v1, v2 }, ${getMaxWidthRef.definingClass}->${getMaxWidthRef.name}(J)I
                move-result v0
                goto :xs_save_w
                :xs_unbounded
                const/4 v0, 0x0
                :xs_save_w
                invoke-static { v0 }, $EXACT_TIME_CLASS->setPendingMaxWidth(I)V
                return-void
            """)
            mpMutableClass.methods.add(cap)
        }
        val xsLayoutName = "xsLayout"
        val i1Type = u0Ref.definingClass
        val f1Type = u0Ref.returnType.toString()
        if (mpMutableClass.methods.none { it.name == xsLayoutName }) {
            val lay = ImmutableMethod(mpClass, xsLayoutName, listOf(i1Type, "I", "I", "Ljava/util/Map;", "Lkotlin/jvm/functions/Function1;").map { ImmutableMethodParameter(it, null, null) }, f1Type, AccessFlags.PUBLIC.value or AccessFlags.STATIC.value, null, null, ImmutableMethodImplementation(5, emptyList(), emptyList(), emptyList())).toMutable()
            lay.addInstructions(0, """
                invoke-static { p4, p1 }, $EXACT_TIME_CLASS->expandHeaderWidth(Ljava/lang/Object;I)I
                move-result p1
                invoke-interface { p0, p1, p2, p3, p4 }, $i1Type->${u0Ref.name}(IILjava/util/Map;Lkotlin/jvm/functions/Function1;)$f1Type
                move-result-object p0
                return-object p0
            """)
            mpMutableClass.methods.add(lay)
        }
        val u0Args = listOf(u0Insn.registerC, u0Insn.registerD, u0Insn.registerE, u0Insn.registerF, u0Insn.registerG).joinToString(", ") { "v$it" }
        mpMethod.replaceInstruction(u0Idx, "invoke-static { $u0Args }, $mpClass->$xsLayoutName($i1Type${"IILjava/util/Map;Lkotlin/jvm/functions/Function1;"})$f1Type")
        mpMethod.addInstructions(0, "invoke-static { p3, p4 }, $mpClass->$xsCapName(J)V")

        // 3. Redirect the 4th (timestampLayoutId) place call in k.invoke / l.invoke.
        val lambdaMutableClass = mutableClassDefBy(lambdaClass)
        val invokeMethod = lambdaMutableClass.methods.single { it.name == "invoke" && it.parameterTypes.map { p -> p.toString() } == listOf("Ljava/lang/Object;") }
        val invokeCode = invokeMethod.implementation!!.instructions.toList()
        val placeCalls = invokeCode.indices.filter { i ->
            val ref = (invokeCode[i] as? ReferenceInstruction)?.reference as? MethodReference ?: return@filter false
            val params = ref.parameterTypes.map { it.toString() }
            ref.returnType.toString() == "V" && params.size == 4 && params[0] == "Landroidx/compose/ui/layout/c2;" && params[1] == "I" && params[2] == "I" && params[3] == "F"
        }
        check(placeCalls.size >= 4) { "Exact post time: expected >=4 place calls, found ${placeCalls.size}" }
        val kCalls = placeCalls.groupBy {
            ((invokeCode[it] as ReferenceInstruction).reference as MethodReference).name
        }.values.maxBy { it.size }
        check(kCalls.size == 4) { "Exact post time: expected 4 timestamp-row place calls, found ${kCalls.size}" }
        val tsPlaceIdx = kCalls.last()
        val tsPlaceRef = (invokeCode[tsPlaceIdx] as ReferenceInstruction).reference as MethodReference
        val tsPlaceInsn = invokeCode[tsPlaceIdx] as FiveRegisterInstruction
        val scopeType = tsPlaceRef.definingClass
        val placeableType = "Landroidx/compose/ui/layout/c2;"
        val xsPlaceName = "xsPlaceTimestamp"
        if (lambdaMutableClass.methods.none { it.name == xsPlaceName }) {
            val placeHelper = ImmutableMethod(lambdaClass, xsPlaceName, listOf(scopeType, placeableType, "I", "I", "F").map { ImmutableMethodParameter(it, null, null) }, "V", AccessFlags.PUBLIC.value or AccessFlags.STATIC.value, null, null, ImmutableMethodImplementation(6, emptyList(), emptyList(), emptyList())).toMutable()
            placeHelper.addInstructions(0, """
                iget v0, p1, $placeableType->a:I
                invoke-static { p2, v0 }, $EXACT_TIME_CLASS->timestampX(II)I
                move-result p2
                invoke-virtual { p0, p1, p2, p3, p4 }, $scopeType->${tsPlaceRef.name}($placeableType${"IIF"})V
                return-void
            """)
            lambdaMutableClass.methods.add(placeHelper)
        }
        val placeArgs = listOf(tsPlaceInsn.registerC, tsPlaceInsn.registerD, tsPlaceInsn.registerE, tsPlaceInsn.registerF, tsPlaceInsn.registerG).joinToString(", ") { "v$it" }
        invokeMethod.replaceInstruction(tsPlaceIdx, "invoke-static { $placeArgs }, $lambdaClass->$xsPlaceName($scopeType$placeableType${"IIF"})V")
        invokeMethod.addInstructions(0, "invoke-static { p0 }, $EXACT_TIME_CLASS->setCurrentLambda(Ljava/lang/Object;)V")

        }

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

// TextUnit for 0.8.em: Em marker (2L shl 32) or float bits of 0.8f.
private const val MINUTES_SIZE_EM = 9651932365L

/**
 * Redraws the header timestamp as an AnnotatedString so the minutes of
 * "13h 32m" get 80% size and Light (300) weight. The String Text call is
 * routed through a helper: texts without "h Nm" go to the stock overload
 * unchanged, the rest go to the AnnotatedString overload of the same class.
 */
private fun app.morphe.patcher.patch.BytecodePatchContext.shrinkHeaderMinutes(
    tsClass: String,
    tsName: String,
    tsParams: List<String>,
) {
    val tsMethod = mutableClassDefBy(tsClass).methods.single { method ->
        method.name == tsName && method.parameterTypes.map { it.toString() } == tsParams
    }
    val code = tsMethod.implementation!!.instructions.toList()
    val callIndex = code.indices.singleOrNull { i ->
        val ref = (code[i] as? ReferenceInstruction)?.reference as? MethodReference
        ref != null && ref.parameterTypes.size == 22 &&
            ref.parameterTypes[0].toString() == "Ljava/lang/String;" &&
            (code[i] as? RegisterRangeInstruction)?.registerCount == 26
    } ?: return
    val stringText = (code[callIndex] as ReferenceInstruction).reference as MethodReference
    val textParams = stringText.parameterTypes.map { it.toString() }
    val textClass = stringText.definingClass
    val weightType = textParams[6]

    var annotatedParams: List<String>? = null
    var annotatedName: String? = null
    var spanType: String? = null
    var spanParams: List<String>? = null
    val rangeTypes = mutableListOf<String>()
    classDefForEach { classDef ->
        for (method in classDef.methods) {
            val params = method.parameterTypes.map { it.toString() }
            if (classDef.type == textClass && params.size == 21 &&
                params[1] == MODIFIER_TYPE && params[14] == "Ljava/util/Map;"
            ) {
                annotatedName = method.name
                annotatedParams = params
            }
            if (method.name != "<init>" || !classDef.type.startsWith("Landroidx/compose/ui/text/")) continue
            if (params.size == 15 && params[0] == "J" && params[1] == "J" &&
                params[2] == weightType && params[14] == "I" &&
                // TextStyle has the same size and prefix; only SpanStyle has a String here.
                params[6] == "Ljava/lang/String;"
            ) {
                spanType = classDef.type
                spanParams = params
            }
            if (params == listOf("I", "I", "Ljava/lang/Object;")) rangeTypes += classDef.type
        }
    }
    val dName = annotatedName ?: return
    val dParams = annotatedParams ?: return
    val span = spanType ?: return
    val range = rangeTypes.singleOrNull() ?: return
    val annotated = dParams[0]

    val owner = mutableClassDefBy(tsClass)
    fun helper(name: String, params: List<String>, returns: String, registers: Int, smali: String) {
        val method = ImmutableMethod(
            tsClass, name, params.map { ImmutableMethodParameter(it, null, null) }, returns,
            AccessFlags.PUBLIC.value or AccessFlags.STATIC.value, null, null,
            ImmutableMethodImplementation(registers, emptyList(), emptyList(), emptyList())
        ).toMutable()
        method.addInstructions(0, smali)
        owner.methods.add(method)
    }

    helper(
        "xsStyled", listOf("Ljava/lang/String;"), annotated, 29,
        """
            invoke-static/range { v28 .. v28 }, $EXACT_TIME_CLASS->thinGap(Ljava/lang/String;)Ljava/lang/String;
            move-result-object v27
            invoke-static/range { v27 .. v27 }, $EXACT_TIME_CLASS->minutesStart(Ljava/lang/String;)I
            move-result v21
            if-gez v21, :styled
            const/16 v0, 0x0
            return-object v0
            :styled
            invoke-virtual/range { v27 .. v27 }, Ljava/lang/String;->length()I
            move-result v22
            new-instance v25, $weightType
            const/16 v26, 300
            invoke-direct/range { v25 .. v26 }, $weightType-><init>(I)V
            new-instance v0, $span
            const-wide/16 v1, 0
            const-wide v3, ${MINUTES_SIZE_EM}L
            move-object/from16 v5, v25
            const/16 v6, 0
            const/16 v7, 0
            const/16 v8, 0
            const/16 v9, 0
            const-wide/16 v10, 0
            const/16 v12, 0
            const/16 v13, 0
            const/16 v14, 0
            const-wide/16 v15, 0
            const/16 v17, 0
            const/16 v18, 0
            const/16 v19, 16377
            invoke-direct/range { v0 .. v19 }, $span-><init>(${spanParams!!.joinToString("")})V
            new-instance v20, $range
            move-object/from16 v23, v0
            invoke-direct/range { v20 .. v23 }, $range-><init>(IILjava/lang/Object;)V
            invoke-static/range { v20 .. v20 }, Ljava/util/Collections;->singletonList(Ljava/lang/Object;)Ljava/util/List;
            move-result-object v26
            new-instance v24, $annotated
            move-object/from16 v25, v27
            invoke-direct/range { v24 .. v26 }, $annotated-><init>(Ljava/lang/String;Ljava/util/List;)V
            return-object v24
        """
    )

    // 26 locals, then the 26 parameter registers of the String overload at v26..v51.
    helper(
        "xsTimestampText", textParams, "V", 52,
        """
            invoke-static/range { v26 .. v26 }, $EXACT_TIME_CLASS->headerText(Ljava/lang/String;)Ljava/lang/String;
            move-result-object v25
            move-object/from16 v26, v25
            invoke-static/range { v25 .. v25 }, $tsClass->xsStyled(Ljava/lang/String;)$annotated
            move-result-object v0
            if-nez v0, :styled
            invoke-static/range { v26 .. v51 }, $textClass->${stringText.name}(${textParams.joinToString("")})V
            return-void
            :styled
            move-object/from16 v1, v27
            move-wide/from16 v2, v28
            const/16 v4, 0
            move-wide/from16 v5, v31
            move-object/from16 v7, v34
            move-object/from16 v8, v35
            move-wide/from16 v9, v36
            move-object/from16 v11, v39
            move-wide/from16 v12, v40
            move/from16 v14, v42
            move/from16 v15, v43
            move/from16 v16, v44
            move/from16 v17, v45
            const/16 v18, 0
            move-object/from16 v19, v46
            move-object/from16 v20, v47
            move-object/from16 v21, v48
            const/16 v22, 0
            const/16 v23, 0
            const v24, 60408
            invoke-static/range { v0 .. v24 }, $textClass->$dName(${dParams.joinToString("")})V
            return-void
        """
    )

    val start = (code[callIndex] as RegisterRangeInstruction).startRegister
    tsMethod.replaceInstruction(
        callIndex,
        "invoke-static/range { v$start .. v${start + 25} }, " +
            "$tsClass->xsTimestampText(${textParams.joinToString("")})V"
    )
}
