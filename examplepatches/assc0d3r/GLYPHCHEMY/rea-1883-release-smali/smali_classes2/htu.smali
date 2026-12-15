.class public final Lhtu;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public final a:Lhtt;

.field public final b:Landroid/view/View;

.field public final c:Landroid/support/v7/widget/RecyclerView;

.field public final d:Lhrk;

.field public e:Lhsm;

.field public f:Z

.field private final g:Landroid/view/View;

.field private final h:Z

.field private i:Lhqx;

.field private j:Landroid/animation/ObjectAnimator;

.field private k:Landroid/animation/ObjectAnimator;


# direct methods
.method public constructor <init>(Lhtt;Landroid/view/View;Landroid/support/v7/widget/RecyclerView;Landroid/view/View;Lhrk;Z)V
    .locals 1

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    sget-object v0, Lhsm;->a:Lhsm;

    .line 5
    .line 6
    iput-object v0, p0, Lhtu;->e:Lhsm;

    .line 7
    .line 8
    iput-object p1, p0, Lhtu;->a:Lhtt;

    .line 9
    .line 10
    iput-object p2, p0, Lhtu;->b:Landroid/view/View;

    .line 11
    .line 12
    iput-object p3, p0, Lhtu;->c:Landroid/support/v7/widget/RecyclerView;

    .line 13
    .line 14
    iput-object p4, p0, Lhtu;->g:Landroid/view/View;

    .line 15
    .line 16
    iput-object p5, p0, Lhtu;->d:Lhrk;

    .line 17
    .line 18
    iput-boolean p6, p0, Lhtu;->h:Z

    .line 19
    .line 20
    return-void
.end method


# virtual methods
.method public final a()V
    .locals 2

    .line 1
    iget-object v0, p0, Lhtu;->j:Landroid/animation/ObjectAnimator;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    if-eqz v0, :cond_0

    .line 5
    .line 6
    invoke-virtual {v0}, Landroid/animation/ObjectAnimator;->cancel()V

    .line 7
    .line 8
    .line 9
    iput-object v1, p0, Lhtu;->j:Landroid/animation/ObjectAnimator;

    .line 10
    .line 11
    :cond_0
    iget-object v0, p0, Lhtu;->k:Landroid/animation/ObjectAnimator;

    .line 12
    .line 13
    if-eqz v0, :cond_1

    .line 14
    .line 15
    invoke-virtual {v0}, Landroid/animation/ObjectAnimator;->cancel()V

    .line 16
    .line 17
    .line 18
    iput-object v1, p0, Lhtu;->k:Landroid/animation/ObjectAnimator;

    .line 19
    .line 20
    :cond_1
    return-void
.end method

