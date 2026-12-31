package app.yair.patches.mysudo.account

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.morphe.patcher.util.getReference
import app.yair.patches.mysudo.backup.backupFilePatch
import app.yair.patches.mysudo.shared.Constants.COMPATIBILITY_MYSUDO
import app.yair.patches.mysudo.shared.EXTENSION
import app.yair.patches.mysudo.shared.sharedExtensionPatch
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

@Suppress("unused")
val moveAccountPatch = patch(
    name = "Move account guide",
    description = "Shows how to bring your account from the original app: by QR code from another device or from this " +
        "phone, or from a backup file. Adds a \"Share QR code\" button, and a notification that keeps the app running " +
        "while it waits. Accounts can only be created in the original app.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MYSUDO)

    // The guide has a "Restore from a file" button.
    dependsOn(sharedExtensionPatch, backupFilePatch)

    execute {
        // 1. The guide takes the place of the app's first screen.
        FIRST_SCREENS.forEach { screen ->
            screen.onCreateView.method.addInstructions(
                0,
                """
                    const-string t0, "${screen.toQrCode}"
                    invoke-static { p1, t0 }, $EXTENSION/WelcomeGuide;->create(Landroid/view/LayoutInflater;Ljava/lang/String;)Landroid/view/View;
                    move-result-object t0
                    return-object t0
                """,
            )
        }

        // 2. Its "Show QR code" button opens that screen the way the app does: find the NavController, then navigate.
        val calls = ImportButtonFingerprint.method.instructions.mapNotNull { it.getReference<MethodReference>() }
        val findController = calls.firstOrNull {
            it.parameterTypes.map(CharSequence::toString) == listOf("I", "Landroid/app/Activity;")
        } ?: throw PatchException("The code that finds the navigation was not found")
        val navigate = calls.firstOrNull {
            it.parameterTypes.size == 5 && it.parameterTypes.first().toString() == findController.returnType
        } ?: throw PatchException("The code that opens the QR code screen was not found")
        GuideNavigateFingerprint.method.addInstructions(
            0,
            """
                invoke-static { p1, p0 }, $findController
                move-result-object t0
                const/4 t1, 0x0
                const/16 t2, 0xe
                invoke-static { t0, p2, t1, t1, t2 }, $navigate
                return-void
            """,
        )

        // 3. Tell QrScreen (extension) what happens on the QR code screen.
        QrScreenCreatedFingerprint.method.addInstructions(
            0,
            "invoke-static { p1 }, $EXTENSION/QrScreen;->opened(Landroid/view/View;)V",
        )
        mapOf(
            CodeReadyFingerprint to "codeReady",
            CodeLostFingerprint to "codeLost",
            CodeScannedFingerprint to "scanned",
            ImportFinishedFingerprint to "finished",
            ImportFailedFingerprint to "failed",
            QrScreenClosedFingerprint to "closed",
        ).forEach { (fingerprint, event) ->
            fingerprint.method.addInstructions(0, "invoke-static { }, $EXTENSION/QrScreen;->$event()V")
        }

        // 4. The notification that keeps the app running. The app already has the permissions for it.
        resourceXml("AndroidManifest.xml").use { manifest ->
            val application = manifest.elements("application").first()
            application.appendChild("service") {
                setAttribute("android:name", "app.yair.extension.mysudo.WaitingService")
                setAttribute("android:exported", "false")
                setAttribute("android:foregroundServiceType", "dataSync")
            }
            application.appendChild("activity") {
                setAttribute("android:name", "app.yair.extension.mysudo.ReturnActivity")
                setAttribute("android:exported", "false")
                setAttribute("android:theme", "@android:style/Theme.Translucent.NoTitleBar")
            }
        }
    }
}
