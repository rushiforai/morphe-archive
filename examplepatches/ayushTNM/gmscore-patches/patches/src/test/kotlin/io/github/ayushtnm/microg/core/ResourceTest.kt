package io.github.ayushtnm.microg.core

import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.patch
import io.github.ayushtnm.microg.dex.CodeSites
import io.github.ayushtnm.microg.dex.fingerprint
import io.github.ayushtnm.microg.dex.isolateCode
import io.github.ayushtnm.microg.dex.memberKey
import io.github.ayushtnm.microg.entry.companion
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.w3c.dom.Document
import org.w3c.dom.Element

class ResourceTest {
    /**
     * The decoded manifest, registration and click-path XML resources, the values files that declare
     * `string/package_id` with its default value, and those that declare `array/signature_want_fake` with
     * its default items.
     */
    private data class Resources(
        val manifest: Document,
        val xml: Map<String, Document>,
        val packageIdFiles: List<String>,
        val packageId: String?,
        val fakeFiles: List<String>,
        val fakeItems: List<String?>?,
    )

    /** The resources of the standard input, read once. */
    private object Original {
        val documents: Resources by lazy { StandardInput.inPatch { read() } }
    }

    /** The same resources after the companion stage, read once. */
    private object Isolated {
        val documents: Resources by lazy {
            var isolated: Resources? = null
            val results =
                StandardInput.run(
                    patch {
                        dependsOn(companion)
                        execute { isolated = read() }
                    },
                )
            results.forEach { assertNull(it.exception) }
            isolated!!
        }
    }

    /** `string/package_id` and `array/signature_want_fake` as the values files hold them, kept in memory. */
    private class Table(
        var files: List<String>,
        var value: String?,
        var fakeFiles: List<String>,
        var fakeItems: List<String?>?,
    ) : TableValues {
        /** Runs after each write, to change what a write may have touched. */
        var afterSet: Table.() -> Unit = {}

        override fun declaring(
            file: String,
            name: String,
        ) = when (name) {
            Release.PACKAGE_ID -> files
            Release.SIGNATURE_WANT_FAKE -> fakeFiles
            else -> emptyList()
        }.filter { it.endsWith("/$file") }

        override fun value(
            path: String,
            name: String,
        ) = if (name == Release.PACKAGE_ID && path in files) value else null

        override fun items(
            path: String,
            name: String,
        ) = if (name == Release.SIGNATURE_WANT_FAKE && path in fakeFiles) fakeItems else null

        override fun set(
            path: String,
            name: String,
            value: String,
        ) {
            assertEquals(Release.PACKAGE_ID_VALUES to Release.PACKAGE_ID, path to name)
            this.value = value
            afterSet()
        }
    }

    private val manifest = Original.documents.manifest.copy()
    private val xml = Original.documents.xml.mapValues { it.value.copy() }
    private val strings =
        Original.documents.let { Table(it.packageIdFiles, it.packageId, it.fakeFiles, it.fakeItems) }

    @Test
    fun `isolation changes Settings but preserves every stock action and the broker`() {
        val results =
            StandardInput.run(
                patch {
                    dependsOn(isolateCode)
                    execute {
                        val base = read()
                        assertEquals("app.revanced.android.gms", base.packageId)
                        assertEquals(SETTINGS_ADD_ACCOUNT, base.xml.getValue(ACCOUNTS).intent(LOGIN).getAttribute("android:action"))
                        assertEquals(
                            manifest.elementsNamed("action").map { it.getAttribute("android:name") },
                            base.manifest.elementsNamed("action").map { it.getAttribute("android:name") },
                        )
                        val broker = classDefBy(CodeSites.BROKER)
                        val method = broker.methods.single { memberKey(it) == CodeSites.GET_SERVICE }
                        assertEquals(CodeSites.GET_SERVICE_HASH, fingerprint(method))
                    }
                },
            )
        assertNull(results.single().exception)
    }

