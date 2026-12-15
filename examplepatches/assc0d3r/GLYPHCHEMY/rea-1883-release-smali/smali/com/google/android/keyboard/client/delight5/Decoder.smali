.class public Lcom/google/android/keyboard/client/delight5/Decoder;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lobz;
.implements Lqlj;


# static fields
.field public static final TAG:Ljava/lang/String; = "Delight5Decoder"

.field private static final logger:Lxin;


# instance fields
.field private final appContext:Landroid/content/Context;

.field private volatile currentDecodeMode:Lzaz;

.field private final currentDecoderConfiguration:Ljava/util/concurrent/atomic/AtomicReference;

.field private final decoderExperimentParamsMap:Lj$/util/concurrent/ConcurrentHashMap;

.field final hasNativeDecoder:Ljava/util/concurrent/atomic/AtomicBoolean;

.field private final lastDecoderConfiguration:Ljava/util/concurrent/atomic/AtomicReference;

.field private final metrics:Lqhw;

.field private final nativeHandle:Ljava/util/concurrent/atomic/AtomicLong;

.field private final protoUtils:Lrcp;

.field private final runtimeParamsMap:Lj$/util/concurrent/ConcurrentHashMap;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "Delight5Decoder"

    .line 2
    .line 3
    invoke-static {v0}, Lxin;->i(Ljava/lang/String;)Lxin;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lcom/google/android/keyboard/client/delight5/Decoder;->logger:Lxin;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Lqhw;)V
    .locals 1

    .line 104
    new-instance v0, Lrcp;

    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    invoke-direct {p0, p1, p2, v0}, Lcom/google/android/keyboard/client/delight5/Decoder;-><init>(Landroid/content/Context;Lqhw;Lrcp;)V

    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Lqhw;Lrcp;)V
    .locals 3

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 5
    .line 6
    const/4 v1, 0x0

    .line 7
    invoke-direct {v0, v1}, Ljava/util/concurrent/atomic/AtomicBoolean;-><init>(Z)V

    .line 8
    .line 9
    .line 10
    iput-object v0, p0, Lcom/google/android/keyboard/client/delight5/Decoder;->hasNativeDecoder:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 11
    .line 12
    new-instance v0, Ljava/util/concurrent/atomic/AtomicLong;

    .line 13
    .line 14
    const-wide/16 v1, 0x0

    .line 15
    .line 16
    invoke-direct {v0, v1, v2}, Ljava/util/concurrent/atomic/AtomicLong;-><init>(J)V

    .line 17
    .line 18
    .line 19
    iput-object v0, p0, Lcom/google/android/keyboard/client/delight5/Decoder;->nativeHandle:Ljava/util/concurrent/atomic/AtomicLong;

    .line 20
    .line 21
    new-instance v0, Ljava/util/concurrent/atomic/AtomicReference;

    .line 22
    .line 23
    invoke-direct {v0}, Ljava/util/concurrent/atomic/AtomicReference;-><init>()V

    .line 24
    .line 25
    .line 26
    iput-object v0, p0, Lcom/google/android/keyboard/client/delight5/Decoder;->lastDecoderConfiguration:Ljava/util/concurrent/atomic/AtomicReference;

    .line 27
    .line 28
    new-instance v1, Ljava/util/concurrent/atomic/AtomicReference;

    .line 29
    .line 30
    invoke-direct {v1}, Ljava/util/concurrent/atomic/AtomicReference;-><init>()V

    .line 31
    .line 32
    .line 33
    iput-object v1, p0, Lcom/google/android/keyboard/client/delight5/Decoder;->currentDecoderConfiguration:Ljava/util/concurrent/atomic/AtomicReference;

    .line 34
    .line 35
    sget-object v2, Lzaz;->b:Lzaz;

    .line 36
    .line 37
    iput-object v2, p0, Lcom/google/android/keyboard/client/delight5/Decoder;->currentDecodeMode:Lzaz;

    .line 38
    .line 39
    new-instance v2, Lj$/util/concurrent/ConcurrentHashMap;

    .line 40
    .line 41
    invoke-direct {v2}, Lj$/util/concurrent/ConcurrentHashMap;-><init>()V

    .line 42
    .line 43
    .line 44
    iput-object v2, p0, Lcom/google/android/keyboard/client/delight5/Decoder;->runtimeParamsMap:Lj$/util/concurrent/ConcurrentHashMap;

    .line 45
    .line 46
    new-instance v2, Lj$/util/concurrent/ConcurrentHashMap;

    .line 47
    .line 48
    invoke-direct {v2}, Lj$/util/concurrent/ConcurrentHashMap;-><init>()V

    .line 49
    .line 50
    .line 51
    iput-object v2, p0, Lcom/google/android/keyboard/client/delight5/Decoder;->decoderExperimentParamsMap:Lj$/util/concurrent/ConcurrentHashMap;

    .line 52
    .line 53
    invoke-virtual {p1}, Landroid/content/Context;->getApplicationContext()Landroid/content/Context;

    .line 54
    .line 55
    .line 56
    move-result-object v2

    .line 57
    iput-object v2, p0, Lcom/google/android/keyboard/client/delight5/Decoder;->appContext:Landroid/content/Context;

    .line 58
    .line 59
    iput-object p2, p0, Lcom/google/android/keyboard/client/delight5/Decoder;->metrics:Lqhw;

    .line 60
    .line 61
    iput-object p3, p0, Lcom/google/android/keyboard/client/delight5/Decoder;->protoUtils:Lrcp;

    .line 62
    .line 63
    sget-object p2, Lgcg;->b:Lgcg;

    .line 64
    .line 65
    invoke-virtual {p2, p1}, Lgcg;->b(Landroid/content/Context;)Ljava/io/File;

    .line 66
    .line 67
    .line 68
    move-result-object p1

    .line 69
    invoke-virtual {p1}, Ljava/io/File;->getAbsolutePath()Ljava/lang/String;

    .line 70
    .line 71
    .line 72
    move-result-object p1

    .line 73
    invoke-static {p1}, Lcom/google/android/keyboard/client/delight5/JniUtil;->loadLibrary(Ljava/lang/String;)V

    .line 74
    .line 75
    .line 76
    sget-object p1, Lobw;->b:Lobw;

    .line 77
    .line 78
    invoke-virtual {p1, p0}, Lobw;->a(Lobz;)V

    .line 79
    .line 80
    .line 81
    invoke-static {}, Lcom/google/android/keyboard/client/delight5/DecoderConfiguration;->builder()Lcom/google/android/keyboard/client/delight5/DecoderConfiguration$Builder;

    .line 82
    .line 83
    .line 84
    move-result-object p0

    .line 85
    invoke-virtual {p0}, Lcom/google/android/keyboard/client/delight5/DecoderConfiguration$Builder;->build()Lcom/google/android/keyboard/client/delight5/DecoderConfiguration;

    .line 86
    .line 87
    .line 88
    move-result-object p0

    .line 89
    invoke-virtual {v0, p0}, Ljava/util/concurrent/atomic/AtomicReference;->set(Ljava/lang/Object;)V

    .line 90
    .line 91
    .line 92
    invoke-static {}, Lcom/google/android/keyboard/client/delight5/DecoderConfiguration;->builder()Lcom/google/android/keyboard/client/delight5/DecoderConfiguration$Builder;

    .line 93
    .line 94
    .line 95
    move-result-object p0

    .line 96
    invoke-virtual {p0}, Lcom/google/android/keyboard/client/delight5/DecoderConfiguration$Builder;->build()Lcom/google/android/keyboard/client/delight5/DecoderConfiguration;

    .line 97
    .line 98
    .line 99
    move-result-object p0

    .line 100
    invoke-virtual {v1, p0}, Ljava/util/concurrent/atomic/AtomicReference;->set(Ljava/lang/Object;)V

    .line 101
    .line 102
    .line 103
    return-void
.end method

