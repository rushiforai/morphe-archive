.class final Lbtu;
.super Lacws;
.source "PG"

# interfaces
.implements Lacxs;


# instance fields
.field a:Ljava/lang/Object;

.field b:Ljava/lang/Object;

.field c:I

.field final synthetic d:Lbua;

.field final synthetic e:Lacwc;

.field final synthetic f:Lacxw;


# direct methods
.method public constructor <init>(Lbua;Lacwc;Lacxw;Lacvx;)V
    .locals 0

    .line 1
    iput-object p1, p0, Lbtu;->d:Lbua;

    .line 2
    .line 3
    iput-object p2, p0, Lbtu;->e:Lacwc;

    .line 4
    .line 5
    iput-object p3, p0, Lbtu;->f:Lacxw;

    .line 6
    .line 7
    const/4 p1, 0x1

    .line 8
    invoke-direct {p0, p1, p4}, Lacws;-><init>(ILacvx;)V

    .line 9
    .line 10
    .line 11
    return-void
.end method


# virtual methods
.method public final bridge synthetic a(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 0

    .line 1
    check-cast p1, Lacvx;

    .line 2
    .line 3
    invoke-virtual {p0, p1}, Lacwm;->d(Lacvx;)Lacvx;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    sget-object p1, Lactx;->a:Lactx;

    .line 8
    .line 9
    check-cast p0, Lbtu;

    .line 10
    .line 11
    invoke-virtual {p0, p1}, Lbtu;->b(Ljava/lang/Object;)Ljava/lang/Object;

    .line 12
    .line 13
    .line 14
    move-result-object p0

    .line 15
    return-object p0
.end method

.method public final b(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 13

    .line 1
    sget-object v0, Lacwf;->a:Lacwf;

    .line 2
    .line 3
    iget v1, p0, Lbtu;->c:I

    .line 4
    .line 5
    const/4 v2, 0x0

    .line 6
    const/4 v3, 0x3

    .line 7
    const/4 v4, 0x2

    .line 8
    const/4 v5, 0x0

    .line 9
    const/4 v6, 0x1

    .line 10
    if-eqz v1, :cond_3

    .line 11
    .line 12
    if-eq v1, v6, :cond_2

    .line 13
    .line 14
    if-eq v1, v4, :cond_1

    .line 15
    .line 16
    if-eq v1, v3, :cond_0

    .line 17
    .line 18
    iget-object v0, p0, Lbtu;->b:Ljava/lang/Object;

    .line 19
    .line 20
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 21
    .line 22
    .line 23
    goto :goto_3

    .line 24
    :cond_0
    iget-object v1, p0, Lbtu;->a:Ljava/lang/Object;

    .line 25
    .line 26
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 27
    .line 28
    .line 29
    goto :goto_2

    .line 30
    :cond_1
    iget-object v1, p0, Lbtu;->a:Ljava/lang/Object;

    .line 31
    .line 32
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 33
    .line 34
    .line 35
    goto :goto_1

    .line 36
    :cond_2
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 37
    .line 38
    .line 39
    goto :goto_0

    .line 40
    :cond_3
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 41
    .line 42
    .line 43
    iget-object p1, p0, Lbtu;->d:Lbua;

    .line 44
    .line 45
    new-instance v1, Lbtr;

    .line 46
    .line 47
    invoke-direct {v1, p1, v5, v2}, Lbtr;-><init>(Lbua;Lacvx;I)V

    .line 48
    .line 49
    .line 50
    iput v6, p0, Lbtu;->c:I

    .line 51
    .line 52
    invoke-virtual {p1, v6, v1, p0}, Lbua;->f(ZLacxw;Lacvx;)Ljava/lang/Object;

    .line 53
    .line 54
    .line 55
    move-result-object p1

    .line 56
    if-eq p1, v0, :cond_7

    .line 57
    .line 58
    :goto_0
    check-cast p1, Lbsi;

    .line 59
    .line 60
    iput-object p1, p0, Lbtu;->a:Ljava/lang/Object;

    .line 61
    .line 62
    iput v4, p0, Lbtu;->c:I

    .line 63
    .line 64
    move-object v1, p1

    .line 65
    move-object p1, v5

    .line 66
    :goto_1
    iget-object v4, p0, Lbtu;->e:Lacwc;

    .line 67
    .line 68
    iget-object v8, p0, Lbtu;->d:Lbua;

    .line 69
    .line 70
    iget-object v10, p0, Lbtu;->f:Lacxw;

    .line 71
    .line 72
    move-object v9, p1

    .line 73
    check-cast v9, Lair;

    .line 74
    .line 75
    new-instance v7, Lbtt;

    .line 76
    .line 77
    move-object v11, v1

    .line 78
    check-cast v11, Lbsi;

    .line 79
    .line 80
    const/4 v12, 0x0

    .line 81
    invoke-direct/range {v7 .. v12}, Lbtt;-><init>(Lbua;Lair;Lacxw;Lbsi;Lacvx;)V

    .line 82
    .line 83
    .line 84
    iput-object v1, p0, Lbtu;->a:Ljava/lang/Object;

    .line 85
    .line 86
    iput v3, p0, Lbtu;->c:I

    .line 87
    .line 88
    invoke-static {v4, v7, p0}, Lacyz;->j(Lacwc;Lacxw;Lacvx;)Ljava/lang/Object;

    .line 89
    .line 90
    .line 91
    move-result-object p1

    .line 92
    if-eq p1, v0, :cond_7

    .line 93
    .line 94
    :goto_2
    check-cast v1, Lbsi;

    .line 95
    .line 96
    iget-object v3, v1, Lbsi;->a:Ljava/lang/Object;

    .line 97
    .line 98
    if-eqz v3, :cond_4

    .line 99
    .line 100
    invoke-virtual {v3}, Ljava/lang/Object;->hashCode()I

    .line 101
    .line 102
    .line 103
    move-result v2

    .line 104
    :cond_4
    iget v1, v1, Lbsi;->b:I

    .line 105
    .line 106
    if-ne v2, v1, :cond_6

    .line 107
    .line 108
    invoke-static {v3, p1}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 109
    .line 110
    .line 111
    move-result v1

    .line 112
    if-nez v1, :cond_5

    .line 113
    .line 114
    iget-object v1, p0, Lbtu;->d:Lbua;

    .line 115
    .line 116
    iput-object v5, p0, Lbtu;->a:Ljava/lang/Object;

    .line 117
    .line 118
    iput-object p1, p0, Lbtu;->b:Ljava/lang/Object;

    .line 119
    .line 120
    const/4 v2, 0x4

    .line 121
    iput v2, p0, Lbtu;->c:I

    .line 122
    .line 123
    invoke-virtual {v1, p1, v6, p0}, Lbua;->h(Ljava/lang/Object;ZLacvx;)Ljava/lang/Object;

    .line 124
    .line 125
    .line 126
    move-result-object p0

    .line 127
    if-eq p0, v0, :cond_7

    .line 128
    .line 129
    :cond_5
    move-object v0, p1

    .line 130
    goto :goto_3

    .line 131
    :cond_6
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 132
    .line 133
    const-string p1, "Data in DataStore was mutated but DataStore is only compatible with Immutable types."

    .line 134
    .line 135
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 136
    .line 137
    .line 138
    throw p0

    .line 139
    :cond_7
    :goto_3
    return-object v0
.end method

.method public final d(Lacvx;)Lacvx;
    .locals 3

    .line 1
    new-instance v0, Lbtu;

    .line 2
    .line 3
    iget-object v1, p0, Lbtu;->d:Lbua;

    .line 4
    .line 5
    iget-object v2, p0, Lbtu;->e:Lacwc;

    .line 6
    .line 7
    iget-object p0, p0, Lbtu;->f:Lacxw;

    .line 8
    .line 9
    invoke-direct {v0, v1, v2, p0, p1}, Lbtu;-><init>(Lbua;Lacwc;Lacxw;Lacvx;)V

    .line 10
    .line 11
    .line 12
    return-object v0
.end method
