.class public final Ltjz;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public final a:Ljava/lang/Object;

.field public final b:Ljava/lang/Object;

.field public final c:Ljava/lang/Object;

.field public final d:Ljava/lang/Object;


# direct methods
.method public constructor <init>()V
    .locals 2

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Ljava/util/concurrent/atomic/AtomicInteger;

    .line 5
    .line 6
    const/4 v1, 0x0

    .line 7
    invoke-direct {v0, v1}, Ljava/util/concurrent/atomic/AtomicInteger;-><init>(I)V

    .line 8
    .line 9
    .line 10
    iput-object v0, p0, Ltjz;->c:Ljava/lang/Object;

    .line 11
    .line 12
    new-instance v0, Ljava/util/concurrent/atomic/AtomicInteger;

    .line 13
    .line 14
    invoke-direct {v0, v1}, Ljava/util/concurrent/atomic/AtomicInteger;-><init>(I)V

    .line 15
    .line 16
    .line 17
    iput-object v0, p0, Ltjz;->d:Ljava/lang/Object;

    .line 18
    .line 19
    new-instance v0, Ljava/util/concurrent/atomic/AtomicInteger;

    .line 20
    .line 21
    invoke-direct {v0, v1}, Ljava/util/concurrent/atomic/AtomicInteger;-><init>(I)V

    .line 22
    .line 23
    .line 24
    iput-object v0, p0, Ltjz;->b:Ljava/lang/Object;

    .line 25
    .line 26
    new-instance v0, Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 27
    .line 28
    invoke-direct {v0, v1}, Ljava/util/concurrent/atomic/AtomicBoolean;-><init>(Z)V

    .line 29
    .line 30
    .line 31
    iput-object v0, p0, Ltjz;->a:Ljava/lang/Object;

    .line 32
    .line 33
    return-void
.end method

.method public constructor <init>(Lj$/time/Duration;Ljava/lang/Runnable;Lycf;)V
    .locals 2

    .line 35
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    new-instance v0, Ljava/util/concurrent/atomic/AtomicReference;

    const/4 v1, 0x0

    invoke-direct {v0, v1}, Ljava/util/concurrent/atomic/AtomicReference;-><init>(Ljava/lang/Object;)V

    iput-object v0, p0, Ltjz;->d:Ljava/lang/Object;

    new-instance v0, Ljava/util/concurrent/atomic/AtomicReference;

    .line 36
    invoke-direct {v0, p1}, Ljava/util/concurrent/atomic/AtomicReference;-><init>(Ljava/lang/Object;)V

    iput-object v0, p0, Ltjz;->c:Ljava/lang/Object;

    iput-object p2, p0, Ltjz;->a:Ljava/lang/Object;

    iput-object p3, p0, Ltjz;->b:Ljava/lang/Object;

    return-void
.end method

