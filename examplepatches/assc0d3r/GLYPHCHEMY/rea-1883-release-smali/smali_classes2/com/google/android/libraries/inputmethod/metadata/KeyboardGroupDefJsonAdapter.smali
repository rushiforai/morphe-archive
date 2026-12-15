.class public final Lcom/google/android/libraries/inputmethod/metadata/KeyboardGroupDefJsonAdapter;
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

.field private final i:Laaqh;


# direct methods
.method public constructor <init>(Labrt;)V
    .locals 13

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
    const-string v11, "keyboardDefInfos"

    .line 10
    .line 11
    const-string v12, "overrideKeyboardXmlConditions"

    .line 12
    .line 13
    const-string v0, "variant"

    .line 14
    .line 15
    const-string v1, "variantLabel"

    .line 16
    .line 17
    const-string v2, "pkLanguageTag"

    .line 18
    .line 19
    const-string v3, "pkLayoutType"

    .line 20
    .line 21
    const-string v4, "dynamicLayout"

    .line 22
    .line 23
    const-string v5, "layoutSpecificSettings"

    .line 24
    .line 25
    const-string v6, "layoutSpecificTheme"

    .line 26
    .line 27
    const-string v7, "order"

    .line 28
    .line 29
    const-string v8, "supportsSplitMode"

    .line 30
    .line 31
    const-string v9, "supportsOneHandedMode"

    .line 32
    .line 33
    const-string v10, "isVariantNameMandatory"

    .line 34
    .line 35
    filled-new-array/range {v0 .. v12}, [Ljava/lang/String;

    .line 36
    .line 37
    .line 38
    move-result-object v0

    .line 39
    invoke-static {v0}, Laaab;->a([Ljava/lang/String;)Laaqh;

    .line 40
    .line 41
    .line 42
    move-result-object v0

    .line 43
    iput-object v0, p0, Lcom/google/android/libraries/inputmethod/metadata/KeyboardGroupDefJsonAdapter;->i:Laaqh;

    .line 44
    .line 45
    sget-object v0, Lacuq;->a:Lacuq;

    .line 46
    .line 47
    const-string v1, "variant"

    .line 48
    .line 49
    const-class v2, Ljava/lang/String;

    .line 50
    .line 51
    invoke-virtual {p1, v2, v0, v1}, Labrt;->d(Ljava/lang/reflect/Type;Ljava/util/Set;Ljava/lang/String;)Labqz;

    .line 52
    .line 53
    .line 54
    move-result-object v1

    .line 55
    iput-object v1, p0, Lcom/google/android/libraries/inputmethod/metadata/KeyboardGroupDefJsonAdapter;->a:Labqz;

    .line 56
    .line 57
    sget-object v1, Ljava/lang/Integer;->TYPE:Ljava/lang/Class;

    .line 58
    .line 59
    new-instance v3, Lqet;

    .line 60
    .line 61
    const/4 v4, 0x3

    .line 62
    invoke-direct {v3, v4}, Lqet;-><init>(I)V

    .line 63
    .line 64
    .line 65
    invoke-static {v3}, Lzws;->S(Ljava/lang/Object;)Ljava/util/Set;

    .line 66
    .line 67
    .line 68
    move-result-object v3

    .line 69
    const-string v4, "variantLabel"

    .line 70
    .line 71
    invoke-virtual {p1, v1, v3, v4}, Labrt;->d(Ljava/lang/reflect/Type;Ljava/util/Set;Ljava/lang/String;)Labqz;

    .line 72
    .line 73
    .line 74
    move-result-object v1

    .line 75
    iput-object v1, p0, Lcom/google/android/libraries/inputmethod/metadata/KeyboardGroupDefJsonAdapter;->b:Labqz;

    .line 76
    .line 77
    const-string v1, "dynamicLayout"

    .line 78
    .line 79
    invoke-virtual {p1, v2, v0, v1}, Labrt;->d(Ljava/lang/reflect/Type;Ljava/util/Set;Ljava/lang/String;)Labqz;

    .line 80
    .line 81
    .line 82
    move-result-object v1

    .line 83
    iput-object v1, p0, Lcom/google/android/libraries/inputmethod/metadata/KeyboardGroupDefJsonAdapter;->c:Labqz;

    .line 84
    .line 85
    const-string v1, "layoutSpecificSettings"

    .line 86
    .line 87
    const-class v2, [I

    .line 88
    .line 89
    invoke-virtual {p1, v2, v0, v1}, Labrt;->d(Ljava/lang/reflect/Type;Ljava/util/Set;Ljava/lang/String;)Labqz;

    .line 90
    .line 91
    .line 92
    move-result-object v1

    .line 93
    iput-object v1, p0, Lcom/google/android/libraries/inputmethod/metadata/KeyboardGroupDefJsonAdapter;->d:Labqz;

    .line 94
    .line 95
    const-string v1, "order"

    .line 96
    .line 97
    sget-object v2, Ljava/lang/Integer;->TYPE:Ljava/lang/Class;

    .line 98
    .line 99
    invoke-virtual {p1, v2, v0, v1}, Labrt;->d(Ljava/lang/reflect/Type;Ljava/util/Set;Ljava/lang/String;)Labqz;

    .line 100
    .line 101
    .line 102
    move-result-object v1

    .line 103
    iput-object v1, p0, Lcom/google/android/libraries/inputmethod/metadata/KeyboardGroupDefJsonAdapter;->e:Labqz;

    .line 104
    .line 105
    const-string v1, "supportsSplitMode"

    .line 106
    .line 107
    sget-object v2, Ljava/lang/Boolean;->TYPE:Ljava/lang/Class;

    .line 108
    .line 109
    invoke-virtual {p1, v2, v0, v1}, Labrt;->d(Ljava/lang/reflect/Type;Ljava/util/Set;Ljava/lang/String;)Labqz;

    .line 110
    .line 111
    .line 112
    move-result-object v1

    .line 113
    iput-object v1, p0, Lcom/google/android/libraries/inputmethod/metadata/KeyboardGroupDefJsonAdapter;->f:Labqz;

    .line 114
    .line 115
    const-class v1, Lqge;

    .line 116
    .line 117
    const/4 v2, 0x2

    .line 118
    new-array v2, v2, [Ljava/lang/reflect/Type;

    .line 119
    .line 120
    const/4 v3, 0x0

    .line 121
    aput-object v1, v2, v3

    .line 122
    .line 123
    const/4 v1, 0x1

    .line 124
    const-class v3, Lcom/google/android/libraries/inputmethod/metadata/KeyboardDefInfo;

    .line 125
    .line 126
    aput-object v3, v2, v1

    .line 127
    .line 128
    const-class v1, Lwze;

    .line 129
    .line 130
    invoke-static {v1, v2}, Laajw;->c(Ljava/lang/reflect/Type;[Ljava/lang/reflect/Type;)Ljava/lang/reflect/ParameterizedType;

    .line 131
    .line 132
    .line 133
    move-result-object v1

    .line 134
    const-string v2, "keyboardDefInfos"

    .line 135
    .line 136
    invoke-virtual {p1, v1, v0, v2}, Labrt;->d(Ljava/lang/reflect/Type;Ljava/util/Set;Ljava/lang/String;)Labqz;

    .line 137
    .line 138
    .line 139
    move-result-object v1

    .line 140
    iput-object v1, p0, Lcom/google/android/libraries/inputmethod/metadata/KeyboardGroupDefJsonAdapter;->g:Labqz;

    .line 141
    .line 142
    const-string v1, "overrideKeyboardXmlConditions"

    .line 143
    .line 144
    const-class v2, Lcom/google/android/libraries/inputmethod/metadata/OverrideKeyboardXmlConditionsDef;

    .line 145
    .line 146
    invoke-virtual {p1, v2, v0, v1}, Labrt;->d(Ljava/lang/reflect/Type;Ljava/util/Set;Ljava/lang/String;)Labqz;

    .line 147
    .line 148
    .line 149
    move-result-object p1

    .line 150
    iput-object p1, p0, Lcom/google/android/libraries/inputmethod/metadata/KeyboardGroupDefJsonAdapter;->h:Labqz;

    .line 151
    .line 152
    return-void
.end method


# virtual methods
.method public final bridge synthetic a(Labre;)Ljava/lang/Object;
    .locals 28

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v1, p1

    .line 4
    .line 5
    invoke-virtual {v1}, Labre;->g()V

    .line 6
    .line 7
    .line 8
    const/4 v2, 0x0

    .line 9
    move-object v3, v2

    .line 10
    move-object v4, v3

    .line 11
    move-object v5, v4

    .line 12
    move-object v6, v5

    .line 13
    move-object v7, v6

    .line 14
    move-object v8, v7

    .line 15
    move-object v9, v8

    .line 16
    move-object v10, v9

    .line 17
    move-object v11, v10

    .line 18
    move-object v12, v11

    .line 19
    move-object v14, v12

    .line 20
    move-object v15, v14

    .line 21
    :goto_0
    invoke-virtual {v1}, Labre;->m()Z

    .line 22
    .line 23
    .line 24
    move-result v13

    .line 25
    move-object/from16 v16, v2

    .line 26
    .line 27
    const-string v2, "overrideKeyboardXmlConditions"

    .line 28
    .line 29
    move-object/from16 v17, v3

    .line 30
    .line 31
    const-string v3, "keyboardDefInfos"

    .line 32
    .line 33
    move-object/from16 v18, v4

    .line 34
    .line 35
    const-string v4, "isVariantNameMandatory"

    .line 36
    .line 37
    move-object/from16 v19, v5

    .line 38
    .line 39
    const-string v5, "supportsOneHandedMode"

    .line 40
    .line 41
    move-object/from16 v20, v6

    .line 42
    .line 43
    const-string v6, "supportsSplitMode"

    .line 44
    .line 45
    move-object/from16 v21, v7

    .line 46
    .line 47
    const-string v7, "order"

    .line 48
    .line 49
    move-object/from16 v22, v8

    .line 50
    .line 51
    const-string v8, "layoutSpecificTheme"

    .line 52
    .line 53
    move-object/from16 v23, v9

    .line 54
    .line 55
    const-string v9, "layoutSpecificSettings"

    .line 56
    .line 57
    move-object/from16 v24, v10

    .line 58
    .line 59
    const-string v10, "pkLayoutType"

    .line 60
    .line 61
    move-object/from16 v25, v11

    .line 62
    .line 63
    const-string v11, "pkLanguageTag"

    .line 64
    .line 65
    move-object/from16 v26, v12

    .line 66
    .line 67
    const-string v12, "variantLabel"

    .line 68
    .line 69
    move/from16 v27, v13

    .line 70
    .line 71
    const-string v13, "variant"

    .line 72
    .line 73
    if-eqz v27, :cond_c

    .line 74
    .line 75
    move-object/from16 v27, v14

    .line 76
    .line 77
    iget-object v14, v0, Lcom/google/android/libraries/inputmethod/metadata/KeyboardGroupDefJsonAdapter;->i:Laaqh;

    .line 78
    .line 79
    invoke-virtual {v1, v14}, Labre;->p(Laaqh;)I

    .line 80
    .line 81
    .line 82
    move-result v14

    .line 83
    packed-switch v14, :pswitch_data_0

    .line 84
    .line 85
    .line 86
    goto/16 :goto_1

    .line 87
    .line 88
    :pswitch_0
    iget-object v3, v0, Lcom/google/android/libraries/inputmethod/metadata/KeyboardGroupDefJsonAdapter;->h:Labqz;

    .line 89
    .line 90
    invoke-virtual {v3, v1}, Labqz;->a(Labre;)Ljava/lang/Object;

    .line 91
    .line 92
    .line 93
    move-result-object v3

    .line 94
    check-cast v3, Lcom/google/android/libraries/inputmethod/metadata/OverrideKeyboardXmlConditionsDef;

    .line 95
    .line 96
    if-eqz v3, :cond_0

    .line 97
    .line 98
    move-object v15, v3

    .line 99
    goto/16 :goto_1

    .line 100
    .line 101
    :cond_0
    invoke-static {v2, v2, v1}, Labsj;->c(Ljava/lang/String;Ljava/lang/String;Labre;)Labrb;

    .line 102
    .line 103
    .line 104
    move-result-object v0

    .line 105
    throw v0

    .line 106
    :pswitch_1
    iget-object v2, v0, Lcom/google/android/libraries/inputmethod/metadata/KeyboardGroupDefJsonAdapter;->g:Labqz;

    .line 107
    .line 108
    invoke-virtual {v2, v1}, Labqz;->a(Labre;)Ljava/lang/Object;

    .line 109
    .line 110
    .line 111
    move-result-object v2

    .line 112
    check-cast v2, Lwze;

    .line 113
    .line 114
    if-eqz v2, :cond_1

    .line 115
    .line 116
    move-object v14, v2

    .line 117
    move-object/from16 v2, v16

    .line 118
    .line 119
    move-object/from16 v3, v17

    .line 120
    .line 121
    move-object/from16 v4, v18

    .line 122
    .line 123
    move-object/from16 v5, v19

    .line 124
    .line 125
    move-object/from16 v6, v20

    .line 126
    .line 127
    move-object/from16 v7, v21

    .line 128
    .line 129
    move-object/from16 v8, v22

    .line 130
    .line 131
    move-object/from16 v9, v23

    .line 132
    .line 133
    move-object/from16 v10, v24

    .line 134
    .line 135
    move-object/from16 v11, v25

    .line 136
    .line 137
    move-object/from16 v12, v26

    .line 138
    .line 139
    goto/16 :goto_c

    .line 140
    .line 141
    :cond_1
    invoke-static {v3, v3, v1}, Labsj;->c(Ljava/lang/String;Ljava/lang/String;Labre;)Labrb;

    .line 142
    .line 143
    .line 144
    move-result-object v0

    .line 145
    throw v0

    .line 146
    :pswitch_2
    iget-object v2, v0, Lcom/google/android/libraries/inputmethod/metadata/KeyboardGroupDefJsonAdapter;->f:Labqz;

    .line 147
    .line 148
    invoke-virtual {v2, v1}, Labqz;->a(Labre;)Ljava/lang/Object;

    .line 149
    .line 150
    .line 151
    move-result-object v2

    .line 152
    check-cast v2, Ljava/lang/Boolean;

    .line 153
    .line 154
    if-eqz v2, :cond_2

    .line 155
    .line 156
    move-object v11, v2

    .line 157
    move-object/from16 v2, v16

    .line 158
    .line 159
    move-object/from16 v3, v17

    .line 160
    .line 161
    move-object/from16 v4, v18

    .line 162
    .line 163
    move-object/from16 v5, v19

    .line 164
    .line 165
    move-object/from16 v6, v20

    .line 166
    .line 167
    move-object/from16 v7, v21

    .line 168
    .line 169
    move-object/from16 v8, v22

    .line 170
    .line 171
    move-object/from16 v9, v23

    .line 172
    .line 173
    move-object/from16 v10, v24

    .line 174
    .line 175
    goto/16 :goto_a

    .line 176
    .line 177
    :cond_2
    invoke-static {v4, v4, v1}, Labsj;->c(Ljava/lang/String;Ljava/lang/String;Labre;)Labrb;

    .line 178
    .line 179
    .line 180
    move-result-object v0

    .line 181
    throw v0

    .line 182
    :pswitch_3
    iget-object v2, v0, Lcom/google/android/libraries/inputmethod/metadata/KeyboardGroupDefJsonAdapter;->f:Labqz;

    .line 183
    .line 184
    invoke-virtual {v2, v1}, Labqz;->a(Labre;)Ljava/lang/Object;

    .line 185
    .line 186
    .line 187
    move-result-object v2

    .line 188
    check-cast v2, Ljava/lang/Boolean;

    .line 189
    .line 190
    if-eqz v2, :cond_3

    .line 191
    .line 192
    move-object v10, v2

    .line 193
    move-object/from16 v2, v16

    .line 194
    .line 195
    move-object/from16 v3, v17

    .line 196
    .line 197
    move-object/from16 v4, v18

    .line 198
    .line 199
    move-object/from16 v5, v19

    .line 200
    .line 201
    move-object/from16 v6, v20

    .line 202
    .line 203
    move-object/from16 v7, v21

    .line 204
    .line 205
    move-object/from16 v8, v22

    .line 206
    .line 207
    move-object/from16 v9, v23

    .line 208
    .line 209
    goto/16 :goto_9

    .line 210
    .line 211
    :cond_3
    invoke-static {v5, v5, v1}, Labsj;->c(Ljava/lang/String;Ljava/lang/String;Labre;)Labrb;

    .line 212
    .line 213
    .line 214
    move-result-object v0

    .line 215
    throw v0

    .line 216
    :pswitch_4
    iget-object v2, v0, Lcom/google/android/libraries/inputmethod/metadata/KeyboardGroupDefJsonAdapter;->f:Labqz;

    .line 217
    .line 218
    invoke-virtual {v2, v1}, Labqz;->a(Labre;)Ljava/lang/Object;

    .line 219
    .line 220
    .line 221
    move-result-object v2

    .line 222
    check-cast v2, Ljava/lang/Boolean;

    .line 223
    .line 224
    if-eqz v2, :cond_4

    .line 225
    .line 226
    move-object v9, v2

    .line 227
    move-object/from16 v2, v16

    .line 228
    .line 229
    move-object/from16 v3, v17

    .line 230
    .line 231
    move-object/from16 v4, v18

    .line 232
    .line 233
    move-object/from16 v5, v19

    .line 234
    .line 235
    move-object/from16 v6, v20

    .line 236
    .line 237
    move-object/from16 v7, v21

    .line 238
    .line 239
    move-object/from16 v8, v22

    .line 240
    .line 241
    goto/16 :goto_8

    .line 242
    .line 243
    :cond_4
    invoke-static {v6, v6, v1}, Labsj;->c(Ljava/lang/String;Ljava/lang/String;Labre;)Labrb;

    .line 244
    .line 245
    .line 246
    move-result-object v0

    .line 247
    throw v0

    .line 248
    :pswitch_5
    iget-object v2, v0, Lcom/google/android/libraries/inputmethod/metadata/KeyboardGroupDefJsonAdapter;->e:Labqz;

    .line 249
    .line 250
    invoke-virtual {v2, v1}, Labqz;->a(Labre;)Ljava/lang/Object;

    .line 251
    .line 252
    .line 253
    move-result-object v2

    .line 254
    check-cast v2, Ljava/lang/Integer;

    .line 255
    .line 256
    if-eqz v2, :cond_5

    .line 257
    .line 258
    move-object v7, v2

    .line 259
    move-object/from16 v2, v16

    .line 260
    .line 261
    move-object/from16 v3, v17

    .line 262
    .line 263
    move-object/from16 v4, v18

    .line 264
    .line 265
    move-object/from16 v5, v19

    .line 266
    .line 267
    move-object/from16 v6, v20

    .line 268
    .line 269
    goto/16 :goto_6

    .line 270
    .line 271
    :cond_5
    invoke-static {v7, v7, v1}, Labsj;->c(Ljava/lang/String;Ljava/lang/String;Labre;)Labrb;

    .line 272
    .line 273
    .line 274
    move-result-object v0

    .line 275
    throw v0

    .line 276
    :pswitch_6
    iget-object v2, v0, Lcom/google/android/libraries/inputmethod/metadata/KeyboardGroupDefJsonAdapter;->b:Labqz;

    .line 277
    .line 278
    invoke-virtual {v2, v1}, Labqz;->a(Labre;)Ljava/lang/Object;

    .line 279
    .line 280
    .line 281
    move-result-object v2

    .line 282
    check-cast v2, Ljava/lang/Integer;

    .line 283
    .line 284
    if-eqz v2, :cond_6

    .line 285
    .line 286
    move-object v4, v2

    .line 287
    move-object/from16 v2, v16

    .line 288
    .line 289
    move-object/from16 v3, v17

    .line 290
    .line 291
    goto/16 :goto_3

    .line 292
    .line 293
    :cond_6
    invoke-static {v8, v8, v1}, Labsj;->c(Ljava/lang/String;Ljava/lang/String;Labre;)Labrb;

    .line 294
    .line 295
    .line 296
    move-result-object v0

    .line 297
    throw v0

    .line 298
    :pswitch_7
    iget-object v2, v0, Lcom/google/android/libraries/inputmethod/metadata/KeyboardGroupDefJsonAdapter;->d:Labqz;

    .line 299
    .line 300
    invoke-virtual {v2, v1}, Labqz;->a(Labre;)Ljava/lang/Object;

    .line 301
    .line 302
    .line 303
    move-result-object v2

    .line 304
    check-cast v2, [I

    .line 305
    .line 306
    if-eqz v2, :cond_7

    .line 307
    .line 308
    move-object v8, v2

    .line 309
    move-object/from16 v2, v16

    .line 310
    .line 311
    move-object/from16 v3, v17

    .line 312
    .line 313
    move-object/from16 v4, v18

    .line 314
    .line 315
    move-object/from16 v5, v19

    .line 316
    .line 317
    move-object/from16 v6, v20

    .line 318
    .line 319
    move-object/from16 v7, v21

    .line 320
    .line 321
    goto/16 :goto_7

    .line 322
    .line 323
    :cond_7
    invoke-static {v9, v9, v1}, Labsj;->c(Ljava/lang/String;Ljava/lang/String;Labre;)Labrb;

    .line 324
    .line 325
    .line 326
    move-result-object v0

    .line 327
    throw v0

    .line 328
    :pswitch_8
    iget-object v2, v0, Lcom/google/android/libraries/inputmethod/metadata/KeyboardGroupDefJsonAdapter;->c:Labqz;

    .line 329
    .line 330
    invoke-virtual {v2, v1}, Labqz;->a(Labre;)Ljava/lang/Object;

    .line 331
    .line 332
    .line 333
    move-result-object v2

    .line 334
    check-cast v2, Ljava/lang/String;

    .line 335
    .line 336
    move-object v12, v2

    .line 337
    move-object/from16 v2, v16

    .line 338
    .line 339
    move-object/from16 v3, v17

    .line 340
    .line 341
    move-object/from16 v4, v18

    .line 342
    .line 343
    move-object/from16 v5, v19

    .line 344
    .line 345
    move-object/from16 v6, v20

    .line 346
    .line 347
    move-object/from16 v7, v21

    .line 348
    .line 349
    move-object/from16 v8, v22

    .line 350
    .line 351
    move-object/from16 v9, v23

    .line 352
    .line 353
    move-object/from16 v10, v24

    .line 354
    .line 355
    move-object/from16 v11, v25

    .line 356
    .line 357
    goto/16 :goto_b

    .line 358
    .line 359
    :pswitch_9
    iget-object v2, v0, Lcom/google/android/libraries/inputmethod/metadata/KeyboardGroupDefJsonAdapter;->a:Labqz;

    .line 360
    .line 361
    invoke-virtual {v2, v1}, Labqz;->a(Labre;)Ljava/lang/Object;

    .line 362
    .line 363
    .line 364
    move-result-object v2

    .line 365
    check-cast v2, Ljava/lang/String;

    .line 366
    .line 367
    if-eqz v2, :cond_8

    .line 368
    .line 369
    move-object v6, v2

    .line 370
    move-object/from16 v2, v16

    .line 371
    .line 372
    move-object/from16 v3, v17

    .line 373
    .line 374
    move-object/from16 v4, v18

    .line 375
    .line 376
    move-object/from16 v5, v19

    .line 377
    .line 378
    goto :goto_5

    .line 379
    :cond_8
    invoke-static {v10, v10, v1}, Labsj;->c(Ljava/lang/String;Ljava/lang/String;Labre;)Labrb;

    .line 380
    .line 381
    .line 382
    move-result-object v0

    .line 383
    throw v0

    .line 384
    :pswitch_a
    iget-object v2, v0, Lcom/google/android/libraries/inputmethod/metadata/KeyboardGroupDefJsonAdapter;->a:Labqz;

    .line 385
    .line 386
    invoke-virtual {v2, v1}, Labqz;->a(Labre;)Ljava/lang/Object;

    .line 387
    .line 388
    .line 389
    move-result-object v2

    .line 390
    check-cast v2, Ljava/lang/String;

    .line 391
    .line 392
    if-eqz v2, :cond_9

    .line 393
    .line 394
    move-object v5, v2

    .line 395
    move-object/from16 v2, v16

    .line 396
    .line 397
    move-object/from16 v3, v17

    .line 398
    .line 399
    move-object/from16 v4, v18

    .line 400
    .line 401
    goto :goto_4

    .line 402
    :cond_9
    invoke-static {v11, v11, v1}, Labsj;->c(Ljava/lang/String;Ljava/lang/String;Labre;)Labrb;

    .line 403
    .line 404
    .line 405
    move-result-object v0

    .line 406
    throw v0

    .line 407
    :pswitch_b
    iget-object v2, v0, Lcom/google/android/libraries/inputmethod/metadata/KeyboardGroupDefJsonAdapter;->b:Labqz;

    .line 408
    .line 409
    invoke-virtual {v2, v1}, Labqz;->a(Labre;)Ljava/lang/Object;

    .line 410
    .line 411
    .line 412
    move-result-object v2

    .line 413
    check-cast v2, Ljava/lang/Integer;

    .line 414
    .line 415
    if-nez v2, :cond_b

    .line 416
    .line 417
    invoke-static {v12, v12, v1}, Labsj;->c(Ljava/lang/String;Ljava/lang/String;Labre;)Labrb;

    .line 418
    .line 419
    .line 420
    move-result-object v0

    .line 421
    throw v0

    .line 422
    :pswitch_c
    iget-object v2, v0, Lcom/google/android/libraries/inputmethod/metadata/KeyboardGroupDefJsonAdapter;->a:Labqz;

    .line 423
    .line 424
    invoke-virtual {v2, v1}, Labqz;->a(Labre;)Ljava/lang/Object;

    .line 425
    .line 426
    .line 427
    move-result-object v2

    .line 428
    check-cast v2, Ljava/lang/String;

    .line 429
    .line 430
    if-eqz v2, :cond_a

    .line 431
    .line 432
    move-object v3, v2

    .line 433
    move-object/from16 v2, v16

    .line 434
    .line 435
    goto :goto_2

    .line 436
    :cond_a
    invoke-static {v13, v13, v1}, Labsj;->c(Ljava/lang/String;Ljava/lang/String;Labre;)Labrb;

    .line 437
    .line 438
    .line 439
    move-result-object v0

    .line 440
    throw v0

    .line 441
    :pswitch_d
    invoke-virtual {v1}, Labre;->k()V

    .line 442
    .line 443
    .line 444
    invoke-virtual {v1}, Labre;->l()V

    .line 445
    .line 446
    .line 447
    :goto_1
    move-object/from16 v2, v16

    .line 448
    .line 449
    :cond_b
    move-object/from16 v3, v17

    .line 450
    .line 451
    :goto_2
    move-object/from16 v4, v18

    .line 452
    .line 453
    :goto_3
    move-object/from16 v5, v19

    .line 454
    .line 455
    :goto_4
    move-object/from16 v6, v20

    .line 456
    .line 457
    :goto_5
    move-object/from16 v7, v21

    .line 458
    .line 459
    :goto_6
    move-object/from16 v8, v22

    .line 460
    .line 461
    :goto_7
    move-object/from16 v9, v23

    .line 462
    .line 463
    :goto_8
    move-object/from16 v10, v24

    .line 464
    .line 465
    :goto_9
    move-object/from16 v11, v25

    .line 466
    .line 467
    :goto_a
    move-object/from16 v12, v26

    .line 468
    .line 469
    :goto_b
    move-object/from16 v14, v27

    .line 470
    .line 471
    :goto_c
    goto/16 :goto_0

    .line 472
    .line 473
    :cond_c
    move-object/from16 v27, v14

    .line 474
    .line 475
    invoke-virtual {v1}, Labre;->i()V

    .line 476
    .line 477
    .line 478
    move-object v0, v2

    .line 479
    new-instance v2, Lcom/google/android/libraries/inputmethod/metadata/KeyboardGroupDef;

    .line 480
    .line 481
    if-eqz v17, :cond_18

    .line 482
    .line 483
    if-eqz v16, :cond_17

    .line 484
    .line 485
    invoke-virtual/range {v16 .. v16}, Ljava/lang/Integer;->intValue()I

    .line 486
    .line 487
    .line 488
    move-result v12

    .line 489
    if-eqz v19, :cond_16

    .line 490
    .line 491
    if-eqz v20, :cond_15

    .line 492
    .line 493
    if-eqz v22, :cond_14

    .line 494
    .line 495
    if-eqz v18, :cond_13

    .line 496
    .line 497
    invoke-virtual/range {v18 .. v18}, Ljava/lang/Integer;->intValue()I

    .line 498
    .line 499
    .line 500
    move-result v9

    .line 501
    if-eqz v21, :cond_12

    .line 502
    .line 503
    invoke-virtual/range {v21 .. v21}, Ljava/lang/Integer;->intValue()I

    .line 504
    .line 505
    .line 506
    move-result v10

    .line 507
    if-eqz v23, :cond_11

    .line 508
    .line 509
    invoke-virtual/range {v23 .. v23}, Ljava/lang/Boolean;->booleanValue()Z

    .line 510
    .line 511
    .line 512
    move-result v11

    .line 513
    if-eqz v24, :cond_10

    .line 514
    .line 515
    invoke-virtual/range {v24 .. v24}, Ljava/lang/Boolean;->booleanValue()Z

    .line 516
    .line 517
    .line 518
    move-result v5

    .line 519
    if-eqz v25, :cond_f

    .line 520
    .line 521
    invoke-virtual/range {v25 .. v25}, Ljava/lang/Boolean;->booleanValue()Z

    .line 522
    .line 523
    .line 524
    move-result v13

    .line 525
    if-eqz v27, :cond_e

    .line 526
    .line 527
    if-eqz v15, :cond_d

    .line 528
    .line 529
    move v4, v12

    .line 530
    move-object/from16 v3, v17

    .line 531
    .line 532
    move-object/from16 v6, v20

    .line 533
    .line 534
    move-object/from16 v8, v22

    .line 535
    .line 536
    move-object/from16 v7, v26

    .line 537
    .line 538
    move-object/from16 v14, v27

    .line 539
    .line 540
    move v12, v5

    .line 541
    move-object/from16 v5, v19

    .line 542
    .line 543
    invoke-direct/range {v2 .. v15}, Lcom/google/android/libraries/inputmethod/metadata/KeyboardGroupDef;-><init>(Ljava/lang/String;ILjava/lang/String;Ljava/lang/String;Ljava/lang/String;[IIIZZZLwze;Lcom/google/android/libraries/inputmethod/metadata/OverrideKeyboardXmlConditionsDef;)V

    .line 544
    .line 545
    .line 546
    return-object v2

    .line 547
    :cond_d
    invoke-static {v0, v0, v1}, Labsj;->b(Ljava/lang/String;Ljava/lang/String;Labre;)Labrb;

    .line 548
    .line 549
    .line 550
    move-result-object v0

    .line 551
    throw v0

    .line 552
    :cond_e
    invoke-static {v3, v3, v1}, Labsj;->b(Ljava/lang/String;Ljava/lang/String;Labre;)Labrb;

    .line 553
    .line 554
    .line 555
    move-result-object v0

    .line 556
    throw v0

    .line 557
    :cond_f
    invoke-static {v4, v4, v1}, Labsj;->b(Ljava/lang/String;Ljava/lang/String;Labre;)Labrb;

    .line 558
    .line 559
    .line 560
    move-result-object v0

    .line 561
    throw v0

    .line 562
    :cond_10
    invoke-static {v5, v5, v1}, Labsj;->b(Ljava/lang/String;Ljava/lang/String;Labre;)Labrb;

    .line 563
    .line 564
    .line 565
    move-result-object v0

    .line 566
    throw v0

    .line 567
    :cond_11
    invoke-static {v6, v6, v1}, Labsj;->b(Ljava/lang/String;Ljava/lang/String;Labre;)Labrb;

    .line 568
    .line 569
    .line 570
    move-result-object v0

    .line 571
    throw v0

    .line 572
    :cond_12
    invoke-static {v7, v7, v1}, Labsj;->b(Ljava/lang/String;Ljava/lang/String;Labre;)Labrb;

    .line 573
    .line 574
    .line 575
    move-result-object v0

    .line 576
    throw v0

    .line 577
    :cond_13
    invoke-static {v8, v8, v1}, Labsj;->b(Ljava/lang/String;Ljava/lang/String;Labre;)Labrb;

    .line 578
    .line 579
    .line 580
    move-result-object v0

    .line 581
    throw v0

    .line 582
    :cond_14
    invoke-static {v9, v9, v1}, Labsj;->b(Ljava/lang/String;Ljava/lang/String;Labre;)Labrb;

    .line 583
    .line 584
    .line 585
    move-result-object v0

    .line 586
    throw v0

    .line 587
    :cond_15
    invoke-static {v10, v10, v1}, Labsj;->b(Ljava/lang/String;Ljava/lang/String;Labre;)Labrb;

    .line 588
    .line 589
    .line 590
    move-result-object v0

    .line 591
    throw v0

    .line 592
    :cond_16
    invoke-static {v11, v11, v1}, Labsj;->b(Ljava/lang/String;Ljava/lang/String;Labre;)Labrb;

    .line 593
    .line 594
    .line 595
    move-result-object v0

    .line 596
    throw v0

    .line 597
    :cond_17
    invoke-static {v12, v12, v1}, Labsj;->b(Ljava/lang/String;Ljava/lang/String;Labre;)Labrb;

    .line 598
    .line 599
    .line 600
    move-result-object v0

    .line 601
    throw v0

    .line 602
    :cond_18
    invoke-static {v13, v13, v1}, Labsj;->b(Ljava/lang/String;Ljava/lang/String;Labre;)Labrb;

    .line 603
    .line 604
    .line 605
    move-result-object v0

    .line 606
    throw v0

    .line 607
    :pswitch_data_0
    .packed-switch -0x1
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
    check-cast p2, Lcom/google/android/libraries/inputmethod/metadata/KeyboardGroupDef;

    .line 2
    .line 3
    if-eqz p2, :cond_0

    .line 4
    .line 5
    invoke-virtual {p1}, Labrh;->d()V

    .line 6
    .line 7
    .line 8
    const-string v0, "variant"

    .line 9
    .line 10
    invoke-virtual {p1, v0}, Labrh;->i(Ljava/lang/String;)V

    .line 11
    .line 12
    .line 13
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/metadata/KeyboardGroupDefJsonAdapter;->a:Labqz;

    .line 14
    .line 15
    iget-object v1, p2, Lcom/google/android/libraries/inputmethod/metadata/KeyboardGroupDef;->c:Ljava/lang/String;

    .line 16
    .line 17
    invoke-virtual {v0, p1, v1}, Labqz;->b(Labrh;Ljava/lang/Object;)V

    .line 18
    .line 19
    .line 20
    const-string v1, "variantLabel"

    .line 21
    .line 22
    invoke-virtual {p1, v1}, Labrh;->i(Ljava/lang/String;)V

    .line 23
    .line 24
    .line 25
    iget-object v1, p0, Lcom/google/android/libraries/inputmethod/metadata/KeyboardGroupDefJsonAdapter;->b:Labqz;

    .line 26
    .line 27
    iget v2, p2, Lcom/google/android/libraries/inputmethod/metadata/KeyboardGroupDef;->d:I

    .line 28
    .line 29
    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 30
    .line 31
    .line 32
    move-result-object v2

    .line 33
    invoke-virtual {v1, p1, v2}, Labqz;->b(Labrh;Ljava/lang/Object;)V

    .line 34
    .line 35
    .line 36
    const-string v2, "pkLanguageTag"

    .line 37
    .line 38
    invoke-virtual {p1, v2}, Labrh;->i(Ljava/lang/String;)V

    .line 39
    .line 40
    .line 41
    iget-object v2, p2, Lcom/google/android/libraries/inputmethod/metadata/KeyboardGroupDef;->e:Ljava/lang/String;

    .line 42
    .line 43
    invoke-virtual {v0, p1, v2}, Labqz;->b(Labrh;Ljava/lang/Object;)V

    .line 44
    .line 45
    .line 46
    const-string v2, "pkLayoutType"

    .line 47
    .line 48
    invoke-virtual {p1, v2}, Labrh;->i(Ljava/lang/String;)V

    .line 49
    .line 50
    .line 51
    iget-object v2, p2, Lcom/google/android/libraries/inputmethod/metadata/KeyboardGroupDef;->f:Ljava/lang/String;

    .line 52
    .line 53
    invoke-virtual {v0, p1, v2}, Labqz;->b(Labrh;Ljava/lang/Object;)V

    .line 54
    .line 55
    .line 56
    const-string v0, "dynamicLayout"

    .line 57
    .line 58
    invoke-virtual {p1, v0}, Labrh;->i(Ljava/lang/String;)V

    .line 59
    .line 60
    .line 61
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/metadata/KeyboardGroupDefJsonAdapter;->c:Labqz;

    .line 62
    .line 63
    iget-object v2, p2, Lcom/google/android/libraries/inputmethod/metadata/KeyboardGroupDef;->g:Ljava/lang/String;

    .line 64
    .line 65
    invoke-virtual {v0, p1, v2}, Labqz;->b(Labrh;Ljava/lang/Object;)V

    .line 66
    .line 67
    .line 68
    const-string v0, "layoutSpecificSettings"

    .line 69
    .line 70
    invoke-virtual {p1, v0}, Labrh;->i(Ljava/lang/String;)V

    .line 71
    .line 72
    .line 73
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/metadata/KeyboardGroupDefJsonAdapter;->d:Labqz;

    .line 74
    .line 75
    iget-object v2, p2, Lcom/google/android/libraries/inputmethod/metadata/KeyboardGroupDef;->h:[I

    .line 76
    .line 77
    invoke-virtual {v0, p1, v2}, Labqz;->b(Labrh;Ljava/lang/Object;)V

    .line 78
    .line 79
    .line 80
    const-string v0, "layoutSpecificTheme"

    .line 81
    .line 82
    invoke-virtual {p1, v0}, Labrh;->i(Ljava/lang/String;)V

    .line 83
    .line 84
    .line 85
    iget v0, p2, Lcom/google/android/libraries/inputmethod/metadata/KeyboardGroupDef;->i:I

    .line 86
    .line 87
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 88
    .line 89
    .line 90
    move-result-object v0

    .line 91
    invoke-virtual {v1, p1, v0}, Labqz;->b(Labrh;Ljava/lang/Object;)V

    .line 92
    .line 93
    .line 94
    const-string v0, "order"

    .line 95
    .line 96
    invoke-virtual {p1, v0}, Labrh;->i(Ljava/lang/String;)V

    .line 97
    .line 98
    .line 99
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/metadata/KeyboardGroupDefJsonAdapter;->e:Labqz;

    .line 100
    .line 101
    iget v1, p2, Lcom/google/android/libraries/inputmethod/metadata/KeyboardGroupDef;->j:I

    .line 102
    .line 103
    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 104
    .line 105
    .line 106
    move-result-object v1

    .line 107
    invoke-virtual {v0, p1, v1}, Labqz;->b(Labrh;Ljava/lang/Object;)V

    .line 108
    .line 109
    .line 110
    const-string v0, "supportsSplitMode"

    .line 111
    .line 112
    invoke-virtual {p1, v0}, Labrh;->i(Ljava/lang/String;)V

    .line 113
    .line 114
    .line 115
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/metadata/KeyboardGroupDefJsonAdapter;->f:Labqz;

    .line 116
    .line 117
    iget-boolean v1, p2, Lcom/google/android/libraries/inputmethod/metadata/KeyboardGroupDef;->k:Z

    .line 118
    .line 119
    invoke-static {v1}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 120
    .line 121
    .line 122
    move-result-object v1

    .line 123
    invoke-virtual {v0, p1, v1}, Labqz;->b(Labrh;Ljava/lang/Object;)V

    .line 124
    .line 125
    .line 126
    const-string v1, "supportsOneHandedMode"

    .line 127
    .line 128
    invoke-virtual {p1, v1}, Labrh;->i(Ljava/lang/String;)V

    .line 129
    .line 130
    .line 131
    iget-boolean v1, p2, Lcom/google/android/libraries/inputmethod/metadata/KeyboardGroupDef;->l:Z

    .line 132
    .line 133
    invoke-static {v1}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 134
    .line 135
    .line 136
    move-result-object v1

    .line 137
    invoke-virtual {v0, p1, v1}, Labqz;->b(Labrh;Ljava/lang/Object;)V

    .line 138
    .line 139
    .line 140
    const-string v1, "isVariantNameMandatory"

    .line 141
    .line 142
    invoke-virtual {p1, v1}, Labrh;->i(Ljava/lang/String;)V

    .line 143
    .line 144
    .line 145
    iget-boolean v1, p2, Lcom/google/android/libraries/inputmethod/metadata/KeyboardGroupDef;->m:Z

    .line 146
    .line 147
    invoke-static {v1}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 148
    .line 149
    .line 150
    move-result-object v1

    .line 151
    invoke-virtual {v0, p1, v1}, Labqz;->b(Labrh;Ljava/lang/Object;)V

    .line 152
    .line 153
    .line 154
    const-string v0, "keyboardDefInfos"

    .line 155
    .line 156
    invoke-virtual {p1, v0}, Labrh;->i(Ljava/lang/String;)V

    .line 157
    .line 158
    .line 159
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/metadata/KeyboardGroupDefJsonAdapter;->g:Labqz;

    .line 160
    .line 161
    iget-object v1, p2, Lcom/google/android/libraries/inputmethod/metadata/KeyboardGroupDef;->n:Lwze;

    .line 162
    .line 163
    invoke-virtual {v0, p1, v1}, Labqz;->b(Labrh;Ljava/lang/Object;)V

    .line 164
    .line 165
    .line 166
    const-string v0, "overrideKeyboardXmlConditions"

    .line 167
    .line 168
    invoke-virtual {p1, v0}, Labrh;->i(Ljava/lang/String;)V

    .line 169
    .line 170
    .line 171
    iget-object p0, p0, Lcom/google/android/libraries/inputmethod/metadata/KeyboardGroupDefJsonAdapter;->h:Labqz;

    .line 172
    .line 173
    iget-object p2, p2, Lcom/google/android/libraries/inputmethod/metadata/KeyboardGroupDef;->o:Lcom/google/android/libraries/inputmethod/metadata/OverrideKeyboardXmlConditionsDef;

    .line 174
    .line 175
    invoke-virtual {p0, p1, p2}, Labqz;->b(Labrh;Ljava/lang/Object;)V

    .line 176
    .line 177
    .line 178
    invoke-virtual {p1}, Labrh;->e()V

    .line 179
    .line 180
    .line 181
    return-void

    .line 182
    :cond_0
    new-instance p0, Ljava/lang/NullPointerException;

    .line 183
    .line 184
    const-string p1, "value was null! Wrap in .nullSafe() to write nullable values."

    .line 185
    .line 186
    invoke-direct {p0, p1}, Ljava/lang/NullPointerException;-><init>(Ljava/lang/String;)V

    .line 187
    .line 188
    .line 189
    throw p0
.end method

.method public final toString()Ljava/lang/String;
    .locals 0

    .line 1
    const-string p0, "GeneratedJsonAdapter(KeyboardGroupDef)"

    .line 2
    .line 3
    return-object p0
.end method
