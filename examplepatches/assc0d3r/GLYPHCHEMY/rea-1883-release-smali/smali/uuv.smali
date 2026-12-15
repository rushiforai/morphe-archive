.class public final Luuv;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public final a:Ljava/util/concurrent/atomic/AtomicBoolean;

.field public final b:Lust;

.field public final c:Lwrk;

.field public final d:Lwrk;

.field public final e:Lwrk;

.field public final f:Lwrk;

.field public final g:Landroid/content/Context;

.field public volatile h:Z

.field public volatile i:Z

.field public volatile j:Landroid/app/Application$ActivityLifecycleCallbacks;

.field private final k:Ljava/util/concurrent/atomic/AtomicBoolean;

.field private final l:Lactd;


# direct methods
.method public constructor <init>(Lust;Lwrk;Lwrk;Lwrk;Lactd;Lwrk;Landroid/content/Context;)V
    .locals 2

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
    iput-object v0, p0, Luuv;->a:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 11
    .line 12
    new-instance v0, Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 13
    .line 14
    invoke-direct {v0, v1}, Ljava/util/concurrent/atomic/AtomicBoolean;-><init>(Z)V

    .line 15
    .line 16
    .line 17
    iput-object v0, p0, Luuv;->k:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 18
    .line 19
    iput-boolean v1, p0, Luuv;->h:Z

    .line 20
    .line 21
    iput-boolean v1, p0, Luuv;->i:Z

    .line 22
    .line 23
    iput-object p1, p0, Luuv;->b:Lust;

    .line 24
    .line 25
    iput-object p2, p0, Luuv;->c:Lwrk;

    .line 26
    .line 27
    iput-object p3, p0, Luuv;->d:Lwrk;

    .line 28
    .line 29
    iput-object p4, p0, Luuv;->e:Lwrk;

    .line 30
    .line 31
    iput-object p5, p0, Luuv;->l:Lactd;

    .line 32
    .line 33
    iput-object p6, p0, Luuv;->f:Lwrk;

    .line 34
    .line 35
    iput-object p7, p0, Luuv;->g:Landroid/content/Context;

    .line 36
    .line 37
    return-void
.end method


# virtual methods
.method public final a()V
    .locals 7

    .line 1
    iget-object v0, p0, Luuv;->k:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    const/4 v2, 0x1

    .line 5
    invoke-virtual {v0, v1, v2}, Ljava/util/concurrent/atomic/AtomicBoolean;->compareAndSet(ZZ)Z

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    if-eqz v0, :cond_2

    .line 10
    .line 11
    iget-object v0, p0, Luuv;->j:Landroid/app/Application$ActivityLifecycleCallbacks;

    .line 12
    .line 13
    if-eqz v0, :cond_0

    .line 14
    .line 15
    iget-object v1, p0, Luuv;->g:Landroid/content/Context;

    .line 16
    .line 17
    const/4 v3, 0x0

    .line 18
    iput-object v3, p0, Luuv;->j:Landroid/app/Application$ActivityLifecycleCallbacks;

    .line 19
    .line 20
    check-cast v1, Landroid/app/Application;

    .line 21
    .line 22
    invoke-virtual {v1, v0}, Landroid/app/Application;->unregisterActivityLifecycleCallbacks(Landroid/app/Application$ActivityLifecycleCallbacks;)V

    .line 23
    .line 24
    .line 25
    :cond_0
    iget-object v0, p0, Luuv;->b:Lust;

    .line 26
    .line 27
    iget-boolean v0, v0, Lust;->a:Z

    .line 28
    .line 29
    if-nez v0, :cond_2

    .line 30
    .line 31
    :try_start_0
    iget-object v0, p0, Luuv;->e:Lwrk;

    .line 32
    .line 33
    check-cast v0, Lwrt;

    .line 34
    .line 35
    iget-object v0, v0, Lwrt;->a:Ljava/lang/Object;

    .line 36
    .line 37
    invoke-interface {v0}, Lactd;->get()Ljava/lang/Object;

    .line 38
    .line 39
    .line 40
    move-result-object v0

    .line 41
    check-cast v0, Luzm;

    .line 42
    .line 43
    invoke-virtual {v0}, Luzm;->a()V

    .line 44
    .line 45
    .line 46
    iput-boolean v2, p0, Luuv;->i:Z

    .line 47
    .line 48
    iget-object v0, p0, Luuv;->l:Lactd;

    .line 49
    .line 50
    check-cast v0, Labui;

    .line 51
    .line 52
    invoke-virtual {v0}, Labui;->a()Ljava/util/Set;

    .line 53
    .line 54
    .line 55
    move-result-object v0

    .line 56
    invoke-interface {v0}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 57
    .line 58
    .line 59
    move-result-object v0

    .line 60
    :goto_0
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 61
    .line 62
    .line 63
    move-result v1

    .line 64
    if-eqz v1, :cond_2

    .line 65
    .line 66
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 67
    .line 68
    .line 69
    move-result-object v1

    .line 70
    check-cast v1, Luwi;

    .line 71
    .line 72
    instance-of v2, v1, Luxe;

    .line 73
    .line 74
    if-nez v2, :cond_1

    .line 75
    .line 76
    invoke-interface {v1}, Luwi;->k()V
    :try_end_0
    .catch Ljava/lang/RuntimeException; {:try_start_0 .. :try_end_0} :catch_0

    .line 77
    .line 78
    .line 79
    :cond_1
    goto :goto_0

    .line 80
    :catch_0
    move-exception v0

    .line 81
    move-object v6, v0

    .line 82
    sget-object v0, Lusp;->a:Lxhg;

    .line 83
    .line 84
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 85
    .line 86
    .line 87
    move-result-object v0

    .line 88
    const/16 v4, 0xc4

    .line 89
    .line 90
    const-string v5, "PrimesInitializerImpl.java"

    .line 91
    .line 92
    const-string v1, "Primes failed to initialize metric services"

    .line 93
    .line 94
    const-string v2, "com/google/android/libraries/performance/primes/initialization/PrimesInitializerImpl"

    .line 95
    .line 96
    const-string v3, "startDeferredServicesOnce"

    .line 97
    .line 98
    invoke-static/range {v0 .. v6}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 99
    .line 100
    .line 101
    iget-object p0, p0, Luuv;->b:Lust;

    .line 102
    .line 103
    invoke-virtual {p0}, Lust;->a()V

    .line 104
    .line 105
    .line 106
    :cond_2
    return-void
.end method
