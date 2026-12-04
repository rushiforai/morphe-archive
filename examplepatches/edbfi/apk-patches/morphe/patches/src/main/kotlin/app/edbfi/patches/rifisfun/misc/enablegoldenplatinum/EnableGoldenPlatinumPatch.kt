// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.patches.rifisfun.misc.enablegoldenplatinum

import app.edbfi.patches.rifisfun.RIF_IS_FUN
import app.edbfi.patches.rifisfun.ads.disableads.AlbumAdapterFingerprint
import app.edbfi.patches.shared.Edit
import app.edbfi.patches.shared.elements
import app.edbfi.patches.shared.preference
import app.edbfi.patches.shared.returnEarlyEdit
import app.edbfi.patches.shared.string
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getFreeRegisterProvider
import app.morphe.patcher.util.getMutableMethod
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.matchSingle
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.returnEarly
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import org.w3c.dom.Document
import org.w3c.dom.Element

// The pro checks this version has: tablet layout, cards, the native gallery and album viewers, custom themes and
// their scripts, moderator tools, Reddit's visited-links sync, synccit and new post notifications.
private const val PRO_CHECKS = 24

/**
 * The paid build is a package of its own; the free one has the same features while its "Ads & pro features" setting is
 * on. Each pro check asks both: here the package comparison passes, so the setting only switches ads, as the paid
 * build has none. The package name itself stays, as the account type, providers and push messages are keyed on it.
 * Synccit and new post notifications need servers that are gone: they stay off.
 */
internal val unlockPatch =
    patch {
        execute {
            val adsEnabled = settingGetter("ADS_ENABLED")
            val synccitEnabled = settingGetter("SYNCCIT_ENABLED").getMutableMethod()
            val newPostsEnabled = settingGetter("ENABLE_NEW_POST_NOTIFICATIONS").getMutableMethod()
            val backend = NewPostPushInitFingerprint.matchSingle().originalMethod.definingClass
            val newPostPush = NewPostPushAvailableFingerprint(backend).matchSingle().method
            val checks = proChecks(adsEnabled)
            val count = checks.sumOf { it.equals.size }
            if (count != PRO_CHECKS) throw PatchException("Expected $PRO_CHECKS pro checks, found $count")
            val albumAdapter = AlbumAdapterFingerprint.matchSingle().method
            val albumAdsOn = AlbumAdsEnabledFingerprint.matchSingle().originalMethod
            // Disable ads, if it ran first, makes it return the album's own adapter at once: no ads to leave out.
            val first = albumAdapter.implementation?.instructions?.firstOrNull()
            val adsRemoved = first?.opcode == Opcode.RETURN_OBJECT
            // It has no register of its own, and first overwrites its unused Activity parameter: the check can use that.
            val activity = (albumAdapter.implementation?.registerCount ?: 0) - 2
            if (!adsRemoved && (first?.opcode != Opcode.NEW_INSTANCE || (first as OneRegisterInstruction).registerA != activity)) {
                throw PatchException("${albumAdapter.name} doesn't start by overwriting its Activity parameter")
            }
            val builtWithAds = builtWithAdsChecks()
            if (builtWithAds.size != 4) throw PatchException("Expected 4 settings checks of built_with_ads, found ${builtWithAds.size}")

            val edits = mutableListOf<Edit>()
            // `"…redditdonation".equals(packageName)` becomes the literal compared to itself: true.
            checks.forEach { check ->
                edits += Edit(check.equals.size) {
                    check.equals.forEach { (index, receiver) ->
                        check.method.replaceInstruction(index, "invoke-virtual { v$receiver, v$receiver }, Ljava/lang/String;->equals(Ljava/lang/Object;)Z")
                    }
                }
            }
            // As in the paid build, the settings screens don't grey out the pro settings while ads are off.
            builtWithAds.forEach { (method, index) ->
                val register = method.getInstruction<OneRegisterInstruction>(index).registerA
                edits += Edit(1) { method.replaceInstruction(index, if (register <= 15) "const/4 v$register, 0x0" else "const/16 v$register, 0x0") }
            }
            // The free app opened albums only with ads on, so it always slotted ads between the images; with ads off now,
            // the slots would stay "Loading ad…".
            if (!adsRemoved) {
                edits += Edit(1) {
                    albumAdapter.addInstructionsWithLabels(
                        0,
                        """
                        invoke-direct { p0 }, ${albumAdsOn.definingClass}->${albumAdsOn.name}()Z
                        move-result p1
                        if-nez p1, :ads
                        return-object p2
                    """,
                        ExternalLabel("ads", albumAdapter.getInstruction(0)),
                    )
                }
            }
            // synccit.com no longer answers (Cloudflare 522); rifnotifier.talklittle.com has no address. The new post
            // setting goes off too, so a new push token doesn't subscribe again and the drawer shows no notify badge.
            edits += synccitEnabled.returnEarlyEdit(false)
            edits += newPostsEnabled.returnEarlyEdit(false)
            edits += newPostPush.returnEarlyEdit(false)

            edits.forEach { it.apply() }
        }
    }

