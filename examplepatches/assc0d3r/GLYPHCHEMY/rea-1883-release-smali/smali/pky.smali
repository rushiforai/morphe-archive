.class final Lpky;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Landroid/view/View$OnLayoutChangeListener;
.implements Landroid/view/View$OnApplyWindowInsetsListener;
.implements Lobz;


# static fields
.field private static final b:Lxhg;


# instance fields
.field public a:Landroid/view/Window;

.field private final c:Ljava/util/HashMap;

.field private d:Z


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/libraries/inputmethod/inputservice/impl/WindowMetricsHelper"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lpky;->b:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>()V
    .locals 1

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Ljava/util/HashMap;

    .line 5
    .line 6
    invoke-direct {v0}, Ljava/util/HashMap;-><init>()V

    .line 7
    .line 8
    .line 9
    iput-object v0, p0, Lpky;->c:Ljava/util/HashMap;

    .line 10
    .line 11
    return-void
.end method

.method private static b(Landroid/view/Display;Landroid/util/DisplayMetrics;Landroid/content/res/Configuration;)Lpkx;
    .locals 8

    .line 1
    new-instance v0, Lpkx;

    .line 2
    .line 3
    invoke-virtual {p0}, Landroid/view/Display;->getRotation()I

    .line 4
    .line 5
    .line 6
    move-result v1

    .line 7
    iget v2, p1, Landroid/util/DisplayMetrics;->widthPixels:I

    .line 8
    .line 9
    iget v3, p1, Landroid/util/DisplayMetrics;->heightPixels:I

    .line 10
    .line 11
    iget v4, p2, Landroid/content/res/Configuration;->densityDpi:I

    .line 12
    .line 13
    iget v5, p2, Landroid/content/res/Configuration;->smallestScreenWidthDp:I

    .line 14
    .line 15
    iget v6, p1, Landroid/util/DisplayMetrics;->xdpi:F

    .line 16
    .line 17
    iget v7, p1, Landroid/util/DisplayMetrics;->ydpi:F

    .line 18
    .line 19
    invoke-direct/range {v0 .. v7}, Lpkx;-><init>(IIIIIFF)V

    .line 20
    .line 21
    .line 22
    return-object v0
.end method


