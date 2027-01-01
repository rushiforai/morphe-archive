/*
 * Merged Quetta-style video player for Brave (Stable, Beta, and Nightly; version-unpinned).
 *
 * Combines both parts into a single conflict-free patch:
 *   1) ResourcePatch (from Vid_Player.mpp): injects brave/video-player.js into Brave's
 *      assets/brave_resources.pak (gzip, plain UTF-8, or Zstandard raw-block append).
 *      JS vertical brightness/volume handlers are removed so there is zero double-scaling
 *      or toast conflict with the native overlay.
 *   2) BytecodePatch (from gesture-only.mpp): attaches the native v3-style FrameLayout
 *      GestureOverlayView onto android.R.id.content during fullscreen for hardware
 *      brightness (left swipe) and media volume (right swipe). Taps, double-taps,
 *      horizontal seeks, multi-touch, and held presses (>220ms, for 2x long-press speed)
 *      forward cleanly to the JS player underneath.
 */
package app.morphe.patches.brave

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.BytecodePatch
import app.morphe.patcher.patch.ResourcePatch
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.security.MessageDigest
import java.util.zip.GZIPInputStream
import java.util.zip.GZIPOutputStream

internal const val BRAVE_VIDEO_PLAYER_PATCH_NAME = "Brave Enhanced Video Player"
internal const val VIDEO_PLAYER_SCRIPT_RESOURCE = "brave/video-player.js"
internal const val VIDEO_PLAYER_MARKER = "brave-video-controls-v1"
internal const val BRAVE_RESOURCES_PAK_PATH = "assets/brave_resources.pak"

internal const val VIDEO_GESTURES_CLASS = "Lapp/morphe/extension/brave/VideoGestures;"
internal const val CHROME_TABBED_ACTIVITY_CLASS =
    "Lorg/chromium/chrome/browser/ChromeTabbedActivity;"
internal const val WEB_CONTENTS_OBSERVER_PROXY_CLASS =
    "Lorg/chromium/content/browser/webcontents/WebContentsObserverProxy;"
private const val ACTIVITY_CLASS = "Landroid/app/Activity;"

private const val KNOWN_OBSERVER_ZSTD_SHA256 =
    "b5edb89808b2a9e8aec62aae60cb9417dfcbd88bf6707e52614fb49d6681371c"
private const val KNOWN_OBSERVER_NEXT_ZSTD_SHA256 =
    "a19d80012db9739aecc0d020a5ffc996c3b29879305e6dc1753281e13dae76e6"
private const val ZSTD_MAGIC_BE = 0x28B52FFD
private const val ZSTD_MAGIC_LE = -47205080 // 0xFD2FB528 in signed 32-bit LE int
private const val ZSTD_SINGLE_SEGMENT_FLAG: Byte = 0x60

internal fun sha256Hex(bytes: ByteArray): String =
    MessageDigest.getInstance("SHA-256")
        .digest(bytes)
        .joinToString("") { "%02x".format(it) }

internal fun isZstdSingleFrame(bytes: ByteArray): Boolean =
    bytes.size > 10 &&
        ByteBuffer.wrap(bytes).order(ByteOrder.BIG_ENDIAN).int == ZSTD_MAGIC_BE &&
        bytes[4] == ZSTD_SINGLE_SEGMENT_FLAG

private fun zstdFrameContentSize(bytes: ByteArray): Int =
    ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN).getShort(5).toInt() and 0xFFFF

/**
 * Appends an uncompressed raw Zstandard block (last-block bit = 1) onto a single-segment,
 * single-block Zstandard frame and updates Frame_Content_Size in place.
 */
