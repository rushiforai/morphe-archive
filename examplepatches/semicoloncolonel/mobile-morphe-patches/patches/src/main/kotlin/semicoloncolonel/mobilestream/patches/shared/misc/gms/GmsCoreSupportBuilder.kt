/*
 * Ported from Morphe's "GmsCore support" patch (GPL-3.0):
 * https://github.com/MorpheApp/morphe-patches/tree/main/patches/src/main/kotlin/app/morphe/patches/shared/misc/gms
 * with the package rename from Morphe's "Clone app".
 * Copyright 2026 Morphe. Original hard forked code:
 * https://github.com/ReVanced/revanced-patches/commit/724e6d61b2ecd868c1a9a37d465a688e83a74799
 * See the NOTICE file for the GPLv3 Section 7 terms that apply to Morphe contributions.
 * ALL CREDIT FOR THE GMSCORE SUPPORT DESIGN GOES TO MORPHE AND REVANCED.
 */

// The package rename comes from Morphe's "Clone app" patch, whose license notice follows.
/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches
 *
 * Original code hard forked from:
 * https://github.com/ReVanced/revanced-patches/blob/724e6d61b2ecd868c1a9a37d465a688e83a74799/patches/src/main/kotlin/app/revanced/patches/all/misc/packagename/ChangePackageNamePatch.kt
 *
 * File-Specific License Notice (GPLv3 Section 7 Terms)
 *
 * This file is part of the Morphe project and is licensed under
 * the GNU General Public License version 3 (GPLv3), with the Additional
 * Terms under Section 7 described in the LICENSE file.
 *
 * https://www.gnu.org/licenses/gpl-3.0.html
 *
 * Section 7b: Notice Preservation
 * -------------------------------
 * This entire comment block must be preserved in all copies,
 * distributions, and derivative works of this file, in both
 * original and modified source forms.
 *
 * Portions of this software are provided "AS IS" by the Morphe software project.
 * Any express or implied warranties, including the implied warranties of
 * merchantability and fitness for a particular purpose, are disclaimed.
 */

package semicoloncolonel.mobilestream.patches.shared.misc.gms

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.BytecodePatch
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.InstallerType
import app.morphe.patcher.patch.Option
import app.morphe.patcher.patch.PatchAvailability
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.patch.stringOption
import app.morphe.patcher.string
import app.morphe.patcher.util.matchAllMethodIndicesForEach
import app.morphe.patcher.util.returnEarly
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction21c
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableStringReference
import org.w3c.dom.Element

// The same GmsCore support as the Moviebase patch, for apps that only need
// their package name, Play signing certificate, and launcher activity filled
// in. Google sign-in, push messages, and other Play services calls go through
// GmsCore, which presents the original package name and certificate to Google.
//
// - With "Clone app" on, the app gets its own package name, and its own
//   permissions and provider authorities are renamed, so it installs beside
//   the stock app. With it off, it keeps its package name and replaces it.
// - Every Google Play services package name, permission, intent action, and
//   content provider authority points at GmsCore.
// - The manifest tells GmsCore which package name and certificate to present.
// - Apps that sign in through Credential Manager always use its Play services
//   provider, through the older Sign in with Google flow that GmsCore answers.
// - The Play services availability checks pass, and the launcher activity asks
//   the extension to check that GmsCore is installed and may run in the
//   background.

// GoogleApiAvailabilityLight / GooglePlayServicesUtilLight
// .isGooglePlayServicesAvailable(Context, int), static or instance.
internal object AnyPlayServicesAvailableFingerprint : Fingerprint(
    returnType = "I",
    parameters = listOf("Landroid/content/Context;", "I"),
    strings = listOf("MetadataValueReader", "This should never happen."),
)

// The same method where the class keeps its name (no strings to match on).
internal object NamedPlayServicesAvailableFingerprint : Fingerprint(
    definingClass = "Lcom/google/android/gms/common/GooglePlayServicesUtilLight;",
    name = "isGooglePlayServicesAvailable",
    returnType = "I",
    parameters = listOf("Landroid/content/Context;", "I"),
)

