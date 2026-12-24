/*
 * The package rename and the encrypted-backup lookup fix are adapted from rushiranpise/morphe-patches,
 * patches/src/main/kotlin/app/template/patches/messenger/misc/ChangePackageNamePatch.kt at
 * e3bb3af54e13ecfac60eb8bf9bdf287330f0529f. GPL-3.0. Modified for HushMessenger, 2026.
 */
package app.hushmessenger.patches.coexist

import app.hushmessenger.patches.MessengerTarget
import app.hushmessenger.patches.controls.DEFAULT_STRINGS
import app.hushmessenger.patches.controls.MANIFEST_STRINGS
import app.hushmessenger.patches.controls.SETTINGS_LABEL
import app.hushmessenger.patches.controls.SETTINGS_LABEL_NAME
import app.hushmessenger.patches.controls.SHORTCUTS_DIRECTORIES
import app.hushmessenger.patches.controls.addStrings
import app.hushmessenger.patches.controls.hookId
import app.hushmessenger.patches.controls.resolveShortcutsPath
import app.hushmessenger.patches.controls.setString
import app.hushmessenger.patches.isExtension
import app.hushmessenger.patches.messengerClasses
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.decode
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.packageMetadata
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.morphe.patcher.patch.stringOption
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.PayloadInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.SwitchPayload
import com.android.tools.smali.dexlib2.iface.instruction.ThreeRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import org.w3c.dom.Document
import org.w3c.dom.Element

internal const val CLONE_PATCH_NAME = "Clone install under another package name"
internal const val CLONE_DEFAULT_PACKAGE = "com.facebook.orca.hush"
internal const val CLONE_DEFAULT_LABEL = "Messenger Clone"
/**
 * Morphe Manager treats a patched app as a clone (its Clone chip, its own card and repatch target) only when a selected
 * patch has an option keyed exactly this (PatchRunTargeting.kt `producesClone`, `PACKAGE_NAME_OPTION_KEY`).
 */
internal const val CLONE_PACKAGE_OPTION = "packageName"
/** The string resource the clone's app name and launcher icons point at. */
internal const val CLONE_LABEL = "hush_clone_label"
private const val ORIGINAL = MessengerTarget.PACKAGE
private const val GET_PACKAGE_NAME = "Landroid/content/Context;->getPackageName()Ljava/lang/String;"
private const val SET_PACKAGE = "Landroid/content/Intent;->setPackage(Ljava/lang/String;)Landroid/content/Intent;"
/** The story link button's check that a package is installed, and its store page intent for one. */
private const val INSTALLED_CHECK = "(Landroid/content/pm/PackageManager;Ljava/lang/String;)Z"
private const val STORE_PAGE = "(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Z)Landroid/content/Intent;"
/** Messenger picks its encrypted-backup preferences by its own package name and throws on any other. */
internal const val BACKUP_PREFS = "autobackupprefs"
internal const val FACEBOOK_BACKUP_PREFS = "fbautobackupprefs"
/** Messenger names its attachment provider after the running package, then checks the name against this list. */
internal const val TAM_AUTHORITY = "$ORIGINAL.tam-attachment"
internal const val TAM_SUFFIX = ".tam-attachment"
internal const val FACEBOOK_TAM_AUTHORITY = "com.facebook.katana.tam-attachment"
/**
 * Messenger's push dedup provider. Messenger writes its mute list and friendships there through hard-coded URIs and
 * matches them against this authority, so a clone wrote to the original's provider and crashed on its permission.
 */
internal const val DEDUP_AUTHORITY = "$ORIGINAL.ClientMessagePushDedupInfoProvider"
internal const val DEDUP_PROVIDER = "Lcom/facebook/messaging/push/dedup/provider/ClientMessagePushDedupInfoProvider\$Impl;"
internal val DEDUP_URIS = listOf("content://$DEDUP_AUTHORITY/mutestatus", "content://$DEDUP_AUTHORITY/userfriendship")
/** Install beside Meta apps' names for the two permissions every patched Meta app declares. */
private const val SHARED_PREFIX = "app.hushfacebook."
private const val SETTINGS_SCREENS = "app.hushmessenger.extension.Settings"

/** Messenger itself and the Meta apps it shares accounts with. A clone can't take any of their names. */
private val reservedPackages = setOf(
    ORIGINAL, "com.facebook.katana", "com.facebook.lite", "com.facebook.mlite", "com.facebook.wakizashi",
    "com.instagram.android", "com.instagram.barcelona", "com.whatsapp", "com.whatsapp.w4b",
)
private val packagePattern = Regex("^[a-zA-Z][a-zA-Z0-9_]*(\\.[a-zA-Z][a-zA-Z0-9_]*)+$")
private val labelPattern = Regex("^[\\p{L}\\p{N}][\\p{L}\\p{N} ._()+!,-]{0,39}$")

internal fun isClonePackage(name: String?) = name != null && name.length <= 150 && packagePattern.matches(name) &&
    reservedPackages.none { it.equals(name, ignoreCase = true) }

