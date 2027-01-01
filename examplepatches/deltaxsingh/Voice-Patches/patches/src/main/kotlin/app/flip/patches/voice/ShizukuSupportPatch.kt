package app.flip.patches.voice

import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml

/**
 * Shared internal sub-patch bundling extensions/emergency.mpe and registering the single
 * ShizukuBinderProvider, API_V23 permission, and Shizuku package visibility query.
 *
 * Depended on by Default phone app (emergency override) and Patch settings so
 * enabling any combination never creates duplicate Shizuku providers.
 */
internal val shizukuSupportPatch = patch {
    dependsOn(gmsCoreSupportPatch)

    extendWith("extensions/emergency.mpe")

    execute {
        resourceXml("AndroidManifest.xml").use { manifest ->
            val root = manifest.root
            val application = manifest.elements("application").first()
            val packageName = root.attribute("package")!!

            val existingPerms = manifest.elements("uses-permission")
                .mapNotNull { it.attribute("android:name") }
                .toSet()
            if ("moe.shizuku.manager.permission.API_V23" !in existingPerms) {
                root.insertChild(application.index, "uses-permission") {
                    setAttribute("android:name", "moe.shizuku.manager.permission.API_V23")
                }
            }

            val queries = root.children("queries").firstOrNull()
                ?: root.insertChild(application.index, "queries")
            val hasShizukuQuery = queries.children("package")
                .any { it.attribute("android:name") == "moe.shizuku.privileged.api" }
            if (!hasShizukuQuery) {
                queries.appendChild("package") {
                    setAttribute("android:name", "moe.shizuku.privileged.api")
                }
            }

            val shizukuAuthority = "$packageName.shizuku"
            val hasShizukuProvider = manifest.elements("provider")
                .any { it.attribute("android:authorities") == shizukuAuthority }
            if (!hasShizukuProvider) {
                application.appendChild("provider") {
                    setAttribute("android:name", "app.flip.emergency.ShizukuBinderProvider")
                    setAttribute("android:authorities", shizukuAuthority)
                    setAttribute("android:exported", "true")
                    setAttribute("android:multiprocess", "false")
                    setAttribute("android:permission", "android.permission.INTERACT_ACROSS_USERS_FULL")
                }
            }

            val wakeReceiverName = "app.flip.emergency.WatchdogWakeReceiver"
            val hasWakeReceiver = manifest.elements("receiver")
                .any { it.attribute("android:name") == wakeReceiverName }
            if (!hasWakeReceiver) {
                application.appendChild("receiver") {
                    setAttribute("android:name", wakeReceiverName)
                    setAttribute("android:exported", "true")
                    setAttribute("android:permission", "android.permission.INTERACT_ACROSS_USERS_FULL")
                }
            }
        }
    }
}
