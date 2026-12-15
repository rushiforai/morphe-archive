.class public final Lvix;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Lxhg;


# instance fields
.field public volatile b:Lvin;

.field public volatile c:Lviw;

.field public volatile d:Labjo;

.field public volatile e:Lacbh;

.field public volatile f:Lviv;

.field public volatile g:Ljava/lang/String;

.field public volatile h:Ljava/lang/String;

.field public volatile i:Ljava/lang/String;

.field public volatile j:Ljava/lang/String;

.field public volatile k:Ljava/lang/String;

.field public l:Z

.field public volatile m:Z

.field public volatile n:Ljava/lang/Runnable;

.field public volatile o:Ljava/lang/Runnable;

.field public final p:Ljava/util/concurrent/atomic/AtomicBoolean;

.field public final q:Ljava/util/concurrent/atomic/AtomicInteger;

.field public r:I

.field public final s:Ljava/util/Map;

.field public t:Lvqp;

.field private final u:Ljava/util/concurrent/Executor;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/libraries/signlanguage/S3Handler"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lvix;->a:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Lvqp;Ljava/util/function/Consumer;Ljava/lang/String;Ljava/util/concurrent/Executor;Ljava/util/concurrent/Executor;)V
    .locals 3

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    const/4 v0, 0x0

    .line 5
    iput-object v0, p0, Lvix;->g:Ljava/lang/String;

    .line 6
    .line 7
    const-string v1, ""

    .line 8
    .line 9
    iput-object v1, p0, Lvix;->j:Ljava/lang/String;

    .line 10
    .line 11
    iput-object v1, p0, Lvix;->k:Ljava/lang/String;

    .line 12
    .line 13
    const/4 v2, 0x0

    .line 14
    iput-boolean v2, p0, Lvix;->l:Z

    .line 15
    .line 16
    iput-boolean v2, p0, Lvix;->m:Z

    .line 17
    .line 18
    iput-object v0, p0, Lvix;->n:Ljava/lang/Runnable;

    .line 19
    .line 20
    iput-object v0, p0, Lvix;->o:Ljava/lang/Runnable;

    .line 21
    .line 22
    new-instance v0, Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 23
    .line 24
    invoke-direct {v0, v2}, Ljava/util/concurrent/atomic/AtomicBoolean;-><init>(Z)V

    .line 25
    .line 26
    .line 27
    iput-object v0, p0, Lvix;->p:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 28
    .line 29
    new-instance v0, Ljava/util/concurrent/atomic/AtomicInteger;

    .line 30
    .line 31
    invoke-direct {v0, v2}, Ljava/util/concurrent/atomic/AtomicInteger;-><init>(I)V

    .line 32
    .line 33
    .line 34
    iput-object v0, p0, Lvix;->q:Ljava/util/concurrent/atomic/AtomicInteger;

    .line 35
    .line 36
    iput v2, p0, Lvix;->r:I

    .line 37
    .line 38
    new-instance v0, Ljava/util/EnumMap;

    .line 39
    .line 40
    const-class v2, Labmd;

    .line 41
    .line 42
    invoke-direct {v0, v2}, Ljava/util/EnumMap;-><init>(Ljava/lang/Class;)V

    .line 43
    .line 44
    .line 45
    iput-object v0, p0, Lvix;->s:Ljava/util/Map;

    .line 46
    .line 47
    new-instance v0, Lycn;

    .line 48
    .line 49
    invoke-direct {v0, p4}, Lycn;-><init>(Ljava/util/concurrent/Executor;)V

    .line 50
    .line 51
    .line 52
    iput-object v0, p0, Lvix;->u:Ljava/util/concurrent/Executor;

    .line 53
    .line 54
    iput-object p1, p0, Lvix;->t:Lvqp;

    .line 55
    .line 56
    iput-object p3, p0, Lvix;->h:Ljava/lang/String;

    .line 57
    .line 58
    iput-object v1, p0, Lvix;->i:Ljava/lang/String;

    .line 59
    .line 60
    new-instance p1, Lviu;

    .line 61
    .line 62
    invoke-direct {p1, p0, p2}, Lviu;-><init>(Lvix;Ljava/util/function/Consumer;)V

    .line 63
    .line 64
    .line 65
    invoke-interface {p5, p1}, Ljava/util/concurrent/Executor;->execute(Ljava/lang/Runnable;)V

    .line 66
    .line 67
    .line 68
    return-void
.end method

.method static bridge synthetic h(Lvix;)V
    .locals 1

    .line 1
    const/4 v0, 0x0

    .line 2
    iput-object v0, p0, Lvix;->f:Lviv;

    .line 3
    .line 4
    return-void
