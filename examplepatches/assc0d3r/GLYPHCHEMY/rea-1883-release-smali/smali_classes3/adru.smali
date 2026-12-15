.class public final Ladru;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field private static final k:Ljava/lang/String;

.field private static final l:Ljava/lang/String;


# instance fields
.field public final a:Ladss;

.field public final b:Ladsq;

.field public final c:Ljava/lang/String;

.field public final d:Ladsx;

.field public final e:I

.field public final f:Ljava/lang/String;

.field public final g:Ladsq;

.field public final h:Ladsp;

.field public final i:J

.field public final j:J


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    sget-object v0, Ladxs;->c:Ladxs;

    .line 2
    .line 3
    const-string v0, "OkHttp-Sent-Millis"

    .line 4
    .line 5
    sput-object v0, Ladru;->k:Ljava/lang/String;

    .line 6
    .line 7
    sget-object v0, Ladxs;->c:Ladxs;

    .line 8
    .line 9
    const-string v0, "OkHttp-Received-Millis"

    .line 10
    .line 11
    sput-object v0, Ladru;->l:Ljava/lang/String;

    .line 12
    .line 13
    return-void
.end method

.method public constructor <init>(Ladtd;)V
    .locals 7

    .line 317
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iget-object v0, p1, Ladtd;->a:Ladsz;

    iget-object v0, v0, Ladsz;->a:Ladss;

    iput-object v0, p0, Ladru;->a:Ladss;

    sget v0, Ladrx;->d:I

    iget-object v0, p1, Ladtd;->i:Ladtd;

    .line 318
    invoke-static {v0}, Lacyo;->c(Ljava/lang/Object;)V

    iget-object v0, v0, Ladtd;->a:Ladsz;

    iget-object v0, v0, Ladsz;->c:Ladsq;

    iget-object v1, p1, Ladtd;->f:Ladsq;

    .line 319
    invoke-static {v1}, Lzzj;->e(Ladsq;)Ljava/util/Set;

    move-result-object v1

    .line 320
    invoke-interface {v1}, Ljava/util/Set;->isEmpty()Z

    move-result v2

    if-eqz v2, :cond_0

    sget-object v0, Ladsq;->a:Ladsq;

    goto :goto_1

    :cond_0
    new-instance v2, Lzxb;

    const/4 v3, 0x0

    .line 321
    invoke-direct {v2, v3, v3}, Lzxb;-><init>([B[B)V

    .line 322
    invoke-virtual {v0}, Ladsq;->a()I

    move-result v3

    const/4 v4, 0x0

    :goto_0
    if-ge v4, v3, :cond_2

    .line 323
    invoke-static {v0, v4}, Ladcl;->C(Ladsq;I)Ljava/lang/String;

    move-result-object v5

    .line 324
    invoke-interface {v1, v5}, Ljava/util/Set;->contains(Ljava/lang/Object;)Z

    move-result v6

    if-eqz v6, :cond_1

    .line 325
    invoke-static {v0, v4}, Ladcl;->D(Ladsq;I)Ljava/lang/String;

    move-result-object v6

    .line 326
    invoke-virtual {v2, v5, v6}, Lzxb;->L(Ljava/lang/String;Ljava/lang/String;)V

    :cond_1
    add-int/lit8 v4, v4, 0x1

    goto :goto_0

    .line 327
    :cond_2
    invoke-static {v2}, Ladcl;->I(Lzxb;)Ladsq;

    move-result-object v0

    .line 328
    :goto_1
    iput-object v0, p0, Ladru;->b:Ladsq;

    iget-object v0, p1, Ladtd;->a:Ladsz;

    iget-object v0, v0, Ladsz;->b:Ljava/lang/String;

    iput-object v0, p0, Ladru;->c:Ljava/lang/String;

    iget-object v0, p1, Ladtd;->b:Ladsx;

    iput-object v0, p0, Ladru;->d:Ladsx;

    iget v0, p1, Ladtd;->d:I

    iput v0, p0, Ladru;->e:I

    iget-object v0, p1, Ladtd;->c:Ljava/lang/String;

    iput-object v0, p0, Ladru;->f:Ljava/lang/String;

    iget-object v0, p1, Ladtd;->f:Ladsq;

    iput-object v0, p0, Ladru;->g:Ladsq;

    iget-object v0, p1, Ladtd;->e:Ladsp;

    iput-object v0, p0, Ladru;->h:Ladsp;

    iget-wide v0, p1, Ladtd;->l:J

    iput-wide v0, p0, Ladru;->i:J

    iget-wide v0, p1, Ladtd;->m:J

    iput-wide v0, p0, Ladru;->j:J

    return-void
.end method

.method public constructor <init>(Laeao;)V
    .locals 11

    .line 1
    const-string v0, "rawSource"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 7
    .line 8
    .line 9
    :try_start_0
    invoke-static {p1}, Laegz;->o(Laeao;)Ladzi;

    .line 10
    .line 11
    .line 12
    move-result-object v0

    .line 13
    move-object v1, v0

    .line 14
    check-cast v1, Laeai;

    .line 15
    .line 16
    const-wide v2, 0x7fffffffffffffffL

    .line 17
    .line 18
    .line 19
    .line 20
    .line 21
    invoke-virtual {v1, v2, v3}, Laeai;->r(J)Ljava/lang/String;

    .line 22
    .line 23
    .line 24
    move-result-object v1
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 25
    const/4 v4, 0x0

    .line 26
    :try_start_1
    invoke-static {v1}, Laeib;->h(Ljava/lang/String;)Ladss;

    .line 27
    .line 28
    .line 29
    move-result-object v5
    :try_end_1
    .catch Ljava/lang/IllegalArgumentException; {:try_start_1 .. :try_end_1} :catch_0
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 30
    goto :goto_0

    .line 31
    :catch_0
    move-object v5, v4

    .line 32
    :goto_0
    if-eqz v5, :cond_7

    .line 33
    .line 34
    :try_start_2
    iput-object v5, p0, Ladru;->a:Ladss;

    .line 35
    .line 36
    move-object v1, v0

    .line 37
    check-cast v1, Laeai;

    .line 38
    .line 39
    invoke-virtual {v1, v2, v3}, Laeai;->r(J)Ljava/lang/String;

    .line 40
    .line 41
    .line 42
    move-result-object v1

    .line 43
    iput-object v1, p0, Ladru;->c:Ljava/lang/String;

    .line 44
    .line 45
    new-instance v1, Lzxb;

    .line 46
    .line 47
    invoke-direct {v1, v4, v4}, Lzxb;-><init>([B[B)V

    .line 48
    .line 49
    .line 50
    sget v5, Ladrx;->d:I

    .line 51
    .line 52
    invoke-static {v0}, Lzzj;->d(Ladzi;)I

    .line 53
    .line 54
    .line 55
    move-result v5

    .line 56
    const/4 v6, 0x0

    .line 57
    move v7, v6

    .line 58
    :goto_1
    if-ge v7, v5, :cond_0

    .line 59
    .line 60
    move-object v8, v0

    .line 61
    check-cast v8, Laeai;

    .line 62
    .line 63
    invoke-virtual {v8, v2, v3}, Laeai;->r(J)Ljava/lang/String;

    .line 64
    .line 65
    .line 66
    move-result-object v8

    .line 67
    invoke-virtual {v1, v8}, Lzxb;->I(Ljava/lang/String;)V

    .line 68
    .line 69
    .line 70
    add-int/lit8 v7, v7, 0x1

    .line 71
    .line 72
    goto :goto_1

    .line 73
    :cond_0
    invoke-static {v1}, Ladcl;->I(Lzxb;)Ladsq;

    .line 74
    .line 75
    .line 76
    move-result-object v1

    .line 77
    iput-object v1, p0, Ladru;->b:Ladsq;

    .line 78
    .line 79
    move-object v1, v0

    .line 80
    check-cast v1, Laeai;

    .line 81
    .line 82
    invoke-virtual {v1, v2, v3}, Laeai;->r(J)Ljava/lang/String;

    .line 83
    .line 84
    .line 85
    move-result-object v1

    .line 86
    invoke-static {v1}, Ladcl;->v(Ljava/lang/String;)Ladvx;

    .line 87
    .line 88
    .line 89
    move-result-object v1

    .line 90
    iget-object v5, v1, Ladvx;->a:Ladsx;

    .line 91
    .line 92
    iput-object v5, p0, Ladru;->d:Ladsx;

    .line 93
    .line 94
    iget v5, v1, Ladvx;->b:I

    .line 95
    .line 96
    iput v5, p0, Ladru;->e:I

    .line 97
    .line 98
    iget-object v1, v1, Ladvx;->c:Ljava/lang/String;

    .line 99
    .line 100
    iput-object v1, p0, Ladru;->f:Ljava/lang/String;

    .line 101
    .line 102
    new-instance v1, Lzxb;

    .line 103
    .line 104
    invoke-direct {v1, v4, v4}, Lzxb;-><init>([B[B)V

    .line 105
    .line 106
    .line 107
    invoke-static {v0}, Lzzj;->d(Ladzi;)I

    .line 108
    .line 109
    .line 110
    move-result v5

    .line 111
    :goto_2
    if-ge v6, v5, :cond_1

    .line 112
    .line 113
    move-object v7, v0

    .line 114
    check-cast v7, Laeai;

    .line 115
    .line 116
    invoke-virtual {v7, v2, v3}, Laeai;->r(J)Ljava/lang/String;

    .line 117
    .line 118
    .line 119
    move-result-object v7

    .line 120
    invoke-virtual {v1, v7}, Lzxb;->I(Ljava/lang/String;)V

    .line 121
    .line 122
    .line 123
    add-int/lit8 v6, v6, 0x1

    .line 124
    .line 125
    goto :goto_2

    .line 126
    :cond_1
    sget-object v5, Ladru;->k:Ljava/lang/String;

    .line 127
    .line 128
    invoke-virtual {v1, v5}, Lzxb;->H(Ljava/lang/String;)Ljava/lang/String;

    .line 129
    .line 130
    .line 131
    move-result-object v6

    .line 132
    sget-object v7, Ladru;->l:Ljava/lang/String;

    .line 133
    .line 134
    invoke-virtual {v1, v7}, Lzxb;->H(Ljava/lang/String;)Ljava/lang/String;

    .line 135
    .line 136
    .line 137
    move-result-object v8

    .line 138
    invoke-virtual {v1, v5}, Lzxb;->M(Ljava/lang/String;)V

    .line 139
    .line 140
    .line 141
    invoke-virtual {v1, v7}, Lzxb;->M(Ljava/lang/String;)V

    .line 142
    .line 143
    .line 144
    const-wide/16 v9, 0x0

    .line 145
    .line 146
    if-eqz v6, :cond_2

    .line 147
    .line 148
    invoke-static {v6}, Ljava/lang/Long;->parseLong(Ljava/lang/String;)J

    .line 149
    .line 150
    .line 151
    move-result-wide v5

    .line 152
    goto :goto_3

    .line 153
    :cond_2
    move-wide v5, v9

    .line 154
    :goto_3
    iput-wide v5, p0, Ladru;->i:J

    .line 155
    .line 156
    if-eqz v8, :cond_3

    .line 157
    .line 158
    invoke-static {v8}, Ljava/lang/Long;->parseLong(Ljava/lang/String;)J

    .line 159
    .line 160
    .line 161
    move-result-wide v9

    .line 162
    :cond_3
    iput-wide v9, p0, Ladru;->j:J

    .line 163
    .line 164
    invoke-static {v1}, Ladcl;->I(Lzxb;)Ladsq;

    .line 165
    .line 166
    .line 167
    move-result-object v1

    .line 168
    iput-object v1, p0, Ladru;->g:Ladsq;

    .line 169
    .line 170
    iget-object v1, p0, Ladru;->a:Ladss;

    .line 171
    .line 172
    invoke-virtual {v1}, Ladss;->j()Z

    .line 173
    .line 174
    .line 175
    move-result v1

    .line 176
    if-eqz v1, :cond_6

    .line 177
    .line 178
    move-object v1, v0

    .line 179
    check-cast v1, Laeai;

    .line 180
    .line 181
    invoke-virtual {v1, v2, v3}, Laeai;->r(J)Ljava/lang/String;

    .line 182
    .line 183
    .line 184
    move-result-object v1

    .line 185
    invoke-interface {v1}, Ljava/lang/CharSequence;->length()I

    .line 186
    .line 187
    .line 188
    move-result v5

    .line 189
    if-gtz v5, :cond_5

    .line 190
    .line 191
    move-object v1, v0

    .line 192
    check-cast v1, Laeai;

    .line 193
    .line 194
    invoke-virtual {v1, v2, v3}, Laeai;->r(J)Ljava/lang/String;

    .line 195
    .line 196
    .line 197
    move-result-object v1

    .line 198
    sget-object v5, Ladse;->t:Laegz;

    .line 199
    .line 200
    invoke-virtual {v5, v1}, Laegz;->q(Ljava/lang/String;)Ladse;

    .line 201
    .line 202
    .line 203
    move-result-object v1

    .line 204
    invoke-static {v0}, Ladru;->b(Ladzi;)Ljava/util/List;

    .line 205
    .line 206
    .line 207
    move-result-object v5

    .line 208
    invoke-static {v0}, Ladru;->b(Ladzi;)Ljava/util/List;

    .line 209
    .line 210
    .line 211
    move-result-object v6

    .line 212
    invoke-interface {v0}, Ladzi;->C()Z

    .line 213
    .line 214
    .line 215
    move-result v7

    .line 216
    if-nez v7, :cond_4

    .line 217
    .line 218
    sget-object v7, Ladth;->a:Ladth;

    .line 219
    .line 220
    check-cast v0, Laeai;

    .line 221
    .line 222
    invoke-virtual {v0, v2, v3}, Laeai;->r(J)Ljava/lang/String;

    .line 223
    .line 224
    .line 225
    move-result-object v0

    .line 226
    invoke-static {v0}, Laeib;->e(Ljava/lang/String;)Ladth;

    .line 227
    .line 228
    .line 229
    move-result-object v0

    .line 230
    goto :goto_4

    .line 231
    :cond_4
    sget-object v0, Ladth;->e:Ladth;

    .line 232
    .line 233
    :goto_4
    invoke-static {v5}, Ladtq;->f(Ljava/util/List;)Ljava/util/List;

    .line 234
    .line 235
    .line 236
    move-result-object v2

    .line 237
    new-instance v3, Ladsp;

    .line 238
    .line 239
    invoke-static {v6}, Ladtq;->f(Ljava/util/List;)Ljava/util/List;

    .line 240
    .line 241
    .line 242
    move-result-object v5

    .line 243
    new-instance v6, Ltfl;

    .line 244
    .line 245
    const/16 v7, 0x9

    .line 246
    .line 247
    invoke-direct {v6, v2, v7}, Ltfl;-><init>(Ljava/lang/Object;I)V

    .line 248
    .line 249
    .line 250
    invoke-direct {v3, v0, v1, v5, v6}, Ladsp;-><init>(Ladth;Ladse;Ljava/util/List;Lacxh;)V

    .line 251
    .line 252
    .line 253
    iput-object v3, p0, Ladru;->h:Ladsp;

    .line 254
    .line 255
    goto :goto_5

    .line 256
    :cond_5
    new-instance p0, Ljava/io/IOException;

    .line 257
    .line 258
    new-instance v0, Ljava/lang/StringBuilder;

    .line 259
    .line 260
    invoke-direct {v0}, Ljava/lang/StringBuilder;-><init>()V

    .line 261
    .line 262
    .line 263
    const-string v2, "expected \"\" but was \""

    .line 264
    .line 265
    invoke-virtual {v0, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 266
    .line 267
    .line 268
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 269
    .line 270
    .line 271
    const/16 v1, 0x22

    .line 272
    .line 273
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 274
    .line 275
    .line 276
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 277
    .line 278
    .line 279
    move-result-object v0

    .line 280
    invoke-direct {p0, v0}, Ljava/io/IOException;-><init>(Ljava/lang/String;)V

    .line 281
    .line 282
    .line 283
    throw p0

    .line 284
    :cond_6
    iput-object v4, p0, Ladru;->h:Ladsp;
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 285
    .line 286
    :goto_5
    invoke-static {p1, v4}, Lzws;->x(Ljava/io/Closeable;Ljava/lang/Throwable;)V

    .line 287
    .line 288
    .line 289
    return-void

    .line 290
    :cond_7
    :try_start_3
    new-instance p0, Ljava/io/IOException;

    .line 291
    .line 292
    const-string v0, "Cache corruption for "

    .line 293
    .line 294
    invoke-static {v1, v0}, La;->cn(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 295
    .line 296
    .line 297
    move-result-object v0

    .line 298
    invoke-direct {p0, v0}, Ljava/io/IOException;-><init>(Ljava/lang/String;)V

    .line 299
    .line 300
    .line 301
    sget-object v0, Ladxs;->c:Ladxs;

    .line 302
    .line 303
    const-string v1, "cache corruption"

    .line 304
    .line 305
    const/4 v2, 0x5

    .line 306
    invoke-virtual {v0, v1, v2, p0}, Ladxs;->h(Ljava/lang/String;ILjava/lang/Throwable;)V

    .line 307
    .line 308
    .line 309
    throw p0
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_0

    .line 310
    :catchall_0
    move-exception p0

    .line 311
    :try_start_4
    throw p0
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_1

    .line 312
    :catchall_1
    move-exception v0

    .line 313
    invoke-static {p1, p0}, Lzws;->x(Ljava/io/Closeable;Ljava/lang/Throwable;)V

    .line 314
    .line 315
    .line 316
    throw v0
.end method

.method private static final b(Ladzi;)Ljava/util/List;
    .locals 21

    .line 1
    sget v0, Ladrx;->d:I

    .line 2
    .line 3
    invoke-static/range {p0 .. p0}, Lzzj;->d(Ladzi;)I

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    :try_start_0
    const-string v1, "X.509"

    .line 8
    .line 9
    invoke-static {v1}, Ljava/security/cert/CertificateFactory;->getInstance(Ljava/lang/String;)Ljava/security/cert/CertificateFactory;

    .line 10
    .line 11
    .line 12
    move-result-object v1

    .line 13
    new-instance v2, Ljava/util/ArrayList;

    .line 14
    .line 15
    invoke-direct {v2, v0}, Ljava/util/ArrayList;-><init>(I)V

    .line 16
    .line 17
    .line 18
    const/4 v4, 0x0

    .line 19
    :goto_0
    if-ge v4, v0, :cond_f

    .line 20
    .line 21
    move-object/from16 v5, p0

    .line 22
    .line 23
    check-cast v5, Laeai;

    .line 24
    .line 25
    const-wide v6, 0x7fffffffffffffffL

    .line 26
    .line 27
    .line 28
    .line 29
    .line 30
    invoke-virtual {v5, v6, v7}, Laeai;->r(J)Ljava/lang/String;

    .line 31
    .line 32
    .line 33
    move-result-object v5

    .line 34
    new-instance v6, Ladzg;

    .line 35
    .line 36
    invoke-direct {v6}, Ljava/lang/Object;-><init>()V

    .line 37
    .line 38
    .line 39
    sget-object v7, Ladzj;->a:Ladzj;

    .line 40
    .line 41
    sget-object v7, Ladyz;->a:[B

    .line 42
    .line 43
    invoke-virtual {v5}, Ljava/lang/String;->length()I

    .line 44
    .line 45
    .line 46
    move-result v7

    .line 47
    :goto_1
    const/16 v8, 0x9

    .line 48
    .line 49
    const/16 v9, 0x20

    .line 50
    .line 51
    const/16 v10, 0xd

    .line 52
    .line 53
    const/16 v11, 0xa

    .line 54
    .line 55
    if-lez v7, :cond_1

    .line 56
    .line 57
    add-int/lit8 v12, v7, -0x1

    .line 58
    .line 59
    invoke-virtual {v5, v12}, Ljava/lang/String;->charAt(I)C

    .line 60
    .line 61
    .line 62
    move-result v13

    .line 63
    const/16 v14, 0x3d

    .line 64
    .line 65
    if-eq v13, v14, :cond_0

    .line 66
    .line 67
    if-eq v13, v11, :cond_0

    .line 68
    .line 69
    if-eq v13, v10, :cond_0

    .line 70
    .line 71
    if-eq v13, v9, :cond_0

    .line 72
    .line 73
    if-ne v13, v8, :cond_1

    .line 74
    .line 75
    :cond_0
    move v7, v12

    .line 76
    goto :goto_1

    .line 77
    :cond_1
    int-to-long v12, v7

    .line 78
    const-wide/16 v14, 0x6

    .line 79
    .line 80
    mul-long/2addr v12, v14

    .line 81
    const/4 v14, 0x3

    .line 82
    shr-long/2addr v12, v14

    .line 83
    long-to-int v12, v12

    .line 84
    new-array v13, v12, [B

    .line 85
    .line 86
    const/4 v15, 0x0

    .line 87
    const/16 v16, 0x0

    .line 88
    .line 89
    const/16 v17, 0x0

    .line 90
    .line 91
    const/16 v18, 0x0

    .line 92
    .line 93
    :goto_2
    const/16 v19, 0x0

    .line 94
    .line 95
    if-ge v15, v7, :cond_8

    .line 96
    .line 97
    invoke-virtual {v5, v15}, Ljava/lang/String;->charAt(I)C

    .line 98
    .line 99
    .line 100
    move-result v3

    .line 101
    const/16 v14, 0x41

    .line 102
    .line 103
    if-lt v3, v14, :cond_2

    .line 104
    .line 105
    const/16 v14, 0x5b

    .line 106
    .line 107
    if-ge v3, v14, :cond_2

    .line 108
    .line 109
    add-int/lit8 v3, v3, -0x41

    .line 110
    .line 111
    goto :goto_3

    .line 112
    :cond_2
    const/16 v14, 0x61

    .line 113
    .line 114
    if-lt v3, v14, :cond_3

    .line 115
    .line 116
    const/16 v14, 0x7b

    .line 117
    .line 118
    if-ge v3, v14, :cond_3

    .line 119
    .line 120
    add-int/lit8 v3, v3, -0x47

    .line 121
    .line 122
    goto :goto_3

    .line 123
    :cond_3
    const/16 v14, 0x30

    .line 124
    .line 125
    if-lt v3, v14, :cond_4

    .line 126
    .line 127
    const/16 v14, 0x3a

    .line 128
    .line 129
    if-ge v3, v14, :cond_4

    .line 130
    .line 131
    add-int/lit8 v3, v3, 0x4

    .line 132
    .line 133
    goto :goto_3

    .line 134
    :cond_4
    const/16 v14, 0x2b

    .line 135
    .line 136
    const/16 v20, 0x3e

    .line 137
    .line 138
    if-eq v3, v14, :cond_5

    .line 139
    .line 140
    const/16 v14, 0x2d

    .line 141
    .line 142
    if-eq v3, v14, :cond_5

    .line 143
    .line 144
    const/16 v14, 0x2f

    .line 145
    .line 146
    const/16 v20, 0x3f

    .line 147
    .line 148
    if-eq v3, v14, :cond_5

    .line 149
    .line 150
    const/16 v14, 0x5f

    .line 151
    .line 152
    if-eq v3, v14, :cond_5

    .line 153
    .line 154
    if-eq v3, v11, :cond_7

    .line 155
    .line 156
    if-eq v3, v10, :cond_7

    .line 157
    .line 158
    if-eq v3, v9, :cond_7

    .line 159
    .line 160
    if-eq v3, v8, :cond_7

    .line 161
    .line 162
    goto :goto_5

    .line 163
    :cond_5
    move/from16 v3, v20

    .line 164
    .line 165
    :goto_3
    shl-int/lit8 v18, v18, 0x6

    .line 166
    .line 167
    add-int/lit8 v16, v16, 0x1

    .line 168
    .line 169
    rem-int/lit8 v14, v16, 0x4

    .line 170
    .line 171
    or-int v3, v18, v3

    .line 172
    .line 173
    if-nez v14, :cond_6

    .line 174
    .line 175
    add-int/lit8 v14, v17, 0x1

    .line 176
    .line 177
    shr-int/lit8 v8, v3, 0x10

    .line 178
    .line 179
    int-to-byte v8, v8

    .line 180
    aput-byte v8, v13, v17

    .line 181
    .line 182
    add-int/lit8 v8, v17, 0x2

    .line 183
    .line 184
    shr-int/lit8 v9, v3, 0x8

    .line 185
    .line 186
    int-to-byte v9, v9

    .line 187
    aput-byte v9, v13, v14

    .line 188
    .line 189
    add-int/lit8 v17, v17, 0x3

    .line 190
    .line 191
    int-to-byte v9, v3

    .line 192
    aput-byte v9, v13, v8

    .line 193
    .line 194
    :cond_6
    move/from16 v18, v3

    .line 195
    .line 196
    :cond_7
    add-int/lit8 v15, v15, 0x1

    .line 197
    .line 198
    const/16 v8, 0x9

    .line 199
    .line 200
    const/16 v9, 0x20

    .line 201
    .line 202
    goto :goto_2

    .line 203
    :cond_8
    rem-int/lit8 v3, v16, 0x4

    .line 204
    .line 205
    const/4 v5, 0x1

    .line 206
    if-eq v3, v5, :cond_b

    .line 207
    .line 208
    const/4 v5, 0x2

    .line 209
    if-eq v3, v5, :cond_a

    .line 210
    .line 211
    const/4 v5, 0x3

    .line 212
    if-ne v3, v5, :cond_9

    .line 213
    .line 214
    add-int/lit8 v3, v17, 0x1

    .line 215
    .line 216
    shl-int/lit8 v18, v18, 0x6

    .line 217
    .line 218
    shr-int/lit8 v5, v18, 0x10

    .line 219
    .line 220
    int-to-byte v5, v5

    .line 221
    aput-byte v5, v13, v17

    .line 222
    .line 223
    add-int/lit8 v17, v17, 0x2

    .line 224
    .line 225
    shr-int/lit8 v5, v18, 0x8

    .line 226
    .line 227
    int-to-byte v5, v5

    .line 228
    aput-byte v5, v13, v3

    .line 229
    .line 230
    :cond_9
    move/from16 v3, v17

    .line 231
    .line 232
    goto :goto_4

    .line 233
    :cond_a
    add-int/lit8 v3, v17, 0x1

    .line 234
    .line 235
    shl-int/lit8 v18, v18, 0xc

    .line 236
    .line 237
    shr-int/lit8 v5, v18, 0x10

    .line 238
    .line 239
    int-to-byte v5, v5

    .line 240
    aput-byte v5, v13, v17

    .line 241
    .line 242
    :goto_4
    if-eq v3, v12, :cond_c

    .line 243
    .line 244
    invoke-static {v13, v3}, Ljava/util/Arrays;->copyOf([BI)[B

    .line 245
    .line 246
    .line 247
    move-result-object v13

    .line 248
    const-string v3, "copyOf(...)"

    .line 249
    .line 250
    invoke-static {v13, v3}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 251
    .line 252
    .line 253
    goto :goto_6

    .line 254
    :cond_b
    :goto_5
    move-object/from16 v13, v19

    .line 255
    .line 256
    :cond_c
    :goto_6
    if-eqz v13, :cond_d

    .line 257
    .line 258
    new-instance v3, Ladzj;

    .line 259
    .line 260
    invoke-direct {v3, v13}, Ladzj;-><init>([B)V

    .line 261
    .line 262
    .line 263
    goto :goto_7

    .line 264
    :cond_d
    move-object/from16 v3, v19

    .line 265
    .line 266
    :goto_7
    if-eqz v3, :cond_e

    .line 267
    .line 268
    invoke-virtual {v6, v3}, Ladzg;->J(Ladzj;)V

    .line 269
    .line 270
    .line 271
    new-instance v3, Ladzf;

    .line 272
    .line 273
    invoke-direct {v3, v6}, Ladzf;-><init>(Ladzg;)V

    .line 274
    .line 275
    .line 276
    invoke-virtual {v1, v3}, Ljava/security/cert/CertificateFactory;->generateCertificate(Ljava/io/InputStream;)Ljava/security/cert/Certificate;

    .line 277
    .line 278
    .line 279
    move-result-object v3

    .line 280
    invoke-virtual {v2, v3}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 281
    .line 282
    .line 283
    add-int/lit8 v4, v4, 0x1

    .line 284
    .line 285
    goto/16 :goto_0

    .line 286
    .line 287
    :cond_e
    new-instance v0, Ljava/io/IOException;

    .line 288
    .line 289
    const-string v1, "Corrupt certificate in cache entry"

    .line 290
    .line 291
    invoke-direct {v0, v1}, Ljava/io/IOException;-><init>(Ljava/lang/String;)V

    .line 292
    .line 293
    .line 294
    throw v0
    :try_end_0
    .catch Ljava/security/cert/CertificateException; {:try_start_0 .. :try_end_0} :catch_0

    .line 295
    :cond_f
    return-object v2

    .line 296
    :catch_0
    move-exception v0

    .line 297
    new-instance v1, Ljava/io/IOException;

    .line 298
    .line 299
    invoke-virtual {v0}, Ljava/security/cert/CertificateException;->getMessage()Ljava/lang/String;

    .line 300
    .line 301
    .line 302
    move-result-object v0

    .line 303
    invoke-direct {v1, v0}, Ljava/io/IOException;-><init>(Ljava/lang/String;)V

    .line 304
    .line 305
    .line 306
    throw v1
.end method

.method private static final c(Ladzh;Ljava/util/List;)V
    .locals 3

    .line 1
    :try_start_0
    invoke-interface {p1}, Ljava/util/List;->size()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    int-to-long v0, v0

    .line 6
    invoke-interface {p0, v0, v1}, Ladzh;->Z(J)V

    .line 7
    .line 8
    .line 9
    const/16 v0, 0xa

    .line 10
    .line 11
    invoke-interface {p0, v0}, Ladzh;->X(I)V

    .line 12
    .line 13
    .line 14
    invoke-interface {p1}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 15
    .line 16
    .line 17
    move-result-object p1

    .line 18
    :goto_0
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 19
    .line 20
    .line 21
    move-result v1

    .line 22
    if-eqz v1, :cond_0

    .line 23
    .line 24
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 25
    .line 26
    .line 27
    move-result-object v1

    .line 28
    check-cast v1, Ljava/security/cert/Certificate;

    .line 29
    .line 30
    invoke-virtual {v1}, Ljava/security/cert/Certificate;->getEncoded()[B

    .line 31
    .line 32
    .line 33
    move-result-object v1

    .line 34
    sget-object v2, Ladzj;->a:Ladzj;

    .line 35
    .line 36
    invoke-static {v1}, Lacyo;->c(Ljava/lang/Object;)V

    .line 37
    .line 38
    .line 39
    invoke-static {v1}, Ladzx;->h([B)Ladzj;

    .line 40
    .line 41
    .line 42
    move-result-object v1

    .line 43
    invoke-virtual {v1}, Ladzj;->q()Ljava/lang/String;

    .line 44
    .line 45
    .line 46
    move-result-object v1

    .line 47
    invoke-interface {p0, v1}, Ladzh;->aa(Ljava/lang/String;)V

    .line 48
    .line 49
    .line 50
    invoke-interface {p0, v0}, Ladzh;->X(I)V
    :try_end_0
    .catch Ljava/security/cert/CertificateEncodingException; {:try_start_0 .. :try_end_0} :catch_0

    .line 51
    .line 52
    .line 53
    goto :goto_0

    .line 54
    :cond_0
    return-void

    .line 55
    :catch_0
    move-exception p0

    .line 56
    new-instance p1, Ljava/io/IOException;

    .line 57
    .line 58
    invoke-virtual {p0}, Ljava/security/cert/CertificateEncodingException;->getMessage()Ljava/lang/String;

    .line 59
    .line 60
    .line 61
    move-result-object p0

    .line 62
    invoke-direct {p1, p0}, Ljava/io/IOException;-><init>(Ljava/lang/String;)V

    .line 63
    .line 64
    .line 65
    throw p1
.end method


# virtual methods
.method public final a(Ladtu;)V
    .locals 8

    .line 1
    const/4 v0, 0x0

    .line 2
    invoke-virtual {p1, v0}, Ladtu;->a(I)Laeam;

    .line 3
    .line 4
    .line 5
    move-result-object p1

    .line 6
    invoke-static {p1}, Laegz;->n(Laeam;)Ladzh;

    .line 7
    .line 8
    .line 9
    move-result-object p1

    .line 10
    :try_start_0
    iget-object v1, p0, Ladru;->a:Ladss;

    .line 11
    .line 12
    iget-object v2, v1, Ladss;->e:Ljava/lang/String;

    .line 13
    .line 14
    invoke-interface {p1, v2}, Ladzh;->aa(Ljava/lang/String;)V

    .line 15
    .line 16
    .line 17
    const/16 v2, 0xa

    .line 18
    .line 19
    invoke-interface {p1, v2}, Ladzh;->X(I)V

    .line 20
    .line 21
    .line 22
    iget-object v3, p0, Ladru;->c:Ljava/lang/String;

    .line 23
    .line 24
    invoke-interface {p1, v3}, Ladzh;->aa(Ljava/lang/String;)V

    .line 25
    .line 26
    .line 27
    invoke-interface {p1, v2}, Ladzh;->X(I)V

    .line 28
    .line 29
    .line 30
    iget-object v3, p0, Ladru;->b:Ladsq;

    .line 31
    .line 32
    invoke-virtual {v3}, Ladsq;->a()I

    .line 33
    .line 34
    .line 35
    move-result v4

    .line 36
    int-to-long v4, v4

    .line 37
    invoke-interface {p1, v4, v5}, Ladzh;->Z(J)V

    .line 38
    .line 39
    .line 40
    invoke-interface {p1, v2}, Ladzh;->X(I)V

    .line 41
    .line 42
    .line 43
    invoke-virtual {v3}, Ladsq;->a()I

    .line 44
    .line 45
    .line 46
    move-result v4
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 47
    move v5, v0

    .line 48
    :goto_0
    const-string v6, ": "

    .line 49
    .line 50
    if-ge v5, v4, :cond_0

    .line 51
    .line 52
    :try_start_1
    invoke-static {v3, v5}, Ladcl;->C(Ladsq;I)Ljava/lang/String;

    .line 53
    .line 54
    .line 55
    move-result-object v7

    .line 56
    invoke-interface {p1, v7}, Ladzh;->aa(Ljava/lang/String;)V

    .line 57
    .line 58
    .line 59
    invoke-interface {p1, v6}, Ladzh;->aa(Ljava/lang/String;)V

    .line 60
    .line 61
    .line 62
    invoke-static {v3, v5}, Ladcl;->D(Ladsq;I)Ljava/lang/String;

    .line 63
    .line 64
    .line 65
    move-result-object v6

    .line 66
    invoke-interface {p1, v6}, Ladzh;->aa(Ljava/lang/String;)V

    .line 67
    .line 68
    .line 69
    invoke-interface {p1, v2}, Ladzh;->X(I)V

    .line 70
    .line 71
    .line 72
    add-int/lit8 v5, v5, 0x1

    .line 73
    .line 74
    goto :goto_0

    .line 75
    :cond_0
    new-instance v3, Ladvx;

    .line 76
    .line 77
    iget-object v4, p0, Ladru;->d:Ladsx;

    .line 78
    .line 79
    iget v5, p0, Ladru;->e:I

    .line 80
    .line 81
    iget-object v7, p0, Ladru;->f:Ljava/lang/String;

    .line 82
    .line 83
    invoke-direct {v3, v4, v5, v7}, Ladvx;-><init>(Ladsx;ILjava/lang/String;)V

    .line 84
    .line 85
    .line 86
    invoke-virtual {v3}, Ladvx;->toString()Ljava/lang/String;

    .line 87
    .line 88
    .line 89
    move-result-object v3

    .line 90
    invoke-interface {p1, v3}, Ladzh;->aa(Ljava/lang/String;)V

    .line 91
    .line 92
    .line 93
    invoke-interface {p1, v2}, Ladzh;->X(I)V

    .line 94
    .line 95
    .line 96
    iget-object v3, p0, Ladru;->g:Ladsq;

    .line 97
    .line 98
    invoke-virtual {v3}, Ladsq;->a()I

    .line 99
    .line 100
    .line 101
    move-result v4

    .line 102
    add-int/lit8 v4, v4, 0x2

    .line 103
    .line 104
    int-to-long v4, v4

    .line 105
    invoke-interface {p1, v4, v5}, Ladzh;->Z(J)V

    .line 106
    .line 107
    .line 108
    invoke-interface {p1, v2}, Ladzh;->X(I)V

    .line 109
    .line 110
    .line 111
    invoke-virtual {v3}, Ladsq;->a()I

    .line 112
    .line 113
    .line 114
    move-result v4

    .line 115
    :goto_1
    if-ge v0, v4, :cond_1

    .line 116
    .line 117
    invoke-static {v3, v0}, Ladcl;->C(Ladsq;I)Ljava/lang/String;

    .line 118
    .line 119
    .line 120
    move-result-object v5

    .line 121
    invoke-interface {p1, v5}, Ladzh;->aa(Ljava/lang/String;)V

    .line 122
    .line 123
    .line 124
    invoke-interface {p1, v6}, Ladzh;->aa(Ljava/lang/String;)V

    .line 125
    .line 126
    .line 127
    invoke-static {v3, v0}, Ladcl;->D(Ladsq;I)Ljava/lang/String;

    .line 128
    .line 129
    .line 130
    move-result-object v5

    .line 131
    invoke-interface {p1, v5}, Ladzh;->aa(Ljava/lang/String;)V

    .line 132
    .line 133
    .line 134
    invoke-interface {p1, v2}, Ladzh;->X(I)V

    .line 135
    .line 136
    .line 137
    add-int/lit8 v0, v0, 0x1

    .line 138
    .line 139
    goto :goto_1

    .line 140
    :cond_1
    sget-object v0, Ladru;->k:Ljava/lang/String;

    .line 141
    .line 142
    invoke-interface {p1, v0}, Ladzh;->aa(Ljava/lang/String;)V

    .line 143
    .line 144
    .line 145
    invoke-interface {p1, v6}, Ladzh;->aa(Ljava/lang/String;)V

    .line 146
    .line 147
    .line 148
    iget-wide v3, p0, Ladru;->i:J

    .line 149
    .line 150
    invoke-interface {p1, v3, v4}, Ladzh;->Z(J)V

    .line 151
    .line 152
    .line 153
    invoke-interface {p1, v2}, Ladzh;->X(I)V

    .line 154
    .line 155
    .line 156
    sget-object v0, Ladru;->l:Ljava/lang/String;

    .line 157
    .line 158
    invoke-interface {p1, v0}, Ladzh;->aa(Ljava/lang/String;)V

    .line 159
    .line 160
    .line 161
    invoke-interface {p1, v6}, Ladzh;->aa(Ljava/lang/String;)V

    .line 162
    .line 163
    .line 164
    iget-wide v3, p0, Ladru;->j:J

    .line 165
    .line 166
    invoke-interface {p1, v3, v4}, Ladzh;->Z(J)V

    .line 167
    .line 168
    .line 169
    invoke-interface {p1, v2}, Ladzh;->X(I)V

    .line 170
    .line 171
    .line 172
    invoke-virtual {v1}, Ladss;->j()Z

    .line 173
    .line 174
    .line 175
    move-result v0

    .line 176
    if-eqz v0, :cond_2

    .line 177
    .line 178
    iget-object p0, p0, Ladru;->h:Ladsp;

    .line 179
    .line 180
    if-eqz p0, :cond_2

    .line 181
    .line 182
    invoke-interface {p1, v2}, Ladzh;->X(I)V

    .line 183
    .line 184
    .line 185
    iget-object v0, p0, Ladsp;->b:Ladse;

    .line 186
    .line 187
    iget-object v0, v0, Ladse;->s:Ljava/lang/String;

    .line 188
    .line 189
    invoke-interface {p1, v0}, Ladzh;->aa(Ljava/lang/String;)V

    .line 190
    .line 191
    .line 192
    invoke-interface {p1, v2}, Ladzh;->X(I)V

    .line 193
    .line 194
    .line 195
    invoke-virtual {p0}, Ladsp;->a()Ljava/util/List;

    .line 196
    .line 197
    .line 198
    move-result-object v0

    .line 199
    invoke-static {p1, v0}, Ladru;->c(Ladzh;Ljava/util/List;)V

    .line 200
    .line 201
    .line 202
    iget-object v0, p0, Ladsp;->c:Ljava/util/List;

    .line 203
    .line 204
    invoke-static {p1, v0}, Ladru;->c(Ladzh;Ljava/util/List;)V

    .line 205
    .line 206
    .line 207
    iget-object p0, p0, Ladsp;->a:Ladth;

    .line 208
    .line 209
    iget-object p0, p0, Ladth;->f:Ljava/lang/String;

    .line 210
    .line 211
    invoke-interface {p1, p0}, Ladzh;->aa(Ljava/lang/String;)V

    .line 212
    .line 213
    .line 214
    invoke-interface {p1, v2}, Ladzh;->X(I)V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 215
    .line 216
    .line 217
    :cond_2
    const/4 p0, 0x0

    .line 218
    invoke-static {p1, p0}, Lzws;->x(Ljava/io/Closeable;Ljava/lang/Throwable;)V

    .line 219
    .line 220
    .line 221
    return-void

    .line 222
    :catchall_0
    move-exception p0

    .line 223
    :try_start_2
    throw p0
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_1

    .line 224
    :catchall_1
    move-exception v0

    .line 225
    invoke-static {p1, p0}, Lzws;->x(Ljava/io/Closeable;Ljava/lang/Throwable;)V

    .line 226
    .line 227
    .line 228
    throw v0
.end method
