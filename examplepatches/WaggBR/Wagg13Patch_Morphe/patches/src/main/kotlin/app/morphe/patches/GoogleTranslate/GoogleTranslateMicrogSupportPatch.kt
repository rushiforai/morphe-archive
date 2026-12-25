/*
 * Copyright (C) 2026 Wagg13
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * Adapted from morphe-patches-main (org.ungoogled.patches.translate.TranslateMicrogSupportPatch,
 * org.ungoogled.patches.shared.MicrogPackage), GPL-3.0-only.
 *
 * Resolve o erro de tradução online do build reassinado: o servidor rejeita o app porque o
 * token spatula (x-goog-spatula) carrega o SHA-1 do certificado de assinatura REAL lido pelo
 * GMS, e após o Morphe re-assinar é o hash do Morphe. A solução comprovada é instalar o
 * Tradutor como app separado (microG Translate, pacote org.ungoogled...) que fala com o
 * microG-RE (app.revanced.android.gms), e o meta-dado
 *   <pkg>.SPOOFED_PACKAGE_NAME / SPOOFED_PACKAGE_SIGNATURE
 * faz o microG-RE apresentar este app ao Google como o stock (pacote e certificado Google),
 * então o token spatula sai com o hash 24bb24c0... do certificado Google e a tradução passa.
 */
package app.morphe.patches.googletranslate

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.BytecodePatch
import app.morphe.patcher.patch.InstallerType
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.PatchAvailability
import app.morphe.patcher.patch.PatchBuilder
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.ResourcePatch
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.patch.stringOption
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import org.w3c.dom.Document
import org.w3c.dom.Element

private const val STOCK_PACKAGE = "com.google.android.apps.translate"
/** microG Translate's own package, so it installs beside stock Translate. */
private const val MICROG_TRANSLATE_DEFAULT = "org.ungoogled.android.apps.translate.microg"
/** The package of this run: MICROG_TRANSLATE_DEFAULT unless the patch option names another. */
private var microgTranslate = MICROG_TRANSLATE_DEFAULT
/** Translate's signing certificate (SHA-1; the same legacy signer as Photos'), which microG reports to Google for this app. */
private const val STOCK_CERT_SHA1 = "24bb24c05e47e0aefa68a58a766179d9b613a600"
private const val APP_NAME = "microG Translate"
private const val STOCK_LABEL = "@string/app_name"
private const val NEW_LABEL = "@string/ungoogled_app_name"

/** The package option name. */
internal const val MICROG_PACKAGE_NAME = "packageName"

private val PACKAGE_NAME = Regex("^[a-zA-Z][a-zA-Z0-9_]*(\\.[a-zA-Z][a-zA-Z0-9_]*)+$")

/** Adds the package-name option. */
private fun PatchBuilder<*>.microgPackageNameOption(app: String, default: String, stock: String? = null) = stringOption(
    key = MICROG_PACKAGE_NAME,
    default = default,
    title = "Package name",
    description = if (stock == null) {
        "The package microG $app installs under. Must be a valid Android package name."
    } else {
        "The package microG $app installs under. $stock only on phones without $app."
    },
    required = true,
) { it != null && it.matches(PACKAGE_NAME) }

/** The package the patch installs under. */
private fun microgPackageName(patch: Patch, default: String, stock: String): String {
    val chosen = (patch.options[MICROG_PACKAGE_NAME]?.value as? String)?.trim().takeUnless { it.isNullOrEmpty() } ?: default
    if (!chosen.matches(PACKAGE_NAME)) throw PatchException("\"$chosen\" is not a valid package name")
    if (chosen == stock) throw PatchException("the package name must differ from $stock")
    return chosen
}

/** A name of Translate's own, moved under microG Translate's package. */
private fun moved(name: String): String = when {
    name == STOCK_PACKAGE -> microgTranslate
    name.startsWith("$STOCK_PACKAGE.") -> microgTranslate + name.substring(STOCK_PACKAGE.length)
    else -> "$microgTranslate.$name"
}

/** microG Translate's name for one of Translate's own names, or a content URI of Translate's own; null if neither. */
private fun ownName(value: String): String? {
    ownNames[value]?.let { return it }
    if (value.startsWith("content://")) {
        val rest = value.removePrefix("content://")
        val authority = rest.substringBefore('/')
        if (authority in AUTHORITIES || authority == STOCK_PACKAGE) return "content://" + moved(authority) + rest.substring(authority.length)
    }
    return null
}

/** microG Translate's name for a whole string in Translate's code: Play services' (microG-RE's, push actions included) or Translate's own; null if neither. */
private fun rename(value: String): String? = (MicrogRe.route(value) ?: MicrogRe.PUSH_ACTION_ROUTES[value]) ?: ownName(value)

private fun Document.elements(tag: String): List<Element> =
    getElementsByTagName(tag).let { list -> (0 until list.length).map { list.item(it) as Element } }

