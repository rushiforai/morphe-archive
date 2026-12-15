.class public final Lgex;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lybn;


# instance fields
.field private final synthetic $cid:I

.field final synthetic a:Ljava/lang/Object;

.field final synthetic b:Ljava/lang/Object;


# direct methods
.method public constructor <init>(Lfxw;Ljava/util/Locale;I)V
    .locals 0

    .line 1
    iput p3, p0, Lgex;->$cid:I

    .line 2
    .line 3
    iput-object p2, p0, Lgex;->a:Ljava/lang/Object;

    .line 4
    .line 5
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 6
    .line 7
    .line 8
    iput-object p1, p0, Lgex;->b:Ljava/lang/Object;

    .line 9
    .line 10
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 11
    .line 12
    .line 13
    return-void
.end method

.method public constructor <init>(Lgey;Ljava/lang/String;I)V
    .locals 0

    .line 15
    iput p3, p0, Lgex;->$cid:I

    iput-object p2, p0, Lgex;->a:Ljava/lang/Object;

    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object p1, p0, Lgex;->b:Ljava/lang/Object;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method

.method public constructor <init>(Lgfn;Ljava/util/Locale;I)V
    .locals 0

    .line 16
    iput p3, p0, Lgex;->$cid:I

    iput-object p2, p0, Lgex;->a:Ljava/lang/Object;

    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object p1, p0, Lgex;->b:Ljava/lang/Object;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method

.method public constructor <init>(Lksp;Landroid/util/Pair;I)V
    .locals 0

    .line 17
    iput p3, p0, Lgex;->$cid:I

    iput-object p2, p0, Lgex;->b:Ljava/lang/Object;

    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object p1, p0, Lgex;->a:Ljava/lang/Object;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method

.method public constructor <init>(Locn;Lycb;I)V
    .locals 0

    .line 18
    iput p3, p0, Lgex;->$cid:I

    iput-object p2, p0, Lgex;->a:Ljava/lang/Object;

    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object p1, p0, Lgex;->b:Ljava/lang/Object;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method

.method public constructor <init>(Lqbo;Lqbn;I)V
    .locals 0

    .line 19
    iput p3, p0, Lgex;->$cid:I

    iput-object p2, p0, Lgex;->b:Ljava/lang/Object;

    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object p1, p0, Lgex;->a:Ljava/lang/Object;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method

.method public constructor <init>(Lqva;Lqur;I)V
    .locals 0

    .line 20
    iput p3, p0, Lgex;->$cid:I

    iput-object p2, p0, Lgex;->b:Ljava/lang/Object;

    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object p1, p0, Lgex;->a:Ljava/lang/Object;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method

.method public constructor <init>(Lsbw;Lqhw;I)V
    .locals 0

    .line 21
    iput p3, p0, Lgex;->$cid:I

    iput-object p2, p0, Lgex;->b:Ljava/lang/Object;

    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object p1, p0, Lgex;->a:Ljava/lang/Object;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method

.method public constructor <init>(Ltsp;Ljava/lang/Runnable;Ljava/lang/Runnable;I)V
    .locals 0

    .line 22
    iput p4, p0, Lgex;->$cid:I

    iput-object p2, p0, Lgex;->a:Ljava/lang/Object;

    iput-object p3, p0, Lgex;->b:Ljava/lang/Object;

    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method

.method public constructor <init>(Lyap;Ljava/util/concurrent/Executor;I)V
    .locals 0

    .line 14
    iput p3, p0, Lgex;->$cid:I

    iput-object p1, p0, Lgex;->b:Ljava/lang/Object;

    iput-object p2, p0, Lgex;->a:Ljava/lang/Object;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method

