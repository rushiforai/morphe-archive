package dev.hyzor.patches.nova.debloat

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resourceLiteral
import com.android.tools.smali.dexlib2.AccessFlags

/** The class behind the "Nova Agents" home screen icon. It is a manifest alias, so the name isn't obfuscated. */
internal const val AGENTS_ICON = "com.teslacoilsw.launcher.ai.NovaAgentOsLauncher"

/**
 * `xg0.c.f(Context, String)Z` — reads a feature switch in Nova's secondary processes.
 *
 * It is only the signpost to the method the patch changes. Every switch reader, this one included, starts by
 * asking `xg0.d.b(String)String` for a local override. That lookup has nothing to match on, but this reader
 * has: the name of the preferences file that carries the switches to other processes. Two more methods use
 * the same name, with other signatures.
 */
object SecondaryProcessSwitchFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "Z",
    parameters = listOf("Landroid/content/Context;", "Ljava/lang/String;"),
    strings = listOf("remote_config_other_processes"),
)

/**
 * `a00.c.run()V` — shared by many unrelated tasks; one of them adds or removes the Nova Agents home screen icon
 * each time the launcher loads.
 */
object AgentsHomeIconFingerprint : Fingerprint(
    name = "run",
    returnType = "V",
    parameters = listOf(),
    strings = listOf(AGENTS_ICON, "agent_os_home_icon_added"),
)

/**
 * `ix.a.m(String, Z, …)V` — draws the promo cards at the top of the settings pages (Nova Agents, Quick Actions,
 * themes). The debug screen has the same switch name, but not in a method of this shape.
 */
object SettingsPromoCardsFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf("Ljava/lang/String;", "Z", "Lkotlin/jvm/functions/Function1;", "L", "F", "F", "F", "L", "I"),
    strings = listOf("ai_nova_agent_os_settings_promo_v1"),
)

/** `aj0.k1.a(Object, Object)Object` — draws the list of rows on the first settings page. */
object SettingsRowsFingerprint : Fingerprint(
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;", "Ljava/lang/Object;"),
    strings = listOf("ai_nova_agent_os_quick_actions_v1", "nova_rewards_enabled"),
)

/**
 * `si0.c.c(ZZZZZ)Z` — decides whether a beta feature is on. The last parameter is true only for AI widgets, which
 * have no switch of their own.
 */
object BetaFeatureCheckFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    returnType = "Z",
    parameters = listOf("Z", "Z", "Z", "Z", "Z"),
)

/** `di0.g2.<clinit>` — lists the rows of the home screen settings. A null entry is skipped. */
object HomeScreenSettingsFingerprint : Fingerprint(
    name = "<clinit>",
    filters = listOf(resourceLiteral(ResourceType.STRING, "widget_ai_setting")),
)
