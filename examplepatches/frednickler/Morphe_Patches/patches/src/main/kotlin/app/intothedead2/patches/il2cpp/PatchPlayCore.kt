package app.intothedead2.patches.il2cpp

import app.intothedead2.patches.shared.Constants.COMPATIBILITY_INTO_THE_DEAD_2
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.util.cloneMutable
import app.morphe.util.returnEarly

/**
 * **Into the Dead 2 — Google Play Asset Delivery (PlayCore) Bypass**
 *
 * When a split APK bundle is re-signed with a custom keystore, Google Play's `AssetPackManager`
 * rejects requests with error `-5` (`API_NOT_AVAILABLE`), causing Unity's `AssetBundleManager`
 * and `GameBalancingManager.ApplyNewConfig` to throw exceptions and freeze on the splash screen.
 *
 * This patch spoofs `com.unity3d.player.PlayAssetDeliveryUnityWrapper` so Unity believes every
 * asset pack is already downloaded (`status = 4` / `COMPLETED`, `errorCode = 0` / `NO_ERROR`,
 * `transferProgressPercentage = 100`) and falls back cleanly to local `assets/` bundled inside
 * the installed APK splits:
 *
 * - `playCoreApiMissing()` -> `false`
 * - `a()V` (internal PlayCore readiness assertion) -> no-op `return-void`
 * - `getAssetPackPath(String)` -> `""` (triggers Unity's local `Application.dataPath + "!/assets/"` fallback)
 * - `getAssetPackState(String, IAssetPackManagerStatusQueryCallback)` -> fires `onStatusResult` with status `4`, error `0`
 * - `getAssetPackStates(String[], IAssetPackManagerStatusQueryCallback)` -> loops over all packs and fires `onStatusResult` with status `4`, error `0`
 * - `downloadAssetPack(String, IAssetPackManagerDownloadStatusCallback)` -> fires `onStatusUpdate` with status `4`, progress `100%`, error `0`
 * - `downloadAssetPacks(String[], IAssetPackManagerDownloadStatusCallback)` -> loops over all packs and fires `onStatusUpdate` with status `4`, progress `100%`, error `0`
 * - `requestToUseMobileData`, `removeAssetPack`, `cancelAssetPackDownload`, `cancelAssetPackDownloads` -> no-op
 *
 * See `apps/intothedead2/README.md` for register notes if Unity upgrades its PlayCore wrapper.
 */