.end method

.method static bridge synthetic i(Lvix;)V
    .locals 1

    .line 1
    const/4 v0, 0x0

    .line 2
    iput-boolean v0, p0, Lvix;->l:Z

    .line 3
    .line 4
    return-void
.end method


# virtual methods
.method public final declared-synchronized a()V
    .locals 2

    .line 1
    monitor-enter p0

    .line 2
    const/4 v0, 0x0

    .line 3
    :try_start_0
    iput-object v0, p0, Lvix;->t:Lvqp;

    .line 4
    .line 5
    iget-object v0, p0, Lvix;->c:Lviw;

    .line 6
    .line 7
    if-eqz v0, :cond_0

    .line 8
    .line 9
    iget-object v0, p0, Lvix;->c:Lviw;

    .line 10
    .line 11
    invoke-static {v0}, Lviw;->d(Lviw;)V

    .line 12
    .line 13
    .line 14
    :cond_0
    iget-object v0, p0, Lvix;->p:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 15
    .line 16
    const/4 v1, 0x0

    .line 17
    invoke-virtual {v0, v1}, Ljava/util/concurrent/atomic/AtomicBoolean;->set(Z)V

    .line 18
    .line 19
    .line 20
    iget-object v0, p0, Lvix;->e:Lacbh;

    .line 21
    .line 22
    if-eqz v0, :cond_1

    .line 23
    .line 24
    iget-object v0, p0, Lvix;->e:Lacbh;

    .line 25
    .line 26
    invoke-virtual {v0}, Lacbh;->f()V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 27
    .line 28
    .line 29
    :cond_1
    monitor-exit p0

    .line 30
    return-void

    .line 31
    :goto_0
    :try_start_1
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 32
    throw v0

    .line 33
    :catchall_0
    move-exception v0

    .line 34
    goto :goto_0
.end method

.method public final b(Labmd;)V
    .locals 4

    .line 1
    sget-object v0, Labmd;->e:Labmd;

    .line 2
    .line 3
    if-eq p1, v0, :cond_0

    .line 4
    .line 5
    sget-object v0, Labmd;->c:Labmd;

    .line 6
    .line 7
    if-eq p1, v0, :cond_0

    .line 8
    .line 9
    sget-object v0, Labmd;->h:Labmd;

    .line 10
    .line 11
    if-eq p1, v0, :cond_0

    .line 12
    .line 13
    sget-object v0, Labmd;->i:Labmd;

    .line 14
    .line 15
    if-eq p1, v0, :cond_0

    .line 16
    .line 17
    sget-object v0, Labmd;->g:Labmd;

    .line 18
    .line 19
    if-ne p1, v0, :cond_2

    .line 20
    .line 21
    :cond_0
    iget-object v0, p0, Lvix;->c:Lviw;

    .line 22
    .line 23
    if-eqz v0, :cond_1

    .line 24
    .line 25
    invoke-static {v0}, Lviw;->d(Lviw;)V

    .line 26
    .line 27
    .line 28
    new-instance v0, Ljava/util/concurrent/CancellationException;

    .line 29
    .line 30
    invoke-virtual {p1}, Labmd;->name()Ljava/lang/String;

    .line 31
    .line 32
    .line 33
    move-result-object v1

    .line 34
    invoke-static {v1}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 35
    .line 36
    .line 37
    move-result-object v1

    .line 38
    const-string v2, "Session cancelled: "

    .line 39
    .line 40
    invoke-virtual {v2, v1}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 41
    .line 42
    .line 43
    move-result-object v1

    .line 44
    invoke-direct {v0, v1}, Ljava/util/concurrent/CancellationException;-><init>(Ljava/lang/String;)V

    .line 45
    .line 46
    .line 47
    invoke-virtual {p0, v0}, Lvix;->d(Ljava/lang/Throwable;)V

    .line 48
    .line 49
    .line 50
    :cond_1
    iget-object v0, p0, Lvix;->p:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 51
    .line 52
    const/4 v1, 0x0

    .line 53
    invoke-virtual {v0, v1}, Ljava/util/concurrent/atomic/AtomicBoolean;->set(Z)V

    .line 54
    .line 55
    .line 56
    iget-object v0, p0, Lvix;->q:Ljava/util/concurrent/atomic/AtomicInteger;

    .line 57
    .line 58
    invoke-virtual {v0}, Ljava/util/concurrent/atomic/AtomicInteger;->incrementAndGet()I

    .line 59
    .line 60
    .line 61
    :cond_2
    iget-object v0, p0, Lvix;->f:Lviv;

    .line 62
    .line 63
    if-eqz v0, :cond_3

    .line 64
    .line 65
    iget-object v0, p0, Lvix;->u:Ljava/util/concurrent/Executor;

    .line 66
    .line 67
    new-instance v1, Luzi;

    .line 68
    .line 69
    const/16 v2, 0x9

    .line 70
    .line 71
    const/4 v3, 0x0

    .line 72
    invoke-direct {v1, p0, p1, v2, v3}, Luzi;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 73
    .line 74
    .line 75
    invoke-interface {v0, v1}, Ljava/util/concurrent/Executor;->execute(Ljava/lang/Runnable;)V

    .line 76
    .line 77
    .line 78
    :cond_3
    return-void
