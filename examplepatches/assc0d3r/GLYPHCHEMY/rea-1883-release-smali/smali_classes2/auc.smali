.class public final Lauc;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field static final a:Ljava/util/List;

.field private static final d:Ljava/util/regex/Pattern;

.field private static final e:Ljava/util/regex/Pattern;

.field private static final f:Ljava/util/regex/Pattern;


# instance fields
.field final b:Ljava/util/List;

.field public final c:Ljava/nio/ByteOrder;


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    const-string v0, "^(\\d{2}):(\\d{2}):(\\d{2})$"

    .line 2
    .line 3
    invoke-static {v0}, Ljava/util/regex/Pattern;->compile(Ljava/lang/String;)Ljava/util/regex/Pattern;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lauc;->d:Ljava/util/regex/Pattern;

    .line 8
    .line 9
    const-string v0, "^(\\d{4}):(\\d{2}):(\\d{2})\\s(\\d{2}):(\\d{2}):(\\d{2})$"

    .line 10
    .line 11
    invoke-static {v0}, Ljava/util/regex/Pattern;->compile(Ljava/lang/String;)Ljava/util/regex/Pattern;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    sput-object v0, Lauc;->e:Ljava/util/regex/Pattern;

    .line 16
    .line 17
    const-string v0, "^(\\d{4})-(\\d{2})-(\\d{2})\\s(\\d{2}):(\\d{2}):(\\d{2})$"

    .line 18
    .line 19
    invoke-static {v0}, Ljava/util/regex/Pattern;->compile(Ljava/lang/String;)Ljava/util/regex/Pattern;

    .line 20
    .line 21
    .line 22
    move-result-object v0

    .line 23
    sput-object v0, Lauc;->f:Ljava/util/regex/Pattern;

    .line 24
    .line 25
    new-instance v0, Laua;

    .line 26
    .line 27
    const/4 v1, 0x1

    .line 28
    invoke-direct {v0, v1}, Laua;-><init>(I)V

    .line 29
    .line 30
    .line 31
    invoke-static {v0}, Ljava/util/Collections;->list(Ljava/util/Enumeration;)Ljava/util/ArrayList;

    .line 32
    .line 33
    .line 34
    move-result-object v0

    .line 35
    sput-object v0, Lauc;->a:Ljava/util/List;

    .line 36
    .line 37
    return-void
.end method

.method public constructor <init>(Ljava/nio/ByteOrder;)V
    .locals 2

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Laua;

    .line 5
    .line 6
    const/4 v1, 0x0

    .line 7
    invoke-direct {v0, v1}, Laua;-><init>(I)V

    .line 8
    .line 9
    .line 10
    invoke-static {v0}, Ljava/util/Collections;->list(Ljava/util/Enumeration;)Ljava/util/ArrayList;

    .line 11
    .line 12
    .line 13
    move-result-object v0

    .line 14
    iput-object v0, p0, Lauc;->b:Ljava/util/List;

    .line 15
    .line 16
    iput-object p1, p0, Lauc;->c:Ljava/nio/ByteOrder;

    .line 17
    .line 18
    return-void
.end method

