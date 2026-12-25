package app.hushmessenger.patches.coexist

import app.hushmessenger.patches.stockApksByCode
import app.hushmessenger.patches.useClasses
import app.hushmessenger.patches.withPatcherContext
import app.hushmessenger.patches.MessengerTarget
import app.hushmessenger.patches.controls.DEFAULT_STRINGS
import app.hushmessenger.patches.controls.MANIFEST_STRINGS
import app.hushmessenger.patches.controls.RESTART_LABEL
import app.hushmessenger.patches.controls.SETTINGS_AUTHORITY_SUFFIX
import app.hushmessenger.patches.controls.SETTINGS_LABEL
import app.hushmessenger.patches.controls.SHORTCUT_HOST
import app.hushmessenger.patches.controls.addSettingsEntry
import app.hushmessenger.patches.controls.addStrings
import app.hushmessenger.patches.controls.CountedClass
import app.hushmessenger.patches.controls.LIFECYCLE_VERSION_CODE
import app.hushmessenger.patches.controls.collectLifecycle
import app.hushmessenger.patches.controls.fixtureClass
import app.hushmessenger.patches.controls.fixtureMethod
import app.hushmessenger.patches.controls.hookId
import app.hushmessenger.patches.controls.lifecycleApk
import app.hushmessenger.patches.controls.lifecycleClasses
import app.hushmessenger.patches.controls.lifecycleExtension
import app.hushmessenger.patches.controls.lifecycleManifest
import app.hushmessenger.patches.controls.menuSettingsPatch
import app.hushmessenger.patches.controls.withLifecycleExtension
import app.morphe.patcher.Patcher
import app.morphe.patcher.PatcherConfig
import app.morphe.patcher.PatcherContext
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.ResourcePatchContext
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import java.io.StringReader
import java.io.StringWriter
import java.nio.file.Path
import javax.xml.parsers.DocumentBuilderFactory
import javax.xml.transform.TransformerFactory
import javax.xml.transform.dom.DOMSource
import javax.xml.transform.stream.StreamResult
import org.junit.jupiter.api.io.TempDir
import org.w3c.dom.Document
import org.w3c.dom.Element
import org.xml.sax.InputSource
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import org.junit.jupiter.api.Tag
import app.hushmessenger.patches.StockFixtureCache

private const val COPY = "com.example.copy"
private const val LAUNCHER = """<intent-filter><action android:name="android.intent.action.MAIN"/>
    <category android:name="android.intent.category.LAUNCHER"/></intent-filter>"""

/** Messenger's manifest cut down to one of each thing the rename touches, after Install beside Meta apps. */
private val STOCK = """
    <manifest xmlns:android="http://schemas.android.com/apk/res/android" package="com.facebook.orca">
      <permission android:name="com.facebook.orca.provider.ACCESS" android:protectionLevel="signature"/>
      <permission android:name="com.facebook.orca.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION" android:protectionLevel="signature"/>
      <permission android:name="app.hushfacebook.permission.prod.FB_APP_COMMUNICATION" android:protectionLevel="signature"/>
      <uses-permission android:name="com.facebook.orca.provider.ACCESS"/>
      <uses-permission android:name="com.facebook.orca.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION"/>
      <uses-permission android:name="com.facebook.katana.provider.ACCESS"/>
      <uses-permission android:name="app.hushfacebook.permission.prod.FB_APP_COMMUNICATION"/>
      <queries><provider android:authorities="androidx.car.app.connection"/><package android:name="com.facebook.katana"/><package android:name="com.facebook.orca"/></queries>
      <application android:label="@string/app_name">
        <meta-data android:name="android.telephony.PROPERTY_SATELLITE_DATA_OPTIMIZED" android:value="com.facebook.orca"/>
        <activity android:name="com.facebook.messenger.neue.MainActivity" android:taskAffinity="com.facebook.orca.Main">
          <meta-data android:name="android.support.PARENT_ACTIVITY" android:value="com.facebook.orca.prefs.Parent"/>
        </activity>
        <activity android:name="com.facebook.bugreporter.BugReportActivity" android:taskAffinity="com.facebook.bugreporter"/>
        <activity android:name="$SHORTCUT_HOST" android:exported="false" android:taskAffinity=""/>
        <activity-alias android:name="com.facebook.orca.auth.StartScreenActivity" android:targetActivity="com.facebook.messenger.neue.MainActivity">
          $LAUNCHER
        </activity-alias>
        <activity-alias android:name="com.facebook.orca.LauncherAliasDreamy" android:label="@string/icon" android:enabled="false"
            android:targetActivity="com.facebook.messenger.neue.MainActivity">
          $LAUNCHER
        </activity-alias>
        <provider android:name="stock.Messages" android:authorities="com.facebook.orca.messages; com.facebook.orca.contacts"
            android:permission="com.facebook.orca.provider.ACCESS"/>
        <provider android:name="stock.Attachments" android:authorities="com.facebook.orca.tam-attachment"
            android:readPermission="com.facebook.orca.provider.ACCESS"/>
        <receiver android:name="stock.Push" android:permission="com.google.android.c2dm.permission.SEND">
          <intent-filter><action android:name="com.google.android.c2dm.intent.RECEIVE"/><category android:name="com.facebook.orca"/></intent-filter>
        </receiver>
        <receiver android:name="stock.Notify" android:permission="app.hushfacebook.permission.prod.FB_APP_COMMUNICATION">
          <intent-filter><action android:name="com.facebook.orca.notify.ACTION_NEW_MESSAGE"/></intent-filter>
        </receiver>
      </application>
    </manifest>
""".trimIndent()

private fun xml(text: String): Document =
    DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(InputSource(StringReader(text)))

private fun Document.text(): String = StringWriter().also {
    TransformerFactory.newInstance().newTransformer().transform(DOMSource(this), StreamResult(it))
}.toString()

private fun Document.elements(tag: String) = getElementsByTagName(tag).let { nodes -> (0 until nodes.length).map { nodes.item(it) as Element } }

private fun Document.named(tag: String, name: String) = elements(tag).single { it.getAttribute("android:name") == name }

// Android's rule for a task affinity (PackageParser.buildCompoundName): ":name" is relative to the package,
// anything else is dot-separated parts that start with a letter and hold only letters, digits and underscores.
private val AFFINITY_PART = Regex("[A-Za-z][A-Za-z0-9_]*")

private fun installableAffinity(affinity: String) = affinity.isEmpty() ||
    affinity.removePrefix(":").split('.').all { AFFINITY_PART.matches(it) }

private fun Document.values() = elements("*").flatMap { element ->
    (0 until element.attributes.length).map { element.attributes.item(it).nodeValue }
}

/** Authorities of the providers the app declares, not the ones it asks for under queries. */
private fun Document.authorities() = elements("application").single().let { app ->
    (0 until app.childNodes.length).mapNotNull { app.childNodes.item(it) as? Element }
}.filter { it.tagName == "provider" }.flatMap { provider -> provider.getAttribute("android:authorities").split(';').map { it.trim() } }

/** 346013440's backup lookup cut down: Messenger's own name read, then compared with the names it knows. */
private fun backupLookup(body: String = LOOKUP_BODY) = fixtureMethod("LX/E6y;-><init>()V", body, 9,
    AccessFlags.PUBLIC.value or AccessFlags.CONSTRUCTOR.value)

private val LOOKUP_BODY = """
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V
    invoke-static {}, LX/0eo;->A00()Landroid/app/Application;
    move-result-object v4
    invoke-virtual {v4}, Landroid/content/Context;->getPackageName()Ljava/lang/String;
    move-result-object v7
    const-string v0, "com.facebook.orca"
    invoke-virtual {v7, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
    move-result v0
    const-string v1, "$BACKUP_PREFS"
    const-string v1, "$FACEBOOK_BACKUP_PREFS"
    return-void
""".trimIndent()

/** 346013440's attachment authority check, as Messenger ships it. */
private fun attachmentCheck(body: String = CHECK_BODY) = fixtureMethod("LX/4M6;->A00(Ljava/lang/String;)Z", body, 3,
    AccessFlags.PUBLIC.value or AccessFlags.STATIC.value or AccessFlags.FINAL.value)

