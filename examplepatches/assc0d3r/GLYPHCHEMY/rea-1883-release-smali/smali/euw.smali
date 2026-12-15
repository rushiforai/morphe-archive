.class public Leuw;
.super Lnfm;
.source "PG"


# static fields
.field public static final a:Lxhg;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/latin/LatinApp"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Leuw;->a:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>()V
    .locals 0

    .line 1
    invoke-direct {p0}, Lnfm;-><init>()V

    .line 2
    .line 3
    .line 4
    return-void
.end method

.method private final a()Leuv;
    .locals 1

    .line 1
    invoke-virtual {p0}, Landroid/content/Context;->getApplicationContext()Landroid/content/Context;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    invoke-static {p0}, La;->A(Landroid/content/Context;)Landroid/app/Application;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    const-class v0, Leuv;

    .line 10
    .line 11
    invoke-static {p0, v0}, Laats;->a(Ljava/lang/Object;Ljava/lang/Class;)Ljava/lang/Object;

    .line 12
    .line 13
    .line 14
    move-result-object p0

    .line 15
    check-cast p0, Leuv;

    .line 16
    .line 17
    return-object p0
.end method

.method public static final h(Z)Lwyx;
    .locals 3

    .line 1
    new-instance v0, Lwys;

    .line 2
    .line 3
    const/4 v1, 0x4

    .line 4
    invoke-direct {v0, v1}, Lwym;-><init>(I)V

    .line 5
    .line 6
    .line 7
    invoke-static {}, Lvxm;->b()Z

    .line 8
    .line 9
    .line 10
    move-result v1

    .line 11
    sget-object v2, Lowx;->a:Lomh;

    .line 12
    .line 13
    invoke-interface {v2}, Lomh;->g()Ljava/lang/Object;

    .line 14
    .line 15
    .line 16
    move-result-object v2

    .line 17
    check-cast v2, Ljava/lang/Boolean;

    .line 18
    .line 19
    invoke-virtual {v2}, Ljava/lang/Boolean;->booleanValue()Z

    .line 20
    .line 21
    .line 22
    move-result v2

    .line 23
    if-eqz v1, :cond_1

    .line 24
    .line 25
    if-eqz v2, :cond_0

    .line 26
    .line 27
    const v1, 0x7f0300b9

    .line 28
    .line 29
    .line 30
    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 31
    .line 32
    .line 33
    move-result-object v1

    .line 34
    invoke-virtual {v0, v1}, Lwys;->h(Ljava/lang/Object;)V

    .line 35
    .line 36
    .line 37
    goto :goto_0

    .line 38
    :cond_0
    const v1, 0x7f0300b8

    .line 39
    .line 40
    .line 41
    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 42
    .line 43
    .line 44
    move-result-object v1

    .line 45
    invoke-virtual {v0, v1}, Lwys;->h(Ljava/lang/Object;)V

    .line 46
    .line 47
    .line 48
    goto :goto_0

    .line 49
    :cond_1
    if-eqz v2, :cond_2

    .line 50
    .line 51
    const v1, 0x7f0300ba

    .line 52
    .line 53
    .line 54
    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 55
    .line 56
    .line 57
    move-result-object v1

    .line 58
    invoke-virtual {v0, v1}, Lwys;->h(Ljava/lang/Object;)V

    .line 59
    .line 60
    .line 61
    goto :goto_0

    .line 62
    :cond_2
    const v1, 0x7f0300b7

    .line 63
    .line 64
    .line 65
    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 66
    .line 67
    .line 68
    move-result-object v1

    .line 69
    invoke-virtual {v0, v1}, Lwys;->h(Ljava/lang/Object;)V

    .line 70
    .line 71
    .line 72
    :goto_0
    if-eqz p0, :cond_3

    .line 73
    .line 74
    const p0, 0x7f0300b6

    .line 75
    .line 76
    .line 77
    invoke-static {p0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 78
    .line 79
    .line 80
    move-result-object p0

    .line 81
    invoke-virtual {v0, p0}, Lwys;->h(Ljava/lang/Object;)V

    .line 82
    .line 83
    .line 84
    :cond_3
    invoke-virtual {v0}, Lwys;->g()Lwyx;

    .line 85
    .line 86
    .line 87
    move-result-object p0

    .line 88
    return-object p0
.end method


# virtual methods
.method public final c()Lcvf;
    .locals 5

    .line 1
    sget-object v0, Leuw;->a:Lxhg;

    .line 2
    .line 3
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, Lxhd;

    .line 8
    .line 9
    const/16 v1, 0xb0

    .line 10
    .line 11
    const-string v2, "LatinApp.java"

    .line 12
    .line 13
    const-string v3, "com/google/android/apps/inputmethod/latin/LatinApp"

    .line 14
    .line 15
    const-string v4, "getWorkManagerConfiguration"

    .line 16
    .line 17
    invoke-interface {v0, v3, v4, v1, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 18
    .line 19
    .line 20
    move-result-object v0

    .line 21
    check-cast v0, Lxhd;

    .line 22
    .line 23
    const-string v1, "Customized configuration for Hilt WorkManager"

    .line 24
    .line 25
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 26
    .line 27
    .line 28
    invoke-direct {p0}, Leuw;->a()Leuv;

    .line 29
    .line 30
    .line 31
    move-result-object v0

    .line 32
    invoke-interface {v0}, Leuv;->aX()Ljava/util/concurrent/Executor;

    .line 33
    .line 34
    .line 35
    move-result-object v1

    .line 36
    new-instance v2, Lcve;

    .line 37
    .line 38
    invoke-direct {v2}, Lcve;-><init>()V

    .line 39
    .line 40
    .line 41
    invoke-virtual {v2}, Lcve;->d()V

    .line 42
    .line 43
    .line 44
    iput-object v1, v2, Lcve;->d:Ljava/util/concurrent/Executor;

    .line 45
    .line 46
    iput-object v1, v2, Lcve;->a:Ljava/util/concurrent/Executor;

    .line 47
    .line 48
    invoke-interface {v0}, Leuv;->aY()Lacwc;

    .line 49
    .line 50
    .line 51
    move-result-object v1

    .line 52
    if-nez v1, :cond_0

    .line 53
    .line 54
    const-string v3, "context"

    .line 55
    .line 56
    invoke-static {v3}, Lacyo;->i(Ljava/lang/String;)V

    .line 57
    .line 58
    .line 59
    :cond_0
    iput-object v1, v2, Lcve;->b:Lacwc;

    .line 60
    .line 61
    invoke-interface {v0}, Leuv;->a()Lccb;

    .line 62
    .line 63
    .line 64
    move-result-object v0

    .line 65
    iput-object v0, v2, Lcve;->c:Lcwl;

    .line 66
    .line 67
    new-instance v0, Leuu;

    .line 68
    .line 69
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 70
    .line 71
    .line 72
    iput-object v0, v2, Lcve;->e:Lbmr;

    .line 73
    .line 74
    new-instance v0, Leuu;

    .line 75
    .line 76
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 77
    .line 78
    .line 79
    iput-object v0, v2, Lcve;->f:Lbmr;

    .line 80
    .line 81
    invoke-virtual {p0}, Leuw;->getPackageName()Ljava/lang/String;

    .line 82
    .line 83
    .line 84
    move-result-object p0

    .line 85
    invoke-virtual {v2, p0}, Lcve;->b(Ljava/lang/String;)V

    .line 86
    .line 87
    .line 88
    invoke-virtual {v2}, Lcve;->c()V

    .line 89
    .line 90
    .line 91
    new-instance p0, Lcvf;

    .line 92
    .line 93
    invoke-direct {p0, v2}, Lcvf;-><init>(Lcve;)V

    .line 94
    .line 95
    .line 96
    return-object p0
.end method

.method public final d(Lqzm;)V
    .locals 1

    .line 1
    const-string v0, "LatinApp.applyPreferenceValues"

    .line 2
    .line 3
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    :try_start_0
    iget-boolean v0, p0, Lnfm;->c:Z

    .line 7
    .line 8
    if-eqz v0, :cond_0

    .line 9
    .line 10
    invoke-static {p0}, Levf;->a(Landroid/content/Context;)V

    .line 11
    .line 12
    .line 13
    :cond_0
    invoke-virtual {p0}, Leuw;->getApplicationContext()Landroid/content/Context;

    .line 14
    .line 15
    .line 16
    move-result-object p0

    .line 17
    invoke-static {p0, p1}, Lfdv;->a(Landroid/content/Context;Lqzm;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 18
    .line 19
    .line 20
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 21
    .line 22
    .line 23
    return-void

    .line 24
    :catchall_0
    move-exception p0

    .line 25
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 26
    .line 27
    .line 28
    throw p0
.end method

.method protected final e()V
    .locals 41

    move-object/from16 v0, p0

    const-string v1, "cantonese_romanization_migrated"

    const-string v2, "mobilebert_classifier_android_jni"

    const-string v3, "initialize"

    const-string v4, ""

    const-string v5, "LatinApp.initialize"

    invoke-static {v5}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    const-string v5, "LatinApp.java"

    .line 1
    :try_start_0
    sget-object v6, Leuw;->a:Lxhg;

    invoke-virtual {v6}, Lxgw;->b()Lxhu;

    move-result-object v6

    check-cast v6, Lxhd;

    const-string v7, "com/google/android/apps/inputmethod/latin/LatinApp"

    const/16 v8, 0xd0

    invoke-interface {v6, v7, v3, v8, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    move-result-object v5

    check-cast v5, Lxhd;

    const-string v6, "initialize()"

    invoke-interface {v5, v6}, Lxhd;->t(Ljava/lang/String;)V

    const-string v5, "LatinApp.prepareNativeLibraries"

    .line 2
    invoke-static {v5}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_6

    :try_start_1
    new-instance v5, Lazo;

    .line 3
    invoke-direct {v5}, Lazo;-><init>()V

    const-string v6, "expressive_concepts"

    filled-new-array {v6}, [Ljava/lang/String;

    move-result-object v6

    .line 4
    invoke-static {v6, v5}, Lqmt;->a([Ljava/lang/String;Lazo;)V

    const-string v6, "expressive_concepts_blocklist"

    filled-new-array {v6}, [Ljava/lang/String;

    move-result-object v6

    .line 5
    invoke-static {v6, v5}, Lqmt;->a([Ljava/lang/String;Lazo;)V

    const-string v6, "mozc"

    filled-new-array {v6}, [Ljava/lang/String;

    move-result-object v6

    .line 6
    invoke-static {v6, v5}, Lqmt;->a([Ljava/lang/String;Lazo;)V

    const-string v6, "hmm"

    const-string v7, "gesture"

    filled-new-array {v6, v7}, [Ljava/lang/String;

    move-result-object v6

    .line 7
    invoke-static {v6, v5}, Lqmt;->a([Ljava/lang/String;Lazo;)V

    const-string v6, "muse_stats_processor"

    filled-new-array {v6}, [Ljava/lang/String;

    move-result-object v6

    .line 8
    invoke-static {v6, v5}, Lqmt;->a([Ljava/lang/String;Lazo;)V

    const-string v6, "latin_handwriting"

    filled-new-array {v6}, [Ljava/lang/String;

    move-result-object v6

    .line 9
    invoke-static {v6, v5}, Lqmt;->a([Ljava/lang/String;Lazo;)V

    const-string v6, "handwriting"

    filled-new-array {v6}, [Ljava/lang/String;

    move-result-object v6

    .line 10
    invoke-static {v6, v5}, Lqmt;->a([Ljava/lang/String;Lazo;)V

    const-string v6, "scribe"

    filled-new-array {v6}, [Ljava/lang/String;

    move-result-object v6

    .line 11
    invoke-static {v6, v5}, Lqmt;->a([Ljava/lang/String;Lazo;)V

    const-string v6, "emoji"

    filled-new-array {v6}, [Ljava/lang/String;

    move-result-object v6

    .line 12
    invoke-static {v6, v5}, Lqmt;->a([Ljava/lang/String;Lazo;)V

    const-string v6, "google_speech_jni"

    filled-new-array {v6}, [Ljava/lang/String;

    move-result-object v6

    .line 13
    invoke-static {v6, v5}, Lqmt;->a([Ljava/lang/String;Lazo;)V

    const-string v6, "gboard_soda_jni"

    filled-new-array {v6}, [Ljava/lang/String;

    move-result-object v6

    .line 14
    invoke-static {v6, v5}, Lqmt;->a([Ljava/lang/String;Lazo;)V

    const-string v6, "jni_delight5decoder"

    filled-new-array {v6}, [Ljava/lang/String;

    move-result-object v6

    .line 15
    invoke-static {v6, v5}, Lqmt;->a([Ljava/lang/String;Lazo;)V

    const-string v6, "jni_webp"

    filled-new-array {v6}, [Ljava/lang/String;

    move-result-object v6

    .line 16
    invoke-static {v6, v5}, Lqmt;->a([Ljava/lang/String;Lazo;)V

    const-string v6, "sentence_explorer_jni"

    filled-new-array {v6}, [Ljava/lang/String;

    move-result-object v6

    .line 17
    invoke-static {v6, v5}, Lqmt;->a([Ljava/lang/String;Lazo;)V

    const-string v6, "native-materializer-jni"

    filled-new-array {v6}, [Ljava/lang/String;

    move-result-object v6

    .line 18
    invoke-static {v6, v5}, Lqmt;->a([Ljava/lang/String;Lazo;)V

    const-string v6, "input-metrics-jni"

    filled-new-array {v6}, [Ljava/lang/String;

    move-result-object v6

    .line 19
    invoke-static {v6, v5}, Lqmt;->a([Ljava/lang/String;Lazo;)V

    const-string v6, "emojify-jni"

    filled-new-array {v6}, [Ljava/lang/String;

    move-result-object v6

    .line 20
    invoke-static {v6, v5}, Lqmt;->a([Ljava/lang/String;Lazo;)V

    const-string v6, "emojikitchen-ranker-jni"

    filled-new-array {v6}, [Ljava/lang/String;

    move-result-object v6

    .line 21
    invoke-static {v6, v5}, Lqmt;->a([Ljava/lang/String;Lazo;)V

    const-string v6, "safety_violation_checker_jni"

    filled-new-array {v6}, [Ljava/lang/String;

    move-result-object v6

    .line 22
    invoke-static {v6, v5}, Lqmt;->a([Ljava/lang/String;Lazo;)V

    const-string v6, "correction_learning_jni"

    filled-new-array {v6}, [Ljava/lang/String;

    move-result-object v6

    .line 23
    invoke-static {v6, v5}, Lqmt;->a([Ljava/lang/String;Lazo;)V

    filled-new-array {v2}, [Ljava/lang/String;

    move-result-object v6

    .line 24
    invoke-static {v6, v5}, Lqmt;->a([Ljava/lang/String;Lazo;)V

    const-string v6, "interpreter_android_jni"

    filled-new-array {v6}, [Ljava/lang/String;

    move-result-object v6

    .line 25
    invoke-static {v6, v5}, Lqmt;->a([Ljava/lang/String;Lazo;)V

    filled-new-array {v2}, [Ljava/lang/String;

    move-result-object v2

    .line 26
    invoke-static {v2, v5}, Lqmt;->a([Ljava/lang/String;Lazo;)V

    const-string v2, "rewrite_commands_android_jni"

    filled-new-array {v2}, [Ljava/lang/String;

    move-result-object v2

    .line 27
    invoke-static {v2, v5}, Lqmt;->a([Ljava/lang/String;Lazo;)V

    const-string v2, "prompt_templates_android_jni"

    filled-new-array {v2}, [Ljava/lang/String;

    move-result-object v2

    .line 28
    invoke-static {v2, v5}, Lqmt;->a([Ljava/lang/String;Lazo;)V

    const-string v2, "bad_word_checker_jni"

    filled-new-array {v2}, [Ljava/lang/String;

    move-result-object v2

    .line 29
    invoke-static {v2, v5}, Lqmt;->a([Ljava/lang/String;Lazo;)V

    .line 30
    sput-object v0, Lcom/google/android/libraries/inputmethod/nativelib/NativeLibHelper;->b:Landroid/content/Context;

    .line 31
    invoke-static {v5}, Lwze;->i(Ljava/util/Map;)Lwze;

    move-result-object v2

    sput-object v2, Lcom/google/android/libraries/inputmethod/nativelib/NativeLibHelper;->c:Lwze;

    .line 32
    sget-boolean v2, Lskm;->b:Z

    xor-int/lit8 v5, v2, 0x1

    const/4 v6, 0x0

    if-nez v2, :cond_1

    const-string v2, "jni_signalinitializer"

    .line 33
    invoke-static {v2, v6}, Lcom/google/android/libraries/inputmethod/nativelib/NativeLibHelper;->c(Ljava/lang/String;Z)Z

    move-result v2

    if-eqz v2, :cond_1

    .line 34
    invoke-static {}, Lcom/google/android/apps/inputmethod/libs/nativeprofiler/ProfilingSignalUtils;->nativePreserveSignals()[I

    move-result-object v2

    if-nez v2, :cond_0

    .line 35
    sget-object v2, Lxed;->a:Lwyx;

    goto :goto_0

    .line 36
    :cond_0
    invoke-static {v2}, Lj$/util/DesugarArrays;->stream([I)Lj$/util/stream/IntStream;

    move-result-object v2

    invoke-interface {v2}, Lj$/util/stream/IntStream;->boxed()Lj$/util/stream/Stream;

    move-result-object v2

    .line 37
    sget-object v7, Lwwd;->a:Lj$/util/stream/Collector;

    .line 38
    invoke-interface {v2, v7}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    move-result-object v2

    check-cast v2, Lwyx;

    .line 39
    :goto_0
    const-string v7, "ProfilingSignalNotification.notifyPreservedSignals->NotificationCenter.notify"

    .line 40
    invoke-static {}, Lqpm;->c()Lqpm;

    move-result-object v8

    new-instance v9, Ling;

    invoke-direct {v9, v2}, Ling;-><init>(Lwyx;)V

    .line 41
    invoke-static {v7}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_5

    .line 42
    :try_start_2
    invoke-virtual {v8, v9}, Lqpm;->k(Lqph;)Z
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 43
    :try_start_3
    invoke-static {}, Landroid/os/Trace;->endSection()V

    goto :goto_1

    :catchall_0
    move-exception v0

    invoke-static {}, Landroid/os/Trace;->endSection()V

    throw v0

    :cond_1
    :goto_1
    iget-boolean v2, v0, Lnfm;->c:Z

    if-eqz v2, :cond_2

    .line 44
    invoke-direct {v0}, Leuw;->a()Leuv;

    move-result-object v2

    invoke-interface {v2}, Leuv;->aX()Ljava/util/concurrent/Executor;

    move-result-object v2

    goto :goto_2

    .line 45
    :cond_2
    sget-object v2, Lyav;->a:Lyav;

    .line 46
    :goto_2
    new-instance v7, Lkrp;

    const/4 v8, 0x1

    invoke-direct {v7, v0, v5, v8}, Lkrp;-><init>(Ljava/lang/Object;ZI)V

    .line 47
    invoke-interface {v2, v7}, Ljava/util/concurrent/Executor;->execute(Ljava/lang/Runnable;)V
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_5

    .line 48
    :try_start_4
    invoke-static {}, Landroid/os/Trace;->endSection()V
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_6

    :try_start_5
    const-class v2, Lqli;

    .line 49
    invoke-virtual {v0}, Landroid/content/Context;->getApplicationContext()Landroid/content/Context;

    move-result-object v5

    .line 50
    invoke-static {v5}, La;->A(Landroid/content/Context;)Landroid/app/Application;

    move-result-object v5

    .line 51
    invoke-static {v5, v2}, Laats;->a(Ljava/lang/Object;Ljava/lang/Class;)Ljava/lang/Object;

    move-result-object v2

    .line 52
    check-cast v2, Lqli;

    .line 53
    invoke-interface {v2}, Lqli;->aW()Ljava/util/Set;

    move-result-object v2
    :try_end_5
    .catch Ljava/lang/RuntimeException; {:try_start_5 .. :try_end_5} :catch_0
    .catchall {:try_start_5 .. :try_end_5} :catchall_6

    goto :goto_3

    .line 54
    :catch_0
    :try_start_6
    sget-object v2, Lxej;->a:Lxej;

    .line 55
    :goto_3
    iget-boolean v5, v0, Lnfm;->c:Z

    const/4 v7, 0x7

    const/4 v9, 0x3

    const/16 v12, 0x8

    const/4 v13, 0x4

    if-nez v5, :cond_a

    .line 56
    invoke-interface {v2}, Ljava/util/Collection;->iterator()Ljava/util/Iterator;

    move-result-object v5

    :goto_4
    invoke-interface {v5}, Ljava/util/Iterator;->hasNext()Z

    move-result v14

    if-eqz v14, :cond_a

    invoke-interface {v5}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v14

    check-cast v14, Lqkl;

    .line 57
    invoke-interface {v14, v0}, Lqkl;->getModuleDef(Landroid/content/Context;)Lqkv;

    move-result-object v14

    .line 58
    invoke-virtual {v14, v0}, Lqkv;->k(Landroid/content/Context;)Z

    move-result v15

    if-eqz v15, :cond_8

    const-class v15, Lokk;

    const/16 v16, 0x2

    .line 59
    iget-object v11, v14, Lqkv;->b:Ljava/lang/Class;

    invoke-virtual {v15, v11}, Ljava/lang/Class;->isAssignableFrom(Ljava/lang/Class;)Z

    move-result v15

    if-nez v15, :cond_7

    .line 60
    iget-object v15, v14, Lqkv;->d:Lwyx;

    invoke-virtual {v15}, Lwyx;->isEmpty()Z

    move-result v15
    :try_end_6
    .catchall {:try_start_6 .. :try_end_6} :catchall_6

    const/16 v17, 0x5

    const-string v10, "Module "

    if-eqz v15, :cond_6

    .line 61
    :try_start_7
    iget-object v14, v14, Lqkv;->e:Lqkq;

    if-eqz v14, :cond_8

    iget-object v15, v14, Lqkq;->d:Lxaf;

    .line 62
    sget-object v18, Lpmd;->a:Lqpc;

    sget-object v19, Lpmd;->b:Lqpc;

    sget-object v20, Lpmd;->c:Lqpc;

    sget-object v21, Lmvj;->a:Lqpc;

    sget-object v22, Lsmx;->a:Lqpc;

    sget-object v23, Lsmx;->b:Lqpc;

    move/from16 v25, v6

    new-array v6, v12, [Lqpc;

    sget-object v24, Lpiq;->c:Lqpc;

    aput-object v24, v6, v25

    sget-object v24, Lpiq;->d:Lqpc;

    aput-object v24, v6, v8

    sget-object v24, Lpiq;->b:Lqpc;

    aput-object v24, v6, v16

    sget-object v24, Lpiy;->a:Lpiy;

    aput-object v24, v6, v9

    sget-object v24, Lpmm;->a:Lqpc;

    aput-object v24, v6, v13

    sget-object v24, Lpmm;->b:Lqpc;

    aput-object v24, v6, v17

    sget-object v24, Lrjw;->a:Lqpc;

    const/16 v26, 0x6

    aput-object v24, v6, v26

    sget-object v24, Lrjw;->b:Lqpc;

    aput-object v24, v6, v7

    move-object/from16 v24, v6

    .line 63
    invoke-static/range {v18 .. v24}, Lxaf;->u(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;[Ljava/lang/Object;)Lxaf;

    move-result-object v6

    .line 64
    invoke-virtual {v15}, Lxaf;->isEmpty()Z

    move-result v18

    if-nez v18, :cond_3

    invoke-static {v15, v6}, Ljava/util/Collections;->disjoint(Ljava/util/Collection;Ljava/util/Collection;)Z

    move-result v6

    if-nez v6, :cond_3

    new-instance v0, Ljava/lang/IllegalArgumentException;

    const-string v1, " on non-main process shouldn\'t depend on any component tags related to the input method service."

    .line 65
    invoke-static {v11, v10, v1}, Ldkc;->d(Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    move-result-object v1

    .line 66
    invoke-direct {v0, v1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    throw v0

    :cond_3
    iget-object v6, v14, Lqkq;->k:Lwyx;

    .line 67
    invoke-virtual {v6}, Lwyx;->isEmpty()Z

    move-result v6

    if-eqz v6, :cond_5

    iget-object v6, v14, Lqkq;->l:Lwyx;

    .line 68
    invoke-virtual {v6}, Lwyx;->isEmpty()Z

    move-result v6

    if-eqz v6, :cond_5

    .line 69
    iget-object v6, v14, Lqkq;->n:Lwyx;

    .line 70
    invoke-virtual {v6}, Lwyx;->isEmpty()Z

    move-result v6

    if-eqz v6, :cond_4

    .line 71
    iget-object v6, v14, Lqkq;->p:Ljava/util/function/Predicate;

    if-eqz v6, :cond_9

    new-instance v0, Ljava/lang/IllegalArgumentException;

    const-string v1, " on non-main process shouldn\'t depend on accessory input mode."

    .line 72
    invoke-static {v11, v10, v1}, Ldkc;->d(Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    move-result-object v1

    .line 73
    invoke-direct {v0, v1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    throw v0

    .line 74
    :cond_4
    new-instance v0, Ljava/lang/IllegalArgumentException;

    const-string v1, " on non-main process shouldn\'t depend on keyboard modes."

    .line 75
    invoke-static {v11, v10, v1}, Ldkc;->d(Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    move-result-object v1

    .line 76
    invoke-direct {v0, v1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    throw v0

    .line 77
    :cond_5
    new-instance v0, Ljava/lang/IllegalArgumentException;

    const-string v1, " on non-main process shouldn\'t depend on keyboard rules."

    .line 78
    invoke-static {v11, v10, v1}, Ldkc;->d(Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    move-result-object v1

    .line 79
    invoke-direct {v0, v1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    throw v0

    .line 80
    :cond_6
    new-instance v0, Ljava/lang/IllegalArgumentException;

    const-string v1, " on non-main process shouldn\'t depend on keyboard types."

    .line 81
    invoke-static {v11, v10, v1}, Ldkc;->d(Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    move-result-object v1

    .line 82
    invoke-direct {v0, v1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    throw v0

    .line 83
    :cond_7
    new-instance v0, Ljava/lang/IllegalArgumentException;

    const-string v1, "Extension "

    const-string v2, " shouldn\'t run on non-main processes."

    .line 84
    invoke-static {v11, v1, v2}, Ldkc;->d(Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    move-result-object v1

    .line 85
    invoke-direct {v0, v1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    throw v0

    :cond_8
    move/from16 v25, v6

    :cond_9
    move/from16 v6, v25

    goto/16 :goto_4

    :cond_a
    move/from16 v25, v6

    const/16 v16, 0x2

    const/16 v17, 0x5

    .line 86
    invoke-static {v0}, Lcom/google/android/libraries/inputmethod/module/ModuleManager;->getInstance(Landroid/content/Context;)Lcom/google/android/libraries/inputmethod/module/ModuleManager;

    move-result-object v5

    const-string v6, "Expected in UI thread, but not."

    .line 87
    invoke-static {v6}, Lpjh;->aC(Ljava/lang/String;)V

    iget-object v6, v5, Lcom/google/android/libraries/inputmethod/module/ModuleManager;->e:Lxaf;
    :try_end_7
    .catchall {:try_start_7 .. :try_end_7} :catchall_6

    const-string v14, "ModuleManager.java"

    const-string v15, "com/google/android/libraries/inputmethod/module/ModuleManager"

    if-eqz v6, :cond_b

    :try_start_8
    sget-object v2, Lcom/google/android/libraries/inputmethod/module/ModuleManager;->a:Lxhg;

    invoke-virtual {v2}, Lxgw;->c()Lxhu;

    move-result-object v2

    .line 88
    check-cast v2, Lxhd;

    const-string v5, "initModules"

    const/16 v6, 0x102

    invoke-interface {v2, v15, v5, v6, v14}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    move-result-object v2

    check-cast v2, Lxhd;

    const-string v5, "%s"

    const-string v6, "initModules() is called after modules have been initialized. All modules should be initialized in a single call."

    invoke-interface {v2, v5, v6}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    move-object/from16 v33, v3

    move-object/from16 v34, v4

    goto/16 :goto_f

    .line 89
    :cond_b
    iget-object v6, v5, Lcom/google/android/libraries/inputmethod/module/ModuleManager;->c:Lqhw;

    .line 90
    sget-object v12, Lqlh;->a:Lqlh;

    invoke-interface {v6, v12}, Lqhw;->e(Lqif;)Lqib;

    move-result-object v12

    .line 91
    sget-object v9, Lxej;->a:Lxej;

    iput-object v9, v5, Lcom/google/android/libraries/inputmethod/module/ModuleManager;->e:Lxaf;

    new-instance v9, Ljava/util/HashMap;

    .line 92
    invoke-direct {v9}, Ljava/util/HashMap;-><init>()V

    new-instance v7, Lqkz;

    invoke-direct {v7, v9}, Lqkz;-><init>(Ljava/util/HashMap;)V

    new-instance v11, Lwza;

    .line 93
    invoke-direct {v11, v13}, Lwza;-><init>(I)V

    .line 94
    sget-boolean v27, Lnio;->b:Z

    const-wide v28, 0x7fffffffffffffffL

    if-eqz v27, :cond_c

    move-object/from16 v30, v9

    move-wide/from16 v8, v28

    goto :goto_5

    .line 95
    :cond_c
    iget-object v13, v5, Lcom/google/android/libraries/inputmethod/module/ModuleManager;->b:Landroid/app/Application;

    .line 96
    invoke-static {v13}, Lskm;->b(Landroid/content/Context;)J

    move-result-wide v18

    move-object/from16 v30, v9

    move-wide/from16 v8, v18

    .line 97
    :goto_5
    new-instance v13, Ljava/util/HashMap;

    .line 98
    invoke-direct {v13}, Ljava/util/HashMap;-><init>()V

    new-instance v10, Ljava/util/HashMap;

    .line 99
    invoke-direct {v10}, Ljava/util/HashMap;-><init>()V

    .line 100
    invoke-virtual {v5}, Lcom/google/android/libraries/inputmethod/module/ModuleManager;->g()V

    .line 101
    invoke-interface {v2}, Ljava/util/Collection;->iterator()Ljava/util/Iterator;

    move-result-object v2

    :goto_6
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    move-result v18

    if-eqz v18, :cond_18

    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v18

    move-object/from16 v31, v2

    move-object/from16 v2, v18

    check-cast v2, Lqkl;

    move-object/from16 v20, v6

    iget-object v6, v5, Lcom/google/android/libraries/inputmethod/module/ModuleManager;->b:Landroid/app/Application;

    move-object/from16 v32, v12

    .line 102
    invoke-interface {v2, v6}, Lqkl;->getModuleDef(Landroid/content/Context;)Lqkv;

    move-result-object v12

    .line 103
    invoke-virtual {v12, v6}, Lqkv;->k(Landroid/content/Context;)Z

    move-result v18
    :try_end_8
    .catchall {:try_start_8 .. :try_end_8} :catchall_6

    move-object/from16 v22, v2

    const-string v2, "isForbiddenByDeviceAndEnvironment"

    if-nez v18, :cond_d

    :try_start_9
    sget-object v6, Lcom/google/android/libraries/inputmethod/module/ModuleManager;->a:Lxhg;

    invoke-virtual {v6}, Lxgw;->b()Lxhu;

    move-result-object v6

    .line 104
    check-cast v6, Lxhd;

    move-object/from16 v33, v3

    const/16 v3, 0x158

    invoke-interface {v6, v15, v2, v3, v14}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    move-result-object v2

    check-cast v2, Lxhd;

    iget-object v3, v12, Lqkv;->b:Ljava/lang/Class;

    .line 105
    invoke-virtual {v3}, Ljava/lang/Class;->getSimpleName()Ljava/lang/String;

    move-result-object v3

    const-string v6, "%s is forbidden to run on current process"

    .line 106
    invoke-interface {v2, v6, v3}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    move-object/from16 v34, v4

    goto/16 :goto_c

    :cond_d
    move-object/from16 v33, v3

    .line 107
    iget-object v3, v12, Lqkv;->e:Lqkq;

    move-object/from16 v18, v6

    .line 108
    invoke-virtual {v12}, Lqkv;->b()I

    move-result v6

    move-object/from16 v34, v4

    sget v4, Landroid/os/Build$VERSION;->SDK_INT:I

    if-gt v6, v4, :cond_16

    .line 109
    invoke-virtual {v12}, Lqkv;->a()I

    move-result v4

    sget v6, Landroid/os/Build$VERSION;->SDK_INT:I

    if-lt v4, v6, :cond_16

    if-nez v27, :cond_f

    if-eqz v3, :cond_e

    .line 110
    iget-object v4, v3, Lqkq;->o:Ljava/util/function/Predicate;

    goto :goto_7

    .line 111
    :cond_e
    new-instance v4, Lncd;

    const/16 v6, 0xc

    invoke-direct {v4, v6}, Lncd;-><init>(I)V

    .line 112
    :goto_7
    sget-object v6, Landroid/os/Build;->MANUFACTURER:Ljava/lang/String;

    .line 113
    invoke-static {v4, v6}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/util/function/Predicate;Ljava/lang/Object;)Z

    move-result v4

    if-nez v4, :cond_f

    sget-object v3, Lcom/google/android/libraries/inputmethod/module/ModuleManager;->a:Lxhg;

    invoke-virtual {v3}, Lxgw;->b()Lxhu;

    move-result-object v3

    .line 114
    check-cast v3, Lxhd;

    const/16 v4, 0x16b

    invoke-interface {v3, v15, v2, v4, v14}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    move-result-object v2

    check-cast v2, Lxhd;

    iget-object v3, v12, Lqkv;->b:Ljava/lang/Class;

    invoke-virtual {v3}, Ljava/lang/Class;->getSimpleName()Ljava/lang/String;

    move-result-object v3

    const-string v4, "%s is forbidden by manufacturer"

    invoke-interface {v2, v4, v3}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    goto/16 :goto_c

    :cond_f
    if-eqz v3, :cond_10

    .line 115
    iget-wide v3, v3, Lqkq;->i:J

    const-wide/16 v35, 0x0

    cmp-long v6, v3, v35

    if-lez v6, :cond_10

    cmp-long v6, v3, v28

    if-gez v6, :cond_10

    cmp-long v3, v8, v3

    if-gez v3, :cond_10

    sget-object v3, Lcom/google/android/libraries/inputmethod/module/ModuleManager;->a:Lxhg;

    invoke-virtual {v3}, Lxgw;->b()Lxhu;

    move-result-object v3

    .line 116
    check-cast v3, Lxhd;

    const/16 v4, 0x16f

    invoke-interface {v3, v15, v2, v4, v14}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    move-result-object v2

    check-cast v2, Lxhd;

    iget-object v3, v12, Lqkv;->b:Ljava/lang/Class;

    .line 117
    invoke-virtual {v3}, Ljava/lang/Class;->getSimpleName()Ljava/lang/String;

    move-result-object v3

    const-string v4, "%s is forbidden by device ram size %d MB"

    .line 118
    invoke-interface {v2, v4, v3, v8, v9}, Lxhd;->H(Ljava/lang/String;Ljava/lang/Object;J)V

    goto/16 :goto_c

    .line 119
    :cond_10
    invoke-virtual/range {v18 .. v18}, Landroid/app/Application;->getApplicationContext()Landroid/content/Context;

    move-object/from16 v2, v18

    .line 120
    new-instance v18, Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;

    .line 121
    invoke-virtual {v2}, Landroid/app/Application;->getApplicationContext()Landroid/content/Context;

    move-result-object v19

    const/16 v23, 0x0

    move-object/from16 v21, v12

    invoke-direct/range {v18 .. v23}, Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;-><init>(Landroid/content/Context;Lqhw;Lqkv;Lqkl;Z)V

    move-object/from16 v2, v18

    move-object/from16 v3, v21

    new-instance v4, Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInitListener;

    .line 122
    invoke-direct {v4, v5, v2}, Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInitListener;-><init>(Lcom/google/android/libraries/inputmethod/module/ModuleManager;Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;)V

    iget-object v2, v2, Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;->moduleDef:Lqkv;

    .line 123
    iget-object v2, v2, Lqkv;->a:Ljava/lang/Class;

    invoke-virtual {v11, v2, v4}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 124
    invoke-static {v4, v7, v10}, Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInitListener;->-$$Nest$minitialize(Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInitListener;Lqla;Ljava/util/Map;)V

    .line 125
    iget-object v2, v3, Lqkv;->a:Ljava/lang/Class;

    iget-object v3, v3, Lqkv;->b:Ljava/lang/Class;

    .line 126
    sget v4, Lslw;->a:I

    new-instance v4, Ljava/util/HashSet;

    .line 127
    invoke-direct {v4}, Ljava/util/HashSet;-><init>()V

    .line 128
    invoke-virtual {v4, v3}, Ljava/util/HashSet;->add(Ljava/lang/Object;)Z

    new-instance v6, Ljava/util/ArrayDeque;

    .line 129
    invoke-direct {v6}, Ljava/util/ArrayDeque;-><init>()V

    .line 130
    invoke-virtual {v6, v3}, Ljava/util/ArrayDeque;->add(Ljava/lang/Object;)Z

    .line 131
    :goto_8
    invoke-virtual {v6}, Ljava/util/ArrayDeque;->isEmpty()Z

    move-result v3

    if-nez v3, :cond_15

    .line 132
    invoke-virtual {v6}, Ljava/util/ArrayDeque;->poll()Ljava/lang/Object;

    move-result-object v3

    check-cast v3, Ljava/lang/Class;

    if-eqz v3, :cond_14

    .line 133
    invoke-virtual {v3}, Ljava/lang/Class;->getSuperclass()Ljava/lang/Class;

    move-result-object v12

    if-eqz v12, :cond_11

    move-object/from16 v18, v3

    const-class v3, Ljava/lang/Object;

    .line 134
    invoke-virtual {v12, v3}, Ljava/lang/Object;->equals(Ljava/lang/Object;)Z

    move-result v3

    if-nez v3, :cond_12

    .line 135
    invoke-virtual {v4, v12}, Ljava/util/HashSet;->add(Ljava/lang/Object;)Z

    move-result v3

    if-eqz v3, :cond_12

    .line 136
    invoke-virtual {v6, v12}, Ljava/util/ArrayDeque;->add(Ljava/lang/Object;)Z

    goto :goto_9

    :cond_11
    move-object/from16 v18, v3

    .line 137
    :cond_12
    :goto_9
    invoke-virtual/range {v18 .. v18}, Ljava/lang/Class;->getInterfaces()[Ljava/lang/Class;

    move-result-object v3

    array-length v12, v3

    move-object/from16 v18, v3

    move/from16 v3, v25

    :goto_a
    if-ge v3, v12, :cond_14

    move/from16 v19, v3

    aget-object v3, v18, v19

    .line 138
    invoke-virtual {v4, v3}, Ljava/util/HashSet;->add(Ljava/lang/Object;)Z

    move-result v21

    if-eqz v21, :cond_13

    .line 139
    invoke-virtual {v6, v3}, Ljava/util/ArrayDeque;->add(Ljava/lang/Object;)Z

    :cond_13
    add-int/lit8 v3, v19, 0x1

    goto :goto_a

    :cond_14
    goto :goto_8

    .line 140
    :cond_15
    invoke-interface {v4}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    move-result-object v3

    :goto_b
    invoke-interface {v3}, Ljava/util/Iterator;->hasNext()Z

    move-result v4

    if-eqz v4, :cond_17

    invoke-interface {v3}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v4

    check-cast v4, Ljava/lang/Class;

    new-instance v6, Ljjr;

    const/16 v12, 0xe

    invoke-direct {v6, v12}, Ljjr;-><init>(I)V

    .line 141
    invoke-static {v13, v4, v6}, Lj$/util/Map$-EL;->computeIfAbsent(Ljava/util/Map;Ljava/lang/Object;Ljava/util/function/Function;)Ljava/lang/Object;

    move-result-object v4

    check-cast v4, Lxad;

    .line 142
    invoke-virtual {v4, v2}, Lxad;->h(Ljava/lang/Object;)V

    goto :goto_b

    :cond_16
    move-object v3, v12

    .line 143
    sget-object v4, Lcom/google/android/libraries/inputmethod/module/ModuleManager;->a:Lxhg;

    invoke-virtual {v4}, Lxgw;->d()Lxhu;

    move-result-object v4

    .line 144
    check-cast v4, Lxhd;

    const/16 v6, 0x162

    invoke-interface {v4, v15, v2, v6, v14}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    move-result-object v2

    move-object/from16 v35, v2

    check-cast v35, Lxhd;

    iget-object v2, v3, Lqkv;->b:Ljava/lang/Class;

    .line 145
    invoke-virtual {v2}, Ljava/lang/Class;->getSimpleName()Ljava/lang/String;

    move-result-object v37

    .line 146
    invoke-virtual {v3}, Lqkv;->b()I

    move-result v2

    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    move-result-object v38

    .line 147
    invoke-virtual {v3}, Lqkv;->a()I

    move-result v2

    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    move-result-object v39

    sget v2, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 148
    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    move-result-object v40

    const-string v36, "%s is forbidden by min_api_level (%d) or max_api_level (%d): %d"

    .line 149
    invoke-interface/range {v35 .. v40}, Lxhd;->P(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)V

    :cond_17
    :goto_c
    move-object/from16 v6, v20

    move-object/from16 v2, v31

    move-object/from16 v12, v32

    move-object/from16 v3, v33

    move-object/from16 v4, v34

    goto/16 :goto_6

    :cond_18
    move-object/from16 v33, v3

    move-object/from16 v34, v4

    move-object/from16 v32, v12

    const/4 v2, 0x1

    .line 150
    invoke-virtual {v11, v2}, Lwza;->f(Z)Lwze;

    move-result-object v3

    iput-object v3, v5, Lcom/google/android/libraries/inputmethod/module/ModuleManager;->d:Lwze;

    new-instance v2, Lwza;

    const/4 v3, 0x4

    .line 151
    invoke-direct {v2, v3}, Lwza;-><init>(I)V

    new-instance v3, Liqn;

    const/16 v4, 0xb

    invoke-direct {v3, v2, v4}, Liqn;-><init>(Ljava/lang/Object;I)V

    .line 152
    invoke-static {v13, v3}, Lj$/util/Map$-EL;->forEach(Ljava/util/Map;Ljava/util/function/BiConsumer;)V

    const/4 v13, 0x1

    .line 153
    invoke-virtual {v2, v13}, Lwza;->f(Z)Lwze;

    move-result-object v2

    iput-object v2, v5, Lcom/google/android/libraries/inputmethod/module/ModuleManager;->f:Lwze;

    new-instance v2, Lwza;

    const/4 v3, 0x4

    .line 154
    invoke-direct {v2, v3}, Lwza;-><init>(I)V

    new-instance v3, Ljub;

    const/4 v4, 0x7

    invoke-direct {v3, v2, v4}, Ljub;-><init>(Ljava/lang/Object;I)V

    .line 155
    invoke-static {v10, v3}, Lj$/util/Map$-EL;->forEach(Ljava/util/Map;Ljava/util/function/BiConsumer;)V

    const/4 v13, 0x1

    .line 156
    invoke-virtual {v2, v13}, Lwza;->f(Z)Lwze;

    move-result-object v2

    iput-object v2, v5, Lcom/google/android/libraries/inputmethod/module/ModuleManager;->g:Lwze;

    .line 157
    invoke-virtual/range {v30 .. v30}, Ljava/util/HashMap;->isEmpty()Z

    move-result v2

    if-nez v2, :cond_1c

    new-instance v2, Lxad;

    .line 158
    invoke-direct {v2}, Lxad;-><init>()V

    .line 159
    invoke-virtual/range {v30 .. v30}, Ljava/util/HashMap;->values()Ljava/util/Collection;

    move-result-object v3

    invoke-interface {v3}, Ljava/util/Collection;->iterator()Ljava/util/Iterator;

    move-result-object v3

    :goto_d
    invoke-interface {v3}, Ljava/util/Iterator;->hasNext()Z

    move-result v4

    if-eqz v4, :cond_1b

    invoke-interface {v3}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v4

    check-cast v4, Lrig;

    .line 160
    iget-object v6, v4, Lrig;->b:Ljava/lang/Object;

    check-cast v6, Lxad;

    invoke-virtual {v6}, Lxad;->g()Lxaf;

    move-result-object v6

    new-instance v7, Lqiz;

    const/4 v8, 0x3

    invoke-direct {v7, v5, v6, v8}, Lqiz;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    new-instance v9, Lqiz;

    const/4 v10, 0x4

    invoke-direct {v9, v5, v6, v10}, Lqiz;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 161
    iget-object v4, v4, Lrig;->c:Ljava/lang/Object;

    sget-object v6, Lqpg;->a:Ljava/util/Map;

    .line 162
    invoke-interface {v4}, Ljava/util/Collection;->isEmpty()Z

    move-result v6

    if-nez v6, :cond_1a

    .line 163
    invoke-interface {v4}, Ljava/util/Collection;->size()I

    move-result v6

    const/4 v13, 0x1

    if-ne v6, v13, :cond_19

    .line 164
    invoke-interface {v4}, Ljava/util/Collection;->iterator()Ljava/util/Iterator;

    move-result-object v4

    invoke-interface {v4}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v4

    check-cast v4, Lqpc;

    new-instance v6, Lqpf;

    .line 165
    invoke-virtual {v4}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    move-result-object v4

    move/from16 v10, v25

    invoke-direct {v6, v10, v7, v9, v4}, Lqpf;-><init>(ZLjava/lang/Runnable;Ljava/lang/Runnable;Ljava/lang/Class;)V

    goto :goto_e

    .line 166
    :cond_19
    new-instance v6, Lqpe;

    const/4 v10, 0x0

    .line 167
    invoke-direct {v6, v10, v7, v9, v4}, Lqpe;-><init>(ZLjava/lang/Runnable;Ljava/lang/Runnable;Ljava/util/Collection;)V

    .line 168
    :goto_e
    invoke-virtual {v2, v6}, Lxad;->h(Ljava/lang/Object;)V

    .line 169
    sget-object v4, Lnqi;->a:Lnqi;

    .line 170
    invoke-virtual {v6, v4}, Lqpd;->f(Ljava/util/concurrent/Executor;)V

    const/16 v25, 0x0

    goto :goto_d

    .line 171
    :cond_1a
    new-instance v0, Ljava/lang/IllegalArgumentException;

    const-string v1, "tagObjects is empty"

    .line 172
    invoke-direct {v0, v1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    throw v0

    .line 173
    :cond_1b
    invoke-virtual {v2}, Lxad;->g()Lxaf;

    move-result-object v2

    iput-object v2, v5, Lcom/google/android/libraries/inputmethod/module/ModuleManager;->e:Lxaf;

    .line 174
    :cond_1c
    invoke-virtual {v5}, Lcom/google/android/libraries/inputmethod/module/ModuleManager;->i()V

    .line 175
    invoke-interface/range {v32 .. v32}, Lqib;->b()V

    .line 176
    :goto_f
    sget-object v2, Lexz;->a:Lacth;

    .line 177
    invoke-interface {v2}, Lacth;->a()Ljava/lang/Object;

    move-result-object v2

    const-string v3, "getValue(...)"

    invoke-static {v2, v3}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    check-cast v2, Lwze;

    const-string v3, "CanonicalLocaleMapNotification.notify->NotificationCenter.notify"

    .line 178
    invoke-static {}, Lqpm;->c()Lqpm;

    move-result-object v4

    new-instance v5, Lphd;

    invoke-direct {v5, v2}, Lphd;-><init>(Lwze;)V

    .line 179
    invoke-static {v3}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V
    :try_end_9
    .catchall {:try_start_9 .. :try_end_9} :catchall_6

    .line 180
    :try_start_a
    invoke-virtual {v4, v5}, Lqpm;->k(Lqph;)Z
    :try_end_a
    .catchall {:try_start_a .. :try_end_a} :catchall_4

    .line 181
    :try_start_b
    invoke-static {}, Landroid/os/Trace;->endSection()V

    iget-boolean v2, v0, Lnfm;->c:Z

    const/4 v3, 0x0

    if-eqz v2, :cond_29

    sget-object v2, Lneg;->a:Lneg;

    sput-object v2, Lnds;->a:Lndt;

    new-instance v2, Lnxp;

    const/4 v13, 0x1

    invoke-direct {v2, v13}, Lnxp;-><init>(I)V

    sput-object v2, Lnxq;->a:Lnxr;

    .line 182
    invoke-virtual {v0}, Leuw;->getApplicationContext()Landroid/content/Context;

    move-result-object v5

    .line 183
    invoke-direct {v0}, Leuw;->a()Leuv;

    move-result-object v2

    .line 184
    invoke-interface {v2}, Leuv;->aX()Ljava/util/concurrent/Executor;

    move-result-object v2

    new-instance v4, Lmi;

    const/16 v6, 0x8

    invoke-direct {v4, v5, v6}, Lmi;-><init>(Ljava/lang/Object;I)V

    .line 185
    invoke-interface {v2, v4}, Ljava/util/concurrent/Executor;->execute(Ljava/lang/Runnable;)V

    .line 186
    invoke-static {v0}, Lqte;->e(Landroid/content/Context;)Lqte;

    move-result-object v2

    const-string v4, "android.permission.READ_CONTACTS"

    filled-new-array {v4}, [Ljava/lang/String;

    move-result-object v4

    const v6, 0x7f1409a2

    const v7, 0x7f050087

    const v8, 0x7f140bd8

    .line 187
    invoke-virtual {v2, v6, v7, v8, v4}, Lqte;->h(III[Ljava/lang/String;)V

    const v2, 0x7f030084

    .line 188
    sput v2, Lskw;->c:I

    .line 189
    invoke-static {v5}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    move-result-object v2

    const/4 v10, 0x0

    .line 190
    invoke-virtual {v2, v1, v10, v10}, Lqzm;->am(Ljava/lang/String;ZZ)Z

    move-result v4

    if-nez v4, :cond_22

    const/4 v13, 0x1

    .line 191
    invoke-virtual {v2, v1, v13}, Lcgm;->f(Ljava/lang/String;Z)V

    const v1, 0x7f140900

    move-object/from16 v4, v34

    .line 192
    invoke-virtual {v2, v1, v4}, Lcgm;->o(ILjava/lang/String;)Ljava/lang/String;

    move-result-object v1

    const-string v6, "pinyin_standard_yale"

    .line 193
    invoke-virtual {v1, v6}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z

    move-result v6
    :try_end_b
    .catchall {:try_start_b .. :try_end_b} :catchall_6

    const-string v7, "zh-HK:qwerty"

    if-eqz v6, :cond_1d

    :try_start_c
    const-string v1, "zh-HK:qwerty-yale"

    goto :goto_10

    .line 194
    :cond_1d
    const-string v6, "pinyin_standard_cantonese_pinyin"

    .line 195
    invoke-virtual {v1, v6}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z

    move-result v1

    if-eqz v1, :cond_1e

    const-string v1, "zh-HK:qwerty-cantonese"

    goto :goto_10

    :cond_1e
    move-object v1, v7

    :goto_10
    const v6, 0x7f140918

    .line 196
    invoke-virtual {v2, v6, v4}, Lcgm;->o(ILjava/lang/String;)Ljava/lang/String;

    move-result-object v8

    .line 197
    invoke-virtual {v8, v7}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v8

    if-eqz v8, :cond_1f

    .line 198
    invoke-virtual {v2, v6, v1}, Lcgm;->t(ILjava/lang/String;)V

    :cond_1f
    const v6, 0x7f14097b

    .line 199
    invoke-virtual {v2, v6, v4}, Lcgm;->o(ILjava/lang/String;)Ljava/lang/String;

    move-result-object v4

    .line 200
    invoke-virtual {v4, v7}, Ljava/lang/String;->endsWith(Ljava/lang/String;)Z

    move-result v6

    if-eqz v6, :cond_20

    .line 201
    invoke-virtual {v4, v7, v1}, Ljava/lang/String;->replace(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Ljava/lang/String;

    move-result-object v4

    goto :goto_11

    .line 202
    :cond_20
    const-string v6, "zh-HK:qwerty;"

    .line 203
    invoke-virtual {v4, v6}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z

    move-result v6

    if-eqz v6, :cond_21

    const-string v6, ";"

    invoke-virtual {v1, v6}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v1

    const-string v6, "zh-HK:qwerty;"

    .line 204
    invoke-virtual {v4, v6, v1}, Ljava/lang/String;->replace(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Ljava/lang/String;

    move-result-object v4

    :cond_21
    :goto_11
    const v1, 0x7f14097b

    .line 205
    invoke-virtual {v2, v1, v4}, Lcgm;->t(ILjava/lang/String;)V

    :cond_22
    const-string v1, "LatinApp.initializeInputMethodEntryManager"

    .line 206
    invoke-static {v1}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V
    :try_end_c
    .catchall {:try_start_c .. :try_end_c} :catchall_6

    .line 207
    :try_start_d
    invoke-static {v5}, Lpiq;->F(Landroid/content/Context;)Lpiq;

    move-result-object v1

    new-instance v2, Ljcv;

    new-instance v4, Lskr;

    .line 208
    invoke-direct {v4, v5}, Lskr;-><init>(Landroid/content/Context;)V

    invoke-direct {v2, v5, v4}, Ljcv;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    iput-object v2, v1, Lpiq;->Y:Ljcv;

    new-instance v6, Lcom/google/android/libraries/inputmethod/metadata/ImeSource$Xml;

    const v2, 0x7f170060

    .line 209
    invoke-direct {v6, v2}, Lcom/google/android/libraries/inputmethod/metadata/ImeSource$Xml;-><init>(I)V

    new-instance v7, Lcom/google/android/libraries/inputmethod/metadata/ImeSource$Xml;

    const v2, 0x7f17033e

    .line 210
    invoke-direct {v7, v2}, Lcom/google/android/libraries/inputmethod/metadata/ImeSource$Xml;-><init>(I)V

    new-instance v8, Lcom/google/android/libraries/inputmethod/metadata/ImeSource$Xml;

    const v2, 0x7f17017f

    .line 211
    invoke-direct {v8, v2}, Lcom/google/android/libraries/inputmethod/metadata/ImeSource$Xml;-><init>(I)V

    new-instance v9, Lcom/google/android/libraries/inputmethod/metadata/ImeSource$Xml;

    const v2, 0x7f170463

    .line 212
    invoke-direct {v9, v2}, Lcom/google/android/libraries/inputmethod/metadata/ImeSource$Xml;-><init>(I)V

    new-instance v10, Lcom/google/android/libraries/inputmethod/metadata/ImeSource$Xml;

    const v2, 0x7f17014a

    .line 213
    invoke-direct {v10, v2}, Lcom/google/android/libraries/inputmethod/metadata/ImeSource$Xml;-><init>(I)V

    .line 214
    new-instance v4, Lphj;

    sget-object v2, Lqge;->b:Lqge;

    .line 215
    invoke-static {v2}, Ljava/util/Collections;->singletonList(Ljava/lang/Object;)Ljava/util/List;

    move-result-object v11

    invoke-direct/range {v4 .. v11}, Lphj;-><init>(Landroid/content/Context;Lqev;Lqev;Lqev;Lqev;Lqev;Ljava/util/List;)V

    const-string v2, "InputMethodEntryManager.java"

    iget-boolean v6, v1, Lpiq;->t:Z

    if-eqz v6, :cond_23

    sget-object v6, Lpiq;->a:Lxhg;

    .line 216
    sget-object v7, Lood;->a:Lood;

    invoke-virtual {v6, v7}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    move-result-object v6

    const-string v7, "com/google/android/libraries/inputmethod/inputmethodentry/InputMethodEntryManager"

    const-string v8, "setAdditionalImeDefsProvider"

    const/16 v9, 0x5cf

    invoke-interface {v6, v7, v8, v9, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    move-result-object v2

    check-cast v2, Lxhd;

    const-string v6, "setAdditionalImeDefsProvider: the entry manager has already been initialized."

    invoke-interface {v2, v6}, Lxhd;->t(Ljava/lang/String;)V

    :cond_23
    iget-object v2, v1, Lpiq;->R:Lphc;

    iput-object v4, v2, Lphc;->e:Lphp;

    .line 217
    new-instance v2, Lrrn;

    invoke-direct {v2}, Ljava/lang/Object;-><init>()V

    new-instance v4, Lrrd;

    .line 218
    invoke-direct {v4}, Lrrd;-><init>()V

    .line 219
    new-instance v6, Lnxw;

    new-instance v7, Lrsn;

    new-instance v8, Lrry;

    invoke-direct {v8, v4}, Lrry;-><init>(Lrrd;)V

    .line 220
    invoke-direct {v7, v2, v8}, Lrsn;-><init>(Lrrt;Lrrz;)V

    invoke-direct {v6, v5, v4, v7}, Lnxw;-><init>(Landroid/content/Context;Lrrd;Lnxx;)V

    iget-boolean v2, v1, Lpiq;->t:Z

    if-nez v2, :cond_28

    .line 221
    iput-object v6, v1, Lpiq;->x:Lnxw;

    new-instance v2, Llhc;

    .line 222
    invoke-direct {v2, v3, v3}, Llhc;-><init>([B[C)V

    iput-object v2, v1, Lpiq;->Z:Llhc;

    iput-object v3, v1, Lpiq;->X:Lvpd;

    new-instance v4, Lexz;

    .line 223
    invoke-direct {v4, v5}, Lexz;-><init>(Landroid/content/Context;)V

    new-instance v6, Lqxu;

    const/4 v13, 0x1

    invoke-direct {v6, v5, v2, v13}, Lqxu;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    const-string v2, "InputMethodEntryManager.java"

    const-string v7, "InputMethodEntryManager.initialize"

    .line 224
    invoke-static {v7}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V
    :try_end_d
    .catchall {:try_start_d .. :try_end_d} :catchall_3

    :try_start_e
    iget-boolean v7, v1, Lpiq;->t:Z

    if-eqz v7, :cond_24

    sget-object v7, Lpiq;->a:Lxhg;

    .line 225
    sget-object v8, Lood;->a:Lood;

    invoke-virtual {v7, v8}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    move-result-object v7

    const-string v8, "com/google/android/libraries/inputmethod/inputmethodentry/InputMethodEntryManager"

    const/16 v9, 0x203

    move-object/from16 v10, v33

    invoke-interface {v7, v8, v10, v9, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    move-result-object v2

    check-cast v2, Lxhd;

    const-string v7, "initialize: the entry manager has already been initialized."

    invoke-interface {v2, v7}, Lxhd;->t(Ljava/lang/String;)V

    :cond_24
    const/4 v13, 0x1

    iput-boolean v13, v1, Lpiq;->t:Z

    iget-object v2, v1, Lpiq;->x:Lnxw;

    new-instance v7, Lacjv;

    invoke-direct {v7, v1}, Lacjv;-><init>(Ljava/lang/Object;)V

    iput-object v7, v2, Lnxw;->f:Lacjv;

    iget-object v2, v1, Lpiq;->n:Lpid;

    .line 226
    invoke-virtual {v2}, Lpid;->f()V

    .line 227
    sget-object v2, Lobw;->b:Lobw;

    invoke-virtual {v2, v1}, Lobw;->a(Lobz;)V

    iget-object v2, v1, Lpiq;->s:Lnhp;

    .line 228
    sget-object v7, Lnqi;->b:Lnqi;

    .line 229
    invoke-virtual {v2, v7}, Lnhp;->d(Ljava/util/concurrent/Executor;)V

    iget-object v2, v1, Lpiq;->W:Luci;

    iget-object v8, v1, Lpiq;->k:Landroid/content/Context;

    .line 230
    new-instance v7, Ltue;

    invoke-direct {v7}, Ltue;-><init>()V

    invoke-virtual {v2, v7}, Luci;->b(Ltuj;)V

    .line 231
    new-instance v7, Ltug;

    invoke-direct {v7}, Ltug;-><init>()V

    invoke-virtual {v2, v7}, Luci;->b(Ltuj;)V

    new-instance v7, Ltut;

    .line 232
    invoke-direct {v7}, Ltut;-><init>()V

    invoke-virtual {v2, v7}, Luci;->b(Ltuj;)V

    new-instance v7, Ltuv;

    .line 233
    invoke-direct {v7}, Ltuv;-><init>()V

    invoke-virtual {v2, v7}, Luci;->b(Ltuj;)V

    new-instance v7, Ltuq;

    .line 234
    invoke-direct {v7, v8}, Ltuq;-><init>(Landroid/content/Context;)V

    invoke-virtual {v2, v7}, Luci;->b(Ltuj;)V

    new-instance v7, Ltuc;

    const v9, 0x7f140d6f

    const/4 v10, 0x0

    .line 235
    invoke-direct {v7, v8, v9, v10}, Ltuc;-><init>(Landroid/content/Context;IZ)V

    invoke-virtual {v2, v7}, Luci;->b(Ltuj;)V

    new-instance v7, Ltuc;

    const v9, 0x7f140d71

    .line 236
    invoke-direct {v7, v8, v9, v10}, Ltuc;-><init>(Landroid/content/Context;IZ)V

    invoke-virtual {v2, v7}, Luci;->b(Ltuj;)V

    new-instance v7, Ltuc;

    const v9, 0x7f140d77

    const/4 v13, 0x1

    .line 237
    invoke-direct {v7, v8, v9, v13}, Ltuc;-><init>(Landroid/content/Context;IZ)V

    invoke-virtual {v2, v7}, Luci;->b(Ltuj;)V

    new-instance v31, Ltvb;

    .line 238
    invoke-static {v8}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    move-result-object v34

    const/16 v36, 0x1

    const/16 v37, 0x0

    const v33, 0x7f14096b

    move/from16 v35, v33

    move-object/from16 v32, v8

    invoke-direct/range {v31 .. v37}, Ltvb;-><init>(Landroid/content/Context;ILqzm;II[B)V

    move-object/from16 v11, v31

    new-instance v31, Ltvb;

    .line 239
    invoke-static/range {v32 .. v32}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    move-result-object v34

    const/16 v36, 0x1

    const/16 v37, 0x0

    const v33, 0x7f14095c

    move/from16 v35, v33

    invoke-direct/range {v31 .. v37}, Ltvb;-><init>(Landroid/content/Context;ILqzm;II[B)V

    new-instance v7, Ltua;

    new-instance v10, Lfdu;

    const/4 v8, 0x4

    invoke-direct {v10, v8}, Lfdu;-><init>(I)V

    const v9, 0x7f140d76

    move-object/from16 v12, v31

    move-object/from16 v8, v32

    .line 240
    invoke-direct/range {v7 .. v12}, Ltua;-><init>(Landroid/content/Context;ILjava/util/function/BiFunction;Ltuj;Ltuj;)V

    invoke-virtual {v2, v7}, Luci;->b(Ltuj;)V

    new-instance v11, Lttx;

    const v7, 0x7f140869

    const/4 v10, 0x0

    .line 241
    invoke-direct {v11, v8, v7, v10}, Lttx;-><init>(Landroid/content/Context;II)V

    new-instance v31, Ltvb;

    .line 242
    invoke-static {v8}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    move-result-object v34

    const/16 v36, 0x1

    const/16 v37, 0x0

    const v33, 0x7f14095d

    move/from16 v35, v33

    move-object/from16 v32, v8

    invoke-direct/range {v31 .. v37}, Ltvb;-><init>(Landroid/content/Context;ILqzm;II[B)V

    new-instance v7, Ltua;

    new-instance v10, Lfdu;

    move/from16 v8, v17

    invoke-direct {v10, v8}, Lfdu;-><init>(I)V

    const v9, 0x7f14095d

    move-object/from16 v12, v31

    move-object/from16 v8, v32

    .line 243
    invoke-direct/range {v7 .. v12}, Ltua;-><init>(Landroid/content/Context;ILjava/util/function/BiFunction;Ltuj;Ltuj;)V

    invoke-virtual {v2, v7}, Luci;->b(Ltuj;)V

    .line 244
    invoke-static {v6, v2}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/util/function/Consumer;Ljava/lang/Object;)V

    .line 245
    invoke-virtual/range {v32 .. v32}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    move-result-object v2

    const v6, 0x7f030021

    invoke-virtual {v2, v6}, Landroid/content/res/Resources;->obtainTypedArray(I)Landroid/content/res/TypedArray;

    move-result-object v2
    :try_end_e
    .catchall {:try_start_e .. :try_end_e} :catchall_2

    .line 246
    :try_start_f
    invoke-virtual {v2}, Landroid/content/res/TypedArray;->length()I

    move-result v6

    const/4 v10, 0x0

    :goto_12
    if-ge v10, v6, :cond_25

    .line 247
    invoke-virtual {v2, v10}, Landroid/content/res/TypedArray;->getString(I)Ljava/lang/String;

    move-result-object v7

    add-int/lit8 v8, v10, 0x1

    const/4 v9, 0x0

    .line 248
    invoke-virtual {v2, v8, v9}, Landroid/content/res/TypedArray;->getResourceId(II)I

    move-result v8

    iget-object v9, v1, Lpiq;->h:Lazo;

    .line 249
    invoke-static {v8}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    move-result-object v8

    invoke-virtual {v9, v7, v8}, Lbar;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    :try_end_f
    .catchall {:try_start_f .. :try_end_f} :catchall_1

    add-int/lit8 v10, v10, 0x2

    goto :goto_12

    .line 250
    :cond_25
    :try_start_10
    invoke-virtual {v2}, Landroid/content/res/TypedArray;->recycle()V

    iget-object v2, v1, Lpiq;->j:Lphk;

    .line 251
    invoke-virtual {v2}, Lphk;->a()V

    new-instance v2, Lfga;

    const/16 v6, 0x8

    invoke-direct {v2, v1, v6}, Lfga;-><init>(Ljava/lang/Object;I)V

    iput-object v2, v1, Lpiq;->S:Lomf;

    sget-object v2, Lphk;->a:Lomh;

    iget-object v6, v1, Lpiq;->S:Lomf;

    .line 252
    invoke-interface {v2, v6}, Lomh;->i(Lomf;)V

    .line 253
    sget-object v2, Lpie;->d:Lomh;

    .line 254
    invoke-interface {v2}, Lomh;->g()Ljava/lang/Object;

    move-result-object v6

    check-cast v6, Ljava/lang/String;

    .line 255
    invoke-static {v6}, Lpiq;->L(Ljava/lang/String;)Lxaf;

    move-result-object v6

    iput-object v6, v1, Lpiq;->T:Lxaf;

    new-instance v6, Lfga;

    const/16 v7, 0x9

    invoke-direct {v6, v1, v7}, Lfga;-><init>(Ljava/lang/Object;I)V

    iput-object v6, v1, Lpiq;->U:Lomf;

    iget-object v6, v1, Lpiq;->U:Lomf;

    .line 256
    invoke-interface {v2, v6}, Lomh;->i(Lomf;)V

    sget-object v2, Lpiq;->f:Lyce;

    .line 257
    invoke-static {}, Lnqa;->a()Lnqa;

    move-result-object v2

    iget-object v2, v2, Lnqa;->b:Lycf;

    sget-object v6, Lpiq;->d:Lqpc;

    .line 258
    invoke-static {v6}, Lqpg;->h(Lqpc;)Z

    new-instance v6, Lcyj;

    const/16 v7, 0xe

    invoke-direct {v6, v4, v7}, Lcyj;-><init>(Ljava/lang/Object;I)V

    .line 259
    invoke-interface {v2, v6}, Lyce;->hW(Ljava/util/concurrent/Callable;)Lycb;

    move-result-object v4

    iget-object v6, v1, Lpiq;->F:Ljava/util/concurrent/atomic/AtomicReference;

    .line 260
    invoke-virtual {v6, v4}, Ljava/util/concurrent/atomic/AtomicReference;->set(Ljava/lang/Object;)V

    new-instance v6, Lfzc;

    const/16 v7, 0xb

    .line 261
    invoke-direct {v6, v1, v7}, Lfzc;-><init>(Lpiq;I)V

    new-instance v7, Lybp;

    invoke-direct {v7, v4, v6}, Lybp;-><init>(Lycb;Lybn;)V

    .line 262
    invoke-interface {v4, v7, v2}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    iget-object v2, v1, Lpiq;->R:Lphc;

    sget-object v4, Lpiq;->f:Lyce;

    .line 263
    invoke-static {}, Lnqa;->a()Lnqa;

    move-result-object v4

    iget-object v4, v4, Lnqa;->b:Lycf;

    iget-object v6, v2, Lphc;->e:Lphp;

    if-eqz v6, :cond_26

    iget-object v6, v2, Lphc;->e:Lphp;

    iget-object v7, v2, Lphc;->c:Landroid/content/Context;

    new-instance v8, Ltuy;

    .line 264
    invoke-direct {v8, v7}, Ltuy;-><init>(Landroid/content/Context;)V

    .line 265
    invoke-static {}, Loap;->a()Loam;

    move-result-object v7

    .line 266
    new-instance v9, Ltva;

    const-string v10, "device"

    sget-object v11, Ltue;->a:Lwze;

    iget-object v12, v7, Loam;->j:Ljava/lang/String;

    .line 267
    invoke-virtual {v11, v7, v12}, Lwze;->getOrDefault(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    move-result-object v11

    check-cast v11, Ljava/lang/String;

    invoke-direct {v9, v10, v11}, Ltva;-><init>(Ljava/lang/String;Ljava/lang/String;)V

    .line 268
    invoke-virtual {v8, v9}, Ltuy;->b(Ltuh;)V

    new-instance v9, Ltva;

    const-string v10, "device_size"

    sget-object v11, Ltug;->a:Lwze;

    const-string v12, "default"

    .line 269
    invoke-virtual {v11, v7, v12}, Lwze;->getOrDefault(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    move-result-object v7

    check-cast v7, Ljava/lang/String;

    invoke-direct {v9, v10, v7}, Ltva;-><init>(Ljava/lang/String;Ljava/lang/String;)V

    .line 270
    invoke-virtual {v8, v9}, Ltuy;->b(Ltuh;)V

    new-instance v7, Ltva;

    const-string v9, "orientation"

    .line 271
    invoke-static {}, Lriw;->c()Landroid/content/res/Configuration;

    move-result-object v10

    invoke-static {v10}, Ltut;->g(Landroid/content/res/Configuration;)Ljava/lang/String;

    move-result-object v10

    invoke-direct {v7, v9, v10}, Ltva;-><init>(Ljava/lang/String;Ljava/lang/String;)V

    .line 272
    invoke-virtual {v8, v7}, Ltuy;->b(Ltuh;)V

    new-instance v7, Ltva;

    const-string v9, "physical_keyboard"

    .line 273
    invoke-static {}, Lriw;->c()Landroid/content/res/Configuration;

    move-result-object v10

    invoke-static {v10}, Ltuv;->g(Landroid/content/res/Configuration;)Ljava/lang/String;

    move-result-object v10

    invoke-direct {v7, v9, v10}, Ltva;-><init>(Ljava/lang/String;Ljava/lang/String;)V

    .line 274
    invoke-virtual {v8, v7}, Ltuy;->b(Ltuh;)V

    .line 275
    invoke-virtual {v8}, Ltuy;->f()Lysr;

    move-result-object v7

    new-instance v8, Lgbc;

    const/4 v9, 0x5

    invoke-direct {v8, v6, v7, v9}, Lgbc;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 276
    invoke-interface {v4, v8}, Lyce;->hW(Ljava/util/concurrent/Callable;)Lycb;

    move-result-object v4

    iget-object v6, v2, Lphc;->d:Ljava/util/concurrent/atomic/AtomicReference;

    .line 277
    invoke-virtual {v6, v4}, Ljava/util/concurrent/atomic/AtomicReference;->set(Ljava/lang/Object;)V

    new-instance v6, Lfzc;

    const/16 v7, 0xa

    .line 278
    invoke-direct {v6, v2, v7}, Lfzc;-><init>(Lphc;I)V

    sget-object v2, Lnqi;->a:Lnqi;

    new-instance v7, Lybp;

    invoke-direct {v7, v4, v6}, Lybp;-><init>(Lycb;Lybn;)V

    .line 279
    invoke-interface {v4, v7, v2}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    goto :goto_13

    .line 280
    :cond_26
    sget-object v4, Lxed;->a:Lwyx;

    .line 281
    invoke-virtual {v2, v4}, Lphc;->e(Lwyx;)V

    .line 282
    :goto_13
    invoke-static {}, Lskh;->a()Z

    move-result v2

    if-nez v2, :cond_27

    .line 283
    invoke-virtual {v1}, Lpiq;->V()V

    :cond_27
    new-instance v2, Lnuc;

    const/16 v6, 0xc

    invoke-direct {v2, v1, v6}, Lnuc;-><init>(Ljava/lang/Object;I)V

    move/from16 v4, v16

    new-array v4, v4, [Lqpc;

    sget-object v6, Lskh;->a:Lqpc;

    const/16 v25, 0x0

    aput-object v6, v4, v25

    .line 284
    sget-object v6, Lnfk;->b:Lnfj;

    const/4 v13, 0x1

    aput-object v6, v4, v13

    .line 285
    invoke-static {v2, v4}, Lqpg;->b(Ljava/lang/Runnable;[Lqpc;)Lqpd;

    move-result-object v2

    iput-object v2, v1, Lpiq;->A:Lqpd;

    iget-object v2, v1, Lpiq;->A:Lqpd;

    sget-object v4, Lnqi;->a:Lnqi;

    .line 286
    invoke-virtual {v2, v4}, Lqpd;->e(Ljava/util/concurrent/Executor;)V
    :try_end_10
    .catchall {:try_start_10 .. :try_end_10} :catchall_2

    .line 287
    :try_start_11
    invoke-static {}, Landroid/os/Trace;->endSection()V

    new-instance v2, Lfdr;

    const/4 v13, 0x1

    invoke-direct {v2, v5, v13}, Lfdr;-><init>(Ljava/lang/Object;I)V

    iput-object v2, v1, Lpiq;->H:Lwsj;
    :try_end_11
    .catchall {:try_start_11 .. :try_end_11} :catchall_3

    .line 288
    :try_start_12
    invoke-static {}, Landroid/os/Trace;->endSection()V
    :try_end_12
    .catchall {:try_start_12 .. :try_end_12} :catchall_6

    goto :goto_14

    :catchall_1
    move-exception v0

    .line 289
    :try_start_13
    invoke-virtual {v2}, Landroid/content/res/TypedArray;->recycle()V

    .line 290
    throw v0
    :try_end_13
    .catchall {:try_start_13 .. :try_end_13} :catchall_2

    :catchall_2
    move-exception v0

    .line 291
    :try_start_14
    invoke-static {}, Landroid/os/Trace;->endSection()V

    throw v0

    .line 292
    :cond_28
    new-instance v0, Ljava/lang/IllegalStateException;

    const-string v1, "keyboardContextProvider must be set before initialize method"

    .line 293
    invoke-direct {v0, v1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    throw v0
    :try_end_14
    .catchall {:try_start_14 .. :try_end_14} :catchall_3

    :catchall_3
    move-exception v0

    .line 294
    :try_start_15
    invoke-static {}, Landroid/os/Trace;->endSection()V

    throw v0

    .line 295
    :cond_29
    :goto_14
    invoke-static {}, Lvxm;->b()Z

    move-result v1

    if-eqz v1, :cond_2a

    new-instance v1, Lowv;

    invoke-direct {v1}, Ljava/lang/Object;-><init>()V

    new-instance v2, Lxyt;

    invoke-direct {v2, v3}, Lxyt;-><init>([B)V

    iput-object v1, v2, Lxyt;->a:Ljava/lang/Object;

    new-instance v1, Lvxo;

    invoke-direct {v1, v2}, Lvxo;-><init>(Lxyt;)V

    .line 296
    new-instance v2, Lvxk;

    invoke-direct {v2, v1}, Lvxk;-><init>(Lvxo;)V

    invoke-virtual {v0, v2}, Landroid/app/Application;->registerActivityLifecycleCallbacks(Landroid/app/Application$ActivityLifecycleCallbacks;)V
    :try_end_15
    .catchall {:try_start_15 .. :try_end_15} :catchall_6

    :cond_2a
    invoke-static {}, Landroid/os/Trace;->endSection()V

    return-void

    :catchall_4
    move-exception v0

    .line 297
    :try_start_16
    invoke-static {}, Landroid/os/Trace;->endSection()V

    throw v0

    :catchall_5
    move-exception v0

    .line 298
    invoke-static {}, Landroid/os/Trace;->endSection()V

    throw v0
    :try_end_16
    .catchall {:try_start_16 .. :try_end_16} :catchall_6

    :catchall_6
    move-exception v0

    .line 299
    invoke-static {}, Landroid/os/Trace;->endSection()V

    throw v0
.end method

.method public final f()V
    .locals 14

    .line 1
    const-string v0, "LatinApp.onUserUnlocked"

    .line 2
    .line 3
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    :try_start_0
    iget-boolean v0, p0, Lnfm;->c:Z

    .line 7
    .line 8
    if-eqz v0, :cond_7

    .line 9
    .line 10
    const/4 v0, 0x0

    .line 11
    invoke-static {p0, v0}, Lqzm;->H(Landroid/content/Context;Ljava/lang/String;)Lqzm;

    .line 12
    .line 13
    .line 14
    move-result-object v1

    .line 15
    new-instance v2, Lfhk;

    .line 16
    .line 17
    invoke-static {p0}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 18
    .line 19
    .line 20
    move-result-object v3

    .line 21
    invoke-direct {v2, v3, v1, p0}, Lfhk;-><init>(Lqzm;Lqzm;Landroid/content/Context;)V

    .line 22
    .line 23
    .line 24
    iget-object v1, v2, Lfhk;->e:Ljava/util/concurrent/Executor;

    .line 25
    .line 26
    new-instance v3, Lmi;

    .line 27
    .line 28
    const/16 v4, 0xc

    .line 29
    .line 30
    invoke-direct {v3, v2, v4}, Lmi;-><init>(Ljava/lang/Object;I)V

    .line 31
    .line 32
    .line 33
    invoke-interface {v1, v3}, Ljava/util/concurrent/Executor;->execute(Ljava/lang/Runnable;)V

    .line 34
    .line 35
    .line 36
    invoke-virtual {p0}, Leuw;->getApplicationContext()Landroid/content/Context;

    .line 37
    .line 38
    .line 39
    move-result-object v1

    .line 40
    const-string v2, "appContext"

    .line 41
    .line 42
    const-string v3, "CrashUtils.kt"

    .line 43
    .line 44
    if-nez v1, :cond_0

    .line 45
    .line 46
    invoke-static {v2}, Lacyo;->i(Ljava/lang/String;)V

    .line 47
    .line 48
    .line 49
    :cond_0
    sget-object v2, Lqam;->a:Lxhg;

    .line 50
    .line 51
    const-class v2, Lqam;

    .line 52
    .line 53
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 54
    .line 55
    .line 56
    move-result-object v4

    .line 57
    invoke-virtual {v4, v2}, Lqpm;->b(Ljava/lang/Class;)Lqpi;

    .line 58
    .line 59
    .line 60
    move-result-object v2

    .line 61
    check-cast v2, Lqam;

    .line 62
    .line 63
    if-eqz v2, :cond_3

    .line 64
    .line 65
    iget-boolean v2, v2, Lqam;->e:Z

    .line 66
    .line 67
    if-eqz v2, :cond_3

    .line 68
    .line 69
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtime()J

    .line 70
    .line 71
    .line 72
    move-result-wide v4

    .line 73
    sget-object v2, Lskp;->b:Lskp;

    .line 74
    .line 75
    invoke-virtual {v1}, Landroid/content/Context;->getCacheDir()Ljava/io/File;

    .line 76
    .line 77
    .line 78
    move-result-object v6

    .line 79
    invoke-virtual {v2, v6, v0}, Lskp;->e(Ljava/io/File;Ljava/io/FileFilter;)Z

    .line 80
    .line 81
    .line 82
    move-result v6

    .line 83
    sget v7, Lslw;->a:I

    .line 84
    .line 85
    invoke-static {v1}, La$$ExternalSyntheticApiModelOutline1;->m(Landroid/content/Context;)Z

    .line 86
    .line 87
    .line 88
    move-result v7

    .line 89
    if-eqz v7, :cond_1

    .line 90
    .line 91
    move-object v7, v1

    .line 92
    goto :goto_0

    .line 93
    :cond_1
    invoke-static {v1}, La$$ExternalSyntheticApiModelOutline1;->m(Landroid/content/Context;)Landroid/content/Context;

    .line 94
    .line 95
    .line 96
    move-result-object v7

    .line 97
    :goto_0
    if-nez v7, :cond_2

    .line 98
    .line 99
    move-object v7, v1

    .line 100
    :cond_2
    invoke-virtual {v7}, Landroid/content/Context;->getCacheDir()Ljava/io/File;

    .line 101
    .line 102
    .line 103
    move-result-object v7

    .line 104
    invoke-virtual {v2, v7, v0}, Lskp;->e(Ljava/io/File;Ljava/io/FileFilter;)Z

    .line 105
    .line 106
    .line 107
    move-result v2

    .line 108
    sget-object v7, Lqan;->b:Lxhg;

    .line 109
    .line 110
    invoke-virtual {v7}, Lxgw;->b()Lxhu;

    .line 111
    .line 112
    .line 113
    move-result-object v7

    .line 114
    const-string v8, "com/google/android/libraries/inputmethod/lethe/notification/CrashUtils"

    .line 115
    .line 116
    const-string v9, "clearCacheIfNeeded"

    .line 117
    .line 118
    const/16 v10, 0x20

    .line 119
    .line 120
    invoke-interface {v7, v8, v9, v10, v3}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 121
    .line 122
    .line 123
    move-result-object v3

    .line 124
    check-cast v3, Lxhd;

    .line 125
    .line 126
    const-string v7, "Cleared cache directory: deleteCache=%s, deleteDeCache=%s, duration=%s"

    .line 127
    .line 128
    invoke-static {v6}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 129
    .line 130
    .line 131
    move-result-object v6

    .line 132
    invoke-static {v2}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 133
    .line 134
    .line 135
    move-result-object v2

    .line 136
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtime()J

    .line 137
    .line 138
    .line 139
    move-result-wide v8

    .line 140
    sub-long/2addr v8, v4

    .line 141
    invoke-static {v8, v9}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 142
    .line 143
    .line 144
    move-result-object v4

    .line 145
    invoke-interface {v3, v7, v6, v2, v4}, Lxhd;->O(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 146
    .line 147
    .line 148
    :cond_3
    invoke-static {}, Lnqa;->a()Lnqa;

    .line 149
    .line 150
    .line 151
    move-result-object v2

    .line 152
    iget-object v2, v2, Lnqa;->c:Lycf;

    .line 153
    .line 154
    new-instance v3, Lmi;

    .line 155
    .line 156
    const/4 v4, 0x7

    .line 157
    invoke-direct {v3, v1, v4}, Lmi;-><init>(Ljava/lang/Object;I)V

    .line 158
    .line 159
    .line 160
    invoke-interface {v2, v3}, Lycf;->execute(Ljava/lang/Runnable;)V

    .line 161
    .line 162
    .line 163
    const-string v2, "LatinApp.asyncInitializeDelight5"

    .line 164
    .line 165
    invoke-static {v2}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_5

    .line 166
    .line 167
    .line 168
    :try_start_1
    invoke-static {}, Lnqa;->a()Lnqa;

    .line 169
    .line 170
    .line 171
    move-result-object v2

    .line 172
    iget-object v2, v2, Lnqa;->c:Lycf;

    .line 173
    .line 174
    new-instance v3, Lcyj;

    .line 175
    .line 176
    const/4 v4, 0x2

    .line 177
    invoke-direct {v3, v1, v4}, Lcyj;-><init>(Ljava/lang/Object;I)V

    .line 178
    .line 179
    .line 180
    invoke-interface {v2, v3}, Lyce;->hW(Ljava/util/concurrent/Callable;)Lycb;
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_3

    .line 181
    .line 182
    .line 183
    :try_start_2
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 184
    .line 185
    .line 186
    sget-object v2, Lgcg;->b:Lgcg;

    .line 187
    .line 188
    invoke-virtual {p0}, Leuw;->getResources()Landroid/content/res/Resources;

    .line 189
    .line 190
    .line 191
    move-result-object v3

    .line 192
    const-string v4, "FileLocationUtils.java"

    .line 193
    .line 194
    const-string v5, "FileLocationUtils.setExternalRawResources"

    .line 195
    .line 196
    invoke-static {v5}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_5

    .line 197
    .line 198
    .line 199
    :try_start_3
    iget-object v5, v2, Lgcg;->f:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 200
    .line 201
    const/4 v6, 0x1

    .line 202
    invoke-virtual {v5, v6}, Ljava/util/concurrent/atomic/AtomicBoolean;->getAndSet(Z)Z

    .line 203
    .line 204
    .line 205
    move-result v5

    .line 206
    if-nez v5, :cond_6

    .line 207
    .line 208
    const v5, 0x7f13006b

    .line 209
    .line 210
    .line 211
    iput v5, v2, Lgcg;->c:I

    .line 212
    .line 213
    const v5, 0x7f03000c

    .line 214
    .line 215
    .line 216
    invoke-virtual {v3, v5}, Landroid/content/res/Resources;->getStringArray(I)[Ljava/lang/String;

    .line 217
    .line 218
    .line 219
    move-result-object v5

    .line 220
    const v6, 0x7f03000d

    .line 221
    .line 222
    .line 223
    invoke-virtual {v3, v6}, Landroid/content/res/Resources;->obtainTypedArray(I)Landroid/content/res/TypedArray;

    .line 224
    .line 225
    .line 226
    move-result-object v6

    .line 227
    const v7, 0x7f03000e

    .line 228
    .line 229
    .line 230
    invoke-virtual {v3, v7}, Landroid/content/res/Resources;->getIntArray(I)[I

    .line 231
    .line 232
    .line 233
    move-result-object v3

    .line 234
    const/4 v7, 0x0

    .line 235
    move v8, v7

    .line 236
    :goto_1
    array-length v9, v5

    .line 237
    if-ge v8, v9, :cond_5

    .line 238
    .line 239
    invoke-virtual {v6, v8, v7}, Landroid/content/res/TypedArray;->getResourceId(II)I

    .line 240
    .line 241
    .line 242
    move-result v9

    .line 243
    if-nez v9, :cond_4

    .line 244
    .line 245
    sget-object v9, Lgcg;->a:Lxhg;

    .line 246
    .line 247
    sget-object v10, Lood;->a:Lood;

    .line 248
    .line 249
    invoke-virtual {v9, v10}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 250
    .line 251
    .line 252
    move-result-object v9

    .line 253
    const-string v10, "com/google/android/apps/inputmethod/libs/delight5/FileLocationUtils"

    .line 254
    .line 255
    const-string v11, "setExternalRawResources"

    .line 256
    .line 257
    const/16 v12, 0x160

    .line 258
    .line 259
    invoke-interface {v9, v10, v11, v12, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 260
    .line 261
    .line 262
    move-result-object v9

    .line 263
    check-cast v9, Lxhd;

    .line 264
    .line 265
    const-string v10, "Could not get resource id"

    .line 266
    .line 267
    invoke-interface {v9, v10}, Lxhd;->t(Ljava/lang/String;)V

    .line 268
    .line 269
    .line 270
    goto :goto_2

    .line 271
    :cond_4
    aget-object v10, v5, v8

    .line 272
    .line 273
    const/16 v11, 0x5f

    .line 274
    .line 275
    const/16 v12, 0x2d

    .line 276
    .line 277
    invoke-virtual {v10, v11, v12}, Ljava/lang/String;->replace(CC)Ljava/lang/String;

    .line 278
    .line 279
    .line 280
    move-result-object v10

    .line 281
    invoke-static {v10}, Ljava/util/Locale;->forLanguageTag(Ljava/lang/String;)Ljava/util/Locale;

    .line 282
    .line 283
    .line 284
    move-result-object v10

    .line 285
    iget-object v11, v2, Lgcg;->d:Ljava/util/Map;

    .line 286
    .line 287
    new-instance v12, Lgcf;

    .line 288
    .line 289
    aget v13, v3, v8

    .line 290
    .line 291
    invoke-direct {v12, v9, v13}, Lgcf;-><init>(II)V

    .line 292
    .line 293
    .line 294
    invoke-interface {v11, v10, v12}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 295
    .line 296
    .line 297
    :goto_2
    add-int/lit8 v8, v8, 0x1

    .line 298
    .line 299
    goto :goto_1

    .line 300
    :cond_5
    invoke-virtual {v6}, Landroid/content/res/TypedArray;->recycle()V

    .line 301
    .line 302
    .line 303
    iget-object v2, v2, Lgcg;->e:Ljava/util/concurrent/CountDownLatch;

    .line 304
    .line 305
    invoke-virtual {v2}, Ljava/util/concurrent/CountDownLatch;->countDown()V
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_2

    .line 306
    .line 307
    .line 308
    :cond_6
    :try_start_4
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 309
    .line 310
    .line 311
    const-string v2, "LatinApp.setupSuperpacks"

    .line 312
    .line 313
    invoke-static {v2}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_5

    .line 314
    .line 315
    .line 316
    :try_start_5
    sget v2, Lfyz;->a:I

    .line 317
    .line 318
    sget-object v2, Lfza;->b:Lnik;

    .line 319
    .line 320
    new-instance v3, Lfdr;

    .line 321
    .line 322
    const/16 v4, 0x9

    .line 323
    .line 324
    invoke-direct {v3, v1, v4}, Lfdr;-><init>(Ljava/lang/Object;I)V

    .line 325
    .line 326
    .line 327
    invoke-virtual {v2, v3}, Lnik;->a(Lwsj;)Ljava/lang/Object;

    .line 328
    .line 329
    .line 330
    move-result-object v2

    .line 331
    check-cast v2, Lfza;

    .line 332
    .line 333
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtime()J

    .line 334
    .line 335
    .line 336
    invoke-interface {v2}, Lfza;->o()V

    .line 337
    .line 338
    .line 339
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtime()J

    .line 340
    .line 341
    .line 342
    invoke-static {v1}, Lhmf;->b(Landroid/content/Context;)Lhmf;
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_1

    .line 343
    .line 344
    .line 345
    :try_start_6
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 346
    .line 347
    .line 348
    invoke-static {p0}, Lpiq;->F(Landroid/content/Context;)Lpiq;

    .line 349
    .line 350
    .line 351
    move-result-object p0

    .line 352
    new-instance v2, Llhc;

    .line 353
    .line 354
    invoke-direct {v2, v1, v0}, Llhc;-><init>(Landroid/content/Context;[B)V

    .line 355
    .line 356
    .line 357
    const-string v0, "InputMethodEntryManager.registerMultilingualPolicy"

    .line 358
    .line 359
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V
    :try_end_6
    .catchall {:try_start_6 .. :try_end_6} :catchall_5

    .line 360
    .line 361
    .line 362
    :try_start_7
    iget-object p0, p0, Lpiq;->g:Ljava/util/concurrent/CopyOnWriteArrayList;

    .line 363
    .line 364
    invoke-virtual {p0, v2}, Ljava/util/concurrent/CopyOnWriteArrayList;->addIfAbsent(Ljava/lang/Object;)Z
    :try_end_7
    .catchall {:try_start_7 .. :try_end_7} :catchall_0

    .line 365
    .line 366
    .line 367
    :try_start_8
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 368
    .line 369
    .line 370
    sget-object p0, Lcom/google/android/apps/inputmethod/latin/preference/SettingsSearchIndexablesProvider;->a:Lomh;

    .line 371
    .line 372
    invoke-static {}, Lnqa;->a()Lnqa;

    .line 373
    .line 374
    .line 375
    move-result-object p0

    .line 376
    iget-object p0, p0, Lnqa;->c:Lycf;

    .line 377
    .line 378
    invoke-virtual {v1}, Landroid/content/Context;->getApplicationContext()Landroid/content/Context;

    .line 379
    .line 380
    .line 381
    move-result-object v0

    .line 382
    sget-object v1, Lcom/google/android/apps/inputmethod/latin/preference/SettingsSearchIndexablesProvider;->b:Lfcz;

    .line 383
    .line 384
    iput-object v0, v1, Lfcz;->a:Landroid/content/Context;

    .line 385
    .line 386
    sget-object v2, Lcom/google/android/apps/inputmethod/latin/preference/SettingsSearchIndexablesProvider;->a:Lomh;

    .line 387
    .line 388
    invoke-interface {v2, v1, p0}, Lomh;->j(Lomf;Ljava/util/concurrent/Executor;)V

    .line 389
    .line 390
    .line 391
    invoke-interface {v2}, Lomh;->g()Ljava/lang/Object;

    .line 392
    .line 393
    .line 394
    move-result-object p0

    .line 395
    check-cast p0, Ljava/lang/Boolean;

    .line 396
    .line 397
    invoke-virtual {p0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 398
    .line 399
    .line 400
    move-result p0

    .line 401
    new-instance v1, Landroid/content/ComponentName;

    .line 402
    .line 403
    const-class v2, Lcom/google/android/apps/inputmethod/latin/preference/SettingsSearchIndexablesProvider;

    .line 404
    .line 405
    invoke-direct {v1, v0, v2}, Landroid/content/ComponentName;-><init>(Landroid/content/Context;Ljava/lang/Class;)V

    .line 406
    .line 407
    .line 408
    invoke-static {v0, v1, p0}, Lslw;->y(Landroid/content/Context;Landroid/content/ComponentName;Z)V

    .line 409
    .line 410
    .line 411
    goto :goto_3

    .line 412
    :catchall_0
    move-exception p0

    .line 413
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 414
    .line 415
    .line 416
    throw p0

    .line 417
    :catchall_1
    move-exception p0

    .line 418
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 419
    .line 420
    .line 421
    throw p0

    .line 422
    :catchall_2
    move-exception p0

    .line 423
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 424
    .line 425
    .line 426
    throw p0

    .line 427
    :catchall_3
    move-exception p0

    .line 428
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 429
    .line 430
    .line 431
    throw p0

    .line 432
    :cond_7
    :goto_3
    const-string p0, "LatinApp.initializeMetricsFactories"

    .line 433
    .line 434
    invoke-static {p0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V
    :try_end_8
    .catchall {:try_start_8 .. :try_end_8} :catchall_5

    .line 435
    .line 436
    .line 437
    :try_start_9
    sget-object p0, Lqjf;->b:Lqpc;

    .line 438
    .line 439
    invoke-static {p0}, Lqpg;->g(Lqpc;)Z
    :try_end_9
    .catchall {:try_start_9 .. :try_end_9} :catchall_4

    .line 440
    .line 441
    .line 442
    :try_start_a
    invoke-static {}, Landroid/os/Trace;->endSection()V
    :try_end_a
    .catchall {:try_start_a .. :try_end_a} :catchall_5

    .line 443
    .line 444
    .line 445
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 446
    .line 447
    .line 448
    return-void

    .line 449
    :catchall_4
    move-exception p0

    .line 450
    :try_start_b
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 451
    .line 452
    .line 453
    throw p0
    :try_end_b
    .catchall {:try_start_b .. :try_end_b} :catchall_5

    .line 454
    :catchall_5
    move-exception p0

    .line 455
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 456
    .line 457
    .line 458
    throw p0
.end method

.method public final g()Lvlt;
    .locals 0

    .line 1
    invoke-static {p0}, Lhat;->b(Landroid/content/Context;)Lhat;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    invoke-virtual {p0}, Lhat;->a()Lhar;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    iget-object p0, p0, Lhar;->e:Lvlt;

    .line 10
    .line 11
    return-object p0
.end method
