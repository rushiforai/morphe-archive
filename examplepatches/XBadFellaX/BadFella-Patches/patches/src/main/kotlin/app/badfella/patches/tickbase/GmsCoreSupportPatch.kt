package app.badfella.patches.tickbase

import app.badfella.patches.util.DEFAULT_GMS_CORE_VENDOR
import app.badfella.patches.util.LEGACY_GMS_CORE_VENDOR
import app.badfella.patches.util.gmsCoreResourcePatch
import app.badfella.patches.util.validateGmsCoreVendor
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.stringOption
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference

/** Play services version from which clients expect APIs that GmsCore doesn't implement. */
private const val GMS_CORE_MAX_APK_VERSION = 252400000

/** Every Play services package, action and permission that Tickbase 1.6.3 refers to and MicroG renames. */
private val GMS_STRINGS = listOf(
    "com.google.android.gms",
    "com.google.android.c2dm.intent.RECEIVE",
    "com.google.android.c2dm.intent.REGISTER",
    "com.google.android.c2dm.intent.REGISTRATION",
    "com.google.android.c2dm.permission.SEND",
    "com.google.android.gms.ads.identifier.service.START",
    "com.google.android.gms.auth.blockstore.service.START",
    "com.google.android.gms.chimera",
    "com.google.android.gms.common.telemetry.service.START",
    "com.google.android.gms.signin.service.START",
    "com.google.iid.TOKEN_REQUEST",
)

/** Tickbase signs in to Google through the browser, so only push notifications need Play services. */
@Suppress("unused")
val tickbaseGmsCoreSupportPatch = bytecodePatch(
    name = "Tickbase GmsCore support",
    description = "Routes push notifications through Morphe MicroG (or legacy microG RE) instead of Google Play services. Requires MicroG installed. Google sign-in opens in the browser and works without this patch. Includes Restore notifications.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_TICKBASE)

    val gmsCoreVendor = stringOption(
        key = "gmsCoreVendor",
        default = DEFAULT_GMS_CORE_VENDOR,
        values = mapOf(
            "Morphe MicroG 8.0+ (app.morphe.android.gms)" to DEFAULT_GMS_CORE_VENDOR,
            "MicroG RE / ReVanced GmsCore (app.revanced.android.gms)" to LEGACY_GMS_CORE_VENDOR,
        ),
        title = "GmsCore vendor namespace",
        description = "Package prefix of the MicroG provider to route Google Play services calls to.",
        required = true,
    )

    dependsOn(
        tickbaseRestoreNotificationsPatch,
        gmsCoreResourcePatch(TICKBASE_PACKAGE, TICKBASE_CERT_SHA1.lowercase()) { gmsCoreVendor.value },
    )

    execute {
        val vendor = validateGmsCoreVendor(gmsCoreVendor.value)
        val classes = GMS_STRINGS.flatMap { string ->
            classDefByStrings(string).ifEmpty { throw PatchException("Play services string not found: $string") }
        }.distinctBy { it.type }
        replaceStrings(classes) { if (it in GMS_STRINGS) it.replaceFirst("com.google", vendor) else null }

        // Skip Google's signature and version checks, which MicroG can't pass.
        val availabilityCheck = classDefByStrings("Google Play services out of date for ").singleOrNull()
            ?.let { mutableClassDefBy(it) }
            ?.methods?.singleOrNull {
                it.returnType == "I" &&
                    it.parameterTypes.map(CharSequence::toString) == listOf("Landroid/content/Context;", "I")
            } ?: throw PatchException("Google Play services availability check not found")
        val minVersion = if (AccessFlags.STATIC.isSet(availabilityCheck.accessFlags)) "p1" else "p2"
        availabilityCheck.addInstructions(
            0,
            """
                const v0, $GMS_CORE_MAX_APK_VERSION
                if-ge $minVersion, v0, :too_old
                const/4 v0, 0x0
                return v0
                :too_old
                const/4 v0, 0x2
                return v0
            """,
        )
    }
}

private fun BytecodePatchContext.replaceStrings(classes: List<ClassDef>, replacement: (String) -> String?) {
    classes.forEach { classDef ->
        mutableClassDefBy(classDef).methods.forEach { method ->
            val instructions = method.implementation?.instructions?.toList() ?: return@forEach
            instructions.withIndex().forEach { (index, instruction) ->
                val to = instruction.stringConstant()?.let(replacement) ?: return@forEach
                val register = (instruction as OneRegisterInstruction).registerA
                val opcode = if (instruction.opcode == Opcode.CONST_STRING_JUMBO) "const-string/jumbo" else "const-string"
                method.replaceInstruction(index, "$opcode v$register, \"$to\"")
            }
        }
    }
}

private fun Instruction.stringConstant(): String? =
    if (opcode == Opcode.CONST_STRING || opcode == Opcode.CONST_STRING_JUMBO) {
        ((this as ReferenceInstruction).reference as StringReference).string
    } else null
