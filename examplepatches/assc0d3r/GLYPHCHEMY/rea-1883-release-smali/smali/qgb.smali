.class public final synthetic Lqgb;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lacxh;


# virtual methods
.method public final a()Ljava/lang/Object;
    .locals 2

    .line 1
    sget-object p0, Lqgd;->a:Lxhg;

    .line 2
    .line 3
    const-string p0, "NORMAL"

    .line 4
    .line 5
    const-wide/16 v0, 0x0

    .line 6
    .line 7
    invoke-static {p0, v0, v1}, Lqev;->B(Ljava/lang/String;J)V

    .line 8
    .line 9
    .line 10
    const-string p0, "SHIFT"

    .line 11
    .line 12
    const-wide/16 v0, 0x1

    .line 13
    .line 14
    invoke-static {p0, v0, v1}, Lqev;->B(Ljava/lang/String;J)V

    .line 15
    .line 16
    .line 17
    const-string p0, "SHIFT_LOCK_MASK"

    .line 18
    .line 19
    const-wide/16 v0, 0x2

    .line 20
    .line 21
    invoke-static {p0, v0, v1}, Lqev;->B(Ljava/lang/String;J)V

    .line 22
    .line 23
    .line 24
    const-string p0, "SHIFT_LOCK"

    .line 25
    .line 26
    const-wide/16 v0, 0x3

    .line 27
    .line 28
    invoke-static {p0, v0, v1}, Lqev;->B(Ljava/lang/String;J)V

    .line 29
    .line 30
    .line 31
    const-string p0, "ALT"

    .line 32
    .line 33
    const-wide/16 v0, 0x4

    .line 34
    .line 35
    invoke-static {p0, v0, v1}, Lqev;->B(Ljava/lang/String;J)V

    .line 36
    .line 37
    .line 38
    const-string p0, "CTRL"

    .line 39
    .line 40
    const-wide/16 v0, 0x8

    .line 41
    .line 42
    invoke-static {p0, v0, v1}, Lqev;->B(Ljava/lang/String;J)V

    .line 43
    .line 44
    .line 45
    const-string p0, "META"

    .line 46
    .line 47
    const-wide/16 v0, 0x10

    .line 48
    .line 49
    invoke-static {p0, v0, v1}, Lqev;->B(Ljava/lang/String;J)V

    .line 50
    .line 51
    .line 52
    const-string p0, "META_KEY_COMBO_MASK"

    .line 53
    .line 54
    const-wide/16 v0, 0x20

    .line 55
    .line 56
    invoke-static {p0, v0, v1}, Lqev;->B(Ljava/lang/String;J)V

    .line 57
    .line 58
    .line 59
    const-string p0, "SHIFT_COMBO"

    .line 60
    .line 61
    const-wide/16 v0, 0x21

    .line 62
    .line 63
    invoke-static {p0, v0, v1}, Lqev;->B(Ljava/lang/String;J)V

    .line 64
    .line 65
    .line 66
    const-string p0, "CTRL_COMBO"

    .line 67
    .line 68
    const-wide/16 v0, 0x28

    .line 69
    .line 70
    invoke-static {p0, v0, v1}, Lqev;->B(Ljava/lang/String;J)V

    .line 71
    .line 72
    .line 73
    const-string p0, "ALT_COMBO"

    .line 74
    .line 75
    const-wide/16 v0, 0x24

    .line 76
    .line 77
    invoke-static {p0, v0, v1}, Lqev;->B(Ljava/lang/String;J)V

    .line 78
    .line 79
    .line 80
    const-string p0, "ALTGR_COMBO"

    .line 81
    .line 82
    const-wide v0, 0x100000000020L

    .line 83
    .line 84
    .line 85
    .line 86
    .line 87
    invoke-static {p0, v0, v1}, Lqev;->B(Ljava/lang/String;J)V

    .line 88
    .line 89
    .line 90
    const-string p0, "META_COMBO"

    .line 91
    .line 92
    const-wide/16 v0, 0x30

    .line 93
    .line 94
    invoke-static {p0, v0, v1}, Lqev;->B(Ljava/lang/String;J)V

    .line 95
    .line 96
    .line 97
    const-string p0, "MANUAL_SHIFT_MASK"

    .line 98
    .line 99
    const-wide/16 v0, 0x40

    .line 100
    .line 101
    invoke-static {p0, v0, v1}, Lqev;->B(Ljava/lang/String;J)V

    .line 102
    .line 103
    .line 104
    const-string p0, "MANUAL_SHIFT"

    .line 105
    .line 106
    const-wide/16 v0, 0x41

    .line 107
    .line 108
    invoke-static {p0, v0, v1}, Lqev;->B(Ljava/lang/String;J)V

    .line 109
    .line 110
    .line 111
    const-string p0, "LOCK_KEYBOARD"

    .line 112
    .line 113
    const-wide/16 v0, 0x80

    .line 114
    .line 115
    invoke-static {p0, v0, v1}, Lqev;->B(Ljava/lang/String;J)V

    .line 116
    .line 117
    .line 118
    const-string p0, "COMPOSING"

    .line 119
    .line 120
    const-wide/16 v0, 0x100

    .line 121
    .line 122
    invoke-static {p0, v0, v1}, Lqev;->B(Ljava/lang/String;J)V

    .line 123
    .line 124
    .line 125
    const-string p0, "MORE_CANDIDATES_SHOWN"

    .line 126
    .line 127
    const-wide/16 v0, 0x200

    .line 128
    .line 129
    invoke-static {p0, v0, v1}, Lqev;->B(Ljava/lang/String;J)V

    .line 130
    .line 131
    .line 132
    const-string p0, "SHOW_LANGUAGE_SWITCH_KEY"

    .line 133
    .line 134
    const-wide/16 v0, 0x400

    .line 135
    .line 136
    invoke-static {p0, v0, v1}, Lqev;->B(Ljava/lang/String;J)V

    .line 137
    .line 138
    .line 139
    const-string p0, "FIRST_PAGE"

    .line 140
    .line 141
    const-wide/16 v0, 0x800

    .line 142
    .line 143
    invoke-static {p0, v0, v1}, Lqev;->B(Ljava/lang/String;J)V

    .line 144
    .line 145
    .line 146
    const-string p0, "LAST_PAGE"

    .line 147
    .line 148
    const-wide/16 v0, 0x1000

    .line 149
    .line 150
    invoke-static {p0, v0, v1}, Lqev;->B(Ljava/lang/String;J)V

    .line 151
    .line 152
    .line 153
    const-string p0, "DISABLED_MICROPHONE"

    .line 154
    .line 155
    const-wide/16 v0, 0x2000

    .line 156
    .line 157
    invoke-static {p0, v0, v1}, Lqev;->B(Ljava/lang/String;J)V

    .line 158
    .line 159
    .line 160
    const-string p0, "EMPTY_MICROPHONE"

    .line 161
    .line 162
    const-wide/16 v0, 0x4000

    .line 163
    .line 164
    invoke-static {p0, v0, v1}, Lqev;->B(Ljava/lang/String;J)V

    .line 165
    .line 166
    .line 167
    const-string p0, "NO_MICROPHONE"

    .line 168
    .line 169
    const-wide/16 v0, 0x6000

    .line 170
    .line 171
    invoke-static {p0, v0, v1}, Lqev;->B(Ljava/lang/String;J)V

    .line 172
    .line 173
    .line 174
    const-string p0, "MULTI_LINE"

    .line 175
    .line 176
    const-wide/32 v0, 0x8000

    .line 177
    .line 178
    .line 179
    invoke-static {p0, v0, v1}, Lqev;->B(Ljava/lang/String;J)V

    .line 180
    .line 181
    .line 182
    const-string p0, "IME_FLAG_NAVIGATE_PREVIOUS"

    .line 183
    .line 184
    const-wide/32 v0, 0x10000

    .line 185
    .line 186
    .line 187
    invoke-static {p0, v0, v1}, Lqev;->B(Ljava/lang/String;J)V

    .line 188
    .line 189
    .line 190
    const-string p0, "IME_FLAG_NAVIGATE_NEXT"

    .line 191
    .line 192
    const-wide/32 v0, 0x20000

    .line 193
    .line 194
    .line 195
    invoke-static {p0, v0, v1}, Lqev;->B(Ljava/lang/String;J)V

    .line 196
    .line 197
    .line 198
    const-string p0, "INPUT_TYPE_URI"

    .line 199
    .line 200
    sget-wide v0, Lqgd;->f:J

    .line 201
    .line 202
    invoke-static {p0, v0, v1}, Lqev;->B(Ljava/lang/String;J)V

    .line 203
    .line 204
    .line 205
    const-string p0, "INPUT_TYPE_EMAIL_ADDRESS"

    .line 206
    .line 207
    sget-wide v0, Lqgd;->g:J

    .line 208
    .line 209
    invoke-static {p0, v0, v1}, Lqev;->B(Ljava/lang/String;J)V

    .line 210
    .line 211
    .line 212
    const-string p0, "INPUT_TYPE_DATE"

    .line 213
    .line 214
    sget-wide v0, Lqgd;->h:J

    .line 215
    .line 216
    invoke-static {p0, v0, v1}, Lqev;->B(Ljava/lang/String;J)V

    .line 217
    .line 218
    .line 219
    const-string p0, "INPUT_TYPE_TIME"

    .line 220
    .line 221
    sget-wide v0, Lqgd;->i:J

    .line 222
    .line 223
    invoke-static {p0, v0, v1}, Lqev;->B(Ljava/lang/String;J)V

    .line 224
    .line 225
    .line 226
    const-string p0, "INPUT_TYPE_SHORT_MESSAGE"

    .line 227
    .line 228
    sget-wide v0, Lqgd;->j:J

    .line 229
    .line 230
    invoke-static {p0, v0, v1}, Lqev;->B(Ljava/lang/String;J)V

    .line 231
    .line 232
    .line 233
    const-string p0, "IME_ACTION_NONE"

    .line 234
    .line 235
    sget-wide v0, Lqgd;->k:J

    .line 236
    .line 237
    invoke-static {p0, v0, v1}, Lqev;->B(Ljava/lang/String;J)V

    .line 238
    .line 239
    .line 240
    const-string p0, "IME_ACTION_GO"

    .line 241
    .line 242
    sget-wide v0, Lqgd;->l:J

    .line 243
    .line 244
    invoke-static {p0, v0, v1}, Lqev;->B(Ljava/lang/String;J)V

    .line 245
    .line 246
    .line 247
    const-string p0, "IME_ACTION_SEARCH"

    .line 248
    .line 249
    sget-wide v0, Lqgd;->m:J

    .line 250
    .line 251
    invoke-static {p0, v0, v1}, Lqev;->B(Ljava/lang/String;J)V

    .line 252
    .line 253
    .line 254
    const-string p0, "IME_ACTION_SEND"

    .line 255
    .line 256
    sget-wide v0, Lqgd;->n:J

    .line 257
    .line 258
    invoke-static {p0, v0, v1}, Lqev;->B(Ljava/lang/String;J)V

    .line 259
    .line 260
    .line 261
    const-string p0, "IME_ACTION_NEXT"

    .line 262
    .line 263
    sget-wide v0, Lqgd;->o:J

    .line 264
    .line 265
    invoke-static {p0, v0, v1}, Lqev;->B(Ljava/lang/String;J)V

    .line 266
    .line 267
    .line 268
    const-string p0, "IME_ACTION_DONE"

    .line 269
    .line 270
    sget-wide v0, Lqgd;->p:J

    .line 271
    .line 272
    invoke-static {p0, v0, v1}, Lqev;->B(Ljava/lang/String;J)V

    .line 273
    .line 274
    .line 275
    const-string p0, "IME_ACTION_PREVIOUS"

    .line 276
    .line 277
    sget-wide v0, Lqgd;->q:J

    .line 278
    .line 279
    invoke-static {p0, v0, v1}, Lqev;->B(Ljava/lang/String;J)V

    .line 280
    .line 281
    .line 282
    const-string p0, "ALL_SUB_CATEGORY"

    .line 283
    .line 284
    sget-wide v0, Lqgd;->s:J

    .line 285
    .line 286
    invoke-static {p0, v0, v1}, Lqev;->B(Ljava/lang/String;J)V

    .line 287
    .line 288
    .line 289
    const-string p0, "SUB_CATEGORY_1"

    .line 290
    .line 291
    sget-wide v0, Lqgd;->t:J

    .line 292
    .line 293
    invoke-static {p0, v0, v1}, Lqev;->B(Ljava/lang/String;J)V

    .line 294
    .line 295
    .line 296
    const-string p0, "SUB_CATEGORY_2"

    .line 297
    .line 298
    sget-wide v0, Lqgd;->u:J

    .line 299
    .line 300
    invoke-static {p0, v0, v1}, Lqev;->B(Ljava/lang/String;J)V

    .line 301
    .line 302
    .line 303
    const-string p0, "SUB_CATEGORY_3"

    .line 304
    .line 305
    sget-wide v0, Lqgd;->v:J

    .line 306
    .line 307
    invoke-static {p0, v0, v1}, Lqev;->B(Ljava/lang/String;J)V

    .line 308
    .line 309
    .line 310
    const-string p0, "SUB_CATEGORY_4"

    .line 311
    .line 312
    sget-wide v0, Lqgd;->w:J

    .line 313
    .line 314
    invoke-static {p0, v0, v1}, Lqev;->B(Ljava/lang/String;J)V

    .line 315
    .line 316
    .line 317
    const-string p0, "SUB_CATEGORY_5"

    .line 318
    .line 319
    sget-wide v0, Lqgd;->x:J

    .line 320
    .line 321
    invoke-static {p0, v0, v1}, Lqev;->B(Ljava/lang/String;J)V

    .line 322
    .line 323
    .line 324
    const-string p0, "SUB_CATEGORY_6"

    .line 325
    .line 326
    sget-wide v0, Lqgd;->y:J

    .line 327
    .line 328
    invoke-static {p0, v0, v1}, Lqev;->B(Ljava/lang/String;J)V

    .line 329
    .line 330
    .line 331
    const-string p0, "SUB_CATEGORY_7"

    .line 332
    .line 333
    sget-wide v0, Lqgd;->z:J

    .line 334
    .line 335
    invoke-static {p0, v0, v1}, Lqev;->B(Ljava/lang/String;J)V

    .line 336
    .line 337
    .line 338
    const-string p0, "SUB_CATEGORY_8"

    .line 339
    .line 340
    sget-wide v0, Lqgd;->A:J

    .line 341
    .line 342
    invoke-static {p0, v0, v1}, Lqev;->B(Ljava/lang/String;J)V

    .line 343
    .line 344
    .line 345
    const-string p0, "SUB_CATEGORY_9"

    .line 346
    .line 347
    sget-wide v0, Lqgd;->B:J

    .line 348
    .line 349
    invoke-static {p0, v0, v1}, Lqev;->B(Ljava/lang/String;J)V

    .line 350
    .line 351
    .line 352
    const-string p0, "SUB_CATEGORY_10"

    .line 353
    .line 354
    sget-wide v0, Lqgd;->C:J

    .line 355
    .line 356
    invoke-static {p0, v0, v1}, Lqev;->B(Ljava/lang/String;J)V

    .line 357
    .line 358
    .line 359
    const-string p0, "SUB_CATEGORY_11"

    .line 360
    .line 361
    sget-wide v0, Lqgd;->D:J

    .line 362
    .line 363
    invoke-static {p0, v0, v1}, Lqev;->B(Ljava/lang/String;J)V

    .line 364
    .line 365
    .line 366
    const-string p0, "SUB_CATEGORY_12"

    .line 367
    .line 368
    sget-wide v0, Lqgd;->E:J

    .line 369
    .line 370
    invoke-static {p0, v0, v1}, Lqev;->B(Ljava/lang/String;J)V

    .line 371
    .line 372
    .line 373
    const-string p0, "SUB_CATEGORY_13"

    .line 374
    .line 375
    sget-wide v0, Lqgd;->F:J

    .line 376
    .line 377
    invoke-static {p0, v0, v1}, Lqev;->B(Ljava/lang/String;J)V

    .line 378
    .line 379
    .line 380
    const-string p0, "SUB_CATEGORY_14"

    .line 381
    .line 382
    sget-wide v0, Lqgd;->G:J

    .line 383
    .line 384
    invoke-static {p0, v0, v1}, Lqev;->B(Ljava/lang/String;J)V

    .line 385
    .line 386
    .line 387
    const-string p0, "SUB_CATEGORY_15"

    .line 388
    .line 389
    sget-wide v0, Lqgd;->H:J

    .line 390
    .line 391
    invoke-static {p0, v0, v1}, Lqev;->B(Ljava/lang/String;J)V

    .line 392
    .line 393
    .line 394
    const-string p0, "SUB_CATEGORY_16"

    .line 395
    .line 396
    sget-wide v0, Lqgd;->I:J

    .line 397
    .line 398
    invoke-static {p0, v0, v1}, Lqev;->B(Ljava/lang/String;J)V

    .line 399
    .line 400
    .line 401
    const-string p0, "SUB_CATEGORY_17"

    .line 402
    .line 403
    sget-wide v0, Lqgd;->J:J

    .line 404
    .line 405
    invoke-static {p0, v0, v1}, Lqev;->B(Ljava/lang/String;J)V

    .line 406
    .line 407
    .line 408
    sget-wide v0, Lqgd;->K:J

    .line 409
    .line 410
    const-string p0, "SUB_CATEGORY_18"

    .line 411
    .line 412
    invoke-static {p0, v0, v1}, Lqev;->B(Ljava/lang/String;J)V

    .line 413
    .line 414
    .line 415
    const-string p0, "SUB_CATEGORY_19"

    .line 416
    .line 417
    sget-wide v0, Lqgd;->L:J

    .line 418
    .line 419
    invoke-static {p0, v0, v1}, Lqev;->B(Ljava/lang/String;J)V

    .line 420
    .line 421
    .line 422
    const-string p0, "SUB_CATEGORY_20"

    .line 423
    .line 424
    sget-wide v0, Lqgd;->M:J

    .line 425
    .line 426
    invoke-static {p0, v0, v1}, Lqev;->B(Ljava/lang/String;J)V

    .line 427
    .line 428
    .line 429
    const-string p0, "EMOJI_AVAILABLE"

    .line 430
    .line 431
    const-wide v0, 0x200000000L

    .line 432
    .line 433
    .line 434
    .line 435
    .line 436
    invoke-static {p0, v0, v1}, Lqev;->B(Ljava/lang/String;J)V

    .line 437
    .line 438
    .line 439
    const-string p0, "NO_SETTINGS_KEY"

    .line 440
    .line 441
    const-wide v0, 0x400000000L

    .line 442
    .line 443
    .line 444
    .line 445
    .line 446
    invoke-static {p0, v0, v1}, Lqev;->B(Ljava/lang/String;J)V

    .line 447
    .line 448
    .line 449
    const-string p0, "SHOW_ONE_HANDED_MODE_SWITCH"

    .line 450
    .line 451
    const-wide v0, 0x800000000L

    .line 452
    .line 453
    .line 454
    .line 455
    .line 456
    invoke-static {p0, v0, v1}, Lqev;->B(Ljava/lang/String;J)V

    .line 457
    .line 458
    .line 459
    const-string p0, "SHOW_EMOJI_SWITCH_KEY"

    .line 460
    .line 461
    const-wide v0, 0x1000000000L

    .line 462
    .line 463
    .line 464
    .line 465
    .line 466
    invoke-static {p0, v0, v1}, Lqev;->B(Ljava/lang/String;J)V

    .line 467
    .line 468
    .line 469
    const-string p0, "EDITOR_EMPTY"

    .line 470
    .line 471
    const-wide v0, 0x2000000000L

    .line 472
    .line 473
    .line 474
    .line 475
    .line 476
    invoke-static {p0, v0, v1}, Lqev;->B(Ljava/lang/String;J)V

    .line 477
    .line 478
    .line 479
    const-string p0, "EMOTICON_AVAILABLE"

    .line 480
    .line 481
    const-wide v0, 0x4000000000L

    .line 482
    .line 483
    .line 484
    .line 485
    .line 486
    invoke-static {p0, v0, v1}, Lqev;->B(Ljava/lang/String;J)V

    .line 487
    .line 488
    .line 489
    const-string p0, "SMART_DICTATION_AVAILABLE"

    .line 490
    .line 491
    const-wide v0, 0x8000000000L

    .line 492
    .line 493
    .line 494
    .line 495
    .line 496
    invoke-static {p0, v0, v1}, Lqev;->B(Ljava/lang/String;J)V

    .line 497
    .line 498
    .line 499
    const-string p0, "NO_IME_PICKER"

    .line 500
    .line 501
    const-wide v0, 0x10000000000L

    .line 502
    .line 503
    .line 504
    .line 505
    .line 506
    invoke-static {p0, v0, v1}, Lqev;->B(Ljava/lang/String;J)V

    .line 507
    .line 508
    .line 509
    const-string p0, "CAPS"

    .line 510
    .line 511
    const-wide v0, 0x20000000000L

    .line 512
    .line 513
    .line 514
    .line 515
    .line 516
    invoke-static {p0, v0, v1}, Lqev;->B(Ljava/lang/String;J)V

    .line 517
    .line 518
    .line 519
    const-string p0, "CAPS_LOCK_MASK"

    .line 520
    .line 521
    const-wide v0, 0x40000000000L

    .line 522
    .line 523
    .line 524
    .line 525
    .line 526
    invoke-static {p0, v0, v1}, Lqev;->B(Ljava/lang/String;J)V

    .line 527
    .line 528
    .line 529
    const-string p0, "CAPS_LOCK"

    .line 530
    .line 531
    const-wide v0, 0x60000000000L

    .line 532
    .line 533
    .line 534
    .line 535
    .line 536
    invoke-static {p0, v0, v1}, Lqev;->B(Ljava/lang/String;J)V

    .line 537
    .line 538
    .line 539
    const-string p0, "SECONDARY_ACTION_SEND"

    .line 540
    .line 541
    const-wide v0, 0x80000000000L

    .line 542
    .line 543
    .line 544
    .line 545
    .line 546
    invoke-static {p0, v0, v1}, Lqev;->B(Ljava/lang/String;J)V

    .line 547
    .line 548
    .line 549
    const-string p0, "ALTGR"

    .line 550
    .line 551
    const-wide v0, 0x100000000000L

    .line 552
    .line 553
    .line 554
    .line 555
    .line 556
    invoke-static {p0, v0, v1}, Lqev;->B(Ljava/lang/String;J)V

    .line 557
    .line 558
    .line 559
    const-string p0, "CTRL_LOCK_MASK"

    .line 560
    .line 561
    const-wide v0, 0x200000000000L

    .line 562
    .line 563
    .line 564
    .line 565
    .line 566
    invoke-static {p0, v0, v1}, Lqev;->B(Ljava/lang/String;J)V

    .line 567
    .line 568
    .line 569
    const-string p0, "CTRL_LOCK"

    .line 570
    .line 571
    const-wide v0, 0x200000000008L

    .line 572
    .line 573
    .line 574
    .line 575
    .line 576
    invoke-static {p0, v0, v1}, Lqev;->B(Ljava/lang/String;J)V

    .line 577
    .line 578
    .line 579
    const-string p0, "ALT_LOCK_MASK"

    .line 580
    .line 581
    const-wide v0, 0x400000000000L

    .line 582
    .line 583
    .line 584
    .line 585
    .line 586
    invoke-static {p0, v0, v1}, Lqev;->B(Ljava/lang/String;J)V

    .line 587
    .line 588
    .line 589
    const-string p0, "ALT_LOCK"

    .line 590
    .line 591
    const-wide v0, 0x400000000004L

    .line 592
    .line 593
    .line 594
    .line 595
    .line 596
    invoke-static {p0, v0, v1}, Lqev;->B(Ljava/lang/String;J)V

    .line 597
    .line 598
    .line 599
    const-string p0, "ALTGR_LOCK_MASK"

    .line 600
    .line 601
    const-wide v0, 0x800000000000L

    .line 602
    .line 603
    .line 604
    .line 605
    .line 606
    invoke-static {p0, v0, v1}, Lqev;->B(Ljava/lang/String;J)V

    .line 607
    .line 608
    .line 609
    const-string p0, "ALTGR_LOCK"

    .line 610
    .line 611
    const-wide v0, 0x900000000000L

    .line 612
    .line 613
    .line 614
    .line 615
    .line 616
    invoke-static {p0, v0, v1}, Lqev;->B(Ljava/lang/String;J)V

    .line 617
    .line 618
    .line 619
    const-string p0, "META_LOCK_MASK"

    .line 620
    .line 621
    const-wide/high16 v0, 0x1000000000000L

    .line 622
    .line 623
    invoke-static {p0, v0, v1}, Lqev;->B(Ljava/lang/String;J)V

    .line 624
    .line 625
    .line 626
    const-string p0, "META_LOCK"

    .line 627
    .line 628
    const-wide v0, 0x1000000000010L

    .line 629
    .line 630
    .line 631
    .line 632
    .line 633
    invoke-static {p0, v0, v1}, Lqev;->B(Ljava/lang/String;J)V

    .line 634
    .line 635
    .line 636
    const-string p0, "FUNCTION"

    .line 637
    .line 638
    const-wide/high16 v0, 0x2000000000000L

    .line 639
    .line 640
    invoke-static {p0, v0, v1}, Lqev;->B(Ljava/lang/String;J)V

    .line 641
    .line 642
    .line 643
    const-string p0, "NUMBER_ROW_VISIBLE"

    .line 644
    .line 645
    const-wide/high16 v0, 0x4000000000000L

    .line 646
    .line 647
    invoke-static {p0, v0, v1}, Lqev;->B(Ljava/lang/String;J)V

    .line 648
    .line 649
    .line 650
    const-string p0, "IME_ACTION_HIGHLIGHTED"

    .line 651
    .line 652
    const-wide/high16 v0, 0x8000000000000L

    .line 653
    .line 654
    invoke-static {p0, v0, v1}, Lqev;->B(Ljava/lang/String;J)V

    .line 655
    .line 656
    .line 657
    const-string p0, "UNDO_AVAILABLE"

    .line 658
    .line 659
    const-wide/high16 v0, 0x10000000000000L

    .line 660
    .line 661
    invoke-static {p0, v0, v1}, Lqev;->B(Ljava/lang/String;J)V

    .line 662
    .line 663
    .line 664
    const-string p0, "SHUANGPIN_MS_ZIGUANG"

    .line 665
    .line 666
    const-wide/high16 v0, 0x20000000000000L

    .line 667
    .line 668
    invoke-static {p0, v0, v1}, Lqev;->B(Ljava/lang/String;J)V

    .line 669
    .line 670
    .line 671
    const-string p0, "SINGLE_CHARACTER_CANDIDATE"

    .line 672
    .line 673
    const-wide/high16 v0, 0x40000000000000L

    .line 674
    .line 675
    invoke-static {p0, v0, v1}, Lqev;->B(Ljava/lang/String;J)V

    .line 676
    .line 677
    .line 678
    const-string p0, "FIRST_TONE_ON"

    .line 679
    .line 680
    const-wide/high16 v0, 0x80000000000000L

    .line 681
    .line 682
    invoke-static {p0, v0, v1}, Lqev;->B(Ljava/lang/String;J)V

    .line 683
    .line 684
    .line 685
    const-string p0, "SHOW_SWITCH_TO_HANDWRITING_BUTTON"

    .line 686
    .line 687
    const-wide/high16 v0, 0x100000000000000L

    .line 688
    .line 689
    invoke-static {p0, v0, v1}, Lqev;->B(Ljava/lang/String;J)V

    .line 690
    .line 691
    .line 692
    sget-object p0, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 693
    .line 694
    return-object p0
.end method
