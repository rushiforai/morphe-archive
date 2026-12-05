// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.patches.syncforreddit.misc.enableultra

import app.edbfi.patches.shared.Edit
import app.edbfi.patches.shared.elements
import app.edbfi.patches.shared.isCallTo
import app.edbfi.patches.shared.returnEarlyEdit
import app.edbfi.patches.shared.rewriteStrings
import app.edbfi.patches.shared.string
import app.edbfi.patches.syncforreddit.SYNC_FOR_REDDIT
import app.edbfi.patches.syncforreddit.SourceStringsFingerprint
import app.edbfi.patches.syncforreddit.misc.extension.EXTENSION
import app.edbfi.patches.syncforreddit.misc.extension.extensionPatch
import app.edbfi.patches.syncforreddit.misc.extension.extensionSwitch
import app.edbfi.patches.syncforreddit.misc.imageclient.imageClientHookPatch
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.removeInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.matchSingle
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderInstruction
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import org.w3c.dom.Document
import org.w3c.dom.Element

private const val TRANSLATE_BADGE = "https://todo.syncforreddit.com"

// The image server URL ImageServer answers for website previews.
private const val IMAGE_SERVER = "https://ap.syncforreddit.com/image?url="

private const val SETTINGS_SEARCH = "$EXTENSION/SettingsSearch;"

private const val PREFERENCE = "Landroidx/preference/Preference;"

// Sync's build obfuscates the AndroidX preference click listener interface.
private const val CLICK_LISTENER = "Landroidx/preference/Preference\$d;"
private const val PREFERENCES = "com.laurencedawson.reddit_sync.ui.preferences"
private const val SYNC_PREFERENCE = "$PREFERENCES.defaults.SyncPreference"
private const val CATEGORY_HEADER = "$PREFERENCES.defaults.CategoryHeaderPreference"
private const val INFO_HEADER = "$PREFERENCES.CategoryInfoHeaderPreference"
private const val DIVIDER = "$PREFERENCES.custom.DividerPreference"
private const val KEY = "android:key"
private const val SUMMARY = "android:summary"
private const val CATEGORY_TITLE = "app:categoryTitle"
private const val INFO_TITLE = "app:categoryInfoTitle"

private const val ROOT_XML = "cat_root"
private const val ULTRA_XML = "cat_ultra"
private const val BACKUP_XML = "cat_backup"

/** The Settings entry's summary, which stock starts "Website previews, cloud backup". */
private const val ULTRA_SUMMARY = "Translation & more"
private const val SUBSCRIBER_SECTION = "ultra_cloud_section"
private const val GUEST_SECTION = "ultra_perks"
private const val CLOUD_SHORTCUT = "ultra_cloud"

// The shortcut's lookup, its result, the listener's creation and constructor, and its registration.
private const val SHORTCUT_REGISTRATION = 6
private val ULTRA_TERMS = listOf(
    CATEGORY_HEADER to "Terms and conditions",
    INFO_HEADER to "Monthly and yearly subscriptions will automatically renew and can be cancelled any time.",
    INFO_HEADER to "Cloud backups are available for the duration of your subscription and will be automatically removed " +
        "when your subscription expires. Backups can also be manually removed from the backups page of the settings.",
    INFO_HEADER to "",
)

