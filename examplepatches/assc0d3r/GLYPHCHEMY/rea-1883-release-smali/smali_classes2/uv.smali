.class public final Luv;
.super Lacws;
.source "PG"

# interfaces
.implements Lacxw;


# instance fields
.field a:Ljava/lang/Object;

.field b:I

.field final synthetic c:Luz;

.field final synthetic d:Lahe;


# direct methods
.method public constructor <init>(Luz;Lacvx;Lahe;)V
    .locals 0

    .line 1
    iput-object p1, p0, Luv;->c:Luz;

    .line 2
    .line 3
    iput-object p3, p0, Luv;->d:Lahe;

    .line 4
    .line 5
    const/4 p1, 0x2

    .line 6
    invoke-direct {p0, p1, p2}, Lacws;-><init>(ILacvx;)V

    .line 7
    .line 8
    .line 9
    return-void
.end method


# virtual methods
.method public final bridge synthetic a(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    .locals 0

    .line 1
    check-cast p1, Ladci;

    .line 2
    .line 3
    check-cast p2, Lacvx;

    .line 4
    .line 5
    invoke-virtual {p0, p1, p2}, Lacwm;->c(Ljava/lang/Object;Lacvx;)Lacvx;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    sget-object p1, Lactx;->a:Lactx;

    .line 10
    .line 11
    check-cast p0, Luv;

    .line 12
    .line 13
    invoke-virtual {p0, p1}, Luv;->b(Ljava/lang/Object;)Ljava/lang/Object;

    .line 14
    .line 15
    .line 16
    move-result-object p0

    .line 17
    return-object p0
.end method

.method public final b(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 3

    .line 1
    sget-object v0, Lacwf;->a:Lacwf;

    .line 2
    .line 3
    iget v1, p0, Luv;->b:I

    .line 4
    .line 5
    if-eqz v1, :cond_0

    .line 6
    .line 7
    iget-object p0, p0, Luv;->a:Ljava/lang/Object;

    .line 8
    .line 9
    :try_start_0
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V
    :try_end_0
    .catch Ljava/util/concurrent/CancellationException; {:try_start_0 .. :try_end_0} :catch_0

    .line 10
    .line 11
    .line 12
    goto :goto_0

    .line 13
    :catch_0
    move-exception p1

    .line 14
    goto :goto_1

    .line 15
    :cond_0
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 16
    .line 17
    .line 18
    iget-object p1, p0, Luv;->c:Luz;

    .line 19
    .line 20
    iget-object v1, p0, Luv;->d:Lahe;

    .line 21
    .line 22
    invoke-virtual {p1}, Luz;->a()Lxg;

    .line 23
    .line 24
    .line 25
    move-result-object p1

    .line 26
    invoke-interface {p1, v1}, Lwu;->l(Lahe;)Ladco;

    .line 27
    .line 28
    .line 29
    move-result-object p1

    .line 30
    :try_start_1
    iput-object p1, p0, Luv;->a:Ljava/lang/Object;

    .line 31
    .line 32
    const/4 v1, 0x1

    .line 33
    iput v1, p0, Luv;->b:I

    .line 34
    .line 35
    move-object v1, p1

    .line 36
    check-cast v1, Ladef;

    .line 37
    .line 38
    invoke-virtual {v1, p0}, Ladef;->C(Lacvx;)Ljava/lang/Object;

    .line 39
    .line 40
    .line 41
    move-result-object p1
    :try_end_1
    .catch Ljava/util/concurrent/CancellationException; {:try_start_1 .. :try_end_1} :catch_1

    .line 42
    if-ne p1, v0, :cond_1

    .line 43
    .line 44
    move-object p1, v0

    .line 45
    :cond_1
    :goto_0
    return-object p1

    .line 46
    :catch_1
    move-exception p0

    .line 47
    move-object v2, p1

    .line 48
    move-object p1, p0

    .line 49
    move-object p0, v2

    .line 50
    :goto_1
    invoke-interface {p0, p1}, Ladco;->t(Ljava/util/concurrent/CancellationException;)V

    .line 51
    .line 52
    .line 53
    throw p1
.end method

.method public final c(Ljava/lang/Object;Lacvx;)Lacvx;
    .locals 1

    .line 1
    iget-object p1, p0, Luv;->d:Lahe;

    .line 2
    .line 3
    new-instance v0, Luv;

    .line 4
    .line 5
    iget-object p0, p0, Luv;->c:Luz;

    .line 6
    .line 7
    invoke-direct {v0, p0, p2, p1}, Luv;-><init>(Luz;Lacvx;Lahe;)V

    .line 8
    .line 9
    .line 10
    return-object v0
.end method
