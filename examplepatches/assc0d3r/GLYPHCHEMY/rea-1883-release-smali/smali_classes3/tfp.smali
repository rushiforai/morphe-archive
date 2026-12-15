.class public final Ltfp;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final synthetic a:I

.field private static final b:Lxhg;

.field private static final c:Lxaf;


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    const-string v0, "com/google/android/libraries/inputmethod/voice/smartdictation/service/oration/BiasingUtils"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Ltfp;->b:Lxhg;

    .line 8
    .line 9
    new-instance v0, Lxev;

    .line 10
    .line 11
    const-string v1, "ja"

    .line 12
    .line 13
    invoke-direct {v0, v1}, Lxev;-><init>(Ljava/lang/Object;)V

    .line 14
    .line 15
    .line 16
    sput-object v0, Ltfp;->c:Lxaf;

    .line 17
    .line 18
    return-void
.end method

.method public static a(Lkxw;Ljava/util/Locale;Lwze;)Lkxw;
    .locals 16

    .line 1
    invoke-virtual/range {p2 .. p2}, Lwze;->isEmpty()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    move-object/from16 v0, p0

    .line 8
    .line 9
    return-object v0

    .line 10
    :cond_0
    sget-object v0, Lkxw;->a:Lkxw;

    .line 11
    .line 12
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 13
    .line 14
    .line 15
    move-result-object v0

    .line 16
    move-object/from16 v1, p0

    .line 17
    .line 18
    iget-object v1, v1, Lkxw;->c:Laaxu;

    .line 19
    .line 20
    invoke-interface {v1}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 21
    .line 22
    .line 23
    move-result-object v1

    .line 24
    :goto_0
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    .line 25
    .line 26
    .line 27
    move-result v2

    .line 28
    if-eqz v2, :cond_6

    .line 29
    .line 30
    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 31
    .line 32
    .line 33
    move-result-object v2

    .line 34
    check-cast v2, Labib;

    .line 35
    .line 36
    invoke-virtual {v2}, Laaxe;->q()Laawz;

    .line 37
    .line 38
    .line 39
    move-result-object v3

    .line 40
    invoke-virtual/range {p1 .. p1}, Ljava/util/Locale;->toLanguageTag()Ljava/lang/String;

    .line 41
    .line 42
    .line 43
    move-result-object v4

    .line 44
    iget-object v2, v2, Labib;->c:Ljava/lang/String;

    .line 45
    .line 46
    invoke-static/range {p1 .. p1}, Ltfp;->b(Ljava/util/Locale;)Lj$/util/Optional;

    .line 47
    .line 48
    .line 49
    move-result-object v5

    .line 50
    invoke-static {v4, v2, v5}, Lswf;->d(Ljava/lang/String;Ljava/lang/String;Lj$/util/Optional;)Ljava/util/List;

    .line 51
    .line 52
    .line 53
    move-result-object v2

    .line 54
    invoke-virtual/range {p2 .. p2}, Lwze;->js()Lxaf;

    .line 55
    .line 56
    .line 57
    move-result-object v4

    .line 58
    invoke-virtual {v4}, Lxaf;->k()Lxfo;

    .line 59
    .line 60
    .line 61
    move-result-object v4

    .line 62
    :goto_1
    invoke-interface {v4}, Ljava/util/Iterator;->hasNext()Z

    .line 63
    .line 64
    .line 65
    move-result v5

    .line 66
    if-eqz v5, :cond_5

    .line 67
    .line 68
    invoke-interface {v4}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 69
    .line 70
    .line 71
    move-result-object v5

    .line 72
    check-cast v5, Ljava/util/Map$Entry;

    .line 73
    .line 74
    invoke-interface {v5}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 75
    .line 76
    .line 77
    move-result-object v6

    .line 78
    check-cast v6, Labhy;

    .line 79
    .line 80
    invoke-interface {v5}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 81
    .line 82
    .line 83
    move-result-object v5

    .line 84
    check-cast v5, Lwyx;

    .line 85
    .line 86
    invoke-interface {v5}, Ljava/util/List;->size()I

    .line 87
    .line 88
    .line 89
    move-result v7

    .line 90
    const/4 v9, 0x0

    .line 91
    :goto_2
    if-ge v9, v7, :cond_4

    .line 92
    .line 93
    invoke-interface {v5, v9}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 94
    .line 95
    .line 96
    move-result-object v10

    .line 97
    check-cast v10, Ljava/util/List;

    .line 98
    .line 99
    invoke-interface {v10}, Ljava/util/List;->isEmpty()Z

    .line 100
    .line 101
    .line 102
    move-result v11

    .line 103
    if-nez v11, :cond_3

    .line 104
    .line 105
    const/4 v11, 0x0

    .line 106
    :goto_3
    invoke-interface {v2}, Ljava/util/List;->size()I

    .line 107
    .line 108
    .line 109
    move-result v12

    .line 110
    invoke-interface {v10}, Ljava/util/List;->size()I

    .line 111
    .line 112
    .line 113
    move-result v13

    .line 114
    sub-int/2addr v12, v13

    .line 115
    if-gt v11, v12, :cond_3

    .line 116
    .line 117
    :goto_4
    invoke-interface {v2}, Ljava/util/List;->size()I

    .line 118
    .line 119
    .line 120
    move-result v12

    .line 121
    invoke-interface {v10}, Ljava/util/List;->size()I

    .line 122
    .line 123
    .line 124
    move-result v13

    .line 125
    sub-int/2addr v12, v13

    .line 126
    const/4 v13, -0x1

    .line 127
    if-gt v11, v12, :cond_1

    .line 128
    .line 129
    invoke-interface {v10}, Ljava/util/List;->size()I

    .line 130
    .line 131
    .line 132
    move-result v12

    .line 133
    add-int/2addr v12, v11

    .line 134
    invoke-interface {v2, v11, v12}, Ljava/util/List;->subList(II)Ljava/util/List;

    .line 135
    .line 136
    .line 137
    move-result-object v12

    .line 138
    invoke-static {v12, v10}, Lswf;->c(Ljava/util/List;Ljava/util/List;)Z

    .line 139
    .line 140
    .line 141
    move-result v12

    .line 142
    if-nez v12, :cond_2

    .line 143
    .line 144
    add-int/lit8 v11, v11, 0x1

    .line 145
    .line 146
    goto :goto_4

    .line 147
    :cond_1
    move v11, v13

    .line 148
    :cond_2
    if-eq v11, v13, :cond_3

    .line 149
    .line 150
    invoke-interface {v10}, Ljava/util/List;->size()I

    .line 151
    .line 152
    .line 153
    move-result v12

    .line 154
    add-int/2addr v12, v11

    .line 155
    invoke-interface {v2, v11}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 156
    .line 157
    .line 158
    move-result-object v11

    .line 159
    check-cast v11, Ltke;

    .line 160
    .line 161
    iget v11, v11, Ltke;->c:I

    .line 162
    .line 163
    add-int/lit8 v13, v12, -0x1

    .line 164
    .line 165
    invoke-interface {v2, v13}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 166
    .line 167
    .line 168
    move-result-object v14

    .line 169
    check-cast v14, Ltke;

    .line 170
    .line 171
    iget v14, v14, Ltke;->c:I

    .line 172
    .line 173
    invoke-interface {v2, v13}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 174
    .line 175
    .line 176
    move-result-object v13

    .line 177
    check-cast v13, Ltke;

    .line 178
    .line 179
    iget-object v13, v13, Ltke;->b:Ljava/lang/String;

    .line 180
    .line 181
    invoke-virtual {v13}, Ljava/lang/String;->length()I

    .line 182
    .line 183
    .line 184
    move-result v13

    .line 185
    add-int/2addr v14, v13

    .line 186
    sget-object v13, Labhz;->a:Labhz;

    .line 187
    .line 188
    invoke-virtual {v13}, Laaxe;->n()Laawz;

    .line 189
    .line 190
    .line 191
    move-result-object v13

    .line 192
    invoke-virtual {v13}, Laawz;->O()V

    .line 193
    .line 194
    .line 195
    iget-object v15, v13, Laawz;->b:Laaxe;

    .line 196
    .line 197
    check-cast v15, Labhz;

    .line 198
    .line 199
    iget v8, v6, Labhy;->p:I

    .line 200
    .line 201
    iput v8, v15, Labhz;->e:I

    .line 202
    .line 203
    iget v8, v15, Labhz;->b:I

    .line 204
    .line 205
    or-int/lit8 v8, v8, 0x4

    .line 206
    .line 207
    iput v8, v15, Labhz;->b:I

    .line 208
    .line 209
    invoke-virtual {v13}, Laawz;->O()V

    .line 210
    .line 211
    .line 212
    iget-object v8, v13, Laawz;->b:Laaxe;

    .line 213
    .line 214
    check-cast v8, Labhz;

    .line 215
    .line 216
    iget v15, v8, Labhz;->b:I

    .line 217
    .line 218
    or-int/lit8 v15, v15, 0x1

    .line 219
    .line 220
    iput v15, v8, Labhz;->b:I

    .line 221
    .line 222
    iput v11, v8, Labhz;->c:I

    .line 223
    .line 224
    invoke-virtual {v13}, Laawz;->O()V

    .line 225
    .line 226
    .line 227
    iget-object v8, v13, Laawz;->b:Laaxe;

    .line 228
    .line 229
    check-cast v8, Labhz;

    .line 230
    .line 231
    iget v11, v8, Labhz;->b:I

    .line 232
    .line 233
    or-int/lit8 v11, v11, 0x2

    .line 234
    .line 235
    iput v11, v8, Labhz;->b:I

    .line 236
    .line 237
    iput v14, v8, Labhz;->d:I

    .line 238
    .line 239
    invoke-virtual {v13}, Laawz;->J()Laaxe;

    .line 240
    .line 241
    .line 242
    move-result-object v8

    .line 243
    check-cast v8, Labhz;

    .line 244
    .line 245
    invoke-virtual {v3, v8}, Laawz;->cN(Labhz;)V

    .line 246
    .line 247
    .line 248
    move v11, v12

    .line 249
    goto/16 :goto_3

    .line 250
    .line 251
    :cond_3
    add-int/lit8 v9, v9, 0x1

    .line 252
    .line 253
    goto/16 :goto_2

    .line 254
    .line 255
    :cond_4
    goto/16 :goto_1

    .line 256
    .line 257
    :cond_5
    invoke-virtual {v3}, Laawz;->J()Laaxe;

    .line 258
    .line 259
    .line 260
    move-result-object v2

    .line 261
    check-cast v2, Labib;

    .line 262
    .line 263
    invoke-virtual {v0, v2}, Laawz;->aj(Labib;)V

    .line 264
    .line 265
    .line 266
    goto/16 :goto_0

    .line 267
    .line 268
    :cond_6
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 269
    .line 270
    .line 271
    move-result-object v0

    .line 272
    check-cast v0, Lkxw;

    .line 273
    .line 274
    return-object v0
