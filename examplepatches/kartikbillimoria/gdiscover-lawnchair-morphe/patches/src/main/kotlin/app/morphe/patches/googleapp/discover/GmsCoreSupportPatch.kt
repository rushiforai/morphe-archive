package app.morphe.patches.googleapp.discover

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.classDefByStrings
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.decode
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.getAllClassesWithStrings
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.morphe.patcher.patch.stringOption
import app.morphe.patcher.string
import app.morphe.patcher.util.proxy.mutableTypes.encodedValue.MutableStringEncodedValue
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction21c
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction31c
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.value.StringEncodedValue
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableStringReference
import org.w3c.dom.Element
import org.w3c.dom.Node

private const val ORIGINAL_PACKAGE = "com.google.android.googlequicksearchbox"
private const val GOOGLE_APP_SHA1 = "38918a453d07199354f8b19af05ec6562ced5788"

// Shared across manifest & bytecode patches within a single patcher run
private val renamedAuthorities = mutableMapOf<String, String>()
private val renamedPermissions = mutableMapOf<String, String>()

private val gmsVendorGroupIdOption = stringOption(
    key = "gmsCoreVendorGroupId",
    default = "app.morphe",
    values = mapOf(
        "Morphe MicroG (8.0+)" to "app.morphe",
        "ReVanced GmsCore / Legacy MicroG-RE" to "app.revanced",
        "microG GmsCore (upstream / ROM)" to "com.google",
        "Vanced microG" to "com.mgoogle",
    ),
    title = "GmsCore vendor group ID",
    description = "The vendor group ID of your GmsCore / microG installation (app.morphe for Morphe MicroG 8.0+, app.revanced for ReVanced GmsCore / legacy MicroG-RE, com.google for upstream microG GmsCore).",
    required = true,
)

private val targetPackageNameOption = stringOption(
    key = "packageName",
    default = "app.morphe.android.googlequicksearchbox",
    title = "Package name",
    description = "Package name for the side-by-side Google Discover provider.",
    required = true,
)

private val discoverOnlyModeOption = booleanOption(
    key = "discoverOnly",
    default = true,
    title = "Discover-only mode",
    description = "Hides duplicate launcher icons and strips Assistant/Voice/Hotword/Widget components so only the Discover (-1) overlay runs alongside stock Google App.",
    required = true,
)

private val googlePlayServicesAvailableFingerprint = Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "I",
    parameters = listOf("Landroid/content/Context;", "I"),
    strings = listOf(
        string("GooglePlayServicesUtil", comparison = StringComparisonType.CONTAINS),
        string("requires Google Play services, but their signature is invalid.", comparison = StringComparisonType.CONTAINS),
    ),
)

private val googleSignatureVerifierPackageInfoFingerprint = Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "Z",
    parameters = listOf("Landroid/content/pm/PackageInfo;", "Z"),
    strings = listOf(
        string("GoogleSignatureVerifier", comparison = StringComparisonType.CONTAINS),
        string("package info is not set correctly", comparison = StringComparisonType.CONTAINS),
    ),
)

