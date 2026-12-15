.class public final Lrko;
.super Lojv;
.source "PG"

# interfaces
.implements Lrli;


# static fields
.field public static final a:Lxhg;

.field public static final d:Lkwf;


# instance fields
.field public final b:Landroid/content/Context;

.field public c:Ljava/lang/Runnable;

.field private e:Z

.field private f:Ljava/util/concurrent/Future;

.field private g:Ljava/lang/Runnable;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    new-instance v0, Lkwf;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    sput-object v0, Lrko;->d:Lkwf;

    .line 7
    .line 8
    const-string v0, "com/google/android/libraries/inputmethod/stylus/education/StylusEducationPopupDialog"

    .line 9
    .line 10
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 11
    .line 12
    .line 13
    move-result-object v0

    .line 14
    sput-object v0, Lrko;->a:Lxhg;

    .line 15
    .line 16
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;)V
    .locals 1

    .line 1
    const-string v0, "applicationContext"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    invoke-direct {p0}, Lojv;-><init>()V

    .line 7
    .line 8
    .line 9
    iput-object p1, p0, Lrko;->b:Landroid/content/Context;

    .line 10
    .line 11
    return-void
.end method

.method private final A()V
    .locals 5

    .line 1
    iget-object v0, p0, Lrko;->f:Ljava/util/concurrent/Future;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    const/4 v1, 0x0

    .line 6
    invoke-interface {v0, v1}, Ljava/util/concurrent/Future;->cancel(Z)Z

    .line 7
    .line 8
    .line 9
    move-result v0

    .line 10
    const/4 v1, 0x1

    .line 11
    if-ne v0, v1, :cond_0

    .line 12
    .line 13
    sget-object v0, Lrko;->a:Lxhg;

    .line 14
    .line 15
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 16
    .line 17
    .line 18
    move-result-object v0

    .line 19
    const/16 v1, 0x7e

    .line 20
    .line 21
    const-string v2, "StylusEducationPopupDialog.kt"

    .line 22
    .line 23
    const-string v3, "com/google/android/libraries/inputmethod/stylus/education/StylusEducationPopupDialog"

    .line 24
    .line 25
    const-string v4, "cancelShowFirstTimeEducationFuture"

    .line 26
    .line 27
    invoke-interface {v0, v3, v4, v1, v2}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 28
    .line 29
    .line 30
    move-result-object v0

    .line 31
    check-cast v0, Lxhd;

    .line 32
    .line 33
    const-string v1, "First time education future cancelled"

    .line 34
    .line 35
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 36
    .line 37
    .line 38
    :cond_0
    const/4 v0, 0x0

    .line 39
    iput-object v0, p0, Lrko;->f:Ljava/util/concurrent/Future;

    .line 40
    .line 41
    return-void
.end method