private val LOCAL_BACKUP = listOf("backup_dir", "backup_all", "backup_restore")
private val CLOUD_BACKUP = listOf("ultra_backup_all", "ultra_backup_restore", "ultra_backup_delete")
private const val CLOUD_BACKUP_DIVIDER = "ultra_backup_divider"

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
            // Remote Config can switch Ultra off for anyone without a Play purchase token; Restore comment reads
            // Pushshift, which is gone. Translate runs on the device (ML Kit).
            edits += RemoteFlagFingerprint("c4266fa").matchSingle().method.returnEarlyEdit(false)
            edits += RemoteFlagFingerprint("ultra_restore").matchSingle().method.returnEarlyEdit(false)
            edits += RemoteFlagFingerprint("ultra_translate").matchSingle().method.returnEarlyEdit(true)

            // Where the app talks to Sync's servers about Ultra, or picks where tags are kept, it asks the purchase check.
            listOf(
                // Each start: sends the Reddit username, SIM country, FCM token and installer to Sync ("hmmm").
                methodIn("BaseActivity.java", ".AO-") to 1,
                // Ultra tags live under other keys, filled from Sync's servers: the user's own tags would disappear.
                methodIn("NewUserTagManager.java", "###USER_TAG_ULTRA###") to 1,
                methodIn("NewUserTagManager.java", "user_tags_ultra") to 1,
                // Fetching tags and paints from Sync, from Force refresh and from Sync's push messages.
                methodIn("UltraGrabTagsJob.java", " scheduling") to 1,
                methodIn("UltraGrabPaintsJob.java", " scheduling") to 1,
                // Force refresh and Import local (which only uploads) in the tags sheet.
                methodIn("UltraManageTagSelectionBottomSheet.java", "Force refresh", "Import local (") to 2,
                // Clear all sends the account's username to Sync to clear its copy.
                methodIn("UltraManageTagSelectionBottomSheet.java", "TODO", "Refreshing") to 1,
                methodIn("UltraManagePaintSelectionBottomSheet.java", "TODO", "Refreshing") to 1,
            ).forEach { (method, count) -> edits += method.callInstead(isUltra, hasPurchase, count) }

            // A `translate` link, which ended every translation stored before this patch, draws a "Translated by Google"
            // badge from Sync's server. An empty image fails in Glide without a request; new translations end in plain text.
            edits += methodIn("SyncHtmlToSpannedConverter.java", "$TRANSLATE_BADGE/translate_white.png", "$TRANSLATE_BADGE/translate_grey.png")
                .rewriteStrings { if (it.startsWith("$TRANSLATE_BADGE/")) "" else null }
                .expect(2, "Translate badges")
            // Translate and Extract text.
            edits += mlKitEdits()

            edits += returnUnlessBought(methodIn("UltraManagePreference.java", "getSubscriptionInformationCallable"), hasPurchase)
            val ultraSettings = methodIn("PreferencesUltraFragment.java", "ultra_manage_preference", CLOUD_SHORTCUT)
            val (findPreference, setVisible) = cloudSectionVisibility(ultraSettings)
            // Adds code at the end only: the shortcut's removal below keeps its indices.
            edits += showOnlyIfBought(ultraSettings, hasPurchase, findPreference, setVisible)
            edits += removeCloudShortcut(ultraSettings, findPreference)

            // Cloud backup keeps settings on Sync's servers. Its rows go from the backup screen, so its setup stops before
            // it looks them up, and the check whether a backup exists, also run on a backup status event, does nothing.
            val backupSetup = methodIn("PreferencesBackupFragment.java", *(LOCAL_BACKUP + CLOUD_BACKUP + CLOUD_BACKUP_DIVIDER).toTypedArray())
            val backupExists = methodIn("PreferencesBackupFragment.java", "backupExistsCallable")
            edits += stopBeforeCloudBackup(backupSetup, backupExists)
            edits += backupExists.returnEarlyEdit()

            val searchable = SearchableKeyFingerprint.matchSingle()
            edits += hideRetiredRowsInSearch(searchable.method)
            edits += skipHiddenRowsInSearch(SearchIndexFingerprint(searchable.originalMethod).matchSingle().method, searchable.originalMethod, setVisible)

            // Website previews: the app shows them for Ultra, from this URL, which ImageServer answers from the linked page.
            methodIn("WebsitePreviewHelper.java", IMAGE_SERVER)
            edits += extensionSwitch("WebsitePreviews")

            document("res/xml/$BACKUP_XML.xml").use { backup ->
                document("res/xml/$ULTRA_XML.xml").use { ultra ->
                    document("res/xml/$ROOT_XML.xml").use { root ->
                        // Check every screen before changing any.
                        val layoutEdits = listOf(backup.cloudBackupEdit(), ultra.ultraPageEdit(), root.ultraEntryEdit())
                        layoutEdits.forEach { it() }
                        edits.forEach { it.apply() }
                    }
                }
            }
        }
    }

