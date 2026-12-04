package app.ru_apps.yandex.mail

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.privacy.patches.vpn.appInterfaceHash
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.util.ReferenceUtil

internal data class MailAdResultGuard(
    val descriptor: String,
    val size: Int,
    val sha256: String,
    val booleanReturns: List<Int>,
)

internal fun Method.prepareMailAdResults(spec: MailAdResultGuard): List<Pair<Int, Int>> {
    require(ReferenceUtil.getMethodDescriptor(this) == spec.descriptor) { "Mail ad method identity changed" }
    require(implementation?.instructions?.count() == spec.size) { "Mail ad method size changed" }
    require(appInterfaceHash(0, spec.size - 1) == spec.sha256) {
        "Mail ad fingerprint changed for ${spec.descriptor}; refusing an unverified build"
    }
    val code = implementation!!.instructions.toList()
    return spec.booleanReturns.map { index ->
        val instruction = code[index]
        require(instruction.opcode == Opcode.RETURN_OBJECT) { "Mail ad Boolean result changed" }
        index to (instruction as OneRegisterInstruction).registerA
    }
}

internal fun MutableMethod.disableMailAdResults(edits: List<Pair<Int, Int>>) {
    edits.sortedByDescending { it.first }.forEach { (index, register) ->
        // Replace the return at its original location, then append the return.
        // Existing incoming branch labels must land on the constant assignment,
        // including the immediate completion branch of the suspend DAO call.
        replaceInstruction(index, "sget-object v$register, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;")
        addInstructions(index + 1, "return-object v$register")
    }
}

private val mailAdResults = listOf(
    MailAdResultGuard(
        "Lcom/yandex/mail/ads/availability/usecase/b;->b(Lkotlin/coroutines/jvm/internal/ContinuationImpl;)Ljava/lang/Object;",
        67, "061c77953b085d6705016a482af66691f96ae9251ccaa920c98be63c70792c7f",
        // Normal Boolean results only. The COROUTINE_SUSPENDED return at 59 and
        // the unreachable return after the illegal-state throw at 28 are intact.
        listOf(30, 53, 66),
    ),
    MailAdResultGuard(
        "Lcom/yandex/mail/ads/availability/usecase/IsAdEnabledUseCase\$getIsAdEnabledFlow\$1;->invokeSuspend(Ljava/lang/Object;)Ljava/lang/Object;",
        20, "eacbe2d6a3671769b3628cfa0b635c6271f92fe9da54c383608b6241fab3c218",
        listOf(15),
    ),
)

@Suppress("unused")
val disableYandexMailAdsPatch = bytecodePatch(
    name = "Disable Yandex Mail ad availability",
    description = "Disables the verified final ad-availability results and their Flow in Mail 9.33.0. " +
        "Preserves suspension, errors and ordinary provider cleanup; leaves billing and account " +
        "entitlements unchanged. Exact method fingerprints; experimental until device testing.",
    default = false,
) {
    compatibleWith(Compatibility(
        packageName = "ru.yandex.mail", name = "Yandex Mail",
        targets = listOf(AppTarget(version = "9.33.0", versionCode = 127238, minSdk = 26, isExperimental = true)),
    ))
    execute {
        require(packageMetadata.packageName == "ru.yandex.mail" &&
            packageMetadata.versionName == "9.33.0" && packageMetadata.versionCode == "127238") {
            "Unsupported Mail version for the verified ad-availability profile"
        }
        val prepared = mailAdResults.map { spec ->
            val clazz = classDefByOrNull(spec.descriptor.substringBefore("->"))
                ?: throw PatchException("Mail ad availability class is missing")
            val method = clazz.methods.singleOrNull { ReferenceUtil.getMethodDescriptor(it) == spec.descriptor }
                ?: throw PatchException("Mail ad availability method is missing or ambiguous")
            Triple(clazz, spec, method.prepareMailAdResults(spec))
        }
        prepared.forEach { (clazz, spec, edits) ->
            val method = mutableClassDefBy(clazz).methods.single {
                ReferenceUtil.getMethodDescriptor(it) == spec.descriptor
            }
            method.disableMailAdResults(edits)
        }
        println("Disable Yandex Mail ad availability: changed 4 normal Boolean results in 2 verified methods")
    }
}
