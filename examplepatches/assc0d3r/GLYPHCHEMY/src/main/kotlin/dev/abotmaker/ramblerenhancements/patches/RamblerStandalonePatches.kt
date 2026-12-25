package dev.abotmaker.ramblerenhancements.patches

import app.morphe.patcher.PackageMetadata
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.InstallerType
import app.morphe.patcher.patch.PatchAvailability
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.patch.stringOption
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import org.w3c.dom.Attr
import org.w3c.dom.Document
import org.w3c.dom.Element
import java.util.WeakHashMap
import java.util.logging.Logger

/**
 * What makes this Gboard installable and starts Rambler: another pack (GboardWu) or these patches.
 *
 * Whenever another pack is in charge, nothing in this file changes the app, so the result is the
 * same as before this file existed.
 */
internal enum class RamblerBasePack(val wireName: String) {
    /** GboardWu, or a fork of it, is part of this build. */
    GBOARDWU("gboardwu"),

    /** Some other pack already unlocked the signature check. */
    OTHER("other"),

    /** Only these patches: they rename the app and pass the signature check themselves. */
    STANDALONE("standalone"),

    /** Only these patches, but the app keeps Google's name and ID (root mount, or switched off). */
    NONE("none"),
}

internal const val DEFAULT_APP_NAME = "Gboard Rambler"

/** GboardWu's ID, so adding or removing GboardWu later updates the same app and keeps its data. */
internal const val DEFAULT_APP_ID = "dev.jason.com.google.android.inputmethod.latin"
internal const val APP_NAME_AND_ID_PATCH_NAME = "App Name & ID"
internal const val APP_NAME_RESOURCE = "rambler_enh_app_display_name"
internal const val HOME_ENTRY_KEY = "rambler_enhancements_home_entry"
internal const val HOME_ENTRY_TITLE = "rambler_section_hub"
internal const val DRAWABLE_ICON_HUB = "@drawable/ic_rambler_enh_hub"
internal val GBOARD_HOME_SETTINGS_XMLS = listOf("res/xml/settings.xml", "res/xml/settings_legacy.xml")

private const val REWRITE_HANDLER_HOOK =
    "Ldev/abotmaker/ramblerenhancements/RamblerFlagRuntime;->rewriteHandler(I)I"
private const val HEADER_PREFERENCE_TAG =
    "com.google.android.libraries.inputmethod.settings.widget.HeaderPreference"
private const val MAX_APP_NAME_LENGTH = 40
private const val MAX_APP_ID_LENGTH = 255
private val APP_ID_PATTERN = Regex("[A-Za-z][A-Za-z0-9_]*(\\.[A-Za-z][A-Za-z0-9_]*)+")

/** Class prefixes of GboardWu and its forks. */
private val GBOARDWU_CLASS_PREFIXES = listOf("Ldev/jason/gboardpatches/", "Lpatches/gboard/")

/**
 * Shared by the bytecode and the resource half of one run. They have separate contexts, but both
 * hold the same [PackageMetadata] object, so nothing leaks into the next run of Morphe Manager.
 */
internal class RamblerStandaloneState {
    var appNameAndIdSelected = false
    var basePack: RamblerBasePack? = null
    var appName: String = DEFAULT_APP_NAME
    var appId: String = DEFAULT_APP_ID

    companion object {
        private val byRun = WeakHashMap<PackageMetadata, RamblerStandaloneState>()

        @Synchronized
        fun of(run: PackageMetadata): RamblerStandaloneState =
            byRun.getOrPut(run) { RamblerStandaloneState() }
    }
}

private val logger = Logger.getLogger("Rambler Enhancements")

private val ramblerAppIdentityResourcePatch = resourcePatch(
    description = "Renames the app when no other pack does.",
) {
    compatibleWith(COMPATIBILITY_GBOARD)

    // Runs after every other patch, so a rename by GboardWu is already visible here.
    finalize {
        val state = RamblerStandaloneState.of(packageMetadata)
        if (!state.appNameAndIdSelected) return@finalize

        document("AndroidManifest.xml").use { manifest ->
            val currentId = manifest.documentElement.getAttribute("package")
            if (state.basePack != RamblerBasePack.STANDALONE || currentId != GBOARD_PACKAGE) {
                requireSameAppId(currentId, state.appId)
                logger.info("Another patch source sets the app name and ID, so they stay as they are.")
                return@finalize
            }
            renameApp(manifest, state.appId)
            setAppName(manifest)
        }
        document("res/values/strings.xml").use { strings ->
            ensureString(strings, APP_NAME_RESOURCE, quoteAndroidString(state.appName))
        }
        for (path in GBOARD_HOME_SETTINGS_XMLS) {
            if (!get(path).isFile) continue
            document(path).use(::injectHomeSettingsEntry)
        }
    }
}