private var ownNamesFor: String? = null
private var ownNamesCache: Map<String, String> = emptyMap()
private val ownNames: Map<String, String>
    get() {
        if (ownNamesFor != microgTranslate) {
            ownNamesCache = (listOf(STOCK_PACKAGE) + AUTHORITIES + PERMISSIONS).associateWith(::moved)
            ownNamesFor = microgTranslate
        }
        return ownNamesCache
    }

/** Translate's own names that must move with the package (provider authorities and permissions). */
private val AUTHORITIES = listOf(
    "com.google.android.apps.translate.offline.fileprovider",
    "com.google.android.apps.translate.androidx-startup",
    "com.google.android.apps.translate.mlkitinitprovider",
    "com.google.android.apps.translate.chime_sdk_file_provider",
    "com.google.android.apps.translate.lifecycle-process",
)
private val PERMISSIONS = listOf("com.google.android.apps.translate.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION")

/** The push actions Translate's FCM client uses. */
private val PUSH_ACTIONS_USED = listOf(
    "com.google.android.c2dm.intent.REGISTER",
    "com.google.android.c2dm.intent.REGISTRATION",
    "com.google.android.c2dm.intent.RECEIVE",
    "com.google.iid.TOKEN_REQUEST",
)

private val translateMicrogResourcesPatch: ResourcePatch = resourcePatch(
    description = "Moves Translate's package, providers and permissions under microG Translate's own, points its Play " +
        "services permissions and push actions at microG and tells microG which app to vouch for.",
) {
    execute {
        microgTranslate = microgPackageName(googleTranslateMicrogSupportPatch, MICROG_TRANSLATE_DEFAULT, STOCK_PACKAGE)
        val counts = linkedMapOf<String, Int>()
        fun count(what: String) { counts[what] = (counts[what] ?: 0) + 1 }

        document("AndroidManifest.xml").use { manifest ->
            val root = manifest.documentElement
            if (root.getAttribute("package") != STOCK_PACKAGE) throw PatchException("not Translate's manifest")
            root.setAttribute("package", microgTranslate)

            // Translate's own permissions: their declarations, the ones it holds, and the components they guard.
            val declared = manifest.elements("permission").map { it.getAttribute("android:name") }.toSet()
            if (declared != PERMISSIONS.toSet()) throw PatchException("Translate's own permissions changed: ${declared - PERMISSIONS.toSet()} / ${PERMISSIONS.toSet() - declared}")
            for (element in manifest.elements("*")) {
                val attributes = when (element.tagName) {
                    "permission", "uses-permission" -> listOf("android:name")
                    else -> listOf("android:permission", "android:readPermission", "android:writePermission")
                }
                for (attribute in attributes) {
                    val value = element.getAttribute(attribute)
                    val to = if (value in declared) moved(value) else MicrogRe.PERMISSION_ROUTES[value] ?: continue
                    element.setAttribute(attribute, to)
                    count(if (value in declared) "own permission" else "Play services permission")
                }
            }

            // Push messages: microG-RE delivers them only with its own RECEIVE action.
            for (action in manifest.elements("action")) {
                val to = MicrogRe.PUSH_ACTION_ROUTES[action.getAttribute("android:name")] ?: continue
                action.setAttribute("android:name", to)
                count("push action")
            }

            // Every provider of Translate's own: authorities are unique on a phone.
            val application = manifest.elements("application").single()
            val authorities = mutableListOf<String>()
            for (provider in manifest.elements("provider").filter { it.parentNode == application }) {
                val list = provider.getAttribute("android:authorities").split(';')
                authorities += list
                provider.setAttribute("android:authorities", list.joinToString(";") { moved(it) })
            }
            if (authorities.toSet() != AUTHORITIES.toSet()) {
                throw PatchException("Translate's providers changed: ${authorities.toSet() - AUTHORITIES.toSet()} / ${AUTHORITIES.toSet() - authorities.toSet()}")
            }

            // Android 11+ package visibility, and whom microG vouches for: stock Translate's package and certificate.
            val queries = manifest.elements("queries").firstOrNull { it.parentNode == root }
                ?: manifest.createElement("queries").also { root.insertBefore(it, root.firstChild) }
            queries.appendChild(manifest.createElement("package").apply { setAttribute("android:name", MicrogRe.PACKAGE) })
            fun meta(name: String, value: String) = application.appendChild(manifest.createElement("meta-data").apply {
                setAttribute("android:name", name)
                setAttribute("android:value", value)
            })
            meta("${MicrogRe.PACKAGE}.SPOOFED_PACKAGE_NAME", STOCK_PACKAGE)
            meta("${MicrogRe.PACKAGE}.SPOOFED_PACKAGE_SIGNATURE", STOCK_CERT_SHA1)
            meta("${MicrogRe.VENDOR}.MICROG_PACKAGE_NAME", MicrogRe.PACKAGE)
            meta("${MicrogRe.PACKAGE}.MICROG_PACKAGE_NAME", MicrogRe.PACKAGE)

            // The launcher, share sheet and app-switcher name.
            for (element in manifest.elements("*")) {
                if (element.getAttribute("android:label") == STOCK_LABEL) {
                    element.setAttribute("android:label", NEW_LABEL)
                    count("label")
                }
            }
        }

        // The app name.
        document("res/values/strings.xml").use { strings ->
            if (strings.elements("string").none { it.getAttribute("name") == NEW_LABEL.removePrefix("@string/") }) {
                strings.documentElement.appendChild(strings.createElement("string").apply {
                    setAttribute("name", NEW_LABEL.removePrefix("@string/"))
                    textContent = APP_NAME
                })
            }
        }

        // Measured against this Translate version.
        val expected = mapOf("own permission" to 2, "Play services permission" to 3, "push action" to 1, "label" to 2)
        val short = expected.filter { (k, v) -> (counts[k] ?: 0) < v }
        if (short.isNotEmpty()) throw PatchException("microG Translate found less than expected: " + short.keys.joinToString { "$it ${counts[it] ?: 0}/${expected[it]}" })
    }
}

