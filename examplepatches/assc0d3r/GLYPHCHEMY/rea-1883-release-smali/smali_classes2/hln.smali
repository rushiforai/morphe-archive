.class public final Lhln;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/lang/Runnable;


# static fields
.field public static final a:Lj$/util/concurrent/ConcurrentHashMap;

.field private static final b:Lxhg;

.field private static final d:[I


# instance fields
.field private final c:Lhkn;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/hmm/SaveDictionaryTask"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lhln;->b:Lxhg;

    .line 8
    .line 9
    const/4 v0, 0x3

    .line 10
    filled-new-array {v0}, [I

    .line 11
    .line 12
    .line 13
    move-result-object v0

    .line 14
    sput-object v0, Lhln;->d:[I

    .line 15
    .line 16
    new-instance v0, Lj$/util/concurrent/ConcurrentHashMap;

    .line 17
    .line 18
    invoke-direct {v0}, Lj$/util/concurrent/ConcurrentHashMap;-><init>()V

    .line 19
    .line 20
    .line 21
    sput-object v0, Lhln;->a:Lj$/util/concurrent/ConcurrentHashMap;

    .line 22
    .line 23
    return-void
.end method

.method public constructor <init>(Lhkn;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lhln;->c:Lhkn;

    .line 5
    .line 6
    return-void
.end method

.method public static a(Lhkn;)Lycb;
    .locals 3

    .line 1
    sget-object v0, Lhln;->a:Lj$/util/concurrent/ConcurrentHashMap;

    .line 2
    .line 3
    new-instance v1, Lhfo;

    .line 4
    .line 5
    const/4 v2, 0x5

    .line 6
    invoke-direct {v1, v2}, Lhfo;-><init>(I)V

    .line 7
    .line 8
    .line 9
    invoke-static {v0, p0, v1}, Lj$/util/concurrent/ConcurrentMap$-EL;->computeIfAbsent(Ljava/util/concurrent/ConcurrentMap;Ljava/lang/Object;Ljava/util/function/Function;)Ljava/lang/Object;

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    check-cast p0, Lycb;

    .line 14
    .line 15
    return-object p0
.end method

.method public static b(Lhkn;)Ljava/lang/String;
    .locals 4

    .line 1
    const/4 v0, 0x3

    .line 2
    invoke-virtual {p0, v0}, Lhkn;->H(I)Ljava/lang/String;

    .line 3
    .line 4
    .line 5
    move-result-object p0

    .line 6
    if-nez p0, :cond_0

    .line 7
    .line 8
    sget-object p0, Lhln;->b:Lxhg;

    .line 9
    .line 10
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 11
    .line 12
    .line 13
    move-result-object p0

    .line 14
    check-cast p0, Lxhd;

    .line 15
    .line 16
    const/16 v0, 0x79

    .line 17
    .line 18
    const-string v1, "SaveDictionaryTask.java"

    .line 19
    .line 20
    const-string v2, "com/google/android/apps/inputmethod/libs/hmm/SaveDictionaryTask"

    .line 21
    .line 22
    const-string v3, "getPrefKeySaveDictionaryTime"

    .line 23
    .line 24
    invoke-interface {p0, v2, v3, v0, v1}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 25
    .line 26
    .line 27
    move-result-object p0

    .line 28
    check-cast p0, Lxhd;

    .line 29
    .line 30
    const-string v0, "Attempt to save dictionary without filename"

    .line 31
    .line 32
    invoke-interface {p0, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 33
    .line 34
    .line 35
    const-string p0, "unknown"

    .line 36
    .line 37
    :cond_0
    const-string v0, "save_dict_time_"

    .line 38
    .line 39
    invoke-virtual {v0, p0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 40
    .line 41
    .line 42
    move-result-object p0

    .line 43
    return-object p0
.end method

.method public static c(Lhkn;Z)V
    .locals 7

    .line 1
    invoke-static {p0}, Lhln;->a(Lhkn;)Lycb;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    const-string v5, "SaveDictionaryTask.java"

    .line 6
    .line 7
    if-eqz p1, :cond_0

    .line 8
    .line 9
    :try_start_0
    sget-object p1, Ljava/util/concurrent/TimeUnit;->MILLISECONDS:Ljava/util/concurrent/TimeUnit;

    .line 10
    .line 11
    const-wide/16 v0, 0x1388

    .line 12
    .line 13
    invoke-interface {p0, v0, v1, p1}, Lycb;->get(JLjava/util/concurrent/TimeUnit;)Ljava/lang/Object;
    :try_end_0
    .catch Ljava/lang/InterruptedException; {:try_start_0 .. :try_end_0} :catch_2
    .catch Ljava/util/concurrent/ExecutionException; {:try_start_0 .. :try_end_0} :catch_1
    .catch Ljava/util/concurrent/TimeoutException; {:try_start_0 .. :try_end_0} :catch_0

    .line 14
    .line 15
    .line 16
    goto :goto_1

    .line 17
    :catch_0
    move-exception v0

    .line 18
    goto :goto_0

    .line 19
    :catch_1
    move-exception v0

    .line 20
    :goto_0
    move-object p0, v0

    .line 21
    move-object v6, p0

    .line 22
    sget-object p0, Lhln;->b:Lxhg;

    .line 23
    .line 24
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 25
    .line 26
    .line 27
    move-result-object v0

    .line 28
    const-string v3, "saveDictionaryNow"

    .line 29
    .line 30
    const/16 v4, 0x64

    .line 31
    .line 32
    const-string v1, "Failed to save dictionary."

    .line 33
    .line 34
    const-string v2, "com/google/android/apps/inputmethod/libs/hmm/SaveDictionaryTask"

    .line 35
    .line 36
    invoke-static/range {v0 .. v6}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 37
    .line 38
    .line 39
    goto :goto_1

    .line 40
    :catch_2
    move-exception v0

    .line 41
    move-object p0, v0

    .line 42
    move-object v6, p0

    .line 43
    sget-object p0, Lhln;->b:Lxhg;

    .line 44
    .line 45
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 46
    .line 47
    .line 48
    move-result-object v0

    .line 49
    const-string v3, "saveDictionaryNow"

    .line 50
    .line 51
    const/16 v4, 0x61

    .line 52
    .line 53
    const-string v1, "Interrupted while waiting for save dictionary task."

    .line 54
    .line 55
    const-string v2, "com/google/android/apps/inputmethod/libs/hmm/SaveDictionaryTask"

    .line 56
    .line 57
    invoke-static/range {v0 .. v6}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 58
    .line 59
    .line 60
    invoke-static {}, Ljava/lang/Thread;->currentThread()Ljava/lang/Thread;

    .line 61
    .line 62
    .line 63
    move-result-object p0

    .line 64
    invoke-virtual {p0}, Ljava/lang/Thread;->interrupt()V

    .line 65
    .line 66
    .line 67
    :cond_0
    :goto_1
    return-void
.end method


# virtual methods
.method public final run()V
    .locals 11

    .line 1
    const-class v0, Lhln;

    .line 2
    .line 3
    monitor-enter v0

    .line 4
    :try_start_0
    sget-object v1, Lhln;->d:[I

    .line 5
    .line 6
    const/4 v2, 0x0

    .line 7
    aget v1, v1, v2

    .line 8
    .line 9
    iget-object p0, p0, Lhln;->c:Lhkn;

    .line 10
    .line 11
    invoke-virtual {p0, v1}, Lhkn;->I(I)Ljava/lang/String;

    .line 12
    .line 13
    .line 14
    move-result-object v2

    .line 15
    if-eqz v2, :cond_2

    .line 16
    .line 17
    new-instance v3, Lhks;

    .line 18
    .line 19
    invoke-virtual {p0, v1, v2}, Lhkn;->P(ILjava/lang/String;)Lcom/google/android/apps/inputmethod/libs/hmm/MutableDictionaryAccessorImpl;

    .line 20
    .line 21
    .line 22
    move-result-object v2

    .line 23
    invoke-direct {v3, p0, v1, v2}, Lhks;-><init>(Lhkn;ILcom/google/android/apps/inputmethod/libs/hmm/MutableDictionaryAccessorImpl;)V

    .line 24
    .line 25
    .line 26
    const/4 v2, 0x3

    .line 27
    if-ne v1, v2, :cond_0

    .line 28
    .line 29
    const v2, 0x7a120

    .line 30
    .line 31
    .line 32
    goto :goto_0

    .line 33
    :cond_0
    const/16 v2, 0x2710

    .line 34
    .line 35
    :goto_0
    iget-object v4, v3, Lhks;->a:Lcom/google/android/apps/inputmethod/libs/hmm/MutableDictionaryAccessorImpl;

    .line 36
    .line 37
    if-eqz v4, :cond_1

    .line 38
    .line 39
    iget-object v4, v4, Lcom/google/android/apps/inputmethod/libs/hmm/MutableDictionaryAccessorImpl;->a:Lnjw;

    .line 40
    .line 41
    invoke-virtual {v4}, Lnjw;->a()J

    .line 42
    .line 43
    .line 44
    move-result-wide v5

    .line 45
    invoke-static {v5, v6}, Lcom/google/android/apps/inputmethod/libs/hmm/MutableDictionaryAccessorImpl;->nativeDuplicateDictionary(J)Z

    .line 46
    .line 47
    .line 48
    move-result v5

    .line 49
    if-eqz v5, :cond_1

    .line 50
    .line 51
    int-to-double v5, v2

    .line 52
    invoke-virtual {v4}, Lnjw;->a()J

    .line 53
    .line 54
    .line 55
    move-result-wide v7

    .line 56
    const-wide v9, 0x3feccccccccccccdL    # 0.9

    .line 57
    .line 58
    .line 59
    .line 60
    .line 61
    mul-double/2addr v5, v9

    .line 62
    double-to-int v2, v5

    .line 63
    invoke-static {v7, v8, v2}, Lcom/google/android/apps/inputmethod/libs/hmm/MutableDictionaryAccessorImpl;->nativeCompact(JI)Z

    .line 64
    .line 65
    .line 66
    invoke-virtual {v3}, Lhks;->b()Z

    .line 67
    .line 68
    .line 69
    invoke-virtual {p0, v1}, Lhkn;->J(I)V

    .line 70
    .line 71
    .line 72
    invoke-virtual {v3}, Lhks;->close()V

    .line 73
    .line 74
    .line 75
    goto :goto_1

    .line 76
    :cond_1
    invoke-virtual {v3}, Lhks;->close()V

    .line 77
    .line 78
    .line 79
    :cond_2
    :goto_1
    iget-object v1, p0, Lhkn;->j:Landroid/app/Application;

    .line 80
    .line 81
    invoke-static {v1}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 82
    .line 83
    .line 84
    move-result-object v1

    .line 85
    invoke-static {p0}, Lhln;->b(Lhkn;)Ljava/lang/String;

    .line 86
    .line 87
    .line 88
    move-result-object p0

    .line 89
    invoke-static {}, Ljava/lang/System;->currentTimeMillis()J

    .line 90
    .line 91
    .line 92
    move-result-wide v2

    .line 93
    invoke-virtual {v1, p0, v2, v3}, Lcgm;->h(Ljava/lang/String;J)V

    .line 94
    .line 95
    .line 96
    monitor-exit v0

    .line 97
    return-void

    .line 98
    :goto_2
    monitor-exit v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 99
    throw p0

    .line 100
    :catchall_0
    move-exception p0

    .line 101
    goto :goto_2
.end method
