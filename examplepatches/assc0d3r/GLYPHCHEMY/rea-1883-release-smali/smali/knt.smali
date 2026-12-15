.class public final Lknt;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Lxhg;


# instance fields
.field public final b:Lkpa;

.field public final c:Ljava/util/concurrent/Executor;

.field public final d:Lkab;

.field private e:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;

.field private f:Landroid/view/View;

.field private g:Lrbk;

.field private h:Lj$/util/Optional;

.field private final i:Lqgi;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/universaldictation/ui/SuggestionViewController"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lknt;->a:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Lpvz;Lqgi;Lkpa;)V
    .locals 1

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    invoke-static {}, Lj$/util/Optional;->empty()Lj$/util/Optional;

    .line 5
    .line 6
    .line 7
    move-result-object v0

    .line 8
    iput-object v0, p0, Lknt;->h:Lj$/util/Optional;

    .line 9
    .line 10
    iput-object p2, p0, Lknt;->i:Lqgi;

    .line 11
    .line 12
    invoke-static {}, Lnqa;->a()Lnqa;

    .line 13
    .line 14
    .line 15
    move-result-object v0

    .line 16
    iget-object v0, v0, Lnqa;->b:Lycf;

    .line 17
    .line 18
    iput-object v0, p0, Lknt;->c:Ljava/util/concurrent/Executor;

    .line 19
    .line 20
    iput-object p3, p0, Lknt;->b:Lkpa;

    .line 21
    .line 22
    new-instance p3, Lkab;

    .line 23
    .line 24
    invoke-direct {p3, p1, p2}, Lkab;-><init>(Lpvz;Lqgi;)V

    .line 25
    .line 26
    .line 27
    iput-object p3, p0, Lknt;->d:Lkab;

    .line 28
    .line 29
    return-void
.end method


# virtual methods
.method final a(Z)V
    .locals 1

    .line 1
    iget-object v0, p0, Lknt;->d:Lkab;

    .line 2
    .line 3
    invoke-virtual {v0, p1}, Lkab;->b(Z)V

    .line 4
    .line 5
    .line 6
    invoke-virtual {p0, p1}, Lknt;->b(Z)V

    .line 7
    .line 8
    .line 9
    return-void
.end method

.method final b(Z)V
    .locals 4

    .line 1
    iget-object v0, p0, Lknt;->i:Lqgi;

    .line 2
    .line 3
    sget-object v1, Lrbl;->e:Lrbl;

    .line 4
    .line 5
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 6
    .line 7
    .line 8
    move-result-object v2

    .line 9
    new-instance v3, Lrbf;

    .line 10
    .line 11
    invoke-direct {v3, v1, p1, v0}, Lrbf;-><init>(Lrbl;ZLqgi;)V

    .line 12
    .line 13
    .line 14
    const-string p1, "ClearProactiveSuggestionsNotificationKt.clearProactiveSuggestions->NotificationCenter.notify"

    .line 15
    .line 16
    invoke-static {p1}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 17
    .line 18
    .line 19
    :try_start_0
    invoke-virtual {v2, v3}, Lqpm;->k(Lqph;)Z
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 20
    .line 21
    .line 22
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 23
    .line 24
    .line 25
    const/4 p1, 0x0

    .line 26
    iput-object p1, p0, Lknt;->g:Lrbk;

    .line 27
    .line 28
    return-void

    .line 29
    :catchall_0
    move-exception p0

    .line 30
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 31
    .line 32
    .line 33
    throw p0
.end method

.method final c()V
    .locals 6

    .line 1
    iget-object v0, p0, Lknt;->g:Lrbk;

    .line 2
    .line 3
    if-eqz v0, :cond_2

    .line 4
    .line 5
    iget-object v0, p0, Lknt;->h:Lj$/util/Optional;

    .line 6
    .line 7
    invoke-virtual {v0}, Lj$/util/Optional;->isEmpty()Z

    .line 8
    .line 9
    .line 10
    move-result v0

    .line 11
    if-nez v0, :cond_2

    .line 12
    .line 13
    iget-object v0, p0, Lknt;->g:Lrbk;

    .line 14
    .line 15
    iget-object v0, v0, Lrbk;->e:Ljava/util/List;

    .line 16
    .line 17
    if-eqz v0, :cond_2

    .line 18
    .line 19
    invoke-interface {v0}, Ljava/util/List;->size()I

    .line 20
    .line 21
    .line 22
    move-result v1

    .line 23
    iget-object v2, p0, Lknt;->h:Lj$/util/Optional;

    .line 24
    .line 25
    invoke-virtual {v2}, Lj$/util/Optional;->get()Ljava/lang/Object;

    .line 26
    .line 27
    .line 28
    move-result-object v2

    .line 29
    check-cast v2, Ljava/lang/Integer;

    .line 30
    .line 31
    invoke-virtual {v2}, Ljava/lang/Integer;->intValue()I

    .line 32
    .line 33
    .line 34
    move-result v2

    .line 35
    if-le v1, v2, :cond_2

    .line 36
    .line 37
    iget-object p0, p0, Lknt;->h:Lj$/util/Optional;

    .line 38
    .line 39
    invoke-virtual {p0}, Lj$/util/Optional;->get()Ljava/lang/Object;

    .line 40
    .line 41
    .line 42
    move-result-object p0

    .line 43
    check-cast p0, Ljava/lang/Integer;

    .line 44
    .line 45
    invoke-virtual {p0}, Ljava/lang/Integer;->intValue()I

    .line 46
    .line 47
    .line 48
    move-result p0

    .line 49
    invoke-interface {v0, p0}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 50
    .line 51
    .line 52
    move-result-object p0

    .line 53
    check-cast p0, Landroid/view/View;

    .line 54
    .line 55
    const v0, 0x7f0b038c

    .line 56
    .line 57
    .line 58
    invoke-virtual {p0, v0}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 59
    .line 60
    .line 61
    move-result-object v0

    .line 62
    check-cast v0, Landroid/widget/ImageView;

    .line 63
    .line 64
    const v1, 0x7f0b03e8

    .line 65
    .line 66
    .line 67
    invoke-virtual {p0, v1}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 68
    .line 69
    .line 70
    move-result-object p0

    .line 71
    check-cast p0, Landroid/widget/ProgressBar;

    .line 72
    .line 73
    if-eqz v0, :cond_2

    .line 74
    .line 75
    if-eqz p0, :cond_2

    .line 76
    .line 77
    invoke-static {}, Lipw;->a()Lipu;

    .line 78
    .line 79
    .line 80
    move-result-object v1

    .line 81
    iget-object v1, v1, Lipu;->b:Lips;

    .line 82
    .line 83
    sget-object v2, Lips;->c:Lips;

    .line 84
    .line 85
    const/16 v3, 0x8

    .line 86
    .line 87
    const/4 v4, 0x0

    .line 88
    if-ne v1, v2, :cond_0

    .line 89
    .line 90
    move v5, v3

    .line 91
    goto :goto_0

    .line 92
    :cond_0
    move v5, v4

    .line 93
    :goto_0
    invoke-virtual {v0, v5}, Landroid/widget/ImageView;->setVisibility(I)V

    .line 94
    .line 95
    .line 96
    if-ne v1, v2, :cond_1

    .line 97
    .line 98
    move v3, v4

    .line 99
    :cond_1
    invoke-virtual {p0, v3}, Landroid/widget/ProgressBar;->setVisibility(I)V

    .line 100
    .line 101
    .line 102
    :cond_2
    return-void
