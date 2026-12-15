.class public final synthetic Lqch;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lqby;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/util/Locale;

.field public final synthetic b:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/util/Locale;Ljava/lang/Integer;I)V
    .locals 0

    .line 1
    iput p3, p0, Lqch;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lqch;->a:Ljava/util/Locale;

    .line 7
    .line 8
    iput-object p2, p0, Lqch;->b:Ljava/lang/Object;

    .line 9
    .line 10
    return-void
.end method

.method public synthetic constructor <init>(Lqcj;Ljava/util/Locale;I)V
    .locals 0

    .line 11
    iput p3, p0, Lqch;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lqch;->b:Ljava/lang/Object;

    iput-object p2, p0, Lqch;->a:Ljava/util/Locale;

    return-void
.end method


# virtual methods
.method public final a(Ljava/io/File;)Ltwu;
    .locals 7

    .line 1
    iget v0, p0, Lqch;->$cid:I

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    iget-object v0, p0, Lqch;->a:Ljava/util/Locale;

    .line 6
    .line 7
    sget-object v1, Lgfn;->a:Lxhg;

    .line 8
    .line 9
    iget-object p0, p0, Lqch;->b:Ljava/lang/Object;

    .line 10
    .line 11
    check-cast p0, Ljava/lang/Integer;

    .line 12
    .line 13
    invoke-virtual {p0}, Ljava/lang/Integer;->intValue()I

    .line 14
    .line 15
    .line 16
    move-result p0

    .line 17
    invoke-static {p1, v0}, Lgfn;->f(Ljava/io/File;Ljava/util/Locale;)Ltwu;

    .line 18
    .line 19
    .line 20
    move-result-object p1

    .line 21
    iget v0, p1, Ltwu;->e:I

    .line 22
    .line 23
    if-ne p0, v0, :cond_3

    .line 24
    .line 25
    sget-object p1, Lqbz;->b:Ltwu;

    .line 26
    .line 27
    return-object p1

    .line 28
    :cond_0
    iget-object v0, p0, Lqch;->b:Ljava/lang/Object;

    .line 29
    .line 30
    iget-object p0, p0, Lqch;->a:Ljava/util/Locale;

    .line 31
    .line 32
    check-cast v0, Lqcj;

    .line 33
    .line 34
    invoke-virtual {v0, p0}, Lqcj;->b(Ljava/util/Locale;)Ljava/lang/String;

    .line 35
    .line 36
    .line 37
    move-result-object p0

    .line 38
    sget-object v0, Ljeg;->a:Lxhg;

    .line 39
    .line 40
    :try_start_0
    new-instance v1, Landroid/util/JsonReader;

    .line 41
    .line 42
    new-instance v0, Ljava/io/InputStreamReader;

    .line 43
    .line 44
    new-instance v2, Ljava/io/FileInputStream;

    .line 45
    .line 46
    invoke-direct {v2, p1}, Ljava/io/FileInputStream;-><init>(Ljava/io/File;)V

    .line 47
    .line 48
    .line 49
    invoke-direct {v0, v2}, Ljava/io/InputStreamReader;-><init>(Ljava/io/InputStream;)V

    .line 50
    .line 51
    .line 52
    invoke-direct {v1, v0}, Landroid/util/JsonReader;-><init>(Ljava/io/Reader;)V
    :try_end_0
    .catch Ljava/io/IOException; {:try_start_0 .. :try_end_0} :catch_1
    .catch Ljava/lang/NumberFormatException; {:try_start_0 .. :try_end_0} :catch_0

    .line 53
    .line 54
    .line 55
    :try_start_1
    sget-object p1, Ltwu;->a:Ltwu;

    .line 56
    .line 57
    invoke-virtual {p1}, Laaxe;->n()Laawz;

    .line 58
    .line 59
    .line 60
    move-result-object p1

    .line 61
    sget-object v0, Ltwt;->a:Ltwt;

    .line 62
    .line 63
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 64
    .line 65
    .line 66
    move-result-object v0

    .line 67
    check-cast v0, Laaxb;

    .line 68
    .line 69
    invoke-virtual {p1}, Laawz;->O()V

    .line 70
    .line 71
    .line 72
    iget-object v2, p1, Laawz;->b:Laaxe;

    .line 73
    .line 74
    check-cast v2, Ltwu;

    .line 75
    .line 76
    invoke-static {p0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 77
    .line 78
    .line 79
    iget v3, v2, Ltwu;->b:I

    .line 80
    .line 81
    or-int/lit8 v3, v3, 0x1

    .line 82
    .line 83
    iput v3, v2, Ltwu;->b:I

    .line 84
    .line 85
    iput-object p0, v2, Ltwu;->c:Ljava/lang/String;

    .line 86
    .line 87
    invoke-virtual {v1}, Landroid/util/JsonReader;->beginObject()V

    .line 88
    .line 89
    .line 90
    :goto_0
    invoke-virtual {v1}, Landroid/util/JsonReader;->hasNext()Z

    .line 91
    .line 92
    .line 93
    move-result v2

    .line 94
    if-eqz v2, :cond_2

    .line 95
    .line 96
    invoke-virtual {v1}, Landroid/util/JsonReader;->nextName()Ljava/lang/String;

    .line 97
    .line 98
    .line 99
    move-result-object v2

    .line 100
    invoke-virtual {v2}, Ljava/lang/String;->hashCode()I

    .line 101
    .line 102
    .line 103
    move-result v3
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 104
    sparse-switch v3, :sswitch_data_0

    .line 105
    .line 106
    .line 107
    goto/16 :goto_1

    .line 108
    .line 109
    :sswitch_0
    const-string v3, "version"

    .line 110
    .line 111
    invoke-virtual {v2, v3}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 112
    .line 113
    .line 114
    move-result v2

    .line 115
    if-eqz v2, :cond_1

    .line 116
    .line 117
    :try_start_2
    invoke-virtual {v1}, Landroid/util/JsonReader;->nextString()Ljava/lang/String;

    .line 118
    .line 119
    .line 120
    move-result-object v2

    .line 121
    invoke-static {v2}, Ljava/lang/Integer;->parseInt(Ljava/lang/String;)I

    .line 122
    .line 123
    .line 124
    move-result v2

    .line 125
    invoke-virtual {p1}, Laawz;->O()V

    .line 126
    .line 127
    .line 128
    iget-object v3, p1, Laawz;->b:Laaxe;

    .line 129
    .line 130
    check-cast v3, Ltwu;

    .line 131
    .line 132
    iget v4, v3, Ltwu;->b:I

    .line 133
    .line 134
    or-int/lit8 v4, v4, 0x4

    .line 135
    .line 136
    iput v4, v3, Ltwu;->b:I

    .line 137
    .line 138
    iput v2, v3, Ltwu;->e:I
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 139
    .line 140
    goto :goto_2

    .line 141
    :sswitch_1
    const-string v3, "size"

    .line 142
    .line 143
    invoke-virtual {v2, v3}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 144
    .line 145
    .line 146
    move-result v2

    .line 147
    if-eqz v2, :cond_1

    .line 148
    .line 149
    :try_start_3
    invoke-virtual {v1}, Landroid/util/JsonReader;->nextInt()I

    .line 150
    .line 151
    .line 152
    move-result v2

    .line 153
    int-to-long v2, v2

    .line 154
    invoke-virtual {v0}, Laawz;->O()V

    .line 155
    .line 156
    .line 157
    iget-object v4, v0, Laaxb;->b:Laaxe;

    .line 158
    .line 159
    check-cast v4, Ltwt;

    .line 160
    .line 161
    iget v5, v4, Ltwt;->b:I

    .line 162
    .line 163
    or-int/lit8 v5, v5, 0x4

    .line 164
    .line 165
    iput v5, v4, Ltwt;->b:I

    .line 166
    .line 167
    iput-wide v2, v4, Ltwt;->e:J
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_0

    .line 168
    .line 169
    goto :goto_2

    .line 170
    :sswitch_2
    const-string v3, "sha1"

    .line 171
    .line 172
    invoke-virtual {v2, v3}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 173
    .line 174
    .line 175
    move-result v2

    .line 176
    if-eqz v2, :cond_1

    .line 177
    .line 178
    :try_start_4
    invoke-virtual {v1}, Landroid/util/JsonReader;->nextString()Ljava/lang/String;

    .line 179
    .line 180
    .line 181
    move-result-object v2

    .line 182
    invoke-virtual {v0}, Laawz;->O()V

    .line 183
    .line 184
    .line 185
    iget-object v3, v0, Laaxb;->b:Laaxe;

    .line 186
    .line 187
    check-cast v3, Ltwt;

    .line 188
    .line 189
    invoke-static {v2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 190
    .line 191
    .line 192
    iget v4, v3, Ltwt;->b:I

    .line 193
    .line 194
    or-int/lit8 v4, v4, 0x10

    .line 195
    .line 196
    iput v4, v3, Ltwt;->b:I

    .line 197
    .line 198
    iput-object v2, v3, Ltwt;->g:Ljava/lang/String;
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_0

    .line 199
    .line 200
    goto :goto_2

    .line 201
    :sswitch_3
    const-string v3, "url"

    .line 202
    .line 203
    invoke-virtual {v2, v3}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 204
    .line 205
    .line 206
    move-result v2

    .line 207
    if-eqz v2, :cond_1

    .line 208
    .line 209
    :try_start_5
    invoke-virtual {v1}, Landroid/util/JsonReader;->nextString()Ljava/lang/String;

    .line 210
    .line 211
    .line 212
    move-result-object v2

    .line 213
    invoke-virtual {v0}, Laawz;->O()V

    .line 214
    .line 215
    .line 216
    iget-object v3, v0, Laaxb;->b:Laaxe;

    .line 217
    .line 218
    check-cast v3, Ltwt;

    .line 219
    .line 220
    invoke-static {v2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 221
    .line 222
    .line 223
    iget v4, v3, Ltwt;->b:I

    .line 224
    .line 225
    or-int/lit8 v4, v4, 0x2

    .line 226
    .line 227
    iput v4, v3, Ltwt;->b:I

    .line 228
    .line 229
    iput-object v2, v3, Ltwt;->d:Ljava/lang/String;

    .line 230
    .line 231
    goto :goto_2

    .line 232
    :cond_1
    :goto_1
    invoke-virtual {v1}, Landroid/util/JsonReader;->skipValue()V

    .line 233
    .line 234
    .line 235
    :goto_2
    goto/16 :goto_0

    .line 236
    .line 237
    :cond_2
    invoke-virtual {v1}, Landroid/util/JsonReader;->endObject()V

    .line 238
    .line 239
    .line 240
    iget-object v2, p1, Laawz;->b:Laaxe;

    .line 241
    .line 242
    check-cast v2, Ltwu;

    .line 243
    .line 244
    iget v2, v2, Ltwu;->e:I

    .line 245
    .line 246
    new-instance v3, Ljava/lang/StringBuilder;

    .line 247
    .line 248
    invoke-direct {v3}, Ljava/lang/StringBuilder;-><init>()V

    .line 249
    .line 250
    .line 251
    invoke-virtual {v3, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 252
    .line 253
    .line 254
    const/16 p0, 0x5f

    .line 255
    .line 256
    invoke-virtual {v3, p0}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 257
    .line 258
    .line 259
    invoke-virtual {v3, v2}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 260
    .line 261
    .line 262
    invoke-virtual {v3}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 263
    .line 264
    .line 265
    move-result-object p0

    .line 266
    invoke-virtual {v0}, Laawz;->O()V

    .line 267
    .line 268
    .line 269
    iget-object v2, v0, Laaxb;->b:Laaxe;

    .line 270
    .line 271
    check-cast v2, Ltwt;

    .line 272
    .line 273
    invoke-static {p0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 274
    .line 275
    .line 276
    iget v3, v2, Ltwt;->b:I

    .line 277
    .line 278
    or-int/lit8 v3, v3, 0x1

    .line 279
    .line 280
    iput v3, v2, Ltwt;->b:I

    .line 281
    .line 282
    iput-object p0, v2, Ltwt;->c:Ljava/lang/String;

    .line 283
    .line 284
    invoke-virtual {p1, v0}, Laawz;->bX(Laaxb;)V

    .line 285
    .line 286
    .line 287
    invoke-virtual {p1}, Laawz;->O()V

    .line 288
    .line 289
    .line 290
    iget-object p0, p1, Laawz;->b:Laaxe;

    .line 291
    .line 292
    check-cast p0, Ltwu;

    .line 293
    .line 294
    iget v0, p0, Ltwu;->b:I

    .line 295
    .line 296
    or-int/lit16 v0, v0, 0x1000

    .line 297
    .line 298
    iput v0, p0, Ltwu;->b:I

    .line 299
    .line 300
    const/4 v0, 0x0

    .line 301
    iput-boolean v0, p0, Ltwu;->i:Z

    .line 302
    .line 303
    invoke-virtual {p1}, Laawz;->J()Laaxe;

    .line 304
    .line 305
    .line 306
    move-result-object p0

    .line 307
    move-object p1, p0

    .line 308
    check-cast p1, Ltwu;
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_0

    .line 309
    .line 310
    :try_start_6
    invoke-virtual {v1}, Landroid/util/JsonReader;->close()V
    :try_end_6
    .catch Ljava/io/IOException; {:try_start_6 .. :try_end_6} :catch_1
    .catch Ljava/lang/NumberFormatException; {:try_start_6 .. :try_end_6} :catch_0

    .line 311
    .line 312
    .line 313
    goto :goto_5

    .line 314
    :catchall_0
    move-exception v0

    .line 315
    move-object p0, v0

    .line 316
    :try_start_7
    invoke-virtual {v1}, Landroid/util/JsonReader;->close()V
    :try_end_7
    .catchall {:try_start_7 .. :try_end_7} :catchall_1

    .line 317
    .line 318
    .line 319
    goto :goto_3

    .line 320
    :catchall_1
    move-exception v0

    .line 321
    move-object p1, v0

    .line 322
    :try_start_8
    invoke-virtual {p0, p1}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 323
    .line 324
    .line 325
    :goto_3
    throw p0
    :try_end_8
    .catch Ljava/io/IOException; {:try_start_8 .. :try_end_8} :catch_1
    .catch Ljava/lang/NumberFormatException; {:try_start_8 .. :try_end_8} :catch_0

    .line 326
    :catch_0
    move-exception v0

    .line 327
    goto :goto_4

    .line 328
    :catch_1
    move-exception v0

    .line 329
    :goto_4
    move-object p0, v0

    .line 330
    move-object v6, p0

    .line 331
    sget-object p0, Ljeg;->a:Lxhg;

    .line 332
    .line 333
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 334
    .line 335
    .line 336
    move-result-object v0

    .line 337
    const/16 v4, 0x7e

    .line 338
    .line 339
    const-string v5, "BlocklistDownloader.java"

    .line 340
    .line 341
    const-string v1, "Failed to parse manifest file to get DataFileGroup"

    .line 342
    .line 343
    const-string v2, "com/google/android/apps/inputmethod/libs/search/emoji/blocklist/BlocklistDownloader"

    .line 344
    .line 345
    const-string v3, "parseManifest"

    .line 346
    .line 347
    invoke-static/range {v0 .. v6}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 348
    .line 349
    .line 350
    sget-object p1, Ltwu;->a:Ltwu;

    .line 351
    .line 352
    :cond_3
    :goto_5
    return-object p1

    .line 353
    :sswitch_data_0
    .sparse-switch
        0x1c56f -> :sswitch_3
        0x35d905 -> :sswitch_2
        0x35e001 -> :sswitch_1
        0x14f51cd8 -> :sswitch_0
    .end sparse-switch
.end method
