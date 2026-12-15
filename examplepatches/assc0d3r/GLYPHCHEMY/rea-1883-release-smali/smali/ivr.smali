.class public final Livr;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lqkk;
.implements Lotc;
.implements Livh;


# static fields
.field public static final synthetic d:I

.field private static final e:Lj$/time/Duration;


# instance fields
.field public volatile a:Losd;

.field public b:Landroid/content/Context;

.field public c:Z

.field private f:Lycb;

.field private g:Lycb;

.field private final h:Lpmi;

.field private final i:Lphe;

.field private final j:Lqpl;

.field private k:Lj$/time/Instant;

.field private l:Z

.field private final m:Lqhw;


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    const-wide/16 v0, 0x1

    .line 2
    .line 3
    invoke-static {v0, v1}, Lj$/time/Duration;->ofMinutes(J)Lj$/time/Duration;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Livr;->e:Lj$/time/Duration;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Lqhw;)V
    .locals 2

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    sget-object v0, Losd;->a:Losd;

    .line 5
    .line 6
    iput-object v0, p0, Livr;->a:Losd;

    .line 7
    .line 8
    sget-object v0, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 9
    .line 10
    invoke-static {v0}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 11
    .line 12
    .line 13
    move-result-object v1

    .line 14
    iput-object v1, p0, Livr;->f:Lycb;

    .line 15
    .line 16
    invoke-static {v0}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 17
    .line 18
    .line 19
    move-result-object v0

    .line 20
    iput-object v0, p0, Livr;->g:Lycb;

    .line 21
    .line 22
    new-instance v0, Livo;

    .line 23
    .line 24
    invoke-direct {v0, p0}, Livo;-><init>(Livr;)V

    .line 25
    .line 26
    .line 27
    iput-object v0, p0, Livr;->h:Lpmi;

    .line 28
    .line 29
    new-instance v0, Livp;

    .line 30
    .line 31
    invoke-direct {v0, p0}, Livp;-><init>(Livr;)V

    .line 32
    .line 33
    .line 34
    iput-object v0, p0, Livr;->i:Lphe;

    .line 35
    .line 36
    new-instance v0, Lhod;

    .line 37
    .line 38
    const/4 v1, 0x4

    .line 39
    invoke-direct {v0, p0, v1}, Lhod;-><init>(Ljava/lang/Object;I)V

    .line 40
    .line 41
    .line 42
    iput-object v0, p0, Livr;->j:Lqpl;

    .line 43
    .line 44
    iput-object p1, p0, Livr;->m:Lqhw;

    .line 45
    .line 46
    return-void
.end method

.method private final g(Losd;)V
    .locals 0

    .line 1
    iput-object p1, p0, Livr;->a:Losd;

    .line 2
    .line 3
    iget-boolean p0, p0, Livr;->l:Z

    .line 4
    .line 5
    if-eqz p0, :cond_2

    .line 6
    .line 7
    invoke-virtual {p1}, Losd;->b()Z

    .line 8
    .line 9
    .line 10
    move-result p0

    .line 11
    if-eqz p0, :cond_0

    .line 12
    .line 13
    sget-object p0, Lrcj;->b:Lqpc;

    .line 14
    .line 15
    invoke-static {p0}, Lqpg;->g(Lqpc;)Z

    .line 16
    .line 17
    .line 18
    goto :goto_0

    .line 19
    :cond_0
    sget-object p0, Lrcj;->b:Lqpc;

    .line 20
    .line 21
    invoke-static {p0}, Lqpg;->h(Lqpc;)Z

    .line 22
    .line 23
    .line 24
    :goto_0
    invoke-virtual {p1}, Losd;->a()Z

    .line 25
    .line 26
    .line 27
    move-result p0

    .line 28
    if-eqz p0, :cond_1

    .line 29
    .line 30
    sget-object p0, Lrcj;->a:Lqpc;

    .line 31
    .line 32
    invoke-static {p0}, Lqpg;->g(Lqpc;)Z

    .line 33
    .line 34
    .line 35
    goto :goto_1

    .line 36
    :cond_1
    sget-object p0, Lrcj;->a:Lqpc;

    .line 37
    .line 38
    invoke-static {p0}, Lqpg;->h(Lqpc;)Z

    .line 39
    .line 40
    .line 41
    :cond_2
    :goto_1
    return-void
