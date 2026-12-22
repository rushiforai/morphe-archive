/*
 * Copyright 2026 Nyandex contributors.
 *
 * Nyandex: Yandex Music patches for Morphe Patcher.
 * Licensed under the GNU General Public License v3.0; see LICENSE and NOTICE.
 */

package app.nyandex.patches.yandexmusic

import app.morphe.patcher.Patcher
import app.morphe.patcher.PatcherConfig
import app.morphe.patcher.patch.Patch
import app.nyandex.patches.yandexmusic.misc.account.isolatePassportAccountPatch
import app.nyandex.patches.yandexmusic.misc.billing.disablePlayBillingPatch
import app.nyandex.patches.yandexmusic.misc.entitlement.unlockYandexPlusPatch
import app.nyandex.patches.yandexmusic.misc.fcensor.FCENSOR_EXTENSION
import app.nyandex.patches.yandexmusic.misc.fcensor.ADD_TAB
import app.nyandex.patches.yandexmusic.misc.fcensor.BADGE_DRAWABLE
import app.nyandex.patches.yandexmusic.misc.fcensor.FCENSOR_TAB
import app.nyandex.patches.yandexmusic.misc.fcensor.TAB_AVAILABLE
import app.nyandex.patches.yandexmusic.misc.fcensor.TAB_FOUND
import app.nyandex.patches.yandexmusic.misc.fcensor.TAB_LISTENER
import app.nyandex.patches.yandexmusic.misc.fcensor.TAB_QUERY
import app.nyandex.patches.yandexmusic.misc.fcensor.fcensorPatch
import app.nyandex.patches.yandexmusic.misc.haptics.HAPTICS_HOOK
import app.nyandex.patches.yandexmusic.misc.discord.DISCORD_HOOK
import app.nyandex.patches.yandexmusic.misc.discord.MEDIA_SESSION
import app.nyandex.patches.yandexmusic.misc.discord.discordRpcPatch
import app.nyandex.patches.yandexmusic.misc.haptics.hapticFeedbackPatch
import app.nyandex.patches.yandexmusic.misc.glow.AUDIO_TRACK
import app.nyandex.patches.yandexmusic.misc.glow.CAROUSEL_TAG
import app.nyandex.patches.yandexmusic.misc.glow.GLOW_CAROUSEL
import app.nyandex.patches.yandexmusic.misc.glow.GLOW_HOOK
import app.nyandex.patches.yandexmusic.misc.glow.coverGlowPatch
import app.nyandex.patches.yandexmusic.misc.lyrics.LRCLIB_EXTENSION
import app.nyandex.patches.yandexmusic.misc.lyrics.lyricsFallbackPatch
import app.nyandex.patches.yandexmusic.misc.promo.hidePromoPatch
import app.nyandex.patches.yandexmusic.misc.settings.BOTTOM_TABS_HOOK
import app.nyandex.patches.yandexmusic.misc.settings.hideBottomBarTabsPatch
import app.nyandex.patches.yandexmusic.misc.settings.nyandexSettingsPatch
import app.nyandex.patches.yandexmusic.misc.branding.nyandexBrandingPatch
import app.nyandex.patches.yandexmusic.misc.theme.monetThemePatch
import app.nyandex.patches.yandexmusic.misc.network.blockPlusEventsPatch
import app.nyandex.patches.yandexmusic.misc.network.SHARE_LINKS_EXTENSION as SHARE_LINKS
import app.nyandex.patches.yandexmusic.misc.network.cleanShareLinksPatch
import app.nyandex.patches.yandexmusic.misc.network.removeTrackingHeadersPatch
import app.nyandex.patches.yandexmusic.misc.signature.spoofFirebaseCertPatch
import app.nyandex.patches.yandexmusic.misc.telemetry.disableTelemetryPatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Annotation
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.DexFile
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.SwitchPayload
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import com.android.tools.smali.dexlib2.iface.value.StringEncodedValue
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.runBlocking
import org.junit.jupiter.api.Assumptions.assumeTrue
import org.junit.jupiter.api.Test
import java.io.File
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

private const val STOCK_CERT_SHA1 = "5D224274D9377C35DA777AD934C65C8CCA6E7A20"
private const val STOCK_ACCOUNT_TYPE = "com.yandex.passport"
private const val ISOLATED_ACCOUNT_TYPE = "com.yandex.passport.morphe"
private const val BILLING_MARKER = "app.nyandex.yandexmusic.BILLING_DISABLED"
private const val TELEMETRY_MARKER = "app.nyandex.yandexmusic.TELEMETRY_DISABLED"
private const val TRACKING_MARKER = "X-Nyandex-Disabled-"
private const val NYANDEX_SETTINGS = "Lapp/nyandex/extension/yandexmusic/settings/NyandexSettings;"
private const val SETTINGS_ENTRY = "Lapp/nyandex/extension/yandexmusic/settings/SettingsEntry;"
private const val SETTINGS_ACTIVITY_TYPE = "Lapp/nyandex/extension/yandexmusic/settings/NyandexSettingsActivity;"
private const val PROMO_HOOK = "Lapp/nyandex/extension/yandexmusic/settings/PromoHook;"
private const val MONET_COLORS = "Lapp/nyandex/extension/yandexmusic/monet/MonetColors;"

private val BILLING_LITERALS = listOf(
    "com.android.vending.billing.InAppBillingService.BIND",
    "com.android.vending.billing.IN_APP_BILLING_RESULT_UPDATE_ACTION",
    "com.android.vending.billing.IInAppBillingService",
    "com.google.android.play.core.install.BIND_UPDATE_SERVICE",
    "com.google.android.play.core.install.ACTION_INSTALL_STATUS",
    "com.google.android.play.core.appupdate.protocol.IAppUpdateServiceCallback",
    "com.google.android.play.core.appupdate.protocol.IAppUpdateService",
    "com.google.android.play.core.inappreview.protocol.IInAppReviewServiceCallback",
    "com.google.android.play.core.inappreview.protocol.IInAppReviewService",
    "com.google.android.apps.play.billingtestcompanion.BillingOverrideService.BIND",
)

private val TELEMETRY_LITERALS = listOf(
    "https://%sgcdsdk.%s/install_data/v5.0/",
    "https://%spia.%s/api/v1.0/pia-android-event?app_id=",
    "https://%svalidate-and-log.%s/api/v1.0/android/validateAndLog?app_id=",
    "https://%sviap.%s/api/v1/android/validate_purchase_v2?app_id=",
    "https://%sviap.%s/api/v1/android/validate_purchase?app_id=",
    "https://%sars.%s/api/v2/android/validate_subscription_v2?app_id=",
    "https://%sars.%s/api/v2/android/validate_subscription?app_id=",
    "https://%smonitorsdk.%s/remote-debug/exception-manager",
    "https://%scdn-%stestsettings.%s/android/v1/%s/settings",
    "https://%scdn-%ssettings.%s/android/v1/%s/settings",
    "https://privacy-sandbox.appsflyersdk.com/api/trigger",
    "https://%sadrevenue.%s/api/v2/generic/v6.16.2/android?app_id=",
    "https://%sattr.%s/api/v",
    "https://%sconversions.%s/api/v",
    "appsflyersdk.com",
    "https://startup.mobile.yandex.net/",
    "startup.mobile.webvisor.com",
    "https://appmetrica.yandex.com/docs/",
    "io.appmetrica.analytics.internal.IAppMetricaService",
    "io.appmetrica.analytics.IAppMetricaService",
    "io.opentelemetry.sdk.testing.context.SettableContextStorageProvider",
    "io.opentelemetry.sdk.metrics",
    "io.opentelemetry.context.",
    "io.opentelemetry.api.",
    "https://pagead2.googlesyndication.com/pagead/gen_204?id=gmob-apps",
    "com.google.android.gms.ads.identifier.service.START",
    "https://firebase-settings.crashlytics.com/spi/v2/platforms/android/gmp/",
    "firebase-settings.crashlytics.com",
    "https://www.googleapis.com/auth/games_lite",
    "https://www.googleapis.com/auth/games",
    "/proc/net/tcp",
)

private val PLUS_HOSTS = listOf(
    "api.events.plus.yandex.net",
    "api.acquisition-gwe.plus.yandex.net",
)

private val V2_TRIGGER_PATHS = listOf(
    "dynamic-pages/v2/trigger/shown",
    "dynamic-pages/v2/trigger/polling",
    "dynamic-pages/v2/trigger/action",
)

private val TRACKING_HEADERS = listOf(
    "X-Request-Id",
    "X-Yandex-DeviceID",
    "X-Yandex-Music-Device",
)

private data class Entitlement(val classType: String, val fieldName: String, val value: Int)

