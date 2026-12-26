package io.github.ayushtnm.microg.core

import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.listDecodableFiles
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resource.hasResourceId
import io.github.ayushtnm.microg.core.Release
import org.w3c.dom.Document
import org.w3c.dom.Element
import java.io.Closeable

internal const val SETTINGS_ADD_ACCOUNT = "app.revanced.android.gms.settings.ADD_ACCOUNT"

/** Morphe clients bind the push service with this action. */
internal const val PUSH_REGISTER = "app.revanced.android.c2dm.intent.REGISTER"

/** The exported name of the login screen for clients. The code admits it only with a ticket; the screen itself stays private. */
internal const val CLIENT_LOGIN = "org.microg.gms.auth.login.ClientLoginActivity"
private const val STAGE = "resources"
private const val NAME = "android:name"

private const val DUMMY = "org.microg.gms.DummyService"

private class ServiceFilter(
    val owner: String,
    vararg suffixes: String,
    val exported: String? = null,
) {
    val aliases = frozenMap(suffixes.map { "com.google.android.$it" to "app.revanced.android.$it" })
}

// Null preserves the existing SDK 29 export default. DummyService reports API_DISABLED, not support.
private val SERVICE_FILTERS =
    frozenRows(
        ServiceFilter("org.microg.gms.common.GmsCommonService", "gms.common.service.START"),
        ServiceFilter("org.microg.gms.cast.CastDeviceControllerService", "gms.cast.service.BIND_CAST_DEVICE_CONTROLLER_SERVICE"),
        ServiceFilter("org.microg.gms.oss.licenses.core.OssLicensesService", "gms.oss.licenses.service.START", exported = "true"),
        ServiceFilter(
            DUMMY,
            "gms.cast.firstparty.START",
            "gms.cast_mirroring.service.START",
            "gms.cast.remote_display.service.START",
            "gms.common.download.START",
            "gms.fonts.service.START",
            "gms.instantapps.START",
            "mdd.service.START",
        ),
    )

private val OWNED_PREFIXES = frozenList("com.google", "org.microg")
private val GUARD_ATTRIBUTES = frozenList("android:permission", "android:readPermission", "android:writePermission")

/**
 * The string and array resources of the resource table, by values file, such as `res/values/strings.xml`.
 */
internal interface TableValues {
    /** The values files named [file], such as `strings.xml`, of every configuration that declare [name]. */
    fun declaring(
        file: String,
        name: String,
    ): List<String>

    /** The value of the string [name] in the values file [path]. */
    fun value(
        path: String,
        name: String,
    ): String?

    /**
     * The children of the array [name] in the values file [path], in order: the value of each item, null for a
     * child that is not an item. Null if the file does not declare [name].
     */
    fun items(
        path: String,
        name: String,
    ): List<String?>?

    /** Sets the value of the string [name] in the values file [path]. */
    fun set(
        path: String,
        name: String,
        value: String,
    )
}

/** [values] read as they are, with writes kept in memory: a read-only copy for the checks that run first. */
internal class TableValuesCopy(
    private val values: TableValues,
) : TableValues {
    private val written = HashMap<Pair<String, String>, String>()

    override fun declaring(
        file: String,
        name: String,
    ) = values.declaring(file, name)

    override fun value(
        path: String,
        name: String,
    ) = written[path to name] ?: values.value(path, name)

    override fun items(
        path: String,
        name: String,
    ) = values.items(path, name)

    override fun set(
        path: String,
        name: String,
        value: String,
    ) {
        written[path to name] = value
    }
}

