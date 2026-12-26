package app.dieroboter.patches.filemanager

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import app.dieroboter.patches.shared.Constants.COMPATIBILITY_FILE_MANAGER
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import org.w3c.dom.Element

private const val GMS_PACKAGE = "com.google.android.gms"
private const val MICROG_PACKAGE = "app.morphe.android.gms"
private const val APP_PACKAGE = "com.alphainventor.filemanager"

/**
 * SHA-1 of the developer certificate that signed stock File Manager
 * 3.8.7, the fingerprint registered for its Google OAuth client.
 * Re-extract on every version bump; do not carry it forward unchecked.
 * Uppercase: Morphe MicroG 7.5.0+ compares this value case-sensitively,
 * and a lowercase value made its consent prompt repeat after Allow
 * (on-device, Dec 24, 2026).
 */
private const val ORIGINAL_CERT_SHA1 = "CF2180DFCA52C2475D4309A6DEFC51CC563E3722"

/**
 * Internal resource step for "microG support": spoofing meta-data so
 * Morphe MicroG presents this app to Google under its original package
 * name and certificate, plus a package-visibility query so the app
 * can see Morphe MicroG on Android 11+.
 */
private val microGManifestPatch = resourcePatch {
    execute {
        document("AndroidManifest.xml").use { document ->
            val application = document
                .getElementsByTagName("application")
                .item(0) as? Element
                ?: throw PatchException(
                    "microG support anchor failed: no application element " +
                        "in AndroidManifest.xml."
                )

            // Update in place if a future stock build (or a re-patch)
            // already declares the entry; appending a second meta-data
            // with the same name would leave which value wins undefined.
            fun addMetaData(name: String, value: String) {
                // Update every existing entry: if duplicates are already
                // present, leaving one stale would keep the winner
                // undefined.
                val existing = (0 until application.childNodes.length)
                    .map { application.childNodes.item(it) }
                    .filterIsInstance<Element>()
                    .filter {
                        it.tagName == "meta-data" &&
                            it.getAttribute("android:name") == name
                    }
                val targets = existing.ifEmpty {
                    listOf(document.createElement("meta-data")
                        .also { application.appendChild(it) })
                }
                for (metaData in targets) {
                    metaData.setAttribute("android:name", name)
                    metaData.setAttribute("android:value", value)
                }
            }
            addMetaData("$MICROG_PACKAGE.SPOOFED_PACKAGE_NAME", APP_PACKAGE)
            addMetaData("$MICROG_PACKAGE.SPOOFED_PACKAGE_SIGNATURE", ORIGINAL_CERT_SHA1)

            val manifest = document.documentElement
            // A manifest may carry several <queries> blocks; the package
            // entry in any of them counts, so scan them all before
            // appending a duplicate.
            val queriesBlocks = (0 until manifest.childNodes.length)
                .map { manifest.childNodes.item(it) }
                .filterIsInstance<Element>()
                .filter { it.tagName == "queries" }
            val alreadyQueried = queriesBlocks.any { queries ->
                (0 until queries.childNodes.length)
                    .map { queries.childNodes.item(it) }
                    .filterIsInstance<Element>()
                    .any {
                        it.tagName == "package" &&
                            it.getAttribute("android:name") == MICROG_PACKAGE
                    }
            }
            if (!alreadyQueried) {
                val queries = queriesBlocks.firstOrNull()
                    ?: document.createElement("queries")
                        .also { manifest.appendChild(it) }
                val microGQuery = document.createElement("package")
                microGQuery.setAttribute("android:name", MICROG_PACKAGE)
                queries.appendChild(microGQuery)
            }
        }
    }
}

/**
 * microG support (File Manager 3.8.7), opt-in.
 *
 * Google Drive sign-in requests an OAuth token through Play services,
 * which checks the app's signing certificate against the SHA-1 the
 * developer registered. A patched build is re-signed, so the check
 * fails with UNREGISTERED_ON_API_CONSOLE and Drive never connects
 * (issue #50, confirmed by logcat Dec 24, 2026). No bytecode change
 * fixes that: the check runs in the Play services process.
 *
 * This patch reroutes Play services calls to Morphe MicroG by rewriting
 * the "com.google.android.gms" package string wherever the bundled
 * GMS client libraries load it, and declares the spoofed package
 * name/signature meta-data Morphe MicroG reads to present the original
 * identity when requesting tokens. Service action strings are left
 * alone: Morphe MicroG registers the same actions under its own package,
 * and the client libraries address intents by package plus action.
 *
 * Default off, deliberately: without Morphe MicroG installed and signed
 * in, the rerouted calls have nowhere to go and sign-in breaks
 * instead of merely failing at the Drive token step. Users who do
 * not use Drive gain nothing from it.
 */
