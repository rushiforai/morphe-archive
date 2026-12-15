/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/maps/system/MapsSystemAndCoexistPatches.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / 100% Clean-Room Side-by-Side Clone, MicroG-RE Bridge, Original Vector Adaptive Icon Studio, Update Lock & User CA Trust

package app.zaxor.patches.maps.system

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.morphe.patcher.patch.stringOption
import app.zaxor.patches.maps.settings.mapsAuroraHubSuitePatch
import app.zaxor.patches.maps.shared.MapsConstants.CATEGORY_SYSTEM
import app.zaxor.patches.maps.shared.MapsConstants.COMPATIBILITY_MAPS
import app.zaxor.patches.maps.shared.MapsConstants.EXTENSION_FILE
import app.zaxor.patches.maps.shared.MapsConstants.GOOGLE_MAPS_LEGACY_SHA1
import app.zaxor.patches.maps.shared.MapsConstants.PACKAGE_NAME
import app.zaxor.patches.maps.shared.MapsMicroGRouteTable
import app.zaxor.patches.maps.shared.MapsPatchKernel
import app.zaxor.patches.maps.shared.MapsPatchKernel.ensureGmsLocationServiceRouterInstalled
import app.zaxor.patches.maps.shared.MapsPatchKernel.ensureMapsApiIdentityBridged
import app.zaxor.patches.maps.shared.MapsPatchKernel.ensureMapsLifecycleHooked
import app.zaxor.patches.maps.shared.MapsPatchKernel.ensurePhenotypeSystemFlagRelaxed
import app.zaxor.patches.maps.shared.MapsPatchKernel.ensurePlayServicesSelfCheckBypassed
import app.zaxor.patches.maps.shared.MapsPatchKernel.markMapsPatched
import app.zaxor.patches.maps.shared.currentMapsState
import app.zaxor.patches.maps.shared.mapsEl
import app.zaxor.patches.maps.shared.mapsStringRef
import org.w3c.dom.Document
import org.w3c.dom.Element

private const val DEFAULT_CLONE_PKG = "com.google.android.apps.maps.x0r"
private const val DEFAULT_APP_LABEL = "Maps Aurora"
private val PKG_REGEX = Regex("^[a-zA-Z][a-zA-Z0-9_]*(\\.[a-zA-Z][a-zA-Z0-9_]*)+$")

private fun Document.allElements(tag: String): List<Element> {
    val nl = getElementsByTagName(tag)
    return (0 until nl.length).mapNotNull { nl.item(it) as? Element }
}

private fun relocateScoped(value: String, oldPkg: String, newPkg: String): String? = when {
    value == oldPkg -> newPkg
    value.startsWith("$oldPkg.") -> newPkg + value.substring(oldPkg.length)
    value.startsWith("$oldPkg:") -> newPkg + value.substring(oldPkg.length)
    else -> null
}

private fun qualifyClass(raw: String, oldPkg: String): String = when {
    raw.startsWith(".") -> "$oldPkg$raw"
    !raw.contains('.') -> "$oldPkg.$raw"
    else -> raw
}

// ---------------------------------------------------------------------------
// 1. Clean-Room Side-by-Side Clone Package (default = true for Pixel / A18!)
// ---------------------------------------------------------------------------
private val clonePackageOption = stringOption(
    key = "packageName",
    default = DEFAULT_CLONE_PKG,
    title = "Clone package name",
    description = "Independent package name so Maps Aurora installs cleanly beside preinstalled stock Google Maps.",
    required = true,
) { it != null && PKG_REGEX.matches(it) && it != PACKAGE_NAME }