internal fun isCloneLabel(label: String?) = label != null && labelPattern.matches(label) && label.trimEnd() == label

private fun fail(detail: String): Nothing =
    throw PatchException("$CLONE_PATCH_NAME: $detail. Start with an unmodified supported APK.")

/** Messenger's own name or one of its own dotted names, moved under [newPackage]. Null for anything else. */
internal fun cloneName(value: String, newPackage: String): String? = when {
    value == ORIGINAL -> newPackage
    value.startsWith("$ORIGINAL.") -> newPackage + value.removePrefix(ORIGINAL)
    else -> null
}

private fun Document.all(tag: String) = getElementsByTagName(tag).let { nodes -> (0 until nodes.length).map { nodes.item(it) as Element } }

private fun Element.children(tag: String) = (0 until childNodes.length)
    .mapNotNull { childNodes.item(it) as? Element }.filter { it.tagName == tag }

private fun Element.isLauncher() = children("intent-filter").any { filter ->
    filter.children("action").any { it.getAttribute("android:name") == "android.intent.action.MAIN" } &&
        filter.children("category").any { it.getAttribute("android:name") == "android.intent.category.LAUNCHER" }
}

/** What the rename changed, for the tests and the patch log. */
internal data class CloneManifest(
    val permissions: Map<String, String>,
    val authorities: Map<String, String>,
    val affinities: Int,
    val pushCategories: Int,
    val labels: Int,
)

private val permissionAttributes = listOf("android:permission", "android:readPermission", "android:writePermission")
private val permissionTags = setOf("permission", "uses-permission", "uses-permission-sdk-23")

/**
 * Moves everything in the manifest that is named after Messenger's package to [newPackage], so the copy installs
 * beside Messenger without a duplicate permission, provider authority or task. Class names stay as they are. They
 * name DEX classes, and the app icon aliases keep the names Messenger's own icon switch looks up.
 */
internal fun Document.renameForClone(newPackage: String, label: String): CloneManifest {
    if (!isClonePackage(newPackage)) fail("$newPackage can't be used as a package name")
    if (!isCloneLabel(label)) fail("\"$label\" can't be used as an app name")
    val manifest = documentElement
    if (manifest.tagName != "manifest" || manifest.getAttribute("package") != ORIGINAL) fail("the manifest isn't Messenger's")
    val application = all("application").singleOrNull() ?: fail("expected one application")

    // Messenger's own permissions move. The two every patched Meta app shares must already carry the shared names,
    // which two apps signed with the same key can both declare.
    val declared = all("permission").map { it.getAttribute("android:name") }
    val permissions = declared.mapNotNull { name -> cloneName(name, newPackage)?.let { name to it } }.toMap()
    val stuck = declared.filter { it !in permissions && !it.startsWith(SHARED_PREFIX) }
    if (stuck.isNotEmpty()) fail("Messenger declares ${stuck.joinToString()} under a name another app can own")
    if (permissions.isEmpty()) fail("Messenger declares no permissions of its own")

    // Providers under <queries> only ask for another app's authority, so only declared ones move.
    val original = mutableListOf<String>()
    val authorities = linkedMapOf<String, String>()
    val providers = application.children("provider").associateWith { provider ->
        val names = provider.getAttribute("android:authorities").split(';').map { it.trim() }.filter { it.isNotEmpty() }
        if (names.isEmpty()) fail("a provider has no authority")
        val moved = names.map { name -> cloneName(name, newPackage) ?: fail("provider authority $name isn't Messenger's own") }
        original += names
        names.zip(moved).forEach { (from, to) -> authorities[from] = to }
        moved.joinToString(";")
    }
    if (authorities.isEmpty() || original.toSet().size != original.size || authorities.values.toSet().size != authorities.size ||
        authorities.values.any { it in authorities.keys }) fail("provider authorities would collide")

    // Everything above can stop the patch. Nothing below can, so a failure leaves the manifest as it was.
    providers.forEach { (provider, moved) -> provider.setAttribute("android:authorities", moved) }
    val everything = all("*")
    for (element in everything) {
        val attributes = permissionAttributes + if (element.tagName in permissionTags) listOf("android:name") else emptyList()
        for (attribute in attributes) permissions[element.getAttribute(attribute)]?.let { element.setAttribute(attribute, it) }
    }

    // Android puts screens with the same affinity in the same task, even across apps.
    // One that starts with ":" (590's ":chatheadrageshake") is already relative to the package, so Android
    // resolves it against the copy on its own. A prefix in front of it makes the install fail (#366).
    var affinities = 0
    for (element in everything) {
        if (!element.hasAttribute("android:taskAffinity")) continue
        val affinity = element.getAttribute("android:taskAffinity")
        if (affinity.isEmpty() || affinity.startsWith(":")) continue
        element.setAttribute("android:taskAffinity", cloneName(affinity, newPackage) ?: "$newPackage.$affinity")
        affinities++
    }

    // Push services address an app by a category equal to its package. Android's satellite hint names it too.
    var pushCategories = 0
    for (filter in all("intent-filter")) for (category in filter.children("category")) {
        if (category.getAttribute("android:name") == ORIGINAL) {
            category.setAttribute("android:name", newPackage)
            pushCategories++
        }
    }
    for (metadata in all("meta-data")) if (metadata.getAttribute("android:value") == ORIGINAL) metadata.setAttribute("android:value", newPackage)
    // Messenger lists itself among the apps it asks to see. The copy asks to see itself, not Messenger.
    for (queries in all("queries")) for (query in queries.children("package")) {
        if (query.getAttribute("android:name") == ORIGINAL) query.setAttribute("android:name", newPackage)
    }

    // The labels point at string resources that nameClone writes, since some launchers show text written straight into
    // the manifest under Messenger's own name (#141). The settings screens keep their own string, which gets the name.
    var labels = 0
    application.setAttribute("android:label", "@string/$CLONE_LABEL")
    for (entry in application.children("activity") + application.children("activity-alias")) {
        when {
            entry.getAttribute("android:name").startsWith(SETTINGS_SCREENS) ->
                if (entry.hasAttribute("android:label")) entry.setAttribute("android:label", "@string/$SETTINGS_LABEL") else continue
            entry.isLauncher() -> entry.setAttribute("android:label", "@string/$CLONE_LABEL")
            else -> continue
        }
        labels++
    }
    manifest.setAttribute("package", newPackage)
    return CloneManifest(permissions, authorities, affinities, pushCategories, labels)
}

