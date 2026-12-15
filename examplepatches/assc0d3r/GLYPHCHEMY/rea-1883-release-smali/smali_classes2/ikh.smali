.class public final Likh;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final A:Lomh;

.field public static final B:Lomh;

.field public static final C:Lomh;

.field public static final D:Lomh;

.field public static final E:Lomh;

.field public static final F:Lomh;

.field public static final G:Lomh;

.field public static final H:Lomh;

.field public static final I:Lomh;

.field public static final J:Lomh;

.field public static final K:Lomh;

.field public static final L:Lomh;

.field public static final M:Lomh;

.field public static final N:Lomh;

.field public static final O:Lomh;

.field public static final P:Lomh;

.field public static final Q:Lomh;

.field public static final R:Lomh;

.field public static final S:Lomh;

.field public static final T:Lomh;

.field public static final U:Lomh;

.field public static final V:Lomh;

.field public static final W:Lomh;

.field public static final X:Lomh;

.field public static final Y:Lomh;

.field public static final Z:Lomh;

.field public static final a:Lomh;

.field public static final aa:Lomh;

.field public static final ab:Lomh;

.field public static final ac:Lomh;

.field public static final ad:Lomh;

.field public static final ae:Lomh;

.field public static final af:Lomh;

.field public static final ag:Lomh;

.field public static final ah:Lomh;

.field public static final ai:Lomh;

.field public static final aj:Lomh;

.field public static final ak:Lomh;

.field public static final al:Lomh;

.field public static final am:Lomh;

.field public static final an:Lomh;

.field public static final ao:Lomh;

.field public static final ap:Lomh;

.field public static final b:Lomh;

.field public static final c:Lomh;

.field public static final d:Lomh;

.field public static final e:Lomh;

.field public static final f:Lomh;

.field public static final g:Lomh;

.field public static final h:Lomh;

.field public static final i:Lona;

.field public static final j:Lona;

.field public static final k:Lomh;

.field public static final l:Lomh;

.field public static final m:Lomh;

.field public static final n:Lomh;

.field public static final o:Lomh;

.field public static final p:Lomh;

.field public static final q:Lomh;

.field public static final r:Lomh;

.field public static final s:Lomh;

.field public static final t:Lomh;

.field public static final u:Lomh;

.field public static final v:Lomh;

.field public static final w:Lomh;

.field public static final x:Lomh;

.field public static final y:Lomh;

.field public static final z:Lomh;