.method public constructor <init>(Lszc;Lucg;Lvki;Ladci;Lvet;)V
    .locals 1

    .line 34
    const-string v0, "keyboardState"

    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    const-string v0, "lightweightScope"

    invoke-static {p4, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    const-string p4, "workProfileChecker"

    invoke-static {p5, p4}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Ltjz;->a:Ljava/lang/Object;

    iput-object p2, p0, Ltjz;->d:Ljava/lang/Object;

    iput-object p3, p0, Ltjz;->b:Ljava/lang/Object;

    iput-object p5, p0, Ltjz;->c:Ljava/lang/Object;

    return-void
.end method


# virtual methods
.method public final a()Lj$/time/Duration;
    .locals 0

    .line 1
    iget-object p0, p0, Ltjz;->c:Ljava/lang/Object;

    .line 2
    .line 3
    check-cast p0, Ljava/util/concurrent/atomic/AtomicReference;

    .line 4
    .line 5
    invoke-virtual {p0}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    check-cast p0, Lj$/time/Duration;

    .line 10
    .line 11
    return-object p0
.end method

.method public final b()V
    .locals 3

    .line 1
    iget-object v0, p0, Ltjz;->c:Ljava/lang/Object;

    .line 2
    .line 3
    check-cast v0, Ljava/util/concurrent/atomic/AtomicReference;

    .line 4
    .line 5
    invoke-virtual {v0}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 6
    .line 7
    .line 8
    move-result-object v0

    .line 9
    check-cast v0, Lj$/time/Duration;

    .line 10
    .line 11
    iget-object v1, p0, Ltjz;->b:Ljava/lang/Object;

    .line 12
    .line 13
    iget-object v2, p0, Ltjz;->a:Ljava/lang/Object;

    .line 14
    .line 15
    invoke-static {v2, v0, v1}, Ltjs;->c(Ljava/lang/Runnable;Lj$/time/Duration;Lycf;)Lycb;

    .line 16
    .line 17
    .line 18
    move-result-object v0

    .line 19
    invoke-virtual {p0, v0}, Ltjz;->c(Lycb;)V

    .line 20
    .line 21
    .line 22
    return-void
.end method

.method public final c(Lycb;)V
    .locals 0

    .line 1
    iget-object p0, p0, Ltjz;->d:Ljava/lang/Object;

    .line 2
    .line 3
    check-cast p0, Ljava/util/concurrent/atomic/AtomicReference;

    .line 4
    .line 5
    invoke-virtual {p0, p1}, Ljava/util/concurrent/atomic/AtomicReference;->getAndSet(Ljava/lang/Object;)Ljava/lang/Object;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    check-cast p0, Lycb;

    .line 10
    .line 11
    if-eqz p0, :cond_0

    .line 12
    .line 13
    const/4 p1, 0x0

    .line 14
    invoke-interface {p0, p1}, Lycb;->cancel(Z)Z

    .line 15
    .line 16
    .line 17
    :cond_0
    return-void
.end method

.method public final d()Ljava/lang/String;
    .locals 1

    .line 1
    iget-object p0, p0, Ltjz;->a:Ljava/lang/Object;

    .line 2
    .line 3
    check-cast p0, Lszc;

    .line 4
    .line 5
    iget-object p0, p0, Lszc;->c:Lesx;

    .line 6
    .line 7
    iget-object p0, p0, Lesx;->h:Ljava/lang/String;

    .line 8
    .line 9
    const-string v0, "getForegroundPackage(...)"

    .line 10
    .line 11
    invoke-static {p0, v0}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 12
    .line 13
    .line 14
    return-object p0
.end method

.method public final e()Ljava/util/Locale;
    .locals 1

    .line 1
    iget-object v0, p0, Ltjz;->a:Ljava/lang/Object;

    .line 2
    .line 3
    check-cast v0, Lszc;

    .line 4
    .line 5
    iget-object v0, v0, Lszc;->c:Lesx;

    .line 6
    .line 7
    iget-object p0, p0, Ltjz;->d:Ljava/lang/Object;

    .line 8
    .line 9
    check-cast p0, Lucg;

    .line 10
    .line 11
    invoke-virtual {p0, v0}, Lucg;->i(Lesx;)Ljava/util/Locale;

    .line 12
    .line 13
    .line 14
    move-result-object p0

    .line 15
    return-object p0
.end method

.method public final f()Z
    .locals 0

    .line 1
    iget-object p0, p0, Ltjz;->a:Ljava/lang/Object;

    .line 2
    .line 3
    check-cast p0, Lszc;

    .line 4
    .line 5
    iget-object p0, p0, Lszc;->c:Lesx;

    .line 6
    .line 7
    iget p0, p0, Lesx;->g:I

    .line 8
    .line 9
    invoke-static {p0}, Lvki;->ba(I)Z

    .line 10
    .line 11
    .line 12
    move-result p0

    .line 13
    return p0
.end method

.method public final g()Z
    .locals 0

    .line 1
    iget-object p0, p0, Ltjz;->a:Ljava/lang/Object;

    .line 2
    .line 3
    check-cast p0, Lszc;

    .line 4
    .line 5
    iget-object p0, p0, Lszc;->c:Lesx;

    .line 6
    .line 7
    iget p0, p0, Lesx;->g:I

    .line 8
    .line 9
    invoke-static {p0}, Lvki;->bb(I)Z

    .line 10
    .line 11
    .line 12
    move-result p0

    .line 13
    return p0
.end method

.method public final h()Z
    .locals 1

    .line 1
    invoke-virtual {p0}, Ltjz;->d()Ljava/lang/String;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    const-string v0, "com.google.android.gm"

    .line 6
    .line 7
    invoke-static {p0, v0}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 8
    .line 9
    .line 10
    move-result p0

    .line 11
    return p0
.end method

.method public final i()Z
    .locals 0

    .line 1
    iget-object p0, p0, Ltjz;->a:Ljava/lang/Object;

    .line 2
    .line 3
    check-cast p0, Lszc;

    .line 4
    .line 5
    iget-object p0, p0, Lszc;->c:Lesx;

    .line 6
    .line 7
    invoke-static {p0}, Lvki;->aZ(Lesx;)Z

    .line 8
    .line 9
    .line 10
    move-result p0

    .line 11
    return p0
.end method

.method public final j()Z
    .locals 4

    .line 1
    sget-object v0, Ltkf;->d:Lxaf;

    .line 2
    .line 3
    invoke-virtual {p0}, Ltjz;->d()Ljava/lang/String;

    .line 4
    .line 5
    .line 6
    move-result-object v1

    .line 7
    invoke-virtual {v0, v1}, Lxaf;->contains(Ljava/lang/Object;)Z

    .line 8
    .line 9
    .line 10
    move-result v0

    .line 11
    const/4 v1, 0x0

    .line 12
    if-nez v0, :cond_2

    .line 13
    .line 14
    iget-object v0, p0, Ltjz;->a:Ljava/lang/Object;

    .line 15
    .line 16
    check-cast v0, Lszc;

    .line 17
    .line 18
    iget-object v0, v0, Lszc;->c:Lesx;

    .line 19
    .line 20
    invoke-static {v0}, Lvki;->aZ(Lesx;)Z

    .line 21
    .line 22
    .line 23
    move-result v2

    .line 24
    if-nez v2, :cond_2

    .line 25
    .line 26
    invoke-virtual {p0}, Ltjz;->h()Z

    .line 27
    .line 28
    .line 29
    move-result v2

    .line 30
    if-eqz v2, :cond_0

    .line 31
    .line 32
    invoke-virtual {p0}, Ltjz;->f()Z

    .line 33
    .line 34
    .line 35
    move-result v2

    .line 36
    if-nez v2, :cond_2

    .line 37
    .line 38
    invoke-virtual {p0}, Ltjz;->g()Z

    .line 39
    .line 40
    .line 41
    move-result v2

    .line 42
    if-nez v2, :cond_2

    .line 43
    .line 44
    invoke-virtual {p0}, Ltjz;->m()Z

    .line 45
    .line 46
    .line 47
    move-result v2

    .line 48
    if-nez v2, :cond_2

    .line 49
    .line 50
    :cond_0
    sget-object v2, Ltkf;->b:Lxaf;

    .line 51
    .line 52
    invoke-virtual {p0}, Ltjz;->d()Ljava/lang/String;

    .line 53
    .line 54
    .line 55
    move-result-object v3

    .line 56
    invoke-virtual {v2, v3}, Lxaf;->contains(Ljava/lang/Object;)Z

    .line 57
    .line 58
    .line 59
    move-result v2

    .line 60
    if-nez v2, :cond_1

    .line 61
    .line 62
    invoke-virtual {p0}, Ltjz;->k()Z

    .line 63
    .line 64
    .line 65
    move-result p0

    .line 66
    if-nez p0, :cond_1

    .line 67
    .line 68
    iget p0, v0, Lesx;->k:I

    .line 69
    .line 70
    const/4 v2, 0x4

    .line 71
    if-eq p0, v2, :cond_1

    .line 72
    .line 73
    iget-boolean p0, v0, Lesx;->C:Z

    .line 74
    .line 75
    if-eqz p0, :cond_2

    .line 76
    .line 77
    :cond_1
    const/4 v1, 0x1

    .line 78
    :cond_2
    return v1
.end method

.method public final k()Z
    .locals 1

    .line 1
    sget-object v0, Ltkf;->a:Lxaf;

    .line 2
    .line 3
    invoke-virtual {p0}, Ltjz;->d()Ljava/lang/String;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    invoke-virtual {v0, p0}, Lxaf;->contains(Ljava/lang/Object;)Z

    .line 8
    .line 9
    .line 10
    move-result p0

    .line 11
    return p0
.end method

.method public final l()Z
    .locals 1

    .line 1
    sget-object v0, Ltkf;->c:Lxaf;

    .line 2
    .line 3
    invoke-virtual {p0}, Ltjz;->d()Ljava/lang/String;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    invoke-virtual {v0, p0}, Lxaf;->contains(Ljava/lang/Object;)Z

    .line 8
    .line 9
    .line 10
    move-result p0

    .line 11
    if-nez p0, :cond_0

    .line 12
    .line 13
    const/4 p0, 0x1

    .line 14
    goto :goto_0

    .line 15
    :cond_0
    const/4 p0, 0x0

    .line 16
    :goto_0
    return p0
.end method

.method public final m()Z
    .locals 0

    .line 1
    iget-object p0, p0, Ltjz;->a:Ljava/lang/Object;

    .line 2
    .line 3
    check-cast p0, Lszc;

    .line 4
    .line 5
    iget-object p0, p0, Lszc;->c:Lesx;

    .line 6
    .line 7
    iget p0, p0, Lesx;->g:I

    .line 8
    .line 9
    invoke-static {p0}, Lvki;->bd(I)Z

    .line 10
    .line 11
    .line 12
    move-result p0

    .line 13
    return p0
.end method

.method public final n()V
    .locals 3

    .line 1
    iget-object v0, p0, Ltjz;->a:Ljava/lang/Object;

    .line 2
    .line 3
    check-cast v0, Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 4
    .line 5
    const/4 v1, 0x1

    .line 6
    invoke-virtual {v0, v1}, Ljava/util/concurrent/atomic/AtomicBoolean;->set(Z)V

    .line 7
    .line 8
    .line 9
    iget-object v0, p0, Ltjz;->d:Ljava/lang/Object;

    .line 10
    .line 11
    check-cast v0, Ljava/util/concurrent/atomic/AtomicInteger;

    .line 12
    .line 13
    invoke-virtual {v0}, Ljava/util/concurrent/atomic/AtomicInteger;->get()I

    .line 14
    .line 15
    .line 16
    move-result v0

    .line 17
    iget-object p0, p0, Ltjz;->b:Ljava/lang/Object;

    .line 18
    .line 19
    check-cast p0, Ljava/util/concurrent/atomic/AtomicInteger;

    .line 20
    .line 21
    invoke-virtual {p0}, Ljava/util/concurrent/atomic/AtomicInteger;->get()I

    .line 22
    .line 23
    .line 24
    move-result p0

    .line 25
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 26
    .line 27
    .line 28
    move-result-object v1

    .line 29
    new-instance v2, Lreo;

    .line 30
    .line 31
    invoke-direct {v2, v0, p0}, Lreo;-><init>(II)V

    .line 32
    .line 33
    .line 34
    const-string p0, "ImageLoadStatusNotification.notifyFullImagesFinished->NotificationCenter.notify"

    .line 35
    .line 36
    invoke-static {p0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 37
    .line 38
    .line 39
    :try_start_0
    invoke-virtual {v1, v2}, Lqpm;->k(Lqph;)Z
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 40
    .line 41
    .line 42
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 43
    .line 44
    .line 45
    return-void

    .line 46
    :catchall_0
    move-exception p0

    .line 47
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 48
    .line 49
    .line 50
    throw p0
.end method