.end method

.method public final declared-synchronized c()V
    .locals 1

    .line 1
    monitor-enter p0

    .line 2
    const/4 v0, 0x0

    .line 3
    :try_start_0
    iput v0, p0, Lvix;->r:I

    .line 4
    .line 5
    iget-object v0, p0, Lvix;->s:Ljava/util/Map;

    .line 6
    .line 7
    invoke-interface {v0}, Ljava/util/Map;->clear()V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 8
    .line 9
    .line 10
    monitor-exit p0

    .line 11
    return-void

    .line 12
    :goto_0
    :try_start_1
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 13
    throw v0

    .line 14
    :catchall_0
    move-exception v0

    .line 15
    goto :goto_0
.end method

.method public final d(Ljava/lang/Throwable;)V
    .locals 7

    .line 1
    iget-object p0, p0, Lvix;->t:Lvqp;

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    :try_start_0
    const-string v5, "SignboardPopup.java"

    .line 6
    .line 7
    sget-object v0, Lfgp;->a:Lxhg;

    .line 8
    .line 9
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 10
    .line 11
    .line 12
    move-result-object v0

    .line 13
    const-string v2, "com/google/android/apps/inputmethod/latin/signboard/SignboardPopup$3"

    .line 14
    .line 15
    const-string v3, "handleException"

    .line 16
    .line 17
    const-string v1, "Signboard transcription error"

    .line 18
    .line 19
    const/16 v4, 0x253

    .line 20
    .line 21
    move-object v6, p1

    .line 22
    invoke-static/range {v0 .. v6}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 23
    .line 24
    .line 25
    invoke-virtual {p0}, Lvqp;->c()V
    :try_end_0
    .catch Ljava/lang/RuntimeException; {:try_start_0 .. :try_end_0} :catch_0

    .line 26
    .line 27
    .line 28
    goto :goto_0

    .line 29
    :catch_0
    move-exception v0

    .line 30
    move-object p0, v0

    .line 31
    move-object v6, p0

    .line 32
    sget-object p0, Lvix;->a:Lxhg;

    .line 33
    .line 34
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 35
    .line 36
    .line 37
    move-result-object v0

    .line 38
    const/16 v4, 0x1f5

    .line 39
    .line 40
    const-string v5, "S3Handler.java"

    .line 41
    .line 42
    const-string v1, "Client threw exception in handleException"

    .line 43
    .line 44
    const-string v2, "com/google/android/libraries/signlanguage/S3Handler"

    .line 45
    .line 46
    const-string v3, "safeHandleException"

    .line 47
    .line 48
    invoke-static/range {v0 .. v6}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 49
    .line 50
    .line 51
    :cond_0
    :goto_0
    return-void
.end method

