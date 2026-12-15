.class public final Lkrr;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lsmk;


# instance fields
.field public a:Landroid/content/Context;

.field public final b:Lycf;

.field public volatile c:Lsmk;

.field public d:Landroid/view/inputmethod/EditorInfo;

.field public e:Z

.field public f:Lqge;

.field public g:Lqpd;

.field public final h:Lqhw;

.field public final i:Lqbq;

.field private final j:Lsmh;

.field private final k:Lsmo;

.field private l:Lsml;


# direct methods
.method public constructor <init>(Landroid/content/Context;Lqhw;Lsmh;Lsmo;)V
    .locals 2

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Lqbq;

    .line 5
    .line 6
    const/4 v1, 0x2

    .line 7
    invoke-direct {v0, p0, v1}, Lqbq;-><init>(Lkrr;I)V

    .line 8
    .line 9
    .line 10
    iput-object v0, p0, Lkrr;->i:Lqbq;

    .line 11
    .line 12
    iput-object p1, p0, Lkrr;->a:Landroid/content/Context;

    .line 13
    .line 14
    iput-object p2, p0, Lkrr;->h:Lqhw;

    .line 15
    .line 16
    iput-object p3, p0, Lkrr;->j:Lsmh;

    .line 17
    .line 18
    iput-object p4, p0, Lkrr;->k:Lsmo;

    .line 19
    .line 20
    sget-object p1, Lnqi;->a:Lnqi;

    .line 21
    .line 22
    iput-object p1, p0, Lkrr;->b:Lycf;

    .line 23
    .line 24
    const-class p0, Lsmu;

    .line 25
    .line 26
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 27
    .line 28
    .line 29
    move-result-object p2

    .line 30
    invoke-virtual {p2, v0, p0, p1}, Lqpm;->e(Lqpl;Ljava/lang/Class;Ljava/util/concurrent/Executor;)V

    .line 31
    .line 32
    .line 33
    return-void
.end method


# virtual methods
.method public final a(Landroid/view/inputmethod/EditorInfo;Z)V
    .locals 2

    .line 1
    new-instance v0, Lpto;

    .line 2
    .line 3
    const/4 v1, 0x1

    .line 4
    invoke-direct {v0, p0, p1, p2, v1}, Lpto;-><init>(Lkrr;Landroid/view/inputmethod/EditorInfo;ZI)V

    .line 5
    .line 6
    .line 7
    iget-object p0, p0, Lkrr;->b:Lycf;

    .line 8
    .line 9
    invoke-interface {p0, v0}, Lycf;->execute(Ljava/lang/Runnable;)V

    .line 10
    .line 11
    .line 12
    return-void
.end method

.method public final b()V
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    throw p0
.end method

.method public final c(Lsna;)V
    .locals 2

    .line 1
    new-instance v0, Lbwq;

    .line 2
    .line 3
    const/16 v1, 0x11

    .line 4
    .line 5
    invoke-direct {v0, p0, p1, v1}, Lbwq;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 6
    .line 7
    .line 8
    iget-object p0, p0, Lkrr;->b:Lycf;

    .line 9
    .line 10
    invoke-interface {p0, v0}, Lycf;->execute(Ljava/lang/Runnable;)V

    .line 11
    .line 12
    .line 13
    return-void
.end method

.method public final d(Lqge;)V
    .locals 2

    .line 1
    new-instance v0, Lbwq;

    .line 2
    .line 3
    const/16 v1, 0x10

    .line 4
    .line 5
    invoke-direct {v0, p0, p1, v1}, Lbwq;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 6
    .line 7
    .line 8
    iget-object p0, p0, Lkrr;->b:Lycf;

    .line 9
    .line 10
    invoke-interface {p0, v0}, Lycf;->execute(Ljava/lang/Runnable;)V

    .line 11
    .line 12
    .line 13
    return-void
.end method

.method public final e(Z)V
    .locals 2

    .line 1
    new-instance v0, Lkrp;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    invoke-direct {v0, p0, p1, v1}, Lkrp;-><init>(Ljava/lang/Object;ZI)V

    .line 5
    .line 6
    .line 7
    iget-object p0, p0, Lkrr;->b:Lycf;

    .line 8
    .line 9
    invoke-interface {p0, v0}, Lycf;->execute(Ljava/lang/Runnable;)V

    .line 10
    .line 11
    .line 12
    return-void
.end method

.method public final f(Lsmj;)V
    .locals 2

    .line 1
    new-instance v0, Ljxh;

    .line 2
    .line 3
    const/16 v1, 0x14

    .line 4
    .line 5
    invoke-direct {v0, p0, p1, v1}, Ljxh;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 6
    .line 7
    .line 8
    iget-object p0, p0, Lkrr;->b:Lycf;

    .line 9
    .line 10
    invoke-interface {p0, v0}, Lycf;->execute(Ljava/lang/Runnable;)V

    .line 11
    .line 12
    .line 13
    return-void
