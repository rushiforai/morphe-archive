package app.template.patches.fishingpoints.misc.ads

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.returnEarly
import app.template.patches.shared.Constants.COMPATIBILITY_FISHINGPOINTS
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

private const val ACTIVITY = "Landroid/app/Activity;"
private const val FUNCTION1 = "Lkotlin/jvm/functions/Function1;"
private const val CONTINUATION = "Lkotlin/coroutines/Continuation;"
private const val HANDLER_POST_DELAYED = "Landroid/os/Handler;->postDelayed"

private fun Method.calls(): List<MethodReference> = implementation?.instructions?.toList().orEmpty().mapNotNull {
    (it as? ReferenceInstruction)?.reference as? MethodReference
}

private fun MethodReference.key() = "$definingClass->$name"

/**
 * The ad manager (4.8.3: ue) asks for ad consent and then starts the Google Mobile Ads SDK; every
 * banner, native and interstitial placement waits for that SDK-initialized state and, without it,
 * logs "waiting for consent/SDK init" and hides its slot. Premium users already take this path: the
 * consent entry returns at once for them, so the SDK is never started. Here the consent entry and
 * the SDK starter both return at once, so ads never load and no consent form for ads is shown,
 * without unlocking anything else. MobileAds itself is left alone (rule 9): nothing calls it.
 */
@Suppress("unused")
val disableAdsPatch = bytecodePatch(
    name = "Disable ads",
    description = "Removes all ads.",
) {
    compatibleWith(COMPATIBILITY_FISHINGPOINTS)

    execute {
        // 1. The ad manager is the owner of the SDK-init coroutine (the outer instance its
        // constructor takes besides the Continuation).
        val coroutine = AdsSdkInitCoroutineFingerprint.classDef
        val managerTypes = coroutine.methods
            .filter { it.name == "<init>" }
            .flatMap { ctor -> ctor.parameterTypes.map(CharSequence::toString).filter { it.startsWith("L") && it != CONTINUATION } }
            .distinct()
        val managerType = managerTypes.singleOrNull()
            ?: throw PatchException("Disable ads: expected one outer type on ${coroutine.type}, found $managerTypes")
        val manager = mutableClassDefBy(managerType)

        // 2. The SDK starter: the no-arg void that schedules the 60 s init timeout and launches the
        // init coroutine. It is the only path to the SDK-initialized state the placements wait for.
        val starters = manager.methods.filter { method ->
            method.returnType == "V" && method.parameterTypes.isEmpty() && method.implementation != null &&
                method.calls().any { it.key() == HANDLER_POST_DELAYED } &&
                method.implementation!!.instructions.any { insn ->
                    insn.opcode == Opcode.NEW_INSTANCE &&
                        ((insn as ReferenceInstruction).reference as TypeReference).type == coroutine.type
                }
        }
        val starter = starters.singleOrNull()
            ?: throw PatchException("Disable ads: expected one SDK starter on $managerType, found ${starters.map { it.name }}")

        // 3. The consent entry (Activity)V: it calls the consent manager's (Activity, Function1)V,
        // which runs UMP requestConsentInfoUpdate, and starts the SDK from the consent callback.
        val consentEntries = manager.methods.filter { method ->
            method.returnType == "V" && method.implementation != null &&
                method.parameterTypes.map(CharSequence::toString) == listOf(ACTIVITY) &&
                method.calls().any { call ->
                    call.returnType == "V" &&
                        call.parameterTypes.map(CharSequence::toString) == listOf(ACTIVITY, FUNCTION1) &&
                        classDefByOrNull(call.definingClass)?.methods?.any { target ->
                            target.name == call.name && target.parameterTypes.map(CharSequence::toString) == listOf(ACTIVITY, FUNCTION1) &&
                                target.calls().any { it.name == "requestConsentInfoUpdate" }
                        } == true
                }
        }
        val consentEntry = consentEntries.singleOrNull()
            ?: throw PatchException("Disable ads: expected one consent entry on $managerType, found ${consentEntries.map { it.name }}")

        consentEntry.returnEarly()
        starter.returnEarly()

        // 4. Audience Network's auto-init provider no longer starts the Facebook ads SDK (its ads are
        // only requested after the SDK-initialized state above, so it would have nothing to serve).
        AudienceNetworkProviderFingerprint.method.returnEarly(false)
    }
}
