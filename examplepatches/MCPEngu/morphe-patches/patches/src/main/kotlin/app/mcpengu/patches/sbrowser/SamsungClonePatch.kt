package app.mcpengu.patches.sbrowser

import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.patch.stringOption
import app.mcpengu.patches.sbrowser.Constants.SAMSUNG_BROWSER
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction21c
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction31c
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableStringReference
import org.w3c.dom.Element
import java.io.FileNotFoundException
import java.nio.file.NoSuchFileException
import java.util.Locale

private const val ORIGINAL_PACKAGE = "com.sec.android.app.sbrowser"
private const val LEGACY_INTERNAL_ACCOUNT_TYPE = "com.internet.app.signin"
private const val UNCLONED_INTERNAL_ACCOUNT_TYPE = "$ORIGINAL_PACKAGE.signin.ss"
private const val DEFAULT_CLONE_APP_NAME = "SBrowser Clone"
private const val DEFAULT_CLONE_PACKAGE_NAME = "com.sec.android.app.sbrowser.clone"

private val JAVA_KEYWORDS = setOf(
    "abstract", "assert", "boolean", "break", "byte", "case", "catch", "char", "class", "const",
    "continue", "default", "do", "double", "else", "enum", "extends", "final", "finally", "float",
    "for", "goto", "if", "implements", "import", "instanceof", "int", "interface", "long", "native",
    "new", "package", "private", "protected", "public", "return", "short", "static", "strictfp",
    "super", "switch", "synchronized", "this", "throw", "throws", "transient", "try", "void",
    "volatile", "while", "true", "false", "null",
)

private val VALID_PACKAGE_REGEX = Regex("^[a-z][a-z0-9_]*(\\.[a-z][a-z0-9_]*)+$")

private fun isValidClonePackageName(candidate: String?): Boolean {
    if (candidate.isNullOrBlank()) return false
    val pkg = candidate.trim().lowercase(Locale.US)
    if (pkg == ORIGINAL_PACKAGE || pkg == "$ORIGINAL_PACKAGE.beta") return false
    if (!pkg.matches(VALID_PACKAGE_REGEX)) return false
    return pkg.split('.').none { it in JAVA_KEYWORDS }
}

@Volatile
private var activeCloneAppName: String = DEFAULT_CLONE_APP_NAME

@Volatile
private var activeClonePackageName: String = DEFAULT_CLONE_PACKAGE_NAME

private val PERMISSION_TAGS = setOf(
    "permission",
    "permission-group",
    "permission-tree",
    "uses-permission",
    "uses-permission-sdk-23",
)

private val componentTags = setOf(
    "application",
    "activity",
    "activity-alias",
    "service",
    "receiver",
    "provider",
    "instrumentation"
)

private val packageScopedAttributes = listOf(
    "android:permission",
    "android:readPermission",
    "android:writePermission",
    "android:process",
    "android:taskAffinity",
    "android:targetPackage"
)

private val extraComponentAttributes = listOf(
    "android:backupAgent",
    "android:appComponentFactory",
    "android:manageSpaceActivity",
    "android:parentActivityName",
    "android:targetActivity",
    "android:zygotePreloadName"
)

private fun isResourceReference(value: String): Boolean =
    value.startsWith('@') || value.startsWith('?')

private fun qualifyComponentName(name: String, originalPackage: String): String = when {
    name.isBlank() || isResourceReference(name) -> name
    name.startsWith('.') -> originalPackage + name
    '.' !in name -> "$originalPackage.$name"
    else -> name
}

private const val LEGACY_BROWSER_PERMISSION_PREFIX = "com.sec.android.app.browser.permission."

private fun rewritePackageScopedValue(value: String, replacementPackage: String): String = when {
    value == ORIGINAL_PACKAGE -> replacementPackage
    value.startsWith("$ORIGINAL_PACKAGE.") ->
        replacementPackage + value.removePrefix(ORIGINAL_PACKAGE)
    value == "\${applicationId}" -> replacementPackage
    value.startsWith("\${applicationId}.") ->
        replacementPackage + value.removePrefix("\${applicationId}")
    // Legacy browser permissions declared by this app outside its own package namespace.
    // Stock Samsung Internet declares the same names, so leaving them makes the clone fail
    // to install next to it (INSTALL_FAILED_DUPLICATE_PERMISSION). Only the manifest uses them.
    value.startsWith(LEGACY_BROWSER_PERMISSION_PREFIX) ->
        "$replacementPackage.browser.permission." +
                value.removePrefix(LEGACY_BROWSER_PERMISSION_PREFIX)
    else -> value
}