    @Test
    fun `the expected values change`() {
        val (isolated, isolatedXml) = Isolated.documents
        assertEquals("app.revanced.android.gms", isolated.documentElement.getAttribute("package"))
        assertEquals(
            listOf(
                "app.revanced.android.gsf.gservices",
                "app.revanced.settings",
                "app.revanced.android.gsf.subscribedfeeds",
                "app.revanced.android.gms.fileprovider",
                "app.revanced.android.gms.auth.accounts",
                "app.revanced.android.gms.chimera",
                "app.revanced.android.gms.fonts",
                "app.revanced.android.gms.phenotype",
                "app.revanced.android.gms.microg.location.export",
                "app.revanced.android.gms.microg.profile",
                "app.revanced.android.gms.microg.exposure.export",
                "app.revanced.android.gms.microg.settings",
                "app.revanced.android.gms.androidx-startup",
            ),
            isolated.elementsNamed("provider").map { it.getAttribute("android:authorities") },
        )
        assertEquals(listOf("app.revanced.android.gms"), isolated.elementsNamed("library").map { it.getAttribute("android:name") })
        assertEquals("app.revanced.unstable", isolated.component("service", Release.DROIDGUARD_SERVICE).getAttribute("android:process"))
        assertEquals(
            listOf("app.revanced.android.googleapps.permission.GOOGLE_AUTH"),
            isolated.elementsNamed("permission-tree").map { it.getAttribute("android:name") },
        )
        assertEquals(
            listOf("app.revanced.android.gms.permission.CAR_INFORMATION"),
            isolated.elementsNamed("permission-group").map { it.getAttribute("android:name") },
        )
        val permissions = isolated.elementsNamed("permission").map { it.getAttribute("android:name") }
        assertEquals(25, permissions.size)
        assertTrue(permissions.all { it.startsWith("app.revanced.") })
        assertTrue("app.revanced.gms.PROVISION" in permissions)
        assertTrue("app.revanced.android.gms.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION" in permissions)
        assertEquals(
            List(3) { "app.revanced.android.gms.permission.CAR_INFORMATION" },
            isolated.elementsNamed("permission").map { it.getAttribute("android:permissionGroup") }.filter { it.startsWith("app.") },
        )

        val requests = isolated.elementsNamed("uses-permission").map { it.getAttribute("android:name") }
        assertEquals(since19(65, 67), requests.size)
        assertEquals(since19(10, 11), requests.count { it.startsWith("app.revanced.") })
        assertEquals(since19(55, 56), requests.count { it.startsWith("android.permission.") })
        assertTrue(requests.all { it in permissions || it.startsWith("android.permission.") })

        assertEquals("app.revanced.gms.PROVISION", isolated.component("service", "org.microg.gms.provision.ProvisionService").getAttribute("android:permission"))
        assertEquals(
            "app.revanced.android.gms.nearby.exposurenotification.EXPOSURE_CALLBACK",
            isolated.component("service", "com.google.android.gms.nearby.exposurenotification.WakeUpService").getAttribute("android:permission"),
        )
        val settings = isolated.component("provider", "org.microg.gms.settings.SettingsProvider")
        assertEquals("app.revanced.android.gms.permission.READ_SETTINGS", settings.getAttribute("android:readPermission"))
        assertEquals("app.revanced.android.gms.permission.WRITE_SETTINGS", settings.getAttribute("android:writePermission"))

        assertEquals("app.revanced", isolatedXml.getValue("res/xml/authenticator.xml").documentElement.getAttribute("android:accountType"))
        assertEquals("app.revanced.work", isolatedXml.getValue("res/xml/auth_work_authenticator.xml").documentElement.getAttribute("android:accountType"))
        val syncAdapter = isolatedXml.getValue("res/xml/contact_syncadapter.xml").documentElement
        assertEquals("app.revanced", syncAdapter.getAttribute("android:accountType"))
        assertEquals("com.android.contacts", syncAdapter.getAttribute("android:contentAuthority"))
    }

