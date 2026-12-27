package dev.freeman022026.rustore.patches

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

private const val UNIT_RESULT = """
    sget-object v0, Lkp0/f0;->a:Lkp0/f0;
    return-object v0
"""

private const val FALSE_RESULT = """
    sget-object v0, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;
    return-object v0
"""

private const val TRUE_RESULT = """
    sget-object v0, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;
    return-object v0
"""

private const val EMPTY_LIST_RESULT = """
    sget-object v0, Llp0/z;->a:Llp0/z;
    return-object v0
"""

private const val EMPTY_MAP_RESULT = """
    sget-object v0, Llp0/a0;->a:Llp0/a0;
    return-object v0
"""

private const val ZERO_UUID_RESULT = """
    const-string v0, "00000000-0000-0000-0000-000000000000"
    return-object v0
"""

/**
 * Inserts code after App.onCreate's super call, where dependency injection has
 * finished and WorkManager can be initialized. Only p0 and v0-v2 may be used.
 */
private fun MutableMethod.addAfterApplicationSuperOnCreate(smali: String) {
    val superCalls = implementation!!.instructions.withIndex().filter { (_, instruction) ->
        instruction.opcode == Opcode.INVOKE_SUPER &&
            (instruction as? ReferenceInstruction)?.reference?.toString() == APPLICATION_SUPER_ON_CREATE
    }
    require(superCalls.size == 1) {
        "Expected one Application super.onCreate call, found ${superCalls.size}"
    }
    addInstructions(superCalls.single().index + 1, smali)
}

@Suppress("unused")
val disableAdvertisementsPatch = bytecodePatch(
    name = "Disable advertisements and promotions",
    description = "Removes ad providers, disables ad and promotion requests, sanitizes ad identifiers, blocks post-view ads, promo tracking pixels, and ad-link auto-install, and keeps advertising consent disabled.",
    default = true
) {
    compatibleWith(RUSTORE_COMPATIBILITY)
    dependsOn(advertisingManifestPatch)

    execute {
        googleAdvertisingIdFingerprint.method.addInstructions(
            0,
            """
                new-instance v0, Lcom/google/android/gms/ads/identifier/AdvertisingIdClient${'$'}Info;
                const-string v1, "00000000-0000-0000-0000-000000000000"
                const/4 v2, 0x1
                invoke-direct {v0, v1, v2}, Lcom/google/android/gms/ads/identifier/AdvertisingIdClient${'$'}Info;-><init>(Ljava/lang/String;Z)V
                return-object v0
            """
        )
        // Upstream kill switch short-circuits main, prefetch, selection, and post-view ad paths.
        adRequestsDisabledFingerprint.method.addInstructions(0, TRUE_RESULT)
        // Blocks the startup ad-placements fetch, VPN state in ad requests, Home promotions carousel,
        // automatic installs from ad links, and forced login before downloads when ad IDs are zeroed.
        listOf(
            adminAdEnabledFingerprint,
            adTunnelStateSendingEnabledFingerprint,
            paymentsPromotionsEnabledFingerprint,
            directAutoInstallEnabledFingerprint,
            authBeforeDownloadWithoutAdIdsEnabledFingerprint
        ).forEach { fingerprint ->
            fingerprint.method.addInstructions(0, FALSE_RESULT)
        }
        rawAdvertisementRepositoryGetFingerprint.method.addInstructions(0, EMPTY_LIST_RESULT)
        // Promo cards arrive inside showcase sections; their show, click and install pixels go here.
        promoTrackingUrlFingerprint.method.addInstructions(0, UNIT_RESULT)
        // Install and open taps request post-view ads with the installed-app list and device IDs.
        // An empty map is what the caller itself uses when post-view ads are off.
        postViewAdActionFingerprint.method.addInstructions(0, EMPTY_MAP_RESULT)
        postViewAdActionVkrFingerprint.method.addInstructions(0, EMPTY_MAP_RESULT)
        advertisementIdsConstructorFingerprint.method.addInstructions(
            0,
            """
                const-string p1, "00000000-0000-0000-0000-000000000000"
                const-string p2, "00000000-0000-0000-0000-000000000000"
                const/4 p3, 0x0
                const/4 p4, 0x0
                const/4 p5, 0x0
            """
        )
        settingConstructorFingerprint.method.addInstruction(0, "const/4 p6, 0x0")
        agreementSettingConstructorFingerprint.method.addInstruction(0, "const/4 p3, 0x0")
    }
}

