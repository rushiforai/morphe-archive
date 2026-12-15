.class public final Lisv;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Litc;


# static fields
.field public static final a:Lxhg;

.field private static final i:Lxaf;


# instance fields
.field public final b:Lycf;

.field public final c:Lite;

.field public final d:Lsxj;

.field public e:Litb;

.field public f:Z

.field public final g:Lqhw;

.field public h:Liqf;

.field private final j:Landroid/content/Context;

.field private final k:Lycf;


# direct methods
.method static constructor <clinit>()V
    .locals 4

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/nga/impl/service/DictationClient"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lisv;->a:Lxhg;

    .line 8
    .line 9
    sget-object v0, Lkyp;->e:Lkyp;

    .line 10
    .line 11
    sget-object v1, Lkyp;->d:Lkyp;

    .line 12
    .line 13
    sget-object v2, Lkyp;->h:Lkyp;

    .line 14
    .line 15
    sget-object v3, Lkyp;->n:Lkyp;

    .line 16
    .line 17
    invoke-static {v0, v1, v2, v3}, Lxaf;->s(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Lxaf;

    .line 18
    .line 19
    .line 20
    move-result-object v0

    .line 21
    sput-object v0, Lisv;->i:Lxaf;

    .line 22
    .line 23
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Lqhw;Lsxj;)V
    .locals 1

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    const/4 v0, 0x0

    .line 5
    iput-boolean v0, p0, Lisv;->f:Z

    .line 6
    .line 7
    iput-object p1, p0, Lisv;->j:Landroid/content/Context;

    .line 8
    .line 9
    iput-object p2, p0, Lisv;->g:Lqhw;

    .line 10
    .line 11
    invoke-static {}, Lnqa;->a()Lnqa;

    .line 12
    .line 13
    .line 14
    move-result-object p2

    .line 15
    iget-object p2, p2, Lnqa;->d:Lycf;

    .line 16
    .line 17
    iput-object p2, p0, Lisv;->b:Lycf;

    .line 18
    .line 19
    invoke-static {}, Lnqa;->a()Lnqa;

    .line 20
    .line 21
    .line 22
    move-result-object v0

    .line 23
    invoke-virtual {v0}, Lnqa;->d()Lycf;

    .line 24
    .line 25
    .line 26
    move-result-object v0

    .line 27
    iput-object v0, p0, Lisv;->k:Lycf;

    .line 28
    .line 29
    sput-object p2, Ldev;->a:Ljava/util/concurrent/Executor;

    .line 30
    .line 31
    new-instance p2, Lite;

    .line 32
    .line 33
    invoke-direct {p2, p1}, Lite;-><init>(Landroid/content/Context;)V

    .line 34
    .line 35
    .line 36
    iput-object p2, p0, Lisv;->c:Lite;

    .line 37
    .line 38
    iput-object p3, p0, Lisv;->d:Lsxj;

    .line 39
    .line 40
    return-void
.end method


