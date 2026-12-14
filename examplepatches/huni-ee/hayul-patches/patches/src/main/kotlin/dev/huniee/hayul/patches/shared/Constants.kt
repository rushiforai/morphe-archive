
package dev.huniee.hayul.patches.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    const val SHARED_USER_ID = "seola.patcher.abcde.shared"

    const val FACTORY_TYPE = "Ldev/seola/apppatcher/stub/PatcherAppComponentFactory;"
    const val FACTORY_NAME = "dev.seola.apppatcher.stub.PatcherAppComponentFactory"

    val COMPATIBILITY_KAKAOTALK = Compatibility(
        name = "KakaoTalk",
        packageName = "com.kakao.talk",
        description = "Supports KakaoTalk versions 11.0.0 to 26.10.2.",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0xFEE500,
        signatures = setOf(
            "2b06cc3d47782d7c497c07f17cb5f859cd6bbcb66829f3e67b96b7a44820d2ce"
        ),
        targets = listOf(

            // 11.0.x
            AppTarget(
                version = "11.0.0",
                minSdk = 28
            ),
            AppTarget(
                version = "11.0.1",
                minSdk = 28
            ),
            AppTarget(
                version = "11.0.2",
                minSdk = 28
            ),
            AppTarget(
                version = "11.0.3",
                minSdk = 28
            ),

            // 11.1.x
            AppTarget(
                version = "11.1.0",
                minSdk = 28
            ),
            AppTarget(
                version = "11.1.1",
                minSdk = 28
            ),
            AppTarget(
                version = "11.1.2",
                minSdk = 28
            ),

            // 11.2.x
            AppTarget(
                version = "11.2.0",
                minSdk = 28
            ),
            AppTarget(
                version = "11.2.1",
                minSdk = 28
            ),
            AppTarget(
                version = "11.2.2",
                minSdk = 28
            ),

            // 11.3.x
            AppTarget(
                version = "11.3.0",
                minSdk = 28
            ),
            AppTarget(
                version = "11.3.1",
                minSdk = 28
            ),
            AppTarget(
                version = "11.3.2",
                minSdk = 28
            ),

            // 11.4.x
            AppTarget(
                version = "11.4.0",
                minSdk = 28
            ),
            AppTarget(
                version = "11.4.1",
                minSdk = 28
            ),
            AppTarget(
                version = "11.4.2",
                minSdk = 28
            ),

            // 25.2.x
            AppTarget(
                version = "25.2.0",
                minSdk = 28
            ),
            AppTarget(
                version = "25.2.1",
                minSdk = 28
            ),

            // 25.3.x
            AppTarget(
                version = "25.3.0",
                minSdk = 28
            ),
            AppTarget(
                version = "25.3.5",
                minSdk = 28
            ),

            // 25.4.x
            AppTarget(
                version = "25.4.0",
                minSdk = 28
            ),
            AppTarget(
                version = "25.4.1",
                minSdk = 28
            ),
            AppTarget(
                version = "25.4.2",
                minSdk = 28
            ),
            AppTarget(
                version = "25.4.3",
                minSdk = 28
            ),

            // 25.5.x
            AppTarget(
                version = "25.5.1",
                minSdk = 28
            ),

            // 25.6.x
            AppTarget(
                version = "25.6.0",
                minSdk = 28
            ),
            AppTarget(
                version = "25.6.1",
                minSdk = 28
            ),
            AppTarget(
                version = "25.6.2",
                minSdk = 28
            ),
            AppTarget(
                version = "25.6.5",
                minSdk = 28
            ),
            AppTarget(
                version = "25.6.6",
                minSdk = 28
            ),

            // 25.7.x
            AppTarget(
                version = "25.7.0",
                minSdk = 28
            ),
            AppTarget(
                version = "25.7.1",
                minSdk = 28
            ),
            AppTarget(
                version = "25.7.2",
                minSdk = 28
            ),
            AppTarget(
                version = "25.7.3",
                minSdk = 28
            ),

            // 25.8.x
            AppTarget(
                version = "25.8.1",
                minSdk = 28
            ),
            AppTarget(
                version = "25.8.2",
                minSdk = 28
            ),
            AppTarget(
                version = "25.8.3",
                minSdk = 28
            ),

            // 25.9.x
            AppTarget(
                version = "25.9.0",
                minSdk = 28
            ),
            AppTarget(
                version = "25.9.1",
                minSdk = 28
            ),
            AppTarget(
                version = "25.9.2",
                minSdk = 28
            ),

            // 25.10.x
            AppTarget(
                version = "25.10.0",
                minSdk = 28
            ),
            AppTarget(
                version = "25.10.1",
                minSdk = 28
            ),

            // 25.11.x
            AppTarget(
                version = "25.11.0",
                minSdk = 28
            ),
            AppTarget(
                version = "25.11.1",
                minSdk = 28
            ),
            AppTarget(
                version = "25.11.2",
                minSdk = 28
            ),

            // 26.1.x
            AppTarget(
                version = "26.1.0",
                minSdk = 29
            ),
            AppTarget(
                version = "26.1.1",
                minSdk = 29
            ),
            AppTarget(
                version = "26.1.2",
                minSdk = 29
            ),
            AppTarget(
                version = "26.1.3",
                minSdk = 29
            ),

            // 26.2.x
            AppTarget(
                version = "26.2.0",
                minSdk = 29
            ),
            AppTarget(
                version = "26.2.1",
                minSdk = 29
            ),
            AppTarget(
                version = "26.2.2",
                minSdk = 29
            ),

            // 26.3.x
            AppTarget(
                version = "26.3.0",
                minSdk = 29
            ),
            AppTarget(
                version = "26.3.1",
                minSdk = 29
            ),
            AppTarget(
                version = "26.3.2",
                minSdk = 29
            ),

            // 26.4.x
            AppTarget(
                version = "26.4.0",
                minSdk = 29
            ),
            AppTarget(
                version = "26.4.1",
                minSdk = 29
            ),
            AppTarget(
                version = "26.4.2",
                minSdk = 29
            ),

            // 26.5.x
            AppTarget(
                version = "26.5.1",
                minSdk = 29
            ),
            AppTarget(
                version = "26.5.2",
                minSdk = 29
            ),
            AppTarget(
                version = "26.5.3",
                minSdk = 29
            ),

            // 26.6.x
            AppTarget(
                version = "26.6.0",
                minSdk = 29
            ),
            AppTarget(
                version = "26.6.1",
                minSdk = 29
            ),
            AppTarget(
                version = "26.6.2",
                minSdk = 29
            ),
            AppTarget(
                version = "26.6.3",
                minSdk = 29
            ),

            // 26.7.x
            AppTarget(
                version = "26.7.0",
                minSdk = 29
            ),
            AppTarget(
                version = "26.7.1",
                minSdk = 29
            ),
            AppTarget(
                version = "26.7.2",
                minSdk = 29
            ),

            // 26.8.x
            AppTarget(
                version = "26.8.0",
                minSdk = 29
            ),
            AppTarget(
                version = "26.8.1",
                minSdk = 29
            ),
            AppTarget(
                version = "26.8.2",
                minSdk = 29
            ),
            AppTarget(
                version = "26.8.3",
                minSdk = 29
            ),

            // 26.9.x
            AppTarget(
                version = "26.9.0",
                minSdk = 29
            ),
            AppTarget(
                version = "26.9.1",
                minSdk = 29
            ),
            AppTarget(
                version = "26.9.2",
                minSdk = 29
            ),

            // 26.10.x
            AppTarget(
                version = "26.10.0",
                minSdk = 29
            ),
            AppTarget(
                version = "26.10.1",
                minSdk = 29
            ),
            AppTarget(
                version = "26.10.2",
                minSdk = 29,
            )
        )
    )

    val COMPATIBILITY_TERMUX = Compatibility(
        name = "Termux",
        packageName = "com.termux",
        description = "Supports Termux Google Play versions 2025.01.18 to 2026.10.09.",
        apkFileType = ApkFileType.APKM,
        signatures = setOf(
            "738f0a30a04d3c8a1be304af18d0779bcf3ea88fb60808f657a3521861c2ebf9"
        ),
        targets = listOf(
            AppTarget(
                version = "googleplay.2025.01.18",
                minSdk = 30
            ),
            AppTarget(
                version = "googleplay.2025.10.05",
                minSdk = 30
            ),
            AppTarget(
                version = "googleplay.2026.01.07",
                minSdk = 30
            ),
            AppTarget(
                version = "googleplay.2026.02.11",
                minSdk = 30
            ),
            AppTarget(
                version = "googleplay.2026.06.21",
                minSdk = 30
            ),
            AppTarget(
                version = "googleplay.2026.10.09",
                minSdk = 30
            )
        )
    )
}