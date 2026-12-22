package dev.vtsal.blinkitlit.patches

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.SupportedAbi
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import org.w3c.dom.Element

private const val APP = "Lcom/blinkit/BlinkitApplication;"
private const val ICON = "Lcom/blinkit/consumerapp/appicon/a;"
private const val EXT = "Ldev/vtsal/blinkitlit/extension/"
private const val NS = "http://schemas.android.com/apk/res/android"
private object GalleryAssets {
    val names = listOf("midnight", "grocery", "rose", "festive",
        "emerald_speed", "electric_black", "winking_b", "wordmark_3d", "emerald_glow")
    private val backgrounds = listOf("#121216", "#FFCF00", "#E4BEB3", "#19100C",
        "#00371C", "#000000", "#FFE000", "#003F24", "#001F0C")
    private fun copyAsset(sourcePath: String, targetPath: String) {
        checkNotNull(GalleryAssets::class.java.getResourceAsStream(sourcePath)) {
            "Missing approved icon artwork: $sourcePath"
        }.use { source ->
            val dest = resourceFile(targetPath, copy = false)
            dest.parentFile?.mkdirs()
            dest.outputStream().use { source.copyTo(it) }
        }
    }
    private fun writeResource(path: String, contents: String) {
        val dest = resourceFile(path, copy = false)
        dest.parentFile?.mkdirs()
        dest.writeText(contents, Charsets.UTF_8)
    }
    fun install() {
        // Use file-based drawable backgrounds rather than new values declarations.
        // The 2.8.2 resource ID processor enumerates every file-based drawable,
        // including when the encoder falls back to a full resource-table rebuild.
        check(names.size == backgrounds.size && names.distinct().size == names.size)
        names.zip(backgrounds).forEach { (name, color) ->
            writeResource("res/drawable/community_icon_${name}_bg.xml", """
                <shape xmlns:android="http://schemas.android.com/apk/res/android"
                    android:shape="rectangle">
                    <solid android:color="$color" />
                </shape>
            """.trimIndent())
            // Legacy fallback keeps the original approved image. Android 26+ uses the
            // optimized, border-free layer with the launcher-provided adaptive mask.
            copyAsset("/blinkit/icons/$name.webp", "res/drawable-nodpi/community_icon_$name.webp")
            copyAsset("/blinkit/adaptive/$name.webp", "res/drawable-nodpi/community_icon_${name}_layer.webp")
            writeResource("res/drawable-anydpi-v26/community_icon_$name.xml", """
                <adaptive-icon xmlns:android="http://schemas.android.com/apk/res/android">
                    <background android:drawable="@drawable/community_icon_${name}_bg" />
                    <foreground android:drawable="@drawable/community_icon_${name}_layer" />
                </adaptive-icon>
            """.trimIndent())
        }
    }
}
// Independent, simple M outline inspired by the shape of the Morphe mark.
// Do not include the copyrighted official vector or imply official endorsement.
private object ProfileEntryAssets {
    fun install() {
        val logo = "M3.5,20 L3.5,5.8 C3.5,3.3 6.4,3 8.1,5.1 L10.1,8.3 Q12,11.2 13.9,8.3 L15.9,5.1 C17.6,3 20.5,3.3 20.5,5.8 L20.5,20"
        val arrow = "M9,5 L15,12 L9,19"
        for ((theme, ink, secondary) in listOf(Triple("dark","#F2F2F2","#AAAAB4"),Triple("light","#242424","#777777"))) {
            for ((name,path,color) in listOf(Triple("m_outline",logo,ink),Triple("chevron",arrow,secondary))) {
                val size = if (name == "chevron") 16 else 24
                val dest=resourceFile("res/drawable/community_profile_${name}_${theme}.xml",copy=false)
                dest.parentFile?.mkdirs()
                dest.writeText("""
                    <vector xmlns:android="http://schemas.android.com/apk/res/android"
                        android:width="${size}dp" android:height="${size}dp"
                        android:viewportWidth="24" android:viewportHeight="24">
                        <path android:fillColor="#00000000" android:strokeColor="$color"
                            android:strokeWidth="1.8" android:strokeLineCap="round" android:strokeLineJoin="round"
                            android:pathData="$path"/>
                    </vector>
                """.trimIndent(),Charsets.UTF_8)
            }
        }
    }
}
private const val PKG = "com.grofers.customerapp.lit"
private val target = Compatibility(
    name = "Blinkit Lit", packageName = PKG, apkFileType = ApkFileType.APK,
    appIconColor = 0xF8CB46, targets = listOf(AppTarget(version = "18.45.1",
        versionCodes = mapOf(SupportedAbi.ARM64_V8A to 280180451), isExperimental = false))
)
private object ApplicationCreate : Fingerprint(definingClass = APP, name = "onCreate", parameters = emptyList(), returnType = "V")
private const val PROFILE = "Lcom/blinkit/consumerapp/ui/screens/profile/views/"
private object LegacyProfile : Fingerprint(definingClass = PROFILE + "ProfileActivity;", name = "D0",
    parameters = listOf("Landroid/os/Bundle;"), returnType = "V")
