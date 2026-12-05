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
        "2026-11-30: same-key update from 17.78.14.ve.arm64 reached Gemini sign-in on API 31 and 37"
    ),
    hooks = previous + mapOf(
        HookId.GEMINI_TASK_SWITCH to TargetSpec(
            className = "Lbmrd;", methodName = "af", methodDescriptor = "()V",
            fieldName = "j", fieldType = "Z", values = mapOf("controller" to "Lbmvw;"),
            description = "Select the native Chat / Task switch renderer without changing account availability."
        ),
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
