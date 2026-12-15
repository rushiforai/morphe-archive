.class public final Lmsw;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field private static final b:Lxhg;


# instance fields
.field public a:Landroid/view/View;

.field private final c:Landroid/content/Context;

.field private final d:Lqxf;

.field private final e:Landroid/view/View;

.field private f:Landroid/widget/PopupWindow;

.field private g:Landroid/view/View;

.field private final h:Lmth;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/libraries/inputmethod/accessory/navigation/AccessoryNavigationHighlightViewController"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lmsw;->b:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Lqxf;Landroid/view/View;)V
    .locals 2

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lmsw;->c:Landroid/content/Context;

    .line 5
    .line 6
    iput-object p2, p0, Lmsw;->d:Lqxf;

    .line 7
    .line 8
    iput-object p3, p0, Lmsw;->e:Landroid/view/View;

    .line 9
    .line 10
    new-instance p2, Lmth;

    .line 11
    .line 12
    invoke-virtual {p1}, Landroid/content/Context;->getTheme()Landroid/content/res/Resources$Theme;

    .line 13
    .line 14
    .line 15
    move-result-object p3

    .line 16
    const/4 v0, 0x0

    .line 17
    const v1, 0x1010435

    .line 18
    .line 19
    .line 20
    invoke-static {p3, v0, v1}, Lslw;->n(Landroid/content/res/Resources$Theme;II)I

    .line 21
    .line 22
    .line 23
    move-result p3

    .line 24
    invoke-direct {p2, p1, p3}, Lmth;-><init>(Landroid/content/Context;I)V

    .line 25
    .line 26
    .line 27
    iput-object p2, p0, Lmsw;->h:Lmth;

    .line 28
    .line 29
    return-void
.end method

.method private final e()V
    .locals 3

    .line 1
    iget-object v0, p0, Lmsw;->a:Landroid/view/View;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    iget-object p0, p0, Lmsw;->d:Lqxf;

    .line 6
    .line 7
    const/4 v1, 0x0

    .line 8
    const/4 v2, 0x0

    .line 9
    invoke-interface {p0, v0, v1, v2}, Lqxf;->i(Landroid/view/View;Landroid/animation/Animator;Z)V

    .line 10
    .line 11
    .line 12
    :cond_0
    return-void
.end method

.method private final f()V
    .locals 1

    .line 1
    iget-object v0, p0, Lmsw;->f:Landroid/widget/PopupWindow;

    .line 2
    .line 3
    if-eqz v0, :cond_1

    .line 4
    .line 5
    invoke-virtual {v0}, Landroid/widget/PopupWindow;->isShowing()Z

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    if-eqz v0, :cond_0

    .line 10
    .line 11
    iget-object v0, p0, Lmsw;->f:Landroid/widget/PopupWindow;

    .line 12
    .line 13
    invoke-virtual {v0}, Landroid/widget/PopupWindow;->dismiss()V

    .line 14
    .line 15
    .line 16
    :cond_0
    const/4 v0, 0x0

    .line 17
    iput-object v0, p0, Lmsw;->f:Landroid/widget/PopupWindow;

    .line 18
    .line 19
    :cond_1
    iget-object p0, p0, Lmsw;->a:Landroid/view/View;

    .line 20
    .line 21
    if-eqz p0, :cond_2

    .line 22
    .line 23
    invoke-static {p0}, Ltrw;->w(Landroid/view/View;)V

    .line 24
    .line 25
    .line 26
    :cond_2
    return-void
.end method


