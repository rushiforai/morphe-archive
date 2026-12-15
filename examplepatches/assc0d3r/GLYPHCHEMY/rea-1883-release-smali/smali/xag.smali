.class public final Lxag;
.super Lwzp;
.source "PG"


# virtual methods
.method public final a()Lxai;
    .locals 7

    .line 1
    iget-object v0, p0, Lxag;->a:Ljava/util/Map;

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    sget-object p0, Lwxg;->a:Lwxg;

    .line 6
    .line 7
    return-object p0

    .line 8
    :cond_0
    new-instance v1, Lwwm;

    .line 9
    .line 10
    check-cast v0, Lwwr;

    .line 11
    .line 12
    invoke-direct {v1, v0}, Lwwm;-><init>(Lwwr;)V

    .line 13
    .line 14
    .line 15
    iget-object v0, p0, Lxag;->b:Ljava/util/Comparator;

    .line 16
    .line 17
    if-eqz v0, :cond_1

    .line 18
    .line 19
    invoke-static {v0}, Lxdx;->b(Ljava/util/Comparator;)Lxdx;

    .line 20
    .line 21
    .line 22
    move-result-object v0

    .line 23
    invoke-virtual {v0}, Lxdx;->c()Lxdx;

    .line 24
    .line 25
    .line 26
    move-result-object v0

    .line 27
    invoke-static {v1}, Lwcs;->aC(Ljava/lang/Iterable;)Ljava/util/Collection;

    .line 28
    .line 29
    .line 30
    move-result-object v1

    .line 31
    invoke-interface {v1}, Ljava/util/Collection;->toArray()[Ljava/lang/Object;

    .line 32
    .line 33
    .line 34
    move-result-object v1

    .line 35
    array-length v2, v1

    .line 36
    invoke-static {v1, v2}, Lxku;->y([Ljava/lang/Object;I)V

    .line 37
    .line 38
    .line 39
    invoke-static {v1, v0}, Ljava/util/Arrays;->sort([Ljava/lang/Object;Ljava/util/Comparator;)V

    .line 40
    .line 41
    .line 42
    invoke-static {v1, v2}, Lwyx;->i([Ljava/lang/Object;I)Lwyx;

    .line 43
    .line 44
    .line 45
    move-result-object v1

    .line 46
    :cond_1
    iget-object p0, p0, Lxag;->c:Ljava/util/Comparator;

    .line 47
    .line 48
    invoke-interface {v1}, Ljava/util/Collection;->isEmpty()Z

    .line 49
    .line 50
    .line 51
    move-result v0

    .line 52
    if-eqz v0, :cond_2

    .line 53
    .line 54
    sget-object p0, Lwxg;->a:Lwxg;

    .line 55
    .line 56
    goto :goto_2

    .line 57
    :cond_2
    new-instance v0, Lwza;

    .line 58
    .line 59
    invoke-interface {v1}, Ljava/util/Collection;->size()I

    .line 60
    .line 61
    .line 62
    move-result v2

    .line 63
    invoke-direct {v0, v2}, Lwza;-><init>(I)V

    .line 64
    .line 65
    .line 66
    invoke-interface {v1}, Ljava/util/Collection;->iterator()Ljava/util/Iterator;

    .line 67
    .line 68
    .line 69
    move-result-object v1

    .line 70
    const/4 v2, 0x0

    .line 71
    :goto_0
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    .line 72
    .line 73
    .line 74
    move-result v3

    .line 75
    if-eqz v3, :cond_6

    .line 76
    .line 77
    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 78
    .line 79
    .line 80
    move-result-object v3

    .line 81
    check-cast v3, Ljava/util/Map$Entry;

    .line 82
    .line 83
    invoke-interface {v3}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 84
    .line 85
    .line 86
    move-result-object v4

    .line 87
    invoke-interface {v3}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 88
    .line 89
    .line 90
    move-result-object v3

    .line 91
    check-cast v3, Lxad;

    .line 92
    .line 93
    invoke-virtual {v3}, Lxad;->g()Lxaf;

    .line 94
    .line 95
    .line 96
    move-result-object v3

    .line 97
    if-nez p0, :cond_3

    .line 98
    .line 99
    invoke-static {v3}, Lxaf;->n(Ljava/util/Collection;)Lxaf;

    .line 100
    .line 101
    .line 102
    move-result-object v3

    .line 103
    goto :goto_1

    .line 104
    :cond_3
    invoke-static {p0, v3}, Lswq;->f(Ljava/util/Comparator;Ljava/lang/Iterable;)Z

    .line 105
    .line 106
    .line 107
    move-result v5

    .line 108
    if-eqz v5, :cond_4

    .line 109
    .line 110
    instance-of v5, v3, Lxaq;

    .line 111
    .line 112
    if-eqz v5, :cond_4

    .line 113
    .line 114
    move-object v5, v3

    .line 115
    check-cast v5, Lxaq;

    .line 116
    .line 117
    invoke-virtual {v5}, Lxaq;->l()Z

    .line 118
    .line 119
    .line 120
    move-result v6

    .line 121
    if-nez v6, :cond_4

    .line 122
    .line 123
    move-object v3, v5

    .line 124
    goto :goto_1

    .line 125
    :cond_4
    invoke-static {v3}, Lwcs;->aC(Ljava/lang/Iterable;)Ljava/util/Collection;

    .line 126
    .line 127
    .line 128
    move-result-object v3

    .line 129
    invoke-interface {v3}, Ljava/util/Collection;->toArray()[Ljava/lang/Object;

    .line 130
    .line 131
    .line 132
    move-result-object v3

    .line 133
    array-length v5, v3

    .line 134
    invoke-static {p0, v5, v3}, Lxaq;->w(Ljava/util/Comparator;I[Ljava/lang/Object;)Lxaq;

    .line 135
    .line 136
    .line 137
    move-result-object v3

    .line 138
    :goto_1
    invoke-virtual {v3}, Lxaf;->isEmpty()Z

    .line 139
    .line 140
    .line 141
    move-result v5

    .line 142
    if-nez v5, :cond_5

    .line 143
    .line 144
    invoke-virtual {v0, v4, v3}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 145
    .line 146
    .line 147
    invoke-virtual {v3}, Lxaf;->size()I

    .line 148
    .line 149
    .line 150
    move-result v3

    .line 151
    add-int/2addr v2, v3

    .line 152
    :cond_5
    goto :goto_0

    .line 153
    :cond_6
    new-instance v1, Lxai;

    .line 154
    .line 155
    const/4 v3, 0x1

    .line 156
    invoke-virtual {v0, v3}, Lwza;->f(Z)Lwze;

    .line 157
    .line 158
    .line 159
    move-result-object v0

    .line 160
    invoke-direct {v1, v0, v2, p0}, Lxai;-><init>(Lwze;ILjava/util/Comparator;)V

    .line 161
    .line 162
    .line 163
    move-object p0, v1

    .line 164
    :goto_2
    return-object p0
.end method

.method public final b(Ljava/lang/Object;Ljava/lang/Object;)V
    .locals 0

    .line 1
    invoke-super {p0, p1, p2}, Lwzp;->g(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 2
    .line 3
    .line 4
    return-void
.end method

.method public final d(I)Lwym;
    .locals 1

    .line 1
    iget-object p0, p0, Lxag;->c:Ljava/util/Comparator;

    .line 2
    .line 3
    if-nez p0, :cond_0

    .line 4
    .line 5
    const-string p0, "expectedSize"

    .line 6
    .line 7
    invoke-static {p1, p0}, Lwcs;->aY(ILjava/lang/String;)V

    .line 8
    .line 9
    .line 10
    new-instance p0, Lxad;

    .line 11
    .line 12
    const/4 v0, 0x1

    .line 13
    invoke-direct {p0, p1, v0}, Lxad;-><init>(IZ)V

    .line 14
    .line 15
    .line 16
    goto :goto_0

    .line 17
    :cond_0
    new-instance v0, Lxao;

    .line 18
    .line 19
    invoke-direct {v0, p0, p1}, Lxao;-><init>(Ljava/util/Comparator;I)V

    .line 20
    .line 21
    .line 22
    move-object p0, v0

    .line 23
    :goto_0
    return-object p0
.end method

.method public final i(Ljava/lang/Iterable;)I
    .locals 1

    .line 1
    instance-of p0, p1, Ljava/util/Set;

    .line 2
    .line 3
    const/4 v0, 0x4

    .line 4
    if-eqz p0, :cond_0

    .line 5
    .line 6
    check-cast p1, Ljava/util/Set;

    .line 7
    .line 8
    invoke-interface {p1}, Ljava/util/Set;->size()I

    .line 9
    .line 10
    .line 11
    move-result p0

    .line 12
    invoke-static {v0, p0}, Ljava/lang/Math;->max(II)I

    .line 13
    .line 14
    .line 15
    move-result v0

    .line 16
    :cond_0
    return v0
.end method
