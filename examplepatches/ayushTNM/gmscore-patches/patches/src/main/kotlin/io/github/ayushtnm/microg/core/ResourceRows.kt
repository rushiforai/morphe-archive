package io.github.ayushtnm.microg.core

import io.github.ayushtnm.microg.core.Release

/**
 * One exact value of one element of the input: the only kind of change isolateResources makes, and the
 * only kind of value it asserts is kept.
 *
 * An element is selected by its document, its exact tag path from the document root ([path]), its own
 * [ownerAttribute], `android:name` unless stated ([owner], null to select by path alone) and the
 * `android:name` of its component ([parent], null for none). An element at any other path never matches. Exactly [count] elements must match: 1 for a
 * row that exists, 0 for one that must be absent.
 *
 * @param document [MANIFEST], or the logical name of an XML resource, such as `authenticator`.
 * @param path The tag names from the document root down to the element, such as `manifest/uses-permission`.
 * @param target The value after isolation; equal to [source] for a kept value.
 */
internal data class Row(
    val document: String,
    val parent: String?,
    val path: String,
    val owner: String?,
    val attribute: String,
    val source: String,
    val target: String,
    val count: Int = 1,
    val ownerAttribute: String = "android:name",
) {
    /** The tag of the element. */
    val element get() = path.substringAfterLast('/')

    /** The stable sort key of the row. */
    val key = listOf(document, element, parent.orEmpty(), owner.orEmpty(), attribute).joinToString("|")

    val changes get() = source != target
}

/** Every resource row of the release: the values isolateResources changes and the values it keeps. */
internal object ResourceRows {
    private const val NAME = "android:name"

    /** The row tags that are children of the manifest root. */
    private val MANIFEST_CHILDREN = frozenSet("permission", "permission-group", "permission-tree", "uses-permission", "uses-sdk", "application")

    /** The row tags that are children of the application. */
    private val APPLICATION_CHILDREN = frozenSet("activity", "activity-alias", "service", "receiver", "provider", "library", "meta-data")

    /** The manifest rows, sorted by key. */
    val manifest: List<Row> by PerVersion {
        buildList {
            // Identity: application ID (which also renames the resource table package), library and process.
            add(manifestRow("manifest", null, "package", Release.PACKAGE_NAME, Namespace.packages))
            Release.LIBRARIES.forEach { add(manifestRow("library", it, NAME, it, Namespace.libraries)) }
            Release.PROCESSES.forEach {
                add(manifestRow("service", Release.DROIDGUARD_SERVICE, "android:process", it, Namespace.processes))
            }

            // Declarations and requests of owned permissions, groups and trees.
            Release.PERMISSIONS.forEach { add(manifestRow("permission", it, NAME, it, Namespace.permissions)) }
            Release.GROUPS.forEach { add(manifestRow("permission-group", it, NAME, it, Namespace.groups)) }
            Release.TREES.forEach { add(manifestRow("permission-tree", it, NAME, it, Namespace.trees)) }
            Release.OWNED_GROUP_REFERENCES.forEach { (permission, group) ->
                add(manifestRow("permission", permission, "android:permissionGroup", group, Namespace.groups))
            }
            Release.OWNED_REQUESTS.forEach { add(manifestRow("uses-permission", it, NAME, it, Namespace.permissions)) }

            // Guards and authorities.
            Release.OWNED_GUARDS.forEach { guard ->
                add(manifestRow(guard.tag, guard.component, guard.attribute, guard.permission, Namespace.permissions))
            }
            Release.PROVIDER_AUTHORITIES.forEach { (provider, authority) ->
                add(manifestRow("provider", provider, "android:authorities", authority, Namespace.authorities))
            }

            // Kept: platform guards, requests and groups, which must not resolve to owned declarations.
            Release.EXTERNAL_GUARDS.forEach { add(kept(it.tag, it.component, it.attribute, it.permission)) }
            Release.EXTERNAL_REQUESTS.forEach { add(kept("uses-permission", it, NAME, it)) }
            Release.PLATFORM_GROUP_REFERENCES.forEach { (permission, group) ->
                add(kept("permission", permission, "android:permissionGroup", group))
            }

            // Kept: account registrations, which name their XML resources by logical name.
            Release.REGISTRATIONS.forEach {
                add(Row(MANIFEST, it.service, REGISTRATION_PATH, it.metadata, "android:resource", "@xml/${it.resource}", "@xml/${it.resource}"))
            }

            // Settings uses an explicit same-app component. Do not expose it through the public login filter.
            add(Row(MANIFEST, null, manifestPath("activity"), "org.microg.gms.auth.login.LoginActivity", "android:exported", "true", "false"))

            // Kept: launcher, private activity, task affinities, backup and SDK levels.
            add(kept("activity-alias", Release.LAUNCHER_ALIAS, "android:targetActivity", Release.LAUNCHER_TARGET))
            add(kept("activity", Release.PACKAGE_OVERRIDE_ACTIVITY, "android:exported", "false"))
            Release.TASK_AFFINITY_COMPONENTS.forEach { (tag, component) ->
                add(kept(tag, component, "android:taskAffinity", Release.TASK_AFFINITY))
            }
            Release.EMPTY_TASK_AFFINITY_COMPONENTS.forEach { (tag, component) ->
                add(kept(tag, component, "android:taskAffinity", ""))
            }

            // Kept: processes private to the app.
            Release.PRIVATE_PROCESS_COMPONENTS.forEach { add(kept(it.tag, it.component, "android:process", it.value)) }
            add(kept("application", Release.APPLICATION_CLASS, "android:allowBackup", "true"))
            add(kept("uses-sdk", null, "android:minSdkVersion", Release.MIN_SDK))
            add(kept("uses-sdk", null, "android:targetSdkVersion", Release.TARGET_SDK))

            // Absent: the settings authority falls back to the package name only without this metadata.
            add(Row(MANIFEST, null, manifestPath("meta-data"), Release.SOURCE_PACKAGE_KEY, NAME, Release.SOURCE_PACKAGE_KEY, Release.SOURCE_PACKAGE_KEY, 0))
        }.sortedBy { it.key }.frozen().also(::checkKeys)
    }