private val CHECK_BODY = """
    const/4 v1, 0x0
    if-eqz p0, :done
    const-string v0, "$TAM_SUFFIX"
    invoke-virtual {p0, v0}, Ljava/lang/String;->endsWith(Ljava/lang/String;)Z
    move-result v0
    if-eqz v0, :done
    const-string v0, "$TAM_AUTHORITY"
    invoke-virtual {p0, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
    move-result v0
    if-nez v0, :yes
    const-string v0, "$FACEBOOK_TAM_AUTHORITY"
    invoke-virtual {p0, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
    move-result v0
    if-eqz v0, :done
    :yes
    const/4 v1, 0x1
    :done
    return v1
""".trimIndent()

private const val SET_PACKAGE = "Landroid/content/Intent;->setPackage(Ljava/lang/String;)Landroid/content/Intent;"
private const val SENDER = "LX/38C;->A00(Landroid/content/Intent;Landroid/content/Context;)V"
private const val STORY_LINK = "LX/JgF;->onClick(Landroid/view/View;)V"
private const val POOL = "LX/000;->A00(I)Ljava/lang/String;"

/** 346013440's in-app broadcast sender: Messenger's name, as Redex inlined it, then the send. */
private fun broadcastSender(body: String = SENDER_BODY) = fixtureMethod(SENDER, body, 4)

private val SENDER_BODY = """
    const-string v0, "com.facebook.orca"
    invoke-virtual {p1, v0}, $SET_PACKAGE
    invoke-static {}, LX/08Z;->A00()LX/08Z;
    move-result-object v0
    invoke-virtual {v0}, LX/0ev;->A06()LX/08g;
    move-result-object v0
    invoke-virtual {v0, p2, p1}, LX/0KF;->A0H(Landroid/content/Context;Landroid/content/Intent;)V
    return-void
""".trimIndent()

/** A string pool cut down to two keys, 0x51 giving Messenger's name. */
private fun stringPool() = fixtureMethod(POOL, """
    packed-switch p0, :keys
    const-string v0, ""
    return-object v0
    :lite
    const-string v0, "com.facebook.lite"
    return-object v0
    :orca
    const-string v0, "com.facebook.orca"
    return-object v0
    :keys
    .packed-switch 0x50
        :lite
        :orca
    .end packed-switch
""".trimIndent(), 1, AccessFlags.PUBLIC.value or AccessFlags.STATIC.value)

private const val DEDUP_URIS_OWNER = "LX/6TB;-><clinit>()V"
private const val DEDUP_MATCHER = "$DEDUP_PROVIDER-><init>(LX/0Xe;)V"
private const val PARSE = "Landroid/net/Uri;->parse(Ljava/lang/String;)Landroid/net/Uri;"
private const val ADD_URI = "Landroid/content/UriMatcher;->addURI(Ljava/lang/String;Ljava/lang/String;I)V"

/** 346817024's push dedup URIs, cut down to the Facebook app's first and Messenger's two. */
private fun dedupUris(body: String = DEDUP_URIS_BODY, id: String = DEDUP_URIS_OWNER) =
    fixtureMethod(id, body, 2, AccessFlags.STATIC.value or AccessFlags.CONSTRUCTOR.value)

private val DEDUP_URIS_BODY = """
    const-string v0, "content://com.facebook.katana.ClientMessagePushDedupInfoProvider/mutestatus"
    invoke-static {v0}, $PARSE
    move-result-object v0
    sput-object v0, LX/6TB;->A03:Landroid/net/Uri;
    const-string v1, "${DEDUP_URIS[0]}"
    invoke-static {v1}, $PARSE
    move-result-object v1
    sput-object v1, LX/6TB;->A05:Landroid/net/Uri;
    const-string v1, "${DEDUP_URIS[1]}"
    invoke-static {v1}, $PARSE
    move-result-object v1
    sput-object v1, LX/6TB;->A06:Landroid/net/Uri;
    return-void
""".trimIndent()

/** The push dedup provider's constructor: one matcher for the Facebook app's authority and Messenger's. */
private fun dedupMatcher(id: String = DEDUP_MATCHER) = fixtureMethod(id, """
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V
    new-instance v5, Landroid/content/UriMatcher;
    const/4 v0, -0x1
    invoke-direct {v5, v0}, Landroid/content/UriMatcher;-><init>(I)V
    const-string v4, "com.facebook.katana.ClientMessagePushDedupInfoProvider"
    const-string v1, "/mutestatus"
    const/4 v0, 0x1
    invoke-virtual {v5, v4, v1, v0}, $ADD_URI
    const-string v2, "$DEDUP_AUTHORITY"
    invoke-virtual {v5, v2, v1, v0}, $ADD_URI
    iput-object v5, p0, $DEDUP_PROVIDER->A01:Landroid/content/UriMatcher;
    return-void
""".trimIndent(), 8, AccessFlags.PUBLIC.value or AccessFlags.CONSTRUCTOR.value)

/**
 * 346013440's story link button cut down: Messenger's name from the pool, checked as installed, a store page when it
 * isn't, and otherwise the link sent to it.
 */
private fun storyLink(body: String = STORY_BODY) = fixtureMethod(STORY_LINK, body, 16)

private val STORY_BODY = """
    iget-object v5, p0, LX/JgF;->A02:Landroid/content/Context;
    iget-object v3, p0, LX/JgF;->A05:Ljava/lang/String;
    const/16 v2, 0x51
    invoke-static {v2}, $POOL
    move-result-object v7
    invoke-virtual {v5}, Landroid/content/Context;->getPackageManager()Landroid/content/pm/PackageManager;
    move-result-object v2
    invoke-static {v2, v7}, LX/0Gb;->A05(Landroid/content/pm/PackageManager;Ljava/lang/String;)Z
    move-result v2
    if-nez v2, :installed
    iget-object v6, p0, LX/JgF;->A03:LX/7Q3;
    const/4 v8, 0x0
    move-object v9, v8
    move-object v10, v8
    move-object v11, v8
    const/4 v12, 0x0
    invoke-virtual/range {v6 .. v12}, LX/7Q3;->A04(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Z)Landroid/content/Intent;
    move-result-object v2
    invoke-static {v5, v2}, LX/0gQ;->A0A(Landroid/content/Context;Landroid/content/Intent;)Z
    return-void
    :installed
    invoke-static {v3}, LX/08r;->A04(Ljava/lang/String;)Landroid/net/Uri;
    move-result-object v2
    invoke-static {v2}, LX/CW6;->A06(Landroid/net/Uri;)Landroid/content/Intent;
    move-result-object v2
    invoke-virtual {v2, v7}, $SET_PACKAGE
    move-result-object v2
    invoke-static {v5, v2}, LX/0gQ;->A06(Landroid/content/Context;Landroid/content/Intent;)Z
    return-void
""".trimIndent()

/** Messenger opening Facebook, and a screen sending to whatever package is running: neither is a clone site. */
private fun otherIntents() = fixtureMethod("LX/A5j;->BkS(Landroid/content/Context;Landroid/content/Intent;)V", """
    const-string v0, "com.facebook.katana"
    invoke-virtual {p2, v0}, $SET_PACKAGE
    invoke-virtual {p1}, Landroid/content/Context;->getPackageName()Ljava/lang/String;
    move-result-object v0
    invoke-virtual {p2, v0}, $SET_PACKAGE
    const/16 v1, 0x50
    invoke-static {v1}, $POOL
    move-result-object v0
    invoke-virtual {p2, v0}, $SET_PACKAGE
    return-void
""".trimIndent(), 5)

/**
 * 347415280's Hatch share sheet, with the helper the other builds call inlined: one constant for Messenger's name goes
 * to the installed check, the intent and the start.
 */
private fun hatchShare() = fixtureMethod("LX/Hhn;->A00(Landroid/content/Context;)V", """
    const-string v2, "com.facebook.orca"
    invoke-static {p1, v2}, LX/JEA;->A06(Landroid/content/Context;Ljava/lang/String;)Z
    move-result v0
    if-eqz v0, :missing
    new-instance v1, Landroid/content/Intent;
    invoke-direct {v1}, Landroid/content/Intent;-><init>()V
    invoke-virtual {v1, v2}, $SET_PACKAGE
    invoke-static {p1, v1, v2}, LX/JEA;->A04(Landroid/content/Context;Landroid/content/Intent;Ljava/lang/String;)Z
    :missing
    return-void
""".trimIndent(), 5)

private fun MutableMethod.code() = implementation!!.instructions.toList()

private fun MutableMethod.calls() = code().indices.filter { (code()[it] as? ReferenceInstruction)?.reference?.toString() == SET_PACKAGE }

