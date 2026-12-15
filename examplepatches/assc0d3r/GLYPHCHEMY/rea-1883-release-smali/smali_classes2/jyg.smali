.class public final Ljyg;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljyh;


# static fields
.field public static final a:Lxhg;

.field private static final h:Locc;


# instance fields
.field public final b:Landroid/content/Context;

.field public final c:Lqhw;

.field public final d:Ljyw;

.field public final e:Ljzn;

.field public f:Ljyy;

.field public g:Lskw;

.field private final i:Lgdx;

.field private j:Ljyl;

.field private k:Ljava/lang/String;

.field private l:Ljava/util/function/Supplier;


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/spellchecker/GrammarCheckerDelegate"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Ljyg;->a:Lxhg;

    .line 8
    .line 9
    new-instance v0, Locc;

    .line 10
    .line 11
    const-string v1, "SpellChecker"

    .line 12
    .line 13
    invoke-direct {v0, v1}, Locc;-><init>(Ljava/lang/String;)V

    .line 14
    .line 15
    .line 16
    sput-object v0, Ljyg;->h:Locc;

    .line 17
    .line 18
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Lqhw;Lgdx;Ljyw;Ljzn;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Ljyg;->b:Landroid/content/Context;

    .line 5
    .line 6
    iput-object p2, p0, Ljyg;->c:Lqhw;

    .line 7
    .line 8
    iput-object p3, p0, Ljyg;->i:Lgdx;

    .line 9
    .line 10
    iput-object p4, p0, Ljyg;->d:Ljyw;

    .line 11
    .line 12
    iput-object p5, p0, Ljyg;->e:Ljzn;

    .line 13
    .line 14
    return-void
.end method

.method private final d(Ljyy;Ljava/lang/CharSequence;Z)Ljava/util/List;
    .locals 10

    .line 1
    invoke-static {}, La$$ExternalSyntheticApiModelOutline1;->m$2()Landroid/icu/text/BreakIterator;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    invoke-interface {p2}, Ljava/lang/CharSequence;->toString()Ljava/lang/String;

    .line 6
    .line 7
    .line 8
    move-result-object v1

    .line 9
    invoke-static {v0, v1}, La$$ExternalSyntheticApiModelOutline1;->m(Landroid/icu/text/BreakIterator;Ljava/lang/String;)V

    .line 10
    .line 11
    .line 12
    invoke-static {v0}, La$$ExternalSyntheticApiModelOutline1;->m$3(Landroid/icu/text/BreakIterator;)I

    .line 13
    .line 14
    .line 15
    move-result v1

    .line 16
    new-instance v2, Ljava/util/ArrayList;

    .line 17
    .line 18
    invoke-direct {v2}, Ljava/util/ArrayList;-><init>()V

    .line 19
    .line 20
    .line 21
    iget-object p0, p0, Ljyg;->j:Ljyl;

    .line 22
    .line 23
    invoke-static {v0}, La$$ExternalSyntheticApiModelOutline1;->m$2(Landroid/icu/text/BreakIterator;)I

    .line 24
    .line 25
    .line 26
    move-result v3

    .line 27
    move v9, v3

    .line 28
    move v3, v1

    .line 29
    move v1, v9

    .line 30
    :goto_0
    const/4 v4, -0x1

    .line 31
    if-eq v1, v4, :cond_4

    .line 32
    .line 33
    invoke-interface {p2, v3, v1}, Ljava/lang/CharSequence;->subSequence(II)Ljava/lang/CharSequence;

    .line 34
    .line 35
    .line 36
    move-result-object v4

    .line 37
    if-eqz p0, :cond_0

    .line 38
    .line 39
    invoke-interface {v4}, Ljava/lang/CharSequence;->toString()Ljava/lang/String;

    .line 40
    .line 41
    .line 42
    move-result-object v5

    .line 43
    invoke-virtual {p0, v5}, Ljyl;->f(Ljava/lang/String;)Z

    .line 44
    .line 45
    .line 46
    move-result v5

    .line 47
    if-nez v5, :cond_3

    .line 48
    .line 49
    :cond_0
    const/4 v5, 0x0

    .line 50
    if-nez v3, :cond_2

    .line 51
    .line 52
    if-eqz p3, :cond_1

    .line 53
    .line 54
    const/4 v3, 0x1

    .line 55
    move v6, v5

    .line 56
    goto :goto_1

    .line 57
    :cond_1
    move v3, v5

    .line 58
    move v6, v3

    .line 59
    goto :goto_1

    .line 60
    :cond_2
    move v6, v3

    .line 61
    move v3, v5

    .line 62
    :goto_1
    invoke-interface {p1, v4, v3}, Ljyy;->b(Ljava/lang/CharSequence;Z)Lwyx;

    .line 63
    .line 64
    .line 65
    move-result-object v3

    .line 66
    invoke-interface {v3}, Ljava/util/List;->size()I

    .line 67
    .line 68
    .line 69
    move-result v4

    .line 70
    :goto_2
    if-ge v5, v4, :cond_3

    .line 71
    .line 72
    invoke-interface {v3, v5}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 73
    .line 74
    .line 75
    move-result-object v7

    .line 76
    check-cast v7, Lni;

    .line 77
    .line 78
    new-instance v8, Ljyx;

    .line 79
    .line 80
    invoke-direct {v8}, Ljyx;-><init>()V

    .line 81
    .line 82
    .line 83
    invoke-virtual {v8, v7}, Ljyx;->h(Lni;)V

    .line 84
    .line 85
    .line 86
    invoke-virtual {v8, v6}, Ljyx;->a(I)V

    .line 87
    .line 88
    .line 89
    invoke-virtual {v8}, Ljyx;->g()Lni;

    .line 90
    .line 91
    .line 92
    move-result-object v7

    .line 93
    invoke-interface {v2, v7}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 94
    .line 95
    .line 96
    add-int/lit8 v5, v5, 0x1

    .line 97
    .line 98
    goto :goto_2

    .line 99
    :cond_3
    invoke-static {v0}, La$$ExternalSyntheticApiModelOutline1;->m$2(Landroid/icu/text/BreakIterator;)I

    .line 100
    .line 101
    .line 102
    move-result v3

    .line 103
    move v9, v3

    .line 104
    move v3, v1

    .line 105
    move v1, v9

    .line 106
    goto :goto_0

    .line 107
    :cond_4
    return-object v2
.end method