    @Test
    fun `only Settings, the client login and eleven service actions are added alongside the edits and package_id`() {
        val (isolated, isolatedXml) = Isolated.documents
        val (original, originalXml) = Original.documents
        val addedActions =
            listOf(
                Triple(COMMON, STOCK_START, MAPPED_START),
                Triple(CAST, "com.google.android.gms.cast.service.BIND_CAST_DEVICE_CONTROLLER_SERVICE", MAPPED_CAST),
                Triple(OSS, "com.google.android.gms.oss.licenses.service.START", MAPPED_OSS),
            ).map { (owner, stock, mapped) ->
                val service = isolated.component("service", owner)
                assertEquals(if (owner == OSS) 2 else 1, service.attributes.length)
                assertEquals(if (owner == OSS) "true" else null, service.attributeOrNull("android:exported"))
                val filter = service.childElements().single()
                assertEquals("intent-filter", filter.tagName)
                assertEquals(0, filter.attributes.length)
                val actions = filter.childElements()
                assertEquals(listOf("action", "action"), actions.map { it.tagName })
                assertEquals(listOf(stock, mapped), actions.map { it.getAttribute("android:name") })
                Triple(actions.last(), "android:name", mapped)
            }
        val dummy = isolated.component("service", DUMMY)
        assertEquals(1, dummy.attributes.length)
        val filter = dummy.childElements().single()
        assertEquals("intent-filter", filter.tagName)
        assertEquals(0, filter.attributes.length)
        val stock = original.component("service", DUMMY).childElements().single().childElements().map { it.getAttribute("android:name") }
        assertEquals(136, stock.size)
        val aliases =
            listOf(
                "app.revanced.android.gms.cast.firstparty.START",
                "app.revanced.android.gms.cast_mirroring.service.START",
                "app.revanced.android.gms.cast.remote_display.service.START",
                "app.revanced.android.gms.common.download.START",
                "app.revanced.android.gms.fonts.service.START",
                "app.revanced.android.gms.instantapps.START",
                "app.revanced.android.mdd.service.START",
            )
        val actions = filter.childElements()
        assertEquals(stock + aliases, actions.map { it.getAttribute("android:name") })
        assertTrue(actions.all { it.tagName == "action" && it.attributes.length == 1 })
        val dummyActions = actions.takeLast(aliases.size).zip(aliases).map { (element, alias) -> Triple(element, "android:name", alias) }
        val settingsAction = Triple(isolatedXml.getValue(ACCOUNTS).intent(LOGIN), "android:action", "app.revanced.android.gms.settings.ADD_ACCOUNT")
        val register = isolated.component("service", "org.microg.gms.gcm.PushRegisterService").childElements().single().childElements().last()
        val pushAction = Triple(register, "android:name", "app.revanced.android.c2dm.intent.REGISTER")
        val client = isolated.component("activity-alias", "org.microg.gms.auth.login.ClientLoginActivity")
        val clientLogin = isolated.attributeRows().filter { it.first === client }
        assertEquals(3, clientLogin.size)
        val pairs = listOf(original to isolated) + XML_PATHS.map { originalXml.getValue(it) to isolatedXml.getValue(it) }
        var changed = 0
        pairs.forEach { (before, after) ->
            val old = before.attributeRows()
            val new = after.attributeRows() - addedActions - dummyActions - settingsAction - pushAction - clientLogin
            assertEquals(old.size, new.size)
            old.zip(new).forEach { (o, n) ->
                assertEquals(o.first.tagName, n.first.tagName)
                assertEquals(o.second, n.second)
                if (o.third != n.third) changed++
            }
        }
        assertEquals(since19(65, 66), changed)
        assertEquals(ResourceRows.manifest.count { it.changes } + ResourceRows.xml.count { it.changes }, changed)
        assertEquals(listOf("res/values/strings.xml") to "com.google.android.gms", Original.documents.packageIdFiles to Original.documents.packageId)
        assertEquals(listOf("res/values/strings.xml") to "app.revanced.android.gms", Isolated.documents.packageIdFiles to Isolated.documents.packageId)
        assertEquals(listOf("res/values/arrays.xml") to "com.google.android.gms", Original.documents.fakeFiles to Original.documents.fakeItems?.first())
        assertEquals(27, Original.documents.fakeItems?.size)
        assertEquals(Original.documents.fakeFiles to Original.documents.fakeItems, Isolated.documents.fakeFiles to Isolated.documents.fakeItems)
    }

    @Test
    fun `external contracts, defaults and the launcher are kept`() {
        val (isolated, _) = Isolated.documents
        val feeds = isolated.component("provider", "org.microg.gms.feeds.SubscribedFeedsProvider")
        assertEquals("android.permission.SUBSCRIBED_FEEDS_READ", feeds.getAttribute("android:readPermission"))
        assertEquals("android.permission.SUBSCRIBED_FEEDS_WRITE", feeds.getAttribute("android:writePermission"))
        listOf("PasswordAndPasskeyService", "RemoteService", "GoogleIdService").forEach {
            assertEquals(
                "android.permission.BIND_CREDENTIAL_PROVIDER_SERVICE",
                isolated.component("service", "com.google.android.gms.auth.api.credentials.credman.service.$it").getAttribute("android:permission"),
            )
        }
        assertEquals(
            "android.permission.BIND_JOB_SERVICE",
            isolated.component("service", "androidx.work.impl.background.systemjob.SystemJobService").getAttribute("android:permission"),
        )
        listOf("androidx.work.impl.diagnostics.DiagnosticsReceiver", "androidx.profileinstaller.ProfileInstallReceiver").forEach {
            assertEquals("android.permission.DUMP", isolated.component("receiver", it).getAttribute("android:permission"))
        }
        val groups = isolated.elementsNamed("permission").map { it.getAttribute("android:permissionGroup") }
        assertEquals(2, groups.count { it == "android.permission-group.NETWORK" })
        assertEquals(1, groups.count { it == "android.permission-group.MESSAGES" })
        assertEquals(1, groups.count { it == "android.permission-group.LOCATION" })

        val launcher = isolated.component("activity-alias", "org.microg.gms.ui.SettingsActivity")
        assertEquals("org.microg.gms.ui.MainSettingsActivity", launcher.getAttribute("android:targetActivity"))
        assertEquals("false", isolated.component("activity", "org.microg.gms.auth.AskPackageOverrideActivity").getAttribute("android:exported"))
        assertEquals(11, isolated.allElements().count { it.getAttribute("android:taskAffinity") == "org.microg.gms.settings" })
        assertEquals("true", isolated.application().getAttribute("android:allowBackup"))
        assertEquals("19", isolated.usesSdk().getAttribute("android:minSdkVersion"))
        assertEquals("29", isolated.usesSdk().getAttribute("android:targetSdkVersion"))
        assertTrue(isolated.elementsNamed("meta-data").none { it.getAttribute("android:name") == "org.microg.gms.settings:source-package" })
    }

