.class public final Lyvp;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lyvw;


# virtual methods
.method public final synthetic a()Lywg;
    .locals 0

    .line 1
    sget-object p0, Lywg;->a:Lywg;

    .line 2
    .line 3
    return-object p0
.end method

.method public final synthetic b()V
    .locals 0

    .line 1
    return-void
.end method

.method public final synthetic c()V
    .locals 0

    .line 1
    return-void
.end method

.method public final synthetic d()V
    .locals 0

    .line 1
    return-void
.end method

.method public final e(Ladng;)Lywg;
    .locals 5

    .line 1
    sget-object p0, Lyuz;->a:Labyy;

    .line 2
    .line 3
    iget-object v0, p1, Ladng;->d:Ljava/lang/Object;

    .line 4
    .line 5
    move-object v1, v0

    .line 6
    check-cast v1, Labyz;

    .line 7
    .line 8
    invoke-virtual {v1, p0}, Labyz;->f(Labyy;)Ljava/lang/Object;

    .line 9
    .line 10
    .line 11
    move-result-object v2

    .line 12
    check-cast v2, Lyuz;

    .line 13
    .line 14
    if-nez v2, :cond_1

    .line 15
    .line 16
    iget-object p1, p1, Ladng;->c:Ljava/lang/Object;

    .line 17
    .line 18
    sget-object v0, Labjw;->a:Lusg;

    .line 19
    .line 20
    iget-object v0, v0, Lusg;->a:Ljava/lang/String;

    .line 21
    .line 22
    check-cast p1, Lacce;

    .line 23
    .line 24
    iget-object p1, p1, Lacce;->b:Ljava/lang/String;

    .line 25
    .line 26
    invoke-virtual {p1, v0}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z

    .line 27
    .line 28
    .line 29
    move-result v2

    .line 30
    const/4 v3, 0x0

    .line 31
    if-eqz v2, :cond_0

    .line 32
    .line 33
    invoke-virtual {v0}, Ljava/lang/String;->length()I

    .line 34
    .line 35
    .line 36
    move-result v0

    .line 37
    invoke-virtual {p1, v0}, Ljava/lang/String;->substring(I)Ljava/lang/String;

    .line 38
    .line 39
    .line 40
    move-result-object v0

    .line 41
    sget-object v2, Labjw;->e:Lwze;

    .line 42
    .line 43
    invoke-virtual {v2, v0}, Lwze;->containsKey(Ljava/lang/Object;)Z

    .line 44
    .line 45
    .line 46
    move-result v4

    .line 47
    if-eqz v4, :cond_0

    .line 48
    .line 49
    invoke-virtual {v2, v0}, Lwze;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 50
    .line 51
    .line 52
    move-result-object v0

    .line 53
    check-cast v0, Lyuz;

    .line 54
    .line 55
    move-object v2, v0

    .line 56
    goto :goto_0

    .line 57
    :cond_0
    move-object v2, v3

    .line 58
    :goto_0
    const-string v0, "Could not find RpcId for method %s.Is portable_proto_filter set in your android_rpc_service?"

    .line 59
    .line 60
    invoke-static {v2, v0, p1}, Lwcs;->bC(Ljava/lang/Object;Ljava/lang/String;Ljava/lang/Object;)V

    .line 61
    .line 62
    .line 63
    invoke-virtual {v1, p0, v2}, Labyz;->e(Labyy;Ljava/lang/Object;)Labyz;

    .line 64
    .line 65
    .line 66
    move-result-object v0

    .line 67
    :cond_1
    sget-object p0, Lmpv;->a:Labyy;

    .line 68
    .line 69
    invoke-interface {v2}, Lyuz;->a()Lusg;

    .line 70
    .line 71
    .line 72
    move-result-object p1

    .line 73
    check-cast v0, Labyz;

    .line 74
    .line 75
    invoke-virtual {v0, p0, p1}, Labyz;->e(Labyy;Ljava/lang/Object;)Labyz;

    .line 76
    .line 77
    .line 78
    move-result-object p0

    .line 79
    new-instance p1, Lywg;

    .line 80
    .line 81
    invoke-direct {p1, p0}, Lywg;-><init>(Labyz;)V

    .line 82
    .line 83
    .line 84
    return-object p1
.end method