// The same method in builds where R8 moved the manifest-check strings into a
// helper (Yahoo News 100.1.1): it still logs this message itself.
internal object ResourcesPlayServicesAvailableFingerprint : Fingerprint(
    returnType = "I",
    parameters = listOf("Landroid/content/Context;", "I"),
    strings = listOf(
        "The Google Play services resources were not found. Check your project configuration to " +
            "ensure that the resources are included.",
    ),
)

// androidx.credentials' CredentialProviderFactory.getBestAvailableProvider.
internal object AnyCredentialProviderFactoryFingerprint : Fingerprint(
    strings = listOf("androidx.credentials.TYPE_CLEAR_RESTORE_CREDENTIAL", "android.software.leanback"),
)

// The provider factory of older androidx.credentials versions
// (CredentialProviderFactory.getBestAvailableProvider without the restore
// credential type, NewsBreak 26.46.1). On Android 14 and up it returns the
// system provider without asking whether it is available. Below that, it
// loads the provider named in the manifest, which is the Play services one.
internal object LegacyCredentialProviderFactoryFingerprint : Fingerprint(
    strings = listOf("androidx.credentials.CREDENTIAL_PROVIDER_KEY"),
    custom = { method, _ ->
        method.implementation?.instructions?.any { insn ->
            insn.opcode == Opcode.SGET &&
                ((insn as ReferenceInstruction).reference as FieldReference).let {
                    it.definingClass == "Landroid/os/Build\$VERSION;" && it.name == "SDK_INT"
                }
        } == true
    },
)

// CredentialProviderPlayServicesImpl.onGetCredential, the overload that picks
// between the identitycredentials service and the older sign-in flow.
internal object AnyPlayServicesGetCredentialFingerprint : Fingerprint(
    definingClass = "Landroidx/credentials/playservices/CredentialProviderPlayServicesImpl;",
    name = "onGetCredential",
    returnType = "V",
    custom = { method, _ -> method.isAvailableOnDeviceCall() >= 0 },
)

// CredentialProviderFrameworkImpl.isAvailableOnDevice, the system Credential
// Manager provider. Its class usually keeps its log text even where R8 renamed
// it. Where R8 also removed the log text (Yahoo Finance 26.24.0), it is the
// class that holds the system android.credentials.CredentialManager.
internal object FrameworkCredentialProviderAvailableFingerprint : Fingerprint(
    name = "isAvailableOnDevice",
    returnType = "Z",
    parameters = listOf(),
    custom = { _, classDef ->
        classDef.fields.any { it.type == "Landroid/credentials/CredentialManager;" } ||
            classDef.methods.any { method ->
                method.implementation?.instructions?.any { insn ->
                    insn.opcode == Opcode.CONST_STRING &&
                        ((insn as ReferenceInstruction).reference as StringReference).string
                            .startsWith("In CredentialProviderFrameworkImpl")
                } == true
            }
    },
)

/**
 * The declared type of the parameter that the call's [register]th argument
 * register carries, or null for the receiver, the second half of a long or
 * double, or a register past the end. A non-static call passes the receiver
 * first, and a long or double takes two registers.
 */
private fun MethodReference.parameterTypeAt(register: Int, isStatic: Boolean): String? {
    var slot = if (isStatic) 0 else 1
    if (register < slot) return null
    for (type in parameterTypes) {
        val name = type.toString()
        if (slot == register) return name
        slot += if (name == "J" || name == "D") 2 else 1
        if (slot > register) return null
    }
    return null
}

private fun com.android.tools.smali.dexlib2.iface.Method.isAvailableOnDeviceCall() =
    implementation?.instructions?.indexOfFirst {
        it.opcode == Opcode.INVOKE_VIRTUAL &&
            ((it as ReferenceInstruction).reference as MethodReference).let { ref ->
                ref.name == "isAvailableOnDevice" && ref.parameterTypes.size == 1
            }
    } ?: -1