@Suppress("unused")
val excludeGooglePlayAppsFromUpdateChecksPatch = bytecodePatch(
    name = "Exclude Google Play apps from update checks",
    description = "Excludes only apps whose recorded Android installer is Google Play from update requests.",
    default = true
) {
    compatibleWith(RUSTORE_COMPATIBILITY)

    execute {
        appVersionInfoListFingerprint.method.apply {
            val instructions = implementation!!.instructions
            val equalsIndex = instructions.withIndex().single { (_, instruction) ->
                (instruction as? ReferenceInstruction)?.reference?.toString() ==
                    "Ljava/lang/Object;->equals(Ljava/lang/Object;)Z"
            }.index
            val equalsResult = instructions[equalsIndex + 1]
            require(equalsResult.opcode == Opcode.MOVE_RESULT)
            val equalsRegister = (equalsResult as OneRegisterInstruction).registerA

            addInstruction(
                equalsIndex + 2,
                "xor-int/lit8 v$equalsRegister, v$equalsRegister, 0x1"
            )
            addInstruction(0, "const-string p1, \"com.android.vending\"")
        }
    }
}

@Suppress("unused")
val disableAnalyticsAndTrackersPatch = bytecodePatch(
    name = "Disable analytics and trackers",
    description = "Disables audited analytics, crash-sampling, and tracker SDKs, including VK Push metrics, and replaces stable request and SDK device identifiers.",
    default = true
) {
    compatibleWith(RUSTORE_COMPATIBILITY)
    dependsOn(analyticsManifestPatch)

    execute {
        // These paths run directly, outside the blocked WorkManager workers.
        listOf(
            metricsEventCollectionFingerprint,
            mediaScopeTrackFingerprint,
            inAppStoryInitializeFingerprint
        ).forEach { fingerprint ->
            fingerprint.method.addInstructions(0, UNIT_RESULT)
        }
        // Also discard queued events from installations predating this patch.
        metricsEventSendFingerprint.method.addInstruction(0, "return-void")

        // VK Push metrics: stop queuing events and drop batches already queued.
        pushMetricsEventFingerprint.method.addInstruction(0, "return-void")
        pushMetricsBatchSendFingerprint.method.addInstruction(0, "return-void")
        applicationOnCreateFingerprint.method.addAfterApplicationSuperOnCreate(
            """
                const-string v1, "jobscheduler"
                invoke-virtual {p0, v1}, Landroid/content/Context;->getSystemService(Ljava/lang/String;)Ljava/lang/Object;
                move-result-object v0
                check-cast v0, Landroid/app/job/JobScheduler;
                const v1, $PUSH_METRICS_JOB_ID
                invoke-virtual {v0, v1}, Landroid/app/job/JobScheduler;->cancel(I)V
            """
        )

        // Replace stable request, RuStore SDK, and VK SDK device identifiers with the zero UUID.
        listOf(
            requestDeviceIdFingerprint,
            rustoreSdkDeviceIdFingerprint,
            vkSdkDeviceIdFingerprint
        ).forEach { fingerprint ->
            fingerprint.method.addInstructions(0, ZERO_UUID_RESULT)
        }

        listOf(
            appMetricaActivateFingerprint,
            myTrackerInitializeFingerprint,
            analyticsDispatchFingerprint,
            analyticsUserIdFingerprint,
            tracerDiskUsageInitializerFingerprint,
            tracerSampleUploadFingerprint
        ).forEach { fingerprint ->
            fingerprint.method.addInstruction(0, "return-void")
        }
        listOf(
            aboutSendLogsSampleEnabledFingerprint,
            powerMetricEnabledFingerprint
        ).forEach { fingerprint ->
            fingerprint.method.addInstructions(0, FALSE_RESULT)
        }

        omicronNetworkRequestFingerprint.method.addInstructions(
            0,
            """
                sget-object v0, Llz0/e;->ERROR:Llz0/e;
                return-object v0
            """
        )
        omicronDefaultScheduleFingerprint.method.addInstructions(
            0,
            """
                move-object/from16 v0, p0
                invoke-virtual {v0}, Lru/mail/omicron/DefaultWorkManagerExecutor;->cancel()V
                return-void
            """
        )
        omicronMultiAccountScheduleFingerprint.method.addInstructions(
            0,
            """
                move-object/from16 v0, p0
                invoke-virtual {v0}, Lru/mail/omicron/MultiAccountWorkManagerExecutor;->cancel()V
                return-void
            """
        )

        altCraftSendFingerprint.method.addInstruction(0, "return-void")
        listOf(altCraftScheduleFingerprint, altCraftFrequentScheduleFingerprint).forEach { fingerprint ->
            fingerprint.method.addInstructions(
                0,
                """
                    const-string v0, "AltCraftFlushEventsWorker"
                    invoke-virtual {p0, v0}, $WORK_MANAGER_CANCEL_UNIQUE
                    return-void
                """
            )
        }
        altCraftWorkerFingerprint.method.addInstructions(
            0,
            """
                new-instance v0, Landroidx/work/c${'$'}a${'$'}c;
                invoke-direct {v0}, Landroidx/work/c${'$'}a${'$'}c;-><init>()V
                return-object v0
            """
        )

        radarScheduleFingerprint.method.addInstructions(
            0,
            """
                const-string v0, "RadarFlushSnapshotsWorker"
                invoke-virtual {p0, v0}, $WORK_MANAGER_CANCEL_UNIQUE
                return-void
            """
        )
        radarWorkerFingerprint.method.addInstructions(
            0,
            """
                new-instance v0, Landroidx/work/c${'$'}a${'$'}c;
                invoke-direct {v0}, Landroidx/work/c${'$'}a${'$'}c;-><init>()V
                return-object v0
            """
        )
    }
}

