package dev.filmcraft.patches.neofilm.freeonly

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.literal
import app.morphe.patcher.methodCall
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resourceLiteral
import app.morphe.patcher.string

internal object SubscriptionIsProFlowEmitFingerprint : Fingerprint(
    definingClass = "Lcom/zerodev/neofilm/data/subscription/UserSubscriptionRepositoryImpl\$special\$\$inlined\$map\$1\$2;",
    name = "emit",
    isStatic = false,
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;", "L"),
    filters = listOf(
        methodCall(
            definingClass = "Ljava/lang/Boolean;",
            name = "valueOf",
            parameters = listOf("Z"),
            returnType = "Ljava/lang/Boolean;"
        )
    )
)

internal object PaywallNavigationLambdaFingerprint : Fingerprint(
    name = "invoke",
    isStatic = false,
    returnType = "Ljava/lang/Object;",
    parameters = emptyList(),
    filters = listOf(
        string("paywall?isFromOnboarding=false"),
        string("onboarding"),
        string("paywall?isFromOnboarding=true"),
        string("darkroom/{frameId}")
    )
)

internal object ProBannerComposableFingerprint : Fingerprint(
    isStatic = true,
    returnType = "V",
    filters = listOf(
        resourceLiteral(ResourceType.STRING, "pro_banner_title"),
        resourceLiteral(ResourceType.STRING, "pro_banner_desc")
    )
)

internal object FilmMoodFilterStocksFingerprint : Fingerprint(
    definingClass = "Lcom/zerodev/neofilm/data/film/FilmMood\$Companion;",
    name = "filterStocks",
    isStatic = false,
    returnType = "Ljava/util/List;",
    parameters = listOf("Ljava/util/List;", "Lcom/zerodev/neofilm/data/film/FilmMood;")
)

internal object FilmMoodAvailableMoodsFingerprint : Fingerprint(
    definingClass = "Lcom/zerodev/neofilm/data/film/FilmMood\$Companion;",
    name = "availableMoods",
    isStatic = false,
    returnType = "Ljava/util/List;",
    parameters = listOf("Ljava/util/List;")
)

internal object RecipeLabPanelFingerprint : Fingerprint(
    isStatic = true,
    returnType = "V",
    filters = listOf(
        resourceLiteral(ResourceType.STRING, "recipe_panel_header"),
        resourceLiteral(ResourceType.STRING, "recipe_panel_lab"),
        resourceLiteral(ResourceType.STRING, "recipe_tab_leaks"),
        resourceLiteral(ResourceType.STRING, "recipe_tab_flaws"),
        resourceLiteral(ResourceType.STRING, "recipe_tab_emulsion")
    )
)

internal object CameraFilmSelectorDrawerFingerprint : Fingerprint(
    isStatic = true,
    returnType = "V",
    filters = listOf(
        resourceLiteral(ResourceType.STRING, "camera_film_select_title"),
        resourceLiteral(ResourceType.STRING, "film_panel_action_import_lut"),
        resourceLiteral(ResourceType.DRAWABLE, "pro"),
        resourceLiteral(ResourceType.STRING, "common_pro_badge")
    )
)

internal object DarkroomOverflowMenuFingerprint : Fingerprint(
    name = "invoke",
    isStatic = false,
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;", "Ljava/lang/Object;", "Ljava/lang/Object;"),
    filters = listOf(
        string("\$this\$DropdownMenu"),
        literal(-1011766653),
        literal(1329687813)
    )
)

internal object SettingsStorageCardFingerprint : Fingerprint(
    name = "invoke",
    isStatic = false,
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;", "Ljava/lang/Object;", "Ljava/lang/Object;"),
    filters = listOf(
        string("\$this\$SettingsGroupCard"),
        resourceLiteral(ResourceType.STRING, "settings_auto_save_title"),
        resourceLiteral(ResourceType.STRING, "settings_custom_stamp_title")
    )
)

