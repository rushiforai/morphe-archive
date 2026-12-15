.class public final Lspr;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Ljava/util/Map;

.field public static final b:Lvki;


# direct methods
.method static constructor <clinit>()V
    .locals 22

    .line 1
    new-instance v0, Lvki;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    sput-object v0, Lspr;->b:Lvki;

    .line 7
    .line 8
    const/16 v0, 0x8

    .line 9
    .line 10
    new-array v0, v0, [Lactk;

    .line 11
    .line 12
    const/4 v1, 0x7

    .line 13
    new-array v2, v1, [Lspm;

    .line 14
    .line 15
    new-instance v3, Lspm;

    .line 16
    .line 17
    const-string v4, "en"

    .line 18
    .line 19
    const-string v5, "punctuation_model.tflite"

    .line 20
    .line 21
    invoke-static {v4, v5}, Lvki;->bg(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 22
    .line 23
    .line 24
    move-result-object v6

    .line 25
    const-string v7, "https://dl.google.com/gboard/klp/experiment/smartdictation/en/punctuation_model.tflite"

    .line 26
    .line 27
    const-string v8, "e847ad6695b82a78c9bb5fd8c170fc37677ab185"

    .line 28
    .line 29
    invoke-direct {v3, v6, v7, v8}, Lspm;-><init>(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)V

    .line 30
    .line 31
    .line 32
    const/4 v6, 0x0

    .line 33
    aput-object v3, v2, v6

    .line 34
    .line 35
    new-instance v3, Lspm;

    .line 36
    .line 37
    const-string v7, "capitalization_model.tflite"

    .line 38
    .line 39
    invoke-static {v4, v7}, Lvki;->bg(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 40
    .line 41
    .line 42
    move-result-object v8

    .line 43
    const-string v9, "https://dl.google.com/gboard/klp/experiment/smartdictation/en/capitalization_model.tflite"

    .line 44
    .line 45
    const-string v10, "b2893cc40b1ce2b56bfbb3ed050d768bf6d2bf42"

    .line 46
    .line 47
    invoke-direct {v3, v8, v9, v10}, Lspm;-><init>(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)V

    .line 48
    .line 49
    .line 50
    const/4 v8, 0x1

    .line 51
    aput-object v3, v2, v8

    .line 52
    .line 53
    new-instance v3, Lspm;

    .line 54
    .line 55
    const-string v9, "capitalization_vocab.txt"

    .line 56
    .line 57
    invoke-static {v4, v9}, Lvki;->bg(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 58
    .line 59
    .line 60
    move-result-object v10

    .line 61
    const-string v11, "https://dl.google.com/gboard/klp/experiment/smartdictation/en/capitalization_vocab.txt"

    .line 62
    .line 63
    const-string v12, "c906e9aa38c92b4d5034e89b174b7fbaf5d7bfcb"

    .line 64
    .line 65
    invoke-direct {v3, v10, v11, v12}, Lspm;-><init>(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)V

    .line 66
    .line 67
    .line 68
    const/4 v10, 0x2

    .line 69
    aput-object v3, v2, v10

    .line 70
    .line 71
    new-instance v3, Lspm;

    .line 72
    .line 73
    const-string v11, "spoken_punctuation_model.tflite"

    .line 74
    .line 75
    invoke-static {v4, v11}, Lvki;->bg(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 76
    .line 77
    .line 78
    move-result-object v12

    .line 79
    const-string v13, "https://dl.google.com/gboard/klp/experiment/smartdictation/en/spoken_punctuation_model.tflite"

    .line 80
    .line 81
    const-string v14, "4702587bb9c90903272c5ba9efb8812cd6e6c407"

    .line 82
    .line 83
    invoke-direct {v3, v12, v13, v14}, Lspm;-><init>(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)V

    .line 84
    .line 85
    .line 86
    const/4 v12, 0x3

    .line 87
    aput-object v3, v2, v12

    .line 88
    .line 89
    new-instance v3, Lspm;

    .line 90
    .line 91
    const-string v13, "spoken_punctuation_config.binarypb"

    .line 92
    .line 93
    invoke-static {v4, v13}, Lvki;->bg(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 94
    .line 95
    .line 96
    move-result-object v14

    .line 97
    const-string v15, "https://dl.google.com/gboard/klp/experiment/smartdictation/en/spoken_punctuation_config.binarypb"

    .line 98
    .line 99
    move/from16 v16, v6

    .line 100
    .line 101
    const-string v6, "445e2c6fb66144e46c19eaf05a68ed57b353c661"

    .line 102
    .line 103
    invoke-direct {v3, v14, v15, v6}, Lspm;-><init>(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)V

    .line 104
    .line 105
    .line 106
    const/4 v6, 0x4

    .line 107
    aput-object v3, v2, v6

    .line 108
    .line 109
    new-instance v3, Lspm;

    .line 110
    .line 111
    const-string v14, "spoken_emojis_patterns.binarypb"

    .line 112
    .line 113
    invoke-static {v4, v14}, Lvki;->bg(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 114
    .line 115
    .line 116
    move-result-object v15

    .line 117
    move/from16 v17, v8

    .line 118
    .line 119
    const-string v8, "https://dl.google.com/gboard/klp/experiment/smartdictation/en/spoken_emojis_patterns.binarypb"

    .line 120
    .line 121
    move/from16 v18, v10

    .line 122
    .line 123
    const-string v10, "1bb2da6838b9ede0fe3c73903c3ceb310260620e"

    .line 124
    .line 125
    invoke-direct {v3, v15, v8, v10}, Lspm;-><init>(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)V

    .line 126
    .line 127
    .line 128
    const/4 v8, 0x5

    .line 129
    aput-object v3, v2, v8

    .line 130
    .line 131
    new-instance v3, Lspm;

    .line 132
    .line 133
    const-string v10, "corrections_query_alternatives.binarypb"

    .line 134
    .line 135
    invoke-static {v4, v10}, Lvki;->bg(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 136
    .line 137
    .line 138
    move-result-object v15

    .line 139
    move/from16 v19, v8

    .line 140
    .line 141
    const-string v8, "https://dl.google.com/gboard/klp/experiment/smartdictation/en/corrections_query_alternatives.binarypb"

    .line 142
    .line 143
    move/from16 v20, v12

    .line 144
    .line 145
    const-string v12, "c120c1a858df66aa9360d06a48062b7104cb7126"

    .line 146
    .line 147
    invoke-direct {v3, v15, v8, v12}, Lspm;-><init>(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)V

    .line 148
    .line 149
    .line 150
    const/4 v8, 0x6

    .line 151
    aput-object v3, v2, v8

    .line 152
    .line 153
    invoke-static {v2}, Lzws;->al([Ljava/lang/Object;)Ljava/util/List;

    .line 154
    .line 155
    .line 156
    move-result-object v2

    .line 157
    new-instance v3, Lactk;

    .line 158
    .line 159
    invoke-direct {v3, v4, v2}, Lactk;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 160
    .line 161
    .line 162
    aput-object v3, v0, v16

    .line 163
    .line 164
    new-array v2, v1, [Lspm;

    .line 165
    .line 166
    new-instance v3, Lspm;

    .line 167
    .line 168
    const-string v4, "de"

    .line 169
    .line 170
    invoke-static {v4, v5}, Lvki;->bg(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 171
    .line 172
    .line 173
    move-result-object v12

    .line 174
    const-string v15, "https://dl.google.com/gboard/klp/experiment/smartdictation/de/punctuation_model.tflite"

    .line 175
    .line 176
    move/from16 v21, v8

    .line 177
    .line 178
    const-string v8, "bcd213e26afa216289e0f9b5010b13b9e3933522"

    .line 179
    .line 180
    invoke-direct {v3, v12, v15, v8}, Lspm;-><init>(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)V

    .line 181
    .line 182
    .line 183
    aput-object v3, v2, v16

    .line 184
    .line 185
    new-instance v3, Lspm;

    .line 186
    .line 187
    invoke-static {v4, v7}, Lvki;->bg(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 188
    .line 189
    .line 190
    move-result-object v8

    .line 191
    const-string v12, "https://dl.google.com/gboard/klp/experiment/smartdictation/de/capitalization_model.tflite"

    .line 192
    .line 193
    const-string v15, "dec78157b9020783e4de19e750dc73d180583058"

    .line 194
    .line 195
    invoke-direct {v3, v8, v12, v15}, Lspm;-><init>(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)V

    .line 196
    .line 197
    .line 198
    aput-object v3, v2, v17

    .line 199
    .line 200
    new-instance v3, Lspm;

    .line 201
    .line 202
    invoke-static {v4, v9}, Lvki;->bg(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 203
    .line 204
    .line 205
    move-result-object v8

    .line 206
    const-string v12, "https://dl.google.com/gboard/klp/experiment/smartdictation/de/capitalization_vocab.txt"

    .line 207
    .line 208
    const-string v15, "7f3c7af52946e3dc59d356219c653a1c9e562a95"

    .line 209
    .line 210
    invoke-direct {v3, v8, v12, v15}, Lspm;-><init>(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)V

    .line 211
    .line 212
    .line 213
    aput-object v3, v2, v18

    .line 214
    .line 215
    new-instance v3, Lspm;

    .line 216
    .line 217
    invoke-static {v4, v11}, Lvki;->bg(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 218
    .line 219
    .line 220
    move-result-object v8

    .line 221
    const-string v12, "https://dl.google.com/gboard/klp/experiment/smartdictation/de/spoken_punctuation_model.tflite"

    .line 222
    .line 223
    const-string v15, "52993b2fe8e6475e26ddfd75d3abd6e4e8f8d8e2"

    .line 224
    .line 225
    invoke-direct {v3, v8, v12, v15}, Lspm;-><init>(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)V

    .line 226
    .line 227
    .line 228
    aput-object v3, v2, v20

    .line 229
    .line 230
    new-instance v3, Lspm;

    .line 231
    .line 232
    invoke-static {v4, v13}, Lvki;->bg(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 233
    .line 234
    .line 235
    move-result-object v8

    .line 236
    const-string v12, "https://dl.google.com/gboard/klp/experiment/smartdictation/de/spoken_punctuation_config.binarypb"

    .line 237
    .line 238
    const-string v15, "7de0df508d34970eb71f9cc2e16cabd07e0a1b06"

    .line 239
    .line 240
    invoke-direct {v3, v8, v12, v15}, Lspm;-><init>(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)V

    .line 241
    .line 242
    .line 243
    aput-object v3, v2, v6

    .line 244
    .line 245
    new-instance v3, Lspm;

    .line 246
    .line 247
    invoke-static {v4, v14}, Lvki;->bg(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 248
    .line 249
    .line 250
    move-result-object v8

    .line 251
    const-string v12, "https://dl.google.com/gboard/klp/experiment/smartdictation/de/spoken_emojis_patterns.binarypb"

    .line 252
    .line 253
    const-string v15, "e90e03584fbd7b39b87e785f9026d9e0bcd1d752"

    .line 254
    .line 255
    invoke-direct {v3, v8, v12, v15}, Lspm;-><init>(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)V

    .line 256
    .line 257
    .line 258
    aput-object v3, v2, v19

    .line 259
    .line 260
    new-instance v3, Lspm;

    .line 261
    .line 262
    invoke-static {v4, v10}, Lvki;->bg(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 263
    .line 264
    .line 265
    move-result-object v8

    .line 266
    const-string v12, "https://dl.google.com/gboard/klp/experiment/smartdictation/de/corrections_query_alternatives.binarypb"

    .line 267
    .line 268
    const-string v15, "e8ee943edbd43e0d22a8151de15377b3ce138f82"

    .line 269
    .line 270
    invoke-direct {v3, v8, v12, v15}, Lspm;-><init>(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)V

    .line 271
    .line 272
    .line 273
    aput-object v3, v2, v21

    .line 274
    .line 275
    invoke-static {v2}, Lzws;->al([Ljava/lang/Object;)Ljava/util/List;

    .line 276
    .line 277
    .line 278
    move-result-object v2

    .line 279
    new-instance v3, Lactk;

    .line 280
    .line 281
    invoke-direct {v3, v4, v2}, Lactk;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 282
    .line 283
    .line 284
    aput-object v3, v0, v17

    .line 285
    .line 286
    new-array v2, v6, [Lspm;

    .line 287
    .line 288
    new-instance v3, Lspm;

    .line 289
    .line 290
    const-string v4, "ja"

    .line 291
    .line 292
    invoke-static {v4, v5}, Lvki;->bg(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 293
    .line 294
    .line 295
    move-result-object v8

    .line 296
    const-string v12, "https://dl.google.com/gboard/klp/experiment/smartdictation/ja/punctuation_model.tflite"

    .line 297
    .line 298
    const-string v15, "4d5d3a086550c1917d4e90f699cde1b9d42ac920"

    .line 299
    .line 300
    invoke-direct {v3, v8, v12, v15}, Lspm;-><init>(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)V

    .line 301
    .line 302
    .line 303
    aput-object v3, v2, v16

    .line 304
    .line 305
    new-instance v3, Lspm;

    .line 306
    .line 307
    invoke-static {v4, v11}, Lvki;->bg(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 308
    .line 309
    .line 310
    move-result-object v8

    .line 311
    const-string v12, "https://dl.google.com/gboard/klp/experiment/smartdictation/ja/spoken_punctuation_model.tflite"

    .line 312
    .line 313
    const-string v15, "29d1574c6ec818e84c0644f84f31421dd34711af"

    .line 314
    .line 315
    invoke-direct {v3, v8, v12, v15}, Lspm;-><init>(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)V

    .line 316
    .line 317
    .line 318
    aput-object v3, v2, v17

    .line 319
    .line 320
    new-instance v3, Lspm;

    .line 321
    .line 322
    invoke-static {v4, v13}, Lvki;->bg(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 323
    .line 324
    .line 325
    move-result-object v8

    .line 326
    const-string v12, "https://dl.google.com/gboard/klp/experiment/smartdictation/ja/spoken_punctuation_config.binarypb"

    .line 327
    .line 328
    const-string v15, "f45a5057ea4323a51259e2c21a9df019ac8bdbc8"

    .line 329
    .line 330
    invoke-direct {v3, v8, v12, v15}, Lspm;-><init>(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)V

    .line 331
    .line 332
    .line 333
    aput-object v3, v2, v18

    .line 334
    .line 335
    new-instance v3, Lspm;

    .line 336
    .line 337
    invoke-static {v4, v14}, Lvki;->bg(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 338
    .line 339
    .line 340
    move-result-object v8

    .line 341
    const-string v12, "https://dl.google.com/gboard/klp/experiment/smartdictation/ja/spoken_emojis_patterns.binarypb"

    .line 342
    .line 343
    const-string v15, "29ea5d3cdbe9122096f6fd47f83ad68072ed18e9"

    .line 344
    .line 345
    invoke-direct {v3, v8, v12, v15}, Lspm;-><init>(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)V

    .line 346
    .line 347
    .line 348
    aput-object v3, v2, v20

    .line 349
    .line 350
    invoke-static {v2}, Lzws;->al([Ljava/lang/Object;)Ljava/util/List;

    .line 351
    .line 352
    .line 353
    move-result-object v2

    .line 354
    new-instance v3, Lactk;

    .line 355
    .line 356
    invoke-direct {v3, v4, v2}, Lactk;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 357
    .line 358
    .line 359
    aput-object v3, v0, v18

    .line 360
    .line 361
    new-array v2, v1, [Lspm;

    .line 362
    .line 363
    new-instance v3, Lspm;

    .line 364
    .line 365
    const-string v4, "es"

    .line 366
    .line 367
    invoke-static {v4, v5}, Lvki;->bg(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 368
    .line 369
    .line 370
    move-result-object v8

    .line 371
    const-string v12, "https://dl.google.com/gboard/klp/experiment/smartdictation/es/punctuation_model.tflite"

    .line 372
    .line 373
    const-string v15, "4d041247c241c4d342d2af23e7c3a1a5311bc7aa"

    .line 374
    .line 375
    invoke-direct {v3, v8, v12, v15}, Lspm;-><init>(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)V

    .line 376
    .line 377
    .line 378
    aput-object v3, v2, v16

    .line 379
    .line 380
    new-instance v3, Lspm;

    .line 381
    .line 382
    invoke-static {v4, v7}, Lvki;->bg(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 383
    .line 384
    .line 385
    move-result-object v8

    .line 386
    const-string v12, "https://dl.google.com/gboard/klp/experiment/smartdictation/es/capitalization_model.tflite"

    .line 387
    .line 388
    const-string v15, "f04b98d1c36986f8da2671392db85cad0c453fbc"

    .line 389
    .line 390
    invoke-direct {v3, v8, v12, v15}, Lspm;-><init>(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)V

    .line 391
    .line 392
    .line 393
    aput-object v3, v2, v17

    .line 394
    .line 395
    new-instance v3, Lspm;

    .line 396
    .line 397
    invoke-static {v4, v9}, Lvki;->bg(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 398
    .line 399
    .line 400
    move-result-object v8

    .line 401
    const-string v12, "https://dl.google.com/gboard/klp/experiment/smartdictation/es/capitalization_vocab.txt"

    .line 402
    .line 403
    const-string v15, "2ac12577a3121f6dcfbac837fad7bcbf10189f3d"

    .line 404
    .line 405
    invoke-direct {v3, v8, v12, v15}, Lspm;-><init>(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)V

    .line 406
    .line 407
    .line 408
    aput-object v3, v2, v18

    .line 409
    .line 410
    new-instance v3, Lspm;

    .line 411
    .line 412
    invoke-static {v4, v11}, Lvki;->bg(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 413
    .line 414
    .line 415
    move-result-object v8

    .line 416
    const-string v12, "https://dl.google.com/gboard/klp/experiment/smartdictation/es/spoken_punctuation_model.tflite"

    .line 417
    .line 418
    const-string v15, "20a62578fbdf7de059b9fd978d5e2548e3a5cffb"

    .line 419
    .line 420
    invoke-direct {v3, v8, v12, v15}, Lspm;-><init>(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)V

    .line 421
    .line 422
    .line 423
    aput-object v3, v2, v20

    .line 424
    .line 425
    new-instance v3, Lspm;

    .line 426
    .line 427
    invoke-static {v4, v13}, Lvki;->bg(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 428
    .line 429
    .line 430
    move-result-object v8

    .line 431
    const-string v12, "https://dl.google.com/gboard/klp/experiment/smartdictation/es/spoken_punctuation_config.binarypb"

    .line 432
    .line 433
    const-string v15, "0759b2e795e6e649bb296ac650c60ae9dc8b0c6b"

    .line 434
    .line 435
    invoke-direct {v3, v8, v12, v15}, Lspm;-><init>(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)V

    .line 436
    .line 437
    .line 438
    aput-object v3, v2, v6

    .line 439
    .line 440
    new-instance v3, Lspm;

    .line 441
    .line 442
    invoke-static {v4, v14}, Lvki;->bg(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 443
    .line 444
    .line 445
    move-result-object v8

    .line 446
    const-string v12, "https://dl.google.com/gboard/klp/experiment/smartdictation/es/spoken_emojis_patterns.binarypb"

    .line 447
    .line 448
    const-string v15, "b3e315c964e18789e457286095125967a5f1b521"

    .line 449
    .line 450
    invoke-direct {v3, v8, v12, v15}, Lspm;-><init>(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)V

    .line 451
    .line 452
    .line 453
    aput-object v3, v2, v19

    .line 454
    .line 455
    new-instance v3, Lspm;

    .line 456
    .line 457
    invoke-static {v4, v10}, Lvki;->bg(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 458
    .line 459
    .line 460
    move-result-object v8

    .line 461
    const-string v12, "https://dl.google.com/gboard/klp/experiment/smartdictation/es/corrections_query_alternatives.binarypb"

    .line 462
    .line 463
    const-string v15, "02444d0b230c26c0fa9b4f36af59744e6f30ac9b"

    .line 464
    .line 465
    invoke-direct {v3, v8, v12, v15}, Lspm;-><init>(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)V

    .line 466
    .line 467
    .line 468
    aput-object v3, v2, v21

    .line 469
    .line 470
    invoke-static {v2}, Lzws;->al([Ljava/lang/Object;)Ljava/util/List;

    .line 471
    .line 472
    .line 473
    move-result-object v2

    .line 474
    new-instance v3, Lactk;

    .line 475
    .line 476
    invoke-direct {v3, v4, v2}, Lactk;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 477
    .line 478
    .line 479
    aput-object v3, v0, v20

    .line 480
    .line 481
    new-array v2, v1, [Lspm;

    .line 482
    .line 483
    new-instance v3, Lspm;

    .line 484
    .line 485
    const-string v4, "fr"

    .line 486
    .line 487
    invoke-static {v4, v5}, Lvki;->bg(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 488
    .line 489
    .line 490
    move-result-object v8

    .line 491
    const-string v12, "https://dl.google.com/gboard/klp/experiment/smartdictation/fr/punctuation_model.tflite"

    .line 492
    .line 493
    const-string v15, "873df4a684493ebe5bd98b059c2608e3a5ca9521"

    .line 494
    .line 495
    invoke-direct {v3, v8, v12, v15}, Lspm;-><init>(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)V

    .line 496
    .line 497
    .line 498
    aput-object v3, v2, v16

    .line 499
    .line 500
    new-instance v3, Lspm;

    .line 501
    .line 502
    invoke-static {v4, v7}, Lvki;->bg(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 503
    .line 504
    .line 505
    move-result-object v8

    .line 506
    const-string v12, "https://dl.google.com/gboard/klp/experiment/smartdictation/fr/capitalization_model.tflite"

    .line 507
    .line 508
    const-string v15, "a1125f7d5032f6670ce7bd7b22e383ecca72d2ff"

    .line 509
    .line 510
    invoke-direct {v3, v8, v12, v15}, Lspm;-><init>(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)V

    .line 511
    .line 512
    .line 513
    aput-object v3, v2, v17

    .line 514
    .line 515
    new-instance v3, Lspm;

    .line 516
    .line 517
    invoke-static {v4, v9}, Lvki;->bg(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 518
    .line 519
    .line 520
    move-result-object v8

    .line 521
    const-string v12, "https://dl.google.com/gboard/klp/experiment/smartdictation/fr/capitalization_vocab.txt"

    .line 522
    .line 523
    const-string v15, "736de9e094ebc14a832e8ddeaf0c671dbe0730f2"

    .line 524
    .line 525
    invoke-direct {v3, v8, v12, v15}, Lspm;-><init>(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)V

    .line 526
    .line 527
    .line 528
    aput-object v3, v2, v18

    .line 529
    .line 530
    new-instance v3, Lspm;

    .line 531
    .line 532
    invoke-static {v4, v11}, Lvki;->bg(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 533
    .line 534
    .line 535
    move-result-object v8

    .line 536
    const-string v12, "https://dl.google.com/gboard/klp/experiment/smartdictation/fr/spoken_punctuation_model.tflite"

    .line 537
    .line 538
    const-string v15, "215e24345600f2958cc9810bd8226f0a1aaa73c7"

    .line 539
    .line 540
    invoke-direct {v3, v8, v12, v15}, Lspm;-><init>(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)V

    .line 541
    .line 542
    .line 543
    aput-object v3, v2, v20

    .line 544
    .line 545
    new-instance v3, Lspm;

    .line 546
    .line 547
    invoke-static {v4, v13}, Lvki;->bg(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 548
    .line 549
    .line 550
    move-result-object v8

    .line 551
    const-string v12, "https://dl.google.com/gboard/klp/experiment/smartdictation/fr/spoken_punctuation_config.binarypb"

    .line 552
    .line 553
    const-string v15, "93c48fbc9c8687d06cc29eed198f5ca439e9c07d"

    .line 554
    .line 555
    invoke-direct {v3, v8, v12, v15}, Lspm;-><init>(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)V

    .line 556
    .line 557
    .line 558
    aput-object v3, v2, v6

    .line 559
    .line 560
    new-instance v3, Lspm;

    .line 561
    .line 562
    invoke-static {v4, v14}, Lvki;->bg(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 563
    .line 564
    .line 565
    move-result-object v8

    .line 566
    const-string v12, "https://dl.google.com/gboard/klp/experiment/smartdictation/fr/spoken_emojis_patterns.binarypb"

    .line 567
    .line 568
    const-string v15, "e06b000879c6c271e985bd32b44c8e805b122a08"

    .line 569
    .line 570
    invoke-direct {v3, v8, v12, v15}, Lspm;-><init>(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)V

    .line 571
    .line 572
    .line 573
    aput-object v3, v2, v19

    .line 574
    .line 575
    new-instance v3, Lspm;

    .line 576
    .line 577
    invoke-static {v4, v10}, Lvki;->bg(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 578
    .line 579
    .line 580
    move-result-object v8

    .line 581
    const-string v12, "https://dl.google.com/gboard/klp/experiment/smartdictation/fr/corrections_query_alternatives.binarypb"

    .line 582
    .line 583
    const-string v15, "c8324acef8ee0f387c7d1d53845a12d30d3f76db"

    .line 584
    .line 585
    invoke-direct {v3, v8, v12, v15}, Lspm;-><init>(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)V

    .line 586
    .line 587
    .line 588
    aput-object v3, v2, v21

    .line 589
    .line 590
    invoke-static {v2}, Lzws;->al([Ljava/lang/Object;)Ljava/util/List;

    .line 591
    .line 592
    .line 593
    move-result-object v2

    .line 594
    new-instance v3, Lactk;

    .line 595
    .line 596
    invoke-direct {v3, v4, v2}, Lactk;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 597
    .line 598
    .line 599
    aput-object v3, v0, v6

    .line 600
    .line 601
    new-array v2, v1, [Lspm;

    .line 602
    .line 603
    new-instance v3, Lspm;

    .line 604
    .line 605
    const-string v4, "it"

    .line 606
    .line 607
    invoke-static {v4, v5}, Lvki;->bg(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 608
    .line 609
    .line 610
    move-result-object v8

    .line 611
    const-string v12, "https://dl.google.com/gboard/klp/experiment/smartdictation/it/punctuation_model.tflite"

    .line 612
    .line 613
    const-string v15, "6ed188c43596ce327d6c693915121dccbf9b6f03"

    .line 614
    .line 615
    invoke-direct {v3, v8, v12, v15}, Lspm;-><init>(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)V

    .line 616
    .line 617
    .line 618
    aput-object v3, v2, v16

    .line 619
    .line 620
    new-instance v3, Lspm;

    .line 621
    .line 622
    invoke-static {v4, v7}, Lvki;->bg(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 623
    .line 624
    .line 625
    move-result-object v7

    .line 626
    const-string v8, "https://dl.google.com/gboard/klp/experiment/smartdictation/it/capitalization_model.tflite"

    .line 627
    .line 628
    const-string v12, "d30298f11050eaa751fe2a0b9666d0b75e63ec1a"

    .line 629
    .line 630
    invoke-direct {v3, v7, v8, v12}, Lspm;-><init>(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)V

    .line 631
    .line 632
    .line 633
    aput-object v3, v2, v17

    .line 634
    .line 635
    new-instance v3, Lspm;

    .line 636
    .line 637
    invoke-static {v4, v9}, Lvki;->bg(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 638
    .line 639
    .line 640
    move-result-object v7

    .line 641
    const-string v8, "https://dl.google.com/gboard/klp/experiment/smartdictation/it/capitalization_vocab.txt"

    .line 642
    .line 643
    const-string v9, "45c9bbf8d8fce2e95d2f6b84ee619f28e3b4d41d"

    .line 644
    .line 645
    invoke-direct {v3, v7, v8, v9}, Lspm;-><init>(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)V

    .line 646
    .line 647
    .line 648
    aput-object v3, v2, v18

    .line 649
    .line 650
    new-instance v3, Lspm;

    .line 651
    .line 652
    invoke-static {v4, v11}, Lvki;->bg(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 653
    .line 654
    .line 655
    move-result-object v7

    .line 656
    const-string v8, "https://dl.google.com/gboard/klp/experiment/smartdictation/it/spoken_punctuation_model.tflite"

    .line 657
    .line 658
    const-string v9, "59754a90c2a6c738fb726c3df5adb72328195faf"

    .line 659
    .line 660
    invoke-direct {v3, v7, v8, v9}, Lspm;-><init>(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)V

    .line 661
    .line 662
    .line 663
    aput-object v3, v2, v20

    .line 664
    .line 665
    new-instance v3, Lspm;

    .line 666
    .line 667
    invoke-static {v4, v13}, Lvki;->bg(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 668
    .line 669
    .line 670
    move-result-object v7

    .line 671
    const-string v8, "https://dl.google.com/gboard/klp/experiment/smartdictation/it/spoken_punctuation_config.binarypb"

    .line 672
    .line 673
    const-string v9, "f377a1c9f13b1a4b4ef6014bd0cc09e316f26939"

    .line 674
    .line 675
    invoke-direct {v3, v7, v8, v9}, Lspm;-><init>(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)V

    .line 676
    .line 677
    .line 678
    aput-object v3, v2, v6

    .line 679
    .line 680
    new-instance v3, Lspm;

    .line 681
    .line 682
    invoke-static {v4, v14}, Lvki;->bg(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 683
    .line 684
    .line 685
    move-result-object v6

    .line 686
    const-string v7, "https://dl.google.com/gboard/klp/experiment/smartdictation/it/spoken_emojis_patterns.binarypb"

    .line 687
    .line 688
    const-string v8, "40f59099c88ae0a1d6ff42bd14d62bc1f2d3777a"

    .line 689
    .line 690
    invoke-direct {v3, v6, v7, v8}, Lspm;-><init>(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)V

    .line 691
    .line 692
    .line 693
    aput-object v3, v2, v19

    .line 694
    .line 695
    new-instance v3, Lspm;

    .line 696
    .line 697
    invoke-static {v4, v10}, Lvki;->bg(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 698
    .line 699
    .line 700
    move-result-object v6

    .line 701
    const-string v7, "https://dl.google.com/gboard/klp/experiment/smartdictation/it/corrections_query_alternatives.binarypb"

    .line 702
    .line 703
    const-string v8, "fce03fa31b17ffd80e5de9dc1f444e87f2fd0fce"

    .line 704
    .line 705
    invoke-direct {v3, v6, v7, v8}, Lspm;-><init>(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)V

    .line 706
    .line 707
    .line 708
    aput-object v3, v2, v21

    .line 709
    .line 710
    invoke-static {v2}, Lzws;->al([Ljava/lang/Object;)Ljava/util/List;

    .line 711
    .line 712
    .line 713
    move-result-object v2

    .line 714
    new-instance v3, Lactk;

    .line 715
    .line 716
    invoke-direct {v3, v4, v2}, Lactk;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 717
    .line 718
    .line 719
    aput-object v3, v0, v19

    .line 720
    .line 721
    new-instance v2, Lspm;

    .line 722
    .line 723
    const-string v3, "zh"

    .line 724
    .line 725
    invoke-static {v3, v5}, Lvki;->bg(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 726
    .line 727
    .line 728
    move-result-object v4

    .line 729
    const-string v6, "https://dl.google.com/gboard/klp/experiment/smartdictation/zh/punctuation_model.tflite"

    .line 730
    .line 731
    const-string v7, "a109ecd33c544b712a6f34dbeb0c837669c3a8d8"

    .line 732
    .line 733
    invoke-direct {v2, v4, v6, v7}, Lspm;-><init>(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)V

    .line 734
    .line 735
    .line 736
    invoke-static {v2}, Lzws;->aj(Ljava/lang/Object;)Ljava/util/List;

    .line 737
    .line 738
    .line 739
    move-result-object v2

    .line 740
    new-instance v4, Lactk;

    .line 741
    .line 742
    invoke-direct {v4, v3, v2}, Lactk;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 743
    .line 744
    .line 745
    aput-object v4, v0, v21

    .line 746
    .line 747
    new-instance v2, Lspm;

    .line 748
    .line 749
    const-string v3, "hi"

    .line 750
    .line 751
    invoke-static {v3, v5}, Lvki;->bg(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 752
    .line 753
    .line 754
    move-result-object v3

    .line 755
    const-string v4, "https://dl.google.com/gboard/klp/experiment/smartdictation/hi/punctuation_model.tflite"

    .line 756
    .line 757
    const-string v5, "b29e0eb23ae295201f8dda3f71ff46379b4a3400"

    .line 758
    .line 759
    invoke-direct {v2, v3, v4, v5}, Lspm;-><init>(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)V

    .line 760
    .line 761
    .line 762
    invoke-static {v2}, Lzws;->aj(Ljava/lang/Object;)Ljava/util/List;

    .line 763
    .line 764
    .line 765
    move-result-object v2

    .line 766
    new-instance v3, Lactk;

    .line 767
    .line 768
    const-string v4, "hi"

    .line 769
    .line 770
    invoke-direct {v3, v4, v2}, Lactk;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 771
    .line 772
    .line 773
    aput-object v3, v0, v1

    .line 774
    .line 775
    invoke-static {v0}, Lzws;->aa([Lactk;)Ljava/util/Map;

    .line 776
    .line 777
    .line 778
    move-result-object v0

    .line 779
    sput-object v0, Lspr;->a:Ljava/util/Map;

    .line 780
    .line 781
    return-void
.end method

.method public static final a(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;
    .locals 1

    .line 1
    if-nez p0, :cond_0

    .line 2
    .line 3
    const-string v0, "languageCode"

    .line 4
    .line 5
    invoke-static {v0}, Lacyo;->i(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    :cond_0
    if-nez p1, :cond_1

    .line 9
    .line 10
    const-string v0, "fileId"

    .line 11
    .line 12
    invoke-static {v0}, Lacyo;->i(Ljava/lang/String;)V

    .line 13
    .line 14
    .line 15
    :cond_1
    invoke-static {p0, p1}, Lvki;->bg(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 16
    .line 17
    .line 18
    move-result-object p0

    .line 19
    return-object p0
.end method
