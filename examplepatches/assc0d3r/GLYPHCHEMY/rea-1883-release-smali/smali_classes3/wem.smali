.class final Lwem;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Landroid/os/Handler$Callback;


# virtual methods
.method public final handleMessage(Landroid/os/Message;)Z
    .locals 6

    .line 1
    iget p0, p1, Landroid/os/Message;->what:I

    .line 2
    .line 3
    const/4 v0, 0x0

    .line 4
    const/4 v1, 0x1

    .line 5
    if-eqz p0, :cond_2

    .line 6
    .line 7
    if-ne p0, v1, :cond_6

    .line 8
    .line 9
    iget-object p0, p1, Landroid/os/Message;->obj:Ljava/lang/Object;

    .line 10
    .line 11
    check-cast p0, Lwes;

    .line 12
    .line 13
    iget p1, p1, Landroid/os/Message;->arg1:I

    .line 14
    .line 15
    invoke-virtual {p0}, Lwes;->i()Z

    .line 16
    .line 17
    .line 18
    move-result p1

    .line 19
    if-eqz p1, :cond_1

    .line 20
    .line 21
    iget-object p1, p0, Lwes;->j:Lwer;

    .line 22
    .line 23
    invoke-virtual {p1}, Lwer;->getVisibility()I

    .line 24
    .line 25
    .line 26
    move-result v2

    .line 27
    if-nez v2, :cond_1

    .line 28
    .line 29
    iget p1, p1, Lwer;->c:I

    .line 30
    .line 31
    if-ne p1, v1, :cond_0

    .line 32
    .line 33
    const/4 p1, 0x2

    .line 34
    new-array p1, p1, [F

    .line 35
    .line 36
    fill-array-data p1, :array_0

    .line 37
    .line 38
    .line 39
    invoke-virtual {p0, p1}, Lwes;->c([F)Landroid/animation/ValueAnimator;

    .line 40
    .line 41
    .line 42
    move-result-object p1

    .line 43
    iget v0, p0, Lwes;->d:I

    .line 44
    .line 45
    int-to-long v2, v0

    .line 46
    invoke-virtual {p1, v2, v3}, Landroid/animation/ValueAnimator;->setDuration(J)Landroid/animation/ValueAnimator;

    .line 47
    .line 48
    .line 49
    new-instance v0, Lwej;

    .line 50
    .line 51
    invoke-direct {v0, p0}, Lwej;-><init>(Lwes;)V

    .line 52
    .line 53
    .line 54
    invoke-virtual {p1, v0}, Landroid/animation/ValueAnimator;->addListener(Landroid/animation/Animator$AnimatorListener;)V

    .line 55
    .line 56
    .line 57
    invoke-virtual {p1}, Landroid/animation/ValueAnimator;->start()V

    .line 58
    .line 59
    .line 60
    goto/16 :goto_0

    .line 61
    .line 62
    :cond_0
    new-instance p1, Landroid/animation/ValueAnimator;

    .line 63
    .line 64
    invoke-direct {p1}, Landroid/animation/ValueAnimator;-><init>()V

    .line 65
    .line 66
    .line 67
    invoke-virtual {p0}, Lwes;->b()I

    .line 68
    .line 69
    .line 70
    move-result v2

    .line 71
    filled-new-array {v0, v2}, [I

    .line 72
    .line 73
    .line 74
    move-result-object v0

    .line 75
    invoke-virtual {p1, v0}, Landroid/animation/ValueAnimator;->setIntValues([I)V

    .line 76
    .line 77
    .line 78
    iget-object v0, p0, Lwes;->f:Landroid/animation/TimeInterpolator;

    .line 79
    .line 80
    invoke-virtual {p1, v0}, Landroid/animation/ValueAnimator;->setInterpolator(Landroid/animation/TimeInterpolator;)V

    .line 81
    .line 82
    .line 83
    iget v0, p0, Lwes;->e:I

    .line 84
    .line 85
    int-to-long v2, v0

    .line 86
    invoke-virtual {p1, v2, v3}, Landroid/animation/ValueAnimator;->setDuration(J)Landroid/animation/ValueAnimator;

    .line 87
    .line 88
    .line 89
    new-instance v0, Lwel;

    .line 90
    .line 91
    invoke-direct {v0, p0}, Lwel;-><init>(Lwes;)V

    .line 92
    .line 93
    .line 94
    invoke-virtual {p1, v0}, Landroid/animation/ValueAnimator;->addListener(Landroid/animation/Animator$AnimatorListener;)V

    .line 95
    .line 96
    .line 97
    new-instance v0, Lvvj;

    .line 98
    .line 99
    const/4 v2, 0x5

    .line 100
    const/4 v3, 0x0

    .line 101
    invoke-direct {v0, p0, v2, v3}, Lvvj;-><init>(Lwes;I[S)V

    .line 102
    .line 103
    .line 104
    invoke-virtual {p1, v0}, Landroid/animation/ValueAnimator;->addUpdateListener(Landroid/animation/ValueAnimator$AnimatorUpdateListener;)V

    .line 105
    .line 106
    .line 107
    invoke-virtual {p1}, Landroid/animation/ValueAnimator;->start()V

    .line 108
    .line 109
    .line 110
    goto :goto_0

    .line 111
    :cond_1
    invoke-virtual {p0}, Lwes;->j()V

    .line 112
    .line 113
    .line 114
    goto :goto_0

    .line 115
    :cond_2
    iget-object p0, p1, Landroid/os/Message;->obj:Ljava/lang/Object;

    .line 116
    .line 117
    check-cast p0, Lwes;

    .line 118
    .line 119
    iget-object p1, p0, Lwes;->j:Lwer;

    .line 120
    .line 121
    invoke-virtual {p1}, Lwer;->getParent()Landroid/view/ViewParent;

    .line 122
    .line 123
    .line 124
    move-result-object v2

    .line 125
    if-nez v2, :cond_4

    .line 126
    .line 127
    invoke-virtual {p1}, Lwer;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 128
    .line 129
    .line 130
    move-result-object v2

    .line 131
    instance-of v3, v2, Lbjn;

    .line 132
    .line 133
    if-eqz v3, :cond_3

    .line 134
    .line 135
    check-cast v2, Lbjn;

    .line 136
    .line 137
    new-instance v3, Lcom/google/android/material/snackbar/BaseTransientBottomBar$Behavior;

    .line 138
    .line 139
    invoke-direct {v3}, Lcom/google/android/material/snackbar/BaseTransientBottomBar$Behavior;-><init>()V

    .line 140
    .line 141
    .line 142
    iget-object v4, v3, Lcom/google/android/material/snackbar/BaseTransientBottomBar$Behavior;->g:Labql;

    .line 143
    .line 144
    iget-object v5, p0, Lwes;->t:Lacjv;

    .line 145
    .line 146
    iput-object v5, v4, Labql;->a:Ljava/lang/Object;

    .line 147
    .line 148
    new-instance v4, Lacjv;

    .line 149
    .line 150
    invoke-direct {v4, p0}, Lacjv;-><init>(Lwes;)V

    .line 151
    .line 152
    .line 153
    iput-object v4, v3, Lcom/google/android/material/behavior/SwipeDismissBehavior;->f:Lacjv;

    .line 154
    .line 155
    invoke-virtual {v2, v3}, Lbjn;->b(Lbjl;)V

    .line 156
    .line 157
    .line 158
    const/16 v3, 0x50

    .line 159
    .line 160
    iput v3, v2, Lbjn;->g:I

    .line 161
    .line 162
    :cond_3
    iget-object v2, p0, Lwes;->h:Landroid/view/ViewGroup;

    .line 163
    .line 164
    iput-boolean v1, p1, Lwer;->g:Z

    .line 165
    .line 166
    invoke-virtual {v2, p1}, Landroid/view/ViewGroup;->addView(Landroid/view/View;)V

    .line 167
    .line 168
    .line 169
    iput-boolean v0, p1, Lwer;->g:Z

    .line 170
    .line 171
    iput v0, p0, Lwes;->o:I

    .line 172
    .line 173
    invoke-virtual {p0}, Lwes;->h()V

    .line 174
    .line 175
    .line 176
    const/4 v0, 0x4

    .line 177
    invoke-virtual {p1, v0}, Lwer;->setVisibility(I)V

    .line 178
    .line 179
    .line 180
    :cond_4
    invoke-virtual {p1}, Lwer;->isLaidOut()Z

    .line 181
    .line 182
    .line 183
    move-result p1

    .line 184
    if-eqz p1, :cond_5

    .line 185
    .line 186
    invoke-virtual {p0}, Lwes;->g()V

    .line 187
    .line 188
    .line 189
    goto :goto_0

    .line 190
    :cond_5
    iput-boolean v1, p0, Lwes;->r:Z

    .line 191
    .line 192
    :goto_0
    move v0, v1

    .line 193
    :cond_6
    return v0

    .line 194
    nop

    .line 195
    :array_0
    .array-data 4
        0x3f800000    # 1.0f
        0x0
    .end array-data
.end method