/**
 * Moves the owned identities of the manifest, the account registration XML resources and the Settings click
 * paths to [Namespace].
 *
 * Every selector matches an element only at its exact tag path from the document root, so an element at any
 * other path never satisfies a row. Before changing anything, first every count, so a wrong value never hides
 * a missing or duplicate row: the manifest rows, the exact guard and registration inventories, the element
 * totals by tag path and the exact inventory of every inventoried attribute family; the table rows, the kept
 * first item of `array/signature_want_fake` and `string/package_id`; the registration and click-path
 * resources through the resource table, by sorted logical name, and their rows, totals and families. Then
 * every value in the same order, by sorted key: the manifest rows, guard resolution, the table rows, the rows
 * of the resources. Then it changes exactly the rows that change, and the table value, and checks the result:
 * nothing else changed, the table rows, every owned guard resolves to a renamed declaration, no platform guard
 * resolves locally, and only the inventoried names of the release remain. The click-path resources of [Release.READ_ONLY_CLICK_PATH_RESOURCES] are
 * only read: their references follow the table, and `array/signature_want_fake` is never written.
 *
 * @param table The decodable paths of an XML resource of the resource table by its logical name,
 * empty if the table has no such resource.
 * @param open Opens the decoded XML resource at a path, to change it.
 * @param read Reads the decoded XML resource at a path, never to be written.
 * @param values The string and array resources of the resource table.
 * @throws app.morphe.patcher.patch.PatchException The first failed check, see [failure].
 */
internal fun isolate(
    manifest: Document,
    table: (String) -> List<String>,
    open: (String) -> Document,
    read: (String) -> Document,
    values: TableValues,
) {
    // Counts of every input, before any value is compared: the manifest, the table, then the registration and
    // click-path resources by sorted logical name.
    val manifestMatches = countRows(manifest, ResourceRows.manifest)
    checkInventory(guardKeys(manifest), (Release.OWNED_GUARDS + Release.EXTERNAL_GUARDS).map { it.key() })
    checkInventory(
        registrationKeys(manifest),
        Release.REGISTRATIONS.map { "$REGISTRATION_PATH|${it.service}|${it.metadata}|@xml/${it.resource}" },
    )
    checkTotals(manifest, Release.ELEMENT_TOTALS)
    checkFamilies(manifest, ResourceRows.manifest)
    countTable(values)

    val resources = (Release.REGISTRATIONS.map { it.resource } + Release.CLICK_PATHS.map { it.resource }).toSortedSet()
    val xml =
        resources.associateWith { resource ->
            val paths = table(resource)
            if (paths.size != 1) throw failure(STAGE, "resolution", 1, paths.size)
            if (paths.single() != "res/xml/$resource.xml") throw failure(STAGE, "resolution", 1, 0)
            if (resource in Release.READ_ONLY_CLICK_PATH_RESOURCES) read(paths.single()) else open(paths.single())
        }
    val xmlMatches =
        ResourceRows.xml.groupBy { it.document }.toSortedMap().map { (resource, rows) ->
            val document = xml.getValue(resource)
            val matches = countRows(document, rows)
            checkTotals(document, Release.xmlElementTotals(resource))
            val discriminator = Release.CLICK_PATHS.firstOrNull { it.resource == resource }?.discriminator
            if (discriminator == null) {
                checkFamilies(document, rows)
            } else {
                checkFamilies(document, rows, Release.CLICK_PATH_ATTRIBUTES, emptyList(), discriminator)
            }
            matches
        }

    // Values, in the same order.
    val manifestElements = checkValues(manifestMatches)
    serviceFilters(manifest)
    checkGuards(manifest, before = true)
    checkTableValues(values, Release.PACKAGE_NAME)
    val xmlElements = xmlMatches.flatMap { checkValues(it).toList() }.toMap()

    val documents = listOf(manifest) + xml.values
    val before = documents.associateWith { it.attributeRows() }
    val changed = (manifestElements + xmlElements).filterKeys { it.changes }
    changed.forEach { (row, element) -> element.setAttribute(row.attribute, row.target) }
    val packageId = Namespace.packages.getValue(Release.PACKAGE_NAME)
    values.set(Release.PACKAGE_ID_VALUES, Release.PACKAGE_ID, packageId)

    // Only the explicit private preference gets this action. No manifest filter is added.
    val entry = xmlElements.entries.single { it.key.document == "preferences_accounts" && it.key.attribute == "android:targetPackage" }.value
    entry.setAttribute("android:action", SETTINGS_ADD_ACCOUNT)
    val client = addClientLogin(manifest)
    checkOnlyRowsChanged(before, changed, (client + Triple(entry, "android:action", SETTINGS_ADD_ACCOUNT)).toMutableSet(), 4)
    checkTable(values, packageId)
    checkGuards(manifest, before = false)
    checkResidualNames(manifest, xml)
}

