.class public final Lagu;
.super Lacws;
.source "PG"

# interfaces
.implements Lacxw;


# instance fields
.field private final synthetic $cid:I

.field final synthetic a:Ljava/lang/Object;

.field final synthetic b:Ljava/lang/Object;

.field final synthetic c:Ljava/lang/Object;


# direct methods
.method public constructor <init>(Lacxs;Landroid/os/CancellationSignal;Laddu;Lacvx;I)V
    .locals 0

    .line 1
    iput p5, p0, Lagu;->$cid:I

    .line 2
    .line 3
    iput-object p1, p0, Lagu;->b:Ljava/lang/Object;

    .line 4
    .line 5
    iput-object p2, p0, Lagu;->a:Ljava/lang/Object;

    .line 6
    .line 7
    iput-object p3, p0, Lagu;->c:Ljava/lang/Object;

    .line 8
    .line 9
    const/4 p1, 0x2

    .line 10
    invoke-direct {p0, p1, p4}, Lacws;-><init>(ILacvx;)V

    .line 11
    .line 12
    .line 13
    return-void
.end method

.method public constructor <init>(Lacyx;Lacyx;Lacyx;Lacvx;I)V
    .locals 0

    .line 14
    iput p5, p0, Lagu;->$cid:I

    iput-object p1, p0, Lagu;->a:Ljava/lang/Object;

    iput-object p2, p0, Lagu;->b:Ljava/lang/Object;

    iput-object p3, p0, Lagu;->c:Ljava/lang/Object;

    const/4 p1, 0x2

    invoke-direct {p0, p1, p4}, Lacws;-><init>(ILacvx;)V

    return-void
.end method

.method public constructor <init>(Lkxb;Lkwn;Lkwx;Lacvx;I)V
    .locals 0

    .line 15
    iput p5, p0, Lagu;->$cid:I

    iput-object p1, p0, Lagu;->c:Ljava/lang/Object;

    iput-object p2, p0, Lagu;->a:Ljava/lang/Object;

    iput-object p3, p0, Lagu;->b:Ljava/lang/Object;

    const/4 p1, 0x2

    invoke-direct {p0, p1, p4}, Lacws;-><init>(ILacvx;)V

    return-void
.end method

.method public constructor <init>(Lmmz;Lzuw;Laawg;Lacvx;I)V
    .locals 0

    .line 16
    iput p5, p0, Lagu;->$cid:I

    iput-object p1, p0, Lagu;->a:Ljava/lang/Object;

    iput-object p2, p0, Lagu;->b:Ljava/lang/Object;

    iput-object p3, p0, Lagu;->c:Ljava/lang/Object;

    const/4 p1, 0x2

    invoke-direct {p0, p1, p4}, Lacws;-><init>(ILacvx;)V

    return-void
.end method

.method public constructor <init>(Lwb;Lacyw;Lahe;Lacvx;I)V
    .locals 0

    .line 17
    iput p5, p0, Lagu;->$cid:I

    iput-object p1, p0, Lagu;->a:Ljava/lang/Object;

    iput-object p2, p0, Lagu;->c:Ljava/lang/Object;

    iput-object p3, p0, Lagu;->b:Ljava/lang/Object;

    const/4 p1, 0x2

    invoke-direct {p0, p1, p4}, Lacws;-><init>(ILacvx;)V

    return-void
.end method


