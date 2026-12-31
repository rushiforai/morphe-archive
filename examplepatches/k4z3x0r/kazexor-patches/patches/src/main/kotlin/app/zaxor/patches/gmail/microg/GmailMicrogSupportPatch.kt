/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
// patches/src/main/kotlin/app/zaxor/patches/gmail/microg/GmailMicrogSupportPatch.kt
// Kotlin / Morphe Patcher 2.7 / Side-by-side non-root MicroG-RE support for Gmail X0R
// Portions derived from https://github.com/bearinmindcat/morphe-patches (GPL-3.0).
// Modified by https://github.com/k4z3x0r/kazexor-patches
// SECURITY POLICY: Play Protect / device certification screens are strictly NOT bypassed.

package app.zaxor.patches.gmail.microg

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.AvailabilityResolver
import app.morphe.patcher.patch.BytecodePatch
import app.morphe.patcher.patch.InstallerType
import app.morphe.patcher.patch.PatchAvailability
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.ResourcePatch
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.decode
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.intOption
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.util.smali.ExternalLabel
import app.zaxor.patches.gmail.settings.gmailSettingsMenuPatch
import app.zaxor.patches.gmail.shared.GmailConstants.BG_SYNC_CLASS
import app.zaxor.patches.gmail.shared.GmailConstants.CATEGORY_MICROG
import app.zaxor.patches.gmail.shared.GmailConstants.COMPATIBILITY_GMAIL
import app.zaxor.patches.gmail.shared.GmailConstants.EXTENSION_MPE
import app.zaxor.patches.gmail.shared.GmailConstants.NEEDS_MICROG_ACTIVITY_NAME
import app.zaxor.patches.gmail.shared.GmailConstants.NEEDS_MICROG_CLASS
import app.zaxor.patches.gmail.shared.GmailConstants.PACKAGE_GMAIL
import app.zaxor.patches.gmail.shared.GmailConstants.PUSH_CLASS
import app.zaxor.patches.gmail.shared.GmailConstants.SAFE_CLASS
import app.zaxor.patches.gmail.shared.GmailFeatureId
import app.zaxor.patches.gmail.shared.GmailMicrogRe
import app.zaxor.patches.gmail.shared.GmailMicrogRe.addKeepIconAndNameOption
import app.zaxor.patches.gmail.shared.GmailMicrogRe.addMicrogPackageNameOption
import app.zaxor.patches.gmail.shared.addGmailInstructionsAtLabel
import app.zaxor.patches.gmail.shared.gmailClassesLogging
import app.zaxor.patches.gmail.shared.gmailLocalRegisterCount
import app.zaxor.patches.gmail.shared.gmailMethodsUsing
import app.zaxor.patches.gmail.shared.gmailMutable
import app.zaxor.patches.gmail.shared.gmailSingle
import app.zaxor.patches.gmail.shared.gmailStringOrNull
import app.zaxor.patches.gmail.shared.isOwnGmailExtension
import app.zaxor.patches.gmail.shared.markGmailFeatureApplied
import app.zaxor.patches.gmail.ui.GMAIL_CUSTOM_APP_NAME_RES
import app.zaxor.patches.shared.isParamIntact
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction35c
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import org.w3c.dom.Document
import org.w3c.dom.Element
import java.io.File

private const val MICROG_GMAIL_DEFAULT = "app.zaxor.android.gm.microg"
private var microgGmailPkg = MICROG_GMAIL_DEFAULT
private const val STOCK_CERT_SHA1 = "38918a453d07199354f8b19af05ec6562ced5788"
private const val APP_NAME_MICROG = "Gmail X0R"
private const val STOCK_LABEL = "@string/ag_app_name"
private const val NEW_LABEL = "@string/$GMAIL_CUSTOM_APP_NAME_RES"
private const val ICON_NAME = "zaxor_gmail_microg_icon"

