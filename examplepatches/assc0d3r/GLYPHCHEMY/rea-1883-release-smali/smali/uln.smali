.class public final Luln;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public a:Luld;

.field public b:Ljava/lang/String;

.field public c:Ljava/lang/String;

.field private d:Ljava/lang/String;

.field private e:J

.field private f:J

.field private g:I

.field private h:I

.field private i:Lwys;

.field private j:Lwyx;

.field private k:Lwys;

.field private l:Lwyx;

.field private m:Z

.field private n:Ljava/util/Date;

.field private o:Lwza;

.field private p:Lwze;

.field private q:B


# direct methods
.method public constructor <init>()V
    .locals 0

    .line 63
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method

.method public constructor <init>(Lulo;)V
    .locals 2

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    check-cast p1, Lulf;

    .line 5
    .line 6
    iget-object v0, p1, Lulf;->a:Luld;

    .line 7
    .line 8
    iput-object v0, p0, Luln;->a:Luld;

    .line 9
    .line 10
    iget-object v0, p1, Lulf;->b:Ljava/lang/String;

    .line 11
    .line 12
    iput-object v0, p0, Luln;->d:Ljava/lang/String;

    .line 13
    .line 14
    iget-object v0, p1, Lulf;->c:Ljava/lang/String;

    .line 15
    .line 16
    iput-object v0, p0, Luln;->b:Ljava/lang/String;

    .line 17
    .line 18
    iget-wide v0, p1, Lulf;->d:J

    .line 19
    .line 20
    iput-wide v0, p0, Luln;->e:J

    .line 21
    .line 22
    iget-wide v0, p1, Lulf;->e:J

    .line 23
    .line 24
    iput-wide v0, p0, Luln;->f:J

    .line 25
    .line 26
    iget v0, p1, Lulf;->f:I

    .line 27
    .line 28
    iput v0, p0, Luln;->g:I

    .line 29
    .line 30
    iget v0, p1, Lulf;->g:I

    .line 31
    .line 32
    iput v0, p0, Luln;->h:I

    .line 33
    .line 34
    iget-object v0, p1, Lulf;->h:Lwyx;

    .line 35
    .line 36
    iput-object v0, p0, Luln;->j:Lwyx;

    .line 37
    .line 38
    iget-object v0, p1, Lulf;->i:Lwyx;

    .line 39
    .line 40
    iput-object v0, p0, Luln;->l:Lwyx;

    .line 41
    .line 42
    iget-object v0, p1, Lulf;->j:Ljava/lang/String;

    .line 43
    .line 44
    iput-object v0, p0, Luln;->c:Ljava/lang/String;

    .line 45
    .line 46
    iget-boolean v0, p1, Lulf;->k:Z

    .line 47
    .line 48
    iput-boolean v0, p0, Luln;->m:Z

    .line 49
    .line 50
    iget-object v0, p1, Lulf;->l:Ljava/util/Date;

    .line 51
    .line 52
    iput-object v0, p0, Luln;->n:Ljava/util/Date;

    .line 53
    .line 54
    iget-object p1, p1, Lulf;->m:Lwze;

    .line 55
    .line 56
    iput-object p1, p0, Luln;->p:Lwze;

    .line 57
    .line 58
    const/16 p1, 0x1f

    .line 59
    .line 60
    iput-byte p1, p0, Luln;->q:B

    .line 61
    .line 62
    return-void
.end method