private fun MutableMethod.loads(index: Int): Pair<Int, String> = code()[index].let {
    (it as OneRegisterInstruction).registerA to ((it as ReferenceInstruction).reference as StringReference).string
}

/** The register and the extension field a read lands in, for a name the running copy gives itself. */
private fun MutableMethod.reads(index: Int): Pair<Int, String> = code()[index].let {
    (it as OneRegisterInstruction).registerA to (it as ReferenceInstruction).reference.toString()
}

class CloneInstallPatchTest {
    @Test fun theManifestMovesWholeToTheNewPackageAndKeepsClassNames() {
        val manifest = xml(STOCK).apply { addSettingsEntry() }
        val result = manifest.renameForClone(COPY, "Copy")

        assertEquals(COPY, manifest.documentElement.getAttribute("package"))
        assertEquals(listOf("$COPY.provider.ACCESS", "$COPY.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION",
            "app.hushfacebook.permission.prod.FB_APP_COMMUNICATION"), manifest.elements("permission").map { it.getAttribute("android:name") })
        assertEquals(listOf("$COPY.provider.ACCESS", "$COPY.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION", "com.facebook.katana.provider.ACCESS",
            "app.hushfacebook.permission.prod.FB_APP_COMMUNICATION"), manifest.elements("uses-permission").map { it.getAttribute("android:name") })
        assertEquals("$COPY.messages;$COPY.contacts", manifest.named("provider", "stock.Messages").getAttribute("android:authorities"))
        assertEquals("$COPY.provider.ACCESS", manifest.named("provider", "stock.Messages").getAttribute("android:permission"))
        assertEquals("$COPY.provider.ACCESS", manifest.named("provider", "stock.Attachments").getAttribute("android:readPermission"))
        assertEquals("$COPY$TAM_SUFFIX", manifest.named("provider", "stock.Attachments").getAttribute("android:authorities"))
        // The extension asks for its provider as its own package name plus the suffix.
        assertEquals(COPY + SETTINGS_AUTHORITY_SUFFIX,
            manifest.named("provider", "app.hushmessenger.extension.SettingsProvider").getAttribute("android:authorities"))
        assertEquals(mapOf("com.facebook.orca.messages" to "$COPY.messages", "com.facebook.orca.contacts" to "$COPY.contacts",
            TAM_AUTHORITY to "$COPY$TAM_SUFFIX", "com.facebook.orca.hush.settings" to "$COPY.hush.settings"), result.authorities)
        assertEquals("androidx.car.app.connection", manifest.elements("queries").single().getElementsByTagName("provider")
            .let { (it.item(0) as Element).getAttribute("android:authorities") })
        // Messenger asks to see itself, which for the copy is the copy. Other apps it asks for stay.
        assertEquals(listOf("com.facebook.katana", COPY), manifest.elements("queries").single().getElementsByTagName("package")
            .let { nodes -> (0 until nodes.length).map { (nodes.item(it) as Element).getAttribute("android:name") } })

        assertEquals("$COPY.Main", manifest.named("activity", "com.facebook.messenger.neue.MainActivity").getAttribute("android:taskAffinity"))
        assertEquals("$COPY.com.facebook.bugreporter",
            manifest.named("activity", "com.facebook.bugreporter.BugReportActivity").getAttribute("android:taskAffinity"))
        assertEquals("", manifest.named("activity", SHORTCUT_HOST).getAttribute("android:taskAffinity"))
        assertEquals("$COPY.app.hushmessenger.settings",
            manifest.named("activity", "app.hushmessenger.extension.SettingsActivity").getAttribute("android:taskAffinity"))
        assertEquals("$COPY.app.hushmessenger.settings",
            manifest.named("activity", "app.hushmessenger.extension.SettingsEntry").getAttribute("android:taskAffinity"))
        assertEquals(4, result.affinities)

        assertEquals(1, result.pushCategories)
        assertEquals(COPY, manifest.named("receiver", "stock.Push").getElementsByTagName("category")
            .let { (it.item(0) as Element).getAttribute("android:name") })
        // Actions are what Messenger's code sends, so they keep Messenger's names.
        assertEquals("com.facebook.orca.notify.ACTION_NEW_MESSAGE", manifest.named("receiver", "stock.Notify")
            .getElementsByTagName("action").let { (it.item(0) as Element).getAttribute("android:name") })
        assertEquals(COPY, manifest.named("meta-data", "android.telephony.PROPERTY_SATELLITE_DATA_OPTIMIZED").getAttribute("android:value"))
        assertEquals("com.facebook.orca.prefs.Parent", manifest.named("meta-data", "android.support.PARENT_ACTIVITY").getAttribute("android:value"))

        // Every label is a string resource: a realme launcher showed one written into the manifest as Messenger's (#141).
        assertEquals("@string/$CLONE_LABEL", manifest.elements("application").single().getAttribute("android:label"))
        assertEquals("@string/$CLONE_LABEL", manifest.named("activity-alias", "com.facebook.orca.LauncherAliasDreamy").getAttribute("android:label"))
        assertEquals("@string/$CLONE_LABEL", manifest.named("activity-alias", "com.facebook.orca.auth.StartScreenActivity").getAttribute("android:label"))
        assertEquals("@string/$SETTINGS_LABEL", manifest.named("activity", "app.hushmessenger.extension.SettingsActivity").getAttribute("android:label"))
        assertEquals("@string/$SETTINGS_LABEL", manifest.named("activity-alias", "app.hushmessenger.extension.SettingsLauncher").getAttribute("android:label"))
        assertEquals("@string/$RESTART_LABEL", manifest.named("activity", "app.hushmessenger.extension.RestartActivity").getAttribute("android:label"))
        assertEquals(4, result.labels)
        assertTrue(manifest.elements("*").none { (it.getAttribute("android:label").ifEmpty { "@" }).first() != '@' },
            "No label is left as plain text")
        // Android resolves alias names against the new package only when they're relative, and none are.
        assertTrue(manifest.elements("activity-alias").none { it.getAttribute("android:name").startsWith(COPY) })
        assertFalse("com.facebook.orca" in manifest.values())
    }

    // Messenger 590 gives one screen ":chatheadrageshake". The colon already makes it the copy's own, and the
    // old "<copy>.:chatheadrageshake" was refused at install with "Invalid taskAffinity name" (#366).
    @Test fun anAffinityThatStartsWithAColonIsLeftForAndroidToResolve() {
        val manifest = xml(STOCK).apply { addSettingsEntry() }
        manifest.elements("application").single().appendChild(manifest.createElement("activity").apply {
            setAttribute("android:name", "com.facebook.messenger.chatheads.RageShakeActivity")
            setAttribute("android:taskAffinity", ":chatheadrageshake")
        })
        val result = manifest.renameForClone(COPY, "Copy")

        assertEquals(":chatheadrageshake",
            manifest.named("activity", "com.facebook.messenger.chatheads.RageShakeActivity").getAttribute("android:taskAffinity"))
        assertEquals(4, result.affinities)
        assertTrue(manifest.elements("*").all { installableAffinity(it.getAttribute("android:taskAffinity")) })
    }

    @Test fun theClonesNameGoesInTheStringsTheLabelsPointAt() {
        fun strings(vararg pairs: Pair<String, String>) = xml("<resources>" + pairs.joinToString("") { (name, text) ->
            "<string name=\"$name\">$text</string>" } + "</resources>")
        fun Document.text(name: String) = elements("string").singleOrNull { it.getAttribute("name") == name }?.textContent
        val files = MANIFEST_STRINGS.mapValues { (_, texts) -> strings("app_name" to "Messenger").apply { addStrings(texts) } }
        for ((path, document) in files) document.nameClone(path, "Copy (2)")
        assertEquals("Copy (2)", files.getValue(DEFAULT_STRINGS).text(CLONE_LABEL))
        assertEquals("Messenger", files.getValue(DEFAULT_STRINGS).text("app_name"), "Messenger's own name stays for its screens")
        assertEquals(listOf("Copy (2) settings", "Cài đặt Copy (2)", "Copy (2) 設定"), files.values.map { it.text(SETTINGS_LABEL) })
        // Only the default file needs the app name; every language falls back to it.
        assertEquals(listOf("Copy (2)", null, null), files.values.map { it.text(CLONE_LABEL) })
        assertEquals("Restart Messenger", files.getValue(DEFAULT_STRINGS).text(RESTART_LABEL))
        // Without settings in the patch there is no settings label to name, and the app name still goes in.
        val bare = strings("app_name" to "Messenger").apply { nameClone(DEFAULT_STRINGS, "Copy") }
        assertEquals("Copy", bare.text(CLONE_LABEL))
        assertNull(bare.text(SETTINGS_LABEL))
        // A strings file that has the clone's string already was patched before.
        assertFailsWith<PatchException> { bare.nameClone(DEFAULT_STRINGS, "Copy") }
    }

