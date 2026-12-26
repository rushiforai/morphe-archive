/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.patches.zalo

import app.morphe.patcher.Patcher
import app.morphe.patcher.PatcherConfig
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.runBlocking
import java.io.File
import java.nio.file.Files
import java.security.MessageDigest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import org.junit.jupiter.api.Assumptions.assumeTrue
import org.w3c.dom.Element

class ZaloUiResourceExecutionTest {
    @Test fun appliesUiCandidatesToStockInput() {
        val path = System.getenv("KZX_ZALO_STOCK_APK")
        assumeTrue(!path.isNullOrBlank(), "Set KZX_ZALO_STOCK_APK to pinned stock 261201901 base")
        verify(File(checkNotNull(path)), preview = false)
    }

    @Test fun appliesPreviewCandidatesToPinnedStockInput() {
        val path = System.getenv("KZX_ZALO_PREVIEW_STOCK_APK")
        assumeTrue(!path.isNullOrBlank(), "Set KZX_ZALO_PREVIEW_STOCK_APK to pinned stock 261202903 base")
        verify(File(checkNotNull(path)), preview = true)
    }

    @Test fun previewKeepsStockLauncherNameWithoutRenameSelection() {
        val path = System.getenv("KZX_ZALO_PREVIEW_STOCK_APK")
        assumeTrue(!path.isNullOrBlank(), "Set KZX_ZALO_PREVIEW_STOCK_APK to pinned stock 261202903 base")
        verify(File(checkNotNull(path)), preview = true, rename = false)
    }

    @Test fun appliesOnlyOledThemeResourcesToPinnedPreview() = verifyPreviewOled(includeBehavior = false)

    @Test fun appliesFullOledThemeToPinnedPreview() = verifyPreviewOled(includeBehavior = true)

    @Test fun bindsCacheReviewIndependentlyOnPinnedPreview() {
        val path = System.getenv("KZX_ZALO_PREVIEW_STOCK_APK")
        assumeTrue(!path.isNullOrBlank(), "Set KZX_ZALO_PREVIEW_STOCK_APK to pinned stock 261202903 base")
        val apk = File(checkNotNull(path))
        verifyDigest(apk, preview = true)
        val readback = patch(name = "Zalo cache review settings readback") {
            dependsOn(zaloMediaAutoPurgeSuitePatch)
            execute {
                val binding = mutableClassDefBy("Lapp/zaxor/extension/zalo/settings/CacheReview;")
                    .methods.single { it.name == "appliedBinding" }
                assertEquals("ready", binding.implementation!!.instructions.mapNotNull {
                    ((it as? ReferenceInstruction)?.reference as? StringReference)?.string
                }.single())
                assertEquals(1, ZaloSettingsFingerprint.method.implementation!!.instructions.count {
                    (it as? ReferenceInstruction)?.reference?.toString() ==
                        "$ZAXOR_SETTINGS->attachMediaAutoPurge(Landroid/view/View;Landroid/view/View;)V"
                })
            }
        }
        val scratch = Files.createTempDirectory("zalo-cache-review-readback-").toFile()
        try {
            Patcher(PatcherConfig(apk, scratch)).use { patcher ->
                patcher += setOf(readback)
                val results = runBlocking { patcher().toList() }
                results.forEach { result ->
                    result.exception?.let { throw AssertionError("Cache review hook failed", it) }
                }
                assertTrue(results.any { it.patch == readback })
            }
        } finally {
            check(scratch.deleteRecursively())
        }
    }

    @Test fun readsBackExifSourcePathOnPinnedPreview() {
        val path = System.getenv("KZX_ZALO_PREVIEW_STOCK_APK")
        assumeTrue(!path.isNullOrBlank(), "Set KZX_ZALO_PREVIEW_STOCK_APK to pinned stock 261202903 base")
        val apk = File(checkNotNull(path))
        verifyDigest(apk, preview = true)
        val readback = patch(name = "Zalo EXIF upload source readback") {
            dependsOn(zaloExifCccdVaultPatch)
            execute {
                val upload = mutableClassDefBy("Lcjs;").methods.single {
                    it.name == "c" && it.returnType == "Lyjs;" && it.parameterTypes.size == 8
                }
                val body = upload.implementation!!.instructions
                assertEquals("$EXIF_STRIPPER->sanitizePhotoPath(Ljava/lang/String;)Ljava/lang/String;",
                    (body[0] as ReferenceInstruction).reference.toString())
                val call = body[0] as RegisterRangeInstruction
                assertEquals(1, call.registerCount)
                assertEquals(17, call.startRegister)
                assertEquals(Opcode.MOVE_RESULT_OBJECT, body[1].opcode)
                assertEquals(17, (body[1] as OneRegisterInstruction).registerA)
                assertEquals(1, ZaloSettingsFingerprint.method.implementation!!.instructions.count {
                    (it as? ReferenceInstruction)?.reference?.toString() ==
                        "$ZAXOR_SETTINGS->attachStripPhotoExif(Landroid/view/View;Landroid/view/View;)V"
                })
            }
        }
        val scratch = Files.createTempDirectory("zalo-exif-source-readback-").toFile()
        try {
            Patcher(PatcherConfig(apk, scratch)).use { patcher ->
                patcher += setOf(readback)
                val results = runBlocking { patcher().toList() }
                results.forEach { result ->
                    result.exception?.let { throw AssertionError("EXIF source-path hook failed", it) }
                }
                assertTrue(results.any { it.patch == zaloExifCccdVaultPatch })
                assertTrue(results.any { it.patch == readback })
            }
        } finally {
            check(scratch.deleteRecursively())
        }
    }

    @Test fun readsBackNotificationToolsWithoutHiddenLabOnPinnedPreview() {
        val path = System.getenv("KZX_ZALO_PREVIEW_STOCK_APK")
        assumeTrue(!path.isNullOrBlank(), "Set KZX_ZALO_PREVIEW_STOCK_APK to pinned stock 261202903 base")
        val apk = File(checkNotNull(path))
        verifyDigest(apk, preview = true)
        val readback = patch(name = "Zalo standalone notification tools readback") {
            dependsOn(labAlerts)
            execute {
                val wave = mutableClassDefBy("Lapp/zaxor/extension/zalo/settings/Wave901;")
                val tools = wave.methods.single { it.name == "notificationToolsHooks" }
                assertEquals("ready", tools.implementation!!.instructions.mapNotNull {
                    ((it as? ReferenceInstruction)?.reference as? StringReference)?.string
                }.single())
                val settings = ZaloSettingsFingerprint.method.implementation!!.instructions
                    .mapNotNull { (it as? ReferenceInstruction)?.reference?.toString() }
                assertEquals(1, settings.count {
                    it == "$ZAXOR_SETTINGS->attachNotificationPrivacyShield(Landroid/view/View;Landroid/view/View;)V"
                })
                assertTrue(settings.none { it.contains("attachHiddenZaloFeatures") })
            }
        }
        val scratch = Files.createTempDirectory("zalo-notification-tools-readback-").toFile()
        try {
            Patcher(PatcherConfig(apk, scratch)).use { patcher ->
                patcher += setOf(readback)
                val results = runBlocking { patcher().toList() }
                results.forEach { result ->
                    result.exception?.let { throw AssertionError("Standalone notification tools failed", it) }
                }
                assertTrue(results.any { it.patch == labAlerts })
                assertTrue(results.any { it.patch == readback })
            }
        } finally {
            check(scratch.deleteRecursively())
        }
    }

