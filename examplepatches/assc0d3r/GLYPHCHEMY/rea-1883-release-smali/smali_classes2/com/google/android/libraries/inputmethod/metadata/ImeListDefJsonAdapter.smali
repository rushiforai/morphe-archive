.class public final Lcom/google/android/libraries/inputmethod/metadata/ImeListDefJsonAdapter;
.super Labqz;
.source "PG"


# instance fields
.field private final a:Labqz;

.field private final b:Labqz;

.field private final c:Labqz;

.field private final d:Labqz;

.field private final e:Laaqh;


# direct methods
.method public constructor <init>(Labrt;)V
    .locals 8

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
    const-string v6, "globalBoolSystemPropertyConditionIds"

    .line 10
    .line 11
    const-string v7, "globalSpecialConditionIds"

    .line 12
    .line 13
    const-string v0, "imeItems"

    .line 14
    .line 15
    const-string v1, "languageAliases"

    .line 16
    .line 17
    const-string v2, "defaultLanguage"

    .line 18
    .line 19
    const-string v3, "globalBoolPreferenceConditionIds"

    .line 20
    .line 21
    const-string v4, "globalStringPreferenceConditionIds"

    .line 22
    .line 23
    const-string v5, "globalBoolPhenotypeConditionIds"

    .line 24
    .line 25
    filled-new-array/range {v0 .. v7}, [Ljava/lang/String;

    .line 26
    .line 27
    .line 28
    move-result-object v0

    .line 29
    invoke-static {v0}, Laaab;->a([Ljava/lang/String;)Laaqh;

    .line 30
    .line 31
    .line 32
    move-result-object v0

    .line 33
    iput-object v0, p0, Lcom/google/android/libraries/inputmethod/metadata/ImeListDefJsonAdapter;->e:Laaqh;

    .line 34
    .line 35
    const/4 v0, 0x2

    .line 36
    new-array v1, v0, [Ljava/lang/reflect/Type;

    .line 37
    .line 38
    const/4 v2, 0x0

    .line 39
    const-class v3, Ljava/lang/String;

    .line 40
    .line 41
    aput-object v3, v1, v2

    .line 42
    .line 43
    const-class v4, Lcom/google/android/libraries/inputmethod/metadata/ImeListItem;

    .line 44
    .line 45
    const/4 v5, 0x1

    .line 46
    aput-object v4, v1, v5

    .line 47
    .line 48
    const-class v4, Ljava/util/Map;

    .line 49
    .line 50
    invoke-static {v4, v1}, Laajw;->c(Ljava/lang/reflect/Type;[Ljava/lang/reflect/Type;)Ljava/lang/reflect/ParameterizedType;

    .line 51
    .line 52
    .line 53
    move-result-object v1

    .line 54
    sget-object v6, Lacuq;->a:Lacuq;

    .line 55
    .line 56
    const-string v7, "imeItems"

    .line 57
    .line 58
    invoke-virtual {p1, v1, v6, v7}, Labrt;->d(Ljava/lang/reflect/Type;Ljava/util/Set;Ljava/lang/String;)Labqz;

    .line 59
    .line 60
    .line 61
    move-result-object v1

    .line 62
    iput-object v1, p0, Lcom/google/android/libraries/inputmethod/metadata/ImeListDefJsonAdapter;->a:Labqz;

    .line 63
    .line 64
    new-array v0, v0, [Ljava/lang/reflect/Type;

    .line 65
    .line 66
    aput-object v3, v0, v2

    .line 67
    .line 68
    aput-object v3, v0, v5

    .line 69
    .line 70
    invoke-static {v4, v0}, Laajw;->c(Ljava/lang/reflect/Type;[Ljava/lang/reflect/Type;)Ljava/lang/reflect/ParameterizedType;

    .line 71
    .line 72
    .line 73
    move-result-object v0

    .line 74
    const-string v1, "languageAliases"

    .line 75
    .line 76
    invoke-virtual {p1, v0, v6, v1}, Labrt;->d(Ljava/lang/reflect/Type;Ljava/util/Set;Ljava/lang/String;)Labqz;

    .line 77
    .line 78
    .line 79
    move-result-object v0

    .line 80
    iput-object v0, p0, Lcom/google/android/libraries/inputmethod/metadata/ImeListDefJsonAdapter;->b:Labqz;

    .line 81
    .line 82
    const-string v0, "defaultLanguage"

    .line 83
    .line 84
    invoke-virtual {p1, v3, v6, v0}, Labrt;->d(Ljava/lang/reflect/Type;Ljava/util/Set;Ljava/lang/String;)Labqz;

    .line 85
    .line 86
    .line 87
    move-result-object v0

    .line 88
    iput-object v0, p0, Lcom/google/android/libraries/inputmethod/metadata/ImeListDefJsonAdapter;->c:Labqz;

    .line 89
    .line 90
    const-string v0, "globalBoolPreferenceConditionIds"

    .line 91
    .line 92
    const-class v1, [I

    .line 93
    .line 94
    invoke-virtual {p1, v1, v6, v0}, Labrt;->d(Ljava/lang/reflect/Type;Ljava/util/Set;Ljava/lang/String;)Labqz;

    .line 95
    .line 96
    .line 97
    move-result-object p1

    .line 98
    iput-object p1, p0, Lcom/google/android/libraries/inputmethod/metadata/ImeListDefJsonAdapter;->d:Labqz;

    .line 99
    .line 100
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
    move-object v7, v6

    .line 14
    move-object v8, v7

    .line 15
    move-object v9, v8

    .line 16
    move-object v10, v9

    .line 17
    :goto_0
    invoke-virtual {v1}, Labre;->m()Z

    .line 18
    .line 19
    .line 20
    move-result v2

    .line 21
    const-string v11, "globalSpecialConditionIds"

    .line 22
    .line 23
    const-string v12, "globalBoolSystemPropertyConditionIds"

    .line 24
    .line 25
    const-string v13, "globalBoolPhenotypeConditionIds"

    .line 26
    .line 27
    const-string v14, "globalStringPreferenceConditionIds"

    .line 28
    .line 29
    const-string v15, "globalBoolPreferenceConditionIds"

    .line 30
    .line 31
    move/from16 v16, v2

    .line 32
    .line 33
    const-string v2, "languageAliases"

    .line 34
    .line 35
    move-object/from16 v17, v3

    .line 36
    .line 37
    const-string v3, "imeItems"

    .line 38
    .line 39
    if-eqz v16, :cond_7

    .line 40
    .line 41
    move-object/from16 v16, v4

    .line 42
    .line 43
    iget-object v4, v0, Lcom/google/android/libraries/inputmethod/metadata/ImeListDefJsonAdapter;->e:Laaqh;

    .line 44
    .line 45
    invoke-virtual {v1, v4}, Labre;->p(Laaqh;)I

    .line 46
    .line 47
    .line 48
    move-result v4

    .line 49
    packed-switch v4, :pswitch_data_0

    .line 50
    .line 51
    .line 52
    goto/16 :goto_1

    .line 53
    .line 54
    :pswitch_0
    iget-object v2, v0, Lcom/google/android/libraries/inputmethod/metadata/ImeListDefJsonAdapter;->d:Labqz;

    .line 55
    .line 56
    invoke-virtual {v2, v1}, Labqz;->a(Labre;)Ljava/lang/Object;

    .line 57
    .line 58
    .line 59
    move-result-object v2

    .line 60
    check-cast v2, [I

    .line 61
    .line 62
    if-eqz v2, :cond_0

    .line 63
    .line 64
    move-object v10, v2

    .line 65
    goto/16 :goto_1

    .line 66
    .line 67
    :cond_0
    invoke-static {v11, v11, v1}, Labsj;->c(Ljava/lang/String;Ljava/lang/String;Labre;)Labrb;

    .line 68
    .line 69
    .line 70
    move-result-object v0

    .line 71
    throw v0

    .line 72
    :pswitch_1
    iget-object v2, v0, Lcom/google/android/libraries/inputmethod/metadata/ImeListDefJsonAdapter;->d:Labqz;

    .line 73
    .line 74
    invoke-virtual {v2, v1}, Labqz;->a(Labre;)Ljava/lang/Object;

    .line 75
    .line 76
    .line 77
    move-result-object v2

    .line 78
    check-cast v2, [I

    .line 79
    .line 80
    if-eqz v2, :cond_1

    .line 81
    .line 82
    move-object v9, v2

    .line 83
    goto/16 :goto_1

    .line 84
    .line 85
    :cond_1
    invoke-static {v12, v12, v1}, Labsj;->c(Ljava/lang/String;Ljava/lang/String;Labre;)Labrb;

    .line 86
    .line 87
    .line 88
    move-result-object v0

    .line 89
    throw v0

    .line 90
    :pswitch_2
    iget-object v2, v0, Lcom/google/android/libraries/inputmethod/metadata/ImeListDefJsonAdapter;->d:Labqz;

    .line 91
    .line 92
    invoke-virtual {v2, v1}, Labqz;->a(Labre;)Ljava/lang/Object;

    .line 93
    .line 94
    .line 95
    move-result-object v2

    .line 96
    check-cast v2, [I

    .line 97
    .line 98
    if-eqz v2, :cond_2

    .line 99
    .line 100
    move-object v8, v2

    .line 101
    goto :goto_1

    .line 102
    :cond_2
    invoke-static {v13, v13, v1}, Labsj;->c(Ljava/lang/String;Ljava/lang/String;Labre;)Labrb;

    .line 103
    .line 104
    .line 105
    move-result-object v0

    .line 106
    throw v0

    .line 107
    :pswitch_3
    iget-object v2, v0, Lcom/google/android/libraries/inputmethod/metadata/ImeListDefJsonAdapter;->d:Labqz;

    .line 108
    .line 109
    invoke-virtual {v2, v1}, Labqz;->a(Labre;)Ljava/lang/Object;

    .line 110
    .line 111
    .line 112
    move-result-object v2

    .line 113
    check-cast v2, [I

    .line 114
    .line 115
    if-eqz v2, :cond_3

    .line 116
    .line 117
    move-object v7, v2

    .line 118
    goto :goto_1

    .line 119
    :cond_3
    invoke-static {v14, v14, v1}, Labsj;->c(Ljava/lang/String;Ljava/lang/String;Labre;)Labrb;

    .line 120
    .line 121
    .line 122
    move-result-object v0

    .line 123
    throw v0

    .line 124
    :pswitch_4
    iget-object v2, v0, Lcom/google/android/libraries/inputmethod/metadata/ImeListDefJsonAdapter;->d:Labqz;

    .line 125
    .line 126
    invoke-virtual {v2, v1}, Labqz;->a(Labre;)Ljava/lang/Object;

    .line 127
    .line 128
    .line 129
    move-result-object v2

    .line 130
    check-cast v2, [I

    .line 131
    .line 132
    if-eqz v2, :cond_4

    .line 133
    .line 134
    move-object v6, v2

    .line 135
    goto :goto_1

    .line 136
    :cond_4
    invoke-static {v15, v15, v1}, Labsj;->c(Ljava/lang/String;Ljava/lang/String;Labre;)Labrb;

    .line 137
    .line 138
    .line 139
    move-result-object v0

    .line 140
    throw v0

    .line 141
    :pswitch_5
    iget-object v2, v0, Lcom/google/android/libraries/inputmethod/metadata/ImeListDefJsonAdapter;->c:Labqz;

    .line 142
    .line 143
    invoke-virtual {v2, v1}, Labqz;->a(Labre;)Ljava/lang/Object;

    .line 144
    .line 145
    .line 146
    move-result-object v2

    .line 147
    check-cast v2, Ljava/lang/String;

    .line 148
    .line 149
    move-object v5, v2

    .line 150
    goto :goto_1

    .line 151
    :pswitch_6
    iget-object v3, v0, Lcom/google/android/libraries/inputmethod/metadata/ImeListDefJsonAdapter;->b:Labqz;

    .line 152
    .line 153
    invoke-virtual {v3, v1}, Labqz;->a(Labre;)Ljava/lang/Object;

    .line 154
    .line 155
    .line 156
    move-result-object v3

    .line 157
    check-cast v3, Ljava/util/Map;

    .line 158
    .line 159
    if-eqz v3, :cond_5

    .line 160
    .line 161
    move-object v4, v3

    .line 162
    goto :goto_2

    .line 163
    :cond_5
    invoke-static {v2, v2, v1}, Labsj;->c(Ljava/lang/String;Ljava/lang/String;Labre;)Labrb;

    .line 164
    .line 165
    .line 166
    move-result-object v0

    .line 167
    throw v0

    .line 168
    :pswitch_7
    iget-object v2, v0, Lcom/google/android/libraries/inputmethod/metadata/ImeListDefJsonAdapter;->a:Labqz;

    .line 169
    .line 170
    invoke-virtual {v2, v1}, Labqz;->a(Labre;)Ljava/lang/Object;

    .line 171
    .line 172
    .line 173
    move-result-object v2

    .line 174
    check-cast v2, Ljava/util/Map;

    .line 175
    .line 176
    if-eqz v2, :cond_6

    .line 177
    .line 178
    move-object v3, v2

    .line 179
    move-object/from16 v4, v16

    .line 180
    .line 181
    goto :goto_3

    .line 182
    :cond_6
    invoke-static {v3, v3, v1}, Labsj;->c(Ljava/lang/String;Ljava/lang/String;Labre;)Labrb;

    .line 183
    .line 184
    .line 185
    move-result-object v0

    .line 186
    throw v0

    .line 187
    :pswitch_8
    invoke-virtual {v1}, Labre;->k()V

    .line 188
    .line 189
    .line 190
    invoke-virtual {v1}, Labre;->l()V

    .line 191
    .line 192
    .line 193
    :goto_1
    move-object/from16 v4, v16

    .line 194
    .line 195
    :goto_2
    move-object/from16 v3, v17

    .line 196
    .line 197
    :goto_3
    goto/16 :goto_0

    .line 198
    .line 199
    :cond_7
    move-object/from16 v16, v4

    .line 200
    .line 201
    invoke-virtual {v1}, Labre;->i()V

    .line 202
    .line 203
    .line 204
    move-object v0, v2

    .line 205
    new-instance v2, Lcom/google/android/libraries/inputmethod/metadata/ImeListDef;

    .line 206
    .line 207
    if-eqz v17, :cond_e

    .line 208
    .line 209
    if-eqz v16, :cond_d

    .line 210
    .line 211
    if-eqz v6, :cond_c

    .line 212
    .line 213
    if-eqz v7, :cond_b

    .line 214
    .line 215
    if-eqz v8, :cond_a

    .line 216
    .line 217
    if-eqz v9, :cond_9

    .line 218
    .line 219
    if-eqz v10, :cond_8

    .line 220
    .line 221
    move-object/from16 v4, v16

    .line 222
    .line 223
    move-object/from16 v3, v17

    .line 224
    .line 225
    invoke-direct/range {v2 .. v10}, Lcom/google/android/libraries/inputmethod/metadata/ImeListDef;-><init>(Ljava/util/Map;Ljava/util/Map;Ljava/lang/String;[I[I[I[I[I)V

    .line 226
    .line 227
    .line 228
    return-object v2

    .line 229
    :cond_8
    invoke-static {v11, v11, v1}, Labsj;->b(Ljava/lang/String;Ljava/lang/String;Labre;)Labrb;

    .line 230
    .line 231
    .line 232
    move-result-object v0

    .line 233
    throw v0

    .line 234
    :cond_9
    invoke-static {v12, v12, v1}, Labsj;->b(Ljava/lang/String;Ljava/lang/String;Labre;)Labrb;

    .line 235
    .line 236
    .line 237
    move-result-object v0

    .line 238
    throw v0

    .line 239
    :cond_a
    invoke-static {v13, v13, v1}, Labsj;->b(Ljava/lang/String;Ljava/lang/String;Labre;)Labrb;

    .line 240
    .line 241
    .line 242
    move-result-object v0

    .line 243
    throw v0

    .line 244
    :cond_b
    invoke-static {v14, v14, v1}, Labsj;->b(Ljava/lang/String;Ljava/lang/String;Labre;)Labrb;

    .line 245
    .line 246
    .line 247
    move-result-object v0

    .line 248
    throw v0

    .line 249
    :cond_c
    invoke-static {v15, v15, v1}, Labsj;->b(Ljava/lang/String;Ljava/lang/String;Labre;)Labrb;

    .line 250
    .line 251
    .line 252
    move-result-object v0

    .line 253
    throw v0

    .line 254
    :cond_d
    invoke-static {v0, v0, v1}, Labsj;->b(Ljava/lang/String;Ljava/lang/String;Labre;)Labrb;

    .line 255
    .line 256
    .line 257
    move-result-object v0

    .line 258
    throw v0

    .line 259
    :cond_e
    invoke-static {v3, v3, v1}, Labsj;->b(Ljava/lang/String;Ljava/lang/String;Labre;)Labrb;

    .line 260
    .line 261
    .line 262
    move-result-object v0

    .line 263
    throw v0

    .line 264
    nop

    .line 265
    :pswitch_data_0
    .packed-switch -0x1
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
    .locals 2

    .line 1
    check-cast p2, Lcom/google/android/libraries/inputmethod/metadata/ImeListDef;

    .line 2
    .line 3
    if-eqz p2, :cond_0

    .line 4
    .line 5
    invoke-virtual {p1}, Labrh;->d()V

    .line 6
    .line 7
    .line 8
    const-string v0, "imeItems"

    .line 9
    .line 10
    invoke-virtual {p1, v0}, Labrh;->i(Ljava/lang/String;)V

    .line 11
    .line 12
    .line 13
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/metadata/ImeListDefJsonAdapter;->a:Labqz;

    .line 14
    .line 15
    iget-object v1, p2, Lcom/google/android/libraries/inputmethod/metadata/ImeListDef;->a:Ljava/util/Map;

    .line 16
    .line 17
    invoke-virtual {v0, p1, v1}, Labqz;->b(Labrh;Ljava/lang/Object;)V

    .line 18
    .line 19
    .line 20
    const-string v0, "languageAliases"

    .line 21
    .line 22
    invoke-virtual {p1, v0}, Labrh;->i(Ljava/lang/String;)V

    .line 23
    .line 24
    .line 25
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/metadata/ImeListDefJsonAdapter;->b:Labqz;

    .line 26
    .line 27
    iget-object v1, p2, Lcom/google/android/libraries/inputmethod/metadata/ImeListDef;->b:Ljava/util/Map;

    .line 28
    .line 29
    invoke-virtual {v0, p1, v1}, Labqz;->b(Labrh;Ljava/lang/Object;)V

    .line 30
    .line 31
    .line 32
    const-string v0, "defaultLanguage"

    .line 33
    .line 34
    invoke-virtual {p1, v0}, Labrh;->i(Ljava/lang/String;)V

    .line 35
    .line 36
    .line 37
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/metadata/ImeListDefJsonAdapter;->c:Labqz;

    .line 38
    .line 39
    iget-object v1, p2, Lcom/google/android/libraries/inputmethod/metadata/ImeListDef;->c:Ljava/lang/String;

    .line 40
    .line 41
    invoke-virtual {v0, p1, v1}, Labqz;->b(Labrh;Ljava/lang/Object;)V

    .line 42
    .line 43
    .line 44
    const-string v0, "globalBoolPreferenceConditionIds"

    .line 45
    .line 46
    invoke-virtual {p1, v0}, Labrh;->i(Ljava/lang/String;)V

    .line 47
    .line 48
    .line 49
    iget-object p0, p0, Lcom/google/android/libraries/inputmethod/metadata/ImeListDefJsonAdapter;->d:Labqz;

    .line 50
    .line 51
    iget-object v0, p2, Lcom/google/android/libraries/inputmethod/metadata/ImeListDef;->d:[I

    .line 52
    .line 53
    invoke-virtual {p0, p1, v0}, Labqz;->b(Labrh;Ljava/lang/Object;)V

    .line 54
    .line 55
    .line 56
    const-string v0, "globalStringPreferenceConditionIds"

    .line 57
    .line 58
    invoke-virtual {p1, v0}, Labrh;->i(Ljava/lang/String;)V

    .line 59
    .line 60
    .line 61
    iget-object v0, p2, Lcom/google/android/libraries/inputmethod/metadata/ImeListDef;->e:[I

    .line 62
    .line 63
    invoke-virtual {p0, p1, v0}, Labqz;->b(Labrh;Ljava/lang/Object;)V

    .line 64
    .line 65
    .line 66
    const-string v0, "globalBoolPhenotypeConditionIds"

    .line 67
    .line 68
    invoke-virtual {p1, v0}, Labrh;->i(Ljava/lang/String;)V

    .line 69
    .line 70
    .line 71
    iget-object v0, p2, Lcom/google/android/libraries/inputmethod/metadata/ImeListDef;->f:[I

    .line 72
    .line 73
    invoke-virtual {p0, p1, v0}, Labqz;->b(Labrh;Ljava/lang/Object;)V

    .line 74
    .line 75
    .line 76
    const-string v0, "globalBoolSystemPropertyConditionIds"

    .line 77
    .line 78
    invoke-virtual {p1, v0}, Labrh;->i(Ljava/lang/String;)V

    .line 79
    .line 80
    .line 81
    iget-object v0, p2, Lcom/google/android/libraries/inputmethod/metadata/ImeListDef;->g:[I

    .line 82
    .line 83
    invoke-virtual {p0, p1, v0}, Labqz;->b(Labrh;Ljava/lang/Object;)V

    .line 84
    .line 85
    .line 86
    const-string v0, "globalSpecialConditionIds"

    .line 87
    .line 88
    invoke-virtual {p1, v0}, Labrh;->i(Ljava/lang/String;)V

    .line 89
    .line 90
    .line 91
    iget-object p2, p2, Lcom/google/android/libraries/inputmethod/metadata/ImeListDef;->h:[I

    .line 92
    .line 93
    invoke-virtual {p0, p1, p2}, Labqz;->b(Labrh;Ljava/lang/Object;)V

    .line 94
    .line 95
    .line 96
    invoke-virtual {p1}, Labrh;->e()V

    .line 97
    .line 98
    .line 99
    return-void

    .line 100
    :cond_0
    new-instance p0, Ljava/lang/NullPointerException;

    .line 101
    .line 102
    const-string p1, "value was null! Wrap in .nullSafe() to write nullable values."

    .line 103
    .line 104
    invoke-direct {p0, p1}, Ljava/lang/NullPointerException;-><init>(Ljava/lang/String;)V

    .line 105
    .line 106
    .line 107
    throw p0
.end method

.method public final toString()Ljava/lang/String;
    .locals 0

    .line 1
    const-string p0, "GeneratedJsonAdapter(ImeListDef)"

    .line 2
    .line 3
    return-object p0
.end method
