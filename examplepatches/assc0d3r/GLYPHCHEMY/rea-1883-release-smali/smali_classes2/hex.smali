.class public final synthetic Lhex;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/lang/Runnable;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;


# direct methods
.method public constructor <init>(Lcom/google/android/apps/inputmethod/libs/gestureui/GestureOverlayView;I)V
    .locals 0

    .line 1
    iput p2, p0, Lhex;->$cid:I

    .line 2
    .line 3
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lhex;->a:Ljava/lang/Object;

    .line 7
    .line 8
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 9
    .line 10
    .line 11
    return-void
.end method

.method public constructor <init>(Lcom/google/android/apps/inputmethod/libs/handwriting/keyboard/HandwritingMotionEventHandler;I)V
    .locals 0

    .line 13
    iput p2, p0, Lhex;->$cid:I

    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object p1, p0, Lhex;->a:Ljava/lang/Object;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/Object;I)V
    .locals 0

    .line 12
    iput p2, p0, Lhex;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lhex;->a:Ljava/lang/Object;

    return-void
.end method


# virtual methods
.method public final run()V
    .locals 19

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    iget v1, v0, Lhex;->$cid:I

    .line 4
    .line 5
    const/4 v2, 0x3

    .line 6
    const/4 v3, 0x0

    .line 7
    const/4 v4, 0x1

    .line 8
    packed-switch v1, :pswitch_data_0

    .line 9
    .line 10
    .line 11
    iget-object v0, v0, Lhex;->a:Ljava/lang/Object;

    .line 12
    .line 13
    invoke-interface {v0}, Lqib;->b()V

    .line 14
    .line 15
    .line 16
    return-void

    .line 17
    :pswitch_0
    iget-object v0, v0, Lhex;->a:Ljava/lang/Object;

    .line 18
    .line 19
    check-cast v0, Lhmw;

    .line 20
    .line 21
    invoke-virtual {v0}, Lhmw;->e()V

    .line 22
    .line 23
    .line 24
    return-void

    .line 25
    :pswitch_1
    iget-object v0, v0, Lhex;->a:Ljava/lang/Object;

    .line 26
    .line 27
    move-object v1, v0

    .line 28
    check-cast v1, Lcom/google/android/apps/inputmethod/libs/hmmvoice/HmmVoiceInputProcessor;

    .line 29
    .line 30
    iget-object v1, v1, Lcom/google/android/apps/inputmethod/libs/hmmvoice/HmmVoiceInputProcessor;->h:Lpcj;

    .line 31
    .line 32
    if-eqz v1, :cond_20

    .line 33
    .line 34
    const/16 v2, 0x13

    .line 35
    .line 36
    invoke-static {v2, v0}, Lpck;->h(ILjava/lang/Object;)Lpck;

    .line 37
    .line 38
    .line 39
    move-result-object v0

    .line 40
    invoke-virtual {v1, v0}, Lpcj;->a(Lpck;)Z

    .line 41
    .line 42
    .line 43
    return-void

    .line 44
    :pswitch_2
    iget-object v0, v0, Lhex;->a:Ljava/lang/Object;

    .line 45
    .line 46
    move-object v1, v0

    .line 47
    check-cast v1, Lcom/google/android/apps/inputmethod/libs/hmmvoice/HmmVoiceInputProcessor;

    .line 48
    .line 49
    iget-object v2, v1, Lcom/google/android/apps/inputmethod/libs/hmmvoice/HmmVoiceInputProcessor;->h:Lpcj;

    .line 50
    .line 51
    if-eqz v2, :cond_20

    .line 52
    .line 53
    iget-object v5, v1, Lcom/google/android/apps/inputmethod/libs/hmmvoice/HmmVoiceInputProcessor;->e:Ljava/lang/String;

    .line 54
    .line 55
    if-eqz v5, :cond_20

    .line 56
    .line 57
    invoke-virtual {v5}, Ljava/lang/String;->isEmpty()Z

    .line 58
    .line 59
    .line 60
    move-result v5

    .line 61
    if-nez v5, :cond_2

    .line 62
    .line 63
    iget-boolean v5, v1, Lcom/google/android/apps/inputmethod/libs/hmmvoice/HmmVoiceInputProcessor;->g:Z

    .line 64
    .line 65
    if-nez v5, :cond_0

    .line 66
    .line 67
    const/16 v5, 0x1d

    .line 68
    .line 69
    invoke-static {v5, v0}, Lpck;->h(ILjava/lang/Object;)Lpck;

    .line 70
    .line 71
    .line 72
    move-result-object v5

    .line 73
    invoke-virtual {v2, v5}, Lpcj;->a(Lpck;)Z

    .line 74
    .line 75
    .line 76
    iget-object v2, v1, Lcom/google/android/apps/inputmethod/libs/hmmvoice/HmmVoiceInputProcessor;->h:Lpcj;

    .line 77
    .line 78
    const-string v5, ""

    .line 79
    .line 80
    invoke-static {v5, v0}, Lpck;->j(Ljava/lang/CharSequence;Ljava/lang/Object;)Lpck;

    .line 81
    .line 82
    .line 83
    move-result-object v5

    .line 84
    invoke-virtual {v2, v5}, Lpcj;->a(Lpck;)Z

    .line 85
    .line 86
    .line 87
    :cond_0
    iget-object v2, v1, Lcom/google/android/apps/inputmethod/libs/hmmvoice/HmmVoiceInputProcessor;->h:Lpcj;

    .line 88
    .line 89
    iget-object v5, v1, Lcom/google/android/apps/inputmethod/libs/hmmvoice/HmmVoiceInputProcessor;->e:Ljava/lang/String;

    .line 90
    .line 91
    invoke-static {v5, v4, v0}, Lpck;->i(Ljava/lang/CharSequence;ILjava/lang/Object;)Lpck;

    .line 92
    .line 93
    .line 94
    move-result-object v4

    .line 95
    invoke-virtual {v2, v4}, Lpcj;->a(Lpck;)Z

    .line 96
    .line 97
    .line 98
    iget-boolean v2, v1, Lcom/google/android/apps/inputmethod/libs/hmmvoice/HmmVoiceInputProcessor;->g:Z

    .line 99
    .line 100
    if-nez v2, :cond_1

    .line 101
    .line 102
    iget-object v2, v1, Lcom/google/android/apps/inputmethod/libs/hmmvoice/HmmVoiceInputProcessor;->h:Lpcj;

    .line 103
    .line 104
    const/16 v4, 0x1e

    .line 105
    .line 106
    invoke-static {v4, v0}, Lpck;->h(ILjava/lang/Object;)Lpck;

    .line 107
    .line 108
    .line 109
    move-result-object v0

    .line 110
    invoke-virtual {v2, v0}, Lpcj;->a(Lpck;)Z

    .line 111
    .line 112
    .line 113
    :cond_1
    iget-object v0, v1, Lcom/google/android/apps/inputmethod/libs/hmmvoice/HmmVoiceInputProcessor;->e:Ljava/lang/String;

    .line 114
    .line 115
    invoke-virtual {v1, v0}, Lcom/google/android/apps/inputmethod/libs/hmmvoice/HmmVoiceInputProcessor;->p(Ljava/lang/String;)V

    .line 116
    .line 117
    .line 118
    :cond_2
    iput-object v3, v1, Lcom/google/android/apps/inputmethod/libs/hmmvoice/HmmVoiceInputProcessor;->e:Ljava/lang/String;

    .line 119
    .line 120
    return-void

    .line 121
    :pswitch_3
    iget-object v0, v0, Lhex;->a:Ljava/lang/Object;

    .line 122
    .line 123
    check-cast v0, Lcom/google/android/apps/inputmethod/libs/hmmhandwriting/HmmHandwritingIme;

    .line 124
    .line 125
    iget-object v1, v0, Lcom/google/android/apps/inputmethod/libs/hmmhandwriting/HmmHandwritingIme;->A:Lnjs;

    .line 126
    .line 127
    invoke-virtual {v1}, Lnjs;->close()V

    .line 128
    .line 129
    .line 130
    iget-object v0, v0, Lcom/google/android/apps/inputmethod/libs/hmmhandwriting/HmmHandwritingIme;->B:Lnjs;

    .line 131
    .line 132
    invoke-virtual {v0}, Lnjs;->close()V

    .line 133
    .line 134
    .line 135
    return-void

    .line 136
    :pswitch_4
    iget-object v0, v0, Lhex;->a:Ljava/lang/Object;

    .line 137
    .line 138
    check-cast v0, Lcom/google/android/apps/inputmethod/libs/hmmhandwriting/HmmHandwritingIme;

    .line 139
    .line 140
    iget-object v1, v0, Lcom/google/android/apps/inputmethod/libs/hmmhandwriting/HmmHandwritingIme;->z:Ljava/lang/String;

    .line 141
    .line 142
    if-eqz v1, :cond_20

    .line 143
    .line 144
    iget-object v0, v0, Lcom/google/android/apps/inputmethod/libs/hmmhandwriting/HmmHandwritingIme;->B:Lnjs;

    .line 145
    .line 146
    new-instance v2, Lhiz;

    .line 147
    .line 148
    const/4 v3, 0x2

    .line 149
    invoke-direct {v2, v1, v3}, Lhiz;-><init>(Ljava/lang/Object;I)V

    .line 150
    .line 151
    .line 152
    invoke-virtual {v0, v2}, Lnjs;->b(Ljava/util/function/Consumer;)V

    .line 153
    .line 154
    .line 155
    return-void

    .line 156
    :pswitch_5
    iget-object v0, v0, Lhex;->a:Ljava/lang/Object;

    .line 157
    .line 158
    check-cast v0, Lcom/google/android/apps/inputmethod/libs/hmmhandwriting/HmmHandwritingIme;

    .line 159
    .line 160
    iget-object v1, v0, Lcom/google/android/apps/inputmethod/libs/hmmhandwriting/HmmHandwritingIme;->A:Lnjs;

    .line 161
    .line 162
    invoke-virtual {v1, v3}, Lnjs;->c(Ljava/lang/AutoCloseable;)V

    .line 163
    .line 164
    .line 165
    iget-object v0, v0, Lcom/google/android/apps/inputmethod/libs/hmmhandwriting/HmmHandwritingIme;->B:Lnjs;

    .line 166
    .line 167
    invoke-virtual {v0, v3}, Lnjs;->c(Ljava/lang/AutoCloseable;)V

    .line 168
    .line 169
    .line 170
    return-void

    .line 171
    :pswitch_6
    iget-object v0, v0, Lhex;->a:Ljava/lang/Object;

    .line 172
    .line 173
    move-object v1, v0

    .line 174
    check-cast v1, Lcom/google/android/apps/inputmethod/libs/hmmhandwriting/HmmHandwritingIme;

    .line 175
    .line 176
    iget-object v4, v1, Lcom/google/android/apps/inputmethod/libs/hmmhandwriting/HmmHandwritingIme;->H:Lcom/google/android/libraries/inputmethod/metadata/ImeDef;

    .line 177
    .line 178
    if-nez v4, :cond_3

    .line 179
    .line 180
    sget-object v4, Lskw;->d:Lskw;

    .line 181
    .line 182
    goto :goto_0

    .line 183
    :cond_3
    iget-object v4, v4, Lcom/google/android/libraries/inputmethod/metadata/ImeDef;->f:Lskw;

    .line 184
    .line 185
    :goto_0
    sget-object v5, Lcom/google/android/apps/inputmethod/libs/hmmhandwriting/HmmHandwritingIme;->v:Lskw;

    .line 186
    .line 187
    invoke-static {v4, v5}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 188
    .line 189
    .line 190
    move-result v6

    .line 191
    if-eqz v6, :cond_4

    .line 192
    .line 193
    iget-object v6, v1, Lcom/google/android/apps/inputmethod/libs/hmmhandwriting/HmmHandwritingIme;->E:Landroid/content/Context;

    .line 194
    .line 195
    invoke-static {v6}, Liyi;->n(Landroid/content/Context;)Liyi;

    .line 196
    .line 197
    .line 198
    move-result-object v6

    .line 199
    const-string v7, "zh-t-i0-handwriting"

    .line 200
    .line 201
    invoke-virtual {v6, v7}, Lhkn;->L(Ljava/lang/String;)Lcom/google/android/apps/inputmethod/libs/hmm/HmmEngineInterfaceImpl;

    .line 202
    .line 203
    .line 204
    move-result-object v6

    .line 205
    goto :goto_1

    .line 206
    :cond_4
    sget-object v6, Lcom/google/android/apps/inputmethod/libs/hmmhandwriting/HmmHandwritingIme;->w:Lskw;

    .line 207
    .line 208
    invoke-static {v4, v6}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 209
    .line 210
    .line 211
    move-result v6

    .line 212
    if-eqz v6, :cond_5

    .line 213
    .line 214
    iget-object v6, v1, Lcom/google/android/apps/inputmethod/libs/hmmhandwriting/HmmHandwritingIme;->E:Landroid/content/Context;

    .line 215
    .line 216
    invoke-static {v6}, Lkvd;->n(Landroid/content/Context;)Lkvd;

    .line 217
    .line 218
    .line 219
    move-result-object v6

    .line 220
    const-string v7, "zh-hant-t-i0-und-x-i0-handwriting"

    .line 221
    .line 222
    invoke-virtual {v6, v7}, Lhkn;->L(Ljava/lang/String;)Lcom/google/android/apps/inputmethod/libs/hmm/HmmEngineInterfaceImpl;

    .line 223
    .line 224
    .line 225
    move-result-object v6

    .line 226
    goto :goto_1

    .line 227
    :cond_5
    sget-object v6, Lcom/google/android/apps/inputmethod/libs/hmmhandwriting/HmmHandwritingIme;->x:Lskw;

    .line 228
    .line 229
    invoke-static {v4, v6}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 230
    .line 231
    .line 232
    move-result v6

    .line 233
    if-eqz v6, :cond_6

    .line 234
    .line 235
    iget-object v6, v1, Lcom/google/android/apps/inputmethod/libs/hmmhandwriting/HmmHandwritingIme;->E:Landroid/content/Context;

    .line 236
    .line 237
    invoke-static {v6, v3}, Lfps;->a(Landroid/content/Context;Ljava/lang/String;)Lfps;

    .line 238
    .line 239
    .line 240
    move-result-object v6

    .line 241
    invoke-virtual {v6}, Lfps;->o()Lcom/google/android/apps/inputmethod/libs/hmm/HmmEngineInterfaceImpl;

    .line 242
    .line 243
    .line 244
    move-result-object v6

    .line 245
    goto :goto_1

    .line 246
    :cond_6
    sget-object v6, Lcom/google/android/apps/inputmethod/libs/hmmhandwriting/HmmHandwritingIme;->u:Lxhg;

    .line 247
    .line 248
    sget-object v7, Lood;->a:Lood;

    .line 249
    .line 250
    invoke-virtual {v6, v7}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 251
    .line 252
    .line 253
    move-result-object v6

    .line 254
    const-string v7, "com/google/android/apps/inputmethod/libs/hmmhandwriting/HmmHandwritingIme"

    .line 255
    .line 256
    const-string v8, "createEngine"

    .line 257
    .line 258
    const/16 v9, 0x95

    .line 259
    .line 260
    const-string v10, "HmmHandwritingIme.java"

    .line 261
    .line 262
    invoke-interface {v6, v7, v8, v9, v10}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 263
    .line 264
    .line 265
    move-result-object v6

    .line 266
    check-cast v6, Lxhd;

    .line 267
    .line 268
    const-string v7, "Language %s not supported"

    .line 269
    .line 270
    invoke-interface {v6, v7, v4}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 271
    .line 272
    .line 273
    move-object v6, v3

    .line 274
    :goto_1
    if-nez v6, :cond_7

    .line 275
    .line 276
    invoke-virtual {v1}, Lcom/google/android/apps/inputmethod/libs/hmmhandwriting/HmmHandwritingIme;->V()Lhkn;

    .line 277
    .line 278
    .line 279
    move-result-object v0

    .line 280
    invoke-virtual {v0}, Lhkn;->N()Lhmg;

    .line 281
    .line 282
    .line 283
    move-result-object v0

    .line 284
    if-eqz v0, :cond_20

    .line 285
    .line 286
    invoke-virtual {v0}, Lhmg;->c()V

    .line 287
    .line 288
    .line 289
    return-void

    .line 290
    :cond_7
    iget-object v7, v1, Lcom/google/android/apps/inputmethod/libs/hmmhandwriting/HmmHandwritingIme;->A:Lnjs;

    .line 291
    .line 292
    new-instance v8, Lhkz;

    .line 293
    .line 294
    check-cast v0, Lcom/google/android/libraries/inputmethod/ime/AbstractIme;

    .line 295
    .line 296
    invoke-virtual {v0}, Lcom/google/android/libraries/inputmethod/ime/AbstractIme;->Z()Lqhw;

    .line 297
    .line 298
    .line 299
    move-result-object v0

    .line 300
    invoke-direct {v8, v6, v0}, Lhkz;-><init>(Lcom/google/android/apps/inputmethod/libs/hmm/HmmEngineInterfaceImpl;Lqhw;)V

    .line 301
    .line 302
    .line 303
    invoke-virtual {v7, v8}, Lnjs;->c(Ljava/lang/AutoCloseable;)V

    .line 304
    .line 305
    .line 306
    invoke-static {v4, v5}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 307
    .line 308
    .line 309
    move-result v0

    .line 310
    if-eqz v0, :cond_8

    .line 311
    .line 312
    iget-object v0, v1, Lcom/google/android/apps/inputmethod/libs/hmmhandwriting/HmmHandwritingIme;->B:Lnjs;

    .line 313
    .line 314
    iget-object v1, v1, Lcom/google/android/apps/inputmethod/libs/hmmhandwriting/HmmHandwritingIme;->E:Landroid/content/Context;

    .line 315
    .line 316
    invoke-static {v1}, Liyi;->n(Landroid/content/Context;)Liyi;

    .line 317
    .line 318
    .line 319
    move-result-object v1

    .line 320
    invoke-virtual {v1}, Liyi;->S()Lcom/google/android/apps/inputmethod/libs/hmm/MutableDictionaryAccessorImpl;

    .line 321
    .line 322
    .line 323
    move-result-object v1

    .line 324
    invoke-virtual {v0, v1}, Lnjs;->c(Ljava/lang/AutoCloseable;)V

    .line 325
    .line 326
    .line 327
    return-void

    .line 328
    :cond_8
    sget-object v0, Lcom/google/android/apps/inputmethod/libs/hmmhandwriting/HmmHandwritingIme;->w:Lskw;

    .line 329
    .line 330
    invoke-static {v4, v0}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 331
    .line 332
    .line 333
    move-result v0

    .line 334
    if-eqz v0, :cond_9

    .line 335
    .line 336
    iget-object v0, v1, Lcom/google/android/apps/inputmethod/libs/hmmhandwriting/HmmHandwritingIme;->B:Lnjs;

    .line 337
    .line 338
    iget-object v1, v1, Lcom/google/android/apps/inputmethod/libs/hmmhandwriting/HmmHandwritingIme;->E:Landroid/content/Context;

    .line 339
    .line 340
    invoke-static {v1}, Lkvd;->n(Landroid/content/Context;)Lkvd;

    .line 341
    .line 342
    .line 343
    move-result-object v1

    .line 344
    invoke-virtual {v1, v2}, Lhkn;->O(I)Lcom/google/android/apps/inputmethod/libs/hmm/MutableDictionaryAccessorImpl;

    .line 345
    .line 346
    .line 347
    move-result-object v1

    .line 348
    invoke-virtual {v0, v1}, Lnjs;->c(Ljava/lang/AutoCloseable;)V

    .line 349
    .line 350
    .line 351
    return-void

    .line 352
    :cond_9
    sget-object v0, Lcom/google/android/apps/inputmethod/libs/hmmhandwriting/HmmHandwritingIme;->x:Lskw;

    .line 353
    .line 354
    invoke-static {v4, v0}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 355
    .line 356
    .line 357
    move-result v0

    .line 358
    if-eqz v0, :cond_20

    .line 359
    .line 360
    iget-object v0, v1, Lcom/google/android/apps/inputmethod/libs/hmmhandwriting/HmmHandwritingIme;->B:Lnjs;

    .line 361
    .line 362
    iget-object v1, v1, Lcom/google/android/apps/inputmethod/libs/hmmhandwriting/HmmHandwritingIme;->E:Landroid/content/Context;

    .line 363
    .line 364
    invoke-static {v1, v3}, Lfps;->a(Landroid/content/Context;Ljava/lang/String;)Lfps;

    .line 365
    .line 366
    .line 367
    move-result-object v1

    .line 368
    invoke-virtual {v1, v2}, Lhkn;->O(I)Lcom/google/android/apps/inputmethod/libs/hmm/MutableDictionaryAccessorImpl;

    .line 369
    .line 370
    .line 371
    move-result-object v1

    .line 372
    invoke-virtual {v0, v1}, Lnjs;->c(Ljava/lang/AutoCloseable;)V

    .line 373
    .line 374
    .line 375
    return-void

    .line 376
    :pswitch_7
    iget-object v0, v0, Lhex;->a:Ljava/lang/Object;

    .line 377
    .line 378
    sget-object v1, Lxed;->a:Lwyx;

    .line 379
    .line 380
    check-cast v0, Lcom/google/android/apps/inputmethod/libs/handwriting/ime/HandwritingIme;

    .line 381
    .line 382
    invoke-virtual {v0, v1}, Lcom/google/android/apps/inputmethod/libs/handwriting/ime/HandwritingIme;->M(Ljava/util/List;)V

    .line 383
    .line 384
    .line 385
    return-void

    .line 386
    :pswitch_8
    sget-object v1, Lhkn;->e:Lxhg;

    .line 387
    .line 388
    iget-object v0, v0, Lhex;->a:Ljava/lang/Object;

    .line 389
    .line 390
    check-cast v0, Lhkj;

    .line 391
    .line 392
    iget-object v0, v0, Lhkj;->a:Lhkl;

    .line 393
    .line 394
    invoke-interface {v0}, Lhkl;->a()V

    .line 395
    .line 396
    .line 397
    return-void

    .line 398
    :pswitch_9
    iget-object v0, v0, Lhex;->a:Ljava/lang/Object;

    .line 399
    .line 400
    check-cast v0, Loyz;

    .line 401
    .line 402
    invoke-static {v0}, Loyi;->a(Loyz;)V

    .line 403
    .line 404
    .line 405
    return-void

    .line 406
    :pswitch_a
    iget-object v0, v0, Lhex;->a:Ljava/lang/Object;

    .line 407
    .line 408
    check-cast v0, Lhhw;

    .line 409
    .line 410
    invoke-virtual {v0}, Lhhw;->m()V

    .line 411
    .line 412
    .line 413
    return-void

    .line 414
    :pswitch_b
    iget-object v0, v0, Lhex;->a:Ljava/lang/Object;

    .line 415
    .line 416
    check-cast v0, Lcom/google/android/apps/inputmethod/libs/handwriting/keyboard/HandwritingMotionEventHandler;

    .line 417
    .line 418
    iget-object v1, v0, Lcom/google/android/apps/inputmethod/libs/handwriting/keyboard/HandwritingMotionEventHandler;->i:Lhhu;

    .line 419
    .line 420
    invoke-virtual {v1}, Lhhu;->d()Z

    .line 421
    .line 422
    .line 423
    move-result v1

    .line 424
    if-eqz v1, :cond_20

    .line 425
    .line 426
    iget-object v1, v0, Lcom/google/android/apps/inputmethod/libs/handwriting/keyboard/HandwritingMotionEventHandler;->p:Lqml;

    .line 427
    .line 428
    sget-object v2, Lcom/google/android/apps/inputmethod/libs/handwriting/keyboard/HandwritingMotionEventHandler;->a:Lqey;

    .line 429
    .line 430
    invoke-virtual {v0, v2}, Lcom/google/android/apps/inputmethod/libs/handwriting/keyboard/HandwritingMotionEventHandler;->i(Lqey;)Lojj;

    .line 431
    .line 432
    .line 433
    move-result-object v2

    .line 434
    invoke-interface {v1, v2}, Lqml;->o(Lojj;)V

    .line 435
    .line 436
    .line 437
    invoke-virtual {v0}, Lcom/google/android/apps/inputmethod/libs/handwriting/keyboard/HandwritingMotionEventHandler;->m()V

    .line 438
    .line 439
    .line 440
    return-void

    .line 441
    :pswitch_c
    iget-object v0, v0, Lhex;->a:Ljava/lang/Object;

    .line 442
    .line 443
    invoke-static {}, Ljava/lang/System;->currentTimeMillis()J

    .line 444
    .line 445
    .line 446
    move-result-wide v6

    .line 447
    check-cast v0, Lhhi;

    .line 448
    .line 449
    iget-wide v8, v0, Lhhi;->d:J

    .line 450
    .line 451
    sub-long v8, v6, v8

    .line 452
    .line 453
    iget-wide v10, v0, Lhhi;->e:J

    .line 454
    .line 455
    const-wide/16 v12, 0x1e

    .line 456
    .line 457
    add-long/2addr v8, v12

    .line 458
    add-long/2addr v10, v8

    .line 459
    iput-wide v10, v0, Lhhi;->e:J

    .line 460
    .line 461
    iput-wide v6, v0, Lhhi;->d:J

    .line 462
    .line 463
    iget-object v1, v0, Lhhi;->b:Ljava/util/ArrayList;

    .line 464
    .line 465
    iget-wide v6, v0, Lhhi;->g:J

    .line 466
    .line 467
    invoke-virtual {v1}, Ljava/util/ArrayList;->isEmpty()Z

    .line 468
    .line 469
    .line 470
    move-result v3

    .line 471
    iget-object v10, v0, Lhhi;->h:Lmqo;

    .line 472
    .line 473
    if-eqz v3, :cond_a

    .line 474
    .line 475
    invoke-virtual {v10}, Lmqo;->size()I

    .line 476
    .line 477
    .line 478
    move-result v3

    .line 479
    invoke-static {v3}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 480
    .line 481
    .line 482
    move-result-object v3

    .line 483
    invoke-virtual {v1, v3}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 484
    .line 485
    .line 486
    goto :goto_2

    .line 487
    :cond_a
    invoke-virtual {v1}, Ljava/util/ArrayList;->size()I

    .line 488
    .line 489
    .line 490
    move-result v3

    .line 491
    add-int/lit8 v3, v3, -0x1

    .line 492
    .line 493
    invoke-virtual {v1, v3}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 494
    .line 495
    .line 496
    move-result-object v3

    .line 497
    check-cast v3, Ljava/lang/Integer;

    .line 498
    .line 499
    invoke-virtual {v3}, Ljava/lang/Integer;->intValue()I

    .line 500
    .line 501
    .line 502
    move-result v3

    .line 503
    invoke-virtual {v10}, Lmqo;->size()I

    .line 504
    .line 505
    .line 506
    move-result v11

    .line 507
    if-ge v3, v11, :cond_b

    .line 508
    .line 509
    invoke-virtual {v1}, Ljava/util/ArrayList;->size()I

    .line 510
    .line 511
    .line 512
    move-result v3

    .line 513
    add-int/lit8 v3, v3, -0x1

    .line 514
    .line 515
    invoke-virtual {v10}, Lmqo;->size()I

    .line 516
    .line 517
    .line 518
    move-result v11

    .line 519
    invoke-static {v11}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 520
    .line 521
    .line 522
    move-result-object v11

    .line 523
    invoke-virtual {v1, v3, v11}, Ljava/util/ArrayList;->set(ILjava/lang/Object;)Ljava/lang/Object;

    .line 524
    .line 525
    .line 526
    goto :goto_2

    .line 527
    :cond_b
    invoke-virtual {v1}, Ljava/util/ArrayList;->size()I

    .line 528
    .line 529
    .line 530
    move-result v3

    .line 531
    add-int/lit8 v3, v3, -0x1

    .line 532
    .line 533
    invoke-virtual {v1, v3}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 534
    .line 535
    .line 536
    move-result-object v3

    .line 537
    check-cast v3, Ljava/lang/Integer;

    .line 538
    .line 539
    invoke-virtual {v3}, Ljava/lang/Integer;->intValue()I

    .line 540
    .line 541
    .line 542
    move-result v3

    .line 543
    invoke-virtual {v10}, Lmqo;->size()I

    .line 544
    .line 545
    .line 546
    move-result v11

    .line 547
    if-le v3, v11, :cond_c

    .line 548
    .line 549
    invoke-virtual {v1}, Ljava/util/ArrayList;->clear()V

    .line 550
    .line 551
    .line 552
    invoke-virtual {v10}, Lmqo;->size()I

    .line 553
    .line 554
    .line 555
    move-result v3

    .line 556
    invoke-static {v3}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 557
    .line 558
    .line 559
    move-result-object v3

    .line 560
    invoke-virtual {v1, v3}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 561
    .line 562
    .line 563
    :cond_c
    :goto_2
    invoke-virtual {v1}, Ljava/util/ArrayList;->size()I

    .line 564
    .line 565
    .line 566
    move-result v3

    .line 567
    iget-wide v14, v0, Lhhi;->c:J

    .line 568
    .line 569
    iget-object v11, v0, Lhhi;->k:Lmrd;

    .line 570
    .line 571
    invoke-interface {v11}, Lmrd;->s()Z

    .line 572
    .line 573
    .line 574
    move-result v11

    .line 575
    if-eq v4, v11, :cond_d

    .line 576
    .line 577
    move v2, v4

    .line 578
    :cond_d
    int-to-long v12, v2

    .line 579
    mul-long/2addr v14, v12

    .line 580
    invoke-static {}, Ljava/lang/System;->currentTimeMillis()J

    .line 581
    .line 582
    .line 583
    move-result-wide v11

    .line 584
    sub-long/2addr v11, v6

    .line 585
    cmp-long v2, v11, v14

    .line 586
    .line 587
    if-lez v2, :cond_e

    .line 588
    .line 589
    add-int/lit8 v2, v3, -0x1

    .line 590
    .line 591
    goto :goto_3

    .line 592
    :cond_e
    add-int/lit8 v2, v3, -0x2

    .line 593
    .line 594
    :goto_3
    const/4 v6, 0x0

    .line 595
    const/4 v7, 0x0

    .line 596
    :goto_4
    iget-object v11, v0, Lhhi;->i:Lcom/google/android/apps/inputmethod/libs/handwriting/keyboard/HandwritingOverlayView;

    .line 597
    .line 598
    if-ge v6, v3, :cond_10

    .line 599
    .line 600
    invoke-virtual {v1, v6}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 601
    .line 602
    .line 603
    move-result-object v12

    .line 604
    check-cast v12, Ljava/lang/Integer;

    .line 605
    .line 606
    invoke-virtual {v12}, Ljava/lang/Integer;->intValue()I

    .line 607
    .line 608
    .line 609
    move-result v12

    .line 610
    iget-object v13, v0, Lhhi;->a:Ljava/util/ArrayList;

    .line 611
    .line 612
    invoke-virtual {v13}, Ljava/util/ArrayList;->size()I

    .line 613
    .line 614
    .line 615
    move-result v14

    .line 616
    if-gt v12, v14, :cond_10

    .line 617
    .line 618
    invoke-virtual {v1, v6}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 619
    .line 620
    .line 621
    move-result-object v12

    .line 622
    check-cast v12, Ljava/lang/Integer;

    .line 623
    .line 624
    invoke-virtual {v12}, Ljava/lang/Integer;->intValue()I

    .line 625
    .line 626
    .line 627
    move-result v12

    .line 628
    add-int/lit8 v14, v12, -0x1

    .line 629
    .line 630
    invoke-virtual {v13, v14}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 631
    .line 632
    .line 633
    move-result-object v14

    .line 634
    check-cast v14, Ljava/lang/Integer;

    .line 635
    .line 636
    invoke-virtual {v14}, Ljava/lang/Integer;->intValue()I

    .line 637
    .line 638
    .line 639
    move-result v14

    .line 640
    if-eqz v14, :cond_f

    .line 641
    .line 642
    if-gt v6, v2, :cond_f

    .line 643
    .line 644
    iget v11, v11, Lcom/google/android/apps/inputmethod/libs/handwriting/keyboard/HandwritingOverlayView;->e:I

    .line 645
    .line 646
    int-to-float v11, v11

    .line 647
    const/high16 v15, 0x41f00000    # 30.0f

    .line 648
    .line 649
    invoke-static {v11, v15}, Ljava/lang/Math;->max(FF)F

    .line 650
    .line 651
    .line 652
    move-result v11

    .line 653
    const v16, 0x45ef1000    # 7650.0f

    .line 654
    .line 655
    .line 656
    div-float v16, v16, v11

    .line 657
    .line 658
    sub-int v11, v2, v6

    .line 659
    .line 660
    add-int/2addr v11, v4

    .line 661
    int-to-float v14, v14

    .line 662
    :goto_5
    if-ge v7, v12, :cond_f

    .line 663
    .line 664
    move/from16 v17, v4

    .line 665
    .line 666
    int-to-float v4, v11

    .line 667
    mul-float v4, v4, v16

    .line 668
    .line 669
    move/from16 p0, v15

    .line 670
    .line 671
    long-to-float v15, v8

    .line 672
    div-float v4, v14, v4

    .line 673
    .line 674
    div-float v15, v15, p0

    .line 675
    .line 676
    invoke-virtual {v13, v7}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 677
    .line 678
    .line 679
    move-result-object v18

    .line 680
    check-cast v18, Ljava/lang/Integer;

    .line 681
    .line 682
    invoke-virtual/range {v18 .. v18}, Ljava/lang/Integer;->intValue()I

    .line 683
    .line 684
    .line 685
    move-result v5

    .line 686
    move/from16 v18, v2

    .line 687
    .line 688
    int-to-float v2, v5

    .line 689
    div-float/2addr v2, v4

    .line 690
    mul-float/2addr v2, v15

    .line 691
    float-to-int v2, v2

    .line 692
    sub-int/2addr v5, v2

    .line 693
    const/4 v2, 0x0

    .line 694
    invoke-static {v5, v2}, Ljava/lang/Math;->max(II)I

    .line 695
    .line 696
    .line 697
    move-result v4

    .line 698
    invoke-static {v4}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 699
    .line 700
    .line 701
    move-result-object v2

    .line 702
    invoke-virtual {v13, v7, v2}, Ljava/util/ArrayList;->set(ILjava/lang/Object;)Ljava/lang/Object;

    .line 703
    .line 704
    .line 705
    add-int/lit8 v7, v7, 0x1

    .line 706
    .line 707
    move/from16 v15, p0

    .line 708
    .line 709
    move/from16 v4, v17

    .line 710
    .line 711
    move/from16 v2, v18

    .line 712
    .line 713
    goto :goto_5

    .line 714
    :cond_f
    move/from16 v18, v2

    .line 715
    .line 716
    move/from16 v17, v4

    .line 717
    .line 718
    invoke-virtual {v1, v6}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 719
    .line 720
    .line 721
    move-result-object v2

    .line 722
    check-cast v2, Ljava/lang/Integer;

    .line 723
    .line 724
    invoke-virtual {v2}, Ljava/lang/Integer;->intValue()I

    .line 725
    .line 726
    .line 727
    move-result v7

    .line 728
    add-int/lit8 v6, v6, 0x1

    .line 729
    .line 730
    move/from16 v4, v17

    .line 731
    .line 732
    move/from16 v2, v18

    .line 733
    .line 734
    goto/16 :goto_4

    .line 735
    .line 736
    :cond_10
    move/from16 v17, v4

    .line 737
    .line 738
    const/4 v1, 0x0

    .line 739
    :goto_6
    iget-object v2, v0, Lhhi;->a:Ljava/util/ArrayList;

    .line 740
    .line 741
    invoke-virtual {v2}, Ljava/util/ArrayList;->size()I

    .line 742
    .line 743
    .line 744
    move-result v3

    .line 745
    if-ge v1, v3, :cond_11

    .line 746
    .line 747
    invoke-virtual {v2, v1}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 748
    .line 749
    .line 750
    move-result-object v2

    .line 751
    invoke-static {v2}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 752
    .line 753
    .line 754
    add-int/lit8 v1, v1, 0x1

    .line 755
    .line 756
    goto :goto_6

    .line 757
    :cond_11
    invoke-virtual {v0}, Lhhi;->k()Z

    .line 758
    .line 759
    .line 760
    move-result v1

    .line 761
    iget v3, v0, Lhhi;->f:I

    .line 762
    .line 763
    add-int/lit8 v3, v3, 0x1

    .line 764
    .line 765
    iput v3, v0, Lhhi;->f:I

    .line 766
    .line 767
    invoke-static {}, Ljava/lang/System;->currentTimeMillis()J

    .line 768
    .line 769
    .line 770
    invoke-virtual {v11, v10, v2}, Lcom/google/android/apps/inputmethod/libs/handwriting/keyboard/HandwritingOverlayView;->b(Ljava/util/List;Ljava/util/ArrayList;)V

    .line 771
    .line 772
    .line 773
    invoke-virtual {v10}, Lmqo;->size()I

    .line 774
    .line 775
    .line 776
    invoke-static {}, Ljava/lang/System;->currentTimeMillis()J

    .line 777
    .line 778
    .line 779
    if-eqz v1, :cond_12

    .line 780
    .line 781
    const-wide/16 v1, 0x1e

    .line 782
    .line 783
    invoke-virtual {v0, v1, v2}, Lhhi;->h(J)V

    .line 784
    .line 785
    .line 786
    return-void

    .line 787
    :cond_12
    iget-object v1, v0, Lhhi;->j:Ljava/lang/Runnable;

    .line 788
    .line 789
    if-eqz v1, :cond_13

    .line 790
    .line 791
    invoke-interface {v1}, Ljava/lang/Runnable;->run()V

    .line 792
    .line 793
    .line 794
    :cond_13
    invoke-static {}, Ljava/lang/System;->currentTimeMillis()J

    .line 795
    .line 796
    .line 797
    const/4 v2, 0x0

    .line 798
    iput v2, v0, Lhhi;->f:I

    .line 799
    .line 800
    const-wide/16 v1, 0x0

    .line 801
    .line 802
    iput-wide v1, v0, Lhhi;->e:J

    .line 803
    .line 804
    return-void

    .line 805
    :pswitch_d
    iget-object v0, v0, Lhex;->a:Ljava/lang/Object;

    .line 806
    .line 807
    check-cast v0, Lhhf;

    .line 808
    .line 809
    invoke-virtual {v0}, Lhhf;->a()Lhjb;

    .line 810
    .line 811
    .line 812
    move-result-object v0

    .line 813
    iget-object v1, v0, Lhjb;->d:Ljava/lang/Object;

    .line 814
    .line 815
    monitor-enter v1

    .line 816
    :try_start_0
    iget-object v2, v0, Lhjb;->e:Lfyv;

    .line 817
    .line 818
    invoke-virtual {v2}, Lfyv;->close()V

    .line 819
    .line 820
    .line 821
    sget-object v2, Lfza;->a:Lfyv;

    .line 822
    .line 823
    iput-object v2, v0, Lhjb;->e:Lfyv;

    .line 824
    .line 825
    monitor-exit v1

    .line 826
    return-void

    .line 827
    :goto_7
    monitor-exit v1
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 828
    throw v0

    .line 829
    :catchall_0
    move-exception v0

    .line 830
    goto :goto_7

    .line 831
    :pswitch_e
    iget-object v0, v0, Lhex;->a:Ljava/lang/Object;

    .line 832
    .line 833
    check-cast v0, Lcom/google/android/libraries/inputmethod/ime/AbstractIme;

    .line 834
    .line 835
    invoke-virtual {v0}, Lcom/google/android/libraries/inputmethod/ime/AbstractIme;->a()V

    .line 836
    .line 837
    .line 838
    return-void

    .line 839
    :pswitch_f
    move/from16 v17, v4

    .line 840
    .line 841
    iget-object v1, v0, Lhex;->a:Ljava/lang/Object;

    .line 842
    .line 843
    check-cast v1, Lcom/google/android/apps/inputmethod/libs/gestureui/GestureOverlayView;

    .line 844
    .line 845
    iget-object v2, v1, Lcom/google/android/apps/inputmethod/libs/gestureui/GestureOverlayView;->i:Landroid/graphics/Canvas;

    .line 846
    .line 847
    if-nez v2, :cond_14

    .line 848
    .line 849
    invoke-virtual {v1}, Lcom/google/android/apps/inputmethod/libs/gestureui/GestureOverlayView;->isAttachedToWindow()Z

    .line 850
    .line 851
    .line 852
    move-result v2

    .line 853
    if-eqz v2, :cond_20

    .line 854
    .line 855
    invoke-virtual {v1}, Lcom/google/android/apps/inputmethod/libs/gestureui/GestureOverlayView;->getWidth()I

    .line 856
    .line 857
    .line 858
    move-result v2

    .line 859
    invoke-virtual {v1}, Lcom/google/android/apps/inputmethod/libs/gestureui/GestureOverlayView;->getHeight()I

    .line 860
    .line 861
    .line 862
    move-result v3

    .line 863
    if-lez v2, :cond_20

    .line 864
    .line 865
    if-lez v3, :cond_20

    .line 866
    .line 867
    invoke-virtual {v1, v2, v3}, Lcom/google/android/apps/inputmethod/libs/gestureui/GestureOverlayView;->a(II)V

    .line 868
    .line 869
    .line 870
    :cond_14
    iget-object v2, v1, Lcom/google/android/apps/inputmethod/libs/gestureui/GestureOverlayView;->h:Landroid/graphics/Rect;

    .line 871
    .line 872
    invoke-virtual {v2}, Landroid/graphics/Rect;->setEmpty()V

    .line 873
    .line 874
    .line 875
    invoke-static {}, Landroid/os/SystemClock;->uptimeMillis()J

    .line 876
    .line 877
    .line 878
    move-result-wide v3

    .line 879
    sget-wide v5, Lcom/google/android/apps/inputmethod/libs/gestureui/GestureOverlayView;->a:J

    .line 880
    .line 881
    sub-long v5, v3, v5

    .line 882
    .line 883
    const-wide/16 v7, 0x21

    .line 884
    .line 885
    cmp-long v5, v5, v7

    .line 886
    .line 887
    if-gez v5, :cond_17

    .line 888
    .line 889
    iget-object v3, v1, Lcom/google/android/apps/inputmethod/libs/gestureui/GestureOverlayView;->m:Lniv;

    .line 890
    .line 891
    iget-object v4, v1, Lcom/google/android/apps/inputmethod/libs/gestureui/GestureOverlayView;->l:Lhex;

    .line 892
    .line 893
    iget-boolean v5, v3, Lniv;->a:Z

    .line 894
    .line 895
    if-eqz v5, :cond_1d

    .line 896
    .line 897
    invoke-static {}, Landroid/os/SystemClock;->uptimeMillis()J

    .line 898
    .line 899
    .line 900
    move-result-wide v5

    .line 901
    const/4 v9, 0x0

    .line 902
    :goto_8
    iget-object v10, v3, Lniv;->b:Ljava/lang/Object;

    .line 903
    .line 904
    check-cast v10, Landroid/util/SparseArray;

    .line 905
    .line 906
    invoke-virtual {v10}, Landroid/util/SparseArray;->size()I

    .line 907
    .line 908
    .line 909
    move-result v11

    .line 910
    if-ge v9, v11, :cond_1d

    .line 911
    .line 912
    invoke-virtual {v10, v9}, Landroid/util/SparseArray;->keyAt(I)I

    .line 913
    .line 914
    .line 915
    move-result v11

    .line 916
    invoke-virtual {v10, v9}, Landroid/util/SparseArray;->valueAt(I)Ljava/lang/Object;

    .line 917
    .line 918
    .line 919
    move-result-object v12

    .line 920
    check-cast v12, Ljava/util/List;

    .line 921
    .line 922
    iget-object v13, v3, Lniv;->c:Ljava/lang/Object;

    .line 923
    .line 924
    check-cast v13, Landroid/util/SparseIntArray;

    .line 925
    .line 926
    invoke-virtual {v13, v11}, Landroid/util/SparseIntArray;->indexOfKey(I)I

    .line 927
    .line 928
    .line 929
    move-result v14

    .line 930
    if-ltz v14, :cond_15

    .line 931
    .line 932
    invoke-virtual {v13, v14}, Landroid/util/SparseIntArray;->valueAt(I)I

    .line 933
    .line 934
    .line 935
    move-result v14

    .line 936
    invoke-interface {v12}, Ljava/util/List;->size()I

    .line 937
    .line 938
    .line 939
    move-result v15

    .line 940
    invoke-interface {v12, v14, v15}, Ljava/util/List;->subList(II)Ljava/util/List;

    .line 941
    .line 942
    .line 943
    move-result-object v12

    .line 944
    :cond_15
    invoke-interface {v12}, Ljava/util/List;->isEmpty()Z

    .line 945
    .line 946
    .line 947
    move-result v14

    .line 948
    if-nez v14, :cond_16

    .line 949
    .line 950
    invoke-virtual {v3, v12, v4, v5, v6}, Lniv;->g(Ljava/util/List;Lhex;J)Z

    .line 951
    .line 952
    .line 953
    move-result v14

    .line 954
    if-eqz v14, :cond_16

    .line 955
    .line 956
    invoke-virtual {v10, v11}, Landroid/util/SparseArray;->remove(I)V

    .line 957
    .line 958
    .line 959
    const/4 v10, 0x0

    .line 960
    invoke-virtual {v13, v11, v10}, Landroid/util/SparseIntArray;->put(II)V

    .line 961
    .line 962
    .line 963
    goto :goto_9

    .line 964
    :cond_16
    invoke-interface {v12}, Ljava/util/List;->size()I

    .line 965
    .line 966
    .line 967
    move-result v10

    .line 968
    invoke-virtual {v13, v11, v10}, Landroid/util/SparseIntArray;->put(II)V

    .line 969
    .line 970
    .line 971
    :goto_9
    add-int/lit8 v9, v9, 0x1

    .line 972
    .line 973
    goto :goto_8

    .line 974
    :cond_17
    sput-wide v3, Lcom/google/android/apps/inputmethod/libs/gestureui/GestureOverlayView;->a:J

    .line 975
    .line 976
    iget-object v3, v1, Lcom/google/android/apps/inputmethod/libs/gestureui/GestureOverlayView;->i:Landroid/graphics/Canvas;

    .line 977
    .line 978
    if-eqz v3, :cond_18

    .line 979
    .line 980
    sget-object v4, Landroid/graphics/PorterDuff$Mode;->CLEAR:Landroid/graphics/PorterDuff$Mode;

    .line 981
    .line 982
    const/4 v10, 0x0

    .line 983
    invoke-virtual {v3, v10, v4}, Landroid/graphics/Canvas;->drawColor(ILandroid/graphics/PorterDuff$Mode;)V

    .line 984
    .line 985
    .line 986
    :cond_18
    iget-object v3, v1, Lcom/google/android/apps/inputmethod/libs/gestureui/GestureOverlayView;->m:Lniv;

    .line 987
    .line 988
    iget-object v4, v3, Lniv;->e:Ljava/lang/Object;

    .line 989
    .line 990
    invoke-static {}, Landroid/os/SystemClock;->uptimeMillis()J

    .line 991
    .line 992
    .line 993
    move-result-wide v5

    .line 994
    invoke-interface {v4}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 995
    .line 996
    .line 997
    move-result-object v9

    .line 998
    :goto_a
    invoke-interface {v9}, Ljava/util/Iterator;->hasNext()Z

    .line 999
    .line 1000
    .line 1001
    move-result v10

    .line 1002
    if-eqz v10, :cond_1a

    .line 1003
    .line 1004
    invoke-interface {v9}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 1005
    .line 1006
    .line 1007
    move-result-object v10

    .line 1008
    check-cast v10, Ljava/util/List;

    .line 1009
    .line 1010
    invoke-virtual {v3, v10, v0, v5, v6}, Lniv;->g(Ljava/util/List;Lhex;J)Z

    .line 1011
    .line 1012
    .line 1013
    move-result v10

    .line 1014
    if-eqz v10, :cond_19

    .line 1015
    .line 1016
    invoke-interface {v9}, Ljava/util/Iterator;->remove()V

    .line 1017
    .line 1018
    .line 1019
    :cond_19
    goto :goto_a

    .line 1020
    :cond_1a
    invoke-interface {v4}, Ljava/util/List;->isEmpty()Z

    .line 1021
    .line 1022
    .line 1023
    move-result v4

    .line 1024
    iget-boolean v9, v3, Lniv;->a:Z

    .line 1025
    .line 1026
    if-eqz v9, :cond_1e

    .line 1027
    .line 1028
    const/4 v9, 0x0

    .line 1029
    :goto_b
    iget-object v10, v3, Lniv;->b:Ljava/lang/Object;

    .line 1030
    .line 1031
    check-cast v10, Landroid/util/SparseArray;

    .line 1032
    .line 1033
    invoke-virtual {v10}, Landroid/util/SparseArray;->size()I

    .line 1034
    .line 1035
    .line 1036
    move-result v11

    .line 1037
    if-ge v9, v11, :cond_1c

    .line 1038
    .line 1039
    invoke-virtual {v10, v9}, Landroid/util/SparseArray;->keyAt(I)I

    .line 1040
    .line 1041
    .line 1042
    move-result v11

    .line 1043
    invoke-virtual {v10, v9}, Landroid/util/SparseArray;->valueAt(I)Ljava/lang/Object;

    .line 1044
    .line 1045
    .line 1046
    move-result-object v12

    .line 1047
    check-cast v12, Ljava/util/List;

    .line 1048
    .line 1049
    invoke-virtual {v3, v12, v0, v5, v6}, Lniv;->g(Ljava/util/List;Lhex;J)Z

    .line 1050
    .line 1051
    .line 1052
    move-result v13

    .line 1053
    if-eqz v13, :cond_1b

    .line 1054
    .line 1055
    invoke-virtual {v10, v11}, Landroid/util/SparseArray;->remove(I)V

    .line 1056
    .line 1057
    .line 1058
    iget-object v10, v3, Lniv;->c:Ljava/lang/Object;

    .line 1059
    .line 1060
    check-cast v10, Landroid/util/SparseIntArray;

    .line 1061
    .line 1062
    const/4 v12, 0x0

    .line 1063
    invoke-virtual {v10, v11, v12}, Landroid/util/SparseIntArray;->put(II)V

    .line 1064
    .line 1065
    .line 1066
    goto :goto_c

    .line 1067
    :cond_1b
    iget-object v10, v3, Lniv;->c:Ljava/lang/Object;

    .line 1068
    .line 1069
    invoke-interface {v12}, Ljava/util/List;->size()I

    .line 1070
    .line 1071
    .line 1072
    move-result v12

    .line 1073
    check-cast v10, Landroid/util/SparseIntArray;

    .line 1074
    .line 1075
    invoke-virtual {v10, v11, v12}, Landroid/util/SparseIntArray;->put(II)V

    .line 1076
    .line 1077
    .line 1078
    :goto_c
    add-int/lit8 v9, v9, 0x1

    .line 1079
    .line 1080
    goto :goto_b

    .line 1081
    :cond_1c
    if-eqz v4, :cond_1d

    .line 1082
    .line 1083
    invoke-virtual {v10}, Landroid/util/SparseArray;->size()I

    .line 1084
    .line 1085
    .line 1086
    move-result v3

    .line 1087
    if-nez v3, :cond_1d

    .line 1088
    .line 1089
    move/from16 v4, v17

    .line 1090
    .line 1091
    goto :goto_d

    .line 1092
    :cond_1d
    const/4 v4, 0x0

    .line 1093
    :cond_1e
    :goto_d
    invoke-virtual {v1, v2}, Lcom/google/android/apps/inputmethod/libs/gestureui/GestureOverlayView;->invalidate(Landroid/graphics/Rect;)V

    .line 1094
    .line 1095
    .line 1096
    if-nez v4, :cond_1f

    .line 1097
    .line 1098
    invoke-virtual {v1, v0, v7, v8}, Lcom/google/android/apps/inputmethod/libs/gestureui/GestureOverlayView;->postDelayed(Ljava/lang/Runnable;J)Z

    .line 1099
    .line 1100
    .line 1101
    goto :goto_e

    .line 1102
    :cond_1f
    iget-object v0, v1, Lcom/google/android/apps/inputmethod/libs/gestureui/GestureOverlayView;->j:Lhgr;

    .line 1103
    .line 1104
    if-eqz v0, :cond_20

    .line 1105
    .line 1106
    invoke-interface {v0}, Lhgr;->l()V

    .line 1107
    .line 1108
    .line 1109
    goto :goto_e

    .line 1110
    :pswitch_10
    iget-object v0, v0, Lhex;->a:Ljava/lang/Object;

    .line 1111
    .line 1112
    check-cast v0, Lhez;

    .line 1113
    .line 1114
    const/4 v2, 0x0

    .line 1115
    invoke-virtual {v0, v2}, Lhez;->e(Z)V

    .line 1116
    .line 1117
    .line 1118
    goto :goto_e

    .line 1119
    :pswitch_11
    const/4 v2, 0x0

    .line 1120
    iget-object v0, v0, Lhex;->a:Ljava/lang/Object;

    .line 1121
    .line 1122
    check-cast v0, Lhez;

    .line 1123
    .line 1124
    invoke-virtual {v0, v2}, Lhez;->e(Z)V

    .line 1125
    .line 1126
    .line 1127
    goto :goto_e

    .line 1128
    :pswitch_12
    const/4 v2, 0x0

    .line 1129
    iget-object v0, v0, Lhex;->a:Ljava/lang/Object;

    .line 1130
    .line 1131
    check-cast v0, Lhez;

    .line 1132
    .line 1133
    invoke-virtual {v0, v2}, Lhez;->e(Z)V

    .line 1134
    .line 1135
    .line 1136
    goto :goto_e

    .line 1137
    :pswitch_13
    const/4 v2, 0x0

    .line 1138
    iget-object v0, v0, Lhex;->a:Ljava/lang/Object;

    .line 1139
    .line 1140
    check-cast v0, Lhez;

    .line 1141
    .line 1142
    invoke-virtual {v0, v2}, Lhez;->e(Z)V

    .line 1143
    .line 1144
    .line 1145
    :cond_20
    :goto_e
    return-void

    .line 1146
    nop

    .line 1147
    :pswitch_data_0
    .packed-switch 0x0
        :pswitch_13
        :pswitch_12
        :pswitch_11
        :pswitch_10
        :pswitch_f
        :pswitch_e
        :pswitch_d
        :pswitch_c
        :pswitch_b
        :pswitch_a
        :pswitch_9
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
