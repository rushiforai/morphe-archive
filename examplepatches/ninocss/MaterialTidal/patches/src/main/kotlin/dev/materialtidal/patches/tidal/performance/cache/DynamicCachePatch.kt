package dev.materialtidal.patches.tidal.performance.cache

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.stringOption
import app.morphe.patcher.util.addFreeRegisters
import app.morphe.patcher.util.matchSingle
import app.morphe.patcher.util.p0Register
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.morphe.patcher.util.returnEarly
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import dev.materialtidal.patches.shared.COMPATIBILITY_TIDAL
import dev.materialtidal.patches.shared.DYNAMIC_CACHE_BRIDGE_CLASS
import dev.materialtidal.patches.shared.DYNAMIC_CACHE_CONFIG_CLASS
import dev.materialtidal.patches.shared.EXTENSION_PATH
import dev.materialtidal.patches.shared.RX1_CACHE_CONSUMER_ADAPTER_CLASS
import dev.materialtidal.patches.shared.RX2_CACHE_CONSUMER_ADAPTER_CLASS

private val CACHE_PROFILE_CHOICES = mapOf(
    "Conservative (Low RAM footprint)" to "conservative",
    "Balanced (Recommended)" to "balanced",
    "Aggressive (Maximum speed)" to "aggressive",
)

private fun cacheProfileChoiceToInt(choice: String?): Int = when (choice) {
    "conservative" -> 0
    "balanced" -> 1
    "aggressive" -> 2
    else -> throw PatchException("Invalid cacheProfile option value: $choice")
}

private fun hookOkHttpBuilder(method: MutableMethod) {
    val buildIndices = method.instructions.withIndex()
        .filter { (_, insn) ->
            insn.opcode == Opcode.INVOKE_VIRTUAL &&
                ((insn as ReferenceInstruction).reference as MethodReference).let { mr ->
                    mr.definingClass == "Lokhttp3/OkHttpClient\$Builder;" &&
                        mr.name == "build" &&
                        mr.parameterTypes.isEmpty()
                }
        }
        .map { it.index }
        .sortedDescending()

    if (buildIndices.isEmpty()) {
        throw PatchException("Could not find OkHttpClient\$Builder.build() in ${method.definingClass}.${method.name}")
    }

    for (idx in buildIndices) {
        val builderReg = (method.getInstruction(idx) as FiveRegisterInstruction).registerC
        method.addInstructions(
            idx,
            "invoke-static/range { v$builderReg .. v$builderReg }, $DYNAMIC_CACHE_BRIDGE_CLASS->attachHttpCacheInterceptor(Lokhttp3/OkHttpClient\$Builder;)V",
        )
    }
}

private fun hookDynamicPageMethod(
    method: MutableMethod,
    firstParamType: String,
    isIntFirstParam: Boolean,
    bridgeMethodName: String,
) {
    val (cloned, added) = method.addFreeRegisters(3)
    val regCount = cloned.implementation!!.registerCount
    val saveP1 = regCount - 3
    val saveP2 = regCount - 2
    val saveRet = regCount - 1
    val p1After = cloned.p0Register - 3 + 1
    val p2After = cloned.p0Register - 3 + 2

    val moveP1 = if (isIntFirstParam) "move/from16" else "move-object/from16"
    cloned.addInstructions(
        added,
        """
            $moveP1 v$saveP1, v$p1After
            move-object/from16 v$saveP2, v$p2After
        """.trimIndent(),
    )

    val retIndices = cloned.instructions.withIndex()
        .filter { it.index > added && it.value.opcode == Opcode.RETURN_OBJECT }
        .map { it.index }
        .sortedDescending()
    if (retIndices.isEmpty()) {
        throw PatchException("No return-object found in ${cloned.definingClass}.${cloned.name}")
    }

    for (retIdx in retIndices) {
        val retReg = (cloned.getInstruction(retIdx) as OneRegisterInstruction).registerA
        cloned.replaceInstruction(
            retIdx,
            "move-object/from16 v$saveRet, v$retReg",
        )
        cloned.addInstructions(
            retIdx + 1,
            """
                invoke-static/range { v$saveP1 .. v$saveRet }, $DYNAMIC_CACHE_BRIDGE_CLASS->$bridgeMethodName(${firstParamType}Ljava/lang/String;Ljava/lang/Object;)Ljava/lang/Object;
                move-result-object v$retReg
                check-cast v$retReg, ${cloned.returnType}
                return-object v$retReg
            """.trimIndent(),
        )
    }
}