.method private static e(Landroid/view/textservice/SuggestionsInfo;)Z
    .locals 1

    .line 1
    invoke-virtual {p0}, Landroid/view/textservice/SuggestionsInfo;->getSuggestionsAttributes()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    and-int/lit8 v0, v0, 0x2

    .line 6
    .line 7
    if-eqz v0, :cond_0

    .line 8
    .line 9
    invoke-virtual {p0}, Landroid/view/textservice/SuggestionsInfo;->getSuggestionsCount()I

    .line 10
    .line 11
    .line 12
    move-result p0

    .line 13
    if-lez p0, :cond_0

    .line 14
    .line 15
    const/4 p0, 0x1

    .line 16
    goto :goto_0

    .line 17
    :cond_0
    const/4 p0, 0x0

    .line 18
    :goto_0
    return p0
.end method


# virtual methods
.method public final a([Landroid/view/textservice/TextInfo;Ljava/lang/String;Ljyl;Ljava/util/function/Supplier;)V
    .locals 6

    .line 1
    iput-object p3, p0, Ljyg;->j:Ljyl;

    .line 2
    .line 3
    iput-object p2, p0, Ljyg;->k:Ljava/lang/String;

    .line 4
    .line 5
    iput-object p4, p0, Ljyg;->l:Ljava/util/function/Supplier;

    .line 6
    .line 7
    const/4 p2, 0x0

    .line 8
    iput-object p2, p0, Ljyg;->g:Lskw;

    .line 9
    .line 10
    invoke-static {}, Lpmj;->d()Landroid/view/inputmethod/EditorInfo;

    .line 11
    .line 12
    .line 13
    move-result-object p3

    .line 14
    if-nez p3, :cond_0

    .line 15
    .line 16
    invoke-static {}, Lpmj;->a()Landroid/view/inputmethod/EditorInfo;

    .line 17
    .line 18
    .line 19
    move-result-object p3

    .line 20
    :cond_0
    const/4 p4, 0x0

    .line 21
    if-eqz p3, :cond_1

    .line 22
    .line 23
    invoke-static {p3}, Lodi;->ab(Landroid/view/inputmethod/EditorInfo;)Z

    .line 24
    .line 25
    .line 26
    move-result p3

    .line 27
    if-nez p3, :cond_4

    .line 28
    .line 29
    :cond_1
    array-length p3, p1

    .line 30
    move v0, p4

    .line 31
    move v1, v0

    .line 32
    :goto_0
    if-ge v0, p3, :cond_3

    .line 33
    .line 34
    aget-object v2, p1, v0

    .line 35
    .line 36
    if-eqz v2, :cond_2

    .line 37
    .line 38
    invoke-virtual {v2}, Landroid/view/textservice/TextInfo;->getCharSequence()Ljava/lang/CharSequence;

    .line 39
    .line 40
    .line 41
    move-result-object v2

    .line 42
    if-eqz v2, :cond_2

    .line 43
    .line 44
    invoke-interface {v2}, Ljava/lang/CharSequence;->length()I

    .line 45
    .line 46
    .line 47
    move-result v2

    .line 48
    add-int/2addr v1, v2

    .line 49
    :cond_2
    add-int/lit8 v0, v0, 0x1

    .line 50
    .line 51
    goto :goto_0

    .line 52
    :cond_3
    const/16 p3, 0x172

    .line 53
    .line 54
    if-le v1, p3, :cond_8

    .line 55
    .line 56
    :cond_4
    sget-object p3, Ljyp;->e:Lomh;

    .line 57
    .line 58
    invoke-interface {p3}, Lomh;->g()Ljava/lang/Object;

    .line 59
    .line 60
    .line 61
    move-result-object p3

    .line 62
    check-cast p3, Ljava/lang/Boolean;

    .line 63
    .line 64
    invoke-virtual {p3}, Ljava/lang/Boolean;->booleanValue()Z

    .line 65
    .line 66
    .line 67
    move-result p3

    .line 68
    if-eqz p3, :cond_12

    .line 69
    .line 70
    sget-object p3, Lrhy;->d:Lomh;

    .line 71
    .line 72
    invoke-interface {p3}, Lomh;->g()Ljava/lang/Object;

    .line 73
    .line 74
    .line 75
    move-result-object p3

    .line 76
    check-cast p3, Ljava/lang/Long;

    .line 77
    .line 78
    invoke-virtual {p3}, Ljava/lang/Long;->longValue()J

    .line 79
    .line 80
    .line 81
    move-result-wide v0

    .line 82
    const-wide/16 v2, 0x0

    .line 83
    .line 84
    cmp-long p3, v0, v2

    .line 85
    .line 86
    if-lez p3, :cond_8

    .line 87
    .line 88
    invoke-static {}, Lpmj;->a()Landroid/view/inputmethod/EditorInfo;

    .line 89
    .line 90
    .line 91
    move-result-object p3

    .line 92
    if-eqz p3, :cond_5

    .line 93
    .line 94
    invoke-static {p3}, Lodi;->n(Landroid/view/inputmethod/EditorInfo;)Ljava/lang/String;

    .line 95
    .line 96
    .line 97
    move-result-object p3

    .line 98
    goto :goto_1

    .line 99
    :cond_5
    move-object p3, p2

    .line 100
    :goto_1
    if-eqz p3, :cond_6

    .line 101
    .line 102
    invoke-static {p3}, Lodi;->z(Ljava/lang/String;)Z

    .line 103
    .line 104
    .line 105
    move-result v2

    .line 106
    if-nez v2, :cond_7

    .line 107
    .line 108
    :cond_6
    move-object p3, p2

    .line 109
    :cond_7
    iget-object v2, p0, Ljyg;->b:Landroid/content/Context;

    .line 110
    .line 111
    invoke-static {v2, p3}, Lsle;->c(Landroid/content/Context;Ljava/lang/String;)J

    .line 112
    .line 113
    .line 114
    move-result-wide v2

    .line 115
    cmp-long p3, v2, v0

    .line 116
    .line 117
    if-ltz p3, :cond_12

    .line 118
    .line 119
    :cond_8
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 120
    .line 121
    .line 122
    move-result-object p3

    .line 123
    const-class v0, Lghi;

    .line 124
    .line 125
    invoke-virtual {p3, v0}, Lqpm;->b(Ljava/lang/Class;)Lqpi;

    .line 126
    .line 127
    .line 128
    move-result-object p3

    .line 129
    check-cast p3, Lghi;

    .line 130
    .line 131
    if-eqz p3, :cond_9

    .line 132
    .line 133
    invoke-virtual {p3}, Lghi;->a()Z

    .line 134
    .line 135
    .line 136
    move-result p3

    .line 137
    if-nez p3, :cond_12

    .line 138
    .line 139
    :cond_9
    sget-object p3, Ljyu;->a:Lomh;

    .line 140
    .line 141
    invoke-interface {p3}, Lomh;->g()Ljava/lang/Object;

    .line 142
    .line 143
    .line 144
    move-result-object p3

    .line 145
    check-cast p3, Ljava/lang/Boolean;

    .line 146
    .line 147
    invoke-virtual {p3}, Ljava/lang/Boolean;->booleanValue()Z

    .line 148
    .line 149
    .line 150
    move-result p3

    .line 151
    if-eqz p3, :cond_12

    .line 152
    .line 153
    iget-object p3, p0, Ljyg;->b:Landroid/content/Context;

    .line 154
    .line 155
    invoke-static {p3}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 156
    .line 157
    .line 158
    move-result-object v0

    .line 159
    const v1, 0x7f140948

    .line 160
    .line 161
    .line 162
    invoke-virtual {v0, v1, p4}, Lcgm;->x(IZ)Z

    .line 163
    .line 164
    .line 165
    move-result v0

    .line 166
    if-eqz v0, :cond_12

    .line 167
    .line 168
    invoke-static {}, Lpjv;->c()Z

    .line 169
    .line 170
    .line 171
    move-result v0

    .line 172
    if-eqz v0, :cond_10

    .line 173
    .line 174
    invoke-static {p3}, Lpiq;->F(Landroid/content/Context;)Lpiq;

    .line 175
    .line 176
    .line 177
    invoke-static {}, Laakf;->l()Lpho;

    .line 178
    .line 179
    .line 180
    move-result-object p3

    .line 181
    if-eqz p3, :cond_11

    .line 182
    .line 183
    invoke-interface {p3}, Lpho;->j()Lxaf;

    .line 184
    .line 185
    .line 186
    move-result-object v0

    .line 187
    invoke-static {v0}, Lpjh;->aZ(Ljava/util/Collection;)Z

    .line 188
    .line 189
    .line 190
    move-result v1

    .line 191
    if-eqz v1, :cond_a

    .line 192
    .line 193
    invoke-interface {p3}, Lpho;->i()Lskw;

    .line 194
    .line 195
    .line 196
    move-result-object p2

    .line 197
    goto/16 :goto_4

    .line 198
    .line 199
    :cond_a
    iget-object v1, p0, Ljyg;->i:Lgdx;

    .line 200
    .line 201
    if-eqz v1, :cond_11

    .line 202
    .line 203
    invoke-interface {v1}, Lgdx;->isLanguageIdentifierLoaded()Z

    .line 204
    .line 205
    .line 206
    move-result v2

    .line 207
    if-nez v2, :cond_b

    .line 208
    .line 209
    const/4 p1, 0x1

    .line 210
    invoke-interface {v1, p1}, Lgdx;->loadLanguageIdentifierAsync(Z)Lycb;

    .line 211
    .line 212
    .line 213
    goto/16 :goto_4

    .line 214
    .line 215
    :cond_b
    aget-object p1, p1, p4

    .line 216
    .line 217
    invoke-virtual {p1}, Landroid/view/textservice/TextInfo;->getText()Ljava/lang/String;

    .line 218
    .line 219
    .line 220
    move-result-object p1

    .line 221
    invoke-interface {v1, p1}, Lgdx;->identifyLanguagesAndGetMap(Ljava/lang/String;)Ljava/util/Map;

    .line 222
    .line 223
    .line 224
    move-result-object p1

    .line 225
    invoke-interface {p1}, Ljava/util/Map;->entrySet()Ljava/util/Set;

    .line 226
    .line 227
    .line 228
    move-result-object p1

    .line 229
    invoke-interface {p1}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 230
    .line 231
    .line 232
    move-result-object p1

    .line 233
    const/4 p4, 0x0

    .line 234
    move-object v1, p2

    .line 235
    :goto_2
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 236
    .line 237
    .line 238
    move-result v2

    .line 239
    if-eqz v2, :cond_d

    .line 240
    .line 241
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 242
    .line 243
    .line 244
    move-result-object v2

    .line 245
    check-cast v2, Ljava/util/Map$Entry;

    .line 246
    .line 247
    invoke-interface {v2}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 248
    .line 249
    .line 250
    move-result-object v3

    .line 251
    check-cast v3, Ljava/lang/Float;

    .line 252
    .line 253
    invoke-virtual {v3}, Ljava/lang/Float;->floatValue()F

    .line 254
    .line 255
    .line 256
    move-result v3

    .line 257
    cmpl-float v3, v3, p4

    .line 258
    .line 259
    if-lez v3, :cond_c

    .line 260
    .line 261
    invoke-interface {v2}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 262
    .line 263
    .line 264
    move-result-object p4

    .line 265
    move-object v1, p4

    .line 266
    check-cast v1, Ljava/lang/String;

    .line 267
    .line 268
    invoke-interface {v2}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 269
    .line 270
    .line 271
    move-result-object p4

    .line 272
    check-cast p4, Ljava/lang/Float;

    .line 273
    .line 274
    invoke-virtual {p4}, Ljava/lang/Float;->floatValue()F

    .line 275
    .line 276
    .line 277
    move-result p4

    .line 278
    :cond_c
    goto :goto_2

    .line 279
    :cond_d
    float-to-double v2, p4

    .line 280
    const-wide v4, 0x3fe6666666666666L    # 0.7

    .line 281
    .line 282
    .line 283
    .line 284
    .line 285
    cmpg-double p1, v2, v4

    .line 286
    .line 287
    if-ltz p1, :cond_11

    .line 288
    .line 289
    invoke-interface {p3}, Lpho;->i()Lskw;

    .line 290
    .line 291
    .line 292
    move-result-object p1

    .line 293
    iget-object p1, p1, Lskw;->g:Ljava/lang/String;

    .line 294
    .line 295
    invoke-static {v1, p1}, Landroid/text/TextUtils;->equals(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Z

    .line 296
    .line 297
    .line 298
    move-result p1

    .line 299
    if-eqz p1, :cond_e

    .line 300
    .line 301
    invoke-interface {p3}, Lpho;->i()Lskw;

    .line 302
    .line 303
    .line 304
    move-result-object p2

    .line 305
    goto :goto_4

    .line 306
    :cond_e
    invoke-virtual {v0}, Lxaf;->k()Lxfo;

    .line 307
    .line 308
    .line 309
    move-result-object p1

    .line 310
    :goto_3
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 311
    .line 312
    .line 313
    move-result p3

    .line 314
    if-eqz p3, :cond_11

    .line 315
    .line 316
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 317
    .line 318
    .line 319
    move-result-object p3

    .line 320
    check-cast p3, Lskw;

    .line 321
    .line 322
    iget-object p4, p3, Lskw;->g:Ljava/lang/String;

    .line 323
    .line 324
    invoke-static {v1, p4}, Landroid/text/TextUtils;->equals(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Z

    .line 325
    .line 326
    .line 327
    move-result p4

    .line 328
    if-eqz p4, :cond_f

    .line 329
    .line 330
    move-object p2, p3

    .line 331
    goto :goto_4

    .line 332
    :cond_f
    goto :goto_3

    .line 333
    :cond_10
    iget-object p1, p0, Ljyg;->k:Ljava/lang/String;

    .line 334
    .line 335
    invoke-static {p1}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 336
    .line 337
    .line 338
    move-result p1

    .line 339
    if-nez p1, :cond_11

    .line 340
    .line 341
    iget-object p1, p0, Ljyg;->k:Ljava/lang/String;

    .line 342
    .line 343
    invoke-static {p1}, Lskw;->f(Ljava/lang/String;)Lskw;

    .line 344
    .line 345
    .line 346
    move-result-object p2

    .line 347
    :cond_11
    :goto_4
    if-eqz p2, :cond_12

    .line 348
    .line 349
    iget-object p1, p2, Lskw;->g:Ljava/lang/String;

    .line 350
    .line 351
    if-eqz p1, :cond_12

    .line 352
    .line 353
    iput-object p2, p0, Ljyg;->g:Lskw;

    .line 354
    .line 355
    iget-object p1, p0, Ljyg;->e:Ljzn;

    .line 356
    .line 357
    iput-object p2, p1, Ljzn;->e:Lskw;

    .line 358
    .line 359
    invoke-virtual {p1}, Ljzn;->c()V

    .line 360
    .line 361
    .line 362
    sget-object p1, Ljyg;->h:Locc;

    .line 363
    .line 364
    iget-object p0, p0, Ljyg;->g:Lskw;

    .line 365
    .line 366
    const-string p2, "grammar checker enabled: %s"

    .line 367
    .line 368
    invoke-virtual {p1, p2, p0}, Locc;->b(Ljava/lang/String;Ljava/lang/Object;)V

    .line 369
    .line 370
    .line 371
    :cond_12
    return-void
.end method

.method public final b()V
    .locals 1

    .line 1
    iget-object v0, p0, Ljyg;->f:Ljyy;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-interface {v0}, Ljyy;->close()V

    .line 6
    .line 7
    .line 8
    :cond_0
    const/4 v0, 0x0

    .line 9
    iput-object v0, p0, Ljyg;->f:Ljyy;

    .line 10
    .line 11
    return-void
.end method

.method public final c([Landroid/view/textservice/TextInfo;[Landroid/view/textservice/SentenceSuggestionsInfo;Ljyy;I)[Landroid/view/textservice/SentenceSuggestionsInfo;
    .locals 22

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v1, p1

    .line 4
    .line 5
    move-object/from16 v2, p3

    .line 6
    .line 7
    move/from16 v3, p4

    .line 8
    .line 9
    if-nez v2, :cond_0

    .line 10
    .line 11
    return-object p2

    .line 12
    :cond_0
    array-length v4, v1

    .line 13
    new-array v5, v4, [Landroid/view/textservice/SentenceSuggestionsInfo;

    .line 14
    .line 15
    const/4 v6, 0x0

    .line 16
    move v7, v6

    .line 17
    :goto_0
    if-ge v7, v4, :cond_19

    .line 18
    .line 19
    sget-object v8, Ljyu;->c:Lomh;

    .line 20
    .line 21
    invoke-interface {v8}, Lomh;->g()Ljava/lang/Object;

    .line 22
    .line 23
    .line 24
    move-result-object v8

    .line 25
    check-cast v8, Ljava/lang/Boolean;

    .line 26
    .line 27
    invoke-virtual {v8}, Ljava/lang/Boolean;->booleanValue()Z

    .line 28
    .line 29
    .line 30
    move-result v8

    .line 31
    const/4 v9, 0x1

    .line 32
    if-eqz v8, :cond_9

    .line 33
    .line 34
    if-ne v3, v9, :cond_9

    .line 35
    .line 36
    aget-object v8, v1, v7

    .line 37
    .line 38
    invoke-virtual {v8}, Landroid/view/textservice/TextInfo;->getCharSequence()Ljava/lang/CharSequence;

    .line 39
    .line 40
    .line 41
    move-result-object v8

    .line 42
    if-nez v7, :cond_1

    .line 43
    .line 44
    move v10, v9

    .line 45
    goto :goto_1

    .line 46
    :cond_1
    move v10, v6

    .line 47
    :goto_1
    aget-object v11, p2, v7

    .line 48
    .line 49
    move v12, v6

    .line 50
    :goto_2
    invoke-virtual {v11}, Landroid/view/textservice/SentenceSuggestionsInfo;->getSuggestionsCount()I

    .line 51
    .line 52
    .line 53
    move-result v13

    .line 54
    if-ge v12, v13, :cond_8

    .line 55
    .line 56
    invoke-virtual {v11, v12}, Landroid/view/textservice/SentenceSuggestionsInfo;->getSuggestionsInfoAt(I)Landroid/view/textservice/SuggestionsInfo;

    .line 57
    .line 58
    .line 59
    move-result-object v13

    .line 60
    invoke-static {v13}, Ljyg;->e(Landroid/view/textservice/SuggestionsInfo;)Z

    .line 61
    .line 62
    .line 63
    move-result v13

    .line 64
    if-eqz v13, :cond_7

    .line 65
    .line 66
    new-instance v12, Ljava/util/HashMap;

    .line 67
    .line 68
    invoke-direct {v12}, Ljava/util/HashMap;-><init>()V

    .line 69
    .line 70
    .line 71
    new-instance v13, Ljava/lang/StringBuilder;

    .line 72
    .line 73
    invoke-direct {v13}, Ljava/lang/StringBuilder;-><init>()V

    .line 74
    .line 75
    .line 76
    invoke-virtual {v13}, Ljava/lang/StringBuilder;->length()I

    .line 77
    .line 78
    .line 79
    move-result v14

    .line 80
    invoke-static {v14}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 81
    .line 82
    .line 83
    move-result-object v14

    .line 84
    invoke-static {v6}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 85
    .line 86
    .line 87
    move-result-object v15

    .line 88
    invoke-interface {v12, v14, v15}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 89
    .line 90
    .line 91
    move v14, v6

    .line 92
    move v15, v14

    .line 93
    :goto_3
    invoke-virtual {v11}, Landroid/view/textservice/SentenceSuggestionsInfo;->getSuggestionsCount()I

    .line 94
    .line 95
    .line 96
    move-result v9

    .line 97
    if-ge v14, v9, :cond_4

    .line 98
    .line 99
    invoke-virtual {v11, v14}, Landroid/view/textservice/SentenceSuggestionsInfo;->getOffsetAt(I)I

    .line 100
    .line 101
    .line 102
    move-result v9

    .line 103
    if-le v9, v15, :cond_2

    .line 104
    .line 105
    invoke-virtual {v13, v8, v15, v9}, Ljava/lang/StringBuilder;->append(Ljava/lang/CharSequence;II)Ljava/lang/StringBuilder;

    .line 106
    .line 107
    .line 108
    invoke-virtual {v13}, Ljava/lang/StringBuilder;->length()I

    .line 109
    .line 110
    .line 111
    move-result v15

    .line 112
    invoke-static {v15}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 113
    .line 114
    .line 115
    move-result-object v15

    .line 116
    invoke-static {v9}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 117
    .line 118
    .line 119
    move-result-object v6

    .line 120
    invoke-interface {v12, v15, v6}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 121
    .line 122
    .line 123
    move v15, v9

    .line 124
    :cond_2
    invoke-virtual {v11, v14}, Landroid/view/textservice/SentenceSuggestionsInfo;->getLengthAt(I)I

    .line 125
    .line 126
    .line 127
    move-result v6

    .line 128
    add-int/2addr v6, v15

    .line 129
    invoke-virtual {v11, v14}, Landroid/view/textservice/SentenceSuggestionsInfo;->getSuggestionsInfoAt(I)Landroid/view/textservice/SuggestionsInfo;

    .line 130
    .line 131
    .line 132
    move-result-object v9

    .line 133
    invoke-static {v9}, Ljyg;->e(Landroid/view/textservice/SuggestionsInfo;)Z

    .line 134
    .line 135
    .line 136
    move-result v18

    .line 137
    const/4 v1, 0x0

    .line 138
    if-eqz v18, :cond_3

    .line 139
    .line 140
    invoke-virtual {v9, v1}, Landroid/view/textservice/SuggestionsInfo;->getSuggestionAt(I)Ljava/lang/String;

    .line 141
    .line 142
    .line 143
    move-result-object v9

    .line 144
    invoke-virtual {v13, v9}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 145
    .line 146
    .line 147
    invoke-virtual {v13}, Ljava/lang/StringBuilder;->length()I

    .line 148
    .line 149
    .line 150
    move-result v9

    .line 151
    invoke-static {v9}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 152
    .line 153
    .line 154
    move-result-object v9

    .line 155
    invoke-static {v6}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 156
    .line 157
    .line 158
    move-result-object v15

    .line 159
    invoke-interface {v12, v9, v15}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 160
    .line 161
    .line 162
    goto :goto_4

    .line 163
    :cond_3
    invoke-virtual {v13, v8, v15, v6}, Ljava/lang/StringBuilder;->append(Ljava/lang/CharSequence;II)Ljava/lang/StringBuilder;

    .line 164
    .line 165
    .line 166
    invoke-virtual {v13}, Ljava/lang/StringBuilder;->length()I

    .line 167
    .line 168
    .line 169
    move-result v9

    .line 170
    invoke-static {v9}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 171
    .line 172
    .line 173
    move-result-object v9

    .line 174
    invoke-static {v6}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 175
    .line 176
    .line 177
    move-result-object v15

    .line 178
    invoke-interface {v12, v9, v15}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 179
    .line 180
    .line 181
    :goto_4
    add-int/lit8 v14, v14, 0x1

    .line 182
    .line 183
    move v15, v6

    .line 184
    move v6, v1

    .line 185
    goto :goto_3

    .line 186
    :cond_4
    move v1, v6

    .line 187
    invoke-interface {v8}, Ljava/lang/CharSequence;->length()I

    .line 188
    .line 189
    .line 190
    move-result v6

    .line 191
    if-ge v15, v6, :cond_5

    .line 192
    .line 193
    invoke-interface {v8}, Ljava/lang/CharSequence;->length()I

    .line 194
    .line 195
    .line 196
    move-result v6

    .line 197
    invoke-virtual {v13, v8, v15, v6}, Ljava/lang/StringBuilder;->append(Ljava/lang/CharSequence;II)Ljava/lang/StringBuilder;

    .line 198
    .line 199
    .line 200
    invoke-virtual {v13}, Ljava/lang/StringBuilder;->length()I

    .line 201
    .line 202
    .line 203
    move-result v6

    .line 204
    invoke-static {v6}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 205
    .line 206
    .line 207
    move-result-object v6

    .line 208
    invoke-interface {v8}, Ljava/lang/CharSequence;->length()I

    .line 209
    .line 210
    .line 211
    move-result v8

    .line 212
    invoke-static {v8}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 213
    .line 214
    .line 215
    move-result-object v8

    .line 216
    invoke-interface {v12, v6, v8}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 217
    .line 218
    .line 219
    :cond_5
    invoke-direct {v0, v2, v13, v10}, Ljyg;->d(Ljyy;Ljava/lang/CharSequence;Z)Ljava/util/List;

    .line 220
    .line 221
    .line 222
    move-result-object v6

    .line 223
    move v8, v1

    .line 224
    :goto_5
    invoke-interface {v6}, Ljava/util/List;->size()I

    .line 225
    .line 226
    .line 227
    move-result v9

    .line 228
    if-ge v8, v9, :cond_b

    .line 229
    .line 230
    invoke-interface {v6, v8}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 231
    .line 232
    .line 233
    move-result-object v9

    .line 234
    check-cast v9, Lni;

    .line 235
    .line 236
    iget v10, v9, Lni;->a:I

    .line 237
    .line 238
    invoke-static {v10}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 239
    .line 240
    .line 241
    move-result-object v10

    .line 242
    invoke-interface {v12, v10}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 243
    .line 244
    .line 245
    move-result-object v10

    .line 246
    check-cast v10, Ljava/lang/Integer;

    .line 247
    .line 248
    iget v11, v9, Lni;->b:I

    .line 249
    .line 250
    invoke-static {v11}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 251
    .line 252
    .line 253
    move-result-object v11

    .line 254
    invoke-interface {v12, v11}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 255
    .line 256
    .line 257
    move-result-object v11

    .line 258
    check-cast v11, Ljava/lang/Integer;

    .line 259
    .line 260
    if-eqz v10, :cond_6

    .line 261
    .line 262
    if-eqz v11, :cond_6

    .line 263
    .line 264
    new-instance v13, Ljyx;

    .line 265
    .line 266
    invoke-direct {v13}, Ljyx;-><init>()V

    .line 267
    .line 268
    .line 269
    invoke-virtual {v13, v9}, Ljyx;->h(Lni;)V

    .line 270
    .line 271
    .line 272
    invoke-virtual {v10}, Ljava/lang/Integer;->intValue()I

    .line 273
    .line 274
    .line 275
    move-result v9

    .line 276
    iput v9, v13, Ljyx;->a:I

    .line 277
    .line 278
    invoke-virtual {v11}, Ljava/lang/Integer;->intValue()I

    .line 279
    .line 280
    .line 281
    move-result v9

    .line 282
    iput v9, v13, Ljyx;->b:I

    .line 283
    .line 284
    invoke-virtual {v13}, Ljyx;->g()Lni;

    .line 285
    .line 286
    .line 287
    move-result-object v9

    .line 288
    invoke-interface {v6, v8, v9}, Ljava/util/List;->set(ILjava/lang/Object;)Ljava/lang/Object;

    .line 289
    .line 290
    .line 291
    :cond_6
    add-int/lit8 v8, v8, 0x1

    .line 292
    .line 293
    goto :goto_5

    .line 294
    :cond_7
    add-int/lit8 v12, v12, 0x1

    .line 295
    .line 296
    goto/16 :goto_2

    .line 297
    .line 298
    :cond_8
    move v1, v6

    .line 299
    invoke-direct {v0, v2, v8, v10}, Ljyg;->d(Ljyy;Ljava/lang/CharSequence;Z)Ljava/util/List;

    .line 300
    .line 301
    .line 302
    move-result-object v6

    .line 303
    goto :goto_7

    .line 304
    :cond_9
    move v1, v6

    .line 305
    aget-object v6, p1, v7

    .line 306
    .line 307
    invoke-virtual {v6}, Landroid/view/textservice/TextInfo;->getCharSequence()Ljava/lang/CharSequence;

    .line 308
    .line 309
    .line 310
    move-result-object v6

    .line 311
    if-nez v7, :cond_a

    .line 312
    .line 313
    const/4 v8, 0x1

    .line 314
    goto :goto_6

    .line 315
    :cond_a
    move v8, v1

    .line 316
    :goto_6
    invoke-direct {v0, v2, v6, v8}, Ljyg;->d(Ljyy;Ljava/lang/CharSequence;Z)Ljava/util/List;

    .line 317
    .line 318
    .line 319
    move-result-object v6

    .line 320
    :cond_b
    :goto_7
    invoke-interface {v6}, Ljava/util/List;->isEmpty()Z

    .line 321
    .line 322
    .line 323
    move-result v8

    .line 324
    if-eqz v8, :cond_c

    .line 325
    .line 326
    aget-object v6, p2, v7

    .line 327
    .line 328
    aput-object v6, v5, v7

    .line 329
    .line 330
    move/from16 v20, v4

    .line 331
    .line 332
    goto/16 :goto_f

    .line 333
    .line 334
    :cond_c
    aget-object v8, p2, v7

    .line 335
    .line 336
    aget-object v9, p1, v7

    .line 337
    .line 338
    new-instance v10, Ljava/util/ArrayList;

    .line 339
    .line 340
    invoke-direct {v10}, Ljava/util/ArrayList;-><init>()V

    .line 341
    .line 342
    .line 343
    new-instance v11, Ljava/util/ArrayList;

    .line 344
    .line 345
    invoke-direct {v11}, Ljava/util/ArrayList;-><init>()V

    .line 346
    .line 347
    .line 348
    new-instance v12, Ljava/util/ArrayList;

    .line 349
    .line 350
    invoke-direct {v12}, Ljava/util/ArrayList;-><init>()V

    .line 351
    .line 352
    .line 353
    invoke-interface {v6}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 354
    .line 355
    .line 356
    move-result-object v6

    .line 357
    move v13, v1

    .line 358
    :goto_8
    invoke-interface {v6}, Ljava/util/Iterator;->hasNext()Z

    .line 359
    .line 360
    .line 361
    move-result v14

    .line 362
    if-eqz v14, :cond_17

    .line 363
    .line 364
    invoke-interface {v6}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 365
    .line 366
    .line 367
    move-result-object v14

    .line 368
    check-cast v14, Lni;

    .line 369
    .line 370
    :goto_9
    invoke-virtual {v8}, Landroid/view/textservice/SentenceSuggestionsInfo;->getSuggestionsCount()I

    .line 371
    .line 372
    .line 373
    move-result v15

    .line 374
    const/16 v17, -0x1

    .line 375
    .line 376
    if-ge v13, v15, :cond_d

    .line 377
    .line 378
    invoke-virtual {v8, v13}, Landroid/view/textservice/SentenceSuggestionsInfo;->getOffsetAt(I)I

    .line 379
    .line 380
    .line 381
    move-result v15

    .line 382
    iget v1, v14, Lni;->a:I

    .line 383
    .line 384
    if-ge v15, v1, :cond_d

    .line 385
    .line 386
    invoke-virtual {v8, v13}, Landroid/view/textservice/SentenceSuggestionsInfo;->getSuggestionsInfoAt(I)Landroid/view/textservice/SuggestionsInfo;

    .line 387
    .line 388
    .line 389
    move-result-object v1

    .line 390
    invoke-virtual {v10, v1}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 391
    .line 392
    .line 393
    invoke-virtual {v8, v13}, Landroid/view/textservice/SentenceSuggestionsInfo;->getOffsetAt(I)I

    .line 394
    .line 395
    .line 396
    move-result v1

    .line 397
    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 398
    .line 399
    .line 400
    move-result-object v1

    .line 401
    invoke-virtual {v11, v1}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 402
    .line 403
    .line 404
    invoke-virtual {v8, v13}, Landroid/view/textservice/SentenceSuggestionsInfo;->getLengthAt(I)I

    .line 405
    .line 406
    .line 407
    move-result v1

    .line 408
    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 409
    .line 410
    .line 411
    move-result-object v1

    .line 412
    invoke-virtual {v12, v1}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 413
    .line 414
    .line 415
    add-int/lit8 v13, v13, 0x1

    .line 416
    .line 417
    goto :goto_9

    .line 418
    :cond_d
    move v15, v13

    .line 419
    move/from16 v1, v17

    .line 420
    .line 421
    const/16 v17, 0x0

    .line 422
    .line 423
    :goto_a
    invoke-virtual {v8}, Landroid/view/textservice/SentenceSuggestionsInfo;->getSuggestionsCount()I

    .line 424
    .line 425
    .line 426
    move-result v2

    .line 427
    const/16 v19, 0x2

    .line 428
    .line 429
    if-ge v15, v2, :cond_10

    .line 430
    .line 431
    invoke-virtual {v8, v15}, Landroid/view/textservice/SentenceSuggestionsInfo;->getOffsetAt(I)I

    .line 432
    .line 433
    .line 434
    move-result v2

    .line 435
    move/from16 v20, v4

    .line 436
    .line 437
    iget v4, v14, Lni;->b:I

    .line 438
    .line 439
    if-ge v2, v4, :cond_11

    .line 440
    .line 441
    invoke-virtual {v8, v15}, Landroid/view/textservice/SentenceSuggestionsInfo;->getSuggestionsInfoAt(I)Landroid/view/textservice/SuggestionsInfo;

    .line 442
    .line 443
    .line 444
    move-result-object v2

    .line 445
    invoke-virtual {v2}, Landroid/view/textservice/SuggestionsInfo;->getSuggestionsAttributes()I

    .line 446
    .line 447
    .line 448
    move-result v2

    .line 449
    and-int/lit8 v2, v2, 0x2

    .line 450
    .line 451
    if-eqz v2, :cond_f

    .line 452
    .line 453
    invoke-virtual {v8, v15}, Landroid/view/textservice/SentenceSuggestionsInfo;->getOffsetAt(I)I

    .line 454
    .line 455
    .line 456
    move-result v2

    .line 457
    move/from16 v21, v4

    .line 458
    .line 459
    iget v4, v14, Lni;->a:I

    .line 460
    .line 461
    if-ne v2, v4, :cond_e

    .line 462
    .line 463
    invoke-virtual {v8, v15}, Landroid/view/textservice/SentenceSuggestionsInfo;->getLengthAt(I)I

    .line 464
    .line 465
    .line 466
    move-result v2

    .line 467
    sub-int v4, v21, v4

    .line 468
    .line 469
    if-ne v2, v4, :cond_e

    .line 470
    .line 471
    move v1, v15

    .line 472
    :cond_e
    const/16 v17, 0x1

    .line 473
    .line 474
    :cond_f
    add-int/lit8 v15, v15, 0x1

    .line 475
    .line 476
    move/from16 v4, v20

    .line 477
    .line 478
    goto :goto_a

    .line 479
    :cond_10
    move/from16 v20, v4

    .line 480
    .line 481
    :cond_11
    if-nez v17, :cond_14

    .line 482
    .line 483
    iget-object v1, v14, Lni;->c:Ljava/lang/Object;

    .line 484
    .line 485
    if-eqz v1, :cond_13

    .line 486
    .line 487
    new-instance v2, Landroid/view/textservice/SuggestionsInfo;

    .line 488
    .line 489
    iget-object v4, v0, Ljyg;->l:Ljava/util/function/Supplier;

    .line 490
    .line 491
    invoke-static {v4}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/util/function/Supplier;)Ljava/lang/Object;

    .line 492
    .line 493
    .line 494
    move-result-object v4

    .line 495
    check-cast v4, Ljava/lang/Integer;

    .line 496
    .line 497
    invoke-virtual {v4}, Ljava/lang/Integer;->intValue()I

    .line 498
    .line 499
    .line 500
    move-result v4

    .line 501
    sget v13, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 502
    .line 503
    move/from16 v17, v4

    .line 504
    .line 505
    const/16 v4, 0x1f

    .line 506
    .line 507
    if-lt v13, v4, :cond_12

    .line 508
    .line 509
    const/16 v19, 0x8

    .line 510
    .line 511
    :cond_12
    or-int v4, v17, v19

    .line 512
    .line 513
    invoke-interface {v1}, Ljava/util/List;->size()I

    .line 514
    .line 515
    .line 516
    move-result v13

    .line 517
    new-array v13, v13, [Ljava/lang/String;

    .line 518
    .line 519
    invoke-interface {v1, v13}, Ljava/util/List;->toArray([Ljava/lang/Object;)[Ljava/lang/Object;

    .line 520
    .line 521
    .line 522
    move-result-object v1

    .line 523
    or-int/lit8 v4, v4, 0x4

    .line 524
    .line 525
    check-cast v1, [Ljava/lang/String;

    .line 526
    .line 527
    invoke-direct {v2, v4, v1}, Landroid/view/textservice/SuggestionsInfo;-><init>(I[Ljava/lang/String;)V

    .line 528
    .line 529
    .line 530
    invoke-virtual {v9}, Landroid/view/textservice/TextInfo;->getCookie()I

    .line 531
    .line 532
    .line 533
    move-result v1

    .line 534
    invoke-virtual {v9}, Landroid/view/textservice/TextInfo;->getSequence()I

    .line 535
    .line 536
    .line 537
    move-result v4

    .line 538
    invoke-virtual {v2, v1, v4}, Landroid/view/textservice/SuggestionsInfo;->setCookieAndSequence(II)V

    .line 539
    .line 540
    .line 541
    invoke-virtual {v10, v2}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 542
    .line 543
    .line 544
    iget v1, v14, Lni;->a:I

    .line 545
    .line 546
    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 547
    .line 548
    .line 549
    move-result-object v2

    .line 550
    invoke-virtual {v11, v2}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 551
    .line 552
    .line 553
    iget v2, v14, Lni;->b:I

    .line 554
    .line 555
    sub-int/2addr v2, v1

    .line 556
    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 557
    .line 558
    .line 559
    move-result-object v1

    .line 560
    invoke-virtual {v12, v1}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 561
    .line 562
    .line 563
    :cond_13
    move v13, v15

    .line 564
    goto :goto_d

    .line 565
    :cond_14
    :goto_b
    if-ge v13, v15, :cond_16

    .line 566
    .line 567
    const/4 v2, 0x1

    .line 568
    if-eq v3, v2, :cond_15

    .line 569
    .line 570
    if-ne v13, v1, :cond_15

    .line 571
    .line 572
    iget-object v4, v14, Lni;->c:Ljava/lang/Object;

    .line 573
    .line 574
    invoke-static {v4}, Lpjh;->aZ(Ljava/util/Collection;)Z

    .line 575
    .line 576
    .line 577
    move-result v16

    .line 578
    if-nez v16, :cond_15

    .line 579
    .line 580
    new-instance v2, Landroid/view/textservice/SuggestionsInfo;

    .line 581
    .line 582
    move/from16 v17, v1

    .line 583
    .line 584
    iget-object v1, v0, Ljyg;->l:Ljava/util/function/Supplier;

    .line 585
    .line 586
    invoke-static {v1}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/util/function/Supplier;)Ljava/lang/Object;

    .line 587
    .line 588
    .line 589
    move-result-object v1

    .line 590
    check-cast v1, Ljava/lang/Integer;

    .line 591
    .line 592
    invoke-virtual {v1}, Ljava/lang/Integer;->intValue()I

    .line 593
    .line 594
    .line 595
    move-result v1

    .line 596
    or-int/lit8 v1, v1, 0x6

    .line 597
    .line 598
    invoke-interface {v4}, Ljava/util/List;->size()I

    .line 599
    .line 600
    .line 601
    move-result v0

    .line 602
    new-array v0, v0, [Ljava/lang/String;

    .line 603
    .line 604
    invoke-interface {v4, v0}, Ljava/util/List;->toArray([Ljava/lang/Object;)[Ljava/lang/Object;

    .line 605
    .line 606
    .line 607
    move-result-object v0

    .line 608
    check-cast v0, [Ljava/lang/String;

    .line 609
    .line 610
    invoke-direct {v2, v1, v0}, Landroid/view/textservice/SuggestionsInfo;-><init>(I[Ljava/lang/String;)V

    .line 611
    .line 612
    .line 613
    invoke-virtual {v10, v2}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 614
    .line 615
    .line 616
    invoke-virtual {v8, v13}, Landroid/view/textservice/SentenceSuggestionsInfo;->getOffsetAt(I)I

    .line 617
    .line 618
    .line 619
    move-result v0

    .line 620
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 621
    .line 622
    .line 623
    move-result-object v0

    .line 624
    invoke-virtual {v11, v0}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 625
    .line 626
    .line 627
    invoke-virtual {v8, v13}, Landroid/view/textservice/SentenceSuggestionsInfo;->getLengthAt(I)I

    .line 628
    .line 629
    .line 630
    move-result v0

    .line 631
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 632
    .line 633
    .line 634
    move-result-object v0

    .line 635
    invoke-virtual {v12, v0}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 636
    .line 637
    .line 638
    goto :goto_c

    .line 639
    :cond_15
    move/from16 v17, v1

    .line 640
    .line 641
    invoke-virtual {v8, v13}, Landroid/view/textservice/SentenceSuggestionsInfo;->getSuggestionsInfoAt(I)Landroid/view/textservice/SuggestionsInfo;

    .line 642
    .line 643
    .line 644
    move-result-object v0

    .line 645
    invoke-virtual {v10, v0}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 646
    .line 647
    .line 648
    invoke-virtual {v8, v13}, Landroid/view/textservice/SentenceSuggestionsInfo;->getOffsetAt(I)I

    .line 649
    .line 650
    .line 651
    move-result v0

    .line 652
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 653
    .line 654
    .line 655
    move-result-object v0

    .line 656
    invoke-virtual {v11, v0}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 657
    .line 658
    .line 659
    invoke-virtual {v8, v13}, Landroid/view/textservice/SentenceSuggestionsInfo;->getLengthAt(I)I

    .line 660
    .line 661
    .line 662
    move-result v0

    .line 663
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 664
    .line 665
    .line 666
    move-result-object v0

    .line 667
    invoke-virtual {v12, v0}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 668
    .line 669
    .line 670
    :goto_c
    add-int/lit8 v13, v13, 0x1

    .line 671
    .line 672
    move-object/from16 v0, p0

    .line 673
    .line 674
    move/from16 v1, v17

    .line 675
    .line 676
    goto :goto_b

    .line 677
    :cond_16
    :goto_d
    move-object/from16 v0, p0

    .line 678
    .line 679
    move/from16 v4, v20

    .line 680
    .line 681
    goto/16 :goto_8

    .line 682
    .line 683
    :cond_17
    move/from16 v20, v4

    .line 684
    .line 685
    :goto_e
    invoke-virtual {v8}, Landroid/view/textservice/SentenceSuggestionsInfo;->getSuggestionsCount()I

    .line 686
    .line 687
    .line 688
    move-result v0

    .line 689
    if-ge v13, v0, :cond_18

    .line 690
    .line 691
    invoke-virtual {v8, v13}, Landroid/view/textservice/SentenceSuggestionsInfo;->getSuggestionsInfoAt(I)Landroid/view/textservice/SuggestionsInfo;

    .line 692
    .line 693
    .line 694
    move-result-object v0

    .line 695
    invoke-virtual {v10, v0}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 696
    .line 697
    .line 698
    invoke-virtual {v8, v13}, Landroid/view/textservice/SentenceSuggestionsInfo;->getOffsetAt(I)I

    .line 699
    .line 700
    .line 701
    move-result v0

    .line 702
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 703
    .line 704
    .line 705
    move-result-object v0

    .line 706
    invoke-virtual {v11, v0}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 707
    .line 708
    .line 709
    invoke-virtual {v8, v13}, Landroid/view/textservice/SentenceSuggestionsInfo;->getLengthAt(I)I

    .line 710
    .line 711
    .line 712
    move-result v0

    .line 713
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 714
    .line 715
    .line 716
    move-result-object v0

    .line 717
    invoke-virtual {v12, v0}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 718
    .line 719
    .line 720
    add-int/lit8 v13, v13, 0x1

    .line 721
    .line 722
    goto :goto_e

    .line 723
    :cond_18
    new-instance v0, Landroid/view/textservice/SentenceSuggestionsInfo;

    .line 724
    .line 725
    invoke-virtual {v10}, Ljava/util/ArrayList;->size()I

    .line 726
    .line 727
    .line 728
    move-result v1

    .line 729
    new-array v1, v1, [Landroid/view/textservice/SuggestionsInfo;

    .line 730
    .line 731
    invoke-virtual {v10, v1}, Ljava/util/ArrayList;->toArray([Ljava/lang/Object;)[Ljava/lang/Object;

    .line 732
    .line 733
    .line 734
    move-result-object v1

    .line 735
    check-cast v1, [Landroid/view/textservice/SuggestionsInfo;

    .line 736
    .line 737
    invoke-static {v11}, Lxku;->aH(Ljava/util/Collection;)[I

    .line 738
    .line 739
    .line 740
    move-result-object v2

    .line 741
    invoke-static {v12}, Lxku;->aH(Ljava/util/Collection;)[I

    .line 742
    .line 743
    .line 744
    move-result-object v4

    .line 745
    invoke-direct {v0, v1, v2, v4}, Landroid/view/textservice/SentenceSuggestionsInfo;-><init>([Landroid/view/textservice/SuggestionsInfo;[I[I)V

    .line 746
    .line 747
    .line 748
    aput-object v0, v5, v7

    .line 749
    .line 750
    :goto_f
    add-int/lit8 v7, v7, 0x1

    .line 751
    .line 752
    const/4 v6, 0x0

    .line 753
    move-object/from16 v0, p0

    .line 754
    .line 755
    move-object/from16 v1, p1

    .line 756
    .line 757
    move-object/from16 v2, p3

    .line 758
    .line 759
    move/from16 v4, v20

    .line 760
    .line 761
    goto/16 :goto_0

    .line 762
    .line 763
    :cond_19
    return-object v5
.end method