/** HushMessenger's launcher shortcuts start a screen by package, and a static shortcut can only start its own app. */
internal fun Document.retargetShortcuts(newPackage: String): Int {
    var moved = 0
    for (intent in all("intent")) if (intent.getAttribute("android:targetPackage") == ORIGINAL) {
        intent.setAttribute("android:targetPackage", newPackage)
        moved++
    }
    return moved
}

private fun Method.literals() = implementation?.instructions
    ?.mapNotNull { ((it as? ReferenceInstruction)?.reference as? StringReference)?.string }.orEmpty()

/**
 * The encrypted-backup preference lookup, which throws NoSuchElementException under any other package name. 583 takes
 * Messenger's name from a string pool, so a lookup by one of [pools]' keys stands in for the constant.
 */
internal fun Method.isBackupLookup(pools: Set<String> = emptySet()) = name == "<init>" && parameterTypes.isEmpty() &&
    AccessFlags.PUBLIC.isSet(accessFlags) && literals().let { BACKUP_PREFS in it && FACEBOOK_BACKUP_PREFS in it } &&
    (ORIGINAL in literals() || implementation!!.instructions.toList().let { code -> code.indices.any { code.ownNameFromPool(it, pools) } })

/** Messenger's list of attachment provider authorities, its own first. */
internal fun Method.isAttachmentCheck() = AccessFlags.STATIC.isSet(accessFlags) && returnType == "Z" &&
    parameterTypes.map { it.toString() } == listOf("Ljava/lang/String;") &&
    literals().let { it.count { s -> s == TAM_AUTHORITY } == 1 && TAM_SUFFIX in it && FACEBOOK_TAM_AUTHORITY in it }

private fun Instruction.ownName() = (opcode == Opcode.CONST_STRING || opcode == Opcode.CONST_STRING_JUMBO) &&
    ((this as ReferenceInstruction).reference as StringReference).string == ORIGINAL

internal fun Instruction.registers(): List<Int> = when (this) {
    is FiveRegisterInstruction -> listOf(registerC, registerD, registerE, registerF, registerG).take(registerCount)
    is RegisterRangeInstruction -> (startRegister until startRegister + registerCount).toList()
    else -> emptyList()
}

private fun Instruction.writes(register: Int): Boolean {
    if (!opcode.setsRegister()) return false
    val written = (this as OneRegisterInstruction).registerA
    return written == register || opcode.setsWideRegister() && written + 1 == register
}

private val WIDE = Regex("wide|long|double")

/** Wide operands are counted as pairs, so a long or double next to the register reads as a use and stops the patch. */
private fun Instruction.reads(register: Int): Boolean {
    val operands = registers().toMutableList()
    if (this is OneRegisterInstruction && (!opcode.setsRegister() || opcode == Opcode.CHECK_CAST || opcode.name.endsWith("/2addr"))) operands += registerA
    if (this is TwoRegisterInstruction) operands += registerB
    if (this is ThreeRegisterInstruction) operands += registerC
    val wide = WIDE.containsMatchIn(opcode.name)
    return operands.any { it == register || wide && it + 1 == register }
}

