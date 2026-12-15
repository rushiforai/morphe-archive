.class public final Luzx;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Ljava/util/regex/Pattern;

.field public static final b:Ljava/util/regex/Pattern;

.field public static final c:Ljava/util/regex/Pattern;

.field private static final d:Ljava/util/regex/Pattern;

.field private static final e:Ljava/util/regex/Pattern;

.field private static final f:Ljava/util/regex/Pattern;

.field private static final g:Ljava/util/regex/Pattern;


# instance fields
.field private final h:Lactd;


# direct methods
.method static constructor <clinit>()V
    .locals 4

    .line 1
    const-string v0, "m.google.com"

    .line 2
    .line 3
    const-string v1, "sandbox.google.com"

    .line 4
    .line 5
    const-string v2, "googleapis.com"

    .line 6
    .line 7
    const-string v3, "adwords.google.com"

    .line 8
    .line 9
    invoke-static {v2, v3, v0, v1}, Lxaf;->s(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Lxaf;

    .line 10
    .line 11
    .line 12
    const-string v0, "(?:[^\\/]*\\/)([^;]*)"

    .line 13
    .line 14
    invoke-static {v0}, Ljava/util/regex/Pattern;->compile(Ljava/lang/String;)Ljava/util/regex/Pattern;

    .line 15
    .line 16
    .line 17
    move-result-object v0

    .line 18
    sput-object v0, Luzx;->d:Ljava/util/regex/Pattern;

    .line 19
    .line 20
    const-string v0, "([^\\?]+)(\\?+)"

    .line 21
    .line 22
    invoke-static {v0}, Ljava/util/regex/Pattern;->compile(Ljava/lang/String;)Ljava/util/regex/Pattern;

    .line 23
    .line 24
    .line 25
    move-result-object v0

    .line 26
    sput-object v0, Luzx;->a:Ljava/util/regex/Pattern;

    .line 27
    .line 28
    const-string v0, "((?:https?:\\/\\/|)[a-zA-Z0-9-_\\.]+(?::\\d+)?)(.*)?"

    .line 29
    .line 30
    invoke-static {v0}, Ljava/util/regex/Pattern;->compile(Ljava/lang/String;)Ljava/util/regex/Pattern;

    .line 31
    .line 32
    .line 33
    move-result-object v0

    .line 34
    sput-object v0, Luzx;->e:Ljava/util/regex/Pattern;

    .line 35
    .line 36
    const-string v0, "(.*)(?<!https?:\\/)(?:\\/[\\w]+$)"

    .line 37
    .line 38
    invoke-static {v0}, Ljava/util/regex/Pattern;->compile(Ljava/lang/String;)Ljava/util/regex/Pattern;

    .line 39
    .line 40
    .line 41
    move-result-object v0

    .line 42
    sput-object v0, Luzx;->b:Ljava/util/regex/Pattern;

    .line 43
    .line 44
    const-string v0, "(.*)(?<!https?:\\/)(?:\\/[\\w]+\\.[\\w]*$)"

    .line 45
    .line 46
    invoke-static {v0}, Ljava/util/regex/Pattern;->compile(Ljava/lang/String;)Ljava/util/regex/Pattern;

    .line 47
    .line 48
    .line 49
    move-result-object v0

    .line 50
    sput-object v0, Luzx;->c:Ljava/util/regex/Pattern;

    .line 51
    .line 52
    const-string v0, "([a-zA-Z0-9-_]+)"

    .line 53
    .line 54
    invoke-static {v0}, Ljava/util/regex/Pattern;->compile(Ljava/lang/String;)Ljava/util/regex/Pattern;

    .line 55
    .line 56
    .line 57
    move-result-object v0

    .line 58
    sput-object v0, Luzx;->f:Ljava/util/regex/Pattern;

    .line 59
    .line 60
    const-string v0, "\\b([0-9]{1,3}\\.[0-9]{1,3}\\.[0-9]{1,3}\\.[0-9]{1,3})(:\\d{1,5})?\\b"

    .line 61
    .line 62
    invoke-static {v0}, Ljava/util/regex/Pattern;->compile(Ljava/lang/String;)Ljava/util/regex/Pattern;

    .line 63
    .line 64
    .line 65
    move-result-object v0

    .line 66
    sput-object v0, Luzx;->g:Ljava/util/regex/Pattern;

    .line 67
    .line 68
    return-void
.end method

.method public constructor <init>(Lactd;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Luzx;->h:Lactd;

    .line 5
    .line 6
    return-void
.end method

.method static a(Ljava/lang/String;)Ljava/lang/String;
    .locals 1

    .line 1
    sget-object v0, Luzx;->e:Ljava/util/regex/Pattern;

    .line 2
    .line 3
    invoke-virtual {v0, p0}, Ljava/util/regex/Pattern;->matcher(Ljava/lang/CharSequence;)Ljava/util/regex/Matcher;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    invoke-virtual {p0}, Ljava/util/regex/Matcher;->matches()Z

    .line 8
    .line 9
    .line 10
    move-result v0

    .line 11
    if-eqz v0, :cond_0

    .line 12
    .line 13
    const/4 v0, 0x1

    .line 14
    invoke-virtual {p0, v0}, Ljava/util/regex/Matcher;->group(I)Ljava/lang/String;

    .line 15
    .line 16
    .line 17
    move-result-object p0

    .line 18
    goto :goto_0

    .line 19
    :cond_0
    const/4 p0, 0x0

    .line 20
    :goto_0
    return-object p0
.end method

.method static b(Ljava/lang/String;)Ljava/lang/String;
    .locals 2

    .line 1
    if-nez p0, :cond_0

    .line 2
    .line 3
    const/4 p0, 0x0

    .line 4
    goto :goto_0

    .line 5
    :cond_0
    sget-object v0, Luzx;->g:Ljava/util/regex/Pattern;

    .line 6
    .line 7
    invoke-virtual {v0, p0}, Ljava/util/regex/Pattern;->matcher(Ljava/lang/CharSequence;)Ljava/util/regex/Matcher;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    invoke-virtual {v0}, Ljava/util/regex/Matcher;->find()Z

    .line 12
    .line 13
    .line 14
    move-result v1

    .line 15
    if-eqz v1, :cond_1

    .line 16
    .line 17
    const-string p0, "<ip>"

    .line 18
    .line 19
    invoke-virtual {v0, p0}, Ljava/util/regex/Matcher;->replaceFirst(Ljava/lang/String;)Ljava/lang/String;

    .line 20
    .line 21
    .line 22
    move-result-object p0

    .line 23
    :cond_1
    :goto_0
    return-object p0
.end method


# virtual methods
.method public final c(Ljava/lang/Iterable;)Ladrf;
    .locals 14

    .line 1
    sget-object v0, Ladpw;->a:Ladpw;

    .line 2
    .line 3
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    invoke-interface {p1}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 8
    .line 9
    .line 10
    move-result-object p1

    .line 11
    :goto_0
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 12
    .line 13
    .line 14
    move-result v1

    .line 15
    if-eqz v1, :cond_19

    .line 16
    .line 17
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 18
    .line 19
    .line 20
    move-result-object v1

    .line 21
    check-cast v1, Luzw;

    .line 22
    .line 23
    sget-object v2, Ladpv;->a:Ladpv;

    .line 24
    .line 25
    invoke-virtual {v2}, Laaxe;->n()Laawz;

    .line 26
    .line 27
    .line 28
    move-result-object v2

    .line 29
    iget v3, v1, Luzw;->e:I

    .line 30
    .line 31
    if-lez v3, :cond_0

    .line 32
    .line 33
    invoke-virtual {v2}, Laawz;->O()V

    .line 34
    .line 35
    .line 36
    iget-object v4, v2, Laawz;->b:Laaxe;

    .line 37
    .line 38
    check-cast v4, Ladpv;

    .line 39
    .line 40
    iget v5, v4, Ladpv;->b:I

    .line 41
    .line 42
    or-int/lit16 v5, v5, 0x80

    .line 43
    .line 44
    iput v5, v4, Ladpv;->b:I

    .line 45
    .line 46
    iput v3, v4, Ladpv;->l:I

    .line 47
    .line 48
    :cond_0
    iget v3, v1, Luzw;->d:I

    .line 49
    .line 50
    if-lez v3, :cond_1

    .line 51
    .line 52
    invoke-virtual {v2}, Laawz;->O()V

    .line 53
    .line 54
    .line 55
    iget-object v4, v2, Laawz;->b:Laaxe;

    .line 56
    .line 57
    check-cast v4, Ladpv;

    .line 58
    .line 59
    iget v5, v4, Ladpv;->b:I

    .line 60
    .line 61
    or-int/lit8 v5, v5, 0x40

    .line 62
    .line 63
    iput v5, v4, Ladpv;->b:I

    .line 64
    .line 65
    iput v3, v4, Ladpv;->k:I

    .line 66
    .line 67
    :cond_1
    iget-wide v3, v1, Luzw;->c:J

    .line 68
    .line 69
    const-wide/16 v5, 0x0

    .line 70
    .line 71
    cmp-long v7, v3, v5

    .line 72
    .line 73
    if-lez v7, :cond_2

    .line 74
    .line 75
    invoke-virtual {v2}, Laawz;->O()V

    .line 76
    .line 77
    .line 78
    iget-object v7, v2, Laawz;->b:Laaxe;

    .line 79
    .line 80
    check-cast v7, Ladpv;

    .line 81
    .line 82
    iget v8, v7, Ladpv;->b:I

    .line 83
    .line 84
    or-int/lit8 v8, v8, 0x8

    .line 85
    .line 86
    iput v8, v7, Ladpv;->b:I

    .line 87
    .line 88
    long-to-int v3, v3

    .line 89
    iput v3, v7, Ladpv;->h:I

    .line 90
    .line 91
    :cond_2
    iget-wide v3, v1, Luzw;->b:J

    .line 92
    .line 93
    cmp-long v7, v3, v5

    .line 94
    .line 95
    if-lez v7, :cond_3

    .line 96
    .line 97
    invoke-virtual {v2}, Laawz;->O()V

    .line 98
    .line 99
    .line 100
    iget-object v7, v2, Laawz;->b:Laaxe;

    .line 101
    .line 102
    check-cast v7, Ladpv;

    .line 103
    .line 104
    iget v8, v7, Ladpv;->b:I

    .line 105
    .line 106
    or-int/lit8 v8, v8, 0x10

    .line 107
    .line 108
    iput v8, v7, Ladpv;->b:I

    .line 109
    .line 110
    long-to-int v3, v3

    .line 111
    iput v3, v7, Ladpv;->i:I

    .line 112
    .line 113
    :cond_3
    iget v3, v1, Luzw;->j:I

    .line 114
    .line 115
    invoke-virtual {v2}, Laawz;->O()V

    .line 116
    .line 117
    .line 118
    iget-object v3, v2, Laawz;->b:Laaxe;

    .line 119
    .line 120
    check-cast v3, Ladpv;

    .line 121
    .line 122
    iget v4, v3, Ladpv;->b:I

    .line 123
    .line 124
    or-int/lit8 v4, v4, 0x20

    .line 125
    .line 126
    iput v4, v3, Ladpv;->b:I

    .line 127
    .line 128
    const/4 v4, 0x0

    .line 129
    iput v4, v3, Ladpv;->j:I

    .line 130
    .line 131
    iget v3, v1, Luzw;->o:I

    .line 132
    .line 133
    const/4 v7, 0x1

    .line 134
    if-ltz v3, :cond_4

    .line 135
    .line 136
    sget-object v3, Ladpx;->a:Ladpx;

    .line 137
    .line 138
    invoke-virtual {v3}, Laaxe;->n()Laawz;

    .line 139
    .line 140
    .line 141
    move-result-object v3

    .line 142
    iget v8, v1, Luzw;->o:I

    .line 143
    .line 144
    invoke-virtual {v3}, Laawz;->O()V

    .line 145
    .line 146
    .line 147
    iget-object v9, v3, Laawz;->b:Laaxe;

    .line 148
    .line 149
    check-cast v9, Ladpx;

    .line 150
    .line 151
    iget v10, v9, Ladpx;->b:I

    .line 152
    .line 153
    or-int/2addr v10, v7

    .line 154
    iput v10, v9, Ladpx;->b:I

    .line 155
    .line 156
    iput v8, v9, Ladpx;->c:I

    .line 157
    .line 158
    invoke-virtual {v3}, Laawz;->J()Laaxe;

    .line 159
    .line 160
    .line 161
    move-result-object v3

    .line 162
    check-cast v3, Ladpx;

    .line 163
    .line 164
    invoke-virtual {v2}, Laawz;->O()V

    .line 165
    .line 166
    .line 167
    iget-object v8, v2, Laawz;->b:Laaxe;

    .line 168
    .line 169
    check-cast v8, Ladpv;

    .line 170
    .line 171
    invoke-static {v3}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 172
    .line 173
    .line 174
    iput-object v3, v8, Ladpv;->v:Ladpx;

    .line 175
    .line 176
    iget v3, v8, Ladpv;->b:I

    .line 177
    .line 178
    const/high16 v9, 0x400000

    .line 179
    .line 180
    or-int/2addr v3, v9

    .line 181
    iput v3, v8, Ladpv;->b:I

    .line 182
    .line 183
    :cond_4
    iget-object v3, v1, Luzw;->k:Ljava/lang/String;

    .line 184
    .line 185
    const/4 v8, 0x0

    .line 186
    if-eqz v3, :cond_7

    .line 187
    .line 188
    invoke-static {v3}, Lwcs;->bG(Ljava/lang/String;)Z

    .line 189
    .line 190
    .line 191
    move-result v9

    .line 192
    if-nez v9, :cond_6

    .line 193
    .line 194
    sget-object v9, Luzx;->d:Ljava/util/regex/Pattern;

    .line 195
    .line 196
    invoke-virtual {v9, v3}, Ljava/util/regex/Pattern;->matcher(Ljava/lang/CharSequence;)Ljava/util/regex/Matcher;

    .line 197
    .line 198
    .line 199
    move-result-object v9

    .line 200
    invoke-virtual {v9}, Ljava/util/regex/Matcher;->find()Z

    .line 201
    .line 202
    .line 203
    move-result v10

    .line 204
    if-eqz v10, :cond_5

    .line 205
    .line 206
    invoke-virtual {v9, v4}, Ljava/util/regex/Matcher;->group(I)Ljava/lang/String;

    .line 207
    .line 208
    .line 209
    move-result-object v3

    .line 210
    goto :goto_1

    .line 211
    :cond_5
    sget-object v9, Lusp;->a:Lxhg;

    .line 212
    .line 213
    invoke-virtual {v9}, Lxgw;->d()Lxhu;

    .line 214
    .line 215
    .line 216
    move-result-object v9

    .line 217
    check-cast v9, Lxhd;

    .line 218
    .line 219
    const/16 v10, 0x1bd

    .line 220
    .line 221
    const-string v11, "NetworkMetricCollector.java"

    .line 222
    .line 223
    const-string v12, "com/google/android/libraries/performance/primes/metrics/network/NetworkMetricCollector"

    .line 224
    .line 225
    const-string v13, "extractContentType"

    .line 226
    .line 227
    invoke-interface {v9, v12, v13, v10, v11}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 228
    .line 229
    .line 230
    move-result-object v9

    .line 231
    check-cast v9, Lxhd;

    .line 232
    .line 233
    const-string v10, "contentType extraction failed for %s, skipping logging path"

    .line 234
    .line 235
    invoke-interface {v9, v10, v3}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 236
    .line 237
    .line 238
    :cond_6
    move-object v3, v8

    .line 239
    :goto_1
    if-eqz v3, :cond_7

    .line 240
    .line 241
    invoke-virtual {v2}, Laawz;->O()V

    .line 242
    .line 243
    .line 244
    iget-object v9, v2, Laawz;->b:Laaxe;

    .line 245
    .line 246
    check-cast v9, Ladpv;

    .line 247
    .line 248
    invoke-static {v3}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 249
    .line 250
    .line 251
    iget v10, v9, Ladpv;->b:I

    .line 252
    .line 253
    or-int/2addr v10, v7

    .line 254
    iput v10, v9, Ladpv;->b:I

    .line 255
    .line 256
    iput-object v3, v9, Ladpv;->e:Ljava/lang/String;

    .line 257
    .line 258
    :cond_7
    iget-object v3, v1, Luzw;->i:Ljava/lang/String;

    .line 259
    .line 260
    invoke-static {v8}, Lwcs;->bG(Ljava/lang/String;)Z

    .line 261
    .line 262
    .line 263
    move-result v3

    .line 264
    if-eqz v3, :cond_18

    .line 265
    .line 266
    invoke-virtual {v2}, Laawz;->O()V

    .line 267
    .line 268
    .line 269
    iget-object v3, v2, Laawz;->b:Laaxe;

    .line 270
    .line 271
    check-cast v3, Ladpv;

    .line 272
    .line 273
    iput v4, v3, Ladpv;->m:I

    .line 274
    .line 275
    iget v9, v3, Ladpv;->b:I

    .line 276
    .line 277
    or-int/lit16 v9, v9, 0x100

    .line 278
    .line 279
    iput v9, v3, Ladpv;->b:I

    .line 280
    .line 281
    iget-object v3, p0, Luzx;->h:Lactd;

    .line 282
    .line 283
    check-cast v3, Luse;

    .line 284
    .line 285
    invoke-virtual {v3}, Luse;->a()Luzv;

    .line 286
    .line 287
    .line 288
    iget-object v9, v1, Luzw;->f:Ljava/lang/String;

    .line 289
    .line 290
    if-eqz v9, :cond_10

    .line 291
    .line 292
    iget-boolean v10, v1, Luzw;->h:Z

    .line 293
    .line 294
    if-eqz v10, :cond_8

    .line 295
    .line 296
    iget-object v8, v1, Luzw;->g:Ljava/lang/String;

    .line 297
    .line 298
    invoke-virtual {v2}, Laawz;->O()V

    .line 299
    .line 300
    .line 301
    iget-object v3, v2, Laawz;->b:Laaxe;

    .line 302
    .line 303
    check-cast v3, Ladpv;

    .line 304
    .line 305
    invoke-static {v9}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 306
    .line 307
    .line 308
    iget v10, v3, Ladpv;->b:I

    .line 309
    .line 310
    or-int/lit8 v10, v10, 0x4

    .line 311
    .line 312
    iput v10, v3, Ladpv;->b:I

    .line 313
    .line 314
    iput-object v9, v3, Ladpv;->g:Ljava/lang/String;

    .line 315
    .line 316
    goto/16 :goto_4

    .line 317
    .line 318
    :cond_8
    invoke-static {v9}, Luzx;->a(Ljava/lang/String;)Ljava/lang/String;

    .line 319
    .line 320
    .line 321
    move-result-object v10

    .line 322
    iget v11, v1, Luzw;->r:I

    .line 323
    .line 324
    invoke-virtual {v3}, Luse;->a()Luzv;

    .line 325
    .line 326
    .line 327
    invoke-static {v9}, Lwcs;->bG(Ljava/lang/String;)Z

    .line 328
    .line 329
    .line 330
    move-result v3

    .line 331
    if-nez v3, :cond_e

    .line 332
    .line 333
    invoke-static {v9}, Luzx;->a(Ljava/lang/String;)Ljava/lang/String;

    .line 334
    .line 335
    .line 336
    move-result-object v3

    .line 337
    if-eqz v3, :cond_9

    .line 338
    .line 339
    move-object v9, v3

    .line 340
    move v3, v7

    .line 341
    goto :goto_2

    .line 342
    :cond_9
    move v3, v4

    .line 343
    :goto_2
    sget-object v11, Luzx;->a:Ljava/util/regex/Pattern;

    .line 344
    .line 345
    invoke-virtual {v11, v9}, Ljava/util/regex/Pattern;->matcher(Ljava/lang/CharSequence;)Ljava/util/regex/Matcher;

    .line 346
    .line 347
    .line 348
    move-result-object v11

    .line 349
    invoke-virtual {v11}, Ljava/util/regex/Matcher;->find()Z

    .line 350
    .line 351
    .line 352
    move-result v12

    .line 353
    if-eqz v12, :cond_a

    .line 354
    .line 355
    invoke-virtual {v11, v7}, Ljava/util/regex/Matcher;->group(I)Ljava/lang/String;

    .line 356
    .line 357
    .line 358
    move-result-object v9

    .line 359
    move v3, v7

    .line 360
    :cond_a
    invoke-static {v9}, Luzx;->b(Ljava/lang/String;)Ljava/lang/String;

    .line 361
    .line 362
    .line 363
    move-result-object v11

    .line 364
    if-eqz v11, :cond_b

    .line 365
    .line 366
    invoke-virtual {v11, v9}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 367
    .line 368
    .line 369
    move-result v9

    .line 370
    if-nez v9, :cond_b

    .line 371
    .line 372
    move v3, v7

    .line 373
    :cond_b
    if-eqz v11, :cond_c

    .line 374
    .line 375
    sget-object v9, Luzx;->g:Ljava/util/regex/Pattern;

    .line 376
    .line 377
    invoke-virtual {v9, v11}, Ljava/util/regex/Pattern;->matcher(Ljava/lang/CharSequence;)Ljava/util/regex/Matcher;

    .line 378
    .line 379
    .line 380
    move-result-object v9

    .line 381
    invoke-virtual {v9}, Ljava/util/regex/Matcher;->find()Z

    .line 382
    .line 383
    .line 384
    move-result v12

    .line 385
    if-eqz v12, :cond_c

    .line 386
    .line 387
    const-string v3, "<ip>"

    .line 388
    .line 389
    invoke-virtual {v9, v3}, Ljava/util/regex/Matcher;->replaceFirst(Ljava/lang/String;)Ljava/lang/String;

    .line 390
    .line 391
    .line 392
    move-result-object v11

    .line 393
    move v3, v7

    .line 394
    :cond_c
    if-eqz v11, :cond_d

    .line 395
    .line 396
    if-nez v3, :cond_d

    .line 397
    .line 398
    sget-object v3, Luzx;->f:Ljava/util/regex/Pattern;

    .line 399
    .line 400
    invoke-virtual {v3, v11}, Ljava/util/regex/Pattern;->matcher(Ljava/lang/CharSequence;)Ljava/util/regex/Matcher;

    .line 401
    .line 402
    .line 403
    move-result-object v3

    .line 404
    invoke-virtual {v3}, Ljava/util/regex/Matcher;->find()Z

    .line 405
    .line 406
    .line 407
    move-result v9

    .line 408
    if-eqz v9, :cond_e

    .line 409
    .line 410
    invoke-virtual {v3, v7}, Ljava/util/regex/Matcher;->group(I)Ljava/lang/String;

    .line 411
    .line 412
    .line 413
    move-result-object v8

    .line 414
    goto :goto_3

    .line 415
    :cond_d
    move-object v8, v11

    .line 416
    :cond_e
    :goto_3
    if-eqz v8, :cond_f

    .line 417
    .line 418
    invoke-virtual {v2}, Laawz;->O()V

    .line 419
    .line 420
    .line 421
    iget-object v3, v2, Laawz;->b:Laaxe;

    .line 422
    .line 423
    check-cast v3, Ladpv;

    .line 424
    .line 425
    invoke-static {v8}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 426
    .line 427
    .line 428
    iget v9, v3, Ladpv;->b:I

    .line 429
    .line 430
    or-int/lit8 v9, v9, 0x2

    .line 431
    .line 432
    iput v9, v3, Ladpv;->b:I

    .line 433
    .line 434
    iput-object v8, v3, Ladpv;->f:Ljava/lang/String;

    .line 435
    .line 436
    :cond_f
    move-object v8, v10

    .line 437
    :cond_10
    :goto_4
    if-eqz v8, :cond_11

    .line 438
    .line 439
    invoke-static {v8}, Luzx;->b(Ljava/lang/String;)Ljava/lang/String;

    .line 440
    .line 441
    .line 442
    move-result-object v3

    .line 443
    if-eqz v3, :cond_11

    .line 444
    .line 445
    invoke-virtual {v2}, Laawz;->O()V

    .line 446
    .line 447
    .line 448
    iget-object v8, v2, Laawz;->b:Laaxe;

    .line 449
    .line 450
    check-cast v8, Ladpv;

    .line 451
    .line 452
    invoke-static {v3}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 453
    .line 454
    .line 455
    iget v9, v8, Ladpv;->b:I

    .line 456
    .line 457
    const/high16 v10, 0x200000

    .line 458
    .line 459
    or-int/2addr v9, v10

    .line 460
    iput v9, v8, Ladpv;->b:I

    .line 461
    .line 462
    iput-object v3, v8, Ladpv;->u:Ljava/lang/String;

    .line 463
    .line 464
    :cond_11
    iget-object v3, v1, Luzw;->l:Ladqh;

    .line 465
    .line 466
    if-eqz v3, :cond_12

    .line 467
    .line 468
    invoke-virtual {v2}, Laawz;->O()V

    .line 469
    .line 470
    .line 471
    iget-object v8, v2, Laawz;->b:Laaxe;

    .line 472
    .line 473
    check-cast v8, Ladpv;

    .line 474
    .line 475
    invoke-static {v3}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 476
    .line 477
    .line 478
    iput-object v3, v8, Ladpv;->n:Ladqh;

    .line 479
    .line 480
    iget v3, v8, Ladpv;->b:I

    .line 481
    .line 482
    or-int/lit16 v3, v3, 0x200

    .line 483
    .line 484
    iput v3, v8, Ladpv;->b:I

    .line 485
    .line 486
    :cond_12
    sget-object v3, Ladpu;->a:Ladpu;

    .line 487
    .line 488
    invoke-virtual {v3}, Laaxe;->n()Laawz;

    .line 489
    .line 490
    .line 491
    move-result-object v3

    .line 492
    iget v8, v1, Luzw;->q:I

    .line 493
    .line 494
    if-eqz v8, :cond_13

    .line 495
    .line 496
    invoke-virtual {v3}, Laawz;->O()V

    .line 497
    .line 498
    .line 499
    iget-object v9, v3, Laawz;->b:Laaxe;

    .line 500
    .line 501
    check-cast v9, Ladpu;

    .line 502
    .line 503
    add-int/lit8 v8, v8, -0x2

    .line 504
    .line 505
    iput v8, v9, Ladpu;->c:I

    .line 506
    .line 507
    iget v8, v9, Ladpu;->b:I

    .line 508
    .line 509
    or-int/2addr v8, v7

    .line 510
    iput v8, v9, Ladpu;->b:I

    .line 511
    .line 512
    :cond_13
    invoke-virtual {v2}, Laawz;->O()V

    .line 513
    .line 514
    .line 515
    iget-object v8, v2, Laawz;->b:Laaxe;

    .line 516
    .line 517
    check-cast v8, Ladpv;

    .line 518
    .line 519
    invoke-virtual {v3}, Laawz;->J()Laaxe;

    .line 520
    .line 521
    .line 522
    move-result-object v3

    .line 523
    check-cast v3, Ladpu;

    .line 524
    .line 525
    invoke-static {v3}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 526
    .line 527
    .line 528
    iput-object v3, v8, Ladpv;->o:Ladpu;

    .line 529
    .line 530
    iget v3, v8, Ladpv;->b:I

    .line 531
    .line 532
    or-int/lit16 v3, v3, 0x800

    .line 533
    .line 534
    iput v3, v8, Ladpv;->b:I

    .line 535
    .line 536
    iget v3, v1, Luzw;->r:I

    .line 537
    .line 538
    if-eqz v3, :cond_14

    .line 539
    .line 540
    invoke-virtual {v2}, Laawz;->O()V

    .line 541
    .line 542
    .line 543
    iget-object v8, v2, Laawz;->b:Laaxe;

    .line 544
    .line 545
    check-cast v8, Ladpv;

    .line 546
    .line 547
    add-int/lit8 v3, v3, -0x1

    .line 548
    .line 549
    iput v3, v8, Ladpv;->p:I

    .line 550
    .line 551
    iget v3, v8, Ladpv;->b:I

    .line 552
    .line 553
    or-int/lit16 v3, v3, 0x1000

    .line 554
    .line 555
    iput v3, v8, Ladpv;->b:I

    .line 556
    .line 557
    :cond_14
    iget-object v3, v1, Luzw;->m:Ladpo;

    .line 558
    .line 559
    iget-wide v8, v1, Luzw;->a:J

    .line 560
    .line 561
    cmp-long v3, v8, v5

    .line 562
    .line 563
    if-lez v3, :cond_15

    .line 564
    .line 565
    invoke-virtual {v2}, Laawz;->O()V

    .line 566
    .line 567
    .line 568
    iget-object v3, v2, Laawz;->b:Laaxe;

    .line 569
    .line 570
    check-cast v3, Ladpv;

    .line 571
    .line 572
    iget v5, v3, Ladpv;->b:I

    .line 573
    .line 574
    or-int/lit16 v5, v5, 0x4000

    .line 575
    .line 576
    iput v5, v3, Ladpv;->b:I

    .line 577
    .line 578
    iput-wide v8, v3, Ladpv;->q:J

    .line 579
    .line 580
    :cond_15
    iget v3, v1, Luzw;->n:I

    .line 581
    .line 582
    iget-object v1, v1, Luzw;->p:Lvbs;

    .line 583
    .line 584
    if-eqz v1, :cond_17

    .line 585
    .line 586
    invoke-virtual {v1}, Lvbs;->e()Z

    .line 587
    .line 588
    .line 589
    move-result v3

    .line 590
    if-eqz v3, :cond_16

    .line 591
    .line 592
    iget v1, v1, Lvbs;->c:I

    .line 593
    .line 594
    invoke-virtual {v2}, Laawz;->O()V

    .line 595
    .line 596
    .line 597
    iget-object v3, v2, Laawz;->b:Laaxe;

    .line 598
    .line 599
    check-cast v3, Ladpv;

    .line 600
    .line 601
    const/16 v5, 0x1c

    .line 602
    .line 603
    iput v5, v3, Ladpv;->c:I

    .line 604
    .line 605
    int-to-long v5, v1

    .line 606
    invoke-static {v5, v6}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 607
    .line 608
    .line 609
    move-result-object v1

    .line 610
    iput-object v1, v3, Ladpv;->d:Ljava/lang/Object;

    .line 611
    .line 612
    goto :goto_5

    .line 613
    :cond_16
    sget-object v3, Ladqj;->a:Ladqj;

    .line 614
    .line 615
    invoke-virtual {v3}, Laaxe;->n()Laawz;

    .line 616
    .line 617
    .line 618
    move-result-object v3

    .line 619
    iget v5, v1, Lvbs;->c:I

    .line 620
    .line 621
    invoke-virtual {v3}, Laawz;->O()V

    .line 622
    .line 623
    .line 624
    iget-object v6, v3, Laawz;->b:Laaxe;

    .line 625
    .line 626
    check-cast v6, Ladqj;

    .line 627
    .line 628
    iget v8, v6, Ladqj;->b:I

    .line 629
    .line 630
    or-int/2addr v8, v7

    .line 631
    iput v8, v6, Ladqj;->b:I

    .line 632
    .line 633
    iput v5, v6, Ladqj;->c:I

    .line 634
    .line 635
    iget v1, v1, Lvbs;->d:I

    .line 636
    .line 637
    invoke-virtual {v3}, Laawz;->O()V

    .line 638
    .line 639
    .line 640
    iget-object v5, v3, Laawz;->b:Laaxe;

    .line 641
    .line 642
    check-cast v5, Ladqj;

    .line 643
    .line 644
    iget v6, v5, Ladqj;->b:I

    .line 645
    .line 646
    or-int/lit8 v6, v6, 0x2

    .line 647
    .line 648
    iput v6, v5, Ladqj;->b:I

    .line 649
    .line 650
    iput v1, v5, Ladqj;->d:I

    .line 651
    .line 652
    invoke-virtual {v2}, Laawz;->O()V

    .line 653
    .line 654
    .line 655
    iget-object v1, v2, Laawz;->b:Laaxe;

    .line 656
    .line 657
    check-cast v1, Ladpv;

    .line 658
    .line 659
    invoke-virtual {v3}, Laawz;->J()Laaxe;

    .line 660
    .line 661
    .line 662
    move-result-object v3

    .line 663
    check-cast v3, Ladqj;

    .line 664
    .line 665
    invoke-static {v3}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 666
    .line 667
    .line 668
    iput-object v3, v1, Ladpv;->d:Ljava/lang/Object;

    .line 669
    .line 670
    const/16 v3, 0x1d

    .line 671
    .line 672
    iput v3, v1, Ladpv;->c:I

    .line 673
    .line 674
    :cond_17
    :goto_5
    invoke-virtual {v2}, Laawz;->O()V

    .line 675
    .line 676
    .line 677
    iget-object v1, v2, Laawz;->b:Laaxe;

    .line 678
    .line 679
    check-cast v1, Ladpv;

    .line 680
    .line 681
    iget v3, v1, Ladpv;->b:I

    .line 682
    .line 683
    const/high16 v5, 0x40000

    .line 684
    .line 685
    or-int/2addr v3, v5

    .line 686
    iput v3, v1, Ladpv;->b:I

    .line 687
    .line 688
    iput v4, v1, Ladpv;->r:I

    .line 689
    .line 690
    invoke-virtual {v0}, Laawz;->O()V

    .line 691
    .line 692
    .line 693
    iget-object v1, v0, Laawz;->b:Laaxe;

    .line 694
    .line 695
    check-cast v1, Ladpw;

    .line 696
    .line 697
    invoke-virtual {v2}, Laawz;->J()Laaxe;

    .line 698
    .line 699
    .line 700
    move-result-object v2

    .line 701
    check-cast v2, Ladpv;

    .line 702
    .line 703
    invoke-static {v2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 704
    .line 705
    .line 706
    invoke-virtual {v1}, Ladpw;->b()V

    .line 707
    .line 708
    .line 709
    iget-object v1, v1, Ladpw;->b:Laaxu;

    .line 710
    .line 711
    invoke-interface {v1, v2}, Laaxu;->add(Ljava/lang/Object;)Z

    .line 712
    .line 713
    .line 714
    goto/16 :goto_0

    .line 715
    .line 716
    :cond_18
    throw v8

    .line 717
    :cond_19
    sget-object p0, Ladrf;->a:Ladrf;

    .line 718
    .line 719
    invoke-virtual {p0}, Laaxe;->n()Laawz;

    .line 720
    .line 721
    .line 722
    move-result-object p0

    .line 723
    invoke-virtual {p0}, Laawz;->O()V

    .line 724
    .line 725
    .line 726
    iget-object p1, p0, Laawz;->b:Laaxe;

    .line 727
    .line 728
    check-cast p1, Ladrf;

    .line 729
    .line 730
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 731
    .line 732
    .line 733
    move-result-object v0

    .line 734
    check-cast v0, Ladpw;

    .line 735
    .line 736
    invoke-static {v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 737
    .line 738
    .line 739
    iput-object v0, p1, Ladrf;->g:Ladpw;

    .line 740
    .line 741
    iget v0, p1, Ladrf;->b:I

    .line 742
    .line 743
    or-int/lit8 v0, v0, 0x20

    .line 744
    .line 745
    iput v0, p1, Ladrf;->b:I

    .line 746
    .line 747
    invoke-virtual {p0}, Laawz;->J()Laaxe;

    .line 748
    .line 749
    .line 750
    move-result-object p0

    .line 751
    check-cast p0, Ladrf;

    .line 752
    .line 753
    return-object p0
.end method