@Suppress("unused")
val mapsCleanRoomClonePackagePatch = patch(
    name = "Maps Side-by-Side Clone Package",
    description = "[3 Features] • 100% Clean-Room Coexistence Alongside Preinstalled System Google Maps (Essential on Pixel / Android 15–18) • Relocates Package, Authorities, Custom Permissions, Process Names, Activity-Aliases & Android 13–18 DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION • Rewrites Matching Authority String Literals in DEX",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MAPS)
    category(CATEGORY_SYSTEM)
    dependsOn(mapsAuroraHubSuitePatch)
    extendWith(EXTENSION_FILE)
    clonePackageOption()

    execute {
        ensureMapsLifecycleHooked()
        ensureMapsApiIdentityBridged()
        ensurePlayServicesSelfCheckBypassed()
        MapsDynamiteCertificatesFix.ensureGoogleCertificatesDynamiteCrashGuarded()
        val newPkg = clonePackageOption.value?.trim().orEmpty().ifEmpty { DEFAULT_CLONE_PKG }
        if (!PKG_REGEX.matches(newPkg) || newPkg == PACKAGE_NAME) {
            throw PatchException("Maps Aurora Clone: invalid package name '$newPkg'")
        }

        val state = currentMapsState()
        state.cloneTargetPkg = newPkg
        val relocatedLiterals = state.cloneRelocatedLiterals
        relocatedLiterals.clear()

        document("AndroidManifest.xml").use { manifest ->
            val root = manifest.documentElement
            val oldPkg = root.getAttribute("package").ifEmpty { PACKAGE_NAME }
            root.setAttribute("package", newPkg)

            // Qualify relative android:name classes on components before moving package
            for (tag in listOf("application", "activity", "service", "receiver", "provider")) {
                for (el in manifest.allElements(tag)) {
                    val cls = el.getAttribute("android:name")
                    if (cls.isNotEmpty() && (cls.startsWith(".") || !cls.contains('.'))) {
                        el.setAttribute("android:name", qualifyClass(cls, oldPkg))
                    }
                    val proc = el.getAttribute("android:process")
                    relocateScoped(proc, oldPkg, newPkg)?.let { el.setAttribute("android:process", it) }
                }
            }

            // Relocate provider authorities (semicolon separated, skipping empty or @string refs)
            for (el in manifest.allElements("provider")) {
                val raw = el.getAttribute("android:authorities")
                if (raw.isEmpty()) continue
                val mapped = raw.split(';').map { rawPart ->
                    val part = rawPart.trim()
                    if (part.isEmpty() || part.startsWith("@")) {
                        part
                    } else {
                        val r = relocateScoped(part, oldPkg, newPkg) ?: "$newPkg.$part"
                        if (part != PACKAGE_NAME && part != "$PACKAGE_NAME.phenotype") {
                            relocatedLiterals[part] = r
                        }
                        r
                    }
                }
                el.setAttribute("android:authorities", mapped.joinToString(";"))
            }

            // Relocate custom permissions, permission groups/trees & DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION
            for (tag in listOf("permission", "permission-group", "permission-tree", "uses-permission", "uses-permission-sdk-23")) {
                for (el in manifest.allElements(tag)) {
                    for (attr in listOf("android:name", "android:permissionGroup")) {
                        val name = el.getAttribute(attr)
                        relocateScoped(name, oldPkg, newPkg)?.let { moved ->
                            el.setAttribute(attr, moved)
                            if (name != PACKAGE_NAME) relocatedLiterals[name] = moved
                        }
                    }
                }
            }
            for (el in manifest.allElements("*")) {
                for (attr in listOf("android:permission", "android:readPermission", "android:writePermission")) {
                    val perm = el.getAttribute(attr)
                    relocateScoped(perm, oldPkg, newPkg)?.let { el.setAttribute(attr, it) }
                }
                val affinity = el.getAttribute("android:taskAffinity")
                if (affinity.startsWith("com.google.android.")) {
                    val movedAffinity = relocateScoped(affinity, oldPkg, newPkg) ?: "$newPkg.$affinity"
                    el.setAttribute("android:taskAffinity", movedAffinity)
                }
            }

            // Relocate activity-alias names & targetActivity qualification
            for (el in manifest.allElements("activity-alias")) {
                val name = el.getAttribute("android:name")
                relocateScoped(name, oldPkg, newPkg)?.let { el.setAttribute("android:name", it) }
                val target = el.getAttribute("android:targetActivity")
                if (target.isNotEmpty() && (target.startsWith(".") || !target.contains('.'))) {
                    el.setAttribute("android:targetActivity", qualifyClass(target, oldPkg))
                }
            }

            // Disable Geofencing RestartDetectionBroadcastReceiver on cloned packages so
            // BOOT_COMPLETED / MY_PACKAGE_REPLACED goAsync() never triggers a 10s background ANR.
            for (receiver in manifest.allElements("receiver")) {
                val rName = receiver.getAttribute("android:name")
                if (rName == "com.google.android.apps.gmm.geofence.RestartDetectionBroadcastReceiver" ||
                    rName.endsWith(".geofence.RestartDetectionBroadcastReceiver")
                ) {
                    receiver.setAttribute("android:enabled", "false")
                }
            }

            // Issue #182: Declare modern Google Maps Share short-link hosts (maps.app.goo.gl & app.goo.gl)
            // on every https intent-filter that already declares goo.gl so Share links route to the clone.
            for (filter in manifest.allElements("intent-filter")) {
                var hasHttps = false
                var hasGooGl = false
                val existingHosts = hashSetOf<String>()
                val nodes = filter.childNodes
                for (i in 0 until nodes.length) {
                    val child = nodes.item(i) as? org.w3c.dom.Element ?: continue
                    if (child.tagName != "data") continue
                    if (child.getAttribute("android:scheme") == "https") hasHttps = true
                    val host = child.getAttribute("android:host")
                    if (host.isNotEmpty()) {
                        existingHosts.add(host)
                        if (host == "goo.gl") hasGooGl = true
                    }
                }
                if (hasHttps && hasGooGl) {
                    for (extraHost in listOf("maps.app.goo.gl", "app.goo.gl")) {
                        if (extraHost !in existingHosts) {
                            val dataEl = manifest.createElement("data")
                            dataEl.setAttribute("android:scheme", "https")
                            dataEl.setAttribute("android:host", extraHost)
                            filter.appendChild(dataEl)
                        }
                    }
                }
            }
        }

        markMapsPatched("clonePackagePatched")
    }

    finalize {
        val state = currentMapsState()
        val relocatedLiterals = state.cloneRelocatedLiterals
        val newPkg = state.cloneTargetPkg ?: return@finalize
        if (relocatedLiterals.isEmpty()) return@finalize
        MapsPatchKernel.rewriteDexStringLiterals(
            skipMethod = { m ->
                m.implementation?.instructions?.any { it.mapsStringRef() == "$PACKAGE_NAME.phenotype" } == true
            },
        ) { lit ->
            relocatedLiterals[lit]?.let { return@rewriteDexStringLiterals it }
            if (lit.startsWith("content://")) {
                val rest = lit.removePrefix("content://")
                val auth = rest.substringBefore('/')
                relocatedLiterals[auth]?.let { moved ->
                    return@rewriteDexStringLiterals "content://$moved" + rest.substring(auth.length)
                }
                if (auth.startsWith("$PACKAGE_NAME.") && auth != "$PACKAGE_NAME.phenotype") {
                    val moved = newPkg + auth.substring(PACKAGE_NAME.length)
                    return@rewriteDexStringLiterals "content://$moved" + rest.substring(auth.length)
                }
            }
            null
        }
        // Issue #210: Google Maps builds a static ImmutableMap<String, Integer> in <clinit>
        // mapping package variants ("com.google.android.apps.gmm.fishfood", "com.google.android.apps.maps", ...)
        // to app-type IDs and looks up Application.getPackageName() with requireNonNull() on Share / Location Sharing.
        // Rewriting the stock package key in that map to newPkg prevents NullPointerException on Clone builds.
        MapsPatchKernel.rewriteDexStringLiterals(
            skipMethod = { m ->
                if (m.name != "<clinit>") return@rewriteDexStringLiterals true
                val insns = m.implementation?.instructions ?: return@rewriteDexStringLiterals true
                var hasFishfood = false
                var hasMapsPkg = false
                for (insn in insns) {
                    val s = insn.mapsStringRef() ?: continue
                    if (s == "com.google.android.apps.gmm.fishfood") hasFishfood = true
                    else if (s == PACKAGE_NAME) hasMapsPkg = true
                }
                !(hasFishfood && hasMapsPkg)
            },
        ) { lit ->
            if (lit == PACKAGE_NAME) newPkg else null
        }
    }
}