/** Redex's string pools: static methods that switch on an int straight to a constant. The keys that give Messenger's name. */
internal fun ownNamePoolKeys(classes: Iterable<ClassDef>): Set<String> = classes.flatMap { it.methods }.flatMap { method ->
    if (!AccessFlags.STATIC.isSet(method.accessFlags) || method.returnType != "Ljava/lang/String;" ||
        method.parameterTypes.map { it.toString() } != listOf("I")) return@flatMap emptyList()
    val code = method.implementation?.instructions?.toList().orEmpty()
    val switch = code.firstOrNull()?.takeIf { it.opcode == Opcode.PACKED_SWITCH || it.opcode == Opcode.SPARSE_SWITCH } as? OffsetInstruction
        ?: return@flatMap emptyList()
    val addresses = code.runningFold(0) { address, instruction -> address + instruction.codeUnits }
    val indexAt = code.indices.associateBy { addresses[it] }
    val payload = indexAt[switch.codeOffset]?.let(code::get) as? SwitchPayload ?: return@flatMap emptyList()
    payload.switchElements.filter { case ->
        val at = indexAt[case.offset] ?: return@filter false
        code[at].ownName() && code.getOrNull(at + 1)?.let {
            it.opcode == Opcode.RETURN_OBJECT && (it as OneRegisterInstruction).registerA == (code[at] as OneRegisterInstruction).registerA
        } == true
    }.map { "${method.hookId()}#${it.key}" }
}.toSet()

/**
 * Where the setPackage call at [call] last loaded its package name, if that's Messenger's own: a constant, or the result
 * of a string pool lookup by a constant key. Null for any other call or name.
 */
private fun List<Instruction>.ownNameLoad(call: Int, pools: Set<String>): Int? {
    val invoke = getOrNull(call) ?: return null
    val target = (invoke as? ReferenceInstruction)?.reference as? MethodReference
    if (invoke.opcode != Opcode.INVOKE_VIRTUAL || target?.name != "setPackage" || target.toString() != SET_PACKAGE) return null
    val register = invoke.registers()[1]
    val load = (call - 1 downTo 0).firstOrNull { this[it].writes(register) } ?: return null
    if (this[load].ownName()) return load
    return load.takeIf { ownNameFromPool(load, pools) }
}

/** Whether the move-result at [load] takes Messenger's name from a string pool lookup by a constant key. */
private fun List<Instruction>.ownNameFromPool(load: Int, pools: Set<String>): Boolean {
    if (this[load].opcode != Opcode.MOVE_RESULT_OBJECT || load == 0) return false
    val lookup = this[load - 1]
    val pool = (lookup as? ReferenceInstruction)?.reference as? MethodReference ?: return false
    if (lookup.opcode != Opcode.INVOKE_STATIC || lookup.registers().size != 1) return false
    val key = (load - 2 downTo 0).firstOrNull { this[it].writes(lookup.registers()[0]) }?.let(::get)
        ?.takeIf { it.opcode in setOf(Opcode.CONST_4, Opcode.CONST_16, Opcode.CONST, Opcode.CONST_HIGH16) } as? NarrowLiteralInstruction
    return key != null && "$pool#${key.narrowLiteral}" in pools
}

/**
 * Every setPackage call in [this] that gets Messenger's own name and is the only thing that reads it, by instruction
 * index. A name that other calls read too stays Messenger's: in 586's family B builds the Hatch share
 * sheet checks the app and starts it with one name, where the other builds hand that name to helpers that call
 * setPackage on a parameter, which never was a clone site.
 */
private fun Method.selfIntentCalls(pools: Set<String>): List<Int> {
    val code = implementation?.instructions?.toList() ?: return emptyList()
    return code.indices.filter { call ->
        val load = code.ownNameLoad(call, pools) ?: return@filter false
        sendsOnlyTo(code, call, load, (code[load] as OneRegisterInstruction).registerA)
    }
}

/**
 * Whether Messenger's name loaded at [load] goes only to the setPackage call at [call], or to the story link button's
 * check that the app is installed, its store page fallback and then that call.
 */
private fun Method.sendsOnlyTo(code: List<Instruction>, call: Int, load: Int, register: Int): Boolean {
    val readers = readersOf(load, register)
    val uses = readers.map { code[it].ownNameUse(register) }
    return readers.lastOrNull() == call && (uses == listOf("setPackage") || uses == listOf("installed", "store", "setPackage"))
}

/** The backup lookup and attachment check by method, and each setPackage call that sends Messenger to itself by method and index. */
internal fun findCloneSites(classes: Iterable<ClassDef>, pools: Set<String> = ownNamePoolKeys(classes)): Set<String> =
    classes.flatMap { it.methods }.flatMap { method ->
        val calls = method.selfIntentCalls(pools)
        val pinned = method.isBackupLookup(pools) || method.isAttachmentCheck()
        if (calls.isEmpty() && !pinned) emptyList() else (if (pinned) listOf(method.hookId()) else emptyList()) + calls.map { "${method.hookId()}@$it" }
    }.toSet()

internal const val ATTACHMENT_CHECK = "->A00(Ljava/lang/String;)Z"
private const val BROADCAST = "->A00(Landroid/content/Intent;Landroid/content/Context;)V"
private const val CLICK = "->onClick(Landroid/view/View;)V"

