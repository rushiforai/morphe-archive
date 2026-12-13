/*
 * Copyright 2026 Nyandex contributors.
 *
 * Nyandex: Yandex patches for Morphe Patcher.
 * Licensed under the GNU General Public License v3.0; see LICENSE and NOTICE.
 */

package app.nyandex.patches.yandexkeyboard

import app.morphe.patcher.Patcher
import app.morphe.patcher.PatcherConfig
import app.nyandex.patches.yandexkeyboard.misc.account.isolateKeyboardPassportAccountPatch
import app.nyandex.patches.yandexkeyboard.misc.branding.nyandexKeyboardLogoPatch
import app.nyandex.patches.yandexkeyboard.misc.themes.deleteKeyboardThemesPatch
import app.nyandex.patches.yandexkeyboard.misc.typing.improveKeyboardTypingPatch
import app.nyandex.patches.yandexkeyboard.misc.features.ACCOUNT_ENDPOINTS
import app.nyandex.patches.yandexkeyboard.misc.features.AI_ENDPOINTS
import app.nyandex.patches.yandexkeyboard.misc.features.ALICE_ENDPOINTS
import app.nyandex.patches.yandexkeyboard.misc.features.DOWNLOAD_ENDPOINTS
import app.nyandex.patches.yandexkeyboard.misc.features.MEDIA_SEARCH_ENDPOINTS
import app.nyandex.patches.yandexkeyboard.misc.features.PUSH_ENDPOINTS
import app.nyandex.patches.yandexkeyboard.misc.features.TRANSLATION_ENDPOINTS
import app.nyandex.patches.yandexkeyboard.misc.features.VOICE_ENDPOINTS
import app.nyandex.patches.yandexkeyboard.misc.features.disableAccountPatch
import app.nyandex.patches.yandexkeyboard.misc.features.disableAiFeaturesPatch
import app.nyandex.patches.yandexkeyboard.misc.features.disableAlicePatch
import app.nyandex.patches.yandexkeyboard.misc.features.disableDownloadsPatch
import app.nyandex.patches.yandexkeyboard.misc.features.disableMediaSearchPatch
import app.nyandex.patches.yandexkeyboard.misc.features.disablePushPatch
import app.nyandex.patches.yandexkeyboard.misc.features.disableTranslationPatch
import app.nyandex.patches.yandexkeyboard.misc.features.disableVoiceInputPatch
import app.nyandex.patches.yandexkeyboard.misc.telemetry.TELEMETRY_ENDPOINTS
import app.nyandex.patches.yandexkeyboard.shared.FORCED_FLAG_METHOD
import app.nyandex.patches.yandexkeyboard.misc.promo.RATE_VIEW
import app.nyandex.patches.yandexkeyboard.misc.promo.SUGGEST_PROMO_VIEW
import app.nyandex.patches.yandexkeyboard.misc.promo.hideKeyboardPromoPatch
import app.nyandex.patches.yandexkeyboard.misc.telemetry.SEND_SERVICE
import app.nyandex.patches.yandexkeyboard.misc.telemetry.disableKeyboardTelemetryPatch
import app.nyandex.patches.yandexmusic.loadDexFiles
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.DexFile
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.runBlocking
import org.junit.jupiter.api.Assumptions.assumeTrue
import org.junit.jupiter.api.Test
import java.io.File
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

private val REMOVED_URLS = listOf(
    "ursa-major.keyboard.yandex.net",
    "ursa-minor.keyboard.yandex.net",
    "https://startup.mobile.yandex.net/",
    "https://yandex.ru/clck/jclck",
    "https://api.browser.yandex.ru/uma_proto",
)

private val FORCED_FLAGS = listOf("n23g", "session_history_tracking_enabled", "s14r", "s14g", "s15s", "ai_assistant_fix_promo_on_input_changed", "alice_chat_in_suggest_panel", "c11n", "t22e")

