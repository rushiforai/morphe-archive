.class public final Loou;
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

.field public static final aA:Lomh;

.field public static final aB:Lomh;

.field public static final aC:Lomh;

.field public static final aD:Lomh;

.field public static final aE:Lomh;

.field public static final aF:Lomh;

.field public static final aG:Lomh;

.field public static final aH:Lomh;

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

.field public static final ap:Lomd;

.field public static final aq:Lomh;

.field public static final ar:Lomh;

.field public static final as:Lomh;

.field public static final at:Lomh;

.field public static final au:Lomh;

.field public static final av:Lomh;

.field public static final aw:Lomh;

.field public static final ax:Lomh;

.field public static final ay:Lomh;

.field public static final az:Lomh;

.field public static final b:Lomh;

.field public static final c:Lomh;

.field public static final d:Lomh;

.field public static final e:Lomh;

.field public static final f:Lomh;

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

.field public static final y:Lomh;

.field public static final z:Lomh;


# direct methods
.method static constructor <clinit>()V
    .locals 15

    .line 1
    const-string v0, "free_cursor"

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
    sput-object v0, Loou;->a:Lomh;

    .line 9
    .line 10
    const-string v0, "free_cursor_dynamic_threshold_enabled"

    .line 11
    .line 12
    const/4 v2, 0x1

    .line 13
    invoke-static {v0, v2}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 14
    .line 15
    .line 16
    move-result-object v0

    .line 17
    sput-object v0, Loou;->b:Lomh;

    .line 18
    .line 19
    const-string v0, "free_cursor_start_threshold_decay_millisec"

    .line 20
    .line 21
    const-wide/16 v3, 0x28a

    .line 22
    .line 23
    invoke-static {v0, v3, v4}, Lomk;->c(Ljava/lang/String;J)Lomh;

    .line 24
    .line 25
    .line 26
    move-result-object v0

    .line 27
    sput-object v0, Loou;->c:Lomh;

    .line 28
    .line 29
    const-string v0, "free_cursor_tap_sequence_term_millisec"

    .line 30
    .line 31
    const-wide/16 v3, 0x1f4

    .line 32
    .line 33
    invoke-static {v0, v3, v4}, Lomk;->c(Ljava/lang/String;J)Lomh;

    .line 34
    .line 35
    .line 36
    move-result-object v0

    .line 37
    sput-object v0, Loou;->d:Lomh;

    .line 38
    .line 39
    const-string v0, "free_cursor_horizontal_distance_mm_for_first_step"

    .line 40
    .line 41
    const-wide/high16 v3, 0x3ff8000000000000L    # 1.5

    .line 42
    .line 43
    invoke-static {v0, v3, v4}, Lomk;->b(Ljava/lang/String;D)Lomh;

    .line 44
    .line 45
    .line 46
    move-result-object v0

    .line 47
    sput-object v0, Loou;->e:Lomh;

    .line 48
    .line 49
    const-string v0, "free_cursor_horizontal_distance_mm_per_step"

    .line 50
    .line 51
    const-wide v5, 0x4003333333333333L    # 2.4

    .line 52
    .line 53
    .line 54
    .line 55
    .line 56
    invoke-static {v0, v5, v6}, Lomk;->b(Ljava/lang/String;D)Lomh;

    .line 57
    .line 58
    .line 59
    move-result-object v0

    .line 60
    sput-object v0, Loou;->f:Lomh;

    .line 61
    .line 62
    const-string v0, "free_cursor_vertical_distance_mm_for_first_step"

    .line 63
    .line 64
    const-wide/high16 v5, 0x4008000000000000L    # 3.0

    .line 65
    .line 66
    invoke-static {v0, v5, v6}, Lomk;->b(Ljava/lang/String;D)Lomh;

    .line 67
    .line 68
    .line 69
    move-result-object v0

    .line 70
    sput-object v0, Loou;->g:Lomh;

    .line 71
    .line 72
    const-string v0, "free_cursor_suppress_accelerate_first_vertical_step"

    .line 73
    .line 74
    invoke-static {v0, v2}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 75
    .line 76
    .line 77
    move-result-object v0

    .line 78
    sput-object v0, Loou;->h:Lomh;

    .line 79
    .line 80
    const-string v0, "free_cursor_vertical_distance_mm_per_step"

    .line 81
    .line 82
    const-wide v7, 0x3ffccccccccccccdL    # 1.8

    .line 83
    .line 84
    .line 85
    .line 86
    .line 87
    invoke-static {v0, v7, v8}, Lomk;->b(Ljava/lang/String;D)Lomh;

    .line 88
    .line 89
    .line 90
    move-result-object v0

    .line 91
    sput-object v0, Loou;->i:Lomh;

    .line 92
    .line 93
    const-string v0, "free_cursor_vertical_move_throttle_ratio_on_slow_move"

    .line 94
    .line 95
    const-wide/16 v7, 0x3

    .line 96
    .line 97
    invoke-static {v0, v7, v8}, Lomk;->c(Ljava/lang/String;J)Lomh;

    .line 98
    .line 99
    .line 100
    move-result-object v0

    .line 101
    sput-object v0, Loou;->j:Lomh;

    .line 102
    .line 103
    const-string v0, "free_cursor_enter_magnification_speed_mm_per_sec"

    .line 104
    .line 105
    const-wide/high16 v9, 0x4037000000000000L    # 23.0

    .line 106
    .line 107
    invoke-static {v0, v9, v10}, Lomk;->b(Ljava/lang/String;D)Lomh;

    .line 108
    .line 109
    .line 110
    move-result-object v0

    .line 111
    sput-object v0, Loou;->k:Lomh;

    .line 112
    .line 113
    const-string v0, "free_cursor_slow_move_detection_millisec"

    .line 114
    .line 115
    const-wide/16 v9, 0x50

    .line 116
    .line 117
    invoke-static {v0, v9, v10}, Lomk;->c(Ljava/lang/String;J)Lomh;

    .line 118
    .line 119
    .line 120
    move-result-object v0

    .line 121
    sput-object v0, Loou;->l:Lomh;

    .line 122
    .line 123
    const-string v0, "free_cursor_exit_magnification_speed_mm_per_sec"

    .line 124
    .line 125
    const-wide v11, 0x4052c00000000000L    # 75.0

    .line 126
    .line 127
    .line 128
    .line 129
    .line 130
    invoke-static {v0, v11, v12}, Lomk;->b(Ljava/lang/String;D)Lomh;

    .line 131
    .line 132
    .line 133
    move-result-object v0

    .line 134
    sput-object v0, Loou;->m:Lomh;

    .line 135
    .line 136
    const-string v0, "free_cursor_slow_move_exit_consecutive_events"

    .line 137
    .line 138
    const-wide/16 v11, 0x4

    .line 139
    .line 140
    invoke-static {v0, v11, v12}, Lomk;->c(Ljava/lang/String;J)Lomh;

    .line 141
    .line 142
    .line 143
    move-result-object v0

    .line 144
    sput-object v0, Loou;->n:Lomh;

    .line 145
    .line 146
    const-string v0, "free_cursor_slow_move_min_dwell_millisec"

    .line 147
    .line 148
    const-wide/16 v11, 0x190

    .line 149
    .line 150
    invoke-static {v0, v11, v12}, Lomk;->c(Ljava/lang/String;J)Lomh;

    .line 151
    .line 152
    .line 153
    move-result-object v0

    .line 154
    sput-object v0, Loou;->o:Lomh;

    .line 155
    .line 156
    const-string v0, "free_cursor_1x_speed_threshold_dp_per_sec"

    .line 157
    .line 158
    const-wide v11, 0x4036b33333333333L    # 22.7

    .line 159
    .line 160
    .line 161
    .line 162
    .line 163
    invoke-static {v0, v11, v12}, Lomk;->b(Ljava/lang/String;D)Lomh;

    .line 164
    .line 165
    .line 166
    move-result-object v0

    .line 167
    sput-object v0, Loou;->p:Lomh;

    .line 168
    .line 169
    const-string v0, "free_cursor_advanced_max_speed_threshold_dp_per_sec"

    .line 170
    .line 171
    const-wide v11, 0x4046b33333333333L    # 45.4

    .line 172
    .line 173
    .line 174
    .line 175
    .line 176
    invoke-static {v0, v11, v12}, Lomk;->b(Ljava/lang/String;D)Lomh;

    .line 177
    .line 178
    .line 179
    move-result-object v0

    .line 180
    sput-object v0, Loou;->q:Lomh;

    .line 181
    .line 182
    const-string v0, "free_cursor_advanced_max_speed_factor"

    .line 183
    .line 184
    invoke-static {v0, v5, v6}, Lomk;->b(Ljava/lang/String;D)Lomh;

    .line 185
    .line 186
    .line 187
    move-result-object v0

    .line 188
    sput-object v0, Loou;->r:Lomh;

    .line 189
    .line 190
    const-string v0, "free_cursor_advanced_acceleration_curve_exponent"

    .line 191
    .line 192
    invoke-static {v0, v3, v4}, Lomk;->b(Ljava/lang/String;D)Lomh;

    .line 193
    .line 194
    .line 195
    move-result-object v0

    .line 196
    sput-object v0, Loou;->s:Lomh;

    .line 197
    .line 198
    const-string v0, "free_cursor_advanced_foldable_max_speed_factor"

    .line 199
    .line 200
    const-wide/high16 v3, 0x4010000000000000L    # 4.0

    .line 201
    .line 202
    invoke-static {v0, v3, v4}, Lomk;->b(Ljava/lang/String;D)Lomh;

    .line 203
    .line 204
    .line 205
    move-result-object v0

    .line 206
    sput-object v0, Loou;->t:Lomh;

    .line 207
    .line 208
    const-string v0, "free_cursor_advanced_tablet_max_speed_factor"

    .line 209
    .line 210
    const-wide/high16 v11, 0x4014000000000000L    # 5.0

    .line 211
    .line 212
    invoke-static {v0, v11, v12}, Lomk;->b(Ljava/lang/String;D)Lomh;

    .line 213
    .line 214
    .line 215
    move-result-object v0

    .line 216
    sput-object v0, Loou;->u:Lomh;

    .line 217
    .line 218
    const-string v0, "free_cursor_screen_edge_area_thickness_mm"

    .line 219
    .line 220
    const-wide/high16 v13, 0x4020000000000000L    # 8.0

    .line 221
    .line 222
    invoke-static {v0, v13, v14}, Lomk;->b(Ljava/lang/String;D)Lomh;

    .line 223
    .line 224
    .line 225
    move-result-object v0

    .line 226
    sput-object v0, Loou;->v:Lomh;

    .line 227
    .line 228
    const-string v0, "free_cursor_screen_edge_repeat_vertical_millisec"

    .line 229
    .line 230
    const-wide/16 v11, 0x3c

    .line 231
    .line 232
    invoke-static {v0, v11, v12}, Lomk;->c(Ljava/lang/String;J)Lomh;

    .line 233
    .line 234
    .line 235
    move-result-object v0

    .line 236
    sput-object v0, Loou;->w:Lomh;

    .line 237
    .line 238
    const-string v0, "free_cursor_screen_edge_repeat_horizontal_millisec"

    .line 239
    .line 240
    const-wide/16 v11, 0x32

    .line 241
    .line 242
    invoke-static {v0, v11, v12}, Lomk;->c(Ljava/lang/String;J)Lomh;

    .line 243
    .line 244
    .line 245
    move-result-object v0

    .line 246
    sput-object v0, Loou;->x:Lomh;

    .line 247
    .line 248
    const-string v0, "free_cursor_edge_suppression_release_distance_mm"

    .line 249
    .line 250
    invoke-static {v0, v5, v6}, Lomk;->b(Ljava/lang/String;D)Lomh;

    .line 251
    .line 252
    .line 253
    move-result-object v0

    .line 254
    sput-object v0, Loou;->y:Lomh;

    .line 255
    .line 256
    const-string v0, "free_cursor_glow_dx_dp"

    .line 257
    .line 258
    const-wide/16 v5, 0x0

    .line 259
    .line 260
    invoke-static {v0, v5, v6}, Lomk;->b(Ljava/lang/String;D)Lomh;

    .line 261
    .line 262
    .line 263
    move-result-object v0

    .line 264
    invoke-static {v0}, Lply;->c(Lomh;)V

    .line 265
    .line 266
    .line 267
    sput-object v0, Loou;->z:Lomh;

    .line 268
    .line 269
    const-string v0, "free_cursor_glow_dy_dp"

    .line 270
    .line 271
    invoke-static {v0, v3, v4}, Lomk;->b(Ljava/lang/String;D)Lomh;

    .line 272
    .line 273
    .line 274
    move-result-object v0

    .line 275
    invoke-static {v0}, Lply;->c(Lomh;)V

    .line 276
    .line 277
    .line 278
    sput-object v0, Loou;->A:Lomh;

    .line 279
    .line 280
    const-string v0, "free_cursor_glow_radius_dp"

    .line 281
    .line 282
    invoke-static {v0, v13, v14}, Lomk;->b(Ljava/lang/String;D)Lomh;

    .line 283
    .line 284
    .line 285
    move-result-object v0

    .line 286
    invoke-static {v0}, Lply;->c(Lomh;)V

    .line 287
    .line 288
    .line 289
    sput-object v0, Loou;->B:Lomh;

    .line 290
    .line 291
    const-string v0, "free_cursor_glow_spread_dp"

    .line 292
    .line 293
    invoke-static {v0, v5, v6}, Lomk;->b(Ljava/lang/String;D)Lomh;

    .line 294
    .line 295
    .line 296
    move-result-object v0

    .line 297
    sput-object v0, Loou;->C:Lomh;

    .line 298
    .line 299
    const-string v0, "free_cursor_cursor_width_dp"

    .line 300
    .line 301
    const-wide/high16 v11, 0x4000000000000000L    # 2.0

    .line 302
    .line 303
    invoke-static {v0, v11, v12}, Lomk;->b(Ljava/lang/String;D)Lomh;

    .line 304
    .line 305
    .line 306
    move-result-object v0

    .line 307
    invoke-static {v0}, Lply;->c(Lomh;)V

    .line 308
    .line 309
    .line 310
    sput-object v0, Loou;->D:Lomh;

    .line 311
    .line 312
    const-string v0, "free_cursor_magnifier_glow_dx_dp"

    .line 313
    .line 314
    invoke-static {v0, v5, v6}, Lomk;->b(Ljava/lang/String;D)Lomh;

    .line 315
    .line 316
    .line 317
    move-result-object v0

    .line 318
    invoke-static {v0}, Lply;->c(Lomh;)V

    .line 319
    .line 320
    .line 321
    sput-object v0, Loou;->E:Lomh;

    .line 322
    .line 323
    const-string v0, "free_cursor_magnifier_glow_dy_dp"

    .line 324
    .line 325
    invoke-static {v0, v3, v4}, Lomk;->b(Ljava/lang/String;D)Lomh;

    .line 326
    .line 327
    .line 328
    move-result-object v0

    .line 329
    invoke-static {v0}, Lply;->c(Lomh;)V

    .line 330
    .line 331
    .line 332
    sput-object v0, Loou;->F:Lomh;

    .line 333
    .line 334
    const-string v0, "free_cursor_magnifier_glow_radius_dp"

    .line 335
    .line 336
    invoke-static {v0, v13, v14}, Lomk;->b(Ljava/lang/String;D)Lomh;

    .line 337
    .line 338
    .line 339
    move-result-object v0

    .line 340
    invoke-static {v0}, Lply;->c(Lomh;)V

    .line 341
    .line 342
    .line 343
    sput-object v0, Loou;->G:Lomh;

    .line 344
    .line 345
    const-string v0, "free_cursor_magnifier_glow_spread_dp"

    .line 346
    .line 347
    invoke-static {v0, v5, v6}, Lomk;->b(Ljava/lang/String;D)Lomh;

    .line 348
    .line 349
    .line 350
    move-result-object v0

    .line 351
    invoke-static {v0}, Lply;->c(Lomh;)V

    .line 352
    .line 353
    .line 354
    sput-object v0, Loou;->H:Lomh;

    .line 355
    .line 356
    const-string v0, "free_cursor_magnifier_cursor_width_dp"

    .line 357
    .line 358
    invoke-static {v0, v3, v4}, Lomk;->b(Ljava/lang/String;D)Lomh;

    .line 359
    .line 360
    .line 361
    move-result-object v0

    .line 362
    invoke-static {v0}, Lply;->c(Lomh;)V

    .line 363
    .line 364
    .line 365
    sput-object v0, Loou;->I:Lomh;

    .line 366
    .line 367
    const-string v0, "free_cursor_glow_animation_duration_millisec"

    .line 368
    .line 369
    const-wide v3, 0x4072c00000000000L    # 300.0

    .line 370
    .line 371
    .line 372
    .line 373
    .line 374
    invoke-static {v0, v3, v4}, Lomk;->b(Ljava/lang/String;D)Lomh;

    .line 375
    .line 376
    .line 377
    move-result-object v0

    .line 378
    sput-object v0, Loou;->J:Lomh;

    .line 379
    .line 380
    const-string v0, "free_cursor_lock_detection_countdown_millisec"

    .line 381
    .line 382
    const-wide v3, 0x409f400000000000L    # 2000.0

    .line 383
    .line 384
    .line 385
    .line 386
    .line 387
    invoke-static {v0, v3, v4}, Lomk;->b(Ljava/lang/String;D)Lomh;

    .line 388
    .line 389
    .line 390
    move-result-object v0

    .line 391
    invoke-static {v0}, Lply;->c(Lomh;)V

    .line 392
    .line 393
    .line 394
    sput-object v0, Loou;->K:Lomh;

    .line 395
    .line 396
    const-string v0, "free_cursor_lock_mode"

    .line 397
    .line 398
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 399
    .line 400
    .line 401
    move-result-object v0

    .line 402
    sput-object v0, Loou;->L:Lomh;

    .line 403
    .line 404
    const-string v0, "free_cursor_delay_before_magnifier_millisec"

    .line 405
    .line 406
    invoke-static {v0, v9, v10}, Lomk;->c(Ljava/lang/String;J)Lomh;

    .line 407
    .line 408
    .line 409
    move-result-object v0

    .line 410
    sput-object v0, Loou;->M:Lomh;

    .line 411
    .line 412
    const-string v0, "free_cursor_banner_struggle_tap_count"

    .line 413
    .line 414
    invoke-static {v0, v7, v8}, Lomk;->c(Ljava/lang/String;J)Lomh;

    .line 415
    .line 416
    .line 417
    move-result-object v0

    .line 418
    sput-object v0, Loou;->N:Lomh;

    .line 419
    .line 420
    const-string v0, "free_cursor_banner_snooze_days"

    .line 421
    .line 422
    const-wide/16 v3, 0xb7

    .line 423
    .line 424
    invoke-static {v0, v3, v4}, Lomk;->c(Ljava/lang/String;J)Lomh;

    .line 425
    .line 426
    .line 427
    move-result-object v0

    .line 428
    sput-object v0, Loou;->O:Lomh;

    .line 429
    .line 430
    const-string v0, "free_cursor_banner_delay_after_struggle_millisec"

    .line 431
    .line 432
    const-wide/16 v3, 0x7d0

    .line 433
    .line 434
    invoke-static {v0, v3, v4}, Lomk;->c(Ljava/lang/String;J)Lomh;

    .line 435
    .line 436
    .line 437
    move-result-object v0

    .line 438
    sput-object v0, Loou;->P:Lomh;

    .line 439
    .line 440
    const-string v0, "free_cursor_banner_struggle_detection_millisec"

    .line 441
    .line 442
    const-wide/16 v3, 0xbb8

    .line 443
    .line 444
    invoke-static {v0, v3, v4}, Lomk;->c(Ljava/lang/String;J)Lomh;

    .line 445
    .line 446
    .line 447
    move-result-object v0

    .line 448
    sput-object v0, Loou;->Q:Lomh;

    .line 449
    .line 450
    const-string v0, "free_cursor_longpress_migration_banner_consecutive_no_op_count"

    .line 451
    .line 452
    const-wide/16 v3, 0x2

    .line 453
    .line 454
    invoke-static {v0, v3, v4}, Lomk;->c(Ljava/lang/String;J)Lomh;

    .line 455
    .line 456
    .line 457
    move-result-object v0

    .line 458
    sput-object v0, Loou;->R:Lomh;

    .line 459
    .line 460
    const-string v0, "free_cursor_longpress_migration_banner_max_show_count"

    .line 461
    .line 462
    invoke-static {v0, v7, v8}, Lomk;->c(Ljava/lang/String;J)Lomh;

    .line 463
    .line 464
    .line 465
    move-result-object v0

    .line 466
    sput-object v0, Loou;->S:Lomh;

    .line 467
    .line 468
    const-string v0, "free_cursor_space_longpress_auto_opt_out_threshold"

    .line 469
    .line 470
    const-wide/16 v5, 0x1

    .line 471
    .line 472
    invoke-static {v0, v5, v6}, Lomk;->c(Ljava/lang/String;J)Lomh;

    .line 473
    .line 474
    .line 475
    move-result-object v0

    .line 476
    sput-object v0, Loou;->T:Lomh;

    .line 477
    .line 478
    const-string v0, "free_cursor_horizontal_move_decay_factor"

    .line 479
    .line 480
    const-wide v7, 0x3fd999999999999aL    # 0.4

    .line 481
    .line 482
    .line 483
    .line 484
    .line 485
    invoke-static {v0, v7, v8}, Lomk;->b(Ljava/lang/String;D)Lomh;

    .line 486
    .line 487
    .line 488
    move-result-object v0

    .line 489
    sput-object v0, Loou;->U:Lomh;

    .line 490
    .line 491
    const-string v0, "free_cursor_vertical_move_decay_factor"

    .line 492
    .line 493
    invoke-static {v0, v7, v8}, Lomk;->b(Ljava/lang/String;D)Lomh;

    .line 494
    .line 495
    .line 496
    move-result-object v0

    .line 497
    sput-object v0, Loou;->V:Lomh;

    .line 498
    .line 499
    const-string v0, "free_cursor_vertical_move_reduction_angle_degrees"

    .line 500
    .line 501
    const-wide/high16 v7, 0x403e000000000000L    # 30.0

    .line 502
    .line 503
    invoke-static {v0, v7, v8}, Lomk;->b(Ljava/lang/String;D)Lomh;

    .line 504
    .line 505
    .line 506
    move-result-object v0

    .line 507
    sput-object v0, Loou;->W:Lomh;

    .line 508
    .line 509
    const-string v0, "free_cursor_axis_lock_sweep_enabled"

    .line 510
    .line 511
    invoke-static {v0, v2}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 512
    .line 513
    .line 514
    move-result-object v0

    .line 515
    sput-object v0, Loou;->X:Lomh;

    .line 516
    .line 517
    const-string v0, "free_cursor_axis_lock_sweep_speed_mm_per_sec"

    .line 518
    .line 519
    const-wide v7, 0x4041800000000000L    # 35.0

    .line 520
    .line 521
    .line 522
    .line 523
    .line 524
    invoke-static {v0, v7, v8}, Lomk;->b(Ljava/lang/String;D)Lomh;

    .line 525
    .line 526
    .line 527
    move-result-object v0

    .line 528
    sput-object v0, Loou;->Y:Lomh;

    .line 529
    .line 530
    const-string v0, "free_cursor_vertical_gate_min_speed_mm_per_sec"

    .line 531
    .line 532
    const-wide/high16 v7, 0x4024000000000000L    # 10.0

    .line 533
    .line 534
    invoke-static {v0, v7, v8}, Lomk;->b(Ljava/lang/String;D)Lomh;

    .line 535
    .line 536
    .line 537
    move-result-object v0

    .line 538
    sput-object v0, Loou;->Z:Lomh;

    .line 539
    .line 540
    const-string v0, "free_cursor_trigger_maintenance_duration_millisec"

    .line 541
    .line 542
    const-wide/16 v7, 0x96

    .line 543
    .line 544
    invoke-static {v0, v7, v8}, Lomk;->c(Ljava/lang/String;J)Lomh;

    .line 545
    .line 546
    .line 547
    move-result-object v0

    .line 548
    sput-object v0, Loou;->aa:Lomh;

    .line 549
    .line 550
    const-string v0, "free_cursor_trigger_maintenance_duration_add_millisec_per_tap"

    .line 551
    .line 552
    const-wide/16 v7, 0x14

    .line 553
    .line 554
    invoke-static {v0, v7, v8}, Lomk;->c(Ljava/lang/String;J)Lomh;

    .line 555
    .line 556
    .line 557
    move-result-object v0

    .line 558
    sput-object v0, Loou;->ab:Lomh;

    .line 559
    .line 560
    const-string v0, "free_cursor_trigger_maintenance_duration_max_add_millisec"

    .line 561
    .line 562
    const-wide/16 v7, 0xc8

    .line 563
    .line 564
    invoke-static {v0, v7, v8}, Lomk;->c(Ljava/lang/String;J)Lomh;

    .line 565
    .line 566
    .line 567
    move-result-object v0

    .line 568
    sput-object v0, Loou;->ac:Lomh;

    .line 569
    .line 570
    const-string v0, "free_cursor_trigger_direction_deviation_degrees"

    .line 571
    .line 572
    const-wide/high16 v7, 0x4014000000000000L    # 5.0

    .line 573
    .line 574
    invoke-static {v0, v7, v8}, Lomk;->b(Ljava/lang/String;D)Lomh;

    .line 575
    .line 576
    .line 577
    move-result-object v0

    .line 578
    sput-object v0, Loou;->ad:Lomh;

    .line 579
    .line 580
    const-string v0, "free_cursor_magnifier_outline_width_dp"

    .line 581
    .line 582
    const-wide/high16 v7, 0x3ff0000000000000L    # 1.0

    .line 583
    .line 584
    invoke-static {v0, v7, v8}, Lomk;->b(Ljava/lang/String;D)Lomh;

    .line 585
    .line 586
    .line 587
    move-result-object v0

    .line 588
    invoke-static {v0}, Lply;->c(Lomh;)V

    .line 589
    .line 590
    .line 591
    sput-object v0, Loou;->ae:Lomh;

    .line 592
    .line 593
    const-string v0, "free_cursor_magnifier_outline_color"

    .line 594
    .line 595
    const-string v7, "#339AA0A6"

    .line 596
    .line 597
    invoke-static {v0, v7}, Lomk;->e(Ljava/lang/String;Ljava/lang/String;)Lomh;

    .line 598
    .line 599
    .line 600
    move-result-object v0

    .line 601
    invoke-static {v0}, Lply;->c(Lomh;)V

    .line 602
    .line 603
    .line 604
    sput-object v0, Loou;->af:Lomh;

    .line 605
    .line 606
    const-string v0, "free_cursor_trigger_min_avg_velocity_mm_per_sec"

    .line 607
    .line 608
    const-wide/high16 v7, 0x401a000000000000L    # 6.5

    .line 609
    .line 610
    invoke-static {v0, v7, v8}, Lomk;->b(Ljava/lang/String;D)Lomh;

    .line 611
    .line 612
    .line 613
    move-result-object v0

    .line 614
    sput-object v0, Loou;->ag:Lomh;

    .line 615
    .line 616
    const-string v0, "free_cursor_horizontal_snap_count"

    .line 617
    .line 618
    invoke-static {v0, v3, v4}, Lomk;->c(Ljava/lang/String;J)Lomh;

    .line 619
    .line 620
    .line 621
    move-result-object v0

    .line 622
    sput-object v0, Loou;->ah:Lomh;

    .line 623
    .line 624
    const-string v0, "free_cursor_magnifier_diameter_dp"

    .line 625
    .line 626
    const-wide/high16 v3, 0x4058000000000000L    # 96.0

    .line 627
    .line 628
    invoke-static {v0, v3, v4}, Lomk;->b(Ljava/lang/String;D)Lomh;

    .line 629
    .line 630
    .line 631
    move-result-object v0

    .line 632
    sput-object v0, Loou;->ai:Lomh;

    .line 633
    .line 634
    const-string v0, "free_cursor_magnifier_horizontal_extension_dp"

    .line 635
    .line 636
    const-wide/high16 v3, 0x4048000000000000L    # 48.0

    .line 637
    .line 638
    invoke-static {v0, v3, v4}, Lomk;->b(Ljava/lang/String;D)Lomh;

    .line 639
    .line 640
    .line 641
    move-result-object v0

    .line 642
    sput-object v0, Loou;->aj:Lomh;

    .line 643
    .line 644
    const-string v0, "free_cursor_magnifier_font_size_dp"

    .line 645
    .line 646
    invoke-static {v0, v3, v4}, Lomk;->b(Ljava/lang/String;D)Lomh;

    .line 647
    .line 648
    .line 649
    move-result-object v0

    .line 650
    sput-object v0, Loou;->ak:Lomh;

    .line 651
    .line 652
    const-string v0, "free_cursor_trackpadlike"

    .line 653
    .line 654
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 655
    .line 656
    .line 657
    move-result-object v0

    .line 658
    sput-object v0, Loou;->al:Lomh;

    .line 659
    .line 660
    const-string v0, "free_cursor_release_noise_filter_max_speed_dp_per_sec"

    .line 661
    .line 662
    const-wide/high16 v3, 0x4044000000000000L    # 40.0

    .line 663
    .line 664
    invoke-static {v0, v3, v4}, Lomk;->b(Ljava/lang/String;D)Lomh;

    .line 665
    .line 666
    .line 667
    move-result-object v0

    .line 668
    sput-object v0, Loou;->am:Lomh;

    .line 669
    .line 670
    const-string v0, "free_cursor_edge_move_min_interval_millisec"

    .line 671
    .line 672
    const-wide/16 v3, 0x32

    .line 673
    .line 674
    invoke-static {v0, v3, v4}, Lomk;->c(Ljava/lang/String;J)Lomh;

    .line 675
    .line 676
    .line 677
    move-result-object v0

    .line 678
    sput-object v0, Loou;->an:Lomh;

    .line 679
    .line 680
    const-string v0, "free_cursor_haptic_min_interval_millisec"

    .line 681
    .line 682
    invoke-static {v0, v3, v4}, Lomk;->c(Ljava/lang/String;J)Lomh;

    .line 683
    .line 684
    .line 685
    move-result-object v0

    .line 686
    sput-object v0, Loou;->ao:Lomh;

    .line 687
    .line 688
    const v0, 0x7f140401

    .line 689
    .line 690
    .line 691
    invoke-static {v0}, Lomd;->c(I)Lomd;

    .line 692
    .line 693
    .line 694
    move-result-object v0

    .line 695
    sput-object v0, Loou;->ap:Lomd;

    .line 696
    .line 697
    const-string v0, "free_cursor_entry_haptic_enabled"

    .line 698
    .line 699
    invoke-static {v0, v2}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 700
    .line 701
    .line 702
    move-result-object v0

    .line 703
    sput-object v0, Loou;->aq:Lomh;

    .line 704
    .line 705
    const-string v0, "free_cursor_horizontal_tick_style"

    .line 706
    .line 707
    invoke-static {v0, v5, v6}, Lomk;->c(Ljava/lang/String;J)Lomh;

    .line 708
    .line 709
    .line 710
    move-result-object v0

    .line 711
    sput-object v0, Loou;->ar:Lomh;

    .line 712
    .line 713
    const-string v0, "free_cursor_vertical_tick_style"

    .line 714
    .line 715
    invoke-static {v0, v5, v6}, Lomk;->c(Ljava/lang/String;J)Lomh;

    .line 716
    .line 717
    .line 718
    move-result-object v0

    .line 719
    sput-object v0, Loou;->as:Lomh;

    .line 720
    .line 721
    const-string v0, "free_cursor_magnifier_hide_on_vertical_move"

    .line 722
    .line 723
    invoke-static {v0, v2}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 724
    .line 725
    .line 726
    move-result-object v0

    .line 727
    sput-object v0, Loou;->at:Lomh;

    .line 728
    .line 729
    const-string v0, "free_cursor_magnifier_appear_animation_millisec"

    .line 730
    .line 731
    const-wide/16 v3, 0x78

    .line 732
    .line 733
    invoke-static {v0, v3, v4}, Lomk;->c(Ljava/lang/String;J)Lomh;

    .line 734
    .line 735
    .line 736
    move-result-object v0

    .line 737
    sput-object v0, Loou;->au:Lomh;

    .line 738
    .line 739
    const-string v0, "free_cursor_magnifier_disappear_animation_millisec"

    .line 740
    .line 741
    invoke-static {v0, v9, v10}, Lomk;->c(Ljava/lang/String;J)Lomh;

    .line 742
    .line 743
    .line 744
    move-result-object v0

    .line 745
    sput-object v0, Loou;->av:Lomh;

    .line 746
    .line 747
    const-string v0, "free_cursor_magnifier_appear_start_scale"

    .line 748
    .line 749
    const-wide v3, 0x3fe999999999999aL    # 0.8

    .line 750
    .line 751
    .line 752
    .line 753
    .line 754
    invoke-static {v0, v3, v4}, Lomk;->b(Ljava/lang/String;D)Lomh;

    .line 755
    .line 756
    .line 757
    move-result-object v0

    .line 758
    sput-object v0, Loou;->aw:Lomh;

    .line 759
    .line 760
    const-string v0, "free_cursor_cursor_effect_duration_ms"

    .line 761
    .line 762
    const-wide/16 v3, 0x5a

    .line 763
    .line 764
    invoke-static {v0, v3, v4}, Lomk;->c(Ljava/lang/String;J)Lomh;

    .line 765
    .line 766
    .line 767
    move-result-object v0

    .line 768
    sput-object v0, Loou;->ax:Lomh;

    .line 769
    .line 770
    const-string v0, "free_cursor_cursor_effect_distance_threshold_dp"

    .line 771
    .line 772
    const-wide/16 v3, 0x32

    .line 773
    .line 774
    invoke-static {v0, v3, v4}, Lomk;->c(Ljava/lang/String;J)Lomh;

    .line 775
    .line 776
    .line 777
    move-result-object v0

    .line 778
    sput-object v0, Loou;->ay:Lomh;

    .line 779
    .line 780
    const-string v0, "free_cursor_cursor_effect_min_speed_mm_per_sec"

    .line 781
    .line 782
    const-wide v3, 0x4051800000000000L    # 70.0

    .line 783
    .line 784
    .line 785
    .line 786
    .line 787
    invoke-static {v0, v3, v4}, Lomk;->b(Ljava/lang/String;D)Lomh;

    .line 788
    .line 789
    .line 790
    move-result-object v0

    .line 791
    sput-object v0, Loou;->az:Lomh;

    .line 792
    .line 793
    const-string v0, "free_cursor_cursor_effect_max_alpha"

    .line 794
    .line 795
    const-wide v3, 0x3fdccccccccccccdL    # 0.45

    .line 796
    .line 797
    .line 798
    .line 799
    .line 800
    invoke-static {v0, v3, v4}, Lomk;->b(Ljava/lang/String;D)Lomh;

    .line 801
    .line 802
    .line 803
    move-result-object v0

    .line 804
    sput-object v0, Loou;->aA:Lomh;

    .line 805
    .line 806
    const-string v0, "free_cursor_entry_grace_enabled"

    .line 807
    .line 808
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 809
    .line 810
    .line 811
    move-result-object v0

    .line 812
    sput-object v0, Loou;->aB:Lomh;

    .line 813
    .line 814
    const-string v0, "free_cursor_entry_grace_millisec"

    .line 815
    .line 816
    const-wide/16 v3, 0x2ee

    .line 817
    .line 818
    invoke-static {v0, v3, v4}, Lomk;->c(Ljava/lang/String;J)Lomh;

    .line 819
    .line 820
    .line 821
    move-result-object v0

    .line 822
    sput-object v0, Loou;->aC:Lomh;

    .line 823
    .line 824
    const-string v0, "free_cursor_subsequent_lift_grace_millisec"

    .line 825
    .line 826
    const-wide/16 v3, 0x15e

    .line 827
    .line 828
    invoke-static {v0, v3, v4}, Lomk;->c(Ljava/lang/String;J)Lomh;

    .line 829
    .line 830
    .line 831
    move-result-object v0

    .line 832
    sput-object v0, Loou;->aD:Lomh;

    .line 833
    .line 834
    const-string v0, "free_cursor_short_flick_enabled"

    .line 835
    .line 836
    invoke-static {v0, v2}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 837
    .line 838
    .line 839
    move-result-object v0

    .line 840
    sput-object v0, Loou;->aE:Lomh;

    .line 841
    .line 842
    const-string v0, "free_cursor_flick_min_distance_mm"

    .line 843
    .line 844
    const-wide/high16 v7, 0x4014000000000000L    # 5.0

    .line 845
    .line 846
    invoke-static {v0, v7, v8}, Lomk;->b(Ljava/lang/String;D)Lomh;

    .line 847
    .line 848
    .line 849
    move-result-object v0

    .line 850
    sput-object v0, Loou;->aF:Lomh;

    .line 851
    .line 852
    sget-object v0, Loqq;->c:Loqq;

    .line 853
    .line 854
    iget-wide v0, v0, Loqq;->e:J

    .line 855
    .line 856
    const-string v2, "free_cursor_top_boundary_mode"

    .line 857
    .line 858
    invoke-static {v2, v0, v1}, Lomk;->c(Ljava/lang/String;J)Lomh;

    .line 859
    .line 860
    .line 861
    move-result-object v0

    .line 862
    sput-object v0, Loou;->aG:Lomh;

    .line 863
    .line 864
    const-string v0, "free_cursor_top_edge_dwell_millisec"

    .line 865
    .line 866
    const-wide/16 v1, 0xdc

    .line 867
    .line 868
    invoke-static {v0, v1, v2}, Lomk;->c(Ljava/lang/String;J)Lomh;

    .line 869
    .line 870
    .line 871
    move-result-object v0

    .line 872
    sput-object v0, Loou;->aH:Lomh;

    .line 873
    .line 874
    return-void
.end method