# virtual methods
.method final a(Landroid/view/View;)Landroid/view/View;
    .locals 2

    .line 1
    iget-object v0, p0, Lmsw;->e:Landroid/view/View;

    .line 2
    .line 3
    invoke-virtual {v0}, Landroid/view/View;->isAttachedToWindow()Z

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    if-nez v0, :cond_4

    .line 8
    .line 9
    new-instance p0, Lpjr;

    .line 10
    .line 11
    invoke-direct {p0}, Lpjq;-><init>()V

    .line 12
    .line 13
    .line 14
    const v0, 0x102001e

    .line 15
    .line 16
    .line 17
    :try_start_0
    invoke-virtual {p0, v0}, Lpjq;->c(I)Landroid/view/View;

    .line 18
    .line 19
    .line 20
    move-result-object v0

    .line 21
    if-eqz v0, :cond_0

    .line 22
    .line 23
    invoke-virtual {v0}, Landroid/view/View;->isAttachedToWindow()Z

    .line 24
    .line 25
    .line 26
    move-result v1

    .line 27
    if-nez v1, :cond_1

    .line 28
    .line 29
    :cond_0
    invoke-virtual {p0}, Lpjq;->e()Landroid/view/Window;

    .line 30
    .line 31
    .line 32
    move-result-object v0

    .line 33
    if-eqz v0, :cond_2

    .line 34
    .line 35
    invoke-virtual {v0}, Landroid/view/Window;->getDecorView()Landroid/view/View;

    .line 36
    .line 37
    .line 38
    move-result-object v0

    .line 39
    invoke-virtual {v0}, Landroid/view/View;->isAttachedToWindow()Z

    .line 40
    .line 41
    .line 42
    move-result v1
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 43
    if-eqz v1, :cond_2

    .line 44
    .line 45
    :cond_1
    move-object p1, v0

    .line 46
    invoke-virtual {p0}, Lpjq;->close()V

    .line 47
    .line 48
    .line 49
    goto :goto_1

    .line 50
    :cond_2
    invoke-virtual {p0}, Lpjq;->close()V

    .line 51
    .line 52
    .line 53
    if-eqz p1, :cond_3

    .line 54
    .line 55
    invoke-virtual {p1}, Landroid/view/View;->isAttachedToWindow()Z

    .line 56
    .line 57
    .line 58
    move-result p0

    .line 59
    if-nez p0, :cond_5

    .line 60
    .line 61
    :cond_3
    const/4 p1, 0x0

    .line 62
    goto :goto_1

    .line 63
    :catchall_0
    move-exception p1

    .line 64
    :try_start_1
    invoke-virtual {p0}, Lpjq;->close()V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_1

    .line 65
    .line 66
    .line 67
    goto :goto_0

    .line 68
    :catchall_1
    move-exception p0

    .line 69
    invoke-virtual {p1, p0}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 70
    .line 71
    .line 72
    :goto_0
    throw p1

    .line 73
    :cond_4
    iget-object p1, p0, Lmsw;->e:Landroid/view/View;

    .line 74
    .line 75
    :cond_5
    :goto_1
    return-object p1
.end method

.method public final b()V
    .locals 1

    .line 1
    const/4 v0, 0x0

    .line 2
    iput-object v0, p0, Lmsw;->g:Landroid/view/View;

    .line 3
    .line 4
    invoke-direct {p0}, Lmsw;->e()V

    .line 5
    .line 6
    .line 7
    invoke-direct {p0}, Lmsw;->f()V

    .line 8
    .line 9
    .line 10
    return-void
.end method

.method public final c(Landroid/view/View;)V
    .locals 1

    .line 1
    if-eqz p1, :cond_0

    .line 2
    .line 3
    iget-object v0, p0, Lmsw;->g:Landroid/view/View;

    .line 4
    .line 5
    if-ne v0, p1, :cond_0

    .line 6
    .line 7
    invoke-virtual {p0}, Lmsw;->b()V

    .line 8
    .line 9
    .line 10
    :cond_0
    return-void
.end method

