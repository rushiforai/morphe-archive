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
        HookId.GEMINI_TASK_SWITCH to TargetSpec(
            className = "Lbheo;", methodName = "aq", methodDescriptor = "()V",
            fieldName = "i", fieldType = "Z", values = mapOf("controller" to "Lbhjm;"),
            description = "Select the native Chat / Task switch renderer without changing account availability."
        ),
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
