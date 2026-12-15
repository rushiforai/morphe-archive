package app.ra1nify.f4t.keyboard

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.util.findFreeRegister
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.ra1nify.f4t.shared.findApplicationOnCreate
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val EDITOR_INFO = "Landroid/view/inputmethod/EditorInfo;"
private const val KEYBOARD_PACKAGE_PREFIX = "Lcom/oplus/keyboard/"
private const val KEYBOARD_ENTRY_CLASS = "Lapp/ra1nify/f4t/extension/keyboard/KeyboardEntry;"

/** Runtime-gated stock limit bypasses. */
internal fun installBypassKeyboardLimits() {
        // ---- blur whitelist decision: (EditorInfo) boolean using both whitelist anchors ----
        var whitelistMethod: Method? = null
        var whitelistCount = 0
        classDefForEach { classDef ->
            classDef.methods.forEach { method ->
                if (method.parameterTypes.size == 1 &&
                    method.parameterTypes.firstOrNull() == EDITOR_INFO &&
                    method.returnType == "Z" &&
                    method.usesString("com.heytap.quicksearchbox") &&
                    method.usesString("com.oplus.aimemory")
                ) {
                    whitelistCount += 1
                    whitelistMethod = method
                }
            }
        }
        if (whitelistCount != 1) {
            throw PatchException(
                "found $whitelistCount blur whitelist decision method(s) " +
                    "(EditorInfo->boolean using com.heytap.quicksearchbox + com.oplus.aimemory), " +
                    "expected exactly 1"
            )
        }
        val whitelist = whitelistMethod
            ?: throw PatchException("blur whitelist method vanished during scan (count=$whitelistCount)")
        mutableClassDefBy(whitelist.definingClass).methods
            .filterIsInstance<MutableMethod>()
            .single { it.matches(whitelist) }
            .injectGatedReturn("isBypassAllLimitsEnabled", true)
        println("[keyboard] blur whitelist bypass gated in ${whitelist.definingClass}->${whitelist.name}")

        // ---- fold check: static () boolean using the folding mode key, chosen via blur apply ----
        val foldCandidates = mutableListOf<Method>()
        var blurApplyMethod: Method? = null
        var blurApplyCount = 0
        classDefForEach { classDef ->
            if (!classDef.type.startsWith(KEYBOARD_PACKAGE_PREFIX)) return@classDefForEach
            classDef.methods.forEach { method ->
                if (method.isStaticNoArgBoolean() && method.usesString("oplus_system_folding_mode")) {
                    foldCandidates += method
                }
                if (method.parameterTypes == listOf(EDITOR_INFO, "Z") &&
                    method.returnType == "V" &&
                    method.usesStringStartingWith("applyBlurEnable pkg=")
                ) {
                    blurApplyCount += 1
                    blurApplyMethod = method
                }
            }
        }
        if (blurApplyCount != 1 || blurApplyMethod == null) {
            throw PatchException(
                "found $blurApplyCount blur apply method(s) (EditorInfo,boolean->void using " +
                    "\"applyBlurEnable pkg=\"), expected exactly 1"
            )
        }
        if (foldCandidates.isEmpty()) {
            throw PatchException(
                "no fold check candidate (static ()->boolean using \"oplus_system_folding_mode\" " +
                    "in $KEYBOARD_PACKAGE_PREFIX) found"
            )
        }
        val blurInvoked = blurApplyMethod.invokedMethodDescriptors()
        val foldChosen = foldCandidates.filter { it.descriptor() in blurInvoked }
        if (foldChosen.size != 1) {
            throw PatchException(
                "fold check candidates ${foldCandidates.map { it.descriptor() }}; " +
                    "${foldChosen.size} of them invoked by blur apply " +
                    "${blurApplyMethod.descriptor()}, expected exactly 1 chosen"
            )
        }
        val fold = foldChosen.single()
        mutableClassDefBy(fold.definingClass).methods
            .filterIsInstance<MutableMethod>()
            .single { it.matches(fold) }
            .injectGatedReturn("isBypassAllLimitsEnabled", false)
        println("[keyboard] fold check bypass gated in ${fold.definingClass}->${fold.name}")

        // ---- day/night follow check: static () boolean using the day/night mode keys ----
        var dayNightMethod: Method? = null
        var dayNightCount = 0
        classDefForEach { classDef ->
            if (!classDef.type.startsWith(KEYBOARD_PACKAGE_PREFIX)) return@classDefForEach
            classDef.methods.forEach { method ->
                if (method.isStaticNoArgBoolean() &&
                    method.usesString("key_day_night_mode") &&
                    method.usesString("MODE_FOLLOW_SYS")
                ) {
                    dayNightCount += 1
                    dayNightMethod = method
                }
            }
        }
        if (dayNightCount != 1) {
            throw PatchException(
                "found $dayNightCount day/night follow check method(s) (static ()->boolean using " +
                    "key_day_night_mode + MODE_FOLLOW_SYS in $KEYBOARD_PACKAGE_PREFIX), " +
                    "expected exactly 1"
            )
        }
        val dayNight = dayNightMethod
            ?: throw PatchException("day/night follow method vanished during scan (count=$dayNightCount)")
        mutableClassDefBy(dayNight.definingClass).methods
            .filterIsInstance<MutableMethod>()
            .single { it.matches(dayNight) }
            .injectGatedReturn("shouldBypassDayNight", true)
        println("[keyboard] day/night bypass gated in ${dayNight.definingClass}->${dayNight.name}")

        // Bake the day/night holder class into the extension so discrete refreshes can invoke
        // its static refresh callbacks (the realOS AbstractC0864f fields).
        val dayNightClass = dayNight.definingClass.removePrefix("L").removeSuffix(";").replace('/', '.')
        val (@Suppress("UNUSED_VARIABLE") _, onCreate, _) = findApplicationOnCreate()
        onCreate.addInstructions(
            0,
            """
            const-string v0, "$dayNightClass"
            invoke-static {v0}, $KEYBOARD_ENTRY_CLASS->configureDayNightClass(Ljava/lang/String;)V
            """.trimIndent(),
        )
}

