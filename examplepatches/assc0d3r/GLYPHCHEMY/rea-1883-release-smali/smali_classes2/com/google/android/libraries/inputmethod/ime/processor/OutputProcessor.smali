.class public final Lcom/google/android/libraries/inputmethod/ime/processor/OutputProcessor;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lpch;
.implements Lpcf;


# static fields
.field private static final a:Lxhg;


# instance fields
.field private b:Lozz;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/libraries/inputmethod/ime/processor/OutputProcessor"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lcom/google/android/libraries/inputmethod/ime/processor/OutputProcessor;->a:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>()V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    return-void
.end method


# virtual methods
.method public final a(Lozz;)V
    .locals 0

    .line 1
    iput-object p1, p0, Lcom/google/android/libraries/inputmethod/ime/processor/OutputProcessor;->b:Lozz;

    .line 2
    .line 3
    return-void
.end method

.method public final ad(Lojj;)Z
    .locals 0

    .line 1
    invoke-virtual {p1}, Lojj;->a()I

    .line 2
    .line 3
    .line 4
    move-result p0

    .line 5
    const/16 p1, -0x279d

    .line 6
    .line 7
    if-ne p0, p1, :cond_0

    .line 8
    .line 9
    const/4 p0, 0x1

    .line 10
    goto :goto_0

    .line 11
    :cond_0
    const/4 p0, 0x0

    .line 12
    :goto_0
    return p0
.end method

.method public final af(Landroid/content/Context;Lpcj;Lcom/google/android/libraries/inputmethod/metadata/ImeDef;)V
    .locals 0

    .line 1
    return-void
.end method

.method public final synthetic close()V
    .locals 0

    .line 1
    return-void
.end method