class YandexKeyboardPatchApplyTest {
    @Test
    fun `all keyboard patches apply and the patched dex matches the expected changes`() {
        val apkPath = System.getenv("YK_APK")
        assumeTrue(apkPath != null, "Set YK_APK to a stock Yandex Keyboard base.apk to run this test")
        val apk = File(apkPath!!)
        assertTrue(apk.isFile, "Test APK not found: $apk")

        val tmp = File(System.getProperty("java.io.tmpdir"))
        val output = System.getenv("YK_OUT")?.let(::File) ?: File(tmp, "yk-patched.apk")

        hideKeyboardPromoPatch.options["hideAliceButtons"] = true

        // /tmp is RAM-backed here: the work directory is removed once the APK is written.
        val workDirectory = File(tmp, "yk-patch-run")
        Patcher(PatcherConfig(apkFile = apk, temporaryFilesPath = workDirectory, validate = true)).use { patcher ->
            patcher += setOf(
                disableKeyboardTelemetryPatch,
                isolateKeyboardPassportAccountPatch,
                hideKeyboardPromoPatch,
                disableVoiceInputPatch,
                disableAlicePatch,
                disableAiFeaturesPatch,
                disableTranslationPatch,
                disableMediaSearchPatch,
                disableAccountPatch,
                disablePushPatch,
                disableDownloadsPatch,
                nyandexKeyboardLogoPatch,
                deleteKeyboardThemesPatch,
                improveKeyboardTypingPatch,
            )
            runBlocking { patcher().toList() }.forEach { result ->
                result.exception?.let { throw AssertionError("${result.patch.name} failed", it) }
            }
            patcher.writeApk(output)
        }
        workDirectory.deleteRecursively()

        val dexFiles = loadDexFiles(output)
        verifyBranchTargets(dexFiles)
        val classes = dexFiles.flatMap(DexFile::getClasses).associateBy(ClassDef::getType)
        val strings = classes.values.flatMapTo(mutableSetOf()) { classDef ->
            classDef.methods.flatMap { method ->
                method.implementation?.instructions?.toList().orEmpty().mapNotNull {
                    ((it as? ReferenceInstruction)?.reference as? StringReference)?.string
                }
            }
        }

        REMOVED_URLS.forEach { url -> assertFalse(strings.any { it.contains(url) }, "Telemetry URL remains: $url") }
        assertTrue(strings.any { it.contains("://127.0.0.1:9") }, "URLs were not redirected")
        val allCut = TELEMETRY_ENDPOINTS + VOICE_ENDPOINTS + ALICE_ENDPOINTS + AI_ENDPOINTS + TRANSLATION_ENDPOINTS +
            MEDIA_SEARCH_ENDPOINTS + ACCOUNT_ENDPOINTS + PUSH_ENDPOINTS + DOWNLOAD_ENDPOINTS
        allCut.forEach { endpoint ->
            val host = endpoint.host.trimEnd('.')
            val left = strings.filter { value ->
                Regex("(https?|wss?)://([^/\\s\"]*\\.)?" + Regex.escape(host)).containsMatchIn(value) &&
                    (endpoint.path.isEmpty() || value.contains(host + endpoint.path))
            }
            assertTrue(left.isEmpty(), "Cut endpoint $endpoint remains in: ${left.take(3)}")
        }
        assertTrue("com.yandex.passport.morphe.keyboard" in strings, "Passport account type was not renamed")
        assertFalse("com.yandex.passport" in strings, "Stock Passport account type remains")

        val onStartJob = classes.getValue(SEND_SERVICE).methods.single { it.name == "onStartJob" }
        val first = onStartJob.implementation!!.instructions.take(2).map { it.opcode }
        assertEquals(listOf(Opcode.CONST_4, Opcode.RETURN), first, "Statistics job still runs")

        fun startsWithReturn(method: com.android.tools.smali.dexlib2.iface.Method) =
            method.implementation?.instructions?.firstOrNull()?.opcode == Opcode.RETURN_VOID

        val promoTriggers = classes.values.filter { c -> c.type != SUGGEST_PROMO_VIEW && c.fields.any { it.type == SUGGEST_PROMO_VIEW } }
            .flatMap { it.methods }
            .filter { method ->
                method.implementation?.instructions?.toList().orEmpty().any {
                    ((it as? ReferenceInstruction)?.reference as? MethodReference)?.definingClass == SUGGEST_PROMO_VIEW &&
                        ((it as ReferenceInstruction).reference as MethodReference).name == "a"
                }
            }
        assertTrue(promoTriggers.size >= 3, "Expected the three promo triggers, found ${promoTriggers.size}")
        promoTriggers.forEach { assertTrue(startsWithReturn(it), "Promo trigger ${it.definingClass}->${it.name} still runs") }

        val rateShow = classes.values.filter { c -> c.fields.any { it.type == RATE_VIEW } && c.type != RATE_VIEW }
            .flatMap { it.methods }.single { method ->
                method.implementation?.instructions?.toList().orEmpty().any {
                    ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == "show"
                } && method.implementation?.instructions?.any {
                    ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == "rate"
                } == true && method.parameterTypes.isEmpty() && method.returnType == "V"
            }
        assertTrue(startsWithReturn(rateShow), "Rate bar still shows")

        // The flag value getter calls a chain of helpers that compare the names.
        val helpers = classes.values.flatMap { it.methods }.filter { it.name.startsWith(FORCED_FLAG_METHOD) }
        assertTrue(helpers.size >= 2, "Flag helpers were not added")
        val owner = classes.getValue(helpers.first().definingClass)
        assertTrue(
            owner.methods.any { method ->
                !method.name.startsWith(FORCED_FLAG_METHOD) && method.implementation?.instructions?.any {
                    ((it as? ReferenceInstruction)?.reference as? MethodReference)?.name?.startsWith(FORCED_FLAG_METHOD) == true
                } == true
            },
            "Flag value getter does not call the helpers",
        )
        val getterStrings = helpers.flatMap { helper ->
            helper.implementation!!.instructions.mapNotNull {
                ((it as? ReferenceInstruction)?.reference as? StringReference)?.string
            }
        }
        FORCED_FLAGS.forEach { flag -> assertTrue(flag in getterStrings, "Flag $flag is not forced") }

        val allMethods = classes.values.flatMap { it.methods }
        assertTrue(allMethods.any { it.name == "nyandexFilterItems" }, "Strip filter was not added")
        assertTrue(allMethods.any { it.name == "nyandexVisibleEntries" }, "Big menu filter was not added")
    }

    /**
     * ART rejects a class whose branches land inside an instruction. That happens when inserted code
     * uses `const-string` and the dex writer widens it to `const-string/jumbo` in a large dex, so
     * every method of the patched dex is checked, not only the ones we know we touched.
     */
    private fun verifyBranchTargets(dexFiles: List<DexFile>) {
        dexFiles.flatMap { it.classes }.forEach { classDef ->
            classDef.methods.forEach { method ->
                val instructions = method.implementation?.instructions?.toList() ?: return@forEach
                val starts = HashSet<Int>()
                var offset = 0
                instructions.forEach { starts += offset; offset += it.codeUnits }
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
            }
        }
    }
}