private val ENTITLEMENTS_2026_11 = listOf(
    Entitlement("Lcom/yandex/passport/data/network/d4;", "b", 1),
    Entitlement("Lcom/yandex/passport/internal/database/b;", "c", 0),
    Entitlement("Lcom/yandex/passport/internal/database/b;", "d", 1),
    Entitlement("Lcom/yandex/passport/common/core/g;", "p", 1),
    Entitlement("Lcom/yandex/passport/common/core/g;", "q", 1),
    Entitlement("Lcom/yandex/passport/common/core/g;", "x", 0),
    Entitlement("Lcom/yandex/passport/data/models/w;", "q", 1),
    Entitlement("Lcom/yandex/passport/data/models/w;", "r", 1),
    Entitlement("Lcom/yandex/passport/data/models/w;", "y", 0),
    Entitlement("Lcom/yandex/passport/internal/account/g;", "o", 1),
    Entitlement("Lcom/yandex/passport/internal/ui/bouncer/model/m2;", "h", 1),
    Entitlement("Lcom/yandex/passport/internal/ui/bouncer/roundabout/items/h0;", "g", 1),
    Entitlement("Lcom/yandex/passport/internal/ui/bouncer/roundabout/items/i0;", "i", 1),
)

private val ENTITLEMENTS_2026_12_1 = listOf(
    Entitlement("Lcom/yandex/passport/data/network/GetChildrenInfoRequest\$Member;", "b", 1),
    Entitlement("Lcom/yandex/passport/internal/database/b;", "c", 0),
    Entitlement("Lcom/yandex/passport/internal/database/b;", "d", 1),
    Entitlement("Lcom/yandex/passport/common/core/UserInfo;", "p", 1),
    Entitlement("Lcom/yandex/passport/common/core/UserInfo;", "q", 1),
    Entitlement("Lcom/yandex/passport/common/core/UserInfo;", "x", 0),
    Entitlement("Lcom/yandex/passport/data/models/UserInfoData;", "q", 1),
    Entitlement("Lcom/yandex/passport/data/models/UserInfoData;", "r", 1),
    Entitlement("Lcom/yandex/passport/data/models/UserInfoData;", "y", 0),
    Entitlement("Lcom/yandex/passport/internal/account/PassportAccountImpl;", "o", 1),
    Entitlement("Lcom/yandex/passport/roundabout/model/b;", "h", 1),
    Entitlement("Lcom/yandex/passport/roundabout/ui/items/f0;", "g", 1),
    Entitlement("Lcom/yandex/passport/roundabout/ui/items/g0;", "i", 1),
)

/** Same shape match as the patch: R8 renames the session DTO between builds. */
private fun isMusicSessionClass(classDef: ClassDef): Boolean =
    classDef.interfaces.contains("Landroid/os/Parcelable;") &&
        classDef.fields.any { it.name == "b" && it.type == "I" } &&
        classDef.fields.any { it.name == "c" && it.type == "Ljava/lang/String;" } &&
        classDef.fields.any { it.name == "d" && it.type == "Z" } &&
        classDef.fields.any { it.name == "f" && it.type == "Z" } &&
        classDef.fields.any { it.name == "g" && it.type == "Z" } &&
        classDef.fields.any { it.name == "h" && it.type == "Z" } &&
        classDef.fields.any { it.name == "i" && it.type == "Ljava/util/List;" } &&
        classDef.methods.any { method ->
            method.name == "<init>" &&
                method.parameterTypes.size == 9 &&
                method.parameterTypes[1] == "I" &&
                method.parameterTypes[2] == "Ljava/lang/String;" &&
                method.parameterTypes[3] == "Z" &&
                method.parameterTypes[5] == "Z" &&
                method.parameterTypes[6] == "Z" &&
                method.parameterTypes[7] == "Z" &&
                method.parameterTypes[8] == "Ljava/util/List;"
        }

