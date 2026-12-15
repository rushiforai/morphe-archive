.class public final Lgxa;
.super Lcij;
.source "PG"


# instance fields
.field final synthetic d:Lcom/google/android/apps/inputmethod/libs/expression/image/storage/ImageFileDatabase_Impl;


# direct methods
.method public constructor <init>(Lcom/google/android/apps/inputmethod/libs/expression/image/storage/ImageFileDatabase_Impl;)V
    .locals 2

    .line 1
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lgxa;->d:Lcom/google/android/apps/inputmethod/libs/expression/image/storage/ImageFileDatabase_Impl;

    .line 5
    .line 6
    const-string p1, "468e322f6248c98083366cea994f64cd"

    .line 7
    .line 8
    const-string v0, "24f54543615c16a6139a0aaef872c887"

    .line 9
    .line 10
    const/16 v1, 0x8

    .line 11
    .line 12
    invoke-direct {p0, v1, p1, v0}, Lcij;-><init>(ILjava/lang/String;Ljava/lang/String;)V

    .line 13
    .line 14
    .line 15
    return-void
.end method


# virtual methods
.method public final a(Lclq;)V
    .locals 0

    .line 1
    const-string p0, "CREATE TABLE IF NOT EXISTS `custom_sticker_metadata` (`id` TEXT NOT NULL, `deleted` INTEGER NOT NULL, `createdAt` INTEGER NOT NULL, `generated_feedbackToken` TEXT, `generated_prompt` TEXT, `generated_emotion` TEXT, `segmented_sourceUri` TEXT, PRIMARY KEY(`id`))"

    .line 2
    .line 3
    invoke-static {p1, p0}, Lccz;->n(Lclq;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    const-string p0, "CREATE TABLE IF NOT EXISTS `external_image_metadata` (`uri` TEXT NOT NULL, `deleted` INTEGER NOT NULL, `createdAt` INTEGER NOT NULL, `contentType` INTEGER NOT NULL, `contentDescription` TEXT, PRIMARY KEY(`uri`))"

    .line 7
    .line 8
    invoke-static {p1, p0}, Lccz;->n(Lclq;Ljava/lang/String;)V

    .line 9
    .line 10
    .line 11
    const-string p0, "CREATE TABLE IF NOT EXISTS `favorite_emoji_kitchen_metadata` (`id` TEXT NOT NULL, `createdAt` INTEGER NOT NULL, `contentType` INTEGER NOT NULL, `uri` TEXT NOT NULL, `tag` TEXT, `contentDescription` TEXT, `tagsFromServer` TEXT, PRIMARY KEY(`id`))"

    .line 12
    .line 13
    invoke-static {p1, p0}, Lccz;->n(Lclq;Ljava/lang/String;)V

    .line 14
    .line 15
    .line 16
    const-string p0, "CREATE TABLE IF NOT EXISTS `image_files` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `createdAt` INTEGER NOT NULL, `path` TEXT NOT NULL, `contentUri` TEXT NOT NULL, `mimeType` TEXT NOT NULL, `width` INTEGER NOT NULL, `height` INTEGER NOT NULL, `backup` INTEGER NOT NULL, `parentCustomSticker` TEXT, `parentExternalImage` TEXT, FOREIGN KEY(`parentCustomSticker`) REFERENCES `custom_sticker_metadata`(`id`) ON UPDATE CASCADE ON DELETE CASCADE , FOREIGN KEY(`parentExternalImage`) REFERENCES `external_image_metadata`(`uri`) ON UPDATE CASCADE ON DELETE CASCADE )"

    .line 17
    .line 18
    invoke-static {p1, p0}, Lccz;->n(Lclq;Ljava/lang/String;)V

    .line 19
    .line 20
    .line 21
    const-string p0, "CREATE INDEX IF NOT EXISTS `index_image_files_parentCustomSticker` ON `image_files` (`parentCustomSticker`)"

    .line 22
    .line 23
    invoke-static {p1, p0}, Lccz;->n(Lclq;Ljava/lang/String;)V

    .line 24
    .line 25
    .line 26
    const-string p0, "CREATE INDEX IF NOT EXISTS `index_image_files_parentExternalImage` ON `image_files` (`parentExternalImage`)"

    .line 27
    .line 28
    invoke-static {p1, p0}, Lccz;->n(Lclq;Ljava/lang/String;)V

    .line 29
    .line 30
    .line 31
    const-string p0, "CREATE UNIQUE INDEX IF NOT EXISTS `index_image_files_contentUri` ON `image_files` (`contentUri`)"

    .line 32
    .line 33
    invoke-static {p1, p0}, Lccz;->n(Lclq;Ljava/lang/String;)V

    .line 34
    .line 35
    .line 36
    const-string p0, "CREATE TABLE IF NOT EXISTS room_master_table (id INTEGER PRIMARY KEY,identity_hash TEXT)"

    .line 37
    .line 38
    invoke-static {p1, p0}, Lccz;->n(Lclq;Ljava/lang/String;)V

    .line 39
    .line 40
    .line 41
    const-string p0, "INSERT OR REPLACE INTO room_master_table (id,identity_hash) VALUES(42, \'468e322f6248c98083366cea994f64cd\')"

    .line 42
    .line 43
    invoke-static {p1, p0}, Lccz;->n(Lclq;Ljava/lang/String;)V

    .line 44
    .line 45
    .line 46
    return-void
.end method

.method public final b(Lclq;)V
    .locals 0

    .line 1
    const-string p0, "DROP TABLE IF EXISTS `custom_sticker_metadata`"

    .line 2
    .line 3
    invoke-static {p1, p0}, Lccz;->n(Lclq;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    const-string p0, "DROP TABLE IF EXISTS `external_image_metadata`"

    .line 7
    .line 8
    invoke-static {p1, p0}, Lccz;->n(Lclq;Ljava/lang/String;)V

    .line 9
    .line 10
    .line 11
    const-string p0, "DROP TABLE IF EXISTS `favorite_emoji_kitchen_metadata`"

    .line 12
    .line 13
    invoke-static {p1, p0}, Lccz;->n(Lclq;Ljava/lang/String;)V

    .line 14
    .line 15
    .line 16
    const-string p0, "DROP TABLE IF EXISTS `image_files`"

    .line 17
    .line 18
    invoke-static {p1, p0}, Lccz;->n(Lclq;Ljava/lang/String;)V

    .line 19
    .line 20
    .line 21
    return-void
.end method

.method public final c(Lclq;)V
    .locals 1

    .line 1
    const-string v0, "PRAGMA foreign_keys = ON"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lccz;->n(Lclq;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    iget-object p0, p0, Lgxa;->d:Lcom/google/android/apps/inputmethod/libs/expression/image/storage/ImageFileDatabase_Impl;

    .line 7
    .line 8
    invoke-virtual {p0, p1}, Lcig;->w(Lclq;)V

    .line 9
    .line 10
    .line 11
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
    .locals 17

    .line 1
    move-object/from16 v0, p1

    .line 2
    .line 3
    new-instance v1, Ljava/util/HashMap;

    .line 4
    .line 5
    const/4 v2, 0x7

    .line 6
    invoke-direct {v1, v2}, Ljava/util/HashMap;-><init>(I)V

    .line 7
    .line 8
    .line 9
    new-instance v3, Lckg;

    .line 10
    .line 11
    const/4 v8, 0x0

    .line 12
    const/4 v9, 0x1

    .line 13
    const-string v4, "id"

    .line 14
    .line 15
    const-string v5, "TEXT"

    .line 16
    .line 17
    const/4 v6, 0x1

    .line 18
    const/4 v7, 0x1

    .line 19
    invoke-direct/range {v3 .. v9}, Lckg;-><init>(Ljava/lang/String;Ljava/lang/String;ZILjava/lang/String;I)V

    .line 20
    .line 21
    .line 22
    const-string v4, "id"

    .line 23
    .line 24
    invoke-interface {v1, v4, v3}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 25
    .line 26
    .line 27
    new-instance v5, Lckg;

    .line 28
    .line 29
    const/4 v10, 0x0

    .line 30
    const/4 v11, 0x1

    .line 31
    const-string v6, "deleted"

    .line 32
    .line 33
    const-string v7, "INTEGER"

    .line 34
    .line 35
    const/4 v8, 0x1

    .line 36
    const/4 v9, 0x0

    .line 37
    invoke-direct/range {v5 .. v11}, Lckg;-><init>(Ljava/lang/String;Ljava/lang/String;ZILjava/lang/String;I)V

    .line 38
    .line 39
    .line 40
    const-string v3, "deleted"

    .line 41
    .line 42
    invoke-interface {v1, v3, v5}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 43
    .line 44
    .line 45
    new-instance v5, Lckg;

    .line 46
    .line 47
    const-string v6, "createdAt"

    .line 48
    .line 49
    const-string v7, "INTEGER"

    .line 50
    .line 51
    invoke-direct/range {v5 .. v11}, Lckg;-><init>(Ljava/lang/String;Ljava/lang/String;ZILjava/lang/String;I)V

    .line 52
    .line 53
    .line 54
    const-string v6, "createdAt"

    .line 55
    .line 56
    invoke-interface {v1, v6, v5}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 57
    .line 58
    .line 59
    new-instance v7, Lckg;

    .line 60
    .line 61
    const/4 v12, 0x0

    .line 62
    const/4 v13, 0x1

    .line 63
    const-string v8, "generated_feedbackToken"

    .line 64
    .line 65
    const-string v9, "TEXT"

    .line 66
    .line 67
    const/4 v10, 0x0

    .line 68
    const/4 v11, 0x0

    .line 69
    invoke-direct/range {v7 .. v13}, Lckg;-><init>(Ljava/lang/String;Ljava/lang/String;ZILjava/lang/String;I)V

    .line 70
    .line 71
    .line 72
    const-string v5, "generated_feedbackToken"

    .line 73
    .line 74
    invoke-interface {v1, v5, v7}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 75
    .line 76
    .line 77
    new-instance v7, Lckg;

    .line 78
    .line 79
    const-string v8, "generated_prompt"

    .line 80
    .line 81
    const-string v9, "TEXT"

    .line 82
    .line 83
    invoke-direct/range {v7 .. v13}, Lckg;-><init>(Ljava/lang/String;Ljava/lang/String;ZILjava/lang/String;I)V

    .line 84
    .line 85
    .line 86
    const-string v5, "generated_prompt"

    .line 87
    .line 88
    invoke-interface {v1, v5, v7}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 89
    .line 90
    .line 91
    new-instance v7, Lckg;

    .line 92
    .line 93
    const-string v8, "generated_emotion"

    .line 94
    .line 95
    const-string v9, "TEXT"

    .line 96
    .line 97
    invoke-direct/range {v7 .. v13}, Lckg;-><init>(Ljava/lang/String;Ljava/lang/String;ZILjava/lang/String;I)V

    .line 98
    .line 99
    .line 100
    const-string v5, "generated_emotion"

    .line 101
    .line 102
    invoke-interface {v1, v5, v7}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 103
    .line 104
    .line 105
    new-instance v7, Lckg;

    .line 106
    .line 107
    const-string v8, "segmented_sourceUri"

    .line 108
    .line 109
    const-string v9, "TEXT"

    .line 110
    .line 111
    invoke-direct/range {v7 .. v13}, Lckg;-><init>(Ljava/lang/String;Ljava/lang/String;ZILjava/lang/String;I)V

    .line 112
    .line 113
    .line 114
    const-string v5, "segmented_sourceUri"

    .line 115
    .line 116
    invoke-interface {v1, v5, v7}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 117
    .line 118
    .line 119
    new-instance v5, Ljava/util/HashSet;

    .line 120
    .line 121
    const/4 v7, 0x0

    .line 122
    invoke-direct {v5, v7}, Ljava/util/HashSet;-><init>(I)V

    .line 123
    .line 124
    .line 125
    new-instance v8, Ljava/util/HashSet;

    .line 126
    .line 127
    invoke-direct {v8, v7}, Ljava/util/HashSet;-><init>(I)V

    .line 128
    .line 129
    .line 130
    new-instance v9, Lckj;

    .line 131
    .line 132
    const-string v10, "custom_sticker_metadata"

    .line 133
    .line 134
    invoke-direct {v9, v10, v1, v5, v8}, Lckj;-><init>(Ljava/lang/String;Ljava/util/Map;Ljava/util/Set;Ljava/util/Set;)V

    .line 135
    .line 136
    .line 137
    invoke-static {v0, v10}, Lbow;->f(Lclq;Ljava/lang/String;)Lckj;

    .line 138
    .line 139
    .line 140
    move-result-object v1

    .line 141
    invoke-static {v9, v1}, Lbqh;->p(Lckj;Ljava/lang/Object;)Z

    .line 142
    .line 143
    .line 144
    move-result v5

    .line 145
    if-nez v5, :cond_0

    .line 146
    .line 147
    new-instance v0, Lmoc;

    .line 148
    .line 149
    const-string v2, "custom_sticker_metadata(com.google.android.apps.inputmethod.libs.expression.image.storage.CustomStickerMetadata).\n Expected:\n"

    .line 150
    .line 151
    invoke-static {v1, v9, v2}, Ldkc;->j(Lckj;Lckj;Ljava/lang/String;)Ljava/lang/String;

    .line 152
    .line 153
    .line 154
    move-result-object v1

    .line 155
    invoke-direct {v0, v7, v1}, Lmoc;-><init>(ZLjava/lang/String;)V

    .line 156
    .line 157
    .line 158
    return-object v0

    .line 159
    :cond_0
    new-instance v1, Ljava/util/HashMap;

    .line 160
    .line 161
    const/4 v5, 0x5

    .line 162
    invoke-direct {v1, v5}, Ljava/util/HashMap;-><init>(I)V

    .line 163
    .line 164
    .line 165
    new-instance v8, Lckg;

    .line 166
    .line 167
    const/4 v13, 0x0

    .line 168
    const/4 v14, 0x1

    .line 169
    const-string v9, "uri"

    .line 170
    .line 171
    const-string v10, "TEXT"

    .line 172
    .line 173
    const/4 v11, 0x1

    .line 174
    const/4 v12, 0x1

    .line 175
    invoke-direct/range {v8 .. v14}, Lckg;-><init>(Ljava/lang/String;Ljava/lang/String;ZILjava/lang/String;I)V

    .line 176
    .line 177
    .line 178
    const-string v5, "uri"

    .line 179
    .line 180
    invoke-interface {v1, v5, v8}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 181
    .line 182
    .line 183
    new-instance v8, Lckg;

    .line 184
    .line 185
    const-string v9, "deleted"

    .line 186
    .line 187
    const-string v10, "INTEGER"

    .line 188
    .line 189
    const/4 v12, 0x0

    .line 190
    invoke-direct/range {v8 .. v14}, Lckg;-><init>(Ljava/lang/String;Ljava/lang/String;ZILjava/lang/String;I)V

    .line 191
    .line 192
    .line 193
    invoke-interface {v1, v3, v8}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 194
    .line 195
    .line 196
    new-instance v8, Lckg;

    .line 197
    .line 198
    const-string v9, "createdAt"

    .line 199
    .line 200
    const-string v10, "INTEGER"

    .line 201
    .line 202
    invoke-direct/range {v8 .. v14}, Lckg;-><init>(Ljava/lang/String;Ljava/lang/String;ZILjava/lang/String;I)V

    .line 203
    .line 204
    .line 205
    invoke-interface {v1, v6, v8}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 206
    .line 207
    .line 208
    new-instance v8, Lckg;

    .line 209
    .line 210
    const-string v9, "contentType"

    .line 211
    .line 212
    const-string v10, "INTEGER"

    .line 213
    .line 214
    invoke-direct/range {v8 .. v14}, Lckg;-><init>(Ljava/lang/String;Ljava/lang/String;ZILjava/lang/String;I)V

    .line 215
    .line 216
    .line 217
    const-string v3, "contentType"

    .line 218
    .line 219
    invoke-interface {v1, v3, v8}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 220
    .line 221
    .line 222
    new-instance v8, Lckg;

    .line 223
    .line 224
    const-string v9, "contentDescription"

    .line 225
    .line 226
    const-string v10, "TEXT"

    .line 227
    .line 228
    const/4 v11, 0x0

    .line 229
    invoke-direct/range {v8 .. v14}, Lckg;-><init>(Ljava/lang/String;Ljava/lang/String;ZILjava/lang/String;I)V

    .line 230
    .line 231
    .line 232
    const-string v9, "contentDescription"

    .line 233
    .line 234
    invoke-interface {v1, v9, v8}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 235
    .line 236
    .line 237
    new-instance v8, Ljava/util/HashSet;

    .line 238
    .line 239
    invoke-direct {v8, v7}, Ljava/util/HashSet;-><init>(I)V

    .line 240
    .line 241
    .line 242
    new-instance v10, Ljava/util/HashSet;

    .line 243
    .line 244
    invoke-direct {v10, v7}, Ljava/util/HashSet;-><init>(I)V

    .line 245
    .line 246
    .line 247
    new-instance v11, Lckj;

    .line 248
    .line 249
    const-string v12, "external_image_metadata"

    .line 250
    .line 251
    invoke-direct {v11, v12, v1, v8, v10}, Lckj;-><init>(Ljava/lang/String;Ljava/util/Map;Ljava/util/Set;Ljava/util/Set;)V

    .line 252
    .line 253
    .line 254
    invoke-static {v0, v12}, Lbow;->f(Lclq;Ljava/lang/String;)Lckj;

    .line 255
    .line 256
    .line 257
    move-result-object v1

    .line 258
    invoke-static {v11, v1}, Lbqh;->p(Lckj;Ljava/lang/Object;)Z

    .line 259
    .line 260
    .line 261
    move-result v8

    .line 262
    if-nez v8, :cond_1

    .line 263
    .line 264
    new-instance v0, Lmoc;

    .line 265
    .line 266
    const-string v2, "external_image_metadata(com.google.android.apps.inputmethod.libs.expression.image.storage.ExternalImageMetadata).\n Expected:\n"

    .line 267
    .line 268
    invoke-static {v1, v11, v2}, Ldkc;->j(Lckj;Lckj;Ljava/lang/String;)Ljava/lang/String;

    .line 269
    .line 270
    .line 271
    move-result-object v1

    .line 272
    invoke-direct {v0, v7, v1}, Lmoc;-><init>(ZLjava/lang/String;)V

    .line 273
    .line 274
    .line 275
    return-object v0

    .line 276
    :cond_1
    new-instance v1, Ljava/util/HashMap;

    .line 277
    .line 278
    invoke-direct {v1, v2}, Ljava/util/HashMap;-><init>(I)V

    .line 279
    .line 280
    .line 281
    new-instance v10, Lckg;

    .line 282
    .line 283
    const/4 v15, 0x0

    .line 284
    const/16 v16, 0x1

    .line 285
    .line 286
    const-string v11, "id"

    .line 287
    .line 288
    const-string v12, "TEXT"

    .line 289
    .line 290
    const/4 v13, 0x1

    .line 291
    const/4 v14, 0x1

    .line 292
    invoke-direct/range {v10 .. v16}, Lckg;-><init>(Ljava/lang/String;Ljava/lang/String;ZILjava/lang/String;I)V

    .line 293
    .line 294
    .line 295
    invoke-interface {v1, v4, v10}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 296
    .line 297
    .line 298
    new-instance v10, Lckg;

    .line 299
    .line 300
    const-string v11, "createdAt"

    .line 301
    .line 302
    const-string v12, "INTEGER"

    .line 303
    .line 304
    const/4 v14, 0x0

    .line 305
    invoke-direct/range {v10 .. v16}, Lckg;-><init>(Ljava/lang/String;Ljava/lang/String;ZILjava/lang/String;I)V

    .line 306
    .line 307
    .line 308
    invoke-interface {v1, v6, v10}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 309
    .line 310
    .line 311
    new-instance v10, Lckg;

    .line 312
    .line 313
    const-string v11, "contentType"

    .line 314
    .line 315
    const-string v12, "INTEGER"

    .line 316
    .line 317
    invoke-direct/range {v10 .. v16}, Lckg;-><init>(Ljava/lang/String;Ljava/lang/String;ZILjava/lang/String;I)V

    .line 318
    .line 319
    .line 320
    invoke-interface {v1, v3, v10}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 321
    .line 322
    .line 323
    new-instance v10, Lckg;

    .line 324
    .line 325
    const-string v11, "uri"

    .line 326
    .line 327
    const-string v12, "TEXT"

    .line 328
    .line 329
    invoke-direct/range {v10 .. v16}, Lckg;-><init>(Ljava/lang/String;Ljava/lang/String;ZILjava/lang/String;I)V

    .line 330
    .line 331
    .line 332
    invoke-interface {v1, v5, v10}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 333
    .line 334
    .line 335
    new-instance v10, Lckg;

    .line 336
    .line 337
    const-string v11, "tag"

    .line 338
    .line 339
    const-string v12, "TEXT"

    .line 340
    .line 341
    const/4 v13, 0x0

    .line 342
    invoke-direct/range {v10 .. v16}, Lckg;-><init>(Ljava/lang/String;Ljava/lang/String;ZILjava/lang/String;I)V

    .line 343
    .line 344
    .line 345
    const-string v2, "tag"

    .line 346
    .line 347
    invoke-interface {v1, v2, v10}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 348
    .line 349
    .line 350
    new-instance v10, Lckg;

    .line 351
    .line 352
    const-string v11, "contentDescription"

    .line 353
    .line 354
    const-string v12, "TEXT"

    .line 355
    .line 356
    invoke-direct/range {v10 .. v16}, Lckg;-><init>(Ljava/lang/String;Ljava/lang/String;ZILjava/lang/String;I)V

    .line 357
    .line 358
    .line 359
    invoke-interface {v1, v9, v10}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 360
    .line 361
    .line 362
    new-instance v8, Lckg;

    .line 363
    .line 364
    const/4 v13, 0x0

    .line 365
    const/4 v14, 0x1

    .line 366
    const-string v9, "tagsFromServer"

    .line 367
    .line 368
    const-string v10, "TEXT"

    .line 369
    .line 370
    const/4 v11, 0x0

    .line 371
    const/4 v12, 0x0

    .line 372
    invoke-direct/range {v8 .. v14}, Lckg;-><init>(Ljava/lang/String;Ljava/lang/String;ZILjava/lang/String;I)V

    .line 373
    .line 374
    .line 375
    const-string v2, "tagsFromServer"

    .line 376
    .line 377
    invoke-interface {v1, v2, v8}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 378
    .line 379
    .line 380
    new-instance v2, Ljava/util/HashSet;

    .line 381
    .line 382
    invoke-direct {v2, v7}, Ljava/util/HashSet;-><init>(I)V

    .line 383
    .line 384
    .line 385
    new-instance v3, Ljava/util/HashSet;

    .line 386
    .line 387
    invoke-direct {v3, v7}, Ljava/util/HashSet;-><init>(I)V

    .line 388
    .line 389
    .line 390
    new-instance v8, Lckj;

    .line 391
    .line 392
    const-string v9, "favorite_emoji_kitchen_metadata"

    .line 393
    .line 394
    invoke-direct {v8, v9, v1, v2, v3}, Lckj;-><init>(Ljava/lang/String;Ljava/util/Map;Ljava/util/Set;Ljava/util/Set;)V

    .line 395
    .line 396
    .line 397
    invoke-static {v0, v9}, Lbow;->f(Lclq;Ljava/lang/String;)Lckj;

    .line 398
    .line 399
    .line 400
    move-result-object v1

    .line 401
    invoke-static {v8, v1}, Lbqh;->p(Lckj;Ljava/lang/Object;)Z

    .line 402
    .line 403
    .line 404
    move-result v2

    .line 405
    if-nez v2, :cond_2

    .line 406
    .line 407
    new-instance v0, Lmoc;

    .line 408
    .line 409
    const-string v2, "favorite_emoji_kitchen_metadata(com.google.android.apps.inputmethod.libs.expression.image.storage.FavoriteEmojiKitchenMetadata).\n Expected:\n"

    .line 410
    .line 411
    invoke-static {v1, v8, v2}, Ldkc;->j(Lckj;Lckj;Ljava/lang/String;)Ljava/lang/String;

    .line 412
    .line 413
    .line 414
    move-result-object v1

    .line 415
    invoke-direct {v0, v7, v1}, Lmoc;-><init>(ZLjava/lang/String;)V

    .line 416
    .line 417
    .line 418
    return-object v0

    .line 419
    :cond_2
    new-instance v1, Ljava/util/HashMap;

    .line 420
    .line 421
    const/16 v2, 0xa

    .line 422
    .line 423
    invoke-direct {v1, v2}, Ljava/util/HashMap;-><init>(I)V

    .line 424
    .line 425
    .line 426
    new-instance v8, Lckg;

    .line 427
    .line 428
    const/4 v13, 0x0

    .line 429
    const/4 v14, 0x1

    .line 430
    const-string v9, "id"

    .line 431
    .line 432
    const-string v10, "INTEGER"

    .line 433
    .line 434
    const/4 v11, 0x1

    .line 435
    const/4 v12, 0x1

    .line 436
    invoke-direct/range {v8 .. v14}, Lckg;-><init>(Ljava/lang/String;Ljava/lang/String;ZILjava/lang/String;I)V

    .line 437
    .line 438
    .line 439
    invoke-interface {v1, v4, v8}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 440
    .line 441
    .line 442
    new-instance v8, Lckg;

    .line 443
    .line 444
    const-string v9, "createdAt"

    .line 445
    .line 446
    const-string v10, "INTEGER"

    .line 447
    .line 448
    const/4 v12, 0x0

    .line 449
    invoke-direct/range {v8 .. v14}, Lckg;-><init>(Ljava/lang/String;Ljava/lang/String;ZILjava/lang/String;I)V

    .line 450
    .line 451
    .line 452
    invoke-interface {v1, v6, v8}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 453
    .line 454
    .line 455
    new-instance v8, Lckg;

    .line 456
    .line 457
    const-string v9, "path"

    .line 458
    .line 459
    const-string v10, "TEXT"

    .line 460
    .line 461
    invoke-direct/range {v8 .. v14}, Lckg;-><init>(Ljava/lang/String;Ljava/lang/String;ZILjava/lang/String;I)V

    .line 462
    .line 463
    .line 464
    const-string v2, "path"

    .line 465
    .line 466
    invoke-interface {v1, v2, v8}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 467
    .line 468
    .line 469
    new-instance v8, Lckg;

    .line 470
    .line 471
    const-string v9, "contentUri"

    .line 472
    .line 473
    const-string v10, "TEXT"

    .line 474
    .line 475
    invoke-direct/range {v8 .. v14}, Lckg;-><init>(Ljava/lang/String;Ljava/lang/String;ZILjava/lang/String;I)V

    .line 476
    .line 477
    .line 478
    const-string v2, "contentUri"

    .line 479
    .line 480
    invoke-interface {v1, v2, v8}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 481
    .line 482
    .line 483
    new-instance v8, Lckg;

    .line 484
    .line 485
    const-string v9, "mimeType"

    .line 486
    .line 487
    const-string v10, "TEXT"

    .line 488
    .line 489
    invoke-direct/range {v8 .. v14}, Lckg;-><init>(Ljava/lang/String;Ljava/lang/String;ZILjava/lang/String;I)V

    .line 490
    .line 491
    .line 492
    const-string v3, "mimeType"

    .line 493
    .line 494
    invoke-interface {v1, v3, v8}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 495
    .line 496
    .line 497
    new-instance v8, Lckg;

    .line 498
    .line 499
    const-string v9, "width"

    .line 500
    .line 501
    const-string v10, "INTEGER"

    .line 502
    .line 503
    invoke-direct/range {v8 .. v14}, Lckg;-><init>(Ljava/lang/String;Ljava/lang/String;ZILjava/lang/String;I)V

    .line 504
    .line 505
    .line 506
    const-string v3, "width"

    .line 507
    .line 508
    invoke-interface {v1, v3, v8}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 509
    .line 510
    .line 511
    new-instance v8, Lckg;

    .line 512
    .line 513
    const-string v9, "height"

    .line 514
    .line 515
    const-string v10, "INTEGER"

    .line 516
    .line 517
    invoke-direct/range {v8 .. v14}, Lckg;-><init>(Ljava/lang/String;Ljava/lang/String;ZILjava/lang/String;I)V

    .line 518
    .line 519
    .line 520
    const-string v3, "height"

    .line 521
    .line 522
    invoke-interface {v1, v3, v8}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 523
    .line 524
    .line 525
    new-instance v8, Lckg;

    .line 526
    .line 527
    const-string v9, "backup"

    .line 528
    .line 529
    const-string v10, "INTEGER"

    .line 530
    .line 531
    invoke-direct/range {v8 .. v14}, Lckg;-><init>(Ljava/lang/String;Ljava/lang/String;ZILjava/lang/String;I)V

    .line 532
    .line 533
    .line 534
    const-string v3, "backup"

    .line 535
    .line 536
    invoke-interface {v1, v3, v8}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 537
    .line 538
    .line 539
    new-instance v8, Lckg;

    .line 540
    .line 541
    const-string v9, "parentCustomSticker"

    .line 542
    .line 543
    const-string v10, "TEXT"

    .line 544
    .line 545
    const/4 v11, 0x0

    .line 546
    invoke-direct/range {v8 .. v14}, Lckg;-><init>(Ljava/lang/String;Ljava/lang/String;ZILjava/lang/String;I)V

    .line 547
    .line 548
    .line 549
    const-string v3, "parentCustomSticker"

    .line 550
    .line 551
    invoke-interface {v1, v3, v8}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 552
    .line 553
    .line 554
    new-instance v8, Lckg;

    .line 555
    .line 556
    const-string v9, "parentExternalImage"

    .line 557
    .line 558
    const-string v10, "TEXT"

    .line 559
    .line 560
    invoke-direct/range {v8 .. v14}, Lckg;-><init>(Ljava/lang/String;Ljava/lang/String;ZILjava/lang/String;I)V

    .line 561
    .line 562
    .line 563
    const-string v6, "parentExternalImage"

    .line 564
    .line 565
    invoke-interface {v1, v6, v8}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 566
    .line 567
    .line 568
    new-instance v8, Ljava/util/HashSet;

    .line 569
    .line 570
    const/4 v9, 0x2

    .line 571
    invoke-direct {v8, v9}, Ljava/util/HashSet;-><init>(I)V

    .line 572
    .line 573
    .line 574
    new-instance v9, Lckh;

    .line 575
    .line 576
    filled-new-array {v3}, [Ljava/lang/String;

    .line 577
    .line 578
    .line 579
    move-result-object v10

    .line 580
    invoke-static {v10}, Ljava/util/Arrays;->asList([Ljava/lang/Object;)Ljava/util/List;

    .line 581
    .line 582
    .line 583
    move-result-object v13

    .line 584
    filled-new-array {v4}, [Ljava/lang/String;

    .line 585
    .line 586
    .line 587
    move-result-object v4

    .line 588
    invoke-static {v4}, Ljava/util/Arrays;->asList([Ljava/lang/Object;)Ljava/util/List;

    .line 589
    .line 590
    .line 591
    move-result-object v14

    .line 592
    const-string v11, "CASCADE"

    .line 593
    .line 594
    const-string v12, "CASCADE"

    .line 595
    .line 596
    const-string v10, "custom_sticker_metadata"

    .line 597
    .line 598
    invoke-direct/range {v9 .. v14}, Lckh;-><init>(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/util/List;Ljava/util/List;)V

    .line 599
    .line 600
    .line 601
    invoke-interface {v8, v9}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    .line 602
    .line 603
    .line 604
    new-instance v9, Lckh;

    .line 605
    .line 606
    filled-new-array {v6}, [Ljava/lang/String;

    .line 607
    .line 608
    .line 609
    move-result-object v4

    .line 610
    invoke-static {v4}, Ljava/util/Arrays;->asList([Ljava/lang/Object;)Ljava/util/List;

    .line 611
    .line 612
    .line 613
    move-result-object v13

    .line 614
    filled-new-array {v5}, [Ljava/lang/String;

    .line 615
    .line 616
    .line 617
    move-result-object v4

    .line 618
    invoke-static {v4}, Ljava/util/Arrays;->asList([Ljava/lang/Object;)Ljava/util/List;

    .line 619
    .line 620
    .line 621
    move-result-object v14

    .line 622
    const-string v11, "CASCADE"

    .line 623
    .line 624
    const-string v12, "CASCADE"

    .line 625
    .line 626
    const-string v10, "external_image_metadata"

    .line 627
    .line 628
    invoke-direct/range {v9 .. v14}, Lckh;-><init>(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/util/List;Ljava/util/List;)V

    .line 629
    .line 630
    .line 631
    invoke-interface {v8, v9}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    .line 632
    .line 633
    .line 634
    new-instance v4, Ljava/util/HashSet;

    .line 635
    .line 636
    const/4 v5, 0x3

    .line 637
    invoke-direct {v4, v5}, Ljava/util/HashSet;-><init>(I)V

    .line 638
    .line 639
    .line 640
    new-instance v5, Lcki;

    .line 641
    .line 642
    filled-new-array {v3}, [Ljava/lang/String;

    .line 643
    .line 644
    .line 645
    move-result-object v3

    .line 646
    invoke-static {v3}, Ljava/util/Arrays;->asList([Ljava/lang/Object;)Ljava/util/List;

    .line 647
    .line 648
    .line 649
    move-result-object v3

    .line 650
    const-string v9, "ASC"

    .line 651
    .line 652
    filled-new-array {v9}, [Ljava/lang/String;

    .line 653
    .line 654
    .line 655
    move-result-object v10

    .line 656
    invoke-static {v10}, Ljava/util/Arrays;->asList([Ljava/lang/Object;)Ljava/util/List;

    .line 657
    .line 658
    .line 659
    move-result-object v10

    .line 660
    const-string v11, "index_image_files_parentCustomSticker"

    .line 661
    .line 662
    invoke-direct {v5, v11, v7, v3, v10}, Lcki;-><init>(Ljava/lang/String;ZLjava/util/List;Ljava/util/List;)V

    .line 663
    .line 664
    .line 665
    invoke-interface {v4, v5}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    .line 666
    .line 667
    .line 668
    new-instance v3, Lcki;

    .line 669
    .line 670
    filled-new-array {v6}, [Ljava/lang/String;

    .line 671
    .line 672
    .line 673
    move-result-object v5

    .line 674
    invoke-static {v5}, Ljava/util/Arrays;->asList([Ljava/lang/Object;)Ljava/util/List;

    .line 675
    .line 676
    .line 677
    move-result-object v5

    .line 678
    filled-new-array {v9}, [Ljava/lang/String;

    .line 679
    .line 680
    .line 681
    move-result-object v6

    .line 682
    invoke-static {v6}, Ljava/util/Arrays;->asList([Ljava/lang/Object;)Ljava/util/List;

    .line 683
    .line 684
    .line 685
    move-result-object v6

    .line 686
    const-string v10, "index_image_files_parentExternalImage"

    .line 687
    .line 688
    invoke-direct {v3, v10, v7, v5, v6}, Lcki;-><init>(Ljava/lang/String;ZLjava/util/List;Ljava/util/List;)V

    .line 689
    .line 690
    .line 691
    invoke-interface {v4, v3}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    .line 692
    .line 693
    .line 694
    new-instance v3, Lcki;

    .line 695
    .line 696
    filled-new-array {v2}, [Ljava/lang/String;

    .line 697
    .line 698
    .line 699
    move-result-object v2

    .line 700
    invoke-static {v2}, Ljava/util/Arrays;->asList([Ljava/lang/Object;)Ljava/util/List;

    .line 701
    .line 702
    .line 703
    move-result-object v2

    .line 704
    filled-new-array {v9}, [Ljava/lang/String;

    .line 705
    .line 706
    .line 707
    move-result-object v5

    .line 708
    invoke-static {v5}, Ljava/util/Arrays;->asList([Ljava/lang/Object;)Ljava/util/List;

    .line 709
    .line 710
    .line 711
    move-result-object v5

    .line 712
    const-string v6, "index_image_files_contentUri"

    .line 713
    .line 714
    const/4 v9, 0x1

    .line 715
    invoke-direct {v3, v6, v9, v2, v5}, Lcki;-><init>(Ljava/lang/String;ZLjava/util/List;Ljava/util/List;)V

    .line 716
    .line 717
    .line 718
    invoke-interface {v4, v3}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    .line 719
    .line 720
    .line 721
    new-instance v2, Lckj;

    .line 722
    .line 723
    const-string v3, "image_files"

    .line 724
    .line 725
    invoke-direct {v2, v3, v1, v8, v4}, Lckj;-><init>(Ljava/lang/String;Ljava/util/Map;Ljava/util/Set;Ljava/util/Set;)V

    .line 726
    .line 727
    .line 728
    invoke-static {v0, v3}, Lbow;->f(Lclq;Ljava/lang/String;)Lckj;

    .line 729
    .line 730
    .line 731
    move-result-object v0

    .line 732
    invoke-static {v2, v0}, Lbqh;->p(Lckj;Ljava/lang/Object;)Z

    .line 733
    .line 734
    .line 735
    move-result v1

    .line 736
    if-nez v1, :cond_3

    .line 737
    .line 738
    new-instance v1, Lmoc;

    .line 739
    .line 740
    const-string v3, "image_files(com.google.android.apps.inputmethod.libs.expression.image.storage.ImageFile).\n Expected:\n"

    .line 741
    .line 742
    invoke-static {v0, v2, v3}, Ldkc;->j(Lckj;Lckj;Ljava/lang/String;)Ljava/lang/String;

    .line 743
    .line 744
    .line 745
    move-result-object v0

    .line 746
    invoke-direct {v1, v7, v0}, Lmoc;-><init>(ZLjava/lang/String;)V

    .line 747
    .line 748
    .line 749
    move-object v0, v1

    .line 750
    goto :goto_0

    .line 751
    :cond_3
    new-instance v0, Lmoc;

    .line 752
    .line 753
    const/4 v1, 0x0

    .line 754
    invoke-direct {v0, v9, v1}, Lmoc;-><init>(ZLjava/lang/String;)V

    .line 755
    .line 756
    .line 757
    :goto_0
    return-object v0
.end method
