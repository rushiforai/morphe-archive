package io.yooseemod.patches.yoosee

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import io.yooseemod.patches.shared.Constants.COMPATIBILITY_YOOSEE
import io.yooseemod.patches.shared.Constants.EXTENSION_CLASS

@Suppress("unused")
val blockPromoPatch = patch(
    name = "Block Yoosee Promo Banners & Popups",
    description = "Hides first-party promotion banners (home, my page, event, monitor), corner floating promo icons, and fullscreen promo popups (AI, community, gifts) served by NoticeMgrApiImpl.",
    default = true
) {
    compatibleWith(COMPATIBILITY_YOOSEE)

    dependsOn(yooseeModSettingsPatch)

    execute {
        val listBannerSmali = """
            invoke-static {}, $EXTENSION_CLASS->isHidePromoBanners()Z
            move-result v0
            if-eqz v0, :skip_morphe_promo_list
            invoke-static {}, Ljava/util/Collections;->emptyList()Ljava/util/List;
            move-result-object v0
            return-object v0
            :skip_morphe_promo_list
            nop
        """.trimIndent()

        val singleBannerSmali = """
            invoke-static {}, $EXTENSION_CLASS->isHidePromoBanners()Z
            move-result v0
            if-eqz v0, :skip_morphe_promo_single
            const/4 v0, 0x0
            return-object v0
            :skip_morphe_promo_single
            nop
        """.trimIndent()

        val popupSmali = """
            invoke-static {}, $EXTENSION_CLASS->isHidePromoPopups()Z
            move-result v0
            if-eqz v0, :skip_morphe_promo_popup
            const/4 v0, 0x0
            return-object v0
            :skip_morphe_promo_popup
            nop
        """.trimIndent()

        // List banners: Thiết bị (top & bottom), Của tôi (carousel), Sự kiện, Monitor
        listOf(
            NoticeMgrGetDevListTopBannerFingerprint,
            NoticeMgrGetEventPageBannerFingerprint,
            NoticeMgrGetHomeBannerFingerprint,
            NoticeMgrGetMonitorEventBannerFingerprint,
            NoticeMgrGetMonitorFloatBannerFingerprint,
            NoticeMgrGetMyBannerFingerprint
        ).forEach { fp ->
            fp.method.addInstructions(0, listBannerSmali)
        }

        // Single banner & corner floating promo widgets ("Gói năm +3 tháng", etc.)
        listOf(
            NoticeMgrGetFloatBannerFingerprint,
            NoticeMgrGetMainHeadBannerFingerprint,
            NoticeMgrObtainNextMonitorEventBannerFingerprint,
            NoticeMgrObtainNextMonitorFloatBannerFingerprint
        ).forEach { fp ->
            fp.method.addInstructions(0, singleBannerSmali)
        }

        // Fullscreen promo popups ("Hình ảnh sắc nét với AI", "Tham gia Cộng đồng...")
        listOf(
            NoticeMgrGetMainNoticeFingerprint,
            NoticeMgrGetPushMainNoticeFingerprint
        ).forEach { fp ->
            fp.method.addInstructions(0, popupSmali)
        }
    }
}