internal fun appendZstdRawBlock(frame: ByteArray, playerBytes: ByteArray): ByteArray {
    val buf = ByteBuffer.wrap(frame).order(ByteOrder.LITTLE_ENDIAN)
    check(buf.int == ZSTD_MAGIC_LE && buf.get() == ZSTD_SINGLE_SEGMENT_FLAG) {
        "Expected single-segment Zstandard frame"
    }
    val contentSize = buf.short.toInt() and 0xFFFF
    val blockHeader = buf.int and 0xFFFFFF
    check(blockHeader == ((frame.size - 10) shl 3) + 5 && playerBytes.isNotEmpty()) {
        "Unexpected Zstandard block layout"
    }
    check(playerBytes.size <= 0xFFFF - contentSize) {
        "Video controls (${playerBytes.size} B) exceed Zstandard frame limit (contentSize=$contentSize)"
    }
    val out = ByteBuffer.allocate(frame.size + 3 + playerBytes.size).order(ByteOrder.LITTLE_ENDIAN)
    out.put(frame)
    out.putShort(5, (contentSize + playerBytes.size).toShort())
    // Clear last-block bit on previous final block header.
    out.put(7, (blockHeader and 0xFE).toByte())
    val nextHeader = (playerBytes.size shl 3) or 1
    out.putShort(nextHeader.toShort())
    out.put((nextHeader ushr 16).toByte())
    out.put(playerBytes)
    return out.array()
}

private fun maybeRewriteObserverEntry(
    entry: ByteArray,
    playerBytes: ByteArray,
    pairedZstdFallback: Boolean,
): ByteArray? {
    // Gzip-compressed cosmetic observer script
    if (entry.size >= 2 && entry[0] == 0x1F.toByte() && entry[1] == 0x8B.toByte()) {
        val raw = runCatching {
            GZIPInputStream(ByteArrayInputStream(entry)).use { it.readBytes() }
        }.getOrNull() ?: return null
        val text = raw.toString(Charsets.UTF_8)
        if (!text.contains("content_cosmetic") ||
            !text.contains("cf_worker.hiddenClassIdSelectors") ||
            !text.contains("cf_worker.injectStylesheet")
        ) {
            return null
        }
        check(!text.contains(VIDEO_PLAYER_MARKER)) { "Video controls already installed" }
        val baos = ByteArrayOutputStream()
        GZIPOutputStream(baos).use { gz ->
            gz.write(raw)
            gz.write(playerBytes)
        }
        return baos.toByteArray()
    }

    // Plain UTF-8 cosmetic observer script
    if (entry.size <= 131_072 && !isZstdSingleFrame(entry)) {
        val text = entry.toString(Charsets.UTF_8)
        if (text.contains("content_cosmetic") &&
            text.contains("cf_worker.hiddenClassIdSelectors") &&
            text.contains("cf_worker.injectStylesheet")
        ) {
            check(!text.contains(VIDEO_PLAYER_MARKER)) { "Video controls already installed" }
            return entry + playerBytes
        }
        return null
    }

    // Zstandard single-frame cosmetic observer script
    if (!isZstdSingleFrame(entry)) return null
    val knownHashMatch = entry.size == 4498 && sha256Hex(entry) == KNOWN_OBSERVER_ZSTD_SHA256
    if (!knownHashMatch && !pairedZstdFallback) return null
    return appendZstdRawBlock(entry, playerBytes)
}

/**
 * Installs [script] into Chromium v5 resource pack [pakBytes] by locating Brave's
 * content_cosmetic script entry (gzip, plain UTF-8, or Zstandard frame).
 */
