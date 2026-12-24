// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.patches.syncforreddit.misc.enableultra

import app.edbfi.behaviour.syncforreddit.ultra.PurchaseSite
import app.edbfi.behaviour.syncforreddit.ultra.RemoteFlag
import app.edbfi.behaviour.syncforreddit.ultra.TranslationCredit
import app.edbfi.behaviour.syncforreddit.ultra.UltraScreens
import app.edbfi.behaviour.xml.dom.DomNode
import app.edbfi.patches.shared.Edit
import app.edbfi.patches.shared.checkNoBranchTo
import app.edbfi.patches.shared.insert
import app.edbfi.patches.shared.insertOnEveryPath
import app.edbfi.patches.shared.isCallTo
import app.edbfi.patches.shared.one
import app.edbfi.patches.shared.parameterList
import app.edbfi.patches.shared.prototype
import app.edbfi.patches.shared.remove
import app.edbfi.patches.shared.replace
import app.edbfi.patches.shared.returnEarlyEdit
import app.edbfi.patches.shared.rewriteStrings
import app.edbfi.patches.shared.smali
import app.edbfi.patches.shared.string
import app.edbfi.patches.shared.withDocuments
import app.edbfi.patches.syncforreddit.SYNC_FOR_REDDIT
import app.edbfi.patches.syncforreddit.SourceStringsFingerprint
import app.edbfi.patches.syncforreddit.misc.extension.extensionPatch
import app.edbfi.patches.syncforreddit.misc.imageclient.addToImageClient
import app.edbfi.patches.syncforreddit.misc.imageclient.imageClientHookPatch
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.matchSingle
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

// The image server URL the image client answers for website previews.
private const val IMAGE_SERVER = "https://ap.syncforreddit.com/image?url="

internal const val PREFERENCE = "Landroidx/preference/Preference;"

// Sync's build obfuscates the AndroidX preference click listener interface.
private const val CLICK_LISTENER = "Landroidx/preference/Preference\$d;"

// The shortcut's lookup, its result, the listener's creation and constructor, and its registration.
private const val SHORTCUT_REGISTRATION = 6

@Suppress("unused")
val enableUltraPatch =
    patch(
        name = "Enable Sync Ultra",
        description = "Enables the Sync Ultra features that work without Sync's servers, loads website previews on the device, and hides the cloud features that need them.",
        default = true,
    ) {
        compatibleWith(SYNC_FOR_REDDIT)
        dependsOn(extensionPatch, imageClientHookPatch)

        execute {
            val isUltra = IsUltraFingerprint.matchSingle().method
            val hasPurchase = purchaseCheckCalledBy(isUltra)!!
            val readsToken = PurchaseCheckFingerprint(hasPurchase).matchSingle().originalMethod.implementation?.instructions?.any {
                val reference = it.getReference<MethodReference>()
                reference?.definingClass == "Landroid/content/SharedPreferences;" && reference.name == "contains"
            } == true
            if (!readsToken) throw PatchException("UltraHelper's purchase check no longer reads the stored purchase")
            val edits = mutableListOf<Edit>()

            // Every Ultra feature asks isUltra(); the purchase check keeps meaning "bought", for what needs Sync's servers.
            edits += isUltra.returnEarlyEdit(true)
            RemoteFlag.ALL.forEach { edits += RemoteFlagFingerprint(it.key).matchSingle().method.returnEarlyEdit(it.value) }
            PurchaseSite.ALL.forEach {
                edits += methodIn(it.sourceFile, *it.literals.toTypedArray()).callInstead(isUltra, hasPurchase, it.checks)
            }

            // An empty image fails in Glide without a request; new translations end in plain text.
            edits += methodIn("SyncHtmlToSpannedConverter.java", *TranslationCredit.BADGES.toTypedArray())
                .rewriteStrings { if (it.startsWith(TranslationCredit.BADGE_SERVER)) "" else null }
                .expect(TranslationCredit.BADGES.size, "Translate badges")
            // Translate and Extract text.
            edits += mlKitEdits()

            edits += returnUnlessBought(methodIn("UltraManagePreference.java", "getSubscriptionInformationCallable"), hasPurchase)
            val ultraSettings = methodIn("PreferencesUltraFragment.java", "ultra_manage_preference", UltraScreens.CLOUD_SHORTCUT)
            val (findPreference, setVisible) = cloudSectionVisibility(ultraSettings)
            edits += showOnlyIfBought(ultraSettings, hasPurchase, findPreference, setVisible)
            edits += removeCloudShortcut(ultraSettings, findPreference)

            // Cloud backup keeps settings on Sync's servers. Its rows go from the backup screen, so its setup stops before
            // it looks them up, and the check whether a backup exists, also run on a backup status event, does nothing.
            val backupKeys = UltraScreens.LOCAL_BACKUP + UltraScreens.CLOUD_BACKUP + UltraScreens.CLOUD_BACKUP_DIVIDER
            val backupSetup = methodIn("PreferencesBackupFragment.java", *backupKeys.toTypedArray())
            val backupExists = methodIn("PreferencesBackupFragment.java", "backupExistsCallable")
            edits += stopBeforeCloudBackup(backupSetup, backupExists)
            edits += backupExists.returnEarlyEdit()

            val searchable = SearchableKeyFingerprint.matchSingle().originalMethod
            edits += skipRowsInSearch(SearchIndexFingerprint(searchable).matchSingle().method, searchable, setVisible)

            // Website previews: the app shows them for Ultra, from this URL, which the image client answers from the linked page.
            methodIn("WebsitePreviewHelper.java", IMAGE_SERVER)
            edits += addToImageClient("WebsitePreviews")

            withDocuments(listOf(UltraScreens.BACKUP, UltraScreens.ULTRA, UltraScreens.SETTINGS).map { "res/xml/$it.xml" }) { screens ->
                val (backup, ultra, settings) = screens.map { DomNode(it.documentElement) }
                UltraScreens.edit(backup, ultra, settings).run()
                edits.forEach { it.apply() }
            }
        }
    }

