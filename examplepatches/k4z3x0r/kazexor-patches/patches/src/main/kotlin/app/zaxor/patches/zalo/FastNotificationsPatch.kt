/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.patches.zalo

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import org.w3c.dom.Element

private object FastNotifFcmMessageFingerprint : Fingerprint(
    definingClass = "Lcom/zing/zalo/service/ZaloFirebaseMessagingService;",
    returnType = "V",
    parameters = listOf("Lcom/google/firebase/messaging/RemoteMessage;"),
)

private object FastNotifSocketReconnectFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Landroid/content/Context;", "I"),
    filters = listOf(
        string("scheduleReconnect: %d"),
        string("com.zing.zalo.socketconnection.RECONNECT"),
        string("SocketConnection"),
    ),
)

private object FastNotifSocketCheckReconnectFingerprint : Fingerprint(
    returnType = "V",
    parameters = emptyList(),
    filters = listOf(
        string("Checking reconnecting if necessary: isConnected("),
    ),
)

private val REQUIRED_FAST_NOTIF_PERMISSIONS = listOf(
    "android.permission.REQUEST_IGNORE_BATTERY_OPTIMIZATIONS",
    "android.permission.FOREGROUND_SERVICE",
    "android.permission.FOREGROUND_SERVICE_SPECIAL_USE",
    "android.permission.WAKE_LOCK",
    "android.permission.ACCESS_NETWORK_STATE",
)

/** Idempotently ensures required permissions and declares the opt-in specialUse Keep-Alive service. */
private val fastNotificationsManifestPatch = patch {
    execute {
        document("AndroidManifest.xml").use { doc ->
            val manifest = doc.documentElement

            // 1. Idempotently ensure all permissions needed by Fast Notifications & Keep-Alive.
            val existingPerms = HashSet<String>()
            val perms = manifest.getElementsByTagName("uses-permission")
            for (i in 0 until perms.length) {
                val name = (perms.item(i) as? Element)?.getAttribute("android:name")
                if (!name.isNullOrEmpty()) existingPerms.add(name)
            }
            for (required in REQUIRED_FAST_NOTIF_PERMISSIONS) {
                if (required !in existingPerms) {
                    val perm = doc.createElement("uses-permission")
                    perm.setAttribute("android:name", required)
                    manifest.appendChild(perm)
                }
            }

            // 2. Declare FastPushKeepAliveService (exported=false, foregroundServiceType=specialUse).
            val application = manifest.getElementsByTagName("application").item(0) as Element
            val services = application.getElementsByTagName("service")
            val hasService = (0 until services.length).any { i ->
                (services.item(i) as? Element)?.getAttribute("android:name") == FAST_PUSH_KEEP_ALIVE_SERVICE_CLASS
            }
            if (!hasService) {
                val service = doc.createElement("service")
                service.setAttribute("android:name", FAST_PUSH_KEEP_ALIVE_SERVICE_CLASS)
                service.setAttribute("android:exported", "false")
                service.setAttribute("android:foregroundServiceType", "specialUse")
                val prop = doc.createElement("property")
                prop.setAttribute("android:name", "android.app.PROPERTY_SPECIAL_USE_FGS_SUBTYPE")
                prop.setAttribute("android:value", "Keep Zalo push socket awake for instant message delivery")
                service.appendChild(prop)
                application.appendChild(service)
            }
        }
    }
}

