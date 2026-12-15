.class public final Luq;
.super Lacws;
.source "PG"

# interfaces
.implements Lacxw;


# instance fields
.field a:Ljava/lang/Object;

.field b:I

.field final synthetic c:Luz;

.field final synthetic d:Ljava/util/List;

.field final synthetic e:Ljava/util/List;

.field final synthetic f:Ljava/util/List;


# direct methods
.method public constructor <init>(Luz;Lacvx;Ljava/util/List;Ljava/util/List;Ljava/util/List;)V
    .locals 0

    .line 1
    iput-object p1, p0, Luq;->c:Luz;

    .line 2
    .line 3
    iput-object p3, p0, Luq;->d:Ljava/util/List;

    .line 4
    .line 5
    iput-object p4, p0, Luq;->e:Ljava/util/List;

    .line 6
    .line 7
    iput-object p5, p0, Luq;->f:Ljava/util/List;

    .line 8
    .line 9
    const/4 p1, 0x2

    .line 10
    invoke-direct {p0, p1, p2}, Lacws;-><init>(ILacvx;)V

    .line 11
    .line 12
    .line 13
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
    check-cast p0, Luq;

    .line 12
    .line 13
    invoke-virtual {p0, p1}, Luq;->b(Ljava/lang/Object;)Ljava/lang/Object;

    .line 14
    .line 15
    .line 16
    move-result-object p0

    .line 17
    return-object p0
.end method

.method public final b(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 5

    .line 1
    sget-object v0, Lacwf;->a:Lacwf;

    .line 2
    .line 3
    iget v1, p0, Luq;->b:I

    .line 4
    .line 5
    if-eqz v1, :cond_0

    .line 6
    .line 7
    iget-object p0, p0, Luq;->a:Ljava/lang/Object;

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
    iget-object p1, p0, Luq;->c:Luz;

    .line 19
    .line 20
    iget-object v1, p0, Luq;->d:Ljava/util/List;

    .line 21
    .line 22
    iget-object v2, p0, Luq;->e:Ljava/util/List;

    .line 23
    .line 24
    iget-object v3, p0, Luq;->f:Ljava/util/List;

    .line 25
    .line 26
    invoke-virtual {p1}, Luz;->a()Lxg;

    .line 27
    .line 28
    .line 29
    move-result-object p1

    .line 30
    invoke-interface {p1, v1, v2, v3}, Lwu;->d(Ljava/util/List;Ljava/util/List;Ljava/util/List;)Ladco;

    .line 31
    .line 32
    .line 33
    move-result-object p1

    .line 34
    :try_start_1
    iput-object p1, p0, Luq;->a:Ljava/lang/Object;

    .line 35
    .line 36
    const/4 v1, 0x1

    .line 37
    iput v1, p0, Luq;->b:I

    .line 38
    .line 39
    move-object v1, p1

    .line 40
    check-cast v1, Ladef;

    .line 41
    .line 42
    invoke-virtual {v1, p0}, Ladef;->C(Lacvx;)Ljava/lang/Object;

    .line 43
    .line 44
    .line 45
    move-result-object p1
    :try_end_1
    .catch Ljava/util/concurrent/CancellationException; {:try_start_1 .. :try_end_1} :catch_1

    .line 46
    if-ne p1, v0, :cond_1

    .line 47
    .line 48
    move-object p1, v0

    .line 49
    :cond_1
    :goto_0
    return-object p1

    .line 50
    :catch_1
    move-exception p0

    .line 51
    move-object v4, p1

    .line 52
    move-object p1, p0

    .line 53
    move-object p0, v4

    .line 54
    :goto_1
    invoke-interface {p0, p1}, Ladco;->t(Ljava/util/concurrent/CancellationException;)V

    .line 55
    .line 56
    .line 57
    throw p1
.end method

.method public final c(Ljava/lang/Object;Lacvx;)Lacvx;
    .locals 6

    .line 1
    iget-object v3, p0, Luq;->d:Ljava/util/List;

    .line 2
    .line 3
    iget-object v4, p0, Luq;->e:Ljava/util/List;

    .line 4
    .line 5
    iget-object v5, p0, Luq;->f:Ljava/util/List;

    .line 6
    .line 7
    new-instance v0, Luq;

    .line 8
    .line 9
    iget-object v1, p0, Luq;->c:Luz;

    .line 10
    .line 11
    move-object v2, p2

    .line 12
    invoke-direct/range {v0 .. v5}, Luq;-><init>(Luz;Lacvx;Ljava/util/List;Ljava/util/List;Ljava/util/List;)V

    .line 13
    .line 14
    .line 15
    return-object v0
.end method