// ---------------------------------------------------------------------------
// 2. Clean-Room GmsCore / MicroG-RE & Original MicroG ROM Bridge (Opt-In)
// ---------------------------------------------------------------------------
private val microgVariantOption = stringOption(
    key = "microgVariant",
    default = "microg_re",
    values = mapOf(
        "MicroG-RE / ReVanced GmsCore (Non-Root Side-by-Side)" to "microg_re",
        "Morphe GmsCore (app.morphe.android.gms)" to "morphe_gms",
        "Original MicroG ROM (Signature-Spoofing ROMs)" to "original_microg",
    ),
    title = "MicroG runtime variant",
    description = "Choose MicroG-RE (app.revanced.android.gms) or Morphe GmsCore (app.morphe.android.gms) for non-root phones, or Original MicroG on signature-spoofing custom ROMs.",
    required = true,
) { it in setOf("microg_re", "morphe_gms", "original_microg") }

@Suppress("unused")
val mapsCleanRoomMicrogBridgePatch = patch(
    name = "Maps GmsCore / MicroG-RE Compatibility Bridge",
    description = "[6 Features] • Complete Clean-Room MicroG-RE / Morphe GmsCore Router (Account Type com.google, 60+ Verified Auth/Location/Places/Phenotype/Clearcut Services & Content URIs) • Injects SPOOFED_PACKAGE_NAME, Official Maps SHA-1 SPOOFED_PACKAGE_SIGNATURE & Scoped <queries> • Relaxes GoogleSignatureVerifier, GooglePlayServicesUtilLight & Phenotype FLAG_SYSTEM for Non-Root Sign-In • Supports Original MicroG Signature-Spoofing ROMs (Opt-in)",
    default = false,
) {
    compatibleWith(COMPATIBILITY_MAPS)
    category(CATEGORY_SYSTEM)
    dependsOn(mapsAuroraHubSuitePatch)
    extendWith(EXTENSION_FILE)
    microgVariantOption()

    execute {
        ensureMapsLifecycleHooked()
        ensureMapsApiIdentityBridged()
        ensurePlayServicesSelfCheckBypassed()
        MapsDynamiteCertificatesFix.ensureGoogleCertificatesDynamiteCrashGuarded()

        val variant = microgVariantOption.value ?: "microg_re"
        val originalRomMode = variant == "original_microg"
        val routeTable = if (originalRomMode) {
            null
        } else {
            val vendor = if (variant == "morphe_gms") {
                MapsMicroGRouteTable.MORPHE_VENDOR_NAMESPACE
            } else {
                MapsMicroGRouteTable.DEFAULT_VENDOR_NAMESPACE
            }
            MapsMicroGRouteTable(vendor)
        }
        currentMapsState().microgRouteTable = routeTable

        if (!originalRomMode) {
            ensurePhenotypeSystemFlagRelaxed()
            ensureGmsLocationServiceRouterInstalled()
        }

        document("AndroidManifest.xml").use { manifest ->
            val root = manifest.documentElement
            val application = manifest.getElementsByTagName("application").item(0) as? Element
                ?: throw PatchException("Maps Aurora MicroG: missing <application> element.")

            if (routeTable != null) {
                for (el in manifest.allElements("*")) {
                    val attrs = when (el.tagName) {
                        "permission", "uses-permission", "uses-permission-sdk-23" -> listOf("android:name")
                        else -> listOf("android:permission", "android:readPermission", "android:writePermission")
                    }
                    for (attr in attrs) {
                        val cur = el.getAttribute(attr)
                        if (el.tagName == "receiver" && attr == "android:permission" &&
                            cur == "com.google.android.gms.permission.PHENOTYPE_UPDATE_BROADCAST"
                        ) {
                            el.removeAttribute(attr)
                            continue
                        }
                        val routed = routeTable.permissionMap[cur] ?: continue
                        el.setAttribute(attr, routed)
                    }
                }
                for (act in manifest.allElements("action")) {
                    val routed = routeTable.actionMap[act.getAttribute("android:name")] ?: continue
                    act.setAttribute("android:name", routed)
                }
                // MicroG-RE does not answer Play Services GeofencingClient goAsync() callbacks on
                // BOOT_COMPLETED / MY_PACKAGE_REPLACED, triggering a 10s broadcast ANR in
                // RestartDetectionBroadcastReceiver on Android 14–16. Disable only that receiver.
                for (receiver in manifest.allElements("receiver")) {
                    val rName = receiver.getAttribute("android:name")
                    if (rName == "com.google.android.apps.gmm.geofence.RestartDetectionBroadcastReceiver"
                        || rName.endsWith(".geofence.RestartDetectionBroadcastReceiver")
                    ) {
                        receiver.setAttribute("android:enabled", "false")
                    }
                }
            }

            val queriesNodes = root.getElementsByTagName("queries")
            val queries = if (queriesNodes.length > 0) {
                queriesNodes.item(0) as Element
            } else {
                manifest.createElement("queries").also { root.insertBefore(it, root.firstChild) }
            }
            val queried = (0 until queries.childNodes.length)
                .mapNotNull { queries.childNodes.item(it) as? Element }
                .filter { it.tagName == "package" }
                .map { it.getAttribute("android:name") }
                .toMutableSet()
            val queryTargets = if (originalRomMode) {
                listOf("com.google.android.gms")
            } else {
                listOf(
                    "com.google.android.gms",
                    MapsMicroGRouteTable.REVANCED_GMS_PACKAGE,
                    MapsMicroGRouteTable.MORPHE_GMS_PACKAGE,
                )
            }
            for (pkg in queryTargets) {
                if (queried.add(pkg)) {
                    queries.appendChild(manifest.mapsEl("package", "android:name" to pkg))
                }
            }

            fun upsertMeta(key: String, value: String) {
                val existing = manifest.allElements("meta-data").firstOrNull { it.getAttribute("android:name") == key }
                if (existing != null) {
                    existing.setAttribute("android:value", value)
                } else {
                    application.appendChild(manifest.mapsEl("meta-data", "android:name" to key, "android:value" to value))
                }
            }

            if (routeTable != null) {
                upsertMeta("${routeTable.gmsPackage}.SPOOFED_PACKAGE_NAME", PACKAGE_NAME)
                upsertMeta("${routeTable.gmsPackage}.SPOOFED_PACKAGE_SIGNATURE", GOOGLE_MAPS_LEGACY_SHA1)
                upsertMeta("${routeTable.vendorNamespace}.MICROG_PACKAGE_NAME", routeTable.gmsPackage)
                upsertMeta("${routeTable.gmsPackage}.MICROG_PACKAGE_NAME", routeTable.gmsPackage)
            } else {
                upsertMeta("org.microg.gms.SPOOF_SIGNATURE", "true")
            }
        }
        markMapsPatched("microgCleanRoomPatched")
    }

    finalize {
        val routeTable = currentMapsState().microgRouteTable ?: return@finalize
        MapsPatchKernel.rewriteDexStringLiterals(mapper = routeTable::mapDexString)
    }
}

