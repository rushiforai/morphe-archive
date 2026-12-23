/*
 * Forked from https://github.com/SysAdminDoc/HushMessenger at 5ec0837a (GPL-3.0),
 * modified for HushTelegram (Telegram), 2026.
 *
 * The manifest rename there is adapted from https://github.com/rushiranpise/morphe-patches
 * at e3bb3af5 (GPL-3.0).
 */
package app.morphe.patches.telegram.misc.clone

import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.patch.stringOption
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.telegram.misc.branding.checkedAppName
import app.morphe.patches.telegram.misc.maps.readResourceXml
import app.morphe.util.names.replaceInstruction
import app.morphe.util.names.tgMutableClassDefBy
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import org.w3c.dom.Document
import org.w3c.dom.Element

private const val PATCH = "Install as a separate app"

/**
 * Morphe Manager files a build as a clone, with its own card and its own saved patches, only when a
 * picked patch has an option with exactly this key and the APK came out under another package name.
 */
internal const val COPY_ID_OPTION = "packageName"
internal const val COPY_NAME_OPTION = "cloneAppName"

/** The app ID option left alone: the app's own ID with [COPY_SUFFIX] on the end. */
internal const val DEFAULT_COPY_ID = "Default"
private const val COPY_SUFFIX = ".hush"
private const val MAX_COPY_ID = 150
private val COPY_ID = Regex("^[a-zA-Z][a-zA-Z0-9_]*(\\.[a-zA-Z][a-zA-Z0-9_]*)+$")

/** The Telegram apps' own IDs. A copy under one of them would replace or refuse to install beside the real one. */
private val TAKEN = setOf(
    AppCompatibilities.TELEGRAM_PACKAGE, AppCompatibilities.TELEGRAM_WEB_PACKAGE, "org.telegram.messenger.beta",
    AppCompatibilities.PLUS_PACKAGE, "org.telegram.plus.beta",
)

/** The kinds of contact entry Telegram adds to the phone's contacts, named after its account type. */
private const val CONTACT_KIND = "vnd.android.cursor.item/vnd."
private const val ACCOUNT_MANAGER = "Landroid/accounts/AccountManager;"

/** What Telegram's code adds to its bare app ID to name its file provider. */
private const val PROVIDER_SUFFIX = ".provider"

/** The providers Telegram's code names whole, without the app ID in front. */
private val NAMED_PROVIDERS = setOf("provider", "notification_image_provider", "plus_provider")

/** Plus Messenger's provider for shared themes, which its code names in content addresses. */
private const val CONTENT_PROVIDER = ".android.provider.content"

/** Telegram's account and contacts files, with how many names each one holds. */
internal val ACCOUNT_FILES = mapOf(
    "res/xml/auth.xml" to 1, "res/xml/auth_menu.xml" to 1, "res/xml/contacts.xml" to 3, "res/xml/sync_contacts.xml" to 1,
)

private class Copy(val own: String, val id: String, val name: String?)

private var requested: Copy? = null

private fun refuse(why: String): Nothing = throw PatchException("$PATCH: $why. Nothing was changed.")

private fun requireShape(valid: Boolean, why: String) {
    if (!valid) refuse(why)
}

/**
 * The manifest and the account files, once every other patch has added its own parts. They are
 * checked on read-only copies before the code changes, so a build this can't rename is refused whole.
 */
internal val cloneManifestPatch = resourcePatch {
    execute {
        requested = null
        val manifest = readResourceXml(this["AndroidManifest.xml"], PATCH)
        val own = manifest.documentElement.getAttribute("package")
        manifest.renameForCopy(own, own + COPY_SUFFIX, null)
        for ((path, names) in ACCOUNT_FILES) {
            decode(path)
            val file = get(path, false)
            requireShape(file.isFile, "Telegram's $path is missing")
            requireShape(readResourceXml(file, PATCH).renameAccount(own, own + COPY_SUFFIX) == names, "Telegram's $path has another shape")
        }
    }
    finalize {
        val copy = requested ?: return@finalize
        requested = null
        document("AndroidManifest.xml").use { it.renameForCopy(copy.own, copy.id, copy.name) }
        for (path in ACCOUNT_FILES.keys) document(path).use { it.renameAccount(copy.own, copy.id) }
    }
}

