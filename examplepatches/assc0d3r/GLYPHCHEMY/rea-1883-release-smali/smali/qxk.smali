.class public final Lqxk;
.super Lqxa;
.source "PG"


# static fields
.field private static final g:Lxhg;


# instance fields
.field private final h:Ljava/util/LinkedHashSet;

.field private final i:Landroid/view/WindowManager;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/libraries/inputmethod/popupviewmanager/PopupImeWindowManager"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lqxk;->g:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Lqxp;)V
    .locals 0

    .line 1
    invoke-direct {p0, p2}, Lqxa;-><init>(Lqxp;)V

    .line 2
    .line 3
    .line 4
    new-instance p2, Ljava/util/LinkedHashSet;

    .line 5
    .line 6
    invoke-direct {p2}, Ljava/util/LinkedHashSet;-><init>()V

    .line 7
    .line 8
    .line 9
    iput-object p2, p0, Lqxk;->h:Ljava/util/LinkedHashSet;

    .line 10
    .line 11
    const-class p2, Landroid/view/WindowManager;

    .line 12
    .line 13
    invoke-virtual {p1, p2}, Landroid/content/Context;->getSystemService(Ljava/lang/Class;)Ljava/lang/Object;

    .line 14
    .line 15
    .line 16
    move-result-object p1

    .line 17
    check-cast p1, Landroid/view/WindowManager;

    .line 18
    .line 19
    iput-object p1, p0, Lqxk;->i:Landroid/view/WindowManager;

    .line 20
    .line 21
    return-void
.end method

