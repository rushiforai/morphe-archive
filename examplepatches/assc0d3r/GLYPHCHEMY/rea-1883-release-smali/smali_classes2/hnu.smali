.class public final Lhnu;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lpnk;


# static fields
.field private static final h:Lxhg;


# instance fields
.field public a:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;

.field public b:Landroid/graphics/Rect;

.field public c:Lpop;

.field public final d:Lhoj;

.field public e:Lcom/google/android/apps/inputmethod/libs/japanese/keyboard/widget/FloatingMonolithicCandidatesRecyclerView;

.field public f:Z

.field public g:Lhoi;

.field private final i:Landroid/content/Context;

.field private final j:Lpnq;

.field private final k:Lnzf;

.field private l:Lycd;

.field private m:Lj$/time/Duration;

.field private final n:Ldis;

.field private final o:Lacjv;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/japanese/keyboard/JapaneseFloatingCandidatesViewController"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lhnu;->h:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Lpnq;)V
    .locals 3

    .line 1
    new-instance v0, Ldis;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    invoke-direct {v0, p1, v1}, Ldis;-><init>(Landroid/content/Context;[B)V

    .line 5
    .line 6
    .line 7
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 8
    .line 9
    .line 10
    new-instance v1, Lnkc;

    .line 11
    .line 12
    const/4 v2, 0x1

    .line 13
    invoke-direct {v1, p0, v2}, Lnkc;-><init>(Ljava/lang/Object;I)V

    .line 14
    .line 15
    .line 16
    iput-object v1, p0, Lhnu;->k:Lnzf;

    .line 17
    .line 18
    new-instance v1, Lacjv;

    .line 19
    .line 20
    invoke-direct {v1, p0}, Lacjv;-><init>(Lhnu;)V

    .line 21
    .line 22
    .line 23
    iput-object v1, p0, Lhnu;->o:Lacjv;

    .line 24
    .line 25
    new-instance v1, Landroid/graphics/Rect;

    .line 26
    .line 27
    invoke-direct {v1}, Landroid/graphics/Rect;-><init>()V

    .line 28
    .line 29
    .line 30
    iput-object v1, p0, Lhnu;->b:Landroid/graphics/Rect;

    .line 31
    .line 32
    sget-object v1, Lj$/time/Duration;->ZERO:Lj$/time/Duration;

    .line 33
    .line 34
    iput-object v1, p0, Lhnu;->m:Lj$/time/Duration;

    .line 35
    .line 36
    iput-object p1, p0, Lhnu;->i:Landroid/content/Context;

    .line 37
    .line 38
    iput-object p2, p0, Lhnu;->j:Lpnq;

    .line 39
    .line 40
    iput-object v0, p0, Lhnu;->n:Ldis;

    .line 41
    .line 42
    new-instance v0, Lhoj;

    .line 43
    .line 44
    invoke-interface {p2}, Lpnq;->E()Lqxf;

    .line 45
    .line 46
    .line 47
    move-result-object v1

    .line 48
    new-instance v2, Lnrb;

    .line 49
    .line 50
    invoke-direct {v2, p0, p2}, Lnrb;-><init>(Lhnu;Lpnq;)V

    .line 51
    .line 52
    .line 53
    invoke-direct {v0, p1, v1, v2}, Lhoj;-><init>(Landroid/content/Context;Lqxf;Lnrb;)V

    .line 54
    .line 55
    .line 56
    iput-object v0, p0, Lhnu;->d:Lhoj;

    .line 57
    .line 58
    return-void
.end method


# virtual methods
.method public final a(Z)I
    .locals 4

    .line 1
    iget-object v0, p0, Lhnu;->c:Lpop;

    .line 2
    .line 3
    if-eqz v0, :cond_2

    .line 4
    .line 5
    iget-object v0, p0, Lhnu;->a:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;

    .line 6
    .line 7
    if-eqz v0, :cond_2

    .line 8
    .line 9
    iget-object v0, p0, Lhnu;->j:Lpnq;

    .line 10
    .line 11
    iget-object v1, p0, Lhnu;->e:Lcom/google/android/apps/inputmethod/libs/japanese/keyboard/widget/FloatingMonolithicCandidatesRecyclerView;

    .line 12
    .line 13
    if-nez v1, :cond_0

    .line 14
    .line 15
    const/4 v1, -0x1

    .line 16
    goto :goto_0

    .line 17
    :cond_0
    invoke-virtual {p0}, Lhnu;->c()I

    .line 18
    .line 19
    .line 20
    move-result v2

    .line 21
    iget v3, v1, Lcom/google/android/apps/inputmethod/libs/japanese/keyboard/widget/FloatingMonolithicCandidatesRecyclerView;->ac:I

    .line 22
    .line 23
    if-ge v2, v3, :cond_1

    .line 24
    .line 25
    iget v1, v1, Lcom/google/android/apps/inputmethod/libs/japanese/keyboard/widget/FloatingMonolithicCandidatesRecyclerView;->ad:I

    .line 26
    .line 27
    if-lt v2, v1, :cond_1

    .line 28
    .line 29
    move v1, v2

    .line 30
    goto :goto_0

    .line 31
    :cond_1
    move v1, v3

    .line 32
    :goto_0
    const v2, -0xea63

    .line 33
    .line 34
    .line 35
    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 36
    .line 37
    .line 38
    move-result-object v1

    .line 39
    invoke-static {v2, v1}, Lojj;->e(ILjava/lang/Object;)Lojj;

    .line 40
    .line 41
    .line 42
    move-result-object v1

    .line 43
    invoke-interface {v0, v1}, Lpnq;->O(Lojj;)V

    .line 44
    .line 45
    .line 46
    :cond_2
    const/4 v0, 0x0

    .line 47
    if-nez p1, :cond_4

    .line 48
    .line 49
    iget-object p1, p0, Lhnu;->g:Lhoi;

    .line 50
    .line 51
    if-eqz p1, :cond_3

    .line 52
    .line 53
    invoke-virtual {p1}, Lhoi;->l()V

    .line 54
    .line 55
    .line 56
    :cond_3
    invoke-virtual {p0, v0}, Lhnu;->l(I)V

    .line 57
    .line 58
    .line 59
    :cond_4
    return v0
.end method

.method public final b(Ljava/util/List;Lozm;Z)V
    .locals 16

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
    if-eqz v1, :cond_f

    .line 8
    .line 9
    invoke-interface {v1}, Ljava/util/List;->isEmpty()Z

    .line 10
    .line 11
    .line 12
    move-result v3

    .line 13
    if-nez v3, :cond_f

    .line 14
    .line 15
    iget-object v3, v0, Lhnu;->g:Lhoi;

    .line 16
    .line 17
    const/4 v4, 0x1

    .line 18
    const/4 v5, 0x0

    .line 19
    if-eqz v3, :cond_2

    .line 20
    .line 21
    invoke-virtual {v3}, Lhoi;->l()V

    .line 22
    .line 23
    .line 24
    iget-object v3, v0, Lhnu;->g:Lhoi;

    .line 25
    .line 26
    invoke-virtual {v3, v1}, Lhoi;->k(Ljava/util/List;)V

    .line 27
    .line 28
    .line 29
    if-eqz v2, :cond_0

    .line 30
    .line 31
    iget-object v3, v0, Lhnu;->g:Lhoi;

    .line 32
    .line 33
    invoke-virtual {v3, v2}, Lhoi;->x(Lozm;)Z

    .line 34
    .line 35
    .line 36
    :cond_0
    iget-object v3, v0, Lhnu;->g:Lhoi;

    .line 37
    .line 38
    iget v6, v3, Lhoi;->e:I

    .line 39
    .line 40
    const/4 v7, -0x1

    .line 41
    if-eq v6, v7, :cond_1

    .line 42
    .line 43
    move v6, v4

    .line 44
    goto :goto_0

    .line 45
    :cond_1
    move v6, v5

    .line 46
    :goto_0
    invoke-virtual {v3, v6}, Lhoi;->m(Z)V

    .line 47
    .line 48
    .line 49
    :cond_2
    iget-object v3, v0, Lhnu;->d:Lhoj;

    .line 50
    .line 51
    if-eqz v3, :cond_d

    .line 52
    .line 53
    invoke-virtual {v3}, Lhoj;->j()V

    .line 54
    .line 55
    .line 56
    invoke-static {v1}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 57
    .line 58
    .line 59
    move-result-object v6

    .line 60
    new-instance v7, Lhfo;

    .line 61
    .line 62
    const/4 v8, 0x6

    .line 63
    invoke-direct {v7, v8}, Lhfo;-><init>(I)V

    .line 64
    .line 65
    .line 66
    invoke-interface {v6, v7}, Lj$/util/stream/Stream;->flatMap(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    .line 67
    .line 68
    .line 69
    move-result-object v6

    .line 70
    new-instance v7, Lfcm;

    .line 71
    .line 72
    const/16 v8, 0x9

    .line 73
    .line 74
    invoke-direct {v7, v8}, Lfcm;-><init>(I)V

    .line 75
    .line 76
    .line 77
    invoke-static {v7}, Lj$/util/stream/Collectors;->toCollection(Ljava/util/function/Supplier;)Lj$/util/stream/Collector;

    .line 78
    .line 79
    .line 80
    move-result-object v7

    .line 81
    invoke-interface {v6, v7}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 82
    .line 83
    .line 84
    move-result-object v6

    .line 85
    check-cast v6, Ljava/util/Set;

    .line 86
    .line 87
    const/4 v7, 0x0

    .line 88
    if-eqz v2, :cond_3

    .line 89
    .line 90
    iget-object v2, v2, Lozm;->m:Ljava/lang/Object;

    .line 91
    .line 92
    instance-of v8, v2, Likt;

    .line 93
    .line 94
    if-eqz v8, :cond_3

    .line 95
    .line 96
    check-cast v2, Likt;

    .line 97
    .line 98
    iget-object v2, v2, Likt;->c:Lmkp;

    .line 99
    .line 100
    goto :goto_1

    .line 101
    :cond_3
    move-object v2, v7

    .line 102
    :goto_1
    iget-object v8, v3, Lhoj;->f:Landroid/widget/LinearLayout;

    .line 103
    .line 104
    if-eqz v8, :cond_a

    .line 105
    .line 106
    invoke-virtual {v8}, Landroid/widget/LinearLayout;->removeAllViews()V

    .line 107
    .line 108
    .line 109
    invoke-interface {v6}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 110
    .line 111
    .line 112
    move-result-object v6

    .line 113
    :goto_2
    invoke-interface {v6}, Ljava/util/Iterator;->hasNext()Z

    .line 114
    .line 115
    .line 116
    move-result v8

    .line 117
    if-eqz v8, :cond_9

    .line 118
    .line 119
    invoke-interface {v6}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 120
    .line 121
    .line 122
    move-result-object v8

    .line 123
    check-cast v8, Lmkp;

    .line 124
    .line 125
    iget-object v9, v3, Lhoj;->f:Landroid/widget/LinearLayout;

    .line 126
    .line 127
    invoke-static {v9}, Lskj;->d(Ljava/lang/Object;)Z

    .line 128
    .line 129
    .line 130
    move-result v9

    .line 131
    if-eqz v9, :cond_8

    .line 132
    .line 133
    iget-object v9, v3, Lhoj;->f:Landroid/widget/LinearLayout;

    .line 134
    .line 135
    invoke-virtual {v8, v2}, Laaxe;->equals(Ljava/lang/Object;)Z

    .line 136
    .line 137
    .line 138
    move-result v10

    .line 139
    iget-object v11, v3, Lhoj;->c:Lqxf;

    .line 140
    .line 141
    const v12, 0x7f0e018d

    .line 142
    .line 143
    .line 144
    invoke-interface {v11, v12}, Lqxf;->c(I)Landroid/view/View;

    .line 145
    .line 146
    .line 147
    move-result-object v12

    .line 148
    check-cast v12, Landroid/widget/LinearLayout;

    .line 149
    .line 150
    const v13, 0x7f0b2a15

    .line 151
    .line 152
    .line 153
    invoke-virtual {v12, v13}, Landroid/widget/LinearLayout;->findViewById(I)Landroid/view/View;

    .line 154
    .line 155
    .line 156
    move-result-object v13

    .line 157
    check-cast v13, Landroid/widget/TextView;

    .line 158
    .line 159
    iget-object v14, v8, Lmkp;->b:Ljava/lang/String;

    .line 160
    .line 161
    invoke-virtual {v13, v14}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V

    .line 162
    .line 163
    .line 164
    iget-object v8, v8, Lmkp;->c:Ljava/lang/String;

    .line 165
    .line 166
    const-string v13, "1."

    .line 167
    .line 168
    invoke-virtual {v8, v13}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z

    .line 169
    .line 170
    .line 171
    move-result v13

    .line 172
    if-nez v13, :cond_4

    .line 173
    .line 174
    invoke-static {v8}, Lwyx;->q(Ljava/lang/Object;)Lwyx;

    .line 175
    .line 176
    .line 177
    move-result-object v8

    .line 178
    goto :goto_4

    .line 179
    :cond_4
    sget-object v13, Lhoj;->a:Ljava/util/regex/Pattern;

    .line 180
    .line 181
    invoke-virtual {v13, v8}, Ljava/util/regex/Pattern;->matcher(Ljava/lang/CharSequence;)Ljava/util/regex/Matcher;

    .line 182
    .line 183
    .line 184
    move-result-object v8

    .line 185
    new-instance v13, Lwys;

    .line 186
    .line 187
    const/4 v14, 0x4

    .line 188
    invoke-direct {v13, v14}, Lwym;-><init>(I)V

    .line 189
    .line 190
    .line 191
    :goto_3
    invoke-virtual {v8}, Ljava/util/regex/Matcher;->find()Z

    .line 192
    .line 193
    .line 194
    move-result v14

    .line 195
    if-eqz v14, :cond_5

    .line 196
    .line 197
    invoke-virtual {v8, v4}, Ljava/util/regex/Matcher;->group(I)Ljava/lang/String;

    .line 198
    .line 199
    .line 200
    move-result-object v14

    .line 201
    invoke-virtual {v13, v14}, Lwys;->h(Ljava/lang/Object;)V

    .line 202
    .line 203
    .line 204
    goto :goto_3

    .line 205
    :cond_5
    invoke-virtual {v13}, Lwys;->g()Lwyx;

    .line 206
    .line 207
    .line 208
    move-result-object v8

    .line 209
    :goto_4
    move v13, v5

    .line 210
    :goto_5
    move-object v14, v8

    .line 211
    check-cast v14, Lxed;

    .line 212
    .line 213
    iget v14, v14, Lxed;->d:I

    .line 214
    .line 215
    if-ge v13, v14, :cond_6

    .line 216
    .line 217
    invoke-interface {v8, v13}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 218
    .line 219
    .line 220
    move-result-object v14

    .line 221
    check-cast v14, Ljava/lang/String;

    .line 222
    .line 223
    const v15, 0x7f0e018b

    .line 224
    .line 225
    .line 226
    invoke-interface {v11, v15}, Lqxf;->c(I)Landroid/view/View;

    .line 227
    .line 228
    .line 229
    move-result-object v15

    .line 230
    const v4, 0x7f0b2a0f

    .line 231
    .line 232
    .line 233
    invoke-virtual {v15, v4}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 234
    .line 235
    .line 236
    move-result-object v4

    .line 237
    check-cast v4, Landroid/widget/TextView;

    .line 238
    .line 239
    invoke-virtual {v4, v14}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V

    .line 240
    .line 241
    .line 242
    invoke-virtual {v12, v15}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 243
    .line 244
    .line 245
    add-int/lit8 v13, v13, 0x1

    .line 246
    .line 247
    goto :goto_5

    .line 248
    :cond_6
    invoke-virtual {v12, v10}, Landroid/widget/LinearLayout;->setSelected(Z)V

    .line 249
    .line 250
    .line 251
    if-eqz v10, :cond_7

    .line 252
    .line 253
    iput-object v12, v3, Lhoj;->h:Landroid/view/View;

    .line 254
    .line 255
    :cond_7
    invoke-virtual {v9, v12}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 256
    .line 257
    .line 258
    :cond_8
    const/4 v4, 0x1

    .line 259
    goto/16 :goto_2

    .line 260
    .line 261
    :cond_9
    if-nez v2, :cond_a

    .line 262
    .line 263
    iput-object v7, v3, Lhoj;->h:Landroid/view/View;

    .line 264
    .line 265
    :cond_a
    invoke-interface {v1}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 266
    .line 267
    .line 268
    move-result-object v2

    .line 269
    :goto_6
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    .line 270
    .line 271
    .line 272
    move-result v3

    .line 273
    if-eqz v3, :cond_c

    .line 274
    .line 275
    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 276
    .line 277
    .line 278
    move-result-object v3

    .line 279
    check-cast v3, Lozm;

    .line 280
    .line 281
    iget-object v3, v3, Lozm;->m:Ljava/lang/Object;

    .line 282
    .line 283
    instance-of v4, v3, Likt;

    .line 284
    .line 285
    if-eqz v4, :cond_b

    .line 286
    .line 287
    check-cast v3, Likt;

    .line 288
    .line 289
    iget-object v4, v3, Likt;->c:Lmkp;

    .line 290
    .line 291
    if-eqz v4, :cond_b

    .line 292
    .line 293
    iget-object v3, v3, Likt;->d:Lj$/time/Duration;

    .line 294
    .line 295
    invoke-virtual {v3}, Lj$/time/Duration;->isZero()Z

    .line 296
    .line 297
    .line 298
    move-result v4

    .line 299
    if-nez v4, :cond_b

    .line 300
    .line 301
    iput-object v3, v0, Lhnu;->m:Lj$/time/Duration;

    .line 302
    .line 303
    goto :goto_7

    .line 304
    :cond_b
    goto :goto_6

    .line 305
    :cond_c
    :goto_7
    iget-object v2, v0, Lhnu;->g:Lhoi;

    .line 306
    .line 307
    instance-of v3, v2, Lhoi;

    .line 308
    .line 309
    if-eqz v3, :cond_d

    .line 310
    .line 311
    iget-boolean v3, v0, Lhnu;->f:Z

    .line 312
    .line 313
    iput-boolean v3, v2, Lhoi;->g:Z

    .line 314
    .line 315
    :cond_d
    invoke-interface {v1, v5}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 316
    .line 317
    .line 318
    move-result-object v1

    .line 319
    check-cast v1, Lozm;

    .line 320
    .line 321
    iget-object v1, v1, Lozm;->m:Ljava/lang/Object;

    .line 322
    .line 323
    instance-of v2, v1, Likt;

    .line 324
    .line 325
    if-eqz v2, :cond_e

    .line 326
    .line 327
    check-cast v1, Likt;

    .line 328
    .line 329
    iget v5, v1, Likt;->b:I

    .line 330
    .line 331
    :cond_e
    invoke-virtual {v0, v5}, Lhnu;->l(I)V

    .line 332
    .line 333
    .line 334
    :cond_f
    return-void
.end method

.method public final c()I
    .locals 4

    .line 1
    new-instance v0, Landroid/graphics/Rect;

    .line 2
    .line 3
    invoke-direct {v0}, Landroid/graphics/Rect;-><init>()V

    .line 4
    .line 5
    .line 6
    invoke-static {v0}, Ltsh;->A(Landroid/graphics/Rect;)V

    .line 7
    .line 8
    .line 9
    iget v1, v0, Landroid/graphics/Rect;->bottom:I

    .line 10
    .line 11
    iget-object v2, p0, Lhnu;->b:Landroid/graphics/Rect;

    .line 12
    .line 13
    iget v2, v2, Landroid/graphics/Rect;->bottom:I

    .line 14
    .line 15
    sub-int/2addr v1, v2

    .line 16
    iget-object v2, p0, Lhnu;->n:Ldis;

    .line 17
    .line 18
    iget-object v2, v2, Ldis;->a:Ljava/lang/Object;

    .line 19
    .line 20
    invoke-interface {v2}, Lwsj;->get()Ljava/lang/Object;

    .line 21
    .line 22
    .line 23
    move-result-object v2

    .line 24
    check-cast v2, Landroid/view/View;

    .line 25
    .line 26
    invoke-static {v2, v0}, Ltrw;->e(Landroid/view/View;Landroid/graphics/Rect;)Landroid/util/Size;

    .line 27
    .line 28
    .line 29
    move-result-object v0

    .line 30
    invoke-virtual {v0}, Landroid/util/Size;->getHeight()I

    .line 31
    .line 32
    .line 33
    move-result v0

    .line 34
    iget-object v2, p0, Lhnu;->i:Landroid/content/Context;

    .line 35
    .line 36
    invoke-virtual {v2}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 37
    .line 38
    .line 39
    move-result-object v2

    .line 40
    const v3, 0x7f070380

    .line 41
    .line 42
    .line 43
    invoke-virtual {v2, v3}, Landroid/content/res/Resources;->getDimensionPixelOffset(I)I

    .line 44
    .line 45
    .line 46
    move-result v2

    .line 47
    if-eqz v0, :cond_1

    .line 48
    .line 49
    iget-object p0, p0, Lhnu;->a:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;

    .line 50
    .line 51
    if-eqz p0, :cond_1

    .line 52
    .line 53
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 54
    .line 55
    .line 56
    move-result-object p0

    .line 57
    instance-of v3, p0, Landroid/view/ViewGroup$MarginLayoutParams;

    .line 58
    .line 59
    if-eqz v3, :cond_0

    .line 60
    .line 61
    check-cast p0, Landroid/view/ViewGroup$MarginLayoutParams;

    .line 62
    .line 63
    iget v3, p0, Landroid/view/ViewGroup$MarginLayoutParams;->topMargin:I

    .line 64
    .line 65
    iget p0, p0, Landroid/view/ViewGroup$MarginLayoutParams;->bottomMargin:I

    .line 66
    .line 67
    add-int/2addr v3, p0

    .line 68
    goto :goto_0

    .line 69
    :cond_0
    const/4 v3, 0x0

    .line 70
    :goto_0
    sub-int/2addr v1, v3

    .line 71
    sub-int/2addr v1, v2

    .line 72
    add-int/2addr v0, v2

    .line 73
    div-int/2addr v1, v0

    .line 74
    goto :goto_1

    .line 75
    :cond_1
    const/4 v1, -0x1

    .line 76
    :goto_1
    return v1
.end method

.method public final synthetic close()V
    .locals 0

    .line 1
    return-void
.end method

.method public final e(JJ)V
    .locals 0

    .line 1
    iget-object p0, p0, Lhnu;->c:Lpop;

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    invoke-virtual {p0, p3, p4}, Lpop;->f(J)V

    .line 6
    .line 7
    .line 8
    :cond_0
    return-void
.end method

.method public final eP()V
    .locals 2

    .line 1
    iget-object v0, p0, Lhnu;->c:Lpop;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-virtual {v0}, Lpop;->e()V

    .line 6
    .line 7
    .line 8
    :cond_0
    iget-object p0, p0, Lhnu;->d:Lhoj;

    .line 9
    .line 10
    if-eqz p0, :cond_1

    .line 11
    .line 12
    invoke-virtual {p0}, Lhoj;->l()V

    .line 13
    .line 14
    .line 15
    invoke-virtual {p0}, Lhoj;->j()V

    .line 16
    .line 17
    .line 18
    const/4 v0, 0x0

    .line 19
    iput-object v0, p0, Lhoj;->f:Landroid/widget/LinearLayout;

    .line 20
    .line 21
    iput-object v0, p0, Lhoj;->g:Landroid/view/View;

    .line 22
    .line 23
    iput-object v0, p0, Lhoj;->h:Landroid/view/View;

    .line 24
    .line 25
    const/4 v1, 0x0

    .line 26
    iput-boolean v1, p0, Lhoj;->i:Z

    .line 27
    .line 28
    iput-object v0, p0, Lhoj;->k:Lacjv;

    .line 29
    .line 30
    :cond_1
    return-void
.end method

.method public final synthetic eT(Lqgi;)V
    .locals 0

    .line 1
    return-void
.end method

.method public final synthetic f(Landroid/view/View;Lqgi;)V
    .locals 0

    .line 1
    return-void
.end method

.method public final fb(Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;Lcom/google/android/libraries/inputmethod/metadata/KeyboardViewDef;)V
    .locals 9

    .line 1
    iget-object p2, p2, Lcom/google/android/libraries/inputmethod/metadata/KeyboardViewDef;->b:Lqgi;

    .line 2
    .line 3
    sget-object v0, Lqgi;->c:Lqgi;

    .line 4
    .line 5
    if-eq p2, v0, :cond_0

    .line 6
    .line 7
    sget-object p0, Lhnu;->h:Lxhg;

    .line 8
    .line 9
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    check-cast p0, Lxhd;

    .line 14
    .line 15
    const/16 p1, 0x9d

    .line 16
    .line 17
    const-string v0, "JapaneseFloatingCandidatesViewController.java"

    .line 18
    .line 19
    const-string v1, "com/google/android/apps/inputmethod/libs/japanese/keyboard/JapaneseFloatingCandidatesViewController"

    .line 20
    .line 21
    const-string v2, "onKeyboardViewCreated"

    .line 22
    .line 23
    invoke-interface {p0, v1, v2, p1, v0}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 24
    .line 25
    .line 26
    move-result-object p0

    .line 27
    check-cast p0, Lxhd;

    .line 28
    .line 29
    const-string p1, "Unexpected keyboard type (%s)"

    .line 30
    .line 31
    invoke-interface {p0, p1, p2}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 32
    .line 33
    .line 34
    return-void

    .line 35
    :cond_0
    iput-object p1, p0, Lhnu;->a:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;

    .line 36
    .line 37
    const p2, 0x7f0b14d0

    .line 38
    .line 39
    .line 40
    invoke-virtual {p1, p2}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;->findViewById(I)Landroid/view/View;

    .line 41
    .line 42
    .line 43
    move-result-object p2

    .line 44
    check-cast p2, Lcom/google/android/apps/inputmethod/libs/japanese/keyboard/widget/FloatingMonolithicCandidatesRecyclerView;

    .line 45
    .line 46
    iput-object p2, p0, Lhnu;->e:Lcom/google/android/apps/inputmethod/libs/japanese/keyboard/widget/FloatingMonolithicCandidatesRecyclerView;

    .line 47
    .line 48
    new-instance p2, Lacjv;

    .line 49
    .line 50
    invoke-direct {p2, p0}, Lacjv;-><init>(Ljava/lang/Object;)V

    .line 51
    .line 52
    .line 53
    iget-object v0, p0, Lhnu;->e:Lcom/google/android/apps/inputmethod/libs/japanese/keyboard/widget/FloatingMonolithicCandidatesRecyclerView;

    .line 54
    .line 55
    const/4 v1, 0x0

    .line 56
    const/4 v2, 0x0

    .line 57
    if-nez v0, :cond_1

    .line 58
    .line 59
    move-object v3, v1

    .line 60
    goto :goto_0

    .line 61
    :cond_1
    iget-object v4, p0, Lhnu;->i:Landroid/content/Context;

    .line 62
    .line 63
    iget-object v5, p0, Lhnu;->j:Lpnq;

    .line 64
    .line 65
    new-instance v3, Lhoi;

    .line 66
    .line 67
    new-instance v8, Lhnr;

    .line 68
    .line 69
    invoke-direct {v8, p0, v2}, Lhnr;-><init>(Ljava/lang/Object;I)V

    .line 70
    .line 71
    .line 72
    iget v6, v0, Lcom/google/android/apps/inputmethod/libs/japanese/keyboard/widget/FloatingMonolithicCandidatesRecyclerView;->ac:I

    .line 73
    .line 74
    iget-object v7, v0, Lcom/google/android/apps/inputmethod/libs/japanese/keyboard/widget/FloatingMonolithicCandidatesRecyclerView;->ab:Ltol;

    .line 75
    .line 76
    invoke-direct/range {v3 .. v8}, Lhoi;-><init>(Landroid/content/Context;Lpnq;ILtol;Ljava/lang/Runnable;)V

    .line 77
    .line 78
    .line 79
    iput-object p2, v3, Lhoi;->h:Lacjv;

    .line 80
    .line 81
    :goto_0
    iput-object v3, p0, Lhnu;->g:Lhoi;

    .line 82
    .line 83
    iget-object p2, p0, Lhnu;->a:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;

    .line 84
    .line 85
    if-eqz p2, :cond_3

    .line 86
    .line 87
    iget-object p2, p0, Lhnu;->e:Lcom/google/android/apps/inputmethod/libs/japanese/keyboard/widget/FloatingMonolithicCandidatesRecyclerView;

    .line 88
    .line 89
    if-eqz p2, :cond_3

    .line 90
    .line 91
    new-instance v0, Lhns;

    .line 92
    .line 93
    invoke-direct {v0, p0}, Lhns;-><init>(Lhnu;)V

    .line 94
    .line 95
    .line 96
    invoke-virtual {p2, v0}, Lcom/google/android/apps/inputmethod/libs/japanese/keyboard/widget/FloatingMonolithicCandidatesRecyclerView;->setOutlineProvider(Landroid/view/ViewOutlineProvider;)V

    .line 97
    .line 98
    .line 99
    iget-object p2, p0, Lhnu;->e:Lcom/google/android/apps/inputmethod/libs/japanese/keyboard/widget/FloatingMonolithicCandidatesRecyclerView;

    .line 100
    .line 101
    const/4 v0, 0x1

    .line 102
    invoke-virtual {p2, v0}, Lcom/google/android/apps/inputmethod/libs/japanese/keyboard/widget/FloatingMonolithicCandidatesRecyclerView;->setClipToOutline(Z)V

    .line 103
    .line 104
    .line 105
    iget-object p2, p0, Lhnu;->a:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;

    .line 106
    .line 107
    invoke-static {p2}, Lskj;->d(Ljava/lang/Object;)Z

    .line 108
    .line 109
    .line 110
    move-result p2

    .line 111
    if-eqz p2, :cond_2

    .line 112
    .line 113
    iget-object p2, p0, Lhnu;->e:Lcom/google/android/apps/inputmethod/libs/japanese/keyboard/widget/FloatingMonolithicCandidatesRecyclerView;

    .line 114
    .line 115
    new-instance v0, Lhnt;

    .line 116
    .line 117
    iget-object v4, p0, Lhnu;->a:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;

    .line 118
    .line 119
    invoke-virtual {v4}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;->getContext()Landroid/content/Context;

    .line 120
    .line 121
    .line 122
    invoke-direct {v0, p0}, Lhnt;-><init>(Lhnu;)V

    .line 123
    .line 124
    .line 125
    invoke-virtual {p2, v0}, Landroid/support/v7/widget/RecyclerView;->ai(Lkd;)V

    .line 126
    .line 127
    .line 128
    :cond_2
    iget-object p2, p0, Lhnu;->e:Lcom/google/android/apps/inputmethod/libs/japanese/keyboard/widget/FloatingMonolithicCandidatesRecyclerView;

    .line 129
    .line 130
    invoke-virtual {p2, v1}, Landroid/support/v7/widget/RecyclerView;->ag(Lka;)V

    .line 131
    .line 132
    .line 133
    iget-object p2, p0, Lhnu;->e:Lcom/google/android/apps/inputmethod/libs/japanese/keyboard/widget/FloatingMonolithicCandidatesRecyclerView;

    .line 134
    .line 135
    iget-object v0, p0, Lhnu;->i:Landroid/content/Context;

    .line 136
    .line 137
    new-instance v1, Lvxt;

    .line 138
    .line 139
    invoke-direct {v1, v0}, Lvxt;-><init>(Landroid/content/Context;)V

    .line 140
    .line 141
    .line 142
    const v4, 0x7f0404c7

    .line 143
    .line 144
    .line 145
    invoke-static {v0, v4, v2}, Lrrl;->a(Landroid/content/Context;II)I

    .line 146
    .line 147
    .line 148
    move-result v4

    .line 149
    invoke-virtual {v1, v4}, Lvxt;->d(I)V

    .line 150
    .line 151
    .line 152
    const v4, 0x7f070380

    .line 153
    .line 154
    .line 155
    invoke-virtual {v1, v0, v4}, Lvxt;->e(Landroid/content/Context;I)V

    .line 156
    .line 157
    .line 158
    invoke-virtual {v1}, Lvxt;->f()V

    .line 159
    .line 160
    .line 161
    invoke-virtual {p2, v1}, Landroid/support/v7/widget/RecyclerView;->aG(Ljz;)V

    .line 162
    .line 163
    .line 164
    iget-object p2, p0, Lhnu;->e:Lcom/google/android/apps/inputmethod/libs/japanese/keyboard/widget/FloatingMonolithicCandidatesRecyclerView;

    .line 165
    .line 166
    invoke-virtual {p2, v2}, Lcom/google/android/apps/inputmethod/libs/japanese/keyboard/widget/FloatingMonolithicCandidatesRecyclerView;->setVisibility(I)V

    .line 167
    .line 168
    .line 169
    iget-object p2, p0, Lhnu;->e:Lcom/google/android/apps/inputmethod/libs/japanese/keyboard/widget/FloatingMonolithicCandidatesRecyclerView;

    .line 170
    .line 171
    invoke-virtual {p2, v3}, Landroid/support/v7/widget/RecyclerView;->af(Ljx;)V

    .line 172
    .line 173
    .line 174
    :cond_3
    iget-object p2, p0, Lhnu;->j:Lpnq;

    .line 175
    .line 176
    iget-object v0, p0, Lhnu;->k:Lnzf;

    .line 177
    .line 178
    invoke-interface {p2, v0}, Lpnq;->b(Lnzf;)V

    .line 179
    .line 180
    .line 181
    const p2, 0x7f0b065a

    .line 182
    .line 183
    .line 184
    invoke-virtual {p1, p2}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;->findViewById(I)Landroid/view/View;

    .line 185
    .line 186
    .line 187
    move-result-object p1

    .line 188
    invoke-virtual {p1, v2}, Landroid/view/View;->setVisibility(I)V

    .line 189
    .line 190
    .line 191
    iget-object p1, p0, Lhnu;->g:Lhoi;

    .line 192
    .line 193
    invoke-static {p1}, Lskj;->d(Ljava/lang/Object;)Z

    .line 194
    .line 195
    .line 196
    iget-object p0, p0, Lhnu;->a:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;

    .line 197
    .line 198
    invoke-static {p0}, Lskj;->d(Ljava/lang/Object;)Z

    .line 199
    .line 200
    .line 201
    return-void
.end method

.method public final fc(Lcom/google/android/libraries/inputmethod/metadata/KeyboardViewDef;)V
    .locals 2

    .line 1
    iget-object p1, p0, Lhnu;->e:Lcom/google/android/apps/inputmethod/libs/japanese/keyboard/widget/FloatingMonolithicCandidatesRecyclerView;

    .line 2
    .line 3
    const/4 v0, 0x0

    .line 4
    if-eqz p1, :cond_0

    .line 5
    .line 6
    invoke-virtual {p1, v0}, Landroid/support/v7/widget/RecyclerView;->af(Ljx;)V

    .line 7
    .line 8
    .line 9
    iput-object v0, p0, Lhnu;->e:Lcom/google/android/apps/inputmethod/libs/japanese/keyboard/widget/FloatingMonolithicCandidatesRecyclerView;

    .line 10
    .line 11
    :cond_0
    iget-object p1, p0, Lhnu;->j:Lpnq;

    .line 12
    .line 13
    iget-object v1, p0, Lhnu;->k:Lnzf;

    .line 14
    .line 15
    invoke-interface {p1, v1}, Lpnq;->d(Lnzf;)V

    .line 16
    .line 17
    .line 18
    iput-object v0, p0, Lhnu;->g:Lhoi;

    .line 19
    .line 20
    iput-object v0, p0, Lhnu;->a:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;

    .line 21
    .line 22
    return-void
.end method

.method public final i(Z)V
    .locals 2

    .line 1
    iget-object p0, p0, Lhnu;->g:Lhoi;

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    iget v0, p0, Lhoi;->e:I

    .line 6
    .line 7
    const/4 v1, -0x1

    .line 8
    if-eq v0, v1, :cond_0

    .line 9
    .line 10
    iget v1, p0, Lhoi;->d:I

    .line 11
    .line 12
    rem-int/2addr v0, v1

    .line 13
    invoke-static {p1}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 14
    .line 15
    .line 16
    move-result-object p1

    .line 17
    invoke-virtual {p0, v0, p1}, Ljx;->gQ(ILjava/lang/Object;)V

    .line 18
    .line 19
    .line 20
    :cond_0
    return-void
.end method

.method public final j(Lojj;)Z
    .locals 1

    .line 1
    invoke-virtual {p1}, Lojj;->k()Z

    .line 2
    .line 3
    .line 4
    move-result p1

    .line 5
    const/4 v0, 0x0

    .line 6
    if-eqz p1, :cond_0

    .line 7
    .line 8
    iput-boolean v0, p0, Lhnu;->f:Z

    .line 9
    .line 10
    :cond_0
    return v0
.end method

.method public final k()V
    .locals 7

    .line 1
    iget-object v0, p0, Lhnu;->d:Lhoj;

    .line 2
    .line 3
    if-eqz v0, :cond_6

    .line 4
    .line 5
    iget-object v1, p0, Lhnu;->a:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;

    .line 6
    .line 7
    if-eqz v1, :cond_6

    .line 8
    .line 9
    iget-boolean v2, p0, Lhnu;->f:Z

    .line 10
    .line 11
    const/4 v3, 0x1

    .line 12
    if-eqz v2, :cond_5

    .line 13
    .line 14
    invoke-virtual {v0}, Lhoj;->n()Z

    .line 15
    .line 16
    .line 17
    move-result v2

    .line 18
    if-eqz v2, :cond_6

    .line 19
    .line 20
    iget-object p0, p0, Lhnu;->c:Lpop;

    .line 21
    .line 22
    invoke-virtual {p0}, Lpop;->h()Z

    .line 23
    .line 24
    .line 25
    move-result p0

    .line 26
    iget-object v2, v0, Lhoj;->e:Lwsj;

    .line 27
    .line 28
    invoke-static {}, Lqyi;->v()Lqye;

    .line 29
    .line 30
    .line 31
    move-result-object v4

    .line 32
    invoke-interface {v2}, Lwsj;->get()Ljava/lang/Object;

    .line 33
    .line 34
    .line 35
    move-result-object v2

    .line 36
    check-cast v2, Landroid/view/View;

    .line 37
    .line 38
    invoke-virtual {v4, v2}, Lqye;->F(Landroid/view/View;)V

    .line 39
    .line 40
    .line 41
    invoke-virtual {v4, v1}, Lqye;->e(Landroid/view/View;)V

    .line 42
    .line 43
    .line 44
    const/4 v2, 0x0

    .line 45
    invoke-virtual {v4, v2}, Lqye;->L(I)V

    .line 46
    .line 47
    .line 48
    iput-object v0, v4, Lqye;->d:Lqxc;

    .line 49
    .line 50
    invoke-virtual {v0, v1}, Lhoj;->m(Landroid/view/View;)Z

    .line 51
    .line 52
    .line 53
    move-result v5

    .line 54
    if-eqz v5, :cond_3

    .line 55
    .line 56
    invoke-virtual {v4}, Lqye;->R()V

    .line 57
    .line 58
    .line 59
    if-eqz p0, :cond_0

    .line 60
    .line 61
    invoke-virtual {v4}, Lqye;->T()V

    .line 62
    .line 63
    .line 64
    goto :goto_0

    .line 65
    :cond_0
    invoke-virtual {v4}, Lqye;->O()V

    .line 66
    .line 67
    .line 68
    :goto_0
    iget-object p0, v0, Lhoj;->c:Lqxf;

    .line 69
    .line 70
    invoke-virtual {v4}, Lqye;->c()Lqyi;

    .line 71
    .line 72
    .line 73
    move-result-object v1

    .line 74
    invoke-interface {p0, v1}, Lqxf;->v(Lqyi;)V

    .line 75
    .line 76
    .line 77
    iget-object p0, v0, Lhoj;->j:Lnrb;

    .line 78
    .line 79
    iget-object p0, p0, Lnrb;->a:Ljava/lang/Object;

    .line 80
    .line 81
    check-cast p0, Lhnu;

    .line 82
    .line 83
    iget-object p0, p0, Lhnu;->c:Lpop;

    .line 84
    .line 85
    if-eqz p0, :cond_2

    .line 86
    .line 87
    iget v1, p0, Lpop;->e:I

    .line 88
    .line 89
    const/4 v4, 0x3

    .line 90
    if-eq v1, v4, :cond_2

    .line 91
    .line 92
    if-eqz v1, :cond_2

    .line 93
    .line 94
    const/4 v5, 0x2

    .line 95
    if-ne v1, v5, :cond_1

    .line 96
    .line 97
    iget-object v1, p0, Lpop;->b:Lqxf;

    .line 98
    .line 99
    iget-object v5, p0, Lpop;->c:Lcom/google/android/libraries/inputmethod/keyboard/impl/KeyboardViewHolder;

    .line 100
    .line 101
    const/4 v6, 0x0

    .line 102
    invoke-interface {v1, v5, v6, v2}, Lqxf;->l(Landroid/view/View;Landroid/animation/Animator;Z)V

    .line 103
    .line 104
    .line 105
    :cond_1
    iget-object v1, p0, Lpop;->c:Lcom/google/android/libraries/inputmethod/keyboard/impl/KeyboardViewHolder;

    .line 106
    .line 107
    iget-object v2, p0, Lpop;->m:Landroid/view/View$OnLayoutChangeListener;

    .line 108
    .line 109
    invoke-virtual {v1, v2}, Lcom/google/android/libraries/inputmethod/keyboard/impl/KeyboardViewHolder;->removeOnLayoutChangeListener(Landroid/view/View$OnLayoutChangeListener;)V

    .line 110
    .line 111
    .line 112
    iget-object v1, p0, Lpop;->a:Lpnq;

    .line 113
    .line 114
    invoke-interface {v1, p0}, Lpnq;->d(Lnzf;)V

    .line 115
    .line 116
    .line 117
    const/4 v1, -0x1

    .line 118
    iput v1, p0, Lpop;->k:I

    .line 119
    .line 120
    iput v1, p0, Lpop;->l:I

    .line 121
    .line 122
    iget-object v1, p0, Lpop;->i:Lpou;

    .line 123
    .line 124
    invoke-virtual {v1}, Lpou;->e()V

    .line 125
    .line 126
    .line 127
    iput v4, p0, Lpop;->e:I

    .line 128
    .line 129
    :cond_2
    iput-boolean v3, v0, Lhoj;->i:Z

    .line 130
    .line 131
    goto :goto_2

    .line 132
    :cond_3
    invoke-virtual {v4, v3}, Lqye;->B(Z)V

    .line 133
    .line 134
    .line 135
    invoke-virtual {v4, v3}, Lqye;->o(Z)V

    .line 136
    .line 137
    .line 138
    invoke-virtual {v4}, Lqye;->T()V

    .line 139
    .line 140
    .line 141
    invoke-virtual {v0, v1}, Lhoj;->o(Landroid/view/View;)Z

    .line 142
    .line 143
    .line 144
    move-result p0

    .line 145
    if-eqz p0, :cond_4

    .line 146
    .line 147
    invoke-virtual {v4}, Lqye;->V()V

    .line 148
    .line 149
    .line 150
    iget p0, v0, Lhoj;->d:I

    .line 151
    .line 152
    neg-int p0, p0

    .line 153
    invoke-virtual {v4, p0}, Lqye;->K(I)V

    .line 154
    .line 155
    .line 156
    goto :goto_1

    .line 157
    :cond_4
    invoke-virtual {v4}, Lqye;->W()V

    .line 158
    .line 159
    .line 160
    iget p0, v0, Lhoj;->d:I

    .line 161
    .line 162
    invoke-virtual {v4, p0}, Lqye;->K(I)V

    .line 163
    .line 164
    .line 165
    :goto_1
    iget-object p0, v0, Lhoj;->c:Lqxf;

    .line 166
    .line 167
    invoke-virtual {v4}, Lqye;->c()Lqyi;

    .line 168
    .line 169
    .line 170
    move-result-object v1

    .line 171
    invoke-interface {p0, v1}, Lqxf;->v(Lqyi;)V

    .line 172
    .line 173
    .line 174
    :goto_2
    invoke-virtual {v0}, Lhoj;->k()V

    .line 175
    .line 176
    .line 177
    goto :goto_3

    .line 178
    :cond_5
    invoke-virtual {v0}, Lhoj;->l()V

    .line 179
    .line 180
    .line 181
    invoke-virtual {v0}, Lhoj;->n()Z

    .line 182
    .line 183
    .line 184
    move-result v1

    .line 185
    if-eqz v1, :cond_6

    .line 186
    .line 187
    iget-object v1, p0, Lhnu;->a:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;

    .line 188
    .line 189
    invoke-virtual {v0, v1}, Lhoj;->m(Landroid/view/View;)Z

    .line 190
    .line 191
    .line 192
    move-result v0

    .line 193
    if-nez v0, :cond_6

    .line 194
    .line 195
    sget-object v0, Lnqi;->b:Lnqi;

    .line 196
    .line 197
    new-instance v1, Lhnr;

    .line 198
    .line 199
    invoke-direct {v1, p0, v3}, Lhnr;-><init>(Ljava/lang/Object;I)V

    .line 200
    .line 201
    .line 202
    iget-object v2, p0, Lhnu;->m:Lj$/time/Duration;

    .line 203
    .line 204
    invoke-virtual {v2}, Lj$/time/Duration;->toMillis()J

    .line 205
    .line 206
    .line 207
    move-result-wide v2

    .line 208
    sget-object v4, Ljava/util/concurrent/TimeUnit;->MILLISECONDS:Ljava/util/concurrent/TimeUnit;

    .line 209
    .line 210
    invoke-interface {v0, v1, v2, v3, v4}, Lycf;->a(Ljava/lang/Runnable;JLjava/util/concurrent/TimeUnit;)Lycd;

    .line 211
    .line 212
    .line 213
    move-result-object v0

    .line 214
    iput-object v0, p0, Lhnu;->l:Lycd;

    .line 215
    .line 216
    :cond_6
    :goto_3
    return-void
.end method

.method public final l(I)V
    .locals 6

    .line 1
    iget-object v0, p0, Lhnu;->l:Lycd;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    if-eqz v0, :cond_0

    .line 5
    .line 6
    invoke-interface {v0, v1}, Lycd;->cancel(Z)Z

    .line 7
    .line 8
    .line 9
    :cond_0
    sget-object v0, Lqgi;->c:Lqgi;

    .line 10
    .line 11
    invoke-virtual {p0, v0}, Lhnu;->m(Lqgi;)Z

    .line 12
    .line 13
    .line 14
    move-result v0

    .line 15
    iget-object v2, p0, Lhnu;->c:Lpop;

    .line 16
    .line 17
    if-eqz v0, :cond_3

    .line 18
    .line 19
    if-eqz v2, :cond_2

    .line 20
    .line 21
    iget-object v0, p0, Lhnu;->g:Lhoi;

    .line 22
    .line 23
    if-eqz v0, :cond_2

    .line 24
    .line 25
    iget-object v3, p0, Lhnu;->n:Ldis;

    .line 26
    .line 27
    iget-boolean v0, v0, Lhoi;->f:Z

    .line 28
    .line 29
    iget-object v3, v3, Ldis;->a:Ljava/lang/Object;

    .line 30
    .line 31
    invoke-interface {v3}, Lwsj;->get()Ljava/lang/Object;

    .line 32
    .line 33
    .line 34
    move-result-object v3

    .line 35
    check-cast v3, Landroid/view/View;

    .line 36
    .line 37
    const v4, 0x7f0b05ed

    .line 38
    .line 39
    .line 40
    invoke-virtual {v3, v4}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 41
    .line 42
    .line 43
    move-result-object v4

    .line 44
    const/4 v5, 0x1

    .line 45
    if-eq v5, v0, :cond_1

    .line 46
    .line 47
    const/4 v0, 0x4

    .line 48
    goto :goto_0

    .line 49
    :cond_1
    move v0, v1

    .line 50
    :goto_0
    invoke-virtual {v4, v0}, Landroid/view/View;->setVisibility(I)V

    .line 51
    .line 52
    .line 53
    invoke-virtual {v3, v1, v1}, Landroid/view/View;->measure(II)V

    .line 54
    .line 55
    .line 56
    invoke-virtual {v3}, Landroid/view/View;->getMeasuredWidth()I

    .line 57
    .line 58
    .line 59
    move-result v0

    .line 60
    invoke-virtual {v3}, Landroid/view/View;->getMeasuredHeight()I

    .line 61
    .line 62
    .line 63
    move-result v4

    .line 64
    invoke-virtual {v3, v1, v1, v0, v4}, Landroid/view/View;->layout(IIII)V

    .line 65
    .line 66
    .line 67
    const v0, 0x7f0b05e9

    .line 68
    .line 69
    .line 70
    invoke-virtual {v3, v0}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 71
    .line 72
    .line 73
    move-result-object v0

    .line 74
    new-instance v4, Landroid/graphics/Rect;

    .line 75
    .line 76
    invoke-direct {v4}, Landroid/graphics/Rect;-><init>()V

    .line 77
    .line 78
    .line 79
    invoke-static {v0, v3, v4}, Ltrw;->G(Landroid/view/View;Landroid/view/View;Landroid/graphics/Rect;)V

    .line 80
    .line 81
    .line 82
    iget v0, v4, Landroid/graphics/Rect;->left:I

    .line 83
    .line 84
    neg-int v0, v0

    .line 85
    iput v0, v2, Lpop;->f:I

    .line 86
    .line 87
    iget-object v0, p0, Lhnu;->c:Lpop;

    .line 88
    .line 89
    iput p1, v0, Lpop;->g:I

    .line 90
    .line 91
    iget-object p1, p0, Lhnu;->i:Landroid/content/Context;

    .line 92
    .line 93
    new-instance v2, Landroid/graphics/Rect;

    .line 94
    .line 95
    invoke-virtual {p1}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 96
    .line 97
    .line 98
    move-result-object v3

    .line 99
    const v4, 0x7f07037e

    .line 100
    .line 101
    .line 102
    invoke-virtual {v3, v4}, Landroid/content/res/Resources;->getDimensionPixelSize(I)I

    .line 103
    .line 104
    .line 105
    move-result v3

    .line 106
    invoke-virtual {p1}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 107
    .line 108
    .line 109
    move-result-object p1

    .line 110
    const v4, 0x7f07037f

    .line 111
    .line 112
    .line 113
    invoke-virtual {p1, v4}, Landroid/content/res/Resources;->getDimensionPixelSize(I)I

    .line 114
    .line 115
    .line 116
    move-result p1

    .line 117
    invoke-direct {v2, v3, v1, p1, v1}, Landroid/graphics/Rect;-><init>(IIII)V

    .line 118
    .line 119
    .line 120
    iput-object v2, v0, Lpop;->h:Landroid/graphics/Rect;

    .line 121
    .line 122
    iget-object p1, p0, Lhnu;->c:Lpop;

    .line 123
    .line 124
    invoke-virtual {p1}, Lpop;->j()V

    .line 125
    .line 126
    .line 127
    iget-object p1, p0, Lhnu;->c:Lpop;

    .line 128
    .line 129
    const/4 v0, 0x2

    .line 130
    invoke-virtual {p1, v0, v1}, Lpop;->i(IZ)V

    .line 131
    .line 132
    .line 133
    :cond_2
    invoke-virtual {p0}, Lhnu;->k()V

    .line 134
    .line 135
    .line 136
    goto :goto_1

    .line 137
    :cond_3
    if-eqz v2, :cond_4

    .line 138
    .line 139
    invoke-virtual {v2}, Lpop;->c()V

    .line 140
    .line 141
    .line 142
    :cond_4
    iget-object p0, p0, Lhnu;->d:Lhoj;

    .line 143
    .line 144
    if-eqz p0, :cond_5

    .line 145
    .line 146
    invoke-virtual {p0}, Lhoj;->l()V

    .line 147
    .line 148
    .line 149
    :cond_5
    :goto_1
    return-void
.end method

.method public final m(Lqgi;)Z
    .locals 0

    .line 1
    iget-object p0, p0, Lhnu;->g:Lhoi;

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    invoke-virtual {p0}, Lhoi;->a()I

    .line 6
    .line 7
    .line 8
    move-result p0

    .line 9
    if-lez p0, :cond_0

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

.method public final q()V
    .locals 8

    .line 1
    iget-object v0, p0, Lhnu;->c:Lpop;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-virtual {v0}, Lpop;->d()V

    .line 6
    .line 7
    .line 8
    :cond_0
    iget-object v0, p0, Lhnu;->d:Lhoj;

    .line 9
    .line 10
    if-eqz v0, :cond_2

    .line 11
    .line 12
    iget-object v1, v0, Lhoj;->e:Lwsj;

    .line 13
    .line 14
    invoke-interface {v1}, Lwsj;->get()Ljava/lang/Object;

    .line 15
    .line 16
    .line 17
    move-result-object v2

    .line 18
    check-cast v2, Landroid/view/View;

    .line 19
    .line 20
    const/4 v3, 0x1

    .line 21
    invoke-virtual {v2, v3}, Landroid/view/View;->setEnabled(Z)V

    .line 22
    .line 23
    .line 24
    invoke-interface {v1}, Lwsj;->get()Ljava/lang/Object;

    .line 25
    .line 26
    .line 27
    move-result-object v2

    .line 28
    check-cast v2, Landroid/view/View;

    .line 29
    .line 30
    const v3, 0x7f0b2a0e

    .line 31
    .line 32
    .line 33
    invoke-virtual {v2, v3}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 34
    .line 35
    .line 36
    move-result-object v2

    .line 37
    check-cast v2, Landroid/widget/LinearLayout;

    .line 38
    .line 39
    iput-object v2, v0, Lhoj;->f:Landroid/widget/LinearLayout;

    .line 40
    .line 41
    new-instance v2, Landroid/graphics/Rect;

    .line 42
    .line 43
    invoke-direct {v2}, Landroid/graphics/Rect;-><init>()V

    .line 44
    .line 45
    .line 46
    invoke-static {v2}, Ltsh;->A(Landroid/graphics/Rect;)V

    .line 47
    .line 48
    .line 49
    invoke-interface {v1}, Lwsj;->get()Ljava/lang/Object;

    .line 50
    .line 51
    .line 52
    move-result-object v3

    .line 53
    check-cast v3, Landroid/view/View;

    .line 54
    .line 55
    const v4, 0x7f0b2a12

    .line 56
    .line 57
    .line 58
    invoke-virtual {v3, v4}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 59
    .line 60
    .line 61
    move-result-object v3

    .line 62
    check-cast v3, Landroidx/core/widget/NestedScrollView;

    .line 63
    .line 64
    invoke-virtual {v3}, Landroidx/core/widget/NestedScrollView;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 65
    .line 66
    .line 67
    move-result-object v3

    .line 68
    check-cast v3, Lbit;

    .line 69
    .line 70
    if-eqz v3, :cond_1

    .line 71
    .line 72
    invoke-interface {v1}, Lwsj;->get()Ljava/lang/Object;

    .line 73
    .line 74
    .line 75
    move-result-object v4

    .line 76
    check-cast v4, Landroid/view/View;

    .line 77
    .line 78
    invoke-virtual {v4}, Landroid/view/View;->getPaddingTop()I

    .line 79
    .line 80
    .line 81
    move-result v4

    .line 82
    invoke-interface {v1}, Lwsj;->get()Ljava/lang/Object;

    .line 83
    .line 84
    .line 85
    move-result-object v5

    .line 86
    check-cast v5, Landroid/view/View;

    .line 87
    .line 88
    const v6, 0x7f0b2a14

    .line 89
    .line 90
    .line 91
    invoke-virtual {v5, v6}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 92
    .line 93
    .line 94
    move-result-object v5

    .line 95
    check-cast v5, Landroid/widget/TextView;

    .line 96
    .line 97
    const/4 v6, 0x0

    .line 98
    invoke-virtual {v5, v6, v6}, Landroid/widget/TextView;->measure(II)V

    .line 99
    .line 100
    .line 101
    invoke-virtual {v5}, Landroid/widget/TextView;->getMeasuredHeight()I

    .line 102
    .line 103
    .line 104
    move-result v5

    .line 105
    iget v6, v3, Lbit;->topMargin:I

    .line 106
    .line 107
    iget v7, v3, Lbit;->U:I

    .line 108
    .line 109
    invoke-virtual {v2}, Landroid/graphics/Rect;->height()I

    .line 110
    .line 111
    .line 112
    move-result v2

    .line 113
    add-int/2addr v4, v5

    .line 114
    add-int/2addr v4, v6

    .line 115
    sub-int/2addr v2, v4

    .line 116
    iget-object v4, v0, Lhoj;->b:Landroid/content/Context;

    .line 117
    .line 118
    invoke-virtual {v4}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 119
    .line 120
    .line 121
    move-result-object v4

    .line 122
    const v5, 0x7f070387

    .line 123
    .line 124
    .line 125
    invoke-virtual {v4, v5}, Landroid/content/res/Resources;->getDimensionPixelSize(I)I

    .line 126
    .line 127
    .line 128
    move-result v4

    .line 129
    sub-int/2addr v2, v4

    .line 130
    invoke-static {v7, v2}, Ljava/lang/Math;->min(II)I

    .line 131
    .line 132
    .line 133
    move-result v2

    .line 134
    iput v2, v3, Lbit;->U:I

    .line 135
    .line 136
    :cond_1
    invoke-interface {v1}, Lwsj;->get()Ljava/lang/Object;

    .line 137
    .line 138
    .line 139
    move-result-object v1

    .line 140
    check-cast v1, Landroid/view/View;

    .line 141
    .line 142
    const v2, 0x7f0b2a13

    .line 143
    .line 144
    .line 145
    invoke-virtual {v1, v2}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 146
    .line 147
    .line 148
    move-result-object v1

    .line 149
    iput-object v1, v0, Lhoj;->g:Landroid/view/View;

    .line 150
    .line 151
    iget-object v1, v0, Lhoj;->g:Landroid/view/View;

    .line 152
    .line 153
    new-instance v2, Lgzg;

    .line 154
    .line 155
    const/4 v3, 0x5

    .line 156
    invoke-direct {v2, v0, v3}, Lgzg;-><init>(Ljava/lang/Object;I)V

    .line 157
    .line 158
    .line 159
    invoke-virtual {v1, v2}, Landroid/view/View;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 160
    .line 161
    .line 162
    iget-object p0, p0, Lhnu;->o:Lacjv;

    .line 163
    .line 164
    iput-object p0, v0, Lhoj;->k:Lacjv;

    .line 165
    .line 166
    :cond_2
    return-void
.end method