    @Test
    fun `login stays private behind Settings and one bare client alias`() {
        val (isolated, resources) = Isolated.documents
        val login = "org.microg.gms.auth.login.LoginActivity"
        val intent = resources.getValue("res/xml/preferences_accounts.xml").elementsNamed("intent").single()
        assertEquals("app.revanced.android.gms", intent.getAttribute("android:targetPackage"))
        assertEquals(login, intent.getAttribute("android:targetClass"))
        assertEquals("app.revanced.android.gms.settings.ADD_ACCOUNT", intent.getAttribute("android:action"))
        assertEquals("false", isolated.component("activity", login).getAttribute("android:exported"))
        val alias = isolated.elementsNamed("activity-alias").single { it.getAttribute("android:targetActivity") == login }
        assertEquals("org.microg.gms.auth.login.ClientLoginActivity", alias.getAttribute("android:name"))
        assertEquals("true", alias.getAttribute("android:exported"))
        assertEquals(3, alias.attributes.length)
        assertTrue(alias.childElements().isEmpty())
    }

    @Test
    fun `a different Common export state fails before edits`() = assertResources("row-value", 1, 0) {
        component("service", COMMON).setAttribute("android:exported", "false")
    }

    @Test
    fun `a missing stock Common action fails before edits`() = assertResources("row-value", 1, 0) {
        component("service", COMMON).childElements().single().childElements().single().setAttribute("android:name", MAPPED_START)
    }

    @Test
    fun `a Common mapping already on another service fails before edits`() = assertResources("row-value", 1, 0) {
        elementsAt("manifest/application/service/intent-filter/action").first { it.getAttribute("android:name") != STOCK_START }
            .setAttribute("android:name", MAPPED_START)
    }

    @Test
    fun `swapping the stock Cast and OSS filters fails before edits`() = assertResources("row-value", 1, 0) {
        val cast = component("service", CAST).childElements().single()
        val oss = component("service", OSS).childElements().single()
        val action = cast.childElements().single()
        cast.appendChild(oss.childElements().single())
        oss.appendChild(action)
    }

    @Test
    fun `an OSS service relying on implicit export fails before edits`() = assertResources("row-value", 1, 0) {
        component("service", OSS).removeAttribute("android:exported")
    }

    @Test
    fun `a disabled Cast service fails before edits`() = assertResources("row-value", 1, 0) {
        component("service", CAST).setAttribute("android:enabled", "false")
    }

    @Test
    fun `an extra Cast filter attribute fails before edits`() = assertResources("row-value", 1, 0) {
        component("service", CAST).childElements().single().setAttribute("android:priority", "1")
    }

    @Test
    fun `an existing OSS alias on an activity fails before edits`() = assertResources("row-value", 1, 0) {
        elementsAt("manifest/application/activity/intent-filter/action").first().setAttribute("android:name", MAPPED_OSS)
    }

    @Test
    fun `an additional stock Cast action fails before edits`() = assertResources("row-value", 1, 0) {
        val cast = component("service", CAST).childElements().single().childElements().single()
        elementsAt("manifest/application/receiver/intent-filter/action").first().setAttribute("android:name", cast.getAttribute("android:name"))
    }

    @Test
    fun `an explicit DummyService export fails before edits`() = assertResources("row-value", 1, 0) {
        component("service", DUMMY).setAttribute("android:exported", "true")
    }

    @Test
    fun `moving an unselected literal within the shared filter fails before edits`() = assertResources("row-value", 1, 0) {
        val filter = component("service", DUMMY).childElements().single()
        filter.appendChild(filter.childElements().first())
    }

    @Test
    fun `a duplicate dummy original on a receiver fails before edits`() = assertResources("row-value", 1, 0) {
        elementsAt("manifest/application/receiver/intent-filter/action").first().setAttribute("android:name", "com.google.android.mdd.service.START")
    }

    @Test
    fun `an extra attribute on a dummy action fails before edits`() = assertResources("row-value", 1, 0) {
        component("service", DUMMY).childElements().single().childElements().last().setAttribute("android:enabled", "false")
    }

    @Test
    fun `unexpected login export state fails before edits`() = assertResources("row-value", 1, 0) {
        component("activity", "org.microg.gms.auth.login.LoginActivity").setAttribute("android:exported", "false")
    }

    @Test
    fun `a missing owned request fails before anything changes`() = assertResources("row-count", 1, 0) {
        remove(request(DYNAMIC_RECEIVER))
    }

    @Test
    fun `a duplicate owned request fails`() = assertResources("row-count", 1, 2) {
        val request = request(DYNAMIC_RECEIVER)
        request.parentNode.insertBefore(request.cloneNode(true), request)
    }

    @Test
    fun `a duplicate permission declaration fails`() = assertResources("row-count", 1, 2) {
        val permission = elementsNamed("permission").single { it.getAttribute("android:name") == "org.microg.gms.PROVISION" }
        permission.parentNode.insertBefore(permission.cloneNode(true), permission)
    }

    @Test
    fun `an extra platform request fails on the request total`() = assertResources("row-count", Release.REQUEST_COUNT, Release.REQUEST_COUNT + 1) {
        val request = request("android.permission.INTERNET").cloneNode(true) as Element
        request.setAttribute("android:name", "android.permission.READ_SMS")
        documentElement.insertBefore(request, request("android.permission.INTERNET"))
    }