.method private static native abortComposingNative([B)[B
.end method

.method private static native abortComposingWithHandleNative(J[B)[B
.end method

.method private static native addEngineNative([B)V
.end method

.method private static native addEngineWithHandleNative(J[B)V
.end method

.method private static native beginSessionNative([B)V
.end method

.method private static native beginSessionWithHandleNative(J[B)V
.end method

.method private static native checkGenAiTriggerConditionNative([B)[B
.end method

.method private static native checkGenAiTriggerConditionWithHandleNative(J[B)[B
.end method

.method private static native checkSpellingNative([B)[B
.end method

.method private static native checkSpellingWithHandleNative(J[B)[B
.end method

.method private static native checkWordsNative([B)[B
.end method

.method private static native checkWordsWithHandleNative(J[B)[B
.end method

.method private static native createCrankDispatcherNative()J
.end method

.method private static native createDecoderWithHandleNative(J[B)V
.end method

.method private static native createOrResetDecoderNative([B)V
.end method

.method private static native declareLandscapeNative()V
.end method

.method private static native declarePortraitNative()V
.end method

.method private static native decodeForHandwritingNative([B)[B
.end method

.method private static native decodeForHandwritingWithHandleNative(J[B)[B
.end method

.method private static native decodeNative([B)[B
.end method

.method private static native decodeWithHandleNative(J[B)[B
.end method

.method private static native decompressFstLanguageModelNative([B)[B
.end method

.method private static dump(Landroid/util/Printer;Ljava/lang/String;Laayi;)V
    .locals 3

    const/4 v0, 0x0

    if-nez p2, :cond_0

    move v1, v0

    goto :goto_0

    .line 87
    :cond_0
    invoke-interface {p2}, Laayi;->m()I

    move-result v1

    :goto_0
    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    move-result-object v1

    const/4 v2, 0x2

    new-array v2, v2, [Ljava/lang/Object;

    aput-object p1, v2, v0

    const/4 p1, 0x1

    aput-object v1, v2, p1

    const-string p1, "[%s][SerializedSize : %d]"

    .line 88
    invoke-static {p0, p1, v2}, Lobx;->c(Landroid/util/Printer;Ljava/lang/String;[Ljava/lang/Object;)V

    if-eqz p2, :cond_1

    .line 89
    sget-object p1, Lxnn;->d:Lxnn;

    invoke-interface {p2}, Laayi;->j()[B

    move-result-object p2

    invoke-virtual {p1, p2}, Lxnn;->j([B)Ljava/lang/String;

    move-result-object p1

    invoke-interface {p0, p1}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    :cond_1
    return-void
.end method

.method private static native exportStateReportNative()[B
.end method

.method private static native exportStateReportWithHandleNative(J)[B
.end method

.method private static native finishComposingNative([B)[B
.end method

.method private static native finishComposingWithHandleNative(J[B)[B
.end method

.method private static native finishSessionNative([B)[B
.end method

.method private static native finishSessionWithHandleNative(J[B)[B
.end method

.method private static native flushPersonalizedDataToDiskNative(J)Z
.end method

.method private static native flushPersonalizedDataToDiskWithHandleNative(JJ)Z
.end method

.method private static native forgetTermsFromUserHistoryNative([Ljava/lang/String;J)Z
.end method

.method private static native forgetTermsFromUserHistoryWithHandleNative(J[Ljava/lang/String;J)Z
.end method

.method private static native getAllPendingMetricsNative()[B
.end method

.method private static native getBlocklistedWordsNative()[B
.end method

.method private static native getBlocklistedWordsWithHandleNative(J)[B
.end method

.method private static native getContentSourcesNative([B)[B
.end method

.method private static native getContentSourcesWithHandleNative(J[B)[B
.end method

.method private static native getDebugStateNative()[B
.end method

.method private static native getDebugStateWithHandleNative(J)[B
.end method

.method private static native getDumpNative(Z)[B
.end method

.method private static native getDumpWithHandleNative(JZ)[B
.end method

.method private static native getInputContextNative([B)[B
.end method

.method private static native getInputContextWithHandleNative(J[B)[B
.end method

.method private static native getKeyboardLayoutNative()[B
.end method

.method private static native getKeyboardLayoutWithHandleNative(J)[B
.end method

.method private static native getLanguageModelsContainingTermsNative([B)[B
.end method

.method private static native getLanguageModelsContainingTermsWithHandleNative(J[B)[B
.end method

.method private static native getLmContentVersionNative([B)J
.end method

.method private static native getMetricsByClientIdNative(J)[B
.end method

.method private static native getSpatialModelVersionNative()[B
.end method

.method private static native getSpatialModelVersionWithHandleNative(J)[B
.end method

.method public static incrementBooleanHistogram(Ljava/lang/String;Z)V
    .locals 4

    .line 1
    invoke-static {}, Lqht;->b()Lqhw;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    sget-object v1, Lgbi;->z:Lgbi;

    .line 6
    .line 7
    invoke-static {p1}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 8
    .line 9
    .line 10
    move-result-object p1

    .line 11
    const/4 v2, 0x2

    .line 12
    new-array v2, v2, [Ljava/lang/Object;

    .line 13
    .line 14
    const/4 v3, 0x0

    .line 15
    aput-object p0, v2, v3

    .line 16
    .line 17
    const/4 p0, 0x1

    .line 18
    aput-object p1, v2, p0

    .line 19
    .line 20
    invoke-interface {v0, v1, v2}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 21
    .line 22
    .line 23
    return-void
.end method

.method public static incrementCounter(Ljava/lang/String;)V
    .locals 4

    .line 1
    invoke-static {}, Lqht;->b()Lqhw;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    sget-object v1, Lgbi;->y:Lgbi;

    .line 6
    .line 7
    const/4 v2, 0x1

    .line 8
    new-array v2, v2, [Ljava/lang/Object;

    .line 9
    .line 10
    const/4 v3, 0x0

    .line 11
    aput-object p0, v2, v3

    .line 12
    .line 13
    invoke-interface {v0, v1, v2}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 14
    .line 15
    .line 16
    return-void
.end method

.method public static incrementIntegerHistogram(Ljava/lang/String;I)V
    .locals 4

    .line 1
    invoke-static {}, Lqht;->b()Lqhw;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    sget-object v1, Lgbi;->B:Lgbi;

    .line 6
    .line 7
    invoke-static {p1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 8
    .line 9
    .line 10
    move-result-object p1

    .line 11
    const/4 v2, 0x2

    .line 12
    new-array v2, v2, [Ljava/lang/Object;

    .line 13
    .line 14
    const/4 v3, 0x0

    .line 15
    aput-object p0, v2, v3

    .line 16
    .line 17
    const/4 p0, 0x1

    .line 18
    aput-object p1, v2, p0

    .line 19
    .line 20
    invoke-interface {v0, v1, v2}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 21
    .line 22
    .line 23
    return-void
.end method

.method public static incrementLongHistogram(Ljava/lang/String;J)V
    .locals 3

    .line 1
    invoke-static {}, Lqht;->b()Lqhw;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    sget-object v1, Lgbi;->A:Lgbi;

    .line 6
    .line 7
    invoke-static {p1, p2}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 8
    .line 9
    .line 10
    move-result-object p1

    .line 11
    const/4 p2, 0x2

    .line 12
    new-array p2, p2, [Ljava/lang/Object;

    .line 13
    .line 14
    const/4 v2, 0x0

    .line 15
    aput-object p0, p2, v2

    .line 16
    .line 17
    const/4 p0, 0x1

    .line 18
    aput-object p1, p2, p0

    .line 19
    .line 20
    invoke-interface {v0, v1, p2}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 21
    .line 22
    .line 23
    return-void
.end method

.method private static native isLanguageModelCompatibleNative([B)Z
.end method

.method private static native loadEmojiShortcutMapNative([B)Z
.end method

.method private static native loadEmojiShortcutMapWithHandleNative(J[B)Z
.end method

.method private static native loadLanguageModelNative([B)Z
.end method

.method private static native loadLanguageModelWithHandleNative(J[B)Z
.end method

.method private static native loadShortcutMapNative([B)Z
.end method

.method private static native loadShortcutMapWithHandleNative(J[B)Z
.end method

.method private maybeExportUserFeatureCache(Lzbk;)V
    .locals 1

    .line 1
    iget-object p0, p0, Lcom/google/android/keyboard/client/delight5/Decoder;->appContext:Landroid/content/Context;

    .line 2
    .line 3
    invoke-static {p0}, Lcom/google/android/libraries/inputmethod/module/ModuleManager;->getInstance(Landroid/content/Context;)Lcom/google/android/libraries/inputmethod/module/ModuleManager;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    const-class v0, Lsjz;

    .line 8
    .line 9
    invoke-virtual {p0, v0}, Lcom/google/android/libraries/inputmethod/module/ModuleManager;->b(Ljava/lang/Class;)Lqkk;

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    check-cast p0, Lsjz;

    .line 14
    .line 15
    if-eqz p0, :cond_0

    .line 16
    .line 17
    invoke-interface {p0, p1}, Lsjz;->h(Lzbk;)V

    .line 18
    .line 19
    .line 20
    :cond_0
    return-void
.end method

.method private static native onKeyPressNative([B)[B
.end method

.method private static native onKeyPressWithHandleNative(J[B)[B
.end method

.method private static native onScrubDeleteNative([B)[B
.end method

.method private static native onScrubDeleteWithHandleNative(J[B)[B
.end method

.method private static native onSuggestionPressNative([B)[B
.end method

.method private static native onSuggestionPressWithHandleNative(J[B)[B
.end method

.method private static native onVoiceTranscriptionNative([B)[B
.end method

.method private static native onVoiceTranscriptionWithHandleNative(J[B)[B
.end method

.method private static native overrideDecodedCandidatesNative([B)[B
.end method

.method private static native overrideDecodedCandidatesWithHandleNative(J[B)[B
.end method

.method private static native parseInputContextNative([B)[B
.end method

.method private static native parseInputContextWithHandleNative(J[B)[B
.end method

.method private static native performKeyCorrectionNative([B)[B
.end method

.method private static native performKeyCorrectionWithHandleNative(J[B)[B
.end method

.method private static native populateSpellCheckerLogNative([B)[B
.end method

.method private static native populateSpellCheckerLogWithHandleNative(J[B)[B
.end method

.method private static native preemptiveDecodeNative([B)V
.end method

.method private static native preemptiveDecodeWithHandleNative(J[B)V
.end method

.method private static native purgeNativeAllocatorNative()V
.end method

.method private static native recapitalizeSelectionNative([B)[B
.end method

.method private static native recapitalizeSelectionWithHandleNative(J[B)[B
.end method

.method private static native releaseCrankDispatcherNative(J)V
.end method

.method private static native removeEngineNative([B)V
.end method

.method private static native removeEngineWithHandleNative(J[B)V
.end method

.method private static native replaceTextNative([B)[B
.end method

.method private static native replaceTextWithHandleNative(J[B)[B
.end method

.method private static native setDecodeModeNative([B)[B
.end method

.method private static native setDecodeModeWithHandleNative(J[B)[B
.end method

.method private static native setDecoderExperimentParamsNative([B)V
.end method

.method private static native setDecoderExperimentParamsWithHandleNative(J[B)V
.end method

.method private static native setDispatcherRuntimeParamsNative([B)V
.end method

.method private static native setDispatcherRuntimeParamsWithHandleNative(J[B)V
.end method

.method private static native setEngineRuntimeParamsNative([B)V
.end method

.method private static native setEngineRuntimeParamsWithHandleNative(J[B)V
.end method

.method private static native setKeyboardLayoutNative([B)V
.end method

.method private static native setKeyboardLayoutWithHandleNative(J[B)V
.end method

.method private static native setRankerNative([B)V
.end method

.method private static native setRankerWithHandleNative(J[B)V
.end method

.method private static native setRuntimeParamsNative([B)V
.end method

.method private static native setRuntimeParamsWithHandleNative(J[B)V
.end method

.method private static native tryInitializeNative(J)Z
.end method

.method private static native tryInitializeWithHandleNative(JJ)Z
.end method

.method private static native unloadLanguageModelNative([B)V
.end method

.method private static native unloadLanguageModelWithHandleNative(J[B)V
.end method

.method private static native updateBiasingPhrasesNative([B)[B
.end method

.method private static native updateBiasingPhrasesWithHandleNative(J[B)[B
.end method


# virtual methods
.method public abortComposing(Lzdl;)Lzdm;
    .locals 4

    .line 1
    invoke-virtual {p0}, Lcom/google/android/keyboard/client/delight5/Decoder;->isReadyForLiteral()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-nez v0, :cond_0

    .line 6
    .line 7
    sget-object p0, Lzdm;->a:Lzdm;

    .line 8
    .line 9
    goto :goto_0

    .line 10
    :cond_0
    iget-object v0, p0, Lcom/google/android/keyboard/client/delight5/Decoder;->protoUtils:Lrcp;

    .line 11
    .line 12
    invoke-virtual {v0, p1}, Lrcp;->b(Laayi;)[B

    .line 13
    .line 14
    .line 15
    move-result-object p1

    .line 16
    if-nez p1, :cond_1

    .line 17
    .line 18
    sget-object p1, Lcom/google/android/keyboard/client/delight5/Decoder;->logger:Lxin;

    .line 19
    .line 20
    invoke-virtual {p1}, Lxgw;->d()Lxhu;

    .line 21
    .line 22
    .line 23
    move-result-object p1

    .line 24
    check-cast p1, Lxij;

    .line 25
    .line 26
    const/16 v0, 0x53e

    .line 27
    .line 28
    const-string v1, "Decoder.java"

    .line 29
    .line 30
    const-string v2, "com/google/android/keyboard/client/delight5/Decoder"

    .line 31
    .line 32
    const-string v3, "abortComposing"

    .line 33
    .line 34
    invoke-interface {p1, v2, v3, v0, v1}, Lxij;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 35
    .line 36
    .line 37
    move-result-object p1

    .line 38
    check-cast p1, Lxij;

    .line 39
    .line 40
    const-string v0, "abortComposing() : Failed to serialize proto"

    .line 41
    .line 42
    invoke-interface {p1, v0}, Lxij;->t(Ljava/lang/String;)V

    .line 43
    .line 44
    .line 45
    iget-object p0, p0, Lcom/google/android/keyboard/client/delight5/Decoder;->metrics:Lqhw;

    .line 46
    .line 47
    sget-object p1, Lgbi;->P:Lgbi;

    .line 48
    .line 49
    const/4 v0, 0x1

    .line 50
    new-array v0, v0, [Ljava/lang/Object;

    .line 51
    .line 52
    sget-object v1, Lzei;->x:Lzei;

    .line 53
    .line 54
    const/4 v2, 0x0

    .line 55
    aput-object v1, v0, v2

    .line 56
    .line 57
    invoke-interface {p0, p1, v0}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 58
    .line 59
    .line 60
    sget-object p0, Lzdm;->a:Lzdm;

    .line 61
    .line 62
    goto :goto_0

    .line 63
    :cond_1
    iget-object p0, p0, Lcom/google/android/keyboard/client/delight5/Decoder;->protoUtils:Lrcp;

    .line 64
    .line 65
    invoke-static {p1}, Lcom/google/android/keyboard/client/delight5/Decoder;->abortComposingNative([B)[B

    .line 66
    .line 67
    .line 68
    move-result-object p1

    .line 69
    sget-object v0, Lzdm;->a:Lzdm;

    .line 70
    .line 71
    const-class v0, Lzdm;

    .line 72
    .line 73
    invoke-static {v0}, Laaxe;->H(Ljava/lang/Class;)Laayo;

    .line 74
    .line 75
    .line 76
    move-result-object v0

    .line 77
    invoke-virtual {p0, v0, p1}, Lrcp;->a(Laayo;[B)Laayi;

    .line 78
    .line 79
    .line 80
    move-result-object p0

    .line 81
    check-cast p0, Lzdm;

    .line 82
    .line 83
    if-nez p0, :cond_2

    .line 84
    .line 85
    sget-object p0, Lzdm;->a:Lzdm;

    .line 86
    .line 87
    :cond_2
    :goto_0
    return-object p0
.end method

.method public addEngine(Lzat;)V
    .locals 0

    .line 1
    invoke-virtual {p1}, Laavp;->j()[B

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    invoke-static {p0}, Lcom/google/android/keyboard/client/delight5/Decoder;->addEngineNative([B)V

    .line 6
    .line 7
    .line 8
    return-void
.end method

.method public beginSession(Lzdo;)V
    .locals 0

    .line 1
    invoke-virtual {p1}, Laavp;->j()[B

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    invoke-static {p0}, Lcom/google/android/keyboard/client/delight5/Decoder;->beginSessionNative([B)V

    .line 6
    .line 7
    .line 8
    return-void
.end method

.method public checkGenAiTriggerCondition(Lzdr;)Lzds;
    .locals 2

    .line 1
    sget-object v0, Lzds;->a:Lzds;

    .line 2
    .line 3
    iget-object v1, p0, Lcom/google/android/keyboard/client/delight5/Decoder;->protoUtils:Lrcp;

    .line 4
    .line 5
    invoke-virtual {v1, p1}, Lrcp;->b(Laayi;)[B

    .line 6
    .line 7
    .line 8
    move-result-object p1

    .line 9
    if-eqz p1, :cond_0

    .line 10
    .line 11
    iget-object p0, p0, Lcom/google/android/keyboard/client/delight5/Decoder;->protoUtils:Lrcp;

    .line 12
    .line 13
    invoke-static {p1}, Lcom/google/android/keyboard/client/delight5/Decoder;->checkGenAiTriggerConditionNative([B)[B

    .line 14
    .line 15
    .line 16
    move-result-object p1

    .line 17
    const-class v1, Lzds;

    .line 18
    .line 19
    invoke-static {v1}, Laaxe;->H(Ljava/lang/Class;)Laayo;

    .line 20
    .line 21
    .line 22
    move-result-object v1

    .line 23
    invoke-virtual {p0, v1, p1}, Lrcp;->a(Laayo;[B)Laayi;

    .line 24
    .line 25
    .line 26
    move-result-object p0

    .line 27
    check-cast p0, Lzds;

    .line 28
    .line 29
    if-eqz p0, :cond_0

    .line 30
    .line 31
    move-object v0, p0

    .line 32
    :cond_0
    return-object v0
.end method

.method public checkSpelling(Lzdt;)Lzdv;
    .locals 5

    .line 1
    sget-object v0, Lzdv;->a:Lzdv;

    .line 2
    .line 3
    invoke-virtual {p0}, Lcom/google/android/keyboard/client/delight5/Decoder;->isReadyForLiteral()Z

    .line 4
    .line 5
    .line 6
    move-result v1

    .line 7
    if-eqz v1, :cond_1

    .line 8
    .line 9
    iget-object v1, p0, Lcom/google/android/keyboard/client/delight5/Decoder;->protoUtils:Lrcp;

    .line 10
    .line 11
    invoke-virtual {p1}, Laawz;->J()Laaxe;

    .line 12
    .line 13
    .line 14
    move-result-object p1

    .line 15
    invoke-virtual {v1, p1}, Lrcp;->b(Laayi;)[B

    .line 16
    .line 17
    .line 18
    move-result-object p1

    .line 19
    const-string v1, "checkSpelling"

    .line 20
    .line 21
    const-string v2, "com/google/android/keyboard/client/delight5/Decoder"

    .line 22
    .line 23
    const-string v3, "Decoder.java"

    .line 24
    .line 25
    if-nez p1, :cond_0

    .line 26
    .line 27
    sget-object p1, Lcom/google/android/keyboard/client/delight5/Decoder;->logger:Lxin;

    .line 28
    .line 29
    invoke-virtual {p1}, Lxgw;->d()Lxhu;

    .line 30
    .line 31
    .line 32
    move-result-object p1

    .line 33
    check-cast p1, Lxij;

    .line 34
    .line 35
    const/16 v4, 0x39d

    .line 36
    .line 37
    invoke-interface {p1, v2, v1, v4, v3}, Lxij;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 38
    .line 39
    .line 40
    move-result-object p1

    .line 41
    check-cast p1, Lxij;

    .line 42
    .line 43
    const-string v1, "checkSpelling() : Failed to serialize proto"

    .line 44
    .line 45
    invoke-interface {p1, v1}, Lxij;->t(Ljava/lang/String;)V

    .line 46
    .line 47
    .line 48
    iget-object p0, p0, Lcom/google/android/keyboard/client/delight5/Decoder;->metrics:Lqhw;

    .line 49
    .line 50
    sget-object p1, Lgbi;->P:Lgbi;

    .line 51
    .line 52
    const/4 v1, 0x1

    .line 53
    new-array v1, v1, [Ljava/lang/Object;

    .line 54
    .line 55
    sget-object v2, Lzei;->m:Lzei;

    .line 56
    .line 57
    const/4 v3, 0x0

    .line 58
    aput-object v2, v1, v3

    .line 59
    .line 60
    invoke-interface {p0, p1, v1}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 61
    .line 62
    .line 63
    goto :goto_1

    .line 64
    :cond_0
    invoke-static {p1}, Lcom/google/android/keyboard/client/delight5/Decoder;->checkSpellingNative([B)[B

    .line 65
    .line 66
    .line 67
    move-result-object p0

    .line 68
    :try_start_0
    invoke-static {}, Laawt;->a()Laawt;

    .line 69
    .line 70
    .line 71
    move-result-object p1

    .line 72
    invoke-static {v0, p0, p1}, Laaxe;->x(Laaxe;[BLaawt;)Laaxe;

    .line 73
    .line 74
    .line 75
    move-result-object p0

    .line 76
    check-cast p0, Lzdv;
    :try_end_0
    .catch Laaya; {:try_start_0 .. :try_end_0} :catch_0

    .line 77
    .line 78
    goto :goto_0

    .line 79
    :catch_0
    move-exception p0

    .line 80
    sget-object p1, Lcom/google/android/keyboard/client/delight5/Decoder;->logger:Lxin;

    .line 81
    .line 82
    invoke-virtual {p1}, Lxgw;->d()Lxhu;

    .line 83
    .line 84
    .line 85
    move-result-object p1

    .line 86
    check-cast p1, Lxij;

    .line 87
    .line 88
    invoke-interface {p1, p0}, Lxij;->i(Ljava/lang/Throwable;)Lxhu;

    .line 89
    .line 90
    .line 91
    move-result-object p0

    .line 92
    check-cast p0, Lxij;

    .line 93
    .line 94
    const/16 p1, 0x3b1

    .line 95
    .line 96
    invoke-interface {p0, v2, v1, p1, v3}, Lxij;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 97
    .line 98
    .line 99
    move-result-object p0

    .line 100
    check-cast p0, Lxij;

    .line 101
    .line 102
    const-string p1, "Failed to deserialize proto"

    .line 103
    .line 104
    invoke-interface {p0, p1}, Lxij;->t(Ljava/lang/String;)V

    .line 105
    .line 106
    .line 107
    const/4 p0, 0x0

    .line 108
    :goto_0
    if-eqz p0, :cond_1

    .line 109
    .line 110
    move-object v0, p0

    .line 111
    :cond_1
    :goto_1
    return-object v0
.end method

.method public checkWords(Lzdx;)Lzdy;
    .locals 2

    .line 1
    sget-object v0, Lzdy;->a:Lzdy;

    .line 2
    .line 3
    iget-object v1, p0, Lcom/google/android/keyboard/client/delight5/Decoder;->protoUtils:Lrcp;

    .line 4
    .line 5
    invoke-virtual {v1, p1}, Lrcp;->b(Laayi;)[B

    .line 6
    .line 7
    .line 8
    move-result-object p1

    .line 9
    if-eqz p1, :cond_0

    .line 10
    .line 11
    iget-object p0, p0, Lcom/google/android/keyboard/client/delight5/Decoder;->protoUtils:Lrcp;

    .line 12
    .line 13
    invoke-static {p1}, Lcom/google/android/keyboard/client/delight5/Decoder;->checkWordsNative([B)[B

    .line 14
    .line 15
    .line 16
    move-result-object p1

    .line 17
    const-class v1, Lzdy;

    .line 18
    .line 19
    invoke-static {v1}, Laaxe;->H(Ljava/lang/Class;)Laayo;

    .line 20
    .line 21
    .line 22
    move-result-object v1

    .line 23
    invoke-virtual {p0, v1, p1}, Lrcp;->a(Laayo;[B)Laayi;

    .line 24
    .line 25
    .line 26
    move-result-object p0

    .line 27
    check-cast p0, Lzdy;

    .line 28
    .line 29
    if-eqz p0, :cond_0

    .line 30
    .line 31
    move-object v0, p0

    .line 32
    :cond_0
    return-object v0
.end method

.method public synthetic close()V
    .locals 0

    .line 1
    invoke-static {p0}, Lpjh;->cn(Lqlj;)V

    .line 2
    .line 3
    .line 4
    return-void
.end method

.method public createOrResetDecoder(Lzfo;)Z
    .locals 5

    .line 1
    iget-object v0, p0, Lcom/google/android/keyboard/client/delight5/Decoder;->hasNativeDecoder:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    invoke-virtual {v0, v1}, Ljava/util/concurrent/atomic/AtomicBoolean;->set(Z)V

    .line 5
    .line 6
    .line 7
    iget-object v0, p0, Lcom/google/android/keyboard/client/delight5/Decoder;->protoUtils:Lrcp;

    .line 8
    .line 9
    invoke-virtual {v0, p1}, Lrcp;->b(Laayi;)[B

    .line 10
    .line 11
    .line 12
    move-result-object v0

    .line 13
    if-nez v0, :cond_0

    .line 14
    .line 15
    sget-object p0, Lcom/google/android/keyboard/client/delight5/Decoder;->logger:Lxin;

    .line 16
    .line 17
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 18
    .line 19
    .line 20
    move-result-object p0

    .line 21
    check-cast p0, Lxij;

    .line 22
    .line 23
    const/16 p1, 0x1d7

    .line 24
    .line 25
    const-string v0, "Decoder.java"

    .line 26
    .line 27
    const-string v2, "com/google/android/keyboard/client/delight5/Decoder"

    .line 28
    .line 29
    const-string v3, "createOrResetDecoder"

    .line 30
    .line 31
    invoke-interface {p0, v2, v3, p1, v0}, Lxij;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 32
    .line 33
    .line 34
    move-result-object p0

    .line 35
    check-cast p0, Lxij;

    .line 36
    .line 37
    const-string p1, "createOrResetDecoder() : Failed to serialize proto"

    .line 38
    .line 39
    invoke-interface {p0, p1}, Lxij;->t(Ljava/lang/String;)V

    .line 40
    .line 41
    .line 42
    goto :goto_0

    .line 43
    :cond_0
    invoke-static {v0}, Lcom/google/android/keyboard/client/delight5/Decoder;->createOrResetDecoderNative([B)V

    .line 44
    .line 45
    .line 46
    iget-object v0, p0, Lcom/google/android/keyboard/client/delight5/Decoder;->runtimeParamsMap:Lj$/util/concurrent/ConcurrentHashMap;

    .line 47
    .line 48
    invoke-virtual {v0}, Lj$/util/concurrent/ConcurrentHashMap;->clear()V

    .line 49
    .line 50
    .line 51
    iget-object v0, p0, Lcom/google/android/keyboard/client/delight5/Decoder;->decoderExperimentParamsMap:Lj$/util/concurrent/ConcurrentHashMap;

    .line 52
    .line 53
    invoke-virtual {v0}, Lj$/util/concurrent/ConcurrentHashMap;->clear()V

    .line 54
    .line 55
    .line 56
    iget-object v0, p0, Lcom/google/android/keyboard/client/delight5/Decoder;->hasNativeDecoder:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 57
    .line 58
    const/4 v2, 0x1

    .line 59
    invoke-virtual {v0, v2}, Ljava/util/concurrent/atomic/AtomicBoolean;->set(Z)V

    .line 60
    .line 61
    .line 62
    iget-object p1, p1, Lzfo;->c:Lzdk;

    .line 63
    .line 64
    if-nez p1, :cond_1

    .line 65
    .line 66
    sget-object p1, Lzdk;->a:Lzdk;

    .line 67
    .line 68
    :cond_1
    iget-object v0, p0, Lcom/google/android/keyboard/client/delight5/Decoder;->metrics:Lqhw;

    .line 69
    .line 70
    sget-object v3, Lsbl;->g:Lsbl;

    .line 71
    .line 72
    new-array v4, v2, [Ljava/lang/Object;

    .line 73
    .line 74
    aput-object p1, v4, v1

    .line 75
    .line 76
    invoke-interface {v0, v3, v4}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 77
    .line 78
    .line 79
    iget-object v0, p0, Lcom/google/android/keyboard/client/delight5/Decoder;->lastDecoderConfiguration:Ljava/util/concurrent/atomic/AtomicReference;

    .line 80
    .line 81
    iget-object v1, p0, Lcom/google/android/keyboard/client/delight5/Decoder;->currentDecoderConfiguration:Ljava/util/concurrent/atomic/AtomicReference;

    .line 82
    .line 83
    invoke-virtual {v1}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 84
    .line 85
    .line 86
    move-result-object v1

    .line 87
    check-cast v1, Lcom/google/android/keyboard/client/delight5/DecoderConfiguration;

    .line 88
    .line 89
    invoke-virtual {v0, v1}, Ljava/util/concurrent/atomic/AtomicReference;->set(Ljava/lang/Object;)V

    .line 90
    .line 91
    .line 92
    iget-object p0, p0, Lcom/google/android/keyboard/client/delight5/Decoder;->currentDecoderConfiguration:Ljava/util/concurrent/atomic/AtomicReference;

    .line 93
    .line 94
    invoke-static {}, Lcom/google/android/keyboard/client/delight5/DecoderConfiguration;->builder()Lcom/google/android/keyboard/client/delight5/DecoderConfiguration$Builder;

    .line 95
    .line 96
    .line 97
    move-result-object v0

    .line 98
    invoke-virtual {v0, p1}, Lcom/google/android/keyboard/client/delight5/DecoderConfiguration$Builder;->setKeyboardDecoderParams(Lzdk;)Lcom/google/android/keyboard/client/delight5/DecoderConfiguration$Builder;

    .line 99
    .line 100
    .line 101
    invoke-virtual {v0}, Lcom/google/android/keyboard/client/delight5/DecoderConfiguration$Builder;->build()Lcom/google/android/keyboard/client/delight5/DecoderConfiguration;

    .line 102
    .line 103
    .line 104
    move-result-object p1

    .line 105
    invoke-virtual {p0, p1}, Ljava/util/concurrent/atomic/AtomicReference;->set(Ljava/lang/Object;)V

    .line 106
    .line 107
    .line 108
    move v1, v2

    .line 109
    :goto_0
    return v1
.end method

.method public declareLandscape()V
    .locals 0

    .line 1
    invoke-static {}, Lcom/google/android/keyboard/client/delight5/Decoder;->declareLandscapeNative()V

    .line 2
    .line 3
    .line 4
    return-void
.end method

.method public declarePortrait()V
    .locals 0

    .line 1
    invoke-static {}, Lcom/google/android/keyboard/client/delight5/Decoder;->declarePortraitNative()V

    .line 2
    .line 3
    .line 4
    return-void
.end method

.method public decode(Lzfp;)Lzfq;
    .locals 5

    .line 1
    sget-object v0, Lzfq;->a:Lzfq;

    .line 2
    .line 3
    invoke-virtual {p0}, Lcom/google/android/keyboard/client/delight5/Decoder;->isReadyForTouch()Z

    .line 4
    .line 5
    .line 6
    move-result v1

    .line 7
    if-eqz v1, :cond_1

    .line 8
    .line 9
    iget-object v1, p0, Lcom/google/android/keyboard/client/delight5/Decoder;->protoUtils:Lrcp;

    .line 10
    .line 11
    invoke-virtual {v1, p1}, Lrcp;->b(Laayi;)[B

    .line 12
    .line 13
    .line 14
    move-result-object p1

    .line 15
    if-nez p1, :cond_0

    .line 16
    .line 17
    sget-object p1, Lcom/google/android/keyboard/client/delight5/Decoder;->logger:Lxin;

    .line 18
    .line 19
    invoke-virtual {p1}, Lxgw;->d()Lxhu;

    .line 20
    .line 21
    .line 22
    move-result-object p1

    .line 23
    check-cast p1, Lxij;

    .line 24
    .line 25
    const/16 v1, 0x3fd

    .line 26
    .line 27
    const-string v2, "Decoder.java"

    .line 28
    .line 29
    const-string v3, "com/google/android/keyboard/client/delight5/Decoder"

    .line 30
    .line 31
    const-string v4, "decode"

    .line 32
    .line 33
    invoke-interface {p1, v3, v4, v1, v2}, Lxij;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 34
    .line 35
    .line 36
    move-result-object p1

    .line 37
    check-cast p1, Lxij;

    .line 38
    .line 39
    const-string v1, "decode() : Failed to serialize proto"

    .line 40
    .line 41
    invoke-interface {p1, v1}, Lxij;->t(Ljava/lang/String;)V

    .line 42
    .line 43
    .line 44
    iget-object p0, p0, Lcom/google/android/keyboard/client/delight5/Decoder;->metrics:Lqhw;

    .line 45
    .line 46
    sget-object p1, Lgbi;->P:Lgbi;

    .line 47
    .line 48
    const/4 v1, 0x1

    .line 49
    new-array v1, v1, [Ljava/lang/Object;

    .line 50
    .line 51
    sget-object v2, Lzei;->j:Lzei;

    .line 52
    .line 53
    const/4 v3, 0x0

    .line 54
    aput-object v2, v1, v3

    .line 55
    .line 56
    invoke-interface {p0, p1, v1}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 57
    .line 58
    .line 59
    goto :goto_0

    .line 60
    :cond_0
    iget-object p0, p0, Lcom/google/android/keyboard/client/delight5/Decoder;->protoUtils:Lrcp;

    .line 61
    .line 62
    invoke-static {p1}, Lcom/google/android/keyboard/client/delight5/Decoder;->decodeNative([B)[B

    .line 63
    .line 64
    .line 65
    move-result-object p1

    .line 66
    const-class v1, Lzfq;

    .line 67
    .line 68
    invoke-static {v1}, Laaxe;->H(Ljava/lang/Class;)Laayo;

    .line 69
    .line 70
    .line 71
    move-result-object v1

    .line 72
    invoke-virtual {p0, v1, p1}, Lrcp;->a(Laayo;[B)Laayi;

    .line 73
    .line 74
    .line 75
    move-result-object p0

    .line 76
    check-cast p0, Lzfq;

    .line 77
    .line 78
    if-eqz p0, :cond_1

    .line 79
    .line 80
    move-object v0, p0

    .line 81
    :cond_1
    :goto_0
    return-object v0
.end method

.method public decodeForHandwriting(Lzec;)Lzee;
    .locals 6

    .line 1
    invoke-virtual {p0}, Lcom/google/android/keyboard/client/delight5/Decoder;->isReadyForLiteral()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    const/4 v1, 0x3

    .line 6
    const/4 v2, 0x1

    .line 7
    if-nez v0, :cond_0

    .line 8
    .line 9
    sget-object p0, Lzee;->a:Lzee;

    .line 10
    .line 11
    invoke-virtual {p0}, Laaxe;->n()Laawz;

    .line 12
    .line 13
    .line 14
    move-result-object p0

    .line 15
    invoke-virtual {p0}, Laawz;->O()V

    .line 16
    .line 17
    .line 18
    iget-object p1, p0, Laawz;->b:Laaxe;

    .line 19
    .line 20
    check-cast p1, Lzee;

    .line 21
    .line 22
    iput v1, p1, Lzee;->c:I

    .line 23
    .line 24
    iget v0, p1, Lzee;->b:I

    .line 25
    .line 26
    or-int/2addr v0, v2

    .line 27
    iput v0, p1, Lzee;->b:I

    .line 28
    .line 29
    invoke-virtual {p0}, Laawz;->J()Laaxe;

    .line 30
    .line 31
    .line 32
    move-result-object p0

    .line 33
    check-cast p0, Lzee;

    .line 34
    .line 35
    return-object p0

    .line 36
    :cond_0
    iget-object v0, p0, Lcom/google/android/keyboard/client/delight5/Decoder;->protoUtils:Lrcp;

    .line 37
    .line 38
    invoke-virtual {p1}, Laawz;->J()Laaxe;

    .line 39
    .line 40
    .line 41
    move-result-object p1

    .line 42
    invoke-virtual {v0, p1}, Lrcp;->b(Laayi;)[B

    .line 43
    .line 44
    .line 45
    move-result-object p1

    .line 46
    const/4 v0, 0x4

    .line 47
    const-string v3, "decodeForHandwriting"

    .line 48
    .line 49
    const-string v4, "com/google/android/keyboard/client/delight5/Decoder"

    .line 50
    .line 51
    const-string v5, "Decoder.java"

    .line 52
    .line 53
    if-nez p1, :cond_1

    .line 54
    .line 55
    sget-object p1, Lcom/google/android/keyboard/client/delight5/Decoder;->logger:Lxin;

    .line 56
    .line 57
    invoke-virtual {p1}, Lxgw;->d()Lxhu;

    .line 58
    .line 59
    .line 60
    move-result-object p1

    .line 61
    check-cast p1, Lxij;

    .line 62
    .line 63
    const/16 v1, 0x3c2

    .line 64
    .line 65
    invoke-interface {p1, v4, v3, v1, v5}, Lxij;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 66
    .line 67
    .line 68
    move-result-object p1

    .line 69
    check-cast p1, Lxij;

    .line 70
    .line 71
    const-string v1, "decodeForHandwriting() : Failed to serialize proto"

    .line 72
    .line 73
    invoke-interface {p1, v1}, Lxij;->t(Ljava/lang/String;)V

    .line 74
    .line 75
    .line 76
    iget-object p0, p0, Lcom/google/android/keyboard/client/delight5/Decoder;->metrics:Lqhw;

    .line 77
    .line 78
    sget-object p1, Lgbi;->P:Lgbi;

    .line 79
    .line 80
    new-array v1, v2, [Ljava/lang/Object;

    .line 81
    .line 82
    sget-object v3, Lzei;->E:Lzei;

    .line 83
    .line 84
    const/4 v4, 0x0

    .line 85
    aput-object v3, v1, v4

    .line 86
    .line 87
    invoke-interface {p0, p1, v1}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 88
    .line 89
    .line 90
    sget-object p0, Lzee;->a:Lzee;

    .line 91
    .line 92
    invoke-virtual {p0}, Laaxe;->n()Laawz;

    .line 93
    .line 94
    .line 95
    move-result-object p0

    .line 96
    invoke-virtual {p0}, Laawz;->O()V

    .line 97
    .line 98
    .line 99
    iget-object p1, p0, Laawz;->b:Laaxe;

    .line 100
    .line 101
    check-cast p1, Lzee;

    .line 102
    .line 103
    iput v0, p1, Lzee;->c:I

    .line 104
    .line 105
    iget v0, p1, Lzee;->b:I

    .line 106
    .line 107
    or-int/2addr v0, v2

    .line 108
    iput v0, p1, Lzee;->b:I

    .line 109
    .line 110
    invoke-virtual {p0}, Laawz;->J()Laaxe;

    .line 111
    .line 112
    .line 113
    move-result-object p0

    .line 114
    check-cast p0, Lzee;

    .line 115
    .line 116
    goto :goto_0

    .line 117
    :cond_1
    invoke-static {p1}, Lcom/google/android/keyboard/client/delight5/Decoder;->decodeForHandwritingNative([B)[B

    .line 118
    .line 119
    .line 120
    move-result-object p0

    .line 121
    if-nez p0, :cond_2

    .line 122
    .line 123
    sget-object p0, Lcom/google/android/keyboard/client/delight5/Decoder;->logger:Lxin;

    .line 124
    .line 125
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 126
    .line 127
    .line 128
    move-result-object p0

    .line 129
    check-cast p0, Lxij;

    .line 130
    .line 131
    const/16 p1, 0x3d3

    .line 132
    .line 133
    invoke-interface {p0, v4, v3, p1, v5}, Lxij;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 134
    .line 135
    .line 136
    move-result-object p0

    .line 137
    check-cast p0, Lxij;

    .line 138
    .line 139
    const-string p1, "decodeForHandwriting() : native decoder is not ready."

    .line 140
    .line 141
    invoke-interface {p0, p1}, Lxij;->t(Ljava/lang/String;)V

    .line 142
    .line 143
    .line 144
    sget-object p0, Lzee;->a:Lzee;

    .line 145
    .line 146
    invoke-virtual {p0}, Laaxe;->n()Laawz;

    .line 147
    .line 148
    .line 149
    move-result-object p0

    .line 150
    invoke-virtual {p0}, Laawz;->O()V

    .line 151
    .line 152
    .line 153
    iget-object p1, p0, Laawz;->b:Laaxe;

    .line 154
    .line 155
    check-cast p1, Lzee;

    .line 156
    .line 157
    iput v1, p1, Lzee;->c:I

    .line 158
    .line 159
    iget v0, p1, Lzee;->b:I

    .line 160
    .line 161
    or-int/2addr v0, v2

    .line 162
    iput v0, p1, Lzee;->b:I

    .line 163
    .line 164
    invoke-virtual {p0}, Laawz;->J()Laaxe;

    .line 165
    .line 166
    .line 167
    move-result-object p0

    .line 168
    check-cast p0, Lzee;

    .line 169
    .line 170
    goto :goto_0

    .line 171
    :cond_2
    :try_start_0
    invoke-static {}, Laawt;->a()Laawt;

    .line 172
    .line 173
    .line 174
    move-result-object p1

    .line 175
    sget-object v1, Lzee;->a:Lzee;

    .line 176
    .line 177
    invoke-static {v1, p0, p1}, Laaxe;->x(Laaxe;[BLaawt;)Laaxe;

    .line 178
    .line 179
    .line 180
    move-result-object p0

    .line 181
    check-cast p0, Lzee;
    :try_end_0
    .catch Laaya; {:try_start_0 .. :try_end_0} :catch_0

    .line 182
    .line 183
    goto :goto_0

    .line 184
    :catch_0
    move-exception p0

    .line 185
    sget-object p1, Lcom/google/android/keyboard/client/delight5/Decoder;->logger:Lxin;

    .line 186
    .line 187
    invoke-virtual {p1}, Lxgw;->d()Lxhu;

    .line 188
    .line 189
    .line 190
    move-result-object p1

    .line 191
    check-cast p1, Lxij;

    .line 192
    .line 193
    invoke-interface {p1, p0}, Lxij;->i(Ljava/lang/Throwable;)Lxhu;

    .line 194
    .line 195
    .line 196
    move-result-object p0

    .line 197
    check-cast p0, Lxij;

    .line 198
    .line 199
    const/16 p1, 0x3dd

    .line 200
    .line 201
    invoke-interface {p0, v4, v3, p1, v5}, Lxij;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 202
    .line 203
    .line 204
    move-result-object p0

    .line 205
    check-cast p0, Lxij;

    .line 206
    .line 207
    const-string p1, "Failed to deserialize proto"

    .line 208
    .line 209
    invoke-interface {p0, p1}, Lxij;->t(Ljava/lang/String;)V

    .line 210
    .line 211
    .line 212
    sget-object p0, Lzee;->a:Lzee;

    .line 213
    .line 214
    invoke-virtual {p0}, Laaxe;->n()Laawz;

    .line 215
    .line 216
    .line 217
    move-result-object p0

    .line 218
    invoke-virtual {p0}, Laawz;->O()V

    .line 219
    .line 220
    .line 221
    iget-object p1, p0, Laawz;->b:Laaxe;

    .line 222
    .line 223
    check-cast p1, Lzee;

    .line 224
    .line 225
    iput v0, p1, Lzee;->c:I

    .line 226
    .line 227
    iget v0, p1, Lzee;->b:I

    .line 228
    .line 229
    or-int/2addr v0, v2

    .line 230
    iput v0, p1, Lzee;->b:I

    .line 231
    .line 232
    invoke-virtual {p0}, Laawz;->J()Laaxe;

    .line 233
    .line 234
    .line 235
    move-result-object p0

    .line 236
    check-cast p0, Lzee;

    .line 237
    .line 238
    :goto_0
    return-object p0
.end method

.method public decompressFstLanguageModel(Lzio;)Lzes;
    .locals 6

    .line 1
    sget-object v0, Lzes;->a:Lzes;

    .line 2
    .line 3
    iget-object v1, p0, Lcom/google/android/keyboard/client/delight5/Decoder;->protoUtils:Lrcp;

    .line 4
    .line 5
    invoke-virtual {v1, p1}, Lrcp;->b(Laayi;)[B

    .line 6
    .line 7
    .line 8
    move-result-object p1

    .line 9
    const/4 v1, 0x0

    .line 10
    const-string v2, "decompressFstLanguageModel"

    .line 11
    .line 12
    const-string v3, "com/google/android/keyboard/client/delight5/Decoder"

    .line 13
    .line 14
    const-string v4, "Decoder.java"

    .line 15
    .line 16
    if-eqz p1, :cond_0

    .line 17
    .line 18
    :try_start_0
    invoke-static {p1}, Lcom/google/android/keyboard/client/delight5/Decoder;->decompressFstLanguageModelNative([B)[B

    .line 19
    .line 20
    .line 21
    move-result-object p0

    .line 22
    invoke-static {}, Laawt;->a()Laawt;

    .line 23
    .line 24
    .line 25
    move-result-object p1

    .line 26
    array-length v5, p0

    .line 27
    invoke-static {v0, p0, v1, v5, p1}, Laaxe;->A(Laaxe;[BIILaawt;)Laaxe;

    .line 28
    .line 29
    .line 30
    move-result-object p0

    .line 31
    invoke-static {p0}, Laaxe;->S(Laaxe;)V

    .line 32
    .line 33
    .line 34
    check-cast p0, Lzes;
    :try_end_0
    .catch Laaya; {:try_start_0 .. :try_end_0} :catch_0

    .line 35
    .line 36
    goto :goto_0

    .line 37
    :catch_0
    move-exception p0

    .line 38
    sget-object p1, Lcom/google/android/keyboard/client/delight5/Decoder;->logger:Lxin;

    .line 39
    .line 40
    invoke-virtual {p1}, Lxgw;->d()Lxhu;

    .line 41
    .line 42
    .line 43
    move-result-object p1

    .line 44
    check-cast p1, Lxij;

    .line 45
    .line 46
    invoke-interface {p1, p0}, Lxij;->i(Ljava/lang/Throwable;)Lxhu;

    .line 47
    .line 48
    .line 49
    move-result-object p0

    .line 50
    check-cast p0, Lxij;

    .line 51
    .line 52
    const/16 p1, 0x2d5

    .line 53
    .line 54
    invoke-interface {p0, v3, v2, p1, v4}, Lxij;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 55
    .line 56
    .line 57
    move-result-object p0

    .line 58
    check-cast p0, Lxij;

    .line 59
    .line 60
    const-string p1, "Failed to deserialize proto"

    .line 61
    .line 62
    invoke-interface {p0, p1}, Lxij;->t(Ljava/lang/String;)V

    .line 63
    .line 64
    .line 65
    const/4 p0, 0x0

    .line 66
    :goto_0
    move-object v0, p0

    .line 67
    if-nez v0, :cond_1

    .line 68
    .line 69
    sget-object v0, Lzes;->a:Lzes;

    .line 70
    .line 71
    goto :goto_1

    .line 72
    :cond_0
    sget-object p1, Lcom/google/android/keyboard/client/delight5/Decoder;->logger:Lxin;

    .line 73
    .line 74
    invoke-virtual {p1}, Lxgw;->d()Lxhu;

    .line 75
    .line 76
    .line 77
    move-result-object p1

    .line 78
    check-cast p1, Lxij;

    .line 79
    .line 80
    const/16 v5, 0x2c8

    .line 81
    .line 82
    invoke-interface {p1, v3, v2, v5, v4}, Lxij;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 83
    .line 84
    .line 85
    move-result-object p1

    .line 86
    check-cast p1, Lxij;

    .line 87
    .line 88
    const-string v2, "decompressFstLanguageModel() : Failed to serialize proto"

    .line 89
    .line 90
    invoke-interface {p1, v2}, Lxij;->t(Ljava/lang/String;)V

    .line 91
    .line 92
    .line 93
    iget-object p0, p0, Lcom/google/android/keyboard/client/delight5/Decoder;->metrics:Lqhw;

    .line 94
    .line 95
    sget-object p1, Lgbi;->P:Lgbi;

    .line 96
    .line 97
    const/4 v2, 0x1

    .line 98
    new-array v2, v2, [Ljava/lang/Object;

    .line 99
    .line 100
    sget-object v3, Lzei;->B:Lzei;

    .line 101
    .line 102
    aput-object v3, v2, v1

    .line 103
    .line 104
    invoke-interface {p0, p1, v2}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 105
    .line 106
    .line 107
    :cond_1
    :goto_1
    return-object v0
.end method

.method public dump(Landroid/util/Printer;Z)V
    .locals 2

    .line 1
    invoke-static {p2}, Lcom/google/android/keyboard/client/delight5/Decoder;->getDumpNative(Z)[B

    .line 2
    .line 3
    .line 4
    move-result-object p2

    .line 5
    if-eqz p2, :cond_0

    .line 6
    .line 7
    new-instance v0, Ljava/lang/String;

    .line 8
    .line 9
    sget-object v1, Ljava/nio/charset/StandardCharsets;->UTF_8:Ljava/nio/charset/Charset;

    .line 10
    .line 11
    invoke-direct {v0, p2, v1}, Ljava/lang/String;-><init>([BLjava/nio/charset/Charset;)V

    .line 12
    .line 13
    .line 14
    invoke-interface {p1, v0}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 15
    .line 16
    .line 17
    :cond_0
    iget-object p2, p0, Lcom/google/android/keyboard/client/delight5/Decoder;->currentDecoderConfiguration:Ljava/util/concurrent/atomic/AtomicReference;

    .line 18
    .line 19
    invoke-virtual {p2}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 20
    .line 21
    .line 22
    move-result-object p2

    .line 23
    check-cast p2, Lcom/google/android/keyboard/client/delight5/DecoderConfiguration;

    .line 24
    .line 25
    invoke-virtual {p2}, Lcom/google/android/keyboard/client/delight5/DecoderConfiguration;->keyboardDecoderParams()Lzdk;

    .line 26
    .line 27
    .line 28
    move-result-object v0

    .line 29
    const-string v1, "KeyboardDecoderParams"

    .line 30
    .line 31
    invoke-static {p1, v1, v0}, Lcom/google/android/keyboard/client/delight5/Decoder;->dump(Landroid/util/Printer;Ljava/lang/String;Laayi;)V

    .line 32
    .line 33
    .line 34
    invoke-virtual {p2}, Lcom/google/android/keyboard/client/delight5/DecoderConfiguration;->keyboardRuntimeParams()Lzii;

    .line 35
    .line 36
    .line 37
    move-result-object v0

    .line 38
    const-string v1, "KeyboardRuntimeParams"

    .line 39
    .line 40
    invoke-static {p1, v1, v0}, Lcom/google/android/keyboard/client/delight5/Decoder;->dump(Landroid/util/Printer;Ljava/lang/String;Laayi;)V

    .line 41
    .line 42
    .line 43
    invoke-virtual {p2}, Lcom/google/android/keyboard/client/delight5/DecoderConfiguration;->decoderExperimentParams()Lzbg;

    .line 44
    .line 45
    .line 46
    move-result-object v0

    .line 47
    const-string v1, "DecoderExperimentParams"

    .line 48
    .line 49
    invoke-static {p1, v1, v0}, Lcom/google/android/keyboard/client/delight5/Decoder;->dump(Landroid/util/Printer;Ljava/lang/String;Laayi;)V

    .line 50
    .line 51
    .line 52
    invoke-virtual {p2}, Lcom/google/android/keyboard/client/delight5/DecoderConfiguration;->keyboardLayout()Lzdi;

    .line 53
    .line 54
    .line 55
    move-result-object p2

    .line 56
    const-string v0, "KeyboardLayout"

    .line 57
    .line 58
    invoke-static {p1, v0, p2}, Lcom/google/android/keyboard/client/delight5/Decoder;->dump(Landroid/util/Printer;Ljava/lang/String;Laayi;)V

    .line 59
    .line 60
    .line 61
    iget-object p0, p0, Lcom/google/android/keyboard/client/delight5/Decoder;->appContext:Landroid/content/Context;

    .line 62
    .line 63
    invoke-static {p0}, Lcom/google/android/libraries/inputmethod/module/ModuleManager;->getInstance(Landroid/content/Context;)Lcom/google/android/libraries/inputmethod/module/ModuleManager;

    .line 64
    .line 65
    .line 66
    move-result-object p0

    .line 67
    const-class p2, Lsjz;

    .line 68
    .line 69
    invoke-virtual {p0, p2}, Lcom/google/android/libraries/inputmethod/module/ModuleManager;->b(Ljava/lang/Class;)Lqkk;

    .line 70
    .line 71
    .line 72
    move-result-object p0

    .line 73
    check-cast p0, Lsjz;

    .line 74
    .line 75
    if-eqz p0, :cond_1

    .line 76
    .line 77
    const-string p2, "UfcProcessorParams"

    .line 78
    .line 79
    invoke-interface {p0}, Lsjz;->e()Laayi;

    .line 80
    .line 81
    .line 82
    move-result-object p0

    .line 83
    invoke-static {p1, p2, p0}, Lcom/google/android/keyboard/client/delight5/Decoder;->dump(Landroid/util/Printer;Ljava/lang/String;Laayi;)V

    .line 84
    .line 85
    .line 86
    :cond_1
    return-void
.end method

.method public synthetic dump(Loby;Landroid/util/Printer;Z)V
    .locals 0

    .line 90
    invoke-interface {p0, p2, p3}, Lobz;->dump(Landroid/util/Printer;Z)V

    return-void
.end method

.method public exportStateReport()Lzbl;
    .locals 4

    .line 1
    invoke-static {}, Lcom/google/android/keyboard/client/delight5/Decoder;->exportStateReportNative()[B

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    sget-object v1, Lzbl;->a:Lzbl;

    .line 6
    .line 7
    iget-object v1, p0, Lcom/google/android/keyboard/client/delight5/Decoder;->protoUtils:Lrcp;

    .line 8
    .line 9
    const-class v2, Lzbl;

    .line 10
    .line 11
    invoke-static {v2}, Laaxe;->H(Ljava/lang/Class;)Laayo;

    .line 12
    .line 13
    .line 14
    move-result-object v2

    .line 15
    invoke-virtual {v1, v2, v0}, Lrcp;->a(Laayo;[B)Laayi;

    .line 16
    .line 17
    .line 18
    move-result-object v0

    .line 19
    check-cast v0, Lzbl;

    .line 20
    .line 21
    if-nez v0, :cond_0

    .line 22
    .line 23
    sget-object v0, Lzbl;->a:Lzbl;

    .line 24
    .line 25
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 26
    .line 27
    .line 28
    move-result-object v0

    .line 29
    check-cast v0, Lzbk;

    .line 30
    .line 31
    goto :goto_0

    .line 32
    :cond_0
    invoke-virtual {v0}, Laaxe;->q()Laawz;

    .line 33
    .line 34
    .line 35
    move-result-object v0

    .line 36
    check-cast v0, Lzbk;

    .line 37
    .line 38
    :goto_0
    iget-object v1, p0, Lcom/google/android/keyboard/client/delight5/Decoder;->currentDecoderConfiguration:Ljava/util/concurrent/atomic/AtomicReference;

    .line 39
    .line 40
    invoke-virtual {v1}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 41
    .line 42
    .line 43
    move-result-object v1

    .line 44
    check-cast v1, Lcom/google/android/keyboard/client/delight5/DecoderConfiguration;

    .line 45
    .line 46
    invoke-virtual {v1}, Lcom/google/android/keyboard/client/delight5/DecoderConfiguration;->keyboardRuntimeParams()Lzii;

    .line 47
    .line 48
    .line 49
    move-result-object v2

    .line 50
    if-eqz v2, :cond_1

    .line 51
    .line 52
    invoke-virtual {v1}, Lcom/google/android/keyboard/client/delight5/DecoderConfiguration;->keyboardRuntimeParams()Lzii;

    .line 53
    .line 54
    .line 55
    move-result-object v2

    .line 56
    invoke-virtual {v0}, Laawz;->O()V

    .line 57
    .line 58
    .line 59
    iget-object v3, v0, Lzbk;->b:Laaxe;

    .line 60
    .line 61
    check-cast v3, Lzbl;

    .line 62
    .line 63
    invoke-static {v2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 64
    .line 65
    .line 66
    iput-object v2, v3, Lzbl;->e:Lzii;

    .line 67
    .line 68
    iget v2, v3, Lzbl;->b:I

    .line 69
    .line 70
    or-int/lit8 v2, v2, 0x1

    .line 71
    .line 72
    iput v2, v3, Lzbl;->b:I

    .line 73
    .line 74
    :cond_1
    invoke-virtual {v1}, Lcom/google/android/keyboard/client/delight5/DecoderConfiguration;->keyboardDecoderParams()Lzdk;

    .line 75
    .line 76
    .line 77
    move-result-object v2

    .line 78
    if-eqz v2, :cond_2

    .line 79
    .line 80
    invoke-virtual {v1}, Lcom/google/android/keyboard/client/delight5/DecoderConfiguration;->keyboardDecoderParams()Lzdk;

    .line 81
    .line 82
    .line 83
    move-result-object v2

    .line 84
    invoke-virtual {v0}, Laawz;->O()V

    .line 85
    .line 86
    .line 87
    iget-object v3, v0, Lzbk;->b:Laaxe;

    .line 88
    .line 89
    check-cast v3, Lzbl;

    .line 90
    .line 91
    invoke-static {v2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 92
    .line 93
    .line 94
    iput-object v2, v3, Lzbl;->f:Lzdk;

    .line 95
    .line 96
    iget v2, v3, Lzbl;->b:I

    .line 97
    .line 98
    or-int/lit8 v2, v2, 0x4

    .line 99
    .line 100
    iput v2, v3, Lzbl;->b:I

    .line 101
    .line 102
    :cond_2
    invoke-virtual {v1}, Lcom/google/android/keyboard/client/delight5/DecoderConfiguration;->decoderExperimentParams()Lzbg;

    .line 103
    .line 104
    .line 105
    move-result-object v2

    .line 106
    if-eqz v2, :cond_3

    .line 107
    .line 108
    invoke-virtual {v1}, Lcom/google/android/keyboard/client/delight5/DecoderConfiguration;->decoderExperimentParams()Lzbg;

    .line 109
    .line 110
    .line 111
    move-result-object v1

    .line 112
    invoke-virtual {v0}, Laawz;->O()V

    .line 113
    .line 114
    .line 115
    iget-object v2, v0, Lzbk;->b:Laaxe;

    .line 116
    .line 117
    check-cast v2, Lzbl;

    .line 118
    .line 119
    invoke-static {v1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 120
    .line 121
    .line 122
    iput-object v1, v2, Lzbl;->g:Lzbg;

    .line 123
    .line 124
    iget v1, v2, Lzbl;->b:I

    .line 125
    .line 126
    or-int/lit8 v1, v1, 0x8

    .line 127
    .line 128
    iput v1, v2, Lzbl;->b:I

    .line 129
    .line 130
    :cond_3
    invoke-direct {p0, v0}, Lcom/google/android/keyboard/client/delight5/Decoder;->maybeExportUserFeatureCache(Lzbk;)V

    .line 131
    .line 132
    .line 133
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 134
    .line 135
    .line 136
    move-result-object p0

    .line 137
    check-cast p0, Lzbl;

    .line 138
    .line 139
    return-object p0
.end method

.method public finishComposing(Lzep;)Lzeq;
    .locals 4

    .line 1
    iget-object v0, p0, Lcom/google/android/keyboard/client/delight5/Decoder;->protoUtils:Lrcp;

    .line 2
    .line 3
    invoke-virtual {v0, p1}, Lrcp;->b(Laayi;)[B

    .line 4
    .line 5
    .line 6
    move-result-object p1

    .line 7
    if-nez p1, :cond_0

    .line 8
    .line 9
    sget-object p1, Lcom/google/android/keyboard/client/delight5/Decoder;->logger:Lxin;

    .line 10
    .line 11
    invoke-virtual {p1}, Lxgw;->d()Lxhu;

    .line 12
    .line 13
    .line 14
    move-result-object p1

    .line 15
    check-cast p1, Lxij;

    .line 16
    .line 17
    const/16 v0, 0x554

    .line 18
    .line 19
    const-string v1, "Decoder.java"

    .line 20
    .line 21
    const-string v2, "com/google/android/keyboard/client/delight5/Decoder"

    .line 22
    .line 23
    const-string v3, "finishComposing"

    .line 24
    .line 25
    invoke-interface {p1, v2, v3, v0, v1}, Lxij;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 26
    .line 27
    .line 28
    move-result-object p1

    .line 29
    check-cast p1, Lxij;

    .line 30
    .line 31
    const-string v0, "finishComposing() : Failed to serialize proto"

    .line 32
    .line 33
    invoke-interface {p1, v0}, Lxij;->t(Ljava/lang/String;)V

    .line 34
    .line 35
    .line 36
    iget-object p0, p0, Lcom/google/android/keyboard/client/delight5/Decoder;->metrics:Lqhw;

    .line 37
    .line 38
    sget-object p1, Lgbi;->P:Lgbi;

    .line 39
    .line 40
    const/4 v0, 0x1

    .line 41
    new-array v0, v0, [Ljava/lang/Object;

    .line 42
    .line 43
    sget-object v1, Lzei;->H:Lzei;

    .line 44
    .line 45
    const/4 v2, 0x0

    .line 46
    aput-object v1, v0, v2

    .line 47
    .line 48
    invoke-interface {p0, p1, v0}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 49
    .line 50
    .line 51
    sget-object p0, Lzeq;->a:Lzeq;

    .line 52
    .line 53
    goto :goto_0

    .line 54
    :cond_0
    iget-object p0, p0, Lcom/google/android/keyboard/client/delight5/Decoder;->protoUtils:Lrcp;

    .line 55
    .line 56
    invoke-static {p1}, Lcom/google/android/keyboard/client/delight5/Decoder;->finishComposingNative([B)[B

    .line 57
    .line 58
    .line 59
    move-result-object p1

    .line 60
    sget-object v0, Lzeq;->a:Lzeq;

    .line 61
    .line 62
    const-class v0, Lzeq;

    .line 63
    .line 64
    invoke-static {v0}, Laaxe;->H(Ljava/lang/Class;)Laayo;

    .line 65
    .line 66
    .line 67
    move-result-object v0

    .line 68
    invoke-virtual {p0, v0, p1}, Lrcp;->a(Laayo;[B)Laayi;

    .line 69
    .line 70
    .line 71
    move-result-object p0

    .line 72
    check-cast p0, Lzeq;

    .line 73
    .line 74
    if-nez p0, :cond_1

    .line 75
    .line 76
    sget-object p0, Lzeq;->a:Lzeq;

    .line 77
    .line 78
    :cond_1
    :goto_0
    return-object p0
.end method

.method public finishSession(Lzer;)Lzic;
    .locals 4

    .line 1
    iget-object v0, p0, Lcom/google/android/keyboard/client/delight5/Decoder;->protoUtils:Lrcp;

    .line 2
    .line 3
    invoke-virtual {v0, p1}, Lrcp;->b(Laayi;)[B

    .line 4
    .line 5
    .line 6
    move-result-object p1

    .line 7
    if-nez p1, :cond_0

    .line 8
    .line 9
    sget-object p1, Lcom/google/android/keyboard/client/delight5/Decoder;->logger:Lxin;

    .line 10
    .line 11
    invoke-virtual {p1}, Lxgw;->d()Lxhu;

    .line 12
    .line 13
    .line 14
    move-result-object p1

    .line 15
    check-cast p1, Lxij;

    .line 16
    .line 17
    const/16 v0, 0x58e

    .line 18
    .line 19
    const-string v1, "Decoder.java"

    .line 20
    .line 21
    const-string v2, "com/google/android/keyboard/client/delight5/Decoder"

    .line 22
    .line 23
    const-string v3, "finishSession"

    .line 24
    .line 25
    invoke-interface {p1, v2, v3, v0, v1}, Lxij;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 26
    .line 27
    .line 28
    move-result-object p1

    .line 29
    check-cast p1, Lxij;

    .line 30
    .line 31
    const-string v0, "finishSession() : Failed to serialize proto"

    .line 32
    .line 33
    invoke-interface {p1, v0}, Lxij;->t(Ljava/lang/String;)V

    .line 34
    .line 35
    .line 36
    iget-object p0, p0, Lcom/google/android/keyboard/client/delight5/Decoder;->metrics:Lqhw;

    .line 37
    .line 38
    sget-object p1, Lgbi;->P:Lgbi;

    .line 39
    .line 40
    const/4 v0, 0x1

    .line 41
    new-array v0, v0, [Ljava/lang/Object;

    .line 42
    .line 43
    sget-object v1, Lzei;->G:Lzei;

    .line 44
    .line 45
    const/4 v2, 0x0

    .line 46
    aput-object v1, v0, v2

    .line 47
    .line 48
    invoke-interface {p0, p1, v0}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 49
    .line 50
    .line 51
    sget-object p0, Lzic;->a:Lzic;

    .line 52
    .line 53
    goto :goto_0

    .line 54
    :cond_0
    invoke-static {p1}, Lcom/google/android/keyboard/client/delight5/Decoder;->finishSessionNative([B)[B

    .line 55
    .line 56
    .line 57
    move-result-object p1

    .line 58
    if-eqz p1, :cond_1

    .line 59
    .line 60
    array-length v0, p1

    .line 61
    if-eqz v0, :cond_1

    .line 62
    .line 63
    iget-object p0, p0, Lcom/google/android/keyboard/client/delight5/Decoder;->protoUtils:Lrcp;

    .line 64
    .line 65
    sget-object v0, Lzic;->a:Lzic;

    .line 66
    .line 67
    const-class v0, Lzic;

    .line 68
    .line 69
    invoke-static {v0}, Laaxe;->H(Ljava/lang/Class;)Laayo;

    .line 70
    .line 71
    .line 72
    move-result-object v0

    .line 73
    invoke-virtual {p0, v0, p1}, Lrcp;->a(Laayo;[B)Laayi;

    .line 74
    .line 75
    .line 76
    move-result-object p0

    .line 77
    check-cast p0, Lzic;

    .line 78
    .line 79
    if-nez p0, :cond_2

    .line 80
    .line 81
    sget-object p0, Lzic;->a:Lzic;

    .line 82
    .line 83
    goto :goto_0

    .line 84
    :cond_1
    sget-object p0, Lzic;->a:Lzic;

    .line 85
    .line 86
    :cond_2
    :goto_0
    return-object p0
.end method

.method public flushPersonalizedDataToDisk(J)Z
    .locals 0

    .line 1
    iget-object p0, p0, Lcom/google/android/keyboard/client/delight5/Decoder;->hasNativeDecoder:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 2
    .line 3
    invoke-virtual {p0}, Ljava/util/concurrent/atomic/AtomicBoolean;->get()Z

    .line 4
    .line 5
    .line 6
    move-result p0

    .line 7
    if-nez p0, :cond_0

    .line 8
    .line 9
    const/4 p0, 0x0

    .line 10
    goto :goto_0

    .line 11
    :cond_0
    invoke-static {p1, p2}, Lcom/google/android/keyboard/client/delight5/Decoder;->flushPersonalizedDataToDiskNative(J)Z

    .line 12
    .line 13
    .line 14
    move-result p0

    .line 15
    :goto_0
    return p0
.end method

.method public forgetTermsFromUserHistory([Ljava/lang/String;J)Z
    .locals 0

    .line 1
    iget-object p0, p0, Lcom/google/android/keyboard/client/delight5/Decoder;->hasNativeDecoder:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 2
    .line 3
    invoke-virtual {p0}, Ljava/util/concurrent/atomic/AtomicBoolean;->get()Z

    .line 4
    .line 5
    .line 6
    move-result p0

    .line 7
    if-nez p0, :cond_0

    .line 8
    .line 9
    const/4 p0, 0x0

    .line 10
    goto :goto_0

    .line 11
    :cond_0
    invoke-static {p1, p2, p3}, Lcom/google/android/keyboard/client/delight5/Decoder;->forgetTermsFromUserHistoryNative([Ljava/lang/String;J)Z

    .line 12
    .line 13
    .line 14
    move-result p0

    .line 15
    :goto_0
    return p0
.end method

.method public getAllPendingMetrics()Lzic;
    .locals 2

    .line 1
    sget-object v0, Lzic;->a:Lzic;

    .line 2
    .line 3
    iget-object p0, p0, Lcom/google/android/keyboard/client/delight5/Decoder;->protoUtils:Lrcp;

    .line 4
    .line 5
    const-class v0, Lzic;

    .line 6
    .line 7
    invoke-static {v0}, Laaxe;->H(Ljava/lang/Class;)Laayo;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    invoke-static {}, Lcom/google/android/keyboard/client/delight5/Decoder;->getAllPendingMetricsNative()[B

    .line 12
    .line 13
    .line 14
    move-result-object v1

    .line 15
    invoke-virtual {p0, v0, v1}, Lrcp;->a(Laayo;[B)Laayi;

    .line 16
    .line 17
    .line 18
    move-result-object p0

    .line 19
    check-cast p0, Lzic;

    .line 20
    .line 21
    if-nez p0, :cond_0

    .line 22
    .line 23
    sget-object p0, Lzic;->a:Lzic;

    .line 24
    .line 25
    :cond_0
    return-object p0
.end method

.method public getApplicationContext()Landroid/content/Context;
    .locals 0

    .line 1
    iget-object p0, p0, Lcom/google/android/keyboard/client/delight5/Decoder;->appContext:Landroid/content/Context;

    .line 2
    .line 3
    return-object p0
.end method

.method public getBlocklistedWords()Lzex;
    .locals 3

    .line 1
    sget-object v0, Lzex;->a:Lzex;

    .line 2
    .line 3
    invoke-static {}, Lcom/google/android/keyboard/client/delight5/Decoder;->getBlocklistedWordsNative()[B

    .line 4
    .line 5
    .line 6
    move-result-object v1

    .line 7
    invoke-virtual {v0}, Laaxe;->I()Laayo;

    .line 8
    .line 9
    .line 10
    move-result-object v2

    .line 11
    iget-object p0, p0, Lcom/google/android/keyboard/client/delight5/Decoder;->protoUtils:Lrcp;

    .line 12
    .line 13
    invoke-virtual {p0, v2, v1}, Lrcp;->a(Laayo;[B)Laayi;

    .line 14
    .line 15
    .line 16
    move-result-object p0

    .line 17
    check-cast p0, Lzex;

    .line 18
    .line 19
    if-eqz p0, :cond_0

    .line 20
    .line 21
    move-object v0, p0

    .line 22
    :cond_0
    return-object v0
.end method

.method public getConfigurationBeforeLastReset()Lcom/google/android/keyboard/client/delight5/DecoderConfiguration;
    .locals 0

    .line 1
    iget-object p0, p0, Lcom/google/android/keyboard/client/delight5/Decoder;->lastDecoderConfiguration:Ljava/util/concurrent/atomic/AtomicReference;

    .line 2
    .line 3
    invoke-virtual {p0}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    check-cast p0, Lcom/google/android/keyboard/client/delight5/DecoderConfiguration;

    .line 8
    .line 9
    return-object p0
.end method

.method public getContentSources(Lzey;)Lzfa;
    .locals 2

    .line 1
    sget-object v0, Lzfa;->a:Lzfa;

    .line 2
    .line 3
    iget-object v1, p0, Lcom/google/android/keyboard/client/delight5/Decoder;->protoUtils:Lrcp;

    .line 4
    .line 5
    invoke-virtual {v1, p1}, Lrcp;->b(Laayi;)[B

    .line 6
    .line 7
    .line 8
    move-result-object p1

    .line 9
    if-eqz p1, :cond_0

    .line 10
    .line 11
    iget-object p0, p0, Lcom/google/android/keyboard/client/delight5/Decoder;->protoUtils:Lrcp;

    .line 12
    .line 13
    invoke-static {p1}, Lcom/google/android/keyboard/client/delight5/Decoder;->getContentSourcesNative([B)[B

    .line 14
    .line 15
    .line 16
    move-result-object p1

    .line 17
    const-class v1, Lzfa;

    .line 18
    .line 19
    invoke-static {v1}, Laaxe;->H(Ljava/lang/Class;)Laayo;

    .line 20
    .line 21
    .line 22
    move-result-object v1

    .line 23
    invoke-virtual {p0, v1, p1}, Lrcp;->a(Laayo;[B)Laayi;

    .line 24
    .line 25
    .line 26
    move-result-object p0

    .line 27
    check-cast p0, Lzfa;

    .line 28
    .line 29
    if-eqz p0, :cond_0

    .line 30
    .line 31
    move-object v0, p0

    .line 32
    :cond_0
    return-object v0
.end method

.method public getCurrentConfiguration()Lcom/google/android/keyboard/client/delight5/DecoderConfiguration;
    .locals 0

    .line 1
    iget-object p0, p0, Lcom/google/android/keyboard/client/delight5/Decoder;->currentDecoderConfiguration:Ljava/util/concurrent/atomic/AtomicReference;

    .line 2
    .line 3
    invoke-virtual {p0}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    check-cast p0, Lcom/google/android/keyboard/client/delight5/DecoderConfiguration;

    .line 8
    .line 9
    return-object p0
.end method

.method public getDebugState()Lzfb;
    .locals 2

    .line 1
    invoke-static {}, Lcom/google/android/keyboard/client/delight5/Decoder;->getDebugStateNative()[B

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    sget-object v1, Lzfb;->a:Lzfb;

    .line 6
    .line 7
    iget-object p0, p0, Lcom/google/android/keyboard/client/delight5/Decoder;->protoUtils:Lrcp;

    .line 8
    .line 9
    const-class v1, Lzfb;

    .line 10
    .line 11
    invoke-static {v1}, Laaxe;->H(Ljava/lang/Class;)Laayo;

    .line 12
    .line 13
    .line 14
    move-result-object v1

    .line 15
    invoke-virtual {p0, v1, v0}, Lrcp;->a(Laayo;[B)Laayi;

    .line 16
    .line 17
    .line 18
    move-result-object p0

    .line 19
    check-cast p0, Lzfb;

    .line 20
    .line 21
    if-nez p0, :cond_0

    .line 22
    .line 23
    sget-object p0, Lzfb;->a:Lzfb;

    .line 24
    .line 25
    :cond_0
    return-object p0
.end method

.method public getDumpableTag()Ljava/lang/String;
    .locals 0

    .line 1
    const-string p0, "Delight5Decoder"

    .line 2
    .line 3
    return-object p0
.end method

.method public getInputContext(Lzfc;)Lzfd;
    .locals 4

    .line 1
    invoke-virtual {p0}, Lcom/google/android/keyboard/client/delight5/Decoder;->isReadyForLiteral()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-nez v0, :cond_0

    .line 6
    .line 7
    sget-object p0, Lzfd;->a:Lzfd;

    .line 8
    .line 9
    goto :goto_0

    .line 10
    :cond_0
    iget-object v0, p0, Lcom/google/android/keyboard/client/delight5/Decoder;->protoUtils:Lrcp;

    .line 11
    .line 12
    invoke-virtual {v0, p1}, Lrcp;->b(Laayi;)[B

    .line 13
    .line 14
    .line 15
    move-result-object p1

    .line 16
    if-nez p1, :cond_1

    .line 17
    .line 18
    sget-object p1, Lcom/google/android/keyboard/client/delight5/Decoder;->logger:Lxin;

    .line 19
    .line 20
    invoke-virtual {p1}, Lxgw;->d()Lxhu;

    .line 21
    .line 22
    .line 23
    move-result-object p1

    .line 24
    check-cast p1, Lxij;

    .line 25
    .line 26
    const/16 v0, 0x56e

    .line 27
    .line 28
    const-string v1, "Decoder.java"

    .line 29
    .line 30
    const-string v2, "com/google/android/keyboard/client/delight5/Decoder"

    .line 31
    .line 32
    const-string v3, "getInputContext"

    .line 33
    .line 34
    invoke-interface {p1, v2, v3, v0, v1}, Lxij;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 35
    .line 36
    .line 37
    move-result-object p1

    .line 38
    check-cast p1, Lxij;

    .line 39
    .line 40
    const-string v0, "getInputContext() : Failed to serialize proto"

    .line 41
    .line 42
    invoke-interface {p1, v0}, Lxij;->t(Ljava/lang/String;)V

    .line 43
    .line 44
    .line 45
    iget-object p0, p0, Lcom/google/android/keyboard/client/delight5/Decoder;->metrics:Lqhw;

    .line 46
    .line 47
    sget-object p1, Lgbi;->P:Lgbi;

    .line 48
    .line 49
    const/4 v0, 0x1

    .line 50
    new-array v0, v0, [Ljava/lang/Object;

    .line 51
    .line 52
    sget-object v1, Lzei;->A:Lzei;

    .line 53
    .line 54
    const/4 v2, 0x0

    .line 55
    aput-object v1, v0, v2

    .line 56
    .line 57
    invoke-interface {p0, p1, v0}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 58
    .line 59
    .line 60
    sget-object p0, Lzfd;->a:Lzfd;

    .line 61
    .line 62
    goto :goto_0

    .line 63
    :cond_1
    iget-object p0, p0, Lcom/google/android/keyboard/client/delight5/Decoder;->protoUtils:Lrcp;

    .line 64
    .line 65
    invoke-static {p1}, Lcom/google/android/keyboard/client/delight5/Decoder;->getInputContextNative([B)[B

    .line 66
    .line 67
    .line 68
    move-result-object p1

    .line 69
    sget-object v0, Lzfd;->a:Lzfd;

    .line 70
    .line 71
    const-class v0, Lzfd;

    .line 72
    .line 73
    invoke-static {v0}, Laaxe;->H(Ljava/lang/Class;)Laayo;

    .line 74
    .line 75
    .line 76
    move-result-object v0

    .line 77
    invoke-virtual {p0, v0, p1}, Lrcp;->a(Laayo;[B)Laayi;

    .line 78
    .line 79
    .line 80
    move-result-object p0

    .line 81
    check-cast p0, Lzfd;

    .line 82
    .line 83
    if-nez p0, :cond_2

    .line 84
    .line 85
    sget-object p0, Lzfd;->a:Lzfd;

    .line 86
    .line 87
    :cond_2
    :goto_0
    return-object p0
.end method

.method public getKeyboardLayout()[B
    .locals 4

    .line 1
    iget-object p0, p0, Lcom/google/android/keyboard/client/delight5/Decoder;->hasNativeDecoder:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 2
    .line 3
    invoke-virtual {p0}, Ljava/util/concurrent/atomic/AtomicBoolean;->get()Z

    .line 4
    .line 5
    .line 6
    move-result p0

    .line 7
    if-nez p0, :cond_0

    .line 8
    .line 9
    sget-object p0, Lcom/google/android/keyboard/client/delight5/Decoder;->logger:Lxin;

    .line 10
    .line 11
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 12
    .line 13
    .line 14
    move-result-object p0

    .line 15
    check-cast p0, Lxij;

    .line 16
    .line 17
    const/16 v0, 0x23e

    .line 18
    .line 19
    const-string v1, "Decoder.java"

    .line 20
    .line 21
    const-string v2, "com/google/android/keyboard/client/delight5/Decoder"

    .line 22
    .line 23
    const-string v3, "getKeyboardLayout"

    .line 24
    .line 25
    invoke-interface {p0, v2, v3, v0, v1}, Lxij;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 26
    .line 27
    .line 28
    move-result-object p0

    .line 29
    check-cast p0, Lxij;

    .line 30
    .line 31
    const-string v0, "getKeyboardLayout() : Native lib is not ready."

    .line 32
    .line 33
    invoke-interface {p0, v0}, Lxij;->t(Ljava/lang/String;)V

    .line 34
    .line 35
    .line 36
    const/4 p0, 0x0

    .line 37
    return-object p0

    .line 38
    :cond_0
    invoke-static {}, Lcom/google/android/keyboard/client/delight5/Decoder;->getKeyboardLayoutNative()[B

    .line 39
    .line 40
    .line 41
    move-result-object p0

    .line 42
    return-object p0
.end method

.method public getLanguageModelsContainingTerms(Lzfe;)Lzff;
    .locals 4

    .line 1
    invoke-virtual {p0}, Lcom/google/android/keyboard/client/delight5/Decoder;->isReadyForTouch()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-nez v0, :cond_0

    .line 6
    .line 7
    sget-object p0, Lzff;->a:Lzff;

    .line 8
    .line 9
    goto :goto_0

    .line 10
    :cond_0
    iget-object v0, p0, Lcom/google/android/keyboard/client/delight5/Decoder;->protoUtils:Lrcp;

    .line 11
    .line 12
    invoke-virtual {v0, p1}, Lrcp;->b(Laayi;)[B

    .line 13
    .line 14
    .line 15
    move-result-object p1

    .line 16
    if-nez p1, :cond_1

    .line 17
    .line 18
    sget-object p1, Lcom/google/android/keyboard/client/delight5/Decoder;->logger:Lxin;

    .line 19
    .line 20
    invoke-virtual {p1}, Lxgw;->d()Lxhu;

    .line 21
    .line 22
    .line 23
    move-result-object p1

    .line 24
    check-cast p1, Lxij;

    .line 25
    .line 26
    const/16 v0, 0x521

    .line 27
    .line 28
    const-string v1, "Decoder.java"

    .line 29
    .line 30
    const-string v2, "com/google/android/keyboard/client/delight5/Decoder"

    .line 31
    .line 32
    const-string v3, "getLanguageModelsContainingTerms"

    .line 33
    .line 34
    invoke-interface {p1, v2, v3, v0, v1}, Lxij;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 35
    .line 36
    .line 37
    move-result-object p1

    .line 38
    check-cast p1, Lxij;

    .line 39
    .line 40
    const-string v0, "getLanguageModelsContainingTerms() : Failed to serialize proto"

    .line 41
    .line 42
    invoke-interface {p1, v0}, Lxij;->t(Ljava/lang/String;)V

    .line 43
    .line 44
    .line 45
    iget-object p0, p0, Lcom/google/android/keyboard/client/delight5/Decoder;->metrics:Lqhw;

    .line 46
    .line 47
    sget-object p1, Lgbi;->P:Lgbi;

    .line 48
    .line 49
    const/4 v0, 0x1

    .line 50
    new-array v0, v0, [Ljava/lang/Object;

    .line 51
    .line 52
    sget-object v1, Lzei;->z:Lzei;

    .line 53
    .line 54
    const/4 v2, 0x0

    .line 55
    aput-object v1, v0, v2

    .line 56
    .line 57
    invoke-interface {p0, p1, v0}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 58
    .line 59
    .line 60
    sget-object p0, Lzff;->a:Lzff;

    .line 61
    .line 62
    goto :goto_0

    .line 63
    :cond_1
    iget-object p0, p0, Lcom/google/android/keyboard/client/delight5/Decoder;->protoUtils:Lrcp;

    .line 64
    .line 65
    invoke-static {p1}, Lcom/google/android/keyboard/client/delight5/Decoder;->getLanguageModelsContainingTermsNative([B)[B

    .line 66
    .line 67
    .line 68
    move-result-object p1

    .line 69
    sget-object v0, Lzff;->a:Lzff;

    .line 70
    .line 71
    const-class v0, Lzff;

    .line 72
    .line 73
    invoke-static {v0}, Laaxe;->H(Ljava/lang/Class;)Laayo;

    .line 74
    .line 75
    .line 76
    move-result-object v0

    .line 77
    invoke-virtual {p0, v0, p1}, Lrcp;->a(Laayo;[B)Laayi;

    .line 78
    .line 79
    .line 80
    move-result-object p0

    .line 81
    check-cast p0, Lzff;

    .line 82
    .line 83
    if-nez p0, :cond_2

    .line 84
    .line 85
    sget-object p0, Lzff;->a:Lzff;

    .line 86
    .line 87
    :cond_2
    :goto_0
    return-object p0
.end method

.method public getLmContentVersion(Lzio;)J
    .locals 4

    .line 1
    iget-object v0, p0, Lcom/google/android/keyboard/client/delight5/Decoder;->protoUtils:Lrcp;

    .line 2
    .line 3
    invoke-virtual {v0, p1}, Lrcp;->b(Laayi;)[B

    .line 4
    .line 5
    .line 6
    move-result-object p1

    .line 7
    if-nez p1, :cond_0

    .line 8
    .line 9
    sget-object p1, Lcom/google/android/keyboard/client/delight5/Decoder;->logger:Lxin;

    .line 10
    .line 11
    invoke-virtual {p1}, Lxgw;->d()Lxhu;

    .line 12
    .line 13
    .line 14
    move-result-object p1

    .line 15
    check-cast p1, Lxij;

    .line 16
    .line 17
    const/16 v0, 0x2b3

    .line 18
    .line 19
    const-string v1, "Decoder.java"

    .line 20
    .line 21
    const-string v2, "com/google/android/keyboard/client/delight5/Decoder"

    .line 22
    .line 23
    const-string v3, "getLmContentVersion"

    .line 24
    .line 25
    invoke-interface {p1, v2, v3, v0, v1}, Lxij;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 26
    .line 27
    .line 28
    move-result-object p1

    .line 29
    check-cast p1, Lxij;

    .line 30
    .line 31
    const-string v0, "getLmContentVersion() : Failed to serialize proto"

    .line 32
    .line 33
    invoke-interface {p1, v0}, Lxij;->t(Ljava/lang/String;)V

    .line 34
    .line 35
    .line 36
    iget-object p0, p0, Lcom/google/android/keyboard/client/delight5/Decoder;->metrics:Lqhw;

    .line 37
    .line 38
    sget-object p1, Lgbi;->P:Lgbi;

    .line 39
    .line 40
    const/4 v0, 0x1

    .line 41
    new-array v0, v0, [Ljava/lang/Object;

    .line 42
    .line 43
    sget-object v1, Lzei;->d:Lzei;

    .line 44
    .line 45
    const/4 v2, 0x0

    .line 46
    aput-object v1, v0, v2

    .line 47
    .line 48
    invoke-interface {p0, p1, v0}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 49
    .line 50
    .line 51
    const-wide/16 p0, -0x1

    .line 52
    .line 53
    goto :goto_0

    .line 54
    :cond_0
    invoke-static {p1}, Lcom/google/android/keyboard/client/delight5/Decoder;->getLmContentVersionNative([B)J

    .line 55
    .line 56
    .line 57
    move-result-wide p0

    .line 58
    :goto_0
    return-wide p0
.end method

.method public getMetricsByClientId(J)Lzid;
    .locals 1

    .line 1
    sget-object v0, Lzid;->a:Lzid;

    .line 2
    .line 3
    iget-object p0, p0, Lcom/google/android/keyboard/client/delight5/Decoder;->protoUtils:Lrcp;

    .line 4
    .line 5
    const-class v0, Lzid;

    .line 6
    .line 7
    invoke-static {v0}, Laaxe;->H(Ljava/lang/Class;)Laayo;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    invoke-static {p1, p2}, Lcom/google/android/keyboard/client/delight5/Decoder;->getMetricsByClientIdNative(J)[B

    .line 12
    .line 13
    .line 14
    move-result-object p1

    .line 15
    invoke-virtual {p0, v0, p1}, Lrcp;->a(Laayo;[B)Laayi;

    .line 16
    .line 17
    .line 18
    move-result-object p0

    .line 19
    check-cast p0, Lzid;

    .line 20
    .line 21
    if-nez p0, :cond_0

    .line 22
    .line 23
    sget-object p0, Lzid;->a:Lzid;

    .line 24
    .line 25
    :cond_0
    return-object p0
.end method

.method public getNativeHandle()J
    .locals 2

    .line 1
    iget-object p0, p0, Lcom/google/android/keyboard/client/delight5/Decoder;->nativeHandle:Ljava/util/concurrent/atomic/AtomicLong;

    .line 2
    .line 3
    invoke-virtual {p0}, Ljava/util/concurrent/atomic/AtomicLong;->get()J

    .line 4
    .line 5
    .line 6
    move-result-wide v0

    .line 7
    return-wide v0
.end method

.method public getSpatialModelVersion()Ljava/lang/String;
    .locals 5

    .line 1
    const-string p0, ""

    .line 2
    .line 3
    :try_start_0
    invoke-static {}, Lcom/google/android/keyboard/client/delight5/Decoder;->getSpatialModelVersionNative()[B

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    if-eqz v0, :cond_0

    .line 8
    .line 9
    new-instance v1, Ljava/lang/String;

    .line 10
    .line 11
    sget-object v2, Ljava/nio/charset/StandardCharsets;->UTF_8:Ljava/nio/charset/Charset;

    .line 12
    .line 13
    invoke-direct {v1, v0, v2}, Ljava/lang/String;-><init>([BLjava/nio/charset/Charset;)V
    :try_end_0
    .catch Ljava/lang/RuntimeException; {:try_start_0 .. :try_end_0} :catch_0

    .line 14
    .line 15
    .line 16
    move-object p0, v1

    .line 17
    goto :goto_0

    .line 18
    :catch_0
    sget-object v0, Lcom/google/android/keyboard/client/delight5/Decoder;->logger:Lxin;

    .line 19
    .line 20
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 21
    .line 22
    .line 23
    move-result-object v0

    .line 24
    check-cast v0, Lxij;

    .line 25
    .line 26
    const/16 v1, 0x5dc

    .line 27
    .line 28
    const-string v2, "Decoder.java"

    .line 29
    .line 30
    const-string v3, "com/google/android/keyboard/client/delight5/Decoder"

    .line 31
    .line 32
    const-string v4, "getSpatialModelVersion"

    .line 33
    .line 34
    invoke-interface {v0, v3, v4, v1, v2}, Lxij;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 35
    .line 36
    .line 37
    move-result-object v0

    .line 38
    check-cast v0, Lxij;

    .line 39
    .line 40
    const-string v1, "Failed to get spatial model version."

    .line 41
    .line 42
    invoke-interface {v0, v1}, Lxij;->t(Ljava/lang/String;)V

    .line 43
    .line 44
    .line 45
    :cond_0
    :goto_0
    return-object p0
.end method

.method public isLanguageModelCompatible(Lzio;)Z
    .locals 3

    .line 1
    iget-object p0, p0, Lcom/google/android/keyboard/client/delight5/Decoder;->protoUtils:Lrcp;

    .line 2
    .line 3
    invoke-virtual {p0, p1}, Lrcp;->b(Laayi;)[B

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    if-nez p0, :cond_0

    .line 8
    .line 9
    sget-object p0, Lcom/google/android/keyboard/client/delight5/Decoder;->logger:Lxin;

    .line 10
    .line 11
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 12
    .line 13
    .line 14
    move-result-object p0

    .line 15
    check-cast p0, Lxij;

    .line 16
    .line 17
    const/16 p1, 0x316

    .line 18
    .line 19
    const-string v0, "Decoder.java"

    .line 20
    .line 21
    const-string v1, "com/google/android/keyboard/client/delight5/Decoder"

    .line 22
    .line 23
    const-string v2, "isLanguageModelCompatible"

    .line 24
    .line 25
    invoke-interface {p0, v1, v2, p1, v0}, Lxij;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 26
    .line 27
    .line 28
    move-result-object p0

    .line 29
    check-cast p0, Lxij;

    .line 30
    .line 31
    const-string p1, "isLanguageModelCompatible() : Failed to serialize proto"

    .line 32
    .line 33
    invoke-interface {p0, p1}, Lxij;->t(Ljava/lang/String;)V

    .line 34
    .line 35
    .line 36
    const/4 p0, 0x0

    .line 37
    goto :goto_0

    .line 38
    :cond_0
    invoke-static {p0}, Lcom/google/android/keyboard/client/delight5/Decoder;->isLanguageModelCompatibleNative([B)Z

    .line 39
    .line 40
    .line 41
    move-result p0

    .line 42
    :goto_0
    return p0
.end method

.method public isReadyForLiteral()Z
    .locals 0

    .line 1
    iget-object p0, p0, Lcom/google/android/keyboard/client/delight5/Decoder;->hasNativeDecoder:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 2
    .line 3
    invoke-virtual {p0}, Ljava/util/concurrent/atomic/AtomicBoolean;->get()Z

    .line 4
    .line 5
    .line 6
    move-result p0

    .line 7
    return p0
.end method

.method public isReadyForTouch()Z
    .locals 0

    .line 1
    iget-object p0, p0, Lcom/google/android/keyboard/client/delight5/Decoder;->hasNativeDecoder:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 2
    .line 3
    invoke-virtual {p0}, Ljava/util/concurrent/atomic/AtomicBoolean;->get()Z

    .line 4
    .line 5
    .line 6
    move-result p0

    .line 7
    return p0
.end method

.method public loadEmojiShortcutMap(Lzgq;)Z
    .locals 5

    .line 1
    iget-object v0, p0, Lcom/google/android/keyboard/client/delight5/Decoder;->hasNativeDecoder:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 2
    .line 3
    invoke-virtual {v0}, Ljava/util/concurrent/atomic/AtomicBoolean;->get()Z

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    const/4 v1, 0x0

    .line 8
    if-eqz v0, :cond_1

    .line 9
    .line 10
    iget-object v0, p0, Lcom/google/android/keyboard/client/delight5/Decoder;->protoUtils:Lrcp;

    .line 11
    .line 12
    invoke-virtual {v0, p1}, Lrcp;->b(Laayi;)[B

    .line 13
    .line 14
    .line 15
    move-result-object p1

    .line 16
    if-nez p1, :cond_0

    .line 17
    .line 18
    sget-object p1, Lcom/google/android/keyboard/client/delight5/Decoder;->logger:Lxin;

    .line 19
    .line 20
    invoke-virtual {p1}, Lxgw;->d()Lxhu;

    .line 21
    .line 22
    .line 23
    move-result-object p1

    .line 24
    check-cast p1, Lxij;

    .line 25
    .line 26
    const/16 v0, 0x300

    .line 27
    .line 28
    const-string v2, "Decoder.java"

    .line 29
    .line 30
    const-string v3, "com/google/android/keyboard/client/delight5/Decoder"

    .line 31
    .line 32
    const-string v4, "loadEmojiShortcutMap"

    .line 33
    .line 34
    invoke-interface {p1, v3, v4, v0, v2}, Lxij;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 35
    .line 36
    .line 37
    move-result-object p1

    .line 38
    check-cast p1, Lxij;

    .line 39
    .line 40
    const-string v0, "loadEmojiShortcutMap() : Failed to serialize proto"

    .line 41
    .line 42
    invoke-interface {p1, v0}, Lxij;->t(Ljava/lang/String;)V

    .line 43
    .line 44
    .line 45
    iget-object p0, p0, Lcom/google/android/keyboard/client/delight5/Decoder;->metrics:Lqhw;

    .line 46
    .line 47
    sget-object p1, Lgbi;->P:Lgbi;

    .line 48
    .line 49
    const/4 v0, 0x1

    .line 50
    new-array v0, v0, [Ljava/lang/Object;

    .line 51
    .line 52
    sget-object v2, Lzei;->f:Lzei;

    .line 53
    .line 54
    aput-object v2, v0, v1

    .line 55
    .line 56
    invoke-interface {p0, p1, v0}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 57
    .line 58
    .line 59
    goto :goto_0

    .line 60
    :cond_0
    invoke-static {p1}, Lcom/google/android/keyboard/client/delight5/Decoder;->loadEmojiShortcutMapNative([B)Z

    .line 61
    .line 62
    .line 63
    move-result v1

    .line 64
    :cond_1
    :goto_0
    return v1
.end method

.method public loadLanguageModel(Lzio;)Z
    .locals 8

    .line 1
    iget-object v0, p1, Lzio;->c:Lzin;

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    sget-object v0, Lzin;->a:Lzin;

    .line 6
    .line 7
    :cond_0
    iget-object v1, p0, Lcom/google/android/keyboard/client/delight5/Decoder;->hasNativeDecoder:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 8
    .line 9
    invoke-virtual {v1}, Ljava/util/concurrent/atomic/AtomicBoolean;->get()Z

    .line 10
    .line 11
    .line 12
    move-result v1

    .line 13
    const/4 v2, 0x1

    .line 14
    const/4 v3, 0x0

    .line 15
    if-nez v1, :cond_2

    .line 16
    .line 17
    iget-object p0, p0, Lcom/google/android/keyboard/client/delight5/Decoder;->metrics:Lqhw;

    .line 18
    .line 19
    sget-object p1, Lgbi;->h:Lgbi;

    .line 20
    .line 21
    iget v0, v0, Lzin;->e:I

    .line 22
    .line 23
    invoke-static {v0}, Lzim;->b(I)Lzim;

    .line 24
    .line 25
    .line 26
    move-result-object v0

    .line 27
    if-nez v0, :cond_1

    .line 28
    .line 29
    sget-object v0, Lzim;->a:Lzim;

    .line 30
    .line 31
    :cond_1
    iget v0, v0, Lzim;->x:I

    .line 32
    .line 33
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 34
    .line 35
    .line 36
    move-result-object v0

    .line 37
    new-array v1, v2, [Ljava/lang/Object;

    .line 38
    .line 39
    aput-object v0, v1, v3

    .line 40
    .line 41
    invoke-interface {p0, p1, v1}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 42
    .line 43
    .line 44
    goto :goto_1

    .line 45
    :cond_2
    iget-object v1, p0, Lcom/google/android/keyboard/client/delight5/Decoder;->protoUtils:Lrcp;

    .line 46
    .line 47
    invoke-virtual {v1, p1}, Lrcp;->b(Laayi;)[B

    .line 48
    .line 49
    .line 50
    move-result-object p1

    .line 51
    const-string v1, "loadLanguageModel"

    .line 52
    .line 53
    const-string v4, "com/google/android/keyboard/client/delight5/Decoder"

    .line 54
    .line 55
    const-string v5, "Decoder.java"

    .line 56
    .line 57
    if-nez p1, :cond_3

    .line 58
    .line 59
    sget-object p1, Lcom/google/android/keyboard/client/delight5/Decoder;->logger:Lxin;

    .line 60
    .line 61
    invoke-virtual {p1}, Lxgw;->d()Lxhu;

    .line 62
    .line 63
    .line 64
    move-result-object p1

    .line 65
    check-cast p1, Lxij;

    .line 66
    .line 67
    const/16 v0, 0x333

    .line 68
    .line 69
    invoke-interface {p1, v4, v1, v0, v5}, Lxij;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 70
    .line 71
    .line 72
    move-result-object p1

    .line 73
    check-cast p1, Lxij;

    .line 74
    .line 75
    const-string v0, "loadLanguageModel() : Failed to serialize proto"

    .line 76
    .line 77
    invoke-interface {p1, v0}, Lxij;->t(Ljava/lang/String;)V

    .line 78
    .line 79
    .line 80
    iget-object p0, p0, Lcom/google/android/keyboard/client/delight5/Decoder;->metrics:Lqhw;

    .line 81
    .line 82
    sget-object p1, Lgbi;->P:Lgbi;

    .line 83
    .line 84
    new-array v0, v2, [Ljava/lang/Object;

    .line 85
    .line 86
    sget-object v1, Lzei;->g:Lzei;

    .line 87
    .line 88
    aput-object v1, v0, v3

    .line 89
    .line 90
    invoke-interface {p0, p1, v0}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 91
    .line 92
    .line 93
    goto :goto_1

    .line 94
    :cond_3
    iget-object p0, p0, Lcom/google/android/keyboard/client/delight5/Decoder;->metrics:Lqhw;

    .line 95
    .line 96
    invoke-static {p1}, Lcom/google/android/keyboard/client/delight5/Decoder;->loadLanguageModelNative([B)Z

    .line 97
    .line 98
    .line 99
    move-result p1

    .line 100
    if-eqz p1, :cond_4

    .line 101
    .line 102
    sget-object v6, Lgbi;->g:Lgbi;

    .line 103
    .line 104
    goto :goto_0

    .line 105
    :cond_4
    sget-object v6, Lgbi;->f:Lgbi;

    .line 106
    .line 107
    :goto_0
    iget v7, v0, Lzin;->e:I

    .line 108
    .line 109
    invoke-static {v7}, Lzim;->b(I)Lzim;

    .line 110
    .line 111
    .line 112
    move-result-object v7

    .line 113
    if-nez v7, :cond_5

    .line 114
    .line 115
    sget-object v7, Lzim;->a:Lzim;

    .line 116
    .line 117
    :cond_5
    iget v7, v7, Lzim;->x:I

    .line 118
    .line 119
    invoke-static {v7}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 120
    .line 121
    .line 122
    move-result-object v7

    .line 123
    new-array v2, v2, [Ljava/lang/Object;

    .line 124
    .line 125
    aput-object v7, v2, v3

    .line 126
    .line 127
    invoke-interface {p0, v6, v2}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 128
    .line 129
    .line 130
    if-nez p1, :cond_7

    .line 131
    .line 132
    sget-object p0, Lcom/google/android/keyboard/client/delight5/Decoder;->logger:Lxin;

    .line 133
    .line 134
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 135
    .line 136
    .line 137
    move-result-object p0

    .line 138
    check-cast p0, Lxij;

    .line 139
    .line 140
    const/16 v2, 0x346

    .line 141
    .line 142
    invoke-interface {p0, v4, v1, v2, v5}, Lxij;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 143
    .line 144
    .line 145
    move-result-object p0

    .line 146
    check-cast p0, Lxij;

    .line 147
    .line 148
    iget v1, v0, Lzin;->e:I

    .line 149
    .line 150
    invoke-static {v1}, Lzim;->b(I)Lzim;

    .line 151
    .line 152
    .line 153
    move-result-object v1

    .line 154
    if-nez v1, :cond_6

    .line 155
    .line 156
    sget-object v1, Lzim;->a:Lzim;

    .line 157
    .line 158
    :cond_6
    iget-object v0, v0, Lzin;->i:Ljava/lang/String;

    .line 159
    .line 160
    const-string v2, "Failed to load dynamic LM %d.%s"

    .line 161
    .line 162
    iget v1, v1, Lzim;->x:I

    .line 163
    .line 164
    invoke-interface {p0, v2, v1, v0}, Lxij;->B(Ljava/lang/String;ILjava/lang/Object;)V

    .line 165
    .line 166
    .line 167
    :cond_7
    move v3, p1

    .line 168
    :goto_1
    return v3
.end method

.method public loadShortcutMap(Lzgr;)Z
    .locals 5

    .line 1
    iget-object v0, p0, Lcom/google/android/keyboard/client/delight5/Decoder;->hasNativeDecoder:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 2
    .line 3
    invoke-virtual {v0}, Ljava/util/concurrent/atomic/AtomicBoolean;->get()Z

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    const/4 v1, 0x0

    .line 8
    if-eqz v0, :cond_1

    .line 9
    .line 10
    iget-object v0, p0, Lcom/google/android/keyboard/client/delight5/Decoder;->protoUtils:Lrcp;

    .line 11
    .line 12
    invoke-virtual {v0, p1}, Lrcp;->b(Laayi;)[B

    .line 13
    .line 14
    .line 15
    move-result-object p1

    .line 16
    if-nez p1, :cond_0

    .line 17
    .line 18
    sget-object p1, Lcom/google/android/keyboard/client/delight5/Decoder;->logger:Lxin;

    .line 19
    .line 20
    invoke-virtual {p1}, Lxgw;->d()Lxhu;

    .line 21
    .line 22
    .line 23
    move-result-object p1

    .line 24
    check-cast p1, Lxij;

    .line 25
    .line 26
    const/16 v0, 0x2e6

    .line 27
    .line 28
    const-string v2, "Decoder.java"

    .line 29
    .line 30
    const-string v3, "com/google/android/keyboard/client/delight5/Decoder"

    .line 31
    .line 32
    const-string v4, "loadShortcutMap"

    .line 33
    .line 34
    invoke-interface {p1, v3, v4, v0, v2}, Lxij;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 35
    .line 36
    .line 37
    move-result-object p1

    .line 38
    check-cast p1, Lxij;

    .line 39
    .line 40
    const-string v0, "loadShortcutMap() : Failed to serialize proto"

    .line 41
    .line 42
    invoke-interface {p1, v0}, Lxij;->t(Ljava/lang/String;)V

    .line 43
    .line 44
    .line 45
    iget-object p0, p0, Lcom/google/android/keyboard/client/delight5/Decoder;->metrics:Lqhw;

    .line 46
    .line 47
    sget-object p1, Lgbi;->P:Lgbi;

    .line 48
    .line 49
    const/4 v0, 0x1

    .line 50
    new-array v0, v0, [Ljava/lang/Object;

    .line 51
    .line 52
    sget-object v2, Lzei;->e:Lzei;

    .line 53
    .line 54
    aput-object v2, v0, v1

    .line 55
    .line 56
    invoke-interface {p0, p1, v0}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 57
    .line 58
    .line 59
    goto :goto_0

    .line 60
    :cond_0
    invoke-static {p1}, Lcom/google/android/keyboard/client/delight5/Decoder;->loadShortcutMapNative([B)Z

    .line 61
    .line 62
    .line 63
    move-result v1

    .line 64
    :cond_1
    :goto_0
    return v1
.end method

.method public onClosing()V
    .locals 0

    .line 1
    return-void
.end method

.method public onKeyPress(Lzfm;)Lzfn;
    .locals 4

    .line 1
    invoke-virtual {p0}, Lcom/google/android/keyboard/client/delight5/Decoder;->isReadyForTouch()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-nez v0, :cond_0

    .line 6
    .line 7
    sget-object p0, Lzfn;->a:Lzfn;

    .line 8
    .line 9
    goto :goto_0

    .line 10
    :cond_0
    iget-object v0, p0, Lcom/google/android/keyboard/client/delight5/Decoder;->protoUtils:Lrcp;

    .line 11
    .line 12
    invoke-virtual {v0, p1}, Lrcp;->b(Laayi;)[B

    .line 13
    .line 14
    .line 15
    move-result-object p1

    .line 16
    if-nez p1, :cond_1

    .line 17
    .line 18
    sget-object p1, Lcom/google/android/keyboard/client/delight5/Decoder;->logger:Lxin;

    .line 19
    .line 20
    invoke-virtual {p1}, Lxgw;->d()Lxhu;

    .line 21
    .line 22
    .line 23
    move-result-object p1

    .line 24
    check-cast p1, Lxij;

    .line 25
    .line 26
    const/16 v0, 0x45b

    .line 27
    .line 28
    const-string v1, "Decoder.java"

    .line 29
    .line 30
    const-string v2, "com/google/android/keyboard/client/delight5/Decoder"

    .line 31
    .line 32
    const-string v3, "onKeyPress"

    .line 33
    .line 34
    invoke-interface {p1, v2, v3, v0, v1}, Lxij;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 35
    .line 36
    .line 37
    move-result-object p1

    .line 38
    check-cast p1, Lxij;

    .line 39
    .line 40
    const-string v0, "onKeyPress() : Failed to serialize proto"

    .line 41
    .line 42
    invoke-interface {p1, v0}, Lxij;->t(Ljava/lang/String;)V

    .line 43
    .line 44
    .line 45
    iget-object p0, p0, Lcom/google/android/keyboard/client/delight5/Decoder;->metrics:Lqhw;

    .line 46
    .line 47
    sget-object p1, Lgbi;->P:Lgbi;

    .line 48
    .line 49
    const/4 v0, 0x1

    .line 50
    new-array v0, v0, [Ljava/lang/Object;

    .line 51
    .line 52
    sget-object v1, Lzei;->j:Lzei;

    .line 53
    .line 54
    const/4 v2, 0x0

    .line 55
    aput-object v1, v0, v2

    .line 56
    .line 57
    invoke-interface {p0, p1, v0}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 58
    .line 59
    .line 60
    sget-object p0, Lzfn;->a:Lzfn;

    .line 61
    .line 62
    goto :goto_0

    .line 63
    :cond_1
    iget-object p0, p0, Lcom/google/android/keyboard/client/delight5/Decoder;->protoUtils:Lrcp;

    .line 64
    .line 65
    invoke-static {p1}, Lcom/google/android/keyboard/client/delight5/Decoder;->onKeyPressNative([B)[B

    .line 66
    .line 67
    .line 68
    move-result-object p1

    .line 69
    sget-object v0, Lzfn;->a:Lzfn;

    .line 70
    .line 71
    const-class v0, Lzfn;

    .line 72
    .line 73
    invoke-static {v0}, Laaxe;->H(Ljava/lang/Class;)Laayo;

    .line 74
    .line 75
    .line 76
    move-result-object v0

    .line 77
    invoke-virtual {p0, v0, p1}, Lrcp;->a(Laayo;[B)Laayi;

    .line 78
    .line 79
    .line 80
    move-result-object p0

    .line 81
    check-cast p0, Lzfn;

    .line 82
    .line 83
    if-nez p0, :cond_2

    .line 84
    .line 85
    sget-object p0, Lzfn;->a:Lzfn;

    .line 86
    .line 87
    :cond_2
    :goto_0
    return-object p0
.end method

.method public onScrubDelete(Lzgm;)Lzgn;
    .locals 5

    .line 1
    sget-object v0, Lzgn;->a:Lzgn;

    .line 2
    .line 3
    invoke-virtual {p0}, Lcom/google/android/keyboard/client/delight5/Decoder;->isReadyForTouch()Z

    .line 4
    .line 5
    .line 6
    move-result v1

    .line 7
    if-eqz v1, :cond_1

    .line 8
    .line 9
    const/16 v1, 0xe

    .line 10
    .line 11
    :try_start_0
    iget-object v2, p0, Lcom/google/android/keyboard/client/delight5/Decoder;->protoUtils:Lrcp;

    .line 12
    .line 13
    invoke-virtual {v2, p1}, Lrcp;->b(Laayi;)[B

    .line 14
    .line 15
    .line 16
    move-result-object p1
    :try_end_0
    .catch Ljava/lang/IllegalArgumentException; {:try_start_0 .. :try_end_0} :catch_1

    .line 17
    if-nez p1, :cond_0

    .line 18
    .line 19
    sget-object p1, Lcom/google/android/keyboard/client/delight5/Decoder;->logger:Lxin;

    .line 20
    .line 21
    invoke-virtual {p1}, Lxgw;->d()Lxhu;

    .line 22
    .line 23
    .line 24
    move-result-object p1

    .line 25
    check-cast p1, Lxij;

    .line 26
    .line 27
    const/16 v1, 0x49c

    .line 28
    .line 29
    const-string v2, "Decoder.java"

    .line 30
    .line 31
    const-string v3, "com/google/android/keyboard/client/delight5/Decoder"

    .line 32
    .line 33
    const-string v4, "onScrubDelete"

    .line 34
    .line 35
    invoke-interface {p1, v3, v4, v1, v2}, Lxij;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 36
    .line 37
    .line 38
    move-result-object p1

    .line 39
    check-cast p1, Lxij;

    .line 40
    .line 41
    const-string v1, "onScrubDelete() : Failed to serialize proto"

    .line 42
    .line 43
    invoke-interface {p1, v1}, Lxij;->t(Ljava/lang/String;)V

    .line 44
    .line 45
    .line 46
    iget-object p0, p0, Lcom/google/android/keyboard/client/delight5/Decoder;->metrics:Lqhw;

    .line 47
    .line 48
    sget-object p1, Lgbi;->P:Lgbi;

    .line 49
    .line 50
    const/4 v1, 0x1

    .line 51
    new-array v1, v1, [Ljava/lang/Object;

    .line 52
    .line 53
    sget-object v2, Lzei;->t:Lzei;

    .line 54
    .line 55
    const/4 v3, 0x0

    .line 56
    aput-object v2, v1, v3

    .line 57
    .line 58
    invoke-interface {p0, p1, v1}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 59
    .line 60
    .line 61
    goto :goto_0

    .line 62
    :cond_0
    invoke-static {p1}, Lcom/google/android/keyboard/client/delight5/Decoder;->onScrubDeleteNative([B)[B

    .line 63
    .line 64
    .line 65
    move-result-object p1

    .line 66
    :try_start_1
    iget-object p0, p0, Lcom/google/android/keyboard/client/delight5/Decoder;->protoUtils:Lrcp;

    .line 67
    .line 68
    const-class v2, Lzgn;

    .line 69
    .line 70
    invoke-static {v2}, Laaxe;->H(Ljava/lang/Class;)Laayo;

    .line 71
    .line 72
    .line 73
    move-result-object v2

    .line 74
    invoke-virtual {p0, v2, p1}, Lrcp;->a(Laayo;[B)Laayi;

    .line 75
    .line 76
    .line 77
    move-result-object p0

    .line 78
    check-cast p0, Lzgn;
    :try_end_1
    .catch Ljava/lang/IllegalArgumentException; {:try_start_1 .. :try_end_1} :catch_0

    .line 79
    .line 80
    if-eqz p0, :cond_1

    .line 81
    .line 82
    move-object v0, p0

    .line 83
    goto :goto_0

    .line 84
    :catch_0
    sget-object p0, Lzgn;->a:Lzgn;

    .line 85
    .line 86
    invoke-virtual {p0}, Laaxe;->n()Laawz;

    .line 87
    .line 88
    .line 89
    move-result-object p0

    .line 90
    invoke-virtual {p0}, Laawz;->O()V

    .line 91
    .line 92
    .line 93
    iget-object p1, p0, Laawz;->b:Laaxe;

    .line 94
    .line 95
    check-cast p1, Lzgn;

    .line 96
    .line 97
    iget v0, p1, Lzgn;->b:I

    .line 98
    .line 99
    or-int/lit8 v0, v0, 0x4

    .line 100
    .line 101
    iput v0, p1, Lzgn;->b:I

    .line 102
    .line 103
    iput v1, p1, Lzgn;->e:I

    .line 104
    .line 105
    invoke-virtual {p0}, Laawz;->J()Laaxe;

    .line 106
    .line 107
    .line 108
    move-result-object p0

    .line 109
    move-object v0, p0

    .line 110
    check-cast v0, Lzgn;

    .line 111
    .line 112
    goto :goto_0

    .line 113
    :catch_1
    sget-object p0, Lzgn;->a:Lzgn;

    .line 114
    .line 115
    invoke-virtual {p0}, Laaxe;->n()Laawz;

    .line 116
    .line 117
    .line 118
    move-result-object p0

    .line 119
    invoke-virtual {p0}, Laawz;->O()V

    .line 120
    .line 121
    .line 122
    iget-object p1, p0, Laawz;->b:Laaxe;

    .line 123
    .line 124
    check-cast p1, Lzgn;

    .line 125
    .line 126
    iget v0, p1, Lzgn;->b:I

    .line 127
    .line 128
    or-int/lit8 v0, v0, 0x4

    .line 129
    .line 130
    iput v0, p1, Lzgn;->b:I

    .line 131
    .line 132
    iput v1, p1, Lzgn;->e:I

    .line 133
    .line 134
    invoke-virtual {p0}, Laawz;->J()Laaxe;

    .line 135
    .line 136
    .line 137
    move-result-object p0

    .line 138
    move-object v0, p0

    .line 139
    check-cast v0, Lzgn;

    .line 140
    .line 141
    :cond_1
    :goto_0
    return-object v0
.end method

.method public onSuggestionPress(Lzgv;)Lzgw;
    .locals 4

    .line 1
    invoke-virtual {p0}, Lcom/google/android/keyboard/client/delight5/Decoder;->isReadyForTouch()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-nez v0, :cond_0

    .line 6
    .line 7
    sget-object p0, Lzgw;->a:Lzgw;

    .line 8
    .line 9
    goto :goto_0

    .line 10
    :cond_0
    iget-object v0, p0, Lcom/google/android/keyboard/client/delight5/Decoder;->protoUtils:Lrcp;

    .line 11
    .line 12
    invoke-virtual {v0, p1}, Lrcp;->b(Laayi;)[B

    .line 13
    .line 14
    .line 15
    move-result-object p1

    .line 16
    if-nez p1, :cond_1

    .line 17
    .line 18
    sget-object p1, Lcom/google/android/keyboard/client/delight5/Decoder;->logger:Lxin;

    .line 19
    .line 20
    invoke-virtual {p1}, Lxgw;->d()Lxhu;

    .line 21
    .line 22
    .line 23
    move-result-object p1

    .line 24
    check-cast p1, Lxij;

    .line 25
    .line 26
    const/16 v0, 0x4c6

    .line 27
    .line 28
    const-string v1, "Decoder.java"

    .line 29
    .line 30
    const-string v2, "com/google/android/keyboard/client/delight5/Decoder"

    .line 31
    .line 32
    const-string v3, "onSuggestionPress"

    .line 33
    .line 34
    invoke-interface {p1, v2, v3, v0, v1}, Lxij;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 35
    .line 36
    .line 37
    move-result-object p1

    .line 38
    check-cast p1, Lxij;

    .line 39
    .line 40
    const-string v0, "onSuggestionPress() : Failed to serialize proto"

    .line 41
    .line 42
    invoke-interface {p1, v0}, Lxij;->t(Ljava/lang/String;)V

    .line 43
    .line 44
    .line 45
    iget-object p0, p0, Lcom/google/android/keyboard/client/delight5/Decoder;->metrics:Lqhw;

    .line 46
    .line 47
    sget-object p1, Lgbi;->P:Lgbi;

    .line 48
    .line 49
    const/4 v0, 0x1

    .line 50
    new-array v0, v0, [Ljava/lang/Object;

    .line 51
    .line 52
    sget-object v1, Lzei;->n:Lzei;

    .line 53
    .line 54
    const/4 v2, 0x0

    .line 55
    aput-object v1, v0, v2

    .line 56
    .line 57
    invoke-interface {p0, p1, v0}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 58
    .line 59
    .line 60
    sget-object p0, Lzgw;->a:Lzgw;

    .line 61
    .line 62
    goto :goto_0

    .line 63
    :cond_1
    iget-object p0, p0, Lcom/google/android/keyboard/client/delight5/Decoder;->protoUtils:Lrcp;

    .line 64
    .line 65
    invoke-static {p1}, Lcom/google/android/keyboard/client/delight5/Decoder;->onSuggestionPressNative([B)[B

    .line 66
    .line 67
    .line 68
    move-result-object p1

    .line 69
    sget-object v0, Lzgw;->a:Lzgw;

    .line 70
    .line 71
    const-class v0, Lzgw;

    .line 72
    .line 73
    invoke-static {v0}, Laaxe;->H(Ljava/lang/Class;)Laayo;

    .line 74
    .line 75
    .line 76
    move-result-object v0

    .line 77
    invoke-virtual {p0, v0, p1}, Lrcp;->a(Laayo;[B)Laayi;

    .line 78
    .line 79
    .line 80
    move-result-object p0

    .line 81
    check-cast p0, Lzgw;

    .line 82
    .line 83
    if-nez p0, :cond_2

    .line 84
    .line 85
    sget-object p0, Lzgw;->a:Lzgw;

    .line 86
    .line 87
    :cond_2
    :goto_0
    return-object p0
.end method

.method public onVoiceTranscription(Lzhe;)Lzhf;
    .locals 4

    .line 1
    invoke-virtual {p0}, Lcom/google/android/keyboard/client/delight5/Decoder;->isReadyForTouch()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-nez v0, :cond_0

    .line 6
    .line 7
    sget-object p0, Lzhf;->a:Lzhf;

    .line 8
    .line 9
    goto :goto_0

    .line 10
    :cond_0
    iget-object v0, p0, Lcom/google/android/keyboard/client/delight5/Decoder;->protoUtils:Lrcp;

    .line 11
    .line 12
    invoke-virtual {v0, p1}, Lrcp;->b(Laayi;)[B

    .line 13
    .line 14
    .line 15
    move-result-object p1

    .line 16
    if-nez p1, :cond_1

    .line 17
    .line 18
    sget-object p1, Lcom/google/android/keyboard/client/delight5/Decoder;->logger:Lxin;

    .line 19
    .line 20
    invoke-virtual {p1}, Lxgw;->d()Lxhu;

    .line 21
    .line 22
    .line 23
    move-result-object p1

    .line 24
    check-cast p1, Lxij;

    .line 25
    .line 26
    const/16 v0, 0x4e4

    .line 27
    .line 28
    const-string v1, "Decoder.java"

    .line 29
    .line 30
    const-string v2, "com/google/android/keyboard/client/delight5/Decoder"

    .line 31
    .line 32
    const-string v3, "onVoiceTranscription"

    .line 33
    .line 34
    invoke-interface {p1, v2, v3, v0, v1}, Lxij;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 35
    .line 36
    .line 37
    move-result-object p1

    .line 38
    check-cast p1, Lxij;

    .line 39
    .line 40
    const-string v0, "onVoiceTranscription() : Failed to serialize proto"

    .line 41
    .line 42
    invoke-interface {p1, v0}, Lxij;->t(Ljava/lang/String;)V

    .line 43
    .line 44
    .line 45
    iget-object p0, p0, Lcom/google/android/keyboard/client/delight5/Decoder;->metrics:Lqhw;

    .line 46
    .line 47
    sget-object p1, Lgbi;->P:Lgbi;

    .line 48
    .line 49
    const/4 v0, 0x1

    .line 50
    new-array v0, v0, [Ljava/lang/Object;

    .line 51
    .line 52
    sget-object v1, Lzei;->w:Lzei;

    .line 53
    .line 54
    const/4 v2, 0x0

    .line 55
    aput-object v1, v0, v2

    .line 56
    .line 57
    invoke-interface {p0, p1, v0}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 58
    .line 59
    .line 60
    sget-object p0, Lzhf;->a:Lzhf;

    .line 61
    .line 62
    goto :goto_0

    .line 63
    :cond_1
    iget-object p0, p0, Lcom/google/android/keyboard/client/delight5/Decoder;->protoUtils:Lrcp;

    .line 64
    .line 65
    invoke-static {p1}, Lcom/google/android/keyboard/client/delight5/Decoder;->onVoiceTranscriptionNative([B)[B

    .line 66
    .line 67
    .line 68
    move-result-object p1

    .line 69
    sget-object v0, Lzhf;->a:Lzhf;

    .line 70
    .line 71
    const-class v0, Lzhf;

    .line 72
    .line 73
    invoke-static {v0}, Laaxe;->H(Ljava/lang/Class;)Laayo;

    .line 74
    .line 75
    .line 76
    move-result-object v0

    .line 77
    invoke-virtual {p0, v0, p1}, Lrcp;->a(Laayo;[B)Laayi;

    .line 78
    .line 79
    .line 80
    move-result-object p0

    .line 81
    check-cast p0, Lzhf;

    .line 82
    .line 83
    if-nez p0, :cond_2

    .line 84
    .line 85
    sget-object p0, Lzhf;->a:Lzhf;

    .line 86
    .line 87
    :cond_2
    :goto_0
    return-object p0
.end method

.method public overrideDecodedCandidates(Lzfy;)Lzfz;
    .locals 4

    .line 1
    invoke-virtual {p0}, Lcom/google/android/keyboard/client/delight5/Decoder;->isReadyForLiteral()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-nez v0, :cond_0

    .line 6
    .line 7
    sget-object p0, Lzfz;->a:Lzfz;

    .line 8
    .line 9
    goto :goto_0

    .line 10
    :cond_0
    iget-object v0, p0, Lcom/google/android/keyboard/client/delight5/Decoder;->protoUtils:Lrcp;

    .line 11
    .line 12
    invoke-virtual {v0, p1}, Lrcp;->b(Laayi;)[B

    .line 13
    .line 14
    .line 15
    move-result-object p1

    .line 16
    if-nez p1, :cond_1

    .line 17
    .line 18
    sget-object p1, Lcom/google/android/keyboard/client/delight5/Decoder;->logger:Lxin;

    .line 19
    .line 20
    invoke-virtual {p1}, Lxgw;->d()Lxhu;

    .line 21
    .line 22
    .line 23
    move-result-object p1

    .line 24
    check-cast p1, Lxij;

    .line 25
    .line 26
    const/16 v0, 0x5af

    .line 27
    .line 28
    const-string v1, "Decoder.java"

    .line 29
    .line 30
    const-string v2, "com/google/android/keyboard/client/delight5/Decoder"

    .line 31
    .line 32
    const-string v3, "overrideDecodedCandidates"

    .line 33
    .line 34
    invoke-interface {p1, v2, v3, v0, v1}, Lxij;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 35
    .line 36
    .line 37
    move-result-object p1

    .line 38
    check-cast p1, Lxij;

    .line 39
    .line 40
    const-string v0, "overrideDecodedCandidates() : Failed to serialize proto"

    .line 41
    .line 42
    invoke-interface {p1, v0}, Lxij;->t(Ljava/lang/String;)V

    .line 43
    .line 44
    .line 45
    iget-object p0, p0, Lcom/google/android/keyboard/client/delight5/Decoder;->metrics:Lqhw;

    .line 46
    .line 47
    sget-object p1, Lgbi;->P:Lgbi;

    .line 48
    .line 49
    const/4 v0, 0x1

    .line 50
    new-array v0, v0, [Ljava/lang/Object;

    .line 51
    .line 52
    sget-object v1, Lzei;->y:Lzei;

    .line 53
    .line 54
    const/4 v2, 0x0

    .line 55
    aput-object v1, v0, v2

    .line 56
    .line 57
    invoke-interface {p0, p1, v0}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 58
    .line 59
    .line 60
    sget-object p0, Lzfz;->a:Lzfz;

    .line 61
    .line 62
    goto :goto_0

    .line 63
    :cond_1
    iget-object p0, p0, Lcom/google/android/keyboard/client/delight5/Decoder;->protoUtils:Lrcp;

    .line 64
    .line 65
    invoke-static {p1}, Lcom/google/android/keyboard/client/delight5/Decoder;->overrideDecodedCandidatesNative([B)[B

    .line 66
    .line 67
    .line 68
    move-result-object p1

    .line 69
    sget-object v0, Lzfz;->a:Lzfz;

    .line 70
    .line 71
    const-class v0, Lzfz;

    .line 72
    .line 73
    invoke-static {v0}, Laaxe;->H(Ljava/lang/Class;)Laayo;

    .line 74
    .line 75
    .line 76
    move-result-object v0

    .line 77
    invoke-virtual {p0, v0, p1}, Lrcp;->a(Laayo;[B)Laayi;

    .line 78
    .line 79
    .line 80
    move-result-object p0

    .line 81
    check-cast p0, Lzfz;

    .line 82
    .line 83
    if-nez p0, :cond_2

    .line 84
    .line 85
    sget-object p0, Lzfz;->a:Lzfz;

    .line 86
    .line 87
    :cond_2
    :goto_0
    return-object p0
.end method

.method public parseInputContext(Lzga;)Lzgb;
    .locals 5

    .line 1
    sget-object v0, Lzgb;->a:Lzgb;

    .line 2
    .line 3
    iget-object v1, p0, Lcom/google/android/keyboard/client/delight5/Decoder;->hasNativeDecoder:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 4
    .line 5
    invoke-virtual {v1}, Ljava/util/concurrent/atomic/AtomicBoolean;->get()Z

    .line 6
    .line 7
    .line 8
    move-result v1

    .line 9
    if-eqz v1, :cond_1

    .line 10
    .line 11
    iget-object v1, p0, Lcom/google/android/keyboard/client/delight5/Decoder;->protoUtils:Lrcp;

    .line 12
    .line 13
    invoke-virtual {v1, p1}, Lrcp;->b(Laayi;)[B

    .line 14
    .line 15
    .line 16
    move-result-object p1

    .line 17
    if-nez p1, :cond_0

    .line 18
    .line 19
    sget-object p1, Lcom/google/android/keyboard/client/delight5/Decoder;->logger:Lxin;

    .line 20
    .line 21
    invoke-virtual {p1}, Lxgw;->d()Lxhu;

    .line 22
    .line 23
    .line 24
    move-result-object p1

    .line 25
    check-cast p1, Lxij;

    .line 26
    .line 27
    const/16 v1, 0x501

    .line 28
    .line 29
    const-string v2, "Decoder.java"

    .line 30
    .line 31
    const-string v3, "com/google/android/keyboard/client/delight5/Decoder"

    .line 32
    .line 33
    const-string v4, "parseInputContext"

    .line 34
    .line 35
    invoke-interface {p1, v3, v4, v1, v2}, Lxij;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 36
    .line 37
    .line 38
    move-result-object p1

    .line 39
    check-cast p1, Lxij;

    .line 40
    .line 41
    const-string v1, "parseInputContext() : Failed to serialize proto"

    .line 42
    .line 43
    invoke-interface {p1, v1}, Lxij;->t(Ljava/lang/String;)V

    .line 44
    .line 45
    .line 46
    iget-object p0, p0, Lcom/google/android/keyboard/client/delight5/Decoder;->metrics:Lqhw;

    .line 47
    .line 48
    sget-object p1, Lgbi;->P:Lgbi;

    .line 49
    .line 50
    const/4 v1, 0x1

    .line 51
    new-array v1, v1, [Ljava/lang/Object;

    .line 52
    .line 53
    sget-object v2, Lzei;->s:Lzei;

    .line 54
    .line 55
    const/4 v3, 0x0

    .line 56
    aput-object v2, v1, v3

    .line 57
    .line 58
    invoke-interface {p0, p1, v1}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 59
    .line 60
    .line 61
    goto :goto_0

    .line 62
    :cond_0
    iget-object p0, p0, Lcom/google/android/keyboard/client/delight5/Decoder;->protoUtils:Lrcp;

    .line 63
    .line 64
    invoke-static {p1}, Lcom/google/android/keyboard/client/delight5/Decoder;->parseInputContextNative([B)[B

    .line 65
    .line 66
    .line 67
    move-result-object p1

    .line 68
    const-class v1, Lzgb;

    .line 69
    .line 70
    invoke-static {v1}, Laaxe;->H(Ljava/lang/Class;)Laayo;

    .line 71
    .line 72
    .line 73
    move-result-object v1

    .line 74
    invoke-virtual {p0, v1, p1}, Lrcp;->a(Laayo;[B)Laayi;

    .line 75
    .line 76
    .line 77
    move-result-object p0

    .line 78
    check-cast p0, Lzgb;

    .line 79
    .line 80
    if-eqz p0, :cond_1

    .line 81
    .line 82
    move-object v0, p0

    .line 83
    :cond_1
    :goto_0
    return-object v0
.end method

.method public performKeyCorrection(Lzfj;)Lzfk;
    .locals 5

    .line 1
    sget-object v0, Lzfk;->a:Lzfk;

    .line 2
    .line 3
    invoke-virtual {p0}, Lcom/google/android/keyboard/client/delight5/Decoder;->isReadyForTouch()Z

    .line 4
    .line 5
    .line 6
    move-result v1

    .line 7
    if-eqz v1, :cond_1

    .line 8
    .line 9
    iget-object v1, p0, Lcom/google/android/keyboard/client/delight5/Decoder;->protoUtils:Lrcp;

    .line 10
    .line 11
    invoke-virtual {v1, p1}, Lrcp;->b(Laayi;)[B

    .line 12
    .line 13
    .line 14
    move-result-object v1

    .line 15
    if-nez v1, :cond_0

    .line 16
    .line 17
    sget-object p1, Lcom/google/android/keyboard/client/delight5/Decoder;->logger:Lxin;

    .line 18
    .line 19
    invoke-virtual {p1}, Lxgw;->d()Lxhu;

    .line 20
    .line 21
    .line 22
    move-result-object p1

    .line 23
    check-cast p1, Lxij;

    .line 24
    .line 25
    const/16 v1, 0x602

    .line 26
    .line 27
    const-string v2, "Decoder.java"

    .line 28
    .line 29
    const-string v3, "com/google/android/keyboard/client/delight5/Decoder"

    .line 30
    .line 31
    const-string v4, "performKeyCorrection"

    .line 32
    .line 33
    invoke-interface {p1, v3, v4, v1, v2}, Lxij;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 34
    .line 35
    .line 36
    move-result-object p1

    .line 37
    check-cast p1, Lxij;

    .line 38
    .line 39
    const-string v1, "performKeyCorrection(): Failed to serialize proto."

    .line 40
    .line 41
    invoke-interface {p1, v1}, Lxij;->t(Ljava/lang/String;)V

    .line 42
    .line 43
    .line 44
    iget-object p0, p0, Lcom/google/android/keyboard/client/delight5/Decoder;->metrics:Lqhw;

    .line 45
    .line 46
    sget-object p1, Lgbi;->P:Lgbi;

    .line 47
    .line 48
    const/4 v1, 0x1

    .line 49
    new-array v1, v1, [Ljava/lang/Object;

    .line 50
    .line 51
    sget-object v2, Lzei;->D:Lzei;

    .line 52
    .line 53
    const/4 v3, 0x0

    .line 54
    aput-object v2, v1, v3

    .line 55
    .line 56
    invoke-interface {p0, p1, v1}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 57
    .line 58
    .line 59
    goto :goto_0

    .line 60
    :cond_0
    iget v2, p1, Lzfj;->c:F

    .line 61
    .line 62
    iget p1, p1, Lzfj;->d:F

    .line 63
    .line 64
    iget-object p1, p0, Lcom/google/android/keyboard/client/delight5/Decoder;->nativeHandle:Ljava/util/concurrent/atomic/AtomicLong;

    .line 65
    .line 66
    invoke-virtual {p1}, Ljava/util/concurrent/atomic/AtomicLong;->get()J

    .line 67
    .line 68
    .line 69
    iget-object p0, p0, Lcom/google/android/keyboard/client/delight5/Decoder;->protoUtils:Lrcp;

    .line 70
    .line 71
    invoke-static {v1}, Lcom/google/android/keyboard/client/delight5/Decoder;->performKeyCorrectionNative([B)[B

    .line 72
    .line 73
    .line 74
    move-result-object p1

    .line 75
    const-class v1, Lzfk;

    .line 76
    .line 77
    invoke-static {v1}, Laaxe;->H(Ljava/lang/Class;)Laayo;

    .line 78
    .line 79
    .line 80
    move-result-object v1

    .line 81
    invoke-virtual {p0, v1, p1}, Lrcp;->a(Laayo;[B)Laayi;

    .line 82
    .line 83
    .line 84
    move-result-object p0

    .line 85
    check-cast p0, Lzfk;

    .line 86
    .line 87
    if-eqz p0, :cond_1

    .line 88
    .line 89
    move-object v0, p0

    .line 90
    :cond_1
    :goto_0
    return-object v0
.end method

.method public populateSpellCheckerLog(Lzgc;)Lzgd;
    .locals 4

    .line 1
    sget-object v0, Lzgd;->a:Lzgd;

    .line 2
    .line 3
    iget-object v1, p0, Lcom/google/android/keyboard/client/delight5/Decoder;->protoUtils:Lrcp;

    .line 4
    .line 5
    invoke-virtual {v1, p1}, Lrcp;->b(Laayi;)[B

    .line 6
    .line 7
    .line 8
    move-result-object p1

    .line 9
    if-nez p1, :cond_0

    .line 10
    .line 11
    sget-object p0, Lcom/google/android/keyboard/client/delight5/Decoder;->logger:Lxin;

    .line 12
    .line 13
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 14
    .line 15
    .line 16
    move-result-object p0

    .line 17
    check-cast p0, Lxij;

    .line 18
    .line 19
    const/16 p1, 0x639

    .line 20
    .line 21
    const-string v1, "Decoder.java"

    .line 22
    .line 23
    const-string v2, "com/google/android/keyboard/client/delight5/Decoder"

    .line 24
    .line 25
    const-string v3, "populateSpellCheckerLog"

    .line 26
    .line 27
    invoke-interface {p0, v2, v3, p1, v1}, Lxij;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 28
    .line 29
    .line 30
    move-result-object p0

    .line 31
    check-cast p0, Lxij;

    .line 32
    .line 33
    const-string p1, "populateSpellCheckerLog(): Failed to serialize proto."

    .line 34
    .line 35
    invoke-interface {p0, p1}, Lxij;->t(Ljava/lang/String;)V

    .line 36
    .line 37
    .line 38
    goto :goto_0

    .line 39
    :cond_0
    iget-object p0, p0, Lcom/google/android/keyboard/client/delight5/Decoder;->protoUtils:Lrcp;

    .line 40
    .line 41
    invoke-static {p1}, Lcom/google/android/keyboard/client/delight5/Decoder;->populateSpellCheckerLogNative([B)[B

    .line 42
    .line 43
    .line 44
    move-result-object p1

    .line 45
    const-class v1, Lzgd;

    .line 46
    .line 47
    invoke-static {v1}, Laaxe;->H(Ljava/lang/Class;)Laayo;

    .line 48
    .line 49
    .line 50
    move-result-object v1

    .line 51
    invoke-virtual {p0, v1, p1}, Lrcp;->a(Laayo;[B)Laayi;

    .line 52
    .line 53
    .line 54
    move-result-object p0

    .line 55
    check-cast p0, Lzgd;

    .line 56
    .line 57
    if-eqz p0, :cond_1

    .line 58
    .line 59
    move-object v0, p0

    .line 60
    :cond_1
    :goto_0
    return-object v0
.end method

.method public preemptiveDecode(Lzfp;)V
    .locals 1

    .line 1
    invoke-virtual {p0}, Lcom/google/android/keyboard/client/delight5/Decoder;->isReadyForTouch()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    iget-object p0, p0, Lcom/google/android/keyboard/client/delight5/Decoder;->protoUtils:Lrcp;

    .line 8
    .line 9
    invoke-virtual {p0, p1}, Lrcp;->b(Laayi;)[B

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    if-eqz p0, :cond_0

    .line 14
    .line 15
    invoke-static {p0}, Lcom/google/android/keyboard/client/delight5/Decoder;->preemptiveDecodeNative([B)V

    .line 16
    .line 17
    .line 18
    :cond_0
    return-void
.end method

.method public purgeNativeMemory()V
    .locals 0

    .line 1
    iget-object p0, p0, Lcom/google/android/keyboard/client/delight5/Decoder;->hasNativeDecoder:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 2
    .line 3
    invoke-virtual {p0}, Ljava/util/concurrent/atomic/AtomicBoolean;->get()Z

    .line 4
    .line 5
    .line 6
    move-result p0

    .line 7
    if-eqz p0, :cond_0

    .line 8
    .line 9
    invoke-static {}, Lcom/google/android/keyboard/client/delight5/Decoder;->purgeNativeAllocatorNative()V

    .line 10
    .line 11
    .line 12
    :cond_0
    return-void
.end method

.method public recapitalizeSelection(Lzgf;)Lzgg;
    .locals 5

    .line 1
    sget-object v0, Lzgg;->a:Lzgg;

    .line 2
    .line 3
    invoke-virtual {p0}, Lcom/google/android/keyboard/client/delight5/Decoder;->isReadyForTouch()Z

    .line 4
    .line 5
    .line 6
    move-result v1

    .line 7
    if-eqz v1, :cond_1

    .line 8
    .line 9
    iget-object v1, p0, Lcom/google/android/keyboard/client/delight5/Decoder;->protoUtils:Lrcp;

    .line 10
    .line 11
    invoke-virtual {v1, p1}, Lrcp;->b(Laayi;)[B

    .line 12
    .line 13
    .line 14
    move-result-object p1

    .line 15
    if-nez p1, :cond_0

    .line 16
    .line 17
    sget-object p1, Lcom/google/android/keyboard/client/delight5/Decoder;->logger:Lxin;

    .line 18
    .line 19
    invoke-virtual {p1}, Lxgw;->d()Lxhu;

    .line 20
    .line 21
    .line 22
    move-result-object p1

    .line 23
    check-cast p1, Lxij;

    .line 24
    .line 25
    const/16 v1, 0x477

    .line 26
    .line 27
    const-string v2, "Decoder.java"

    .line 28
    .line 29
    const-string v3, "com/google/android/keyboard/client/delight5/Decoder"

    .line 30
    .line 31
    const-string v4, "recapitalizeSelection"

    .line 32
    .line 33
    invoke-interface {p1, v3, v4, v1, v2}, Lxij;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 34
    .line 35
    .line 36
    move-result-object p1

    .line 37
    check-cast p1, Lxij;

    .line 38
    .line 39
    const-string v1, "recapitalizeSelection() : Failed to serialize proto"

    .line 40
    .line 41
    invoke-interface {p1, v1}, Lxij;->t(Ljava/lang/String;)V

    .line 42
    .line 43
    .line 44
    iget-object p0, p0, Lcom/google/android/keyboard/client/delight5/Decoder;->metrics:Lqhw;

    .line 45
    .line 46
    sget-object p1, Lgbi;->P:Lgbi;

    .line 47
    .line 48
    const/4 v1, 0x1

    .line 49
    new-array v1, v1, [Ljava/lang/Object;

    .line 50
    .line 51
    sget-object v2, Lzei;->v:Lzei;

    .line 52
    .line 53
    const/4 v3, 0x0

    .line 54
    aput-object v2, v1, v3

    .line 55
    .line 56
    invoke-interface {p0, p1, v1}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 57
    .line 58
    .line 59
    goto :goto_0

    .line 60
    :cond_0
    iget-object p0, p0, Lcom/google/android/keyboard/client/delight5/Decoder;->protoUtils:Lrcp;

    .line 61
    .line 62
    invoke-static {p1}, Lcom/google/android/keyboard/client/delight5/Decoder;->recapitalizeSelectionNative([B)[B

    .line 63
    .line 64
    .line 65
    move-result-object p1

    .line 66
    const-class v1, Lzgg;

    .line 67
    .line 68
    invoke-static {v1}, Laaxe;->H(Ljava/lang/Class;)Laayo;

    .line 69
    .line 70
    .line 71
    move-result-object v1

    .line 72
    invoke-virtual {p0, v1, p1}, Lrcp;->a(Laayo;[B)Laayi;

    .line 73
    .line 74
    .line 75
    move-result-object p0

    .line 76
    check-cast p0, Lzgg;

    .line 77
    .line 78
    if-eqz p0, :cond_1

    .line 79
    .line 80
    move-object v0, p0

    .line 81
    :cond_1
    :goto_0
    return-object v0
.end method

.method public release()V
    .locals 0

    .line 1
    invoke-virtual {p0}, Lcom/google/android/keyboard/client/delight5/Decoder;->close()V

    .line 2
    .line 3
    .line 4
    return-void
.end method

.method public removeEngine(Lzat;)V
    .locals 0

    .line 1
    invoke-virtual {p1}, Laavp;->j()[B

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    invoke-static {p0}, Lcom/google/android/keyboard/client/delight5/Decoder;->removeEngineNative([B)V

    .line 6
    .line 7
    .line 8
    return-void
.end method

.method public replaceText(Lzgj;)Lzgk;
    .locals 5

    .line 1
    sget-object v0, Lzgk;->a:Lzgk;

    .line 2
    .line 3
    invoke-virtual {p0}, Lcom/google/android/keyboard/client/delight5/Decoder;->isReadyForTouch()Z

    .line 4
    .line 5
    .line 6
    move-result v1

    .line 7
    if-eqz v1, :cond_1

    .line 8
    .line 9
    iget-object v1, p0, Lcom/google/android/keyboard/client/delight5/Decoder;->protoUtils:Lrcp;

    .line 10
    .line 11
    invoke-virtual {v1, p1}, Lrcp;->b(Laayi;)[B

    .line 12
    .line 13
    .line 14
    move-result-object p1

    .line 15
    if-nez p1, :cond_0

    .line 16
    .line 17
    sget-object p1, Lcom/google/android/keyboard/client/delight5/Decoder;->logger:Lxin;

    .line 18
    .line 19
    invoke-virtual {p1}, Lxgw;->d()Lxhu;

    .line 20
    .line 21
    .line 22
    move-result-object p1

    .line 23
    check-cast p1, Lxij;

    .line 24
    .line 25
    const/16 v1, 0x621

    .line 26
    .line 27
    const-string v2, "Decoder.java"

    .line 28
    .line 29
    const-string v3, "com/google/android/keyboard/client/delight5/Decoder"

    .line 30
    .line 31
    const-string v4, "replaceText"

    .line 32
    .line 33
    invoke-interface {p1, v3, v4, v1, v2}, Lxij;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 34
    .line 35
    .line 36
    move-result-object p1

    .line 37
    check-cast p1, Lxij;

    .line 38
    .line 39
    const-string v1, "performKeyCorrection(): Failed to serialize proto."

    .line 40
    .line 41
    invoke-interface {p1, v1}, Lxij;->t(Ljava/lang/String;)V

    .line 42
    .line 43
    .line 44
    iget-object p0, p0, Lcom/google/android/keyboard/client/delight5/Decoder;->metrics:Lqhw;

    .line 45
    .line 46
    sget-object p1, Lgbi;->P:Lgbi;

    .line 47
    .line 48
    const/4 v1, 0x1

    .line 49
    new-array v1, v1, [Ljava/lang/Object;

    .line 50
    .line 51
    sget-object v2, Lzei;->J:Lzei;

    .line 52
    .line 53
    const/4 v3, 0x0

    .line 54
    aput-object v2, v1, v3

    .line 55
    .line 56
    invoke-interface {p0, p1, v1}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 57
    .line 58
    .line 59
    goto :goto_0

    .line 60
    :cond_0
    iget-object p0, p0, Lcom/google/android/keyboard/client/delight5/Decoder;->protoUtils:Lrcp;

    .line 61
    .line 62
    invoke-static {p1}, Lcom/google/android/keyboard/client/delight5/Decoder;->replaceTextNative([B)[B

    .line 63
    .line 64
    .line 65
    move-result-object p1

    .line 66
    const-class v1, Lzgk;

    .line 67
    .line 68
    invoke-static {v1}, Laaxe;->H(Ljava/lang/Class;)Laayo;

    .line 69
    .line 70
    .line 71
    move-result-object v1

    .line 72
    invoke-virtual {p0, v1, p1}, Lrcp;->a(Laayo;[B)Laayi;

    .line 73
    .line 74
    .line 75
    move-result-object p0

    .line 76
    check-cast p0, Lzgk;

    .line 77
    .line 78
    if-eqz p0, :cond_1

    .line 79
    .line 80
    move-object v0, p0

    .line 81
    :cond_1
    :goto_0
    return-object v0
.end method

.method public setDecodeMode(Lzgo;)Lzgp;
    .locals 8

    .line 1
    sget-object v0, Lzgp;->a:Lzgp;

    .line 2
    .line 3
    iget-object v1, p0, Lcom/google/android/keyboard/client/delight5/Decoder;->protoUtils:Lrcp;

    .line 4
    .line 5
    invoke-virtual {v1, p1}, Lrcp;->b(Laayi;)[B

    .line 6
    .line 7
    .line 8
    move-result-object v1

    .line 9
    if-eqz v1, :cond_5

    .line 10
    .line 11
    iget-object v2, p0, Lcom/google/android/keyboard/client/delight5/Decoder;->protoUtils:Lrcp;

    .line 12
    .line 13
    invoke-static {v1}, Lcom/google/android/keyboard/client/delight5/Decoder;->setDecodeModeNative([B)[B

    .line 14
    .line 15
    .line 16
    move-result-object v1

    .line 17
    const-class v3, Lzgp;

    .line 18
    .line 19
    invoke-static {v3}, Laaxe;->H(Ljava/lang/Class;)Laayo;

    .line 20
    .line 21
    .line 22
    move-result-object v3

    .line 23
    invoke-virtual {v2, v3, v1}, Lrcp;->a(Laayo;[B)Laayi;

    .line 24
    .line 25
    .line 26
    move-result-object v1

    .line 27
    check-cast v1, Lzgp;

    .line 28
    .line 29
    iget v2, p1, Lzgo;->d:I

    .line 30
    .line 31
    invoke-static {v2}, Lzaz;->b(I)Lzaz;

    .line 32
    .line 33
    .line 34
    move-result-object v2

    .line 35
    if-nez v2, :cond_0

    .line 36
    .line 37
    sget-object v2, Lzaz;->a:Lzaz;

    .line 38
    .line 39
    :cond_0
    iput-object v2, p0, Lcom/google/android/keyboard/client/delight5/Decoder;->currentDecodeMode:Lzaz;

    .line 40
    .line 41
    iget-object v2, p0, Lcom/google/android/keyboard/client/delight5/Decoder;->runtimeParamsMap:Lj$/util/concurrent/ConcurrentHashMap;

    .line 42
    .line 43
    iget v3, p1, Lzgo;->d:I

    .line 44
    .line 45
    invoke-static {v3}, Lzaz;->b(I)Lzaz;

    .line 46
    .line 47
    .line 48
    move-result-object v3

    .line 49
    if-nez v3, :cond_1

    .line 50
    .line 51
    sget-object v3, Lzaz;->a:Lzaz;

    .line 52
    .line 53
    :cond_1
    invoke-virtual {v2, v3}, Lj$/util/concurrent/ConcurrentHashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 54
    .line 55
    .line 56
    move-result-object v2

    .line 57
    check-cast v2, Lzii;

    .line 58
    .line 59
    const/4 v3, 0x0

    .line 60
    const/4 v4, 0x1

    .line 61
    if-eqz v2, :cond_2

    .line 62
    .line 63
    iget-object v5, p0, Lcom/google/android/keyboard/client/delight5/Decoder;->metrics:Lqhw;

    .line 64
    .line 65
    sget-object v6, Lsbl;->f:Lsbl;

    .line 66
    .line 67
    new-array v7, v4, [Ljava/lang/Object;

    .line 68
    .line 69
    aput-object v2, v7, v3

    .line 70
    .line 71
    invoke-interface {v5, v6, v7}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 72
    .line 73
    .line 74
    :cond_2
    iget-object v5, p0, Lcom/google/android/keyboard/client/delight5/Decoder;->decoderExperimentParamsMap:Lj$/util/concurrent/ConcurrentHashMap;

    .line 75
    .line 76
    iget p1, p1, Lzgo;->d:I

    .line 77
    .line 78
    invoke-static {p1}, Lzaz;->b(I)Lzaz;

    .line 79
    .line 80
    .line 81
    move-result-object p1

    .line 82
    if-nez p1, :cond_3

    .line 83
    .line 84
    sget-object p1, Lzaz;->a:Lzaz;

    .line 85
    .line 86
    :cond_3
    invoke-virtual {v5, p1}, Lj$/util/concurrent/ConcurrentHashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 87
    .line 88
    .line 89
    move-result-object p1

    .line 90
    check-cast p1, Lzbg;

    .line 91
    .line 92
    if-eqz p1, :cond_4

    .line 93
    .line 94
    iget-object v5, p0, Lcom/google/android/keyboard/client/delight5/Decoder;->metrics:Lqhw;

    .line 95
    .line 96
    sget-object v6, Lsbl;->h:Lsbl;

    .line 97
    .line 98
    new-array v4, v4, [Ljava/lang/Object;

    .line 99
    .line 100
    aput-object p1, v4, v3

    .line 101
    .line 102
    invoke-interface {v5, v6, v4}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 103
    .line 104
    .line 105
    :cond_4
    iget-object p0, p0, Lcom/google/android/keyboard/client/delight5/Decoder;->currentDecoderConfiguration:Ljava/util/concurrent/atomic/AtomicReference;

    .line 106
    .line 107
    invoke-virtual {p0}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 108
    .line 109
    .line 110
    move-result-object v3

    .line 111
    check-cast v3, Lcom/google/android/keyboard/client/delight5/DecoderConfiguration;

    .line 112
    .line 113
    invoke-static {v3}, Lcom/google/android/keyboard/client/delight5/DecoderConfiguration;->builder(Lcom/google/android/keyboard/client/delight5/DecoderConfiguration;)Lcom/google/android/keyboard/client/delight5/DecoderConfiguration$Builder;

    .line 114
    .line 115
    .line 116
    move-result-object v3

    .line 117
    const/4 v4, 0x0

    .line 118
    invoke-virtual {v3, v4}, Lcom/google/android/keyboard/client/delight5/DecoderConfiguration$Builder;->setKeyboardLayout(Lzdi;)Lcom/google/android/keyboard/client/delight5/DecoderConfiguration$Builder;

    .line 119
    .line 120
    .line 121
    invoke-virtual {v3, v2}, Lcom/google/android/keyboard/client/delight5/DecoderConfiguration$Builder;->setKeyboardRuntimeParams(Lzii;)Lcom/google/android/keyboard/client/delight5/DecoderConfiguration$Builder;

    .line 122
    .line 123
    .line 124
    invoke-virtual {v3, p1}, Lcom/google/android/keyboard/client/delight5/DecoderConfiguration$Builder;->setDecoderExperimentParams(Lzbg;)Lcom/google/android/keyboard/client/delight5/DecoderConfiguration$Builder;

    .line 125
    .line 126
    .line 127
    invoke-virtual {v3}, Lcom/google/android/keyboard/client/delight5/DecoderConfiguration$Builder;->build()Lcom/google/android/keyboard/client/delight5/DecoderConfiguration;

    .line 128
    .line 129
    .line 130
    move-result-object p1

    .line 131
    invoke-virtual {p0, p1}, Ljava/util/concurrent/atomic/AtomicReference;->set(Ljava/lang/Object;)V

    .line 132
    .line 133
    .line 134
    if-eqz v1, :cond_5

    .line 135
    .line 136
    move-object v0, v1

    .line 137
    :cond_5
    return-object v0
.end method

.method public setDecoderExperimentParams(Lzbh;)Z
    .locals 8

    .line 1
    iget-object v0, p0, Lcom/google/android/keyboard/client/delight5/Decoder;->hasNativeDecoder:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 2
    .line 3
    invoke-virtual {v0}, Ljava/util/concurrent/atomic/AtomicBoolean;->get()Z

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    const-string v1, "setDecoderExperimentParams"

    .line 8
    .line 9
    const-string v2, "com/google/android/keyboard/client/delight5/Decoder"

    .line 10
    .line 11
    const/4 v3, 0x0

    .line 12
    const-string v4, "Decoder.java"

    .line 13
    .line 14
    if-eqz v0, :cond_8

    .line 15
    .line 16
    iget-object v0, p1, Lzbh;->c:Lzbg;

    .line 17
    .line 18
    if-nez v0, :cond_0

    .line 19
    .line 20
    sget-object v0, Lzbg;->a:Lzbg;

    .line 21
    .line 22
    :cond_0
    iget v5, v0, Lzbg;->bM:I

    .line 23
    .line 24
    invoke-static {v5}, Lzaz;->b(I)Lzaz;

    .line 25
    .line 26
    .line 27
    move-result-object v5

    .line 28
    if-nez v5, :cond_1

    .line 29
    .line 30
    sget-object v5, Lzaz;->b:Lzaz;

    .line 31
    .line 32
    :cond_1
    iget-object v6, p0, Lcom/google/android/keyboard/client/delight5/Decoder;->decoderExperimentParamsMap:Lj$/util/concurrent/ConcurrentHashMap;

    .line 33
    .line 34
    invoke-virtual {v6, v5}, Lj$/util/concurrent/ConcurrentHashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 35
    .line 36
    .line 37
    move-result-object v6

    .line 38
    check-cast v6, Lzbg;

    .line 39
    .line 40
    iget-object v7, p0, Lcom/google/android/keyboard/client/delight5/Decoder;->currentDecodeMode:Lzaz;

    .line 41
    .line 42
    if-eq v5, v7, :cond_2

    .line 43
    .line 44
    invoke-virtual {v0, v6}, Laaxe;->equals(Ljava/lang/Object;)Z

    .line 45
    .line 46
    .line 47
    move-result v0

    .line 48
    if-nez v0, :cond_9

    .line 49
    .line 50
    :cond_2
    iget-object v0, p0, Lcom/google/android/keyboard/client/delight5/Decoder;->protoUtils:Lrcp;

    .line 51
    .line 52
    invoke-virtual {v0, p1}, Lrcp;->b(Laayi;)[B

    .line 53
    .line 54
    .line 55
    move-result-object v0

    .line 56
    const/4 v6, 0x1

    .line 57
    if-nez v0, :cond_3

    .line 58
    .line 59
    sget-object p1, Lcom/google/android/keyboard/client/delight5/Decoder;->logger:Lxin;

    .line 60
    .line 61
    invoke-virtual {p1}, Lxgw;->d()Lxhu;

    .line 62
    .line 63
    .line 64
    move-result-object p1

    .line 65
    check-cast p1, Lxij;

    .line 66
    .line 67
    const/16 v0, 0x284

    .line 68
    .line 69
    invoke-interface {p1, v2, v1, v0, v4}, Lxij;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 70
    .line 71
    .line 72
    move-result-object p1

    .line 73
    check-cast p1, Lxij;

    .line 74
    .line 75
    const-string v0, "setDecoderExperimentParams() : Failed to serialize proto"

    .line 76
    .line 77
    invoke-interface {p1, v0}, Lxij;->t(Ljava/lang/String;)V

    .line 78
    .line 79
    .line 80
    iget-object p0, p0, Lcom/google/android/keyboard/client/delight5/Decoder;->metrics:Lqhw;

    .line 81
    .line 82
    sget-object p1, Lgbi;->P:Lgbi;

    .line 83
    .line 84
    new-array v0, v6, [Ljava/lang/Object;

    .line 85
    .line 86
    sget-object v1, Lzei;->C:Lzei;

    .line 87
    .line 88
    aput-object v1, v0, v3

    .line 89
    .line 90
    invoke-interface {p0, p1, v0}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 91
    .line 92
    .line 93
    goto :goto_0

    .line 94
    :cond_3
    invoke-static {v0}, Lcom/google/android/keyboard/client/delight5/Decoder;->setDecoderExperimentParamsNative([B)V

    .line 95
    .line 96
    .line 97
    iget-object v0, p0, Lcom/google/android/keyboard/client/delight5/Decoder;->decoderExperimentParamsMap:Lj$/util/concurrent/ConcurrentHashMap;

    .line 98
    .line 99
    iget-object v1, p1, Lzbh;->c:Lzbg;

    .line 100
    .line 101
    if-nez v1, :cond_4

    .line 102
    .line 103
    sget-object v1, Lzbg;->a:Lzbg;

    .line 104
    .line 105
    :cond_4
    invoke-virtual {v0, v5, v1}, Lj$/util/concurrent/ConcurrentHashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 106
    .line 107
    .line 108
    iget-object v0, p0, Lcom/google/android/keyboard/client/delight5/Decoder;->currentDecodeMode:Lzaz;

    .line 109
    .line 110
    if-ne v5, v0, :cond_7

    .line 111
    .line 112
    iget-object v0, p0, Lcom/google/android/keyboard/client/delight5/Decoder;->currentDecoderConfiguration:Ljava/util/concurrent/atomic/AtomicReference;

    .line 113
    .line 114
    invoke-virtual {v0}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 115
    .line 116
    .line 117
    move-result-object v1

    .line 118
    check-cast v1, Lcom/google/android/keyboard/client/delight5/DecoderConfiguration;

    .line 119
    .line 120
    invoke-static {v1}, Lcom/google/android/keyboard/client/delight5/DecoderConfiguration;->builder(Lcom/google/android/keyboard/client/delight5/DecoderConfiguration;)Lcom/google/android/keyboard/client/delight5/DecoderConfiguration$Builder;

    .line 121
    .line 122
    .line 123
    move-result-object v1

    .line 124
    iget-object v2, p1, Lzbh;->c:Lzbg;

    .line 125
    .line 126
    if-nez v2, :cond_5

    .line 127
    .line 128
    sget-object v2, Lzbg;->a:Lzbg;

    .line 129
    .line 130
    :cond_5
    invoke-virtual {v1, v2}, Lcom/google/android/keyboard/client/delight5/DecoderConfiguration$Builder;->setDecoderExperimentParams(Lzbg;)Lcom/google/android/keyboard/client/delight5/DecoderConfiguration$Builder;

    .line 131
    .line 132
    .line 133
    invoke-virtual {v1}, Lcom/google/android/keyboard/client/delight5/DecoderConfiguration$Builder;->build()Lcom/google/android/keyboard/client/delight5/DecoderConfiguration;

    .line 134
    .line 135
    .line 136
    move-result-object v1

    .line 137
    invoke-virtual {v0, v1}, Ljava/util/concurrent/atomic/AtomicReference;->set(Ljava/lang/Object;)V

    .line 138
    .line 139
    .line 140
    iget-object p0, p0, Lcom/google/android/keyboard/client/delight5/Decoder;->metrics:Lqhw;

    .line 141
    .line 142
    sget-object v0, Lsbl;->h:Lsbl;

    .line 143
    .line 144
    iget-object p1, p1, Lzbh;->c:Lzbg;

    .line 145
    .line 146
    if-nez p1, :cond_6

    .line 147
    .line 148
    sget-object p1, Lzbg;->a:Lzbg;

    .line 149
    .line 150
    :cond_6
    new-array v1, v6, [Ljava/lang/Object;

    .line 151
    .line 152
    aput-object p1, v1, v3

    .line 153
    .line 154
    invoke-interface {p0, v0, v1}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 155
    .line 156
    .line 157
    :cond_7
    move v3, v6

    .line 158
    goto :goto_0

    .line 159
    :cond_8
    sget-object p0, Lcom/google/android/keyboard/client/delight5/Decoder;->logger:Lxin;

    .line 160
    .line 161
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 162
    .line 163
    .line 164
    move-result-object p0

    .line 165
    check-cast p0, Lxij;

    .line 166
    .line 167
    const/16 p1, 0x273

    .line 168
    .line 169
    invoke-interface {p0, v2, v1, p1, v4}, Lxij;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 170
    .line 171
    .line 172
    move-result-object p0

    .line 173
    check-cast p0, Lxij;

    .line 174
    .line 175
    const-string p1, "setDecoderExperimentParams() : Native lib is not ready."

    .line 176
    .line 177
    invoke-interface {p0, p1}, Lxij;->t(Ljava/lang/String;)V

    .line 178
    .line 179
    .line 180
    :cond_9
    :goto_0
    return v3
.end method

.method public setDispatcherRuntimeParams(Lzas;)V
    .locals 0

    .line 1
    invoke-virtual {p1}, Laavp;->j()[B

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    invoke-static {p0}, Lcom/google/android/keyboard/client/delight5/Decoder;->setDispatcherRuntimeParamsNative([B)V

    .line 6
    .line 7
    .line 8
    return-void
.end method

.method public setEngineRuntimeParams(Lzau;)V
    .locals 0

    .line 1
    invoke-virtual {p1}, Laavp;->j()[B

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    invoke-static {p0}, Lcom/google/android/keyboard/client/delight5/Decoder;->setEngineRuntimeParamsNative([B)V

    .line 6
    .line 7
    .line 8
    return-void
.end method

.method public setKeyboardLayout(Lzdj;)Z
    .locals 6

    .line 1
    iget-object v0, p0, Lcom/google/android/keyboard/client/delight5/Decoder;->hasNativeDecoder:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 2
    .line 3
    invoke-virtual {v0}, Ljava/util/concurrent/atomic/AtomicBoolean;->get()Z

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    const-string v1, "setKeyboardLayout"

    .line 8
    .line 9
    const-string v2, "com/google/android/keyboard/client/delight5/Decoder"

    .line 10
    .line 11
    const/4 v3, 0x0

    .line 12
    const-string v4, "Decoder.java"

    .line 13
    .line 14
    if-nez v0, :cond_0

    .line 15
    .line 16
    sget-object p0, Lcom/google/android/keyboard/client/delight5/Decoder;->logger:Lxin;

    .line 17
    .line 18
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 19
    .line 20
    .line 21
    move-result-object p0

    .line 22
    check-cast p0, Lxij;

    .line 23
    .line 24
    const/16 p1, 0x221

    .line 25
    .line 26
    invoke-interface {p0, v2, v1, p1, v4}, Lxij;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 27
    .line 28
    .line 29
    move-result-object p0

    .line 30
    check-cast p0, Lxij;

    .line 31
    .line 32
    const-string p1, "setKeyboardLayout() : Native lib is not ready."

    .line 33
    .line 34
    invoke-interface {p0, p1}, Lxij;->t(Ljava/lang/String;)V

    .line 35
    .line 36
    .line 37
    goto :goto_0

    .line 38
    :cond_0
    iget-object v0, p0, Lcom/google/android/keyboard/client/delight5/Decoder;->protoUtils:Lrcp;

    .line 39
    .line 40
    invoke-virtual {v0, p1}, Lrcp;->b(Laayi;)[B

    .line 41
    .line 42
    .line 43
    move-result-object v0

    .line 44
    const/4 v5, 0x1

    .line 45
    if-nez v0, :cond_1

    .line 46
    .line 47
    sget-object p1, Lcom/google/android/keyboard/client/delight5/Decoder;->logger:Lxin;

    .line 48
    .line 49
    invoke-virtual {p1}, Lxgw;->d()Lxhu;

    .line 50
    .line 51
    .line 52
    move-result-object p1

    .line 53
    check-cast p1, Lxij;

    .line 54
    .line 55
    const/16 v0, 0x227

    .line 56
    .line 57
    invoke-interface {p1, v2, v1, v0, v4}, Lxij;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 58
    .line 59
    .line 60
    move-result-object p1

    .line 61
    check-cast p1, Lxij;

    .line 62
    .line 63
    const-string v0, "setKeyboardLayout() : Failed to serialize proto"

    .line 64
    .line 65
    invoke-interface {p1, v0}, Lxij;->t(Ljava/lang/String;)V

    .line 66
    .line 67
    .line 68
    iget-object p0, p0, Lcom/google/android/keyboard/client/delight5/Decoder;->metrics:Lqhw;

    .line 69
    .line 70
    sget-object p1, Lgbi;->P:Lgbi;

    .line 71
    .line 72
    new-array v0, v5, [Ljava/lang/Object;

    .line 73
    .line 74
    sget-object v1, Lzei;->c:Lzei;

    .line 75
    .line 76
    aput-object v1, v0, v3

    .line 77
    .line 78
    invoke-interface {p0, p1, v0}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 79
    .line 80
    .line 81
    goto :goto_0

    .line 82
    :cond_1
    iget-object p0, p0, Lcom/google/android/keyboard/client/delight5/Decoder;->currentDecoderConfiguration:Ljava/util/concurrent/atomic/AtomicReference;

    .line 83
    .line 84
    invoke-virtual {p0}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 85
    .line 86
    .line 87
    move-result-object v1

    .line 88
    check-cast v1, Lcom/google/android/keyboard/client/delight5/DecoderConfiguration;

    .line 89
    .line 90
    invoke-static {v1}, Lcom/google/android/keyboard/client/delight5/DecoderConfiguration;->builder(Lcom/google/android/keyboard/client/delight5/DecoderConfiguration;)Lcom/google/android/keyboard/client/delight5/DecoderConfiguration$Builder;

    .line 91
    .line 92
    .line 93
    move-result-object v1

    .line 94
    iget-object p1, p1, Lzdj;->c:Lzdi;

    .line 95
    .line 96
    if-nez p1, :cond_2

    .line 97
    .line 98
    sget-object p1, Lzdi;->a:Lzdi;

    .line 99
    .line 100
    :cond_2
    invoke-virtual {v1, p1}, Lcom/google/android/keyboard/client/delight5/DecoderConfiguration$Builder;->setKeyboardLayout(Lzdi;)Lcom/google/android/keyboard/client/delight5/DecoderConfiguration$Builder;

    .line 101
    .line 102
    .line 103
    invoke-virtual {v1}, Lcom/google/android/keyboard/client/delight5/DecoderConfiguration$Builder;->build()Lcom/google/android/keyboard/client/delight5/DecoderConfiguration;

    .line 104
    .line 105
    .line 106
    move-result-object p1

    .line 107
    invoke-virtual {p0, p1}, Ljava/util/concurrent/atomic/AtomicReference;->set(Ljava/lang/Object;)V

    .line 108
    .line 109
    .line 110
    invoke-static {v0}, Lcom/google/android/keyboard/client/delight5/Decoder;->setKeyboardLayoutNative([B)V

    .line 111
    .line 112
    .line 113
    move v3, v5

    .line 114
    :goto_0
    return v3
.end method

.method public setRanker(Lzay;)V
    .locals 0

    .line 1
    invoke-virtual {p1}, Laavp;->j()[B

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    invoke-static {p0}, Lcom/google/android/keyboard/client/delight5/Decoder;->setRankerNative([B)V

    .line 6
    .line 7
    .line 8
    return-void
.end method

.method public setRuntimeParams(Lzij;)Z
    .locals 6

    .line 1
    iget-object v0, p0, Lcom/google/android/keyboard/client/delight5/Decoder;->hasNativeDecoder:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 2
    .line 3
    invoke-virtual {v0}, Ljava/util/concurrent/atomic/AtomicBoolean;->get()Z

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    const-string v1, "setRuntimeParams"

    .line 8
    .line 9
    const-string v2, "com/google/android/keyboard/client/delight5/Decoder"

    .line 10
    .line 11
    const/4 v3, 0x0

    .line 12
    const-string v4, "Decoder.java"

    .line 13
    .line 14
    if-nez v0, :cond_0

    .line 15
    .line 16
    sget-object p0, Lcom/google/android/keyboard/client/delight5/Decoder;->logger:Lxin;

    .line 17
    .line 18
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 19
    .line 20
    .line 21
    move-result-object p0

    .line 22
    check-cast p0, Lxij;

    .line 23
    .line 24
    const/16 p1, 0x250

    .line 25
    .line 26
    invoke-interface {p0, v2, v1, p1, v4}, Lxij;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 27
    .line 28
    .line 29
    move-result-object p0

    .line 30
    check-cast p0, Lxij;

    .line 31
    .line 32
    const-string p1, "setRuntimeParams() : Native lib is not ready."

    .line 33
    .line 34
    invoke-interface {p0, p1}, Lxij;->t(Ljava/lang/String;)V

    .line 35
    .line 36
    .line 37
    goto :goto_0

    .line 38
    :cond_0
    iget-object v0, p0, Lcom/google/android/keyboard/client/delight5/Decoder;->protoUtils:Lrcp;

    .line 39
    .line 40
    invoke-virtual {v0, p1}, Lrcp;->b(Laayi;)[B

    .line 41
    .line 42
    .line 43
    move-result-object v0

    .line 44
    const/4 v5, 0x1

    .line 45
    if-nez v0, :cond_1

    .line 46
    .line 47
    sget-object p1, Lcom/google/android/keyboard/client/delight5/Decoder;->logger:Lxin;

    .line 48
    .line 49
    invoke-virtual {p1}, Lxgw;->d()Lxhu;

    .line 50
    .line 51
    .line 52
    move-result-object p1

    .line 53
    check-cast p1, Lxij;

    .line 54
    .line 55
    const/16 v0, 0x256

    .line 56
    .line 57
    invoke-interface {p1, v2, v1, v0, v4}, Lxij;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 58
    .line 59
    .line 60
    move-result-object p1

    .line 61
    check-cast p1, Lxij;

    .line 62
    .line 63
    const-string v0, "setRuntimeParams() : Failed to serialize proto"

    .line 64
    .line 65
    invoke-interface {p1, v0}, Lxij;->t(Ljava/lang/String;)V

    .line 66
    .line 67
    .line 68
    iget-object p0, p0, Lcom/google/android/keyboard/client/delight5/Decoder;->metrics:Lqhw;

    .line 69
    .line 70
    sget-object p1, Lgbi;->P:Lgbi;

    .line 71
    .line 72
    new-array v0, v5, [Ljava/lang/Object;

    .line 73
    .line 74
    sget-object v1, Lzei;->b:Lzei;

    .line 75
    .line 76
    aput-object v1, v0, v3

    .line 77
    .line 78
    invoke-interface {p0, p1, v0}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 79
    .line 80
    .line 81
    goto :goto_0

    .line 82
    :cond_1
    invoke-static {v0}, Lcom/google/android/keyboard/client/delight5/Decoder;->setRuntimeParamsNative([B)V

    .line 83
    .line 84
    .line 85
    iget-object v0, p1, Lzij;->c:Lzii;

    .line 86
    .line 87
    if-nez v0, :cond_2

    .line 88
    .line 89
    sget-object v0, Lzii;->a:Lzii;

    .line 90
    .line 91
    :cond_2
    iget v0, v0, Lzii;->L:I

    .line 92
    .line 93
    invoke-static {v0}, Lzaz;->b(I)Lzaz;

    .line 94
    .line 95
    .line 96
    move-result-object v0

    .line 97
    if-nez v0, :cond_3

    .line 98
    .line 99
    sget-object v0, Lzaz;->b:Lzaz;

    .line 100
    .line 101
    :cond_3
    iget-object v1, p0, Lcom/google/android/keyboard/client/delight5/Decoder;->runtimeParamsMap:Lj$/util/concurrent/ConcurrentHashMap;

    .line 102
    .line 103
    iget-object v2, p1, Lzij;->c:Lzii;

    .line 104
    .line 105
    if-nez v2, :cond_4

    .line 106
    .line 107
    sget-object v2, Lzii;->a:Lzii;

    .line 108
    .line 109
    :cond_4
    invoke-virtual {v1, v0, v2}, Lj$/util/concurrent/ConcurrentHashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 110
    .line 111
    .line 112
    iget-object v1, p0, Lcom/google/android/keyboard/client/delight5/Decoder;->currentDecodeMode:Lzaz;

    .line 113
    .line 114
    if-ne v0, v1, :cond_7

    .line 115
    .line 116
    iget-object v0, p0, Lcom/google/android/keyboard/client/delight5/Decoder;->currentDecoderConfiguration:Ljava/util/concurrent/atomic/AtomicReference;

    .line 117
    .line 118
    invoke-virtual {v0}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 119
    .line 120
    .line 121
    move-result-object v1

    .line 122
    check-cast v1, Lcom/google/android/keyboard/client/delight5/DecoderConfiguration;

    .line 123
    .line 124
    invoke-static {v1}, Lcom/google/android/keyboard/client/delight5/DecoderConfiguration;->builder(Lcom/google/android/keyboard/client/delight5/DecoderConfiguration;)Lcom/google/android/keyboard/client/delight5/DecoderConfiguration$Builder;

    .line 125
    .line 126
    .line 127
    move-result-object v1

    .line 128
    iget-object v2, p1, Lzij;->c:Lzii;

    .line 129
    .line 130
    if-nez v2, :cond_5

    .line 131
    .line 132
    sget-object v2, Lzii;->a:Lzii;

    .line 133
    .line 134
    :cond_5
    invoke-virtual {v1, v2}, Lcom/google/android/keyboard/client/delight5/DecoderConfiguration$Builder;->setKeyboardRuntimeParams(Lzii;)Lcom/google/android/keyboard/client/delight5/DecoderConfiguration$Builder;

    .line 135
    .line 136
    .line 137
    invoke-virtual {v1}, Lcom/google/android/keyboard/client/delight5/DecoderConfiguration$Builder;->build()Lcom/google/android/keyboard/client/delight5/DecoderConfiguration;

    .line 138
    .line 139
    .line 140
    move-result-object v1

    .line 141
    invoke-virtual {v0, v1}, Ljava/util/concurrent/atomic/AtomicReference;->set(Ljava/lang/Object;)V

    .line 142
    .line 143
    .line 144
    iget-object p0, p0, Lcom/google/android/keyboard/client/delight5/Decoder;->metrics:Lqhw;

    .line 145
    .line 146
    sget-object v0, Lsbl;->f:Lsbl;

    .line 147
    .line 148
    iget-object p1, p1, Lzij;->c:Lzii;

    .line 149
    .line 150
    if-nez p1, :cond_6

    .line 151
    .line 152
    sget-object p1, Lzii;->a:Lzii;

    .line 153
    .line 154
    :cond_6
    new-array v1, v5, [Ljava/lang/Object;

    .line 155
    .line 156
    aput-object p1, v1, v3

    .line 157
    .line 158
    invoke-interface {p0, v0, v1}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 159
    .line 160
    .line 161
    :cond_7
    move v3, v5

    .line 162
    :goto_0
    return v3
.end method

.method public synthetic supportDumpOnWorkerThread()Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return p0
.end method

.method public tryInitialize(J)Z
    .locals 0

    .line 1
    iget-object p0, p0, Lcom/google/android/keyboard/client/delight5/Decoder;->hasNativeDecoder:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 2
    .line 3
    invoke-virtual {p0}, Ljava/util/concurrent/atomic/AtomicBoolean;->get()Z

    .line 4
    .line 5
    .line 6
    move-result p0

    .line 7
    if-nez p0, :cond_0

    .line 8
    .line 9
    const/4 p0, 0x0

    .line 10
    goto :goto_0

    .line 11
    :cond_0
    invoke-static {p1, p2}, Lcom/google/android/keyboard/client/delight5/Decoder;->tryInitializeNative(J)Z

    .line 12
    .line 13
    .line 14
    move-result p0

    .line 15
    :goto_0
    return p0
.end method

.method public unloadLanguageModel(Lzio;)Z
    .locals 6

    .line 1
    iget-object v0, p0, Lcom/google/android/keyboard/client/delight5/Decoder;->hasNativeDecoder:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 2
    .line 3
    invoke-virtual {v0}, Ljava/util/concurrent/atomic/AtomicBoolean;->get()Z

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    const/4 v1, 0x0

    .line 8
    if-eqz v0, :cond_1

    .line 9
    .line 10
    iget-object v0, p0, Lcom/google/android/keyboard/client/delight5/Decoder;->protoUtils:Lrcp;

    .line 11
    .line 12
    invoke-virtual {v0, p1}, Lrcp;->b(Laayi;)[B

    .line 13
    .line 14
    .line 15
    move-result-object p1

    .line 16
    const/4 v0, 0x1

    .line 17
    if-nez p1, :cond_0

    .line 18
    .line 19
    sget-object p1, Lcom/google/android/keyboard/client/delight5/Decoder;->logger:Lxin;

    .line 20
    .line 21
    invoke-virtual {p1}, Lxgw;->d()Lxhu;

    .line 22
    .line 23
    .line 24
    move-result-object p1

    .line 25
    check-cast p1, Lxij;

    .line 26
    .line 27
    const/16 v2, 0x35b

    .line 28
    .line 29
    const-string v3, "Decoder.java"

    .line 30
    .line 31
    const-string v4, "com/google/android/keyboard/client/delight5/Decoder"

    .line 32
    .line 33
    const-string v5, "unloadLanguageModel"

    .line 34
    .line 35
    invoke-interface {p1, v4, v5, v2, v3}, Lxij;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 36
    .line 37
    .line 38
    move-result-object p1

    .line 39
    check-cast p1, Lxij;

    .line 40
    .line 41
    const-string v2, "unloadLanguageModel() : Failed to serialize proto"

    .line 42
    .line 43
    invoke-interface {p1, v2}, Lxij;->t(Ljava/lang/String;)V

    .line 44
    .line 45
    .line 46
    iget-object p0, p0, Lcom/google/android/keyboard/client/delight5/Decoder;->metrics:Lqhw;

    .line 47
    .line 48
    sget-object p1, Lgbi;->P:Lgbi;

    .line 49
    .line 50
    new-array v0, v0, [Ljava/lang/Object;

    .line 51
    .line 52
    sget-object v2, Lzei;->h:Lzei;

    .line 53
    .line 54
    aput-object v2, v0, v1

    .line 55
    .line 56
    invoke-interface {p0, p1, v0}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 57
    .line 58
    .line 59
    goto :goto_0

    .line 60
    :cond_0
    invoke-static {p1}, Lcom/google/android/keyboard/client/delight5/Decoder;->unloadLanguageModelNative([B)V

    .line 61
    .line 62
    .line 63
    move v1, v0

    .line 64
    :cond_1
    :goto_0
    return v1
.end method

.method public updateBiasingPhrases(Lzgz;)Lzha;
    .locals 4

    .line 1
    sget-object v0, Lzha;->a:Lzha;

    .line 2
    .line 3
    iget-object v1, p0, Lcom/google/android/keyboard/client/delight5/Decoder;->protoUtils:Lrcp;

    .line 4
    .line 5
    invoke-virtual {v1, p1}, Lrcp;->b(Laayi;)[B

    .line 6
    .line 7
    .line 8
    move-result-object p1

    .line 9
    if-nez p1, :cond_0

    .line 10
    .line 11
    sget-object p0, Lcom/google/android/keyboard/client/delight5/Decoder;->logger:Lxin;

    .line 12
    .line 13
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 14
    .line 15
    .line 16
    move-result-object p0

    .line 17
    check-cast p0, Lxij;

    .line 18
    .line 19
    const/16 p1, 0x6a5

    .line 20
    .line 21
    const-string v1, "Decoder.java"

    .line 22
    .line 23
    const-string v2, "com/google/android/keyboard/client/delight5/Decoder"

    .line 24
    .line 25
    const-string v3, "updateBiasingPhrases"

    .line 26
    .line 27
    invoke-interface {p0, v2, v3, p1, v1}, Lxij;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 28
    .line 29
    .line 30
    move-result-object p0

    .line 31
    check-cast p0, Lxij;

    .line 32
    .line 33
    const-string p1, "updateBiasingPhrases(): Failed to serialize proto."

    .line 34
    .line 35
    invoke-interface {p0, p1}, Lxij;->t(Ljava/lang/String;)V

    .line 36
    .line 37
    .line 38
    goto :goto_0

    .line 39
    :cond_0
    iget-object p0, p0, Lcom/google/android/keyboard/client/delight5/Decoder;->protoUtils:Lrcp;

    .line 40
    .line 41
    invoke-static {p1}, Lcom/google/android/keyboard/client/delight5/Decoder;->updateBiasingPhrasesNative([B)[B

    .line 42
    .line 43
    .line 44
    move-result-object p1

    .line 45
    const-class v1, Lzha;

    .line 46
    .line 47
    invoke-static {v1}, Laaxe;->H(Ljava/lang/Class;)Laayo;

    .line 48
    .line 49
    .line 50
    move-result-object v1

    .line 51
    invoke-virtual {p0, v1, p1}, Lrcp;->a(Laayo;[B)Laayi;

    .line 52
    .line 53
    .line 54
    move-result-object p0

    .line 55
    check-cast p0, Lzha;

    .line 56
    .line 57
    if-eqz p0, :cond_1

    .line 58
    .line 59
    move-object v0, p0

    .line 60
    :cond_1
    :goto_0
    return-object v0
.end method