@Suppress("unused")
val restrictBackgroundWorkAndServicesPatch = bytecodePatch(
    name = "Restrict background work and services",
    description = "Keeps only update workers, allows foreground and background update checks, and disables push services and audited boot, network-state, VPN, and Connect session hooks.",
    default = true
) {
    compatibleWith(RUSTORE_COMPATIBILITY)
    dependsOn(backgroundAndPushManifestPatch)

    execute {
        // Android preserves explicit component overrides across APK updates.
        val disablePersistedPushServices = listOf(
            "com.vk.push.authsdk.ipc.AuthService",
            "com.vk.push.pushsdk.ipc.PushService",
            "com.vk.push.pushsdk.masterhost.MasterSelectionService"
        ).joinToString("\n") { service ->
            """
                new-instance v1, Landroid/content/ComponentName;
                const-string v2, "$service"
                invoke-direct {v1, v6, v2}, Landroid/content/ComponentName;-><init>(Landroid/content/Context;Ljava/lang/String;)V
                const/4 v3, 0x2
                const/4 v4, 0x1
                invoke-virtual {v0, v1, v3, v4}, Landroid/content/pm/PackageManager;->setComponentEnabledSetting(Landroid/content/ComponentName;II)V
            """
        }
        applicationOnCreateFingerprint.method.addInstructions(
            0,
            """
                move-object/from16 v6, p0
                invoke-virtual {v6}, Landroid/content/Context;->getPackageManager()Landroid/content/pm/PackageManager;
                move-result-object v0
                $disablePersistedPushServices
            """
        )
        // The schedulers below reach WorkManager through a suspending provider, so
        // work persisted by an earlier official install is cancelled here instead.
        val cancelUniqueWork = cancelledUniqueWorkNames.joinToString("\n") { name ->
            """
                const-string v1, "$name"
                invoke-virtual {v0, v1}, $WORK_MANAGER_CANCEL_UNIQUE
            """
        }
        applicationOnCreateFingerprint.method.addAfterApplicationSuperOnCreate(
            """
                invoke-static {p0}, $WORK_MANAGER_GET_INSTANCE
                move-result-object v0
                $cancelUniqueWork
            """
        )
        autoUpdateForegroundRestrictionFingerprint.method.apply {
            val foregroundRead = implementation!!.instructions.withIndex().single { (_, instruction) ->
                instruction.opcode == Opcode.IGET_BOOLEAN &&
                    (instruction as? ReferenceInstruction)?.reference?.toString() == "Lqv2/b;->c:Z"
            }
            val register = (foregroundRead.value as OneRegisterInstruction).registerA
            // Keep the existing update-permission and status checks.
            replaceInstruction(foregroundRead.index, "const/4 v$register, 0x0")
        }

        val workerSuccess = """
            new-instance v0, Landroidx/work/c${'$'}a${'$'}c;
            invoke-direct {v0}, Landroidx/work/c${'$'}a${'$'}c;-><init>()V
            return-object v0
        """
        blockedBackgroundCoroutineWorkerFingerprints.forEachIndexed { index, fingerprint ->
            val workerClass = blockedCoroutineWorkerClasses[index]
            requireNotNull(fingerprint.methodOrNull) {
                "Background coroutine worker fingerprint changed: $workerClass"
            }.addInstructions(0, workerSuccess)
        }
        blockedBackgroundWorkerFingerprints.forEachIndexed { index, fingerprint ->
            val workerClass = blockedWorkerClasses[index]
            requireNotNull(fingerprint.methodOrNull) {
                "Background worker fingerprint changed: $workerClass"
            }.addInstructions(0, workerSuccess)
        }

        // Initializers and schedulers no longer enqueue work; App.onCreate cancels leftovers.
        listOf(
            installIdentifierInitializerFingerprint,
            usageStatsInitializerFingerprint,
            remoteAnalyticsSchedulerFingerprint,
            remoteAnalyticsPeriodicSchedulerFingerprint,
            launcherIconScheduleFingerprint,
            startDestinationScheduleFingerprint,
            tabsOrderScheduleFingerprint,
            publisherTrackingScheduleFingerprint
        ).forEach { fingerprint ->
            fingerprint.method.addInstructions(0, UNIT_RESULT)
        }

        listOf(
            "VK push provider" to pushProviderOnInitializedFingerprint,
            "VK push authentication" to pushAuthOnInitializedFingerprint
        ).forEach { (feature, fingerprint) ->
            requireNotNull(fingerprint.methodOrNull) {
                "$feature initializer fingerprint changed"
            }.addInstructions(0, UNIT_RESULT)
        }
        pushLifecycleFingerprints.forEachIndexed { index, fingerprint ->
            val lifecycleMethod = pushLifecycleMethods.keys.elementAt(index)
            requireNotNull(fingerprint.methodOrNull) {
                "Push lifecycle fingerprint changed: $lifecycleMethod"
            }.addInstruction(0, "return-void")
        }
    }
}

