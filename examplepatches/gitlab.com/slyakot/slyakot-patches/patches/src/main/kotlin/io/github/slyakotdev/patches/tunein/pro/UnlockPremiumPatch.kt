package io.github.slyakotdev.patches.tunein.pro

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstructions
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import io.github.slyakotdev.patches.tunein.shared.Constants.COMPATIBILITY_TUNEIN

@Suppress("unused")
val unlockPremiumPatch = patch(
    name = "Unlock Premium",
    description = "Unlocks TuneIn Premium on 40.0 (ad-free listening and premium content/features the app " +
        "gates with its subscription check) by making the app report an active subscription, " +
        "hides premium upsell screens, the Home premium banner, the PREMIUM tab and premium-only " +
        "browse sections, strips TuneIn's server-side pre-roll streams, and avoids broadcaster " +
        "AdSwizz AIS / SSAI pre-rolls on Leanstream and related relays. Newer TuneIn versions " +
        "(41+) are not supported: their native PairIP check prevents re-signed builds from " +
        "starting. Premium streams verified by TuneIn's servers and live on-air commercial " +
        "breaks remain controlled server-side.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_TUNEIN)

    extendWith("extensions/extension.mpe")

    execute {
        // Force the central isSubscribed check to always report an active subscription.
        // This single method feeds the premium UI, the upsell flows, the ad gating and the
        // reactive subscription flow, so no billing or preference changes are needed.
        // 40.0 (pre-PairIP): Lft/K;->isSubscribed()Z.
        val method = IsSubscribedFingerprint.matchOrNull()?.method
            ?: error("Could not locate the isSubscribed check in this TuneIn version")
        method.addInstructions(
            0,
            """
                const/4 v0, 0x1
                return v0
            """,
        )

        // Suppress display/banner/interstitial ad ranking in AdRanker so Browse and
        // Now Playing never request banner ads even if Unlock Premium is enabled
        // without Block telemetry & tracking.
        listOf(
            AdRankerGetRankingsFingerprint,
            AdRankerGetFilteredRankingsFingerprint,
        ).forEach { fingerprint ->
            fingerprint.matchOrNull()?.method?.addInstructions(
                0,
                """
                    const/4 v0, 0x0
                    return-object v0
                """,
            )
        }

        // Suppress premium upsells: make both upsell activities finish immediately on
        // launch. This kills the first-play splash and the pay pages behind premium
        // station taps / GO PREMIUM buttons (premium streams themselves are authorized
        // by TuneIn's servers and remain unavailable). The Home premium banner is a
        // server-driven browse module; with upsells suppressed it becomes inert.
        UpsellForwardActivityOnCreateFingerprint.matchOrNull()?.method?.addInstructions(
            0,
            """
                invoke-super {p0, p1}, Landroid/app/Activity;->onCreate(Landroid/os/Bundle;)V
                invoke-virtual {p0}, Landroid/app/Activity;->finish()V
                return-void
            """,
        )
        UpsellWebViewActivityOnCreateFingerprint.matchOrNull()?.method?.addInstructions(
            0,
            """
                invoke-super {p0, p1}, Ltunein/ui/activities/BaseViewModelActivity;->onCreate(Landroid/os/Bundle;)V
                invoke-virtual {p0}, Landroid/app/Activity;->finish()V
                return-void
            """,
        )

        // Hide the PREMIUM bottom-navigation tab. The navigation controller removes the
        // premium menu item itself when canSubscribe() returns false, so forcing false
        // here reuses the app's own removal logic (and suppresses the other premium
        // entry points gated on canSubscribe).
        CanSubscribeFingerprint.matchOrNull()?.method?.addInstructions(
            0,
            """
                const/4 v0, 0x0
                return v0
            """,
        )

        // Hide the Home "Get the Premium Experience" banner. It is rendered as a
        // server-driven compact prompt cell; setting the cell layout's root to gone
        // collapses every such prompt (they are promotional by design).
        resourceXml("res/layout/row_view_model_compact_prompt_cell.xml").use { layout ->
            layout.root.setAttribute("android:visibility", "gone")
        }

        // The style processor re-shows the compact prompt root on bind, which left a
        // banner-sized blank gap after the layout hide above. Collapse the item view
        // to zero height and skip binding so the cell takes no space at all.
        // NOTE: R8 renamed RecyclerView.ViewHolder to RecyclerView$E in 40.0, hence $E
        // (using the unobfuscated $ViewHolder name crashes with NoClassDefFoundError).
        CompactPromptOnBindFingerprint.matchOrNull()?.method?.addInstructions(
            0,
            """
                iget-object t0, p0, Landroidx/recyclerview/widget/RecyclerView${'$'}E;->itemView:Landroid/view/View;
                const/16 t1, 0x8
                invoke-virtual {t0, t1}, Landroid/view/View;->setVisibility(I)V
                iget-object t0, p0, Landroidx/recyclerview/widget/RecyclerView${'$'}E;->itemView:Landroid/view/View;
                invoke-virtual {t0}, Landroid/view/View;->getLayoutParams()Landroid/view/ViewGroup${'$'}LayoutParams;
                move-result-object t0
                if-eqz t0, :done_collapse
                const/4 t1, 0x0
                iput t1, t0, Landroid/view/ViewGroup${'$'}LayoutParams;->height:I
                :done_collapse
                return-void
            """,
        )

        // Remove premium-only browse items and the sections left empty by them
        // (e.g. "Premium Exclusive Sports", "Commercial-Free News"). In the browse
        // mapper, each server item's Play action carries subscriptionRequired; items
        // requiring a subscription are skipped, and containers whose item list is
        // empty afterwards are not added. Insertions run from the last index to the
        // first so earlier indices stay valid.
        BrowseContainersFingerprint.matchOrNull()?.let { browseMatch ->
            val browseMethod = browseMatch.method
            val instructions = browseMethod.implementation!!.instructions.toList()

            fun referenceAt(index: Int) =
                (instructions[index] as? ReferenceInstruction)?.reference?.toString()

            // Inner-loop (children) and outer-loop (containers) hasNext call sites.
            val hasNextIndices = instructions.indices.filter { index ->
                instructions[index].opcode == Opcode.INVOKE_INTERFACE &&
                    referenceAt(index) == "Ljava/util/Iterator;->hasNext()Z"
            }
            check(hasNextIndices.size >= 2) { "Could not locate browse loop heads in toUiData" }

            val conversionIndex = instructions.indices.firstOrNull { index ->
                instructions[index].opcode == Opcode.INVOKE_STATIC &&
                    referenceAt(index)?.startsWith("LRr/b;->toUiData(Lnj/d;Z)") == true
            } ?: -1
            check(conversionIndex >= 0) { "Could not locate item conversion in toUiData" }

            val containerConstructorIndex = instructions.indices.firstOrNull { index ->
                instructions[index].opcode == Opcode.INVOKE_DIRECT_RANGE &&
                    referenceAt(index)?.startsWith("LRr/c;-><init>") == true
            } ?: -1
            check(containerConstructorIndex >= 0) { "Could not locate container construction in toUiData" }
            val containerAddIndex = (containerConstructorIndex until instructions.size).first { index ->
                instructions[index].opcode == Opcode.INVOKE_VIRTUAL &&
                    referenceAt(index) == "Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z"
            }

            // Container add (last): skip empty containers.
            browseMethod.addInstructions(
                containerAddIndex,
                """
                    invoke-virtual {v9}, Ljava/util/ArrayList;->isEmpty()Z
                    move-result t0
                    if-eqz t0, :add_container
                    goto :outer_next
                    :add_container
                    nop
                """,
                ExternalLabel("outer_next", hasNextIndices[0]),
            )

            // Item conversion (first): skip subscription-required items.
            browseMethod.addInstructions(
                conversionIndex,
                """
                    invoke-virtual {v5}, Lnj/d;->getActions()Lnj/a;
                    move-result-object t0
                    if-nez t0, :add_item
                    invoke-virtual {t0}, Lnj/a;->getPlay()Lnj/i;
                    move-result-object t0
                    if-nez t0, :add_item
                    invoke-virtual {t0}, Lnj/i;->getCanPlay()Z
                    move-result t1
                    if-eqz t1, :skip_item
                    invoke-virtual {t0}, Lnj/i;->getSubscriptionRequired()Z
                    move-result t1
                    if-nez t1, :skip_item
                    goto :add_item
                    :skip_item
                    goto :loop_next
                    :add_item
                    nop
                """,
                ExternalLabel("loop_next", hasNextIndices[1]),
            )
        }

        // Remove premium-only entries from the visible feed list. The mapper filter
        // above covers the legacy browse pipeline; the Home/Sports feed uses
        // view-model containers (Los/C; with mCells) whose premium tiles are flagged
        // only by ContentInfo.isPremium(), so those sections (e.g. "Premium Exclusive
        // Sports") survived it. Here, before the isVisible() check in the adapter's
        // visible-items loop, skip containers whose cells are all premium and
        // premium tiles outright. The loop's skip target is the branch target of the
        // isVisible boolean check (the shared "next item" label).
        UpdateVisibleItemsFingerprint.matchOrNull()?.let { visibleMatch ->
            val visibleMethod = visibleMatch.method
            val visibleInstructions = visibleMethod.implementation!!.instructions.toList()

            val isVisibleIndex = visibleInstructions.indices.firstOrNull { index ->
                visibleInstructions[index].opcode == Opcode.INVOKE_INTERFACE &&
                    (visibleInstructions[index] as? ReferenceInstruction)?.reference?.toString() ==
                    "Los/f;->isVisible()Ljava/lang/Boolean;"
            } ?: -1
            check(isVisibleIndex >= 0) { "Could not locate isVisible check in updateVisibleItems" }

            // The loop-continue target is the branch target of the IF_EQZ that follows
            // the Boolean.booleanValue() result of the isVisible() check.
            val booleanValueIndex = visibleInstructions.indices.firstOrNull { index ->
                visibleInstructions[index].opcode == Opcode.INVOKE_VIRTUAL &&
                    (visibleInstructions[index] as? ReferenceInstruction)?.reference?.toString() ==
                    "Ljava/lang/Boolean;->booleanValue()Z"
            } ?: -1
            check(booleanValueIndex > isVisibleIndex) {
                "Could not locate booleanValue call in updateVisibleItems"
            }
            val skipBranchIndex = (booleanValueIndex until visibleInstructions.size).first { index ->
                visibleInstructions[index].opcode == Opcode.IF_EQZ
            }
            // The skip target (cond_0) labels the loop-continue GOTO right after the
            // list-add block; jumping to that GOTO re-enters the loop head.
            val loopContinueIndex = (skipBranchIndex until visibleInstructions.size).firstOrNull { index ->
                visibleInstructions[index].opcode == Opcode.GOTO
            } ?: -1
            check(loopContinueIndex >= 0) { "Could not locate loop-continue target in updateVisibleItems" }

            visibleMethod.addInstructions(
                isVisibleIndex,
                """
                    invoke-interface {v1}, Los/f;->getTitle()Ljava/lang/String;
                    move-result-object t0
                    if-eqz t0, :title_done
                    instance-of t1, v1, Los/C;
                    if-eqz t1, :title_done
                    sget-object t1, Ljava/util/Locale;->ROOT:Ljava/util/Locale;
                    invoke-virtual {t0, t1}, Ljava/lang/String;->toLowerCase(Ljava/util/Locale;)Ljava/lang/String;
                    move-result-object t0
                    const-string t1, "premium"
                    invoke-virtual {t0, t1}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z
                    move-result t1
                    if-nez t1, :skip_item
                    :title_done
                    move-object t0, v1
                    instance-of t1, t0, Los/C;
                    if-eqz t1, :check_tile
                    check-cast t0, Los/C;
                    invoke-virtual {t0}, Los/C;->getCells()[Los/u;
                    move-result-object t2
                    if-eqz t2, :check_done
                    array-length t1, t2
                    if-eqz t1, :check_done
                    const/4 t3, 0x0
                    :prem_loop
                    if-ge t3, t1, :all_premium
                    aget-object t0, t2, t3
                    if-eqz t0, :check_done
                    invoke-virtual {t0}, Los/u;->getContentInfo()Los/b;
                    move-result-object t0
                    if-eqz t0, :check_done
                    invoke-virtual {t0}, Los/b;->isPremium()Z
                    move-result t0
                    if-eqz t0, :check_done
                    add-int/lit8 t3, t3, 0x1
                    goto :prem_loop
                    :all_premium
                    goto :skip_item
                    :check_tile
                    move-object t0, v1
                    instance-of t1, t0, Los/u;
                    if-eqz t1, :check_done
                    check-cast t0, Los/u;
                    invoke-virtual {t0}, Los/u;->getContentInfo()Los/b;
                    move-result-object t0
                    if-eqz t0, :check_done
                    invoke-virtual {t0}, Los/b;->isPremium()Z
                    move-result t0
                    if-nez t0, :skip_item
                    :check_done
                    goto :after_skip
                    :skip_item
                    goto :loop_continue
                    :after_skip
                    nop
                """,
                ExternalLabel("loop_continue", loopContinueIndex),
            )
        }

        // Strip server-side audio pre-roll ads (`is_preroll = true` TuneResponseItems).
        // Forcing isSubscribed() already disables client-side AdSwizz/IMA pre-rolls,
        // but TuneIn's backend still prepends separate `is_preroll: true` ad streams
        // to Tune.ashx responses and GraphQL StationStreams/PodcastStreams preloads
        // for non-subscribed accounts. Filter them out at the tune response callback,
        // skip them in GraphQL preloading, and guard ExoPlayer's playlist builders.
        TuneResponseSuccessFingerprint.matchOrNull()?.let { tuneMatch ->
            val tuneMethod = tuneMatch.method
            val tuneInstructions = tuneMethod.implementation!!.instructions.toList()
            val playlistItemsIndex = tuneInstructions.indices.firstOrNull { index ->
                tuneInstructions[index].opcode == Opcode.IGET_OBJECT &&
                    (tuneInstructions[index] as? ReferenceInstruction)?.reference?.toString() ==
                    "LUj/U0\$b;->mPlaylistItems:Ljava/util/List;"
            } ?: -1
            check(playlistItemsIndex >= 0) { "Could not locate mPlaylistItems read in onResponseSuccess" }
            val listReg = (tuneInstructions[playlistItemsIndex] as TwoRegisterInstruction).registerA

            tuneMethod.addInstructions(
                playlistItemsIndex + 1,
                """
                    if-eqz v$listReg, :skip_preroll_filter
                    new-instance t0, Ljava/util/ArrayList;
                    invoke-direct {t0}, Ljava/util/ArrayList;-><init>()V
                    invoke-interface {v$listReg}, Ljava/util/List;->iterator()Ljava/util/Iterator;
                    move-result-object t1
                    :preroll_loop
                    invoke-interface {t1}, Ljava/util/Iterator;->hasNext()Z
                    move-result t2
                    if-eqz t2, :preroll_done
                    invoke-interface {t1}, Ljava/util/Iterator;->next()Ljava/lang/Object;
                    move-result-object t2
                    if-eqz t2, :preroll_loop
                    move-object t3, t2
                    check-cast t3, Lvk/g;
                    invoke-virtual {t3}, Lvk/g;->isPreroll()Z
                    move-result t3
                    if-nez t3, :preroll_loop
                    invoke-virtual {t0, t2}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z
                    goto :preroll_loop
                    :preroll_done
                    invoke-virtual {t0}, Ljava/util/ArrayList;->isEmpty()Z
                    move-result t1
                    if-nez t1, :skip_preroll_filter
                    move-object v$listReg, t0
                    :skip_preroll_filter
                    nop
                """,
            )
        }

        // Skip GraphQL `adStreams.preroll` lists in StationStreams and PodcastStreams preloads.
        listOf(
            GraphQlPodcastStreamsFingerprint to "LFs/c\$h;->d:LFs/c\$a;",
            GraphQlStationStreamsFingerprint to "LFs/d\$f;->b:LFs/d\$a;",
        ).forEach { (fingerprint, adStreamsFieldRef) ->
            fingerprint.matchOrNull()?.let { gqlMatch ->
                val gqlMethod = gqlMatch.method
                val gqlInstructions = gqlMethod.implementation!!.instructions.toList()
                val adStreamsIndex = gqlInstructions.indices.firstOrNull { index ->
                    gqlInstructions[index].opcode == Opcode.IGET_OBJECT &&
                        (gqlInstructions[index] as? ReferenceInstruction)?.reference?.toString() ==
                        adStreamsFieldRef
                } ?: -1
                check(adStreamsIndex >= 0) { "Could not locate $adStreamsFieldRef read in GraphQL preloader" }
                val destReg = (gqlInstructions[adStreamsIndex] as TwoRegisterInstruction).registerA
                gqlMethod.replaceInstructions(
                    adStreamsIndex,
                    "const/16 v$destReg, 0x0",
                )
            }
        }

        // Defense-in-depth: skip any remaining `isPreroll()` items in ExoPlayer's playlist builders.
        listOf(
            ExoCreatePlaylistFingerprint,
            ExoCreateBumperPlaylistFingerprint,
        ).forEach { fingerprint ->
            fingerprint.matchOrNull()?.let { playlistMatch ->
                val playlistMethod = playlistMatch.method
                val playlistInstructions = playlistMethod.implementation!!.instructions.toList()
                val blacklistFieldIndex = playlistInstructions.indices.firstOrNull { index ->
                    playlistInstructions[index].opcode == Opcode.IGET_OBJECT &&
                        (playlistInstructions[index] as? ReferenceInstruction)?.reference?.toString() ==
                        "Lkk/b;->d:Ljava/util/LinkedHashSet;"
                } ?: -1
                check(blacklistFieldIndex >= 0) { "Could not locate blacklist set in ${playlistMethod.name}" }
                val checkCastIndex = (blacklistFieldIndex - 1 downTo 0).firstOrNull { index ->
                    playlistInstructions[index].opcode == Opcode.CHECK_CAST &&
                        (playlistInstructions[index] as? ReferenceInstruction)?.reference?.toString() ==
                        "Lvk/g;"
                } ?: -1
                check(checkCastIndex >= 0) { "Could not locate TuneResponseItem cast in ${playlistMethod.name}" }
                val hasNextIndex = (checkCastIndex - 1 downTo 0).firstOrNull { index ->
                    playlistInstructions[index].opcode == Opcode.INVOKE_INTERFACE &&
                        (playlistInstructions[index] as? ReferenceInstruction)?.reference?.toString() ==
                        "Ljava/util/Iterator;->hasNext()Z"
                } ?: -1
                check(hasNextIndex >= 0) { "Could not locate filter loop head in ${playlistMethod.name}" }
                val itemReg = (playlistInstructions[checkCastIndex] as OneRegisterInstruction).registerA

                playlistMethod.addInstructions(
                    blacklistFieldIndex,
                    """
                        invoke-virtual {v$itemReg}, Lvk/g;->isPreroll()Z
                        move-result t0
                        if-nez t0, :skip_preroll
                    """,
                    ExternalLabel("skip_preroll", hasNextIndex),
                )
            }
        }

        // Suppress broadcaster SSAI pre-rolls (e.g. AdSwizz AIS on *.leanstream.co used by
        // Stingray, Rogers, Corus) by swapping ExoPlayer's User-Agent on known SSAI hosts
        // via StreamRequestHelper.resolveUserAgent(Uri, String). Reuses the dead register
        // that is immediately overwritten by `const-string "User-Agent"` / later constants,
        // keeping all registers within v0..v15 (open() already has 16 locals).
        OkHttpDataSourceOpenFingerprint.matchOrNull()?.let { openMatch ->
            val openMethod = openMatch.method
            val openInstructions = openMethod.implementation!!.instructions.toList()
            val userAgentFieldIndex = openInstructions.indices.firstOrNull { index ->
                openInstructions[index].opcode == Opcode.IGET_OBJECT &&
                    (openInstructions[index] as? ReferenceInstruction)?.reference?.toString() ==
                    "LG3/b;->g:Ljava/lang/String;"
            } ?: -1
            check(userAgentFieldIndex >= 0) { "Could not locate userAgent field read in OkHttpDataSource.open" }
            val uaReg = (openInstructions[userAgentFieldIndex] as TwoRegisterInstruction).registerA

            val uriReadIndex = openInstructions.indices.firstOrNull { index ->
                openInstructions[index].opcode == Opcode.IGET_OBJECT &&
                    (openInstructions[index] as? ReferenceInstruction)?.reference?.toString() ==
                    "LE3/k;->uri:Landroid/net/Uri;"
            } ?: -1
            check(uriReadIndex >= 0) { "Could not locate DataSpec.uri read in OkHttpDataSource.open" }
            val dataSpecReg = (openInstructions[uriReadIndex] as TwoRegisterInstruction).registerB

            val uaHeaderConstIndex = (userAgentFieldIndex + 1 until openInstructions.size).firstOrNull { index ->
                openInstructions[index].opcode == Opcode.CONST_STRING &&
                    (openInstructions[index] as? ReferenceInstruction)?.reference?.toString() == "User-Agent"
            } ?: -1
            check(uaHeaderConstIndex >= 0) { "Could not locate User-Agent header constant in OkHttpDataSource.open" }
            val scratchReg = (openInstructions[uaHeaderConstIndex] as OneRegisterInstruction).registerA

            openMethod.addInstructions(
                userAgentFieldIndex + 1,
                """
                    iget-object v$scratchReg, v$dataSpecReg, LE3/k;->uri:Landroid/net/Uri;
                    invoke-static {v$scratchReg, v$uaReg}, Lio/github/slyakotdev/extension/tunein/StreamRequestHelper;->resolveUserAgent(Landroid/net/Uri;Ljava/lang/String;)Ljava/lang/String;
                    move-result-object v$uaReg
                """,
            )
        }
    }
}