// ---------------------------------------------------------------------------
// 3. Clean-Room Custom App Name & 6 Original Vector Adaptive Launcher Icons
// ---------------------------------------------------------------------------
private data class VectorIconTheme(
    val bgHex: String,
    val ringHex: String,
    val pinHex: String,
    val coreHex: String,
)

private val VECTOR_ICON_THEMES = linkedMapOf(
    "keep" to null,
    "obsidian_compass" to VectorIconTheme("#0B1120", "#14B8A6", "#38BDF8", "#F8FAFC"),
    "emerald_route" to VectorIconTheme("#064E3B", "#10B981", "#34D399", "#ECFDF5"),
    "neon_pin" to VectorIconTheme("#1E1B4B", "#818CF8", "#F472B6", "#FFFFFF"),
    "cyber_radar" to VectorIconTheme("#090D16", "#06B6D4", "#22D3EE", "#CFFAFE"),
    "midnight_oled" to VectorIconTheme("#000000", "#0EA5E9", "#E2E8F0", "#0F172A"),
    "classic_light" to VectorIconTheme("#F8FAFC", "#0F766E", "#2563EB", "#FFFFFF"),
    "legacy_classic" to VectorIconTheme("#34A853", "#FBBC05", "#EA4335", "#4285F4"),
)

