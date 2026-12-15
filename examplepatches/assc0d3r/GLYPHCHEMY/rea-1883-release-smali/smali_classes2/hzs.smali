.class public final Lhzs;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Lxhg;

.field public static final b:Lj$/time/Duration;

.field private static final k:Lbnb;


# instance fields
.field public final c:Landroid/view/View;

.field public final d:Landroid/view/View;

.field public final e:Landroid/view/View;

.field public final f:Ljava/lang/Runnable;

.field public g:Ljava/lang/Runnable;

.field public h:Z

.field public i:Z

.field public final j:Lhwb;

.field private final l:Lqxf;

.field private final m:Landroid/view/View;

.field private final n:Landroid/view/View;

.field private final o:Landroid/view/View;

.field private final p:Landroid/view/View;

.field private final q:Landroid/widget/FrameLayout;

.field private final r:Lmrd;


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/jarvis/prompt/JarvisPromptMoreMenuPopupView"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lhzs;->a:Lxhg;

    .line 8
    .line 9
    const-wide/16 v0, 0x1f4

    .line 10
    .line 11
    invoke-static {v0, v1}, Lj$/time/Duration;->ofMillis(J)Lj$/time/Duration;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    sput-object v0, Lhzs;->b:Lj$/time/Duration;

    .line 16
    .line 17
    new-instance v0, Lhzm;

    .line 18
    .line 19
    invoke-direct {v0}, Lbnb;-><init>()V

    .line 20
    .line 21
    .line 22
    sput-object v0, Lhzs;->k:Lbnb;

    .line 23
    .line 24
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Lqxf;Landroid/view/View;Landroid/view/View;Lhzh;Ljava/lang/Runnable;Lmrd;Lrco;Z)V
    .locals 10

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p2, p0, Lhzs;->l:Lqxf;

    .line 5
    .line 6
    iput-object p3, p0, Lhzs;->m:Landroid/view/View;

    .line 7
    .line 8
    iput-object p4, p0, Lhzs;->c:Landroid/view/View;

    .line 9
    .line 10
    move-object/from16 p3, p6

    .line 11
    .line 12
    iput-object p3, p0, Lhzs;->f:Ljava/lang/Runnable;

    .line 13
    .line 14
    if-nez p7, :cond_0

    .line 15
    .line 16
    sget-object p3, Lmrd;->c:Lmrd;

    .line 17
    .line 18
    move-object v3, p3

    .line 19
    goto :goto_0

    .line 20
    :cond_0
    move-object/from16 v3, p7

    .line 21
    .line 22
    :goto_0
    iput-object v3, p0, Lhzs;->r:Lmrd;

    .line 23
    .line 24
    const p3, 0x7f0e084b

    .line 25
    .line 26
    .line 27
    invoke-interface {p2, p1, p3}, Lqxf;->d(Landroid/content/Context;I)Landroid/view/View;

    .line 28
    .line 29
    .line 30
    move-result-object p3

    .line 31
    iput-object p3, p0, Lhzs;->d:Landroid/view/View;

    .line 32
    .line 33
    const v0, 0x7f141702

    .line 34
    .line 35
    .line 36
    invoke-virtual {p1, v0}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 37
    .line 38
    .line 39
    move-result-object v0

    .line 40
    invoke-static {p3, v0}, Lboz;->s(Landroid/view/View;Ljava/lang/CharSequence;)V

    .line 41
    .line 42
    .line 43
    const v0, 0x7f0b0768

    .line 44
    .line 45
    .line 46
    invoke-virtual {p3, v0}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 47
    .line 48
    .line 49
    move-result-object v0

    .line 50
    iput-object v0, p0, Lhzs;->e:Landroid/view/View;

    .line 51
    .line 52
    const v0, 0x7f0b07c4

    .line 53
    .line 54
    .line 55
    invoke-virtual {p3, v0}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 56
    .line 57
    .line 58
    move-result-object v6

    .line 59
    iput-object v6, p0, Lhzs;->o:Landroid/view/View;

    .line 60
    .line 61
    const v0, 0x7f0b03b7

    .line 62
    .line 63
    .line 64
    invoke-virtual {p3, v0}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 65
    .line 66
    .line 67
    move-result-object v7

    .line 68
    iput-object v7, p0, Lhzs;->p:Landroid/view/View;

    .line 69
    .line 70
    const v0, 0x7f0b065b

    .line 71
    .line 72
    .line 73
    invoke-virtual {p3, v0}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 74
    .line 75
    .line 76
    move-result-object v0

    .line 77
    if-eqz v0, :cond_1

    .line 78
    .line 79
    sget-object v1, Lhzs;->k:Lbnb;

    .line 80
    .line 81
    invoke-static {v0, v1}, Lboz;->q(Landroid/view/View;Lbnb;)V

    .line 82
    .line 83
    .line 84
    :cond_1
    const v0, 0x7f0b065c

    .line 85
    .line 86
    .line 87
    invoke-virtual {p3, v0}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 88
    .line 89
    .line 90
    move-result-object v0

    .line 91
    const/4 v1, 0x2

    .line 92
    if-eqz v0, :cond_2

    .line 93
    .line 94
    sget-object v2, Lhzs;->k:Lbnb;

    .line 95
    .line 96
    invoke-static {v0, v2}, Lboz;->q(Landroid/view/View;Lbnb;)V

    .line 97
    .line 98
    .line 99
    sget v2, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 100
    .line 101
    const/16 v4, 0x24

    .line 102
    .line 103
    if-lt v2, v4, :cond_2

    .line 104
    .line 105
    invoke-virtual {v0, v1}, Landroid/view/View;->setOverScrollMode(I)V

    .line 106
    .line 107
    .line 108
    :cond_2
    const/4 v8, 0x1

    .line 109
    new-array v0, v8, [J

    .line 110
    .line 111
    const-wide/16 v4, 0x0

    .line 112
    .line 113
    const/4 v2, 0x0

    .line 114
    aput-wide v4, v0, v2

    .line 115
    .line 116
    new-instance v4, Lhzn;

    .line 117
    .line 118
    invoke-virtual {p3}, Landroid/view/View;->getContext()Landroid/content/Context;

    .line 119
    .line 120
    .line 121
    move-result-object v5

    .line 122
    invoke-direct {v4, p0, v5, v0}, Lhzn;-><init>(Lhzs;Landroid/content/Context;[J)V

    .line 123
    .line 124
    .line 125
    iput-object v4, p0, Lhzs;->n:Landroid/view/View;

    .line 126
    .line 127
    new-instance v5, Landroid/view/ViewGroup$MarginLayoutParams;

    .line 128
    .line 129
    const/4 v9, -0x1

    .line 130
    invoke-direct {v5, v9, v9}, Landroid/view/ViewGroup$MarginLayoutParams;-><init>(II)V

    .line 131
    .line 132
    .line 133
    invoke-virtual {v4, v5}, Landroid/view/View;->setLayoutParams(Landroid/view/ViewGroup$LayoutParams;)V

    .line 134
    .line 135
    .line 136
    new-instance v5, Lhzo;

    .line 137
    .line 138
    invoke-direct {v5, p0, v0}, Lhzo;-><init>(Lhzs;[J)V

    .line 139
    .line 140
    .line 141
    invoke-static {v4, v5}, Lboz;->q(Landroid/view/View;Lbnb;)V

    .line 142
    .line 143
    .line 144
    const v0, 0x7f14054c

    .line 145
    .line 146
    .line 147
    invoke-virtual {p1, v0}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 148
    .line 149
    .line 150
    move-result-object v0

    .line 151
    invoke-static {v4, v0}, Ltrw;->x(Landroid/view/View;Ljava/lang/CharSequence;)V

    .line 152
    .line 153
    .line 154
    invoke-virtual {v4, v8}, Landroid/view/View;->setImportantForAccessibility(I)V

    .line 155
    .line 156
    .line 157
    invoke-virtual {v4, v2}, Landroid/view/View;->setFocusable(Z)V

    .line 158
    .line 159
    .line 160
    new-instance v0, Lhzi;

    .line 161
    .line 162
    invoke-direct {v0, p0, v1}, Lhzi;-><init>(Ljava/lang/Object;I)V

    .line 163
    .line 164
    .line 165
    invoke-virtual {v4, v0}, Landroid/view/View;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 166
    .line 167
    .line 168
    const v0, 0x7f0b01d0

    .line 169
    .line 170
    .line 171
    invoke-virtual {p3, v0}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 172
    .line 173
    .line 174
    move-result-object p3

    .line 175
    check-cast p3, Landroid/widget/FrameLayout;

    .line 176
    .line 177
    iput-object p3, p0, Lhzs;->q:Landroid/widget/FrameLayout;

    .line 178
    .line 179
    invoke-static {}, Lmtq;->y()Z

    .line 180
    .line 181
    .line 182
    move-result v0

    .line 183
    if-nez v0, :cond_3

    .line 184
    .line 185
    sget-object v0, Lpvn;->m:Lomh;

    .line 186
    .line 187
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 188
    .line 189
    .line 190
    move-result-object v0

    .line 191
    check-cast v0, Ljava/lang/Boolean;

    .line 192
    .line 193
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 194
    .line 195
    .line 196
    move-result v0

    .line 197
    if-eqz v0, :cond_3

    .line 198
    .line 199
    move v2, v8

    .line 200
    :cond_3
    const/16 v9, 0x8

    .line 201
    .line 202
    if-eqz p3, :cond_4

    .line 203
    .line 204
    sget v0, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 205
    .line 206
    const/16 v1, 0x23

    .line 207
    .line 208
    if-lt v0, v1, :cond_4

    .line 209
    .line 210
    invoke-static {p1}, Lrme;->d(Landroid/content/Context;)Z

    .line 211
    .line 212
    .line 213
    move-result v0

    .line 214
    if-eqz v0, :cond_4

    .line 215
    .line 216
    if-nez v2, :cond_4

    .line 217
    .line 218
    new-instance v1, Lhvx;

    .line 219
    .line 220
    invoke-direct {v1, p2}, Lhvx;-><init>(Lqxf;)V

    .line 221
    .line 222
    .line 223
    new-instance v0, Lhwb;

    .line 224
    .line 225
    move-object v2, p5

    .line 226
    move-object/from16 v4, p8

    .line 227
    .line 228
    move/from16 v5, p9

    .line 229
    .line 230
    invoke-direct/range {v0 .. v5}, Lhwb;-><init>(Lhvx;Lhzh;Lmrd;Lrco;Z)V

    .line 231
    .line 232
    .line 233
    iput-object v0, p0, Lhzs;->j:Lhwb;

    .line 234
    .line 235
    goto :goto_1

    .line 236
    :cond_4
    const/4 p2, 0x0

    .line 237
    iput-object p2, p0, Lhzs;->j:Lhwb;

    .line 238
    .line 239
    if-eqz p3, :cond_5

    .line 240
    .line 241
    invoke-virtual {p3, v9}, Landroid/widget/FrameLayout;->setVisibility(I)V

    .line 242
    .line 243
    .line 244
    :cond_5
    :goto_1
    new-instance p2, Lhug;

    .line 245
    .line 246
    const/16 p3, 0x11

    .line 247
    .line 248
    invoke-direct {p2, p0, p3}, Lhug;-><init>(Ljava/lang/Object;I)V

    .line 249
    .line 250
    .line 251
    if-eqz v6, :cond_6

    .line 252
    .line 253
    invoke-virtual {v6, v8}, Landroid/view/View;->setActivated(Z)V

    .line 254
    .line 255
    .line 256
    new-instance p3, Lhrb;

    .line 257
    .line 258
    const/16 v0, 0x9

    .line 259
    .line 260
    invoke-direct {p3, p2, p1, v0}, Lhrb;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 261
    .line 262
    .line 263
    invoke-virtual {v6, p3}, Landroid/view/View;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 264
    .line 265
    .line 266
    :cond_6
    new-instance p2, Lhug;

    .line 267
    .line 268
    const/16 p3, 0x12

    .line 269
    .line 270
    invoke-direct {p2, p0, p3}, Lhug;-><init>(Ljava/lang/Object;I)V

    .line 271
    .line 272
    .line 273
    if-eqz v7, :cond_7

    .line 274
    .line 275
    invoke-virtual {v7, v8}, Landroid/view/View;->setActivated(Z)V

    .line 276
    .line 277
    .line 278
    new-instance p3, Lhrb;

    .line 279
    .line 280
    invoke-direct {p3, p2, p1, v9}, Lhrb;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 281
    .line 282
    .line 283
    invoke-virtual {v7, p3}, Landroid/view/View;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 284
    .line 285
    .line 286
    :cond_7
    invoke-virtual {p0}, Lhzs;->c()V

    .line 287
    .line 288
    .line 289
    return-void
.end method

.method private static e(Landroid/view/View;I)V
    .locals 1

    .line 1
    new-instance v0, Lhzp;

    .line 2
    .line 3
    invoke-direct {v0, p1}, Lhzp;-><init>(I)V

    .line 4
    .line 5
    .line 6
    invoke-static {p0, v0}, Lboz;->q(Landroid/view/View;Lbnb;)V

    .line 7
    .line 8
    .line 9
    return-void
.end method


# virtual methods
.method public final a(Z)V
    .locals 5

    .line 1
    sget-object v0, Lhzs;->a:Lxhg;

    .line 2
    .line 3
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, Lxhd;

    .line 8
    .line 9
    const/16 v1, 0x1de

    .line 10
    .line 11
    const-string v2, "JarvisPromptMoreMenuPopupView.java"

    .line 12
    .line 13
    const-string v3, "com/google/android/apps/inputmethod/libs/jarvis/prompt/JarvisPromptMoreMenuPopupView"

    .line 14
    .line 15
    const-string v4, "dismiss"

    .line 16
    .line 17
    invoke-interface {v0, v3, v4, v1, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 18
    .line 19
    .line 20
    move-result-object v0

    .line 21
    check-cast v0, Lxhd;

    .line 22
    .line 23
    const-string v1, "More menu popup dismissed: byAction=%s"

    .line 24
    .line 25
    invoke-static {p1}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 26
    .line 27
    .line 28
    move-result-object v2

    .line 29
    invoke-interface {v0, v1, v2}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 30
    .line 31
    .line 32
    iput-boolean p1, p0, Lhzs;->i:Z

    .line 33
    .line 34
    iget-object p1, p0, Lhzs;->l:Lqxf;

    .line 35
    .line 36
    iget-object v0, p0, Lhzs;->n:Landroid/view/View;

    .line 37
    .line 38
    invoke-interface {p1, v0}, Lqxf;->h(Landroid/view/View;)V

    .line 39
    .line 40
    .line 41
    iget-object p0, p0, Lhzs;->d:Landroid/view/View;

    .line 42
    .line 43
    invoke-interface {p1, p0}, Lqxf;->h(Landroid/view/View;)V

    .line 44
    .line 45
    .line 46
    return-void
.end method

.method public final b(Z)V
    .locals 3

    .line 1
    iget-object v0, p0, Lhzs;->e:Landroid/view/View;

    .line 2
    .line 3
    invoke-virtual {v0, p1}, Landroid/view/View;->setActivated(Z)V

    .line 4
    .line 5
    .line 6
    invoke-virtual {v0, p1}, Landroid/view/View;->setEnabled(Z)V

    .line 7
    .line 8
    .line 9
    const/high16 v1, 0x3f800000    # 1.0f

    .line 10
    .line 11
    if-nez p1, :cond_0

    .line 12
    .line 13
    iget-object v2, p0, Lhzs;->r:Lmrd;

    .line 14
    .line 15
    invoke-interface {v2}, Lmrd;->r()Z

    .line 16
    .line 17
    .line 18
    move-result v2

    .line 19
    if-eqz v2, :cond_0

    .line 20
    .line 21
    const v1, 0x3ec28f5c    # 0.38f

    .line 22
    .line 23
    .line 24
    :cond_0
    invoke-virtual {v0, v1}, Landroid/view/View;->setAlpha(F)V

    .line 25
    .line 26
    .line 27
    if-eqz p1, :cond_1

    .line 28
    .line 29
    new-instance v1, Lhzi;

    .line 30
    .line 31
    const/4 v2, 0x3

    .line 32
    invoke-direct {v1, p0, v2}, Lhzi;-><init>(Ljava/lang/Object;I)V

    .line 33
    .line 34
    .line 35
    invoke-virtual {v0, v1}, Landroid/view/View;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 36
    .line 37
    .line 38
    goto :goto_0

    .line 39
    :cond_1
    const/4 p0, 0x0

    .line 40
    invoke-virtual {v0, p0}, Landroid/view/View;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 41
    .line 42
    .line 43
    :goto_0
    invoke-virtual {v0, p1}, Landroid/view/View;->setClickable(Z)V

    .line 44
    .line 45
    .line 46
    invoke-virtual {v0, p1}, Landroid/view/View;->setFocusable(Z)V

    .line 47
    .line 48
    .line 49
    return-void
.end method

.method public final c()V
    .locals 4

    .line 1
    iget-object v0, p0, Lhzs;->j:Lhwb;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    if-eqz v0, :cond_0

    .line 5
    .line 6
    iget-object v0, v0, Lhwb;->g:Landroid/widget/FrameLayout;

    .line 7
    .line 8
    if-eqz v0, :cond_0

    .line 9
    .line 10
    invoke-virtual {v0}, Landroid/widget/FrameLayout;->getVisibility()I

    .line 11
    .line 12
    .line 13
    move-result v0

    .line 14
    if-nez v0, :cond_0

    .line 15
    .line 16
    iget-object v0, p0, Lhzs;->q:Landroid/widget/FrameLayout;

    .line 17
    .line 18
    if-eqz v0, :cond_0

    .line 19
    .line 20
    invoke-static {v0, v1}, Lhzs;->e(Landroid/view/View;I)V

    .line 21
    .line 22
    .line 23
    const/4 v1, 0x1

    .line 24
    :cond_0
    iget-object v0, p0, Lhzs;->e:Landroid/view/View;

    .line 25
    .line 26
    add-int/lit8 v2, v1, 0x1

    .line 27
    .line 28
    invoke-static {v0, v1}, Lhzs;->e(Landroid/view/View;I)V

    .line 29
    .line 30
    .line 31
    iget-object v3, p0, Lhzs;->o:Landroid/view/View;

    .line 32
    .line 33
    if-eqz v3, :cond_1

    .line 34
    .line 35
    add-int/lit8 v1, v1, 0x2

    .line 36
    .line 37
    invoke-static {v3, v2}, Lhzs;->e(Landroid/view/View;I)V

    .line 38
    .line 39
    .line 40
    move v2, v1

    .line 41
    :cond_1
    iget-object p0, p0, Lhzs;->p:Landroid/view/View;

    .line 42
    .line 43
    if-eqz p0, :cond_2

    .line 44
    .line 45
    add-int/lit8 v1, v2, 0x1

    .line 46
    .line 47
    invoke-static {p0, v2}, Lhzs;->e(Landroid/view/View;I)V

    .line 48
    .line 49
    .line 50
    move v2, v1

    .line 51
    :cond_2
    invoke-virtual {v0}, Landroid/view/View;->getParent()Landroid/view/ViewParent;

    .line 52
    .line 53
    .line 54
    move-result-object p0

    .line 55
    check-cast p0, Landroid/view/ViewGroup;

    .line 56
    .line 57
    if-eqz p0, :cond_3

    .line 58
    .line 59
    new-instance v0, Lhzq;

    .line 60
    .line 61
    invoke-direct {v0, v2}, Lhzq;-><init>(I)V

    .line 62
    .line 63
    .line 64
    invoke-static {p0, v0}, Lboz;->q(Landroid/view/View;Lbnb;)V

    .line 65
    .line 66
    .line 67
    const/16 v0, 0x800

    .line 68
    .line 69
    invoke-virtual {p0, v0}, Landroid/view/ViewGroup;->sendAccessibilityEvent(I)V

    .line 70
    .line 71
    .line 72
    :cond_3
    return-void
.end method

.method public final d()V
    .locals 10

    .line 1
    new-instance v0, Landroid/graphics/Rect;

    .line 2
    .line 3
    invoke-direct {v0}, Landroid/graphics/Rect;-><init>()V

    .line 4
    .line 5
    .line 6
    iget-object v1, p0, Lhzs;->m:Landroid/view/View;

    .line 7
    .line 8
    invoke-virtual {v1, v0}, Landroid/view/View;->getGlobalVisibleRect(Landroid/graphics/Rect;)Z

    .line 9
    .line 10
    .line 11
    invoke-static {}, Lqyi;->v()Lqye;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    iget-object v2, p0, Lhzs;->n:Landroid/view/View;

    .line 16
    .line 17
    invoke-virtual {v0, v2}, Lqye;->F(Landroid/view/View;)V

    .line 18
    .line 19
    .line 20
    invoke-virtual {v0, v1}, Lqye;->e(Landroid/view/View;)V

    .line 21
    .line 22
    .line 23
    invoke-virtual {v0}, Lqye;->N()V

    .line 24
    .line 25
    .line 26
    const/4 v2, 0x0

    .line 27
    invoke-virtual {v0, v2}, Lqye;->K(I)V

    .line 28
    .line 29
    .line 30
    invoke-virtual {v0, v2}, Lqye;->L(I)V

    .line 31
    .line 32
    .line 33
    invoke-virtual {v0}, Lqye;->c()Lqyi;

    .line 34
    .line 35
    .line 36
    move-result-object v0

    .line 37
    iget-object v3, p0, Lhzs;->l:Lqxf;

    .line 38
    .line 39
    invoke-interface {v3, v0}, Lqxf;->v(Lqyi;)V

    .line 40
    .line 41
    .line 42
    iget-object v0, p0, Lhzs;->d:Landroid/view/View;

    .line 43
    .line 44
    invoke-virtual {v0}, Landroid/view/View;->getContext()Landroid/content/Context;

    .line 45
    .line 46
    .line 47
    move-result-object v4

    .line 48
    const v5, 0x7f04034a

    .line 49
    .line 50
    .line 51
    invoke-static {v4, v5, v2}, Lslw;->g(Landroid/content/Context;II)I

    .line 52
    .line 53
    .line 54
    move-result v4

    .line 55
    invoke-virtual {v1}, Landroid/view/View;->getPaddingEnd()I

    .line 56
    .line 57
    .line 58
    move-result v5

    .line 59
    sub-int/2addr v4, v5

    .line 60
    invoke-virtual {v1}, Landroid/view/View;->getLayoutDirection()I

    .line 61
    .line 62
    .line 63
    move-result v5

    .line 64
    invoke-static {}, Lqyi;->v()Lqye;

    .line 65
    .line 66
    .line 67
    move-result-object v6

    .line 68
    invoke-virtual {v6, v1}, Lqye;->e(Landroid/view/View;)V

    .line 69
    .line 70
    .line 71
    invoke-virtual {v6, v0}, Lqye;->F(Landroid/view/View;)V

    .line 72
    .line 73
    .line 74
    invoke-virtual {v6}, Lqye;->U()V

    .line 75
    .line 76
    .line 77
    sget-object v1, Lqyd;->d:Lqyd;

    .line 78
    .line 79
    iput-object v1, v6, Lqye;->k:Lqyd;

    .line 80
    .line 81
    const/4 v1, 0x1

    .line 82
    invoke-virtual {v6, v1}, Lqye;->z(Z)V

    .line 83
    .line 84
    .line 85
    invoke-virtual {v6, v1}, Lqye;->y(Z)V

    .line 86
    .line 87
    .line 88
    invoke-virtual {v6, v1}, Lqye;->o(Z)V

    .line 89
    .line 90
    .line 91
    invoke-virtual {v6, v1}, Lqye;->B(Z)V

    .line 92
    .line 93
    .line 94
    sget-object v7, Lqyf;->b:Lqyf;

    .line 95
    .line 96
    iput-object v7, v6, Lqye;->j:Lqyf;

    .line 97
    .line 98
    invoke-virtual {v6}, Lqye;->S()V

    .line 99
    .line 100
    .line 101
    if-ne v5, v1, :cond_0

    .line 102
    .line 103
    neg-int v4, v4

    .line 104
    :cond_0
    invoke-virtual {v6, v4}, Lqye;->K(I)V

    .line 105
    .line 106
    .line 107
    new-instance v4, Lqyh;

    .line 108
    .line 109
    const/high16 v5, 0x3f800000    # 1.0f

    .line 110
    .line 111
    const/4 v7, 0x0

    .line 112
    invoke-direct {v4, v2, v5, v7, v7}, Lqyh;-><init>(IFFF)V

    .line 113
    .line 114
    .line 115
    invoke-static {v4}, Lwyx;->q(Ljava/lang/Object;)Lwyx;

    .line 116
    .line 117
    .line 118
    move-result-object v4

    .line 119
    invoke-virtual {v6, v4}, Lqye;->m(Lwyx;)V

    .line 120
    .line 121
    .line 122
    new-instance v4, Lqyh;

    .line 123
    .line 124
    invoke-direct {v4, v2, v7, v7, v7}, Lqyh;-><init>(IFFF)V

    .line 125
    .line 126
    .line 127
    invoke-static {v4}, Lwyx;->q(Ljava/lang/Object;)Lwyx;

    .line 128
    .line 129
    .line 130
    move-result-object v4

    .line 131
    invoke-virtual {v6, v4}, Lqye;->n(Lwyx;)V

    .line 132
    .line 133
    .line 134
    invoke-virtual {v6, v1}, Lqye;->v(Z)V

    .line 135
    .line 136
    .line 137
    invoke-virtual {v6, v1}, Lqye;->s(Z)V

    .line 138
    .line 139
    .line 140
    new-instance v4, Lfmp;

    .line 141
    .line 142
    const/4 v5, 0x4

    .line 143
    invoke-direct {v4, p0, v5}, Lfmp;-><init>(Lhzs;I)V

    .line 144
    .line 145
    .line 146
    iput-object v4, v6, Lqye;->h:Lqxg;

    .line 147
    .line 148
    new-instance v4, Lhzr;

    .line 149
    .line 150
    invoke-direct {v4, p0}, Lhzr;-><init>(Lhzs;)V

    .line 151
    .line 152
    .line 153
    iput-object v4, v6, Lqye;->d:Lqxc;

    .line 154
    .line 155
    sget v4, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 156
    .line 157
    const/16 v5, 0x23

    .line 158
    .line 159
    if-lt v4, v5, :cond_a

    .line 160
    .line 161
    iget-object v4, p0, Lhzs;->j:Lhwb;

    .line 162
    .line 163
    if-eqz v4, :cond_a

    .line 164
    .line 165
    iget-object p0, p0, Lhzs;->q:Landroid/widget/FrameLayout;

    .line 166
    .line 167
    if-eqz p0, :cond_a

    .line 168
    .line 169
    invoke-virtual {v0}, Landroid/view/View;->getContext()Landroid/content/Context;

    .line 170
    .line 171
    .line 172
    move-result-object v5

    .line 173
    const v7, 0x7f0b01d2

    .line 174
    .line 175
    .line 176
    invoke-virtual {p0, v7}, Landroid/widget/FrameLayout;->findViewById(I)Landroid/view/View;

    .line 177
    .line 178
    .line 179
    move-result-object v8

    .line 180
    if-nez v8, :cond_1

    .line 181
    .line 182
    invoke-virtual {v0}, Landroid/view/View;->getContext()Landroid/content/Context;

    .line 183
    .line 184
    .line 185
    move-result-object v8

    .line 186
    const v9, 0x7f0e0077

    .line 187
    .line 188
    .line 189
    invoke-static {v8, v9, p0}, Landroid/view/View;->inflate(Landroid/content/Context;ILandroid/view/ViewGroup;)Landroid/view/View;

    .line 190
    .line 191
    .line 192
    :cond_1
    const v8, 0x7f0b01d1

    .line 193
    .line 194
    .line 195
    invoke-virtual {p0, v8}, Landroid/widget/FrameLayout;->findViewById(I)Landroid/view/View;

    .line 196
    .line 197
    .line 198
    move-result-object v8

    .line 199
    iput-object v8, v4, Lhwb;->h:Landroid/view/View;

    .line 200
    .line 201
    invoke-virtual {p0, v7}, Landroid/widget/FrameLayout;->findViewById(I)Landroid/view/View;

    .line 202
    .line 203
    .line 204
    move-result-object v7

    .line 205
    check-cast v7, Landroid/widget/FrameLayout;

    .line 206
    .line 207
    const v8, 0x7f0b06b1

    .line 208
    .line 209
    .line 210
    invoke-virtual {p0, v8}, Landroid/widget/FrameLayout;->findViewById(I)Landroid/view/View;

    .line 211
    .line 212
    .line 213
    move-result-object v8

    .line 214
    iput-object v8, v4, Lhwb;->m:Landroid/view/View;

    .line 215
    .line 216
    const v8, 0x7f0b06b2

    .line 217
    .line 218
    .line 219
    invoke-virtual {p0, v8}, Landroid/widget/FrameLayout;->findViewById(I)Landroid/view/View;

    .line 220
    .line 221
    .line 222
    move-result-object v8

    .line 223
    check-cast v8, Landroid/widget/TextView;

    .line 224
    .line 225
    iput-object v8, v4, Lhwb;->l:Landroid/widget/TextView;

    .line 226
    .line 227
    sget-object v8, Loum;->c:Lomh;

    .line 228
    .line 229
    invoke-interface {v8}, Lomh;->g()Ljava/lang/Object;

    .line 230
    .line 231
    .line 232
    move-result-object v8

    .line 233
    check-cast v8, Ljava/lang/Long;

    .line 234
    .line 235
    invoke-virtual {v8}, Ljava/lang/Long;->intValue()I

    .line 236
    .line 237
    .line 238
    move-result v8

    .line 239
    invoke-static {v5, v8}, Lrme;->c(Landroid/content/Context;I)Z

    .line 240
    .line 241
    .line 242
    move-result v8

    .line 243
    const v9, 0x7f0b01d5

    .line 244
    .line 245
    .line 246
    invoke-virtual {p0, v9}, Landroid/widget/FrameLayout;->findViewById(I)Landroid/view/View;

    .line 247
    .line 248
    .line 249
    move-result-object v9

    .line 250
    check-cast v9, Landroid/widget/CompoundButton;

    .line 251
    .line 252
    if-eqz v9, :cond_2

    .line 253
    .line 254
    invoke-virtual {v9, v8}, Landroid/widget/CompoundButton;->setChecked(Z)V

    .line 255
    .line 256
    .line 257
    :cond_2
    const v9, 0x7f0b01d6

    .line 258
    .line 259
    .line 260
    invoke-virtual {p0, v9}, Landroid/widget/FrameLayout;->findViewById(I)Landroid/view/View;

    .line 261
    .line 262
    .line 263
    move-result-object p0

    .line 264
    check-cast p0, Landroid/widget/TextView;

    .line 265
    .line 266
    if-eqz p0, :cond_3

    .line 267
    .line 268
    invoke-static {}, Lhwb;->a()I

    .line 269
    .line 270
    .line 271
    move-result v9

    .line 272
    invoke-virtual {p0, v9}, Landroid/widget/TextView;->setText(I)V

    .line 273
    .line 274
    .line 275
    :cond_3
    if-eqz v8, :cond_5

    .line 276
    .line 277
    invoke-virtual {v4}, Lhwb;->j()Z

    .line 278
    .line 279
    .line 280
    move-result p0

    .line 281
    invoke-virtual {v4}, Lhwb;->h()Z

    .line 282
    .line 283
    .line 284
    move-result v8

    .line 285
    if-nez p0, :cond_4

    .line 286
    .line 287
    invoke-static {}, Lhwb;->c()I

    .line 288
    .line 289
    .line 290
    move-result p0

    .line 291
    goto :goto_0

    .line 292
    :cond_4
    if-nez v8, :cond_5

    .line 293
    .line 294
    invoke-static {}, Lhwb;->b()I

    .line 295
    .line 296
    .line 297
    move-result p0

    .line 298
    :goto_0
    move v8, v1

    .line 299
    goto :goto_1

    .line 300
    :cond_5
    move p0, v2

    .line 301
    move v8, p0

    .line 302
    :goto_1
    if-nez p0, :cond_6

    .line 303
    .line 304
    iget-boolean v9, v4, Lhwb;->o:Z

    .line 305
    .line 306
    if-eqz v9, :cond_6

    .line 307
    .line 308
    iget-boolean v9, v4, Lhwb;->p:Z

    .line 309
    .line 310
    if-eqz v9, :cond_6

    .line 311
    .line 312
    const p0, 0x7f14055b

    .line 313
    .line 314
    .line 315
    move v8, v1

    .line 316
    :cond_6
    iget-object v9, v4, Lhwb;->m:Landroid/view/View;

    .line 317
    .line 318
    if-eqz v9, :cond_8

    .line 319
    .line 320
    if-eq v1, v8, :cond_7

    .line 321
    .line 322
    const/16 v2, 0x8

    .line 323
    .line 324
    :cond_7
    invoke-virtual {v9, v2}, Landroid/view/View;->setVisibility(I)V

    .line 325
    .line 326
    .line 327
    :cond_8
    iget-object v1, v4, Lhwb;->l:Landroid/widget/TextView;

    .line 328
    .line 329
    if-eqz v1, :cond_9

    .line 330
    .line 331
    if-eqz p0, :cond_9

    .line 332
    .line 333
    invoke-virtual {v1, p0}, Landroid/widget/TextView;->setText(I)V

    .line 334
    .line 335
    .line 336
    :cond_9
    new-instance p0, Lhvz;

    .line 337
    .line 338
    invoke-direct {p0, v4, v5, v0, v7}, Lhvz;-><init>(Lhwb;Landroid/content/Context;Landroid/view/View;Landroid/widget/FrameLayout;)V

    .line 339
    .line 340
    .line 341
    invoke-virtual {v0, p0}, Landroid/view/View;->addOnAttachStateChangeListener(Landroid/view/View$OnAttachStateChangeListener;)V

    .line 342
    .line 343
    .line 344
    invoke-virtual {v0}, Landroid/view/View;->isAttachedToWindow()Z

    .line 345
    .line 346
    .line 347
    move-result p0

    .line 348
    if-eqz p0, :cond_a

    .line 349
    .line 350
    sget-object p0, Lhwb;->a:Lxhg;

    .line 351
    .line 352
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 353
    .line 354
    .line 355
    move-result-object p0

    .line 356
    check-cast p0, Lxhd;

    .line 357
    .line 358
    const/16 v1, 0x125

    .line 359
    .line 360
    const-string v2, "JarvisConsentToggleController.java"

    .line 361
    .line 362
    const-string v8, "com/google/android/apps/inputmethod/libs/jarvis/consent/JarvisConsentToggleController"

    .line 363
    .line 364
    const-string v9, "attachToContainer"

    .line 365
    .line 366
    invoke-interface {p0, v8, v9, v1, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 367
    .line 368
    .line 369
    move-result-object p0

    .line 370
    check-cast p0, Lxhd;

    .line 371
    .line 372
    const-string v1, "popupView already attached! Requesting immediately."

    .line 373
    .line 374
    invoke-interface {p0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 375
    .line 376
    .line 377
    invoke-virtual {v4, v5, v0, v7}, Lhwb;->e(Landroid/content/Context;Landroid/view/View;Landroid/widget/FrameLayout;)V

    .line 378
    .line 379
    .line 380
    :cond_a
    invoke-virtual {v6}, Lqye;->c()Lqyi;

    .line 381
    .line 382
    .line 383
    move-result-object p0

    .line 384
    invoke-interface {v3, p0}, Lqxf;->v(Lqyi;)V

    .line 385
    .line 386
    .line 387
    sget-object p0, Lhzs;->a:Lxhg;

    .line 388
    .line 389
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 390
    .line 391
    .line 392
    move-result-object p0

    .line 393
    check-cast p0, Lxhd;

    .line 394
    .line 395
    const/16 v0, 0x1d6

    .line 396
    .line 397
    const-string v1, "JarvisPromptMoreMenuPopupView.java"

    .line 398
    .line 399
    const-string v2, "com/google/android/apps/inputmethod/libs/jarvis/prompt/JarvisPromptMoreMenuPopupView"

    .line 400
    .line 401
    const-string v3, "show"

    .line 402
    .line 403
    invoke-interface {p0, v2, v3, v0, v1}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 404
    .line 405
    .line 406
    move-result-object p0

    .line 407
    check-cast p0, Lxhd;

    .line 408
    .line 409
    const-string v0, "More menu popup show"

    .line 410
    .line 411
    invoke-interface {p0, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 412
    .line 413
    .line 414
    return-void
.end method