private fun rewriteAuthority(value: String, replacementPackage: String): String {
    val authority = value.trim()
    if (authority.isEmpty() || isResourceReference(authority)) return authority
    return when {
        authority == ORIGINAL_PACKAGE || authority.startsWith("$ORIGINAL_PACKAGE.") ->
            replacementPackage + authority.removePrefix(ORIGINAL_PACKAGE)
        authority.contains("\${applicationId}") ->
            authority.replace("\${applicationId}", replacementPackage)
        authority == replacementPackage || authority.startsWith("$replacementPackage.") ->
            authority
        else -> "$replacementPackage.$authority"
    }
}

private fun hasLauncherIntent(element: Element): Boolean {
    val filters = element.getElementsByTagName("intent-filter")
    for (filterIndex in 0 until filters.length) {
        val filter = filters.item(filterIndex) as Element
        val actions = filter.getElementsByTagName("action")
        val categories = filter.getElementsByTagName("category")
        val hasMain = (0 until actions.length).any {
            (actions.item(it) as Element).getAttribute("android:name") ==
                "android.intent.action.MAIN"
        }
        val hasLauncher = (0 until categories.length).any {
            (categories.item(it) as Element).getAttribute("android:name") ==
                "android.intent.category.LAUNCHER"
        }
        if (hasMain && hasLauncher) return true
    }
    return false
}

/**
 * Samsung Internet's launcher shortcuts and deep-link intent filters hard-code the package as
 * android:targetPackage in res/xml documents; those must follow the manifest rename.
 */
private val targetPackageFiles = listOf(
    "res/xml/launchershortcuts.xml",
    "res/xml/launchershortcuts_beta.xml",
    "res/xml/actions.xml"
)

private inline fun ignoreMissingFile(block: () -> Unit) {
    try {
        block()
    } catch (_: FileNotFoundException) {
    } catch (_: NoSuchFileException) {
    }
}