internal fun installVideoPlayerIntoPak(pakBytes: ByteArray, script: String): ByteArray {
    check(script.contains(VIDEO_PLAYER_MARKER)) { "Invalid video player payload" }
    val inBuf = ByteBuffer.wrap(pakBytes).order(ByteOrder.LITTLE_ENDIAN)
    check(pakBytes.size >= 12 && inBuf.int == 5) { "Expected a Chromium v5 resource pack" }

    val resourceCount = inBuf.getShort(8).toInt() and 0xFFFF
    val aliasCount = inBuf.getShort(10).toInt() and 0xFFFF
    val dataStart = 12 + (resourceCount + 1) * 6 + aliasCount * 4
    check(resourceCount > 0 && dataStart <= pakBytes.size) { "Invalid Chromium resource pack table" }

    val offsets = IntArray(resourceCount + 1) { i -> inBuf.getInt(14 + i * 6) }
    check(
        offsets.first() == dataStart &&
            offsets.last() == pakBytes.size &&
            (0 until resourceCount).all { offsets[it] <= offsets[it + 1] },
    ) {
        "Invalid Chromium resource offsets"
    }

    fun entryId(idx: Int): Int = inBuf.getShort(12 + idx * 6).toInt() and 0xFFFF
    fun entryBytes(idx: Int): ByteArray = pakBytes.copyOfRange(offsets[idx], offsets[idx + 1])

    fun isPairedZstdObserver(idx: Int): Boolean {
        if (idx + 1 >= resourceCount) return false
        val id = entryId(idx)
        if (entryId(idx + 1) != id + 1) return false
        if (idx > 0 && entryId(idx - 1) == id - 1) return false
        if (idx + 2 < resourceCount && entryId(idx + 2) == id + 2) return false
        val next = entryBytes(idx + 1)
        if (!isZstdSingleFrame(next)) return false
        if (sha256Hex(next) == KNOWN_OBSERVER_NEXT_ZSTD_SHA256) return true
        if (idx + 3 >= resourceCount) return false
        if (entryId(idx + 2) != id + 30 || entryId(idx + 3) != id + 31) return false
        val e2 = entryBytes(idx + 2)
        val e3 = entryBytes(idx + 3)
        if (!isZstdSingleFrame(e2) || !isZstdSingleFrame(e3)) return false
        val s0 = zstdFrameContentSize(entryBytes(idx))
        val s1 = zstdFrameContentSize(next)
        val s2 = zstdFrameContentSize(e2)
        val s3 = zstdFrameContentSize(e3)
        return s0 in 8_000..22_000 &&
            s1 in 24_000..48_000 &&
            s2 in 4_500..9_500 &&
            s3 in 4_500..9_500
    }

    val payloadBytes = "\n$script\n".toByteArray(Charsets.UTF_8)
    val candidates = mutableListOf<Pair<Int, ByteArray>>()
    for (idx in 0 until resourceCount) {
        val rawEntry = entryBytes(idx)
        val rewritten = maybeRewriteObserverEntry(
            entry = rawEntry,
            playerBytes = payloadBytes,
            pairedZstdFallback = isPairedZstdObserver(idx),
        )
        if (rewritten != null) {
            candidates += idx to rewritten
        }
    }
    check(candidates.size == 1) {
        "Expected one supported Brave page script in $BRAVE_RESOURCES_PAK_PATH, found ${candidates.size}"
    }

    val (targetIdx, replacement) = candidates.single()
    val delta = replacement.size - (offsets[targetIdx + 1] - offsets[targetIdx])
    val outBytes = ByteArray(pakBytes.size + delta)
    System.arraycopy(pakBytes, 0, outBytes, 0, dataStart)
    val outBuf = ByteBuffer.wrap(outBytes).order(ByteOrder.LITTLE_ENDIAN)
    for (i in (targetIdx + 1)..resourceCount) {
        outBuf.putInt(14 + i * 6, offsets[i] + delta)
    }
    val targetStart = offsets[targetIdx]
    System.arraycopy(pakBytes, dataStart, outBytes, dataStart, targetStart - dataStart)
    System.arraycopy(replacement, 0, outBytes, targetStart, replacement.size)
    val tailStart = offsets[targetIdx + 1]
    System.arraycopy(pakBytes, tailStart, outBytes, targetStart + replacement.size, pakBytes.size - tailStart)
    return outBytes
}

private fun loadVideoPlayerScript(): String {
    val stream = object {}.javaClass.classLoader?.getResourceAsStream(VIDEO_PLAYER_SCRIPT_RESOURCE)
        ?: error("Missing $VIDEO_PLAYER_SCRIPT_RESOURCE in patch bundle")
    return stream.bufferedReader(Charsets.UTF_8).use { it.readText() }
}

private val braveQuettaVideoPlayerResourcesPatch: ResourcePatch = resourcePatch(
    name = "$BRAVE_VIDEO_PLAYER_PATCH_NAME resources",
    description = "Injects brave/video-player.js into Brave's assets/brave_resources.pak.",
    default = true,
) {
    compatibleWith(*braveCompatibilities(stableExperimental = false, betaNightlyExperimental = false).toTypedArray())
    execute {
        val pakFile = get(BRAVE_RESOURCES_PAK_PATH)
        check(pakFile.exists()) { "Missing $BRAVE_RESOURCES_PAK_PATH in target APK" }
        val script = loadVideoPlayerScript()
        val updated = installVideoPlayerIntoPak(pakFile.readBytes(), script)
        pakFile.writeBytes(updated)
        writeMorphePatchMarker("video_player")
        println("[Quetta Video Player] Installed video-player.js into $BRAVE_RESOURCES_PAK_PATH (${updated.size} B)")
    }
}