    @Test fun anythingThatWouldCollideStopsThePatchBeforeTheManifestChanges() {
        fun assertRefused(text: String, newPackage: String = COPY, label: String = "Copy") {
            val manifest = xml(text)
            val before = manifest.text()
            assertFailsWith<PatchException> { manifest.renameForClone(newPackage, label) }
            assertEquals(before, manifest.text())
        }
        // A provider that isn't named after Messenger would keep its authority, and Android refuses two of those.
        assertRefused(STOCK.replace("com.facebook.orca.tam-attachment", "androidx.startup"))
        assertRefused(STOCK.replace("com.facebook.orca.contacts", "com.facebook.orca.tam-attachment"))
        assertRefused(STOCK.replace("android:authorities=\"com.facebook.orca.tam-attachment\"", "android:authorities=\" \""))
        // A clone name inside Messenger's own could move one authority onto another.
        assertRefused(STOCK.replace("com.facebook.orca.contacts", "com.facebook.orca.x.messages"), "com.facebook.orca.x")
        // Without Install beside Meta apps both apps would declare Meta's own permission.
        assertRefused(STOCK.replace("app.hushfacebook.permission.prod", "com.facebook.permission.prod"))
        assertRefused(STOCK.replace("""<permission android:name="com.facebook.orca.provider.ACCESS"""", """<permission android:name="other.ACCESS""""))
        assertRefused(STOCK.replace("package=\"com.facebook.orca\"", "package=\"com.facebook.orca.hush\""))
        assertRefused(STOCK, "com.facebook.orca")
        assertRefused(STOCK, label = "@string/app_name")
    }

    @Test fun onlyUsablePackageNamesAndLabelsPass() {
        for (name in listOf(COPY, CLONE_DEFAULT_PACKAGE, "app.Messenger_2", "com.facebook.orca2")) assertTrue(isClonePackage(name), name)
        for (name in listOf(null, "", "orca", "com.facebook.orca", "COM.FACEBOOK.KATANA", "com.instagram.android", "com..orca",
            "1com.orca", "com.1orca", "com.orca.", "com.or-ca", "com.orca hush", "a." + "b".repeat(149))) assertFalse(isClonePackage(name), name)
        for (label in listOf(CLONE_DEFAULT_LABEL, "Copy", "Messenger 2", "Work (Hush)", "Chat+", "Messages, work")) assertTrue(isCloneLabel(label), label)
        for (label in listOf(null, "", " Copy", "Copy ", "@string/app_name", "?attr/label", "Copy\nTwo", "x".repeat(41), "<b>Copy</b>"))
            assertFalse(isCloneLabel(label), label)
    }

    @Test fun thePatchStartsOffAndItsOptionsRefuseUnusableValues() {
        assertEquals(CLONE_PATCH_NAME, cloneInstallPatch.name)
        assertFalse(cloneInstallPatch.default)
        assertTrue(installBesideMetaAppsPatch in cloneInstallPatch.dependencies)
        val packageName = assertNotNull(cloneInstallPatch.options[CLONE_PACKAGE_OPTION])
        val label = assertNotNull(cloneInstallPatch.options["cloneAppName"])
        assertEquals(CLONE_DEFAULT_PACKAGE, packageName.default)
        assertEquals(CLONE_DEFAULT_LABEL, label.default)
        assertTrue(packageName.required && label.required)
        try {
            cloneInstallPatch.options.set(CLONE_PACKAGE_OPTION, COPY)
            assertEquals(COPY, packageName.value)
            assertFailsWith<Exception> { cloneInstallPatch.options.set(CLONE_PACKAGE_OPTION, "com.facebook.orca") }
            assertFailsWith<Exception> { cloneInstallPatch.options.set("cloneAppName", "@string/app_name") }
        } finally {
            packageName.reset()
            label.reset()
        }
    }

    @Test fun morpheManagerCanTellTheCopyIsAClone() {
        // Manager's PACKAGE_NAME_OPTION_KEY: any other key and the copy's card shows no Clone chip and repatches as Messenger.
        assertEquals("packageName", CLONE_PACKAGE_OPTION)
        assertEquals(CLONE_DEFAULT_PACKAGE, assertNotNull(cloneInstallPatch.options["packageName"]).default)
        // The app name and Facebook package keep their keys so saved choices survive the change.
        assertEquals(setOf("packageName", "cloneAppName", "cloneFacebookPackage"), cloneInstallPatch.options.keys)
    }

    @Test fun shortcutsFollowTheCloneAndOtherTargetsStay() {
        val shortcuts = xml("""
            <shortcuts xmlns:android="http://schemas.android.com/apk/res/android">
              <shortcut android:shortcutId="a"><intent android:targetPackage="com.facebook.orca" android:targetClass="$SHORTCUT_HOST"/></shortcut>
              <shortcut android:shortcutId="b"><intent android:targetPackage="com.facebook.orca" android:targetClass="$SHORTCUT_HOST"/></shortcut>
              <shortcut android:shortcutId="c"><intent android:targetPackage="com.example.other" android:targetClass="x.Y"/></shortcut>
            </shortcuts>
        """.trimIndent())
        assertEquals(2, shortcuts.retargetShortcuts(COPY))
        assertEquals(listOf(COPY, COPY, "com.example.other"), shortcuts.elements("intent").map { it.getAttribute("android:targetPackage") })
    }

    @Test fun theBackupLookupKeepsMessengersNameAndTheAttachmentCheckTakesTheClones() {
        val lookup = backupLookup()
        val check = attachmentCheck()
        val lookupBefore = lookup.code()
        val checkBefore = check.code()
        assertEquals(setOf("LX/E6y;-><init>()V", "LX/4M6;->A00(Ljava/lang/String;)Z"),
            findCloneSites(listOf(fixtureClass("LX/E6y;", listOf(lookup)), fixtureClass("LX/4M6;", listOf(check)))))
        applyCloneSites(lookup, check, COPY)

        val after = lookup.code()
        assertEquals(Opcode.CONST_STRING_JUMBO, after[5].opcode)
        assertEquals(7 to "com.facebook.orca", lookup.loads(5))
        assertEquals(lookupBefore.take(5), after.take(5))
        assertEquals(lookupBefore.drop(5), after.drop(6))

        val replaced = check.code()
        assertEquals(Opcode.CONST_STRING_JUMBO, replaced[6].opcode)
        assertEquals(0 to "$COPY$TAM_SUFFIX", check.loads(6))
        assertEquals(checkBefore.size, replaced.size)
        assertEquals(checkBefore.filterIndexed { i, _ -> i != 6 }, replaced.filterIndexed { i, _ -> i != 6 })
    }

    @Test fun messenger583sBackupLookupTakesMessengersNameFromTheStringPool() {
        val pooled = LOOKUP_BODY.replace("const-string v0, \"com.facebook.orca\"", "const/16 v0, 0x51\ninvoke-static {v0}, $POOL\nmove-result-object v0")
        val pools = ownNamePoolKeys(listOf(fixtureClass("LX/000;", listOf(stringPool()))))
        // Without the pool's keys it no longer names Messenger, and the pool's other key names another app.
        assertFalse(backupLookup(pooled).isBackupLookup())
        assertFalse(backupLookup(pooled.replace("0x51", "0x50")).isBackupLookup(pools))
        assertFailsWith<PatchException> { applyCloneSites(backupLookup(pooled), attachmentCheck(), COPY) }
        val lookup = backupLookup(pooled)
        val check = attachmentCheck()
        assertEquals(setOf("LX/E6y;-><init>()V", "LX/4M6;->A00(Ljava/lang/String;)Z"),
            findCloneSites(listOf(fixtureClass("LX/E6y;", listOf(lookup)), fixtureClass("LX/4M6;", listOf(check))), pools))
        val before = lookup.code()
        applyCloneSites(lookup, check, COPY, pools = pools)
        assertEquals(7 to "com.facebook.orca", lookup.loads(5))
        assertEquals(before.take(5), lookup.code().take(5))
        assertEquals(before.drop(5), lookup.code().drop(6))
    }

    @Test fun aChangedLookupOrCheckStopsThePatchBeforeEitherChanges() {
        val readTwice = LOOKUP_BODY.replace("move-result-object v7\n", "move-result-object v7\n" +
            "invoke-virtual {v4}, Landroid/content/Context;->getPackageName()Ljava/lang/String;\nmove-result-object v6\n")
        for ((lookup, check) in listOf(
            backupLookup(readTwice) to attachmentCheck(),
            backupLookup(LOOKUP_BODY.replace("move-result-object v7\n", "")) to attachmentCheck(),
            backupLookup(LOOKUP_BODY.replace(FACEBOOK_BACKUP_PREFS, "otherprefs")) to attachmentCheck(),
            backupLookup() to attachmentCheck(CHECK_BODY.replace(FACEBOOK_TAM_AUTHORITY, "com.facebook.lite.tam-attachment")),
            backupLookup() to attachmentCheck(CHECK_BODY.replace("const-string v0, \"$TAM_AUTHORITY\"", "const-string v0, \"$TAM_AUTHORITY\"\n" +
                "const-string v0, \"$TAM_AUTHORITY\"")),
            backupLookup() to fixtureMethod("LX/4M6;->A00(Ljava/lang/String;)Z", CHECK_BODY, 3),
        )) {
            val lookupBefore = lookup.code()
            val checkBefore = check.code()
            assertFailsWith<PatchException> { applyCloneSites(lookup, check, COPY) }
            assertEquals(lookupBefore, lookup.code())
            assertEquals(checkBefore, check.code())
        }
        assertFailsWith<PatchException> { applyCloneSites(backupLookup(), attachmentCheck(), "com.facebook.orca") }
    }

    @Test fun messengersIntentsToItselfGoToTheClone() {
        val pool = fixtureClass("LX/000;", listOf(stringPool()))
        val pools = ownNamePoolKeys(listOf(pool))
        assertEquals(setOf("$POOL#81"), pools)
        val sender = broadcastSender()
        val story = storyLink()
        val call = story.calls().single()
        // Facebook's package, the running package and the pool's other key stay out.
        assertEquals(setOf("$SENDER@1", "$STORY_LINK@$call"), findCloneSites(listOf(pool, fixtureClass("LX/38C;", listOf(sender)),
            fixtureClass("LX/JgF;", listOf(story)), fixtureClass("LX/A5j;", listOf(otherIntents())))))
        val senderBefore = sender.code()
        val storyBefore = story.code()
        val load = storyBefore.indexOfFirst { it.opcode == Opcode.MOVE_RESULT_OBJECT && (it as OneRegisterInstruction).registerA == 7 }
        assertEquals(3, story.readersOf(load, 7).size)
        applyCloneSites(backupLookup(), attachmentCheck(), COPY, listOf(sender to 1, story to call), pools)

        // The broadcast now goes to the clone's own receivers.
        assertEquals(Opcode.CONST_STRING_JUMBO, sender.code()[0].opcode)
        assertEquals(0 to COPY, sender.loads(0))
        assertEquals(senderBefore.drop(1), sender.code().drop(1))
        // The story link's install check, store page and link all name the clone. The pool call stays, its result unread.
        assertEquals(7 to COPY, story.loads(load))
        assertEquals(storyBefore.size, story.code().size)
        assertEquals(storyBefore.filterIndexed { i, _ -> i != load }, story.code().filterIndexed { i, _ -> i != load })
    }

    @Test fun aNameTheHatchShareSheetAlsoChecksAndStartsWithStaysMessengers() {
        val hatch = hatchShare()
        val before = hatch.code()
        assertEquals(setOf("$SENDER@1"), findCloneSites(listOf(fixtureClass("LX/38C;", listOf(broadcastSender())),
            fixtureClass("LX/Hhn;", listOf(hatch)))))
        assertFailsWith<PatchException> { hatch.selfIntentSite(hatch.calls().single(), emptySet()) }
        // The same intent with nothing else reading the name is a clone site.
        val alone = fixtureMethod("LX/Hhn;->A00(Landroid/content/Context;)V", "const-string v2, \"com.facebook.orca\"\n" +
            "new-instance v1, Landroid/content/Intent;\ninvoke-direct {v1}, Landroid/content/Intent;-><init>()V\n" +
            "invoke-virtual {v1, v2}, $SET_PACKAGE\nreturn-void", 5)
        assertEquals(setOf("LX/Hhn;->A00(Landroid/content/Context;)V@3"), findCloneSites(listOf(fixtureClass("LX/Hhn;", listOf(alone)))))
        assertEquals(before, hatch.code())
    }

    @Test fun aChangedIntentSiteStopsThePatchBeforeAnythingChanges() {
        val pools = setOf("$POOL#81")
        val logs = "invoke-static {v0}, LX/0q1;->A0F(Ljava/lang/String;)V\n"
        for ((sites, keys) in listOf(
            // The name also goes to a log after the send.
            listOf(broadcastSender(SENDER_BODY.replace("invoke-static {}, LX/08Z;", "${logs}invoke-static {}, LX/08Z;")) to 1) to pools,
            listOf(broadcastSender() to 2) to pools,
            listOf(broadcastSender(SENDER_BODY.replace("com.facebook.orca", "com.facebook.katana")) to 1) to pools,
            // The pool key no longer gives Messenger's name, or the name also goes somewhere new.
            listOf(broadcastSender() to 1, storyLink().let { it to it.calls().single() }) to emptySet(),
            listOf(broadcastSender() to 1, storyLink(STORY_BODY.replace("move-result-object v7\n", "move-result-object v7\n${logs.replace("v0", "v7")}"))
                .let { it to it.calls().single() }) to pools,
            listOf(broadcastSender() to 1, broadcastSender() to 1) to pools,
        )) {
            val lookup = backupLookup()
            val check = attachmentCheck()
            val before = (listOf(lookup, check) + sites.map { it.first }).map { it.code() }
            assertFailsWith<PatchException> { applyCloneSites(lookup, check, COPY, sites, keys) }
            assertEquals(before, (listOf(lookup, check) + sites.map { it.first }).map { it.code() })
        }
    }

    @Test fun theCloneWritesItsPushMuteListToItsOwnProvider() {
        val uris = dedupUris()
        val matcher = dedupMatcher()
        assertEquals(setOf("$DEDUP_URIS_OWNER@4", "$DEDUP_URIS_OWNER@8", "$DEDUP_MATCHER@8"),
            findDedupSites(listOf(fixtureClass("LX/6TB;", listOf(uris)), fixtureClass(DEDUP_PROVIDER, listOf(matcher)))))
        val urisBefore = uris.code()
        val matcherBefore = matcher.code()
        applyCloneSites(backupLookup(), attachmentCheck(), COPY, dedup = listOf(uris to 4, uris to 8, matcher to 8))

        assertEquals(1 to "content://$COPY.ClientMessagePushDedupInfoProvider/mutestatus", uris.loads(4))
        assertEquals(1 to "content://$COPY.ClientMessagePushDedupInfoProvider/userfriendship", uris.loads(8))
        assertEquals(2 to "$COPY.ClientMessagePushDedupInfoProvider", matcher.loads(8))
        // The Facebook app's URI and authority stay, and nothing else moves.
        assertEquals(urisBefore.filterIndexed { i, _ -> i != 4 && i != 8 }, uris.code().filterIndexed { i, _ -> i != 4 && i != 8 })
        assertEquals(matcherBefore.filterIndexed { i, _ -> i != 8 }, matcher.code().filterIndexed { i, _ -> i != 8 })
        assertEquals(Opcode.CONST_STRING_JUMBO, matcher.code()[8].opcode)
    }

    @Test fun aChangedPushDedupSiteStopsThePatchBeforeAnythingChanges() {
        for (sites in listOf<() -> List<Pair<MutableMethod, Int>>>(
            // The provider no longer matches Messenger's authority, or a URI moved.
            { dedupUris().let { listOf(it to 4, it to 8) } },
            { dedupUris().let { listOf(it to 4, it to 9, dedupMatcher() to 8) } },
            { dedupUris().let { listOf(it to 4, it to 4, dedupMatcher() to 8) } },
            { dedupUris().let { listOf(it to 4, it to 8, dedupMatcher("LX/Abc;-><init>(LX/0Xe;)V") to 8) } },
            { dedupUris(id = "LX/6TB;->A00()V").let { listOf(it to 4, it to 8, dedupMatcher() to 8) } },
            { listOf(dedupUris() to 4, dedupUris(id = "LX/6TC;-><clinit>()V") to 8, dedupMatcher() to 8) },
        ).map { it() }) {
            val lookup = backupLookup()
            val methods = (listOf(lookup) + sites.map { it.first }).distinct()
            val before = methods.map { it.code() }
            assertFailsWith<PatchException> { applyCloneSites(lookup, attachmentCheck(), COPY, dedup = sites) }
            assertEquals(before, methods.map { it.code() })
        }
    }

    @Test fun aRefusedFacebookHandOffStopsThePatchBeforeTheCloneSitesChange() {
        val katanaClone = "com.facebook.katana.morphe"
        // No hand-off left to move, or a clone that takes the Facebook clone's own name.
        for ((newPackage, handOffs) in listOf(COPY to emptyList<Pair<MutableMethod, Int>>(), katanaClone to listOf(broadcastSender() to 0))) {
            val lookup = backupLookup()
            val check = attachmentCheck()
            val sender = broadcastSender()
            val before = listOf(lookup, check, sender).map { it.code() }
            assertFailsWith<PatchException> {
                applyCloneCode(lookup, check, newPackage, listOf(sender to 1), emptySet(), emptyList(), katanaClone) { handOffs }
            }
            assertEquals(before, listOf(lookup, check, sender).map { it.code() }, newPackage)
        }
        // The regular Facebook app keeps its name everywhere, so its hand-offs aren't even looked for.
        applyCloneCode(backupLookup(), attachmentCheck(), COPY, emptyList(), emptySet(), emptyList(), FACEBOOK_PACKAGE) { error("looked for hand-offs") }
    }

    @Test fun aHandOffAfterTheLookupSiteMovesWhereItWasFound() {
        val katanaClone = "com.facebook.katana.morphe"
        // A hand-off in the lookup's own method, after the instruction the clone lookup adds.
        val body = LOOKUP_BODY.replace("return-void", "const-string v2, \"$FACEBOOK_PACKAGE\"\ninvoke-virtual {v4, v2}, $SET_PACKAGE\nreturn-void")
        assertNotEquals(LOOKUP_BODY, body)
        val lookup = backupLookup(body)
        val handOff = lookup.code().indexOfFirst { (it as? ReferenceInstruction)?.reference.let { ref -> ref is StringReference && ref.string == FACEBOOK_PACKAGE } }
        val size = lookup.code().size
        applyCloneCode(lookup, attachmentCheck(), COPY, emptyList(), emptySet(), emptyList(), katanaClone) { listOf(lookup to handOff) }
        val strings = lookup.code().mapNotNull { ((it as? ReferenceInstruction)?.reference as? StringReference)?.string }
        assertEquals(size + 1, lookup.code().size)
        assertEquals(1, strings.count { it == katanaClone })
        assertFalse(FACEBOOK_PACKAGE in strings)
        assertEquals(2 to katanaClone, lookup.loads(handOff + 1))
    }

    @Test fun eachBuildFamilyHasItsOwnPinnedSites() {
        val families = MessengerTarget.VERSION_CODES.map { expectedCloneSitesFor(it.toString()) }.toSet()
        // 591's 17 arm64 builds have four families between them, and its six armv7 builds two.
        assertEquals(6, families.size)
        assertTrue(families.all { it.size == 7 && it.count { id -> '@' in id } == 5 })
        assertEquals(setOf("LX/acC;-><init>()V", "LX/4X8;$ATTACHMENT_CHECK", "LX/3IB;->A00(Landroid/content/Intent;Landroid/content/Context;)V@1",
            "LX/4y6;->A04(Landroid/os/Bundle;)LX/57A;@230", "LX/4y6;->A04(Landroid/os/Bundle;)LX/57A;@328",
            "LX/Lwd;->onClick(Landroid/view/View;)V@68", "LX/Lwt;->onClick(Landroid/view/View;)V@67"), expectedCloneSitesFor("348119500"))
        assertEquals(setOf("LX/eDi;-><init>()V", "LX/4Ze;$ATTACHMENT_CHECK", "LX/3Ik;->A00(Landroid/content/Intent;Landroid/content/Context;)V@1",
            "LX/50c;->A05(Landroid/os/Bundle;)LX/59M;@189", "LX/50c;->A05(Landroid/os/Bundle;)LX/59M;@287",
            "LX/LXs;->onClick(Landroid/view/View;)V@105", "LX/bH3;->onClick(Landroid/view/View;)V@100"), expectedCloneSitesFor("348119478"))
        // 590's builds and an older release's are refused.
        assertFailsWith<PatchException> { expectedCloneSitesFor("348023504") }
        assertFailsWith<PatchException> { expectedCloneSitesFor("346611999") }
    }

    @Test fun theManifestMovesOnlyWhenACloneIsRequestedAndAfterSettingsAreAdded(@TempDir temporary: Path) {
        val extension = lifecycleExtension()
        val request = patch(description = "Request a test clone") {
            dependsOn(cloneResources)
            execute { requestClone(COPY, "Copy") }
        }
        val permissions = """
            <permission android:name="com.facebook.orca.provider.ACCESS" android:protectionLevel="signature"/>
            <permission android:name="app.hushfacebook.receiver.permission.ACCESS" android:protectionLevel="signature"/>
            <uses-permission android:name="com.facebook.orca.provider.ACCESS"/>
        """.trimIndent()
        val components = """
            <provider android:name="stock.Messages" android:authorities="com.facebook.orca.messages" android:exported="false"
                android:permission="com.facebook.orca.provider.ACCESS"/>
            <receiver android:name="stock.Push" android:exported="true">
              <intent-filter><action android:name="com.google.android.c2dm.intent.RECEIVE"/>
                <category android:name="com.facebook.orca"/></intent-filter>
            </receiver>
        """.trimIndent()
        for ((name, selection) in listOf<Pair<String, Set<Patch>>>("off" to setOf(menuSettingsPatch), "on" to setOf(menuSettingsPatch, request))) {
            val owner = if (name == "on") COPY else "com.facebook.orca"
            val apk = lifecycleApk(temporary.resolve("input-$name"), lifecycleClasses(), permissions, components)
            withLifecycleExtension(extension) { _ ->
                Patcher(PatcherConfig(apk, temporary.resolve("patcher-$name").toFile())).use { patcher ->
                    patcher += selection
                    val results = collectLifecycle(patcher)
                    assertEquals(selection, results.map { it.patch }.toSet(), name)
                    for (result in results) assertNull(result.exception, "$name: ${result.exception?.stackTraceToString()}")
                    val resources = PatcherContext::class.java.getMethod("getResourceContext\$morphe_patcher")
                        .invoke(patcher.context) as ResourcePatchContext
                    resources.document("AndroidManifest.xml").use { manifest ->
                        assertEquals(owner, manifest.documentElement.getAttribute("package"), name)
                        assertEquals(listOf("$owner.messages", owner + SETTINGS_AUTHORITY_SUFFIX), manifest.authorities(), name)
                        assertEquals(listOf("$owner.provider.ACCESS", "app.hushfacebook.receiver.permission.ACCESS"),
                            manifest.elements("permission").map { it.getAttribute("android:name") }, name)
                        assertEquals("$owner.provider.ACCESS", manifest.named("provider", "stock.Messages").getAttribute("android:permission"), name)
                        assertEquals(owner, manifest.named("receiver", "stock.Push").getElementsByTagName("category")
                            .let { (it.item(0) as Element).getAttribute("android:name") }, name)
                        assertEquals(if (name == "on") "$COPY.app.hushmessenger.settings" else "app.hushmessenger.settings",
                            manifest.named("activity", "app.hushmessenger.extension.SettingsActivity").getAttribute("android:taskAffinity"), name)
                    }
                    resources.document("res/xml/stock_shortcuts.xml").use { shortcuts ->
                        assertEquals(listOf(owner), shortcuts.elements("intent").map { it.getAttribute("android:targetPackage") }, name)
                    }
                    val output = patcher.get()
                    // The written DEX streams hold the patcher's files open until they're read or closed.
                    output.dexFiles.forEach { it.stream.close() }
                    val built = lifecycleManifest(assertNotNull(output.resources.resourcesApk))
                    assertEquals(owner, built.documentElement.getAttribute("package"), name)
                    assertEquals(listOf("$owner.messages", owner + SETTINGS_AUTHORITY_SUFFIX), built.authorities(), name)
                }
            }
        }
    }

    @Tag("native") @Test fun everyStockBuildHasItsBackupLookupAttachmentCheckAndIntentsToItself() {
        val apks = stockApks()
        val families = mutableSetOf<Set<String>>()
        // The longer method can widen a goto or drop the padding before a switch table, so compare what each
        // instruction does, not which object holds it.
        fun List<com.android.tools.smali.dexlib2.iface.instruction.Instruction>.shape() =
            filter { it.opcode != Opcode.NOP }.map { it.opcode.name.substringBefore('/') }
        for (apk in apks) {
            val code = apk.fileName.toString().substringBeforeLast(".apk").substringAfterLast('-')
            val classes: List<ClassDef> = StockFixtureCache.classes(apk)
            val expected = expectedCloneSitesFor(code)
            val pools = ownNamePoolKeys(classes)
            // Every build keeps Messenger's name under one string pool key. Its inbox click reads it there, and so
            // does the armv7 builds' story link button (arm64's loads the constant).
            assertEquals(1, pools.size, code)
            assertEquals(expected, findCloneSites(classes, pools), code)
            families += expected
            val methods = expected.map { it.substringBefore('@') }.distinct().associateWith { id ->
                MutableMethod(classes.single { it.type == id.substringBefore("->") }.methods.single { it.hookId() == id })
            }
            val (calls, checks) = expected.partition { '@' in it }
            val lookup = methods.getValue(checks.single { it.endsWith("-><init>()V") })
            val check = methods.getValue(checks.single { !it.endsWith("-><init>()V") })
            val sites = calls.map { methods.getValue(it.substringBefore('@')) to it.substringAfter('@').toInt() }
            val loads = sites.map { (method, call) -> method.selfIntentSite(call, pools) }
            // Four calls only send the name. The story link button also checks it's installed and opens its store page.
            assertEquals(listOf(1, 1, 1, 1, 3), sites.zip(loads).map { (site, load) -> site.first.readersOf(load.first, load.second).size }.sorted(), code)
            val (at, register) = lookup.backupLookupSite(pools)
            val before = lookup.code()
            val sitesBefore = sites.map { it.first }.distinct().associateWith { it.code() }
            // Messenger's two push dedup URIs and its provider's match for its own authority.
            val dedupIds = findDedupSites(classes)
            assertEquals(3, dedupIds.size, code)
            val dedupMethods = dedupIds.map { it.substringBefore('@') }.distinct().associateWith { id ->
                MutableMethod(classes.single { it.type == id.substringBefore("->") }.methods.single { it.hookId() == id })
            }
            val dedup = dedupIds.map { dedupMethods.getValue(it.substringBefore('@')) to it.substringAfter('@').toInt() }
            applyCloneSites(lookup, check, CLONE_DEFAULT_PACKAGE, sites, pools, dedup)
            assertTrue(findDedupSites(dedupMethods.values.map { fixtureClass(it.definingClass, listOf(it)) }).isEmpty(), code)
            assertEquals((DEDUP_URIS + DEDUP_AUTHORITY).map { it.replace(DEDUP_AUTHORITY, "$CLONE_DEFAULT_PACKAGE.ClientMessagePushDedupInfoProvider") }.sorted(),
                dedup.map { (method, i) -> method.loads(i).second }.sorted(), code)
            assertEquals(register to "com.facebook.orca", lookup.loads(at), code)
            assertEquals(before.shape(), lookup.code().filterIndexed { i, _ -> i != at }.shape(), code)
            assertEquals(1, check.code().count { (it as? ReferenceInstruction)?.reference.let { r -> r is StringReference && r.string == "$CLONE_DEFAULT_PACKAGE$TAM_SUFFIX" } }, code)
            assertTrue(check.code().none { (it as? ReferenceInstruction)?.reference.let { r -> r is StringReference && r.string == TAM_AUTHORITY } }, code)
            for ((site, load) in sites.zip(loads)) {
                assertEquals(load.second to CLONE_DEFAULT_PACKAGE, site.first.loads(load.first), "$code ${site.first.hookId()}@${site.second}")
            }
            for ((method, old) in sitesBefore) {
                val changed = sites.zip(loads).filter { it.first.first === method }.map { it.second.first }.toSet()
                assertEquals(old.filterIndexed { i, _ -> i !in changed }.shape(), method.code().filterIndexed { i, _ -> i !in changed }.shape(), code)
                // No setPackage call there sends to Messenger any more.
                assertTrue(findCloneSites(listOf(fixtureClass(method.definingClass, listOf(method))), pools).isEmpty(), code)
            }
        }
    }

    @Tag("native") @Test fun everyStockManifestMovesWholeUnderTheDefaultClonePackage() {
        for (apk in stockApks()) {
            val code = apk.fileName.toString().substringBeforeLast(".apk").substringAfterLast('-')
            val manifest = lifecycleManifest(apk.toFile())
            manifest.renameSharedPermissions()
            manifest.addSettingsEntry()
            val original = manifest.authorities()
            val queried = manifest.elements("queries").flatMap { it.getElementsByTagName("provider").let { nodes ->
                (0 until nodes.length).map { (nodes.item(it) as Element).getAttribute("android:authorities") } } }
            val result = manifest.renameForClone(CLONE_DEFAULT_PACKAGE, CLONE_DEFAULT_LABEL)

            val moved = manifest.authorities()
            assertEquals(CLONE_DEFAULT_PACKAGE, manifest.documentElement.getAttribute("package"), code)
            assertEquals(original.size, moved.size, code)
            assertEquals(moved.size, moved.toSet().size, code)
            assertTrue(moved.all { it.startsWith("$CLONE_DEFAULT_PACKAGE.") } && moved.none { it in original }, code)
            assertTrue(CLONE_DEFAULT_PACKAGE + SETTINGS_AUTHORITY_SUFFIX in moved && "$CLONE_DEFAULT_PACKAGE$TAM_SUFFIX" in moved, code)
            assertEquals(queried, manifest.elements("queries").flatMap { it.getElementsByTagName("provider").let { nodes ->
                (0 until nodes.length).map { (nodes.item(it) as Element).getAttribute("android:authorities") } } }, code)
            assertTrue(manifest.elements("permission").all { it.getAttribute("android:name").let { name ->
                name.startsWith("$CLONE_DEFAULT_PACKAGE.") || name.startsWith("app.hushfacebook.") } }, code)
            assertEquals(5, result.permissions.size, code)
            assertTrue(manifest.elements("*").all { element -> element.getAttribute("android:taskAffinity").let {
                (it.isEmpty() || it.startsWith(":") || it.startsWith("$CLONE_DEFAULT_PACKAGE.")) && installableAffinity(it) } }, code)
            assertTrue(result.pushCategories > 0, code)
            assertFalse("com.facebook.orca" in manifest.values(), code)
            val aliases = manifest.elements("activity-alias").filter { it.getAttribute("android:name").startsWith("com.facebook.orca.LauncherAlias") }
            assertEquals(7, aliases.size, code)
            assertTrue(aliases.all { it.getAttribute("android:label") == "@string/$CLONE_LABEL" }, code)
        }
    }

    @Test fun aCopyAnotherPatchRenamedStartsAndKeepsItsOwnAttachmentsAndMutes() {
        val lookup = backupLookup()
        val check = attachmentCheck()
        val uris = dedupUris()
        val matcher = dedupMatcher()
        val lookupBefore = lookup.code()
        val checkBefore = check.code()
        val urisBefore = uris.code()
        val matcherBefore = matcher.code()
        assertEquals(RENAMED_PATCH_NAME, renamedCopyPatch.name)
        assertTrue(renamedCopyPatch.default, "A renamed copy is broken without it, so there's nothing to switch on")
        assertEquals(5, applyRunningNames(lookup, check, listOf(uris to 4, uris to 8, matcher to 8)))

        // Messenger's own name stays in the lookup, since any other name throws and holds the copy on its loading screen.
        assertEquals(Opcode.CONST_STRING_JUMBO, lookup.code()[5].opcode)
        assertEquals(7 to "com.facebook.orca", lookup.loads(5))
        assertEquals(lookupBefore.take(5), lookup.code().take(5))
        assertEquals(lookupBefore.drop(5), lookup.code().drop(6))
        // Attachments, muted chats and friendships name whichever copy is running, which it only knows once it runs.
        assertEquals(Opcode.SGET_OBJECT, check.code()[6].opcode)
        assertEquals(0 to RUNNING_NAMES.getValue(TAM_AUTHORITY), check.reads(6))
        assertEquals(checkBefore.size, check.code().size)
        assertEquals(checkBefore.filterIndexed { i, _ -> i != 6 }, check.code().filterIndexed { i, _ -> i != 6 })
        assertEquals(1 to RUNNING_NAMES.getValue(DEDUP_URIS[0]), uris.reads(4))
        assertEquals(1 to RUNNING_NAMES.getValue(DEDUP_URIS[1]), uris.reads(8))
        assertEquals(2 to RUNNING_NAMES.getValue(DEDUP_AUTHORITY), matcher.reads(8))
        // The Facebook app's URI and authority stay, and nothing else moves.
        assertEquals(urisBefore.filterIndexed { i, _ -> i != 4 && i != 8 }, uris.code().filterIndexed { i, _ -> i != 4 && i != 8 })
        assertEquals(matcherBefore.filterIndexed { i, _ -> i != 8 }, matcher.code().filterIndexed { i, _ -> i != 8 })
        // Nothing is left for a second run of the patch to change.
        assertTrue(findDedupSites(listOf(fixtureClass("LX/6TB;", listOf(uris)), fixtureClass(DEDUP_PROVIDER, listOf(matcher)))).isEmpty())
        assertEquals(0, applyRunningNames(lookup, check))
    }

    // Finalize finds the string pools and the dedup sites through Morphe's index of every class's strings, so it reads
    // only the classes that load one of those names, whether or not anything renamed the copy, and changes the same five
    // sites a scan of every class did.
    @Test fun aRenamedCopyIsKeptWorkingWithoutReadingEveryClass(@TempDir temporary: Path) {
        val sites = expectedCloneSitesFor(LIFECYCLE_VERSION_CODE.toString()).filterNot { '@' in it }
        val lookupId = sites.single { it.endsWith("-><init>()V") }
        val checkId = sites.single { it.endsWith(ATTACHMENT_CHECK) }
        val lookup = fixtureMethod(lookupId, LOOKUP_BODY, 9, AccessFlags.PUBLIC.value or AccessFlags.CONSTRUCTOR.value)
        val check = fixtureMethod(checkId, CHECK_BODY, 3, AccessFlags.PUBLIC.value or AccessFlags.STATIC.value or AccessFlags.FINAL.value)
        val probe = CountedClass(fixtureClass("LX/Probe;", listOf(fixtureMethod("LX/Probe;->A00()V", "return-void", 1))))
        val classes = listOf(fixtureClass(lookup.definingClass, listOf(lookup)), fixtureClass(check.definingClass, listOf(check)),
            fixtureClass("LX/6TB;", listOf(dedupUris())), fixtureClass(DEDUP_PROVIDER, listOf(dedupMatcher())),
            fixtureClass("LX/000;", listOf(stringPool())), probe)
        withPatcherContext(lifecycleApk(temporary.resolve("input"), classes), temporary.resolve("work")) { _, context ->
            context.useClasses(classes.toSet())
            // Morphe indexes every class's strings as it reads the app, before any patch runs.
            context.classDefByStrings(MessengerTarget.PACKAGE)
            probe.reset()
            renamedCopyPatch.finalize(context)
            assertEquals(0, probe.listed + probe.codeReads, "finalize read every class")
            fun method(id: String) = context.classDefBy(id.substringBefore("->")).methods.single { it.hookId() == id } as MutableMethod
            assertEquals(Opcode.CONST_STRING_JUMBO, method(lookupId).code()[5].opcode)
            assertEquals(7 to "com.facebook.orca", method(lookupId).loads(5))
            assertEquals(0 to RUNNING_NAMES.getValue(TAM_AUTHORITY), method(checkId).reads(6))
            assertEquals(1 to RUNNING_NAMES.getValue(DEDUP_URIS[0]), method(DEDUP_URIS_OWNER).reads(4))
            assertEquals(1 to RUNNING_NAMES.getValue(DEDUP_URIS[1]), method(DEDUP_URIS_OWNER).reads(8))
            assertEquals(2 to RUNNING_NAMES.getValue(DEDUP_AUTHORITY), method(DEDUP_MATCHER).reads(8))
        }
    }

    // The extension builds each copy's names out of these same strings. Pointing its own static initializer at the
    // fields it was still filling in left every name null, and Messenger crashed on launch the first time it read one.
    @Test fun theExtensionsOwnNamesAreNotDedupSites() {
        val compat = dedupUris(id = "Lapp/hushmessenger/extension/CloneCompat;-><clinit>()V")
        val classes = listOf(fixtureClass("LX/6TB;", listOf(dedupUris())), fixtureClass(DEDUP_PROVIDER, listOf(dedupMatcher())),
            fixtureClass("Lapp/hushmessenger/extension/CloneCompat;", listOf(compat)))
        assertEquals(setOf("$DEDUP_URIS_OWNER@4", "$DEDUP_URIS_OWNER@8", "$DEDUP_MATCHER@8"), findDedupSites(classes))
    }

    @Test fun whatCloneInstallAlreadyPinnedIsLeftAsItIs() {
        val lookup = backupLookup()
        val check = attachmentCheck()
        val uris = dedupUris()
        val matcher = dedupMatcher()
        applyCloneSites(lookup, check, COPY, dedup = listOf(uris to 4, uris to 8, matcher to 8))
        val methods = listOf(lookup, check, uris, matcher)
        val before = methods.map { it.code() }
        // Clone install wrote the name it chose into all four while patching, so there's nothing here to name again.
        assertTrue(findDedupSites(listOf(fixtureClass("LX/6TB;", listOf(uris)), fixtureClass(DEDUP_PROVIDER, listOf(matcher)))).isEmpty())
        assertEquals(0, applyRunningNames(lookup, check))
        assertEquals(before, methods.map { it.code() })
    }

    @Tag("native") @Test fun everyStockBuildKeepsWorkingUnderAnotherPatchsName() {
        // opcode-name-ok: the mnemonic without its suffix, since a longer method can widen a goto or drop padding.
        fun List<com.android.tools.smali.dexlib2.iface.instruction.Instruction>.shape() =
            filter { it.opcode != Opcode.NOP }.map { it.opcode.name.substringBefore('/') } // opcode-name-ok
        for (apk in stockApks()) {
            val code = apk.fileName.toString().substringBeforeLast(".apk").substringAfterLast('-')
            val classes: List<ClassDef> = StockFixtureCache.classes(apk)
            val pools = ownNamePoolKeys(classes)
            fun method(id: String) =
                MutableMethod(classes.single { it.type == id.substringBefore("->") }.methods.single { it.hookId() == id })
            val checks = expectedCloneSitesFor(code).filterNot { '@' in it }
            val lookup = method(checks.single { it.endsWith("-><init>()V") })
            val check = method(checks.single { it.endsWith(ATTACHMENT_CHECK) })
            val dedupIds = findDedupSites(classes)
            assertEquals(3, dedupIds.size, code)
            val dedupMethods = dedupIds.map { it.substringBefore('@') }.distinct().associateWith { method(it) }
            val dedup = dedupIds.map { dedupMethods.getValue(it.substringBefore('@')) to it.substringAfter('@').toInt() }
            val (at, register) = lookup.backupLookupSite(pools)
            val before = lookup.code()
            val checkBefore = check.code()
            assertEquals(5, applyRunningNames(lookup, check, dedup, pools), code)

            assertEquals(register to "com.facebook.orca", lookup.loads(at), code)
            assertEquals(before.shape(), lookup.code().filterIndexed { i, _ -> i != at }.shape(), code)
            assertEquals(checkBefore.size, check.code().size, code)
            assertTrue(check.code().none { (it as? ReferenceInstruction)?.reference.let { r -> r is StringReference && r.string == TAM_AUTHORITY } }, code)
            assertEquals(1, check.code().count { (it as? ReferenceInstruction)?.reference?.toString() == RUNNING_NAMES.getValue(TAM_AUTHORITY) }, code)
            assertTrue(findDedupSites(dedupMethods.values.map { fixtureClass(it.definingClass, listOf(it)) }).isEmpty(), code)
            assertEquals(listOf(RUNNING_NAMES.getValue(DEDUP_AUTHORITY), RUNNING_NAMES.getValue(DEDUP_URIS[0]),
                RUNNING_NAMES.getValue(DEDUP_URIS[1])).sorted(), dedup.map { (method, i) -> method.reads(i).second }.sorted(), code)
        }
    }

    private fun stockApks(): List<Path> = stockApksByCode().values.toList()
}
