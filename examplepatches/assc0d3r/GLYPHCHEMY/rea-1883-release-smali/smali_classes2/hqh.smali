.class public Lhqh;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lqhw;


# instance fields
.field final a:Lqhw;

.field public b:Lqib;

.field public c:Lqib;


# direct methods
.method public constructor <init>(Lqhw;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lhqh;->a:Lqhw;

    .line 5
    .line 6
    return-void
.end method

.method static s(Lqib;Lhxi;)V
    .locals 0

    .line 1
    if-eqz p0, :cond_1

    .line 2
    .line 3
    if-eqz p1, :cond_0

    .line 4
    .line 5
    invoke-interface {p0, p1}, Lqib;->c(Lqif;)V

    .line 6
    .line 7
    .line 8
    :cond_0
    invoke-interface {p0}, Lqib;->b()V

    .line 9
    .line 10
    .line 11
    :cond_1
    return-void
.end method


# virtual methods
.method public synthetic a(Lqhv;)Lqhw;
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    throw p0
.end method

.method public synthetic b(Ljava/util/Collection;)Lqhw;
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    throw p0
.end method

.method public synthetic c(Ljava/lang/Class;)Lqhw;
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    throw p0
.end method

.method public synthetic d(Ljava/util/Collection;)Lqhw;
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    throw p0
.end method

.method public synthetic e(Lqif;)Lqib;
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    throw p0
.end method

.method public synthetic f(Lqid;)Lqih;
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    throw p0
.end method

.method public synthetic g()Lqii;
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    throw p0
.end method

.method public synthetic h(Lqid;)V
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    throw p0
.end method

.method public synthetic i(Lqid;Lqih;)V
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    throw p0
.end method

.method public synthetic j(Lqid;)V
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    throw p0
.end method

.method public final k()V
    .locals 2

    .line 1
    iget-object v0, p0, Lhqh;->b:Lqib;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    invoke-static {v0, v1}, Lhqh;->s(Lqib;Lhxi;)V

    .line 5
    .line 6
    .line 7
    iput-object v1, p0, Lhqh;->b:Lqib;

    .line 8
    .line 9
    iget-object v0, p0, Lhqh;->c:Lqib;

    .line 10
    .line 11
    invoke-static {v0, v1}, Lhqh;->s(Lqib;Lhxi;)V

    .line 12
    .line 13
    .line 14
    iput-object v1, p0, Lhqh;->c:Lqib;

    .line 15
    .line 16
    return-void
.end method

.method public final l(Lhpf;)V
    .locals 2

    .line 1
    sget-object v0, Lhpf;->a:Lhpf;

    .line 2
    .line 3
    invoke-virtual {p1}, Lhpf;->ordinal()I

    .line 4
    .line 5
    .line 6
    move-result p1

    .line 7
    const/4 v0, 0x0

    .line 8
    if-eqz p1, :cond_1

    .line 9
    .line 10
    const/4 v1, 0x1

    .line 11
    if-eq p1, v1, :cond_1

    .line 12
    .line 13
    const/4 v1, 0x2

    .line 14
    if-eq p1, v1, :cond_0

    .line 15
    .line 16
    const/4 v1, 0x3

    .line 17
    if-ne p1, v1, :cond_2

    .line 18
    .line 19
    iget-object p1, p0, Lhqh;->c:Lqib;

    .line 20
    .line 21
    invoke-static {p1, v0}, Lhqh;->s(Lqib;Lhxi;)V

    .line 22
    .line 23
    .line 24
    iput-object v0, p0, Lhqh;->c:Lqib;

    .line 25
    .line 26
    goto :goto_0

    .line 27
    :cond_0
    iget-object p1, p0, Lhqh;->c:Lqib;

    .line 28
    .line 29
    sget-object v1, Lhxi;->c:Lhxi;

    .line 30
    .line 31
    invoke-static {p1, v1}, Lhqh;->s(Lqib;Lhxi;)V

    .line 32
    .line 33
    .line 34
    iput-object v0, p0, Lhqh;->c:Lqib;

    .line 35
    .line 36
    goto :goto_0

    .line 37
    :cond_1
    iget-object p1, p0, Lhqh;->b:Lqib;

    .line 38
    .line 39
    sget-object v1, Lhxi;->a:Lhxi;

    .line 40
    .line 41
    invoke-static {p1, v1}, Lhqh;->s(Lqib;Lhxi;)V

    .line 42
    .line 43
    .line 44
    iput-object v0, p0, Lhqh;->b:Lqib;

    .line 45
    .line 46
    :cond_2
    :goto_0
    return-void
.end method

.method public final m(Lqic;Lhpf;Lrco;)V
    .locals 4

    .line 1
    sget-object v0, Lhpf;->a:Lhpf;

    .line 2
    .line 3
    invoke-virtual {p2}, Lhpf;->ordinal()I

    .line 4
    .line 5
    .line 6
    move-result p2

    .line 7
    const/4 v0, 0x3

    .line 8
    const/4 v1, 0x2

    .line 9
    const/4 v2, 0x1

    .line 10
    if-eqz p2, :cond_2

    .line 11
    .line 12
    if-eq p2, v2, :cond_2

    .line 13
    .line 14
    if-eq p2, v1, :cond_1

    .line 15
    .line 16
    if-ne p2, v0, :cond_0

    .line 17
    .line 18
    sget-object p2, Lxty;->c:Lxty;

    .line 19
    .line 20
    goto :goto_0

    .line 21
    :cond_0
    new-instance p0, Ljava/lang/RuntimeException;

    .line 22
    .line 23
    const/4 p1, 0x0

    .line 24
    invoke-direct {p0, p1, p1}, Ljava/lang/RuntimeException;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 25
    .line 26
    .line 27
    throw p0

    .line 28
    :cond_1
    sget-object p2, Lxty;->d:Lxty;

    .line 29
    .line 30
    goto :goto_0

    .line 31
    :cond_2
    sget-object p2, Lxty;->b:Lxty;

    .line 32
    .line 33
    :goto_0
    new-array v0, v0, [Ljava/lang/Object;

    .line 34
    .line 35
    const/4 v3, 0x0

    .line 36
    aput-object p3, v0, v3

    .line 37
    .line 38
    aput-object p2, v0, v2

    .line 39
    .line 40
    sget-object p2, Lovu;->e:Lovu;

    .line 41
    .line 42
    aput-object p2, v0, v1

    .line 43
    .line 44
    invoke-virtual {p0, p1, v0}, Lhqh;->n(Lqic;[Ljava/lang/Object;)V

    .line 45
    .line 46
    .line 47
    return-void
.end method

.method public final varargs n(Lqic;[Ljava/lang/Object;)V
    .locals 0

    .line 1
    iget-object p0, p0, Lhqh;->a:Lqhw;

    .line 2
    .line 3
    invoke-interface {p0, p1, p2}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final varargs o(Lqic;Lqii;[Ljava/lang/Object;)V
    .locals 0

    .line 1
    iget-object p0, p0, Lhqh;->a:Lqhw;

    .line 2
    .line 3
    invoke-interface {p0, p1, p2, p3}, Lqhw;->o(Lqic;Lqii;[Ljava/lang/Object;)V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public synthetic p(Lqif;J)V
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    throw p0
.end method

.method public final q()V
    .locals 1

    .line 1
    const/4 v0, 0x0

    .line 2
    iput-object v0, p0, Lhqh;->b:Lqib;

    .line 3
    .line 4
    iput-object v0, p0, Lhqh;->c:Lqib;

    .line 5
    .line 6
    return-void
.end method

.method public synthetic r(Z)V
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    throw p0
.end method
