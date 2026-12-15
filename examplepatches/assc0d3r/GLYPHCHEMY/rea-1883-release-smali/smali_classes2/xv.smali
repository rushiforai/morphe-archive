.class public final Lxv;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lwo;


# instance fields
.field public final a:F

.field public final b:F

.field public final c:Ljava/util/concurrent/atomic/AtomicReference;

.field public final d:Ljava/util/concurrent/atomic/AtomicReference;

.field public volatile e:Lacxs;

.field public final f:Lya;

.field public final g:Laalt;

.field public final h:Lya;

.field private final i:Lrl;

.field private final j:Lta;

.field private final k:Lacth;

.field private final l:Lacth;

.field private m:Z

.field private n:Lwu;

.field private o:Ladby;


# direct methods
.method public constructor <init>(Lrl;Lya;Lya;Lta;Laalt;)V
    .locals 1

    .line 1
    const-string v0, "intrinsicZoomCalculator"

    .line 2
    .line 3
    invoke-static {p3, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 7
    .line 8
    .line 9
    iput-object p1, p0, Lxv;->i:Lrl;

    .line 10
    .line 11
    iput-object p2, p0, Lxv;->h:Lya;

    .line 12
    .line 13
    iput-object p3, p0, Lxv;->f:Lya;

    .line 14
    .line 15
    iput-object p4, p0, Lxv;->j:Lta;

    .line 16
    .line 17
    iput-object p5, p0, Lxv;->g:Laalt;

    .line 18
    .line 19
    invoke-interface {p1}, Lrl;->b()F

    .line 20
    .line 21
    .line 22
    move-result p2

    .line 23
    iput p2, p0, Lxv;->a:F

    .line 24
    .line 25
    invoke-interface {p1}, Lrl;->a()F

    .line 26
    .line 27
    .line 28
    move-result p1

    .line 29
    iput p1, p0, Lxv;->b:F

    .line 30
    .line 31
    new-instance p1, Lsu;

    .line 32
    .line 33
    const/16 p2, 0xb

    .line 34
    .line 35
    invoke-direct {p1, p0, p2}, Lsu;-><init>(Ljava/lang/Object;I)V

    .line 36
    .line 37
    .line 38
    new-instance p2, Lacto;

    .line 39
    .line 40
    invoke-direct {p2, p1}, Lacto;-><init>(Lacxh;)V

    .line 41
    .line 42
    .line 43
    iput-object p2, p0, Lxv;->k:Lacth;

    .line 44
    .line 45
    new-instance p1, Ljava/util/concurrent/atomic/AtomicReference;

    .line 46
    .line 47
    invoke-virtual {p0}, Lxv;->c()Lqt;

    .line 48
    .line 49
    .line 50
    move-result-object p2

    .line 51
    invoke-direct {p1, p2}, Ljava/util/concurrent/atomic/AtomicReference;-><init>(Ljava/lang/Object;)V

    .line 52
    .line 53
    .line 54
    iput-object p1, p0, Lxv;->c:Ljava/util/concurrent/atomic/AtomicReference;

    .line 55
    .line 56
    new-instance p1, Lsu;

    .line 57
    .line 58
    const/16 p2, 0xc

    .line 59
    .line 60
    invoke-direct {p1, p0, p2}, Lsu;-><init>(Ljava/lang/Object;I)V

    .line 61
    .line 62
    .line 63
    new-instance p2, Lacto;

    .line 64
    .line 65
    invoke-direct {p2, p1}, Lacto;-><init>(Lacxh;)V

    .line 66
    .line 67
    .line 68
    iput-object p2, p0, Lxv;->l:Lacth;

    .line 69
    .line 70
    new-instance p1, Ljava/util/concurrent/atomic/AtomicReference;

    .line 71
    .line 72
    const/4 p2, 0x0

    .line 73
    invoke-direct {p1, p2}, Ljava/util/concurrent/atomic/AtomicReference;-><init>(Ljava/lang/Object;)V

    .line 74
    .line 75
    .line 76
    iput-object p1, p0, Lxv;->d:Ljava/util/concurrent/atomic/AtomicReference;

    .line 77
    .line 78
    new-instance p1, Lpl;

    .line 79
    .line 80
    const/4 p2, 0x7

    .line 81
    invoke-direct {p1, p2}, Lpl;-><init>(I)V

    .line 82
    .line 83
    .line 84
    iput-object p1, p0, Lxv;->e:Lacxs;

    .line 85
    .line 86
    sget p1, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 87
    .line 88
    const/16 p2, 0x1d

    .line 89
    .line 90
    if-lt p1, p2, :cond_0

    .line 91
    .line 92
    if-eqz p4, :cond_0

    .line 93
    .line 94
    if-eqz p5, :cond_0

    .line 95
    .line 96
    new-instance p1, Lxu;

    .line 97
    .line 98
    invoke-direct {p1, p0}, Lxu;-><init>(Lxv;)V

    .line 99
    .line 100
    .line 101
    invoke-static {}, Laul;->a()Ljava/util/concurrent/Executor;

    .line 102
    .line 103
    .line 104
    move-result-object p0

    .line 105
    const-string p2, "directExecutor(...)"

    .line 106
    .line 107
    invoke-static {p0, p2}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 108
    .line 109
    .line 110
    invoke-virtual {p4, p1, p0}, Lta;->p(Laki;Ljava/util/concurrent/Executor;)V

    .line 111
    .line 112
    .line 113
    :cond_0
    return-void
.end method


# virtual methods
.method public final c()Lqt;
    .locals 0

    .line 1
    iget-object p0, p0, Lxv;->k:Lacth;

    .line 2
    .line 3
    invoke-interface {p0}, Lacth;->a()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    check-cast p0, Lqt;

    .line 8
    .line 9
    return-object p0
.end method

.method public final d()Lcdr;
    .locals 0

    .line 1
    iget-object p0, p0, Lxv;->l:Lacth;

    .line 2
    .line 3
    invoke-interface {p0}, Lacth;->a()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    check-cast p0, Lcdr;

    .line 8
    .line 9
    return-object p0
.end method

.method public final dq()V
    .locals 2

    .line 1
    iget-object v0, p0, Lxv;->d:Ljava/util/concurrent/atomic/AtomicReference;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    invoke-virtual {v0, v1}, Ljava/util/concurrent/atomic/AtomicReference;->set(Ljava/lang/Object;)V

    .line 5
    .line 6
    .line 7
    iget-object v0, p0, Lxv;->c:Ljava/util/concurrent/atomic/AtomicReference;

    .line 8
    .line 9
    invoke-virtual {p0}, Lxv;->c()Lqt;

    .line 10
    .line 11
    .line 12
    move-result-object v1

    .line 13
    invoke-virtual {v0, v1}, Ljava/util/concurrent/atomic/AtomicReference;->set(Ljava/lang/Object;)V

    .line 14
    .line 15
    .line 16
    invoke-virtual {p0}, Lxv;->c()Lqt;

    .line 17
    .line 18
    .line 19
    move-result-object v0

    .line 20
    const/4 v1, 0x1

    .line 21
    invoke-virtual {p0, v0, v1, v1}, Lxv;->e(Lant;ZZ)Lycb;

    .line 22
    .line 23
    .line 24
    return-void
.end method

.method public final dr(Lwu;)V
    .locals 4

    .line 1
    iput-object p1, p0, Lxv;->n:Lwu;

    .line 2
    .line 3
    iget-object p1, p0, Lxv;->c:Ljava/util/concurrent/atomic/AtomicReference;

    .line 4
    .line 5
    invoke-virtual {p1}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 6
    .line 7
    .line 8
    move-result-object p1

    .line 9
    check-cast p1, Lant;

    .line 10
    .line 11
    iget-boolean v0, p0, Lxv;->m:Z

    .line 12
    .line 13
    const/4 v1, 0x0

    .line 14
    const/4 v2, 0x1

    .line 15
    if-nez v0, :cond_0

    .line 16
    .line 17
    invoke-interface {p1}, Lant;->d()F

    .line 18
    .line 19
    .line 20
    move-result v0

    .line 21
    const/high16 v3, 0x3f800000    # 1.0f

    .line 22
    .line 23
    cmpg-float v0, v0, v3

    .line 24
    .line 25
    if-nez v0, :cond_0

    .line 26
    .line 27
    move v0, v1

    .line 28
    goto :goto_0

    .line 29
    :cond_0
    move v0, v2

    .line 30
    :goto_0
    invoke-static {p1}, Lacyo;->c(Ljava/lang/Object;)V

    .line 31
    .line 32
    .line 33
    invoke-virtual {p0, p1, v1, v0}, Lxv;->e(Lant;ZZ)Lycb;

    .line 34
    .line 35
    .line 36
    iput-boolean v2, p0, Lxv;->m:Z

    .line 37
    .line 38
    return-void
.end method

.method public final e(Lant;ZZ)Lycb;
    .locals 3

    .line 1
    const-string v0, "zoomState"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    new-instance v0, Ladby;

    .line 7
    .line 8
    invoke-direct {v0}, Ladby;-><init>()V

    .line 9
    .line 10
    .line 11
    iget-object v1, p0, Lxv;->o:Ladby;

    .line 12
    .line 13
    if-eqz v1, :cond_1

    .line 14
    .line 15
    if-eqz p2, :cond_0

    .line 16
    .line 17
    new-instance p2, Lakk;

    .line 18
    .line 19
    const-string v2, "Cancelled due to another zoom value being set."

    .line 20
    .line 21
    invoke-direct {p2, v2}, Lakk;-><init>(Ljava/lang/String;)V

    .line 22
    .line 23
    .line 24
    invoke-virtual {v1, p2}, Ladby;->c(Ljava/lang/Throwable;)Z

    .line 25
    .line 26
    .line 27
    goto :goto_0

    .line 28
    :cond_0
    invoke-static {v0, v1}, Ljz;->G(Ladco;Ladby;)V

    .line 29
    .line 30
    .line 31
    :cond_1
    :goto_0
    iput-object v0, p0, Lxv;->o:Ladby;

    .line 32
    .line 33
    iget-object p2, p0, Lxv;->c:Ljava/util/concurrent/atomic/AtomicReference;

    .line 34
    .line 35
    new-instance v1, Liat;

    .line 36
    .line 37
    const/4 v2, 0x1

    .line 38
    invoke-direct {v1, p1, v2}, Liat;-><init>(Ljava/lang/Object;I)V

    .line 39
    .line 40
    .line 41
    invoke-static {p2, v1}, Lj$/util/concurrent/atomic/DesugarAtomicReference;->updateAndGet(Ljava/util/concurrent/atomic/AtomicReference;Ljava/util/function/UnaryOperator;)Ljava/lang/Object;

    .line 42
    .line 43
    .line 44
    invoke-virtual {p0}, Lxv;->f()V

    .line 45
    .line 46
    .line 47
    iget-object p2, p0, Lxv;->n:Lwu;

    .line 48
    .line 49
    if-eqz p2, :cond_3

    .line 50
    .line 51
    invoke-interface {p1}, Lant;->d()F

    .line 52
    .line 53
    .line 54
    move-result p1

    .line 55
    iget-object p0, p0, Lxv;->i:Lrl;

    .line 56
    .line 57
    if-eqz p3, :cond_2

    .line 58
    .line 59
    invoke-interface {p0, p1, p2}, Lrl;->c(FLwu;)Ladco;

    .line 60
    .line 61
    .line 62
    move-result-object p0

    .line 63
    goto :goto_1

    .line 64
    :cond_2
    invoke-interface {p0, p2}, Lrl;->d(Lwu;)Ladco;

    .line 65
    .line 66
    .line 67
    move-result-object p0

    .line 68
    :goto_1
    new-instance p1, Ltc;

    .line 69
    .line 70
    const/16 p2, 0xf

    .line 71
    .line 72
    invoke-direct {p1, v0, p2}, Ltc;-><init>(Ljava/lang/Object;I)V

    .line 73
    .line 74
    .line 75
    invoke-interface {p0, p1}, Ladco;->z(Lacxs;)V

    .line 76
    .line 77
    .line 78
    goto :goto_2

    .line 79
    :cond_3
    new-instance p0, Lakk;

    .line 80
    .line 81
    const-string p1, "Camera is not active."

    .line 82
    .line 83
    invoke-direct {p0, p1}, Lakk;-><init>(Ljava/lang/String;)V

    .line 84
    .line 85
    .line 86
    invoke-virtual {v0, p0}, Ladby;->c(Ljava/lang/Throwable;)Z

    .line 87
    .line 88
    .line 89
    :goto_2
    invoke-static {v0}, Ljz;->H(Ladds;)Lycb;

    .line 90
    .line 91
    .line 92
    move-result-object p0

    .line 93
    invoke-static {p0}, Laus;->p(Lycb;)Lycb;

    .line 94
    .line 95
    .line 96
    move-result-object p0

    .line 97
    const-string p1, "nonCancellationPropagating(...)"

    .line 98
    .line 99
    invoke-static {p0, p1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 100
    .line 101
    .line 102
    return-object p0
.end method

.method public final f()V
    .locals 2

    .line 1
    new-instance v0, Lms;

    .line 2
    .line 3
    const/4 v1, 0x6

    .line 4
    invoke-direct {v0, p0, v1}, Lms;-><init>(Ljava/lang/Object;I)V

    .line 5
    .line 6
    .line 7
    invoke-static {v0}, Laus;->i(Ljava/lang/Runnable;)V

    .line 8
    .line 9
    .line 10
    return-void
.end method
