package app.morphe.patches.google.common.versions

import app.morphe.patches.google.common.HookId
import app.morphe.patches.google.conversation.conversationUpdateTarget
import app.morphe.patches.google.common.TargetSpec

private val previous = google177217.hooks

val google177620 = google177217.copy(
    versionName = "17.76.20.ve.arm64",
    versionCode = "301838242",
    inputSha256 = mapOf(
        "google-base.apk" to "4e36a04c15fac7fbcbac19bb01783a37391c324498e937cc78b876c0d12b54ae",
        "google-xxhdpi.apk" to "579c60128a50b59deaa47e32cfcdf48f1cdb599503cc0aa40eff242968ae5a28"
    ),
    validation = listOf(
        "2026-11-26: exact Play Store split variant extracted from a Google-signed installation; default MPP applied",
        "2026-11-26: API 37 emulator installed the base plus four splits; Gemini launched to sign-in",
        "2026-11-26: AndroidX switch deduplication, haptic delegation, suppression and process restart exercised in the APK",
        "Authenticated chat, Secure Folder and the conversation warning hook remain unverified for this version"
    ),
    hooks = previous + mapOf(
        HookId.GEMINI_DRIVE_SELECTION to driveTarget("Ldtco;"),
        HookId.GEMINI_LOCATION_FALLBACK to TargetSpec(
            className = "Lalyn;", methodName = "b",
            methodDescriptor = "(Lhist;)Ljava/lang/Object;", fieldName = "a", fieldType = "Landroid/content/Context;",
            values = mapOf(
                "locationCall" to "Lfbpo;->b(Lfcjm;ILcom/google/android/gms/location/CurrentLocationRequest;)Lcom/google/common/util/concurrent/ListenableFuture;",
                "exception" to "Ldhss;", "exceptionStatus" to "a",
                "statusCode" to "f"
            ),
            description = "Recover only when the fresh location API is unavailable."
        ),
        HookId.GEMINI_ASSISTANT_ACTIVATION to assistantOverlayTarget("Laiuc;", "Laiud;"),
        HookId.GEMINI_MODEL_POLICY to modelPolicyTarget(
            "Lajya;", "Lajwl;->s:Lghjc;", "Lajwl;->e:Lguic;",
            "Lggtd;->o:Lguic;", "Lggtd;->i:Z"
        ),
        HookId.GEMINI_NATIVE_UI to TargetSpec(
            expectedMatches = 41,
            values = mapOf(
                "45748996" to "Lxkr;->kO()Z",
                "45753285" to "Lxkr;->la()Z",
                "45711848" to "Lxkr;->kP()Z",
                "45716822" to "Lxjy;->id()Z",
                "45752743" to "Lhfkv;->d()Z",
                "45755069" to "Lxkr;->kW()Z",
                "45755070" to "Lxkr;->kV()Z",
                "45755071" to "Lxkr;->kX()Z",
                "45756089" to "Lxkr;->ki()Z",
                "45770026" to "Lxkr;->jj()Z",
                "45773888" to "Lxkr;->ld()Z",
                "45778998" to "Lxkm;->mg()Z",
                "45782579" to "Lxkm;->mh()Z",
                "45795017" to "Lxkm;->lB()Z",
                "45800160" to "Lxjy;->jv()Z",
                "45806255" to "Lhfko;->S(Lxie;)Z",
                "45806438" to "Lxkm;->fm()Z",
                "45806994" to "Lxkm;->lt()Z",
                "45807599" to "Lxjy;->jl()Z",
                "45808927" to "Lxkm;->eU()Z",
                "45808993" to "Lxnq;->m()Lbuqs;",
                "45819415" to "Lxkr;->it()Z",
                "45823444" to "Lxkr;->jX()Z",
                "45824422" to "Lhfkv;->as()Z",
                "45828457" to "Lhfkv;->J()Z",
                "45827031" to "Lxkm;->lL()Z",
                "45832874" to "Lxkm;->mj()Z",
                "45843081" to "Lhfkv;->at()Z",
                "45848502" to "Lhfko;->ch(Lxie;)Z",
                "45849198" to "Lhfko;->cg(Lxie;)Z",
                "45849928" to "Lxjy;->jc()Z",
                "45850339" to "Lxkm;->lF()Z",
                "45851158" to "Lxkr;->me()Z",
                "45851975" to "Lxjy;->jk()Z",
                "45857032" to "Lxkr;->kn()Z",
                "45858069" to "Lxkr;->mf()Z",
                "45877583" to "Lxfk;->eD()Lbbze;",
                "45877723" to "Lxfk;->eD()Lbbze;",
                "45878896" to "Lxif;->kR()Z",
                "45880374" to "Lxjy;->iU()Z",
                "45883590" to "Lxkm;->kq()Z",
            ),
            description = "Observed native Gemini presentation flags and exact DEX readers."
        ),
        HookId.GEMINI_MANAGED_PROFILE_GATE to TargetSpec(
            className = "Lairs;", methodName = "b", methodDescriptor = "()Z",
            anchorStrings = listOf("#FCF: Managed profile check status : %s"),
            expectedMatches = 1, description = "App-local Gemini managed-profile gate."
        ),
        HookId.GEMINI_TASK_HISTORY to TargetSpec(
            className = "Laoem;", methodName = "g",
            methodDescriptor = "(Ljava/lang/String;Laoox;Laofe;Lgscf;Lhist;)Ljava/lang/Object;",
            anchorStrings = listOf("Fetching NonPinned conversations because Pinned request"),
            methodSignatures = listOf("Laoem;->e(Laogd;Laoox;ZLaofe;Lgscf;Lhist;)Ljava/lang/Object;"),
            expectedMatches = 2,
            values = mapOf(
                "suspendedClass" to "Lhitd;",
                "suspendedField" to "a",
                "serviceField" to "c",
                "serviceClass" to "Lasta;",
                "goalsMethod" to "cr",
                "combinedHistoryField" to "h",
                "historyPageClass" to "Laodu;",
                "rowsField" to "a",
                "chatTokenField" to "b",
                "chatTokenClass" to "Laogd;",
                "goalsPageClass" to "Lggdp;",
                "goalsField" to "b",
                "goalsTokenField" to "c",
                "goalConversationsField" to "h",
                "goalConversationIdField" to "d",
                "threadIdField" to "e",
                "goalStatusField" to "d",
                "goalCreatedField" to "f",
                "goalUpdatedField" to "g",
                "goalSeenField" to "j",
                "threadClass" to "Lggkq;",
                "threadDefaultField" to "a",
                "goalTitleField" to "e",
                "goalPinnedField" to "k",
                "failureClass" to "Lhipi;",
                "failureField" to "a",
                "threadTitleField" to "f",
                "threadPinnedField" to "g",
                "threadTimeField" to "h",
                "threadUnreadField" to "j",
                "threadAgentField" to "p",
                "threadStateField" to "s",
                "unreadClass" to "Lghqe;",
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
            "Laxju;", "b", "c", "Laxjv;",
            "Lejiy;->j(Lejis;Ljava/lang/String;I)Lgniq;",
            "Lejiy;->d:Lejjr;", "Lejiy;->b:Lejid;"
        ),
        HookId.GEMINI_PRIMARY_LOCALE to primaryLocaleTarget("Lanoh;", "d", "(Ljava/util/Locale;Lhist;)Ljava/lang/Object;", "e", "f"),
        HookId.GEMINI_TASK_SWITCH to taskSwitchTarget("Lhfkv;->aZ()Z", 4),
        HookId.CONVERSATION_UPDATE_WARNING to conversationUpdateTarget(
            "Lashm;", "Lhgrf;", "Lggct;", "Lggbk;", "Lgisw;",
            listOf("Lamlm;"), receiverMethod = "J"
        ),
        HookId.DEVICE_COMPLIANCE_FEATURE to previous.getValue(HookId.DEVICE_COMPLIANCE_FEATURE).copy(
            className = "Ldvde;", methodName = "c", methodDescriptor = "()Z",
            anchorStrings = listOf("Feature is disabled!"),
            integers = mapOf("branchDistance" to 2),
            description = "Feature-disabled logging and the negated flag moved into c(); verify the XOR and branch before editing."
        ),
        HookId.DEVICE_COMPLIANCE_REDIRECT to previous.getValue(HookId.DEVICE_COMPLIANCE_REDIRECT).copy(
            className = "Ldvdc;"
        ),
        HookId.WORK_PROFILE_BYPASS to previous.getValue(HookId.WORK_PROFILE_BYPASS).copy(
            className = "Lahoz;", methodName = "u",
            methodDescriptor = "(Lcom/google/apps/tiktok/account/AccountId;Lhist;)Ljava/lang/Object;"
        ),
        HookId.WORK_PROFILE_ELIGIBILITY to previous.getValue(HookId.WORK_PROFILE_ELIGIBILITY).copy(
            className = "Laozi;", methodName = "l", methodDescriptor = "(Lhist;)Ljava/lang/Object;"
        ),
        HookId.MICROG_RUNTIME_PERMISSIONS to previous.getValue(HookId.MICROG_RUNTIME_PERMISSIONS).copy(
            description = "Insert after final IPUT_BOOLEAN o:Z (code unit 818); v0 aliases Activity."
        ),
        HookId.PROCESS_NAME_REDIRECT to previous.getValue(HookId.PROCESS_NAME_REDIRECT).copy(
            className = "Lelhw;", methodName = "b", methodDescriptor = "()Ljava/lang/String;"
        ),
        HookId.MAIN_PROCESS_CHECK to previous.getValue(HookId.MAIN_PROCESS_CHECK).copy(
            className = "Lelhs;", methodName = "b",
            description = "Anchor is in elhs.a; the provider call inside elhs.b is the main-process check."
        ),
        HookId.GMS_SIGNATURE_BYPASS to previous.getValue(HookId.GMS_SIGNATURE_BYPASS).copy(className = "Ldhsf;"),
        HookId.GMS_CERTIFICATE_VERIFIER to previous.getValue(HookId.GMS_CERTIFICATE_VERIFIER).copy(className = "Ldhsg;"),
        HookId.PACKAGE_CLONE_REDIRECT to previous.getValue(HookId.PACKAGE_CLONE_REDIRECT).copy(
            description = "Rewrite exact package references in the Google application."
        ),
        HookId.GEMINI_HAPTICS to previous.getValue(HookId.GEMINI_HAPTICS).copy(
            className = "Lcafg;",
            methodDescriptor = "(Lavyc;Landroidx/preference/PreferenceScreen;Lhist;)Ljava/lang/Object;",
            methodSignatures = listOf(
                "Lbtmy;->a(Ljava/lang/Object;)Ljava/lang/Object;",
                "Lbtow;->a(Ljava/lang/Object;)Ljava/lang/Object;",
                "Lbtmg;->a(Lbtly;)V",
                "Lbtpt;->onScroll(Landroid/view/MotionEvent;Landroid/view/MotionEvent;FF)Z",
                "Lbtpv;->c(Landroid/view/View;Z)V",
                "Lbzbc;->invokeSuspend(Ljava/lang/Object;)Ljava/lang/Object;",
                "Lbtwo;->onScroll(Landroid/view/MotionEvent;Landroid/view/MotionEvent;FF)Z",
                "Lbohr;->i(Lboid;Landroid/graphics/Point;Lhivb;Laxvh;Lbhqj;)Z",
                "Lcom/google/android/apps/search/assistant/surfaces/voice/robin/ui/extensions/mediagen/editor/ui/views/EditorCanvasView;->g(Lcom/google/android/apps/search/assistant/surfaces/voice/robin/ui/extensions/mediagen/editor/ui/views/EditorCanvasView;)Lhipw;",
                "Lcdqz;->invokeSuspend(Ljava/lang/Object;)Ljava/lang/Object;",
                "Lcdrb;->f()V",
                "Lcdrb;->g()V",
                // Guided prompt interactions.
                "Lbyxm;->invokeSuspend(Ljava/lang/Object;)Ljava/lang/Object;",
                "Lbyxq;->invoke()Ljava/lang/Object;",
                "Lbyxy;->invokeSuspend(Ljava/lang/Object;)Ljava/lang/Object;",
                "Lbyyf;->invoke()Ljava/lang/Object;",
                "Lbyzf;->a(Ljava/lang/Object;)Ljava/lang/Object;",
                "Lbyzh;->a(Ljava/lang/Object;)Ljava/lang/Object;",
                "Lbyzi;->invoke(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;",
                "Lbyzr;->invoke()Ljava/lang/Object;",
                // Home and suggested prompt interactions.
                "Lbuwu;->a(Ljava/lang/Object;)Ljava/lang/Object;",
                "Lbuxw;->invoke()Ljava/lang/Object;",
                "Lbuxz;->a(Ljava/lang/Object;)Ljava/lang/Object;",
                "Lbuyd;->invoke()Ljava/lang/Object;",
                "Lbuye;->a(Ljava/lang/Object;)Ljava/lang/Object;",
                "Lbuyq;->invokeSuspend(Ljava/lang/Object;)Ljava/lang/Object;"
            ),
            expectedMatches = 37,
            values = mapOf("findPreference" to "ae", "setKey" to "I", "setTitle" to "K",
                "addPreference" to "ab", "listenerField" to "n", "persistentField" to "w", "setChecked" to "k")
        ),
        HookId.GEMINI_HAPTICS_VIBRATOR to TargetSpec(
            anchorStrings = listOf("Ma-HapticsPlayer-Impl", "Playing haptic feedback"),
            methodSignatures = listOf(
                "Latai;->invokeSuspend(Ljava/lang/Object;)Ljava/lang/Object;",
                "Lbmfg;->invokeSuspend(Ljava/lang/Object;)Ljava/lang/Object;",
                "Lbmfj;->invokeSuspend(Ljava/lang/Object;)Ljava/lang/Object;",
                "Laurp;->b(Laurf;Lhist;)Ljava/lang/Object;"
            ),
            values = mapOf("vibrateReference" to
                "Lbv\$\$ExternalSyntheticApiModelOutline0;->m(Landroid/os/Vibrator;Landroid/os/VibrationEffect;)V"),
            expectedMatches = 4,
            description = "Gate the chat waveform player plus Live and Gemini feedback-report cues."
        ),
        HookId.GEMINI_HAPTICS_COMPOSE to previous.getValue(HookId.GEMINI_HAPTICS_COMPOSE).copy(
            className = "Lcabq;",
            integers = mapOf("registers" to 11, "viewRegister" to 7, "titleRegister" to 8,
                "geminiSettingsTitle" to 0x7f151c4c, "settingsTitle" to 0x7f151c59)
        )
    )
)