private val customAppNameOption = stringOption(
    key = "appName",
    default = DEFAULT_APP_LABEL,
    title = "Custom launcher name",
    description = "Split-safe launcher and app-switcher display name for Maps Aurora.",
    required = true,
) { !it.isNullOrBlank() }

private val customVectorIconOption = stringOption(
    key = "appIcon",
    default = "obsidian_compass",
    values = mapOf(
        "Keep Stock Google Maps Icon" to "keep",
        "Obsidian Compass (Dark Teal Vector)" to "obsidian_compass",
        "Emerald Route (Deep Green Vector)" to "emerald_route",
        "Neon Pin (Indigo Magenta Vector)" to "neon_pin",
        "Cyber Radar (Cyan Night Vector)" to "cyber_radar",
        "Midnight OLED (Pure Black Vector)" to "midnight_oled",
        "Classic Light (Crisp Light Vector)" to "classic_light",
        "Legacy Classic Folded Map (Vector)" to "legacy_classic",
    ),
    title = "Original KazeXor vector launcher icon",
    description = "100% original KazeXor geometric Android VectorDrawable adaptive icon (zero third-party artwork).",
    required = true,
) { it in VECTOR_ICON_THEMES.keys }

@Suppress("unused")
val mapsCustomBrandingVectorIconPatch = patch(
    name = "Maps Custom App Name & Vector Adaptive Icon Studio",
    description = "[2 Features] • Split-Safe Custom Launcher Name (Default: Maps Aurora) • 6 Original KazeXor Geometric VectorDrawable Adaptive Icons (Obsidian Compass, Emerald Route, Neon Pin, Cyber Radar, Midnight OLED, Classic Light — Opt-in)",
    default = false,
) {
    compatibleWith(COMPATIBILITY_MAPS)
    category(CATEGORY_SYSTEM)
    dependsOn(mapsAuroraHubSuitePatch)
    extendWith(EXTENSION_FILE)
    customAppNameOption()
    customVectorIconOption()

    execute {
        ensureMapsLifecycleHooked()
        val label = customAppNameOption.value?.trim().orEmpty().ifEmpty { DEFAULT_APP_LABEL }
        val iconKey = customVectorIconOption.value?.trim().orEmpty().ifEmpty { "obsidian_compass" }
        val theme = VECTOR_ICON_THEMES[iconKey]

        document("res/values/strings.xml").use { strings ->
            val res = strings.getElementsByTagName("resources").item(0) as Element
            val el = strings.createElement("string")
            el.setAttribute("name", "zaxor_maps_custom_label")
            el.textContent = label
            res.appendChild(el)
        }

        if (theme != null) {
            val bgFile = resourceFile("res/drawable/zaxor_maps_ic_bg.xml")
            bgFile.parentFile?.mkdirs()
            bgFile.writeText(
                """
                <shape xmlns:android="http://schemas.android.com/apk/res/android" android:shape="rectangle">
                    <solid android:color="${theme.bgHex}" />
                </shape>
                """.trimIndent() + "\n",
            )
            val fgFile = resourceFile("res/drawable/zaxor_maps_ic_fg.xml")
            fgFile.writeText(
                """
                <vector xmlns:android="http://schemas.android.com/apk/res/android"
                    android:width="108dp"
                    android:height="108dp"
                    android:viewportWidth="108"
                    android:viewportHeight="108">
                    <path android:fillColor="${theme.ringHex}"
                        android:pathData="M54,22 A32,32 0 1,0 54,86 A32,32 0 1,0 54,22 Z M54,30 A24,24 0 1,1 54,78 A24,24 0 1,1 54,30 Z" />
                    <path android:fillColor="${theme.pinHex}"
                        android:pathData="M54,26 L66,60 L54,52 L42,60 Z" />
                    <path android:fillColor="${theme.coreHex}"
                        android:pathData="M54,48 A6,6 0 1,0 54,60 A6,6 0 1,0 54,48 Z" />
                </vector>
                """.trimIndent() + "\n",
            )
            val mipFile = resourceFile("res/mipmap-anydpi-v26/zaxor_maps_launcher.xml")
            mipFile.parentFile?.mkdirs()
            mipFile.writeText(
                """
                <adaptive-icon xmlns:android="http://schemas.android.com/apk/res/android">
                    <background android:drawable="@drawable/zaxor_maps_ic_bg" />
                    <foreground android:drawable="@drawable/zaxor_maps_ic_fg" />
                </adaptive-icon>
                """.trimIndent() + "\n",
            )
        }

        document("AndroidManifest.xml").use { manifest ->
            val application = manifest.getElementsByTagName("application").item(0) as? Element
                ?: throw PatchException("Maps Aurora Branding: missing <application> element.")
            application.setAttribute("android:label", "@string/zaxor_maps_custom_label")
            if (theme != null) {
                application.setAttribute("android:icon", "@mipmap/zaxor_maps_launcher")
                application.setAttribute("android:roundIcon", "@mipmap/zaxor_maps_launcher")
            }
            for (tag in listOf("activity", "activity-alias")) {
                for (el in manifest.allElements(tag)) {
                    if (el.getAttribute("android:label") == "@string/MAPS_APP_NAME") {
                        el.setAttribute("android:label", "@string/zaxor_maps_custom_label")
                    }
                    if (theme != null && el.hasAttribute("android:icon")) {
                        el.setAttribute("android:icon", "@mipmap/zaxor_maps_launcher")
                    }
                    if (theme != null && el.hasAttribute("android:roundIcon")) {
                        el.setAttribute("android:roundIcon", "@mipmap/zaxor_maps_launcher")
                    }
                }
            }
        }
        markMapsPatched("customBrandingPatched")
    }
}