    @Test
    fun `a missing platform request fails`() = assertResources("row-count", 1, 0) {
        remove(request("android.permission.DUMP"))
    }

    @Test
    fun `a changed authority fails`() = assertResources("row-value", 1, 0) {
        component("provider", "org.microg.gms.settings.SettingsProvider").setAttribute("android:authorities", "test.invalid.settings")
    }

    @Test
    fun `a platform guard changed to an owned permission fails`() = assertResources("row-value", 1, 0) {
        component("provider", "org.microg.gms.feeds.SubscribedFeedsProvider")
            .setAttribute("android:readPermission", "com.google.android.gms.permission.READ_SETTINGS")
    }

    @Test
    fun `a missing account registration fails`() = assertResources("row-count", 1, 0) {
        remove(
            component("service", "org.microg.gms.auth.WorkAccountAuthenticatorService").childElements("meta-data").single {
                it.getAttribute("android:name") == "android.accounts.AccountAuthenticator"
            },
        )
    }

    @Test
    fun `a source package metadata key fails`() = assertResources("row-count", 0, 1) {
        val metadata = createElement("meta-data")
        metadata.setAttribute("android:name", "org.microg.gms.settings:source-package")
        metadata.setAttribute("android:value", "com.google.android.gms")
        application().appendChild(metadata)
    }

    @Test
    fun `an unexpected remaining name fails the residual inventory`() = assertResources("row-count", 0, 1, checkedBeforeChanges = false) {
        component("service", "org.microg.gms.gcm.McsService").setAttribute("android:label", "com.google.android.gms.persistent")
    }

    @Test
    fun `a changed private process fails before any change`() = assertResources("row-value", 1, 0) {
        component("service", "org.microg.gms.gcm.McsService").setAttribute("android:process", "com.google.android.gms.persistent")
    }

    // The inventoried attribute families: an extra or a missing occurrence fails before any change.

    @Test
    fun `an extra platform group reference fails the group inventory`() = assertResources("row-count", 0, 1) {
        elementsNamed("permission").single { it.getAttribute("android:name") == "org.microg.gms.PROVISION" }
            .setAttribute("android:permissionGroup", "android.permission-group.NETWORK")
    }

    @Test
    fun `a missing platform group reference fails the group inventory`() = assertResources("row-count", 1, 0) {
        elementsNamed("permission").single { it.getAttribute("android:name") == "com.google.android.gms.permission.CAR_SPEED" }
            .removeAttribute("android:permissionGroup")
    }

    @Test
    fun `an extra private process fails the process inventory`() = assertResources("row-count", 0, 1) {
        component("service", "org.microg.gms.provision.ProvisionService").setAttribute("android:process", ":ui")
    }

    @Test
    fun `a missing private process fails the process inventory`() = assertResources("row-count", 1, 0) {
        component("service", "org.microg.gms.gcm.McsService").removeAttribute("android:process")
    }

    @Test
    fun `an extra task affinity fails the affinity inventory`() = assertResources("row-count", 0, 1) {
        component("activity", Release.PACKAGE_OVERRIDE_ACTIVITY).setAttribute("android:taskAffinity", "")
    }

    @Test
    fun `an authority on a non-provider fails the authority inventory`() = assertResources("row-count", 0, 1) {
        component("service", "org.microg.gms.gcm.McsService").setAttribute("android:authorities", "com.google.android.gms.extra")
    }

    @Test
    fun `an owned request in uses-permission-sdk-23 fails the request inventory`() = assertResources("row-count", 0, 1) {
        val request = createElement("uses-permission-sdk-23")
        request.setAttribute("android:name", "com.google.android.c2dm.permission.RECEIVE")
        documentElement.appendChild(request)
    }

    @Test
    fun `an extra platform request in uses-permission-sdk-m fails`() = assertResources("row-count", 0, 1) {
        val request = createElement("uses-permission-sdk-m")
        request.setAttribute("android:name", "android.permission.READ_SMS")
        documentElement.insertBefore(request, application())
    }

    @Test
    fun `an owned request in uses-permission-sdk-m fails`() = assertResources("row-count", 0, 1) {
        val request = createElement("uses-permission-sdk-m")
        request.setAttribute("android:name", "com.google.android.c2dm.permission.RECEIVE")
        documentElement.insertBefore(request, application())
    }

    @Test
    fun `an unnamed request fails the request inventory`() = assertResources("row-count", 0, 1) {
        documentElement.appendChild(createElement("uses-permission-sdk-23"))
    }

    @Test
    fun `an extra account type in a registration resource fails its inventory`() {
        val document = xml.getValue("res/xml/authenticator.xml")
        document.documentElement.appendChild(document.createElement("extra").also { it.setAttribute("android:accountType", "com.google") })
        assertResources("row-count", 0, 1) {}
    }

    @Test
    fun `a missing account type in a registration resource fails its inventory`() {
        xml.getValue("res/xml/contact_syncadapter.xml").documentElement.removeAttribute("android:accountType")
        assertResources("row-count", 1, 0) {}
    }

