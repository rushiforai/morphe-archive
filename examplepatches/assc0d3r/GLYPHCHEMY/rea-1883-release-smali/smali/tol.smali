.class public Ltol;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field private static final a:Lxhg;

.field static final b:Lomh;

.field public static final synthetic k:I


# instance fields
.field public final c:Landroid/content/Context;

.field public d:I

.field public e:F

.field public f:F

.field public g:Ltqj;

.field public h:Lwsj;

.field public i:Z

.field public j:[I

.field private final l:Lqgs;

.field private final m:Lqea;

.field private final n:Ltom;

.field private final o:I

.field private p:Lbmv;

.field private final q:Lqco;

.field private final r:I

.field private final s:Ljava/lang/String;

.field private final t:Ljava/lang/String;


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    const-string v0, "com/google/android/libraries/inputmethod/widgets/CandidateViewBuilder"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Ltol;->a:Lxhg;

    .line 8
    .line 9
    const-string v0, "disable_remove_suggestion"

    .line 10
    .line 11
    const/4 v1, 0x0

    .line 12
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 13
    .line 14
    .line 15
    move-result-object v0

    .line 16
    sput-object v0, Ltol;->b:Lomh;

    .line 17
    .line 18
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Ltom;Ljava/lang/String;I)V
    .locals 2

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Lqgs;

    .line 5
    .line 6
    invoke-direct {v0}, Lqgs;-><init>()V

    .line 7
    .line 8
    .line 9
    iput-object v0, p0, Ltol;->l:Lqgs;

    .line 10
    .line 11
    new-instance v0, Lqea;

    .line 12
    .line 13
    invoke-direct {v0}, Lqea;-><init>()V

    .line 14
    .line 15
    .line 16
    iput-object v0, p0, Ltol;->m:Lqea;

    .line 17
    .line 18
    new-instance v0, Ltok;

    .line 19
    .line 20
    invoke-direct {v0, p0}, Ltok;-><init>(Ltol;)V

    .line 21
    .line 22
    .line 23
    iput-object v0, p0, Ltol;->q:Lqco;

    .line 24
    .line 25
    const/4 v0, -0x2

    .line 26
    iput v0, p0, Ltol;->r:I

    .line 27
    .line 28
    const/4 v0, -0x1

    .line 29
    iput v0, p0, Ltol;->d:I

    .line 30
    .line 31
    const/high16 v0, 0x3f800000    # 1.0f

    .line 32
    .line 33
    iput v0, p0, Ltol;->e:F

    .line 34
    .line 35
    iput v0, p0, Ltol;->f:F

    .line 36
    .line 37
    new-instance v0, Lpuu;

    .line 38
    .line 39
    const/4 v1, 0x6

    .line 40
    invoke-direct {v0, v1}, Lpuu;-><init>(I)V

    .line 41
    .line 42
    .line 43
    iput-object v0, p0, Ltol;->h:Lwsj;

    .line 44
    .line 45
    const-string v0, "Expected in UI thread, but not."

    .line 46
    .line 47
    invoke-static {v0}, Lpjh;->aC(Ljava/lang/String;)V

    .line 48
    .line 49
    .line 50
    if-ltz p4, :cond_0

    .line 51
    .line 52
    iput-object p1, p0, Ltol;->c:Landroid/content/Context;

    .line 53
    .line 54
    iput-object p2, p0, Ltol;->n:Ltom;

    .line 55
    .line 56
    iput-object p3, p0, Ltol;->s:Ljava/lang/String;

    .line 57
    .line 58
    iput p4, p0, Ltol;->o:I

    .line 59
    .line 60
    const p2, 0x7f14066d

    .line 61
    .line 62
    .line 63
    invoke-virtual {p1, p2}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 64
    .line 65
    .line 66
    move-result-object p1

    .line 67
    iput-object p1, p0, Ltol;->t:Ljava/lang/String;

    .line 68
    .line 69
    return-void

    .line 70
    :cond_0
    new-instance p0, Ljava/lang/IllegalArgumentException;

    .line 71
    .line 72
    const-string p1, "cacheSize must not be negative: "

    .line 73
    .line 74
    invoke-static {p4, p1}, La;->cd(ILjava/lang/String;)Ljava/lang/String;

    .line 75
    .line 76
    .line 77
    move-result-object p1

    .line 78
    invoke-direct {p0, p1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 79
    .line 80
    .line 81
    throw p0
.end method

.method private final l(I)I
    .locals 1

    .line 1
    sget v0, Lslw;->a:I

    .line 2
    .line 3
    if-nez p1, :cond_0

    .line 4
    .line 5
    const/4 p0, 0x0

    .line 6
    goto :goto_0

    .line 7
    :cond_0
    iget-object p0, p0, Ltol;->c:Landroid/content/Context;

    .line 8
    .line 9
    invoke-static {p0, p1, p1}, Lslw;->l(Landroid/content/Context;II)I

    .line 10
    .line 11
    .line 12
    move-result p0

    .line 13
    :goto_0
    return p0
.end method


# virtual methods
.method protected a(Lozm;Z)I
    .locals 0

    .line 1
    iget-boolean p1, p1, Lozm;->g:Z

    .line 2
    .line 3
    iget-object p0, p0, Ltol;->n:Ltom;

    .line 4
    .line 5
    if-eqz p1, :cond_0

    .line 6
    .line 7
    iget p0, p0, Ltom;->l:I

    .line 8
    .line 9
    goto :goto_0

    .line 10
    :cond_0
    iget p0, p0, Ltom;->k:I

    .line 11
    .line 12
    :goto_0
    return p0
.end method

.method protected b(Lozm;)Ljava/lang/String;
    .locals 3

    .line 1
    iget-object v0, p1, Lozm;->a:Ljava/lang/CharSequence;

    .line 2
    .line 3
    if-eqz v0, :cond_1

    .line 4
    .line 5
    iget v1, p1, Lozm;->w:I

    .line 6
    .line 7
    const/4 v2, 0x5

    .line 8
    if-eq v1, v2, :cond_0

    .line 9
    .line 10
    iget-object v1, p1, Lozm;->e:Lozl;

    .line 11
    .line 12
    sget-object v2, Lozl;->h:Lozl;

    .line 13
    .line 14
    if-ne v1, v2, :cond_1

    .line 15
    .line 16
    :cond_0
    iget-object p0, p0, Ltol;->c:Landroid/content/Context;

    .line 17
    .line 18
    invoke-interface {v0}, Ljava/lang/CharSequence;->toString()Ljava/lang/String;

    .line 19
    .line 20
    .line 21
    move-result-object p1

    .line 22
    invoke-static {p0, p1}, Lnrp;->k(Landroid/content/Context;Ljava/lang/String;)Ljava/lang/String;

    .line 23
    .line 24
    .line 25
    move-result-object p0

    .line 26
    goto :goto_0

    .line 27
    :cond_1
    iget-object p0, p1, Lozm;->c:Ljava/lang/String;

    .line 28
    .line 29
    :goto_0
    return-object p0
.end method

.method protected c(Lqgs;Lqea;ILozm;ZI)V
    .locals 17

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
    move/from16 v3, p3

    .line 8
    .line 9
    move-object/from16 v4, p4

    .line 10
    .line 11
    invoke-virtual {v0, v4}, Ltol;->b(Lozm;)Ljava/lang/String;

    .line 12
    .line 13
    .line 14
    move-result-object v5

    .line 15
    iput-object v5, v1, Lqgs;->b:Ljava/lang/String;

    .line 16
    .line 17
    const/4 v5, 0x0

    .line 18
    iput-boolean v5, v1, Lqgs;->j:Z

    .line 19
    .line 20
    move/from16 v6, p5

    .line 21
    .line 22
    invoke-virtual {v0, v4, v6}, Ltol;->a(Lozm;Z)I

    .line 23
    .line 24
    .line 25
    move-result v6

    .line 26
    iput v6, v1, Lqgs;->h:I

    .line 27
    .line 28
    sget-object v6, Lqgu;->b:Lqgu;

    .line 29
    .line 30
    iput-object v6, v1, Lqgs;->k:Lqgu;

    .line 31
    .line 32
    iget v6, v4, Lozm;->w:I

    .line 33
    .line 34
    const/4 v7, 0x6

    .line 35
    const/4 v8, 0x3

    .line 36
    const/4 v9, 0x2

    .line 37
    const/4 v10, 0x1

    .line 38
    if-eq v6, v7, :cond_0

    .line 39
    .line 40
    const/16 v7, 0xa

    .line 41
    .line 42
    if-eq v6, v7, :cond_0

    .line 43
    .line 44
    sget-object v7, Lnih;->b:[I

    .line 45
    .line 46
    sget-object v11, Lnih;->h:[Ljava/lang/Object;

    .line 47
    .line 48
    invoke-virtual {v1, v7, v11}, Lqgs;->x([I[Ljava/lang/Object;)V

    .line 49
    .line 50
    .line 51
    goto :goto_0

    .line 52
    :cond_0
    iget-object v7, v4, Lozm;->n:Ljava/lang/Object;

    .line 53
    .line 54
    invoke-static {v7}, La;->o(Ljava/lang/Object;)I

    .line 55
    .line 56
    .line 57
    move-result v11

    .line 58
    const v12, 0x7f0b03c6

    .line 59
    .line 60
    .line 61
    if-eqz v11, :cond_4

    .line 62
    .line 63
    if-eq v11, v10, :cond_3

    .line 64
    .line 65
    if-eq v11, v9, :cond_2

    .line 66
    .line 67
    if-ne v11, v8, :cond_1

    .line 68
    .line 69
    const-string v11, "unsafeCast(...)"

    .line 70
    .line 71
    invoke-static {v7, v11}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 72
    .line 73
    .line 74
    check-cast v7, Ldut;

    .line 75
    .line 76
    const-string v11, "requestBuilder"

    .line 77
    .line 78
    invoke-static {v7, v11}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 79
    .line 80
    .line 81
    invoke-virtual {v7}, Ldut;->c()Ldut;

    .line 82
    .line 83
    .line 84
    move-result-object v7

    .line 85
    invoke-virtual {v7}, Lefu;->u()Lefu;

    .line 86
    .line 87
    .line 88
    move-result-object v7

    .line 89
    invoke-virtual {v1, v12, v7}, Lqgs;->i(ILjava/lang/Object;)V

    .line 90
    .line 91
    .line 92
    goto :goto_0

    .line 93
    :cond_1
    new-instance v0, Ljava/lang/IllegalArgumentException;

    .line 94
    .line 95
    sget-object v1, Ljava/util/Locale;->US:Ljava/util/Locale;

    .line 96
    .line 97
    invoke-static {v12}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 98
    .line 99
    .line 100
    move-result-object v2

    .line 101
    new-array v3, v9, [Ljava/lang/Object;

    .line 102
    .line 103
    aput-object v7, v3, v5

    .line 104
    .line 105
    aput-object v2, v3, v10

    .line 106
    .line 107
    invoke-static {v3, v9}, Ljava/util/Arrays;->copyOf([Ljava/lang/Object;I)[Ljava/lang/Object;

    .line 108
    .line 109
    .line 110
    move-result-object v2

    .line 111
    const-string v3, "Model %s for view ID %d is not supported"

    .line 112
    .line 113
    invoke-static {v1, v3, v2}, Ljava/lang/String;->format(Ljava/util/Locale;Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 114
    .line 115
    .line 116
    move-result-object v1

    .line 117
    const-string v2, "format(...)"

    .line 118
    .line 119
    invoke-static {v1, v2}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 120
    .line 121
    .line 122
    invoke-direct {v0, v1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 123
    .line 124
    .line 125
    throw v0

    .line 126
    :cond_2
    check-cast v7, Landroid/graphics/drawable/Drawable;

    .line 127
    .line 128
    invoke-virtual {v1, v7}, Lqgs;->g(Landroid/graphics/drawable/Drawable;)V

    .line 129
    .line 130
    .line 131
    goto :goto_0

    .line 132
    :cond_3
    check-cast v7, Landroid/graphics/Bitmap;

    .line 133
    .line 134
    const-string v11, "bm"

    .line 135
    .line 136
    invoke-static {v7, v11}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 137
    .line 138
    .line 139
    invoke-virtual {v1, v12, v7}, Lqgs;->i(ILjava/lang/Object;)V

    .line 140
    .line 141
    .line 142
    goto :goto_0

    .line 143
    :cond_4
    invoke-static {v5}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 144
    .line 145
    .line 146
    move-result-object v11

    .line 147
    invoke-static {v7, v11}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 148
    .line 149
    .line 150
    move-result v11

    .line 151
    if-nez v11, :cond_10

    .line 152
    .line 153
    check-cast v7, Ljava/lang/Number;

    .line 154
    .line 155
    invoke-virtual {v7}, Ljava/lang/Number;->intValue()I

    .line 156
    .line 157
    .line 158
    move-result v7

    .line 159
    invoke-virtual {v1, v12, v7}, Lqgs;->z(II)V

    .line 160
    .line 161
    .line 162
    :goto_0
    invoke-virtual {v2}, Lqea;->m()V

    .line 163
    .line 164
    .line 165
    sget-object v7, Lqdz;->a:Lqdz;

    .line 166
    .line 167
    iput-object v7, v2, Lqea;->a:Lqdz;

    .line 168
    .line 169
    invoke-static {}, Ltoi;->a()Lwcx;

    .line 170
    .line 171
    .line 172
    move-result-object v7

    .line 173
    invoke-virtual {v7, v4}, Lwcx;->c(Lozm;)V

    .line 174
    .line 175
    .line 176
    invoke-virtual {v7}, Lwcx;->b()Ltoi;

    .line 177
    .line 178
    .line 179
    move-result-object v7

    .line 180
    const/16 v11, -0x2712

    .line 181
    .line 182
    const/4 v12, 0x0

    .line 183
    invoke-virtual {v2, v11, v12, v7}, Lqea;->n(ILqex;Ljava/lang/Object;)V

    .line 184
    .line 185
    .line 186
    iget-object v7, v4, Lozm;->b:Ljava/lang/CharSequence;

    .line 187
    .line 188
    invoke-static {v7}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 189
    .line 190
    .line 191
    move-result v11

    .line 192
    if-nez v11, :cond_5

    .line 193
    .line 194
    invoke-interface {v7}, Ljava/lang/CharSequence;->toString()Ljava/lang/String;

    .line 195
    .line 196
    .line 197
    move-result-object v7

    .line 198
    filled-new-array {v7}, [Ljava/lang/String;

    .line 199
    .line 200
    .line 201
    move-result-object v7

    .line 202
    invoke-virtual {v2, v7}, Lqea;->v([Ljava/lang/String;)V

    .line 203
    .line 204
    .line 205
    move/from16 v7, p6

    .line 206
    .line 207
    iput v7, v2, Lqea;->f:I

    .line 208
    .line 209
    iput-boolean v10, v2, Lqea;->g:Z

    .line 210
    .line 211
    :cond_5
    invoke-virtual {v2}, Lqea;->b()Lcom/google/android/libraries/inputmethod/metadata/ActionDef;

    .line 212
    .line 213
    .line 214
    move-result-object v2

    .line 215
    invoke-virtual {v1, v2}, Lqgs;->v(Lcom/google/android/libraries/inputmethod/metadata/ActionDef;)V

    .line 216
    .line 217
    .line 218
    const/4 v2, 0x4

    .line 219
    new-array v2, v2, [Ljava/lang/CharSequence;

    .line 220
    .line 221
    const/16 v7, 0x9

    .line 222
    .line 223
    const-string v13, ""

    .line 224
    .line 225
    if-ne v6, v7, :cond_8

    .line 226
    .line 227
    iget-object v6, v4, Lozm;->n:Ljava/lang/Object;

    .line 228
    .line 229
    if-nez v6, :cond_6

    .line 230
    .line 231
    move/from16 v16, v5

    .line 232
    .line 233
    move/from16 p5, v8

    .line 234
    .line 235
    goto :goto_1

    .line 236
    :cond_6
    instance-of v7, v6, Ljava/lang/String;

    .line 237
    .line 238
    if-eqz v7, :cond_7

    .line 239
    .line 240
    check-cast v6, Ljava/lang/String;

    .line 241
    .line 242
    move/from16 v16, v5

    .line 243
    .line 244
    move/from16 p5, v8

    .line 245
    .line 246
    goto :goto_2

    .line 247
    :cond_7
    sget-object v7, Ltol;->a:Lxhg;

    .line 248
    .line 249
    invoke-virtual {v7}, Lxgw;->d()Lxhu;

    .line 250
    .line 251
    .line 252
    move-result-object v7

    .line 253
    check-cast v7, Lxhd;

    .line 254
    .line 255
    const/16 v14, 0x18a

    .line 256
    .line 257
    const-string v15, "CandidateViewBuilder.java"

    .line 258
    .line 259
    move/from16 v16, v5

    .line 260
    .line 261
    const-string v5, "com/google/android/libraries/inputmethod/widgets/CandidateViewBuilder"

    .line 262
    .line 263
    move/from16 p5, v8

    .line 264
    .line 265
    const-string v8, "getUiDataAsString"

    .line 266
    .line 267
    invoke-interface {v7, v5, v8, v14, v15}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 268
    .line 269
    .line 270
    move-result-object v5

    .line 271
    check-cast v5, Lxhd;

    .line 272
    .line 273
    invoke-virtual {v6}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 274
    .line 275
    .line 276
    move-result-object v6

    .line 277
    const-string v7, "candidate uiData class isn\'t String, but %s"

    .line 278
    .line 279
    invoke-interface {v5, v7, v6}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 280
    .line 281
    .line 282
    :goto_1
    move-object v6, v13

    .line 283
    :goto_2
    invoke-static {v6}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 284
    .line 285
    .line 286
    move-result v5

    .line 287
    if-nez v5, :cond_9

    .line 288
    .line 289
    goto :goto_3

    .line 290
    :cond_8
    move/from16 v16, v5

    .line 291
    .line 292
    move/from16 p5, v8

    .line 293
    .line 294
    :cond_9
    iget-object v5, v4, Lozm;->a:Ljava/lang/CharSequence;

    .line 295
    .line 296
    if-eqz v5, :cond_a

    .line 297
    .line 298
    invoke-interface {v5}, Ljava/lang/CharSequence;->toString()Ljava/lang/String;

    .line 299
    .line 300
    .line 301
    move-result-object v5

    .line 302
    const-string v6, "\n"

    .line 303
    .line 304
    const-string v7, " "

    .line 305
    .line 306
    invoke-virtual {v5, v6, v7}, Ljava/lang/String;->replace(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Ljava/lang/String;

    .line 307
    .line 308
    .line 309
    move-result-object v6

    .line 310
    goto :goto_3

    .line 311
    :cond_a
    move-object v6, v12

    .line 312
    :goto_3
    aput-object v6, v2, v16

    .line 313
    .line 314
    iget-object v5, v0, Ltol;->j:[I

    .line 315
    .line 316
    if-eqz v5, :cond_c

    .line 317
    .line 318
    array-length v6, v5

    .line 319
    if-ge v3, v6, :cond_d

    .line 320
    .line 321
    if-ltz v3, :cond_d

    .line 322
    .line 323
    aget v3, v5, v3

    .line 324
    .line 325
    sget-object v5, Lqfa;->a:Lqez;

    .line 326
    .line 327
    invoke-static {v3}, Lqez;->f(I)Z

    .line 328
    .line 329
    .line 330
    move-result v5

    .line 331
    if-eqz v5, :cond_b

    .line 332
    .line 333
    invoke-static {}, Lqez;->b()Landroid/view/KeyCharacterMap;

    .line 334
    .line 335
    .line 336
    move-result-object v5

    .line 337
    if-eqz v5, :cond_b

    .line 338
    .line 339
    invoke-virtual {v5, v3}, Landroid/view/KeyCharacterMap;->getDisplayLabel(I)C

    .line 340
    .line 341
    .line 342
    move-result v5

    .line 343
    goto :goto_4

    .line 344
    :cond_b
    move/from16 v5, v16

    .line 345
    .line 346
    :goto_4
    invoke-static {v5}, Ljava/lang/String;->valueOf(C)Ljava/lang/String;

    .line 347
    .line 348
    .line 349
    move-result-object v13

    .line 350
    goto :goto_5

    .line 351
    :cond_c
    move-object v13, v12

    .line 352
    :cond_d
    :goto_5
    aput-object v13, v2, v10

    .line 353
    .line 354
    iget-object v3, v4, Lozm;->d:Ljava/lang/CharSequence;

    .line 355
    .line 356
    aput-object v3, v2, v9

    .line 357
    .line 358
    sget-object v3, Ltol;->b:Lomh;

    .line 359
    .line 360
    invoke-interface {v3}, Lomh;->g()Ljava/lang/Object;

    .line 361
    .line 362
    .line 363
    move-result-object v3

    .line 364
    check-cast v3, Ljava/lang/Boolean;

    .line 365
    .line 366
    invoke-virtual {v3}, Ljava/lang/Boolean;->booleanValue()Z

    .line 367
    .line 368
    .line 369
    move-result v3

    .line 370
    if-nez v3, :cond_f

    .line 371
    .line 372
    iget-object v3, v0, Ltol;->n:Ltom;

    .line 373
    .line 374
    iget-boolean v3, v3, Ltom;->m:Z

    .line 375
    .line 376
    if-eqz v3, :cond_f

    .line 377
    .line 378
    iget-boolean v3, v4, Lozm;->f:Z

    .line 379
    .line 380
    if-eqz v3, :cond_f

    .line 381
    .line 382
    if-eqz v11, :cond_f

    .line 383
    .line 384
    iget-object v3, v0, Ltol;->m:Lqea;

    .line 385
    .line 386
    invoke-virtual {v3}, Lqea;->m()V

    .line 387
    .line 388
    .line 389
    sget-object v5, Lqdz;->b:Lqdz;

    .line 390
    .line 391
    iput-object v5, v3, Lqea;->a:Lqdz;

    .line 392
    .line 393
    sget-object v5, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->a:Lomh;

    .line 394
    .line 395
    invoke-interface {v5}, Lomh;->g()Ljava/lang/Object;

    .line 396
    .line 397
    .line 398
    move-result-object v5

    .line 399
    check-cast v5, Ljava/lang/Boolean;

    .line 400
    .line 401
    invoke-virtual {v5}, Ljava/lang/Boolean;->booleanValue()Z

    .line 402
    .line 403
    .line 404
    move-result v5

    .line 405
    if-eq v10, v5, :cond_e

    .line 406
    .line 407
    const v5, 0x7f0e0630

    .line 408
    .line 409
    .line 410
    goto :goto_6

    .line 411
    :cond_e
    const v5, 0x7f0e0631

    .line 412
    .line 413
    .line 414
    :goto_6
    iput v5, v3, Lqea;->f:I

    .line 415
    .line 416
    const/16 v5, -0x272f

    .line 417
    .line 418
    invoke-virtual {v3, v5, v12, v4}, Lqea;->n(ILqex;Ljava/lang/Object;)V

    .line 419
    .line 420
    .line 421
    iget-object v4, v0, Ltol;->t:Ljava/lang/String;

    .line 422
    .line 423
    filled-new-array {v4}, [Ljava/lang/String;

    .line 424
    .line 425
    .line 426
    move-result-object v4

    .line 427
    invoke-virtual {v3, v4}, Lqea;->v([Ljava/lang/String;)V

    .line 428
    .line 429
    .line 430
    const v4, 0x7f0806bb

    .line 431
    .line 432
    .line 433
    filled-new-array {v4}, [I

    .line 434
    .line 435
    .line 436
    move-result-object v4

    .line 437
    invoke-virtual {v3, v4}, Lqea;->r([I)V

    .line 438
    .line 439
    .line 440
    iput-boolean v10, v3, Lqea;->n:Z

    .line 441
    .line 442
    invoke-virtual {v3}, Lqea;->b()Lcom/google/android/libraries/inputmethod/metadata/ActionDef;

    .line 443
    .line 444
    .line 445
    move-result-object v3

    .line 446
    invoke-virtual {v1, v3}, Lqgs;->v(Lcom/google/android/libraries/inputmethod/metadata/ActionDef;)V

    .line 447
    .line 448
    .line 449
    iget-object v0, v0, Ltol;->s:Ljava/lang/String;

    .line 450
    .line 451
    invoke-static {v0}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 452
    .line 453
    .line 454
    move-result v3

    .line 455
    if-nez v3, :cond_f

    .line 456
    .line 457
    move-object v12, v0

    .line 458
    :cond_f
    const v0, 0x7f0b05ec

    .line 459
    .line 460
    .line 461
    const v3, 0x7f0b05e9

    .line 462
    .line 463
    .line 464
    const v4, 0x7f0b05ed

    .line 465
    .line 466
    .line 467
    const v5, 0x7f0b05eb

    .line 468
    .line 469
    .line 470
    filled-new-array {v3, v4, v5, v0}, [I

    .line 471
    .line 472
    .line 473
    move-result-object v0

    .line 474
    aput-object v12, v2, p5

    .line 475
    .line 476
    invoke-static {v2}, Ljava/util/Arrays;->asList([Ljava/lang/Object;)Ljava/util/List;

    .line 477
    .line 478
    .line 479
    move-result-object v2

    .line 480
    invoke-virtual {v1, v0, v2}, Lqgs;->y([ILjava/util/List;)V

    .line 481
    .line 482
    .line 483
    return-void

    .line 484
    :cond_10
    new-instance v0, Ljava/lang/IllegalArgumentException;

    .line 485
    .line 486
    const-string v1, "Resource ID Integer is invalid for view ID 2131428294"

    .line 487
    .line 488
    invoke-direct {v0, v1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 489
    .line 490
    .line 491
    throw v0
.end method

.method public final d(ILozm;ZI)Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;
    .locals 7

    .line 1
    iget-object v1, p0, Ltol;->l:Lqgs;

    .line 2
    .line 3
    invoke-virtual {v1}, Lqgs;->s()V

    .line 4
    .line 5
    .line 6
    iget-object v2, p0, Ltol;->m:Lqea;

    .line 7
    .line 8
    move-object v0, p0

    .line 9
    move v3, p1

    .line 10
    move-object v4, p2

    .line 11
    move v5, p3

    .line 12
    move v6, p4

    .line 13
    invoke-virtual/range {v0 .. v6}, Ltol;->c(Lqgs;Lqea;ILozm;ZI)V

    .line 14
    .line 15
    .line 16
    invoke-virtual {v1}, Lqgs;->b()Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;

    .line 17
    .line 18
    .line 19
    move-result-object p0

    .line 20
    return-object p0
.end method

.method public final e()Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;
    .locals 3

    .line 1
    new-instance v0, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 2
    .line 3
    iget-object v1, p0, Ltol;->c:Landroid/content/Context;

    .line 4
    .line 5
    invoke-direct {v0, v1}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;-><init>(Landroid/content/Context;)V

    .line 6
    .line 7
    .line 8
    invoke-virtual {p0, v0}, Ltol;->h(Landroid/view/View;)V

    .line 9
    .line 10
    .line 11
    const/4 v1, 0x1

    .line 12
    invoke-virtual {v0, v1}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;->setFocusableInTouchMode(Z)V

    .line 13
    .line 14
    .line 15
    const/4 v1, 0x0

    .line 16
    invoke-virtual {v0, v1}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;->setSelected(Z)V

    .line 17
    .line 18
    .line 19
    invoke-virtual {v0, v1}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;->setPressed(Z)V

    .line 20
    .line 21
    .line 22
    iget-object v2, p0, Ltol;->n:Ltom;

    .line 23
    .line 24
    iget v2, v2, Ltom;->i:I

    .line 25
    .line 26
    invoke-direct {p0, v2}, Ltol;->l(I)I

    .line 27
    .line 28
    .line 29
    move-result v2

    .line 30
    invoke-virtual {v0, v2}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;->setBackgroundResource(I)V

    .line 31
    .line 32
    .line 33
    invoke-virtual {v0, v1, v1, v1, v1}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;->setPadding(IIII)V

    .line 34
    .line 35
    .line 36
    iget-object v1, p0, Ltol;->g:Ltqj;

    .line 37
    .line 38
    invoke-virtual {v0, v1}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;->n(Ltqj;)V

    .line 39
    .line 40
    .line 41
    iget-object v1, p0, Ltol;->h:Lwsj;

    .line 42
    .line 43
    iput-object v1, v0, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;->c:Lwsj;

    .line 44
    .line 45
    invoke-virtual {p0, v0}, Ltol;->f(Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;)V

    .line 46
    .line 47
    .line 48
    return-object v0
.end method

.method public final f(Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;)V
    .locals 1

    .line 1
    iget v0, p0, Ltol;->f:F

    .line 2
    .line 3
    iget p0, p0, Ltol;->e:F

    .line 4
    .line 5
    mul-float/2addr v0, p0

    .line 6
    invoke-virtual {p1, v0}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;->o(F)V

    .line 7
    .line 8
    .line 9
    return-void
.end method

.method public final g()V
    .locals 1

    .line 1
    iget-object v0, p0, Ltol;->p:Lbmv;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    iget-object v0, p0, Ltol;->q:Lqco;

    .line 6
    .line 7
    invoke-virtual {v0}, Lqco;->e()V

    .line 8
    .line 9
    .line 10
    :cond_0
    const/4 v0, 0x0

    .line 11
    iput-object v0, p0, Ltol;->p:Lbmv;

    .line 12
    .line 13
    return-void
.end method

.method public final h(Landroid/view/View;)V
    .locals 2

    .line 1
    invoke-virtual {p1}, Landroid/view/View;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    iget v1, p0, Ltol;->r:I

    .line 6
    .line 7
    if-nez v0, :cond_0

    .line 8
    .line 9
    new-instance v0, Landroid/widget/LinearLayout$LayoutParams;

    .line 10
    .line 11
    iget p0, p0, Ltol;->d:I

    .line 12
    .line 13
    invoke-direct {v0, v1, p0}, Landroid/widget/LinearLayout$LayoutParams;-><init>(II)V

    .line 14
    .line 15
    .line 16
    invoke-virtual {p1, v0}, Landroid/view/View;->setLayoutParams(Landroid/view/ViewGroup$LayoutParams;)V

    .line 17
    .line 18
    .line 19
    goto :goto_0

    .line 20
    :cond_0
    iput v1, v0, Landroid/view/ViewGroup$LayoutParams;->width:I

    .line 21
    .line 22
    iget p0, p0, Ltol;->d:I

    .line 23
    .line 24
    iput p0, v0, Landroid/view/ViewGroup$LayoutParams;->height:I

    .line 25
    .line 26
    invoke-virtual {p1}, Landroid/view/View;->requestLayout()V

    .line 27
    .line 28
    .line 29
    :goto_0
    return-void
.end method

.method public final i(Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;)V
    .locals 0

    .line 1
    iget-object p0, p0, Ltol;->p:Lbmv;

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    invoke-interface {p0, p1}, Lbmv;->b(Ljava/lang/Object;)Z

    .line 6
    .line 7
    .line 8
    :cond_0
    return-void
.end method

.method public final j(Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;ZZ)V
    .locals 4

    .line 1
    iget-object v0, p0, Ltol;->j:[I

    .line 2
    .line 3
    const/16 v1, 0x8

    .line 4
    .line 5
    const/4 v2, 0x0

    .line 6
    const/4 v3, 0x1

    .line 7
    if-eqz v0, :cond_1

    .line 8
    .line 9
    const v0, 0x7f0b05ed

    .line 10
    .line 11
    .line 12
    invoke-virtual {p1, v0}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;->findViewById(I)Landroid/view/View;

    .line 13
    .line 14
    .line 15
    move-result-object v0

    .line 16
    check-cast v0, Landroid/widget/TextView;

    .line 17
    .line 18
    if-eqz v0, :cond_1

    .line 19
    .line 20
    if-eq v3, p2, :cond_0

    .line 21
    .line 22
    move p2, v1

    .line 23
    goto :goto_0

    .line 24
    :cond_0
    move p2, v2

    .line 25
    :goto_0
    invoke-virtual {v0, p2}, Landroid/widget/TextView;->setVisibility(I)V

    .line 26
    .line 27
    .line 28
    :cond_1
    iget-object p2, p0, Ltol;->n:Ltom;

    .line 29
    .line 30
    if-eqz p3, :cond_2

    .line 31
    .line 32
    iget p2, p2, Ltom;->j:I

    .line 33
    .line 34
    goto :goto_1

    .line 35
    :cond_2
    iget p2, p2, Ltom;->i:I

    .line 36
    .line 37
    :goto_1
    invoke-direct {p0, p2}, Ltol;->l(I)I

    .line 38
    .line 39
    .line 40
    move-result p0

    .line 41
    invoke-virtual {p1, p0}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;->setBackgroundResource(I)V

    .line 42
    .line 43
    .line 44
    const p0, 0x7f0b0159

    .line 45
    .line 46
    .line 47
    invoke-virtual {p1, p0}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;->findViewById(I)Landroid/view/View;

    .line 48
    .line 49
    .line 50
    move-result-object p0

    .line 51
    if-eqz p0, :cond_4

    .line 52
    .line 53
    if-eq v3, p3, :cond_3

    .line 54
    .line 55
    move v1, v2

    .line 56
    :cond_3
    invoke-virtual {p0, v1}, Landroid/view/View;->setVisibility(I)V

    .line 57
    .line 58
    .line 59
    :cond_4
    return-void
.end method

.method public final k(ILozm;)Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;
    .locals 4

    .line 1
    iget v0, p0, Ltol;->o:I

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    if-gtz v0, :cond_0

    .line 5
    .line 6
    move-object v2, v1

    .line 7
    goto :goto_0

    .line 8
    :cond_0
    iget-object v2, p0, Ltol;->p:Lbmv;

    .line 9
    .line 10
    if-nez v2, :cond_1

    .line 11
    .line 12
    new-instance v2, Lbmw;

    .line 13
    .line 14
    invoke-direct {v2, v0}, Lbmw;-><init>(I)V

    .line 15
    .line 16
    .line 17
    iput-object v2, p0, Ltol;->p:Lbmv;

    .line 18
    .line 19
    iget-object v0, p0, Ltol;->q:Lqco;

    .line 20
    .line 21
    iget-object v3, p0, Ltol;->c:Landroid/content/Context;

    .line 22
    .line 23
    invoke-static {v3}, Lnql;->a(Landroid/content/Context;)Llut;

    .line 24
    .line 25
    .line 26
    move-result-object v3

    .line 27
    invoke-virtual {v3}, Llut;->s()Ljava/util/concurrent/Executor;

    .line 28
    .line 29
    .line 30
    move-result-object v3

    .line 31
    invoke-virtual {v0, v3}, Lqco;->d(Ljava/util/concurrent/Executor;)V

    .line 32
    .line 33
    .line 34
    :cond_1
    :goto_0
    if-eqz v2, :cond_2

    .line 35
    .line 36
    invoke-interface {v2}, Lbmv;->a()Ljava/lang/Object;

    .line 37
    .line 38
    .line 39
    move-result-object v0

    .line 40
    move-object v1, v0

    .line 41
    check-cast v1, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 42
    .line 43
    :cond_2
    if-nez v1, :cond_3

    .line 44
    .line 45
    invoke-virtual {p0}, Ltol;->e()Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 46
    .line 47
    .line 48
    move-result-object v1

    .line 49
    :cond_3
    const/4 v0, 0x0

    .line 50
    invoke-virtual {v1, v0, v0, v0, v0}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;->setPadding(IIII)V

    .line 51
    .line 52
    .line 53
    invoke-virtual {p0, v1}, Ltol;->h(Landroid/view/View;)V

    .line 54
    .line 55
    .line 56
    iget-object v2, p0, Ltol;->n:Ltom;

    .line 57
    .line 58
    iget v2, v2, Ltom;->i:I

    .line 59
    .line 60
    invoke-direct {p0, v2}, Ltol;->l(I)I

    .line 61
    .line 62
    .line 63
    move-result v2

    .line 64
    invoke-virtual {v1, v2}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;->setBackgroundResource(I)V

    .line 65
    .line 66
    .line 67
    invoke-virtual {p0, v1}, Ltol;->f(Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;)V

    .line 68
    .line 69
    .line 70
    const v2, 0x7f0e062f

    .line 71
    .line 72
    .line 73
    invoke-virtual {p0, p1, p2, v0, v2}, Ltol;->d(ILozm;ZI)Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;

    .line 74
    .line 75
    .line 76
    move-result-object p1

    .line 77
    invoke-virtual {v1, p1}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;->c(Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;)V

    .line 78
    .line 79
    .line 80
    invoke-virtual {v1, v0}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;->setSelected(Z)V

    .line 81
    .line 82
    .line 83
    invoke-virtual {v1, v0}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;->setPressed(Z)V

    .line 84
    .line 85
    .line 86
    iget-object p1, p0, Ltol;->g:Ltqj;

    .line 87
    .line 88
    invoke-virtual {v1, p1}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;->n(Ltqj;)V

    .line 89
    .line 90
    .line 91
    iget-object p1, p0, Ltol;->h:Lwsj;

    .line 92
    .line 93
    iput-object p1, v1, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;->c:Lwsj;

    .line 94
    .line 95
    iget-boolean p0, p0, Ltol;->i:Z

    .line 96
    .line 97
    invoke-virtual {v1, p0}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;->m(Z)V

    .line 98
    .line 99
    .line 100
    return-object v1
.end method