/** Play services' own checks in Translate: is this package signed by Google, and is Play services there. */
private const val SIGNATURE_HISTORY = "Unable to obtain package certificate history."
private const val GMS_VERSION_KEY = "com.google.android.gms.version"

/** Adds the package-name option to the patch. */
private fun PatchBuilder<*>.addOptions() {
    microgPackageNameOption("Translate", MICROG_TRANSLATE_DEFAULT)
}

@Suppress("unused")
val googleTranslateMicrogSupportPatch: BytecodePatch = bytecodePatch(
    name = "Add microG-RE support",
    description = "Builds microG Translate, a separate app next to Google Translate that signs in through microG-RE. " +
        "Not for root installs. Requires MicroG-RE or ReVanced GmsCore installed.",
    default = false,
) {
    compatibleWith(GoogleTranslateCompatibility.GOOGLE_TRANSLATE)

    addOptions()
    // A mount install keeps stock Translate's manifest, so microG never learns whom to vouch for.
    availability { installer, _ ->
        if (installer == InstallerType.MOUNT) PatchAvailability.UNAVAILABLE else PatchAvailability.DISABLED
    }

    dependsOn(translateMicrogResourcesPatch)

    execute {
        // Play services' client library in Translate checks that Play services is installed and signed by Google
        // before it binds; microG is neither, so both checks report success, as in microG Maps, Gmail and Photos.
        val anchors = methodsUsing(setOf(SIGNATURE_HISTORY, GMS_VERSION_KEY))
        mutable(anchors.single(SIGNATURE_HISTORY, "Play services signature check")).apply {
            if (returnType != "Z" || parameterTypes.map(CharSequence::toString) != listOf("Landroid/content/pm/PackageInfo;", "Z")) {
                throw PatchException("Play services signature check changed shape")
            }
            addInstructions(0, "const/4 v0, 0x1\nreturn v0")
        }
        val availability = anchors[GMS_VERSION_KEY].orEmpty().filter {
            it.method.returnType == "I" && it.method.parameterTypes.map(CharSequence::toString) == listOf("Landroid/content/Context;", "I")
        }.singleOrNull() ?: throw PatchException("Play services availability check not found")
        mutable(availability).addInstructions(0, "const/4 v0, 0x0\nreturn v0")
    }

    // Every Play services name and every name of Translate's own in Translate's code: in finalize, after every
    // other patch has run, so code they add is covered too.
    finalize {
        val holders = mutableListOf<String>()
        classDefForEach { classDef ->
            if (classDef.type.startsWith("Lorg/ungoogled/") || classDef.type.startsWith("Lapp/morphe/")) return@classDefForEach
            if (classDef.methods.any { m -> m.implementation?.instructions?.any { it.stringOrNull()?.let(::rename) != null } == true }) {
                holders += classDef.type
            }
        }
        val rewritten = linkedMapOf<String, Int>()
        val pushActions = mutableSetOf<String>()
        for (type in holders) {
            for (method in mutableClassDefBy(type).methods) {
                val instructions = method.implementation?.instructions?.toList() ?: continue
                instructions.forEachIndexed { index, insn ->
                    val value = insn.stringOrNull() ?: return@forEachIndexed
                    val to = rename(value) ?: return@forEachIndexed
                    val opcode = if (insn.opcode == Opcode.CONST_STRING) "const-string" else "const-string/jumbo"
                    method.replaceInstruction(index, "$opcode v${(insn as OneRegisterInstruction).registerA}, \"$to\"")
                    val kind = if (MicrogRe.route(value) != null) "Play services" else "Translate"
                    rewritten[kind] = (rewritten[kind] ?: 0) + 1
                    if (value in MicrogRe.PUSH_ACTION_ROUTES) pushActions += value
                }
            }
        }
        // Measured on this Translate version: 100 and 6.
        if ((rewritten["Play services"] ?: 0) < 80 || (rewritten["Translate"] ?: 0) < 5) {
            throw PatchException("rewrote only $rewritten names; Translate changed shape")
        }
        val missing = PUSH_ACTIONS_USED - pushActions
        if (missing.isNotEmpty()) throw PatchException("Translate's FCM client no longer uses $missing; push not routed to microG-RE")
    }
}