    @Test fun readsBackFullPrivacySuiteHooksOnPinnedPreview() {
        val path = System.getenv("KZX_ZALO_PREVIEW_STOCK_APK")
        assumeTrue(!path.isNullOrBlank(), "Set KZX_ZALO_PREVIEW_STOCK_APK to pinned stock 261202903 base")
        val apk = File(checkNotNull(path))
        verifyDigest(apk, preview = true)
        val selection = zaloRecentsBlurNotifShieldPatch
        val readback = patch(name = "Zalo Recents and Message Blur hook readback") {
            dependsOn(selection)
            execute {
                val start = mainApplicationAttachBaseContext()
                val startCode = checkNotNull(start.implementation).instructions
                val recents = "$RECENTS_PRIVACY->install(Landroid/content/Context;)V"
                val install = startCode.indices.single {
                    (startCode[it] as? ReferenceInstruction)?.reference?.toString() == recents
                }
                assertTrue(install > attachBaseContextSuperIndex(start))

                val chat = ZaloChatViewAnchor.OnViewCreatedFingerprint.method
                val body = checkNotNull(chat.implementation).instructions
                val attach = "$MESSAGE_SHIELD->attachChat(Landroid/view/View;)V"
                val index = body.indices.single {
                    (body[it] as? ReferenceInstruction)?.reference?.toString() == attach
                }
                assertEquals(Opcode.INVOKE_SUPER, body[index - 1].opcode)
                val chatInvoke = body[index] as RegisterRangeInstruction
                assertEquals(1, chatInvoke.registerCount)
                assertEquals(chat.implementation!!.registerCount - 2, chatInvoke.startRegister)

                val inbox = ZaloMessagesViewAnchor.CreateViewFingerprint.method
                val inboxBody = checkNotNull(inbox.implementation).instructions
                val exit = inboxBody.indices.single { inboxBody[it].opcode == Opcode.RETURN_OBJECT }
                val ret = inboxBody[exit] as OneRegisterInstruction
                val call = inboxBody[exit - 1]
                assertEquals("$MESSAGE_SHIELD->attachInbox(Landroid/view/View;)V",
                    (call as ReferenceInstruction).reference.toString())
                assertEquals(ret.registerA, (call as RegisterRangeInstruction).startRegister)

                val extension = mutableClassDefBy(NOTIFICATION_PRIVACY)
                val baked = extension.methods.single { it.name == "bakedCidGetter" }
                assertEquals("P", baked.implementation!!.instructions.mapNotNull {
                    ((it as? ReferenceInstruction)?.reference as? StringReference)?.string
                }.single())
                val post = mutableClassDefBy("Lciv;").methods.single {
                    it.name == "f" && it.parameterTypes.size == 3 &&
                        it.parameterTypes[1] == "Landroid/app/Notification;"
                }
                val dispatchCode = post.implementation!!.instructions
                val dispatch = dispatchCode.indices.single {
                    (dispatchCode[it] as? ReferenceInstruction)?.reference?.toString() ==
                        "Ljji;->d(ILandroid/app/Notification;)V"
                }
                assertEquals(Opcode.MOVE_RESULT_OBJECT, dispatchCode[dispatch - 5].opcode)
                assertEquals("$NOTIFICATION_PRIVACY->apply(ILandroid/app/Notification;)Landroid/app/Notification;",
                    (dispatchCode[dispatch - 6] as ReferenceInstruction).reference.toString())
                assertEquals(Opcode.IF_NEZ, dispatchCode[dispatch - 4].opcode)
                assertEquals("$NOTIFICATION_PRIVACY->takeSuppressedOriginal()Landroid/app/Notification;",
                    (dispatchCode[dispatch - 3] as ReferenceInstruction).reference.toString())
                assertEquals(Opcode.MOVE_RESULT_OBJECT, dispatchCode[dispatch - 2].opcode)
            }
        }
        val scratch = Files.createTempDirectory("zalo-preview-privacy-hooks-").toFile()
        try {
            Patcher(PatcherConfig(apk, scratch)).use { patcher ->
                patcher += setOf(readback)
                val results = runBlocking { patcher().toList() }
                results.forEach { result ->
                    result.exception?.let { throw AssertionError("Preview privacy hooks failed", it) }
                }
                assertTrue(results.any { it.patch == selection })
                assertTrue(results.any { it.patch == readback })
            }
        } finally {
            check(scratch.deleteRecursively())
        }
    }

    @Test fun notificationHooksSkipStaleAccountOnPinnedPreview() = verifyNotificationAccountGate(preview = true)

    @Test fun readsBackFloatingCallHooksOnPinnedPreview() {
        val path = System.getenv("KZX_ZALO_PREVIEW_STOCK_APK")
        assumeTrue(!path.isNullOrBlank(), "Set KZX_ZALO_PREVIEW_STOCK_APK to pinned stock 261202903 base")
        val apk = File(checkNotNull(path))
        verifyDigest(apk, preview = true)
        val selection = floatingCallWindowPatch
        val readback = patch(name = "Zalo floating call confirmation readback") {
            dependsOn(selection)
            execute {
                val chat = ZaloChatViewAnchor.OnViewCreatedFingerprint.method
                val chatImpl = checkNotNull(chat.implementation)
                val body = chatImpl.instructions
                val bind = body.indices.single {
                    (body[it] as? ReferenceInstruction)?.reference?.toString() ==
                        "Lapp/zaxor/extension/zalo/call/ChatCallWindow;->bind(Ljava/lang/Object;Landroid/view/View;)V"
                }
                assertEquals(Opcode.INVOKE_SUPER, body[bind - 1].opcode)
                val binding = body[bind] as RegisterRangeInstruction
                assertEquals(chatImpl.registerCount - 3, binding.startRegister)
                assertEquals(2, binding.registerCount)

                val dispatch = ChatHeaderActionFingerprint.method
                val dispatchImpl = checkNotNull(dispatch.implementation)
                val code = dispatchImpl.instructions
                val guard = code.indices.single {
                    (code[it] as? ReferenceInstruction)?.reference?.toString() ==
                        "$CALL_CONFIRMATION->interceptChatAction(Ljava/lang/Object;Ljava/lang/Object;)Z"
                }
                val invocation = code[guard] as RegisterRangeInstruction
                assertEquals(dispatchImpl.registerCount - 2, invocation.startRegister)
                assertEquals(2, invocation.registerCount)
                assertEquals(Opcode.MOVE_RESULT, code[guard + 1].opcode)
                assertEquals(Opcode.IF_EQZ, code[guard + 2].opcode)
                assertEquals(Opcode.RETURN_VOID, code[guard + 3].opcode)
                assertEquals(code[guard + 2].codeUnits + code[guard + 3].codeUnits,
                    (code[guard + 2] as OffsetInstruction).codeOffset)
                val stockFirst = (code[guard + 4] as ReferenceInstruction).reference as StringReference
                assertEquals("https://help.zalo.me/", stockFirst.string)

                val stub = mutableClassDefBy(CALL_CONFIRMATION).methods.single { it.name == "dispatchMethodName" }
                assertEquals(dispatch.name, stub.implementation!!.instructions.mapNotNull {
                    ((it as? ReferenceInstruction)?.reference as? StringReference)?.string
                }.single())
                val settings = ZaloSettingsFingerprint.method
                assertEquals(1, settings.implementation!!.instructions.count {
                    (it as? ReferenceInstruction)?.reference?.toString() ==
                        "$ZAXOR_SETTINGS->attachConfirmBeforeCall(Landroid/view/View;Landroid/view/View;)V"
                })
            }
        }
        val scratch = Files.createTempDirectory("zalo-preview-floating-call-").toFile()
        try {
            Patcher(PatcherConfig(apk, scratch)).use { patcher ->
                patcher += setOf(readback)
                val results = runBlocking { patcher().toList() }
                results.forEach { result ->
                    result.exception?.let { throw AssertionError("Preview floating call hooks failed", it) }
                }
                assertTrue(results.any { it.patch == selection })
                assertTrue(results.any { it.patch == readback })
            }
        } finally {
            check(scratch.deleteRecursively())
        }
    }

    @Test fun notificationHooksSkipStaleAccountOnPinnedStable() = verifyNotificationAccountGate(preview = false)

    @Test fun passcodeRelockUsesNativeGateOnPinnedPreview() = verifyPasscodeRelock(preview = true)

    @Test fun passcodeRelockUsesNativeGateOnPinnedStable() = verifyPasscodeRelock(preview = false)