.end method


# virtual methods
.method public final a()Losd;
    .locals 0

    .line 1
    iget-object p0, p0, Livr;->a:Losd;

    .line 2
    .line 3
    return-object p0
.end method

.method public final b(Lqhw;)Lotf;
    .locals 1

    .line 1
    new-instance v0, Liur;

    .line 2
    .line 3
    invoke-direct {v0, p1}, Liur;-><init>(Lqhw;)V

    .line 4
    .line 5
    .line 6
    invoke-virtual {v0}, Liur;->m()V

    .line 7
    .line 8
    .line 9
    new-instance p1, Livt;

    .line 10
    .line 11
    invoke-direct {p1, v0, p0}, Livq;-><init>(Lotf;Livh;)V

    .line 12
    .line 13
    .line 14
    return-object p1
.end method

.method public final c(Z)V
    .locals 2

    .line 1
    iget-object v0, p0, Livr;->a:Losd;

    .line 2
    .line 3
    sget-object v1, Losd;->b:Losd;

    .line 4
    .line 5
    if-ne v0, v1, :cond_0

    .line 6
    .line 7
    if-eqz p1, :cond_2

    .line 8
    .line 9
    const/4 p1, 0x1

    .line 10
    :cond_0
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 11
    .line 12
    .line 13
    move-result-object v0

    .line 14
    iget-object v1, p0, Livr;->k:Lj$/time/Instant;

    .line 15
    .line 16
    if-eqz v1, :cond_1

    .line 17
    .line 18
    if-nez p1, :cond_1

    .line 19
    .line 20
    invoke-static {v1, v0}, Lj$/time/Duration;->between(Lj$/time/temporal/Temporal;Lj$/time/temporal/Temporal;)Lj$/time/Duration;

    .line 21
    .line 22
    .line 23
    move-result-object p1

    .line 24
    sget-object v1, Livr;->e:Lj$/time/Duration;

    .line 25
    .line 26
    invoke-virtual {p1, v1}, Lj$/time/Duration;->compareTo(Lj$/time/Duration;)I

    .line 27
    .line 28
    .line 29
    move-result p1

    .line 30
    if-lez p1, :cond_2

    .line 31
    .line 32
    :cond_1
    iput-object v0, p0, Livr;->k:Lj$/time/Instant;

    .line 33
    .line 34
    invoke-virtual {p0}, Livr;->d()V

    .line 35
    .line 36
    .line 37
    :cond_2
    return-void
.end method

