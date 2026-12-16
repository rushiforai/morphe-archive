package app.scytalezero.morphe.shark

import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.stringOption
import app.morphe.patches.all.misc.fix.changepackageinstaller.changePackageInstallerPatch

val changeInstallerSourcePatch = patch(
    name = "Change installer source",
    description = "Spoofs the installer source so SharkClean appears to be installed from an app store.",
    default = true,
) {
    compatibleWith(Constants.SHARKCLEAN)

    val packageInstallerName = stringOption(
        key = "packageInstallerName",
        default = "com.android.vending",
        values = mapOf(
            "Google Play" to "com.android.vending",
            "Samsung Galaxy Store" to "com.sec.android.app.samsungapps",
            "Amazon Appstore" to "com.amazon.venezia",
            "Huawei AppGallery" to "com.huawei.appmarket",
            "Xiaomi GetApps" to "com.xiaomi.mipicks",
        ),
        title = "Spoofed package installer name",
    )

    dependsOn(changePackageInstallerPatch { packageInstallerName.value!! })
}