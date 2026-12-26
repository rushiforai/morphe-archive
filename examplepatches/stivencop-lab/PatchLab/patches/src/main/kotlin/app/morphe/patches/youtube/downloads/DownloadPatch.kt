package app.morphe.patches.youtube.downloads

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.youtube.settings.patchLabSettingsPatch
import app.morphe.patches.youtube.settings.registerInstalledPatchKey
import app.morphe.util.addCatchAllToMoveException
import app.morphe.util.addInstructions
import app.morphe.util.addInstructionsWithLabels
import app.morphe.util.getReference
import app.morphe.util.requireLocalRegisters
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

private const val DOWNLOADS_ENGINE_DESCRIPTOR = "Lapp/patchlab/youtube/downloads/DownloadsEngine;"
private const val PLAYER_CONTROLLER_DESCRIPTOR = "Lapp/patchlab/youtube/player/AdvancedPlayerController;"
private const val PATCHLAB_PREFS_DESCRIPTOR = "Lapp/patchlab/settings/PatchLabPrefs;"

/**
 * Matches YouTube's Innertube command router (`Lalrk;->h(Lbfmc;Ljava/util/Map;)V` in 21.49.124)
 * via `"Unknown command not resolved"`.
 * Intercepts `OfflineDownloadActionCommand` (watch-page Download pill) and `OfflineUpsellCommand`
 * (feed/menu Download item for non-Premium accounts) before YouTube asks the server for a Premium upsell.
 */
internal object ResolveCommandFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    custom = { method, _ ->
        method.parameterTypes.size == 2 &&
            method.parameterTypes[0].toString().startsWith("L") &&
            method.parameterTypes[1].toString() == "Ljava/util/Map;" &&
            method.implementation?.instructions?.any { insn ->
                insn.opcode == Opcode.CONST_STRING &&
                    (insn as? ReferenceInstruction)?.getReference<StringReference>()?.string
                        ?.startsWith("Unknown command not resolved") == true
            } == true
    },
)

/**
 * Matches `OfflineVideoCommand.performAction` (`Ljcq;->e` in 21.49.124) completely
 * version-independently via the `"Unsupported Offline Video Action: "` log string.
 * From it we locate the `MainOfflineVideoActionsController` class and its unified
 * download method `(String videoId, Offlineability, Callback, InteractionLogger, Params, int)`
 * which handles every "Download" button click (watch page, feed menus, playlists).
 */
internal object OfflineVideoCommandFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    custom = { method, _ ->
        method.parameterTypes.size == 4 &&
            method.parameterTypes[0].toString() == "Ljava/util/Map;" &&
            method.parameterTypes[2].toString() == "Ljava/lang/String;" &&
            method.implementation?.instructions?.any { insn ->
                insn.opcode == Opcode.CONST_STRING &&
                    (insn as? ReferenceInstruction)?.getReference<StringReference>()?.string
                        ?.startsWith("Unsupported Offline Video Action:") == true
            } == true
    },
)

private fun isActivitySubclass(typeDescriptor: String): Boolean {
    var cur: String? = typeDescriptor
    val visited = HashSet<String>()
    while (cur != null && visited.add(cur)) {
        if (cur == "Landroid/app/Activity;" || cur == "Landroidx/fragment/app/FragmentActivity;") {
            return true
        }
        cur = classDefByOrNull(cur)?.superclass
    }
    return false
}