private fun hookPlaylistItemsGetter(method: MutableMethod) {
    val (cloned, added) = method.addFreeRegisters(4)
    val regCount = cloned.implementation!!.registerCount
    val saveP0 = regCount - 4
    val saveP1 = regCount - 3
    val saveP2 = regCount - 2
    val saveRet = regCount - 1
    val p0After = cloned.p0Register - 4
    val p1After = cloned.p0Register - 3
    val p2After = cloned.p0Register - 2

    cloned.addInstructions(
        added,
        """
            move-object/from16 v$saveP0, v$p0After
            move/from16 v$saveP1, v$p1After
            move/from16 v$saveP2, v$p2After
        """.trimIndent(),
    )

    val retIndices = cloned.instructions.withIndex()
        .filter { it.index > added && it.value.opcode == Opcode.RETURN_OBJECT }
        .map { it.index }
        .sortedDescending()
    if (retIndices.isEmpty()) {
        throw PatchException("No return-object found in ${cloned.definingClass}.${cloned.name}")
    }

    for (retIdx in retIndices) {
        val retReg = (cloned.getInstruction(retIdx) as OneRegisterInstruction).registerA
        cloned.replaceInstruction(
            retIdx,
            "move-object/from16 v$saveRet, v$retReg",
        )
        cloned.addInstructions(
            retIdx + 1,
            """
                invoke-static/range { v$saveP0 .. v$saveRet }, $DYNAMIC_CACHE_BRIDGE_CLASS->wrapPlaylistItems(Ljava/lang/Object;IILjava/lang/Object;)Ljava/lang/Object;
                move-result-object v$retReg
                check-cast v$retReg, ${cloned.returnType}
                return-object v$retReg
            """.trimIndent(),
        )
    }
}

private fun wireVoidObjectForwardingAdapter(
    adapterClass: MutableClass,
    interfaceType: String,
    interfaceMethodName: String,
) {
    if (!adapterClass.interfaces.contains(interfaceType)) {
        adapterClass.interfaces.add(interfaceType)
    }
    val newMethod = ImmutableMethod(
        adapterClass.type,
        interfaceMethodName,
        listOf(ImmutableMethodParameter("Ljava/lang/Object;", null, null)),
        "V",
        AccessFlags.PUBLIC.value or AccessFlags.FINAL.value,
        null,
        null,
        MutableMethodImplementation(4),
    ).toMutable()

    newMethod.addInstructions(
        0,
        """
            invoke-virtual { p0, p1 }, ${adapterClass.type}->acceptImpl(Ljava/lang/Object;)V
            return-void
        """.trimIndent(),
    )

    adapterClass.methods.removeAll {
        it.name == interfaceMethodName && it.parameterTypes.map { p -> p.toString() } == listOf("Ljava/lang/Object;")
    }
    adapterClass.methods.add(newMethod)
}

