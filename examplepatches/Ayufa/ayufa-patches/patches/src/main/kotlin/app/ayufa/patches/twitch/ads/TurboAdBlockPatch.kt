package app.ayufa.patches.twitch.ads

import app.ayufa.patches.twitch.settings.twitchSettingsPatch
import app.ayufa.patches.twitch.shared.Constants.COMPATIBILITY_TWITCH
import app.ayufa.patches.twitch.shared.TWITCH_TURBO_PROXY
import app.ayufa.util.parameterRegister
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.patch.stringOption
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction21c
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableStringReference
import org.w3c.dom.Element
import java.net.URI

private const val DEFAULT_SERVER = ""

@Suppress("unused")
val turboAdBlockPatch = bytecodePatch(
    name = "Turbo playlist proxy",
    description = "Blocks live HLS ads on-device by default via the built-in relay. Uses a VideoAdBlockForTwitch v6.1-style multi-session ad swap at full quality and falls back to a 360p relay when needed. Optional /health-monitored Turbo proxy server support. Video segments stream directly from Twitch CDN.",
    default = true,
) {
    category("Turbo")
    compatibleWith(COMPATIBILITY_TWITCH)
    dependsOn(twitchSettingsPatch)

    val serverUrl by stringOption(
        key = "serverUrl",
        default = DEFAULT_SERVER,
        title = "Turbo Proxy Server URL",
        description = "Optional base URL of your own VideoAdBlockForTwitch v6.1+ / Turbo sharing server. Leave empty (default) to block ads on-device without any external proxy. " +
            "Can also be changed anytime in Ayufa Settings.",
    ) { it.isNullOrBlank() || validateServerUrl(it.trim()) == null }

    // Allow cleartext HTTP to the on-device fallback relay (127.0.0.1 / localhost) and,
    // if configured, the explicitly configured http:// primary host.
    dependsOn(resourcePatch {
        execute {
            val hosts = linkedSetOf("127.0.0.1", "localhost")
            val raw = serverUrl?.trim()?.trimEnd('/').orEmpty()
            val uri = runCatching { URI(raw) }.getOrNull()
            if (uri != null && uri.scheme?.lowercase() == "http" && !uri.host.isNullOrEmpty()) {
                hosts.add(uri.host)
            }
            val config = document("AndroidManifest.xml").use { manifest ->
                (manifest.getElementsByTagName("application").item(0) as Element)
                    .getAttribute("android:networkSecurityConfig")
            }
            if (!config.startsWith("@xml/")) return@execute
            document("res/xml/${config.removePrefix("@xml/")}.xml").use { doc ->
                val root = doc.documentElement
                if (root.tagName != "network-security-config") return@use
                val already = mutableSetOf<String>()
                val existingConfigs = root.getElementsByTagName("domain-config")
                for (i in 0 until existingConfigs.length) {
                    val cfg = existingConfigs.item(i) as? Element ?: continue
                    if (cfg.getAttribute("cleartextTrafficPermitted").lowercase() != "true") continue
                    val domains = cfg.getElementsByTagName("domain")
                    for (j in 0 until domains.length) {
                        val d = domains.item(j) as? Element ?: continue
                        already.add(d.textContent.trim().lowercase())
                    }
                }
                for (host in hosts) {
                    if (already.contains(host.lowercase())) continue
                    root.appendChild(
                        doc.createElement("domain-config").apply {
                            setAttribute("cleartextTrafficPermitted", "true")
                            appendChild(
                                doc.createElement("domain").apply {
                                    setAttribute("includeSubdomains", "false")
                                    textContent = host
                                },
                            )
                        },
                    )
                }
            }
        }
    })

    execute {
        val configured = serverUrl?.trim()?.trimEnd('/').orEmpty()
        if (configured.isNotEmpty()) {
            validateServerUrl(configured)?.let { throw PatchException("Turbo Proxy: $it") }
            PatchedServerUrlFingerprint.method.apply {
                val first = implementation!!.instructions.firstOrNull()
                if (first?.opcode != Opcode.CONST_4 || implementation!!.registerCount != 1) {
                    throw PatchException("Twitch: unexpected patchedServerUrl stub")
                }
                replaceInstruction(0, BuilderInstruction21c(Opcode.CONST_STRING, 0, ImmutableStringReference(configured)))
            }
        }

        // Native live players (live, picture-by-picture, vertical)
        LivePlaylistUrlFingerprint.method.apply {
            val instructions = implementation!!.instructions.toList()
            val returnIndex = instructions.indexOfFirst { it.opcode == Opcode.RETURN_OBJECT }
            val reg = (instructions.getOrNull(returnIndex) as? OneRegisterInstruction)?.registerA
            val check = instructions.getOrNull(returnIndex - 1)
            if (reg == null || check?.opcode != Opcode.IF_EQZ || (check as OneRegisterInstruction).registerA != reg) {
                throw PatchException("Twitch: native live playlist URL return changed")
            }
            addInstructions(
                returnIndex,
                """
                    invoke-static/range { v$reg .. v$reg }, $TWITCH_TURBO_PROXY->proxyPlaylist(Landroid/net/Uri;)Landroid/net/Uri;
                    move-result-object v$reg
                """,
            )
        }

        // React Native player stream URL
        RnPlayerStreamUrlFingerprint.method.apply {
            val urlReg = parameterRegister(0)
            addInstructions(
                0,
                """
                    invoke-static/range { v$urlReg .. v$urlReg }, $TWITCH_TURBO_PROXY->proxyPlaylistUrl(Ljava/lang/String;)Ljava/lang/String;
                    move-result-object v$urlReg
                """,
            )
        }

        // React Native player preloader (keeps URL identical to player view)
        RnPreloadFingerprint.method.apply {
            val urlReg = parameterRegister(1)
            addInstructions(
                0,
                """
                    invoke-static/range { v$urlReg .. v$urlReg }, $TWITCH_TURBO_PROXY->proxyPlaylistUrl(Ljava/lang/String;)Ljava/lang/String;
                    move-result-object v$urlReg
                """,
            )
        }
    }
}

private fun validateServerUrl(raw: String): String? {
    val uri = runCatching { URI(raw) }.getOrNull() ?: return "invalid URL"
    val scheme = uri.scheme?.lowercase()
    if (scheme != "https" && scheme != "http") return "must start with https:// or http://"
    if (uri.host.isNullOrEmpty()) return "URL has no host"
    if (!uri.path.isNullOrEmpty() && uri.path != "/") return "provide base server URL without path"
    return null
}
