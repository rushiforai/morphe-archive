.class public final Llva;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Luey;

.field private static b:Z


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "DynamitePhenoInit"

    .line 2
    .line 3
    invoke-static {v0}, Lues;->a(Ljava/lang/String;)Luey;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Llva;->a:Luey;

    .line 8
    .line 9
    const/4 v0, 0x0

    .line 10
    sput-boolean v0, Llva;->b:Z

    .line 11
    .line 12
    return-void
.end method

.method public static declared-synchronized a(Landroid/content/Context;)V
    .locals 6

    .line 1
    const-class v0, Llva;

    .line 2
    .line 3
    monitor-enter v0

    .line 4
    :try_start_0
    sget-boolean v1, Llva;->b:Z

    .line 5
    .line 6
    if-nez v1, :cond_1

    .line 7
    .line 8
    invoke-virtual {p0}, Landroid/content/Context;->getPackageName()Ljava/lang/String;

    .line 9
    .line 10
    .line 11
    move-result-object v1

    .line 12
    invoke-static {v1}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 13
    .line 14
    .line 15
    move-result-object v1

    .line 16
    invoke-static {p0}, Lvcz;->c(Landroid/content/Context;)V

    .line 17
    .line 18
    .line 19
    const/4 v2, 0x0

    .line 20
    new-array v2, v2, [B

    .line 21
    .line 22
    invoke-static {p0}, Lvcz;->a(Landroid/content/Context;)Lvcz;

    .line 23
    .line 24
    .line 25
    move-result-object v3

    .line 26
    if-nez v3, :cond_0

    .line 27
    .line 28
    sget-object p0, Lybx;->a:Lycb;

    .line 29
    .line 30
    goto :goto_0

    .line 31
    :cond_0
    invoke-virtual {v3}, Lvcz;->e()Lucg;

    .line 32
    .line 33
    .line 34
    move-result-object v3

    .line 35
    invoke-static {p0}, Labvd;->a(Landroid/content/Context;)Ljava/lang/String;

    .line 36
    .line 37
    .line 38
    move-result-object p0

    .line 39
    const-string v4, "BRELLA"

    .line 40
    .line 41
    const-string v5, "BRELLA_COUNTERS"

    .line 42
    .line 43
    filled-new-array {v4, v5}, [Ljava/lang/String;

    .line 44
    .line 45
    .line 46
    move-result-object v4

    .line 47
    iget-object v3, v3, Lucg;->a:Ljava/lang/Object;

    .line 48
    .line 49
    check-cast v3, Lmfb;

    .line 50
    .line 51
    invoke-virtual {v3, p0, v4, v2}, Lmfb;->n(Ljava/lang/String;[Ljava/lang/String;[B)Lmgt;

    .line 52
    .line 53
    .line 54
    move-result-object p0

    .line 55
    invoke-static {p0}, Lucg;->l(Lmgt;)Lycb;

    .line 56
    .line 57
    .line 58
    move-result-object p0

    .line 59
    :goto_0
    const-string v2, "com.google.android.gms.learning#"

    .line 60
    .line 61
    invoke-virtual {v2, v1}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 62
    .line 63
    .line 64
    move-result-object v1

    .line 65
    new-instance v2, Lfzc;

    .line 66
    .line 67
    const/16 v3, 0x9

    .line 68
    .line 69
    invoke-direct {v2, v1, v3}, Lfzc;-><init>(Ljava/lang/String;I)V

    .line 70
    .line 71
    .line 72
    sget-object v1, Lyav;->a:Lyav;

    .line 73
    .line 74
    new-instance v3, Lybp;

    .line 75
    .line 76
    invoke-direct {v3, p0, v2}, Lybp;-><init>(Lycb;Lybn;)V

    .line 77
    .line 78
    .line 79
    invoke-interface {p0, v3, v1}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 80
    .line 81
    .line 82
    const/4 p0, 0x1

    .line 83
    sput-boolean p0, Llva;->b:Z
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 84
    .line 85
    monitor-exit v0

    .line 86
    goto :goto_1

    .line 87
    :cond_1
    monitor-exit v0

    .line 88
    :goto_1
    return-void

    .line 89
    :goto_2
    :try_start_1
    monitor-exit v0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 90
    throw p0

    .line 91
    :catchall_0
    move-exception p0

    .line 92
    goto :goto_2
.end method