@Suppress("unused")
val dynamicCachePatch = patch(
    name = "Dynamic smart caching",
    description = "Introduces memory-aware Stale-While-Revalidate (SWR) caching for Dynamic Pages, Playlists, Collection, and Search, instant root tab preservation, unified cover-palette caching, Coil image cache tuning, and persistent lyrics disk caching with automatic mutation invalidation.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_TIDAL)

    extendWith(EXTENSION_PATH)

    val cacheProfileOption by stringOption(
        key = "cacheProfile",
        default = "balanced",
        values = CACHE_PROFILE_CHOICES,
        title = "Cache profile",
        description = "Controls RAM & disk cache limits and TTL aggressiveness dynamically scaled to your device memory class (also adjustable live in Settings → MaterialTidal).",
        required = true,
    )

    val cachePagesAndPlaylistsOption by booleanOption(
        key = "cachePagesAndPlaylists",
        default = true,
        title = "Pages, Playlists & Search cache (SWR)",
        description = "Caches Dynamic Pages, Playlists, Collection lists, and Search results with background refresh and instant mutation invalidation.",
        required = true,
    )

    val cacheTabPreservationOption by booleanOption(
        key = "cacheTabPreservation",
        default = true,
        title = "Keep root tabs alive",
        description = "Preserves Home, Search/Explore, and Collection fragments across tab switches for zero-delay navigation and retained scroll state.",
        required = true,
    )

    val cacheCoverPalettesOption by booleanOption(
        key = "cacheCoverPalettes",
        default = true,
        title = "Instant cover palette cache",
        description = "Caches cover-derived adaptive Material You palettes in RAM & disk so revisited playlists, albums, and artists apply colors on frame 1.",
        required = true,
    )

    val cacheImageTuningOption by booleanOption(
        key = "cacheImageTuning",
        default = true,
        title = "Coil image cache tuning",
        description = "Skips redundant HTTP header revalidation for immutable artwork URLs and tunes decoder parallelism.",
        required = true,
    )

    val cacheLyricsDiskOption by booleanOption(
        key = "cacheLyricsDisk",
        default = true,
        title = "Persistent lyrics disk cache",
        description = "Persists fetched syllable-synced karaoke lyrics on disk across app restarts.",
        required = true,
    )

    execute {
        // 1. Configure DynamicCacheConfig defaults.
        val configClass = mutableClassDefBy(DYNAMIC_CACHE_CONFIG_CLASS)
        configClass.methods.single { it.name == "isDynamicCacheInstalled" }.returnEarly(true)
        configClass.methods.single { it.name == "defaultDynamicCacheEnabled" }.returnEarly(true)
        configClass.methods.single { it.name == "defaultCacheProfile" }
            .returnEarly(cacheProfileChoiceToInt(cacheProfileOption))
        configClass.methods.single { it.name == "defaultPagesAndPlaylistsCacheEnabled" }
            .returnEarly(cachePagesAndPlaylistsOption ?: true)
        configClass.methods.single { it.name == "defaultTabPreservationEnabled" }
            .returnEarly(cacheTabPreservationOption ?: true)
        configClass.methods.single { it.name == "defaultPaletteCacheEnabled" }
            .returnEarly(cacheCoverPalettesOption ?: true)
        configClass.methods.single { it.name == "defaultImageCacheTuningEnabled" }
            .returnEarly(cacheImageTuningOption ?: true)
        configClass.methods.single { it.name == "defaultLyricsDiskCacheEnabled" }
            .returnEarly(cacheLyricsDiskOption ?: true)

        // 2. Wire Rx1 & Rx2 doOnNext consumer adapters to TIDAL's exact interfaces.
        val rx1DoOnNext = Rx1ObservableDoOnNextFingerprint.matchSingle().method
        val rx1ConsumerType = rx1DoOnNext.parameterTypes[0].toString()
        val rx1ConsumerClass = mutableClassDefBy(rx1ConsumerType)
        val rx1MethodName = rx1ConsumerClass.methods.single { m ->
            m.parameterTypes.size == 1 && m.returnType == "V"
        }.name
        wireVoidObjectForwardingAdapter(
            mutableClassDefBy(RX1_CACHE_CONSUMER_ADAPTER_CLASS),
            rx1ConsumerType,
            rx1MethodName,
        )

        val rx2DoOnNext = Rx2ObservableDoOnNextFingerprint.matchSingle().method
        val rx2ConsumerType = rx2DoOnNext.parameterTypes[0].toString()
        val rx2ConsumerClass = mutableClassDefBy(rx2ConsumerType)
        val rx2MethodName = rx2ConsumerClass.methods.single { m ->
            m.parameterTypes.size == 1 && m.returnType == "V"
        }.name
        wireVoidObjectForwardingAdapter(
            mutableClassDefBy(RX2_CACHE_CONSUMER_ADAPTER_CLASS),
            rx2ConsumerType,
            rx2MethodName,
        )

        // 3. Hook App.onCreate to initialize cache budgets, disk stores & ComponentCallbacks2.
        CacheAppOnCreateFingerprint.matchSingle().method.let { m ->
            val p0 = m.p0Register
            val sputIdx = m.instructions.indexOfFirst { insn ->
                insn.opcode == Opcode.SPUT_OBJECT &&
                    ((insn as ReferenceInstruction).reference as FieldReference).definingClass == "Lcom/aspiro/wamp/App;"
            }
            if (sputIdx < 0) {
                throw PatchException("Could not find App sput-object in App.onCreate")
            }
            m.addInstructions(
                sputIdx + 1,
                "invoke-static/range { v$p0 .. v$p0 }, $DYNAMIC_CACHE_BRIDGE_CLASS->onAppCreate(Landroid/content/Context;)V",
            )
        }

        // 4. Hook OkHttpClient builders (Main Datadog, OAuth Cached, HomepageV2, ProfileV2).
        hookOkHttpBuilder(MainDatadogOkHttpBuilderFingerprint.matchSingle().method)
        hookOkHttpBuilder(OAuthCachedOkHttpBuilderFingerprint.matchSingle().method)
        hookOkHttpBuilder(HomepageV2OkHttpBuilderFingerprint.matchSingle().method)
        hookOkHttpBuilder(ProfileV2OkHttpBuilderFingerprint.matchSingle().method)

        // 5. Hook DynamicPageRepository (Lmv5;) parsed page observables.
        hookDynamicPageMethod(
            DynamicPageRepoGetAlbumFingerprint.matchSingle().method,
            "I",
            true,
            "wrapAlbumPage",
        )
        hookDynamicPageMethod(
            DynamicPageRepoGetArtistFingerprint.matchSingle().method,
            "I",
            true,
            "wrapArtistPage",
        )
        hookDynamicPageMethod(
            DynamicPageRepoGetMixFingerprint.matchSingle().method,
            "Ljava/lang/String;",
            false,
            "wrapMixPage",
        )
        hookDynamicPageMethod(
            DynamicPageRepoGetPageFingerprint.matchSingle().method,
            "Ljava/lang/String;",
            false,
            "wrapGenericPage",
        )

        // 6. Hook Playlist items loaders (GetPlaylistItems & TopPlaylistItemsPager).
        hookPlaylistItemsGetter(GetPlaylistItemsFingerprint.matchSingle().method)
        hookPlaylistItemsGetter(TopPlaylistItemsPagerFingerprint.matchSingle().method)

        // 7. Hook FragmentNavigator (Lll7;.a) for root tab preservation.
        FragmentNavigatorNavigateFingerprint.matchSingle().let { match ->
            val navClass = mutableClassDefBy(match.classDef.type)
            val mainActivityField = navClass.fields.singleOrNull {
                it.type == "Lcom/aspiro/wamp/MainActivity;"
            } ?: throw PatchException("Could not find MainActivity field on ${navClass.type}")

            val origInsns = match.method.instructions
            val replaceIdx = origInsns.indexOfFirst { insn ->
                insn.opcode == Opcode.INVOKE_VIRTUAL &&
                    ((insn as ReferenceInstruction).reference as MethodReference).let { mr ->
                        mr.definingClass == "Landroidx/fragment/app/FragmentTransaction;" &&
                            mr.name == "replace"
                    }
            }
            if (replaceIdx <= 0) {
                throw PatchException("Could not find FragmentTransaction.replace in ${navClass.type}.a")
            }
            val containerSget = origInsns.subList(0, replaceIdx).lastOrNull {
                it.opcode == Opcode.SGET
            } ?: throw PatchException("Could not find fragmentContainer sget before replace in ${navClass.type}.a")
            val containerFieldRef = (containerSget as ReferenceInstruction).reference as FieldReference

            val (cloned, added) = match.method.addFreeRegisters(5)
            val regCount = cloned.implementation!!.registerCount
            val r0 = regCount - 5
            val r1 = regCount - 4
            val r2 = regCount - 3
            val r3 = regCount - 2
            val r4 = regCount - 1
            val p0After = cloned.p0Register - 5
            val p1After = cloned.p0Register - 4
            val p2After = cloned.p0Register - 3
            val p3After = cloned.p0Register - 2

            cloned.addInstructionsWithLabels(
                added,
                """
                    iget-object v$r0, v$p0After, ${mainActivityField.definingClass}->${mainActivityField.name}:${mainActivityField.type}
                    sget v$r1, ${containerFieldRef.definingClass}->${containerFieldRef.name}:${containerFieldRef.type}
                    move-object/from16 v$r2, v$p1After
                    move-object/from16 v$r3, v$p2After
                    move/from16 v$r4, v$p3After
                    invoke-static/range { v$r0 .. v$r4 }, $DYNAMIC_CACHE_BRIDGE_CLASS->interceptFragmentNavigation(Ljava/lang/Object;ILandroid/os/Bundle;Landroid/content/Intent;Z)Z
                    move-result v$r1
                    if-eqz v$r1, :mt_continue_nav
                    return-void
                    :mt_continue_nav
                    nop
                """.trimIndent(),
            )
        }

        // 8. Hook Coil ImageLoaderOptions (Lcm8;.<init>) for image cache tuning.
        CoilImageLoaderOptionsInitFingerprint.matchSingle().method.let { m ->
            val p0 = m.p0Register
            val retIdx = m.instructions.indexOfLast { it.opcode == Opcode.RETURN_VOID }
            if (retIdx < 0) {
                throw PatchException("No return-void in ${m.definingClass}.<init>")
            }
            m.replaceInstruction(
                retIdx,
                "invoke-static/range { v$p0 .. v$p0 }, $DYNAMIC_CACHE_BRIDGE_CLASS->tuneCoilOptions(Ljava/lang/Object;)V",
            )
            m.addInstructions(retIdx + 1, "return-void")
        }

        // 9. Hook HomeScreenViewModel event handler for Pull-to-Refresh cache bypass.
        HomeViewModelOnEventFingerprint.matchSingle().method.let { m ->
            val p1 = m.p0Register + 1
            m.addInstructions(
                0,
                "invoke-static/range { v$p1 .. v$p1 }, $DYNAMIC_CACHE_BRIDGE_CLASS->onHomeViewEvent(Ljava/lang/Object;)V",
            )
        }
    }
}
