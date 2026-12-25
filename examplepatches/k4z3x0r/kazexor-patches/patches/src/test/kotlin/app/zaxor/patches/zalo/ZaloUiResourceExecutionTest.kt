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
                assertEquals(Opcode.MOVE_RESULT_OBJECT, dispatchCode[dispatch - 1].opcode)
                assertEquals("$NOTIFICATION_PRIVACY->apply(ILandroid/app/Notification;)Landroid/app/Notification;",
                    (dispatchCode[dispatch - 2] as ReferenceInstruction).reference.toString())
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
