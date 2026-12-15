.class public final Ltvf;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final synthetic a:I

.field private static final b:Lxhg;

.field private static final c:Lorm;

.field private static volatile d:Ltvf;


# instance fields
.field private final e:Lwrk;

.field private final f:Lycf;

.field private g:Lorm;


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    const-string v0, "com/google/android/libraries/inputmethod/zwieback/ZwiebackFetcher"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Ltvf;->b:Lxhg;

    .line 8
    .line 9
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 10
    .line 11
    const-string v1, "ZwiebackFetcher: unable to obtain Zwieback"

    .line 12
    .line 13
    invoke-direct {v0, v1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 14
    .line 15
    .line 16
    invoke-static {v0}, Lorm;->k(Ljava/lang/Throwable;)Lorm;

    .line 17
    .line 18
    .line 19
    move-result-object v0

    .line 20
    sput-object v0, Ltvf;->c:Lorm;

    .line 21
    .line 22
    const/4 v0, 0x0

    .line 23
    sput-object v0, Ltvf;->d:Ltvf;

    .line 24
    .line 25
    return-void
.end method

.method public constructor <init>(Lwrk;Lycf;)V
    .locals 1

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    sget-object v0, Ltvf;->c:Lorm;

    .line 5
    .line 6
    iput-object v0, p0, Ltvf;->g:Lorm;

    .line 7
    .line 8
    iput-object p1, p0, Ltvf;->e:Lwrk;

    .line 9
    .line 10
    iput-object p2, p0, Ltvf;->f:Lycf;

    .line 11
    .line 12
    return-void
.end method

.method public static b(Landroid/content/Context;)Ltvf;
    .locals 6

    .line 1
    sget-object v0, Ltvf;->d:Ltvf;

    .line 2
    .line 3
    if-nez v0, :cond_2

    .line 4
    .line 5
    const-class v1, Ltvf;

    .line 6
    .line 7
    monitor-enter v1

    .line 8
    :try_start_0
    sget-object v0, Ltvf;->d:Ltvf;

    .line 9
    .line 10
    if-nez v0, :cond_1

    .line 11
    .line 12
    invoke-virtual {p0}, Landroid/content/Context;->getApplicationContext()Landroid/content/Context;

    .line 13
    .line 14
    .line 15
    move-result-object p0

    .line 16
    new-instance v0, Ltvf;

    .line 17
    .line 18
    const-string v2, "ZwiebackFetcher.java"

    .line 19
    .line 20
    invoke-static {}, Losa;->a()Z

    .line 21
    .line 22
    .line 23
    move-result v3

    .line 24
    if-nez v3, :cond_0

    .line 25
    .line 26
    sget-object p0, Ltvf;->b:Lxhg;

    .line 27
    .line 28
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 29
    .line 30
    .line 31
    move-result-object p0

    .line 32
    check-cast p0, Lxhd;

    .line 33
    .line 34
    const-string v3, "com/google/android/libraries/inputmethod/zwieback/ZwiebackFetcher"

    .line 35
    .line 36
    const-string v4, "getPseudonymousIdClient"

    .line 37
    .line 38
    const/16 v5, 0x61

    .line 39
    .line 40
    invoke-interface {p0, v3, v4, v5, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 41
    .line 42
    .line 43
    move-result-object p0

    .line 44
    check-cast p0, Lxhd;

    .line 45
    .line 46
    const-string v2, "getPseudonymousIdClient: isGMSCoreSafeToConnect=false"

    .line 47
    .line 48
    invoke-interface {p0, v2}, Lxhd;->t(Ljava/lang/String;)V

    .line 49
    .line 50
    .line 51
    sget-object p0, Lwpr;->a:Lwpr;

    .line 52
    .line 53
    goto :goto_0

    .line 54
    :cond_0
    sget-object v2, Lmfj;->a:Lktq;

    .line 55
    .line 56
    new-instance v2, Lmfl;

    .line 57
    .line 58
    invoke-direct {v2, p0}, Lmfl;-><init>(Landroid/content/Context;)V

    .line 59
    .line 60
    .line 61
    invoke-static {v2}, Lwrk;->i(Ljava/lang/Object;)Lwrk;

    .line 62
    .line 63
    .line 64
    move-result-object p0

    .line 65
    :goto_0
    invoke-static {}, Lnqa;->a()Lnqa;

    .line 66
    .line 67
    .line 68
    move-result-object v2

    .line 69
    const/16 v3, 0x9

    .line 70
    .line 71
    invoke-virtual {v2, v3}, Lnqa;->b(I)Lycf;

    .line 72
    .line 73
    .line 74
    move-result-object v2

    .line 75
    invoke-direct {v0, p0, v2}, Ltvf;-><init>(Lwrk;Lycf;)V

    .line 76
    .line 77
    .line 78
    sput-object v0, Ltvf;->d:Ltvf;

    .line 79
    .line 80
    :cond_1
    monitor-exit v1

    .line 81
    goto :goto_2

    .line 82
    :goto_1
    monitor-exit v1
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 83
    throw p0

    .line 84
    :catchall_0
    move-exception p0

    .line 85
    goto :goto_1

    .line 86
    :cond_2
    :goto_2
    return-object v0
.end method


# virtual methods
.method public final a()Lorm;
    .locals 4

    .line 1
    iget-object v0, p0, Ltvf;->g:Lorm;

    .line 2
    .line 3
    invoke-virtual {v0}, Lorm;->C()Z

    .line 4
    .line 5
    .line 6
    move-result v1

    .line 7
    if-nez v1, :cond_0

    .line 8
    .line 9
    invoke-virtual {v0}, Lorm;->D()Z

    .line 10
    .line 11
    .line 12
    move-result v1

    .line 13
    if-nez v1, :cond_0

    .line 14
    .line 15
    iget-object v1, p0, Ltvf;->e:Lwrk;

    .line 16
    .line 17
    invoke-virtual {v1}, Lwrk;->f()Z

    .line 18
    .line 19
    .line 20
    move-result v2

    .line 21
    if-eqz v2, :cond_0

    .line 22
    .line 23
    invoke-static {}, Lskh;->a()Z

    .line 24
    .line 25
    .line 26
    move-result v2

    .line 27
    if-eqz v2, :cond_0

    .line 28
    .line 29
    invoke-virtual {v1}, Lwrk;->b()Ljava/lang/Object;

    .line 30
    .line 31
    .line 32
    move-result-object v0

    .line 33
    iget-object v1, p0, Ltvf;->f:Lycf;

    .line 34
    .line 35
    check-cast v0, Lmfl;

    .line 36
    .line 37
    invoke-virtual {v0}, Lmfl;->a()Lmgt;

    .line 38
    .line 39
    .line 40
    move-result-object v0

    .line 41
    invoke-static {v0}, Lpjh;->bo(Lmgt;)Lycb;

    .line 42
    .line 43
    .line 44
    move-result-object v0

    .line 45
    invoke-static {v0}, Lorm;->i(Lycb;)Lorm;

    .line 46
    .line 47
    .line 48
    move-result-object v0

    .line 49
    const-wide/16 v2, 0x3e8

    .line 50
    .line 51
    invoke-static {v2, v3}, Lj$/time/Duration;->ofMillis(J)Lj$/time/Duration;

    .line 52
    .line 53
    .line 54
    move-result-object v2

    .line 55
    invoke-virtual {v0, v2, v1}, Lorm;->u(Lj$/time/Duration;Ljava/util/concurrent/ScheduledExecutorService;)Lorm;

    .line 56
    .line 57
    .line 58
    move-result-object v0

    .line 59
    new-instance v1, Lspc;

    .line 60
    .line 61
    const/16 v2, 0x10

    .line 62
    .line 63
    invoke-direct {v1, v2}, Lspc;-><init>(I)V

    .line 64
    .line 65
    .line 66
    sget-object v2, Lyav;->a:Lyav;

    .line 67
    .line 68
    invoke-virtual {v0, v1, v2}, Lorm;->s(Lwqz;Ljava/util/concurrent/Executor;)Lorm;

    .line 69
    .line 70
    .line 71
    move-result-object v0

    .line 72
    iput-object v0, p0, Ltvf;->g:Lorm;

    .line 73
    .line 74
    :cond_0
    return-object v0
.end method
