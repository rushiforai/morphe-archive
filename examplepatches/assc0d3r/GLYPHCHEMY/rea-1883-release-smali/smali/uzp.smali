.class public final Luzp;
.super Luzm;
.source "PG"

# interfaces
.implements Luwi;


# instance fields
.field public final a:Lycf;

.field public final b:Labso;

.field public final c:Luwg;

.field public final d:Luzu;

.field private final e:Lust;

.field private final f:Z

.field private final g:Luzl;


# direct methods
.method public constructor <init>(Lvet;Luzl;Lycf;Labso;Luzu;Lust;Lactd;Ljava/util/concurrent/Executor;Lwrk;)V
    .locals 2

    .line 1
    invoke-direct {p0}, Luzm;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Ljava/util/concurrent/atomic/AtomicReference;

    .line 5
    .line 6
    sget-object v1, Luzg;->a:Luzg;

    .line 7
    .line 8
    invoke-direct {v0, v1}, Ljava/util/concurrent/atomic/AtomicReference;-><init>(Ljava/lang/Object;)V

    .line 9
    .line 10
    .line 11
    new-instance v0, Lj$/util/concurrent/ConcurrentHashMap;

    .line 12
    .line 13
    invoke-direct {v0}, Lj$/util/concurrent/ConcurrentHashMap;-><init>()V

    .line 14
    .line 15
    .line 16
    iput-object p2, p0, Luzp;->g:Luzl;

    .line 17
    .line 18
    iput-object p6, p0, Luzp;->e:Lust;

    .line 19
    .line 20
    invoke-virtual {p1, p8, p4, p7}, Lvet;->d(Ljava/util/concurrent/Executor;Labso;Lactd;)Luwg;

    .line 21
    .line 22
    .line 23
    move-result-object p1

    .line 24
    iput-object p1, p0, Luzp;->c:Luwg;

    .line 25
    .line 26
    iput-object p3, p0, Luzp;->a:Lycf;

    .line 27
    .line 28
    iput-object p4, p0, Luzp;->b:Labso;

    .line 29
    .line 30
    iput-object p5, p0, Luzp;->d:Luzu;

    .line 31
    .line 32
    sget-object p1, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 33
    .line 34
    invoke-virtual {p9, p1}, Lwrk;->d(Ljava/lang/Object;)Ljava/lang/Object;

    .line 35
    .line 36
    .line 37
    move-result-object p1

    .line 38
    check-cast p1, Ljava/lang/Boolean;

    .line 39
    .line 40
    invoke-virtual {p1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 41
    .line 42
    .line 43
    move-result p1

    .line 44
    iput-boolean p1, p0, Luzp;->f:Z

    .line 45
    .line 46
    return-void
.end method


# virtual methods
.method public final a()V
    .locals 2

    .line 1
    new-instance v0, Luzn;

    .line 2
    .line 3
    invoke-direct {v0, p0}, Luzn;-><init>(Luzp;)V

    .line 4
    .line 5
    .line 6
    iget-object p0, p0, Luzp;->g:Luzl;

    .line 7
    .line 8
    iput-object v0, p0, Luzl;->d:Luzk;

    .line 9
    .line 10
    iget-object v0, p0, Luzl;->c:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 11
    .line 12
    const/4 v1, 0x1

    .line 13
    invoke-virtual {v0, v1}, Ljava/util/concurrent/atomic/AtomicBoolean;->getAndSet(Z)Z

    .line 14
    .line 15
    .line 16
    move-result v0

    .line 17
    if-nez v0, :cond_0

    .line 18
    .line 19
    new-instance v0, Llxi;

    .line 20
    .line 21
    const/4 v1, 0x7

    .line 22
    invoke-direct {v0, p0, v1}, Llxi;-><init>(Ljava/lang/Object;I)V

    .line 23
    .line 24
    .line 25
    iget-object p0, p0, Luzl;->b:Ljava/util/concurrent/Executor;

    .line 26
    .line 27
    new-instance v1, Lycw;

    .line 28
    .line 29
    invoke-direct {v1, v0}, Lycw;-><init>(Lyag;)V

    .line 30
    .line 31
    .line 32
    invoke-interface {p0, v1}, Ljava/util/concurrent/Executor;->execute(Ljava/lang/Runnable;)V

    .line 33
    .line 34
    .line 35
    :cond_0
    return-void
.end method

.method public final b(Lusg;)V
    .locals 2

    .line 1
    iget-object p1, p1, Lusg;->a:Ljava/lang/String;

    .line 2
    .line 3
    const/4 v0, 0x1

    .line 4
    const/4 v1, 0x0

    .line 5
    invoke-virtual {p0, p1, v0, v1}, Luzp;->c(Ljava/lang/String;ILjava/lang/String;)V

    .line 6
    .line 7
    .line 8
    return-void
.end method

.method public final c(Ljava/lang/String;ILjava/lang/String;)V
    .locals 6

    .line 1
    iget-object v0, p0, Luzp;->e:Lust;

    .line 2
    .line 3
    iget-boolean v0, v0, Lust;->a:Z

    .line 4
    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    sget-object p0, Lybw;->a:Lybw;

    .line 8
    .line 9
    if-nez p0, :cond_1

    .line 10
    .line 11
    new-instance p0, Lybw;

    .line 12
    .line 13
    invoke-direct {p0}, Lybw;-><init>()V

    .line 14
    .line 15
    .line 16
    goto :goto_0

    .line 17
    :cond_0
    new-instance v0, Lvoj;

    .line 18
    .line 19
    const/4 v5, 0x1

    .line 20
    move-object v1, p0

    .line 21
    move-object v3, p1

    .line 22
    move v2, p2

    .line 23
    move-object v4, p3

    .line 24
    invoke-direct/range {v0 .. v5}, Lvoj;-><init>(Luzp;ILjava/lang/String;Ljava/lang/String;I)V

    .line 25
    .line 26
    .line 27
    iget-object p0, v1, Luzp;->a:Lycf;

    .line 28
    .line 29
    new-instance p1, Lycw;

    .line 30
    .line 31
    invoke-direct {p1, v0}, Lycw;-><init>(Lyag;)V

    .line 32
    .line 33
    .line 34
    invoke-interface {p0, p1}, Ljava/util/concurrent/Executor;->execute(Ljava/lang/Runnable;)V

    .line 35
    .line 36
    .line 37
    :cond_1
    :goto_0
    return-void
.end method

.method public final k()V
    .locals 1

    .line 1
    iget-boolean v0, p0, Luzp;->f:Z

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-virtual {p0}, Luzp;->a()V

    .line 6
    .line 7
    .line 8
    :cond_0
    return-void
.end method
