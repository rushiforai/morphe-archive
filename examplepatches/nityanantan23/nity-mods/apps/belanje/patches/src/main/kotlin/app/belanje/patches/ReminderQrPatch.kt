package app.belanje.patches

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.security.MessageDigest
import java.util.Properties

private val belanjeCompatibility = Compatibility(
    packageName = "com.aizztech.belanje", name = "Belanje",
    targets = listOf(AppTarget(version = "5.7.0", versionCode = 151))
)
private const val HOOK = "Lapp/belanje/qr/ReminderQr;"

@Suppress("unused")
val reminderQrPatch = patch(
    name = "Nity Mods menu",
    description = "Add the Nity Mods section to More. Shared dependency for the optional feature patches.",
    default = true
) {
    compatibleWith(belanjeCompatibility)
    extendWith("extensions/extension.mpe")
    execute {
        val file = resourceFile("assets/index.android.bundle")
        val edited = BundleEditor.patch(file.readBytes())
        resourceFile("assets/nity-mods.properties").writeText("")
        val share = mutableClassDefBy("Lcom/facebook/react/modules/share/ShareModule;")
            .methods.single { it.name == "share" && it.parameterTypes.toList() == listOf(
                "Lcom/facebook/react/bridge/ReadableMap;", "Ljava/lang/String;", "Lcom/facebook/react/bridge/Promise;"
            ) }
        require(share.implementation!!.registerCount >= 5) { "Unsupported native ShareModule" }
        share.addInstructions(0, """
            invoke-static {p0, p1, p3}, $HOOK->intercept(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Z
            move-result v0
            if-eqz v0, :belanje_qr_original
            return-void
            :belanje_qr_original
            nop
        """)
        val activity = mutableClassDefBy("Lcom/aizztech/belanje/MainActivity;")
        require(activity.methods.none { it.name == "onActivityResult" }) {
            "Unsupported MainActivity result handler"
        }
        val method = MutableMethod(ImmutableMethod(
            activity.type, "onActivityResult",
            listOf("I", "I", "Landroid/content/Intent;").map { ImmutableMethodParameter(it, null, null) },
            "V", AccessFlags.PUBLIC.value, emptySet(), emptySet(),
            ImmutableMethodImplementation(5, emptyList(), emptyList(), emptyList())
        ))
        method.addInstructions(0, """
            invoke-static {p0, p1, p2, p3}, $HOOK->onActivityResult(Landroid/app/Activity;IILandroid/content/Intent;)Z
            move-result v0
            if-eqz v0, :belanje_qr_result_original
            return-void
            :belanje_qr_result_original
            invoke-super {p0, p1, p2, p3}, ${activity.superclass}->onActivityResult(IILandroid/content/Intent;)V
            return-void
        """)
        activity.methods.add(method)
        // Expo OTA bundles would bypass the patched embedded Hermes bundle.
        document("AndroidManifest.xml").use { manifest ->
            val metadata = manifest.getElementsByTagName("meta-data")
            var found = false
            for (index in 0 until metadata.length) {
                val node = metadata.item(index) as org.w3c.dom.Element
                if (node.getAttribute("android:name") == "expo.modules.updates.ENABLED") {
                    node.setAttribute("android:value", "false")
                    found = true
                }
            }
            require(found) { "Expected Expo updates configuration was not found" }
        }
        file.writeBytes(edited)
    }
}


private fun selectFeature(key: String) = patch {
    dependsOn(reminderQrPatch)
    execute {
        val file = resourceFile("assets/nity-mods.properties")
        val values = Properties().apply { file.inputStream().use { load(it) } }
        values.setProperty(key,"true")
        file.outputStream().use { values.store(it,null) }
    }
}

@Suppress("unused")
val qrStoragePatch = patch(name="DuitNow QR storage", description="Upload, preview, change and remove a saved DuitNow QR image.", default=true) {
    compatibleWith(belanjeCompatibility)
    dependsOn(selectFeature("qrStorage"))
}
@Suppress("unused")
val reminderControlsPatch = patch(name="Payment reminder QR", description="Add QR controls and optional saved-QR attachment to payment reminders.", default=true) {
    compatibleWith(belanjeCompatibility)
    dependsOn(qrStoragePatch,selectFeature("reminder"))
}
@Suppress("unused")
val billControlsPatch = patch(name="Bill split QR controls", description="Add the saved QR shortcut to Bill Splits; keep WhatsApp sharing unchanged.", default=true) {
    compatibleWith(belanjeCompatibility)
    dependsOn(qrStoragePatch,selectFeature("bill"))
}
@Suppress("unused")
val personalPremiumPatch = patch(name="Personal premium flags", description="Enable the Personal plan locally. Server permissions and quotas still apply.", default=true) {
    compatibleWith(belanjeCompatibility)
    dependsOn(selectFeature("personal"))
}
@Suppress("unused")
val businessPremiumPatch = patch(name="Business premium flags", description="Enable the Business plan locally. Server permissions and quotas still apply.", default=true) {
    compatibleWith(belanjeCompatibility)
    dependsOn(selectFeature("business"))
}
@Suppress("unused")
val unlimitedCapsPatch = patch(name="Remove local plan limits", description="Remove local usePlanLimit caps. Backend quotas still apply.", default=true) {
    compatibleWith(belanjeCompatibility)
    dependsOn(selectFeature("limits"))
}