@Suppress("unused")
val ramblerAppNameAndIdPatch = bytecodePatch(
    name = APP_NAME_AND_ID_PATCH_NAME,
    description = "Makes these patches work on their own: installs as \"$DEFAULT_APP_NAME\" next to " +
        "Google's Gboard, with Rambler turned on. If you also use GboardWu, this does nothing and " +
        "GboardWu's name and ID are kept, so you can leave it on.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GBOARD)

    // A root mount replaces Google's own app, so it has to keep Google's ID.
    availability { installer, _ ->
        if (installer == InstallerType.MOUNT) PatchAvailability.UNAVAILABLE else PatchAvailability.ENABLED
    }

    val appName = stringOption(
        key = "app_display_name",
        default = DEFAULT_APP_NAME,
        title = "Keyboard name",
        description = "The name shown on your phone. Not used together with GboardWu.",
        required = true,
    ) { isValidAppName(it) }

    // Not "packageName": Morphe Manager treats that key as a request to clone the app.
    val appId = stringOption(
        key = "package_name",
        default = DEFAULT_APP_ID,
        title = "App ID",
        description = "Leave this as it is, unless your keyboard already uses another ID. Android " +
            "sees a different ID as a different app, which starts without your settings. " +
            "Not used together with GboardWu.",
        required = true,
    ) { isValidAppId(it) }

    dependsOn(ramblerAppIdentityResourcePatch)

    execute {
        val state = RamblerStandaloneState.of(packageMetadata)
        state.appNameAndIdSelected = true
        state.appName = appName.value ?: DEFAULT_APP_NAME
        state.appId = appId.value ?: DEFAULT_APP_ID
    }

    finalize {
        if (ramblerBasePack(this) != RamblerBasePack.STANDALONE) return@finalize
        val check = findSignatureCheck(this) ?: throw PatchException(
            "Gboard would not start: this Gboard version checks its signature in a way these " +
                "patches don't know yet. Use Gboard $VERIFIED_GBOARD_VERSION, or add " +
                "GboardWu as a second source.",
        )
        val target = mutableClassDefBy(check.definingClass).methods.single {
            it.name == check.name &&
                it.returnType == check.returnType &&
                it.parameterTypes.map(CharSequence::toString) == check.parameterTypes.map(CharSequence::toString)
        }
        forceSignatureCheck(target)
    }
}

/** Decided once per run and before anything here changes the app. */
internal fun ramblerBasePack(context: BytecodePatchContext): RamblerBasePack {
    val state = RamblerStandaloneState.of(context.packageMetadata)
    state.basePack?.let { return it }
    val classTypes = mutableListOf<String>()
    context.classDefForEach { if (isGboardWuClass(it.type)) classTypes += it.type }
    val check = if (classTypes.isEmpty()) findSignatureCheck(context) else null
    return decideBasePack(
        gboardWuPresent = classTypes.isNotEmpty(),
        signatureAlreadyForced = check?.let(::isSignatureCheckForced) ?: false,
        appNameAndIdSelected = state.appNameAndIdSelected,
    ).also { state.basePack = it }
}

internal fun isGboardWuClass(type: String): Boolean = GBOARDWU_CLASS_PREFIXES.any(type::startsWith)

internal fun decideBasePack(
    gboardWuPresent: Boolean,
    signatureAlreadyForced: Boolean,
    appNameAndIdSelected: Boolean,
): RamblerBasePack = when {
    gboardWuPresent -> RamblerBasePack.GBOARDWU
    signatureAlreadyForced -> RamblerBasePack.OTHER
    appNameAndIdSelected -> RamblerBasePack.STANDALONE
    else -> RamblerBasePack.NONE
}

/** Gboard refuses to start unless `SignatureUtils` recognises Google's certificate. */
private fun findSignatureCheck(context: BytecodePatchContext): Method? {
    var owner: ClassDef? = null
    context.classDefForEach { cls ->
        if (owner == null && cls.methods.any { it.hasString("getSignatureSha256DigestForPackage") }) {
            owner = cls
        }
    }
    return owner?.let(::signatureCheckIn)
}

internal fun signatureCheckIn(owner: ClassDef): Method? = owner.methods.singleOrNull { method ->
    AccessFlags.STATIC.isSet(method.accessFlags) &&
        method.returnType == "Z" &&
        method.parameterTypes.map(CharSequence::toString) ==
        listOf("Landroid/content/Context;", "Ljava/lang/String;") &&
        method.implementation?.instructions?.any { instruction ->
            val reference = (instruction as? ReferenceInstruction)?.reference as? MethodReference
            reference?.definingClass == "Ljava/util/Arrays;" && reference.name == "equals"
        } == true
}

