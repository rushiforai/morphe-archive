package app.gwp.patches.privacy

import app.gwp.patches.shared.Constants.COMPATIBILITY_GEMINI
import app.gwp.patches.shared.Constants.COMPATIBILITY_GOOGLE
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import org.w3c.dom.Document
import org.w3c.dom.Element

private const val ANDROID_NS = "http://schemas.android.com/apk/res/android"

internal fun Document.removePermissions(permissions: Set<String>) {
    // Direct children include both ordinary permissions and API-specific declarations.
    val children = documentElement.childNodes
    val declarations = (0 until children.length).mapNotNull { children.item(it) as? Element }
    declarations.filter { declaration ->
        declaration.tagName in setOf("uses-permission", "uses-permission-sdk-23", "uses-permission-sdk-m") &&
            declaration.getAttributeNS(ANDROID_NS, "name") in permissions
    }.forEach { documentElement.removeChild(it) }
}

@Suppress("unused")
val blockPersonalDataPatch = patch(
    name = "Block personal data access",
    description = "Prevents access to contacts, calendars, SMS, call logs, phone identifiers and browser history. " +
        "Disables local phone and SMS actions. Account access for microG sign-in is retained.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GOOGLE)

    execute {
        document("AndroidManifest.xml").use { manifest ->
            manifest.removePermissions(setOf(
                "android.permission.READ_CONTACTS",
                "android.permission.WRITE_CONTACTS",
                "android.permission.READ_PROFILE",
                "android.permission.WRITE_PROFILE",
                "android.permission.READ_CALENDAR",
                "android.permission.WRITE_CALENDAR",
                "android.permission.READ_SMS",
                "android.permission.WRITE_SMS",
                "android.permission.SEND_SMS",
                "android.permission.RECEIVE_SMS",
                "android.permission.RECEIVE_MMS",
                "android.permission.RECEIVE_WAP_PUSH",
                "android.permission.READ_CALL_LOG",
                "android.permission.WRITE_CALL_LOG",
                "android.permission.READ_PHONE_STATE",
                "android.permission.READ_PRIVILEGED_PHONE_STATE",
                "android.permission.READ_PHONE_NUMBERS",
                "android.permission.CALL_PHONE",
                "android.permission.CALL_PRIVILEGED",
                "android.permission.ANSWER_PHONE_CALLS",
                "android.permission.CONTROL_INCALL_EXPERIENCE",
                "android.permission.READ_ASSISTANT_APP_SEARCH_DATA",
                "com.android.browser.permission.READ_HISTORY_BOOKMARKS",
                "com.android.browser.permission.WRITE_HISTORY_BOOKMARKS",
                "com.google.android.apps.googlevoice.permission.AUTO_SEND",
                "com.google.android.gm.permission.AUTO_SEND",
                "com.google.android.gm.permission.READ_GMAIL",
            ))
        }
    }
}

@Suppress("unused")
val blockLocationAndNearbyDevicesPatch = patch(
    name = "Block location and nearby devices",
    description = "Removes device location, activity recognition, Bluetooth, nearby Wi-Fi and NFC access. " +
        "Location-based answers and nearby-device features may be limited.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GOOGLE)

    execute {
        document("AndroidManifest.xml").use { manifest ->
            manifest.removePermissions(setOf(
                "android.permission.ACCESS_COARSE_LOCATION",
                "android.permission.ACCESS_FINE_LOCATION",
                "android.permission.ACCESS_BACKGROUND_LOCATION",
                "android.permission.ACCESS_MEDIA_LOCATION",
                "android.permission.ACTIVITY_RECOGNITION",
                "com.google.android.gms.permission.ACTIVITY_RECOGNITION",
                "app.morphe.android.gms.permission.ACTIVITY_RECOGNITION",
                "app.revanced.android.gms.permission.ACTIVITY_RECOGNITION",
                "android.permission.BLUETOOTH",
                "android.permission.BLUETOOTH_ADMIN",
                "android.permission.BLUETOOTH_CONNECT",
                "android.permission.BLUETOOTH_SCAN",
                "android.permission.BLUETOOTH_ADVERTISE",
                "android.permission.NEARBY_WIFI_DEVICES",
                "android.permission.ACCESS_WIFI_STATE",
                "android.permission.CHANGE_WIFI_STATE",
                "android.permission.CHANGE_WIFI_MULTICAST_STATE",
                "android.permission.NFC",
            ))
        }
    }
}

