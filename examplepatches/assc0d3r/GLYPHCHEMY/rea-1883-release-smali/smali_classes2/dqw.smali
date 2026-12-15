.class public final Ldqw;
.super Ldot;
.source "PG"


# virtual methods
.method public final a(Landroid/os/Bundle;Ljava/util/List;)Ldou;
    .locals 5

    .line 1
    const-string p0, "bundle"

    .line 2
    .line 3
    invoke-static {p1, p0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    const-string p0, "spans"

    .line 7
    .line 8
    invoke-virtual {p1, p0}, Landroid/os/Bundle;->getIntArray(Ljava/lang/String;)[I

    .line 9
    .line 10
    .line 11
    move-result-object p0

    .line 12
    invoke-static {p0}, Lacyo;->c(Ljava/lang/Object;)V

    .line 13
    .line 14
    .line 15
    invoke-static {p0}, Lacsp;->r([I)Ljava/util/List;

    .line 16
    .line 17
    .line 18
    move-result-object p0

    .line 19
    invoke-static {p2, p0}, Lzws;->bg(Ljava/lang/Iterable;Ljava/lang/Iterable;)Ljava/util/List;

    .line 20
    .line 21
    .line 22
    move-result-object p0

    .line 23
    new-instance p1, Ljava/util/ArrayList;

    .line 24
    .line 25
    const/16 p2, 0xa

    .line 26
    .line 27
    invoke-static {p0, p2}, Lzws;->aw(Ljava/lang/Iterable;I)I

    .line 28
    .line 29
    .line 30
    move-result p2

    .line 31
    invoke-direct {p1, p2}, Ljava/util/ArrayList;-><init>(I)V

    .line 32
    .line 33
    .line 34
    invoke-interface {p0}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 35
    .line 36
    .line 37
    move-result-object p0

    .line 38
    :goto_0
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 39
    .line 40
    .line 41
    move-result p2

    .line 42
    if-eqz p2, :cond_2

    .line 43
    .line 44
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 45
    .line 46
    .line 47
    move-result-object p2

    .line 48
    check-cast p2, Lactk;

    .line 49
    .line 50
    iget-object v0, p2, Lactk;->a:Ljava/lang/Object;

    .line 51
    .line 52
    invoke-static {v0}, Lvj$$ExternalSyntheticApiModelOutline0;->m(Ljava/lang/Object;)Landroid/service/personalcontext/insight/ContextInsight;

    .line 53
    .line 54
    .line 55
    move-result-object v0

    .line 56
    iget-object p2, p2, Lactk;->b:Ljava/lang/Object;

    .line 57
    .line 58
    check-cast p2, Ljava/lang/Number;

    .line 59
    .line 60
    invoke-virtual {p2}, Ljava/lang/Number;->intValue()I

    .line 61
    .line 62
    .line 63
    move-result p2

    .line 64
    new-instance v1, Ldsb;

    .line 65
    .line 66
    invoke-static {v0}, Lacyo;->c(Ljava/lang/Object;)V

    .line 67
    .line 68
    .line 69
    sget-object v2, Ldsa;->e:Lacwt;

    .line 70
    .line 71
    new-instance v3, Lacub;

    .line 72
    .line 73
    check-cast v2, Lacue;

    .line 74
    .line 75
    invoke-direct {v3, v2}, Lacub;-><init>(Lacue;)V

    .line 76
    .line 77
    .line 78
    :goto_1
    invoke-interface {v3}, Ljava/util/Iterator;->hasNext()Z

    .line 79
    .line 80
    .line 81
    move-result v2

    .line 82
    if-eqz v2, :cond_0

    .line 83
    .line 84
    invoke-interface {v3}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 85
    .line 86
    .line 87
    move-result-object v2

    .line 88
    move-object v4, v2

    .line 89
    check-cast v4, Ldsa;

    .line 90
    .line 91
    iget v4, v4, Ldsa;->f:I

    .line 92
    .line 93
    if-eq v4, p2, :cond_1

    .line 94
    .line 95
    goto :goto_1

    .line 96
    :cond_0
    const/4 v2, 0x0

    .line 97
    :cond_1
    check-cast v2, Ldsa;

    .line 98
    .line 99
    invoke-static {v2}, Lacyo;->c(Ljava/lang/Object;)V

    .line 100
    .line 101
    .line 102
    invoke-direct {v1, v0, v2}, Ldsb;-><init>(Landroid/service/personalcontext/insight/ContextInsight;Ldsa;)V

    .line 103
    .line 104
    .line 105
    invoke-interface {p1, v1}, Ljava/util/Collection;->add(Ljava/lang/Object;)Z

    .line 106
    .line 107
    .line 108
    goto :goto_0

    .line 109
    :cond_2
    new-instance p0, Ldqx;

    .line 110
    .line 111
    invoke-direct {p0, p1}, Ldqx;-><init>(Ljava/util/List;)V

    .line 112
    .line 113
    .line 114
    return-object p0
.end method