@Suppress("unused")
val braveQuettaVideoPlayerPatch: BytecodePatch = bytecodePatch(
    name = BRAVE_VIDEO_PLAYER_PATCH_NAME,
    description = "Version-unpinned patch for Brave Stable, Beta, and Nightly " +
        "(APK & APKM): merges the floating Player bar and fullscreen controls (speed 0.25x-4x " +
        "+ slider, seek, double-tap ±10s, long-press speed, lock, rotate, fit/crop/stretch, " +
        "audio mode, PiP, playlist, subtitles, quality, repeat, sleep timer, cast, download) " +
        "with the native fullscreen brightness & volume swipe overlay.",
    default = true,
) {
    dependsOn(braveQuettaVideoPlayerResourcesPatch)
    extendWith("extensions/extension.mpe")
    compatibleWith(*braveCompatibilities(stableExperimental = false, betaNightlyExperimental = false).toTypedArray())

    execute {
        val classesByType = mutableMapOf<String, ClassDef>()
        classDefForEach { classesByType[it.type] = it }

        fun findInHierarchy(
            startType: String,
            name: String,
            params: List<String>,
            returnType: String,
        ): ClassDef? {
            val visited = mutableSetOf<String>()
            var cursor: String? = startType
            while (cursor != null && !cursor.startsWith("Landroid/") && visited.add(cursor)) {
                val cls = classesByType[cursor] ?: break
                val match = cls.methods.firstOrNull {
                    it.name == name &&
                        it.parameterTypes.map { p -> p.toString() } == params &&
                        it.returnType == returnType &&
                        it.implementation != null
                }
                if (match != null) return cls
                cursor = cls.superclass
            }
            return null
        }

        // 1. Hook ChromeTabbedActivity.onResume()V right after super.onResume() (from gesture-only.mpp).
        val resumeOwner = findInHierarchy(CHROME_TABBED_ACTIVITY_CLASS, "onResume", emptyList(), "V")
            ?: error("Unable to locate onResume()V in $CHROME_TABBED_ACTIVITY_CLASS hierarchy")
        val resumeMethod = mutableClassDefBy(resumeOwner).methods.first {
            it.name == "onResume" && it.parameterTypes.isEmpty() && it.returnType == "V"
        }
        val superOnResumeIndex = resumeMethod.implementation?.instructions?.toList().orEmpty().indexOfFirst { inst ->
            (inst.opcode == Opcode.INVOKE_SUPER || inst.opcode == Opcode.INVOKE_SUPER_RANGE) &&
                ((inst as? ReferenceInstruction)?.reference as? MethodReference)?.name == "onResume"
        }
        val resumeInsertAt = if (superOnResumeIndex >= 0) superOnResumeIndex + 1 else 0
        resumeMethod.addInstructions(
            resumeInsertAt,
            "invoke-static/range {p0 .. p0}, $VIDEO_GESTURES_CLASS->onActivityResumed($ACTIVITY_CLASS)V",
        )

        // 2. Hook ChromeTabbedActivity.onPause()V to detach overlay & restore brightness safely.
        val pauseOwner = findInHierarchy(CHROME_TABBED_ACTIVITY_CLASS, "onPause", emptyList(), "V")
            ?: error("Unable to locate onPause()V in $CHROME_TABBED_ACTIVITY_CLASS hierarchy")
        mutableClassDefBy(pauseOwner).methods.first {
            it.name == "onPause" && it.parameterTypes.isEmpty() && it.returnType == "V"
        }.addInstructions(
            0,
            "invoke-static/range {p0 .. p0}, $VIDEO_GESTURES_CLASS->onActivityPaused($ACTIVITY_CLASS)V",
        )

        // 3. Hook enterFullscreenModeForTab / exitFullscreenModeForTab / addMessageToConsole on
        //    all matching delegates (*WebContentsDelegateAndroid* and *FullscreenHtmlApiHandler*).
        var delegateHooks = 0
        var consoleHooks = 0
        val fullscreenTargets = mutableListOf<Pair<ClassDef, String>>()
        val consoleTargets = mutableListOf<Pair<ClassDef, String>>()
        classDefForEach { classDef ->
            val type = classDef.type
            if (!type.contains("WebContentsDelegateAndroid") && !type.contains("FullscreenHtmlApiHandler")) {
                return@classDefForEach
            }
            classDef.methods.forEach { method ->
                if (method.implementation == null || AccessFlags.ABSTRACT.isSet(method.accessFlags)) {
                    return@forEach
                }
                if (method.name == "enterFullscreenModeForTab" || method.name == "exitFullscreenModeForTab") {
                    fullscreenTargets += classDef to "${method.name}${method.parameterTypes.joinToString("")}${method.returnType}"
                } else if (
                    type.contains("WebContentsDelegateAndroid") &&
                    method.name == "addMessageToConsole" &&
                    method.parameterTypes.map { p -> p.toString() } == listOf("I", "Ljava/lang/String;", "I", "Ljava/lang/String;") &&
                    method.returnType == "Z"
                ) {
                    consoleTargets += classDef to "${method.name}${method.parameterTypes.joinToString("")}${method.returnType}"
                }
            }
        }
        for ((targetClass, key) in fullscreenTargets) {
            val targetMethod = mutableClassDefBy(targetClass).methods.firstOrNull {
                "${it.name}${it.parameterTypes.joinToString("")}${it.returnType}" == key
            } ?: continue
            val signal = if (targetMethod.name == "enterFullscreenModeForTab") {
                "onEnterFullscreen"
            } else {
                "onExitFullscreen"
            }
            targetMethod.addInstructions(0, "invoke-static {}, $VIDEO_GESTURES_CLASS->$signal()V")
            delegateHooks++
        }
        for ((targetClass, key) in consoleTargets) {
            val targetMethod = mutableClassDefBy(targetClass).methods.firstOrNull {
                "${it.name}${it.parameterTypes.joinToString("")}${it.returnType}" == key
            } ?: continue
            targetMethod.addInstructions(
                0,
                "invoke-static/range {p2 .. p2}, $VIDEO_GESTURES_CLASS->onConsoleMessage(Ljava/lang/String;)V",
            )
            consoleHooks++
        }

        // 4. Optional fail-soft backup + video-page lifecycle hooks on WebContentsObserverProxy.
        var observerHooks = 0
        var videoHooks = 0
        classesByType[WEB_CONTENTS_OBSERVER_PROXY_CLASS]?.let { observerClass ->
            val mutableObserver = mutableClassDefBy(observerClass)
            for (m in mutableObserver.methods) {
                if (m.implementation == null || AccessFlags.STATIC.isSet(m.accessFlags)) continue
                when {
                    m.name == "mediaStartedPlaying" &&
                        m.returnType == "V" &&
                        m.parameterTypes.map { it.toString() } == listOf("I", "Z", "Z") -> {
                        m.addInstructions(
                            0,
                            "invoke-static/range {p0 .. p3}, $VIDEO_GESTURES_CLASS->onMediaStarted(Ljava/lang/Object;IZZ)V",
                        )
                        videoHooks++
                    }
                    m.name == "primaryPageChanged" ||
                        m.name == "primaryMainFrameRenderProcessGone" ||
                        m.name == "wasDiscarded" -> {
                        m.addInstructions(
                            0,
                            "invoke-static/range {p0 .. p0}, $VIDEO_GESTURES_CLASS->documentGone(Ljava/lang/Object;)V",
                        )
                        videoHooks++
                    }
                }
            }
            mutableObserver.methods.firstOrNull {
                it.name == "didToggleFullscreenModeForTab" &&
                    it.parameterTypes.map { p -> p.toString() } == listOf("Z", "Z") &&
                    it.returnType == "V" &&
                    it.implementation != null
            }?.let { m ->
                m.addInstructions(
                    0,
                    "invoke-static/range {p0 .. p1}, $VIDEO_GESTURES_CLASS->observerFullscreen(Ljava/lang/Object;Z)V",
                )
                observerHooks++
            }
            mutableObserver.methods.firstOrNull {
                it.name == "hasEffectivelyFullscreenVideoChange" &&
                    it.parameterTypes.map { p -> p.toString() } == listOf("Z") &&
                    it.returnType == "V" &&
                    it.implementation != null
            }?.let { m ->
                m.addInstructions(
                    0,
                    "invoke-static/range {p0 .. p1}, $VIDEO_GESTURES_CLASS->videoFullscreen(Ljava/lang/Object;Z)V",
                )
                observerHooks++
            }
            mutableObserver.methods.firstOrNull {
                it.name == "webContentsDestroyed" &&
                    it.parameterTypes.isEmpty() &&
                    it.returnType == "V" &&
                    it.implementation != null
            }?.let { m ->
                m.addInstructions(
                    0,
                    "invoke-static/range {p0 .. p0}, $VIDEO_GESTURES_CLASS->observerDestroy(Ljava/lang/Object;)V",
                )
                observerHooks++
            }
        }

        // 4b. Safe native postMessageToMainFrame bridge (no evaluateJavaScript reflection).
        val webContentsIface = "Lorg/chromium/content_public/browser/WebContents;"
        val payloadType = "Lorg/chromium/content_public/browser/MessagePayload;"
        val portArrayType = "[Lorg/chromium/content_public/browser/MessagePort;"
        val wcClass = classesByType["Lorg/chromium/content/browser/webcontents/WebContentsImpl;"]
            ?: classesByType.values.singleOrNull { cls ->
                cls.interfaces.contains(webContentsIface) && !AccessFlags.INTERFACE.isSet(cls.accessFlags)
            }
            ?: error("Brave WebContents implementation not found")

        val postParams = listOf(payloadType, "Ljava/lang/String;", "Ljava/lang/String;", portArrayType)
        val postMethod = wcClass.methods.singleOrNull { m ->
            m.implementation != null &&
                m.returnType == "V" &&
                AccessFlags.PUBLIC.isSet(m.accessFlags) &&
                !AccessFlags.STATIC.isSet(m.accessFlags) &&
                m.parameterTypes.map { it.toString() } == postParams
        } ?: error("No unique WebContents message API in this Brave release")

        val payloadClass = classesByType[payloadType]
        val hasStringPayloadCtor = payloadClass?.methods?.any { m ->
            m.name == "<init>" &&
                AccessFlags.PUBLIC.isSet(m.accessFlags) &&
                m.parameterTypes.map { it.toString() } == listOf("Ljava/lang/String;")
        } == true
        if (!hasStringPayloadCtor) {
            error("No string MessagePayload constructor")
        }

        val wcType = wcClass.type
        val mutableWc = mutableClassDefBy(wcClass)
        val postRef = "$wcType->${postMethod.name}(${postParams.joinToString("")})V"

        var tabBindings = 0
        classesByType["Lorg/chromium/chrome/browser/tab/TabImpl;"]?.let { tabClass ->
            val wcField = tabClass.fields.singleOrNull { f ->
                f.type == webContentsIface && !AccessFlags.STATIC.isSet(f.accessFlags)
            } ?: return@let
            val mutableTab = mutableClassDefBy(tabClass)
            for (method in mutableTab.methods) {
                val insns = method.implementation?.instructions?.toList() ?: continue
                for (i in insns.indices.reversed()) {
                    val insn = insns[i]
                    if (insn.opcode != Opcode.IPUT_OBJECT) continue
                    val twoReg = insn as? com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction ?: continue
                    val fieldRef = (insn as? ReferenceInstruction)?.reference as? com.android.tools.smali.dexlib2.iface.reference.FieldReference ?: continue
                    if (fieldRef.definingClass == tabClass.type &&
                        fieldRef.name == wcField.name &&
                        fieldRef.type == webContentsIface
                    ) {
                        val objReg = twoReg.registerB
                        val valReg = (insn as com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction).registerA
                        method.addInstructions(
                            i + 1,
                            "invoke-static {v$objReg, v$valReg}, $VIDEO_GESTURES_CLASS->bindTab(Ljava/lang/Object;Ljava/lang/Object;)V",
                        )
                        tabBindings++
                    }
                }
            }
        }

        val observerField = wcClass.fields.singleOrNull { f ->
            f.type == WEB_CONTENTS_OBSERVER_PROXY_CLASS && !AccessFlags.STATIC.isSet(f.accessFlags)
        }
        if (observerField == null || tabBindings <= 0 || videoHooks <= 0) {
            error("Unable to identify Brave tab lifecycle for safe video settings updates")
        }

        val playerMessages = 1
        val helper = app.morphe.patcher.util.proxy.mutableTypes.MutableMethod(
            com.android.tools.smali.dexlib2.immutable.ImmutableMethod(
                wcType,
                "morphePostPlayerConfig",
                listOf(
                    com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter(
                        "Ljava/lang/String;",
                        null,
                        null,
                    ),
                ),
                "V",
                AccessFlags.PUBLIC.value,
                emptySet(),
                emptySet(),
                com.android.tools.smali.dexlib2.builder.MutableMethodImplementation(6),
            ),
        )
        helper.addInstructionsWithLabels(
            0,
            """
                iget-object v0, p0, $wcType->${observerField.name}:$WEB_CONTENTS_OBSERVER_PROXY_CLASS
                invoke-static {v0}, $VIDEO_GESTURES_CLASS->isVideoPage(Ljava/lang/Object;)Z
                move-result v0
                if-eqz v0, :done
                new-instance v0, $payloadType
                invoke-direct {v0, p1}, $payloadType-><init>(Ljava/lang/String;)V
                const-string v1, ""
                const-string v2, "*"
                const/4 v3, 0x0
                new-array v3, v3, $portArrayType
                invoke-virtual {p0, v0, v1, v2, v3}, $postRef
                :done
                return-void
            """.trimIndent(),
        )
        mutableWc.methods.add(helper)

        // 5. Optional fail-soft suppression of Chromium's "Drag from top... to exit full screen" bubble.
        var bubbleHooks = 0
        var bubbleGuarded = 0
        classesByType["Lorg/chromium/chrome/browser/ui/ExclusiveAccessBubble;"]?.let { bubbleClass ->
            val mutableBubble = mutableClassDefBy(bubbleClass)
            fun installBubbleGuard(m: app.morphe.patcher.util.proxy.mutableTypes.MutableMethod) {
                val impl = m.implementation ?: return
                val paramSlots = (if (AccessFlags.STATIC.isSet(m.accessFlags)) 0 else 1) +
                    m.parameterTypes.sumOf { p ->
                        val t = p.toString()
                        if (t == "J" || t == "D") 2 else 1
                    }
                if (impl.registerCount - paramSlots >= 1) {
                    m.addInstructionsWithLabels(
                        0,
                        """
                            invoke-static {}, $VIDEO_GESTURES_CLASS->shouldHideExitBubble()Z
                            move-result v0
                            if-eqz v0, :morphe_show_bubble
                            return-void
                            :morphe_show_bubble
                            nop
                        """.trimIndent(),
                    )
                    bubbleGuarded++
                } else {
                    m.addInstructions(0, "return-void")
                }
                bubbleHooks++
            }
            mutableBubble.methods.firstOrNull {
                it.name == "show" && it.parameterTypes.isEmpty() && it.returnType == "V" && it.implementation != null
            }?.let(::installBubbleGuard)
            mutableBubble.methods.firstOrNull {
                it.name == "update" &&
                    it.parameterTypes.map { p -> p.toString() } == listOf("Ljava/lang/String;", "Z") &&
                    it.returnType == "V" &&
                    it.implementation != null
            }?.let(::installBubbleGuard)
        }

        check(delegateHooks > 0 || observerHooks > 0) {
            "Unable to locate any fullscreen enter/exit hooks in target Brave APK"
        }

        println(
            "[Quetta Video Player] Merged pak player + native gestures: " +
                "resume=${resumeOwner.type}@$resumeInsertAt, pause=${pauseOwner.type}, " +
                "delegateFullscreen=$delegateHooks, consoleMenuSync=$consoleHooks, " +
                "observerBackups=$observerHooks, tabBindings=$tabBindings, " +
                "videoHooks=$videoHooks, playerMessages=$playerMessages, nativeEval=false, " +
                "exitBubbleMethods=$bubbleHooks(guarded=$bubbleGuarded)",
        )
    }
}
