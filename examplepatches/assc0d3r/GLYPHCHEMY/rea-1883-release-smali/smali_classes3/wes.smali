.class public Lwes;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field static final a:Landroid/os/Handler;

.field public static final b:Ljava/lang/String;

.field private static final u:Landroid/animation/TimeInterpolator;

.field private static final v:Landroid/animation/TimeInterpolator;

.field private static final w:Landroid/animation/TimeInterpolator;

.field private static final x:[I


# instance fields
.field private final A:Landroid/view/accessibility/AccessibilityManager;

.field public final c:I

.field public final d:I

.field public final e:I

.field public final f:Landroid/animation/TimeInterpolator;

.field public final g:Landroid/animation/TimeInterpolator;

.field public final h:Landroid/view/ViewGroup;

.field public final i:Landroid/content/Context;

.field public final j:Lwer;

.field public k:I

.field public l:I

.field public m:I

.field public n:I

.field public o:I

.field public p:I

.field public q:I

.field public r:Z

.field public final s:Lcom/google/android/material/snackbar/SnackbarContentLayout;

.field public final t:Lacjv;

.field private final y:Landroid/animation/TimeInterpolator;

.field private final z:Ljava/lang/Runnable;


# direct methods
.method static constructor <clinit>()V
    .locals 3

    .line 1
    sget-object v0, Lvtz;->b:Landroid/animation/TimeInterpolator;

    .line 2
    .line 3
    sput-object v0, Lwes;->u:Landroid/animation/TimeInterpolator;

    .line 4
    .line 5
    sget-object v0, Lvtz;->a:Landroid/animation/TimeInterpolator;

    .line 6
    .line 7
    sput-object v0, Lwes;->v:Landroid/animation/TimeInterpolator;

    .line 8
    .line 9
    sget-object v0, Lvtz;->d:Landroid/animation/TimeInterpolator;

    .line 10
    .line 11
    sput-object v0, Lwes;->w:Landroid/animation/TimeInterpolator;

    .line 12
    .line 13
    const v0, 0x7f04094c

    .line 14
    .line 15
    .line 16
    filled-new-array {v0}, [I

    .line 17
    .line 18
    .line 19
    move-result-object v0

    .line 20
    sput-object v0, Lwes;->x:[I

    .line 21
    .line 22
    const-string v0, "wes"

    .line 23
    .line 24
    sput-object v0, Lwes;->b:Ljava/lang/String;

    .line 25
    .line 26
    new-instance v0, Landroid/os/Handler;

    .line 27
    .line 28
    invoke-static {}, Landroid/os/Looper;->getMainLooper()Landroid/os/Looper;

    .line 29
    .line 30
    .line 31
    move-result-object v1

    .line 32
    new-instance v2, Lwem;

    .line 33
    .line 34
    invoke-direct {v2}, Ljava/lang/Object;-><init>()V

    .line 35
    .line 36
    .line 37
    invoke-direct {v0, v1, v2}, Landroid/os/Handler;-><init>(Landroid/os/Looper;Landroid/os/Handler$Callback;)V

    .line 38
    .line 39
    .line 40
    sput-object v0, Lwes;->a:Landroid/os/Handler;

    .line 41
    .line 42
    return-void
.end method

.method protected constructor <init>(Landroid/content/Context;Landroid/view/ViewGroup;Landroid/view/View;Lcom/google/android/material/snackbar/SnackbarContentLayout;)V
    .locals 5

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Lweo;

    .line 5
    .line 6
    const/4 v1, 0x1

    .line 7
    const/4 v2, 0x0

    .line 8
    invoke-direct {v0, p0, v1, v2}, Lweo;-><init>(Lwes;I[B)V

    .line 9
    .line 10
    .line 11
    iput-object v0, p0, Lwes;->z:Ljava/lang/Runnable;

    .line 12
    .line 13
    new-instance v0, Lacjv;

    .line 14
    .line 15
    invoke-direct {v0, p0, v2}, Lacjv;-><init>(Lwes;[B)V

    .line 16
    .line 17
    .line 18
    iput-object v0, p0, Lwes;->t:Lacjv;

    .line 19
    .line 20
    if-eqz p3, :cond_3

    .line 21
    .line 22
    if-eqz p4, :cond_2

    .line 23
    .line 24
    iput-object p2, p0, Lwes;->h:Landroid/view/ViewGroup;

    .line 25
    .line 26
    iput-object p4, p0, Lwes;->s:Lcom/google/android/material/snackbar/SnackbarContentLayout;

    .line 27
    .line 28
    iput-object p1, p0, Lwes;->i:Landroid/content/Context;

    .line 29
    .line 30
    invoke-static {p1}, Lvzu;->b(Landroid/content/Context;)V

    .line 31
    .line 32
    .line 33
    invoke-static {p1}, Landroid/view/LayoutInflater;->from(Landroid/content/Context;)Landroid/view/LayoutInflater;

    .line 34
    .line 35
    .line 36
    move-result-object p4

    .line 37
    sget-object v0, Lwes;->x:[I

    .line 38
    .line 39
    invoke-virtual {p1, v0}, Landroid/content/Context;->obtainStyledAttributes([I)Landroid/content/res/TypedArray;

    .line 40
    .line 41
    .line 42
    move-result-object v0

    .line 43
    const/4 v2, 0x0

    .line 44
    const/4 v3, -0x1

    .line 45
    invoke-virtual {v0, v2, v3}, Landroid/content/res/TypedArray;->getResourceId(II)I

    .line 46
    .line 47
    .line 48
    move-result v4

    .line 49
    invoke-virtual {v0}, Landroid/content/res/TypedArray;->recycle()V

    .line 50
    .line 51
    .line 52
    if-eq v4, v3, :cond_0

    .line 53
    .line 54
    const v0, 0x7f0e05e1

    .line 55
    .line 56
    .line 57
    goto :goto_0

    .line 58
    :cond_0
    const v0, 0x7f0e0097

    .line 59
    .line 60
    .line 61
    :goto_0
    invoke-virtual {p4, v0, p2, v2}, Landroid/view/LayoutInflater;->inflate(ILandroid/view/ViewGroup;Z)Landroid/view/View;

    .line 62
    .line 63
    .line 64
    move-result-object p2

    .line 65
    check-cast p2, Lwer;

    .line 66
    .line 67
    iput-object p2, p0, Lwes;->j:Lwer;

    .line 68
    .line 69
    iput-object p0, p2, Lwer;->a:Lwes;

    .line 70
    .line 71
    iget p4, p2, Lwer;->d:F

    .line 72
    .line 73
    const/high16 v0, 0x3f800000    # 1.0f

    .line 74
    .line 75
    cmpl-float v0, p4, v0

    .line 76
    .line 77
    if-eqz v0, :cond_1

    .line 78
    .line 79
    move-object v0, p3

    .line 80
    check-cast v0, Lcom/google/android/material/snackbar/SnackbarContentLayout;

    .line 81
    .line 82
    iget-object v2, v0, Lcom/google/android/material/snackbar/SnackbarContentLayout;->b:Landroid/widget/Button;

    .line 83
    .line 84
    invoke-virtual {v2}, Landroid/widget/Button;->getCurrentTextColor()I

    .line 85
    .line 86
    .line 87
    move-result v2

    .line 88
    const v3, 0x7f0404e4

    .line 89
    .line 90
    .line 91
    invoke-static {p3, v3}, Lvxv;->e(Landroid/view/View;I)I

    .line 92
    .line 93
    .line 94
    move-result v3

    .line 95
    invoke-static {v3, v2, p4}, Lvxv;->i(IIF)I

    .line 96
    .line 97
    .line 98
    move-result p4

    .line 99
    iget-object v0, v0, Lcom/google/android/material/snackbar/SnackbarContentLayout;->b:Landroid/widget/Button;

    .line 100
    .line 101
    invoke-virtual {v0, p4}, Landroid/widget/Button;->setTextColor(I)V

    .line 102
    .line 103
    .line 104
    :cond_1
    iget p4, p2, Lwer;->e:I

    .line 105
    .line 106
    move-object v0, p3

    .line 107
    check-cast v0, Lcom/google/android/material/snackbar/SnackbarContentLayout;

    .line 108
    .line 109
    iput p4, v0, Lcom/google/android/material/snackbar/SnackbarContentLayout;->d:I

    .line 110
    .line 111
    invoke-virtual {p2, p3}, Lwer;->addView(Landroid/view/View;)V

    .line 112
    .line 113
    .line 114
    invoke-virtual {p2, v1}, Lwer;->setAccessibilityLiveRegion(I)V

    .line 115
    .line 116
    .line 117
    invoke-virtual {p2, v1}, Lwer;->setImportantForAccessibility(I)V

    .line 118
    .line 119
    .line 120
    invoke-virtual {p2, v1}, Lwer;->setFitsSystemWindows(Z)V

    .line 121
    .line 122
    .line 123
    new-instance p3, Lvyx;

    .line 124
    .line 125
    const/4 p4, 0x2

    .line 126
    invoke-direct {p3, p0, p4}, Lvyx;-><init>(Lwes;I)V

    .line 127
    .line 128
    .line 129
    sget-object p4, Lboz;->a:[I

    .line 130
    .line 131
    invoke-static {p2, p3}, Lbop;->c(Landroid/view/View;Lbnw;)V

    .line 132
    .line 133
    .line 134
    new-instance p3, Lwen;

    .line 135
    .line 136
    invoke-direct {p3, p0}, Lwen;-><init>(Lwes;)V

    .line 137
    .line 138
    .line 139
    invoke-static {p2, p3}, Lboz;->q(Landroid/view/View;Lbnb;)V

    .line 140
    .line 141
    .line 142
    const-string p2, "accessibility"

    .line 143
    .line 144
    invoke-virtual {p1, p2}, Landroid/content/Context;->getSystemService(Ljava/lang/String;)Ljava/lang/Object;

    .line 145
    .line 146
    .line 147
    move-result-object p2

    .line 148
    check-cast p2, Landroid/view/accessibility/AccessibilityManager;

    .line 149
    .line 150
    iput-object p2, p0, Lwes;->A:Landroid/view/accessibility/AccessibilityManager;

    .line 151
    .line 152
    const/16 p2, 0xfa

    .line 153
    .line 154
    const p3, 0x7f040830

    .line 155
    .line 156
    .line 157
    invoke-static {p1, p3, p2}, Lwcs;->o(Landroid/content/Context;II)I

    .line 158
    .line 159
    .line 160
    move-result p2

    .line 161
    iput p2, p0, Lwes;->e:I

    .line 162
    .line 163
    const/16 p2, 0x96

    .line 164
    .line 165
    invoke-static {p1, p3, p2}, Lwcs;->o(Landroid/content/Context;II)I

    .line 166
    .line 167
    .line 168
    move-result p2

    .line 169
    iput p2, p0, Lwes;->c:I

    .line 170
    .line 171
    const p2, 0x7f040833

    .line 172
    .line 173
    .line 174
    const/16 p3, 0x4b

    .line 175
    .line 176
    invoke-static {p1, p2, p3}, Lwcs;->o(Landroid/content/Context;II)I

    .line 177
    .line 178
    .line 179
    move-result p2

    .line 180
    iput p2, p0, Lwes;->d:I

    .line 181
    .line 182
    sget-object p2, Lwes;->v:Landroid/animation/TimeInterpolator;

    .line 183
    .line 184
    const p3, 0x7f040840

    .line 185
    .line 186
    .line 187
    invoke-static {p1, p3, p2}, Lvzc;->c(Landroid/content/Context;ILandroid/animation/TimeInterpolator;)Landroid/animation/TimeInterpolator;

    .line 188
    .line 189
    .line 190
    move-result-object p2

    .line 191
    iput-object p2, p0, Lwes;->y:Landroid/animation/TimeInterpolator;

    .line 192
    .line 193
    sget-object p2, Lwes;->w:Landroid/animation/TimeInterpolator;

    .line 194
    .line 195
    invoke-static {p1, p3, p2}, Lvzc;->c(Landroid/content/Context;ILandroid/animation/TimeInterpolator;)Landroid/animation/TimeInterpolator;

    .line 196
    .line 197
    .line 198
    move-result-object p2

    .line 199
    iput-object p2, p0, Lwes;->g:Landroid/animation/TimeInterpolator;

    .line 200
    .line 201
    sget-object p2, Lwes;->u:Landroid/animation/TimeInterpolator;

    .line 202
    .line 203
    invoke-static {p1, p3, p2}, Lvzc;->c(Landroid/content/Context;ILandroid/animation/TimeInterpolator;)Landroid/animation/TimeInterpolator;

    .line 204
    .line 205
    .line 206
    move-result-object p1

    .line 207
    iput-object p1, p0, Lwes;->f:Landroid/animation/TimeInterpolator;

    .line 208
    .line 209
    return-void

    .line 210
    :cond_2
    new-instance p0, Ljava/lang/IllegalArgumentException;

    .line 211
    .line 212
    const-string p1, "Transient bottom bar must have non-null callback"

    .line 213
    .line 214
    invoke-direct {p0, p1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 215
    .line 216
    .line 217
    throw p0

    .line 218
    :cond_3
    new-instance p0, Ljava/lang/IllegalArgumentException;

    .line 219
    .line 220
    const-string p1, "Transient bottom bar must have non-null content"

    .line 221
    .line 222
    invoke-direct {p0, p1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 223
    .line 224
    .line 225
    throw p0
.end method


# virtual methods
.method public a()I
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    throw p0
.end method

.method public final b()I
    .locals 2

    .line 1
    iget-object p0, p0, Lwes;->j:Lwer;

    .line 2
    .line 3
    invoke-virtual {p0}, Lwer;->getHeight()I

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    invoke-virtual {p0}, Lwer;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    instance-of v1, p0, Landroid/view/ViewGroup$MarginLayoutParams;

    .line 12
    .line 13
    if-eqz v1, :cond_0

    .line 14
    .line 15
    check-cast p0, Landroid/view/ViewGroup$MarginLayoutParams;

    .line 16
    .line 17
    iget p0, p0, Landroid/view/ViewGroup$MarginLayoutParams;->bottomMargin:I

    .line 18
    .line 19
    add-int/2addr v0, p0

    .line 20
    :cond_0
    return v0
.end method

.method public final varargs c([F)Landroid/animation/ValueAnimator;
    .locals 2

    .line 1
    invoke-static {p1}, Landroid/animation/ValueAnimator;->ofFloat([F)Landroid/animation/ValueAnimator;

    .line 2
    .line 3
    .line 4
    move-result-object p1

    .line 5
    iget-object v0, p0, Lwes;->y:Landroid/animation/TimeInterpolator;

    .line 6
    .line 7
    invoke-virtual {p1, v0}, Landroid/animation/ValueAnimator;->setInterpolator(Landroid/animation/TimeInterpolator;)V

    .line 8
    .line 9
    .line 10
    new-instance v0, Lvvj;

    .line 11
    .line 12
    const/4 v1, 0x2

    .line 13
    invoke-direct {v0, p0, v1}, Lvvj;-><init>(Lwes;I)V

    .line 14
    .line 15
    .line 16
    invoke-virtual {p1, v0}, Landroid/animation/ValueAnimator;->addUpdateListener(Landroid/animation/ValueAnimator$AnimatorUpdateListener;)V

    .line 17
    .line 18
    .line 19
    return-object p1
.end method

.method public final d(I)V
    .locals 3

    .line 1
    invoke-static {}, Lwex;->a()Lwex;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    iget-object v1, v0, Lwex;->a:Ljava/lang/Object;

    .line 6
    .line 7
    iget-object p0, p0, Lwes;->t:Lacjv;

    .line 8
    .line 9
    monitor-enter v1

    .line 10
    :try_start_0
    invoke-virtual {v0, p0}, Lwex;->g(Lacjv;)Z

    .line 11
    .line 12
    .line 13
    move-result v2

    .line 14
    if-eqz v2, :cond_0

    .line 15
    .line 16
    iget-object p0, v0, Lwex;->c:Ljava/lang/Object;

    .line 17
    .line 18
    check-cast p0, Lwew;

    .line 19
    .line 20
    invoke-virtual {v0, p0, p1}, Lwex;->d(Lwew;I)Z

    .line 21
    .line 22
    .line 23
    goto :goto_0

    .line 24
    :cond_0
    invoke-virtual {v0, p0}, Lwex;->h(Lacjv;)Z

    .line 25
    .line 26
    .line 27
    move-result p0

    .line 28
    if-eqz p0, :cond_1

    .line 29
    .line 30
    iget-object p0, v0, Lwex;->d:Ljava/lang/Object;

    .line 31
    .line 32
    check-cast p0, Lwew;

    .line 33
    .line 34
    invoke-virtual {v0, p0, p1}, Lwex;->d(Lwew;I)Z

    .line 35
    .line 36
    .line 37
    :cond_1
    :goto_0
    monitor-exit v1

    .line 38
    return-void

    .line 39
    :goto_1
    monitor-exit v1
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 40
    throw p0

    .line 41
    :catchall_0
    move-exception p0

    .line 42
    goto :goto_1
.end method

.method final e()V
    .locals 2

    .line 1
    invoke-static {}, Lwex;->a()Lwex;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    iget-object v1, v0, Lwex;->a:Ljava/lang/Object;

    .line 6
    .line 7
    iget-object p0, p0, Lwes;->t:Lacjv;

    .line 8
    .line 9
    monitor-enter v1

    .line 10
    :try_start_0
    invoke-virtual {v0, p0}, Lwex;->g(Lacjv;)Z

    .line 11
    .line 12
    .line 13
    move-result p0

    .line 14
    if-eqz p0, :cond_0

    .line 15
    .line 16
    iget-object p0, v0, Lwex;->c:Ljava/lang/Object;

    .line 17
    .line 18
    check-cast p0, Lwew;

    .line 19
    .line 20
    invoke-virtual {v0, p0}, Lwex;->b(Lwew;)V

    .line 21
    .line 22
    .line 23
    :cond_0
    monitor-exit v1

    .line 24
    return-void

    .line 25
    :goto_0
    monitor-exit v1
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 26
    throw p0

    .line 27
    :catchall_0
    move-exception p0

    .line 28
    goto :goto_0
.end method

.method public final f()V
    .locals 4

    .line 1
    invoke-static {}, Lwex;->a()Lwex;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    iget-object v1, v0, Lwex;->a:Ljava/lang/Object;

    .line 6
    .line 7
    invoke-virtual {p0}, Lwes;->a()I

    .line 8
    .line 9
    .line 10
    move-result v2

    .line 11
    iget-object p0, p0, Lwes;->t:Lacjv;

    .line 12
    .line 13
    monitor-enter v1

    .line 14
    :try_start_0
    invoke-virtual {v0, p0}, Lwex;->g(Lacjv;)Z

    .line 15
    .line 16
    .line 17
    move-result v3

    .line 18
    if-eqz v3, :cond_0

    .line 19
    .line 20
    iget-object p0, v0, Lwex;->c:Ljava/lang/Object;

    .line 21
    .line 22
    move-object v3, p0

    .line 23
    check-cast v3, Lwew;

    .line 24
    .line 25
    iput v2, v3, Lwew;->a:I

    .line 26
    .line 27
    iget-object v2, v0, Lwex;->b:Ljava/lang/Object;

    .line 28
    .line 29
    check-cast v2, Landroid/os/Handler;

    .line 30
    .line 31
    invoke-virtual {v2, p0}, Landroid/os/Handler;->removeCallbacksAndMessages(Ljava/lang/Object;)V

    .line 32
    .line 33
    .line 34
    iget-object p0, v0, Lwex;->c:Ljava/lang/Object;

    .line 35
    .line 36
    check-cast p0, Lwew;

    .line 37
    .line 38
    invoke-virtual {v0, p0}, Lwex;->b(Lwew;)V

    .line 39
    .line 40
    .line 41
    monitor-exit v1

    .line 42
    goto :goto_1

    .line 43
    :cond_0
    invoke-virtual {v0, p0}, Lwex;->h(Lacjv;)Z

    .line 44
    .line 45
    .line 46
    move-result v3

    .line 47
    if-eqz v3, :cond_1

    .line 48
    .line 49
    iget-object p0, v0, Lwex;->d:Ljava/lang/Object;

    .line 50
    .line 51
    check-cast p0, Lwew;

    .line 52
    .line 53
    iput v2, p0, Lwew;->a:I

    .line 54
    .line 55
    goto :goto_0

    .line 56
    :cond_1
    new-instance v3, Lwew;

    .line 57
    .line 58
    invoke-direct {v3, v2, p0}, Lwew;-><init>(ILacjv;)V

    .line 59
    .line 60
    .line 61
    iput-object v3, v0, Lwex;->d:Ljava/lang/Object;

    .line 62
    .line 63
    :goto_0
    iget-object p0, v0, Lwex;->c:Ljava/lang/Object;

    .line 64
    .line 65
    if-eqz p0, :cond_2

    .line 66
    .line 67
    check-cast p0, Lwew;

    .line 68
    .line 69
    const/4 v2, 0x4

    .line 70
    invoke-virtual {v0, p0, v2}, Lwex;->d(Lwew;I)Z

    .line 71
    .line 72
    .line 73
    move-result p0

    .line 74
    if-eqz p0, :cond_2

    .line 75
    .line 76
    monitor-exit v1

    .line 77
    goto :goto_1

    .line 78
    :cond_2
    const/4 p0, 0x0

    .line 79
    iput-object p0, v0, Lwex;->c:Ljava/lang/Object;

    .line 80
    .line 81
    invoke-virtual {v0}, Lwex;->c()V

    .line 82
    .line 83
    .line 84
    monitor-exit v1

    .line 85
    :goto_1
    return-void

    .line 86
    :goto_2
    monitor-exit v1
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 87
    throw p0

    .line 88
    :catchall_0
    move-exception p0

    .line 89
    goto :goto_2
.end method

.method public final g()V
    .locals 4

    .line 1
    invoke-virtual {p0}, Lwes;->i()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    iget-object v1, p0, Lwes;->j:Lwer;

    .line 6
    .line 7
    if-eqz v0, :cond_0

    .line 8
    .line 9
    new-instance v0, Lweo;

    .line 10
    .line 11
    const/4 v2, 0x2

    .line 12
    const/4 v3, 0x0

    .line 13
    invoke-direct {v0, p0, v2, v3}, Lweo;-><init>(Lwes;I[C)V

    .line 14
    .line 15
    .line 16
    invoke-virtual {v1, v0}, Lwer;->post(Ljava/lang/Runnable;)Z

    .line 17
    .line 18
    .line 19
    goto :goto_0

    .line 20
    :cond_0
    invoke-virtual {v1}, Lwer;->getParent()Landroid/view/ViewParent;

    .line 21
    .line 22
    .line 23
    move-result-object v0

    .line 24
    if-eqz v0, :cond_1

    .line 25
    .line 26
    const/4 v0, 0x0

    .line 27
    invoke-virtual {v1, v0}, Lwer;->setVisibility(I)V

    .line 28
    .line 29
    .line 30
    :cond_1
    invoke-virtual {p0}, Lwes;->e()V

    .line 31
    .line 32
    .line 33
    :goto_0
    return-void
.end method

.method public final h()V
    .locals 7

    .line 1
    iget-object v0, p0, Lwes;->j:Lwer;

    .line 2
    .line 3
    invoke-virtual {v0}, Lwer;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 4
    .line 5
    .line 6
    move-result-object v1

    .line 7
    instance-of v2, v1, Landroid/view/ViewGroup$MarginLayoutParams;

    .line 8
    .line 9
    if-nez v2, :cond_0

    .line 10
    .line 11
    sget-object p0, Lwes;->b:Ljava/lang/String;

    .line 12
    .line 13
    const-string v0, "Unable to update margins because layout params are not MarginLayoutParams"

    .line 14
    .line 15
    invoke-static {p0, v0}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I

    .line 16
    .line 17
    .line 18
    goto :goto_1

    .line 19
    :cond_0
    iget-object v2, v0, Lwer;->f:Landroid/graphics/Rect;

    .line 20
    .line 21
    if-nez v2, :cond_1

    .line 22
    .line 23
    sget-object p0, Lwes;->b:Ljava/lang/String;

    .line 24
    .line 25
    const-string v0, "Unable to update margins because original view margins are not set"

    .line 26
    .line 27
    invoke-static {p0, v0}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I

    .line 28
    .line 29
    .line 30
    goto :goto_1

    .line 31
    :cond_1
    invoke-virtual {v0}, Lwer;->getParent()Landroid/view/ViewParent;

    .line 32
    .line 33
    .line 34
    move-result-object v2

    .line 35
    if-eqz v2, :cond_3

    .line 36
    .line 37
    iget v2, p0, Lwes;->l:I

    .line 38
    .line 39
    check-cast v1, Landroid/view/ViewGroup$MarginLayoutParams;

    .line 40
    .line 41
    iget-object v3, v0, Lwer;->f:Landroid/graphics/Rect;

    .line 42
    .line 43
    iget v3, v3, Landroid/graphics/Rect;->bottom:I

    .line 44
    .line 45
    add-int/2addr v3, v2

    .line 46
    iget-object v2, v0, Lwer;->f:Landroid/graphics/Rect;

    .line 47
    .line 48
    iget v2, v2, Landroid/graphics/Rect;->left:I

    .line 49
    .line 50
    iget v4, p0, Lwes;->m:I

    .line 51
    .line 52
    add-int/2addr v2, v4

    .line 53
    iget-object v4, v0, Lwer;->f:Landroid/graphics/Rect;

    .line 54
    .line 55
    iget v4, v4, Landroid/graphics/Rect;->right:I

    .line 56
    .line 57
    iget v5, p0, Lwes;->n:I

    .line 58
    .line 59
    add-int/2addr v4, v5

    .line 60
    iget-object v5, v0, Lwer;->f:Landroid/graphics/Rect;

    .line 61
    .line 62
    iget v5, v5, Landroid/graphics/Rect;->top:I

    .line 63
    .line 64
    iget v6, v1, Landroid/view/ViewGroup$MarginLayoutParams;->bottomMargin:I

    .line 65
    .line 66
    if-ne v6, v3, :cond_2

    .line 67
    .line 68
    iget v6, v1, Landroid/view/ViewGroup$MarginLayoutParams;->leftMargin:I

    .line 69
    .line 70
    if-ne v6, v2, :cond_2

    .line 71
    .line 72
    iget v6, v1, Landroid/view/ViewGroup$MarginLayoutParams;->rightMargin:I

    .line 73
    .line 74
    if-ne v6, v4, :cond_2

    .line 75
    .line 76
    iget v6, v1, Landroid/view/ViewGroup$MarginLayoutParams;->topMargin:I

    .line 77
    .line 78
    if-ne v6, v5, :cond_2

    .line 79
    .line 80
    iget v1, p0, Lwes;->q:I

    .line 81
    .line 82
    iget v2, p0, Lwes;->p:I

    .line 83
    .line 84
    if-eq v1, v2, :cond_3

    .line 85
    .line 86
    goto :goto_0

    .line 87
    :cond_2
    iput v3, v1, Landroid/view/ViewGroup$MarginLayoutParams;->bottomMargin:I

    .line 88
    .line 89
    iput v2, v1, Landroid/view/ViewGroup$MarginLayoutParams;->leftMargin:I

    .line 90
    .line 91
    iput v4, v1, Landroid/view/ViewGroup$MarginLayoutParams;->rightMargin:I

    .line 92
    .line 93
    iput v5, v1, Landroid/view/ViewGroup$MarginLayoutParams;->topMargin:I

    .line 94
    .line 95
    invoke-virtual {v0}, Lwer;->requestLayout()V

    .line 96
    .line 97
    .line 98
    :goto_0
    sget v1, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 99
    .line 100
    const/16 v2, 0x1d

    .line 101
    .line 102
    if-lt v1, v2, :cond_3

    .line 103
    .line 104
    iget v1, p0, Lwes;->p:I

    .line 105
    .line 106
    if-lez v1, :cond_3

    .line 107
    .line 108
    invoke-virtual {v0}, Lwer;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 109
    .line 110
    .line 111
    move-result-object v1

    .line 112
    instance-of v2, v1, Lbjn;

    .line 113
    .line 114
    if-eqz v2, :cond_3

    .line 115
    .line 116
    check-cast v1, Lbjn;

    .line 117
    .line 118
    iget-object v1, v1, Lbjn;->a:Lbjl;

    .line 119
    .line 120
    instance-of v1, v1, Lcom/google/android/material/behavior/SwipeDismissBehavior;

    .line 121
    .line 122
    if-eqz v1, :cond_3

    .line 123
    .line 124
    iget-object p0, p0, Lwes;->z:Ljava/lang/Runnable;

    .line 125
    .line 126
    invoke-virtual {v0, p0}, Lwer;->removeCallbacks(Ljava/lang/Runnable;)Z

    .line 127
    .line 128
    .line 129
    invoke-virtual {v0, p0}, Lwer;->post(Ljava/lang/Runnable;)Z

    .line 130
    .line 131
    .line 132
    :cond_3
    :goto_1
    return-void
.end method

.method final i()Z
    .locals 1

    .line 1
    iget-object p0, p0, Lwes;->A:Landroid/view/accessibility/AccessibilityManager;

    .line 2
    .line 3
    const/4 v0, 0x1

    .line 4
    if-eqz p0, :cond_1

    .line 5
    .line 6
    invoke-virtual {p0, v0}, Landroid/view/accessibility/AccessibilityManager;->getEnabledAccessibilityServiceList(I)Ljava/util/List;

    .line 7
    .line 8
    .line 9
    move-result-object p0

    .line 10
    if-eqz p0, :cond_0

    .line 11
    .line 12
    invoke-interface {p0}, Ljava/util/List;->isEmpty()Z

    .line 13
    .line 14
    .line 15
    move-result p0

    .line 16
    if-nez p0, :cond_1

    .line 17
    .line 18
    :cond_0
    const/4 v0, 0x0

    .line 19
    :cond_1
    return v0
.end method

.method final j()V
    .locals 3

    .line 1
    invoke-static {}, Lwex;->a()Lwex;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    iget-object v1, v0, Lwex;->a:Ljava/lang/Object;

    .line 6
    .line 7
    iget-object v2, p0, Lwes;->t:Lacjv;

    .line 8
    .line 9
    monitor-enter v1

    .line 10
    :try_start_0
    invoke-virtual {v0, v2}, Lwex;->g(Lacjv;)Z

    .line 11
    .line 12
    .line 13
    move-result v2

    .line 14
    if-eqz v2, :cond_0

    .line 15
    .line 16
    const/4 v2, 0x0

    .line 17
    iput-object v2, v0, Lwex;->c:Ljava/lang/Object;

    .line 18
    .line 19
    iget-object v2, v0, Lwex;->d:Ljava/lang/Object;

    .line 20
    .line 21
    if-eqz v2, :cond_0

    .line 22
    .line 23
    invoke-virtual {v0}, Lwex;->c()V

    .line 24
    .line 25
    .line 26
    :cond_0
    monitor-exit v1
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 27
    iget-object p0, p0, Lwes;->j:Lwer;

    .line 28
    .line 29
    invoke-virtual {p0}, Lwer;->getParent()Landroid/view/ViewParent;

    .line 30
    .line 31
    .line 32
    move-result-object v0

    .line 33
    instance-of v1, v0, Landroid/view/ViewGroup;

    .line 34
    .line 35
    if-eqz v1, :cond_1

    .line 36
    .line 37
    check-cast v0, Landroid/view/ViewGroup;

    .line 38
    .line 39
    invoke-virtual {v0, p0}, Landroid/view/ViewGroup;->removeView(Landroid/view/View;)V

    .line 40
    .line 41
    .line 42
    :cond_1
    return-void

    .line 43
    :goto_0
    :try_start_1
    monitor-exit v1
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 44
    throw p0

    .line 45
    :catchall_0
    move-exception p0

    .line 46
    goto :goto_0
.end method