@Suppress("unused")
val disableKasperskyBackgroundScanPatch = bytecodePatch(
    name = "Disable Kaspersky background scan",
    description = "Disables periodic Kaspersky scheduling and reports disabled workers as successfully completed.",
    default = true
) {
    compatibleWith(RUSTORE_COMPATIBILITY)
    dependsOn(kasperskyManifestPatch)

    execute {
        kasperskyPeriodicEnabledFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x0
                return v0
            """
        )
        kasperskyWorkerFingerprint.method.addInstructions(
            0,
            """
                new-instance v0, Landroidx/work/c${'$'}a${'$'}c;
                invoke-direct {v0}, Landroidx/work/c${'$'}a${'$'}c;-><init>()V
                return-object v0
            """
        )
    }
}

@Suppress("unused")
val disableInvasivePermissionsAndDeviceAccessPatch = bytecodePatch(
    name = "Disable invasive permissions and device access",
    description = "Removes privileged install, location, billing, USB, SMS, call, phone-state, SID, Mail.ru verification, and local-network TV install access while preserving user-driven installs.",
    default = true
) {
    compatibleWith(RUSTORE_COMPATIBILITY)
    dependsOn(invasivePermissionsAndDeviceAccessManifestPatch)

    execute {
        remoteTvInstallEnabledFingerprint.method.addInstructions(0, FALSE_RESULT)
        remoteTvInstallDiscoveryFingerprint.method.addInstruction(0, "return-void")
    }
}

@Suppress("unused")
val disableGamingFeaturesPatch = bytecodePatch(
    name = "Disable gaming features",
    description = "Removes the gaming profile permission, hides gaming profile and web game entries, and blocks web game installed-app uploads and tracking requests.",
    default = true
) {
    compatibleWith(RUSTORE_COMPATIBILITY)
    dependsOn(gamingManifestPatch)

    execute {
        mineViewModelOpenGameCenterFingerprint.method.addInstruction(0, "return-void")
        gameCenterV2ButtonFingerprint.method.addInstruction(0, "return-void")
        listOf(
            webGameEnabledFingerprint,
            webGameBannerEnabledFingerprint,
            webGameAppEnabledFingerprint
        ).forEach { fingerprint ->
            fingerprint.method.addInstructions(0, FALSE_RESULT)
        }
        // Defence in depth: installed-apps upload and tracking-URL sender return before reading data.
        webGameInstalledAppsSenderFingerprint.method.addInstructions(0, UNIT_RESULT)
        webGameTrackingUrlSenderFingerprint.method.addInstructions(0, UNIT_RESULT)
    }
}

@Suppress("unused")
val disablePromptsAndNagsPatch = bytecodePatch(
    name = "Disable prompts and nags",
    description = "Hides app rating prompts, skips update authentication suggestions, and disables extra onboarding prompts for existing users.",
    default = true
) {
    compatibleWith(RUSTORE_COMPATIBILITY)
    dependsOn(validatedManifestPatch)

    execute {
        // An empty placement list means the prompt never loads or queries rating status.
        reviewPromptPlacementsFingerprint.method.addInstructions(0, EMPTY_LIST_RESULT)
        listOf(
            onboardingBenefitsEnabledFingerprint,
            onboardingInterestsEnabledFingerprint
        ).forEach { fingerprint ->
            fingerprint.method.addInstructions(0, FALSE_RESULT)
        }

        val unitReferences = updateAuthSuggestFingerprint.method.implementation!!.instructions
            .zipWithNext()
            .mapNotNull { (fieldInstruction, returnInstruction) ->
                if (
                    fieldInstruction.opcode != Opcode.SGET_OBJECT ||
                    returnInstruction.opcode != Opcode.RETURN_OBJECT
                ) return@mapNotNull null

                ((fieldInstruction as? ReferenceInstruction)?.reference as? FieldReference)
                    ?.takeIf { it.definingClass == it.type }
            }
            .distinctBy { it.toString() }
        require(unitReferences.size == 1) {
            "Expected one completed-result singleton reference, found ${unitReferences.size}"
        }

        updateAuthSuggestFingerprint.method.addInstructions(
            0,
            """
                sget-object v0, ${unitReferences.single()}
                return-object v0
            """
        )
    }
}

@Suppress("unused")
val blockRemoteNetworkPolicyPatch = bytecodePatch(
    name = "Block remote network policy",
    description = "Blocks remote and cached network policies that add TLS trust anchors or override API and static-content hosts.",
    default = true
) {
    compatibleWith(RUSTORE_COMPATIBILITY)

    execute {
        // A non-null embedded snapshot bypasses both cached payload and legacy
        // api_endpoint restoration. The existing certificate pinning stays active.
        networkPolicyConstructorFingerprint.method.addInstructions(
            0,
            """
                invoke-static {}, Ltk0/m;->a()Ltk0/c;
                move-result-object p2
            """
        )
        networkPolicyLoadFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x0
                return-object v0
            """
        )
    }
}
