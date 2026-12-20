package app.morphe.patches.google.common.versions

import app.morphe.patches.google.common.HookId

private val previous = google178018Ve.hooks

val google178019Ve = google178018Ve.copy(
    versionName = "17.80.19.ve.arm64",
    versionCode = "301844642",
    inputSha256 = mapOf("google-base.apk" to "d51dc2d3504cec5cbcf3b84fbf912dba56cd1f854a132e3ed274b433de0703b3"),
    validation = listOf(
        "2026-12-09: Google-signed nodpi APK, SDK 30; DexKit and DEX comparison to 17.80.18.ve.arm64",
        "2026-12-09: 18 default patches and static checks passed, including the 512 MiB MPP run",
        "2026-12-09: Android 12 and 17 reached Gemini sign-in with launcher 361"
    ),
    hooks = previous + mapOf(
        HookId.GEMINI_DRIVE_SELECTION to driveTarget("Lefit;"),
        HookId.GEMINI_LOCATION_FALLBACK to previous.getValue(HookId.GEMINI_LOCATION_FALLBACK).copy(
            className = "Lamiq;",
            methodDescriptor = "(Lhwqc;)Ljava/lang/Object;",
            values = previous.getValue(HookId.GEMINI_LOCATION_FALLBACK).values + mapOf(
                "locationCall" to "Lfona;->b(Lfphi;ILcom/google/android/gms/location/CurrentLocationRequest;)Lcom/google/common/util/concurrent/ListenableFuture;",
                "exception" to "Ldtwf;"
            )
        ),
        HookId.GEMINI_ASSISTANT_ACTIVATION to assistantOverlayTarget("Lajbv;", "Lajbw;"),
        HookId.GEMINI_MODEL_POLICY to modelPolicyTarget(
            "Lakcq;", "Lakbb;->s:Lguys;", "Lakbb;->e:Lhidf;",
            "Lguie;->o:Lhidf;", "Lguie;->i:Z"
        ),
        HookId.GEMINI_NATIVE_UI to previous.getValue(HookId.GEMINI_NATIVE_UI).copy(
            values = mapOf(
                "45753285" to "Lxrl;->mx()Z",
                "45711848" to "Lxrl;->mm()Z",
                "45716822" to "Lxqr;->iu()Z",
                "45752743" to "Lhthv;->d()Z",
                "45755069" to "Lxrl;->mt()Z",
                "45755070" to "Lxrl;->ms()Z",
                "45755071" to "Lxrl;->mu()Z",
                "45756089" to "Lxrl;->lL()Z",
                "45770026" to "Lxrl;->kQ()Z",
                "45773888" to "Lxrl;->mz()Z",
                "45778998" to "Lxrk;->be()Z",
                "45795017" to "Lxre;->mg()Z",
                "45800160" to "Lxqr;->jS()Z",
                "45806255" to "Lhtho;->x(Lxpd;)Z",
                "45806994" to "Lxre;->ee()Z",
                "45807599" to "Lxqr;->jF()Z",
                "45808993" to "Lxuk;->l()Lbyfl;",
                "45819415" to "Lxrl;->oi()Z",
                "45828457" to "Lhthv;->ah()Z",
                "45827031" to "Lxre;->mn()Z",
                "45832874" to "Lxrk;->bg()Z",
                "45835592" to "Lhtgr;->d()Z",
                "45843081" to "Lhtho;->ay(Lxpd;)Z",
                "45848502" to "Lhtho;->aN(Lxpd;)Z",
                "45849928" to "Lxrl;->kW()Z",
                "45851158" to "Lxrl;->nz()Z",
                "45851975" to "Lxqr;->jD()Z",
                "45857032" to "Lxrl;->lP()Z",
                "45877583" to "Lxmf;->ew()Lbdqs;",
                "45877723" to "Lxmf;->ew()Lbdqs;",
                "45880374" to "Lxqr;->jm()Z",
                "45883590" to "Lxre;->kW()Z",
            )
        ),
        HookId.GEMINI_MANAGED_PROFILE_GATE to previous.getValue(HookId.GEMINI_MANAGED_PROFILE_GATE).copy(
            className = "Laizk;"
        ),
        HookId.GEMINI_TASK_HISTORY to previous.getValue(HookId.GEMINI_TASK_HISTORY).copy(
            className = "Laowe;",
            methodDescriptor = "(Ljava/lang/String;Laphb;Laowy;Lhfwz;Lhwqc;)Ljava/lang/Object;",
            methodSignatures = listOf(
                "Laowe;->e(Laoxy;Laphb;ZLaowy;Lhfwz;Lhwqc;)Ljava/lang/Object;"
            ),
            values = previous.getValue(HookId.GEMINI_TASK_HISTORY).values + mapOf(
                "suspendedClass" to "Lhwqm;",
                "serviceClass" to "Latyp;",
                "historyPageClass" to "Laovl;",
                "chatTokenClass" to "Laoxy;",
                "goalsPageClass" to "Lgtrw;",
                "threadClass" to "Lgtzh;",
                "failureClass" to "Lhwmo;",
                "unreadClass" to "Lgvfz;"
            )
        ),
        HookId.GEMINI_ACCOUNT_AVATAR to avatarTarget(
            "Layzg;", "c", "d", "Layzh;",
            "Levvu;->j(Levvr;Ljava/lang/String;I)Lhbca;",
            "Levvu;->d:Levwn;", "Levvu;->b:Levvd;"
        ),
        HookId.GEMINI_PRIMARY_LOCALE to primaryLocaleTarget("Laoeg;", "d", "(Ljava/util/Locale;Lhwqc;)Ljava/lang/Object;", "e", "f"),
        HookId.GEMINI_TASK_SWITCH to taskSwitchTarget("Lhtgr;->bb()Z", 4),
        HookId.CONVERSATION_UPDATE_WARNING to previous.getValue(HookId.CONVERSATION_UPDATE_WARNING).copy(
            className = "Lathz;",
            methodSignatures = listOf(
                "Lamwc;-><init>(Lgtpo;)V"
            ),
            values = previous.getValue(HookId.CONVERSATION_UPDATE_WARNING).values + mapOf(
                "receiverParent" to "Lhuoh;",
                "historyResponse" to "Lgtqz;",
                "replyResponse" to "Lgtpo;",
                "warningType" to "Lgwkj;"
            )
        ),
        HookId.DEVICE_COMPLIANCE_FEATURE to previous.getValue(HookId.DEVICE_COMPLIANCE_FEATURE).copy(
            className = "Lehpm;"
        ),
        HookId.DEVICE_COMPLIANCE_REDIRECT to previous.getValue(HookId.DEVICE_COMPLIANCE_REDIRECT).copy(
            className = "Lehpk;"
        ),
        HookId.WORK_PROFILE_BYPASS to previous.getValue(HookId.WORK_PROFILE_BYPASS).copy(
            className = "Lahvx;",
            methodDescriptor = "(Lcom/google/apps/tiktok/account/AccountId;Lhwqc;)Ljava/lang/Object;",
            values = mapOf(
                "branchConditionReference" to "Lahvx\$f;->kg()Z"
            )
        ),
        HookId.WORK_PROFILE_ELIGIBILITY to previous.getValue(HookId.WORK_PROFILE_ELIGIBILITY).copy(
            className = "Lapti;",
            methodDescriptor = "(Lhwqc;)Ljava/lang/Object;"
        ),
        HookId.PROCESS_NAME_REDIRECT to previous.getValue(HookId.PROCESS_NAME_REDIRECT).copy(
            className = "Lexuy;"
        ),
        HookId.MAIN_PROCESS_CHECK to previous.getValue(HookId.MAIN_PROCESS_CHECK).copy(
            className = "Lexuu;"
        ),
        HookId.GMS_SIGNATURE_BYPASS to previous.getValue(HookId.GMS_SIGNATURE_BYPASS).copy(
            className = "Ldtvs;"
        ),
        HookId.GMS_CERTIFICATE_VERIFIER to previous.getValue(HookId.GMS_CERTIFICATE_VERIFIER).copy(
            className = "Ldtvt;"
        ),
        HookId.GEMINI_HAPTICS to previous.getValue(HookId.GEMINI_HAPTICS).copy(
            className = "Lcigl;",
            methodDescriptor = "(Laxhm;Landroidx/preference/PreferenceScreen;Lhwqc;)Ljava/lang/Object;",
            methodSignatures = listOf(
                "Lbxbl;->a(Ljava/lang/Object;)Ljava/lang/Object;",
                "Lbxbm;->a(Ljava/lang/Object;)Ljava/lang/Object;",
                "Lbxat;->a(Lbxal;)V",
                "Lbxej;->onScroll(Landroid/view/MotionEvent;Landroid/view/MotionEvent;FF)Z",
                "Lbxel;->c(Landroid/view/View;Z)V",
                "Lcdal;->invokeSuspend(Ljava/lang/Object;)Ljava/lang/Object;",
                "Lbxld;->onScroll(Landroid/view/MotionEvent;Landroid/view/MotionEvent;FF)Z",
                "Lbrhy;->i(Lbrip;Landroid/graphics/Point;Lhwsk;Lazmd;Lbjsx;)Z",
                "Lcom/google/android/apps/search/assistant/surfaces/voice/robin/ui/extensions/mediagen/editor/ui/views/EditorCanvasView;->g(Lcom/google/android/apps/search/assistant/surfaces/voice/robin/ui/extensions/mediagen/editor/ui/views/EditorCanvasView;)Lhwnc;",
                "Lcmai;->invokeSuspend(Ljava/lang/Object;)Ljava/lang/Object;",
                "Lclxt;->f()V",
                "Lclxt;->g()V",
                "Lccww;->invokeSuspend(Ljava/lang/Object;)Ljava/lang/Object;",
                "Lccxa;->invoke()Ljava/lang/Object;",
                "Lccxj;->invokeSuspend(Ljava/lang/Object;)Ljava/lang/Object;",
                "Lccxq;->invoke()Ljava/lang/Object;",
                "Lccyo;->a(Ljava/lang/Object;)Ljava/lang/Object;",
                "Lccyq;->a(Ljava/lang/Object;)Ljava/lang/Object;",
                "Lccyr;->invoke(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;",
                "Lccza;->invoke()Ljava/lang/Object;",
                "Lbynv;->a(Ljava/lang/Object;)Ljava/lang/Object;",
                "Lbyoq;->invoke()Ljava/lang/Object;",
                "Lbypf;->a(Ljava/lang/Object;)Ljava/lang/Object;",
                "Lbyph;->invoke()Ljava/lang/Object;",
                "Lbypj;->invoke()Ljava/lang/Object;",
                "Lbyps;->invokeSuspend(Ljava/lang/Object;)Ljava/lang/Object;",
                "Lbyqn;->a(Ljava/lang/Object;)Ljava/lang/Object;",
                "Lcnvh;->invoke()Ljava/lang/Object;"
            )
        ),
        HookId.GEMINI_HAPTICS_VIBRATOR to previous.getValue(HookId.GEMINI_HAPTICS_VIBRATOR).copy(
            methodSignatures = listOf(
                "Laugh;->invokeSuspend(Ljava/lang/Object;)Ljava/lang/Object;",
                "Lbpda;->invokeSuspend(Ljava/lang/Object;)Ljava/lang/Object;",
                "Lbpcy;->invokeSuspend(Ljava/lang/Object;)Ljava/lang/Object;",
                "Lavzn;->b(Lavzd;Lhwqc;)Ljava/lang/Object;"
            )
        ),
        HookId.GEMINI_HAPTICS_GROUPED_SETTINGS to groupedHapticsSettings.copy(className = "Lcihs;"),

        HookId.GEMINI_HAPTICS_SETTINGS_LIST to previous.getValue(HookId.GEMINI_HAPTICS_SETTINGS_LIST).copy(
            methodSignatures = listOf(
                "Lcigl;->k(Landroidx/preference/PreferenceGroup;Lhwqc;)Ljava/lang/Object;",
                "Lcijn;->I(Landroidx/preference/PreferenceGroup;Lhwqc;)Ljava/lang/Object;"
            ),
            values = previous.getValue(HookId.GEMINI_HAPTICS_SETTINGS_LIST).values + mapOf(
                "composeGroup" to "cihl",
                "listenerDescriptor" to "Lrov;"
            )
        )
    )
)
