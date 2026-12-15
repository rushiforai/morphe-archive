.class public final synthetic Lkrp;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/lang/Runnable;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Z

.field public final synthetic b:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;ZI)V
    .locals 0

    .line 1
    iput p3, p0, Lkrp;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lkrp;->b:Ljava/lang/Object;

    .line 7
    .line 8
    iput-boolean p2, p0, Lkrp;->a:Z

    .line 9
    .line 10
    return-void
.end method


# virtual methods
.method public final run()V
    .locals 5

    .line 1
    iget v0, p0, Lkrp;->$cid:I

    .line 2
    .line 3
    if-eqz v0, :cond_3

    .line 4
    .line 5
    const/4 v1, 0x1

    .line 6
    if-eq v0, v1, :cond_1

    .line 7
    .line 8
    iget-object v0, p0, Lkrp;->b:Ljava/lang/Object;

    .line 9
    .line 10
    move-object v1, v0

    .line 11
    check-cast v1, Lnfm;

    .line 12
    .line 13
    const/4 v2, 0x0

    .line 14
    iput-object v2, v1, Lnfm;->d:Lqpd;

    .line 15
    .line 16
    const-string v1, "AppBase.performUserUnlock"

    .line 17
    .line 18
    invoke-static {v1}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 19
    .line 20
    .line 21
    :try_start_0
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtime()J

    .line 22
    .line 23
    .line 24
    move-result-wide v1

    .line 25
    check-cast v0, Lnfm;

    .line 26
    .line 27
    invoke-virtual {v0}, Lnfm;->f()V

    .line 28
    .line 29
    .line 30
    sget v0, Lqht;->a:I

    .line 31
    .line 32
    sget-object v0, Lqhw;->e:Ljava/util/concurrent/atomic/AtomicReference;

    .line 33
    .line 34
    invoke-virtual {v0}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 35
    .line 36
    .line 37
    move-result-object v0

    .line 38
    check-cast v0, Lqhw;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 39
    .line 40
    iget-boolean p0, p0, Lkrp;->a:Z

    .line 41
    .line 42
    if-eqz p0, :cond_0

    .line 43
    .line 44
    :try_start_1
    sget-object p0, Lnfl;->c:Lnfl;

    .line 45
    .line 46
    goto :goto_0

    .line 47
    :cond_0
    sget-object p0, Lnfl;->d:Lnfl;

    .line 48
    .line 49
    :goto_0
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtime()J

    .line 50
    .line 51
    .line 52
    move-result-wide v3

    .line 53
    sub-long/2addr v3, v1

    .line 54
    invoke-interface {v0, p0, v3, v4}, Lqhw;->p(Lqif;J)V

    .line 55
    .line 56
    .line 57
    sget-object p0, Lnfk;->b:Lnfj;

    .line 58
    .line 59
    invoke-static {p0}, Lqpg;->g(Lqpc;)Z
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 60
    .line 61
    .line 62
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 63
    .line 64
    .line 65
    goto :goto_2

    .line 66
    :catchall_0
    move-exception p0

    .line 67
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 68
    .line 69
    .line 70
    throw p0

    .line 71
    :cond_1
    invoke-static {v1}, Lcom/google/android/libraries/inputmethod/nativelib/NativeLibHelper;->loadIntegratedSharedObjectLibrary(Z)V

    .line 72
    .line 73
    .line 74
    iget-boolean v0, p0, Lkrp;->a:Z

    .line 75
    .line 76
    if-eqz v0, :cond_4

    .line 77
    .line 78
    iget-object p0, p0, Lkrp;->b:Ljava/lang/Object;

    .line 79
    .line 80
    check-cast p0, Leuw;

    .line 81
    .line 82
    invoke-virtual {p0}, Leuw;->getApplicationContext()Landroid/content/Context;

    .line 83
    .line 84
    .line 85
    move-result-object p0

    .line 86
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 87
    .line 88
    .line 89
    move-result-object v0

    .line 90
    const-class v1, Ling;

    .line 91
    .line 92
    invoke-virtual {v0, v1}, Lqpm;->b(Ljava/lang/Class;)Lqpi;

    .line 93
    .line 94
    .line 95
    move-result-object v0

    .line 96
    check-cast v0, Ling;

    .line 97
    .line 98
    if-nez v0, :cond_2

    .line 99
    .line 100
    sget-object v0, Lxed;->a:Lwyx;

    .line 101
    .line 102
    goto :goto_1

    .line 103
    :cond_2
    iget-object v0, v0, Ling;->a:Lwyx;

    .line 104
    .line 105
    :goto_1
    invoke-static {p0, v0}, Lcom/google/android/keyboard/client/delight5/NativeProfiler;->initializeProfilingSignals(Landroid/content/Context;Lwyx;)V

    .line 106
    .line 107
    .line 108
    goto :goto_2

    .line 109
    :cond_3
    iget-object v0, p0, Lkrp;->b:Ljava/lang/Object;

    .line 110
    .line 111
    check-cast v0, Lkrr;

    .line 112
    .line 113
    iget-object v0, v0, Lkrr;->c:Lsmk;

    .line 114
    .line 115
    if-eqz v0, :cond_4

    .line 116
    .line 117
    iget-boolean p0, p0, Lkrp;->a:Z

    .line 118
    .line 119
    invoke-interface {v0, p0}, Lsmk;->e(Z)V

    .line 120
    .line 121
    .line 122
    :cond_4
    :goto_2
    return-void
.end method