/** The one method of the class named [sourceFile] that holds every one of [strings]. */
private fun methodIn(
    sourceFile: String,
    vararg strings: String,
) = SourceStringsFingerprint(sourceFile, *strings).matchSingle().method

/** Makes the method call [instead] where it calls [from], which it must do [count] times. Both are static `()Z`. */
private fun MutableMethod.callInstead(
    from: MethodReference,
    instead: MethodReference,
    count: Int,
): List<Edit> {
    val calls = instructions.indices.filter { instructions[it].opcode == Opcode.INVOKE_STATIC && isCallTo(instructions[it].getReference<MethodReference>(), from) }
    if (calls.size != count) throw PatchException("Expected $count Ultra checks in $definingClass->$name, found ${calls.size}")
    // Replacing the call keeps any label on it, and the move-result after it reads the new call's result.
    return calls.map { replace(it, "invoke-static {}, ${instead.smali()}") }
}

/** Makes the method return at once unless the purchase check passes. It returns void. */
private fun returnUnlessBought(
    method: MutableMethod,
    hasPurchase: MethodReference,
): Edit {
    requirePlain(method)
    return method.insert(
        0,
        """
            invoke-static {}, ${hasPurchase.smali()}
            move-result v0
            if-nez v0, :original
            return-void
        """,
        locals = 1,
    )
}

/** Checks that [method] is an instance method taking nothing and returning void. */
private fun requirePlain(method: MutableMethod) {
    if (method.prototype != "()V" || AccessFlags.STATIC.isSet(method.accessFlags)) {
        throw PatchException("${method.name} isn't an instance method taking nothing and returning void")
    }
}

/**
 * The Ultra page's lookup of a preference by key and the setter of a preference's visibility, both renamed by R8: the
 * calls with which the setup shows its "ultra_cloud_section".
 */
private fun cloudSectionVisibility(method: MutableMethod): Pair<MethodReference, MethodReference> {
    val code = method.instructions
    val section = code.indices.filter { code[it].string == UltraScreens.SUBSCRIBER_SECTION }.one("\"${UltraScreens.SUBSCRIBER_SECTION}\" in ${method.name}")
    val find = code.getOrNull(section + 1)?.getReference<MethodReference>()
    val setVisible = code.getOrNull(section + 3)?.getReference<MethodReference>()
    if (find?.prototype != "(Ljava/lang/CharSequence;)$PREFERENCE") {
        throw PatchException("${method.name} doesn't look up \"${UltraScreens.SUBSCRIBER_SECTION}\" by key")
    }
    if (setVisible?.definingClass != PREFERENCE || setVisible.prototype != "(Z)V") {
        throw PatchException("${method.name} doesn't set \"${UltraScreens.SUBSCRIBER_SECTION}\"'s visibility")
    }
    return find to setVisible
}

/**
 * `PreferencesUltraFragment`'s setup shows the Manage card and the debug Reset button to every Ultra user. At its end,
 * this shows them only after a purchase: the card names a subscription, and the button would revoke a purchase.
 */
