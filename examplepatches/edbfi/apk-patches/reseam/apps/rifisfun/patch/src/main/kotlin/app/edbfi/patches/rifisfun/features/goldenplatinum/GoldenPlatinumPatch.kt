// SPDX-License-Identifier: AGPL-3.0-or-later

package app.edbfi.patches.rifisfun.features.goldenplatinum

import app.edbfi.patches.rifisfun.RifPatchStrings
import app.edbfi.patches.rifisfun.checkStockPreferenceScreen
import app.edbfi.patches.rifisfun.editStockPreferenceScreen
import app.edbfi.patches.rifisfun.requirePreference
import app.edbfi.patches.rifisfun.rifIsFun
import app.edbfi.patches.rifisfun.stockPreferenceScreen
import app.reseam.patch.MethodTarget
import app.reseam.patch.PatchRuntime
import app.reseam.patch.Type
import app.reseam.patch.XmlDocument
import app.reseam.patch.XmlElement
import app.reseam.patch.after
import app.reseam.patch.alwaysReturn
import app.reseam.patch.before
import app.reseam.patch.classTarget
import app.reseam.patch.dex.AccessFlags
import app.reseam.patch.dex.Opcode
import app.reseam.patch.dex.fieldRef
import app.reseam.patch.dex.opcode
import app.reseam.patch.klass
import app.reseam.patch.method
import app.reseam.patch.methodTarget
import app.reseam.patch.methods
import app.reseam.patch.patch
import app.reseam.patch.points

private const val RIF = "com.andrewshu.android.reddit."
private const val SETTINGS = RIF + "settings."
private const val ALBUM_ADS = RIF + "ads.ImageAlbumAdViewHelper"

/** The paid build's package. A feature is "pro" where the app compares its own package name to it. */
private const val PAID_PACKAGE = "com.andrewshu.android.redditdonation"

// The pro checks this version has: tablet layout, cards, the native gallery and album viewers, custom themes and
// their scripts, moderator tools, Reddit's visited-links sync, synccit and new post notifications.
private const val PRO_CHECKS = 24

private const val ADS = "ADS_ENABLED"
private const val SYNCCIT = "SYNCCIT_ENABLED"
private const val SYNCCIT_SETTINGS = "SYNCCIT_PREFS"
private const val NEW_POSTS = "ENABLE_NEW_POST_NOTIFICATIONS"
private const val MANAGE_NEW_POSTS = "MANAGE_NEW_POST_NOTIFICATIONS"
private const val REQUIRES_ADS = "Requires ads enabled"
private const val APP_NAMESPACE = "http://schemas.android.com/apk/res-auto"
private const val HIDDEN = "app:isPreferenceVisible"
private const val PREFERENCES = "android.content.SharedPreferences"

/**
 * The getter of the app's in-memory copy of the boolean setting [key]. The settings class, renamed by R8, reads each
 * setting with `getBoolean(key, default)` and hands it to its setter, which only stores the value in a field. The
 * getter is the one `()Z` method of that class that only returns that field.
 */
private fun settingGetter(key: String): MethodTarget {
    val reader = method("Load rif's settings, $key among them") {
        params(PREFERENCES)
        strings(key)
        calls { owner(PREFERENCES); name("getBoolean") }
    }
    val setter = reader.points("Read the setting stored under $key") {
        string(key)
        then(within = 2) { invokeInterface { owner(PREFERENCES); name("getBoolean"); params(Type.String, Type.Boolean) } }
    }.single().next { invokeVirtual { params(Type.Boolean); returns(Type.Void) } }.callee()
    return methodTarget("Getter of $key") {
        check(setter.owner == reader.owner) { "The setting $key goes to ${setter.descriptor}, not to its own class" }
        val store = setter.method.instructions
        val field = store.firstOrNull()?.fieldRef
        check(store.size == 2 && store[0].opcode == Opcode.IPUT_BOOLEAN && store[1].opcode == Opcode.RETURN_VOID && field != null) {
            "The setter of $key doesn't just store it"
        }
        val getters = setter.method.classDef.methods.filter { method ->
            !method.isStatic && method.parameterTypes.isEmpty() && method.returnType == "Z" &&
                method.instructions.let { it.size == 2 && it[0].opcode == Opcode.IGET_BOOLEAN && it[0].fieldRef == field && it[1].opcode == Opcode.RETURN }
        }
        getters.singleOrNull() ?: error("Expected one getter of $key, found ${getters.size}")
    }
}

