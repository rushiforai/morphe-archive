.class public final Lorm;
.super Lybl;
.source "PG"


# static fields
.field public static final a:Lxhg;

.field public static final b:Lorm;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/libraries/inputmethod/future/FluentFuture"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lorm;->a:Lxhg;

    .line 8
    .line 9
    const/4 v0, 0x0

    .line 10
    invoke-static {v0}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 11
    .line 12
    .line 13
    move-result-object v0

    .line 14
    invoke-static {v0}, Lorm;->i(Lycb;)Lorm;

    .line 15
    .line 16
    .line 17
    move-result-object v0

    .line 18
    sput-object v0, Lorm;->b:Lorm;

    .line 19
    .line 20
    return-void
.end method

.method public static K(Ljava/lang/Iterable;)Llut;
    .locals 3

    .line 1
    new-instance v0, Llut;

    .line 2
    .line 3
    new-instance v1, Laccp;

    .line 4
    .line 5
    const/4 v2, 0x0

    .line 6
    invoke-static {p0}, Lwyx;->j(Ljava/lang/Iterable;)Lwyx;

    .line 7
    .line 8
    .line 9
    move-result-object p0

    .line 10
    invoke-direct {v1, v2, p0}, Laccp;-><init>(ZLwyx;)V

    .line 11
    .line 12
    .line 13
    const/4 p0, 0x0

    .line 14
    invoke-direct {v0, v1, p0}, Llut;-><init>(Ljava/lang/Object;[B)V

    .line 15
    .line 16
    .line 17
    return-object v0
.end method

.method public static varargs L([Lycb;)Llut;
    .locals 3

    .line 1
    new-instance v0, Llut;

    .line 2
    .line 3
    new-instance v1, Laccp;

    .line 4
    .line 5
    const/4 v2, 0x0

    .line 6
    invoke-static {p0}, Lwyx;->p([Ljava/lang/Object;)Lwyx;

    .line 7
    .line 8
    .line 9
    move-result-object p0

    .line 10
    invoke-direct {v1, v2, p0}, Laccp;-><init>(ZLwyx;)V

    .line 11
    .line 12
    .line 13
    const/4 p0, 0x0

    .line 14
    invoke-direct {v0, v1, p0}, Llut;-><init>(Ljava/lang/Object;[B)V

    .line 15
    .line 16
    .line 17
    return-object v0
.end method

.method public static varargs M([Lycb;)Llut;
    .locals 2

    .line 1
    new-instance v0, Llut;

    .line 2
    .line 3
    invoke-static {p0}, Lxku;->aL([Lycb;)Laccp;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    const/4 v1, 0x0

    .line 8
    invoke-direct {v0, p0, v1}, Llut;-><init>(Ljava/lang/Object;[B)V

    .line 9
    .line 10
    .line 11
    return-object v0
.end method

.method public static i(Lycb;)Lorm;
    .locals 1

    .line 1
    instance-of v0, p0, Lorm;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    check-cast p0, Lorm;

    .line 6
    .line 7
    goto :goto_0

    .line 8
    :cond_0
    new-instance v0, Lorm;

    .line 9
    .line 10
    invoke-direct {v0, p0}, Lybl;-><init>(Lycb;)V

    .line 11
    .line 12
    .line 13
    move-object p0, v0

    .line 14
    :goto_0
    return-object p0
.end method

.method public static j()Lorm;
    .locals 1

    .line 1
    invoke-static {}, Lxku;->ag()Lycb;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    invoke-static {v0}, Lorm;->i(Lycb;)Lorm;

    .line 6
    .line 7
    .line 8
    move-result-object v0

    .line 9
    return-object v0
.end method

.method public static k(Ljava/lang/Throwable;)Lorm;
    .locals 0

    .line 1
    invoke-static {p0}, Lxku;->ah(Ljava/lang/Throwable;)Lycb;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    invoke-static {p0}, Lorm;->i(Lycb;)Lorm;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    return-object p0
.end method

.method public static l(Ljava/lang/Object;)Lorm;
    .locals 1

    .line 1
    if-nez p0, :cond_0

    .line 2
    .line 3
    sget-object p0, Lorm;->b:Lorm;

    .line 4
    .line 5
    goto :goto_0

    .line 6
    :cond_0
    new-instance v0, Lybx;

    .line 7
    .line 8
    invoke-direct {v0, p0}, Lybx;-><init>(Ljava/lang/Object;)V

    .line 9
    .line 10
    .line 11
    invoke-static {v0}, Lorm;->i(Lycb;)Lorm;

    .line 12
    .line 13
    .line 14
    move-result-object p0

    .line 15
    :goto_0
    return-object p0
.end method

.method public static n(Ljava/util/concurrent/Callable;Ljava/util/concurrent/Executor;)Lorm;
    .locals 1

    .line 1
    instance-of v0, p1, Lyce;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    check-cast p1, Lyce;

    .line 6
    .line 7
    invoke-interface {p1, p0}, Lyce;->hW(Ljava/util/concurrent/Callable;)Lycb;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    invoke-static {p0}, Lorm;->i(Lycb;)Lorm;

    .line 12
    .line 13
    .line 14
    move-result-object p0

    .line 15
    goto :goto_0

    .line 16
    :cond_0
    new-instance v0, Lycw;

    .line 17
    .line 18
    invoke-direct {v0, p0}, Lycw;-><init>(Ljava/util/concurrent/Callable;)V

    .line 19
    .line 20
    .line 21
    invoke-interface {p1, v0}, Ljava/util/concurrent/Executor;->execute(Ljava/lang/Runnable;)V

    .line 22
    .line 23
    .line 24
    invoke-static {v0}, Lorm;->i(Lycb;)Lorm;

    .line 25
    .line 26
    .line 27
    move-result-object p0

    .line 28
    :goto_0
    return-object p0
.end method

.method public static o(Lyag;Ljava/util/concurrent/Executor;)Lorm;
    .locals 1

    .line 1
    new-instance v0, Lycw;

    .line 2
    .line 3
    invoke-direct {v0, p0}, Lycw;-><init>(Lyag;)V

    .line 4
    .line 5
    .line 6
    invoke-interface {p1, v0}, Ljava/util/concurrent/Executor;->execute(Ljava/lang/Runnable;)V

    .line 7
    .line 8
    .line 9
    invoke-static {v0}, Lorm;->i(Lycb;)Lorm;

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    return-object p0
.end method

.method public static p(Ljava/util/Map;)Lorm;
    .locals 3

    .line 1
    invoke-static {p0}, Lwze;->i(Ljava/util/Map;)Lwze;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    invoke-virtual {p0}, Lwze;->d()Lwyn;

    .line 6
    .line 7
    .line 8
    move-result-object v0

    .line 9
    invoke-static {v0}, Lorm;->K(Ljava/lang/Iterable;)Llut;

    .line 10
    .line 11
    .line 12
    move-result-object v0

    .line 13
    new-instance v1, Liuo;

    .line 14
    .line 15
    const/16 v2, 0xe

    .line 16
    .line 17
    invoke-direct {v1, p0, v2}, Liuo;-><init>(Ljava/lang/Object;I)V

    .line 18
    .line 19
    .line 20
    sget-object p0, Lyav;->a:Lyav;

    .line 21
    .line 22
    invoke-virtual {v0, v1, p0}, Llut;->l(Ljava/util/concurrent/Callable;Ljava/util/concurrent/Executor;)Lorm;

    .line 23
    .line 24
    .line 25
    move-result-object p0

    .line 26
    return-object p0
.end method


# virtual methods
.method public final A()Ljava/lang/Object;
    .locals 1

    .line 1
    iget-object p0, p0, Lybl;->c:Lycb;

    .line 2
    .line 3
    const/4 v0, 0x0

    .line 4
    invoke-static {p0, v0}, Lory;->b(Ljava/util/concurrent/Future;Ljava/lang/Object;)Ljava/lang/Object;

    .line 5
    .line 6
    .line 7
    move-result-object p0

    .line 8
    return-object p0
.end method

.method public final B()Z
    .locals 1

    .line 1
    iget-object p0, p0, Lybl;->c:Lycb;

    .line 2
    .line 3
    invoke-static {p0}, Lory;->a(Ljava/util/concurrent/Future;)Lorw;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    sget-object v0, Lorw;->b:Lorw;

    .line 8
    .line 9
    if-eq p0, v0, :cond_0

    .line 10
    .line 11
    sget-object v0, Lorw;->c:Lorw;

    .line 12
    .line 13
    if-eq p0, v0, :cond_0

    .line 14
    .line 15
    const/4 p0, 0x0

    .line 16
    goto :goto_0

    .line 17
    :cond_0
    const/4 p0, 0x1

    .line 18
    :goto_0
    return p0
.end method

.method public final C()Z
    .locals 0

    .line 1
    iget-object p0, p0, Lybl;->c:Lycb;

    .line 2
    .line 3
    invoke-static {p0}, Lory;->d(Ljava/util/concurrent/Future;)Z

    .line 4
    .line 5
    .line 6
    move-result p0

    .line 7
    return p0
.end method

.method public final D()Z
    .locals 0

    .line 1
    iget-object p0, p0, Lybl;->c:Lycb;

    .line 2
    .line 3
    invoke-static {p0}, Lory;->e(Ljava/util/concurrent/Future;)Z

    .line 4
    .line 5
    .line 6
    move-result p0

    .line 7
    return p0
.end method

.method public final E(Lorh;)V
    .locals 0

    .line 1
    iget-object p0, p0, Lybl;->c:Lycb;

    .line 2
    .line 3
    invoke-interface {p1, p0}, Lorh;->c(Lycb;)V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final F(Lybn;Ljava/util/concurrent/Executor;)V
    .locals 1

    .line 1
    iget-object p0, p0, Lybl;->c:Lycb;

    .line 2
    .line 3
    new-instance v0, Lybp;

    .line 4
    .line 5
    invoke-direct {v0, p0, p1}, Lybp;-><init>(Lycb;Lybn;)V

    .line 6
    .line 7
    .line 8
    invoke-interface {p0, v0, p2}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 9
    .line 10
    .line 11
    return-void
.end method

.method public final G(Ljava/util/function/Consumer;Ljava/util/function/Consumer;Ljava/util/concurrent/Executor;)V
    .locals 1

    .line 1
    new-instance v0, Lorj;

    .line 2
    .line 3
    invoke-direct {v0, p0, p1, p2}, Lorj;-><init>(Lorm;Ljava/util/function/Consumer;Ljava/util/function/Consumer;)V

    .line 4
    .line 5
    .line 6
    invoke-virtual {p0, v0, p3}, Lorm;->F(Lybn;Ljava/util/concurrent/Executor;)V

    .line 7
    .line 8
    .line 9
    return-void
.end method

.method public final varargs H(Ljava/util/logging/Level;Ljava/lang/String;[Ljava/lang/Object;)V
    .locals 6

    .line 1
    sget-object v0, Lorm;->a:Lxhg;

    .line 2
    .line 3
    invoke-virtual {v0, p1}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    invoke-interface {v0}, Lxhd;->X()Z

    .line 8
    .line 9
    .line 10
    move-result v0

    .line 11
    if-eqz v0, :cond_0

    .line 12
    .line 13
    new-instance v0, Lorl;

    .line 14
    .line 15
    const/4 v5, 0x0

    .line 16
    move-object v1, p0

    .line 17
    move-object v2, p1

    .line 18
    move-object v3, p2

    .line 19
    move-object v4, p3

    .line 20
    invoke-direct/range {v0 .. v5}, Lorl;-><init>(Lorm;Ljava/util/logging/Level;Ljava/lang/String;[Ljava/lang/Object;I)V

    .line 21
    .line 22
    .line 23
    sget-object p0, Lyav;->a:Lyav;

    .line 24
    .line 25
    invoke-virtual {v1, v0, p0}, Lorm;->F(Lybn;Ljava/util/concurrent/Executor;)V

    .line 26
    .line 27
    .line 28
    :cond_0
    return-void
.end method

.method public final I(Ljava/util/logging/Level;Ljava/lang/String;)V
    .locals 2

    .line 1
    sget-object v0, Lorm;->a:Lxhg;

    .line 2
    .line 3
    invoke-virtual {v0, p1}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    invoke-interface {v0}, Lxhd;->X()Z

    .line 8
    .line 9
    .line 10
    move-result v0

    .line 11
    if-eqz v0, :cond_0

    .line 12
    .line 13
    new-instance v0, Lork;

    .line 14
    .line 15
    const/4 v1, 0x0

    .line 16
    invoke-direct {v0, p0, p1, p2, v1}, Lork;-><init>(Lorm;Ljava/util/logging/Level;Ljava/lang/String;I)V

    .line 17
    .line 18
    .line 19
    sget-object p1, Lyav;->a:Lyav;

    .line 20
    .line 21
    invoke-virtual {p0, v0, p1}, Lorm;->F(Lybn;Ljava/util/concurrent/Executor;)V

    .line 22
    .line 23
    .line 24
    :cond_0
    return-void
.end method

.method public final varargs J(Ljava/util/logging/Level;Ljava/lang/String;[Ljava/lang/Object;)V
    .locals 6

    .line 1
    sget-object v0, Lorm;->a:Lxhg;

    .line 2
    .line 3
    invoke-virtual {v0, p1}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    invoke-interface {v0}, Lxhd;->X()Z

    .line 8
    .line 9
    .line 10
    move-result v0

    .line 11
    if-eqz v0, :cond_0

    .line 12
    .line 13
    new-instance v0, Lmps;

    .line 14
    .line 15
    const/4 v5, 0x2

    .line 16
    move-object v1, p0

    .line 17
    move-object v2, p1

    .line 18
    move-object v3, p2

    .line 19
    move-object v4, p3

    .line 20
    invoke-direct/range {v0 .. v5}, Lmps;-><init>(Lorm;Ljava/util/logging/Level;Ljava/lang/String;[Ljava/lang/Object;I)V

    .line 21
    .line 22
    .line 23
    sget-object p0, Lyav;->a:Lyav;

    .line 24
    .line 25
    invoke-virtual {v1, v0, p0}, Lorm;->F(Lybn;Ljava/util/concurrent/Executor;)V

    .line 26
    .line 27
    .line 28
    :cond_0
    return-void
.end method

.method public final a(Ljava/lang/Class;Ljava/lang/Object;)Lorm;
    .locals 2

    .line 1
    new-instance v0, Locl;

    .line 2
    .line 3
    const/4 v1, 0x5

    .line 4
    invoke-direct {v0, p2, v1}, Locl;-><init>(Ljava/lang/Object;I)V

    .line 5
    .line 6
    .line 7
    sget-object p2, Lyav;->a:Lyav;

    .line 8
    .line 9
    invoke-virtual {p0, p1, v0, p2}, Lorm;->c(Ljava/lang/Class;Lwqz;Ljava/util/concurrent/Executor;)Lorm;

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    return-object p0
.end method

.method public final c(Ljava/lang/Class;Lwqz;Ljava/util/concurrent/Executor;)Lorm;
    .locals 2

    .line 1
    new-instance v0, Lorm;

    .line 2
    .line 3
    sget v1, Lxzi;->d:I

    .line 4
    .line 5
    iget-object p0, p0, Lybl;->c:Lycb;

    .line 6
    .line 7
    new-instance v1, Lxzh;

    .line 8
    .line 9
    invoke-direct {v1, p0, p1, p2}, Lxzh;-><init>(Lycb;Ljava/lang/Class;Lwqz;)V

    .line 10
    .line 11
    .line 12
    invoke-static {p3, v1}, Lxku;->ab(Ljava/util/concurrent/Executor;Lxzq;)Ljava/util/concurrent/Executor;

    .line 13
    .line 14
    .line 15
    move-result-object p1

    .line 16
    invoke-interface {p0, v1, p1}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 17
    .line 18
    .line 19
    invoke-direct {v0, v1}, Lybl;-><init>(Lycb;)V

    .line 20
    .line 21
    .line 22
    return-object v0
.end method

.method public final d(Ljava/lang/Class;Lyah;Ljava/util/concurrent/Executor;)Lorm;
    .locals 2

    .line 1
    new-instance v0, Lorm;

    .line 2
    .line 3
    sget v1, Lxzi;->d:I

    .line 4
    .line 5
    iget-object p0, p0, Lybl;->c:Lycb;

    .line 6
    .line 7
    new-instance v1, Lxzg;

    .line 8
    .line 9
    invoke-direct {v1, p0, p1, p2}, Lxzg;-><init>(Lycb;Ljava/lang/Class;Lyah;)V

    .line 10
    .line 11
    .line 12
    invoke-static {p3, v1}, Lxku;->ab(Ljava/util/concurrent/Executor;Lxzq;)Ljava/util/concurrent/Executor;

    .line 13
    .line 14
    .line 15
    move-result-object p1

    .line 16
    invoke-interface {p0, v1, p1}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 17
    .line 18
    .line 19
    invoke-direct {v0, v1}, Lybl;-><init>(Lycb;)V

    .line 20
    .line 21
    .line 22
    return-object v0
.end method

.method public final e(Ljava/util/function/Consumer;Ljava/util/concurrent/Executor;)Lorm;
    .locals 1

    .line 1
    new-instance v0, Lori;

    .line 2
    .line 3
    invoke-direct {v0, p1}, Lori;-><init>(Ljava/util/function/Consumer;)V

    .line 4
    .line 5
    .line 6
    invoke-virtual {p0, v0, p2}, Lorm;->s(Lwqz;Ljava/util/concurrent/Executor;)Lorm;

    .line 7
    .line 8
    .line 9
    move-result-object p0

    .line 10
    return-object p0
.end method

.method public final g(Lwrm;Ljava/util/concurrent/Executor;)Lorm;
    .locals 2

    .line 1
    new-instance v0, Lgeg;

    .line 2
    .line 3
    const/16 v1, 0x11

    .line 4
    .line 5
    invoke-direct {v0, p1, v1}, Lgeg;-><init>(Ljava/lang/Object;I)V

    .line 6
    .line 7
    .line 8
    invoke-virtual {p0, v0, p2}, Lorm;->s(Lwqz;Ljava/util/concurrent/Executor;)Lorm;

    .line 9
    .line 10
    .line 11
    move-result-object p0

    .line 12
    return-object p0
.end method

.method public final h()Lorm;
    .locals 2

    .line 1
    new-instance v0, Loej;

    .line 2
    .line 3
    const/4 v1, 0x3

    .line 4
    invoke-direct {v0, v1}, Loej;-><init>(I)V

    .line 5
    .line 6
    .line 7
    sget-object v1, Lyav;->a:Lyav;

    .line 8
    .line 9
    invoke-virtual {p0, v0, v1}, Lorm;->g(Lwrm;Ljava/util/concurrent/Executor;)Lorm;

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    return-object p0
.end method

.method public final m()Lorm;
    .locals 1

    .line 1
    iget-object p0, p0, Lybl;->c:Lycb;

    .line 2
    .line 3
    new-instance v0, Lorm;

    .line 4
    .line 5
    invoke-static {p0}, Lxku;->aj(Lycb;)Lycb;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    invoke-direct {v0, p0}, Lybl;-><init>(Lycb;)V

    .line 10
    .line 11
    .line 12
    return-object v0
.end method

.method public final q(Lorf;Ljava/util/concurrent/Executor;)Lorm;
    .locals 3

    .line 1
    new-instance v0, Lorm;

    .line 2
    .line 3
    new-instance v1, Lfxv;

    .line 4
    .line 5
    const/16 v2, 0x13

    .line 6
    .line 7
    invoke-direct {v1, p1, v2}, Lfxv;-><init>(Ljava/lang/Object;I)V

    .line 8
    .line 9
    .line 10
    sget p1, Lyab;->c:I

    .line 11
    .line 12
    iget-object p0, p0, Lybl;->c:Lycb;

    .line 13
    .line 14
    new-instance p1, Lxzz;

    .line 15
    .line 16
    invoke-direct {p1, p0, v1}, Lxzz;-><init>(Lycb;Lyah;)V

    .line 17
    .line 18
    .line 19
    invoke-static {p2, p1}, Lxku;->ab(Ljava/util/concurrent/Executor;Lxzq;)Ljava/util/concurrent/Executor;

    .line 20
    .line 21
    .line 22
    move-result-object p2

    .line 23
    invoke-interface {p0, p1, p2}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 24
    .line 25
    .line 26
    invoke-direct {v0, p1}, Lybl;-><init>(Lycb;)V

    .line 27
    .line 28
    .line 29
    return-object v0
.end method

.method public final r()Lorm;
    .locals 2

    .line 1
    new-instance v0, Lluw;

    .line 2
    .line 3
    const/16 v1, 0x14

    .line 4
    .line 5
    invoke-direct {v0, v1}, Lluw;-><init>(I)V

    .line 6
    .line 7
    .line 8
    sget-object v1, Lyav;->a:Lyav;

    .line 9
    .line 10
    invoke-virtual {p0, v0, v1}, Lorm;->s(Lwqz;Ljava/util/concurrent/Executor;)Lorm;

    .line 11
    .line 12
    .line 13
    move-result-object p0

    .line 14
    return-object p0
.end method

.method public final s(Lwqz;Ljava/util/concurrent/Executor;)Lorm;
    .locals 2

    .line 1
    new-instance v0, Lorm;

    .line 2
    .line 3
    sget v1, Lyab;->c:I

    .line 4
    .line 5
    iget-object p0, p0, Lybl;->c:Lycb;

    .line 6
    .line 7
    new-instance v1, Lyaa;

    .line 8
    .line 9
    invoke-direct {v1, p0, p1}, Lyaa;-><init>(Lycb;Lwqz;)V

    .line 10
    .line 11
    .line 12
    invoke-static {p2, v1}, Lxku;->ab(Ljava/util/concurrent/Executor;Lxzq;)Ljava/util/concurrent/Executor;

    .line 13
    .line 14
    .line 15
    move-result-object p1

    .line 16
    invoke-interface {p0, v1, p1}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 17
    .line 18
    .line 19
    invoke-direct {v0, v1}, Lybl;-><init>(Lycb;)V

    .line 20
    .line 21
    .line 22
    return-object v0
.end method

.method public final t(Lyah;Ljava/util/concurrent/Executor;)Lorm;
    .locals 2

    .line 1
    new-instance v0, Lorm;

    .line 2
    .line 3
    sget v1, Lyab;->c:I

    .line 4
    .line 5
    iget-object p0, p0, Lybl;->c:Lycb;

    .line 6
    .line 7
    new-instance v1, Lxzz;

    .line 8
    .line 9
    invoke-direct {v1, p0, p1}, Lxzz;-><init>(Lycb;Lyah;)V

    .line 10
    .line 11
    .line 12
    invoke-static {p2, v1}, Lxku;->ab(Ljava/util/concurrent/Executor;Lxzq;)Ljava/util/concurrent/Executor;

    .line 13
    .line 14
    .line 15
    move-result-object p1

    .line 16
    invoke-interface {p0, v1, p1}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 17
    .line 18
    .line 19
    invoke-direct {v0, v1}, Lybl;-><init>(Lycb;)V

    .line 20
    .line 21
    .line 22
    return-object v0
.end method

.method public final u(Lj$/time/Duration;Ljava/util/concurrent/ScheduledExecutorService;)Lorm;
    .locals 3

    .line 1
    invoke-virtual {p1}, Lj$/time/Duration;->isZero()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-nez v0, :cond_0

    .line 6
    .line 7
    invoke-virtual {p1}, Lj$/time/Duration;->isNegative()Z

    .line 8
    .line 9
    .line 10
    move-result v0

    .line 11
    if-nez v0, :cond_0

    .line 12
    .line 13
    iget-object p0, p0, Lybl;->c:Lycb;

    .line 14
    .line 15
    new-instance v0, Lorm;

    .line 16
    .line 17
    invoke-static {p1}, Lxku;->ad(Lj$/time/Duration;)J

    .line 18
    .line 19
    .line 20
    move-result-wide v1

    .line 21
    sget-object p1, Ljava/util/concurrent/TimeUnit;->NANOSECONDS:Ljava/util/concurrent/TimeUnit;

    .line 22
    .line 23
    invoke-static {p0, v1, v2, p1, p2}, Lxku;->ar(Lycb;JLjava/util/concurrent/TimeUnit;Ljava/util/concurrent/ScheduledExecutorService;)Lycb;

    .line 24
    .line 25
    .line 26
    move-result-object p0

    .line 27
    invoke-direct {v0, p0}, Lybl;-><init>(Lycb;)V

    .line 28
    .line 29
    .line 30
    move-object p0, v0

    .line 31
    :cond_0
    return-object p0
.end method

.method public final v(Lomh;Ljava/util/concurrent/TimeUnit;Ljava/util/concurrent/ScheduledExecutorService;)Lorm;
    .locals 2

    .line 1
    invoke-interface {p1}, Lomh;->g()Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    move-result-object p1

    .line 5
    check-cast p1, Ljava/lang/Long;

    .line 6
    .line 7
    invoke-virtual {p1}, Ljava/lang/Long;->longValue()J

    .line 8
    .line 9
    .line 10
    move-result-wide v0

    .line 11
    invoke-static {p2}, Lj$/util/concurrent/DesugarTimeUnit;->toChronoUnit(Ljava/util/concurrent/TimeUnit;)Lj$/time/temporal/ChronoUnit;

    .line 12
    .line 13
    .line 14
    move-result-object p1

    .line 15
    invoke-static {v0, v1, p1}, Lj$/time/Duration;->of(JLj$/time/temporal/TemporalUnit;)Lj$/time/Duration;

    .line 16
    .line 17
    .line 18
    move-result-object p1

    .line 19
    invoke-virtual {p0, p1, p3}, Lorm;->u(Lj$/time/Duration;Ljava/util/concurrent/ScheduledExecutorService;)Lorm;

    .line 20
    .line 21
    .line 22
    move-result-object p0

    .line 23
    return-object p0
.end method

.method public final w()Lorw;
    .locals 0

    .line 1
    iget-object p0, p0, Lybl;->c:Lycb;

    .line 2
    .line 3
    invoke-static {p0}, Lory;->a(Ljava/util/concurrent/Future;)Lorw;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    return-object p0
.end method

.method public final x()Lwrk;
    .locals 1

    .line 1
    iget-object p0, p0, Lybl;->c:Lycb;

    .line 2
    .line 3
    const/4 v0, 0x0

    .line 4
    invoke-static {p0, v0}, Lory;->b(Ljava/util/concurrent/Future;Ljava/lang/Object;)Ljava/lang/Object;

    .line 5
    .line 6
    .line 7
    move-result-object p0

    .line 8
    invoke-static {p0}, Lwrk;->h(Ljava/lang/Object;)Lwrk;

    .line 9
    .line 10
    .line 11
    move-result-object p0

    .line 12
    return-object p0
.end method

.method public final y()Ljava/lang/Object;
    .locals 0

    .line 1
    iget-object p0, p0, Lybl;->c:Lycb;

    .line 2
    .line 3
    invoke-static {p0}, Lxku;->as(Ljava/util/concurrent/Future;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    return-object p0
.end method

.method public final z(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 0

    .line 1
    iget-object p0, p0, Lybl;->c:Lycb;

    .line 2
    .line 3
    invoke-static {p0, p1}, Lory;->b(Ljava/util/concurrent/Future;Ljava/lang/Object;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    return-object p0
.end method
