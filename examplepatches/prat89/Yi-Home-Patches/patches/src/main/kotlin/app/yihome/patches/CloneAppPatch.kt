package app.yihome.patches

import app.morphe.patcher.patch.*
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import org.w3c.dom.Document
import org.w3c.dom.Element
import java.util.logging.Logger

private const val ORIGINAL = "com.ants360.yicamera.international"
private const val CLONE = "$ORIGINAL.clone"
private const val LABEL = "YI Home Clone"
private const val ANDROID = "http://schemas.android.com/apk/res/android"
private const val FB_PREFIX = "com.facebook.app.FacebookContentProvider"
private const val FB_CLONE_PREFIX = "$CLONE.FacebookContentProvider"
private const val FB_ID = "1575139842724297"
private val log = Logger.getLogger("YIHomeClone")

private data class Site(val owner: String, val name: String, val parameters: String,
                        val returns: String, val old: String, val new: String)
private data class Edit(val method: MutableMethod, val index: Int, val register: Int, val site: Site)
private val sites = listOf(
    Site("Lcom/ants360/yicamera/AntsApplication;", "attachBaseContext", "Landroid/content/Context;", "V", ORIGINAL, CLONE),
    Site("Lcom/xiaomi/assemble/control/MiFirebaseMessagingService;", "setNotification", "Lcom/google/firebase/messaging/RemoteMessage\$Notification;Ljava/lang/String;", "V", "android.resource://$ORIGINAL/raw/", "android.resource://$CLONE/raw/"),
    Site("Lcom/ants360/yicamera/activity/MainActivity;", "Q2", "", "V", "android.resource://$ORIGINAL/raw/doorbell_ring_sound", "android.resource://$CLONE/raw/doorbell_ring_sound"),
    Site("Lcom/ants360/yicamera/activity/MainActivity;", "Q2", "", "V", "android.resource://$ORIGINAL/raw/pro_security_alarm", "android.resource://$CLONE/raw/pro_security_alarm"),
    Site("Lcom/facebook/internal/Validate;", "hasContentProvider", "Landroid/content/Context;", "V", FB_PREFIX, FB_CLONE_PREFIX),
    Site("Lcom/facebook/FacebookContentProvider\$Companion;", "getAttachmentUrl", "Ljava/lang/String;Ljava/util/UUID;Ljava/lang/String;", "Ljava/lang/String;", "content://$FB_PREFIX", "content://$FB_CLONE_PREFIX"),
)

private fun resolve(site: Site): Edit {
    val method = mutableClassDefBy(site.owner).methods.singleOrNull {
        it.name == site.name && it.parameterTypes.joinToString("") == site.parameters && it.returnType == site.returns
    } ?: throw PatchException("[YI Clone] Missing method: ${site.owner}->${site.name}")
    val instructions = method.implementation?.instructions ?: throw PatchException("[YI Clone] No implementation: $site")
    val matches = instructions.withIndex().filter { (_, instruction) ->
        ((instruction as? ReferenceInstruction)?.reference as? StringReference)?.string == site.old && instruction is OneRegisterInstruction
    }
    val match = matches.singleOrNull() ?: throw PatchException("[YI Clone] Expected one string match: $site, found ${matches.size}")
    return Edit(method, match.index, (match.value as OneRegisterInstruction).registerA, site)
}

private fun Element.androidAttr(name: String): String = getAttributeNS(ANDROID, name).ifEmpty { getAttribute("android:$name") }
private fun Element.setAndroid(name: String, value: String) {
    if (hasAttribute("android:$name") && !hasAttributeNS(ANDROID, name)) setAttribute("android:$name", value)
    else setAttributeNS(ANDROID, "android:$name", value)
}
private fun Document.elements(tag: String): List<Element> = getElementsByTagName(tag).let { nodes ->
    (0 until nodes.length).map { nodes.item(it) as Element }
}
private fun localName(value: String): String = when {
    value.startsWith("$ORIGINAL.") -> CLONE + value.removePrefix(ORIGINAL)
    value == ORIGINAL -> CLONE
    else -> value
}

