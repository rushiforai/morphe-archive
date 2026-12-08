package id.karisma.morphepatches.patches.pr13

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.listApkEntries
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import id.karisma.morphepatches.patches.shared.Constants.COMPATIBILITY_PR13
import org.w3c.dom.Element
import java.io.RandomAccessFile
import java.util.logging.Logger

private const val RUNTIME_CLASS = "Lcom/every_bits/pr_13/bridge/Pr13BridgeRuntime;"
private const val BRIDGE_PERMISSION = "com.every_bits.pr_13.permission.PR13_BRIDGE"
private const val BRIDGE_SERVICE = "com.every_bits.pr_13.bridge.Pr13BridgeService"
private const val ANDROID_NS = "http://schemas.android.com/apk/res/android"
private const val LIBAPP_ENTRY = "lib/arm64-v8a/libapp.so"

// Verified against com.every_bits.pr_13 v3.11.0 (buildId 0451907c2eaa8467e848c0067bfe8ed4).
// 1) _CounterViewState.didChangeAppLifecycleState(resumed) at 0x581adc:
//    bl CounterCubit.syncWithWidget (0x581b1c) -> bl CounterCubit.loadPhrase (0x7ba6a4)
// 2) CounterCubit.loadPhrase at 0x7ba958:
//    bl HomeWidgetService.updatePhraseCounter (0x567004) -> nop (0xd503201f),
//    so syncWithWidget at 0x7ba970 reconciles any pending widget delta before syncing back.
private const val OFFSET_LIFECYCLE_CALL = 0x581adcL
private val EXPECTED_BL_SYNC_WITH_WIDGET = byteArrayOf(0x10, 0x00, 0x00, 0x94.toByte())
private val PATCHED_BL_LOAD_PHRASE = byteArrayOf(0xf2.toByte(), 0xe2.toByte(), 0x08, 0x94.toByte())

private const val OFFSET_LOAD_PHRASE_WIDGET_PUSH = 0x7ba958L
private val EXPECTED_BL_UPDATE_WIDGET = byteArrayOf(0xab.toByte(), 0xb1.toByte(), 0xf6.toByte(), 0x97.toByte())
private val ARM64_NOP = byteArrayOf(0x1f, 0x20, 0x03, 0xd5.toByte())

private val EXPECTED_DART_SNAPSHOT_ID = "0451907c2eaa8467e848c0067bfe8ed4".toByteArray(Charsets.US_ASCII)
private const val OFFSET_SNAPSHOT_ID = 0x2d4L