    private fun verifyPasscodeRelock(preview: Boolean) {
        val variable = if (preview) "KZX_ZALO_PREVIEW_STOCK_APK" else "KZX_ZALO_STOCK_APK"
        val path = System.getenv(variable)
        assumeTrue(!path.isNullOrBlank(), "Set $variable to pinned stock base APK")
        val apk = File(checkNotNull(path))
        verifyDigest(apk, preview)
        val selection = zaloPasscodeRelockGracePatch
        val readback = patch(name = "Zalo passcode relock readback") {
            dependsOn(selection)
            execute {
                val attach = mainApplicationAttachBaseContext()
                val start = checkNotNull(attach.implementation).instructions.toList()
                val install = start.indexOfFirst {
                    (it as? ReferenceInstruction)?.reference?.toString() ==
                        "$PASSCODE_TIMEOUT->install(Landroid/content/Context;)V"
                }
                assertTrue(install > attachBaseContextSuperIndex(attach))
                assertEquals(Opcode.RETURN_VOID, start[install + 1].opcode)
                val bridge = mutableClassDefBy(PASSCODE_BRIDGE)
                fun invokes(name: String) = bridge.methods.single { it.name == name }.implementation!!
                    .instructions.filter { it.opcode == Opcode.INVOKE_STATIC }.map {
                        (it as ReferenceInstruction).reference.toString()
                    }
                assertEquals(listOf(if (preview) "Lexw;->Q()Z" else "Ly1i;->j0()Z"), invokes("enabled"))
                assertEquals(listOf(if (preview) "Lo2c;->r(Z)Z" else "Lu52;->z(Z)Z"), invokes("skipLock"))
                assertEquals(
                    if (preview) listOf("Lqt7;->C7(Z)V", "Lc8k;->k0(JZLjava/lang/String;)V")
                    else listOf("Lx8s;->Q7(Z)V", "Lavj;->W0(JZLjava/lang/String;)V"),
                    invokes("lockNow"),
                )
                listOf("values" to "Khi đóng ứng dụng hoặc tắt màn hình",
                    "values-en" to "When app closes or screen turns off").forEach { (qualifier, lastLabel) ->
                    document("res/$qualifier/arrays.xml").use { doc ->
                        fun items(tag: String, name: String): List<String> {
                            val rows = doc.documentElement.named(tag, name).getElementsByTagName("item")
                            return (0 until rows.length).map { rows.item(it).textContent.trim() }
                        }
                        val values = items("integer-array", "array_active_time_passcode_as_second")
                        val labels = items("string-array", "array_active_time_passcode")
                        assertEquals(listOf("0", "5000", "10000", "15000", "30000", "300000", "600000",
                            "1800000", Int.MAX_VALUE.toString()), values)
                        assertEquals(values.size, labels.size)
                        assertEquals(lastLabel, labels.last())
                    }
                }
            }
        }
        val scratch = Files.createTempDirectory("zalo-passcode-relock-").toFile()
        try {
            Patcher(PatcherConfig(apk, scratch)).use { patcher ->
                patcher += setOf(readback)
                val results = runBlocking { patcher().toList() }
                results.forEach { result ->
                    result.exception?.let { throw AssertionError("Passcode relock application failed", it) }
                }
                assertTrue(results.any { it.patch == selection })
                assertTrue(results.any { it.patch == readback })
            }
        } finally {
            check(scratch.deleteRecursively())
        }
    }

    @Test fun mentionAllUsesSharedRowsOnPinnedPreview() = verifyMentionAllHooks(preview = true)

    @Test fun mentionAllUsesSharedRowsOnPinnedStable() = verifyMentionAllHooks(preview = false)

    private fun verifyMentionAllHooks(preview: Boolean) {
        val variable = if (preview) "KZX_ZALO_PREVIEW_STOCK_APK" else "KZX_ZALO_STOCK_APK"
        val path = System.getenv(variable)
        assumeTrue(!path.isNullOrBlank(), "Set $variable to pinned stock base APK")
        val apk = File(checkNotNull(path))
        verifyDigest(apk, preview)
        val selection = zaloSmartNotifRulesAtAllMutePatch
        val readback = patch(name = "Zalo mention-all hooks readback") {
            dependsOn(selection)
            execute {
                val install = mutableClassDefBy(CHAT_INFO_ROWS).methods.single { it.name == "installFeatures" }
                assertEquals(1, checkNotNull(install.implementation).instructions.count {
                    (it as? ReferenceInstruction)?.reference?.toString() ==
                        "$MUTE_MENTION_ALL->registerChatInfoRows()V"
                })
                val owner = if (preview) "Lih4;" else "Le94;"
                val entry = mutableClassDefBy(owner).methods.single {
                    it.returnType == "V" && it.parameterTypes.size == (if (preview) 5 else 4) &&
                        it.parameterTypes.firstOrNull() == "Lcom/zing/zalo/control/ContactProfile;"
                }
                val code = checkNotNull(entry.implementation).instructions.toList()
                val decision = code.indices.single {
                    (code[it] as? ReferenceInstruction)?.reference?.toString() ==
                        "$MUTE_MENTION_ALL->shouldBlock(Ljava/lang/String;)Z"
                }
                assertEquals(Opcode.MOVE_RESULT, code[decision + 1].opcode)
                assertEquals(Opcode.IF_EQZ, code[decision + 2].opcode)
                val skip = if (preview) {
                    assertEquals(Opcode.IF_EQZ, code[decision + 3].opcode)
                    assertEquals("Lyfi;->c()V",
                        (code[decision + 4] as ReferenceInstruction).reference.toString())
                    decision + 5
                } else decision + 3
                assertEquals(Opcode.GOTO_16, code[skip].opcode)
            }
        }
        val scratch = Files.createTempDirectory("zalo-mention-all-hooks-").toFile()
        try {
            Patcher(PatcherConfig(apk, scratch)).use { patcher ->
                patcher += setOf(readback)
                val results = runBlocking { patcher().toList() }
                results.forEach { result ->
                    result.exception?.let { throw AssertionError("Mention-all hook application failed", it) }
                }
                assertTrue(results.any { it.patch == selection })
                assertTrue(results.any { it.patch == readback })
            }
        } finally {
            check(scratch.deleteRecursively())
        }
    }

    private fun verifyNotificationAccountGate(preview: Boolean) {
        val variable = if (preview) "KZX_ZALO_PREVIEW_STOCK_APK" else "KZX_ZALO_STOCK_APK"
        val path = System.getenv(variable)
        assumeTrue(!path.isNullOrBlank(), "Set $variable to pinned stock base APK")
        val apk = File(checkNotNull(path))
        verifyDigest(apk, preview)
        val selection = zaloNotifCooldownHistoryPatch
        val readback = patch(name = "Zalo accepted notification hooks readback") {
            dependsOn(selection)
            execute {
                val owner = if (preview) "Lciv;" else "Lpzu;"
                val post = mutableClassDefBy(owner).methods.single {
                    it.name == "f" && it.parameterTypes.size == 3 && it.parameterTypes[1] == "Landroid/app/Notification;"
                }
                val implementation = checkNotNull(post.implementation)
                val code = implementation.instructions.toList()
                val history = "$NOTIFICATION_HISTORY->record(ILandroid/app/Notification;)V"
                val cooldown = "$NOTIFICATION_COOLDOWN->apply(ILandroid/app/Notification;)V"
                val positions = listOf(history, cooldown).map { ref ->
                    val index = code.indices.single {
                        (code[it] as? ReferenceInstruction)?.reference?.toString() == ref
                    }
                    val call = code[index] as RegisterRangeInstruction
                    assertEquals(2, call.registerCount)
                    assertEquals(implementation.registerCount - 3, call.startRegister)
                    index
                }.sorted()
                val entry = positions.first()
                assertEquals(entry + 1, positions.last())
                assertEquals(Opcode.RETURN_VOID, code[entry - 2].opcode)
                val addresses = IntArray(code.size)
                for (index in 1 until code.size) addresses[index] = addresses[index - 1] + code[index - 1].codeUnits
                assertTrue((0 until entry).any {
                    code[it].opcode == Opcode.IF_NEZ &&
                        addresses[it] + (code[it] as OffsetInstruction).codeOffset == addresses[entry]
                })

                insertAcceptedNotificationRules(post)
                val withRules = implementation.instructions.toList()
                fun refAt(index: Int) = (withRules[index] as? ReferenceInstruction)?.reference?.toString()
                assertEquals("$NOTIFICATION_RULES->shouldBlockNotification(ILandroid/app/Notification;)Z", refAt(entry))
                assertEquals(Opcode.MOVE_RESULT, withRules[entry + 1].opcode)
                assertEquals(Opcode.IF_EQZ, withRules[entry + 2].opcode)
                assertEquals(Opcode.RETURN_VOID, withRules[entry + 3].opcode)
                assertEquals(listOf(history, cooldown).toSet(), setOf(refAt(entry + 4), refAt(entry + 5)))
                assertEquals("Landroid/os/SystemClock;->elapsedRealtime()J", refAt(entry + 6))
                assertEquals(Opcode.MOVE_RESULT_WIDE, withRules[entry + 7].opcode)
                val ruleAddresses = IntArray(withRules.size)
                for (index in 1 until withRules.size) {
                    ruleAddresses[index] = ruleAddresses[index - 1] + withRules[index - 1].codeUnits
                }
                assertTrue((0 until entry).any {
                    withRules[it].opcode == Opcode.IF_NEZ &&
                        ruleAddresses[it] + (withRules[it] as OffsetInstruction).codeOffset == ruleAddresses[entry]
                })
                assertEquals(ruleAddresses[entry + 4], ruleAddresses[entry + 2] +
                    (withRules[entry + 2] as OffsetInstruction).codeOffset)
            }
        }
        val scratch = Files.createTempDirectory("zalo-notification-account-test-").toFile()
        try {
            Patcher(PatcherConfig(apk, scratch)).use { patcher ->
                patcher += setOf(selection, readback)
                val results = runBlocking { patcher().toList() }
                results.forEach { result ->
                    result.exception?.let { throw AssertionError("Notification hook application failed", it) }
                }
                assertTrue(results.any { it.patch == selection })
                assertTrue(results.any { it.patch == readback })
            }
        } finally {
            check(scratch.deleteRecursively())
        }
    }

