.class public final Lqvk;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lqkk;


# instance fields
.field public a:Z

.field public b:Z

.field public c:J

.field public d:Lycb;

.field public e:Lqzm;

.field private f:Lpmi;

.field private g:Lqvo;

.field private h:Lqzl;

.field private i:Lomh;

.field private j:Lomf;


# direct methods
.method public constructor <init>()V
    .locals 2

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    const-wide/16 v0, -0x1

    .line 5
    .line 6
    iput-wide v0, p0, Lqvk;->c:J

    .line 7
    .line 8
    return-void
.end method

.method private final c()V
    .locals 2

    .line 1
    iget-object v0, p0, Lqvk;->d:Lycb;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    const/4 v1, 0x0

    .line 6
    invoke-interface {v0, v1}, Lycb;->cancel(Z)Z

    .line 7
    .line 8
    .line 9
    const/4 v0, 0x0

    .line 10
    iput-object v0, p0, Lqvk;->d:Lycb;

    .line 11
    .line 12
    :cond_0
    return-void
.end method


# virtual methods
.method public final a()V
    .locals 3

    .line 1
    const/4 v0, 0x0

    .line 2
    iput-boolean v0, p0, Lqvk;->b:Z

    .line 3
    .line 4
    const-wide/16 v1, -0x1

    .line 5
    .line 6
    iput-wide v1, p0, Lqvk;->c:J

    .line 7
    .line 8
    invoke-direct {p0}, Lqvk;->c()V

    .line 9
    .line 10
    .line 11
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 12
    .line 13
    .line 14
    move-result-object p0

    .line 15
    new-instance v1, Lmtw;

    .line 16
    .line 17
    invoke-direct {v1, v0}, Lmtw;-><init>(Z)V

    .line 18
    .line 19
    .line 20
    const-string v0, "ForceShowVkNotification.disableForceVk->NotificationCenter.notify"

    .line 21
    .line 22
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 23
    .line 24
    .line 25
    :try_start_0
    invoke-virtual {p0, v1}, Lqpm;->k(Lqph;)Z
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 26
    .line 27
    .line 28
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 29
    .line 30
    .line 31
    invoke-static {}, Lplu;->a()V

    .line 32
    .line 33
    .line 34
    return-void

    .line 35
    :catchall_0
    move-exception p0

    .line 36
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 37
    .line 38
    .line 39
    throw p0
.end method

.method public final b()V
    .locals 5

    .line 1
    invoke-direct {p0}, Lqvk;->c()V

    .line 2
    .line 3
    .line 4
    sget-object v0, Lnqi;->b:Lnqi;

    .line 5
    .line 6
    new-instance v1, Lqsb;

    .line 7
    .line 8
    const/4 v2, 0x7

    .line 9
    invoke-direct {v1, p0, v2}, Lqsb;-><init>(Ljava/lang/Object;I)V

    .line 10
    .line 11
    .line 12
    const-wide/16 v2, 0xfa

    .line 13
    .line 14
    sget-object v4, Ljava/util/concurrent/TimeUnit;->MILLISECONDS:Ljava/util/concurrent/TimeUnit;

    .line 15
    .line 16
    invoke-interface {v0, v1, v2, v3, v4}, Lycf;->a(Ljava/lang/Runnable;JLjava/util/concurrent/TimeUnit;)Lycd;

    .line 17
    .line 18
    .line 19
    move-result-object v0

    .line 20
    iput-object v0, p0, Lqvk;->d:Lycb;

    .line 21
    .line 22
    return-void
.end method

.method public final synthetic dump(Landroid/util/Printer;Z)V
    .locals 0

    .line 1
    return-void
.end method

.method public final synthetic dump(Loby;Landroid/util/Printer;Z)V
    .locals 0

    .line 2
    return-void
.end method