/** The sites one build family has: [notification] is the push notification method, and the numbers are each setPackage call's index. */
private fun cloneSites(
    lookup: String, check: String, sender: String,
    notification: String, click: Int, link: Int,
    bulkDelete: String, bulkDeleteCall: Int, storyLink: String, storyLinkCall: Int,
) = setOf(
    "$lookup-><init>()V", "$check$ATTACHMENT_CHECK", "$sender$BROADCAST@1", "$notification@$click", "$notification@$link",
    "$bulkDelete$CLICK@$bulkDeleteCall", "$storyLink$CLICK@$storyLinkCall",
)

/** Each supported build's sites, by version code. Builds that share a mapping share a family. */
private val cloneSitesByBuild: Map<Int, Set<String>> = listOf(
    listOf(348119500) to cloneSites(
        "LX/acC;", "LX/4X8;", "LX/3IB;", "LX/4y6;->A04(Landroid/os/Bundle;)LX/57A;", 230, 328,
        "LX/Lwd;", 68, "LX/Lwt;", 67,
    ),
    listOf(348119478, 348119511, 348119547, 348119568, 348119580) to cloneSites(
        "LX/eDi;", "LX/4Ze;", "LX/3Ik;", "LX/50c;->A05(Landroid/os/Bundle;)LX/59M;", 189, 287,
        "LX/LXs;", 105, "LX/bH3;", 100,
    ),
    listOf(
        348119480, 348119483, 348119484, 348119513, 348119515, 348119517,
        348119550, 348119552, 348119553, 348119570, 348119571, 348119572,
    ) to cloneSites(
        "LX/acx;", "LX/4Yn;", "LX/3ID;", "LX/4zl;->A04(Landroid/os/Bundle;)LX/58n;", 230, 328,
        "LX/Lyd;", 68, "LX/Lyt;", 67,
    ),
    listOf(348119485, 348119518, 348119575) to cloneSites(
        "LX/acx;", "LX/4Yl;", "LX/3ID;", "LX/4zj;->A04(Landroid/os/Bundle;)LX/58m;", 230, 328,
        "LX/Lyj;", 68, "LX/Lyz;", 67,
    ),
    listOf(348119494) to cloneSites(
        "LX/eDB;", "LX/4Xm;", "LX/3Ig;", "LX/4yk;->A05(Landroid/os/Bundle;)LX/57W;", 189, 287,
        "LX/LVQ;", 105, "LX/bGE;", 100,
    ),
    listOf(348119501) to cloneSites(
        "LX/acF;", "LX/4X6;", "LX/3IB;", "LX/4y4;->A04(Landroid/os/Bundle;)LX/57A;", 230, 328,
        "LX/Lwd;", 68, "LX/Lwt;", 67,
    ),
).flatMap { (codes, sites) -> codes.map { it to sites } }.toMap()

/**
 * Each build's backup lookup and attachment check, then every setPackage call that sends Messenger to itself: the in-app
 * broadcast sender, the push notification's click and link intents, the bulk delete link in the inbox and the story link
 * button. The native test checks them on the stock builds.
 */
internal fun expectedCloneSitesFor(versionCode: String): Set<String> {
    validateVersionCode(versionCode)
    return cloneSitesByBuild[versionCode.toInt()] ?: fail("version code $versionCode has no checked clone sites")
}

internal fun Method.register(index: Int, what: String): Int {
    val register = (implementation!!.instructions.elementAt(index) as OneRegisterInstruction).registerA
    if (register > 255) fail("${hookId()} keeps $what in v$register")
    return register
}

/** Where Messenger's original name goes over the result of getPackageName, and the register it lands in. */
internal fun Method.backupLookupSite(pools: Set<String> = emptySet()): Pair<Int, Int> {
    if (!isBackupLookup(pools)) fail("${hookId()} is no longer the backup lookup")
    val code = implementation!!.instructions.toList()
    val calls = code.indices.filter { (code[it] as? ReferenceInstruction)?.reference?.toString() == GET_PACKAGE_NAME }
    val call = calls.singleOrNull() ?: fail("the backup lookup reads its package name ${calls.size} times")
    if (code.getOrNull(call + 1)?.opcode != Opcode.MOVE_RESULT_OBJECT) fail("the backup lookup ignores its package name")
    return call + 2 to register(call + 1, "the package name")
}

/** Where the attachment check loads Messenger's authority, and the register it lands in. */
internal fun Method.attachmentSite(): Pair<Int, Int> {
    if (!isAttachmentCheck()) fail("${hookId()} is no longer the attachment provider check")
    val at = implementation!!.instructions.indexOfFirst {
        it.opcode == Opcode.CONST_STRING && ((it as ReferenceInstruction).reference as StringReference).string == TAM_AUTHORITY
    }
    if (at < 0) fail("the attachment check loads Messenger's authority some other way")
    return at to register(at, "the authority")
}

/** The push dedup provider's authority or one of its URIs, when [this] loads one. */
private fun Instruction.dedupString(): String? {
    if (opcode != Opcode.CONST_STRING && opcode != Opcode.CONST_STRING_JUMBO) return null
    val string = ((this as ReferenceInstruction).reference as StringReference).string
    return string.takeIf { it == DEDUP_AUTHORITY || it in DEDUP_URIS }
}

