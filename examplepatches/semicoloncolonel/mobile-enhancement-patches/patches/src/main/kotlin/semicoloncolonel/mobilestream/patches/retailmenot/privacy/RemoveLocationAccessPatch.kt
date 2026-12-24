package semicoloncolonel.mobilestream.patches.retailmenot.privacy

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import semicoloncolonel.mobilestream.patches.retailmenot.shared.Constants
import semicoloncolonel.mobilestream.patches.shared.misc.isOptionOn
import semicoloncolonel.mobilestream.patches.shared.misc.returnEarly
import semicoloncolonel.mobilestream.patches.shared.privacy.hideDeviceIdentifiersPatch

private const val SERVICE = "Lexpo/modules/adapters/react/permissions/PermissionsService;"
private const val BLOCKER = "Lsemicoloncolonel/mobilestream/extension/retailmenot/privacy/LocationBlocker;"

// RetailMeNot 10.0.6 asks for precise location, and can ask for it in the
// background. When granted, the position is added to the in-store deals
// query and to the context sent with each Snowplow analytics event.
//
// Every location check and request goes through Expo's PermissionsService.
// Its grant check now reports the blocked location permissions as not
// granted, and a request made only of blocked permissions returns "denied"
// without showing Android's dialog. expo-location then refuses to read a
// position, and the app runs as it does when you deny location.
//
// The permissions stay in the manifest: Expo rejects calls about undeclared
// permissions, and the app's root screen then fails to load. 10.1.0's root
// screen checks background location at startup, so the shared "Block
// background location" patch, which removes that permission from the
// manifest, left RetailMeNot 10.1.0 on a blank screen. In RetailMeNot and
// other Expo apps, the Background location option of Hide device identifiers
// denies it here instead (expoBackgroundLocationPatch below).

internal object IsPermissionGrantedFingerprint : Fingerprint(
    definingClass = SERVICE,
    name = "isPermissionGranted",
    returnType = "Z",
    parameters = listOf("Ljava/lang/String;"),
)

internal object DelegateRequestToActivityFingerprint : Fingerprint(
    definingClass = SERVICE,
    name = "delegateRequestToActivity",
    returnType = "V",
    parameters = listOf("[Ljava/lang/String;", "Lexpo/modules/interfaces/permissions/PermissionsResponseListener;"),
)

private object BlockForegroundFingerprint : Fingerprint(
    definingClass = BLOCKER,
    name = "blockForeground",
    returnType = "Z",
)

private object BlockBackgroundFingerprint : Fingerprint(
    definingClass = BLOCKER,
    name = "blockBackground",
    returnType = "Z",
)

// Routes Expo's permission check and request through LocationBlocker. Which
// permissions it denies is set by the patches below. Runs once when both of
// them are selected.
private fun BytecodePatchContext.hookExpoLocation() {
    IsPermissionGrantedFingerprint.method.apply {
        val hooked = ((getInstruction(0) as? ReferenceInstruction)?.reference as? MethodReference)
            ?.definingClass == BLOCKER
        if (hooked) return
        addInstructionsWithLabels(
            0,
            """
                invoke-static {p1}, $BLOCKER->isBlocked(Ljava/lang/String;)Z
                move-result v0
                if-eqz v0, :original
                const/4 v0, 0x0
                return v0
            """,
            ExternalLabel("original", getInstruction(0)),
        )
    }

    DelegateRequestToActivityFingerprint.method.apply {
        addInstructionsWithLabels(
            0,
            """
                invoke-static {p1}, $BLOCKER->deniedResults([Ljava/lang/String;)[I
                move-result-object v0
                if-eqz v0, :original
                invoke-direct {p0, p1, v0}, $SERVICE->parseNativeResult([Ljava/lang/String;[I)Ljava/util/Map;
                move-result-object v0
                invoke-interface {p2, v0}, Lexpo/modules/interfaces/permissions/PermissionsResponseListener;->onResult(Ljava/util/Map;)V
                return-void
            """,
            ExternalLabel("original", getInstruction(0)),
        )
    }
}

@Suppress("unused")
val removeLocationAccessPatch = bytecodePatch(
    name = "Remove location access",
    description = "Keeps the app from reading your location, even when location access is allowed.",
    default = false,
) {
    category("Privacy")
    compatibleWith(Constants.COMPATIBILITY)

    extendWith("extensions/extension.mpe")

    execute {
        hookExpoLocation()
        BlockForegroundFingerprint.method.returnEarly("const/4 v0, 0x1\nreturn v0")
        BlockBackgroundFingerprint.method.returnEarly("const/4 v0, 0x1\nreturn v0")
    }
}

// Part of Hide device identifiers, when its "backgroundLocation" option is
// on. Any app that asks Expo's PermissionsService about location gets the
// same Expo path as RetailMeNot: background location is denied here, and the
// permission stays in the manifest, because removing it can leave an Expo
// app's root screen blank. deviceIdentifiersManifestPatch reads
// expoBackgroundLocation and removes the permission only in apps without
// Expo. When Expo is present but its two methods do not match, neither path
// runs and the app is left unchanged.
internal enum class ExpoBackgroundLocation { NO_EXPO, DENIED_THROUGH_EXPO, LEFT_UNCHANGED }

internal var expoBackgroundLocation = ExpoBackgroundLocation.NO_EXPO
    private set

internal val expoBackgroundLocationPatch = bytecodePatch {
    extendWith("extensions/extension.mpe")

    execute {
        expoBackgroundLocation = ExpoBackgroundLocation.NO_EXPO
        if (!isOptionOn(hideDeviceIdentifiersPatch, "backgroundLocation")) return@execute
        if (classDefByOrNull(SERVICE) == null) return@execute
        if (IsPermissionGrantedFingerprint.methodOrNull == null ||
            DelegateRequestToActivityFingerprint.methodOrNull == null
        ) {
            expoBackgroundLocation = ExpoBackgroundLocation.LEFT_UNCHANGED
            return@execute
        }
        hookExpoLocation()
        BlockBackgroundFingerprint.method.returnEarly("const/4 v0, 0x1\nreturn v0")
        expoBackgroundLocation = ExpoBackgroundLocation.DENIED_THROUGH_EXPO
    }
}