private val GMAIL_AUTHORITIES = listOf(
    "com.google.android.gmail.provider", "com.google.android.gm.email.provider", "com.google.android.gm.tasks.provider",
    "com.google.android.gm.email.notifier", "com.google.android.gmail.conversation.provider", "gmail-ls", "com.google.android.gm",
    "com.google.android.gm.combinedaccounts", "com.google.android.gm.hub.features", "com.google.android.gm.email.uinotifications",
    "com.android.gmail.uiinternal", "com.android.gmail.ui", "com.google.android.gm.fileprovider", "com.google.android.gm2.accountcache",
    "com.google.android.gm.provider.eml.attachment", "com.google.android.gmail.attachmentprovider",
    "com.google.android.gm.email.attachmentprovider", "com.google.android.gm.exchange.bundled.directory.provider",
    "com.google.android.gm.sapi", "com.google.android.gm.composeimagefileprovider", "com.google.android.gm.generativeaiimagefileprovider",
    "com.google.android.gm.androidx-startup",
    "com.google.android.libraries.hub.media.viewer.data.storage.filesystem.fileprovider.com.google.android.gm",
    "com.google.android.gm.tracing", "com.google.android.gm.chime_sdk_file_provider", "com.google.android.gm.lifecycle-process",
)
private val GMAIL_PERMISSIONS = listOf(
    "com.google.android.gm.email.permission.READ_ATTACHMENT", "com.google.android.gm.email.permission.ACCESS_PROVIDER",
    "com.google.android.gm.email.permission.UPDATE_AUTH_NOTIFICATION", "com.google.android.gm.email.permission.GET_WIDGET_UPDATE",
    "com.google.android.gm.permission.READ_GMAIL", "com.google.android.gm.permission.WRITE_GMAIL",
    "com.google.android.gm.permission.AUTO_SEND", "com.google.android.gm.permission.READ_CONTENT_PROVIDER",
    "com.google.android.gm.permission.BROADCAST_INTERNAL", "com.google.android.gm.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION",
    "com.google.android.gm.permission.READ_HUB_FEATURE_STATUS",
)
private val GMAIL_ACCOUNT_TYPES = listOf(
    "com.google.android.gm.exchange",
    "com.google.android.gm.legacyimap",
    "com.google.android.gm.pop3",
)
private val PUSH_ACTIONS_USED = listOf(
    "com.google.android.c2dm.intent.REGISTER", "com.google.android.c2dm.intent.REGISTRATION",
    "com.google.android.c2dm.intent.RECEIVE", "com.google.iid.TOKEN_REQUEST",
)

private fun movedGmailName(name: String): String = when {
    name == PACKAGE_GMAIL -> microgGmailPkg
    name.startsWith("$PACKAGE_GMAIL.") -> microgGmailPkg + name.substring(PACKAGE_GMAIL.length)
    name.endsWith(".$PACKAGE_GMAIL") -> name.removeSuffix(PACKAGE_GMAIL) + microgGmailPkg
    name.startsWith("com.google.android.") -> "$microgGmailPkg." + name.removePrefix("com.google.android.")
    name.startsWith("com.android.") -> "$microgGmailPkg." + name.removePrefix("com.")
    else -> "$microgGmailPkg.$name"
}

private var cachedPkgKey: String? = null
private var cachedOwnNames: Map<String, String> = emptyMap()
private val ownNamesMap: Map<String, String>
    get() {
        if (cachedPkgKey != microgGmailPkg) {
            cachedOwnNames = (GMAIL_AUTHORITIES + GMAIL_PERMISSIONS + GMAIL_ACCOUNT_TYPES).associateWith(::movedGmailName)
            cachedPkgKey = microgGmailPkg
        }
        return cachedOwnNames
    }

private fun renameOwnGmailName(value: String): String? {
    ownNamesMap[value]?.let { return it }
    if (value.startsWith("content://")) {
        val rest = value.removePrefix("content://")
        val authority = rest.substringBefore('/')
        if (authority in GMAIL_AUTHORITIES) {
            return "content://" + movedGmailName(authority) + rest.substring(authority.length)
        }
    }
    return null
}