    @Test fun appliesBothMainNavigationFeaturesToPinnedPreview() {
        val path = System.getenv("KZX_ZALO_PREVIEW_STOCK_APK")
        assumeTrue(!path.isNullOrBlank(), "Set KZX_ZALO_PREVIEW_STOCK_APK to pinned stock 261202903 base")
        val apk = File(checkNotNull(path))
        verifyDigest(apk, preview = true)
        val selection = zaloNavTabsMinimalTopBarPatch
        val readback = patch(name = "Zalo main navigation hook readback") {
            dependsOn(selection)
            execute {
                fun baked(owner: String, name: String): String {
                    val method = mutableClassDefBy(owner).methods.single { it.name == name }
                    return method.implementation!!.instructions.mapNotNull {
                        (it as? ReferenceInstruction)?.reference as? StringReference
                    }.single().string
                }
                fun calls(owner: String, method: String): List<String> =
                    mutableClassDefBy(owner).methods.single { it.name == method }
                        .implementation!!.instructions.mapNotNull {
                            (it as? ReferenceInstruction)?.reference?.toString()
                        }

                assertEquals("svf", baked(NAVIGATION_TABS, "bakedConfigurationOwner"))
                assertEquals("h", baked(NAVIGATION_TABS, "bakedConfigurationProvider"))
                assertEquals("p", baked(NAVIGATION_TABS, "bakedConfigurationRebuild"))
                val builder = calls("Lsvf;", "p")
                val apply = builder.indexOf("$NAVIGATION_TABS->applyTabConfig(Ljava/util/List;)V")
                assertTrue(apply >= 0)
                assertEquals("Ljava/util/ArrayList;->size()I", builder[apply + 1])
                assertEquals("o2", baked(ZAXOR_EXTRAS, "bakedTopBarQrFields"))
                assertEquals(setOf("n2", "r2", "l2"),
                    baked(ZAXOR_EXTRAS, "bakedTopBarPlusFields").split(',').toSet())
                val mainTab = "Lcom/zing/zalo/ui/maintab/MainTabView;"
                assertTrue("$NAVIGATION_TABS->startTabIndex()I" in calls(mainTab, "E5"))
                for (method in listOf("o5", "L6")) {
                    assertTrue("$ZAXOR_EXTRAS->applyMinimalTopBarPending()V" in calls(mainTab, method))
                }
            }
        }
        val scratch = Files.createTempDirectory("zalo-main-navigation-test-").toFile()
        try {
            Patcher(PatcherConfig(apk, scratch)).use { patcher ->
                patcher += setOf(selection, readback)
                val results = runBlocking { patcher().toList() }
                results.forEach { result ->
                    result.exception?.let { throw AssertionError("Main navigation application failed", it) }
                }
                assertTrue(results.any { it.patch == selection })
                assertTrue(results.any { it.patch == readback })
            }
        } finally {
            check(scratch.deleteRecursively())
        }
    }

    @Test fun glassViewHooksKeepEveryOriginalReturnRegisterOnPinnedPreview() {
        val path = System.getenv("KZX_ZALO_PREVIEW_STOCK_APK")
        assumeTrue(!path.isNullOrBlank(), "Set KZX_ZALO_PREVIEW_STOCK_APK to pinned stock 261202903 base")
        val apk = File(checkNotNull(path))
        verifyDigest(apk, preview = true)
        val expected = mapOf(
            "Lcom/zing/zalo/ui/chat/ChatView;" to ("attachChat" to listOf(0)),
            "Lcom/zing/zalo/ui/searchglobal/SearchGlobalView;" to ("attachSearch" to listOf(4)),
            "Lcom/zing/zalo/globalsearch/view/GlobalSearchViewV3;" to ("attachSearch" to listOf(10, 9, 9)),
        )
        val fixture = patch(name = "Zalo glass view return fixture") {
            extendWith(ZALO_EXTENSION_FILE)
            execute {
                val methods = insertChatGlassViewReturnHooks()
                assertEquals(expected.keys, methods.map { it.definingClass }.toSet())
                for (method in methods) {
                    val (callback, stockRegisters) = expected.getValue(method.definingClass)
                    val reference = "$CHAT_SCREEN_GLASS->$callback(Landroid/view/View;)V"
                    val code = checkNotNull(method.implementation).instructions.toList()
                    assertEquals(stockRegisters.size, code.count {
                        (it as? ReferenceInstruction)?.reference?.toString() == reference
                    })
                    val returns = code.indices.filter { code[it].opcode == Opcode.RETURN_OBJECT }
                    assertEquals(stockRegisters, returns.map { (code[it] as OneRegisterInstruction).registerA })
                    for (index in returns) {
                        val invocation = code[index - 1]
                        assertEquals(Opcode.INVOKE_STATIC_RANGE, invocation.opcode)
                        assertEquals(reference, (invocation as ReferenceInstruction).reference.toString())
                        val range = invocation as RegisterRangeInstruction
                        assertEquals(1, range.registerCount)
                        assertEquals((code[index] as OneRegisterInstruction).registerA, range.startRegister)
                    }
                }
            }
        }
        val scratch = Files.createTempDirectory("zalo-glass-return-test-").toFile()
        try {
            Patcher(PatcherConfig(apk, scratch)).use { patcher ->
                patcher += setOf(fixture)
                val result = runBlocking { patcher().toList() }.single { it.patch == fixture }
                result.exception?.let { throw AssertionError("Glass view return fixture failed", it) }
            }
        } finally {
            check(scratch.deleteRecursively())
        }
    }