private const val REQUIRES_ADS = "Requires ads enabled"

private const val NEW_POSTS = "ENABLE_NEW_POST_NOTIFICATIONS"
private const val MANAGE_NEW_POSTS = "MANAGE_NEW_POST_NOTIFICATIONS"

private const val APP_NAMESPACE = "http://schemas.android.com/apk/res-auto"

@Suppress("unused")
val enableGoldenPlatinumPatch =
    patch(
        name = "Enable golden platinum",
        description = "Enables the golden platinum features that work without rif's servers, hides those that need them, and makes the ads setting switch only ads.",
        default = true,
    ) {
        compatibleWith(RIF_IS_FUN)
        // Runs first: should a check here fail, the app keeps a complete unlock and only its settings stay as they were.
        dependsOn(unlockPatch)

        execute {
            val search = SettingsSearchParserFingerprint.matchSingle().method
            val themeShopRequest = ThemeShopRequestFingerprint.matchSingle().method
            val edits = listOf(
                skipHiddenInSearch(search),
                // The theme list stays empty, so the screen asks redditthemes.com for nothing.
                Edit(1) { themeShopRequest.returnEarly() },
            )
            val files = listOf("values/strings", "xml/general_preferences", "xml/about_preferences", "xml/history_preferences", "xml/notification_preferences", "layout/theme_activity", "menu/themeshop")
            val documents = files.map { document("res/$it.xml") }
            try {
                val (strings, general, about, history, notifications) = documents
                val (themes, themesMenu) = documents.drop(5)
                // Check every file before changing any.
                val title = strings.named("string", "pref_ads_enabled")
                val summary = strings.named("string", "pref_ads_enabled_summary")
                // The pro settings' summaries start "Requires ads enabled".
                val requiresAds = strings.elements("string").filter { it.textContent.startsWith(REQUIRES_ADS) }
                if (requiresAds.size != 7) throw PatchException("Expected 7 settings that say \"$REQUIRES_ADS\", found ${requiresAds.size}")
                val moderator = general.preference("MODERATOR_ENABLED")
                if (moderator.getAttribute("android:dependency") != "ADS_ENABLED") throw PatchException("MODERATOR_ENABLED no longer depends on ADS_ENABLED")
                // Opens the paid app's Play Store page.
                val upgrade = about.preference("UPGRADE")
                val synccit = listOf(history.preference("SYNCCIT_ENABLED"), history.preference("SYNCCIT_PREFS"))
                val newPosts = notifications.preference(NEW_POSTS).parentNode as? Element
                if (newPosts?.tagName != "PreferenceCategory") throw PatchException("New post notifications have no category of their own")
                // Settings Search lists preferences, not categories: hiding the category doesn't keep its rows out.
                val newPostRows = newPosts.childNodes.let { nodes -> (0 until nodes.length).mapNotNull { nodes.item(it) as? Element } }
                if (newPostRows.map { it.getAttribute("android:key") }.toSet() != setOf(NEW_POSTS, MANAGE_NEW_POSTS)) {
                    throw PatchException("The new post notifications category holds more than its switch and subscriptions")
                }
                listOf(about, history, notifications).forEach { it.checkAppNamespace() }
                // The theme screen's list of downloadable themes, and its menu's only item, which refreshes it, come from
                // redditthemes.com, which has no address: the list says "Refreshing theme list…" for good.
                val shop = listOf("downloadable_themes_heading", "theme_count", "grid_for_sale").map { themes.withId(it) }
                if (shop.any { it.hasAttribute("android:visibility") }) throw PatchException("The theme list already sets its visibility")
                val refresh = themesMenu.withId("menu_refresh")

                title.textContent = "Show ads"
                summary.textContent = "Pro features stay on either way"
                requiresAds.forEach { it.textContent = it.textContent.removePrefix(REQUIRES_ADS).removePrefix(".").trim() }
                moderator.removeAttribute("android:dependency")
                about.hide(upgrade)
                synccit.forEach { history.hide(it) }
                notifications.hide(newPosts)
                newPostRows.forEach { notifications.hide(it) }
                shop.forEach { it.setAttribute("android:visibility", "gone") }
                refresh.setAttribute("android:visible", "false")
                edits.forEach { it.apply() }
            } finally {
                documents.forEach { it.close() }
            }
        }
    }