private fun renamePlayServicesName(value: String): String? =
    GmailMicrogRe.route(value) ?: GmailMicrogRe.PUSH_ACTION_ROUTES[value]

private fun renameGmailString(value: String): String? =
    renamePlayServicesName(value) ?: renameOwnGmailName(value)

private fun Document.xmlElements(tag: String): List<Element> =
    getElementsByTagName(tag).let { list -> (0 until list.length).map { list.item(it) as Element } }

private val gmailMicrogResourcesPatch: ResourcePatch = resourcePatch(
    description = "Moves Gmail package, providers, permissions, and account types for side-by-side MicroG-RE operation.",
) {
    execute {
        val keep = GmailMicrogRe.keepsIconAndName(gmailMicrogSupportPatch)
        microgGmailPkg = GmailMicrogRe.resolvePackageName(
            gmailMicrogSupportPatch,
            MICROG_GMAIL_DEFAULT,
            PACKAGE_GMAIL,
            stockAllowed = true,
        )
        val counts = linkedMapOf<String, Int>()
        fun count(what: String) {
            counts[what] = (counts[what] ?: 0) + 1
        }

        document("AndroidManifest.xml").use { manifest ->
            val root = manifest.documentElement
            if (root.getAttribute("package") != PACKAGE_GMAIL) {
                throw PatchException("Gmail MicroG-RE: manifest package is not $PACKAGE_GMAIL")
            }
            root.setAttribute("package", microgGmailPkg)

            val declared = manifest.xmlElements("permission").map { it.getAttribute("android:name") }.toSet()
            if (declared != GMAIL_PERMISSIONS.toSet()) {
                throw PatchException("Gmail MicroG-RE: own permissions changed: ${declared - GMAIL_PERMISSIONS.toSet()}")
            }
            for (element in manifest.xmlElements("*")) {
                val attributes = when (element.tagName) {
                    "permission", "uses-permission" -> listOf("android:name")
                    else -> listOf("android:permission", "android:readPermission", "android:writePermission")
                }
                for (attribute in attributes) {
                    val value = element.getAttribute(attribute)
                    val to = if (value in declared) movedGmailName(value) else GmailMicrogRe.PERMISSION_ROUTES[value] ?: continue
                    element.setAttribute(attribute, to)
                    count(if (value in declared) "own permission" else "Play services permission")
                }
                val affinity = element.getAttribute("android:taskAffinity")
                if (affinity == PACKAGE_GMAIL || affinity.startsWith("$PACKAGE_GMAIL.")) {
                    element.setAttribute("android:taskAffinity", movedGmailName(affinity))
                    count("task affinity")
                }
            }

            for (action in manifest.xmlElements("action")) {
                val to = GmailMicrogRe.PUSH_ACTION_ROUTES[action.getAttribute("android:name")] ?: continue
                action.setAttribute("android:name", to)
                count("push action")
            }

            val application = manifest.xmlElements("application").single()
            val authorities = mutableListOf<String>()
            for (provider in manifest.xmlElements("provider").filter { it.parentNode == application }) {
                val list = provider.getAttribute("android:authorities").split(';')
                authorities += list
                provider.setAttribute("android:authorities", list.joinToString(";") { movedGmailName(it) })
            }
            if (authorities.toSet() != GMAIL_AUTHORITIES.toSet()) {
                throw PatchException("Gmail MicroG-RE: provider authorities changed: ${authorities.toSet() - GMAIL_AUTHORITIES.toSet()}")
            }

            if (manifest.xmlElements("activity").none { it.getAttribute("android:name") == NEEDS_MICROG_ACTIVITY_NAME }) {
                application.appendChild(
                    manifest.createElement("activity").apply {
                        setAttribute("android:name", NEEDS_MICROG_ACTIVITY_NAME)
                        setAttribute("android:exported", "false")
                        setAttribute("android:theme", "@android:style/Theme.DeviceDefault")
                    },
                )
            }

            val queries = manifest.xmlElements("queries").firstOrNull { it.parentNode == root }
                ?: manifest.createElement("queries").also { root.insertBefore(it, root.firstChild) }
            queries.appendChild(
                manifest.createElement("package").apply { setAttribute("android:name", GmailMicrogRe.PACKAGE) },
            )
            fun meta(name: String, value: String) = application.appendChild(
                manifest.createElement("meta-data").apply {
                    setAttribute("android:name", name)
                    setAttribute("android:value", value)
                },
            )
            meta("${GmailMicrogRe.PACKAGE}.SPOOFED_PACKAGE_NAME", PACKAGE_GMAIL)
            meta("${GmailMicrogRe.PACKAGE}.SPOOFED_PACKAGE_SIGNATURE", STOCK_CERT_SHA1)
            meta("${GmailMicrogRe.VENDOR}.MICROG_PACKAGE_NAME", GmailMicrogRe.PACKAGE)
            meta("${GmailMicrogRe.PACKAGE}.MICROG_PACKAGE_NAME", GmailMicrogRe.PACKAGE)

            for (element in manifest.xmlElements("*")) {
                if (!keep && element.getAttribute("android:label") in setOf(STOCK_LABEL, NEW_LABEL)) {
                    element.setAttribute("android:label", NEW_LABEL)
                    count("label")
                }
                if (keep) continue
                for (attribute in listOf("android:icon", "android:roundIcon")) {
                    if (element.getAttribute(attribute) in setOf("@mipmap/ic_launcher", "@mipmap/ic_launcher_round")) {
                        element.setAttribute(attribute, "@mipmap/$ICON_NAME")
                        count("icon")
                    }
                }
            }
        }

        document("res/values/strings.xml").use { strings ->
            for (string in strings.xmlElements("string")) {
                val to = renameOwnGmailName(string.textContent) ?: continue
                string.textContent = to
                count("own name in strings")
            }
            if (!keep && strings.xmlElements("string").none { it.getAttribute("name") == GMAIL_CUSTOM_APP_NAME_RES }) {
                strings.documentElement.appendChild(
                    strings.createElement("string").apply {
                        setAttribute("name", GMAIL_CUSTOM_APP_NAME_RES)
                        textContent = APP_NAME_MICROG
                    },
                )
            }
        }

        decode("res/xml", "res/xml-*")
        val res = this["res"]
        for (dir in res.listFiles()!!.filter { it.isDirectory && (it.name == "xml" || it.name.startsWith("xml-")) }) {
            for (file in dir.listFiles()!!.filter { it.name.endsWith(".xml") }) {
                val text = file.readText()
                if ("\"com.google\"" !in text && "\"$PACKAGE_GMAIL\"" !in text) continue
                document("res/${dir.name}/${file.name}").use { xml ->
                    for (element in xml.xmlElements("*")) {
                        if (element.tagName == "sync-adapter" && element.getAttribute("android:accountType") == "com.google") {
                            element.setAttribute("android:accountType", GmailMicrogRe.VENDOR)
                            count("Google sync adapter")
                        }
                        if (element.getAttribute("android:targetPackage") == PACKAGE_GMAIL) {
                            element.setAttribute("android:targetPackage", microgGmailPkg)
                            count("shortcut package")
                        }
                    }
                }
            }
        }

        if (!keep) {
            File(res, "drawable").mkdirs()
            File(res, "drawable/zaxor_gmail_microg_badge.xml").writeText(GmailMicrogRe.badgeVectorXml())
            File(res, "drawable/zaxor_gmail_microg_foreground.xml").writeText(
                """
                <?xml version="1.0" encoding="utf-8"?>
                <layer-list xmlns:android="http://schemas.android.com/apk/res/android">
                    <item android:drawable="@mipmap/adaptiveproduct_gmail_2026_foreground_color_108" />
                    <item android:drawable="@drawable/zaxor_gmail_microg_badge" />
                </layer-list>
                """.trimIndent() + "\n",
            )
            File(res, "mipmap-anydpi").mkdirs()
            File(res, "mipmap-anydpi/$ICON_NAME.xml").writeText(
                """
                <?xml version="1.0" encoding="utf-8"?>
                <adaptive-icon xmlns:android="http://schemas.android.com/apk/res/android">
                    <background android:drawable="@mipmap/adaptiveproduct_gmail_2026_background_color_108" />
                    <foreground android:drawable="@drawable/zaxor_gmail_microg_foreground" />
                    <monochrome android:drawable="@drawable/ic_launcher_monochrome_release" />
                </adaptive-icon>
                """.trimIndent() + "\n",
            )
        }

        val expected = mapOf(
            "own permission" to 11, "Play services permission" to 4, "own name in strings" to 9,
            "Google sync adapter" to 1, "shortcut package" to 1, "label" to 1, "icon" to 2, "push action" to 1,
        )
        val checked = if (keep) expected - setOf("label", "icon") else expected
        val short = checked.filter { (k, v) -> (counts[k] ?: 0) < v }
        if (short.isNotEmpty()) {
            throw PatchException(
                "Gmail MicroG-RE manifest counts short: " +
                    short.keys.joinToString { "$it ${counts[it] ?: 0}/${checked[it]}" },
            )
        }
    }
}