/** AccountManager lets the client itself open the login screen, so a private component alone cannot serve it. */
private fun addClientLogin(manifest: Document): Set<Triple<Element, String, String>> {
    val name = "org.microg.gms.auth.login.LoginActivity"
    val application = manifest.documentElement.childElements("application").single()
    val login = application.childElements("activity").single { it.getAttribute(NAME) == name }
    val alias = manifest.createElement("activity-alias")
    val rows = listOf(NAME to CLIENT_LOGIN, "android:exported" to "true", "android:targetActivity" to name)
    rows.forEach { (attribute, value) -> alias.setAttribute(attribute, value) }
    application.insertBefore(alias, login.nextSibling)
    return rows.map { (attribute, value) -> Triple(alias, attribute, value) }.toSet()
}

/** Recheck the still-original filters in the isolated manifest. Never replace a stock action. */
internal fun addServiceAliases(manifest: Document) {
    checkGuards(manifest, before = false)
    val before = mapOf(manifest to manifest.attributeRows())
    val additions = mutableSetOf<Triple<Element, String, String>>()
    serviceFilters(manifest).forEach { (spec, filter) ->
        spec.aliases.values.forEach { alias ->
            val action = manifest.createElement("action")
            action.setAttribute(NAME, alias)
            filter.appendChild(action)
            additions.add(Triple(action, NAME, alias))
        }
    }
    val action = manifest.createElement("action")
    action.setAttribute(NAME, PUSH_REGISTER)
    pushFilter(manifest).appendChild(action)
    additions.add(Triple(action, NAME, PUSH_REGISTER))
    checkOnlyRowsChanged(before, emptyMap(), additions, 11)
}

private fun pushFilter(manifest: Document): Element {
    val service = manifest.elementsAt(componentPath("service")).singleOrNull { it.attributeOrNull(NAME) == "org.microg.gms.gcm.PushRegisterService" }
    val filter = service?.childElements()?.singleOrNull()
    val names = filter?.childElements("action")?.map { it.attributeOrNull(NAME) }
    val stock = listOf("com.google.android.c2dm.intent.REGISTER", "com.google.android.c2dm.intent.UNREGISTER")
    if (filter?.tagName != "intent-filter" || names != stock || service.hasAttribute("android:permission")) throw failure(STAGE, "row-value", 1, 0)
    return filter
}

/**
 * The table rows: the kept first item of `array/signature_want_fake` and the string `string/package_id`, which
 * holds [packageId]. Each is declared by the default configuration alone. Counts first, then values, by
 * sorted key.
 */
private fun checkTable(
    table: TableValues,
    packageId: String,
) {
    countTable(table)
    checkTableValues(table, packageId)
}

/**
 * The table rows exist once each: `array/signature_want_fake` with its first item (map name 0x01000001),
 * then `string/package_id`, each declared by the values file of the default configuration alone.
 */
private fun countTable(table: TableValues) {
    checkDeclared(table, Release.SIGNATURE_WANT_FAKE_VALUES, Release.SIGNATURE_WANT_FAKE)
    val items = table.items(Release.SIGNATURE_WANT_FAKE_VALUES, Release.SIGNATURE_WANT_FAKE).orEmpty()
    if (items.isEmpty()) throw failure(STAGE, "row-count", 1, 0)
    checkDeclared(table, Release.PACKAGE_ID_VALUES, Release.PACKAGE_ID)
}

/** The resource [name] is declared by the values file [path] and by no other configuration. */
private fun checkDeclared(
    table: TableValues,
    path: String,
    name: String,
) {
    val declaring = table.declaring(path.substringAfterLast('/'), name)
    if (declaring.size != 1) throw failure(STAGE, "row-count", 1, declaring.size)
    if (declaring.single() != path) throw failure(STAGE, "row-count", 1, 0)
}

/**
 * The first item of `array/signature_want_fake` is still the stock package, and `string/package_id` holds
 * [packageId].
 */
