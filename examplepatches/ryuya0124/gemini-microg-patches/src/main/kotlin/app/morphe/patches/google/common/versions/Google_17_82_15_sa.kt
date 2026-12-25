package app.morphe.patches.google.common.versions

import app.morphe.patches.google.common.HookId

private val previous = google178215Ve.hooks

val google178215Sa = google178215Ve.copy(
    versionName = "17.82.15.sa.arm64",
    versionCode = "301847841",
    inputSha256 = mapOf("google-base.apk" to "5f4f900cf3448ec8ec7614d49ab59993b1f2919a517872794e73ba72c1ced2ef"),
    validation = listOf(
        "2026-12-12: Google-signed arm64-v8a nodpi standalone APK, minSdk 30; DexKit and DEX comparison with VE and previous SA inputs",
        "2026-12-12: 18 default patches and APK verification passed; Android 12 and 17 reached Gemini sign-in and passed grouped haptics and Task history bridge probes"
    ),
    hooks = previous + mapOf(
        HookId.GEMINI_VOICE_LANGUAGES to voiceLanguagesTarget("Laqhb;"),
        HookId.GEMINI_DRIVE_SELECTION to driveTarget("Lemop;"),
        HookId.GEMINI_LOCATION_FALLBACK to previous.getValue(HookId.GEMINI_LOCATION_FALLBACK).copy(
            className = "Laokf;",
            methodDescriptor = "(Lifmt;)Ljava/lang/Object;",
            values = previous.getValue(HookId.GEMINI_LOCATION_FALLBACK).values + mapOf(
                "locationCall" to "Lfwnr;->b(Lfxid;ILcom/google/android/gms/location/CurrentLocationRequest;)Lcom/google/common/util/concurrent/ListenableFuture;",
                "exception" to "Lebed;"
            )
        ),
        HookId.GEMINI_ASSISTANT_ACTIVATION to assistantOverlayTarget("Lakyi;", "Lakyj;"),
        HookId.GEMINI_MODEL_POLICY to modelPolicyTarget(
            "Lalzc;", "Lalxn;->r:Lhdmu;", "Lalxn;->e:Lhqyk;",
            "Lhcwe;->o:Lhqyk;", "Lhcwe;->i:Z"
        ),
        HookId.GEMINI_NATIVE_UI to previous.getValue(HookId.GEMINI_NATIVE_UI).copy(
            // The merged reader loads the namespace before dispatching to the flag-specific branch.
            integers = mapOf("45835592" to 2),
            values = mapOf(
                "45753285" to "Lxtr;->mm()Z",
                "45711848" to "Lxtr;->mb()Z",
                "45716822" to "Lxsv;->je()Z",
                "45752743" to "Licfw;->c()Z",
                "45755069" to "Lxtr;->mh()Z",
                "45755070" to "Lxtr;->mg()Z",
                "45755071" to "Lxtr;->mj()Z",
                "45756089" to "Lxtr;->lx()Z",
                "45770026" to "Lxsv;->cx()Lbtyu;",
                "45773888" to "Lxtr;->mo()Z",
                "45795017" to "Lxtq;->dr()Z",
                "45800160" to "Lxth;->ja()Z",
                "45806255" to "Licfw;->u()Z",
                "45806994" to "Lxth;->fx()Z",
                "45807599" to "Lxth;->hJ()Z",
                "45808993" to "Lxww;->l()Lcbsp;",
                "45819415" to "Lxtr;->lB()Z",
                "45828457" to "Licfq;->af(Lxrh;)Z",
                "45827031" to "Lxtq;->dx()Z",
                "45832874" to "Lxtq;->dQ()Z",
                "45835592" to "Lxsu;->p()Ljava/lang/Object;",
                "45843081" to "Licfq;->aP(Lxrh;)Z",
                "45848502" to "Licfq;->bZ(Lxrh;)Z",
                "45849928" to "Lxtr;->hQ()Z",
                "45851158" to "Lxtr;->ns()Z",
                "45851975" to "Lxth;->hC()Z",
                "45857032" to "Lxtr;->lC()Z",
                "45877583" to "Lxoh;->es()Lbgaw;",
                "45877723" to "Lxoh;->es()Lbgaw;",
                "45880374" to "Lxsv;->kt()Z",
                "45883590" to "Lxth;->ma()Z",
            )
        ),
        HookId.GEMINI_MANAGED_PROFILE_GATE to previous.getValue(HookId.GEMINI_MANAGED_PROFILE_GATE).copy(
            className = "Lakvz;"
        ),
        HookId.GEMINI_TASK_HISTORY to previous.getValue(HookId.GEMINI_TASK_HISTORY).copy(
            className = "Larbh;",
            methodDescriptor = "(Ljava/lang/String;Larmc;Larca;Lhosf;Lifmt;)Ljava/lang/Object;",
            methodSignatures = listOf(
                "Larbh;->e(Larda;Larmc;ZLarca;Lhosf;Lifmt;)Ljava/lang/Object;"
            ),
            values = previous.getValue(HookId.GEMINI_TASK_HISTORY).values + mapOf(
                "suspendedClass" to "Lifnd;",
                "serviceClass" to "Lawlw;",
                "historyPageClass" to "Larao;",
                "chatTokenClass" to "Larda;",
                "goalsPageClass" to "Lhcfl;",
                "threadClass" to "Lhcnh;",
                "failureClass" to "Lifjh;",
                "unreadClass" to "Lhduc;",
                "olderGoalsAdapter" to "Lawlw;",
                "olderGoalsMethod" to "Lawlw;->cG(ILjava/lang/String;ILjava/lang/String;Ljava/lang/String;Lbecd;)Ljava/lang/Object;",
                "olderGoalsDispatch" to "Lawlw;->dc(Lawlw;Ljava/lang/String;Lidkt;Lj\$/time/Duration;Ljava/lang/Integer;Ljava/lang/String;Lhdua;Lhcjs;Lkotlin/jvm/functions/Function1;Lifmt;I)Ljava/lang/Object;"
            )
        ),
        HookId.GEMINI_ACCOUNT_AVATAR to avatarTarget(
            "Lbbns;", "c", "d", "Lbbnt;",
            "Lfdeh;->j(Lfdeb;Ljava/lang/String;I)Lhjsr;",
            "Lfdeh;->d:Lfdfa;", "Lfdeh;->b:Lfddm;"
        ),
        HookId.GEMINI_PRIMARY_LOCALE to primaryLocaleTarget("Laqio;", "d", "(Ljava/util/Locale;Lifmt;)Ljava/lang/Object;", "e", "f"),
        HookId.GEMINI_TASK_SWITCH to taskSwitchTarget("Licey;->bv()Z", 4),
        HookId.CONVERSATION_UPDATE_WARNING to previous.getValue(HookId.CONVERSATION_UPDATE_WARNING).copy(
            className = "Lavrm;",
            methodSignatures = listOf(
                "Laoyc;-><init>(Lhcdd;)V"
            ),
            values = previous.getValue(HookId.CONVERSATION_UPDATE_WARNING).values + mapOf(
                "receiverParent" to "Lidlm;",
                "historyResponse" to "Lhceq;",
                "replyResponse" to "Lhcdd;",
                "warningType" to "Lhezb;"
            )
        ),
        HookId.DEVICE_COMPLIANCE_FEATURE to previous.getValue(HookId.DEVICE_COMPLIANCE_FEATURE).copy(
            className = "Leowq;"
        ),
        HookId.DEVICE_COMPLIANCE_REDIRECT to previous.getValue(HookId.DEVICE_COMPLIANCE_REDIRECT).copy(
            className = "Leowo;"
        ),
        HookId.WORK_PROFILE_BYPASS to previous.getValue(HookId.WORK_PROFILE_BYPASS).copy(
            className = "Lajta;",
            methodDescriptor = "(Lcom/google/apps/tiktok/account/AccountId;Lifmt;)Ljava/lang/Object;",
            values = mapOf(
                "branchConditionReference" to "Lajta\$f;->kv()Z"
            )
        ),
        HookId.WORK_PROFILE_ELIGIBILITY to previous.getValue(HookId.WORK_PROFILE_ELIGIBILITY).copy(
            className = "Laryl;",
            methodDescriptor = "(Lifmt;)Ljava/lang/Object;"
        ),
        HookId.PROCESS_NAME_REDIRECT to previous.getValue(HookId.PROCESS_NAME_REDIRECT).copy(
            className = "Lfffo;"
        ),
        HookId.MAIN_PROCESS_CHECK to previous.getValue(HookId.MAIN_PROCESS_CHECK).copy(
            className = "Lfffk;"
        ),
        HookId.GMS_SIGNATURE_BYPASS to previous.getValue(HookId.GMS_SIGNATURE_BYPASS).copy(
            className = "Lebdm;"
        ),
        HookId.GMS_CERTIFICATE_VERIFIER to previous.getValue(HookId.GMS_CERTIFICATE_VERIFIER).copy(
            className = "Lebdn;",
            methodSignatures = listOf(
                "b(Ljava/lang/String;)Z",
                "c(I)Z",
                "d(Landroid/content/pm/PackageInfo;Z)Z"
            )
        ),
        HookId.GEMINI_HAPTICS to previous.getValue(HookId.GEMINI_HAPTICS).copy(
            className = "Lcmki;",
            methodDescriptor = "(Lazsw;Landroidx/preference/PreferenceScreen;Lifmt;)Ljava/lang/Object;",
            methodSignatures = listOf(
                "Lcaof;->a(Ljava/lang/Object;)Ljava/lang/Object;",
                "Lcaog;->a(Ljava/lang/Object;)Ljava/lang/Object;",
                "Lcann;->a(Lcanf;)V",
                "Lcarb;->onScroll(Landroid/view/MotionEvent;Landroid/view/MotionEvent;FF)Z",
                "Lcard;->c(Landroid/view/View;Z)V",
                "Lcgts;->invokeSuspend(Ljava/lang/Object;)Ljava/lang/Object;",
                "Lcayc;->onScroll(Landroid/view/MotionEvent;Landroid/view/MotionEvent;FF)Z",
                "Lbuud;->i(Lbuuv;Landroid/graphics/Point;Lifpa;Lbuup;Lbmlv;)Z",
                "Lcom/google/android/apps/search/assistant/surfaces/voice/robin/ui/extensions/mediagen/editor/ui/views/EditorCanvasView;->h(Lcom/google/android/apps/search/assistant/surfaces/voice/robin/ui/extensions/mediagen/editor/ui/views/EditorCanvasView;)Lifjv;",
                "Lcqef;->invokeSuspend(Ljava/lang/Object;)Ljava/lang/Object;",
                "Lcqeh;->f()V",
                "Lcqeh;->g()V",
                "Lcgqe;->invokeSuspend(Ljava/lang/Object;)Ljava/lang/Object;",
                "Lcgqi;->invoke()Ljava/lang/Object;",
                "Lcgqq;->invokeSuspend(Ljava/lang/Object;)Ljava/lang/Object;",
                "Lcgqx;->invoke()Ljava/lang/Object;",
                "Lcgrv;->a(Ljava/lang/Object;)Ljava/lang/Object;",
                "Lcgrx;->a(Ljava/lang/Object;)Ljava/lang/Object;",
                "Lcgry;->invoke(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;",
                "Lcgsh;->invoke()Ljava/lang/Object;",
                "Lccbm;->a(Ljava/lang/Object;)Ljava/lang/Object;",
                "Lccck;->invoke()Ljava/lang/Object;",
                "Lcccy;->a(Ljava/lang/Object;)Ljava/lang/Object;",
                "Lccda;->invoke()Ljava/lang/Object;",
                "Lccdc;->invoke()Ljava/lang/Object;",
                "Lccdl;->invokeSuspend(Ljava/lang/Object;)Ljava/lang/Object;",
                "Lcceh;->a(Ljava/lang/Object;)Ljava/lang/Object;",
                "Lcsdf;->invoke()Ljava/lang/Object;"
            ),
            values = previous.getValue(HookId.GEMINI_HAPTICS).values + mapOf(
                "applicationClass" to "Lcom/google/android/apps/gsa/binaries/satin/app/SatinMultiprocessRoot_Application;"
            )
        ),
        HookId.GEMINI_HAPTICS_VIBRATOR to previous.getValue(HookId.GEMINI_HAPTICS_VIBRATOR).copy(
            methodSignatures = listOf(
                "Lawot;->invokeSuspend(Ljava/lang/Object;)Ljava/lang/Object;",
                "Lbsal;->invokeSuspend(Ljava/lang/Object;)Ljava/lang/Object;",
                "Lbsaj;->invokeSuspend(Ljava/lang/Object;)Ljava/lang/Object;",
                "Laykw;->b(Laykm;Lifmt;)Ljava/lang/Object;"
            ),
            values = mapOf(
                "vibrateReference" to "Lavs\$\$ExternalSyntheticApiModelOutline0;->m(Landroid/os/Vibrator;Landroid/os/VibrationEffect;)V"
            )
        ),
        HookId.GEMINI_HAPTICS_GROUPED_SETTINGS to previous.getValue(HookId.GEMINI_HAPTICS_GROUPED_SETTINGS).copy(
            className = "Lcmlm;"
        ),
        HookId.GEMINI_HAPTICS_SETTINGS_LIST to previous.getValue(HookId.GEMINI_HAPTICS_SETTINGS_LIST).copy(
            methodSignatures = listOf(
                "Lcmki;->k(Landroidx/preference/PreferenceGroup;Lifmt;)Ljava/lang/Object;",
                "Lcmnh;->I(Landroidx/preference/PreferenceGroup;Lifmt;)Ljava/lang/Object;"
            ),
            values = previous.getValue(HookId.GEMINI_HAPTICS_SETTINGS_LIST).values + mapOf(
                "listenerDescriptor" to "Lrrc;",
                "composeGroup" to "cmlf"
            )
        )
    )
)