# virtual methods
.method public final a()V
    .locals 2

    .line 1
    new-instance v0, Liss;

    .line 2
    .line 3
    const/4 v1, 0x1

    .line 4
    invoke-direct {v0, v1}, Liss;-><init>(I)V

    .line 5
    .line 6
    .line 7
    const-string v1, "disconnecting"

    .line 8
    .line 9
    invoke-virtual {p0, v1, v0}, Lisv;->d(Ljava/lang/String;Lisu;)V

    .line 10
    .line 11
    .line 12
    iget-boolean v0, p0, Lisv;->f:Z

    .line 13
    .line 14
    if-eqz v0, :cond_1

    .line 15
    .line 16
    const/4 v0, 0x0

    .line 17
    iput-boolean v0, p0, Lisv;->f:Z

    .line 18
    .line 19
    iget-object p0, p0, Lisv;->h:Liqf;

    .line 20
    .line 21
    if-eqz p0, :cond_1

    .line 22
    .line 23
    iget-object v1, p0, Liqf;->d:Liqo;

    .line 24
    .line 25
    invoke-virtual {v1, v0}, Liqo;->f(Z)Z

    .line 26
    .line 27
    .line 28
    move-result v0

    .line 29
    if-eqz v0, :cond_0

    .line 30
    .line 31
    invoke-virtual {p0}, Liqf;->e()V

    .line 32
    .line 33
    .line 34
    :cond_0
    sget-object v0, Lsnk;->Q:Lomh;

    .line 35
    .line 36
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 37
    .line 38
    .line 39
    move-result-object v0

    .line 40
    check-cast v0, Ljava/lang/Boolean;

    .line 41
    .line 42
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 43
    .line 44
    .line 45
    move-result v0

    .line 46
    if-eqz v0, :cond_1

    .line 47
    .line 48
    iget-object v0, p0, Liqf;->e:Liqm;

    .line 49
    .line 50
    iget-boolean v0, v0, Liqm;->d:Z

    .line 51
    .line 52
    if-eqz v0, :cond_1

    .line 53
    .line 54
    const-string v0, "Service disconnected while waiting for stop to start fallback."

    .line 55
    .line 56
    invoke-virtual {p0, v0}, Liqf;->c(Ljava/lang/String;)V

    .line 57
    .line 58
    .line 59
    :cond_1
    return-void
.end method

.method public final b()V
    .locals 0

    .line 1
    sget-object p0, Litq;->a:Ljava/util/concurrent/atomic/AtomicReference;

    .line 2
    .line 3
    invoke-virtual {p0}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    check-cast p0, Litq;

    .line 8
    .line 9
    if-eqz p0, :cond_0

    .line 10
    .line 11
    invoke-virtual {p0}, Litq;->h()V

    .line 12
    .line 13
    .line 14
    :cond_0
    return-void
.end method

.method public final c(Ljava/lang/String;Ljava/lang/Runnable;)V
    .locals 2

    .line 1
    new-instance v0, Lycw;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    invoke-static {p2, v1}, Ljava/util/concurrent/Executors;->callable(Ljava/lang/Runnable;Ljava/lang/Object;)Ljava/util/concurrent/Callable;

    .line 5
    .line 6
    .line 7
    move-result-object p2

    .line 8
    invoke-direct {v0, p2}, Lycw;-><init>(Ljava/util/concurrent/Callable;)V

    .line 9
    .line 10
    .line 11
    iget-object p0, p0, Lisv;->k:Lycf;

    .line 12
    .line 13
    invoke-interface {p0, v0}, Ljava/util/concurrent/Executor;->execute(Ljava/lang/Runnable;)V

    .line 14
    .line 15
    .line 16
    new-instance p0, Liro;

    .line 17
    .line 18
    invoke-direct {p0, p1}, Liro;-><init>(Ljava/lang/String;)V

    .line 19
    .line 20
    .line 21
    sget-object p1, Lnqi;->b:Lnqi;

    .line 22
    .line 23
    new-instance p2, Lybp;

    .line 24
    .line 25
    invoke-direct {p2, v0, p0}, Lybp;-><init>(Lycb;Lybn;)V

    .line 26
    .line 27
    .line 28
    invoke-interface {v0, p2, p1}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 29
    .line 30
    .line 31
    return-void
.end method

.method public final d(Ljava/lang/String;Lisu;)V
    .locals 3

    .line 1
    new-instance v0, Liov;

    .line 2
    .line 3
    const/16 v1, 0x8

    .line 4
    .line 5
    const/4 v2, 0x0

    .line 6
    invoke-direct {v0, p0, p2, v1, v2}, Liov;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 7
    .line 8
    .line 9
    invoke-virtual {p0, p1, v0}, Lisv;->c(Ljava/lang/String;Ljava/lang/Runnable;)V

    .line 10
    .line 11
    .line 12
    return-void
.end method

.method public final e(Lest;)V
    .locals 2

    .line 1
    new-instance v0, Lisr;

    .line 2
    .line 3
    const/4 v1, 0x2

    .line 4
    invoke-direct {v0, p1, v1}, Lisr;-><init>(Laaxe;I)V

    .line 5
    .line 6
    .line 7
    const-string p1, "sending button pressed event"

    .line 8
    .line 9
    invoke-virtual {p0, p1, v0}, Lisv;->d(Ljava/lang/String;Lisu;)V

    .line 10
    .line 11
    .line 12
    return-void