@Suppress("unused")
val fastNotificationsPatch = patch(
    name = "Fast notifications",
    description = "Accelerates Zalo push and message notifications on Non-Root Android: holds a rate-budgeted 8s " +
        "partial WakeLock on FCM wakeup, clamps chat socket reconnect backoff to 15s max while online, adds an " +
        "opt-in silent Keep-Alive foreground service with instant network-change reconnect, and provides 1-tap " +
        "Doze exemption & Messages channel settings in Zaxor Settings.",
    default = true,
) {
    compatibleWith(Compatibility(
        name = "Zalo",
        packageName = "com.zing.zalo",
        description = "Fast and reliable messaging, HD voice and video calls, file sharing, and social moments.",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x0068FF,
        targets = listOf(AppTarget(version = "26.12.01", minSdk = 32), AppTarget(version = null, minSdk = 26, isExperimental = true)),
    ))

    dependsOn(nativeSignaturePatch, fastNotificationsManifestPatch)
    extendWith("extensions/zalo.mpe")

    execute {
        registerApplied(PatchId.FAST_NOTIFICATIONS, selfReportedHook = true)

        // 1. Install main-process foreground-only ActivityLifecycleCallbacks in MainApplication.attachBaseContext.
        val attach = mainApplicationAttachBaseContext()
        var insertIdx = attachBaseContextSuperIndex(attach) + 1
        if ((attach.implementation!!.instructions.getOrNull(insertIdx) as? ReferenceInstruction)
                ?.reference?.toString() == "$ZAXOR_LOG->install(Landroid/content/Context;)V") {
            insertIdx++
        }
        attach.addInstructions(
            insertIdx,
            "invoke-static {p0}, $FAST_NOTIFICATIONS->install(Landroid/content/Context;)V",
        )
        registerTouched(PatchId.FAST_NOTIFICATIONS, attach)

        // 2. Hook ZaloFirebaseMessagingService.onMessageReceived(RemoteMessage) for bounded 8s FCM WakeLock.
        check(FastNotifFcmMessageFingerprint.matchAll(1..1).size == 1)
        val fcmMethod = FastNotifFcmMessageFingerprint.method
        check(!AccessFlags.STATIC.isSet(fcmMethod.accessFlags)) {
            "Expected non-static FCM receiver method: ${fcmMethod.name}"
        }
        fcmMethod.addInstruction(
            0,
            "invoke-static/range {p0 .. p0}, $FAST_NOTIFICATIONS->onFcmMessageReceived(Landroid/content/Context;)V",
        )
        registerTouched(PatchId.FAST_NOTIFICATIONS, fcmMethod)

        // 3. Hook main chat SocketConnection.scheduleReconnect(Context, int) to clamp reconnect backoff.
        check(FastNotifSocketReconnectFingerprint.matchAll(1..1).size == 1)
        val reconnectMethod = FastNotifSocketReconnectFingerprint.method
        val socketClass = FastNotifSocketReconnectFingerprint.classDef
        check(!AccessFlags.STATIC.isSet(reconnectMethod.accessFlags)) {
            "Expected non-static scheduleReconnect method: ${reconnectMethod.name}"
        }
        check(reconnectMethod.implementation!!.registerCount <= 255) {
            "scheduleReconnect register count exceeds 8-bit move-result encoding"
        }
        reconnectMethod.addInstructions(
            0,
            """
                invoke-static/range {p1 .. p2}, $FAST_NOTIFICATIONS->clampReconnectDelayMs(Landroid/content/Context;I)I
                move-result p2
            """.trimIndent(),
        )
        registerTouched(PatchId.FAST_NOTIFICATIONS, reconnectMethod)

        // 4. Structurally resolve and bake main socket class, static instance field (never constructs prematurely),
        //    and idempotent checkReconnect method.
        val instanceFields = socketClass.staticFields.filter { f -> f.type == socketClass.type }
        check(instanceFields.size == 1) {
            "Expected 1 static singleton field on ${socketClass.type}, found ${instanceFields.size}"
        }
        check(FastNotifSocketCheckReconnectFingerprint.matchAll(1..1).size == 1)
        val checkReconnect = FastNotifSocketCheckReconnectFingerprint.method
        check(checkReconnect.definingClass == socketClass.type) {
            "Socket checkReconnect definingClass ${checkReconnect.definingClass} != ${socketClass.type}"
        }
        val socketBinaryName = socketClass.type.removePrefix("L").removeSuffix(";").replace('/', '.')
        bakeStringStub(FAST_NOTIFICATIONS, "bakedSocketClass", socketBinaryName)
        bakeStringStub(FAST_NOTIFICATIONS, "bakedSocketInstanceField", instanceFields.single().name)
        bakeStringStub(FAST_NOTIFICATIONS, "bakedSocketReconnectMethod", checkReconnect.name)

        attachZaxorSettings("attachFastNotifications")
    }
}
