.class public final Lql;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public final a:Ljava/util/Collection;

.field public final b:Z

.field public final c:Laqz;

.field public final d:Z

.field public final e:Lacth;

.field public final f:Lacth;

.field private final g:Lacth;

.field private final h:Lacth;


# direct methods
.method public constructor <init>(Ljava/util/Collection;ZLaqz;Z)V
    .locals 0

    .line 1
    const-string p4, "useCases"

    .line 2
    .line 3
    invoke-static {p1, p4}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 7
    .line 8
    .line 9
    iput-object p1, p0, Lql;->a:Ljava/util/Collection;

    .line 10
    .line 11
    iput-boolean p2, p0, Lql;->b:Z

    .line 12
    .line 13
    iput-object p3, p0, Lql;->c:Laqz;

    .line 14
    .line 15
    const/4 p1, 0x0

    .line 16
    iput-boolean p1, p0, Lql;->d:Z

    .line 17
    .line 18
    new-instance p1, Lqj;

    .line 19
    .line 20
    invoke-direct {p1, p0}, Lqj;-><init>(Lql;)V

    .line 21
    .line 22
    .line 23
    new-instance p2, Lacto;

    .line 24
    .line 25
    invoke-direct {p2, p1}, Lacto;-><init>(Lacxh;)V

    .line 26
    .line 27
    .line 28
    iput-object p2, p0, Lql;->e:Lacth;

    .line 29
    .line 30
    new-instance p1, Lmk;

    .line 31
    .line 32
    const/16 p2, 0xb

    .line 33
    .line 34
    invoke-direct {p1, p0, p2}, Lmk;-><init>(Ljava/lang/Object;I)V

    .line 35
    .line 36
    .line 37
    new-instance p2, Lacto;

    .line 38
    .line 39
    invoke-direct {p2, p1}, Lacto;-><init>(Lacxh;)V

    .line 40
    .line 41
    .line 42
    iput-object p2, p0, Lql;->g:Lacth;

    .line 43
    .line 44
    new-instance p1, Lmk;

    .line 45
    .line 46
    const/16 p2, 0xc

    .line 47
    .line 48
    invoke-direct {p1, p0, p2}, Lmk;-><init>(Ljava/lang/Object;I)V

    .line 49
    .line 50
    .line 51
    new-instance p2, Lacto;

    .line 52
    .line 53
    invoke-direct {p2, p1}, Lacto;-><init>(Lacxh;)V

    .line 54
    .line 55
    .line 56
    iput-object p2, p0, Lql;->h:Lacth;

    .line 57
    .line 58
    new-instance p1, Lmk;

    .line 59
    .line 60
    const/16 p2, 0xd

    .line 61
    .line 62
    invoke-direct {p1, p0, p2}, Lmk;-><init>(Ljava/lang/Object;I)V

    .line 63
    .line 64
    .line 65
    new-instance p2, Lacto;

    .line 66
    .line 67
    invoke-direct {p2, p1}, Lacto;-><init>(Lacxh;)V

    .line 68
    .line 69
    .line 70
    iput-object p2, p0, Lql;->f:Lacth;

    .line 71
    .line 72
    return-void
.end method


# virtual methods
.method public final a()Last;
    .locals 0

    .line 1
    iget-object p0, p0, Lql;->g:Lacth;

    .line 2
    .line 3
    invoke-interface {p0}, Lacth;->a()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    check-cast p0, Last;

    .line 8
    .line 9
    return-object p0
.end method

.method public final b()Lasu;
    .locals 1

    .line 1
    iget-object p0, p0, Lql;->h:Lacth;

    .line 2
    .line 3
    invoke-interface {p0}, Lacth;->a()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    const-string v0, "getValue(...)"

    .line 8
    .line 9
    invoke-static {p0, v0}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 10
    .line 11
    .line 12
    check-cast p0, Lasu;

    .line 13
    .line 14
    return-object p0
.end method

.method public final c()Lasu;
    .locals 1

    .line 1
    invoke-virtual {p0}, Lql;->e()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    invoke-virtual {p0}, Lql;->b()Lasu;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    goto :goto_0

    .line 12
    :cond_0
    const/4 p0, 0x0

    .line 13
    :goto_0
    return-object p0
.end method

.method public final d(Lard;)V
    .locals 5

    .line 1
    const-string v0, "deferrableSurface"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    const-string v0, "CXCP"

    .line 7
    .line 8
    const/4 v1, 0x3

    .line 9
    invoke-static {v0, v1}, Lamq;->f(Ljava/lang/String;I)Z

    .line 10
    .line 11
    .line 12
    move-result v0

    .line 13
    if-eqz v0, :cond_0

    .line 14
    .line 15
    invoke-static {p1}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 16
    .line 17
    .line 18
    :cond_0
    sget-object v0, Ladcx;->a:Ladcf;

    .line 19
    .line 20
    sget-object v0, Ladly;->a:Ladej;

    .line 21
    .line 22
    invoke-virtual {v0}, Ladej;->g()Ladej;

    .line 23
    .line 24
    .line 25
    move-result-object v0

    .line 26
    invoke-static {v0}, Ladcl;->g(Lacwc;)Ladci;

    .line 27
    .line 28
    .line 29
    move-result-object v0

    .line 30
    new-instance v2, Lqk;

    .line 31
    .line 32
    const/4 v3, 0x0

    .line 33
    const/4 v4, 0x0

    .line 34
    invoke-direct {v2, p0, p1, v3, v4}, Lqk;-><init>(Lql;Lard;Lacvx;I)V

    .line 35
    .line 36
    .line 37
    invoke-static {v0, v3, v4, v2, v1}, Lacyz;->n(Ladci;Lacwc;ILacxw;I)Ladds;

    .line 38
    .line 39
    .line 40
    return-void
.end method

.method public final e()Z
    .locals 0

    .line 1
    invoke-virtual {p0}, Lql;->a()Last;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    invoke-virtual {p0}, Last;->r()Z

    .line 6
    .line 7
    .line 8
    move-result p0

    .line 9
    return p0
.end method