@Suppress("unused")
val downloadPatch = patch(
    name = "Download videos & music",
    description = "Adds in-app downloads: the Download button opens a native PatchLab quality sheet " +
        "with muxed video + audio (MP4 H.264/AV1 + AAC, WebM VP9 + Opus up to 4K) and audio-only " +
        "(M4A/Opus) options with codec and size info. Files save to Download/PatchLab with live " +
        "progress notifications, Wi-Fi-only gate, and default quality setting.",
    default = true,
) {
    category("Downloads")
    compatibleWith(*AppCompatibilities.youtube())
    dependsOn(patchLabSettingsPatch)

    execute {
        registerInstalledPatchKey("downloads")

        // Resolve MainOfflineVideoActionsController and its 6-arg download entry point
        // (called by both the 5-arg wrapper and directly by OfflineVideoCommand).
        val cmdMethod = OfflineVideoCommandFingerprint.method
        val controllerCallRef = cmdMethod.instructions
            .mapNotNull { insn ->
                if (insn.opcode == Opcode.INVOKE_VIRTUAL || insn.opcode == Opcode.INVOKE_VIRTUAL_RANGE) {
                    insn.getReference<MethodReference>()?.takeIf { mr ->
                        mr.returnType == "V" &&
                            mr.parameterTypes.size == 6 &&
                            mr.parameterTypes[0].toString() == "Ljava/lang/String;" &&
                            mr.parameterTypes[5].toString() == "I" &&
                            !mr.definingClass.startsWith("Ljava/") &&
                            !mr.definingClass.startsWith("Landroid/")
                    }
                } else {
                    null
                }
            }
            .firstOrNull()
            ?: cmdMethod.instructions
                .mapNotNull { insn ->
                    if (insn.opcode == Opcode.INVOKE_VIRTUAL || insn.opcode == Opcode.INVOKE_VIRTUAL_RANGE) {
                        insn.getReference<MethodReference>()?.takeIf { mr ->
                            mr.returnType == "V" &&
                                mr.parameterTypes.size == 5 &&
                                mr.parameterTypes[0].toString() == "Ljava/lang/String;" &&
                                !mr.definingClass.startsWith("Ljava/") &&
                                !mr.definingClass.startsWith("Landroid/")
                        }
                    } else {
                        null
                    }
                }
                .firstOrNull()
            ?: throw PatchException("Could not resolve MainOfflineVideoActionsController download method from ${cmdMethod.definingClass}->${cmdMethod.name}")

        val controllerClass = mutableClassDefBy(controllerCallRef.definingClass)
        val downloadMethod = controllerClass.methods.firstOrNull { m ->
            m.name == controllerCallRef.name &&
                m.returnType == "V" &&
                m.parameterTypes.size == controllerCallRef.parameterTypes.size &&
                m.parameterTypes[0].toString() == "Ljava/lang/String;"
        } ?: throw PatchException("Missing ${controllerCallRef.name} on ${controllerClass.type}")

        // Find the controller's own Activity field (e.g., FragmentActivity `a`), falling back to
        // AdvancedPlayerController.getActiveActivity() if unavailable.
        val activityField = controllerClass.fields.firstOrNull { f ->
            !AccessFlags.STATIC.isSet(f.accessFlags) &&
                f.type.startsWith("L") &&
                isActivitySubclass(f.type)
        }

        val helperName = "patchlab_interceptDownload"
        if (controllerClass.methods.none { it.name == helperName }) {
            val readActivitySmali = if (activityField != null) {
                """
                    iget-object v0, p0, ${controllerClass.type}->${activityField.name}:${activityField.type}
                    if-nez v0, :have_act
                    invoke-static {}, $PLAYER_CONTROLLER_DESCRIPTOR->getActiveActivity()Landroid/app/Activity;
                    move-result-object v0
                    :have_act
                """.trimIndent()
            } else {
                """
                    invoke-static {}, $PLAYER_CONTROLLER_DESCRIPTOR->getActiveActivity()Landroid/app/Activity;
                    move-result-object v0
                """.trimIndent()
            }

            controllerClass.methods.add(
                ImmutableMethod(
                    controllerClass.type,
                    helperName,
                    listOf(ImmutableMethodParameter("Ljava/lang/String;", null, null)),
                    "Z",
                    AccessFlags.PRIVATE.value,
                    null,
                    null,
                    MutableMethodImplementation(4),
                ).toMutable().apply {
                    addInstructionsWithLabels(
                        0,
                        """
                            :try_start
                            $readActivitySmali
                            invoke-static { v0, p1 }, $DOWNLOADS_ENGINE_DESCRIPTOR->show(Landroid/app/Activity;Ljava/lang/String;)Z
                            move-result v0
                            return v0
                            :catch_all
                            move-exception v0
                            const/4 v0, 0x0
                            return v0
                        """.trimIndent(),
                    )
                    addCatchAllToMoveException()
                },
            )
        }

        // Redirect every native download click into PatchLab's DownloadsEngine.
        // Uses move-object/from16 so it remains valid even when the method has >= 16 registers.
        downloadMethod.requireLocalRegisters(2)
        downloadMethod.addInstructionsWithLabels(
            0,
            """
                move-object/from16 v0, p0
                move-object/from16 v1, p1
                invoke-direct { v0, v1 }, ${controllerClass.type}->$helperName(Ljava/lang/String;)Z
                move-result v0
                if-eqz v0, :patchlab_native_download
                return-void
                :patchlab_native_download
                nop
            """.trimIndent(),
        )

        // Also intercept Download commands at the Innertube Command router (`ResolveCommandFingerprint`).
        // On non-Premium / logged-out accounts, tapping the Download button sends
        // `OfflineDownloadActionCommand` (382320942) or `OfflineUpsellCommand` (133724106) instead of
        // `OfflineVideoEndpoint`; intercepting them here opens PatchLab's quality sheet directly.
        ResolveCommandFingerprint.let { match ->
            val resolveMethod = match.method
            val resolveClass = match.classDef
            val commandType = resolveMethod.parameterTypes[0].toString()

            // Walk commandType's superclass chain to locate public `toByteArray()[B`.
            var toByteArrayOwner: String? = null
            var cur: String? = commandType
            val seen = HashSet<String>()
            while (cur != null && seen.add(cur)) {
                val cDef = classDefByOrNull(cur) ?: break
                if (cDef.methods.any { m ->
                        !AccessFlags.STATIC.isSet(m.accessFlags) &&
                            m.name == "toByteArray" &&
                            m.parameterTypes.isEmpty() &&
                            m.returnType == "[B"
                    }
                ) {
                    toByteArrayOwner = cDef.type
                    break
                }
                cur = cDef.superclass
            }

            if (toByteArrayOwner != null) {
                val cmdHelperName = "patchlab_interceptDownloadCommand"
                if (resolveClass.methods.none { it.name == cmdHelperName }) {
                    resolveClass.methods.add(
                        ImmutableMethod(
                            resolveClass.type,
                            cmdHelperName,
                            listOf(ImmutableMethodParameter(commandType, null, null)),
                            "Z",
                            AccessFlags.PRIVATE.value or AccessFlags.STATIC.value,
                            null,
                            null,
                            MutableMethodImplementation(3),
                        ).toMutable().apply {
                            addInstructionsWithLabels(
                                0,
                                """
                                    :try_start
                                    if-eqz p0, :ret_false
                                    invoke-static {}, $PATCHLAB_PREFS_DESCRIPTOR->isDownloadsEnabled()Z
                                    move-result v0
                                    if-eqz v0, :ret_false
                                    invoke-virtual { p0 }, $toByteArrayOwner->toByteArray()[B
                                    move-result-object v0
                                    invoke-static { v0 }, $DOWNLOADS_ENGINE_DESCRIPTOR->maybeInterceptCommand([B)Z
                                    move-result v0
                                    return v0
                                    :catch_all
                                    move-exception v0
                                    :ret_false
                                    const/4 v0, 0x0
                                    return v0
                                """.trimIndent(),
                            )
                            addCatchAllToMoveException()
                        },
                    )
                }

                resolveMethod.requireLocalRegisters(1)
                resolveMethod.addInstructionsWithLabels(
                    0,
                    """
                        move-object/from16 v0, p1
                        invoke-static { v0 }, ${resolveClass.type}->$cmdHelperName($commandType)Z
                        move-result v0
                        if-eqz v0, :patchlab_keep_cmd
                        return-void
                        :patchlab_keep_cmd
                        nop
                    """.trimIndent(),
                )
            }
        }
    }
}
