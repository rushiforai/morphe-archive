.class public final Lhbl;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public a:Lwyx;

.field private b:Lwyx;

.field private c:Lwyx;

.field private d:Lwrk;

.field private e:Lwrk;

.field private f:Z

.field private g:Lwrk;

.field private h:Lwrk;

.field private i:B


# direct methods
.method public constructor <init>()V
    .locals 1

    .line 50
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    sget-object v0, Lwpr;->a:Lwpr;

    iput-object v0, p0, Lhbl;->d:Lwrk;

    iput-object v0, p0, Lhbl;->e:Lwrk;

    iput-object v0, p0, Lhbl;->g:Lwrk;

    iput-object v0, p0, Lhbl;->h:Lwrk;

    return-void
.end method

.method public constructor <init>(Lhbm;)V
    .locals 1

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    sget-object v0, Lwpr;->a:Lwpr;

    .line 5
    .line 6
    iput-object v0, p0, Lhbl;->d:Lwrk;

    .line 7
    .line 8
    iput-object v0, p0, Lhbl;->e:Lwrk;

    .line 9
    .line 10
    iput-object v0, p0, Lhbl;->g:Lwrk;

    .line 11
    .line 12
    iput-object v0, p0, Lhbl;->h:Lwrk;

    .line 13
    .line 14
    iget-object v0, p1, Lhbm;->b:Lwyx;

    .line 15
    .line 16
    iput-object v0, p0, Lhbl;->a:Lwyx;

    .line 17
    .line 18
    iget-object v0, p1, Lhbm;->c:Lwyx;

    .line 19
    .line 20
    iput-object v0, p0, Lhbl;->b:Lwyx;

    .line 21
    .line 22
    iget-object v0, p1, Lhbm;->d:Lwyx;

    .line 23
    .line 24
    iput-object v0, p0, Lhbl;->c:Lwyx;

    .line 25
    .line 26
    iget-object v0, p1, Lhbm;->e:Lwrk;

    .line 27
    .line 28
    iput-object v0, p0, Lhbl;->d:Lwrk;

    .line 29
    .line 30
    iget-object v0, p1, Lhbm;->f:Lwrk;

    .line 31
    .line 32
    iput-object v0, p0, Lhbl;->e:Lwrk;

    .line 33
    .line 34
    iget-boolean v0, p1, Lhbm;->g:Z

    .line 35
    .line 36
    iput-boolean v0, p0, Lhbl;->f:Z

    .line 37
    .line 38
    iget-object v0, p1, Lhbm;->h:Lwrk;

    .line 39
    .line 40
    iput-object v0, p0, Lhbl;->g:Lwrk;

    .line 41
    .line 42
    iget-object p1, p1, Lhbm;->i:Lwrk;

    .line 43
    .line 44
    iput-object p1, p0, Lhbl;->h:Lwrk;

    .line 45
    .line 46
    const/4 p1, 0x1

    .line 47
    iput-byte p1, p0, Lhbl;->i:B

    .line 48
    .line 49
    return-void
.end method