@Suppress("unused")
internal val addSamsungCloneManifestPatch = resourcePatch(
    description = "Renames Samsung Browser's manifest so the patched build installs side by side."
) {
    compatibleWith(SAMSUNG_BROWSER)

    finalize {
        val appName = activeCloneAppName
        val replacementPackage = activeClonePackageName
        val authorityStringResources = mutableSetOf(
            "internet_content_provider_authority",
            "internet_content_provider_authority_ged",
        )

        document("AndroidManifest.xml").use { document ->
            val manifest = document.documentElement
            val application =
                document.getElementsByTagName("application").item(0) as Element
            application.setAttribute("android:label", appName)

            val allElements = document.getElementsByTagName("*")

            // Samsung Internet has no sharedUserId, but strip it defensively in case a future
            // release adds one; a renamed package can never keep it.
            listOf(
                "android:sharedUserId",
                "android:sharedUserLabel",
                "android:sharedUserMaxSdkVersion"
            ).forEach(manifest::removeAttribute)

            for (index in 0 until allElements.length) {
                val element = allElements.item(index) as Element
                val tag = element.tagName

                if ((tag == "activity" || tag == "activity-alias") && hasLauncherIntent(element)) {
                    element.setAttribute("android:label", appName)
                }

                if (tag in componentTags && element.hasAttribute("android:name")) {
                    val name = element.getAttribute("android:name")
                    if (name.isNotBlank()) {
                        element.setAttribute(
                            "android:name",
                            qualifyComponentName(name, ORIGINAL_PACKAGE)
                        )
                    }
                }

                extraComponentAttributes.forEach { attribute ->
                    if (!element.hasAttribute(attribute)) return@forEach
                    val name = element.getAttribute(attribute)
                    if (name.isNotBlank()) {
                        element.setAttribute(
                            attribute,
                            qualifyComponentName(name, ORIGINAL_PACKAGE)
                        )
                    }
                }

                packageScopedAttributes.forEach { attribute ->
                    if (!element.hasAttribute(attribute)) return@forEach
                    val value = element.getAttribute(attribute)
                    element.setAttribute(
                        attribute,
                        rewritePackageScopedValue(value, replacementPackage)
                    )
                }

                // scloud_* meta-data authorities/URIs read by the SYSTEM Samsung Cloud app
                // (SyncClientHelper.register + SCloud backup): rewrite the stale stock package
                // so the system scloud app drives the clone's sync clients (History, Saved
                // pages, Quick access, Bookmarks, Open tabs) against THIS package.
                if (tag == "meta-data" && element.hasAttribute("android:name")) {
                    val metaName = element.getAttribute("android:name")
                    val metaValue = if (element.hasAttribute("android:value"))
                        element.getAttribute("android:value") else null
                    val rewritten = when (metaName) {
                        "scloud_data_authority", "scloud_sync_authority" -> replacementPackage
                        "scloud_setting_lib_provider_authority" ->
                            "$replacementPackage.sync.setting.provider"
                        "scloud_lib_provider_authority" -> "$replacementPackage.scloud.sync"
                        "scloud_support_authority" -> "$replacementPackage.scloud.quickaccess.sync"
                        "backup_content_uri" -> "content://$replacementPackage.backup"
                        else -> null
                    }
                    if (metaValue != null && rewritten != null) {
                        element.setAttribute("android:value", rewritten)
                    }
                }

                if (tag in PERMISSION_TAGS && element.hasAttribute("android:name")) {
                    val value = element.getAttribute("android:name")
                    element.setAttribute(
                        "android:name",
                        rewritePackageScopedValue(value, replacementPackage)
                    )
                }

                if (element.hasAttribute("android:authorities")) {
                    val rewritten = element.getAttribute("android:authorities")
                        .split(';')
                        .map { authority ->
                            if (authority.startsWith("@string/")) {
                                authorityStringResources += authority.removePrefix("@string/")
                            }
                            rewriteAuthority(authority, replacementPackage)
                        }
                    element.setAttribute("android:authorities", rewritten.joinToString(";"))
                }
            }

            manifest.setAttribute("package", replacementPackage)
        }

        if (authorityStringResources.isNotEmpty()) {
            ignoreMissingFile {
                document("res/values/strings.xml").use { document ->
                    val children = document.documentElement.childNodes
                    for (index in 0 until children.length) {
                        val element = children.item(index) as? Element ?: continue
                        if (element.getAttribute("name") !in authorityStringResources) continue
                        element.textContent = rewriteAuthority(
                            element.textContent,
                            replacementPackage
                        )
                    }
                }
            }
        }

        // Package-scoped XML resources referenced by launcher shortcuts and deep links.
        targetPackageFiles.forEach { path ->
            ignoreMissingFile {
                document(path).use { document ->
                    val allElements = document.getElementsByTagName("*")
                    for (index in 0 until allElements.length) {
                        val element = allElements.item(index) as Element
                        if (element.hasAttribute("android:targetPackage")) {
                            element.setAttribute("android:targetPackage", replacementPackage)
                        }
                    }
                }
            }
        }

        // SyncAdapter & Authenticator XML descriptors:
        // - res/tIO.xml (xml/sbrowsersyncadapterged): rewrite both contentAuthority and accountType.
        // - res/n3l.xml (xml/sbrowsersyncadapter): rewrite contentAuthority only ("com.osp.app.signin" stays).
        // - res/ZJY.xml (xml/internet_authenticator): rewrite accountType only.
        val clonedAccountType = "$replacementPackage.signin"
        val xmlRewrites = listOf(
            Triple("res/tIO.xml", true, true),
            Triple("res/xml/sbrowsersyncadapterged.xml", true, true),
            Triple("res/n3l.xml", true, false),
            Triple("res/xml/sbrowsersyncadapter.xml", true, false),
            Triple("res/ZJY.xml", false, true),
            Triple("res/xml/internet_authenticator.xml", false, true),
        )
        xmlRewrites.forEach { (path, rewriteAuth, rewriteAcc) ->
            ignoreMissingFile {
                document(path).use { document ->
                    val allElements = document.getElementsByTagName("*")
                    for (index in 0 until allElements.length) {
                        val element = allElements.item(index) as Element
                        if (rewriteAuth && element.hasAttribute("android:contentAuthority")) {
                            element.setAttribute("android:contentAuthority", replacementPackage)
                        }
                        if (rewriteAcc) {
                            val accountType = element.getAttribute("android:accountType")
                            if (accountType == LEGACY_INTERNAL_ACCOUNT_TYPE ||
                                accountType == UNCLONED_INTERNAL_ACCOUNT_TYPE
                            ) {
                                element.setAttribute("android:accountType", clonedAccountType)
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Clones Samsung Internet under a different package ID, so the patched build installs side by
 * side with the stock app (and with other Morphe patches that hook Samsung Internet).
 *
 * The rename is split in two halves: this patch rewrites the DEX string constants, the
 * [addSamsungCloneManifestPatch] dependency rewrites the manifest. Without the DEX half the app
 * crashes on first launch with "Failed to find provider", because Samsung's code hard-codes its
 * own authorities and content URIs.
 */
@Suppress("unused")
val samsungClonePatch = bytecodePatch(
    name = "Clone Samsung Browser",
    description =
        "Renames the app and its package ID so the patched build installs side by side with stock Samsung Browser.",
    default = true
) {
    compatibleWith(SAMSUNG_BROWSER)
    dependsOn(addSamsungCloneManifestPatch)

    val customAppName by stringOption(
        key = "sbrowserCloneAppName",
        default = DEFAULT_CLONE_APP_NAME,
        title = "App name",
        description = "Launcher and Android system name for the patched Samsung Browser build.",
        required = true
    ) {
        !it.isNullOrBlank() && it.trim().length <= 80
    }

    val customPackageName by stringOption(
        key = "sbrowserClonePackageName",
        default = DEFAULT_CLONE_PACKAGE_NAME,
        title = "Package name",
        description =
            "Android package ID for side-by-side installation. It must differ from com.sec.android.app.sbrowser.",
        required = true
    ) {
        isValidClonePackageName(it)
    }

    execute {
        activeCloneAppName = requireNotNull(customAppName).trim()
        activeClonePackageName = requireNotNull(customPackageName).trim().lowercase(Locale.US)
    }

    finalize {
        val replacementPackage = activeClonePackageName

        // Samsung's code hard-codes its own provider authorities, content URIs, permission
        // names, and self-package references as DEX string constants (e.g.
        // MostVisitedSitesContract builds "content://com.sec.android.app.sbrowser.mostvisited/…"
        // and MostVisitedSitesModel registers a ContentObserver on it at startup). The manifest
        // rename alone leaves those stale and the app crashes on first launch with "Failed to
        // find provider". The manifest rename also rewrote every authority and
        // package-scoped permission, so the DEX constants matching those must follow.
        //
        // Everything else must stay: activity class names in IntentUtils.ACTIVITY_MAP and
        // MainActivityIdManager (the classes themselves are not renamed — rewriting these made
        // getActivityIdByClassName return -1 and crash the main activity), custom action
        // names (internal consistency only), "com.sec.android.app.sbrowser.beta" (a different
        // app), and "com.sec.android.app.sbrowser.1" (a Glide cache-key salt).
        val rewriteTargets = buildSet {
            add(ORIGINAL_PACKAGE)
            // Authorities from the original manifest (excluding external Samsung ones).
            listOf(
                "browser", "sbrowser2", "mostvisited", "account", "card", "bnrDocuments",
                "mediahistory", "backup", "backup2", "handoffData", "searchengine",
                "quickaccesspinned", "recentDownloadSearch", "recentWebsiteSearch",
                "sitessearchkeywords", "settingsearchkeywords", "notificationsearchkeywords",
                "searchindexables", "sfinder.searchprovider", "sync.setting.provider",
                "scloud.quickaccess.sync", "scloud.quickaccess.sync2", "scloud.sync",
                "webPushNotification", "operatorbookmarks", "migration", "PageContentProvider",
                "ChromeBrowserProvider", "DownloadFileProvider", "FileProvider",
                "ManageAppDataProvider", "CapsuleProvider", "provider.DumpProvider",
                "provider.routines.v3", "BrowserProviderProxy",
                "androidx-startup", "mlkitinitprovider", "aiSummary", "aiOnDeviceOptionsProvider"
            ).forEach { add("$ORIGINAL_PACKAGE.$it") }
        }

        fun rewriteDexString(value: String): String {
            // Self package: authorities, setPackage/setClassName targets, package comparisons.
            if (value == ORIGINAL_PACKAGE) return replacementPackage
            // Package-scoped permissions were renamed in the manifest.
            if (value.startsWith("$ORIGINAL_PACKAGE.permission.") ||
                value.startsWith("$ORIGINAL_PACKAGE.operatorbookmarks.permission.")
            ) {
                return replacementPackage + value.removePrefix(ORIGINAL_PACKAGE)
            }
            // Authority constants matched in UriMatcher / resolveContentProvider.
            if (value in rewriteTargets) {
                return replacementPackage + value.removePrefix(ORIGINAL_PACKAGE)
            }
            // Hard-built content URIs: rewrite only the authority segment. The character after
            // the original package must be a legal authority boundary ('/', '.' or end).
            val contentPrefix = "content://$ORIGINAL_PACKAGE"
            if (value.startsWith(contentPrefix)) {
                val next = value.getOrNull(contentPrefix.length)
                if (next == null || next == '/' || next == '.') {
                    return "content://$replacementPackage" + value.removePrefix(contentPrefix)
                }
            }
            return value
        }

        val clonedAccountType = "$replacementPackage.signin"

        // Query PatchClasses's O(1) / prefix string indexes instead of mutating all 16k+ classes.
        val candidateClasses = LinkedHashSet<ClassDef>(512)
        for (target in rewriteTargets) {
            candidateClasses.addAll(getAllClassesWithString(target))
        }
        candidateClasses.addAll(getAllClassesWithString(LEGACY_INTERNAL_ACCOUNT_TYPE))
        candidateClasses.addAll(getAllClassesWithString(UNCLONED_INTERNAL_ACCOUNT_TYPE))
        candidateClasses.addAll(
            classDefByStrings("$ORIGINAL_PACKAGE.permission.", StringComparisonType.STARTS_WITH),
        )
        candidateClasses.addAll(
            classDefByStrings(
                "$ORIGINAL_PACKAGE.operatorbookmarks.permission.",
                StringComparisonType.STARTS_WITH,
            ),
        )
        candidateClasses.addAll(
            classDefByStrings("content://$ORIGINAL_PACKAGE", StringComparisonType.STARTS_WITH),
        )
        // Extension classes merged after stringMap was built are not in stringMap; scan only them.
        classDefForEach { classDef ->
            if (classDef.type.startsWith("Lapp/mcpengu/extension/")) {
                candidateClasses.add(classDef)
            }
        }

        var rewrittenStrings = 0
        var rewrittenAccountTypes = 0
        for (classDef in candidateClasses) {
            val isSbrowserClass = classDef.type.startsWith("Lcom/sec/android/app/sbrowser/")
            // Inspect read-only instructions first so untouched classes are never cloned to MutableClass.
            var hasMatch = false
            for (method in classDef.methods) {
                val impl = method.implementation ?: continue
                for (instruction in impl.instructions) {
                    if (instruction.opcode != Opcode.CONST_STRING &&
                        instruction.opcode != Opcode.CONST_STRING_JUMBO
                    ) continue
                    val orig = ((instruction as ReferenceInstruction).reference as? StringReference)
                        ?.string ?: continue
                    val isAccountType = isSbrowserClass &&
                        (orig == LEGACY_INTERNAL_ACCOUNT_TYPE || orig == UNCLONED_INTERNAL_ACCOUNT_TYPE)
                    if (isAccountType || rewriteDexString(orig) != orig) {
                        hasMatch = true
                        break
                    }
                }
                if (hasMatch) break
            }
            if (!hasMatch) continue

            val mutable = mutableClassDefBy(classDef)
            for (method in mutable.methods) {
                val implementation = method.implementation ?: continue
                var index = 0
                for (instruction in implementation.instructions.toList()) {
                    if (instruction.opcode == Opcode.CONST_STRING ||
                        instruction.opcode == Opcode.CONST_STRING_JUMBO
                    ) {
                        val reference =
                            (instruction as ReferenceInstruction).reference as? StringReference
                        if (reference != null) {
                            val orig = reference.string
                            val isAccountType = isSbrowserClass &&
                                (orig == LEGACY_INTERNAL_ACCOUNT_TYPE || orig == UNCLONED_INTERNAL_ACCOUNT_TYPE)
                            val rewritten = if (isAccountType) clonedAccountType else rewriteDexString(orig)
                            if (rewritten != orig) {
                                val register = (instruction as OneRegisterInstruction).registerA
                                val replacement = if (instruction.opcode == Opcode.CONST_STRING_JUMBO) {
                                    BuilderInstruction31c(
                                        Opcode.CONST_STRING_JUMBO,
                                        register,
                                        ImmutableStringReference(rewritten),
                                    )
                                } else {
                                    BuilderInstruction21c(
                                        Opcode.CONST_STRING,
                                        register,
                                        ImmutableStringReference(rewritten),
                                    )
                                }
                                method.replaceInstruction(index, replacement)
                                if (isAccountType) {
                                    rewrittenAccountTypes++
                                } else {
                                    rewrittenStrings++
                                }
                            }
                        }
                    }
                    index++
                }
            }
        }
        println(
            "Clone Samsung Browser: rewrote $rewrittenStrings package-scoped DEX string constants " +
                "and $rewrittenAccountTypes internal accountType constants"
        )
    }
}