.method private final c()V
    .locals 2

    .line 1
    iget-object v0, p0, Lgex;->b:Ljava/lang/Object;

    .line 2
    .line 3
    check-cast v0, Locn;

    .line 4
    .line 5
    iget-object v1, v0, Locn;->d:Lycb;

    .line 6
    .line 7
    iget-object p0, p0, Lgex;->a:Ljava/lang/Object;

    .line 8
    .line 9
    if-ne v1, p0, :cond_0

    .line 10
    .line 11
    const/4 p0, 0x0

    .line 12
    iput-object p0, v0, Locn;->d:Lycb;

    .line 13
    .line 14
    :cond_0
    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/Throwable;)V
    .locals 12

    .line 1
    iget v0, p0, Lgex;->$cid:I

    .line 2
    .line 3
    const/4 v1, 0x1

    .line 4
    const/4 v2, 0x0

    .line 5
    const-string v3, "onFailure"

    .line 6
    .line 7
    move-object v9, p1

    .line 8
    packed-switch v0, :pswitch_data_0

    .line 9
    .line 10
    .line 11
    return-void

    .line 12
    :pswitch_0
    iget-object p0, p0, Lgex;->b:Ljava/lang/Object;

    .line 13
    .line 14
    invoke-interface {p0}, Ljava/lang/Runnable;->run()V

    .line 15
    .line 16
    .line 17
    return-void

    .line 18
    :pswitch_1
    sget-object v0, Lsbw;->a:Lxhg;

    .line 19
    .line 20
    invoke-virtual {v0}, Lxgw;->c()Lxhu;

    .line 21
    .line 22
    .line 23
    move-result-object v3

    .line 24
    const/16 v7, 0x58

    .line 25
    .line 26
    const-string v8, "StorageWriterCacheWrapper.java"

    .line 27
    .line 28
    const-string v4, "Failed to get storage writer, clear cached items and stop caching anymore."

    .line 29
    .line 30
    const-string v5, "com/google/android/libraries/inputmethod/trainingcache/producer/processormanager/StorageWriterCacheWrapper$1"

    .line 31
    .line 32
    const-string v6, "onFailure"

    .line 33
    .line 34
    move-object v9, p1

    .line 35
    invoke-static/range {v3 .. v9}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 36
    .line 37
    .line 38
    iget-object p1, p0, Lgex;->a:Ljava/lang/Object;

    .line 39
    .line 40
    check-cast p1, Lsbw;

    .line 41
    .line 42
    invoke-virtual {p1}, Lsbw;->a()Lwxm;

    .line 43
    .line 44
    .line 45
    sget-object p1, Lsbl;->N:Lsbl;

    .line 46
    .line 47
    const/4 v0, -0x1

    .line 48
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 49
    .line 50
    .line 51
    move-result-object v0

    .line 52
    new-array v1, v1, [Ljava/lang/Object;

    .line 53
    .line 54
    aput-object v0, v1, v2

    .line 55
    .line 56
    iget-object p0, p0, Lgex;->b:Ljava/lang/Object;

    .line 57
    .line 58
    invoke-interface {p0, p1, v1}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 59
    .line 60
    .line 61
    return-void

    .line 62
    :pswitch_2
    sget-object p1, Lqva;->a:Lxhg;

    .line 63
    .line 64
    invoke-virtual {p1}, Lxgw;->c()Lxhu;

    .line 65
    .line 66
    .line 67
    move-result-object v3

    .line 68
    const/16 v7, 0x150

    .line 69
    .line 70
    const-string v8, "PhenotypeModule.java"

    .line 71
    .line 72
    const-string v4, "Failed to fetch flags"

    .line 73
    .line 74
    const-string v5, "com/google/android/libraries/inputmethod/phenotype/PhenotypeModule$3"

    .line 75
    .line 76
    const-string v6, "onFailure"

    .line 77
    .line 78
    invoke-static/range {v3 .. v9}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 79
    .line 80
    .line 81
    invoke-virtual {v9}, Ljava/lang/Throwable;->getMessage()Ljava/lang/String;

    .line 82
    .line 83
    .line 84
    move-result-object p1

    .line 85
    iget-object v0, p0, Lgex;->b:Ljava/lang/Object;

    .line 86
    .line 87
    iget-object p0, p0, Lgex;->a:Ljava/lang/Object;

    .line 88
    .line 89
    check-cast p0, Lqva;

    .line 90
    .line 91
    check-cast v0, Lqur;

    .line 92
    .line 93
    invoke-virtual {p0, v0, v2, p1}, Lqva;->d(Lqur;ZLjava/lang/String;)V

    .line 94
    .line 95
    .line 96
    return-void

    .line 97
    :pswitch_3
    instance-of p1, v9, Ljava/util/concurrent/CancellationException;

    .line 98
    .line 99
    const/4 v0, 0x3

    .line 100
    const/4 v11, 0x2

    .line 101
    move-object v10, v9

    .line 102
    const-string v9, "DownloadManager.java"

    .line 103
    .line 104
    if-eqz p1, :cond_0

    .line 105
    .line 106
    sget-object p1, Lqbo;->a:Lxhg;

    .line 107
    .line 108
    invoke-virtual {p1}, Lxgw;->b()Lxhu;

    .line 109
    .line 110
    .line 111
    move-result-object p1

    .line 112
    check-cast p1, Lxhd;

    .line 113
    .line 114
    const-string v4, "com/google/android/libraries/inputmethod/mdd/DownloadManager$4"

    .line 115
    .line 116
    const/16 v5, 0x2c6

    .line 117
    .line 118
    invoke-interface {p1, v4, v3, v5, v9}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 119
    .line 120
    .line 121
    move-result-object p1

    .line 122
    check-cast p1, Lxhd;

    .line 123
    .line 124
    iget-object v3, p0, Lgex;->b:Ljava/lang/Object;

    .line 125
    .line 126
    check-cast v3, Lqbn;

    .line 127
    .line 128
    iget-object v4, v3, Lqbn;->a:Ljava/lang/String;

    .line 129
    .line 130
    const-string v5, "download for %s is cancelled"

    .line 131
    .line 132
    invoke-interface {p1, v5, v4}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 133
    .line 134
    .line 135
    iget-object p0, p0, Lgex;->a:Ljava/lang/Object;

    .line 136
    .line 137
    sget-object p1, Lqcf;->e:Lqcf;

    .line 138
    .line 139
    iget v5, v3, Lqbn;->b:I

    .line 140
    .line 141
    invoke-static {v5}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 142
    .line 143
    .line 144
    move-result-object v5

    .line 145
    new-array v0, v0, [Ljava/lang/Object;

    .line 146
    .line 147
    aput-object v5, v0, v1

    .line 148
    .line 149
    iget-object v1, v3, Lqbn;->d:Lqbp;

    .line 150
    .line 151
    aput-object v4, v0, v2

    .line 152
    .line 153
    aput-object v1, v0, v11

    .line 154
    .line 155
    check-cast p0, Lqbo;

    .line 156
    .line 157
    iget-object p0, p0, Lqbo;->f:Lqhw;

    .line 158
    .line 159
    invoke-interface {p0, p1, v0}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 160
    .line 161
    .line 162
    return-void

    .line 163
    :cond_0
    sget-object p1, Lqbo;->a:Lxhg;

    .line 164
    .line 165
    invoke-virtual {p1}, Lxgw;->c()Lxhu;

    .line 166
    .line 167
    .line 168
    move-result-object v3

    .line 169
    iget-object p1, p0, Lgex;->b:Ljava/lang/Object;

    .line 170
    .line 171
    check-cast p1, Lqbn;

    .line 172
    .line 173
    iget-object v5, p1, Lqbn;->a:Ljava/lang/String;

    .line 174
    .line 175
    const-string v7, "onFailure"

    .line 176
    .line 177
    const/16 v8, 0x2ce

    .line 178
    .line 179
    const-string v4, "error downloading %s"

    .line 180
    .line 181
    const-string v6, "com/google/android/libraries/inputmethod/mdd/DownloadManager$4"

    .line 182
    .line 183
    invoke-static/range {v3 .. v10}, La;->cl(Lxhu;Ljava/lang/String;Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 184
    .line 185
    .line 186
    move-object v9, v10

    .line 187
    iget-object p0, p0, Lgex;->a:Ljava/lang/Object;

    .line 188
    .line 189
    sget-object v3, Lqcf;->c:Lqcf;

    .line 190
    .line 191
    iget v4, p1, Lqbn;->b:I

    .line 192
    .line 193
    invoke-static {v4}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 194
    .line 195
    .line 196
    move-result-object v4

    .line 197
    const/4 v6, 0x4

    .line 198
    new-array v6, v6, [Ljava/lang/Object;

    .line 199
    .line 200
    aput-object v4, v6, v1

    .line 201
    .line 202
    iget-object p1, p1, Lqbn;->d:Lqbp;

    .line 203
    .line 204
    aput-object v5, v6, v2

    .line 205
    .line 206
    aput-object p1, v6, v11

    .line 207
    .line 208
    aput-object v9, v6, v0

    .line 209
    .line 210
    check-cast p0, Lqbo;

    .line 211
    .line 212
    iget-object p0, p0, Lqbo;->f:Lqhw;

    .line 213
    .line 214
    invoke-interface {p0, v3, v6}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 215
    .line 216
    .line 217
    goto :goto_0

    .line 218
    :pswitch_4
    invoke-direct {p0}, Lgex;->c()V

    .line 219
    .line 220
    .line 221
    goto :goto_0

    .line 222
    :pswitch_5
    sget-object p0, Lksp;->a:Lxhg;

    .line 223
    .line 224
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 225
    .line 226
    .line 227
    move-result-object v3

    .line 228
    const/16 v7, 0x1f5

    .line 229
    .line 230
    const-string v8, "SpeechPackManager.java"

    .line 231
    .line 232
    const-string v4, "updatePackSetCacheAsync() : Update failed"

    .line 233
    .line 234
    const-string v5, "com/google/android/apps/inputmethod/libs/voiceime/backend/SpeechPackManager$4"

    .line 235
    .line 236
    const-string v6, "onFailure"

    .line 237
    .line 238
    invoke-static/range {v3 .. v9}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 239
    .line 240
    .line 241
    goto :goto_0

    .line 242
    :pswitch_6
    sget-object p1, Lgfn;->a:Lxhg;

    .line 243
    .line 244
    invoke-virtual {p1}, Lxgw;->c()Lxhu;

    .line 245
    .line 246
    .line 247
    move-result-object p1

    .line 248
    check-cast p1, Lxhd;

    .line 249
    .line 250
    invoke-interface {p1, v9}, Lxhd;->i(Ljava/lang/Throwable;)Lxhu;

    .line 251
    .line 252
    .line 253
    move-result-object p1

    .line 254
    check-cast p1, Lxhd;

    .line 255
    .line 256
    const/16 v0, 0x107

    .line 257
    .line 258
    const-string v1, "DelightKlpDownloader.java"

    .line 259
    .line 260
    const-string v2, "com/google/android/apps/inputmethod/libs/delightklpdownloader/DelightKlpDownloader$2"

    .line 261
    .line 262
    invoke-interface {p1, v2, v3, v0, v1}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 263
    .line 264
    .line 265
    move-result-object p1

    .line 266
    check-cast p1, Lxhd;

    .line 267
    .line 268
    const-string v0, "Error downloading klp for %s"

    .line 269
    .line 270
    iget-object p0, p0, Lgex;->a:Ljava/lang/Object;

    .line 271
    .line 272
    invoke-interface {p1, v0, p0}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 273
    .line 274
    .line 275
    goto :goto_0

    .line 276
    :pswitch_7
    iget-object p0, p0, Lgex;->b:Ljava/lang/Object;

    .line 277
    .line 278
    check-cast p0, Lfxw;

    .line 279
    .line 280
    iget-object p0, p0, Lfxw;->c:Lxin;

    .line 281
    .line 282
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 283
    .line 284
    .line 285
    move-result-object p0

    .line 286
    check-cast p0, Lxij;

    .line 287
    .line 288
    invoke-interface {p0, v9}, Lxij;->i(Ljava/lang/Throwable;)Lxhu;

    .line 289
    .line 290
    .line 291
    move-result-object p0

    .line 292
    check-cast p0, Lxij;

    .line 293
    .line 294
    const/16 p1, 0x1d4

    .line 295
    .line 296
    const-string v0, "AbstractModelManager.java"

    .line 297
    .line 298
    const-string v1, "com/google/android/apps/inputmethod/libs/crank/modelmanager/AbstractModelManager$1"

    .line 299
    .line 300
    invoke-interface {p0, v1, v3, p1, v0}, Lxij;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 301
    .line 302
    .line 303
    move-result-object p0

    .line 304
    check-cast p0, Lxij;

    .line 305
    .line 306
    const-string p1, "sync()"

    .line 307
    .line 308
    invoke-interface {p0, p1}, Lxij;->t(Ljava/lang/String;)V

    .line 309
    .line 310
    .line 311
    goto :goto_0

    .line 312
    :pswitch_8
    sget-object p0, Lgey;->j:Lxin;

    .line 313
    .line 314
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 315
    .line 316
    .line 317
    move-result-object p0

    .line 318
    check-cast p0, Lxij;

    .line 319
    .line 320
    invoke-interface {p0, v9}, Lxij;->i(Ljava/lang/Throwable;)Lxhu;

    .line 321
    .line 322
    .line 323
    move-result-object p0

    .line 324
    check-cast p0, Lxij;

    .line 325
    .line 326
    const/16 p1, 0x1bc

    .line 327
    .line 328
    const-string v0, "SuperDelightManager.java"

    .line 329
    .line 330
    const-string v1, "com/google/android/apps/inputmethod/libs/delight5/superpacks/SuperDelightManager$2"

    .line 331
    .line 332
    invoke-interface {p0, v1, v3, p1, v0}, Lxij;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 333
    .line 334
    .line 335
    move-result-object p0

    .line 336
    check-cast p0, Lxij;

    .line 337
    .line 338
    invoke-interface {p0}, Lxij;->r()V

    .line 339
    .line 340
    .line 341
    :goto_0
    return-void

    .line 342
    nop

    .line 343
    :pswitch_data_0
    .packed-switch 0x0
        :pswitch_8
        :pswitch_7
        :pswitch_6
        :pswitch_5
        :pswitch_4
        :pswitch_3
        :pswitch_2
        :pswitch_1
        :pswitch_0
    .end packed-switch
.end method

.method public final synthetic b(Ljava/lang/Object;)V
    .locals 13

    .line 1
    iget v0, p0, Lgex;->$cid:I

    .line 2
    .line 3
    const/4 v1, 0x2

    .line 4
    const/4 v2, 0x0

    .line 5
    const/4 v3, 0x1

    .line 6
    const/4 v4, 0x0

    .line 7
    packed-switch v0, :pswitch_data_0

    .line 8
    .line 9
    .line 10
    iget-object v0, p0, Lgex;->a:Ljava/lang/Object;

    .line 11
    .line 12
    iget-object p0, p0, Lgex;->b:Ljava/lang/Object;

    .line 13
    .line 14
    check-cast p0, Lyap;

    .line 15
    .line 16
    iget-object p0, p0, Lyap;->c:Lyan;

    .line 17
    .line 18
    iget-object p0, p0, Lyan;->b:Lyal;

    .line 19
    .line 20
    iget-object p0, p0, Lyal;->a:Lzww;

    .line 21
    .line 22
    check-cast p1, Ljava/lang/AutoCloseable;

    .line 23
    .line 24
    invoke-virtual {p0, p1, v0}, Lzww;->b(Ljava/lang/Object;Ljava/util/concurrent/Executor;)V

    .line 25
    .line 26
    .line 27
    return-void

    .line 28
    :pswitch_0
    check-cast p1, Lcwc;

    .line 29
    .line 30
    iget-object p0, p0, Lgex;->a:Ljava/lang/Object;

    .line 31
    .line 32
    invoke-interface {p0}, Ljava/lang/Runnable;->run()V

    .line 33
    .line 34
    .line 35
    return-void

    .line 36
    :pswitch_1
    iget-object v0, p0, Lgex;->a:Ljava/lang/Object;

    .line 37
    .line 38
    move-object v5, p1

    .line 39
    check-cast v5, Lscy;

    .line 40
    .line 41
    check-cast v0, Lsbw;

    .line 42
    .line 43
    iput-object v5, v0, Lsbw;->b:Lscy;

    .line 44
    .line 45
    invoke-virtual {v0}, Lsbw;->a()Lwxm;

    .line 46
    .line 47
    .line 48
    move-result-object p1

    .line 49
    sget-object v0, Lsbl;->N:Lsbl;

    .line 50
    .line 51
    if-eqz p1, :cond_0

    .line 52
    .line 53
    invoke-virtual {p1}, Lwxr;->size()I

    .line 54
    .line 55
    .line 56
    move-result v1

    .line 57
    goto :goto_0

    .line 58
    :cond_0
    move v1, v4

    .line 59
    :goto_0
    iget-object p0, p0, Lgex;->b:Ljava/lang/Object;

    .line 60
    .line 61
    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 62
    .line 63
    .line 64
    move-result-object v1

    .line 65
    new-array v3, v3, [Ljava/lang/Object;

    .line 66
    .line 67
    aput-object v1, v3, v4

    .line 68
    .line 69
    invoke-interface {p0, v0, v3}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 70
    .line 71
    .line 72
    if-eqz p1, :cond_d

    .line 73
    .line 74
    invoke-virtual {p1}, Lwxr;->isEmpty()Z

    .line 75
    .line 76
    .line 77
    move-result p0

    .line 78
    if-nez p0, :cond_d

    .line 79
    .line 80
    sget-object p0, Lsbw;->a:Lxhg;

    .line 81
    .line 82
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 83
    .line 84
    .line 85
    move-result-object p0

    .line 86
    check-cast p0, Lxhd;

    .line 87
    .line 88
    const-string v0, "com/google/android/libraries/inputmethod/trainingcache/producer/processormanager/StorageWriterCacheWrapper$1"

    .line 89
    .line 90
    const-string v1, "onSuccess"

    .line 91
    .line 92
    const/16 v3, 0x40

    .line 93
    .line 94
    const-string v4, "StorageWriterCacheWrapper.java"

    .line 95
    .line 96
    invoke-interface {p0, v0, v1, v3, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 97
    .line 98
    .line 99
    move-result-object p0

    .line 100
    check-cast p0, Lxhd;

    .line 101
    .line 102
    invoke-virtual {p1}, Lwxr;->size()I

    .line 103
    .line 104
    .line 105
    move-result v0

    .line 106
    const-string v1, "Logging %d cached items to the storage writer."

    .line 107
    .line 108
    invoke-interface {p0, v1, v0}, Lxhd;->u(Ljava/lang/String;I)V

    .line 109
    .line 110
    .line 111
    invoke-virtual {p1}, Lwxr;->iterator()Ljava/util/Iterator;

    .line 112
    .line 113
    .line 114
    move-result-object p0

    .line 115
    :goto_1
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 116
    .line 117
    .line 118
    move-result p1

    .line 119
    if-eqz p1, :cond_d

    .line 120
    .line 121
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 122
    .line 123
    .line 124
    move-result-object p1

    .line 125
    check-cast p1, Lsbv;

    .line 126
    .line 127
    iget-object v0, p1, Lsbv;->c:[B

    .line 128
    .line 129
    if-nez v0, :cond_2

    .line 130
    .line 131
    iget-object v0, p1, Lsbv;->b:Laayi;

    .line 132
    .line 133
    if-eqz v0, :cond_1

    .line 134
    .line 135
    invoke-interface {v0}, Laayi;->j()[B

    .line 136
    .line 137
    .line 138
    move-result-object v0

    .line 139
    goto :goto_2

    .line 140
    :cond_1
    move-object v7, v2

    .line 141
    goto :goto_3

    .line 142
    :cond_2
    :goto_2
    move-object v7, v0

    .line 143
    :goto_3
    if-eqz v7, :cond_3

    .line 144
    .line 145
    iget-object v6, p1, Lsbv;->a:Lrdg;

    .line 146
    .line 147
    iget-object v8, p1, Lsbv;->d:Lrdp;

    .line 148
    .line 149
    iget-object v9, p1, Lsbv;->e:Lj$/time/Instant;

    .line 150
    .line 151
    iget-wide v10, p1, Lsbv;->f:J

    .line 152
    .line 153
    iget-object v12, p1, Lsbv;->g:Ljava/io/File;

    .line 154
    .line 155
    invoke-interface/range {v5 .. v12}, Lscy;->c(Lrdg;[BLrdp;Lj$/time/Instant;JLjava/io/File;)V

    .line 156
    .line 157
    .line 158
    :cond_3
    goto :goto_1

    .line 159
    :pswitch_2
    check-cast p1, Ljava/lang/Boolean;

    .line 160
    .line 161
    invoke-virtual {p1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 162
    .line 163
    .line 164
    move-result p1

    .line 165
    iget-object v0, p0, Lgex;->b:Ljava/lang/Object;

    .line 166
    .line 167
    iget-object p0, p0, Lgex;->a:Ljava/lang/Object;

    .line 168
    .line 169
    check-cast p0, Lqva;

    .line 170
    .line 171
    check-cast v0, Lqur;

    .line 172
    .line 173
    invoke-virtual {p0, v0, p1, v2}, Lqva;->d(Lqur;ZLjava/lang/String;)V

    .line 174
    .line 175
    .line 176
    return-void

    .line 177
    :pswitch_3
    iget-object v2, p0, Lgex;->a:Ljava/lang/Object;

    .line 178
    .line 179
    check-cast p1, Ltwi;

    .line 180
    .line 181
    monitor-enter v2

    .line 182
    :try_start_0
    iget-object v0, p0, Lgex;->b:Ljava/lang/Object;

    .line 183
    .line 184
    move-object v5, v0

    .line 185
    check-cast v5, Lqbn;

    .line 186
    .line 187
    iget-object v5, v5, Lqbn;->g:Lbdi;

    .line 188
    .line 189
    if-eqz v5, :cond_4

    .line 190
    .line 191
    invoke-virtual {v5, p1}, Lbdi;->b(Ljava/lang/Object;)Z

    .line 192
    .line 193
    .line 194
    :cond_4
    move-object v5, v2

    .line 195
    check-cast v5, Lqbo;

    .line 196
    .line 197
    iget-object v5, v5, Lqbo;->h:Ljava/util/HashMap;

    .line 198
    .line 199
    check-cast v0, Lqbn;

    .line 200
    .line 201
    iget-object v0, v0, Lqbn;->a:Ljava/lang/String;

    .line 202
    .line 203
    invoke-virtual {v5, v0}, Ljava/util/HashMap;->remove(Ljava/lang/Object;)Ljava/lang/Object;

    .line 204
    .line 205
    .line 206
    monitor-exit v2
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 207
    sget-object v0, Lqbo;->a:Lxhg;

    .line 208
    .line 209
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 210
    .line 211
    .line 212
    move-result-object v0

    .line 213
    check-cast v0, Lxhd;

    .line 214
    .line 215
    const-string v2, "com/google/android/libraries/inputmethod/mdd/DownloadManager$4"

    .line 216
    .line 217
    const-string v5, "onSuccess"

    .line 218
    .line 219
    const/16 v6, 0x2ba

    .line 220
    .line 221
    const-string v7, "DownloadManager.java"

    .line 222
    .line 223
    invoke-interface {v0, v2, v5, v6, v7}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 224
    .line 225
    .line 226
    move-result-object v0

    .line 227
    check-cast v0, Lxhd;

    .line 228
    .line 229
    iget-object v2, p0, Lgex;->b:Ljava/lang/Object;

    .line 230
    .line 231
    check-cast v2, Lqbn;

    .line 232
    .line 233
    const-string v5, "download for %s is finished with files %s"

    .line 234
    .line 235
    iget-object v6, v2, Lqbn;->a:Ljava/lang/String;

    .line 236
    .line 237
    invoke-interface {v0, v5, v6, p1}, Lxhd;->I(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 238
    .line 239
    .line 240
    iget-object p0, p0, Lgex;->a:Ljava/lang/Object;

    .line 241
    .line 242
    sget-object p1, Lqcf;->d:Lqcf;

    .line 243
    .line 244
    iget v0, v2, Lqbn;->b:I

    .line 245
    .line 246
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 247
    .line 248
    .line 249
    move-result-object v0

    .line 250
    const/4 v5, 0x3

    .line 251
    new-array v5, v5, [Ljava/lang/Object;

    .line 252
    .line 253
    aput-object v0, v5, v3

    .line 254
    .line 255
    iget-object v0, v2, Lqbn;->d:Lqbp;

    .line 256
    .line 257
    aput-object v6, v5, v4

    .line 258
    .line 259
    aput-object v0, v5, v1

    .line 260
    .line 261
    check-cast p0, Lqbo;

    .line 262
    .line 263
    iget-object p0, p0, Lqbo;->f:Lqhw;

    .line 264
    .line 265
    invoke-interface {p0, p1, v5}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 266
    .line 267
    .line 268
    return-void

    .line 269
    :goto_4
    :try_start_1
    monitor-exit v2
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 270
    throw p0

    .line 271
    :catchall_0
    move-exception v0

    .line 272
    move-object p0, v0

    .line 273
    goto :goto_4

    .line 274
    :pswitch_4
    check-cast p1, Lodd;

    .line 275
    .line 276
    invoke-direct {p0}, Lgex;->c()V

    .line 277
    .line 278
    .line 279
    return-void

    .line 280
    :pswitch_5
    check-cast p1, Lfyv;

    .line 281
    .line 282
    const-string v0, "SpeechPackManager.java"

    .line 283
    .line 284
    if-nez p1, :cond_5

    .line 285
    .line 286
    sget-object p0, Lksp;->a:Lxhg;

    .line 287
    .line 288
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 289
    .line 290
    .line 291
    move-result-object p0

    .line 292
    check-cast p0, Lxhd;

    .line 293
    .line 294
    const-string p1, "com/google/android/apps/inputmethod/libs/voiceime/backend/SpeechPackManager$4"

    .line 295
    .line 296
    const-string v1, "onSuccess"

    .line 297
    .line 298
    const/16 v2, 0x1eb

    .line 299
    .line 300
    invoke-interface {p0, p1, v1, v2, v0}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 301
    .line 302
    .line 303
    move-result-object p0

    .line 304
    check-cast p0, Lxhd;

    .line 305
    .line 306
    const-string p1, "updatePackSetCacheAsync() : Ignoring null PackSet"

    .line 307
    .line 308
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 309
    .line 310
    .line 311
    return-void

    .line 312
    :cond_5
    iget-object v1, p0, Lgex;->a:Ljava/lang/Object;

    .line 313
    .line 314
    check-cast v1, Lksp;

    .line 315
    .line 316
    invoke-virtual {v1, p1}, Lksp;->f(Lfyv;)V

    .line 317
    .line 318
    .line 319
    iget-object p0, p0, Lgex;->b:Ljava/lang/Object;

    .line 320
    .line 321
    check-cast p0, Landroid/util/Pair;

    .line 322
    .line 323
    iget-object p0, p0, Landroid/util/Pair;->first:Ljava/lang/Object;

    .line 324
    .line 325
    check-cast p0, Ljava/lang/String;

    .line 326
    .line 327
    iput-object p0, v1, Lksp;->g:Ljava/lang/String;

    .line 328
    .line 329
    sget-object p0, Lksp;->a:Lxhg;

    .line 330
    .line 331
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 332
    .line 333
    .line 334
    move-result-object p0

    .line 335
    check-cast p0, Lxhd;

    .line 336
    .line 337
    const-string p1, "com/google/android/apps/inputmethod/libs/voiceime/backend/SpeechPackManager$4"

    .line 338
    .line 339
    const-string v1, "onSuccess"

    .line 340
    .line 341
    const/16 v2, 0x1f0

    .line 342
    .line 343
    invoke-interface {p0, p1, v1, v2, v0}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 344
    .line 345
    .line 346
    move-result-object p0

    .line 347
    check-cast p0, Lxhd;

    .line 348
    .line 349
    const-string p1, "updatePackSetCacheAsync() : Updated the PackSet cache"

    .line 350
    .line 351
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 352
    .line 353
    .line 354
    return-void

    .line 355
    :pswitch_6
    check-cast p1, Ltwi;

    .line 356
    .line 357
    const-string v0, "DelightKlpDownloader.java"

    .line 358
    .line 359
    sget-object v2, Lqbz;->c:Ltwi;

    .line 360
    .line 361
    if-ne p1, v2, :cond_6

    .line 362
    .line 363
    sget-object p1, Lgfn;->a:Lxhg;

    .line 364
    .line 365
    invoke-virtual {p1}, Lxgw;->b()Lxhu;

    .line 366
    .line 367
    .line 368
    move-result-object p1

    .line 369
    check-cast p1, Lxhd;

    .line 370
    .line 371
    const-string v1, "com/google/android/apps/inputmethod/libs/delightklpdownloader/DelightKlpDownloader$2"

    .line 372
    .line 373
    const-string v2, "onSuccess"

    .line 374
    .line 375
    const/16 v3, 0xfa

    .line 376
    .line 377
    invoke-interface {p1, v1, v2, v3, v0}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 378
    .line 379
    .line 380
    move-result-object p1

    .line 381
    check-cast p1, Lxhd;

    .line 382
    .line 383
    iget-object p0, p0, Lgex;->a:Ljava/lang/Object;

    .line 384
    .line 385
    const-string v0, "klp %s has same bundled version, skip download"

    .line 386
    .line 387
    invoke-interface {p1, v0, p0}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 388
    .line 389
    .line 390
    return-void

    .line 391
    :cond_6
    iget-object v2, p0, Lgex;->b:Ljava/lang/Object;

    .line 392
    .line 393
    iget-object p0, p0, Lgex;->a:Ljava/lang/Object;

    .line 394
    .line 395
    move-object v5, p0

    .line 396
    check-cast v5, Ljava/util/Locale;

    .line 397
    .line 398
    invoke-virtual {v5}, Ljava/util/Locale;->toLanguageTag()Ljava/lang/String;

    .line 399
    .line 400
    .line 401
    move-result-object v6

    .line 402
    invoke-static {v6}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 403
    .line 404
    .line 405
    move-result-object v6

    .line 406
    sget-object v7, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 407
    .line 408
    check-cast v2, Lgfn;

    .line 409
    .line 410
    iget-object v8, v2, Lgfn;->g:Lqzm;

    .line 411
    .line 412
    const-string v9, "_downloaded"

    .line 413
    .line 414
    invoke-virtual {v6, v9}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 415
    .line 416
    .line 417
    move-result-object v6

    .line 418
    invoke-virtual {v8, v6, v7}, Lqzm;->U(Ljava/lang/String;Ljava/lang/Object;)V

    .line 419
    .line 420
    .line 421
    iget-object v6, p1, Ltwi;->h:Laaxu;

    .line 422
    .line 423
    invoke-interface {v6, v4}, Laaxu;->get(I)Ljava/lang/Object;

    .line 424
    .line 425
    .line 426
    move-result-object v6

    .line 427
    check-cast v6, Ltwh;

    .line 428
    .line 429
    iget-object v7, v2, Lgfn;->b:Lqbo;

    .line 430
    .line 431
    invoke-virtual {v7, v6}, Lqbo;->k(Ltwh;)Ljava/io/File;

    .line 432
    .line 433
    .line 434
    move-result-object v6

    .line 435
    if-eqz v6, :cond_a

    .line 436
    .line 437
    sget-object v7, Lnzr;->a:Lnzr;

    .line 438
    .line 439
    invoke-virtual {v7}, Laaxe;->n()Laawz;

    .line 440
    .line 441
    .line 442
    move-result-object v7

    .line 443
    invoke-virtual {v6}, Ljava/io/File;->getAbsolutePath()Ljava/lang/String;

    .line 444
    .line 445
    .line 446
    move-result-object v6

    .line 447
    invoke-virtual {v7}, Laawz;->O()V

    .line 448
    .line 449
    .line 450
    iget-object v8, v7, Laawz;->b:Laaxe;

    .line 451
    .line 452
    check-cast v8, Lnzr;

    .line 453
    .line 454
    invoke-static {v6}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 455
    .line 456
    .line 457
    iget v9, v8, Lnzr;->b:I

    .line 458
    .line 459
    or-int/lit8 v9, v9, 0x4

    .line 460
    .line 461
    iput v9, v8, Lnzr;->b:I

    .line 462
    .line 463
    iput-object v6, v8, Lnzr;->e:Ljava/lang/String;

    .line 464
    .line 465
    invoke-virtual {v7}, Laawz;->O()V

    .line 466
    .line 467
    .line 468
    iget-object v6, v7, Laawz;->b:Laaxe;

    .line 469
    .line 470
    check-cast v6, Lnzr;

    .line 471
    .line 472
    const-string v8, "delight"

    .line 473
    .line 474
    invoke-static {v8}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 475
    .line 476
    .line 477
    iget v9, v6, Lnzr;->b:I

    .line 478
    .line 479
    or-int/2addr v9, v3

    .line 480
    iput v9, v6, Lnzr;->b:I

    .line 481
    .line 482
    iput-object v8, v6, Lnzr;->c:Ljava/lang/String;

    .line 483
    .line 484
    invoke-virtual {v5}, Ljava/util/Locale;->toLanguageTag()Ljava/lang/String;

    .line 485
    .line 486
    .line 487
    move-result-object v5

    .line 488
    invoke-virtual {v7}, Laawz;->O()V

    .line 489
    .line 490
    .line 491
    iget-object v6, v7, Laawz;->b:Laaxe;

    .line 492
    .line 493
    check-cast v6, Lnzr;

    .line 494
    .line 495
    invoke-static {v5}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 496
    .line 497
    .line 498
    iget v8, v6, Lnzr;->b:I

    .line 499
    .line 500
    or-int/2addr v8, v1

    .line 501
    iput v8, v6, Lnzr;->b:I

    .line 502
    .line 503
    iput-object v5, v6, Lnzr;->d:Ljava/lang/String;

    .line 504
    .line 505
    iget v1, p1, Ltwi;->f:I

    .line 506
    .line 507
    invoke-virtual {v7}, Laawz;->O()V

    .line 508
    .line 509
    .line 510
    iget-object v5, v7, Laawz;->b:Laaxe;

    .line 511
    .line 512
    check-cast v5, Lnzr;

    .line 513
    .line 514
    iget v6, v5, Lnzr;->b:I

    .line 515
    .line 516
    or-int/lit8 v6, v6, 0x20

    .line 517
    .line 518
    iput v6, v5, Lnzr;->b:I

    .line 519
    .line 520
    iput v1, v5, Lnzr;->h:I

    .line 521
    .line 522
    invoke-virtual {v7}, Laawz;->O()V

    .line 523
    .line 524
    .line 525
    iget-object v1, v7, Laawz;->b:Laaxe;

    .line 526
    .line 527
    check-cast v1, Lnzr;

    .line 528
    .line 529
    const-string v5, "mdd"

    .line 530
    .line 531
    invoke-static {v5}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 532
    .line 533
    .line 534
    iget v6, v1, Lnzr;->b:I

    .line 535
    .line 536
    or-int/lit16 v6, v6, 0x80

    .line 537
    .line 538
    iput v6, v1, Lnzr;->b:I

    .line 539
    .line 540
    iput-object v5, v1, Lnzr;->j:Ljava/lang/String;

    .line 541
    .line 542
    sget-object v1, Ljava/util/Locale;->ENGLISH:Ljava/util/Locale;

    .line 543
    .line 544
    iget-object v5, p1, Ltwi;->h:Laaxu;

    .line 545
    .line 546
    invoke-interface {v5, v4}, Laaxu;->get(I)Ljava/lang/Object;

    .line 547
    .line 548
    .line 549
    move-result-object v5

    .line 550
    check-cast v5, Ltwh;

    .line 551
    .line 552
    iget-object v5, v5, Ltwh;->i:Ljava/lang/String;

    .line 553
    .line 554
    new-array v3, v3, [Ljava/lang/Object;

    .line 555
    .line 556
    aput-object v5, v3, v4

    .line 557
    .line 558
    const-string v5, "sha1: %s"

    .line 559
    .line 560
    invoke-static {v1, v5, v3}, Ljava/lang/String;->format(Ljava/util/Locale;Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 561
    .line 562
    .line 563
    move-result-object v1

    .line 564
    invoke-virtual {v7}, Laawz;->O()V

    .line 565
    .line 566
    .line 567
    iget-object v3, v7, Laawz;->b:Laaxe;

    .line 568
    .line 569
    check-cast v3, Lnzr;

    .line 570
    .line 571
    invoke-static {v1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 572
    .line 573
    .line 574
    iget v5, v3, Lnzr;->b:I

    .line 575
    .line 576
    or-int/lit16 v5, v5, 0x100

    .line 577
    .line 578
    iput v5, v3, Lnzr;->b:I

    .line 579
    .line 580
    iput-object v1, v3, Lnzr;->k:Ljava/lang/String;

    .line 581
    .line 582
    invoke-virtual {v7}, Laawz;->J()Laaxe;

    .line 583
    .line 584
    .line 585
    move-result-object v1

    .line 586
    check-cast v1, Lnzr;

    .line 587
    .line 588
    new-instance v3, Ljava/util/ArrayList;

    .line 589
    .line 590
    invoke-direct {v3}, Ljava/util/ArrayList;-><init>()V

    .line 591
    .line 592
    .line 593
    invoke-virtual {v3, v1}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 594
    .line 595
    .line 596
    new-instance v5, Ljava/util/ArrayList;

    .line 597
    .line 598
    invoke-direct {v5}, Ljava/util/ArrayList;-><init>()V

    .line 599
    .line 600
    .line 601
    iget-object v6, v2, Lgfn;->d:Lnzo;

    .line 602
    .line 603
    iget-object v2, v2, Lgfn;->e:Landroid/content/Context;

    .line 604
    .line 605
    iget-object v7, v1, Lnzr;->c:Ljava/lang/String;

    .line 606
    .line 607
    iget-object v8, v1, Lnzr;->d:Ljava/lang/String;

    .line 608
    .line 609
    invoke-virtual {v6, v7, v8}, Lnzo;->g(Ljava/lang/String;Ljava/lang/String;)Lwyx;

    .line 610
    .line 611
    .line 612
    move-result-object v7

    .line 613
    invoke-interface {v7}, Ljava/util/List;->size()I

    .line 614
    .line 615
    .line 616
    move-result v8

    .line 617
    :goto_5
    if-ge v4, v8, :cond_9

    .line 618
    .line 619
    invoke-interface {v7, v4}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 620
    .line 621
    .line 622
    move-result-object v9

    .line 623
    check-cast v9, Lnzr;

    .line 624
    .line 625
    iget-object v10, v9, Lnzr;->j:Ljava/lang/String;

    .line 626
    .line 627
    iget-object v11, v1, Lnzr;->j:Ljava/lang/String;

    .line 628
    .line 629
    invoke-static {v10, v11}, Landroid/text/TextUtils;->equals(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Z

    .line 630
    .line 631
    .line 632
    move-result v10

    .line 633
    if-eqz v10, :cond_8

    .line 634
    .line 635
    iget v10, v9, Lnzr;->h:I

    .line 636
    .line 637
    iget v11, v1, Lnzr;->h:I

    .line 638
    .line 639
    if-ne v10, v11, :cond_7

    .line 640
    .line 641
    iget-object v10, v9, Lnzr;->e:Ljava/lang/String;

    .line 642
    .line 643
    iget-object v11, v1, Lnzr;->e:Ljava/lang/String;

    .line 644
    .line 645
    invoke-virtual {v10, v11}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 646
    .line 647
    .line 648
    move-result v10

    .line 649
    if-eqz v10, :cond_7

    .line 650
    .line 651
    iget-object v10, v9, Lnzr;->k:Ljava/lang/String;

    .line 652
    .line 653
    iget-object v11, v1, Lnzr;->k:Ljava/lang/String;

    .line 654
    .line 655
    invoke-virtual {v10, v11}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 656
    .line 657
    .line 658
    move-result v10

    .line 659
    if-eqz v10, :cond_7

    .line 660
    .line 661
    invoke-virtual {v3, v1}, Ljava/util/ArrayList;->remove(Ljava/lang/Object;)Z

    .line 662
    .line 663
    .line 664
    goto :goto_6

    .line 665
    :cond_7
    invoke-virtual {v5, v9}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 666
    .line 667
    .line 668
    :cond_8
    :goto_6
    add-int/lit8 v4, v4, 0x1

    .line 669
    .line 670
    goto :goto_5

    .line 671
    :cond_9
    invoke-virtual {v6, v2, v3, v5}, Lnzo;->c(Landroid/content/Context;Ljava/util/List;Ljava/util/List;)V

    .line 672
    .line 673
    .line 674
    invoke-static {}, Lcom/google/android/apps/inputmethod/libs/delight5/Delight5Facilitator;->z()V

    .line 675
    .line 676
    .line 677
    sget-object v1, Lgfn;->a:Lxhg;

    .line 678
    .line 679
    invoke-virtual {v1}, Lxgw;->b()Lxhu;

    .line 680
    .line 681
    .line 682
    move-result-object v1

    .line 683
    check-cast v1, Lxhd;

    .line 684
    .line 685
    const-string v2, "com/google/android/apps/inputmethod/libs/delightklpdownloader/DelightKlpDownloader$2"

    .line 686
    .line 687
    const-string v3, "onSuccess"

    .line 688
    .line 689
    const/16 v4, 0x101

    .line 690
    .line 691
    invoke-interface {v1, v2, v3, v4, v0}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 692
    .line 693
    .line 694
    move-result-object v0

    .line 695
    check-cast v0, Lxhd;

    .line 696
    .line 697
    iget p1, p1, Ltwi;->f:I

    .line 698
    .line 699
    const-string v1, "klp %s downloaded with version %d"

    .line 700
    .line 701
    invoke-interface {v0, v1, p0, p1}, Lxhd;->G(Ljava/lang/String;Ljava/lang/Object;I)V

    .line 702
    .line 703
    .line 704
    goto :goto_8

    .line 705
    :cond_a
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 706
    .line 707
    iget-object p1, p1, Ltwi;->h:Laaxu;

    .line 708
    .line 709
    invoke-interface {p1, v4}, Laaxu;->get(I)Ljava/lang/Object;

    .line 710
    .line 711
    .line 712
    move-result-object p1

    .line 713
    check-cast p1, Ltwh;

    .line 714
    .line 715
    iget-object p1, p1, Ltwh;->d:Ljava/lang/String;

    .line 716
    .line 717
    new-array v0, v3, [Ljava/lang/Object;

    .line 718
    .line 719
    aput-object p1, v0, v4

    .line 720
    .line 721
    const-string p1, "Downloaded file %s not found"

    .line 722
    .line 723
    invoke-static {p1, v0}, Ljava/lang/String;->format(Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 724
    .line 725
    .line 726
    move-result-object p1

    .line 727
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 728
    .line 729
    .line 730
    throw p0

    .line 731
    :pswitch_7
    check-cast p1, Lfyv;

    .line 732
    .line 733
    iget-object p1, p0, Lgex;->a:Ljava/lang/Object;

    .line 734
    .line 735
    if-eqz p1, :cond_b

    .line 736
    .line 737
    iget-object v0, p0, Lgex;->b:Ljava/lang/Object;

    .line 738
    .line 739
    check-cast v0, Lfxw;

    .line 740
    .line 741
    check-cast p1, Ljava/util/Locale;

    .line 742
    .line 743
    invoke-virtual {v0, p1, v2}, Lfxw;->j(Ljava/util/Locale;Ljava/lang/String;)Lfyw;

    .line 744
    .line 745
    .line 746
    move-result-object p1

    .line 747
    if-eqz p1, :cond_d

    .line 748
    .line 749
    :cond_b
    iget-object p0, p0, Lgex;->b:Ljava/lang/Object;

    .line 750
    .line 751
    check-cast p0, Lfxw;

    .line 752
    .line 753
    iget-object p0, p0, Lfxw;->e:Ljava/util/concurrent/CopyOnWriteArraySet;

    .line 754
    .line 755
    invoke-virtual {p0}, Ljava/util/concurrent/CopyOnWriteArraySet;->iterator()Ljava/util/Iterator;

    .line 756
    .line 757
    .line 758
    move-result-object p0

    .line 759
    :goto_7
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 760
    .line 761
    .line 762
    move-result p1

    .line 763
    if-eqz p1, :cond_d

    .line 764
    .line 765
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 766
    .line 767
    .line 768
    move-result-object p1

    .line 769
    check-cast p1, Lfxy;

    .line 770
    .line 771
    invoke-interface {p1}, Lfxy;->b()V

    .line 772
    .line 773
    .line 774
    goto :goto_7

    .line 775
    :pswitch_8
    check-cast p1, Lfyv;

    .line 776
    .line 777
    sget-object v0, Lgey;->j:Lxin;

    .line 778
    .line 779
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 780
    .line 781
    .line 782
    move-result-object v0

    .line 783
    check-cast v0, Lxij;

    .line 784
    .line 785
    const-string v1, "com/google/android/apps/inputmethod/libs/delight5/superpacks/SuperDelightManager$2"

    .line 786
    .line 787
    const-string v2, "onSuccess"

    .line 788
    .line 789
    const/16 v3, 0x1b5

    .line 790
    .line 791
    const-string v4, "SuperDelightManager.java"

    .line 792
    .line 793
    invoke-interface {v0, v1, v2, v3, v4}, Lxij;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 794
    .line 795
    .line 796
    move-result-object v0

    .line 797
    check-cast v0, Lxij;

    .line 798
    .line 799
    const-string v1, "%s sync success, adding to data file manager"

    .line 800
    .line 801
    iget-object v2, p0, Lgex;->a:Ljava/lang/Object;

    .line 802
    .line 803
    invoke-interface {v0, v1, v2}, Lxij;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 804
    .line 805
    .line 806
    if-nez p1, :cond_c

    .line 807
    .line 808
    sget-object p1, Lfyv;->a:Lfyv;

    .line 809
    .line 810
    :cond_c
    iget-object p0, p0, Lgex;->b:Ljava/lang/Object;

    .line 811
    .line 812
    check-cast p0, Lgey;

    .line 813
    .line 814
    iget-object p0, p0, Lgey;->k:Landroid/content/Context;

    .line 815
    .line 816
    check-cast v2, Ljava/lang/String;

    .line 817
    .line 818
    invoke-static {p0, p1, v2}, Lccz;->T(Landroid/content/Context;Lfyv;Ljava/lang/String;)V

    .line 819
    .line 820
    .line 821
    :cond_d
    :goto_8
    return-void

    .line 822
    nop

    .line 823
    :pswitch_data_0
    .packed-switch 0x0
        :pswitch_8
        :pswitch_7
        :pswitch_6
        :pswitch_5
        :pswitch_4
        :pswitch_3
        :pswitch_2
        :pswitch_1
        :pswitch_0
    .end packed-switch
.end method
