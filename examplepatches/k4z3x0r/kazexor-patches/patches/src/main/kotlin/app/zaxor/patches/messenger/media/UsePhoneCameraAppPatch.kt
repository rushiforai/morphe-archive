// patches/src/main/kotlin/app/zaxor/patches/messenger/media/UsePhoneCameraAppPatch.kt
// Kotlin / Morphe Patcher 2.7 / Launch native phone camera app + local ContentProvider handoff (100% Non-Root)

package app.zaxor.patches.messenger.media

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.smali.ExternalLabel
import app.zaxor.patches.messenger.settings.messengerSettingsMenuPatch
import app.zaxor.patches.messenger.shared.MessengerConstants.CAMERA_ACTIVITY_NAME
import app.zaxor.patches.messenger.shared.MessengerConstants.CAMERA_PROVIDER_NAME
import app.zaxor.patches.messenger.shared.MessengerConstants.CATEGORY_MEDIA
import app.zaxor.patches.messenger.shared.MessengerConstants.COMPATIBILITY_MESSENGER
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_FILE
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_PREFIX
import app.zaxor.patches.messenger.shared.MessengerConstants.MEDIA_MENUS_CLASS
import app.zaxor.patches.messenger.shared.MessengerFeatureId
import app.zaxor.patches.messenger.shared.ensureExternalMediaLauncherHooked
import app.zaxor.patches.messenger.shared.ensureManifestActivity
import app.zaxor.patches.messenger.shared.ensureManifestProvider
import app.zaxor.patches.messenger.shared.hookId
import app.zaxor.patches.messenger.shared.localRegisterCount
import app.zaxor.patches.messenger.shared.manifestPackage
import app.zaxor.patches.messenger.shared.markMessengerFeatureApplied
import app.zaxor.patches.messenger.shared.parameterRegister
import app.zaxor.patches.messenger.shared.stringConstants
import com.android.tools.smali.dexlib2.AccessFlags

@Suppress("unused")
val usePhoneCameraAppPatch = patch(
    name = "Use phone camera app",
    description = "Routes Messenger's chat camera button to your device's native Camera app via a non-exported capture Activity and ContentProvider for crisp native HDR/night shots. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_MEDIA)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.USE_PHONE_CAMERA_APP)
        if (!ensureExternalMediaLauncherHooked()) {
            throw PatchException("Messenger usePhoneCameraApp: Could not hook ActivityLauncher fragment starter")
        }

        // Allow Messenger to trust URIs served by our MessengerCameraProvider
        val uriCheckTargets = LinkedHashSet<Pair<String, String>>()
        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            for (m in cls.methods) {
                if (m.implementation == null || m.localRegisterCount() < 1) continue
                val pts = m.parameterTypes.map { it.toString() }
                if (pts == listOf("Landroid/content/Context;", "Landroid/net/Uri;") &&
                    (m.returnType == "Z" || m.returnType == "Ljava/lang/Boolean;") &&
                    "Unable to get providerInfo for authority " in m.stringConstants()
                ) {
                    uriCheckTargets.add(cls.type to m.hookId())
                }
            }
        }
        for ((clsType, methodId) in uriCheckTargets) {
            val m = mutableClassDefBy(clsType).methods.first { it.hookId() == methodId }
            val uriParamIdx = if (AccessFlags.STATIC.isSet(m.accessFlags)) 1 else 2
            val uriReg = m.parameterRegister(uriParamIdx)
            val retSmali = if (m.returnType == "Z") {
                "const/4 v0, 0x1\nreturn v0"
            } else {
                "sget-object v0, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;\nreturn-object v0"
            }
            m.addInstructionsWithLabels(
                0,
                """
                    invoke-static/range {v$uriReg .. v$uriReg}, $MEDIA_MENUS_CLASS->isTrustedCapturedUri(Landroid/net/Uri;)Z
                    move-result v0
                    if-eqz v0, :stock_uri_check
                    $retSmali
                """.trimIndent(),
                ExternalLabel("stock_uri_check", m.getInstruction(0)),
            )
        }

        document("AndroidManifest.xml").use { doc ->
            val pkg = doc.manifestPackage()
            doc.ensureManifestActivity(
                name = CAMERA_ACTIVITY_NAME,
                exported = false,
                attrs = mapOf("android:theme" to "@android:style/Theme.Translucent.NoTitleBar"),
            )
            doc.ensureManifestProvider(
                name = CAMERA_PROVIDER_NAME,
                authorities = "$pkg.zaxor.camera",
                exported = false,
                grantUriPermissions = true,
            )
        }
    }
}