# virtual methods
.method public final a()Lhbm;
    .locals 9

    .line 1
    new-instance v0, Lfue;

    .line 2
    .line 3
    const/16 v1, 0x9

    .line 4
    .line 5
    invoke-direct {v0, p0, v1}, Lfue;-><init>(Ljava/lang/Object;I)V

    .line 6
    .line 7
    .line 8
    invoke-static {v0}, Lwcs;->bc(Lwsj;)Lwsj;

    .line 9
    .line 10
    .line 11
    move-result-object v0

    .line 12
    sget-object v1, Lwpr;->a:Lwpr;

    .line 13
    .line 14
    iput-object v1, p0, Lhbl;->e:Lwrk;

    .line 15
    .line 16
    iget-byte v1, p0, Lhbl;->i:B

    .line 17
    .line 18
    if-eqz v1, :cond_9

    .line 19
    .line 20
    iget-boolean v1, p0, Lhbl;->f:Z

    .line 21
    .line 22
    if-eqz v1, :cond_0

    .line 23
    .line 24
    invoke-interface {v0}, Lwsj;->get()Ljava/lang/Object;

    .line 25
    .line 26
    .line 27
    move-result-object v1

    .line 28
    check-cast v1, Lwze;

    .line 29
    .line 30
    iget-object v2, p0, Lhbl;->d:Lwrk;

    .line 31
    .line 32
    invoke-virtual {v2}, Lwrk;->b()Ljava/lang/Object;

    .line 33
    .line 34
    .line 35
    move-result-object v2

    .line 36
    invoke-virtual {v1, v2}, Lwze;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 37
    .line 38
    .line 39
    move-result-object v1

    .line 40
    check-cast v1, Lhbk;

    .line 41
    .line 42
    invoke-static {v1}, Lwrk;->h(Ljava/lang/Object;)Lwrk;

    .line 43
    .line 44
    .line 45
    move-result-object v1

    .line 46
    invoke-virtual {v1}, Lwrk;->f()Z

    .line 47
    .line 48
    .line 49
    move-result v2

    .line 50
    if-eqz v2, :cond_0

    .line 51
    .line 52
    invoke-virtual {p0}, Lhbl;->b()Lwyx;

    .line 53
    .line 54
    .line 55
    move-result-object v2

    .line 56
    invoke-virtual {v1}, Lwrk;->b()Ljava/lang/Object;

    .line 57
    .line 58
    .line 59
    move-result-object v3

    .line 60
    invoke-virtual {v2, v3}, Lwyx;->contains(Ljava/lang/Object;)Z

    .line 61
    .line 62
    .line 63
    move-result v2

    .line 64
    if-nez v2, :cond_0

    .line 65
    .line 66
    iput-object v1, p0, Lhbl;->e:Lwrk;

    .line 67
    .line 68
    :cond_0
    iget-object v1, p0, Lhbl;->g:Lwrk;

    .line 69
    .line 70
    invoke-virtual {v1}, Lwrk;->f()Z

    .line 71
    .line 72
    .line 73
    move-result v1

    .line 74
    if-eqz v1, :cond_3

    .line 75
    .line 76
    new-instance v1, Lwys;

    .line 77
    .line 78
    const/4 v2, 0x4

    .line 79
    invoke-direct {v1, v2}, Lwym;-><init>(I)V

    .line 80
    .line 81
    .line 82
    iget-object v2, p0, Lhbl;->g:Lwrk;

    .line 83
    .line 84
    invoke-virtual {v2}, Lwrk;->b()Ljava/lang/Object;

    .line 85
    .line 86
    .line 87
    move-result-object v2

    .line 88
    invoke-interface {v2}, Ljava/util/List;->size()I

    .line 89
    .line 90
    .line 91
    move-result v3

    .line 92
    const/4 v4, 0x0

    .line 93
    :goto_0
    if-ge v4, v3, :cond_2

    .line 94
    .line 95
    invoke-interface {v2, v4}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 96
    .line 97
    .line 98
    move-result-object v5

    .line 99
    check-cast v5, Ljava/lang/String;

    .line 100
    .line 101
    invoke-interface {v0}, Lwsj;->get()Ljava/lang/Object;

    .line 102
    .line 103
    .line 104
    move-result-object v6

    .line 105
    check-cast v6, Lwze;

    .line 106
    .line 107
    invoke-virtual {v6, v5}, Lwze;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 108
    .line 109
    .line 110
    move-result-object v5

    .line 111
    check-cast v5, Lhbk;

    .line 112
    .line 113
    if-eqz v5, :cond_1

    .line 114
    .line 115
    invoke-virtual {p0}, Lhbl;->b()Lwyx;

    .line 116
    .line 117
    .line 118
    move-result-object v6

    .line 119
    invoke-virtual {v6, v5}, Lwyx;->contains(Ljava/lang/Object;)Z

    .line 120
    .line 121
    .line 122
    move-result v6

    .line 123
    if-nez v6, :cond_1

    .line 124
    .line 125
    invoke-virtual {v1, v5}, Lwys;->h(Ljava/lang/Object;)V

    .line 126
    .line 127
    .line 128
    :cond_1
    add-int/lit8 v4, v4, 0x1

    .line 129
    .line 130
    goto :goto_0

    .line 131
    :cond_2
    invoke-virtual {v1}, Lwys;->g()Lwyx;

    .line 132
    .line 133
    .line 134
    move-result-object v0

    .line 135
    invoke-static {v0}, Lnrp;->d(Ljava/lang/Iterable;)Lwrk;

    .line 136
    .line 137
    .line 138
    move-result-object v0

    .line 139
    iput-object v0, p0, Lhbl;->h:Lwrk;

    .line 140
    .line 141
    :cond_3
    iget-byte v0, p0, Lhbl;->i:B

    .line 142
    .line 143
    const/4 v1, 0x1

    .line 144
    if-ne v0, v1, :cond_4

    .line 145
    .line 146
    iget-object v0, p0, Lhbl;->a:Lwyx;

    .line 147
    .line 148
    if-eqz v0, :cond_4

    .line 149
    .line 150
    iget-object v0, p0, Lhbl;->b:Lwyx;

    .line 151
    .line 152
    if-eqz v0, :cond_4

    .line 153
    .line 154
    iget-object v0, p0, Lhbl;->c:Lwyx;

    .line 155
    .line 156
    if-eqz v0, :cond_4

    .line 157
    .line 158
    new-instance v0, Lhbm;

    .line 159
    .line 160
    iget-object v1, p0, Lhbl;->a:Lwyx;

    .line 161
    .line 162
    iget-object v2, p0, Lhbl;->b:Lwyx;

    .line 163
    .line 164
    iget-object v3, p0, Lhbl;->c:Lwyx;

    .line 165
    .line 166
    iget-object v4, p0, Lhbl;->d:Lwrk;

    .line 167
    .line 168
    iget-object v5, p0, Lhbl;->e:Lwrk;

    .line 169
    .line 170
    iget-boolean v6, p0, Lhbl;->f:Z

    .line 171
    .line 172
    iget-object v7, p0, Lhbl;->g:Lwrk;

    .line 173
    .line 174
    iget-object v8, p0, Lhbl;->h:Lwrk;

    .line 175
    .line 176
    invoke-direct/range {v0 .. v8}, Lhbm;-><init>(Lwyx;Lwyx;Lwyx;Lwrk;Lwrk;ZLwrk;Lwrk;)V

    .line 177
    .line 178
    .line 179
    return-object v0

    .line 180
    :cond_4
    new-instance v0, Ljava/lang/StringBuilder;

    .line 181
    .line 182
    invoke-direct {v0}, Ljava/lang/StringBuilder;-><init>()V

    .line 183
    .line 184
    .line 185
    iget-object v1, p0, Lhbl;->a:Lwyx;

    .line 186
    .line 187
    if-nez v1, :cond_5

    .line 188
    .line 189
    const-string v1, " all"

    .line 190
    .line 191
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 192
    .line 193
    .line 194
    :cond_5
    iget-object v1, p0, Lhbl;->b:Lwyx;

    .line 195
    .line 196
    if-nez v1, :cond_6

    .line 197
    .line 198
    const-string v1, " unfavorites"

    .line 199
    .line 200
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 201
    .line 202
    .line 203
    :cond_6
    iget-object v1, p0, Lhbl;->c:Lwyx;

    .line 204
    .line 205
    if-nez v1, :cond_7

    .line 206
    .line 207
    const-string v1, " favorites"

    .line 208
    .line 209
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 210
    .line 211
    .line 212
    :cond_7
    iget-byte p0, p0, Lhbl;->i:B

    .line 213
    .line 214
    if-nez p0, :cond_8

    .line 215
    .line 216
    const-string p0, " shouldShowFeatureHeader"

    .line 217
    .line 218
    invoke-virtual {v0, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 219
    .line 220
    .line 221
    :cond_8
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 222
    .line 223
    invoke-virtual {v0}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 224
    .line 225
    .line 226
    move-result-object v0

    .line 227
    const-string v1, "Missing required properties:"

    .line 228
    .line 229
    invoke-virtual {v1, v0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 230
    .line 231
    .line 232
    move-result-object v0

    .line 233
    invoke-direct {p0, v0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 234
    .line 235
    .line 236
    throw p0

    .line 237
    :cond_9
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 238
    .line 239
    const-string v0, "Property \"shouldShowFeatureHeader\" has not been set"

    .line 240
    .line 241
    invoke-direct {p0, v0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 242
    .line 243
    .line 244
    throw p0
.end method

.method public final b()Lwyx;
    .locals 1

    .line 1
    iget-object p0, p0, Lhbl;->c:Lwyx;

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    return-object p0

    .line 6
    :cond_0
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 7
    .line 8
    const-string v0, "Property \"favorites\" has not been set"

    .line 9
    .line 10
    invoke-direct {p0, v0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 11
    .line 12
    .line 13
    throw p0
.end method

.method public final c(Ljava/util/List;)V
    .locals 0

    .line 1
    invoke-static {p1}, Lwyx;->n(Ljava/util/Collection;)Lwyx;

    .line 2
    .line 3
    .line 4
    move-result-object p1

    .line 5
    iput-object p1, p0, Lhbl;->a:Lwyx;

    .line 6
    .line 7
    return-void
.end method

.method public final d(Ljava/util/List;)V
    .locals 0

    .line 1
    invoke-static {p1}, Lwyx;->n(Ljava/util/Collection;)Lwyx;

    .line 2
    .line 3
    .line 4
    move-result-object p1

    .line 5
    iput-object p1, p0, Lhbl;->c:Lwyx;

    .line 6
    .line 7
    return-void
.end method

.method public final e(Lwrk;)V
    .locals 0

    .line 1
    if-eqz p1, :cond_0

    .line 2
    .line 3
    iput-object p1, p0, Lhbl;->g:Lwrk;

    .line 4
    .line 5
    return-void

    .line 6
    :cond_0
    new-instance p0, Ljava/lang/NullPointerException;

    .line 7
    .line 8
    const-string p1, "Null featuredBrowseIds"

    .line 9
    .line 10
    invoke-direct {p0, p1}, Ljava/lang/NullPointerException;-><init>(Ljava/lang/String;)V

    .line 11
    .line 12
    .line 13
    throw p0
.end method

.method public final f(Lwrk;)V
    .locals 0

    .line 1
    if-eqz p1, :cond_0

    .line 2
    .line 3
    iput-object p1, p0, Lhbl;->d:Lwrk;

    .line 4
    .line 5
    return-void

    .line 6
    :cond_0
    new-instance p0, Ljava/lang/NullPointerException;

    .line 7
    .line 8
    const-string p1, "Null featuredHeaderId"

    .line 9
    .line 10
    invoke-direct {p0, p1}, Ljava/lang/NullPointerException;-><init>(Ljava/lang/String;)V

    .line 11
    .line 12
    .line 13
    throw p0
.end method

.method public final g(Z)V
    .locals 0

    .line 1
    iput-boolean p1, p0, Lhbl;->f:Z

    .line 2
    .line 3
    const/4 p1, 0x1

    .line 4
    iput-byte p1, p0, Lhbl;->i:B

    .line 5
    .line 6
    return-void
.end method

.method public final h(Ljava/util/List;)V
    .locals 0

    .line 1
    invoke-static {p1}, Lwyx;->n(Ljava/util/Collection;)Lwyx;

    .line 2
    .line 3
    .line 4
    move-result-object p1

    .line 5
    iput-object p1, p0, Lhbl;->b:Lwyx;

    .line 6
    .line 7
    return-void
.end method

.method public final i(Ljava/util/List;Ldis;)V
    .locals 1

    .line 1
    invoke-virtual {p2, p1}, Ldis;->k(Ljava/util/List;)Lwyx;

    .line 2
    .line 3
    .line 4
    move-result-object p2

    .line 5
    invoke-static {p2}, Lxaf;->n(Ljava/util/Collection;)Lxaf;

    .line 6
    .line 7
    .line 8
    move-result-object v0

    .line 9
    invoke-static {p1, v0}, Lhbm;->s(Ljava/util/List;Lxaf;)Lwyx;

    .line 10
    .line 11
    .line 12
    move-result-object v0

    .line 13
    invoke-static {p1}, Lwyx;->n(Ljava/util/Collection;)Lwyx;

    .line 14
    .line 15
    .line 16
    move-result-object p1

    .line 17
    invoke-virtual {p0, p1}, Lhbl;->c(Ljava/util/List;)V

    .line 18
    .line 19
    .line 20
    invoke-virtual {p0, v0}, Lhbl;->h(Ljava/util/List;)V

    .line 21
    .line 22
    .line 23
    invoke-virtual {p0, p2}, Lhbl;->d(Ljava/util/List;)V

    .line 24
    .line 25
    .line 26
    return-void
.end method
