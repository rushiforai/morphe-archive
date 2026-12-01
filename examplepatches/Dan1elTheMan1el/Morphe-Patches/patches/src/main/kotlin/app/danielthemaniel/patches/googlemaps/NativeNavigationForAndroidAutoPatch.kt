// Ported from Dutch App Patches' native Android Auto navigation (JohninNL, GPLv3), as fixed for
// Maps 26.44 in shuili1013/Maps-AA-AnyMode-Morphe and shipped in Homie-7/AA_Max (GPLv3).
package app.danielthemaniel.patches.googlemaps

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import org.w3c.dom.Element

private const val ORIGINAL = "com.google.android.apps.gmm.car.GmmCarProjectionService"
private const val LEGACY_PROVIDER = "com.google.android.apps.gmm.car.projected.service.CarNavigationProviderService"
private const val ADAPTER = "app.danielthemaniel.patches.googlemaps.extension.car.NativeCarService"
private const val ANDROID = "http://schemas.android.com/apk/res/android"

private val nativeNavigationResources = patch {
    execute {
        var descriptor: String? = null
        document("AndroidManifest.xml").use { doc ->
            val root = doc.documentElement
            val application = doc.getElementsByTagName("application").item(0) as Element
            fun elements(tag: String): List<Element> = doc.getElementsByTagName(tag).let { nodes ->
                (0 until nodes.length).map { nodes.item(it) as Element }
            }
            val original = elements("service").singleOrNull { it.getAttributeNS(ANDROID, "name") == ORIGINAL }
                ?: throw PatchException("Maps' original Android Auto service changed")
            val provider = elements("service").singleOrNull { it.getAttributeNS(ANDROID, "name") == LEGACY_PROVIDER }
                ?: throw PatchException("Maps' internal navigation provider changed")
            // The CAL adapter is the external navigation provider. The old Google-private
            // provider must remain available to Maps' own renderer, but external discovery
            // triggers a CAR_SPEED permission preflight that a re-signed client cannot satisfy.
            provider.setAttributeNS(ANDROID, "android:exported", "false")
            val providerFilters = provider.getElementsByTagName("intent-filter").let { nodes ->
                (0 until nodes.length).map { nodes.item(it) as Element }
            }
            for (filter in providerFilters) {
                val categories = filter.getElementsByTagName("category")
                if ((0 until categories.length).any {
                    (categories.item(it) as Element).getAttributeNS(ANDROID, "name") == "com.google.android.car.category.NAVIGATION_PROVIDER"
                }) provider.removeChild(filter)
            }
            if (elements("service").any { it.getAttributeNS(ANDROID, "name") == ADAPTER })
                throw PatchException("Native Maps navigation is already applied")
            val carDescriptor = elements("meta-data").singleOrNull {
                it.parentNode == application && it.getAttributeNS(ANDROID, "name") == "com.google.android.gms.car.application"
            } ?: throw PatchException("Maps' automotive descriptor changed")
            descriptor = carDescriptor.getAttributeNS(ANDROID, "resource").takeIf { it.startsWith("@xml/") }
                ?.removePrefix("@xml/") ?: throw PatchException("Maps' automotive descriptor is not an XML resource")

            // Same process as the original projection controller: the private native connection
            // stays inside the patched Maps UID and never binds stock Maps as a fallback.
            application.appendChild(doc.createElement("service").apply {
                setAttributeNS(ANDROID, "android:name", ADAPTER)
                setAttributeNS(ANDROID, "android:exported", "true")
                setAttributeNS(ANDROID, "android:foregroundServiceType", "location")
                original.getAttributeNS(ANDROID, "process").takeIf(String::isNotEmpty)?.let {
                    setAttributeNS(ANDROID, "android:process", it)
                }
                appendChild(doc.createElement("intent-filter").apply {
                    appendChild(doc.createElement("action").apply { setAttributeNS(ANDROID, "android:name", "androidx.car.app.CarAppService") })
                    appendChild(doc.createElement("category").apply { setAttributeNS(ANDROID, "android:name", "androidx.car.app.category.NAVIGATION") })
                })
                appendChild(doc.createElement("intent-filter").apply {
                    appendChild(doc.createElement("action").apply { setAttributeNS(ANDROID, "android:name", "androidx.car.app.action.NAVIGATE") })
                    appendChild(doc.createElement("category").apply { setAttributeNS(ANDROID, "android:name", "android.intent.category.DEFAULT") })
                    appendChild(doc.createElement("data").apply { setAttributeNS(ANDROID, "android:scheme", "geo") })
                })
            })
            for (permission in listOf("androidx.car.app.NAVIGATION_TEMPLATES", "androidx.car.app.ACCESS_SURFACE")) {
                if (elements("uses-permission").none { it.getAttributeNS(ANDROID, "name") == permission })
                    root.appendChild(doc.createElement("uses-permission").apply { setAttributeNS(ANDROID, "android:name", permission) })
            }
            if (elements("meta-data").none { it.parentNode == application && it.getAttributeNS(ANDROID, "name") == "androidx.car.app.minCarApiLevel" })
                application.appendChild(doc.createElement("meta-data").apply {
                    setAttributeNS(ANDROID, "android:name", "androidx.car.app.minCarApiLevel")
                    setAttributeNS(ANDROID, "android:value", "5")
                })
            val queries = elements("queries").firstOrNull() ?: doc.createElement("queries").also(root::appendChild)
            for (host in listOf("app.seb3thehacker.gearslip", "app.seb3thehacker.gearslip.dev", "app.johninnl.drivedeck", "app.johninnl.drivedeck.dev", "com.google.android.projection.gearhead")) {
                if (elements("package").none { it.parentNode == queries && it.getAttributeNS(ANDROID, "name") == host })
                    queries.appendChild(doc.createElement("package").apply { setAttributeNS(ANDROID, "android:name", host) })
            }
        }
        // Preserve the original descriptor's capabilities and add its one real navigation
        // adapter. Gearslip's navigation precedence suppresses incidental messages/media tiles.
        document("res/xml/${descriptor!!}.xml").use { doc ->
            val uses = doc.getElementsByTagName("uses")
            if ((0 until uses.length).none { (uses.item(it) as Element).getAttribute("name") == "template" })
                doc.documentElement.appendChild(doc.createElement("uses").apply { setAttribute("name", "template") })
        }
    }
}

