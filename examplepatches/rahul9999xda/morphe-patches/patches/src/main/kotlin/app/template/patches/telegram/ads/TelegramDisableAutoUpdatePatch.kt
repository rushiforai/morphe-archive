package app.template.patches.telegram.ads

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.template.patches.shared.Constants.TELEGRAM_COMPATIBILITY
import app.template.patches.shared.Constants.TELEGRAM_WEB_COMPATIBILITY
import app.template.patches.telegram.TelegramR8IsAppUpdateAvailableWebFingerprint
import app.template.patches.telegram.Telegram1342UpdateObjectStoreAndroidFingerprint
import app.template.patches.telegram.Telegram1344ShowAppUpdateWebFingerprint
import app.template.patches.telegram.Telegram1344UpdateFileProgressWebFingerprint
import app.template.patches.telegram.Telegram1344UpdateAppUpdateViewsWebFingerprint
import app.template.patches.telegram.Telegram1344UpdateObjectStoreAndroidFingerprint
import app.template.patches.telegram.Telegram1343UpdateObjectStoreAndroidFingerprint
import app.template.patches.telegram.Telegram1342UpdateObjectStoreWebFingerprint
import app.template.patches.telegram.Telegram1343UpdateObjectStoreWebFingerprint
import app.template.patches.telegram.Telegram1341UpdateObjectStoreAndroidFingerprint
import app.template.patches.telegram.Telegram1341UpdateObjectStoreWebFingerprint
import app.template.patches.telegram.Telegram1340UpdateObjectStoreNormalFingerprint
import app.template.patches.telegram.Telegram1340UpdateObjectStoreWebFingerprint
import app.template.patches.telegram.TelegramR8CheckPromoInfoInternalNormalFingerprint
import app.template.patches.telegram.TelegramR8CheckPromoInfoInternalWebFingerprint
import app.template.patches.telegram.signature.telegramSpoofDependency
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

private val sharedConfigIsAppUpdateAvailableFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/messenger/SharedConfig;",
    name = "isAppUpdateAvailable",
    returnType = "Z",
)

private val sharedConfigSetNewAppVersionAvailableFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/messenger/SharedConfig;",
    name = "setNewAppVersionAvailable",
    returnType = "Z",
    parameters = listOf("Lorg/telegram/tgnet/TLRPC\$TL_help_appUpdate;"),
)

private val messagesControllerCheckPromoInfoInternalFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/messenger/MessagesController;",
    name = "checkPromoInfoInternal",
    returnType = "V",
    parameters = listOf("Z"),
)

// Telegram 13.4.0 current R8 update-cache fields. The previous pz.j1/rz.j1
// assumptions do not exist in these APKs; retain no false current-build alias.
private val telegramR8UpdateObjectStoreAndroidFingerprint =
    Telegram1340UpdateObjectStoreNormalFingerprint
private val telegramR8UpdateObjectStoreWebFingerprint =
    Telegram1340UpdateObjectStoreWebFingerprint

// Telegram Web 13.4.3 update-response runnable. The crash log identifies
// h25.run() dereferencing TL_help_appUpdate.can_not_skip after the update cache
// was cleared by the old SPUT_OBJECT replacement.
private val telegram1343WebUpdateRunnableFingerprint = Fingerprint(
    definingClass = "Lh25;",
    name = "run",
    returnType = "V",
    parameters = emptyList(),
    filters = listOf(
        fieldAccess(
            definingClass = "Lorg/telegram/tgnet/TLRPC\$TL_help_appUpdate;",
            name = "can_not_skip",
            type = "Z",
            opcode = Opcode.IGET_BOOLEAN,
        ),
    ),
)

