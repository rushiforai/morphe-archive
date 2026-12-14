package dev.jason.gboardpatches.patches.gboard.features.dictationcleaner

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import dev.jason.gboardpatches.patches.gboard.features.featureflags.applyFeatureMarker
import dev.jason.gboardpatches.patches.gboard.shared.gboardCompatibility18_8Release
import dev.jason.gboardpatches.patches.gboard.shared.gboardPatchesSettingsPatch
import dev.jason.gboardpatches.patches.gboard.shared.mutableClass
import dev.jason.gboardpatches.patches.shared.Constants.COMPATIBILITY_GBOARD
import dev.jason.gboardpatches.patches.shared.isPatchOwned
import dev.jason.gboardpatches.patches.gboard.shared.gboardCompatibility18_8_1

private const val RESULT_CALLBACK = "Lwkc;"
private const val HELPER_CLASS =
    "Ldev/jason/gboardpatches/extension/dictationcleaner/GboardDictationCleanerRuntime;"
private const val IME_SERVICE = "Landroid/inputmethodservice/InputMethodService;"
private const val IME_HELPER = "Ldev/jason/gboardpatches/extension/ime/ImeService;"

internal const val DICTATION_CLEANER_FEATURE_MARKER =
    "dev.jason.gboardpatches.feature.dictation_cleaner"

/**
 * Offline dictation filler and stutter cleaner.
 *
 * <p>Every on-device recognizer (Soda, Jetson Lite, the parallel batch path) reports through
 * `Lwkc.k(Lbbhl)`. The result carries a list of hypotheses; a final hypothesis has its text in
 * `Lbbht.c` and its final flag in `Lbbht.d`. The hook runs at the entry of every `Lwkc`
 * implementation, before its stock body reads the text, and lets the runtime rewrite only the
 * final hypotheses in place. Partial hypotheses are left alone, so the composing text never jumps
 * between cleaned and raw.</p>
 *
 * <p>The runtime discovers the result list and hypothesis fields by shape, and fails closed when a
 * field is ambiguous, the editor is a password/private/unknown field, the cleaned text would be
 * empty, or the text is unchanged. No field name or class name beyond the stable callback
 * interface is assumed.</p>
 */
internal val gboardDictationCleanerFeatureMarkerPatch = resourcePatch(
    description = "Mark the independently selected dictation cleaner feature.",
) {
    compatibleWith(COMPATIBILITY_GBOARD)
    finalize { applyFeatureMarker(DICTATION_CLEANER_FEATURE_MARKER) }
}

internal val gboardDictationCleanerBytecodePatch = bytecodePatch(
    description = "Clean final on-device dictation results before Gboard forwards them.",
) {
    compatibleWith(gboardCompatibility18_8Release())

    execute {
        val targets = mutableListOf<MutableMethod>()
        classDefForEach { classDef ->
            if (isPatchOwned(classDef.type)) {
                return@classDefForEach
            }
            if (!classDef.interfaces.contains(RESULT_CALLBACK)) {
                return@classDefForEach
            }
            val method = classDef.methods.singleOrNull { candidate ->
                candidate.name == "k" &&
                    candidate.returnType == "V" &&
                    candidate.parameterTypes.size == 1 &&
                    candidate.parameterTypes.single().toString().startsWith("L")
            } ?: return@classDefForEach
            targets += mutableClass(classDef.type).methods.single { candidate ->
                candidate.name == method.name &&
                    candidate.returnType == method.returnType &&
                    candidate.parameterTypes == method.parameterTypes
            }
        }
        check(targets.isNotEmpty()) {
            "Gboard's recognizer result callback ($RESULT_CALLBACK->k) was not found."
        }
        for (target in targets) {
            if (target.callsCleaner()) {
                continue
            }
            val isStatic = AccessFlags.STATIC.isSet(target.accessFlags)
            val resultRegister = if (isStatic) "p0" else "p1"
            target.addInstructions(
                0,
                "invoke-static {$resultRegister}, $HELPER_CLASS->cleanResult(Ljava/lang/Object;)V",
            )
            check(target.callsCleaner()) {
                "Dictation cleaner hook was not installed on ${target.definingClass}->${target.name}."
            }
        }
        installServiceCapture()
    }
}

/**
 * The runtime needs Gboard's live InputMethodService for the EditorInfo guards and the Undo chip.
 * The shared capture patch normally provides it, but an exclusive apply selects only the cleaner,
 * so install the same two calls here as a fallback. Both sides check for an existing call, so a
 * patcher that also applies the shared capture does not end up with duplicates.
 */
private fun BytecodePatchContext.installServiceCapture() {
    val owners = mutableListOf<MutableClass>()
    classDefForEach { classDef ->
        if (isPatchOwned(classDef.type)) {
            return@classDefForEach
        }
        if (classDef.superclass == IME_SERVICE &&
            classDef.methods.any { it.name == "onCreate" && it.returnType == "V" && it.parameterTypes.isEmpty() } &&
            classDef.methods.any { it.name == "onDestroy" && it.returnType == "V" && it.parameterTypes.isEmpty() }
        ) {
            owners += mutableClass(classDef.type)
        }
    }
    check(owners.size == 1) {
        "Expected exactly one Gboard InputMethodService, found ${owners.map { it.type }}."
    }
    val owner = owners.single()
    val create = owner.methods.single {
        it.name == "onCreate" && it.returnType == "V" && it.parameterTypes.isEmpty()
    }
    if (!create.callsIme("setService")) {
        create.addInstructions(
            0,
            "invoke-static {p0}, $IME_HELPER->setService($IME_SERVICE)V",
        )
    }
    check(create.callsIme("setService")) {
        "Dictation cleaner IME service capture was not installed."
    }
    val destroy = owner.methods.single {
        it.name == "onDestroy" && it.returnType == "V" && it.parameterTypes.isEmpty()
    }
    if (!destroy.callsIme("clearService")) {
        destroy.addInstructions(0, "invoke-static {}, $IME_HELPER->clearService()V")
    }
    check(destroy.callsIme("clearService")) {
        "Dictation cleaner IME service release was not installed."
    }
}

private fun MutableMethod.callsIme(name: String): Boolean =
    implementation?.instructions?.any { instruction ->
        val reference = (instruction as? ReferenceInstruction)?.reference as? MethodReference
        reference != null && reference.definingClass == IME_HELPER && reference.name == name
    } == true

@Suppress("unused")
val gboardDictationCleanerPatch = bytecodePatch(
    name = "Dictation filler cleaner",
    description = "Removes spoken fillers (um, uh, er, hmm and your own list) and stutters from " +
        "final offline dictation chunks, and offers a one-tap Undo chip. Partial results, " +
        "password and private fields, and unknown editors are never cleaned.",
    default = true,
) {
    compatibleWith(gboardCompatibility18_8_1())
    dependsOn(
        gboardPatchesSettingsPatch,
        gboardDictationCleanerFeatureMarkerPatch,
        gboardDictationCleanerBytecodePatch,
    )
}

private fun MutableMethod.callsCleaner(): Boolean =
    implementation?.instructions?.any { instruction ->
        val reference = (instruction as? ReferenceInstruction)?.reference as? MethodReference
        reference != null &&
            reference.definingClass == HELPER_CLASS &&
            reference.name == "cleanResult"
    } == true