@Suppress("unused")
val cloneInstallPatch = bytecodePatch(
    name = PATCH,
    description = "Installs your patched Telegram or Plus Messenger next to the one you already have, as an app of its own " +
        "with its own name, sign-in and files. The original stays as it is, so there's nothing to uninstall. Google's " +
        "push service may not reach the copy. If messages come late, turn on Telegram's Keep-Alive Service or use " +
        "UnifiedPush notifications. It isn't selected by default. Turn on Expert mode in Morphe Manager to pick it " +
        "and name the copy.",
    default = false,
) {
    category("Settings")
    compatibleWith(*AppCompatibilities.telegram())
    dependsOn(cloneManifestPatch)
    val packageName by stringOption(
        key = COPY_ID_OPTION, default = DEFAULT_COPY_ID, title = "App ID",
        description = "What Android knows the copy by. $DEFAULT_COPY_ID adds $COPY_SUFFIX to the app's own ID, such as " +
            "${AppCompatibilities.PLUS_PACKAGE}$COPY_SUFFIX. For more copies, give each one its own ID: words joined by " +
            "dots, each starting with a letter.",
        required = true,
    ) { isCopyIdOption(it) }
    val appName by stringOption(
        key = COPY_NAME_OPTION, default = null, title = "App name",
        description = "The name under the copy's icon, up to 30 characters. Leave it empty for Telegram Clone or Plus Clone.",
        required = false,
    )
    execute {
        val own = packageMetadata.packageName
        val id = copyId(packageName, own)
        val name = checkedAppName(appName, PATCH, COPY_NAME_OPTION)
        moveOwnNames(own, id)
        requested = Copy(own, id, name)
    }
}

internal fun isCopyIdOption(raw: String?): Boolean =
    raw.isNullOrBlank() || raw.trim() == DEFAULT_COPY_ID || isCopyId(raw.trim())

internal fun isCopyId(id: String): Boolean =
    id.length <= MAX_COPY_ID && COPY_ID.matches(id) && TAKEN.none { it.equals(id, ignoreCase = true) }

/** The ID the option names, or [own] with [COPY_SUFFIX] when it was left alone. */
internal fun copyId(raw: String?, own: String): String {
    val id = raw?.trim().orEmpty()
    if (id.isEmpty() || id == DEFAULT_COPY_ID) return own + COPY_SUFFIX
    if (!isCopyId(id)) refuse("\"$id\" can't be the copy's app ID. Use words joined by dots, each starting with a letter, and not Telegram's own")
    return id
}

/** The name under the copy's icon when none was typed. */
internal fun defaultCopyName(own: String): String =
    if (own == AppCompatibilities.PLUS_PACKAGE) "Plus Clone" else "Telegram Clone"

/** The account type Telegram keeps its contacts under. telegram.org's build shares the Play build's. */
internal fun accountType(own: String): String =
    if (own == AppCompatibilities.PLUS_PACKAGE) own else AppCompatibilities.TELEGRAM_PACKAGE

/** [text] with the copy's ID in it when it names something of the app's own by itself, or null. */
internal fun movedName(text: String, own: String, copy: String): String? {
    val contacts = CONTACT_KIND + accountType(own)
    return when {
        text == "package:$own" -> "package:$copy"
        text.startsWith("$own.") && text.removePrefix("$own.") in NAMED_PROVIDERS -> copy + text.removePrefix(own)
        text.startsWith("content://$own$CONTENT_PROVIDER/") -> "content://$copy" + text.removePrefix("content://$own")
        text.startsWith("$contacts.") -> CONTACT_KIND + copy + text.removePrefix(contacts)
        else -> null
    }
}

/**
 * Every string this method loads that has to name the copy, by instruction. The bare app ID counts
 * where the method builds the file provider's name from it, and the bare account type where the
 * method asks Android's account manager. Anywhere else, such as the Play purchase report Plus sends
 * its own server, the bare ID stays the original's.
 */
internal fun Method.ownNames(own: String, copy: String): Map<Int, String> {
    val type = accountType(own)
    val moved = linkedMapOf<Int, String>()
    val bare = mutableListOf<Pair<Int, String>>()
    var provider = false
    var accounts = false
    implementation?.instructions?.forEachIndexed { index, instruction ->
        when (val reference = (instruction as? ReferenceInstruction)?.reference) {
            is StringReference -> when (val text = reference.string) {
                PROVIDER_SUFFIX -> provider = true
                own, type -> bare += index to text
                else -> movedName(text, own, copy)?.let { moved[index] = it }
            }
            is MethodReference -> if (reference.definingClass == ACCOUNT_MANAGER) accounts = true
        }
    }
    for ((index, text) in bare) if (provider && text == own || accounts && text == type) moved[index] = copy
    return moved
}

private class OwnNames(val host: ClassDef, val name: String, val parameters: List<String>, val result: String, val to: Map<Int, String>)

/**
 * Points Telegram's code at the copy's own file providers, contacts account and App info page. A copy
 * that kept the original's would hand other apps files through a provider that isn't its own, which
 * Android refuses. The extension reads the running app's ID instead, so its classes are left alone.
 */