    @Test
    fun `an extra platform guard on another component fails the guard inventory`() = assertResources("row-count", 0, 1) {
        component("service", "org.microg.gms.gcm.McsService").setAttribute("android:permission", "android.permission.DUMP")
    }

    @Test
    fun `a guard moved to another attribute fails the guard inventory`() = assertResources("row-count", 0, 1) {
        val provider = component("provider", "org.microg.gms.feeds.SubscribedFeedsProvider")
        provider.removeAttribute("android:writePermission")
        provider.setAttribute("android:permission", "android.permission.SUBSCRIBED_FEEDS_WRITE")
    }

    @Test
    fun `an extra account registration on another service fails the registration inventory`() = assertResources("row-count", 0, 1) {
        val metadata = createElement("meta-data")
        metadata.setAttribute("android:name", "android.accounts.AccountAuthenticator")
        metadata.setAttribute("android:resource", "@xml/authenticator")
        component("service", "org.microg.gms.gcm.McsService").appendChild(metadata)
    }

    @Test
    fun `a substituted remaining name fails the residual rows even with equal totals`() = assertResources("row-count", 1, 0, checkedBeforeChanges = false) {
        val action = elementsNamed("action").single { it.getAttribute("android:name") == "com.google.android.gms.location.places.ui.PICK_PLACE" }
        action.setAttribute("android:name", "com.google.test.unexpected")
    }

    @Test
    fun `a remaining name moved to another component fails the residual rows`() = assertResources("row-count", 1, 0, checkedBeforeChanges = false) {
        val action = elementsNamed("action").single { it.getAttribute("android:name") == "com.google.android.gms.location.places.ui.PICK_PLACE" }
        val component = action.component()!!
        val other = component("activity", "org.microg.gms.ui.UnpackingRedirectActivity")
        other.childElements("intent-filter").first().appendChild(action.parentNode.removeChild(action))
        assertTrue(component !== other)
    }

    // Scope: an element at another tag path never satisfies a row, and the element totals are by tag path.

    @Test
    fun `an owned request moved under the application fails before anything changes`() = assertResources("row-count", 1, 0) {
        application().appendChild(remove(request(DYNAMIC_RECEIVER)))
    }

    @Test
    fun `a registration moved from its service to the application fails`() = assertResources("row-count", 1, 0) {
        val service = component("service", "org.microg.gms.auth.WorkAccountAuthenticatorService")
        application().appendChild(remove(service.childElements("meta-data").single { it.getAttribute("android:name") == "android.accounts.AccountAuthenticator" }))
    }

    @Test
    fun `a guard moved from its component onto the intent filter fails the guard inventory`() = assertResources("row-count", 0, 1) {
        val receiver = component("receiver", "androidx.work.impl.diagnostics.DiagnosticsReceiver")
        receiver.removeAttribute("android:permission")
        receiver.childElements("intent-filter").first().setAttribute("android:permission", "android.permission.DUMP")
    }

    @Test
    fun `an extra original package fails the element totals`() = assertResources("row-count", 0, 1) {
        val original = createElement("original-package")
        original.setAttribute("android:name", "com.google.android.gms")
        documentElement.insertBefore(original, application())
    }

    @Test
    fun `an account type on a child of a registration root fails the element totals`() {
        val document = xml.getValue("res/xml/authenticator.xml")
        val root = document.documentElement
        val child = document.createElement(root.tagName)
        child.setAttribute("android:accountType", root.getAttribute("android:accountType"))
        root.removeAttribute("android:accountType")
        root.appendChild(child)
        assertResources("row-count", 0, 1) {}
    }

    @Test
    fun `a registration missing from the resource table fails`() = assertResources("resolution", 1, 0, table = { if (it == "authenticator") emptyList() else listOf("res/xml/$it.xml") })

    @Test
    fun `a registration with two configurations fails`() = assertResources("resolution", 1, 2, table = { listOf("res/xml/$it.xml", "res/xml-v21/$it.xml") })

    @Test
    fun `a registration at another path fails`() = assertResources("resolution", 1, 0, table = { listOf("res/xml-v21/$it.xml") })

    @Test
    fun `a wrong account type fails`() {
        xml.getValue("res/xml/auth_work_authenticator.xml").documentElement.setAttribute("android:accountType", "com.google")
        assertResources("row-value", 1, 0) {}
    }

    // Settings click paths (ruling resources-4).

    @Test
    fun `the click paths open the app's own components and preferences_start and preferences_auth stay as they are`() {
        val (_, isolatedXml, _, packageId) = Isolated.documents
        assertEquals("app.revanced.android.gms", packageId)
        assertEquals("app.revanced.android.gms", isolatedXml.getValue(ACCOUNTS).intent(LOGIN).getAttribute("android:targetPackage"))
        listOf(START, AUTH).forEach { path ->
            val before = Original.documents.xml.getValue(path)
            val after = isolatedXml.getValue(path)
            assertEquals(before.attributeRows().map { it.first.tagPath() to it.second to it.third }, after.attributeRows().map { it.first.tagPath() to it.second to it.third })
        }
        val references = listOf(START, AUTH).flatMap { isolatedXml.getValue(it).allElements() }.map { it.getAttribute("android:targetPackage") }.filter { it.isNotEmpty() }
        assertEquals(List(5) { "@string/package_id" }, references)
    }