// ---------------------------------------------------------------------------
// 4. Clean-Room Play Store Auto-Update Version Lock (Opt-In)
// ---------------------------------------------------------------------------
private val lockVersionCodeOption = stringOption(
    key = "versionCode",
    default = "2147483647",
    title = "Manifest versionCode",
    description = "Raises android:versionCode (default 2147483647) to prevent Play Store / Aurora Store auto-updates.",
    required = true,
) { it != null && it.toIntOrNull()?.let { n -> n > 0 } == true }

@Suppress("unused")
val mapsVersionLockPatch = patch(
    name = "Maps Play Store Auto-Update Version Lock",
    description = "[1 Feature] • Sets Manifest android:versionCode to Max Int (or Custom) to Block Unwanted Play Store / Aurora Store Overwrites (Opt-in)",
    default = false,
) {
    compatibleWith(COMPATIBILITY_MAPS)
    category(CATEGORY_SYSTEM)
    dependsOn(mapsAuroraHubSuitePatch)
    extendWith(EXTENSION_FILE)
    lockVersionCodeOption()

    execute {
        ensureMapsLifecycleHooked()
        val code = lockVersionCodeOption.value?.trim().orEmpty().ifEmpty { "2147483647" }
        document("AndroidManifest.xml").use { manifest ->
            manifest.documentElement.setAttribute("android:versionCode", code)
        }
        markMapsPatched("versionCodePatched")
    }
}

