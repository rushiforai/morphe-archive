// Adapted from JoFSlash/morphe-patches (GPLv3), patches/booking/gms/GmsCoreSupportPatch.kt. Expedia's copy
// of Google Play services has obfuscated names, so the classes are found by their strings and signatures.

package app.jc3901.patches.expedia.gms

import app.jc3901.patches.expedia.gms.GmsCoreLists.ACTIONS
import app.jc3901.patches.expedia.gms.GmsCoreLists.AUTHORITIES
import app.jc3901.patches.expedia.gms.GmsCoreLists.PERMISSIONS
import app.jc3901.patches.expedia.shared.Constants.COMPATIBILITY_EXPEDIA
import app.jc3901.patches.expedia.shared.Constants.PACKAGE_NAME
import app.jc3901.patches.expedia.shared.Constants.SIGNATURE
import app.jc3901.patches.expedia.shared.methodOf
import app.jc3901.patches.expedia.shared.replaceStrings
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import org.w3c.dom.Element
import java.util.logging.Logger

/** Package prefix of MicroG-RE, the GmsCore build Morphe and ReVanced use. */
private const val VENDOR = "app.revanced"
private const val GMS_CORE_PACKAGE = "$VENDOR.android.gms"

private const val EXTENSION_CLASS = "Lapp/jc3901/extension/expedia/GmsCoreCheck;"
private const val MAPS_EXTENSION_CLASS = "Lapp/jc3901/extension/expedia/MicroGMaps;"

private const val APPLICATION = "Lcom/expedia/bookings/activity/Hilt_ExpediaBookingApp;"

/** The binder descriptor of the Google map, which the obfuscated proxy still passes to its super class. */
private const val MAP_DELEGATE_DESCRIPTOR = "com.google.android.gms.maps.internal.IGoogleMapDelegate"
private const val MAP_STYLE_OPTIONS = "Lcom/google/android/gms/maps/model/MapStyleOptions;"

/** IGoogleMapDelegate's transaction code for setMapType(int). */
private const val SET_MAP_TYPE_CODE = 16

/** Maps a Google Play services string to its MicroG-RE counterpart, or null to keep it. */
private fun gmsCoreString(value: String): String? {
    if (value == "com.google") return VENDOR
    if (value == "com.google.android.gms") return GMS_CORE_PACKAGE
    if (value in PERMISSIONS || value in ACTIONS || value in AUTHORITIES) {
        return value.replace("com.google", VENDOR)
    }
    if (value.startsWith("content://")) {
        AUTHORITIES.firstOrNull { value.startsWith("content://$it") }?.let {
            return value.replace("content://$it", "content://" + it.replace("com.google", VENDOR))
        }
    }
    return null
}

private val gmsCoreSupportResourcePatch = resourcePatch {
    execute {
        document("AndroidManifest.xml").use { document ->
            // Push messages and permissions come from MicroG-RE instead of Play services.
            val all = document.getElementsByTagName("*")
            for (i in 0 until all.length) {
                val element = all.item(i) as Element
                val attributes = element.attributes
                for (j in 0 until attributes.length) {
                    val attribute = attributes.item(j)
                    val value = attribute.nodeValue
                    when {
                        value.contains("com.google.android.c2dm") ->
                            attribute.nodeValue = value.replace("com.google.android.c2dm", "$VENDOR.android.c2dm")
                        value in PERMISSIONS ->
                            attribute.nodeValue = value.replace("com.google", VENDOR)
                    }
                }
            }

            val application = document.getElementsByTagName("application").item(0) as Element
            fun metaData(name: String, value: String) = application.appendChild(
                document.createElement("meta-data").apply {
                    setAttribute("android:name", name)
                    setAttribute("android:value", value)
                }
            )
            // MicroG-RE answers Google with the original package and certificate, which is
            // what Expedia's Google sign-in, Maps and push are registered for.
            metaData("$GMS_CORE_PACKAGE.SPOOFED_PACKAGE_NAME", PACKAGE_NAME)
            metaData("$GMS_CORE_PACKAGE.SPOOFED_PACKAGE_SIGNATURE", SIGNATURE)
            metaData("app.revanced.MICROG_PACKAGE_NAME", GMS_CORE_PACKAGE)

            // Android 11+ only lets the app see MicroG-RE when it is listed in <queries>.
            val manifest = document.documentElement
            val queries = document.getElementsByTagName("queries").item(0) as Element?
                ?: document.createElement("queries").also { manifest.insertBefore(it, application) }
            queries.appendChild(
                document.createElement("package").apply { setAttribute("android:name", GMS_CORE_PACKAGE) }
            )
        }
    }
}