# virtual methods
.method public final synthetic a(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    .locals 2

    .line 1
    iget v0, p0, Lagu;->$cid:I

    .line 2
    .line 3
    if-eqz v0, :cond_3

    .line 4
    .line 5
    const/4 v1, 0x1

    .line 6
    if-eq v0, v1, :cond_2

    .line 7
    .line 8
    const/4 v1, 0x2

    .line 9
    if-eq v0, v1, :cond_1

    .line 10
    .line 11
    const/4 v1, 0x3

    .line 12
    if-eq v0, v1, :cond_0

    .line 13
    .line 14
    check-cast p1, Ladci;

    .line 15
    .line 16
    check-cast p2, Lacvx;

    .line 17
    .line 18
    invoke-virtual {p0, p1, p2}, Lacwm;->c(Ljava/lang/Object;Lacvx;)Lacvx;

    .line 19
    .line 20
    .line 21
    move-result-object p0

    .line 22
    sget-object p1, Lactx;->a:Lactx;

    .line 23
    .line 24
    check-cast p0, Lagu;

    .line 25
    .line 26
    invoke-virtual {p0, p1}, Lagu;->b(Ljava/lang/Object;)Ljava/lang/Object;

    .line 27
    .line 28
    .line 29
    move-result-object p0

    .line 30
    goto :goto_0

    .line 31
    :cond_0
    check-cast p1, Ladci;

    .line 32
    .line 33
    check-cast p2, Lacvx;

    .line 34
    .line 35
    invoke-virtual {p0, p1, p2}, Lacwm;->c(Ljava/lang/Object;Lacvx;)Lacvx;

    .line 36
    .line 37
    .line 38
    move-result-object p0

    .line 39
    sget-object p1, Lactx;->a:Lactx;

    .line 40
    .line 41
    check-cast p0, Lagu;

    .line 42
    .line 43
    invoke-virtual {p0, p1}, Lagu;->b(Ljava/lang/Object;)Ljava/lang/Object;

    .line 44
    .line 45
    .line 46
    move-result-object p0

    .line 47
    goto :goto_0

    .line 48
    :cond_1
    check-cast p1, Ladci;

    .line 49
    .line 50
    check-cast p2, Lacvx;

    .line 51
    .line 52
    invoke-virtual {p0, p1, p2}, Lacwm;->c(Ljava/lang/Object;Lacvx;)Lacvx;

    .line 53
    .line 54
    .line 55
    move-result-object p0

    .line 56
    sget-object p1, Lactx;->a:Lactx;

    .line 57
    .line 58
    check-cast p0, Lagu;

    .line 59
    .line 60
    invoke-virtual {p0, p1}, Lagu;->b(Ljava/lang/Object;)Ljava/lang/Object;

    .line 61
    .line 62
    .line 63
    move-result-object p0

    .line 64
    goto :goto_0

    .line 65
    :cond_2
    check-cast p1, Ladci;

    .line 66
    .line 67
    check-cast p2, Lacvx;

    .line 68
    .line 69
    invoke-virtual {p0, p1, p2}, Lacwm;->c(Ljava/lang/Object;Lacvx;)Lacvx;

    .line 70
    .line 71
    .line 72
    move-result-object p0

    .line 73
    sget-object p1, Lactx;->a:Lactx;

    .line 74
    .line 75
    check-cast p0, Lagu;

    .line 76
    .line 77
    invoke-virtual {p0, p1}, Lagu;->b(Ljava/lang/Object;)Ljava/lang/Object;

    .line 78
    .line 79
    .line 80
    move-result-object p0

    .line 81
    goto :goto_0

    .line 82
    :cond_3
    check-cast p1, Lactx;

    .line 83
    .line 84
    check-cast p2, Lacvx;

    .line 85
    .line 86
    invoke-virtual {p0, p1, p2}, Lacwm;->c(Ljava/lang/Object;Lacvx;)Lacvx;

    .line 87
    .line 88
    .line 89
    move-result-object p0

    .line 90
    sget-object p1, Lactx;->a:Lactx;

    .line 91
    .line 92
    check-cast p0, Lagu;

    .line 93
    .line 94
    invoke-virtual {p0, p1}, Lagu;->b(Ljava/lang/Object;)Ljava/lang/Object;

    .line 95
    .line 96
    .line 97
    move-result-object p0

    .line 98
    :goto_0
    return-object p0
.end method

.method public final b(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 14

    .line 1
    iget v0, p0, Lagu;->$cid:I

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    if-eqz v0, :cond_10

    .line 5
    .line 6
    const/4 v2, 0x3

    .line 7
    const/4 v3, 0x2

    .line 8
    const/4 v4, 0x0

    .line 9
    const/4 v5, 0x1

    .line 10
    if-eq v0, v5, :cond_6

    .line 11
    .line 12
    if-eq v0, v3, :cond_4

    .line 13
    .line 14
    if-eq v0, v2, :cond_0

    .line 15
    .line 16
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 17
    .line 18
    .line 19
    iget-object p1, p0, Lagu;->c:Ljava/lang/Object;

    .line 20
    .line 21
    iget-object v0, p0, Lagu;->a:Ljava/lang/Object;

    .line 22
    .line 23
    iget-object p0, p0, Lagu;->b:Ljava/lang/Object;

    .line 24
    .line 25
    invoke-interface {p0, v0}, Lacxs;->a(Ljava/lang/Object;)Ljava/lang/Object;

    .line 26
    .line 27
    .line 28
    move-result-object p0

    .line 29
    invoke-interface {p1, v1}, Ladds;->t(Ljava/util/concurrent/CancellationException;)V

    .line 30
    .line 31
    .line 32
    return-object p0

    .line 33
    :cond_0
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 34
    .line 35
    .line 36
    iget-object p1, p0, Lagu;->a:Ljava/lang/Object;

    .line 37
    .line 38
    check-cast p1, Lmmz;

    .line 39
    .line 40
    iget-object v0, p1, Lmmz;->c:Lj$/util/Optional;

    .line 41
    .line 42
    invoke-virtual {v0}, Lj$/util/Optional;->get()Ljava/lang/Object;

    .line 43
    .line 44
    .line 45
    move-result-object v0

    .line 46
    check-cast v0, Lmmi;

    .line 47
    .line 48
    iget-object v0, p0, Lagu;->b:Ljava/lang/Object;

    .line 49
    .line 50
    const-string v2, "constraints"

    .line 51
    .line 52
    invoke-static {v0, v2}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 53
    .line 54
    .line 55
    iget-object p0, p0, Lagu;->c:Ljava/lang/Object;

    .line 56
    .line 57
    const-string v2, "publicKey"

    .line 58
    .line 59
    invoke-static {p0, v2}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 60
    .line 61
    .line 62
    sget-object v2, Lxnn;->d:Lxnn;

    .line 63
    .line 64
    sget v3, Lxmf;->a:I

    .line 65
    .line 66
    sget-object v3, Lxme;->a:Lxmc;

    .line 67
    .line 68
    invoke-interface {v3}, Lxmc;->f()Lxmd;

    .line 69
    .line 70
    .line 71
    move-result-object v3

    .line 72
    check-cast v0, Lzuw;

    .line 73
    .line 74
    iget-object v6, v0, Lzuw;->c:Ljava/lang/String;

    .line 75
    .line 76
    const-string v7, "getClientId(...)"

    .line 77
    .line 78
    invoke-static {v6, v7}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 79
    .line 80
    .line 81
    sget-object v7, Ladan;->a:Ljava/nio/charset/Charset;

    .line 82
    .line 83
    invoke-virtual {v6, v7}, Ljava/lang/String;->getBytes(Ljava/nio/charset/Charset;)[B

    .line 84
    .line 85
    .line 86
    move-result-object v6

    .line 87
    const-string v8, "getBytes(...)"

    .line 88
    .line 89
    invoke-static {v6, v8}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 90
    .line 91
    .line 92
    invoke-interface {v3, v6}, Lxmd;->k([B)V

    .line 93
    .line 94
    .line 95
    iget-object v6, v0, Lzuw;->d:Ljava/lang/String;

    .line 96
    .line 97
    const-string v8, "getSubClientId(...)"

    .line 98
    .line 99
    invoke-static {v6, v8}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 100
    .line 101
    .line 102
    invoke-virtual {v6, v7}, Ljava/lang/String;->getBytes(Ljava/nio/charset/Charset;)[B

    .line 103
    .line 104
    .line 105
    move-result-object v6

    .line 106
    const-string v8, "getBytes(...)"

    .line 107
    .line 108
    invoke-static {v6, v8}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 109
    .line 110
    .line 111
    invoke-interface {v3, v6}, Lxmd;->k([B)V

    .line 112
    .line 113
    .line 114
    check-cast p0, Laawg;

    .line 115
    .line 116
    invoke-virtual {p0}, Laawg;->A()[B

    .line 117
    .line 118
    .line 119
    move-result-object p0

    .line 120
    invoke-interface {v3, p0}, Lxmd;->k([B)V

    .line 121
    .line 122
    .line 123
    iget-object p0, v0, Lzuw;->e:Laaxu;

    .line 124
    .line 125
    invoke-interface {p0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 126
    .line 127
    .line 128
    move-result-object p0

    .line 129
    :goto_0
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 130
    .line 131
    .line 132
    move-result v0

    .line 133
    if-eqz v0, :cond_1

    .line 134
    .line 135
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 136
    .line 137
    .line 138
    move-result-object v0

    .line 139
    check-cast v0, Lzuv;

    .line 140
    .line 141
    iget-object v6, v0, Lzuv;->b:Ljava/lang/String;

    .line 142
    .line 143
    const-string v8, "getAttribute(...)"

    .line 144
    .line 145
    invoke-static {v6, v8}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 146
    .line 147
    .line 148
    invoke-virtual {v6, v7}, Ljava/lang/String;->getBytes(Ljava/nio/charset/Charset;)[B

    .line 149
    .line 150
    .line 151
    move-result-object v6

    .line 152
    const-string v8, "getBytes(...)"

    .line 153
    .line 154
    invoke-static {v6, v8}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 155
    .line 156
    .line 157
    invoke-interface {v3, v6}, Lxmd;->k([B)V

    .line 158
    .line 159
    .line 160
    iget-object v0, v0, Lzuv;->c:Ljava/lang/String;

    .line 161
    .line 162
    const-string v6, "getValue(...)"

    .line 163
    .line 164
    invoke-static {v0, v6}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 165
    .line 166
    .line 167
    invoke-virtual {v0, v7}, Ljava/lang/String;->getBytes(Ljava/nio/charset/Charset;)[B

    .line 168
    .line 169
    .line 170
    move-result-object v0

    .line 171
    const-string v6, "getBytes(...)"

    .line 172
    .line 173
    invoke-static {v0, v6}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 174
    .line 175
    .line 176
    invoke-interface {v3, v0}, Lxmd;->k([B)V

    .line 177
    .line 178
    .line 179
    goto :goto_0

    .line 180
    :cond_1
    iget-object v10, p1, Lmmz;->b:Landroid/content/Context;

    .line 181
    .line 182
    invoke-interface {v3}, Lxmd;->p()Lxmb;

    .line 183
    .line 184
    .line 185
    move-result-object p0

    .line 186
    invoke-virtual {p0}, Lxmb;->e()[B

    .line 187
    .line 188
    .line 189
    move-result-object p0

    .line 190
    invoke-virtual {v2, p0}, Lxnn;->j([B)Ljava/lang/String;

    .line 191
    .line 192
    .line 193
    move-result-object p0

    .line 194
    new-instance p1, Lactk;

    .line 195
    .line 196
    const-string v0, "blob_meta"

    .line 197
    .line 198
    invoke-direct {p1, v0, p0}, Lactk;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 199
    .line 200
    .line 201
    invoke-static {p1}, Lzws;->Z(Lactk;)Ljava/util/Map;

    .line 202
    .line 203
    .line 204
    move-result-object p0

    .line 205
    new-instance p1, Lnyp;

    .line 206
    .line 207
    invoke-static {v10}, Lvcz;->c(Landroid/content/Context;)V

    .line 208
    .line 209
    .line 210
    sget-object v0, Llqu;->a:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 211
    .line 212
    invoke-virtual {v0, v4, v5}, Ljava/util/concurrent/atomic/AtomicBoolean;->compareAndSet(ZZ)Z

    .line 213
    .line 214
    .line 215
    move-result v0

    .line 216
    if-eqz v0, :cond_3

    .line 217
    .line 218
    invoke-static {v10}, Labvu;->a(Landroid/content/Context;)Ljava/lang/String;

    .line 219
    .line 220
    .line 221
    move-result-object v8

    .line 222
    sget-object v0, Labvz;->a:Ljava/util/Set;

    .line 223
    .line 224
    invoke-static {v8}, Lvcw;->c(Ljava/lang/String;)Ljava/lang/String;

    .line 225
    .line 226
    .line 227
    move-result-object v2

    .line 228
    invoke-interface {v0, v2}, Ljava/util/Set;->contains(Ljava/lang/Object;)Z

    .line 229
    .line 230
    .line 231
    move-result v0

    .line 232
    invoke-static {v10}, Lvcz;->a(Landroid/content/Context;)Lvcz;

    .line 233
    .line 234
    .line 235
    move-result-object v2

    .line 236
    if-nez v2, :cond_2

    .line 237
    .line 238
    invoke-static {}, Lvcz;->d()V

    .line 239
    .line 240
    .line 241
    invoke-static {v4}, Lwcs;->bt(Z)V

    .line 242
    .line 243
    .line 244
    sget-object v0, Lybx;->a:Lycb;

    .line 245
    .line 246
    goto :goto_1

    .line 247
    :cond_2
    invoke-virtual {v2}, Lvcz;->e()Lucg;

    .line 248
    .line 249
    .line 250
    move-result-object v7

    .line 251
    invoke-virtual {v2}, Lvcz;->b()Lycf;

    .line 252
    .line 253
    .line 254
    move-result-object v9

    .line 255
    invoke-static {v0, v2, v9}, Lvge;->e(ZLvcz;Ljava/util/concurrent/Executor;)Lybv;

    .line 256
    .line 257
    .line 258
    move-result-object v0

    .line 259
    new-instance v6, Luoi;

    .line 260
    .line 261
    const/4 v11, 0x5

    .line 262
    invoke-direct/range {v6 .. v11}, Luoi;-><init>(Lucg;Ljava/lang/String;Ljava/util/concurrent/Executor;Landroid/content/Context;I)V

    .line 263
    .line 264
    .line 265
    invoke-virtual {v0, v6, v9}, Lybv;->x(Lyah;Ljava/util/concurrent/Executor;)Lybv;

    .line 266
    .line 267
    .line 268
    move-result-object v0

    .line 269
    new-instance v2, Lunm;

    .line 270
    .line 271
    const/16 v3, 0x8

    .line 272
    .line 273
    invoke-direct {v2, v3}, Lunm;-><init>(I)V

    .line 274
    .line 275
    .line 276
    invoke-virtual {v0, v2, v9}, Lybv;->w(Lwqz;Ljava/util/concurrent/Executor;)Lybv;

    .line 277
    .line 278
    .line 279
    :cond_3
    :goto_1
    invoke-static {v10}, Lqua;->y(Landroid/content/Context;)Lmmr;

    .line 280
    .line 281
    .line 282
    move-result-object v0

    .line 283
    invoke-direct {p1, v10, v0, v1}, Lnyp;-><init>(Ljava/lang/Object;Ljava/lang/Object;[B)V

    .line 284
    .line 285
    .line 286
    invoke-virtual {p1, p0}, Lnyp;->m(Ljava/util/Map;)Ljava/lang/String;

    .line 287
    .line 288
    .line 289
    move-result-object p0

    .line 290
    invoke-static {p0}, Laawg;->u(Ljava/lang/String;)Laawg;

    .line 291
    .line 292
    .line 293
    move-result-object p0

    .line 294
    const-string p1, "copyFromUtf8(...)"

    .line 295
    .line 296
    invoke-static {p0, p1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 297
    .line 298
    .line 299
    return-object p0

    .line 300
    :cond_4
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 301
    .line 302
    .line 303
    sget-object p1, Lkxb;->a:Lxhg;

    .line 304
    .line 305
    invoke-virtual {p1}, Lxgw;->b()Lxhu;

    .line 306
    .line 307
    .line 308
    move-result-object p1

    .line 309
    const-string v0, "com/google/android/apps/pixel/merlin/tiktok/mythweaver/client/impl/MythweaverClientImpl$MythweaverServiceConnection"

    .line 310
    .line 311
    const-string v1, "onServiceConnected$<anonymous>"

    .line 312
    .line 313
    const/16 v2, 0x2fd

    .line 314
    .line 315
    const-string v4, "MythweaverClientImpl.kt"

    .line 316
    .line 317
    invoke-interface {p1, v0, v1, v2, v4}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 318
    .line 319
    .line 320
    move-result-object p1

    .line 321
    check-cast p1, Lxhd;

    .line 322
    .line 323
    const-string v0, "ServiceConnection::onServiceConnected"

    .line 324
    .line 325
    invoke-interface {p1, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 326
    .line 327
    .line 328
    iget-object p1, p0, Lagu;->a:Ljava/lang/Object;

    .line 329
    .line 330
    new-instance v0, Lkws;

    .line 331
    .line 332
    invoke-static {p1}, Lacyo;->c(Ljava/lang/Object;)V

    .line 333
    .line 334
    .line 335
    move-object v1, p1

    .line 336
    check-cast v1, Lkwn;

    .line 337
    .line 338
    invoke-direct {v0, v1}, Lkws;-><init>(Lkwn;)V

    .line 339
    .line 340
    .line 341
    iget-object v1, p0, Lagu;->c:Ljava/lang/Object;

    .line 342
    .line 343
    check-cast v1, Lkxb;

    .line 344
    .line 345
    iget-object v2, v1, Lkxb;->h:Ladjd;

    .line 346
    .line 347
    invoke-virtual {v2, v0}, Ladjd;->e(Ljava/lang/Object;)V

    .line 348
    .line 349
    .line 350
    iget-object p0, p0, Lagu;->b:Ljava/lang/Object;

    .line 351
    .line 352
    check-cast p0, Lkwx;

    .line 353
    .line 354
    iget-object p0, p0, Lkwx;->b:Ladby;

    .line 355
    .line 356
    sget-object v0, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 357
    .line 358
    invoke-virtual {p0, v0}, Ladef;->S(Ljava/lang/Object;)Z

    .line 359
    .line 360
    .line 361
    iget-object p0, v1, Lkxb;->g:Ladbd;

    .line 362
    .line 363
    invoke-virtual {p0}, Ladbd;->a()Z

    .line 364
    .line 365
    .line 366
    move-result p0

    .line 367
    if-eqz p0, :cond_5

    .line 368
    .line 369
    iget-object p0, v1, Lkxb;->i:Lenj;

    .line 370
    .line 371
    check-cast p1, Lemk;

    .line 372
    .line 373
    invoke-virtual {p1}, Lemk;->a()Landroid/os/Parcel;

    .line 374
    .line 375
    .line 376
    move-result-object v0

    .line 377
    invoke-static {v0, p0}, Lemm;->d(Landroid/os/Parcel;Landroid/os/IInterface;)V

    .line 378
    .line 379
    .line 380
    invoke-virtual {p1, v3, v0}, Lemk;->D(ILandroid/os/Parcel;)V

    .line 381
    .line 382
    .line 383
    :cond_5
    sget-object p0, Lactx;->a:Lactx;

    .line 384
    .line 385
    return-object p0

    .line 386
    :cond_6
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 387
    .line 388
    .line 389
    iget-object p1, p0, Lagu;->c:Ljava/lang/Object;

    .line 390
    .line 391
    check-cast p1, Lacyw;

    .line 392
    .line 393
    iget-wide v6, p1, Lacyw;->a:J

    .line 394
    .line 395
    iget-object p1, p0, Lagu;->a:Ljava/lang/Object;

    .line 396
    .line 397
    move-object v8, p1

    .line 398
    check-cast v8, Lwb;

    .line 399
    .line 400
    iget-object v0, v8, Lwb;->c:Lwu;

    .line 401
    .line 402
    iget-object p0, p0, Lagu;->b:Ljava/lang/Object;

    .line 403
    .line 404
    if-nez v0, :cond_7

    .line 405
    .line 406
    new-instance p0, Lakk;

    .line 407
    .line 408
    const-string p1, "Camera is not active."

    .line 409
    .line 410
    invoke-direct {p0, p1}, Lakk;-><init>(Ljava/lang/String;)V

    .line 411
    .line 412
    .line 413
    invoke-virtual {v8, p0}, Lwb;->f(Ljava/lang/Exception;)V

    .line 414
    .line 415
    .line 416
    goto/16 :goto_4

    .line 417
    .line 418
    :cond_7
    iget-object v9, v8, Lwb;->b:Ljava/lang/Object;

    .line 419
    .line 420
    monitor-enter v9

    .line 421
    if-nez p0, :cond_8

    .line 422
    .line 423
    :try_start_0
    move-object v10, p1

    .line 424
    check-cast v10, Lwb;

    .line 425
    .line 426
    iget-wide v10, v10, Lwb;->e:J
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_1

    .line 427
    .line 428
    cmp-long v6, v6, v10

    .line 429
    .line 430
    if-eqz v6, :cond_8

    .line 431
    .line 432
    monitor-exit v9

    .line 433
    goto/16 :goto_4

    .line 434
    .line 435
    :cond_8
    :try_start_1
    new-instance v6, Lwa;

    .line 436
    .line 437
    move-object v7, p1

    .line 438
    check-cast v7, Lwb;

    .line 439
    .line 440
    iget v7, v7, Lwb;->f:I

    .line 441
    .line 442
    move-object v10, p1

    .line 443
    check-cast v10, Lwb;

    .line 444
    .line 445
    iget v10, v10, Lwb;->g:I

    .line 446
    .line 447
    move-object v11, p1

    .line 448
    check-cast v11, Lwb;

    .line 449
    .line 450
    iget-boolean v11, v11, Lwb;->h:Z

    .line 451
    .line 452
    move-object v12, p1

    .line 453
    check-cast v12, Lwb;

    .line 454
    .line 455
    iget-object v12, v12, Lwb;->i:Ljava/lang/Integer;

    .line 456
    .line 457
    if-nez v12, :cond_9

    .line 458
    .line 459
    move-object v12, p1

    .line 460
    check-cast v12, Lwb;

    .line 461
    .line 462
    iget-object v12, v12, Lwb;->j:Ljava/lang/Integer;

    .line 463
    .line 464
    if-nez v12, :cond_9

    .line 465
    .line 466
    move-object v12, v1

    .line 467
    :cond_9
    invoke-direct {v6, v7, v10, v11, v12}, Lwa;-><init>(IIZLjava/lang/Integer;)V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_1

    .line 468
    .line 469
    .line 470
    monitor-exit v9

    .line 471
    iget v7, v6, Lwa;->a:I

    .line 472
    .line 473
    iget-boolean v9, v6, Lwa;->c:Z

    .line 474
    .line 475
    iget-object v10, v6, Lwa;->d:Ljava/lang/Integer;

    .line 476
    .line 477
    invoke-virtual {v8, v7, v9, v10}, Lwb;->c(IZLjava/lang/Integer;)I

    .line 478
    .line 479
    .line 480
    move-result v7

    .line 481
    iget v6, v6, Lwa;->b:I

    .line 482
    .line 483
    const/4 v9, 0x4

    .line 484
    if-eq v6, v5, :cond_a

    .line 485
    .line 486
    if-ne v6, v2, :cond_a

    .line 487
    .line 488
    move v6, v2

    .line 489
    goto :goto_2

    .line 490
    :cond_a
    move v6, v9

    .line 491
    :goto_2
    new-array v2, v2, [Lactk;

    .line 492
    .line 493
    iget-object v10, v8, Lwb;->a:Lth;

    .line 494
    .line 495
    sget-object v11, Landroid/hardware/camera2/CaptureRequest;->CONTROL_AE_MODE:Landroid/hardware/camera2/CaptureRequest$Key;

    .line 496
    .line 497
    invoke-interface {v10}, Lth;->a()Lzk;

    .line 498
    .line 499
    .line 500
    move-result-object v12

    .line 501
    invoke-static {v12, v7}, La;->bH(Lzk;I)I

    .line 502
    .line 503
    .line 504
    move-result v7

    .line 505
    invoke-static {v7}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 506
    .line 507
    .line 508
    move-result-object v7

    .line 509
    new-instance v12, Lactk;

    .line 510
    .line 511
    invoke-direct {v12, v11, v7}, Lactk;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 512
    .line 513
    .line 514
    aput-object v12, v2, v4

    .line 515
    .line 516
    sget-object v7, Landroid/hardware/camera2/CaptureRequest;->CONTROL_AF_MODE:Landroid/hardware/camera2/CaptureRequest$Key;

    .line 517
    .line 518
    invoke-interface {v10}, Lth;->a()Lzk;

    .line 519
    .line 520
    .line 521
    move-result-object v11

    .line 522
    const-string v12, "<this>"

    .line 523
    .line 524
    invoke-static {v11, v12}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 525
    .line 526
    .line 527
    invoke-static {v11}, La;->bJ(Lzk;)Ljava/util/List;

    .line 528
    .line 529
    .line 530
    move-result-object v12

    .line 531
    invoke-static {v6}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 532
    .line 533
    .line 534
    move-result-object v13

    .line 535
    invoke-interface {v12, v13}, Ljava/util/List;->contains(Ljava/lang/Object;)Z

    .line 536
    .line 537
    .line 538
    move-result v12

    .line 539
    if-nez v12, :cond_c

    .line 540
    .line 541
    invoke-static {v11}, La;->bJ(Lzk;)Ljava/util/List;

    .line 542
    .line 543
    .line 544
    move-result-object v6

    .line 545
    invoke-static {v9}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 546
    .line 547
    .line 548
    move-result-object v12

    .line 549
    invoke-interface {v6, v12}, Ljava/util/List;->contains(Ljava/lang/Object;)Z

    .line 550
    .line 551
    .line 552
    move-result v6

    .line 553
    if-nez v6, :cond_d

    .line 554
    .line 555
    invoke-static {v11}, La;->bJ(Lzk;)Ljava/util/List;

    .line 556
    .line 557
    .line 558
    move-result-object v6

    .line 559
    invoke-static {v5}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 560
    .line 561
    .line 562
    move-result-object v9

    .line 563
    invoke-interface {v6, v9}, Ljava/util/List;->contains(Ljava/lang/Object;)Z

    .line 564
    .line 565
    .line 566
    move-result v6

    .line 567
    if-eqz v6, :cond_b

    .line 568
    .line 569
    move v9, v5

    .line 570
    goto :goto_3

    .line 571
    :cond_b
    move v9, v4

    .line 572
    goto :goto_3

    .line 573
    :cond_c
    move v9, v6

    .line 574
    :cond_d
    :goto_3
    invoke-static {v9}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 575
    .line 576
    .line 577
    move-result-object v6

    .line 578
    new-instance v9, Lactk;

    .line 579
    .line 580
    invoke-direct {v9, v7, v6}, Lactk;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 581
    .line 582
    .line 583
    aput-object v9, v2, v5

    .line 584
    .line 585
    sget-object v6, Landroid/hardware/camera2/CaptureRequest;->CONTROL_AWB_MODE:Landroid/hardware/camera2/CaptureRequest$Key;

    .line 586
    .line 587
    invoke-interface {v10}, Lth;->a()Lzk;

    .line 588
    .line 589
    .line 590
    move-result-object v7

    .line 591
    const-string v9, "<this>"

    .line 592
    .line 593
    invoke-static {v7, v9}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 594
    .line 595
    .line 596
    invoke-static {v7}, La;->bK(Lzk;)Ljava/util/List;

    .line 597
    .line 598
    .line 599
    move-result-object v9

    .line 600
    invoke-static {v5}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 601
    .line 602
    .line 603
    move-result-object v10

    .line 604
    invoke-interface {v9, v10}, Ljava/util/List;->contains(Ljava/lang/Object;)Z

    .line 605
    .line 606
    .line 607
    move-result v9

    .line 608
    if-nez v9, :cond_e

    .line 609
    .line 610
    invoke-static {v7}, La;->bK(Lzk;)Ljava/util/List;

    .line 611
    .line 612
    .line 613
    move-result-object v7

    .line 614
    invoke-interface {v7, v10}, Ljava/util/List;->contains(Ljava/lang/Object;)Z

    .line 615
    .line 616
    .line 617
    move-result v7

    .line 618
    if-eqz v7, :cond_f

    .line 619
    .line 620
    :cond_e
    move v4, v5

    .line 621
    :cond_f
    invoke-static {v4}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 622
    .line 623
    .line 624
    move-result-object v4

    .line 625
    new-instance v5, Lactk;

    .line 626
    .line 627
    invoke-direct {v5, v6, v4}, Lactk;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 628
    .line 629
    .line 630
    aput-object v5, v2, v3

    .line 631
    .line 632
    invoke-static {v2}, Lzws;->aa([Lactk;)Ljava/util/Map;

    .line 633
    .line 634
    .line 635
    move-result-object v2

    .line 636
    :try_start_2
    sget-object v4, Lwt;->b:Lwt;

    .line 637
    .line 638
    sget-object v5, Lws;->b:Laqy;

    .line 639
    .line 640
    check-cast p0, Lahe;

    .line 641
    .line 642
    invoke-interface {v0, v2, v4, v5, p0}, Lwu;->m(Ljava/util/Map;Lwt;Laqy;Lahe;)Ladco;

    .line 643
    .line 644
    .line 645
    move-result-object p0

    .line 646
    move-object v0, p1

    .line 647
    check-cast v0, Lwb;

    .line 648
    .line 649
    iget-object v2, v0, Lwb;->b:Ljava/lang/Object;

    .line 650
    .line 651
    monitor-enter v2
    :try_end_2
    .catch Ljava/lang/Exception; {:try_start_2 .. :try_end_2} :catch_0

    .line 652
    :try_start_3
    move-object v0, p1

    .line 653
    check-cast v0, Lwb;

    .line 654
    .line 655
    iget-object v0, v0, Lwb;->d:Ljava/util/List;

    .line 656
    .line 657
    invoke-static {v0}, Lzws;->bd(Ljava/lang/Iterable;)Ljava/util/List;

    .line 658
    .line 659
    .line 660
    move-result-object v0
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_0

    .line 661
    :try_start_4
    monitor-exit v2

    .line 662
    new-instance v2, Lpw;

    .line 663
    .line 664
    invoke-direct {v2, v0, p1, v3, v1}, Lpw;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 665
    .line 666
    .line 667
    invoke-interface {p0, v2}, Ladco;->z(Lacxs;)V

    .line 668
    .line 669
    .line 670
    goto :goto_4

    .line 671
    :catchall_0
    move-exception v0

    .line 672
    move-object p0, v0

    .line 673
    monitor-exit v2

    .line 674
    throw p0
    :try_end_4
    .catch Ljava/lang/Exception; {:try_start_4 .. :try_end_4} :catch_0

    .line 675
    :catch_0
    move-exception v0

    .line 676
    move-object p0, v0

    .line 677
    invoke-virtual {v8, p0}, Lwb;->f(Ljava/lang/Exception;)V

    .line 678
    .line 679
    .line 680
    :goto_4
    sget-object p0, Lactx;->a:Lactx;

    .line 681
    .line 682
    goto :goto_5

    .line 683
    :catchall_1
    move-exception v0

    .line 684
    move-object p0, v0

    .line 685
    monitor-exit v9

    .line 686
    throw p0

    .line 687
    :cond_10
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 688
    .line 689
    .line 690
    iget-object p1, p0, Lagu;->a:Ljava/lang/Object;

    .line 691
    .line 692
    check-cast p1, Lacyx;

    .line 693
    .line 694
    iput-object v1, p1, Lacyx;->a:Ljava/lang/Object;

    .line 695
    .line 696
    iget-object p1, p0, Lagu;->b:Ljava/lang/Object;

    .line 697
    .line 698
    check-cast p1, Lacyx;

    .line 699
    .line 700
    iput-object v1, p1, Lacyx;->a:Ljava/lang/Object;

    .line 701
    .line 702
    iget-object p0, p0, Lagu;->c:Ljava/lang/Object;

    .line 703
    .line 704
    check-cast p0, Lacyx;

    .line 705
    .line 706
    iput-object v1, p0, Lacyx;->a:Ljava/lang/Object;

    .line 707
    .line 708
    sget-object p0, Lactx;->a:Lactx;

    .line 709
    .line 710
    :goto_5
    return-object p0
.end method

.method public final c(Ljava/lang/Object;Lacvx;)Lacvx;
    .locals 6

    .line 1
    iget p1, p0, Lagu;->$cid:I

    .line 2
    .line 3
    if-eqz p1, :cond_3

    .line 4
    .line 5
    const/4 v0, 0x1

    .line 6
    if-eq p1, v0, :cond_2

    .line 7
    .line 8
    const/4 v0, 0x2

    .line 9
    if-eq p1, v0, :cond_1

    .line 10
    .line 11
    const/4 v0, 0x3

    .line 12
    if-eq p1, v0, :cond_0

    .line 13
    .line 14
    new-instance v0, Lagu;

    .line 15
    .line 16
    iget-object v1, p0, Lagu;->b:Ljava/lang/Object;

    .line 17
    .line 18
    iget-object p1, p0, Lagu;->a:Ljava/lang/Object;

    .line 19
    .line 20
    iget-object p0, p0, Lagu;->c:Ljava/lang/Object;

    .line 21
    .line 22
    move-object v3, p0

    .line 23
    check-cast v3, Laddu;

    .line 24
    .line 25
    move-object v2, p1

    .line 26
    check-cast v2, Landroid/os/CancellationSignal;

    .line 27
    .line 28
    const/4 v5, 0x4

    .line 29
    move-object v4, p2

    .line 30
    invoke-direct/range {v0 .. v5}, Lagu;-><init>(Lacxs;Landroid/os/CancellationSignal;Laddu;Lacvx;I)V

    .line 31
    .line 32
    .line 33
    goto :goto_0

    .line 34
    :cond_0
    move-object v4, p2

    .line 35
    iget-object p1, p0, Lagu;->a:Ljava/lang/Object;

    .line 36
    .line 37
    iget-object p2, p0, Lagu;->b:Ljava/lang/Object;

    .line 38
    .line 39
    iget-object p0, p0, Lagu;->c:Ljava/lang/Object;

    .line 40
    .line 41
    new-instance v0, Lagu;

    .line 42
    .line 43
    move-object v3, p0

    .line 44
    check-cast v3, Laawg;

    .line 45
    .line 46
    move-object v2, p2

    .line 47
    check-cast v2, Lzuw;

    .line 48
    .line 49
    move-object v1, p1

    .line 50
    check-cast v1, Lmmz;

    .line 51
    .line 52
    const/4 v5, 0x3

    .line 53
    invoke-direct/range {v0 .. v5}, Lagu;-><init>(Lmmz;Lzuw;Laawg;Lacvx;I)V

    .line 54
    .line 55
    .line 56
    goto :goto_0

    .line 57
    :cond_1
    move-object v4, p2

    .line 58
    iget-object p1, p0, Lagu;->c:Ljava/lang/Object;

    .line 59
    .line 60
    iget-object p2, p0, Lagu;->a:Ljava/lang/Object;

    .line 61
    .line 62
    iget-object p0, p0, Lagu;->b:Ljava/lang/Object;

    .line 63
    .line 64
    new-instance v0, Lagu;

    .line 65
    .line 66
    move-object v3, p0

    .line 67
    check-cast v3, Lkwx;

    .line 68
    .line 69
    move-object v2, p2

    .line 70
    check-cast v2, Lkwn;

    .line 71
    .line 72
    move-object v1, p1

    .line 73
    check-cast v1, Lkxb;

    .line 74
    .line 75
    const/4 v5, 0x2

    .line 76
    invoke-direct/range {v0 .. v5}, Lagu;-><init>(Lkxb;Lkwn;Lkwx;Lacvx;I)V

    .line 77
    .line 78
    .line 79
    goto :goto_0

    .line 80
    :cond_2
    move-object v4, p2

    .line 81
    iget-object p1, p0, Lagu;->a:Ljava/lang/Object;

    .line 82
    .line 83
    iget-object p2, p0, Lagu;->c:Ljava/lang/Object;

    .line 84
    .line 85
    iget-object p0, p0, Lagu;->b:Ljava/lang/Object;

    .line 86
    .line 87
    new-instance v0, Lagu;

    .line 88
    .line 89
    move-object v3, p0

    .line 90
    check-cast v3, Lahe;

    .line 91
    .line 92
    move-object v2, p2

    .line 93
    check-cast v2, Lacyw;

    .line 94
    .line 95
    move-object v1, p1

    .line 96
    check-cast v1, Lwb;

    .line 97
    .line 98
    const/4 v5, 0x1

    .line 99
    invoke-direct/range {v0 .. v5}, Lagu;-><init>(Lwb;Lacyw;Lahe;Lacvx;I)V

    .line 100
    .line 101
    .line 102
    goto :goto_0

    .line 103
    :cond_3
    move-object v4, p2

    .line 104
    iget-object p1, p0, Lagu;->a:Ljava/lang/Object;

    .line 105
    .line 106
    iget-object p2, p0, Lagu;->b:Ljava/lang/Object;

    .line 107
    .line 108
    iget-object p0, p0, Lagu;->c:Ljava/lang/Object;

    .line 109
    .line 110
    new-instance v0, Lagu;

    .line 111
    .line 112
    move-object v3, p0

    .line 113
    check-cast v3, Lacyx;

    .line 114
    .line 115
    move-object v2, p2

    .line 116
    check-cast v2, Lacyx;

    .line 117
    .line 118
    move-object v1, p1

    .line 119
    check-cast v1, Lacyx;

    .line 120
    .line 121
    const/4 v5, 0x0

    .line 122
    invoke-direct/range {v0 .. v5}, Lagu;-><init>(Lacyx;Lacyx;Lacyx;Lacvx;I)V

    .line 123
    .line 124
    .line 125
    :goto_0
    return-object v0
.end method
