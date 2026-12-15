.class final Lbts;
.super Lacws;
.source "PG"

# interfaces
.implements Lacxs;


# instance fields
.field private final synthetic $cid:I

.field a:I

.field final synthetic b:Ljava/lang/Object;

.field final synthetic c:Ljava/lang/Object;


# direct methods
.method public constructor <init>(Lacxw;Lbsi;Lacvx;I)V
    .locals 0

    .line 1
    iput p4, p0, Lbts;->$cid:I

    .line 2
    .line 3
    iput-object p1, p0, Lbts;->b:Ljava/lang/Object;

    .line 4
    .line 5
    iput-object p2, p0, Lbts;->c:Ljava/lang/Object;

    .line 6
    .line 7
    const/4 p1, 0x1

    .line 8
    invoke-direct {p0, p1, p3}, Lacws;-><init>(ILacvx;)V

    .line 9
    .line 10
    .line 11
    return-void
.end method

.method public constructor <init>(Lbua;Lacxw;Lacvx;I)V
    .locals 0

    .line 12
    iput p4, p0, Lbts;->$cid:I

    iput-object p1, p0, Lbts;->c:Ljava/lang/Object;

    iput-object p2, p0, Lbts;->b:Ljava/lang/Object;

    const/4 p1, 0x1

    invoke-direct {p0, p1, p3}, Lacws;-><init>(ILacvx;)V

    return-void
.end method

.method public constructor <init>(Lbup;Lbua;Lacvx;I)V
    .locals 0

    .line 13
    iput p4, p0, Lbts;->$cid:I

    iput-object p1, p0, Lbts;->b:Ljava/lang/Object;

    iput-object p2, p0, Lbts;->c:Ljava/lang/Object;

    const/4 p1, 0x1

    invoke-direct {p0, p1, p3}, Lacws;-><init>(ILacvx;)V

    return-void
.end method


