// Based on beepboopmachine/brave-patches (GPL-3.0), https://github.com/beepboopmachine/brave-patches:
// patches/src/main/kotlin/dev/brave/patches/privacy/AllowIncognitoScreenshotsPatch.kt.
// Modified for Heval's Morphe Patches on 2026-12-20: new anchors and design; sync, wallet and password screens
// stay protected.

package app.template.patches.brave.privacy.screenshots

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.template.patches.shared.Constants.COMPATIBILITY_BRAVE_EXPERIMENTAL
import app.template.patches.shared.addInstructionChecked
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val WINDOW = "Landroid/view/Window;"
private const val ACTIVITY = "Landroid/app/Activity;"
private const val LAYOUT_PARAMS = "Landroid/view/WindowManager\$LayoutParams;"
private const val FEATURE_NAME = "IncognitoScreenshot"
private const val FLAG_SECURE = 0x2000

// "Remove screenshot restriction" (universal, opt-in) redirects every Window.addFlags into this helper, which
// already drops FLAG_SECURE. When it ran first, a controller carries this call instead and needs no change.
private const val UNIVERSAL_ADD_FLAGS_CLASS = "Lapp/template/extension/screenshot/RemoveScreenshotRestrictionPatch;"

// The incognito window controllers of 1.101.67 (tabbed activity svg.g, yo9.b, z85.g): each sets or clears
// FLAG_SECURE for incognito and consults the IncognitoScreenshot feature. The patch fails if this count changes.
private const val INCOGNITO_CONTROLLERS = 3

// ChromeFeatureList's static initialiser registers every feature flag by name (rt3.<clinit> in 1.101.67).
internal object FeatureListInitFingerprint : Fingerprint(
    name = "<clinit>",
    strings = listOf(FEATURE_NAME),
)

private fun Instruction.methodRef() = (this as? ReferenceInstruction)?.reference as? MethodReference

private fun MethodReference.isCall(owner: String, name: String) = definingClass == owner && this.name == name

private fun MethodReference.isUniversalAddFlags() = isCall(UNIVERSAL_ADD_FLAGS_CLASS, "addFlags") &&
    parameterTypes.map(CharSequence::toString) == listOf(WINDOW, "I")

private fun Method.signature() =
    "$definingClass->$name(${parameterTypes.joinToString("")})$returnType"

private fun MethodReference.signature() =
    "$definingClass->$name(${parameterTypes.joinToString("")})$returnType"