/** The path of a vector drawable, in its source or in an aapt2 dump. */
private val PATH_DATA = Regex("""pathData(?:\(0x[0-9a-f]+\))?="([^"]+)"""")

class YandexMusicPatchApplyTest {
    @Test
    fun `all patches apply and the patched dex matches the expected changes`() {
        val apkPath = System.getenv("YM_APK")
        assumeTrue(apkPath != null, "Set YM_APK to a stock Yandex Music base.apk to run this test")
        val apk = File(apkPath!!)
        assertTrue(apk.isFile, "Test APK not found: $apk")

        val workDirectory = File(System.getProperty("java.io.tmpdir"), "ym-patch-run")
        val output = File(System.getProperty("java.io.tmpdir"), "ym-patched.apk")

        Patcher(
            PatcherConfig(
                apkFile = apk,
                temporaryFilesPath = workDirectory,
                validate = true,
            ),
        ).use { patcher ->
            patcher += setOf(
                unlockYandexPlusPatch,
                disablePlayBillingPatch,
                disableTelemetryPatch,
                blockPlusEventsPatch,
                removeTrackingHeadersPatch,
                spoofFirebaseCertPatch,
                isolatePassportAccountPatch,
                lyricsFallbackPatch,
                fcensorPatch,
                nyandexSettingsPatch,
                hideBottomBarTabsPatch,
                monetThemePatch,
                nyandexBrandingPatch,
                cleanShareLinksPatch,
                hapticFeedbackPatch,
                hidePromoPatch,
                discordRpcPatch,
                coverGlowPatch,
            )

            val results = runBlocking { patcher().toList() }
            results.forEach { result ->
                result.exception?.let { throw AssertionError("${result.patch.name} failed", it) }
            }

            // Compiling the patched DEX catches invalid instructions and register errors.
            patcher.writeApk(output)
        }

        assertTrue(output.isFile && output.length() > 0, "Patched APK was not written")

        val dexFiles = loadDexFiles(output)
        val instructionStrings = dexFiles.flatMapTo(mutableSetOf()) { dex ->
            dex.classes.flatMap { classDef ->
                classDef.methods.flatMap { method ->
                    (method.implementation?.instructions ?: emptyList()).mapNotNull { instruction ->
                        ((instruction as? ReferenceInstruction)?.reference as? StringReference)?.string
                    }
                }
            }
        }

        assertTrue(instructionStrings.any { it.contains(BILLING_MARKER) }, "Billing was not patched")
        assertTrue(instructionStrings.any { it.contains(TELEMETRY_MARKER) }, "Telemetry was not patched")
        assertTrue(instructionStrings.any { it.contains(TRACKING_MARKER) }, "Tracking headers were not patched")
        assertTrue(instructionStrings.contains(STOCK_CERT_SHA1), "Firebase certificate was not patched")
        assertTrue(instructionStrings.contains("127.0.0.1"), "Plus/trigger hosts were not redirected")

        BILLING_LITERALS.forEach { literal ->
            assertFalse(instructionStrings.any { it.contains(literal) }, "Billing literal remains: $literal")
        }
        TELEMETRY_LITERALS.forEach { literal ->
            assertFalse(instructionStrings.any { it.contains(literal) }, "Telemetry literal remains: $literal")
        }
        PLUS_HOSTS.forEach { host ->
            assertFalse(instructionStrings.any { it.contains(host) }, "Plus host remains: $host")
        }
        TRACKING_HEADERS.forEach { header ->
            assertFalse(instructionStrings.any { it.contains(header) }, "Tracking header remains: $header")
        }
        V2_TRIGGER_PATHS.forEach { path ->
            assertFalse(instructionStrings.any { it.contains(path) }, "v2 trigger path remains: $path")
        }

        verifyV2TriggerAnnotations(dexFiles)
        verifyFirebaseCertificate(dexFiles)
        verifyPassportAccountType(dexFiles, instructionStrings, output)
        verifyTelemetryManifest(output)
        verifyLyricsFallback(dexFiles)
        verifyFcensor(dexFiles)
        verifyLyricsPrefetch(dexFiles)
        verifyTrackCacheRow(dexFiles)
        verifyShareLinks(dexFiles)
        verifySettingsAndTabs(dexFiles, output)
        verifyHaptics(dexFiles)
        verifyDiscord(dexFiles)
        verifyCoverGlow(dexFiles)
        verifyFcensorTab(dexFiles)
        verifyHidePromo(dexFiles)
        verifyMonetTheme(output)
        verifyWaveButtonColors(dexFiles)
        verifyThemeLogoColor(dexFiles, output)
        verifyEntitlements(dexFiles, loadDexFiles(apk))
        verifyBranchTargets(dexFiles)
    }

    private fun verifyEntitlements(dexFiles: List<DexFile>, stockDexFiles: List<DexFile>) {
        val allClasses = dexFiles.asSequence().flatMap { it.classes.asSequence() }
        val sessionClass = allClasses
            .firstOrNull(::isMusicSessionClass)
            ?.type
            ?: throw AssertionError("Music session DTO was not found")
        val is2026_12_1 = allClasses.any { it.type == "Lcom/yandex/passport/data/models/UserInfoData;" }
        val entitlements = if (is2026_12_1) ENTITLEMENTS_2026_12_1 else ENTITLEMENTS_2026_11

        val expected = (
            listOf(
                Entitlement(sessionClass, "d", 1),
                Entitlement(sessionClass, "f", 0),
                Entitlement(sessionClass, "g", 1),
                Entitlement(sessionClass, "h", 1),
            ) + entitlements
        ).associate { (it.classType to it.fieldName) to it.value }
        val forced = mutableSetOf<Pair<String, String>>()
        val owners = expected.keys.map { it.first }.toSet()
        val stockClasses = stockDexFiles.flatMap { it.classes }.filter { it.type in owners }.associateBy { it.type }

        dexFiles.flatMap { it.classes }.forEach { classDef ->
            classDef.methods.forEach { method ->
                val instructions = method.implementation?.instructions?.toList() ?: return@forEach
                fun expectedWrite(index: Int): Pair<String, String>? {
                    val instruction = instructions.getOrNull(index) ?: return null
                    if (instruction.opcode != Opcode.IPUT_BOOLEAN) return null
                    val field = (instruction as ReferenceInstruction).reference as FieldReference
                    return (field.definingClass to field.name).takeIf { it in expected }
                }

                val written = instructions.indices.mapNotNull(::expectedWrite).toSet()
                if (written.isEmpty()) return@forEach

                val where = "${classDef.type}->${method.name}(${method.parameterTypes.joinToString("")})"
                val branchTargets = branchTargetIndexes(instructions)
                val returns = instructions.indices.filter { instructions[it].opcode == Opcode.RETURN_VOID }
                assertTrue(returns.isNotEmpty(), "$where never returns")

                // Every return must follow a block of "const/4, iput-boolean" pairs that covers all
                // flags of the method. Registers are dead there, so no other field can change.
                val added = mutableSetOf<Int>()
                returns.forEach { returnIndex ->
                    val values = mutableMapOf<Pair<String, String>, Int>()
                    var start = returnIndex
                    while (start >= 2) {
                        val key = expectedWrite(start - 1)?.takeIf { it !in values } ?: break
                        val constant = instructions[start - 2]
                        if (constant.opcode != Opcode.CONST_4) break
                        val register = (instructions[start - 1] as TwoRegisterInstruction).registerA
                        if ((constant as OneRegisterInstruction).registerA != register) break
                        values[key] = (constant as NarrowLiteralInstruction).narrowLiteral
                        start -= 2
                    }
                    assertEquals(
                        written.associateWith { expected.getValue(it) },
                        values,
                        "Flags are not forced before the return at $returnIndex of $where",
                    )
                    assertTrue(
                        branchTargets.none { it in (start + 1)..returnIndex },
                        "A branch skips the forced flags of $where",
                    )

                    added += start until returnIndex
                }

                // The rest is stock code: its registers are shared with the defaults of other fields.
                val stock = stockClasses.getValue(classDef.type).methods.single {
                    it.name == method.name &&
                        it.parameterTypes.map(Any::toString) == method.parameterTypes.map(Any::toString)
                }
                assertEquals(
                    stock.implementation!!.instructions.map(::describe),
                    instructions.filterIndexed { index, _ -> index !in added }.map(::describe),
                    "The stock code of $where changed",
                )
                forced += written
            }
        }

        assertEquals(expected.keys, forced, "Some flags are never written")
    }

    /** Opcode, registers and literal, without the width variants that the DEX writer may pick itself. */
    private fun describe(instruction: Instruction): String = listOfNotNull(
        instruction.opcode.name.substringBefore("/jumbo").let { if (it.startsWith("goto")) "goto" else it },
        (instruction as? OneRegisterInstruction)?.registerA,
        (instruction as? TwoRegisterInstruction)?.registerB,
        (instruction as? WideLiteralInstruction)?.wideLiteral,
    ).joinToString(" ")

    /** Indexes of the instructions that a branch or a switch of the method jumps to. */
    private fun branchTargetIndexes(instructions: List<Instruction>): Set<Int> {
        val offsets = instructions.runningFold(0) { offset, instruction -> offset + instruction.codeUnits }
        val indexes = offsets.withIndex().associate { (index, offset) -> offset to index }
        return instructions.flatMapIndexed { index, instruction ->
            if (instruction !is OffsetInstruction) return@flatMapIndexed emptyList()
            val target = indexes.getValue(offsets[index] + instruction.codeOffset)
            val payload = instructions[target] as? SwitchPayload
            payload?.switchElements?.map { indexes.getValue(offsets[index] + it.offset) } ?: listOf(target)
        }.toSet()
    }

    /**
     * ART rejects a class whose branch lands inside an instruction ("target dex pc … is not at
     * instruction start"). Check every branch of every method that calls into a Nyandex extension.
     */
    private fun verifyBranchTargets(dexFiles: List<DexFile>) {
        var checked = 0
        dexFiles.flatMap { it.classes }.forEach { classDef ->
            classDef.methods.forEach { method ->
                val instructions = method.implementation?.instructions?.toList() ?: return@forEach
                val touched = instructions.any { instruction ->
                    val reference = (instruction as? ReferenceInstruction)?.reference as? MethodReference
                    reference?.definingClass?.startsWith("Lapp/nyandex/extension/") == true
                }
                if (!touched) return@forEach

                val starts = mutableSetOf<Int>()
                var offset = 0
                instructions.forEach { instruction ->
                    starts += offset
                    offset += instruction.codeUnits
                }
                offset = 0
                instructions.forEach { instruction ->
                    if (instruction is com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction) {
                        val target = offset + instruction.codeOffset
                        assertTrue(
                            target in starts,
                            "${classDef.type}->${method.name}: branch at 0x${offset.toString(16)} " +
                                "targets 0x${target.toString(16)}, which is not an instruction start",
                        )
                    }
                    offset += instruction.codeUnits
                }
                checked++
            }
        }
        assertTrue(checked >= 4, "Expected the patched methods to be checked, got $checked")
    }

    private fun MethodReference.isCall(owner: String, name: String) = definingClass == owner && this.name == name

    private fun calls(method: com.android.tools.smali.dexlib2.iface.Method) =
        method.implementation?.instructions?.mapNotNull {
            (it as? ReferenceInstruction)?.reference as? MethodReference
        }.orEmpty()

    private fun verifySettingsAndTabs(dexFiles: List<DexFile>, apk: File) {
        val classes = dexFiles.flatMap { it.classes }
        val settings = classes.single { it.type == NYANDEX_SETTINGS }
        assertTrue(classes.any { it.type == SETTINGS_ACTIVITY_TYPE }, "Settings activity class was not merged")
        assertTrue(
            classes.any { it.type == "Lapp/nyandex/extension/yandexmusic/settings/SettingsSearch;" },
            "The settings search class was not merged",
        )

        // hideBottomBarTabsPatch turns the tab section on.
        val available = settings.methods.single { it.name == "bottomTabsAvailable" }
        val first = available.implementation!!.instructions.first()
        assertEquals(Opcode.CONST_4, first.opcode, "bottomTabsAvailable was not patched")
        assertEquals(1, (first as NarrowLiteralInstruction).narrowLiteral, "bottomTabsAvailable does not return true")

        // The settings screen draws the Nyandex row with the app's own composables.
        val rowSites = classes.flatMap { classDef ->
            classDef.methods.filter { method -> calls(method).any { it.isCall(SETTINGS_ENTRY, "onClick") } }
        }
        assertEquals(1, rowSites.size, "Expected one settings block calling SettingsEntry.onClick")
        val rowCalls = calls(rowSites.single())
        assertTrue(rowCalls.any { it.isCall(SETTINGS_ENTRY, "header") }, "Nyandex header is not drawn")
        assertTrue(rowCalls.any { it.isCall(SETTINGS_ENTRY, "title") }, "Nyandex row title is not drawn")
        val helper = rowSites.single()
        assertEquals("nyandexSettingsRow", helper.name, "The row is not drawn by the Nyandex helper")
        val helperCallers = classes.flatMap { classDef ->
            classDef.methods.filter { method -> calls(method).any { it.isCall(helper.definingClass, helper.name) } }
        }
        assertEquals(1, helperCallers.size, "Expected one settings block calling the Nyandex row helper")

        // Exactly one bottom bar method filters its tab set.
        val tabSites = classes.flatMap { classDef ->
            classDef.methods.filter { method -> calls(method).any { it.isCall(BOTTOM_TABS_HOOK, "filterTabs") } }
        }
        assertEquals(1, tabSites.size, "Expected one bottom bar method calling filterTabs")

        // The bar registers itself on every collect and can collect again on request, so tabs
        // hidden on the settings page apply without a restart.
        val barClass = classes.single { classDef -> classDef.methods.any { it == tabSites.single() } }
        assertTrue(calls(tabSites.single()).any { it.isCall(BOTTOM_TABS_HOOK, "register") }, "The bar is not registered")
        val refresh = barClass.methods.single { it.name == "nyandexRefreshTabs" }
        assertTrue(
            calls(refresh).any { it.definingClass == barClass.type && it.name == tabSites.single().name },
            "nyandexRefreshTabs does not run the tab collection",
        )

        // The page is shown by an activity the stock manifest declares, so it opens on root
        // (mounted) installs too, where the system keeps the stock manifest.
        val host = classes.single { it.type == "Lru/yandex/music/debug/DebugSettingsActivity;" }
        assertEquals(SETTINGS_ACTIVITY_TYPE, host.superclass, "The host activity does not extend the settings page")
        assertTrue(
            host.methods.filter { it.name == "<init>" }.all { constructor ->
                calls(constructor).any { it.definingClass == SETTINGS_ACTIVITY_TYPE && it.name == "<init>" }
            },
            "The host activity's constructor does not call the settings page's",
        )
        val manifest = aapt2("dump", "xmltree", "--file", "AndroidManifest.xml", apk.absolutePath)
        assertTrue(
            manifest.contains("\"ru.yandex.music.debug.DebugSettingsActivity\""),
            "The host activity is not declared in the manifest",
        )
        assertFalse(
            manifest.contains("\"app.nyandex.extension.yandexmusic.settings.NyandexSettingsActivity\""),
            "NyandexSettingsActivity is declared in the manifest, which root installs ignore",
        )
    }

    private fun verifyHidePromo(dexFiles: List<DexFile>) {
        val classes = dexFiles.flatMap { it.classes }
        val settings = classes.single { it.type == NYANDEX_SETTINGS }
        val available = settings.methods.single { it.name == "promoAvailable" }
        val first = available.implementation!!.instructions.first()
        assertEquals(Opcode.CONST_4, first.opcode, "promoAvailable was not patched")
        assertEquals(1, (first as NarrowLiteralInstruction).narrowLiteral, "promoAvailable does not return true")

        // The block registry's lookup passes the block type through the extension.
        val sites = classes.flatMap { classDef -> classDef.methods.map { classDef to it } }
            .filter { (_, method) -> calls(method).any { it.isCall(PROMO_HOOK, "lookupKey") } }
        assertEquals(1, sites.size, "Expected one block registry lookup calling lookupKey")
        val (registry, lookup) = sites.single()
        assertEquals(listOf("Ljava/lang/String;"), lookup.parameterTypes.map { it.toString() })
        assertEquals("Ljava/lang/Object;", lookup.returnType)
        assertTrue(
            registry.methods.any { method -> method.parameterTypes.map { it.toString() } == listOf("[Ljava/lang/String;", "Lkotlin/jvm/functions/Function0;") },
            "The hooked class is not the block registry",
        )
    }

    private fun verifyFcensorTab(dexFiles: List<DexFile>) {
        val classes = dexFiles.flatMap { it.classes }
        assertTrue(classes.any { it.type == FCENSOR_TAB }, "F_ckCensor tab extension was not merged")
        val tab = classes.single { classDef -> classDef.methods.any { it.name == ADD_TAB } }.type

        fun callers(name: String) = classes.flatMap { it.methods }.filter { method ->
            calls(method).any { it.isCall(tab, name) }
        }
        val collect = callers(ADD_TAB).single()
        // Added after the hidden tabs are removed, so one of the app's own tabs always stays.
        val order = calls(collect).mapNotNull { call ->
            when {
                call.isCall(tab, ADD_TAB) -> "add"
                call.isCall(BOTTOM_TABS_HOOK, "filterTabs") -> "filter"
                else -> null
            }
        }
        assertEquals(listOf("filter", "add"), order, "Tab hooks are missing or in the wrong order")
        assertEquals("<init>", callers(TAB_AVAILABLE).single().name)
        assertEquals(collect.definingClass, callers(TAB_LISTENER).single().definingClass)

        // The app's search inside an album: one coroutine with a branch for albums and one for
        // playlists, and both take the tracks and the query from the extension.
        val search = classes.filter { it.type != FCENSOR_TAB }.flatMap { it.methods }
            .single { method -> calls(method).any { it.isCall(FCENSOR_TAB, TAB_FOUND) } }
        assertEquals("invokeSuspend", search.name)
        assertEquals(
            listOf(TAB_FOUND, TAB_QUERY, TAB_FOUND, TAB_QUERY),
            calls(search).filter { it.definingClass == FCENSOR_TAB }.map { it.name },
            "The album search is not hooked in both branches",
        )
    }

    private fun verifyHaptics(dexFiles: List<DexFile>) {
        val classes = dexFiles.flatMap { it.classes }
        assertTrue(classes.any { it.type == HAPTICS_HOOK }, "Haptics extension class was not merged")

        fun callers(owner: String, name: String) = classes
            .filter { it.type != HAPTICS_HOOK }
            .flatMap { classDef -> classDef.methods.map { classDef to it } }
            .filter { (_, method) -> calls(method).any { it.isCall(owner, name) } }

        // Compose's click elements pass their callbacks through the extension in the constructor.
        // 2026.12.1 renames them, so they are told apart by their number of callbacks.
        fun callbacks(method: com.android.tools.smali.dexlib2.iface.Method) =
            method.parameterTypes.count { it.toString() == "Lkotlin/jvm/functions/Function0;" }
        val click = callers(HAPTICS_HOOK, "wrapClick").map { it.second }
        assertTrue(click.all { it.name == "<init>" }, "wrapClick is called outside a constructor")
        assertEquals(listOf(1, 3), click.map(::callbacks).sorted(), "Unexpected callers of wrapClick")
        val longClick = callers(HAPTICS_HOOK, "wrapLongClick").map { it.second }
        assertEquals(listOf(3), longClick.map(::callbacks), "Unexpected callers of wrapLongClick")
        val refresh = callers(HAPTICS_HOOK, "onSpinner")
        assertEquals(
            listOf("Landroidx/swiperefreshlayout/widget/SwipeRefreshLayout;"),
            refresh.map { it.first.type },
            "Unexpected callers of onSpinner",
        )

        // The bottom bar view overrides dispatchTouchEvent to widen the tab touch area.
        val touch = callers(BOTTOM_TABS_HOOK, "beforeTouch")
        assertEquals(1, touch.size, "Expected one bar calling beforeTouch")
        assertEquals("dispatchTouchEvent", touch.single().second.name)
        assertTrue(
            calls(touch.single().second).any { it.isCall(BOTTOM_TABS_HOOK, "afterTouch") },
            "The touch position is not restored",
        )
        assertEquals(
            touch.single().first.type,
            callers(BOTTOM_TABS_HOOK, "filterTabs").single().first.type,
            "The touch override and the tab filter are in different classes",
        )
    }

    private fun verifyCoverGlow(dexFiles: List<DexFile>) {
        val classes = dexFiles.flatMap { it.classes }
        assertTrue(classes.any { it.type == GLOW_HOOK }, "Cover glow extension class was not merged")
        fun callers(owner: String, name: String, parameters: List<String>? = null) = classes
            .filter { !it.type.startsWith("Lapp/nyandex/") }
            .flatMap { classDef ->
                classDef.methods.filter { method ->
                    calls(method).any {
                        it.isCall(owner, name) &&
                            (parameters == null || it.parameterTypes.map(CharSequence::toString) == parameters)
                    }
                }
            }

        // The player's sound goes through the extension, which writes it to the sound card itself.
        val write = listOf("Ljava/nio/ByteBuffer;", "I", "I")
        assertEquals(emptyList(), callers(AUDIO_TRACK, "write", write).map { "${it.definingClass}.${it.name}" },
            "The app still calls AudioTrack.write(ByteBuffer, int, int) directly")
        assertTrue(callers(GLOW_HOOK, "write").isNotEmpty(), "No AudioTrack.write call was redirected")
        val hook = classes.single { it.type == GLOW_HOOK }.methods.single { it.name == "write" }
        assertTrue(calls(hook).any { it.isCall(AUDIO_TRACK, "write") }, "CoverGlow.write does not call the original")

        // The player's layout calls the added function, which adds the glow view and then the carousel.
        val wrapper = classes.flatMap { it.methods }.single { it.name == GLOW_CAROUSEL }
        val carouselClass = classes.single { it.type == wrapper.definingClass }
        val carousel = carouselClass.methods.single { method ->
            method.name != GLOW_CAROUSEL && method.parameterTypes == wrapper.parameterTypes &&
                method.implementation?.instructions?.any {
                    ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == CAROUSEL_TAG
                } == true
        }
        val wrapperCalls = calls(wrapper)
        assertEquals(
            listOf("bind", "span"),
            wrapperCalls.filter { it.definingClass == GLOW_HOOK }.map { it.name },
            "The glow view is not bound or has no height",
        )
        // AndroidView(factory, Modifier.height(0.dp).then(modifier), update): the only call with six arguments.
        val androidView = wrapperCalls.single { it.parameterTypes.size == 6 && it.definingClass != carouselClass.type }
        val modifier = carousel.parameterTypes[carousel.parameterTypes.size - 3].toString()
        assertTrue(
            wrapperCalls.any { it.definingClass == modifier && it.parameterTypes.map(CharSequence::toString) == listOf(modifier) },
            "The glow view does not get the carousel's modifier",
        )
        assertTrue(
            wrapperCalls.indexOf(androidView) < wrapperCalls.indexOfFirst { it.isCall(carouselClass.type, carousel.name) },
            "The glow view must come before the carousel",
        )
        val layout = callers(carouselClass.type, GLOW_CAROUSEL)
        assertEquals(1, layout.size, "Expected the player layout to call the glow, got $layout")
        // Only the carousel's own recomposition still calls it directly.
        val direct = callers(carouselClass.type, carousel.name, carousel.parameterTypes.map(CharSequence::toString))
            .filter { it.definingClass != carouselClass.type }
        assertTrue(direct.size <= 1, "The carousel is still called directly from $direct")
    }

    private fun verifyDiscord(dexFiles: List<DexFile>) {
        val classes = dexFiles.flatMap { it.classes }
        assertTrue(classes.any { it.type == DISCORD_HOOK }, "Discord extension class was not merged")
        fun callers(owner: String, name: String) = classes
            .filter { !it.type.startsWith("Lapp/nyandex/") }
            .flatMap { classDef -> classDef.methods.filter { method -> calls(method).any { it.isCall(owner, name) } } }

        // Every MediaSession.setMetadata/setPlaybackState call of the app goes through the
        // extension, which makes the original call itself.
        for (name in listOf("setMetadata", "setPlaybackState")) {
            assertEquals(emptyList(), callers(MEDIA_SESSION, name).map { "${it.definingClass}.${it.name}" },
                "The app still calls MediaSession.$name directly")
            assertTrue(callers(DISCORD_HOOK, name).isNotEmpty(), "No call of MediaSession.$name was redirected")
            val hook = classes.single { it.type == DISCORD_HOOK }.methods.single { it.name == name }
            assertTrue(calls(hook).any { it.isCall(MEDIA_SESSION, name) }, "DiscordRpc.$name does not call the original")
        }
        // The user-token login is gone: no localStorage reading, no posing as the Discord Android app.
        val extensionStrings = classes.filter { it.type.startsWith("Lapp/nyandex/extension/yandexmusic/discord/") }
            .flatMap { classDef -> classDef.methods.mapNotNull { it.implementation } }
            .flatMap { it.instructions }
            .mapNotNull { (it as? com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction)?.reference }
            .filterIsInstance<com.android.tools.smali.dexlib2.iface.reference.StringReference>()
            .map { it.string }
        assertTrue(extensionStrings.none { "localStorage" in it || "Discord-Android" in it || "Discord Android" in it },
            "The old user-token login is still in the extension")
        assertTrue(extensionStrings.any { "sdk.social_layer_presence" in it }, "The OAuth scope is missing")
    }

    @Test
    fun `F_ckCensor tracks are marked with an octagon or with the logo`() {
        val apkPath = System.getenv("YM_APK")
        assumeTrue(apkPath != null, "Set YM_APK to a stock Yandex Music base.apk to run this test")
        val apk = File(apkPath!!)

        val octagon = badgePath(apk, "octagon", setOf(fcensorPatch))
        val logo = badgePath(apk, "both", setOf(fcensorPatch, nyandexBrandingPatch))
        val none = badgePath(apk, "branding", setOf(nyandexBrandingPatch))

        val asset = javaClass.getResource("/yandexmusic/branding/res/drawable/$BADGE_DRAWABLE.xml")!!.readText()
        assertTrue(octagon != null && octagon.startsWith("M5.17,1.16L"), "Without branding the mark is not the octagon: $octagon")
        assertEquals(PATH_DATA.find(asset)!!.groupValues[1], logo, "With branding the mark is not the logo")
        assertEquals(null, none, "Branding alone must not add the mark")
    }

    /** The path of the F_ckCensor mark after applying [patches], or null if the APK has no such drawable. */
    private fun badgePath(apk: File, name: String, patches: Set<Patch>): String? {
        val directory = File(System.getProperty("java.io.tmpdir"), "ym-badge-$name")
        directory.deleteRecursively()
        val output = File(System.getProperty("java.io.tmpdir"), "ym-badge-$name.apk")
        try {
            Patcher(PatcherConfig(apkFile = apk, temporaryFilesPath = directory, validate = true)).use { patcher ->
                patcher += patches
                runBlocking { patcher().toList() }.forEach { result ->
                    result.exception?.let { throw AssertionError("${result.patch.name} failed ($name)", it) }
                }
                patcher.writeApk(output)
            }
            val file = Regex("""drawable/$BADGE_DRAWABLE\s*\r?\n\s+\(\) \(file\) (\S+)""")
                .find(aapt2("dump", "resources", output.absolutePath))?.groupValues?.get(1) ?: return null
            val tree = aapt2("dump", "xmltree", "--file", file, output.absolutePath)
            return PATH_DATA.findAll(tree).map { it.groupValues[1] }.single()
        } finally {
            output.delete()
            directory.deleteRecursively()
        }
    }

    private fun verifyMonetTheme(apk: File) {
        val dump = aapt2("dump", "resources", apk.absolutePath)
        listOf(
            "bg_secondary_day" to "system_neutral2_50",
            "bg_secondary_night" to "system_neutral2_800",
            "button_primary_day" to "system_accent1_600",
            "button_primary_night" to "system_accent1_200",
        ).forEach { (name, systemColor) ->
            val block = Regex("""resource\s+\S+\s+color/$name\s*\r?\n((?:\s+\(.*\r?\n)+)""").find(dump)
                ?.groupValues?.get(1)
                ?: throw AssertionError("Color $name not found in the patched resources")
            val id = "@0x%08x".format(androidColorId(systemColor))
            assertTrue(
                Regex("""\(v31\)\s+(@android:color/$systemColor\b|$id\b)""").containsMatchIn(block),
                "$name has no v31 override to @android:color/$systemColor ($id):\n$block",
            )
            assertTrue(Regex("""^\s+\(\)\s+#""", RegexOption.MULTILINE).containsMatchIn(block), "$name lost its stock value")
        }

        // The page background stays stock black / white.
        listOf("bg_primary_day", "bg_primary_night", "ui_kit_surface_one_night").forEach { name ->
            val block = Regex("""resource\s+\S+\s+color/$name\s*\r?\n((?:\s+\(.*\r?\n)+)""").find(dump)
                ?.groupValues?.get(1) ?: throw AssertionError("Color $name not found")
            assertFalse(block.contains("(v31)"), "$name must keep its stock value:\n$block")
        }
    }

    private fun verifyWaveButtonColors(dexFiles: List<DexFile>) {
        val sites = dexFiles.flatMap { it.classes }.flatMap { classDef ->
            classDef.methods.filter { method ->
                calls(method).any { it.isCall(MONET_COLORS, "waveButtonColor") }
            }
        }
        assertEquals(1, sites.size, "Expected one My Vibe agent mapper calling waveButtonColor")
    }

    private fun verifyThemeLogoColor(dexFiles: List<DexFile>, apk: File) {
        val dump = aapt2("dump", "resources", apk.absolutePath)
        fun color(name: String): Long =
            Regex("""resource\s+0x([0-9a-f]+)\s+color/$name\s*\r?\n""").find(dump)
                ?.groupValues?.get(1)?.toLong(16)
                ?: throw AssertionError("Color $name not found in the patched resources")

        // The Compose theme builder reads every themed color; it now reads icon_accent where the
        // stock app reads icon_logo (the full player's play button and other accents).
        val guards = listOf("button_primary_day", "button_primary_disabled_day", "bg_placeholder_day", "icon_accent_day")
            .map(::color)
        val builders = dexFiles.flatMap { it.classes }.flatMap { it.methods }.filter { method ->
            val literals = method.implementation?.instructions
                ?.mapNotNullTo(mutableSetOf()) { (it as? WideLiteralInstruction)?.wideLiteral }
                ?: return@filter false
            literals.containsAll(guards)
        }
        assertEquals(1, builders.size, "Expected one Compose theme color builder")
        val literals = builders.single().implementation!!.instructions
            .mapNotNull { (it as? WideLiteralInstruction)?.wideLiteral }
        assertEquals(2, literals.count { it == color("icon_accent_day") }, "Theme logo color does not use icon_accent_day")
        assertEquals(2, literals.count { it == color("icon_accent_night") }, "Theme logo color does not use icon_accent_night")
        assertFalse(literals.contains(color("icon_logo_day")), "Theme still reads icon_logo_day")
        assertFalse(literals.contains(color("icon_logo_night")), "Theme still reads icon_logo_night")
    }

    /** Resource id of a framework color, read from the SDK's android.jar. */
    private fun androidColorId(name: String): Int {
        val sdk = listOfNotNull(System.getenv("ANDROID_HOME"), System.getenv("ANDROID_SDK_ROOT"))
            .map(::File).first { it.isDirectory }
        val androidJar = File(sdk, "platforms").listFiles()
            ?.filter { File(it, "android.jar").isFile }
            ?.maxByOrNull { it.name.removePrefix("android-").toIntOrNull() ?: 0 }
            ?.let { File(it, "android.jar") }
            ?: throw AssertionError("android.jar was not found under $sdk/platforms")
        java.net.URLClassLoader(arrayOf(androidJar.toURI().toURL()), null).use { loader ->
            return loader.loadClass("android.R\$color").getField(name).getInt(null)
        }
    }

    private fun aapt2(vararg arguments: String): String {
        val process = ProcessBuilder(listOf(resolveAapt2().absolutePath) + arguments)
            .redirectErrorStream(true)
            .start()
        val output = process.inputStream.bufferedReader().use { it.readText() }
        assertEquals(0, process.waitFor(), "aapt2 ${arguments.first()} failed")
        return output
    }

    private fun verifyLyricsFallback(dexFiles: List<DexFile>) {
        val classes = dexFiles.flatMap { it.classes }
        assertTrue(
            classes.any { it.type == LRCLIB_EXTENSION },
            "LRCLIB extension class was not merged",
        )
        assertTrue(
            classes.any { it.type == "Lapp/nyandex/extension/yandexmusic/lyrics/LrcLibCore;" },
            "LRCLIB core class was not merged",
        )

        // Track model: a static helper hands id/title/duration/artists to the extension and marks
        // the track as having lyrics, and the constructor calls it.
        val track = classes.single { classDef ->
            classDef.methods.any { method -> method.name == "nyandexRememberLyricsTrack" }
        }
        val remember = track.methods.single { it.name == "nyandexRememberLyricsTrack" }
        assertTrue(
            calls(remember).any { it.isCall(LRCLIB_EXTENSION, "rememberTrack") },
            "Track helper does not call rememberTrack",
        )
        assertTrue(
            calls(remember).any { it.name == "<init>" && it.parameterTypes.map(Any::toString) == listOf("Z", "Z") },
            "Track helper does not build the lyrics availability",
        )
        assertTrue(
            remember.implementation!!.instructions.any { instruction ->
                val field = (instruction as? ReferenceInstruction)?.reference as? FieldReference
                instruction.opcode == Opcode.IPUT_OBJECT && field?.definingClass == track.type
            },
            "Track helper does not store the lyrics availability",
        )
        assertTrue(
            track.methods.filter { it.name == "<init>" }.any { constructor ->
                calls(constructor).any { it.isCall(track.type, "nyandexRememberLyricsTrack") }
            },
            "Track constructor does not call the lyrics helper",
        )

        // Offline mode: the lyrics button's online flag goes through the extension, right after
        // it is unboxed, so tracks with saved lyrics keep the button.
        val gate = classes.flatMap { it.methods }.filter { method ->
            calls(method).any { it.isCall(LRCLIB_EXTENSION, "offlineLyrics") }
        }
        assertEquals(1, gate.size, "The lyrics button's online flag is not checked for saved lyrics")
        val gateInstructions = gate.single().implementation!!.instructions.toList()
        val gateCall = gateInstructions.indexOfFirst { instruction ->
            ((instruction as? ReferenceInstruction)?.reference as? MethodReference)?.let {
                it.definingClass == LRCLIB_EXTENSION && it.name == "offlineLyrics"
            } == true
        }
        assertTrue(
            gateCall >= 2 && ((gateInstructions[gateCall - 2] as ReferenceInstruction).reference as MethodReference).let {
                it.definingClass == "Ljava/lang/Boolean;" && it.name == "booleanValue"
            },
            "The saved lyrics check does not follow the online flag",
        )

        // Lyrics repository: the download method returns the LRCLIB helper's result right away.
        val repository = classes.single { classDef ->
            classDef.methods.any { it.name == "nyandexLrcLibLyrics" }
        }
        val helper = repository.methods.single { it.name == "nyandexLrcLibLyrics" }
        assertTrue(
            calls(helper).any { it.isCall(LRCLIB_EXTENSION, "lyrics") },
            "Lyrics helper does not call the LRCLIB extension",
        )
        // Entry helper: the extension may load in the background (main-thread callers), else the
        // LRCLIB result helper answers right away.
        val entry = repository.methods.single { it.name == "nyandexLyricsEntry" }
        assertTrue(calls(entry).any { it.isCall(LRCLIB_EXTENSION, "lyricsAsync") }, "Entry does not try the async path")
        assertTrue(calls(entry).any { it.isCall(repository.type, "nyandexLrcLibLyrics") }, "Entry does not build the result")
        assertTrue(
            entry.implementation!!.instructions.any { instruction ->
                instruction.opcode == Opcode.SGET_OBJECT &&
                    ((instruction as ReferenceInstruction).reference as FieldReference).let { field ->
                        classes.single { it.type == field.definingClass }.methods.any { method ->
                            method.implementation?.instructions?.any {
                                ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == "COROUTINE_SUSPENDED"
                            } == true
                        }
                    }
            },
            "Entry does not return the COROUTINE_SUSPENDED marker",
        )

        val callers = repository.methods.filter { method ->
            calls(method).any { it.isCall(repository.type, "nyandexLyricsEntry") }
        }
        assertEquals(1, callers.size, "Expected exactly one call site of the lyrics entry helper")
        val download = callers.single().implementation!!.instructions.toList()
        assertEquals(
            listOf(
                Opcode.MOVE_OBJECT_FROM16, Opcode.MOVE_OBJECT_FROM16, Opcode.MOVE_OBJECT_FROM16,
                Opcode.INVOKE_STATIC, Opcode.MOVE_RESULT_OBJECT, Opcode.RETURN_OBJECT,
            ),
            download.take(6).map { it.opcode },
            "The download method does not return the entry helper's result first",
        )

        // Lyric view report: returns success before reaching the Yandex API.
        val views = repository.methods.single { method ->
            calls(method).any { reference ->
                reference.definingClass == "Lcom/yandex/music/shared/lyrics/LyricsHttpApi;" &&
                    reference.parameterTypes.size == 1 &&
                    reference.parameterTypes[0].toString() != "Ljava/lang/String;"
            }
        }
        assertEquals(
            listOf(Opcode.SGET_OBJECT, Opcode.NEW_INSTANCE, Opcode.INVOKE_DIRECT, Opcode.RETURN_OBJECT),
            views.implementation!!.instructions.take(4).map { it.opcode },
            "The lyric views report is not disabled",
        )
    }

    private fun verifyFcensor(dexFiles: List<DexFile>) {
        val classes = dexFiles.flatMap { it.classes }
        assertTrue(
            classes.any { it.type == FCENSOR_EXTENSION },
            "F_ckCensor extension class was not merged",
        )

        // The list refresh starts before any track model or file-info request is built, and the
        // response class name is passed from the patch because it is obfuscated in some builds.
        val application = classes.single { it.type == "Lru/yandex/music/YMApplication;" }
        val onCreate = application.methods.single {
            it.name == "onCreate" && it.parameterTypes.isEmpty()
        }
        assertTrue(
            calls(onCreate).any { it.isCall(FCENSOR_EXTENSION, "install") },
            "YMApplication.onCreate does not install the replacement list",
        )

        // File-info repository: a replacement DTO goes through the app's own converter and is
        // returned in the repository's success wrapper before the network request.
        val repository = classes.flatMap { it.methods }.single { method ->
            calls(method).any { it.isCall(FCENSOR_EXTENSION, "fileInfo") }
        }
        val start = repository.implementation!!.instructions.toList()
        assertEquals(
            listOf(
                Opcode.MOVE_OBJECT_FROM16,
                Opcode.IF_EQZ,
                Opcode.IGET_OBJECT,
                Opcode.INVOKE_STATIC,
                Opcode.MOVE_RESULT_OBJECT,
                Opcode.IF_EQZ,
                Opcode.CHECK_CAST,
                Opcode.CONST_4,
                Opcode.INVOKE_STATIC,
                Opcode.MOVE_RESULT_OBJECT,
                Opcode.IF_EQZ,
                Opcode.NEW_INSTANCE,
                Opcode.INVOKE_DIRECT,
                Opcode.RETURN_OBJECT,
            ),
            start.take(14).map { it.opcode },
            "The file-info repository does not return the replacement before the request",
        )
        // The repository is a suspend function that its continuation re-enters with a null
        // track id: the null check must skip to the original code, like the other early exits.
        val offsets = start.runningFold(0) { offset, instruction -> offset + instruction.codeUnits }
        val targets = listOf(1, 5, 10).map { index ->
            offsets[index] + (start[index] as OffsetInstruction).codeOffset
        }
        assertEquals(
            listOf(offsets[14], offsets[14], offsets[14]),
            targets,
            "The file-info hook does not fall back to the original code on resume",
        )
        assertTrue(
            calls(repository).any { it.isCall(FCENSOR_EXTENSION, "fileInfo") },
            "The file-info repository does not ask the extension for a replacement",
        )
        val dtoType = ((start[6] as ReferenceInstruction).reference as TypeReference).type
        val converterCall = (start[8] as ReferenceInstruction).reference as MethodReference
        assertEquals(
            listOf(dtoType, "Z"),
            converterCall.parameterTypes.map(Any::toString),
            "The replacement is not converted by the app's file-info converter",
        )
        assertTrue(
            classes.any { classDef ->
                classDef.methods.any { method ->
                    method.name == converterCall.name &&
                        method.parameterTypes.map(Any::toString) == listOf(dtoType, "Z")
                }
            },
            "The app's file-info converter was not found",
        )
        val dtoName = dtoType.removePrefix("L").removeSuffix(";").replace('/', '.')
        assertTrue(
            onCreate.implementation!!.instructions.any { instruction ->
                ((instruction as? ReferenceInstruction)?.reference as? StringReference)?.string == dtoName
            },
            "YMApplication.onCreate does not pass the response type to the extension",
        )
        val wrapperCall = (start[12] as ReferenceInstruction).reference as MethodReference
        assertEquals("<init>", wrapperCall.name, "The repository result wrapper was not built")
        assertEquals(
            listOf("Ljava/lang/Object;"),
            wrapperCall.parameterTypes.map(Any::toString),
            "The repository result wrapper does not take the download info",
        )
        assertEquals(
            wrapperCall.definingClass,
            ((start[11] as ReferenceInstruction).reference as TypeReference).type,
            "The replacement is not wrapped in the repository result type",
        )

        // Track model: the constructor asks the extension for the title at its end.
        val track = classes.single { classDef ->
            classDef.methods.any { it.name == "nyandexFcensorTitle" }
        }
        val helper = track.methods.single { it.name == "nyandexFcensorTitle" }
        assertTrue(
            calls(helper).any { it.isCall(FCENSOR_EXTENSION, "title") },
            "Track title helper does not call the extension",
        )
        assertTrue(
            calls(helper).any { it.isCall(FCENSOR_EXTENSION, "unblock") },
            "Track helper does not unblock tracks from the list",
        )
        assertTrue(
            classes.flatMap { it.methods }.count { method ->
                calls(method).any { it.isCall(FCENSOR_EXTENSION, "albumDto") }
            } >= 2,
            "Album repositories do not serve the list's albums",
        )

        // Badge: the marking enum gains a value that the track getter returns for replaced tracks,
        // and every renderer of the exclamation marking asks the extension about it.
        assertTrue(
            classes.any { classDef -> classDef.fields.any { it.name == "nyandexFcensor" && it.type == classDef.type } },
            "The marking enum has no badge value",
        )
        assertTrue(
            track.methods.any { it.name == "nyandexFcensorBadge" },
            "The track has no badge helper",
        )
        assertTrue(
            classes.flatMap { it.methods }.any { method ->
                calls(method).any { it.isCall(FCENSOR_EXTENSION, "markingIcon") }
            },
            "No marking renderer shows the badge",
        )

        assertTrue(
            classes.flatMap { it.methods }.any { method ->
                calls(method).any { it.isCall("Lapp/nyandex/extension/yandexmusic/fcensor/FcensorApi;", "response") }
            },
            "Retrofit responses are not passed to the extension",
        )

        // API track mapper: removed tracks get the list's metadata before they are mapped.
        val mapper = classes.flatMap { it.methods }.single { method ->
            calls(method).any { it.isCall(FCENSOR_EXTENSION, "trackDto") }
        }
        assertEquals(
            listOf("Lcom/yandex/music/shared/dto/track/TrackDto;"),
            mapper.parameterTypes.map(Any::toString),
            "The list is merged into the wrong method",
        )
        assertEquals(track.type, mapper.returnType, "The hooked mapper does not build the track model")
        assertEquals(
            listOf(Opcode.INVOKE_STATIC_RANGE, Opcode.MOVE_RESULT_OBJECT, Opcode.CHECK_CAST, Opcode.MOVE_OBJECT_FROM16),
            mapper.implementation!!.instructions.take(4).map { it.opcode },
            "The track mapper does not replace its argument first",
        )
        assertTrue(
            helper.implementation!!.instructions.any { instruction ->
                instruction.opcode == Opcode.IPUT_OBJECT &&
                    ((instruction as? ReferenceInstruction)?.reference as? FieldReference)?.let { field ->
                        field.definingClass == track.type && field.name == "c"
                    } == true
            },
            "Track title helper does not store the title",
        )
        assertTrue(
            track.methods.filter { it.name == "<init>" }.any { constructor ->
                calls(constructor).any { it.isCall(track.type, "nyandexFcensorTitle") }
            },
            "Track constructor does not call the title helper",
        )
    }

    private fun verifyLyricsPrefetch(dexFiles: List<DexFile>) {
        val classes = dexFiles.flatMap { it.classes }
        val track = classes.single { classDef -> classDef.methods.any { it.name == "nyandexPrefetchNextLyrics" } }
        val helper = track.methods.single { it.name == "nyandexPrefetchNextLyrics" }
        assertTrue(
            calls(helper).any { it.definingClass == LRCLIB_EXTENSION && it.name == "prefetch" },
            "Prefetch helper does not call the LRCLIB extension",
        )
        assertTrue(
            track.methods.any { it.name == "nyandexRememberLyricsTrack" },
            "Prefetch helper is not on the track model",
        )

        // Exactly one static queue helper hands its result to the prefetch helper, right before returning.
        val callers = classes.flatMap { classDef ->
            classDef.methods.filter { method ->
                calls(method).any { it.definingClass == track.type && it.name == "nyandexPrefetchNextLyrics" }
            }
        }
        assertEquals(1, callers.size, "Expected one next-queue-item helper calling the prefetch helper")
        val instructions = callers.single().implementation!!.instructions.toList()
        assertEquals(Opcode.RETURN_OBJECT, instructions.last().opcode)
        assertEquals(Opcode.INVOKE_STATIC_RANGE, instructions[instructions.size - 2].opcode)
        assertEquals(
            (instructions.last() as OneRegisterInstruction).registerA,
            (instructions[instructions.size - 2] as com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction).startRegister,
            "The prefetch helper does not receive the returned queue item",
        )
    }

    private fun verifyTrackCacheRow(dexFiles: List<DexFile>) {
        val classes = dexFiles.flatMap { it.classes }
        val row = classes.single { classDef -> classDef.methods.any { it.name == "nyandexLyricsCacheRow" } }
        assertTrue(
            row.methods.any { method ->
                method.name == "toString" && method.implementation!!.instructions.any {
                    ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == "TrackCacheRow(trackId="
                }
            },
            "The lyrics cache row helper is not on the track cache row",
        )
        val helper = row.methods.single { it.name == "nyandexLyricsCacheRow" }
        assertTrue(
            calls(helper).any { it.definingClass == LRCLIB_EXTENSION && it.name == "cacheRow" },
            "Cache row helper does not call the LRCLIB extension",
        )
        val constructors = row.methods.filter { method ->
            method.name == "<init>" && calls(method).any { it.definingClass == row.type && it.name == "nyandexLyricsCacheRow" }
        }
        assertEquals(1, constructors.size, "Expected one track cache row constructor calling the helper")
    }

    private fun verifyShareLinks(dexFiles: List<DexFile>) {
        val classes = dexFiles.flatMap { it.classes }
        assertTrue(classes.any { it.type == SHARE_LINKS }, "Share links extension class was not merged")
        val callers = classes.flatMap { classDef ->
            classDef.methods.filter { method ->
                method.implementation?.instructions?.any { instruction ->
                    val reference = (instruction as? ReferenceInstruction)?.reference as? MethodReference
                    reference?.definingClass == SHARE_LINKS && reference.name == "clean"
                } == true
            }
        }
        assertEquals(1, callers.size, "Expected one share link builder calling ShareLinks.clean")
        val instructions = callers.single().implementation!!.instructions.toList()
        val clean = instructions.indexOfFirst { instruction ->
            ((instruction as? ReferenceInstruction)?.reference as? MethodReference)?.definingClass == SHARE_LINKS
        }
        val toString = (instructions[clean - 2] as ReferenceInstruction).reference as MethodReference
        assertEquals("toString", toString.name, "ShareLinks.clean does not follow the link's toString()")
        assertEquals(Opcode.MOVE_RESULT_OBJECT, instructions[clean + 1].opcode)
        val register = (instructions[clean + 1] as OneRegisterInstruction).registerA
        assertEquals(register, (instructions[clean - 1] as OneRegisterInstruction).registerA)
        assertTrue(
            instructions.drop(clean + 2).any { it.opcode == Opcode.RETURN_OBJECT && (it as OneRegisterInstruction).registerA == register },
            "The cleaned link is not what the builder returns",
        )
    }

    private fun verifyV2TriggerAnnotations(dexFiles: List<DexFile>) {
        val triggerApi = dexFiles.asSequence()
            .flatMap { it.classes.asSequence() }
            .firstOrNull { it.type == "Lcom/yandex/music/shared/bdu/trigger/network/TriggerApi;" }
            ?: throw AssertionError("TriggerApi class was not found")

        val annotations = triggerApi.methods.flatMap { method ->
            method.annotations.flatMap { it.stringValues() }
        }
        assertEquals(
            3,
            annotations.count { it == "127.0.0.1" },
            "Expected three redirected v2 trigger annotations",
        )
    }

    private fun verifyFirebaseCertificate(dexFiles: List<DexFile>) {
        val method = dexFiles.asSequence()
            .flatMap { it.classes.asSequence() }
            .flatMap { classDef -> classDef.methods.asSequence() }
            .firstOrNull { candidate ->
                candidate.implementation?.instructions?.any { instruction ->
                    val reference = (instruction as? ReferenceInstruction)?.reference
                    reference is StringReference && reference.string == "X-Android-Cert"
                } == true
            }
            ?: throw AssertionError("Firebase Installations request method was not found")

        val instructions = method.implementation?.instructions?.toList() ?: emptyList()
        val index = instructions.indexOfFirst {
            val reference = (it as? ReferenceInstruction)?.reference
            reference is StringReference && reference.string == STOCK_CERT_SHA1
        }
        assertTrue(index >= 0, "Stock certificate fingerprint was not found")

        val certificate = instructions[index] as OneRegisterInstruction
        val call = instructions.getOrNull(index + 1)
        assertEquals(Opcode.INVOKE_VIRTUAL, call?.opcode, "Fingerprint is not followed by addRequestProperty")
        val methodReference = (call as? ReferenceInstruction)?.reference as? MethodReference
        assertEquals("Ljava/net/URLConnection;", methodReference?.definingClass)
        assertEquals("addRequestProperty", methodReference?.name)
        assertEquals(
            certificate.registerA,
            (call as FiveRegisterInstruction).registerE,
            "Fingerprint is not passed as the third addRequestProperty argument",
        )
    }

    private fun verifyPassportAccountType(dexFiles: List<DexFile>, instructionStrings: Set<String>, apk: File) {
        val fieldStrings = dexFiles.flatMap { dex ->
            dex.classes.flatMap { classDef ->
                classDef.staticFields.mapNotNull { field ->
                    (field.initialValue as? StringEncodedValue)?.value
                }
            }
        }
        val allStrings = instructionStrings + fieldStrings

        assertFalse(
            allStrings.any { it == STOCK_ACCOUNT_TYPE },
            "The stock Passport account type is still used by DEX instructions or static fields",
        )
        assertTrue(
            allStrings.any { it == ISOLATED_ACCOUNT_TYPE },
            "The isolated Passport account type was not written to DEX",
        )

        val dump = aapt2("dump", "resources", apk.absolutePath)

        val value = Regex(
            """resource\s+\S+\s+string/passport_account_type\s*\r?\n\s*\(\)\s+"([^"]*)"""",
        ).find(dump)?.groupValues?.get(1)

        assertEquals(
            ISOLATED_ACCOUNT_TYPE,
            value,
            "passport_account_type resource was not renamed",
        )

        // Another Yandex app owns this signature permission on most devices, and redeclaring it
        // fails the install with INSTALL_FAILED_DUPLICATE_PERMISSION.
        val manifest = aapt2("dump", "xmltree", "--file", "AndroidManifest.xml", apk.absolutePath)
        val declaresReadCredentials = Regex(
            """E: permission \(line=\d+\)(?:\r?\n\s+A: [^\n]*)*?\r?\n\s+A: [^\n]*android:name[^\n]*"com\.yandex\.permission\.READ_CREDENTIALS"""",
        ).containsMatchIn(manifest)
        assertFalse(declaresReadCredentials, "com.yandex.permission.READ_CREDENTIALS is still declared")
        assertTrue(
            manifest.contains("\"com.yandex.permission.AM_COMMUNICATION\""),
            "The AM_COMMUNICATION request the Passport library checks for was removed",
        )
    }

    private fun verifyTelemetryManifest(apk: File) {
        val manifest = aapt2("dump", "xmltree", "--file", "AndroidManifest.xml", apk.absolutePath)
        fun declares(name: String) = manifest.contains("\"$name\"")

        listOf(
            "io.appmetrica.analytics.internal.AppMetricaService",
            "io.appmetrica.analytics.internal.AppMetricaMainProcessService",
            "io.appmetrica.analytics.internal.PreloadInfoContentProvider",
            "com.google.firebase.sessions.SessionLifecycleService",
            "com.google.android.datatransport.runtime.backends.TransportBackendDiscovery",
            "com.google.android.datatransport.runtime.scheduling.jobscheduling.JobInfoSchedulerService",
            "com.google.android.datatransport.runtime.scheduling.jobscheduling.AlarmManagerSchedulerBroadcastReceiver",
            "com.appsflyer.MultipleInstallBroadcastReceiver",
            "com.google.android.gms.permission.AD_ID",
            "android.permission.ACCESS_ADSERVICES_ATTRIBUTION",
            "com.google.android.finsky.permission.BIND_GET_INSTALL_REFERRER_SERVICE",
            "com.appsflyer.referrer.INSTALL_PROVIDER",
            "com.yandex.android.advid.IDENTIFIER_SERVICE",
            "com.uodis.opendevice.OPENIDS_SERVICE",
            "com.yandex.preinstallsatellite.appmetrica.AppMetricaContentProvider",
        ).forEach { assertFalse(declares(it), "Telemetry manifest entry remains: $it") }

        // Notifications must keep working.
        listOf(
            "ru.yandex.music.push.update.YaMetricaMessagingService",
            "com.yandex.metrica.push.firebase.MetricaMessagingService",
            "com.yandex.metrica.push.service.PushService",
            "com.google.firebase.messaging.FirebaseMessagingService",
            "com.google.firebase.iid.FirebaseInstanceIdReceiver",
            "firebase_crashlytics_collection_enabled",
            "firebase_sessions_enabled",
        ).forEach { assertTrue(declares(it), "Manifest entry is missing: $it") }
    }

    private fun resolveAapt2(): File {
        val sdk = listOfNotNull(
            System.getenv("ANDROID_HOME"),
            System.getenv("ANDROID_SDK_ROOT"),
            System.getenv("ANDROID_SDK"),
        ).map(::File).firstOrNull { it.isDirectory }
            ?: throw AssertionError("Android SDK location is not set")

        val buildTools = File(sdk, "build-tools")
        return buildTools.listFiles()
            ?.filter { it.isDirectory }
            ?.sortedByDescending { it.name }
            ?.map { File(it, "aapt2") }
            ?.firstOrNull { it.isFile }
            ?: throw AssertionError("aapt2 was not found under $buildTools")
    }
}

private fun Annotation.stringValues(): List<String> = elements.mapNotNull { element ->
    (element.value as? StringEncodedValue)?.value
}
