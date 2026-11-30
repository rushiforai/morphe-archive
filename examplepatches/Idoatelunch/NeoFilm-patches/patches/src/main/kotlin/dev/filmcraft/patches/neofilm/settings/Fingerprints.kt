package dev.filmcraft.patches.neofilm.settings

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resourceLiteral
import app.morphe.patcher.string

internal object SettingsModalContentFingerprint : Fingerprint(
    name = "invoke",
    isStatic = false,
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;", "Ljava/lang/Object;"),
    filters = listOf(
        resourceLiteral(ResourceType.STRING, "settings_group_plan"),
        resourceLiteral(ResourceType.STRING, "settings_group_capture"),
        resourceLiteral(ResourceType.STRING, "settings_group_about")
    )
)

internal object SettingsActionBadgeLambdaFingerprint : Fingerprint(
    name = "invoke",
    isStatic = false,
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;", "Ljava/lang/Object;"),
    filters = listOf(
        resourceLiteral(ResourceType.STRING, "settings_reset_all_btn"),
        resourceLiteral(ResourceType.STRING, "common_rate"),
        resourceLiteral(ResourceType.STRING, "common_select")
    )
)

internal object SettingsPlanCardLambdaFingerprint : Fingerprint(
    name = "invoke",
    isStatic = false,
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;", "Ljava/lang/Object;", "Ljava/lang/Object;"),
    filters = listOf(
        resourceLiteral(ResourceType.STRING, "common_reset"),
        string("\$this\$SettingsGroupCard"),
        resourceLiteral(ResourceType.STRING, "pro_banner_btn")
    )
)

internal object SettingsScreenLocalContextFingerprint : Fingerprint(
    isStatic = true,
    returnType = "V",
    filters = listOf(
        string("android.permission.CAMERA"),
        string("android.permission.ACCESS_FINE_LOCATION")
    )
)
