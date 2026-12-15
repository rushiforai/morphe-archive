.class public final Lcom/google/android/libraries/inputmethod/metadata/ActionDefJsonAdapter;
.super Labqz;
.source "PG"


# instance fields
.field private final a:Labqz;

.field private final b:Labqz;

.field private final c:Labqz;

.field private final d:Labqz;

.field private final e:Labqz;

.field private final f:Labqz;

.field private final g:Labqz;

.field private final h:Labqz;

.field private volatile i:Ljava/lang/reflect/Constructor;

.field private final j:Laaqh;


# direct methods
.method public constructor <init>(Labrt;)V
    .locals 14

    .line 1
    const-string v0, "moshi"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    invoke-direct {p0}, Labqz;-><init>()V

    .line 7
    .line 8
    .line 9
    const-string v12, "popupIcons"

    .line 10
    .line 11
    const-string v13, "suppressLongClick"

    .line 12
    .line 13
    const-string v0, "action"

    .line 14
    .line 15
    const-string v1, "keyDatas"

    .line 16
    .line 17
    const-string v2, "actionOnDown"

    .line 18
    .line 19
    const-string v3, "repeatable"

    .line 20
    .line 21
    const-string v4, "popupLayoutId"

    .line 22
    .line 23
    const-string v5, "alwaysShowPopup"

    .line 24
    .line 25
    const-string v6, "playMediaEffect"

    .line 26
    .line 27
    const-string v7, "playMediaEffectOnRelease"

    .line 28
    .line 29
    const-string v8, "iconBackgroundLevel"

    .line 30
    .line 31
    const-string v9, "mergeInsertionIndex"

    .line 32
    .line 33
    const-string v10, "contentDescription"

    .line 34
    .line 35
    const-string v11, "popupLabels"

    .line 36
    .line 37
    filled-new-array/range {v0 .. v13}, [Ljava/lang/String;

    .line 38
    .line 39
    .line 40
    move-result-object v0

    .line 41
    invoke-static {v0}, Laaab;->a([Ljava/lang/String;)Laaqh;

    .line 42
    .line 43
    .line 44
    move-result-object v0

    .line 45
    iput-object v0, p0, Lcom/google/android/libraries/inputmethod/metadata/ActionDefJsonAdapter;->j:Laaqh;

    .line 46
    .line 47
    const-class v0, Lqdz;

    .line 48
    .line 49
    sget-object v1, Lacuq;->a:Lacuq;

    .line 50
    .line 51
    const-string v2, "action"

    .line 52
    .line 53
    invoke-virtual {p1, v0, v1, v2}, Labrt;->d(Ljava/lang/reflect/Type;Ljava/util/Set;Ljava/lang/String;)Labqz;

    .line 54
    .line 55
    .line 56
    move-result-object v0

    .line 57
    iput-object v0, p0, Lcom/google/android/libraries/inputmethod/metadata/ActionDefJsonAdapter;->a:Labqz;

    .line 58
    .line 59
    const-class v0, Lqey;

    .line 60
    .line 61
    const/4 v2, 0x1

    .line 62
    new-array v3, v2, [Ljava/lang/reflect/Type;

    .line 63
    .line 64
    const/4 v4, 0x0

    .line 65
    aput-object v0, v3, v4

    .line 66
    .line 67
    const-class v0, Lwyx;

    .line 68
    .line 69
    invoke-static {v0, v3}, Laajw;->c(Ljava/lang/reflect/Type;[Ljava/lang/reflect/Type;)Ljava/lang/reflect/ParameterizedType;

    .line 70
    .line 71
    .line 72
    move-result-object v3

    .line 73
    const-string v5, "keyDatas"

    .line 74
    .line 75
    invoke-virtual {p1, v3, v1, v5}, Labrt;->d(Ljava/lang/reflect/Type;Ljava/util/Set;Ljava/lang/String;)Labqz;

    .line 76
    .line 77
    .line 78
    move-result-object v3

    .line 79
    iput-object v3, p0, Lcom/google/android/libraries/inputmethod/metadata/ActionDefJsonAdapter;->b:Labqz;

    .line 80
    .line 81
    const-string v3, "actionOnDown"

    .line 82
    .line 83
    sget-object v5, Ljava/lang/Boolean;->TYPE:Ljava/lang/Class;

    .line 84
    .line 85
    invoke-virtual {p1, v5, v1, v3}, Labrt;->d(Ljava/lang/reflect/Type;Ljava/util/Set;Ljava/lang/String;)Labqz;

    .line 86
    .line 87
    .line 88
    move-result-object v3

    .line 89
    iput-object v3, p0, Lcom/google/android/libraries/inputmethod/metadata/ActionDefJsonAdapter;->c:Labqz;

    .line 90
    .line 91
    sget-object v3, Ljava/lang/Integer;->TYPE:Ljava/lang/Class;

    .line 92
    .line 93
    new-instance v5, Lqet;

    .line 94
    .line 95
    invoke-direct {v5, v2}, Lqet;-><init>(I)V

    .line 96
    .line 97
    .line 98
    invoke-static {v5}, Lzws;->S(Ljava/lang/Object;)Ljava/util/Set;

    .line 99
    .line 100
    .line 101
    move-result-object v5

    .line 102
    const-string v6, "popupLayoutId"

    .line 103
    .line 104
    invoke-virtual {p1, v3, v5, v6}, Labrt;->d(Ljava/lang/reflect/Type;Ljava/util/Set;Ljava/lang/String;)Labqz;

    .line 105
    .line 106
    .line 107
    move-result-object v3

    .line 108
    iput-object v3, p0, Lcom/google/android/libraries/inputmethod/metadata/ActionDefJsonAdapter;->d:Labqz;

    .line 109
    .line 110
    const-string v3, "iconBackgroundLevel"

    .line 111
    .line 112
    sget-object v5, Ljava/lang/Integer;->TYPE:Ljava/lang/Class;

    .line 113
    .line 114
    invoke-virtual {p1, v5, v1, v3}, Labrt;->d(Ljava/lang/reflect/Type;Ljava/util/Set;Ljava/lang/String;)Labqz;

    .line 115
    .line 116
    .line 117
    move-result-object v3

    .line 118
    iput-object v3, p0, Lcom/google/android/libraries/inputmethod/metadata/ActionDefJsonAdapter;->e:Labqz;

    .line 119
    .line 120
    const-class v3, Ljava/lang/String;

    .line 121
    .line 122
    const-string v5, "contentDescription"

    .line 123
    .line 124
    invoke-virtual {p1, v3, v1, v5}, Labrt;->d(Ljava/lang/reflect/Type;Ljava/util/Set;Ljava/lang/String;)Labqz;

    .line 125
    .line 126
    .line 127
    move-result-object v5

    .line 128
    iput-object v5, p0, Lcom/google/android/libraries/inputmethod/metadata/ActionDefJsonAdapter;->f:Labqz;

    .line 129
    .line 130
    new-array v2, v2, [Ljava/lang/reflect/Type;

    .line 131
    .line 132
    aput-object v3, v2, v4

    .line 133
    .line 134
    invoke-static {v0, v2}, Laajw;->c(Ljava/lang/reflect/Type;[Ljava/lang/reflect/Type;)Ljava/lang/reflect/ParameterizedType;

    .line 135
    .line 136
    .line 137
    move-result-object v0

    .line 138
    const-string v2, "popupLabels"

    .line 139
    .line 140
    invoke-virtual {p1, v0, v1, v2}, Labrt;->d(Ljava/lang/reflect/Type;Ljava/util/Set;Ljava/lang/String;)Labqz;

    .line 141
    .line 142
    .line 143
    move-result-object v0

    .line 144
    iput-object v0, p0, Lcom/google/android/libraries/inputmethod/metadata/ActionDefJsonAdapter;->g:Labqz;

    .line 145
    .line 146
    const-string v0, "popupIcons"

    .line 147
    .line 148
    const-class v2, [I

    .line 149
    .line 150
    invoke-virtual {p1, v2, v1, v0}, Labrt;->d(Ljava/lang/reflect/Type;Ljava/util/Set;Ljava/lang/String;)Labqz;

    .line 151
    .line 152
    .line 153
    move-result-object p1

    .line 154
    iput-object p1, p0, Lcom/google/android/libraries/inputmethod/metadata/ActionDefJsonAdapter;->h:Labqz;

    .line 155
    .line 156
    return-void
.end method


# virtual methods
.method public final bridge synthetic a(Labre;)Ljava/lang/Object;
    .locals 51

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v1, p1

    .line 4
    .line 5
    sget-object v2, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 6
    .line 7
    invoke-virtual {v1}, Labre;->g()V

    .line 8
    .line 9
    .line 10
    const/4 v3, -0x1

    .line 11
    const/4 v5, 0x0

    .line 12
    const/4 v6, 0x0

    .line 13
    const/4 v7, 0x0

    .line 14
    const/4 v8, 0x0

    .line 15
    const/4 v9, 0x0

    .line 16
    const/4 v10, 0x0

    .line 17
    const/4 v11, 0x0

    .line 18
    const/4 v12, 0x0

    .line 19
    const/4 v13, 0x0

    .line 20
    const/4 v14, 0x0

    .line 21
    const/16 v16, 0x0

    .line 22
    .line 23
    const/16 v17, 0x0

    .line 24
    .line 25
    const/16 v18, 0x0

    .line 26
    .line 27
    :goto_0
    invoke-virtual {v1}, Labre;->m()Z

    .line 28
    .line 29
    .line 30
    move-result v15

    .line 31
    const/16 v19, 0x0

    .line 32
    .line 33
    const-string v4, "popupIcons"

    .line 34
    .line 35
    move-object/from16 v21, v2

    .line 36
    .line 37
    const-string v2, "popupLabels"

    .line 38
    .line 39
    move-object/from16 v22, v5

    .line 40
    .line 41
    const-string v5, "mergeInsertionIndex"

    .line 42
    .line 43
    move-object/from16 v23, v6

    .line 44
    .line 45
    const-string v6, "iconBackgroundLevel"

    .line 46
    .line 47
    move-object/from16 v24, v7

    .line 48
    .line 49
    const-string v7, "playMediaEffectOnRelease"

    .line 50
    .line 51
    move-object/from16 v25, v8

    .line 52
    .line 53
    const-string v8, "playMediaEffect"

    .line 54
    .line 55
    move-object/from16 v26, v9

    .line 56
    .line 57
    const-string v9, "alwaysShowPopup"

    .line 58
    .line 59
    move-object/from16 v27, v10

    .line 60
    .line 61
    const-string v10, "popupLayoutId"

    .line 62
    .line 63
    move-object/from16 v28, v11

    .line 64
    .line 65
    const-string v11, "repeatable"

    .line 66
    .line 67
    move-object/from16 v29, v12

    .line 68
    .line 69
    const-string v12, "actionOnDown"

    .line 70
    .line 71
    move-object/from16 v30, v13

    .line 72
    .line 73
    const-string v13, "keyDatas"

    .line 74
    .line 75
    move-object/from16 v31, v14

    .line 76
    .line 77
    const-string v14, "action"

    .line 78
    .line 79
    if-eqz v15, :cond_c

    .line 80
    .line 81
    iget-object v15, v0, Lcom/google/android/libraries/inputmethod/metadata/ActionDefJsonAdapter;->j:Laaqh;

    .line 82
    .line 83
    invoke-virtual {v1, v15}, Labre;->p(Laaqh;)I

    .line 84
    .line 85
    .line 86
    move-result v15

    .line 87
    packed-switch v15, :pswitch_data_0

    .line 88
    .line 89
    .line 90
    goto/16 :goto_1

    .line 91
    .line 92
    :pswitch_0
    iget-object v2, v0, Lcom/google/android/libraries/inputmethod/metadata/ActionDefJsonAdapter;->c:Labqz;

    .line 93
    .line 94
    invoke-virtual {v2, v1}, Labqz;->a(Labre;)Ljava/lang/Object;

    .line 95
    .line 96
    .line 97
    move-result-object v2

    .line 98
    check-cast v2, Ljava/lang/Boolean;

    .line 99
    .line 100
    if-eqz v2, :cond_0

    .line 101
    .line 102
    move-object/from16 v5, v22

    .line 103
    .line 104
    move-object/from16 v6, v23

    .line 105
    .line 106
    move-object/from16 v7, v24

    .line 107
    .line 108
    move-object/from16 v8, v25

    .line 109
    .line 110
    move-object/from16 v9, v26

    .line 111
    .line 112
    move-object/from16 v10, v27

    .line 113
    .line 114
    move-object/from16 v11, v28

    .line 115
    .line 116
    move-object/from16 v12, v29

    .line 117
    .line 118
    move-object/from16 v13, v30

    .line 119
    .line 120
    move-object/from16 v14, v31

    .line 121
    .line 122
    const/16 v3, -0x2001

    .line 123
    .line 124
    goto/16 :goto_b

    .line 125
    .line 126
    :cond_0
    const-string v0, "suppressLongClick"

    .line 127
    .line 128
    const-string v2, "suppressLongClick"

    .line 129
    .line 130
    invoke-static {v0, v2, v1}, Labsj;->c(Ljava/lang/String;Ljava/lang/String;Labre;)Labrb;

    .line 131
    .line 132
    .line 133
    move-result-object v0

    .line 134
    throw v0

    .line 135
    :pswitch_1
    iget-object v2, v0, Lcom/google/android/libraries/inputmethod/metadata/ActionDefJsonAdapter;->h:Labqz;

    .line 136
    .line 137
    invoke-virtual {v2, v1}, Labqz;->a(Labre;)Ljava/lang/Object;

    .line 138
    .line 139
    .line 140
    move-result-object v2

    .line 141
    move-object/from16 v18, v2

    .line 142
    .line 143
    check-cast v18, [I

    .line 144
    .line 145
    if-nez v18, :cond_b

    .line 146
    .line 147
    invoke-static {v4, v4, v1}, Labsj;->c(Ljava/lang/String;Ljava/lang/String;Labre;)Labrb;

    .line 148
    .line 149
    .line 150
    move-result-object v0

    .line 151
    throw v0

    .line 152
    :pswitch_2
    iget-object v4, v0, Lcom/google/android/libraries/inputmethod/metadata/ActionDefJsonAdapter;->g:Labqz;

    .line 153
    .line 154
    invoke-virtual {v4, v1}, Labqz;->a(Labre;)Ljava/lang/Object;

    .line 155
    .line 156
    .line 157
    move-result-object v4

    .line 158
    move-object/from16 v17, v4

    .line 159
    .line 160
    check-cast v17, Lwyx;

    .line 161
    .line 162
    if-nez v17, :cond_b

    .line 163
    .line 164
    invoke-static {v2, v2, v1}, Labsj;->c(Ljava/lang/String;Ljava/lang/String;Labre;)Labrb;

    .line 165
    .line 166
    .line 167
    move-result-object v0

    .line 168
    throw v0

    .line 169
    :pswitch_3
    iget-object v2, v0, Lcom/google/android/libraries/inputmethod/metadata/ActionDefJsonAdapter;->f:Labqz;

    .line 170
    .line 171
    invoke-virtual {v2, v1}, Labqz;->a(Labre;)Ljava/lang/Object;

    .line 172
    .line 173
    .line 174
    move-result-object v2

    .line 175
    move-object/from16 v16, v2

    .line 176
    .line 177
    check-cast v16, Ljava/lang/String;

    .line 178
    .line 179
    goto/16 :goto_1

    .line 180
    .line 181
    :pswitch_4
    iget-object v2, v0, Lcom/google/android/libraries/inputmethod/metadata/ActionDefJsonAdapter;->e:Labqz;

    .line 182
    .line 183
    invoke-virtual {v2, v1}, Labqz;->a(Labre;)Ljava/lang/Object;

    .line 184
    .line 185
    .line 186
    move-result-object v2

    .line 187
    move-object v14, v2

    .line 188
    check-cast v14, Ljava/lang/Integer;

    .line 189
    .line 190
    if-eqz v14, :cond_1

    .line 191
    .line 192
    move-object/from16 v2, v21

    .line 193
    .line 194
    move-object/from16 v5, v22

    .line 195
    .line 196
    move-object/from16 v6, v23

    .line 197
    .line 198
    move-object/from16 v7, v24

    .line 199
    .line 200
    move-object/from16 v8, v25

    .line 201
    .line 202
    move-object/from16 v9, v26

    .line 203
    .line 204
    move-object/from16 v10, v27

    .line 205
    .line 206
    move-object/from16 v11, v28

    .line 207
    .line 208
    move-object/from16 v12, v29

    .line 209
    .line 210
    move-object/from16 v13, v30

    .line 211
    .line 212
    goto/16 :goto_b

    .line 213
    .line 214
    :cond_1
    invoke-static {v5, v5, v1}, Labsj;->c(Ljava/lang/String;Ljava/lang/String;Labre;)Labrb;

    .line 215
    .line 216
    .line 217
    move-result-object v0

    .line 218
    throw v0

    .line 219
    :pswitch_5
    iget-object v2, v0, Lcom/google/android/libraries/inputmethod/metadata/ActionDefJsonAdapter;->e:Labqz;

    .line 220
    .line 221
    invoke-virtual {v2, v1}, Labqz;->a(Labre;)Ljava/lang/Object;

    .line 222
    .line 223
    .line 224
    move-result-object v2

    .line 225
    move-object v13, v2

    .line 226
    check-cast v13, Ljava/lang/Integer;

    .line 227
    .line 228
    if-eqz v13, :cond_2

    .line 229
    .line 230
    move-object/from16 v2, v21

    .line 231
    .line 232
    move-object/from16 v5, v22

    .line 233
    .line 234
    move-object/from16 v6, v23

    .line 235
    .line 236
    move-object/from16 v7, v24

    .line 237
    .line 238
    move-object/from16 v8, v25

    .line 239
    .line 240
    move-object/from16 v9, v26

    .line 241
    .line 242
    move-object/from16 v10, v27

    .line 243
    .line 244
    move-object/from16 v11, v28

    .line 245
    .line 246
    move-object/from16 v12, v29

    .line 247
    .line 248
    goto/16 :goto_a

    .line 249
    .line 250
    :cond_2
    invoke-static {v6, v6, v1}, Labsj;->c(Ljava/lang/String;Ljava/lang/String;Labre;)Labrb;

    .line 251
    .line 252
    .line 253
    move-result-object v0

    .line 254
    throw v0

    .line 255
    :pswitch_6
    iget-object v2, v0, Lcom/google/android/libraries/inputmethod/metadata/ActionDefJsonAdapter;->c:Labqz;

    .line 256
    .line 257
    invoke-virtual {v2, v1}, Labqz;->a(Labre;)Ljava/lang/Object;

    .line 258
    .line 259
    .line 260
    move-result-object v2

    .line 261
    move-object v12, v2

    .line 262
    check-cast v12, Ljava/lang/Boolean;

    .line 263
    .line 264
    if-eqz v12, :cond_3

    .line 265
    .line 266
    move-object/from16 v2, v21

    .line 267
    .line 268
    move-object/from16 v5, v22

    .line 269
    .line 270
    move-object/from16 v6, v23

    .line 271
    .line 272
    move-object/from16 v7, v24

    .line 273
    .line 274
    move-object/from16 v8, v25

    .line 275
    .line 276
    move-object/from16 v9, v26

    .line 277
    .line 278
    move-object/from16 v10, v27

    .line 279
    .line 280
    move-object/from16 v11, v28

    .line 281
    .line 282
    goto/16 :goto_9

    .line 283
    .line 284
    :cond_3
    invoke-static {v7, v7, v1}, Labsj;->c(Ljava/lang/String;Ljava/lang/String;Labre;)Labrb;

    .line 285
    .line 286
    .line 287
    move-result-object v0

    .line 288
    throw v0

    .line 289
    :pswitch_7
    iget-object v2, v0, Lcom/google/android/libraries/inputmethod/metadata/ActionDefJsonAdapter;->c:Labqz;

    .line 290
    .line 291
    invoke-virtual {v2, v1}, Labqz;->a(Labre;)Ljava/lang/Object;

    .line 292
    .line 293
    .line 294
    move-result-object v2

    .line 295
    move-object v11, v2

    .line 296
    check-cast v11, Ljava/lang/Boolean;

    .line 297
    .line 298
    if-eqz v11, :cond_4

    .line 299
    .line 300
    move-object/from16 v2, v21

    .line 301
    .line 302
    move-object/from16 v5, v22

    .line 303
    .line 304
    move-object/from16 v6, v23

    .line 305
    .line 306
    move-object/from16 v7, v24

    .line 307
    .line 308
    move-object/from16 v8, v25

    .line 309
    .line 310
    move-object/from16 v9, v26

    .line 311
    .line 312
    move-object/from16 v10, v27

    .line 313
    .line 314
    goto/16 :goto_8

    .line 315
    .line 316
    :cond_4
    invoke-static {v8, v8, v1}, Labsj;->c(Ljava/lang/String;Ljava/lang/String;Labre;)Labrb;

    .line 317
    .line 318
    .line 319
    move-result-object v0

    .line 320
    throw v0

    .line 321
    :pswitch_8
    iget-object v2, v0, Lcom/google/android/libraries/inputmethod/metadata/ActionDefJsonAdapter;->c:Labqz;

    .line 322
    .line 323
    invoke-virtual {v2, v1}, Labqz;->a(Labre;)Ljava/lang/Object;

    .line 324
    .line 325
    .line 326
    move-result-object v2

    .line 327
    move-object v10, v2

    .line 328
    check-cast v10, Ljava/lang/Boolean;

    .line 329
    .line 330
    if-eqz v10, :cond_5

    .line 331
    .line 332
    move-object/from16 v2, v21

    .line 333
    .line 334
    move-object/from16 v5, v22

    .line 335
    .line 336
    move-object/from16 v6, v23

    .line 337
    .line 338
    move-object/from16 v7, v24

    .line 339
    .line 340
    move-object/from16 v8, v25

    .line 341
    .line 342
    move-object/from16 v9, v26

    .line 343
    .line 344
    goto/16 :goto_7

    .line 345
    .line 346
    :cond_5
    invoke-static {v9, v9, v1}, Labsj;->c(Ljava/lang/String;Ljava/lang/String;Labre;)Labrb;

    .line 347
    .line 348
    .line 349
    move-result-object v0

    .line 350
    throw v0

    .line 351
    :pswitch_9
    iget-object v2, v0, Lcom/google/android/libraries/inputmethod/metadata/ActionDefJsonAdapter;->d:Labqz;

    .line 352
    .line 353
    invoke-virtual {v2, v1}, Labqz;->a(Labre;)Ljava/lang/Object;

    .line 354
    .line 355
    .line 356
    move-result-object v2

    .line 357
    move-object v9, v2

    .line 358
    check-cast v9, Ljava/lang/Integer;

    .line 359
    .line 360
    if-eqz v9, :cond_6

    .line 361
    .line 362
    move-object/from16 v2, v21

    .line 363
    .line 364
    move-object/from16 v5, v22

    .line 365
    .line 366
    move-object/from16 v6, v23

    .line 367
    .line 368
    move-object/from16 v7, v24

    .line 369
    .line 370
    move-object/from16 v8, v25

    .line 371
    .line 372
    goto/16 :goto_6

    .line 373
    .line 374
    :cond_6
    invoke-static {v10, v10, v1}, Labsj;->c(Ljava/lang/String;Ljava/lang/String;Labre;)Labrb;

    .line 375
    .line 376
    .line 377
    move-result-object v0

    .line 378
    throw v0

    .line 379
    :pswitch_a
    iget-object v2, v0, Lcom/google/android/libraries/inputmethod/metadata/ActionDefJsonAdapter;->c:Labqz;

    .line 380
    .line 381
    invoke-virtual {v2, v1}, Labqz;->a(Labre;)Ljava/lang/Object;

    .line 382
    .line 383
    .line 384
    move-result-object v2

    .line 385
    move-object v8, v2

    .line 386
    check-cast v8, Ljava/lang/Boolean;

    .line 387
    .line 388
    if-eqz v8, :cond_7

    .line 389
    .line 390
    move-object/from16 v2, v21

    .line 391
    .line 392
    move-object/from16 v5, v22

    .line 393
    .line 394
    move-object/from16 v6, v23

    .line 395
    .line 396
    move-object/from16 v7, v24

    .line 397
    .line 398
    goto :goto_5

    .line 399
    :cond_7
    invoke-static {v11, v11, v1}, Labsj;->c(Ljava/lang/String;Ljava/lang/String;Labre;)Labrb;

    .line 400
    .line 401
    .line 402
    move-result-object v0

    .line 403
    throw v0

    .line 404
    :pswitch_b
    iget-object v2, v0, Lcom/google/android/libraries/inputmethod/metadata/ActionDefJsonAdapter;->c:Labqz;

    .line 405
    .line 406
    invoke-virtual {v2, v1}, Labqz;->a(Labre;)Ljava/lang/Object;

    .line 407
    .line 408
    .line 409
    move-result-object v2

    .line 410
    move-object v5, v2

    .line 411
    check-cast v5, Ljava/lang/Boolean;

    .line 412
    .line 413
    if-eqz v5, :cond_8

    .line 414
    .line 415
    move-object/from16 v2, v21

    .line 416
    .line 417
    goto :goto_2

    .line 418
    :cond_8
    invoke-static {v12, v12, v1}, Labsj;->c(Ljava/lang/String;Ljava/lang/String;Labre;)Labrb;

    .line 419
    .line 420
    .line 421
    move-result-object v0

    .line 422
    throw v0

    .line 423
    :pswitch_c
    iget-object v2, v0, Lcom/google/android/libraries/inputmethod/metadata/ActionDefJsonAdapter;->b:Labqz;

    .line 424
    .line 425
    invoke-virtual {v2, v1}, Labqz;->a(Labre;)Ljava/lang/Object;

    .line 426
    .line 427
    .line 428
    move-result-object v2

    .line 429
    move-object v7, v2

    .line 430
    check-cast v7, Lwyx;

    .line 431
    .line 432
    if-eqz v7, :cond_9

    .line 433
    .line 434
    move-object/from16 v2, v21

    .line 435
    .line 436
    move-object/from16 v5, v22

    .line 437
    .line 438
    move-object/from16 v6, v23

    .line 439
    .line 440
    goto :goto_4

    .line 441
    :cond_9
    invoke-static {v13, v13, v1}, Labsj;->c(Ljava/lang/String;Ljava/lang/String;Labre;)Labrb;

    .line 442
    .line 443
    .line 444
    move-result-object v0

    .line 445
    throw v0

    .line 446
    :pswitch_d
    iget-object v2, v0, Lcom/google/android/libraries/inputmethod/metadata/ActionDefJsonAdapter;->a:Labqz;

    .line 447
    .line 448
    invoke-virtual {v2, v1}, Labqz;->a(Labre;)Ljava/lang/Object;

    .line 449
    .line 450
    .line 451
    move-result-object v2

    .line 452
    move-object v6, v2

    .line 453
    check-cast v6, Lqdz;

    .line 454
    .line 455
    if-eqz v6, :cond_a

    .line 456
    .line 457
    move-object/from16 v2, v21

    .line 458
    .line 459
    move-object/from16 v5, v22

    .line 460
    .line 461
    goto :goto_3

    .line 462
    :cond_a
    invoke-static {v14, v14, v1}, Labsj;->c(Ljava/lang/String;Ljava/lang/String;Labre;)Labrb;

    .line 463
    .line 464
    .line 465
    move-result-object v0

    .line 466
    throw v0

    .line 467
    :pswitch_e
    invoke-virtual {v1}, Labre;->k()V

    .line 468
    .line 469
    .line 470
    invoke-virtual {v1}, Labre;->l()V

    .line 471
    .line 472
    .line 473
    :cond_b
    :goto_1
    move-object/from16 v2, v21

    .line 474
    .line 475
    move-object/from16 v5, v22

    .line 476
    .line 477
    :goto_2
    move-object/from16 v6, v23

    .line 478
    .line 479
    :goto_3
    move-object/from16 v7, v24

    .line 480
    .line 481
    :goto_4
    move-object/from16 v8, v25

    .line 482
    .line 483
    :goto_5
    move-object/from16 v9, v26

    .line 484
    .line 485
    :goto_6
    move-object/from16 v10, v27

    .line 486
    .line 487
    :goto_7
    move-object/from16 v11, v28

    .line 488
    .line 489
    :goto_8
    move-object/from16 v12, v29

    .line 490
    .line 491
    :goto_9
    move-object/from16 v13, v30

    .line 492
    .line 493
    :goto_a
    move-object/from16 v14, v31

    .line 494
    .line 495
    :goto_b
    goto/16 :goto_0

    .line 496
    .line 497
    :cond_c
    invoke-virtual {v1}, Labre;->i()V

    .line 498
    .line 499
    .line 500
    const/16 v15, -0x2001

    .line 501
    .line 502
    if-ne v3, v15, :cond_19

    .line 503
    .line 504
    move-object v15, v5

    .line 505
    new-instance v5, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;

    .line 506
    .line 507
    if-eqz v23, :cond_18

    .line 508
    .line 509
    if-eqz v24, :cond_17

    .line 510
    .line 511
    if-eqz v22, :cond_16

    .line 512
    .line 513
    move-object v0, v8

    .line 514
    invoke-virtual/range {v22 .. v22}, Ljava/lang/Boolean;->booleanValue()Z

    .line 515
    .line 516
    .line 517
    move-result v8

    .line 518
    if-eqz v25, :cond_15

    .line 519
    .line 520
    move-object v3, v9

    .line 521
    invoke-virtual/range {v25 .. v25}, Ljava/lang/Boolean;->booleanValue()Z

    .line 522
    .line 523
    .line 524
    move-result v9

    .line 525
    if-eqz v26, :cond_14

    .line 526
    .line 527
    invoke-virtual/range {v26 .. v26}, Ljava/lang/Integer;->intValue()I

    .line 528
    .line 529
    .line 530
    move-result v10

    .line 531
    if-eqz v27, :cond_13

    .line 532
    .line 533
    invoke-virtual/range {v27 .. v27}, Ljava/lang/Boolean;->booleanValue()Z

    .line 534
    .line 535
    .line 536
    move-result v11

    .line 537
    if-eqz v28, :cond_12

    .line 538
    .line 539
    invoke-virtual/range {v28 .. v28}, Ljava/lang/Boolean;->booleanValue()Z

    .line 540
    .line 541
    .line 542
    move-result v12

    .line 543
    if-eqz v29, :cond_11

    .line 544
    .line 545
    invoke-virtual/range {v29 .. v29}, Ljava/lang/Boolean;->booleanValue()Z

    .line 546
    .line 547
    .line 548
    move-result v13

    .line 549
    if-eqz v30, :cond_10

    .line 550
    .line 551
    invoke-virtual/range {v30 .. v30}, Ljava/lang/Integer;->intValue()I

    .line 552
    .line 553
    .line 554
    move-result v14

    .line 555
    if-eqz v31, :cond_f

    .line 556
    .line 557
    invoke-virtual/range {v31 .. v31}, Ljava/lang/Integer;->intValue()I

    .line 558
    .line 559
    .line 560
    move-result v15

    .line 561
    if-eqz v17, :cond_e

    .line 562
    .line 563
    if-eqz v18, :cond_d

    .line 564
    .line 565
    invoke-virtual/range {v21 .. v21}, Ljava/lang/Boolean;->booleanValue()Z

    .line 566
    .line 567
    .line 568
    move-result v19

    .line 569
    move-object/from16 v6, v23

    .line 570
    .line 571
    move-object/from16 v7, v24

    .line 572
    .line 573
    invoke-direct/range {v5 .. v19}, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;-><init>(Lqdz;Lwyx;ZZIZZZIILjava/lang/String;Lwyx;[IZ)V

    .line 574
    .line 575
    .line 576
    return-object v5

    .line 577
    :cond_d
    invoke-static {v4, v4, v1}, Labsj;->b(Ljava/lang/String;Ljava/lang/String;Labre;)Labrb;

    .line 578
    .line 579
    .line 580
    move-result-object v0

    .line 581
    throw v0

    .line 582
    :cond_e
    invoke-static {v2, v2, v1}, Labsj;->b(Ljava/lang/String;Ljava/lang/String;Labre;)Labrb;

    .line 583
    .line 584
    .line 585
    move-result-object v0

    .line 586
    throw v0

    .line 587
    :cond_f
    invoke-static {v15, v15, v1}, Labsj;->b(Ljava/lang/String;Ljava/lang/String;Labre;)Labrb;

    .line 588
    .line 589
    .line 590
    move-result-object v0

    .line 591
    throw v0

    .line 592
    :cond_10
    invoke-static {v6, v6, v1}, Labsj;->b(Ljava/lang/String;Ljava/lang/String;Labre;)Labrb;

    .line 593
    .line 594
    .line 595
    move-result-object v0

    .line 596
    throw v0

    .line 597
    :cond_11
    invoke-static {v7, v7, v1}, Labsj;->b(Ljava/lang/String;Ljava/lang/String;Labre;)Labrb;

    .line 598
    .line 599
    .line 600
    move-result-object v0

    .line 601
    throw v0

    .line 602
    :cond_12
    invoke-static {v0, v0, v1}, Labsj;->b(Ljava/lang/String;Ljava/lang/String;Labre;)Labrb;

    .line 603
    .line 604
    .line 605
    move-result-object v0

    .line 606
    throw v0

    .line 607
    :cond_13
    invoke-static {v3, v3, v1}, Labsj;->b(Ljava/lang/String;Ljava/lang/String;Labre;)Labrb;

    .line 608
    .line 609
    .line 610
    move-result-object v0

    .line 611
    throw v0

    .line 612
    :cond_14
    invoke-static {v10, v10, v1}, Labsj;->b(Ljava/lang/String;Ljava/lang/String;Labre;)Labrb;

    .line 613
    .line 614
    .line 615
    move-result-object v0

    .line 616
    throw v0

    .line 617
    :cond_15
    invoke-static {v11, v11, v1}, Labsj;->b(Ljava/lang/String;Ljava/lang/String;Labre;)Labrb;

    .line 618
    .line 619
    .line 620
    move-result-object v0

    .line 621
    throw v0

    .line 622
    :cond_16
    invoke-static {v12, v12, v1}, Labsj;->b(Ljava/lang/String;Ljava/lang/String;Labre;)Labrb;

    .line 623
    .line 624
    .line 625
    move-result-object v0

    .line 626
    throw v0

    .line 627
    :cond_17
    invoke-static {v13, v13, v1}, Labsj;->b(Ljava/lang/String;Ljava/lang/String;Labre;)Labrb;

    .line 628
    .line 629
    .line 630
    move-result-object v0

    .line 631
    throw v0

    .line 632
    :cond_18
    invoke-static {v14, v14, v1}, Labsj;->b(Ljava/lang/String;Ljava/lang/String;Labre;)Labrb;

    .line 633
    .line 634
    .line 635
    move-result-object v0

    .line 636
    throw v0

    .line 637
    :cond_19
    move-object v15, v5

    .line 638
    move-object v5, v8

    .line 639
    move-object v8, v9

    .line 640
    iget-object v9, v0, Lcom/google/android/libraries/inputmethod/metadata/ActionDefJsonAdapter;->i:Ljava/lang/reflect/Constructor;

    .line 641
    .line 642
    const/16 v20, 0x6

    .line 643
    .line 644
    const/16 v32, 0x5

    .line 645
    .line 646
    const/16 v33, 0x4

    .line 647
    .line 648
    const/16 v34, 0x3

    .line 649
    .line 650
    const/16 v35, 0x2

    .line 651
    .line 652
    const/16 v36, 0x1

    .line 653
    .line 654
    const/16 v37, 0x0

    .line 655
    .line 656
    move/from16 v38, v3

    .line 657
    .line 658
    const/16 v3, 0x10

    .line 659
    .line 660
    if-nez v9, :cond_1a

    .line 661
    .line 662
    sget-object v9, Ljava/lang/Boolean;->TYPE:Ljava/lang/Class;

    .line 663
    .line 664
    invoke-static {v9}, Lacyo;->c(Ljava/lang/Object;)V

    .line 665
    .line 666
    .line 667
    sget-object v39, Ljava/lang/Boolean;->TYPE:Ljava/lang/Class;

    .line 668
    .line 669
    invoke-static/range {v39 .. v39}, Lacyo;->c(Ljava/lang/Object;)V

    .line 670
    .line 671
    .line 672
    sget-object v40, Ljava/lang/Integer;->TYPE:Ljava/lang/Class;

    .line 673
    .line 674
    invoke-static/range {v40 .. v40}, Lacyo;->c(Ljava/lang/Object;)V

    .line 675
    .line 676
    .line 677
    sget-object v41, Ljava/lang/Boolean;->TYPE:Ljava/lang/Class;

    .line 678
    .line 679
    invoke-static/range {v41 .. v41}, Lacyo;->c(Ljava/lang/Object;)V

    .line 680
    .line 681
    .line 682
    sget-object v42, Ljava/lang/Boolean;->TYPE:Ljava/lang/Class;

    .line 683
    .line 684
    invoke-static/range {v42 .. v42}, Lacyo;->c(Ljava/lang/Object;)V

    .line 685
    .line 686
    .line 687
    sget-object v43, Ljava/lang/Boolean;->TYPE:Ljava/lang/Class;

    .line 688
    .line 689
    invoke-static/range {v43 .. v43}, Lacyo;->c(Ljava/lang/Object;)V

    .line 690
    .line 691
    .line 692
    sget-object v44, Ljava/lang/Integer;->TYPE:Ljava/lang/Class;

    .line 693
    .line 694
    invoke-static/range {v44 .. v44}, Lacyo;->c(Ljava/lang/Object;)V

    .line 695
    .line 696
    .line 697
    sget-object v45, Ljava/lang/Integer;->TYPE:Ljava/lang/Class;

    .line 698
    .line 699
    invoke-static/range {v45 .. v45}, Lacyo;->c(Ljava/lang/Object;)V

    .line 700
    .line 701
    .line 702
    sget-object v46, Ljava/lang/Boolean;->TYPE:Ljava/lang/Class;

    .line 703
    .line 704
    invoke-static/range {v46 .. v46}, Lacyo;->c(Ljava/lang/Object;)V

    .line 705
    .line 706
    .line 707
    sget-object v47, Ljava/lang/Integer;->TYPE:Ljava/lang/Class;

    .line 708
    .line 709
    invoke-static/range {v47 .. v47}, Lacyo;->c(Ljava/lang/Object;)V

    .line 710
    .line 711
    .line 712
    sget-object v48, Labsj;->d:Ljava/lang/Class;

    .line 713
    .line 714
    invoke-static/range {v48 .. v48}, Lacyo;->c(Ljava/lang/Object;)V

    .line 715
    .line 716
    .line 717
    move-object/from16 v49, v9

    .line 718
    .line 719
    new-array v9, v3, [Ljava/lang/Class;

    .line 720
    .line 721
    const-class v50, Lqdz;

    .line 722
    .line 723
    aput-object v50, v9, v37

    .line 724
    .line 725
    const-class v50, Lwyx;

    .line 726
    .line 727
    aput-object v50, v9, v36

    .line 728
    .line 729
    aput-object v49, v9, v35

    .line 730
    .line 731
    aput-object v39, v9, v34

    .line 732
    .line 733
    aput-object v40, v9, v33

    .line 734
    .line 735
    aput-object v41, v9, v32

    .line 736
    .line 737
    aput-object v42, v9, v20

    .line 738
    .line 739
    const/16 v39, 0x7

    .line 740
    .line 741
    aput-object v43, v9, v39

    .line 742
    .line 743
    const/16 v39, 0x8

    .line 744
    .line 745
    aput-object v44, v9, v39

    .line 746
    .line 747
    const/16 v39, 0x9

    .line 748
    .line 749
    aput-object v45, v9, v39

    .line 750
    .line 751
    const-class v39, Ljava/lang/String;

    .line 752
    .line 753
    const/16 v40, 0xa

    .line 754
    .line 755
    aput-object v39, v9, v40

    .line 756
    .line 757
    const/16 v39, 0xb

    .line 758
    .line 759
    aput-object v50, v9, v39

    .line 760
    .line 761
    const-class v39, [I

    .line 762
    .line 763
    const/16 v40, 0xc

    .line 764
    .line 765
    aput-object v39, v9, v40

    .line 766
    .line 767
    const/16 v39, 0xd

    .line 768
    .line 769
    aput-object v46, v9, v39

    .line 770
    .line 771
    const/16 v39, 0xe

    .line 772
    .line 773
    aput-object v47, v9, v39

    .line 774
    .line 775
    const/16 v39, 0xf

    .line 776
    .line 777
    aput-object v48, v9, v39

    .line 778
    .line 779
    const-class v3, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;

    .line 780
    .line 781
    invoke-virtual {v3, v9}, Ljava/lang/Class;->getDeclaredConstructor([Ljava/lang/Class;)Ljava/lang/reflect/Constructor;

    .line 782
    .line 783
    .line 784
    move-result-object v9

    .line 785
    iput-object v9, v0, Lcom/google/android/libraries/inputmethod/metadata/ActionDefJsonAdapter;->i:Ljava/lang/reflect/Constructor;

    .line 786
    .line 787
    const-string v0, "also(...)"

    .line 788
    .line 789
    invoke-static {v9, v0}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 790
    .line 791
    .line 792
    :cond_1a
    if-eqz v23, :cond_26

    .line 793
    .line 794
    if-eqz v24, :cond_25

    .line 795
    .line 796
    if-eqz v22, :cond_24

    .line 797
    .line 798
    invoke-virtual/range {v22 .. v22}, Ljava/lang/Boolean;->booleanValue()Z

    .line 799
    .line 800
    .line 801
    if-eqz v25, :cond_23

    .line 802
    .line 803
    invoke-virtual/range {v25 .. v25}, Ljava/lang/Boolean;->booleanValue()Z

    .line 804
    .line 805
    .line 806
    if-eqz v26, :cond_22

    .line 807
    .line 808
    invoke-virtual/range {v26 .. v26}, Ljava/lang/Integer;->intValue()I

    .line 809
    .line 810
    .line 811
    if-eqz v27, :cond_21

    .line 812
    .line 813
    invoke-virtual/range {v27 .. v27}, Ljava/lang/Boolean;->booleanValue()Z

    .line 814
    .line 815
    .line 816
    if-eqz v28, :cond_20

    .line 817
    .line 818
    invoke-virtual/range {v28 .. v28}, Ljava/lang/Boolean;->booleanValue()Z

    .line 819
    .line 820
    .line 821
    if-eqz v29, :cond_1f

    .line 822
    .line 823
    invoke-virtual/range {v29 .. v29}, Ljava/lang/Boolean;->booleanValue()Z

    .line 824
    .line 825
    .line 826
    if-eqz v30, :cond_1e

    .line 827
    .line 828
    invoke-virtual/range {v30 .. v30}, Ljava/lang/Integer;->intValue()I

    .line 829
    .line 830
    .line 831
    if-eqz v31, :cond_1d

    .line 832
    .line 833
    invoke-virtual/range {v31 .. v31}, Ljava/lang/Integer;->intValue()I

    .line 834
    .line 835
    .line 836
    if-eqz v17, :cond_1c

    .line 837
    .line 838
    if-eqz v18, :cond_1b

    .line 839
    .line 840
    invoke-static/range {v38 .. v38}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 841
    .line 842
    .line 843
    move-result-object v0

    .line 844
    const/16 v1, 0x10

    .line 845
    .line 846
    new-array v1, v1, [Ljava/lang/Object;

    .line 847
    .line 848
    const/16 v2, 0xe

    .line 849
    .line 850
    aput-object v0, v1, v2

    .line 851
    .line 852
    aput-object v23, v1, v37

    .line 853
    .line 854
    aput-object v24, v1, v36

    .line 855
    .line 856
    aput-object v22, v1, v35

    .line 857
    .line 858
    aput-object v25, v1, v34

    .line 859
    .line 860
    aput-object v26, v1, v33

    .line 861
    .line 862
    aput-object v27, v1, v32

    .line 863
    .line 864
    aput-object v28, v1, v20

    .line 865
    .line 866
    const/4 v0, 0x7

    .line 867
    aput-object v29, v1, v0

    .line 868
    .line 869
    const/16 v0, 0x8

    .line 870
    .line 871
    aput-object v30, v1, v0

    .line 872
    .line 873
    const/16 v0, 0x9

    .line 874
    .line 875
    aput-object v31, v1, v0

    .line 876
    .line 877
    const/16 v0, 0xa

    .line 878
    .line 879
    aput-object v16, v1, v0

    .line 880
    .line 881
    const/16 v0, 0xb

    .line 882
    .line 883
    aput-object v17, v1, v0

    .line 884
    .line 885
    const/16 v0, 0xc

    .line 886
    .line 887
    aput-object v18, v1, v0

    .line 888
    .line 889
    const/16 v0, 0xd

    .line 890
    .line 891
    aput-object v21, v1, v0

    .line 892
    .line 893
    const/16 v0, 0xf

    .line 894
    .line 895
    aput-object v19, v1, v0

    .line 896
    .line 897
    invoke-virtual {v9, v1}, Ljava/lang/reflect/Constructor;->newInstance([Ljava/lang/Object;)Ljava/lang/Object;

    .line 898
    .line 899
    .line 900
    move-result-object v0

    .line 901
    const-string v1, "newInstance(...)"

    .line 902
    .line 903
    invoke-static {v0, v1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 904
    .line 905
    .line 906
    move-object v5, v0

    .line 907
    check-cast v5, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;

    .line 908
    .line 909
    return-object v5

    .line 910
    :cond_1b
    invoke-static {v4, v4, v1}, Labsj;->b(Ljava/lang/String;Ljava/lang/String;Labre;)Labrb;

    .line 911
    .line 912
    .line 913
    move-result-object v0

    .line 914
    throw v0

    .line 915
    :cond_1c
    invoke-static {v2, v2, v1}, Labsj;->b(Ljava/lang/String;Ljava/lang/String;Labre;)Labrb;

    .line 916
    .line 917
    .line 918
    move-result-object v0

    .line 919
    throw v0

    .line 920
    :cond_1d
    invoke-static {v15, v15, v1}, Labsj;->b(Ljava/lang/String;Ljava/lang/String;Labre;)Labrb;

    .line 921
    .line 922
    .line 923
    move-result-object v0

    .line 924
    throw v0

    .line 925
    :cond_1e
    invoke-static {v6, v6, v1}, Labsj;->b(Ljava/lang/String;Ljava/lang/String;Labre;)Labrb;

    .line 926
    .line 927
    .line 928
    move-result-object v0

    .line 929
    throw v0

    .line 930
    :cond_1f
    invoke-static {v7, v7, v1}, Labsj;->b(Ljava/lang/String;Ljava/lang/String;Labre;)Labrb;

    .line 931
    .line 932
    .line 933
    move-result-object v0

    .line 934
    throw v0

    .line 935
    :cond_20
    invoke-static {v5, v5, v1}, Labsj;->b(Ljava/lang/String;Ljava/lang/String;Labre;)Labrb;

    .line 936
    .line 937
    .line 938
    move-result-object v0

    .line 939
    throw v0

    .line 940
    :cond_21
    invoke-static {v8, v8, v1}, Labsj;->b(Ljava/lang/String;Ljava/lang/String;Labre;)Labrb;

    .line 941
    .line 942
    .line 943
    move-result-object v0

    .line 944
    throw v0

    .line 945
    :cond_22
    invoke-static {v10, v10, v1}, Labsj;->b(Ljava/lang/String;Ljava/lang/String;Labre;)Labrb;

    .line 946
    .line 947
    .line 948
    move-result-object v0

    .line 949
    throw v0

    .line 950
    :cond_23
    invoke-static {v11, v11, v1}, Labsj;->b(Ljava/lang/String;Ljava/lang/String;Labre;)Labrb;

    .line 951
    .line 952
    .line 953
    move-result-object v0

    .line 954
    throw v0

    .line 955
    :cond_24
    invoke-static {v12, v12, v1}, Labsj;->b(Ljava/lang/String;Ljava/lang/String;Labre;)Labrb;

    .line 956
    .line 957
    .line 958
    move-result-object v0

    .line 959
    throw v0

    .line 960
    :cond_25
    invoke-static {v13, v13, v1}, Labsj;->b(Ljava/lang/String;Ljava/lang/String;Labre;)Labrb;

    .line 961
    .line 962
    .line 963
    move-result-object v0

    .line 964
    throw v0

    .line 965
    :cond_26
    invoke-static {v14, v14, v1}, Labsj;->b(Ljava/lang/String;Ljava/lang/String;Labre;)Labrb;

    .line 966
    .line 967
    .line 968
    move-result-object v0

    .line 969
    throw v0

    .line 970
    nop

    .line 971
    :pswitch_data_0
    .packed-switch -0x1
        :pswitch_e
        :pswitch_d
        :pswitch_c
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
        :pswitch_0
    .end packed-switch
.end method

.method public final bridge synthetic b(Labrh;Ljava/lang/Object;)V
    .locals 3

    .line 1
    check-cast p2, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;

    .line 2
    .line 3
    if-eqz p2, :cond_0

    .line 4
    .line 5
    invoke-virtual {p1}, Labrh;->d()V

    .line 6
    .line 7
    .line 8
    const-string v0, "action"

    .line 9
    .line 10
    invoke-virtual {p1, v0}, Labrh;->i(Ljava/lang/String;)V

    .line 11
    .line 12
    .line 13
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/metadata/ActionDefJsonAdapter;->a:Labqz;

    .line 14
    .line 15
    iget-object v1, p2, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->c:Lqdz;

    .line 16
    .line 17
    invoke-virtual {v0, p1, v1}, Labqz;->b(Labrh;Ljava/lang/Object;)V

    .line 18
    .line 19
    .line 20
    const-string v0, "keyDatas"

    .line 21
    .line 22
    invoke-virtual {p1, v0}, Labrh;->i(Ljava/lang/String;)V

    .line 23
    .line 24
    .line 25
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/metadata/ActionDefJsonAdapter;->b:Labqz;

    .line 26
    .line 27
    iget-object v1, p2, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->d:Lwyx;

    .line 28
    .line 29
    invoke-virtual {v0, p1, v1}, Labqz;->b(Labrh;Ljava/lang/Object;)V

    .line 30
    .line 31
    .line 32
    const-string v0, "actionOnDown"

    .line 33
    .line 34
    invoke-virtual {p1, v0}, Labrh;->i(Ljava/lang/String;)V

    .line 35
    .line 36
    .line 37
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/metadata/ActionDefJsonAdapter;->c:Labqz;

    .line 38
    .line 39
    iget-boolean v1, p2, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->e:Z

    .line 40
    .line 41
    invoke-static {v1}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 42
    .line 43
    .line 44
    move-result-object v1

    .line 45
    invoke-virtual {v0, p1, v1}, Labqz;->b(Labrh;Ljava/lang/Object;)V

    .line 46
    .line 47
    .line 48
    const-string v1, "repeatable"

    .line 49
    .line 50
    invoke-virtual {p1, v1}, Labrh;->i(Ljava/lang/String;)V

    .line 51
    .line 52
    .line 53
    iget-boolean v1, p2, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->f:Z

    .line 54
    .line 55
    invoke-static {v1}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 56
    .line 57
    .line 58
    move-result-object v1

    .line 59
    invoke-virtual {v0, p1, v1}, Labqz;->b(Labrh;Ljava/lang/Object;)V

    .line 60
    .line 61
    .line 62
    const-string v1, "popupLayoutId"

    .line 63
    .line 64
    invoke-virtual {p1, v1}, Labrh;->i(Ljava/lang/String;)V

    .line 65
    .line 66
    .line 67
    iget-object v1, p0, Lcom/google/android/libraries/inputmethod/metadata/ActionDefJsonAdapter;->d:Labqz;

    .line 68
    .line 69
    iget v2, p2, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->g:I

    .line 70
    .line 71
    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 72
    .line 73
    .line 74
    move-result-object v2

    .line 75
    invoke-virtual {v1, p1, v2}, Labqz;->b(Labrh;Ljava/lang/Object;)V

    .line 76
    .line 77
    .line 78
    const-string v1, "alwaysShowPopup"

    .line 79
    .line 80
    invoke-virtual {p1, v1}, Labrh;->i(Ljava/lang/String;)V

    .line 81
    .line 82
    .line 83
    iget-boolean v1, p2, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->h:Z

    .line 84
    .line 85
    invoke-static {v1}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 86
    .line 87
    .line 88
    move-result-object v1

    .line 89
    invoke-virtual {v0, p1, v1}, Labqz;->b(Labrh;Ljava/lang/Object;)V

    .line 90
    .line 91
    .line 92
    const-string v1, "playMediaEffect"

    .line 93
    .line 94
    invoke-virtual {p1, v1}, Labrh;->i(Ljava/lang/String;)V

    .line 95
    .line 96
    .line 97
    iget-boolean v1, p2, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->i:Z

    .line 98
    .line 99
    invoke-static {v1}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 100
    .line 101
    .line 102
    move-result-object v1

    .line 103
    invoke-virtual {v0, p1, v1}, Labqz;->b(Labrh;Ljava/lang/Object;)V

    .line 104
    .line 105
    .line 106
    const-string v1, "playMediaEffectOnRelease"

    .line 107
    .line 108
    invoke-virtual {p1, v1}, Labrh;->i(Ljava/lang/String;)V

    .line 109
    .line 110
    .line 111
    iget-boolean v1, p2, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->j:Z

    .line 112
    .line 113
    invoke-static {v1}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 114
    .line 115
    .line 116
    move-result-object v1

    .line 117
    invoke-virtual {v0, p1, v1}, Labqz;->b(Labrh;Ljava/lang/Object;)V

    .line 118
    .line 119
    .line 120
    const-string v1, "iconBackgroundLevel"

    .line 121
    .line 122
    invoke-virtual {p1, v1}, Labrh;->i(Ljava/lang/String;)V

    .line 123
    .line 124
    .line 125
    iget-object v1, p0, Lcom/google/android/libraries/inputmethod/metadata/ActionDefJsonAdapter;->e:Labqz;

    .line 126
    .line 127
    iget v2, p2, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->k:I

    .line 128
    .line 129
    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 130
    .line 131
    .line 132
    move-result-object v2

    .line 133
    invoke-virtual {v1, p1, v2}, Labqz;->b(Labrh;Ljava/lang/Object;)V

    .line 134
    .line 135
    .line 136
    const-string v2, "mergeInsertionIndex"

    .line 137
    .line 138
    invoke-virtual {p1, v2}, Labrh;->i(Ljava/lang/String;)V

    .line 139
    .line 140
    .line 141
    iget v2, p2, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->l:I

    .line 142
    .line 143
    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 144
    .line 145
    .line 146
    move-result-object v2

    .line 147
    invoke-virtual {v1, p1, v2}, Labqz;->b(Labrh;Ljava/lang/Object;)V

    .line 148
    .line 149
    .line 150
    const-string v1, "contentDescription"

    .line 151
    .line 152
    invoke-virtual {p1, v1}, Labrh;->i(Ljava/lang/String;)V

    .line 153
    .line 154
    .line 155
    iget-object v1, p0, Lcom/google/android/libraries/inputmethod/metadata/ActionDefJsonAdapter;->f:Labqz;

    .line 156
    .line 157
    iget-object v2, p2, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->m:Ljava/lang/String;

    .line 158
    .line 159
    invoke-virtual {v1, p1, v2}, Labqz;->b(Labrh;Ljava/lang/Object;)V

    .line 160
    .line 161
    .line 162
    const-string v1, "popupLabels"

    .line 163
    .line 164
    invoke-virtual {p1, v1}, Labrh;->i(Ljava/lang/String;)V

    .line 165
    .line 166
    .line 167
    iget-object v1, p0, Lcom/google/android/libraries/inputmethod/metadata/ActionDefJsonAdapter;->g:Labqz;

    .line 168
    .line 169
    iget-object v2, p2, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->n:Lwyx;

    .line 170
    .line 171
    invoke-virtual {v1, p1, v2}, Labqz;->b(Labrh;Ljava/lang/Object;)V

    .line 172
    .line 173
    .line 174
    const-string v1, "popupIcons"

    .line 175
    .line 176
    invoke-virtual {p1, v1}, Labrh;->i(Ljava/lang/String;)V

    .line 177
    .line 178
    .line 179
    iget-object p0, p0, Lcom/google/android/libraries/inputmethod/metadata/ActionDefJsonAdapter;->h:Labqz;

    .line 180
    .line 181
    iget-object v1, p2, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->o:[I

    .line 182
    .line 183
    invoke-virtual {p0, p1, v1}, Labqz;->b(Labrh;Ljava/lang/Object;)V

    .line 184
    .line 185
    .line 186
    const-string p0, "suppressLongClick"

    .line 187
    .line 188
    invoke-virtual {p1, p0}, Labrh;->i(Ljava/lang/String;)V

    .line 189
    .line 190
    .line 191
    iget-boolean p0, p2, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->p:Z

    .line 192
    .line 193
    invoke-static {p0}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 194
    .line 195
    .line 196
    move-result-object p0

    .line 197
    invoke-virtual {v0, p1, p0}, Labqz;->b(Labrh;Ljava/lang/Object;)V

    .line 198
    .line 199
    .line 200
    invoke-virtual {p1}, Labrh;->e()V

    .line 201
    .line 202
    .line 203
    return-void

    .line 204
    :cond_0
    new-instance p0, Ljava/lang/NullPointerException;

    .line 205
    .line 206
    const-string p1, "value was null! Wrap in .nullSafe() to write nullable values."

    .line 207
    .line 208
    invoke-direct {p0, p1}, Ljava/lang/NullPointerException;-><init>(Ljava/lang/String;)V

    .line 209
    .line 210
    .line 211
    throw p0
.end method

.method public final toString()Ljava/lang/String;
    .locals 0

    .line 1
    const-string p0, "GeneratedJsonAdapter(ActionDef)"

    .line 2
    .line 3
    return-object p0
.end method
