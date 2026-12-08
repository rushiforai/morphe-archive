package app.fbpatches.patches.facebook.coexist

import app.fbpatches.patches.facebook.shared.EXTENSION_CLASSES
import app.fbpatches.patches.facebook.shared.EXTENSION_PACKAGE
import app.fbpatches.patches.facebook.shared.extensionPatch
import app.fbpatches.patches.facebook.shared.holdsString
import app.fbpatches.patches.facebook.shared.mutableMethodOf
import app.fbpatches.patches.facebook.shared.patchLog
import app.fbpatches.patches.facebook.shared.requireLocals
import app.fbpatches.patches.facebook.shared.singleOrPatchException
import app.fbpatches.patches.shared.Constants.COMPATIBILITY_FACEBOOK
import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

private const val LINK_PATCH = "Fix internal links after re-signing"
private const val ALL_PACKAGES_WILDCARD = "*|all_packages|*"
private const val CALLER_UID_KEY = "caller_uid"
private const val IS_APP_IDENTITY_TRUSTED = "isAppIdentityTrusted"
private const val SET = "Ljava/util/Set;"
private const val MAP = "Ljava/util/Map;"
private const val LIST = "Ljava/util/List;"
private const val TRUSTED_SELF_CALL =
    "$EXTENSION_PACKAGE/coexist/TrustedAppSelf;->isTrustedSelf($SET$MAP$LIST$SET)Z"

/**
 * Resolves a distinct field read of [opcode] matching [predicate] across [instructions].
 */
private fun singleReadField(
    instructions: Iterable<Instruction>,
    opcode: Opcode,
    contract: String,
    predicate: (FieldReference) -> Boolean,
): FieldReference = instructions
    .filter { it.opcode == opcode }
    .mapNotNull { (it as? ReferenceInstruction)?.reference as? FieldReference }
    .filter(predicate)
    .distinctBy { "${it.definingClass}->${it.name}:${it.type}" }
    .singleOrPatchException("$LINK_PATCH: $contract")

/**
 * Lets Meta's TrustedApp family checks accept this re-signed app itself (`Process.myUid()`),
 * fixing internal Bloks deep links (including saved Marketplace listings) that silently fail
 * when `FamilyIntentScope` rejects the app's own re-signed certificate.
 */
