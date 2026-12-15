.class public final Lnuq;
.super Lcij;
.source "PG"


# instance fields
.field final synthetic d:Lcom/google/android/libraries/inputmethod/contentsuggestion/contentfetcher/sqlite/EmojiKitchenDatabase_Impl;


# direct methods
.method public constructor <init>(Lcom/google/android/libraries/inputmethod/contentsuggestion/contentfetcher/sqlite/EmojiKitchenDatabase_Impl;)V
    .locals 2

    .line 1
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lnuq;->d:Lcom/google/android/libraries/inputmethod/contentsuggestion/contentfetcher/sqlite/EmojiKitchenDatabase_Impl;

    .line 5
    .line 6
    const-string p1, "c5d0f89345720d37938444b41f799b79"

    .line 7
    .line 8
    const-string v0, "8671804515eab9349cf42ba14efc9822"

    .line 9
    .line 10
    const/4 v1, 0x3

    .line 11
    invoke-direct {p0, v1, p1, v0}, Lcij;-><init>(ILjava/lang/String;Ljava/lang/String;)V

    .line 12
    .line 13
    .line 14
    return-void
.end method


# virtual methods
.method public final a(Lclq;)V
    .locals 0

    .line 1
    const-string p0, "CREATE TABLE IF NOT EXISTS `emoji_kitchen_images` (`emoji_1` TEXT NOT NULL, `emoji_2` TEXT NOT NULL, `url` TEXT NOT NULL, `width` INTEGER NOT NULL, `height` INTEGER NOT NULL, `size` INTEGER NOT NULL, `is_home_feed` INTEGER NOT NULL, `is_primary_for_emoji_1` INTEGER NOT NULL, `is_primary_for_emoji_2` INTEGER NOT NULL, `is_curated` INTEGER NOT NULL, `popularity` REAL NOT NULL, `emotion_count` INTEGER NOT NULL DEFAULT 0, `animal_count` INTEGER NOT NULL DEFAULT 0, `object_count` INTEGER NOT NULL DEFAULT 0, `visual_appeal` REAL NOT NULL DEFAULT 0.0, `inappropriate_score` REAL NOT NULL DEFAULT 0.0, PRIMARY KEY(`emoji_1`, `emoji_2`))"

    .line 2
    .line 3
    invoke-static {p1, p0}, Lccz;->n(Lclq;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    const-string p0, "CREATE INDEX IF NOT EXISTS `idx_e1_primary` ON `emoji_kitchen_images` (`emoji_1` ASC, `popularity` DESC)"

    .line 7
    .line 8
    invoke-static {p1, p0}, Lccz;->n(Lclq;Ljava/lang/String;)V

    .line 9
    .line 10
    .line 11
    const-string p0, "CREATE INDEX IF NOT EXISTS `idx_e2_primary` ON `emoji_kitchen_images` (`emoji_2` ASC, `popularity` DESC)"

    .line 12
    .line 13
    invoke-static {p1, p0}, Lccz;->n(Lclq;Ljava/lang/String;)V

    .line 14
    .line 15
    .line 16
    const-string p0, "CREATE INDEX IF NOT EXISTS `idx_curated` ON `emoji_kitchen_images` (`popularity` DESC)"

    .line 17
    .line 18
    invoke-static {p1, p0}, Lccz;->n(Lclq;Ljava/lang/String;)V

    .line 19
    .line 20
    .line 21
    const-string p0, "CREATE TABLE IF NOT EXISTS `emoji_kitchen_concept_map` (`concept` TEXT NOT NULL, `popularity` REAL NOT NULL, `emoji_1` TEXT NOT NULL, `emoji_2` TEXT NOT NULL, PRIMARY KEY(`concept`, `popularity`, `emoji_1`, `emoji_2`))"

    .line 22
    .line 23
    invoke-static {p1, p0}, Lccz;->n(Lclq;Ljava/lang/String;)V

    .line 24
    .line 25
    .line 26
    const-string p0, "CREATE TABLE IF NOT EXISTS `animated_emoji_images` (`id` TEXT NOT NULL, `url` TEXT NOT NULL, `width` INTEGER NOT NULL, `height` INTEGER NOT NULL, `size` INTEGER NOT NULL, PRIMARY KEY(`id`))"

    .line 27
    .line 28
    invoke-static {p1, p0}, Lccz;->n(Lclq;Ljava/lang/String;)V

    .line 29
    .line 30
    .line 31
    const-string p0, "CREATE TABLE IF NOT EXISTS room_master_table (id INTEGER PRIMARY KEY,identity_hash TEXT)"

    .line 32
    .line 33
    invoke-static {p1, p0}, Lccz;->n(Lclq;Ljava/lang/String;)V

    .line 34
    .line 35
    .line 36
    const-string p0, "INSERT OR REPLACE INTO room_master_table (id,identity_hash) VALUES(42, \'c5d0f89345720d37938444b41f799b79\')"

    .line 37
    .line 38
    invoke-static {p1, p0}, Lccz;->n(Lclq;Ljava/lang/String;)V

    .line 39
    .line 40
    .line 41
    return-void
.end method

.method public final b(Lclq;)V
    .locals 0

    .line 1
    const-string p0, "DROP TABLE IF EXISTS `emoji_kitchen_images`"

    .line 2
    .line 3
    invoke-static {p1, p0}, Lccz;->n(Lclq;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    const-string p0, "DROP TABLE IF EXISTS `emoji_kitchen_concept_map`"

    .line 7
    .line 8
    invoke-static {p1, p0}, Lccz;->n(Lclq;Ljava/lang/String;)V

    .line 9
    .line 10
    .line 11
    const-string p0, "DROP TABLE IF EXISTS `animated_emoji_images`"

    .line 12
    .line 13
    invoke-static {p1, p0}, Lccz;->n(Lclq;Ljava/lang/String;)V

    .line 14
    .line 15
    .line 16
    return-void
.end method

.method public final c(Lclq;)V
    .locals 0

    .line 1
    iget-object p0, p0, Lnuq;->d:Lcom/google/android/libraries/inputmethod/contentsuggestion/contentfetcher/sqlite/EmojiKitchenDatabase_Impl;

    .line 2
    .line 3
    invoke-virtual {p0, p1}, Lcig;->w(Lclq;)V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final d(Lclq;)V
    .locals 0

    .line 1
    invoke-static {p1}, Lbow;->i(Lclq;)V

    .line 2
    .line 3
    .line 4
    return-void
.end method

.method public final e()V
    .locals 0

    .line 1
    return-void
.end method

.method public final f()V
    .locals 0

    .line 1
    return-void
.end method

.method public final g(Lclq;)Lmoc;
    .locals 24

    .line 1
    move-object/from16 v0, p1

    .line 2
    .line 3
    new-instance v1, Ljava/util/HashMap;

    .line 4
    .line 5
    const/16 v2, 0x10

    .line 6
    .line 7
    invoke-direct {v1, v2}, Ljava/util/HashMap;-><init>(I)V

    .line 8
    .line 9
    .line 10
    new-instance v2, Lckg;

    .line 11
    .line 12
    const/4 v7, 0x0

    .line 13
    const/4 v8, 0x1

    .line 14
    const-string v3, "emoji_1"

    .line 15
    .line 16
    const-string v4, "TEXT"

    .line 17
    .line 18
    const/4 v5, 0x1

    .line 19
    const/4 v6, 0x1

    .line 20
    invoke-direct/range {v2 .. v8}, Lckg;-><init>(Ljava/lang/String;Ljava/lang/String;ZILjava/lang/String;I)V

    .line 21
    .line 22
    .line 23
    const-string v3, "emoji_1"

    .line 24
    .line 25
    invoke-interface {v1, v3, v2}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 26
    .line 27
    .line 28
    new-instance v4, Lckg;

    .line 29
    .line 30
    const/4 v9, 0x0

    .line 31
    const/4 v10, 0x1

    .line 32
    const-string v5, "emoji_2"

    .line 33
    .line 34
    const-string v6, "TEXT"

    .line 35
    .line 36
    const/4 v7, 0x1

    .line 37
    const/4 v8, 0x2

    .line 38
    invoke-direct/range {v4 .. v10}, Lckg;-><init>(Ljava/lang/String;Ljava/lang/String;ZILjava/lang/String;I)V

    .line 39
    .line 40
    .line 41
    const-string v2, "emoji_2"

    .line 42
    .line 43
    invoke-interface {v1, v2, v4}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 44
    .line 45
    .line 46
    new-instance v4, Lckg;

    .line 47
    .line 48
    const-string v5, "url"

    .line 49
    .line 50
    const-string v6, "TEXT"

    .line 51
    .line 52
    const/4 v8, 0x0

    .line 53
    invoke-direct/range {v4 .. v10}, Lckg;-><init>(Ljava/lang/String;Ljava/lang/String;ZILjava/lang/String;I)V

    .line 54
    .line 55
    .line 56
    const-string v5, "url"

    .line 57
    .line 58
    invoke-interface {v1, v5, v4}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 59
    .line 60
    .line 61
    new-instance v6, Lckg;

    .line 62
    .line 63
    const/4 v11, 0x0

    .line 64
    const/4 v12, 0x1

    .line 65
    const-string v7, "width"

    .line 66
    .line 67
    const-string v8, "INTEGER"

    .line 68
    .line 69
    const/4 v9, 0x1

    .line 70
    const/4 v10, 0x0

    .line 71
    invoke-direct/range {v6 .. v12}, Lckg;-><init>(Ljava/lang/String;Ljava/lang/String;ZILjava/lang/String;I)V

    .line 72
    .line 73
    .line 74
    const-string v4, "width"

    .line 75
    .line 76
    invoke-interface {v1, v4, v6}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 77
    .line 78
    .line 79
    new-instance v6, Lckg;

    .line 80
    .line 81
    const-string v7, "height"

    .line 82
    .line 83
    const-string v8, "INTEGER"

    .line 84
    .line 85
    invoke-direct/range {v6 .. v12}, Lckg;-><init>(Ljava/lang/String;Ljava/lang/String;ZILjava/lang/String;I)V

    .line 86
    .line 87
    .line 88
    const-string v7, "height"

    .line 89
    .line 90
    invoke-interface {v1, v7, v6}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 91
    .line 92
    .line 93
    new-instance v8, Lckg;

    .line 94
    .line 95
    const/4 v13, 0x0

    .line 96
    const/4 v14, 0x1

    .line 97
    const-string v9, "size"

    .line 98
    .line 99
    const-string v10, "INTEGER"

    .line 100
    .line 101
    const/4 v11, 0x1

    .line 102
    const/4 v12, 0x0

    .line 103
    invoke-direct/range {v8 .. v14}, Lckg;-><init>(Ljava/lang/String;Ljava/lang/String;ZILjava/lang/String;I)V

    .line 104
    .line 105
    .line 106
    const-string v6, "size"

    .line 107
    .line 108
    invoke-interface {v1, v6, v8}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 109
    .line 110
    .line 111
    new-instance v8, Lckg;

    .line 112
    .line 113
    const-string v9, "is_home_feed"

    .line 114
    .line 115
    const-string v10, "INTEGER"

    .line 116
    .line 117
    invoke-direct/range {v8 .. v14}, Lckg;-><init>(Ljava/lang/String;Ljava/lang/String;ZILjava/lang/String;I)V

    .line 118
    .line 119
    .line 120
    const-string v9, "is_home_feed"

    .line 121
    .line 122
    invoke-interface {v1, v9, v8}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 123
    .line 124
    .line 125
    new-instance v8, Lckg;

    .line 126
    .line 127
    const-string v9, "is_primary_for_emoji_1"

    .line 128
    .line 129
    const-string v10, "INTEGER"

    .line 130
    .line 131
    invoke-direct/range {v8 .. v14}, Lckg;-><init>(Ljava/lang/String;Ljava/lang/String;ZILjava/lang/String;I)V

    .line 132
    .line 133
    .line 134
    const-string v9, "is_primary_for_emoji_1"

    .line 135
    .line 136
    invoke-interface {v1, v9, v8}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 137
    .line 138
    .line 139
    new-instance v8, Lckg;

    .line 140
    .line 141
    const-string v9, "is_primary_for_emoji_2"

    .line 142
    .line 143
    const-string v10, "INTEGER"

    .line 144
    .line 145
    invoke-direct/range {v8 .. v14}, Lckg;-><init>(Ljava/lang/String;Ljava/lang/String;ZILjava/lang/String;I)V

    .line 146
    .line 147
    .line 148
    const-string v9, "is_primary_for_emoji_2"

    .line 149
    .line 150
    invoke-interface {v1, v9, v8}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 151
    .line 152
    .line 153
    new-instance v8, Lckg;

    .line 154
    .line 155
    const-string v9, "is_curated"

    .line 156
    .line 157
    const-string v10, "INTEGER"

    .line 158
    .line 159
    invoke-direct/range {v8 .. v14}, Lckg;-><init>(Ljava/lang/String;Ljava/lang/String;ZILjava/lang/String;I)V

    .line 160
    .line 161
    .line 162
    const-string v9, "is_curated"

    .line 163
    .line 164
    invoke-interface {v1, v9, v8}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 165
    .line 166
    .line 167
    new-instance v8, Lckg;

    .line 168
    .line 169
    const-string v9, "popularity"

    .line 170
    .line 171
    const-string v10, "REAL"

    .line 172
    .line 173
    invoke-direct/range {v8 .. v14}, Lckg;-><init>(Ljava/lang/String;Ljava/lang/String;ZILjava/lang/String;I)V

    .line 174
    .line 175
    .line 176
    const-string v9, "popularity"

    .line 177
    .line 178
    invoke-interface {v1, v9, v8}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 179
    .line 180
    .line 181
    new-instance v10, Lckg;

    .line 182
    .line 183
    const/4 v14, 0x0

    .line 184
    const/16 v16, 0x1

    .line 185
    .line 186
    const-string v11, "emotion_count"

    .line 187
    .line 188
    const-string v12, "INTEGER"

    .line 189
    .line 190
    const/4 v13, 0x1

    .line 191
    const-string v15, "0"

    .line 192
    .line 193
    invoke-direct/range {v10 .. v16}, Lckg;-><init>(Ljava/lang/String;Ljava/lang/String;ZILjava/lang/String;I)V

    .line 194
    .line 195
    .line 196
    const-string v8, "emotion_count"

    .line 197
    .line 198
    invoke-interface {v1, v8, v10}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 199
    .line 200
    .line 201
    new-instance v10, Lckg;

    .line 202
    .line 203
    const-string v11, "animal_count"

    .line 204
    .line 205
    const-string v12, "INTEGER"

    .line 206
    .line 207
    const-string v15, "0"

    .line 208
    .line 209
    invoke-direct/range {v10 .. v16}, Lckg;-><init>(Ljava/lang/String;Ljava/lang/String;ZILjava/lang/String;I)V

    .line 210
    .line 211
    .line 212
    const-string v8, "animal_count"

    .line 213
    .line 214
    invoke-interface {v1, v8, v10}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 215
    .line 216
    .line 217
    new-instance v10, Lckg;

    .line 218
    .line 219
    const-string v11, "object_count"

    .line 220
    .line 221
    const-string v12, "INTEGER"

    .line 222
    .line 223
    const-string v15, "0"

    .line 224
    .line 225
    invoke-direct/range {v10 .. v16}, Lckg;-><init>(Ljava/lang/String;Ljava/lang/String;ZILjava/lang/String;I)V

    .line 226
    .line 227
    .line 228
    const-string v8, "object_count"

    .line 229
    .line 230
    invoke-interface {v1, v8, v10}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 231
    .line 232
    .line 233
    new-instance v10, Lckg;

    .line 234
    .line 235
    const-string v11, "visual_appeal"

    .line 236
    .line 237
    const-string v12, "REAL"

    .line 238
    .line 239
    const-string v15, "0.0"

    .line 240
    .line 241
    invoke-direct/range {v10 .. v16}, Lckg;-><init>(Ljava/lang/String;Ljava/lang/String;ZILjava/lang/String;I)V

    .line 242
    .line 243
    .line 244
    const-string v8, "visual_appeal"

    .line 245
    .line 246
    invoke-interface {v1, v8, v10}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 247
    .line 248
    .line 249
    new-instance v10, Lckg;

    .line 250
    .line 251
    const-string v11, "inappropriate_score"

    .line 252
    .line 253
    const-string v12, "REAL"

    .line 254
    .line 255
    const-string v15, "0.0"

    .line 256
    .line 257
    invoke-direct/range {v10 .. v16}, Lckg;-><init>(Ljava/lang/String;Ljava/lang/String;ZILjava/lang/String;I)V

    .line 258
    .line 259
    .line 260
    const-string v8, "inappropriate_score"

    .line 261
    .line 262
    invoke-interface {v1, v8, v10}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 263
    .line 264
    .line 265
    new-instance v8, Ljava/util/HashSet;

    .line 266
    .line 267
    const/4 v10, 0x0

    .line 268
    invoke-direct {v8, v10}, Ljava/util/HashSet;-><init>(I)V

    .line 269
    .line 270
    .line 271
    new-instance v11, Ljava/util/HashSet;

    .line 272
    .line 273
    const/4 v12, 0x3

    .line 274
    invoke-direct {v11, v12}, Ljava/util/HashSet;-><init>(I)V

    .line 275
    .line 276
    .line 277
    new-instance v12, Lcki;

    .line 278
    .line 279
    filled-new-array {v3, v9}, [Ljava/lang/String;

    .line 280
    .line 281
    .line 282
    move-result-object v13

    .line 283
    invoke-static {v13}, Ljava/util/Arrays;->asList([Ljava/lang/Object;)Ljava/util/List;

    .line 284
    .line 285
    .line 286
    move-result-object v13

    .line 287
    const-string v14, "ASC"

    .line 288
    .line 289
    const-string v15, "DESC"

    .line 290
    .line 291
    filled-new-array {v14, v15}, [Ljava/lang/String;

    .line 292
    .line 293
    .line 294
    move-result-object v16

    .line 295
    move-object/from16 p0, v6

    .line 296
    .line 297
    invoke-static/range {v16 .. v16}, Ljava/util/Arrays;->asList([Ljava/lang/Object;)Ljava/util/List;

    .line 298
    .line 299
    .line 300
    move-result-object v6

    .line 301
    move-object/from16 v16, v7

    .line 302
    .line 303
    const-string v7, "idx_e1_primary"

    .line 304
    .line 305
    invoke-direct {v12, v7, v10, v13, v6}, Lcki;-><init>(Ljava/lang/String;ZLjava/util/List;Ljava/util/List;)V

    .line 306
    .line 307
    .line 308
    invoke-interface {v11, v12}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    .line 309
    .line 310
    .line 311
    new-instance v6, Lcki;

    .line 312
    .line 313
    filled-new-array {v2, v9}, [Ljava/lang/String;

    .line 314
    .line 315
    .line 316
    move-result-object v7

    .line 317
    invoke-static {v7}, Ljava/util/Arrays;->asList([Ljava/lang/Object;)Ljava/util/List;

    .line 318
    .line 319
    .line 320
    move-result-object v7

    .line 321
    filled-new-array {v14, v15}, [Ljava/lang/String;

    .line 322
    .line 323
    .line 324
    move-result-object v12

    .line 325
    invoke-static {v12}, Ljava/util/Arrays;->asList([Ljava/lang/Object;)Ljava/util/List;

    .line 326
    .line 327
    .line 328
    move-result-object v12

    .line 329
    const-string v13, "idx_e2_primary"

    .line 330
    .line 331
    invoke-direct {v6, v13, v10, v7, v12}, Lcki;-><init>(Ljava/lang/String;ZLjava/util/List;Ljava/util/List;)V

    .line 332
    .line 333
    .line 334
    invoke-interface {v11, v6}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    .line 335
    .line 336
    .line 337
    new-instance v6, Lcki;

    .line 338
    .line 339
    filled-new-array {v9}, [Ljava/lang/String;

    .line 340
    .line 341
    .line 342
    move-result-object v7

    .line 343
    invoke-static {v7}, Ljava/util/Arrays;->asList([Ljava/lang/Object;)Ljava/util/List;

    .line 344
    .line 345
    .line 346
    move-result-object v7

    .line 347
    filled-new-array {v15}, [Ljava/lang/String;

    .line 348
    .line 349
    .line 350
    move-result-object v12

    .line 351
    invoke-static {v12}, Ljava/util/Arrays;->asList([Ljava/lang/Object;)Ljava/util/List;

    .line 352
    .line 353
    .line 354
    move-result-object v12

    .line 355
    const-string v13, "idx_curated"

    .line 356
    .line 357
    invoke-direct {v6, v13, v10, v7, v12}, Lcki;-><init>(Ljava/lang/String;ZLjava/util/List;Ljava/util/List;)V

    .line 358
    .line 359
    .line 360
    invoke-interface {v11, v6}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    .line 361
    .line 362
    .line 363
    new-instance v6, Lckj;

    .line 364
    .line 365
    const-string v7, "emoji_kitchen_images"

    .line 366
    .line 367
    invoke-direct {v6, v7, v1, v8, v11}, Lckj;-><init>(Ljava/lang/String;Ljava/util/Map;Ljava/util/Set;Ljava/util/Set;)V

    .line 368
    .line 369
    .line 370
    invoke-static {v0, v7}, Lbow;->f(Lclq;Ljava/lang/String;)Lckj;

    .line 371
    .line 372
    .line 373
    move-result-object v1

    .line 374
    invoke-static {v6, v1}, Lbqh;->p(Lckj;Ljava/lang/Object;)Z

    .line 375
    .line 376
    .line 377
    move-result v7

    .line 378
    if-nez v7, :cond_0

    .line 379
    .line 380
    new-instance v0, Lmoc;

    .line 381
    .line 382
    const-string v2, "emoji_kitchen_images(com.google.android.libraries.inputmethod.contentsuggestion.contentfetcher.sqlite.EmojiKitchenImage).\n Expected:\n"

    .line 383
    .line 384
    invoke-static {v1, v6, v2}, Ldkc;->j(Lckj;Lckj;Ljava/lang/String;)Ljava/lang/String;

    .line 385
    .line 386
    .line 387
    move-result-object v1

    .line 388
    invoke-direct {v0, v10, v1}, Lmoc;-><init>(ZLjava/lang/String;)V

    .line 389
    .line 390
    .line 391
    return-object v0

    .line 392
    :cond_0
    new-instance v1, Ljava/util/HashMap;

    .line 393
    .line 394
    const/4 v6, 0x4

    .line 395
    invoke-direct {v1, v6}, Ljava/util/HashMap;-><init>(I)V

    .line 396
    .line 397
    .line 398
    new-instance v17, Lckg;

    .line 399
    .line 400
    const/16 v22, 0x0

    .line 401
    .line 402
    const/16 v23, 0x1

    .line 403
    .line 404
    const-string v18, "concept"

    .line 405
    .line 406
    const-string v19, "TEXT"

    .line 407
    .line 408
    const/16 v20, 0x1

    .line 409
    .line 410
    const/16 v21, 0x1

    .line 411
    .line 412
    invoke-direct/range {v17 .. v23}, Lckg;-><init>(Ljava/lang/String;Ljava/lang/String;ZILjava/lang/String;I)V

    .line 413
    .line 414
    .line 415
    move-object/from16 v6, v17

    .line 416
    .line 417
    const-string v7, "concept"

    .line 418
    .line 419
    invoke-interface {v1, v7, v6}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 420
    .line 421
    .line 422
    new-instance v17, Lckg;

    .line 423
    .line 424
    const-string v18, "popularity"

    .line 425
    .line 426
    const-string v19, "REAL"

    .line 427
    .line 428
    const/16 v21, 0x2

    .line 429
    .line 430
    invoke-direct/range {v17 .. v23}, Lckg;-><init>(Ljava/lang/String;Ljava/lang/String;ZILjava/lang/String;I)V

    .line 431
    .line 432
    .line 433
    move-object/from16 v6, v17

    .line 434
    .line 435
    invoke-interface {v1, v9, v6}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 436
    .line 437
    .line 438
    new-instance v17, Lckg;

    .line 439
    .line 440
    const-string v18, "emoji_1"

    .line 441
    .line 442
    const-string v19, "TEXT"

    .line 443
    .line 444
    const/16 v21, 0x3

    .line 445
    .line 446
    invoke-direct/range {v17 .. v23}, Lckg;-><init>(Ljava/lang/String;Ljava/lang/String;ZILjava/lang/String;I)V

    .line 447
    .line 448
    .line 449
    move-object/from16 v6, v17

    .line 450
    .line 451
    invoke-interface {v1, v3, v6}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 452
    .line 453
    .line 454
    new-instance v17, Lckg;

    .line 455
    .line 456
    const-string v18, "emoji_2"

    .line 457
    .line 458
    const-string v19, "TEXT"

    .line 459
    .line 460
    const/16 v21, 0x4

    .line 461
    .line 462
    invoke-direct/range {v17 .. v23}, Lckg;-><init>(Ljava/lang/String;Ljava/lang/String;ZILjava/lang/String;I)V

    .line 463
    .line 464
    .line 465
    move-object/from16 v3, v17

    .line 466
    .line 467
    invoke-interface {v1, v2, v3}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 468
    .line 469
    .line 470
    new-instance v2, Ljava/util/HashSet;

    .line 471
    .line 472
    invoke-direct {v2, v10}, Ljava/util/HashSet;-><init>(I)V

    .line 473
    .line 474
    .line 475
    new-instance v3, Ljava/util/HashSet;

    .line 476
    .line 477
    invoke-direct {v3, v10}, Ljava/util/HashSet;-><init>(I)V

    .line 478
    .line 479
    .line 480
    new-instance v6, Lckj;

    .line 481
    .line 482
    const-string v7, "emoji_kitchen_concept_map"

    .line 483
    .line 484
    invoke-direct {v6, v7, v1, v2, v3}, Lckj;-><init>(Ljava/lang/String;Ljava/util/Map;Ljava/util/Set;Ljava/util/Set;)V

    .line 485
    .line 486
    .line 487
    invoke-static {v0, v7}, Lbow;->f(Lclq;Ljava/lang/String;)Lckj;

    .line 488
    .line 489
    .line 490
    move-result-object v1

    .line 491
    invoke-static {v6, v1}, Lbqh;->p(Lckj;Ljava/lang/Object;)Z

    .line 492
    .line 493
    .line 494
    move-result v2

    .line 495
    if-nez v2, :cond_1

    .line 496
    .line 497
    new-instance v0, Lmoc;

    .line 498
    .line 499
    const-string v2, "emoji_kitchen_concept_map(com.google.android.libraries.inputmethod.contentsuggestion.contentfetcher.sqlite.EmojiKitchenConceptMap).\n Expected:\n"

    .line 500
    .line 501
    invoke-static {v1, v6, v2}, Ldkc;->j(Lckj;Lckj;Ljava/lang/String;)Ljava/lang/String;

    .line 502
    .line 503
    .line 504
    move-result-object v1

    .line 505
    invoke-direct {v0, v10, v1}, Lmoc;-><init>(ZLjava/lang/String;)V

    .line 506
    .line 507
    .line 508
    return-object v0

    .line 509
    :cond_1
    new-instance v1, Ljava/util/HashMap;

    .line 510
    .line 511
    const/4 v2, 0x5

    .line 512
    invoke-direct {v1, v2}, Ljava/util/HashMap;-><init>(I)V

    .line 513
    .line 514
    .line 515
    new-instance v17, Lckg;

    .line 516
    .line 517
    const/16 v22, 0x0

    .line 518
    .line 519
    const/16 v23, 0x1

    .line 520
    .line 521
    const-string v18, "id"

    .line 522
    .line 523
    const-string v19, "TEXT"

    .line 524
    .line 525
    const/16 v20, 0x1

    .line 526
    .line 527
    const/16 v21, 0x1

    .line 528
    .line 529
    invoke-direct/range {v17 .. v23}, Lckg;-><init>(Ljava/lang/String;Ljava/lang/String;ZILjava/lang/String;I)V

    .line 530
    .line 531
    .line 532
    move-object/from16 v2, v17

    .line 533
    .line 534
    const-string v3, "id"

    .line 535
    .line 536
    invoke-interface {v1, v3, v2}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 537
    .line 538
    .line 539
    new-instance v17, Lckg;

    .line 540
    .line 541
    const-string v18, "url"

    .line 542
    .line 543
    const-string v19, "TEXT"

    .line 544
    .line 545
    const/16 v21, 0x0

    .line 546
    .line 547
    invoke-direct/range {v17 .. v23}, Lckg;-><init>(Ljava/lang/String;Ljava/lang/String;ZILjava/lang/String;I)V

    .line 548
    .line 549
    .line 550
    move-object/from16 v2, v17

    .line 551
    .line 552
    invoke-interface {v1, v5, v2}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 553
    .line 554
    .line 555
    new-instance v17, Lckg;

    .line 556
    .line 557
    const-string v18, "width"

    .line 558
    .line 559
    const-string v19, "INTEGER"

    .line 560
    .line 561
    invoke-direct/range {v17 .. v23}, Lckg;-><init>(Ljava/lang/String;Ljava/lang/String;ZILjava/lang/String;I)V

    .line 562
    .line 563
    .line 564
    move-object/from16 v2, v17

    .line 565
    .line 566
    invoke-interface {v1, v4, v2}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 567
    .line 568
    .line 569
    new-instance v2, Lckg;

    .line 570
    .line 571
    const/4 v7, 0x0

    .line 572
    const/4 v8, 0x1

    .line 573
    const-string v3, "height"

    .line 574
    .line 575
    const-string v4, "INTEGER"

    .line 576
    .line 577
    const/4 v5, 0x1

    .line 578
    const/4 v6, 0x0

    .line 579
    invoke-direct/range {v2 .. v8}, Lckg;-><init>(Ljava/lang/String;Ljava/lang/String;ZILjava/lang/String;I)V

    .line 580
    .line 581
    .line 582
    move-object/from16 v3, v16

    .line 583
    .line 584
    invoke-interface {v1, v3, v2}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 585
    .line 586
    .line 587
    new-instance v2, Lckg;

    .line 588
    .line 589
    const-string v3, "size"

    .line 590
    .line 591
    const-string v4, "INTEGER"

    .line 592
    .line 593
    invoke-direct/range {v2 .. v8}, Lckg;-><init>(Ljava/lang/String;Ljava/lang/String;ZILjava/lang/String;I)V

    .line 594
    .line 595
    .line 596
    move-object/from16 v3, p0

    .line 597
    .line 598
    invoke-interface {v1, v3, v2}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 599
    .line 600
    .line 601
    new-instance v2, Ljava/util/HashSet;

    .line 602
    .line 603
    invoke-direct {v2, v10}, Ljava/util/HashSet;-><init>(I)V

    .line 604
    .line 605
    .line 606
    new-instance v3, Ljava/util/HashSet;

    .line 607
    .line 608
    invoke-direct {v3, v10}, Ljava/util/HashSet;-><init>(I)V

    .line 609
    .line 610
    .line 611
    new-instance v4, Lckj;

    .line 612
    .line 613
    const-string v5, "animated_emoji_images"

    .line 614
    .line 615
    invoke-direct {v4, v5, v1, v2, v3}, Lckj;-><init>(Ljava/lang/String;Ljava/util/Map;Ljava/util/Set;Ljava/util/Set;)V

    .line 616
    .line 617
    .line 618
    invoke-static {v0, v5}, Lbow;->f(Lclq;Ljava/lang/String;)Lckj;

    .line 619
    .line 620
    .line 621
    move-result-object v0

    .line 622
    invoke-static {v4, v0}, Lbqh;->p(Lckj;Ljava/lang/Object;)Z

    .line 623
    .line 624
    .line 625
    move-result v1

    .line 626
    if-nez v1, :cond_2

    .line 627
    .line 628
    new-instance v1, Lmoc;

    .line 629
    .line 630
    const-string v2, "animated_emoji_images(com.google.android.libraries.inputmethod.contentsuggestion.contentfetcher.sqlite.AnimatedEmojiImage).\n Expected:\n"

    .line 631
    .line 632
    invoke-static {v0, v4, v2}, Ldkc;->j(Lckj;Lckj;Ljava/lang/String;)Ljava/lang/String;

    .line 633
    .line 634
    .line 635
    move-result-object v0

    .line 636
    invoke-direct {v1, v10, v0}, Lmoc;-><init>(ZLjava/lang/String;)V

    .line 637
    .line 638
    .line 639
    move-object v0, v1

    .line 640
    goto :goto_0

    .line 641
    :cond_2
    new-instance v0, Lmoc;

    .line 642
    .line 643
    const/4 v1, 0x1

    .line 644
    const/4 v2, 0x0

    .line 645
    invoke-direct {v0, v1, v2}, Lmoc;-><init>(ZLjava/lang/String;)V

    .line 646
    .line 647
    .line 648
    :goto_0
    return-object v0
.end method