/**
 * Every load of the push dedup provider's authority or URIs in Messenger's own code, by method and index. The extension
 * builds the running copy's names from the same strings, and reading those fields back while it sets them leaves every
 * name null, so its classes are never sites.
 */
internal fun findDedupSites(classes: Iterable<ClassDef>): Set<String> = classes
    .filterNot { it.isExtension() }
    .flatMap { it.methods }.flatMap { method ->
    val code = method.implementation?.instructions?.toList() ?: return@flatMap emptyList()
    code.indices.filter { code[it].dedupString() != null }.map { "${method.hookId()}@$it" }
}.toSet()

/**
 * Where each dedup site loads its string, the register it lands in and the string. The provider registers the authority
 * once in its constructor, and one static initializer builds both URIs. Anything else stops the patch.
 */
internal fun dedupLoads(sites: List<Pair<MutableMethod, Int>>): List<Triple<Int, Int, String>> {
    val loads = sites.map { (method, at) ->
        val string = method.implementation?.instructions?.elementAtOrNull(at)?.dedupString()
            ?: fail("${method.hookId()}@$at no longer loads the push dedup provider")
        Triple(at, method.register(at, "the push dedup provider"), string)
    }
    if (loads.map { it.third }.sorted() != (DEDUP_URIS + DEDUP_AUTHORITY).sorted()) fail("Messenger names its push dedup provider somewhere new")
    val owner = sites.zip(loads).associate { (site, load) -> load.third to site.first.hookId() }
    if (!owner.getValue(DEDUP_AUTHORITY).startsWith("$DEDUP_PROVIDER-><init>(") ||
        DEDUP_URIS.map { owner.getValue(it) }.toSet().singleOrNull()?.endsWith("-><clinit>()V") != true
    ) fail("Messenger names its push dedup provider somewhere new")
    return loads
}

/**
 * Every instruction that can read what [register] holds right after [load], following branches, switch cases and catch
 * handlers until something overwrites it.
 */
internal fun Method.readersOf(load: Int, register: Int): List<Int> {
    val implementation = implementation!!
    val code = implementation.instructions.toList()
    val addresses = code.runningFold(0) { address, instruction -> address + instruction.codeUnits }
    val indexAt = code.indices.associateBy { addresses[it] }
    fun at(address: Int) = indexAt[address] ?: fail("${hookId()} jumps into the middle of an instruction")
    val readers = sortedSetOf<Int>()
    val seen = mutableSetOf<Int>()
    val pending = ArrayDeque(listOf(load + 1))
    while (pending.isNotEmpty()) {
        val index = pending.removeFirst()
        if (index >= code.size || !seen.add(index)) continue
        val instruction = code[index]
        if (instruction is PayloadInstruction) continue
        // A throwing instruction leaves the register as it was for its catch handler, even one that would overwrite it.
        if (instruction.opcode.canThrow()) implementation.tryBlocks
            .filter { addresses[index] >= it.startCodeAddress && addresses[index] < it.startCodeAddress + it.codeUnitCount }
            .forEach { block -> block.exceptionHandlers.forEach { pending.add(at(it.handlerCodeAddress)) } }
        if (instruction.reads(register)) readers += index
        if (instruction.writes(register)) continue
        if (instruction is OffsetInstruction && instruction.opcode != Opcode.FILL_ARRAY_DATA) {
            val landing = at(addresses[index] + instruction.codeOffset)
            if (instruction.opcode == Opcode.PACKED_SWITCH || instruction.opcode == Opcode.SPARSE_SWITCH) {
                // Case offsets count from the switch instruction, not from its payload.
                (code[landing] as? SwitchPayload ?: fail("${hookId()} has a switch without its table"))
                    .switchElements.forEach { pending.add(at(addresses[index] + it.offset)) }
            } else pending.add(landing)
        }
        if (instruction.opcode.canContinue()) pending.add(index + 1)
    }
    return readers.toList()
}

/** What an instruction does with Messenger's name: sends an intent to it, checks it's installed, or opens its store page. */
private fun Instruction.ownNameUse(register: Int): String? {
    val method = (this as? ReferenceInstruction)?.reference as? MethodReference ?: return null
    if (registers().indexOf(register) != 1 || registers().count { it == register } != 1) return null
    val prototype = method.parameterTypes.joinToString("", "(", ")") + method.returnType
    return when {
        opcode == Opcode.INVOKE_VIRTUAL && method.toString() == SET_PACKAGE -> "setPackage"
        opcode == Opcode.INVOKE_STATIC && prototype == INSTALLED_CHECK -> "installed"
        (opcode == Opcode.INVOKE_VIRTUAL || opcode == Opcode.INVOKE_VIRTUAL_RANGE) && prototype == STORE_PAGE -> "store"
        else -> null
    }
}

/**
 * Where the setPackage call at [call] loads Messenger's name, and the register it lands in. Nothing else may read that
 * name, except the story link button's check that the app is installed and its store page fallback. Those ask about the
 * running app too, so they follow the clone with it.
 */
