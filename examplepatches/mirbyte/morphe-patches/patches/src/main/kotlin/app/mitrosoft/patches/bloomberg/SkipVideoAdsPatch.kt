package app.mitrosoft.patches.bloomberg

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.mitrosoft.patches.shared.Constants.COMPATIBILITY_BLOOMBERG

private class DaiTargets(val className: String, val methodName: String, val backupMethod: String)

// Class and method names are obfuscated and change per build.
private val daiTargetsByVersion = mapOf(
    "6.66.0.5604504.069af9ffeb" to DaiTargets("Lcom/brentvatne/exoplayer/ReactExoplayerView;", "initializeDaiSource", "handleDaiBackupStream()Z"),
    "6.70.0.5693432.0411be1ed" to DaiTargets("Lcom/brentvatne/exoplayer/ReactExoplayerView;", "initializeDaiSource", "handleDaiBackupStream()Z"),
    "6.71.0.5706597.b05d0421" to DaiTargets("Lcom/brentvatne/exoplayer/a1;", "n2", "A1()Z"),
    "6.72.0.5723694.bb6a1b0d0" to DaiTargets("Lcom/brentvatne/exoplayer/a1;", "n2", "A1()Z"),
)

@Suppress("unused")
val skipVideoAdsPatch = bytecodePatch(
    name = "Skip video ads",
    description = "Skips Google dynamic ad insertion for on-demand videos and plays the backup stream instead, " +
        "when the stream provides one. Fixes video streams that do not play.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_BLOOMBERG)

    execute {
        val version = packageMetadata.versionName
        if (version in listOf("6.73.0.5755393.393419c64", "6.73.0.5765603.63ad99ac1")) {
            // Use the player's DAI fallback source before setSrc schedules playback.
            mutableClassDefBy("Lx8/u;").methods
                .first { it.name == "setSrc" }
                .addInstructions(
                    0,
                    """
                        invoke-static {p1}, Lx8/u;->j0(Lu8/m;)Z
                        move-result v0
                        if-eqz v0, :keep_source
                        iget-object v0, p1, Lu8/m;->q:Lu8/i;
                        iget-object v0, v0, Lu8/i;->e:Ljava/lang/String;
                        if-eqz v0, :keep_source
                        invoke-virtual {v0}, Ljava/lang/String;->isEmpty()Z
                        move-result v1
                        if-nez v1, :keep_source
                        invoke-static {}, Lcom/facebook/react/bridge/Arguments;->createMap()Lcom/facebook/react/bridge/WritableMap;
                        move-result-object v1
                        const-string v2, "uri"
                        invoke-interface {v1, v2, v0}, Lcom/facebook/react/bridge/WritableMap;->putString(Ljava/lang/String;Ljava/lang/String;)V
                        const-string v2, "isNetwork"
                        const/4 v3, 0x1
                        invoke-interface {v1, v2, v3}, Lcom/facebook/react/bridge/WritableMap;->putBoolean(Ljava/lang/String;Z)V
                        iget-object v0, p0, Lx8/u;->i1:Lcom/facebook/react/uimanager/r0;
                        invoke-static {v0, v1}, Lag/a;->G(Landroid/content/Context;Lcom/facebook/react/bridge/ReadableMap;)Lu8/m;
                        move-result-object v0
                        iget-object v1, v0, Lu8/m;->b:Landroid/net/Uri;
                        if-eqz v1, :keep_source
                        iget-object v1, p1, Lu8/m;->j:Lu8/l;
                        iput-object v1, v0, Lu8/m;->j:Lu8/l;
                        const/4 v1, 0x0
                        invoke-direct {p0, v1}, Lx8/u;->setDaiAdsLoaderPlayer(Ll2/a1;)V
                        move-object p1, v0
                        :keep_source
                    """,
                )
            return@execute
        }

        val targets = daiTargetsByVersion[version] ?: error("Unsupported Bloomberg version $version")
        mutableClassDefBy(targets.className).methods
            .first { it.name == targets.methodName }
            .addInstructions(
                0,
                """
                    invoke-direct {p0}, ${targets.className}->${targets.backupMethod}
                    move-result v0
                    if-eqz v0, :cond_dai
                    return-void
                    :cond_dai
                """,
            )
    }
}