    @Test
    fun `a deleted preferences_accounts target package fails`() {
        xml.getValue(ACCOUNTS).intent(LOGIN).removeAttribute("android:targetPackage")
        assertResources("row-count", 1, 0) {}
    }

    @Test
    fun `an existing action on the Settings account intent fails before edits`() {
        xml.getValue(ACCOUNTS).intent(LOGIN).setAttribute("android:action", "android.intent.action.VIEW")
        assertResources("row-count", 0, 1) {}
    }

    @Test
    fun `a duplicated preferences_accounts intent fails`() {
        val intent = xml.getValue(ACCOUNTS).intent(LOGIN)
        intent.parentNode.insertBefore(intent.cloneNode(true), intent)
        assertResources("row-count", 1, 2) {}
    }

    @Test
    fun `a wrong preferences_accounts target package fails`() {
        xml.getValue(ACCOUNTS).intent(LOGIN).setAttribute("android:targetPackage", "test.invalid.gms")
        assertResources("row-value", 1, 0) {}
    }

    @Test
    fun `a preferences_accounts intent moved under its category fails`() {
        val intent = xml.getValue(ACCOUNTS).intent(LOGIN)
        val preference = intent.parentNode
        preference.parentNode.appendChild(preference.removeChild(intent))
        assertResources("row-count", 1, 0) {}
    }

    @Test
    fun `a wrong package_id table value fails`() {
        strings.value = "test.invalid.gms"
        assertResources("row-value", 1, 0) {}
    }

    @Test
    fun `a package_id declared by a second configuration fails`() {
        strings.files = strings.files + "res/values-de/strings.xml"
        assertResources("row-count", 1, 2) {}
    }

    @Test
    fun `an absent signature_want_fake item fails`() {
        strings.fakeItems = emptyList()
        assertResources("row-count", 1, 0) {}
    }

    @Test
    fun `a missing signature_want_fake array fails`() {
        strings.fakeFiles = emptyList()
        assertResources("row-count", 1, 0) {}
    }

    @Test
    fun `a signature_want_fake array declared by a second configuration fails`() {
        strings.fakeFiles = strings.fakeFiles + "res/values-de/arrays.xml"
        assertResources("row-count", 1, 2) {}
    }

    @Test
    fun `a wrong signature_want_fake item fails`() {
        strings.fakeItems = listOf("test.invalid.gms") + strings.fakeItems!!.drop(1)
        assertResources("row-value", 1, 0) {}
    }

    @Test
    fun `a signature_want_fake item already on the own package fails`() {
        strings.fakeItems = listOf("app.revanced.android.gms") + strings.fakeItems!!.drop(1)
        assertResources("row-value", 1, 0) {}
    }

    @Test
    fun `a write that changes signature_want_fake fails after the write`() {
        strings.afterSet = { fakeItems = listOf("app.revanced.android.gms") + fakeItems!!.drop(1) }
        assertResources("row-value", 1, 0, checkedBeforeChanges = false) {}
    }

    @Test
    fun `a preferences_start reference replaced by the literal fails`() {
        xml.getValue(START).intent(SELF_CHECK).setAttribute("android:targetPackage", "com.google.android.gms")
        assertResources("row-value", 1, 0) {}
    }

    @Test
    fun `an extra target package on another preferences_start element fails`() {
        val preference = xml.getValue(START).intent(SELF_CHECK).parentNode as Element
        preference.setAttribute("android:targetPackage", "@string/package_id")
        assertResources("row-count", 0, 1) {}
    }

    // Every count of every input comes before any value, so a wrong value never hides a missing row.

    @Test
    fun `a wrong preferences_accounts target package does not hide a missing preferences_start target package`() {
        xml.getValue(ACCOUNTS).intent(LOGIN).setAttribute("android:targetPackage", "test.invalid.gms")
        xml.getValue(START).intent(SELF_CHECK).removeAttribute("android:targetPackage")
        assertResources("row-count", 1, 0) {}
    }

    @Test
    fun `a wrong package_id table value does not hide a missing preferences_accounts target package`() {
        strings.value = "test.invalid.gms"
        xml.getValue(ACCOUNTS).intent(LOGIN).removeAttribute("android:targetPackage")
        assertResources("row-count", 1, 0) {}
    }

    @Test
    fun `a wrong manifest value does not hide a missing preferences_accounts target package`() {
        xml.getValue(ACCOUNTS).intent(LOGIN).removeAttribute("android:targetPackage")
        assertResources("row-count", 1, 0) {
            component("provider", "org.microg.gms.settings.SettingsProvider").setAttribute("android:authorities", "test.invalid.settings")
        }
    }

