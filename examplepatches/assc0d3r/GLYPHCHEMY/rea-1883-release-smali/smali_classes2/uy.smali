.class public final Luy;
.super Lacws;
.source "PG"

# interfaces
.implements Lacxw;


# instance fields
.field a:Ljava/lang/Object;

.field b:I

.field final synthetic c:Luz;

.field final synthetic d:Z

.field final synthetic e:Ljava/util/Collection;


# direct methods
.method public constructor <init>(Luz;Lacvx;ZLjava/util/Collection;)V
    .locals 0

    .line 1
    iput-object p1, p0, Luy;->c:Luz;

    .line 2
    .line 3
    iput-boolean p3, p0, Luy;->d:Z

    .line 4
    .line 5
    iput-object p4, p0, Luy;->e:Ljava/util/Collection;

    .line 6
    .line 7
    const/4 p1, 0x2

    .line 8
    invoke-direct {p0, p1, p2}, Lacws;-><init>(ILacvx;)V

    .line 9
    .line 10
    .line 11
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
    check-cast p0, Luy;

    .line 12
    .line 13
    invoke-virtual {p0, p1}, Luy;->b(Ljava/lang/Object;)Ljava/lang/Object;

    .line 14
    .line 15
    .line 16
    move-result-object p0

    .line 17
    return-object p0
.end method

.method public final b(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 4

    .line 1
    sget-object v0, Lacwf;->a:Lacwf;

    .line 2
    .line 3
    iget v1, p0, Luy;->b:I

    .line 4
    .line 5
    if-eqz v1, :cond_0

    .line 6
    .line 7
    iget-object p0, p0, Luy;->a:Ljava/lang/Object;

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
    iget-object p1, p0, Luy;->c:Luz;

    .line 19
    .line 20
    iget-boolean v1, p0, Luy;->d:Z

    .line 21
    .line 22
    iget-object v2, p0, Luy;->e:Ljava/util/Collection;

    .line 23
    .line 24
    invoke-virtual {p1}, Luz;->a()Lxg;

    .line 25
    .line 26
    .line 27
    move-result-object p1

    .line 28
    invoke-interface {p1, v1, v2}, Lwu;->h(ZLjava/util/Collection;)Ladco;

    .line 29
    .line 30
    .line 31
    move-result-object p1

    .line 32
    :try_start_1
    iput-object p1, p0, Luy;->a:Ljava/lang/Object;

    .line 33
    .line 34
    const/4 v1, 0x1

    .line 35
    iput v1, p0, Luy;->b:I

    .line 36
    .line 37
    move-object v1, p1

    .line 38
    check-cast v1, Ladef;

    .line 39
    .line 40
    invoke-virtual {v1, p0}, Ladef;->C(Lacvx;)Ljava/lang/Object;

    .line 41
    .line 42
    .line 43
    move-result-object p1
    :try_end_1
    .catch Ljava/util/concurrent/CancellationException; {:try_start_1 .. :try_end_1} :catch_1

    .line 44
    if-ne p1, v0, :cond_1

    .line 45
    .line 46
    move-object p1, v0

    .line 47
    :cond_1
    :goto_0
    return-object p1

    .line 48
    :catch_1
    move-exception p0

    .line 49
    move-object v3, p1

    .line 50
    move-object p1, p0

    .line 51
    move-object p0, v3

    .line 52
    :goto_1
    invoke-interface {p0, p1}, Ladco;->t(Ljava/util/concurrent/CancellationException;)V

    .line 53
    .line 54
    .line 55
    throw p1
.end method

.method public final c(Ljava/lang/Object;Lacvx;)Lacvx;
    .locals 2

    .line 1
    iget-boolean p1, p0, Luy;->d:Z

    .line 2
    .line 3
    iget-object v0, p0, Luy;->e:Ljava/util/Collection;

    .line 4
    .line 5
    new-instance v1, Luy;

    .line 6
    .line 7
    iget-object p0, p0, Luy;->c:Luz;

    .line 8
    .line 9
    invoke-direct {v1, p0, p2, p1, v0}, Luy;-><init>(Luz;Lacvx;ZLjava/util/Collection;)V

    .line 10
    .line 11
    .line 12
    return-object v1
.end method
