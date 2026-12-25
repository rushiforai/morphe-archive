package app.morphe.patches.google.common.versions

import app.morphe.patches.google.common.HookId

private val previous = google178019Ve.hooks

val google178215Ve = google178019Ve.copy(
    versionName = "17.82.15.ve.arm64",
    versionCode = "301847836",
    inputSha256 = mapOf(
        "google-base.apk" to "7f1e8873c2e626c31d12c24cd1cb1237112b8d2256a21d4b53796657ec226ecd",
        "google-base-split.apk" to "84603aa601a3301d34b07fedf9d66db0216f7e3c46aeec5b2450f88a0b4364c4",
        "google-mdpi.apk" to "b13f4b90ebec71c15cf4645518d485442afb924f7c07fc902a5ee5e7d5d76f04"
    ),
    validation = listOf(
        "2026-12-10: Google-signed arm64-v8a standalone APK (API 30) and base + mdpi split (API 32); all 15 original DEX files match",
        "2026-12-10: 18 default patches and static checks passed; Android 12 upgrade and Android 17 split build reached Gemini sign-in",
        "2026-12-11: Enable assistant overlay applied and checked statically; not run on a device"
    ),
    hooks = previous + mapOf(
        HookId.GEMINI_VOICE_LANGUAGES to voiceLanguagesTarget("Laoiz;"),
        HookId.GEMINI_DRIVE_SELECTION to driveTarget("Lekdl;"),
        HookId.GEMINI_LOCATION_FALLBACK to previous.getValue(HookId.GEMINI_LOCATION_FALLBACK).copy(
            className = "Lammo;",
            methodName = "c",
            methodDescriptor = "(Licej;)Ljava/lang/Object;",
            values = previous.getValue(HookId.GEMINI_LOCATION_FALLBACK).values + mapOf(
                "locationCall" to "Lftmh;->b(Lfugw;ILcom/google/android/gms/location/CurrentLocationRequest;)Lcom/google/common/util/concurrent/ListenableFuture;",
                "exception" to "Ldyvd;"
            )
        ),
        HookId.GEMINI_ASSISTANT_ACTIVATION to assistantOverlayTarget("Lajbt;", "Lajbu;"),
        HookId.GEMINI_MODEL_POLICY to modelPolicyTarget(
            "Lakcg;", "Lakar;->r:Lhahq;", "Lakar;->e:Lhnrh;",
            "Lgzqw;->o:Lhnrh;", "Lgzqw;->i:Z"
        ),
        HookId.GEMINI_NATIVE_UI to previous.getValue(HookId.GEMINI_NATIVE_UI).copy(
            expectedMatches = 31,
            values = mapOf(
                "45753285" to "Lxsr;->md()Z",
                "45711848" to "Lxsr;->lS()Z",
                "45716822" to "Lxrz;->jc()Z",
                "45752743" to "Lhywm;->b()Z",
                "45755069" to "Lxsr;->lY()Z",
                "45755070" to "Lxsr;->lX()Z",
                "45755071" to "Lxsr;->ma()Z",
                "45756089" to "Lxsr;->lo()Z",
                "45770026" to "Lxrz;->cx()Lbrxe;",
                "45773888" to "Lxsr;->mf()Z",
                "45795017" to "Lxsq;->cc()Z",
                "45800160" to "Lxsk;->ip()Z",
                "45806255" to "Lhywh;->y(Lxqk;)Z",
                "45806994" to "Lxsk;->fp()Z",
                "45807599" to "Lxsk;->gi()Z",
                "45808993" to "Lxvv;->l()Lbzqo;",
                "45819415" to "Lxsr;->ls()Z",
                "45828457" to "Lhywh;->ai(Lxqk;)Z",
                "45827031" to "Lxsq;->ch()Z",
                "45832874" to "Lxsq;->cB()Z",
                "45835592" to "Lhywm;->aq()Z",
                "45843081" to "Lhywh;->aV(Lxqk;)Z",
                "45848502" to "Lhywh;->cf(Lxqk;)Z",
                "45849928" to "Lxsr;->hx()Z",
                "45851158" to "Lxsr;->nj()Z",
                "45851975" to "Lxsk;->ge()Z",
                "45857032" to "Lxsr;->lt()Z",
                "45877583" to "Lxnp;->er()Lbeag;",
                "45877723" to "Lxnp;->er()Lbeag;",
                "45880374" to "Lxrz;->kp()Z",
                "45883590" to "Lxsk;->lU()Z",
            ),
            description = "Native Gemini presentation flags still present in 17.82.15; the APK has no reader for 45778998."
        ),
        HookId.GEMINI_MANAGED_PROFILE_GATE to previous.getValue(HookId.GEMINI_MANAGED_PROFILE_GATE).copy(
            className = "Laizj;"
        ),
        HookId.GEMINI_TASK_HISTORY to previous.getValue(HookId.GEMINI_TASK_HISTORY).copy(
            className = "Lapdb;",
            methodDescriptor = "(Ljava/lang/String;Lapnx;Lapdv;Lhllb;Licej;)Ljava/lang/Object;",
            methodSignatures = listOf(
                "Lapdb;->e(Lapeu;Lapnx;ZLapdv;Lhllb;Licej;)Ljava/lang/Object;"
            ),
            values = previous.getValue(HookId.GEMINI_TASK_HISTORY).values + mapOf(
                "suspendedClass" to "Licet;",
                "serviceClass" to "Laump;",
                "historyPageClass" to "Lapci;",
                "chatTokenClass" to "Lapeu;",
                "goalsPageClass" to "Lgzaf;",
                "threadClass" to "Lgzia;",
                "failureClass" to "Licau;",
                "unreadClass" to "Lhaoz;",
                "goalsMethod" to "morpheListTaskGoals",
                "olderGoalsAdapter" to "Laump;",
                "olderGoalsMethod" to "Laump;->cF(ILjava/lang/String;ILjava/lang/String;Ljava/lang/String;Lbcbw;)Ljava/lang/Object;",
                "olderGoalsDispatch" to "Laump;->dc(Laump;Ljava/lang/String;Liabv;Lj\$/time/Duration;Ljava/lang/Integer;Ljava/lang/String;Lhaox;Lgzel;Lkotlin/jvm/functions/Function1;Licej;I)Ljava/lang/Object;"
            )
        ),
        HookId.GEMINI_ACCOUNT_AVATAR to avatarTarget(
            "Lazoe;", "c", "d", "Lazof;",
            "Lfato;->j(Lfati;Ljava/lang/String;I)Lhglq;",
            "Lfato;->d:Lfauh;", "Lfato;->b:Lfast;"
        ),
        HookId.GEMINI_PRIMARY_LOCALE to primaryLocaleTarget("Laokn;", "d", "(Ljava/util/Locale;Licej;)Ljava/lang/Object;", "e", "f"),
        HookId.GEMINI_TASK_SWITCH to taskSwitchTarget("Lxqk;->d()Ljava/lang/Object;", 4),
        HookId.CONVERSATION_UPDATE_WARNING to previous.getValue(HookId.CONVERSATION_UPDATE_WARNING).copy(
            className = "Latsk;",
            methodSignatures = listOf(
                "Lanag;-><init>(Lgyxx;)V"
            ),
            values = previous.getValue(HookId.CONVERSATION_UPDATE_WARNING).values + mapOf(
                "receiverParent" to "Liaco;",
                "historyResponse" to "Lgyzk;",
                "replyResponse" to "Lgyxx;",
                "warningType" to "Lhbtr;"
            )
        ),
        HookId.DEVICE_COMPLIANCE_FEATURE to previous.getValue(HookId.DEVICE_COMPLIANCE_FEATURE).copy(
            className = "Lemlt;"
        ),
        HookId.DEVICE_COMPLIANCE_REDIRECT to previous.getValue(HookId.DEVICE_COMPLIANCE_REDIRECT).copy(
            className = "Lemlr;"
        ),
        HookId.WORK_PROFILE_BYPASS to previous.getValue(HookId.WORK_PROFILE_BYPASS).copy(
            className = "Lahwn;",
            methodDescriptor = "(Lcom/google/apps/tiktok/account/AccountId;Licej;)Ljava/lang/Object;",
            values = mapOf(
                "branchConditionReference" to "Lahwn\$f;->kv()Z"
            )
        ),
        HookId.WORK_PROFILE_ELIGIBILITY to previous.getValue(HookId.WORK_PROFILE_ELIGIBILITY).copy(
            className = "Laqag;",
            methodDescriptor = "(Licej;)Ljava/lang/Object;"
        ),
        HookId.PROCESS_NAME_REDIRECT to previous.getValue(HookId.PROCESS_NAME_REDIRECT).copy(
            className = "Lfcub;"
        ),
        HookId.MAIN_PROCESS_CHECK to previous.getValue(HookId.MAIN_PROCESS_CHECK).copy(
            className = "Lfctx;"
        ),
        HookId.GMS_SIGNATURE_BYPASS to previous.getValue(HookId.GMS_SIGNATURE_BYPASS).copy(
            className = "Ldyum;"
        ),
        HookId.GMS_CERTIFICATE_VERIFIER to previous.getValue(HookId.GMS_CERTIFICATE_VERIFIER).copy(
            className = "Ldyun;"
        ),
        HookId.GEMINI_HAPTICS to previous.getValue(HookId.GEMINI_HAPTICS).copy(
            className = "Lckhz;",
            methodDescriptor = "(Laxtl;Landroidx/preference/PreferenceScreen;Licej;)Ljava/lang/Object;",
            methodSignatures = listOf(
                "Lbymf;->a(Ljava/lang/Object;)Ljava/lang/Object;",
                "Lbymg;->a(Ljava/lang/Object;)Ljava/lang/Object;",
                "Lbyln;->a(Lbylf;)V",
                "Lbypb;->onScroll(Landroid/view/MotionEvent;Landroid/view/MotionEvent;FF)Z",
                "Lbypd;->c(Landroid/view/View;Z)V",
                "Lcern;->invokeSuspend(Ljava/lang/Object;)Ljava/lang/Object;",
                "Lbywb;->onScroll(Landroid/view/MotionEvent;Landroid/view/MotionEvent;FF)Z",
                "Lbssn;->i(Lbstf;Landroid/graphics/Point;Licgr;Lbssz;Lbkkz;)Z",
                "Lcom/google/android/apps/search/assistant/surfaces/voice/robin/ui/extensions/mediagen/editor/ui/views/EditorCanvasView;->h(Lcom/google/android/apps/search/assistant/surfaces/voice/robin/ui/extensions/mediagen/editor/ui/views/EditorCanvasView;)Licbi;",
                "Lcobr;->invokeSuspend(Ljava/lang/Object;)Ljava/lang/Object;",
                "Lcobt;->f()V",
                "Lcobt;->g()V",
                "Lcenz;->invokeSuspend(Ljava/lang/Object;)Ljava/lang/Object;",
                "Lceod;->invoke()Ljava/lang/Object;",
                "Lceol;->invokeSuspend(Ljava/lang/Object;)Ljava/lang/Object;",
                "Lceos;->invoke()Ljava/lang/Object;",
                "Lcepq;->a(Ljava/lang/Object;)Ljava/lang/Object;",
                "Lceps;->a(Ljava/lang/Object;)Ljava/lang/Object;",
                "Lcept;->invoke(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;",
                "Lceqc;->invoke()Ljava/lang/Object;",
                "Lbzzk;->a(Ljava/lang/Object;)Ljava/lang/Object;",
                "Lcaai;->invoke()Ljava/lang/Object;",
                "Lcaaw;->a(Ljava/lang/Object;)Ljava/lang/Object;",
                "Lcaay;->invoke()Ljava/lang/Object;",
                "Lcaba;->invoke()Ljava/lang/Object;",
                "Lcabj;->invokeSuspend(Ljava/lang/Object;)Ljava/lang/Object;",
                "Lcacf;->a(Ljava/lang/Object;)Ljava/lang/Object;",
                "Lcqao;->invoke()Ljava/lang/Object;"
            ),
            values = previous.getValue(HookId.GEMINI_HAPTICS).values + mapOf(
                "findPreference" to "af",
                "setKey" to "J",
                "setTitle" to "L",
                "addPreference" to "ac"
            )
        ),
        HookId.GEMINI_HAPTICS_VIBRATOR to previous.getValue(HookId.GEMINI_HAPTICS_VIBRATOR).copy(
            methodSignatures = listOf(
                "Laupm;->invokeSuspend(Ljava/lang/Object;)Ljava/lang/Object;",
                "Lbpyx;->invokeSuspend(Ljava/lang/Object;)Ljava/lang/Object;",
                "Lbpyv;->invokeSuspend(Ljava/lang/Object;)Ljava/lang/Object;",
                "Lawln;->b(Lawld;Licej;)Ljava/lang/Object;"
            ),
            values = mapOf(
                "vibrateReference" to "Lavu\$\$ExternalSyntheticApiModelOutline0;->m(Landroid/os/Vibrator;Landroid/os/VibrationEffect;)V"
            )
        ),
        HookId.GEMINI_HAPTICS_GROUPED_SETTINGS to groupedHapticsSettings.copy(className = "Lckjd;"),

        HookId.GEMINI_HAPTICS_SETTINGS_LIST to previous.getValue(HookId.GEMINI_HAPTICS_SETTINGS_LIST).copy(
            methodSignatures = listOf(
                "Lckhz;->k(Landroidx/preference/PreferenceGroup;Licej;)Ljava/lang/Object;",
                "Lckky;->I(Landroidx/preference/PreferenceGroup;Licej;)Ljava/lang/Object;"
            ),
            values = previous.getValue(HookId.GEMINI_HAPTICS_SETTINGS_LIST).values + mapOf(
                "composeGroup" to "ckiw",
                "listenerDescriptor" to "Lrrb;"
            )
        )
    )
)