.end method

.method public final g(Lojj;)Z
    .locals 4

    .line 1
    invoke-static {}, La;->ak()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    invoke-virtual {p0, p1}, Lkrr;->p(Lojj;)Z

    .line 8
    .line 9
    .line 10
    move-result p0

    .line 11
    goto :goto_1

    .line 12
    :cond_0
    iget-object v0, p0, Lkrr;->b:Lycf;

    .line 13
    .line 14
    new-instance v1, Lkfv;

    .line 15
    .line 16
    const/4 v2, 0x3

    .line 17
    const/4 v3, 0x0

    .line 18
    invoke-direct {v1, p0, p1, v2, v3}, Lkfv;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 19
    .line 20
    .line 21
    invoke-interface {v0, v1}, Lycf;->hW(Ljava/util/concurrent/Callable;)Lycb;

    .line 22
    .line 23
    .line 24
    move-result-object p0

    .line 25
    :goto_0
    :try_start_0
    invoke-interface {p0}, Lycb;->get()Ljava/lang/Object;

    .line 26
    .line 27
    .line 28
    move-result-object p1

    .line 29
    check-cast p1, Ljava/lang/Boolean;

    .line 30
    .line 31
    invoke-virtual {p1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 32
    .line 33
    .line 34
    move-result p0
    :try_end_0
    .catch Ljava/lang/InterruptedException; {:try_start_0 .. :try_end_0} :catch_1
    .catch Ljava/util/concurrent/ExecutionException; {:try_start_0 .. :try_end_0} :catch_0

    .line 35
    goto :goto_1

    .line 36
    :catch_0
    const/4 p0, 0x0

    .line 37
    :goto_1
    return p0

    .line 38
    :catch_1
    goto :goto_0
.end method

.method public final h()Z
    .locals 0

    .line 1
    iget-object p0, p0, Lkrr;->c:Lsmk;

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    invoke-interface {p0}, Lsmk;->h()Z

    .line 6
    .line 7
    .line 8
    move-result p0

    .line 9
    if-eqz p0, :cond_0

    .line 10
    .line 11
    const/4 p0, 0x1

    .line 12
    goto :goto_0

    .line 13
    :cond_0
    const/4 p0, 0x0

    .line 14
    :goto_0
    return p0
.end method

.method public final i(I)Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    throw p0
.end method

.method public final j()Z
    .locals 0

    .line 1
    iget-object p0, p0, Lkrr;->c:Lsmk;

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    invoke-interface {p0}, Lsmk;->j()Z

    .line 6
    .line 7
    .line 8
    move-result p0

    .line 9
    if-eqz p0, :cond_0

    .line 10
    .line 11
    const/4 p0, 0x1

    .line 12
    goto :goto_0

    .line 13
    :cond_0
    const/4 p0, 0x0

    .line 14
    :goto_0
    return p0
.end method

.method public final k()V
    .locals 1

    .line 1
    const/4 v0, 0x0

    .line 2
    iput-object v0, p0, Lkrr;->d:Landroid/view/inputmethod/EditorInfo;

    .line 3
    .line 4
    iput-object v0, p0, Lkrr;->f:Lqge;

    .line 5
    .line 6
    const/4 v0, 0x0

    .line 7
    iput-boolean v0, p0, Lkrr;->e:Z

    .line 8
    .line 9
    return-void
.end method

.method public final l()[B
    .locals 0

    .line 1
    iget-object p0, p0, Lkrr;->c:Lsmk;

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    invoke-interface {p0}, Lsmk;->l()[B

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    return-object p0

    .line 10
    :cond_0
    const/4 p0, 0x0

    .line 11
    return-object p0
.end method

.method public final synthetic m(Lsme;)[B
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    throw p0
.end method

.method public final n()V
    .locals 6

    .line 1
    iget-object v0, p0, Lkrr;->l:Lsml;

    .line 2
    .line 3
    if-eqz v0, :cond_1

    .line 4
    .line 5
    iget-object v1, p0, Lkrr;->a:Landroid/content/Context;

    .line 6
    .line 7
    iget-object v2, p0, Lkrr;->j:Lsmh;

    .line 8
    .line 9
    iget-object v3, p0, Lkrr;->k:Lsmo;

    .line 10
    .line 11
    new-instance v4, Lkrq;

    .line 12
    .line 13
    const/4 v5, 0x0

    .line 14
    invoke-direct {v4, p0, v5}, Lkrq;-><init>(Ljava/lang/Object;I)V

    .line 15
    .line 16
    .line 17
    invoke-interface {v0, v1, v2, v3, v4}, Lsml;->a(Landroid/content/Context;Lsmh;Lsmo;Lwsj;)Lsmk;

    .line 18
    .line 19
    .line 20
    move-result-object v0

    .line 21
    iget-object v1, p0, Lkrr;->d:Landroid/view/inputmethod/EditorInfo;

    .line 22
    .line 23
    if-eqz v1, :cond_0

    .line 24
    .line 25
    iget-boolean v2, p0, Lkrr;->e:Z

    .line 26
    .line 27
    invoke-interface {v0, v1, v2}, Lsmk;->a(Landroid/view/inputmethod/EditorInfo;Z)V

    .line 28
    .line 29
    .line 30
    :cond_0
    iget-object v1, p0, Lkrr;->f:Lqge;

    .line 31
    .line 32
    if-eqz v1, :cond_2

    .line 33
    .line 34
    invoke-interface {v0, v1}, Lsmk;->d(Lqge;)V

    .line 35
    .line 36
    .line 37
    goto :goto_0

    .line 38
    :cond_1
    const/4 v0, 0x0

    .line 39
    :cond_2
    :goto_0
    iput-object v0, p0, Lkrr;->c:Lsmk;

    .line 40
    .line 41
    return-void
.end method

.method public final o(Lsml;)V
    .locals 4

    .line 1
    iput-object p1, p0, Lkrr;->l:Lsml;

    .line 2
    .line 3
    iget-object p1, p0, Lkrr;->c:Lsmk;

    .line 4
    .line 5
    if-eqz p1, :cond_2

    .line 6
    .line 7
    invoke-interface {p1}, Lsmk;->h()Z

    .line 8
    .line 9
    .line 10
    move-result v0

    .line 11
    if-eqz v0, :cond_0

    .line 12
    .line 13
    iget-object v0, p0, Lkrr;->g:Lqpd;

    .line 14
    .line 15
    if-nez v0, :cond_0

    .line 16
    .line 17
    new-instance v0, Ljuo;

    .line 18
    .line 19
    const/16 v1, 0xa

    .line 20
    .line 21
    invoke-direct {v0, v1}, Ljuo;-><init>(I)V

    .line 22
    .line 23
    .line 24
    new-instance v1, Ljxh;

    .line 25
    .line 26
    const/16 v2, 0x13

    .line 27
    .line 28
    invoke-direct {v1, p0, p1, v2}, Ljxh;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 29
    .line 30
    .line 31
    sget-object p1, Lsmx;->b:Lqpc;

    .line 32
    .line 33
    invoke-virtual {p1}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 34
    .line 35
    .line 36
    move-result-object p1

    .line 37
    sget-object v2, Lqpg;->a:Ljava/util/Map;

    .line 38
    .line 39
    new-instance v2, Lqpf;

    .line 40
    .line 41
    const/4 v3, 0x0

    .line 42
    invoke-direct {v2, v3, v0, v1, p1}, Lqpf;-><init>(ZLjava/lang/Runnable;Ljava/lang/Runnable;Ljava/lang/Class;)V

    .line 43
    .line 44
    .line 45
    iput-object v2, p0, Lkrr;->g:Lqpd;

    .line 46
    .line 47
    sget-object p0, Lnqi;->b:Lnqi;

    .line 48
    .line 49
    invoke-virtual {v2, p0}, Lqpd;->e(Ljava/util/concurrent/Executor;)V

    .line 50
    .line 51
    .line 52
    goto :goto_0

    .line 53
    :cond_0
    iget-object v0, p0, Lkrr;->d:Landroid/view/inputmethod/EditorInfo;

    .line 54
    .line 55
    if-eqz v0, :cond_1

    .line 56
    .line 57
    sget-object v0, Lsna;->r:Lsna;

    .line 58
    .line 59
    invoke-interface {p1, v0}, Lsmk;->c(Lsna;)V

    .line 60
    .line 61
    .line 62
    :cond_1
    invoke-virtual {p0}, Lkrr;->n()V

    .line 63
    .line 64
    .line 65
    goto :goto_0

    .line 66
    :cond_2
    invoke-virtual {p0}, Lkrr;->n()V

    .line 67
    .line 68
    .line 69
    :goto_0
    return-void
.end method

.method public final p(Lojj;)Z
    .locals 0

    .line 1
    iget-object p0, p0, Lkrr;->c:Lsmk;

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    invoke-interface {p0, p1}, Lsmk;->g(Lojj;)Z

    .line 6
    .line 7
    .line 8
    move-result p0

    .line 9
    if-eqz p0, :cond_0

    .line 10
    .line 11
    const/4 p0, 0x1

    .line 12
    goto :goto_0

    .line 13
    :cond_0
    const/4 p0, 0x0

    .line 14
    :goto_0
    return p0
.end method