@Suppress("unused")
val playCoreBypassPatch = bytecodePatch(
    name = "PlayCore Bypass",
    description = "Spoofs PlayAssetDeliveryUnityWrapper to always report assets as downloaded and available locally.",
    default = true
) {
    compatibleWith(COMPATIBILITY_INTO_THE_DEAD_2)

    execute {
        val clazz = mutableClassDefBy("Lcom/unity3d/player/PlayAssetDeliveryUnityWrapper;")

        // Report PlayCore API as present and mute internal sanity check `a()V`.
        clazz.methods.first { it.name == "playCoreApiMissing" }.returnEarly(false)
        clazz.methods.first { it.name == "a" && it.returnType == "V" && it.parameterTypes.isEmpty() }.returnEarly()

        // Returning "" instructs Unity's AssetBundleManager to read assets from the APK itself.
        clazz.methods.first { it.name == "getAssetPackPath" }.returnEarly("")

        // Single-pack state query -> invoke callback with totalBytes=0, names=[p1], states=[4 (COMPLETED)], errors=[0].
        val origGetState = clazz.methods.first { it.name == "getAssetPackState" }
        val getAssetPackState = origGetState.cloneMutable(additionalRegisters = 8)
        clazz.methods.remove(origGetState)
        clazz.methods.add(getAssetPackState)
        getAssetPackState.addInstructions(
            0, """
            move-object v0, p2
            const-wide/16 v1, 0x0
            const/4 v6, 0x1
            const/4 v7, 0x0
            new-array v3, v6, [Ljava/lang/String;
            aput-object p1, v3, v7
            new-array v4, v6, [I
            const/4 v8, 0x4
            aput v8, v4, v7
            new-array v5, v6, [I
            aput v7, v5, v7
            invoke-interface/range {v0 .. v5}, Lcom/unity3d/player/IAssetPackManagerStatusQueryCallback;->onStatusResult(J[Ljava/lang/String;[I[I)V
            return-void
            """.trimIndent()
        )

        // Multi-pack state query -> allocate parallel status=[4,...] and error=[0,...] arrays and invoke callback.
        val origGetStates = clazz.methods.first { it.name == "getAssetPackStates" }
        val getAssetPackStates = origGetStates.cloneMutable(additionalRegisters = 8)
        clazz.methods.remove(origGetStates)
        clazz.methods.add(getAssetPackStates)
        getAssetPackStates.addInstructions(
            0, """
            move-object v0, p2
            const-wide/16 v1, 0x0
            move-object v3, p1
            array-length v6, v3
            new-array v4, v6, [I
            new-array v5, v6, [I
            const/4 v7, 0x0
            :loop_start
            if-ge v7, v6, :loop_end
            const/4 v8, 0x4
            aput v8, v4, v7
            const/4 v8, 0x0
            aput v8, v5, v7
            add-int/lit8 v7, v7, 0x1
            goto :loop_start
            :loop_end
            invoke-interface/range {v0 .. v5}, Lcom/unity3d/player/IAssetPackManagerStatusQueryCallback;->onStatusResult(J[Ljava/lang/String;[I[I)V
            return-void
            """.trimIndent()
        )

        // Single-pack download -> immediately report COMPLETED (4), 0/0 bytes, 100% progress, NO_ERROR (0).
        val origDownload = clazz.methods.first { it.name == "downloadAssetPack" }
        val downloadAssetPack = origDownload.cloneMutable(additionalRegisters = 8)
        clazz.methods.remove(origDownload)
        clazz.methods.add(downloadAssetPack)
        downloadAssetPack.addInstructions(
            0, """
            move-object v0, p2
            move-object v1, p1
            const/4 v2, 0x4
            const-wide/16 v3, 0x0
            const-wide/16 v5, 0x0
            const/16 v7, 0x64
            const/4 v8, 0x0
            invoke-interface/range {v0 .. v8}, Lcom/unity3d/player/IAssetPackManagerDownloadStatusCallback;->onStatusUpdate(Ljava/lang/String;IJJII)V
            return-void
            """.trimIndent()
        )

        // Multi-pack download -> fire COMPLETED (4) + 100% progress callback for each requested pack.
        val origDownloads = clazz.methods.first { it.name == "downloadAssetPacks" }
        val downloadAssetPacks = origDownloads.cloneMutable(additionalRegisters = 8)
        clazz.methods.remove(origDownloads)
        clazz.methods.add(downloadAssetPacks)
        downloadAssetPacks.addInstructions(
            0, """
            move-object v9, p1
            array-length v10, v9
            const/4 v11, 0x0
            :loop_start_dl
            if-ge v11, v10, :loop_end_dl
            aget-object v1, v9, v11
            move-object v0, p2
            const/4 v2, 0x4
            const-wide/16 v3, 0x0
            const-wide/16 v5, 0x0
            const/16 v7, 0x64
            const/4 v8, 0x0
            invoke-interface/range {v0 .. v8}, Lcom/unity3d/player/IAssetPackManagerDownloadStatusCallback;->onStatusUpdate(Ljava/lang/String;IJJII)V
            add-int/lit8 v11, v11, 0x1
            goto :loop_start_dl
            :loop_end_dl
            return-void
            """.trimIndent()
        )

        // Neutralize auxiliary PlayCore management methods that require an active Play Store binding.
        clazz.methods.first { it.name == "requestToUseMobileData" }.returnEarly()
        clazz.methods.first { it.name == "removeAssetPack" }.returnEarly()
        clazz.methods.first { it.name == "cancelAssetPackDownload" }.returnEarly()
        clazz.methods.first { it.name == "cancelAssetPackDownloads" }.returnEarly()
    }
}