@Suppress("unused")
val allowIncognitoScreenshotsPatch = bytecodePatch(
    name = "Allow incognito screenshots",
    description = "Allows screenshots, screen recording and recent-apps previews of incognito tabs. Brave has the same setting: \"Allow screenshots in private tabs\".",
    default = false,
) {
    compatibleWith(COMPATIBILITY_BRAVE_EXPERIMENTAL)

    execute {
        // ── 1. The IncognitoScreenshot feature field: the sput-object right after its name ──────────────
        val init = FeatureListInitFingerprint.method.instructions.toList()
        val nameIndex = init.indexOfFirst {
            ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == FEATURE_NAME
        }
        val feature = init.drop(nameIndex + 1).take(6).takeWhile { it.opcode != Opcode.CONST_STRING }
            .firstOrNull { it.opcode == Opcode.SPUT_OBJECT }
            ?.let { (it as ReferenceInstruction).reference as FieldReference }
            ?: throw PatchException("no feature field stored after \"$FEATURE_NAME\"")
        fun FieldReference.isFeature() =
            definingClass == feature.definingClass && name == feature.name && type == feature.type

        // ── 2. One pass: the incognito controllers and the setRecentsScreenshotEnabled wrapper ────────────
        //  A controller reads the feature and adds a window flag. Every other FLAG_SECURE site (wallet, sync
        //  code, password entry) never reads the feature and stays as it is.
        val controllers = mutableListOf<Method>()
        val wrappers = mutableListOf<Method>()
        val wrapperCallSites = mutableListOf<Pair<Method, MethodReference>>()
        classDefForEach { classDef ->
            classDef.methods.forEach { method ->
                val insns = method.implementation?.instructions ?: return@forEach
                var readsFeature = false
                var addsFlags = false
                insns.forEach { insn ->
                    val ref = (insn as? ReferenceInstruction)?.reference
                    if (insn.opcode == Opcode.SGET_OBJECT && ref is FieldReference && ref.isFeature()) readsFeature = true
                    if (ref is MethodReference) {
                        if (ref.isCall(WINDOW, "addFlags") || ref.isUniversalAddFlags()) addsFlags = true
                        if (ref.isCall(ACTIVITY, "setRecentsScreenshotEnabled")) wrappers += method
                        if ((insn.opcode == Opcode.INVOKE_STATIC || insn.opcode == Opcode.INVOKE_STATIC_RANGE) &&
                            ref.returnType == "V" &&
                            ref.parameterTypes.size == 2 && ref.parameterTypes[1].toString() == "Z"
                        ) wrapperCallSites += method to ref
                    }
                }
                if (readsFeature && addsFlags) controllers += method
            }
        }
        if (controllers.size != INCOGNITO_CONTROLLERS) {
            throw PatchException("expected $INCOGNITO_CONTROLLERS incognito window controllers, found ${controllers.map { it.signature() }}")
        }
        // R8 may emit one wrapper or several identical ones (the x86_64 build of 1.101.67 has two: one per
        // receiver type), so every wrapper is handled; each must be a plain one-call static (Activity-ish, Z)V.
        val recentsWrappers = wrappers.distinctBy { it.signature() }
        if (recentsWrappers.isEmpty()) throw PatchException("no setRecentsScreenshotEnabled wrapper found")
        recentsWrappers.forEach { wrapper ->
            if (!AccessFlags.STATIC.isSet(wrapper.accessFlags) || wrapper.returnType != "V" ||
                wrapper.parameterTypes.size != 2 || !wrapper.parameterTypes[0].startsWith("L") ||
                wrapper.parameterTypes[1].toString() != "Z" ||
                wrapper.implementation!!.instructions.count { it.methodRef() != null } != 1
            ) throw PatchException("${wrapper.signature()} is not a plain static (Activity, Z)V wrapper")
        }
        // The wrappers are changed themselves, so nothing but the incognito controllers may call them, and
        // together they must serve every controller.
        val wrapperSignatures = recentsWrappers.map { it.signature() }.toSet()
        val callers = wrapperCallSites.filter { it.second.signature() in wrapperSignatures }
            .map { it.first.signature() }.toSet()
        if (callers != controllers.map { it.signature() }.toSet()) {
            throw PatchException("recents wrappers $wrapperSignatures callers $callers are not the incognito controllers")
        }

        fun mutable(method: Method): MutableMethod = mutableClassDefBy(method.definingClass).methods.single {
            it.signature() == method.signature()
        }

        // ── 3. Each controller clears FLAG_SECURE where it would add it ────────────────────────────────────
        controllers.forEach { stock ->
            val method = mutable(stock)
            val insns = method.instructions.toList()
            val label = method.signature()
            val readsWindowFlags = insns.any { insn ->
                val field = (insn as? ReferenceInstruction)?.reference as? FieldReference
                insn.opcode == Opcode.IGET && field?.definingClass == LAYOUT_PARAMS && field.name == "flags"
            }
            if (!readsWindowFlags) throw PatchException("$label does not read the window flags")
            val adds = insns.withIndex().filter { it.value.methodRef()?.isCall(WINDOW, "addFlags") == true }
            if (adds.isEmpty() && insns.count { it.methodRef()?.isUniversalAddFlags() == true } == 1) {
                return@forEach // Remove screenshot restriction already strips FLAG_SECURE here.
            }
            val (index, add) = adds.singleOrNull() ?: throw PatchException("$label: expected one Window.addFlags, found ${adds.size}")
            if (add.opcode != Opcode.INVOKE_VIRTUAL) throw PatchException("$label: Window.addFlags is ${add.opcode}")
            val call = add as FiveRegisterInstruction
            // The flag register's last write before the call must be the FLAG_SECURE constant.
            val write = insns.subList(0, index).lastOrNull { insn ->
                val a = (insn as? OneRegisterInstruction)?.registerA
                insn.opcode.setsRegister() && a != null &&
                    (a == call.registerD || (insn.opcode.setsWideRegister() && a + 1 == call.registerD))
            }
            if ((write as? NarrowLiteralInstruction)?.narrowLiteral != FLAG_SECURE ||
                write.opcode !in setOf(Opcode.CONST_4, Opcode.CONST_16, Opcode.CONST)
            ) throw PatchException("$label: Window.addFlags v${call.registerD} is not FLAG_SECURE")
            method.replaceInstruction(
                index,
                "invoke-virtual {v${call.registerC}, v${call.registerD}}, $WINDOW->clearFlags(I)V",
            )
        }

        // ── 4. Recents previews: the wrapper always enables them (Android 13+ path) ───────────────────────
        recentsWrappers.forEach { mutable(it).addInstructionChecked(0, "const/4 p1, 0x1") }
    }
}