.end method

.method public final f()V
    .locals 3

    .line 1
    iget-object v0, p0, Lisv;->c:Lite;

    .line 2
    .line 3
    invoke-virtual {v0}, Lite;->a()Lesx;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    new-instance v1, Lisr;

    .line 8
    .line 9
    const/4 v2, 0x0

    .line 10
    invoke-direct {v1, v0, v2}, Lisr;-><init>(Laaxe;I)V

    .line 11
    .line 12
    .line 13
    const-string v0, "sending keyboard opened event"

    .line 14
    .line 15
    invoke-virtual {p0, v0, v1}, Lisv;->d(Ljava/lang/String;Lisu;)V

    .line 16
    .line 17
    .line 18
    return-void
.end method

.method public final g()V
    .locals 2

    .line 1
    new-instance v0, Liss;

    .line 2
    .line 3
    const/4 v1, 0x2

    .line 4
    invoke-direct {v0, v1}, Liss;-><init>(I)V

    .line 5
    .line 6
    .line 7
    const-string v1, "sending dictation end request"

    .line 8
    .line 9
    invoke-virtual {p0, v1, v0}, Lisv;->d(Ljava/lang/String;Lisu;)V

    .line 10
    .line 11
    .line 12
    return-void
.end method

.method public final h()V
    .locals 2

    .line 1
    new-instance v0, Liss;

    .line 2
    .line 3
    const/4 v1, 0x3

    .line 4
    invoke-direct {v0, v1}, Liss;-><init>(I)V

    .line 5
    .line 6
    .line 7
    const-string v1, "sending dictation start request"

    .line 8
    .line 9
    invoke-virtual {p0, v1, v0}, Lisv;->d(Ljava/lang/String;Lisu;)V

    .line 10
    .line 11
    .line 12
    return-void
.end method