# virtual methods
.method public final synthetic a(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 2

    .line 1
    iget v0, p0, Lbts;->$cid:I

    .line 2
    .line 3
    if-eqz v0, :cond_1

    .line 4
    .line 5
    const/4 v1, 0x1

    .line 6
    if-eq v0, v1, :cond_0

    .line 7
    .line 8
    check-cast p1, Lacvx;

    .line 9
    .line 10
    invoke-virtual {p0, p1}, Lacwm;->d(Lacvx;)Lacvx;

    .line 11
    .line 12
    .line 13
    move-result-object p0

    .line 14
    sget-object p1, Lactx;->a:Lactx;

    .line 15
    .line 16
    check-cast p0, Lbts;

    .line 17
    .line 18
    invoke-virtual {p0, p1}, Lbts;->b(Ljava/lang/Object;)Ljava/lang/Object;

    .line 19
    .line 20
    .line 21
    move-result-object p0

    .line 22
    goto :goto_0

    .line 23
    :cond_0
    check-cast p1, Lacvx;

    .line 24
    .line 25
    invoke-virtual {p0, p1}, Lacwm;->d(Lacvx;)Lacvx;

    .line 26
    .line 27
    .line 28
    move-result-object p0

    .line 29
    sget-object p1, Lactx;->a:Lactx;

    .line 30
    .line 31
    check-cast p0, Lbts;

    .line 32
    .line 33
    invoke-virtual {p0, p1}, Lbts;->b(Ljava/lang/Object;)Ljava/lang/Object;

    .line 34
    .line 35
    .line 36
    move-result-object p0

    .line 37
    goto :goto_0

    .line 38
    :cond_1
    check-cast p1, Lacvx;

    .line 39
    .line 40
    invoke-virtual {p0, p1}, Lacwm;->d(Lacvx;)Lacvx;

    .line 41
    .line 42
    .line 43
    move-result-object p0

    .line 44
    sget-object p1, Lactx;->a:Lactx;

    .line 45
    .line 46
    check-cast p0, Lbts;

    .line 47
    .line 48
    invoke-virtual {p0, p1}, Lbts;->b(Ljava/lang/Object;)Ljava/lang/Object;

    .line 49
    .line 50
    .line 51
    move-result-object p0

    .line 52
    :goto_0
    return-object p0
.end method

.method public final b(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 7

    .line 1
    iget v0, p0, Lbts;->$cid:I

    .line 2
    .line 3
    const/4 v1, 0x1

    .line 4
    if-eqz v0, :cond_7

    .line 5
    .line 6
    const/4 v2, 0x2

    .line 7
    const/4 v3, 0x0

    .line 8
    if-eq v0, v1, :cond_3

    .line 9
    .line 10
    sget-object v0, Lacwf;->a:Lacwf;

    .line 11
    .line 12
    iget v4, p0, Lbts;->a:I

    .line 13
    .line 14
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 15
    .line 16
    .line 17
    if-eqz v4, :cond_0

    .line 18
    .line 19
    if-eq v4, v1, :cond_1

    .line 20
    .line 21
    return-object p1

    .line 22
    :cond_0
    iput v1, p0, Lbts;->a:I

    .line 23
    .line 24
    move-object p1, v3

    .line 25
    :cond_1
    check-cast p1, Lair;

    .line 26
    .line 27
    invoke-interface {p0}, Lacvx;->dm()Lacwc;

    .line 28
    .line 29
    .line 30
    move-result-object v1

    .line 31
    sget-object v4, Lcin;->a:Lcin;

    .line 32
    .line 33
    invoke-interface {v1, v4}, Lacwc;->get(Lacwb;)Lacwa;

    .line 34
    .line 35
    .line 36
    move-result-object v1

    .line 37
    check-cast v1, Lbuy;

    .line 38
    .line 39
    if-eqz v1, :cond_2

    .line 40
    .line 41
    iget-object v4, p0, Lbts;->c:Ljava/lang/Object;

    .line 42
    .line 43
    check-cast v4, Lbua;

    .line 44
    .line 45
    invoke-virtual {v1, v4}, Lbuy;->a(Lbua;)V

    .line 46
    .line 47
    .line 48
    :cond_2
    iget-object v4, p0, Lbts;->c:Ljava/lang/Object;

    .line 49
    .line 50
    new-instance v5, Lbuy;

    .line 51
    .line 52
    check-cast v4, Lbua;

    .line 53
    .line 54
    invoke-direct {v5, v1, v4}, Lbuy;-><init>(Lbuy;Lbua;)V

    .line 55
    .line 56
    .line 57
    iget-object v1, p0, Lbts;->b:Ljava/lang/Object;

    .line 58
    .line 59
    new-instance v6, Lbtw;

    .line 60
    .line 61
    invoke-direct {v6, v4, v1, p1, v3}, Lbtw;-><init>(Lbua;Lacxw;Lair;Lacvx;)V

    .line 62
    .line 63
    .line 64
    iput v2, p0, Lbts;->a:I

    .line 65
    .line 66
    invoke-static {v5, v6, p0}, Lacyz;->j(Lacwc;Lacxw;Lacvx;)Ljava/lang/Object;

    .line 67
    .line 68
    .line 69
    move-result-object p1

    .line 70
    if-ne p1, v0, :cond_9

    .line 71
    .line 72
    goto :goto_2

    .line 73
    :cond_3
    sget-object v0, Lacwf;->a:Lacwf;

    .line 74
    .line 75
    iget v4, p0, Lbts;->a:I

    .line 76
    .line 77
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 78
    .line 79
    .line 80
    if-eqz v4, :cond_4

    .line 81
    .line 82
    if-eq v4, v1, :cond_6

    .line 83
    .line 84
    goto :goto_0

    .line 85
    :cond_4
    iget-object p1, p0, Lbts;->c:Ljava/lang/Object;

    .line 86
    .line 87
    new-instance v4, Lbtr;

    .line 88
    .line 89
    check-cast p1, Lbua;

    .line 90
    .line 91
    invoke-direct {v4, p1, v3, v1, v3}, Lbtr;-><init>(Lbua;Lacvx;I[B)V

    .line 92
    .line 93
    .line 94
    iget-object v5, p0, Lbts;->b:Ljava/lang/Object;

    .line 95
    .line 96
    check-cast v5, Lbup;

    .line 97
    .line 98
    iget-object v6, v5, Lbup;->b:Ljava/util/List;

    .line 99
    .line 100
    if-eqz v6, :cond_5

    .line 101
    .line 102
    invoke-interface {v6}, Ljava/util/List;->isEmpty()Z

    .line 103
    .line 104
    .line 105
    move-result v6

    .line 106
    if-nez v6, :cond_5

    .line 107
    .line 108
    invoke-virtual {p1}, Lbua;->m()Lluk;

    .line 109
    .line 110
    .line 111
    move-result-object v1

    .line 112
    new-instance v6, Lbsr;

    .line 113
    .line 114
    invoke-direct {v6, p1, v4, v5, v3}, Lbsr;-><init>(Lbua;Lacxw;Lbup;Lacvx;)V

    .line 115
    .line 116
    .line 117
    iput v2, p0, Lbts;->a:I

    .line 118
    .line 119
    invoke-virtual {v1, v6, p0}, Lluk;->j(Lacxs;Lacvx;)Ljava/lang/Object;

    .line 120
    .line 121
    .line 122
    move-result-object p1

    .line 123
    if-eq p1, v0, :cond_8

    .line 124
    .line 125
    :goto_0
    check-cast p1, Lbsi;

    .line 126
    .line 127
    goto :goto_1

    .line 128
    :cond_5
    iput v1, p0, Lbts;->a:I

    .line 129
    .line 130
    const/4 v1, 0x0

    .line 131
    invoke-virtual {p1, v1, v4, p0}, Lbua;->f(ZLacxw;Lacvx;)Ljava/lang/Object;

    .line 132
    .line 133
    .line 134
    move-result-object p1

    .line 135
    if-eq p1, v0, :cond_8

    .line 136
    .line 137
    :cond_6
    check-cast p1, Lbsi;

    .line 138
    .line 139
    :goto_1
    iget-object p0, p0, Lbts;->c:Ljava/lang/Object;

    .line 140
    .line 141
    check-cast p0, Lbua;

    .line 142
    .line 143
    iget-object p0, p0, Lbua;->i:Llhc;

    .line 144
    .line 145
    invoke-virtual {p0, p1}, Llhc;->w(Lbut;)Lbut;

    .line 146
    .line 147
    .line 148
    move-result-object p1

    .line 149
    goto :goto_3

    .line 150
    :cond_7
    sget-object v0, Lacwf;->a:Lacwf;

    .line 151
    .line 152
    iget v2, p0, Lbts;->a:I

    .line 153
    .line 154
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 155
    .line 156
    .line 157
    if-nez v2, :cond_9

    .line 158
    .line 159
    iget-object p1, p0, Lbts;->b:Ljava/lang/Object;

    .line 160
    .line 161
    iget-object v2, p0, Lbts;->c:Ljava/lang/Object;

    .line 162
    .line 163
    iput v1, p0, Lbts;->a:I

    .line 164
    .line 165
    check-cast v2, Lbsi;

    .line 166
    .line 167
    iget-object v1, v2, Lbsi;->a:Ljava/lang/Object;

    .line 168
    .line 169
    invoke-interface {p1, v1, p0}, Lacxw;->a(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 170
    .line 171
    .line 172
    move-result-object p1

    .line 173
    if-ne p1, v0, :cond_9

    .line 174
    .line 175
    :cond_8
    :goto_2
    move-object p1, v0

    .line 176
    :cond_9
    :goto_3
    return-object p1
.end method

.method public final d(Lacvx;)Lacvx;
    .locals 3

    .line 1
    iget v0, p0, Lbts;->$cid:I

    .line 2
    .line 3
    if-eqz v0, :cond_1

    .line 4
    .line 5
    const/4 v1, 0x1

    .line 6
    if-eq v0, v1, :cond_0

    .line 7
    .line 8
    iget-object v0, p0, Lbts;->c:Ljava/lang/Object;

    .line 9
    .line 10
    iget-object p0, p0, Lbts;->b:Ljava/lang/Object;

    .line 11
    .line 12
    new-instance v1, Lbts;

    .line 13
    .line 14
    check-cast v0, Lbua;

    .line 15
    .line 16
    const/4 v2, 0x2

    .line 17
    invoke-direct {v1, v0, p0, p1, v2}, Lbts;-><init>(Lbua;Lacxw;Lacvx;I)V

    .line 18
    .line 19
    .line 20
    goto :goto_0

    .line 21
    :cond_0
    iget-object v0, p0, Lbts;->b:Ljava/lang/Object;

    .line 22
    .line 23
    iget-object p0, p0, Lbts;->c:Ljava/lang/Object;

    .line 24
    .line 25
    new-instance v2, Lbts;

    .line 26
    .line 27
    check-cast p0, Lbua;

    .line 28
    .line 29
    check-cast v0, Lbup;

    .line 30
    .line 31
    invoke-direct {v2, v0, p0, p1, v1}, Lbts;-><init>(Lbup;Lbua;Lacvx;I)V

    .line 32
    .line 33
    .line 34
    move-object v1, v2

    .line 35
    goto :goto_0

    .line 36
    :cond_1
    new-instance v1, Lbts;

    .line 37
    .line 38
    iget-object v0, p0, Lbts;->b:Ljava/lang/Object;

    .line 39
    .line 40
    iget-object p0, p0, Lbts;->c:Ljava/lang/Object;

    .line 41
    .line 42
    check-cast p0, Lbsi;

    .line 43
    .line 44
    const/4 v2, 0x0

    .line 45
    invoke-direct {v1, v0, p0, p1, v2}, Lbts;-><init>(Lacxw;Lbsi;Lacvx;I)V

    .line 46
    .line 47
    .line 48
    :goto_0
    return-object v1
.end method