@Suppress("unused")
val microGSupportPatch = bytecodePatch(
    name = "microG support",
    description = "Routes Google Play services calls to Morphe MicroG so Google Drive " +
        "sign-in works in the re-signed build. Only enable this if Morphe MicroG is " +
        "installed and signed in to your Google account; without it, Google " +
        "sign-in will not work at all. If the consent screen repeats when " +
        "adding another Drive account, force-quit Morphe MicroG and try again.",
    default = false
) {
    compatibleWith(COMPATIBILITY_FILE_MANAGER)
    dependsOn(microGManifestPatch)

    execute {
        // Package string, account-picker and auth-service actions, and
        // the account type Morphe MicroG registers its accounts under.
        // Action strings carry the package as a prefix and Morphe MicroG
        // registers them under its own name, so they move too; the
        // first on-device test failed at the picker with the stock
        // CHOOSE_ACCOUNT action unresolved in the Morphe MicroG package.
        val replacements = mapOf(
            GMS_PACKAGE to MICROG_PACKAGE,
            "$GMS_PACKAGE.common.account.CHOOSE_ACCOUNT" to
                "$MICROG_PACKAGE.common.account.CHOOSE_ACCOUNT",
            "$GMS_PACKAGE.auth.service.START" to
                "$MICROG_PACKAGE.auth.service.START",
            "com.google" to "app.morphe"
        )
        // Counted per key: a key silently stopping matching (renamed
        // action, dropped library) must fail the patch, not ship a
        // half-rerouted build like the first picker failure.
        val replacedCounts = replacements.keys.associateWith { 0 }.toMutableMap()
        fun stringOf(instruction: com.android.tools.smali.dexlib2.iface.instruction.Instruction) =
            if (instruction.opcode == Opcode.CONST_STRING ||
                instruction.opcode == Opcode.CONST_STRING_JUMBO
            ) {
                (instruction as? ReferenceInstruction)?.reference
                    ?.let { it as? StringReference }?.string
            } else null
        // Collect candidate classes first, mutate in a second pass:
        // replacing instructions while classDefForEach is still walking
        // the class list relies on the patcher tolerating mutation
        // during iteration, which is not a contract worth depending on.
        val candidates = mutableListOf<
            Pair<com.android.tools.smali.dexlib2.iface.ClassDef, Boolean>
            >()
        classDefForEach { classDef ->
            val hasGmsString = classDef.methods.any { method ->
                method.implementation?.instructions?.any { instruction ->
                    stringOf(instruction) in replacements
                } == true
            }
            if (!hasGmsString) return@classDefForEach

            // "com.google" is only the account type in classes that
            // actually handle accounts; the same literal anywhere else
            // is not ours to rewrite. The framework Account type cannot
            // be renamed by R8, so it is a stable gate (all 8 classes
            // holding the literal in 3.8.7 reference it).
            val referencesAccount = classDef.methods.any { method ->
                method.implementation?.instructions?.any { instruction ->
                    (instruction as? ReferenceInstruction)?.reference
                        ?.toString()?.contains("Landroid/accounts/Account;") == true
                } == true
            }
            candidates += classDef to referencesAccount
        }
        // Collect every edit and validate the per-key counts before
        // mutating anything, so a failed anchor cannot leave a
        // half-rerouted build behind.
        val edits = mutableListOf<Triple<MutableMethod, Int, String>>()
        for ((classDef, referencesAccount) in candidates) {
            mutableClassDefBy(classDef).methods.forEach { method ->
                val instructions = method.implementation?.instructions ?: return@forEach
                instructions.forEachIndexed { index, instruction ->
                    val key = stringOf(instruction)
                    val replacement = replacements[key]
                    if (key != null && replacement != null &&
                        (key != "com.google" || referencesAccount)
                    ) {
                        val register =
                            (instruction as OneRegisterInstruction).registerA
                        // const-string/jumbo encodes the register in
                        // 8 bits; a method past v255 cannot be rewritten
                        // in place.
                        if (register > 255) {
                            throw PatchException(
                                "microG support anchor failed: \"$key\" load " +
                                    "register v$register exceeds const-string/jumbo " +
                                    "8-bit register encoding."
                            )
                        }
                        // Always jumbo: a plain const-string cannot
                        // encode a string-table index past 65535, and a
                        // replacement string new to the dex can land
                        // past it even when the original did not.
                        edits += Triple(
                            method,
                            index,
                            "const-string/jumbo v$register, \"$replacement\""
                        )
                        replacedCounts[key] = replacedCounts.getValue(key) + 1
                    }
                }
            }
        }
        for ((key, count) in replacedCounts) {
            if (count == 0) {
                throw PatchException(
                    "microG support anchor failed: no \"$key\" string loads replaced."
                )
            }
        }
        // The Play services availability check (GooglePlayServicesUtil,
        // ax/md/g in 3.8.7) verifies the installed GMS package's version
        // and signature; against Morphe MicroG it reports unsupported and
        // the app shows "won't run without Google Play services"
        // (on-device, Dec 24, 2026). Report success instead: Morphe MicroG
        // being present is this patch's stated precondition.
        val availabilityMethod = Fingerprint(
            returnType = "I",
            parameters = listOf("Landroid/content/Context;", "I"),
            strings = listOf("MetadataValueReader", "This should never happen.")
        ).method
        if ((availabilityMethod.implementation?.registerCount ?: 0) < 1) {
            throw PatchException(
                "microG support anchor failed: availability check has no v0 register."
            )
        }
        // The app resolves a picked account name by scanning
        // AccountManager.getAccountsByType (ax/mg/a in 3.8.7). Since
        // Android 8 the authenticator controls account visibility, and
        // Morphe MicroG grants it only after its first token, so the scan
        // returns nothing and the app reports "Could not access
        // account information" before any token is requested
        // (on-device, Dec 24, 2026). Construct the Account directly
        // from the name; the scan only ever turned a name into one.
        // A null/empty name keeps the original behavior of returning
        // null (Account's constructor rejects empty names). The branch
        // targets the construct block through an ExternalLabel, tail
        // inserted first: in-text labels in inserted blocks have
        // assembled to wrong targets with this patcher.
        val accountMethod = Fingerprint(
            definingClass = "Lax/mg/a;",
            name = "a",
            returnType = "Landroid/accounts/Account;",
            parameters = listOf("Ljava/lang/String;")
        ).method
        if (AccessFlags.STATIC.isSet(accountMethod.accessFlags)) {
            throw PatchException(
                "microG support anchor failed: ax/mg/a->a is unexpectedly static."
            )
        }
        val accountImpl = accountMethod.implementation
            ?: throw PatchException(
                "microG support anchor failed: ax/mg/a->a has no implementation."
            )
        // p0 (this) and p1 (name) are the last two registers; the
        // inserted block needs v0/v1 as true locals, not aliases.
        // The inserted invokes encode registers in 4 bits (v0..v15), so
        // p1 must stay within that range; a larger method would need
        // range forms instead.
        if (accountImpl.registerCount > 16) {
            throw PatchException(
                "microG support anchor failed: ax/mg/a->a registerCount " +
                    "${accountImpl.registerCount} exceeds 4-bit register encoding."
            )
        }
        if (accountImpl.registerCount - 2 < 2) {
            throw PatchException(
                "microG support anchor failed: ax/mg/a->a lacks 2 scratch registers."
            )
        }
        // Every anchor validated; only now mutate bytecode, so a
        // failed check cannot leave a half-rerouted build behind.
        for ((method, index, smali) in edits) {
            method.replaceInstruction(index, smali)
        }
        availabilityMethod.addInstructions(0, "const/4 v0, 0x0\nreturn v0")
        accountMethod.addInstructions(
            0,
            """
                new-instance v0, Landroid/accounts/Account;
                const-string/jumbo v1, "app.morphe"
                invoke-direct {v0, p1, v1}, Landroid/accounts/Account;-><init>(Ljava/lang/String;Ljava/lang/String;)V
                return-object v0
            """
        )
        val constructStart = accountMethod.getInstruction(0)
        accountMethod.addInstructionsWithLabels(
            0,
            """
                invoke-static {p1}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z
                move-result v0
                if-eqz v0, :microg_account_construct
                const/4 v0, 0x0
                return-object v0
            """,
            ExternalLabel("microg_account_construct", constructStart)
        )
    }
}