/**
 * Maps' obfuscated names the native car code uses, per build. Keys are the 26.44.06 names (a class,
 * or "class.member"); a build's table lists only what differs from 26.44.06. The patch picks the table
 * whose every name checks out against the APK, and hands it to the extension (car/MapsAbi.table()).
 */
private val ABI_TABLES: List<Pair<String, Map<String, String>>> = listOf(
    "26.44.06" to emptyMap(),
    "26.47.00" to mapOf(
        "beno" to "bfbe", "beop" to "bfcf", "bepc" to "bfcs", "beqa" to "bfdr", "beqt" to "bfej", "bequ" to "bfek",
        "besr" to "bfgi", "besz" to "bfdp", "bete" to "bfgv", "betg" to "bfgx",
        "blqy" to "blxv", "blra" to "blxx", "blrb" to "blxy", "blrf" to "blyc", "blrn" to "blyl", "blrr" to "blyp",
        "blvb" to "bmca", "bmgp" to "bmnu", "ycx" to "yga", "jbz" to "kyp", "lus" to "lpd", "lvg" to "lpr",
        "lvh" to "lps", "lvi" to "lpt", "lvo" to "lpz", "lvp" to "lqa", "nnu" to "qqt", "pya" to "qah",
        "ryt" to "sbe", "tqb" to "tqh", "trl" to "trr",
        "jbz.b" to "y", "jbz.c" to "z", "bete.h" to "j", "bete.j" to "i", "besz.b" to "a", "besz.f" to "e",
        "lvp.y" to "z", "blra.se" to "qk",
    ),
)

private const val CAR = "Lapp/danielthemaniel/patches/googlemaps/extension/car"

