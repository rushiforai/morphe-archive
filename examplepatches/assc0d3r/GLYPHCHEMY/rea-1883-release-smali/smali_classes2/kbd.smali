.class public final Lkbd;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lqml;


# instance fields
.field final synthetic a:Lkbe;

.field private final b:Landroid/content/Context;

.field private final c:Ljava/util/List;


# direct methods
.method public constructor <init>(Lkbe;Landroid/content/Context;)V
    .locals 0

    .line 1
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lkbd;->a:Lkbe;

    .line 5
    .line 6
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 7
    .line 8
    .line 9
    new-instance p1, Ljava/util/ArrayList;

    .line 10
    .line 11
    invoke-direct {p1}, Ljava/util/ArrayList;-><init>()V

    .line 12
    .line 13
    .line 14
    iput-object p1, p0, Lkbd;->c:Ljava/util/List;

    .line 15
    .line 16
    iput-object p2, p0, Lkbd;->b:Landroid/content/Context;

    .line 17
    .line 18
    return-void
.end method


# virtual methods
.method public final a()I
    .locals 0

    .line 1
    const/4 p0, 0x1

    .line 2
    return p0
.end method

.method public final b()J
    .locals 2

    .line 1
    const-wide/16 v0, 0x0

    .line 2
    .line 3
    return-wide v0
.end method

.method public final c()J
    .locals 2

    .line 1
    const-wide/16 v0, 0x0

    .line 2
    .line 3
    return-wide v0
.end method

.method public final d(Landroid/view/MotionEvent;I)Landroid/view/View;
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return-object p0
.end method

.method public final dB()Lmrd;
    .locals 0

    .line 1
    sget-object p0, Lmqv;->c:Lmrd;

    .line 2
    .line 3
    return-object p0
.end method

.method public final e(Lqgi;)Landroid/view/View;
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return-object p0
.end method

.method public final f()Landroid/view/View;
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return-object p0
.end method

.method public final synthetic h()Lcom/google/android/libraries/inputmethod/metadata/ImeDef;
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return-object p0
.end method

.method public final i()Lcom/google/android/libraries/inputmethod/metadata/KeyboardDef;
    .locals 0

    .line 1
    new-instance p0, Lqfo;

    .line 2
    .line 3
    invoke-direct {p0}, Lqfo;-><init>()V

    .line 4
    .line 5
    .line 6
    invoke-virtual {p0}, Lqfo;->b()Lcom/google/android/libraries/inputmethod/metadata/KeyboardDef;

    .line 7
    .line 8
    .line 9
    move-result-object p0

    .line 10
    return-object p0
.end method

.method public final j()Lcom/google/android/libraries/inputmethod/metadata/KeyboardViewDef;
    .locals 0

    .line 1
    new-instance p0, Lqgg;

    .line 2
    .line 3
    invoke-direct {p0}, Lqgg;-><init>()V

    .line 4
    .line 5
    .line 6
    invoke-virtual {p0}, Lqgg;->c()Lcom/google/android/libraries/inputmethod/metadata/KeyboardViewDef;

    .line 7
    .line 8
    .line 9
    move-result-object p0

    .line 10
    return-object p0
.end method

.method public final k()Lqhw;
    .locals 0

    .line 1
    iget-object p0, p0, Lkbd;->a:Lkbe;

    .line 2
    .line 3
    iget-object p0, p0, Lkbe;->m:Lqhw;

    .line 4
    .line 5
    return-object p0
.end method

.method public final l()Lqxf;
    .locals 0

    .line 1
    iget-object p0, p0, Lkbd;->a:Lkbe;

    .line 2
    .line 3
    invoke-virtual {p0}, Lojv;->aj()Loki;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    invoke-virtual {p0}, Loki;->E()Lqxf;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    return-object p0
.end method

.method public final m(Lojl;)V
    .locals 0

    .line 1
    iget-object p0, p0, Lkbd;->c:Ljava/util/List;

    .line 2
    .line 3
    invoke-interface {p0, p1}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final n()V
    .locals 0

    .line 1
    return-void
.end method