private fun checkTableValues(
    table: TableValues,
    packageId: String,
) {
    val items = table.items(Release.SIGNATURE_WANT_FAKE_VALUES, Release.SIGNATURE_WANT_FAKE)
    if (items?.firstOrNull() != Release.SIGNATURE_WANT_FAKE_ITEM) throw failure(STAGE, "row-value", 1, 0)
    if (table.value(Release.PACKAGE_ID_VALUES, Release.PACKAGE_ID) != packageId) throw failure(STAGE, "row-value", 1, 0)
}

/** Selects the elements of each row and checks their number, in key order. */
private fun countRows(
    document: Document,
    rows: List<Row>,
): Map<Row, List<Element>> {
    val paths = document.allElements().associateWith { it.tagPath() }
    val matches =
        rows.associateWith { row ->
            paths.filter { (element, path) ->
                path == row.path &&
                    (row.owner == null || element.attributeOrNull(row.ownerAttribute) == row.owner) &&
                    (row.parent == null || element.component()?.attributeOrNull(NAME) == row.parent)
            }.keys.toList()
        }
    matches.forEach { (row, found) -> if (found.size != row.count) throw failure(STAGE, "row-count", row.count, found.size) }
    return matches
}

/**
 * Checks the value of each row, in key order.
 *
 * @return The element of each row that exists.
 */
private fun checkValues(matches: Map<Row, List<Element>>): Map<Row, Element> {
    matches.forEach { (row, found) ->
        if (found.any { it.attributeOrNull(row.attribute) != row.source }) throw failure(STAGE, "row-value", 1, 0)
    }
    return matches.filterKeys { it.count == 1 }.mapValues { it.value.single() }
}

/**
 * The observed keys are exactly the expected ones, each as often: by sorted key, the first key whose
 * multiplicity differs fails with its expected and observed count.
 */
private fun checkInventory(
    observed: List<String>,
    expected: List<String>,
) {
    checkCounts(observed.groupingBy { it }.eachCount(), expected.groupingBy { it }.eachCount())
}

/** Every key has its wanted count (0 if absent from [want]): by sorted key, the first difference fails. */
private fun checkCounts(
    have: Map<String, Int>,
    want: Map<String, Int>,
) {
    (have.keys + want.keys).sorted().forEach { key ->
        val count = have[key] ?: 0
        val wanted = want[key] ?: 0
        if (count != wanted) throw failure(STAGE, "row-count", wanted, count)
    }
}

/**
 * Every occurrence of an attribute of [attributes], and every `android:name` of an element of [nameTags], at
 * any path, is exactly one of [rows] (tag path, the element's own [ownerAttribute] and attribute), and every
 * row occurs.
 */
private fun checkFamilies(
    document: Document,
    rows: List<Row>,
    attributes: List<String> = Release.INVENTORIED_ATTRIBUTES,
    nameTags: List<String> = Release.INVENTORIED_NAME_TAGS,
    ownerAttribute: String = NAME,
) {
    val observed =
        document.allElements().flatMap { element ->
            val owner = element.attributeOrNull(ownerAttribute).orEmpty()
            val present = attributes.filter { element.attributeOrNull(it) != null }
            val name = if (element.tagName in nameTags) listOf(NAME) else emptyList()
            (present + name).map { "${element.tagPath()}|$owner|$it" }
        }
    val expected =
        rows.filter { it.count == 1 && (it.attribute in attributes || it.attribute == NAME && it.element in nameTags) }
            .map { "${it.path}|${it.owner.orEmpty()}|${it.attribute}" }
    checkInventory(observed, expected)
}

/** Every guard attribute of the manifest, on any element: tag path, element name and attribute. */
private fun guardKeys(manifest: Document) = manifest.allElements().flatMap { element ->
    GUARD_ATTRIBUTES.filter { element.attributeOrNull(it) != null }.map { "${element.tagPath()}|${element.attributeOrNull(NAME)}|$it" }
}

/** The key of a frozen guard: the tag path of its component, the component and the attribute. */
private fun Guard.key() = "${componentPath(tag)}|$component|$attribute"

/**
 * Every account or sync adapter registration, at any path: tag path, component, metadata name and resource.
 */