private val adsEnabled = settingGetter(ADS)
private val synccitEnabled = settingGetter(SYNCCIT)
private val newPostsEnabled = settingGetter(NEW_POSTS)

/**
 * Every method that compares the package name to [PAID_PACKAGE] and calls [adsEnabled], the getter of the "Ads & pro
 * features" setting. Methods that hold the paid package's name for anything else (the app's own packages left out of
 * "Open with", app link verification, importing the free app's settings into the paid one) don't call it.
 */
private val proMethods = methods("Check for the paid build or ads on") {
    strings(PAID_PACKAGE)
    calls(adsEnabled)
}

/**
 * The settings screens' checks of the "Ads & pro features" setting. Each runs only when `R.bool.built_with_ads`, false
 * in the paid build, is true: it greys out the pro settings while the setting is off. Each is a method of a settings
 * fragment, whose names R8 kept, that reads "ADS_ENABLED" and asks Resources.getBoolean once.
 */
private val builtWithAdsMethods = methods("Grey out the pro settings while ads are off") {
    strings(ADS)
    calls { owner("android.content.res.Resources"); name("getBoolean") }
    custom { owner.startsWith("L${SETTINGS.replace('.', '/')}") && owner.endsWith("SettingsFragment;") }
}

/** Wraps an album's adapter in one that slots ads between the images. */
private val albumAdapter = klass(ALBUM_ADS).method("newRecyclerAdapter") {
    paramCount(2)
    param(0, "android.app.Activity")
}

/** Whether the album ad helper may show ads: ads on, and not hidden for a Reddit Premium account. */
private val albumAdsOn = klass(ALBUM_ADS).method("isAdsEnabledAndUnblocked") {
    params()
    returns(Type.Boolean)
}

/**
 * The new post push backend's static initializer. Its class finds the backend by reflection, Firebase by its class and
 * Amazon's by name; R8 renamed the class.
 */
private val newPostPushInit = method("Set up the new post push backend") {
    name("<clinit>")
    strings("com.andrewshu.android.reddit.notifynew.adm.NewPostAmazonTokens")
}

private val newPostPush = classTarget("new post push backend") { newPostPushInit.method.classDef }

/** Whether the new post push backend is available. R8 renamed the method. */
private val newPostPushAvailable = method("Whether new post push is available") {
    inClass(newPostPush)
    flags(AccessFlags.PUBLIC)
    params()
    returns(Type.Boolean)
}

/**
 * Settings Search's reader of one settings screen: it walks the screen's XML and lists each element whose tag ends in
 * "Preference" and whose title or summary holds the query. It doesn't ask whether the screen shows the element. R8
 * renamed its class and method.
 */
private val searchParser = method("Settings Search's reader of one screen") {
    params("android.content.Context", Type.String, Type.Int, Type.String)
    returns("java.util.ArrayList")
    strings("Preference", "title", "summary", "key")
}

/**
 * The theme screen's request to redditthemes.com, for its list of downloadable themes or for a theme picked from it,
 * with the app's fixed account there. R8 renamed the method.
 */
private val themeShopRequest = method("Ask redditthemes.com for the theme list") {
    inClass(klass(RIF + "theme.shop.ThemeShopActivity"))
    params()
    returns(Type.Void)
    strings("rif4134@redditthemes.com")
}

/**
 * The paid build is a package of its own; the free one has the same features while its "Ads & pro features" setting is
 * on. Each pro check asks both: here the package comparison passes, so the setting only switches ads, as the paid
 * build has none. The package name itself stays, as the account type, providers and push messages are keyed on it.
 * Synccit and new post notifications need servers that are gone: they stay off, and their settings are hidden.
 */
