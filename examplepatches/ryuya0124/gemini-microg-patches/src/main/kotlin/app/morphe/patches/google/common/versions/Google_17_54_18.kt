package app.morphe.patches.google.common.versions

import app.morphe.patches.google.common.AppVersionProfile
import app.morphe.patches.google.common.HookId
import app.morphe.patches.google.conversation.conversationUpdateTarget
import app.morphe.patches.google.common.TargetSpec

/** Verified against these exact inputs. Retain this file when adding another version. */
val google175418 = AppVersionProfile(
    appName = "Google App (AGSA)",
    packageName = "com.google.android.googlequicksearchbox",
    versionName = "17.54.18.ve.arm64",
    versionCode = "301800642",
    inputSha256 = mapOf(
        "google-base.apk" to "ec2483a9dea3786e23f68012059bc00d5a4593a7f7189c758e57eaa29dfb2325",
        "google-xxhdpi.apk" to "772c1b02579a8f04316b585024128b655af8a32ee25e775c2cfa5a5bae122a9f"
    ),
    validation = listOf(
        "2026-09-06: SM-S948Q, microG 7.0.0, user 0 chat and process restart verified",
        "2026-09-06: user 150 eligibility logs and user-confirmed Secure Folder success",
        "MainActivity branches and appk.k single-instruction replacement verified"
    ),
    hooks = mapOf(
        HookId.GEMINI_LOCATION_FALLBACK to TargetSpec(
            className = "Lanlv;", methodName = "a",
            methodDescriptor = "(Lgtij;)Ljava/lang/Object;", fieldName = "a", fieldType = "Landroid/content/Context;",
            values = mapOf(
                "locationCall" to "Leqlu;->b(Lerep;ILcom/google/android/gms/location/CurrentLocationRequest;)Lcom/google/common/util/concurrent/ListenableFuture;",
                "exception" to "Lcwgk;", "exceptionStatus" to "a",
                "statusCode" to "f"
            ),
            description = "Recover only when the fresh location API is unavailable."
        ),
        HookId.GEMINI_NATIVE_UI to TargetSpec(
            expectedMatches = 17,
            values = mapOf(
                "45748996" to "Lwof;->iZ()Z",
                "45753285" to "Lwof;->jp()Z",
                "45755070" to "Lwof;->je()Z",
                "45755071" to "Lwof;->jg()Z",
                "45756089" to "Lwof;->it()Z",
                "45770026" to "Lgpuz;->e()Z",
                "45773888" to "Lwof;->js()Z",
                "45778998" to "Lwoa;->iA()Z",
                "45782579" to "Lwoa;->iB()Z",
                "45795017" to "Lwoa;->ib()Z",
                "45806994" to "Lwnq;->jR()Z",
                "45807599" to "Lwnq;->iz()Z",
                "45819415" to "Lgpvk;->aR(Lwmh;)Z",
                "45823444" to "Lwof;->ic()Z",
                "45824422" to "Lwoa;->iy()Z",
                "45828457" to "Lwoa;->gv()Z",
                "45832874" to "Lwoa;->iE()Z",
            ),
            description = "Observed native Gemini presentation flags and exact DEX readers."
        ),
        HookId.GEMINI_MANAGED_PROFILE_GATE to TargetSpec(
            className = "Lajxa;", methodName = "b", methodDescriptor = "()Z",
            anchorStrings = listOf("#FCF: Managed profile check status : %s"),
            expectedMatches = 1, description = "App-local Gemini managed-profile gate."
        ),
        HookId.GEMINI_TASK_HISTORY to TargetSpec(
            className = "Laowb;", methodName = "f",
            methodDescriptor = "(Ljava/lang/String;Lapfl;Lgtij;)Ljava/lang/Object;",
            anchorStrings = listOf("Fetching NonPinned conversations because Pinned request"),
            methodSignatures = listOf("Laowb;->b(Laoxe;Lapfl;ZLgtij;)Ljava/lang/Object;"),
            expectedMatches = 2,
            values = mapOf(
                "suspendedClass" to "Lgtiu;",
                "suspendedField" to "a",
                "serviceField" to "c",
                "serviceClass" to "Lasjq;",
                "goalsMethod" to "as",
                "historyPageClass" to "Laovk;",
                "rowsField" to "a",
                "chatTokenField" to "b",
                "chatTokenClass" to "Laoxe;",
                "goalsPageClass" to "Lfray;",
                "goalsField" to "b",
                "goalsTokenField" to "c",
                "goalConversationsField" to "h",
                "goalConversationIdField" to "d",
                "threadIdField" to "e",
                "goalStatusField" to "d",
                "goalCreatedField" to "f",
                "goalUpdatedField" to "g",
                "goalSeenField" to "j",
                "threadClass" to "Lfrfw;",
                "threadDefaultField" to "a",
                "goalTitleField" to "e",
                "goalPinnedField" to "k",
                "failureClass" to "Lgtey;",
                "failureField" to "a",
                "threadTitleField" to "f",
                "threadPinnedField" to "g",
                "threadTimeField" to "h",
                "threadUnreadField" to "j",
                "threadAgentField" to "p",
                "threadStateField" to "q",
                "unreadClass" to "Lfske;",
                "unreadDefaultField" to "a",
                "unreadPresenceField" to "b",
                "unreadCountField" to "c",
                "threadPresenceField" to "b",
                "timestampSecondsField" to "b",
                "timestampNanosField" to "c",
            ),
            description = "Merge Task conversations through the signed-in account’s native list request."
        ),
        HookId.GEMINI_TASK_SWITCH to TargetSpec(
            className = "Lazxz;", methodName = "onViewCreated",
            methodDescriptor = "(Landroid/view/View;Landroid/os/Bundle;)V", fieldName = "d", fieldType = "Z",
            values = mapOf("controller" to "Lbadl;", "layout" to "legacy"),
            description = "Select native rendering for the Chat / Task switch."
        ),
        HookId.CONVERSATION_UPDATE_WARNING to conversationUpdateTarget(
            "Lascj;", "Lgrhc;", "Lfrai;", "Lfqyy;", "Lftgt;",
            listOf("Lants;", "Lanvl;")
        ),
        HookId.DEVICE_COMPLIANCE_FEATURE to TargetSpec(
            className = "Ldkwy;", methodName = "a", methodDescriptor = "(Lgtks;Lgtks;)V",
            anchorStrings = listOf("Checking for device compliance...", "Feature is disabled!"), expectedMatches = 1,
            description = "Select existing feature-disabled path, including native component-reset recovery. Server integrity state unchanged."
        ),
        HookId.DEVICE_COMPLIANCE_REDIRECT to TargetSpec(
            className = "Ldkww;", methodName = "invoke", methodDescriptor = "()Ljava/lang/Object;",
            anchorStrings = listOf("Redirecting to UncertifiedDeviceActivity."), expectedMatches = 1,
            description = "Skip only the local warning-launch branch; does not certify the device or change server integrity results."
        ),
        HookId.WORK_PROFILE_BYPASS to TargetSpec(
            className = "Laiwk;", methodName = "f",
            methodDescriptor = "(Lfnbp;Lgtij;)Ljava/lang/Object;",
            anchorStrings = listOf(
                "Trampolining to web app for work profile. %s",
                "Skipping trampoline to web app for work profile."
            ),
            expectedMatches = 2,
            integers = mapOf("lookback" to 60, "observedRegisters" to 53),
            description = "Both fingerprints resolve the same method; preserve the existing two insertions. Old Lauby.a record was incorrect."
        ),
        HookId.WORK_PROFILE_ELIGIBILITY to TargetSpec(
            className = "Lappk;", methodName = "k",
            methodDescriptor = "(Lgtij;)Ljava/lang/Object;",
            fieldName = "x", fieldType = "Z",
            anchorStrings = listOf(
                "Robin eligibility : is disallowed on Work profile",
                "Robin eligibility : Work profile is allowed."
            ),
            expectedMatches = 1,
            integers = mapOf("errorCode" to 19),
            description = "Replace IGET_BOOLEAN with same-width const/16 true; retain other eligibility checks."
        ),
        HookId.MICROG_RUNTIME_PERMISSIONS to TargetSpec(
            className = "Lcom/google/android/apps/search/assistant/surfaces/voice/robin/main/MainActivity;",
            methodName = "onCreate", methodDescriptor = "(Landroid/os/Bundle;)V",
            fieldName = "o", fieldType = "Z", expectedMatches = 1,
            integers = mapOf(
                "minRegisters" to 11, "maxRegisters" to 17, "observedRegisters" to 13,
                "thisParameterOffset" to 2, "scratchArray" to 6, "scratchIndex" to 7, "scratchString" to 8
            ),
            description = "Insert after final IPUT_BOOLEAN o:Z while p0 is Activity, before trace cleanup. Never insert at return."
        ),
        HookId.PROCESS_NAME_REDIRECT to TargetSpec(
            className = "Leacx;", methodName = "b", methodDescriptor = "()Ljava/lang/String;",
            anchorStrings = listOf("com.google.android.googlequicksearchbox:googleapp"),
            expectedMatches = 2,
            description = "Two provider return sites; strip .morphe only for the compiled Dagger process-name switch."
        ),
        HookId.MAIN_PROCESS_CHECK to TargetSpec(
            className = "Leact;", methodName = "b", methodDescriptor = "()Z",
            anchorStrings = listOf("More than 1 custom main process specified"),
            expectedMatches = 1,
            description = "Anchor is in eact.a; patch provider call inside eact.b to Application.getProcessName."
        ),
        HookId.GMS_SIGNATURE_BYPASS to TargetSpec(
            className = "Lcwfs;", methodName = "b", methodDescriptor = "(Landroid/content/Context;I)I",
            anchorStrings = listOf(
                " requires Google Play services, but their signature is invalid.",
                "The Google Play services resources were not found. Check your project configuration to ensure that the resources are included.",
                " requires Google Play services, but they are missing."
            ),
            expectedMatches = 1
        ),
        HookId.GMS_CERTIFICATE_VERIFIER to TargetSpec(
            className = "Lcwft;",
            anchorStrings = listOf("Unable to obtain package certificate history."),
            methodSignatures = listOf("b(Ljava/lang/String;)Z", "c(I)Z", "d(Landroid/content/pm/PackageInfo;Z)Z"),
            expectedMatches = 3
        ),
        HookId.GMS_CORE_REDIRECT to TargetSpec(
            anchorStrings = listOf("com.google.android.gms"),
            values = mapOf("originalGoogleSha1" to "38918a453d07199354f8b19af05ec6562ced5788"),
            description = "microG 7.0.0 app.revanced.android.gms; retain Binder service actions, redirect UI actions. Shared mappings: GmsConstants.kt."
        ),
        HookId.PACKAGE_CLONE_REDIRECT to TargetSpec(
            anchorStrings = listOf("com.google.android.googlequicksearchbox"),
            description = "Observed 156 exact-package substitutions across 144 classes; count can depend on other enabled patches."
        ),
        HookId.SPLIT_RESTRICTION_REMOVAL to TargetSpec(description = "Remove manifest split requirements; resource split still needs package rename/signing."),
        HookId.APP_LABEL_UPDATE to TargetSpec(description = "Google (Morphe)"),
        HookId.GEMINI_HAPTICS to TargetSpec(
            className = "Lbpot;", methodName = "r",
            methodDescriptor = "(Landroidx/preference/PreferenceScreen;Ljava/lang/String;Lbpow;Ljava/util/Locale;Ljava/util/List;Lataw;Laulg;Lgtij;)Ljava/lang/Object;",
            anchorStrings = listOf("RobinSettingsPreferenceFragment: Interrupt Live responses switch listener"),
            methodSignatures = listOf(
                "Lblgb;->a(Ljava/lang/Object;)Ljava/lang/Object;",
                "Lblhk;->a(Ljava/lang/Object;)Ljava/lang/Object;",
                "Lbles;->a(Lbleo;)V",
                "Lblig;->onScroll(Landroid/view/MotionEvent;Landroid/view/MotionEvent;FF)Z",
                "Lblii;->c(Landroid/view/View;Z)V",
                "Lbhjl;->h(Lbhjv;Landroid/graphics/Point;Lgtks;Lavug;)Z",
                "Lbpjt;->invokeSuspend(Ljava/lang/Object;)Ljava/lang/Object;",
                // Guided prompt interactions.
                "Lbpgr;->invoke()Ljava/lang/Object;",
                "Lbpgz;->invokeSuspend(Ljava/lang/Object;)Ljava/lang/Object;",
                "Lbpgd;->invoke()Ljava/lang/Object;",
                "Lbpig;->a(Ljava/lang/Object;)Ljava/lang/Object;",
                "Lbpij;->invoke(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;",
                "Lbpiv;->invoke()Ljava/lang/Object;"
            ),
            expectedMatches = 23,
            integers = mapOf("settingsRegisters" to 33, "screenParameter" to 1),
            values = mapOf("findPreference" to "ah", "setKey" to "I", "setTitle" to "M",
                "addPreference" to "ae", "listenerField" to "n", "persistentField" to "w", "setChecked" to "j"),
            description = "Add the Gemini vibration switch and gate verified Gemini view feedback."
        ),
        HookId.GEMINI_HAPTICS_VIBRATOR to TargetSpec(
            anchorStrings = listOf("Ma-HapticsPlayer-Impl", "Playing haptic feedback"),
            methodSignatures = listOf(
                "Lasko;->invokeSuspend(Ljava/lang/Object;)Ljava/lang/Object;",
                "Lbgas;->invokeSuspend(Ljava/lang/Object;)Ljava/lang/Object;",
                "Lbgav;->invokeSuspend(Ljava/lang/Object;)Ljava/lang/Object;",
                "Latnk;->b(Lgtij;)Ljava/lang/Object;"
            ),
            values = mapOf("vibrateReference" to
                "Lbq\$\$ExternalSyntheticApiModelOutline1;->m(Landroid/os/Vibrator;Landroid/os/VibrationEffect;)V"),
            expectedMatches = 4,
            description = "Gate the chat waveform player plus Live and Gemini feedback-report cues."
        ),
        HookId.ACCOUNT_SWITCH_LOCK_BYPASS to TargetSpec(
            enabled = false, anchorStrings = listOf("Acquired account-switch Mutex."),
            description = "Historical rejected approach. Do not enable; normal account synchronization is required."
        ),
        HookId.ACCOUNT_SYNC_LOOP_FIX to TargetSpec(
            enabled = false, anchorStrings = listOf("Binding to service"),
            description = "Historical rejected Binder-success spoof; caused hangs."
        ),
        HookId.ACCOUNT_CONVERT_FALLBACK to TargetSpec(
            enabled = false, className = "Lfyca;",
            anchorStrings = listOf("Found google email address as the old primary email address", "Failed to convert AGSA account name to account id."),
            description = "Historical unverified helper name. Fixed AccountId=1 broke token acquisition; never use for a new version."
        )
    )
)