internal object SettingsHardwareCardFingerprint : Fingerprint(
    name = "invoke",
    isStatic = false,
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;", "Ljava/lang/Object;", "Ljava/lang/Object;"),
    filters = listOf(
        string("\$this\$SettingsGroupCard"),
        resourceLiteral(ResourceType.STRING, "settings_body_finish_title"),
        resourceLiteral(ResourceType.STRING, "settings_shutter_button_title")
    )
)

internal object SettingsSoundCardFingerprint : Fingerprint(
    name = "invoke",
    isStatic = false,
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;", "Ljava/lang/Object;", "Ljava/lang/Object;"),
    filters = listOf(
        string("\$this\$SettingsGroupCard"),
        resourceLiteral(ResourceType.STRING, "settings_shutter_sound_title"),
        resourceLiteral(ResourceType.STRING, "settings_shutter_profile_title")
    )
)

internal object SettingsStyleTileCardFingerprint : Fingerprint(
    isStatic = true,
    returnType = "V",
    parameters = listOf("Ljava/lang/String;", "Z", "Z", "L", "L", "L", "L", "I"),
    filters = listOf(
        resourceLiteral(ResourceType.DRAWABLE, "pro"),
        resourceLiteral(ResourceType.STRING, "common_pro_badge")
    )
)

internal object PainterResourceFingerprint : Fingerprint(
    isStatic = true,
    parameters = listOf("I", "L"),
    filters = listOf(
        methodCall(
            definingClass = "Landroid/content/Context;",
            name = "getResources",
            parameters = emptyList(),
            returnType = "Landroid/content/res/Resources;"
        ),
        methodCall(
            definingClass = "Landroid/content/res/Resources;",
            name = "getValue",
            returnType = "V"
        )
    )
)

internal object ComposeImageComposableFingerprint : Fingerprint(
    isStatic = true,
    returnType = "V",
    parameters = listOf("L", "Ljava/lang/String;", "L", "L", "L", "F", "L", "L", "I", "I"),
    filters = listOf(
        literal(1142754848)
    )
)

internal object ProBadgeAndPillLambdaFingerprint : Fingerprint(
    name = "invoke",
    isStatic = false,
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;", "Ljava/lang/Object;"),
    filters = listOf(
        literal(-1570796549),
        resourceLiteral(ResourceType.STRING, "common_pro"),
        resourceLiteral(ResourceType.STRING, "darkroom_menu_import_lut"),
        resourceLiteral(ResourceType.DRAWABLE, "pro"),
        resourceLiteral(ResourceType.STRING, "common_pro_badge")
    )
)

internal object StudioExportButtonContentFingerprint : Fingerprint(
    name = "invoke",
    isStatic = false,
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;", "Ljava/lang/Object;", "Ljava/lang/Object;"),
    filters = listOf(
        string("\$this\$BoxWithConstraints"),
        resourceLiteral(ResourceType.STRING, "studio_export_all_pro"),
        resourceLiteral(ResourceType.DRAWABLE, "pro"),
        resourceLiteral(ResourceType.STRING, "studio_content_desc_batch_export")
    )
)

internal object StudioContactSheetModalFingerprint : Fingerprint(
    isStatic = true,
    returnType = "V",
    filters = listOf(
        resourceLiteral(ResourceType.STRING, "studio_modal_save_photos"),
        resourceLiteral(ResourceType.STRING, "studio_modal_share"),
        resourceLiteral(ResourceType.DRAWABLE, "pro"),
        resourceLiteral(ResourceType.STRING, "common_pro_badge")
    )
)

internal object CameraTopBarProSettingsPillFingerprint : Fingerprint(
    isStatic = true,
    returnType = "V",
    parameters = listOf("L", "Z", "Z", "F", "L", "L", "L", "L", "I"),
    filters = listOf(
        string("proSettingsRotation"),
        string("guidesIconTint"),
        string("proSlotAnimation"),
        string("Filled.Settings")
    )
)
