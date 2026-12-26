package app.badfella.patches.brams

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

internal val COMPATIBILITY_BRAMS = Compatibility(
    name = "Brams Keyboard",
    packageName = "com.adrienmaciel.bramskeyboard",
    apkFileType = ApkFileType.APKS,
    appIconColor = 0x1A1A1A,
)

private const val BRAMS_APP_TYPE = "Lcom/adrienmaciel/bramskeyboard/BramsApp;"
private const val PAIRIP_LICENSE_CLIENT = "Lcom/pairip/licensecheck/LicenseClient;"

private val pairIpTargets = listOf(
    "checkLicense" to listOf("Landroid/content/Context;"),
    "initializeLicenseCheck" to emptyList(),
    "scheduleAppShutdown" to emptyList(),
)

@Suppress("unused")
val bramsPremiumPatch = bytecodePatch(
    name = "Brams Keyboard Pro and points",
    description = "Unlocks local Brams Pass / Brams Pass One (Pro) features and max Brams Points, and neutralizes PairIP license checks. Server-side Firebase wallet/sync remains server-controlled.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_BRAMS)

    execute {
        val licenseClient = classDefByOrNull(PAIRIP_LICENSE_CLIENT)
            ?: throw PatchException("PairIP LicenseClient not found")
        neutralizePairIp(mutableClassDefBy(licenseClient))

        unlockBramsPass()
        unlockBramsPassOne()
        unlockServerPassStatus()
        unlockPointsBalance()
    }
}

private fun neutralizePairIp(classDef: app.morphe.patcher.util.proxy.mutableTypes.MutableClass) {
    val matched = mutableSetOf<String>()
    classDef.methods.forEach { method ->
        val target = pairIpTargets.firstOrNull { (name, params) ->
            name == method.name && method.parameterTypes.map { it.toString() } == params
        } ?: return@forEach
        check(method.returnType == "V") {
            "PairIP license target signature changed: ${target.first} must return void"
        }
        check(method.implementation != null) { "PairIP license target has no body: ${target.first}" }
        check(matched.add(target.first)) { "PairIP license target is ambiguous: ${target.first}" }
        method.addInstructions(0, "return-void")
    }
    check(matched.size == pairIpTargets.size) {
        "Expected ${pairIpTargets.size} PairIP edits, found ${matched.size}"
    }
}

private fun BytecodePatchContext.unlockBramsPass() {
    val appClass = classDefByOrNull(BRAMS_APP_TYPE)
        ?: throw PatchException("BramsApp not found")
    val initMethod = appClass.methods.singleOrNull { method ->
        val strings = method.implementation?.instructions
            ?.mapNotNull { ((it as? ReferenceInstruction)?.reference as? StringReference)?.string }
            ?.toSet().orEmpty()
        // Older builds read pass preferences here. Newer builds delegate those
        // reads, but still initialize the pass flag before the pass_seen flag.
        ("pass_on" in strings && "pass_until" in strings && "server_gift" in strings) ||
            ("account" in strings && "pass_seen" in strings &&
                method.parameterTypes.isEmpty() && method.returnType == "V" &&
                method.implementation!!.instructions.any { instruction ->
                    val ref = (instruction as? ReferenceInstruction)?.reference as? MethodReference
                    ref?.definingClass == "Ljava/util/concurrent/atomic/AtomicBoolean;" &&
                        ref.name == "compareAndSet" && ref.returnType == "Z" &&
                        ref.parameterTypes.map { it.toString() } == listOf("Z", "Z")
                })
    } ?: throw PatchException("BramsApp pass initializer not found")

    val passField = initMethod.implementation!!.instructions
        .takeWhile { ((it as? ReferenceInstruction)?.reference as? StringReference)?.string != "pass_seen" }
        .filter { it.opcode == Opcode.SPUT_BOOLEAN }
        .mapNotNull { (it as? ReferenceInstruction)?.reference as? FieldReference }
        .singleOrNull()
        ?: throw PatchException("Brams Pass boolean field not found")

    val holderClass = mutableClassDefBy(
        classDefByOrNull(passField.definingClass)
            ?: throw PatchException("Brams Pass holder class not found: ${passField.definingClass}")
    )
    val getter = holderClass.methods.singleOrNull { method ->
        method.parameterTypes.isEmpty() &&
            method.returnType == "Z" &&
            method.implementation?.instructions?.any { insn ->
                insn.opcode == Opcode.SGET_BOOLEAN &&
                    (insn as ReferenceInstruction).reference == passField
            } == true
    } ?: throw PatchException("Brams Pass getter method not found")

    getter.addInstructions(
        0,
        """
            const/4 v0, 0x1
            return v0
        """
    )
}