.method public final o(Lojj;)V
    .locals 18

    .line 1
    move-object/from16 v1, p0

    .line 2
    .line 3
    move-object/from16 v0, p1

    .line 4
    .line 5
    invoke-virtual {v0}, Lojj;->g()Lqey;

    .line 6
    .line 7
    .line 8
    move-result-object v2

    .line 9
    if-eqz v2, :cond_13

    .line 10
    .line 11
    iget v2, v2, Lqey;->c:I

    .line 12
    .line 13
    const/16 v3, -0x2733

    .line 14
    .line 15
    const-string v4, "fireEvent"

    .line 16
    .line 17
    const-string v5, "com/google/android/apps/inputmethod/libs/stylus/StylusModule$HandwritingMotionEventHandlerDelegate"

    .line 18
    .line 19
    const-string v6, "StylusModule.java"

    .line 20
    .line 21
    if-eq v2, v3, :cond_1

    .line 22
    .line 23
    iget-object v3, v1, Lkbd;->a:Lkbe;

    .line 24
    .line 25
    const/16 v7, -0x2732

    .line 26
    .line 27
    if-eq v2, v7, :cond_0

    .line 28
    .line 29
    iget-object v2, v3, Lkbe;->e:Lkao;

    .line 30
    .line 31
    invoke-virtual {v2, v0}, Lkao;->m(Lojj;)Z

    .line 32
    .line 33
    .line 34
    move-result v2

    .line 35
    if-nez v2, :cond_13

    .line 36
    .line 37
    iget-object v1, v1, Lkbd;->c:Ljava/util/List;

    .line 38
    .line 39
    invoke-interface {v1}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 40
    .line 41
    .line 42
    move-result-object v1

    .line 43
    :goto_0
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    .line 44
    .line 45
    .line 46
    move-result v2

    .line 47
    if-eqz v2, :cond_13

    .line 48
    .line 49
    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 50
    .line 51
    .line 52
    move-result-object v2

    .line 53
    check-cast v2, Lojl;

    .line 54
    .line 55
    invoke-interface {v2, v0}, Lojl;->m(Lojj;)Z

    .line 56
    .line 57
    .line 58
    move-result v2

    .line 59
    if-nez v2, :cond_13

    .line 60
    .line 61
    goto :goto_0

    .line 62
    :cond_0
    iget-object v0, v3, Lkbe;->e:Lkao;

    .line 63
    .line 64
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 65
    .line 66
    .line 67
    move-result-object v1

    .line 68
    iput-object v1, v0, Lkao;->w:Lj$/time/Instant;

    .line 69
    .line 70
    sget-object v0, Lkbe;->a:Lxhg;

    .line 71
    .line 72
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 73
    .line 74
    .line 75
    move-result-object v0

    .line 76
    check-cast v0, Lxhd;

    .line 77
    .line 78
    const/16 v1, 0x174

    .line 79
    .line 80
    invoke-interface {v0, v5, v4, v1, v6}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 81
    .line 82
    .line 83
    move-result-object v0

    .line 84
    check-cast v0, Lxhd;

    .line 85
    .line 86
    const-string v1, "user starts handwriting"

    .line 87
    .line 88
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 89
    .line 90
    .line 91
    invoke-virtual {v3}, Lkbe;->B()V

    .line 92
    .line 93
    .line 94
    return-void

    .line 95
    :cond_1
    sget-object v0, Lkbe;->a:Lxhg;

    .line 96
    .line 97
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 98
    .line 99
    .line 100
    move-result-object v0

    .line 101
    check-cast v0, Lxhd;

    .line 102
    .line 103
    const/16 v2, 0x178

    .line 104
    .line 105
    invoke-interface {v0, v5, v4, v2, v6}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 106
    .line 107
    .line 108
    move-result-object v0

    .line 109
    check-cast v0, Lxhd;

    .line 110
    .line 111
    const-string v2, "user stops handwriting and strokes faded out"

    .line 112
    .line 113
    invoke-interface {v0, v2}, Lxhd;->t(Ljava/lang/String;)V

    .line 114
    .line 115
    .line 116
    iget-object v0, v1, Lkbd;->a:Lkbe;

    .line 117
    .line 118
    iget-object v3, v0, Lkbe;->e:Lkao;

    .line 119
    .line 120
    iget-object v0, v3, Lkao;->i:Lpfg;

    .line 121
    .line 122
    if-nez v0, :cond_2

    .line 123
    .line 124
    iget-boolean v2, v3, Lkao;->u:Z

    .line 125
    .line 126
    if-eqz v2, :cond_12

    .line 127
    .line 128
    :cond_2
    sget v2, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 129
    .line 130
    const/16 v4, 0x21

    .line 131
    .line 132
    if-lt v2, v4, :cond_12

    .line 133
    .line 134
    iget-object v2, v3, Lkao;->A:Lqhw;

    .line 135
    .line 136
    sget-object v4, Lrlj;->b:Lrlj;

    .line 137
    .line 138
    iget-object v5, v3, Lkao;->l:Landroid/graphics/RectF;

    .line 139
    .line 140
    const/4 v8, 0x1

    .line 141
    new-array v6, v8, [Ljava/lang/Object;

    .line 142
    .line 143
    const/4 v9, 0x0

    .line 144
    aput-object v5, v6, v9

    .line 145
    .line 146
    invoke-interface {v2, v4, v6}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 147
    .line 148
    .line 149
    iget-object v2, v3, Lkao;->g:Lcom/google/android/libraries/handwriting/classifiers/ScribeRecognizerJNI$ScribeRecognitionCandidate;

    .line 150
    .line 151
    const-string v10, ""

    .line 152
    .line 153
    if-eqz v2, :cond_3

    .line 154
    .line 155
    iget-object v2, v2, Lcom/google/android/libraries/handwriting/classifiers/ScribeRecognizerJNI$ScribeRecognitionCandidate;->text:Lcom/google/android/libraries/handwriting/base/RecognitionResult;

    .line 156
    .line 157
    invoke-virtual {v2, v9}, Lcom/google/android/libraries/handwriting/base/RecognitionResult;->b(I)Lmql;

    .line 158
    .line 159
    .line 160
    move-result-object v2

    .line 161
    iget-object v2, v2, Lmql;->a:Ljava/lang/String;

    .line 162
    .line 163
    move-object v11, v2

    .line 164
    goto :goto_1

    .line 165
    :cond_3
    move-object v11, v10

    .line 166
    :goto_1
    iget-object v12, v3, Lkao;->h:Lmqo;

    .line 167
    .line 168
    sget v2, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 169
    .line 170
    const/16 v4, 0x22

    .line 171
    .line 172
    const/4 v13, 0x5

    .line 173
    const/4 v15, 0x0

    .line 174
    if-lt v2, v4, :cond_a

    .line 175
    .line 176
    if-eqz v12, :cond_a

    .line 177
    .line 178
    invoke-virtual {v12}, Lmqo;->size()I

    .line 179
    .line 180
    .line 181
    move-result v2

    .line 182
    if-ne v2, v8, :cond_a

    .line 183
    .line 184
    :try_start_0
    invoke-virtual {v3, v12}, Lkao;->b(Lmqo;)Landroid/graphics/RectF;

    .line 185
    .line 186
    .line 187
    move-result-object v2

    .line 188
    iget-object v4, v3, Lkao;->f:Lcom/google/android/libraries/handwriting/classifiers/ScribeRecognizerJNI$ScribeRecognitionCandidate;

    .line 189
    .line 190
    iget-object v5, v3, Lkao;->g:Lcom/google/android/libraries/handwriting/classifiers/ScribeRecognizerJNI$ScribeRecognitionCandidate;

    .line 191
    .line 192
    if-eq v4, v5, :cond_a

    .line 193
    .line 194
    if-eqz v4, :cond_a

    .line 195
    .line 196
    iget v5, v4, Lcom/google/android/libraries/handwriting/classifiers/ScribeRecognizerJNI$ScribeRecognitionCandidate;->gesture:I
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_2

    .line 197
    .line 198
    const/16 v6, 0x9

    .line 199
    .line 200
    if-ne v5, v6, :cond_4

    .line 201
    .line 202
    :try_start_1
    iget-object v5, v3, Lkao;->m:Ljava/lang/String;

    .line 203
    .line 204
    if-eqz v5, :cond_4

    .line 205
    .line 206
    iget-object v0, v3, Lkao;->B:Lacjv;

    .line 207
    .line 208
    const/16 v2, -0x2722

    .line 209
    .line 210
    invoke-static {v2, v5}, Lojj;->e(ILjava/lang/Object;)Lojj;

    .line 211
    .line 212
    .line 213
    move-result-object v2

    .line 214
    invoke-virtual {v0, v2}, Lacjv;->W(Lojj;)V
    :try_end_1
    .catch Ljava/lang/Exception; {:try_start_1 .. :try_end_1} :catch_0

    .line 215
    .line 216
    .line 217
    goto/16 :goto_9

    .line 218
    .line 219
    :cond_4
    :try_start_2
    invoke-virtual {v3, v4, v11, v2, v12}, Lkao;->c(Lcom/google/android/libraries/handwriting/classifiers/ScribeRecognizerJNI$ScribeRecognitionCandidate;Ljava/lang/String;Landroid/graphics/RectF;Lmqo;)Landroid/view/inputmethod/HandwritingGesture;

    .line 220
    .line 221
    .line 222
    move-result-object v4

    .line 223
    iget-object v2, v3, Lkao;->f:Lcom/google/android/libraries/handwriting/classifiers/ScribeRecognizerJNI$ScribeRecognitionCandidate;

    .line 224
    .line 225
    iget v5, v2, Lcom/google/android/libraries/handwriting/classifiers/ScribeRecognizerJNI$ScribeRecognitionCandidate;->gesture:I

    .line 226
    .line 227
    new-instance v6, Lmqo;

    .line 228
    .line 229
    invoke-direct {v6}, Lmqo;-><init>()V

    .line 230
    .line 231
    .line 232
    invoke-virtual {v6, v12}, Lmqo;->addAll(Ljava/util/Collection;)Z

    .line 233
    .line 234
    .line 235
    if-eqz v4, :cond_a

    .line 236
    .line 237
    if-eqz v0, :cond_a

    .line 238
    .line 239
    invoke-virtual {v3}, Lkao;->d()Lpgo;

    .line 240
    .line 241
    .line 242
    move-result-object v7

    .line 243
    iput-object v15, v3, Lkao;->j:Landroid/os/CancellationSignal;

    .line 244
    .line 245
    new-instance v2, Lkal;

    .line 246
    .line 247
    invoke-direct/range {v2 .. v7}, Lkal;-><init>(Lkao;Landroid/view/inputmethod/HandwritingGesture;ILmqo;Lpgo;)V

    .line 248
    .line 249
    .line 250
    const-string v5, "HandwritingEventHandler.java"

    .line 251
    .line 252
    sget-object v6, Lkao;->a:Lxhg;

    .line 253
    .line 254
    invoke-virtual {v6}, Lxgw;->b()Lxhu;

    .line 255
    .line 256
    .line 257
    move-result-object v6

    .line 258
    check-cast v6, Lxhd;

    .line 259
    .line 260
    const-string v7, "com/google/android/apps/inputmethod/libs/stylus/HandwritingEventHandler"

    .line 261
    .line 262
    const-string v14, "performHandwritingGesture"

    .line 263
    .line 264
    const/16 v9, 0x3bb

    .line 265
    .line 266
    invoke-interface {v6, v7, v14, v9, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 267
    .line 268
    .line 269
    move-result-object v5

    .line 270
    check-cast v5, Lxhd;

    .line 271
    .line 272
    const-string v6, "Performing gesture type = %s"

    .line 273
    .line 274
    invoke-virtual {v4}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 275
    .line 276
    .line 277
    move-result-object v7

    .line 278
    invoke-interface {v5, v6, v7}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 279
    .line 280
    .line 281
    invoke-static {v4}, Laov$$ExternalSyntheticApiModelOutline0;->m$7(Ljava/lang/Object;)Z

    .line 282
    .line 283
    .line 284
    move-result v5

    .line 285
    if-eqz v5, :cond_8

    .line 286
    .line 287
    iget-object v5, v3, Lkao;->n:Lkau;

    .line 288
    .line 289
    iget-boolean v6, v5, Lkau;->c:Z

    .line 290
    .line 291
    if-eqz v6, :cond_7

    .line 292
    .line 293
    invoke-static {v4}, Laov$$ExternalSyntheticApiModelOutline0;->m(Ljava/lang/Object;)Landroid/view/inputmethod/InsertModeGesture;

    .line 294
    .line 295
    .line 296
    move-result-object v4

    .line 297
    iput-object v0, v5, Lkau;->b:Lpfg;

    .line 298
    .line 299
    invoke-static {}, Landroid/os/SystemClock;->uptimeMillis()J

    .line 300
    .line 301
    .line 302
    move-result-wide v6

    .line 303
    iput-wide v6, v5, Lkau;->d:J

    .line 304
    .line 305
    iget v6, v5, Lkau;->g:I
    :try_end_2
    .catch Ljava/lang/Exception; {:try_start_2 .. :try_end_2} :catch_2

    .line 306
    .line 307
    if-eq v6, v8, :cond_6

    .line 308
    .line 309
    :try_start_3
    invoke-static {v4}, Low$$ExternalSyntheticApiModelOutline1;->m(Landroid/view/inputmethod/InsertModeGesture;)Ljava/lang/String;

    .line 310
    .line 311
    .line 312
    move-result-object v4

    .line 313
    if-eqz v4, :cond_5

    .line 314
    .line 315
    invoke-virtual {v4}, Ljava/lang/String;->isEmpty()Z

    .line 316
    .line 317
    .line 318
    move-result v5

    .line 319
    if-nez v5, :cond_5

    .line 320
    .line 321
    invoke-interface {v0, v4, v8}, Lpfg;->r(Ljava/lang/CharSequence;I)V

    .line 322
    .line 323
    .line 324
    :cond_5
    invoke-static {v2, v13}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/util/function/IntConsumer;I)V
    :try_end_3
    .catch Ljava/lang/Exception; {:try_start_3 .. :try_end_3} :catch_0

    .line 325
    .line 326
    .line 327
    goto/16 :goto_9

    .line 328
    .line 329
    :catch_0
    move-exception v0

    .line 330
    move-object v9, v0

    .line 331
    move/from16 v17, v8

    .line 332
    .line 333
    goto/16 :goto_4

    .line 334
    .line 335
    :cond_6
    :try_start_4
    new-instance v6, Landroid/view/inputmethod/InsertGesture$Builder;

    .line 336
    .line 337
    invoke-direct {v6}, Landroid/view/inputmethod/InsertGesture$Builder;-><init>()V

    .line 338
    .line 339
    .line 340
    const-string v7, "                                                        "

    .line 341
    .line 342
    invoke-static {v6, v7}, Laov$$ExternalSyntheticApiModelOutline0;->m(Landroid/view/inputmethod/InsertGesture$Builder;Ljava/lang/String;)Landroid/view/inputmethod/InsertGesture$Builder;

    .line 343
    .line 344
    .line 345
    move-result-object v6

    .line 346
    invoke-static {v4}, Low$$ExternalSyntheticApiModelOutline1;->m(Landroid/view/inputmethod/InsertModeGesture;)Landroid/graphics/PointF;

    .line 347
    .line 348
    .line 349
    move-result-object v7

    .line 350
    invoke-static {v6, v7}, Laov$$ExternalSyntheticApiModelOutline0;->m(Landroid/view/inputmethod/InsertGesture$Builder;Landroid/graphics/PointF;)Landroid/view/inputmethod/InsertGesture$Builder;

    .line 351
    .line 352
    .line 353
    move-result-object v6

    .line 354
    invoke-static {v4}, Low$$ExternalSyntheticApiModelOutline1;->m(Landroid/view/inputmethod/InsertModeGesture;)Ljava/lang/String;

    .line 355
    .line 356
    .line 357
    move-result-object v7

    .line 358
    invoke-static {v6, v7}, Laov$$ExternalSyntheticApiModelOutline0;->m$1(Landroid/view/inputmethod/InsertGesture$Builder;Ljava/lang/String;)Landroid/view/inputmethod/InsertGesture$Builder;

    .line 359
    .line 360
    .line 361
    move-result-object v6

    .line 362
    invoke-static {v6}, Laov$$ExternalSyntheticApiModelOutline0;->m(Landroid/view/inputmethod/InsertGesture$Builder;)Landroid/view/inputmethod/InsertGesture;

    .line 363
    .line 364
    .line 365
    move-result-object v6

    .line 366
    iget-object v7, v5, Lkau;->e:Ljava/util/function/Consumer;

    .line 367
    .line 368
    new-instance v9, Lqey;
    :try_end_4
    .catch Ljava/lang/Exception; {:try_start_4 .. :try_end_4} :catch_2

    .line 369
    .line 370
    const v14, -0xaae61

    .line 371
    .line 372
    .line 373
    move/from16 v17, v8

    .line 374
    .line 375
    const v8, 0x7fffffff

    .line 376
    .line 377
    .line 378
    :try_start_5
    invoke-direct {v9, v14, v15, v15, v8}, Lqey;-><init>(ILqex;Ljava/lang/Object;I)V

    .line 379
    .line 380
    .line 381
    invoke-static {v9}, Lojj;->d(Lqey;)Lojj;

    .line 382
    .line 383
    .line 384
    move-result-object v8

    .line 385
    invoke-static {v7, v8}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/util/function/Consumer;Ljava/lang/Object;)V

    .line 386
    .line 387
    .line 388
    new-instance v7, Lcss;

    .line 389
    .line 390
    const/16 v8, 0x8

    .line 391
    .line 392
    invoke-direct {v7, v8}, Lcss;-><init>(I)V

    .line 393
    .line 394
    .line 395
    new-instance v8, Lkat;

    .line 396
    .line 397
    invoke-direct {v8, v5, v2, v4}, Lkat;-><init>(Lkau;Ljava/util/function/IntConsumer;Landroid/view/inputmethod/InsertModeGesture;)V

    .line 398
    .line 399
    .line 400
    invoke-interface {v0, v6, v7, v8}, Lpfg;->z(Landroid/view/inputmethod/HandwritingGesture;Ljava/util/concurrent/Executor;Ljava/util/function/IntConsumer;)V

    .line 401
    .line 402
    .line 403
    goto/16 :goto_9

    .line 404
    .line 405
    :cond_7
    move/from16 v17, v8

    .line 406
    .line 407
    invoke-static {}, Landroid/os/SystemClock;->uptimeMillis()J

    .line 408
    .line 409
    .line 410
    move-result-wide v6

    .line 411
    iput-wide v6, v5, Lkau;->d:J

    .line 412
    .line 413
    goto :goto_2

    .line 414
    :cond_8
    move/from16 v17, v8

    .line 415
    .line 416
    :goto_2
    iget-object v5, v3, Lkao;->y:Ljava/util/List;

    .line 417
    .line 418
    invoke-virtual {v4}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 419
    .line 420
    .line 421
    move-result-object v6

    .line 422
    invoke-interface {v5, v6}, Ljava/util/List;->contains(Ljava/lang/Object;)Z

    .line 423
    .line 424
    .line 425
    move-result v5

    .line 426
    if-nez v5, :cond_9

    .line 427
    .line 428
    sget-object v5, Lrjt;->c:Lomh;

    .line 429
    .line 430
    invoke-interface {v5}, Lomh;->g()Ljava/lang/Object;

    .line 431
    .line 432
    .line 433
    move-result-object v5

    .line 434
    check-cast v5, Ljava/lang/Boolean;

    .line 435
    .line 436
    invoke-virtual {v5}, Ljava/lang/Boolean;->booleanValue()Z

    .line 437
    .line 438
    .line 439
    move-result v5

    .line 440
    if-nez v5, :cond_9

    .line 441
    .line 442
    invoke-static {}, Laakf;->l()Lpho;

    .line 443
    .line 444
    .line 445
    move-result-object v0

    .line 446
    if-eqz v0, :cond_12

    .line 447
    .line 448
    invoke-interface {v0}, Lpho;->a()Landroid/content/Context;

    .line 449
    .line 450
    .line 451
    move-result-object v0

    .line 452
    const/4 v2, 0x0

    .line 453
    new-array v4, v2, [Ljava/lang/Object;

    .line 454
    .line 455
    const v5, 0x7f140b0f

    .line 456
    .line 457
    .line 458
    invoke-static {v0, v2, v5, v4}, Lnrp;->aj(Landroid/content/Context;II[Ljava/lang/Object;)V

    .line 459
    .line 460
    .line 461
    goto/16 :goto_9

    .line 462
    .line 463
    :cond_9
    new-instance v5, Lcss;

    .line 464
    .line 465
    const/4 v6, 0x7

    .line 466
    invoke-direct {v5, v6}, Lcss;-><init>(I)V

    .line 467
    .line 468
    .line 469
    invoke-interface {v0, v4, v5, v2}, Lpfg;->z(Landroid/view/inputmethod/HandwritingGesture;Ljava/util/concurrent/Executor;Ljava/util/function/IntConsumer;)V
    :try_end_5
    .catch Ljava/lang/Exception; {:try_start_5 .. :try_end_5} :catch_1

    .line 470
    .line 471
    .line 472
    goto/16 :goto_9

    .line 473
    .line 474
    :catch_1
    move-exception v0

    .line 475
    goto :goto_3

    .line 476
    :catch_2
    move-exception v0

    .line 477
    move/from16 v17, v8

    .line 478
    .line 479
    :goto_3
    move-object v9, v0

    .line 480
    :goto_4
    sget-object v0, Lkao;->a:Lxhg;

    .line 481
    .line 482
    invoke-virtual {v0}, Lxgw;->c()Lxhu;

    .line 483
    .line 484
    .line 485
    move-result-object v4

    .line 486
    const/16 v7, 0x17e

    .line 487
    .line 488
    const-string v8, "HandwritingEventHandler.java"

    .line 489
    .line 490
    const-string v5, "com/google/android/apps/inputmethod/libs/stylus/HandwritingEventHandler"

    .line 491
    .line 492
    const-string v6, "onFinishHandwriting"

    .line 493
    .line 494
    invoke-static/range {v4 .. v9}, Ldkc;->g(Lxhu;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 495
    .line 496
    .line 497
    goto :goto_5

    .line 498
    :cond_a
    move/from16 v17, v8

    .line 499
    .line 500
    :goto_5
    iget-boolean v0, v3, Lkao;->u:Z

    .line 501
    .line 502
    if-eqz v0, :cond_b

    .line 503
    .line 504
    iput-object v11, v3, Lkao;->v:Ljava/lang/String;

    .line 505
    .line 506
    goto :goto_6

    .line 507
    :cond_b
    invoke-virtual {v3}, Lkao;->e()V

    .line 508
    .line 509
    .line 510
    const/4 v2, 0x0

    .line 511
    invoke-virtual {v3, v11, v2}, Lkao;->f(Ljava/lang/String;Z)V

    .line 512
    .line 513
    .line 514
    :goto_6
    iget-object v0, v3, Lkao;->k:Landroid/os/CancellationSignal;

    .line 515
    .line 516
    if-eqz v0, :cond_10

    .line 517
    .line 518
    invoke-virtual {v0}, Landroid/os/CancellationSignal;->isCanceled()Z

    .line 519
    .line 520
    .line 521
    move-result v0

    .line 522
    if-nez v0, :cond_10

    .line 523
    .line 524
    iget-boolean v0, v3, Lkao;->t:Z

    .line 525
    .line 526
    if-eqz v0, :cond_f

    .line 527
    .line 528
    iget-boolean v0, v3, Lkao;->o:Z

    .line 529
    .line 530
    if-eqz v0, :cond_e

    .line 531
    .line 532
    iget-object v0, v3, Lkao;->i:Lpfg;

    .line 533
    .line 534
    if-eqz v0, :cond_e

    .line 535
    .line 536
    const/16 v2, 0x258

    .line 537
    .line 538
    invoke-interface {v0, v2}, Lpfg;->L(I)Ljava/lang/CharSequence;

    .line 539
    .line 540
    .line 541
    move-result-object v4

    .line 542
    if-nez v4, :cond_c

    .line 543
    .line 544
    move-object v4, v10

    .line 545
    :cond_c
    invoke-interface {v0, v2}, Lpfg;->K(I)Ljava/lang/CharSequence;

    .line 546
    .line 547
    .line 548
    move-result-object v0

    .line 549
    if-eqz v0, :cond_d

    .line 550
    .line 551
    move-object v10, v0

    .line 552
    :cond_d
    invoke-interface {v10}, Ljava/lang/CharSequence;->length()I

    .line 553
    .line 554
    .line 555
    move-result v0

    .line 556
    if-eqz v0, :cond_e

    .line 557
    .line 558
    invoke-interface {v4}, Ljava/lang/CharSequence;->toString()Ljava/lang/String;

    .line 559
    .line 560
    .line 561
    move-result-object v0

    .line 562
    invoke-virtual {v10}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 563
    .line 564
    .line 565
    move-result-object v2

    .line 566
    invoke-static {v0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 567
    .line 568
    .line 569
    move-result-object v0

    .line 570
    invoke-virtual {v0, v2}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 571
    .line 572
    .line 573
    move-result-object v0

    .line 574
    invoke-static {}, La$$ExternalSyntheticApiModelOutline1;->m$1()Landroid/icu/text/BreakIterator;

    .line 575
    .line 576
    .line 577
    move-result-object v2

    .line 578
    invoke-static {v2, v0}, La$$ExternalSyntheticApiModelOutline1;->m(Landroid/icu/text/BreakIterator;Ljava/lang/String;)V

    .line 579
    .line 580
    .line 581
    invoke-interface {v4}, Ljava/lang/CharSequence;->length()I

    .line 582
    .line 583
    .line 584
    move-result v0

    .line 585
    invoke-static {v2, v0}, La$$ExternalSyntheticApiModelOutline1;->m(Landroid/icu/text/BreakIterator;I)Z

    .line 586
    .line 587
    .line 588
    move-result v0

    .line 589
    if-nez v0, :cond_e

    .line 590
    .line 591
    move/from16 v0, v17

    .line 592
    .line 593
    goto :goto_7

    .line 594
    :cond_e
    const/4 v0, 0x0

    .line 595
    :goto_7
    iput-boolean v0, v3, Lkao;->s:Z

    .line 596
    .line 597
    const/4 v2, 0x0

    .line 598
    iput-boolean v2, v3, Lkao;->t:Z

    .line 599
    .line 600
    goto :goto_8

    .line 601
    :cond_f
    const/4 v2, 0x0

    .line 602
    :goto_8
    iget-boolean v0, v3, Lkao;->s:Z

    .line 603
    .line 604
    if-eqz v0, :cond_10

    .line 605
    .line 606
    const-string v0, " "

    .line 607
    .line 608
    invoke-virtual {v3, v0, v2}, Lkao;->f(Ljava/lang/String;Z)V

    .line 609
    .line 610
    .line 611
    :cond_10
    invoke-virtual {v3}, Lkao;->h()V

    .line 612
    .line 613
    .line 614
    if-eqz v12, :cond_11

    .line 615
    .line 616
    iget-object v0, v3, Lkao;->A:Lqhw;

    .line 617
    .line 618
    sget-object v2, Lrlj;->c:Lrlj;

    .line 619
    .line 620
    invoke-virtual {v12}, Lmqo;->size()I

    .line 621
    .line 622
    .line 623
    move-result v4

    .line 624
    invoke-static {v4}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 625
    .line 626
    .line 627
    move-result-object v4

    .line 628
    const/4 v6, 0x7

    .line 629
    new-array v5, v6, [Ljava/lang/Object;

    .line 630
    .line 631
    const/4 v6, 0x2

    .line 632
    aput-object v4, v5, v6

    .line 633
    .line 634
    iget-object v4, v3, Lkao;->q:Ljava/util/ArrayList;

    .line 635
    .line 636
    invoke-virtual {v3}, Lkao;->d()Lpgo;

    .line 637
    .line 638
    .line 639
    move-result-object v6

    .line 640
    aput-object v6, v5, v13

    .line 641
    .line 642
    iget-object v6, v3, Lkao;->e:Ljava/util/ArrayList;

    .line 643
    .line 644
    const/16 v16, 0x0

    .line 645
    .line 646
    aput-object v11, v5, v16

    .line 647
    .line 648
    aput-object v12, v5, v17

    .line 649
    .line 650
    const/4 v7, 0x3

    .line 651
    aput-object v4, v5, v7

    .line 652
    .line 653
    sget-object v4, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 654
    .line 655
    const/4 v7, 0x4

    .line 656
    aput-object v4, v5, v7

    .line 657
    .line 658
    const/4 v4, 0x6

    .line 659
    aput-object v6, v5, v4

    .line 660
    .line 661
    invoke-interface {v0, v2, v5}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 662
    .line 663
    .line 664
    :cond_11
    iput-object v15, v3, Lkao;->r:Lmqn;

    .line 665
    .line 666
    iget-object v0, v3, Lkao;->p:Lqzm;

    .line 667
    .line 668
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 669
    .line 670
    .line 671
    move-result-object v2

    .line 672
    invoke-virtual {v2}, Lj$/time/Instant;->toEpochMilli()J

    .line 673
    .line 674
    .line 675
    move-result-wide v2

    .line 676
    const v4, 0x7f140a16

    .line 677
    .line 678
    .line 679
    invoke-virtual {v0, v4, v2, v3}, Lcgm;->s(IJ)V

    .line 680
    .line 681
    .line 682
    :cond_12
    :goto_9
    iget-object v0, v1, Lkbd;->a:Lkbe;

    .line 683
    .line 684
    iget-object v1, v1, Lkbd;->b:Landroid/content/Context;

    .line 685
    .line 686
    invoke-virtual {v1}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 687
    .line 688
    .line 689
    move-result-object v1

    .line 690
    const v2, 0x7f0c00ec

    .line 691
    .line 692
    .line 693
    invoke-virtual {v1, v2}, Landroid/content/res/Resources;->getInteger(I)I

    .line 694
    .line 695
    .line 696
    move-result v1

    .line 697
    int-to-long v1, v1

    .line 698
    invoke-virtual {v0, v1, v2}, Lkbe;->y(J)V

    .line 699
    .line 700
    .line 701
    :cond_13
    return-void
.end method

.method public final p(Lojl;)V
    .locals 0

    .line 1
    iget-object p0, p0, Lkbd;->c:Ljava/util/List;

    .line 2
    .line 3
    invoke-interface {p0, p1}, Ljava/util/List;->remove(Ljava/lang/Object;)Z

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final q()Z
    .locals 0

    .line 1
    const/4 p0, 0x1

    .line 2
    return p0
.end method

.method public final synthetic r()Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return p0
.end method
