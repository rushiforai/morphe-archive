// Re-derived targets for Gboard 18.8.1.1022711984-beta-arm64-v8a, kept so the next person does not
// repeat the audit. This file is input for tools/bindings/BindingAudit.java and is never compiled.
//
// Audited APK: com.google.android.inputmethod.latin_18.8.1.1022711984-beta-arm64-v8a-176124934
//
// Twelve of these are consumed by GboardAdvancedVoiceTargets.kt for Advanced Voice Typing & zh-TW punctuation.

package audits

class AdvancedVoice1880 {
    val `voiceNativeReadiness` = GboardMethodTarget(
        classType = "Lalyi;",
        name = "a",
        parameterTypes = emptyList(),
        returnType = "Z",
    )

    val `voiceFlagHolderField` = GboardFieldTarget(
        classType = "Lalyi;",
        name = "b",
        type = "Latta;",
    )

    val `voiceFlagGetter` = GboardMethodTarget(
        classType = "Latta;",
        name = "get",
        parameterTypes = emptyList(),
        returnType = "Ljava/lang/Object;",
    )

    val `voiceEligibilityConstructor` = GboardMethodTarget(
        classType = "Lalzk;",
        name = "<init>",
        parameterTypes = listOf("Landroid/content/Context;", "Lalyr;", "Langx;", "Lbctl;", "Lanen;", "Lamzh;", "Lanbg;", "Lamxa;", "Lbctl;", "Lbctl;", "Lalzp;", "Lbctl;", "Lbctl;", "Laned;", "Lampk;", "Lance;", "Lbctl;", "Lbctl;", "Lamat;", "Lalyu;", "Lbctl;", "Lbete;", "Ljava/util/Set;"),
        returnType = "V",
    )

    val `voiceMddConstructor` = GboardMethodTarget(
        classType = "Lakzk;",
        name = "<init>",
        parameterTypes = listOf("Landroid/content/Context;", "Lakzm;", "Lakyu;", "Lbete;"),
        returnType = "V",
    )

    val `voiceMddManagerField` = GboardFieldTarget(
        classType = "Lakzk;",
        name = "e",
        type = "Lbete;",
    )

    val `voiceMddRequest` = GboardMethodTarget(
        classType = "Lbffa;",
        name = "e",
        parameterTypes = listOf("Lbete;", "I", "Lbeld;", "I"),
        returnType = "Lavvx;",
    )

    val `voiceZhTwCallbackConstructor` = GboardMethodTarget(
        classType = "Lakyz;",
        name = "<init>",
        parameterTypes = listOf("Lakzk;", "Ljava/util/Locale;", "Lbeio;"),
        returnType = "V",
    )

    val `voiceFormatterConstructor` = GboardMethodTarget(
        classType = "Lalhf;",
        name = "<init>",
        parameterTypes = listOf("Ljava/util/Locale;", "Liee;", "Lamot;", "I", "Z", "Lalhn;", "Lanfy;", "Laned;", "Ljava/util/concurrent/Executor;"),
        returnType = "V",
    )

    val `voiceConfigField` = GboardFieldTarget(
        classType = "Liee;",
        name = "c",
        type = "Lidr;",
    )

    val `voiceConfigSingleton` = GboardFieldTarget(
        classType = "Lidr;",
        name = "a",
        type = "Lidr;",
    )

    val `voiceConfigGate` = GboardFieldTarget(
        classType = "Lidr;",
        name = "H",
        type = "Z",
    )
}