.method public final d()V
    .locals 6

    .line 1
    iget-object v0, p0, Livr;->f:Lycb;

    .line 2
    .line 3
    invoke-interface {v0}, Lycb;->isDone()Z

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    if-eqz v0, :cond_0

    .line 8
    .line 9
    iget-boolean v0, p0, Livr;->l:Z

    .line 10
    .line 11
    if-eqz v0, :cond_0

    .line 12
    .line 13
    iget-object v0, p0, Livr;->m:Lqhw;

    .line 14
    .line 15
    invoke-static {}, Losq;->c()Losq;

    .line 16
    .line 17
    .line 18
    move-result-object v1

    .line 19
    invoke-virtual {v1, v0}, Losq;->d(Lqhw;)Lotg;

    .line 20
    .line 21
    .line 22
    move-result-object v0

    .line 23
    new-instance v1, Lnsz;

    .line 24
    .line 25
    const/4 v2, 0x1

    .line 26
    invoke-direct {v1, p0, v0, v2}, Lnsz;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 27
    .line 28
    .line 29
    invoke-static {}, Lnqa;->a()Lnqa;

    .line 30
    .line 31
    .line 32
    move-result-object v2

    .line 33
    iget-object v2, v2, Lnqa;->c:Lycf;

    .line 34
    .line 35
    invoke-static {v1, v2}, Lxku;->an(Lyag;Ljava/util/concurrent/Executor;)Lycb;

    .line 36
    .line 37
    .line 38
    move-result-object v1

    .line 39
    invoke-static {v1}, Lybv;->v(Lycb;)Lybv;

    .line 40
    .line 41
    .line 42
    move-result-object v1

    .line 43
    new-instance v2, Lfnv;

    .line 44
    .line 45
    const/16 v3, 0x12

    .line 46
    .line 47
    const/4 v4, 0x0

    .line 48
    invoke-direct {v2, p0, v0, v3, v4}, Lfnv;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 49
    .line 50
    .line 51
    sget-object v3, Lnqi;->b:Lnqi;

    .line 52
    .line 53
    invoke-virtual {v1, v2, v3}, Lybv;->w(Lwqz;Ljava/util/concurrent/Executor;)Lybv;

    .line 54
    .line 55
    .line 56
    move-result-object v1

    .line 57
    new-instance v2, Lfnv;

    .line 58
    .line 59
    const/16 v5, 0x13

    .line 60
    .line 61
    invoke-direct {v2, p0, v0, v5, v4}, Lfnv;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 62
    .line 63
    .line 64
    const-class v0, Ljava/lang/Throwable;

    .line 65
    .line 66
    invoke-virtual {v1, v0, v2, v3}, Lybv;->t(Ljava/lang/Class;Lwqz;Ljava/util/concurrent/Executor;)Lybv;

    .line 67
    .line 68
    .line 69
    move-result-object v0

    .line 70
    iput-object v0, p0, Livr;->f:Lycb;

    .line 71
    .line 72
    :cond_0
    return-void
.end method

.method public final synthetic dump(Landroid/util/Printer;Z)V
    .locals 0

    .line 21
    return-void
.end method

