package app.bettercord.patches

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.rawResourcePatch

private val PHOENIX_BUNDLED_PLUGINS = listOf(
    "clean-links.js",
    "fix-embeds.js",
    "reveal-masked-links.js",
    "text-macros.js",
    "word-filter.js",
    "timestamp-builder.js",
    "silent-messages.js",
    "split-messages.js",
    "event-logger.js",
    "anti-tracking-headers.js",
    "quick-replies.js",
    "no-typing-notice.js",
    "format-helpers.js",
    "spoiler-guard.js",
    "smart-quotes.js",
    "code-fence-lang.js",
    "link-preview-hint.js",
    "zalgo-cleaner.js",
    "unicode-confusables.js",
    "invite-sanitizer.js",
    "ping-guard.js",
    "markdown-table-hint.js",
    "shortcodes-extra.js",
    "hidden-chars-strip.js",
    "tone-indicators.js",
    "scam-link-guard.js",
    "calc-cmd.js",
    "unit-convert.js",
    "dice-roll.js",
    "color-hex-preview.js",
    "md-decode-cmd.js",
    "spoiler-count-hint.js"
)

private val phoenixNativeLibsResourcePatch = rawResourcePatch {
    execute {
        val loader = object {}.javaClass.classLoader
        val abis = listOf("arm64-v8a", "armeabi-v7a", "x86_64", "x86")
        for (abi in abis) {
            val stream = loader?.getResourceAsStream("phoenix/lib/$abi/libbcphoenix.so") ?: continue
            val out = get("lib/$abi/libbcphoenix.so")
            out.parentFile?.mkdirs()
            stream.use { input ->
                out.outputStream().use { output -> input.copyTo(output) }
            }
        }
        for (name in PHOENIX_BUNDLED_PLUGINS) {
            val stream = loader?.getResourceAsStream("phoenix/plugins/$name") ?: continue
            val out = get("assets/bettercord-phoenix/plugins/$name")
            out.parentFile?.mkdirs()
            stream.use { input ->
                out.outputStream().use { output -> input.copyTo(output) }
            }
        }
    }
}

@Suppress("unused")
val bettercordPhoenixRuntimePatch = bytecodePatch(
    name = "Bettercord Phoenix Runtime & Hub (Lab)",
    description = "Universal 4-ABI QuickJS-NG runtime, 3-tab Bettercord Phoenix Hub v2, and 32 starter plugins (BC Hub pill shows strictly in MainPhoenix).",
    default = false
) {
    dependsOn(discordBundleGuard, phoenixNativeLibsResourcePatch)
    extendWith("extensions/diag.mpe")
    compatibleWith(discord)
    section(CORE)

    execute {
        val onCreate = fingerprintMethod("Lcom/discord/MainApplication;", "onCreate", "V")
        val targetIndex = if (onCreate.implementation != null && onCreate.implementation!!.instructions.count() > 1) 1 else 0
        onCreate.addInstructions(
            targetIndex,
            "invoke-static {p0}, Lapp/bettercord/phoenix/BettercordPhoenixBridge;->install(Landroid/app/Application;)V"
        )
    }
}