@Suppress("unused")
val telegramDisableAutoUpdatePatch = bytecodePatch(
    name = "Disable auto-update",
    description = "Disables Telegram update availability, update-version storage and proxy sponsor-channel insertion.",
) {
    compatibleWith(
        TELEGRAM_COMPATIBILITY,
        TELEGRAM_WEB_COMPATIBILITY,
    )
    dependsOn(telegramSpoofDependency())

    execute {
        // Do not null Telegram Web's update-response cache. Its h25.run() callback
        // dereferences TL_help_appUpdate.can_not_skip and crashes when this object
        // has been erased. Suppress that update UI runnable instead, while leaving
        // the response object intact for Telegram's other consumers.
        // Telegram Web 13.4.4 moved the update prompt into LaunchActivity.L0.
        // Suppress this UI entry point without clearing the TL_help_appUpdate object.
        val current1344WebUpdateMethod = Telegram1344ShowAppUpdateWebFingerprint.methodOrNull
        if (current1344WebUpdateMethod != null) {
            require(current1344WebUpdateMethod.accessFlags and 0x8 == 0 &&
                current1344WebUpdateMethod.returnType == "V") {
                "Telegram 13.4.4 Web app-update presenter signature changed"
            }
            current1344WebUpdateMethod.addInstructions(0, "return-void")
        }

        // Web 13.4.4 has a separate update banner/progress view. Hiding only the
        // modal presenter leaves the bottom update banner visible after a cached
        // update has already been received.
        if (current1344WebUpdateMethod != null) {
            val updateBanner = requireNotNull(Telegram1344UpdateAppUpdateViewsWebFingerprint.methodOrNull) {
                "Telegram Web 13.4.4 update banner method Lp4c.updateAppUpdateViews(I,Z)V was not found"
            }
            val updateProgress = requireNotNull(Telegram1344UpdateFileProgressWebFingerprint.methodOrNull) {
                "Telegram Web 13.4.4 update progress method Lp4c.updateFileProgress(Object[])V was not found"
            }
            updateBanner.addInstructions(0, "return-void")
            updateProgress.addInstructions(0, "return-void")
        }

        val webUpdateStore = Telegram1343UpdateObjectStoreWebFingerprint.methodOrNull
        if (webUpdateStore != null && current1344WebUpdateMethod == null) {
            val webUpdateRunnable = requireNotNull(
                telegram1343WebUpdateRunnableFingerprint.methodOrNull
            ) {
                "Telegram Web 13.4.3 update-response runnable h25.run() was not found"
            }
            webUpdateRunnable.addInstructions(0, "return-void")
        }

        val updateAvailable =
            TelegramR8IsAppUpdateAvailableWebFingerprint.methodOrNull
                ?: sharedConfigIsAppUpdateAvailableFingerprint.methodOrNull
        updateAvailable?.addInstructions(0, """
            const/4 v0, 0x0
            return v0
        """)

        // Always clear the verified update-object writes, even when a separate
        // availability predicate also resolves. The old if/else skipped these
        // writes whenever that predicate existed, allowing cached Android 13.4.4
        // update data to repopulate the popup and persistent update banner.
        val current1344AndroidUpdateStores =
            Telegram1344UpdateObjectStoreAndroidFingerprint.matchAllOrNull().orEmpty()
        if (Telegram1344UpdateObjectStoreAndroidFingerprint.methodOrNull != null) {
            require(current1344AndroidUpdateStores.isNotEmpty()) {
                "Telegram 13.4.4 Android update cache field Lj8a.e1 had no writable instructions"
            }
        }
        val updateStores = (
            current1344AndroidUpdateStores +
                Telegram1343UpdateObjectStoreAndroidFingerprint.matchAllOrNull().orEmpty() +
                // Web 13.4.3 is handled by suppressing h25.run(); never clear
                // its TL_help_appUpdate object because that callback requires it.
                Telegram1342UpdateObjectStoreAndroidFingerprint.matchAllOrNull().orEmpty() +
                Telegram1342UpdateObjectStoreWebFingerprint.matchAllOrNull().orEmpty() +
                Telegram1341UpdateObjectStoreAndroidFingerprint.matchAllOrNull().orEmpty() +
                Telegram1341UpdateObjectStoreWebFingerprint.matchAllOrNull().orEmpty() +
                telegramR8UpdateObjectStoreAndroidFingerprint.matchAllOrNull().orEmpty() +
                telegramR8UpdateObjectStoreWebFingerprint.matchAllOrNull().orEmpty()
            ).distinctBy { match -> match.method to match.instructionMatches.map { it.index } }
        if (updateStores.isNotEmpty()) {
            updateStores.forEach { match ->
                match.instructionMatches.map { it.index }.distinct().sortedDescending().forEach { index ->
                    val instruction = requireNotNull(match.method.implementation?.instructions?.elementAtOrNull(index)) {
                        "Update-cache write instruction $index disappeared before mutation"
                    }
                    val register = (instruction as? OneRegisterInstruction)?.registerA
                        ?: error("Update-cache SPUT_OBJECT at $index has no single source register")
                    val field = (instruction as? ReferenceInstruction)?.reference as? FieldReference
                        ?: error("Update-cache SPUT_OBJECT at $index has no field reference")
                    require(field.type == "Lorg/telegram/tgnet/TLRPC\$TL_help_appUpdate;") {
                        "Unexpected update-cache field type ${field.type}"
                    }
                    match.method.replaceInstruction(
                        index,
                        "const/4 v$register, 0x0\nsput-object v$register, ${field.definingClass}->${field.name}:${field.type}",
                    )
                }
            }
        } else {
            require(
                updateAvailable != null ||
                    sharedConfigSetNewAppVersionAvailableFingerprint.methodOrNull != null ||
                    telegram1343WebUpdateRunnableFingerprint.methodOrNull != null ||
                    current1344WebUpdateMethod != null
            ) {
                "Missing current Telegram update-cache and update UI hooks"
            }
        }

        // setNewAppVersionAvailable(TL_help_appUpdate) was removed/inlined by R8 in
        // 13.2.2; keep the named hook only for legacy variants where it is local.
        sharedConfigSetNewAppVersionAvailableFingerprint.methodOrNull?.addInstructions(0, """
            const/4 v0, 0x0
            return v0
        """)

        val checkPromoInfo =
            TelegramR8CheckPromoInfoInternalNormalFingerprint.methodOrNull
                ?: TelegramR8CheckPromoInfoInternalWebFingerprint.methodOrNull
                ?: messagesControllerCheckPromoInfoInternalFingerprint.methodOrNull
        checkPromoInfo?.addInstructions(0, "return-void")


    }
}