private fun Method.strings(): List<String> = implementation?.instructions?.mapNotNull { instruction ->
    if (instruction.opcode != Opcode.CONST_STRING && instruction.opcode != Opcode.CONST_STRING_JUMBO) return@mapNotNull null
    ((instruction as ReferenceInstruction).reference as StringReference).string
} ?: emptyList()

/**
 * GooglePlayServicesUtilLight.isGooglePlayServicesAvailable(Context, int), obfuscated in Expedia:
 * the static (Context, int) -> int method that logs "Google Play services out of date for ...".
 * It checks that Play services is installed and signed by Google; MicroG-RE has its own signature.
 */
private fun Method.isPlayServicesAvailableCheck(): Boolean =
    AccessFlags.STATIC.isSet(accessFlags) && returnType == "I" &&
            parameterTypes.map(Any::toString) == listOf("Landroid/content/Context;", "I") &&
            strings().any { it.startsWith("Google Play services out of date for ") }

/** Whether this is the binder proxy of the Google map (it passes the descriptor to its super class). */
private fun ClassDef.isMapDelegateProxy(): Boolean =
    methods.any { it.name == "<init>" && MAP_DELEGATE_DESCRIPTOR in it.strings() } &&
            methods.any { it.parameterTypes.map(Any::toString) == listOf(MAP_STYLE_OPTIONS) && it.returnType == "Z" }

/** setMapType(int) of the map proxy: the (int) -> void method that sends transaction 16. */
private fun Method.isSetMapType(): Boolean =
    returnType == "V" && parameterTypes.map(Any::toString) == listOf("I") &&
            implementation?.instructions?.any {
                it is NarrowLiteralInstruction && it.opcode in setOf(Opcode.CONST_4, Opcode.CONST_16, Opcode.CONST) &&
                        it.narrowLiteral == SET_MAP_TYPE_CODE
            } == true

private fun MutableMethod.requireRegisters(count: Int) {
    val code = implementation ?: throw PatchException("$definingClass->$name has no code")
    val parameters = parameterTypes.size + if (AccessFlags.STATIC.isSet(accessFlags)) 0 else 1
    if (code.registerCount - parameters < count) throw PatchException("$definingClass->$name has too few registers")
}

/**
 * Makes Google sign-in, Google Maps and push notifications work through MicroG-RE instead of
 * Google Play services. Not listed in Morphe Manager: every patch depends on it, so it is always
 * applied.
 */