private const val PAGE = "Lcom/blinkit/commonwidgetized/compose/models/page/response/CwPageResponseV2;"
private const val RESPONSE = "Lcom/blinkit/commonwidgetized/compose/models/response/CwResponseV2;"
private const val DEEPLINK = "Lcom/blinkit/commons/ui/base/action/blinkitaction/models/BlinkitDeeplinkActionData;"
private object ProfileTransformer : Fingerprint(
    definingClass = "Lcom/blinkit/quickdelivery/compose/pagetransformer/transformers/profile/d;",
    name = "a", parameters = listOf(PAGE), returnType = PAGE
)
private object ProfileClick : Fingerprint(
    definingClass = "Lcom/blinkit/quickdelivery/base/action/i;",
    name = "e", parameters = listOf("Landroid/content/Context;", DEEPLINK), returnType = "V"
)
private object ProfileFragment : Fingerprint(definingClass = PROFILE + "ProfileFragment;", name = "i3",
    parameters = emptyList(), returnType = "V")
private object ReconcileIcons : Fingerprint(definingClass = ICON, name = "c", parameters = listOf("Landroid/content/Context;"), returnType = "V")
private object SwitchIcons : Fingerprint(definingClass = ICON, name = "e", parameters = listOf("Landroid/content/Context;"), returnType = "V")

internal fun installCallback(className: String) {
    val m = ApplicationCreate.method
    check(m.accessFlags == 17 && m.implementation?.registerCount == 1)
    val first = checkNotNull(m.implementation).instructions.first()
    val call = (first as? ReferenceInstruction)?.reference as? MethodReference
    check(first.opcode == Opcode.INVOKE_VIRTUAL && call?.definingClass == APP && call.name == "f" && call.parameterTypes.isEmpty() && call.returnType == "V")
    // Application initialization remains first, independent callbacks may share this insertion point.
    m.addInstructions(1, "invoke-static {p0}, $EXT$className;->install(Landroid/app/Application;)V")
}

@Suppress("unused")
val prefer120Hz = patch(
    name = "Force highest refresh rate (Lit)",
    description = "Requests the highest supported refresh rate, up to 120 Hz.",
    default = true
) {
    compatibleWith(target)
    extendWith("extensions/extension.mpe")
    execute {
        document("AndroidManifest.xml").use { markInstalled(it, "refresh") }
        installCallback("RefreshPreference")
    }
}

