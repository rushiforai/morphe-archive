.class public final Lhhf;
.super Lhij;
.source "PG"


# static fields
.field public static final a:Lxin;


# instance fields
.field public b:Landroid/content/Context;

.field public c:Ljava/util/concurrent/ExecutorService;

.field public d:Lskw;

.field public e:Lqhw;

.field public final f:Z


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "HandwritingHWRReco"

    .line 2
    .line 3
    invoke-static {v0}, Lxin;->i(Ljava/lang/String;)Lxin;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lhhf;->a:Lxin;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>()V
    .locals 1

    const/4 v0, 0x0

    .line 7
    invoke-direct {p0, v0}, Lhhf;-><init>(Z)V

    return-void
.end method

.method public constructor <init>(Z)V
    .locals 0

    .line 1
    invoke-direct {p0}, Lhij;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-boolean p1, p0, Lhhf;->f:Z

    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final a()Lhjb;
    .locals 0

    .line 1
    iget-object p0, p0, Lhhf;->b:Landroid/content/Context;

    .line 2
    .line 3
    invoke-static {p0}, Lhjb;->a(Landroid/content/Context;)Lhjb;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    return-object p0
.end method

.method public final b(Lqhw;IIZJ)V
    .locals 3

    .line 1
    sget-object v0, Lhig;->a:Lhig;

    .line 2
    .line 3
    invoke-interface {p1, v0, p5, p6}, Lqhw;->p(Lqif;J)V

    .line 4
    .line 5
    .line 6
    sget-object v0, Lhid;->b:Lhid;

    .line 7
    .line 8
    invoke-static {p2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 9
    .line 10
    .line 11
    move-result-object p2

    .line 12
    const/4 v1, 0x6

    .line 13
    new-array v1, v1, [Ljava/lang/Object;

    .line 14
    .line 15
    const/4 v2, 0x0

    .line 16
    aput-object p2, v1, v2

    .line 17
    .line 18
    invoke-static {p3}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 19
    .line 20
    .line 21
    move-result-object p2

    .line 22
    const/4 p3, 0x1

    .line 23
    aput-object p2, v1, p3

    .line 24
    .line 25
    invoke-static {p4}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 26
    .line 27
    .line 28
    move-result-object p2

    .line 29
    const/4 p3, 0x2

    .line 30
    aput-object p2, v1, p3

    .line 31
    .line 32
    long-to-int p2, p5

    .line 33
    invoke-static {p2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 34
    .line 35
    .line 36
    move-result-object p2

    .line 37
    const/4 p3, 0x3

    .line 38
    aput-object p2, v1, p3

    .line 39
    .line 40
    iget-object p2, p0, Lhhf;->d:Lskw;

    .line 41
    .line 42
    iget-boolean p0, p0, Lhhf;->f:Z

    .line 43
    .line 44
    invoke-static {p0}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 45
    .line 46
    .line 47
    move-result-object p0

    .line 48
    const/4 p3, 0x4

    .line 49
    aput-object p2, v1, p3

    .line 50
    .line 51
    const/4 p2, 0x5

    .line 52
    aput-object p0, v1, p2

    .line 53
    .line 54
    invoke-interface {p1, v0, v1}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 55
    .line 56
    .line 57
    return-void
.end method

.method public final c(Z)V
    .locals 11

    .line 1
    iget-object v0, p0, Lhhf;->c:Ljava/util/concurrent/ExecutorService;

    .line 2
    .line 3
    invoke-virtual {p0}, Lhhf;->a()Lhjb;

    .line 4
    .line 5
    .line 6
    move-result-object v4

    .line 7
    new-instance v1, Lhhc;

    .line 8
    .line 9
    iget-object v2, p0, Lhhf;->b:Landroid/content/Context;

    .line 10
    .line 11
    iget-object v3, p0, Lhhf;->d:Lskw;

    .line 12
    .line 13
    new-instance v6, Lgqi;

    .line 14
    .line 15
    invoke-direct {v6}, Ljava/lang/Object;-><init>()V

    .line 16
    .line 17
    .line 18
    iget-object v7, v4, Lhjb;->g:Lhin;

    .line 19
    .line 20
    iget-object v8, p0, Lhhf;->e:Lqhw;

    .line 21
    .line 22
    iget-object v10, p0, Lhhf;->c:Ljava/util/concurrent/ExecutorService;

    .line 23
    .line 24
    move-object v5, p0

    .line 25
    move v9, p1

    .line 26
    invoke-direct/range {v1 .. v10}, Lhhc;-><init>(Landroid/content/Context;Lskw;Lhjb;Lhhf;Lgqi;Lhin;Lqhw;ZLjava/util/concurrent/Executor;)V

    .line 27
    .line 28
    .line 29
    invoke-interface {v0, v1}, Ljava/util/concurrent/ExecutorService;->execute(Ljava/lang/Runnable;)V

    .line 30
    .line 31
    .line 32
    return-void
.end method

.method public final close()V
    .locals 3

    .line 1
    iget-object v0, p0, Lhhf;->c:Ljava/util/concurrent/ExecutorService;

    .line 2
    .line 3
    new-instance v1, Lhex;

    .line 4
    .line 5
    const/4 v2, 0x6

    .line 6
    invoke-direct {v1, p0, v2}, Lhex;-><init>(Ljava/lang/Object;I)V

    .line 7
    .line 8
    .line 9
    invoke-interface {v0, v1}, Ljava/util/concurrent/ExecutorService;->execute(Ljava/lang/Runnable;)V

    .line 10
    .line 11
    .line 12
    iget-object p0, p0, Lhij;->m:Ljava/util/concurrent/atomic/AtomicReference;

    .line 13
    .line 14
    invoke-virtual {p0}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 15
    .line 16
    .line 17
    move-result-object v0

    .line 18
    check-cast v0, Lmqh;

    .line 19
    .line 20
    if-eqz v0, :cond_0

    .line 21
    .line 22
    invoke-virtual {v0}, Lmqh;->b()V

    .line 23
    .line 24
    .line 25
    const/4 v0, 0x0

    .line 26
    invoke-virtual {p0, v0}, Ljava/util/concurrent/atomic/AtomicReference;->set(Ljava/lang/Object;)V

    .line 27
    .line 28
    .line 29
    :cond_0
    return-void
.end method

.method public final d(Lmqh;)Z
    .locals 1

    .line 1
    invoke-virtual {p0}, Lhij;->g()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    const/4 p0, 0x0

    .line 8
    goto :goto_0

    .line 9
    :cond_0
    iget-object v0, p0, Lhij;->m:Ljava/util/concurrent/atomic/AtomicReference;

    .line 10
    .line 11
    invoke-virtual {v0, p1}, Ljava/util/concurrent/atomic/AtomicReference;->set(Ljava/lang/Object;)V

    .line 12
    .line 13
    .line 14
    invoke-super {p0}, Lhij;->e()V

    .line 15
    .line 16
    .line 17
    const/4 p0, 0x1

    .line 18
    :goto_0
    return p0
.end method