/**
 * Gboard hides AI Rewrite until something reports that it can do the rewriting. Google's servers
 * always can, but nothing reports that while Gboard's `writing_tools` flag is on.
 */
internal fun installRewriteHandlerHook(context: BytecodePatchContext) {
    var owner: ClassDef? = null
    context.classDefForEach { cls ->
        if (owner == null && cls.methods.any { it.hasString("ProofreadModelProvisionedTag") }) {
            owner = cls
        }
    }
    val found = owner?.let(::rewriteHandlerMethodIn)
    if (found == null) {
        logger.warning("AI Rewrite may stay hidden without GboardWu: its availability check was not found.")
        return
    }
    routeRewriteHandler(
        context.mutableClassDefBy(found.definingClass).methods.single {
            it.name == found.name && it.returnType == "I" && it.parameterTypes.isEmpty()
        },
    )
}

internal fun rewriteHandlerMethodIn(owner: ClassDef): Method? = owner.methods.singleOrNull {
    AccessFlags.STATIC.isSet(it.accessFlags) && it.returnType == "I" && it.parameterTypes.isEmpty()
}

internal fun routeRewriteHandler(method: MutableMethod) {
    val instructions = method.implementation?.instructions ?: return
    instructions.indices.filter { instructions[it].opcode == Opcode.RETURN }.asReversed().forEach { index ->
        val register = (instructions[index] as OneRegisterInstruction).registerA
        // Replacing keeps jumps to this return going through the hook.
        method.replaceInstruction(
            index,
            "invoke-static/range {v$register .. v$register}, $REWRITE_HANDLER_HOOK",
        )
        method.addInstruction(index + 1, "move-result v$register")
        method.addInstruction(index + 2, "return v$register")
    }
}

private fun Method.hasString(value: String): Boolean =
    implementation?.instructions?.any { instruction ->
        ((instruction as? ReferenceInstruction)?.reference as? StringReference)?.string == value
    } == true

internal fun isSignatureCheckForced(method: Method): Boolean {
    val instructions = method.implementation?.instructions?.toList() ?: return false
    val returns = instructions.indices.filter { instructions[it].opcode == Opcode.RETURN }
    return returns.isNotEmpty() && returns.all { index ->
        val register = (instructions[index] as OneRegisterInstruction).registerA
        val before = instructions.getOrNull(index - 1)
        before?.opcode == Opcode.CONST_4 &&
            (before as OneRegisterInstruction).registerA == register &&
            (before as NarrowLiteralInstruction).narrowLiteral == 1
    }
}

/** Makes every return answer "yes", in the same shape GboardWu leaves and recognises. */
internal fun forceSignatureCheck(method: MutableMethod) {
    if (isSignatureCheckForced(method)) return
    val instructions = method.implementation?.instructions
        ?: throw PatchException("Gboard's signature check has no body")
    instructions.indices.filter { instructions[it].opcode == Opcode.RETURN }.asReversed().forEach { index ->
        val register = (instructions[index] as OneRegisterInstruction).registerA
        if (register > 15) throw PatchException("Gboard's signature check returns v$register")
        // Replacing keeps jumps to this return pointing at the new value.
        method.replaceInstruction(index, "const/4 v$register, 0x1")
        method.addInstruction(index + 1, "return v$register")
    }
}

internal fun isValidAppName(value: String?): Boolean =
    !value.isNullOrBlank() &&
        value == value.trim() &&
        value.length <= MAX_APP_NAME_LENGTH &&
        value.first() !in "@?" &&
        value.none { it.isISOControl() || it == '\u2028' || it == '\u2029' }

internal fun isValidAppId(value: String?): Boolean =
    value != null && value.length <= MAX_APP_ID_LENGTH && APP_ID_PATTERN.matches(value)

/** A typed app ID that another pack overrules would silently create a second, empty keyboard. */
internal fun requireSameAppId(currentId: String, requestedId: String) {
    if (requestedId == DEFAULT_APP_ID || requestedId == currentId) return
    throw PatchException(
        "You typed the app ID \"$requestedId\" under \"$APP_NAME_AND_ID_PATCH_NAME\", but another " +
            "patch source sets the app ID to \"$currentId\". To keep your current keyboard and its " +
            "settings, type your ID in GboardWu's \"Package Rename\" patch. Otherwise set the app " +
            "ID under \"$APP_NAME_AND_ID_PATCH_NAME\" back to its default.",
    )
}