private val gmsCoreManifestPatch = patch(
    description = "Rewrites AndroidManifest.xml for side-by-side MicroG / Morphe MicroG / ReVanced GmsCore installation.",
) {
    execute {
        val vendor = gmsVendorGroupIdOption.value!!
        val newPkg = targetPackageNameOption.value!!
        val discoverOnly = discoverOnlyModeOption.value!!
        val gmsPkg = "$vendor.android.gms"

        renamedAuthorities.clear()
        renamedPermissions.clear()

        document("AndroidManifest.xml").use { doc ->
            val manifest = doc.documentElement
            val oldPkg = manifest.getAttribute("package").ifEmpty { ORIGINAL_PACKAGE }

            val application = manifest.firstChildElement("application")
                ?: throw PatchException("Missing <application> in AndroidManifest.xml")

            val isRenamingPackage = newPkg != oldPkg

            // 1. Qualify all relative component class names BEFORE changing manifest package
            if (isRenamingPackage) {
                qualifyNameAttr(application, "android:name", oldPkg)
                for (el in application.childElements()) {
                    qualifyNameAttr(el, "android:name", oldPkg)
                    if (el.tagName == "activity-alias") {
                        qualifyNameAttr(el, "android:targetActivity", oldPkg)
                    }
                }
            }

            // 2. Rename package & app label, drop system-only / SDK-36+ attributes unsupported by patcher's aapt2 framework
            if (isRenamingPackage) {
                manifest.setAttribute("package", newPkg)
            }
            application.removeAttribute("android:requiredForAllUsers")
            application.removeAttribute("android:intentMatchingFlags")
            for (el in application.childElements()) {
                el.removeAttribute("android:intentMatchingFlags")
            }
            val memBudgets = doc.getElementsByTagName("memory-budget")
            for (idx in memBudgets.length - 1 downTo 0) {
                val node = memBudgets.item(idx)
                node.parentNode?.removeChild(node)
            }
            if (discoverOnly) {
                application.setAttribute("android:label", "Google Discover (MicroG)")
            }

            // 3. Collect and rename all declared <permission> names to avoid collision with stock Google App
            if (isRenamingPackage) {
                val permPrefix = "$vendor.gsa."
                for (el in manifest.childElements()) {
                    if (el.tagName == "permission") {
                        val name = el.getAttribute("android:name")
                        if (name.isNotEmpty()) {
                            val newName = if (name.startsWith(oldPkg)) {
                                name.replaceFirst(oldPkg, newPkg)
                            } else {
                                permPrefix + name
                            }
                            renamedPermissions[name] = newName
                            el.setAttribute("android:name", newName)
                        }
                    }
                }

                // Update <uses-permission> and component permission attributes referencing renamed permissions
                for (el in manifest.childElements()) {
                    if (el.tagName == "uses-permission" || el.tagName == "uses-permission-sdk-23") {
                        val name = el.getAttribute("android:name")
                        renamedPermissions[name]?.let { el.setAttribute("android:name", it) }
                    }
                }

                // 4. Rename all <provider> authorities to avoid collision with stock Google App
                for (el in application.childElements()) {
                    for (attr in listOf("android:permission", "android:readPermission", "android:writePermission")) {
                        val v = el.getAttribute(attr)
                        if (v.isNotEmpty()) {
                            renamedPermissions[v]?.let { el.setAttribute(attr, it) }
                        }
                    }
                    if (el.tagName == "provider") {
                        val rawAuth = el.getAttribute("android:authorities")
                        if (rawAuth.isNotEmpty()) {
                            val mapped = rawAuth.split(";").joinToString(";") { auth ->
                                val newAuth = if (auth.startsWith(oldPkg)) {
                                    auth.replaceFirst(oldPkg, newPkg)
                                } else {
                                    "$vendor.gsa.$auth"
                                }
                                renamedAuthorities[auth] = newAuth
                                newAuth
                            }
                            el.setAttribute("android:authorities", mapped)
                        }
                    }
                }
            }

            // 5. Ensure <queries> includes GmsCore package
            val queriesEl = manifest.firstChildElement("queries") ?: doc.createElement("queries").also {
                manifest.insertBefore(it, application)
            }
            val hasGmsQuery = queriesEl.childElements().any {
                it.tagName == "package" && it.getAttribute("android:name") == gmsPkg
            }
            if (!hasGmsQuery) {
                val pkgEl = doc.createElement("package")
                pkgEl.setAttribute("android:name", gmsPkg)
                queriesEl.appendChild(pkgEl)
            }

            // 6. Add GmsCore / microG spoofing <meta-data> (used by ReVanced GmsCore & compatible forks)
            if (vendor != "com.google") {
                setOrAddMetaData(doc, application, "$gmsPkg.SPOOFED_PACKAGE_NAME", ORIGINAL_PACKAGE)
                setOrAddMetaData(doc, application, "$gmsPkg.SPOOFED_PACKAGE_SIGNATURE", GOOGLE_APP_SHA1)
                setOrAddMetaData(doc, application, "$vendor.MICROG_PACKAGE_NAME", gmsPkg)
            }

            // 7. In Discover-only mode, strip duplicate launcher icons, widgets, Voice/Assistant/Car/IME services
            if (discoverOnly) {
                val toRemove = mutableListOf<Element>()
                for (el in application.childElements()) {
                    when (el.tagName) {
                        "activity", "activity-alias" -> {
                            // Remove CATEGORY_LAUNCHER and Assistant/Search implicit entrypoints so the
                            // clone never shows duplicate icons or steals Assistant/Search intents from stock Google App
                            val stripActActions = setOf(
                                "android.intent.action.ASSIST",
                                "android.intent.action.VOICE_COMMAND",
                                "android.speech.action.WEB_SEARCH",
                                "android.search.action.GLOBAL_SEARCH",
                                "android.intent.action.SEARCH",
                            )
                            val filters = el.childElements().filter { it.tagName == "intent-filter" }
                            for (filter in filters) {
                                val cats = filter.childElements().filter {
                                    it.tagName == "category" &&
                                        it.getAttribute("android:name") == "android.intent.category.LAUNCHER"
                                }
                                cats.forEach { filter.removeChild(it) }
                                val hasStripAction = filter.childElements().any {
                                    it.tagName == "action" && it.getAttribute("android:name") in stripActActions
                                }
                                if (hasStripAction) {
                                    el.removeChild(filter)
                                }
                            }
                        }
                        "receiver" -> {
                            // Strip AppWidgets so no duplicate Google widgets appear in widget picker
                            val isWidget = el.hasIntentAction("android.appwidget.action.APPWIDGET_UPDATE")
                            if (isWidget) toRemove.add(el)
                        }
                        "service" -> {
                            val stripActions = setOf(
                                "android.service.voice.VoiceInteractionService",
                                "android.speech.RecognitionService",
                                "android.view.InputMethod",
                                "android.telecom.InCallService",
                                "androidx.car.app.CarAppService",
                                "android.service.quicksettings.action.QS_TILE",
                            )
                            if (stripActions.any { el.hasIntentAction(it) }) {
                                toRemove.add(el)
                            }
                        }
                    }
                }
                toRemove.forEach { application.removeChild(it) }
            }
        }

        // 8. Strip Android 17 (SDK 37) voice interaction attributes unsupported by older resource frameworks
        val voiceXmlPaths = decode("res/xml*/voice_interaction_service*.xml")
        for (path in voiceXmlPaths) {
            val xmlFile = resourceFile(path)
            if (!xmlFile.isFile) continue
            val text = xmlFile.readText()
            val cleaned = text
                .replace(Regex("""\s+android:usesAssistData="[^"]*""""), "")
                .replace(Regex("""\s+android:usesAssistScreenshots="[^"]*""""), "")
                .replace(Regex("""\s+android:usesAssistStructureScreenContent="[^"]*""""), "")
            if (cleaned != text) {
                xmlFile.writeText(cleaned)
            }
        }
    }
}

@Suppress("unused")
val gmsCoreSupportPatch = patch(
    name = "GmsCore support",
    description = "Allows Google App to run side-by-side with stock Google App using Morphe MicroG / ReVanced GmsCore / MicroG for Discover feed authentication.",
) {
    compatibleWith(Compatibility(packageName = ORIGINAL_PACKAGE, name = "Google"))
    dependsOn(gmsCoreManifestPatch)

    gmsVendorGroupIdOption()
    targetPackageNameOption()
    discoverOnlyModeOption()

    execute {
        val vendor = gmsVendorGroupIdOption.value!!
        val newPkg = targetPackageNameOption.value!!
        val gmsPkg = "$vendor.android.gms"

        // 1. Exact string constant rewrite table for GmsCore / MicroG + renamed provider authorities & permissions
        val stringReplacements = linkedMapOf(
            "com.google" to vendor,
            "com.google.android.gms" to gmsPkg,
            "com.google.android.gms.auth.accounts" to "$gmsPkg.auth.accounts",
            "com.google.android.gms.phenotype" to "$gmsPkg.phenotype",
            "content://com.google.android.gms.phenotype/" to "content://$gmsPkg.phenotype/",
            "com.google.android.gms.phenotype.service.START" to "$gmsPkg.phenotype.service.START",
            "com.google.android.gms.fonts" to "$gmsPkg.fonts",
            "com.google.android.gms.fonts.service.START" to "$gmsPkg.fonts.service.START",
            "content://com.google.android.gsf.gservices" to "content://$vendor.android.gsf.gservices",
            "content://com.google.android.gsf.gservices/prefix" to "content://$vendor.android.gsf.gservices/prefix",
            "com.google.android.c2dm.permission.SEND" to "$vendor.android.c2dm.permission.SEND",
            "com.google.android.c2dm.permission.RECEIVE" to "$vendor.android.c2dm.permission.RECEIVE",
        )
        // Also rewrite renamed provider authorities & permissions referenced in code
        for ((oldAuth, newAuth) in renamedAuthorities) {
            stringReplacements[oldAuth] = newAuth
            stringReplacements["content://$oldAuth"] = "content://$newAuth"
            stringReplacements["content://$oldAuth/"] = "content://$newAuth/"
        }
        for ((oldPerm, newPerm) in renamedPermissions) {
            stringReplacements[oldPerm] = newPerm
        }

        // Also rewrite hardcoded multiprocess names (e.g. com.google.android.googlequicksearchbox:googleapp, :search, ...)
        // AND track their Java String.hashCode() so switch/if hashCode checks (like SatinMultiprocessRoot's gfxv.fk) stay valid!
        val procHashReplacements = mutableMapOf<Int, Int>()
        if (newPkg != ORIGINAL_PACKAGE) {
            val procPrefix = "$ORIGINAL_PACKAGE:"
            for (classDef in getAllClassesWithStrings()) {
                for (m in classDef.methods) {
                    val insns = m.implementation?.instructions ?: continue
                    for (insn in insns) {
                        if (insn.opcode != Opcode.CONST_STRING && insn.opcode != Opcode.CONST_STRING_JUMBO) continue
                        val str = ((insn as ReferenceInstruction).reference as? StringReference)?.string ?: continue
                        if (str.startsWith(procPrefix) && str !in stringReplacements) {
                            val replaced = newPkg + str.substring(ORIGINAL_PACKAGE.length)
                            stringReplacements[str] = replaced
                            procHashReplacements[str.hashCode()] = replaced.hashCode()
                        }
                    }
                }
            }
        }
        // Drop no-op replacements (e.g. when gmsCoreVendorGroupId == "com.google" for upstream microG)
        stringReplacements.entries.removeAll { it.key == it.value }

        // Fast O(1) lookup via classDefByStrings instead of scanning every instruction of all 13 DEX files!
        val candidateClasses = linkedSetOf<ClassDef>()
        for (oldStr in stringReplacements.keys) {
            candidateClasses.addAll(classDefByStrings(oldStr))
        }

        val methodsToPatch = linkedMapOf<ClassDef, MutableSet<String>>() // classDef -> method keys
        for (classDef in candidateClasses) {
            for (m in classDef.methods) {
                val hasTargetString = m.implementation?.instructions?.any { insn ->
                    (insn.opcode == Opcode.CONST_STRING || insn.opcode == Opcode.CONST_STRING_JUMBO) &&
                        ((insn as ReferenceInstruction).reference as? StringReference)?.string in stringReplacements
                } == true
                if (hasTargetString) {
                    val key = "${m.name}(${m.parameterTypes.joinToString("")})${m.returnType}"
                    methodsToPatch.getOrPut(classDef) { linkedSetOf() }.add(key)
                }
            }
        }

        for ((classDef, methodKeys) in methodsToPatch) {
            val mutableClass = mutableClassDefBy(classDef)
            for (method in mutableClass.methods) {
                val key = "${method.name}(${method.parameterTypes.joinToString("")})${method.returnType}"
                if (key !in methodKeys) continue
                val insns = method.instructions
                for (i in insns.indices) {
                    val insn = insns[i]
                    when (insn.opcode) {
                        Opcode.CONST_STRING, Opcode.CONST_STRING_JUMBO -> {
                            val ref = (insn as ReferenceInstruction).reference as? StringReference ?: continue
                            val replacement = stringReplacements[ref.string] ?: continue
                            val reg = (insn as OneRegisterInstruction).registerA
                            val newInsn = if (insn.opcode == Opcode.CONST_STRING_JUMBO) {
                                BuilderInstruction31c(Opcode.CONST_STRING_JUMBO, reg, ImmutableStringReference(replacement))
                            } else {
                                BuilderInstruction21c(Opcode.CONST_STRING, reg, ImmutableStringReference(replacement))
                            }
                            method.replaceInstruction(i, newInsn)
                        }
                        Opcode.CONST -> {
                            val litInsn = insn as? com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction ?: continue
                            val newHash = procHashReplacements[litInsn.narrowLiteral] ?: continue
                            val reg = (insn as OneRegisterInstruction).registerA
                            method.replaceInstruction(
                                i,
                                com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction31i(Opcode.CONST, reg, newHash),
                            )
                        }
                        else -> Unit
                    }
                }
            }
        }

        // Also rewrite any static final String field initializers matching stringReplacements
        val matchingFieldClasses = mutableListOf<ClassDef>()
        classDefForEach { classDef ->
            val hasMatch = classDef.staticFields.any { f ->
                val v = (f.initialValue as? StringEncodedValue)?.value
                v != null && v in stringReplacements
            }
            if (hasMatch) matchingFieldClasses.add(classDef)
        }
        for (classDef in matchingFieldClasses) {
            val mutableClass = mutableClassDefBy(classDef)
            for (field in mutableClass.staticFields) {
                val oldVal = (field.initialValue as? StringEncodedValue)?.value ?: continue
                val newVal = stringReplacements[oldVal] ?: continue
                field.initialValue =
                    MutableStringEncodedValue(
                        com.android.tools.smali.dexlib2.immutable.value.ImmutableStringEncodedValue(newVal),
                    )
            }
        }

        // 2. Bypass GooglePlayServicesUtilLight.isGooglePlayServicesAvailable(Context, int) -> return 0 (SUCCESS)
        googlePlayServicesAvailableFingerprint.methodOrNull?.let { method ->
            method.addInstructions(
                0,
                """
                const/4 v0, 0x0
                return v0
                """.trimIndent(),
            )
        } ?: throw PatchException("Failed to match GooglePlayServicesUtilLight.isGooglePlayServicesAvailable")

        // 3. Bypass GoogleSignatureVerifier checks (accept GmsCore signature)
        val gsvClassDef = classDefByStrings("package info is not set correctly")
            .firstOrNull { cDef ->
                cDef.methods.any { m ->
                    m.returnType == "Z" &&
                        m.parameterTypes == listOf("Landroid/content/pm/PackageInfo;", "Z") &&
                        m.implementation?.instructions?.any { insn ->
                            (insn.opcode == Opcode.CONST_STRING || insn.opcode == Opcode.CONST_STRING_JUMBO) &&
                                ((insn as ReferenceInstruction).reference as? StringReference)?.string ==
                                "package info is not set correctly"
                        } == true
                }
            } ?: throw PatchException("Failed to match GoogleSignatureVerifier")
        val gsvMutableClass = mutableClassDefBy(gsvClassDef)
        for (m in gsvMutableClass.methods) {
            if (m.returnType == "Z" && (
                    m.parameterTypes == listOf("Landroid/content/pm/PackageInfo;", "Z") ||
                        m.parameterTypes == listOf("Ljava/lang/String;") ||
                        m.parameterTypes == listOf("I")
                    )
            ) {
                m.addInstructions(
                    0,
                    """
                    const/4 v0, 0x1
                    return v0
                    """.trimIndent(),
                )
            }
        }

        // 4. Disable GMS Compliance kill-switch ("Checking for device compliance...") which
        // otherwise disables all 193 services/receivers/providers 1 second after startup.
        val complianceClasses = classDefByStrings("Checking for device compliance...")
        for (cDef in complianceClasses) {
            val matchingSigs = cDef.methods.filter { m ->
                m.returnType == "V" &&
                    m.implementation?.instructions?.any { insn ->
                        (insn.opcode == Opcode.CONST_STRING || insn.opcode == Opcode.CONST_STRING_JUMBO) &&
                            ((insn as ReferenceInstruction).reference as? StringReference)?.string ==
                            "Checking for device compliance..."
                    } == true
            }.map { it.name to it.parameterTypes }
            if (matchingSigs.isEmpty()) continue
            val mClass = mutableClassDefBy(cDef)
            for ((name, paramTypes) in matchingSigs) {
                val m = mClass.methods.firstOrNull {
                    it.name == name && it.parameterTypes == paramTypes && it.returnType == "V"
                } ?: continue
                m.addInstructions(0, "return-void")
            }
        }
    }
}

private fun qualifyNameAttr(el: Element, attr: String, pkg: String) {
    val name = el.getAttribute(attr)
    if (name.isEmpty()) return
    when {
        name.startsWith(".") -> el.setAttribute(attr, pkg + name)
        !name.contains(".") -> el.setAttribute(attr, "$pkg.$name")
    }
}

private fun setOrAddMetaData(doc: org.w3c.dom.Document, app: Element, name: String, value: String) {
    val existing = app.childElements().firstOrNull {
        it.tagName == "meta-data" && it.getAttribute("android:name") == name
    }
    if (existing != null) {
        existing.setAttribute("android:value", value)
    } else {
        val el = doc.createElement("meta-data")
        el.setAttribute("android:name", name)
        el.setAttribute("android:value", value)
        app.appendChild(el)
    }
}

private fun Element.firstChildElement(tag: String): Element? =
    childElements().firstOrNull { it.tagName == tag }

private fun Element.childElements(): List<Element> {
    val list = mutableListOf<Element>()
    var n: Node? = firstChild
    while (n != null) {
        if (n is Element) list.add(n)
        n = n.nextSibling
    }
    return list
}

private fun Element.hasIntentAction(action: String): Boolean =
    childElements().any { filter ->
        filter.tagName == "intent-filter" && filter.childElements().any {
            it.tagName == "action" && it.getAttribute("android:name") == action
        }
    }