private fun Method.isStaticNoArgBoolean(): Boolean =
    AccessFlags.STATIC.isSet(accessFlags) && parameterTypes.isEmpty() && returnType == "Z"

private fun Method.descriptor(): String =
    "$definingClass->$name$parameterTypes$returnType"

private fun MutableMethod.matches(method: Method): Boolean =
    name == method.name &&
        parameterTypes == method.parameterTypes &&
        returnType == method.returnType &&
        definingClass == method.definingClass

private fun Method.usesString(value: String): Boolean =
    implementation?.instructions?.any { instruction ->
        val reference = (instruction as? ReferenceInstruction)?.reference
        reference is StringReference && reference.string == value
    } == true

private fun Method.usesStringStartingWith(prefix: String): Boolean =
    implementation?.instructions?.any { instruction ->
        val reference = (instruction as? ReferenceInstruction)?.reference
        reference is StringReference && reference.string.startsWith(prefix)
    } == true

private fun Method.invokedMethodDescriptors(): Set<String> =
    implementation?.instructions?.mapNotNull { instruction ->
        val reference = (instruction as? ReferenceInstruction)?.reference as? MethodReference
        reference?.let { "${it.definingClass}->${it.name}${it.parameterTypes}${it.returnType}" }
    }?.toSet() ?: emptySet()

/**
 * Prepends a runtime gate: when the named KeyboardEntry switch is on, return [value] at once;
 * otherwise fall through to the original body.
 */
private fun MutableMethod.injectGatedReturn(gateMethod: String, value: Boolean) {
    val constant = if (value) "0x1" else "0x0"
    // Concrete free register only: temporary registers can push outs_size past the method's
    // register count on some host builds, which ART rejects for the whole dex.
    val body = implementation
        ?: throw PatchException("$definingClass->$name has no mutable implementation")
    var insWords = if (AccessFlags.STATIC.isSet(accessFlags)) 0 else 1
    for (param in parameterTypes) insWords += if (param == "J" || param == "D") 2 else 1
    val paramStart = body.registerCount - insWords
    val excluded = (paramStart until body.registerCount).toList()
    val free = try {
        findFreeRegister(0, *excluded.toIntArray())
    } catch (e: Exception) {
        -1
    }
    if (free >= 0) {
        addInstructions(
            0,
            """
            invoke-static {}, $KEYBOARD_ENTRY_CLASS->$gateMethod()Z
            move-result v$free
            if-eqz v$free, :f4t_skip
            const/4 v$free, $constant
            return v$free
            :f4t_skip
            nop
            """.trimIndent(),
        )
    } else {
        addInstructions(
            0,
            """
            invoke-static {}, $KEYBOARD_ENTRY_CLASS->$gateMethod()Z
            move-result t0
            if-eqz t0, :f4t_skip
            const/4 t0, $constant
            return t0
            :f4t_skip
            nop
            """.trimIndent(),
        )
    }
}