.end method

.method public static b(Ljava/util/Locale;)Lj$/util/Optional;
    .locals 8

    .line 1
    sget-object v0, Ltfp;->c:Lxaf;

    .line 2
    .line 3
    invoke-virtual {p0}, Ljava/util/Locale;->getLanguage()Ljava/lang/String;

    .line 4
    .line 5
    .line 6
    move-result-object v1

    .line 7
    invoke-virtual {v0, v1}, Lxaf;->contains(Ljava/lang/Object;)Z

    .line 8
    .line 9
    .line 10
    move-result v0

    .line 11
    if-eqz v0, :cond_0

    .line 12
    .line 13
    :try_start_0
    invoke-static {p0}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/util/Locale;)Landroid/icu/text/BreakIterator;

    .line 14
    .line 15
    .line 16
    move-result-object v0

    .line 17
    invoke-static {v0}, Lj$/util/Optional;->of(Ljava/lang/Object;)Lj$/util/Optional;

    .line 18
    .line 19
    .line 20
    move-result-object p0
    :try_end_0
    .catch Ljava/lang/RuntimeException; {:try_start_0 .. :try_end_0} :catch_0

    .line 21
    goto :goto_0

    .line 22
    :catch_0
    move-exception v0

    .line 23
    move-object v7, v0

    .line 24
    sget-object v0, Ltfp;->b:Lxhg;

    .line 25
    .line 26
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 27
    .line 28
    .line 29
    move-result-object v0

    .line 30
    const/16 v5, 0x9f

    .line 31
    .line 32
    const-string v6, "BiasingUtils.java"

    .line 33
    .line 34
    const-string v1, "Error getting BreakIterator for locale: %s. Returning Optional.empty(). [SD]"

    .line 35
    .line 36
    const-string v3, "com/google/android/libraries/inputmethod/voice/smartdictation/service/oration/BiasingUtils"

    .line 37
    .line 38
    const-string v4, "getBreakIterator"

    .line 39
    .line 40
    move-object v2, p0

    .line 41
    invoke-static/range {v0 .. v7}, La;->cl(Lxhu;Ljava/lang/String;Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 42
    .line 43
    .line 44
    invoke-static {}, Lj$/util/Optional;->empty()Lj$/util/Optional;

    .line 45
    .line 46
    .line 47
    move-result-object p0

    .line 48
    goto :goto_0

    .line 49
    :cond_0
    invoke-static {}, Lj$/util/Optional;->empty()Lj$/util/Optional;

    .line 50
    .line 51
    .line 52
    move-result-object p0

    .line 53
    :goto_0
    return-object p0
.end method