.end method

.method final d(Ljava/lang/String;Lpvy;)V
    .locals 0

    .line 1
    iget-object p0, p0, Lknt;->d:Lkab;

    .line 2
    .line 3
    invoke-virtual {p0, p1, p2}, Lkab;->e(Ljava/lang/CharSequence;Lpvy;)V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method final e(Lpvy;)V
    .locals 0

    .line 1
    iget-object p0, p0, Lknt;->d:Lkab;

    .line 2
    .line 3
    invoke-virtual {p0, p1}, Lkab;->f(Lpvy;)V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method final f(Landroid/content/Context;Lwyx;)V
    .locals 24

    .line 1
    move-object/from16 v1, p0

    .line 2
    .line 3
    move-object/from16 v0, p2

    .line 4
    .line 5
    invoke-virtual {v0}, Lwyx;->isEmpty()Z

    .line 6
    .line 7
    .line 8
    move-result v2

    .line 9
    const/4 v3, 0x1

    .line 10
    if-eqz v2, :cond_0

    .line 11
    .line 12
    invoke-virtual {v1, v3}, Lknt;->b(Z)V

    .line 13
    .line 14
    .line 15
    return-void

    .line 16
    :cond_0
    iget-object v2, v1, Lknt;->e:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;

    .line 17
    .line 18
    if-nez v2, :cond_1

    .line 19
    .line 20
    move-object/from16 v2, p1

    .line 21
    .line 22
    goto :goto_0

    .line 23
    :cond_1
    invoke-virtual {v2}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;->getContext()Landroid/content/Context;

    .line 24
    .line 25
    .line 26
    move-result-object v2

    .line 27
    :goto_0
    invoke-static {v2}, Landroid/view/LayoutInflater;->from(Landroid/content/Context;)Landroid/view/LayoutInflater;

    .line 28
    .line 29
    .line 30
    move-result-object v2

    .line 31
    invoke-static/range {p1 .. p1}, Lkpq;->b(Landroid/content/Context;)Lkpq;

    .line 32
    .line 33
    .line 34
    move-result-object v4

    .line 35
    new-instance v5, Lwys;

    .line 36
    .line 37
    const/4 v6, 0x4

    .line 38
    invoke-direct {v5, v6}, Lwym;-><init>(I)V

    .line 39
    .line 40
    .line 41
    new-instance v7, Lwys;

    .line 42
    .line 43
    invoke-direct {v7, v6}, Lwym;-><init>(I)V

    .line 44
    .line 45
    .line 46
    invoke-static {}, Lj$/util/Optional;->empty()Lj$/util/Optional;

    .line 47
    .line 48
    .line 49
    move-result-object v8

    .line 50
    iput-object v8, v1, Lknt;->h:Lj$/util/Optional;

    .line 51
    .line 52
    invoke-interface {v0}, Ljava/util/List;->size()I

    .line 53
    .line 54
    .line 55
    move-result v8

    .line 56
    const/4 v9, 0x0

    .line 57
    move v10, v9

    .line 58
    move v11, v10

    .line 59
    :goto_1
    if-ge v10, v8, :cond_18

    .line 60
    .line 61
    invoke-interface {v0, v10}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 62
    .line 63
    .line 64
    move-result-object v14

    .line 65
    check-cast v14, Lkpc;

    .line 66
    .line 67
    new-instance v15, Landroid/widget/FrameLayout;

    .line 68
    .line 69
    move-object/from16 v12, p1

    .line 70
    .line 71
    invoke-direct {v15, v12}, Landroid/widget/FrameLayout;-><init>(Landroid/content/Context;)V

    .line 72
    .line 73
    .line 74
    iget v6, v14, Lkpc;->b:I

    .line 75
    .line 76
    invoke-virtual {v2, v6, v15, v9}, Landroid/view/LayoutInflater;->inflate(ILandroid/view/ViewGroup;Z)Landroid/view/View;

    .line 77
    .line 78
    .line 79
    move-result-object v6

    .line 80
    move/from16 v17, v9

    .line 81
    .line 82
    instance-of v9, v6, Landroid/view/ViewGroup;

    .line 83
    .line 84
    const-string v13, "Layout is not a view group! [SDG]"

    .line 85
    .line 86
    const-string v3, "VoiceSuggestionChipViewBuilder.java"

    .line 87
    .line 88
    move-object/from16 v19, v6

    .line 89
    .line 90
    const-string v6, "com/google/android/apps/inputmethod/libs/universaldictation/ui/suggestions/VoiceSuggestionChipViewBuilder"

    .line 91
    .line 92
    if-nez v9, :cond_2

    .line 93
    .line 94
    sget-object v9, Lkpe;->a:Lxhg;

    .line 95
    .line 96
    invoke-virtual {v9}, Lxgw;->c()Lxhu;

    .line 97
    .line 98
    .line 99
    move-result-object v9

    .line 100
    check-cast v9, Lxhd;

    .line 101
    .line 102
    const-string v15, "makeButton"

    .line 103
    .line 104
    move/from16 v20, v8

    .line 105
    .line 106
    const/16 v8, 0x26

    .line 107
    .line 108
    invoke-interface {v9, v6, v15, v8, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 109
    .line 110
    .line 111
    move-result-object v3

    .line 112
    check-cast v3, Lxhd;

    .line 113
    .line 114
    invoke-interface {v3, v13}, Lxhd;->t(Ljava/lang/String;)V

    .line 115
    .line 116
    .line 117
    move-object/from16 v22, v7

    .line 118
    .line 119
    move/from16 v19, v10

    .line 120
    .line 121
    move/from16 v21, v11

    .line 122
    .line 123
    const/4 v12, 0x0

    .line 124
    move-object v7, v2

    .line 125
    goto/16 :goto_7

    .line 126
    .line 127
    :cond_2
    move/from16 v20, v8

    .line 128
    .line 129
    move-object/from16 v8, v19

    .line 130
    .line 131
    check-cast v8, Landroid/view/ViewGroup;

    .line 132
    .line 133
    iget-object v9, v14, Lkpc;->k:Landroid/view/View$OnClickListener;

    .line 134
    .line 135
    invoke-virtual {v8, v9}, Landroid/view/ViewGroup;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 136
    .line 137
    .line 138
    const v9, 0x7f0b038b

    .line 139
    .line 140
    .line 141
    invoke-virtual {v8, v9}, Landroid/view/ViewGroup;->findViewById(I)Landroid/view/View;

    .line 142
    .line 143
    .line 144
    move-result-object v9

    .line 145
    if-nez v9, :cond_3

    .line 146
    .line 147
    const v9, 0x7f0b2a5e

    .line 148
    .line 149
    .line 150
    invoke-virtual {v8, v9}, Landroid/view/ViewGroup;->findViewById(I)Landroid/view/View;

    .line 151
    .line 152
    .line 153
    move-result-object v9

    .line 154
    :cond_3
    move/from16 v19, v10

    .line 155
    .line 156
    iget-object v10, v14, Lkpc;->j:Ljava/lang/String;

    .line 157
    .line 158
    invoke-virtual {v9, v10}, Landroid/view/View;->setContentDescription(Ljava/lang/CharSequence;)V

    .line 159
    .line 160
    .line 161
    const v9, 0x7f0b038e

    .line 162
    .line 163
    .line 164
    invoke-virtual {v8, v9}, Landroid/view/ViewGroup;->findViewById(I)Landroid/view/View;

    .line 165
    .line 166
    .line 167
    move-result-object v9

    .line 168
    check-cast v9, Landroid/widget/TextView;

    .line 169
    .line 170
    if-nez v9, :cond_4

    .line 171
    .line 172
    const v9, 0x7f0b2a5f

    .line 173
    .line 174
    .line 175
    invoke-virtual {v8, v9}, Landroid/view/ViewGroup;->findViewById(I)Landroid/view/View;

    .line 176
    .line 177
    .line 178
    move-result-object v9

    .line 179
    check-cast v9, Landroid/widget/TextView;

    .line 180
    .line 181
    :cond_4
    iget-object v10, v14, Lkpc;->d:Ljava/lang/String;

    .line 182
    .line 183
    invoke-virtual {v4, v10}, Lkpq;->a(Ljava/lang/String;)Landroid/text/Spanned;

    .line 184
    .line 185
    .line 186
    move-result-object v10

    .line 187
    invoke-virtual {v9, v10}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V

    .line 188
    .line 189
    .line 190
    const v9, 0x7f0b2a62

    .line 191
    .line 192
    .line 193
    invoke-virtual {v8, v9}, Landroid/view/ViewGroup;->findViewById(I)Landroid/view/View;

    .line 194
    .line 195
    .line 196
    move-result-object v9

    .line 197
    check-cast v9, Lcom/google/android/apps/search/assistant/surfaces/voice/ui/speakables/Wiggle;

    .line 198
    .line 199
    const v10, 0x7f0b2a63

    .line 200
    .line 201
    .line 202
    invoke-virtual {v8, v10}, Landroid/view/ViewGroup;->findViewById(I)Landroid/view/View;

    .line 203
    .line 204
    .line 205
    move-result-object v10

    .line 206
    check-cast v10, Landroid/widget/TextView;

    .line 207
    .line 208
    if-eqz v9, :cond_b

    .line 209
    .line 210
    if-eqz v10, :cond_b

    .line 211
    .line 212
    invoke-virtual {v10}, Landroid/widget/TextView;->getTextColors()Landroid/content/res/ColorStateList;

    .line 213
    .line 214
    .line 215
    move-result-object v10

    .line 216
    invoke-virtual {v10}, Landroid/content/res/ColorStateList;->getDefaultColor()I

    .line 217
    .line 218
    .line 219
    move-result v10

    .line 220
    iput v10, v9, Lcom/google/android/apps/search/assistant/surfaces/voice/ui/speakables/Wiggle;->a:I

    .line 221
    .line 222
    iget-object v9, v9, Lcom/google/android/apps/search/assistant/surfaces/voice/ui/speakables/Wiggle;->b:Lkzy;

    .line 223
    .line 224
    sget-object v10, Lkzz;->b:Lkzz;

    .line 225
    .line 226
    iput-object v10, v9, Lkzy;->e:Lkzz;

    .line 227
    .line 228
    iget-object v12, v9, Lkzy;->e:Lkzz;

    .line 229
    .line 230
    sget-object v1, Lkzz;->a:Lkzz;

    .line 231
    .line 232
    if-ne v12, v1, :cond_5

    .line 233
    .line 234
    const/4 v1, 0x4

    .line 235
    goto :goto_2

    .line 236
    :cond_5
    move/from16 v1, v17

    .line 237
    .line 238
    :goto_2
    if-nez v1, :cond_6

    .line 239
    .line 240
    iget-object v12, v9, Lkzy;->d:Lacxs;

    .line 241
    .line 242
    invoke-static/range {v17 .. v17}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 243
    .line 244
    .line 245
    move-result-object v0

    .line 246
    invoke-interface {v12, v0}, Lacxs;->a(Ljava/lang/Object;)Ljava/lang/Object;

    .line 247
    .line 248
    .line 249
    :cond_6
    iget-object v0, v9, Lkzy;->c:Ljava/util/Map;

    .line 250
    .line 251
    const/4 v12, 0x0

    .line 252
    invoke-static {v12}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 253
    .line 254
    .line 255
    move-result-object v12

    .line 256
    invoke-static {v0, v10, v12}, Lj$/util/Map$-EL;->getOrDefault(Ljava/util/Map;Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 257
    .line 258
    .line 259
    move-result-object v0

    .line 260
    check-cast v0, Ljava/lang/Number;

    .line 261
    .line 262
    invoke-virtual {v0}, Ljava/lang/Number;->floatValue()F

    .line 263
    .line 264
    .line 265
    move-result v0

    .line 266
    move/from16 v21, v11

    .line 267
    .line 268
    new-instance v11, Ladwq;

    .line 269
    .line 270
    move-object/from16 v22, v7

    .line 271
    .line 272
    const/4 v7, 0x1

    .line 273
    invoke-direct {v11, v9, v1, v7}, Ladwq;-><init>(Ljava/lang/Object;II)V

    .line 274
    .line 275
    .line 276
    iget-object v1, v9, Lkzy;->i:Landroid/animation/ValueAnimator;

    .line 277
    .line 278
    if-eqz v1, :cond_7

    .line 279
    .line 280
    invoke-virtual {v1}, Landroid/animation/ValueAnimator;->cancel()V

    .line 281
    .line 282
    .line 283
    :cond_7
    iget-object v1, v9, Lkzy;->a:Lj$/time/Duration;

    .line 284
    .line 285
    invoke-virtual {v1}, Lj$/time/Duration;->isZero()Z

    .line 286
    .line 287
    .line 288
    move-result v7

    .line 289
    if-nez v7, :cond_8

    .line 290
    .line 291
    iget v7, v9, Lkzy;->g:F

    .line 292
    .line 293
    cmpg-float v16, v7, v0

    .line 294
    .line 295
    if-eqz v16, :cond_8

    .line 296
    .line 297
    move-object/from16 v16, v1

    .line 298
    .line 299
    move/from16 v23, v7

    .line 300
    .line 301
    const/4 v1, 0x2

    .line 302
    new-array v7, v1, [F

    .line 303
    .line 304
    aput v23, v7, v17

    .line 305
    .line 306
    const/16 v18, 0x1

    .line 307
    .line 308
    aput v0, v7, v18

    .line 309
    .line 310
    invoke-static {v7}, Landroid/animation/ValueAnimator;->ofFloat([F)Landroid/animation/ValueAnimator;

    .line 311
    .line 312
    .line 313
    move-result-object v0

    .line 314
    move-object v7, v2

    .line 315
    invoke-virtual/range {v16 .. v16}, Lj$/time/Duration;->toMillis()J

    .line 316
    .line 317
    .line 318
    move-result-wide v1

    .line 319
    invoke-virtual {v0, v1, v2}, Landroid/animation/ValueAnimator;->setDuration(J)Landroid/animation/ValueAnimator;

    .line 320
    .line 321
    .line 322
    new-instance v1, Lggm;

    .line 323
    .line 324
    const/4 v2, 0x4

    .line 325
    invoke-direct {v1, v9, v0, v2}, Lggm;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 326
    .line 327
    .line 328
    invoke-virtual {v0, v1}, Landroid/animation/ValueAnimator;->addUpdateListener(Landroid/animation/ValueAnimator$AnimatorUpdateListener;)V

    .line 329
    .line 330
    .line 331
    new-instance v1, Lkzx;

    .line 332
    .line 333
    invoke-direct {v1, v11}, Lkzx;-><init>(Lacxh;)V

    .line 334
    .line 335
    .line 336
    invoke-virtual {v0, v1}, Landroid/animation/ValueAnimator;->addListener(Landroid/animation/Animator$AnimatorListener;)V

    .line 337
    .line 338
    .line 339
    invoke-virtual {v0}, Landroid/animation/ValueAnimator;->start()V

    .line 340
    .line 341
    .line 342
    iput-object v0, v9, Lkzy;->i:Landroid/animation/ValueAnimator;

    .line 343
    .line 344
    goto :goto_3

    .line 345
    :cond_8
    move-object/from16 v16, v1

    .line 346
    .line 347
    move-object v7, v2

    .line 348
    iput v0, v9, Lkzy;->g:F

    .line 349
    .line 350
    invoke-interface {v11}, Lacxh;->a()Ljava/lang/Object;

    .line 351
    .line 352
    .line 353
    :goto_3
    iget-object v0, v9, Lkzy;->b:Ljava/util/Map;

    .line 354
    .line 355
    invoke-static {v0, v10, v12}, Lj$/util/Map$-EL;->getOrDefault(Ljava/util/Map;Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 356
    .line 357
    .line 358
    move-result-object v0

    .line 359
    check-cast v0, Ljava/lang/Number;

    .line 360
    .line 361
    invoke-virtual {v0}, Ljava/lang/Number;->floatValue()F

    .line 362
    .line 363
    .line 364
    move-result v0

    .line 365
    iget-object v1, v9, Lkzy;->h:Landroid/animation/ValueAnimator;

    .line 366
    .line 367
    if-eqz v1, :cond_9

    .line 368
    .line 369
    invoke-virtual {v1}, Landroid/animation/ValueAnimator;->cancel()V

    .line 370
    .line 371
    .line 372
    :cond_9
    invoke-virtual/range {v16 .. v16}, Lj$/time/Duration;->isZero()Z

    .line 373
    .line 374
    .line 375
    move-result v1

    .line 376
    if-nez v1, :cond_a

    .line 377
    .line 378
    iget v1, v9, Lkzy;->f:F

    .line 379
    .line 380
    cmpg-float v10, v1, v0

    .line 381
    .line 382
    if-eqz v10, :cond_a

    .line 383
    .line 384
    const/4 v10, 0x2

    .line 385
    new-array v10, v10, [F

    .line 386
    .line 387
    aput v1, v10, v17

    .line 388
    .line 389
    const/16 v18, 0x1

    .line 390
    .line 391
    aput v0, v10, v18

    .line 392
    .line 393
    invoke-static {v10}, Landroid/animation/ValueAnimator;->ofFloat([F)Landroid/animation/ValueAnimator;

    .line 394
    .line 395
    .line 396
    move-result-object v0

    .line 397
    invoke-virtual/range {v16 .. v16}, Lj$/time/Duration;->toMillis()J

    .line 398
    .line 399
    .line 400
    move-result-wide v10

    .line 401
    invoke-virtual {v0, v10, v11}, Landroid/animation/ValueAnimator;->setDuration(J)Landroid/animation/ValueAnimator;

    .line 402
    .line 403
    .line 404
    new-instance v1, Lggm;

    .line 405
    .line 406
    const/4 v10, 0x5

    .line 407
    invoke-direct {v1, v9, v0, v10}, Lggm;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 408
    .line 409
    .line 410
    invoke-virtual {v0, v1}, Landroid/animation/ValueAnimator;->addUpdateListener(Landroid/animation/ValueAnimator$AnimatorUpdateListener;)V

    .line 411
    .line 412
    .line 413
    invoke-virtual {v0}, Landroid/animation/ValueAnimator;->start()V

    .line 414
    .line 415
    .line 416
    iput-object v0, v9, Lkzy;->h:Landroid/animation/ValueAnimator;

    .line 417
    .line 418
    goto :goto_4

    .line 419
    :cond_a
    iput v0, v9, Lkzy;->f:F

    .line 420
    .line 421
    goto :goto_4

    .line 422
    :cond_b
    move-object/from16 v22, v7

    .line 423
    .line 424
    move/from16 v21, v11

    .line 425
    .line 426
    move-object v7, v2

    .line 427
    :goto_4
    const v0, 0x7f0b038c

    .line 428
    .line 429
    .line 430
    invoke-virtual {v8, v0}, Landroid/view/ViewGroup;->findViewById(I)Landroid/view/View;

    .line 431
    .line 432
    .line 433
    move-result-object v0

    .line 434
    check-cast v0, Landroid/widget/ImageView;

    .line 435
    .line 436
    iget v1, v14, Lkpc;->c:I

    .line 437
    .line 438
    invoke-virtual {v8}, Landroid/view/ViewGroup;->getContext()Landroid/content/Context;

    .line 439
    .line 440
    .line 441
    move-result-object v9

    .line 442
    if-eqz v1, :cond_c

    .line 443
    .line 444
    if-eqz v0, :cond_c

    .line 445
    .line 446
    move/from16 v10, v17

    .line 447
    .line 448
    invoke-virtual {v0, v10}, Landroid/widget/ImageView;->setVisibility(I)V

    .line 449
    .line 450
    .line 451
    invoke-virtual {v9, v1}, Landroid/content/Context;->getDrawable(I)Landroid/graphics/drawable/Drawable;

    .line 452
    .line 453
    .line 454
    move-result-object v1

    .line 455
    invoke-virtual {v0, v1}, Landroid/widget/ImageView;->setImageDrawable(Landroid/graphics/drawable/Drawable;)V

    .line 456
    .line 457
    .line 458
    :cond_c
    iget-boolean v0, v14, Lkpc;->f:Z

    .line 459
    .line 460
    if-eqz v0, :cond_d

    .line 461
    .line 462
    new-instance v0, Lkpd;

    .line 463
    .line 464
    invoke-direct {v0, v9, v8}, Lkpd;-><init>(Landroid/content/Context;Landroid/view/ViewGroup;)V

    .line 465
    .line 466
    .line 467
    invoke-virtual {v8, v0}, Landroid/view/ViewGroup;->addOnAttachStateChangeListener(Landroid/view/View$OnAttachStateChangeListener;)V

    .line 468
    .line 469
    .line 470
    :cond_d
    iget-boolean v0, v14, Lkpc;->i:Z

    .line 471
    .line 472
    if-eqz v0, :cond_e

    .line 473
    .line 474
    const/4 v10, 0x0

    .line 475
    invoke-virtual {v8, v10}, Landroid/view/ViewGroup;->setEnabled(Z)V

    .line 476
    .line 477
    .line 478
    invoke-virtual {v8, v10}, Landroid/view/ViewGroup;->setVisibility(I)V

    .line 479
    .line 480
    .line 481
    const v1, 0x3ea8f5c3    # 0.33f

    .line 482
    .line 483
    .line 484
    invoke-virtual {v8, v1}, Landroid/view/ViewGroup;->setAlpha(F)V

    .line 485
    .line 486
    .line 487
    :cond_e
    xor-int/lit8 v0, v0, 0x1

    .line 488
    .line 489
    invoke-static {v8, v0}, Lpjh;->bk(Landroid/view/View;Z)V

    .line 490
    .line 491
    .line 492
    iget-object v0, v14, Lkpc;->e:Ljava/lang/String;

    .line 493
    .line 494
    invoke-virtual {v0}, Ljava/lang/String;->isEmpty()Z

    .line 495
    .line 496
    .line 497
    move-result v1

    .line 498
    if-nez v1, :cond_14

    .line 499
    .line 500
    invoke-virtual {v4, v0}, Lkpq;->a(Ljava/lang/String;)Landroid/text/Spanned;

    .line 501
    .line 502
    .line 503
    move-result-object v0

    .line 504
    invoke-interface {v0}, Ljava/lang/CharSequence;->toString()Ljava/lang/String;

    .line 505
    .line 506
    .line 507
    move-result-object v1

    .line 508
    const-string v9, "%B"

    .line 509
    .line 510
    invoke-virtual {v1, v9}, Ljava/lang/String;->indexOf(Ljava/lang/String;)I

    .line 511
    .line 512
    .line 513
    move-result v1

    .line 514
    const/4 v9, -0x1

    .line 515
    const-string v10, "maybeAddSurroundingText"

    .line 516
    .line 517
    if-ne v1, v9, :cond_f

    .line 518
    .line 519
    sget-object v0, Lkpe;->a:Lxhg;

    .line 520
    .line 521
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 522
    .line 523
    .line 524
    move-result-object v0

    .line 525
    check-cast v0, Lxhd;

    .line 526
    .line 527
    const/16 v1, 0x3f

    .line 528
    .line 529
    invoke-interface {v0, v6, v10, v1, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 530
    .line 531
    .line 532
    move-result-object v0

    .line 533
    check-cast v0, Lxhd;

    .line 534
    .line 535
    const-string v1, "Surrounding text missing placeholder [SDG]"

    .line 536
    .line 537
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 538
    .line 539
    .line 540
    goto/16 :goto_6

    .line 541
    .line 542
    :cond_f
    const v9, 0x7f0e081d

    .line 543
    .line 544
    .line 545
    const/4 v11, 0x0

    .line 546
    invoke-virtual {v7, v9, v15, v11}, Landroid/view/LayoutInflater;->inflate(ILandroid/view/ViewGroup;Z)Landroid/view/View;

    .line 547
    .line 548
    .line 549
    move-result-object v9

    .line 550
    instance-of v11, v9, Landroid/view/ViewGroup;

    .line 551
    .line 552
    if-nez v11, :cond_10

    .line 553
    .line 554
    sget-object v0, Lkpe;->a:Lxhg;

    .line 555
    .line 556
    invoke-virtual {v0}, Lxgw;->c()Lxhu;

    .line 557
    .line 558
    .line 559
    move-result-object v0

    .line 560
    check-cast v0, Lxhd;

    .line 561
    .line 562
    const/16 v1, 0x47

    .line 563
    .line 564
    invoke-interface {v0, v6, v10, v1, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 565
    .line 566
    .line 567
    move-result-object v0

    .line 568
    check-cast v0, Lxhd;

    .line 569
    .line 570
    invoke-interface {v0, v13}, Lxhd;->t(Ljava/lang/String;)V

    .line 571
    .line 572
    .line 573
    goto/16 :goto_6

    .line 574
    .line 575
    :cond_10
    invoke-virtual {v8}, Landroid/view/ViewGroup;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 576
    .line 577
    .line 578
    move-result-object v11

    .line 579
    if-nez v11, :cond_11

    .line 580
    .line 581
    sget-object v0, Lkpe;->a:Lxhg;

    .line 582
    .line 583
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 584
    .line 585
    .line 586
    move-result-object v0

    .line 587
    check-cast v0, Lxhd;

    .line 588
    .line 589
    const/16 v1, 0x4c

    .line 590
    .line 591
    invoke-interface {v0, v6, v10, v1, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 592
    .line 593
    .line 594
    move-result-object v0

    .line 595
    check-cast v0, Lxhd;

    .line 596
    .line 597
    const-string v1, "Layout params is null [SDG]"

    .line 598
    .line 599
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 600
    .line 601
    .line 602
    goto :goto_6

    .line 603
    :cond_11
    move-object v12, v9

    .line 604
    check-cast v12, Landroid/view/ViewGroup;

    .line 605
    .line 606
    const v3, 0x7f0b2a5d

    .line 607
    .line 608
    .line 609
    invoke-virtual {v12, v3}, Landroid/view/ViewGroup;->findViewById(I)Landroid/view/View;

    .line 610
    .line 611
    .line 612
    move-result-object v3

    .line 613
    check-cast v3, Landroid/widget/FrameLayout;

    .line 614
    .line 615
    invoke-virtual {v3, v8, v11}, Landroid/widget/FrameLayout;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    .line 616
    .line 617
    .line 618
    const/4 v10, 0x0

    .line 619
    invoke-interface {v0, v10, v1}, Ljava/lang/CharSequence;->subSequence(II)Ljava/lang/CharSequence;

    .line 620
    .line 621
    .line 622
    move-result-object v3

    .line 623
    add-int/lit8 v1, v1, 0x2

    .line 624
    .line 625
    invoke-interface {v0}, Ljava/lang/CharSequence;->length()I

    .line 626
    .line 627
    .line 628
    move-result v6

    .line 629
    invoke-interface {v0, v1, v6}, Ljava/lang/CharSequence;->subSequence(II)Ljava/lang/CharSequence;

    .line 630
    .line 631
    .line 632
    move-result-object v0

    .line 633
    invoke-interface {v3}, Ljava/lang/CharSequence;->length()I

    .line 634
    .line 635
    .line 636
    move-result v1

    .line 637
    const/16 v6, 0x8

    .line 638
    .line 639
    const v8, 0x7f0b2a61

    .line 640
    .line 641
    .line 642
    if-lez v1, :cond_12

    .line 643
    .line 644
    invoke-virtual {v12, v8}, Landroid/view/ViewGroup;->findViewById(I)Landroid/view/View;

    .line 645
    .line 646
    .line 647
    move-result-object v1

    .line 648
    check-cast v1, Landroid/widget/TextView;

    .line 649
    .line 650
    invoke-virtual {v1, v3}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V

    .line 651
    .line 652
    .line 653
    goto :goto_5

    .line 654
    :cond_12
    invoke-virtual {v12, v8}, Landroid/view/ViewGroup;->findViewById(I)Landroid/view/View;

    .line 655
    .line 656
    .line 657
    move-result-object v1

    .line 658
    check-cast v1, Landroid/widget/TextView;

    .line 659
    .line 660
    invoke-virtual {v1, v6}, Landroid/widget/TextView;->setVisibility(I)V

    .line 661
    .line 662
    .line 663
    :goto_5
    invoke-interface {v0}, Ljava/lang/CharSequence;->length()I

    .line 664
    .line 665
    .line 666
    move-result v1

    .line 667
    const v3, 0x7f0b2a60

    .line 668
    .line 669
    .line 670
    if-lez v1, :cond_13

    .line 671
    .line 672
    invoke-virtual {v12, v3}, Landroid/view/ViewGroup;->findViewById(I)Landroid/view/View;

    .line 673
    .line 674
    .line 675
    move-result-object v1

    .line 676
    check-cast v1, Landroid/widget/TextView;

    .line 677
    .line 678
    invoke-virtual {v1, v0}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V

    .line 679
    .line 680
    .line 681
    goto :goto_7

    .line 682
    :cond_13
    invoke-virtual {v12, v3}, Landroid/view/ViewGroup;->findViewById(I)Landroid/view/View;

    .line 683
    .line 684
    .line 685
    move-result-object v0

    .line 686
    check-cast v0, Landroid/widget/TextView;

    .line 687
    .line 688
    invoke-virtual {v0, v6}, Landroid/widget/TextView;->setVisibility(I)V

    .line 689
    .line 690
    .line 691
    goto :goto_7

    .line 692
    :cond_14
    :goto_6
    move-object v12, v8

    .line 693
    :goto_7
    if-eqz v12, :cond_17

    .line 694
    .line 695
    invoke-virtual {v5, v12}, Lwys;->h(Ljava/lang/Object;)V

    .line 696
    .line 697
    .line 698
    move-object/from16 v0, v22

    .line 699
    .line 700
    invoke-virtual {v0, v14}, Lwys;->h(Ljava/lang/Object;)V

    .line 701
    .line 702
    .line 703
    move-object/from16 v1, p2

    .line 704
    .line 705
    move/from16 v9, v21

    .line 706
    .line 707
    invoke-virtual {v1, v9}, Lwyx;->get(I)Ljava/lang/Object;

    .line 708
    .line 709
    .line 710
    move-result-object v3

    .line 711
    check-cast v3, Lkpc;

    .line 712
    .line 713
    iget-boolean v3, v3, Lkpc;->h:Z

    .line 714
    .line 715
    if-eqz v3, :cond_15

    .line 716
    .line 717
    move-object/from16 v3, p0

    .line 718
    .line 719
    iget-object v6, v3, Lknt;->h:Lj$/util/Optional;

    .line 720
    .line 721
    invoke-virtual {v6}, Lj$/util/Optional;->isEmpty()Z

    .line 722
    .line 723
    .line 724
    move-result v6

    .line 725
    if-eqz v6, :cond_16

    .line 726
    .line 727
    invoke-static {v9}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 728
    .line 729
    .line 730
    move-result-object v6

    .line 731
    invoke-static {v6}, Lj$/util/Optional;->of(Ljava/lang/Object;)Lj$/util/Optional;

    .line 732
    .line 733
    .line 734
    move-result-object v6

    .line 735
    iput-object v6, v3, Lknt;->h:Lj$/util/Optional;

    .line 736
    .line 737
    goto :goto_8

    .line 738
    :cond_15
    move-object/from16 v3, p0

    .line 739
    .line 740
    :cond_16
    :goto_8
    add-int/lit8 v11, v9, 0x1

    .line 741
    .line 742
    goto :goto_9

    .line 743
    :cond_17
    move-object/from16 v3, p0

    .line 744
    .line 745
    move-object/from16 v1, p2

    .line 746
    .line 747
    move/from16 v9, v21

    .line 748
    .line 749
    move-object/from16 v0, v22

    .line 750
    .line 751
    move v11, v9

    .line 752
    :goto_9
    add-int/lit8 v10, v19, 0x1

    .line 753
    .line 754
    move-object v2, v7

    .line 755
    move/from16 v8, v20

    .line 756
    .line 757
    const/4 v9, 0x0

    .line 758
    move-object v7, v0

    .line 759
    move-object v0, v1

    .line 760
    move-object v1, v3

    .line 761
    goto/16 :goto_1

    .line 762
    .line 763
    :cond_18
    move-object v3, v1

    .line 764
    move-object v0, v7

    .line 765
    invoke-virtual {v5}, Lwys;->g()Lwyx;

    .line 766
    .line 767
    .line 768
    move-result-object v1

    .line 769
    invoke-virtual {v0}, Lwys;->g()Lwyx;

    .line 770
    .line 771
    .line 772
    move-result-object v5

    .line 773
    iget-object v0, v3, Lknt;->e:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;

    .line 774
    .line 775
    if-nez v0, :cond_19

    .line 776
    .line 777
    const/4 v2, 0x0

    .line 778
    goto :goto_a

    .line 779
    :cond_19
    const v2, 0x7f0b057c

    .line 780
    .line 781
    .line 782
    const/4 v10, 0x0

    .line 783
    invoke-virtual {v0, v2, v10}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;->B(IZ)Landroid/view/View;

    .line 784
    .line 785
    .line 786
    move-result-object v12

    .line 787
    move-object v2, v12

    .line 788
    :goto_a
    sget-object v0, Lrbk;->a:Ljava/util/Set;

    .line 789
    .line 790
    new-instance v7, Lrbj;

    .line 791
    .line 792
    invoke-direct {v7}, Lrbj;-><init>()V

    .line 793
    .line 794
    .line 795
    sget-object v0, Lrbl;->e:Lrbl;

    .line 796
    .line 797
    invoke-virtual {v7, v0}, Lrbj;->b(Lrbl;)V

    .line 798
    .line 799
    .line 800
    const-string v0, "nga_dictation"

    .line 801
    .line 802
    invoke-virtual {v7, v0}, Lrbj;->d(Ljava/lang/String;)V

    .line 803
    .line 804
    .line 805
    invoke-virtual {v7}, Lrbj;->c()V

    .line 806
    .line 807
    .line 808
    invoke-virtual {v7, v1}, Lrbj;->e(Ljava/util/List;)V

    .line 809
    .line 810
    .line 811
    new-instance v0, Lfqs;

    .line 812
    .line 813
    const/4 v6, 0x2

    .line 814
    move-object v4, v3

    .line 815
    move-object v3, v1

    .line 816
    move-object v1, v4

    .line 817
    move-object/from16 v4, p1

    .line 818
    .line 819
    invoke-direct/range {v0 .. v6}, Lfqs;-><init>(Lknt;Landroid/view/View;Lwyx;Landroid/content/Context;Lwyx;I)V

    .line 820
    .line 821
    .line 822
    iput-object v0, v7, Lrbj;->a:Lacxh;

    .line 823
    .line 824
    new-instance v0, Lkmv;

    .line 825
    .line 826
    const/4 v10, 0x2

    .line 827
    invoke-direct {v0, v2, v10}, Lkmv;-><init>(Ljava/lang/Object;I)V

    .line 828
    .line 829
    .line 830
    iput-object v0, v7, Lrbj;->d:Lacxh;

    .line 831
    .line 832
    invoke-virtual {v7}, Lrbj;->a()Lrbk;

    .line 833
    .line 834
    .line 835
    move-result-object v0

    .line 836
    iput-object v0, v1, Lknt;->g:Lrbk;

    .line 837
    .line 838
    invoke-static {}, Lipw;->a()Lipu;

    .line 839
    .line 840
    .line 841
    move-result-object v2

    .line 842
    iget-object v2, v2, Lipu;->b:Lips;

    .line 843
    .line 844
    sget-object v3, Lips;->c:Lips;

    .line 845
    .line 846
    if-ne v2, v3, :cond_1a

    .line 847
    .line 848
    invoke-virtual {v1}, Lknt;->c()V

    .line 849
    .line 850
    .line 851
    :cond_1a
    new-instance v2, Ljava/util/EnumMap;

    .line 852
    .line 853
    const-class v3, Lqgi;

    .line 854
    .line 855
    invoke-direct {v2, v3}, Ljava/util/EnumMap;-><init>(Ljava/lang/Class;)V

    .line 856
    .line 857
    .line 858
    iget-object v1, v1, Lknt;->i:Lqgi;

    .line 859
    .line 860
    invoke-interface {v2, v1, v0}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 861
    .line 862
    .line 863
    sget-object v0, Lpvy;->c:Lpvy;

    .line 864
    .line 865
    invoke-static {v2, v0}, Lrbg;->c(Ljava/util/Map;Lpvy;)V

    .line 866
    .line 867
    .line 868
    return-void
.end method

.method public final g(I)V
    .locals 1

    .line 1
    iget-object p0, p0, Lknt;->f:Landroid/view/View;

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    invoke-virtual {p0}, Landroid/view/View;->getVisibility()I

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    if-eq v0, p1, :cond_0

    .line 10
    .line 11
    invoke-virtual {p0, p1}, Landroid/view/View;->setVisibility(I)V

    .line 12
    .line 13
    .line 14
    :cond_0
    return-void
.end method

.method final h(Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;)V
    .locals 1

    .line 1
    iput-object p1, p0, Lknt;->e:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;

    .line 2
    .line 3
    iget-object v0, p0, Lknt;->d:Lkab;

    .line 4
    .line 5
    invoke-virtual {v0, p1}, Lkab;->g(Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;)V

    .line 6
    .line 7
    .line 8
    if-nez p1, :cond_0

    .line 9
    .line 10
    const/4 p1, 0x0

    .line 11
    iput-object p1, p0, Lknt;->f:Landroid/view/View;

    .line 12
    .line 13
    goto :goto_0

    .line 14
    :cond_0
    const v0, 0x7f0b2916

    .line 15
    .line 16
    .line 17
    invoke-virtual {p1, v0}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;->findViewById(I)Landroid/view/View;

    .line 18
    .line 19
    .line 20
    move-result-object p1

    .line 21
    iput-object p1, p0, Lknt;->f:Landroid/view/View;

    .line 22
    .line 23
    :goto_0
    return-void
.end method

.method final i(Ljava/lang/String;)V
    .locals 0

    .line 1
    iget-object p0, p0, Lknt;->d:Lkab;

    .line 2
    .line 3
    invoke-virtual {p0, p1}, Lkab;->h(Ljava/lang/CharSequence;)V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method final j(Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;)Z
    .locals 0

    .line 1
    iget-object p0, p0, Lknt;->e:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;

    .line 2
    .line 3
    if-ne p0, p1, :cond_0

    .line 4
    .line 5
    const/4 p0, 0x1

    .line 6
    goto :goto_0

    .line 7
    :cond_0
    const/4 p0, 0x0

    .line 8
    :goto_0
    return p0
.end method

.method final k()V
    .locals 1

    .line 1
    iget-object p0, p0, Lknt;->d:Lkab;

    .line 2
    .line 3
    const/4 v0, 0x0

    .line 4
    invoke-virtual {p0, v0}, Lkab;->b(Z)V

    .line 5
    .line 6
    .line 7
    return-void
.end method