val goldenPlatinum = patch(RifPatchStrings.enableGoldenPlatinum) {
    description(RifPatchStrings.enableGoldenPlatinumDescription)
    compatibleWith(rifIsFun)

    execute {
        // `"…redditdonation".equals(packageName)`: every literal is the receiver of a comparison, and its result is
        // what the check reads.
        val literals = proMethods.points("Load the paid package's name") { string(PAID_PACKAGE) }.all.size
        val proChecks = proMethods.points("Compare the package name to the paid build's") {
            invokeVirtual { owner("java.lang.String"); name("equals"); params("java.lang.Object"); returns(Type.Boolean) }
            argument(0) { string(PAID_PACKAGE) }
            then { opcode(Opcode.MOVE_RESULT) }
        }.all
        check(literals == PRO_CHECKS && proChecks.size == PRO_CHECKS) {
            "Expected $PRO_CHECKS pro checks, found ${proChecks.size} comparisons of $literals literals"
        }
        val paid = proChecks.map { it.captureAs("paid", Type.Boolean) }
        val builtWithAds = builtWithAdsMethods.all.map { target ->
            target.points("Read built_with_ads") {
                invokeVirtual { owner("android.content.res.Resources"); name("getBoolean") }
                then { opcode(Opcode.MOVE_RESULT) }
            }.single().captureAs("builtWithAds", Type.Boolean)
        }
        check(builtWithAds.size == 4) { "Expected 4 settings checks of built_with_ads, found ${builtWithAds.size}" }
        check(albumAdapter.returnType == albumAdapter.parameterTypes[1]) { "${albumAdapter.descriptor} doesn't wrap its adapter" }
        albumAdsOn.method
        synccitEnabled.method
        newPostsEnabled.method
        newPostPushAvailable.method
        themeShopRequest.method
        // `parser.getName().endsWith("Preference")`: the parser is the getName call's object.
        val isPreference = searchParser.points("Read the element's tag") {
            invokeInterface { owner("org.xmlpull.v1.XmlPullParser"); name("getName") }
        }.single().captureArgumentAs("parser", 0, "android.util.AttributeSet").next {
            invokeVirtual { owner("java.lang.String"); name("endsWith") }
            argument(1) { string("Preference") }
            then { opcode(Opcode.MOVE_RESULT) }
        }.captureAs("preference", Type.Boolean)
        // Points resolve when first read: resolve each now, before the first edit.
        (paid + builtWithAds + isPreference).forEach { it.index }
        val settings = editSettings()

        paid.forEach { it.after { capture("paid").assign(bool(true)) } }
        // As in the paid build, the settings screens don't grey out the pro settings while ads are off.
        builtWithAds.forEach { it.after { capture("builtWithAds").assign(bool(false)) } }
        // The free app opened albums only with ads on, so it always slotted ads between the images; with ads off now,
        // the slots would stay "Loading ad…".
        albumAdapter.before { whenFalse(thisObject.call(albumAdsOn)) { returnValue(param(1)) } }
        // synccit.com no longer answers (Cloudflare 522); rifnotifier.talklittle.com has no address. The new post
        // setting goes off too, so a new push token doesn't subscribe again and the drawer shows no notify badge.
        synccitEnabled.alwaysReturn(false)
        newPostsEnabled.alwaysReturn(false)
        newPostPushAvailable.alwaysReturn(false)
        // The theme list stays empty, so the screen asks redditthemes.com for nothing.
        themeShopRequest.alwaysReturn()
        // Settings Search leaves out what the settings screens hide, as it leaves out an element that isn't a preference.
        isPreference.after {
            val preference = capture("preference")
            whenTrue(preference) {
                preference.assign(
                    capture("parser").callInterface(
                        "android.util.AttributeSet",
                        "getAttributeBooleanValue",
                        "(Ljava/lang/String;Ljava/lang/String;Z)Z",
                        string(APP_NAMESPACE),
                        string("isPreferenceVisible"),
                        bool(true),
                    ),
                )
            }
        }
        settings()
    }
}

