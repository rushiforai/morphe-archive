package app.morphe.patches.google.common.versions

import app.morphe.patches.google.common.AppVersionProfile
import app.morphe.patches.google.common.HookId
import app.morphe.patches.google.conversation.conversationUpdateTarget
import app.morphe.patches.google.common.TargetSpec

/** Verified against these exact inputs. Retain this file when adding another version. */
val google177217 = AppVersionProfile(
    appName = "Google App (AGSA)",
    packageName = "com.google.android.googlequicksearchbox",
    versionName = "17.72.17.ve.arm64",
    versionCode = "301831138",
    minSdk = 30,
    inputSha256 = mapOf(
        "google-base.apk" to "0ecc808f0d4b842f2466e81dfe22a5f1d4ac3ffb66b09d9b7ab204d647711252",
        "google-xxhdpi.apk" to "b886739754516ef87811a16561fb5494e3fec2f087aa21ac93d54d7dafdcbf7d"
    ),
    validation = listOf(
        "2026-11-10: extracted installed original APK; DEX target inspection completed",
        "2026-11-10: APK/DEX/MPP verification completed; Secure Folder send/response confirmation pending",
        "2026-11-12: API36 emulator shell UID2000: original Google coexistence, Lens permission-gate before/after and clone launcher routing verified; no account/chat test",
        "2026-11-12: actual APK first-call/cached/seeded process-name paths verified; old widget receiver DI crash reproduced and fixed"
    ),
    hooks = mapOf(
        HookId.GEMINI_DRIVE_SELECTION to driveTarget("Ldsaz;"),
        HookId.GEMINI_LOCATION_FALLBACK to TargetSpec(
            className = "Laoec;", methodName = "b",
            methodDescriptor = "(Lhiiq;)Ljava/lang/Object;", fieldName = "a", fieldType = "Landroid/content/Context;",
            values = mapOf(
                "locationCall" to "Lfbfz;->b(Lfbzj;ILcom/google/android/gms/location/CurrentLocationRequest;)Lcom/google/common/util/concurrent/ListenableFuture;",
                "exception" to "Ldgpm;", "exceptionStatus" to "a",
                "statusCode" to "f"
            ),
            description = "Recover only when the fresh location API is unavailable."
        ),
        HookId.GEMINI_ASSISTANT_ACTIVATION to assistantOverlayTarget("Lakor;", "Lakos;"),
        HookId.GEMINI_MODEL_POLICY to modelPolicyTarget(
            "Lamgw;", "Lamfq;->s:Lggll;", "Lamfq;->e:Lgtqj;",
            "Lgfvr;->o:Lgtqj;", "Lgfvr;->i:Z"
        ),
        HookId.GEMINI_NATIVE_UI to TargetSpec(
            expectedMatches = 36,
            values = mapOf(
                "45748996" to "Lxbn;->kG()Z",
                "45753285" to "Lxbn;->kT()Z",
                "45711848" to "Lxbn;->kH()Z",
                "45716822" to "Lxaq;->iv()Z",
                "45752743" to "Lheua;->e()Z",
                "45755069" to "Lxbn;->kO()Z",
                "45755070" to "Lxbn;->kN()Z",
                "45755071" to "Lxbn;->kP()Z",
                "45756089" to "Lxbn;->jN()Z",
                "45770026" to "Lxbn;->iJ()Z",
                "45773888" to "Lxbn;->kV()Z",
                "45778998" to "Lxbm;->bW()Z",
                "45782579" to "Lxbm;->bY()Z",
                "45795017" to "Lxbh;->kH()Z",
                "45800160" to "Lxaq;->hn()Z",
                "45806255" to "Lhetv;->r(Lwza;)Z",
                "45806438" to "Lxbh;->eS()Z",
                "45806994" to "Lxbh;->dQ()Z",
                "45807599" to "Lxaq;->jh()Z",
                "45808993" to "Lxep;->l()Lbtrj;",
                "45819415" to "Lxbn;->hN()Z",
                "45823444" to "Lxbn;->jB()Z",
                "45824422" to "Lheua;->aQ()Z",
                "45828457" to "Lheua;->W()Z",
                "45827031" to "Lxbh;->kO()Z",
                "45832874" to "Lxbm;->ca()Z",
                "45835592" to "Lheua;->aB()Z",
                "45843081" to "Lxbh;->iW()Z",
                "45848502" to "Lhetv;->bi(Lwza;)Z",
                "45849198" to "Lhetv;->bh(Lwza;)Z",
                "45849928" to "Lxaq;->iU()Z",
                "45850339" to "Lxbh;->kK()Z",
                "45851158" to "Lxbn;->lN()Z",
                "45851975" to "Lxaq;->jg()Z",
                "45857032" to "Lxbn;->jS()Z",
                "45858069" to "Lxbn;->lO()Z",
            ),
            description = "Observed native Gemini presentation flags and exact DEX readers."
        ),
        HookId.GEMINI_MANAGED_PROFILE_GATE to TargetSpec(
            className = "Lakly;", methodName = "b", methodDescriptor = "()Z",
            anchorStrings = listOf("#FCF: Managed profile check status : %s"),
            expectedMatches = 1, description = "App-local Gemini managed-profile gate."
        ),
        HookId.GEMINI_TASK_HISTORY to TargetSpec(
            className = "Laqar;", methodName = "g",
            methodDescriptor = "(Ljava/lang/String;Laqkz;Laqbi;Lgrku;Lhiiq;)Ljava/lang/Object;",
            anchorStrings = listOf("Fetching NonPinned conversations because Pinned request"),
            methodSignatures = listOf("Laqar;->e(Laqcg;Laqkz;ZLaqbi;Lgrku;Lhiiq;)Ljava/lang/Object;"),
            expectedMatches = 2,
            values = mapOf(
                "suspendedClass" to "Lhija;",
                "suspendedField" to "a",
                "serviceField" to "c",
                "serviceClass" to "Lauji;",
                "goalsMethod" to "cl",
                "combinedHistoryField" to "h",
                "historyPageClass" to "Lapzz;",
                "rowsField" to "a",
                "chatTokenField" to "b",
                "chatTokenClass" to "Laqcg;",
                "goalsPageClass" to "Lgfgm;",
                "goalsField" to "b",
                "goalsTokenField" to "c",
                "goalConversationsField" to "h",
                "goalConversationIdField" to "d",
                "threadIdField" to "e",
                "goalStatusField" to "d",
                "goalCreatedField" to "f",
                "goalUpdatedField" to "g",
                "goalSeenField" to "j",
                "threadClass" to "Lgfnf;",
                "threadDefaultField" to "a",
                "goalTitleField" to "e",
                "goalPinnedField" to "k",
                "failureClass" to "Lhifd;",
                "failureField" to "a",
                "threadTitleField" to "f",
                "threadPinnedField" to "g",
                "threadTimeField" to "h",
                "threadUnreadField" to "j",
                "threadAgentField" to "p",
                "threadStateField" to "s",
                "unreadClass" to "Lggrx;",
                "unreadDefaultField" to "a",
                "unreadPresenceField" to "b",
                "unreadCountField" to "c",
                "threadPresenceField" to "b",
                "timestampSecondsField" to "b",
                "timestampNanosField" to "c",
            ),
            description = "Merge Task conversations through the signed-in account’s native list request."
        ),
        HookId.GEMINI_ACCOUNT_AVATAR to avatarTarget(
            "Layfn;", "a", "b", "Layfo;",
            "Leilh;->j(Leilb;Ljava/lang/String;I)Lgmoz;",
            "Leilh;->d:Leima;", "Leilh;->b:Leikm;"
        ),
        HookId.GEMINI_PRIMARY_LOCALE to primaryLocaleTarget("Lapmw;", "d", "(Ljava/util/Locale;Lhiiq;)Ljava/lang/Object;", "e", "f"),
        HookId.GEMINI_TASK_SWITCH to taskSwitchTarget("Lheua;->bE()Z", 4),
        HookId.CONVERSATION_UPDATE_WARNING to conversationUpdateTarget(
            "Latze;", "Lhggx;", "Lgffq;", "Lgfeh;", "Lghto;",
            listOf("Laopx;", "Laoss;")
        ),
        HookId.DEVICE_COMPLIANCE_FEATURE to TargetSpec(
            className = "Lduhm;", methodName = "a", methodDescriptor = "(Lhikx;Lhikx;)V",
            anchorStrings = listOf("Checking for device compliance...", "Feature is disabled!"), expectedMatches = 1,
            description = "Select existing feature-disabled path, including native component-reset recovery. Server integrity state unchanged."
        ),
        HookId.DEVICE_COMPLIANCE_REDIRECT to TargetSpec(
            className = "Lduhk;", methodName = "invoke", methodDescriptor = "()Ljava/lang/Object;",
            anchorStrings = listOf("Redirecting to UncertifiedDeviceActivity."), expectedMatches = 1,
            description = "Skip only the local warning-launch branch; does not certify the device or change server integrity results."
        ),
        HookId.WORK_PROFILE_BYPASS to TargetSpec(
            className = "Lajiy;", methodName = "t",
            methodDescriptor = "(Lcom/google/apps/tiktok/account/AccountId;Lhiiq;)Ljava/lang/Object;",
            anchorStrings = listOf(
                "Trampolining to web app for work profile. %s",
                "Skipping trampoline to web app for work profile."
            ),
            expectedMatches = 1,
            integers = mapOf("lookback" to 60, "branchIndex" to 146, "branchRegister" to 14, "branchTargetCodeUnit" to 392, "observedRegisters" to 15),
            description = "Only the trampoline anchor remains. IF_EQZ v14 at code unit 264 jumps to 392; nearest IF_EQZ v2 is a nullable Boolean check and MUST NOT be patched. Secondary skip anchor is absent."
        ),
        HookId.WORK_PROFILE_ELIGIBILITY to TargetSpec(
            className = "Laqvf;", methodName = "k",
            methodDescriptor = "(Lhiiq;)Ljava/lang/Object;",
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
                "minRegisters" to 23, "maxRegisters" to 23, "observedRegisters" to 23,
                "activityAlias" to 0,
                "thisParameterOffset" to 2, "scratchArray" to 6, "scratchIndex" to 7, "scratchString" to 8
            ),
            description = "Insert after final IPUT_BOOLEAN o:Z (code unit 811); v0 aliases Activity. v3/v19 remain live for cleanup, scratch v6/v7/v8 are dead."
        ),
        HookId.PROCESS_NAME_REDIRECT to TargetSpec(
            className = "Lekjg;", methodName = "b", methodDescriptor = "()Ljava/lang/String;",
            anchorStrings = listOf("com.google.android.googlequicksearchbox:googleapp"),
            expectedMatches = 1,
            description = "One provider return site; strip .morphe only for the compiled Dagger process-name switch."
        ),
        HookId.MAIN_PROCESS_CHECK to TargetSpec(
            className = "Lekjc;", methodName = "b", methodDescriptor = "()Z",
            anchorStrings = listOf("More than 1 custom main process specified"),
            expectedMatches = 1,
            description = "Anchor is in eipj.a; patch provider call inside eipj.b to Application.getProcessName."
        ),
        HookId.GMS_SIGNATURE_BYPASS to TargetSpec(
            className = "Ldgov;", methodName = "b", methodDescriptor = "(Landroid/content/Context;I)I",
            anchorStrings = listOf(
                " requires Google Play services, but their signature is invalid.",
                "The Google Play services resources were not found. Check your project configuration to ensure that the resources are included.",
                " requires Google Play services, but they are missing."
            ),
            expectedMatches = 1
        ),
        HookId.GMS_CERTIFICATE_VERIFIER to TargetSpec(
            className = "Ldgow;",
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
            className = "Lbyco;", methodName = "l",
            methodDescriptor = "(Laxbh;Landroidx/preference/PreferenceScreen;Lhiiq;)Ljava/lang/Object;",
            anchorStrings = listOf("RobinSettingsPreferenceFragment: report problem feedback tap listener"),
            methodSignatures = listOf(
                "Lbspb;->a(Ljava/lang/Object;)Ljava/lang/Object;",
                "Lbsqz;->a(Ljava/lang/Object;)Ljava/lang/Object;",
                "Lbsoj;->a(Lbsob;)V",
                "Lbsrw;->onScroll(Landroid/view/MotionEvent;Landroid/view/MotionEvent;FF)Z",
                "Lbsry;->c(Landroid/view/View;Z)V",
                "Lbxru;->invokeSuspend(Ljava/lang/Object;)Ljava/lang/Object;",
                "Lbsym;->onScroll(Landroid/view/MotionEvent;Landroid/view/MotionEvent;FF)Z",
                "Lbnsq;->i(Lbntb;Landroid/graphics/Point;Lhikx;Layqg;Lbhvo;)Z",
                "Lcom/google/android/apps/search/assistant/surfaces/voice/robin/ui/extensions/mediagen/editor/ui/views/EditorCanvasView;->f(Lcom/google/android/apps/search/assistant/surfaces/voice/robin/ui/extensions/mediagen/editor/ui/views/EditorCanvasView;)Lhifr;",
                // Guided prompt interactions.
                "Lbxoe;->invokeSuspend(Ljava/lang/Object;)Ljava/lang/Object;",
                "Lbxoi;->invoke()Ljava/lang/Object;",
                "Lbxoq;->invokeSuspend(Ljava/lang/Object;)Ljava/lang/Object;",
                "Lbxox;->invoke()Ljava/lang/Object;",
                "Lbxpx;->a(Ljava/lang/Object;)Ljava/lang/Object;",
                "Lbxpz;->a(Ljava/lang/Object;)Ljava/lang/Object;",
                "Lbxqa;->invoke(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;",
                "Lbxqj;->invoke()Ljava/lang/Object;"
            ),
            expectedMatches = 28,
            integers = mapOf("settingsRegisters" to 21, "screenParameter" to 2),
            values = mapOf("findPreference" to "ah", "setKey" to "I", "setTitle" to "M",
                "addPreference" to "ae", "listenerField" to "n", "persistentField" to "w", "setChecked" to "j"),
            description = "Gate Gemini view feedback from floaty controls, image tools and other verified Gemini surfaces."
        ),
        HookId.GEMINI_HAPTICS_VIBRATOR to TargetSpec(
            anchorStrings = listOf("Ma-HapticsPlayer-Impl", "Playing haptic feedback"),
            methodSignatures = listOf(
                "Laupl;->invokeSuspend(Ljava/lang/Object;)Ljava/lang/Object;",
                "Lblsj;->invokeSuspend(Ljava/lang/Object;)Ljava/lang/Object;",
                "Lblsm;->invokeSuspend(Ljava/lang/Object;)Ljava/lang/Object;",
                "Lavwy;->b(Lavwo;Lhiiq;)Ljava/lang/Object;"
            ),
            values = mapOf("vibrateReference" to
                "Lbv\$\$ExternalSyntheticApiModelOutline0;->m(Landroid/os/Vibrator;Landroid/os/VibrationEffect;)V"),
            expectedMatches = 4,
            description = "Gate the chat waveform player plus Live and Gemini feedback-report cues."
        ),
        HookId.GEMINI_HAPTICS_COMPOSE to TargetSpec(
            className = "Lbxzb;", methodName = "onCreateView",
            methodDescriptor = "(Landroid/view/LayoutInflater;Landroid/view/ViewGroup;Landroid/os/Bundle;)Landroid/view/View;",
            integers = mapOf("registers" to 11, "viewRegister" to 7, "titleRegister" to 9,
                "geminiSettingsTitle" to 0x7f151ea4, "settingsTitle" to 0x7f151eb1),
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
