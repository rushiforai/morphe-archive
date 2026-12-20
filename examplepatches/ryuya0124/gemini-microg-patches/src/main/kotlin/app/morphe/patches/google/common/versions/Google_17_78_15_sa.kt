package app.morphe.patches.google.common.versions

import app.morphe.patches.google.common.HookId
import app.morphe.patches.google.common.TargetSpec
import app.morphe.patches.google.conversation.conversationUpdateTarget

private val previous = google177814.hooks

val google177815Sa = google177814.copy(
    versionName = "17.78.15.sa.arm64",
    versionCode = "301841543",
    inputSha256 = mapOf("google-base.apk" to "f95148f95eb3480b9f585c238771b854c7319a8556830c80a7e7c0a00c1285b6"),
    validation = listOf(
        "2026-11-30: Google-signed arm64 nodpi APK, minSdk 30; DexKit candidates checked against DEX",
        "2026-11-30: 13 default patches applied; DEX and manifest verification passed",
        "2026-11-30: same-key update from 17.78.14.ve.arm64 reached Gemini sign-in on API 31 and 37",
        "2026-12-11: Enable assistant overlay applied; the same force-enable at runtime opened the Gemini overlay on an Android 13 head unit"
    ),
    hooks = previous + mapOf(
        HookId.GEMINI_DRIVE_SELECTION to driveTarget("Lejgv;"),
        HookId.GEMINI_LOCATION_FALLBACK to TargetSpec(
            className = "Laufz;", methodName = "b",
            methodDescriptor = "(Lierm;)Ljava/lang/Object;", fieldName = "a", fieldType = "Landroid/content/Context;",
            values = mapOf(
                "locationCall" to "Lfuoi;->b(Lfvih;ILcom/google/android/gms/location/CurrentLocationRequest;)Lcom/google/common/util/concurrent/ListenableFuture;",
                "exception" to "Ldxdm;", "exceptionStatus" to "a",
                "statusCode" to "f"
            ),
            description = "Recover only when the fresh location API is unavailable."
        ),
        HookId.GEMINI_ASSISTANT_ACTIVATION to assistantOverlayTarget("Laqcx;", "Laqcy;"),
        HookId.GEMINI_MODEL_POLICY to modelPolicyTarget(
            "Lasau;", "Larzf;->s:Lhbvb;", "Larzf;->e:Lhpnt;",
            "Lhbey;->o:Lhpnt;", "Lhbey;->i:Z"
        ),
        HookId.GEMINI_NATIVE_UI to TargetSpec(
            expectedMatches = 37,
            values = mapOf(
                "45748996" to "Lyeu;->me()Z",
                "45753285" to "Lyeu;->mq()Z",
                "45711848" to "Lyeu;->mf()Z",
                "45716822" to "Lydr;->kR()Z",
                "45752743" to "Libhy;->d()Z",
                "45755069" to "Lyeu;->ml()Z",
                "45755070" to "Lyeu;->mk()Z",
                "45755071" to "Lyeu;->mm()Z",
                "45756089" to "Lyeu;->ly()Z",
                "45770026" to "Lyeu;->kI()Z",
                "45773888" to "Lyeu;->ms()Z",
                "45778998" to "Lyem;->ft()Z",
                "45795017" to "Lyem;->eO()Z",
                "45800160" to "Lydp;->iy()Z",
                "45806255" to "Libhr;->i(Lybx;)Z",
                "45806994" to "Lydr;->fP()Z",
                "45807599" to "Lydr;->dN()Z",
                "45808993" to "Lyik;->l()Lcesz;",
                "45819415" to "Lyeu;->oe()Z",
                "45824422" to "Libhy;->n()Z",
                "45828457" to "Libhl;->aT()Z",
                "45827031" to "Lyem;->eX()Z",
                "45832874" to "Lyem;->fw()Z",
                "45835592" to "Libgx;->x()Z",
                "45843081" to "Libhy;->p()Z",
                "45848502" to "Libhy;->bl()Z",
                "45849198" to "Libhy;->bk()Z",
                "45849928" to "Lydr;->dA()Z",
                "45850339" to "Lyem;->eR()Z",
                "45851158" to "Lyeu;->nr()Z",
                "45851975" to "Lydr;->dL()Z",
                "45857032" to "Lyeu;->lC()Z",
                "45877583" to "Lxyp;->gT()Lblaf;",
                "45877723" to "Lxyp;->gT()Lblaf;",
                "45878896" to "Libhy;->bj()Z",
                "45880374" to "Lydr;->dq()Z",
                "45883590" to "Lyem;->gn()Z",
            ),
            description = "Observed native Gemini presentation flags and exact DEX readers."
        ),
        HookId.GEMINI_MANAGED_PROFILE_GATE to TargetSpec(
            className = "Laqab;", methodName = "b", methodDescriptor = "()Z",
            anchorStrings = listOf("#FCF: Managed profile check status : %s"),
            expectedMatches = 1, description = "App-local Gemini managed-profile gate."
        ),
        HookId.GEMINI_TASK_HISTORY to TargetSpec(
            className = "Lawql;", methodName = "g",
            methodDescriptor = "(Ljava/lang/String;Laxbl;Lawrj;Lhnga;Lierm;)Ljava/lang/Object;",
            anchorStrings = listOf("Fetching NonPinned conversations because Pinned request"),
            methodSignatures = listOf("Lawql;->e(Lawsm;Laxbl;ZLawrj;Lhnga;Lierm;)Ljava/lang/Object;"),
            expectedMatches = 2,
            values = mapOf(
                "suspendedClass" to "Lierw;",
                "suspendedField" to "a",
                "serviceField" to "c",
                "serviceClass" to "Lbbnn;",
                "goalsMethod" to "cx",
                "combinedHistoryField" to "h",
                "historyPageClass" to "Lawps;",
                "rowsField" to "a",
                "chatTokenField" to "b",
                "chatTokenClass" to "Lawsm;",
                "goalsPageClass" to "Lhaoy;",
                "goalsField" to "b",
                "goalsTokenField" to "c",
                "goalConversationsField" to "h",
                "goalConversationIdField" to "d",
                "threadIdField" to "e",
                "goalStatusField" to "d",
                "goalCreatedField" to "f",
                "goalUpdatedField" to "g",
                "goalSeenField" to "j",
                "threadClass" to "Lhawd;",
                "threadDefaultField" to "a",
                "goalTitleField" to "e",
                "goalPinnedField" to "k",
                "failureClass" to "Lieob;",
                "failureField" to "a",
                "threadTitleField" to "f",
                "threadPinnedField" to "g",
                "threadTimeField" to "i",
                "threadUnreadField" to "k",
                "threadAgentField" to "q",
                "threadStateField" to "t",
                "unreadClass" to "Lhccg;",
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
            "Lbgie;", "b", "c", "Lbgif;",
            "Lezyj;->j(Lezyg;Ljava/lang/String;I)Lhifg;",
            "Lezyj;->d:Lezzc;", "Lezyj;->b:Lezxs;"
        ),
        HookId.GEMINI_PRIMARY_LOCALE to primaryLocaleTarget("Lavzk;", "d", "(Ljava/util/Locale;Lierm;)Ljava/lang/Object;", "e", "f"),
        HookId.GEMINI_TASK_SWITCH to taskSwitchTarget("Libhy;->aX()Z", 4),
        HookId.CONVERSATION_UPDATE_WARNING to conversationUpdateTarget(
            "Lbazc;", "Licpc;", "Lhaob;", "Lhamp;", "Lhdgh;",
            listOf("Lautq;")
        ),
        HookId.DEVICE_COMPLIANCE_FEATURE to previous.getValue(HookId.DEVICE_COMPLIANCE_FEATURE).copy(
            className = "Lelmu;"
        ),
        HookId.DEVICE_COMPLIANCE_REDIRECT to previous.getValue(HookId.DEVICE_COMPLIANCE_REDIRECT).copy(
            className = "Lelms;"
        ),
        HookId.WORK_PROFILE_BYPASS to previous.getValue(HookId.WORK_PROFILE_BYPASS).copy(
            className = "Laowp;",
            methodDescriptor = "(Lcom/google/apps/tiktok/account/AccountId;Lierm;)Ljava/lang/Object;"
        ),
        HookId.WORK_PROFILE_ELIGIBILITY to previous.getValue(HookId.WORK_PROFILE_ELIGIBILITY).copy(
            className = "Laxmi;", methodDescriptor = "(Lierm;)Ljava/lang/Object;"
        ),
        HookId.MICROG_RUNTIME_PERMISSIONS to previous.getValue(HookId.MICROG_RUNTIME_PERMISSIONS).copy(
            fieldName = "d",
            description = "Insert after the final IPUT_BOOLEAN d:Z at code unit 896 while v0 still contains the Activity."
        ),
        HookId.PROCESS_NAME_REDIRECT to previous.getValue(HookId.PROCESS_NAME_REDIRECT).copy(className = "Lfbzg;"),
        HookId.MAIN_PROCESS_CHECK to previous.getValue(HookId.MAIN_PROCESS_CHECK).copy(
            className = "Lfbzc;",
            description = "The anchor is in fbzc.a; fbzc.b compares the provider's result against the main process name."
        ),
        HookId.GMS_SIGNATURE_BYPASS to previous.getValue(HookId.GMS_SIGNATURE_BYPASS).copy(className = "Ldxcv;"),
        HookId.GMS_CERTIFICATE_VERIFIER to previous.getValue(HookId.GMS_CERTIFICATE_VERIFIER).copy(className = "Ldxcw;"),
        HookId.GEMINI_HAPTICS to previous.getValue(HookId.GEMINI_HAPTICS).copy(
            className = "Lcjyq;",
            methodDescriptor = "(Lbevh;Landroidx/preference/PreferenceScreen;Lierm;)Ljava/lang/Object;",
            methodSignatures = listOf(
                "Lcdoj;->invoke(Ljava/lang/Object;)Ljava/lang/Object;",
                "Lcdok;->invoke(Ljava/lang/Object;)Ljava/lang/Object;",
                "Lcdnr;->a(Lcdnj;)V",
                "Lcdrf;->onScroll(Landroid/view/MotionEvent;Landroid/view/MotionEvent;FF)Z",
                "Lcdrh;->c(Landroid/view/View;Z)V",
                "Lcjjm;->invokeSuspend(Ljava/lang/Object;)Ljava/lang/Object;",
                "Lcdya;->onScroll(Landroid/view/MotionEvent;Landroid/view/MotionEvent;FF)Z",
                "Lbycg;->i(Lbycs;Landroid/graphics/Point;Liett;Lbgur;Lbquq;)Z",
                "Lcom/google/android/apps/search/assistant/surfaces/voice/robin/ui/extensions/mediagen/editor/ui/views/EditorCanvasView;->g(Lcom/google/android/apps/search/assistant/surfaces/voice/robin/ui/extensions/mediagen/editor/ui/views/EditorCanvasView;)Lieop;",
                "Lcnqe;->invokeSuspend(Ljava/lang/Object;)Ljava/lang/Object;",
                "Lcnqg;->f()V",
                "Lcnqg;->g()V",
                // Guided prompt interactions.
                "Lcjfy;->invokeSuspend(Ljava/lang/Object;)Ljava/lang/Object;",
                "Lcjgc;->invoke()Ljava/lang/Object;",
                "Lcjgk;->invokeSuspend(Ljava/lang/Object;)Ljava/lang/Object;",
                "Lcjgr;->invoke()Ljava/lang/Object;",
                "Lcjhp;->invoke(Ljava/lang/Object;)Ljava/lang/Object;",
                "Lcjhr;->invoke(Ljava/lang/Object;)Ljava/lang/Object;",
                "Lcjhs;->invoke(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;",
                "Lcjib;->invoke()Ljava/lang/Object;",
                // Home and suggested prompt interactions.
                "Lcfam;->invoke(Ljava/lang/Object;)Ljava/lang/Object;",
                "Lcfbm;->invoke()Ljava/lang/Object;",
                "Lcfcb;->invoke(Ljava/lang/Object;)Ljava/lang/Object;",
                "Lcfcd;->invoke()Ljava/lang/Object;",
                "Lcfcf;->invoke()Ljava/lang/Object;",
                "Lcfcn;->invokeSuspend(Ljava/lang/Object;)Ljava/lang/Object;",
                "Lcfdj;->invoke(Ljava/lang/Object;)Ljava/lang/Object;",
                "Lcpot;->invoke()Ljava/lang/Object;"
            ),
            values = previous.getValue(HookId.GEMINI_HAPTICS).values + mapOf(
                "findPreference" to "ah", "setTitle" to "M", "addPreference" to "ae", "setChecked" to "j",
                "applicationClass" to "Lcom/google/android/apps/gsa/binaries/satin/app/SatinMultiprocessRoot_Application;"
            )
        ),
        HookId.GEMINI_HAPTICS_VIBRATOR to previous.getValue(HookId.GEMINI_HAPTICS_VIBRATOR).copy(
            methodSignatures = listOf(
                "Lbbvd;->invokeSuspend(Ljava/lang/Object;)Ljava/lang/Object;",
                "Lbvyn;->invokeSuspend(Ljava/lang/Object;)Ljava/lang/Object;",
                "Lbvyq;->invokeSuspend(Ljava/lang/Object;)Ljava/lang/Object;",
                "Lbdnp;->b(Lbdnf;Lierm;)Ljava/lang/Object;"
            ),
            values = mapOf("vibrateReference" to
                "Lbv\$\$ExternalSyntheticApiModelOutline0;->m(Landroid/os/Vibrator;Landroid/os/VibrationEffect;)V")
        ),
        HookId.GEMINI_HAPTICS_GROUPED_SETTINGS to groupedHapticsSettings.copy(className = "Lcjzx;"),

        HookId.GEMINI_HAPTICS_SETTINGS_LIST to previous.getValue(HookId.GEMINI_HAPTICS_SETTINGS_LIST).copy(
            methodSignatures = listOf(
                "Lcjyq;->j(Landroidx/preference/PreferenceGroup;Lierm;)Ljava/lang/Object;",
                "Lckbt;->J(Landroidx/preference/PreferenceGroup;Lierm;)Ljava/lang/Object;"
            ),
            values = previous.getValue(HookId.GEMINI_HAPTICS_SETTINGS_LIST).values + mapOf(
                "composeGroup" to "cjzq", "listenerDescriptor" to "Lrpx;", "setChecked" to "j"
            )
        )
    )
)