internal val gmsCoreSupportPatch = bytecodePatch {
    compatibleWith(COMPATIBILITY_EXPEDIA)

    extendWith("extensions/expedia.mpe")
    dependsOn(gmsCoreSupportResourcePatch)

    execute {
        val changed = replaceStrings(::gmsCoreString)
        Logger.getLogger("GmsCoreSupport").info("Moved $changed Play services strings to MicroG-RE")

        // "Is Google Play services installed and genuine?": always yes. The public
        // GoogleApiAvailability checks that Google sign-in and Maps call end up here.
        val checks = mutableListOf<Pair<String, Method>>()
        classDefForEach { classDef ->
            if (!classDef.type.startsWith("Lcom/google/android/gms/")) return@classDefForEach
            classDef.methods.filter { it.isPlayServicesAvailableCheck() }.forEach { checks += classDef.type to it }
        }
        if (checks.size != 1) throw PatchException("Expected one Play services availability check, found ${checks.size}")
        val (checkClass, check) = checks.single()
        mutableClassDefBy(checkClass).methods
            .single { it.name == check.name && it.parameterTypes == check.parameterTypes && it.returnType == "I" }
            .apply {
                requireRegisters(1)
                // ConnectionResult.SUCCESS
                addInstructions(0, "const/4 v0, 0x0\nreturn v0")
            }

        // "Continue with Google" uses Credential Manager. On Android 14 and later it asks the
        // system's credential services, where only the real Google Play services can answer,
        // and a re-signed app gets nothing back (Expedia then silently does nothing). Say the
        // system path isn't available: Credential Manager then falls back to its Google Play
        // services path, which the strings above send to MicroG-RE.
        val frameworkProviders = mutableListOf<String>()
        classDefForEach { classDef ->
            if (classDef.fields.any { it.type == "Landroid/credentials/CredentialManager;" } &&
                classDef.methods.any { it.name == "isAvailableOnDevice" && it.returnType == "Z" }
            ) frameworkProviders += classDef.type
        }
        if (frameworkProviders.size != 1) {
            throw PatchException("Expected one Credential Manager framework provider, found ${frameworkProviders.size}")
        }
        mutableClassDefBy(frameworkProviders.single()).methods
            .single { it.name == "isAvailableOnDevice" && it.parameterTypes.isEmpty() && it.returnType == "Z" }
            .apply {
                requireRegisters(1)
                addInstructions(0, "const/4 v0, 0x0\nreturn v0")
            }

        // Tell the user when MicroG-RE is missing.
        methodOf(APPLICATION, "onCreate", emptyList()).addInstruction(
            0,
            "invoke-static/range { p0 .. p0 }, $EXTENSION_CLASS->check(Landroid/content/Context;)V"
        )

        // MicroG-RE's maps crash the app when the map type or style is set again after the map
        // has loaded (see MicroGMaps). Every setMapType / setMapStyle call of the app goes
        // through the binder proxy of IGoogleMapDelegate.
        val proxies = mutableListOf<String>()
        classDefForEach { classDef -> if (classDef.isMapDelegateProxy()) proxies += classDef.type }
        if (proxies.isEmpty()) throw PatchException("Couldn't find the IGoogleMapDelegate proxy")
        proxies.forEach { type ->
            val proxy = mutableClassDefBy(type)
            proxy.methods.single { it.isSetMapType() }.apply {
                requireRegisters(1)
                addInstructions(
                    0,
                    """
                        invoke-interface { p0 }, Landroid/os/IInterface;->asBinder()Landroid/os/IBinder;
                        move-result-object v0
                        invoke-static { v0, p1 }, $MAPS_EXTENSION_CLASS->skipMapType(Landroid/os/IBinder;I)Z
                        move-result v0
                        if-eqz v0, :keep
                        return-void
                        :keep
                        nop
                    """
                )
            }
            proxy.methods.single {
                it.parameterTypes.map(Any::toString) == listOf(MAP_STYLE_OPTIONS) && it.returnType == "Z"
            }.apply {
                requireRegisters(1)
                addInstructions(
                    0,
                    """
                        invoke-interface { p0 }, Landroid/os/IInterface;->asBinder()Landroid/os/IBinder;
                        move-result-object v0
                        invoke-static { v0, p1 }, $MAPS_EXTENSION_CLASS->skipMapStyle(Landroid/os/IBinder;Ljava/lang/Object;)Z
                        move-result v0
                        if-eqz v0, :keep
                        const/4 v0, 0x1
                        return v0
                        :keep
                        nop
                    """
                )
            }
        }
    }
}