.method public final d(Landroid/view/View;Landroid/graphics/Rect;IZ)V
    .locals 10

    .line 1
    iget-object v0, p0, Lmsw;->a:Landroid/view/View;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    if-nez v0, :cond_0

    .line 5
    .line 6
    iget-object v0, p0, Lmsw;->d:Lqxf;

    .line 7
    .line 8
    const v2, 0x7f0e05e9

    .line 9
    .line 10
    .line 11
    invoke-interface {v0, v2}, Lqxf;->c(I)Landroid/view/View;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    iput-object v0, p0, Lmsw;->a:Landroid/view/View;

    .line 16
    .line 17
    if-nez v0, :cond_0

    .line 18
    .line 19
    iput-object v1, p0, Lmsw;->g:Landroid/view/View;

    .line 20
    .line 21
    return-void

    .line 22
    :cond_0
    move-object v2, v0

    .line 23
    iget-object v0, p0, Lmsw;->c:Landroid/content/Context;

    .line 24
    .line 25
    invoke-virtual {v0}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 26
    .line 27
    .line 28
    move-result-object v0

    .line 29
    const v3, 0x7f07081b

    .line 30
    .line 31
    .line 32
    invoke-virtual {v0, v3}, Landroid/content/res/Resources;->getDimensionPixelSize(I)I

    .line 33
    .line 34
    .line 35
    move-result v0

    .line 36
    int-to-float v0, v0

    .line 37
    iget v3, p2, Landroid/graphics/Rect;->right:I

    .line 38
    .line 39
    iget v4, p2, Landroid/graphics/Rect;->left:I

    .line 40
    .line 41
    sub-int/2addr v3, v4

    .line 42
    iget v4, p2, Landroid/graphics/Rect;->bottom:I

    .line 43
    .line 44
    iget p2, p2, Landroid/graphics/Rect;->top:I

    .line 45
    .line 46
    sub-int/2addr v4, p2

    .line 47
    int-to-float p2, v4

    .line 48
    new-instance v4, Landroid/widget/FrameLayout$LayoutParams;

    .line 49
    .line 50
    int-to-float v3, v3

    .line 51
    add-float v5, v0, v0

    .line 52
    .line 53
    add-float/2addr p2, v5

    .line 54
    add-float/2addr v3, v5

    .line 55
    float-to-int v3, v3

    .line 56
    float-to-int p2, p2

    .line 57
    invoke-direct {v4, v3, p2}, Landroid/widget/FrameLayout$LayoutParams;-><init>(II)V

    .line 58
    .line 59
    .line 60
    invoke-virtual {v2, v4}, Landroid/view/View;->setLayoutParams(Landroid/view/ViewGroup$LayoutParams;)V

    .line 61
    .line 62
    .line 63
    iget-object v4, p0, Lmsw;->h:Lmth;

    .line 64
    .line 65
    invoke-virtual {v2, v4}, Landroid/view/View;->setBackground(Landroid/graphics/drawable/Drawable;)V

    .line 66
    .line 67
    .line 68
    invoke-virtual {v4, p3}, Lmth;->a(I)V

    .line 69
    .line 70
    .line 71
    invoke-direct {p0}, Lmsw;->e()V

    .line 72
    .line 73
    .line 74
    const/4 p3, 0x1

    .line 75
    if-eqz p4, :cond_4

    .line 76
    .line 77
    invoke-virtual {p0, p1}, Lmsw;->a(Landroid/view/View;)Landroid/view/View;

    .line 78
    .line 79
    .line 80
    move-result-object p4

    .line 81
    if-eqz p4, :cond_3

    .line 82
    .line 83
    invoke-virtual {p4}, Landroid/view/View;->getWindowToken()Landroid/os/IBinder;

    .line 84
    .line 85
    .line 86
    move-result-object v4

    .line 87
    if-eqz v4, :cond_3

    .line 88
    .line 89
    const/4 v4, 0x2

    .line 90
    new-array v5, v4, [I

    .line 91
    .line 92
    invoke-virtual {p0, p1}, Lmsw;->a(Landroid/view/View;)Landroid/view/View;

    .line 93
    .line 94
    .line 95
    move-result-object v6

    .line 96
    if-eqz v6, :cond_1

    .line 97
    .line 98
    invoke-static {v6, v5}, Ltrw;->v(Landroid/view/View;[I)V

    .line 99
    .line 100
    .line 101
    :cond_1
    new-array v4, v4, [I

    .line 102
    .line 103
    invoke-virtual {p1, v4}, Landroid/view/View;->getLocationOnScreen([I)V

    .line 104
    .line 105
    .line 106
    const/4 v6, 0x0

    .line 107
    aget v7, v4, v6

    .line 108
    .line 109
    int-to-float v7, v7

    .line 110
    sub-float/2addr v7, v0

    .line 111
    aget v8, v5, v6

    .line 112
    .line 113
    int-to-float v8, v8

    .line 114
    aget v4, v4, p3

    .line 115
    .line 116
    int-to-float v4, v4

    .line 117
    sub-float/2addr v4, v0

    .line 118
    aget p3, v5, p3

    .line 119
    .line 120
    int-to-float p3, p3

    .line 121
    iget-object v0, p0, Lmsw;->f:Landroid/widget/PopupWindow;

    .line 122
    .line 123
    sub-float/2addr v4, p3

    .line 124
    sub-float/2addr v7, v8

    .line 125
    float-to-int p3, v7

    .line 126
    float-to-int v4, v4

    .line 127
    if-eqz v0, :cond_2

    .line 128
    .line 129
    invoke-virtual {v0}, Landroid/widget/PopupWindow;->isShowing()Z

    .line 130
    .line 131
    .line 132
    move-result v0

    .line 133
    if-eqz v0, :cond_2

    .line 134
    .line 135
    iget-object p4, p0, Lmsw;->f:Landroid/widget/PopupWindow;

    .line 136
    .line 137
    invoke-virtual {p4, p3, v4, v3, p2}, Landroid/widget/PopupWindow;->update(IIII)V

    .line 138
    .line 139
    .line 140
    iput-object p1, p0, Lmsw;->g:Landroid/view/View;

    .line 141
    .line 142
    goto :goto_0

    .line 143
    :cond_2
    invoke-direct {p0}, Lmsw;->f()V

    .line 144
    .line 145
    .line 146
    invoke-static {v2}, Ltrw;->w(Landroid/view/View;)V

    .line 147
    .line 148
    .line 149
    new-instance v0, Landroid/widget/PopupWindow;

    .line 150
    .line 151
    invoke-direct {v0, v2, v3, p2}, Landroid/widget/PopupWindow;-><init>(Landroid/view/View;II)V

    .line 152
    .line 153
    .line 154
    iput-object v0, p0, Lmsw;->f:Landroid/widget/PopupWindow;

    .line 155
    .line 156
    :try_start_0
    invoke-virtual {v0, p4, v6, p3, v4}, Landroid/widget/PopupWindow;->showAtLocation(Landroid/view/View;III)V

    .line 157
    .line 158
    .line 159
    iput-object p1, p0, Lmsw;->g:Landroid/view/View;
    :try_end_0
    .catch Landroid/view/WindowManager$BadTokenException; {:try_start_0 .. :try_end_0} :catch_0

    .line 160
    .line 161
    goto :goto_0

    .line 162
    :catch_0
    move-exception v0

    .line 163
    move-object p1, v0

    .line 164
    move-object v9, p1

    .line 165
    sget-object p1, Lmsw;->b:Lxhg;

    .line 166
    .line 167
    invoke-virtual {p1}, Lxgw;->d()Lxhu;

    .line 168
    .line 169
    .line 170
    move-result-object v3

    .line 171
    const/16 v7, 0x97

    .line 172
    .line 173
    const-string v8, "AccessoryNavigationHighlightViewController.java"

    .line 174
    .line 175
    const-string v4, "Failed to show focus highlight popup window"

    .line 176
    .line 177
    const-string v5, "com/google/android/libraries/inputmethod/accessory/navigation/AccessoryNavigationHighlightViewController"

    .line 178
    .line 179
    const-string v6, "display"

    .line 180
    .line 181
    invoke-static/range {v3 .. v9}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 182
    .line 183
    .line 184
    iput-object v1, p0, Lmsw;->f:Landroid/widget/PopupWindow;

    .line 185
    .line 186
    iput-object v1, p0, Lmsw;->g:Landroid/view/View;

    .line 187
    .line 188
    invoke-static {v2}, Ltrw;->w(Landroid/view/View;)V

    .line 189
    .line 190
    .line 191
    goto :goto_0

    .line 192
    :cond_3
    iput-object v1, p0, Lmsw;->g:Landroid/view/View;

    .line 193
    .line 194
    invoke-direct {p0}, Lmsw;->f()V

    .line 195
    .line 196
    .line 197
    goto :goto_0

    .line 198
    :cond_4
    invoke-direct {p0}, Lmsw;->f()V

    .line 199
    .line 200
    .line 201
    invoke-static {}, Lqyi;->v()Lqye;

    .line 202
    .line 203
    .line 204
    move-result-object p2

    .line 205
    invoke-virtual {p2, v2}, Lqye;->F(Landroid/view/View;)V

    .line 206
    .line 207
    .line 208
    invoke-virtual {p2, p1}, Lqye;->e(Landroid/view/View;)V

    .line 209
    .line 210
    .line 211
    invoke-virtual {p2, p3}, Lqye;->B(Z)V

    .line 212
    .line 213
    .line 214
    invoke-virtual {p2}, Lqye;->P()V

    .line 215
    .line 216
    .line 217
    invoke-virtual {p2}, Lqye;->Q()V

    .line 218
    .line 219
    .line 220
    sget-object p4, Lqyd;->c:Lqyd;

    .line 221
    .line 222
    iput-object p4, p2, Lqye;->k:Lqyd;

    .line 223
    .line 224
    invoke-virtual {p2, p3}, Lqye;->u(I)V

    .line 225
    .line 226
    .line 227
    invoke-virtual {p2}, Lqye;->c()Lqyi;

    .line 228
    .line 229
    .line 230
    move-result-object p2

    .line 231
    iget-object p3, p0, Lmsw;->d:Lqxf;

    .line 232
    .line 233
    invoke-interface {p3, p2}, Lqxf;->v(Lqyi;)V

    .line 234
    .line 235
    .line 236
    iput-object p1, p0, Lmsw;->g:Landroid/view/View;

    .line 237
    .line 238
    :goto_0
    return-void
.end method