    @Test fun appliesBothGlassSelectionsWithoutDuplicateHooksOnPinnedPreview() {
        val path = System.getenv("KZX_ZALO_PREVIEW_STOCK_APK")
        assumeTrue(!path.isNullOrBlank(), "Set KZX_ZALO_PREVIEW_STOCK_APK to pinned stock 261202903 base")
        val apk = File(checkNotNull(path))
        verifyDigest(apk, preview = true)
        val chrome = zaloPrismGlassAgslChromePatch
        val sculpted = glassRimPatch
        val readback = patch(name = "Zalo combined Glass hook readback") {
            dependsOn(chrome, sculpted)
            execute {
                fun instructions(owner: String, ref: String) =
                    mutableClassDefBy(owner).methods.mapNotNull { it.implementation }
                        .map { it.instructions.toList() }
                        .single { body -> body.any { (it as? ReferenceInstruction)?.reference?.toString() == ref } }

                val frame = "Lcom/zing/zalo/uicontrol/MainTabFrameLayout;"
                val mainTab = "Lcom/zing/zalo/ui/maintab/MainTabView;"
                val anchors = listOf(
                    frame to "$LIQUID_GLASS_NAV->pagerTop(Landroid/view/View;II)I",
                    frame to "$LIQUID_GLASS_NAV->pagerHeight(Landroid/view/View;I)I",
                    mainTab to "$LIQUID_GLASS_NAV->onInsets(Landroid/view/View;I)V",
                    mainTab to "$LIQUID_GLASS_NAV->wrap(Landroid/view/View;)V",
                    ZALO_CONVERSATION_MENU_VIEW to "$CONVERSATION_GLASS->attach(Landroid/view/View;)V",
                    "Lcom/zing/zalo/ui/chat/ChatView;" to "$CHAT_SCREEN_GLASS->attachChat(Landroid/view/View;)V",
                )
                for ((owner, ref) in anchors) {
                    val body = instructions(owner, ref)
                    val index = body.indices.single {
                        (body[it] as? ReferenceInstruction)?.reference?.toString() == ref
                    }
                    if (ref.endsWith("I)I")) {
                        assertEquals(Opcode.MOVE_RESULT, body[index + 1].opcode)
                    } else if (ref.contains("->onInsets(")) {
                        assertEquals(Opcode.RETURN_VOID, body[index + 1].opcode)
                    } else {
                        val call = body[index] as RegisterRangeInstruction
                        val exit = body[index + 1] as OneRegisterInstruction
                        assertEquals(Opcode.RETURN_OBJECT, exit.opcode)
                        assertEquals(1, call.registerCount)
                        assertEquals(exit.registerA, call.startRegister)
                    }
                }
            }
        }
        val scratch = Files.createTempDirectory("zalo-glass-suite-test-").toFile()
        try {
            Patcher(PatcherConfig(apk, scratch)).use { patcher ->
                patcher += setOf(chrome, sculpted, readback)
                val results = runBlocking { patcher().toList() }
                results.forEach { result ->
                    result.exception?.let { throw AssertionError("Combined glass application failed", it) }
                }
                assertTrue(results.any { it.patch == readback })
            }
        } finally {
            check(scratch.deleteRecursively())
        }
    }

    @Test fun scopesPhotosPickerRedirectToTwoMethodsOnPinnedPreview() {
        val path = System.getenv("KZX_ZALO_PREVIEW_STOCK_APK")
        assumeTrue(!path.isNullOrBlank(), "Set KZX_ZALO_PREVIEW_STOCK_APK to pinned stock 261202903 base")
        val apk = File(checkNotNull(path))
        verifyDigest(apk, preview = true)
        val target = "sample.photos"
        val fixture = patch(name = "Zalo Photos picker preview fixture") {
            extendWith(ZALO_EXTENSION_FILE)
            execute {
                val (launch, menu) = installPhotosPickerRedirect(target)
                fun refs(method: app.morphe.patcher.util.proxy.mutableTypes.MutableMethod) =
                    method.implementation!!.instructions.mapNotNull { (it as? ReferenceInstruction)?.reference?.toString() }
                assertEquals(1, refs(launch).count { it == "$PHOTOS_PICKER_REDIRECT->tryOpen(Landroid/app/Activity;I)Z" })
                assertEquals(1, refs(launch).count {
                    it == "Landroid/app/Activity;->startActivityForResult(Landroid/content/Intent;I)V"
                })
                assertEquals(1, refs(menu).count {
                    it == "$PHOTOS_PICKER_REDIRECT->menuPackage(Landroid/content/pm/PackageManager;Ljava/lang/String;)Ljava/lang/String;"
                })
                document("AndroidManifest.xml").use { doc ->
                    val entries = doc.getElementsByTagName("package")
                    assertEquals(1, (0 until entries.length).count {
                        (entries.item(it) as Element).getAttribute("android:name") == target
                    })
                }
            }
        }
        val scratch = Files.createTempDirectory("zalo-photos-picker-preview-").toFile()
        try {
            Patcher(PatcherConfig(apk, scratch)).use { patcher ->
                patcher += setOf(fixture)
                val result = runBlocking { patcher().toList() }.single { it.patch == fixture }
                result.exception?.let { throw AssertionError("Photos picker preview fixture failed", it) }
            }
        } finally {
            check(scratch.deleteRecursively())
        }
    }

    @Test fun findsEveryPhishingEntryPointOnPinnedPreview() {
        val path = System.getenv("KZX_ZALO_PREVIEW_STOCK_APK")
        assumeTrue(!path.isNullOrBlank(), "Set KZX_ZALO_PREVIEW_STOCK_APK to pinned stock 261202903 base")
        val apk = File(checkNotNull(path))
        verifyDigest(apk, preview = true)
        val fixture = patch(name = "Zalo read-only phishing entry-point fixture") {
            execute {
                val (jump, board, feed) = resolvePhishingLinkEntryPoints()
                // Register pairs corresponding to host+URL, Context+URL, and URL+Context.
                assertEquals(listOf(6, 3, 2), listOf(jump, board, feed).map { it.parameterTypes.size })
                assertEquals(listOf(12, 10, 14), listOf(jump, board, feed).map {
                    checkNotNull(it.implementation).registerCount
                })
                assertEquals(listOf(Opcode.INVOKE_VIRTUAL, Opcode.INVOKE_STATIC, Opcode.IF_EQZ),
                    listOf(jump, board, feed).map { checkNotNull(it.implementation).instructions.first().opcode })
            }
        }
        val scratch = Files.createTempDirectory("zalo-phishing-entry-test-").toFile()
        try {
            Patcher(PatcherConfig(apk, scratch)).use { patcher ->
                patcher += setOf(fixture)
                val result = runBlocking { patcher().toList() }.single { it.patch == fixture }
                result.exception?.let { throw AssertionError("Phishing entry-point fixture failed", it) }
            }
        } finally {
            check(scratch.deleteRecursively())
        }
    }

    @Test fun appliesBothNightDisplayHooksToPinnedPreview() {
        val path = System.getenv("KZX_ZALO_PREVIEW_STOCK_APK")
        assumeTrue(!path.isNullOrBlank(), "Set KZX_ZALO_PREVIEW_STOCK_APK to pinned stock 261202903 base")
        val apk = File(checkNotNull(path))
        verifyDigest(apk, preview = true)
        val selection = zaloOledNightDimmer120HzPatch
        val readback = patch(name = "Zalo night display hook test readback") {
            dependsOn(selection)
            execute {
                val attach = mainApplicationAttachBaseContext()
                val superIndex = attachBaseContextSuperIndex(attach)
                val startup = attach.implementation!!.instructions.map {
                    (it as? ReferenceInstruction)?.reference?.toString()
                }
                for (owner in listOf(OLED_NIGHT_DIMMER, HIGH_REFRESH_RATE)) {
                    val call = "$owner->install(Landroid/content/Context;)V"
                    assertTrue(startup.indices.single { startup[it] == call } > superIndex)
                }

                val settings = ZaloSettingsFingerprint.method.implementation!!.instructions.mapNotNull {
                    (it as? ReferenceInstruction)?.reference?.toString()
                }
                for (name in listOf("attachOledNightDimmer", "attachForceHighRefreshRate")) {
                    val call = "$ZAXOR_SETTINGS->$name(Landroid/view/View;Landroid/view/View;)V"
                    assertEquals(1, settings.count { it == call })
                }
            }
        }
        val scratch = Files.createTempDirectory("zalo-night-display-test-").toFile()
        try {
            Patcher(PatcherConfig(apk, scratch)).use { patcher ->
                patcher += setOf(selection, readback)
                val results = runBlocking { patcher().toList() }
                results.forEach { result ->
                    result.exception?.let { throw AssertionError("Night display application failed", it) }
                }
                assertTrue(results.any { it.patch == selection })
                assertTrue(results.any { it.patch == readback })
            }
        } finally {
            check(scratch.deleteRecursively())
        }
    }

