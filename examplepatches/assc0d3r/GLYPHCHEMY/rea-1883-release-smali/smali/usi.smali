.class public final Lusi;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field private static final b:Lusi;

.field private static volatile c:Z

.field private static volatile d:Lusi;


# instance fields
.field public final a:Lusj;


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    new-instance v0, Lusi;

    .line 2
    .line 3
    new-instance v1, Lush;

    .line 4
    .line 5
    invoke-direct {v1}, Ljava/lang/Object;-><init>()V

    .line 6
    .line 7
    .line 8
    invoke-direct {v0, v1}, Lusi;-><init>(Lusj;)V

    .line 9
    .line 10
    .line 11
    sput-object v0, Lusi;->b:Lusi;

    .line 12
    .line 13
    const/4 v1, 0x1

    .line 14
    sput-boolean v1, Lusi;->c:Z

    .line 15
    .line 16
    sput-object v0, Lusi;->d:Lusi;

    .line 17
    .line 18
    return-void
.end method

.method public constructor <init>(Lusj;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lusi;->a:Lusj;

    .line 5
    .line 6
    return-void
.end method

.method public static a()Lusi;
    .locals 5

    .line 1
    sget-object v0, Lusi;->d:Lusi;

    .line 2
    .line 3
    sget-object v1, Lusi;->b:Lusi;

    .line 4
    .line 5
    if-ne v0, v1, :cond_1

    .line 6
    .line 7
    sget-boolean v0, Lusi;->c:Z

    .line 8
    .line 9
    if-eqz v0, :cond_1

    .line 10
    .line 11
    const/4 v0, 0x0

    .line 12
    sput-boolean v0, Lusi;->c:Z

    .line 13
    .line 14
    sget-object v0, Lusp;->a:Lxhg;

    .line 15
    .line 16
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 17
    .line 18
    .line 19
    move-result-object v0

    .line 20
    check-cast v0, Lxhd;

    .line 21
    .line 22
    invoke-static {}, Ljava/lang/Math;->random()D

    .line 23
    .line 24
    .line 25
    move-result-wide v1

    .line 26
    const-wide v3, 0x3f847ae147ae147bL    # 0.01

    .line 27
    .line 28
    .line 29
    .line 30
    .line 31
    cmpg-double v1, v1, v3

    .line 32
    .line 33
    if-gez v1, :cond_0

    .line 34
    .line 35
    sget-object v1, Lxii;->d:Lxii;

    .line 36
    .line 37
    goto :goto_0

    .line 38
    :cond_0
    sget-object v1, Lxii;->e:Lxii;

    .line 39
    .line 40
    :goto_0
    invoke-interface {v0, v1}, Lxhd;->k(Lxii;)Lxhu;

    .line 41
    .line 42
    .line 43
    move-result-object v0

    .line 44
    check-cast v0, Lxhd;

    .line 45
    .line 46
    const/16 v1, 0xb6

    .line 47
    .line 48
    const-string v2, "Primes.java"

    .line 49
    .line 50
    const-string v3, "com/google/android/libraries/performance/primes/Primes"

    .line 51
    .line 52
    const-string v4, "get"

    .line 53
    .line 54
    invoke-interface {v0, v3, v4, v1, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 55
    .line 56
    .line 57
    move-result-object v0

    .line 58
    check-cast v0, Lxhd;

    .line 59
    .line 60
    const-string v1, "Primes not initialized, returning default (no-op) Primes instance which will ignore all calls. Please call Primes.initialize(...) before using any Primes API."

    .line 61
    .line 62
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 63
    .line 64
    .line 65
    :cond_1
    sget-object v0, Lusi;->d:Lusi;

    .line 66
    .line 67
    return-object v0
.end method

.method static declared-synchronized b(Lusi;)V
    .locals 3

    .line 1
    const-class v0, Lusi;

    .line 2
    .line 3
    monitor-enter v0

    .line 4
    :try_start_0
    sget-object v1, Lusi;->d:Lusi;

    .line 5
    .line 6
    sget-object v2, Lusi;->b:Lusi;

    .line 7
    .line 8
    if-ne v1, v2, :cond_0

    .line 9
    .line 10
    sput-object p0, Lusi;->d:Lusi;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 11
    .line 12
    :cond_0
    monitor-exit v0

    .line 13
    return-void

    .line 14
    :goto_0
    :try_start_1
    monitor-exit v0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 15
    throw p0

    .line 16
    :catchall_0
    move-exception p0

    .line 17
    goto :goto_0
.end method


# virtual methods
.method public final c(Luzw;)V
    .locals 0

    .line 1
    iget-object p0, p0, Lusi;->a:Lusj;

    .line 2
    .line 3
    invoke-interface {p0, p1}, Lusj;->b(Luzw;)V

    .line 4
    .line 5
    .line 6
    return-void
.end method
