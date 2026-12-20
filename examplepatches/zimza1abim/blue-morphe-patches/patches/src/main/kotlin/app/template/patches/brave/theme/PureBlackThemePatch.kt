package app.template.patches.brave.theme

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.template.patches.brave.ANDROID_NS
import app.template.patches.brave.addStrings
import app.template.patches.brave.appearanceSettingsPath
import app.template.patches.brave.braveCompatibility
import app.template.patches.brave.ensureActivity
import app.template.patches.brave.setAppearanceSummary
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import java.io.File
import kotlin.math.max
import kotlin.math.min

private const val RUNTIME = "Lapp/fontism/extension/brave/BravePureBlack;"
private const val SETTINGS_ACTIVITY = "app.fontism.extension.brave.BraveThemeSettingsActivity"
private const val RESTART_ACTIVITY = "app.fontism.extension.brave.BraveRestartActivity"
private const val PREFERENCE_KEY = "fontism_pure_black"
private const val ICON_NAME = "fontism_pure_black"
private const val SURFACES = "fontism_pure_black_surfaces"
private const val ACCENTS = "fontism_pure_black_accents"

/** Line-art circle with a filled half, in the weight of Brave's Appearance icons. */
private val ICON_XML = """
    <?xml version="1.0" encoding="utf-8"?>
    <vector xmlns:android="http://schemas.android.com/apk/res/android"
        android:width="24dp"
        android:height="24dp"
        android:viewportWidth="24"
        android:viewportHeight="24"
        android:tint="?android:attr/colorControlNormal">
        <path
            android:pathData="M12,3.6 A8.4,8.4 0 1,1 12,20.4 A8.4,8.4 0 1,1 12,3.6 Z"
            android:strokeColor="#FF000000"
            android:strokeWidth="1.8"
            android:fillColor="#00000000" />
        <path
            android:pathData="M12,3.6 A8.4,8.4 0 0,1 12,20.4 Z"
            android:fillColor="#FF000000" />
    </vector>
""".trimIndent()

private val COLOR = Regex("""<color name="([^"]+)">([^<]+)</color>""")
private val HEX = Regex("#([0-9a-fA-F]{6}|[0-9a-fA-F]{8})")

/**
 * Lists the colour resources the theme recolours. Brave's resource names are obfuscated, so
 * they are chosen by the value each one has in dark mode: opaque, near-neutral surfaces up to
 * #3c3c3c (dividers and text stay), Brave's blue-violet accent tones, and the Android 12+
 * system palette tokens for surfaces and primary.
 */