@Suppress("unused")
val fixInternalLinksPatch = bytecodePatch(
    name = LINK_PATCH,
    description = "Lets Facebook's family trust checks accept this re-signed app itself, fixing internal Bloks links such as saved Marketplace listings that silently fail to open.",
    default = true,
) {
    dependsOn(extensionPatch)
    compatibleWith(COMPATIBILITY_FACEBOOK)

    execute {
        val wildcardOwners = classDefByStrings(ALL_PACKAGES_WILDCARD, StringComparisonType.EQUALS)
            .filterNot { it.type.startsWith(EXTENSION_CLASSES) }

        val trustedMethod = wildcardOwners
            .flatMap { it.methods }
            .filter { method ->
                method.name == IS_APP_IDENTITY_TRUSTED &&
                    !AccessFlags.STATIC.isSet(method.accessFlags) &&
                    method.returnType == "Z" &&
                    method.parameterTypes.size == 2 &&
                    method.parameterTypes[0].toString().startsWith("L") &&
                    method.parameterTypes[1].toString() == "Z" &&
                    method.implementation != null
            }
            .singleOrPatchException("$LINK_PATCH: $IS_APP_IDENTITY_TRUSTED on a class holding \"$ALL_PACKAGES_WILDCARD\"")

        val trustedAppType = trustedMethod.definingClass
        val appIdentityType = trustedMethod.parameterTypes[0].toString()
        val trustedInstructions = trustedMethod.implementation?.instructions?.toList()
            ?: throw PatchException("$LINK_PATCH: $trustedAppType->$IS_APP_IDENTITY_TRUSTED has no body")

        val allPkgCertsField = singleReadField(
            trustedInstructions,
            Opcode.IGET_OBJECT,
            "Set field read in $trustedAppType->$IS_APP_IDENTITY_TRUSTED",
        ) { it.definingClass == trustedAppType && it.type == SET }

        val perPkgCertsField = singleReadField(
            trustedInstructions,
            Opcode.IGET_OBJECT,
            "Map field read in $trustedAppType->$IS_APP_IDENTITY_TRUSTED",
        ) { it.definingClass == trustedAppType && it.type == MAP }

        val pkgNamesField = singleReadField(
            trustedInstructions,
            Opcode.IGET_OBJECT,
            "List field read on $appIdentityType in $trustedAppType->$IS_APP_IDENTITY_TRUSTED",
        ) { it.definingClass == appIdentityType && it.type == LIST }

        val appIdentityClass = classDefByOrNull(appIdentityType)
            ?: throw PatchException("$LINK_PATCH: missing AppIdentity class $appIdentityType")
        val callerUidMethod = appIdentityClass.methods
            .filter { holdsString(it, CALLER_UID_KEY) }
            .singleOrPatchException("$LINK_PATCH: method holding \"$CALLER_UID_KEY\" on $appIdentityType")
        val callerUidInstructions = callerUidMethod.implementation?.instructions?.toList()
            ?: throw PatchException("$LINK_PATCH: $appIdentityType->${callerUidMethod.name} has no body")
        val uidField = singleReadField(
            callerUidInstructions,
            Opcode.IGET,
            "int uid field read in $appIdentityType->${callerUidMethod.name}",
        ) { it.definingClass == appIdentityType && it.type == "I" }

        val familyFactory = wildcardOwners
            .flatMap { it.methods }
            .filter { method ->
                AccessFlags.STATIC.isSet(method.accessFlags) &&
                    method.parameterTypes.isEmpty() &&
                    method.returnType == trustedAppType &&
                    method.implementation != null &&
                    holdsString(method, ALL_PACKAGES_WILDCARD)
            }
            .singleOrPatchException("$LINK_PATCH: static family TrustedApp factory returning $trustedAppType")

        val familyFactoryInstructions = familyFactory.implementation?.instructions?.toList()
            ?: throw PatchException("$LINK_PATCH: ${familyFactory.definingClass}->${familyFactory.name} has no body")
        val familyCertsField = singleReadField(
            familyFactoryInstructions,
            Opcode.SGET_OBJECT,
            "static Set field read in ${familyFactory.definingClass}->${familyFactory.name}",
        ) { it.type == SET }

        val mutableTrusted = mutableMethodOf(trustedMethod)
        mutableTrusted.requireLocals(LINK_PATCH, 5)
        mutableTrusted.addInstructionsWithLabels(
            0,
            """
                move-object/from16 v4, p1
                if-eqz v4, :original
                iget v0, v4, ${uidField.definingClass}->${uidField.name}:${uidField.type}
                invoke-static {}, Landroid/os/Process;->myUid()I
                move-result v1
                if-ne v0, v1, :original
                move-object/from16 v3, p0
                iget-object v0, v3, ${allPkgCertsField.definingClass}->${allPkgCertsField.name}:${allPkgCertsField.type}
                iget-object v1, v3, ${perPkgCertsField.definingClass}->${perPkgCertsField.name}:${perPkgCertsField.type}
                iget-object v2, v4, ${pkgNamesField.definingClass}->${pkgNamesField.name}:${pkgNamesField.type}
                sget-object v3, ${familyCertsField.definingClass}->${familyCertsField.name}:${familyCertsField.type}
                invoke-static { v0, v1, v2, v3 }, $TRUSTED_SELF_CALL
                move-result v0
                if-eqz v0, :original
                const/4 v0, 0x1
                return v0
            """,
            ExternalLabel("original", mutableTrusted.getInstruction(0)),
        )

        patchLog.info(
            "$LINK_PATCH: hooked $trustedAppType->$IS_APP_IDENTITY_TRUSTED " +
                "(uid=$uidField, allCerts=$allPkgCertsField, perPkg=$perPkgCertsField, " +
                "pkgs=$pkgNamesField, familyCerts=$familyCertsField)",
        )
    }
}