# virtual methods
.method public final a()Lulo;
    .locals 17

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    iget-object v1, v0, Luln;->i:Lwys;

    .line 4
    .line 5
    if-eqz v1, :cond_0

    .line 6
    .line 7
    invoke-virtual {v1}, Lwys;->g()Lwyx;

    .line 8
    .line 9
    .line 10
    move-result-object v1

    .line 11
    iput-object v1, v0, Luln;->j:Lwyx;

    .line 12
    .line 13
    goto :goto_0

    .line 14
    :cond_0
    iget-object v1, v0, Luln;->j:Lwyx;

    .line 15
    .line 16
    if-nez v1, :cond_1

    .line 17
    .line 18
    sget-object v1, Lxed;->a:Lwyx;

    .line 19
    .line 20
    iput-object v1, v0, Luln;->j:Lwyx;

    .line 21
    .line 22
    :cond_1
    :goto_0
    iget-object v1, v0, Luln;->k:Lwys;

    .line 23
    .line 24
    if-eqz v1, :cond_2

    .line 25
    .line 26
    invoke-virtual {v1}, Lwys;->g()Lwyx;

    .line 27
    .line 28
    .line 29
    move-result-object v1

    .line 30
    iput-object v1, v0, Luln;->l:Lwyx;

    .line 31
    .line 32
    goto :goto_1

    .line 33
    :cond_2
    iget-object v1, v0, Luln;->l:Lwyx;

    .line 34
    .line 35
    if-nez v1, :cond_3

    .line 36
    .line 37
    sget-object v1, Lxed;->a:Lwyx;

    .line 38
    .line 39
    iput-object v1, v0, Luln;->l:Lwyx;

    .line 40
    .line 41
    :cond_3
    :goto_1
    iget-object v1, v0, Luln;->o:Lwza;

    .line 42
    .line 43
    const/4 v2, 0x1

    .line 44
    if-eqz v1, :cond_4

    .line 45
    .line 46
    invoke-virtual {v1, v2}, Lwza;->f(Z)Lwze;

    .line 47
    .line 48
    .line 49
    move-result-object v1

    .line 50
    iput-object v1, v0, Luln;->p:Lwze;

    .line 51
    .line 52
    goto :goto_2

    .line 53
    :cond_4
    iget-object v1, v0, Luln;->p:Lwze;

    .line 54
    .line 55
    if-nez v1, :cond_5

    .line 56
    .line 57
    sget-object v1, Lxei;->b:Lwze;

    .line 58
    .line 59
    iput-object v1, v0, Luln;->p:Lwze;

    .line 60
    .line 61
    :cond_5
    :goto_2
    iget-byte v1, v0, Luln;->q:B

    .line 62
    .line 63
    const/16 v3, 0x1f

    .line 64
    .line 65
    if-ne v1, v3, :cond_7

    .line 66
    .line 67
    iget-object v1, v0, Luln;->d:Ljava/lang/String;

    .line 68
    .line 69
    if-eqz v1, :cond_7

    .line 70
    .line 71
    iget-object v1, v0, Luln;->b:Ljava/lang/String;

    .line 72
    .line 73
    if-eqz v1, :cond_7

    .line 74
    .line 75
    iget-object v1, v0, Luln;->n:Ljava/util/Date;

    .line 76
    .line 77
    if-eqz v1, :cond_7

    .line 78
    .line 79
    new-instance v1, Lulf;

    .line 80
    .line 81
    move-object v2, v1

    .line 82
    iget-object v1, v0, Luln;->a:Luld;

    .line 83
    .line 84
    move-object v3, v2

    .line 85
    iget-object v2, v0, Luln;->d:Ljava/lang/String;

    .line 86
    .line 87
    move-object v4, v3

    .line 88
    iget-object v3, v0, Luln;->b:Ljava/lang/String;

    .line 89
    .line 90
    move-object v6, v4

    .line 91
    iget-wide v4, v0, Luln;->e:J

    .line 92
    .line 93
    move-object v8, v6

    .line 94
    iget-wide v6, v0, Luln;->f:J

    .line 95
    .line 96
    move-object v9, v8

    .line 97
    iget v8, v0, Luln;->g:I

    .line 98
    .line 99
    move-object v10, v9

    .line 100
    iget v9, v0, Luln;->h:I

    .line 101
    .line 102
    move-object v11, v10

    .line 103
    iget-object v10, v0, Luln;->j:Lwyx;

    .line 104
    .line 105
    move-object v12, v11

    .line 106
    iget-object v11, v0, Luln;->l:Lwyx;

    .line 107
    .line 108
    move-object v13, v12

    .line 109
    iget-object v12, v0, Luln;->c:Ljava/lang/String;

    .line 110
    .line 111
    move-object v14, v13

    .line 112
    iget-boolean v13, v0, Luln;->m:Z

    .line 113
    .line 114
    move-object v15, v14

    .line 115
    iget-object v14, v0, Luln;->n:Ljava/util/Date;

    .line 116
    .line 117
    move-object/from16 v16, v15

    .line 118
    .line 119
    iget-object v15, v0, Luln;->p:Lwze;

    .line 120
    .line 121
    move-object/from16 v0, v16

    .line 122
    .line 123
    invoke-direct/range {v0 .. v15}, Lulf;-><init>(Luld;Ljava/lang/String;Ljava/lang/String;JJIILwyx;Lwyx;Ljava/lang/String;ZLjava/util/Date;Lwze;)V

    .line 124
    .line 125
    .line 126
    iget v1, v0, Lulf;->g:I

    .line 127
    .line 128
    invoke-static {v1}, Lujf;->d(I)V

    .line 129
    .line 130
    .line 131
    iget v1, v0, Lulf;->f:I

    .line 132
    .line 133
    invoke-static {v1}, Lujf;->d(I)V

    .line 134
    .line 135
    .line 136
    iget-object v1, v0, Lulf;->b:Ljava/lang/String;

    .line 137
    .line 138
    invoke-static {v1}, Luju;->e(Ljava/lang/String;)V

    .line 139
    .line 140
    .line 141
    iget-object v1, v0, Lulf;->c:Ljava/lang/String;

    .line 142
    .line 143
    invoke-static {v1}, Luju;->e(Ljava/lang/String;)V

    .line 144
    .line 145
    .line 146
    iget-object v1, v0, Lulf;->j:Ljava/lang/String;

    .line 147
    .line 148
    if-eqz v1, :cond_6

    .line 149
    .line 150
    invoke-static {v1}, Luju;->e(Ljava/lang/String;)V

    .line 151
    .line 152
    .line 153
    :cond_6
    iget-wide v1, v0, Lulf;->e:J

    .line 154
    .line 155
    const-string v3, "compressedSize"

    .line 156
    .line 157
    invoke-static {v3, v1, v2}, Lulc;->n(Ljava/lang/String;J)V

    .line 158
    .line 159
    .line 160
    iget-wide v1, v0, Lulf;->d:J

    .line 161
    .line 162
    const-string v3, "size"

    .line 163
    .line 164
    invoke-static {v3, v1, v2}, Lulc;->n(Ljava/lang/String;J)V

    .line 165
    .line 166
    .line 167
    return-object v0

    .line 168
    :cond_7
    new-instance v1, Ljava/lang/StringBuilder;

    .line 169
    .line 170
    invoke-direct {v1}, Ljava/lang/StringBuilder;-><init>()V

    .line 171
    .line 172
    .line 173
    iget-object v3, v0, Luln;->d:Ljava/lang/String;

    .line 174
    .line 175
    if-nez v3, :cond_8

    .line 176
    .line 177
    const-string v3, " namespace"

    .line 178
    .line 179
    invoke-virtual {v1, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 180
    .line 181
    .line 182
    :cond_8
    iget-object v3, v0, Luln;->b:Ljava/lang/String;

    .line 183
    .line 184
    if-nez v3, :cond_9

    .line 185
    .line 186
    const-string v3, " name"

    .line 187
    .line 188
    invoke-virtual {v1, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 189
    .line 190
    .line 191
    :cond_9
    iget-byte v3, v0, Luln;->q:B

    .line 192
    .line 193
    and-int/2addr v3, v2

    .line 194
    if-nez v3, :cond_a

    .line 195
    .line 196
    const-string v2, " size"

    .line 197
    .line 198
    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 199
    .line 200
    .line 201
    :cond_a
    iget-byte v2, v0, Luln;->q:B

    .line 202
    .line 203
    and-int/lit8 v2, v2, 0x2

    .line 204
    .line 205
    if-nez v2, :cond_b

    .line 206
    .line 207
    const-string v2, " compressedSize"

    .line 208
    .line 209
    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 210
    .line 211
    .line 212
    :cond_b
    iget-byte v2, v0, Luln;->q:B

    .line 213
    .line 214
    and-int/lit8 v2, v2, 0x4

    .line 215
    .line 216
    if-nez v2, :cond_c

    .line 217
    .line 218
    const-string v2, " gcPriority"

    .line 219
    .line 220
    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 221
    .line 222
    .line 223
    :cond_c
    iget-byte v2, v0, Luln;->q:B

    .line 224
    .line 225
    and-int/lit8 v2, v2, 0x8

    .line 226
    .line 227
    if-nez v2, :cond_d

    .line 228
    .line 229
    const-string v2, " downloadPriority"

    .line 230
    .line 231
    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 232
    .line 233
    .line 234
    :cond_d
    iget-byte v2, v0, Luln;->q:B

    .line 235
    .line 236
    and-int/lit8 v2, v2, 0x10

    .line 237
    .line 238
    if-nez v2, :cond_e

    .line 239
    .line 240
    const-string v2, " verifySizes"

    .line 241
    .line 242
    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 243
    .line 244
    .line 245
    :cond_e
    iget-object v0, v0, Luln;->n:Ljava/util/Date;

    .line 246
    .line 247
    if-nez v0, :cond_f

    .line 248
    .line 249
    const-string v0, " expiryDate"

    .line 250
    .line 251
    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 252
    .line 253
    .line 254
    :cond_f
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 255
    .line 256
    invoke-virtual {v1}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 257
    .line 258
    .line 259
    move-result-object v1

    .line 260
    const-string v2, "Missing required properties:"

    .line 261
    .line 262
    invoke-virtual {v2, v1}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 263
    .line 264
    .line 265
    move-result-object v1

    .line 266
    invoke-direct {v0, v1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 267
    .line 268
    .line 269
    throw v0
.end method

.method public final b()Lwys;
    .locals 2

    .line 1
    iget-object v0, p0, Luln;->k:Lwys;

    .line 2
    .line 3
    if-nez v0, :cond_1

    .line 4
    .line 5
    iget-object v0, p0, Luln;->l:Lwyx;

    .line 6
    .line 7
    const/4 v1, 0x4

    .line 8
    if-nez v0, :cond_0

    .line 9
    .line 10
    new-instance v0, Lwys;

    .line 11
    .line 12
    invoke-direct {v0, v1}, Lwym;-><init>(I)V

    .line 13
    .line 14
    .line 15
    iput-object v0, p0, Luln;->k:Lwys;

    .line 16
    .line 17
    goto :goto_0

    .line 18
    :cond_0
    new-instance v0, Lwys;

    .line 19
    .line 20
    invoke-direct {v0, v1}, Lwym;-><init>(I)V

    .line 21
    .line 22
    .line 23
    iput-object v0, p0, Luln;->k:Lwys;

    .line 24
    .line 25
    iget-object v1, p0, Luln;->l:Lwyx;

    .line 26
    .line 27
    invoke-virtual {v0, v1}, Lwys;->j(Ljava/lang/Iterable;)V

    .line 28
    .line 29
    .line 30
    const/4 v0, 0x0

    .line 31
    iput-object v0, p0, Luln;->l:Lwyx;

    .line 32
    .line 33
    :cond_1
    :goto_0
    iget-object p0, p0, Luln;->k:Lwys;

    .line 34
    .line 35
    return-object p0
.end method

.method public final c()Lwza;
    .locals 2

    .line 1
    iget-object v0, p0, Luln;->o:Lwza;

    .line 2
    .line 3
    if-nez v0, :cond_1

    .line 4
    .line 5
    iget-object v0, p0, Luln;->p:Lwze;

    .line 6
    .line 7
    const/4 v1, 0x4

    .line 8
    if-nez v0, :cond_0

    .line 9
    .line 10
    new-instance v0, Lwza;

    .line 11
    .line 12
    invoke-direct {v0, v1}, Lwza;-><init>(I)V

    .line 13
    .line 14
    .line 15
    iput-object v0, p0, Luln;->o:Lwza;

    .line 16
    .line 17
    goto :goto_0

    .line 18
    :cond_0
    new-instance v0, Lwza;

    .line 19
    .line 20
    invoke-direct {v0, v1}, Lwza;-><init>(I)V

    .line 21
    .line 22
    .line 23
    iput-object v0, p0, Luln;->o:Lwza;

    .line 24
    .line 25
    iget-object v1, p0, Luln;->p:Lwze;

    .line 26
    .line 27
    invoke-virtual {v0, v1}, Lwza;->j(Ljava/util/Map;)V

    .line 28
    .line 29
    .line 30
    const/4 v0, 0x0

    .line 31
    iput-object v0, p0, Luln;->p:Lwze;

    .line 32
    .line 33
    :cond_1
    :goto_0
    iget-object p0, p0, Luln;->o:Lwza;

    .line 34
    .line 35
    return-object p0
.end method

.method public final d(Ljava/lang/String;)V
    .locals 2

    .line 1
    iget-object v0, p0, Luln;->i:Lwys;

    .line 2
    .line 3
    if-nez v0, :cond_1

    .line 4
    .line 5
    iget-object v0, p0, Luln;->j:Lwyx;

    .line 6
    .line 7
    const/4 v1, 0x4

    .line 8
    if-nez v0, :cond_0

    .line 9
    .line 10
    new-instance v0, Lwys;

    .line 11
    .line 12
    invoke-direct {v0, v1}, Lwym;-><init>(I)V

    .line 13
    .line 14
    .line 15
    iput-object v0, p0, Luln;->i:Lwys;

    .line 16
    .line 17
    goto :goto_0

    .line 18
    :cond_0
    new-instance v0, Lwys;

    .line 19
    .line 20
    invoke-direct {v0, v1}, Lwym;-><init>(I)V

    .line 21
    .line 22
    .line 23
    iput-object v0, p0, Luln;->i:Lwys;

    .line 24
    .line 25
    iget-object v1, p0, Luln;->j:Lwyx;

    .line 26
    .line 27
    invoke-virtual {v0, v1}, Lwys;->j(Ljava/lang/Iterable;)V

    .line 28
    .line 29
    .line 30
    const/4 v0, 0x0

    .line 31
    iput-object v0, p0, Luln;->j:Lwyx;

    .line 32
    .line 33
    :cond_1
    :goto_0
    iget-object p0, p0, Luln;->i:Lwys;

    .line 34
    .line 35
    invoke-virtual {p0, p1}, Lwys;->h(Ljava/lang/Object;)V

    .line 36
    .line 37
    .line 38
    return-void
.end method

.method public final e(Ljava/lang/String;Ljava/lang/Object;)V
    .locals 0

    .line 1
    invoke-virtual {p0}, Luln;->c()Lwza;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    invoke-virtual {p0, p1, p2}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 6
    .line 7
    .line 8
    return-void
.end method

.method public final f(Ljava/lang/String;)V
    .locals 1

    .line 1
    sget v0, Luju;->a:I

    .line 2
    .line 3
    if-eqz p1, :cond_0

    .line 4
    .line 5
    invoke-static {p1}, Luju;->e(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    :cond_0
    invoke-virtual {p0}, Luln;->b()Lwys;

    .line 9
    .line 10
    .line 11
    move-result-object p0

    .line 12
    invoke-virtual {p0, p1}, Lwys;->h(Ljava/lang/Object;)V

    .line 13
    .line 14
    .line 15
    return-void
.end method

.method public final g(Ljava/util/List;)V
    .locals 3

    .line 1
    invoke-interface {p1}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    :goto_0
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 6
    .line 7
    .line 8
    move-result v1

    .line 9
    if-eqz v1, :cond_1

    .line 10
    .line 11
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 12
    .line 13
    .line 14
    move-result-object v1

    .line 15
    check-cast v1, Ljava/lang/String;

    .line 16
    .line 17
    sget v2, Luju;->a:I

    .line 18
    .line 19
    if-eqz v1, :cond_0

    .line 20
    .line 21
    invoke-static {v1}, Luju;->e(Ljava/lang/String;)V

    .line 22
    .line 23
    .line 24
    :cond_0
    goto :goto_0

    .line 25
    :cond_1
    invoke-virtual {p0}, Luln;->b()Lwys;

    .line 26
    .line 27
    .line 28
    move-result-object p0

    .line 29
    invoke-virtual {p0, p1}, Lwys;->j(Ljava/lang/Iterable;)V

    .line 30
    .line 31
    .line 32
    return-void
.end method

.method public final h(J)V
    .locals 0

    .line 1
    iput-wide p1, p0, Luln;->f:J

    .line 2
    .line 3
    iget-byte p1, p0, Luln;->q:B

    .line 4
    .line 5
    or-int/lit8 p1, p1, 0x2

    .line 6
    .line 7
    int-to-byte p1, p1

    .line 8
    iput-byte p1, p0, Luln;->q:B

    .line 9
    .line 10
    return-void
.end method

.method public final i(I)V
    .locals 0

    .line 1
    iput p1, p0, Luln;->h:I

    .line 2
    .line 3
    iget-byte p1, p0, Luln;->q:B

    .line 4
    .line 5
    or-int/lit8 p1, p1, 0x8

    .line 6
    .line 7
    int-to-byte p1, p1

    .line 8
    iput-byte p1, p0, Luln;->q:B

    .line 9
    .line 10
    return-void
.end method

.method public final j(Ljava/util/Date;)V
    .locals 0

    .line 1
    if-eqz p1, :cond_0

    .line 2
    .line 3
    iput-object p1, p0, Luln;->n:Ljava/util/Date;

    .line 4
    .line 5
    return-void

    .line 6
    :cond_0
    new-instance p0, Ljava/lang/NullPointerException;

    .line 7
    .line 8
    const-string p1, "Null expiryDate"

    .line 9
    .line 10
    invoke-direct {p0, p1}, Ljava/lang/NullPointerException;-><init>(Ljava/lang/String;)V

    .line 11
    .line 12
    .line 13
    throw p0
.end method

.method public final k(I)V
    .locals 0

    .line 1
    iput p1, p0, Luln;->g:I

    .line 2
    .line 3
    iget-byte p1, p0, Luln;->q:B

    .line 4
    .line 5
    or-int/lit8 p1, p1, 0x4

    .line 6
    .line 7
    int-to-byte p1, p1

    .line 8
    iput-byte p1, p0, Luln;->q:B

    .line 9
    .line 10
    return-void
.end method

.method public final l(Ljava/lang/String;)V
    .locals 0

    .line 1
    if-eqz p1, :cond_0

    .line 2
    .line 3
    iput-object p1, p0, Luln;->b:Ljava/lang/String;

    .line 4
    .line 5
    return-void

    .line 6
    :cond_0
    new-instance p0, Ljava/lang/NullPointerException;

    .line 7
    .line 8
    const-string p1, "Null name"

    .line 9
    .line 10
    invoke-direct {p0, p1}, Ljava/lang/NullPointerException;-><init>(Ljava/lang/String;)V

    .line 11
    .line 12
    .line 13
    throw p0
.end method

.method public final m(Ljava/lang/String;)V
    .locals 0

    .line 1
    if-eqz p1, :cond_0

    .line 2
    .line 3
    iput-object p1, p0, Luln;->d:Ljava/lang/String;

    .line 4
    .line 5
    return-void

    .line 6
    :cond_0
    new-instance p0, Ljava/lang/NullPointerException;

    .line 7
    .line 8
    const-string p1, "Null namespace"

    .line 9
    .line 10
    invoke-direct {p0, p1}, Ljava/lang/NullPointerException;-><init>(Ljava/lang/String;)V

    .line 11
    .line 12
    .line 13
    throw p0
.end method

.method public final n(J)V
    .locals 0

    .line 1
    iput-wide p1, p0, Luln;->e:J

    .line 2
    .line 3
    iget-byte p1, p0, Luln;->q:B

    .line 4
    .line 5
    or-int/lit8 p1, p1, 0x1

    .line 6
    .line 7
    int-to-byte p1, p1

    .line 8
    iput-byte p1, p0, Luln;->q:B

    .line 9
    .line 10
    return-void
.end method

.method public final o(Z)V
    .locals 0

    .line 1
    iput-boolean p1, p0, Luln;->m:Z

    .line 2
    .line 3
    iget-byte p1, p0, Luln;->q:B

    .line 4
    .line 5
    or-int/lit8 p1, p1, 0x10

    .line 6
    .line 7
    int-to-byte p1, p1

    .line 8
    iput-byte p1, p0, Luln;->q:B

    .line 9
    .line 10
    return-void
.end method