internal fun Method.selfIntentSite(call: Int, pools: Set<String>): Pair<Int, Int> {
    val code = implementation?.instructions?.toList() ?: fail("${hookId()} has no code")
    val load = code.ownNameLoad(call, pools) ?: fail("${hookId()}@$call no longer sends to Messenger's own package")
    val register = register(load, "its package name")
    if (!sendsOnlyTo(code, call, load, register)) fail("${hookId()} uses Messenger's name for more than the intent at $call")
    return load to register
}

/**
 * Ported from the auto-restore crash fix: the lookup sees Messenger's name and keeps Messenger's backup preferences,
 * and the attachment check accepts the clone's own provider in place of Messenger's. Each setPackage call that sends
 * Messenger to itself sends to the clone instead, so the clone's own receivers and screens get its broadcasts and links.
 * The push dedup URIs and the provider's own match for them name the clone's provider, which it's allowed to write.
 */
internal fun applyCloneSites(
    lookup: MutableMethod,
    check: MutableMethod,
    newPackage: String,
    selfIntents: List<Pair<MutableMethod, Int>> = emptyList(),
    pools: Set<String> = emptySet(),
    dedup: List<Pair<MutableMethod, Int>> = emptyList(),
) = cloneSiteEdits(lookup, check, newPackage, selfIntents, pools, dedup)()

/** Checks every clone site, then hands back the edits, so a caller can check its own sites before the first change. */
private fun cloneSiteEdits(
    lookup: MutableMethod,
    check: MutableMethod,
    newPackage: String,
    selfIntents: List<Pair<MutableMethod, Int>>,
    pools: Set<String>,
    dedup: List<Pair<MutableMethod, Int>>,
): () -> Unit {
    if (!isClonePackage(newPackage)) fail("$newPackage can't be used as a package name")
    if (selfIntents.map { (method, call) -> method.hookId() to call }.toSet().size != selfIntents.size) fail("an intent site is listed twice")
    // Every site passes before any changes.
    val (lookupAt, lookupRegister) = lookup.backupLookupSite(pools)
    val (checkAt, checkRegister) = check.attachmentSite()
    val loads = selfIntents.map { (method, call) -> method to method.selfIntentSite(call, pools) }
    val dedupLoads = if (dedup.isEmpty()) emptyList() else dedup.map { it.first }.zip(dedupLoads(dedup))
    return {
        lookup.addInstruction(lookupAt, "const-string/jumbo v$lookupRegister, \"$ORIGINAL\"")
        check.replaceInstruction(checkAt, "const-string/jumbo v$checkRegister, \"$newPackage$TAM_SUFFIX\"")
        // In place of the constant, or of the pool lookup's result, so labels stay put. Last first, as a longer instruction
        // can move the padding before a switch table.
        for ((method, site) in loads.sortedByDescending { it.second.first }) {
            method.replaceInstruction(site.first, "const-string/jumbo v${site.second}, \"$newPackage\"")
        }
        val cloneAuthority = cloneName(DEDUP_AUTHORITY, newPackage)!!
        for ((method, site) in dedupLoads.sortedByDescending { it.second.first }) {
            method.replaceInstruction(site.first, "const-string/jumbo v${site.second}, \"${site.third.replace(DEDUP_AUTHORITY, cloneAuthority)}\"")
        }
    }
}

/**
 * The clone sites, and the Facebook hand-offs when [facebook] isn't the regular app. Every site is checked before the
 * first edit, so a refused run doesn't leave the clone sites changed in a dex the patcher still writes. The hand-offs
 * change first, as the lookup's added instruction would move any hand-off after it in the same method.
 */
internal fun applyCloneCode(
    lookup: MutableMethod,
    check: MutableMethod,
    newPackage: String,
    selfIntents: List<Pair<MutableMethod, Int>>,
    pools: Set<String>,
    dedup: List<Pair<MutableMethod, Int>>,
    facebook: String,
    handOffs: () -> List<Pair<MutableMethod, Int>>,
) {
    val sites = if (facebook == FACEBOOK_PACKAGE) emptyList() else {
        if (facebook == newPackage) fail("the Messenger clone and the Facebook app can't share the name $facebook")
        handOffs().ifEmpty { fail("Messenger no longer opens the Facebook app by its name") }
    }
    val edits = cloneSiteEdits(lookup, check, newPackage, selfIntents, pools, dedup)
    if (sites.isNotEmpty()) applyFacebookHandOffs(sites, facebook)
    edits()
}

private class CloneRequest(val packageName: String, val label: String)

private var cloneRequest: CloneRequest? = null

/** Hands the checked name and label to the manifest rename, which runs once every other patch has executed. */
internal fun requestClone(packageName: String, label: String) {
    if (!isClonePackage(packageName)) fail("$packageName can't be used as a package name")
    if (!isCloneLabel(label)) fail("\"$label\" can't be used as an app name")
    cloneRequest = CloneRequest(packageName, label)
}

