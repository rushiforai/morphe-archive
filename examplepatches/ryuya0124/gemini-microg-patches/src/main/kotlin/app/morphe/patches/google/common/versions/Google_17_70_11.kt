package app.morphe.patches.google.common.versions

import app.morphe.patches.google.common.AppVersionProfile
import app.morphe.patches.google.common.HookId
import app.morphe.patches.google.conversation.conversationUpdateTarget
import app.morphe.patches.google.common.TargetSpec

/** Verified against these exact inputs. Retain this file when adding another version. */
val google177011 = AppVersionProfile(
    appName = "Google App (AGSA)",
    packageName = "com.google.android.googlequicksearchbox",
    versionName = "17.70.11.ve.arm64",
    versionCode = "301827586",
    inputSha256 = mapOf(
        "google-base.apk" to "ec15d85090987176706d49abab58d5296ffd240658dd1e27220316ae6f31c379",
        "google-xxhdpi.apk" to "1e1f2c2e4ebd2d41760b057c7bc399a05a9a2471b6cf80254f4f98262d3d4035"
    ),
    validation = listOf(
        "2026-11-03: extracted installed original APK from SM-S948Q; DEX targets inspected",
        "2026-11-03: new signing key, user 150 reinstall succeeded; local feature-disabled path restored components; user then confirmed chat send/response. Force-stop/reboot not re-tested."
    ),
    hooks = mapOf(
        HookId.GEMINI_LOCATION_FALLBACK to TargetSpec(
            className = "Laoel;", methodName = "b",
            methodDescriptor = "(Lhgnc;)Ljava/lang/Object;", fieldName = "a", fieldType = "Landroid/content/Context;",
            values = mapOf(
                "locationCall" to "Lezki;->b(Lfadm;ILcom/google/android/gms/location/CurrentLocationRequest;)Lcom/google/common/util/concurrent/ListenableFuture;",
                "exception" to "Ldfcr;", "exceptionStatus" to "a",
                "statusCode" to "f"
            ),
            description = "Recover only when the fresh location API is unavailable."
        ),
        HookId.GEMINI_NATIVE_UI to TargetSpec(
            expectedMatches = 27,
            values = mapOf(
                "45748996" to "Lwzz;->kw()Z",
                "45753285" to "Lwzz;->kL()Z",
                "45755070" to "Lwzz;->kC()Z",
                "45755071" to "Lwzz;->kF()Z",
                "45756089" to "Lwzz;->jB()Z",
                "45770026" to "Lhcyj;->e()Z",
                "45773888" to "Lwzz;->kN()Z",
                "45778998" to "Lwzt;->ld()Z",
                "45782579" to "Lwzt;->le()Z",
                "45795017" to "Lwzt;->kD()Z",
                "45806438" to "Lwzt;->eX()Z",
                "45806994" to "Lwzt;->lu()Z",
                "45807599" to "Lwzb;->jB()Z",
                "45819415" to "Lwzz;->hC()Z",
                "45823444" to "Lwzz;->jp()Z",
                "45824422" to "Lhcwq;->d()Z",
                "45828457" to "Lhcyj;->V()Z",
                "45832874" to "Lwzt;->lg()Z",
                "45835592" to "Lwzx;->k()Ljava/lang/Object;",
                "45843081" to "Lwzt;->jy()Z",
                "45848502" to "Lhcyd;->bl(Lwxk;)Z",
                "45849198" to "Lhcyd;->bk(Lwxk;)Z",
                "45849928" to "Lwzb;->jt()Z",
                "45850339" to "Lwzt;->kF()Z",
                "45851158" to "Lwzz;->lD()Z",
                "45857032" to "Lwzz;->jG()Z",
                "45858069" to "Lhcyj;->d()Z",
            ),
            description = "Observed native Gemini presentation flags and exact DEX readers."
        ),
        HookId.GEMINI_MANAGED_PROFILE_GATE to TargetSpec(
            className = "Laklg;", methodName = "b", methodDescriptor = "()Z",
            anchorStrings = listOf("#FCF: Managed profile check status : %s"),
            expectedMatches = 1, enabled = false,
            description = "The managed-profile method is known, but this input has only a previously cloned verification APK. Verify a stock input before enabling this patch."
        ),
        HookId.GEMINI_TASK_HISTORY to TargetSpec(
            className = "Lapzn;", methodName = "g",
            methodDescriptor = "(Ljava/lang/String;Laqjq;Laqae;Lgpqv;Lhgnc;)Ljava/lang/Object;",
            anchorStrings = listOf("Fetching NonPinned conversations because Pinned request"),
            methodSignatures = listOf("Lapzn;->e(Laqaz;Laqjq;ZLaqae;Lgpqv;Lhgnc;)Ljava/lang/Object;"),
            expectedMatches = 2,
            values = mapOf(
                "suspendedClass" to "Lhgnm;",
                "suspendedField" to "a",
                "serviceField" to "c",
                "serviceClass" to "Laugo;",
                "goalsMethod" to "morpheListTaskGoals",
                "olderGoalsAdapter" to "Laugo;",
                "olderGoalsMethod" to "Laugo;->ch(ILjava/lang/String;ILjava/lang/String;Ljava/lang/String;Lbaks;)Ljava/lang/Object;",
                "olderGoalsDispatch" to "Laugo;->cw(Laugo;Ljava/lang/String;Lj\$/time/Duration;Ljava/lang/String;Lgeyh;Lkotlin/jvm/functions/Function1;Lauff;Lhgnc;I)Ljava/lang/Object;",
                "historyPageClass" to "Lapyw;",
                "rowsField" to "a",
                "chatTokenField" to "b",
                "chatTokenClass" to "Laqaz;",
                "goalsPageClass" to "Lgdha;",
                "goalsField" to "b",
                "goalsTokenField" to "c",
                "goalConversationsField" to "h",
                "goalConversationIdField" to "d",
                "threadIdField" to "e",
                "goalStatusField" to "d",
                "goalCreatedField" to "f",
                "goalUpdatedField" to "g",
                "goalSeenField" to "j",
                "threadClass" to "Lgdnt;",
                "threadDefaultField" to "a",
                "goalTitleField" to "e",
                "goalPinnedField" to "k",
                "failureClass" to "Lhgjq;",
                "failureField" to "a",
                "threadTitleField" to "f",
                "threadPinnedField" to "g",
                "threadTimeField" to "h",
                "threadUnreadField" to "j",
                "threadAgentField" to "p",
                "threadStateField" to "s",
                "unreadClass" to "Lgeyj;",
                "unreadDefaultField" to "a",
                "unreadPresenceField" to "b",
                "unreadCountField" to "c",
                "threadPresenceField" to "b",
                "timestampSecondsField" to "b",
                "timestampNanosField" to "c",
            ),
            description = "Merge Task conversations using the native account-scoped dispatcher and its continuation interface."
        ),
        HookId.GEMINI_TASK_SWITCH to TargetSpec(
            className = "Lbdnk;", methodName = "P",
            methodDescriptor = "()V", fieldName = "k", fieldType = "Z",
            values = mapOf("controller" to "Lbdrx;"),
            description = "Select native rendering for the Chat / Task switch."
        ),
        HookId.CONVERSATION_UPDATE_WARNING to conversationUpdateTarget(
            "Latvf;", "Lheli;", "Lgdge;", "Lgdev;", "Lgfzn;",
            listOf("Laopg;", "Laory;")
        ),
        HookId.DEVICE_COMPLIANCE_FEATURE to TargetSpec(
            className = "Ldsvb;", methodName = "a", methodDescriptor = "(Lhgpk;Lhgpk;)V",
            anchorStrings = listOf("Checking for device compliance...", "Feature is disabled!"), expectedMatches = 1,
            description = "Select existing feature-disabled path, including native component-reset recovery. Server integrity state unchanged."
        ),
        HookId.DEVICE_COMPLIANCE_REDIRECT to TargetSpec(
            className = "Ldsuz;", methodName = "invoke", methodDescriptor = "()Ljava/lang/Object;",
            anchorStrings = listOf("Redirecting to UncertifiedDeviceActivity."), expectedMatches = 1,
            description = "Skip only the local warning-launch branch; does not certify the device or change server integrity results."
        ),
        HookId.WORK_PROFILE_BYPASS to TargetSpec(
            className = "Lajis;", methodName = "t",
            methodDescriptor = "(Lcom/google/apps/tiktok/account/AccountId;Lhgnc;)Ljava/lang/Object;",
            anchorStrings = listOf(
                "Trampolining to web app for work profile. %s",
                "Skipping trampoline to web app for work profile."
            ),
            expectedMatches = 1,
            integers = mapOf("lookback" to 60, "observedRegisters" to 14),
            description = "Only the trampoline anchor remains. IF_EQZ v13 at code unit 214 jumps past the web redirect to 305. Secondary skip anchor is absent."
        ),
        HookId.WORK_PROFILE_ELIGIBILITY to TargetSpec(
            className = "Laqtv;", methodName = "k",
            methodDescriptor = "(Lhgnc;)Ljava/lang/Object;",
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
                "minRegisters" to 22, "maxRegisters" to 22, "observedRegisters" to 22,
                "activityAlias" to 0,
                "thisParameterOffset" to 2, "scratchArray" to 6, "scratchIndex" to 7, "scratchString" to 8
            ),
            description = "Insert after final IPUT_BOOLEAN o:Z (code unit 482); v0 aliases Activity. v3/v19 remain live for cleanup, scratch v6/v7/v8 are dead."
        ),
        HookId.PROCESS_NAME_REDIRECT to TargetSpec(
            className = "Leipn;", methodName = "b", methodDescriptor = "()Ljava/lang/String;",
            anchorStrings = listOf("com.google.android.googlequicksearchbox:googleapp"),
            expectedMatches = 1,
            description = "One provider return site; strip .morphe only for the compiled Dagger process-name switch."
        ),
        HookId.MAIN_PROCESS_CHECK to TargetSpec(
            className = "Leipj;", methodName = "b", methodDescriptor = "()Z",
            anchorStrings = listOf("More than 1 custom main process specified"),
            expectedMatches = 1,
            description = "Anchor is in eipj.a; patch provider call inside eipj.b to Application.getProcessName."
        ),
        HookId.GMS_SIGNATURE_BYPASS to TargetSpec(
            className = "Ldfca;", methodName = "b", methodDescriptor = "(Landroid/content/Context;I)I",
            anchorStrings = listOf(
                " requires Google Play services, but their signature is invalid.",
                "The Google Play services resources were not found. Check your project configuration to ensure that the resources are included.",
                " requires Google Play services, but they are missing."
            ),
            expectedMatches = 1
        ),
        HookId.GMS_CERTIFICATE_VERIFIER to TargetSpec(
            className = "Ldfcb;",
            anchorStrings = listOf("Unable to obtain package certificate history."),
            methodSignatures = listOf("b(Ljava/lang/String;)Z", "c(I)Z", "d(Landroid/content/pm/PackageInfo;Z)Z"),
            expectedMatches = 3
        ),
        HookId.GMS_CORE_REDIRECT to TargetSpec(
            anchorStrings = listOf("com.google.android.gms"),
            values = mapOf("originalGoogleSha1" to "38918a453d07199354f8b19af05ec6562ced5788"),
            description = "microG 7.3.0 app.revanced.android.gms; retain Binder service actions, redirect UI actions. Shared mappings: GmsConstants.kt."
        ),
        HookId.PACKAGE_CLONE_REDIRECT to TargetSpec(
            anchorStrings = listOf("com.google.android.googlequicksearchbox"),
            description = "Observed 156 exact-package substitutions across 144 classes; count can depend on other enabled patches."
        ),
        HookId.SPLIT_RESTRICTION_REMOVAL to TargetSpec(description = "Remove manifest split requirements; resource split still needs package rename/signing."),
        HookId.APP_LABEL_UPDATE to TargetSpec(description = "Google (Morphe)"),
        HookId.GEMINI_HAPTICS to TargetSpec(
            className = "Lbxle;", methodName = "v",
            methodDescriptor = "(Landroidx/preference/PreferenceScreen;Ljava/lang/String;Lbxlh;Ljava/util/Locale;Ljava/util/List;Lavch;Lawul;Ljava/lang/String;Lawuw;Lhgnc;)Ljava/lang/Object;",
            anchorStrings = listOf("RobinSettingsPreferenceFragment: notifications tap listener"),
            methodSignatures = listOf(
                "Lbsac;->a(Ljava/lang/Object;)Ljava/lang/Object;",
                "Lbsca;->a(Ljava/lang/Object;)Ljava/lang/Object;",
                "Lbrzk;->a(Lbrzc;)V",
                "Lbscx;->onScroll(Landroid/view/MotionEvent;Landroid/view/MotionEvent;FF)Z",
                "Lbscz;->c(Landroid/view/View;Z)V",
                "Lbsjn;->onScroll(Landroid/view/MotionEvent;Landroid/view/MotionEvent;FF)Z",
                "Lbnek;->i(Lbneu;Landroid/graphics/Point;Lhgpk;Layii;Lbhhv;)Z",
                "Lcom/google/android/apps/search/assistant/surfaces/voice/robin/ui/extensions/mediagen/editor/ui/views/EditorCanvasView;->f(Lcom/google/android/apps/search/assistant/surfaces/voice/robin/ui/extensions/mediagen/editor/ui/views/EditorCanvasView;)Lhgke;",
                "Lbxas;->invokeSuspend(Ljava/lang/Object;)Ljava/lang/Object;",
                // Guided prompt interactions.
                "Lbwxd;->invokeSuspend(Ljava/lang/Object;)Ljava/lang/Object;",
                "Lbwxh;->invoke()Ljava/lang/Object;",
                "Lbwxp;->invokeSuspend(Ljava/lang/Object;)Ljava/lang/Object;",
                "Lbwxw;->invoke()Ljava/lang/Object;",
                "Lbwyx;->a(Ljava/lang/Object;)Ljava/lang/Object;",
                "Lbwyz;->a(Ljava/lang/Object;)Ljava/lang/Object;",
                "Lbwza;->invoke(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;",
                "Lbwzk;->invoke()Ljava/lang/Object;"
            ),
            expectedMatches = 28,
            integers = mapOf("settingsRegisters" to 30, "screenParameter" to 1),
            values = mapOf("findPreference" to "ah", "setKey" to "I", "setTitle" to "M",
                "addPreference" to "ae", "listenerField" to "n", "persistentField" to "w", "setChecked" to "j"),
            description = "Add the Gemini vibration switch and gate verified Gemini view feedback."
        ),
        HookId.GEMINI_HAPTICS_VIBRATOR to TargetSpec(
            anchorStrings = listOf("Ma-HapticsPlayer-Impl", "Playing haptic feedback"),
            methodSignatures = listOf(
                "Lauin;->invokeSuspend(Ljava/lang/Object;)Ljava/lang/Object;",
                "Lblcx;->invokeSuspend(Ljava/lang/Object;)Ljava/lang/Object;",
                "Lblda;->invokeSuspend(Ljava/lang/Object;)Ljava/lang/Object;",
                "Lavqw;->b(Lavqm;Lhgnc;)Ljava/lang/Object;"
            ),
            values = mapOf("vibrateReference" to
                "Lbv\$\$ExternalSyntheticApiModelOutline0;->m(Landroid/os/Vibrator;Landroid/os/VibrationEffect;)V"),
            expectedMatches = 4,
            description = "Gate the chat waveform player plus Live and Gemini feedback-report cues."
        ),
        HookId.GEMINI_HAPTICS_COMPOSE to TargetSpec(
            className = "Lbxhu;", methodName = "onCreateView",
            methodDescriptor = "(Landroid/view/LayoutInflater;Landroid/view/ViewGroup;Landroid/os/Bundle;)Landroid/view/View;",
            integers = mapOf("registers" to 11, "viewRegister" to 7, "titleRegister" to 9,
                "geminiSettingsTitle" to 0x7f151e35, "settingsTitle" to 0x7f151e42),
            description = "Add the switch when the Compose fragment renders the main settings page."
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