private val pureBlackResourcePatch = resourcePatch {
    execute {
        decode("res/values")
        decode("res/values-night")
        fun colors(path: String): Map<String, String> {
            val file = get(path)
            if (!file.isFile) return emptyMap()
            return COLOR.findAll(file.readText()).associate { it.groupValues[1] to it.groupValues[2].trim() }
        }
        val day = colors("res/values/colors.xml")
        val night = colors("res/values-night/colors.xml")
        fun nightValue(name: String, depth: Int = 0): String? {
            val value = night[name] ?: day[name] ?: return null
            if (value.startsWith("@color/") && depth < 12) return nightValue(value.removePrefix("@color/"), depth + 1)
            return value.takeIf { HEX.matches(it) }
        }

        val surfaces = mutableListOf<String>()
        val accents = mutableListOf<String>()
        (day.keys + night.keys).forEach { name ->
            val value = nightValue(name) ?: return@forEach
            val argb = value.removePrefix("#").let { if (it.length == 6) "ff$it" else it }.toLong(16)
            if (argb ushr 24 != 0xffL) return@forEach
            val r = ((argb shr 16) and 0xff).toInt()
            val g = ((argb shr 8) and 0xff).toInt()
            val b = (argb and 0xff).toInt()
            val high = max(r, max(g, b))
            val low = min(r, min(g, b))
            if (high <= 0x3c && high - low <= 0x1c) {
                surfaces += name
                return@forEach
            }
            // Brave's blue-violet accent tones. Dark themes take some of them (#bcc6f3 primary)
            // from values/ only, so both sets count.
            val hsl = hsl(r, g, b)
            if (hsl[0] in 215f..255f && hsl[1] >= 0.45f && hsl[2] in 0.4f..0.86f) accents += name
        }
        // Android 12+ resources point Material's colour tokens at the system palette, which has
        // no value to classify here; pick those by the system colour's name instead.
        val systemSurfaces = Regex(
            "system_(background|surface|surface_dim|surface_container(_lowest|_low|_high|_highest)?)_dark|" +
                "system_neutral[12]_(800|900)",
        )
        val systemAccents = Regex("system_primary_dark|system_accent1_(200|300)")
        listOf("res/values-v31/colors.xml", "res/values-v34/colors.xml", "res/values-v35/colors.xml").forEach { path ->
            decode(path.substringBeforeLast('/'))
            val local = colors(path)
            local.forEach { (name, value) ->
                fun system(value: String, depth: Int = 0): String? = when {
                    value.startsWith("@android:color/") -> value.removePrefix("@android:color/")
                    value.startsWith("@color/") && depth < 12 ->
                        (local[value.removePrefix("@color/")] ?: day[value.removePrefix("@color/")])
                            ?.let { system(it, depth + 1) }
                    else -> null
                }
                val source = system(value) ?: return@forEach
                when {
                    systemSurfaces.matches(source) -> if (name !in surfaces) surfaces += name
                    systemAccents.matches(source) -> if (name !in accents) accents += name
                }
            }
        }
        if (surfaces.size < 40) throw PatchException("Too few Brave dark surface colours: ${surfaces.size}")
        if (accents.isEmpty()) throw PatchException("Brave accent colours not found")

        document("res/values/arrays.xml").use { document ->
            val root = document.documentElement
            fun array(name: String, items: List<String>) {
                val existing = document.getElementsByTagName("array").let { nodes ->
                    (0 until nodes.length).map { nodes.item(it) }
                        .firstOrNull { it.attributes?.getNamedItem("name")?.nodeValue == name }
                }
                existing?.let(root::removeChild)
                root.appendChild(document.createElement("array").apply {
                    setAttribute("name", name)
                    items.map(::resourceId).sorted().forEach { id ->
                        appendChild(document.createElement("item").apply { textContent = id.toString() })
                    }
                })
            }
            array(SURFACES, surfaces)
            array(ACCENTS, accents)
        }

        val targetPackage = document("AndroidManifest.xml").use { it.documentElement.getAttribute("package") }
        File(get("res"), "drawable").apply { mkdirs() }.resolve("$ICON_NAME.xml").writeText(ICON_XML)
        document(appearanceSettingsPath()).use { preferences ->
            val exists = preferences.getElementsByTagName("Preference").let { nodes ->
                (0 until nodes.length).any { index ->
                    val attributes = nodes.item(index).attributes
                    attributes?.getNamedItemNS(ANDROID_NS, "key")?.nodeValue == PREFERENCE_KEY ||
                        attributes?.getNamedItem("android:key")?.nodeValue == PREFERENCE_KEY
                }
            }
            if (exists) return@use
            val preference = preferences.createElement("Preference").apply {
                setAttributeNS(ANDROID_NS, "android:key", PREFERENCE_KEY)
                setAttributeNS(ANDROID_NS, "android:title", "@string/fontism_dark_colors_title")
                setAttributeNS(ANDROID_NS, "android:icon", "@drawable/$ICON_NAME")
                setAttributeNS(ANDROID_NS, "android:summary", "@string/fontism_off")
                // Brave orders Theme 1 and Dynamic colors 2; this sorts beside them.
                setAttributeNS(ANDROID_NS, "android:order", "2")
            }
            preference.appendChild(preferences.createElement("intent").apply {
                setAttributeNS(ANDROID_NS, "android:action", "android.intent.action.VIEW")
                setAttributeNS(ANDROID_NS, "android:targetPackage", targetPackage)
                setAttributeNS(ANDROID_NS, "android:targetClass", SETTINGS_ACTIVITY)
            })
            preferences.documentElement.appendChild(preference)
        }
        addStrings(
            Triple("fontism_dark_colors_title", "Dark theme colors", "어두운 테마 색상"),
            Triple("fontism_on", "On", "사용"),
            Triple("fontism_off", "Off", "사용 안함"),
        )
        ensureActivity(SETTINGS_ACTIVITY, "@android:style/Theme.Material.Light.NoActionBar")
        ensureActivity(RESTART_ACTIVITY, "@android:style/Theme.Translucent.NoTitleBar", ":font_restart")
    }
}

