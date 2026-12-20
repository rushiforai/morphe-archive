package app.morphe.patches.google.common.versions

import app.morphe.patches.google.common.HookId
import app.morphe.patches.google.common.TargetSpec
import app.morphe.patches.google.conversation.conversationUpdateTarget

private val previous = google177814.hooks

val google178018Sa = google177814.copy(
    versionName = "17.80.18.sa.arm64",
    versionCode = "301844619",
    inputSha256 = mapOf("google-base.apk" to "081dad0af428c4b67f95232fb4abe94e78ca2623b9c5eb160dcd178918192ea7"),
    validation = listOf(
        "2026-12-05: Google-signed arm64-v8a nodpi APK, minSdk 30; DexKit and DEX comparison to 17.80.18.ve.arm64",
        "2026-12-05: 13 default patches and structural verification passed; API 31 and 37 reached Gemini sign-in after a same-key update"
    ),
    hooks = previous + mapOf(
        HookId.GEMINI_DRIVE_SELECTION to driveTarget("Lehei;"),
        HookId.GEMINI_LOCATION_FALLBACK to TargetSpec(
            className = "Laocx;", methodName = "b",
            methodDescriptor = "(Lhzcu;)Ljava/lang/Object;", fieldName = "a", fieldType = "Landroid/content/Context;",
            values = mapOf(
                "locationCall" to "Lfqvx;->b(Lfrqd;ILcom/google/android/gms/location/CurrentLocationRequest;)Lcom/google/common/util/concurrent/ListenableFuture;",
                "exception" to "Ldvqo;", "exceptionStatus" to "a",
                "statusCode" to "f"
            ),
            description = "Recover only when the fresh location API is unavailable."
        ),
        HookId.GEMINI_ASSISTANT_ACTIVATION to assistantOverlayTarget("Lakvw;", "Lakvx;"),
        HookId.GEMINI_MODEL_POLICY to modelPolicyTarget(
            "Lalwv;", "Lalvf;->s:Lgxjq;", "Lalvf;->e:Lhkpo;",
            "Lgwtd;->o:Lhkpo;", "Lgwtd;->i:Z"
        ),
        HookId.GEMINI_NATIVE_UI to TargetSpec(
            expectedMatches = 32,
            values = mapOf(
                "45753285" to "Lxqt;->mv()Z",
                "45711848" to "Lxqt;->mk()Z",
                "45716822" to "Lxpy;->ii()Z",
                "45752743" to "Lhvvz;->e()Z",
                "45755069" to "Lxqt;->mr()Z",
                "45755070" to "Lxqt;->mq()Z",
                "45755071" to "Lxqt;->ms()Z",
                "45756089" to "Lxqt;->lJ()Z",
                "45770026" to "Lxqt;->kO()Z",
                "45773888" to "Lxqt;->mx()Z",
                "45778998" to "Lxqs;->cq()Z",
                "45795017" to "Lxql;->me()Z",
                "45800160" to "Lxpy;->jM()Z",
                "45806255" to "Lhvvu;->x(Lxol;)Z",
                "45806994" to "Lxql;->dZ()Z",
                "45807599" to "Lxpy;->jy()Z",
                "45808993" to "Lxtr;->l()Lbzzf;",
                "45819415" to "Lxqt;->og()Z",
                "45828457" to "Lhvvu;->Q(Lxol;)Z",
                "45827031" to "Lxqs;->bW()Z",
                "45832874" to "Lxqs;->cs()Z",
                "45835592" to "Lhvvc;->C()Z",
                "45843081" to "Lhvvu;->aJ(Lxol;)Z",
                "45848502" to "Lhvvu;->bc(Lxol;)Z",
                "45849928" to "Lxqt;->kU()Z",
                "45851158" to "Lxqt;->nx()Z",
                "45851975" to "Lxpy;->jx()Z",
                "45857032" to "Lxqt;->lN()Z",
                "45877583" to "Lxlk;->ew()Lbfmp;",
                "45877723" to "Lxlk;->ew()Lbfmp;",
                "45880374" to "Lxpy;->jd()Z",
                "45883590" to "Lxql;->kR()Z",
            ),
            description = "Observed native Gemini presentation flags and exact DEX readers."
        ),
        HookId.GEMINI_MANAGED_PROFILE_GATE to TargetSpec(
            className = "Laktl;", methodName = "b", methodDescriptor = "()Z",
            anchorStrings = listOf("#FCF: Managed profile check status : %s"),
            expectedMatches = 1, description = "App-local Gemini managed-profile gate."
        ),
        HookId.GEMINI_TASK_HISTORY to TargetSpec(
            className = "Laqre;", methodName = "g",
            methodDescriptor = "(Ljava/lang/String;Larca;Laqrx;Lhijj;Lhzcu;)Ljava/lang/Object;",
            anchorStrings = listOf("Fetching NonPinned conversations because Pinned request"),
            methodSignatures = listOf("Laqre;->e(Laqsy;Larca;ZLaqrx;Lhijj;Lhzcu;)Ljava/lang/Object;"),
            expectedMatches = 2,
            values = mapOf(
                "suspendedClass" to "Lhzde;",
                "suspendedField" to "a",
                "serviceField" to "c",
                "serviceClass" to "Lavts;",
                "goalsMethod" to "cB",
                "combinedHistoryField" to "h",
                "historyPageClass" to "Laqql;",
                "rowsField" to "a",
                "chatTokenField" to "b",
                "chatTokenClass" to "Laqsy;",
                "goalsPageClass" to "Lgwcv;",
                "goalsField" to "b",
                "goalsTokenField" to "c",
                "goalConversationsField" to "h",
                "goalConversationIdField" to "d",
                "threadIdField" to "e",
                "goalStatusField" to "d",
                "goalCreatedField" to "f",
                "goalUpdatedField" to "g",
                "goalSeenField" to "j",
                "threadClass" to "Lgwke;",
                "threadDefaultField" to "a",
                "goalTitleField" to "e",
                "goalPinnedField" to "k",
                "failureClass" to "Lhyzi;",
                "failureField" to "a",
                "threadTitleField" to "f",
                "threadPinnedField" to "g",
                "threadTimeField" to "i",
                "threadUnreadField" to "k",
                "threadAgentField" to "q",
                "threadStateField" to "t",
                "unreadClass" to "Lgxqx;",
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
            "Lbaun;", "c", "d", "Lbauo;",
            "Lexpm;->j(Lexpg;Ljava/lang/String;I)Lhdoo;",
            "Lexpm;->d:Lexqf;", "Lexpm;->b:Lexor;"
        ),
        HookId.GEMINI_PRIMARY_LOCALE to primaryLocaleTarget("Lapza;", "d", "(Ljava/util/Locale;Lhzcu;)Ljava/lang/Object;", "e", "f"),
        HookId.GEMINI_TASK_SWITCH to taskSwitchTarget("Lhvvc;->cq()Z", 4),
        HookId.CONVERSATION_UPDATE_WARNING to conversationUpdateTarget(
            "Lavdd;", "Lhxbm;", "Lgwbz;", "Lgwan;", "Lgyvp;",
            listOf("Laoqr;"), warningFields = listOf("c", "d", "h")
        ),
        HookId.DEVICE_COMPLIANCE_FEATURE to previous.getValue(HookId.DEVICE_COMPLIANCE_FEATURE).copy(className = "Lejkj;"),
        HookId.DEVICE_COMPLIANCE_REDIRECT to previous.getValue(HookId.DEVICE_COMPLIANCE_REDIRECT).copy(className = "Lejkh;"),
        HookId.WORK_PROFILE_BYPASS to previous.getValue(HookId.WORK_PROFILE_BYPASS).copy(
            className = "Lajqf;", methodName = "b",
            methodDescriptor = "(Lcom/google/apps/tiktok/account/AccountId;Lhzcu;)Ljava/lang/Object;",
            integers = mapOf("lookback" to 64, "branchIndex" to 86, "branchRegister" to 11,
                "branchTargetCodeUnit" to 337, "observedRegisters" to 13),
            values = mapOf("branchConditionReference" to "Lajqf\$f;->kw()Z"),
            description = "The work-profile redirect checks kw() again at the shared fresh and resumed path."
        ),
        HookId.WORK_PROFILE_ELIGIBILITY to previous.getValue(HookId.WORK_PROFILE_ELIGIBILITY).copy(
            className = "Larog;", methodDescriptor = "(Lhzcu;)Ljava/lang/Object;"
        ),
        HookId.MICROG_RUNTIME_PERMISSIONS to previous.getValue(HookId.MICROG_RUNTIME_PERMISSIONS).copy(
            integers = mapOf(
                "minRegisters" to 5, "maxRegisters" to 5, "observedRegisters" to 5,
                "activityAlias" to 3, "thisParameterOffset" to 2,
                "scratchArray" to 0, "scratchIndex" to 1, "scratchString" to 2
            ),
            description = "Insert after the wrapper clears o:Z following the delegate g, while v3 still contains MainActivity."
        ),
        HookId.PROCESS_NAME_REDIRECT to previous.getValue(HookId.PROCESS_NAME_REDIRECT).copy(className = "Lezpn;"),
        HookId.MAIN_PROCESS_CHECK to previous.getValue(HookId.MAIN_PROCESS_CHECK).copy(
            className = "Lezpj;",
            description = "The anchor is in ezpj.a; ezpj.b compares the provider's result against the main process name."
        ),
        HookId.GMS_SIGNATURE_BYPASS to previous.getValue(HookId.GMS_SIGNATURE_BYPASS).copy(className = "Ldvqb;"),
        HookId.GMS_CERTIFICATE_VERIFIER to previous.getValue(HookId.GMS_CERTIFICATE_VERIFIER).copy(className = "Ldvqc;"),
        HookId.GEMINI_HAPTICS to previous.getValue(HookId.GEMINI_HAPTICS).copy(
            className = "Lcjzi;", methodName = "m",
            methodDescriptor = "(Lazcv;Landroidx/preference/PreferenceScreen;Lhzcu;)Ljava/lang/Object;",
            methodSignatures = listOf(
                "Lbyvh;->a(Ljava/lang/Object;)Ljava/lang/Object;",
                "Lbyvi;->a(Ljava/lang/Object;)Ljava/lang/Object;",
                "Lbyup;->a(Lbyuh;)V",
                "Lbyyd;->onScroll(Landroid/view/MotionEvent;Landroid/view/MotionEvent;FF)Z",
                "Lbyyf;->c(Landroid/view/View;Z)V",
                "Lcetl;->invokeSuspend(Ljava/lang/Object;)Ljava/lang/Object;",
                "Lbzez;->onScroll(Landroid/view/MotionEvent;Landroid/view/MotionEvent;FF)Z",
                "Lbtcl;->i(Lbtdc;Landroid/graphics/Point;Lhzfb;Lbbhi;Lblnz;)Z",
                "Lcom/google/android/apps/search/assistant/surfaces/voice/robin/ui/extensions/mediagen/editor/ui/views/EditorCanvasView;->g(Lcom/google/android/apps/search/assistant/surfaces/voice/robin/ui/extensions/mediagen/editor/ui/views/EditorCanvasView;)Lhyzw;",
                "Lcnqd;->invokeSuspend(Ljava/lang/Object;)Ljava/lang/Object;",
                "Lcnqf;->f()V",
                "Lcnqf;->g()V",
                "Lcepx;->invokeSuspend(Ljava/lang/Object;)Ljava/lang/Object;",
                "Lceqb;->invoke()Ljava/lang/Object;",
                "Lceqj;->invokeSuspend(Ljava/lang/Object;)Ljava/lang/Object;",
                "Lceqq;->invoke()Ljava/lang/Object;",
                "Lcero;->a(Ljava/lang/Object;)Ljava/lang/Object;",
                "Lcerq;->a(Ljava/lang/Object;)Ljava/lang/Object;",
                "Lcerr;->invoke(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;",
                "Lcesa;->invoke()Ljava/lang/Object;",
                "Lcahm;->a(Ljava/lang/Object;)Ljava/lang/Object;",
                "Lcaih;->invoke()Ljava/lang/Object;",
                "Lcaiw;->a(Ljava/lang/Object;)Ljava/lang/Object;",
                "Lcaiy;->invoke()Ljava/lang/Object;",
                "Lcaja;->invoke()Ljava/lang/Object;",
                "Lcajj;->invokeSuspend(Ljava/lang/Object;)Ljava/lang/Object;",
                "Lcake;->a(Ljava/lang/Object;)Ljava/lang/Object;",
                "Lcpnh;->invoke()Ljava/lang/Object;"
            ),
            values = previous.getValue(HookId.GEMINI_HAPTICS).values + mapOf(
                "applicationClass" to "Lcom/google/android/apps/gsa/binaries/satin/app/SatinMultiprocessRoot_Application;"
            )
        ),
        HookId.GEMINI_HAPTICS_VIBRATOR to previous.getValue(HookId.GEMINI_HAPTICS_VIBRATOR).copy(
            methodSignatures = listOf(
                "Lawbm;->invokeSuspend(Ljava/lang/Object;)Ljava/lang/Object;",
                "Lbqxx;->invokeSuspend(Ljava/lang/Object;)Ljava/lang/Object;",
                "Lbqxv;->invokeSuspend(Ljava/lang/Object;)Ljava/lang/Object;",
                "Laxus;->b(Laxui;Lhzcu;)Ljava/lang/Object;"
            ),
            values = mapOf("vibrateReference" to
                "Lavh\$\$ExternalSyntheticApiModelOutline0;->m(Landroid/os/Vibrator;Landroid/os/VibrationEffect;)V")
        ),
        HookId.GEMINI_HAPTICS_GROUPED_SETTINGS to groupedHapticsSettings.copy(className = "Lckap;"),

        HookId.GEMINI_HAPTICS_SETTINGS_LIST to previous.getValue(HookId.GEMINI_HAPTICS_SETTINGS_LIST).copy(
            methodSignatures = listOf(
                "Lcjzi;->k(Landroidx/preference/PreferenceGroup;Lhzcu;)Ljava/lang/Object;",
                "Lckck;->I(Landroidx/preference/PreferenceGroup;Lhzcu;)Ljava/lang/Object;"
            ),
            values = previous.getValue(HookId.GEMINI_HAPTICS_SETTINGS_LIST).values + mapOf(
                "composeGroup" to "ckai", "listenerDescriptor" to "Lrnt;"
            )
        )
    )
)