internal val cloneResources = patch(description = "Move Messenger's manifest to the clone's package name") {
    execute {
        cloneRequest = null
    }
    // After every other patch has added its providers, shortcuts and permission names.
    finalize {
        val request = cloneRequest ?: return@finalize
        cloneRequest = null
        val shortcutsPath = resolveShortcutsPath(decode(SHORTCUTS_DIRECTORIES)) { path -> document(path).use { it } }
        // Settings decoded these already when it's in the patch. Decoding one again would read it back from the APK.
        val undecoded = MANIFEST_STRINGS.keys.filterNot { resourceFile(it, false).exists() }
        if (undecoded.isNotEmpty()) decode(*undecoded.toTypedArray())
        if (!resourceFile(DEFAULT_STRINGS, false).exists()) fail("Messenger has no $DEFAULT_STRINGS to hold the app name")
        document("AndroidManifest.xml").use { it.renameForClone(request.packageName, request.label) }
        document(shortcutsPath).use { it.retargetShortcuts(request.packageName) }
        for (path in MANIFEST_STRINGS.keys) if (resourceFile(path, false).exists()) document(path).use { it.nameClone(path, request.label) }
    }
}

/**
 * The clone's name in the strings file at [path]: its own app name string in the default one, and in every one the
 * settings label with [label] in HushMessenger's place, so the copy's settings icon reads "Copy settings".
 */
internal fun Document.nameClone(path: String, label: String) {
    if (path == DEFAULT_STRINGS) addStrings(mapOf(CLONE_LABEL to label))
    MANIFEST_STRINGS[path]?.get(SETTINGS_LABEL)?.let { setString(SETTINGS_LABEL, it.replace(SETTINGS_LABEL_NAME, label)) }
}

@Suppress("unused")
val cloneInstallPatch = patch(
    name = CLONE_PATCH_NAME,
    description = "Installs a second copy of Messenger beside the first, with its own app name. Push notifications may not reach the copy. Pick it in Morphe Manager's Expert mode. Works as soon as you patch it in, with no switch.",
    default = false,
) {
    category("Fixes")
    compatibleWith(MessengerTarget.COMPATIBILITY)
    dependsOn(installBesideMetaAppsPatch, cloneResources)

    val packageName by stringOption(
        key = CLONE_PACKAGE_OPTION,
        default = CLONE_DEFAULT_PACKAGE,
        title = "Package name",
        description = "The copy's unique app ID, like com.facebook.orca.hush. Use words joined by dots, each starting with a letter. It can't match Messenger or another Meta app.",
        required = true,
    ) { isClonePackage(it) }

    val appLabel by stringOption(
        key = "cloneAppName",
        default = CLONE_DEFAULT_LABEL,
        title = "App name",
        description = "The name shown under the copy's home screen icon. Up to 40 characters, starting with a letter or number.",
        required = true,
    ) { isCloneLabel(it) }

    val facebookPackage by stringOption(
        key = "cloneFacebookPackage",
        default = FACEBOOK_PACKAGE,
        title = "Facebook package to open",
        description = "Which Facebook app Messenger opens profiles and other links in. Leave com.facebook.katana for the regular app, or put in a Facebook clone's ID. HushFacebook's clone is com.facebook.katana.hush unless you renamed it. Sign-in and account sharing keep using the regular app.",
        required = true,
    ) { isFacebookPackage(it) }

    execute {
        val target = packageName?.takeIf(::isClonePackage) ?: fail("$packageName can't be used as a package name")
        val label = appLabel?.takeIf(::isCloneLabel) ?: fail("\"$appLabel\" can't be used as an app name")
        val expected = expectedCloneSitesFor(packageMetadata.versionCode)
        // The story link button gets Messenger's name from a string pool in some builds, so every class is read.
        val classes = messengerClasses()
        val pools = ownNamePoolKeys(classes)
        if (findCloneSites(classes, pools) != expected) {
            fail("the backup lookup, attachment check or Messenger's intents to itself differ from the tested build")
        }
        val methods = expected.map { it.substringBefore('@') }.distinct()
            .associateWith { id -> mutableClassDefBy(id.substringBefore("->")).methods.single { it.hookId() == id } }
        val (calls, checks) = expected.partition { '@' in it }
        val dedup = findDedupSites(classes).map { site ->
            val id = site.substringBefore('@')
            mutableClassDefBy(id.substringBefore("->")).methods.single { it.hookId() == id } to site.substringAfter('@').toInt()
        }
        if (dedup.isEmpty()) fail("Messenger no longer names its push dedup provider")
        val facebook = facebookPackage?.takeIf(::isFacebookPackage) ?: fail("$facebookPackage can't be used as the Facebook app's name")
        applyCloneCode(methods.getValue(checks.single { it.endsWith("-><init>()V") }), methods.getValue(checks.single { it.endsWith(ATTACHMENT_CHECK) }),
            target, calls.map { methods.getValue(it.substringBefore('@')) to it.substringAfter('@').toInt() }, pools, dedup, facebook) {
            findFacebookHandOffs(classes).map { site ->
                val id = site.substringBefore('@')
                mutableClassDefBy(id.substringBefore("->")).methods.single { it.hookId() == id } to site.substringAfter('@').toInt()
            }
        }
        requestClone(target, label)
    }
}
