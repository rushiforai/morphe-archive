.class public final Lgjf;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final A:Lomh;

.field public static final B:Lomh;

.field public static final C:Lomh;

.field public static final D:Lomh;

.field public static final a:Lomh;

.field public static final b:Lomh;

.field public static final c:Lomh;

.field public static final d:Lrfi;

.field public static final e:Lomh;

.field public static final f:Lomh;

.field public static final g:Lomh;

.field public static final h:Lomh;

.field public static final i:Lomh;

.field public static final j:Lomh;

.field public static final k:Lomh;

.field static final l:Lomh;

.field public static final m:Lomh;

.field public static final n:Lomh;

.field public static final o:Lomh;

.field public static final p:Lomh;

.field static final q:Lomh;

.field public static final r:Lomh;

.field public static final s:Lomh;

.field public static final t:Lomh;

.field public static final u:Lomh;

.field public static final v:Lona;

.field public static final w:Lomh;

.field public static final x:Lomh;

.field public static final y:Lomh;

.field public static final z:Lomh;


# direct methods
.method static constructor <clinit>()V
    .locals 6

    .line 1
    const-string v0, "enable_handle_emoji_for_expression_candidates"

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 5
    .line 6
    .line 7
    move-result-object v0

    .line 8
    sput-object v0, Lgjf;->a:Lomh;

    .line 9
    .line 10
    const-string v0, "enable_emoji_variant_mapping_for_emoji_candidates"

    .line 11
    .line 12
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 13
    .line 14
    .line 15
    move-result-object v0

    .line 16
    sput-object v0, Lgjf;->b:Lomh;

    .line 17
    .line 18
    const-string v0, "show_emoji_variant_candidate_allowlist"

    .line 19
    .line 20
    const-string v2, "\ud83d\udc43,\ud83d\udc42,\ud83e\uddbb,\ud83e\uddb6,\ud83e\uddb5,\ud83d\udcaa,\ud83d\udc4f,\ud83d\udc4d,\ud83d\udc4e,\ud83e\udef6,\ud83d\ude4c,\ud83d\udc50,\ud83e\udd32,\ud83e\udd1d,\ud83e\udd1c,\ud83e\udd1b,\u270a,\ud83d\udc4a,\ud83e\udef3,\ud83e\udef4,\ud83e\udef1,\ud83e\udef2,\ud83e\udef8,\ud83e\udef7,\ud83d\udc4b,\ud83e\udd1a,\ud83d\udd90\ufe0f,\u270b,\ud83d\udd96,\ud83e\udd1f,\ud83e\udd18,\u270c\ufe0f,\ud83e\udd1e,\ud83e\udef0,\ud83e\udd19,\ud83e\udd0c,\ud83e\udd0f,\ud83d\udc4c,\ud83e\udef5,\ud83d\udc49,\ud83d\udc48,\u261d\ufe0f,\ud83d\udc46,\ud83d\udc47,\ud83d\udd95,\u270d\ufe0f,\ud83e\udd33,\ud83d\ude4f,\ud83d\udc85"

    .line 21
    .line 22
    invoke-static {v0, v2}, Lomk;->e(Ljava/lang/String;Ljava/lang/String;)Lomh;

    .line 23
    .line 24
    .line 25
    move-result-object v0

    .line 26
    sput-object v0, Lgjf;->c:Lomh;

    .line 27
    .line 28
    invoke-static {v0}, Lrfi;->a(Lomh;)Lrfi;

    .line 29
    .line 30
    .line 31
    move-result-object v0

    .line 32
    sput-object v0, Lgjf;->d:Lrfi;

    .line 33
    .line 34
    const-string v0, "enable_semantic_emoji"

    .line 35
    .line 36
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 37
    .line 38
    .line 39
    move-result-object v0

    .line 40
    sput-object v0, Lgjf;->e:Lomh;

    .line 41
    .line 42
    const-string v0, "enable_handle_expression_moment_standard_emoji_kitchen"

    .line 43
    .line 44
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 45
    .line 46
    .line 47
    move-result-object v0

    .line 48
    sput-object v0, Lgjf;->f:Lomh;

    .line 49
    .line 50
    const-string v0, "show_emoji_kitchen_mix_in_expression_moment"

    .line 51
    .line 52
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 53
    .line 54
    .line 55
    move-result-object v0

    .line 56
    sput-object v0, Lgjf;->g:Lomh;

    .line 57
    .line 58
    const-string v0, "show_contextual_emoji_kitchen_in_expression_moment"

    .line 59
    .line 60
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 61
    .line 62
    .line 63
    move-result-object v0

    .line 64
    sput-object v0, Lgjf;->h:Lomh;

    .line 65
    .line 66
    const-string v0, "show_animated_emoji_in_expression_moment"

    .line 67
    .line 68
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 69
    .line 70
    .line 71
    move-result-object v0

    .line 72
    sput-object v0, Lgjf;->i:Lomh;

    .line 73
    .line 74
    const-string v0, "tenor_max_sentence_word_num"

    .line 75
    .line 76
    const-wide/16 v2, 0x5

    .line 77
    .line 78
    invoke-static {v0, v2, v3}, Lomk;->c(Ljava/lang/String;J)Lomh;

    .line 79
    .line 80
    .line 81
    move-result-object v0

    .line 82
    sput-object v0, Lgjf;->j:Lomh;

    .line 83
    .line 84
    const-string v0, "semantic_emoji_max_sentence_word_num"

    .line 85
    .line 86
    const-wide/16 v2, 0x8

    .line 87
    .line 88
    invoke-static {v0, v2, v3}, Lomk;->c(Ljava/lang/String;J)Lomh;

    .line 89
    .line 90
    .line 91
    move-result-object v0

    .line 92
    sput-object v0, Lgjf;->k:Lomh;

    .line 93
    .line 94
    const-string v0, "enable_handle_emoticon_for_expression_candidates"

    .line 95
    .line 96
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 97
    .line 98
    .line 99
    move-result-object v0

    .line 100
    sput-object v0, Lgjf;->l:Lomh;

    .line 101
    .line 102
    const-string v0, "enable_emoji_group_candidate_ui"

    .line 103
    .line 104
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 105
    .line 106
    .line 107
    move-result-object v0

    .line 108
    sput-object v0, Lgjf;->m:Lomh;

    .line 109
    .line 110
    const-string v0, "emoji_group_candidate_max_size"

    .line 111
    .line 112
    const-wide/16 v2, 0x4

    .line 113
    .line 114
    invoke-static {v0, v2, v3}, Lomk;->c(Ljava/lang/String;J)Lomh;

    .line 115
    .line 116
    .line 117
    move-result-object v0

    .line 118
    sput-object v0, Lgjf;->n:Lomh;

    .line 119
    .line 120
    const-string v0, "multi_candidate_max_size"

    .line 121
    .line 122
    invoke-static {v0, v2, v3}, Lomk;->c(Ljava/lang/String;J)Lomh;

    .line 123
    .line 124
    .line 125
    move-result-object v0

    .line 126
    sput-object v0, Lgjf;->o:Lomh;

    .line 127
    .line 128
    const-string v0, "higher_ranked_emoji_candidates_at_end"

    .line 129
    .line 130
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 131
    .line 132
    .line 133
    move-result-object v0

    .line 134
    sput-object v0, Lgjf;->p:Lomh;

    .line 135
    .line 136
    const-string v0, "enable_expression_candidates_debug_toast"

    .line 137
    .line 138
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 139
    .line 140
    .line 141
    move-result-object v0

    .line 142
    sput-object v0, Lgjf;->q:Lomh;

    .line 143
    .line 144
    const-string v0, "enable_expression_moment_language_tags"

    .line 145
    .line 146
    const-string v2, "-"

    .line 147
    .line 148
    invoke-static {v0, v2}, Lomk;->e(Ljava/lang/String;Ljava/lang/String;)Lomh;

    .line 149
    .line 150
    .line 151
    move-result-object v0

    .line 152
    sput-object v0, Lgjf;->r:Lomh;

    .line 153
    .line 154
    const-string v0, "enable_expression_moment_push_up_animation"

    .line 155
    .line 156
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 157
    .line 158
    .line 159
    move-result-object v0

    .line 160
    sput-object v0, Lgjf;->s:Lomh;

    .line 161
    .line 162
    const-string v0, "enable_expression_moment_push_up_animation_close_extension_early"

    .line 163
    .line 164
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 165
    .line 166
    .line 167
    move-result-object v0

    .line 168
    sput-object v0, Lgjf;->t:Lomh;

    .line 169
    .line 170
    const-string v0, "enable_expression_moment_proactive_emoji_kitchen_language_tags"

    .line 171
    .line 172
    invoke-static {v0, v2}, Lomk;->e(Ljava/lang/String;Ljava/lang/String;)Lomh;

    .line 173
    .line 174
    .line 175
    move-result-object v0

    .line 176
    sput-object v0, Lgjf;->u:Lomh;

    .line 177
    .line 178
    sget-object v0, Lgkg;->a:Lgkg;

    .line 179
    .line 180
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 181
    .line 182
    .line 183
    move-result-object v0

    .line 184
    sget-object v2, Lgki;->a:Lgki;

    .line 185
    .line 186
    invoke-virtual {v2}, Laaxe;->n()Laawz;

    .line 187
    .line 188
    .line 189
    move-result-object v2

    .line 190
    sget-object v3, Lgkh;->e:Lgkh;

    .line 191
    .line 192
    invoke-virtual {v2}, Laawz;->O()V

    .line 193
    .line 194
    .line 195
    iget-object v4, v2, Laawz;->b:Laaxe;

    .line 196
    .line 197
    check-cast v4, Lgki;

    .line 198
    .line 199
    iget v3, v3, Lgkh;->p:I

    .line 200
    .line 201
    iput v3, v4, Lgki;->c:I

    .line 202
    .line 203
    iget v3, v4, Lgki;->b:I

    .line 204
    .line 205
    or-int/lit8 v3, v3, 0x1

    .line 206
    .line 207
    iput v3, v4, Lgki;->b:I

    .line 208
    .line 209
    invoke-virtual {v2}, Laawz;->O()V

    .line 210
    .line 211
    .line 212
    iget-object v3, v2, Laawz;->b:Laaxe;

    .line 213
    .line 214
    check-cast v3, Lgki;

    .line 215
    .line 216
    iget v4, v3, Lgki;->b:I

    .line 217
    .line 218
    or-int/lit8 v4, v4, 0x2

    .line 219
    .line 220
    iput v4, v3, Lgki;->b:I

    .line 221
    .line 222
    const/16 v4, 0x14

    .line 223
    .line 224
    iput v4, v3, Lgki;->d:I

    .line 225
    .line 226
    invoke-virtual {v0, v2}, Laawz;->bR(Laawz;)V

    .line 227
    .line 228
    .line 229
    sget-object v2, Lgki;->a:Lgki;

    .line 230
    .line 231
    invoke-virtual {v2}, Laaxe;->n()Laawz;

    .line 232
    .line 233
    .line 234
    move-result-object v2

    .line 235
    sget-object v3, Lgkh;->h:Lgkh;

    .line 236
    .line 237
    invoke-virtual {v2}, Laawz;->O()V

    .line 238
    .line 239
    .line 240
    iget-object v5, v2, Laawz;->b:Laaxe;

    .line 241
    .line 242
    check-cast v5, Lgki;

    .line 243
    .line 244
    iget v3, v3, Lgkh;->p:I

    .line 245
    .line 246
    iput v3, v5, Lgki;->c:I

    .line 247
    .line 248
    iget v3, v5, Lgki;->b:I

    .line 249
    .line 250
    or-int/lit8 v3, v3, 0x1

    .line 251
    .line 252
    iput v3, v5, Lgki;->b:I

    .line 253
    .line 254
    invoke-virtual {v2}, Laawz;->O()V

    .line 255
    .line 256
    .line 257
    iget-object v3, v2, Laawz;->b:Laaxe;

    .line 258
    .line 259
    check-cast v3, Lgki;

    .line 260
    .line 261
    iget v5, v3, Lgki;->b:I

    .line 262
    .line 263
    or-int/lit8 v5, v5, 0x2

    .line 264
    .line 265
    iput v5, v3, Lgki;->b:I

    .line 266
    .line 267
    iput v4, v3, Lgki;->d:I

    .line 268
    .line 269
    invoke-virtual {v0, v2}, Laawz;->bR(Laawz;)V

    .line 270
    .line 271
    .line 272
    sget-object v2, Lgki;->a:Lgki;

    .line 273
    .line 274
    invoke-virtual {v2}, Laaxe;->n()Laawz;

    .line 275
    .line 276
    .line 277
    move-result-object v2

    .line 278
    sget-object v3, Lgkh;->b:Lgkh;

    .line 279
    .line 280
    invoke-virtual {v2}, Laawz;->O()V

    .line 281
    .line 282
    .line 283
    iget-object v5, v2, Laawz;->b:Laaxe;

    .line 284
    .line 285
    check-cast v5, Lgki;

    .line 286
    .line 287
    iget v3, v3, Lgkh;->p:I

    .line 288
    .line 289
    iput v3, v5, Lgki;->c:I

    .line 290
    .line 291
    iget v3, v5, Lgki;->b:I

    .line 292
    .line 293
    or-int/lit8 v3, v3, 0x1

    .line 294
    .line 295
    iput v3, v5, Lgki;->b:I

    .line 296
    .line 297
    invoke-virtual {v2}, Laawz;->O()V

    .line 298
    .line 299
    .line 300
    iget-object v3, v2, Laawz;->b:Laaxe;

    .line 301
    .line 302
    check-cast v3, Lgki;

    .line 303
    .line 304
    iget v5, v3, Lgki;->b:I

    .line 305
    .line 306
    or-int/lit8 v5, v5, 0x2

    .line 307
    .line 308
    iput v5, v3, Lgki;->b:I

    .line 309
    .line 310
    iput v4, v3, Lgki;->d:I

    .line 311
    .line 312
    invoke-virtual {v0, v2}, Laawz;->bR(Laawz;)V

    .line 313
    .line 314
    .line 315
    sget-object v2, Lgki;->a:Lgki;

    .line 316
    .line 317
    invoke-virtual {v2}, Laaxe;->n()Laawz;

    .line 318
    .line 319
    .line 320
    move-result-object v2

    .line 321
    sget-object v3, Lgkh;->f:Lgkh;

    .line 322
    .line 323
    invoke-virtual {v2}, Laawz;->O()V

    .line 324
    .line 325
    .line 326
    iget-object v5, v2, Laawz;->b:Laaxe;

    .line 327
    .line 328
    check-cast v5, Lgki;

    .line 329
    .line 330
    iget v3, v3, Lgkh;->p:I

    .line 331
    .line 332
    iput v3, v5, Lgki;->c:I

    .line 333
    .line 334
    iget v3, v5, Lgki;->b:I

    .line 335
    .line 336
    or-int/lit8 v3, v3, 0x1

    .line 337
    .line 338
    iput v3, v5, Lgki;->b:I

    .line 339
    .line 340
    invoke-virtual {v2}, Laawz;->O()V

    .line 341
    .line 342
    .line 343
    iget-object v3, v2, Laawz;->b:Laaxe;

    .line 344
    .line 345
    check-cast v3, Lgki;

    .line 346
    .line 347
    iget v5, v3, Lgki;->b:I

    .line 348
    .line 349
    or-int/lit8 v5, v5, 0x2

    .line 350
    .line 351
    iput v5, v3, Lgki;->b:I

    .line 352
    .line 353
    iput v4, v3, Lgki;->d:I

    .line 354
    .line 355
    invoke-virtual {v0, v2}, Laawz;->bR(Laawz;)V

    .line 356
    .line 357
    .line 358
    sget-object v2, Lgki;->a:Lgki;

    .line 359
    .line 360
    invoke-virtual {v2}, Laaxe;->n()Laawz;

    .line 361
    .line 362
    .line 363
    move-result-object v2

    .line 364
    sget-object v3, Lgkh;->d:Lgkh;

    .line 365
    .line 366
    invoke-virtual {v2}, Laawz;->O()V

    .line 367
    .line 368
    .line 369
    iget-object v5, v2, Laawz;->b:Laaxe;

    .line 370
    .line 371
    check-cast v5, Lgki;

    .line 372
    .line 373
    iget v3, v3, Lgkh;->p:I

    .line 374
    .line 375
    iput v3, v5, Lgki;->c:I

    .line 376
    .line 377
    iget v3, v5, Lgki;->b:I

    .line 378
    .line 379
    or-int/lit8 v3, v3, 0x1

    .line 380
    .line 381
    iput v3, v5, Lgki;->b:I

    .line 382
    .line 383
    invoke-virtual {v2}, Laawz;->O()V

    .line 384
    .line 385
    .line 386
    iget-object v3, v2, Laawz;->b:Laaxe;

    .line 387
    .line 388
    check-cast v3, Lgki;

    .line 389
    .line 390
    iget v5, v3, Lgki;->b:I

    .line 391
    .line 392
    or-int/lit8 v5, v5, 0x2

    .line 393
    .line 394
    iput v5, v3, Lgki;->b:I

    .line 395
    .line 396
    iput v4, v3, Lgki;->d:I

    .line 397
    .line 398
    invoke-virtual {v0, v2}, Laawz;->bR(Laawz;)V

    .line 399
    .line 400
    .line 401
    sget-object v2, Lgki;->a:Lgki;

    .line 402
    .line 403
    invoke-virtual {v2}, Laaxe;->n()Laawz;

    .line 404
    .line 405
    .line 406
    move-result-object v2

    .line 407
    sget-object v3, Lgkh;->c:Lgkh;

    .line 408
    .line 409
    invoke-virtual {v2}, Laawz;->O()V

    .line 410
    .line 411
    .line 412
    iget-object v5, v2, Laawz;->b:Laaxe;

    .line 413
    .line 414
    check-cast v5, Lgki;

    .line 415
    .line 416
    iget v3, v3, Lgkh;->p:I

    .line 417
    .line 418
    iput v3, v5, Lgki;->c:I

    .line 419
    .line 420
    iget v3, v5, Lgki;->b:I

    .line 421
    .line 422
    or-int/lit8 v3, v3, 0x1

    .line 423
    .line 424
    iput v3, v5, Lgki;->b:I

    .line 425
    .line 426
    invoke-virtual {v2}, Laawz;->O()V

    .line 427
    .line 428
    .line 429
    iget-object v3, v2, Laawz;->b:Laaxe;

    .line 430
    .line 431
    check-cast v3, Lgki;

    .line 432
    .line 433
    iget v5, v3, Lgki;->b:I

    .line 434
    .line 435
    or-int/lit8 v5, v5, 0x2

    .line 436
    .line 437
    iput v5, v3, Lgki;->b:I

    .line 438
    .line 439
    iput v4, v3, Lgki;->d:I

    .line 440
    .line 441
    invoke-virtual {v0, v2}, Laawz;->bR(Laawz;)V

    .line 442
    .line 443
    .line 444
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 445
    .line 446
    .line 447
    move-result-object v0

    .line 448
    check-cast v0, Lgkg;

    .line 449
    .line 450
    const-string v2, "expression_moment_image_supplier_order"

    .line 451
    .line 452
    invoke-static {v2, v0}, Lomk;->h(Ljava/lang/String;Laayi;)Lona;

    .line 453
    .line 454
    .line 455
    move-result-object v0

    .line 456
    sput-object v0, Lgjf;->v:Lona;

    .line 457
    .line 458
    const-string v0, "expression_moment_proactive_emoji_kitchen_max_count"

    .line 459
    .line 460
    const-wide/16 v2, 0x14

    .line 461
    .line 462
    invoke-static {v0, v2, v3}, Lomk;->c(Ljava/lang/String;J)Lomh;

    .line 463
    .line 464
    .line 465
    move-result-object v0

    .line 466
    sput-object v0, Lgjf;->w:Lomh;

    .line 467
    .line 468
    const-string v0, "image_content_types_to_clear_text_after_shares"

    .line 469
    .line 470
    const-string v2, ""

    .line 471
    .line 472
    invoke-static {v0, v2}, Lomk;->e(Ljava/lang/String;Ljava/lang/String;)Lomh;

    .line 473
    .line 474
    .line 475
    move-result-object v0

    .line 476
    sput-object v0, Lgjf;->x:Lomh;

    .line 477
    .line 478
    const-string v0, "package_names_not_to_clear_text_after_image_shares"

    .line 479
    .line 480
    const-string v2, "com.google.android.gm"

    .line 481
    .line 482
    invoke-static {v0, v2}, Lomk;->e(Ljava/lang/String;Ljava/lang/String;)Lomh;

    .line 483
    .line 484
    .line 485
    move-result-object v0

    .line 486
    sput-object v0, Lgjf;->y:Lomh;

    .line 487
    .line 488
    const-string v0, "enable_emoji_for_dynamic_art_template_candidate"

    .line 489
    .line 490
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 491
    .line 492
    .line 493
    move-result-object v0

    .line 494
    sput-object v0, Lgjf;->z:Lomh;

    .line 495
    .line 496
    const-string v0, "enable_future_expression_candidates_debug_toast"

    .line 497
    .line 498
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 499
    .line 500
    .line 501
    move-result-object v0

    .line 502
    sput-object v0, Lgjf;->A:Lomh;

    .line 503
    .line 504
    const-string v0, "enable_add_punctuation_into_dynamic_art_sticker"

    .line 505
    .line 506
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 507
    .line 508
    .line 509
    move-result-object v0

    .line 510
    sput-object v0, Lgjf;->B:Lomh;

    .line 511
    .line 512
    const-string v0, "enable_add_punctuation_into_prod_dynamic_art_sticker"

    .line 513
    .line 514
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 515
    .line 516
    .line 517
    move-result-object v0

    .line 518
    sput-object v0, Lgjf;->C:Lomh;

    .line 519
    .line 520
    const-string v0, "expression_moment_status_animation_type"

    .line 521
    .line 522
    const-wide/16 v1, 0x0

    .line 523
    .line 524
    invoke-static {v0, v1, v2}, Lomk;->c(Ljava/lang/String;J)Lomh;

    .line 525
    .line 526
    .line 527
    move-result-object v0

    .line 528
    sput-object v0, Lgjf;->D:Lomh;

    .line 529
    .line 530
    return-void
.end method