.method public static final z(Landroid/view/View;Landroid/content/Context;I)Landroid/view/animation/Animation;
    .locals 5

    .line 1
    invoke-virtual {p1}, Landroid/content/Context;->getTheme()Landroid/content/res/Resources$Theme;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    const v1, 0x10100ae

    .line 6
    .line 7
    .line 8
    filled-new-array {v1}, [I

    .line 9
    .line 10
    .line 11
    move-result-object v1

    .line 12
    invoke-virtual {v0, v1}, Landroid/content/res/Resources$Theme;->obtainStyledAttributes([I)Landroid/content/res/TypedArray;

    .line 13
    .line 14
    .line 15
    move-result-object v1

    .line 16
    const-string v2, "obtainStyledAttributes(...)"

    .line 17
    .line 18
    invoke-static {v1, v2}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 19
    .line 20
    .line 21
    const/4 v3, 0x0

    .line 22
    invoke-virtual {v1, v3, v3}, Landroid/content/res/TypedArray;->getResourceId(II)I

    .line 23
    .line 24
    .line 25
    move-result v4

    .line 26
    invoke-virtual {v1}, Landroid/content/res/TypedArray;->recycle()V

    .line 27
    .line 28
    .line 29
    if-eqz v4, :cond_0

    .line 30
    .line 31
    filled-new-array {p2}, [I

    .line 32
    .line 33
    .line 34
    move-result-object p2

    .line 35
    invoke-virtual {v0, v4, p2}, Landroid/content/res/Resources$Theme;->obtainStyledAttributes(I[I)Landroid/content/res/TypedArray;

    .line 36
    .line 37
    .line 38
    move-result-object p2

    .line 39
    invoke-static {p2, v2}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 40
    .line 41
    .line 42
    invoke-virtual {p2, v3, v3}, Landroid/content/res/TypedArray;->getResourceId(II)I

    .line 43
    .line 44
    .line 45
    move-result v0

    .line 46
    invoke-virtual {p2}, Landroid/content/res/TypedArray;->recycle()V

    .line 47
    .line 48
    .line 49
    if-eqz v0, :cond_0

    .line 50
    .line 51
    invoke-static {p1, v0}, Landroid/view/animation/AnimationUtils;->loadAnimation(Landroid/content/Context;I)Landroid/view/animation/Animation;

    .line 52
    .line 53
    .line 54
    move-result-object p1

    .line 55
    invoke-virtual {p0, p1}, Landroid/view/View;->startAnimation(Landroid/view/animation/Animation;)V

    .line 56
    .line 57
    .line 58
    goto :goto_0

    .line 59
    :cond_0
    const/4 p1, 0x0

    .line 60
    :goto_0
    return-object p1
.end method


# virtual methods
.method protected final c()V
    .locals 0

    .line 1
    invoke-direct {p0}, Lrko;->A()V

    .line 2
    .line 3
    .line 4
    return-void
.end method

.method public final e(ZLjava/lang/Runnable;)Ljava/lang/Runnable;
    .locals 23

    .line 1
    invoke-virtual/range {p0 .. p0}, Lojv;->aj()Loki;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    invoke-virtual {v0}, Loki;->E()Lqxf;

    .line 6
    .line 7
    .line 8
    move-result-object v5

    .line 9
    invoke-virtual/range {p0 .. p0}, Lojv;->aj()Loki;

    .line 10
    .line 11
    .line 12
    move-result-object v0

    .line 13
    const/16 v1, -0x274c

    .line 14
    .line 15
    const/4 v2, 0x0

    .line 16
    invoke-static {v1, v2}, Lojj;->e(ILjava/lang/Object;)Lojj;

    .line 17
    .line 18
    .line 19
    move-result-object v1

    .line 20
    invoke-virtual {v0, v1}, Loki;->O(Lojj;)V

    .line 21
    .line 22
    .line 23
    invoke-virtual/range {p0 .. p0}, Lojv;->aj()Loki;

    .line 24
    .line 25
    .line 26
    move-result-object v0

    .line 27
    sget-object v1, Lqge;->j:Lqge;

    .line 28
    .line 29
    invoke-virtual {v0, v1}, Loki;->av(Lqge;)Z

    .line 30
    .line 31
    .line 32
    iget-object v0, v1, Lqge;->m:Ljava/lang/String;

    .line 33
    .line 34
    invoke-virtual/range {p0 .. p0}, Lojv;->aj()Loki;

    .line 35
    .line 36
    .line 37
    move-result-object v1

    .line 38
    const/16 v3, -0x2714

    .line 39
    .line 40
    invoke-static {v3, v0}, Lojj;->e(ILjava/lang/Object;)Lojj;

    .line 41
    .line 42
    .line 43
    move-result-object v0

    .line 44
    invoke-virtual {v1, v0}, Loki;->O(Lojj;)V

    .line 45
    .line 46
    .line 47
    invoke-static {}, Lmtq;->A()Z

    .line 48
    .line 49
    .line 50
    move-result v0

    .line 51
    if-eqz v0, :cond_0

    .line 52
    .line 53
    invoke-static {}, Lmtq;->j()V

    .line 54
    .line 55
    .line 56
    :cond_0
    invoke-virtual/range {p0 .. p0}, Lojv;->ag()Landroid/content/Context;

    .line 57
    .line 58
    .line 59
    move-result-object v0

    .line 60
    if-nez v0, :cond_1

    .line 61
    .line 62
    invoke-virtual/range {p0 .. p0}, Lojv;->aj()Loki;

    .line 63
    .line 64
    .line 65
    move-result-object v0

    .line 66
    invoke-virtual {v0}, Loki;->j()Landroid/content/Context;

    .line 67
    .line 68
    .line 69
    move-result-object v0

    .line 70
    const-string v1, "getKeyboardContext(...)"

    .line 71
    .line 72
    invoke-static {v0, v1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 73
    .line 74
    .line 75
    :cond_1
    invoke-static {v0}, Lpjh;->y(Landroid/content/Context;)Landroid/content/Context;

    .line 76
    .line 77
    .line 78
    move-result-object v8

    .line 79
    const-string v0, "of(...)"

    .line 80
    .line 81
    invoke-static {v8, v0}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 82
    .line 83
    .line 84
    const v0, 0x7f040401

    .line 85
    .line 86
    .line 87
    const v1, 0x7f150a46

    .line 88
    .line 89
    .line 90
    invoke-static {v8, v0, v1}, Lslw;->l(Landroid/content/Context;II)I

    .line 91
    .line 92
    .line 93
    move-result v0

    .line 94
    new-instance v3, Landroid/view/ContextThemeWrapper;

    .line 95
    .line 96
    invoke-direct {v3, v8, v0}, Landroid/view/ContextThemeWrapper;-><init>(Landroid/content/Context;I)V

    .line 97
    .line 98
    .line 99
    sget-object v0, Lrom;->l:Lpjh;

    .line 100
    .line 101
    invoke-virtual {v0, v8}, Lpjh;->bO(Landroid/content/Context;)Lrom;

    .line 102
    .line 103
    .line 104
    move-result-object v0

    .line 105
    invoke-virtual {v0}, Lrom;->n()Z

    .line 106
    .line 107
    .line 108
    move-result v15

    .line 109
    if-eqz v15, :cond_2

    .line 110
    .line 111
    invoke-virtual {v3}, Landroid/view/ContextThemeWrapper;->getTheme()Landroid/content/res/Resources$Theme;

    .line 112
    .line 113
    .line 114
    move-result-object v0

    .line 115
    const v1, 0x7f1501f0

    .line 116
    .line 117
    .line 118
    const/4 v4, 0x1

    .line 119
    invoke-virtual {v0, v1, v4}, Landroid/content/res/Resources$Theme;->applyStyle(IZ)V

    .line 120
    .line 121
    .line 122
    :cond_2
    invoke-static {v3}, Landroid/view/LayoutInflater;->from(Landroid/content/Context;)Landroid/view/LayoutInflater;

    .line 123
    .line 124
    .line 125
    move-result-object v9

    .line 126
    const v0, 0x7f0e0096

    .line 127
    .line 128
    .line 129
    invoke-virtual {v9, v0, v2}, Landroid/view/LayoutInflater;->inflate(ILandroid/view/ViewGroup;)Landroid/view/View;

    .line 130
    .line 131
    .line 132
    move-result-object v6

    .line 133
    const v0, 0x7f0b29e2

    .line 134
    .line 135
    .line 136
    invoke-virtual {v6, v0}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 137
    .line 138
    .line 139
    move-result-object v13

    .line 140
    const/high16 v0, -0x1000000

    .line 141
    .line 142
    invoke-virtual {v13, v0}, Landroid/view/View;->setBackgroundColor(I)V

    .line 143
    .line 144
    .line 145
    const/4 v0, 0x0

    .line 146
    invoke-virtual {v13, v0}, Landroid/view/View;->setAlpha(F)V

    .line 147
    .line 148
    .line 149
    const v0, 0x7f0b0224

    .line 150
    .line 151
    .line 152
    invoke-virtual {v6, v0}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 153
    .line 154
    .line 155
    move-result-object v0

    .line 156
    move-object v2, v0

    .line 157
    check-cast v2, Landroid/widget/FrameLayout;

    .line 158
    .line 159
    invoke-static {v2}, Lcom/google/android/material/bottomsheet/BottomSheetBehavior;->M(Landroid/view/View;)Lcom/google/android/material/bottomsheet/BottomSheetBehavior;

    .line 160
    .line 161
    .line 162
    move-result-object v0

    .line 163
    const-string v1, "from(...)"

    .line 164
    .line 165
    invoke-static {v0, v1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 166
    .line 167
    .line 168
    invoke-static {v0}, Lkwf;->U(Lcom/google/android/material/bottomsheet/BottomSheetBehavior;)V

    .line 169
    .line 170
    .line 171
    new-instance v0, Lfkf;

    .line 172
    .line 173
    const/4 v7, 0x4

    .line 174
    move-object/from16 v1, p0

    .line 175
    .line 176
    move-object v4, v13

    .line 177
    invoke-direct/range {v0 .. v7}, Lfkf;-><init>(Lrko;Landroid/widget/FrameLayout;Landroid/view/ContextThemeWrapper;Landroid/view/View;Lqxf;Landroid/view/View;I)V

    .line 178
    .line 179
    .line 180
    new-instance v1, Lrkk;

    .line 181
    .line 182
    const/4 v4, 0x0

    .line 183
    move/from16 v7, p1

    .line 184
    .line 185
    invoke-direct {v1, v7, v0, v4}, Lrkk;-><init>(ZLjava/lang/Runnable;I)V

    .line 186
    .line 187
    .line 188
    invoke-virtual {v13, v1}, Landroid/view/View;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 189
    .line 190
    .line 191
    const v1, 0x7f0e07a4

    .line 192
    .line 193
    .line 194
    invoke-virtual {v9, v1, v2}, Landroid/view/LayoutInflater;->inflate(ILandroid/view/ViewGroup;)Landroid/view/View;

    .line 195
    .line 196
    .line 197
    move-result-object v18

    .line 198
    new-instance v14, Lrkj;

    .line 199
    .line 200
    invoke-virtual/range {p0 .. p0}, Lojv;->aj()Loki;

    .line 201
    .line 202
    .line 203
    move-result-object v17

    .line 204
    invoke-static/range {v18 .. v18}, Lacyo;->c(Ljava/lang/Object;)V

    .line 205
    .line 206
    .line 207
    new-instance v1, Lqm;

    .line 208
    .line 209
    const/16 v7, 0x11

    .line 210
    .line 211
    move-object/from16 v9, p2

    .line 212
    .line 213
    invoke-direct {v1, v9, v0, v7}, Lqm;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 214
    .line 215
    .line 216
    const/16 v19, 0x1

    .line 217
    .line 218
    const/16 v20, 0x0

    .line 219
    .line 220
    const/16 v21, 0x0

    .line 221
    .line 222
    move-object/from16 v22, v1

    .line 223
    .line 224
    move-object/from16 v16, v14

    .line 225
    .line 226
    invoke-direct/range {v16 .. v22}, Lrkj;-><init>(Loki;Landroid/view/View;ZLandroid/content/Intent;Landroid/os/Bundle;Lacxh;)V

    .line 227
    .line 228
    .line 229
    move-object/from16 v1, v18

    .line 230
    .line 231
    invoke-static {}, Lqyi;->v()Lqye;

    .line 232
    .line 233
    .line 234
    move-result-object v7

    .line 235
    invoke-interface {v5}, Lqxf;->a()Landroid/view/View;

    .line 236
    .line 237
    .line 238
    move-result-object v9

    .line 239
    invoke-virtual {v7, v9}, Lqye;->e(Landroid/view/View;)V

    .line 240
    .line 241
    .line 242
    invoke-virtual {v7, v6}, Lqye;->F(Landroid/view/View;)V

    .line 243
    .line 244
    .line 245
    const/16 v9, 0xc00

    .line 246
    .line 247
    invoke-virtual {v7, v9}, Lqye;->w(I)V

    .line 248
    .line 249
    .line 250
    const/4 v9, -0x1

    .line 251
    invoke-virtual {v7, v9}, Lqye;->u(I)V

    .line 252
    .line 253
    .line 254
    new-instance v9, Lrkm;

    .line 255
    .line 256
    move-object/from16 v10, p0

    .line 257
    .line 258
    move-object v11, v2

    .line 259
    move-object v12, v3

    .line 260
    invoke-direct/range {v9 .. v14}, Lrkm;-><init>(Lrko;Landroid/widget/FrameLayout;Landroid/view/ContextThemeWrapper;Landroid/view/View;Lrkj;)V

    .line 261
    .line 262
    .line 263
    iput-object v9, v7, Lqye;->d:Lqxc;

    .line 264
    .line 265
    invoke-virtual {v7}, Lqye;->c()Lqyi;

    .line 266
    .line 267
    .line 268
    move-result-object v2

    .line 269
    invoke-interface {v5, v2}, Lqxf;->v(Lqyi;)V

    .line 270
    .line 271
    .line 272
    invoke-virtual {v6, v4}, Landroid/view/View;->setFitsSystemWindows(Z)V

    .line 273
    .line 274
    .line 275
    const v2, 0x7f0b01f4

    .line 276
    .line 277
    .line 278
    invoke-virtual {v6, v2}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 279
    .line 280
    .line 281
    move-result-object v2

    .line 282
    const-string v3, "findViewById(...)"

    .line 283
    .line 284
    invoke-static {v2, v3}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 285
    .line 286
    .line 287
    invoke-virtual {v2, v4}, Landroid/view/View;->setFitsSystemWindows(Z)V

    .line 288
    .line 289
    .line 290
    if-eqz v15, :cond_3

    .line 291
    .line 292
    new-instance v2, Lrkl;

    .line 293
    .line 294
    invoke-direct {v2, v8}, Lrkl;-><init>(Landroid/content/Context;)V

    .line 295
    .line 296
    .line 297
    invoke-virtual {v1, v2}, Landroid/view/View;->setOnApplyWindowInsetsListener(Landroid/view/View$OnApplyWindowInsetsListener;)V

    .line 298
    .line 299
    .line 300
    :cond_3
    return-object v0
.end method

.method public final hE()Z
    .locals 0

    .line 1
    const/4 p0, 0x1

    .line 2
    return p0
.end method

.method public final n()Z
    .locals 0

    .line 1
    const/4 p0, 0x1

    .line 2
    return p0
.end method

.method public final t(Landroid/view/inputmethod/EditorInfo;)V
    .locals 7

    .line 1
    const-string v0, "editorInfo"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    iget-boolean v0, p0, Lrko;->e:Z

    .line 7
    .line 8
    const-string v1, "onEditorTappedWithStylus"

    .line 9
    .line 10
    const-string v2, "com/google/android/libraries/inputmethod/stylus/education/StylusEducationPopupDialog"

    .line 11
    .line 12
    const-string v3, "StylusEducationPopupDialog.kt"

    .line 13
    .line 14
    if-eqz v0, :cond_0

    .line 15
    .line 16
    sget-object p0, Lrko;->a:Lxhg;

    .line 17
    .line 18
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 19
    .line 20
    .line 21
    move-result-object p0

    .line 22
    const/16 p1, 0x42

    .line 23
    .line 24
    invoke-interface {p0, v2, v1, p1, v3}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 25
    .line 26
    .line 27
    move-result-object p0

    .line 28
    check-cast p0, Lxhd;

    .line 29
    .line 30
    const-string p1, "First time education not shown as handwriting started"

    .line 31
    .line 32
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 33
    .line 34
    .line 35
    goto :goto_0

    .line 36
    :cond_0
    invoke-direct {p0}, Lrko;->A()V

    .line 37
    .line 38
    .line 39
    iget-object v0, p0, Lrko;->c:Ljava/lang/Runnable;

    .line 40
    .line 41
    if-nez v0, :cond_1

    .line 42
    .line 43
    iget-object v0, p0, Lrko;->b:Landroid/content/Context;

    .line 44
    .line 45
    invoke-static {v0}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 46
    .line 47
    .line 48
    move-result-object v4

    .line 49
    const-string v5, "stylus_first_time_education"

    .line 50
    .line 51
    const/4 v6, 0x0

    .line 52
    invoke-virtual {v4, v5, v6, v6}, Lqzm;->am(Ljava/lang/String;ZZ)Z

    .line 53
    .line 54
    .line 55
    move-result v4

    .line 56
    if-nez v4, :cond_2

    .line 57
    .line 58
    invoke-static {v0, p1}, Lodi;->I(Landroid/content/Context;Landroid/view/inputmethod/EditorInfo;)Z

    .line 59
    .line 60
    .line 61
    move-result v0

    .line 62
    if-nez v0, :cond_2

    .line 63
    .line 64
    invoke-static {p1}, Lodi;->E(Landroid/view/inputmethod/EditorInfo;)Z

    .line 65
    .line 66
    .line 67
    move-result v0

    .line 68
    if-nez v0, :cond_2

    .line 69
    .line 70
    invoke-static {p1}, Lodi;->N(Landroid/view/inputmethod/EditorInfo;)Z

    .line 71
    .line 72
    .line 73
    move-result v0

    .line 74
    if-nez v0, :cond_2

    .line 75
    .line 76
    invoke-static {p1}, Lodi;->Q(Landroid/view/inputmethod/EditorInfo;)Z

    .line 77
    .line 78
    .line 79
    move-result v0

    .line 80
    if-nez v0, :cond_2

    .line 81
    .line 82
    invoke-static {p1}, Lodi;->D(Landroid/view/inputmethod/EditorInfo;)Z

    .line 83
    .line 84
    .line 85
    move-result p1

    .line 86
    if-nez p1, :cond_2

    .line 87
    .line 88
    sget-object p1, Lrko;->a:Lxhg;

    .line 89
    .line 90
    invoke-virtual {p1}, Lxgw;->b()Lxhu;

    .line 91
    .line 92
    .line 93
    move-result-object p1

    .line 94
    const/16 v0, 0x4b

    .line 95
    .line 96
    invoke-interface {p1, v2, v1, v0, v3}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 97
    .line 98
    .line 99
    move-result-object p1

    .line 100
    check-cast p1, Lxhd;

    .line 101
    .line 102
    const-string v0, "Schedule to show first time education"

    .line 103
    .line 104
    invoke-interface {p1, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 105
    .line 106
    .line 107
    sget-object p1, Lnqi;->a:Lnqi;

    .line 108
    .line 109
    new-instance v0, Lqsb;

    .line 110
    .line 111
    const/16 v1, 0xe

    .line 112
    .line 113
    invoke-direct {v0, p0, v1}, Lqsb;-><init>(Ljava/lang/Object;I)V

    .line 114
    .line 115
    .line 116
    const-wide/16 v1, 0x12c

    .line 117
    .line 118
    sget-object v3, Ljava/util/concurrent/TimeUnit;->MILLISECONDS:Ljava/util/concurrent/TimeUnit;

    .line 119
    .line 120
    invoke-interface {p1, v0, v1, v2, v3}, Lycf;->a(Ljava/lang/Runnable;JLjava/util/concurrent/TimeUnit;)Lycd;

    .line 121
    .line 122
    .line 123
    move-result-object p1

    .line 124
    iput-object p1, p0, Lrko;->f:Ljava/util/concurrent/Future;

    .line 125
    .line 126
    goto :goto_0

    .line 127
    :cond_1
    sget-object p0, Lrko;->a:Lxhg;

    .line 128
    .line 129
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 130
    .line 131
    .line 132
    move-result-object p0

    .line 133
    const/16 p1, 0x47

    .line 134
    .line 135
    invoke-interface {p0, v2, v1, p1, v3}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 136
    .line 137
    .line 138
    move-result-object p0

    .line 139
    check-cast p0, Lxhd;

    .line 140
    .line 141
    const-string p1, "First time education not shown as dialog is already showing"

    .line 142
    .line 143
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 144
    .line 145
    .line 146
    :cond_2
    :goto_0
    return-void
.end method

.method public final u()V
    .locals 1

    .line 1
    const/4 v0, 0x0

    .line 2
    iput-boolean v0, p0, Lrko;->e:Z

    .line 3
    .line 4
    return-void
.end method

.method public final v()V
    .locals 0

    .line 1
    invoke-direct {p0}, Lrko;->A()V

    .line 2
    .line 3
    .line 4
    return-void
.end method

.method public final w()V
    .locals 1

    .line 1
    invoke-direct {p0}, Lrko;->A()V

    .line 2
    .line 3
    .line 4
    const/4 v0, 0x1

    .line 5
    iput-boolean v0, p0, Lrko;->e:Z

    .line 6
    .line 7
    return-void
.end method

.method public final x(Ljava/lang/Runnable;)V
    .locals 0

    .line 1
    iput-object p1, p0, Lrko;->g:Ljava/lang/Runnable;

    .line 2
    .line 3
    return-void
.end method

.method public final y()V
    .locals 2

    .line 1
    invoke-direct {p0}, Lrko;->A()V

    .line 2
    .line 3
    .line 4
    iget-object v0, p0, Lrko;->g:Ljava/lang/Runnable;

    .line 5
    .line 6
    if-eqz v0, :cond_0

    .line 7
    .line 8
    invoke-interface {v0}, Ljava/lang/Runnable;->run()V

    .line 9
    .line 10
    .line 11
    goto :goto_0

    .line 12
    :cond_0
    iget-object v0, p0, Lrko;->c:Ljava/lang/Runnable;

    .line 13
    .line 14
    if-nez v0, :cond_1

    .line 15
    .line 16
    const/4 v0, 0x1

    .line 17
    const/4 v1, 0x0

    .line 18
    invoke-virtual {p0, v0, v1}, Lrko;->e(ZLjava/lang/Runnable;)Ljava/lang/Runnable;

    .line 19
    .line 20
    .line 21
    move-result-object v0

    .line 22
    iput-object v0, p0, Lrko;->c:Ljava/lang/Runnable;

    .line 23
    .line 24
    goto :goto_0

    .line 25
    :cond_1
    invoke-interface {v0}, Ljava/lang/Runnable;->run()V

    .line 26
    .line 27
    .line 28
    :goto_0
    return-void
.end method