.method public final b(Z)V
    .locals 10

    .line 1
    iget-object v0, p0, Lhtu;->b:Landroid/view/View;

    .line 2
    .line 3
    if-eqz v0, :cond_5

    .line 4
    .line 5
    invoke-virtual {v0}, Landroid/view/View;->getVisibility()I

    .line 6
    .line 7
    .line 8
    move-result v1

    .line 9
    if-nez v1, :cond_5

    .line 10
    .line 11
    invoke-virtual {p0}, Lhtu;->a()V

    .line 12
    .line 13
    .line 14
    const/4 v1, 0x0

    .line 15
    iput-boolean v1, p0, Lhtu;->f:Z

    .line 16
    .line 17
    iget-boolean v2, p0, Lhtu;->h:Z

    .line 18
    .line 19
    const/high16 v3, 0x3f000000    # 0.5f

    .line 20
    .line 21
    if-eqz v2, :cond_0

    .line 22
    .line 23
    iget-object v2, p0, Lhtu;->e:Lhsm;

    .line 24
    .line 25
    sget-object v4, Lhsm;->e:Lhsm;

    .line 26
    .line 27
    if-eq v2, v4, :cond_0

    .line 28
    .line 29
    const/high16 v3, 0x3f800000    # 1.0f

    .line 30
    .line 31
    :cond_0
    const/4 v2, 0x1

    .line 32
    const/4 v4, 0x0

    .line 33
    if-nez p1, :cond_1

    .line 34
    .line 35
    invoke-virtual {v0, v4}, Landroid/view/View;->setTranslationY(F)V

    .line 36
    .line 37
    .line 38
    invoke-virtual {v0, v3}, Landroid/view/View;->setAlpha(F)V

    .line 39
    .line 40
    .line 41
    invoke-virtual {v0, v2}, Landroid/view/View;->setClickable(Z)V

    .line 42
    .line 43
    .line 44
    return-void

    .line 45
    :cond_1
    move-object p1, v0

    .line 46
    check-cast p1, Landroid/view/ViewGroup;

    .line 47
    .line 48
    invoke-virtual {p1, v1}, Landroid/view/ViewGroup;->getChildAt(I)Landroid/view/View;

    .line 49
    .line 50
    .line 51
    move-result-object p1

    .line 52
    new-instance v5, Lhqx;

    .line 53
    .line 54
    invoke-direct {v5, p1}, Lhqx;-><init>(Landroid/view/View;)V

    .line 55
    .line 56
    .line 57
    iput-object v5, p0, Lhtu;->i:Lhqx;

    .line 58
    .line 59
    invoke-virtual {v5, v1}, Lhqx;->a(Z)V

    .line 60
    .line 61
    .line 62
    invoke-virtual {v0}, Landroid/view/View;->getContext()Landroid/content/Context;

    .line 63
    .line 64
    .line 65
    move-result-object v5

    .line 66
    invoke-virtual {v5}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 67
    .line 68
    .line 69
    move-result-object v5

    .line 70
    invoke-virtual {v5}, Landroid/content/res/Resources;->getDisplayMetrics()Landroid/util/DisplayMetrics;

    .line 71
    .line 72
    .line 73
    move-result-object v5

    .line 74
    iget v5, v5, Landroid/util/DisplayMetrics;->density:F

    .line 75
    .line 76
    instance-of v6, p1, Lcom/google/android/material/button/MaterialButton;

    .line 77
    .line 78
    if-eqz v6, :cond_2

    .line 79
    .line 80
    move-object v6, p1

    .line 81
    check-cast v6, Lcom/google/android/material/button/MaterialButton;

    .line 82
    .line 83
    invoke-static {v6, v1}, Lhqx;->b(Lcom/google/android/material/button/MaterialButton;I)V

    .line 84
    .line 85
    .line 86
    :cond_2
    invoke-virtual {v0, v1}, Landroid/view/View;->setClickable(Z)V

    .line 87
    .line 88
    .line 89
    iget-object v6, p0, Lhtu;->g:Landroid/view/View;

    .line 90
    .line 91
    const/4 v7, 0x2

    .line 92
    if-eqz v6, :cond_4

    .line 93
    .line 94
    invoke-virtual {v6}, Landroid/view/View;->getHeight()I

    .line 95
    .line 96
    .line 97
    move-result v6

    .line 98
    neg-int v6, v6

    .line 99
    const/high16 v8, 0x420c0000    # 35.0f

    .line 100
    .line 101
    mul-float/2addr v5, v8

    .line 102
    sget-object v8, Lhwk;->am:Lomh;

    .line 103
    .line 104
    invoke-interface {v8}, Lomh;->g()Ljava/lang/Object;

    .line 105
    .line 106
    .line 107
    move-result-object v8

    .line 108
    check-cast v8, Ljava/lang/Boolean;

    .line 109
    .line 110
    invoke-virtual {v8}, Ljava/lang/Boolean;->booleanValue()Z

    .line 111
    .line 112
    .line 113
    move-result v8

    .line 114
    int-to-float v6, v6

    .line 115
    add-float/2addr v6, v5

    .line 116
    if-nez v8, :cond_3

    .line 117
    .line 118
    invoke-virtual {v0}, Landroid/view/View;->getHeight()I

    .line 119
    .line 120
    .line 121
    move-result v5

    .line 122
    int-to-float v5, v5

    .line 123
    const/high16 v8, 0x3fc00000    # 1.5f

    .line 124
    .line 125
    mul-float/2addr v5, v8

    .line 126
    add-float/2addr v6, v5

    .line 127
    :cond_3
    invoke-virtual {v0, v6}, Landroid/view/View;->setTranslationY(F)V

    .line 128
    .line 129
    .line 130
    new-array v5, v7, [F

    .line 131
    .line 132
    aput v6, v5, v1

    .line 133
    .line 134
    aput v4, v5, v2

    .line 135
    .line 136
    const-string v6, "translationY"

    .line 137
    .line 138
    invoke-static {v0, v6, v5}, Landroid/animation/ObjectAnimator;->ofFloat(Ljava/lang/Object;Ljava/lang/String;[F)Landroid/animation/ObjectAnimator;

    .line 139
    .line 140
    .line 141
    move-result-object v5

    .line 142
    iput-object v5, p0, Lhtu;->j:Landroid/animation/ObjectAnimator;

    .line 143
    .line 144
    const-wide/16 v8, 0x5dc

    .line 145
    .line 146
    invoke-virtual {v5, v8, v9}, Landroid/animation/ObjectAnimator;->setDuration(J)Landroid/animation/ObjectAnimator;

    .line 147
    .line 148
    .line 149
    iget-object v5, p0, Lhtu;->j:Landroid/animation/ObjectAnimator;

    .line 150
    .line 151
    sget-object v6, Lhqs;->a:Landroid/animation/TimeInterpolator;

    .line 152
    .line 153
    invoke-virtual {v5, v6}, Landroid/animation/ObjectAnimator;->setInterpolator(Landroid/animation/TimeInterpolator;)V

    .line 154
    .line 155
    .line 156
    iget-object v5, p0, Lhtu;->j:Landroid/animation/ObjectAnimator;

    .line 157
    .line 158
    invoke-virtual {v5}, Landroid/animation/ObjectAnimator;->start()V

    .line 159
    .line 160
    .line 161
    :cond_4
    invoke-virtual {v0, v4}, Landroid/view/View;->setAlpha(F)V

    .line 162
    .line 163
    .line 164
    new-array v5, v7, [F

    .line 165
    .line 166
    aput v4, v5, v1

    .line 167
    .line 168
    aput v3, v5, v2

    .line 169
    .line 170
    const-string v1, "alpha"

    .line 171
    .line 172
    invoke-static {v0, v1, v5}, Landroid/animation/ObjectAnimator;->ofFloat(Ljava/lang/Object;Ljava/lang/String;[F)Landroid/animation/ObjectAnimator;

    .line 173
    .line 174
    .line 175
    move-result-object v0

    .line 176
    iput-object v0, p0, Lhtu;->k:Landroid/animation/ObjectAnimator;

    .line 177
    .line 178
    const-wide/16 v1, 0xa6

    .line 179
    .line 180
    invoke-virtual {v0, v1, v2}, Landroid/animation/ObjectAnimator;->setDuration(J)Landroid/animation/ObjectAnimator;

    .line 181
    .line 182
    .line 183
    iget-object v0, p0, Lhtu;->k:Landroid/animation/ObjectAnimator;

    .line 184
    .line 185
    invoke-virtual {v0}, Landroid/animation/ObjectAnimator;->start()V

    .line 186
    .line 187
    .line 188
    new-instance v0, Lhrc;

    .line 189
    .line 190
    const/16 v1, 0xd

    .line 191
    .line 192
    invoke-direct {v0, p0, v1}, Lhrc;-><init>(Ljava/lang/Object;I)V

    .line 193
    .line 194
    .line 195
    const-wide/16 v1, 0x6a4

    .line 196
    .line 197
    invoke-virtual {p1, v0, v1, v2}, Landroid/view/View;->postDelayed(Ljava/lang/Runnable;J)Z

    .line 198
    .line 199
    .line 200
    :cond_5
    return-void
.end method

.method final c()V
    .locals 1

    .line 1
    iget-boolean v0, p0, Lhtu;->f:Z

    .line 2
    .line 3
    if-eqz v0, :cond_1

    .line 4
    .line 5
    iget-object v0, p0, Lhtu;->a:Lhtt;

    .line 6
    .line 7
    if-eqz v0, :cond_0

    .line 8
    .line 9
    invoke-virtual {v0}, Lhtt;->W()Z

    .line 10
    .line 11
    .line 12
    move-result v0

    .line 13
    if-nez v0, :cond_1

    .line 14
    .line 15
    :cond_0
    invoke-virtual {p0}, Lhtu;->d()V

    .line 16
    .line 17
    .line 18
    :cond_1
    return-void
.end method

.method public final d()V
    .locals 2

    .line 1
    iget-object p0, p0, Lhtu;->b:Landroid/view/View;

    .line 2
    .line 3
    instance-of v0, p0, Landroid/view/ViewGroup;

    .line 4
    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    move-object v0, p0

    .line 8
    check-cast v0, Landroid/view/ViewGroup;

    .line 9
    .line 10
    invoke-virtual {v0}, Landroid/view/ViewGroup;->getChildCount()I

    .line 11
    .line 12
    .line 13
    move-result v1

    .line 14
    if-lez v1, :cond_0

    .line 15
    .line 16
    const/4 v1, 0x0

    .line 17
    invoke-virtual {v0, v1}, Landroid/view/ViewGroup;->getChildAt(I)Landroid/view/View;

    .line 18
    .line 19
    .line 20
    move-result-object v0

    .line 21
    instance-of v1, v0, Lcom/google/android/material/button/MaterialButton;

    .line 22
    .line 23
    if-eqz v1, :cond_0

    .line 24
    .line 25
    check-cast v0, Lcom/google/android/material/button/MaterialButton;

    .line 26
    .line 27
    const/16 v1, 0xff

    .line 28
    .line 29
    invoke-static {v0, v1}, Lhqx;->b(Lcom/google/android/material/button/MaterialButton;I)V

    .line 30
    .line 31
    .line 32
    const/4 v0, 0x1

    .line 33
    invoke-virtual {p0, v0}, Landroid/view/View;->setClickable(Z)V

    .line 34
    .line 35
    .line 36
    :cond_0
    return-void
.end method
