package app.template.patches.zalo

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.patch

// Hide tab red dots (issue 130). The tab views exist once the main screen is inflated; the extension makes the "N"
// labels and Discovery's dot transparent from there and follows later text changes itself.
@Suppress("unused")
val hideTabRedDotsPatch = patch(
    name = "Hide tab red dots",
    description = "Hides the \"N\" label of every main tab and the red dot of the Discovery tab, with a switch in " +
        "Nezumi's Settings. Unread counts and the dots of other tabs stay.",
    default = true,
) {
    category("Ads & clutter")

    compatibleWith(Compatibility(
        name = "Zalo",
        packageName = "com.zing.zalo",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x0068FF,
        targets = listOf(AppTarget(version = "26.12.01")),
    ))

    dependsOn(nativeSignaturePatch)
    extendWith("extensions/extension.mpe")

    execute {
        registerApplied(PatchId.HIDE_TAB_RED_DOTS)
        hookMainTabCreated(PatchId.HIDE_TAB_RED_DOTS, "$TAB_DOTS->attach(Landroid/view/View;)V")
        attachNezumiSettings("attachHideTabRedDots")
    }
}