private fun registrationKeys(manifest: Document) = manifest.allElements()
    .filter { it.tagName == "meta-data" && it.attributeOrNull(NAME) in Release.REGISTRATION_METADATA }
    .map { "${it.tagPath()}|${it.component()?.attributeOrNull(NAME)}|${it.attributeOrNull(NAME)}|${it.attributeOrNull("android:resource")}" }

/** The number of elements at every tag path of [document] is exactly [totals], by sorted path. */
private fun checkTotals(
    document: Document,
    totals: Map<String, Int>,
) = checkCounts(document.pathTotals(), totals)

/**
 * Before isolation, every owned guard, request and group reference names a declaration of the input.
 * After it, every one names a renamed declaration. Platform guards and requests never name a declaration.
 */
private fun checkGuards(
    manifest: Document,
    before: Boolean,
) {
    val permissions = manifest.elementsAt("manifest/permission").mapNotNull { it.attributeOrNull(NAME) }.toSet()
    val groups = manifest.elementsAt("manifest/permission-group").mapNotNull { it.attributeOrNull(NAME) }.toSet()
    fun owned(source: String) = if (before) source else Namespace.permissions.getValue(source)

    val ownedResolve =
        Release.OWNED_GUARDS.map { owned(it.permission) in permissions } +
            Release.OWNED_REQUESTS.map { owned(it) in permissions } +
            Release.OWNED_GROUP_REFERENCES.values.map { (if (before) it else Namespace.groups.getValue(it)) in groups }
    val platformStayExternal =
        Release.EXTERNAL_GUARDS.map { it.permission !in permissions } +
            Release.EXTERNAL_REQUESTS.map { it !in permissions } +
            Release.PLATFORM_GROUP_REFERENCES.values.map { it !in groups }
    if (!(ownedResolve + platformStayExternal).all { it }) throw failure(STAGE, "resolution", 1, 0)

    if (!before) {
        val settingsAuthority = Namespace.authorities.getValue("${Release.PACKAGE_NAME}.microg.settings")
        val authorities = manifest.elementsAt(componentPath("provider")).map { it.attributeOrNull("android:authorities") }
        if (manifest.documentElement.attributeOrNull("package") != Namespace.PACKAGE ||
            settingsAuthority != "${Namespace.PACKAGE}.microg.settings" ||
            settingsAuthority !in authorities
        ) {
            throw failure(STAGE, "resolution", 1, 0)
        }
    }
}

/** Validate the whole bundle before any write, including collisions outside the selected services. */
private fun serviceFilters(manifest: Document): Map<ServiceFilter, Element> {
    val services = manifest.elementsAt(componentPath("service"))
    val actions = manifest.allElements().filter { it.tagName == "action" }.mapNotNull { it.attributeOrNull(NAME) }
    if (actions.any { it.startsWith("app.revanced.") }) throw failure(STAGE, "row-value", 1, 0)
    return SERVICE_FILTERS.associateWith { spec ->
        val service = services.singleOrNull { it.attributeOrNull(NAME) == spec.owner }
        val filter = service?.childElements()?.singleOrNull()
        val attributes = if (spec.exported == null) 1 else 2
        if (service == null ||
            service.attributes.length != attributes ||
            service.attributeOrNull("android:exported") != spec.exported ||
            filter?.tagName != "intent-filter" ||
            filter.hasAttributes()
        ) {
            throw failure(STAGE, "row-value", 1, 0)
        }
        val stock =
            filter.childElements().map {
                if (it.tagName != "action" || it.attributes.length != 1) throw failure(STAGE, "row-value", 1, 0)
                it.attributeOrNull(NAME) ?: throw failure(STAGE, "row-value", 1, 0)
            }
        // Pin all 136 literal names in order, not just the selected subset of the shared filter.
        if (spec.owner == DUMMY) {
            val digest = sha256(stock.joinToString("\n").toByteArray())
            if (stock.size != 136 || digest != "b37d518bb28eab170d9dbcd973d794d4dd3a59cb400b3b9c1aad816edec95218") {
                throw failure(STAGE, "row-value", 1, 0)
            }
        } else if (stock != spec.aliases.keys.toList()) {
            throw failure(STAGE, "row-value", 1, 0)
        }
        spec.aliases.keys.forEach { original ->
            if (original !in stock || actions.count { it == original } != 1) throw failure(STAGE, "row-value", 1, 0)
        }
        filter
    }
}