@Suppress("unused")
val pr13BridgePatch = patch(
    name = "PR 13 Bridge",
    description = "Exposes the built-in PR 13 recitations and counters via signature-protected AIDL service Pr13BridgeService.",
    default = true
) {
    compatibleWith(COMPATIBILITY_PR13)

    extendWith("extensions/extension.mpe")

    execute {
        val logger = Logger.getLogger("Pr13BridgePatch")

        // 1. Add signature permission and exported AIDL service to AndroidManifest.xml.
        document("AndroidManifest.xml").use { doc ->
            val manifest = doc.documentElement
            val existingPermissions = manifest.getElementsByTagName("permission")
            var hasPermission = false
            for (i in 0 until existingPermissions.length) {
                val el = existingPermissions.item(i) as? Element ?: continue
                if (el.getAttributeNS(ANDROID_NS, "name") == BRIDGE_PERMISSION ||
                    el.getAttribute("android:name") == BRIDGE_PERMISSION
                ) {
                    hasPermission = true
                    break
                }
            }
            if (!hasPermission) {
                val permEl = doc.createElement("permission")
                permEl.setAttribute("android:name", BRIDGE_PERMISSION)
                permEl.setAttribute("android:protectionLevel", "signature")
                val appNodes = manifest.getElementsByTagName("application")
                if (appNodes.length > 0) {
                    manifest.insertBefore(permEl, appNodes.item(0))
                } else {
                    manifest.appendChild(permEl)
                }
            }

            val appNodes = manifest.getElementsByTagName("application")
            if (appNodes.length == 0) {
                throw PatchException("AndroidManifest.xml missing <application> element")
            }
            val application = appNodes.item(0) as Element
            val existingServices = application.getElementsByTagName("service")
            var hasService = false
            for (i in 0 until existingServices.length) {
                val el = existingServices.item(i) as? Element ?: continue
                if (el.getAttributeNS(ANDROID_NS, "name") == BRIDGE_SERVICE ||
                    el.getAttribute("android:name") == BRIDGE_SERVICE
                ) {
                    hasService = true
                    break
                }
            }
            if (!hasService) {
                val serviceEl = doc.createElement("service")
                serviceEl.setAttribute("android:name", BRIDGE_SERVICE)
                serviceEl.setAttribute("android:exported", "true")
                application.appendChild(serviceEl)
            }
        }

        // 2. Attach FlutterEngine and lifecycle tracking in MainActivity.configureFlutterEngine.
        val configureMethod = ConfigureFlutterEngineFingerprint.method
        val returnIndex = configureMethod.implementation!!.instructions.lastIndex
        configureMethod.addInstructions(
            returnIndex,
            """
                invoke-static {p0, p1}, $RUNTIME_CLASS->attachFlutterEngine(Landroid/app/Activity;Ljava/lang/Object;)V
            """
        )

        // 3. If ARM64 libapp.so is present in the APK, patch _CounterViewState resume refresh
        //    so an already-open CounterPage reloads its phrase from SQLite even when another
        //    entry is selected in the home-screen widget.
        val arm64Libs = listApkEntries("lib/arm64-v8a/")
        if (arm64Libs.contains(LIBAPP_ENTRY)) {
            val libApp = resourceFile(LIBAPP_ENTRY)
            if (libApp.isFile) {
                RandomAccessFile(libApp, "rw").use { raf ->
                    val snapshotId = ByteArray(EXPECTED_DART_SNAPSHOT_ID.size)
                    raf.seek(OFFSET_SNAPSHOT_ID)
                    raf.readFully(snapshotId)
                    if (!snapshotId.contentEquals(EXPECTED_DART_SNAPSHOT_ID)) {
                        throw PatchException("Unexpected Dart snapshot build ID in $LIBAPP_ENTRY")
                    }

                    val actualLifecycleCall = ByteArray(4)
                    raf.seek(OFFSET_LIFECYCLE_CALL)
                    raf.readFully(actualLifecycleCall)
                    if (!actualLifecycleCall.contentEquals(EXPECTED_BL_SYNC_WITH_WIDGET)) {
                        throw PatchException("Unexpected instruction at 0x${OFFSET_LIFECYCLE_CALL.toString(16)} in $LIBAPP_ENTRY")
                    }

                    val actualWidgetPush = ByteArray(4)
                    raf.seek(OFFSET_LOAD_PHRASE_WIDGET_PUSH)
                    raf.readFully(actualWidgetPush)
                    if (!actualWidgetPush.contentEquals(EXPECTED_BL_UPDATE_WIDGET)) {
                        throw PatchException("Unexpected instruction at 0x${OFFSET_LOAD_PHRASE_WIDGET_PUSH.toString(16)} in $LIBAPP_ENTRY")
                    }

                    raf.seek(OFFSET_LIFECYCLE_CALL)
                    raf.write(PATCHED_BL_LOAD_PHRASE)

                    raf.seek(OFFSET_LOAD_PHRASE_WIDGET_PUSH)
                    raf.write(ARM64_NOP)
                }
            } else {
                logger.warning("$LIBAPP_ENTRY listed in APK entries but not extracted; skipping open-counter hook")
            }
        } else {
            logger.warning("$LIBAPP_ENTRY not present in target APK; skipping open-counter hook")
        }
    }
}
