.class public final synthetic Lfkf;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/lang/Runnable;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;

.field public final synthetic b:Ljava/lang/Object;

.field public final synthetic c:Ljava/lang/Object;

.field public final synthetic d:Ljava/lang/Object;

.field public final synthetic e:Ljava/lang/Object;

.field public final synthetic f:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Laxc;Laqf;Laqf;Lawp;Lawp;Ljava/util/Map$Entry;I)V
    .locals 0

    .line 22
    iput p7, p0, Lfkf;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lfkf;->d:Ljava/lang/Object;

    iput-object p2, p0, Lfkf;->e:Ljava/lang/Object;

    iput-object p3, p0, Lfkf;->a:Ljava/lang/Object;

    iput-object p4, p0, Lfkf;->f:Ljava/lang/Object;

    iput-object p5, p0, Lfkf;->c:Ljava/lang/Object;

    iput-object p6, p0, Lfkf;->b:Ljava/lang/Object;

    return-void
.end method

.method public synthetic constructor <init>(Lfkk;[BLktt;Lpgo;Landroid/view/inputmethod/EditorInfo;Lktf;I)V
    .locals 0

    .line 20
    iput p7, p0, Lfkf;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lfkf;->a:Ljava/lang/Object;

    iput-object p2, p0, Lfkf;->b:Ljava/lang/Object;

    iput-object p3, p0, Lfkf;->c:Ljava/lang/Object;

    iput-object p4, p0, Lfkf;->d:Ljava/lang/Object;

    iput-object p5, p0, Lfkf;->e:Ljava/lang/Object;

    iput-object p6, p0, Lfkf;->f:Ljava/lang/Object;

    return-void
.end method

.method public synthetic constructor <init>(Lfkq;Lfkn;Lvlc;Ljava/io/ByteArrayOutputStream;Ljava/util/concurrent/atomic/AtomicReference;Ljava/util/concurrent/atomic/AtomicBoolean;I)V
    .locals 0

    .line 21
    iput p7, p0, Lfkf;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lfkf;->a:Ljava/lang/Object;

    iput-object p2, p0, Lfkf;->e:Ljava/lang/Object;

    iput-object p3, p0, Lfkf;->f:Ljava/lang/Object;

    iput-object p4, p0, Lfkf;->c:Ljava/lang/Object;

    iput-object p5, p0, Lfkf;->b:Ljava/lang/Object;

    iput-object p6, p0, Lfkf;->d:Ljava/lang/Object;

    return-void
.end method

.method public synthetic constructor <init>(Lpfp;Landroid/view/inputmethod/InputConnection;Lqib;Lqif;Ljava/lang/String;I)V
    .locals 0

    .line 1
    iput p6, p0, Lfkf;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lfkf;->a:Ljava/lang/Object;

    .line 7
    .line 8
    iput-object p2, p0, Lfkf;->e:Ljava/lang/Object;

    .line 9
    .line 10
    iput-object p3, p0, Lfkf;->f:Ljava/lang/Object;

    .line 11
    .line 12
    iput-object p4, p0, Lfkf;->c:Ljava/lang/Object;

    .line 13
    .line 14
    const/4 p1, 0x0

    .line 15
    iput-object p1, p0, Lfkf;->d:Ljava/lang/Object;

    .line 16
    .line 17
    iput-object p5, p0, Lfkf;->b:Ljava/lang/Object;

    .line 18
    .line 19
    return-void
.end method

.method public synthetic constructor <init>(Lrko;Landroid/widget/FrameLayout;Landroid/view/ContextThemeWrapper;Landroid/view/View;Lqxf;Landroid/view/View;I)V
    .locals 0

    .line 23
    iput p7, p0, Lfkf;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lfkf;->b:Ljava/lang/Object;

    iput-object p2, p0, Lfkf;->c:Ljava/lang/Object;

    iput-object p3, p0, Lfkf;->e:Ljava/lang/Object;

    iput-object p4, p0, Lfkf;->a:Ljava/lang/Object;

    iput-object p5, p0, Lfkf;->d:Ljava/lang/Object;

    iput-object p6, p0, Lfkf;->f:Ljava/lang/Object;

    return-void
.end method


# virtual methods
.method public final run()V
    .locals 20

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    iget v1, v0, Lfkf;->$cid:I

    .line 4
    .line 5
    const/4 v2, 0x3

    .line 6
    const/4 v3, 0x0

    .line 7
    const/4 v4, 0x1

    .line 8
    const/4 v5, 0x2

    .line 9
    if-eqz v1, :cond_f

    .line 10
    .line 11
    if-eq v1, v4, :cond_e

    .line 12
    .line 13
    const/4 v6, 0x0

    .line 14
    if-eq v1, v5, :cond_5

    .line 15
    .line 16
    if-eq v1, v2, :cond_1

    .line 17
    .line 18
    iget-object v1, v0, Lfkf;->b:Ljava/lang/Object;

    .line 19
    .line 20
    check-cast v1, Lrko;

    .line 21
    .line 22
    iput-object v6, v1, Lrko;->c:Ljava/lang/Runnable;

    .line 23
    .line 24
    iget-object v1, v0, Lfkf;->c:Ljava/lang/Object;

    .line 25
    .line 26
    invoke-static {v1}, Lacyo;->c(Ljava/lang/Object;)V

    .line 27
    .line 28
    .line 29
    iget-object v2, v0, Lfkf;->e:Ljava/lang/Object;

    .line 30
    .line 31
    check-cast v2, Landroid/content/Context;

    .line 32
    .line 33
    check-cast v1, Landroid/view/View;

    .line 34
    .line 35
    const v3, 0x10100b5

    .line 36
    .line 37
    .line 38
    invoke-static {v1, v2, v3}, Lrko;->z(Landroid/view/View;Landroid/content/Context;I)Landroid/view/animation/Animation;

    .line 39
    .line 40
    .line 41
    move-result-object v1

    .line 42
    iget-object v2, v0, Lfkf;->a:Ljava/lang/Object;

    .line 43
    .line 44
    check-cast v2, Landroid/view/View;

    .line 45
    .line 46
    invoke-virtual {v2}, Landroid/view/View;->animate()Landroid/view/ViewPropertyAnimator;

    .line 47
    .line 48
    .line 49
    move-result-object v2

    .line 50
    const/4 v3, 0x0

    .line 51
    invoke-virtual {v2, v3}, Landroid/view/ViewPropertyAnimator;->alpha(F)Landroid/view/ViewPropertyAnimator;

    .line 52
    .line 53
    .line 54
    move-result-object v2

    .line 55
    if-eqz v1, :cond_0

    .line 56
    .line 57
    invoke-virtual {v1}, Landroid/view/animation/Animation;->getDuration()J

    .line 58
    .line 59
    .line 60
    move-result-wide v3

    .line 61
    goto :goto_0

    .line 62
    :cond_0
    const-wide/16 v3, 0x15e

    .line 63
    .line 64
    :goto_0
    iget-object v1, v0, Lfkf;->f:Ljava/lang/Object;

    .line 65
    .line 66
    iget-object v0, v0, Lfkf;->d:Ljava/lang/Object;

    .line 67
    .line 68
    invoke-virtual {v2, v3, v4}, Landroid/view/ViewPropertyAnimator;->setDuration(J)Landroid/view/ViewPropertyAnimator;

    .line 69
    .line 70
    .line 71
    move-result-object v2

    .line 72
    new-instance v3, Lrkn;

    .line 73
    .line 74
    check-cast v1, Landroid/view/View;

    .line 75
    .line 76
    invoke-direct {v3, v0, v1}, Lrkn;-><init>(Lqxf;Landroid/view/View;)V

    .line 77
    .line 78
    .line 79
    invoke-virtual {v2, v3}, Landroid/view/ViewPropertyAnimator;->setListener(Landroid/animation/Animator$AnimatorListener;)Landroid/view/ViewPropertyAnimator;

    .line 80
    .line 81
    .line 82
    move-result-object v0

    .line 83
    invoke-virtual {v0}, Landroid/view/ViewPropertyAnimator;->start()V

    .line 84
    .line 85
    .line 86
    return-void

    .line 87
    :cond_1
    iget-object v1, v0, Lfkf;->a:Ljava/lang/Object;

    .line 88
    .line 89
    check-cast v1, Lpfp;

    .line 90
    .line 91
    invoke-virtual {v1}, Lpfp;->q()Z

    .line 92
    .line 93
    .line 94
    move-result v1

    .line 95
    iget-object v2, v0, Lfkf;->c:Ljava/lang/Object;

    .line 96
    .line 97
    if-ne v4, v1, :cond_2

    .line 98
    .line 99
    move-object v6, v2

    .line 100
    :cond_2
    iget-object v1, v0, Lfkf;->b:Ljava/lang/Object;

    .line 101
    .line 102
    sget-object v2, Lpfu;->a:Lxhg;

    .line 103
    .line 104
    const-string v2, "InputConnectionUtil.endBatchEdit"

    .line 105
    .line 106
    invoke-static {v2}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 107
    .line 108
    .line 109
    iget-object v2, v0, Lfkf;->e:Ljava/lang/Object;

    .line 110
    .line 111
    :try_start_0
    sget-object v4, Lpfu;->b:Locc;

    .line 112
    .line 113
    const-string v5, "endBatchEdit()"

    .line 114
    .line 115
    invoke-virtual {v4, v5}, Locc;->a(Ljava/lang/String;)V

    .line 116
    .line 117
    .line 118
    invoke-interface {v2}, Landroid/view/inputmethod/InputConnection;->endBatchEdit()Z
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 119
    .line 120
    .line 121
    iget-object v0, v0, Lfkf;->f:Ljava/lang/Object;

    .line 122
    .line 123
    if-eqz v0, :cond_3

    .line 124
    .line 125
    if-eqz v6, :cond_3

    .line 126
    .line 127
    :try_start_1
    invoke-interface {v0, v6}, Lqib;->c(Lqif;)V

    .line 128
    .line 129
    .line 130
    :cond_3
    invoke-static {v1}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 131
    .line 132
    .line 133
    move-result v0

    .line 134
    if-nez v0, :cond_4

    .line 135
    .line 136
    check-cast v1, Ljava/lang/String;

    .line 137
    .line 138
    invoke-static {v1, v3}, Lrxk;->c(Ljava/lang/String;I)V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 139
    .line 140
    .line 141
    :cond_4
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 142
    .line 143
    .line 144
    return-void

    .line 145
    :catchall_0
    move-exception v0

    .line 146
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 147
    .line 148
    .line 149
    throw v0

    .line 150
    :cond_5
    iget-object v1, v0, Lfkf;->a:Ljava/lang/Object;

    .line 151
    .line 152
    move-object v2, v1

    .line 153
    check-cast v2, Lfkq;

    .line 154
    .line 155
    iget-object v2, v2, Lfkq;->h:Lfjz;

    .line 156
    .line 157
    iget-object v5, v0, Lfkf;->d:Ljava/lang/Object;

    .line 158
    .line 159
    iget-object v7, v0, Lfkf;->b:Ljava/lang/Object;

    .line 160
    .line 161
    iget-object v8, v0, Lfkf;->c:Ljava/lang/Object;

    .line 162
    .line 163
    iget-object v9, v0, Lfkf;->f:Ljava/lang/Object;

    .line 164
    .line 165
    iget-object v0, v0, Lfkf;->e:Ljava/lang/Object;

    .line 166
    .line 167
    if-eqz v2, :cond_14

    .line 168
    .line 169
    :try_start_2
    invoke-static {}, Landroid/os/ParcelFileDescriptor;->createPipe()[Landroid/os/ParcelFileDescriptor;

    .line 170
    .line 171
    .line 172
    move-result-object v2
    :try_end_2
    .catch Ljava/io/IOException; {:try_start_2 .. :try_end_2} :catch_5
    .catch Ljava/lang/RuntimeException; {:try_start_2 .. :try_end_2} :catch_4

    .line 173
    :try_start_3
    new-instance v10, Landroid/os/ParcelFileDescriptor$AutoCloseOutputStream;

    .line 174
    .line 175
    aget-object v11, v2, v4

    .line 176
    .line 177
    invoke-direct {v10, v11}, Landroid/os/ParcelFileDescriptor$AutoCloseOutputStream;-><init>(Landroid/os/ParcelFileDescriptor;)V
    :try_end_3
    .catch Ljava/io/IOException; {:try_start_3 .. :try_end_3} :catch_3
    .catch Ljava/lang/RuntimeException; {:try_start_3 .. :try_end_3} :catch_2

    .line 178
    .line 179
    .line 180
    :try_start_4
    monitor-enter v8
    :try_end_4
    .catch Ljava/io/IOException; {:try_start_4 .. :try_end_4} :catch_1
    .catch Ljava/lang/RuntimeException; {:try_start_4 .. :try_end_4} :catch_0

    .line 181
    :try_start_5
    move-object v11, v8

    .line 182
    check-cast v11, Ljava/io/ByteArrayOutputStream;

    .line 183
    .line 184
    invoke-virtual {v11}, Ljava/io/ByteArrayOutputStream;->toByteArray()[B

    .line 185
    .line 186
    .line 187
    move-result-object v11

    .line 188
    move-object v12, v5

    .line 189
    check-cast v12, Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 190
    .line 191
    invoke-virtual {v12}, Ljava/util/concurrent/atomic/AtomicBoolean;->get()Z

    .line 192
    .line 193
    .line 194
    move-result v12

    .line 195
    if-eq v4, v12, :cond_6

    .line 196
    .line 197
    move-object v12, v10

    .line 198
    goto :goto_1

    .line 199
    :cond_6
    move-object v12, v6

    .line 200
    :goto_1
    check-cast v7, Ljava/util/concurrent/atomic/AtomicReference;

    .line 201
    .line 202
    invoke-virtual {v7, v12}, Ljava/util/concurrent/atomic/AtomicReference;->getAndSet(Ljava/lang/Object;)Ljava/lang/Object;

    .line 203
    .line 204
    .line 205
    move-result-object v7

    .line 206
    check-cast v7, Ljava/io/OutputStream;

    .line 207
    .line 208
    check-cast v5, Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 209
    .line 210
    invoke-virtual {v5}, Ljava/util/concurrent/atomic/AtomicBoolean;->get()Z

    .line 211
    .line 212
    .line 213
    move-result v5

    .line 214
    if-eqz v5, :cond_7

    .line 215
    .line 216
    invoke-virtual {v10}, Ljava/io/OutputStream;->close()V

    .line 217
    .line 218
    .line 219
    move-object v10, v6

    .line 220
    :cond_7
    if-eqz v7, :cond_8

    .line 221
    .line 222
    invoke-virtual {v7}, Ljava/io/OutputStream;->close()V

    .line 223
    .line 224
    .line 225
    :cond_8
    monitor-exit v8
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_1

    .line 226
    :try_start_6
    move-object v5, v1

    .line 227
    check-cast v5, Lfkq;

    .line 228
    .line 229
    iget-object v5, v5, Lfkq;->b:Lvkh;

    .line 230
    .line 231
    aget-object v7, v2, v3

    .line 232
    .line 233
    move-object v8, v1

    .line 234
    check-cast v8, Lfkq;

    .line 235
    .line 236
    iget-object v8, v8, Lfkq;->d:Landroid/content/Context;

    .line 237
    .line 238
    const/16 v12, 0x23

    .line 239
    .line 240
    if-eqz v8, :cond_9

    .line 241
    .line 242
    sget v13, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 243
    .line 244
    if-lt v13, v12, :cond_9

    .line 245
    .line 246
    new-instance v6, Landroid/content/ContextParams$Builder;

    .line 247
    .line 248
    invoke-direct {v6}, Landroid/content/ContextParams$Builder;-><init>()V

    .line 249
    .line 250
    .line 251
    invoke-static {v6, v4}, Lmr$$ExternalSyntheticApiModelOutline1;->m(Landroid/content/ContextParams$Builder;Z)Landroid/content/ContextParams$Builder;

    .line 252
    .line 253
    .line 254
    move-result-object v4

    .line 255
    invoke-static {v4}, Lht$$ExternalSyntheticApiModelOutline0;->m(Landroid/content/ContextParams$Builder;)Landroid/content/ContextParams;

    .line 256
    .line 257
    .line 258
    move-result-object v4

    .line 259
    invoke-static {v8, v4}, Lht$$ExternalSyntheticApiModelOutline0;->m(Landroid/content/Context;Landroid/content/ContextParams;)Landroid/content/Context;

    .line 260
    .line 261
    .line 262
    move-result-object v4

    .line 263
    invoke-static {v4}, Lht$$ExternalSyntheticApiModelOutline0;->m(Landroid/content/Context;)Landroid/content/AttributionSource;

    .line 264
    .line 265
    .line 266
    move-result-object v6

    .line 267
    :cond_9
    if-eqz v6, :cond_a

    .line 268
    .line 269
    sget v4, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 270
    .line 271
    if-lt v4, v12, :cond_a

    .line 272
    .line 273
    invoke-static {}, Lvkj;->a()Lywl;

    .line 274
    .line 275
    .line 276
    move-result-object v4

    .line 277
    invoke-static {v5, v4, v6}, Lyxc;->e(Lacrs;Lywl;Landroid/os/Parcelable;)Lacrs;

    .line 278
    .line 279
    .line 280
    move-result-object v4

    .line 281
    move-object v5, v4

    .line 282
    check-cast v5, Lvkh;

    .line 283
    .line 284
    :cond_a
    sget-object v4, Lvkj;->a:Lywl;

    .line 285
    .line 286
    invoke-static {v5, v4, v7}, Lyxc;->e(Lacrs;Lywl;Landroid/os/Parcelable;)Lacrs;

    .line 287
    .line 288
    .line 289
    move-result-object v4

    .line 290
    check-cast v4, Lvkh;

    .line 291
    .line 292
    invoke-virtual {v4, v0}, Lvkh;->b(Lacsc;)Lacsc;

    .line 293
    .line 294
    .line 295
    move-result-object v0

    .line 296
    move-object v4, v1

    .line 297
    check-cast v4, Lfkq;

    .line 298
    .line 299
    iput-object v0, v4, Lfkq;->f:Lacsc;

    .line 300
    .line 301
    move-object v0, v1

    .line 302
    check-cast v0, Lfkq;

    .line 303
    .line 304
    iget-object v0, v0, Lfkq;->f:Lacsc;

    .line 305
    .line 306
    if-eqz v0, :cond_b

    .line 307
    .line 308
    check-cast v1, Lfkq;

    .line 309
    .line 310
    iget-object v0, v1, Lfkq;->f:Lacsc;

    .line 311
    .line 312
    invoke-interface {v0, v9}, Lacsc;->c(Ljava/lang/Object;)V

    .line 313
    .line 314
    .line 315
    :cond_b
    if-eqz v10, :cond_14

    .line 316
    .line 317
    array-length v0, v11

    .line 318
    if-lez v0, :cond_14

    .line 319
    .line 320
    invoke-virtual {v10, v11}, Ljava/io/OutputStream;->write([B)V
    :try_end_6
    .catch Ljava/io/IOException; {:try_start_6 .. :try_end_6} :catch_1
    .catch Ljava/lang/RuntimeException; {:try_start_6 .. :try_end_6} :catch_0

    .line 321
    .line 322
    .line 323
    return-void

    .line 324
    :catchall_1
    move-exception v0

    .line 325
    move-object v6, v10

    .line 326
    :goto_2
    :try_start_7
    monitor-exit v8
    :try_end_7
    .catchall {:try_start_7 .. :try_end_7} :catchall_2

    .line 327
    :try_start_8
    throw v0
    :try_end_8
    .catch Ljava/io/IOException; {:try_start_8 .. :try_end_8} :catch_3
    .catch Ljava/lang/RuntimeException; {:try_start_8 .. :try_end_8} :catch_2

    .line 328
    :catchall_2
    move-exception v0

    .line 329
    goto :goto_2

    .line 330
    :catch_0
    move-exception v0

    .line 331
    goto :goto_3

    .line 332
    :catch_1
    move-exception v0

    .line 333
    :goto_3
    move-object v6, v10

    .line 334
    goto :goto_4

    .line 335
    :catch_2
    move-exception v0

    .line 336
    goto :goto_4

    .line 337
    :catch_3
    move-exception v0

    .line 338
    :goto_4
    move-object v10, v0

    .line 339
    goto :goto_6

    .line 340
    :catch_4
    move-exception v0

    .line 341
    goto :goto_5

    .line 342
    :catch_5
    move-exception v0

    .line 343
    :goto_5
    move-object v10, v0

    .line 344
    move-object v2, v6

    .line 345
    :goto_6
    if-eqz v6, :cond_c

    .line 346
    .line 347
    :try_start_9
    invoke-virtual {v6}, Ljava/io/OutputStream;->close()V
    :try_end_9
    .catch Ljava/io/IOException; {:try_start_9 .. :try_end_9} :catch_6

    .line 348
    .line 349
    .line 350
    :catch_6
    :cond_c
    if-eqz v2, :cond_d

    .line 351
    .line 352
    :try_start_a
    aget-object v0, v2, v3

    .line 353
    .line 354
    invoke-virtual {v0}, Landroid/os/ParcelFileDescriptor;->close()V
    :try_end_a
    .catch Ljava/io/IOException; {:try_start_a .. :try_end_a} :catch_7

    .line 355
    .line 356
    .line 357
    :catch_7
    :cond_d
    sget-object v0, Lfkq;->a:Lxhg;

    .line 358
    .line 359
    invoke-virtual {v0}, Lxgw;->c()Lxhu;

    .line 360
    .line 361
    .line 362
    move-result-object v4

    .line 363
    const-string v5, "Failed to create and connect ASR pipe [Lite]"

    .line 364
    .line 365
    const-string v6, "com/google/android/apps/inputmethod/libs/agenticdictation/lite/JetsonLiteStreamingAsrAdapter"

    .line 366
    .line 367
    const-string v7, "connectStream"

    .line 368
    .line 369
    const/16 v8, 0x24b

    .line 370
    .line 371
    const-string v9, "JetsonLiteStreamingAsrAdapter.java"

    .line 372
    .line 373
    invoke-static/range {v4 .. v10}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 374
    .line 375
    .line 376
    return-void

    .line 377
    :cond_e
    iget-object v5, v0, Lfkf;->b:Ljava/lang/Object;

    .line 378
    .line 379
    iget-object v1, v0, Lfkf;->c:Ljava/lang/Object;

    .line 380
    .line 381
    iget-object v2, v0, Lfkf;->f:Ljava/lang/Object;

    .line 382
    .line 383
    move-object v3, v2

    .line 384
    iget-object v2, v0, Lfkf;->a:Ljava/lang/Object;

    .line 385
    .line 386
    move-object v4, v1

    .line 387
    iget-object v1, v0, Lfkf;->e:Ljava/lang/Object;

    .line 388
    .line 389
    iget-object v0, v0, Lfkf;->d:Ljava/lang/Object;

    .line 390
    .line 391
    check-cast v0, Laxc;

    .line 392
    .line 393
    check-cast v3, Lawp;

    .line 394
    .line 395
    check-cast v4, Lawp;

    .line 396
    .line 397
    invoke-virtual/range {v0 .. v5}, Laxc;->a(Laqf;Laqf;Lawp;Lawp;Ljava/util/Map$Entry;)V

    .line 398
    .line 399
    .line 400
    return-void

    .line 401
    :cond_f
    iget-object v1, v0, Lfkf;->a:Ljava/lang/Object;

    .line 402
    .line 403
    move-object v6, v1

    .line 404
    check-cast v6, Lfkk;

    .line 405
    .line 406
    iget-object v7, v6, Lfkk;->h:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 407
    .line 408
    iget-object v8, v0, Lfkf;->e:Ljava/lang/Object;

    .line 409
    .line 410
    iget-object v9, v0, Lfkf;->d:Ljava/lang/Object;

    .line 411
    .line 412
    invoke-virtual {v7}, Ljava/util/concurrent/atomic/AtomicBoolean;->get()Z

    .line 413
    .line 414
    .line 415
    move-result v7

    .line 416
    if-eqz v7, :cond_14

    .line 417
    .line 418
    iget-object v7, v0, Lfkf;->b:Ljava/lang/Object;

    .line 419
    .line 420
    invoke-virtual {v6}, Lfkk;->c()V

    .line 421
    .line 422
    .line 423
    invoke-virtual {v6}, Lfkk;->f()V

    .line 424
    .line 425
    .line 426
    check-cast v7, [B

    .line 427
    .line 428
    array-length v10, v7

    .line 429
    const/4 v11, 0x4

    .line 430
    if-lt v10, v11, :cond_11

    .line 431
    .line 432
    aget-byte v10, v7, v3

    .line 433
    .line 434
    const/16 v11, 0x4f

    .line 435
    .line 436
    if-ne v10, v11, :cond_11

    .line 437
    .line 438
    aget-byte v4, v7, v4

    .line 439
    .line 440
    const/16 v10, 0x67

    .line 441
    .line 442
    if-ne v4, v10, :cond_11

    .line 443
    .line 444
    aget-byte v4, v7, v5

    .line 445
    .line 446
    if-ne v4, v10, :cond_11

    .line 447
    .line 448
    aget-byte v2, v7, v2

    .line 449
    .line 450
    const/16 v4, 0x53

    .line 451
    .line 452
    if-ne v2, v4, :cond_11

    .line 453
    .line 454
    sget v2, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 455
    .line 456
    const/16 v4, 0x1f

    .line 457
    .line 458
    if-lt v2, v4, :cond_10

    .line 459
    .line 460
    const/16 v5, 0x14

    .line 461
    .line 462
    goto :goto_7

    .line 463
    :cond_10
    move/from16 v17, v3

    .line 464
    .line 465
    goto :goto_8

    .line 466
    :cond_11
    :goto_7
    move/from16 v17, v5

    .line 467
    .line 468
    :goto_8
    iget-object v2, v0, Lfkf;->f:Ljava/lang/Object;

    .line 469
    .line 470
    const-string v4, "JetsonLiteRecognizer.java"

    .line 471
    .line 472
    if-nez v17, :cond_12

    .line 473
    .line 474
    sget-object v0, Lfkk;->a:Lxhg;

    .line 475
    .line 476
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 477
    .line 478
    .line 479
    move-result-object v0

    .line 480
    check-cast v0, Lxhd;

    .line 481
    .line 482
    const-string v1, "com/google/android/apps/inputmethod/libs/agenticdictation/lite/JetsonLiteRecognizer"

    .line 483
    .line 484
    const-string v3, "retryBatchRecognitionInternal"

    .line 485
    .line 486
    const/16 v5, 0x1ac

    .line 487
    .line 488
    invoke-interface {v0, v1, v3, v5, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 489
    .line 490
    .line 491
    move-result-object v0

    .line 492
    check-cast v0, Lxhd;

    .line 493
    .line 494
    const-string v1, "Unsupported audio encoding for retry on this SDK version."

    .line 495
    .line 496
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 497
    .line 498
    .line 499
    sget-object v0, Lkte;->a:Lkte;

    .line 500
    .line 501
    invoke-interface {v2, v0}, Lktf;->b(Lkte;)V

    .line 502
    .line 503
    .line 504
    goto :goto_a

    .line 505
    :cond_12
    iget-object v0, v0, Lfkf;->c:Ljava/lang/Object;

    .line 506
    .line 507
    new-instance v11, Ljava/io/ByteArrayInputStream;

    .line 508
    .line 509
    invoke-direct {v11, v7}, Ljava/io/ByteArrayInputStream;-><init>([B)V

    .line 510
    .line 511
    .line 512
    iput-object v11, v6, Lfkk;->f:Ljava/io/InputStream;

    .line 513
    .line 514
    check-cast v0, Lktt;

    .line 515
    .line 516
    iget-object v5, v0, Lktt;->b:Lskw;

    .line 517
    .line 518
    if-eqz v5, :cond_13

    .line 519
    .line 520
    invoke-virtual {v5}, Lskw;->t()Ljava/util/Locale;

    .line 521
    .line 522
    .line 523
    move-result-object v5

    .line 524
    goto :goto_9

    .line 525
    :cond_13
    invoke-static {}, Ljava/util/Locale;->getDefault()Ljava/util/Locale;

    .line 526
    .line 527
    .line 528
    move-result-object v5

    .line 529
    :goto_9
    move-object v12, v5

    .line 530
    invoke-static {v0}, Lfkk;->b(Lktt;)Lwyx;

    .line 531
    .line 532
    .line 533
    move-result-object v13

    .line 534
    :try_start_b
    move-object v0, v1

    .line 535
    check-cast v0, Lfkk;

    .line 536
    .line 537
    iget-object v10, v0, Lfkk;->d:Lfkd;

    .line 538
    .line 539
    new-instance v0, Lfki;

    .line 540
    .line 541
    move-object v5, v1

    .line 542
    check-cast v5, Lfkk;

    .line 543
    .line 544
    invoke-direct {v0, v5}, Lfki;-><init>(Lfkk;)V

    .line 545
    .line 546
    .line 547
    move-object v14, v9

    .line 548
    check-cast v14, Lpgo;

    .line 549
    .line 550
    move-object v15, v8

    .line 551
    check-cast v15, Landroid/view/inputmethod/EditorInfo;

    .line 552
    .line 553
    const/16 v16, 0x0

    .line 554
    .line 555
    const/16 v19, 0x0

    .line 556
    .line 557
    move-object/from16 v18, v0

    .line 558
    .line 559
    invoke-virtual/range {v10 .. v19}, Lfkd;->b(Ljava/io/InputStream;Ljava/util/Locale;Lwyx;Lpgo;Landroid/view/inputmethod/EditorInfo;ZILfkc;Ltli;)Lycb;

    .line 560
    .line 561
    .line 562
    move-result-object v0

    .line 563
    check-cast v1, Lfkk;

    .line 564
    .line 565
    iput-object v0, v1, Lfkk;->k:Lycb;
    :try_end_b
    .catch Ljava/lang/RuntimeException; {:try_start_b .. :try_end_b} :catch_8

    .line 566
    .line 567
    invoke-interface {v2}, Lktf;->g()V

    .line 568
    .line 569
    .line 570
    new-instance v1, Lfkj;

    .line 571
    .line 572
    invoke-direct {v1, v6, v2, v3}, Lfkj;-><init>(Lfkk;Lktf;I)V

    .line 573
    .line 574
    .line 575
    invoke-static {}, Lnqa;->a()Lnqa;

    .line 576
    .line 577
    .line 578
    move-result-object v2

    .line 579
    iget-object v2, v2, Lnqa;->c:Lycf;

    .line 580
    .line 581
    invoke-static {v0, v1, v2}, Lxku;->au(Lycb;Lybn;Ljava/util/concurrent/Executor;)V

    .line 582
    .line 583
    .line 584
    goto :goto_a

    .line 585
    :catch_8
    move-exception v0

    .line 586
    move-object/from16 v16, v0

    .line 587
    .line 588
    sget-object v0, Lfkk;->a:Lxhg;

    .line 589
    .line 590
    invoke-virtual {v0}, Lxgw;->c()Lxhu;

    .line 591
    .line 592
    .line 593
    move-result-object v10

    .line 594
    const-string v11, "Failed to start JetsonLite recognition [Lite]."

    .line 595
    .line 596
    const-string v12, "com/google/android/apps/inputmethod/libs/agenticdictation/lite/JetsonLiteRecognizer"

    .line 597
    .line 598
    const-string v13, "retryBatchRecognitionInternal"

    .line 599
    .line 600
    const/16 v14, 0x1cc

    .line 601
    .line 602
    move-object v15, v4

    .line 603
    invoke-static/range {v10 .. v16}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 604
    .line 605
    .line 606
    invoke-virtual {v6}, Lfkk;->c()V

    .line 607
    .line 608
    .line 609
    sget-object v0, Lkte;->e:Lkte;

    .line 610
    .line 611
    invoke-interface {v2, v0}, Lktf;->b(Lkte;)V

    .line 612
    .line 613
    .line 614
    :cond_14
    :goto_a
    return-void
.end method
