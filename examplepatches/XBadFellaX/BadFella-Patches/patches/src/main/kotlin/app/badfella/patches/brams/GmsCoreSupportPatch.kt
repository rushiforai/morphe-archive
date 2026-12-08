/*
 * The lists of GmsCore permissions, intent actions and content provider authorities, and the approach of
 * redirecting them, come from Morphe's GmsCore support patch (GPLv3):
 * https://github.com/MorpheApp/morphe-patches/blob/main/patches/src/main/kotlin/app/morphe/patches/shared/misc/gms/GmsCoreSupportPatch.kt
 */

package app.badfella.patches.brams

import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import org.w3c.dom.Element

private const val GMS_CORE_VENDOR = "app.revanced"
private const val BRAMS_PACKAGE = "com.adrienmaciel.bramskeyboard"
private const val BRAMS_SIGNATURE = "acc5d3dddb04cb2bc790df16f4a5683c41d8108f"
private const val GMS_CORE_MAX_APK_VERSION = 252400000

private val gmsCoreSupportResourcePatch = resourcePatch {
    execute {
        val manifest = get("AndroidManifest.xml")
        manifest.writeText(manifest.readText().replace("com.google.android.c2dm", "$GMS_CORE_VENDOR.android.c2dm"))

        document("AndroidManifest.xml").use { document ->
            val root = document.documentElement
            val application = document.getElementsByTagName("application").item(0) as Element
            fun Element.add(tag: String, vararg attributes: Pair<String, String>) {
                appendChild(document.createElement(tag).also { child ->
                    attributes.forEach { (name, value) -> child.setAttribute(name, value) }
                })
            }
            application.add(
                "meta-data",
                "android:name" to "$GMS_CORE_VENDOR.android.gms.SPOOFED_PACKAGE_NAME",
                "android:value" to BRAMS_PACKAGE,
            )
            application.add(
                "meta-data",
                "android:name" to "$GMS_CORE_VENDOR.android.gms.SPOOFED_PACKAGE_SIGNATURE",
                "android:value" to BRAMS_SIGNATURE,
            )
            application.add(
                "meta-data",
                "android:name" to "app.revanced.MICROG_PACKAGE_NAME",
                "android:value" to "$GMS_CORE_VENDOR.android.gms",
            )
            val queries = document.getElementsByTagName("queries").item(0) as? Element
                ?: document.createElement("queries").also { root.insertBefore(it, application) }
            queries.add("package", "android:name" to "$GMS_CORE_VENDOR.android.gms")
        }
    }
}

@Suppress("unused")
val bramsGmsCoreSupportPatch = bytecodePatch(
    name = "Brams Keyboard GmsCore support",
    description = "Routes Google sign-in and Firebase Auth through microG RE instead of Google Play services. Requires microG RE installed.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_BRAMS)
    dependsOn(gmsCoreSupportResourcePatch)

    execute {
        val replacements = buildMap {
            put("com.google", GMS_CORE_VENDOR)
            put("com.google.android.gms", "$GMS_CORE_VENDOR.android.gms")
            (Constants.PERMISSIONS + Constants.ACTIONS + Constants.AUTHORITIES).forEach {
                put(it, it.replace("com.google", GMS_CORE_VENDOR))
            }
        }
        fun replacement(string: String): String? = replacements[string]
            ?: Constants.AUTHORITIES.firstOrNull { string.startsWith("content://$it") }?.let {
                string.replace("content://$it", "content://${it.replace("com.google", GMS_CORE_VENDOR)}")
            }

        val targetClasses = (replacements.keys.flatMap { classDefByStrings(it) } +
            Constants.AUTHORITIES.flatMap { classDefByStrings("content://$it", StringComparisonType.STARTS_WITH) })
            .distinctBy { it.type }
        if (replaceStrings(targetClasses, ::replacement) == 0) {
            throw PatchException("No Google Play services strings found")
        }

        // Patch GooglePlayServicesUtilLight (resolved by string anchor for R8 resilience).
        val utilClass = classDefByStrings("Google Play services out of date for ").singleOrNull()
            ?: throw PatchException("GooglePlayServicesUtilLight not found")
        mutableClassDefBy(utilClass).methods.forEach { method ->
            val params = method.parameterTypes.map { it.toString() }
            val versionReg = if (AccessFlags.STATIC.isSet(method.accessFlags)) "p1" else "p2"
            if (params == listOf("Landroid/content/Context;", "I") && method.returnType == "I") {
                method.addInstructions(
                    0,
                    """
                        const v0, $GMS_CORE_MAX_APK_VERSION
                        if-ge $versionReg, v0, :too_old
                        const/4 v0, 0x0
                        return v0
                        :too_old
                        const/4 v0, 0x2
                        return v0
                    """
                )
            } else if (params == listOf("Landroid/content/Context;", "I") && method.returnType == "V") {
                method.addInstructions(0, "return-void")
            }
        }

        // Patch CredentialProviderFactory (resolved by string anchor for R8 resilience).
        val credFactory = classDefByStrings("Only one active OEM CredentialProvider allowed").singleOrNull()
            ?: throw PatchException("CredentialProviderFactory not found")
        val mutableCredFactory = mutableClassDefBy(credFactory)
        val closedSourceMethod = mutableCredFactory.methods.singleOrNull { method ->
            method.parameterTypes.isEmpty() &&
                method.implementation?.instructions?.any { insn ->
                    ((insn as? ReferenceInstruction)?.reference as? StringReference)?.string ==
                        "Only one active OEM CredentialProvider allowed"
                } == true
        } ?: throw PatchException("CredentialProviderFactory.tryCreateClosedSourceProviderFromManifest not found")

        val bestProviderMethod = mutableCredFactory.methods.singleOrNull { method ->
            method.implementation?.instructions?.any { insn ->
                ((insn as? ReferenceInstruction)?.reference as? StringReference)?.string ==
                    "androidx.credentials.TYPE_CLEAR_RESTORE_CREDENTIAL"
            } == true
        } ?: throw PatchException("CredentialProviderFactory.getBestAvailableProvider\$default not found")

        bestProviderMethod.addInstructions(
            0,
            """
                invoke-virtual { p0 }, ${closedSourceMethod.definingClass}->${closedSourceMethod.name}()${closedSourceMethod.returnType}
                move-result-object v0
                return-object v0
            """
        )
    }
}

