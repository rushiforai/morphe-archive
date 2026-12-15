.class public final Lucr;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lucu;


# instance fields
.field private final a:Lubx;

.field private final b:Ltxn;

.field private final c:Ljava/lang/String;

.field private final d:Ltxx;

.field private final e:I

.field private final f:J

.field private final g:Ljava/lang/String;

.field private final h:Ltxg;

.field private final i:Ljava/util/concurrent/Executor;

.field private final j:I

.field private final k:Lysr;

.field private final l:Lvki;


# direct methods
.method public constructor <init>(Lubx;Lysr;Ltxn;ILvki;Ltxx;IJLjava/lang/String;Ltxg;Ljava/util/concurrent/Executor;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lucr;->a:Lubx;

    .line 5
    .line 6
    iput-object p2, p0, Lucr;->k:Lysr;

    .line 7
    .line 8
    iput-object p3, p0, Lucr;->b:Ltxn;

    .line 9
    .line 10
    iput p4, p0, Lucr;->j:I

    .line 11
    .line 12
    invoke-static {p3}, Lvki;->Y(Ltxn;)Ljava/lang/String;

    .line 13
    .line 14
    .line 15
    move-result-object p1

    .line 16
    iput-object p1, p0, Lucr;->c:Ljava/lang/String;

    .line 17
    .line 18
    iput-object p5, p0, Lucr;->l:Lvki;

    .line 19
    .line 20
    iput-object p6, p0, Lucr;->d:Ltxx;

    .line 21
    .line 22
    iput p7, p0, Lucr;->e:I

    .line 23
    .line 24
    iput-wide p8, p0, Lucr;->f:J

    .line 25
    .line 26
    iput-object p10, p0, Lucr;->g:Ljava/lang/String;

    .line 27
    .line 28
    iput-object p11, p0, Lucr;->h:Ltxg;

    .line 29
    .line 30
    iput-object p12, p0, Lucr;->i:Ljava/util/concurrent/Executor;

    .line 31
    .line 32
    return-void
.end method

.method public static c(Ltxw;Ltxn;ILubx;Ljava/util/concurrent/Executor;)Lycb;
    .locals 4

    .line 1
    invoke-static {p1, p2}, Lvki;->an(Ltxn;I)Ltya;

    .line 2
    .line 3
    .line 4
    move-result-object p1

    .line 5
    invoke-interface {p3, p1}, Lubx;->e(Ltya;)Lycb;

    .line 6
    .line 7
    .line 8
    move-result-object p2

    .line 9
    new-instance v0, Luby;

    .line 10
    .line 11
    const/4 v1, 0x3

    .line 12
    invoke-direct {v0, p1, v1}, Luby;-><init>(Ljava/lang/Object;I)V

    .line 13
    .line 14
    .line 15
    sget v1, Lwnx;->a:I

    .line 16
    .line 17
    invoke-static {}, Lwmz;->b()Lwnp;

    .line 18
    .line 19
    .line 20
    move-result-object v1

    .line 21
    new-instance v2, Lyaj;

    .line 22
    .line 23
    const/4 v3, 0x1

    .line 24
    invoke-direct {v2, v1, v0, v3}, Lyaj;-><init>(Lwnp;Lyah;I)V

    .line 25
    .line 26
    .line 27
    sget v0, Lyab;->c:I

    .line 28
    .line 29
    new-instance v0, Lxzz;

    .line 30
    .line 31
    invoke-direct {v0, p2, v2}, Lxzz;-><init>(Lycb;Lyah;)V

    .line 32
    .line 33
    .line 34
    invoke-static {p4, v0}, Lxku;->ab(Ljava/util/concurrent/Executor;Lxzq;)Ljava/util/concurrent/Executor;

    .line 35
    .line 36
    .line 37
    move-result-object v1

    .line 38
    invoke-interface {p2, v0, v1}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 39
    .line 40
    .line 41
    invoke-static {v0}, Luds;->d(Lycb;)Luds;

    .line 42
    .line 43
    .line 44
    move-result-object p2

    .line 45
    new-instance v0, Lqbl;

    .line 46
    .line 47
    const/16 v1, 0x14

    .line 48
    .line 49
    invoke-direct {v0, p0, p3, p1, v1}, Lqbl;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 50
    .line 51
    .line 52
    invoke-virtual {p2, v0, p4}, Luds;->g(Lyah;Ljava/util/concurrent/Executor;)Luds;

    .line 53
    .line 54
    .line 55
    move-result-object p0

    .line 56
    new-instance p2, Luby;

    .line 57
    .line 58
    const/4 p3, 0x2

    .line 59
    invoke-direct {p2, p1, p3}, Luby;-><init>(Ljava/lang/Object;I)V

    .line 60
    .line 61
    .line 62
    invoke-virtual {p0, p2, p4}, Luds;->g(Lyah;Ljava/util/concurrent/Executor;)Luds;

    .line 63
    .line 64
    .line 65
    move-result-object p0

    .line 66
    return-object p0
.end method

.method static d(Lubx;Ltxn;ILysr;Landroid/net/Uri;Ljava/lang/String;Lvki;Ltxg;Ljava/util/concurrent/Executor;)Lycb;
    .locals 1

    .line 1
    invoke-static {p1, p2}, Lvki;->an(Ltxn;I)Ltya;

    .line 2
    .line 3
    .line 4
    move-result-object p1

    .line 5
    invoke-interface {p0, p1}, Lubx;->e(Ltya;)Lycb;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    new-instance p2, Luby;

    .line 10
    .line 11
    const/4 p6, 0x3

    .line 12
    invoke-direct {p2, p1, p6}, Luby;-><init>(Ljava/lang/Object;I)V

    .line 13
    .line 14
    .line 15
    sget p1, Lwnx;->a:I

    .line 16
    .line 17
    invoke-static {}, Lwmz;->b()Lwnp;

    .line 18
    .line 19
    .line 20
    move-result-object p1

    .line 21
    new-instance p6, Lyaj;

    .line 22
    .line 23
    const/4 v0, 0x1

    .line 24
    invoke-direct {p6, p1, p2, v0}, Lyaj;-><init>(Lwnp;Lyah;I)V

    .line 25
    .line 26
    .line 27
    sget p1, Lyab;->c:I

    .line 28
    .line 29
    new-instance p1, Lxzz;

    .line 30
    .line 31
    invoke-direct {p1, p0, p6}, Lxzz;-><init>(Lycb;Lyah;)V

    .line 32
    .line 33
    .line 34
    invoke-static {p8, p1}, Lxku;->ab(Ljava/util/concurrent/Executor;Lxzq;)Ljava/util/concurrent/Executor;

    .line 35
    .line 36
    .line 37
    move-result-object p2

    .line 38
    invoke-interface {p0, p1, p2}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 39
    .line 40
    .line 41
    invoke-static {p1}, Luds;->d(Lycb;)Luds;

    .line 42
    .line 43
    .line 44
    move-result-object p0

    .line 45
    new-instance p1, Luoi;

    .line 46
    .line 47
    const/4 p6, 0x1

    .line 48
    move-object p2, p4

    .line 49
    move-object p4, p3

    .line 50
    move-object p3, p5

    .line 51
    move-object p5, p2

    .line 52
    move-object p2, p7

    .line 53
    invoke-direct/range {p1 .. p6}, Luoi;-><init>(Ltxg;Ljava/lang/String;Lysr;Landroid/net/Uri;I)V

    .line 54
    .line 55
    .line 56
    invoke-virtual {p0, p1, p8}, Luds;->g(Lyah;Ljava/util/concurrent/Executor;)Luds;

    .line 57
    .line 58
    .line 59
    move-result-object p0

    .line 60
    return-object p0
.end method


# virtual methods
.method public final a(Landroid/net/Uri;)Lycb;
    .locals 20

    .line 1
    move-object/from16 v1, p0

    .line 2
    .line 3
    move-object/from16 v4, p1

    .line 4
    .line 5
    sget v0, Lucy;->a:I

    .line 6
    .line 7
    iget-object v0, v1, Lucr;->b:Ltxn;

    .line 8
    .line 9
    iget v2, v0, Ltxn;->b:I

    .line 10
    .line 11
    and-int/lit8 v2, v2, 0x20

    .line 12
    .line 13
    if-eqz v2, :cond_0

    .line 14
    .line 15
    iget-object v2, v0, Ltxn;->i:Ljava/lang/String;

    .line 16
    .line 17
    goto :goto_0

    .line 18
    :cond_0
    iget-object v2, v0, Ltxn;->g:Ljava/lang/String;

    .line 19
    .line 20
    :goto_0
    :try_start_0
    iget-object v3, v1, Lucr;->k:Lysr;

    .line 21
    .line 22
    invoke-static {v3, v0, v4, v2}, Lucs;->d(Lysr;Ltxn;Landroid/net/Uri;Ljava/lang/String;)V

    .line 23
    .line 24
    .line 25
    iget v2, v0, Ltxn;->b:I

    .line 26
    .line 27
    and-int/lit8 v2, v2, 0x20

    .line 28
    .line 29
    if-eqz v2, :cond_e

    .line 30
    .line 31
    if-eqz v2, :cond_e

    .line 32
    .line 33
    invoke-static {v4}, Lvki;->al(Landroid/net/Uri;)Landroid/net/Uri;

    .line 34
    .line 35
    .line 36
    move-result-object v2

    .line 37
    invoke-static {v0}, Lvki;->Z(Ltxn;)Z

    .line 38
    .line 39
    .line 40
    move-result v5
    :try_end_0
    .catch Ltxe; {:try_start_0 .. :try_end_0} :catch_6

    .line 41
    const/4 v6, 0x4

    .line 42
    const/4 v7, 0x0

    .line 43
    const-string v8, "DownloaderCallbackImpl"

    .line 44
    .line 45
    const/4 v9, 0x1

    .line 46
    const/4 v10, 0x2

    .line 47
    if-eqz v5, :cond_1

    .line 48
    .line 49
    :try_start_1
    iget-object v5, v1, Lucr;->d:Ltxx;

    .line 50
    .line 51
    iget v11, v1, Lucr;->e:I

    .line 52
    .line 53
    iget-wide v12, v1, Lucr;->f:J

    .line 54
    .line 55
    iget-object v14, v1, Lucr;->g:Ljava/lang/String;

    .line 56
    .line 57
    iget-object v0, v0, Ltxn;->c:Ljava/lang/String;
    :try_end_1
    .catch Ltxe; {:try_start_1 .. :try_end_1} :catch_6

    .line 58
    .line 59
    :try_start_2
    new-instance v0, Lucw;

    .line 60
    .line 61
    invoke-direct {v0, v2}, Lucw;-><init>(Landroid/net/Uri;)V

    .line 62
    .line 63
    .line 64
    invoke-virtual {v3, v4, v0}, Lysr;->i(Landroid/net/Uri;Lvmj;)Ljava/lang/Object;
    :try_end_2
    .catch Ljava/io/IOException; {:try_start_2 .. :try_end_2} :catch_0
    .catch Ltxe; {:try_start_2 .. :try_end_2} :catch_6

    .line 65
    .line 66
    .line 67
    :try_start_3
    sget-object v0, Lxyj;->a:Lxyj;

    .line 68
    .line 69
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 70
    .line 71
    .line 72
    move-result-object v0

    .line 73
    iget-object v7, v5, Ltxx;->c:Ljava/lang/String;

    .line 74
    .line 75
    invoke-virtual {v0}, Laawz;->O()V

    .line 76
    .line 77
    .line 78
    iget-object v8, v0, Laawz;->b:Laaxe;

    .line 79
    .line 80
    check-cast v8, Lxyj;

    .line 81
    .line 82
    invoke-static {v7}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 83
    .line 84
    .line 85
    iget v15, v8, Lxyj;->b:I

    .line 86
    .line 87
    or-int/2addr v15, v9

    .line 88
    iput v15, v8, Lxyj;->b:I

    .line 89
    .line 90
    iput-object v7, v8, Lxyj;->c:Ljava/lang/String;

    .line 91
    .line 92
    invoke-virtual {v0}, Laawz;->O()V

    .line 93
    .line 94
    .line 95
    iget-object v7, v0, Laawz;->b:Laaxe;

    .line 96
    .line 97
    check-cast v7, Lxyj;

    .line 98
    .line 99
    iget v8, v7, Lxyj;->b:I

    .line 100
    .line 101
    or-int/2addr v8, v10

    .line 102
    iput v8, v7, Lxyj;->b:I

    .line 103
    .line 104
    iput v11, v7, Lxyj;->d:I

    .line 105
    .line 106
    invoke-virtual {v0}, Laawz;->O()V

    .line 107
    .line 108
    .line 109
    iget-object v7, v0, Laawz;->b:Laaxe;

    .line 110
    .line 111
    check-cast v7, Lxyj;

    .line 112
    .line 113
    iget v8, v7, Lxyj;->b:I

    .line 114
    .line 115
    or-int/lit8 v8, v8, 0x40

    .line 116
    .line 117
    iput v8, v7, Lxyj;->b:I

    .line 118
    .line 119
    iput-wide v12, v7, Lxyj;->h:J

    .line 120
    .line 121
    invoke-virtual {v0}, Laawz;->O()V

    .line 122
    .line 123
    .line 124
    iget-object v7, v0, Laawz;->b:Laaxe;

    .line 125
    .line 126
    check-cast v7, Lxyj;

    .line 127
    .line 128
    invoke-static {v14}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 129
    .line 130
    .line 131
    iget v8, v7, Lxyj;->b:I

    .line 132
    .line 133
    or-int/lit16 v8, v8, 0x80

    .line 134
    .line 135
    iput v8, v7, Lxyj;->b:I

    .line 136
    .line 137
    iput-object v14, v7, Lxyj;->i:Ljava/lang/String;

    .line 138
    .line 139
    iget-object v5, v5, Ltxx;->d:Ljava/lang/String;

    .line 140
    .line 141
    invoke-virtual {v0}, Laawz;->O()V

    .line 142
    .line 143
    .line 144
    iget-object v7, v0, Laawz;->b:Laaxe;

    .line 145
    .line 146
    check-cast v7, Lxyj;

    .line 147
    .line 148
    invoke-static {v5}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 149
    .line 150
    .line 151
    iget v8, v7, Lxyj;->b:I

    .line 152
    .line 153
    or-int/2addr v8, v6

    .line 154
    iput v8, v7, Lxyj;->b:I

    .line 155
    .line 156
    iput-object v5, v7, Lxyj;->e:Ljava/lang/String;

    .line 157
    .line 158
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 159
    .line 160
    .line 161
    move-result-object v0

    .line 162
    check-cast v0, Lxyj;

    .line 163
    .line 164
    new-instance v0, Lvnv;

    .line 165
    .line 166
    invoke-direct {v0, v6}, Lvnv;-><init>(I)V

    .line 167
    .line 168
    .line 169
    invoke-virtual {v3, v2, v0}, Lysr;->i(Landroid/net/Uri;Lvmj;)Ljava/lang/Object;

    .line 170
    .line 171
    .line 172
    move-result-object v0

    .line 173
    check-cast v0, Ljava/lang/Long;

    .line 174
    .line 175
    invoke-virtual {v0}, Ljava/lang/Long;->longValue()J

    .line 176
    .line 177
    .line 178
    invoke-virtual {v3, v4}, Lysr;->g(Landroid/net/Uri;)J

    .line 179
    .line 180
    .line 181
    invoke-virtual {v3, v4}, Lysr;->l(Landroid/net/Uri;)V
    :try_end_3
    .catch Ljava/io/IOException; {:try_start_3 .. :try_end_3} :catch_5
    .catch Ltxe; {:try_start_3 .. :try_end_3} :catch_6

    .line 182
    .line 183
    .line 184
    goto/16 :goto_6

    .line 185
    .line 186
    :catch_0
    move-exception v0

    .line 187
    :try_start_4
    const-string v2, "%s: Failed to apply zip download transform for file %s."

    .line 188
    .line 189
    new-array v3, v10, [Ljava/lang/Object;

    .line 190
    .line 191
    aput-object v8, v3, v7

    .line 192
    .line 193
    aput-object v4, v3, v9

    .line 194
    .line 195
    invoke-static {v0, v2, v3}, Lucy;->f(Ljava/lang/Throwable;Ljava/lang/String;[Ljava/lang/Object;)V

    .line 196
    .line 197
    .line 198
    new-instance v2, Ltxc;

    .line 199
    .line 200
    invoke-direct {v2}, Ljava/lang/Object;-><init>()V

    .line 201
    .line 202
    .line 203
    iput v10, v2, Ltxc;->d:I

    .line 204
    .line 205
    sget-object v3, Ltxd;->E:Ltxd;

    .line 206
    .line 207
    iput-object v3, v2, Ltxc;->a:Ltxd;

    .line 208
    .line 209
    iput-object v0, v2, Ltxc;->c:Ljava/lang/Throwable;

    .line 210
    .line 211
    invoke-virtual {v2}, Ltxc;->a()Ltxe;

    .line 212
    .line 213
    .line 214
    move-result-object v0

    .line 215
    throw v0

    .line 216
    :cond_1
    iget-object v0, v1, Lucr;->b:Ltxn;

    .line 217
    .line 218
    iget v3, v0, Ltxn;->b:I

    .line 219
    .line 220
    and-int/lit8 v3, v3, 0x20

    .line 221
    .line 222
    if-eqz v3, :cond_4

    .line 223
    .line 224
    iget-object v0, v0, Ltxn;->h:Labnr;

    .line 225
    .line 226
    if-nez v0, :cond_2

    .line 227
    .line 228
    sget-object v0, Labnr;->a:Labnr;

    .line 229
    .line 230
    :cond_2
    iget-object v0, v0, Labnr;->b:Laaxu;

    .line 231
    .line 232
    invoke-interface {v0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 233
    .line 234
    .line 235
    move-result-object v0

    .line 236
    :goto_1
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 237
    .line 238
    .line 239
    move-result v3

    .line 240
    if-eqz v3, :cond_4

    .line 241
    .line 242
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 243
    .line 244
    .line 245
    move-result-object v3

    .line 246
    check-cast v3, Labnq;

    .line 247
    .line 248
    iget v3, v3, Labnq;->b:I

    .line 249
    .line 250
    const/4 v5, 0x6

    .line 251
    if-ne v3, v5, :cond_3

    .line 252
    .line 253
    iget-object v0, v1, Lucr;->k:Lysr;
    :try_end_4
    .catch Ltxe; {:try_start_4 .. :try_end_4} :catch_6

    .line 254
    .line 255
    :try_start_5
    new-instance v3, Lvnv;

    .line 256
    .line 257
    invoke-direct {v3, v9}, Lvnv;-><init>(I)V

    .line 258
    .line 259
    .line 260
    invoke-virtual {v0, v4, v3}, Lysr;->i(Landroid/net/Uri;Lvmj;)Ljava/lang/Object;

    .line 261
    .line 262
    .line 263
    invoke-virtual {v0, v4, v2}, Lysr;->m(Landroid/net/Uri;Landroid/net/Uri;)V
    :try_end_5
    .catch Ljava/io/IOException; {:try_start_5 .. :try_end_5} :catch_1
    .catch Ltxe; {:try_start_5 .. :try_end_5} :catch_6

    .line 264
    .line 265
    .line 266
    goto/16 :goto_6

    .line 267
    .line 268
    :catch_1
    move-exception v0

    .line 269
    :try_start_6
    const-string v2, "%s: Failed to apply defrag download transform for file %s."

    .line 270
    .line 271
    new-array v3, v10, [Ljava/lang/Object;

    .line 272
    .line 273
    aput-object v8, v3, v7

    .line 274
    .line 275
    aput-object v4, v3, v9

    .line 276
    .line 277
    invoke-static {v0, v2, v3}, Lucy;->f(Ljava/lang/Throwable;Ljava/lang/String;[Ljava/lang/Object;)V

    .line 278
    .line 279
    .line 280
    new-instance v2, Ltxc;

    .line 281
    .line 282
    invoke-direct {v2}, Ljava/lang/Object;-><init>()V

    .line 283
    .line 284
    .line 285
    iput v10, v2, Ltxc;->d:I

    .line 286
    .line 287
    sget-object v3, Ltxd;->E:Ltxd;

    .line 288
    .line 289
    iput-object v3, v2, Ltxc;->a:Ltxd;

    .line 290
    .line 291
    iput-object v0, v2, Ltxc;->c:Ljava/lang/Throwable;

    .line 292
    .line 293
    invoke-virtual {v2}, Ltxc;->a()Ltxe;

    .line 294
    .line 295
    .line 296
    move-result-object v0

    .line 297
    throw v0
    :try_end_6
    .catch Ltxe; {:try_start_6 .. :try_end_6} :catch_6

    .line 298
    :cond_3
    goto :goto_1

    .line 299
    :cond_4
    :try_start_7
    invoke-virtual {v4}, Landroid/net/Uri;->buildUpon()Landroid/net/Uri$Builder;

    .line 300
    .line 301
    .line 302
    move-result-object v0

    .line 303
    iget-object v3, v1, Lucr;->b:Ltxn;

    .line 304
    .line 305
    iget-object v3, v3, Ltxn;->h:Labnr;

    .line 306
    .line 307
    if-nez v3, :cond_5

    .line 308
    .line 309
    sget-object v3, Labnr;->a:Labnr;

    .line 310
    .line 311
    :cond_5
    invoke-static {v3}, Lvoi;->a(Labnr;)Ljava/lang/String;

    .line 312
    .line 313
    .line 314
    move-result-object v3

    .line 315
    invoke-virtual {v0, v3}, Landroid/net/Uri$Builder;->encodedFragment(Ljava/lang/String;)Landroid/net/Uri$Builder;

    .line 316
    .line 317
    .line 318
    move-result-object v0

    .line 319
    invoke-virtual {v0}, Landroid/net/Uri$Builder;->build()Landroid/net/Uri;

    .line 320
    .line 321
    .line 322
    move-result-object v3
    :try_end_7
    .catch Ljava/lang/IllegalArgumentException; {:try_start_7 .. :try_end_7} :catch_4
    .catch Ltxe; {:try_start_7 .. :try_end_7} :catch_6

    .line 323
    :try_start_8
    iget-object v0, v1, Lucr;->k:Lysr;

    .line 324
    .line 325
    iget-object v5, v1, Lucr;->d:Ltxx;

    .line 326
    .line 327
    iget v11, v1, Lucr;->e:I

    .line 328
    .line 329
    iget-wide v12, v1, Lucr;->f:J

    .line 330
    .line 331
    iget-object v14, v1, Lucr;->g:Ljava/lang/String;

    .line 332
    .line 333
    iget-object v15, v1, Lucr;->b:Ltxn;

    .line 334
    .line 335
    move/from16 v16, v6

    .line 336
    .line 337
    iget-object v6, v1, Lucr;->h:Ltxg;

    .line 338
    .line 339
    new-instance v17, Labyt;

    .line 340
    .line 341
    invoke-direct/range {v17 .. v17}, Ljava/lang/Object;-><init>()V
    :try_end_8
    .catch Ltxe; {:try_start_8 .. :try_end_8} :catch_6

    .line 342
    .line 343
    .line 344
    move/from16 v18, v7

    .line 345
    .line 346
    :try_start_9
    new-instance v7, Lvny;

    .line 347
    .line 348
    invoke-direct {v7}, Lvny;-><init>()V

    .line 349
    .line 350
    .line 351
    invoke-virtual {v0, v3, v7}, Lysr;->i(Landroid/net/Uri;Lvmj;)Ljava/lang/Object;

    .line 352
    .line 353
    .line 354
    move-result-object v7

    .line 355
    check-cast v7, Ljava/io/InputStream;
    :try_end_9
    .catch Ljava/io/IOException; {:try_start_9 .. :try_end_9} :catch_3
    .catch Ltxe; {:try_start_9 .. :try_end_9} :catch_6

    .line 356
    .line 357
    move/from16 v19, v10

    .line 358
    .line 359
    :try_start_a
    new-instance v10, Lvoa;

    .line 360
    .line 361
    invoke-direct {v10}, Ljava/lang/Object;-><init>()V

    .line 362
    .line 363
    .line 364
    new-array v4, v9, [Labyt;

    .line 365
    .line 366
    aput-object v17, v4, v18

    .line 367
    .line 368
    iput-object v4, v10, Lvoa;->a:[Labyt;

    .line 369
    .line 370
    invoke-virtual {v0, v2, v10}, Lysr;->i(Landroid/net/Uri;Lvmj;)Ljava/lang/Object;

    .line 371
    .line 372
    .line 373
    move-result-object v4

    .line 374
    check-cast v4, Ljava/io/OutputStream;
    :try_end_a
    .catchall {:try_start_a .. :try_end_a} :catchall_2

    .line 375
    .line 376
    :try_start_b
    invoke-static {v7, v4}, Lxns;->b(Ljava/io/InputStream;Ljava/io/OutputStream;)J

    .line 377
    .line 378
    .line 379
    invoke-virtual {v4}, Ljava/io/OutputStream;->flush()V

    .line 380
    .line 381
    .line 382
    invoke-interface {v6}, Ltxg;->m()V
    :try_end_b
    .catchall {:try_start_b .. :try_end_b} :catchall_0

    .line 383
    .line 384
    .line 385
    if-eqz v4, :cond_6

    .line 386
    .line 387
    :try_start_c
    invoke-virtual {v4}, Ljava/io/OutputStream;->close()V
    :try_end_c
    .catchall {:try_start_c .. :try_end_c} :catchall_2

    .line 388
    .line 389
    .line 390
    :cond_6
    if-eqz v7, :cond_7

    .line 391
    .line 392
    :try_start_d
    invoke-virtual {v7}, Ljava/io/InputStream;->close()V
    :try_end_d
    .catch Ljava/io/IOException; {:try_start_d .. :try_end_d} :catch_3
    .catch Ltxe; {:try_start_d .. :try_end_d} :catch_6

    .line 393
    .line 394
    .line 395
    :cond_7
    :try_start_e
    iget v4, v15, Ltxn;->b:I

    .line 396
    .line 397
    and-int/lit8 v4, v4, 0x20

    .line 398
    .line 399
    if-eqz v4, :cond_a

    .line 400
    .line 401
    iget-object v4, v15, Ltxn;->h:Labnr;

    .line 402
    .line 403
    if-nez v4, :cond_8

    .line 404
    .line 405
    sget-object v4, Labnr;->a:Labnr;

    .line 406
    .line 407
    :cond_8
    iget-object v4, v4, Labnr;->b:Laaxu;

    .line 408
    .line 409
    invoke-interface {v4}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 410
    .line 411
    .line 412
    move-result-object v4

    .line 413
    :goto_2
    invoke-interface {v4}, Ljava/util/Iterator;->hasNext()Z

    .line 414
    .line 415
    .line 416
    move-result v6

    .line 417
    if-eqz v6, :cond_a

    .line 418
    .line 419
    invoke-interface {v4}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 420
    .line 421
    .line 422
    move-result-object v6

    .line 423
    check-cast v6, Labnq;

    .line 424
    .line 425
    iget v6, v6, Labnq;->b:I

    .line 426
    .line 427
    if-ne v6, v9, :cond_9

    .line 428
    .line 429
    invoke-virtual {v0, v2}, Lysr;->g(Landroid/net/Uri;)J

    .line 430
    .line 431
    .line 432
    move-result-wide v6

    .line 433
    invoke-virtual {v0, v3}, Lysr;->g(Landroid/net/Uri;)J

    .line 434
    .line 435
    .line 436
    move-result-wide v17

    .line 437
    cmp-long v4, v6, v17

    .line 438
    .line 439
    if-lez v4, :cond_a

    .line 440
    .line 441
    sget-object v4, Lxyj;->a:Lxyj;

    .line 442
    .line 443
    invoke-virtual {v4}, Laaxe;->n()Laawz;

    .line 444
    .line 445
    .line 446
    move-result-object v4

    .line 447
    iget-object v6, v5, Ltxx;->c:Ljava/lang/String;

    .line 448
    .line 449
    invoke-virtual {v4}, Laawz;->O()V

    .line 450
    .line 451
    .line 452
    iget-object v7, v4, Laawz;->b:Laaxe;

    .line 453
    .line 454
    check-cast v7, Lxyj;

    .line 455
    .line 456
    invoke-static {v6}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 457
    .line 458
    .line 459
    iget v10, v7, Lxyj;->b:I

    .line 460
    .line 461
    or-int/2addr v10, v9

    .line 462
    iput v10, v7, Lxyj;->b:I

    .line 463
    .line 464
    iput-object v6, v7, Lxyj;->c:Ljava/lang/String;

    .line 465
    .line 466
    invoke-virtual {v4}, Laawz;->O()V

    .line 467
    .line 468
    .line 469
    iget-object v6, v4, Laawz;->b:Laaxe;

    .line 470
    .line 471
    check-cast v6, Lxyj;

    .line 472
    .line 473
    iget v7, v6, Lxyj;->b:I

    .line 474
    .line 475
    or-int/lit8 v7, v7, 0x2

    .line 476
    .line 477
    iput v7, v6, Lxyj;->b:I

    .line 478
    .line 479
    iput v11, v6, Lxyj;->d:I

    .line 480
    .line 481
    invoke-virtual {v4}, Laawz;->O()V

    .line 482
    .line 483
    .line 484
    iget-object v6, v4, Laawz;->b:Laaxe;

    .line 485
    .line 486
    check-cast v6, Lxyj;

    .line 487
    .line 488
    iget v7, v6, Lxyj;->b:I

    .line 489
    .line 490
    or-int/lit8 v7, v7, 0x40

    .line 491
    .line 492
    iput v7, v6, Lxyj;->b:I

    .line 493
    .line 494
    iput-wide v12, v6, Lxyj;->h:J

    .line 495
    .line 496
    invoke-virtual {v4}, Laawz;->O()V

    .line 497
    .line 498
    .line 499
    iget-object v6, v4, Laawz;->b:Laaxe;

    .line 500
    .line 501
    check-cast v6, Lxyj;

    .line 502
    .line 503
    invoke-static {v14}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 504
    .line 505
    .line 506
    iget v7, v6, Lxyj;->b:I

    .line 507
    .line 508
    or-int/lit16 v7, v7, 0x80

    .line 509
    .line 510
    iput v7, v6, Lxyj;->b:I

    .line 511
    .line 512
    iput-object v14, v6, Lxyj;->i:Ljava/lang/String;

    .line 513
    .line 514
    iget-object v5, v5, Ltxx;->d:Ljava/lang/String;

    .line 515
    .line 516
    invoke-virtual {v4}, Laawz;->O()V

    .line 517
    .line 518
    .line 519
    iget-object v6, v4, Laawz;->b:Laaxe;

    .line 520
    .line 521
    check-cast v6, Lxyj;

    .line 522
    .line 523
    invoke-static {v5}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 524
    .line 525
    .line 526
    iget v7, v6, Lxyj;->b:I

    .line 527
    .line 528
    or-int/lit8 v7, v7, 0x4

    .line 529
    .line 530
    iput v7, v6, Lxyj;->b:I

    .line 531
    .line 532
    iput-object v5, v6, Lxyj;->e:Ljava/lang/String;

    .line 533
    .line 534
    invoke-virtual {v4}, Laawz;->J()Laaxe;

    .line 535
    .line 536
    .line 537
    move-result-object v4

    .line 538
    check-cast v4, Lxyj;

    .line 539
    .line 540
    iget-object v4, v15, Ltxn;->c:Ljava/lang/String;

    .line 541
    .line 542
    goto :goto_3

    .line 543
    :cond_9
    goto/16 :goto_2

    .line 544
    .line 545
    :cond_a
    :goto_3
    invoke-virtual {v0, v3}, Lysr;->l(Landroid/net/Uri;)V
    :try_end_e
    .catch Ljava/io/IOException; {:try_start_e .. :try_end_e} :catch_2
    .catch Ltxe; {:try_start_e .. :try_end_e} :catch_6

    .line 546
    .line 547
    .line 548
    :catch_2
    :try_start_f
    iget-object v0, v1, Lucr;->b:Ltxn;

    .line 549
    .line 550
    iget v0, v0, Ltxn;->f:I

    .line 551
    .line 552
    invoke-static {v0}, La;->aH(I)I

    .line 553
    .line 554
    .line 555
    move-result v0

    .line 556
    if-eqz v0, :cond_b

    .line 557
    .line 558
    move/from16 v3, v19

    .line 559
    .line 560
    if-eq v0, v3, :cond_e

    .line 561
    .line 562
    :cond_b
    iget-object v0, v1, Lucr;->k:Lysr;

    .line 563
    .line 564
    iget-object v3, v1, Lucr;->c:Ljava/lang/String;

    .line 565
    .line 566
    invoke-static {v0, v2}, Lucs;->c(Lysr;Landroid/net/Uri;)Ljava/lang/String;

    .line 567
    .line 568
    .line 569
    move-result-object v0

    .line 570
    invoke-virtual {v0, v3}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 571
    .line 572
    .line 573
    move-result v0

    .line 574
    if-nez v0, :cond_e

    .line 575
    .line 576
    const-string v0, "%s: Final file checksum verification failed. %s."

    .line 577
    .line 578
    invoke-static {v0, v8, v2}, Lucy;->c(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 579
    .line 580
    .line 581
    new-instance v0, Ltxc;

    .line 582
    .line 583
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 584
    .line 585
    .line 586
    const/4 v3, 0x2

    .line 587
    iput v3, v0, Ltxc;->d:I

    .line 588
    .line 589
    sget-object v2, Ltxd;->F:Ltxd;

    .line 590
    .line 591
    iput-object v2, v0, Ltxc;->a:Ltxd;

    .line 592
    .line 593
    invoke-virtual {v0}, Ltxc;->a()Ltxe;

    .line 594
    .line 595
    .line 596
    move-result-object v0

    .line 597
    throw v0
    :try_end_f
    .catch Ltxe; {:try_start_f .. :try_end_f} :catch_6

    .line 598
    :catchall_0
    move-exception v0

    .line 599
    move-object v2, v0

    .line 600
    if-eqz v4, :cond_c

    .line 601
    .line 602
    :try_start_10
    invoke-virtual {v4}, Ljava/io/OutputStream;->close()V
    :try_end_10
    .catchall {:try_start_10 .. :try_end_10} :catchall_1

    .line 603
    .line 604
    .line 605
    goto :goto_4

    .line 606
    :catchall_1
    move-exception v0

    .line 607
    :try_start_11
    invoke-virtual {v2, v0}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 608
    .line 609
    .line 610
    :cond_c
    :goto_4
    throw v2
    :try_end_11
    .catchall {:try_start_11 .. :try_end_11} :catchall_2

    .line 611
    :catchall_2
    move-exception v0

    .line 612
    move-object v2, v0

    .line 613
    if-eqz v7, :cond_d

    .line 614
    .line 615
    :try_start_12
    invoke-virtual {v7}, Ljava/io/InputStream;->close()V
    :try_end_12
    .catchall {:try_start_12 .. :try_end_12} :catchall_3

    .line 616
    .line 617
    .line 618
    goto :goto_5

    .line 619
    :catchall_3
    move-exception v0

    .line 620
    :try_start_13
    invoke-virtual {v2, v0}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 621
    .line 622
    .line 623
    :cond_d
    :goto_5
    throw v2
    :try_end_13
    .catch Ljava/io/IOException; {:try_start_13 .. :try_end_13} :catch_3
    .catch Ltxe; {:try_start_13 .. :try_end_13} :catch_6

    .line 624
    :catch_3
    move-exception v0

    .line 625
    :try_start_14
    const-string v2, "%s: Failed to apply download transform for file %s."

    .line 626
    .line 627
    const/4 v4, 0x2

    .line 628
    new-array v5, v4, [Ljava/lang/Object;

    .line 629
    .line 630
    aput-object v8, v5, v18

    .line 631
    .line 632
    aput-object v3, v5, v9

    .line 633
    .line 634
    invoke-static {v0, v2, v5}, Lucy;->f(Ljava/lang/Throwable;Ljava/lang/String;[Ljava/lang/Object;)V

    .line 635
    .line 636
    .line 637
    new-instance v2, Ltxc;

    .line 638
    .line 639
    invoke-direct {v2}, Ljava/lang/Object;-><init>()V

    .line 640
    .line 641
    .line 642
    const/4 v3, 0x2

    .line 643
    iput v3, v2, Ltxc;->d:I

    .line 644
    .line 645
    sget-object v3, Ltxd;->E:Ltxd;

    .line 646
    .line 647
    iput-object v3, v2, Ltxc;->a:Ltxd;

    .line 648
    .line 649
    iput-object v0, v2, Ltxc;->c:Ljava/lang/Throwable;

    .line 650
    .line 651
    invoke-virtual {v2}, Ltxc;->a()Ltxe;

    .line 652
    .line 653
    .line 654
    move-result-object v0

    .line 655
    throw v0

    .line 656
    :catch_4
    move-exception v0

    .line 657
    move/from16 v18, v7

    .line 658
    .line 659
    const-string v2, "%s: Exception while trying to serialize download transform"

    .line 660
    .line 661
    new-array v3, v9, [Ljava/lang/Object;

    .line 662
    .line 663
    aput-object v8, v3, v18

    .line 664
    .line 665
    invoke-static {v0, v2, v3}, Lucy;->f(Ljava/lang/Throwable;Ljava/lang/String;[Ljava/lang/Object;)V

    .line 666
    .line 667
    .line 668
    new-instance v2, Ltxc;

    .line 669
    .line 670
    invoke-direct {v2}, Ljava/lang/Object;-><init>()V

    .line 671
    .line 672
    .line 673
    const/4 v3, 0x2

    .line 674
    iput v3, v2, Ltxc;->d:I

    .line 675
    .line 676
    sget-object v3, Ltxd;->D:Ltxd;

    .line 677
    .line 678
    iput-object v3, v2, Ltxc;->a:Ltxd;

    .line 679
    .line 680
    iput-object v0, v2, Ltxc;->c:Ljava/lang/Throwable;

    .line 681
    .line 682
    invoke-virtual {v2}, Ltxc;->a()Ltxe;

    .line 683
    .line 684
    .line 685
    move-result-object v0

    .line 686
    throw v0
    :try_end_14
    .catch Ltxe; {:try_start_14 .. :try_end_14} :catch_6

    .line 687
    :catch_5
    :cond_e
    :goto_6
    iget-object v0, v1, Lucr;->b:Ltxn;

    .line 688
    .line 689
    iget v2, v1, Lucr;->j:I

    .line 690
    .line 691
    iget-object v3, v1, Lucr;->a:Lubx;

    .line 692
    .line 693
    iget-object v1, v1, Lucr;->i:Ljava/util/concurrent/Executor;

    .line 694
    .line 695
    sget-object v4, Ltxw;->e:Ltxw;

    .line 696
    .line 697
    invoke-static {v4, v0, v2, v3, v1}, Lucr;->c(Ltxw;Ltxn;ILubx;Ljava/util/concurrent/Executor;)Lycb;

    .line 698
    .line 699
    .line 700
    move-result-object v0

    .line 701
    goto :goto_7

    .line 702
    :catch_6
    move-exception v0

    .line 703
    move-object v9, v0

    .line 704
    iget-object v0, v9, Ltxe;->a:Ltxd;

    .line 705
    .line 706
    sget-object v2, Ltxd;->B:Ltxd;

    .line 707
    .line 708
    invoke-virtual {v0, v2}, Ltxd;->equals(Ljava/lang/Object;)Z

    .line 709
    .line 710
    .line 711
    move-result v0

    .line 712
    if-eqz v0, :cond_f

    .line 713
    .line 714
    iget-object v0, v1, Lucr;->a:Lubx;

    .line 715
    .line 716
    iget-object v2, v1, Lucr;->b:Ltxn;

    .line 717
    .line 718
    move-object v3, v2

    .line 719
    iget v2, v1, Lucr;->j:I

    .line 720
    .line 721
    move-object v4, v3

    .line 722
    iget-object v3, v1, Lucr;->k:Lysr;

    .line 723
    .line 724
    iget-object v5, v1, Lucr;->c:Ljava/lang/String;

    .line 725
    .line 726
    iget-object v6, v1, Lucr;->l:Lvki;

    .line 727
    .line 728
    iget-object v7, v1, Lucr;->h:Ltxg;

    .line 729
    .line 730
    iget-object v8, v1, Lucr;->i:Ljava/util/concurrent/Executor;

    .line 731
    .line 732
    move-object v1, v4

    .line 733
    move-object/from16 v4, p1

    .line 734
    .line 735
    invoke-static/range {v0 .. v8}, Lucr;->d(Lubx;Ltxn;ILysr;Landroid/net/Uri;Ljava/lang/String;Lvki;Ltxg;Ljava/util/concurrent/Executor;)Lycb;

    .line 736
    .line 737
    .line 738
    move-result-object v0

    .line 739
    invoke-static {v0}, Luds;->d(Lycb;)Luds;

    .line 740
    .line 741
    .line 742
    move-result-object v0

    .line 743
    new-instance v1, Lubi;

    .line 744
    .line 745
    const/16 v2, 0x9

    .line 746
    .line 747
    invoke-direct {v1, v9, v2}, Lubi;-><init>(Ljava/lang/Object;I)V

    .line 748
    .line 749
    .line 750
    const-class v2, Ljava/io/IOException;

    .line 751
    .line 752
    invoke-virtual {v0, v2, v1, v8}, Luds;->c(Ljava/lang/Class;Lyah;Ljava/util/concurrent/Executor;)Luds;

    .line 753
    .line 754
    .line 755
    move-result-object v0

    .line 756
    new-instance v1, Lubi;

    .line 757
    .line 758
    const/16 v2, 0xa

    .line 759
    .line 760
    invoke-direct {v1, v9, v2}, Lubi;-><init>(Ljava/lang/Object;I)V

    .line 761
    .line 762
    .line 763
    invoke-virtual {v0, v1, v8}, Luds;->g(Lyah;Ljava/util/concurrent/Executor;)Luds;

    .line 764
    .line 765
    .line 766
    move-result-object v0

    .line 767
    goto :goto_7

    .line 768
    :cond_f
    new-instance v0, Lyco;

    .line 769
    .line 770
    invoke-direct {v0, v9}, Lyco;-><init>(Ljava/lang/Throwable;)V

    .line 771
    .line 772
    .line 773
    :goto_7
    return-object v0
.end method

.method public final b(Ltxe;)Lycb;
    .locals 3

    .line 1
    sget v0, Lucy;->a:I

    .line 2
    .line 3
    iget-object p1, p1, Ltxe;->a:Ltxd;

    .line 4
    .line 5
    sget-object v0, Ltxd;->B:Ltxd;

    .line 6
    .line 7
    invoke-virtual {p1, v0}, Ltxd;->equals(Ljava/lang/Object;)Z

    .line 8
    .line 9
    .line 10
    move-result p1

    .line 11
    iget-object v0, p0, Lucr;->b:Ltxn;

    .line 12
    .line 13
    if-eqz p1, :cond_0

    .line 14
    .line 15
    iget p1, p0, Lucr;->j:I

    .line 16
    .line 17
    iget-object v1, p0, Lucr;->a:Lubx;

    .line 18
    .line 19
    iget-object p0, p0, Lucr;->i:Ljava/util/concurrent/Executor;

    .line 20
    .line 21
    sget-object v2, Ltxw;->f:Ltxw;

    .line 22
    .line 23
    invoke-static {v2, v0, p1, v1, p0}, Lucr;->c(Ltxw;Ltxn;ILubx;Ljava/util/concurrent/Executor;)Lycb;

    .line 24
    .line 25
    .line 26
    move-result-object p0

    .line 27
    goto :goto_0

    .line 28
    :cond_0
    iget p1, p0, Lucr;->j:I

    .line 29
    .line 30
    iget-object v1, p0, Lucr;->a:Lubx;

    .line 31
    .line 32
    iget-object p0, p0, Lucr;->i:Ljava/util/concurrent/Executor;

    .line 33
    .line 34
    sget-object v2, Ltxw;->d:Ltxw;

    .line 35
    .line 36
    invoke-static {v2, v0, p1, v1, p0}, Lucr;->c(Ltxw;Ltxn;ILubx;Ljava/util/concurrent/Executor;)Lycb;

    .line 37
    .line 38
    .line 39
    move-result-object p0

    .line 40
    :goto_0
    return-object p0
.end method
