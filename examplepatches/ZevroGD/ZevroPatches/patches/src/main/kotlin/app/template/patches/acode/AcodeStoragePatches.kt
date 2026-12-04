package app.template.patches.acode

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.util.addMethod
import app.morphe.patcher.util.registersUsed
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import com.android.tools.smali.dexlib2.AccessFlags

private const val PROVIDER = "Lcom/foxdebug/acode/rk/exec/terminal/AlpineDocumentProvider;"
private const val MAIN_ACTIVITY = "Lcom/foxdebug/acode/MainActivity;"
private const val ANDROID_NAMESPACE = "http://schemas.android.com/apk/res/android"

private object AcodeDeleteDocumentFingerprint : Fingerprint(
    definingClass = PROVIDER,
    name = "deleteDocument",
    returnType = "V",
    parameters = listOf("Ljava/lang/String;"),
    filters = listOf(
        methodCall(
            definingClass = "Ljava/io/File;",
            name = "delete",
            returnType = "Z",
        ),
    ),
)

private object AcodeMainActivityOnCreateFingerprint : Fingerprint(
    definingClass = MAIN_ACTIVITY,
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
    filters = listOf(
        methodCall(
            definingClass = "Lorg/apache/cordova/CordovaActivity;",
            name = "onCreate",
            returnType = "V",
        ),
    ),
)

/** Internal dependency: add the permission before the visible storage patch runs. */
private val acodeAllFilesPermissionDependency = resourcePatch {
    execute {
        document("AndroidManifest.xml").use { manifest ->
            val root = manifest.documentElement
            val permissions = root.getElementsByTagName("uses-permission")
            val alreadyDeclared = (0 until permissions.length).any { index ->
                val element = permissions.item(index) as? org.w3c.dom.Element
                element?.getAttributeNS(ANDROID_NAMESPACE, "name") ==
                    "android.permission.MANAGE_EXTERNAL_STORAGE"
            }

            if (!alreadyDeclared) {
                val permission = manifest.createElement("uses-permission")
                permission.setAttributeNS(
                    ANDROID_NAMESPACE,
                    "android:name",
                    "android.permission.MANAGE_EXTERNAL_STORAGE",
                )
                root.insertBefore(permission, root.firstChild)
            }
        }
    }
}

/**
 * Declares all-files access, opens Android's all-files access settings page at startup
 * when missing, and enables recursive folder deletion.
 */
val acodeStorageImprovementsPatch = bytecodePatch(
    name = "Acode storage improvements",
    description = "Opens Android's All files access settings on startup when permission is missing, and enables recursive folder deletion.",
) {
    compatibleWith(acodeCompatibility)
    dependsOn(acodeAllFilesPermissionDependency)

    execute {
        val deleteCall = AcodeDeleteDocumentFingerprint.instructionMatches.single()
        val fileRegister = deleteCall.instruction.registersUsed.single()

        AcodeDeleteDocumentFingerprint.method.replaceInstruction(
            deleteCall.index,
            "invoke-static { v$fileRegister }, $PROVIDER->deleteRecursive(Ljava/io/File;)Z",
        )

        mutableClassDefBy(PROVIDER).addMethod(
            name = "deleteRecursive",
            accessFlags = listOf(AccessFlags.PRIVATE, AccessFlags.STATIC),
            returnType = "Z",
            parameters = listOf("Ljava/io/File;"),
            smali = """
                invoke-virtual {p0}, Ljava/io/File;->toPath()Ljava/nio/file/Path;
                move-result-object v0
                invoke-static {v0}, Ljava/nio/file/Files;->isSymbolicLink(Ljava/nio/file/Path;)Z
                move-result v0
                if-nez v0, :delete
                invoke-virtual {p0}, Ljava/io/File;->isDirectory()Z
                move-result v0
                if-eqz v0, :delete
                invoke-virtual {p0}, Ljava/io/File;->listFiles()[Ljava/io/File;
                move-result-object v1
                if-eqz v1, :delete
                const/4 v2, 0x0
                array-length v3, v1
                :loop
                if-ge v2, v3, :delete
                aget-object v4, v1, v2
                invoke-static {v4}, $PROVIDER->deleteRecursive(Ljava/io/File;)Z
                add-int/lit8 v2, v2, 0x1
                goto :loop
                :delete
                invoke-virtual {p0}, Ljava/io/File;->delete()Z
                move-result v0
                return v0
            """.trimIndent(),
        )

        mutableClassDefBy(MAIN_ACTIVITY).addMethod(
            name = "requestAllFilesAccessIfNeeded",
            accessFlags = listOf(AccessFlags.PRIVATE),
            returnType = "V",
            smali = """
                # Avoid a Build.VERSION guard: this API is only available on Android 11+,
                # the minimum OS where MANAGE_EXTERNAL_STORAGE can be requested.
                invoke-static {}, Landroid/os/Environment;->isExternalStorageManager()Z
                move-result v0
                if-nez v0, :done

                new-instance v0, Landroid/content/Intent;
                const-string v1, "android.settings.MANAGE_ALL_FILES_ACCESS_PERMISSION"
                invoke-direct {v0, v1}, Landroid/content/Intent;-><init>(Ljava/lang/String;)V

                invoke-virtual {p0}, Landroid/app/Activity;->getPackageManager()Landroid/content/pm/PackageManager;
                move-result-object v2
                invoke-virtual {v0, v2}, Landroid/content/Intent;->resolveActivity(Landroid/content/pm/PackageManager;)Landroid/content/ComponentName;
                move-result-object v3
                if-nez v3, :launch

                new-instance v0, Landroid/content/Intent;
                const-string v1, "android.settings.APPLICATION_DETAILS_SETTINGS"
                invoke-direct {v0, v1}, Landroid/content/Intent;-><init>(Ljava/lang/String;)V
                invoke-virtual {p0}, Landroid/app/Activity;->getPackageName()Ljava/lang/String;
                move-result-object v1
                const-string v2, "package"
                const/4 v3, 0x0
                invoke-static {v2, v1, v3}, Landroid/net/Uri;->fromParts(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Landroid/net/Uri;
                move-result-object v1
                invoke-virtual {v0, v1}, Landroid/content/Intent;->setData(Landroid/net/Uri;)Landroid/content/Intent;
                invoke-virtual {p0}, Landroid/app/Activity;->getPackageManager()Landroid/content/pm/PackageManager;
                move-result-object v2
                invoke-virtual {v0, v2}, Landroid/content/Intent;->resolveActivity(Landroid/content/pm/PackageManager;)Landroid/content/ComponentName;
                move-result-object v3
                if-eqz v3, :done

                :launch
                invoke-virtual {p0, v0}, Landroid/app/Activity;->startActivity(Landroid/content/Intent;)V
                :done
                return-void
            """.trimIndent(),
        )

        val superOnCreate = AcodeMainActivityOnCreateFingerprint.instructionMatches.single()
        AcodeMainActivityOnCreateFingerprint.method.addInstructions(
            superOnCreate.index + 1,
            "invoke-direct { p0 }, $MAIN_ACTIVITY->requestAllFilesAccessIfNeeded()V",
        )
    }
}