private fun Document.named(
    tag: String,
    name: String,
): Element {
    val found = elements(tag).filter { it.getAttribute("name") == name }
    return found.singleOrNull() ?: throw PatchException("Expected one $tag $name, found ${found.size}")
}

private fun Document.withId(id: String): Element {
    val found = elements("*").filter { it.getAttribute("android:id").substringAfter('/') == id }
    return found.singleOrNull() ?: throw PatchException("Expected one element with id $id, found ${found.size}")
}

private fun Document.checkAppNamespace() {
    val namespace = documentElement.getAttribute("xmlns:app")
    if (namespace.isNotEmpty() && namespace != APP_NAMESPACE) throw PatchException("The prefix app names $namespace in a preference screen")
}

/**
 * Makes Settings Search leave out what the settings screens hide: after its tag check, an element whose
 * `app:isPreferenceVisible` is false is skipped, as one whose tag isn't a preference is.
 */
private fun skipHiddenInSearch(method: MutableMethod): Edit {
    val code = method.instructions.toList()
    val ends = code.indices.filter { i ->
        val reference = code[i].getReference<MethodReference>()
        reference?.definingClass == "Ljava/lang/String;" && reference.name == "endsWith" && code.getOrNull(i - 1)?.string == "Preference"
    }
    val endsWith = ends.singleOrNull() ?: throw PatchException("Expected one check that a tag ends in Preference, found ${ends.size}")
    val result = code.getOrNull(endsWith + 1) as? OneRegisterInstruction
    val branch = code.getOrNull(endsWith + 2)
    if (result?.opcode != Opcode.MOVE_RESULT || branch?.opcode != Opcode.IF_EQZ || (branch as OneRegisterInstruction).registerA != result.registerA) {
        throw PatchException("${method.name} doesn't skip an element whose tag isn't a preference")
    }
    val skip = (branch as BuilderOffsetInstruction).target.location.index
    // The tag comes from the parser: `parser.getName()`, then its result.
    val getName = code.getOrNull(endsWith - 3) as? FiveRegisterInstruction
    val getNameReference = getName?.getReference<MethodReference>()
    val tag = (code[endsWith] as? FiveRegisterInstruction)?.registerC
    if (getName == null || getNameReference?.name != "getName" || getNameReference.definingClass != "Lorg/xmlpull/v1/XmlPullParser;" ||
        tag == null || (code.getOrNull(endsWith - 2) as? OneRegisterInstruction)?.registerA != tag
    ) {
        throw PatchException("${method.name} doesn't read the tag from its parser")
    }
    val parser = getName.registerC
    val at = endsWith + 3
    val free = try {
        method.getFreeRegisterProvider(at, 3, parser).let { provider -> List(3) { provider.getFreeRegister4Bit() } }
    } catch (e: Exception) {
        throw PatchException("${method.name} has no three free registers after its tag check: ${e.message}")
    }
    if (parser > 15) throw PatchException("${method.name} keeps its parser in v$parser, out of reach of a call")
    val (namespace, name, visible) = free
    return Edit(1) {
        method.addInstructionsWithLabels(
            at,
            """
            const-string v$namespace, "$APP_NAMESPACE"
            const-string v$name, "isPreferenceVisible"
            const/4 v$visible, 0x1
            invoke-interface { v$parser, v$namespace, v$name, v$visible }, Landroid/util/AttributeSet;->getAttributeBooleanValue(Ljava/lang/String;Ljava/lang/String;Z)Z
            move-result v$visible
            if-eqz v$visible, :skip
        """,
            ExternalLabel("skip", method.getInstruction(skip)),
        )
    }
}

/** Hides a preference, which code can still look up by its key. */
private fun Document.hide(preference: Element) {
    if (!documentElement.hasAttribute("xmlns:app")) documentElement.setAttribute("xmlns:app", APP_NAMESPACE)
    preference.setAttribute("app:isPreferenceVisible", "false")
}