// Kept separate from bytecode mutation for validation and reproducible manifest tests.
internal fun rewriteCloneManifest(doc: Document) {
    val root = doc.documentElement
    if (root.getAttribute("package") != ORIGINAL || root.androidAttr("sharedUserId").isNotEmpty())
        throw PatchException("[YI Clone] Unexpected manifest package or shared UID")
    val providers = doc.elements("provider")
    val oldAuthorities = providers.flatMap { it.androidAttr("authorities").split(';') }
    if (oldAuthorities.size != 22 || oldAuthorities.distinct().size != 22 ||
        oldAuthorities.count { it.startsWith("$ORIGINAL.") } != 21 || "$FB_PREFIX$FB_ID" !in oldAuthorities)
        throw PatchException("[YI Clone] Unexpected provider authorities: $oldAuthorities")
    val permissions = doc.elements("permission").filter { it.androidAttr("name").startsWith("$ORIGINAL.") }
    if (permissions.size != 2) throw PatchException("[YI Clone] Expected two app-owned permissions")
    val application = doc.elements("application").single()
    val launcher = doc.elements("activity").singleOrNull {
        it.androidAttr("name") == "com.ants360.yicamera.activity.SplashActivity"
    } ?: throw PatchException("[YI Clone] Launcher activity not found")

    // Do not rename Java classes. Resolve relative class names against the old package first.
    for (element in doc.elements("*")) {
        if (element.tagName in setOf("application", "activity", "activity-alias", "service", "receiver", "provider", "instrumentation")) {
            for (attr in listOf("name", "targetActivity", "parentActivityName", "appComponentFactory", "backupAgent")) {
                val old = element.androidAttr(attr)
                if (old.startsWith('.')) element.setAndroid(attr, ORIGINAL + old)
                else if (old.isNotEmpty() && !old.contains('.') && !old.startsWith('@')) element.setAndroid(attr, "$ORIGINAL.$old")
            }
        }
        if (element.tagName in setOf("permission", "permission-tree", "permission-group", "uses-permission", "uses-permission-sdk-23")) {
            val old = element.androidAttr("name")
            if (localName(old) != old) element.setAndroid("name", localName(old))
        }
        for (attr in listOf("permission", "readPermission", "writePermission", "permissionGroup", "process", "targetPackage")) {
            val old = element.androidAttr(attr)
            if (localName(old) != old) element.setAndroid(attr, localName(old))
        }
        val affinity = element.androidAttr("taskAffinity")
        if (affinity.startsWith('.')) element.setAndroid("taskAffinity", CLONE + affinity)
        else if (localName(affinity) != affinity) element.setAndroid("taskAffinity", localName(affinity))
        // Package-derived callback names, not shared third-party schemes or service IDs.
        if (element.tagName == "data") {
            for (attr in listOf("host", "path", "pathPrefix", "scheme")) {
                val old = element.androidAttr(attr)
                val new = when {
                    old == ORIGINAL -> CLONE
                    old == "cct.$ORIGINAL" -> "cct.$CLONE"
                    old == "/$ORIGINAL" || old.startsWith("/$ORIGINAL/") -> old.replace("/$ORIGINAL", "/$CLONE")
                    else -> old
                }
                if (new != old) element.setAndroid(attr, new)
            }
        }
    }
    for (provider in providers) {
        val old = provider.androidAttr("authorities")
        val new = if (old == "$FB_PREFIX$FB_ID") "$FB_CLONE_PREFIX$FB_ID" else localName(old)
        if (new == old) throw PatchException("[YI Clone] Unchanged provider: $old")
        provider.setAndroid("authorities", new)
        log.info("[YI Clone] Provider $old -> $new")
    }
    root.setAttribute("package", CLONE)
    application.setAndroid("label", LABEL)
    launcher.setAndroid("label", LABEL)
    val newAuthorities = providers.map { it.androidAttr("authorities") }
    if (newAuthorities.toSet().size != 22 || newAuthorities.any { it in oldAuthorities })
        throw PatchException("[YI Clone] Provider collision remains")
    log.info("[YI Clone] Manifest: 22 providers, 2 custom permissions, package=$CLONE")
}

val cloneAppPatch = patch(
    name = "Clone app",
    description = "Installs YI Home Clone beside the original, with its own package, provider authorities, permissions and local app data.",
    default = true,
) {
    category("General")
    compatibleWith(Compatibility(name = "YI Home", packageName = ORIGINAL,
        targets = listOf(AppTarget(version = "7.0.4_20261208034542"), AppTarget(version = "7.0.5_20261223112652"))))
    execute {
        val edits = sites.map(::resolve)
        document("AndroidManifest.xml").use { rewriteCloneManifest(it) }
        for (edit in edits) {
            // Jumbo form also works when a merged DEX has more than 65535 strings.
            edit.method.replaceInstruction(edit.index, "const-string/jumbo v${edit.register}, \"${edit.site.new}\"")
            log.info("[YI Clone] ${edit.site.owner}->${edit.site.name}: ${edit.site.old} -> ${edit.site.new}")
        }
        log.info("[YI Clone] Applied ${edits.size} bytecode string changes; v0.1.1")
    }
}