.method public final gb(Landroid/content/Context;Lqkv;)V
    .locals 2

    .line 1
    const-string p2, "PkSimulatorModule.onCreate"

    .line 2
    .line 3
    invoke-static {p2}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    :try_start_0
    invoke-static {p1}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 7
    .line 8
    .line 9
    move-result-object p2

    .line 10
    iput-object p2, p0, Lqvk;->e:Lqzm;

    .line 11
    .line 12
    new-instance p2, Lqvj;

    .line 13
    .line 14
    invoke-direct {p2, p0}, Lqvj;-><init>(Lqvk;)V

    .line 15
    .line 16
    .line 17
    iput-object p2, p0, Lqvk;->f:Lpmi;

    .line 18
    .line 19
    sget-object v0, Lnqi;->a:Lnqi;

    .line 20
    .line 21
    invoke-virtual {p2, v0}, Lpmi;->f(Ljava/util/concurrent/Executor;)V

    .line 22
    .line 23
    .line 24
    new-instance p2, Lqvh;

    .line 25
    .line 26
    const/4 v1, 0x0

    .line 27
    invoke-direct {p2, p0, v1}, Lqvh;-><init>(Ljava/lang/Object;I)V

    .line 28
    .line 29
    .line 30
    iput-object p2, p0, Lqvk;->g:Lqvo;

    .line 31
    .line 32
    invoke-static {p2, v0}, Lrfl;->r(Lqvo;Ljava/util/concurrent/Executor;)V

    .line 33
    .line 34
    .line 35
    new-instance p2, Lqvi;

    .line 36
    .line 37
    invoke-direct {p2}, Ljava/lang/Object;-><init>()V

    .line 38
    .line 39
    .line 40
    iput-object p2, p0, Lqvk;->h:Lqzl;

    .line 41
    .line 42
    iget-object v0, p0, Lqvk;->e:Lqzm;

    .line 43
    .line 44
    const v1, 0x7f14095f

    .line 45
    .line 46
    .line 47
    invoke-virtual {v0, p2, v1}, Lqzm;->Z(Lqzl;I)V

    .line 48
    .line 49
    .line 50
    invoke-static {p1}, Lrom;->j(Landroid/content/Context;)Lrom;

    .line 51
    .line 52
    .line 53
    move-result-object p1

    .line 54
    invoke-virtual {p1}, Lrom;->a()Lomh;

    .line 55
    .line 56
    .line 57
    move-result-object p1

    .line 58
    iput-object p1, p0, Lqvk;->i:Lomh;

    .line 59
    .line 60
    new-instance p1, Lfga;

    .line 61
    .line 62
    const/16 p2, 0xb

    .line 63
    .line 64
    invoke-direct {p1, p0, p2}, Lfga;-><init>(Ljava/lang/Object;I)V

    .line 65
    .line 66
    .line 67
    iput-object p1, p0, Lqvk;->j:Lomf;

    .line 68
    .line 69
    iget-object p0, p0, Lqvk;->i:Lomh;

    .line 70
    .line 71
    invoke-interface {p0, p1}, Lomh;->i(Lomf;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 72
    .line 73
    .line 74
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 75
    .line 76
    .line 77
    return-void

    .line 78
    :catchall_0
    move-exception p0

    .line 79
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 80
    .line 81
    .line 82
    throw p0
.end method

.method public final gc()V
    .locals 3

    .line 1
    const-string v0, "PkSimulatorModule.onDestroy"

    .line 2
    .line 3
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    :try_start_0
    iget-object v0, p0, Lqvk;->f:Lpmi;

    .line 7
    .line 8
    const/4 v1, 0x0

    .line 9
    if-eqz v0, :cond_0

    .line 10
    .line 11
    invoke-virtual {v0}, Lpmi;->g()V

    .line 12
    .line 13
    .line 14
    iput-object v1, p0, Lqvk;->f:Lpmi;

    .line 15
    .line 16
    :cond_0
    iget-object v0, p0, Lqvk;->g:Lqvo;

    .line 17
    .line 18
    if-eqz v0, :cond_1

    .line 19
    .line 20
    invoke-static {v0}, Lrfl;->s(Lqvo;)V

    .line 21
    .line 22
    .line 23
    iput-object v1, p0, Lqvk;->g:Lqvo;

    .line 24
    .line 25
    :cond_1
    iget-object v0, p0, Lqvk;->h:Lqzl;

    .line 26
    .line 27
    if-eqz v0, :cond_2

    .line 28
    .line 29
    iget-object v2, p0, Lqvk;->e:Lqzm;

    .line 30
    .line 31
    invoke-virtual {v2, v0}, Lqzm;->ag(Lqzl;)V

    .line 32
    .line 33
    .line 34
    iput-object v1, p0, Lqvk;->h:Lqzl;

    .line 35
    .line 36
    :cond_2
    iget-object v0, p0, Lqvk;->i:Lomh;

    .line 37
    .line 38
    if-eqz v0, :cond_3

    .line 39
    .line 40
    iget-object v2, p0, Lqvk;->j:Lomf;

    .line 41
    .line 42
    if-eqz v2, :cond_3

    .line 43
    .line 44
    invoke-interface {v0, v2}, Lomh;->k(Lomf;)V

    .line 45
    .line 46
    .line 47
    iput-object v1, p0, Lqvk;->j:Lomf;

    .line 48
    .line 49
    iput-object v1, p0, Lqvk;->i:Lomh;

    .line 50
    .line 51
    :cond_3
    invoke-direct {p0}, Lqvk;->c()V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 52
    .line 53
    .line 54
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 55
    .line 56
    .line 57
    return-void

    .line 58
    :catchall_0
    move-exception p0

    .line 59
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 60
    .line 61
    .line 62
    throw p0
.end method

.method public final synthetic getDumpableTag()Ljava/lang/String;
    .locals 0

    .line 1
    invoke-static {p0}, Lrfl;->B(Lobz;)Ljava/lang/String;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method

.method public final synthetic supportDumpOnWorkerThread()Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return p0
.end method