.method public final e(Ljava/lang/String;Lviw;)V
    .locals 8

    .line 1
    iget-boolean v0, p2, Lviw;->b:Z

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    iget-object v0, p0, Lvix;->c:Lviw;

    .line 6
    .line 7
    if-ne v0, p2, :cond_0

    .line 8
    .line 9
    iget-object v1, p0, Lvix;->t:Lvqp;

    .line 10
    .line 11
    if-eqz v1, :cond_0

    .line 12
    .line 13
    :try_start_0
    iget-object p0, v1, Lvqp;->b:Ljava/lang/Object;

    .line 14
    .line 15
    check-cast p0, Lfgp;

    .line 16
    .line 17
    iget-object p0, p0, Lfgp;->M:Ljava/util/concurrent/atomic/AtomicLong;

    .line 18
    .line 19
    invoke-virtual {p0}, Ljava/util/concurrent/atomic/AtomicLong;->get()J

    .line 20
    .line 21
    .line 22
    move-result-wide v3

    .line 23
    sget-object p0, Lnqi;->a:Lnqi;

    .line 24
    .line 25
    iget-object p2, v1, Lvqp;->c:Ljava/lang/Object;

    .line 26
    .line 27
    iget-object v0, v1, Lvqp;->a:Ljava/lang/Object;

    .line 28
    .line 29
    move-object v2, v0

    .line 30
    new-instance v0, Lfgj;

    .line 31
    .line 32
    move-object v6, v2

    .line 33
    check-cast v6, Landroid/content/Context;

    .line 34
    .line 35
    move-object v5, p2

    .line 36
    check-cast v5, Lffr;

    .line 37
    .line 38
    const/4 v7, 0x0

    .line 39
    move-object v2, p1

    .line 40
    invoke-direct/range {v0 .. v7}, Lfgj;-><init>(Lvqp;Ljava/lang/String;JLffr;Landroid/content/Context;I)V

    .line 41
    .line 42
    .line 43
    invoke-interface {p0, v0}, Lycf;->execute(Ljava/lang/Runnable;)V
    :try_end_0
    .catch Ljava/lang/RuntimeException; {:try_start_0 .. :try_end_0} :catch_0

    .line 44
    .line 45
    .line 46
    goto :goto_0

    .line 47
    :catch_0
    move-exception v0

    .line 48
    move-object p0, v0

    .line 49
    move-object v6, p0

    .line 50
    sget-object p0, Lvix;->a:Lxhg;

    .line 51
    .line 52
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 53
    .line 54
    .line 55
    move-result-object v0

    .line 56
    const/16 v4, 0x1cb

    .line 57
    .line 58
    const-string v5, "S3Handler.java"

    .line 59
    .line 60
    const-string v1, "Client threw exception in showTranscription"

    .line 61
    .line 62
    const-string v2, "com/google/android/libraries/signlanguage/S3Handler"

    .line 63
    .line 64
    const-string v3, "safeShowTranscription"

    .line 65
    .line 66
    invoke-static/range {v0 .. v6}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 67
    .line 68
    .line 69
    :cond_0
    :goto_0
    return-void
.end method