@Suppress("unused")
val restrictAppVisibilityPatch = patch(
    name = "Restrict app visibility",
    description = "Removes unrestricted installed-app queries, package size queries, usage statistics, " +
        "task inspection and cross-profile access. Android still exposes essential system and explicitly queried apps.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GOOGLE, COMPATIBILITY_GEMINI)

    execute {
        document("AndroidManifest.xml").use { manifest ->
            manifest.removePermissions(setOf(
                "android.permission.QUERY_ALL_PACKAGES",
                "android.permission.GET_PACKAGE_SIZE",
                "android.permission.PACKAGE_USAGE_STATS",
                "android.permission.GET_TASKS",
                "android.permission.REAL_GET_TASKS",
                "android.permission.READ_SYNC_SETTINGS",
                "android.permission.INTERACT_ACROSS_USERS",
                "android.permission.INTERACT_ACROSS_USERS_FULL",
                "android.permission.INTERACT_ACROSS_PROFILES",
            ))
        }
    }
}

@Suppress("unused")
val restrictMediaLibraryPatch = patch(
    name = "Restrict media library access",
    description = "Removes shared-storage and media-library permissions. Files selected through Android's " +
        "system picker can still be accessed through the URI granted by the user.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GOOGLE)

    execute {
        document("AndroidManifest.xml").use { manifest ->
            manifest.removePermissions(setOf(
                "android.permission.READ_EXTERNAL_STORAGE",
                "android.permission.WRITE_EXTERNAL_STORAGE",
                "android.permission.MANAGE_EXTERNAL_STORAGE",
                "android.permission.READ_MEDIA_IMAGES",
                "android.permission.READ_MEDIA_VIDEO",
                "android.permission.READ_MEDIA_AUDIO",
                "android.permission.READ_MEDIA_VISUAL_USER_SELECTED",
                "android.permission.ACCESS_MEDIA_LOCATION",
            ))
        }
    }
}

