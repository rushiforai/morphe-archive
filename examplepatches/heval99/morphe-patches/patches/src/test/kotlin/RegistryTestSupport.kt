import app.template.patches.shared.hevalcontrols.HevalFeature
import app.template.patches.shared.hevalcontrols.HevalGroup
import app.template.patches.shared.hevalcontrols.HevalRegistryCodec
import com.reandroid.arsc.chunk.TableBlock
import java.io.File
import java.util.zip.ZipFile

private class ListRow(val checklist: String, val label: String, val icon: String)

/** The checklist rows of Truecaller and Samsung Keyboard, by feature id: title, short name and icon. */
private val LIST_ROWS: Map<String, ListRow> = buildMap {
    fun row(title: String, id: String, label: String, icon: String) = put(id, ListRow(title, label, icon))
    val tabs = "Hide bottom bar tabs"
    row(tabs, "truecaller.hide_assistant_tab", "Assistant, turns off Call Assistant", "app:ic_assistant")
    row(tabs, "truecaller.hide_blocking_tab", "Blocking", "app:ic_tcx_blocking_outline_24dp")
    row(tabs, "truecaller.hide_messages_tab", "Messages", "app:ic_tcx_messages_outline_24dp")
    row(tabs, "truecaller.hide_premium_tab", "Premium, also in settings", "app:ic_tcx_premium_outline_24dp")
    row(tabs, "truecaller.hide_you_tab", "You, moves the profile button to the search bar", "app:ic_tcx_person_24dp")
    row(tabs, "truecaller.hide_scam_feed", "Scam feed and its notifications", "app:ic_tcx_action_scam_feed_outline_24")
    val profile = "Hide profile menu items"
    row(profile, "truecaller.hide_profile_premium_banner", "Premium banner", "app:ic_tcx_premium_outline_24dp")
    row(profile, "truecaller.hide_profile_fraud_insurance", "Fraud insurance", "app:ic_tcx_fraud_insurance_24dp")
    row(profile, "truecaller.hide_profile_watch", "Android watch", "app:ic_outline_watch_24dp")
    row(profile, "truecaller.hide_profile_invite", "Invite friends", "app:ic_tcx_invite_outline_24dp")
    row(profile, "truecaller.hide_profile_connect", "Connect with us", "share")
    row(profile, "truecaller.hide_profile_help", "Help", "app:ic_help_24dp")
    val toolbar = "Hide buttons and links"
    row(toolbar, "samsungkeyboard.hide_galaxy_ai", "Galaxy AI, also in settings; not the Translate button", "app:ic_intelligence_galaxyai_4point_star")
    row(toolbar, "samsungkeyboard.hide_translate", "Translate", "app:ic_toolbar_translate")
    row(toolbar, "samsungkeyboard.hide_samsung_pass", "Samsung Pass", "lock")
    row(toolbar, "samsungkeyboard.hide_store_links", "Galaxy Store sticker button and Contact us", "app:ic_galaxy_store")
    row(toolbar, "samsungkeyboard.hide_bitmoji", "Bitmoji", "person")
}

/** [this] with the checklist title, short name and icon its row has; other features unchanged. */
fun HevalFeature.inItsList(): HevalFeature =
    LIST_ROWS[id]?.let { copy(checklist = it.checklist, label = it.label, icon = it.icon) } ?: this

/** Every `app:` icon of [features] must be a drawable of the app, so a renamed one fails here and not as a generic icon. */
fun assertAppIcons(apk: File, features: List<HevalFeature>) {
    val names = features.map { it.icon }.filter { it.startsWith("app:") }.map { it.removePrefix("app:") }.distinct()
    check(names.isNotEmpty()) { "no icon of the app is used" }
    val table = ZipFile(apk).use { zip -> zip.getInputStream(zip.getEntry("resources.arsc")).use { TableBlock.load(it) } }
    val missing = names.filter { table.getLocalResource("drawable", it) == null }
    check(missing.isEmpty()) { "not drawables of ${apk.parentFile.name}: $missing" }
}

/**
 * The registry string the Patch settings patch writes for [features]: each feature filed under its home group
 * ([HevalGroup.filed]) and then encoded. Smoke tests compare `Registry.encoded()` with this.
 */
fun encodeRegistry(features: List<HevalFeature>): String = HevalRegistryCodec.encode(HevalGroup.filed(features))
