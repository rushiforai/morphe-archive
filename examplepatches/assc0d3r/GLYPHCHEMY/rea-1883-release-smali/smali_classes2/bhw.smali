.class public final Lbhw;
.super Lbhk;
.source "PG"


# instance fields
.field f:F

.field g:I

.field h:I

.field i:I

.field j:Landroid/graphics/RectF;

.field k:Landroid/graphics/RectF;

.field l:Ljava/util/HashMap;

.field public m:Ljava/lang/String;

.field public n:I

.field public o:Ljava/lang/String;

.field public p:Ljava/lang/String;

.field public q:I

.field public r:I

.field public s:F

.field public t:Z

.field private u:I

.field private v:Landroid/view/View;

.field private w:Z

.field private x:Z

.field private y:Z

.field private z:F


# direct methods
.method public constructor <init>()V
    .locals 2

    .line 1
    invoke-direct {p0}, Lbhk;-><init>()V

    .line 2
    .line 3
    .line 4
    const v0, 0x3dcccccd    # 0.1f

    .line 5
    .line 6
    .line 7
    iput v0, p0, Lbhw;->f:F

    .line 8
    .line 9
    const/4 v0, -0x1

    .line 10
    iput v0, p0, Lbhw;->g:I

    .line 11
    .line 12
    iput v0, p0, Lbhw;->h:I

    .line 13
    .line 14
    iput v0, p0, Lbhw;->i:I

    .line 15
    .line 16
    new-instance v1, Landroid/graphics/RectF;

    .line 17
    .line 18
    invoke-direct {v1}, Landroid/graphics/RectF;-><init>()V

    .line 19
    .line 20
    .line 21
    iput-object v1, p0, Lbhw;->j:Landroid/graphics/RectF;

    .line 22
    .line 23
    new-instance v1, Landroid/graphics/RectF;

    .line 24
    .line 25
    invoke-direct {v1}, Landroid/graphics/RectF;-><init>()V

    .line 26
    .line 27
    .line 28
    iput-object v1, p0, Lbhw;->k:Landroid/graphics/RectF;

    .line 29
    .line 30
    new-instance v1, Ljava/util/HashMap;

    .line 31
    .line 32
    invoke-direct {v1}, Ljava/util/HashMap;-><init>()V

    .line 33
    .line 34
    .line 35
    iput-object v1, p0, Lbhw;->l:Ljava/util/HashMap;

    .line 36
    .line 37
    iput v0, p0, Lbhw;->u:I

    .line 38
    .line 39
    const/4 v1, 0x0

    .line 40
    iput-object v1, p0, Lbhw;->m:Ljava/lang/String;

    .line 41
    .line 42
    iput v0, p0, Lbhw;->n:I

    .line 43
    .line 44
    iput-object v1, p0, Lbhw;->o:Ljava/lang/String;

    .line 45
    .line 46
    iput-object v1, p0, Lbhw;->p:Ljava/lang/String;

    .line 47
    .line 48
    iput v0, p0, Lbhw;->q:I

    .line 49
    .line 50
    iput v0, p0, Lbhw;->r:I

    .line 51
    .line 52
    iput-object v1, p0, Lbhw;->v:Landroid/view/View;

    .line 53
    .line 54
    const/4 v0, 0x1

    .line 55
    iput-boolean v0, p0, Lbhw;->w:Z

    .line 56
    .line 57
    iput-boolean v0, p0, Lbhw;->x:Z

    .line 58
    .line 59
    iput-boolean v0, p0, Lbhw;->y:Z

    .line 60
    .line 61
    const/high16 v0, 0x7fc00000    # Float.NaN

    .line 62
    .line 63
    iput v0, p0, Lbhw;->s:F

    .line 64
    .line 65
    const/4 v0, 0x0

    .line 66
    iput-boolean v0, p0, Lbhw;->t:Z

    .line 67
    .line 68
    const/4 v0, 0x5

    .line 69
    iput v0, p0, Lbhw;->d:I

    .line 70
    .line 71
    new-instance v0, Ljava/util/HashMap;

    .line 72
    .line 73
    invoke-direct {v0}, Ljava/util/HashMap;-><init>()V

    .line 74
    .line 75
    .line 76
    iput-object v0, p0, Lbhw;->e:Ljava/util/HashMap;

    .line 77
    .line 78
    return-void
.end method

