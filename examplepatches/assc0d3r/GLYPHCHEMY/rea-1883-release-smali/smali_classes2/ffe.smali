.class final Lffe;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lqxc;


# instance fields
.field final synthetic a:[Z

.field final synthetic b:Landroid/view/View;

.field final synthetic c:Lmsa;

.field final synthetic d:Ljava/lang/Runnable;

.field final synthetic e:Lqxf;

.field final synthetic f:[Z

.field final synthetic g:Lmtp;

.field final synthetic h:Z

.field final synthetic i:Ljava/lang/Runnable;

.field final synthetic j:Ljava/lang/Runnable;

.field final synthetic k:Lffh;

.field final synthetic l:Loki;


# direct methods
.method public constructor <init>(Lffh;[ZLandroid/view/View;Lmsa;Ljava/lang/Runnable;Lqxf;Loki;[ZLmtp;ZLjava/lang/Runnable;Ljava/lang/Runnable;)V
    .locals 0

    .line 1
    iput-object p2, p0, Lffe;->a:[Z

    .line 2
    .line 3
    iput-object p3, p0, Lffe;->b:Landroid/view/View;

    .line 4
    .line 5
    iput-object p4, p0, Lffe;->c:Lmsa;

    .line 6
    .line 7
    iput-object p5, p0, Lffe;->d:Ljava/lang/Runnable;

    .line 8
    .line 9
    iput-object p6, p0, Lffe;->e:Lqxf;

    .line 10
    .line 11
    iput-object p7, p0, Lffe;->l:Loki;

    .line 12
    .line 13
    iput-object p8, p0, Lffe;->f:[Z

    .line 14
    .line 15
    iput-object p9, p0, Lffe;->g:Lmtp;

    .line 16
    .line 17
    iput-boolean p10, p0, Lffe;->h:Z

    .line 18
    .line 19
    iput-object p11, p0, Lffe;->i:Ljava/lang/Runnable;

    .line 20
    .line 21
    iput-object p12, p0, Lffe;->j:Ljava/lang/Runnable;

    .line 22
    .line 23
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 24
    .line 25
    .line 26
    iput-object p1, p0, Lffe;->k:Lffh;

    .line 27
    .line 28
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 29
    .line 30
    .line 31
    return-void
.end method

.method private final j(Landroid/view/View;)V
    .locals 4

    .line 1
    iget-object v0, p0, Lffe;->a:[Z

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    aget-boolean v0, v0, v1

    .line 5
    .line 6
    if-nez v0, :cond_1

    .line 7
    .line 8
    iget-object v0, p0, Lffe;->b:Landroid/view/View;

    .line 9
    .line 10
    if-ne p1, v0, :cond_1

    .line 11
    .line 12
    iget-object v0, p0, Lffe;->c:Lmsa;

    .line 13
    .line 14
    invoke-static {}, Lmtq;->a()Lmsa;

    .line 15
    .line 16
    .line 17
    move-result-object v2

    .line 18
    const/4 v3, 0x0

    .line 19
    if-eq v2, v0, :cond_0

    .line 20
    .line 21
    iget-object v0, p0, Lffe;->d:Ljava/lang/Runnable;

    .line 22
    .line 23
    invoke-interface {v0}, Ljava/lang/Runnable;->run()V

    .line 24
    .line 25
    .line 26
    iget-object p0, p0, Lffe;->e:Lqxf;

    .line 27
    .line 28
    invoke-interface {p0, p1, v3, v1}, Lqxf;->i(Landroid/view/View;Landroid/animation/Animator;Z)V

    .line 29
    .line 30
    .line 31
    goto :goto_0

    .line 32
    :cond_0
    iget-object v0, p0, Lffe;->k:Lffh;

    .line 33
    .line 34
    iput-object v3, v0, Lffh;->c:Landroid/view/View;

    .line 35
    .line 36
    iput-object p1, v0, Lffh;->b:Landroid/view/View;

    .line 37
    .line 38
    invoke-static {}, Ltsh;->a()I

    .line 39
    .line 40
    .line 41
    move-result v2

    .line 42
    invoke-virtual {p1, v1, v1, v1, v2}, Landroid/view/View;->setPadding(IIII)V

    .line 43
    .line 44
    .line 45
    iget-object p1, p0, Lffe;->l:Loki;

    .line 46
    .line 47
    invoke-static {p1, v1}, Lffh;->d(Loki;Z)V

    .line 48
    .line 49
    .line 50
    iget-object p1, p0, Lffe;->f:[Z

    .line 51
    .line 52
    aget-boolean v2, p1, v1

    .line 53
    .line 54
    if-nez v2, :cond_1

    .line 55
    .line 56
    iget-object p0, p0, Lffe;->g:Lmtp;

    .line 57
    .line 58
    sget-object v2, Lnqi;->a:Lnqi;

    .line 59
    .line 60
    invoke-virtual {p0, v2}, Lmtp;->d(Ljava/util/concurrent/Executor;)V

    .line 61
    .line 62
    .line 63
    iget-object p0, v0, Lffh;->e:Ltsg;

    .line 64
    .line 65
    invoke-virtual {p0, v2}, Ltsg;->d(Ljava/util/concurrent/Executor;)V

    .line 66
    .line 67
    .line 68
    const/4 p0, 0x1

    .line 69
    aput-boolean p0, p1, v1

    .line 70
    .line 71
    :cond_1
    :goto_0
    return-void
.end method


# virtual methods
.method public final a()V
    .locals 0

    .line 1
    iget-object p0, p0, Lffe;->d:Ljava/lang/Runnable;

    .line 2
    .line 3
    invoke-interface {p0}, Ljava/lang/Runnable;->run()V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final b(Landroid/view/View;)V
    .locals 0

    .line 1
    iget-object p0, p0, Lffe;->d:Ljava/lang/Runnable;

    .line 2
    .line 3
    invoke-interface {p0}, Ljava/lang/Runnable;->run()V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final c(Landroid/view/View;)V
    .locals 3

    .line 1
    iget-object v0, p0, Lffe;->k:Lffh;

    .line 2
    .line 3
    iget-object v1, v0, Lffh;->b:Landroid/view/View;

    .line 4
    .line 5
    invoke-static {v1, p1}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 6
    .line 7
    .line 8
    move-result v1

    .line 9
    if-eqz v1, :cond_0

    .line 10
    .line 11
    const/4 v1, 0x0

    .line 12
    iput-object v1, v0, Lffh;->b:Landroid/view/View;

    .line 13
    .line 14
    iget-object v1, p0, Lffe;->a:[Z

    .line 15
    .line 16
    const/4 v2, 0x0

    .line 17
    aget-boolean v1, v1, v2

    .line 18
    .line 19
    if-nez v1, :cond_0

    .line 20
    .line 21
    iget-boolean v1, p0, Lffe;->h:Z

    .line 22
    .line 23
    if-nez v1, :cond_0

    .line 24
    .line 25
    iput-object p1, v0, Lffh;->c:Landroid/view/View;

    .line 26
    .line 27
    :cond_0
    iget-boolean p1, p0, Lffe;->h:Z

    .line 28
    .line 29
    if-eqz p1, :cond_1

    .line 30
    .line 31
    iget-object p1, p0, Lffe;->i:Ljava/lang/Runnable;

    .line 32
    .line 33
    invoke-interface {p1}, Ljava/lang/Runnable;->run()V

    .line 34
    .line 35
    .line 36
    :cond_1
    iget-object p1, p0, Lffe;->l:Loki;

    .line 37
    .line 38
    const/4 v0, 0x1

    .line 39
    invoke-static {p1, v0}, Lffh;->d(Loki;Z)V

    .line 40
    .line 41
    .line 42
    iget-object p0, p0, Lffe;->j:Ljava/lang/Runnable;

    .line 43
    .line 44
    invoke-interface {p0}, Ljava/lang/Runnable;->run()V

    .line 45
    .line 46
    .line 47
    return-void
.end method

.method public final synthetic d(Landroid/view/View;)V
    .locals 0

    .line 1
    return-void
.end method

.method public final e(Landroid/view/View;)V
    .locals 0

    .line 1
    invoke-direct {p0, p1}, Lffe;->j(Landroid/view/View;)V

    .line 2
    .line 3
    .line 4
    return-void
.end method

.method public final synthetic f(Landroid/view/View;)V
    .locals 0

    .line 1
    return-void
.end method

.method public final g(Landroid/view/View;)V
    .locals 1

    .line 1
    const/4 p0, 0x0

    .line 2
    invoke-static {}, Ltsh;->a()I

    .line 3
    .line 4
    .line 5
    move-result v0

    .line 6
    invoke-virtual {p1, p0, p0, p0, v0}, Landroid/view/View;->setPadding(IIII)V

    .line 7
    .line 8
    .line 9
    return-void
.end method

.method public final h()V
    .locals 0

    .line 1
    iget-object p0, p0, Lffe;->d:Ljava/lang/Runnable;

    .line 2
    .line 3
    invoke-interface {p0}, Ljava/lang/Runnable;->run()V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final i(Landroid/view/View;)V
    .locals 0

    .line 1
    invoke-direct {p0, p1}, Lffe;->j(Landroid/view/View;)V

    .line 2
    .line 3
    .line 4
    return-void
.end method