@Suppress("unused")
val nativeCarNavigationPatch = patch(
    name = "Native navigation for Android Auto",
    description = "Shows this patched Maps' own live map on Android Auto (and Gearslip / DriveDeck) with standard " +
        "navigation controls, instead of the stock Maps app. Use with bearinmind's \"Bypass Play Services checks\", " +
        "which stops Android Auto's signature check from crashing a re-signed Maps.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GOOGLE_MAPS)
    dependsOn(nativeNavigationResources)
    extendWith("extensions/googlemaps.dex")
    execute {
        // ---- pick this build's names ------------------------------------------------------------
        lateinit var table: Map<String, String>
        fun t(name: String) = "L${table[name] ?: name};"                       // class
        fun m(member: String) = table[member] ?: member.substringAfter('.')    // "class.member"
        fun ps(vararg p: String) = p.toList()
        val problems = mutableListOf<String>()
        fun hasMethod(type: String, name: String, parameters: List<String>, returns: String) =
            classDefByOrNull(type)?.methods?.any {
                it.name == name && it.returnType == returns && it.parameterTypes.map(CharSequence::toString) == parameters
            } == true
        fun hasField(type: String, name: String, fieldType: String) =
            classDefByOrNull(type)?.fields?.any { it.name == name && it.type == fieldType } == true
        fun requireMethod(type: String, name: String, parameters: List<String>, returns: String) {
            if (!hasMethod(type, name, parameters, returns)) problems += "$type->$name(${parameters.joinToString("")})$returns"
        }
        fun requireField(type: String, name: String, fieldType: String) {
            if (!hasField(type, name, fieldType)) problems += "$type->$name:$fieldType"
        }
        val provider = "L${LEGACY_PROVIDER.replace('.', '/')};"
        fun checkAll() {
            requireField(t("lvh"), m("lvh.d"), "Ljava/lang/String;")
            requireField(t("lvi"), m("lvi.d"), "Ljava/lang/String;")
            requireMethod(t("jbz"), m("jbz.b"), ps(t("lvi"), "Landroid/content/Context;", "Landroid/content/res/Resources;"), "I")
            requireMethod(t("jbz"), m("jbz.c"), ps(t("lvh"), "Landroid/content/Context;", "Landroid/content/res/Resources;"), "Z")
            requireMethod(t("nnu"), "<init>", ps("Landroid/content/Context;"), "V")
            requireField(t("nnu"), m("nnu.a"), "Ljava/lang/Object;")
            requireField(t("nnu"), m("nnu.b"), "Ljava/lang/Object;")
            requireMethod(t("lvg"), "<init>", ps(t("nnu"), "[Ljava/lang/Object;"), "V")
            requireMethod(t("tqb"), m("tqb.s"), emptyList(), "Z")
            requireMethod("L${ORIGINAL.replace('.', '/')};", "b", emptyList(), "Ljava/lang/Class;")
            requireField(t("bepc"), m("bepc.a"), "Ljava/lang/ref/WeakReference;")
            requireField(t("besr"), m("besr.H"), "I")
            requireField(t("besr"), m("besr.J"), t("beno"))
            requireField(t("besr"), m("besr.k"), t("betg"))
            requireField(t("besr"), m("besr.C"), "Lcom/google/android/gms/car/DrawingSpec;")
            requireField(t("besr"), m("besr.o"), "Landroid/content/res/Configuration;")
            requireField(t("besr"), m("besr.n"), "Landroid/os/Bundle;")
            requireField(t("besr"), m("besr.v"), "Landroid/graphics/Rect;")
            requireMethod(t("besr"), m("besr.v"), emptyList(), "V")
            requireMethod(t("besr"), m("besr.t"), ps("Landroid/content/res/Resources;"), "V")
            requireMethod(t("besr"), m("besr.o"), ps("Lcom/google/android/gms/car/display/CarRegionId;", "Lcom/google/android/gms/car/DrawingSpec;",
                "Landroid/content/Intent;", "Landroid/content/res/Configuration;", "Landroid/os/Bundle;"), "V")
            requireMethod(t("besr"), m("besr.m"), ps("I", "Z"), "V")
            requireMethod(t("besr"), m("besr.k"), emptyList(), "V")
            requireMethod(t("beno"), m("beno.C"), ps("Landroid/content/Intent;"), "V")
            requireMethod(t("bete"), m("bete.A"), ps("Landroid/graphics/Rect;"), "V")
            requireMethod(t("bete"), m("bete.f"), emptyList(), "Landroid/view/Window;")
            requireField(t("bete"), m("bete.h"), "Landroid/content/Context;")
            requireField(t("bete"), m("bete.j"), t("besz"))
            requireMethod(t("besz"), m("besz.f"), ps("Landroid/view/Surface;"), "V")
            if (!hasField(t("besz"), m("besz.b"), "Ljava/lang/Object;") && !hasField(t("besz"), m("besz.b"), "Landroid/hardware/display/VirtualDisplay;"))
                problems += "${t("besz")}->${m("besz.b")} (virtual display)"
            requireMethod(t("blrr"), "<init>", ps("Ljava/util/concurrent/Executor;"), "V")
            requireMethod(t("blrr"), m("blrr.a"), ps(t("blrb"), "Ljava/util/concurrent/Executor;"), "V")
            requireMethod(t("blrr"), m("blrr.c"), ps(t("blrb")), "V")
            requireField(t("blrr"), m("blrr.b"), t("blqy"))
            requireMethod(t("blra"), m("blra.se"), ps(t("blqy")), "V")
            requireField(t("blqy"), m("blqy.c"), t("blrf"))
            requireField(t("blqy"), m("blqy.b"), t("blrn"))
            requireField(t("blrn"), m("blrn.a"), t("bmgp"))
            requireMethod(t("bmgp"), m("bmgp.e"), emptyList(), t("blvb"))
            requireField(t("blvb"), m("blvb.d"), t("ycx"))
            requireField(t("blvb"), m("blvb.i"), "I")
            requireField(t("blvb"), m("blvb.j"), "I")
            requireField(t("ycx"), m("ycx.q"), "Landroid/text/Spanned;")
            requireMethod("Lcom/google/android/libraries/geo/navcore/service/base/NavigationService;", "onStartCommand",
                ps("Landroid/content/Intent;", "I", "I"), "I")
            requireMethod(provider, "onBind", ps("Landroid/content/Intent;"), "Landroid/os/IBinder;")
            requireMethod(provider, "d", ps(t("lvo")), "V")
            requireMethod(provider, "e", emptyList(), "V")
            requireMethod(t("lvo"), m("lvo.c"), ps("Landroid/os/Bundle;"), "V")
            requireMethod(t("lvo"), m("lvo.e"), ps("Landroid/os/Bundle;"), "V")
            requireMethod(t("lvp"), m("lvp.y"), ps("I", "Landroid/os/Parcel;", "Landroid/os/Parcel;"), "Z")
            requireMethod(t("ryt"), m("ryt.p"), ps(t("pya")), "V")
            requireMethod(t("lus"), m("lus.b"), ps("Landroid/content/res/Configuration;"), "V")
            requireMethod("Lcom/google/android/gms/car/DrawingSpec;", "<init>", ps("I", "I", "I", "Landroid/view/Surface;",
                "Landroid/graphics/Rect;", "I", "I", "Landroid/os/Bundle;"), "V")
            requireField(t("beop"), m("beop.d"), t("beqa"))
            requireField(t("beqt"), m("beqt.a"), t("bequ"))
            requireMethod(t("beop"), m("beop.e"), emptyList(), "V")
            requireField(t("trl"), m("trl.a"), "Z")
            requireField(t("trl"), m("trl.b"), "Z")
            requireMethod(t("trl"), m("trl.a"), emptyList(), "Z")
        }
        val tried = mutableListOf<String>()
        val found = ABI_TABLES.firstOrNull { (build, names) ->
            table = names
            problems.clear()
            checkAll()
            if (problems.isNotEmpty()) tried += "$build: ${problems.size} names missing, e.g. ${problems.take(3)}"
            problems.isEmpty()
        } ?: throw PatchException("This Maps build isn't supported by the native car code (${tried.joinToString("; ")})")
        table = found.second

        // The extension reads the same table (car/MapsAbi.table()).
        val abi = mutableClassDefBy("$CAR/MapsAbi;").methods.single { it.name == "table" && it.parameterTypes.isEmpty() }
        val encoded = table.entries.joinToString(";") { "${it.key}=${it.value}" }
        abi.addInstructions(0, "const-string v0, \"$encoded\"\nreturn-object v0")

        // ---- hooks --------------------------------------------------------------------------------
        fun method(type: String, name: String, parameters: List<String>) =
            mutableClassDefBy(type).methods.single { it.name == name && it.parameterTypes.map(CharSequence::toString) == parameters }

        // These six SDK policy lookups are the complete resource cohort used by the native facade.
        // Own them locally instead of resolving foreign AA resources.
        val dimension = method(t("jbz"), m("jbz.b"), ps(t("lvi"), "Landroid/content/Context;", "Landroid/content/res/Resources;"))
        val flag = method(t("jbz"), m("jbz.c"), ps(t("lvh"), "Landroid/content/Context;", "Landroid/content/res/Resources;"))
        if (dimension.implementation!!.registerCount <= 3 || flag.implementation!!.registerCount <= 3)
            throw PatchException("Maps' car SDK lookups have no scratch register")
        dimension.addInstructions(0, """
            iget-object v0, p0, ${t("lvi")}->${m("lvi.d")}:Ljava/lang/String;
            invoke-static {p1, v0}, $CAR/LocalCarUiResources;->dimension(Landroid/content/Context;Ljava/lang/String;)I
            move-result v0
            return v0
        """)
        flag.addInstructions(0, """
            iget-object v0, p0, ${t("lvh")}->${m("lvh.d")}:Ljava/lang/String;
            invoke-static {v0}, $CAR/LocalCarUiResources;->flag(Ljava/lang/String;)Z
            move-result v0
            return v0
        """)

        // Only the native car SDK context constructor is changed.
        method(t("nnu"), "<init>", ps("Landroid/content/Context;")).addInstructions(1, """
            iput-object p1, p0, ${t("nnu")}->${m("nnu.a")}:Ljava/lang/Object;
            iput-object p1, p0, ${t("nnu")}->${m("nnu.b")}:Ljava/lang/Object;
            return-void
        """)
        val decorFactory = method(t("lvg"), "<init>", ps(t("nnu"), "[Ljava/lang/Object;"))
        val entryConstants = decorFactory.implementation!!.instructions.withIndex().filter {
            (((it.value as? ReferenceInstruction)?.reference) as? StringReference)?.string == "com.google.android.gearhead.appdecor.CarUiEntry"
        }
        if (entryConstants.size != 1) throw PatchException("Maps' car decor factory changed")
        val entry = entryConstants.single()
        decorFactory.replaceInstruction(entry.index, "const-string v${(entry.value as OneRegisterInstruction).registerA}, " +
            "\"app.danielthemaniel.patches.googlemaps.extension.car.LocalCarUiEntry\"")

        // Google's demand-space microphone belongs to its private host: hide it.
        method(t("tqb"), m("tqb.s"), emptyList()).addInstructions(0, "const/4 v0, 0x0\nreturn v0")

        // Native projected-session start otherwise installs a Google-private focus client whose
        // disconnected state rejects every route request. Keep Maps' phone-focus fallback (p(null)).
        val privateFocus = method(t("ryt"), m("ryt.p"), ps(t("pya")))
        if (privateFocus.implementation!!.registerCount <= 2)
            throw PatchException("Maps' private focus registration has no scratch register")
        privateFocus.addInstructionsWithLabels(0, """
            invoke-static {}, $CAR/NativeCarNavigationSession;->usesPublicHost()Z
            move-result v0
            if-eqz v0, :original_private_focus
            const/4 p1, 0x0
        """, ExternalLabel("original_private_focus", privateFocus.implementation!!.instructions.first()))

        // A re-signed Maps cannot use Google's private vehicle/sensor/message channel: keep only
        // that optional token disconnected.
        val connect = method(t("beop"), m("beop.e"), emptyList())
        if (connect.implementation!!.registerCount <= 1) throw PatchException("Maps' optional car token has no scratch register")
        connect.addInstructionsWithLabels(0, """
            iget-object v0, p0, ${t("beop")}->${m("beop.d")}:${t("beqa")}
            instance-of v0, v0, ${t("beqt")}
            if-eqz v0, :original_car_token
            return-void
        """, ExternalLabel("original_car_token", connect.implementation!!.instructions.first()))

        // Vehicle speed is optional: it must not block GPS routing with an impossible CAR_SPEED request.
        val permissions = method(t("trl"), m("trl.a"), emptyList())
        if (permissions.implementation!!.registerCount <= 1) throw PatchException("Maps' car permission preflight has no scratch register")
        permissions.addInstructions(0, """
            iget-boolean v0, p0, ${t("trl")}->${m("trl.a")}:Z
            return v0
        """)

        // Route guidance for the car host: hand Maps' guidance state holder to the extension.
        val guidance = method(t("blrr"), "<init>", ps("Ljava/util/concurrent/Executor;"))
        guidance.implementation!!.instructions.withIndex()
            .filter { it.value.opcode == com.android.tools.smali.dexlib2.Opcode.RETURN_VOID }
            .map { it.index }.sortedDescending()
            .forEach { guidance.addInstructions(it, "invoke-static {p0}, $CAR/NativeGuidance;->source(Ljava/lang/Object;)V") }
    }
}