/**
 * Moves everything in the manifest that has to be unique on a phone to [newId]. Values are matched
 * by what they are instead of by a fixed list, so providers added in newer versions are covered.
 *
 * Which values need renaming was learned from GboardWu's Package Rename, see THIRD-PARTY-NOTICES.md.
 */
internal fun renameApp(manifest: Document, newId: String) {
    val root = manifest.documentElement
    if (newId == GBOARD_PACKAGE) return
    val elements = manifest.getElementsByTagName("*").let { all ->
        (0 until all.length).map { all.item(it) as Element }
    }
    for (element in elements) {
        element.manifestAttr("name")?.let { name ->
            // Class names follow the old ID, so spell out short ones before it changes.
            if (element.tagName in COMPONENT_TAGS && name.value.startsWith('.')) {
                name.value = GBOARD_PACKAGE + name.value
            }
            if (element.tagName in RAMBLER_PERMISSION_TAGS) name.value = movedId(name.value, newId)
            if (element.tagName == "meta-data" && name.value.endsWith(":$GBOARD_PACKAGE")) {
                name.value = name.value.removeSuffix(GBOARD_PACKAGE) + newId
            }
        }
        if (element.tagName == "provider") {
            element.manifestAttr("authorities")?.let { authorities ->
                authorities.value = authorities.value.split(';').joinToString(";") { movedId(it, newId) }
            }
        }
        for (attribute in listOf("permission", "readPermission", "writePermission")) {
            element.manifestAttr(attribute)?.let { it.value = movedId(it.value, newId) }
        }
        element.manifestAttr("host")?.let { host ->
            if (host.value == "deeplink.$GBOARD_PACKAGE") host.value = "deeplink.$newId"
        }
    }
    root.setAttribute("package", newId)

    // Morphe merges the split APKs into one, so Android must not ask for the others.
    for (attribute in listOf("requiredSplitTypes", "splitTypes")) {
        root.manifestAttr(attribute)?.let(root::removeAttributeNode)
    }
    elements.filter {
        it.tagName == "meta-data" && it.manifestAttr("name")?.value == "com.android.vending.splits.required"
    }.forEach { it.parentNode.removeChild(it) }
}

private val COMPONENT_TAGS =
    setOf("application", "activity", "activity-alias", "service", "receiver", "provider")
private val RAMBLER_PERMISSION_TAGS = setOf("permission", "uses-permission", "permission-group", "permission-tree")

private fun movedId(value: String, newId: String): String =
    if (value == GBOARD_PACKAGE || value.startsWith("$GBOARD_PACKAGE.")) {
        newId + value.removePrefix(GBOARD_PACKAGE)
    } else {
        value
    }

private fun Element.manifestAttr(localName: String): Attr? =
    getAttributeNodeNS(ANDROID_NS, localName) ?: getAttributeNode("android:$localName")

internal fun setAppName(manifest: Document) {
    val application = manifest.documentElement.childElements("application").firstOrNull()
        ?: throw PatchException("AndroidManifest.xml is missing <application>")
    application.setAndroidAttr("label", "@string/$APP_NAME_RESOURCE")
}

/** Without quotes Android would drop apostrophes and repeated spaces. */
internal fun quoteAndroidString(value: String): String =
    "\"" + value.replace("\\", "\\\\").replace("\"", "\\\"").replace("'", "\\'") + "\""

/** GboardWu adds its own row to Gboard's first settings page. Without it, ours goes on top. */
internal fun injectHomeSettingsEntry(screen: Document) {
    val root = screen.documentElement
    val all = screen.getElementsByTagName("*")
    val headers = (0 until all.length).map { all.item(it) as Element }
        .filter { it.tagName == HEADER_PREFERENCE_TAG }
    if (headers.isEmpty() || headers.any { it.androidAttr("key") == HOME_ENTRY_KEY }) return

    val entry = screen.createElement(HEADER_PREFERENCE_TAG).apply {
        setAndroidAttr("key", HOME_ENTRY_KEY)
        setAndroidAttr("persistent", "false")
        setAndroidAttr("icon", DRAWABLE_ICON_HUB)
        setAndroidAttr("title", "@string/$HOME_ENTRY_TITLE")
        appendChild(
            screen.createElement("intent").apply { setAndroidAttr("action", OPEN_SETTINGS_ACTION) },
        )
    }
    val firstGroup = headers.first().parentNode as Element
    if (firstGroup === root) {
        root.insertBefore(entry, headers.first())
    } else {
        val group = screen.createElement(firstGroup.tagName).apply { appendChild(entry) }
        root.insertBefore(group, firstGroup)
    }
}