    @Test
    fun `a wrong manifest value does not hide an absent signature_want_fake item`() {
        strings.fakeItems = emptyList()
        assertResources("row-count", 1, 0) {
            component("provider", "org.microg.gms.settings.SettingsProvider").setAttribute("android:authorities", "test.invalid.settings")
        }
    }

    @Test
    fun `an unresolvable click-path resource fails`() = assertResources("resolution", 1, 0, table = { if (it == "preferences_start") emptyList() else listOf("res/xml/$it.xml") })

    @Test
    fun `applying both stages directly gives the patcher result and repeating aliases fails without edits`() {
        isolate(manifest, ::standardTable, { xml.getValue(it) }, { xml.getValue(it) }, strings)
        addServiceAliases(manifest)
        assertFailure("MG1 stage=resources reason=row-value expected=1 observed=0") { addServiceAliases(manifest) }
        val (isolated, isolatedXml, packageIdFiles, packageId, fakeFiles, fakeItems) = Isolated.documents
        assertEquals(packageIdFiles to packageId, strings.files to strings.value)
        assertEquals(fakeFiles to fakeItems, strings.fakeFiles to strings.fakeItems)
        assertEquals(isolated.attributeRows().map { it.second to it.third }, manifest.attributeRows().map { it.second to it.third })
        XML_PATHS.forEach {
            assertEquals(
                isolatedXml.getValue(it).attributeRows().map { row -> row.second to row.third },
                xml.getValue(it).attributeRows().map { row -> row.second to row.third },
            )
        }
    }

    /**
     * Asserts that isolating the manifest changed by [change] fails with the MG1 line. A failure of a check
     * made [checkedBeforeChanges] must leave every document as it was. The checks of the result run after
     * the changes, which the patch therefore makes on read-only copies first.
     */
    private fun assertResources(
        reason: String,
        expected: Int,
        observed: Int,
        table: (String) -> List<String> = ::standardTable,
        checkedBeforeChanges: Boolean = true,
        change: Document.() -> Unit = {},
    ) {
        manifest.change()
        val before = (listOf(manifest) + xml.values).map { document -> document.attributeRows().map { it.second to it.third } } to (strings.value to strings.fakeItems)
        assertFailure("MG1 stage=resources reason=$reason expected=$expected observed=$observed") {
            isolate(manifest, table, { xml.getValue(it) }, { xml.getValue(it) }, strings)
        }
        val after = (listOf(manifest) + xml.values).map { document -> document.attributeRows().map { it.second to it.third } } to (strings.value to strings.fakeItems)
        if (checkedBeforeChanges) assertEquals("A failed check changed a document", before, after)
    }

    private fun Document.request(name: String) = elementsNamed("uses-permission").single { it.getAttribute("android:name") == name }

    private companion object {
        const val DUMMY = "org.microg.gms.DummyService"
        const val CAST = "org.microg.gms.cast.CastDeviceControllerService"
        const val OSS = "org.microg.gms.oss.licenses.core.OssLicensesService"
        const val MAPPED_CAST = "app.revanced.android.gms.cast.service.BIND_CAST_DEVICE_CONTROLLER_SERVICE"
        const val MAPPED_OSS = "app.revanced.android.gms.oss.licenses.service.START"
        const val COMMON = "org.microg.gms.common.GmsCommonService"
        const val STOCK_START = "com.google.android.gms.common.service.START"
        const val MAPPED_START = "app.revanced.android.gms.common.service.START"
        const val DYNAMIC_RECEIVER = "com.google.android.gms.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION"

        val REGISTRATION_PATHS = listOf("authenticator", "auth_work_authenticator", "contact_syncadapter").map { "res/xml/$it.xml" }

        const val START = "res/xml/preferences_start.xml"
        const val AUTH = "res/xml/preferences_auth.xml"
        const val ACCOUNTS = "res/xml/preferences_accounts.xml"
        const val LOGIN = "org.microg.gms.auth.login.LoginActivity"
        const val SELF_CHECK = "org.microg.gms.ui.SelfCheckFragment\$AsActivity"

        val XML_PATHS = REGISTRATION_PATHS + listOf(START, AUTH, ACCOUNTS)

        /** Reads the resources inside a patch. */
        fun read() = Resources(
            readDocument(MANIFEST),
            XML_PATHS.associateWith { readDocument(it) },
            PatchedTable.declaring("strings.xml", Release.PACKAGE_ID),
            PatchedTable.value(Release.PACKAGE_ID_VALUES, Release.PACKAGE_ID),
            PatchedTable.declaring("arrays.xml", Release.SIGNATURE_WANT_FAKE),
            PatchedTable.items(Release.SIGNATURE_WANT_FAKE_VALUES, Release.SIGNATURE_WANT_FAKE),
        )

        /** The intent of a click-path document whose discriminator has [value]. */
        fun Document.intent(value: String) = allElements().single { it.tagName == "intent" && (it.getAttribute("android:targetClass") == value || it.getAttribute("android:action") == value) }

        fun standardTable(resource: String) = listOf("res/xml/$resource.xml")
    }
}