    @Test fun readsBackConversationTintHooksOnPinnedPreview() {
        val path = System.getenv("KZX_ZALO_PREVIEW_STOCK_APK")
        assumeTrue(!path.isNullOrBlank(), "Set KZX_ZALO_PREVIEW_STOCK_APK to pinned stock 261202903 base")
        val apk = File(checkNotNull(path))
        verifyDigest(apk, preview = true)
        val readback = patch(name = "Zalo conversation tint test readback") {
            dependsOn(labColors)
            execute {
                val row = "Lcom/zing/zalo/ui/chat/chatrow/ChatRow"
                val draws = listOf(
                    Triple("${row}HasCaption;", "$CHAT_TEXT_COLOR->drawLayout(Landroid/view/View;Landroid/text/Layout;Landroid/graphics/Canvas;)V", listOf(12, 3, 13)),
                    Triple("$row;", "$CHAT_TEXT_COLOR->drawBubble(Landroid/view/View;Landroid/graphics/drawable/Drawable;Landroid/graphics/Canvas;)V", listOf(6, 0, 7)),
                )
                for ((owner, target, registers) in draws) {
                    val call = mutableClassDefBy(owner).methods.flatMap { method ->
                        method.implementation?.instructions?.filter { instruction ->
                            (instruction as? ReferenceInstruction)?.reference?.toString() == target
                        }.orEmpty()
                    }.single() as FiveRegisterInstruction
                    assertEquals(Opcode.INVOKE_STATIC, call.opcode)
                    assertEquals(3, call.registerCount)
                    assertEquals(registers, listOf(call.registerC, call.registerD, call.registerE))
                }
                val text = mutableClassDefBy("${row}Text;")
                for (getter in listOf("getBubbleMaxWidth", "getBubbleMarginTop", "getBubbleMarginBottom")) {
                    val method = text.methods.single { it.name == getter && it.parameterTypes.isEmpty() }
                    val code = checkNotNull(method.implementation).instructions.toList()
                    assertEquals(Opcode.INVOKE_SUPER, code.first().opcode)
                    assertEquals("$row;->$getter()I", (code.first() as ReferenceInstruction).reference.toString())
                    assertEquals(Opcode.RETURN, code.last().opcode)
                }
                val tint = mutableClassDefBy(CHAT_TEXT_COLOR)
                val expectedFields = mapOf(
                    "bakedMsgField" to "i", "bakedSenderField" to "c",
                    "bakedCurrentUidField" to "i", "bakedDimmedField" to "v7",
                    "bakedBubbleClass" to "lm2", "bakedBubbleFillField" to "n",
                    "bakedBubbleTopFillField" to "o",
                )
                for ((name, expected) in expectedFields) {
                    val stub = tint.methods.single { it.name == name && it.parameterTypes.isEmpty() }
                    val strings = checkNotNull(stub.implementation).instructions.mapNotNull {
                        (it as? ReferenceInstruction)?.reference as? StringReference
                    }
                    assertEquals(expected, strings.single().string)
                }
            }
        }
        val scratch = Files.createTempDirectory("zalo-conversation-tint-test-").toFile()
        try {
            Patcher(PatcherConfig(apk, scratch)).use { patcher ->
                patcher += setOf(labColors, readback)
                val results = runBlocking { patcher().toList() }
                results.forEach { result ->
                    result.exception?.let { throw AssertionError("Conversation tint application failed", it) }
                }
                assertEquals(setOf(labColors, readback), results.map { it.patch }.toSet())
            }
        } finally {
            check(scratch.deleteRecursively())
        }
    }

    @Test fun readsBackVideoSpeakerHooksOnPinnedPreview() {
        val path = System.getenv("KZX_ZALO_PREVIEW_STOCK_APK")
        assumeTrue(!path.isNullOrBlank(), "Set KZX_ZALO_PREVIEW_STOCK_APK to pinned stock 261202903 base")
        val apk = File(checkNotNull(path))
        verifyDigest(apk, preview = true)
        val selection = fixVideoCallVolumePatch
        val readback = patch(name = "Zalo video speaker hook test readback") {
            dependsOn(selection)
            execute {
                val hooks = listOf(
                    ZaloVoipAndMessageAnchor.EstablishCallFingerprint.method to "onCallEstablished",
                    SwitchToVideoAudioFingerprint.method to "onSwitchedToVideo",
                    ZaloVoipAndMessageAnchor.CallServiceDestroyFingerprint.method to "onCallEnded",
                )
                for ((target, hook) in hooks) {
                    val code = target.implementation!!.instructions.toList()
                    val index = code.indices.single {
                        (code[it] as? ReferenceInstruction)?.reference?.toString() ==
                            "$VIDEO_CALL_AUDIO_FIX->$hook()V"
                    }
                    assertEquals(Opcode.INVOKE_STATIC, code[index].opcode)
                    if (hook == "onCallEstablished") {
                        val oldCall = code[index - 1] as ReferenceInstruction
                        assertTrue(oldCall.reference.toString().contains("->zrtc_peer_set_call_state("))
                    } else {
                        assertEquals(0, index)
                    }
                }
            }
        }
        val scratch = Files.createTempDirectory("zalo-video-speaker-test-").toFile()
        try {
            Patcher(PatcherConfig(apk, scratch)).use { patcher ->
                patcher += setOf(selection, readback)
                val results = runBlocking { patcher().toList() }
                results.forEach { result ->
                    result.exception?.let { throw AssertionError("Video speaker application failed", it) }
                }
                assertEquals(setOf(selection, readback), results.map { it.patch }.toSet())
            }
        } finally {
            check(scratch.deleteRecursively())
        }
    }

    @Test fun readsBackFastPushHooksAndPrivateServiceOnPinnedPreview() {
        val path = System.getenv("KZX_ZALO_PREVIEW_STOCK_APK")
        assumeTrue(!path.isNullOrBlank(), "Set KZX_ZALO_PREVIEW_STOCK_APK to pinned stock 261202903 base")
        val apk = File(checkNotNull(path))
        verifyDigest(apk, preview = true)
        val selection = zaloFastPushAcceleratorPatch
        val readback = patch(name = "Zalo fast push test readback") {
            dependsOn(selection)
            execute {
                val attach = mainApplicationAttachBaseContext()
                val fcm = FastNotifFcmMessageFingerprint.method
                val reconnect = FastNotifSocketReconnectFingerprint.method
                val checkReconnect = FastNotifSocketCheckReconnectFingerprint.method
                val cases = listOf(
                    attach to "install(Landroid/content/Context;)V",
                    fcm to "onFcmMessageReceived(Landroid/content/Context;)V",
                    reconnect to "clampReconnectDelayMs(Landroid/content/Context;I)I",
                )
                for ((method, target) in cases) {
                    val code = method.implementation!!.instructions.toList()
                    val index = code.indices.single {
                        (code[it] as? ReferenceInstruction)?.reference?.toString() ==
                            "$FAST_NOTIFICATIONS->$target"
                    }
                    if (method == attach) {
                        assertTrue(index > attachBaseContextSuperIndex(attach))
                    } else {
                        assertEquals(0, index)
                        assertEquals(Opcode.INVOKE_STATIC_RANGE, code[index].opcode)
                    }
                    if (method == reconnect) {
                        assertEquals(Opcode.MOVE_RESULT, code[index + 1].opcode)
                        assertEquals(method.implementation!!.registerCount - 1,
                            (code[index + 1] as OneRegisterInstruction).registerA)
                    }
                }
                val socket = FastNotifSocketReconnectFingerprint.classDef
                val expected = mapOf(
                    "bakedSocketClass" to socket.type.removePrefix("L").removeSuffix(";").replace('/', '.'),
                    "bakedSocketInstanceField" to socket.staticFields.single { it.type == socket.type }.name,
                    "bakedSocketReconnectMethod" to checkReconnect.name,
                )
                val extension = mutableClassDefBy(FAST_NOTIFICATIONS)
                for ((name, value) in expected) {
                    val body = extension.methods.single { it.name == name }.implementation!!.instructions
                    assertEquals(value, body.mapNotNull {
                        (it as? ReferenceInstruction)?.reference as? StringReference
                    }.single().string)
                }
                document("AndroidManifest.xml").use { manifest ->
                    val services = manifest.getElementsByTagName("service")
                    val service = (0 until services.length).map { services.item(it) as Element }
                        .single { it.attr("name") == FAST_PUSH_KEEP_ALIVE_SERVICE_CLASS }
                    assertEquals("false", service.attr("exported"))
                    assertEquals("specialUse", service.attr("foregroundServiceType"))
                }
            }
        }
        val scratch = Files.createTempDirectory("zalo-fast-push-test-").toFile()
        try {
            Patcher(PatcherConfig(apk, scratch)).use { patcher ->
                patcher += setOf(selection, readback)
                val results = runBlocking { patcher().toList() }
                results.forEach { result ->
                    result.exception?.let { throw AssertionError("Fast push application failed", it) }
                }
                assertTrue(results.any { it.patch == selection })
                assertTrue(results.any { it.patch == readback })
            }
        } finally {
            check(scratch.deleteRecursively())
        }
    }