.method private final h(Ljava/lang/String;Landroid/view/View;)V
    .locals 17

    .line 1
    move-object/from16 v1, p0

    .line 2
    .line 3
    move-object/from16 v0, p1

    .line 4
    .line 5
    move-object/from16 v2, p2

    .line 6
    .line 7
    const-string v3, "\" not found on "

    .line 8
    .line 9
    const-string v4, " Custom Attribute \""

    .line 10
    .line 11
    const-string v5, "TransitionLayout"

    .line 12
    .line 13
    const-string v6, "."

    .line 14
    .line 15
    invoke-virtual {v0, v6}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z

    .line 16
    .line 17
    .line 18
    move-result v6

    .line 19
    const/4 v7, 0x0

    .line 20
    if-eqz v6, :cond_6

    .line 21
    .line 22
    invoke-virtual {v0}, Ljava/lang/String;->length()I

    .line 23
    .line 24
    .line 25
    move-result v6

    .line 26
    const/4 v8, 0x0

    .line 27
    const/4 v9, 0x1

    .line 28
    if-ne v6, v9, :cond_0

    .line 29
    .line 30
    move v6, v9

    .line 31
    goto :goto_0

    .line 32
    :cond_0
    move v6, v8

    .line 33
    :goto_0
    if-nez v6, :cond_1

    .line 34
    .line 35
    invoke-virtual {v0, v9}, Ljava/lang/String;->substring(I)Ljava/lang/String;

    .line 36
    .line 37
    .line 38
    move-result-object v0

    .line 39
    sget-object v10, Ljava/util/Locale;->ROOT:Ljava/util/Locale;

    .line 40
    .line 41
    invoke-virtual {v0, v10}, Ljava/lang/String;->toLowerCase(Ljava/util/Locale;)Ljava/lang/String;

    .line 42
    .line 43
    .line 44
    move-result-object v0

    .line 45
    :cond_1
    move-object v10, v0

    .line 46
    iget-object v0, v1, Lbhw;->e:Ljava/util/HashMap;

    .line 47
    .line 48
    invoke-virtual {v0}, Ljava/util/HashMap;->keySet()Ljava/util/Set;

    .line 49
    .line 50
    .line 51
    move-result-object v0

    .line 52
    invoke-interface {v0}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 53
    .line 54
    .line 55
    move-result-object v11

    .line 56
    :goto_1
    invoke-interface {v11}, Ljava/util/Iterator;->hasNext()Z

    .line 57
    .line 58
    .line 59
    move-result v0

    .line 60
    if-eqz v0, :cond_9

    .line 61
    .line 62
    invoke-interface {v11}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 63
    .line 64
    .line 65
    move-result-object v0

    .line 66
    check-cast v0, Ljava/lang/String;

    .line 67
    .line 68
    sget-object v12, Ljava/util/Locale;->ROOT:Ljava/util/Locale;

    .line 69
    .line 70
    invoke-virtual {v0, v12}, Ljava/lang/String;->toLowerCase(Ljava/util/Locale;)Ljava/lang/String;

    .line 71
    .line 72
    .line 73
    move-result-object v12

    .line 74
    if-nez v6, :cond_2

    .line 75
    .line 76
    invoke-virtual {v12, v10}, Ljava/lang/String;->matches(Ljava/lang/String;)Z

    .line 77
    .line 78
    .line 79
    move-result v12

    .line 80
    if-eqz v12, :cond_5

    .line 81
    .line 82
    :cond_2
    iget-object v12, v1, Lbhw;->e:Ljava/util/HashMap;

    .line 83
    .line 84
    invoke-virtual {v12, v0}, Ljava/util/HashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 85
    .line 86
    .line 87
    move-result-object v0

    .line 88
    check-cast v0, Lbiq;

    .line 89
    .line 90
    if-eqz v0, :cond_5

    .line 91
    .line 92
    invoke-virtual {v2}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 93
    .line 94
    .line 95
    move-result-object v12

    .line 96
    iget-boolean v13, v0, Lbiq;->a:Z

    .line 97
    .line 98
    iget-object v14, v0, Lbiq;->b:Ljava/lang/String;

    .line 99
    .line 100
    if-nez v13, :cond_3

    .line 101
    .line 102
    const-string v13, "set"

    .line 103
    .line 104
    invoke-virtual {v13, v14}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 105
    .line 106
    .line 107
    move-result-object v13

    .line 108
    goto :goto_2

    .line 109
    :cond_3
    move-object v13, v14

    .line 110
    :goto_2
    :try_start_0
    iget v15, v0, Lbiq;->h:I

    .line 111
    .line 112
    add-int/lit8 v16, v15, -0x1

    .line 113
    .line 114
    if-eqz v15, :cond_4

    .line 115
    .line 116
    packed-switch v16, :pswitch_data_0

    .line 117
    .line 118
    .line 119
    goto/16 :goto_6

    .line 120
    .line 121
    :pswitch_0
    new-array v15, v9, [Ljava/lang/Class;

    .line 122
    .line 123
    sget-object v16, Ljava/lang/Float;->TYPE:Ljava/lang/Class;

    .line 124
    .line 125
    aput-object v16, v15, v8

    .line 126
    .line 127
    invoke-virtual {v12, v13, v15}, Ljava/lang/Class;->getMethod(Ljava/lang/String;[Ljava/lang/Class;)Ljava/lang/reflect/Method;

    .line 128
    .line 129
    .line 130
    move-result-object v15

    .line 131
    iget v0, v0, Lbiq;->d:F

    .line 132
    .line 133
    invoke-static {v0}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 134
    .line 135
    .line 136
    move-result-object v0
    :try_end_0
    .catch Ljava/lang/NoSuchMethodException; {:try_start_0 .. :try_end_0} :catch_5
    .catch Ljava/lang/IllegalAccessException; {:try_start_0 .. :try_end_0} :catch_4
    .catch Ljava/lang/reflect/InvocationTargetException; {:try_start_0 .. :try_end_0} :catch_3

    .line 137
    move/from16 v16, v8

    .line 138
    .line 139
    :try_start_1
    new-array v8, v9, [Ljava/lang/Object;

    .line 140
    .line 141
    aput-object v0, v8, v16

    .line 142
    .line 143
    invoke-virtual {v15, v2, v8}, Ljava/lang/reflect/Method;->invoke(Ljava/lang/Object;[Ljava/lang/Object;)Ljava/lang/Object;

    .line 144
    .line 145
    .line 146
    goto/16 :goto_7

    .line 147
    .line 148
    :pswitch_1
    move/from16 v16, v8

    .line 149
    .line 150
    new-array v8, v9, [Ljava/lang/Class;

    .line 151
    .line 152
    sget-object v15, Ljava/lang/Boolean;->TYPE:Ljava/lang/Class;

    .line 153
    .line 154
    aput-object v15, v8, v16

    .line 155
    .line 156
    invoke-virtual {v12, v13, v8}, Ljava/lang/Class;->getMethod(Ljava/lang/String;[Ljava/lang/Class;)Ljava/lang/reflect/Method;

    .line 157
    .line 158
    .line 159
    move-result-object v8

    .line 160
    iget-boolean v0, v0, Lbiq;->f:Z

    .line 161
    .line 162
    invoke-static {v0}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 163
    .line 164
    .line 165
    move-result-object v0

    .line 166
    new-array v15, v9, [Ljava/lang/Object;

    .line 167
    .line 168
    aput-object v0, v15, v16

    .line 169
    .line 170
    invoke-virtual {v8, v2, v15}, Ljava/lang/reflect/Method;->invoke(Ljava/lang/Object;[Ljava/lang/Object;)Ljava/lang/Object;

    .line 171
    .line 172
    .line 173
    goto/16 :goto_7

    .line 174
    .line 175
    :pswitch_2
    move/from16 v16, v8

    .line 176
    .line 177
    new-array v8, v9, [Ljava/lang/Class;

    .line 178
    .line 179
    const-class v15, Ljava/lang/CharSequence;

    .line 180
    .line 181
    aput-object v15, v8, v16

    .line 182
    .line 183
    invoke-virtual {v12, v13, v8}, Ljava/lang/Class;->getMethod(Ljava/lang/String;[Ljava/lang/Class;)Ljava/lang/reflect/Method;

    .line 184
    .line 185
    .line 186
    move-result-object v8

    .line 187
    iget-object v0, v0, Lbiq;->e:Ljava/lang/String;

    .line 188
    .line 189
    new-array v15, v9, [Ljava/lang/Object;

    .line 190
    .line 191
    aput-object v0, v15, v16

    .line 192
    .line 193
    invoke-virtual {v8, v2, v15}, Ljava/lang/reflect/Method;->invoke(Ljava/lang/Object;[Ljava/lang/Object;)Ljava/lang/Object;

    .line 194
    .line 195
    .line 196
    goto/16 :goto_7

    .line 197
    .line 198
    :pswitch_3
    move/from16 v16, v8

    .line 199
    .line 200
    new-array v8, v9, [Ljava/lang/Class;

    .line 201
    .line 202
    const-class v15, Landroid/graphics/drawable/Drawable;

    .line 203
    .line 204
    aput-object v15, v8, v16

    .line 205
    .line 206
    invoke-virtual {v12, v13, v8}, Ljava/lang/Class;->getMethod(Ljava/lang/String;[Ljava/lang/Class;)Ljava/lang/reflect/Method;

    .line 207
    .line 208
    .line 209
    move-result-object v8

    .line 210
    new-instance v15, Landroid/graphics/drawable/ColorDrawable;

    .line 211
    .line 212
    invoke-direct {v15}, Landroid/graphics/drawable/ColorDrawable;-><init>()V

    .line 213
    .line 214
    .line 215
    iget v0, v0, Lbiq;->g:I

    .line 216
    .line 217
    invoke-virtual {v15, v0}, Landroid/graphics/drawable/ColorDrawable;->setColor(I)V

    .line 218
    .line 219
    .line 220
    new-array v0, v9, [Ljava/lang/Object;

    .line 221
    .line 222
    aput-object v15, v0, v16

    .line 223
    .line 224
    invoke-virtual {v8, v2, v0}, Ljava/lang/reflect/Method;->invoke(Ljava/lang/Object;[Ljava/lang/Object;)Ljava/lang/Object;

    .line 225
    .line 226
    .line 227
    goto/16 :goto_7

    .line 228
    .line 229
    :pswitch_4
    move/from16 v16, v8

    .line 230
    .line 231
    new-array v8, v9, [Ljava/lang/Class;

    .line 232
    .line 233
    sget-object v15, Ljava/lang/Integer;->TYPE:Ljava/lang/Class;

    .line 234
    .line 235
    aput-object v15, v8, v16

    .line 236
    .line 237
    invoke-virtual {v12, v13, v8}, Ljava/lang/Class;->getMethod(Ljava/lang/String;[Ljava/lang/Class;)Ljava/lang/reflect/Method;

    .line 238
    .line 239
    .line 240
    move-result-object v8

    .line 241
    iget v0, v0, Lbiq;->g:I

    .line 242
    .line 243
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 244
    .line 245
    .line 246
    move-result-object v0

    .line 247
    new-array v15, v9, [Ljava/lang/Object;

    .line 248
    .line 249
    aput-object v0, v15, v16

    .line 250
    .line 251
    invoke-virtual {v8, v2, v15}, Ljava/lang/reflect/Method;->invoke(Ljava/lang/Object;[Ljava/lang/Object;)Ljava/lang/Object;

    .line 252
    .line 253
    .line 254
    goto/16 :goto_7

    .line 255
    .line 256
    :pswitch_5
    move/from16 v16, v8

    .line 257
    .line 258
    new-array v8, v9, [Ljava/lang/Class;

    .line 259
    .line 260
    sget-object v15, Ljava/lang/Float;->TYPE:Ljava/lang/Class;

    .line 261
    .line 262
    aput-object v15, v8, v16

    .line 263
    .line 264
    invoke-virtual {v12, v13, v8}, Ljava/lang/Class;->getMethod(Ljava/lang/String;[Ljava/lang/Class;)Ljava/lang/reflect/Method;

    .line 265
    .line 266
    .line 267
    move-result-object v8

    .line 268
    iget v0, v0, Lbiq;->d:F

    .line 269
    .line 270
    invoke-static {v0}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 271
    .line 272
    .line 273
    move-result-object v0

    .line 274
    new-array v15, v9, [Ljava/lang/Object;

    .line 275
    .line 276
    aput-object v0, v15, v16

    .line 277
    .line 278
    invoke-virtual {v8, v2, v15}, Ljava/lang/reflect/Method;->invoke(Ljava/lang/Object;[Ljava/lang/Object;)Ljava/lang/Object;

    .line 279
    .line 280
    .line 281
    goto/16 :goto_7

    .line 282
    .line 283
    :pswitch_6
    move/from16 v16, v8

    .line 284
    .line 285
    new-array v8, v9, [Ljava/lang/Class;

    .line 286
    .line 287
    sget-object v15, Ljava/lang/Integer;->TYPE:Ljava/lang/Class;

    .line 288
    .line 289
    aput-object v15, v8, v16

    .line 290
    .line 291
    invoke-virtual {v12, v13, v8}, Ljava/lang/Class;->getMethod(Ljava/lang/String;[Ljava/lang/Class;)Ljava/lang/reflect/Method;

    .line 292
    .line 293
    .line 294
    move-result-object v8

    .line 295
    iget v0, v0, Lbiq;->c:I

    .line 296
    .line 297
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 298
    .line 299
    .line 300
    move-result-object v0

    .line 301
    new-array v15, v9, [Ljava/lang/Object;

    .line 302
    .line 303
    aput-object v0, v15, v16

    .line 304
    .line 305
    invoke-virtual {v8, v2, v15}, Ljava/lang/reflect/Method;->invoke(Ljava/lang/Object;[Ljava/lang/Object;)Ljava/lang/Object;

    .line 306
    .line 307
    .line 308
    goto :goto_7

    .line 309
    :cond_4
    move/from16 v16, v8

    .line 310
    .line 311
    throw v7
    :try_end_1
    .catch Ljava/lang/NoSuchMethodException; {:try_start_1 .. :try_end_1} :catch_2
    .catch Ljava/lang/IllegalAccessException; {:try_start_1 .. :try_end_1} :catch_1
    .catch Ljava/lang/reflect/InvocationTargetException; {:try_start_1 .. :try_end_1} :catch_0

    .line 312
    :catch_0
    move-exception v0

    .line 313
    goto :goto_3

    .line 314
    :catch_1
    move-exception v0

    .line 315
    goto :goto_4

    .line 316
    :catch_2
    move-exception v0

    .line 317
    goto :goto_5

    .line 318
    :catch_3
    move-exception v0

    .line 319
    move/from16 v16, v8

    .line 320
    .line 321
    :goto_3
    new-instance v8, Ljava/lang/StringBuilder;

    .line 322
    .line 323
    invoke-direct {v8, v4}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 324
    .line 325
    .line 326
    invoke-virtual {v8, v14}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 327
    .line 328
    .line 329
    invoke-virtual {v8, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 330
    .line 331
    .line 332
    invoke-virtual {v12}, Ljava/lang/Class;->getName()Ljava/lang/String;

    .line 333
    .line 334
    .line 335
    move-result-object v12

    .line 336
    invoke-virtual {v8, v12}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 337
    .line 338
    .line 339
    invoke-virtual {v8}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 340
    .line 341
    .line 342
    move-result-object v8

    .line 343
    invoke-static {v5, v8, v0}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I

    .line 344
    .line 345
    .line 346
    goto :goto_7

    .line 347
    :catch_4
    move-exception v0

    .line 348
    move/from16 v16, v8

    .line 349
    .line 350
    :goto_4
    new-instance v8, Ljava/lang/StringBuilder;

    .line 351
    .line 352
    invoke-direct {v8, v4}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 353
    .line 354
    .line 355
    invoke-virtual {v8, v14}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 356
    .line 357
    .line 358
    invoke-virtual {v8, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 359
    .line 360
    .line 361
    invoke-virtual {v12}, Ljava/lang/Class;->getName()Ljava/lang/String;

    .line 362
    .line 363
    .line 364
    move-result-object v12

    .line 365
    invoke-virtual {v8, v12}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 366
    .line 367
    .line 368
    invoke-virtual {v8}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 369
    .line 370
    .line 371
    move-result-object v8

    .line 372
    invoke-static {v5, v8, v0}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I

    .line 373
    .line 374
    .line 375
    goto :goto_7

    .line 376
    :catch_5
    move-exception v0

    .line 377
    move/from16 v16, v8

    .line 378
    .line 379
    :goto_5
    new-instance v8, Ljava/lang/StringBuilder;

    .line 380
    .line 381
    invoke-direct {v8}, Ljava/lang/StringBuilder;-><init>()V

    .line 382
    .line 383
    .line 384
    invoke-virtual {v12}, Ljava/lang/Class;->getName()Ljava/lang/String;

    .line 385
    .line 386
    .line 387
    move-result-object v12

    .line 388
    invoke-virtual {v8, v12}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 389
    .line 390
    .line 391
    const-string v12, " must have a method "

    .line 392
    .line 393
    invoke-virtual {v8, v12}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 394
    .line 395
    .line 396
    invoke-virtual {v8, v13}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 397
    .line 398
    .line 399
    invoke-virtual {v8}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 400
    .line 401
    .line 402
    move-result-object v8

    .line 403
    invoke-static {v5, v8, v0}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I

    .line 404
    .line 405
    .line 406
    goto :goto_7

    .line 407
    :cond_5
    :goto_6
    move/from16 v16, v8

    .line 408
    .line 409
    :goto_7
    move/from16 v8, v16

    .line 410
    .line 411
    goto/16 :goto_1

    .line 412
    .line 413
    :cond_6
    iget-object v3, v1, Lbhw;->l:Ljava/util/HashMap;

    .line 414
    .line 415
    invoke-virtual {v3, v0}, Ljava/util/HashMap;->containsKey(Ljava/lang/Object;)Z

    .line 416
    .line 417
    .line 418
    move-result v3

    .line 419
    if-eqz v3, :cond_7

    .line 420
    .line 421
    iget-object v3, v1, Lbhw;->l:Ljava/util/HashMap;

    .line 422
    .line 423
    invoke-virtual {v3, v0}, Ljava/util/HashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 424
    .line 425
    .line 426
    move-result-object v3

    .line 427
    check-cast v3, Ljava/lang/reflect/Method;

    .line 428
    .line 429
    if-eqz v3, :cond_9

    .line 430
    .line 431
    goto :goto_8

    .line 432
    :cond_7
    move-object v3, v7

    .line 433
    :goto_8
    const-string v4, "KeyTrigger"

    .line 434
    .line 435
    const/16 v5, 0x20

    .line 436
    .line 437
    const-string v6, "\"on class "

    .line 438
    .line 439
    if-nez v3, :cond_8

    .line 440
    .line 441
    :try_start_2
    invoke-virtual {v2}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 442
    .line 443
    .line 444
    move-result-object v3

    .line 445
    invoke-virtual {v3, v0, v7}, Ljava/lang/Class;->getMethod(Ljava/lang/String;[Ljava/lang/Class;)Ljava/lang/reflect/Method;

    .line 446
    .line 447
    .line 448
    move-result-object v3

    .line 449
    iget-object v8, v1, Lbhw;->l:Ljava/util/HashMap;

    .line 450
    .line 451
    invoke-virtual {v8, v0, v3}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    :try_end_2
    .catch Ljava/lang/NoSuchMethodException; {:try_start_2 .. :try_end_2} :catch_6

    .line 452
    .line 453
    .line 454
    goto :goto_9

    .line 455
    :catch_6
    iget-object v1, v1, Lbhw;->l:Ljava/util/HashMap;

    .line 456
    .line 457
    invoke-virtual {v1, v0, v7}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 458
    .line 459
    .line 460
    new-instance v1, Ljava/lang/StringBuilder;

    .line 461
    .line 462
    const-string v3, "Could not find method \""

    .line 463
    .line 464
    invoke-direct {v1, v3}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 465
    .line 466
    .line 467
    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 468
    .line 469
    .line 470
    invoke-virtual {v1, v6}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 471
    .line 472
    .line 473
    invoke-virtual {v2}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 474
    .line 475
    .line 476
    move-result-object v0

    .line 477
    invoke-virtual {v0}, Ljava/lang/Class;->getSimpleName()Ljava/lang/String;

    .line 478
    .line 479
    .line 480
    move-result-object v0

    .line 481
    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 482
    .line 483
    .line 484
    invoke-virtual {v1, v5}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 485
    .line 486
    .line 487
    invoke-static {v2}, Lbhi;->b(Landroid/view/View;)Ljava/lang/String;

    .line 488
    .line 489
    .line 490
    move-result-object v0

    .line 491
    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 492
    .line 493
    .line 494
    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 495
    .line 496
    .line 497
    move-result-object v0

    .line 498
    invoke-static {v4, v0}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;)I

    .line 499
    .line 500
    .line 501
    goto :goto_a

    .line 502
    :cond_8
    :goto_9
    :try_start_3
    invoke-virtual {v3, v2, v7}, Ljava/lang/reflect/Method;->invoke(Ljava/lang/Object;[Ljava/lang/Object;)Ljava/lang/Object;
    :try_end_3
    .catch Ljava/lang/Exception; {:try_start_3 .. :try_end_3} :catch_7

    .line 503
    .line 504
    .line 505
    goto :goto_a

    .line 506
    :catch_7
    new-instance v0, Ljava/lang/StringBuilder;

    .line 507
    .line 508
    const-string v3, "Exception in call \""

    .line 509
    .line 510
    invoke-direct {v0, v3}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 511
    .line 512
    .line 513
    iget-object v1, v1, Lbhw;->m:Ljava/lang/String;

    .line 514
    .line 515
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 516
    .line 517
    .line 518
    invoke-virtual {v0, v6}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 519
    .line 520
    .line 521
    invoke-virtual {v2}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 522
    .line 523
    .line 524
    move-result-object v1

    .line 525
    invoke-virtual {v1}, Ljava/lang/Class;->getSimpleName()Ljava/lang/String;

    .line 526
    .line 527
    .line 528
    move-result-object v1

    .line 529
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 530
    .line 531
    .line 532
    invoke-virtual {v0, v5}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 533
    .line 534
    .line 535
    invoke-static {v2}, Lbhi;->b(Landroid/view/View;)Ljava/lang/String;

    .line 536
    .line 537
    .line 538
    move-result-object v1

    .line 539
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 540
    .line 541
    .line 542
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 543
    .line 544
    .line 545
    move-result-object v0

    .line 546
    invoke-static {v4, v0}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;)I

    .line 547
    .line 548
    .line 549
    :cond_9
    :goto_a
    return-void

    .line 550
    nop

    .line 551
    :pswitch_data_0
    .packed-switch 0x0
        :pswitch_6
        :pswitch_5
        :pswitch_4
        :pswitch_3
        :pswitch_2
        :pswitch_1
        :pswitch_0
        :pswitch_6
    .end packed-switch
.end method

.method private static final i(Landroid/graphics/RectF;Landroid/view/View;Z)V
    .locals 1

    .line 1
    invoke-virtual {p1}, Landroid/view/View;->getTop()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    int-to-float v0, v0

    .line 6
    iput v0, p0, Landroid/graphics/RectF;->top:F

    .line 7
    .line 8
    invoke-virtual {p1}, Landroid/view/View;->getBottom()I

    .line 9
    .line 10
    .line 11
    move-result v0

    .line 12
    int-to-float v0, v0

    .line 13
    iput v0, p0, Landroid/graphics/RectF;->bottom:F

    .line 14
    .line 15
    invoke-virtual {p1}, Landroid/view/View;->getLeft()I

    .line 16
    .line 17
    .line 18
    move-result v0

    .line 19
    int-to-float v0, v0

    .line 20
    iput v0, p0, Landroid/graphics/RectF;->left:F

    .line 21
    .line 22
    invoke-virtual {p1}, Landroid/view/View;->getRight()I

    .line 23
    .line 24
    .line 25
    move-result v0

    .line 26
    int-to-float v0, v0

    .line 27
    iput v0, p0, Landroid/graphics/RectF;->right:F

    .line 28
    .line 29
    if-eqz p2, :cond_0

    .line 30
    .line 31
    invoke-virtual {p1}, Landroid/view/View;->getMatrix()Landroid/graphics/Matrix;

    .line 32
    .line 33
    .line 34
    move-result-object p1

    .line 35
    invoke-virtual {p1, p0}, Landroid/graphics/Matrix;->mapRect(Landroid/graphics/RectF;)Z

    .line 36
    .line 37
    .line 38
    :cond_0
    return-void
.end method


# virtual methods
.method public final a()Lbhk;
    .locals 2

    .line 1
    new-instance v0, Lbhw;

    .line 2
    .line 3
    invoke-direct {v0}, Lbhw;-><init>()V

    .line 4
    .line 5
    .line 6
    invoke-super {v0, p0}, Lbhk;->f(Lbhk;)V

    .line 7
    .line 8
    .line 9
    iget v1, p0, Lbhw;->u:I

    .line 10
    .line 11
    iput v1, v0, Lbhw;->u:I

    .line 12
    .line 13
    iget-object v1, p0, Lbhw;->m:Ljava/lang/String;

    .line 14
    .line 15
    iput-object v1, v0, Lbhw;->m:Ljava/lang/String;

    .line 16
    .line 17
    iget v1, p0, Lbhw;->n:I

    .line 18
    .line 19
    iput v1, v0, Lbhw;->n:I

    .line 20
    .line 21
    iget-object v1, p0, Lbhw;->o:Ljava/lang/String;

    .line 22
    .line 23
    iput-object v1, v0, Lbhw;->o:Ljava/lang/String;

    .line 24
    .line 25
    iget-object v1, p0, Lbhw;->p:Ljava/lang/String;

    .line 26
    .line 27
    iput-object v1, v0, Lbhw;->p:Ljava/lang/String;

    .line 28
    .line 29
    iget v1, p0, Lbhw;->q:I

    .line 30
    .line 31
    iput v1, v0, Lbhw;->q:I

    .line 32
    .line 33
    iget v1, p0, Lbhw;->r:I

    .line 34
    .line 35
    iput v1, v0, Lbhw;->r:I

    .line 36
    .line 37
    iget-object v1, p0, Lbhw;->v:Landroid/view/View;

    .line 38
    .line 39
    iput-object v1, v0, Lbhw;->v:Landroid/view/View;

    .line 40
    .line 41
    iget v1, p0, Lbhw;->f:F

    .line 42
    .line 43
    iput v1, v0, Lbhw;->f:F

    .line 44
    .line 45
    iget-boolean v1, p0, Lbhw;->w:Z

    .line 46
    .line 47
    iput-boolean v1, v0, Lbhw;->w:Z

    .line 48
    .line 49
    iget-boolean v1, p0, Lbhw;->x:Z

    .line 50
    .line 51
    iput-boolean v1, v0, Lbhw;->x:Z

    .line 52
    .line 53
    iget-boolean v1, p0, Lbhw;->y:Z

    .line 54
    .line 55
    iput-boolean v1, v0, Lbhw;->y:Z

    .line 56
    .line 57
    iget v1, p0, Lbhw;->s:F

    .line 58
    .line 59
    iput v1, v0, Lbhw;->s:F

    .line 60
    .line 61
    iget v1, p0, Lbhw;->z:F

    .line 62
    .line 63
    iput v1, v0, Lbhw;->z:F

    .line 64
    .line 65
    iget-boolean v1, p0, Lbhw;->t:Z

    .line 66
    .line 67
    iput-boolean v1, v0, Lbhw;->t:Z

    .line 68
    .line 69
    iget-object v1, p0, Lbhw;->j:Landroid/graphics/RectF;

    .line 70
    .line 71
    iput-object v1, v0, Lbhw;->j:Landroid/graphics/RectF;

    .line 72
    .line 73
    iget-object v1, p0, Lbhw;->k:Landroid/graphics/RectF;

    .line 74
    .line 75
    iput-object v1, v0, Lbhw;->k:Landroid/graphics/RectF;

    .line 76
    .line 77
    iget-object p0, p0, Lbhw;->l:Ljava/util/HashMap;

    .line 78
    .line 79
    iput-object p0, v0, Lbhw;->l:Ljava/util/HashMap;

    .line 80
    .line 81
    return-object v0
.end method

.method public final b(Ljava/util/HashMap;)V
    .locals 0

    .line 1
    return-void
.end method

.method public final c(Ljava/util/HashSet;)V
    .locals 0

    .line 1
    return-void
.end method

.method public final bridge synthetic clone()Ljava/lang/Object;
    .locals 0

    .line 1
    invoke-virtual {p0}, Lbhw;->a()Lbhk;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method

.method public final d(Landroid/content/Context;Landroid/util/AttributeSet;)V
    .locals 5

    .line 1
    sget-object v0, Lbjh;->i:[I

    .line 2
    .line 3
    invoke-virtual {p1, p2, v0}, Landroid/content/Context;->obtainStyledAttributes(Landroid/util/AttributeSet;[I)Landroid/content/res/TypedArray;

    .line 4
    .line 5
    .line 6
    move-result-object p1

    .line 7
    sget-object p2, Lbhv;->a:Landroid/util/SparseIntArray;

    .line 8
    .line 9
    invoke-virtual {p1}, Landroid/content/res/TypedArray;->getIndexCount()I

    .line 10
    .line 11
    .line 12
    move-result p2

    .line 13
    const/4 v0, 0x0

    .line 14
    :goto_0
    if-ge v0, p2, :cond_3

    .line 15
    .line 16
    invoke-virtual {p1, v0}, Landroid/content/res/TypedArray;->getIndex(I)I

    .line 17
    .line 18
    .line 19
    move-result v1

    .line 20
    sget-object v2, Lbhv;->a:Landroid/util/SparseIntArray;

    .line 21
    .line 22
    invoke-virtual {v2, v1}, Landroid/util/SparseIntArray;->get(I)I

    .line 23
    .line 24
    .line 25
    move-result v3

    .line 26
    packed-switch v3, :pswitch_data_0

    .line 27
    .line 28
    .line 29
    :pswitch_0
    new-instance v3, Ljava/lang/StringBuilder;

    .line 30
    .line 31
    const-string v4, "unused attribute 0x"

    .line 32
    .line 33
    invoke-direct {v3, v4}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 34
    .line 35
    .line 36
    invoke-static {v1}, Ljava/lang/Integer;->toHexString(I)Ljava/lang/String;

    .line 37
    .line 38
    .line 39
    move-result-object v4

    .line 40
    invoke-virtual {v3, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 41
    .line 42
    .line 43
    const-string v4, "   "

    .line 44
    .line 45
    invoke-virtual {v3, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 46
    .line 47
    .line 48
    invoke-virtual {v2, v1}, Landroid/util/SparseIntArray;->get(I)I

    .line 49
    .line 50
    .line 51
    move-result v1

    .line 52
    invoke-virtual {v3, v1}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 53
    .line 54
    .line 55
    invoke-virtual {v3}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 56
    .line 57
    .line 58
    move-result-object v1

    .line 59
    const-string v2, "KeyTrigger"

    .line 60
    .line 61
    invoke-static {v2, v1}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;)I

    .line 62
    .line 63
    .line 64
    goto/16 :goto_1

    .line 65
    .line 66
    :pswitch_1
    iget v2, p0, Lbhw;->h:I

    .line 67
    .line 68
    invoke-virtual {p1, v1, v2}, Landroid/content/res/TypedArray;->getResourceId(II)I

    .line 69
    .line 70
    .line 71
    move-result v1

    .line 72
    iput v1, p0, Lbhw;->h:I

    .line 73
    .line 74
    goto/16 :goto_1

    .line 75
    .line 76
    :pswitch_2
    iget v2, p0, Lbhw;->g:I

    .line 77
    .line 78
    invoke-virtual {p1, v1, v2}, Landroid/content/res/TypedArray;->getResourceId(II)I

    .line 79
    .line 80
    .line 81
    move-result v1

    .line 82
    iput v1, p0, Lbhw;->g:I

    .line 83
    .line 84
    goto/16 :goto_1

    .line 85
    .line 86
    :pswitch_3
    iget v2, p0, Lbhw;->i:I

    .line 87
    .line 88
    invoke-virtual {p1, v1, v2}, Landroid/content/res/TypedArray;->getResourceId(II)I

    .line 89
    .line 90
    .line 91
    move-result v1

    .line 92
    iput v1, p0, Lbhw;->i:I

    .line 93
    .line 94
    goto/16 :goto_1

    .line 95
    .line 96
    :pswitch_4
    iget v2, p0, Lbhw;->n:I

    .line 97
    .line 98
    invoke-virtual {p1, v1, v2}, Landroid/content/res/TypedArray;->getResourceId(II)I

    .line 99
    .line 100
    .line 101
    move-result v1

    .line 102
    iput v1, p0, Lbhw;->n:I

    .line 103
    .line 104
    goto/16 :goto_1

    .line 105
    .line 106
    :pswitch_5
    iget-boolean v2, p0, Lbhw;->t:Z

    .line 107
    .line 108
    invoke-virtual {p1, v1, v2}, Landroid/content/res/TypedArray;->getBoolean(IZ)Z

    .line 109
    .line 110
    .line 111
    move-result v1

    .line 112
    iput-boolean v1, p0, Lbhw;->t:Z

    .line 113
    .line 114
    goto/16 :goto_1

    .line 115
    .line 116
    :pswitch_6
    iget v2, p0, Lbhw;->r:I

    .line 117
    .line 118
    invoke-virtual {p1, v1, v2}, Landroid/content/res/TypedArray;->getResourceId(II)I

    .line 119
    .line 120
    .line 121
    move-result v1

    .line 122
    iput v1, p0, Lbhw;->r:I

    .line 123
    .line 124
    goto :goto_1

    .line 125
    :pswitch_7
    iget v2, p0, Lbhw;->a:I

    .line 126
    .line 127
    invoke-virtual {p1, v1, v2}, Landroid/content/res/TypedArray;->getInteger(II)I

    .line 128
    .line 129
    .line 130
    move-result v1

    .line 131
    iput v1, p0, Lbhw;->a:I

    .line 132
    .line 133
    int-to-float v1, v1

    .line 134
    const/high16 v2, 0x3f000000    # 0.5f

    .line 135
    .line 136
    add-float/2addr v1, v2

    .line 137
    const/high16 v2, 0x42c80000    # 100.0f

    .line 138
    .line 139
    div-float/2addr v1, v2

    .line 140
    iput v1, p0, Lbhw;->s:F

    .line 141
    .line 142
    goto :goto_1

    .line 143
    :pswitch_8
    sget-boolean v2, Lbig;->a:Z

    .line 144
    .line 145
    if-eqz v2, :cond_0

    .line 146
    .line 147
    iget v2, p0, Lbhw;->b:I

    .line 148
    .line 149
    invoke-virtual {p1, v1, v2}, Landroid/content/res/TypedArray;->getResourceId(II)I

    .line 150
    .line 151
    .line 152
    move-result v2

    .line 153
    iput v2, p0, Lbhw;->b:I

    .line 154
    .line 155
    const/4 v3, -0x1

    .line 156
    if-ne v2, v3, :cond_2

    .line 157
    .line 158
    invoke-virtual {p1, v1}, Landroid/content/res/TypedArray;->getString(I)Ljava/lang/String;

    .line 159
    .line 160
    .line 161
    move-result-object v1

    .line 162
    iput-object v1, p0, Lbhw;->c:Ljava/lang/String;

    .line 163
    .line 164
    goto :goto_1

    .line 165
    :cond_0
    invoke-virtual {p1, v1}, Landroid/content/res/TypedArray;->peekValue(I)Landroid/util/TypedValue;

    .line 166
    .line 167
    .line 168
    move-result-object v2

    .line 169
    iget v2, v2, Landroid/util/TypedValue;->type:I

    .line 170
    .line 171
    const/4 v3, 0x3

    .line 172
    if-ne v2, v3, :cond_1

    .line 173
    .line 174
    invoke-virtual {p1, v1}, Landroid/content/res/TypedArray;->getString(I)Ljava/lang/String;

    .line 175
    .line 176
    .line 177
    move-result-object v1

    .line 178
    iput-object v1, p0, Lbhw;->c:Ljava/lang/String;

    .line 179
    .line 180
    goto :goto_1

    .line 181
    :cond_1
    iget v2, p0, Lbhw;->b:I

    .line 182
    .line 183
    invoke-virtual {p1, v1, v2}, Landroid/content/res/TypedArray;->getResourceId(II)I

    .line 184
    .line 185
    .line 186
    move-result v1

    .line 187
    iput v1, p0, Lbhw;->b:I

    .line 188
    .line 189
    goto :goto_1

    .line 190
    :pswitch_9
    iget v2, p0, Lbhw;->q:I

    .line 191
    .line 192
    invoke-virtual {p1, v1, v2}, Landroid/content/res/TypedArray;->getResourceId(II)I

    .line 193
    .line 194
    .line 195
    move-result v1

    .line 196
    iput v1, p0, Lbhw;->q:I

    .line 197
    .line 198
    goto :goto_1

    .line 199
    :pswitch_a
    iget v2, p0, Lbhw;->f:F

    .line 200
    .line 201
    invoke-virtual {p1, v1, v2}, Landroid/content/res/TypedArray;->getFloat(IF)F

    .line 202
    .line 203
    .line 204
    move-result v1

    .line 205
    iput v1, p0, Lbhw;->f:F

    .line 206
    .line 207
    goto :goto_1

    .line 208
    :pswitch_b
    invoke-virtual {p1, v1}, Landroid/content/res/TypedArray;->getString(I)Ljava/lang/String;

    .line 209
    .line 210
    .line 211
    move-result-object v1

    .line 212
    iput-object v1, p0, Lbhw;->m:Ljava/lang/String;

    .line 213
    .line 214
    goto :goto_1

    .line 215
    :pswitch_c
    invoke-virtual {p1, v1}, Landroid/content/res/TypedArray;->getString(I)Ljava/lang/String;

    .line 216
    .line 217
    .line 218
    move-result-object v1

    .line 219
    iput-object v1, p0, Lbhw;->p:Ljava/lang/String;

    .line 220
    .line 221
    goto :goto_1

    .line 222
    :pswitch_d
    invoke-virtual {p1, v1}, Landroid/content/res/TypedArray;->getString(I)Ljava/lang/String;

    .line 223
    .line 224
    .line 225
    move-result-object v1

    .line 226
    iput-object v1, p0, Lbhw;->o:Ljava/lang/String;

    .line 227
    .line 228
    :cond_2
    :goto_1
    add-int/lit8 v0, v0, 0x1

    .line 229
    .line 230
    goto/16 :goto_0

    .line 231
    .line 232
    :cond_3
    return-void

    .line 233
    :pswitch_data_0
    .packed-switch 0x1
        :pswitch_d
        :pswitch_c
        :pswitch_0
        :pswitch_b
        :pswitch_a
        :pswitch_9
        :pswitch_8
        :pswitch_7
        :pswitch_6
        :pswitch_5
        :pswitch_4
        :pswitch_3
        :pswitch_2
        :pswitch_1
    .end packed-switch
.end method

.method public final g(FLandroid/view/View;)V
    .locals 9

    .line 1
    iget v0, p0, Lbhw;->r:I

    .line 2
    .line 3
    const/4 v1, 0x1

    .line 4
    const/4 v2, 0x0

    .line 5
    const/4 v3, -0x1

    .line 6
    if-eq v0, v3, :cond_6

    .line 7
    .line 8
    iget-object v0, p0, Lbhw;->v:Landroid/view/View;

    .line 9
    .line 10
    if-nez v0, :cond_0

    .line 11
    .line 12
    invoke-virtual {p2}, Landroid/view/View;->getParent()Landroid/view/ViewParent;

    .line 13
    .line 14
    .line 15
    move-result-object v0

    .line 16
    check-cast v0, Landroid/view/ViewGroup;

    .line 17
    .line 18
    iget v4, p0, Lbhw;->r:I

    .line 19
    .line 20
    invoke-virtual {v0, v4}, Landroid/view/ViewGroup;->findViewById(I)Landroid/view/View;

    .line 21
    .line 22
    .line 23
    move-result-object v0

    .line 24
    iput-object v0, p0, Lbhw;->v:Landroid/view/View;

    .line 25
    .line 26
    :cond_0
    iget-object v4, p0, Lbhw;->j:Landroid/graphics/RectF;

    .line 27
    .line 28
    iget-boolean v5, p0, Lbhw;->t:Z

    .line 29
    .line 30
    invoke-static {v4, v0, v5}, Lbhw;->i(Landroid/graphics/RectF;Landroid/view/View;Z)V

    .line 31
    .line 32
    .line 33
    iget-object v0, p0, Lbhw;->k:Landroid/graphics/RectF;

    .line 34
    .line 35
    iget-boolean v4, p0, Lbhw;->t:Z

    .line 36
    .line 37
    invoke-static {v0, p2, v4}, Lbhw;->i(Landroid/graphics/RectF;Landroid/view/View;Z)V

    .line 38
    .line 39
    .line 40
    iget-object v0, p0, Lbhw;->j:Landroid/graphics/RectF;

    .line 41
    .line 42
    iget-object v4, p0, Lbhw;->k:Landroid/graphics/RectF;

    .line 43
    .line 44
    invoke-virtual {v0, v4}, Landroid/graphics/RectF;->intersect(Landroid/graphics/RectF;)Z

    .line 45
    .line 46
    .line 47
    move-result v0

    .line 48
    iget-boolean v4, p0, Lbhw;->w:Z

    .line 49
    .line 50
    if-eqz v0, :cond_3

    .line 51
    .line 52
    if-eqz v4, :cond_1

    .line 53
    .line 54
    iput-boolean v2, p0, Lbhw;->w:Z

    .line 55
    .line 56
    move v0, v1

    .line 57
    goto :goto_0

    .line 58
    :cond_1
    move v0, v2

    .line 59
    :goto_0
    iget-boolean v4, p0, Lbhw;->y:Z

    .line 60
    .line 61
    if-eqz v4, :cond_2

    .line 62
    .line 63
    iput-boolean v2, p0, Lbhw;->y:Z

    .line 64
    .line 65
    move v4, v1

    .line 66
    goto :goto_1

    .line 67
    :cond_2
    move v4, v2

    .line 68
    :goto_1
    iput-boolean v1, p0, Lbhw;->x:Z

    .line 69
    .line 70
    move v5, v4

    .line 71
    move v4, v2

    .line 72
    goto/16 :goto_7

    .line 73
    .line 74
    :cond_3
    if-nez v4, :cond_4

    .line 75
    .line 76
    iput-boolean v1, p0, Lbhw;->w:Z

    .line 77
    .line 78
    move v0, v1

    .line 79
    goto :goto_2

    .line 80
    :cond_4
    move v0, v2

    .line 81
    :goto_2
    iget-boolean v4, p0, Lbhw;->x:Z

    .line 82
    .line 83
    if-eqz v4, :cond_5

    .line 84
    .line 85
    iput-boolean v2, p0, Lbhw;->x:Z

    .line 86
    .line 87
    move v4, v1

    .line 88
    goto :goto_3

    .line 89
    :cond_5
    move v4, v2

    .line 90
    :goto_3
    iput-boolean v1, p0, Lbhw;->y:Z

    .line 91
    .line 92
    goto/16 :goto_6

    .line 93
    .line 94
    :cond_6
    iget-boolean v0, p0, Lbhw;->w:Z

    .line 95
    .line 96
    iget v4, p0, Lbhw;->s:F

    .line 97
    .line 98
    const/4 v5, 0x0

    .line 99
    if-eqz v0, :cond_7

    .line 100
    .line 101
    sub-float v0, p1, v4

    .line 102
    .line 103
    iget v6, p0, Lbhw;->z:F

    .line 104
    .line 105
    sub-float/2addr v6, v4

    .line 106
    mul-float/2addr v0, v6

    .line 107
    cmpg-float v0, v0, v5

    .line 108
    .line 109
    if-gez v0, :cond_8

    .line 110
    .line 111
    iput-boolean v2, p0, Lbhw;->w:Z

    .line 112
    .line 113
    move v0, v1

    .line 114
    goto :goto_4

    .line 115
    :cond_7
    sub-float v0, p1, v4

    .line 116
    .line 117
    invoke-static {v0}, Ljava/lang/Math;->abs(F)F

    .line 118
    .line 119
    .line 120
    move-result v0

    .line 121
    iget v4, p0, Lbhw;->f:F

    .line 122
    .line 123
    cmpl-float v0, v0, v4

    .line 124
    .line 125
    if-lez v0, :cond_8

    .line 126
    .line 127
    iput-boolean v1, p0, Lbhw;->w:Z

    .line 128
    .line 129
    :cond_8
    move v0, v2

    .line 130
    :goto_4
    iget-boolean v4, p0, Lbhw;->x:Z

    .line 131
    .line 132
    iget v6, p0, Lbhw;->s:F

    .line 133
    .line 134
    if-eqz v4, :cond_9

    .line 135
    .line 136
    sub-float v4, p1, v6

    .line 137
    .line 138
    iget v7, p0, Lbhw;->z:F

    .line 139
    .line 140
    sub-float/2addr v7, v6

    .line 141
    mul-float/2addr v7, v4

    .line 142
    cmpg-float v6, v7, v5

    .line 143
    .line 144
    if-gez v6, :cond_a

    .line 145
    .line 146
    cmpg-float v4, v4, v5

    .line 147
    .line 148
    if-gez v4, :cond_a

    .line 149
    .line 150
    iput-boolean v2, p0, Lbhw;->x:Z

    .line 151
    .line 152
    move v4, v1

    .line 153
    goto :goto_5

    .line 154
    :cond_9
    sub-float v4, p1, v6

    .line 155
    .line 156
    invoke-static {v4}, Ljava/lang/Math;->abs(F)F

    .line 157
    .line 158
    .line 159
    move-result v4

    .line 160
    iget v6, p0, Lbhw;->f:F

    .line 161
    .line 162
    cmpl-float v4, v4, v6

    .line 163
    .line 164
    if-lez v4, :cond_a

    .line 165
    .line 166
    iput-boolean v1, p0, Lbhw;->x:Z

    .line 167
    .line 168
    :cond_a
    move v4, v2

    .line 169
    :goto_5
    iget-boolean v6, p0, Lbhw;->y:Z

    .line 170
    .line 171
    iget v7, p0, Lbhw;->s:F

    .line 172
    .line 173
    if-eqz v6, :cond_b

    .line 174
    .line 175
    sub-float v6, p1, v7

    .line 176
    .line 177
    iget v8, p0, Lbhw;->z:F

    .line 178
    .line 179
    sub-float/2addr v8, v7

    .line 180
    mul-float/2addr v8, v6

    .line 181
    cmpg-float v7, v8, v5

    .line 182
    .line 183
    if-gez v7, :cond_c

    .line 184
    .line 185
    cmpl-float v5, v6, v5

    .line 186
    .line 187
    if-lez v5, :cond_c

    .line 188
    .line 189
    iput-boolean v2, p0, Lbhw;->y:Z

    .line 190
    .line 191
    move v5, v1

    .line 192
    goto :goto_7

    .line 193
    :cond_b
    sub-float v5, p1, v7

    .line 194
    .line 195
    invoke-static {v5}, Ljava/lang/Math;->abs(F)F

    .line 196
    .line 197
    .line 198
    move-result v5

    .line 199
    iget v6, p0, Lbhw;->f:F

    .line 200
    .line 201
    cmpl-float v5, v5, v6

    .line 202
    .line 203
    if-lez v5, :cond_c

    .line 204
    .line 205
    iput-boolean v1, p0, Lbhw;->y:Z

    .line 206
    .line 207
    :cond_c
    :goto_6
    move v5, v2

    .line 208
    :goto_7
    iput p1, p0, Lbhw;->z:F

    .line 209
    .line 210
    if-nez v4, :cond_d

    .line 211
    .line 212
    if-nez v0, :cond_d

    .line 213
    .line 214
    if-eqz v5, :cond_e

    .line 215
    .line 216
    :cond_d
    invoke-virtual {p2}, Landroid/view/View;->getParent()Landroid/view/ViewParent;

    .line 217
    .line 218
    .line 219
    move-result-object p1

    .line 220
    check-cast p1, Lbig;

    .line 221
    .line 222
    iget-object p1, p1, Lbig;->z:Ljava/util/concurrent/CopyOnWriteArrayList;

    .line 223
    .line 224
    if-eqz p1, :cond_e

    .line 225
    .line 226
    invoke-virtual {p1}, Ljava/util/concurrent/CopyOnWriteArrayList;->iterator()Ljava/util/Iterator;

    .line 227
    .line 228
    .line 229
    move-result-object p1

    .line 230
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 231
    .line 232
    .line 233
    move-result v6

    .line 234
    if-eqz v6, :cond_e

    .line 235
    .line 236
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 237
    .line 238
    .line 239
    move-result-object p0

    .line 240
    check-cast p0, Lbhz;

    .line 241
    .line 242
    const/4 p0, 0x0

    .line 243
    throw p0

    .line 244
    :cond_e
    iget p1, p0, Lbhw;->n:I

    .line 245
    .line 246
    if-ne p1, v3, :cond_f

    .line 247
    .line 248
    move-object p1, p2

    .line 249
    goto :goto_8

    .line 250
    :cond_f
    invoke-virtual {p2}, Landroid/view/View;->getParent()Landroid/view/ViewParent;

    .line 251
    .line 252
    .line 253
    move-result-object p1

    .line 254
    check-cast p1, Lbig;

    .line 255
    .line 256
    iget v6, p0, Lbhw;->n:I

    .line 257
    .line 258
    invoke-virtual {p1, v6}, Lbig;->findViewById(I)Landroid/view/View;

    .line 259
    .line 260
    .line 261
    move-result-object p1

    .line 262
    :goto_8
    if-eqz v4, :cond_11

    .line 263
    .line 264
    iget-object v4, p0, Lbhw;->o:Ljava/lang/String;

    .line 265
    .line 266
    if-eqz v4, :cond_10

    .line 267
    .line 268
    invoke-direct {p0, v4, p1}, Lbhw;->h(Ljava/lang/String;Landroid/view/View;)V

    .line 269
    .line 270
    .line 271
    :cond_10
    iget v4, p0, Lbhw;->g:I

    .line 272
    .line 273
    if-eq v4, v3, :cond_11

    .line 274
    .line 275
    invoke-virtual {p2}, Landroid/view/View;->getParent()Landroid/view/ViewParent;

    .line 276
    .line 277
    .line 278
    move-result-object v4

    .line 279
    check-cast v4, Lbig;

    .line 280
    .line 281
    iget v6, p0, Lbhw;->g:I

    .line 282
    .line 283
    new-array v7, v1, [Landroid/view/View;

    .line 284
    .line 285
    aput-object p1, v7, v2

    .line 286
    .line 287
    invoke-virtual {v4, v6, v7}, Lbig;->y(I[Landroid/view/View;)V

    .line 288
    .line 289
    .line 290
    :cond_11
    if-eqz v5, :cond_13

    .line 291
    .line 292
    iget-object v4, p0, Lbhw;->p:Ljava/lang/String;

    .line 293
    .line 294
    if-eqz v4, :cond_12

    .line 295
    .line 296
    invoke-direct {p0, v4, p1}, Lbhw;->h(Ljava/lang/String;Landroid/view/View;)V

    .line 297
    .line 298
    .line 299
    :cond_12
    iget v4, p0, Lbhw;->h:I

    .line 300
    .line 301
    if-eq v4, v3, :cond_13

    .line 302
    .line 303
    invoke-virtual {p2}, Landroid/view/View;->getParent()Landroid/view/ViewParent;

    .line 304
    .line 305
    .line 306
    move-result-object v4

    .line 307
    check-cast v4, Lbig;

    .line 308
    .line 309
    iget v5, p0, Lbhw;->h:I

    .line 310
    .line 311
    new-array v6, v1, [Landroid/view/View;

    .line 312
    .line 313
    aput-object p1, v6, v2

    .line 314
    .line 315
    invoke-virtual {v4, v5, v6}, Lbig;->y(I[Landroid/view/View;)V

    .line 316
    .line 317
    .line 318
    :cond_13
    if-eqz v0, :cond_15

    .line 319
    .line 320
    iget-object v0, p0, Lbhw;->m:Ljava/lang/String;

    .line 321
    .line 322
    if-eqz v0, :cond_14

    .line 323
    .line 324
    invoke-direct {p0, v0, p1}, Lbhw;->h(Ljava/lang/String;Landroid/view/View;)V

    .line 325
    .line 326
    .line 327
    :cond_14
    iget v0, p0, Lbhw;->i:I

    .line 328
    .line 329
    if-eq v0, v3, :cond_15

    .line 330
    .line 331
    invoke-virtual {p2}, Landroid/view/View;->getParent()Landroid/view/ViewParent;

    .line 332
    .line 333
    .line 334
    move-result-object p2

    .line 335
    check-cast p2, Lbig;

    .line 336
    .line 337
    iget p0, p0, Lbhw;->i:I

    .line 338
    .line 339
    new-array v0, v1, [Landroid/view/View;

    .line 340
    .line 341
    aput-object p1, v0, v2

    .line 342
    .line 343
    invoke-virtual {p2, p0, v0}, Lbig;->y(I[Landroid/view/View;)V

    .line 344
    .line 345
    .line 346
    :cond_15
    return-void
.end method