private fun BytecodePatchContext.unlockBramsPassOne() {
    val lifeGrantedClasses = classDefByStrings("life_granted")
    // Older Brams Keyboard builds (e.g. 1.5.30) predate Brams Pass One.
    if (lifeGrantedClasses.isEmpty()) return

    val targetMethod = lifeGrantedClasses.flatMap { cls ->
        mutableClassDefBy(cls).methods
    }.singleOrNull { method ->
        method.parameterTypes.map { it.toString() } == listOf("Landroid/content/Context;") &&
            method.returnType == "Z" &&
            run {
                val strings = method.implementation?.instructions
                    ?.mapNotNull { ((it as? ReferenceInstruction)?.reference as? StringReference)?.string }
                    ?.toSet().orEmpty()
                "life_granted" in strings && "life_server" in strings
            }
    } ?: throw PatchException("Brams Pass One entitlement checker not found")

    targetMethod.addInstructions(
        0,
        """
            const/4 v0, 0x1
            return v0
        """
    )
}

private fun BytecodePatchContext.unlockServerPassStatus() {
    val activeClasses = classDefByStrings("active")
    val targetMethod = activeClasses.flatMap { cls ->
        mutableClassDefBy(cls).methods
    }.singleOrNull { method ->
        method.parameterTypes.isEmpty() &&
            method.returnType == "Z" &&
            run {
                val strings = method.implementation?.instructions
                    ?.mapNotNull { ((it as? ReferenceInstruction)?.reference as? StringReference)?.string }
                    ?.toSet().orEmpty()
                "active" in strings && "grace" in strings
            }
    } ?: throw PatchException("Server pass status checker not found")

    targetMethod.addInstructions(
        0,
        """
            const/4 v0, 0x1
            return v0
        """
    )
}

private fun BytecodePatchContext.unlockPointsBalance() {
    fun isLocalPointsMethod(clsType: String, method: com.android.tools.smali.dexlib2.iface.Method): Boolean =
        method.parameterTypes.map { it.toString() } == listOf(clsType, "I", "I") &&
            method.returnType == "I" &&
            method.implementation?.instructions?.any { insn ->
                (insn as? WideLiteralInstruction)?.wideLiteral == Int.MAX_VALUE.toLong() ||
                    (insn as? NarrowLiteralInstruction)?.narrowLiteral == Int.MAX_VALUE
            } == true &&
            method.implementation?.instructions?.any { insn ->
                val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
                ref != null && ref.definingClass == clsType && ref.returnType == "J" &&
                    ref.parameterTypes.map { it.toString() } == listOf("I", "I", "I")
            } == true

    val settingsClass = classDefByStrings("theme_trial").singleOrNull { cls ->
        cls.methods.any { method -> isLocalPointsMethod(cls.type, method) }
    } ?: throw PatchException("Local points balance class not found")

    val localPointsMethod = mutableClassDefBy(settingsClass).methods.single { method ->
        isLocalPointsMethod(settingsClass.type, method)
    }
    localPointsMethod.addInstructions(
        0,
        """
            const v0, 0x7fffffff
            return v0
        """
    )

    val giftClasses = classDefByStrings("server_gift").map { it.type }.toSet()
    val walletClass = classDefByStrings("getState").singleOrNull { cls ->
        cls.methods.any { method ->
            method.implementation?.instructions?.any { insn ->
                val ref = (insn as? ReferenceInstruction)?.reference
                (ref as? StringReference)?.string == "server_gift" ||
                    // Newer builds moved the gift preference into an account helper.
                    (ref is MethodReference && ref.definingClass in giftClasses &&
                        ref.parameterTypes.map { it.toString() } == listOf("Landroid/content/Context;") &&
                        ref.returnType == "Z")
            } == true
        } && cls.methods.count { method ->
            method.parameterTypes.map { it.toString() } == listOf("Landroid/content/Context;", "I") &&
                method.returnType == "J"
        } == 2
    } ?: throw PatchException("Wallet state class not found")

    val balanceMethods = mutableClassDefBy(walletClass).methods.filter { method ->
        method.parameterTypes.map { it.toString() } == listOf("Landroid/content/Context;", "I") &&
            method.returnType == "J"
    }
    check(balanceMethods.size == 2) {
        "Expected 2 wallet balance methods, found ${balanceMethods.size}"
    }
    balanceMethods.forEach { method ->
        method.addInstructions(
            0,
            """
                const-wide/32 v0, 0x7fffffff
                return-wide v0
            """
        )
    }
}