internal fun BytecodePatchContext.moveOwnNames(own: String, copy: String) {
    val found = mutableListOf<OwnNames>()
    classDefForEach { cls ->
        if (cls.type.startsWith("Lapp/hushtelegram/")) return@classDefForEach
        for (method in cls.methods) {
            val names = method.ownNames(own, copy)
            if (names.isNotEmpty()) found += OwnNames(cls, method.name, method.parameterTypes.map { it.toString() }, method.returnType, names)
        }
    }
    val names = found.flatMap { it.to.values }.toSet()
    requireShape("$copy$PROVIDER_SUFFIX" in names, "Telegram's code no longer names its file provider")
    for (kind in listOf("profile", "call", "call.video")) {
        requireShape("$CONTACT_KIND$copy.android.$kind" in names, "Telegram's code no longer names its $kind contact entry")
    }
    for (site in found) {
        val method = tgMutableClassDefBy(site.host).methods.single {
            it.name == site.name && it.returnType == site.result && it.parameterTypes.map(CharSequence::toString) == site.parameters
        }
        // One string load for another in the same register, so nothing moves and every label stays put.
        for ((index, text) in site.to) {
            val load = method.implementation!!.instructions[index]
            val opcode = if (load.opcode == Opcode.CONST_STRING_JUMBO) "const-string/jumbo" else "const-string"
            method.replaceInstruction(index, "$opcode v${(load as OneRegisterInstruction).registerA}, \"$text\"")
        }
    }
}

private fun Document.all(tag: String): List<Element> =
    getElementsByTagName(tag).let { nodes -> (0 until nodes.length).map { nodes.item(it) as Element } }

private val PERMISSION_ATTRIBUTES = listOf("android:permission", "android:readPermission", "android:writePermission")
private val PERMISSION_TAGS = setOf("permission", "uses-permission", "uses-permission-sdk-23")

/**
 * Moves what the manifest names after the app's ID to [copy]: the package, the permissions it declares,
 * its providers, its contact entries and its task names. Two apps can't declare one permission or
 * provider, and Android puts screens with one task name in the same task even across apps. Component
 * names stay, since they name classes. [name] goes under the icon, or [defaultCopyName] when there is
 * none and no other patch wrote one. Everything that can refuse comes before the first change.
 */
internal fun Document.renameForCopy(own: String, copy: String, name: String?) {
    val manifest = documentElement
    requireShape(manifest.tagName == "manifest" && manifest.getAttribute("package") == own, "the manifest isn't $own's")
    val application = all("application").singleOrNull() ?: refuse("the manifest's application is missing or ambiguous")
    val permissions = all("permission").map { it.getAttribute("android:name") }
    permissions.firstOrNull { !it.startsWith("$own.") }?.let { refuse("Telegram declares the permission $it, which only one app can") }
    val providers = all("provider").filter { it.parentNode === application }.associateWith { provider ->
        val authorities = provider.getAttribute("android:authorities").split(';').map { it.trim() }.filter { it.isNotEmpty() }
        requireShape(authorities.isNotEmpty(), "${provider.getAttribute("android:name")} has no address")
        authorities.firstOrNull { !it.startsWith("$own.") }?.let { refuse("Telegram's provider $it can't be renamed") }
        authorities.joinToString(";") { copy + it.removePrefix(own) }
    }

    for ((provider, authorities) in providers) provider.setAttribute("android:authorities", authorities)
    for (element in all("*")) {
        val named = if (element.tagName in PERMISSION_TAGS) PERMISSION_ATTRIBUTES + "android:name" else PERMISSION_ATTRIBUTES
        for (attribute in named) {
            val permission = element.getAttribute(attribute)
            if (permission in permissions) element.setAttribute(attribute, copy + permission.removePrefix(own))
        }
        val task = element.getAttribute("android:taskAffinity")
        // A task name that starts with a colon is already relative to the package.
        if (task.isNotEmpty() && !task.startsWith(":")) {
            element.setAttribute("android:taskAffinity", if (task.startsWith("$own.")) copy + task.removePrefix(own) else "$copy.$task")
        }
        moveContactKind(element, own, copy)
    }
    if (name != null || application.getAttribute("android:label").startsWith("@")) {
        application.setAttribute("android:label", name ?: defaultCopyName(own))
    }
    manifest.setAttribute("package", copy)
}

private fun moveContactKind(element: Element, own: String, copy: String): Boolean {
    val moved = movedName(element.getAttribute("android:mimeType"), own, copy) ?: return false
    element.setAttribute("android:mimeType", moved)
    return true
}

/**
 * Names the copy in one of [ACCOUNT_FILES]: the account its contacts are kept under, the kinds of
 * entry it adds to them, and the app its account page opens. Says how many names it changed.
 */
internal fun Document.renameAccount(own: String, copy: String): Int {
    var moved = 0
    for (element in all("*")) {
        for (attribute in listOf("android:accountType", "android:targetPackage")) {
            if (element.getAttribute(attribute) != accountType(own)) continue
            element.setAttribute(attribute, copy)
            moved++
        }
        if (moveContactKind(element, own, copy)) moved++
    }
    return moved
}