/** The one method of the class named [sourceFile] that holds every one of [strings]. */
private fun methodIn(
    sourceFile: String,
    vararg strings: String,
) = SourceStringsFingerprint(sourceFile, *strings).matchSingle().method

internal fun MethodReference.smali() = "$definingClass->$name(${parameterTypes.joinToString("")})$returnType"

/** Makes the method call [instead] where it calls [from], which it must do [count] times. Both are static `()Z`. */
private fun MutableMethod.callInstead(
    from: MethodReference,
    instead: MethodReference,
    count: Int,
): Edit {
    val calls = instructions.indices.filter { instructions[it].opcode == Opcode.INVOKE_STATIC && isCallTo(instructions[it].getReference<MethodReference>(), from) }
    if (calls.size != count) throw PatchException("Expected $count Ultra checks in $definingClass->$name, found ${calls.size}")
    // Replacing the call keeps any label on it, and the move-result after it reads the new call's result.
    return Edit(count) { calls.forEach { replaceInstruction(it, "invoke-static {}, ${instead.smali()}") } }
}

/** Makes the method return at once unless the purchase check passes. It returns void. */
private fun returnUnlessBought(
    method: MutableMethod,
    hasPurchase: MethodReference,
): Edit {
    val implementation = method.implementation ?: throw PatchException("${method.name} has no code")
    if (method.returnType != "V" || method.parameters.isNotEmpty() || AccessFlags.STATIC.isSet(method.accessFlags)) {
        throw PatchException("${method.name} isn't an instance method taking nothing and returning void")
    }
    if (implementation.registerCount < 2) throw PatchException("${method.name} has no local register")
    return Edit(1) {
        method.addInstructionsWithLabels(
            0,
            """
                invoke-static {}, ${hasPurchase.smali()}
                move-result v0
                if-nez v0, :bought
                return-void
            """,
            ExternalLabel("bought", method.getInstruction(0)),
        )
    }
}

/**
 * The Ultra page's lookup of a preference by key and the setter of a preference's visibility, both renamed by R8: the
 * calls with which the setup shows its "ultra_cloud_section".
 */
