.class final Lipg;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lipc;


# static fields
.field private static final a:Lxhg;

.field private static final b:Lxaf;

.field private static final c:Lxaf;

.field private static final d:Lxaf;

.field private static final e:Lxaf;

.field private static final f:Lxaf;


# instance fields
.field private final g:Landroid/content/Context;


# direct methods
.method static constructor <clinit>()V
    .locals 36

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/news3/recognition/p13n/PunctuationCaseP13nSkill"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lipg;->a:Lxhg;

    .line 8
    .line 9
    const/16 v0, 0x2e

    .line 10
    .line 11
    invoke-static {v0}, Ljava/lang/Character;->valueOf(C)Ljava/lang/Character;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    const/16 v1, 0x21

    .line 16
    .line 17
    invoke-static {v1}, Ljava/lang/Character;->valueOf(C)Ljava/lang/Character;

    .line 18
    .line 19
    .line 20
    move-result-object v1

    .line 21
    const/16 v2, 0x3f

    .line 22
    .line 23
    invoke-static {v2}, Ljava/lang/Character;->valueOf(C)Ljava/lang/Character;

    .line 24
    .line 25
    .line 26
    move-result-object v2

    .line 27
    const/16 v3, 0x3002

    .line 28
    .line 29
    invoke-static {v3}, Ljava/lang/Character;->valueOf(C)Ljava/lang/Character;

    .line 30
    .line 31
    .line 32
    move-result-object v3

    .line 33
    const v4, 0xff01

    .line 34
    .line 35
    .line 36
    invoke-static {v4}, Ljava/lang/Character;->valueOf(C)Ljava/lang/Character;

    .line 37
    .line 38
    .line 39
    move-result-object v4

    .line 40
    const v5, 0xff1f

    .line 41
    .line 42
    .line 43
    invoke-static {v5}, Ljava/lang/Character;->valueOf(C)Ljava/lang/Character;

    .line 44
    .line 45
    .line 46
    move-result-object v5

    .line 47
    const/4 v7, 0x0

    .line 48
    new-array v6, v7, [Ljava/lang/Character;

    .line 49
    .line 50
    invoke-static/range {v0 .. v6}, Lxaf;->u(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;[Ljava/lang/Object;)Lxaf;

    .line 51
    .line 52
    .line 53
    move-result-object v0

    .line 54
    sput-object v0, Lipg;->b:Lxaf;

    .line 55
    .line 56
    const-string v0, "CONTACT"

    .line 57
    .line 58
    const-string v1, "USER_ADDED"

    .line 59
    .line 60
    const-string v2, "PROPER_NOUN"

    .line 61
    .line 62
    invoke-static {v2, v0, v1}, Lxaf;->r(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Lxaf;

    .line 63
    .line 64
    .line 65
    move-result-object v0

    .line 66
    sput-object v0, Lipg;->c:Lxaf;

    .line 67
    .line 68
    const-string v34, "blvd"

    .line 69
    .line 70
    const-string v35, "rd"

    .line 71
    .line 72
    const-string v8, "sr"

    .line 73
    .line 74
    const-string v9, "jr"

    .line 75
    .line 76
    const-string v10, "st"

    .line 77
    .line 78
    const-string v11, "rev"

    .line 79
    .line 80
    const-string v12, "gen"

    .line 81
    .line 82
    const-string v13, "col"

    .line 83
    .line 84
    const-string v14, "sgt"

    .line 85
    .line 86
    const-string v15, "lt"

    .line 87
    .line 88
    const-string v16, "capt"

    .line 89
    .line 90
    const-string v17, "gov"

    .line 91
    .line 92
    const-string v18, "pres"

    .line 93
    .line 94
    const-string v19, "sen"

    .line 95
    .line 96
    const-string v20, "rep"

    .line 97
    .line 98
    const-string v21, "vs"

    .line 99
    .line 100
    const-string v22, "etc"

    .line 101
    .line 102
    const-string v23, "mt"

    .line 103
    .line 104
    const-string v24, "ft"

    .line 105
    .line 106
    const-string v25, "approx"

    .line 107
    .line 108
    const-string v26, "est"

    .line 109
    .line 110
    const-string v27, "fig"

    .line 111
    .line 112
    const-string v28, "vol"

    .line 113
    .line 114
    const-string v29, "dept"

    .line 115
    .line 116
    const-string v30, "inc"

    .line 117
    .line 118
    const-string v31, "corp"

    .line 119
    .line 120
    const-string v32, "ltd"

    .line 121
    .line 122
    const-string v33, "ave"

    .line 123
    .line 124
    filled-new-array/range {v8 .. v35}, [Ljava/lang/String;

    .line 125
    .line 126
    .line 127
    move-result-object v6

    .line 128
    const-string v4, "dr"

    .line 129
    .line 130
    const-string v5, "prof"

    .line 131
    .line 132
    const-string v0, "mr"

    .line 133
    .line 134
    const-string v1, "mrs"

    .line 135
    .line 136
    const-string v2, "ms"

    .line 137
    .line 138
    const-string v3, "mx"

    .line 139
    .line 140
    invoke-static/range {v0 .. v6}, Lxaf;->u(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;[Ljava/lang/Object;)Lxaf;

    .line 141
    .line 142
    .line 143
    move-result-object v0

    .line 144
    sput-object v0, Lipg;->d:Lxaf;

    .line 145
    .line 146
    const/16 v0, 0xbf

    .line 147
    .line 148
    invoke-static {v0}, Ljava/lang/Character;->valueOf(C)Ljava/lang/Character;

    .line 149
    .line 150
    .line 151
    move-result-object v0

    .line 152
    const/16 v1, 0xa1

    .line 153
    .line 154
    invoke-static {v1}, Ljava/lang/Character;->valueOf(C)Ljava/lang/Character;

    .line 155
    .line 156
    .line 157
    move-result-object v1

    .line 158
    const/16 v2, 0x22

    .line 159
    .line 160
    invoke-static {v2}, Ljava/lang/Character;->valueOf(C)Ljava/lang/Character;

    .line 161
    .line 162
    .line 163
    move-result-object v2

    .line 164
    const/16 v3, 0x27

    .line 165
    .line 166
    invoke-static {v3}, Ljava/lang/Character;->valueOf(C)Ljava/lang/Character;

    .line 167
    .line 168
    .line 169
    move-result-object v3

    .line 170
    const/16 v4, 0x201c

    .line 171
    .line 172
    invoke-static {v4}, Ljava/lang/Character;->valueOf(C)Ljava/lang/Character;

    .line 173
    .line 174
    .line 175
    move-result-object v4

    .line 176
    const/16 v5, 0x2018

    .line 177
    .line 178
    invoke-static {v5}, Ljava/lang/Character;->valueOf(C)Ljava/lang/Character;

    .line 179
    .line 180
    .line 181
    move-result-object v5

    .line 182
    const/16 v6, 0x28

    .line 183
    .line 184
    invoke-static {v6}, Ljava/lang/Character;->valueOf(C)Ljava/lang/Character;

    .line 185
    .line 186
    .line 187
    move-result-object v6

    .line 188
    const/4 v8, 0x6

    .line 189
    new-array v8, v8, [Ljava/lang/Character;

    .line 190
    .line 191
    aput-object v6, v8, v7

    .line 192
    .line 193
    const/16 v6, 0x5b

    .line 194
    .line 195
    invoke-static {v6}, Ljava/lang/Character;->valueOf(C)Ljava/lang/Character;

    .line 196
    .line 197
    .line 198
    move-result-object v6

    .line 199
    const/4 v9, 0x1

    .line 200
    aput-object v6, v8, v9

    .line 201
    .line 202
    const/16 v6, 0xab

    .line 203
    .line 204
    invoke-static {v6}, Ljava/lang/Character;->valueOf(C)Ljava/lang/Character;

    .line 205
    .line 206
    .line 207
    move-result-object v6

    .line 208
    const/4 v10, 0x2

    .line 209
    aput-object v6, v8, v10

    .line 210
    .line 211
    const/16 v6, 0x300c

    .line 212
    .line 213
    invoke-static {v6}, Ljava/lang/Character;->valueOf(C)Ljava/lang/Character;

    .line 214
    .line 215
    .line 216
    move-result-object v6

    .line 217
    const/4 v11, 0x3

    .line 218
    aput-object v6, v8, v11

    .line 219
    .line 220
    const/16 v6, 0x300e

    .line 221
    .line 222
    invoke-static {v6}, Ljava/lang/Character;->valueOf(C)Ljava/lang/Character;

    .line 223
    .line 224
    .line 225
    move-result-object v6

    .line 226
    const/4 v12, 0x4

    .line 227
    aput-object v6, v8, v12

    .line 228
    .line 229
    const/16 v6, 0x3010

    .line 230
    .line 231
    invoke-static {v6}, Ljava/lang/Character;->valueOf(C)Ljava/lang/Character;

    .line 232
    .line 233
    .line 234
    move-result-object v6

    .line 235
    const/4 v13, 0x5

    .line 236
    aput-object v6, v8, v13

    .line 237
    .line 238
    move-object v6, v8

    .line 239
    invoke-static/range {v0 .. v6}, Lxaf;->u(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;[Ljava/lang/Object;)Lxaf;

    .line 240
    .line 241
    .line 242
    move-result-object v0

    .line 243
    sput-object v0, Lipg;->e:Lxaf;

    .line 244
    .line 245
    const/16 v0, 0x201d

    .line 246
    .line 247
    invoke-static {v0}, Ljava/lang/Character;->valueOf(C)Ljava/lang/Character;

    .line 248
    .line 249
    .line 250
    move-result-object v0

    .line 251
    const/16 v1, 0x2019

    .line 252
    .line 253
    invoke-static {v1}, Ljava/lang/Character;->valueOf(C)Ljava/lang/Character;

    .line 254
    .line 255
    .line 256
    move-result-object v1

    .line 257
    const/16 v4, 0x29

    .line 258
    .line 259
    invoke-static {v4}, Ljava/lang/Character;->valueOf(C)Ljava/lang/Character;

    .line 260
    .line 261
    .line 262
    move-result-object v4

    .line 263
    const/16 v5, 0x5d

    .line 264
    .line 265
    invoke-static {v5}, Ljava/lang/Character;->valueOf(C)Ljava/lang/Character;

    .line 266
    .line 267
    .line 268
    move-result-object v13

    .line 269
    const/16 v5, 0xbb

    .line 270
    .line 271
    invoke-static {v5}, Ljava/lang/Character;->valueOf(C)Ljava/lang/Character;

    .line 272
    .line 273
    .line 274
    move-result-object v5

    .line 275
    new-array v14, v12, [Ljava/lang/Character;

    .line 276
    .line 277
    aput-object v5, v14, v7

    .line 278
    .line 279
    const/16 v5, 0x300d

    .line 280
    .line 281
    invoke-static {v5}, Ljava/lang/Character;->valueOf(C)Ljava/lang/Character;

    .line 282
    .line 283
    .line 284
    move-result-object v5

    .line 285
    aput-object v5, v14, v9

    .line 286
    .line 287
    const/16 v5, 0x300f

    .line 288
    .line 289
    invoke-static {v5}, Ljava/lang/Character;->valueOf(C)Ljava/lang/Character;

    .line 290
    .line 291
    .line 292
    move-result-object v5

    .line 293
    aput-object v5, v14, v10

    .line 294
    .line 295
    const/16 v5, 0x3011

    .line 296
    .line 297
    invoke-static {v5}, Ljava/lang/Character;->valueOf(C)Ljava/lang/Character;

    .line 298
    .line 299
    .line 300
    move-result-object v5

    .line 301
    aput-object v5, v14, v11

    .line 302
    .line 303
    move-object v10, v0

    .line 304
    move-object v11, v1

    .line 305
    move-object v8, v2

    .line 306
    move-object v9, v3

    .line 307
    move-object v12, v4

    .line 308
    invoke-static/range {v8 .. v14}, Lxaf;->u(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;[Ljava/lang/Object;)Lxaf;

    .line 309
    .line 310
    .line 311
    move-result-object v0

    .line 312
    sput-object v0, Lipg;->f:Lxaf;

    .line 313
    .line 314
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lipg;->g:Landroid/content/Context;

    .line 5
    .line 6
    return-void
.end method

.method private static c(Ljava/lang/String;)I
    .locals 3

    .line 1
    invoke-virtual {p0}, Ljava/lang/String;->length()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    const/4 v1, -0x1

    .line 6
    add-int/2addr v0, v1

    .line 7
    :goto_0
    if-ltz v0, :cond_1

    .line 8
    .line 9
    invoke-virtual {p0, v0}, Ljava/lang/String;->charAt(I)C

    .line 10
    .line 11
    .line 12
    move-result v2

    .line 13
    invoke-static {v2}, Ljava/lang/Character;->isWhitespace(C)Z

    .line 14
    .line 15
    .line 16
    move-result v2

    .line 17
    if-nez v2, :cond_0

    .line 18
    .line 19
    move v1, v0

    .line 20
    goto :goto_1

    .line 21
    :cond_0
    add-int/lit8 v0, v0, -0x1

    .line 22
    .line 23
    goto :goto_0

    .line 24
    :cond_1
    :goto_1
    return v1
.end method

.method private static h(Ljava/lang/String;I)I
    .locals 1

    .line 1
    :goto_0
    invoke-virtual {p0}, Ljava/lang/String;->length()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-ge p1, v0, :cond_0

    .line 6
    .line 7
    invoke-virtual {p0, p1}, Ljava/lang/String;->charAt(I)C

    .line 8
    .line 9
    .line 10
    move-result v0

    .line 11
    invoke-static {v0}, Ljava/lang/Character;->isWhitespace(C)Z

    .line 12
    .line 13
    .line 14
    move-result v0

    .line 15
    if-eqz v0, :cond_0

    .line 16
    .line 17
    add-int/lit8 p1, p1, 0x1

    .line 18
    .line 19
    goto :goto_0

    .line 20
    :cond_0
    return p1
.end method

.method private static i(Ljava/lang/String;I)I
    .locals 2

    .line 1
    invoke-static {p0, p1}, Lipg;->h(Ljava/lang/String;I)I

    .line 2
    .line 3
    .line 4
    move-result p1

    .line 5
    :goto_0
    invoke-virtual {p0}, Ljava/lang/String;->length()I

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    if-ge p1, v0, :cond_0

    .line 10
    .line 11
    sget-object v0, Lipg;->e:Lxaf;

    .line 12
    .line 13
    invoke-virtual {p0, p1}, Ljava/lang/String;->charAt(I)C

    .line 14
    .line 15
    .line 16
    move-result v1

    .line 17
    invoke-static {v1}, Ljava/lang/Character;->valueOf(C)Ljava/lang/Character;

    .line 18
    .line 19
    .line 20
    move-result-object v1

    .line 21
    invoke-virtual {v0, v1}, Lxaf;->contains(Ljava/lang/Object;)Z

    .line 22
    .line 23
    .line 24
    move-result v0

    .line 25
    if-eqz v0, :cond_0

    .line 26
    .line 27
    add-int/lit8 p1, p1, 0x1

    .line 28
    .line 29
    goto :goto_0

    .line 30
    :cond_0
    return p1
.end method


# virtual methods
.method public final a(Ljava/lang/String;)Lycb;
    .locals 24

    .line 1
    move-object/from16 v1, p1

    .line 2
    .line 3
    invoke-virtual {v1}, Ljava/lang/String;->trim()Ljava/lang/String;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    invoke-virtual {v0}, Ljava/lang/String;->isEmpty()Z

    .line 8
    .line 9
    .line 10
    move-result v0

    .line 11
    if-nez v0, :cond_49

    .line 12
    .line 13
    move-object/from16 v0, p0

    .line 14
    .line 15
    :try_start_0
    iget-object v0, v0, Lipg;->g:Landroid/content/Context;

    .line 16
    .line 17
    invoke-static {v0}, Lcom/google/android/libraries/inputmethod/module/ModuleManager;->getInstance(Landroid/content/Context;)Lcom/google/android/libraries/inputmethod/module/ModuleManager;

    .line 18
    .line 19
    .line 20
    move-result-object v0

    .line 21
    const-class v3, Lsjz;

    .line 22
    .line 23
    invoke-virtual {v0, v3}, Lcom/google/android/libraries/inputmethod/module/ModuleManager;->a(Ljava/lang/Class;)Lqkk;

    .line 24
    .line 25
    .line 26
    move-result-object v0

    .line 27
    check-cast v0, Lsjz;

    .line 28
    .line 29
    if-eqz v0, :cond_0

    .line 30
    .line 31
    sget-object v3, Lsji;->u:Lsji;

    .line 32
    .line 33
    const-class v4, Lsic;

    .line 34
    .line 35
    invoke-interface {v0, v3, v4}, Lsjz;->d(Lsji;Ljava/lang/Class;)Laayi;

    .line 36
    .line 37
    .line 38
    move-result-object v0

    .line 39
    check-cast v0, Lsic;
    :try_end_0
    .catch Ljava/lang/RuntimeException; {:try_start_0 .. :try_end_0} :catch_0

    .line 40
    .line 41
    goto :goto_0

    .line 42
    :catch_0
    move-exception v0

    .line 43
    move-object v9, v0

    .line 44
    sget-object v0, Lipg;->a:Lxhg;

    .line 45
    .line 46
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 47
    .line 48
    .line 49
    move-result-object v3

    .line 50
    const/16 v7, 0xd7

    .line 51
    .line 52
    const-string v8, "PunctuationCaseP13nSkill.java"

    .line 53
    .line 54
    const-string v4, "Failed to read MuseStats for punctuation p13n [news3]"

    .line 55
    .line 56
    const-string v5, "com/google/android/apps/inputmethod/libs/news3/recognition/p13n/PunctuationCaseP13nSkill"

    .line 57
    .line 58
    const-string v6, "loadMuseStats"

    .line 59
    .line 60
    invoke-static/range {v3 .. v9}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 61
    .line 62
    .line 63
    :cond_0
    const/4 v0, 0x0

    .line 64
    :goto_0
    if-eqz v0, :cond_49

    .line 65
    .line 66
    sget-object v3, Liox;->c:Lona;

    .line 67
    .line 68
    invoke-virtual {v3}, Lona;->l()Laayi;

    .line 69
    .line 70
    .line 71
    move-result-object v4

    .line 72
    check-cast v4, Lioy;

    .line 73
    .line 74
    iget v4, v4, Lioy;->b:I

    .line 75
    .line 76
    const/4 v5, 0x1

    .line 77
    invoke-static {v5, v4}, Ljava/lang/Math;->max(II)I

    .line 78
    .line 79
    .line 80
    move-result v4

    .line 81
    int-to-long v6, v4

    .line 82
    new-instance v4, Lwys;

    .line 83
    .line 84
    const/4 v8, 0x4

    .line 85
    invoke-direct {v4, v8}, Lwym;-><init>(I)V

    .line 86
    .line 87
    .line 88
    invoke-static {}, Lpmj;->c()Landroid/view/inputmethod/EditorInfo;

    .line 89
    .line 90
    .line 91
    move-result-object v9

    .line 92
    if-eqz v9, :cond_1

    .line 93
    .line 94
    iget-object v10, v9, Landroid/view/inputmethod/EditorInfo;->packageName:Ljava/lang/String;

    .line 95
    .line 96
    if-eqz v10, :cond_1

    .line 97
    .line 98
    iget-object v9, v9, Landroid/view/inputmethod/EditorInfo;->packageName:Ljava/lang/String;

    .line 99
    .line 100
    goto :goto_1

    .line 101
    :cond_1
    const-string v9, ""

    .line 102
    .line 103
    :goto_1
    invoke-virtual {v9}, Ljava/lang/String;->isEmpty()Z

    .line 104
    .line 105
    .line 106
    move-result v10

    .line 107
    if-eqz v10, :cond_2

    .line 108
    .line 109
    const/4 v9, 0x0

    .line 110
    goto :goto_2

    .line 111
    :cond_2
    iget-object v10, v0, Lsic;->h:Laayf;

    .line 112
    .line 113
    invoke-static {v10}, Lj$/util/DesugarCollections;->unmodifiableMap(Ljava/util/Map;)Ljava/util/Map;

    .line 114
    .line 115
    .line 116
    move-result-object v10

    .line 117
    invoke-interface {v10, v9}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 118
    .line 119
    .line 120
    move-result-object v9

    .line 121
    check-cast v9, Lshx;

    .line 122
    .line 123
    :goto_2
    if-eqz v9, :cond_8

    .line 124
    .line 125
    invoke-static {}, Lnya;->a()Ljava/lang/String;

    .line 126
    .line 127
    .line 128
    move-result-object v10

    .line 129
    invoke-virtual {v10}, Ljava/lang/String;->isEmpty()Z

    .line 130
    .line 131
    .line 132
    move-result v11

    .line 133
    if-nez v11, :cond_5

    .line 134
    .line 135
    iget-object v11, v9, Lshx;->d:Laayf;

    .line 136
    .line 137
    invoke-static {v11}, Lj$/util/DesugarCollections;->unmodifiableMap(Ljava/util/Map;)Ljava/util/Map;

    .line 138
    .line 139
    .line 140
    move-result-object v11

    .line 141
    invoke-interface {v11, v10}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 142
    .line 143
    .line 144
    move-result-object v10

    .line 145
    check-cast v10, Lshz;

    .line 146
    .line 147
    if-eqz v10, :cond_5

    .line 148
    .line 149
    new-instance v11, Lipd;

    .line 150
    .line 151
    iget-object v12, v10, Lshz;->b:Lsia;

    .line 152
    .line 153
    if-nez v12, :cond_3

    .line 154
    .line 155
    sget-object v12, Lsia;->a:Lsia;

    .line 156
    .line 157
    :cond_3
    iget-object v10, v10, Lshz;->c:Lshy;

    .line 158
    .line 159
    if-nez v10, :cond_4

    .line 160
    .line 161
    sget-object v10, Lshy;->a:Lshy;

    .line 162
    .line 163
    :cond_4
    const-string v13, "conversation"

    .line 164
    .line 165
    invoke-direct {v11, v13, v12, v10}, Lipd;-><init>(Ljava/lang/String;Lsia;Lshy;)V

    .line 166
    .line 167
    .line 168
    invoke-virtual {v4, v11}, Lwys;->h(Ljava/lang/Object;)V

    .line 169
    .line 170
    .line 171
    :cond_5
    new-instance v10, Lipd;

    .line 172
    .line 173
    iget-object v11, v9, Lshx;->b:Lsia;

    .line 174
    .line 175
    if-nez v11, :cond_6

    .line 176
    .line 177
    sget-object v11, Lsia;->a:Lsia;

    .line 178
    .line 179
    :cond_6
    iget-object v9, v9, Lshx;->c:Lshy;

    .line 180
    .line 181
    if-nez v9, :cond_7

    .line 182
    .line 183
    sget-object v9, Lshy;->a:Lshy;

    .line 184
    .line 185
    :cond_7
    const-string v12, "app"

    .line 186
    .line 187
    invoke-direct {v10, v12, v11, v9}, Lipd;-><init>(Ljava/lang/String;Lsia;Lshy;)V

    .line 188
    .line 189
    .line 190
    invoke-virtual {v4, v10}, Lwys;->h(Ljava/lang/Object;)V

    .line 191
    .line 192
    .line 193
    :cond_8
    new-instance v9, Lipd;

    .line 194
    .line 195
    iget-object v10, v0, Lsic;->f:Lsia;

    .line 196
    .line 197
    if-nez v10, :cond_9

    .line 198
    .line 199
    sget-object v10, Lsia;->a:Lsia;

    .line 200
    .line 201
    :cond_9
    iget-object v11, v0, Lsic;->g:Lshy;

    .line 202
    .line 203
    if-nez v11, :cond_a

    .line 204
    .line 205
    sget-object v11, Lshy;->a:Lshy;

    .line 206
    .line 207
    :cond_a
    const-string v12, "global"

    .line 208
    .line 209
    invoke-direct {v9, v12, v10, v11}, Lipd;-><init>(Ljava/lang/String;Lsia;Lshy;)V

    .line 210
    .line 211
    .line 212
    invoke-virtual {v4, v9}, Lwys;->h(Ljava/lang/Object;)V

    .line 213
    .line 214
    .line 215
    invoke-virtual {v4}, Lwys;->g()Lwyx;

    .line 216
    .line 217
    .line 218
    move-result-object v4

    .line 219
    move-object v9, v4

    .line 220
    check-cast v9, Lxed;

    .line 221
    .line 222
    iget v9, v9, Lxed;->d:I

    .line 223
    .line 224
    const/4 v10, 0x0

    .line 225
    move v11, v10

    .line 226
    :goto_3
    if-ge v11, v9, :cond_c

    .line 227
    .line 228
    invoke-interface {v4, v11}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 229
    .line 230
    .line 231
    move-result-object v12

    .line 232
    check-cast v12, Lipd;

    .line 233
    .line 234
    iget-object v13, v12, Lipd;->b:Lsia;

    .line 235
    .line 236
    iget-wide v14, v13, Lsia;->b:J

    .line 237
    .line 238
    add-int/lit8 v11, v11, 0x1

    .line 239
    .line 240
    cmp-long v14, v14, v6

    .line 241
    .line 242
    if-ltz v14, :cond_b

    .line 243
    .line 244
    iget-object v11, v12, Lipd;->a:Ljava/lang/String;

    .line 245
    .line 246
    new-instance v12, Lipe;

    .line 247
    .line 248
    invoke-direct {v12, v11, v13}, Lipe;-><init>(Ljava/lang/String;Ljava/lang/Object;)V

    .line 249
    .line 250
    .line 251
    goto :goto_4

    .line 252
    :cond_b
    goto :goto_3

    .line 253
    :cond_c
    const/4 v12, 0x0

    .line 254
    :goto_4
    move v11, v10

    .line 255
    :goto_5
    if-ge v11, v9, :cond_e

    .line 256
    .line 257
    invoke-interface {v4, v11}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 258
    .line 259
    .line 260
    move-result-object v13

    .line 261
    check-cast v13, Lipd;

    .line 262
    .line 263
    iget-object v14, v13, Lipd;->c:Lshy;

    .line 264
    .line 265
    move-object/from16 p0, v3

    .line 266
    .line 267
    iget-wide v2, v14, Lshy;->b:J

    .line 268
    .line 269
    add-int/lit8 v11, v11, 0x1

    .line 270
    .line 271
    cmp-long v2, v2, v6

    .line 272
    .line 273
    if-ltz v2, :cond_d

    .line 274
    .line 275
    iget-object v2, v13, Lipd;->a:Ljava/lang/String;

    .line 276
    .line 277
    new-instance v3, Lipe;

    .line 278
    .line 279
    invoke-direct {v3, v2, v14}, Lipe;-><init>(Ljava/lang/String;Ljava/lang/Object;)V

    .line 280
    .line 281
    .line 282
    move-object v2, v3

    .line 283
    goto :goto_6

    .line 284
    :cond_d
    move-object/from16 v3, p0

    .line 285
    .line 286
    goto :goto_5

    .line 287
    :cond_e
    move-object/from16 p0, v3

    .line 288
    .line 289
    const/4 v2, 0x0

    .line 290
    :goto_6
    const-string v3, "applySync"

    .line 291
    .line 292
    const-string v4, "com/google/android/apps/inputmethod/libs/news3/recognition/p13n/PunctuationCaseP13nSkill"

    .line 293
    .line 294
    const-wide/16 v6, 0x0

    .line 295
    .line 296
    const/16 v9, 0x2e

    .line 297
    .line 298
    const-string v11, "PunctuationCaseP13nSkill.java"

    .line 299
    .line 300
    if-nez v12, :cond_f

    .line 301
    .line 302
    if-nez v2, :cond_10

    .line 303
    .line 304
    sget-object v0, Lipg;->a:Lxhg;

    .line 305
    .line 306
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 307
    .line 308
    .line 309
    move-result-object v0

    .line 310
    check-cast v0, Lxhd;

    .line 311
    .line 312
    const/16 v2, 0xb6

    .line 313
    .line 314
    invoke-interface {v0, v4, v3, v2, v11}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 315
    .line 316
    .line 317
    move-result-object v0

    .line 318
    check-cast v0, Lxhd;

    .line 319
    .line 320
    const-string v2, "No sufficiently sampled punctuation/case scope available [news3]"

    .line 321
    .line 322
    invoke-interface {v0, v2}, Lxhd;->t(Ljava/lang/String;)V

    .line 323
    .line 324
    .line 325
    goto/16 :goto_29

    .line 326
    .line 327
    :cond_f
    iget-object v13, v12, Lipe;->b:Ljava/lang/Object;

    .line 328
    .line 329
    check-cast v13, Lsia;

    .line 330
    .line 331
    iget-wide v14, v13, Lsia;->b:J

    .line 332
    .line 333
    cmp-long v16, v14, v6

    .line 334
    .line 335
    if-gtz v16, :cond_11

    .line 336
    .line 337
    :cond_10
    move-wide/from16 v16, v6

    .line 338
    .line 339
    goto/16 :goto_8

    .line 340
    .line 341
    :cond_11
    move-wide/from16 v16, v6

    .line 342
    .line 343
    iget-wide v6, v13, Lsia;->c:J

    .line 344
    .line 345
    long-to-double v6, v6

    .line 346
    invoke-static {v1}, Lipg;->c(Ljava/lang/String;)I

    .line 347
    .line 348
    .line 349
    move-result v13

    .line 350
    if-ltz v13, :cond_14

    .line 351
    .line 352
    long-to-double v14, v14

    .line 353
    div-double/2addr v6, v14

    .line 354
    invoke-virtual {v1, v13}, Ljava/lang/String;->charAt(I)C

    .line 355
    .line 356
    .line 357
    move-result v14

    .line 358
    invoke-virtual/range {p0 .. p0}, Lona;->l()Laayi;

    .line 359
    .line 360
    .line 361
    move-result-object v15

    .line 362
    check-cast v15, Lioy;

    .line 363
    .line 364
    iget v15, v15, Lioy;->d:I

    .line 365
    .line 366
    invoke-static {v15}, Liox;->a(I)D

    .line 367
    .line 368
    .line 369
    move-result-wide v18

    .line 370
    cmpg-double v15, v6, v18

    .line 371
    .line 372
    if-gtz v15, :cond_13

    .line 373
    .line 374
    if-ne v14, v9, :cond_13

    .line 375
    .line 376
    invoke-static {v1}, Lipg;->c(Ljava/lang/String;)I

    .line 377
    .line 378
    .line 379
    move-result v6

    .line 380
    if-ltz v6, :cond_14

    .line 381
    .line 382
    move v7, v6

    .line 383
    :goto_7
    if-ltz v7, :cond_12

    .line 384
    .line 385
    invoke-virtual {v1, v7}, Ljava/lang/String;->charAt(I)C

    .line 386
    .line 387
    .line 388
    move-result v13

    .line 389
    if-ne v13, v9, :cond_12

    .line 390
    .line 391
    add-int/lit8 v7, v7, -0x1

    .line 392
    .line 393
    goto :goto_7

    .line 394
    :cond_12
    if-eq v7, v6, :cond_14

    .line 395
    .line 396
    add-int/2addr v7, v5

    .line 397
    invoke-virtual {v1, v10, v7}, Ljava/lang/String;->substring(II)Ljava/lang/String;

    .line 398
    .line 399
    .line 400
    move-result-object v7

    .line 401
    add-int/2addr v6, v5

    .line 402
    invoke-virtual {v1, v6}, Ljava/lang/String;->substring(I)Ljava/lang/String;

    .line 403
    .line 404
    .line 405
    move-result-object v6

    .line 406
    invoke-static {v7}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 407
    .line 408
    .line 409
    move-result-object v7

    .line 410
    invoke-static {v6}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 411
    .line 412
    .line 413
    move-result-object v6

    .line 414
    invoke-virtual {v7, v6}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 415
    .line 416
    .line 417
    move-result-object v6

    .line 418
    goto :goto_9

    .line 419
    :cond_13
    invoke-virtual/range {p0 .. p0}, Lona;->l()Laayi;

    .line 420
    .line 421
    .line 422
    move-result-object v15

    .line 423
    check-cast v15, Lioy;

    .line 424
    .line 425
    iget v15, v15, Lioy;->c:I

    .line 426
    .line 427
    invoke-static {v15}, Liox;->a(I)D

    .line 428
    .line 429
    .line 430
    move-result-wide v18

    .line 431
    cmpl-double v6, v6, v18

    .line 432
    .line 433
    if-ltz v6, :cond_14

    .line 434
    .line 435
    sget-object v6, Lipg;->b:Lxaf;

    .line 436
    .line 437
    invoke-static {v14}, Ljava/lang/Character;->valueOf(C)Ljava/lang/Character;

    .line 438
    .line 439
    .line 440
    move-result-object v7

    .line 441
    invoke-virtual {v6, v7}, Lxaf;->contains(Ljava/lang/Object;)Z

    .line 442
    .line 443
    .line 444
    move-result v6

    .line 445
    if-nez v6, :cond_14

    .line 446
    .line 447
    add-int/2addr v13, v5

    .line 448
    invoke-virtual {v1, v10, v13}, Ljava/lang/String;->substring(II)Ljava/lang/String;

    .line 449
    .line 450
    .line 451
    move-result-object v6

    .line 452
    invoke-virtual {v1, v13}, Ljava/lang/String;->substring(I)Ljava/lang/String;

    .line 453
    .line 454
    .line 455
    move-result-object v7

    .line 456
    new-instance v13, Ljava/lang/StringBuilder;

    .line 457
    .line 458
    invoke-direct {v13}, Ljava/lang/StringBuilder;-><init>()V

    .line 459
    .line 460
    .line 461
    invoke-virtual {v13, v6}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 462
    .line 463
    .line 464
    invoke-virtual {v13, v9}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 465
    .line 466
    .line 467
    invoke-virtual {v13, v7}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 468
    .line 469
    .line 470
    invoke-virtual {v13}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 471
    .line 472
    .line 473
    move-result-object v6

    .line 474
    goto :goto_9

    .line 475
    :cond_14
    :goto_8
    move-object v6, v1

    .line 476
    :goto_9
    if-eqz v2, :cond_44

    .line 477
    .line 478
    iget-object v7, v2, Lipe;->b:Ljava/lang/Object;

    .line 479
    .line 480
    check-cast v7, Lshy;

    .line 481
    .line 482
    iget-wide v13, v7, Lshy;->b:J

    .line 483
    .line 484
    cmp-long v15, v13, v16

    .line 485
    .line 486
    if-lez v15, :cond_44

    .line 487
    .line 488
    new-instance v15, Lwys;

    .line 489
    .line 490
    invoke-direct {v15, v8}, Lwym;-><init>(I)V

    .line 491
    .line 492
    .line 493
    move/from16 v16, v5

    .line 494
    .line 495
    move v8, v10

    .line 496
    :goto_a
    invoke-virtual {v6}, Ljava/lang/String;->length()I

    .line 497
    .line 498
    .line 499
    move-result v5

    .line 500
    const/16 v10, 0xa

    .line 501
    .line 502
    if-ge v8, v5, :cond_15

    .line 503
    .line 504
    invoke-virtual {v6, v8}, Ljava/lang/String;->charAt(I)C

    .line 505
    .line 506
    .line 507
    move-result v5

    .line 508
    if-eq v5, v10, :cond_15

    .line 509
    .line 510
    invoke-static {v5}, Ljava/lang/Character;->isWhitespace(C)Z

    .line 511
    .line 512
    .line 513
    move-result v5

    .line 514
    if-eqz v5, :cond_15

    .line 515
    .line 516
    add-int/lit8 v8, v8, 0x1

    .line 517
    .line 518
    goto :goto_a

    .line 519
    :cond_15
    move v5, v8

    .line 520
    :goto_b
    invoke-virtual {v6}, Ljava/lang/String;->length()I

    .line 521
    .line 522
    .line 523
    move-result v10

    .line 524
    if-ge v5, v10, :cond_16

    .line 525
    .line 526
    invoke-virtual {v6, v5}, Ljava/lang/String;->charAt(I)C

    .line 527
    .line 528
    .line 529
    move-result v10

    .line 530
    invoke-static {v10}, Ljava/lang/Character;->isDigit(C)Z

    .line 531
    .line 532
    .line 533
    move-result v10

    .line 534
    if-eqz v10, :cond_16

    .line 535
    .line 536
    add-int/lit8 v5, v5, 0x1

    .line 537
    .line 538
    goto :goto_b

    .line 539
    :cond_16
    const/4 v10, -0x1

    .line 540
    if-eq v5, v8, :cond_17

    .line 541
    .line 542
    invoke-virtual {v6}, Ljava/lang/String;->length()I

    .line 543
    .line 544
    .line 545
    move-result v8

    .line 546
    if-ge v5, v8, :cond_17

    .line 547
    .line 548
    invoke-virtual {v6, v5}, Ljava/lang/String;->charAt(I)C

    .line 549
    .line 550
    .line 551
    move-result v8

    .line 552
    if-ne v8, v9, :cond_17

    .line 553
    .line 554
    add-int/lit8 v5, v5, 0x1

    .line 555
    .line 556
    invoke-virtual {v6}, Ljava/lang/String;->length()I

    .line 557
    .line 558
    .line 559
    move-result v8

    .line 560
    if-ge v5, v8, :cond_17

    .line 561
    .line 562
    invoke-virtual {v6, v5}, Ljava/lang/String;->charAt(I)C

    .line 563
    .line 564
    .line 565
    move-result v8

    .line 566
    invoke-static {v8}, Ljava/lang/Character;->isWhitespace(C)Z

    .line 567
    .line 568
    .line 569
    move-result v8

    .line 570
    if-nez v8, :cond_18

    .line 571
    .line 572
    :cond_17
    move v5, v10

    .line 573
    :cond_18
    if-ltz v5, :cond_19

    .line 574
    .line 575
    invoke-static {v6, v5}, Lipg;->h(Ljava/lang/String;I)I

    .line 576
    .line 577
    .line 578
    move-result v5

    .line 579
    goto :goto_e

    .line 580
    :cond_19
    const/4 v5, 0x0

    .line 581
    :goto_c
    invoke-virtual {v6}, Ljava/lang/String;->length()I

    .line 582
    .line 583
    .line 584
    move-result v8

    .line 585
    if-ge v5, v8, :cond_1b

    .line 586
    .line 587
    invoke-virtual {v6, v5}, Ljava/lang/String;->charAt(I)C

    .line 588
    .line 589
    .line 590
    move-result v8

    .line 591
    invoke-static {v8}, Ljava/lang/Character;->isLetter(C)Z

    .line 592
    .line 593
    .line 594
    move-result v8

    .line 595
    if-eqz v8, :cond_1a

    .line 596
    .line 597
    move v10, v5

    .line 598
    goto :goto_d

    .line 599
    :cond_1a
    add-int/lit8 v5, v5, 0x1

    .line 600
    .line 601
    goto :goto_c

    .line 602
    :cond_1b
    :goto_d
    if-gez v10, :cond_1c

    .line 603
    .line 604
    sget-object v5, Lxed;->a:Lwyx;

    .line 605
    .line 606
    move-object/from16 v22, v2

    .line 607
    .line 608
    move-object/from16 v18, v12

    .line 609
    .line 610
    goto/16 :goto_1c

    .line 611
    .line 612
    :cond_1c
    new-instance v5, Lipf;

    .line 613
    .line 614
    const/4 v8, 0x0

    .line 615
    invoke-direct {v5, v10, v8}, Lipf;-><init>(IZ)V

    .line 616
    .line 617
    .line 618
    invoke-virtual {v15, v5}, Lwys;->h(Ljava/lang/Object;)V

    .line 619
    .line 620
    .line 621
    move v5, v10

    .line 622
    :goto_e
    invoke-virtual {v6}, Ljava/lang/String;->length()I

    .line 623
    .line 624
    .line 625
    move-result v8

    .line 626
    if-ge v5, v8, :cond_33

    .line 627
    .line 628
    add-int/lit8 v8, v5, 0x1

    .line 629
    .line 630
    invoke-virtual {v6, v5}, Ljava/lang/String;->charAt(I)C

    .line 631
    .line 632
    .line 633
    move-result v10

    .line 634
    const/16 v9, 0xa

    .line 635
    .line 636
    if-ne v10, v9, :cond_1e

    .line 637
    .line 638
    invoke-static {v6, v8}, Lipg;->i(Ljava/lang/String;I)I

    .line 639
    .line 640
    .line 641
    move-result v5

    .line 642
    invoke-virtual {v6}, Ljava/lang/String;->length()I

    .line 643
    .line 644
    .line 645
    move-result v8

    .line 646
    if-ge v5, v8, :cond_1d

    .line 647
    .line 648
    invoke-virtual {v6, v5}, Ljava/lang/String;->charAt(I)C

    .line 649
    .line 650
    .line 651
    move-result v8

    .line 652
    invoke-static {v8}, Ljava/lang/Character;->isLetter(C)Z

    .line 653
    .line 654
    .line 655
    move-result v8

    .line 656
    if-eqz v8, :cond_1d

    .line 657
    .line 658
    new-instance v8, Lipf;

    .line 659
    .line 660
    const/4 v9, 0x0

    .line 661
    invoke-direct {v8, v5, v9}, Lipf;-><init>(IZ)V

    .line 662
    .line 663
    .line 664
    invoke-virtual {v15, v8}, Lwys;->h(Ljava/lang/Object;)V

    .line 665
    .line 666
    .line 667
    :cond_1d
    move-object/from16 v22, v2

    .line 668
    .line 669
    move v2, v5

    .line 670
    move-object/from16 v18, v12

    .line 671
    .line 672
    goto/16 :goto_1b

    .line 673
    .line 674
    :cond_1e
    sget-object v9, Lipg;->b:Lxaf;

    .line 675
    .line 676
    move/from16 v20, v8

    .line 677
    .line 678
    invoke-static {v10}, Ljava/lang/Character;->valueOf(C)Ljava/lang/Character;

    .line 679
    .line 680
    .line 681
    move-result-object v8

    .line 682
    invoke-virtual {v9, v8}, Lxaf;->contains(Ljava/lang/Object;)Z

    .line 683
    .line 684
    .line 685
    move-result v8

    .line 686
    if-nez v8, :cond_1f

    .line 687
    .line 688
    move-object/from16 v22, v2

    .line 689
    .line 690
    goto/16 :goto_1a

    .line 691
    .line 692
    :cond_1f
    move/from16 v8, v20

    .line 693
    .line 694
    :goto_f
    invoke-virtual {v6}, Ljava/lang/String;->length()I

    .line 695
    .line 696
    .line 697
    move-result v9

    .line 698
    if-ge v8, v9, :cond_20

    .line 699
    .line 700
    sget-object v9, Lipg;->f:Lxaf;

    .line 701
    .line 702
    invoke-virtual {v6, v8}, Ljava/lang/String;->charAt(I)C

    .line 703
    .line 704
    .line 705
    move-result v21

    .line 706
    move-object/from16 v22, v2

    .line 707
    .line 708
    invoke-static/range {v21 .. v21}, Ljava/lang/Character;->valueOf(C)Ljava/lang/Character;

    .line 709
    .line 710
    .line 711
    move-result-object v2

    .line 712
    invoke-virtual {v9, v2}, Lxaf;->contains(Ljava/lang/Object;)Z

    .line 713
    .line 714
    .line 715
    move-result v2

    .line 716
    if-eqz v2, :cond_21

    .line 717
    .line 718
    add-int/lit8 v8, v8, 0x1

    .line 719
    .line 720
    move-object/from16 v2, v22

    .line 721
    .line 722
    goto :goto_f

    .line 723
    :cond_20
    move-object/from16 v22, v2

    .line 724
    .line 725
    :cond_21
    invoke-virtual {v6}, Ljava/lang/String;->length()I

    .line 726
    .line 727
    .line 728
    move-result v2

    .line 729
    if-ge v8, v2, :cond_31

    .line 730
    .line 731
    invoke-virtual {v6, v8}, Ljava/lang/String;->charAt(I)C

    .line 732
    .line 733
    .line 734
    move-result v2

    .line 735
    invoke-static {v2}, Ljava/lang/Character;->isWhitespace(C)Z

    .line 736
    .line 737
    .line 738
    move-result v2

    .line 739
    if-eqz v2, :cond_31

    .line 740
    .line 741
    const/16 v2, 0x2e

    .line 742
    .line 743
    if-ne v10, v2, :cond_2f

    .line 744
    .line 745
    if-lez v5, :cond_22

    .line 746
    .line 747
    add-int/lit8 v9, v5, -0x1

    .line 748
    .line 749
    invoke-virtual {v6, v9}, Ljava/lang/String;->charAt(I)C

    .line 750
    .line 751
    .line 752
    move-result v9

    .line 753
    if-ne v9, v2, :cond_22

    .line 754
    .line 755
    move-object/from16 v18, v12

    .line 756
    .line 757
    goto/16 :goto_17

    .line 758
    .line 759
    :cond_22
    move v2, v5

    .line 760
    :goto_10
    if-lez v2, :cond_23

    .line 761
    .line 762
    add-int/lit8 v9, v2, -0x1

    .line 763
    .line 764
    invoke-virtual {v6, v9}, Ljava/lang/String;->charAt(I)C

    .line 765
    .line 766
    .line 767
    move-result v10

    .line 768
    invoke-static {v10}, Ljava/lang/Character;->isWhitespace(C)Z

    .line 769
    .line 770
    .line 771
    move-result v10

    .line 772
    if-nez v10, :cond_23

    .line 773
    .line 774
    move v2, v9

    .line 775
    goto :goto_10

    .line 776
    :cond_23
    invoke-virtual {v6, v2, v5}, Ljava/lang/String;->substring(II)Ljava/lang/String;

    .line 777
    .line 778
    .line 779
    move-result-object v5

    .line 780
    add-int/lit8 v2, v2, -0x1

    .line 781
    .line 782
    :goto_11
    if-ltz v2, :cond_24

    .line 783
    .line 784
    invoke-virtual {v6, v2}, Ljava/lang/String;->charAt(I)C

    .line 785
    .line 786
    .line 787
    move-result v9

    .line 788
    const/16 v10, 0xa

    .line 789
    .line 790
    if-eq v9, v10, :cond_24

    .line 791
    .line 792
    invoke-static {v9}, Ljava/lang/Character;->isWhitespace(C)Z

    .line 793
    .line 794
    .line 795
    move-result v9

    .line 796
    if-eqz v9, :cond_25

    .line 797
    .line 798
    add-int/lit8 v2, v2, -0x1

    .line 799
    .line 800
    goto :goto_11

    .line 801
    :cond_24
    invoke-virtual {v5}, Ljava/lang/String;->isEmpty()Z

    .line 802
    .line 803
    .line 804
    move-result v2

    .line 805
    if-nez v2, :cond_25

    .line 806
    .line 807
    const/4 v2, 0x0

    .line 808
    :goto_12
    invoke-virtual {v5}, Ljava/lang/String;->length()I

    .line 809
    .line 810
    .line 811
    move-result v9

    .line 812
    if-ge v2, v9, :cond_2d

    .line 813
    .line 814
    invoke-virtual {v5, v2}, Ljava/lang/String;->charAt(I)C

    .line 815
    .line 816
    .line 817
    move-result v9

    .line 818
    invoke-static {v9}, Ljava/lang/Character;->isDigit(C)Z

    .line 819
    .line 820
    .line 821
    move-result v9

    .line 822
    if-nez v9, :cond_2c

    .line 823
    .line 824
    :cond_25
    const/4 v2, 0x0

    .line 825
    :goto_13
    invoke-virtual {v5}, Ljava/lang/String;->length()I

    .line 826
    .line 827
    .line 828
    move-result v9

    .line 829
    if-ge v2, v9, :cond_26

    .line 830
    .line 831
    sget-object v9, Lipg;->e:Lxaf;

    .line 832
    .line 833
    invoke-virtual {v5, v2}, Ljava/lang/String;->charAt(I)C

    .line 834
    .line 835
    .line 836
    move-result v18

    .line 837
    invoke-static/range {v18 .. v18}, Ljava/lang/Character;->valueOf(C)Ljava/lang/Character;

    .line 838
    .line 839
    .line 840
    move-result-object v10

    .line 841
    invoke-virtual {v9, v10}, Lxaf;->contains(Ljava/lang/Object;)Z

    .line 842
    .line 843
    .line 844
    move-result v9

    .line 845
    if-eqz v9, :cond_26

    .line 846
    .line 847
    add-int/lit8 v2, v2, 0x1

    .line 848
    .line 849
    goto :goto_13

    .line 850
    :cond_26
    invoke-virtual {v5, v2}, Ljava/lang/String;->substring(I)Ljava/lang/String;

    .line 851
    .line 852
    .line 853
    move-result-object v2

    .line 854
    invoke-virtual {v2}, Ljava/lang/String;->isEmpty()Z

    .line 855
    .line 856
    .line 857
    move-result v5

    .line 858
    if-nez v5, :cond_2d

    .line 859
    .line 860
    invoke-virtual {v2}, Ljava/lang/String;->length()I

    .line 861
    .line 862
    .line 863
    move-result v5

    .line 864
    move/from16 v9, v16

    .line 865
    .line 866
    if-ne v5, v9, :cond_27

    .line 867
    .line 868
    const/4 v9, 0x0

    .line 869
    invoke-virtual {v2, v9}, Ljava/lang/String;->charAt(I)C

    .line 870
    .line 871
    .line 872
    move-result v5

    .line 873
    invoke-static {v5}, Ljava/lang/Character;->isLetter(C)Z

    .line 874
    .line 875
    .line 876
    move-result v5

    .line 877
    if-nez v5, :cond_2d

    .line 878
    .line 879
    :cond_27
    const/16 v5, 0x2e

    .line 880
    .line 881
    invoke-virtual {v2, v5}, Ljava/lang/String;->indexOf(I)I

    .line 882
    .line 883
    .line 884
    move-result v9

    .line 885
    if-gez v9, :cond_28

    .line 886
    .line 887
    move-object/from16 v18, v12

    .line 888
    .line 889
    goto :goto_16

    .line 890
    :cond_28
    const/4 v9, 0x0

    .line 891
    const/4 v10, 0x0

    .line 892
    :goto_14
    invoke-virtual {v2}, Ljava/lang/String;->length()I

    .line 893
    .line 894
    .line 895
    move-result v5

    .line 896
    move-object/from16 v18, v12

    .line 897
    .line 898
    if-ge v9, v5, :cond_2a

    .line 899
    .line 900
    invoke-virtual {v2, v9}, Ljava/lang/String;->charAt(I)C

    .line 901
    .line 902
    .line 903
    move-result v5

    .line 904
    const/16 v12, 0x2e

    .line 905
    .line 906
    if-ne v5, v12, :cond_29

    .line 907
    .line 908
    if-eqz v10, :cond_2b

    .line 909
    .line 910
    const/4 v5, 0x2

    .line 911
    if-gt v10, v5, :cond_2b

    .line 912
    .line 913
    const/4 v10, 0x0

    .line 914
    goto :goto_15

    .line 915
    :cond_29
    invoke-static {v5}, Ljava/lang/Character;->isLetter(C)Z

    .line 916
    .line 917
    .line 918
    move-result v5

    .line 919
    if-eqz v5, :cond_2b

    .line 920
    .line 921
    add-int/lit8 v10, v10, 0x1

    .line 922
    .line 923
    :goto_15
    add-int/lit8 v9, v9, 0x1

    .line 924
    .line 925
    move-object/from16 v12, v18

    .line 926
    .line 927
    goto :goto_14

    .line 928
    :cond_2a
    if-lez v10, :cond_2b

    .line 929
    .line 930
    const/4 v5, 0x2

    .line 931
    if-le v10, v5, :cond_2e

    .line 932
    .line 933
    :cond_2b
    :goto_16
    sget-object v5, Lipg;->d:Lxaf;

    .line 934
    .line 935
    sget-object v9, Ljava/util/Locale;->ROOT:Ljava/util/Locale;

    .line 936
    .line 937
    invoke-virtual {v2, v9}, Ljava/lang/String;->toLowerCase(Ljava/util/Locale;)Ljava/lang/String;

    .line 938
    .line 939
    .line 940
    move-result-object v2

    .line 941
    invoke-virtual {v5, v2}, Lxaf;->contains(Ljava/lang/Object;)Z

    .line 942
    .line 943
    .line 944
    move-result v2

    .line 945
    if-nez v2, :cond_2e

    .line 946
    .line 947
    :goto_17
    const/16 v10, 0x2e

    .line 948
    .line 949
    goto :goto_18

    .line 950
    :cond_2c
    add-int/lit8 v2, v2, 0x1

    .line 951
    .line 952
    const/16 v16, 0x1

    .line 953
    .line 954
    goto/16 :goto_12

    .line 955
    .line 956
    :cond_2d
    move-object/from16 v18, v12

    .line 957
    .line 958
    :cond_2e
    invoke-static {v6, v8}, Lipg;->h(Ljava/lang/String;I)I

    .line 959
    .line 960
    .line 961
    move-result v2

    .line 962
    goto :goto_1b

    .line 963
    :cond_2f
    move-object/from16 v18, v12

    .line 964
    .line 965
    :goto_18
    invoke-static {v6, v8}, Lipg;->i(Ljava/lang/String;I)I

    .line 966
    .line 967
    .line 968
    move-result v2

    .line 969
    invoke-virtual {v6}, Ljava/lang/String;->length()I

    .line 970
    .line 971
    .line 972
    move-result v5

    .line 973
    if-ge v2, v5, :cond_32

    .line 974
    .line 975
    invoke-virtual {v6, v2}, Ljava/lang/String;->charAt(I)C

    .line 976
    .line 977
    .line 978
    move-result v5

    .line 979
    invoke-static {v5}, Ljava/lang/Character;->isLetter(C)Z

    .line 980
    .line 981
    .line 982
    move-result v5

    .line 983
    if-eqz v5, :cond_32

    .line 984
    .line 985
    const/16 v5, 0x2e

    .line 986
    .line 987
    if-ne v10, v5, :cond_30

    .line 988
    .line 989
    const/4 v8, 0x1

    .line 990
    goto :goto_19

    .line 991
    :cond_30
    const/4 v8, 0x0

    .line 992
    :goto_19
    new-instance v10, Lipf;

    .line 993
    .line 994
    invoke-direct {v10, v2, v8}, Lipf;-><init>(IZ)V

    .line 995
    .line 996
    .line 997
    invoke-virtual {v15, v10}, Lwys;->h(Ljava/lang/Object;)V

    .line 998
    .line 999
    .line 1000
    goto :goto_1b

    .line 1001
    :cond_31
    :goto_1a
    move-object/from16 v18, v12

    .line 1002
    .line 1003
    move/from16 v2, v20

    .line 1004
    .line 1005
    :cond_32
    :goto_1b
    move-object/from16 v12, v18

    .line 1006
    .line 1007
    const/16 v16, 0x1

    .line 1008
    .line 1009
    move v5, v2

    .line 1010
    move-object/from16 v2, v22

    .line 1011
    .line 1012
    goto/16 :goto_e

    .line 1013
    .line 1014
    :cond_33
    move-object/from16 v22, v2

    .line 1015
    .line 1016
    move-object/from16 v18, v12

    .line 1017
    .line 1018
    invoke-virtual {v15}, Lwys;->g()Lwyx;

    .line 1019
    .line 1020
    .line 1021
    move-result-object v5

    .line 1022
    :goto_1c
    invoke-virtual {v5}, Lwyx;->isEmpty()Z

    .line 1023
    .line 1024
    .line 1025
    move-result v2

    .line 1026
    if-nez v2, :cond_43

    .line 1027
    .line 1028
    iget-wide v7, v7, Lshy;->c:J

    .line 1029
    .line 1030
    long-to-double v7, v7

    .line 1031
    invoke-virtual/range {p0 .. p0}, Lona;->l()Laayi;

    .line 1032
    .line 1033
    .line 1034
    move-result-object v2

    .line 1035
    check-cast v2, Lioy;

    .line 1036
    .line 1037
    iget v2, v2, Lioy;->f:I

    .line 1038
    .line 1039
    invoke-static {v2}, Liox;->a(I)D

    .line 1040
    .line 1041
    .line 1042
    move-result-wide v9

    .line 1043
    long-to-double v12, v13

    .line 1044
    div-double/2addr v7, v12

    .line 1045
    cmpg-double v2, v7, v9

    .line 1046
    .line 1047
    if-gtz v2, :cond_34

    .line 1048
    .line 1049
    const/4 v2, 0x1

    .line 1050
    goto :goto_1d

    .line 1051
    :cond_34
    const/4 v2, 0x0

    .line 1052
    :goto_1d
    if-nez v2, :cond_35

    .line 1053
    .line 1054
    invoke-virtual/range {p0 .. p0}, Lona;->l()Laayi;

    .line 1055
    .line 1056
    .line 1057
    move-result-object v9

    .line 1058
    check-cast v9, Lioy;

    .line 1059
    .line 1060
    iget v9, v9, Lioy;->e:I

    .line 1061
    .line 1062
    invoke-static {v9}, Liox;->a(I)D

    .line 1063
    .line 1064
    .line 1065
    move-result-wide v9

    .line 1066
    cmpl-double v7, v7, v9

    .line 1067
    .line 1068
    if-ltz v7, :cond_35

    .line 1069
    .line 1070
    const/4 v7, 0x1

    .line 1071
    goto :goto_1e

    .line 1072
    :cond_35
    const/4 v7, 0x0

    .line 1073
    :goto_1e
    if-nez v2, :cond_36

    .line 1074
    .line 1075
    if-eqz v7, :cond_43

    .line 1076
    .line 1077
    const/4 v9, 0x1

    .line 1078
    goto :goto_1f

    .line 1079
    :cond_36
    move v9, v7

    .line 1080
    :goto_1f
    new-instance v7, Ljava/lang/StringBuilder;

    .line 1081
    .line 1082
    invoke-direct {v7, v6}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 1083
    .line 1084
    .line 1085
    move-object v8, v5

    .line 1086
    check-cast v8, Lxed;

    .line 1087
    .line 1088
    iget v8, v8, Lxed;->d:I

    .line 1089
    .line 1090
    const/4 v10, 0x0

    .line 1091
    const/4 v12, 0x0

    .line 1092
    :goto_20
    if-ge v10, v8, :cond_42

    .line 1093
    .line 1094
    invoke-interface {v5, v10}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 1095
    .line 1096
    .line 1097
    move-result-object v13

    .line 1098
    check-cast v13, Lipf;

    .line 1099
    .line 1100
    iget v14, v13, Lipf;->a:I

    .line 1101
    .line 1102
    invoke-virtual {v6, v14}, Ljava/lang/String;->charAt(I)C

    .line 1103
    .line 1104
    .line 1105
    move-result v15

    .line 1106
    if-eqz v2, :cond_40

    .line 1107
    .line 1108
    invoke-static {v15}, Ljava/lang/Character;->isUpperCase(C)Z

    .line 1109
    .line 1110
    .line 1111
    move-result v19

    .line 1112
    if-eqz v19, :cond_40

    .line 1113
    .line 1114
    move/from16 p0, v2

    .line 1115
    .line 1116
    move v13, v14

    .line 1117
    :goto_21
    invoke-virtual {v6}, Ljava/lang/String;->length()I

    .line 1118
    .line 1119
    .line 1120
    move-result v2

    .line 1121
    if-ge v13, v2, :cond_37

    .line 1122
    .line 1123
    invoke-virtual {v6, v13}, Ljava/lang/String;->charAt(I)C

    .line 1124
    .line 1125
    .line 1126
    move-result v2

    .line 1127
    invoke-static {v2}, Ljava/lang/Character;->isWhitespace(C)Z

    .line 1128
    .line 1129
    .line 1130
    move-result v2

    .line 1131
    if-nez v2, :cond_37

    .line 1132
    .line 1133
    add-int/lit8 v13, v13, 0x1

    .line 1134
    .line 1135
    goto :goto_21

    .line 1136
    :cond_37
    invoke-virtual {v6, v14, v13}, Ljava/lang/String;->substring(II)Ljava/lang/String;

    .line 1137
    .line 1138
    .line 1139
    move-result-object v2

    .line 1140
    invoke-virtual {v2}, Ljava/lang/String;->isEmpty()Z

    .line 1141
    .line 1142
    .line 1143
    move-result v13

    .line 1144
    if-nez v13, :cond_3f

    .line 1145
    .line 1146
    invoke-virtual {v2}, Ljava/lang/String;->length()I

    .line 1147
    .line 1148
    .line 1149
    move-result v13

    .line 1150
    :goto_22
    if-lez v13, :cond_38

    .line 1151
    .line 1152
    move-object/from16 v19, v5

    .line 1153
    .line 1154
    add-int/lit8 v5, v13, -0x1

    .line 1155
    .line 1156
    invoke-virtual {v2, v5}, Ljava/lang/String;->charAt(I)C

    .line 1157
    .line 1158
    .line 1159
    move-result v20

    .line 1160
    invoke-static/range {v20 .. v20}, Ljava/lang/Character;->isLetterOrDigit(C)Z

    .line 1161
    .line 1162
    .line 1163
    move-result v20

    .line 1164
    if-nez v20, :cond_39

    .line 1165
    .line 1166
    move-object/from16 v20, v6

    .line 1167
    .line 1168
    invoke-virtual {v2, v5}, Ljava/lang/String;->charAt(I)C

    .line 1169
    .line 1170
    .line 1171
    move-result v6

    .line 1172
    move/from16 v21, v8

    .line 1173
    .line 1174
    const/16 v8, 0x27

    .line 1175
    .line 1176
    if-eq v6, v8, :cond_3a

    .line 1177
    .line 1178
    invoke-virtual {v2, v5}, Ljava/lang/String;->charAt(I)C

    .line 1179
    .line 1180
    .line 1181
    move-result v6

    .line 1182
    const/16 v8, 0x2019

    .line 1183
    .line 1184
    if-eq v6, v8, :cond_3a

    .line 1185
    .line 1186
    move v13, v5

    .line 1187
    move-object/from16 v5, v19

    .line 1188
    .line 1189
    move-object/from16 v6, v20

    .line 1190
    .line 1191
    move/from16 v8, v21

    .line 1192
    .line 1193
    goto :goto_22

    .line 1194
    :cond_38
    move-object/from16 v19, v5

    .line 1195
    .line 1196
    :cond_39
    move-object/from16 v20, v6

    .line 1197
    .line 1198
    move/from16 v21, v8

    .line 1199
    .line 1200
    :cond_3a
    const/4 v8, 0x0

    .line 1201
    invoke-virtual {v2, v8, v13}, Ljava/lang/String;->substring(II)Ljava/lang/String;

    .line 1202
    .line 1203
    .line 1204
    move-result-object v2

    .line 1205
    invoke-virtual {v2}, Ljava/lang/String;->isEmpty()Z

    .line 1206
    .line 1207
    .line 1208
    move-result v5

    .line 1209
    if-nez v5, :cond_3e

    .line 1210
    .line 1211
    const-string v5, "I"

    .line 1212
    .line 1213
    invoke-virtual {v2, v5}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 1214
    .line 1215
    .line 1216
    move-result v5

    .line 1217
    if-nez v5, :cond_3e

    .line 1218
    .line 1219
    const-string v5, "I\'"

    .line 1220
    .line 1221
    invoke-virtual {v2, v5}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z

    .line 1222
    .line 1223
    .line 1224
    move-result v5

    .line 1225
    if-nez v5, :cond_3e

    .line 1226
    .line 1227
    const-string v5, "I\u2019"

    .line 1228
    .line 1229
    invoke-virtual {v2, v5}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z

    .line 1230
    .line 1231
    .line 1232
    move-result v5

    .line 1233
    if-nez v5, :cond_3e

    .line 1234
    .line 1235
    invoke-virtual {v2}, Ljava/lang/String;->length()I

    .line 1236
    .line 1237
    .line 1238
    move-result v5

    .line 1239
    const/4 v6, 0x1

    .line 1240
    if-le v5, v6, :cond_3b

    .line 1241
    .line 1242
    sget-object v5, Ljava/util/Locale;->ROOT:Ljava/util/Locale;

    .line 1243
    .line 1244
    invoke-virtual {v2, v5}, Ljava/lang/String;->toUpperCase(Ljava/util/Locale;)Ljava/lang/String;

    .line 1245
    .line 1246
    .line 1247
    move-result-object v5

    .line 1248
    invoke-virtual {v2, v5}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 1249
    .line 1250
    .line 1251
    move-result v5

    .line 1252
    if-nez v5, :cond_3e

    .line 1253
    .line 1254
    :cond_3b
    iget-object v5, v0, Lsic;->d:Laaxu;

    .line 1255
    .line 1256
    invoke-interface {v5}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 1257
    .line 1258
    .line 1259
    move-result-object v5

    .line 1260
    :goto_23
    invoke-interface {v5}, Ljava/util/Iterator;->hasNext()Z

    .line 1261
    .line 1262
    .line 1263
    move-result v8

    .line 1264
    if-eqz v8, :cond_3d

    .line 1265
    .line 1266
    invoke-interface {v5}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 1267
    .line 1268
    .line 1269
    move-result-object v8

    .line 1270
    check-cast v8, Lsib;

    .line 1271
    .line 1272
    sget-object v13, Lipg;->c:Lxaf;

    .line 1273
    .line 1274
    iget-object v6, v8, Lsib;->d:Ljava/lang/String;

    .line 1275
    .line 1276
    move-object/from16 v23, v0

    .line 1277
    .line 1278
    sget-object v0, Ljava/util/Locale;->ROOT:Ljava/util/Locale;

    .line 1279
    .line 1280
    invoke-virtual {v6, v0}, Ljava/lang/String;->toUpperCase(Ljava/util/Locale;)Ljava/lang/String;

    .line 1281
    .line 1282
    .line 1283
    move-result-object v0

    .line 1284
    invoke-virtual {v13, v0}, Lxaf;->contains(Ljava/lang/Object;)Z

    .line 1285
    .line 1286
    .line 1287
    move-result v0

    .line 1288
    if-eqz v0, :cond_3c

    .line 1289
    .line 1290
    iget-object v0, v8, Lsib;->c:Ljava/lang/String;

    .line 1291
    .line 1292
    invoke-virtual {v0}, Ljava/lang/String;->isEmpty()Z

    .line 1293
    .line 1294
    .line 1295
    move-result v6

    .line 1296
    if-nez v6, :cond_3c

    .line 1297
    .line 1298
    const/4 v8, 0x0

    .line 1299
    invoke-virtual {v0, v8}, Ljava/lang/String;->codePointAt(I)I

    .line 1300
    .line 1301
    .line 1302
    move-result v6

    .line 1303
    invoke-static {v6}, Ljava/lang/Character;->isUpperCase(I)Z

    .line 1304
    .line 1305
    .line 1306
    move-result v6

    .line 1307
    if-eqz v6, :cond_3c

    .line 1308
    .line 1309
    invoke-virtual {v0, v2}, Ljava/lang/String;->equalsIgnoreCase(Ljava/lang/String;)Z

    .line 1310
    .line 1311
    .line 1312
    move-result v0

    .line 1313
    if-nez v0, :cond_41

    .line 1314
    .line 1315
    :cond_3c
    move-object/from16 v0, v23

    .line 1316
    .line 1317
    goto :goto_23

    .line 1318
    :cond_3d
    move-object/from16 v23, v0

    .line 1319
    .line 1320
    invoke-static {v15}, Ljava/lang/Character;->toLowerCase(C)C

    .line 1321
    .line 1322
    .line 1323
    move-result v0

    .line 1324
    invoke-virtual {v7, v14, v0}, Ljava/lang/StringBuilder;->setCharAt(IC)V

    .line 1325
    .line 1326
    .line 1327
    goto :goto_24

    .line 1328
    :cond_3e
    move-object/from16 v23, v0

    .line 1329
    .line 1330
    goto :goto_25

    .line 1331
    :cond_3f
    move-object/from16 v23, v0

    .line 1332
    .line 1333
    move-object/from16 v19, v5

    .line 1334
    .line 1335
    move-object/from16 v20, v6

    .line 1336
    .line 1337
    move/from16 v21, v8

    .line 1338
    .line 1339
    goto :goto_25

    .line 1340
    :cond_40
    move-object/from16 v23, v0

    .line 1341
    .line 1342
    move/from16 p0, v2

    .line 1343
    .line 1344
    move-object/from16 v19, v5

    .line 1345
    .line 1346
    move-object/from16 v20, v6

    .line 1347
    .line 1348
    move/from16 v21, v8

    .line 1349
    .line 1350
    if-eqz v9, :cond_41

    .line 1351
    .line 1352
    iget-boolean v0, v13, Lipf;->b:Z

    .line 1353
    .line 1354
    if-nez v0, :cond_41

    .line 1355
    .line 1356
    invoke-static {v15}, Ljava/lang/Character;->isLowerCase(C)Z

    .line 1357
    .line 1358
    .line 1359
    move-result v0

    .line 1360
    if-eqz v0, :cond_41

    .line 1361
    .line 1362
    invoke-static {v15}, Ljava/lang/Character;->toUpperCase(C)C

    .line 1363
    .line 1364
    .line 1365
    move-result v0

    .line 1366
    invoke-virtual {v7, v14, v0}, Ljava/lang/StringBuilder;->setCharAt(IC)V

    .line 1367
    .line 1368
    .line 1369
    :goto_24
    const/4 v12, 0x1

    .line 1370
    :cond_41
    :goto_25
    add-int/lit8 v10, v10, 0x1

    .line 1371
    .line 1372
    move/from16 v2, p0

    .line 1373
    .line 1374
    move-object/from16 v5, v19

    .line 1375
    .line 1376
    move-object/from16 v6, v20

    .line 1377
    .line 1378
    move/from16 v8, v21

    .line 1379
    .line 1380
    move-object/from16 v0, v23

    .line 1381
    .line 1382
    goto/16 :goto_20

    .line 1383
    .line 1384
    :cond_42
    move-object/from16 v20, v6

    .line 1385
    .line 1386
    if-eqz v12, :cond_45

    .line 1387
    .line 1388
    invoke-virtual {v7}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 1389
    .line 1390
    .line 1391
    move-result-object v6

    .line 1392
    goto :goto_27

    .line 1393
    :cond_43
    move-object/from16 v20, v6

    .line 1394
    .line 1395
    goto :goto_26

    .line 1396
    :cond_44
    move-object/from16 v22, v2

    .line 1397
    .line 1398
    move-object/from16 v20, v6

    .line 1399
    .line 1400
    move-object/from16 v18, v12

    .line 1401
    .line 1402
    :cond_45
    :goto_26
    move-object/from16 v6, v20

    .line 1403
    .line 1404
    :goto_27
    invoke-virtual {v6, v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 1405
    .line 1406
    .line 1407
    move-result v0

    .line 1408
    if-nez v0, :cond_48

    .line 1409
    .line 1410
    sget-object v0, Lipg;->a:Lxhg;

    .line 1411
    .line 1412
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 1413
    .line 1414
    .line 1415
    move-result-object v0

    .line 1416
    check-cast v0, Lxhd;

    .line 1417
    .line 1418
    const/16 v1, 0xc2

    .line 1419
    .line 1420
    invoke-interface {v0, v4, v3, v1, v11}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 1421
    .line 1422
    .line 1423
    move-result-object v0

    .line 1424
    check-cast v0, Lxhd;

    .line 1425
    .line 1426
    const-string v1, "none"

    .line 1427
    .line 1428
    if-nez v18, :cond_46

    .line 1429
    .line 1430
    move-object v2, v1

    .line 1431
    goto :goto_28

    .line 1432
    :cond_46
    move-object/from16 v2, v18

    .line 1433
    .line 1434
    iget-object v2, v2, Lipe;->a:Ljava/lang/String;

    .line 1435
    .line 1436
    :goto_28
    if-eqz v22, :cond_47

    .line 1437
    .line 1438
    move-object/from16 v15, v22

    .line 1439
    .line 1440
    iget-object v1, v15, Lipe;->a:Ljava/lang/String;

    .line 1441
    .line 1442
    :cond_47
    const-string v3, "Applied punctuation/case p13n (punctuation=%s, capitalization=%s) [news3]"

    .line 1443
    .line 1444
    invoke-interface {v0, v3, v2, v1}, Lxhd;->I(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 1445
    .line 1446
    .line 1447
    :cond_48
    move-object v1, v6

    .line 1448
    :cond_49
    :goto_29
    invoke-static {v1}, Lorm;->l(Ljava/lang/Object;)Lorm;

    .line 1449
    .line 1450
    .line 1451
    move-result-object v0

    .line 1452
    return-object v0
.end method

.method public final b()Ljava/util/concurrent/Executor;
    .locals 0

    .line 1
    sget-object p0, Lyav;->a:Lyav;

    .line 2
    .line 3
    return-object p0
.end method

.method public final synthetic close()V
    .locals 0

    .line 1
    return-void
.end method

.method public final synthetic d()V
    .locals 0

    .line 1
    return-void
.end method

.method public final e()Z
    .locals 0

    .line 1
    sget-object p0, Liox;->b:Lomh;

    .line 2
    .line 3
    invoke-interface {p0}, Lomh;->g()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    check-cast p0, Ljava/lang/Boolean;

    .line 8
    .line 9
    invoke-virtual {p0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 10
    .line 11
    .line 12
    move-result p0

    .line 13
    return p0
.end method

.method public final f(Ljava/lang/String;)Z
    .locals 0

    .line 1
    invoke-virtual {p1}, Ljava/lang/String;->trim()Ljava/lang/String;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    invoke-virtual {p0}, Ljava/lang/String;->isEmpty()Z

    .line 6
    .line 7
    .line 8
    move-result p0

    .line 9
    if-nez p0, :cond_0

    .line 10
    .line 11
    const/4 p0, 0x1

    .line 12
    goto :goto_0

    .line 13
    :cond_0
    const/4 p0, 0x0

    .line 14
    :goto_0
    return p0
.end method

.method public final g(Lwyx;)Z
    .locals 5

    .line 1
    invoke-interface {p1}, Ljava/util/List;->size()I

    .line 2
    .line 3
    .line 4
    move-result p0

    .line 5
    const/4 v0, 0x0

    .line 6
    move v1, v0

    .line 7
    :goto_0
    if-ge v1, p0, :cond_4

    .line 8
    .line 9
    invoke-interface {p1, v1}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 10
    .line 11
    .line 12
    move-result-object v2

    .line 13
    check-cast v2, Labib;

    .line 14
    .line 15
    iget-boolean v3, v2, Labib;->k:Z

    .line 16
    .line 17
    if-nez v3, :cond_5

    .line 18
    .line 19
    iget v3, v2, Labib;->b:I

    .line 20
    .line 21
    and-int/lit8 v3, v3, 0x40

    .line 22
    .line 23
    if-eqz v3, :cond_3

    .line 24
    .line 25
    iget-object v2, v2, Labib;->j:Labia;

    .line 26
    .line 27
    if-nez v2, :cond_0

    .line 28
    .line 29
    sget-object v2, Labia;->a:Labia;

    .line 30
    .line 31
    :cond_0
    iget v3, v2, Labia;->c:I

    .line 32
    .line 33
    invoke-static {v3}, Labju;->b(I)Labju;

    .line 34
    .line 35
    .line 36
    move-result-object v3

    .line 37
    if-nez v3, :cond_1

    .line 38
    .line 39
    sget-object v3, Labju;->h:Labju;

    .line 40
    .line 41
    :cond_1
    sget-object v4, Labju;->c:Labju;

    .line 42
    .line 43
    if-ne v3, v4, :cond_5

    .line 44
    .line 45
    iget v3, v2, Labia;->b:I

    .line 46
    .line 47
    and-int/lit8 v3, v3, 0x10

    .line 48
    .line 49
    if-eqz v3, :cond_5

    .line 50
    .line 51
    iget-object v2, v2, Labia;->e:Labiz;

    .line 52
    .line 53
    if-nez v2, :cond_2

    .line 54
    .line 55
    sget-object v2, Labiz;->a:Labiz;

    .line 56
    .line 57
    :cond_2
    iget-object v3, v2, Labiz;->d:Ljava/lang/String;

    .line 58
    .line 59
    invoke-virtual {v3}, Ljava/lang/String;->isEmpty()Z

    .line 60
    .line 61
    .line 62
    move-result v3

    .line 63
    if-eqz v3, :cond_5

    .line 64
    .line 65
    iget-object v2, v2, Labiz;->e:Ljava/lang/String;

    .line 66
    .line 67
    invoke-virtual {v2}, Ljava/lang/String;->trim()Ljava/lang/String;

    .line 68
    .line 69
    .line 70
    move-result-object v2

    .line 71
    invoke-virtual {v2}, Ljava/lang/String;->isEmpty()Z

    .line 72
    .line 73
    .line 74
    move-result v2

    .line 75
    if-eqz v2, :cond_5

    .line 76
    .line 77
    :cond_3
    add-int/lit8 v1, v1, 0x1

    .line 78
    .line 79
    goto :goto_0

    .line 80
    :cond_4
    const/4 v0, 0x1

    .line 81
    :cond_5
    return v0
.end method
