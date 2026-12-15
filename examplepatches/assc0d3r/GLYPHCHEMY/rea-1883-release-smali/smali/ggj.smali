.class public final Lggj;
.super Lqhj;
.source "PG"


# static fields
.field public static final a:[Lqic;

.field private static final f:Lxhg;


# instance fields
.field private final g:Lggi;


# direct methods
.method static constructor <clinit>()V
    .locals 3

    .line 1
    const/4 v0, 0x7

    .line 2
    new-array v0, v0, [Lqic;

    .line 3
    .line 4
    const/4 v1, 0x0

    .line 5
    sget-object v2, Lggk;->g:Lggk;

    .line 6
    .line 7
    aput-object v2, v0, v1

    .line 8
    .line 9
    const/4 v1, 0x1

    .line 10
    sget-object v2, Lggk;->f:Lggk;

    .line 11
    .line 12
    aput-object v2, v0, v1

    .line 13
    .line 14
    const/4 v1, 0x2

    .line 15
    sget-object v2, Lggk;->c:Lggk;

    .line 16
    .line 17
    aput-object v2, v0, v1

    .line 18
    .line 19
    const/4 v1, 0x3

    .line 20
    sget-object v2, Lggk;->b:Lggk;

    .line 21
    .line 22
    aput-object v2, v0, v1

    .line 23
    .line 24
    const/4 v1, 0x4

    .line 25
    sget-object v2, Lggk;->d:Lggk;

    .line 26
    .line 27
    aput-object v2, v0, v1

    .line 28
    .line 29
    const/4 v1, 0x5

    .line 30
    sget-object v2, Lggk;->a:Lggk;

    .line 31
    .line 32
    aput-object v2, v0, v1

    .line 33
    .line 34
    const/4 v1, 0x6

    .line 35
    sget-object v2, Lggk;->e:Lggk;

    .line 36
    .line 37
    aput-object v2, v0, v1

    .line 38
    .line 39
    sput-object v0, Lggj;->a:[Lqic;

    .line 40
    .line 41
    const-string v0, "com/google/android/apps/inputmethod/libs/deviceintelligence/impl/DeviceIntelligenceMetricsProcessorHelper"

    .line 42
    .line 43
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 44
    .line 45
    .line 46
    move-result-object v0

    .line 47
    sput-object v0, Lggj;->f:Lxhg;

    .line 48
    .line 49
    return-void
.end method

.method public constructor <init>(Lggi;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Lqhj;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lggj;->g:Lggi;

    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final a()[Lqic;
    .locals 0

    .line 1
    sget-object p0, Lggj;->a:[Lqic;

    .line 2
    .line 3
    return-object p0
.end method

.method protected final b(Lqic;[Ljava/lang/Object;)Z
    .locals 16

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v1, p1

    .line 4
    .line 5
    sget-object v2, Lggk;->g:Lggk;

    .line 6
    .line 7
    const/4 v3, 0x1

    .line 8
    const/4 v4, 0x0

    .line 9
    if-ne v2, v1, :cond_0

    .line 10
    .line 11
    iget-object v0, v0, Lggj;->g:Lggi;

    .line 12
    .line 13
    aget-object v1, p2, v4

    .line 14
    .line 15
    check-cast v1, Ljava/lang/String;

    .line 16
    .line 17
    invoke-virtual {v0, v1}, Lggi;->c(Ljava/lang/String;)V

    .line 18
    .line 19
    .line 20
    iget-object v1, v0, Lggi;->d:Laawz;

    .line 21
    .line 22
    const/16 v2, 0xf5

    .line 23
    .line 24
    invoke-virtual {v0, v1, v2}, Lggi;->j(Laawz;I)V

    .line 25
    .line 26
    .line 27
    return v3

    .line 28
    :cond_0
    sget-object v2, Lggk;->f:Lggk;

    .line 29
    .line 30
    if-ne v2, v1, :cond_1

    .line 31
    .line 32
    iget-object v0, v0, Lggj;->g:Lggi;

    .line 33
    .line 34
    aget-object v1, p2, v4

    .line 35
    .line 36
    check-cast v1, Ljava/lang/String;

    .line 37
    .line 38
    invoke-virtual {v0, v1}, Lggi;->c(Ljava/lang/String;)V

    .line 39
    .line 40
    .line 41
    iget-object v1, v0, Lggi;->d:Laawz;

    .line 42
    .line 43
    const/16 v2, 0xf4

    .line 44
    .line 45
    invoke-virtual {v0, v1, v2}, Lggi;->j(Laawz;I)V

    .line 46
    .line 47
    .line 48
    return v3

    .line 49
    :cond_1
    sget-object v2, Lggk;->c:Lggk;

    .line 50
    .line 51
    const-string v5, "doProcessMetrics"

    .line 52
    .line 53
    const-string v6, "com/google/android/apps/inputmethod/libs/deviceintelligence/impl/DeviceIntelligenceMetricsProcessorHelper"

    .line 54
    .line 55
    const/4 v7, 0x2

    .line 56
    const-string v8, "DeviceIntelligenceMetricsProcessorHelper.java"

    .line 57
    .line 58
    if-ne v2, v1, :cond_3

    .line 59
    .line 60
    const/4 v1, 0x3

    .line 61
    aget-object v1, p2, v1

    .line 62
    .line 63
    if-nez v1, :cond_2

    .line 64
    .line 65
    sget-object v0, Lggj;->f:Lxhg;

    .line 66
    .line 67
    sget-object v1, Lood;->a:Lood;

    .line 68
    .line 69
    invoke-virtual {v0, v1}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 70
    .line 71
    .line 72
    move-result-object v0

    .line 73
    const/16 v1, 0x24

    .line 74
    .line 75
    invoke-interface {v0, v6, v5, v1, v8}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 76
    .line 77
    .line 78
    move-result-object v0

    .line 79
    check-cast v0, Lxhd;

    .line 80
    .line 81
    const-string v1, "the 3th argument is null!"

    .line 82
    .line 83
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 84
    .line 85
    .line 86
    goto/16 :goto_2

    .line 87
    .line 88
    :cond_2
    iget-object v8, v0, Lggj;->g:Lggi;

    .line 89
    .line 90
    aget-object v0, p2, v4

    .line 91
    .line 92
    move-object v10, v0

    .line 93
    check-cast v10, Lrbl;

    .line 94
    .line 95
    aget-object v0, p2, v3

    .line 96
    .line 97
    move-object v11, v0

    .line 98
    check-cast v11, Ljava/lang/String;

    .line 99
    .line 100
    aget-object v0, p2, v7

    .line 101
    .line 102
    move-object v12, v0

    .line 103
    check-cast v12, Ljava/lang/String;

    .line 104
    .line 105
    check-cast v1, Ljava/lang/Number;

    .line 106
    .line 107
    invoke-virtual {v1}, Ljava/lang/Number;->intValue()I

    .line 108
    .line 109
    .line 110
    move-result v13

    .line 111
    const-wide/16 v14, -0x1

    .line 112
    .line 113
    const/16 v9, 0xf3

    .line 114
    .line 115
    invoke-virtual/range {v8 .. v15}, Lggi;->e(ILrbl;Ljava/lang/String;Ljava/lang/String;IJ)V

    .line 116
    .line 117
    .line 118
    return v3

    .line 119
    :cond_3
    sget-object v2, Lggk;->b:Lggk;

    .line 120
    .line 121
    if-ne v2, v1, :cond_7

    .line 122
    .line 123
    iget-object v8, v0, Lggj;->g:Lggi;

    .line 124
    .line 125
    aget-object v0, p2, v4

    .line 126
    .line 127
    move-object v10, v0

    .line 128
    check-cast v10, Lrbl;

    .line 129
    .line 130
    aget-object v0, p2, v3

    .line 131
    .line 132
    move-object v11, v0

    .line 133
    check-cast v11, Ljava/lang/String;

    .line 134
    .line 135
    aget-object v0, p2, v7

    .line 136
    .line 137
    move-object v12, v0

    .line 138
    check-cast v12, Ljava/lang/String;

    .line 139
    .line 140
    iget-wide v0, v8, Lggi;->c:J

    .line 141
    .line 142
    const-wide/16 v4, -0x1

    .line 143
    .line 144
    cmp-long v2, v0, v4

    .line 145
    .line 146
    if-nez v2, :cond_4

    .line 147
    .line 148
    move-wide v14, v4

    .line 149
    goto :goto_0

    .line 150
    :cond_4
    iget-object v2, v8, Lggi;->a:Lqia;

    .line 151
    .line 152
    check-cast v2, Lqhj;

    .line 153
    .line 154
    iget-wide v6, v2, Lqhj;->d:J

    .line 155
    .line 156
    sub-long/2addr v6, v0

    .line 157
    iput-wide v4, v8, Lggi;->c:J

    .line 158
    .line 159
    move-wide v14, v6

    .line 160
    :goto_0
    const/16 v9, 0xf2

    .line 161
    .line 162
    const/4 v13, -0x1

    .line 163
    invoke-virtual/range {v8 .. v15}, Lggi;->e(ILrbl;Ljava/lang/String;Ljava/lang/String;IJ)V

    .line 164
    .line 165
    .line 166
    cmp-long v0, v14, v4

    .line 167
    .line 168
    if-eqz v0, :cond_b

    .line 169
    .line 170
    invoke-static {v10}, Lrbk;->b(Lrbl;)Z

    .line 171
    .line 172
    .line 173
    move-result v0

    .line 174
    if-eqz v0, :cond_5

    .line 175
    .line 176
    const-string v0, "DeviceIntel.Autofill.latency"

    .line 177
    .line 178
    goto :goto_1

    .line 179
    :cond_5
    invoke-static {v10}, Lrbk;->a(Lrbl;)Z

    .line 180
    .line 181
    .line 182
    move-result v0

    .line 183
    if-eqz v0, :cond_6

    .line 184
    .line 185
    const-string v0, "DeviceIntel.Platform.latency"

    .line 186
    .line 187
    goto :goto_1

    .line 188
    :cond_6
    const-string v0, "DeviceIntel.Other.latency"

    .line 189
    .line 190
    :goto_1
    iget-object v1, v8, Lggi;->b:Lqhs;

    .line 191
    .line 192
    invoke-interface {v1, v0, v14, v15}, Lqhs;->e(Ljava/lang/String;J)V

    .line 193
    .line 194
    .line 195
    return v3

    .line 196
    :cond_7
    sget-object v2, Lggk;->d:Lggk;

    .line 197
    .line 198
    if-ne v2, v1, :cond_8

    .line 199
    .line 200
    iget-object v8, v0, Lggj;->g:Lggi;

    .line 201
    .line 202
    aget-object v0, p2, v4

    .line 203
    .line 204
    move-object v10, v0

    .line 205
    check-cast v10, Lrbl;

    .line 206
    .line 207
    aget-object v0, p2, v3

    .line 208
    .line 209
    move-object v11, v0

    .line 210
    check-cast v11, Ljava/lang/String;

    .line 211
    .line 212
    aget-object v0, p2, v7

    .line 213
    .line 214
    move-object v12, v0

    .line 215
    check-cast v12, Ljava/lang/String;

    .line 216
    .line 217
    const/4 v13, -0x1

    .line 218
    const-wide/16 v14, -0x1

    .line 219
    .line 220
    const/16 v9, 0x112

    .line 221
    .line 222
    invoke-virtual/range {v8 .. v15}, Lggi;->e(ILrbl;Ljava/lang/String;Ljava/lang/String;IJ)V

    .line 223
    .line 224
    .line 225
    return v3

    .line 226
    :cond_8
    sget-object v2, Lggk;->a:Lggk;

    .line 227
    .line 228
    if-ne v2, v1, :cond_9

    .line 229
    .line 230
    iget-object v0, v0, Lggj;->g:Lggi;

    .line 231
    .line 232
    iget-object v1, v0, Lggi;->a:Lqia;

    .line 233
    .line 234
    check-cast v1, Lqhj;

    .line 235
    .line 236
    iget-wide v1, v1, Lqhj;->d:J

    .line 237
    .line 238
    iput-wide v1, v0, Lggi;->c:J

    .line 239
    .line 240
    goto :goto_3

    .line 241
    :cond_9
    sget-object v2, Lggk;->e:Lggk;

    .line 242
    .line 243
    if-ne v2, v1, :cond_a

    .line 244
    .line 245
    iget-object v0, v0, Lggj;->g:Lggi;

    .line 246
    .line 247
    aget-object v1, p2, v4

    .line 248
    .line 249
    check-cast v1, Lrbl;

    .line 250
    .line 251
    aget-object v2, p2, v3

    .line 252
    .line 253
    check-cast v2, Lxpy;

    .line 254
    .line 255
    aget-object v4, p2, v7

    .line 256
    .line 257
    check-cast v4, Ljava/lang/String;

    .line 258
    .line 259
    invoke-virtual {v0, v4}, Lggi;->c(Ljava/lang/String;)V

    .line 260
    .line 261
    .line 262
    sget-object v4, Lxpz;->a:Lxpz;

    .line 263
    .line 264
    invoke-virtual {v4}, Laaxe;->n()Laawz;

    .line 265
    .line 266
    .line 267
    move-result-object v4

    .line 268
    invoke-static {v1}, Lggi;->d(Lrbl;)I

    .line 269
    .line 270
    .line 271
    move-result v1

    .line 272
    invoke-virtual {v4}, Laawz;->O()V

    .line 273
    .line 274
    .line 275
    iget-object v5, v4, Laawz;->b:Laaxe;

    .line 276
    .line 277
    check-cast v5, Lxpz;

    .line 278
    .line 279
    add-int/lit8 v1, v1, -0x1

    .line 280
    .line 281
    iput v1, v5, Lxpz;->c:I

    .line 282
    .line 283
    iget v1, v5, Lxpz;->b:I

    .line 284
    .line 285
    or-int/2addr v1, v3

    .line 286
    iput v1, v5, Lxpz;->b:I

    .line 287
    .line 288
    invoke-virtual {v4}, Laawz;->O()V

    .line 289
    .line 290
    .line 291
    iget-object v1, v4, Laawz;->b:Laaxe;

    .line 292
    .line 293
    check-cast v1, Lxpz;

    .line 294
    .line 295
    iget v2, v2, Lxpy;->c:I

    .line 296
    .line 297
    iput v2, v1, Lxpz;->g:I

    .line 298
    .line 299
    iget v2, v1, Lxpz;->b:I

    .line 300
    .line 301
    or-int/lit8 v2, v2, 0x10

    .line 302
    .line 303
    iput v2, v1, Lxpz;->b:I

    .line 304
    .line 305
    invoke-virtual {v4}, Laawz;->J()Laaxe;

    .line 306
    .line 307
    .line 308
    move-result-object v1

    .line 309
    check-cast v1, Lxpz;

    .line 310
    .line 311
    iget-object v2, v0, Lggi;->d:Laawz;

    .line 312
    .line 313
    invoke-virtual {v2}, Laawz;->O()V

    .line 314
    .line 315
    .line 316
    iget-object v4, v2, Laawz;->b:Laaxe;

    .line 317
    .line 318
    check-cast v4, Lxqz;

    .line 319
    .line 320
    sget-object v5, Lxqz;->a:Lxqz;

    .line 321
    .line 322
    invoke-static {v1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 323
    .line 324
    .line 325
    iput-object v1, v4, Lxqz;->ax:Lxpz;

    .line 326
    .line 327
    iget v1, v4, Lxqz;->e:I

    .line 328
    .line 329
    or-int/lit16 v1, v1, 0x200

    .line 330
    .line 331
    iput v1, v4, Lxqz;->e:I

    .line 332
    .line 333
    const/16 v1, 0x1e4

    .line 334
    .line 335
    invoke-virtual {v0, v2, v1}, Lggi;->j(Laawz;I)V

    .line 336
    .line 337
    .line 338
    goto :goto_3

    .line 339
    :cond_a
    sget-object v0, Lggj;->f:Lxhg;

    .line 340
    .line 341
    sget-object v2, Lood;->a:Lood;

    .line 342
    .line 343
    invoke-virtual {v0, v2}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 344
    .line 345
    .line 346
    move-result-object v0

    .line 347
    const/16 v2, 0x36

    .line 348
    .line 349
    invoke-interface {v0, v6, v5, v2, v8}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 350
    .line 351
    .line 352
    move-result-object v0

    .line 353
    check-cast v0, Lxhd;

    .line 354
    .line 355
    const-string v2, "unhandled metricsType: %s"

    .line 356
    .line 357
    invoke-interface {v0, v2, v1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 358
    .line 359
    .line 360
    :goto_2
    move v3, v4

    .line 361
    :cond_b
    :goto_3
    return v3
.end method