.method public final ev(Lpck;)Z
    .locals 6

    .line 1
    iget v0, p1, Lpck;->B:I

    .line 2
    .line 3
    add-int/lit8 v1, v0, -0x1

    .line 4
    .line 5
    const/4 v2, 0x0

    .line 6
    if-eqz v0, :cond_2

    .line 7
    .line 8
    const/4 v0, 0x0

    .line 9
    const/4 v3, 0x1

    .line 10
    packed-switch v1, :pswitch_data_0

    .line 11
    .line 12
    .line 13
    :pswitch_0
    return v0

    .line 14
    :pswitch_1
    iget-object p0, p0, Lcom/google/android/libraries/inputmethod/ime/processor/OutputProcessor;->b:Lozz;

    .line 15
    .line 16
    invoke-interface {p0}, Lozz;->i()V

    .line 17
    .line 18
    .line 19
    goto/16 :goto_1

    .line 20
    .line 21
    :pswitch_2
    iget-object p0, p0, Lcom/google/android/libraries/inputmethod/ime/processor/OutputProcessor;->b:Lozz;

    .line 22
    .line 23
    invoke-interface {p0}, Lozz;->b()V

    .line 24
    .line 25
    .line 26
    goto/16 :goto_1

    .line 27
    .line 28
    :pswitch_3
    iget-object p0, p0, Lcom/google/android/libraries/inputmethod/ime/processor/OutputProcessor;->b:Lozz;

    .line 29
    .line 30
    invoke-interface {p0, v0, v0}, Lozz;->n(II)V

    .line 31
    .line 32
    .line 33
    goto/16 :goto_1

    .line 34
    .line 35
    :pswitch_4
    iget-object p0, p0, Lcom/google/android/libraries/inputmethod/ime/processor/OutputProcessor;->b:Lozz;

    .line 36
    .line 37
    const v0, 0x7fffffff

    .line 38
    .line 39
    .line 40
    iget-object p1, p1, Lpck;->p:Ljava/lang/CharSequence;

    .line 41
    .line 42
    invoke-interface {p0, v0, v0, p1, v3}, Lozz;->K(IILjava/lang/CharSequence;Z)V

    .line 43
    .line 44
    .line 45
    goto/16 :goto_1

    .line 46
    .line 47
    :pswitch_5
    iget-object p0, p0, Lcom/google/android/libraries/inputmethod/ime/processor/OutputProcessor;->b:Lozz;

    .line 48
    .line 49
    iget v0, p1, Lpck;->u:I

    .line 50
    .line 51
    iget v1, p1, Lpck;->v:I

    .line 52
    .line 53
    iget-object v2, p1, Lpck;->p:Ljava/lang/CharSequence;

    .line 54
    .line 55
    iget-boolean p1, p1, Lpck;->l:Z

    .line 56
    .line 57
    invoke-interface {p0, v0, v1, v2, p1}, Lozz;->K(IILjava/lang/CharSequence;Z)V

    .line 58
    .line 59
    .line 60
    goto/16 :goto_1

    .line 61
    .line 62
    :pswitch_6
    iget-object p0, p0, Lcom/google/android/libraries/inputmethod/ime/processor/OutputProcessor;->b:Lozz;

    .line 63
    .line 64
    iget v0, p1, Lpck;->u:I

    .line 65
    .line 66
    iget v1, p1, Lpck;->v:I

    .line 67
    .line 68
    iget-object p1, p1, Lpck;->p:Ljava/lang/CharSequence;

    .line 69
    .line 70
    invoke-interface {p0, v0, v1, p1}, Lozz;->t(IILjava/lang/CharSequence;)V

    .line 71
    .line 72
    .line 73
    goto/16 :goto_1

    .line 74
    .line 75
    :pswitch_7
    iget-object p0, p0, Lcom/google/android/libraries/inputmethod/ime/processor/OutputProcessor;->b:Lozz;

    .line 76
    .line 77
    invoke-interface {p0}, Lozz;->j()V

    .line 78
    .line 79
    .line 80
    goto/16 :goto_1

    .line 81
    .line 82
    :pswitch_8
    iget-object p0, p0, Lcom/google/android/libraries/inputmethod/ime/processor/OutputProcessor;->b:Lozz;

    .line 83
    .line 84
    iget-wide v0, p1, Lpck;->w:J

    .line 85
    .line 86
    iget-boolean p1, p1, Lpck;->x:Z

    .line 87
    .line 88
    invoke-interface {p0, v0, v1, p1}, Lozz;->gr(JZ)V

    .line 89
    .line 90
    .line 91
    goto/16 :goto_1

    .line 92
    .line 93
    :pswitch_9
    iget-object p0, p0, Lcom/google/android/libraries/inputmethod/ime/processor/OutputProcessor;->b:Lozz;

    .line 94
    .line 95
    iget-object p1, p1, Lpck;->i:Lojj;

    .line 96
    .line 97
    invoke-interface {p0, p1}, Lozz;->h(Lojj;)V

    .line 98
    .line 99
    .line 100
    goto/16 :goto_1

    .line 101
    .line 102
    :pswitch_a
    iget-object p0, p0, Lcom/google/android/libraries/inputmethod/ime/processor/OutputProcessor;->b:Lozz;

    .line 103
    .line 104
    iget-object v0, p1, Lpck;->p:Ljava/lang/CharSequence;

    .line 105
    .line 106
    iget p1, p1, Lpck;->q:I

    .line 107
    .line 108
    invoke-interface {p0, v0, p1}, Lozz;->d(Ljava/lang/CharSequence;I)V

    .line 109
    .line 110
    .line 111
    goto/16 :goto_1

    .line 112
    .line 113
    :pswitch_b
    iget-object p0, p0, Lcom/google/android/libraries/inputmethod/ime/processor/OutputProcessor;->b:Lozz;

    .line 114
    .line 115
    iget-object v0, p1, Lpck;->p:Ljava/lang/CharSequence;

    .line 116
    .line 117
    iget p1, p1, Lpck;->q:I

    .line 118
    .line 119
    invoke-interface {p0, v0, p1}, Lozz;->e(Ljava/lang/CharSequence;I)V

    .line 120
    .line 121
    .line 122
    goto/16 :goto_1

    .line 123
    .line 124
    :pswitch_c
    iget-object p0, p0, Lcom/google/android/libraries/inputmethod/ime/processor/OutputProcessor;->b:Lozz;

    .line 125
    .line 126
    iget-object v0, p1, Lpck;->s:Ljava/util/List;

    .line 127
    .line 128
    iget-object v1, p1, Lpck;->t:Lozm;

    .line 129
    .line 130
    iget-boolean p1, p1, Lpck;->r:Z

    .line 131
    .line 132
    invoke-interface {p0, v0, v1, p1}, Lozz;->a(Ljava/util/List;Lozm;Z)V

    .line 133
    .line 134
    .line 135
    goto/16 :goto_1

    .line 136
    .line 137
    :pswitch_d
    sget-object p0, Lcom/google/android/libraries/inputmethod/ime/processor/OutputProcessor;->a:Lxhg;

    .line 138
    .line 139
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 140
    .line 141
    .line 142
    move-result-object p0

    .line 143
    check-cast p0, Lxhd;

    .line 144
    .line 145
    const/16 v1, 0x6f

    .line 146
    .line 147
    const-string v3, "OutputProcessor.java"

    .line 148
    .line 149
    const-string v4, "com/google/android/libraries/inputmethod/ime/processor/OutputProcessor"

    .line 150
    .line 151
    const-string v5, "doProcess"

    .line 152
    .line 153
    invoke-interface {p0, v4, v5, v1, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 154
    .line 155
    .line 156
    move-result-object p0

    .line 157
    check-cast p0, Lxhd;

    .line 158
    .line 159
    iget p1, p1, Lpck;->B:I

    .line 160
    .line 161
    packed-switch p1, :pswitch_data_1

    .line 162
    .line 163
    .line 164
    const-string v1, "null"

    .line 165
    .line 166
    goto/16 :goto_0

    .line 167
    .line 168
    :pswitch_e
    const-string v1, "FULLSCREEN_MODE_CHANGED"

    .line 169
    .line 170
    goto/16 :goto_0

    .line 171
    .line 172
    :pswitch_f
    const-string v1, "COMPOSING_TEXT_CONSUMER_CHANGED"

    .line 173
    .line 174
    goto/16 :goto_0

    .line 175
    .line 176
    :pswitch_10
    const-string v1, "CANDIDATE_CONSUMER_CHANGED"

    .line 177
    .line 178
    goto/16 :goto_0

    .line 179
    .line 180
    :pswitch_11
    const-string v1, "END_BATCH_EDIT"

    .line 181
    .line 182
    goto/16 :goto_0

    .line 183
    .line 184
    :pswitch_12
    const-string v1, "BEGIN_BATCH_EDIT"

    .line 185
    .line 186
    goto/16 :goto_0

    .line 187
    .line 188
    :pswitch_13
    const-string v1, "OFFSET_SELECTION"

    .line 189
    .line 190
    goto/16 :goto_0

    .line 191
    .line 192
    :pswitch_14
    const-string v1, "COMMIT_COMPLETION_TEXT"

    .line 193
    .line 194
    goto/16 :goto_0

    .line 195
    .line 196
    :pswitch_15
    const-string v1, "IME_DEACTIVATE"

    .line 197
    .line 198
    goto :goto_0

    .line 199
    :pswitch_16
    const-string v1, "IME_CLOSE"

    .line 200
    .line 201
    goto :goto_0

    .line 202
    :pswitch_17
    const-string v1, "REPLACE_TEXT"

    .line 203
    .line 204
    goto :goto_0

    .line 205
    :pswitch_18
    const-string v1, "DISPLAY_COMPLETIONS"

    .line 206
    .line 207
    goto :goto_0

    .line 208
    :pswitch_19
    const-string v1, "DELETE_CANDIDATE"

    .line 209
    .line 210
    goto :goto_0

    .line 211
    :pswitch_1a
    const-string v1, "SET_COMPOSING_REGION"

    .line 212
    .line 213
    goto :goto_0

    .line 214
    :pswitch_1b
    const-string v1, "ABORT_COMPOSING"

    .line 215
    .line 216
    goto :goto_0

    .line 217
    :pswitch_1c
    const-string v1, "FINISH_COMPOSING_TEXT"

    .line 218
    .line 219
    goto :goto_0

    .line 220
    :pswitch_1d
    const-string v1, "SELECTION_CHANGED"

    .line 221
    .line 222
    goto :goto_0

    .line 223
    :pswitch_1e
    const-string v1, "KEYBOARD_STATE_CHANGED"

    .line 224
    .line 225
    goto :goto_0

    .line 226
    :pswitch_1f
    const-string v1, "CHANGE_KEYBOARD_STATE"

    .line 227
    .line 228
    goto :goto_0

    .line 229
    :pswitch_20
    const-string v1, "FINISH_COMPOSING"

    .line 230
    .line 231
    goto :goto_0

    .line 232
    :pswitch_21
    const-string v1, "SELECT_TEXT_CANDIDATE"

    .line 233
    .line 234
    goto :goto_0

    .line 235
    :pswitch_22
    const-string v1, "SEND_EVENT"

    .line 236
    .line 237
    goto :goto_0

    .line 238
    :pswitch_23
    const-string v1, "COMMIT_AUTO_CORRECTION"

    .line 239
    .line 240
    goto :goto_0

    .line 241
    :pswitch_24
    const-string v1, "COMMIT_TEXT"

    .line 242
    .line 243
    goto :goto_0

    .line 244
    :pswitch_25
    const-string v1, "SELECT_READING_TEXT_CANDIDATE"

    .line 245
    .line 246
    goto :goto_0

    .line 247
    :pswitch_26
    const-string v1, "APPEND_TEXT_CANDIDATES"

    .line 248
    .line 249
    goto :goto_0

    .line 250
    :pswitch_27
    const-string v1, "REQUEST_CANDIDATES"

    .line 251
    .line 252
    goto :goto_0

    .line 253
    :pswitch_28
    const-string v1, "SET_READING_TEXT_CANDIDATES"

    .line 254
    .line 255
    goto :goto_0

    .line 256
    :pswitch_29
    const-string v1, "UPDATE_TEXT_CANDIDATES"

    .line 257
    .line 258
    goto :goto_0

    .line 259
    :pswitch_2a
    const-string v1, "SET_COMPOSING"

    .line 260
    .line 261
    goto :goto_0

    .line 262
    :pswitch_2b
    const-string v1, "HANDLE_EVENT"

    .line 263
    .line 264
    goto :goto_0

    .line 265
    :pswitch_2c
    const-string v1, "KEYBOARD_ACTIVATED"

    .line 266
    .line 267
    goto :goto_0

    .line 268
    :pswitch_2d
    const-string v1, "IME_ACTIVATE"

    .line 269
    .line 270
    goto :goto_0

    .line 271
    :pswitch_2e
    const-string v1, "UNKNOWN"

    .line 272
    .line 273
    :goto_0
    if-eqz p1, :cond_0

    .line 274
    .line 275
    const-string p1, "The message(type: %s) must be consumed by other processors."

    .line 276
    .line 277
    invoke-interface {p0, p1, v1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 278
    .line 279
    .line 280
    goto :goto_2

    .line 281
    :cond_0
    throw v2

    .line 282
    :pswitch_2f
    iget-object p0, p0, Lcom/google/android/libraries/inputmethod/ime/processor/OutputProcessor;->b:Lozz;

    .line 283
    .line 284
    iget-object p1, p1, Lpck;->s:Ljava/util/List;

    .line 285
    .line 286
    invoke-interface {p0, p1}, Lozz;->N(Ljava/util/List;)V

    .line 287
    .line 288
    .line 289
    goto :goto_1

    .line 290
    :pswitch_30
    iget-object p0, p0, Lcom/google/android/libraries/inputmethod/ime/processor/OutputProcessor;->b:Lozz;

    .line 291
    .line 292
    iget-boolean p1, p1, Lpck;->r:Z

    .line 293
    .line 294
    invoke-interface {p0, p1}, Lozz;->x(Z)V

    .line 295
    .line 296
    .line 297
    goto :goto_1

    .line 298
    :pswitch_31
    iget-object p0, p0, Lcom/google/android/libraries/inputmethod/ime/processor/OutputProcessor;->b:Lozz;

    .line 299
    .line 300
    iget-object v0, p1, Lpck;->p:Ljava/lang/CharSequence;

    .line 301
    .line 302
    iget p1, p1, Lpck;->q:I

    .line 303
    .line 304
    invoke-interface {p0, v0, p1}, Lozz;->u(Ljava/lang/CharSequence;I)V

    .line 305
    .line 306
    .line 307
    goto :goto_1

    .line 308
    :pswitch_32
    iget-object p1, p1, Lpck;->i:Lojj;

    .line 309
    .line 310
    if-eqz p1, :cond_1

    .line 311
    .line 312
    const-class v1, Lqgq;

    .line 313
    .line 314
    const/16 v2, -0x279d

    .line 315
    .line 316
    invoke-virtual {p1, v1, v2}, Lojj;->h(Ljava/lang/Class;I)Ljava/lang/Object;

    .line 317
    .line 318
    .line 319
    move-result-object p1

    .line 320
    check-cast p1, Lqgq;

    .line 321
    .line 322
    if-eqz p1, :cond_1

    .line 323
    .line 324
    iget-object p0, p0, Lcom/google/android/libraries/inputmethod/ime/processor/OutputProcessor;->b:Lozz;

    .line 325
    .line 326
    iget v0, p1, Lqgq;->a:I

    .line 327
    .line 328
    iget v1, p1, Lqgq;->b:I

    .line 329
    .line 330
    iget-object p1, p1, Lqgq;->c:Ljava/lang/CharSequence;

    .line 331
    .line 332
    invoke-interface {p0, v0, v1, p1, v3}, Lozz;->K(IILjava/lang/CharSequence;Z)V

    .line 333
    .line 334
    .line 335
    :goto_1
    move v0, v3

    .line 336
    :cond_1
    :goto_2
    return v0

    .line 337
    :cond_2
    throw v2

    .line 338
    nop

    .line 339
    :pswitch_data_0
    .packed-switch 0x3
        :pswitch_32
        :pswitch_31
        :pswitch_30
        :pswitch_2f
        :pswitch_d
        :pswitch_c
        :pswitch_d
        :pswitch_b
        :pswitch_a
        :pswitch_9
        :pswitch_d
        :pswitch_d
        :pswitch_8
        :pswitch_0
        :pswitch_0
        :pswitch_7
        :pswitch_d
        :pswitch_6
        :pswitch_d
        :pswitch_d
        :pswitch_5
        :pswitch_0
        :pswitch_0
        :pswitch_4
        :pswitch_3
        :pswitch_2
        :pswitch_1
    .end packed-switch

    .line 340
    .line 341
    .line 342
    .line 343
    .line 344
    .line 345
    .line 346
    .line 347
    .line 348
    .line 349
    .line 350
    .line 351
    .line 352
    .line 353
    .line 354
    .line 355
    .line 356
    .line 357
    .line 358
    .line 359
    .line 360
    .line 361
    .line 362
    .line 363
    .line 364
    .line 365
    .line 366
    .line 367
    .line 368
    .line 369
    .line 370
    .line 371
    .line 372
    .line 373
    .line 374
    .line 375
    .line 376
    .line 377
    .line 378
    .line 379
    .line 380
    .line 381
    .line 382
    .line 383
    .line 384
    .line 385
    .line 386
    .line 387
    .line 388
    .line 389
    .line 390
    .line 391
    .line 392
    .line 393
    .line 394
    .line 395
    .line 396
    .line 397
    :pswitch_data_1
    .packed-switch 0x1
        :pswitch_2e
        :pswitch_2d
        :pswitch_2c
        :pswitch_2b
        :pswitch_2a
        :pswitch_29
        :pswitch_28
        :pswitch_27
        :pswitch_26
        :pswitch_25
        :pswitch_24
        :pswitch_23
        :pswitch_22
        :pswitch_21
        :pswitch_20
        :pswitch_1f
        :pswitch_1e
        :pswitch_1d
        :pswitch_1c
        :pswitch_1b
        :pswitch_1a
        :pswitch_19
        :pswitch_18
        :pswitch_17
        :pswitch_16
        :pswitch_15
        :pswitch_14
        :pswitch_13
        :pswitch_12
        :pswitch_11
        :pswitch_10
        :pswitch_f
        :pswitch_e
    .end packed-switch
.end method
