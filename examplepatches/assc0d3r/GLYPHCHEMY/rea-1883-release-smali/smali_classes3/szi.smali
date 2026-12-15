.class public final Lszi;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field private static final b:Ljava/util/Set;

.field private static final i:Lswj;


# instance fields
.field public final a:Lsl;

.field private final c:Ltip;

.field private final d:Ltjc;

.field private final e:Labso;

.field private final f:Lacwc;

.field private final g:Lxhg;

.field private final h:Ladci;

.field private final j:Lvet;

.field private final k:Lucg;

.field private final l:Lucg;

.field private final m:Lucg;

.field private final n:Lvki;


# direct methods
.method static constructor <clinit>()V
    .locals 3

    .line 1
    new-instance v0, Lswj;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    sput-object v0, Lszi;->i:Lswj;

    .line 7
    .line 8
    const-string v0, "en-US"

    .line 9
    .line 10
    invoke-static {v0}, Ljava/util/Locale;->forLanguageTag(Ljava/lang/String;)Ljava/util/Locale;

    .line 11
    .line 12
    .line 13
    move-result-object v0

    .line 14
    const/4 v1, 0x4

    .line 15
    new-array v1, v1, [Ljava/util/Locale;

    .line 16
    .line 17
    const/4 v2, 0x0

    .line 18
    aput-object v0, v1, v2

    .line 19
    .line 20
    const-string v0, "en-AU"

    .line 21
    .line 22
    invoke-static {v0}, Ljava/util/Locale;->forLanguageTag(Ljava/lang/String;)Ljava/util/Locale;

    .line 23
    .line 24
    .line 25
    move-result-object v0

    .line 26
    const/4 v2, 0x1

    .line 27
    aput-object v0, v1, v2

    .line 28
    .line 29
    const-string v0, "en-CA"

    .line 30
    .line 31
    invoke-static {v0}, Ljava/util/Locale;->forLanguageTag(Ljava/lang/String;)Ljava/util/Locale;

    .line 32
    .line 33
    .line 34
    move-result-object v0

    .line 35
    const/4 v2, 0x2

    .line 36
    aput-object v0, v1, v2

    .line 37
    .line 38
    const-string v0, "en-GB"

    .line 39
    .line 40
    invoke-static {v0}, Ljava/util/Locale;->forLanguageTag(Ljava/lang/String;)Ljava/util/Locale;

    .line 41
    .line 42
    .line 43
    move-result-object v0

    .line 44
    const/4 v2, 0x3

    .line 45
    aput-object v0, v1, v2

    .line 46
    .line 47
    invoke-static {v1}, Lzws;->T([Ljava/lang/Object;)Ljava/util/Set;

    .line 48
    .line 49
    .line 50
    move-result-object v0

    .line 51
    sput-object v0, Lszi;->b:Ljava/util/Set;

    .line 52
    .line 53
    return-void
.end method

.method public constructor <init>(Lvet;Lucg;Lvki;Lucg;Lucg;Ltip;Ltjc;Lsl;Labso;Ljava/util/Set;Lacwc;)V
    .locals 1

    const-string v0, "workProfileChecker"

    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    const-string v0, "sbgConfigFactory"

    invoke-static {p5, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    const-string v0, "sbgChecker"

    invoke-static {p6, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    const-string v0, "asrProviderChoice"

    invoke-static {p7, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    const-string v0, "languageDownloadQueue"

    invoke-static {p9, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    const-string v0, "supportedLocales"

    invoke-static {p10, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    const-string p10, "lightweightContext"

    invoke-static {p11, p10}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lszi;->j:Lvet;

    iput-object p2, p0, Lszi;->k:Lucg;

    iput-object p3, p0, Lszi;->n:Lvki;

    iput-object p4, p0, Lszi;->m:Lucg;

    iput-object p5, p0, Lszi;->l:Lucg;

    iput-object p6, p0, Lszi;->c:Ltip;

    iput-object p7, p0, Lszi;->d:Ltjc;

    iput-object p8, p0, Lszi;->a:Lsl;

    iput-object p9, p0, Lszi;->e:Labso;

    iput-object p11, p0, Lszi;->f:Lacwc;

    const-string p1, "com/google/android/libraries/inputmethod/voice/smartdictation/service/keyboardstate/LimitedFeaturesEligibilityChecker"

    invoke-static {p1}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    move-result-object p1

    iput-object p1, p0, Lszi;->g:Lxhg;

    new-instance p1, Ladfb;

    const/4 p2, 0x0

    invoke-direct {p1, p2}, Laddu;-><init>(Ladds;)V

    .line 2
    invoke-interface {p11, p1}, Lacwc;->plus(Lacwc;)Lacwc;

    move-result-object p1

    invoke-static {p1}, Ladcl;->g(Lacwc;)Ladci;

    move-result-object p1

    iput-object p1, p0, Lszi;->h:Ladci;

    return-void
.end method

.method private final e()Luui;
    .locals 1

    .line 1
    iget-object p0, p0, Lszi;->j:Lvet;

    .line 2
    .line 3
    invoke-virtual {p0}, Lvet;->f()Z

    .line 4
    .line 5
    .line 6
    move-result p0

    .line 7
    new-instance v0, Luuh;

    .line 8
    .line 9
    invoke-direct {v0, p0}, Luuh;-><init>(Z)V

    .line 10
    .line 11
    .line 12
    return-object v0
.end method

.method private static final f(Ljava/util/Locale;)Z
    .locals 1

    .line 1
    sget-object v0, Lszi;->b:Ljava/util/Set;

    .line 2
    .line 3
    invoke-interface {v0, p0}, Ljava/util/Set;->contains(Ljava/lang/Object;)Z

    .line 4
    .line 5
    .line 6
    move-result p0

    .line 7
    return p0
.end method


# virtual methods
.method public final a(Lesx;)Lycb;
    .locals 3

    .line 1
    const-string v0, "configurationData"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    new-instance v0, Lrkp;

    .line 7
    .line 8
    const/4 v1, 0x0

    .line 9
    const/16 v2, 0x13

    .line 10
    .line 11
    invoke-direct {v0, p0, p1, v1, v2}, Lrkp;-><init>(Lszi;Lesx;Lacvx;I)V

    .line 12
    .line 13
    .line 14
    iget-object p0, p0, Lszi;->h:Ladci;

    .line 15
    .line 16
    const/4 p1, 0x0

    .line 17
    const/4 v1, 0x3

    .line 18
    invoke-static {p0, p1, v0, v1}, Lacyz;->t(Ladci;ILacxw;I)Lycb;

    .line 19
    .line 20
    .line 21
    move-result-object p0

    .line 22
    return-object p0
.end method

.method public final b(Lesx;Lacvx;)Ljava/lang/Object;
    .locals 19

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
    instance-of v3, v2, Lsze;

    .line 8
    .line 9
    if-eqz v3, :cond_0

    .line 10
    .line 11
    move-object v3, v2

    .line 12
    check-cast v3, Lsze;

    .line 13
    .line 14
    iget v4, v3, Lsze;->k:I

    .line 15
    .line 16
    const/high16 v5, -0x80000000

    .line 17
    .line 18
    and-int v6, v4, v5

    .line 19
    .line 20
    if-eqz v6, :cond_0

    .line 21
    .line 22
    sub-int/2addr v4, v5

    .line 23
    iput v4, v3, Lsze;->k:I

    .line 24
    .line 25
    goto :goto_0

    .line 26
    :cond_0
    new-instance v3, Lsze;

    .line 27
    .line 28
    invoke-direct {v3, v0, v2}, Lsze;-><init>(Lszi;Lacvx;)V

    .line 29
    .line 30
    .line 31
    :goto_0
    iget-object v2, v3, Lsze;->i:Ljava/lang/Object;

    .line 32
    .line 33
    sget-object v9, Lacwf;->a:Lacwf;

    .line 34
    .line 35
    iget v4, v3, Lsze;->k:I

    .line 36
    .line 37
    const/4 v10, 0x2

    .line 38
    const/4 v11, 0x1

    .line 39
    const/4 v12, 0x0

    .line 40
    if-eqz v4, :cond_3

    .line 41
    .line 42
    if-eq v4, v11, :cond_2

    .line 43
    .line 44
    if-ne v4, v10, :cond_1

    .line 45
    .line 46
    iget v1, v3, Lsze;->g:I

    .line 47
    .line 48
    iget-boolean v4, v3, Lsze;->h:Z

    .line 49
    .line 50
    iget-object v5, v3, Lsze;->m:Ljava/util/Locale;

    .line 51
    .line 52
    iget-object v6, v3, Lsze;->f:Ljava/lang/Object;

    .line 53
    .line 54
    iget-object v7, v3, Lsze;->e:Ljava/lang/Object;

    .line 55
    .line 56
    iget-object v8, v3, Lsze;->d:Ljava/lang/Object;

    .line 57
    .line 58
    check-cast v8, Lacth;

    .line 59
    .line 60
    iget-object v13, v3, Lsze;->c:Ljava/lang/Object;

    .line 61
    .line 62
    check-cast v13, Ljava/util/Map;

    .line 63
    .line 64
    iget-object v14, v3, Lsze;->b:Ljava/lang/Object;

    .line 65
    .line 66
    check-cast v14, Ljava/util/Locale;

    .line 67
    .line 68
    iget-object v15, v3, Lsze;->a:Ljava/lang/Object;

    .line 69
    .line 70
    iget-object v10, v3, Lsze;->l:Lesx;

    .line 71
    .line 72
    invoke-static {v2}, Lacsp;->P(Ljava/lang/Object;)V

    .line 73
    .line 74
    .line 75
    move-object v0, v10

    .line 76
    move v10, v1

    .line 77
    move-object v1, v0

    .line 78
    move-object v0, v8

    .line 79
    move-object v8, v3

    .line 80
    move-object v3, v14

    .line 81
    move-object v14, v7

    .line 82
    goto/16 :goto_a

    .line 83
    .line 84
    :cond_1
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 85
    .line 86
    const-string v1, "call to \'resume\' before \'invoke\' with coroutine"

    .line 87
    .line 88
    invoke-direct {v0, v1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 89
    .line 90
    .line 91
    throw v0

    .line 92
    :cond_2
    iget-boolean v1, v3, Lsze;->h:Z

    .line 93
    .line 94
    iget v4, v3, Lsze;->g:I

    .line 95
    .line 96
    iget-object v5, v3, Lsze;->d:Ljava/lang/Object;

    .line 97
    .line 98
    check-cast v5, Ljava/util/List;

    .line 99
    .line 100
    iget-object v6, v3, Lsze;->c:Ljava/lang/Object;

    .line 101
    .line 102
    check-cast v6, Ljava/util/Locale;

    .line 103
    .line 104
    iget-object v7, v3, Lsze;->b:Ljava/lang/Object;

    .line 105
    .line 106
    check-cast v7, Ljava/util/List;

    .line 107
    .line 108
    iget-object v8, v3, Lsze;->a:Ljava/lang/Object;

    .line 109
    .line 110
    iget-object v10, v3, Lsze;->l:Lesx;

    .line 111
    .line 112
    invoke-static {v2}, Lacsp;->P(Ljava/lang/Object;)V

    .line 113
    .line 114
    .line 115
    move-object/from16 v18, v2

    .line 116
    .line 117
    move v2, v1

    .line 118
    move-object v1, v10

    .line 119
    move-object/from16 v10, v18

    .line 120
    .line 121
    goto/16 :goto_5

    .line 122
    .line 123
    :cond_3
    invoke-static {v2}, Lacsp;->P(Ljava/lang/Object;)V

    .line 124
    .line 125
    .line 126
    new-instance v8, Ljava/util/LinkedHashMap;

    .line 127
    .line 128
    invoke-direct {v8}, Ljava/util/LinkedHashMap;-><init>()V

    .line 129
    .line 130
    .line 131
    invoke-static {v1}, Lvki;->aT(Lesx;)Ljava/util/List;

    .line 132
    .line 133
    .line 134
    move-result-object v2

    .line 135
    new-instance v7, Ljava/util/ArrayList;

    .line 136
    .line 137
    const/16 v4, 0xa

    .line 138
    .line 139
    invoke-static {v2, v4}, Lzws;->aw(Ljava/lang/Iterable;I)I

    .line 140
    .line 141
    .line 142
    move-result v4

    .line 143
    invoke-direct {v7, v4}, Ljava/util/ArrayList;-><init>(I)V

    .line 144
    .line 145
    .line 146
    invoke-interface {v2}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 147
    .line 148
    .line 149
    move-result-object v2

    .line 150
    :goto_1
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    .line 151
    .line 152
    .line 153
    move-result v4

    .line 154
    if-eqz v4, :cond_4

    .line 155
    .line 156
    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 157
    .line 158
    .line 159
    move-result-object v4

    .line 160
    check-cast v4, Ljava/lang/String;

    .line 161
    .line 162
    invoke-static {v4}, Ljava/util/Locale;->forLanguageTag(Ljava/lang/String;)Ljava/util/Locale;

    .line 163
    .line 164
    .line 165
    move-result-object v4

    .line 166
    invoke-interface {v7, v4}, Ljava/util/Collection;->add(Ljava/lang/Object;)Z

    .line 167
    .line 168
    .line 169
    goto :goto_1

    .line 170
    :cond_4
    iget-object v2, v0, Lszi;->k:Lucg;

    .line 171
    .line 172
    invoke-virtual {v2, v1}, Lucg;->i(Lesx;)Ljava/util/Locale;

    .line 173
    .line 174
    .line 175
    move-result-object v6

    .line 176
    invoke-static {}, Ltly;->a()Z

    .line 177
    .line 178
    .line 179
    move-result v2

    .line 180
    if-nez v2, :cond_5

    .line 181
    .line 182
    iget-boolean v2, v1, Lesx;->s:Z

    .line 183
    .line 184
    if-nez v2, :cond_5

    .line 185
    .line 186
    move v4, v12

    .line 187
    goto :goto_2

    .line 188
    :cond_5
    move v4, v11

    .line 189
    :goto_2
    sget-object v2, Lsnk;->Q:Lomh;

    .line 190
    .line 191
    invoke-interface {v2}, Lomh;->g()Ljava/lang/Object;

    .line 192
    .line 193
    .line 194
    move-result-object v2

    .line 195
    check-cast v2, Ljava/lang/Boolean;

    .line 196
    .line 197
    invoke-virtual {v2}, Ljava/lang/Boolean;->booleanValue()Z

    .line 198
    .line 199
    .line 200
    move-result v2

    .line 201
    if-eqz v2, :cond_6

    .line 202
    .line 203
    sget-object v2, Lsnk;->U:Lomh;

    .line 204
    .line 205
    invoke-interface {v2}, Lomh;->g()Ljava/lang/Object;

    .line 206
    .line 207
    .line 208
    move-result-object v2

    .line 209
    check-cast v2, Ljava/lang/Boolean;

    .line 210
    .line 211
    invoke-virtual {v2}, Ljava/lang/Boolean;->booleanValue()Z

    .line 212
    .line 213
    .line 214
    move-result v2

    .line 215
    if-nez v2, :cond_6

    .line 216
    .line 217
    sget-object v2, Lsnk;->V:Lomh;

    .line 218
    .line 219
    invoke-interface {v2}, Lomh;->g()Ljava/lang/Object;

    .line 220
    .line 221
    .line 222
    move-result-object v2

    .line 223
    check-cast v2, Ljava/lang/Boolean;

    .line 224
    .line 225
    invoke-virtual {v2}, Ljava/lang/Boolean;->booleanValue()Z

    .line 226
    .line 227
    .line 228
    move-result v2

    .line 229
    if-eqz v2, :cond_6

    .line 230
    .line 231
    move v2, v11

    .line 232
    goto :goto_3

    .line 233
    :cond_6
    move v2, v12

    .line 234
    :goto_3
    new-instance v5, Ljava/util/ArrayList;

    .line 235
    .line 236
    invoke-direct {v5}, Ljava/util/ArrayList;-><init>()V

    .line 237
    .line 238
    .line 239
    invoke-interface {v7}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 240
    .line 241
    .line 242
    move-result-object v10

    .line 243
    :goto_4
    invoke-interface {v10}, Ljava/util/Iterator;->hasNext()Z

    .line 244
    .line 245
    .line 246
    move-result v13

    .line 247
    if-eqz v13, :cond_8

    .line 248
    .line 249
    invoke-interface {v10}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 250
    .line 251
    .line 252
    move-result-object v13

    .line 253
    move-object v14, v13

    .line 254
    check-cast v14, Ljava/util/Locale;

    .line 255
    .line 256
    invoke-static {v14}, Lacyo;->c(Ljava/lang/Object;)V

    .line 257
    .line 258
    .line 259
    invoke-static {v14}, Lszi;->f(Ljava/util/Locale;)Z

    .line 260
    .line 261
    .line 262
    move-result v14

    .line 263
    if-eqz v14, :cond_7

    .line 264
    .line 265
    invoke-interface {v5, v13}, Ljava/util/Collection;->add(Ljava/lang/Object;)Z

    .line 266
    .line 267
    .line 268
    :cond_7
    goto :goto_4

    .line 269
    :cond_8
    if-nez v2, :cond_9

    .line 270
    .line 271
    sget-object v10, Lsnk;->ah:Lomh;

    .line 272
    .line 273
    invoke-interface {v10}, Lomh;->g()Ljava/lang/Object;

    .line 274
    .line 275
    .line 276
    move-result-object v10

    .line 277
    check-cast v10, Ljava/lang/Boolean;

    .line 278
    .line 279
    invoke-virtual {v10}, Ljava/lang/Boolean;->booleanValue()Z

    .line 280
    .line 281
    .line 282
    move-result v10

    .line 283
    if-eqz v10, :cond_9

    .line 284
    .line 285
    if-nez v4, :cond_9

    .line 286
    .line 287
    invoke-interface {v5}, Ljava/util/List;->isEmpty()Z

    .line 288
    .line 289
    .line 290
    move-result v10

    .line 291
    if-nez v10, :cond_9

    .line 292
    .line 293
    iget-object v10, v0, Lszi;->c:Ltip;

    .line 294
    .line 295
    sget-object v13, Lxed;->a:Lwyx;

    .line 296
    .line 297
    invoke-virtual {v10, v5, v13}, Ltip;->e(Ljava/util/Collection;Ljava/util/Collection;)Lycb;

    .line 298
    .line 299
    .line 300
    move-result-object v10

    .line 301
    iput-object v1, v3, Lsze;->l:Lesx;

    .line 302
    .line 303
    iput-object v8, v3, Lsze;->a:Ljava/lang/Object;

    .line 304
    .line 305
    iput-object v7, v3, Lsze;->b:Ljava/lang/Object;

    .line 306
    .line 307
    iput-object v6, v3, Lsze;->c:Ljava/lang/Object;

    .line 308
    .line 309
    iput-object v5, v3, Lsze;->d:Ljava/lang/Object;

    .line 310
    .line 311
    iput v12, v3, Lsze;->g:I

    .line 312
    .line 313
    iput-boolean v12, v3, Lsze;->h:Z

    .line 314
    .line 315
    iput v11, v3, Lsze;->k:I

    .line 316
    .line 317
    invoke-static {v10, v3}, Lacyz;->q(Lycb;Lacvx;)Ljava/lang/Object;

    .line 318
    .line 319
    .line 320
    move-result-object v10

    .line 321
    if-eq v10, v9, :cond_d

    .line 322
    .line 323
    :goto_5
    invoke-static {v10}, Lacyo;->c(Ljava/lang/Object;)V

    .line 324
    .line 325
    .line 326
    check-cast v10, Ljava/util/Map;

    .line 327
    .line 328
    goto :goto_6

    .line 329
    :cond_9
    sget-object v10, Lacup;->a:Lacup;

    .line 330
    .line 331
    :goto_6
    new-instance v13, Lkmv;

    .line 332
    .line 333
    const/16 v14, 0x12

    .line 334
    .line 335
    invoke-direct {v13, v0, v14}, Lkmv;-><init>(Ljava/lang/Object;I)V

    .line 336
    .line 337
    .line 338
    const/4 v14, 0x3

    .line 339
    invoke-static {v14, v13}, Lacsp;->Q(ILacxh;)Lacth;

    .line 340
    .line 341
    .line 342
    move-result-object v13

    .line 343
    if-eqz v2, :cond_a

    .line 344
    .line 345
    if-nez v4, :cond_a

    .line 346
    .line 347
    invoke-interface {v5}, Ljava/util/Collection;->isEmpty()Z

    .line 348
    .line 349
    .line 350
    move-result v4

    .line 351
    if-nez v4, :cond_a

    .line 352
    .line 353
    iget-object v4, v0, Lszi;->d:Ltjc;

    .line 354
    .line 355
    invoke-virtual {v4}, Ltjc;->g()Z

    .line 356
    .line 357
    .line 358
    move-result v4

    .line 359
    if-eqz v4, :cond_a

    .line 360
    .line 361
    move v4, v11

    .line 362
    goto :goto_7

    .line 363
    :cond_a
    move v4, v12

    .line 364
    :goto_7
    invoke-interface {v7}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 365
    .line 366
    .line 367
    move-result-object v5

    .line 368
    move-object v14, v5

    .line 369
    move-object v15, v13

    .line 370
    move-object v13, v8

    .line 371
    move-object v8, v3

    .line 372
    move-object v3, v6

    .line 373
    move v6, v2

    .line 374
    move-object v2, v10

    .line 375
    move v10, v4

    .line 376
    :goto_8
    invoke-interface {v14}, Ljava/util/Iterator;->hasNext()Z

    .line 377
    .line 378
    .line 379
    move-result v4

    .line 380
    if-eqz v4, :cond_c

    .line 381
    .line 382
    if-eq v11, v10, :cond_b

    .line 383
    .line 384
    move v7, v12

    .line 385
    goto :goto_9

    .line 386
    :cond_b
    move v7, v11

    .line 387
    :goto_9
    invoke-interface {v14}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 388
    .line 389
    .line 390
    move-result-object v4

    .line 391
    const-string v5, "next(...)"

    .line 392
    .line 393
    invoke-static {v4, v5}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 394
    .line 395
    .line 396
    check-cast v4, Ljava/util/Locale;

    .line 397
    .line 398
    invoke-static {v4, v3}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 399
    .line 400
    .line 401
    move-result v5

    .line 402
    invoke-interface {v2, v4}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 403
    .line 404
    .line 405
    move-result-object v16

    .line 406
    check-cast v16, Lkzh;

    .line 407
    .line 408
    move/from16 v17, v5

    .line 409
    .line 410
    new-instance v5, Lszf;

    .line 411
    .line 412
    invoke-direct {v5, v15}, Lszf;-><init>(Ljava/lang/Object;)V

    .line 413
    .line 414
    .line 415
    iput-object v1, v8, Lsze;->l:Lesx;

    .line 416
    .line 417
    iput-object v13, v8, Lsze;->a:Ljava/lang/Object;

    .line 418
    .line 419
    iput-object v3, v8, Lsze;->b:Ljava/lang/Object;

    .line 420
    .line 421
    iput-object v2, v8, Lsze;->c:Ljava/lang/Object;

    .line 422
    .line 423
    iput-object v15, v8, Lsze;->d:Ljava/lang/Object;

    .line 424
    .line 425
    iput-object v14, v8, Lsze;->e:Ljava/lang/Object;

    .line 426
    .line 427
    iput-object v13, v8, Lsze;->f:Ljava/lang/Object;

    .line 428
    .line 429
    iput-object v4, v8, Lsze;->m:Ljava/util/Locale;

    .line 430
    .line 431
    iput-boolean v6, v8, Lsze;->h:Z

    .line 432
    .line 433
    iput v10, v8, Lsze;->g:I

    .line 434
    .line 435
    const/4 v11, 0x2

    .line 436
    iput v11, v8, Lsze;->k:I

    .line 437
    .line 438
    move/from16 v18, v17

    .line 439
    .line 440
    move-object/from16 v17, v2

    .line 441
    .line 442
    move-object v2, v4

    .line 443
    move-object/from16 v4, v16

    .line 444
    .line 445
    move-object/from16 v16, v3

    .line 446
    .line 447
    move/from16 v3, v18

    .line 448
    .line 449
    invoke-virtual/range {v0 .. v8}, Lszi;->c(Lesx;Ljava/util/Locale;ZLkzh;Lacxh;ZZLacvx;)Ljava/lang/Object;

    .line 450
    .line 451
    .line 452
    move-result-object v3

    .line 453
    if-eq v3, v9, :cond_d

    .line 454
    .line 455
    move-object v5, v2

    .line 456
    move-object v2, v3

    .line 457
    move v4, v6

    .line 458
    move-object v6, v13

    .line 459
    move-object v0, v15

    .line 460
    move-object/from16 v3, v16

    .line 461
    .line 462
    move-object v15, v6

    .line 463
    move-object/from16 v13, v17

    .line 464
    .line 465
    :goto_a
    invoke-interface {v6, v5, v2}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 466
    .line 467
    .line 468
    const/4 v11, 0x1

    .line 469
    move v6, v4

    .line 470
    move-object v2, v13

    .line 471
    move-object v13, v15

    .line 472
    move-object v15, v0

    .line 473
    move-object/from16 v0, p0

    .line 474
    .line 475
    goto :goto_8

    .line 476
    :cond_c
    move-object v9, v13

    .line 477
    :cond_d
    return-object v9
.end method

.method public final c(Lesx;Ljava/util/Locale;ZLkzh;Lacxh;ZZLacvx;)Ljava/lang/Object;
    .locals 18

    move-object/from16 v0, p0

    move-object/from16 v1, p1

    move-object/from16 v2, p2

    move-object/from16 v3, p8

    instance-of v4, v3, Lszg;

    if-eqz v4, :cond_0

    move-object v4, v3

    check-cast v4, Lszg;

    .line 1
    iget v5, v4, Lszg;->d:I

    const/high16 v6, -0x80000000

    and-int v7, v5, v6

    if-eqz v7, :cond_0

    sub-int/2addr v5, v6

    iput v5, v4, Lszg;->d:I

    goto :goto_0

    :cond_0
    new-instance v4, Lszg;

    invoke-direct {v4, v0, v3}, Lszg;-><init>(Lszi;Lacvx;)V

    :goto_0
    iget-object v3, v4, Lszg;->b:Ljava/lang/Object;

    sget-object v5, Lacwf;->a:Lacwf;

    iget v6, v4, Lszg;->d:I

    const/4 v7, 0x0

    const/4 v8, 0x1

    const-string v9, "getDictationConfigEligibilityForLocale"

    const-string v10, "com/google/android/libraries/inputmethod/voice/smartdictation/service/keyboardstate/LimitedFeaturesEligibilityChecker"

    const-string v11, "LimitedFeaturesEligibilityChecker.kt"

    if-eqz v6, :cond_2

    if-ne v6, v8, :cond_1

    iget-boolean v1, v4, Lszg;->a:Z

    iget v2, v4, Lszg;->g:I

    iget-object v5, v4, Lszg;->h:Lszf;

    iget-object v6, v4, Lszg;->f:Ljava/util/Locale;

    iget-object v4, v4, Lszg;->e:Lesx;

    invoke-static {v3}, Lacsp;->P(Ljava/lang/Object;)V

    move v12, v1

    move-object v1, v4

    move-object v4, v3

    move v3, v2

    move-object v2, v6

    goto/16 :goto_2

    .line 2
    :cond_1
    new-instance v0, Ljava/lang/IllegalStateException;

    const-string v1, "call to \'resume\' before \'invoke\' with coroutine"

    .line 3
    invoke-direct {v0, v1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    throw v0

    :cond_2
    invoke-static {v3}, Lacsp;->P(Ljava/lang/Object;)V

    .line 4
    invoke-static {}, Ltly;->a()Z

    move-result v3

    if-nez v3, :cond_15

    iget-boolean v3, v1, Lesx;->s:Z

    if-eqz v3, :cond_3

    iget-object v1, v0, Lszi;->g:Lxhg;

    invoke-virtual {v1}, Lxgw;->b()Lxhu;

    move-result-object v1

    const/16 v2, 0xc4

    .line 5
    invoke-interface {v1, v10, v9, v2, v11}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    move-result-object v1

    check-cast v1, Lxhd;

    .line 6
    invoke-direct {v0}, Lszi;->e()Luui;

    move-result-object v0

    const-string v2, "Dictation is not enabled because Gboard\'s voice typing setting is disabled. workprofile=%s [SD]"

    .line 7
    invoke-interface {v1, v2, v0}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    sget-object v5, Lkxh;->i:Lkxh;

    return-object v5

    :cond_3
    iget-object v3, v0, Lszi;->m:Lucg;

    .line 8
    sget-object v6, Lsnk;->Q:Lomh;

    invoke-interface {v6}, Lomh;->g()Ljava/lang/Object;

    move-result-object v6

    const-string v12, "getValue(...)"

    invoke-static {v6, v12}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    check-cast v6, Ljava/lang/Boolean;

    invoke-virtual {v6}, Ljava/lang/Boolean;->booleanValue()Z

    move-result v6

    .line 9
    invoke-virtual {v3, v6}, Lucg;->B(Z)I

    move-result v3

    .line 10
    invoke-static {v2}, Lszi;->f(Ljava/util/Locale;)Z

    move-result v6

    if-nez v6, :cond_4

    iget-object v4, v0, Lszi;->g:Lxhg;

    invoke-virtual {v4}, Lxgw;->b()Lxhu;

    move-result-object v4

    const/16 v5, 0xd1

    .line 11
    invoke-interface {v4, v10, v9, v5, v11}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    move-result-object v4

    check-cast v4, Lxhd;

    sget-object v12, Lszi;->b:Ljava/util/Set;

    const/16 v16, 0x0

    const/16 v17, 0x3e

    .line 12
    const-string v13, ","

    const/4 v14, 0x0

    const/4 v15, 0x0

    invoke-static/range {v12 .. v17}, Lzws;->br(Ljava/lang/Iterable;Ljava/lang/CharSequence;Ljava/lang/CharSequence;Ljava/lang/CharSequence;Lacxs;I)Ljava/lang/String;

    move-result-object v5

    .line 13
    invoke-direct {v0}, Lszi;->e()Luui;

    move-result-object v6

    const-string v12, "SBG is not enabled for unsupported keyboard locale: %s; supported locales: %s. workprofile=%s [SD]"

    .line 14
    invoke-interface {v4, v12, v2, v5, v6}, Lxhd;->O(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)V

    sget-object v4, Lkxh;->w:Lkxh;

    goto :goto_1

    :cond_4
    if-eqz p6, :cond_6

    if-eqz p7, :cond_5

    sget-object v4, Lkxh;->b:Lkxh;

    goto :goto_1

    :cond_5
    iget-object v4, v0, Lszi;->g:Lxhg;

    invoke-virtual {v4}, Lxgw;->b()Lxhu;

    move-result-object v4

    const/16 v5, 0xe1

    .line 15
    invoke-interface {v4, v10, v9, v5, v11}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    move-result-object v4

    check-cast v4, Lxhd;

    .line 16
    invoke-direct {v0}, Lszi;->e()Luui;

    move-result-object v5

    const-string v6, "SBG is not enabled because the SBG package is not installed or incompatible. workprofile=%s [SD]"

    .line 17
    invoke-interface {v4, v6, v5}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    sget-object v4, Lkxh;->M:Lkxh;

    :goto_1
    move/from16 v12, p3

    move-object/from16 v5, p5

    move-object v6, v4

    move v4, v3

    move/from16 v3, p6

    goto :goto_4

    :cond_6
    if-nez p4, :cond_7

    iget-object v6, v0, Lszi;->c:Ltip;

    iget-object v12, v0, Lszi;->l:Lucg;

    .line 18
    invoke-virtual {v12, v1, v2}, Lucg;->A(Lesx;Ljava/util/Locale;)Ltic;

    move-result-object v12

    invoke-virtual {v6, v12}, Ltip;->d(Ltic;)Lycb;

    move-result-object v6

    iput-object v1, v4, Lszg;->e:Lesx;

    iput-object v2, v4, Lszg;->f:Ljava/util/Locale;

    move-object/from16 v12, p5

    check-cast v12, Lszf;

    iput-object v12, v4, Lszg;->h:Lszf;

    iput v3, v4, Lszg;->g:I

    move/from16 v12, p3

    iput-boolean v12, v4, Lszg;->a:Z

    iput v8, v4, Lszg;->d:I

    .line 19
    invoke-static {v6, v4}, Lacyz;->q(Lycb;Lacvx;)Ljava/lang/Object;

    move-result-object v4

    if-eq v4, v5, :cond_16

    move-object/from16 v5, p5

    .line 20
    :goto_2
    const-string v6, "await(...)"

    .line 21
    invoke-static {v4, v6}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    check-cast v4, Lkzh;

    goto :goto_3

    :cond_7
    move/from16 v12, p3

    move-object/from16 v4, p4

    move-object/from16 v5, p5

    :goto_3
    iget-object v6, v0, Lszi;->j:Lvet;

    .line 22
    invoke-virtual {v6}, Lvet;->f()Z

    move-result v6

    .line 23
    invoke-static {v4, v2, v6}, Lsyz;->a(Lkzh;Ljava/util/Locale;Z)Lkxh;

    move-result-object v4

    move-object v6, v4

    move v4, v3

    move v3, v7

    :goto_4
    sget-object v13, Lkxh;->D:Lkxh;

    if-ne v6, v13, :cond_d

    const-string v13, "configurationData"

    .line 24
    invoke-static {v1, v13}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 25
    invoke-static {v1}, Lvki;->aT(Lesx;)Ljava/util/List;

    move-result-object v1

    new-instance v13, Ljava/util/ArrayList;

    const/16 v14, 0xa

    .line 26
    invoke-static {v1, v14}, Lzws;->aw(Ljava/lang/Iterable;I)I

    move-result v15

    invoke-direct {v13, v15}, Ljava/util/ArrayList;-><init>(I)V

    .line 27
    invoke-interface {v1}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    move-result-object v1

    :goto_5
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    move-result v15

    if-eqz v15, :cond_8

    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v15

    .line 28
    check-cast v15, Ljava/lang/String;

    .line 29
    invoke-static {v15}, Ljava/util/Locale;->forLanguageTag(Ljava/lang/String;)Ljava/util/Locale;

    move-result-object v15

    .line 30
    invoke-interface {v13, v15}, Ljava/util/Collection;->add(Ljava/lang/Object;)Z

    goto :goto_5

    :cond_8
    new-instance v1, Ljava/util/ArrayList;

    .line 31
    invoke-direct {v1}, Ljava/util/ArrayList;-><init>()V

    .line 32
    invoke-interface {v13}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    move-result-object v13

    :goto_6
    invoke-interface {v13}, Ljava/util/Iterator;->hasNext()Z

    move-result v15

    if-eqz v15, :cond_a

    invoke-interface {v13}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v15

    move-object/from16 v16, v15

    check-cast v16, Ljava/util/Locale;

    .line 33
    invoke-static/range {v16 .. v16}, Lacyo;->c(Ljava/lang/Object;)V

    invoke-static/range {v16 .. v16}, Lszi;->f(Ljava/util/Locale;)Z

    move-result v16

    if-eqz v16, :cond_9

    .line 34
    invoke-interface {v1, v15}, Ljava/util/Collection;->add(Ljava/lang/Object;)Z

    :cond_9
    goto :goto_6

    .line 35
    :cond_a
    invoke-static {v1}, Lzws;->bj(Ljava/lang/Iterable;)Ljava/util/Set;

    move-result-object v1

    new-instance v13, Ljava/util/ArrayList;

    .line 36
    invoke-static {v1, v14}, Lzws;->aw(Ljava/lang/Iterable;I)I

    move-result v14

    invoke-direct {v13, v14}, Ljava/util/ArrayList;-><init>(I)V

    .line 37
    invoke-interface {v1}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    move-result-object v1

    :goto_7
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    move-result v14

    if-eqz v14, :cond_b

    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v14

    .line 38
    check-cast v14, Ljava/util/Locale;

    .line 39
    invoke-virtual {v14}, Ljava/util/Locale;->toLanguageTag()Ljava/lang/String;

    move-result-object v14

    .line 40
    invoke-interface {v13, v14}, Ljava/util/Collection;->add(Ljava/lang/Object;)Z

    goto :goto_7

    .line 41
    :cond_b
    invoke-interface {v13}, Ljava/util/List;->size()I

    move-result v1

    int-to-long v14, v1

    const-wide/16 v16, 0x3

    cmp-long v1, v14, v16

    if-gtz v1, :cond_c

    iget-object v1, v0, Lszi;->e:Labso;

    .line 42
    invoke-interface {v1}, Labso;->get()Ljava/lang/Object;

    move-result-object v1

    const-string v13, "get(...)"

    invoke-static {v1, v13}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    check-cast v1, Ltdk;

    .line 43
    invoke-virtual {v2}, Ljava/util/Locale;->toLanguageTag()Ljava/lang/String;

    move-result-object v2

    const-string v13, "toLanguageTag(...)"

    invoke-static {v2, v13}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    sget-object v13, Ltee;->d:Ltee;

    const/4 v14, 0x0

    .line 44
    invoke-virtual {v1, v2, v13, v14}, Ltdk;->c(Ljava/lang/String;Ltee;Ljava/util/function/Consumer;)V

    goto :goto_8

    .line 45
    :cond_c
    iget-object v1, v0, Lszi;->g:Lxhg;

    invoke-virtual {v1}, Lxgw;->b()Lxhu;

    move-result-object v1

    const/16 v2, 0x100

    .line 46
    invoke-interface {v1, v10, v9, v2, v11}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    move-result-object v1

    check-cast v1, Lxhd;

    .line 47
    invoke-interface {v13}, Ljava/util/List;->size()I

    move-result v2

    const-string v13, "Not downloading LP since user has too many locales (%s) [SD]"

    invoke-interface {v1, v13, v2}, Lxhd;->u(Ljava/lang/String;I)V

    .line 48
    :cond_d
    :goto_8
    new-instance v1, Ljava/util/ArrayList;

    .line 49
    invoke-direct {v1}, Ljava/util/ArrayList;-><init>()V

    if-ne v4, v8, :cond_e

    iget-object v2, v0, Lszi;->g:Lxhg;

    invoke-virtual {v2}, Lxgw;->b()Lxhu;

    move-result-object v2

    const/16 v4, 0x106

    .line 50
    invoke-interface {v2, v10, v9, v4, v11}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    move-result-object v2

    check-cast v2, Lxhd;

    const-string v4, "S3 is available. [SD]"

    invoke-interface {v2, v4}, Lxhd;->t(Ljava/lang/String;)V

    sget-object v2, Lkxe;->e:Lkxe;

    .line 51
    invoke-interface {v1, v2}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    :cond_e
    sget-object v2, Lkxh;->b:Lkxh;

    if-ne v6, v2, :cond_10

    .line 52
    iget-object v4, v0, Lszi;->g:Lxhg;

    if-eqz v3, :cond_f

    .line 53
    invoke-virtual {v4}, Lxgw;->b()Lxhu;

    move-result-object v4

    const/16 v6, 0x10b

    .line 54
    invoke-interface {v4, v10, v9, v6, v11}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    move-result-object v4

    check-cast v4, Lxhd;

    const-string v6, "SBG is a candidate; its availability is checked at ASR start. [SD]"

    invoke-interface {v4, v6}, Lxhd;->t(Ljava/lang/String;)V

    goto :goto_9

    .line 55
    :cond_f
    invoke-virtual {v4}, Lxgw;->b()Lxhu;

    move-result-object v4

    const/16 v6, 0x10d

    .line 56
    invoke-interface {v4, v10, v9, v6, v11}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    move-result-object v4

    check-cast v4, Lxhd;

    const-string v6, "SBG is available. [SD]"

    invoke-interface {v4, v6}, Lxhd;->t(Ljava/lang/String;)V

    .line 57
    :goto_9
    sget-object v4, Lkxe;->f:Lkxe;

    .line 58
    invoke-interface {v1, v4}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    :cond_10
    check-cast v5, Lacyr;

    .line 59
    invoke-virtual {v5}, Lacyr;->b()Ljava/lang/Object;

    move-result-object v4

    .line 60
    check-cast v4, Ljava/lang/Boolean;

    invoke-virtual {v4}, Ljava/lang/Boolean;->booleanValue()Z

    move-result v4

    if-eqz v4, :cond_11

    iget-object v4, v0, Lszi;->g:Lxhg;

    invoke-virtual {v4}, Lxgw;->b()Lxhu;

    move-result-object v4

    const/16 v5, 0x116

    .line 61
    invoke-interface {v4, v10, v9, v5, v11}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    move-result-object v4

    check-cast v4, Lxhd;

    const-string v5, "System Voice IME is available. [SD]"

    invoke-interface {v4, v5}, Lxhd;->t(Ljava/lang/String;)V

    sget-object v4, Lkxe;->g:Lkxe;

    .line 62
    invoke-interface {v1, v4}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    :cond_11
    if-eqz v12, :cond_13

    iget-object v0, v0, Lszi;->d:Ltjc;

    iget-object v4, v0, Ltjc;->f:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 63
    invoke-virtual {v4, v3}, Ljava/util/concurrent/atomic/AtomicBoolean;->set(Z)V

    sget-object v3, Ltjc;->a:Lxhg;

    invoke-virtual {v3}, Lxgw;->b()Lxhu;

    move-result-object v3

    .line 64
    check-cast v3, Lxhd;

    const/16 v4, 0x8e

    const-string v5, "AsrProviderChoice.java"

    const-string v6, "com/google/android/libraries/inputmethod/voice/smartdictation/service/shared/AsrProviderChoice"

    const-string v8, "setEligibleFallbackProviders"

    invoke-interface {v3, v6, v8, v4, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    move-result-object v3

    check-cast v3, Lxhd;

    const-string v4, "Setting eligible fallback providers to: %s [SD]"

    invoke-interface {v3, v4, v1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    iget-object v3, v0, Ltjc;->d:Ljava/util/concurrent/atomic/AtomicReference;

    .line 65
    invoke-static {v1}, Lwyx;->n(Ljava/util/Collection;)Lwyx;

    move-result-object v4

    invoke-virtual {v3, v4}, Ljava/util/concurrent/atomic/AtomicReference;->set(Ljava/lang/Object;)V

    .line 66
    invoke-interface {v1}, Ljava/util/Collection;->isEmpty()Z

    move-result v3

    if-nez v3, :cond_12

    .line 67
    invoke-interface {v1, v7}, Ljava/util/List;->get(I)Ljava/lang/Object;

    move-result-object v3

    check-cast v3, Lkxe;

    invoke-virtual {v0, v3}, Ltjc;->e(Lkxe;)V

    goto :goto_a

    .line 68
    :cond_12
    sget-object v3, Lkxe;->a:Lkxe;

    .line 69
    invoke-virtual {v0, v3}, Ltjc;->e(Lkxe;)V

    .line 70
    :cond_13
    :goto_a
    invoke-interface {v1}, Ljava/util/Collection;->isEmpty()Z

    move-result v0

    if-nez v0, :cond_14

    move-object v5, v2

    goto :goto_b

    :cond_14
    sget-object v5, Lkxh;->a:Lkxh;

    goto :goto_b

    .line 71
    :cond_15
    iget-object v1, v0, Lszi;->g:Lxhg;

    invoke-virtual {v1}, Lxgw;->b()Lxhu;

    move-result-object v1

    const/16 v2, 0xbb

    .line 72
    invoke-interface {v1, v10, v9, v2, v11}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    move-result-object v1

    check-cast v1, Lxhd;

    .line 73
    invoke-direct {v0}, Lszi;->e()Luui;

    move-result-object v0

    const-string v2, "Dictation is not enabled because it\'s disabled by the managed configuration. workprofile=%s [SD]"

    .line 74
    invoke-interface {v1, v2, v0}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    sget-object v5, Lkxh;->i:Lkxh;

    :cond_16
    :goto_b
    return-object v5
.end method

.method public final d(Lesx;Lacvx;)Ljava/lang/Object;
    .locals 7

    .line 1
    instance-of v0, p2, Lszh;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    move-object v0, p2

    .line 6
    check-cast v0, Lszh;

    .line 7
    .line 8
    iget v1, v0, Lszh;->c:I

    .line 9
    .line 10
    const/high16 v2, -0x80000000

    .line 11
    .line 12
    and-int v3, v1, v2

    .line 13
    .line 14
    if-eqz v3, :cond_0

    .line 15
    .line 16
    sub-int/2addr v1, v2

    .line 17
    iput v1, v0, Lszh;->c:I

    .line 18
    .line 19
    goto :goto_0

    .line 20
    :cond_0
    new-instance v0, Lszh;

    .line 21
    .line 22
    invoke-direct {v0, p0, p2}, Lszh;-><init>(Lszi;Lacvx;)V

    .line 23
    .line 24
    .line 25
    :goto_0
    iget-object p2, v0, Lszh;->a:Ljava/lang/Object;

    .line 26
    .line 27
    sget-object v1, Lacwf;->a:Lacwf;

    .line 28
    .line 29
    iget v2, v0, Lszh;->c:I

    .line 30
    .line 31
    const/4 v3, 0x1

    .line 32
    if-eqz v2, :cond_2

    .line 33
    .line 34
    if-ne v2, v3, :cond_1

    .line 35
    .line 36
    iget-object p1, v0, Lszh;->d:Lesx;

    .line 37
    .line 38
    invoke-static {p2}, Lacsp;->P(Ljava/lang/Object;)V

    .line 39
    .line 40
    .line 41
    goto :goto_1

    .line 42
    :cond_1
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 43
    .line 44
    const-string p1, "call to \'resume\' before \'invoke\' with coroutine"

    .line 45
    .line 46
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 47
    .line 48
    .line 49
    throw p0

    .line 50
    :cond_2
    invoke-static {p2}, Lacsp;->P(Ljava/lang/Object;)V

    .line 51
    .line 52
    .line 53
    iput-object p1, v0, Lszh;->d:Lesx;

    .line 54
    .line 55
    iput v3, v0, Lszh;->c:I

    .line 56
    .line 57
    invoke-virtual {p0, p1, v0}, Lszi;->b(Lesx;Lacvx;)Ljava/lang/Object;

    .line 58
    .line 59
    .line 60
    move-result-object p2

    .line 61
    if-eq p2, v1, :cond_7

    .line 62
    .line 63
    :goto_1
    iget-object v0, p0, Lszi;->k:Lucg;

    .line 64
    .line 65
    check-cast p2, Ljava/util/Map;

    .line 66
    .line 67
    invoke-virtual {v0, p1}, Lucg;->i(Lesx;)Ljava/util/Locale;

    .line 68
    .line 69
    .line 70
    move-result-object v1

    .line 71
    invoke-interface {p2, v1}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 72
    .line 73
    .line 74
    move-result-object v1

    .line 75
    check-cast v1, Lkxh;

    .line 76
    .line 77
    if-nez v1, :cond_3

    .line 78
    .line 79
    iget-object v1, p0, Lszi;->g:Lxhg;

    .line 80
    .line 81
    invoke-virtual {v1}, Lxgw;->d()Lxhu;

    .line 82
    .line 83
    .line 84
    move-result-object v1

    .line 85
    const/16 v2, 0x59

    .line 86
    .line 87
    const-string v4, "LimitedFeaturesEligibilityChecker.kt"

    .line 88
    .line 89
    const-string v5, "com/google/android/libraries/inputmethod/voice/smartdictation/service/keyboardstate/LimitedFeaturesEligibilityChecker"

    .line 90
    .line 91
    const-string v6, "getLimitedFeaturesDictationEligibilityMessage"

    .line 92
    .line 93
    invoke-interface {v1, v5, v6, v2, v4}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 94
    .line 95
    .line 96
    move-result-object v1

    .line 97
    check-cast v1, Lxhd;

    .line 98
    .line 99
    invoke-virtual {v0, p1}, Lucg;->i(Lesx;)Ljava/util/Locale;

    .line 100
    .line 101
    .line 102
    move-result-object v0

    .line 103
    invoke-direct {p0}, Lszi;->e()Luui;

    .line 104
    .line 105
    .line 106
    move-result-object v2

    .line 107
    const-string v4, "No eligibility value for limited-features dictation locale: %s. workprofile=%s [SD]"

    .line 108
    .line 109
    invoke-interface {v1, v4, v0, v2}, Lxhd;->I(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 110
    .line 111
    .line 112
    sget-object v1, Lkxh;->a:Lkxh;

    .line 113
    .line 114
    :cond_3
    iget-object p0, p0, Lszi;->j:Lvet;

    .line 115
    .line 116
    invoke-virtual {p0}, Lvet;->f()Z

    .line 117
    .line 118
    .line 119
    move-result p0

    .line 120
    invoke-static {p1, p0, v3}, Lsyz;->b(Lesx;ZZ)Lkxh;

    .line 121
    .line 122
    .line 123
    move-result-object p0

    .line 124
    sget-object p1, Lkxh;->b:Lkxh;

    .line 125
    .line 126
    if-ne v1, p1, :cond_4

    .line 127
    .line 128
    move-object v1, p0

    .line 129
    :cond_4
    invoke-interface {p2}, Ljava/util/Map;->entrySet()Ljava/util/Set;

    .line 130
    .line 131
    .line 132
    move-result-object p1

    .line 133
    const/16 p2, 0xa

    .line 134
    .line 135
    invoke-static {p1, p2}, Lzws;->aw(Ljava/lang/Iterable;I)I

    .line 136
    .line 137
    .line 138
    move-result p2

    .line 139
    invoke-static {p2}, Lzws;->Y(I)I

    .line 140
    .line 141
    .line 142
    move-result p2

    .line 143
    new-instance v0, Ljava/util/LinkedHashMap;

    .line 144
    .line 145
    const/16 v2, 0x10

    .line 146
    .line 147
    invoke-static {p2, v2}, Lacyo;->r(II)I

    .line 148
    .line 149
    .line 150
    move-result p2

    .line 151
    invoke-direct {v0, p2}, Ljava/util/LinkedHashMap;-><init>(I)V

    .line 152
    .line 153
    .line 154
    invoke-interface {p1}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 155
    .line 156
    .line 157
    move-result-object p1

    .line 158
    :goto_2
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 159
    .line 160
    .line 161
    move-result p2

    .line 162
    if-eqz p2, :cond_5

    .line 163
    .line 164
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 165
    .line 166
    .line 167
    move-result-object p2

    .line 168
    check-cast p2, Ljava/util/Map$Entry;

    .line 169
    .line 170
    invoke-interface {p2}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 171
    .line 172
    .line 173
    move-result-object v2

    .line 174
    check-cast v2, Ljava/util/Locale;

    .line 175
    .line 176
    invoke-interface {p2}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 177
    .line 178
    .line 179
    move-result-object p2

    .line 180
    check-cast p2, Lkxh;

    .line 181
    .line 182
    invoke-virtual {v2}, Ljava/util/Locale;->toLanguageTag()Ljava/lang/String;

    .line 183
    .line 184
    .line 185
    move-result-object v2

    .line 186
    new-instance v3, Lactk;

    .line 187
    .line 188
    invoke-direct {v3, v2, p2}, Lactk;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 189
    .line 190
    .line 191
    iget-object p2, v3, Lactk;->a:Ljava/lang/Object;

    .line 192
    .line 193
    iget-object v2, v3, Lactk;->b:Ljava/lang/Object;

    .line 194
    .line 195
    invoke-interface {v0, p2, v2}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 196
    .line 197
    .line 198
    goto :goto_2

    .line 199
    :cond_5
    sget-object p1, Lkyv;->a:Lkyv;

    .line 200
    .line 201
    invoke-virtual {p1}, Laaxe;->n()Laawz;

    .line 202
    .line 203
    .line 204
    move-result-object p1

    .line 205
    invoke-virtual {p1}, Laawz;->O()V

    .line 206
    .line 207
    .line 208
    iget-object p2, p1, Laawz;->b:Laaxe;

    .line 209
    .line 210
    check-cast p2, Lkyv;

    .line 211
    .line 212
    invoke-virtual {v1}, Lkxh;->a()I

    .line 213
    .line 214
    .line 215
    move-result v1

    .line 216
    iput v1, p2, Lkyv;->b:I

    .line 217
    .line 218
    invoke-virtual {p1}, Laawz;->O()V

    .line 219
    .line 220
    .line 221
    iget-object p2, p1, Laawz;->b:Laaxe;

    .line 222
    .line 223
    check-cast p2, Lkyv;

    .line 224
    .line 225
    invoke-virtual {p0}, Lkxh;->a()I

    .line 226
    .line 227
    .line 228
    move-result p0

    .line 229
    iput p0, p2, Lkyv;->c:I

    .line 230
    .line 231
    invoke-virtual {p1}, Laawz;->O()V

    .line 232
    .line 233
    .line 234
    iget-object p0, p1, Laawz;->b:Laaxe;

    .line 235
    .line 236
    check-cast p0, Lkyv;

    .line 237
    .line 238
    new-instance p2, Laaxt;

    .line 239
    .line 240
    iget-object v1, p0, Lkyv;->d:Laayf;

    .line 241
    .line 242
    iget-boolean v2, v1, Laayf;->b:Z

    .line 243
    .line 244
    if-nez v2, :cond_6

    .line 245
    .line 246
    invoke-virtual {v1}, Laayf;->a()Laayf;

    .line 247
    .line 248
    .line 249
    move-result-object v1

    .line 250
    iput-object v1, p0, Lkyv;->d:Laayf;

    .line 251
    .line 252
    :cond_6
    iget-object p0, p0, Lkyv;->d:Laayf;

    .line 253
    .line 254
    sget-object v1, Lkyv;->e:Laaxp;

    .line 255
    .line 256
    invoke-direct {p2, p0, v1}, Laaxt;-><init>(Ljava/util/Map;Laaxp;)V

    .line 257
    .line 258
    .line 259
    invoke-interface {p2, v0}, Ljava/util/Map;->putAll(Ljava/util/Map;)V

    .line 260
    .line 261
    .line 262
    invoke-virtual {p1}, Laawz;->J()Laaxe;

    .line 263
    .line 264
    .line 265
    move-result-object v1

    .line 266
    const-string p0, "build(...)"

    .line 267
    .line 268
    invoke-static {v1, p0}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 269
    .line 270
    .line 271
    :cond_7
    return-object v1
.end method
