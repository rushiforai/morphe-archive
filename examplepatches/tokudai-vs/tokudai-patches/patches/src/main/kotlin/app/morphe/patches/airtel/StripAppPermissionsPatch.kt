/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */
package app.morphe.patches.airtel

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml

private val airtelCompatibility = Compatibility(
    packageName = "com.myairtelapp",
    name = "Airtel",
)

private val allowedPermissions = setOf(
    "android.permission.POST_NOTIFICATIONS",
    "android.permission.INTERNET",
    "android.permission.ACCESS_NETWORK_STATE",
    "android.permission.ACCESS_WIFI_STATE",
    "android.permission.WAKE_LOCK",
    "android.permission.FOREGROUND_SERVICE",
    "android.permission.FOREGROUND_SERVICE_SPECIAL_USE",
    "android.permission.RECEIVE_BOOT_COMPLETED",
    "android.permission.VIBRATE",
    "android.permission.USE_BIOMETRIC",
    "android.permission.USE_FINGERPRINT",
    "com.google.android.c2dm.permission.RECEIVE",
)

@Suppress("unused")
val stripAppPermissionsPatch = patch(
    name = "Strip app permissions",
    description = "Removes unnecessary manifest permissions and disables the contextual permissions prompt.",
) {
    compatibleWith(airtelCompatibility)

    execute {
        resourceXml("AndroidManifest.xml").use { manifest ->
            val permissionTags = setOf("uses-permission", "uses-permission-sdk-23")
            val disallowedPermissions = manifest.elements()
                .filter { it.tag in permissionTags && it.attribute("android:name") !in allowedPermissions }
                .toList()
            disallowedPermissions.forEach { it.remove() }
        }

        val permissionHelperClass = mutableClassDefBy("LLj/k;")

        val buildDialogMethod = permissionHelperClass.methods.firstOrNull {
            it.name == "e" &&
                it.returnType == "Lcom/myairtelapp/permission/ContextualPermissionDialogData;" &&
                it.parameterTypes == listOf("Ljava/util/List;", "Ljava/util/List;", "Z")
        } ?: throw PatchException(
            "Could not find method: LLj/k;->e(Ljava/util/List;Ljava/util/List;Z)" +
                "Lcom/myairtelapp/permission/ContextualPermissionDialogData;",
        )

        buildDialogMethod.addInstructions(
            0,
            """
                const/4 v0, 0x0
                return-object v0
            """.trimIndent(),
        )

        val showDialogMethod = permissionHelperClass.methods.firstOrNull {
            it.name == "o" &&
                it.returnType == "V" &&
                it.parameterTypes == listOf(
                    "Landroidx/fragment/app/FragmentActivity;",
                    "Z",
                    "Ljava/util/List;",
                    "Ljava/lang/String;",
                    "LLj/j;",
                    "Ljava/util/HashMap;",
                    "Ljava/util/List;",
                )
        } ?: throw PatchException(
            "Could not find method: LLj/k;->o(Landroidx/fragment/app/FragmentActivity;Z" +
                "Ljava/util/List;Ljava/lang/String;LLj/j;Ljava/util/HashMap;Ljava/util/List;)V",
        )

        showDialogMethod.addInstructions(0, "return-void")
    }
}