private fun cloudSectionVisibility(method: MutableMethod): Pair<MethodReference, MethodReference> {
    val code = method.instructions
    val section = code.indices.singleOrNull { code[it].string == "ultra_cloud_section" }
        ?: throw PatchException("Expected one \"ultra_cloud_section\" in ${method.name}")
    val find = code.getOrNull(section + 1)?.getReference<MethodReference>()
    val setVisible = code.getOrNull(section + 3)?.getReference<MethodReference>()
    if (find?.parameterTypes?.map { it.toString() } != listOf("Ljava/lang/CharSequence;") || find.returnType != PREFERENCE) {
        throw PatchException("${method.name} doesn't look up \"ultra_cloud_section\" by key")
    }
    if (setVisible?.definingClass != PREFERENCE || setVisible.parameterTypes.map { it.toString() } != listOf("Z") || setVisible.returnType != "V") {
        throw PatchException("${method.name} doesn't set \"ultra_cloud_section\"'s visibility")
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
    val code = method.instructions
    val resetKey = code.mapNotNull { it.getReference<FieldReference>() }
        .singleOrNull { it.definingClass.endsWith("/UltraResetPreference;") && it.type == "Ljava/lang/String;" }
        ?: throw PatchException("${method.name} doesn't read UltraResetPreference's key")
    val returns = code.indices.filter { code[it].opcode == Opcode.RETURN_VOID }
    if (returns != listOf(code.lastIndex)) throw PatchException("${method.name} doesn't end in its only return")
    val registers = method.implementation!!.registerCount
    val self = registers - 1
    if (registers < 3 || self > 15 || method.parameters.isNotEmpty()) throw PatchException("${method.name}'s registers don't fit")

    val lookups = listOf("const-string v1, \"ultra_manage_preference\"", "sget-object v1, ${resetKey.definingClass}->${resetKey.name}:${resetKey.type}")
    val show = lookups.joinToString("\n") {
        """
            $it
            invoke-virtual { v$self, v1 }, ${find.smali()}
            move-result-object v1
            invoke-virtual { v1, v0 }, ${setVisible.smali()}
        """
    }
    return Edit(1) {
        // Branches land on the return: replacing it keeps their label on the added code's first instruction.
        val end = code.lastIndex
        method.replaceInstruction(end, "invoke-static {}, ${hasPurchase.smali()}")
        method.addInstructions(end + 1, "move-result v0\n$show\nreturn-void")
    }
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
    val start = code.indices.singleOrNull { code[it].string == CLOUD_SHORTCUT }
        ?: throw PatchException("Expected one \"$CLOUD_SHORTCUT\" in ${method.name}")
    val registration = (start until start + SHORTCUT_REGISTRATION).map { code.getOrNull(it) }
    val (lookup, result, listener, init, register) = registration.drop(1)
    val listenerType = (listener?.getReference<TypeReference>())?.type
    val initReference = init?.getReference<MethodReference>()
    val registerReference = register?.getReference<MethodReference>()
    val shaped = lookup?.opcode == Opcode.INVOKE_VIRTUAL && isCallTo(lookup.getReference<MethodReference>(), find) &&
        result?.opcode == Opcode.MOVE_RESULT_OBJECT && listener?.opcode == Opcode.NEW_INSTANCE &&
        init?.opcode == Opcode.INVOKE_DIRECT && initReference?.definingClass == listenerType && initReference?.name == "<init>" &&
        initReference.parameterTypes.map { it.toString() } == listOf(method.definingClass) &&
        register?.opcode == Opcode.INVOKE_VIRTUAL && registerReference?.definingClass == PREFERENCE &&
        registerReference.parameterTypes.map { it.toString() } == listOf(CLICK_LISTENER) && registerReference.returnType == "V" &&
        (register as FiveRegisterInstruction).registerC == (result as OneRegisterInstruction).registerA
    if (!shaped) throw PatchException("${method.name} doesn't register a listener on \"$CLOUD_SHORTCUT\" as expected")
    if (registration.any { (it as BuilderInstruction).location.labels.isNotEmpty() }) {
        throw PatchException("A branch lands in ${method.name}'s \"$CLOUD_SHORTCUT\" registration")
    }
    return Edit(1) { method.removeInstructions(start, SHORTCUT_REGISTRATION) }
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
    fun only(key: String) = code.indices.singleOrNull { code[it].string == key }
        ?: throw PatchException("Expected one \"$key\" in ${setup.name}")
    val local = LOCAL_BACKUP.map(::only)
    val cloud = only(CLOUD_BACKUP.first())
    // Every other cloud row is looked up after the first, so the early return skips them all.
    val laterCloud = (CLOUD_BACKUP.drop(1) + CLOUD_BACKUP_DIVIDER).map(::only)
    val calls = code.indices.filter { isCallTo(code[it].getReference<MethodReference>(), backupExists) }
    val status = calls.singleOrNull() ?: throw PatchException("Expected one backup check in ${setup.name}, found ${calls.size}")
    if (setup.returnType != "V" || backupExists.definingClass != setup.definingClass || (local + cloud + status).zipWithNext().any { (a, b) -> a >= b } ||
        laterCloud.any { it <= cloud }
    ) {
        throw PatchException("Unexpected backup preference setup order in ${setup.name}")
    }
    if (code[cloud].location.labels.isNotEmpty()) throw PatchException("A branch lands on ${setup.name}'s cloud backup setup")
    return Edit(1) { setup.addInstructions(cloud, "return-void") }
}

/** Makes Settings Search's key check refuse the rows [SettingsSearch] retires, whatever it would say. */
private fun hideRetiredRowsInSearch(method: MutableMethod): Edit {
    val registers = method.implementation?.registerCount ?: 0
    if (AccessFlags.STATIC.isSet(method.accessFlags) || registers < 3 || registers > 16) {
        throw PatchException("${method.name} has no free register before its key, or keeps it out of reach of a call")
    }
    return Edit(1) {
        method.addInstructionsWithLabels(
            0,
            """
                invoke-static { p1 }, $SETTINGS_SEARCH->isRetired(Ljava/lang/String;)Z
                move-result v0
                if-eqz v0, :keep
                const/4 v0, 0x0
                return v0
            """,
            ExternalLabel("keep", method.getInstruction(0)),
        )
    }
}

/**
 * Makes Settings Search leave out a row hidden in its layout, or in a hidden category: it reads each screen's layout
 * without the screen's own code, so only the layout's visibility counts. [setVisible] is `Preference.setVisible`; the
 * getter of the flag it writes is `isVisible`, renamed by R8 like `getParent`.
 */
private fun skipHiddenRowsInSearch(
    method: MutableMethod,
    searchable: MethodReference,
    setVisible: MethodReference,
): Edit {
    val preference = classDefByOrNull(PREFERENCE) ?: throw PatchException("No class $PREFERENCE")
    val setter = preference.methods.singleOrNull { isCallTo(setVisible, it) } ?: throw PatchException("No ${setVisible.smali()}")
    val flags = setter.implementation?.instructions?.filter { it.opcode == Opcode.IPUT_BOOLEAN }?.mapNotNull { it.getReference<FieldReference>() }
    val flag = flags?.distinct()?.singleOrNull()?.takeIf { it.definingClass == PREFERENCE }
        ?: throw PatchException("${setVisible.smali()} doesn't write one flag of a preference")
    val getters = preference.methods.filter { method ->
        val code = method.implementation?.instructions?.toList()
        AccessFlags.PUBLIC.isSet(method.accessFlags) && !AccessFlags.STATIC.isSet(method.accessFlags) && method.parameterTypes.isEmpty() &&
            method.returnType == "Z" && code?.map { it.opcode } == listOf(Opcode.IGET_BOOLEAN, Opcode.RETURN) &&
            code[0].getReference<FieldReference>().let { it?.name == flag.name && it.definingClass == flag.definingClass && it.type == flag.type }
    }
    val isVisible = getters.singleOrNull() ?: throw PatchException("Expected one getter of a preference's visibility, found ${getters.size}")
    val parents = preference.methods.filter {
        AccessFlags.PUBLIC.isSet(it.accessFlags) && !AccessFlags.STATIC.isSet(it.accessFlags) && it.parameterTypes.isEmpty() &&
            it.returnType == "Landroidx/preference/PreferenceGroup;"
    }
    val getParent = parents.singleOrNull() ?: throw PatchException("Expected one getter of a preference's group, found ${parents.size}")

    // `if (searchable(row.getKey()))`, once for each row of the screen and once for each row of a category.
    val code = method.instructions
    val calls = code.indices.filter { isCallTo(code[it].getReference<MethodReference>(), searchable) }
    if (calls.size != 2) throw PatchException("Expected two Settings Search key checks in ${method.name}, found ${calls.size}")
    val sites = calls.map { call ->
        val getKey = code.getOrNull(call - 2) as? FiveRegisterInstruction
        val keyReference = getKey?.getReference<MethodReference>()
        val key = code.getOrNull(call - 1) as? OneRegisterInstruction
        val result = code.getOrNull(call + 1) as? OneRegisterInstruction
        val branch = code.getOrNull(call + 2)
        val check = code[call] as? FiveRegisterInstruction
        if (getKey?.opcode != Opcode.INVOKE_VIRTUAL || keyReference?.definingClass != PREFERENCE || keyReference.parameterTypes.isNotEmpty() ||
            keyReference.returnType != "Ljava/lang/String;" || key?.opcode != Opcode.MOVE_RESULT_OBJECT || check?.registerD != key.registerA ||
            result?.opcode != Opcode.MOVE_RESULT || branch?.opcode != Opcode.IF_EQZ || (branch as OneRegisterInstruction).registerA != result.registerA
        ) {
            throw PatchException("${method.name} doesn't check a row's key before listing it")
        }
        // The added code reads the row after the key check, so neither the key nor the check's result may overwrite it.
        val row = getKey.registerC
        if (row == key.registerA || row == result.registerA || row > 15 || result.registerA > 15) {
            throw PatchException("${method.name}'s row registers don't fit")
        }
        // A branch landing on the check of the result would skip the added code.
        if ((branch as BuilderInstruction).location.labels.isNotEmpty()) throw PatchException("A branch lands in ${method.name}'s key check")
        Triple(call + 2, row, result.registerA)
    }
    return Edit(sites.size) {
        // The later site first, so the earlier one's index holds.
        sites.sortedByDescending { it.first }.forEach { (at, row, shown) ->
            method.addInstructionsWithLabels(
                at,
                """
                    if-eqz v$shown, :done
                    invoke-virtual { v$row }, ${isVisible.smali()}
                    move-result v$shown
                    if-eqz v$shown, :done
                    invoke-virtual { v$row }, ${getParent.smali()}
                    move-result-object v$shown
                    if-nez v$shown, :group
                    const/4 v$shown, 0x1
                    goto :done
                    :group
                    invoke-virtual { v$shown }, ${isVisible.smali()}
                    move-result v$shown
                """,
                ExternalLabel("done", method.getInstruction(at)),
            )
        }
    }
}

private fun Element.childElements(): List<Element> = childNodes.let { nodes -> (0 until nodes.length).mapNotNull { nodes.item(it) as? Element } }

private fun Document.only(
    layout: String,
    attribute: String,
    value: String,
    tag: String,
): Element {
    val found = elements("*").filter { it.getAttribute(attribute) == value }
    val element = found.singleOrNull() ?: throw PatchException("Expected one element with $attribute=$value in $layout, found ${found.size}")
    if (element.tagName != tag) throw PatchException("Expected $attribute=$value to be a $tag in $layout")
    return element
}

private fun Document.checkRoot(layout: String) {
    if (documentElement.tagName != "PreferenceScreen") throw PatchException("Unexpected $layout root ${documentElement.tagName}")
}

/** Removes the backup screen's cloud backup section and the divider above it. */
private fun Document.cloudBackupEdit(): () -> Unit {
    checkRoot(BACKUP_XML)
    val category = only(BACKUP_XML, KEY, "ultra_backup", "PreferenceCategory")
    val divider = only(BACKUP_XML, KEY, CLOUD_BACKUP_DIVIDER, DIVIDER)
    if (listOf(category, divider).any { it.parentNode != documentElement } || divider.childElements().isNotEmpty()) {
        throw PatchException("Unexpected cloud backup layout in $BACKUP_XML")
    }
    val expected = listOf(CATEGORY_HEADER to "", INFO_HEADER to "") + CLOUD_BACKUP.map { SYNC_PREFERENCE to it }
    if (category.childElements().map { it.tagName to it.getAttribute(KEY) } != expected) {
        throw PatchException("Unexpected preferences in the cloud backup category of $BACKUP_XML")
    }
    LOCAL_BACKUP.forEach { key ->
        val parent = only(BACKUP_XML, KEY, key, SYNC_PREFERENCE).parentNode as? Element
        if (parent?.tagName != "PreferenceCategory" || parent.hasAttribute(KEY) || parent.parentNode != documentElement) {
            throw PatchException("Expected $key in a local backup category of $BACKUP_XML")
        }
    }
    return {
        documentElement.removeChild(category)
        documentElement.removeChild(divider)
    }
}

/**
 * Makes the Ultra page say that tags and paints stay on this device, and removes the cloud backup shortcut, its perk and
 * the terms, which are the subscription's and the cloud backup's.
 */
private fun Document.ultraPageEdit(): () -> Unit {
    checkRoot(ULTRA_XML)
    listOf(SUBSCRIBER_SECTION, GUEST_SECTION).forEach { key ->
        if (only(ULTRA_XML, KEY, key, "PreferenceCategory").parentNode != documentElement) throw PatchException("Unexpected $key section in $ULTRA_XML")
    }
    fun row(
        key: String,
        section: String,
        summary: String,
    ) = only(ULTRA_XML, KEY, key, SYNC_PREFERENCE).also {
        if ((it.parentNode as? Element)?.getAttribute(KEY) != section || it.childElements().isNotEmpty() || it.getAttribute(SUMMARY) != summary) {
            throw PatchException("Unexpected $key row in $ULTRA_XML")
        }
    }
    val shortcut = row(CLOUD_SHORTCUT, SUBSCRIBER_SECTION, "Backup and restore settings per-account to the cloud")
    val perk = row("ultra_disabled_cloud", GUEST_SECTION, "Backup setting to the cloud and share across devices")
    val paints = listOf(
        row("ultra_paint", SUBSCRIBER_SECTION, "Highlight users with custom colors and built-in automatic cloud-sync"),
        row("ultra_disabled_paint", GUEST_SECTION, "Tag users with custom colors and automatically sync across devices"),
    )
    val tags = listOf(
        row("ultra_tag", SUBSCRIBER_SECTION, "Tag users with custom text and built-in automatic cloud-sync"),
        row("ultra_disabled_tag", GUEST_SECTION, "Tag users with custom tags and automatically sync across devices"),
    )
    val header = only(ULTRA_XML, CATEGORY_TITLE, "Cloud services", CATEGORY_HEADER)
    if ((header.parentNode as? Element)?.getAttribute(KEY) != SUBSCRIBER_SECTION) throw PatchException("Unexpected Cloud services header in $ULTRA_XML")
    val terms = only(ULTRA_XML, CATEGORY_TITLE, "Terms and conditions", CATEGORY_HEADER).parentNode as? Element
    if (terms?.tagName != "PreferenceCategory" || terms.parentNode != documentElement || terms.hasAttribute(KEY) ||
        terms.childElements().map { it.tagName to (it.getAttribute(CATEGORY_TITLE) + it.getAttribute(INFO_TITLE)) } != ULTRA_TERMS
    ) {
        throw PatchException("Unexpected terms in $ULTRA_XML")
    }

    return {
        listOf(shortcut, perk).forEach { it.parentNode.removeChild(it) }
        documentElement.removeChild(terms)
        header.setAttribute(CATEGORY_TITLE, "On this device")
        paints.forEach { it.setAttribute(SUMMARY, "Highlight users with colors saved on this device") }
        tags.forEach { it.setAttribute(SUMMARY, "Add custom tags saved on this device") }
    }
}

/** Makes the Settings entry for Sync Ultra name what it holds without cloud backup. */
private fun Document.ultraEntryEdit(): () -> Unit {
    checkRoot(ROOT_XML)
    val entry = only(ROOT_XML, SUMMARY, "Website previews, cloud backup, translation & more", "com.laurencedawson.reddit_sync.ui.preferences.custom.RootPreference")
    val parent = entry.parentNode as? Element
    if (entry.getAttribute("android:title") != "Sync Ultra" || entry.childElements().isNotEmpty() || parent?.tagName != "PreferenceCategory" ||
        parent.getAttribute(KEY) != "ultra_wrapper" || parent.parentNode != documentElement
    ) {
        throw PatchException("Unexpected Sync Ultra entry in $ROOT_XML")
    }
    return { entry.setAttribute(SUMMARY, ULTRA_SUMMARY) }
}