    @Test fun readsBackRingtoneBindingsOnPinnedPreview() {
        val path = System.getenv("KZX_ZALO_PREVIEW_STOCK_APK")
        assumeTrue(!path.isNullOrBlank(), "Set KZX_ZALO_PREVIEW_STOCK_APK to pinned stock 261202903 base")
        val apk = File(checkNotNull(path))
        verifyDigest(apk, preview = true)
        val selection = zaloCustomPerContactRingtonesPatch
        val readback = patch(name = "Zalo ringtone menu bindings readback") {
            dependsOn(selection)
            execute {
                fun baked(owner: String, name: String): String =
                    mutableClassDefBy(owner).methods.single { it.name == name }
                        .implementation!!.instructions.mapNotNull {
                            (it as? ReferenceInstruction)?.reference as? StringReference
                        }.single().string.also { assertTrue(it.isNotEmpty()) }
                val model = baked(PER_CONTACT_SOUNDS, "bakedMyuClassName")
                val cid = baked(PER_CONTACT_SOUNDS, "bakedCidGetter")
                val type = baked(PER_CONTACT_SOUNDS, "bakedTypeGetter")
                assertTrue(model.isNotEmpty() && cid != type)
                val menu = ZaloConversationMenuAnchor.resolveMenuCreateMethod()
                val body = menu.implementation!!
                val calls = body.instructions.mapNotNull {
                    (it as? ReferenceInstruction)?.reference?.toString()
                }
                assertEquals(1, calls.count {
                    it == "$CONVERSATION_MENU_REGISTRY->appendAll(Ljava/util/List;Ljava/lang/Object;Ljava/lang/Object;)V"
                })
                val slide = body.instructions.single {
                    (it as? ReferenceInstruction)?.reference?.toString() ==
                        "$CONVERSATION_MENU_REGISTRY->shouldEnableSlideToSelect(ZLjava/lang/Object;)Z"
                } as FiveRegisterInstruction
                assertEquals(2, slide.registerCount)
                assertEquals(body.registerCount - 2, slide.registerD) // p0: the originating menu
                val menuClass = ZaloConversationMenuAnchor.MenuCreateFingerprint.originalClassDef
                val stockInboxMenu = mutableClassDefBy("Lcom/zing/zalo/ui/maintab/msg/TabMsgContextMenuView;")
                    .methods.single {
                        it.name == "a7" && it.parameterTypes.size == 1 && it.returnType == "Ljava/util/List;"
                    }
                assertTrue(stockInboxMenu.implementation!!.instructions.any {
                    (it as? ReferenceInstruction)?.reference?.toString() ==
                        "Lcom/zing/zalo/ui/maintab/msg/TabMsgContextMenuView;->k2:Lmpq;"
                })
                val stockMulti = mutableClassDefBy("Lutq;").methods.single {
                    it.name == "a" && it.parameterTypes.isEmpty() && it.returnType == "Ljava/lang/Object;"
                }
                assertTrue(stockMulti.implementation!!.instructions.any {
                    (it as? ReferenceInstruction)?.reference?.toString() == "Luhl;->multiple_select:I"
                })
                val rowField = baked(CONVERSATION_MENU_REGISTRY, "bakedRowField")
                assertEquals(menu.parameterTypes.single().toString(), menuClass.fields.single { it.name == rowField }.type)
                val itemField = baked(CONVERSATION_MENU_REGISTRY, "bakedClickedField")
                val itemClass = baked(CONVERSATION_MENU_REGISTRY, "bakedItemClass")
                assertEquals("L${itemClass.replace('.', '/')};", menuClass.fields.single { it.name == itemField }.type)
                assertTrue(baked(CONVERSATION_MENU_REGISTRY, "bakedRowIdMethod").isNotEmpty())
            }
        }
        val scratch = Files.createTempDirectory("zalo-ringtone-test-").toFile()
        try {
            Patcher(PatcherConfig(apk, scratch)).use { patcher ->
                patcher += setOf(selection, readback)
                val results = runBlocking { patcher().toList() }
                results.forEach { result ->
                    result.exception?.let { throw AssertionError("Ringtone application failed", it) }
                }
                assertTrue(results.any { it.patch == selection })
                assertTrue(results.any { it.patch == readback })
            }
        } finally {
            check(scratch.deleteRecursively())
        }
    }

    @Test fun readsBackLauncherIconAliasesOnPinnedPreview() {
        val path = System.getenv("KZX_ZALO_PREVIEW_STOCK_APK")
        assumeTrue(!path.isNullOrBlank(), "Set KZX_ZALO_PREVIEW_STOCK_APK to pinned stock 261202903 base")
        val apk = File(checkNotNull(path))
        verifyDigest(apk, preview = true)
        val selection = customAppIconPatch
        val readback = patch(name = "Zalo adaptive launcher icon readback") {
            dependsOn(selection)
            execute {
                document("AndroidManifest.xml").use { doc ->
                    val list = doc.getElementsByTagName("activity-alias")
                    val aliases = (0 until list.length).map { list.item(it) as Element }
                    fun isLauncher(alias: Element): Boolean {
                        val categories = alias.getElementsByTagName("category")
                        return (0 until categories.length).any {
                            (categories.item(it) as Element).attr("name") == "android.intent.category.LAUNCHER"
                        }
                    }
                    val stock = aliases.single { it.attr("name") == "com.zing.zalo.ui.SplashActivity" }
                    val presets = aliases.filter { it.attr("name").startsWith("com.zing.zalo.zaxor.icon.") }
                    assertEquals(14, presets.size)
                    assertTrue(!isLauncher(stock))
                    assertTrue(presets.all { isLauncher(it) && it.attr("targetActivity") == stock.attr("targetActivity") })
                    val enabled = presets.single { it.attr("enabled") == "true" }
                    assertTrue(enabled.attr("name").endsWith(".Original"))
                    assertEquals("@mipmap/ic_launcher", enabled.attr("icon"))
                    assertEquals(stock.attr("label"), enabled.attr("label"))
                }
            }
        }
        val scratch = Files.createTempDirectory("zalo-launcher-icons-test-").toFile()
        try {
            Patcher(PatcherConfig(apk, scratch)).use { patcher ->
                patcher += setOf(selection, readback)
                val results = runBlocking { patcher().toList() }
                results.forEach { result ->
                    result.exception?.let { throw AssertionError("Launcher icon application failed", it) }
                }
                assertTrue(results.any { it.patch == selection })
                assertTrue(results.any { it.patch == readback })
            }
        } finally {
            check(scratch.deleteRecursively())
        }
    }

    @Test fun readsBackInboxDeclutterHooksOnPinnedPreview() {
        val path = System.getenv("KZX_ZALO_PREVIEW_STOCK_APK")
        assumeTrue(!path.isNullOrBlank(), "Set KZX_ZALO_PREVIEW_STOCK_APK to pinned stock 261202903 base")
        val apk = File(checkNotNull(path))
        verifyDigest(apk, preview = true)
        val selection = zaloInboxBoxesOaDeclutterPatch
        val readback = patch(name = "Zalo inbox declutter hook readback") {
            dependsOn(selection)
            execute {
                val rows = mutableClassDefBy("Lcom/zing/zalo/ui/moduleview/message/NormalMsgModuleView;")
                fun references(method: com.android.tools.smali.dexlib2.iface.Method) =
                    method.implementation!!.instructions.mapNotNull {
                        (it as? ReferenceInstruction)?.reference?.toString()
                    }
                val privacy = "$CLEAN_CHAT_LIST->afterBindNormalRow(Landroid/view/View;Ljava/lang/Object;)V"
                val density = "$COMPACT_INBOX_LAYOUT->afterBindRow(Landroid/view/View;Ljava/lang/Object;)V"
                val wrapper = rows.methods.filter { it.implementation != null }.map { references(it) }
                    .single { privacy in it && density in it }
                assertEquals(1, wrapper.count { it == privacy })
                assertEquals(1, wrapper.count { it == density })
                assertTrue(wrapper.indexOf(privacy) < wrapper.indexOf(density))
                val producer = ZaloMessagesBoxAnchor.resolveBuilderMethod("Inbox fixture")
                val boxes = references(producer)
                for (name in listOf("isMediaBoxHidden", "isBusinessBoxHidden")) {
                    assertEquals(1, boxes.count { it == "$MESSAGES_TAB->$name(Landroid/content/Context;)Z" })
                }
                val refreshOwner = mutableClassDefBy(MESSAGES_TAB).methods.single { it.name == "bakedRefreshOwner" }
                val bound = refreshOwner.implementation!!.instructions.mapNotNull {
                    (it as? ReferenceInstruction)?.reference as? StringReference
                }.single().string
                assertEquals(producer.definingClass.removePrefix("L").removeSuffix(";").replace('/', '.'), bound)
            }
        }
        val scratch = Files.createTempDirectory("zalo-inbox-declutter-test-").toFile()
        try {
            Patcher(PatcherConfig(apk, scratch)).use { patcher ->
                patcher += setOf(selection, readback)
                val results = runBlocking { patcher().toList() }
                results.forEach { result ->
                    result.exception?.let { throw AssertionError("Inbox declutter application failed", it) }
                }
                assertTrue(results.any { it.patch == selection })
                assertTrue(results.any { it.patch == readback })
            }
        } finally {
            check(scratch.deleteRecursively())
        }
    }

