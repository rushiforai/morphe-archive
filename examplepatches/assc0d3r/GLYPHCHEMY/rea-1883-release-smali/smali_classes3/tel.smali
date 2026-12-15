.class public final Ltel;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ltek;


# instance fields
.field private final a:Lya;

.field private final b:Lya;


# direct methods
.method public constructor <init>(Ltev;Lucg;Lucg;)V
    .locals 1

    .line 1
    const-string v0, "orationLogger"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    const-string v0, "emojiFulfillmentLoggerFactory"

    .line 7
    .line 8
    invoke-static {p2, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 9
    .line 10
    .line 11
    const-string p2, "nluFulfillerFulfillmentResultLoggerFactory"

    .line 12
    .line 13
    invoke-static {p3, p2}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 14
    .line 15
    .line 16
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 17
    .line 18
    .line 19
    new-instance p2, Lya;

    .line 20
    .line 21
    const/4 p3, 0x0

    .line 22
    invoke-direct {p2, p1, p3}, Lya;-><init>(Ltev;[B)V

    .line 23
    .line 24
    .line 25
    iput-object p2, p0, Ltel;->b:Lya;

    .line 26
    .line 27
    new-instance p2, Lya;

    .line 28
    .line 29
    invoke-direct {p2, p1}, Lya;-><init>(Ltev;)V

    .line 30
    .line 31
    .line 32
    iput-object p2, p0, Ltel;->a:Lya;

    .line 33
    .line 34
    return-void
.end method

.method private final c(Lstd;Lssy;)V
    .locals 12

    .line 1
    iget-object v0, p1, Lstd;->b:Lssx;

    .line 2
    .line 3
    if-eqz v0, :cond_b

    .line 4
    .line 5
    instance-of v1, v0, Lssw;

    .line 6
    .line 7
    const/4 v2, 0x4

    .line 8
    const/4 v3, 0x3

    .line 9
    const/4 v4, 0x0

    .line 10
    const/4 v5, 0x1

    .line 11
    if-eqz v1, :cond_4

    .line 12
    .line 13
    iget-object p0, p0, Ltel;->b:Lya;

    .line 14
    .line 15
    iget p1, p1, Lstd;->e:I

    .line 16
    .line 17
    check-cast v0, Lssw;

    .line 18
    .line 19
    iget-object p2, v0, Lssw;->a:Lkzp;

    .line 20
    .line 21
    sget-object v0, Lkzp;->a:Lkzp;

    .line 22
    .line 23
    invoke-static {p2, v0}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 24
    .line 25
    .line 26
    move-result v0

    .line 27
    if-nez v0, :cond_a

    .line 28
    .line 29
    add-int/lit8 p1, p1, -0x2

    .line 30
    .line 31
    if-eq p1, v5, :cond_0

    .line 32
    .line 33
    iget-object p0, p0, Lya;->a:Ljava/lang/Object;

    .line 34
    .line 35
    iget-boolean p1, p2, Lkzp;->c:Z

    .line 36
    .line 37
    invoke-interface {p0, p1}, Ltev;->l(Z)V

    .line 38
    .line 39
    .line 40
    return-void

    .line 41
    :cond_0
    iget-boolean p1, p2, Lkzp;->d:Z

    .line 42
    .line 43
    if-eqz p1, :cond_2

    .line 44
    .line 45
    iget-object p1, p0, Lya;->a:Ljava/lang/Object;

    .line 46
    .line 47
    iget-boolean v0, p2, Lkzp;->c:Z

    .line 48
    .line 49
    iget v1, p2, Lkzp;->b:I

    .line 50
    .line 51
    invoke-static {v1}, La;->aD(I)I

    .line 52
    .line 53
    .line 54
    move-result v1

    .line 55
    if-eqz v1, :cond_1

    .line 56
    .line 57
    if-ne v1, v2, :cond_1

    .line 58
    .line 59
    move v4, v5

    .line 60
    :cond_1
    invoke-interface {p1, v0, v4}, Ltev;->k(ZZ)V

    .line 61
    .line 62
    .line 63
    :cond_2
    iget-object p0, p0, Lya;->a:Ljava/lang/Object;

    .line 64
    .line 65
    iget p1, p2, Lkzp;->b:I

    .line 66
    .line 67
    invoke-static {p1}, La;->aD(I)I

    .line 68
    .line 69
    .line 70
    move-result p1

    .line 71
    if-eqz p1, :cond_3

    .line 72
    .line 73
    move v5, p1

    .line 74
    :cond_3
    invoke-interface {p0, v5, v3}, Ltev;->o(II)V

    .line 75
    .line 76
    .line 77
    goto :goto_2

    .line 78
    :cond_4
    instance-of v1, v0, Lstm;

    .line 79
    .line 80
    if-eqz v1, :cond_9

    .line 81
    .line 82
    iget-object p0, p0, Ltel;->a:Lya;

    .line 83
    .line 84
    const-string v1, "fulfillmentResult"

    .line 85
    .line 86
    invoke-static {p1, v1}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 87
    .line 88
    .line 89
    iget v1, p1, Lstd;->e:I

    .line 90
    .line 91
    if-ne v1, v3, :cond_a

    .line 92
    .line 93
    iget-object v1, p1, Lstd;->a:Ljava/util/List;

    .line 94
    .line 95
    invoke-interface {v1}, Ljava/util/List;->isEmpty()Z

    .line 96
    .line 97
    .line 98
    move-result v6

    .line 99
    if-nez v6, :cond_a

    .line 100
    .line 101
    iget-object v6, p0, Lya;->a:Ljava/lang/Object;

    .line 102
    .line 103
    invoke-interface {v1, v4}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 104
    .line 105
    .line 106
    move-result-object p0

    .line 107
    move-object v7, p0

    .line 108
    check-cast v7, Lwoh;

    .line 109
    .line 110
    invoke-static {v1, v5}, Lzws;->aV(Ljava/lang/Iterable;I)Ljava/util/List;

    .line 111
    .line 112
    .line 113
    move-result-object v8

    .line 114
    iget-object v9, p1, Lstd;->d:Ljava/util/List;

    .line 115
    .line 116
    invoke-interface {v0}, Lssx;->a()I

    .line 117
    .line 118
    .line 119
    move-result p0

    .line 120
    add-int/lit8 p0, p0, -0x1

    .line 121
    .line 122
    if-eqz p0, :cond_5

    .line 123
    .line 124
    if-ne p0, v5, :cond_6

    .line 125
    .line 126
    move v10, v3

    .line 127
    goto :goto_0

    .line 128
    :cond_5
    const/4 v2, 0x2

    .line 129
    :cond_6
    move v10, v2

    .line 130
    :goto_0
    iget-object p0, p1, Lstd;->c:Ljava/lang/String;

    .line 131
    .line 132
    iget-object p1, p2, Lssy;->c:Ljava/util/List;

    .line 133
    .line 134
    new-instance v11, Ljava/util/ArrayList;

    .line 135
    .line 136
    invoke-direct {v11}, Ljava/util/ArrayList;-><init>()V

    .line 137
    .line 138
    .line 139
    invoke-interface {p1}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 140
    .line 141
    .line 142
    move-result-object p1

    .line 143
    :goto_1
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 144
    .line 145
    .line 146
    move-result p2

    .line 147
    if-eqz p2, :cond_8

    .line 148
    .line 149
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 150
    .line 151
    .line 152
    move-result-object p2

    .line 153
    move-object v0, p2

    .line 154
    check-cast v0, Ltbu;

    .line 155
    .line 156
    sget-object v1, Ljava/util/Locale;->ROOT:Ljava/util/Locale;

    .line 157
    .line 158
    invoke-virtual {p0, v1}, Ljava/lang/String;->toLowerCase(Ljava/util/Locale;)Ljava/lang/String;

    .line 159
    .line 160
    .line 161
    move-result-object v1

    .line 162
    const-string v2, "toLowerCase(...)"

    .line 163
    .line 164
    invoke-static {v1, v2}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 165
    .line 166
    .line 167
    iget-object v0, v0, Ltbu;->a:Ljava/lang/String;

    .line 168
    .line 169
    sget-object v3, Ljava/util/Locale;->ROOT:Ljava/util/Locale;

    .line 170
    .line 171
    invoke-virtual {v0, v3}, Ljava/lang/String;->toLowerCase(Ljava/util/Locale;)Ljava/lang/String;

    .line 172
    .line 173
    .line 174
    move-result-object v0

    .line 175
    invoke-static {v0, v2}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 176
    .line 177
    .line 178
    invoke-static {v1, v0, v4}, Lacyo;->ak(Ljava/lang/CharSequence;Ljava/lang/CharSequence;Z)Z

    .line 179
    .line 180
    .line 181
    move-result v0

    .line 182
    if-eqz v0, :cond_7

    .line 183
    .line 184
    invoke-interface {v11, p2}, Ljava/util/Collection;->add(Ljava/lang/Object;)Z

    .line 185
    .line 186
    .line 187
    :cond_7
    goto :goto_1

    .line 188
    :cond_8
    invoke-interface/range {v6 .. v11}, Ltev;->p(Lwoh;Ljava/util/List;Ljava/util/List;ILjava/util/List;)V

    .line 189
    .line 190
    .line 191
    goto :goto_2

    .line 192
    :cond_9
    instance-of p0, v0, Lstq;

    .line 193
    .line 194
    if-eqz p0, :cond_b

    .line 195
    .line 196
    :cond_a
    :goto_2
    return-void

    .line 197
    :cond_b
    new-instance p0, Lacti;

    .line 198
    .line 199
    invoke-direct {p0}, Lacti;-><init>()V

    .line 200
    .line 201
    .line 202
    throw p0
.end method


# virtual methods
.method public final a(Lstd;Lssy;)V
    .locals 2

    .line 1
    const-string v0, "fulfillmentResult"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    iget v0, p1, Lstd;->e:I

    .line 7
    .line 8
    const/4 v1, 0x4

    .line 9
    if-ne v0, v1, :cond_0

    .line 10
    .line 11
    invoke-direct {p0, p1, p2}, Ltel;->c(Lstd;Lssy;)V

    .line 12
    .line 13
    .line 14
    return-void

    .line 15
    :cond_0
    const-string p0, "1"

    .line 16
    .line 17
    invoke-virtual {p0}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 18
    .line 19
    .line 20
    new-instance p0, Ljava/lang/IllegalArgumentException;

    .line 21
    .line 22
    const-string p1, "FulfillmentResult not triggered by keyboard. Trigger type=1"

    .line 23
    .line 24
    invoke-direct {p0, p1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 25
    .line 26
    .line 27
    throw p0
.end method

.method public final b(Lstd;Lssy;)V
    .locals 2

    .line 1
    const-string v0, "fulfillmentResult"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    iget v0, p1, Lstd;->e:I

    .line 7
    .line 8
    const/4 v1, 0x3

    .line 9
    if-ne v0, v1, :cond_0

    .line 10
    .line 11
    invoke-direct {p0, p1, p2}, Ltel;->c(Lstd;Lssy;)V

    .line 12
    .line 13
    .line 14
    return-void

    .line 15
    :cond_0
    const-string p0, "2"

    .line 16
    .line 17
    invoke-virtual {p0}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 18
    .line 19
    .line 20
    new-instance p0, Ljava/lang/IllegalArgumentException;

    .line 21
    .line 22
    const-string p1, "FulfillmentResult not triggered by voice. Trigger type=2"

    .line 23
    .line 24
    invoke-direct {p0, p1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 25
    .line 26
    .line 27
    throw p0
.end method