.method public final f(Lwos;Lj$/time/Duration;ZLabmd;ZZLjava/util/List;Ljava/util/List;Ljava/lang/String;)V
    .locals 6

    .line 1
    iget-object v0, p0, Lvix;->d:Labjo;

    if-nez v0, :cond_0

    sget-object p1, Lvix;->a:Lxhg;

    invoke-virtual {p1}, Lxgw;->c()Lxhu;

    move-result-object p1

    check-cast p1, Lxhd;

    const/16 p2, 0x116

    const-string p3, "S3Handler.java"

    const-string p4, "com/google/android/libraries/signlanguage/S3Handler"

    const-string p5, "triggerSignLanguageRequest"

    invoke-interface {p1, p4, p5, p2, p3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    move-result-object p1

    check-cast p1, Lxhd;

    const-string p2, "No S3 stub available."

    invoke-interface {p1, p2}, Lxhd;->t(Ljava/lang/String;)V

    new-instance p1, Ljava/lang/Exception;

    const-string p2, "No S3 stub available"

    .line 2
    invoke-direct {p1, p2}, Ljava/lang/Exception;-><init>(Ljava/lang/String;)V

    invoke-virtual {p0, p1}, Lvix;->d(Ljava/lang/Throwable;)V

    return-void

    :cond_0
    const/4 v0, 0x1

    if-eqz p3, :cond_1

    iget-object v1, p0, Lvix;->p:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 3
    invoke-virtual {v1, v0}, Ljava/util/concurrent/atomic/AtomicBoolean;->set(Z)V

    .line 4
    :cond_1
    sget-object v1, Labmc;->a:Labmc;

    .line 5
    invoke-virtual {v1}, Laaxe;->n()Laawz;

    move-result-object v1

    iget-object v2, p1, Lwos;->d:Laaxu;

    .line 6
    invoke-virtual {v1}, Laawz;->O()V

    iget-object v3, v1, Laawz;->b:Laaxe;

    .line 7
    check-cast v3, Labmc;

    iget-object v4, v3, Labmc;->c:Laaxu;

    .line 8
    invoke-interface {v4}, Laaxu;->c()Z

    move-result v5

    if-nez v5, :cond_2

    .line 9
    invoke-static {v4}, Laaxe;->E(Laaxu;)Laaxu;

    move-result-object v4

    iput-object v4, v3, Labmc;->c:Laaxu;

    :cond_2
    iget-object v3, v3, Labmc;->c:Laaxu;

    .line 10
    invoke-static {v2, v3}, Laavo;->C(Ljava/lang/Iterable;Ljava/util/List;)V

    .line 11
    invoke-static {p2}, Lxzb;->a(Lj$/time/Duration;)J

    move-result-wide v2

    .line 12
    invoke-virtual {v1}, Laawz;->O()V

    iget-object p2, v1, Laawz;->b:Laaxe;

    .line 13
    check-cast p2, Labmc;

    iget v4, p2, Labmc;->b:I

    or-int/2addr v4, v0

    iput v4, p2, Labmc;->b:I

    iput-wide v2, p2, Labmc;->f:J

    .line 14
    invoke-virtual {v1}, Laawz;->O()V

    iget-object p2, v1, Laawz;->b:Laaxe;

    .line 15
    check-cast p2, Labmc;

    iget-object v0, p2, Labmc;->e:Laaxl;

    .line 16
    invoke-interface {v0}, Laaxl;->c()Z

    move-result v2

    if-nez v2, :cond_3

    .line 17
    invoke-static {v0}, Laaxe;->C(Laaxl;)Laaxl;

    move-result-object v0

    iput-object v0, p2, Labmc;->e:Laaxl;

    :cond_3
    iget-object p2, p2, Labmc;->e:Laaxl;

    .line 18
    invoke-static {p7, p2}, Laavo;->C(Ljava/lang/Iterable;Ljava/util/List;)V

    .line 19
    invoke-virtual {v1}, Laawz;->O()V

    iget-object p2, v1, Laawz;->b:Laaxe;

    .line 20
    check-cast p2, Labmc;

    iget-object p7, p2, Labmc;->d:Laaxl;

    .line 21
    invoke-interface {p7}, Laaxl;->c()Z

    move-result v0

    if-nez v0, :cond_4

    .line 22
    invoke-static {p7}, Laaxe;->C(Laaxl;)Laaxl;

    move-result-object p7

    iput-object p7, p2, Labmc;->d:Laaxl;

    :cond_4
    iget-object p2, p2, Labmc;->d:Laaxl;

    .line 23
    invoke-static {p8, p2}, Laavo;->C(Ljava/lang/Iterable;Ljava/util/List;)V

    .line 24
    invoke-virtual {v1}, Laawz;->J()Laaxe;

    move-result-object p2

    move-object p7, p2

    check-cast p7, Labmc;

    iget-object p2, p0, Lvix;->q:Ljava/util/concurrent/atomic/AtomicInteger;

    .line 25
    invoke-virtual {p2}, Ljava/util/concurrent/atomic/AtomicInteger;->get()I

    move-result p2

    :try_start_0
    iget-object v0, p0, Lvix;->u:Ljava/util/concurrent/Executor;
    :try_end_0
    .catch Ljava/util/concurrent/RejectedExecutionException; {:try_start_0 .. :try_end_0} :catch_1

    move-object p8, p4

    move p4, p5

    move p5, p6

    move-object p6, p9

    move p9, p3

    move-object p3, p1

    move-object p1, p0

    :try_start_1
    new-instance p0, Lvit;

    invoke-direct/range {p0 .. p9}, Lvit;-><init>(Lvix;ILwos;ZZLjava/lang/String;Labmc;Labmd;Z)V

    .line 26
    invoke-interface {v0, p0}, Ljava/util/concurrent/Executor;->execute(Ljava/lang/Runnable;)V
    :try_end_1
    .catch Ljava/util/concurrent/RejectedExecutionException; {:try_start_1 .. :try_end_1} :catch_0

    return-void

    :catch_0
    move-exception v0

    goto :goto_0

    :catch_1
    move-exception v0

    move-object p1, p0

    move p9, p3

    :goto_0
    move-object p0, v0

    if-eqz p9, :cond_5

    .line 27
    iget-object p1, p1, Lvix;->p:Ljava/util/concurrent/atomic/AtomicBoolean;

    const/4 p2, 0x0

    .line 28
    invoke-virtual {p1, p2}, Ljava/util/concurrent/atomic/AtomicBoolean;->set(Z)V

    .line 29
    :cond_5
    throw p0
.end method

.method public final g()Z
    .locals 0

    .line 1
    iget-object p0, p0, Lvix;->p:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 2
    .line 3
    invoke-virtual {p0}, Ljava/util/concurrent/atomic/AtomicBoolean;->get()Z

    .line 4
    .line 5
    .line 6
    move-result p0

    .line 7
    return p0
.end method