# virtual methods
.method final a()V
    .locals 14

    .line 1
    iget-object v0, p0, Lpky;->a:Landroid/view/Window;

    .line 2
    .line 3
    if-eqz v0, :cond_5

    .line 4
    .line 5
    invoke-virtual {v0}, Landroid/view/Window;->getContext()Landroid/content/Context;

    .line 6
    .line 7
    .line 8
    move-result-object v0

    .line 9
    invoke-static {v0}, Lnig;->d(Landroid/content/Context;)Landroid/view/Display;

    .line 10
    .line 11
    .line 12
    move-result-object v1

    .line 13
    new-instance v7, Landroid/util/DisplayMetrics;

    .line 14
    .line 15
    invoke-direct {v7}, Landroid/util/DisplayMetrics;-><init>()V

    .line 16
    .line 17
    .line 18
    invoke-virtual {v1, v7}, Landroid/view/Display;->getRealMetrics(Landroid/util/DisplayMetrics;)V

    .line 19
    .line 20
    .line 21
    invoke-virtual {v0}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 22
    .line 23
    .line 24
    move-result-object v2

    .line 25
    invoke-virtual {v2}, Landroid/content/res/Resources;->getConfiguration()Landroid/content/res/Configuration;

    .line 26
    .line 27
    .line 28
    move-result-object v2

    .line 29
    iget-object p0, p0, Lpky;->c:Ljava/util/HashMap;

    .line 30
    .line 31
    invoke-static {v1, v7, v2}, Lpky;->b(Landroid/view/Display;Landroid/util/DisplayMetrics;Landroid/content/res/Configuration;)Lpkx;

    .line 32
    .line 33
    .line 34
    move-result-object v3

    .line 35
    invoke-virtual {p0, v3}, Ljava/util/HashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 36
    .line 37
    .line 38
    move-result-object p0

    .line 39
    check-cast p0, Ltsh;

    .line 40
    .line 41
    const-string v9, "predictAndNotify"

    .line 42
    .line 43
    const-string v10, "com/google/android/libraries/inputmethod/inputservice/impl/WindowMetricsHelper"

    .line 44
    .line 45
    const-string v11, "WindowMetricsHelper.java"

    .line 46
    .line 47
    if-eqz p0, :cond_0

    .line 48
    .line 49
    sget-object v0, Lpky;->b:Lxhg;

    .line 50
    .line 51
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 52
    .line 53
    .line 54
    move-result-object v0

    .line 55
    check-cast v0, Lxhd;

    .line 56
    .line 57
    const/16 v1, 0x79

    .line 58
    .line 59
    invoke-interface {v0, v10, v9, v1, v11}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 60
    .line 61
    .line 62
    move-result-object v0

    .line 63
    check-cast v0, Lxhd;

    .line 64
    .line 65
    const-string v1, "Window metrics predicted by cache."

    .line 66
    .line 67
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 68
    .line 69
    .line 70
    iget-object v1, p0, Ltsh;->b:Landroid/graphics/Rect;

    .line 71
    .line 72
    iget-object v2, p0, Ltsh;->c:Landroid/graphics/Rect;

    .line 73
    .line 74
    iget-object v3, p0, Ltsh;->d:Landroid/graphics/Rect;

    .line 75
    .line 76
    iget v4, p0, Ltsh;->e:I

    .line 77
    .line 78
    iget v5, p0, Ltsh;->f:I

    .line 79
    .line 80
    iget v6, p0, Ltsh;->g:I

    .line 81
    .line 82
    iget v7, p0, Ltsh;->h:I

    .line 83
    .line 84
    iget v8, p0, Ltsh;->i:F

    .line 85
    .line 86
    iget v9, p0, Ltsh;->j:F

    .line 87
    .line 88
    iget v11, p0, Ltsh;->l:I

    .line 89
    .line 90
    new-instance v0, Ltsh;

    .line 91
    .line 92
    const/4 v10, 0x0

    .line 93
    invoke-direct/range {v0 .. v11}, Ltsh;-><init>(Landroid/graphics/Rect;Landroid/graphics/Rect;Landroid/graphics/Rect;IIIIFFZI)V

    .line 94
    .line 95
    .line 96
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 97
    .line 98
    .line 99
    move-result-object p0

    .line 100
    new-instance v1, Ltsf;

    .line 101
    .line 102
    invoke-direct {v1, v0}, Ltsf;-><init>(Ltsh;)V

    .line 103
    .line 104
    .line 105
    const-string v2, "WindowMetricsNotification.notifyWindowMetricsNotTrustable->NotificationCenter.notify"

    .line 106
    .line 107
    invoke-static {v2}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 108
    .line 109
    .line 110
    :try_start_0
    invoke-virtual {p0, v1}, Lqpm;->k(Lqph;)Z
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 111
    .line 112
    .line 113
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 114
    .line 115
    .line 116
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 117
    .line 118
    .line 119
    move-result-object p0

    .line 120
    invoke-static {v2}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 121
    .line 122
    .line 123
    :try_start_1
    invoke-virtual {p0, v0}, Lqpm;->k(Lqph;)Z
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 124
    .line 125
    .line 126
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 127
    .line 128
    .line 129
    return-void

    .line 130
    :catchall_0
    move-exception v0

    .line 131
    move-object p0, v0

    .line 132
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 133
    .line 134
    .line 135
    throw p0

    .line 136
    :cond_0
    invoke-virtual {v0}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 137
    .line 138
    .line 139
    move-result-object p0

    .line 140
    invoke-virtual {p0}, Landroid/content/res/Resources;->getDisplayMetrics()Landroid/util/DisplayMetrics;

    .line 141
    .line 142
    .line 143
    move-result-object p0

    .line 144
    sget v3, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 145
    .line 146
    const/16 v4, 0x1d

    .line 147
    .line 148
    const/4 v5, 0x0

    .line 149
    if-ge v3, v4, :cond_1

    .line 150
    .line 151
    new-instance v3, Landroid/graphics/Rect;

    .line 152
    .line 153
    iget v4, v7, Landroid/util/DisplayMetrics;->widthPixels:I

    .line 154
    .line 155
    iget v6, v7, Landroid/util/DisplayMetrics;->heightPixels:I

    .line 156
    .line 157
    invoke-direct {v3, v5, v5, v4, v6}, Landroid/graphics/Rect;-><init>(IIII)V

    .line 158
    .line 159
    .line 160
    goto :goto_0

    .line 161
    :cond_1
    invoke-static {v1}, Ley$$ExternalSyntheticApiModelOutline0;->m(Landroid/view/Display;)Landroid/view/DisplayCutout;

    .line 162
    .line 163
    .line 164
    move-result-object v3

    .line 165
    if-nez v3, :cond_2

    .line 166
    .line 167
    new-instance v3, Landroid/graphics/Rect;

    .line 168
    .line 169
    iget v4, v7, Landroid/util/DisplayMetrics;->widthPixels:I

    .line 170
    .line 171
    iget v6, v7, Landroid/util/DisplayMetrics;->heightPixels:I

    .line 172
    .line 173
    invoke-direct {v3, v5, v5, v4, v6}, Landroid/graphics/Rect;-><init>(IIII)V

    .line 174
    .line 175
    .line 176
    goto :goto_0

    .line 177
    :cond_2
    new-instance v4, Landroid/graphics/Rect;

    .line 178
    .line 179
    invoke-static {v3}, Lfe$$ExternalSyntheticApiModelOutline0;->m$1(Landroid/view/DisplayCutout;)I

    .line 180
    .line 181
    .line 182
    move-result v6

    .line 183
    invoke-static {v3}, Lfe$$ExternalSyntheticApiModelOutline0;->m$2(Landroid/view/DisplayCutout;)I

    .line 184
    .line 185
    .line 186
    move-result v8

    .line 187
    iget v12, v7, Landroid/util/DisplayMetrics;->widthPixels:I

    .line 188
    .line 189
    invoke-static {v3}, Lfe$$ExternalSyntheticApiModelOutline0;->m$3(Landroid/view/DisplayCutout;)I

    .line 190
    .line 191
    .line 192
    move-result v13

    .line 193
    sub-int/2addr v12, v13

    .line 194
    iget v13, v7, Landroid/util/DisplayMetrics;->heightPixels:I

    .line 195
    .line 196
    invoke-static {v3}, Lfe$$ExternalSyntheticApiModelOutline0;->m$4(Landroid/view/DisplayCutout;)I

    .line 197
    .line 198
    .line 199
    move-result v3

    .line 200
    sub-int/2addr v13, v3

    .line 201
    invoke-direct {v4, v6, v8, v12, v13}, Landroid/graphics/Rect;-><init>(IIII)V

    .line 202
    .line 203
    .line 204
    move-object v3, v4

    .line 205
    :goto_0
    iget v4, v3, Landroid/graphics/Rect;->top:I

    .line 206
    .line 207
    invoke-static {v0}, Lslw;->f(Landroid/content/Context;)I

    .line 208
    .line 209
    .line 210
    move-result v0

    .line 211
    invoke-static {v4, v0}, Ljava/lang/Math;->max(II)I

    .line 212
    .line 213
    .line 214
    move-result v0

    .line 215
    iput v0, v3, Landroid/graphics/Rect;->top:I

    .line 216
    .line 217
    invoke-virtual {v1}, Landroid/view/Display;->getRotation()I

    .line 218
    .line 219
    .line 220
    move-result v0

    .line 221
    const/4 v4, 0x1

    .line 222
    if-eq v0, v4, :cond_3

    .line 223
    .line 224
    const/4 v4, 0x3

    .line 225
    if-ne v0, v4, :cond_4

    .line 226
    .line 227
    iget v0, v3, Landroid/graphics/Rect;->right:I

    .line 228
    .line 229
    iget v4, p0, Landroid/util/DisplayMetrics;->widthPixels:I

    .line 230
    .line 231
    sub-int/2addr v0, v4

    .line 232
    invoke-static {v5, v0}, Ljava/lang/Math;->max(II)I

    .line 233
    .line 234
    .line 235
    move-result v0

    .line 236
    iput v0, v3, Landroid/graphics/Rect;->left:I

    .line 237
    .line 238
    goto :goto_1

    .line 239
    :cond_3
    iget v0, v7, Landroid/util/DisplayMetrics;->widthPixels:I

    .line 240
    .line 241
    iget v4, v3, Landroid/graphics/Rect;->left:I

    .line 242
    .line 243
    iget v6, p0, Landroid/util/DisplayMetrics;->widthPixels:I

    .line 244
    .line 245
    add-int/2addr v4, v6

    .line 246
    invoke-static {v0, v4}, Ljava/lang/Math;->min(II)I

    .line 247
    .line 248
    .line 249
    move-result v0

    .line 250
    iput v0, v3, Landroid/graphics/Rect;->right:I

    .line 251
    .line 252
    :cond_4
    :goto_1
    invoke-virtual {v3}, Landroid/graphics/Rect;->height()I

    .line 253
    .line 254
    .line 255
    move-result v0

    .line 256
    iget v4, p0, Landroid/util/DisplayMetrics;->heightPixels:I

    .line 257
    .line 258
    sub-int/2addr v0, v4

    .line 259
    invoke-static {v0, v5}, Ljava/lang/Math;->max(II)I

    .line 260
    .line 261
    .line 262
    move-result v0

    .line 263
    move-object v4, v2

    .line 264
    move-object v2, v3

    .line 265
    new-instance v3, Landroid/graphics/Rect;

    .line 266
    .line 267
    invoke-direct {v3, v5, v5, v5, v0}, Landroid/graphics/Rect;-><init>(IIII)V

    .line 268
    .line 269
    .line 270
    move-object v0, v4

    .line 271
    new-instance v4, Landroid/graphics/Rect;

    .line 272
    .line 273
    iget v6, v7, Landroid/util/DisplayMetrics;->widthPixels:I

    .line 274
    .line 275
    iget v8, v7, Landroid/util/DisplayMetrics;->heightPixels:I

    .line 276
    .line 277
    invoke-direct {v4, v5, v5, v6, v8}, Landroid/graphics/Rect;-><init>(IIII)V

    .line 278
    .line 279
    .line 280
    iget v5, p0, Landroid/util/DisplayMetrics;->densityDpi:I

    .line 281
    .line 282
    iget v6, v0, Landroid/content/res/Configuration;->smallestScreenWidthDp:I

    .line 283
    .line 284
    invoke-virtual {v1}, Landroid/view/Display;->getDisplayId()I

    .line 285
    .line 286
    .line 287
    move-result v8

    .line 288
    invoke-static/range {v2 .. v8}, Ltsh;->C(Landroid/graphics/Rect;Landroid/graphics/Rect;Landroid/graphics/Rect;IILandroid/util/DisplayMetrics;I)V

    .line 289
    .line 290
    .line 291
    sget-object p0, Lpky;->b:Lxhg;

    .line 292
    .line 293
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 294
    .line 295
    .line 296
    move-result-object p0

    .line 297
    check-cast p0, Lxhd;

    .line 298
    .line 299
    const/16 v0, 0x94

    .line 300
    .line 301
    invoke-interface {p0, v10, v9, v0, v11}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 302
    .line 303
    .line 304
    move-result-object p0

    .line 305
    check-cast p0, Lxhd;

    .line 306
    .line 307
    const-string v0, "Window metrics predicted."

    .line 308
    .line 309
    invoke-interface {p0, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 310
    .line 311
    .line 312
    :cond_5
    return-void
.end method

.method public final dump(Landroid/util/Printer;Z)V
    .locals 3

    .line 1
    iget-object p0, p0, Lpky;->c:Ljava/util/HashMap;

    .line 2
    .line 3
    invoke-virtual {p0}, Ljava/util/HashMap;->entrySet()Ljava/util/Set;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    invoke-interface {p0}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    :goto_0
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 12
    .line 13
    .line 14
    move-result p2

    .line 15
    if-eqz p2, :cond_0

    .line 16
    .line 17
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 18
    .line 19
    .line 20
    move-result-object p2

    .line 21
    check-cast p2, Ljava/util/Map$Entry;

    .line 22
    .line 23
    invoke-interface {p2}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 24
    .line 25
    .line 26
    move-result-object v0

    .line 27
    const/4 v1, 0x2

    .line 28
    new-array v1, v1, [Ljava/lang/Object;

    .line 29
    .line 30
    const/4 v2, 0x0

    .line 31
    aput-object v0, v1, v2

    .line 32
    .line 33
    invoke-interface {p2}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 34
    .line 35
    .line 36
    move-result-object p2

    .line 37
    const/4 v0, 0x1

    .line 38
    aput-object p2, v1, v0

    .line 39
    .line 40
    const-string p2, "%s: %s"

    .line 41
    .line 42
    invoke-static {p2, v1}, Ljava/lang/String;->format(Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 43
    .line 44
    .line 45
    move-result-object p2

    .line 46
    invoke-interface {p1, p2}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 47
    .line 48
    .line 49
    goto :goto_0

    .line 50
    :cond_0
    return-void
.end method

.method public final synthetic dump(Loby;Landroid/util/Printer;Z)V
    .locals 0

    const/4 p1, 0x0

    .line 51
    invoke-interface {p0, p2, p1}, Lobz;->dump(Landroid/util/Printer;Z)V

    return-void
.end method

.method public final getDumpableTag()Ljava/lang/String;
    .locals 0

    .line 1
    const-string p0, "WindowMetricsHelper"

    .line 2
    .line 3
    return-object p0
.end method

.method public final onApplyWindowInsets(Landroid/view/View;Landroid/view/WindowInsets;)Landroid/view/WindowInsets;
    .locals 1

    .line 1
    const/4 v0, 0x1

    .line 2
    iput-boolean v0, p0, Lpky;->d:Z

    .line 3
    .line 4
    invoke-virtual {p1, p2}, Landroid/view/View;->onApplyWindowInsets(Landroid/view/WindowInsets;)Landroid/view/WindowInsets;

    .line 5
    .line 6
    .line 7
    move-result-object p0

    .line 8
    return-object p0
.end method

.method public final onLayoutChange(Landroid/view/View;IIIIIIII)V
    .locals 2

    .line 1
    iget-boolean p1, p0, Lpky;->d:Z

    const/4 v0, 0x0

    const/4 v1, 0x1

    if-nez p1, :cond_1

    if-ne p2, p6, :cond_0

    if-ne p3, p7, :cond_0

    if-ne p4, p8, :cond_0

    if-ne p5, p9, :cond_0

    move p1, v0

    goto :goto_0

    :cond_0
    move p1, v1

    :goto_0
    iput-boolean p1, p0, Lpky;->d:Z

    :cond_1
    iget-object p2, p0, Lpky;->a:Landroid/view/Window;

    if-eqz p1, :cond_4

    if-eqz p2, :cond_4

    invoke-virtual {p2}, Landroid/view/Window;->getDecorView()Landroid/view/View;

    move-result-object p1

    invoke-virtual {p1}, Landroid/view/View;->getVisibility()I

    move-result p1

    if-nez p1, :cond_4

    iput-boolean v0, p0, Lpky;->d:Z

    sget-object p1, Ltsh;->a:Lxhg;

    invoke-virtual {p1}, Lxgw;->b()Lxhu;

    move-result-object p1

    .line 2
    check-cast p1, Lxhd;

    const/16 p3, 0xb0

    const-string p4, "WindowMetricsNotification.java"

    const-string p5, "com/google/android/libraries/inputmethod/windowmetrics/WindowMetricsNotification"

    const-string p6, "notifyWithWindow"

    invoke-interface {p1, p5, p6, p3, p4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    move-result-object p1

    check-cast p1, Lxhd;

    invoke-interface {p1}, Lxhd;->r()V

    .line 3
    invoke-virtual {p2}, Landroid/view/Window;->getContext()Landroid/content/Context;

    move-result-object p1

    new-instance p3, Landroid/graphics/Rect;

    .line 4
    invoke-direct {p3}, Landroid/graphics/Rect;-><init>()V

    .line 5
    invoke-virtual {p2}, Landroid/view/Window;->getDecorView()Landroid/view/View;

    move-result-object p4

    .line 6
    invoke-virtual {p4, p3}, Landroid/view/View;->getWindowVisibleDisplayFrame(Landroid/graphics/Rect;)V

    .line 7
    invoke-virtual {p4}, Landroid/view/View;->getRootWindowInsets()Landroid/view/WindowInsets;

    move-result-object p5

    if-nez p5, :cond_2

    new-instance p5, Landroid/graphics/Rect;

    .line 8
    invoke-direct {p5}, Landroid/graphics/Rect;-><init>()V

    goto :goto_2

    .line 9
    :cond_2
    new-instance p6, Landroid/graphics/Rect;

    .line 10
    invoke-direct {p6}, Landroid/graphics/Rect;-><init>()V

    sget p7, Landroid/os/Build$VERSION;->SDK_INT:I

    const/16 p8, 0x1e

    if-lt p7, p8, :cond_3

    .line 11
    invoke-static {}, La$$ExternalSyntheticApiModelOutline0;->m$8()I

    move-result p7

    invoke-static {p5, p7}, La$$ExternalSyntheticApiModelOutline0;->m(Landroid/view/WindowInsets;I)Landroid/graphics/Insets;

    move-result-object p5

    .line 12
    invoke-static {p5}, Lck$$ExternalSyntheticApiModelOutline0;->m(Landroid/graphics/Insets;)I

    move-result p7

    iput p7, p6, Landroid/graphics/Rect;->left:I

    .line 13
    invoke-static {p5}, Lck$$ExternalSyntheticApiModelOutline0;->m$1(Landroid/graphics/Insets;)I

    move-result p7

    iput p7, p6, Landroid/graphics/Rect;->top:I

    .line 14
    invoke-static {p5}, Lck$$ExternalSyntheticApiModelOutline0;->m$2(Landroid/graphics/Insets;)I

    move-result p7

    iput p7, p6, Landroid/graphics/Rect;->right:I

    .line 15
    invoke-static {p5}, Lck$$ExternalSyntheticApiModelOutline0;->m$3(Landroid/graphics/Insets;)I

    move-result p5

    iput p5, p6, Landroid/graphics/Rect;->bottom:I

    goto :goto_1

    .line 16
    :cond_3
    invoke-virtual {p5}, Landroid/view/WindowInsets;->getStableInsetLeft()I

    move-result p7

    iput p7, p6, Landroid/graphics/Rect;->left:I

    .line 17
    invoke-virtual {p5}, Landroid/view/WindowInsets;->getStableInsetTop()I

    move-result p7

    iput p7, p6, Landroid/graphics/Rect;->top:I

    .line 18
    invoke-virtual {p5}, Landroid/view/WindowInsets;->getStableInsetRight()I

    move-result p7

    iput p7, p6, Landroid/graphics/Rect;->right:I

    .line 19
    invoke-virtual {p5}, Landroid/view/WindowInsets;->getStableInsetBottom()I

    move-result p5

    iput p5, p6, Landroid/graphics/Rect;->bottom:I

    :goto_1
    move-object p5, p6

    .line 20
    :goto_2
    new-instance p6, Landroid/graphics/Rect;

    .line 21
    invoke-virtual {p4}, Landroid/view/View;->getWidth()I

    move-result p7

    invoke-virtual {p4}, Landroid/view/View;->getHeight()I

    move-result p8

    invoke-direct {p6, v0, v0, p7, p8}, Landroid/graphics/Rect;-><init>(IIII)V

    const/4 p7, 0x2

    new-array p7, p7, [I

    .line 22
    invoke-virtual {p4, p7}, Landroid/view/View;->getLocationOnScreen([I)V

    aget p4, p7, v0

    aget p7, p7, v1

    .line 23
    invoke-virtual {p6, p4, p7}, Landroid/graphics/Rect;->offset(II)V

    .line 24
    invoke-static {p1}, Lnig;->d(Landroid/content/Context;)Landroid/view/Display;

    move-result-object p4

    new-instance p8, Landroid/util/DisplayMetrics;

    .line 25
    invoke-direct {p8}, Landroid/util/DisplayMetrics;-><init>()V

    .line 26
    invoke-virtual {p4, p8}, Landroid/view/Display;->getRealMetrics(Landroid/util/DisplayMetrics;)V

    .line 27
    iget p7, p3, Landroid/graphics/Rect;->left:I

    iget p9, p5, Landroid/graphics/Rect;->left:I

    sub-int/2addr p7, p9

    iput p7, p3, Landroid/graphics/Rect;->left:I

    .line 28
    iget p7, p3, Landroid/graphics/Rect;->top:I

    iget p9, p5, Landroid/graphics/Rect;->top:I

    sub-int/2addr p7, p9

    iput p7, p3, Landroid/graphics/Rect;->top:I

    .line 29
    iget p7, p3, Landroid/graphics/Rect;->right:I

    iget p9, p5, Landroid/graphics/Rect;->right:I

    add-int/2addr p7, p9

    iput p7, p3, Landroid/graphics/Rect;->right:I

    .line 30
    iget p7, p3, Landroid/graphics/Rect;->bottom:I

    iget p9, p5, Landroid/graphics/Rect;->bottom:I

    add-int/2addr p7, p9

    iput p7, p3, Landroid/graphics/Rect;->bottom:I

    .line 31
    invoke-virtual {p1}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    move-result-object p1

    invoke-virtual {p1}, Landroid/content/res/Resources;->getConfiguration()Landroid/content/res/Configuration;

    move-result-object p1

    move-object p7, p4

    move-object p4, p5

    move-object p5, p6

    .line 32
    iget p6, p1, Landroid/content/res/Configuration;->densityDpi:I

    iget p1, p1, Landroid/content/res/Configuration;->smallestScreenWidthDp:I

    .line 33
    invoke-virtual {p7}, Landroid/view/Display;->getDisplayId()I

    move-result p9

    move p7, p1

    .line 34
    invoke-static/range {p3 .. p9}, Ltsh;->C(Landroid/graphics/Rect;Landroid/graphics/Rect;Landroid/graphics/Rect;IILandroid/util/DisplayMetrics;I)V

    .line 35
    invoke-static {}, Ltsh;->x()Ltsh;

    move-result-object p1

    .line 36
    invoke-virtual {p2}, Landroid/view/Window;->getContext()Landroid/content/Context;

    move-result-object p2

    .line 37
    invoke-static {p2}, Lnig;->d(Landroid/content/Context;)Landroid/view/Display;

    move-result-object p3

    new-instance p4, Landroid/util/DisplayMetrics;

    .line 38
    invoke-direct {p4}, Landroid/util/DisplayMetrics;-><init>()V

    .line 39
    invoke-virtual {p3, p4}, Landroid/view/Display;->getRealMetrics(Landroid/util/DisplayMetrics;)V

    iget-object p0, p0, Lpky;->c:Ljava/util/HashMap;

    .line 40
    invoke-virtual {p2}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    move-result-object p2

    invoke-virtual {p2}, Landroid/content/res/Resources;->getConfiguration()Landroid/content/res/Configuration;

    move-result-object p2

    .line 41
    invoke-static {p3, p4, p2}, Lpky;->b(Landroid/view/Display;Landroid/util/DisplayMetrics;Landroid/content/res/Configuration;)Lpkx;

    move-result-object p2

    .line 42
    invoke-virtual {p0, p2, p1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    :cond_4
    return-void
.end method

.method public final synthetic supportDumpOnWorkerThread()Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return p0
.end method
