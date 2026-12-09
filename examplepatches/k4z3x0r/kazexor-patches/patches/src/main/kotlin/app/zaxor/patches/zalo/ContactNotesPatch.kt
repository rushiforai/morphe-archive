package app.zaxor.patches.zalo

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.patch

@Suppress("unused")
val contactNotesPatch = patch(
    name = "Contact notes",
    description = "Attach private offline notes (bank numbers, VIP details, reminders) to any contact or group via Chat Info and Conversation long-press menu, with a searchable Notes Vault in Zaxor Settings.",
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

    dependsOn(nativeSignaturePatch, chatInfoRowsPatch)
    extendWith("extensions/zalo.mpe")

    execute {
        registerApplied(PatchId.CONTACT_NOTES, selfReportedHook = true)
        installSharedConversationMenuHook(PatchId.CONTACT_NOTES)
        enableConversationMenuContributor("isContactNotesPatchApplied")
        registerChatInfoRowFeature(PatchId.CONTACT_NOTES, CONTACT_NOTES)
        attachZaxorSettings("attachContactNotes")
    }
}