.method private static e(Ljava/lang/String;)Landroid/util/Pair;
    .locals 10

    .line 1
    const-string v0, ","

    .line 2
    .line 3
    invoke-virtual {p0, v0}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z

    .line 4
    .line 5
    .line 6
    move-result v1

    .line 7
    const/4 v2, 0x0

    .line 8
    const/4 v3, 0x1

    .line 9
    const/4 v4, 0x2

    .line 10
    invoke-static {v4}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 11
    .line 12
    .line 13
    move-result-object v5

    .line 14
    const/4 v6, -0x1

    .line 15
    invoke-static {v6}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 16
    .line 17
    .line 18
    move-result-object v7

    .line 19
    if-eqz v1, :cond_7

    .line 20
    .line 21
    invoke-virtual {p0, v0, v6}, Ljava/lang/String;->split(Ljava/lang/String;I)[Ljava/lang/String;

    .line 22
    .line 23
    .line 24
    move-result-object p0

    .line 25
    aget-object v0, p0, v2

    .line 26
    .line 27
    invoke-static {v0}, Lauc;->e(Ljava/lang/String;)Landroid/util/Pair;

    .line 28
    .line 29
    .line 30
    move-result-object v0

    .line 31
    iget-object v1, v0, Landroid/util/Pair;->first:Ljava/lang/Object;

    .line 32
    .line 33
    check-cast v1, Ljava/lang/Integer;

    .line 34
    .line 35
    invoke-virtual {v1}, Ljava/lang/Integer;->intValue()I

    .line 36
    .line 37
    .line 38
    move-result v1

    .line 39
    if-eq v1, v4, :cond_e

    .line 40
    .line 41
    :goto_0
    array-length v1, p0

    .line 42
    if-ge v3, v1, :cond_e

    .line 43
    .line 44
    aget-object v1, p0, v3

    .line 45
    .line 46
    invoke-static {v1}, Lauc;->e(Ljava/lang/String;)Landroid/util/Pair;

    .line 47
    .line 48
    .line 49
    move-result-object v1

    .line 50
    iget-object v2, v1, Landroid/util/Pair;->first:Ljava/lang/Object;

    .line 51
    .line 52
    check-cast v2, Ljava/lang/Integer;

    .line 53
    .line 54
    iget-object v4, v0, Landroid/util/Pair;->first:Ljava/lang/Object;

    .line 55
    .line 56
    invoke-virtual {v2, v4}, Ljava/lang/Integer;->equals(Ljava/lang/Object;)Z

    .line 57
    .line 58
    .line 59
    move-result v2

    .line 60
    if-nez v2, :cond_0

    .line 61
    .line 62
    iget-object v2, v1, Landroid/util/Pair;->second:Ljava/lang/Object;

    .line 63
    .line 64
    check-cast v2, Ljava/lang/Integer;

    .line 65
    .line 66
    iget-object v4, v0, Landroid/util/Pair;->first:Ljava/lang/Object;

    .line 67
    .line 68
    invoke-virtual {v2, v4}, Ljava/lang/Integer;->equals(Ljava/lang/Object;)Z

    .line 69
    .line 70
    .line 71
    move-result v2

    .line 72
    if-nez v2, :cond_0

    .line 73
    .line 74
    move v2, v6

    .line 75
    goto :goto_1

    .line 76
    :cond_0
    iget-object v2, v0, Landroid/util/Pair;->first:Ljava/lang/Object;

    .line 77
    .line 78
    check-cast v2, Ljava/lang/Integer;

    .line 79
    .line 80
    invoke-virtual {v2}, Ljava/lang/Integer;->intValue()I

    .line 81
    .line 82
    .line 83
    move-result v2

    .line 84
    :goto_1
    iget-object v4, v0, Landroid/util/Pair;->second:Ljava/lang/Object;

    .line 85
    .line 86
    check-cast v4, Ljava/lang/Integer;

    .line 87
    .line 88
    invoke-virtual {v4}, Ljava/lang/Integer;->intValue()I

    .line 89
    .line 90
    .line 91
    move-result v4

    .line 92
    if-eq v4, v6, :cond_2

    .line 93
    .line 94
    iget-object v4, v1, Landroid/util/Pair;->first:Ljava/lang/Object;

    .line 95
    .line 96
    check-cast v4, Ljava/lang/Integer;

    .line 97
    .line 98
    iget-object v8, v0, Landroid/util/Pair;->second:Ljava/lang/Object;

    .line 99
    .line 100
    invoke-virtual {v4, v8}, Ljava/lang/Integer;->equals(Ljava/lang/Object;)Z

    .line 101
    .line 102
    .line 103
    move-result v4

    .line 104
    if-nez v4, :cond_1

    .line 105
    .line 106
    iget-object v1, v1, Landroid/util/Pair;->second:Ljava/lang/Object;

    .line 107
    .line 108
    check-cast v1, Ljava/lang/Integer;

    .line 109
    .line 110
    iget-object v4, v0, Landroid/util/Pair;->second:Ljava/lang/Object;

    .line 111
    .line 112
    invoke-virtual {v1, v4}, Ljava/lang/Integer;->equals(Ljava/lang/Object;)Z

    .line 113
    .line 114
    .line 115
    move-result v1

    .line 116
    if-eqz v1, :cond_2

    .line 117
    .line 118
    :cond_1
    iget-object v1, v0, Landroid/util/Pair;->second:Ljava/lang/Object;

    .line 119
    .line 120
    check-cast v1, Ljava/lang/Integer;

    .line 121
    .line 122
    invoke-virtual {v1}, Ljava/lang/Integer;->intValue()I

    .line 123
    .line 124
    .line 125
    move-result v1

    .line 126
    goto :goto_2

    .line 127
    :cond_2
    move v1, v6

    .line 128
    :goto_2
    if-ne v2, v6, :cond_4

    .line 129
    .line 130
    if-eq v1, v6, :cond_3

    .line 131
    .line 132
    move v2, v6

    .line 133
    goto :goto_3

    .line 134
    :cond_3
    new-instance v0, Landroid/util/Pair;

    .line 135
    .line 136
    invoke-direct {v0, v5, v7}, Landroid/util/Pair;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 137
    .line 138
    .line 139
    return-object v0

    .line 140
    :cond_4
    :goto_3
    if-ne v2, v6, :cond_5

    .line 141
    .line 142
    new-instance v0, Landroid/util/Pair;

    .line 143
    .line 144
    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 145
    .line 146
    .line 147
    move-result-object v1

    .line 148
    invoke-direct {v0, v1, v7}, Landroid/util/Pair;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 149
    .line 150
    .line 151
    goto :goto_4

    .line 152
    :cond_5
    if-ne v1, v6, :cond_6

    .line 153
    .line 154
    new-instance v0, Landroid/util/Pair;

    .line 155
    .line 156
    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 157
    .line 158
    .line 159
    move-result-object v1

    .line 160
    invoke-direct {v0, v1, v7}, Landroid/util/Pair;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 161
    .line 162
    .line 163
    :cond_6
    :goto_4
    add-int/lit8 v3, v3, 0x1

    .line 164
    .line 165
    goto :goto_0

    .line 166
    :cond_7
    const-string v0, "/"

    .line 167
    .line 168
    invoke-virtual {p0, v0}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z

    .line 169
    .line 170
    .line 171
    move-result v1

    .line 172
    const-wide/16 v8, 0x0

    .line 173
    .line 174
    if-eqz v1, :cond_b

    .line 175
    .line 176
    invoke-virtual {p0, v0, v6}, Ljava/lang/String;->split(Ljava/lang/String;I)[Ljava/lang/String;

    .line 177
    .line 178
    .line 179
    move-result-object p0

    .line 180
    array-length v0, p0

    .line 181
    if-ne v0, v4, :cond_a

    .line 182
    .line 183
    :try_start_0
    aget-object v0, p0, v2

    .line 184
    .line 185
    invoke-static {v0}, Ljava/lang/Double;->parseDouble(Ljava/lang/String;)D

    .line 186
    .line 187
    .line 188
    move-result-wide v0

    .line 189
    double-to-long v0, v0

    .line 190
    aget-object p0, p0, v3

    .line 191
    .line 192
    invoke-static {p0}, Ljava/lang/Double;->parseDouble(Ljava/lang/String;)D

    .line 193
    .line 194
    .line 195
    move-result-wide v2

    .line 196
    double-to-long v2, v2

    .line 197
    cmp-long p0, v0, v8

    .line 198
    .line 199
    const/16 v4, 0xa

    .line 200
    .line 201
    if-ltz p0, :cond_9

    .line 202
    .line 203
    cmp-long p0, v2, v8

    .line 204
    .line 205
    if-ltz p0, :cond_9

    .line 206
    .line 207
    const-wide/32 v8, 0x7fffffff

    .line 208
    .line 209
    .line 210
    cmp-long p0, v0, v8

    .line 211
    .line 212
    const/4 v0, 0x5

    .line 213
    if-gtz p0, :cond_8

    .line 214
    .line 215
    cmp-long p0, v2, v8

    .line 216
    .line 217
    if-gtz p0, :cond_8

    .line 218
    .line 219
    new-instance p0, Landroid/util/Pair;

    .line 220
    .line 221
    invoke-static {v4}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 222
    .line 223
    .line 224
    move-result-object v1

    .line 225
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 226
    .line 227
    .line 228
    move-result-object v0

    .line 229
    invoke-direct {p0, v1, v0}, Landroid/util/Pair;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 230
    .line 231
    .line 232
    goto :goto_5

    .line 233
    :cond_8
    new-instance p0, Landroid/util/Pair;

    .line 234
    .line 235
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 236
    .line 237
    .line 238
    move-result-object v0

    .line 239
    invoke-direct {p0, v0, v7}, Landroid/util/Pair;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 240
    .line 241
    .line 242
    :goto_5
    move-object v0, p0

    .line 243
    goto :goto_6

    .line 244
    :cond_9
    new-instance v0, Landroid/util/Pair;

    .line 245
    .line 246
    invoke-static {v4}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 247
    .line 248
    .line 249
    move-result-object p0

    .line 250
    invoke-direct {v0, p0, v7}, Landroid/util/Pair;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V
    :try_end_0
    .catch Ljava/lang/NumberFormatException; {:try_start_0 .. :try_end_0} :catch_0

    .line 251
    .line 252
    .line 253
    goto :goto_6

    .line 254
    :catch_0
    :cond_a
    new-instance v0, Landroid/util/Pair;

    .line 255
    .line 256
    invoke-direct {v0, v5, v7}, Landroid/util/Pair;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 257
    .line 258
    .line 259
    goto :goto_6

    .line 260
    :cond_b
    :try_start_1
    invoke-static {p0}, Ljava/lang/Long;->parseLong(Ljava/lang/String;)J

    .line 261
    .line 262
    .line 263
    move-result-wide v0

    .line 264
    cmp-long v2, v0, v8

    .line 265
    .line 266
    const/4 v3, 0x4

    .line 267
    if-ltz v2, :cond_c

    .line 268
    .line 269
    const-wide/32 v8, 0xffff

    .line 270
    .line 271
    .line 272
    cmp-long v0, v0, v8

    .line 273
    .line 274
    if-gtz v0, :cond_c

    .line 275
    .line 276
    new-instance v0, Landroid/util/Pair;

    .line 277
    .line 278
    const/4 v1, 0x3

    .line 279
    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 280
    .line 281
    .line 282
    move-result-object v1

    .line 283
    invoke-static {v3}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 284
    .line 285
    .line 286
    move-result-object v2

    .line 287
    invoke-direct {v0, v1, v2}, Landroid/util/Pair;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 288
    .line 289
    .line 290
    goto :goto_6

    .line 291
    :cond_c
    if-gez v2, :cond_d

    .line 292
    .line 293
    new-instance v0, Landroid/util/Pair;

    .line 294
    .line 295
    const/16 v1, 0x9

    .line 296
    .line 297
    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 298
    .line 299
    .line 300
    move-result-object v1

    .line 301
    invoke-direct {v0, v1, v7}, Landroid/util/Pair;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 302
    .line 303
    .line 304
    goto :goto_6

    .line 305
    :cond_d
    new-instance v0, Landroid/util/Pair;

    .line 306
    .line 307
    invoke-static {v3}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 308
    .line 309
    .line 310
    move-result-object v1

    .line 311
    invoke-direct {v0, v1, v7}, Landroid/util/Pair;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V
    :try_end_1
    .catch Ljava/lang/NumberFormatException; {:try_start_1 .. :try_end_1} :catch_1

    .line 312
    .line 313
    .line 314
    goto :goto_6

    .line 315
    :catch_1
    :try_start_2
    invoke-static {p0}, Ljava/lang/Double;->parseDouble(Ljava/lang/String;)D

    .line 316
    .line 317
    .line 318
    new-instance v0, Landroid/util/Pair;

    .line 319
    .line 320
    const/16 p0, 0xc

    .line 321
    .line 322
    invoke-static {p0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 323
    .line 324
    .line 325
    move-result-object p0

    .line 326
    invoke-direct {v0, p0, v7}, Landroid/util/Pair;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V
    :try_end_2
    .catch Ljava/lang/NumberFormatException; {:try_start_2 .. :try_end_2} :catch_2

    .line 327
    .line 328
    .line 329
    goto :goto_6

    .line 330
    :catch_2
    new-instance v0, Landroid/util/Pair;

    .line 331
    .line 332
    invoke-direct {v0, v5, v7}, Landroid/util/Pair;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 333
    .line 334
    .line 335
    :cond_e
    :goto_6
    return-object v0
.end method

.method private final f(Ljava/lang/String;Ljava/lang/String;Ljava/util/List;)V
    .locals 19

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v1, p1

    .line 4
    .line 5
    move-object/from16 v2, p2

    .line 6
    .line 7
    move-object/from16 v3, p3

    .line 8
    .line 9
    const-string v4, "DateTime"

    .line 10
    .line 11
    invoke-virtual {v4, v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 12
    .line 13
    .line 14
    move-result v4

    .line 15
    const-string v5, "ExifData"

    .line 16
    .line 17
    const-string v6, " : "

    .line 18
    .line 19
    const-string v7, "Invalid value for "

    .line 20
    .line 21
    if-nez v4, :cond_0

    .line 22
    .line 23
    const-string v4, "DateTimeOriginal"

    .line 24
    .line 25
    invoke-virtual {v4, v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 26
    .line 27
    .line 28
    move-result v4

    .line 29
    if-nez v4, :cond_0

    .line 30
    .line 31
    const-string v4, "DateTimeDigitized"

    .line 32
    .line 33
    invoke-virtual {v4, v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 34
    .line 35
    .line 36
    move-result v4

    .line 37
    if-eqz v4, :cond_3

    .line 38
    .line 39
    :cond_0
    if-eqz v2, :cond_3

    .line 40
    .line 41
    sget-object v4, Lauc;->e:Ljava/util/regex/Pattern;

    .line 42
    .line 43
    invoke-virtual {v4, v2}, Ljava/util/regex/Pattern;->matcher(Ljava/lang/CharSequence;)Ljava/util/regex/Matcher;

    .line 44
    .line 45
    .line 46
    move-result-object v4

    .line 47
    invoke-virtual {v4}, Ljava/util/regex/Matcher;->find()Z

    .line 48
    .line 49
    .line 50
    move-result v4

    .line 51
    sget-object v8, Lauc;->f:Ljava/util/regex/Pattern;

    .line 52
    .line 53
    invoke-virtual {v8, v2}, Ljava/util/regex/Pattern;->matcher(Ljava/lang/CharSequence;)Ljava/util/regex/Matcher;

    .line 54
    .line 55
    .line 56
    move-result-object v8

    .line 57
    invoke-virtual {v8}, Ljava/util/regex/Matcher;->find()Z

    .line 58
    .line 59
    .line 60
    move-result v8

    .line 61
    invoke-virtual {v2}, Ljava/lang/String;->length()I

    .line 62
    .line 63
    .line 64
    move-result v9

    .line 65
    const/16 v10, 0x13

    .line 66
    .line 67
    if-ne v9, v10, :cond_2

    .line 68
    .line 69
    if-nez v4, :cond_1

    .line 70
    .line 71
    if-eqz v8, :cond_2

    .line 72
    .line 73
    goto :goto_0

    .line 74
    :cond_1
    if-eqz v8, :cond_3

    .line 75
    .line 76
    :goto_0
    const-string v4, "-"

    .line 77
    .line 78
    const-string v8, ":"

    .line 79
    .line 80
    invoke-virtual {v2, v4, v8}, Ljava/lang/String;->replaceAll(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 81
    .line 82
    .line 83
    move-result-object v2

    .line 84
    goto :goto_1

    .line 85
    :cond_2
    invoke-static {v2, v1, v7, v6}, La;->cu(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 86
    .line 87
    .line 88
    move-result-object v0

    .line 89
    invoke-static {v5, v0}, Lamq;->d(Ljava/lang/String;Ljava/lang/String;)V

    .line 90
    .line 91
    .line 92
    return-void

    .line 93
    :cond_3
    :goto_1
    const-string v4, "ISOSpeedRatings"

    .line 94
    .line 95
    invoke-virtual {v4, v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 96
    .line 97
    .line 98
    move-result v4

    .line 99
    const/4 v8, 0x1

    .line 100
    if-ne v8, v4, :cond_4

    .line 101
    .line 102
    const-string v1, "PhotographicSensitivity"

    .line 103
    .line 104
    :cond_4
    const/4 v4, 0x3

    .line 105
    const/4 v9, 0x2

    .line 106
    if-eqz v2, :cond_7

    .line 107
    .line 108
    sget-object v10, Laud;->a:Ljava/util/HashSet;

    .line 109
    .line 110
    invoke-virtual {v10, v1}, Ljava/util/HashSet;->contains(Ljava/lang/Object;)Z

    .line 111
    .line 112
    .line 113
    move-result v10

    .line 114
    if-eqz v10, :cond_7

    .line 115
    .line 116
    const-string v10, "GPSTimeStamp"

    .line 117
    .line 118
    invoke-virtual {v1, v10}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 119
    .line 120
    .line 121
    move-result v10

    .line 122
    if-eqz v10, :cond_6

    .line 123
    .line 124
    sget-object v10, Lauc;->d:Ljava/util/regex/Pattern;

    .line 125
    .line 126
    invoke-virtual {v10, v2}, Ljava/util/regex/Pattern;->matcher(Ljava/lang/CharSequence;)Ljava/util/regex/Matcher;

    .line 127
    .line 128
    .line 129
    move-result-object v10

    .line 130
    invoke-virtual {v10}, Ljava/util/regex/Matcher;->find()Z

    .line 131
    .line 132
    .line 133
    move-result v11

    .line 134
    if-nez v11, :cond_5

    .line 135
    .line 136
    invoke-static {v2, v1, v7, v6}, La;->cu(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 137
    .line 138
    .line 139
    move-result-object v0

    .line 140
    invoke-static {v5, v0}, Lamq;->d(Ljava/lang/String;Ljava/lang/String;)V

    .line 141
    .line 142
    .line 143
    return-void

    .line 144
    :cond_5
    new-instance v2, Ljava/lang/StringBuilder;

    .line 145
    .line 146
    invoke-direct {v2}, Ljava/lang/StringBuilder;-><init>()V

    .line 147
    .line 148
    .line 149
    invoke-virtual {v10, v8}, Ljava/util/regex/Matcher;->group(I)Ljava/lang/String;

    .line 150
    .line 151
    .line 152
    move-result-object v5

    .line 153
    invoke-static {v5}, Lbou;->m(Ljava/lang/Object;)V

    .line 154
    .line 155
    .line 156
    invoke-static {v5}, Ljava/lang/Integer;->parseInt(Ljava/lang/String;)I

    .line 157
    .line 158
    .line 159
    move-result v5

    .line 160
    invoke-virtual {v2, v5}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 161
    .line 162
    .line 163
    const-string v5, "/1,"

    .line 164
    .line 165
    invoke-virtual {v2, v5}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 166
    .line 167
    .line 168
    invoke-virtual {v10, v9}, Ljava/util/regex/Matcher;->group(I)Ljava/lang/String;

    .line 169
    .line 170
    .line 171
    move-result-object v6

    .line 172
    invoke-static {v6}, Lbou;->m(Ljava/lang/Object;)V

    .line 173
    .line 174
    .line 175
    invoke-static {v6}, Ljava/lang/Integer;->parseInt(Ljava/lang/String;)I

    .line 176
    .line 177
    .line 178
    move-result v6

    .line 179
    invoke-virtual {v2, v6}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 180
    .line 181
    .line 182
    invoke-virtual {v2, v5}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 183
    .line 184
    .line 185
    invoke-virtual {v10, v4}, Ljava/util/regex/Matcher;->group(I)Ljava/lang/String;

    .line 186
    .line 187
    .line 188
    move-result-object v5

    .line 189
    invoke-static {v5}, Lbou;->m(Ljava/lang/Object;)V

    .line 190
    .line 191
    .line 192
    invoke-static {v5}, Ljava/lang/Integer;->parseInt(Ljava/lang/String;)I

    .line 193
    .line 194
    .line 195
    move-result v5

    .line 196
    invoke-virtual {v2, v5}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 197
    .line 198
    .line 199
    const-string v5, "/1"

    .line 200
    .line 201
    invoke-virtual {v2, v5}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 202
    .line 203
    .line 204
    invoke-virtual {v2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 205
    .line 206
    .line 207
    move-result-object v2

    .line 208
    goto :goto_2

    .line 209
    :cond_6
    :try_start_0
    invoke-static {v2}, Ljava/lang/Double;->parseDouble(Ljava/lang/String;)D

    .line 210
    .line 211
    .line 212
    move-result-wide v10

    .line 213
    new-instance v12, Laug;

    .line 214
    .line 215
    const-wide v13, 0x40c3880000000000L    # 10000.0

    .line 216
    .line 217
    .line 218
    .line 219
    .line 220
    mul-double/2addr v10, v13

    .line 221
    double-to-long v10, v10

    .line 222
    const-wide/16 v13, 0x2710

    .line 223
    .line 224
    invoke-direct {v12, v10, v11, v13, v14}, Laug;-><init>(JJ)V

    .line 225
    .line 226
    .line 227
    invoke-virtual {v12}, Laug;->toString()Ljava/lang/String;

    .line 228
    .line 229
    .line 230
    move-result-object v2
    :try_end_0
    .catch Ljava/lang/NumberFormatException; {:try_start_0 .. :try_end_0} :catch_0

    .line 231
    goto :goto_2

    .line 232
    :catch_0
    move-exception v0

    .line 233
    invoke-static {v2, v1, v7, v6}, La;->cu(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 234
    .line 235
    .line 236
    move-result-object v1

    .line 237
    invoke-static {v5, v1, v0}, Lamq;->e(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 238
    .line 239
    .line 240
    return-void

    .line 241
    :cond_7
    :goto_2
    const/4 v5, 0x0

    .line 242
    move v6, v5

    .line 243
    :goto_3
    sget-object v7, Laud;->b:Ljava/lang/String;

    .line 244
    .line 245
    const/4 v7, 0x4

    .line 246
    if-ge v6, v7, :cond_1a

    .line 247
    .line 248
    sget-object v7, Lauc;->a:Ljava/util/List;

    .line 249
    .line 250
    invoke-interface {v7, v6}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 251
    .line 252
    .line 253
    move-result-object v7

    .line 254
    check-cast v7, Ljava/util/HashMap;

    .line 255
    .line 256
    invoke-virtual {v7, v1}, Ljava/util/HashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 257
    .line 258
    .line 259
    move-result-object v7

    .line 260
    check-cast v7, Lwnk;

    .line 261
    .line 262
    if-eqz v7, :cond_19

    .line 263
    .line 264
    if-nez v2, :cond_8

    .line 265
    .line 266
    invoke-interface {v3, v6}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 267
    .line 268
    .line 269
    move-result-object v7

    .line 270
    check-cast v7, Ljava/util/Map;

    .line 271
    .line 272
    invoke-interface {v7, v1}, Ljava/util/Map;->remove(Ljava/lang/Object;)Ljava/lang/Object;

    .line 273
    .line 274
    .line 275
    goto/16 :goto_12

    .line 276
    .line 277
    :cond_8
    invoke-static {v2}, Lauc;->e(Ljava/lang/String;)Landroid/util/Pair;

    .line 278
    .line 279
    .line 280
    move-result-object v10

    .line 281
    iget-object v11, v10, Landroid/util/Pair;->first:Ljava/lang/Object;

    .line 282
    .line 283
    check-cast v11, Ljava/lang/Integer;

    .line 284
    .line 285
    invoke-virtual {v11}, Ljava/lang/Integer;->intValue()I

    .line 286
    .line 287
    .line 288
    move-result v11

    .line 289
    iget v12, v7, Lwnk;->c:I

    .line 290
    .line 291
    const/4 v13, -0x1

    .line 292
    if-eq v12, v11, :cond_b

    .line 293
    .line 294
    iget-object v11, v10, Landroid/util/Pair;->second:Ljava/lang/Object;

    .line 295
    .line 296
    check-cast v11, Ljava/lang/Integer;

    .line 297
    .line 298
    invoke-virtual {v11}, Ljava/lang/Integer;->intValue()I

    .line 299
    .line 300
    .line 301
    move-result v11

    .line 302
    if-eq v12, v11, :cond_b

    .line 303
    .line 304
    iget v7, v7, Lwnk;->a:I

    .line 305
    .line 306
    if-eq v7, v13, :cond_a

    .line 307
    .line 308
    iget-object v11, v10, Landroid/util/Pair;->first:Ljava/lang/Object;

    .line 309
    .line 310
    check-cast v11, Ljava/lang/Integer;

    .line 311
    .line 312
    invoke-virtual {v11}, Ljava/lang/Integer;->intValue()I

    .line 313
    .line 314
    .line 315
    move-result v11

    .line 316
    if-eq v7, v11, :cond_9

    .line 317
    .line 318
    iget-object v10, v10, Landroid/util/Pair;->second:Ljava/lang/Object;

    .line 319
    .line 320
    check-cast v10, Ljava/lang/Integer;

    .line 321
    .line 322
    invoke-virtual {v10}, Ljava/lang/Integer;->intValue()I

    .line 323
    .line 324
    .line 325
    move-result v10

    .line 326
    if-ne v7, v10, :cond_a

    .line 327
    .line 328
    :cond_9
    move v12, v7

    .line 329
    goto :goto_4

    .line 330
    :cond_a
    if-eq v12, v8, :cond_16

    .line 331
    .line 332
    const/4 v7, 0x7

    .line 333
    if-eq v12, v7, :cond_15

    .line 334
    .line 335
    if-ne v12, v9, :cond_19

    .line 336
    .line 337
    goto/16 :goto_10

    .line 338
    .line 339
    :cond_b
    :goto_4
    const-string v7, "/"

    .line 340
    .line 341
    const-string v10, ","

    .line 342
    .line 343
    packed-switch v12, :pswitch_data_0

    .line 344
    .line 345
    .line 346
    :pswitch_0
    goto/16 :goto_12

    .line 347
    .line 348
    :pswitch_1
    invoke-virtual {v2, v10, v13}, Ljava/lang/String;->split(Ljava/lang/String;I)[Ljava/lang/String;

    .line 349
    .line 350
    .line 351
    move-result-object v10

    .line 352
    array-length v11, v10

    .line 353
    new-array v12, v11, [Laug;

    .line 354
    .line 355
    move v14, v5

    .line 356
    :goto_5
    if-ge v14, v11, :cond_c

    .line 357
    .line 358
    aget-object v15, v10, v14

    .line 359
    .line 360
    invoke-virtual {v15, v7, v13}, Ljava/lang/String;->split(Ljava/lang/String;I)[Ljava/lang/String;

    .line 361
    .line 362
    .line 363
    move-result-object v15

    .line 364
    move/from16 p2, v8

    .line 365
    .line 366
    new-instance v8, Laug;

    .line 367
    .line 368
    aget-object v16, v15, v5

    .line 369
    .line 370
    move-object/from16 v17, v10

    .line 371
    .line 372
    invoke-static/range {v16 .. v16}, Ljava/lang/Double;->parseDouble(Ljava/lang/String;)D

    .line 373
    .line 374
    .line 375
    move-result-wide v9

    .line 376
    double-to-long v9, v9

    .line 377
    aget-object v15, v15, p2

    .line 378
    .line 379
    move/from16 v16, v4

    .line 380
    .line 381
    move/from16 v18, v5

    .line 382
    .line 383
    invoke-static {v15}, Ljava/lang/Double;->parseDouble(Ljava/lang/String;)D

    .line 384
    .line 385
    .line 386
    move-result-wide v4

    .line 387
    double-to-long v4, v4

    .line 388
    invoke-direct {v8, v9, v10, v4, v5}, Laug;-><init>(JJ)V

    .line 389
    .line 390
    .line 391
    aput-object v8, v12, v14

    .line 392
    .line 393
    add-int/lit8 v14, v14, 0x1

    .line 394
    .line 395
    move/from16 v8, p2

    .line 396
    .line 397
    move/from16 v4, v16

    .line 398
    .line 399
    move-object/from16 v10, v17

    .line 400
    .line 401
    move/from16 v5, v18

    .line 402
    .line 403
    goto :goto_5

    .line 404
    :cond_c
    move/from16 v16, v4

    .line 405
    .line 406
    move/from16 v18, v5

    .line 407
    .line 408
    move/from16 p2, v8

    .line 409
    .line 410
    invoke-interface {v3, v6}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 411
    .line 412
    .line 413
    move-result-object v4

    .line 414
    check-cast v4, Ljava/util/Map;

    .line 415
    .line 416
    iget-object v5, v0, Lauc;->c:Ljava/nio/ByteOrder;

    .line 417
    .line 418
    sget-object v7, Latz;->c:[I

    .line 419
    .line 420
    const/16 v8, 0xa

    .line 421
    .line 422
    aget v7, v7, v8

    .line 423
    .line 424
    mul-int/2addr v7, v11

    .line 425
    new-array v7, v7, [B

    .line 426
    .line 427
    invoke-static {v7}, Ljava/nio/ByteBuffer;->wrap([B)Ljava/nio/ByteBuffer;

    .line 428
    .line 429
    .line 430
    move-result-object v7

    .line 431
    invoke-virtual {v7, v5}, Ljava/nio/ByteBuffer;->order(Ljava/nio/ByteOrder;)Ljava/nio/ByteBuffer;

    .line 432
    .line 433
    .line 434
    move/from16 v5, v18

    .line 435
    .line 436
    :goto_6
    if-ge v5, v11, :cond_d

    .line 437
    .line 438
    aget-object v9, v12, v5

    .line 439
    .line 440
    iget-wide v13, v9, Laug;->a:J

    .line 441
    .line 442
    long-to-int v10, v13

    .line 443
    invoke-virtual {v7, v10}, Ljava/nio/ByteBuffer;->putInt(I)Ljava/nio/ByteBuffer;

    .line 444
    .line 445
    .line 446
    iget-wide v9, v9, Laug;->b:J

    .line 447
    .line 448
    long-to-int v9, v9

    .line 449
    invoke-virtual {v7, v9}, Ljava/nio/ByteBuffer;->putInt(I)Ljava/nio/ByteBuffer;

    .line 450
    .line 451
    .line 452
    add-int/lit8 v5, v5, 0x1

    .line 453
    .line 454
    goto :goto_6

    .line 455
    :cond_d
    new-instance v5, Latz;

    .line 456
    .line 457
    invoke-virtual {v7}, Ljava/nio/ByteBuffer;->array()[B

    .line 458
    .line 459
    .line 460
    move-result-object v7

    .line 461
    invoke-direct {v5, v8, v11, v7}, Latz;-><init>(II[B)V

    .line 462
    .line 463
    .line 464
    invoke-interface {v4, v1, v5}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 465
    .line 466
    .line 467
    goto/16 :goto_c

    .line 468
    .line 469
    :pswitch_2
    move/from16 v16, v4

    .line 470
    .line 471
    move/from16 v18, v5

    .line 472
    .line 473
    move/from16 p2, v8

    .line 474
    .line 475
    invoke-virtual {v2, v10, v13}, Ljava/lang/String;->split(Ljava/lang/String;I)[Ljava/lang/String;

    .line 476
    .line 477
    .line 478
    move-result-object v4

    .line 479
    array-length v5, v4

    .line 480
    new-array v7, v5, [I

    .line 481
    .line 482
    move/from16 v8, v18

    .line 483
    .line 484
    :goto_7
    if-ge v8, v5, :cond_e

    .line 485
    .line 486
    aget-object v9, v4, v8

    .line 487
    .line 488
    invoke-static {v9}, Ljava/lang/Integer;->parseInt(Ljava/lang/String;)I

    .line 489
    .line 490
    .line 491
    move-result v9

    .line 492
    aput v9, v7, v8

    .line 493
    .line 494
    add-int/lit8 v8, v8, 0x1

    .line 495
    .line 496
    goto :goto_7

    .line 497
    :cond_e
    invoke-interface {v3, v6}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 498
    .line 499
    .line 500
    move-result-object v4

    .line 501
    check-cast v4, Ljava/util/Map;

    .line 502
    .line 503
    iget-object v8, v0, Lauc;->c:Ljava/nio/ByteOrder;

    .line 504
    .line 505
    sget-object v9, Latz;->c:[I

    .line 506
    .line 507
    const/16 v10, 0x9

    .line 508
    .line 509
    aget v9, v9, v10

    .line 510
    .line 511
    mul-int/2addr v9, v5

    .line 512
    new-array v9, v9, [B

    .line 513
    .line 514
    invoke-static {v9}, Ljava/nio/ByteBuffer;->wrap([B)Ljava/nio/ByteBuffer;

    .line 515
    .line 516
    .line 517
    move-result-object v9

    .line 518
    invoke-virtual {v9, v8}, Ljava/nio/ByteBuffer;->order(Ljava/nio/ByteOrder;)Ljava/nio/ByteBuffer;

    .line 519
    .line 520
    .line 521
    move/from16 v8, v18

    .line 522
    .line 523
    :goto_8
    if-ge v8, v5, :cond_f

    .line 524
    .line 525
    aget v11, v7, v8

    .line 526
    .line 527
    invoke-virtual {v9, v11}, Ljava/nio/ByteBuffer;->putInt(I)Ljava/nio/ByteBuffer;

    .line 528
    .line 529
    .line 530
    add-int/lit8 v8, v8, 0x1

    .line 531
    .line 532
    goto :goto_8

    .line 533
    :cond_f
    new-instance v7, Latz;

    .line 534
    .line 535
    invoke-virtual {v9}, Ljava/nio/ByteBuffer;->array()[B

    .line 536
    .line 537
    .line 538
    move-result-object v8

    .line 539
    invoke-direct {v7, v10, v5, v8}, Latz;-><init>(II[B)V

    .line 540
    .line 541
    .line 542
    invoke-interface {v4, v1, v7}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 543
    .line 544
    .line 545
    goto/16 :goto_c

    .line 546
    .line 547
    :pswitch_3
    move/from16 v16, v4

    .line 548
    .line 549
    move/from16 v18, v5

    .line 550
    .line 551
    move/from16 p2, v8

    .line 552
    .line 553
    invoke-virtual {v2, v10, v13}, Ljava/lang/String;->split(Ljava/lang/String;I)[Ljava/lang/String;

    .line 554
    .line 555
    .line 556
    move-result-object v4

    .line 557
    array-length v5, v4

    .line 558
    new-array v8, v5, [Laug;

    .line 559
    .line 560
    move/from16 v9, v18

    .line 561
    .line 562
    :goto_9
    if-ge v9, v5, :cond_10

    .line 563
    .line 564
    aget-object v10, v4, v9

    .line 565
    .line 566
    invoke-virtual {v10, v7, v13}, Ljava/lang/String;->split(Ljava/lang/String;I)[Ljava/lang/String;

    .line 567
    .line 568
    .line 569
    move-result-object v10

    .line 570
    new-instance v11, Laug;

    .line 571
    .line 572
    aget-object v12, v10, v18

    .line 573
    .line 574
    invoke-static {v12}, Ljava/lang/Double;->parseDouble(Ljava/lang/String;)D

    .line 575
    .line 576
    .line 577
    move-result-wide v14

    .line 578
    double-to-long v14, v14

    .line 579
    aget-object v10, v10, p2

    .line 580
    .line 581
    move-object v12, v7

    .line 582
    move-object/from16 v17, v8

    .line 583
    .line 584
    invoke-static {v10}, Ljava/lang/Double;->parseDouble(Ljava/lang/String;)D

    .line 585
    .line 586
    .line 587
    move-result-wide v7

    .line 588
    double-to-long v7, v7

    .line 589
    invoke-direct {v11, v14, v15, v7, v8}, Laug;-><init>(JJ)V

    .line 590
    .line 591
    .line 592
    aput-object v11, v17, v9

    .line 593
    .line 594
    add-int/lit8 v9, v9, 0x1

    .line 595
    .line 596
    move-object v7, v12

    .line 597
    move-object/from16 v8, v17

    .line 598
    .line 599
    goto :goto_9

    .line 600
    :cond_10
    move-object/from16 v17, v8

    .line 601
    .line 602
    invoke-interface {v3, v6}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 603
    .line 604
    .line 605
    move-result-object v4

    .line 606
    check-cast v4, Ljava/util/Map;

    .line 607
    .line 608
    iget-object v7, v0, Lauc;->c:Ljava/nio/ByteOrder;

    .line 609
    .line 610
    sget-object v8, Latz;->c:[I

    .line 611
    .line 612
    const/4 v9, 0x5

    .line 613
    aget v8, v8, v9

    .line 614
    .line 615
    mul-int/2addr v8, v5

    .line 616
    new-array v8, v8, [B

    .line 617
    .line 618
    invoke-static {v8}, Ljava/nio/ByteBuffer;->wrap([B)Ljava/nio/ByteBuffer;

    .line 619
    .line 620
    .line 621
    move-result-object v8

    .line 622
    invoke-virtual {v8, v7}, Ljava/nio/ByteBuffer;->order(Ljava/nio/ByteOrder;)Ljava/nio/ByteBuffer;

    .line 623
    .line 624
    .line 625
    move/from16 v7, v18

    .line 626
    .line 627
    :goto_a
    if-ge v7, v5, :cond_11

    .line 628
    .line 629
    aget-object v10, v17, v7

    .line 630
    .line 631
    iget-wide v11, v10, Laug;->a:J

    .line 632
    .line 633
    long-to-int v11, v11

    .line 634
    invoke-virtual {v8, v11}, Ljava/nio/ByteBuffer;->putInt(I)Ljava/nio/ByteBuffer;

    .line 635
    .line 636
    .line 637
    iget-wide v10, v10, Laug;->b:J

    .line 638
    .line 639
    long-to-int v10, v10

    .line 640
    invoke-virtual {v8, v10}, Ljava/nio/ByteBuffer;->putInt(I)Ljava/nio/ByteBuffer;

    .line 641
    .line 642
    .line 643
    add-int/lit8 v7, v7, 0x1

    .line 644
    .line 645
    goto :goto_a

    .line 646
    :cond_11
    new-instance v7, Latz;

    .line 647
    .line 648
    invoke-virtual {v8}, Ljava/nio/ByteBuffer;->array()[B

    .line 649
    .line 650
    .line 651
    move-result-object v8

    .line 652
    invoke-direct {v7, v9, v5, v8}, Latz;-><init>(II[B)V

    .line 653
    .line 654
    .line 655
    invoke-interface {v4, v1, v7}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 656
    .line 657
    .line 658
    goto :goto_c

    .line 659
    :pswitch_4
    move/from16 v16, v4

    .line 660
    .line 661
    move/from16 v18, v5

    .line 662
    .line 663
    move/from16 p2, v8

    .line 664
    .line 665
    invoke-virtual {v2, v10, v13}, Ljava/lang/String;->split(Ljava/lang/String;I)[Ljava/lang/String;

    .line 666
    .line 667
    .line 668
    move-result-object v4

    .line 669
    array-length v5, v4

    .line 670
    new-array v7, v5, [J

    .line 671
    .line 672
    move/from16 v8, v18

    .line 673
    .line 674
    :goto_b
    if-ge v8, v5, :cond_12

    .line 675
    .line 676
    aget-object v9, v4, v8

    .line 677
    .line 678
    invoke-static {v9}, Ljava/lang/Long;->parseLong(Ljava/lang/String;)J

    .line 679
    .line 680
    .line 681
    move-result-wide v9

    .line 682
    aput-wide v9, v7, v8

    .line 683
    .line 684
    add-int/lit8 v8, v8, 0x1

    .line 685
    .line 686
    goto :goto_b

    .line 687
    :cond_12
    invoke-interface {v3, v6}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 688
    .line 689
    .line 690
    move-result-object v4

    .line 691
    check-cast v4, Ljava/util/Map;

    .line 692
    .line 693
    iget-object v5, v0, Lauc;->c:Ljava/nio/ByteOrder;

    .line 694
    .line 695
    invoke-static {v7, v5}, Latz;->c([JLjava/nio/ByteOrder;)Latz;

    .line 696
    .line 697
    .line 698
    move-result-object v5

    .line 699
    invoke-interface {v4, v1, v5}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 700
    .line 701
    .line 702
    :goto_c
    move/from16 v7, p2

    .line 703
    .line 704
    move/from16 v9, v16

    .line 705
    .line 706
    goto :goto_f

    .line 707
    :pswitch_5
    move/from16 v16, v4

    .line 708
    .line 709
    move/from16 v18, v5

    .line 710
    .line 711
    move/from16 p2, v8

    .line 712
    .line 713
    invoke-virtual {v2, v10, v13}, Ljava/lang/String;->split(Ljava/lang/String;I)[Ljava/lang/String;

    .line 714
    .line 715
    .line 716
    move-result-object v4

    .line 717
    array-length v5, v4

    .line 718
    new-array v7, v5, [I

    .line 719
    .line 720
    move/from16 v8, v18

    .line 721
    .line 722
    :goto_d
    if-ge v8, v5, :cond_13

    .line 723
    .line 724
    aget-object v9, v4, v8

    .line 725
    .line 726
    invoke-static {v9}, Ljava/lang/Integer;->parseInt(Ljava/lang/String;)I

    .line 727
    .line 728
    .line 729
    move-result v9

    .line 730
    aput v9, v7, v8

    .line 731
    .line 732
    add-int/lit8 v8, v8, 0x1

    .line 733
    .line 734
    goto :goto_d

    .line 735
    :cond_13
    invoke-interface {v3, v6}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 736
    .line 737
    .line 738
    move-result-object v4

    .line 739
    check-cast v4, Ljava/util/Map;

    .line 740
    .line 741
    iget-object v8, v0, Lauc;->c:Ljava/nio/ByteOrder;

    .line 742
    .line 743
    sget-object v9, Latz;->c:[I

    .line 744
    .line 745
    aget v9, v9, v16

    .line 746
    .line 747
    mul-int/2addr v9, v5

    .line 748
    new-array v9, v9, [B

    .line 749
    .line 750
    invoke-static {v9}, Ljava/nio/ByteBuffer;->wrap([B)Ljava/nio/ByteBuffer;

    .line 751
    .line 752
    .line 753
    move-result-object v9

    .line 754
    invoke-virtual {v9, v8}, Ljava/nio/ByteBuffer;->order(Ljava/nio/ByteOrder;)Ljava/nio/ByteBuffer;

    .line 755
    .line 756
    .line 757
    move/from16 v8, v18

    .line 758
    .line 759
    :goto_e
    if-ge v8, v5, :cond_14

    .line 760
    .line 761
    aget v10, v7, v8

    .line 762
    .line 763
    int-to-short v10, v10

    .line 764
    invoke-virtual {v9, v10}, Ljava/nio/ByteBuffer;->putShort(S)Ljava/nio/ByteBuffer;

    .line 765
    .line 766
    .line 767
    add-int/lit8 v8, v8, 0x1

    .line 768
    .line 769
    goto :goto_e

    .line 770
    :cond_14
    new-instance v7, Latz;

    .line 771
    .line 772
    invoke-virtual {v9}, Ljava/nio/ByteBuffer;->array()[B

    .line 773
    .line 774
    .line 775
    move-result-object v8

    .line 776
    move/from16 v9, v16

    .line 777
    .line 778
    invoke-direct {v7, v9, v5, v8}, Latz;-><init>(II[B)V

    .line 779
    .line 780
    .line 781
    invoke-interface {v4, v1, v7}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 782
    .line 783
    .line 784
    move/from16 v7, p2

    .line 785
    .line 786
    :goto_f
    move/from16 v5, v18

    .line 787
    .line 788
    const/4 v10, 0x2

    .line 789
    goto/16 :goto_13

    .line 790
    .line 791
    :cond_15
    :goto_10
    :pswitch_6
    move v9, v4

    .line 792
    move/from16 v18, v5

    .line 793
    .line 794
    move/from16 p2, v8

    .line 795
    .line 796
    invoke-interface {v3, v6}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 797
    .line 798
    .line 799
    move-result-object v4

    .line 800
    check-cast v4, Ljava/util/Map;

    .line 801
    .line 802
    sget v5, Latz;->g:I

    .line 803
    .line 804
    new-instance v5, Ljava/lang/StringBuilder;

    .line 805
    .line 806
    invoke-direct {v5}, Ljava/lang/StringBuilder;-><init>()V

    .line 807
    .line 808
    .line 809
    invoke-virtual {v5, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 810
    .line 811
    .line 812
    move/from16 v7, v18

    .line 813
    .line 814
    invoke-virtual {v5, v7}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 815
    .line 816
    .line 817
    invoke-virtual {v5}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 818
    .line 819
    .line 820
    move-result-object v5

    .line 821
    sget-object v7, Latz;->a:Ljava/nio/charset/Charset;

    .line 822
    .line 823
    invoke-virtual {v5, v7}, Ljava/lang/String;->getBytes(Ljava/nio/charset/Charset;)[B

    .line 824
    .line 825
    .line 826
    move-result-object v5

    .line 827
    new-instance v7, Latz;

    .line 828
    .line 829
    array-length v8, v5

    .line 830
    const/4 v10, 0x2

    .line 831
    invoke-direct {v7, v10, v8, v5}, Latz;-><init>(II[B)V

    .line 832
    .line 833
    .line 834
    invoke-interface {v4, v1, v7}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 835
    .line 836
    .line 837
    move/from16 v7, p2

    .line 838
    .line 839
    const/4 v5, 0x0

    .line 840
    goto :goto_13

    .line 841
    :cond_16
    :pswitch_7
    move/from16 p2, v8

    .line 842
    .line 843
    move v10, v9

    .line 844
    move v9, v4

    .line 845
    invoke-interface {v3, v6}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 846
    .line 847
    .line 848
    move-result-object v4

    .line 849
    check-cast v4, Ljava/util/Map;

    .line 850
    .line 851
    invoke-virtual {v2}, Ljava/lang/String;->length()I

    .line 852
    .line 853
    .line 854
    move-result v5

    .line 855
    sget v7, Latz;->g:I

    .line 856
    .line 857
    move/from16 v7, p2

    .line 858
    .line 859
    if-ne v5, v7, :cond_17

    .line 860
    .line 861
    const/4 v5, 0x0

    .line 862
    invoke-virtual {v2, v5}, Ljava/lang/String;->charAt(I)C

    .line 863
    .line 864
    .line 865
    move-result v8

    .line 866
    const/16 v11, 0x30

    .line 867
    .line 868
    if-lt v8, v11, :cond_18

    .line 869
    .line 870
    invoke-virtual {v2, v5}, Ljava/lang/String;->charAt(I)C

    .line 871
    .line 872
    .line 873
    move-result v8

    .line 874
    const/16 v11, 0x31

    .line 875
    .line 876
    if-gt v8, v11, :cond_18

    .line 877
    .line 878
    invoke-virtual {v2, v5}, Ljava/lang/String;->charAt(I)C

    .line 879
    .line 880
    .line 881
    move-result v8

    .line 882
    add-int/lit8 v8, v8, -0x30

    .line 883
    .line 884
    int-to-byte v8, v8

    .line 885
    new-array v11, v7, [B

    .line 886
    .line 887
    aput-byte v8, v11, v5

    .line 888
    .line 889
    new-instance v8, Latz;

    .line 890
    .line 891
    invoke-direct {v8, v7, v7, v11}, Latz;-><init>(II[B)V

    .line 892
    .line 893
    .line 894
    goto :goto_11

    .line 895
    :cond_17
    const/4 v5, 0x0

    .line 896
    :cond_18
    sget-object v8, Latz;->a:Ljava/nio/charset/Charset;

    .line 897
    .line 898
    invoke-virtual {v2, v8}, Ljava/lang/String;->getBytes(Ljava/nio/charset/Charset;)[B

    .line 899
    .line 900
    .line 901
    move-result-object v8

    .line 902
    new-instance v11, Latz;

    .line 903
    .line 904
    array-length v12, v8

    .line 905
    invoke-direct {v11, v7, v12, v8}, Latz;-><init>(II[B)V

    .line 906
    .line 907
    .line 908
    move-object v8, v11

    .line 909
    :goto_11
    invoke-interface {v4, v1, v8}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 910
    .line 911
    .line 912
    goto :goto_13

    .line 913
    :cond_19
    :goto_12
    move v7, v8

    .line 914
    move v10, v9

    .line 915
    move v9, v4

    .line 916
    :goto_13
    add-int/lit8 v6, v6, 0x1

    .line 917
    .line 918
    move v8, v7

    .line 919
    move v4, v9

    .line 920
    move v9, v10

    .line 921
    goto/16 :goto_3

    .line 922
    .line 923
    :cond_1a
    return-void

    .line 924
    nop

    .line 925
    :pswitch_data_0
    .packed-switch 0x1
        :pswitch_7
        :pswitch_6
        :pswitch_5
        :pswitch_4
        :pswitch_3
        :pswitch_0
        :pswitch_6
        :pswitch_0
        :pswitch_2
        :pswitch_1
    .end packed-switch
.end method


# virtual methods
.method public final a(Ljava/lang/String;Ljava/lang/String;Ljava/util/List;)V
    .locals 2

    .line 1
    invoke-interface {p3}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    :goto_0
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 6
    .line 7
    .line 8
    move-result v1

    .line 9
    if-eqz v1, :cond_0

    .line 10
    .line 11
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 12
    .line 13
    .line 14
    move-result-object v1

    .line 15
    check-cast v1, Ljava/util/Map;

    .line 16
    .line 17
    invoke-interface {v1, p1}, Ljava/util/Map;->containsKey(Ljava/lang/Object;)Z

    .line 18
    .line 19
    .line 20
    move-result v1

    .line 21
    if-nez v1, :cond_1

    .line 22
    .line 23
    goto :goto_0

    .line 24
    :cond_0
    invoke-direct {p0, p1, p2, p3}, Lauc;->f(Ljava/lang/String;Ljava/lang/String;Ljava/util/List;)V

    .line 25
    .line 26
    .line 27
    :cond_1
    return-void
.end method

.method public final b(Ljava/lang/String;Ljava/lang/String;)V
    .locals 1

    .line 1
    iget-object v0, p0, Lauc;->b:Ljava/util/List;

    .line 2
    .line 3
    invoke-direct {p0, p1, p2, v0}, Lauc;->f(Ljava/lang/String;Ljava/lang/String;Ljava/util/List;)V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final c(I)V
    .locals 2

    .line 1
    const-string v0, "SensitivityType"

    .line 2
    .line 3
    const-string v1, "3"

    .line 4
    .line 5
    invoke-virtual {p0, v0, v1}, Lauc;->b(Ljava/lang/String;Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    const v0, 0xffff

    .line 9
    .line 10
    .line 11
    invoke-static {v0, p1}, Ljava/lang/Math;->min(II)I

    .line 12
    .line 13
    .line 14
    move-result p1

    .line 15
    invoke-static {p1}, Ljava/lang/String;->valueOf(I)Ljava/lang/String;

    .line 16
    .line 17
    .line 18
    move-result-object p1

    .line 19
    const-string v0, "PhotographicSensitivity"

    .line 20
    .line 21
    invoke-virtual {p0, v0, p1}, Lauc;->b(Ljava/lang/String;Ljava/lang/String;)V

    .line 22
    .line 23
    .line 24
    return-void
.end method

.method public final d(I)V
    .locals 2

    .line 1
    if-eqz p1, :cond_3

    .line 2
    .line 3
    const/16 v0, 0x5a

    .line 4
    .line 5
    if-eq p1, v0, :cond_2

    .line 6
    .line 7
    const/16 v0, 0xb4

    .line 8
    .line 9
    if-eq p1, v0, :cond_1

    .line 10
    .line 11
    const/16 v0, 0x10e

    .line 12
    .line 13
    if-eq p1, v0, :cond_0

    .line 14
    .line 15
    const-string v0, "Unexpected orientation value: "

    .line 16
    .line 17
    const-string v1, ". Must be one of 0, 90, 180, 270."

    .line 18
    .line 19
    invoke-static {p1, v0, v1}, La;->cb(ILjava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 20
    .line 21
    .line 22
    move-result-object p1

    .line 23
    const-string v0, "ExifData"

    .line 24
    .line 25
    invoke-static {v0, p1}, Lamq;->d(Ljava/lang/String;Ljava/lang/String;)V

    .line 26
    .line 27
    .line 28
    const/4 p1, 0x0

    .line 29
    goto :goto_0

    .line 30
    :cond_0
    const/16 p1, 0x8

    .line 31
    .line 32
    goto :goto_0

    .line 33
    :cond_1
    const/4 p1, 0x3

    .line 34
    goto :goto_0

    .line 35
    :cond_2
    const/4 p1, 0x6

    .line 36
    goto :goto_0

    .line 37
    :cond_3
    const/4 p1, 0x1

    .line 38
    :goto_0
    const-string v0, "Orientation"

    .line 39
    .line 40
    invoke-static {p1}, Ljava/lang/String;->valueOf(I)Ljava/lang/String;

    .line 41
    .line 42
    .line 43
    move-result-object p1

    .line 44
    invoke-virtual {p0, v0, p1}, Lauc;->b(Ljava/lang/String;Ljava/lang/String;)V

    .line 45
    .line 46
    .line 47
    return-void
.end method
