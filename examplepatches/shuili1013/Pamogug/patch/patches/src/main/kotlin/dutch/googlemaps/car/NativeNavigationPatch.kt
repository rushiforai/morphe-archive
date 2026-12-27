package org.ungoogled.patches.maps.car

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.util.smali.ExternalLabel
import org.ungoogled.patches.shared.Constants.COMPATIBILITY_MAPS
import org.w3c.dom.Element

private const val ORIGINAL = "com.google.android.apps.gmm.car.GmmCarProjectionService"
private const val LEGACY_PROVIDER = "com.google.android.apps.gmm.car.projected.service.CarNavigationProviderService"
private const val ADAPTER = "patches.maps.gearslip.NativeCarService"
private const val ANDROID = "http://schemas.android.com/apk/res/android"

private val nativeNavigationResources = resourcePatch {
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

@Suppress("unused")
val nativeCarNavigationPatch = bytecodePatch(
    name = "Native navigation for Gearslip and Android Auto",
    description = "Shows this patched Maps app's live native map with app-owned car UI and standard navigation controls that Android Auto and compatible hosts can arrange.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MAPS)
    dependsOn(nativeNavigationResources)
    extendWith("extensions/maps-gearslip.mpe")
    execute {
        fun requireMethod(type: String, name: String, parameters: List<String>, returns: String) {
            if (classDefBy(type).methods.none {
                it.name == name && it.returnType == returns && it.parameterTypes.map(CharSequence::toString) == parameters
            }) throw PatchException("Maps' native car ABI changed: $type->$name")
        }
        fun requireField(type: String, name: String, fieldType: String) {
            if (classDefBy(type).fields.none { it.name == name && it.type == fieldType })
                throw PatchException("Maps' native car field changed: $type->$name")
        }
        // These six SDK policy lookups are the complete resource cohort used by
        // the native facade. Own them locally instead of resolving foreign AA
        // resources (or adding unrelated resource-table entries to Maps).
        requireField("Llqs;","d","Ljava/lang/String;")
        requireField("Llqt;","d","Ljava/lang/String;")
        requireMethod("Ljvf;","j",listOf("Llqt;","Landroid/content/Context;","Landroid/content/res/Resources;"),"I")
        requireMethod("Ljvf;","k",listOf("Llqs;","Landroid/content/Context;","Landroid/content/res/Resources;"),"Z")
        val dimension=mutableClassDefBy("Ljvf;").methods.single{it.name=="j"&&it.parameterTypes.map(CharSequence::toString)==listOf("Llqt;","Landroid/content/Context;","Landroid/content/res/Resources;")}
        val flag=mutableClassDefBy("Ljvf;").methods.single{it.name=="k"&&it.parameterTypes.map(CharSequence::toString)==listOf("Llqs;","Landroid/content/Context;","Landroid/content/res/Resources;")}
        if(dimension.implementation!!.registerCount<=3||flag.implementation!!.registerCount<=3)
            throw PatchException("Maps' car SDK lookups have no scratch register")
        dimension.addInstructions(0,"""
            iget-object v0, p0, Llqt;->d:Ljava/lang/String;
            invoke-static {p1, v0}, Lpatches/maps/gearslip/LocalCarUiResources;->dimension(Landroid/content/Context;Ljava/lang/String;)I
            move-result v0
            return v0
        """)
        flag.addInstructions(0,"""
            iget-object v0, p0, Llqs;->d:Ljava/lang/String;
            invoke-static {v0}, Lpatches/maps/gearslip/LocalCarUiResources;->flag(Ljava/lang/String;)Z
            move-result v0
            return v0
        """)
        // Only the native car SDK context constructor is changed; other merged mil
        // constructors and every unrelated package-context lookup remain untouched.
        requireMethod("Lmil;", "<init>", listOf("Landroid/content/Context;"), "V")
        requireField("Lmil;", "a", "Ljava/lang/Object;")
        requireField("Lmil;", "b", "Ljava/lang/Object;")
        val sdkContext=mutableClassDefBy("Lmil;").methods.single{
            it.name=="<init>"&&it.parameterTypes.map(CharSequence::toString)==listOf("Landroid/content/Context;")
        }
        sdkContext.addInstructions(1,"""
            iput-object p1, p0, Lmil;->a:Ljava/lang/Object;
            iput-object p1, p0, Lmil;->b:Ljava/lang/Object;
            return-void
        """)
        val decorFactory=mutableClassDefBy("Llqr;").methods.single{
            it.name=="<init>"&&it.parameterTypes.map(CharSequence::toString)==listOf("Lmil;","[Ljava/lang/Object;")
        }
        val entryConstants=decorFactory.implementation!!.instructions.withIndex().filter{
            (((it.value as? ReferenceInstruction)?.reference) as? StringReference)?.string=="com.google.android.gearhead.appdecor.CarUiEntry"
        }
        if(entryConstants.size!=1)throw PatchException("Maps' car decor factory changed")
        val entry=entryConstants.single()
        decorFactory.replaceInstruction(entry.index,"const-string v${(entry.value as OneRegisterInstruction).registerA}, \"patches.maps.gearslip.LocalCarUiEntry\"")
        // Google's demand-space microphone belongs to its private host. Do not
        // display an action which a repackaged public CAL client cannot execute.
        // Native typed search and its genuine editor remain available.
        requireMethod("Ltsy;","s",emptyList(),"Z")
        mutableClassDefBy("Ltsy;").methods.single{it.name=="s"&&it.parameterTypes.isEmpty()&&it.returnType=="Z"}
            .addInstructions(0,"const/4 v0, 0x0\nreturn v0")
        requireMethod("L$ORIGINAL;".replace('.', '/'), "b", emptyList(), "Ljava/lang/Class;")
        requireField("Lbfib;", "a", "Ljava/lang/ref/WeakReference;")
        requireField("Lbflq;", "H", "I")
        requireField("Lbflq;", "J", "Lbfgn;")
        requireField("Lbflq;", "k", "Lbfmf;")
        requireField("Lbflq;", "C", "Lcom/google/android/gms/car/DrawingSpec;")
        requireField("Lbflq;", "o", "Landroid/content/res/Configuration;")
        requireField("Lbflq;", "n", "Landroid/os/Bundle;")
        requireField("Lbflq;", "v", "Landroid/graphics/Rect;")
        requireMethod("Lbfmd;", "B", listOf("Landroid/graphics/Rect;"), "V")
        requireField("Lbfmd;", "j", "Landroid/content/Context;")
        // The car screen is drawn on a VirtualDisplay whose surface the adapter swaps and resizes.
        requireField("Lbfmd;", "i", "Lbfiy;")
        requireMethod("Lbfiy;", "e", listOf("Landroid/view/Surface;"), "V")
        requireMethod("Lbfiy;", "d", listOf("I", "I", "I"), "V")
        requireField("Lbfiy;", "a", "Landroid/hardware/display/VirtualDisplay;")
        // NativeGuidance reaches Maps' navigation snapshots through the application component.
        requireMethod("Lnvm;", "ps", emptyList(), "Ljava/lang/Object;")
        requireField("Lnht;", "bS", "Lcrng;")
        requireMethod("Lcrna;", "a", emptyList(), "Ljava/lang/Object;") // the provider class behind bS
        requireMethod("Lblzl;", "pF", listOf("Lblzj;"), "V")
        if ("Lblzm;" !in classDefBy("Lblzl;").interfaces) throw PatchException("Maps' guidance listener changed")
        requireMethod("Lbmad;","a",listOf("Lblzm;","Ljava/util/concurrent/Executor;"),"V")
        requireMethod("Lbmad;","c",listOf("Lblzm;"),"V")
        requireField("Lbmad;","b","Lblzj;")
        requireField("Lblzj;","c","Lblzq;")
        requireField("Lblzj;","b","Lblzz;")
        requireField("Lblzz;","a","Lbmpj;")
        requireMethod("Lbmpj;","e",emptyList(),"Lbmdm;")
        requireField("Lbmdm;","d","Lyja;")
        requireField("Lbmdm;","i","I")
        requireField("Lbmdm;","j","I")
        requireField("Lyja;","q","Landroid/text/Spanned;")
        requireMethod("Lcom/google/android/libraries/geo/navcore/service/base/NavigationService;","onStartCommand",listOf("Landroid/content/Intent;","I","I"),"I")
        // The public session forwards the original same-UID provider protocol; it
        // does not retain its service after disconnect or override restore policy.
        val nativeProvider = "L${LEGACY_PROVIDER.replace('.', '/')};"
        requireMethod(nativeProvider, "onBind", listOf("Landroid/content/Intent;"), "Landroid/os/IBinder;")
        requireMethod(nativeProvider, "d", listOf("Llqz;"), "V")
        requireMethod(nativeProvider, "e", emptyList(), "V")
        requireMethod("Llra;", "z", listOf("I", "Landroid/os/Parcel;", "Landroid/os/Parcel;"), "Z")
        requireMethod("Llqz;", "c", listOf("Landroid/os/Bundle;"), "V")
        requireMethod("Llqz;", "e", listOf("Landroid/os/Bundle;"), "V")
        // Native projected-session start otherwise installs a Google-private
        // focus client whose disconnected c() rejects every route request.
        // CAL already owns navigation through INavigationHost. Keep Maps' normal
        // phone-focus fallback (the existing p(null) path) for that session only;
        // do not fabricate a private focus grant or change native route results.
        requireMethod("Lsdt;", "p", listOf("Lqbk;"), "V")
        val privateFocus = mutableClassDefBy("Lsdt;").methods.single {
            it.name == "p" && it.parameterTypes.map(CharSequence::toString) == listOf("Lqbk;")
        }
        if (privateFocus.implementation!!.registerCount <= 2)
            throw PatchException("Maps' private focus registration has no scratch register")
        privateFocus.addInstructionsWithLabels(0, """
            invoke-static {}, Lpatches/maps/gearslip/NativeCarNavigationSession;->usesPublicHost()Z
            move-result v0
            if-eqz v0, :original_private_focus
            const/4 p1, 0x0
        """, ExternalLabel("original_private_focus", privateFocus.implementation!!.instructions.first()))
        requireMethod("Lbflq;", "v", emptyList(), "V")
        requireMethod("Lbflq;", "t", listOf("Landroid/content/res/Resources;"), "V")
        requireMethod("Llqd;", "b", listOf("Landroid/content/res/Configuration;"), "V")
        requireMethod("Lbflq;", "o", listOf("Lcom/google/android/gms/car/display/CarRegionId;", "Lcom/google/android/gms/car/DrawingSpec;", "Landroid/content/Intent;", "Landroid/content/res/Configuration;", "Landroid/os/Bundle;"), "V")
        requireMethod("Lbflq;", "m", listOf("I", "Z"), "V")
        requireMethod("Lbflq;", "k", emptyList(), "V")
        requireMethod("Lcom/google/android/gms/car/DrawingSpec;", "<init>", listOf("I", "I", "I", "Landroid/view/Surface;", "Landroid/graphics/Rect;", "I", "I", "Landroid/os/Bundle;"), "V")

        // A re-signed Maps cannot use Google's private vehicle/sensor/message channel.
        // Its global CarConnectionHandler otherwise throws an uncaught SecurityException
        // while genuine AA is connected. Keep only that optional token disconnected;
        // the adapter's own native presentation uses a separate beld connection.
        requireField("Lbfho;", "d", "Lbfja;")
        requireField("Lbfjt;", "a", "Lbfju;")
        requireMethod("Lbfho;", "e", emptyList(), "V")
        val connect = mutableClassDefBy("Lbfho;").methods.single {
            it.name == "e" && it.parameterTypes.isEmpty() && it.returnType == "V"
        }
        if (connect.implementation!!.registerCount <= 1) throw PatchException("Maps' optional car token has no scratch register")
        connect.addInstructionsWithLabels(0, """
            iget-object v0, p0, Lbfho;->d:Lbfja;
            instance-of v0, v0, Lbfjt;
            if-eqz v0, :original_car_token
            return-void
        """, ExternalLabel("original_car_token", connect.implementation!!.instructions.first()))

        // Native CAL navigation uses the phone's location. Vehicle speed is optional and
        // remains truthfully unavailable when not granted; it must not block GPS routing
        // or send a re-signed client into an impossible CAR_SPEED permission request.
        requireField("Ltui;", "a", "Z")
        requireField("Ltui;", "b", "Z")
        requireMethod("Ltui;", "a", emptyList(), "Z")
        val permissions = mutableClassDefBy("Ltui;").methods.single {
            it.name == "a" && it.parameterTypes.isEmpty() && it.returnType == "Z"
        }
        if (permissions.implementation!!.registerCount <= 1) throw PatchException("Maps' car permission preflight has no scratch register")
        permissions.addInstructions(0, """
            iget-boolean v0, p0, Ltui;->a:Z
            return v0
        """)
    }
}