// ---------------------------------------------------------------------------
// 5. Clean-Room HTTPS Proxy & User CA Certificate Trust (Opt-In)
// ---------------------------------------------------------------------------
@Suppress("unused")
val mapsUserCaTrustPatch = patch(
    name = "Maps HTTPS Proxy & User CA Certificate Trust",
    description = "[1 Feature] • Configures Android network_security_config to Trust User-Installed CA Certificates for Local Debugging or Enterprise Proxies Without Root (Opt-in)",
    default = false,
) {
    compatibleWith(COMPATIBILITY_MAPS)
    category(CATEGORY_SYSTEM)
    dependsOn(mapsAuroraHubSuitePatch)
    extendWith(EXTENSION_FILE)

    execute {
        ensureMapsLifecycleHooked()
        val nscXml = resourceFile("res/xml/zaxor_maps_network_security_config.xml")
        nscXml.parentFile?.mkdirs()
        nscXml.writeText(
            """
            <?xml version="1.0" encoding="utf-8"?>
            <network-security-config>
                <base-config cleartextTrafficPermitted="false">
                    <trust-anchors>
                        <certificates src="system" />
                        <certificates src="user" />
                    </trust-anchors>
                </base-config>
            </network-security-config>
            """.trimIndent() + "\n",
        )
        document("AndroidManifest.xml").use { manifest ->
            val application = manifest.getElementsByTagName("application").item(0) as? Element
                ?: throw PatchException("Maps Aurora User CA: missing <application> element.")
            application.setAttribute("android:networkSecurityConfig", "@xml/zaxor_maps_network_security_config")
        }
        markMapsPatched("trustUserCertsPatched")
    }
}