private fun BytecodePatchContext.replaceStrings(classes: List<ClassDef>, replacement: (String) -> String?): Int {
    var replaced = 0
    classes.forEach { classDef ->
        mutableClassDefBy(classDef).methods.forEach { method ->
            val instructions = method.implementation?.instructions?.toList() ?: return@forEach
            instructions.withIndex().forEach { (index, instruction) ->
                val to = instruction.stringConstant()?.let(replacement) ?: return@forEach
                val register = (instruction as OneRegisterInstruction).registerA
                val opcode = if (instruction.opcode == Opcode.CONST_STRING_JUMBO) "const-string/jumbo" else "const-string"
                method.replaceInstruction(index, "$opcode v$register, \"$to\"")
                replaced++
            }
        }
    }
    return replaced
}

private fun Instruction.stringConstant(): String? =
    if (opcode == Opcode.CONST_STRING || opcode == Opcode.CONST_STRING_JUMBO) {
        ((this as ReferenceInstruction).reference as StringReference).string
    } else null

private object Constants {
    val PERMISSIONS = setOf(
        "com.google.android.c2dm.permission.RECEIVE",
        "com.google.android.c2dm.permission.SEND",
        "com.google.android.gms.auth.api.phone.permission.SEND",
        "com.google.android.gms.permission.AD_ID",
        "com.google.android.gms.permission.AD_ID_NOTIFICATION",
        "com.google.android.googleapps.permission.GOOGLE_AUTH",
        "com.google.android.googleapps.permission.GOOGLE_AUTH.cp",
        "com.google.android.googleapps.permission.GOOGLE_AUTH.local",
        "com.google.android.googleapps.permission.GOOGLE_AUTH.mail",
        "com.google.android.googleapps.permission.GOOGLE_AUTH.writely",
        "com.google.android.gtalkservice.permission.GTALK_SERVICE",
        "com.google.android.providers.gsf.permission.READ_GSERVICES",
    )

    val ACTIONS = setOf(
        "com.google.android.c2dm.intent.RECEIVE",
        "com.google.android.c2dm.intent.REGISTER",
        "com.google.android.c2dm.intent.REGISTRATION",
        "com.google.android.c2dm.intent.UNREGISTER",
        "com.google.android.gms.accounts.ACCOUNT_SERVICE",
        "com.google.android.gms.auth.account.authapi.START",
        "com.google.android.gms.auth.account.data.service.START",
        "com.google.android.gms.auth.api.credentials.PICKER",
        "com.google.android.gms.auth.api.credentials.service.START",
        "com.google.android.gms.auth.api.identity.service.authorization.START",
        "com.google.android.gms.auth.api.identity.service.credentialsaving.START",
        "com.google.android.gms.auth.api.identity.service.signin.START",
        "com.google.android.gms.auth.api.signin.service.START",
        "com.google.android.gms.auth.be.appcert.AppCertService",
        "com.google.android.gms.auth.blockstore.service.START",
        "com.google.android.gms.auth.config.service.START",
        "com.google.android.gms.auth.GOOGLE_SIGN_IN",
        "com.google.android.gms.auth.login.LOGIN",
        "com.google.android.gms.auth.service.START",
        "com.google.android.gms.common.account.CHOOSE_ACCOUNT",
        "com.google.android.gms.common.service.START",
        "com.google.android.gms.common.telemetry.service.START",
        "com.google.android.gms.credential.manager.service.firstparty.START",
        "com.google.android.gms.droidguard.service.INIT",
        "com.google.android.gms.droidguard.service.PING",
        "com.google.android.gms.droidguard.service.START",
        "com.google.android.gms.fido.fido2.privileged.START",
        "com.google.android.gms.fido.fido2.regular.START",
        "com.google.android.gms.fido.fido2.zeroparty.START",
        "com.google.android.gms.fonts.service.START",
        "com.google.android.gms.phenotype.service.START",
        "com.google.android.gms.playlog.service.START",
        "com.google.android.gms.pseudonymous.service.START",
        "com.google.android.gms.safetynet.service.START",
        "com.google.android.gms.signin.service.START",
        "com.google.iid.TOKEN_REQUEST",
    )

    val AUTHORITIES = setOf(
        "com.google.android.gms.auth.accounts",
        "com.google.android.gms.chimera",
        "com.google.android.gms.fonts",
        "com.google.android.gms.phenotype",
        "com.google.android.gsf.gservices",
        "com.google.android.gsf.subscribedfeeds",
        "com.google.settings",
    )
}