.method private final V(Landroid/view/View;)V
    .locals 5

    .line 1
    invoke-virtual {p1}, Landroid/view/View;->getParent()Landroid/view/ViewParent;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    instance-of v1, v0, Landroid/view/ViewGroup;

    .line 6
    .line 7
    if-eqz v1, :cond_1

    .line 8
    .line 9
    check-cast v0, Landroid/view/ViewGroup;

    .line 10
    .line 11
    iget-object p0, p0, Lqxk;->i:Landroid/view/WindowManager;

    .line 12
    .line 13
    if-eqz p0, :cond_0

    .line 14
    .line 15
    invoke-interface {p0, v0}, Landroid/view/WindowManager;->removeViewImmediate(Landroid/view/View;)V

    .line 16
    .line 17
    .line 18
    sget-object p0, Lqxk;->g:Lxhg;

    .line 19
    .line 20
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 21
    .line 22
    .line 23
    move-result-object p0

    .line 24
    check-cast p0, Lxhd;

    .line 25
    .line 26
    const/16 v1, 0xc0

    .line 27
    .line 28
    const-string v2, "PopupImeWindowManager.java"

    .line 29
    .line 30
    const-string v3, "com/google/android/libraries/inputmethod/popupviewmanager/PopupImeWindowManager"

    .line 31
    .line 32
    const-string v4, "removeViewFromWindow"

    .line 33
    .line 34
    invoke-interface {p0, v3, v4, v1, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 35
    .line 36
    .line 37
    move-result-object p0

    .line 38
    check-cast p0, Lxhd;

    .line 39
    .line 40
    const-string v1, "Removed view %s from popup ime window"

    .line 41
    .line 42
    invoke-interface {p0, v1, p1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 43
    .line 44
    .line 45
    :cond_0
    invoke-virtual {v0, p1}, Landroid/view/ViewGroup;->removeView(Landroid/view/View;)V

    .line 46
    .line 47
    .line 48
    :cond_1
    return-void
.end method

.method private static W(Landroid/view/WindowManager$LayoutParams;Landroid/view/View;[F)V
    .locals 6

    .line 1
    sget v0, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 2
    .line 3
    const/16 v1, 0x1e

    .line 4
    .line 5
    const/4 v2, 0x1

    .line 6
    const/4 v3, 0x0

    .line 7
    if-ge v0, v1, :cond_0

    .line 8
    .line 9
    new-instance v0, Landroid/graphics/Rect;

    .line 10
    .line 11
    invoke-direct {v0}, Landroid/graphics/Rect;-><init>()V

    .line 12
    .line 13
    .line 14
    invoke-static {v0}, Ltsh;->B(Landroid/graphics/Rect;)V

    .line 15
    .line 16
    .line 17
    invoke-virtual {v0}, Landroid/graphics/Rect;->isEmpty()Z

    .line 18
    .line 19
    .line 20
    move-result v1

    .line 21
    if-nez v1, :cond_0

    .line 22
    .line 23
    invoke-static {p1, v0}, Ltrw;->e(Landroid/view/View;Landroid/graphics/Rect;)Landroid/util/Size;

    .line 24
    .line 25
    .line 26
    move-result-object p1

    .line 27
    aget v1, p2, v3

    .line 28
    .line 29
    float-to-int v1, v1

    .line 30
    iget v3, v0, Landroid/graphics/Rect;->left:I

    .line 31
    .line 32
    invoke-virtual {v0}, Landroid/graphics/Rect;->width()I

    .line 33
    .line 34
    .line 35
    move-result v4

    .line 36
    invoke-virtual {p1}, Landroid/util/Size;->getWidth()I

    .line 37
    .line 38
    .line 39
    move-result v5

    .line 40
    sub-int/2addr v4, v5

    .line 41
    div-int/lit8 v4, v4, 0x2

    .line 42
    .line 43
    add-int/2addr v3, v4

    .line 44
    sub-int/2addr v1, v3

    .line 45
    iput v1, p0, Landroid/view/WindowManager$LayoutParams;->x:I

    .line 46
    .line 47
    iget v0, v0, Landroid/graphics/Rect;->bottom:I

    .line 48
    .line 49
    invoke-virtual {p1}, Landroid/util/Size;->getHeight()I

    .line 50
    .line 51
    .line 52
    move-result p1

    .line 53
    sub-int/2addr v0, p1

    .line 54
    aget p1, p2, v2

    .line 55
    .line 56
    float-to-int p1, p1

    .line 57
    sub-int/2addr v0, p1

    .line 58
    iput v0, p0, Landroid/view/WindowManager$LayoutParams;->y:I

    .line 59
    .line 60
    goto :goto_0

    .line 61
    :cond_0
    aget p1, p2, v3

    .line 62
    .line 63
    float-to-int p1, p1

    .line 64
    iput p1, p0, Landroid/view/WindowManager$LayoutParams;->x:I

    .line 65
    .line 66
    aget p1, p2, v2

    .line 67
    .line 68
    float-to-int p1, p1

    .line 69
    iput p1, p0, Landroid/view/WindowManager$LayoutParams;->y:I

    .line 70
    .line 71
    :goto_0
    return-void
.end method


# virtual methods
.method public final A(Landroid/view/View;)Z
    .locals 1

    .line 1
    if-eqz p1, :cond_0

    .line 2
    .line 3
    iget-object v0, p0, Lqxk;->h:Ljava/util/LinkedHashSet;

    .line 4
    .line 5
    invoke-virtual {v0, p1}, Ljava/util/LinkedHashSet;->contains(Ljava/lang/Object;)Z

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    if-eqz v0, :cond_0

    .line 10
    .line 11
    invoke-super {p0, p1}, Lqxa;->A(Landroid/view/View;)Z

    .line 12
    .line 13
    .line 14
    move-result p0

    .line 15
    if-eqz p0, :cond_0

    .line 16
    .line 17
    const/4 p0, 0x1

    .line 18
    goto :goto_0

    .line 19
    :cond_0
    const/4 p0, 0x0

    .line 20
    :goto_0
    return p0
.end method

.method public final I()Ljava/util/List;
    .locals 0

    .line 1
    iget-object p0, p0, Lqxk;->h:Ljava/util/LinkedHashSet;

    .line 2
    .line 3
    invoke-static {p0}, Lwyx;->n(Ljava/util/Collection;)Lwyx;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    return-object p0
.end method

.method protected final K(Landroid/view/View;)V
    .locals 0

    .line 1
    invoke-direct {p0, p1}, Lqxk;->V(Landroid/view/View;)V

    .line 2
    .line 3
    .line 4
    iget-object p0, p0, Lqxk;->h:Ljava/util/LinkedHashSet;

    .line 5
    .line 6
    invoke-virtual {p0, p1}, Ljava/util/LinkedHashSet;->remove(Ljava/lang/Object;)Z

    .line 7
    .line 8
    .line 9
    return-void
.end method

.method protected final O()Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return p0
.end method

.method protected final P()Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return p0
.end method

.method protected final Q(Landroid/view/View;Landroid/view/View;Lqyi;)Z
    .locals 0

    .line 1
    iget-object p0, p0, Lqxa;->e:Landroid/view/View;

    .line 2
    .line 3
    if-nez p0, :cond_0

    .line 4
    .line 5
    iget-boolean p0, p3, Lqyi;->B:Z

    .line 6
    .line 7
    if-eqz p0, :cond_0

    .line 8
    .line 9
    const/4 p0, 0x1

    .line 10
    goto :goto_0

    .line 11
    :cond_0
    const/4 p0, 0x0

    .line 12
    :goto_0
    return p0
.end method

.method protected final S(Landroid/view/View;[FLqyi;Z)V
    .locals 9

    .line 1
    iget-object p4, p0, Lqxk;->i:Landroid/view/WindowManager;

    .line 2
    .line 3
    if-eqz p4, :cond_9

    .line 4
    .line 5
    iget-object v0, p0, Lqxk;->d:Lqxp;

    .line 6
    .line 7
    invoke-interface {v0}, Lqxp;->getWindow()Landroid/app/Dialog;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    invoke-virtual {v0}, Landroid/app/Dialog;->getWindow()Landroid/view/Window;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    if-eqz v0, :cond_9

    .line 16
    .line 17
    iget-object p0, p0, Lqxk;->h:Ljava/util/LinkedHashSet;

    .line 18
    .line 19
    invoke-virtual {p0, p1}, Ljava/util/LinkedHashSet;->remove(Ljava/lang/Object;)Z

    .line 20
    .line 21
    .line 22
    move-result v1

    .line 23
    invoke-virtual {p0, p1}, Ljava/util/LinkedHashSet;->add(Ljava/lang/Object;)Z

    .line 24
    .line 25
    .line 26
    if-nez v1, :cond_8

    .line 27
    .line 28
    new-instance v1, Landroid/widget/FrameLayout;

    .line 29
    .line 30
    invoke-virtual {p1}, Landroid/view/View;->getContext()Landroid/content/Context;

    .line 31
    .line 32
    .line 33
    move-result-object v2

    .line 34
    invoke-direct {v1, v2}, Landroid/widget/FrameLayout;-><init>(Landroid/content/Context;)V

    .line 35
    .line 36
    .line 37
    new-instance v2, Landroid/widget/FrameLayout$LayoutParams;

    .line 38
    .line 39
    const/4 v3, -0x2

    .line 40
    invoke-direct {v2, v3, v3}, Landroid/widget/FrameLayout$LayoutParams;-><init>(II)V

    .line 41
    .line 42
    .line 43
    invoke-virtual {p1}, Landroid/view/View;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 44
    .line 45
    .line 46
    move-result-object v4

    .line 47
    check-cast v4, Landroid/widget/FrameLayout$LayoutParams;

    .line 48
    .line 49
    const/4 v5, -0x1

    .line 50
    if-eqz v4, :cond_1

    .line 51
    .line 52
    iget v6, v4, Landroid/widget/FrameLayout$LayoutParams;->width:I

    .line 53
    .line 54
    if-ne v6, v5, :cond_0

    .line 55
    .line 56
    iput v5, v2, Landroid/widget/FrameLayout$LayoutParams;->width:I

    .line 57
    .line 58
    :cond_0
    iget v6, v4, Landroid/widget/FrameLayout$LayoutParams;->height:I

    .line 59
    .line 60
    if-ne v6, v5, :cond_1

    .line 61
    .line 62
    iput v5, v2, Landroid/widget/FrameLayout$LayoutParams;->height:I

    .line 63
    .line 64
    :cond_1
    invoke-static {v1}, Lqxk;->R(Landroid/widget/FrameLayout;)V

    .line 65
    .line 66
    .line 67
    invoke-virtual {v1, v2}, Landroid/widget/FrameLayout;->setLayoutParams(Landroid/view/ViewGroup$LayoutParams;)V

    .line 68
    .line 69
    .line 70
    invoke-virtual {v1, p1}, Landroid/widget/FrameLayout;->addView(Landroid/view/View;)V

    .line 71
    .line 72
    .line 73
    const/4 v2, 0x0

    .line 74
    invoke-virtual {v1, v2}, Landroid/widget/FrameLayout;->setClipChildren(Z)V

    .line 75
    .line 76
    .line 77
    new-instance v2, Landroid/view/WindowManager$LayoutParams;

    .line 78
    .line 79
    const/16 v6, 0x118

    .line 80
    .line 81
    const/4 v7, -0x3

    .line 82
    const/16 v8, 0x7db

    .line 83
    .line 84
    invoke-direct {v2, v8, v6, v7}, Landroid/view/WindowManager$LayoutParams;-><init>(III)V

    .line 85
    .line 86
    .line 87
    invoke-virtual {v0}, Landroid/view/Window;->getAttributes()Landroid/view/WindowManager$LayoutParams;

    .line 88
    .line 89
    .line 90
    move-result-object v0

    .line 91
    iget-object v0, v0, Landroid/view/WindowManager$LayoutParams;->token:Landroid/os/IBinder;

    .line 92
    .line 93
    iput-object v0, v2, Landroid/view/WindowManager$LayoutParams;->token:Landroid/os/IBinder;

    .line 94
    .line 95
    iput v3, v2, Landroid/view/WindowManager$LayoutParams;->width:I

    .line 96
    .line 97
    iput v3, v2, Landroid/view/WindowManager$LayoutParams;->height:I

    .line 98
    .line 99
    const v0, 0x800033

    .line 100
    .line 101
    .line 102
    iput v0, v2, Landroid/view/WindowManager$LayoutParams;->gravity:I

    .line 103
    .line 104
    iget-object v0, v2, Landroid/view/WindowManager$LayoutParams;->token:Landroid/os/IBinder;

    .line 105
    .line 106
    const-string v3, "showViewAtLocation"

    .line 107
    .line 108
    const-string v6, "com/google/android/libraries/inputmethod/popupviewmanager/PopupImeWindowManager"

    .line 109
    .line 110
    const-string v7, "PopupImeWindowManager.java"

    .line 111
    .line 112
    if-nez v0, :cond_2

    .line 113
    .line 114
    sget-object p2, Lqxk;->g:Lxhg;

    .line 115
    .line 116
    invoke-virtual {p2}, Lxgw;->d()Lxhu;

    .line 117
    .line 118
    .line 119
    move-result-object p2

    .line 120
    check-cast p2, Lxhd;

    .line 121
    .line 122
    const/16 p3, 0x65

    .line 123
    .line 124
    invoke-interface {p2, v6, v3, p3, v7}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 125
    .line 126
    .line 127
    move-result-object p2

    .line 128
    check-cast p2, Lxhd;

    .line 129
    .line 130
    const-string p3, "Input window token is null. Cannot show popup view in popup ime window."

    .line 131
    .line 132
    invoke-interface {p2, p3}, Lxhd;->t(Ljava/lang/String;)V

    .line 133
    .line 134
    .line 135
    invoke-virtual {v1, p1}, Landroid/widget/FrameLayout;->removeView(Landroid/view/View;)V

    .line 136
    .line 137
    .line 138
    invoke-virtual {p0, p1}, Ljava/util/LinkedHashSet;->remove(Ljava/lang/Object;)Z

    .line 139
    .line 140
    .line 141
    goto :goto_0

    .line 142
    :cond_2
    invoke-virtual {p1}, Landroid/view/View;->isEnabled()Z

    .line 143
    .line 144
    .line 145
    move-result p0

    .line 146
    if-eqz p0, :cond_3

    .line 147
    .line 148
    invoke-virtual {p1}, Landroid/view/View;->isClickable()Z

    .line 149
    .line 150
    .line 151
    move-result p0

    .line 152
    if-eqz p0, :cond_3

    .line 153
    .line 154
    iget p0, v2, Landroid/view/WindowManager$LayoutParams;->flags:I

    .line 155
    .line 156
    and-int/lit8 p0, p0, -0x9

    .line 157
    .line 158
    iput p0, v2, Landroid/view/WindowManager$LayoutParams;->flags:I

    .line 159
    .line 160
    iget p0, v2, Landroid/view/WindowManager$LayoutParams;->flags:I

    .line 161
    .line 162
    and-int/lit8 p0, p0, -0x11

    .line 163
    .line 164
    iput p0, v2, Landroid/view/WindowManager$LayoutParams;->flags:I

    .line 165
    .line 166
    :cond_3
    iget-object p0, p3, Lqyi;->C:Lqyf;

    .line 167
    .line 168
    sget-object v0, Lqyf;->a:Lqyf;

    .line 169
    .line 170
    if-eq p0, v0, :cond_4

    .line 171
    .line 172
    iget-object p0, p3, Lqyi;->D:Lqyf;

    .line 173
    .line 174
    if-ne p0, v0, :cond_5

    .line 175
    .line 176
    :cond_4
    iget p0, v2, Landroid/view/WindowManager$LayoutParams;->flags:I

    .line 177
    .line 178
    and-int/lit16 p0, p0, -0x101

    .line 179
    .line 180
    iput p0, v2, Landroid/view/WindowManager$LayoutParams;->flags:I

    .line 181
    .line 182
    :cond_5
    if-eqz v4, :cond_7

    .line 183
    .line 184
    iget p0, v4, Landroid/widget/FrameLayout$LayoutParams;->width:I

    .line 185
    .line 186
    if-ne p0, v5, :cond_6

    .line 187
    .line 188
    iput v5, v2, Landroid/view/WindowManager$LayoutParams;->width:I

    .line 189
    .line 190
    :cond_6
    iget p0, v4, Landroid/widget/FrameLayout$LayoutParams;->height:I

    .line 191
    .line 192
    if-ne p0, v5, :cond_7

    .line 193
    .line 194
    iput v5, v2, Landroid/view/WindowManager$LayoutParams;->height:I

    .line 195
    .line 196
    :cond_7
    invoke-static {v2, p1, p2}, Lqxk;->W(Landroid/view/WindowManager$LayoutParams;Landroid/view/View;[F)V

    .line 197
    .line 198
    .line 199
    invoke-interface {p4, v1, v2}, Landroid/view/WindowManager;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    .line 200
    .line 201
    .line 202
    sget-object p0, Lqxk;->g:Lxhg;

    .line 203
    .line 204
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 205
    .line 206
    .line 207
    move-result-object p0

    .line 208
    check-cast p0, Lxhd;

    .line 209
    .line 210
    const/16 p2, 0x80

    .line 211
    .line 212
    invoke-interface {p0, v6, v3, p2, v7}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 213
    .line 214
    .line 215
    move-result-object p0

    .line 216
    check-cast p0, Lxhd;

    .line 217
    .line 218
    iget p2, v2, Landroid/view/WindowManager$LayoutParams;->x:I

    .line 219
    .line 220
    invoke-static {p2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 221
    .line 222
    .line 223
    move-result-object p2

    .line 224
    iget p3, v2, Landroid/view/WindowManager$LayoutParams;->y:I

    .line 225
    .line 226
    invoke-static {p3}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 227
    .line 228
    .line 229
    move-result-object p3

    .line 230
    const-string p4, "Showed view %s in popup ime window at position [%d, %d]"

    .line 231
    .line 232
    invoke-interface {p0, p4, p1, p2, p3}, Lxhd;->O(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 233
    .line 234
    .line 235
    goto :goto_0

    .line 236
    :cond_8
    invoke-virtual {p1}, Landroid/view/View;->getParent()Landroid/view/ViewParent;

    .line 237
    .line 238
    .line 239
    move-result-object p0

    .line 240
    check-cast p0, Landroid/view/ViewGroup;

    .line 241
    .line 242
    invoke-virtual {p0}, Landroid/view/ViewGroup;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 243
    .line 244
    .line 245
    move-result-object p3

    .line 246
    check-cast p3, Landroid/view/WindowManager$LayoutParams;

    .line 247
    .line 248
    if-eqz p3, :cond_9

    .line 249
    .line 250
    invoke-static {p3, p1, p2}, Lqxk;->W(Landroid/view/WindowManager$LayoutParams;Landroid/view/View;[F)V

    .line 251
    .line 252
    .line 253
    invoke-interface {p4, p0, p3}, Landroid/view/WindowManager;->updateViewLayout(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    .line 254
    .line 255
    .line 256
    :cond_9
    :goto_0
    return-void
.end method

.method public final a()Landroid/view/View;
    .locals 0

    .line 1
    iget-object p0, p0, Lqxk;->d:Lqxp;

    .line 2
    .line 3
    invoke-interface {p0}, Lqxp;->getWindow()Landroid/app/Dialog;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    invoke-virtual {p0}, Landroid/app/Dialog;->getWindow()Landroid/view/Window;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    if-nez p0, :cond_0

    .line 12
    .line 13
    invoke-static {}, Lrfl;->j()Landroid/view/View;

    .line 14
    .line 15
    .line 16
    move-result-object p0

    .line 17
    goto :goto_0

    .line 18
    :cond_0
    invoke-virtual {p0}, Landroid/view/Window;->getDecorView()Landroid/view/View;

    .line 19
    .line 20
    .line 21
    move-result-object p0

    .line 22
    :goto_0
    return-object p0
.end method

.method public final g()V
    .locals 3

    .line 1
    iget-object v0, p0, Lqxk;->h:Ljava/util/LinkedHashSet;

    .line 2
    .line 3
    invoke-virtual {v0}, Ljava/util/LinkedHashSet;->iterator()Ljava/util/Iterator;

    .line 4
    .line 5
    .line 6
    move-result-object v1

    .line 7
    :goto_0
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    .line 8
    .line 9
    .line 10
    move-result v2

    .line 11
    if-eqz v2, :cond_0

    .line 12
    .line 13
    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 14
    .line 15
    .line 16
    move-result-object v2

    .line 17
    check-cast v2, Landroid/view/View;

    .line 18
    .line 19
    invoke-direct {p0, v2}, Lqxk;->V(Landroid/view/View;)V

    .line 20
    .line 21
    .line 22
    goto :goto_0

    .line 23
    :cond_0
    invoke-virtual {v0}, Ljava/util/LinkedHashSet;->clear()V

    .line 24
    .line 25
    .line 26
    invoke-super {p0}, Lqxa;->g()V

    .line 27
    .line 28
    .line 29
    return-void
.end method

.method public final bridge synthetic onAnimationCancel(Landroid/animation/Animator;)V
    .locals 0

    .line 1
    return-void
.end method

.method public final bridge synthetic onAnimationRepeat(Landroid/animation/Animator;)V
    .locals 0

    .line 1
    return-void
.end method

.method public final bridge synthetic onAnimationStart(Landroid/animation/Animator;)V
    .locals 0

    .line 1
    return-void
.end method

.method public final y(Landroid/view/View;)Z
    .locals 0

    .line 1
    iget-object p0, p0, Lqxk;->h:Ljava/util/LinkedHashSet;

    .line 2
    .line 3
    invoke-virtual {p0, p1}, Ljava/util/LinkedHashSet;->contains(Ljava/lang/Object;)Z

    .line 4
    .line 5
    .line 6
    move-result p0

    .line 7
    return p0
.end method