@Suppress("unused")
val disableSystemAssistantAccessPatch = patch(
    name = "Disable system assistant access",
    description = "Removes background hotword privileges, overlays, notification access and screenshot detection. " +
        "Disables registration of system assistant, voice keyboard, notification listener and call services.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GOOGLE)

    execute {
        // Android 14+ throws when an activity registers a screen-capture observer without the permission.
        // Both supported builds use isolated API bridge methods for registration and unregistration.
        val screenCaptureCallback = "Landroid/app/Activity\$ScreenCaptureCallback;"
        val activityType = "Landroid/app/Activity;"
        val callbackMethods = mapOf(
            "registerScreenCaptureCallback" to listOf("Ljava/util/concurrent/Executor;", screenCaptureCallback),
            "unregisterScreenCaptureCallback" to listOf(screenCaptureCallback),
        )
        val bridges = mutableMapOf<String, Method>()
        classDefForEach { classDef ->
            for (method in classDef.methods) {
                if (method.returnType != "V" || method.parameterTypes.firstOrNull() != activityType) continue
                val instructions = method.implementation?.instructions?.take(3)?.toList() ?: continue
                if (instructions.size != 2 || instructions[0].opcode != Opcode.INVOKE_VIRTUAL ||
                    instructions[1].opcode != Opcode.RETURN_VOID) continue
                val callback = (instructions[0] as? ReferenceInstruction)?.reference as? MethodReference ?: continue
                val parameters = callbackMethods[callback.name] ?: continue
                if (callback.definingClass != activityType || callback.returnType != "V" ||
                    callback.parameterTypes != parameters || method.parameterTypes != listOf(activityType) + parameters) continue
                if (bridges.put(callback.name, method) != null) {
                    throw PatchException("Multiple screen-capture bridges for ${callback.name}")
                }
            }
        }
        if (bridges.keys != callbackMethods.keys) throw PatchException("Could not verify screen-capture callback bridges")
        for (bridge in bridges.values) {
            val method = mutableClassDefBy(bridge.definingClass).methods.single {
                it.name == bridge.name && it.parameterTypes == bridge.parameterTypes && it.returnType == bridge.returnType
            }
            method.replaceInstruction(0, "nop")
        }

        document("AndroidManifest.xml").use { manifest ->
            manifest.removePermissions(setOf(
                "android.permission.CAPTURE_AUDIO_HOTWORD",
                "android.permission.CAPTURE_AUDIO_OUTPUT",
                "android.permission.CAPTURE_MEDIA_OUTPUT",
                "android.permission.MANAGE_HOTWORD_DETECTION",
                "android.permission.MANAGE_VOICE_KEYPHRASES",
                "android.permission.MANAGE_SOUND_TRIGGER",
                "android.permission.SOUND_TRIGGER_RUN_IN_BATTERY_SAVER",
                "android.permission.MANAGE_ASSISTANT_AUDIO",
                "android.permission.SYSTEM_ALERT_WINDOW",
                "android.permission.SYSTEM_APPLICATION_OVERLAY",
                "android.permission.ACCESS_NOTIFICATION_POLICY",
                "android.permission.MEDIA_CONTENT_CONTROL",
                "android.permission.DETECT_SCREEN_CAPTURE",
                "android.permission.ACCESS_COMPUTER_CONTROL",
            ))

            val systemBindingPermissions = setOf(
                "android.permission.BIND_NOTIFICATION_LISTENER_SERVICE",
                "android.permission.BIND_ACCESSIBILITY_SERVICE",
                "android.permission.BIND_VOICE_INTERACTION",
                "android.permission.BIND_INPUT_METHOD",
                "android.permission.BIND_INCALL_SERVICE",
                "android.permission.BIND_CALL_SCREENING_SERVICE",
            )
            val services = manifest.getElementsByTagName("service")
            for (index in 0 until services.length) {
                val service = services.item(index) as Element
                if (service.getAttributeNS(ANDROID_NS, "permission") !in systemBindingPermissions) continue
                // Keep the component name for code that toggles its enabled state, but remove its
                // system-service registration so enabling it cannot make it discoverable by that role.
                val filters = service.getElementsByTagName("intent-filter")
                for (filterIndex in filters.length - 1 downTo 0) {
                    service.removeChild(filters.item(filterIndex))
                }
                service.setAttributeNS(ANDROID_NS, "android:enabled", "false")
                service.setAttributeNS(ANDROID_NS, "android:exported", "false")
            }
        }
    }
}

@Suppress("unused")
val blockCameraAndMicrophonePatch = patch(
    name = "Block camera and microphone",
    description = "Removes camera and microphone permissions. Voice input, Gemini Live audio/video and " +
        "taking photos inside the app will be unavailable.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_GOOGLE)

    execute {
        document("AndroidManifest.xml").use { manifest ->
            manifest.removePermissions(setOf(
                "android.permission.CAMERA",
                "android.permission.RECORD_AUDIO",
                "android.permission.FLASHLIGHT",
                "android.permission.FOREGROUND_SERVICE_CAMERA",
                "android.permission.FOREGROUND_SERVICE_MICROPHONE",
                "android.permission.CAPTURE_AUDIO_HOTWORD",
                "android.permission.CAPTURE_AUDIO_OUTPUT",
            ))
        }
    }
}