.method public final i(Lkyp;)V
    .locals 2

    .line 1
    sget-object v0, Lkyp;->a:Lkyp;

    .line 2
    .line 3
    invoke-virtual {p1, v0}, Lkyp;->equals(Ljava/lang/Object;)Z

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    if-nez v0, :cond_2

    .line 8
    .line 9
    invoke-static {}, Lipo;->a()Lipm;

    .line 10
    .line 11
    .line 12
    move-result-object v0

    .line 13
    sget-object v1, Lsnk;->Q:Lomh;

    .line 14
    .line 15
    invoke-interface {v1}, Lomh;->g()Ljava/lang/Object;

    .line 16
    .line 17
    .line 18
    move-result-object v1

    .line 19
    check-cast v1, Ljava/lang/Boolean;

    .line 20
    .line 21
    invoke-virtual {v1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 22
    .line 23
    .line 24
    move-result v1

    .line 25
    if-eqz v1, :cond_0

    .line 26
    .line 27
    iget-object v1, p0, Lisv;->j:Landroid/content/Context;

    .line 28
    .line 29
    invoke-static {v1}, Lkrl;->n(Landroid/content/Context;)Z

    .line 30
    .line 31
    .line 32
    move-result v1

    .line 33
    if-eqz v1, :cond_0

    .line 34
    .line 35
    sget-object v1, Lkyp;->e:Lkyp;

    .line 36
    .line 37
    invoke-virtual {p1, v1}, Lkyp;->equals(Ljava/lang/Object;)Z

    .line 38
    .line 39
    .line 40
    move-result v1

    .line 41
    if-eqz v1, :cond_0

    .line 42
    .line 43
    iget-object v0, v0, Lipm;->j:Lkyd;

    .line 44
    .line 45
    invoke-static {v0}, Lvki;->bf(Lkyd;)Z

    .line 46
    .line 47
    .line 48
    move-result v0

    .line 49
    if-nez v0, :cond_0

    .line 50
    .line 51
    sget-object p1, Lkyp;->s:Lkyp;

    .line 52
    .line 53
    :cond_0
    invoke-static {}, Litq;->d()Litq;

    .line 54
    .line 55
    .line 56
    move-result-object v0

    .line 57
    if-eqz v0, :cond_1

    .line 58
    .line 59
    invoke-virtual {v0, p1}, Litq;->e(Lkyp;)V

    .line 60
    .line 61
    .line 62
    :cond_1
    sget-object v0, Lisv;->i:Lxaf;

    .line 63
    .line 64
    invoke-virtual {v0, p1}, Lxaf;->contains(Ljava/lang/Object;)Z

    .line 65
    .line 66
    .line 67
    move-result v0

    .line 68
    if-eqz v0, :cond_2

    .line 69
    .line 70
    iget-object v0, p0, Lisv;->c:Lite;

    .line 71
    .line 72
    invoke-virtual {v0}, Lite;->a()Lesx;

    .line 73
    .line 74
    .line 75
    move-result-object v0

    .line 76
    new-instance v1, Lisq;

    .line 77
    .line 78
    invoke-direct {v1, p1, v0}, Lisq;-><init>(Lkyp;Lesx;)V

    .line 79
    .line 80
    .line 81
    const-string p1, "sending keyboard tip event"

    .line 82
    .line 83
    invoke-virtual {p0, p1, v1}, Lisv;->d(Ljava/lang/String;Lisu;)V

    .line 84
    .line 85
    .line 86
    :cond_2
    return-void
.end method

.method public final j(Lkyl;)V
    .locals 2

    .line 1
    new-instance v0, List;

    .line 2
    .line 3
    const/4 v1, 0x1

    .line 4
    invoke-direct {v0, p1, v1}, List;-><init>(Ljava/lang/Enum;I)V

    .line 5
    .line 6
    .line 7
    const-string p1, "sending keyboard ui event"

    .line 8
    .line 9
    invoke-virtual {p0, p1, v0}, Lisv;->d(Ljava/lang/String;Lisu;)V

    .line 10
    .line 11
    .line 12
    return-void
.end method

.method public final k()V
    .locals 4

    .line 1
    iget-object v0, p0, Lisv;->c:Lite;

    .line 2
    .line 3
    invoke-virtual {v0}, Lite;->a()Lesx;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    new-instance v1, Liov;

    .line 8
    .line 9
    const/16 v2, 0x9

    .line 10
    .line 11
    const/4 v3, 0x0

    .line 12
    invoke-direct {v1, p0, v0, v2, v3}, Liov;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 13
    .line 14
    .line 15
    new-instance v0, Lycw;

    .line 16
    .line 17
    invoke-static {v1, v3}, Ljava/util/concurrent/Executors;->callable(Ljava/lang/Runnable;Ljava/lang/Object;)Ljava/util/concurrent/Callable;

    .line 18
    .line 19
    .line 20
    move-result-object v1

    .line 21
    invoke-direct {v0, v1}, Lycw;-><init>(Ljava/util/concurrent/Callable;)V

    .line 22
    .line 23
    .line 24
    iget-object p0, p0, Lisv;->b:Lycf;

    .line 25
    .line 26
    invoke-interface {p0, v0}, Ljava/util/concurrent/Executor;->execute(Ljava/lang/Runnable;)V

    .line 27
    .line 28
    .line 29
    new-instance p0, Liro;

    .line 30
    .line 31
    const-string v1, "Connecting to backend"

    .line 32
    .line 33
    invoke-direct {p0, v1}, Liro;-><init>(Ljava/lang/String;)V

    .line 34
    .line 35
    .line 36
    sget-object v1, Lnqi;->b:Lnqi;

    .line 37
    .line 38
    new-instance v2, Lybp;

    .line 39
    .line 40
    invoke-direct {v2, v0, p0}, Lybp;-><init>(Lycb;Lybn;)V

    .line 41
    .line 42
    .line 43
    invoke-interface {v0, v2, v1}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 44
    .line 45
    .line 46
    return-void
.end method