private const val APPLICATION_TRACE = "HubTikTokApplication"
private const val GNP_TOKEN_GETTER = "Project ID must not be null when trying to get registration token"
private const val GET_PACKAGE_NAME = "Landroid/content/Context;->getPackageName()Ljava/lang/String;"
private const val PLAY_SERVICES_HELPER = "com/google/android/apps/gmail/libraries/gmscore/AbstractPlayServicesHelper"
private const val CONNECTION_RESULT = "Lcom/google/android/gms/common/ConnectionResult;"
private const val API_UNAVAILABLE = 16
private const val SIGNATURE_HISTORY = "Unable to obtain package certificate history."
private const val GMS_VERSION_KEY = "com.google.android.gms.version"
private const val COMPONENT_FACTORY = "Landroidx/core/app/CoreComponentFactory;"

@Suppress("unused")
val gmailMicrogSupportPatch: BytecodePatch = bytecodePatch(
    name = "Add microG-RE support",
    description = "Builds Gmail X0R side-by-side next to stock Gmail with MicroG-RE sign-in, push routing, and background sync (strictly preserves Play Protect checks; non-root; GPL-3.0 credit: https://github.com/bearinmindcat/morphe-patches).",
    default = false,
) {
    compatibleWith(COMPATIBILITY_GMAIL)
    category(CATEGORY_MICROG)
    addKeepIconAndNameOption("Gmail")
    addMicrogPackageNameOption("Gmail", MICROG_GMAIL_DEFAULT, PACKAGE_GMAIL)
    val syncMinutes = intOption(
        key = "syncMinutes",
        default = 15,
        title = "Background sync (minutes)",
        description = "Extra mail check besides push (push needs MicroG-RE 7.4.0+). 0 = off.",
        required = true,
    ) { it != null && it >= 0 }
    availability(
        AvailabilityResolver { installer, _ ->
            if (installer == InstallerType.MOUNT) PatchAvailability.UNAVAILABLE else PatchAvailability.DISABLED
        },
    )
    dependsOn(gmailSettingsMenuPatch, gmailMicrogResourcesPatch)
    extendWith(EXTENSION_MPE)

    execute {
        markGmailFeatureApplied(GmailFeatureId.MICROG_SUPPORT)

        val anchors = gmailMethodsUsing(setOf(SIGNATURE_HISTORY, GMS_VERSION_KEY))
        gmailMutable(anchors.gmailSingle(SIGNATURE_HISTORY, "Play services signature check")).apply {
            if (returnType != "Z" || parameterTypes.map(CharSequence::toString) != listOf("Landroid/content/pm/PackageInfo;", "Z")) {
                throw PatchException("Gmail MicroG-RE: Play services signature check changed shape")
            }
            val isStatic = com.android.tools.smali.dexlib2.AccessFlags.STATIC.isSet(accessFlags)
            val paramSlots = parameterTypes.size + if (isStatic) 0 else 1
            val impl = implementation
                ?: throw PatchException("Gmail MicroG-RE: Play services signature check missing body")
            if (impl.registerCount <= paramSlots) {
                throw PatchException("Gmail MicroG-RE: Play services signature check has no free local register")
            }
            val pkgParam = if (isStatic) "p0" else "p1"
            val firstInsn = impl.instructions.firstOrNull()
                ?: throw PatchException("Gmail MicroG-RE: Play services signature check empty body")
            addInstructionsWithLabels(
                0,
                """
                    invoke-static/range { $pkgParam .. $pkgParam }, $SAFE_CLASS->isMicrogPackage(Landroid/content/pm/PackageInfo;)Z
                    move-result v0
                    if-eqz v0, :zaxor_stock_sig_verify
                    const/4 v0, 0x1
                    return v0
                """.trimIndent(),
                ExternalLabel("zaxor_stock_sig_verify", firstInsn),
            )
        }
        val availability = anchors[GMS_VERSION_KEY].orEmpty().filter {
            it.method.returnType == "I" && it.method.parameterTypes.map(CharSequence::toString) == listOf("Landroid/content/Context;", "I")
        }.singleOrNull() ?: throw PatchException("Gmail MicroG-RE: Play services availability check not found")
        gmailMutable(availability).addInstructions(0, "const/4 v0, 0x0\nreturn v0")

        var shortcuts = 0
        val inflaters = mutableListOf<String>()
        classDefForEach { c -> if (c.superclass == "Landroid/view/MenuInflater;") inflaters += c.type }
        for (type in inflaters) {
            for (m in mutableClassDefBy(type).methods) {
                val instructions = m.implementation?.instructions?.toList() ?: continue
                for ((index, insn) in instructions.withIndex()) {
                    val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference ?: continue
                    if (insn.opcode != Opcode.INVOKE_VIRTUAL || ref.definingClass != "Ljava/lang/String;" || ref.name != "charAt") continue
                    val call = insn as Instruction35c
                    m.replaceInstruction(
                        index,
                        "invoke-static { v${call.registerC}, v${call.registerD} }, $SAFE_CLASS->charAt(Ljava/lang/String;I)C",
                    )
                    shortcuts++
                }
            }
        }
        if (shortcuts != 2) throw PatchException("Gmail MicroG-RE: expected 2 menu shortcut reads, found $shortcuts")

        val helper = gmailClassesLogging(PLAY_SERVICES_HELPER).singleOrNull()
            ?: throw PatchException("Gmail MicroG-RE: Play services helper not found")
        val failed = helper.methods.singleOrNull { m ->
            m.returnType == "V" && m.parameterTypes.map(CharSequence::toString) == listOf(CONNECTION_RESULT) &&
                m.implementation?.instructions?.any { it.gmailStringOrNull() == "onConnectionFailed" } == true
        } ?: throw PatchException("Gmail MicroG-RE: onConnectionFailed handler not found")
        mutableClassDefBy(helper.type).methods.single {
            it.name == failed.name && it.parameterTypes.size == 1 && it.returnType == "V"
        }.apply {
            val code = implementation!!.instructions.firstNotNullOfOrNull { insn ->
                ((insn as? ReferenceInstruction)?.reference as? FieldReference)?.takeIf {
                    insn.opcode == Opcode.IGET && it.definingClass == CONNECTION_RESULT && it.type == "I"
                }
            } ?: throw PatchException("Gmail MicroG-RE: connection-failure error code field not found")
            if (gmailLocalRegisterCount() < 2) {
                throw PatchException("Gmail MicroG-RE: connection-failure handler has no free local registers")
            }
            addInstructionsWithLabels(
                0,
                """
                    move-object/from16 v0, p1
                    iget v0, v0, $CONNECTION_RESULT->${code.name}:I
                    const/16 v1, $API_UNAVAILABLE
                    if-ne v0, v1, :report
                    return-void
                """.trimIndent(),
                ExternalLabel("report", implementation!!.instructions.first()),
            )
        }

        val factory = mutableClassDefBy(COMPONENT_FACTORY)
        factory.methods.singleOrNull {
            it.name == "instantiateApplication" && it.returnType == "Landroid/app/Application;"
        }?.apply {
            val returns = implementation!!.instructions.withIndex().filter { it.value.opcode == Opcode.RETURN_OBJECT }
            val ret = returns.singleOrNull()
                ?: throw PatchException("Gmail MicroG-RE: instantiateApplication return count=${returns.size}")
            val register = (ret.value as OneRegisterInstruction).registerA
            val regCount = implementation!!.registerCount
            // Immediately before return-object v$register, all other registers are dead (never read again).
            // CoreComponentFactory.instantiateApplication often has 0 locals (regs=3: p0..p2, ret=v0).
            val syncRegIdx = if (register == 0) 1 else 0
            if (parameterTypes.size != 2 || regCount < 2 || register > 15 || syncRegIdx >= regCount) {
                throw PatchException("Gmail MicroG-RE: instantiateApplication changed shape (regs=$regCount, ret=v$register)")
            }
            val syncReg = "v$syncRegIdx"
            addGmailInstructionsAtLabel(
                ret.index,
                """
                    invoke-static/range { v$register .. v$register }, $NEEDS_MICROG_CLASS->app(Landroid/app/Application;)V
                    const $syncReg, ${syncMinutes.value!!.coerceAtLeast(0)}
                    invoke-static { v$register, $syncReg }, $BG_SYNC_CLASS->start(Landroid/app/Application;I)V
                """.trimIndent(),
            )
        } ?: throw PatchException("Gmail MicroG-RE: CoreComponentFactory.instantiateApplication not found")

        factory.methods.singleOrNull {
            it.name == "instantiateActivity" && it.parameterTypes.map(CharSequence::toString) ==
                listOf("Ljava/lang/ClassLoader;", "Ljava/lang/String;", "Landroid/content/Intent;")
        }?.addInstructions(
            0,
            """
                invoke-static/range { p2 .. p2 }, $NEEDS_MICROG_CLASS->activity(Ljava/lang/String;)Ljava/lang/String;
                move-result-object p2
            """.trimIndent(),
        ) ?: throw PatchException("Gmail MicroG-RE: CoreComponentFactory.instantiateActivity not found")

        val application = gmailMethodsUsing(setOf(APPLICATION_TRACE))[APPLICATION_TRACE].orEmpty().singleOrNull {
            it.method.name == "attachBaseContext" &&
                it.method.parameterTypes.map(CharSequence::toString) == listOf("Landroid/content/Context;")
        } ?: throw PatchException("Gmail MicroG-RE: Application.attachBaseContext not found")
        gmailMutable(application).addInstructions(
            0,
            "invoke-static/range { p1 .. p1 }, $PUSH_CLASS->prepare(Landroid/content/Context;)V",
        )

        val tokenGetter = gmailMethodsUsing(setOf(GNP_TOKEN_GETTER)).gmailSingle(GNP_TOKEN_GETTER, "GNP registration token")
        val tokenStore = tokenGetter.classDef.interfaces.singleOrNull()
            ?: throw PatchException("Gmail MicroG-RE: GNP token store interface count != 1")
        fun Instruction.isTokenCall() = ((this as? ReferenceInstruction)?.reference as? MethodReference)?.let {
            it.definingClass == tokenStore && it.name == tokenGetter.method.name &&
                it.parameterTypes.isEmpty() && it.returnType == "Ljava/lang/String;"
        } == true

        val builders = mutableListOf<String>()
        classDefForEach { c ->
            if (isOwnGmailExtension(c.type)) return@classDefForEach
            if (c.methods.any { m -> m.implementation?.instructions?.any { it.isTokenCall() } == true }) builders += c.type
        }
        var targets = 0
        for (type in builders) {
            for (m in mutableClassDefBy(type).methods) {
                val code = m.implementation?.instructions?.toList() ?: continue
                if (code.none { it.isTokenCall() }) continue
                val sites = code.indices.filter { i ->
                    val ref = (code[i] as? ReferenceInstruction)?.reference as? MethodReference ?: return@filter false
                    if (code[i].opcode != Opcode.INVOKE_VIRTUAL ||
                        "${ref.definingClass}->${ref.name}(${ref.parameterTypes.joinToString("")})${ref.returnType}" != GET_PACKAGE_NAME
                    ) return@filter false
                    val result = code.getOrNull(i + 1)
                        ?.takeIf { it.opcode == Opcode.MOVE_RESULT_OBJECT } as? OneRegisterInstruction
                        ?: return@filter false
                    code.subList(i + 2, minOf(code.size, i + 5)).any { next ->
                        val setter = (next as? ReferenceInstruction)?.reference as? MethodReference
                        next.opcode == Opcode.INVOKE_STATIC && setter != null && setter.returnType == "V" &&
                            setter.parameterTypes.size == 2 && setter.parameterTypes[0] == "Ljava/lang/String;" &&
                            (next as Instruction35c).registerC == result.registerA
                    }
                }
                for (i in sites.sortedDescending()) {
                    val register = (code[i + 1] as OneRegisterInstruction).registerA
                    if (register > 15) throw PatchException("Gmail MicroG-RE: GNP target builder uses high register")
                    m.addInstructions(
                        i + 2,
                        """
                            invoke-static { v$register }, $PUSH_CLASS->targetPackage(Ljava/lang/String;)Ljava/lang/String;
                            move-result-object v$register
                        """.trimIndent(),
                    )
                    targets++
                }
            }
        }
        if (targets != 2) throw PatchException("Gmail MicroG-RE: expected 2 GNP push targets, found $targets")
    }

    finalize {
        val holders = mutableListOf<String>()
        classDefForEach { classDef ->
            if (isOwnGmailExtension(classDef.type)) return@classDefForEach
            if (classDef.methods.any { m ->
                    m.implementation?.instructions?.any { it.gmailStringOrNull()?.let(::renameGmailString) != null } == true
                }
            ) {
                holders += classDef.type
            }
        }
        val rewritten = linkedMapOf<String, Int>()
        val pushActions = mutableSetOf<String>()
        for (type in holders) {
            for (method in mutableClassDefBy(type).methods) {
                val instructions = method.implementation?.instructions?.toList() ?: continue
                instructions.forEachIndexed { index, insn ->
                    val value = insn.gmailStringOrNull() ?: return@forEachIndexed
                    val to = renameGmailString(value) ?: return@forEachIndexed
                    val opcode = if (insn.opcode == Opcode.CONST_STRING) "const-string" else "const-string/jumbo"
                    method.replaceInstruction(index, "$opcode v${(insn as OneRegisterInstruction).registerA}, \"$to\"")
                    val kind = if (renamePlayServicesName(value) != null) "Play services" else "Gmail"
                    rewritten[kind] = (rewritten[kind] ?: 0) + 1
                    if (value in GmailMicrogRe.PUSH_ACTION_ROUTES) pushActions += value
                }
            }
        }
        if ((rewritten["Play services"] ?: 0) < 100 || (rewritten["Gmail"] ?: 0) < 20) {
            throw PatchException("Gmail MicroG-RE: rewrote only $rewritten names")
        }
        val missing = PUSH_ACTIONS_USED - pushActions
        if (missing.isNotEmpty()) {
            throw PatchException("Gmail MicroG-RE: missing FCM push actions $missing")
        }
    }
}
