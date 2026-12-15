.class final Lrsq;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/lang/AutoCloseable;


# static fields
.field private static final a:Lxhg;


# instance fields
.field private final b:Landroid/util/JsonReader;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/libraries/inputmethod/theme/inflater/ThemePackageMetadataJsonParser"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lrsq;->a:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Ljava/io/Reader;)V
    .locals 1

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Landroid/util/JsonReader;

    .line 5
    .line 6
    invoke-direct {v0, p1}, Landroid/util/JsonReader;-><init>(Ljava/io/Reader;)V

    .line 7
    .line 8
    .line 9
    iput-object v0, p0, Lrsq;->b:Landroid/util/JsonReader;

    .line 10
    .line 11
    return-void
.end method

.method private final b(Ljava/lang/String;)Ljava/lang/Integer;
    .locals 5

    .line 1
    iget-object p0, p0, Lrsq;->b:Landroid/util/JsonReader;

    .line 2
    .line 3
    invoke-virtual {p0}, Landroid/util/JsonReader;->nextString()Ljava/lang/String;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    :try_start_0
    invoke-static {p0}, Landroid/graphics/Color;->parseColor(Ljava/lang/String;)I

    .line 8
    .line 9
    .line 10
    move-result v0

    .line 11
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 12
    .line 13
    .line 14
    move-result-object p0
    :try_end_0
    .catch Ljava/lang/IllegalArgumentException; {:try_start_0 .. :try_end_0} :catch_0

    .line 15
    goto :goto_0

    .line 16
    :catch_0
    move-exception v0

    .line 17
    sget-object v1, Lrsq;->a:Lxhg;

    .line 18
    .line 19
    invoke-virtual {v1}, Lxgw;->d()Lxhu;

    .line 20
    .line 21
    .line 22
    move-result-object v1

    .line 23
    check-cast v1, Lxhd;

    .line 24
    .line 25
    invoke-interface {v1, v0}, Lxhd;->i(Ljava/lang/Throwable;)Lxhu;

    .line 26
    .line 27
    .line 28
    move-result-object v0

    .line 29
    check-cast v0, Lxhd;

    .line 30
    .line 31
    const/16 v1, 0xfd

    .line 32
    .line 33
    const-string v2, "ThemePackageMetadataJsonParser.java"

    .line 34
    .line 35
    const-string v3, "com/google/android/libraries/inputmethod/theme/inflater/ThemePackageMetadataJsonParser"

    .line 36
    .line 37
    const-string v4, "parseColorValue"

    .line 38
    .line 39
    invoke-interface {v0, v3, v4, v1, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 40
    .line 41
    .line 42
    move-result-object v0

    .line 43
    check-cast v0, Lxhd;

    .line 44
    .line 45
    const-string v1, "Invalid color string for %s: %s"

    .line 46
    .line 47
    invoke-interface {v0, v1, p1, p0}, Lxhd;->I(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 48
    .line 49
    .line 50
    const/4 p0, 0x0

    .line 51
    :goto_0
    return-object p0
.end method

.method private final c()Ljava/util/List;
    .locals 2

    .line 1
    new-instance v0, Ljava/util/ArrayList;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    .line 4
    .line 5
    .line 6
    iget-object p0, p0, Lrsq;->b:Landroid/util/JsonReader;

    .line 7
    .line 8
    invoke-virtual {p0}, Landroid/util/JsonReader;->beginArray()V

    .line 9
    .line 10
    .line 11
    :goto_0
    invoke-virtual {p0}, Landroid/util/JsonReader;->hasNext()Z

    .line 12
    .line 13
    .line 14
    move-result v1

    .line 15
    if-eqz v1, :cond_0

    .line 16
    .line 17
    invoke-virtual {p0}, Landroid/util/JsonReader;->nextString()Ljava/lang/String;

    .line 18
    .line 19
    .line 20
    move-result-object v1

    .line 21
    invoke-interface {v0, v1}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 22
    .line 23
    .line 24
    goto :goto_0

    .line 25
    :cond_0
    invoke-virtual {p0}, Landroid/util/JsonReader;->endArray()V

    .line 26
    .line 27
    .line 28
    return-object v0
.end method


# virtual methods
.method public final a()Lrxd;
    .locals 13

    .line 1
    const-string v5, "ThemePackageMetadataJsonParser.java"

    .line 2
    .line 3
    :try_start_0
    sget-object v0, Lrxd;->a:Lrxd;

    .line 4
    .line 5
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 6
    .line 7
    .line 8
    move-result-object v0

    .line 9
    iget-object v1, p0, Lrsq;->b:Landroid/util/JsonReader;

    .line 10
    .line 11
    invoke-virtual {v1}, Landroid/util/JsonReader;->beginObject()V

    .line 12
    .line 13
    .line 14
    :goto_0
    invoke-virtual {v1}, Landroid/util/JsonReader;->hasNext()Z

    .line 15
    .line 16
    .line 17
    move-result v2

    .line 18
    if-eqz v2, :cond_11

    .line 19
    .line 20
    invoke-virtual {v1}, Landroid/util/JsonReader;->nextName()Ljava/lang/String;

    .line 21
    .line 22
    .line 23
    move-result-object v2

    .line 24
    invoke-virtual {v2}, Ljava/lang/String;->hashCode()I

    .line 25
    .line 26
    .line 27
    move-result v3
    :try_end_0
    .catch Ljava/io/IOException; {:try_start_0 .. :try_end_0} :catch_3
    .catch Ljava/lang/IllegalStateException; {:try_start_0 .. :try_end_0} :catch_2
    .catch Ljava/lang/AssertionError; {:try_start_0 .. :try_end_0} :catch_1

    .line 28
    const-string v4, "style_sheets"

    .line 29
    .line 30
    const-string v6, "Unexpected field: %s"

    .line 31
    .line 32
    const-string v7, "ThemePackageMetadataJsonParser.java"

    .line 33
    .line 34
    const-string v8, "com/google/android/libraries/inputmethod/theme/inflater/ThemePackageMetadataJsonParser"

    .line 35
    .line 36
    sparse-switch v3, :sswitch_data_0

    .line 37
    .line 38
    .line 39
    goto/16 :goto_b

    .line 40
    .line 41
    :sswitch_0
    const-string v3, "dynamic_color_spec"

    .line 42
    .line 43
    invoke-virtual {v2, v3}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 44
    .line 45
    .line 46
    move-result v3

    .line 47
    if-eqz v3, :cond_10

    .line 48
    .line 49
    :try_start_1
    sget-object v2, Lrwk;->a:Lrwk;

    .line 50
    .line 51
    invoke-virtual {v2}, Laaxe;->n()Laawz;

    .line 52
    .line 53
    .line 54
    move-result-object v2

    .line 55
    invoke-virtual {v1}, Landroid/util/JsonReader;->beginObject()V

    .line 56
    .line 57
    .line 58
    :goto_1
    invoke-virtual {v1}, Landroid/util/JsonReader;->hasNext()Z

    .line 59
    .line 60
    .line 61
    move-result v3

    .line 62
    if-eqz v3, :cond_4

    .line 63
    .line 64
    invoke-virtual {v1}, Landroid/util/JsonReader;->nextName()Ljava/lang/String;

    .line 65
    .line 66
    .line 67
    move-result-object v3

    .line 68
    invoke-virtual {v3}, Ljava/lang/String;->hashCode()I

    .line 69
    .line 70
    .line 71
    move-result v4
    :try_end_1
    .catch Ljava/io/IOException; {:try_start_1 .. :try_end_1} :catch_3
    .catch Ljava/lang/IllegalStateException; {:try_start_1 .. :try_end_1} :catch_2
    .catch Ljava/lang/AssertionError; {:try_start_1 .. :try_end_1} :catch_1

    .line 72
    const v6, -0x7678f7eb

    .line 73
    .line 74
    .line 75
    if-eq v4, v6, :cond_1

    .line 76
    .line 77
    const v6, -0x6137b31a

    .line 78
    .line 79
    .line 80
    if-eq v4, v6, :cond_0

    .line 81
    .line 82
    const v6, -0x1f8f1aa6

    .line 83
    .line 84
    .line 85
    if-ne v4, v6, :cond_2

    .line 86
    .line 87
    const-string v4, "default_label_color"

    .line 88
    .line 89
    invoke-virtual {v3, v4}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 90
    .line 91
    .line 92
    move-result v4

    .line 93
    if-eqz v4, :cond_2

    .line 94
    .line 95
    :try_start_2
    invoke-direct {p0, v3}, Lrsq;->b(Ljava/lang/String;)Ljava/lang/Integer;

    .line 96
    .line 97
    .line 98
    move-result-object v3

    .line 99
    if-eqz v3, :cond_3

    .line 100
    .line 101
    invoke-virtual {v3}, Ljava/lang/Integer;->intValue()I

    .line 102
    .line 103
    .line 104
    move-result v3

    .line 105
    invoke-virtual {v2}, Laawz;->O()V

    .line 106
    .line 107
    .line 108
    iget-object v4, v2, Laawz;->b:Laaxe;

    .line 109
    .line 110
    check-cast v4, Lrwk;

    .line 111
    .line 112
    iget v6, v4, Lrwk;->b:I

    .line 113
    .line 114
    or-int/lit8 v6, v6, 0x2

    .line 115
    .line 116
    iput v6, v4, Lrwk;->b:I

    .line 117
    .line 118
    iput v3, v4, Lrwk;->d:I
    :try_end_2
    .catch Ljava/io/IOException; {:try_start_2 .. :try_end_2} :catch_3
    .catch Ljava/lang/IllegalStateException; {:try_start_2 .. :try_end_2} :catch_2
    .catch Ljava/lang/AssertionError; {:try_start_2 .. :try_end_2} :catch_1

    .line 119
    .line 120
    goto :goto_2

    .line 121
    :cond_0
    const-string v4, "bordered_key_background_color"

    .line 122
    .line 123
    invoke-virtual {v3, v4}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 124
    .line 125
    .line 126
    move-result v4

    .line 127
    if-eqz v4, :cond_2

    .line 128
    .line 129
    :try_start_3
    invoke-direct {p0, v3}, Lrsq;->b(Ljava/lang/String;)Ljava/lang/Integer;

    .line 130
    .line 131
    .line 132
    move-result-object v3

    .line 133
    if-eqz v3, :cond_3

    .line 134
    .line 135
    invoke-virtual {v3}, Ljava/lang/Integer;->intValue()I

    .line 136
    .line 137
    .line 138
    move-result v3

    .line 139
    invoke-virtual {v2}, Laawz;->O()V

    .line 140
    .line 141
    .line 142
    iget-object v4, v2, Laawz;->b:Laaxe;

    .line 143
    .line 144
    check-cast v4, Lrwk;

    .line 145
    .line 146
    iget v6, v4, Lrwk;->b:I

    .line 147
    .line 148
    or-int/lit8 v6, v6, 0x4

    .line 149
    .line 150
    iput v6, v4, Lrwk;->b:I

    .line 151
    .line 152
    iput v3, v4, Lrwk;->e:I
    :try_end_3
    .catch Ljava/io/IOException; {:try_start_3 .. :try_end_3} :catch_3
    .catch Ljava/lang/IllegalStateException; {:try_start_3 .. :try_end_3} :catch_2
    .catch Ljava/lang/AssertionError; {:try_start_3 .. :try_end_3} :catch_1

    .line 153
    .line 154
    goto :goto_2

    .line 155
    :cond_1
    const-string v4, "seed_color"

    .line 156
    .line 157
    invoke-virtual {v3, v4}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 158
    .line 159
    .line 160
    move-result v4

    .line 161
    if-eqz v4, :cond_2

    .line 162
    .line 163
    :try_start_4
    invoke-direct {p0, v3}, Lrsq;->b(Ljava/lang/String;)Ljava/lang/Integer;

    .line 164
    .line 165
    .line 166
    move-result-object v3

    .line 167
    if-eqz v3, :cond_3

    .line 168
    .line 169
    invoke-virtual {v3}, Ljava/lang/Integer;->intValue()I

    .line 170
    .line 171
    .line 172
    move-result v3

    .line 173
    invoke-virtual {v2}, Laawz;->O()V

    .line 174
    .line 175
    .line 176
    iget-object v4, v2, Laawz;->b:Laaxe;

    .line 177
    .line 178
    check-cast v4, Lrwk;

    .line 179
    .line 180
    iget v6, v4, Lrwk;->b:I

    .line 181
    .line 182
    or-int/lit8 v6, v6, 0x1

    .line 183
    .line 184
    iput v6, v4, Lrwk;->b:I

    .line 185
    .line 186
    iput v3, v4, Lrwk;->c:I

    .line 187
    .line 188
    goto :goto_2

    .line 189
    :cond_2
    sget-object v4, Lrsq;->a:Lxhg;

    .line 190
    .line 191
    invoke-virtual {v4}, Lxgw;->d()Lxhu;

    .line 192
    .line 193
    .line 194
    move-result-object v4

    .line 195
    check-cast v4, Lxhd;

    .line 196
    .line 197
    const-string v6, "parseDynamicColorSpec"

    .line 198
    .line 199
    const/16 v9, 0xef

    .line 200
    .line 201
    invoke-interface {v4, v8, v6, v9, v7}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 202
    .line 203
    .line 204
    move-result-object v4

    .line 205
    check-cast v4, Lxhd;

    .line 206
    .line 207
    const-string v6, "Unexpected field in dynamic_color_spec: %s"

    .line 208
    .line 209
    invoke-interface {v4, v6, v3}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 210
    .line 211
    .line 212
    invoke-virtual {v1}, Landroid/util/JsonReader;->skipValue()V

    .line 213
    .line 214
    .line 215
    :cond_3
    :goto_2
    goto/16 :goto_1

    .line 216
    .line 217
    :cond_4
    invoke-virtual {v1}, Landroid/util/JsonReader;->endObject()V

    .line 218
    .line 219
    .line 220
    invoke-virtual {v2}, Laawz;->J()Laaxe;

    .line 221
    .line 222
    .line 223
    move-result-object v2

    .line 224
    check-cast v2, Lrwk;

    .line 225
    .line 226
    invoke-virtual {v0}, Laawz;->O()V

    .line 227
    .line 228
    .line 229
    iget-object v3, v0, Laawz;->b:Laaxe;

    .line 230
    .line 231
    check-cast v3, Lrxd;

    .line 232
    .line 233
    invoke-static {v2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 234
    .line 235
    .line 236
    iput-object v2, v3, Lrxd;->m:Lrwk;

    .line 237
    .line 238
    iget v2, v3, Lrxd;->b:I

    .line 239
    .line 240
    or-int/lit8 v2, v2, 0x40

    .line 241
    .line 242
    iput v2, v3, Lrxd;->b:I
    :try_end_4
    .catch Ljava/io/IOException; {:try_start_4 .. :try_end_4} :catch_3
    .catch Ljava/lang/IllegalStateException; {:try_start_4 .. :try_end_4} :catch_2
    .catch Ljava/lang/AssertionError; {:try_start_4 .. :try_end_4} :catch_1

    .line 243
    .line 244
    goto/16 :goto_c

    .line 245
    .line 246
    :sswitch_1
    invoke-virtual {v2, v4}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 247
    .line 248
    .line 249
    move-result v3

    .line 250
    if-eqz v3, :cond_10

    .line 251
    .line 252
    :try_start_5
    invoke-direct {p0}, Lrsq;->c()Ljava/util/List;

    .line 253
    .line 254
    .line 255
    move-result-object v2

    .line 256
    invoke-virtual {v0}, Laawz;->O()V

    .line 257
    .line 258
    .line 259
    iget-object v3, v0, Laawz;->b:Laaxe;

    .line 260
    .line 261
    check-cast v3, Lrxd;

    .line 262
    .line 263
    invoke-virtual {v3}, Lrxd;->c()V

    .line 264
    .line 265
    .line 266
    iget-object v3, v3, Lrxd;->d:Laaxu;

    .line 267
    .line 268
    invoke-static {v2, v3}, Laavo;->C(Ljava/lang/Iterable;Ljava/util/List;)V
    :try_end_5
    .catch Ljava/io/IOException; {:try_start_5 .. :try_end_5} :catch_3
    .catch Ljava/lang/IllegalStateException; {:try_start_5 .. :try_end_5} :catch_2
    .catch Ljava/lang/AssertionError; {:try_start_5 .. :try_end_5} :catch_1

    .line 269
    .line 270
    .line 271
    goto/16 :goto_c

    .line 272
    .line 273
    :sswitch_2
    const-string v3, "is_light_theme"

    .line 274
    .line 275
    invoke-virtual {v2, v3}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 276
    .line 277
    .line 278
    move-result v3

    .line 279
    if-eqz v3, :cond_10

    .line 280
    .line 281
    :try_start_6
    invoke-virtual {v1}, Landroid/util/JsonReader;->nextBoolean()Z

    .line 282
    .line 283
    .line 284
    move-result v2

    .line 285
    invoke-virtual {v0}, Laawz;->O()V

    .line 286
    .line 287
    .line 288
    iget-object v3, v0, Laawz;->b:Laaxe;

    .line 289
    .line 290
    check-cast v3, Lrxd;

    .line 291
    .line 292
    iget v4, v3, Lrxd;->b:I

    .line 293
    .line 294
    or-int/lit8 v4, v4, 0x10

    .line 295
    .line 296
    iput v4, v3, Lrxd;->b:I

    .line 297
    .line 298
    iput-boolean v2, v3, Lrxd;->j:Z
    :try_end_6
    .catch Ljava/io/IOException; {:try_start_6 .. :try_end_6} :catch_3
    .catch Ljava/lang/IllegalStateException; {:try_start_6 .. :try_end_6} :catch_2
    .catch Ljava/lang/AssertionError; {:try_start_6 .. :try_end_6} :catch_1

    .line 299
    .line 300
    goto/16 :goto_c

    .line 301
    .line 302
    :sswitch_3
    const-string v3, "name"

    .line 303
    .line 304
    invoke-virtual {v2, v3}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 305
    .line 306
    .line 307
    move-result v3

    .line 308
    if-eqz v3, :cond_10

    .line 309
    .line 310
    :try_start_7
    invoke-virtual {v1}, Landroid/util/JsonReader;->nextString()Ljava/lang/String;

    .line 311
    .line 312
    .line 313
    move-result-object v2

    .line 314
    invoke-virtual {v0}, Laawz;->O()V

    .line 315
    .line 316
    .line 317
    iget-object v3, v0, Laawz;->b:Laaxe;

    .line 318
    .line 319
    check-cast v3, Lrxd;

    .line 320
    .line 321
    invoke-static {v2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 322
    .line 323
    .line 324
    iget v4, v3, Lrxd;->b:I

    .line 325
    .line 326
    or-int/lit8 v4, v4, 0x2

    .line 327
    .line 328
    iput v4, v3, Lrxd;->b:I

    .line 329
    .line 330
    iput-object v2, v3, Lrxd;->f:Ljava/lang/String;
    :try_end_7
    .catch Ljava/io/IOException; {:try_start_7 .. :try_end_7} :catch_3
    .catch Ljava/lang/IllegalStateException; {:try_start_7 .. :try_end_7} :catch_2
    .catch Ljava/lang/AssertionError; {:try_start_7 .. :try_end_7} :catch_1

    .line 331
    .line 332
    goto/16 :goto_c

    .line 333
    .line 334
    :sswitch_4
    const-string v3, "id"

    .line 335
    .line 336
    invoke-virtual {v2, v3}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 337
    .line 338
    .line 339
    move-result v3

    .line 340
    if-eqz v3, :cond_10

    .line 341
    .line 342
    :try_start_8
    invoke-virtual {v1}, Landroid/util/JsonReader;->nextString()Ljava/lang/String;

    .line 343
    .line 344
    .line 345
    move-result-object v2

    .line 346
    invoke-virtual {v0}, Laawz;->O()V

    .line 347
    .line 348
    .line 349
    iget-object v3, v0, Laawz;->b:Laaxe;

    .line 350
    .line 351
    check-cast v3, Lrxd;

    .line 352
    .line 353
    invoke-static {v2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 354
    .line 355
    .line 356
    iget v4, v3, Lrxd;->b:I

    .line 357
    .line 358
    or-int/lit8 v4, v4, 0x8

    .line 359
    .line 360
    iput v4, v3, Lrxd;->b:I

    .line 361
    .line 362
    iput-object v2, v3, Lrxd;->i:Ljava/lang/String;
    :try_end_8
    .catch Ljava/io/IOException; {:try_start_8 .. :try_end_8} :catch_3
    .catch Ljava/lang/IllegalStateException; {:try_start_8 .. :try_end_8} :catch_2
    .catch Ljava/lang/AssertionError; {:try_start_8 .. :try_end_8} :catch_1

    .line 363
    .line 364
    goto/16 :goto_c

    .line 365
    .line 366
    :sswitch_5
    const-string v3, "prefer_key_border"

    .line 367
    .line 368
    invoke-virtual {v2, v3}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 369
    .line 370
    .line 371
    move-result v3

    .line 372
    if-eqz v3, :cond_10

    .line 373
    .line 374
    :try_start_9
    invoke-virtual {v1}, Landroid/util/JsonReader;->nextBoolean()Z

    .line 375
    .line 376
    .line 377
    move-result v2

    .line 378
    invoke-virtual {v0}, Laawz;->O()V

    .line 379
    .line 380
    .line 381
    iget-object v3, v0, Laawz;->b:Laaxe;

    .line 382
    .line 383
    check-cast v3, Lrxd;

    .line 384
    .line 385
    iget v4, v3, Lrxd;->b:I

    .line 386
    .line 387
    or-int/lit8 v4, v4, 0x4

    .line 388
    .line 389
    iput v4, v3, Lrxd;->b:I

    .line 390
    .line 391
    iput-boolean v2, v3, Lrxd;->h:Z
    :try_end_9
    .catch Ljava/io/IOException; {:try_start_9 .. :try_end_9} :catch_3
    .catch Ljava/lang/IllegalStateException; {:try_start_9 .. :try_end_9} :catch_2
    .catch Ljava/lang/AssertionError; {:try_start_9 .. :try_end_9} :catch_1

    .line 392
    .line 393
    goto/16 :goto_c

    .line 394
    .line 395
    :sswitch_6
    const-string v3, "localized_names"

    .line 396
    .line 397
    invoke-virtual {v2, v3}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 398
    .line 399
    .line 400
    move-result v3

    .line 401
    if-eqz v3, :cond_10

    .line 402
    .line 403
    :try_start_a
    new-instance v2, Ljava/util/ArrayList;

    .line 404
    .line 405
    invoke-direct {v2}, Ljava/util/ArrayList;-><init>()V

    .line 406
    .line 407
    .line 408
    invoke-virtual {v1}, Landroid/util/JsonReader;->beginArray()V

    .line 409
    .line 410
    .line 411
    :goto_3
    invoke-virtual {v1}, Landroid/util/JsonReader;->hasNext()Z

    .line 412
    .line 413
    .line 414
    move-result v3

    .line 415
    if-eqz v3, :cond_8

    .line 416
    .line 417
    sget-object v3, Lrxa;->a:Lrxa;

    .line 418
    .line 419
    invoke-virtual {v3}, Laaxe;->n()Laawz;

    .line 420
    .line 421
    .line 422
    move-result-object v3

    .line 423
    invoke-virtual {v1}, Landroid/util/JsonReader;->beginObject()V

    .line 424
    .line 425
    .line 426
    :goto_4
    invoke-virtual {v1}, Landroid/util/JsonReader;->hasNext()Z

    .line 427
    .line 428
    .line 429
    move-result v4

    .line 430
    if-eqz v4, :cond_7

    .line 431
    .line 432
    invoke-virtual {v1}, Landroid/util/JsonReader;->nextName()Ljava/lang/String;

    .line 433
    .line 434
    .line 435
    move-result-object v4

    .line 436
    invoke-virtual {v4}, Ljava/lang/String;->hashCode()I

    .line 437
    .line 438
    .line 439
    move-result v9
    :try_end_a
    .catch Ljava/io/IOException; {:try_start_a .. :try_end_a} :catch_3
    .catch Ljava/lang/IllegalStateException; {:try_start_a .. :try_end_a} :catch_2
    .catch Ljava/lang/AssertionError; {:try_start_a .. :try_end_a} :catch_1

    .line 440
    const v10, -0x4169f1a6

    .line 441
    .line 442
    .line 443
    if-eq v9, v10, :cond_5

    .line 444
    .line 445
    const v10, 0x6ac9171

    .line 446
    .line 447
    .line 448
    if-ne v9, v10, :cond_6

    .line 449
    .line 450
    const-string v9, "value"

    .line 451
    .line 452
    invoke-virtual {v4, v9}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 453
    .line 454
    .line 455
    move-result v9

    .line 456
    if-eqz v9, :cond_6

    .line 457
    .line 458
    :try_start_b
    invoke-virtual {v1}, Landroid/util/JsonReader;->nextString()Ljava/lang/String;

    .line 459
    .line 460
    .line 461
    move-result-object v4

    .line 462
    invoke-virtual {v3}, Laawz;->O()V

    .line 463
    .line 464
    .line 465
    iget-object v9, v3, Laawz;->b:Laaxe;

    .line 466
    .line 467
    check-cast v9, Lrxa;

    .line 468
    .line 469
    invoke-static {v4}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 470
    .line 471
    .line 472
    iget v10, v9, Lrxa;->b:I

    .line 473
    .line 474
    or-int/lit8 v10, v10, 0x1

    .line 475
    .line 476
    iput v10, v9, Lrxa;->b:I

    .line 477
    .line 478
    iput-object v4, v9, Lrxa;->c:Ljava/lang/String;
    :try_end_b
    .catch Ljava/io/IOException; {:try_start_b .. :try_end_b} :catch_3
    .catch Ljava/lang/IllegalStateException; {:try_start_b .. :try_end_b} :catch_2
    .catch Ljava/lang/AssertionError; {:try_start_b .. :try_end_b} :catch_1

    .line 479
    .line 480
    goto :goto_5

    .line 481
    :cond_5
    const-string v9, "locale"

    .line 482
    .line 483
    invoke-virtual {v4, v9}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 484
    .line 485
    .line 486
    move-result v9

    .line 487
    if-eqz v9, :cond_6

    .line 488
    .line 489
    :try_start_c
    invoke-virtual {v1}, Landroid/util/JsonReader;->nextString()Ljava/lang/String;

    .line 490
    .line 491
    .line 492
    move-result-object v4

    .line 493
    invoke-virtual {v3}, Laawz;->O()V

    .line 494
    .line 495
    .line 496
    iget-object v9, v3, Laawz;->b:Laaxe;

    .line 497
    .line 498
    check-cast v9, Lrxa;

    .line 499
    .line 500
    invoke-static {v4}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 501
    .line 502
    .line 503
    iget v10, v9, Lrxa;->b:I

    .line 504
    .line 505
    or-int/lit8 v10, v10, 0x2

    .line 506
    .line 507
    iput v10, v9, Lrxa;->b:I

    .line 508
    .line 509
    iput-object v4, v9, Lrxa;->d:Ljava/lang/String;

    .line 510
    .line 511
    goto :goto_5

    .line 512
    :cond_6
    sget-object v9, Lrsq;->a:Lxhg;

    .line 513
    .line 514
    invoke-virtual {v9}, Lxgw;->d()Lxhu;

    .line 515
    .line 516
    .line 517
    move-result-object v9

    .line 518
    check-cast v9, Lxhd;

    .line 519
    .line 520
    const-string v10, "parseLocalizedString"

    .line 521
    .line 522
    const/16 v11, 0xbb

    .line 523
    .line 524
    invoke-interface {v9, v8, v10, v11, v7}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 525
    .line 526
    .line 527
    move-result-object v9

    .line 528
    check-cast v9, Lxhd;

    .line 529
    .line 530
    invoke-interface {v9, v6, v4}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 531
    .line 532
    .line 533
    invoke-virtual {v1}, Landroid/util/JsonReader;->skipValue()V

    .line 534
    .line 535
    .line 536
    :goto_5
    goto :goto_4

    .line 537
    :cond_7
    invoke-virtual {v1}, Landroid/util/JsonReader;->endObject()V

    .line 538
    .line 539
    .line 540
    invoke-virtual {v3}, Laawz;->J()Laaxe;

    .line 541
    .line 542
    .line 543
    move-result-object v3

    .line 544
    check-cast v3, Lrxa;

    .line 545
    .line 546
    invoke-interface {v2, v3}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 547
    .line 548
    .line 549
    goto/16 :goto_3

    .line 550
    .line 551
    :cond_8
    invoke-virtual {v1}, Landroid/util/JsonReader;->endArray()V

    .line 552
    .line 553
    .line 554
    invoke-virtual {v0}, Laawz;->O()V

    .line 555
    .line 556
    .line 557
    iget-object v3, v0, Laawz;->b:Laaxe;

    .line 558
    .line 559
    check-cast v3, Lrxd;

    .line 560
    .line 561
    iget-object v4, v3, Lrxd;->g:Laaxu;

    .line 562
    .line 563
    invoke-interface {v4}, Laaxu;->c()Z

    .line 564
    .line 565
    .line 566
    move-result v6

    .line 567
    if-nez v6, :cond_9

    .line 568
    .line 569
    invoke-static {v4}, Laaxe;->E(Laaxu;)Laaxu;

    .line 570
    .line 571
    .line 572
    move-result-object v4

    .line 573
    iput-object v4, v3, Lrxd;->g:Laaxu;

    .line 574
    .line 575
    :cond_9
    iget-object v3, v3, Lrxd;->g:Laaxu;

    .line 576
    .line 577
    invoke-static {v2, v3}, Laavo;->C(Ljava/lang/Iterable;Ljava/util/List;)V
    :try_end_c
    .catch Ljava/io/IOException; {:try_start_c .. :try_end_c} :catch_3
    .catch Ljava/lang/IllegalStateException; {:try_start_c .. :try_end_c} :catch_2
    .catch Ljava/lang/AssertionError; {:try_start_c .. :try_end_c} :catch_1

    .line 578
    .line 579
    .line 580
    goto/16 :goto_c

    .line 581
    .line 582
    :sswitch_7
    const-string v3, "flavors"

    .line 583
    .line 584
    invoke-virtual {v2, v3}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 585
    .line 586
    .line 587
    move-result v3

    .line 588
    if-eqz v3, :cond_10

    .line 589
    .line 590
    :try_start_d
    new-instance v2, Ljava/util/ArrayList;

    .line 591
    .line 592
    invoke-direct {v2}, Ljava/util/ArrayList;-><init>()V

    .line 593
    .line 594
    .line 595
    invoke-virtual {v1}, Landroid/util/JsonReader;->beginArray()V

    .line 596
    .line 597
    .line 598
    :goto_6
    invoke-virtual {v1}, Landroid/util/JsonReader;->hasNext()Z

    .line 599
    .line 600
    .line 601
    move-result v3

    .line 602
    if-eqz v3, :cond_f

    .line 603
    .line 604
    sget-object v3, Lrxc;->a:Lrxc;

    .line 605
    .line 606
    invoke-virtual {v3}, Laaxe;->n()Laawz;

    .line 607
    .line 608
    .line 609
    move-result-object v3

    .line 610
    invoke-virtual {v1}, Landroid/util/JsonReader;->beginObject()V

    .line 611
    .line 612
    .line 613
    :goto_7
    invoke-virtual {v1}, Landroid/util/JsonReader;->hasNext()Z

    .line 614
    .line 615
    .line 616
    move-result v9

    .line 617
    if-eqz v9, :cond_e

    .line 618
    .line 619
    invoke-virtual {v1}, Landroid/util/JsonReader;->nextName()Ljava/lang/String;

    .line 620
    .line 621
    .line 622
    move-result-object v9

    .line 623
    invoke-virtual {v9}, Ljava/lang/String;->hashCode()I

    .line 624
    .line 625
    .line 626
    move-result v10
    :try_end_d
    .catch Ljava/io/IOException; {:try_start_d .. :try_end_d} :catch_3
    .catch Ljava/lang/IllegalStateException; {:try_start_d .. :try_end_d} :catch_2
    .catch Ljava/lang/AssertionError; {:try_start_d .. :try_end_d} :catch_1

    .line 627
    const v11, 0x368f3a

    .line 628
    .line 629
    .line 630
    if-eq v10, v11, :cond_a

    .line 631
    .line 632
    const v11, 0x57709542

    .line 633
    .line 634
    .line 635
    if-ne v10, v11, :cond_d

    .line 636
    .line 637
    invoke-virtual {v9, v4}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 638
    .line 639
    .line 640
    move-result v10

    .line 641
    if-eqz v10, :cond_d

    .line 642
    .line 643
    :try_start_e
    invoke-direct {p0}, Lrsq;->c()Ljava/util/List;

    .line 644
    .line 645
    .line 646
    move-result-object v9

    .line 647
    invoke-virtual {v3}, Laawz;->O()V

    .line 648
    .line 649
    .line 650
    iget-object v10, v3, Laawz;->b:Laaxe;

    .line 651
    .line 652
    check-cast v10, Lrxc;

    .line 653
    .line 654
    invoke-virtual {v10}, Lrxc;->b()V

    .line 655
    .line 656
    .line 657
    iget-object v10, v10, Lrxc;->d:Laaxu;

    .line 658
    .line 659
    invoke-static {v9, v10}, Laavo;->C(Ljava/lang/Iterable;Ljava/util/List;)V
    :try_end_e
    .catch Ljava/io/IOException; {:try_start_e .. :try_end_e} :catch_3
    .catch Ljava/lang/IllegalStateException; {:try_start_e .. :try_end_e} :catch_2
    .catch Ljava/lang/AssertionError; {:try_start_e .. :try_end_e} :catch_1

    .line 660
    .line 661
    .line 662
    goto/16 :goto_a

    .line 663
    .line 664
    :cond_a
    const-string v10, "type"

    .line 665
    .line 666
    invoke-virtual {v9, v10}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 667
    .line 668
    .line 669
    move-result v10

    .line 670
    if-eqz v10, :cond_d

    .line 671
    .line 672
    :try_start_f
    invoke-virtual {v1}, Landroid/util/JsonReader;->nextString()Ljava/lang/String;

    .line 673
    .line 674
    .line 675
    move-result-object v9

    .line 676
    invoke-static {v9}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 677
    .line 678
    .line 679
    move-result v10

    .line 680
    if-eqz v10, :cond_b

    .line 681
    .line 682
    sget-object v9, Lrxb;->a:Lrxb;

    .line 683
    .line 684
    goto/16 :goto_9

    .line 685
    .line 686
    :cond_b
    sget-object v10, Ljava/util/Locale;->US:Ljava/util/Locale;

    .line 687
    .line 688
    invoke-virtual {v9, v10}, Ljava/lang/String;->toUpperCase(Ljava/util/Locale;)Ljava/lang/String;

    .line 689
    .line 690
    .line 691
    move-result-object v10

    .line 692
    invoke-virtual {v10}, Ljava/lang/String;->hashCode()I

    .line 693
    .line 694
    .line 695
    move-result v11
    :try_end_f
    .catch Ljava/io/IOException; {:try_start_f .. :try_end_f} :catch_3
    .catch Ljava/lang/IllegalStateException; {:try_start_f .. :try_end_f} :catch_2
    .catch Ljava/lang/AssertionError; {:try_start_f .. :try_end_f} :catch_1

    .line 696
    sparse-switch v11, :sswitch_data_1

    .line 697
    .line 698
    .line 699
    goto/16 :goto_8

    .line 700
    .line 701
    :sswitch_8
    const-string v11, "BORDER"

    .line 702
    .line 703
    invoke-virtual {v10, v11}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 704
    .line 705
    .line 706
    move-result v10

    .line 707
    if-eqz v10, :cond_c

    .line 708
    .line 709
    :try_start_10
    sget-object v9, Lrxb;->b:Lrxb;
    :try_end_10
    .catch Ljava/io/IOException; {:try_start_10 .. :try_end_10} :catch_3
    .catch Ljava/lang/IllegalStateException; {:try_start_10 .. :try_end_10} :catch_2
    .catch Ljava/lang/AssertionError; {:try_start_10 .. :try_end_10} :catch_1

    .line 710
    .line 711
    goto/16 :goto_9

    .line 712
    .line 713
    :sswitch_9
    const-string v11, "XHDPI"

    .line 714
    .line 715
    invoke-virtual {v10, v11}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 716
    .line 717
    .line 718
    move-result v10

    .line 719
    if-eqz v10, :cond_c

    .line 720
    .line 721
    :try_start_11
    sget-object v9, Lrxb;->k:Lrxb;
    :try_end_11
    .catch Ljava/io/IOException; {:try_start_11 .. :try_end_11} :catch_3
    .catch Ljava/lang/IllegalStateException; {:try_start_11 .. :try_end_11} :catch_2
    .catch Ljava/lang/AssertionError; {:try_start_11 .. :try_end_11} :catch_1

    .line 722
    .line 723
    goto/16 :goto_9

    .line 724
    .line 725
    :sswitch_a
    const-string v11, "MDPI"

    .line 726
    .line 727
    invoke-virtual {v10, v11}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 728
    .line 729
    .line 730
    move-result v10

    .line 731
    if-eqz v10, :cond_c

    .line 732
    .line 733
    :try_start_12
    sget-object v9, Lrxb;->i:Lrxb;
    :try_end_12
    .catch Ljava/io/IOException; {:try_start_12 .. :try_end_12} :catch_3
    .catch Ljava/lang/IllegalStateException; {:try_start_12 .. :try_end_12} :catch_2
    .catch Ljava/lang/AssertionError; {:try_start_12 .. :try_end_12} :catch_1

    .line 734
    .line 735
    goto/16 :goto_9

    .line 736
    .line 737
    :sswitch_b
    const-string v11, "LDPI"

    .line 738
    .line 739
    invoke-virtual {v10, v11}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 740
    .line 741
    .line 742
    move-result v10

    .line 743
    if-eqz v10, :cond_c

    .line 744
    .line 745
    :try_start_13
    sget-object v9, Lrxb;->h:Lrxb;
    :try_end_13
    .catch Ljava/io/IOException; {:try_start_13 .. :try_end_13} :catch_3
    .catch Ljava/lang/IllegalStateException; {:try_start_13 .. :try_end_13} :catch_2
    .catch Ljava/lang/AssertionError; {:try_start_13 .. :try_end_13} :catch_1

    .line 746
    .line 747
    goto :goto_9

    .line 748
    :sswitch_c
    const-string v11, "HDPI"

    .line 749
    .line 750
    invoke-virtual {v10, v11}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 751
    .line 752
    .line 753
    move-result v10

    .line 754
    if-eqz v10, :cond_c

    .line 755
    .line 756
    :try_start_14
    sget-object v9, Lrxb;->j:Lrxb;
    :try_end_14
    .catch Ljava/io/IOException; {:try_start_14 .. :try_end_14} :catch_3
    .catch Ljava/lang/IllegalStateException; {:try_start_14 .. :try_end_14} :catch_2
    .catch Ljava/lang/AssertionError; {:try_start_14 .. :try_end_14} :catch_1

    .line 757
    .line 758
    goto :goto_9

    .line 759
    :sswitch_d
    const-string v11, "LANDSCAPE"

    .line 760
    .line 761
    invoke-virtual {v10, v11}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 762
    .line 763
    .line 764
    move-result v10

    .line 765
    if-eqz v10, :cond_c

    .line 766
    .line 767
    :try_start_15
    sget-object v9, Lrxb;->g:Lrxb;
    :try_end_15
    .catch Ljava/io/IOException; {:try_start_15 .. :try_end_15} :catch_3
    .catch Ljava/lang/IllegalStateException; {:try_start_15 .. :try_end_15} :catch_2
    .catch Ljava/lang/AssertionError; {:try_start_15 .. :try_end_15} :catch_1

    .line 768
    .line 769
    goto :goto_9

    .line 770
    :sswitch_e
    const-string v11, "XXXHDPI"

    .line 771
    .line 772
    invoke-virtual {v10, v11}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 773
    .line 774
    .line 775
    move-result v10

    .line 776
    if-eqz v10, :cond_c

    .line 777
    .line 778
    :try_start_16
    sget-object v9, Lrxb;->m:Lrxb;
    :try_end_16
    .catch Ljava/io/IOException; {:try_start_16 .. :try_end_16} :catch_3
    .catch Ljava/lang/IllegalStateException; {:try_start_16 .. :try_end_16} :catch_2
    .catch Ljava/lang/AssertionError; {:try_start_16 .. :try_end_16} :catch_1

    .line 779
    .line 780
    goto :goto_9

    .line 781
    :sswitch_f
    const-string v11, "SW768DP"

    .line 782
    .line 783
    invoke-virtual {v10, v11}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 784
    .line 785
    .line 786
    move-result v10

    .line 787
    if-eqz v10, :cond_c

    .line 788
    .line 789
    :try_start_17
    sget-object v9, Lrxb;->f:Lrxb;
    :try_end_17
    .catch Ljava/io/IOException; {:try_start_17 .. :try_end_17} :catch_3
    .catch Ljava/lang/IllegalStateException; {:try_start_17 .. :try_end_17} :catch_2
    .catch Ljava/lang/AssertionError; {:try_start_17 .. :try_end_17} :catch_1

    .line 790
    .line 791
    goto :goto_9

    .line 792
    :sswitch_10
    const-string v11, "SW600DP"

    .line 793
    .line 794
    invoke-virtual {v10, v11}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 795
    .line 796
    .line 797
    move-result v10

    .line 798
    if-eqz v10, :cond_c

    .line 799
    .line 800
    :try_start_18
    sget-object v9, Lrxb;->e:Lrxb;
    :try_end_18
    .catch Ljava/io/IOException; {:try_start_18 .. :try_end_18} :catch_3
    .catch Ljava/lang/IllegalStateException; {:try_start_18 .. :try_end_18} :catch_2
    .catch Ljava/lang/AssertionError; {:try_start_18 .. :try_end_18} :catch_1

    .line 801
    .line 802
    goto :goto_9

    .line 803
    :sswitch_11
    const-string v11, "SW400DP"

    .line 804
    .line 805
    invoke-virtual {v10, v11}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 806
    .line 807
    .line 808
    move-result v10

    .line 809
    if-eqz v10, :cond_c

    .line 810
    .line 811
    :try_start_19
    sget-object v9, Lrxb;->d:Lrxb;
    :try_end_19
    .catch Ljava/io/IOException; {:try_start_19 .. :try_end_19} :catch_3
    .catch Ljava/lang/IllegalStateException; {:try_start_19 .. :try_end_19} :catch_2
    .catch Ljava/lang/AssertionError; {:try_start_19 .. :try_end_19} :catch_1

    .line 812
    .line 813
    goto :goto_9

    .line 814
    :sswitch_12
    const-string v11, "XXHDPI"

    .line 815
    .line 816
    invoke-virtual {v10, v11}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 817
    .line 818
    .line 819
    move-result v10

    .line 820
    if-eqz v10, :cond_c

    .line 821
    .line 822
    :try_start_1a
    sget-object v9, Lrxb;->l:Lrxb;

    .line 823
    .line 824
    goto :goto_9

    .line 825
    :cond_c
    :goto_8
    sget-object v10, Lrsq;->a:Lxhg;

    .line 826
    .line 827
    invoke-virtual {v10}, Lxgw;->d()Lxhu;

    .line 828
    .line 829
    .line 830
    move-result-object v10

    .line 831
    check-cast v10, Lxhd;

    .line 832
    .line 833
    const-string v11, "parseFlavorType"

    .line 834
    .line 835
    const/16 v12, 0xa1

    .line 836
    .line 837
    invoke-interface {v10, v8, v11, v12, v7}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 838
    .line 839
    .line 840
    move-result-object v10

    .line 841
    check-cast v10, Lxhd;

    .line 842
    .line 843
    const-string v11, "Unknown flavor type: %s"

    .line 844
    .line 845
    invoke-interface {v10, v11, v9}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 846
    .line 847
    .line 848
    sget-object v9, Lrxb;->a:Lrxb;

    .line 849
    .line 850
    :goto_9
    invoke-virtual {v3}, Laawz;->O()V

    .line 851
    .line 852
    .line 853
    iget-object v10, v3, Laawz;->b:Laaxe;

    .line 854
    .line 855
    check-cast v10, Lrxc;

    .line 856
    .line 857
    iget v9, v9, Lrxb;->D:I

    .line 858
    .line 859
    iput v9, v10, Lrxc;->c:I

    .line 860
    .line 861
    iget v9, v10, Lrxc;->b:I

    .line 862
    .line 863
    or-int/lit8 v9, v9, 0x1

    .line 864
    .line 865
    iput v9, v10, Lrxc;->b:I

    .line 866
    .line 867
    goto :goto_a

    .line 868
    :cond_d
    sget-object v10, Lrsq;->a:Lxhg;

    .line 869
    .line 870
    invoke-virtual {v10}, Lxgw;->d()Lxhu;

    .line 871
    .line 872
    .line 873
    move-result-object v10

    .line 874
    check-cast v10, Lxhd;

    .line 875
    .line 876
    const-string v11, "parseFlavor"

    .line 877
    .line 878
    const/16 v12, 0x86

    .line 879
    .line 880
    invoke-interface {v10, v8, v11, v12, v7}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 881
    .line 882
    .line 883
    move-result-object v10

    .line 884
    check-cast v10, Lxhd;

    .line 885
    .line 886
    invoke-interface {v10, v6, v9}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 887
    .line 888
    .line 889
    invoke-virtual {v1}, Landroid/util/JsonReader;->skipValue()V

    .line 890
    .line 891
    .line 892
    :goto_a
    goto/16 :goto_7

    .line 893
    .line 894
    :cond_e
    invoke-virtual {v1}, Landroid/util/JsonReader;->endObject()V

    .line 895
    .line 896
    .line 897
    invoke-virtual {v3}, Laawz;->J()Laaxe;

    .line 898
    .line 899
    .line 900
    move-result-object v3

    .line 901
    check-cast v3, Lrxc;

    .line 902
    .line 903
    invoke-interface {v2, v3}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 904
    .line 905
    .line 906
    goto/16 :goto_6

    .line 907
    .line 908
    :cond_f
    invoke-virtual {v1}, Landroid/util/JsonReader;->endArray()V

    .line 909
    .line 910
    .line 911
    invoke-virtual {v0}, Laawz;->O()V

    .line 912
    .line 913
    .line 914
    iget-object v3, v0, Laawz;->b:Laaxe;

    .line 915
    .line 916
    check-cast v3, Lrxd;

    .line 917
    .line 918
    invoke-virtual {v3}, Lrxd;->b()V

    .line 919
    .line 920
    .line 921
    iget-object v3, v3, Lrxd;->e:Laaxu;

    .line 922
    .line 923
    invoke-static {v2, v3}, Laavo;->C(Ljava/lang/Iterable;Ljava/util/List;)V
    :try_end_1a
    .catch Ljava/io/IOException; {:try_start_1a .. :try_end_1a} :catch_3
    .catch Ljava/lang/IllegalStateException; {:try_start_1a .. :try_end_1a} :catch_2
    .catch Ljava/lang/AssertionError; {:try_start_1a .. :try_end_1a} :catch_1

    .line 924
    .line 925
    .line 926
    goto :goto_c

    .line 927
    :sswitch_13
    const-string v3, "format_version"

    .line 928
    .line 929
    invoke-virtual {v2, v3}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 930
    .line 931
    .line 932
    move-result v3

    .line 933
    if-eqz v3, :cond_10

    .line 934
    .line 935
    :try_start_1b
    invoke-virtual {v1}, Landroid/util/JsonReader;->nextInt()I

    .line 936
    .line 937
    .line 938
    move-result v2
    :try_end_1b
    .catch Ljava/lang/NumberFormatException; {:try_start_1b .. :try_end_1b} :catch_0
    .catch Ljava/io/IOException; {:try_start_1b .. :try_end_1b} :catch_3
    .catch Ljava/lang/IllegalStateException; {:try_start_1b .. :try_end_1b} :catch_2
    .catch Ljava/lang/AssertionError; {:try_start_1b .. :try_end_1b} :catch_1

    .line 939
    :try_start_1c
    invoke-virtual {v0}, Laawz;->O()V

    .line 940
    .line 941
    .line 942
    iget-object v3, v0, Laawz;->b:Laaxe;

    .line 943
    .line 944
    check-cast v3, Lrxd;

    .line 945
    .line 946
    iget v4, v3, Lrxd;->b:I

    .line 947
    .line 948
    or-int/lit8 v4, v4, 0x1

    .line 949
    .line 950
    iput v4, v3, Lrxd;->b:I

    .line 951
    .line 952
    iput v2, v3, Lrxd;->c:I

    .line 953
    .line 954
    goto :goto_c

    .line 955
    :catch_0
    move-exception v0

    .line 956
    move-object p0, v0

    .line 957
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 958
    .line 959
    const-string v1, "Expected number, but actually not."

    .line 960
    .line 961
    invoke-direct {v0, v1, p0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 962
    .line 963
    .line 964
    throw v0
    :try_end_1c
    .catch Ljava/io/IOException; {:try_start_1c .. :try_end_1c} :catch_3
    .catch Ljava/lang/IllegalStateException; {:try_start_1c .. :try_end_1c} :catch_2
    .catch Ljava/lang/AssertionError; {:try_start_1c .. :try_end_1c} :catch_1

    .line 965
    :sswitch_14
    const-string v3, "lock_key_border"

    .line 966
    .line 967
    invoke-virtual {v2, v3}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 968
    .line 969
    .line 970
    move-result v3

    .line 971
    if-eqz v3, :cond_10

    .line 972
    .line 973
    :try_start_1d
    invoke-virtual {v1}, Landroid/util/JsonReader;->nextBoolean()Z

    .line 974
    .line 975
    .line 976
    move-result v2

    .line 977
    invoke-virtual {v0}, Laawz;->O()V

    .line 978
    .line 979
    .line 980
    iget-object v3, v0, Laawz;->b:Laaxe;

    .line 981
    .line 982
    check-cast v3, Lrxd;

    .line 983
    .line 984
    iget v4, v3, Lrxd;->b:I

    .line 985
    .line 986
    or-int/lit8 v4, v4, 0x20

    .line 987
    .line 988
    iput v4, v3, Lrxd;->b:I

    .line 989
    .line 990
    iput-boolean v2, v3, Lrxd;->k:Z

    .line 991
    .line 992
    goto :goto_c

    .line 993
    :cond_10
    :goto_b
    sget-object v3, Lrsq;->a:Lxhg;

    .line 994
    .line 995
    invoke-virtual {v3}, Lxgw;->d()Lxhu;

    .line 996
    .line 997
    .line 998
    move-result-object v3

    .line 999
    check-cast v3, Lxhd;

    .line 1000
    .line 1001
    const-string v4, "parseMetadata"

    .line 1002
    .line 1003
    const/16 v7, 0x63

    .line 1004
    .line 1005
    invoke-interface {v3, v8, v4, v7, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 1006
    .line 1007
    .line 1008
    move-result-object v3

    .line 1009
    check-cast v3, Lxhd;

    .line 1010
    .line 1011
    invoke-interface {v3, v6, v2}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 1012
    .line 1013
    .line 1014
    invoke-virtual {v1}, Landroid/util/JsonReader;->skipValue()V

    .line 1015
    .line 1016
    .line 1017
    :goto_c
    goto/16 :goto_0

    .line 1018
    .line 1019
    :cond_11
    iget-object p0, p0, Lrsq;->b:Landroid/util/JsonReader;

    .line 1020
    .line 1021
    invoke-virtual {p0}, Landroid/util/JsonReader;->endObject()V

    .line 1022
    .line 1023
    .line 1024
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 1025
    .line 1026
    .line 1027
    move-result-object p0

    .line 1028
    check-cast p0, Lrxd;
    :try_end_1d
    .catch Ljava/io/IOException; {:try_start_1d .. :try_end_1d} :catch_3
    .catch Ljava/lang/IllegalStateException; {:try_start_1d .. :try_end_1d} :catch_2
    .catch Ljava/lang/AssertionError; {:try_start_1d .. :try_end_1d} :catch_1

    .line 1029
    .line 1030
    goto :goto_e

    .line 1031
    :catch_1
    move-exception v0

    .line 1032
    goto :goto_d

    .line 1033
    :catch_2
    move-exception v0

    .line 1034
    goto :goto_d

    .line 1035
    :catch_3
    move-exception v0

    .line 1036
    :goto_d
    move-object p0, v0

    .line 1037
    move-object v6, p0

    .line 1038
    sget-object p0, Lrsq;->a:Lxhg;

    .line 1039
    .line 1040
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 1041
    .line 1042
    .line 1043
    move-result-object v0

    .line 1044
    const-string v3, "parseMetadata"

    .line 1045
    .line 1046
    const/16 v4, 0x6d

    .line 1047
    .line 1048
    const-string v1, "Error parsing metadata json file."

    .line 1049
    .line 1050
    const-string v2, "com/google/android/libraries/inputmethod/theme/inflater/ThemePackageMetadataJsonParser"

    .line 1051
    .line 1052
    invoke-static/range {v0 .. v6}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 1053
    .line 1054
    .line 1055
    const/4 p0, 0x0

    .line 1056
    :goto_e
    return-object p0

    .line 1057
    :sswitch_data_0
    .sparse-switch
        -0x715e0e60 -> :sswitch_14
        -0x63fb2b70 -> :sswitch_13
        -0x2e6ac66b -> :sswitch_7
        -0x7f3ca7c -> :sswitch_6
        -0x7028c65 -> :sswitch_5
        0xd1b -> :sswitch_4
        0x337a8b -> :sswitch_3
        0x226061cb -> :sswitch_2
        0x57709542 -> :sswitch_1
        0x68b34f17 -> :sswitch_0
    .end sparse-switch

    .line 1058
    .line 1059
    .line 1060
    .line 1061
    .line 1062
    .line 1063
    .line 1064
    .line 1065
    .line 1066
    .line 1067
    .line 1068
    .line 1069
    .line 1070
    .line 1071
    .line 1072
    .line 1073
    .line 1074
    .line 1075
    .line 1076
    .line 1077
    .line 1078
    .line 1079
    .line 1080
    .line 1081
    .line 1082
    .line 1083
    .line 1084
    .line 1085
    .line 1086
    .line 1087
    .line 1088
    .line 1089
    .line 1090
    .line 1091
    .line 1092
    .line 1093
    .line 1094
    .line 1095
    .line 1096
    .line 1097
    .line 1098
    .line 1099
    :sswitch_data_1
    .sparse-switch
        -0x64dbb10b -> :sswitch_12
        -0x41f1d724 -> :sswitch_11
        -0x41d5a822 -> :sswitch_10
        -0x41c4b85f -> :sswitch_f
        -0x35b752b3 -> :sswitch_e
        -0x4a1fd65 -> :sswitch_d
        0x21c3f5 -> :sswitch_c
        0x239571 -> :sswitch_b
        0x2409d0 -> :sswitch_a
        0x4f9d84d -> :sswitch_9
        0x751f682c -> :sswitch_8
    .end sparse-switch
.end method

.method public final close()V
    .locals 0

    .line 1
    iget-object p0, p0, Lrsq;->b:Landroid/util/JsonReader;

    .line 2
    .line 3
    invoke-static {p0}, Lnia;->a(Ljava/lang/AutoCloseable;)V

    .line 4
    .line 5
    .line 6
    return-void
.end method
