.class public final Lcom/google/android/libraries/inputmethod/metadata/KeyboardViewDefJsonAdapter;
.super Labqz;
.source "PG"


# instance fields
.field private final a:Labqz;

.field private final b:Labqz;

.field private final c:Labqz;

.field private final d:Labqz;

.field private final e:Labqz;

.field private final f:Labqz;

.field private final g:Laaqh;


# direct methods
.method public constructor <init>(Labrt;)V
    .locals 9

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
    const-string v7, "keyMappingDef"

    .line 10
    .line 11
    const-string v8, "motionEventHandlers"

    .line 12
    .line 13
    const-string v0, "id"

    .line 14
    .line 15
    const-string v1, "type"

    .line 16
    .line 17
    const-string v2, "touchable"

    .line 18
    .line 19
    const-string v3, "layoutId"

    .line 20
    .line 21
    const-string v4, "defaultShow"

    .line 22
    .line 23
    const-string v5, "isScalable"

    .line 24
    .line 25
    const-string v6, "direction"

    .line 26
    .line 27
    filled-new-array/range {v0 .. v8}, [Ljava/lang/String;

    .line 28
    .line 29
    .line 30
    move-result-object v0

    .line 31
    invoke-static {v0}, Laaab;->a([Ljava/lang/String;)Laaqh;

    .line 32
    .line 33
    .line 34
    move-result-object v0

    .line 35
    iput-object v0, p0, Lcom/google/android/libraries/inputmethod/metadata/KeyboardViewDefJsonAdapter;->g:Laaqh;

    .line 36
    .line 37
    sget-object v0, Ljava/lang/Integer;->TYPE:Ljava/lang/Class;

    .line 38
    .line 39
    new-instance v1, Lqet;

    .line 40
    .line 41
    const/4 v2, 0x4

    .line 42
    invoke-direct {v1, v2}, Lqet;-><init>(I)V

    .line 43
    .line 44
    .line 45
    invoke-static {v1}, Lzws;->S(Ljava/lang/Object;)Ljava/util/Set;

    .line 46
    .line 47
    .line 48
    move-result-object v1

    .line 49
    const-string v2, "id"

    .line 50
    .line 51
    invoke-virtual {p1, v0, v1, v2}, Labrt;->d(Ljava/lang/reflect/Type;Ljava/util/Set;Ljava/lang/String;)Labqz;

    .line 52
    .line 53
    .line 54
    move-result-object v0

    .line 55
    iput-object v0, p0, Lcom/google/android/libraries/inputmethod/metadata/KeyboardViewDefJsonAdapter;->a:Labqz;

    .line 56
    .line 57
    const-class v0, Lqgi;

    .line 58
    .line 59
    sget-object v1, Lacuq;->a:Lacuq;

    .line 60
    .line 61
    const-string v2, "type"

    .line 62
    .line 63
    invoke-virtual {p1, v0, v1, v2}, Labrt;->d(Ljava/lang/reflect/Type;Ljava/util/Set;Ljava/lang/String;)Labqz;

    .line 64
    .line 65
    .line 66
    move-result-object v0

    .line 67
    iput-object v0, p0, Lcom/google/android/libraries/inputmethod/metadata/KeyboardViewDefJsonAdapter;->b:Labqz;

    .line 68
    .line 69
    const-string v0, "touchable"

    .line 70
    .line 71
    sget-object v2, Ljava/lang/Boolean;->TYPE:Ljava/lang/Class;

    .line 72
    .line 73
    invoke-virtual {p1, v2, v1, v0}, Labrt;->d(Ljava/lang/reflect/Type;Ljava/util/Set;Ljava/lang/String;)Labqz;

    .line 74
    .line 75
    .line 76
    move-result-object v0

    .line 77
    iput-object v0, p0, Lcom/google/android/libraries/inputmethod/metadata/KeyboardViewDefJsonAdapter;->c:Labqz;

    .line 78
    .line 79
    const-string v0, "direction"

    .line 80
    .line 81
    const-class v2, Lqgh;

    .line 82
    .line 83
    invoke-virtual {p1, v2, v1, v0}, Labrt;->d(Ljava/lang/reflect/Type;Ljava/util/Set;Ljava/lang/String;)Labqz;

    .line 84
    .line 85
    .line 86
    move-result-object v0

    .line 87
    iput-object v0, p0, Lcom/google/android/libraries/inputmethod/metadata/KeyboardViewDefJsonAdapter;->d:Labqz;

    .line 88
    .line 89
    const-string v0, "keyMappingDef"

    .line 90
    .line 91
    const-class v2, Lcom/google/android/libraries/inputmethod/metadata/KeyMappingDef;

    .line 92
    .line 93
    invoke-virtual {p1, v2, v1, v0}, Labrt;->d(Ljava/lang/reflect/Type;Ljava/util/Set;Ljava/lang/String;)Labqz;

    .line 94
    .line 95
    .line 96
    move-result-object v0

    .line 97
    iput-object v0, p0, Lcom/google/android/libraries/inputmethod/metadata/KeyboardViewDefJsonAdapter;->e:Labqz;

    .line 98
    .line 99
    const-class v0, Lcom/google/android/libraries/inputmethod/metadata/KeyboardViewDef$MotionEventHandlerInfo;

    .line 100
    .line 101
    invoke-static {v0}, Laajw;->b(Ljava/lang/reflect/Type;)Ljava/lang/reflect/GenericArrayType;

    .line 102
    .line 103
    .line 104
    move-result-object v0

    .line 105
    const-string v2, "motionEventHandlers"

    .line 106
    .line 107
    invoke-virtual {p1, v0, v1, v2}, Labrt;->d(Ljava/lang/reflect/Type;Ljava/util/Set;Ljava/lang/String;)Labqz;

    .line 108
    .line 109
    .line 110
    move-result-object p1

    .line 111
    iput-object p1, p0, Lcom/google/android/libraries/inputmethod/metadata/KeyboardViewDefJsonAdapter;->f:Labqz;

    .line 112
    .line 113
    return-void
.end method


# virtual methods
.method public final bridge synthetic a(Labre;)Ljava/lang/Object;
    .locals 18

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
    move-object v9, v6

    .line 14
    move-object v14, v9

    .line 15
    move-object v15, v14

    .line 16
    move-object/from16 v16, v15

    .line 17
    .line 18
    :goto_0
    invoke-virtual {v1}, Labre;->m()Z

    .line 19
    .line 20
    .line 21
    move-result v7

    .line 22
    const-string v8, "keyMappingDef"

    .line 23
    .line 24
    const-string v10, "isScalable"

    .line 25
    .line 26
    const-string v11, "defaultShow"

    .line 27
    .line 28
    const-string v12, "layoutId"

    .line 29
    .line 30
    const-string v13, "touchable"

    .line 31
    .line 32
    move-object/from16 v17, v2

    .line 33
    .line 34
    const-string v2, "id"

    .line 35
    .line 36
    if-eqz v7, :cond_6

    .line 37
    .line 38
    iget-object v7, v0, Lcom/google/android/libraries/inputmethod/metadata/KeyboardViewDefJsonAdapter;->g:Laaqh;

    .line 39
    .line 40
    invoke-virtual {v1, v7}, Labre;->p(Laaqh;)I

    .line 41
    .line 42
    .line 43
    move-result v7

    .line 44
    packed-switch v7, :pswitch_data_0

    .line 45
    .line 46
    .line 47
    goto/16 :goto_1

    .line 48
    .line 49
    :pswitch_0
    iget-object v2, v0, Lcom/google/android/libraries/inputmethod/metadata/KeyboardViewDefJsonAdapter;->f:Labqz;

    .line 50
    .line 51
    invoke-virtual {v2, v1}, Labqz;->a(Labre;)Ljava/lang/Object;

    .line 52
    .line 53
    .line 54
    move-result-object v2

    .line 55
    check-cast v2, [Lcom/google/android/libraries/inputmethod/metadata/KeyboardViewDef$MotionEventHandlerInfo;

    .line 56
    .line 57
    move-object/from16 v16, v2

    .line 58
    .line 59
    goto/16 :goto_1

    .line 60
    .line 61
    :pswitch_1
    iget-object v2, v0, Lcom/google/android/libraries/inputmethod/metadata/KeyboardViewDefJsonAdapter;->e:Labqz;

    .line 62
    .line 63
    invoke-virtual {v2, v1}, Labqz;->a(Labre;)Ljava/lang/Object;

    .line 64
    .line 65
    .line 66
    move-result-object v2

    .line 67
    check-cast v2, Lcom/google/android/libraries/inputmethod/metadata/KeyMappingDef;

    .line 68
    .line 69
    if-eqz v2, :cond_0

    .line 70
    .line 71
    move-object v15, v2

    .line 72
    goto/16 :goto_1

    .line 73
    .line 74
    :cond_0
    invoke-static {v8, v8, v1}, Labsj;->c(Ljava/lang/String;Ljava/lang/String;Labre;)Labrb;

    .line 75
    .line 76
    .line 77
    move-result-object v0

    .line 78
    throw v0

    .line 79
    :pswitch_2
    iget-object v2, v0, Lcom/google/android/libraries/inputmethod/metadata/KeyboardViewDefJsonAdapter;->d:Labqz;

    .line 80
    .line 81
    invoke-virtual {v2, v1}, Labqz;->a(Labre;)Ljava/lang/Object;

    .line 82
    .line 83
    .line 84
    move-result-object v2

    .line 85
    check-cast v2, Lqgh;

    .line 86
    .line 87
    move-object v14, v2

    .line 88
    goto/16 :goto_1

    .line 89
    .line 90
    :pswitch_3
    iget-object v2, v0, Lcom/google/android/libraries/inputmethod/metadata/KeyboardViewDefJsonAdapter;->c:Labqz;

    .line 91
    .line 92
    invoke-virtual {v2, v1}, Labqz;->a(Labre;)Ljava/lang/Object;

    .line 93
    .line 94
    .line 95
    move-result-object v2

    .line 96
    check-cast v2, Ljava/lang/Boolean;

    .line 97
    .line 98
    if-eqz v2, :cond_1

    .line 99
    .line 100
    move-object v6, v2

    .line 101
    goto :goto_1

    .line 102
    :cond_1
    invoke-static {v10, v10, v1}, Labsj;->c(Ljava/lang/String;Ljava/lang/String;Labre;)Labrb;

    .line 103
    .line 104
    .line 105
    move-result-object v0

    .line 106
    throw v0

    .line 107
    :pswitch_4
    iget-object v2, v0, Lcom/google/android/libraries/inputmethod/metadata/KeyboardViewDefJsonAdapter;->c:Labqz;

    .line 108
    .line 109
    invoke-virtual {v2, v1}, Labqz;->a(Labre;)Ljava/lang/Object;

    .line 110
    .line 111
    .line 112
    move-result-object v2

    .line 113
    check-cast v2, Ljava/lang/Boolean;

    .line 114
    .line 115
    if-eqz v2, :cond_2

    .line 116
    .line 117
    move-object v5, v2

    .line 118
    goto :goto_1

    .line 119
    :cond_2
    invoke-static {v11, v11, v1}, Labsj;->c(Ljava/lang/String;Ljava/lang/String;Labre;)Labrb;

    .line 120
    .line 121
    .line 122
    move-result-object v0

    .line 123
    throw v0

    .line 124
    :pswitch_5
    iget-object v2, v0, Lcom/google/android/libraries/inputmethod/metadata/KeyboardViewDefJsonAdapter;->a:Labqz;

    .line 125
    .line 126
    invoke-virtual {v2, v1}, Labqz;->a(Labre;)Ljava/lang/Object;

    .line 127
    .line 128
    .line 129
    move-result-object v2

    .line 130
    check-cast v2, Ljava/lang/Integer;

    .line 131
    .line 132
    if-eqz v2, :cond_3

    .line 133
    .line 134
    move-object v4, v2

    .line 135
    goto :goto_1

    .line 136
    :cond_3
    invoke-static {v12, v12, v1}, Labsj;->c(Ljava/lang/String;Ljava/lang/String;Labre;)Labrb;

    .line 137
    .line 138
    .line 139
    move-result-object v0

    .line 140
    throw v0

    .line 141
    :pswitch_6
    iget-object v2, v0, Lcom/google/android/libraries/inputmethod/metadata/KeyboardViewDefJsonAdapter;->c:Labqz;

    .line 142
    .line 143
    invoke-virtual {v2, v1}, Labqz;->a(Labre;)Ljava/lang/Object;

    .line 144
    .line 145
    .line 146
    move-result-object v2

    .line 147
    check-cast v2, Ljava/lang/Boolean;

    .line 148
    .line 149
    if-eqz v2, :cond_4

    .line 150
    .line 151
    move-object v3, v2

    .line 152
    goto :goto_1

    .line 153
    :cond_4
    invoke-static {v13, v13, v1}, Labsj;->c(Ljava/lang/String;Ljava/lang/String;Labre;)Labrb;

    .line 154
    .line 155
    .line 156
    move-result-object v0

    .line 157
    throw v0

    .line 158
    :pswitch_7
    iget-object v2, v0, Lcom/google/android/libraries/inputmethod/metadata/KeyboardViewDefJsonAdapter;->b:Labqz;

    .line 159
    .line 160
    invoke-virtual {v2, v1}, Labqz;->a(Labre;)Ljava/lang/Object;

    .line 161
    .line 162
    .line 163
    move-result-object v2

    .line 164
    check-cast v2, Lqgi;

    .line 165
    .line 166
    move-object v9, v2

    .line 167
    goto :goto_1

    .line 168
    :pswitch_8
    iget-object v7, v0, Lcom/google/android/libraries/inputmethod/metadata/KeyboardViewDefJsonAdapter;->a:Labqz;

    .line 169
    .line 170
    invoke-virtual {v7, v1}, Labqz;->a(Labre;)Ljava/lang/Object;

    .line 171
    .line 172
    .line 173
    move-result-object v7

    .line 174
    check-cast v7, Ljava/lang/Integer;

    .line 175
    .line 176
    if-eqz v7, :cond_5

    .line 177
    .line 178
    move-object v2, v7

    .line 179
    goto :goto_2

    .line 180
    :cond_5
    invoke-static {v2, v2, v1}, Labsj;->c(Ljava/lang/String;Ljava/lang/String;Labre;)Labrb;

    .line 181
    .line 182
    .line 183
    move-result-object v0

    .line 184
    throw v0

    .line 185
    :pswitch_9
    invoke-virtual {v1}, Labre;->k()V

    .line 186
    .line 187
    .line 188
    invoke-virtual {v1}, Labre;->l()V

    .line 189
    .line 190
    .line 191
    :goto_1
    move-object/from16 v2, v17

    .line 192
    .line 193
    :goto_2
    goto/16 :goto_0

    .line 194
    .line 195
    :cond_6
    invoke-virtual {v1}, Labre;->i()V

    .line 196
    .line 197
    .line 198
    new-instance v7, Lcom/google/android/libraries/inputmethod/metadata/KeyboardViewDef;

    .line 199
    .line 200
    if-eqz v17, :cond_c

    .line 201
    .line 202
    invoke-virtual/range {v17 .. v17}, Ljava/lang/Integer;->intValue()I

    .line 203
    .line 204
    .line 205
    move-result v0

    .line 206
    if-eqz v3, :cond_b

    .line 207
    .line 208
    invoke-virtual {v3}, Ljava/lang/Boolean;->booleanValue()Z

    .line 209
    .line 210
    .line 211
    move-result v2

    .line 212
    if-eqz v4, :cond_a

    .line 213
    .line 214
    invoke-virtual {v4}, Ljava/lang/Integer;->intValue()I

    .line 215
    .line 216
    .line 217
    move-result v3

    .line 218
    if-eqz v5, :cond_9

    .line 219
    .line 220
    invoke-virtual {v5}, Ljava/lang/Boolean;->booleanValue()Z

    .line 221
    .line 222
    .line 223
    move-result v12

    .line 224
    if-eqz v6, :cond_8

    .line 225
    .line 226
    invoke-virtual {v6}, Ljava/lang/Boolean;->booleanValue()Z

    .line 227
    .line 228
    .line 229
    move-result v13

    .line 230
    if-eqz v15, :cond_7

    .line 231
    .line 232
    move v8, v0

    .line 233
    move v10, v2

    .line 234
    move v11, v3

    .line 235
    invoke-direct/range {v7 .. v16}, Lcom/google/android/libraries/inputmethod/metadata/KeyboardViewDef;-><init>(ILqgi;ZIZZLqgh;Lcom/google/android/libraries/inputmethod/metadata/KeyMappingDef;[Lcom/google/android/libraries/inputmethod/metadata/KeyboardViewDef$MotionEventHandlerInfo;)V

    .line 236
    .line 237
    .line 238
    return-object v7

    .line 239
    :cond_7
    move-object v0, v8

    .line 240
    invoke-static {v0, v0, v1}, Labsj;->b(Ljava/lang/String;Ljava/lang/String;Labre;)Labrb;

    .line 241
    .line 242
    .line 243
    move-result-object v0

    .line 244
    throw v0

    .line 245
    :cond_8
    invoke-static {v10, v10, v1}, Labsj;->b(Ljava/lang/String;Ljava/lang/String;Labre;)Labrb;

    .line 246
    .line 247
    .line 248
    move-result-object v0

    .line 249
    throw v0

    .line 250
    :cond_9
    invoke-static {v11, v11, v1}, Labsj;->b(Ljava/lang/String;Ljava/lang/String;Labre;)Labrb;

    .line 251
    .line 252
    .line 253
    move-result-object v0

    .line 254
    throw v0

    .line 255
    :cond_a
    invoke-static {v12, v12, v1}, Labsj;->b(Ljava/lang/String;Ljava/lang/String;Labre;)Labrb;

    .line 256
    .line 257
    .line 258
    move-result-object v0

    .line 259
    throw v0

    .line 260
    :cond_b
    invoke-static {v13, v13, v1}, Labsj;->b(Ljava/lang/String;Ljava/lang/String;Labre;)Labrb;

    .line 261
    .line 262
    .line 263
    move-result-object v0

    .line 264
    throw v0

    .line 265
    :cond_c
    invoke-static {v2, v2, v1}, Labsj;->b(Ljava/lang/String;Ljava/lang/String;Labre;)Labrb;

    .line 266
    .line 267
    .line 268
    move-result-object v0

    .line 269
    throw v0

    .line 270
    nop

    .line 271
    :pswitch_data_0
    .packed-switch -0x1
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
    check-cast p2, Lcom/google/android/libraries/inputmethod/metadata/KeyboardViewDef;

    .line 2
    .line 3
    if-eqz p2, :cond_0

    .line 4
    .line 5
    invoke-virtual {p1}, Labrh;->d()V

    .line 6
    .line 7
    .line 8
    const-string v0, "id"

    .line 9
    .line 10
    invoke-virtual {p1, v0}, Labrh;->i(Ljava/lang/String;)V

    .line 11
    .line 12
    .line 13
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/metadata/KeyboardViewDefJsonAdapter;->a:Labqz;

    .line 14
    .line 15
    iget v1, p2, Lcom/google/android/libraries/inputmethod/metadata/KeyboardViewDef;->a:I

    .line 16
    .line 17
    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 18
    .line 19
    .line 20
    move-result-object v1

    .line 21
    invoke-virtual {v0, p1, v1}, Labqz;->b(Labrh;Ljava/lang/Object;)V

    .line 22
    .line 23
    .line 24
    const-string v1, "type"

    .line 25
    .line 26
    invoke-virtual {p1, v1}, Labrh;->i(Ljava/lang/String;)V

    .line 27
    .line 28
    .line 29
    iget-object v1, p0, Lcom/google/android/libraries/inputmethod/metadata/KeyboardViewDefJsonAdapter;->b:Labqz;

    .line 30
    .line 31
    iget-object v2, p2, Lcom/google/android/libraries/inputmethod/metadata/KeyboardViewDef;->b:Lqgi;

    .line 32
    .line 33
    invoke-virtual {v1, p1, v2}, Labqz;->b(Labrh;Ljava/lang/Object;)V

    .line 34
    .line 35
    .line 36
    const-string v1, "touchable"

    .line 37
    .line 38
    invoke-virtual {p1, v1}, Labrh;->i(Ljava/lang/String;)V

    .line 39
    .line 40
    .line 41
    iget-object v1, p0, Lcom/google/android/libraries/inputmethod/metadata/KeyboardViewDefJsonAdapter;->c:Labqz;

    .line 42
    .line 43
    iget-boolean v2, p2, Lcom/google/android/libraries/inputmethod/metadata/KeyboardViewDef;->c:Z

    .line 44
    .line 45
    invoke-static {v2}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 46
    .line 47
    .line 48
    move-result-object v2

    .line 49
    invoke-virtual {v1, p1, v2}, Labqz;->b(Labrh;Ljava/lang/Object;)V

    .line 50
    .line 51
    .line 52
    const-string v2, "layoutId"

    .line 53
    .line 54
    invoke-virtual {p1, v2}, Labrh;->i(Ljava/lang/String;)V

    .line 55
    .line 56
    .line 57
    iget v2, p2, Lcom/google/android/libraries/inputmethod/metadata/KeyboardViewDef;->d:I

    .line 58
    .line 59
    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 60
    .line 61
    .line 62
    move-result-object v2

    .line 63
    invoke-virtual {v0, p1, v2}, Labqz;->b(Labrh;Ljava/lang/Object;)V

    .line 64
    .line 65
    .line 66
    const-string v0, "defaultShow"

    .line 67
    .line 68
    invoke-virtual {p1, v0}, Labrh;->i(Ljava/lang/String;)V

    .line 69
    .line 70
    .line 71
    iget-boolean v0, p2, Lcom/google/android/libraries/inputmethod/metadata/KeyboardViewDef;->e:Z

    .line 72
    .line 73
    invoke-static {v0}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 74
    .line 75
    .line 76
    move-result-object v0

    .line 77
    invoke-virtual {v1, p1, v0}, Labqz;->b(Labrh;Ljava/lang/Object;)V

    .line 78
    .line 79
    .line 80
    const-string v0, "isScalable"

    .line 81
    .line 82
    invoke-virtual {p1, v0}, Labrh;->i(Ljava/lang/String;)V

    .line 83
    .line 84
    .line 85
    iget-boolean v0, p2, Lcom/google/android/libraries/inputmethod/metadata/KeyboardViewDef;->f:Z

    .line 86
    .line 87
    invoke-static {v0}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 88
    .line 89
    .line 90
    move-result-object v0

    .line 91
    invoke-virtual {v1, p1, v0}, Labqz;->b(Labrh;Ljava/lang/Object;)V

    .line 92
    .line 93
    .line 94
    const-string v0, "direction"

    .line 95
    .line 96
    invoke-virtual {p1, v0}, Labrh;->i(Ljava/lang/String;)V

    .line 97
    .line 98
    .line 99
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/metadata/KeyboardViewDefJsonAdapter;->d:Labqz;

    .line 100
    .line 101
    iget-object v1, p2, Lcom/google/android/libraries/inputmethod/metadata/KeyboardViewDef;->g:Lqgh;

    .line 102
    .line 103
    invoke-virtual {v0, p1, v1}, Labqz;->b(Labrh;Ljava/lang/Object;)V

    .line 104
    .line 105
    .line 106
    const-string v0, "keyMappingDef"

    .line 107
    .line 108
    invoke-virtual {p1, v0}, Labrh;->i(Ljava/lang/String;)V

    .line 109
    .line 110
    .line 111
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/metadata/KeyboardViewDefJsonAdapter;->e:Labqz;

    .line 112
    .line 113
    iget-object v1, p2, Lcom/google/android/libraries/inputmethod/metadata/KeyboardViewDef;->h:Lcom/google/android/libraries/inputmethod/metadata/KeyMappingDef;

    .line 114
    .line 115
    invoke-virtual {v0, p1, v1}, Labqz;->b(Labrh;Ljava/lang/Object;)V

    .line 116
    .line 117
    .line 118
    const-string v0, "motionEventHandlers"

    .line 119
    .line 120
    invoke-virtual {p1, v0}, Labrh;->i(Ljava/lang/String;)V

    .line 121
    .line 122
    .line 123
    iget-object p0, p0, Lcom/google/android/libraries/inputmethod/metadata/KeyboardViewDefJsonAdapter;->f:Labqz;

    .line 124
    .line 125
    iget-object p2, p2, Lcom/google/android/libraries/inputmethod/metadata/KeyboardViewDef;->i:[Lcom/google/android/libraries/inputmethod/metadata/KeyboardViewDef$MotionEventHandlerInfo;

    .line 126
    .line 127
    invoke-virtual {p0, p1, p2}, Labqz;->b(Labrh;Ljava/lang/Object;)V

    .line 128
    .line 129
    .line 130
    invoke-virtual {p1}, Labrh;->e()V

    .line 131
    .line 132
    .line 133
    return-void

    .line 134
    :cond_0
    new-instance p0, Ljava/lang/NullPointerException;

    .line 135
    .line 136
    const-string p1, "value was null! Wrap in .nullSafe() to write nullable values."

    .line 137
    .line 138
    invoke-direct {p0, p1}, Ljava/lang/NullPointerException;-><init>(Ljava/lang/String;)V

    .line 139
    .line 140
    .line 141
    throw p0
.end method

.method public final toString()Ljava/lang/String;
    .locals 0

    .line 1
    const-string p0, "GeneratedJsonAdapter(KeyboardViewDef)"

    .line 2
    .line 3
    return-object p0
.end method