# direct methods
.method static constructor <clinit>()V
    .locals 14

    .line 1
    const-string v0, "enable_voice_in_japanese"

    .line 2
    .line 3
    const/4 v1, 0x1

    .line 4
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 5
    .line 6
    .line 7
    move-result-object v0

    .line 8
    sput-object v0, Likh;->a:Lomh;

    .line 9
    .line 10
    const-string v0, "mozc_typing_correction_identity_score_max_diff"

    .line 11
    .line 12
    const-wide/16 v2, 0x0

    .line 13
    .line 14
    invoke-static {v0, v2, v3}, Lomk;->b(Ljava/lang/String;D)Lomh;

    .line 15
    .line 16
    .line 17
    move-result-object v0

    .line 18
    sput-object v0, Likh;->b:Lomh;

    .line 19
    .line 20
    const-string v0, "mozc_typing_correction_top_score_max_diff"

    .line 21
    .line 22
    const-wide/high16 v4, 0x3ff0000000000000L    # 1.0

    .line 23
    .line 24
    invoke-static {v0, v4, v5}, Lomk;->b(Ljava/lang/String;D)Lomh;

    .line 25
    .line 26
    .line 27
    move-result-object v0

    .line 28
    sput-object v0, Likh;->c:Lomh;

    .line 29
    .line 30
    const-string v0, "mozc_typing_correction_beam_width"

    .line 31
    .line 32
    const-wide/16 v4, 0x0

    .line 33
    .line 34
    invoke-static {v0, v4, v5}, Lomk;->c(Ljava/lang/String;J)Lomh;

    .line 35
    .line 36
    .line 37
    move-result-object v0

    .line 38
    sput-object v0, Likh;->d:Lomh;

    .line 39
    .line 40
    const-string v0, "mozc_typing_completion_identity_score_max_diff"

    .line 41
    .line 42
    const-wide/high16 v6, -0x4010000000000000L    # -1.0

    .line 43
    .line 44
    invoke-static {v0, v6, v7}, Lomk;->b(Ljava/lang/String;D)Lomh;

    .line 45
    .line 46
    .line 47
    move-result-object v0

    .line 48
    sput-object v0, Likh;->e:Lomh;

    .line 49
    .line 50
    const-string v0, "mozc_typing_completion_max_length"

    .line 51
    .line 52
    invoke-static {v0, v4, v5}, Lomk;->c(Ljava/lang/String;J)Lomh;

    .line 53
    .line 54
    .line 55
    move-result-object v0

    .line 56
    sput-object v0, Likh;->f:Lomh;

    .line 57
    .line 58
    const-string v0, "mozc_typing_completion_start_length"

    .line 59
    .line 60
    const-wide/16 v6, 0x4

    .line 61
    .line 62
    invoke-static {v0, v6, v7}, Lomk;->c(Ljava/lang/String;J)Lomh;

    .line 63
    .line 64
    .line 65
    move-result-object v0

    .line 66
    sput-object v0, Likh;->g:Lomh;

    .line 67
    .line 68
    const-string v0, "mozc_typing_completion_extended_per_char_penalty"

    .line 69
    .line 70
    invoke-static {v0, v2, v3}, Lomk;->b(Ljava/lang/String;D)Lomh;

    .line 71
    .line 72
    .line 73
    move-result-object v0

    .line 74
    sput-object v0, Likh;->h:Lomh;

    .line 75
    .line 76
    sget-object v0, Ltwu;->a:Ltwu;

    .line 77
    .line 78
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 79
    .line 80
    .line 81
    move-result-object v0

    .line 82
    invoke-virtual {v0}, Laawz;->O()V

    .line 83
    .line 84
    .line 85
    iget-object v6, v0, Laawz;->b:Laaxe;

    .line 86
    .line 87
    check-cast v6, Ltwu;

    .line 88
    .line 89
    const-string v7, "__MOZCPACK_mozcmain_ja_JP"

    .line 90
    .line 91
    invoke-static {v7}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 92
    .line 93
    .line 94
    iget v8, v6, Ltwu;->b:I

    .line 95
    .line 96
    or-int/2addr v8, v1

    .line 97
    iput v8, v6, Ltwu;->b:I

    .line 98
    .line 99
    iput-object v7, v6, Ltwu;->c:Ljava/lang/String;

    .line 100
    .line 101
    invoke-virtual {v0}, Laawz;->O()V

    .line 102
    .line 103
    .line 104
    iget-object v6, v0, Laawz;->b:Laaxe;

    .line 105
    .line 106
    check-cast v6, Ltwu;

    .line 107
    .line 108
    iget v7, v6, Ltwu;->b:I

    .line 109
    .line 110
    const/4 v8, 0x4

    .line 111
    or-int/2addr v7, v8

    .line 112
    iput v7, v6, Ltwu;->b:I

    .line 113
    .line 114
    const v7, 0x78960ecd

    .line 115
    .line 116
    .line 117
    iput v7, v6, Ltwu;->e:I

    .line 118
    .line 119
    sget-object v6, Ltwt;->a:Ltwt;

    .line 120
    .line 121
    invoke-virtual {v6}, Laaxe;->n()Laawz;

    .line 122
    .line 123
    .line 124
    move-result-object v6

    .line 125
    check-cast v6, Laaxb;

    .line 126
    .line 127
    invoke-virtual {v6}, Laawz;->O()V

    .line 128
    .line 129
    .line 130
    iget-object v7, v6, Laaxb;->b:Laaxe;

    .line 131
    .line 132
    check-cast v7, Ltwt;

    .line 133
    .line 134
    iget v9, v7, Ltwt;->b:I

    .line 135
    .line 136
    or-int/2addr v9, v8

    .line 137
    iput v9, v7, Ltwt;->b:I

    .line 138
    .line 139
    const-wide/32 v9, 0x2e09856

    .line 140
    .line 141
    .line 142
    iput-wide v9, v7, Ltwt;->e:J

    .line 143
    .line 144
    invoke-virtual {v6}, Laawz;->O()V

    .line 145
    .line 146
    .line 147
    iget-object v7, v6, Laaxb;->b:Laaxe;

    .line 148
    .line 149
    check-cast v7, Ltwt;

    .line 150
    .line 151
    iget v9, v7, Ltwt;->b:I

    .line 152
    .line 153
    or-int/lit16 v9, v9, 0x80

    .line 154
    .line 155
    iput v9, v7, Ltwt;->b:I

    .line 156
    .line 157
    const-wide/32 v9, 0x224bcf2

    .line 158
    .line 159
    .line 160
    iput-wide v9, v7, Ltwt;->j:J

    .line 161
    .line 162
    invoke-virtual {v6}, Laawz;->O()V

    .line 163
    .line 164
    .line 165
    iget-object v7, v6, Laaxb;->b:Laaxe;

    .line 166
    .line 167
    check-cast v7, Ltwt;

    .line 168
    .line 169
    const-string v9, "mozcdata"

    .line 170
    .line 171
    invoke-static {v9}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 172
    .line 173
    .line 174
    iget v10, v7, Ltwt;->b:I

    .line 175
    .line 176
    or-int/2addr v10, v1

    .line 177
    iput v10, v7, Ltwt;->b:I

    .line 178
    .line 179
    iput-object v9, v7, Ltwt;->c:Ljava/lang/String;

    .line 180
    .line 181
    invoke-virtual {v6}, Laawz;->O()V

    .line 182
    .line 183
    .line 184
    iget-object v7, v6, Laaxb;->b:Laaxe;

    .line 185
    .line 186
    check-cast v7, Ltwt;

    .line 187
    .line 188
    const-string v9, "https://dl.google.com/dl/edgedl/japanese-ime/dictionary/24/mozcdata-24.20231001.9.zip"

    .line 189
    .line 190
    invoke-static {v9}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 191
    .line 192
    .line 193
    iget v10, v7, Ltwt;->b:I

    .line 194
    .line 195
    or-int/lit8 v10, v10, 0x2

    .line 196
    .line 197
    iput v10, v7, Ltwt;->b:I

    .line 198
    .line 199
    iput-object v9, v7, Ltwt;->d:Ljava/lang/String;

    .line 200
    .line 201
    invoke-virtual {v6}, Laawz;->O()V

    .line 202
    .line 203
    .line 204
    iget-object v7, v6, Laaxb;->b:Laaxe;

    .line 205
    .line 206
    check-cast v7, Ltwt;

    .line 207
    .line 208
    iput v1, v7, Ltwt;->f:I

    .line 209
    .line 210
    iget v9, v7, Ltwt;->b:I

    .line 211
    .line 212
    or-int/lit8 v9, v9, 0x8

    .line 213
    .line 214
    iput v9, v7, Ltwt;->b:I

    .line 215
    .line 216
    sget-object v7, Labnr;->a:Labnr;

    .line 217
    .line 218
    invoke-virtual {v7}, Laaxe;->n()Laawz;

    .line 219
    .line 220
    .line 221
    move-result-object v7

    .line 222
    sget-object v9, Labnq;->a:Labnq;

    .line 223
    .line 224
    invoke-virtual {v9}, Laaxe;->n()Laawz;

    .line 225
    .line 226
    .line 227
    move-result-object v9

    .line 228
    sget-object v10, Labns;->a:Labns;

    .line 229
    .line 230
    invoke-virtual {v10}, Laaxe;->n()Laawz;

    .line 231
    .line 232
    .line 233
    move-result-object v10

    .line 234
    invoke-virtual {v10}, Laawz;->O()V

    .line 235
    .line 236
    .line 237
    iget-object v11, v10, Laawz;->b:Laaxe;

    .line 238
    .line 239
    check-cast v11, Labns;

    .line 240
    .line 241
    const-string v12, "*"

    .line 242
    .line 243
    invoke-static {v12}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 244
    .line 245
    .line 246
    iget v13, v11, Labns;->b:I

    .line 247
    .line 248
    or-int/2addr v13, v1

    .line 249
    iput v13, v11, Labns;->b:I

    .line 250
    .line 251
    iput-object v12, v11, Labns;->c:Ljava/lang/String;

    .line 252
    .line 253
    invoke-virtual {v9}, Laawz;->O()V

    .line 254
    .line 255
    .line 256
    iget-object v1, v9, Laawz;->b:Laaxe;

    .line 257
    .line 258
    check-cast v1, Labnq;

    .line 259
    .line 260
    invoke-virtual {v10}, Laawz;->J()Laaxe;

    .line 261
    .line 262
    .line 263
    move-result-object v10

    .line 264
    check-cast v10, Labns;

    .line 265
    .line 266
    invoke-static {v10}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 267
    .line 268
    .line 269
    iput-object v10, v1, Labnq;->c:Ljava/lang/Object;

    .line 270
    .line 271
    iput v8, v1, Labnq;->b:I

    .line 272
    .line 273
    invoke-virtual {v7}, Laawz;->O()V

    .line 274
    .line 275
    .line 276
    iget-object v1, v7, Laawz;->b:Laaxe;

    .line 277
    .line 278
    check-cast v1, Labnr;

    .line 279
    .line 280
    invoke-virtual {v9}, Laawz;->J()Laaxe;

    .line 281
    .line 282
    .line 283
    move-result-object v8

    .line 284
    check-cast v8, Labnq;

    .line 285
    .line 286
    invoke-static {v8}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 287
    .line 288
    .line 289
    invoke-virtual {v1}, Labnr;->b()V

    .line 290
    .line 291
    .line 292
    iget-object v1, v1, Labnr;->b:Laaxu;

    .line 293
    .line 294
    invoke-interface {v1, v8}, Laaxu;->add(Ljava/lang/Object;)Z

    .line 295
    .line 296
    .line 297
    invoke-virtual {v6}, Laawz;->O()V

    .line 298
    .line 299
    .line 300
    iget-object v1, v6, Laaxb;->b:Laaxe;

    .line 301
    .line 302
    check-cast v1, Ltwt;

    .line 303
    .line 304
    invoke-virtual {v7}, Laawz;->J()Laaxe;

    .line 305
    .line 306
    .line 307
    move-result-object v7

    .line 308
    check-cast v7, Labnr;

    .line 309
    .line 310
    invoke-static {v7}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 311
    .line 312
    .line 313
    iput-object v7, v1, Ltwt;->h:Labnr;

    .line 314
    .line 315
    iget v7, v1, Ltwt;->b:I

    .line 316
    .line 317
    or-int/lit8 v7, v7, 0x20

    .line 318
    .line 319
    iput v7, v1, Ltwt;->b:I

    .line 320
    .line 321
    invoke-virtual {v0, v6}, Laawz;->bX(Laaxb;)V

    .line 322
    .line 323
    .line 324
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 325
    .line 326
    .line 327
    move-result-object v0

    .line 328
    check-cast v0, Ltwu;

    .line 329
    .line 330
    const-string v1, "mozc_main_lm_mdd_data_file_group"

    .line 331
    .line 332
    invoke-static {v1, v0}, Lomk;->h(Ljava/lang/String;Laayi;)Lona;

    .line 333
    .line 334
    .line 335
    move-result-object v0

    .line 336
    sput-object v0, Likh;->i:Lona;

    .line 337
    .line 338
    const-string v0, "mozc_spell_checker_lm_mdd_data_file_group"

    .line 339
    .line 340
    sget-object v1, Ltwu;->a:Ltwu;

    .line 341
    .line 342
    invoke-static {v0, v1}, Lomk;->h(Ljava/lang/String;Laayi;)Lona;

    .line 343
    .line 344
    .line 345
    move-result-object v0

    .line 346
    sput-object v0, Likh;->j:Lona;

    .line 347
    .line 348
    const-string v0, "mozc_ngram_enable_nwp"

    .line 349
    .line 350
    const/4 v1, 0x0

    .line 351
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 352
    .line 353
    .line 354
    move-result-object v0

    .line 355
    sput-object v0, Likh;->k:Lomh;

    .line 356
    .line 357
    const-string v0, "mozc_ngram_nwp_max_tokens"

    .line 358
    .line 359
    const-wide/16 v6, 0x2

    .line 360
    .line 361
    invoke-static {v0, v6, v7}, Lomk;->c(Ljava/lang/String;J)Lomh;

    .line 362
    .line 363
    .line 364
    move-result-object v0

    .line 365
    sput-object v0, Likh;->l:Lomh;

    .line 366
    .line 367
    const-string v0, "mozc_nram_nwp_max_branches"

    .line 368
    .line 369
    const-wide/16 v8, 0xa

    .line 370
    .line 371
    invoke-static {v0, v8, v9}, Lomk;->c(Ljava/lang/String;J)Lomh;

    .line 372
    .line 373
    .line 374
    move-result-object v0

    .line 375
    sput-object v0, Likh;->m:Lomh;

    .line 376
    .line 377
    const-string v0, "mozc_ngram_nwp_num_results"

    .line 378
    .line 379
    const-wide/16 v8, 0x5

    .line 380
    .line 381
    invoke-static {v0, v8, v9}, Lomk;->c(Ljava/lang/String;J)Lomh;

    .line 382
    .line 383
    .line 384
    move-result-object v0

    .line 385
    sput-object v0, Likh;->n:Lomh;

    .line 386
    .line 387
    const-string v0, "mozc_ngram_nwp_singleton_chars"

    .line 388
    .line 389
    const-string v10, "\u3001\u3002\uff01\uff1f!?"

    .line 390
    .line 391
    invoke-static {v0, v10}, Lomk;->e(Ljava/lang/String;Ljava/lang/String;)Lomh;

    .line 392
    .line 393
    .line 394
    move-result-object v0

    .line 395
    sput-object v0, Likh;->o:Lomh;

    .line 396
    .line 397
    const-string v0, "mozc_ngram_nwp_wcost_adjustment"

    .line 398
    .line 399
    const-wide/16 v10, -0x3e8

    .line 400
    .line 401
    invoke-static {v0, v10, v11}, Lomk;->c(Ljava/lang/String;J)Lomh;

    .line 402
    .line 403
    .line 404
    move-result-object v0

    .line 405
    sput-object v0, Likh;->p:Lomh;

    .line 406
    .line 407
    const-string v0, "mozc_ngram_nwp_omit_particles"

    .line 408
    .line 409
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 410
    .line 411
    .line 412
    move-result-object v0

    .line 413
    sput-object v0, Likh;->q:Lomh;

    .line 414
    .line 415
    const-string v0, "mozc_neural_rescoring_mode_for_decoding"

    .line 416
    .line 417
    invoke-static {v0, v4, v5}, Lomk;->c(Ljava/lang/String;J)Lomh;

    .line 418
    .line 419
    .line 420
    move-result-object v0

    .line 421
    sput-object v0, Likh;->r:Lomh;

    .line 422
    .line 423
    const-string v0, "mozc_neural_rescoring_mode_for_nwp"

    .line 424
    .line 425
    invoke-static {v0, v4, v5}, Lomk;->c(Ljava/lang/String;J)Lomh;

    .line 426
    .line 427
    .line 428
    move-result-object v0

    .line 429
    sput-object v0, Likh;->s:Lomh;

    .line 430
    .line 431
    const-string v0, "mozc_neural_rescoring_num_targets_for_decoding"

    .line 432
    .line 433
    const-wide/16 v10, -0x1

    .line 434
    .line 435
    invoke-static {v0, v10, v11}, Lomk;->c(Ljava/lang/String;J)Lomh;

    .line 436
    .line 437
    .line 438
    move-result-object v0

    .line 439
    sput-object v0, Likh;->t:Lomh;

    .line 440
    .line 441
    const-string v0, "mozc_neural_rescoring_num_targets"

    .line 442
    .line 443
    invoke-static {v0, v4, v5}, Lomk;->c(Ljava/lang/String;J)Lomh;

    .line 444
    .line 445
    .line 446
    move-result-object v0

    .line 447
    sput-object v0, Likh;->u:Lomh;

    .line 448
    .line 449
    const-string v0, "mozc_neural_rescoring_interpolation_weight_for_decoding"

    .line 450
    .line 451
    invoke-static {v0, v2, v3}, Lomk;->b(Ljava/lang/String;D)Lomh;

    .line 452
    .line 453
    .line 454
    move-result-object v0

    .line 455
    sput-object v0, Likh;->v:Lomh;

    .line 456
    .line 457
    const-string v0, "mozc_neural_rescoring_interpolation_weight_for_nwp"

    .line 458
    .line 459
    invoke-static {v0, v2, v3}, Lomk;->b(Ljava/lang/String;D)Lomh;

    .line 460
    .line 461
    .line 462
    move-result-object v0

    .line 463
    sput-object v0, Likh;->w:Lomh;

    .line 464
    .line 465
    const-string v0, "mozc_neural_rescoring_fix_zero_query_dict_cost"

    .line 466
    .line 467
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 468
    .line 469
    .line 470
    move-result-object v0

    .line 471
    sput-object v0, Likh;->x:Lomh;

    .line 472
    .line 473
    const-string v0, "mozc_neural_rescoring_apply_softmax"

    .line 474
    .line 475
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 476
    .line 477
    .line 478
    move-result-object v0

    .line 479
    sput-object v0, Likh;->y:Lomh;

    .line 480
    .line 481
    const-string v0, "mozc_neural_rescoring_unk_penalty"

    .line 482
    .line 483
    invoke-static {v0, v2, v3}, Lomk;->b(Ljava/lang/String;D)Lomh;

    .line 484
    .line 485
    .line 486
    move-result-object v0

    .line 487
    sput-object v0, Likh;->z:Lomh;

    .line 488
    .line 489
    const-string v0, "mozc_neural_generation_max_num_tokens"

    .line 490
    .line 491
    invoke-static {v0, v4, v5}, Lomk;->c(Ljava/lang/String;J)Lomh;

    .line 492
    .line 493
    .line 494
    move-result-object v0

    .line 495
    sput-object v0, Likh;->A:Lomh;

    .line 496
    .line 497
    const-string v0, "mozc_neural_generation_num_beams"

    .line 498
    .line 499
    const-wide/16 v10, 0x1

    .line 500
    .line 501
    invoke-static {v0, v10, v11}, Lomk;->c(Ljava/lang/String;J)Lomh;

    .line 502
    .line 503
    .line 504
    move-result-object v0

    .line 505
    sput-object v0, Likh;->B:Lomh;

    .line 506
    .line 507
    const-string v0, "mozc_neural_generation_num_results"

    .line 508
    .line 509
    const-wide/16 v10, 0x3

    .line 510
    .line 511
    invoke-static {v0, v10, v11}, Lomk;->c(Ljava/lang/String;J)Lomh;

    .line 512
    .line 513
    .line 514
    move-result-object v0

    .line 515
    sput-object v0, Likh;->C:Lomh;

    .line 516
    .line 517
    const-string v0, "mozc_neural_generation_diversify_penalty"

    .line 518
    .line 519
    invoke-static {v0, v2, v3}, Lomk;->b(Ljava/lang/String;D)Lomh;

    .line 520
    .line 521
    .line 522
    move-result-object v0

    .line 523
    sput-object v0, Likh;->D:Lomh;

    .line 524
    .line 525
    const-string v0, "mozc_typing_correction_literal_on_top_length_score_max_diff"

    .line 526
    .line 527
    invoke-static {v0, v2, v3}, Lomk;->b(Ljava/lang/String;D)Lomh;

    .line 528
    .line 529
    .line 530
    move-result-object v0

    .line 531
    sput-object v0, Likh;->E:Lomh;

    .line 532
    .line 533
    const-string v0, "mozc_typing_correction_literal_on_top_length_decay"

    .line 534
    .line 535
    invoke-static {v0, v2, v3}, Lomk;->b(Ljava/lang/String;D)Lomh;

    .line 536
    .line 537
    .line 538
    move-result-object v0

    .line 539
    sput-object v0, Likh;->F:Lomh;

    .line 540
    .line 541
    const-string v0, "mozc_candidate_consistency_cost_max_diff"

    .line 542
    .line 543
    invoke-static {v0, v4, v5}, Lomk;->c(Ljava/lang/String;J)Lomh;

    .line 544
    .line 545
    .line 546
    move-result-object v0

    .line 547
    sput-object v0, Likh;->G:Lomh;

    .line 548
    .line 549
    const-string v0, "mozc_max_composition_event_to_process"

    .line 550
    .line 551
    invoke-static {v0, v6, v7}, Lomk;->c(Ljava/lang/String;J)Lomh;

    .line 552
    .line 553
    .line 554
    move-result-object v0

    .line 555
    sput-object v0, Likh;->H:Lomh;

    .line 556
    .line 557
    const-string v0, "mozc_kana_modifier_insensitive_corrections_top_score_max_diff"

    .line 558
    .line 559
    invoke-static {v0, v2, v3}, Lomk;->b(Ljava/lang/String;D)Lomh;

    .line 560
    .line 561
    .line 562
    move-result-object v0

    .line 563
    sput-object v0, Likh;->I:Lomh;

    .line 564
    .line 565
    const-string v0, "mozc_disable_kana_modifier_insensitive_dictionary_lookup"

    .line 566
    .line 567
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 568
    .line 569
    .line 570
    move-result-object v0

    .line 571
    sput-object v0, Likh;->J:Lomh;

    .line 572
    .line 573
    const-string v0, "mozc_typing_correction_min_key_length"

    .line 574
    .line 575
    invoke-static {v0, v4, v5}, Lomk;->c(Ljava/lang/String;J)Lomh;

    .line 576
    .line 577
    .line 578
    move-result-object v0

    .line 579
    sput-object v0, Likh;->K:Lomh;

    .line 580
    .line 581
    const-string v0, "mozc_typing_correction_result_reranker_mode"

    .line 582
    .line 583
    invoke-static {v0, v4, v5}, Lomk;->c(Ljava/lang/String;J)Lomh;

    .line 584
    .line 585
    .line 586
    move-result-object v0

    .line 587
    sput-object v0, Likh;->L:Lomh;

    .line 588
    .line 589
    const-string v0, "mozc_typing_correction_result_reranker_interpolation_weight"

    .line 590
    .line 591
    invoke-static {v0, v2, v3}, Lomk;->b(Ljava/lang/String;D)Lomh;

    .line 592
    .line 593
    .line 594
    move-result-object v0

    .line 595
    sput-object v0, Likh;->M:Lomh;

    .line 596
    .line 597
    const-string v0, "mozc_typing_correction_result_reranker_literal_on_top_weight"

    .line 598
    .line 599
    invoke-static {v0, v2, v3}, Lomk;->b(Ljava/lang/String;D)Lomh;

    .line 600
    .line 601
    .line 602
    move-result-object v0

    .line 603
    sput-object v0, Likh;->N:Lomh;

    .line 604
    .line 605
    const-string v0, "mozc_post_correction_max_context_size"

    .line 606
    .line 607
    invoke-static {v0, v4, v5}, Lomk;->c(Ljava/lang/String;J)Lomh;

    .line 608
    .line 609
    .line 610
    move-result-object v0

    .line 611
    sput-object v0, Likh;->O:Lomh;

    .line 612
    .line 613
    const-string v0, "mozc_post_correction_max_correction_size"

    .line 614
    .line 615
    invoke-static {v0, v4, v5}, Lomk;->c(Ljava/lang/String;J)Lomh;

    .line 616
    .line 617
    .line 618
    move-result-object v0

    .line 619
    sput-object v0, Likh;->P:Lomh;

    .line 620
    .line 621
    const-string v0, "mozc_post_correction_nbest_size"

    .line 622
    .line 623
    invoke-static {v0, v4, v5}, Lomk;->c(Ljava/lang/String;J)Lomh;

    .line 624
    .line 625
    .line 626
    move-result-object v0

    .line 627
    sput-object v0, Likh;->Q:Lomh;

    .line 628
    .line 629
    const-string v0, "mozc_user_history_prediction_max_char_coverage"

    .line 630
    .line 631
    invoke-static {v0, v4, v5}, Lomk;->c(Ljava/lang/String;J)Lomh;

    .line 632
    .line 633
    .line 634
    move-result-object v0

    .line 635
    sput-object v0, Likh;->R:Lomh;

    .line 636
    .line 637
    const-string v0, "mozc_katakana_promotion_offset"

    .line 638
    .line 639
    invoke-static {v0, v8, v9}, Lomk;->c(Ljava/lang/String;J)Lomh;

    .line 640
    .line 641
    .line 642
    move-result-object v0

    .line 643
    sput-object v0, Likh;->S:Lomh;

    .line 644
    .line 645
    const-string v0, "mozc_typing_correction_apply_user_history_size"

    .line 646
    .line 647
    invoke-static {v0, v4, v5}, Lomk;->c(Ljava/lang/String;J)Lomh;

    .line 648
    .line 649
    .line 650
    move-result-object v0

    .line 651
    sput-object v0, Likh;->T:Lomh;

    .line 652
    .line 653
    const-string v0, "mozc_disabled_supplemental_model_ids"

    .line 654
    .line 655
    invoke-static {v0, v4, v5}, Lomk;->c(Ljava/lang/String;J)Lomh;

    .line 656
    .line 657
    .line 658
    move-result-object v0

    .line 659
    sput-object v0, Likh;->U:Lomh;

    .line 660
    .line 661
    const-string v0, "mozc_handwriting_conversion_candidate_cost_offset"

    .line 662
    .line 663
    const-wide/16 v2, 0x269

    .line 664
    .line 665
    invoke-static {v0, v2, v3}, Lomk;->c(Ljava/lang/String;J)Lomh;

    .line 666
    .line 667
    .line 668
    move-result-object v0

    .line 669
    sput-object v0, Likh;->V:Lomh;

    .line 670
    .line 671
    const-string v0, "mozc_suffix_nwp_transition_cost_threshold"

    .line 672
    .line 673
    invoke-static {v0, v4, v5}, Lomk;->c(Ljava/lang/String;J)Lomh;

    .line 674
    .line 675
    .line 676
    move-result-object v0

    .line 677
    sput-object v0, Likh;->W:Lomh;

    .line 678
    .line 679
    const-string v0, "mozc_user_history_max_suggestion_trial"

    .line 680
    .line 681
    invoke-static {v0, v4, v5}, Lomk;->c(Ljava/lang/String;J)Lomh;

    .line 682
    .line 683
    .line 684
    move-result-object v0

    .line 685
    sput-object v0, Likh;->X:Lomh;

    .line 686
    .line 687
    const-string v0, "mozc_user_history_entry_lifetime_days"

    .line 688
    .line 689
    invoke-static {v0, v4, v5}, Lomk;->c(Ljava/lang/String;J)Lomh;

    .line 690
    .line 691
    .line 692
    move-result-object v0

    .line 693
    sput-object v0, Likh;->Y:Lomh;

    .line 694
    .line 695
    const-string v0, "mozc_user_history_cache_store_size"

    .line 696
    .line 697
    invoke-static {v0, v4, v5}, Lomk;->c(Ljava/lang/String;J)Lomh;

    .line 698
    .line 699
    .line 700
    move-result-object v0

    .line 701
    sput-object v0, Likh;->Z:Lomh;

    .line 702
    .line 703
    const-string v0, "mozc_fst_decoder_mode"

    .line 704
    .line 705
    invoke-static {v0, v4, v5}, Lomk;->c(Ljava/lang/String;J)Lomh;

    .line 706
    .line 707
    .line 708
    move-result-object v0

    .line 709
    sput-object v0, Likh;->aa:Lomh;

    .line 710
    .line 711
    const-string v0, "mozc_fst_decoder_penalty"

    .line 712
    .line 713
    invoke-static {v0, v4, v5}, Lomk;->c(Ljava/lang/String;J)Lomh;

    .line 714
    .line 715
    .line 716
    move-result-object v0

    .line 717
    sput-object v0, Likh;->ab:Lomh;

    .line 718
    .line 719
    const-string v0, "mozc_fst_decoder_nwp_penalty"

    .line 720
    .line 721
    invoke-static {v0, v4, v5}, Lomk;->c(Ljava/lang/String;J)Lomh;

    .line 722
    .line 723
    .line 724
    move-result-object v0

    .line 725
    sput-object v0, Likh;->ac:Lomh;

    .line 726
    .line 727
    const-string v0, "mozc_enable_search_query_suggestion_learning"

    .line 728
    .line 729
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 730
    .line 731
    .line 732
    move-result-object v0

    .line 733
    sput-object v0, Likh;->ad:Lomh;

    .line 734
    .line 735
    const-string v0, "mozc_partial_candidate_cost_penalty"

    .line 736
    .line 737
    const-wide/16 v2, 0x1388

    .line 738
    .line 739
    invoke-static {v0, v2, v3}, Lomk;->c(Ljava/lang/String;J)Lomh;

    .line 740
    .line 741
    .line 742
    move-result-object v0

    .line 743
    sput-object v0, Likh;->ae:Lomh;

    .line 744
    .line 745
    const-string v0, "mozc_user_history_partial_prefix_wcost"

    .line 746
    .line 747
    const-wide/16 v2, 0x7d0

    .line 748
    .line 749
    invoke-static {v0, v2, v3}, Lomk;->c(Ljava/lang/String;J)Lomh;

    .line 750
    .line 751
    .line 752
    move-result-object v0

    .line 753
    sput-object v0, Likh;->af:Lomh;

    .line 754
    .line 755
    const-string v0, "mozc_user_history_partial_weak_prefix_wcost"

    .line 756
    .line 757
    invoke-static {v0, v4, v5}, Lomk;->c(Ljava/lang/String;J)Lomh;

    .line 758
    .line 759
    .line 760
    move-result-object v0

    .line 761
    sput-object v0, Likh;->ag:Lomh;

    .line 762
    .line 763
    const-string v0, "mozc_disable_legacy_rewriter_mode"

    .line 764
    .line 765
    invoke-static {v0, v4, v5}, Lomk;->c(Ljava/lang/String;J)Lomh;

    .line 766
    .line 767
    .line 768
    move-result-object v0

    .line 769
    sput-object v0, Likh;->ah:Lomh;

    .line 770
    .line 771
    const-string v0, "mozc_disable_legacy_rewriter_in_all_conversion_mode"

    .line 772
    .line 773
    invoke-static {v0, v4, v5}, Lomk;->c(Ljava/lang/String;J)Lomh;

    .line 774
    .line 775
    .line 776
    move-result-object v0

    .line 777
    sput-object v0, Likh;->ai:Lomh;

    .line 778
    .line 779
    const-string v0, "mozc_fix_edited_before_commit_reset"

    .line 780
    .line 781
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 782
    .line 783
    .line 784
    move-result-object v0

    .line 785
    sput-object v0, Likh;->aj:Lomh;

    .line 786
    .line 787
    const-string v0, "mozc_particle_omission_transition_cost_bonus"

    .line 788
    .line 789
    const-wide/16 v2, 0x3e8

    .line 790
    .line 791
    invoke-static {v0, v2, v3}, Lomk;->c(Ljava/lang/String;J)Lomh;

    .line 792
    .line 793
    .line 794
    move-result-object v0

    .line 795
    sput-object v0, Likh;->ak:Lomh;

    .line 796
    .line 797
    const-string v0, "mozc_suppress_realtime_conversion_with_converter"

    .line 798
    .line 799
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 800
    .line 801
    .line 802
    move-result-object v0

    .line 803
    sput-object v0, Likh;->al:Lomh;

    .line 804
    .line 805
    const-string v0, "mozc_enable_compound_noun_partial_match"

    .line 806
    .line 807
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 808
    .line 809
    .line 810
    move-result-object v0

    .line 811
    sput-object v0, Likh;->am:Lomh;

    .line 812
    .line 813
    const-string v0, "mozc_enable_multi_segment_candidate"

    .line 814
    .line 815
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 816
    .line 817
    .line 818
    move-result-object v0

    .line 819
    sput-object v0, Likh;->an:Lomh;

    .line 820
    .line 821
    const-string v0, "mozc_enable_weekday_zero_query_prediction"

    .line 822
    .line 823
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 824
    .line 825
    .line 826
    move-result-object v0

    .line 827
    sput-object v0, Likh;->ao:Lomh;

    .line 828
    .line 829
    const-string v0, "mozc_disable_user_segment_history_rewriter_mode"

    .line 830
    .line 831
    invoke-static {v0, v4, v5}, Lomk;->c(Ljava/lang/String;J)Lomh;

    .line 832
    .line 833
    .line 834
    move-result-object v0

    .line 835
    sput-object v0, Likh;->ap:Lomh;

    .line 836
    .line 837
    return-void
.end method
