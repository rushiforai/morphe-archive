package app.morphe.patches.google.common.versions

import app.morphe.patches.google.common.AppVersionProfile
import app.morphe.patches.google.common.HookId
import app.morphe.patches.google.common.TargetSpec

/** Verified against extracted Google 17.76.14.ve.arm64 (301838050) APK on device. */
val google177614 = AppVersionProfile(
    appName = "Google App (AGSA)",
    packageName = "com.google.android.googlequicksearchbox",
    versionName = "17.76.14.ve.arm64",
    versionCode = "301838050",
    inputSha256 = mapOf(
        "google-base.apk" to "21900f17a09c23da9c9f4299588fe3da8a227d85bb1b5f46465f978d1ff57126",
        "google-xxhdpi.apk" to "d80d3ee46b0f516d140f1383704b04b2f7bb774c15e3ba743e27a332a666bba6"
    ),
    validation = listOf(
        "2026-11-22: extracted installed original APK (17.76.14.ve.arm64 / 301838050); full DEX inspection completed",
        "2026-11-30: live-verified v0.4.0 on Android User 0 with microG (login, model picker upsell lock, thinking level, Chat/Task toggle, left drawer + Customize/Skills, conversation history fallback, and generated GIF/video rendering & RobinFileProvider isolation)",
        "2026-12-04: live-verified v0.4.1 on Android User 0 with microG (Task-mode / Remy Agent thread list persistence across cold restart via ListRemyGoals merge)",
        "2026-12-04: live-verified v0.4.2 on Android User 0 with microG (chat send fix with Location permission granted via LocationFallback / GMS_LOCATION_FALLBACK on Ldiur;)",
        "2026-12-07: live-verified v0.4.3 on Android User 0 with microG RE 7.5.0 (uppercase SPOOFED_PACKAGE_SIGNATURE workaround for MicroG-RE 7.5.0 OAuth RESTRICTED_CLIENT regression)",
        "2026-12-08: live-verified v0.4.4 on Android User 0 with microG RE 7.5.0 (multi-account switching via requestGoogleAccountsAccess visibility sync in MicrogPermissions)",
        "2026-12-09: live-verified v0.4.5 on Android User 0 with microG RE 7.5.0 (hybrid stock Google Drive + 20-language microG fallback Drive picker via DriveFilePickerActivity)"
    ),
    hooks = mapOf(
        HookId.DEVICE_COMPLIANCE_FEATURE to TargetSpec(
            className = "Ldvde;", methodName = "c", methodDescriptor = "()Z",
            anchorStrings = listOf("Checking for device compliance...", "Feature is disabled!"), expectedMatches = 1,
            integers = mapOf("splitCheckMethod" to 1),
            description = "In 17.76.14, feature-disabled check moved into Ldvde;->c()Z (MOVE_RESULT v2 -> XOR_INT_LIT8 v0,v2,1 -> IF_NEZ v2). Replacing MOVE_RESULT v2 with const/4 v2, 0x0 selects the feature-disabled path including component-reset recovery."
        ),
        HookId.DEVICE_COMPLIANCE_REDIRECT to TargetSpec(
            className = "Ldvdc;", methodName = "invoke", methodDescriptor = "()Ljava/lang/Object;",
            anchorStrings = listOf("Redirecting to UncertifiedDeviceActivity."), expectedMatches = 1,
            description = "Skip only the local warning-launch branch; does not certify the device or change server integrity results."
        ),
        HookId.WORK_PROFILE_BYPASS to TargetSpec(
            className = "Lahoz;", methodName = "u",
            methodDescriptor = "(Lcom/google/apps/tiktok/account/AccountId;Lhist;)Ljava/lang/Object;",
            anchorStrings = listOf(
                "Trampolining to web app for work profile. %s",
                "Skipping trampoline to web app for work profile."
            ),
            expectedMatches = 1,
            integers = mapOf("lookback" to 60, "branchIndex" to 146, "branchRegister" to 14, "branchTargetCodeUnit" to 392, "observedRegisters" to 15),
            description = "IF_EQZ v14 at index 146 (code unit 264 -> 392) after AND_INT_2ADDR v14,v9; nearest IF_EQZ v2 at 147 is nullable Boolean check and MUST NOT be patched."
        ),
        HookId.WORK_PROFILE_ELIGIBILITY to TargetSpec(
            className = "Laozi;", methodName = "l",
            methodDescriptor = "(Lhist;)Ljava/lang/Object;",
            fieldName = "x", fieldType = "Z",
            anchorStrings = listOf(
                "Robin eligibility : is disallowed on Work profile",
                "Robin eligibility : Work profile is allowed."
            ),
            expectedMatches = 1,
            integers = mapOf("errorCode" to 19),
            description = "Replace IGET_BOOLEAN v2,v13 Laozi;->x:Z at index 97 with same-width const/16 v2, 0x1; retain other eligibility checks."
        ),
        HookId.MANAGED_PROFILE_CHECK to TargetSpec(
            className = "Lairs;", methodName = "b", methodDescriptor = "()Z",
            anchorStrings = listOf("#FCF: Managed profile check status : %s"),
            expectedMatches = 1,
            description = "Return false from central managed-profile check to prevent error 900009 in work profiles."
        ),
        HookId.UNLOCK_UPDATE_REQUIRED_CHATS to TargetSpec(
            className = "Lgisv;", methodName = "a", methodDescriptor = "(I)Lgisv;",
            anchorStrings = listOf("SHOW_THREAD_WITH_DISCLAIMER_AND_DISABLED_INPUT_PLATE", "HIDE_THREAD_WITH_PUNT"),
            expectedMatches = 1,
            description = "Remap server punt types 1 (SHOW_THREAD_WITH_PUNT) and 4 (DISABLED_INPUT_PLATE) to 0 (UNKNOWN) so cloned app chats stay usable."
        ),
        HookId.GEMINI_MENDEL_FLAGS to TargetSpec(
            className = "Lgbqe;", methodName = "a", methodDescriptor = "(Ljava/lang/String;Ljava/lang/String;)Lgbpc;",
            anchorStrings = listOf("No known flag "),
            values = mapOf(
                "flagValueClass" to "Lgbpc;",
                "trueField" to "a",
                "falseField" to "b"
            ),
            expectedMatches = 1,
            description = "Hook centralized Mendel flag reader Lgbqe;->a(pkg, flagId)Lgbpc; to restore official Gemini UI/capability flags (locked upsell models, thinking level, Chat/Task toggle, @-mention hint, top-bar avatar, left drawer items, Customize/Skills, and generated GIF/video rendering & sharing) that default to false without GMS Phenotype sync."
        ),
        HookId.CONVERSATION_HISTORY_FALLBACK to TargetSpec(
            className = "Laoem;",
            methodName = "g",
            methodDescriptor = "(Ljava/lang/String;Laoox;Laofe;Lgscf;Lhist;)Ljava/lang/Object;",
            fieldName = "h",
            fieldType = "Z",
            anchorStrings = listOf(
                "Fetching NonPinned conversations because Pinned request only returned :%s items with null token."
            ),
            expectedMatches = 1,
            description = "Replace IGET_BOOLEAN v1,v0 Laoem;->h:Z at index 122 in Laoem;->g with same-width const/16 v1, 0x0 so ListConversations falls through to fetch unpinned chats when pinned-only RPC returns empty nextPageToken without GMS Phenotype server experiment tokens."
        ),
        HookId.AGENT_TASKS_HISTORY_MERGE to TargetSpec(
            className = "Laoem;",
            methodName = "g",
            methodDescriptor = "(Ljava/lang/String;Laoox;Laofe;Lgscf;Lhist;)Ljava/lang/Object;",
            anchorStrings = listOf(
                "Fetching NonPinned conversations because Pinned request only returned :%s items with null token."
            ),
            values = mapOf(
                "stateMachineClass" to "Laoek;",
                "continuationClass" to "Lhist;",
                "continuationGetContextMethod" to "getContext",
                "continuationResumeMethod" to "resumeWith",
                "suspendedClass" to "Lhitd;",
                "suspendedField" to "a",
                "failureClass" to "Lhipi;",
                "failureField" to "a",
                "fetcherServiceField" to "c",
                "serviceClass" to "Lasta;",
                "listRemyGoalsMethod" to "cr",
                "listWithTokenClass" to "Laodu;",
                "listWithTokenListField" to "a",
                "listWithTokenTokenField" to "b",
                "pageTokenClass" to "Laogd;",
                "pageTokenIsPinnedField" to "b",
                "goalsResponseClass" to "Lggdp;",
                "goalsResponseItemsField" to "b",
                "goalsResponseNextTokenField" to "c",
                "goalClass" to "Lggfx;",
                "goalBitfieldField" to "b",
                "goalStatusField" to "d",
                "goalTitleField" to "e",
                "goalCreatedAtField" to "f",
                "goalUpdatedAtField" to "g",
                "goalConvsField" to "h",
                "goalLastSeenAtField" to "j",
                "goalPinnedField" to "k",
                "goalConvRefClass" to "Lgfzd;",
                "goalConvRefIdField" to "d",
                "timestampClass" to "Lgujt;",
                "timestampSecondsField" to "b",
                "timestampNanosField" to "c",
                "protoMessageClass" to "Lguhk;",
                "protoCreateBuilderMethod" to "createBuilder",
                "protoBuilderClass" to "Lguhc;",
                "protoCopyOnWriteMethod" to "copyOnWrite",
                "protoBuildMethod" to "build",
                "protoBuilderInstanceField" to "instance",
                "threadClass" to "Lggkq;",
                "threadDefaultInstanceField" to "a",
                "threadBitfieldField" to "b",
                "threadIdField" to "e",
                "threadTitleField" to "f",
                "threadPinnedField" to "g",
                "threadTimestampField" to "h",
                "threadUnreadField" to "j",
                "threadAgentField" to "p",
                "threadStateField" to "s",
                "unreadClass" to "Lghqe;",
                "unreadDefaultInstanceField" to "a",
                "unreadBitfieldField" to "b",
                "unreadCountField" to "c"
            ),
            expectedMatches = 1,
            description = "Wrap Laoem;->g initial continuation with AgentTasksMerger so Task-mode (Remy Agent) threads from RobinService/ListRemyGoals are merged into the drawer thread list when ListConversations runs without GMS Phenotype server convergence tokens."
        ),
        HookId.MICROG_RUNTIME_PERMISSIONS to TargetSpec(
            className = "Lcom/google/android/apps/search/assistant/surfaces/voice/robin/main/MainActivity;",
            methodName = "onCreate", methodDescriptor = "(Landroid/os/Bundle;)V",
            fieldName = "o", fieldType = "Z", expectedMatches = 1,
            integers = mapOf(
                "minRegisters" to 23, "maxRegisters" to 23, "observedRegisters" to 23,
                "activityAlias" to 0,
                "thisParameterOffset" to 2, "scratchArray" to 6, "scratchIndex" to 7, "scratchString" to 8
            ),
            description = "Insert after final IPUT_BOOLEAN v7,v0 MainActivity;->o:Z (index 399, code unit 818); v0 aliases Activity."
        ),
        HookId.PROCESS_NAME_REDIRECT to TargetSpec(
            className = "Lelhw;", methodName = "b", methodDescriptor = "()Ljava/lang/String;",
            anchorStrings = listOf("com.google.android.googlequicksearchbox:googleapp"),
            expectedMatches = 1,
            description = "One provider return site; strip .morphe only for the compiled Dagger process-name switch."
        ),
        HookId.MAIN_PROCESS_CHECK to TargetSpec(
            className = "Lelhs;", methodName = "b", methodDescriptor = "()Z",
            anchorStrings = listOf("More than 1 custom main process specified"),
            expectedMatches = 1,
            description = "Replace Lelhw;->b() call inside Lelhs;->b()Z with Application.getProcessName()."
        ),
        HookId.GMS_SIGNATURE_BYPASS to TargetSpec(
            className = "Ldhsf;", methodName = "b", methodDescriptor = "(Landroid/content/Context;I)I",
            anchorStrings = listOf(
                " requires Google Play services, but their signature is invalid.",
                "The Google Play services resources were not found. Check your project configuration to ensure that the resources are included.",
                " requires Google Play services, but they are missing."
            ),
            expectedMatches = 1
        ),
        HookId.GMS_CERTIFICATE_VERIFIER to TargetSpec(
            className = "Ldhsg;",
            anchorStrings = listOf("Unable to obtain package certificate history."),
            methodSignatures = listOf("b(Ljava/lang/String;)Z", "c(I)Z", "d(Landroid/content/pm/PackageInfo;Z)Z"),
            expectedMatches = 3
        ),
        HookId.GMS_LOCATION_FALLBACK to TargetSpec(
            className = "Ldiur;",
            anchorStrings = listOf("LocationServices.API"),
            methodSignatures = listOf(
                "a()Ldjyf;",
                "b(Lcom/google/android/gms/location/LastLocationRequest;)Ldjyf;",
                "c(Landroid/app/PendingIntent;)Ldjyf;",
                "d(Lcom/google/android/gms/location/LocationRequest;Landroid/app/PendingIntent;)Ldjyf;",
                "e(Lcom/google/android/gms/location/CurrentLocationRequest;)Ldjyf;"
            ),
            values = mapOf(
                "googleApiClass" to "Ldhsz;",
                "contextField" to "w",
                "taskImplClass" to "Ldjyf;",
                "taskSetResultMethod" to "u"
            ),
            expectedMatches = 5,
            description = "Short-circuit GMS FusedLocationProviderClient (Ldiur;) using Android native LocationManager.getLastKnownLocation (or null) for reads and completed null Task for updates so LocationServices.API (API_UNAVAILABLE under microG RE) never breaks Gemini message sending when Location permission is granted."
        ),
        HookId.GMS_CORE_REDIRECT to TargetSpec(
            anchorStrings = listOf("com.google.android.gms"),
            values = mapOf("originalGoogleSha1" to "38918a453d07199354f8b19af05ec6562ced5788"),
            description = "microG 7.3.0 app.revanced.android.gms; retain Binder service actions, redirect UI actions."
        ),
        HookId.PACKAGE_CLONE_REDIRECT to TargetSpec(
            anchorStrings = listOf("com.google.android.googlequicksearchbox"),
            description = "Observed 133 exact-package substitutions across 123 classes and 14 RobinFileProvider DEX authority substitutions."
        ),
        HookId.SPLIT_RESTRICTION_REMOVAL to TargetSpec(description = "Remove manifest split requirements; resource split still needs package rename/signing."),
        HookId.APP_LABEL_UPDATE to TargetSpec(description = "Google (Morphe)"),
        HookId.ACCOUNT_SWITCH_LOCK_BYPASS to TargetSpec(
            enabled = false, anchorStrings = listOf("Acquired account-switch Mutex."),
            description = "Historical rejected approach. Do not enable."
        ),
        HookId.ACCOUNT_SYNC_LOOP_FIX to TargetSpec(
            enabled = false, anchorStrings = listOf("Binding to service"),
            description = "Historical rejected Binder-success spoof; caused hangs."
        ),
        HookId.ACCOUNT_CONVERT_FALLBACK to TargetSpec(
            enabled = false,
            anchorStrings = listOf("Found google email address as the old primary email address", "Failed to convert AGSA account name to account id."),
            description = "Historical rejected approach. Never use."
        )
    )
)