.method public final dump(Loby;Landroid/util/Printer;Z)V
    .locals 0

    .line 1
    iget-object p0, p0, Livr;->a:Losd;

    .line 2
    .line 3
    invoke-static {p0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    invoke-static {p0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    const-string p1, "AiCore status: "

    .line 12
    .line 13
    invoke-virtual {p1, p0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 14
    .line 15
    .line 16
    move-result-object p0

    .line 17
    invoke-interface {p2, p0}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 18
    .line 19
    .line 20
    return-void
.end method

.method public final e(Losd;)V
    .locals 1

    .line 1
    iget-object v0, p0, Livr;->a:Losd;

    .line 2
    .line 3
    if-eq v0, p1, :cond_0

    .line 4
    .line 5
    invoke-direct {p0, p1}, Livr;->g(Losd;)V

    .line 6
    .line 7
    .line 8
    :cond_0
    return-void
.end method

.method public final gb(Landroid/content/Context;Lqkv;)V
    .locals 1

    .line 1
    const-string p2, "OnDeviceGenAi.onCreate"

    .line 2
    .line 3
    invoke-static {p2}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    const-string p2, "Must be created on the UI thread"

    .line 7
    .line 8
    :try_start_0
    invoke-static {p2}, Lpjh;->aC(Ljava/lang/String;)V

    .line 9
    .line 10
    .line 11
    iput-object p1, p0, Livr;->b:Landroid/content/Context;

    .line 12
    .line 13
    iget-boolean p1, p0, Livr;->l:Z

    .line 14
    .line 15
    const/4 p2, 0x1

    .line 16
    if-nez p1, :cond_0

    .line 17
    .line 18
    invoke-static {}, Losq;->c()Losq;

    .line 19
    .line 20
    .line 21
    move-result-object p1

    .line 22
    invoke-virtual {p1, p0}, Losq;->f(Lotc;)V

    .line 23
    .line 24
    .line 25
    iput-boolean p2, p0, Livr;->l:Z

    .line 26
    .line 27
    iget-object p1, p0, Livr;->a:Losd;

    .line 28
    .line 29
    invoke-direct {p0, p1}, Livr;->g(Losd;)V

    .line 30
    .line 31
    .line 32
    const/4 p1, 0x3

    .line 33
    invoke-static {p1}, Lrcj;->c(I)V

    .line 34
    .line 35
    .line 36
    invoke-virtual {p0}, Livr;->d()V

    .line 37
    .line 38
    .line 39
    :cond_0
    invoke-virtual {p0, p2}, Livr;->c(Z)V

    .line 40
    .line 41
    .line 42
    iget-object p1, p0, Livr;->h:Lpmi;

    .line 43
    .line 44
    sget-object p2, Lnqi;->b:Lnqi;

    .line 45
    .line 46
    invoke-virtual {p1, p2}, Lpmi;->e(Ljava/util/concurrent/Executor;)V

    .line 47
    .line 48
    .line 49
    iget-object p1, p0, Livr;->i:Lphe;

    .line 50
    .line 51
    invoke-virtual {p1, p2}, Lphe;->f(Ljava/util/concurrent/Executor;)V

    .line 52
    .line 53
    .line 54
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 55
    .line 56
    .line 57
    move-result-object p1

    .line 58
    iget-object p0, p0, Livr;->j:Lqpl;

    .line 59
    .line 60
    const-class v0, Liuu;

    .line 61
    .line 62
    invoke-virtual {p1, p0, v0, p2}, Lqpm;->a(Lqpl;Ljava/lang/Class;Ljava/util/concurrent/Executor;)Lqph;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 63
    .line 64
    .line 65
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 66
    .line 67
    .line 68
    return-void

    .line 69
    :catchall_0
    move-exception p0

    .line 70
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 71
    .line 72
    .line 73
    throw p0
.end method

.method public final gc()V
    .locals 3

    .line 1
    const-string v0, "OnDeviceGenAi.onDestroy"

    .line 2
    .line 3
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    const-string v0, "Must be created on the UI thread"

    .line 7
    .line 8
    :try_start_0
    invoke-static {v0}, Lpjh;->aC(Ljava/lang/String;)V

    .line 9
    .line 10
    .line 11
    iget-object v0, p0, Livr;->h:Lpmi;

    .line 12
    .line 13
    invoke-virtual {v0}, Lpmi;->g()V

    .line 14
    .line 15
    .line 16
    iget-object v0, p0, Livr;->i:Lphe;

    .line 17
    .line 18
    invoke-virtual {v0}, Lphe;->h()V

    .line 19
    .line 20
    .line 21
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 22
    .line 23
    .line 24
    move-result-object v0

    .line 25
    iget-object v1, p0, Livr;->j:Lqpl;

    .line 26
    .line 27
    const-class v2, Liuu;

    .line 28
    .line 29
    invoke-virtual {v0, v1, v2}, Lqpm;->g(Lqpl;Ljava/lang/Class;)V

    .line 30
    .line 31
    .line 32
    iget-boolean v0, p0, Livr;->l:Z

    .line 33
    .line 34
    if-eqz v0, :cond_0

    .line 35
    .line 36
    invoke-static {}, Losq;->c()Losq;

    .line 37
    .line 38
    .line 39
    move-result-object v0

    .line 40
    const-class v1, Livr;

    .line 41
    .line 42
    invoke-virtual {v0, v1}, Losq;->g(Ljava/lang/Class;)V

    .line 43
    .line 44
    .line 45
    const/4 v0, 0x3

    .line 46
    invoke-static {v0}, Lrcj;->d(I)V

    .line 47
    .line 48
    .line 49
    const/4 v0, 0x0

    .line 50
    iput-boolean v0, p0, Livr;->l:Z
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 51
    .line 52
    :cond_0
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 53
    .line 54
    .line 55
    return-void

    .line 56
    :catchall_0
    move-exception p0

    .line 57
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 58
    .line 59
    .line 60
    throw p0
.end method

.method public final getDumpableTag()Ljava/lang/String;
    .locals 0

    .line 1
    const-string p0, "OnDeviceGenAi"

    .line 2
    .line 3
    return-object p0
.end method

.method public final h()V
    .locals 5

    .line 1
    iget-object v0, p0, Livr;->a:Losd;

    .line 2
    .line 3
    sget-object v1, Losd;->b:Losd;

    .line 4
    .line 5
    if-eq v0, v1, :cond_1

    .line 6
    .line 7
    iget-object v0, p0, Livr;->g:Lycb;

    .line 8
    .line 9
    invoke-interface {v0}, Lycb;->isDone()Z

    .line 10
    .line 11
    .line 12
    move-result v0

    .line 13
    if-eqz v0, :cond_1

    .line 14
    .line 15
    iget-object v0, p0, Livr;->m:Lqhw;

    .line 16
    .line 17
    invoke-static {}, Losq;->c()Losq;

    .line 18
    .line 19
    .line 20
    move-result-object v1

    .line 21
    invoke-virtual {v1, v0}, Losq;->d(Lqhw;)Lotg;

    .line 22
    .line 23
    .line 24
    move-result-object v0

    .line 25
    move-object v1, v0

    .line 26
    check-cast v1, Losp;

    .line 27
    .line 28
    iget-object v1, v1, Losp;->a:Lotf;

    .line 29
    .line 30
    instance-of v2, v1, Livq;

    .line 31
    .line 32
    if-nez v2, :cond_0

    .line 33
    .line 34
    invoke-static {v0}, Lnia;->a(Ljava/lang/AutoCloseable;)V

    .line 35
    .line 36
    .line 37
    goto :goto_0

    .line 38
    :cond_0
    check-cast v1, Livq;

    .line 39
    .line 40
    iget-object v1, v1, Livq;->a:Lotf;

    .line 41
    .line 42
    iget-object v2, p0, Livr;->b:Landroid/content/Context;

    .line 43
    .line 44
    check-cast v1, Liur;

    .line 45
    .line 46
    invoke-virtual {v1, v2}, Liur;->l(Landroid/content/Context;)Lycb;

    .line 47
    .line 48
    .line 49
    move-result-object v1

    .line 50
    invoke-static {v1}, Lybv;->v(Lycb;)Lybv;

    .line 51
    .line 52
    .line 53
    move-result-object v1

    .line 54
    new-instance v2, Lfnv;

    .line 55
    .line 56
    const/16 v3, 0x11

    .line 57
    .line 58
    const/4 v4, 0x0

    .line 59
    invoke-direct {v2, p0, v0, v3, v4}, Lfnv;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 60
    .line 61
    .line 62
    sget-object v3, Lnqi;->b:Lnqi;

    .line 63
    .line 64
    invoke-virtual {v1, v2, v3}, Lybv;->w(Lwqz;Ljava/util/concurrent/Executor;)Lybv;

    .line 65
    .line 66
    .line 67
    move-result-object v1

    .line 68
    new-instance v2, Lisx;

    .line 69
    .line 70
    const/4 v4, 0x6

    .line 71
    invoke-direct {v2, v0, v4}, Lisx;-><init>(Ljava/lang/Object;I)V

    .line 72
    .line 73
    .line 74
    const-class v0, Ljava/lang/Throwable;

    .line 75
    .line 76
    invoke-virtual {v1, v0, v2, v3}, Lybv;->t(Ljava/lang/Class;Lwqz;Ljava/util/concurrent/Executor;)Lybv;

    .line 77
    .line 78
    .line 79
    move-result-object v0

    .line 80
    iput-object v0, p0, Livr;->g:Lycb;

    .line 81
    .line 82
    :cond_1
    :goto_0
    return-void
.end method

.method public final j()Z
    .locals 0

    .line 1
    const/4 p0, 0x1

    .line 2
    return p0
.end method

.method public final k()Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return p0
.end method

.method public final l()I
    .locals 0

    .line 1
    const/4 p0, 0x2

    .line 2
    return p0
.end method

.method public final synthetic supportDumpOnWorkerThread()Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return p0
.end method