/**
 * @param appName Shown in the Clone app option.
 * @param packageName The app's package name.
 * @param clonePackageName Default package name when Clone app is on.
 * @param signature SHA-1 of the app's Play signing certificate, lowercase hex.
 * @param launcherActivity Type of the activity whose onCreate checks for GmsCore.
 * @param required Whether the app cannot sign in without it. Apps that also
 *   offer email or other sign-ins get it as an opt-in patch, because it also
 *   moves push notifications to GmsCore.
 * @param cloneSharedNames Permissions and provider authorities the app declares
 *   outside its package name, which the stock app also claims. In clone mode
 *   each gets the clone's package name added to its end, so the clone installs
 *   beside the stock app.
 */
internal fun gmsCoreSupportPatch(
    compatibility: Compatibility,
    appName: String,
    packageName: String,
    clonePackageName: String,
    signature: String,
    launcherActivity: String,
    required: Boolean = false,
    // App-specific fixes that only matter when sign-in goes through GmsCore.
    extraPatches: Set<Patch> = emptySet(),
    cloneSharedNames: Set<String> = emptySet(),
): BytecodePatch {
    lateinit var cloneApp: Option<Boolean>
    lateinit var clonePackage: Option<String>
    lateinit var microGVersion: Option<String>
    fun targetPackage() = if (cloneApp.value == false) packageName else clonePackage.value ?: clonePackageName
    // The app's own provider authorities that clone mode renames, old to new.
    val renamedAuthorities = mutableMapOf<String, String>()

    val resources = resourcePatch {
        execute {
            val target = targetPackage()
            val vendor = microGVersion.value ?: MICROG_VENDOR
            document("AndroidManifest.xml").use { document ->
                val root = document.documentElement
                root.setAttribute("package", target)

                fun Element.renameAttribute(attribute: String, rename: (String) -> String) {
                    val value = getAttribute(attribute)
                    if (value.isNotEmpty()) setAttribute(attribute, rename(value))
                }
                val ownPrefix = "$packageName."
                fun own(value: String) = if (value.startsWith(ownPrefix)) target + value.removePrefix(packageName) else value

                // The Facebook SDK's share provider is named after the Facebook
                // app ID, not the package, so the clone and the stock app would
                // both claim it and the clone would not install beside it
                // (Bumble For Friends 5.439.0). Only photo sharing to the Facebook
                // app looks it up.
                val facebookProvider = "com.facebook.app.FacebookContentProvider"
                fun ownAuthority(value: String) =
                    if (value.startsWith(facebookProvider) || value in cloneSharedNames) "$value.$target" else own(value)
                fun ownPermission(value: String) = if (value in cloneSharedNames) "$value.$target" else own(value)

                // In clone mode, the app's own permissions and authorities.
                if (target != packageName) {
                    listOf("permission", "uses-permission").forEach { tag ->
                        val nodes = document.getElementsByTagName(tag)
                        for (i in 0 until nodes.length) (nodes.item(i) as Element).renameAttribute("android:name", ::ownPermission)
                    }
                    val providers = document.getElementsByTagName("provider")
                    for (i in 0 until providers.length) {
                        listOf("android:permission", "android:readPermission", "android:writePermission").forEach { attribute ->
                            (providers.item(i) as Element).renameAttribute(attribute) {
                                if (it in cloneSharedNames) "$it.$target" else it
                            }
                        }
                        (providers.item(i) as Element).renameAttribute("android:authorities") { authorities ->
                            authorities.split(';').joinToString(";") { authority ->
                                ownAuthority(authority).also { if (it != authority) renamedAuthorities[authority] = it }
                            }
                        }
                    }
                }

                // Push messages go through GmsCore's c2dm.
                listOf("permission", "uses-permission", "action").forEach { tag ->
                    val nodes = document.getElementsByTagName(tag)
                    for (i in 0 until nodes.length) {
                        (nodes.item(i) as Element).renameAttribute("android:name") {
                            it.replace("com.google.android.c2dm", "$vendor.android.c2dm")
                        }
                    }
                }

                val application = document.getElementsByTagName("application").item(0)
                fun addMetaData(name: String, value: String) {
                    application.appendChild(
                        document.createElement("meta-data").apply {
                            setAttribute("android:name", name)
                            setAttribute("android:value", value)
                        }
                    )
                }
                addMetaData("$vendor.android.gms.SPOOFED_PACKAGE_NAME", packageName)
                addMetaData("$vendor.android.gms.SPOOFED_PACKAGE_SIGNATURE", signature)
                addMetaData("app.revanced.MICROG_PACKAGE_NAME", "$vendor.android.gms")

                val queries = document.getElementsByTagName("queries").item(0)
                    ?: document.createElement("queries").also { root.appendChild(it) }
                queries.appendChild(
                    document.createElement("package").apply { setAttribute("android:name", "$vendor.android.gms") }
                )
            }
        }
    }

    val launcherOnCreate = Fingerprint(
        definingClass = launcherActivity,
        name = "onCreate",
        returnType = "V",
        parameters = listOf("Landroid/os/Bundle;"),
    )

    return bytecodePatch(
        name = "GmsCore support",
        description = "Signs in with Google through GmsCore instead of Google Play services.",
        default = required,
    ) {
        compatibleWith(compatibility)
        category("Setup")

        // A root mount keeps the stock package name and Google's signature.
        availability { installer, _ ->
            when (installer) {
                InstallerType.MOUNT -> PatchAvailability.UNAVAILABLE
                InstallerType.STANDARD, InstallerType.SHIZUKU ->
                    if (required) PatchAvailability.REQUIRED else PatchAvailability.DISABLED
            }
        }

        cloneApp = booleanOption(
            key = "cloneApp",
            default = false,
            title = "Clone app",
            description = "Installs the patched app beside the stock app. When off, the patched app keeps " +
                "$appName's package name, and the stock app has to be uninstalled first.",
            required = true,
        )

        clonePackage = stringOption(
            key = "packageName",
            default = clonePackageName,
            values = mapOf("Default" to clonePackageName),
            title = "Package name",
            description = "Package name to install the patched app under when Clone app is on.",
            required = true,
        ) {
            it!!.matches(Regex("^[a-z]\\w*(\\.[a-z]\\w*)+$")) && it != packageName
        }

        microGVersion = microGVersionOption()

        dependsOn(resources)
        extraPatches.forEach { dependsOn(it) }

        extendWith("extensions/extension.mpe")

        execute {
            val vendor = microGVersion.value ?: MICROG_VENDOR

            // Some builds have no availability check left: R8 removes it when
            // nothing calls it (Yahoo Finance 26.22.2), and there is then
            // nothing to bypass.
            (
                AnyPlayServicesAvailableFingerprint.methodOrNull
                    ?: NamedPlayServicesAvailableFingerprint.methodOrNull
                    ?: ResourcesPlayServicesAvailableFingerprint.methodOrNull
            )?.returnEarly(0)

            fun replaceStrings(from: String, to: String) {
                string(from).matchAllMethodIndicesForEach(requireMatches = false) { index ->
                    val register = getInstruction<OneRegisterInstruction>(index).registerA
                    replaceInstruction(
                        index,
                        BuilderInstruction21c(Opcode.CONST_STRING, register, ImmutableStringReference(to)),
                    )
                }
            }

            arrayOf(
                "com.google" to vendor,
                "com.google.android.gms" to "$vendor.android.gms",
            ).forEach { (from, to) -> replaceStrings(from, to) }

            (GmsCoreConstants.PERMISSIONS + GmsCoreConstants.ACTIONS + GmsCoreConstants.AUTHORITIES).forEach {
                replaceStrings(it, it.replace("com.google", vendor))
            }

            // In clone mode, the code that names the app's own providers, such as
            // "content://com.wishabi.flipp.content.Flyer/flyers" or a bare
            // authority in a UriMatcher. Without this, the app asks for a
            // provider that no longer exists and crashes at launch (Flipp 116.0.0).
            renamedAuthorities.forEach { (from, to) ->
                replaceStrings(from, to)
                string("content://$from", StringComparisonType.STARTS_WITH).matchAllMethodIndicesForEach(
                    requireMatches = false,
                ) { index ->
                    val instruction = getInstruction<ReferenceInstruction>(index)
                    val uri = (instruction.reference as StringReference).string
                    if (uri != "content://$from" && !uri.startsWith("content://$from/")) return@matchAllMethodIndicesForEach
                    replaceInstruction(
                        index,
                        BuilderInstruction21c(
                            Opcode.CONST_STRING,
                            (instruction as OneRegisterInstruction).registerA,
                            ImmutableStringReference("content://$to" + uri.removePrefix("content://$from")),
                        ),
                    )
                }
            }

            val authorityPrefixes = GmsCoreConstants.AUTHORITIES.map { it to "content://$it" }
            string("content://", StringComparisonType.STARTS_WITH).matchAllMethodIndicesForEach(
                requireMatches = false,
            ) { index ->
                val instruction = getInstruction<ReferenceInstruction>(index)
                val uri = (instruction.reference as StringReference).string
                val (authority, prefix) = authorityPrefixes.firstOrNull { uri.startsWith(it.second) }
                    ?: return@matchAllMethodIndicesForEach
                replaceInstruction(
                    index,
                    BuilderInstruction21c(
                        Opcode.CONST_STRING,
                        (instruction as OneRegisterInstruction).registerA,
                        ImmutableStringReference(
                            uri.replace(prefix, "content://${authority.replace("com.google", vendor)}")
                        ),
                    ),
                )
            }

            // Credential Manager, where the app uses it. On Android 14 and up
            // it prefers the system provider, which reaches Google Play
            // services directly. Where R8 merged the provider choice into the
            // caller, the system provider's isAvailableOnDevice() check now
            // says no, so the Play services provider is used.
            var mergedChoice = 0
            string("android.software.leanback").matchAllMethodIndicesForEach(requireMatches = false) { _ ->
                val calls = instructions.withIndex().filter { (_, insn) ->
                    insn.opcode == Opcode.INVOKE_VIRTUAL &&
                        ((insn as ReferenceInstruction).reference as MethodReference).let { ref ->
                            ref.name == "isAvailableOnDevice" && ref.parameterTypes.isEmpty() && ref.returnType == "Z"
                        }
                }
                calls.reversed().forEach { (index, _) ->
                    if (instructions[index + 1].opcode == Opcode.MOVE_RESULT) {
                        val result = getInstruction<OneRegisterInstruction>(index + 1).registerA
                        replaceInstruction(index + 1, "const/4 v$result, 0x0")
                        mergedChoice++
                    }
                }
            }

            // Where the factory method is still separate, it always loads the
            // Play services provider.
            if (mergedChoice == 0) AnyCredentialProviderFactoryFingerprint.methodOrNull?.apply {
                val factory = parameterTypes.firstOrNull()?.toString()
                    ?: throw PatchException("Credential provider factory has no parameters")
                val loadPlayServices = AnyCredentialProviderFactoryFingerprint.classDef.methods.firstOrNull {
                    it.parameterTypes.isEmpty() && it.returnType == returnType && it.name != name
                } ?: throw PatchException("Play services provider loader not found in $factory")
                addInstructions(
                    0,
                    """
                        invoke-virtual/range { p0 .. p0 }, $factory->${loadPlayServices.name}()$returnType
                        move-result-object v0
                        return-object v0
                    """,
                )
            }
            // The oldest factory picks the system provider by Android version
            // alone. It reads Android 13 instead, so it loads the Play services
            // provider named in the manifest.
            if (AnyCredentialProviderFactoryFingerprint.methodOrNull == null) {
                LegacyCredentialProviderFactoryFingerprint.methodOrNull?.apply {
                    instructions.withIndex().filter { (_, insn) ->
                        insn.opcode == Opcode.SGET &&
                            ((insn as ReferenceInstruction).reference as FieldReference).let {
                                it.definingClass == "Landroid/os/Build\$VERSION;" && it.name == "SDK_INT"
                            }
                    }.forEach { (index, _) ->
                        val register = getInstruction<OneRegisterInstruction>(index).registerA
                        replaceInstruction(index, "const/16 v$register, 0x21")
                    }
                }
            }
            // Older androidx.credentials versions, and builds where R8 merged
            // the provider choice into getCredential without the leanback
            // check (Yahoo Finance 26.24.0), where neither of the above
            // matches: the system provider reports itself unavailable, so the
            // Play services provider is used.
            FrameworkCredentialProviderAvailableFingerprint.methodOrNull?.returnEarly(false)

            AnyPlayServicesGetCredentialFingerprint.methodOrNull?.apply {
                val call = isAvailableOnDeviceCall()
                if (instructions[call + 1].opcode != Opcode.MOVE_RESULT) {
                    throw PatchException("isAvailableOnDevice result not found")
                }
                val result = getInstruction<OneRegisterInstruction>(call + 1)
                replaceInstruction(call + 1, "const/4 v${result.registerA}, 0x0")
            }

            // Google API keys restricted to Android apps check the package and
            // the signing certificate that the app sends in X-Android-Package
            // and X-Android-Cert. GmsCore does this for calls that go through
            // it, but Firebase Auth, Firebase Installations, and Places call
            // Google's servers themselves, with the re-signed certificate, and
            // are refused ("Requests from this Android client application are
            // blocked"). NewsBreak 26.46.1 signs in with Google through
            // Firebase Auth. The headers now carry the original values.
            mapOf(
                "X-Android-Cert" to signature.uppercase(),
                "X-Android-Package" to packageName,
            ).forEach { (header, value) ->
                string(header).matchAllMethodIndicesForEach(requireMatches = false) { index ->
                    val key = getInstruction<OneRegisterInstruction>(index).registerA
                    for (call in index + 1 until instructions.size) {
                        val insn = instructions[call]
                        val registers = when (insn) {
                            is FiveRegisterInstruction -> listOf(
                                insn.registerC, insn.registerD, insn.registerE, insn.registerF, insn.registerG,
                            ).take(insn.registerCount)
                            is RegisterRangeInstruction -> (0 until insn.registerCount).map { insn.startRegister + it }
                            else -> continue
                        }
                        // dexlib2 names opcodes in smali form, such as "invoke-virtual".
                        if (!insn.opcode.name.startsWith("invoke")) continue
                        val position = registers.indexOf(key)
                        if (position < 0 || position + 1 >= registers.size) continue
                        // Only a call that takes the header's value as the next
                        // String argument, such as setRequestProperty(name, value)
                        // or header(name, value), gets the original value. gRPC's
                        // Metadata.Key.of(name, marshaller) takes a marshaller there,
                        // and a String in its place crashes Firebase In-App Messaging.
                        val target = registers[position + 1]
                        val isStatic = insn.opcode.name.startsWith("invoke-static")
                        val reference = (insn as ReferenceInstruction).reference as? MethodReference
                        // const-string reaches registers v0 to v255.
                        if (target < 256 && reference != null &&
                            reference.parameterTypeAt(position + 1, isStatic) == "Ljava/lang/String;"
                        ) {
                            addInstruction(call, "const-string v$target, \"$value\"")
                        }
                        break
                    }
                }
            }

            OriginalPackageNameFingerprint.method.returnEarly(packageName)
            GmsCoreVendorGroupIdFingerprint.method.returnEarly(vendor)

            launcherOnCreate.method.addInstruction(
                0,
                "invoke-static/range { p0 .. p0 }, $GMS_EXTENSION_CLASS->checkGmsCore(Landroid/app/Activity;)V",
            )
        }
    }
}
