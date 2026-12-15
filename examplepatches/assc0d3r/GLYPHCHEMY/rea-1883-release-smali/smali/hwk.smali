.class public final Lhwk;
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

.field public static final b:Lomh;

.field public static final c:Lomh;

.field public static final d:Lomh;

.field public static final e:Lomh;

.field public static final f:Lona;

.field public static final g:Lomh;

.field public static final h:Lomh;

.field public static final i:Lomh;

.field public static final j:Lomh;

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

.field public static final y:Lona;

.field public static final z:Lomh;


# direct methods
.method static constructor <clinit>()V
    .locals 12

    .line 1
    const-string v0, "writing_helper"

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
    sput-object v0, Lhwk;->a:Lomh;

    .line 9
    .line 10
    const-string v0, "writing_helper_supported_language_tags"

    .line 11
    .line 12
    const-string v2, "en-US"

    .line 13
    .line 14
    invoke-static {v0, v2}, Lomk;->e(Ljava/lang/String;Ljava/lang/String;)Lomh;

    .line 15
    .line 16
    .line 17
    move-result-object v0

    .line 18
    sput-object v0, Lhwk;->b:Lomh;

    .line 19
    .line 20
    const-string v0, "config_proofread"

    .line 21
    .line 22
    const/4 v2, 0x1

    .line 23
    invoke-static {v0, v2}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 24
    .line 25
    .line 26
    move-result-object v0

    .line 27
    sput-object v0, Lhwk;->c:Lomh;

    .line 28
    .line 29
    const-string v0, "proofread_supported_apps"

    .line 30
    .line 31
    const-string v3, "-com.google.android.gm,-com.google.android.apps.docs*,-com.android.chrome,-com.google.android.googlequicksearchbox,-com.google.android.apps.nexuslauncher,-com.android.vending,-com.openai.chatgpt,-com.microsoft.office.*,-cn.wps.moffice_eng"

    .line 32
    .line 33
    invoke-static {v0, v3}, Lomk;->e(Ljava/lang/String;Ljava/lang/String;)Lomh;

    .line 34
    .line 35
    .line 36
    move-result-object v0

    .line 37
    sput-object v0, Lhwk;->d:Lomh;

    .line 38
    .line 39
    const-string v0, "enable_jarvis_thumb_down_feedback_flow"

    .line 40
    .line 41
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 42
    .line 43
    .line 44
    move-result-object v0

    .line 45
    sput-object v0, Lhwk;->e:Lomh;

    .line 46
    .line 47
    sget-object v0, Lrbr;->a:Lrbr;

    .line 48
    .line 49
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 50
    .line 51
    .line 52
    move-result-object v0

    .line 53
    invoke-virtual {v0}, Laawz;->O()V

    .line 54
    .line 55
    .line 56
    iget-object v3, v0, Laawz;->b:Laaxe;

    .line 57
    .line 58
    check-cast v3, Lrbr;

    .line 59
    .line 60
    iget v4, v3, Lrbr;->b:I

    .line 61
    .line 62
    const/4 v5, 0x2

    .line 63
    or-int/2addr v4, v5

    .line 64
    iput v4, v3, Lrbr;->b:I

    .line 65
    .line 66
    iput-boolean v2, v3, Lrbr;->d:Z

    .line 67
    .line 68
    invoke-virtual {v0}, Laawz;->O()V

    .line 69
    .line 70
    .line 71
    iget-object v3, v0, Laawz;->b:Laaxe;

    .line 72
    .line 73
    check-cast v3, Lrbr;

    .line 74
    .line 75
    iget v4, v3, Lrbr;->b:I

    .line 76
    .line 77
    or-int/lit8 v4, v4, 0x4

    .line 78
    .line 79
    iput v4, v3, Lrbr;->b:I

    .line 80
    .line 81
    iput-boolean v2, v3, Lrbr;->e:Z

    .line 82
    .line 83
    sget-object v3, Lrbs;->a:Lrbs;

    .line 84
    .line 85
    invoke-virtual {v3}, Laaxe;->n()Laawz;

    .line 86
    .line 87
    .line 88
    move-result-object v3

    .line 89
    const v4, 0x3e4ccccd    # 0.2f

    .line 90
    .line 91
    .line 92
    invoke-virtual {v3, v5, v4}, Laawz;->aD(IF)V

    .line 93
    .line 94
    .line 95
    const/4 v4, 0x3

    .line 96
    const/high16 v6, 0x3e800000    # 0.25f

    .line 97
    .line 98
    invoke-virtual {v3, v4, v6}, Laawz;->aD(IF)V

    .line 99
    .line 100
    .line 101
    invoke-virtual {v3}, Laawz;->O()V

    .line 102
    .line 103
    .line 104
    iget-object v4, v3, Laawz;->b:Laaxe;

    .line 105
    .line 106
    check-cast v4, Lrbs;

    .line 107
    .line 108
    iget v6, v4, Lrbs;->b:I

    .line 109
    .line 110
    or-int/2addr v6, v2

    .line 111
    iput v6, v4, Lrbs;->b:I

    .line 112
    .line 113
    const v6, 0x3e99999a    # 0.3f

    .line 114
    .line 115
    .line 116
    iput v6, v4, Lrbs;->d:F

    .line 117
    .line 118
    invoke-virtual {v0}, Laawz;->O()V

    .line 119
    .line 120
    .line 121
    iget-object v4, v0, Laawz;->b:Laaxe;

    .line 122
    .line 123
    check-cast v4, Lrbr;

    .line 124
    .line 125
    invoke-virtual {v3}, Laawz;->J()Laaxe;

    .line 126
    .line 127
    .line 128
    move-result-object v3

    .line 129
    check-cast v3, Lrbs;

    .line 130
    .line 131
    invoke-static {v3}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 132
    .line 133
    .line 134
    iput-object v3, v4, Lrbr;->c:Lrbs;

    .line 135
    .line 136
    iget v3, v4, Lrbr;->b:I

    .line 137
    .line 138
    or-int/2addr v3, v2

    .line 139
    iput v3, v4, Lrbr;->b:I

    .line 140
    .line 141
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 142
    .line 143
    .line 144
    move-result-object v0

    .line 145
    check-cast v0, Lrbr;

    .line 146
    .line 147
    const-string v3, "proofread_trigger_config"

    .line 148
    .line 149
    invoke-static {v3, v0}, Lomk;->h(Ljava/lang/String;Laayi;)Lona;

    .line 150
    .line 151
    .line 152
    move-result-object v0

    .line 153
    sput-object v0, Lhwk;->f:Lona;

    .line 154
    .line 155
    const-string v0, "writing_helper_mask_bad_word"

    .line 156
    .line 157
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 158
    .line 159
    .line 160
    move-result-object v0

    .line 161
    sput-object v0, Lhwk;->g:Lomh;

    .line 162
    .line 163
    const-string v0, "writing_helper_enable_access_point_animation"

    .line 164
    .line 165
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 166
    .line 167
    .line 168
    move-result-object v0

    .line 169
    sput-object v0, Lhwk;->h:Lomh;

    .line 170
    .line 171
    const-string v0, "truncate_text_after_cursor_in_gmail"

    .line 172
    .line 173
    invoke-static {v0, v2}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 174
    .line 175
    .line 176
    move-result-object v0

    .line 177
    sput-object v0, Lhwk;->i:Lomh;

    .line 178
    .line 179
    const-string v0, "truncate_text_after_cursor_in_gmail_if_no_content_before_cursor"

    .line 180
    .line 181
    invoke-static {v0, v2}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 182
    .line 183
    .line 184
    move-result-object v0

    .line 185
    sput-object v0, Lhwk;->j:Lomh;

    .line 186
    .line 187
    const-string v0, "writing_helper_on_selected_text"

    .line 188
    .line 189
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 190
    .line 191
    .line 192
    move-result-object v0

    .line 193
    sput-object v0, Lhwk;->k:Lomh;

    .line 194
    .line 195
    const-string v0, "writing_helper_enable_text_stylization_internal"

    .line 196
    .line 197
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 198
    .line 199
    .line 200
    move-result-object v0

    .line 201
    sput-object v0, Lhwk;->l:Lomh;

    .line 202
    .line 203
    const-string v0, "writing_helper_enable_partial_selection_on_long_input"

    .line 204
    .line 205
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 206
    .line 207
    .line 208
    move-result-object v0

    .line 209
    sput-object v0, Lhwk;->m:Lomh;

    .line 210
    .line 211
    const-string v0, "writing_helper_input_words_limit"

    .line 212
    .line 213
    const-wide/16 v3, 0xc8

    .line 214
    .line 215
    invoke-static {v0, v3, v4}, Lomk;->c(Ljava/lang/String;J)Lomh;

    .line 216
    .line 217
    .line 218
    move-result-object v0

    .line 219
    sput-object v0, Lhwk;->n:Lomh;

    .line 220
    .line 221
    const-string v0, "writing_helper_input_words_limit_for_on_device_proofread"

    .line 222
    .line 223
    const-wide/16 v7, 0x32

    .line 224
    .line 225
    invoke-static {v0, v7, v8}, Lomk;->c(Ljava/lang/String;J)Lomh;

    .line 226
    .line 227
    .line 228
    move-result-object v0

    .line 229
    sput-object v0, Lhwk;->o:Lomh;

    .line 230
    .line 231
    const-string v0, "writing_helper_input_words_limit_v2"

    .line 232
    .line 233
    invoke-static {v0, v3, v4}, Lomk;->c(Ljava/lang/String;J)Lomh;

    .line 234
    .line 235
    .line 236
    move-result-object v0

    .line 237
    sput-object v0, Lhwk;->p:Lomh;

    .line 238
    .line 239
    const-string v0, "writing_helper_input_words_limit_to_chars_multiplier"

    .line 240
    .line 241
    const-wide/16 v3, 0x14

    .line 242
    .line 243
    invoke-static {v0, v3, v4}, Lomk;->c(Ljava/lang/String;J)Lomh;

    .line 244
    .line 245
    .line 246
    move-result-object v0

    .line 247
    sput-object v0, Lhwk;->q:Lomh;

    .line 248
    .line 249
    const-string v0, "writing_helper_enable_proofread_lock"

    .line 250
    .line 251
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 252
    .line 253
    .line 254
    move-result-object v0

    .line 255
    sput-object v0, Lhwk;->r:Lomh;

    .line 256
    .line 257
    const-string v0, "writing_helper_not_clear_info_on_chip_hidden"

    .line 258
    .line 259
    invoke-static {v0, v2}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 260
    .line 261
    .line 262
    move-result-object v0

    .line 263
    sput-object v0, Lhwk;->s:Lomh;

    .line 264
    .line 265
    sget-object v0, Lrbw;->a:Lomh;

    .line 266
    .line 267
    sput-object v0, Lhwk;->t:Lomh;

    .line 268
    .line 269
    const-string v0, "writing_tools_enable_stable_entrance"

    .line 270
    .line 271
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 272
    .line 273
    .line 274
    move-result-object v0

    .line 275
    sput-object v0, Lhwk;->u:Lomh;

    .line 276
    .line 277
    const-string v0, "enable_writing_tools_log_with_proofread"

    .line 278
    .line 279
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 280
    .line 281
    .line 282
    move-result-object v0

    .line 283
    sput-object v0, Lhwk;->v:Lomh;

    .line 284
    .line 285
    const-string v0, "enable_writing_tools_replace_button"

    .line 286
    .line 287
    invoke-static {v0, v2}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 288
    .line 289
    .line 290
    move-result-object v0

    .line 291
    sput-object v0, Lhwk;->w:Lomh;

    .line 292
    .line 293
    const-string v0, "writing_tools_language_similarity_threshold"

    .line 294
    .line 295
    const-wide v3, 0x3fc999999999999aL    # 0.2

    .line 296
    .line 297
    .line 298
    .line 299
    .line 300
    invoke-static {v0, v3, v4}, Lomk;->b(Ljava/lang/String;D)Lomh;

    .line 301
    .line 302
    .line 303
    move-result-object v0

    .line 304
    sput-object v0, Lhwk;->x:Lomh;

    .line 305
    .line 306
    sget-object v0, Lhwr;->a:Lhwr;

    .line 307
    .line 308
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 309
    .line 310
    .line 311
    move-result-object v0

    .line 312
    sget-object v3, Lhwo;->a:Lhwo;

    .line 313
    .line 314
    invoke-virtual {v3}, Laaxe;->n()Laawz;

    .line 315
    .line 316
    .line 317
    move-result-object v3

    .line 318
    invoke-virtual {v3}, Laawz;->O()V

    .line 319
    .line 320
    .line 321
    iget-object v4, v3, Laawz;->b:Laaxe;

    .line 322
    .line 323
    check-cast v4, Lhwo;

    .line 324
    .line 325
    iput v2, v4, Lhwo;->c:I

    .line 326
    .line 327
    iget v9, v4, Lhwo;->b:I

    .line 328
    .line 329
    or-int/2addr v9, v2

    .line 330
    iput v9, v4, Lhwo;->b:I

    .line 331
    .line 332
    invoke-virtual {v3}, Laawz;->O()V

    .line 333
    .line 334
    .line 335
    iget-object v4, v3, Laawz;->b:Laaxe;

    .line 336
    .line 337
    check-cast v4, Lhwo;

    .line 338
    .line 339
    iget v9, v4, Lhwo;->b:I

    .line 340
    .line 341
    or-int/2addr v9, v5

    .line 342
    iput v9, v4, Lhwo;->b:I

    .line 343
    .line 344
    const v9, 0x3dcccccd    # 0.1f

    .line 345
    .line 346
    .line 347
    iput v9, v4, Lhwo;->d:F

    .line 348
    .line 349
    invoke-virtual {v0, v3}, Laawz;->bS(Laawz;)V

    .line 350
    .line 351
    .line 352
    sget-object v3, Lhwo;->a:Lhwo;

    .line 353
    .line 354
    invoke-virtual {v3}, Laaxe;->n()Laawz;

    .line 355
    .line 356
    .line 357
    move-result-object v3

    .line 358
    invoke-virtual {v3}, Laawz;->O()V

    .line 359
    .line 360
    .line 361
    iget-object v4, v3, Laawz;->b:Laaxe;

    .line 362
    .line 363
    check-cast v4, Lhwo;

    .line 364
    .line 365
    const/4 v9, 0x6

    .line 366
    iput v9, v4, Lhwo;->c:I

    .line 367
    .line 368
    iget v9, v4, Lhwo;->b:I

    .line 369
    .line 370
    or-int/2addr v9, v2

    .line 371
    iput v9, v4, Lhwo;->b:I

    .line 372
    .line 373
    invoke-virtual {v3}, Laawz;->O()V

    .line 374
    .line 375
    .line 376
    iget-object v4, v3, Laawz;->b:Laaxe;

    .line 377
    .line 378
    check-cast v4, Lhwo;

    .line 379
    .line 380
    iget v9, v4, Lhwo;->b:I

    .line 381
    .line 382
    or-int/2addr v9, v5

    .line 383
    iput v9, v4, Lhwo;->b:I

    .line 384
    .line 385
    iput v6, v4, Lhwo;->d:F

    .line 386
    .line 387
    invoke-virtual {v0, v3}, Laawz;->bS(Laawz;)V

    .line 388
    .line 389
    .line 390
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 391
    .line 392
    .line 393
    move-result-object v0

    .line 394
    check-cast v0, Lhwr;

    .line 395
    .line 396
    const-string v3, "writing_tools_similarity_filter_settings"

    .line 397
    .line 398
    invoke-static {v3, v0}, Lomk;->h(Ljava/lang/String;Laayi;)Lona;

    .line 399
    .line 400
    .line 401
    move-result-object v0

    .line 402
    sput-object v0, Lhwk;->y:Lona;

    .line 403
    .line 404
    const-string v0, "writing_tools_min_length_change"

    .line 405
    .line 406
    const-wide/16 v3, 0x3

    .line 407
    .line 408
    invoke-static {v0, v3, v4}, Lomk;->c(Ljava/lang/String;J)Lomh;

    .line 409
    .line 410
    .line 411
    move-result-object v0

    .line 412
    sput-object v0, Lhwk;->z:Lomh;

    .line 413
    .line 414
    const-string v0, "writing_tools_tooltip_timeout_millis"

    .line 415
    .line 416
    const-wide/32 v5, 0xea60

    .line 417
    .line 418
    .line 419
    invoke-static {v0, v5, v6}, Lomk;->c(Ljava/lang/String;J)Lomh;

    .line 420
    .line 421
    .line 422
    move-result-object v0

    .line 423
    sput-object v0, Lhwk;->A:Lomh;

    .line 424
    .line 425
    const-string v0, "writing_tools_enable_streaming_ui"

    .line 426
    .line 427
    invoke-static {v0, v2}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 428
    .line 429
    .line 430
    move-result-object v0

    .line 431
    sput-object v0, Lhwk;->B:Lomh;

    .line 432
    .line 433
    const-string v0, "enable_writing_tools_thumb_up_and_down"

    .line 434
    .line 435
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 436
    .line 437
    .line 438
    move-result-object v0

    .line 439
    sput-object v0, Lhwk;->C:Lomh;

    .line 440
    .line 441
    sget-object v0, Loum;->a:Lomh;

    .line 442
    .line 443
    sput-object v0, Lhwk;->D:Lomh;

    .line 444
    .line 445
    const-string v0, "enable_writing_tools_suggest_style"

    .line 446
    .line 447
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 448
    .line 449
    .line 450
    move-result-object v0

    .line 451
    sput-object v0, Lhwk;->E:Lomh;

    .line 452
    .line 453
    const-string v0, "enable_writing_tools_my_style"

    .line 454
    .line 455
    invoke-static {v0, v2}, Lomk;->m(Ljava/lang/String;Z)Lomh;

    .line 456
    .line 457
    .line 458
    move-result-object v0

    .line 459
    sput-object v0, Lhwk;->F:Lomh;

    .line 460
    .line 461
    const-string v0, "enable_writing_tools_my_style_plus"

    .line 462
    .line 463
    invoke-static {v0, v2}, Lomk;->m(Ljava/lang/String;Z)Lomh;

    .line 464
    .line 465
    .line 466
    move-result-object v0

    .line 467
    sput-object v0, Lhwk;->G:Lomh;

    .line 468
    .line 469
    const-string v0, "enable_writing_tools_my_style_plus_without_screen_context"

    .line 470
    .line 471
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 472
    .line 473
    .line 474
    move-result-object v0

    .line 475
    sput-object v0, Lhwk;->H:Lomh;

    .line 476
    .line 477
    sget-object v0, Lovu;->e:Lovu;

    .line 478
    .line 479
    iget v0, v0, Lovu;->p:I

    .line 480
    .line 481
    const-string v9, "writing_tools_default_style"

    .line 482
    .line 483
    int-to-long v10, v0

    .line 484
    invoke-static {v9, v10, v11}, Lomk;->c(Ljava/lang/String;J)Lomh;

    .line 485
    .line 486
    .line 487
    move-result-object v0

    .line 488
    sput-object v0, Lhwk;->I:Lomh;

    .line 489
    .line 490
    const-string v0, "writing_tools_suggest_style_hardcoded_instruction"

    .line 491
    .line 492
    const-string v9, "Rewrite the original draft to make it more polished and effective given the context available. If the original draft is likely a shorthand or abbreviation, expand it to a contextually-appropriate full message."

    .line 493
    .line 494
    invoke-static {v0, v9}, Lomk;->e(Ljava/lang/String;Ljava/lang/String;)Lomh;

    .line 495
    .line 496
    .line 497
    move-result-object v0

    .line 498
    sput-object v0, Lhwk;->J:Lomh;

    .line 499
    .line 500
    const-string v0, "writing_tools_my_style_hardcoded_instruction"

    .line 501
    .line 502
    const-string v9, "Rewrite the original draft to make it more polished and effective given the context available. Expand it to a contextually-appropriate full message if it\'s not a complete sentence. Output a personal draft that still sounds like me, keep the slang/abbreviations/emojis used in the original draft unless they are inappropriate in the context."

    .line 503
    .line 504
    invoke-static {v0, v9}, Lomk;->e(Ljava/lang/String;Ljava/lang/String;)Lomh;

    .line 505
    .line 506
    .line 507
    move-result-object v0

    .line 508
    sput-object v0, Lhwk;->K:Lomh;

    .line 509
    .line 510
    const-string v0, "writing_tools_my_style_plus_hardcoded_instruction"

    .line 511
    .line 512
    invoke-static {v0, v9}, Lomk;->e(Ljava/lang/String;Ljava/lang/String;)Lomh;

    .line 513
    .line 514
    .line 515
    move-result-object v0

    .line 516
    sput-object v0, Lhwk;->L:Lomh;

    .line 517
    .line 518
    const-string v0, "enable_writing_tools_for_minors"

    .line 519
    .line 520
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 521
    .line 522
    .line 523
    move-result-object v0

    .line 524
    sput-object v0, Lhwk;->M:Lomh;

    .line 525
    .line 526
    const-string v0, "writing_tools_force_p13n_opt_in_for_debug"

    .line 527
    .line 528
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 529
    .line 530
    .line 531
    move-result-object v0

    .line 532
    sput-object v0, Lhwk;->N:Lomh;

    .line 533
    .line 534
    const-string v0, "writing_tools_p13n_hide_on_empty_conversation_id"

    .line 535
    .line 536
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 537
    .line 538
    .line 539
    move-result-object v0

    .line 540
    sput-object v0, Lhwk;->O:Lomh;

    .line 541
    .line 542
    const-string v0, "writing_tools_p13n_app_allowlist"

    .line 543
    .line 544
    const-string v9, "-"

    .line 545
    .line 546
    invoke-static {v0, v9}, Lomk;->e(Ljava/lang/String;Ljava/lang/String;)Lomh;

    .line 547
    .line 548
    .line 549
    move-result-object v0

    .line 550
    sput-object v0, Lhwk;->P:Lomh;

    .line 551
    .line 552
    const-string v0, "writing_tools_cooperative_mode_idle_time_secs"

    .line 553
    .line 554
    invoke-static {v0, v3, v4}, Lomk;->c(Ljava/lang/String;J)Lomh;

    .line 555
    .line 556
    .line 557
    move-result-object v0

    .line 558
    sput-object v0, Lhwk;->Q:Lomh;

    .line 559
    .line 560
    const-string v0, "writing_tools_cooperative_mode_min_words_to_show_access_point"

    .line 561
    .line 562
    invoke-static {v0, v3, v4}, Lomk;->c(Ljava/lang/String;J)Lomh;

    .line 563
    .line 564
    .line 565
    move-result-object v0

    .line 566
    sput-object v0, Lhwk;->R:Lomh;

    .line 567
    .line 568
    const-string v0, "writing_tools_extend_emoji_suggestion"

    .line 569
    .line 570
    invoke-static {v0, v3, v4}, Lomk;->c(Ljava/lang/String;J)Lomh;

    .line 571
    .line 572
    .line 573
    move-result-object v0

    .line 574
    sput-object v0, Lhwk;->S:Lomh;

    .line 575
    .line 576
    const-string v0, "writing_tools_strip_repeated_response"

    .line 577
    .line 578
    invoke-static {v0, v2}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 579
    .line 580
    .line 581
    move-result-object v0

    .line 582
    sput-object v0, Lhwk;->T:Lomh;

    .line 583
    .line 584
    const-string v0, "writing_tools_cooperative_mode_min_shown_times_before_triggering_tooltip"

    .line 585
    .line 586
    const-wide/16 v3, 0x1e

    .line 587
    .line 588
    invoke-static {v0, v3, v4}, Lomk;->c(Ljava/lang/String;J)Lomh;

    .line 589
    .line 590
    .line 591
    move-result-object v0

    .line 592
    sput-object v0, Lhwk;->U:Lomh;

    .line 593
    .line 594
    const-string v0, "writing_tools_cooperative_mode_min_shown_cumulative_time_before_triggering_tooltip_secs"

    .line 595
    .line 596
    const-wide/16 v3, 0x4650

    .line 597
    .line 598
    invoke-static {v0, v3, v4}, Lomk;->c(Ljava/lang/String;J)Lomh;

    .line 599
    .line 600
    .line 601
    move-result-object v0

    .line 602
    sput-object v0, Lhwk;->V:Lomh;

    .line 603
    .line 604
    const-string v0, "writing_tools_cooperative_mode_tooltip_timeout_millis"

    .line 605
    .line 606
    invoke-static {v0, v5, v6}, Lomk;->c(Ljava/lang/String;J)Lomh;

    .line 607
    .line 608
    .line 609
    move-result-object v0

    .line 610
    sput-object v0, Lhwk;->W:Lomh;

    .line 611
    .line 612
    const-string v0, "enable_writing_tools_cooperative_mode_ja"

    .line 613
    .line 614
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 615
    .line 616
    .line 617
    move-result-object v0

    .line 618
    sput-object v0, Lhwk;->X:Lomh;

    .line 619
    .line 620
    const-string v0, "writing_tools_cooperative_mode_min_characters_for_ja"

    .line 621
    .line 622
    const-wide/16 v3, 0x5

    .line 623
    .line 624
    invoke-static {v0, v3, v4}, Lomk;->c(Ljava/lang/String;J)Lomh;

    .line 625
    .line 626
    .line 627
    move-result-object v0

    .line 628
    sput-object v0, Lhwk;->Y:Lomh;

    .line 629
    .line 630
    const-string v0, "writing_tools_disable_cooperative_mode_if_unused_days"

    .line 631
    .line 632
    const-wide/16 v5, 0x0

    .line 633
    .line 634
    invoke-static {v0, v5, v6}, Lomk;->c(Ljava/lang/String;J)Lomh;

    .line 635
    .line 636
    .line 637
    move-result-object v0

    .line 638
    sput-object v0, Lhwk;->Z:Lomh;

    .line 639
    .line 640
    const-string v0, "writing_tools_disable_cooperative_mode_if_additional_icon_remains_unused_days"

    .line 641
    .line 642
    invoke-static {v0, v5, v6}, Lomk;->c(Ljava/lang/String;J)Lomh;

    .line 643
    .line 644
    .line 645
    move-result-object v0

    .line 646
    sput-object v0, Lhwk;->aa:Lomh;

    .line 647
    .line 648
    const-string v0, "enable_writing_tools_scroll_hint_anim"

    .line 649
    .line 650
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 651
    .line 652
    .line 653
    move-result-object v0

    .line 654
    sput-object v0, Lhwk;->ab:Lomh;

    .line 655
    .line 656
    const-string v0, "enable_writing_tools_replace_button_fade_in_anim"

    .line 657
    .line 658
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 659
    .line 660
    .line 661
    move-result-object v0

    .line 662
    sput-object v0, Lhwk;->ac:Lomh;

    .line 663
    .line 664
    const-string v0, "enable_writing_tools_expand_label_animation_on_top_bar"

    .line 665
    .line 666
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 667
    .line 668
    .line 669
    move-result-object v0

    .line 670
    sput-object v0, Lhwk;->ad:Lomh;

    .line 671
    .line 672
    const-string v0, "writing_tools_hint_underlay_alpha"

    .line 673
    .line 674
    const-wide/16 v5, 0x99

    .line 675
    .line 676
    invoke-static {v0, v5, v6}, Lomk;->c(Ljava/lang/String;J)Lomh;

    .line 677
    .line 678
    .line 679
    move-result-object v0

    .line 680
    sput-object v0, Lhwk;->ae:Lomh;

    .line 681
    .line 682
    const-string v0, "writing_tools_hint_overlay_alpha"

    .line 683
    .line 684
    const-wide/16 v5, 0xff

    .line 685
    .line 686
    invoke-static {v0, v5, v6}, Lomk;->c(Ljava/lang/String;J)Lomh;

    .line 687
    .line 688
    .line 689
    move-result-object v0

    .line 690
    sput-object v0, Lhwk;->af:Lomh;

    .line 691
    .line 692
    const-string v0, "enable_writing_tools_decoration_anim"

    .line 693
    .line 694
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 695
    .line 696
    .line 697
    move-result-object v0

    .line 698
    sput-object v0, Lhwk;->ag:Lomh;

    .line 699
    .line 700
    const-string v0, "disable_writing_tools_item_move_animation"

    .line 701
    .line 702
    invoke-static {v0, v2}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 703
    .line 704
    .line 705
    move-result-object v0

    .line 706
    sput-object v0, Lhwk;->ah:Lomh;

    .line 707
    .line 708
    const-string v0, "enable_writing_tools_style_views_fade_in_anim"

    .line 709
    .line 710
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 711
    .line 712
    .line 713
    move-result-object v0

    .line 714
    sput-object v0, Lhwk;->ai:Lomh;

    .line 715
    .line 716
    const-string v0, "enable_writing_tools_item_view_expand_anim"

    .line 717
    .line 718
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 719
    .line 720
    .line 721
    move-result-object v0

    .line 722
    sput-object v0, Lhwk;->aj:Lomh;

    .line 723
    .line 724
    const-string v0, "enable_writing_tools_style_view_select_anim"

    .line 725
    .line 726
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 727
    .line 728
    .line 729
    move-result-object v0

    .line 730
    sput-object v0, Lhwk;->ak:Lomh;

    .line 731
    .line 732
    const-string v0, "writing_tools_max_user_prompts_count"

    .line 733
    .line 734
    invoke-static {v0, v7, v8}, Lomk;->c(Ljava/lang/String;J)Lomh;

    .line 735
    .line 736
    .line 737
    move-result-object v0

    .line 738
    sput-object v0, Lhwk;->al:Lomh;

    .line 739
    .line 740
    const-string v0, "writing_tools_gi_motion"

    .line 741
    .line 742
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 743
    .line 744
    .line 745
    move-result-object v0

    .line 746
    sput-object v0, Lhwk;->am:Lomh;

    .line 747
    .line 748
    const-string v0, "writing_tools_v2_motion"

    .line 749
    .line 750
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 751
    .line 752
    .line 753
    move-result-object v0

    .line 754
    sput-object v0, Lhwk;->an:Lomh;

    .line 755
    .line 756
    const-string v0, "writing_tools_draft_save_minutes"

    .line 757
    .line 758
    invoke-static {v0, v3, v4}, Lomk;->c(Ljava/lang/String;J)Lomh;

    .line 759
    .line 760
    .line 761
    move-result-object v0

    .line 762
    sput-object v0, Lhwk;->ao:Lomh;

    .line 763
    .line 764
    return-void
.end method

.method public static a(Z)Z
    .locals 2

    .line 1
    sget-object v0, Lhwk;->D:Lomh;

    .line 2
    .line 3
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, Ljava/lang/Boolean;

    .line 8
    .line 9
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 10
    .line 11
    .line 12
    move-result v0

    .line 13
    const/4 v1, 0x0

    .line 14
    if-eqz v0, :cond_1

    .line 15
    .line 16
    const/4 v0, 0x1

    .line 17
    if-eqz p0, :cond_0

    .line 18
    .line 19
    sget-object p0, Lpvn;->m:Lomh;

    .line 20
    .line 21
    invoke-interface {p0}, Lomh;->g()Ljava/lang/Object;

    .line 22
    .line 23
    .line 24
    move-result-object p0

    .line 25
    check-cast p0, Ljava/lang/Boolean;

    .line 26
    .line 27
    invoke-virtual {p0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 28
    .line 29
    .line 30
    move-result p0

    .line 31
    if-eqz p0, :cond_1

    .line 32
    .line 33
    :cond_0
    move v1, v0

    .line 34
    :cond_1
    return v1
.end method