    private fun verifyPreviewOled(includeBehavior: Boolean) {
        val path = System.getenv("KZX_ZALO_PREVIEW_STOCK_APK")
        assumeTrue(!path.isNullOrBlank(), "Set KZX_ZALO_PREVIEW_STOCK_APK to pinned stock 261202903 base")
        val apk = File(checkNotNull(path))
        verifyDigest(apk, preview = true)
        val selection = if (includeBehavior) amoledThemePatch else amoledThemeResourcePatch
        val readback = patch(name = "Zalo OLED test readback") {
            dependsOn(selection)
            execute {
                document("res/values/colors.xml").use { doc ->
                    assertEquals("#ff000000", doc.documentElement.named("color", "Dark_PrimaryBackgroundColor").textContent)
                    assertEquals("#ff1f1f1f", doc.documentElement.named("color", "Dark_ReceiverBubbleChatNormal").textContent)
                }
                document("res/values/styles.xml").use { doc ->
                    val dark = doc.documentElement.named("style", "BaseThemeDefault.Dark")
                    assertEquals("#ff000000", dark.named("item", "layer_background").textContent)
                    assertEquals("#ff121212", dark.named("item", "layer_container").textContent)
                    val zdesign = doc.documentElement.named("style", "ZdesignThemeDefault.Dark")
                    assertEquals("#ff000000", zdesign.named("item", "list_item_background_pinned").textContent)
                }
            }
        }
        val scratch = Files.createTempDirectory("zalo-oled-resource-test-").toFile()
        try {
            Patcher(PatcherConfig(apk, scratch)).use { patcher ->
                patcher += setOf(selection, readback)
                val results = runBlocking { patcher().toList() }
                assertTrue(results.any { it.patch == selection })
                assertTrue(results.any { it.patch == readback })
                results.forEach { result ->
                    result.exception?.let { throw AssertionError("OLED application failed", it) }
                }
            }
        } finally {
            check(scratch.deleteRecursively())
        }
    }

    companion object {
        @JvmStatic fun main(args: Array<String>) = verify(File(args.single()), preview = false)

        private fun verifyDigest(apk: File, preview: Boolean) {
            val digest = MessageDigest.getInstance("SHA-256")
            apk.inputStream().use { input ->
                val buffer = ByteArray(64 * 1024)
                while (true) {
                    val count = input.read(buffer)
                    if (count < 0) break
                    digest.update(buffer, 0, count)
                }
            }
            val expectedSha = if (preview) "2e4b831e4dd9f9e05864298e4c719998a1e4d4c40e0fa8e0e11dd98223223444"
                else "ed05c24edb0fc3ce3e752a9cf3ebe0bd6d89ab1bbbde47467f0b3857b5fa6b20"
            assertEquals(expectedSha, digest.digest().joinToString("") { "%02x".format(it) })
        }

        private fun verify(apk: File, preview: Boolean, rename: Boolean = true) {
            verifyDigest(apk, preview)
            val selected = setOf(accessibleShareActionsPatch, readableChatResumePatch,
                readablePhotoSelectionCountPatch, readableMentionJumpPatch, quietReactionPickerPatch,
                compactBirthdayCardsPatch).let { if (rename) it + changeAppNamePatch else it }
            val readback = patch(name = "Zalo resource execution test readback") {
                dependsOn(*selected.toTypedArray())
                finalize {
                    document("AndroidManifest.xml").use { doc ->
                        assertEquals("com.zing.zalo", doc.documentElement.getAttribute("package"))
                        val application = doc.getElementsByTagName("application").item(0) as Element
                        assertEquals(if (rename) "Zalo Aurora" else "@string/app_name", application.attr("label"))
                        val aliases = doc.getElementsByTagName("activity-alias")
                        val launchers = (0 until aliases.length).map { aliases.item(it) as Element }
                            .filter { alias ->
                                val categories = alias.getElementsByTagName("category")
                                (0 until categories.length).any {
                                    (categories.item(it) as Element).attr("name") == "android.intent.category.LAUNCHER"
                                }
                            }
                        assertTrue(launchers.isNotEmpty())
                        if (rename) {
                            launchers.forEach { assertEquals("Zalo Aurora", it.attr("label")) }
                        } else {
                            val stockLauncher = launchers.single {
                                it.attr("name") == "com.zing.zalo.ui.SplashActivity"
                            }
                            assertEquals("@string/app_name", stockLauncher.attr("label"))
                        }
                    }
                }
                execute {
                    document("res/layout/share_view.xml").use {
                        assertEquals("@string/str_send", it.documentElement.control("floating_btn_send").attr("contentDescription"))
                        assertEquals("@string/str_retry", it.documentElement.control("btn_retry").attr("contentDescription"))
                        assertEquals("gone", it.documentElement.control("btn_retry").attr("visibility"))
                        assertEquals("14sp", it.documentElement.control("btn_continue").attr("textSize"))
                    }
                    document("res/layout/chat_btn_jump_where_left.xml").use {
                        assertEquals("48dp", it.documentElement.attr("minHeight"))
                        assertEquals("@string/str_where_left_jump", it.documentElement.control("tv_content").attr("text"))
                    }
                    document("res/layout/media_picker_view.xml").use {
                        assertEquals("14sp", it.documentElement.control("selected_photo_count_text").attr("textSize"))
                        assertEquals("true", it.documentElement.control("send_layout").attr("clickable"))
                    }
                    for (direction in listOf("up", "down")) {
                        document("res/layout/chat_btn_jump_mention_$direction.xml").use {
                            assertEquals("48dp", it.documentElement.attr("minWidth"))
                            assertEquals("48dp", it.documentElement.attr("minHeight"))
                            assertEquals("14sp", it.documentElement.attr("textSize"))
                            assertEquals("@drawable/ic_chevron_double_${direction}_line_24", it.documentElement.attr("drawableStart"))
                        }
                    }
                }
            }
            val temporaryRoot = File(System.getProperty("java.io.tmpdir")).canonicalFile.toPath()
            val scratch = Files.createTempDirectory(temporaryRoot, "zalo-resource-execution-").toFile()
            try {
                Patcher(PatcherConfig(apk, scratch)).use { patcher ->
                    patcher += selected + readback
                    val results = runBlocking { patcher().toList() }
                    assertEquals(selected + readback, results.map { it.patch }.toSet())
                    assertTrue(results.size == selected.size + 1)
                    for (result in results) {
                        result.exception?.let { throw AssertionError("Patch failed: ${result.patch.name}", it) }
                        println("${result.patch.name}: PASS (Morphe execution on stock input)")
                    }
                    // Deliberately do not encode, sign, or write an installable APK.
                }
            } finally {
                check(scratch.canonicalFile.toPath().parent == temporaryRoot)
                check(scratch.deleteRecursively()) { "Cannot remove test workspace" }
            }
        }

        private fun Element.attr(name: String): String =
            getAttributeNS("http://schemas.android.com/apk/res/android", name)

        private fun Element.named(tag: String, name: String): Element {
            val elements = getElementsByTagName(tag)
            return (0 until elements.length).map { elements.item(it) as Element }
                .single { it.getAttribute("name") == name }
        }

        private fun Element.control(id: String): Element {
            val all = getElementsByTagName("*")
            return (0 until all.length).map { all.item(it) as Element }
                .single { it.attr("id") in setOf("@id/$id", "@+id/$id") }
        }
    }
}