private fun showOnlyIfBought(
    method: MutableMethod,
    hasPurchase: MethodReference,
    find: MethodReference,
    setVisible: MethodReference,
): Edit {
    requirePlain(method)
    val code = method.instructions
    val resetKey = code.mapNotNull { it.getReference<FieldReference>() }
        .singleOrNull { it.definingClass.endsWith("/UltraResetPreference;") && it.type == "Ljava/lang/String;" }
        ?: throw PatchException("${method.name} doesn't read UltraResetPreference's key")
    val returns = code.indices.filter { code[it].opcode == Opcode.RETURN_VOID }
    if (returns != listOf(code.lastIndex)) throw PatchException("${method.name} doesn't end in its only return")

    val lookups = listOf("const-string v1, \"ultra_manage_preference\"", "sget-object v1, ${resetKey.smali()}")
    val show = lookups.joinToString("\n") {
        """
            $it
            invoke-virtual { p0, v1 }, ${find.smali()}
            move-result-object v1
            invoke-virtual { v1, v0 }, ${setVisible.smali()}
        """
    }
    return method.insertOnEveryPath(code.lastIndex, "invoke-static {}, ${hasPurchase.smali()}\nmove-result v0\n$show", locals = 2)
}

/**
 * Removes the Ultra page's registration of a click listener on its Settings cloud backup shortcut, which the layout
 * edit removes: `findPreference("ultra_cloud").setOnPreferenceClickListener(new …(this))`.
 */
private fun removeCloudShortcut(
    method: MutableMethod,
    find: MethodReference,
): Edit {
    val code = method.instructions
    val start = code.indices.filter { code[it].string == UltraScreens.CLOUD_SHORTCUT }.one("\"${UltraScreens.CLOUD_SHORTCUT}\" in ${method.name}")
    val registration = (start until start + SHORTCUT_REGISTRATION).map { code.getOrNull(it) }
    val (lookup, result, listener, init, register) = registration.drop(1)
    val listenerType = (listener?.getReference<TypeReference>())?.type
    val initReference = init?.getReference<MethodReference>()
    val registerReference = register?.getReference<MethodReference>()
    val shaped = lookup?.opcode == Opcode.INVOKE_VIRTUAL && isCallTo(lookup.getReference<MethodReference>(), find) &&
        result?.opcode == Opcode.MOVE_RESULT_OBJECT && listener?.opcode == Opcode.NEW_INSTANCE &&
        init?.opcode == Opcode.INVOKE_DIRECT && initReference?.definingClass == listenerType && initReference?.name == "<init>" &&
        initReference.parameterList == method.definingClass &&
        register?.opcode == Opcode.INVOKE_VIRTUAL && registerReference?.definingClass == PREFERENCE &&
        registerReference.prototype == "($CLICK_LISTENER)V" &&
        (register as FiveRegisterInstruction).registerC == (result as OneRegisterInstruction).registerA
    if (!shaped) throw PatchException("${method.name} doesn't register a listener on \"${UltraScreens.CLOUD_SHORTCUT}\" as expected")
    for (index in start until start + SHORTCUT_REGISTRATION) method.checkNoBranchTo(index)
    return method.remove(start, SHORTCUT_REGISTRATION)
}

/**
 * Makes the backup screen's setup return once it has set up the local backup, before it looks up the cloud backup rows
 * and calls [backupExists].
 */
private fun stopBeforeCloudBackup(
    setup: MutableMethod,
    backupExists: MutableMethod,
): Edit {
    val code = setup.instructions
    fun only(key: String) = code.indices.filter { code[it].string == key }.one("\"$key\" in ${setup.name}")
    val local = UltraScreens.LOCAL_BACKUP.map(::only)
    val cloud = only(UltraScreens.CLOUD_BACKUP.first())
    // Every other cloud row is looked up after the first, so the early return skips them all.
    val laterCloud = (UltraScreens.CLOUD_BACKUP.drop(1) + UltraScreens.CLOUD_BACKUP_DIVIDER).map(::only)
    val calls = code.indices.filter { isCallTo(code[it].getReference<MethodReference>(), backupExists) }
    val status = calls.one("backup check in ${setup.name}")
    if (setup.returnType != "V" || backupExists.definingClass != setup.definingClass || (local + cloud + status).zipWithNext().any { (a, b) -> a >= b } ||
        laterCloud.any { it <= cloud }
    ) {
        throw PatchException("Unexpected backup preference setup order in ${setup.name}")
    }
    return setup.insert(cloud, "return-void")
}
