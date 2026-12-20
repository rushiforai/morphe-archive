package app.morphe.patches.google.common.versions

import app.morphe.patches.google.common.HookId
import app.morphe.patches.google.common.TargetSpec
import app.morphe.patches.google.conversation.conversationUpdateTarget

private val previous = google177814.hooks

val google178018Ve = google177814.copy(
    versionName = "17.80.18.ve.arm64",
    versionCode = "301844614",
    inputSha256 = mapOf("google-base.apk" to "349ac65cbb9e1afbcb1645b5f401110c1773364eb5911e65f8308af7eaeffde3"),
    validation = listOf(
        "2026-12-05: Google-signed nodpi APK, SDK 30; DexKit and static DEX comparison to 17.78.14.ve.arm64",
        "2026-12-05: 13 default patches and structural verification passed; API 31 and 37 reached Gemini sign-in"
    ),
    hooks = previous + mapOf(
        HookId.GEMINI_DRIVE_SELECTION to driveTarget("Leeui;"),
        HookId.GEMINI_LOCATION_FALLBACK to TargetSpec(
            className = "Lamfh;", methodName = "b",
            methodDescriptor = "(Lhvxd;)Ljava/lang/Object;", fieldName = "a", fieldType = "Landroid/content/Context;",
            values = mapOf(
                "locationCall" to "Lfnwb;->b(Lfoqi;ILcom/google/android/gms/location/CurrentLocationRequest;)Lcom/google/common/util/concurrent/ListenableFuture;",
                "exception" to "Ldtia;", "exceptionStatus" to "a",
                "statusCode" to "f"
            ),
            description = "Recover only when the fresh location API is unavailable."
        ),
        HookId.GEMINI_ASSISTANT_ACTIVATION to assistantOverlayTarget("Laizd;", "Laize;"),
        HookId.GEMINI_MODEL_POLICY to modelPolicyTarget(
            "Lajzv;", "Lajyg;->s:Lgufw;", "Lajyg;->e:Lhhkg;",
            "Lgtpi;->o:Lhhkg;", "Lgtpi;->i:Z"
        ),
        HookId.GEMINI_NATIVE_UI to TargetSpec(
            expectedMatches = 32,
            values = mapOf(
                "45753285" to "Lxqc;->mx()Z",
                "45711848" to "Lxqc;->mm()Z",
                "45716822" to "Lxpi;->iu()Z",
                "45752743" to "Lhsow;->d()Z",
                "45755069" to "Lxqc;->mt()Z",
                "45755070" to "Lxqc;->ms()Z",
                "45755071" to "Lxqc;->mu()Z",
                "45756089" to "Lxqc;->lL()Z",
                "45770026" to "Lxqc;->kQ()Z",
                "45773888" to "Lxqc;->mz()Z",
                "45778998" to "Lxqb;->be()Z",
                "45795017" to "Lxpv;->mg()Z",
                "45800160" to "Lxpi;->jS()Z",
                "45806255" to "Lhsop;->x(Lxnu;)Z",
                "45806994" to "Lxpv;->ee()Z",
                "45807599" to "Lxpi;->jF()Z",
                "45808993" to "Lxta;->l()Lbxxg;",
                "45819415" to "Lxqc;->oi()Z",
                "45828457" to "Lhsow;->ah()Z",
                "45827031" to "Lxpv;->mn()Z",
                "45832874" to "Lxqb;->bg()Z",
                "45835592" to "Lhsns;->d()Z",
                "45843081" to "Lhsop;->ay(Lxnu;)Z",
                "45848502" to "Lhsop;->aN(Lxnu;)Z",
                "45849928" to "Lxqc;->kW()Z",
                "45851158" to "Lxqc;->nz()Z",
                "45851975" to "Lxpi;->jD()Z",
                "45857032" to "Lxqc;->lP()Z",
                "45877583" to "Lxkw;->ew()Lbdlu;",
                "45877723" to "Lxkw;->ew()Lbdlu;",
                "45880374" to "Lxpi;->jm()Z",
                "45883590" to "Lxpv;->kW()Z",
            ),
            description = "Observed native Gemini presentation flags and exact DEX readers."
        ),
        HookId.GEMINI_TASK_HISTORY to TargetSpec(
            className = "Laoss;", methodName = "g",
            methodDescriptor = "(Ljava/lang/String;Lapdp;Laotm;Lhfea;Lhvxd;)Ljava/lang/Object;",
            anchorStrings = listOf("Fetching NonPinned conversations because Pinned request"),
            methodSignatures = listOf("Laoss;->e(Laoum;Lapdp;ZLaotm;Lhfea;Lhvxd;)Ljava/lang/Object;"),
            expectedMatches = 2,
            values = mapOf(
                "suspendedClass" to "Lhvxn;",
                "suspendedField" to "a",
                "serviceField" to "c",
                "serviceClass" to "Latut;",
                "goalsMethod" to "cA",
                "combinedHistoryField" to "h",
                "historyPageClass" to "Laorz;",
                "rowsField" to "a",
                "chatTokenField" to "b",
                "chatTokenClass" to "Laoum;",
                "goalsPageClass" to "Lgsza;",
                "goalsField" to "b",
                "goalsTokenField" to "c",
                "goalConversationsField" to "h",
                "goalConversationIdField" to "d",
                "threadIdField" to "e",
                "goalStatusField" to "d",
                "goalCreatedField" to "f",
                "goalUpdatedField" to "g",
                "goalSeenField" to "j",
                "threadClass" to "Lgtgl;",
                "threadDefaultField" to "a",
                "goalTitleField" to "e",
                "goalPinnedField" to "k",
                "failureClass" to "Lhvtp;",
                "failureField" to "a",
                "threadTitleField" to "f",
                "threadPinnedField" to "g",
                "threadTimeField" to "i",
                "threadUnreadField" to "k",
                "threadAgentField" to "q",
                "threadStateField" to "t",
                "unreadClass" to "Lgund;",
                "unreadDefaultField" to "a",
                "unreadPresenceField" to "b",
                "unreadCountField" to "c",
                "threadPresenceField" to "b",
                "timestampSecondsField" to "b",
                "timestampNanosField" to "c",
            ),
            description = "Merge Task conversations through the signed-in account’s native list request."
        ),
        HookId.GEMINI_MANAGED_PROFILE_GATE to TargetSpec(
            className = "Laiwt;", methodName = "b", methodDescriptor = "()Z",
            anchorStrings = listOf("#FCF: Managed profile check status : %s"),
            expectedMatches = 1, description = "App-local Gemini managed-profile gate."
        ),
        HookId.GEMINI_ACCOUNT_AVATAR to avatarTarget(
            "Layuu;", "c", "d", "Layuv;",
            "Levgo;->j(Levgl;Ljava/lang/String;I)Lhajb;",
            "Levgo;->d:Levhh;", "Levgo;->b:Levfx;"
        ),
        HookId.GEMINI_PRIMARY_LOCALE to primaryLocaleTarget("Laoav;", "d", "(Ljava/util/Locale;Lhvxd;)Ljava/lang/Object;", "e", "f"),
        HookId.GEMINI_TASK_SWITCH to taskSwitchTarget("Lhsns;->bb()Z", 4),
        HookId.CONVERSATION_UPDATE_WARNING to conversationUpdateTarget(
            "Latef;", "Lhtvi;", "Lgsyd;", "Lgsws;", "Lgvrn;",
            listOf("Lamst;"), warningFields = listOf("c", "d", "h")
        ),
        HookId.DEVICE_COMPLIANCE_FEATURE to previous.getValue(HookId.DEVICE_COMPLIANCE_FEATURE).copy(className = "Lehba;"),
        HookId.DEVICE_COMPLIANCE_REDIRECT to previous.getValue(HookId.DEVICE_COMPLIANCE_REDIRECT).copy(className = "Lehay;"),
        HookId.WORK_PROFILE_BYPASS to previous.getValue(HookId.WORK_PROFILE_BYPASS).copy(
            className = "Lahtq;", methodName = "b",
            methodDescriptor = "(Lcom/google/apps/tiktok/account/AccountId;Lhvxd;)Ljava/lang/Object;",
            integers = mapOf("lookback" to 64, "branchIndex" to 86, "branchRegister" to 11,
                "branchTargetCodeUnit" to 337, "observedRegisters" to 13),
            values = mapOf("branchConditionReference" to "Lahtq\$f;->kg()Z"),
            description = "The work-profile redirect checks kg() again at the shared fresh and resumed path."
        ),
        HookId.WORK_PROFILE_ELIGIBILITY to previous.getValue(HookId.WORK_PROFILE_ELIGIBILITY).copy(
            className = "Lappw;", methodDescriptor = "(Lhvxd;)Ljava/lang/Object;"
        ),
        HookId.MICROG_RUNTIME_PERMISSIONS to previous.getValue(HookId.MICROG_RUNTIME_PERMISSIONS).copy(
            integers = mapOf(
                "minRegisters" to 5, "maxRegisters" to 5, "observedRegisters" to 5,
                "activityAlias" to 3, "thisParameterOffset" to 2,
                "scratchArray" to 0, "scratchIndex" to 1, "scratchString" to 2
            ),
            description = "Insert after the wrapper clears o:Z following the delegate g, while v3 still contains MainActivity."
        ),
        HookId.PROCESS_NAME_REDIRECT to previous.getValue(HookId.PROCESS_NAME_REDIRECT).copy(className = "Lexfq;"),
        HookId.MAIN_PROCESS_CHECK to previous.getValue(HookId.MAIN_PROCESS_CHECK).copy(
            className = "Lexfm;",
            description = "The anchor is in exfm.a; exfm.b compares the provider's result against the main process name."
        ),
        HookId.GMS_SIGNATURE_BYPASS to previous.getValue(HookId.GMS_SIGNATURE_BYPASS).copy(className = "Ldthn;"),
        HookId.GMS_CERTIFICATE_VERIFIER to previous.getValue(HookId.GMS_CERTIFICATE_VERIFIER).copy(className = "Ldtho;"),
        HookId.GEMINI_HAPTICS to previous.getValue(HookId.GEMINI_HAPTICS).copy(
            className = "Lchxf;", methodName = "m",
            methodDescriptor = "(Laxdi;Landroidx/preference/PreferenceScreen;Lhvxd;)Ljava/lang/Object;",
            methodSignatures = listOf(
                "Lbwtl;->a(Ljava/lang/Object;)Ljava/lang/Object;",
                "Lbwtm;->a(Ljava/lang/Object;)Ljava/lang/Object;",
                "Lbwst;->a(Lbwsl;)V",
                "Lbwwh;->onScroll(Landroid/view/MotionEvent;Landroid/view/MotionEvent;FF)Z",
                "Lbwwj;->c(Landroid/view/View;Z)V",
                "Lccrj;->invokeSuspend(Ljava/lang/Object;)Ljava/lang/Object;",
                "Lbxda;->onScroll(Landroid/view/MotionEvent;Landroid/view/MotionEvent;FF)Z",
                "Lbras;->i(Lbrbj;Landroid/graphics/Point;Lhvzl;Lazhp;Lbjmx;)Z",
                "Lcom/google/android/apps/search/assistant/surfaces/voice/robin/ui/extensions/mediagen/editor/ui/views/EditorCanvasView;->g(Lcom/google/android/apps/search/assistant/surfaces/voice/robin/ui/extensions/mediagen/editor/ui/views/EditorCanvasView;)Lhvud;",
                "Lclnv;->invokeSuspend(Ljava/lang/Object;)Ljava/lang/Object;",
                "Lclnx;->f()V",
                "Lclnx;->g()V",
                "Lccnv;->invokeSuspend(Ljava/lang/Object;)Ljava/lang/Object;",
                "Lccnz;->invoke()Ljava/lang/Object;",
                "Lccoh;->invokeSuspend(Ljava/lang/Object;)Ljava/lang/Object;",
                "Lccoo;->invoke()Ljava/lang/Object;",
                "Lccpm;->a(Ljava/lang/Object;)Ljava/lang/Object;",
                "Lccpo;->a(Ljava/lang/Object;)Ljava/lang/Object;",
                "Lccpp;->invoke(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;",
                "Lccpy;->invoke()Ljava/lang/Object;",
                "Lbyfn;->a(Ljava/lang/Object;)Ljava/lang/Object;",
                "Lbygi;->invoke()Ljava/lang/Object;",
                "Lbygx;->a(Ljava/lang/Object;)Ljava/lang/Object;",
                "Lbygz;->invoke()Ljava/lang/Object;",
                "Lbyhb;->invoke()Ljava/lang/Object;",
                "Lbyhk;->invokeSuspend(Ljava/lang/Object;)Ljava/lang/Object;",
                "Lbyif;->a(Ljava/lang/Object;)Ljava/lang/Object;",
                "Lcnkw;->invoke()Ljava/lang/Object;"
            )
        ),
        HookId.GEMINI_HAPTICS_VIBRATOR to previous.getValue(HookId.GEMINI_HAPTICS_VIBRATOR).copy(
            methodSignatures = listOf(
                "Laucl;->invokeSuspend(Ljava/lang/Object;)Ljava/lang/Object;",
                "Lbowd;->invokeSuspend(Ljava/lang/Object;)Ljava/lang/Object;",
                "Lbowb;->invokeSuspend(Ljava/lang/Object;)Ljava/lang/Object;",
                "Lavvl;->b(Lavvb;Lhvxd;)Ljava/lang/Object;"
            ),
            values = mapOf("vibrateReference" to
                "Lavj\$\$ExternalSyntheticApiModelOutline0;->m(Landroid/os/Vibrator;Landroid/os/VibrationEffect;)V")
        ),
        HookId.GEMINI_HAPTICS_GROUPED_SETTINGS to groupedHapticsSettings.copy(className = "Lchym;"),

        HookId.GEMINI_HAPTICS_SETTINGS_LIST to previous.getValue(HookId.GEMINI_HAPTICS_SETTINGS_LIST).copy(
            methodSignatures = listOf(
                "Lchxf;->k(Landroidx/preference/PreferenceGroup;Lhvxd;)Ljava/lang/Object;",
                "Lciah;->I(Landroidx/preference/PreferenceGroup;Lhvxd;)Ljava/lang/Object;"
            ),
            values = previous.getValue(HookId.GEMINI_HAPTICS_SETTINGS_LIST).values + mapOf(
                "composeGroup" to "chyf", "listenerDescriptor" to "Lrnr;"
            )
        )
    )
)