@Suppress("unused")
val inAppIconPicker = patch(
    name = "In-app patch settings (Lit)",
    description = "Adds Patches Settings to your profile to manage supported features.",
    default = true
) {
    compatibleWith(target)
    extendWith("extensions/extension.mpe")
    execute {
        document("AndroidManifest.xml").use { markInstalled(it, "settings") }
        GalleryAssets.install()
        ProfileEntryAssets.install()
        listOf("enter" to """
            <set xmlns:android="http://schemas.android.com/apk/res/android" android:duration="240" android:interpolator="@android:anim/decelerate_interpolator">
                <translate android:fromXDelta="12%p" android:toXDelta="0%p"/>
                <alpha android:fromAlpha="0.65" android:toAlpha="1.0"/>
            </set>
        """, "profile_exit" to """
            <translate xmlns:android="http://schemas.android.com/apk/res/android"
                android:duration="220" android:interpolator="@android:anim/accelerate_decelerate_interpolator"
                android:fromXDelta="0%p" android:toXDelta="100%p"/>
        """).forEach { (name, xml) ->
            val dest = resourceFile(if (name == "profile_exit") "res/anim/community_profile_exit.xml" else "res/anim/community_screen_$name.xml", copy = false)
            dest.parentFile?.mkdirs()
            dest.writeText(xml.trimIndent(), Charsets.UTF_8)
        }
        val legacy = LegacyProfile.method
        val fragment = ProfileFragment.method
        check(legacy.accessFlags == 17 && legacy.implementation?.registerCount == 9)
        check(fragment.accessFlags == 17 && fragment.implementation?.registerCount == 1)
        listOf(legacy to "D0").forEach { (m, name) ->
            val first = checkNotNull(m.implementation).instructions.first()
            val ref = (first as? ReferenceInstruction)?.reference as? MethodReference
            check(first.opcode == Opcode.INVOKE_SUPER && ref?.name == name && ref.parameterTypes.map { it.toString() } == listOf("Landroid/os/Bundle;"))
        }
        val fragmentCode = checkNotNull(fragment.implementation).instructions.toList()
        check(fragmentCode.size == 3 && fragmentCode.last().opcode == Opcode.RETURN_VOID)
        val fragmentCall = (fragmentCode[1] as? ReferenceInstruction)?.reference as? MethodReference
        check(fragmentCall?.definingClass == PROFILE + "ProfileFragment;" && fragmentCall.name == "b4")
        val transformer = ProfileTransformer.method
        check(transformer.accessFlags == 17 && transformer.implementation?.registerCount == 39)
        val code = checkNotNull(transformer.implementation).instructions.toList()
        val sites = code.withIndex().filter { (i, ins) ->
            val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference
            val range = ins as? RegisterRangeInstruction
            val prev = code.getOrNull(i - 1)
            ins.opcode == Opcode.INVOKE_DIRECT_RANGE && ref?.definingClass == RESPONSE &&
                ref.name == "<init>" && ref.parameterTypes.firstOrNull()?.toString() == "Ljava/util/ArrayList;" &&
                range?.startRegister == 18 && range.registerCount == 8 &&
                prev?.opcode == Opcode.NEW_INSTANCE && (prev as? OneRegisterInstruction)?.registerA == 18 &&
                ((prev as? ReferenceInstruction)?.reference as? TypeReference)?.type == RESPONSE
        }
        check(sites.size == 1) { "Expected one native profile list assembly, found ${sites.size}" }
        val click = ProfileClick.method
        check(click.accessFlags == 9 && click.implementation?.registerCount == 30)
        val clickCode = checkNotNull(click.implementation).instructions.toList()
        val getter = (clickCode.getOrNull(1) as? ReferenceInstruction)?.reference as? MethodReference
        check(getter?.definingClass == DEEPLINK && getter.name == "e" && getter.returnType == "Ljava/lang/String;")
        val reconcile = ReconcileIcons.method
        val switch = SwitchIcons.method
        check(reconcile.accessFlags == 9 && reconcile.implementation?.registerCount == 13)
        check(switch.accessFlags == 9 && switch.implementation?.registerCount == 8)
        document("AndroidManifest.xml").use { manifest ->
            val apps = manifest.getElementsByTagName("application")
            check(apps.length == 1 && manifest.documentElement.getAttribute("package") == PKG)
            val app = apps.item(0) as Element
            val aliases = app.getElementsByTagName("activity-alias")
            val originals = (0 until aliases.length).map { aliases.item(it) as Element }
            // The exact 18.45.1 Lit manifest has Christmas instead of Diwali.
            val stock = setOf("com.grofers.customerapp.DEFAULT", "com.grofers.customerapp.HFS", "com.grofers.customerapp.CHRISTMAS")
            check(originals.filter { it.getAttributeNS(NS, "name") in stock }.map { it.getAttributeNS(NS, "name") }.toSet() == stock) { "Expected all three 18.45.1 official launcher aliases" }
            val home = "com.blinkit.home.HomeActivity"
            check(originals.filter { it.getAttributeNS(NS, "name") in stock }.all { it.getAttributeNS(NS, "targetActivity") == home })
            val settings = manifest.createElement("activity")
            settings.setAttributeNS(NS, "android:name", "dev.vtsal.blinkitlit.extension.PatchSettingsActivity")
            settings.setAttributeNS(NS, "android:exported", "false")
            settings.setAttributeNS(NS, "android:label", "Patches Settings")
            settings.setAttributeNS(NS, "android:theme", "@android:style/Theme.Material.NoActionBar")
            app.appendChild(settings)
            // Add only the approved community icons; keep all official aliases intact.
            val gallery = GalleryAssets.names.map { "PATCH_" + it.uppercase(java.util.Locale.ROOT) to "@drawable/community_icon_$it" }
            gallery.forEach { (id, iconResource) ->
                check(originals.none { it.getAttributeNS(NS, "name") == "$PKG.$id" })
                val alias = manifest.createElement("activity-alias")
                alias.setAttributeNS(NS, "android:name", "$PKG.$id")
                alias.setAttributeNS(NS, "android:targetActivity", home)
                alias.setAttributeNS(NS, "android:enabled", "false")
                alias.setAttributeNS(NS, "android:exported", "true")
                // Inherit the original Blinkit application label.
                alias.setAttributeNS(NS, "android:icon", iconResource)
                alias.setAttributeNS(NS, "android:roundIcon", iconResource)
                val filter = manifest.createElement("intent-filter")
                val action = manifest.createElement("action")
                action.setAttributeNS(NS, "android:name", "android.intent.action.MAIN")
                val category = manifest.createElement("category")
                category.setAttributeNS(NS, "android:name", "android.intent.category.LAUNCHER")
                filter.appendChild(action)
                filter.appendChild(category)
                alias.appendChild(filter)
                app.appendChild(alias)
            }
        }
        // Prevent the two verified stock icon-management routines from undoing an explicit user choice.
        // When no manual choice is stored, preserve original behavior.
        val guard = """
            invoke-static {p0}, ${EXT}ProfileIconPicker;->hasManualChoice(Landroid/content/Context;)Z
            move-result v0
            if-eqz v0, :stock_icon
            return-void
            :stock_icon
            nop
        """.trimIndent()
        reconcile.addInstructions(0, guard)
        switch.addInstructions(0, guard)
        // p0 is still the activity immediately after the verified super call.
        legacy.addInstructions(1, "invoke-static {p0}, ${EXT}ProfileSettingsEntry;->schedule(Landroid/app/Activity;)V")
        // Insert a local native component before CwResponseV2 construction.
        transformer.addInstructions(sites.single().index - 1, """
            invoke-static/range {v19 .. v19}, ${EXT}NativeProfileSettings;->insert(Ljava/util/List;)V
        """.trimIndent())
        // Consume only the exact local settings marker; every other deeplink is untouched.
        click.addInstructions(0, """
            invoke-static/range {p0 .. p1}, ${EXT}NativeProfileSettings;->handle(Landroid/content/Context;Ljava/lang/Object;)Z
            move-result v0
            if-eqz v0, :stock_link
            return-void
            :stock_link
            nop
        """.trimIndent())
        // Legacy fragment may be hosted elsewhere. Its exact view is used, never a global overlay.
        fragment.addInstructions(2, """
            invoke-static {p0}, ${EXT}ProfileSettingsEntry;->attachFragment(Ljava/lang/Object;)V
        """.trimIndent())
        installCallback("ProfileSettingsEntry")
    }
}