    /** The rows of the account registration and click-path XML resources, sorted by key. */
    val xml: List<Row> =
        buildList {
            Release.REGISTRATIONS.forEach {
                add(Row(it.resource, null, it.root, null, "android:accountType", it.accountType, Namespace.accounts.getValue(it.accountType)))
            }
            add(Row("contact_syncadapter", null, "sync-adapter", null, "android:contentAuthority", Release.CONTACTS_AUTHORITY, Release.CONTACTS_AUTHORITY))

            // Settings click paths: each intent's target package, the app's own, and its discriminator, kept.
            Release.CLICK_PATHS.forEach {
                val target = if (it.targetPackage == Release.PACKAGE_NAME) Namespace.packages.getValue(it.targetPackage) else it.targetPackage
                add(Row(it.resource, null, it.path, it.value, "android:targetPackage", it.targetPackage, target, ownerAttribute = it.discriminator))
                add(Row(it.resource, null, it.path, it.value, it.discriminator, it.value, it.value, ownerAttribute = it.discriminator))
            }
        }.sortedBy { it.key }.frozen().also(::checkKeys)

    private fun checkKeys(rows: List<Row>) = check(rows.distinctBy { it.key }.size == rows.size) { "Duplicate resource row" }

    private fun manifestRow(
        element: String,
        owner: String?,
        attribute: String,
        source: String,
        map: Map<String, String>,
    ) = Row(MANIFEST, null, manifestPath(element), owner, attribute, source, map.getValue(source))

    /** A kept value of the manifest element [element], at its tag path. */
    private fun kept(
        element: String,
        owner: String?,
        attribute: String,
        value: String,
    ) = Row(MANIFEST, null, manifestPath(element), owner, attribute, value, value)

    /** The tag path of a manifest row's element: the root, a child of the root, or a child of the application. */
    private fun manifestPath(tag: String) = when (tag) {
        "manifest" -> tag
        in MANIFEST_CHILDREN -> "manifest/$tag"
        in APPLICATION_CHILDREN -> "manifest/application/$tag"
        else -> error("No path for $tag")
    }
}
