.class public final Lfbi;
.super Lqhj;
.source "PG"


# static fields
.field public static final a:[Lqic;

.field private static final f:Lxhg;


# instance fields
.field private final g:Lfbh;


# direct methods
.method static constructor <clinit>()V
    .locals 3

    .line 1
    const/16 v0, 0x14

    .line 2
    .line 3
    new-array v0, v0, [Lqic;

    .line 4
    .line 5
    const/4 v1, 0x0

    .line 6
    sget-object v2, Lgyn;->ag:Lgyn;

    .line 7
    .line 8
    aput-object v2, v0, v1

    .line 9
    .line 10
    const/4 v1, 0x1

    .line 11
    sget-object v2, Lgyn;->af:Lgyn;

    .line 12
    .line 13
    aput-object v2, v0, v1

    .line 14
    .line 15
    const/4 v1, 0x2

    .line 16
    sget-object v2, Lmzm;->a:Lmzm;

    .line 17
    .line 18
    aput-object v2, v0, v1

    .line 19
    .line 20
    const/4 v1, 0x3

    .line 21
    sget-object v2, Lmzm;->c:Lmzm;

    .line 22
    .line 23
    aput-object v2, v0, v1

    .line 24
    .line 25
    const/4 v1, 0x4

    .line 26
    sget-object v2, Lojk;->b:Lojk;

    .line 27
    .line 28
    aput-object v2, v0, v1

    .line 29
    .line 30
    const/4 v1, 0x5

    .line 31
    sget-object v2, Lpee;->f:Lpee;

    .line 32
    .line 33
    aput-object v2, v0, v1

    .line 34
    .line 35
    const/4 v1, 0x6

    .line 36
    sget-object v2, Lqir;->h:Lqir;

    .line 37
    .line 38
    aput-object v2, v0, v1

    .line 39
    .line 40
    const/4 v1, 0x7

    .line 41
    sget-object v2, Lqit;->b:Lqit;

    .line 42
    .line 43
    aput-object v2, v0, v1

    .line 44
    .line 45
    const/16 v1, 0x8

    .line 46
    .line 47
    sget-object v2, Lqit;->c:Lqit;

    .line 48
    .line 49
    aput-object v2, v0, v1

    .line 50
    .line 51
    const/16 v1, 0x9

    .line 52
    .line 53
    sget-object v2, Lqit;->p:Lqit;

    .line 54
    .line 55
    aput-object v2, v0, v1

    .line 56
    .line 57
    const/16 v1, 0xa

    .line 58
    .line 59
    sget-object v2, Lqit;->s:Lqit;

    .line 60
    .line 61
    aput-object v2, v0, v1

    .line 62
    .line 63
    const/16 v1, 0xb

    .line 64
    .line 65
    sget-object v2, Lqit;->u:Lqit;

    .line 66
    .line 67
    aput-object v2, v0, v1

    .line 68
    .line 69
    const/16 v1, 0xc

    .line 70
    .line 71
    sget-object v2, Lqit;->r:Lqit;

    .line 72
    .line 73
    aput-object v2, v0, v1

    .line 74
    .line 75
    const/16 v1, 0xd

    .line 76
    .line 77
    sget-object v2, Lqit;->q:Lqit;

    .line 78
    .line 79
    aput-object v2, v0, v1

    .line 80
    .line 81
    const/16 v1, 0xe

    .line 82
    .line 83
    sget-object v2, Lqit;->v:Lqit;

    .line 84
    .line 85
    aput-object v2, v0, v1

    .line 86
    .line 87
    const/16 v1, 0xf

    .line 88
    .line 89
    sget-object v2, Lqit;->e:Lqit;

    .line 90
    .line 91
    aput-object v2, v0, v1

    .line 92
    .line 93
    const/16 v1, 0x10

    .line 94
    .line 95
    sget-object v2, Lrec;->a:Lrec;

    .line 96
    .line 97
    aput-object v2, v0, v1

    .line 98
    .line 99
    const/16 v1, 0x11

    .line 100
    .line 101
    sget-object v2, Lrgz;->d:Lrgz;

    .line 102
    .line 103
    aput-object v2, v0, v1

    .line 104
    .line 105
    const/16 v1, 0x12

    .line 106
    .line 107
    sget-object v2, Lrgz;->e:Lrgz;

    .line 108
    .line 109
    aput-object v2, v0, v1

    .line 110
    .line 111
    const/16 v1, 0x13

    .line 112
    .line 113
    sget-object v2, Lttr;->a:Lttr;

    .line 114
    .line 115
    aput-object v2, v0, v1

    .line 116
    .line 117
    sput-object v0, Lfbi;->a:[Lqic;

    .line 118
    .line 119
    const-string v0, "com/google/android/apps/inputmethod/latin/metrics/LatinMetricsProcessorHelper"

    .line 120
    .line 121
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 122
    .line 123
    .line 124
    move-result-object v0

    .line 125
    sput-object v0, Lfbi;->f:Lxhg;

    .line 126
    .line 127
    return-void
.end method

.method public constructor <init>(Lfbh;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Lqhj;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lfbi;->g:Lfbh;

    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final a()[Lqic;
    .locals 0

    .line 1
    sget-object p0, Lfbi;->a:[Lqic;

    .line 2
    .line 3
    return-object p0
.end method

.method protected final b(Lqic;[Ljava/lang/Object;)Z
    .locals 12

    .line 1
    sget-object v0, Lgyn;->ag:Lgyn;

    .line 2
    .line 3
    const/4 v1, 0x1

    .line 4
    if-ne v0, p1, :cond_0

    .line 5
    .line 6
    iget-object p0, p0, Lfbi;->g:Lfbh;

    .line 7
    .line 8
    invoke-virtual {p0}, Lfbh;->k()V

    .line 9
    .line 10
    .line 11
    return v1

    .line 12
    :cond_0
    sget-object v0, Lgyn;->af:Lgyn;

    .line 13
    .line 14
    if-ne v0, p1, :cond_1

    .line 15
    .line 16
    iget-object p0, p0, Lfbi;->g:Lfbh;

    .line 17
    .line 18
    invoke-virtual {p0}, Lfbh;->k()V

    .line 19
    .line 20
    .line 21
    return v1

    .line 22
    :cond_1
    sget-object v0, Lmzm;->a:Lmzm;

    .line 23
    .line 24
    const/4 v2, 0x5

    .line 25
    const/4 v3, 0x3

    .line 26
    const/4 v4, 0x4

    .line 27
    const/4 v5, 0x2

    .line 28
    const/4 v6, 0x0

    .line 29
    if-ne v0, p1, :cond_7

    .line 30
    .line 31
    iget-object p0, p0, Lfbi;->g:Lfbh;

    .line 32
    .line 33
    aget-object p1, p2, v6

    .line 34
    .line 35
    check-cast p1, Lmzj;

    .line 36
    .line 37
    sget-object p2, Lxpf;->a:Lxpf;

    .line 38
    .line 39
    invoke-virtual {p2}, Laaxe;->n()Laawz;

    .line 40
    .line 41
    .line 42
    move-result-object p2

    .line 43
    iget-object v0, p1, Lmzj;->a:Ljava/lang/String;

    .line 44
    .line 45
    iget-object v6, p0, Lfbh;->e:Landroid/content/Context;

    .line 46
    .line 47
    invoke-static {v6, v0}, Lqjq;->c(Landroid/content/Context;Ljava/lang/String;)I

    .line 48
    .line 49
    .line 50
    move-result v0

    .line 51
    invoke-virtual {p2}, Laawz;->O()V

    .line 52
    .line 53
    .line 54
    iget-object v6, p2, Laawz;->b:Laaxe;

    .line 55
    .line 56
    check-cast v6, Lxpf;

    .line 57
    .line 58
    add-int/lit8 v0, v0, -0x1

    .line 59
    .line 60
    iput v0, v6, Lxpf;->c:I

    .line 61
    .line 62
    iget v0, v6, Lxpf;->b:I

    .line 63
    .line 64
    or-int/2addr v0, v1

    .line 65
    iput v0, v6, Lxpf;->b:I

    .line 66
    .line 67
    iget-boolean v0, p1, Lmzj;->b:Z

    .line 68
    .line 69
    invoke-virtual {p2}, Laawz;->O()V

    .line 70
    .line 71
    .line 72
    iget-object v6, p2, Laawz;->b:Laaxe;

    .line 73
    .line 74
    check-cast v6, Lxpf;

    .line 75
    .line 76
    iget v7, v6, Lxpf;->b:I

    .line 77
    .line 78
    or-int/2addr v7, v5

    .line 79
    iput v7, v6, Lxpf;->b:I

    .line 80
    .line 81
    iput-boolean v0, v6, Lxpf;->d:Z

    .line 82
    .line 83
    iget v0, p1, Lmzj;->c:I

    .line 84
    .line 85
    if-eq v0, v1, :cond_4

    .line 86
    .line 87
    if-eq v0, v5, :cond_3

    .line 88
    .line 89
    if-eq v0, v3, :cond_2

    .line 90
    .line 91
    if-eq v0, v4, :cond_5

    .line 92
    .line 93
    move v2, v1

    .line 94
    goto :goto_0

    .line 95
    :cond_2
    move v2, v4

    .line 96
    goto :goto_0

    .line 97
    :cond_3
    move v2, v3

    .line 98
    goto :goto_0

    .line 99
    :cond_4
    move v2, v5

    .line 100
    :cond_5
    :goto_0
    invoke-virtual {p2}, Laawz;->O()V

    .line 101
    .line 102
    .line 103
    iget-object v0, p2, Laawz;->b:Laaxe;

    .line 104
    .line 105
    check-cast v0, Lxpf;

    .line 106
    .line 107
    add-int/lit8 v2, v2, -0x1

    .line 108
    .line 109
    iput v2, v0, Lxpf;->f:I

    .line 110
    .line 111
    iget v2, v0, Lxpf;->b:I

    .line 112
    .line 113
    or-int/lit8 v2, v2, 0x20

    .line 114
    .line 115
    iput v2, v0, Lxpf;->b:I

    .line 116
    .line 117
    iget-object v0, p1, Lmzj;->d:Lmzp;

    .line 118
    .line 119
    invoke-static {v0}, Lfbh;->c(Lmzp;)Lxph;

    .line 120
    .line 121
    .line 122
    move-result-object v0

    .line 123
    invoke-virtual {p2}, Laawz;->O()V

    .line 124
    .line 125
    .line 126
    iget-object v2, p2, Laawz;->b:Laaxe;

    .line 127
    .line 128
    check-cast v2, Lxpf;

    .line 129
    .line 130
    invoke-static {v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 131
    .line 132
    .line 133
    iput-object v0, v2, Lxpf;->e:Lxph;

    .line 134
    .line 135
    iget v0, v2, Lxpf;->b:I

    .line 136
    .line 137
    or-int/lit8 v0, v0, 0x10

    .line 138
    .line 139
    iput v0, v2, Lxpf;->b:I

    .line 140
    .line 141
    iget-boolean v0, p1, Lmzj;->f:Z

    .line 142
    .line 143
    invoke-virtual {p2}, Laawz;->O()V

    .line 144
    .line 145
    .line 146
    iget-object v2, p2, Laawz;->b:Laaxe;

    .line 147
    .line 148
    check-cast v2, Lxpf;

    .line 149
    .line 150
    iget v3, v2, Lxpf;->b:I

    .line 151
    .line 152
    or-int/lit8 v3, v3, 0x40

    .line 153
    .line 154
    iput v3, v2, Lxpf;->b:I

    .line 155
    .line 156
    iput-boolean v0, v2, Lxpf;->g:Z

    .line 157
    .line 158
    iget-object p1, p1, Lmzj;->g:Lj$/time/Duration;

    .line 159
    .line 160
    sget-object v0, Lj$/time/Duration;->ZERO:Lj$/time/Duration;

    .line 161
    .line 162
    invoke-virtual {p1, v0}, Lj$/time/Duration;->equals(Ljava/lang/Object;)Z

    .line 163
    .line 164
    .line 165
    move-result v0

    .line 166
    if-eqz v0, :cond_6

    .line 167
    .line 168
    const-wide/16 v2, -0x1

    .line 169
    .line 170
    goto :goto_1

    .line 171
    :cond_6
    invoke-virtual {p1}, Lj$/time/Duration;->getSeconds()J

    .line 172
    .line 173
    .line 174
    move-result-wide v2

    .line 175
    :goto_1
    iget-object p1, p0, Lfbh;->t:Laawz;

    .line 176
    .line 177
    invoke-virtual {p2}, Laawz;->O()V

    .line 178
    .line 179
    .line 180
    iget-object v0, p2, Laawz;->b:Laaxe;

    .line 181
    .line 182
    check-cast v0, Lxpf;

    .line 183
    .line 184
    iget v4, v0, Lxpf;->b:I

    .line 185
    .line 186
    or-int/lit16 v4, v4, 0x80

    .line 187
    .line 188
    iput v4, v0, Lxpf;->b:I

    .line 189
    .line 190
    iput-wide v2, v0, Lxpf;->h:J

    .line 191
    .line 192
    invoke-virtual {p1}, Laawz;->O()V

    .line 193
    .line 194
    .line 195
    iget-object v0, p1, Laawz;->b:Laaxe;

    .line 196
    .line 197
    check-cast v0, Lxqz;

    .line 198
    .line 199
    invoke-virtual {p2}, Laawz;->J()Laaxe;

    .line 200
    .line 201
    .line 202
    move-result-object p2

    .line 203
    check-cast p2, Lxpf;

    .line 204
    .line 205
    sget-object v2, Lxqz;->a:Lxqz;

    .line 206
    .line 207
    invoke-static {p2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 208
    .line 209
    .line 210
    iput-object p2, v0, Lxqz;->H:Lxpf;

    .line 211
    .line 212
    iget p2, v0, Lxqz;->c:I

    .line 213
    .line 214
    or-int/2addr p2, v5

    .line 215
    iput p2, v0, Lxqz;->c:I

    .line 216
    .line 217
    const/16 p2, 0x36

    .line 218
    .line 219
    invoke-virtual {p0, p1, p2}, Lfbh;->o(Laawz;I)V

    .line 220
    .line 221
    .line 222
    return v1

    .line 223
    :cond_7
    sget-object v0, Lmzm;->c:Lmzm;

    .line 224
    .line 225
    if-ne v0, p1, :cond_8

    .line 226
    .line 227
    iget-object p0, p0, Lfbi;->g:Lfbh;

    .line 228
    .line 229
    aget-object p1, p2, v6

    .line 230
    .line 231
    check-cast p1, Lmzp;

    .line 232
    .line 233
    sget-object p2, Lxtm;->a:Lxtm;

    .line 234
    .line 235
    invoke-virtual {p2}, Laaxe;->n()Laawz;

    .line 236
    .line 237
    .line 238
    move-result-object p2

    .line 239
    invoke-static {p1}, Lfbh;->c(Lmzp;)Lxph;

    .line 240
    .line 241
    .line 242
    move-result-object p1

    .line 243
    invoke-virtual {p2}, Laawz;->O()V

    .line 244
    .line 245
    .line 246
    iget-object v0, p2, Laawz;->b:Laaxe;

    .line 247
    .line 248
    check-cast v0, Lxtm;

    .line 249
    .line 250
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 251
    .line 252
    .line 253
    iput-object p1, v0, Lxtm;->c:Lxph;

    .line 254
    .line 255
    iget p1, v0, Lxtm;->b:I

    .line 256
    .line 257
    or-int/2addr p1, v1

    .line 258
    iput p1, v0, Lxtm;->b:I

    .line 259
    .line 260
    iget-object p1, p0, Lfbh;->t:Laawz;

    .line 261
    .line 262
    invoke-virtual {p1}, Laawz;->O()V

    .line 263
    .line 264
    .line 265
    iget-object v0, p1, Laawz;->b:Laaxe;

    .line 266
    .line 267
    check-cast v0, Lxqz;

    .line 268
    .line 269
    invoke-virtual {p2}, Laawz;->J()Laaxe;

    .line 270
    .line 271
    .line 272
    move-result-object p2

    .line 273
    check-cast p2, Lxtm;

    .line 274
    .line 275
    sget-object v2, Lxqz;->a:Lxqz;

    .line 276
    .line 277
    invoke-static {p2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 278
    .line 279
    .line 280
    iput-object p2, v0, Lxqz;->I:Lxtm;

    .line 281
    .line 282
    iget p2, v0, Lxqz;->c:I

    .line 283
    .line 284
    or-int/lit8 p2, p2, 0x8

    .line 285
    .line 286
    iput p2, v0, Lxqz;->c:I

    .line 287
    .line 288
    const/16 p2, 0x38

    .line 289
    .line 290
    invoke-virtual {p0, p1, p2}, Lfbh;->o(Laawz;I)V

    .line 291
    .line 292
    .line 293
    return v1

    .line 294
    :cond_8
    sget-object v0, Lojk;->b:Lojk;

    .line 295
    .line 296
    if-ne v0, p1, :cond_c

    .line 297
    .line 298
    iget-object p0, p0, Lfbi;->g:Lfbh;

    .line 299
    .line 300
    aget-object p1, p2, v6

    .line 301
    .line 302
    check-cast p1, Lojj;

    .line 303
    .line 304
    if-eqz p1, :cond_2a

    .line 305
    .line 306
    iget-object p2, p1, Lojj;->b:[Lqey;

    .line 307
    .line 308
    if-eqz p2, :cond_2a

    .line 309
    .line 310
    array-length v0, p2

    .line 311
    if-eqz v0, :cond_2a

    .line 312
    .line 313
    aget-object p2, p2, v6

    .line 314
    .line 315
    if-eqz p2, :cond_2a

    .line 316
    .line 317
    iget-object v0, p2, Lqey;->e:Ljava/lang/Object;

    .line 318
    .line 319
    if-eqz v0, :cond_2a

    .line 320
    .line 321
    iget-object p1, p1, Lojj;->c:Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;

    .line 322
    .line 323
    if-eqz p1, :cond_2a

    .line 324
    .line 325
    iget p2, p2, Lqey;->c:I

    .line 326
    .line 327
    const/16 v2, -0x274a

    .line 328
    .line 329
    if-ne p2, v2, :cond_2a

    .line 330
    .line 331
    const-class p2, Lcom/google/android/apps/inputmethod/libs/expression/extension/IEmojiOrGifExtension;

    .line 332
    .line 333
    if-eq v0, p2, :cond_9

    .line 334
    .line 335
    invoke-virtual {p2}, Ljava/lang/Class;->getName()Ljava/lang/String;

    .line 336
    .line 337
    .line 338
    move-result-object p2

    .line 339
    invoke-virtual {p2, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 340
    .line 341
    .line 342
    move-result p2

    .line 343
    if-eqz p2, :cond_2a

    .line 344
    .line 345
    :cond_9
    sget-object p2, Lqdz;->b:Lqdz;

    .line 346
    .line 347
    invoke-virtual {p1, p2}, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->a(Lqdz;)Lcom/google/android/libraries/inputmethod/metadata/ActionDef;

    .line 348
    .line 349
    .line 350
    move-result-object v0

    .line 351
    if-eqz v0, :cond_a

    .line 352
    .line 353
    iget v0, p1, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->d:I

    .line 354
    .line 355
    const v2, 0x7f0b0aac

    .line 356
    .line 357
    .line 358
    if-ne v0, v2, :cond_a

    .line 359
    .line 360
    iget-object p1, p0, Lfbh;->t:Laawz;

    .line 361
    .line 362
    const/16 p2, 0x81

    .line 363
    .line 364
    invoke-virtual {p0, p1, p2}, Lfbh;->o(Laawz;I)V

    .line 365
    .line 366
    .line 367
    return v1

    .line 368
    :cond_a
    sget-object v0, Lqdz;->a:Lqdz;

    .line 369
    .line 370
    invoke-virtual {p1, v0}, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->a(Lqdz;)Lcom/google/android/libraries/inputmethod/metadata/ActionDef;

    .line 371
    .line 372
    .line 373
    move-result-object v0

    .line 374
    if-eqz v0, :cond_b

    .line 375
    .line 376
    iget v0, p1, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->d:I

    .line 377
    .line 378
    const v2, 0x7f0b2456

    .line 379
    .line 380
    .line 381
    if-ne v0, v2, :cond_b

    .line 382
    .line 383
    iget-object p1, p0, Lfbh;->t:Laawz;

    .line 384
    .line 385
    const/16 p2, 0x82

    .line 386
    .line 387
    invoke-virtual {p0, p1, p2}, Lfbh;->o(Laawz;I)V

    .line 388
    .line 389
    .line 390
    return v1

    .line 391
    :cond_b
    invoke-virtual {p1, p2}, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->a(Lqdz;)Lcom/google/android/libraries/inputmethod/metadata/ActionDef;

    .line 392
    .line 393
    .line 394
    move-result-object p2

    .line 395
    if-eqz p2, :cond_2a

    .line 396
    .line 397
    iget p1, p1, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->d:I

    .line 398
    .line 399
    const p2, 0x7f0b0fd3

    .line 400
    .line 401
    .line 402
    if-ne p1, p2, :cond_2a

    .line 403
    .line 404
    iget-object p1, p0, Lfbh;->t:Laawz;

    .line 405
    .line 406
    const/16 p2, 0x83

    .line 407
    .line 408
    invoke-virtual {p0, p1, p2}, Lfbh;->o(Laawz;I)V

    .line 409
    .line 410
    .line 411
    return v1

    .line 412
    :cond_c
    sget-object v0, Lpee;->f:Lpee;

    .line 413
    .line 414
    if-ne v0, p1, :cond_d

    .line 415
    .line 416
    iget-object p0, p0, Lfbi;->g:Lfbh;

    .line 417
    .line 418
    aget-object p1, p2, v6

    .line 419
    .line 420
    check-cast p1, Ljava/lang/CharSequence;

    .line 421
    .line 422
    if-eqz p1, :cond_2a

    .line 423
    .line 424
    iget-object p1, p0, Lfbh;->j:Ljava/lang/String;

    .line 425
    .line 426
    invoke-static {p1}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 427
    .line 428
    .line 429
    move-result p1

    .line 430
    if-nez p1, :cond_2a

    .line 431
    .line 432
    iget-object p0, p0, Lfbh;->h:Lqzm;

    .line 433
    .line 434
    const-string p1, "text_committed_before_daily_ping"

    .line 435
    .line 436
    invoke-virtual {p0, p1, v1}, Lcgm;->f(Ljava/lang/String;Z)V

    .line 437
    .line 438
    .line 439
    return v1

    .line 440
    :cond_d
    sget-object v0, Lqir;->h:Lqir;

    .line 441
    .line 442
    if-ne v0, p1, :cond_f

    .line 443
    .line 444
    iget-object p0, p0, Lfbi;->g:Lfbh;

    .line 445
    .line 446
    const-string p1, "LatinMetricsProcessor.processPeriodicTaskServiceRun"

    .line 447
    .line 448
    invoke-static {p1}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 449
    .line 450
    .line 451
    :try_start_0
    iget-object p1, p0, Lfbh;->i:Lgsq;

    .line 452
    .line 453
    sget-object p2, Lrjb;->b:Lqpc;

    .line 454
    .line 455
    invoke-static {p2}, Lqpg;->f(Lqpc;)Z

    .line 456
    .line 457
    .line 458
    move-result p2

    .line 459
    if-eqz p2, :cond_e

    .line 460
    .line 461
    invoke-static {v6}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 462
    .line 463
    .line 464
    move-result-object p1

    .line 465
    sget-object p2, Lorm;->a:Lxhg;

    .line 466
    .line 467
    new-instance p2, Lybx;

    .line 468
    .line 469
    invoke-direct {p2, p1}, Lybx;-><init>(Ljava/lang/Object;)V

    .line 470
    .line 471
    .line 472
    invoke-static {p2}, Lorm;->i(Lycb;)Lorm;

    .line 473
    .line 474
    .line 475
    move-result-object p1

    .line 476
    goto :goto_2

    .line 477
    :cond_e
    iget-object p1, p1, Lgsq;->b:Lrif;

    .line 478
    .line 479
    new-instance p2, Ljava/lang/StringBuilder;

    .line 480
    .line 481
    invoke-direct {p2}, Ljava/lang/StringBuilder;-><init>()V

    .line 482
    .line 483
    .line 484
    new-instance v0, Ljava/util/ArrayList;

    .line 485
    .line 486
    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    .line 487
    .line 488
    .line 489
    const-string v2, "SELECT COUNT(DISTINCT emoji) FROM emoji_shares"

    .line 490
    .line 491
    invoke-virtual {p2, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 492
    .line 493
    .line 494
    invoke-static {p2, v0}, Lwcs;->x(Ljava/lang/StringBuilder;Ljava/util/ArrayList;)Luci;

    .line 495
    .line 496
    .line 497
    move-result-object p2

    .line 498
    new-instance v0, Lgsp;

    .line 499
    .line 500
    invoke-direct {v0, v6}, Lgsp;-><init>(I)V

    .line 501
    .line 502
    .line 503
    iget-object v2, p1, Lrif;->b:Lycf;

    .line 504
    .line 505
    invoke-virtual {p1, p2, v0, v2}, Lrif;->b(Luci;Lorf;Ljava/util/concurrent/Executor;)Lorm;

    .line 506
    .line 507
    .line 508
    move-result-object p1

    .line 509
    :goto_2
    new-instance p2, Lorv;

    .line 510
    .line 511
    invoke-direct {p2}, Lorv;-><init>()V

    .line 512
    .line 513
    .line 514
    new-instance v0, Lfbg;

    .line 515
    .line 516
    invoke-direct {v0, p0, v6}, Lfbg;-><init>(Ljava/lang/Object;I)V

    .line 517
    .line 518
    .line 519
    invoke-virtual {p2, v0}, Lorv;->d(Ljava/util/function/Consumer;)V

    .line 520
    .line 521
    .line 522
    new-instance v0, Lfbg;

    .line 523
    .line 524
    invoke-direct {v0, p0, v5}, Lfbg;-><init>(Ljava/lang/Object;I)V

    .line 525
    .line 526
    .line 527
    invoke-virtual {p2, v0}, Lorv;->c(Ljava/util/function/Consumer;)V

    .line 528
    .line 529
    .line 530
    sget-object p0, Lyav;->a:Lyav;

    .line 531
    .line 532
    iput-object p0, p2, Lorv;->a:Ljava/util/concurrent/Executor;

    .line 533
    .line 534
    invoke-virtual {p2}, Lorv;->a()Lorh;

    .line 535
    .line 536
    .line 537
    move-result-object p0

    .line 538
    invoke-virtual {p1, p0}, Lorm;->E(Lorh;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 539
    .line 540
    .line 541
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 542
    .line 543
    .line 544
    return v1

    .line 545
    :catchall_0
    move-exception p0

    .line 546
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 547
    .line 548
    .line 549
    throw p0

    .line 550
    :cond_f
    sget-object v0, Lqit;->b:Lqit;

    .line 551
    .line 552
    const-string v7, "the 0th argument is null!"

    .line 553
    .line 554
    const-string v8, "doProcessMetrics"

    .line 555
    .line 556
    const-string v9, "com/google/android/apps/inputmethod/latin/metrics/LatinMetricsProcessorHelper"

    .line 557
    .line 558
    const-string v10, "LatinMetricsProcessorHelper.java"

    .line 559
    .line 560
    if-ne v0, p1, :cond_11

    .line 561
    .line 562
    aget-object p1, p2, v6

    .line 563
    .line 564
    if-nez p1, :cond_10

    .line 565
    .line 566
    sget-object p0, Lfbi;->f:Lxhg;

    .line 567
    .line 568
    sget-object p1, Lood;->a:Lood;

    .line 569
    .line 570
    invoke-virtual {p0, p1}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 571
    .line 572
    .line 573
    move-result-object p0

    .line 574
    const/16 p1, 0x35

    .line 575
    .line 576
    invoke-interface {p0, v9, v8, p1, v10}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 577
    .line 578
    .line 579
    move-result-object p0

    .line 580
    check-cast p0, Lxhd;

    .line 581
    .line 582
    invoke-interface {p0, v7}, Lxhd;->t(Ljava/lang/String;)V

    .line 583
    .line 584
    .line 585
    goto/16 :goto_6

    .line 586
    .line 587
    :cond_10
    iget-object p0, p0, Lfbi;->g:Lfbh;

    .line 588
    .line 589
    check-cast p1, Ljava/lang/Number;

    .line 590
    .line 591
    invoke-virtual {p1}, Ljava/lang/Number;->intValue()I

    .line 592
    .line 593
    .line 594
    move-result p1

    .line 595
    if-ltz p1, :cond_2a

    .line 596
    .line 597
    iput-boolean v1, p0, Lfbh;->m:Z

    .line 598
    .line 599
    return v1

    .line 600
    :cond_11
    sget-object v0, Lqit;->c:Lqit;

    .line 601
    .line 602
    if-ne v0, p1, :cond_12

    .line 603
    .line 604
    iget-object p0, p0, Lfbi;->g:Lfbh;

    .line 605
    .line 606
    iput-boolean v6, p0, Lfbh;->m:Z

    .line 607
    .line 608
    return v1

    .line 609
    :cond_12
    sget-object v0, Lqit;->p:Lqit;

    .line 610
    .line 611
    if-ne v0, p1, :cond_15

    .line 612
    .line 613
    iget-object p0, p0, Lfbi;->g:Lfbh;

    .line 614
    .line 615
    aget-object p1, p2, v6

    .line 616
    .line 617
    check-cast p1, Ljava/lang/String;

    .line 618
    .line 619
    iput-boolean v6, p0, Lfbh;->r:Z

    .line 620
    .line 621
    iput-boolean v6, p0, Lfbh;->s:Z

    .line 622
    .line 623
    invoke-static {p1}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 624
    .line 625
    .line 626
    move-result p2

    .line 627
    if-nez p2, :cond_2a

    .line 628
    .line 629
    sget-object p2, Lfbh;->b:Lwze;

    .line 630
    .line 631
    invoke-virtual {p2, p1}, Lwze;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 632
    .line 633
    .line 634
    move-result-object p2

    .line 635
    check-cast p2, Lxuz;

    .line 636
    .line 637
    if-nez p2, :cond_13

    .line 638
    .line 639
    sget-object p2, Lxuz;->a:Lxuz;

    .line 640
    .line 641
    :cond_13
    sget-object v0, Lxuz;->a:Lxuz;

    .line 642
    .line 643
    if-eq p2, v0, :cond_2a

    .line 644
    .line 645
    iget-object v2, p0, Lfbh;->n:Lxuz;

    .line 646
    .line 647
    if-eq v2, v0, :cond_14

    .line 648
    .line 649
    if-eq p2, v2, :cond_14

    .line 650
    .line 651
    const-string v0, ""

    .line 652
    .line 653
    invoke-virtual {p0, v0}, Lfbh;->j(Ljava/lang/String;)V

    .line 654
    .line 655
    .line 656
    goto :goto_3

    .line 657
    :cond_14
    if-eq v2, p2, :cond_2a

    .line 658
    .line 659
    :goto_3
    iput-object p2, p0, Lfbh;->n:Lxuz;

    .line 660
    .line 661
    sget-object p2, Lfbh;->d:Lwze;

    .line 662
    .line 663
    invoke-virtual {p2, p1}, Lwze;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 664
    .line 665
    .line 666
    move-result-object p1

    .line 667
    check-cast p1, Ljava/lang/String;

    .line 668
    .line 669
    iput-object p1, p0, Lfbh;->q:Ljava/lang/String;

    .line 670
    .line 671
    return v1

    .line 672
    :cond_15
    sget-object v0, Lqit;->s:Lqit;

    .line 673
    .line 674
    if-ne v0, p1, :cond_16

    .line 675
    .line 676
    iget-object p0, p0, Lfbi;->g:Lfbh;

    .line 677
    .line 678
    aget-object p1, p2, v6

    .line 679
    .line 680
    check-cast p1, Ljava/lang/String;

    .line 681
    .line 682
    invoke-virtual {p0, p1}, Lfbh;->j(Ljava/lang/String;)V

    .line 683
    .line 684
    .line 685
    return v1

    .line 686
    :cond_16
    sget-object v0, Lqit;->u:Lqit;

    .line 687
    .line 688
    if-ne v0, p1, :cond_17

    .line 689
    .line 690
    iget-object p0, p0, Lfbi;->g:Lfbh;

    .line 691
    .line 692
    iput-boolean v1, p0, Lfbh;->r:Z

    .line 693
    .line 694
    return v1

    .line 695
    :cond_17
    sget-object v0, Lqit;->r:Lqit;

    .line 696
    .line 697
    const-string v11, ".Done"

    .line 698
    .line 699
    if-ne v0, p1, :cond_18

    .line 700
    .line 701
    iget-object p0, p0, Lfbi;->g:Lfbh;

    .line 702
    .line 703
    aget-object p1, p2, v6

    .line 704
    .line 705
    check-cast p1, Ljava/lang/String;

    .line 706
    .line 707
    invoke-static {p1}, Lfbh;->d(Ljava/lang/String;)Lxuy;

    .line 708
    .line 709
    .line 710
    move-result-object p1

    .line 711
    sget-object p2, Lxuy;->a:Lxuy;

    .line 712
    .line 713
    if-eq p1, p2, :cond_2a

    .line 714
    .line 715
    iput-object p1, p0, Lfbh;->p:Lxuy;

    .line 716
    .line 717
    iget-object p2, p0, Lfbh;->q:Ljava/lang/String;

    .line 718
    .line 719
    invoke-static {p2}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 720
    .line 721
    .line 722
    move-result p2

    .line 723
    if-nez p2, :cond_2a

    .line 724
    .line 725
    iget-object p2, p0, Lfbh;->f:Lqhs;

    .line 726
    .line 727
    iget-object p0, p0, Lfbh;->q:Ljava/lang/String;

    .line 728
    .line 729
    invoke-static {p0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 730
    .line 731
    .line 732
    move-result-object p0

    .line 733
    iget p1, p1, Lxuy;->f:I

    .line 734
    .line 735
    invoke-virtual {p0, v11}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 736
    .line 737
    .line 738
    move-result-object p0

    .line 739
    invoke-interface {p2, p0, p1}, Lqhs;->d(Ljava/lang/String;I)V

    .line 740
    .line 741
    .line 742
    return v1

    .line 743
    :cond_18
    sget-object v0, Lqit;->q:Lqit;

    .line 744
    .line 745
    if-ne v0, p1, :cond_1b

    .line 746
    .line 747
    iget-object p0, p0, Lfbi;->g:Lfbh;

    .line 748
    .line 749
    aget-object p1, p2, v6

    .line 750
    .line 751
    check-cast p1, Ljava/lang/String;

    .line 752
    .line 753
    iput-boolean v6, p0, Lfbh;->r:Z

    .line 754
    .line 755
    iput-boolean v6, p0, Lfbh;->s:Z

    .line 756
    .line 757
    invoke-static {p1}, Lfbh;->d(Ljava/lang/String;)Lxuy;

    .line 758
    .line 759
    .line 760
    move-result-object p1

    .line 761
    sget-object p2, Lxuy;->a:Lxuy;

    .line 762
    .line 763
    if-eq p1, p2, :cond_2a

    .line 764
    .line 765
    iget-object v0, p0, Lfbh;->q:Ljava/lang/String;

    .line 766
    .line 767
    invoke-static {v0}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 768
    .line 769
    .line 770
    move-result v0

    .line 771
    iget-object v2, p0, Lfbh;->o:Lxuy;

    .line 772
    .line 773
    if-ne v2, p2, :cond_19

    .line 774
    .line 775
    iput-object p1, p0, Lfbh;->o:Lxuy;

    .line 776
    .line 777
    if-nez v0, :cond_2a

    .line 778
    .line 779
    sget-object p2, Lfbh;->c:Lwze;

    .line 780
    .line 781
    iget-object v0, p0, Lfbh;->n:Lxuz;

    .line 782
    .line 783
    invoke-virtual {p2, v0}, Lwze;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 784
    .line 785
    .line 786
    move-result-object p2

    .line 787
    check-cast p2, [Lxuy;

    .line 788
    .line 789
    if-eqz p2, :cond_1a

    .line 790
    .line 791
    :goto_4
    array-length v0, p2

    .line 792
    if-ge v6, v0, :cond_1a

    .line 793
    .line 794
    aget-object v0, p2, v6

    .line 795
    .line 796
    iget-object v2, p0, Lfbh;->o:Lxuy;

    .line 797
    .line 798
    if-eq v0, v2, :cond_1a

    .line 799
    .line 800
    iget-object v2, p0, Lfbh;->f:Lqhs;

    .line 801
    .line 802
    iget-object v3, p0, Lfbh;->q:Ljava/lang/String;

    .line 803
    .line 804
    invoke-static {v3}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 805
    .line 806
    .line 807
    move-result-object v3

    .line 808
    iget v0, v0, Lxuy;->f:I

    .line 809
    .line 810
    invoke-virtual {v3, v11}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 811
    .line 812
    .line 813
    move-result-object v3

    .line 814
    invoke-interface {v2, v3, v0}, Lqhs;->d(Ljava/lang/String;I)V

    .line 815
    .line 816
    .line 817
    add-int/lit8 v6, v6, 0x1

    .line 818
    .line 819
    goto :goto_4

    .line 820
    :cond_19
    if-nez v0, :cond_2a

    .line 821
    .line 822
    :cond_1a
    iget-object p2, p0, Lfbh;->f:Lqhs;

    .line 823
    .line 824
    iget-object p0, p0, Lfbh;->q:Ljava/lang/String;

    .line 825
    .line 826
    invoke-static {p0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 827
    .line 828
    .line 829
    move-result-object p0

    .line 830
    iget p1, p1, Lxuy;->f:I

    .line 831
    .line 832
    const-string v0, ".Shown"

    .line 833
    .line 834
    invoke-virtual {p0, v0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 835
    .line 836
    .line 837
    move-result-object p0

    .line 838
    invoke-interface {p2, p0, p1}, Lqhs;->d(Ljava/lang/String;I)V

    .line 839
    .line 840
    .line 841
    return v1

    .line 842
    :cond_1b
    sget-object v0, Lqit;->v:Lqit;

    .line 843
    .line 844
    if-ne v0, p1, :cond_1c

    .line 845
    .line 846
    iget-object p0, p0, Lfbi;->g:Lfbh;

    .line 847
    .line 848
    iput-boolean v1, p0, Lfbh;->s:Z

    .line 849
    .line 850
    return v1

    .line 851
    :cond_1c
    sget-object v0, Lqit;->e:Lqit;

    .line 852
    .line 853
    if-ne v0, p1, :cond_1e

    .line 854
    .line 855
    iget-object p0, p0, Lfbi;->g:Lfbh;

    .line 856
    .line 857
    aget-object p1, p2, v6

    .line 858
    .line 859
    check-cast p1, Ljava/lang/String;

    .line 860
    .line 861
    if-eqz p1, :cond_2a

    .line 862
    .line 863
    iget-boolean p2, p0, Lfbh;->l:Z

    .line 864
    .line 865
    if-nez p2, :cond_1d

    .line 866
    .line 867
    iget-boolean p2, p0, Lfbh;->m:Z

    .line 868
    .line 869
    if-eqz p2, :cond_2a

    .line 870
    .line 871
    :cond_1d
    iget-object p2, p0, Lfbh;->k:Ljava/util/Map;

    .line 872
    .line 873
    sget-object v0, Lxuw;->b:Lxuw;

    .line 874
    .line 875
    invoke-static {p2, p1, v0}, Lj$/util/Map$-EL;->getOrDefault(Ljava/util/Map;Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 876
    .line 877
    .line 878
    move-result-object p1

    .line 879
    check-cast p1, Lxuw;

    .line 880
    .line 881
    sget-object p2, Lxux;->a:Lxux;

    .line 882
    .line 883
    invoke-virtual {p2}, Laaxe;->n()Laawz;

    .line 884
    .line 885
    .line 886
    move-result-object p2

    .line 887
    invoke-virtual {p2}, Laawz;->O()V

    .line 888
    .line 889
    .line 890
    iget-object v0, p2, Laawz;->b:Laaxe;

    .line 891
    .line 892
    check-cast v0, Lxux;

    .line 893
    .line 894
    iget p1, p1, Lxuw;->s:I

    .line 895
    .line 896
    iput p1, v0, Lxux;->d:I

    .line 897
    .line 898
    iget p1, v0, Lxux;->b:I

    .line 899
    .line 900
    or-int/2addr p1, v5

    .line 901
    iput p1, v0, Lxux;->b:I

    .line 902
    .line 903
    iget-object p1, p0, Lfbh;->t:Laawz;

    .line 904
    .line 905
    invoke-virtual {p1}, Laawz;->O()V

    .line 906
    .line 907
    .line 908
    iget-object v0, p1, Laawz;->b:Laaxe;

    .line 909
    .line 910
    check-cast v0, Lxqz;

    .line 911
    .line 912
    invoke-virtual {p2}, Laawz;->J()Laaxe;

    .line 913
    .line 914
    .line 915
    move-result-object p2

    .line 916
    check-cast p2, Lxux;

    .line 917
    .line 918
    sget-object v2, Lxqz;->a:Lxqz;

    .line 919
    .line 920
    invoke-static {p2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 921
    .line 922
    .line 923
    iput-object p2, v0, Lxqz;->bp:Lxux;

    .line 924
    .line 925
    iget p2, v0, Lxqz;->g:I

    .line 926
    .line 927
    or-int/2addr p2, v5

    .line 928
    iput p2, v0, Lxqz;->g:I

    .line 929
    .line 930
    const/16 p2, 0x1e6

    .line 931
    .line 932
    invoke-virtual {p0, p1, p2}, Lfbh;->o(Laawz;I)V

    .line 933
    .line 934
    .line 935
    return v1

    .line 936
    :cond_1e
    sget-object v0, Lrec;->a:Lrec;

    .line 937
    .line 938
    if-ne v0, p1, :cond_26

    .line 939
    .line 940
    aget-object p1, p2, v6

    .line 941
    .line 942
    if-nez p1, :cond_1f

    .line 943
    .line 944
    sget-object p0, Lfbi;->f:Lxhg;

    .line 945
    .line 946
    sget-object p1, Lood;->a:Lood;

    .line 947
    .line 948
    invoke-virtual {p0, p1}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 949
    .line 950
    .line 951
    move-result-object p0

    .line 952
    const/16 p1, 0x54

    .line 953
    .line 954
    invoke-interface {p0, v9, v8, p1, v10}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 955
    .line 956
    .line 957
    move-result-object p0

    .line 958
    check-cast p0, Lxhd;

    .line 959
    .line 960
    invoke-interface {p0, v7}, Lxhd;->t(Ljava/lang/String;)V

    .line 961
    .line 962
    .line 963
    goto/16 :goto_6

    .line 964
    .line 965
    :cond_1f
    iget-object p0, p0, Lfbi;->g:Lfbh;

    .line 966
    .line 967
    check-cast p1, Ljava/lang/Number;

    .line 968
    .line 969
    invoke-virtual {p1}, Ljava/lang/Number;->intValue()I

    .line 970
    .line 971
    .line 972
    move-result p1

    .line 973
    aget-object p2, p2, v1

    .line 974
    .line 975
    check-cast p2, Lreb;

    .line 976
    .line 977
    sget-object p2, Lxuc;->a:Lxuc;

    .line 978
    .line 979
    invoke-virtual {p2}, Laaxe;->n()Laawz;

    .line 980
    .line 981
    .line 982
    move-result-object p2

    .line 983
    if-eq p1, v1, :cond_23

    .line 984
    .line 985
    if-eq p1, v5, :cond_22

    .line 986
    .line 987
    if-eq p1, v3, :cond_21

    .line 988
    .line 989
    if-eq p1, v4, :cond_24

    .line 990
    .line 991
    if-eq p1, v2, :cond_20

    .line 992
    .line 993
    sget-object v0, Lfbh;->a:Lxhg;

    .line 994
    .line 995
    invoke-virtual {v0}, Lxgw;->c()Lxhu;

    .line 996
    .line 997
    .line 998
    move-result-object v0

    .line 999
    check-cast v0, Lxhd;

    .line 1000
    .line 1001
    const/16 v2, 0x40d

    .line 1002
    .line 1003
    const-string v3, "LatinMetricsProcessor.java"

    .line 1004
    .line 1005
    const-string v7, "com/google/android/apps/inputmethod/latin/metrics/LatinMetricsProcessor"

    .line 1006
    .line 1007
    const-string v8, "getRateUsEvent"

    .line 1008
    .line 1009
    invoke-interface {v0, v7, v8, v2, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 1010
    .line 1011
    .line 1012
    move-result-object v0

    .line 1013
    check-cast v0, Lxhd;

    .line 1014
    .line 1015
    const-string v2, "setRateUsEvent() : Unknown event %d."

    .line 1016
    .line 1017
    invoke-interface {v0, v2, p1}, Lxhd;->u(Ljava/lang/String;I)V

    .line 1018
    .line 1019
    .line 1020
    move v2, v6

    .line 1021
    goto :goto_5

    .line 1022
    :cond_20
    const/4 v2, 0x6

    .line 1023
    goto :goto_5

    .line 1024
    :cond_21
    move v2, v4

    .line 1025
    goto :goto_5

    .line 1026
    :cond_22
    move v2, v3

    .line 1027
    goto :goto_5

    .line 1028
    :cond_23
    move v2, v5

    .line 1029
    :cond_24
    :goto_5
    if-eqz v2, :cond_25

    .line 1030
    .line 1031
    invoke-virtual {p2}, Laawz;->O()V

    .line 1032
    .line 1033
    .line 1034
    iget-object p1, p2, Laawz;->b:Laaxe;

    .line 1035
    .line 1036
    check-cast p1, Lxuc;

    .line 1037
    .line 1038
    add-int/lit8 v2, v2, -0x1

    .line 1039
    .line 1040
    iput v2, p1, Lxuc;->d:I

    .line 1041
    .line 1042
    iget v0, p1, Lxuc;->b:I

    .line 1043
    .line 1044
    or-int/2addr v0, v5

    .line 1045
    iput v0, p1, Lxuc;->b:I

    .line 1046
    .line 1047
    :cond_25
    invoke-virtual {p2}, Laawz;->O()V

    .line 1048
    .line 1049
    .line 1050
    iget-object p1, p2, Laawz;->b:Laaxe;

    .line 1051
    .line 1052
    check-cast p1, Lxuc;

    .line 1053
    .line 1054
    iput v1, p1, Lxuc;->c:I

    .line 1055
    .line 1056
    iget v0, p1, Lxuc;->b:I

    .line 1057
    .line 1058
    or-int/2addr v0, v1

    .line 1059
    iput v0, p1, Lxuc;->b:I

    .line 1060
    .line 1061
    iget-object p1, p0, Lfbh;->t:Laawz;

    .line 1062
    .line 1063
    invoke-virtual {p2}, Laawz;->O()V

    .line 1064
    .line 1065
    .line 1066
    iget-object v0, p2, Laawz;->b:Laaxe;

    .line 1067
    .line 1068
    check-cast v0, Lxuc;

    .line 1069
    .line 1070
    iget v2, v0, Lxuc;->b:I

    .line 1071
    .line 1072
    or-int/2addr v2, v4

    .line 1073
    iput v2, v0, Lxuc;->b:I

    .line 1074
    .line 1075
    iput v6, v0, Lxuc;->e:I

    .line 1076
    .line 1077
    invoke-virtual {p2}, Laawz;->O()V

    .line 1078
    .line 1079
    .line 1080
    iget-object v0, p2, Laawz;->b:Laaxe;

    .line 1081
    .line 1082
    check-cast v0, Lxuc;

    .line 1083
    .line 1084
    iget v2, v0, Lxuc;->b:I

    .line 1085
    .line 1086
    or-int/lit8 v2, v2, 0x8

    .line 1087
    .line 1088
    iput v2, v0, Lxuc;->b:I

    .line 1089
    .line 1090
    iput v6, v0, Lxuc;->f:I

    .line 1091
    .line 1092
    invoke-virtual {p1}, Laawz;->O()V

    .line 1093
    .line 1094
    .line 1095
    iget-object v0, p1, Laawz;->b:Laaxe;

    .line 1096
    .line 1097
    check-cast v0, Lxqz;

    .line 1098
    .line 1099
    invoke-virtual {p2}, Laawz;->J()Laaxe;

    .line 1100
    .line 1101
    .line 1102
    move-result-object p2

    .line 1103
    check-cast p2, Lxuc;

    .line 1104
    .line 1105
    sget-object v2, Lxqz;->a:Lxqz;

    .line 1106
    .line 1107
    invoke-static {p2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 1108
    .line 1109
    .line 1110
    iput-object p2, v0, Lxqz;->ac:Lxuc;

    .line 1111
    .line 1112
    iget p2, v0, Lxqz;->d:I

    .line 1113
    .line 1114
    or-int/lit16 p2, p2, 0x1000

    .line 1115
    .line 1116
    iput p2, v0, Lxqz;->d:I

    .line 1117
    .line 1118
    const/16 p2, 0x94

    .line 1119
    .line 1120
    invoke-virtual {p0, p1, p2}, Lfbh;->o(Laawz;I)V

    .line 1121
    .line 1122
    .line 1123
    goto :goto_7

    .line 1124
    :cond_26
    sget-object p2, Lrgz;->d:Lrgz;

    .line 1125
    .line 1126
    if-ne p2, p1, :cond_27

    .line 1127
    .line 1128
    iget-object p0, p0, Lfbi;->g:Lfbh;

    .line 1129
    .line 1130
    iput-boolean v1, p0, Lfbh;->l:Z

    .line 1131
    .line 1132
    const/16 p1, 0x1e2

    .line 1133
    .line 1134
    invoke-virtual {p0, p1}, Lfbh;->p(I)V

    .line 1135
    .line 1136
    .line 1137
    goto :goto_7

    .line 1138
    :cond_27
    sget-object p2, Lrgz;->e:Lrgz;

    .line 1139
    .line 1140
    if-ne p2, p1, :cond_28

    .line 1141
    .line 1142
    iget-object p0, p0, Lfbi;->g:Lfbh;

    .line 1143
    .line 1144
    iput-boolean v6, p0, Lfbh;->l:Z

    .line 1145
    .line 1146
    const/16 p1, 0x1e3

    .line 1147
    .line 1148
    invoke-virtual {p0, p1}, Lfbh;->p(I)V

    .line 1149
    .line 1150
    .line 1151
    goto :goto_7

    .line 1152
    :cond_28
    sget-object p2, Lttr;->a:Lttr;

    .line 1153
    .line 1154
    if-ne p2, p1, :cond_29

    .line 1155
    .line 1156
    iget-object p0, p0, Lfbi;->g:Lfbh;

    .line 1157
    .line 1158
    invoke-virtual {p0}, Lfbh;->l()Z

    .line 1159
    .line 1160
    .line 1161
    move-result p1

    .line 1162
    if-eqz p1, :cond_2a

    .line 1163
    .line 1164
    iget-object p1, p0, Lfbh;->t:Laawz;

    .line 1165
    .line 1166
    const/16 p2, 0x11a

    .line 1167
    .line 1168
    invoke-virtual {p0, p1, p2}, Lfbh;->o(Laawz;I)V

    .line 1169
    .line 1170
    .line 1171
    goto :goto_7

    .line 1172
    :cond_29
    sget-object p0, Lfbi;->f:Lxhg;

    .line 1173
    .line 1174
    sget-object p2, Lood;->a:Lood;

    .line 1175
    .line 1176
    invoke-virtual {p0, p2}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 1177
    .line 1178
    .line 1179
    move-result-object p0

    .line 1180
    const/16 p2, 0x63

    .line 1181
    .line 1182
    invoke-interface {p0, v9, v8, p2, v10}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 1183
    .line 1184
    .line 1185
    move-result-object p0

    .line 1186
    check-cast p0, Lxhd;

    .line 1187
    .line 1188
    const-string p2, "unhandled metricsType: %s"

    .line 1189
    .line 1190
    invoke-interface {p0, p2, p1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 1191
    .line 1192
    .line 1193
    :goto_6
    move v1, v6

    .line 1194
    :cond_2a
    :goto_7
    return v1
.end method
