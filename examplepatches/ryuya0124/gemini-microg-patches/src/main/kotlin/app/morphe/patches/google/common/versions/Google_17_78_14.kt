package app.morphe.patches.google.common.versions

import app.morphe.patches.google.common.HookId
import app.morphe.patches.google.conversation.conversationUpdateTarget
import app.morphe.patches.google.common.TargetSpec

internal val groupedHapticsSettings = TargetSpec(
    className = "Lcbwf;",
    methodName = "invokeSuspend",
    methodDescriptor = "(Ljava/lang/Object;)Ljava/lang/Object;",
    anchorStrings = listOf("RobinSettingsPreferenceFragment: notifications tap listener"),
    description = "Add both vibration switches to the Preferences section of the grouped Compose settings home."
)

private val previous = google177620.hooks

val google177814 = google177620.copy(
    versionName = "17.78.14.ve.arm64",
    versionCode = "301841514",
    inputSha256 = mapOf("google-base.apk" to "f000dcd91d81a448904c0284f985b443e05f34d4f96aecb8d5f3cb6d81f121de"),
    validation = listOf(
        "2026-11-26: Google-signed nodpi standalone APK, minSdk 30; DexKit candidates checked against DEX",
        "2026-11-26: default MPP applied; clone contract and haptic call sites verified",
        "2026-11-26: API 31 and 37 emulators accepted an in-place update and retained the disabled haptic setting",
        "2026-11-26: both emulators reached Gemini sign-in; authenticated chat and Samsung Secure Folder remain unverified"
    ),
    hooks = previous - HookId.GEMINI_HAPTICS_COMPOSE + mapOf(
        HookId.GEMINI_DRIVE_SELECTION to driveTarget("Ldvxe;"),
        HookId.GEMINI_LOCATION_FALLBACK to TargetSpec(
            className = "Lamhr;", methodName = "b",
            methodDescriptor = "(Lhmwl;)Ljava/lang/Object;", fieldName = "a", fieldType = "Landroid/content/Context;",
            values = mapOf(
                "locationCall" to "Lffbk;->b(Lffvk;ILcom/google/android/gms/location/CurrentLocationRequest;)Lcom/google/common/util/concurrent/ListenableFuture;",
                "exception" to "Ldkls;", "exceptionStatus" to "a",
                "statusCode" to "f"
            ),
            description = "Recover only when the fresh location API is unavailable."
        ),
        HookId.GEMINI_ASSISTANT_ACTIVATION to assistantOverlayTarget("Laizl;", "Laizm;"),
        HookId.GEMINI_MODEL_POLICY to modelPolicyTarget(
            "Lakdm;", "Lakbw;->s:Lglgk;", "Lakbw;->e:Lgyjk;",
            "Lgkqe;->o:Lgyjk;", "Lgkqe;->i:Z"
        ),
        HookId.GEMINI_NATIVE_UI to TargetSpec(
            expectedMatches = 37,
            values = mapOf(
                "45748996" to "Lxqs;->lJ()Z",
                "45753285" to "Lxqs;->lU()Z",
                "45711848" to "Lxqs;->lK()Z",
                "45716822" to "Lxpy;->ig()Z",
                "45752743" to "Lhjnw;->d()Z",
                "45755069" to "Lxqs;->lQ()Z",
                "45755070" to "Lxqs;->lP()Z",
                "45755071" to "Lxqs;->lR()Z",
                "45756089" to "Lxqs;->lf()Z",
                "45770026" to "Lxqs;->kr()Z",
                "45773888" to "Lxqs;->lX()Z",
                "45778998" to "Lxql;->lB()Z",
                "45795017" to "Lxql;->kY()Z",
                "45800160" to "Lxpy;->jw()Z",
                "45806255" to "Lhjnp;->N(Lxoi;)Z",
                "45806994" to "Lxql;->dD()Z",
                "45807599" to "Lxpy;->jm()Z",
                "45808993" to "Lxtr;->m()Lbwpi;",
                "45819415" to "Lxqs;->nI()Z",
                "45824422" to "Lhjnw;->aV()Z",
                "45828457" to "Lhjnw;->Y()Z",
                "45827031" to "Lxql;->lh()Z",
                "45832874" to "Lxql;->lD()Z",
                "45835592" to "Lhjnw;->aD()Z",
                "45843081" to "Lhjnw;->aX()Z",
                "45848502" to "Lhjnp;->bc(Lxoi;)Z",
                "45849198" to "Lhjnp;->bb(Lxoi;)Z",
                "45849928" to "Lxpy;->jd()Z",
                "45850339" to "Lxql;->lb()Z",
                "45851158" to "Lxqs;->mY()Z",
                "45851975" to "Lxpy;->jl()Z",
                "45857032" to "Lxqs;->lj()Z",
                "45877583" to "Lxlo;->ey()Lbcxz;",
                "45877723" to "Lxlo;->ey()Lbcxz;",
                "45878896" to "Lxoj;->kN()Z",
                "45880374" to "Lxpy;->iU()Z",
                "45883590" to "Lxql;->jT()Z",
            ),
            description = "Observed native Gemini presentation flags and exact DEX readers."
        ),
        HookId.GEMINI_MANAGED_PROFILE_GATE to TargetSpec(
            className = "Laixb;", methodName = "b", methodDescriptor = "()Z",
            anchorStrings = listOf("#FCF: Managed profile check status : %s"),
            expectedMatches = 1, description = "App-local Gemini managed-profile gate."
        ),
        HookId.GEMINI_TASK_HISTORY to TargetSpec(
            className = "Laore;", methodName = "g",
            methodDescriptor = "(Ljava/lang/String;Lapby;Laory;Lgwdc;Lhmwl;)Ljava/lang/Object;",
            anchorStrings = listOf("Fetching NonPinned conversations because Pinned request"),
            methodSignatures = listOf("Laore;->e(Laosy;Lapby;ZLaory;Lgwdc;Lhmwl;)Ljava/lang/Object;"),
            expectedMatches = 2,
            values = mapOf(
                "suspendedClass" to "Lhmwv;",
                "suspendedField" to "a",
                "serviceField" to "c",
                "serviceClass" to "Latmy;",
                "goalsMethod" to "cw",
                "combinedHistoryField" to "h",
                "historyPageClass" to "Laoql;",
                "rowsField" to "a",
                "chatTokenField" to "b",
                "chatTokenClass" to "Laosy;",
                "goalsPageClass" to "Lgkaf;",
                "goalsField" to "b",
                "goalsTokenField" to "c",
                "goalConversationsField" to "h",
                "goalConversationIdField" to "d",
                "threadIdField" to "e",
                "goalStatusField" to "d",
                "goalCreatedField" to "f",
                "goalUpdatedField" to "g",
                "goalSeenField" to "j",
                "threadClass" to "Lgkhn;",
                "threadDefaultField" to "a",
                "goalTitleField" to "e",
                "goalPinnedField" to "k",
                "failureClass" to "Lhmsy;",
                "failureField" to "a",
                "threadTitleField" to "f",
                "threadPinnedField" to "g",
                "threadTimeField" to "i",
                "threadUnreadField" to "k",
                "threadAgentField" to "q",
                "threadStateField" to "t",
                "unreadClass" to "Lglnq;",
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
            "Layha;", "b", "c", "Layhb;",
            "Lemmj;->j(Lemmg;Ljava/lang/String;I)Lgrii;",
            "Lemmj;->d:Lemnc;", "Lemmj;->b:Lemls;"
        ),
        HookId.GEMINI_PRIMARY_LOCALE to primaryLocaleTarget("Laoam;", "d", "(Ljava/util/Locale;Lhmwl;)Ljava/lang/Object;", "e", "f"),
        HookId.GEMINI_TASK_SWITCH to taskSwitchTarget("Lhjnw;->ct()Z", 4),
        HookId.CONVERSATION_UPDATE_WARNING to conversationUpdateTarget(
            "Lasyr;", "Lhkur;", "Lgjzj;", "Lgjxy;", "Lgmrd;",
            listOf("Lamva;")
        ),
        HookId.DEVICE_COMPLIANCE_FEATURE to previous.getValue(HookId.DEVICE_COMPLIANCE_FEATURE).copy(
            className = "Ldydo;"
        ),
        HookId.DEVICE_COMPLIANCE_REDIRECT to previous.getValue(HookId.DEVICE_COMPLIANCE_REDIRECT).copy(
            className = "Ldydm;"
        ),
        HookId.WORK_PROFILE_BYPASS to previous.getValue(HookId.WORK_PROFILE_BYPASS).copy(
            className = "Lahty;", methodName = "w",
            methodDescriptor = "(Lcom/google/apps/tiktok/account/AccountId;Lhmwl;)Ljava/lang/Object;",
            integers = mapOf("lookback" to 60, "branchIndex" to 135, "branchRegister" to 13,
                "branchTargetCodeUnit" to 365, "observedRegisters" to 14),
            description = "The guard is IF_EQZ v13 at code unit 249, immediately after the mask; the next IF_EQZ belongs to the nullable Boolean."
        ),
        HookId.WORK_PROFILE_ELIGIBILITY to previous.getValue(HookId.WORK_PROFILE_ELIGIBILITY).copy(
            className = "Lapmx;", methodDescriptor = "(Lhmwl;)Ljava/lang/Object;"
        ),
        HookId.MICROG_RUNTIME_PERMISSIONS to previous.getValue(HookId.MICROG_RUNTIME_PERMISSIONS).copy(
            integers = mapOf(
                "minRegisters" to 26, "maxRegisters" to 26, "observedRegisters" to 26,
                "activityAlias" to 0, "thisParameterOffset" to 2,
                "scratchArray" to 6, "scratchIndex" to 7, "scratchString" to 8
            ),
            description = "Insert after the final IPUT_BOOLEAN o:Z at code unit 895 while v0 still contains the Activity."
        ),
        HookId.PROCESS_NAME_REDIRECT to previous.getValue(HookId.PROCESS_NAME_REDIRECT).copy(className = "Leolh;"),
        HookId.MAIN_PROCESS_CHECK to previous.getValue(HookId.MAIN_PROCESS_CHECK).copy(
            className = "Leold;",
            description = "The anchor is in eold.a; eold.b compares the provider's result against the main process name."
        ),
        HookId.GMS_SIGNATURE_BYPASS to previous.getValue(HookId.GMS_SIGNATURE_BYPASS).copy(className = "Ldklf;"),
        HookId.GMS_CERTIFICATE_VERIFIER to previous.getValue(HookId.GMS_CERTIFICATE_VERIFIER).copy(className = "Ldklg;"),
        HookId.GEMINI_HAPTICS to previous.getValue(HookId.GEMINI_HAPTICS).copy(
            className = "Lcbuy;",
            methodDescriptor = "(Lawuh;Landroidx/preference/PreferenceScreen;Lhmwl;)Ljava/lang/Object;",
            methodSignatures = listOf(
                "Lbvku;->a(Ljava/lang/Object;)Ljava/lang/Object;",
                "Lbvkv;->a(Ljava/lang/Object;)Ljava/lang/Object;",
                "Lbvkc;->a(Lbvju;)V",
                "Lbvnq;->onScroll(Landroid/view/MotionEvent;Landroid/view/MotionEvent;FF)Z",
                "Lbvns;->c(Landroid/view/View;Z)V",
                "Lcbfv;->invokeSuspend(Ljava/lang/Object;)Ljava/lang/Object;",
                "Lbvuj;->onScroll(Landroid/view/MotionEvent;Landroid/view/MotionEvent;FF)Z",
                "Lbpza;->i(Lbpzm;Landroid/graphics/Point;Lhmyt;Laytl;Lbisc;)Z",
                "Lcom/google/android/apps/search/assistant/surfaces/voice/robin/ui/extensions/mediagen/editor/ui/views/EditorCanvasView;->g(Lcom/google/android/apps/search/assistant/surfaces/voice/robin/ui/extensions/mediagen/editor/ui/views/EditorCanvasView;)Lhmtm;",
                "Lcfkf;->invokeSuspend(Ljava/lang/Object;)Ljava/lang/Object;",
                "Lcfkh;->f()V",
                "Lcfkh;->g()V",
                // Guided prompt interactions.
                "Lcbch;->invokeSuspend(Ljava/lang/Object;)Ljava/lang/Object;",
                "Lcbcl;->invoke()Ljava/lang/Object;",
                "Lcbct;->invokeSuspend(Ljava/lang/Object;)Ljava/lang/Object;",
                "Lcbda;->invoke()Ljava/lang/Object;",
                "Lcbdy;->a(Ljava/lang/Object;)Ljava/lang/Object;",
                "Lcbea;->a(Ljava/lang/Object;)Ljava/lang/Object;",
                "Lcbeb;->invoke(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;",
                "Lcbek;->invoke()Ljava/lang/Object;",
                // Home and suggested prompt interactions.
                "Lbwwv;->a(Ljava/lang/Object;)Ljava/lang/Object;",
                "Lbwxv;->invoke()Ljava/lang/Object;",
                "Lbwyk;->a(Ljava/lang/Object;)Ljava/lang/Object;",
                "Lbwym;->invoke()Ljava/lang/Object;",
                "Lbwyo;->invoke()Ljava/lang/Object;",
                "Lbwyw;->invokeSuspend(Ljava/lang/Object;)Ljava/lang/Object;",
                "Lbwzs;->a(Ljava/lang/Object;)Ljava/lang/Object;",
                "Lchip;->invoke()Ljava/lang/Object;"
            ),
            expectedMatches = 39
        ),
        HookId.GEMINI_HAPTICS_VIBRATOR to TargetSpec(
            anchorStrings = listOf("Ma-HapticsPlayer-Impl", "Playing haptic feedback"),
            methodSignatures = listOf(
                "Latuo;->invokeSuspend(Ljava/lang/Object;)Ljava/lang/Object;",
                "Lbnvg;->invokeSuspend(Ljava/lang/Object;)Ljava/lang/Object;",
                "Lbnvj;->invokeSuspend(Ljava/lang/Object;)Ljava/lang/Object;",
                "Lavmz;->b(Lavmp;Lhmwl;)Ljava/lang/Object;"
            ),
            values = mapOf("vibrateReference" to
                "Lavk\$\$ExternalSyntheticApiModelOutline0;->m(Landroid/os/Vibrator;Landroid/os/VibrationEffect;)V"),
            expectedMatches = 4,
            description = "Gate the chat waveform player plus Live and Gemini feedback-report cues."
        ),
        HookId.GEMINI_HAPTICS_GROUPED_SETTINGS to groupedHapticsSettings,

        HookId.GEMINI_HAPTICS_SETTINGS_LIST to TargetSpec(
            anchorStrings = listOf("RobinSettingsPreferenceFragment: watermark setting switch listener."),
            methodSignatures = listOf(
                "Lcbuy;->j(Landroidx/preference/PreferenceGroup;Lhmwl;)Ljava/lang/Object;",
                "Lcbyb;->J(Landroidx/preference/PreferenceGroup;Lhmwl;)Ljava/lang/Object;"
            ),
            values = mapOf(
                "composeGroup" to "cbvy", "rowsField" to "J", "keyField" to "s",
                "persistentField" to "w", "listenerField" to "n", "listenerDescriptor" to "Lrpd;",
                "setChecked" to "k"
            ),
            expectedMatches = 2,
            description = "Insert a switch before the media watermark row in both native and Compose settings builders."
        )
    )
)