/** Decoded resource names carry their id: color_0x7f07000e. */
private fun resourceId(name: String): Int {
    val hex = Regex("0x(7f[0-9a-f]{6})$").find(name)?.groupValues?.get(1)
        ?: throw PatchException("Unexpected Brave colour resource name: $name")
    return hex.toLong(16).toInt()
}

private fun hsl(r: Int, g: Int, b: Int): FloatArray {
    val rf = r / 255f
    val gf = g / 255f
    val bf = b / 255f
    val high = max(rf, max(gf, bf))
    val low = min(rf, min(gf, bf))
    val lightness = (high + low) / 2f
    if (high == low) return floatArrayOf(0f, 0f, lightness)
    val delta = high - low
    val saturation = if (lightness > 0.5f) delta / (2f - high - low) else delta / (high + low)
    val hue = when (high) {
        rf -> ((gf - bf) / delta).let { if (it < 0) it + 6f else it }
        gf -> (bf - rf) / delta + 2f
        else -> (rf - gf) / delta + 4f
    } * 60f
    return floatArrayOf(hue, saturation, lightness)
}

@Suppress("unused")
val pureBlackThemePatch = bytecodePatch(
    name = "Brave dark theme colors",
    description = "Adds Settings > Appearance > Dark theme colors: black or custom dark background and accent colors. " +
        "Android 11 or later.",
    default = false,
) {
    compatibleWith(braveCompatibility())
    dependsOn(pureBlackResourcePatch)
    extendWith("extensions/extension.mpe")

    execute {
        // applyThemeOverlays() of Brave's base activity: every activity runs it in onCreate,
        // before inflating views. It is the only ()V method that checks this switch.
        var overlays: Method? = null
        var overlayCount = 0
        // Material's colour resources loader creator: static (Context or ContextThemeWrapper,
        // Map<resId, colour>) -> ResourcesLoader, called by the helper Brave uses for Material You.
        // Chromium 160 takes the activity as a ContextThemeWrapper.
        val creators = mutableMapOf<String, String>()
        classDefForEach { classDef ->
            classDef.methods.forEach { method ->
                val instructions = method.implementation?.instructions ?: return@forEach
                if (method.returnType == "V" && method.parameterTypes.isEmpty() && instructions.any {
                        ((it as? ReferenceInstruction)?.reference as? StringReference)?.string ==
                            "disable-opt-out-edge-to-edge"
                    }
                ) {
                    overlays = method
                    overlayCount++
                }
                instructions.forEach {
                    val reference = (it as? ReferenceInstruction)?.reference as? MethodReference ?: return@forEach
                    val parameters = reference.parameterTypes.map(CharSequence::toString)
                    if (it.opcode == Opcode.INVOKE_STATIC &&
                        reference.returnType == "Landroid/content/res/loader/ResourcesLoader;" &&
                        parameters.size == 2 && parameters[1] == "Ljava/util/Map;" &&
                        parameters[0] in setOf("Landroid/content/Context;", "Landroid/view/ContextThemeWrapper;")
                    ) {
                        creators["${reference.definingClass}->${reference.name}"] = parameters[0]
                    }
                }
            }
        }
        if (overlayCount != 1) throw PatchException("Expected one Brave theme overlay method: $overlayCount")
        if (creators.size != 1) throw PatchException("Expected one colour resources loader creator: ${creators.keys}")
        val creator = creators.keys.single()
        val creatorContext = creators.getValue(creator)
        val overlayMethod = overlays!!

        val target = mutableClassDefBy(overlayMethod.definingClass).methods.single {
            it.name == overlayMethod.name && it.parameterTypes.isEmpty() && it.returnType == "V"
        }
        val implementation = target.implementation!!
        if (implementation.registerCount < 2 || implementation.registerCount > 16) {
            throw PatchException("Unexpected theme overlay register layout")
        }
        // The method starts with `if (supportsDynamicColors() && <dynamic colors pref>())`:
        // the first static ()Z call. The theme turns that pref off for the activity.
        val dynamicCheck = implementation.instructions.withIndex().firstOrNull { (_, instruction) ->
            val reference = (instruction as? ReferenceInstruction)?.reference as? MethodReference
            instruction.opcode == Opcode.INVOKE_STATIC && reference != null &&
                reference.returnType == "Z" && reference.parameterTypes.isEmpty()
        }?.index ?: throw PatchException("Brave dynamic colors check not found")
        val dynamicResult = implementation.instructions.elementAt(dynamicCheck + 1)
        if (dynamicResult.opcode != Opcode.MOVE_RESULT) throw PatchException("Dynamic colors result not found")
        val dynamicRegister = (dynamicResult as OneRegisterInstruction).registerA
        target.addInstructions(
            dynamicCheck + 2,
            """
                invoke-static {p0, v$dynamicRegister}, $RUNTIME->allowDynamicColors(Landroid/app/Activity;Z)Z
                move-result v$dynamicRegister
            """,
        )

        // At the start: branches in this method jump straight to its return, so code placed
        // before the return would be skipped. Resource colours only need to be in place before
        // the activity inflates its views, which happens after this method. The loader is built
        // once per process and shared by every activity.
        target.addInstructions(
            0,
            """
                invoke-static {p0}, $RUNTIME->cachedLoader(Landroid/app/Activity;)Ljava/lang/Object;
                move-result-object v0
                if-nez v0, :pure_black_attach
                invoke-static {p0}, $RUNTIME->colors(Landroid/app/Activity;)Ljava/util/Map;
                move-result-object v0
                if-eqz v0, :pure_black_skip
                invoke-static {p0, v0}, $creator(${creatorContext}Ljava/util/Map;)Landroid/content/res/loader/ResourcesLoader;
                move-result-object v0
                if-eqz v0, :pure_black_skip
                invoke-static {v0}, $RUNTIME->remember(Ljava/lang/Object;)V
                :pure_black_attach
                invoke-static {p0, v0}, $RUNTIME->attach(Landroid/app/Activity;Ljava/lang/Object;)V
                :pure_black_skip
                nop
            """,
        )

        // Material's elevation overlay (ElevationOverlayProvider.compositeOverlay) blends white
        // into surfaces by elevation, which turns black menus and cards grey. Skip it while
        // the theme is active.
        var overlay: Method? = null
        var overlayMatches = 0
        classDefForEach { classDef ->
            classDef.methods.forEach { method ->
                if (method.returnType != "I" || method.parameterTypes.map(CharSequence::toString) != listOf("I", "F")) {
                    return@forEach
                }
                val calls = method.implementation?.instructions?.any {
                    val reference = (it as? ReferenceInstruction)?.reference as? MethodReference
                    reference?.name == "log1p" && reference.definingClass == "Ljava/lang/Math;"
                } ?: false
                if (calls && !AccessFlags.STATIC.isSet(method.accessFlags)) {
                    overlay = method
                    overlayMatches++
                }
            }
        }
        if (overlayMatches != 1) throw PatchException("Expected one elevation overlay method: $overlayMatches")
        val overlayTarget = mutableClassDefBy(overlay!!.definingClass).methods.single {
            it.name == overlay!!.name && it.returnType == "I" && it.parameterTypes.size == 2
        }
        if (overlayTarget.implementation!!.registerCount < 4) throw PatchException("Unexpected overlay registers")
        overlayTarget.addInstructions(
            0,
            """
                invoke-static {}, $RUNTIME->flatSurfaces()Z
                move-result v0
                if-eqz v0, :pure_black_overlay
                return p1
                :pure_black_overlay
                nop
            """,
        )

        setAppearanceSummary(PREFERENCE_KEY, "$RUNTIME->summary()Ljava/lang/String;")
    }
}
