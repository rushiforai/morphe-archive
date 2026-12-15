.class public abstract Laasx;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/lang/AutoCloseable;


# static fields
.field public static final synthetic g:I


# instance fields
.field private final a:I

.field public final b:Lepa;

.field public final c:Laasu;

.field public volatile d:Lepi;

.field public e:Leph;

.field public f:Z

.field private final h:I


# direct methods
.method static constructor <clinit>()V
    .locals 4

    .line 1
    const/16 v0, 0x286

    .line 2
    .line 3
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    const/16 v1, 0x28d

    .line 8
    .line 9
    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 10
    .line 11
    .line 12
    move-result-object v1

    .line 13
    const/16 v2, 0x285

    .line 14
    .line 15
    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 16
    .line 17
    .line 18
    move-result-object v2

    .line 19
    const/16 v3, 0x28b

    .line 20
    .line 21
    invoke-static {v3}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 22
    .line 23
    .line 24
    move-result-object v3

    .line 25
    invoke-static {v0, v1, v2, v3}, Lxaf;->s(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Lxaf;

    .line 26
    .line 27
    .line 28
    return-void
.end method

.method protected constructor <init>(IILaasu;)V
    .locals 3

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    const/4 v0, 0x1

    .line 5
    iput-boolean v0, p0, Laasx;->f:Z

    .line 6
    .line 7
    invoke-static {}, Lzxg;->b()Lzxg;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    invoke-virtual {v0}, Lzxg;->a()Landroid/content/Context;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    invoke-static {v0}, Lepf;->a(Landroid/content/Context;)Lepc;

    .line 16
    .line 17
    .line 18
    move-result-object v0

    .line 19
    const-wide/16 v1, 0xa

    .line 20
    .line 21
    invoke-static {v1, v2}, Lj$/time/Duration;->ofMinutes(J)Lj$/time/Duration;

    .line 22
    .line 23
    .line 24
    move-result-object v1

    .line 25
    invoke-virtual {v0, v1}, Lepc;->b(Lj$/time/Duration;)V

    .line 26
    .line 27
    .line 28
    invoke-virtual {v0}, Lepc;->a()Lepf;

    .line 29
    .line 30
    .line 31
    move-result-object v0

    .line 32
    new-instance v1, Leqb;

    .line 33
    .line 34
    invoke-direct {v1, v0}, Leqb;-><init>(Lepf;)V

    .line 35
    .line 36
    .line 37
    iput-object v1, p0, Laasx;->b:Lepa;

    .line 38
    .line 39
    iput p1, p0, Laasx;->a:I

    .line 40
    .line 41
    iput p2, p0, Laasx;->h:I

    .line 42
    .line 43
    iput-object p3, p0, Laasx;->c:Laasu;

    .line 44
    .line 45
    invoke-interface {p3}, Laasu;->b()V

    .line 46
    .line 47
    .line 48
    return-void
.end method

.method private final b(Lycb;Laasw;)Lycb;
    .locals 2

    .line 1
    new-instance v0, Lvos;

    .line 2
    .line 3
    const/4 v1, 0x5

    .line 4
    invoke-direct {v0, p2, v1}, Lvos;-><init>(Ljava/lang/Object;I)V

    .line 5
    .line 6
    .line 7
    iget-object p0, p0, Laasx;->b:Lepa;

    .line 8
    .line 9
    check-cast p0, Leqb;

    .line 10
    .line 11
    iget-object p0, p0, Leqb;->d:Lyce;

    .line 12
    .line 13
    const-class p2, Ljava/lang/Throwable;

    .line 14
    .line 15
    invoke-static {p1, p2, v0, p0}, Lxzi;->g(Lycb;Ljava/lang/Class;Lyah;Ljava/util/concurrent/Executor;)Lycb;

    .line 16
    .line 17
    .line 18
    move-result-object p0

    .line 19
    return-object p0
.end method

.method public static e(Lepi;)I
    .locals 0

    .line 1
    if-eqz p0, :cond_0

    .line 2
    .line 3
    iget p0, p0, Lepi;->d:I

    .line 4
    .line 5
    goto :goto_0

    .line 6
    :cond_0
    const/4 p0, -0x1

    .line 7
    :goto_0
    return p0
.end method

.method private final declared-synchronized m()Lycb;
    .locals 3

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    iget-object v0, p0, Laasx;->d:Lepi;

    .line 3
    .line 4
    if-eqz v0, :cond_0

    .line 5
    .line 6
    iget-object v0, p0, Laasx;->d:Lepi;

    .line 7
    .line 8
    invoke-static {v0}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 9
    .line 10
    .line 11
    move-result-object v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 12
    monitor-exit p0

    .line 13
    goto :goto_0

    .line 14
    :cond_0
    :try_start_1
    iget-object v0, p0, Laasx;->b:Lepa;

    .line 15
    .line 16
    move-object v1, v0

    .line 17
    check-cast v1, Leqb;

    .line 18
    .line 19
    iget-object v1, v1, Leqb;->e:Landroid/content/Context;

    .line 20
    .line 21
    invoke-static {v1}, Lzuz;->a(Landroid/content/Context;)Z

    .line 22
    .line 23
    .line 24
    move-result v1

    .line 25
    if-nez v1, :cond_1

    .line 26
    .line 27
    new-instance v0, Lzxv;

    .line 28
    .line 29
    const/4 v1, 0x0

    .line 30
    const/16 v2, -0x65

    .line 31
    .line 32
    invoke-direct {v0, v1, v2}, Lzxv;-><init>(Ljava/lang/Throwable;I)V

    .line 33
    .line 34
    .line 35
    invoke-static {v0}, Lxku;->ah(Ljava/lang/Throwable;)Lycb;

    .line 36
    .line 37
    .line 38
    move-result-object v0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 39
    monitor-exit p0

    .line 40
    goto :goto_0

    .line 41
    :cond_1
    :try_start_2
    iget v1, p0, Laasx;->a:I

    .line 42
    .line 43
    iget v2, p0, Laasx;->h:I

    .line 44
    .line 45
    invoke-interface {v0, v1, v2}, Lepa;->b(II)Lycb;

    .line 46
    .line 47
    .line 48
    move-result-object v1

    .line 49
    new-instance v2, Laasn;

    .line 50
    .line 51
    invoke-direct {v2, p0}, Laasn;-><init>(Laasx;)V

    .line 52
    .line 53
    .line 54
    check-cast v0, Leqb;

    .line 55
    .line 56
    iget-object v0, v0, Leqb;->d:Lyce;

    .line 57
    .line 58
    invoke-static {v1, v2, v0}, Lyab;->f(Lycb;Lwqz;Ljava/util/concurrent/Executor;)Lycb;

    .line 59
    .line 60
    .line 61
    move-result-object v0
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 62
    monitor-exit p0

    .line 63
    :goto_0
    return-object v0

    .line 64
    :goto_1
    :try_start_3
    monitor-exit p0
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_0

    .line 65
    throw v0

    .line 66
    :catchall_0
    move-exception v0

    .line 67
    goto :goto_1
.end method


# virtual methods
.method public abstract a(Lepa;Lepi;)Leph;
.end method

.method public abstract c(Ljava/lang/Object;Lzxw;)Ljava/lang/Object;
.end method

.method public final close()V
    .locals 1

    .line 1
    iget-object v0, p0, Laasx;->b:Lepa;

    .line 2
    .line 3
    check-cast v0, Leqb;

    .line 4
    .line 5
    invoke-virtual {v0}, Leqb;->f()V

    .line 6
    .line 7
    .line 8
    const/4 v0, 0x1

    .line 9
    iput-boolean v0, p0, Laasx;->f:Z

    .line 10
    .line 11
    iget-object p0, p0, Laasx;->c:Laasu;

    .line 12
    .line 13
    invoke-interface {p0}, Laasu;->a()V

    .line 14
    .line 15
    .line 16
    return-void
.end method

.method protected abstract d(Ljava/lang/Object;)Ljava/lang/Object;
.end method

.method protected final f(Lycb;)Lycb;
    .locals 1

    .line 1
    sget-object v0, Laasw;->b:Laasw;

    .line 2
    .line 3
    invoke-direct {p0, p1, v0}, Laasx;->b(Lycb;Laasw;)Lycb;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    return-object p0
.end method

.method public final g()Lycb;
    .locals 4

    .line 1
    iget-object v0, p0, Laasx;->b:Lepa;

    .line 2
    .line 3
    check-cast v0, Leqb;

    .line 4
    .line 5
    iget-object v1, v0, Leqb;->e:Landroid/content/Context;

    .line 6
    .line 7
    invoke-static {v1}, Lzuz;->a(Landroid/content/Context;)Z

    .line 8
    .line 9
    .line 10
    move-result v1

    .line 11
    if-nez v1, :cond_0

    .line 12
    .line 13
    const/4 p0, 0x0

    .line 14
    invoke-static {p0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 15
    .line 16
    .line 17
    move-result-object p0

    .line 18
    invoke-static {p0}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 19
    .line 20
    .line 21
    move-result-object p0

    .line 22
    goto :goto_0

    .line 23
    :cond_0
    invoke-direct {p0}, Laasx;->m()Lycb;

    .line 24
    .line 25
    .line 26
    move-result-object v1

    .line 27
    new-instance v2, Lvos;

    .line 28
    .line 29
    const/4 v3, 0x6

    .line 30
    invoke-direct {v2, p0, v3}, Lvos;-><init>(Ljava/lang/Object;I)V

    .line 31
    .line 32
    .line 33
    iget-object v0, v0, Leqb;->d:Lyce;

    .line 34
    .line 35
    invoke-static {v1, v2, v0}, Lyab;->g(Lycb;Lyah;Ljava/util/concurrent/Executor;)Lycb;

    .line 36
    .line 37
    .line 38
    move-result-object v0

    .line 39
    invoke-virtual {p0, v0}, Laasx;->f(Lycb;)Lycb;

    .line 40
    .line 41
    .line 42
    move-result-object p0

    .line 43
    :goto_0
    return-object p0
.end method

.method protected final h()Lycb;
    .locals 3

    .line 1
    iget-object v0, p0, Laasx;->e:Leph;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-static {v0}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    goto :goto_0

    .line 10
    :cond_0
    invoke-direct {p0}, Laasx;->m()Lycb;

    .line 11
    .line 12
    .line 13
    move-result-object v0

    .line 14
    new-instance v1, Lubq;

    .line 15
    .line 16
    const/16 v2, 0x14

    .line 17
    .line 18
    invoke-direct {v1, p0, v2}, Lubq;-><init>(Ljava/lang/Object;I)V

    .line 19
    .line 20
    .line 21
    iget-object p0, p0, Laasx;->b:Lepa;

    .line 22
    .line 23
    check-cast p0, Leqb;

    .line 24
    .line 25
    iget-object p0, p0, Leqb;->d:Lyce;

    .line 26
    .line 27
    invoke-static {v0, v1, p0}, Lyab;->f(Lycb;Lwqz;Ljava/util/concurrent/Executor;)Lycb;

    .line 28
    .line 29
    .line 30
    move-result-object p0

    .line 31
    :goto_0
    return-object p0
.end method

.method public final i()Lycb;
    .locals 3

    .line 1
    invoke-direct {p0}, Laasx;->m()Lycb;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    new-instance v1, Lvnj;

    .line 6
    .line 7
    const/16 v2, 0xa

    .line 8
    .line 9
    invoke-direct {v1, v2}, Lvnj;-><init>(I)V

    .line 10
    .line 11
    .line 12
    iget-object v2, p0, Laasx;->b:Lepa;

    .line 13
    .line 14
    check-cast v2, Leqb;

    .line 15
    .line 16
    iget-object v2, v2, Leqb;->d:Lyce;

    .line 17
    .line 18
    invoke-static {v0, v1, v2}, Lyab;->f(Lycb;Lwqz;Ljava/util/concurrent/Executor;)Lycb;

    .line 19
    .line 20
    .line 21
    move-result-object v0

    .line 22
    invoke-virtual {p0, v0}, Laasx;->f(Lycb;)Lycb;

    .line 23
    .line 24
    .line 25
    move-result-object p0

    .line 26
    return-object p0
.end method

.method public final j()Lycb;
    .locals 3

    .line 1
    invoke-virtual {p0}, Laasx;->h()Lycb;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    new-instance v1, Ltir;

    .line 6
    .line 7
    const/16 v2, 0xb

    .line 8
    .line 9
    invoke-direct {v1, v2}, Ltir;-><init>(I)V

    .line 10
    .line 11
    .line 12
    iget-object v2, p0, Laasx;->b:Lepa;

    .line 13
    .line 14
    check-cast v2, Leqb;

    .line 15
    .line 16
    iget-object v2, v2, Leqb;->d:Lyce;

    .line 17
    .line 18
    invoke-static {v0, v1, v2}, Lyab;->g(Lycb;Lyah;Ljava/util/concurrent/Executor;)Lycb;

    .line 19
    .line 20
    .line 21
    move-result-object v0

    .line 22
    invoke-virtual {p0, v0}, Laasx;->f(Lycb;)Lycb;

    .line 23
    .line 24
    .line 25
    move-result-object p0

    .line 26
    return-object p0
.end method

.method public final k(Ljava/lang/Object;Lzxw;)Lycb;
    .locals 9

    .line 1
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtime()J

    .line 2
    .line 3
    .line 4
    move-result-wide v3

    .line 5
    new-instance v2, Ljava/util/concurrent/atomic/AtomicLong;

    .line 6
    .line 7
    invoke-direct {v2}, Ljava/util/concurrent/atomic/AtomicLong;-><init>()V

    .line 8
    .line 9
    .line 10
    if-eqz p2, :cond_0

    .line 11
    .line 12
    new-instance v0, Laass;

    .line 13
    .line 14
    move-object v1, p0

    .line 15
    move-object v5, p2

    .line 16
    invoke-direct/range {v0 .. v5}, Laass;-><init>(Laasx;Ljava/util/concurrent/atomic/AtomicLong;JLzxw;)V

    .line 17
    .line 18
    .line 19
    move-object p0, v2

    .line 20
    move-wide v7, v3

    .line 21
    goto :goto_0

    .line 22
    :cond_0
    move-object v1, p0

    .line 23
    move-object p0, v2

    .line 24
    move-wide v7, v3

    .line 25
    const/4 v0, 0x0

    .line 26
    :goto_0
    move-object v4, v0

    .line 27
    invoke-virtual {v1}, Laasx;->h()Lycb;

    .line 28
    .line 29
    .line 30
    move-result-object p2

    .line 31
    move-object v2, v1

    .line 32
    new-instance v1, Luaw;

    .line 33
    .line 34
    const/16 v5, 0xe

    .line 35
    .line 36
    const/4 v6, 0x0

    .line 37
    move-object v3, p1

    .line 38
    invoke-direct/range {v1 .. v6}, Luaw;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 39
    .line 40
    .line 41
    move-object p1, v1

    .line 42
    move-object v1, v2

    .line 43
    iget-object v0, v1, Laasx;->b:Lepa;

    .line 44
    .line 45
    check-cast v0, Leqb;

    .line 46
    .line 47
    iget-object v6, v0, Leqb;->d:Lyce;

    .line 48
    .line 49
    invoke-static {p2, p1, v6}, Lyab;->g(Lycb;Lyah;Ljava/util/concurrent/Executor;)Lycb;

    .line 50
    .line 51
    .line 52
    move-result-object p1

    .line 53
    new-instance v0, Laaso;

    .line 54
    .line 55
    move-object v2, p0

    .line 56
    move-object v5, v3

    .line 57
    move-wide v3, v7

    .line 58
    invoke-direct/range {v0 .. v5}, Laaso;-><init>(Laasx;Ljava/util/concurrent/atomic/AtomicLong;JLjava/lang/Object;)V

    .line 59
    .line 60
    .line 61
    invoke-static {p1, v0, v6}, Lyab;->f(Lycb;Lwqz;Ljava/util/concurrent/Executor;)Lycb;

    .line 62
    .line 63
    .line 64
    move-result-object p0

    .line 65
    new-instance p1, Laasp;

    .line 66
    .line 67
    invoke-direct {p1, v1}, Laasp;-><init>(Laasx;)V

    .line 68
    .line 69
    .line 70
    invoke-direct {v1, p0, p1}, Laasx;->b(Lycb;Laasw;)Lycb;

    .line 71
    .line 72
    .line 73
    move-result-object p0

    .line 74
    return-object p0
.end method

.method public final l(Livv;)Lycb;
    .locals 2

    .line 1
    invoke-direct {p0}, Laasx;->m()Lycb;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    new-instance v1, Laasq;

    .line 6
    .line 7
    invoke-direct {v1, p0, p1}, Laasq;-><init>(Laasx;Livv;)V

    .line 8
    .line 9
    .line 10
    iget-object p1, p0, Laasx;->b:Lepa;

    .line 11
    .line 12
    check-cast p1, Leqb;

    .line 13
    .line 14
    iget-object p1, p1, Leqb;->d:Lyce;

    .line 15
    .line 16
    invoke-static {v0, v1, p1}, Lyab;->g(Lycb;Lyah;Ljava/util/concurrent/Executor;)Lycb;

    .line 17
    .line 18
    .line 19
    move-result-object p1

    .line 20
    invoke-virtual {p0, p1}, Laasx;->f(Lycb;)Lycb;

    .line 21
    .line 22
    .line 23
    move-result-object p0

    .line 24
    return-object p0
.end method