/** Checks the settings, theme screen and their texts, and returns the edit that hides and rewords them. */
private fun PatchRuntime.editSettings(): () -> Unit {
    val checkbox = SETTINGS + "CheckIfEnabledCheckBoxPreference"
    // The pro settings' summaries start "Requires ads enabled".
    val requiresAds = resources.names("string").mapNotNull { name ->
        resources.getString(name)?.takeIf { it.startsWith(REQUIRES_ADS) }?.let { name to it }
    }
    check(requiresAds.size == 7) { "Expected 7 settings that say \"$REQUIRES_ADS\", found ${requiresAds.size}" }
    listOf("pref_ads_enabled", "pref_ads_enabled_summary").forEach { checkNotNull(resources.getString(it)) { "No string $it" } }
    checkNotNull(resources.id("attr", "isPreferenceVisible")) { "No attr isPreferenceVisible" }
    listOf("general_preferences", "about_preferences", "history_preferences", "notification_preferences").forEach {
        checkStockPreferenceScreen(it, "app", APP_NAMESPACE)
    }
    stockPreferenceScreen("general_preferences").use { general ->
        val dependency = general.requirePreference("MODERATOR_ENABLED", checkbox)["android:dependency"]
        check(dependency == ADS) { "MODERATOR_ENABLED depends on $dependency, not $ADS" }
    }
    stockPreferenceScreen("about_preferences").use { it.requirePreference("UPGRADE", "Preference") }
    stockPreferenceScreen("history_preferences").use { history ->
        history.requirePreference(SYNCCIT, checkbox)
        history.requirePreference(SYNCCIT_SETTINGS, "Preference")
    }
    stockPreferenceScreen("notification_preferences").use { it.newPostRows() }
    val shopIds = listOf("downloadable_themes_heading", "theme_count", "grid_for_sale").map { checkNotNull(resources.id("id", it)) }
    val refreshId = checkNotNull(resources.id("id", "menu_refresh"))
    resources.xml("layout", "theme_activity").use { themes ->
        val shop = shopIds.map { themes.withId(it) }
        check(shop.none { it["android:visibility"] != null }) { "The theme list already sets its visibility" }
    }
    resources.xml("menu", "themeshop").use { it.withId(refreshId) }

    return {
        check(resources.setString("pref_ads_enabled", "Show ads"))
        check(resources.setString("pref_ads_enabled_summary", "Pro features stay on either way"))
        requiresAds.forEach { (name, text) -> check(resources.setString(name, text.removePrefix(REQUIRES_ADS).removePrefix(".").trim())) }
        stockPreferenceScreen("general_preferences").use { general ->
            general.requirePreference("MODERATOR_ENABLED", checkbox).removeAttribute("android:dependency")
        }
        // Opens the paid app's Play Store page.
        hide("about_preferences") { listOf(requirePreference("UPGRADE", "Preference")) }
        hide("history_preferences") { listOf(requirePreference(SYNCCIT, checkbox), requirePreference(SYNCCIT_SETTINGS, "Preference")) }
        // Settings Search lists preferences, not categories: hiding the category doesn't keep its rows out.
        hide("notification_preferences") { newPostRows().let { (category, rows) -> listOf(category) + rows } }
        // The theme screen's list of downloadable themes, and its menu's only item, which refreshes it, come from
        // redditthemes.com, which has no address: the list says "Refreshing theme list…" for good.
        resources.xml("layout", "theme_activity").use { themes -> shopIds.forEach { themes.withId(it)["android:visibility"] = "gone" } }
        resources.xml("menu", "themeshop").use { it.withId(refreshId).setBool("android:visible", false) }
    }
}

/** The new post notifications category, and its two rows: the switch and its subscriptions. */
private fun XmlDocument.newPostRows(): Pair<XmlElement, List<XmlElement>> {
    val category = requirePreference(NEW_POSTS, SETTINGS + "CheckIfEnabledCheckBoxPreference").parent
    check(category?.tag == "PreferenceCategory") { "New post notifications have no category of their own" }
    val rows = category.children
    check(rows.map { it["android:key"] }.toSet() == setOf(NEW_POSTS, MANAGE_NEW_POSTS)) {
        "The new post notifications category holds more than its switch and subscriptions"
    }
    return category to rows
}

/**
 * Hides the preferences [select] finds on screen [name], which code can still look up by their key, then reads the
 * screen again to check AndroidX and Settings Search will see them hidden.
 */
private fun PatchRuntime.hide(name: String, select: XmlDocument.() -> List<XmlElement>) {
    editStockPreferenceScreen(name, "app", APP_NAMESPACE) { select().forEach { it.setBool(HIDDEN, false) } }
    stockPreferenceScreen(name).use { screen ->
        screen.select().forEach {
            val hidden = it[HIDDEN]
            check(hidden == "false") { "${it["android:key"] ?: it.tag} on $name reads $HIDDEN=$hidden after hiding it" }
        }
    }
}

private fun XmlDocument.withId(id: UInt): XmlElement {
    val reference = "@0x" + id.toString(16).padStart(8, '0')
    return findByAttribute("android:id", reference).singleOrNull() ?: error("Expected one element with id $reference")
}