/** Only the mapped rows and the exact Settings and service additions may differ. */
private fun checkOnlyRowsChanged(
    before: Map<Document, List<Triple<Element, String, String>>>,
    changed: Map<Row, Element>,
    additions: MutableSet<Triple<Element, String, String>>,
    expected: Int,
) {
    val targets = changed.entries.associate { (row, element) -> (element to row.attribute) to row.target }
    var changes = 0
    if (additions.size != expected) throw failure(STAGE, "row-count", expected, additions.size)
    before.forEach { (document, rows) ->
        val after = document.attributeRows().filterNot { additions.remove(it) }
        if (after.size != rows.size) throw failure(STAGE, "row-count", rows.size, after.size)
        rows.zip(after).forEach { (old, new) ->
            val target = targets[old.first to old.second]
            if (new.first !== old.first || new.second != old.second) throw failure(STAGE, "row-value", 1, 0)
            if (new.third != (target ?: old.third)) throw failure(STAGE, "row-value", 1, 0)
            if (target != null) changes++
        }
    }
    if (additions.isNotEmpty()) throw failure(STAGE, "row-count", expected, expected - additions.size)
    if (changes != targets.size) throw failure(STAGE, "row-count", targets.size, changes)
}

/**
 * Only the inventoried names of the release remain, row by row: category, owning component and value, as
 * often as frozen. None remain in the registration resources; in a click-path resource only the
 * discriminators of its intents remain.
 */
private fun checkResidualNames(
    manifest: Document,
    xml: Map<String, Document>,
) {
    fun residual(document: Document) = document.attributeRows()
        .filter { (_, _, value) -> OWNED_PREFIXES.any { value.contains(it) } }
        .map { (element, attribute, value) ->
            "${element.tagName}@$attribute|${element.component()?.attributeOrNull(NAME).orEmpty()}|$value"
        }

    checkInventory(residual(manifest), Release.RESIDUAL_ROWS.map { "${it.category}|${it.owner}|${it.value}" })
    xml.forEach { (resource, document) ->
        val expected =
            Release.CLICK_PATHS.filter { it.resource == resource }.map {
                "${it.path.substringAfterLast('/')}@${it.discriminator}||${it.value}"
            }
        checkInventory(residual(document), expected)
    }
}

private fun tablePaths(resource: String) = if (hasResourceId(ResourceType.XML, resource)) listDecodableFiles("res/xml*/$resource.xml") else emptyList()

/** Check the entire transformation on read-only copies before checking code or writing either stage. */
internal val validateResources =
    patch {
        dependsOn(validateInput)
        execute {
            isolate(readDocument(MANIFEST), ::tablePaths, ::readDocument, ::readDocument, TableValuesCopy(PatchedTable))
        }
    }

/** Apply isolation only after both resource and code validation have passed. */
internal fun writeResources() {
    val opened = mutableListOf<Closeable>()
    try {
        val manifest = document(MANIFEST).also(opened::add)
        isolate(manifest, ::tablePaths, { path -> document(path).also(opened::add) }, ::readDocument, PatchedTable)
    } finally {
        opened.asReversed().forEach(Closeable::close)
    }
}

/** The string and array resources of the APK being patched, through the values files of its resource table. */
internal object PatchedTable : TableValues {
    override fun declaring(
        file: String,
        name: String,
    ) = listDecodableFiles("res/values*/$file").filter { path -> resourceXml(path).use { it.resourceOrNull(name) != null } }

    override fun value(
        path: String,
        name: String,
    ) = resourceXml(path).use { it.resourceOrNull(name)?.text }

    override fun items(
        path: String,
        name: String,
    ) = resourceXml(path).use { xml -> xml.resourceOrNull(name)?.children?.map { if (it.tag == "item") it.text else null } }

    override fun set(
        path: String,
        name: String,
        value: String,
    ) = resourceXml(path).use { it.resource(name).text = value }
}
