.class public final Lnag;
.super Lnaf;
.source "PG"


# instance fields
.field public final a:Lnao;

.field public b:Lj$/time/Instant;


# direct methods
.method public constructor <init>(Lmvd;Ljava/lang/Runnable;Ljava/lang/Runnable;Lj$/time/Duration;)V
    .locals 8

    .line 1
    invoke-direct {p0, p1}, Lnaf;-><init>(Lmvd;)V

    .line 2
    .line 3
    .line 4
    new-instance v0, Lnao;

    .line 5
    .line 6
    iget-object p1, p1, Lmvd;->b:Ljava/lang/String;

    .line 7
    .line 8
    new-instance v1, Llxj;

    .line 9
    .line 10
    const/16 v2, 0x11

    .line 11
    .line 12
    invoke-direct {v1, p0, p2, v2}, Llxj;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 13
    .line 14
    .line 15
    new-instance v2, Lkcu;

    .line 16
    .line 17
    const/16 v6, 0x13

    .line 18
    .line 19
    const/4 v7, 0x0

    .line 20
    move-object v3, p0

    .line 21
    move-object v5, p3

    .line 22
    move-object v4, p4

    .line 23
    invoke-direct/range {v2 .. v7}, Lkcu;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I[C)V

    .line 24
    .line 25
    .line 26
    invoke-direct {v0, p1, v1, v2}, Lnao;-><init>(Ljava/lang/String;Ljava/lang/Runnable;Ljava/lang/Runnable;)V

    .line 27
    .line 28
    .line 29
    iput-object v0, v3, Lnag;->a:Lnao;

    .line 30
    .line 31
    return-void
.end method


# virtual methods
.method protected final d()V
    .locals 2

    .line 1
    iget-object p0, p0, Lnag;->a:Lnao;

    .line 2
    .line 3
    iget-object v0, p0, Lnao;->c:Landroid/view/View;

    .line 4
    .line 5
    if-eqz v0, :cond_1

    .line 6
    .line 7
    iget-object v1, p0, Lnao;->a:Ljava/lang/String;

    .line 8
    .line 9
    invoke-virtual {p0, v0}, Lnao;->e(Landroid/view/View;)V

    .line 10
    .line 11
    .line 12
    const/4 v0, 0x0

    .line 13
    iput-object v0, p0, Lnao;->c:Landroid/view/View;

    .line 14
    .line 15
    iget-boolean v1, p0, Lnao;->l:Z

    .line 16
    .line 17
    if-eqz v1, :cond_1

    .line 18
    .line 19
    iget-object v1, p0, Lnao;->d:Ljava/lang/Runnable;

    .line 20
    .line 21
    if-eqz v1, :cond_0

    .line 22
    .line 23
    invoke-static {v1}, Lvmf;->f(Ljava/lang/Runnable;)V

    .line 24
    .line 25
    .line 26
    iput-object v0, p0, Lnao;->d:Ljava/lang/Runnable;

    .line 27
    .line 28
    iput-object v0, p0, Lnao;->i:Lnas;

    .line 29
    .line 30
    iput-object v0, p0, Lnao;->j:Lnan;

    .line 31
    .line 32
    const/4 v0, 0x0

    .line 33
    iput-boolean v0, p0, Lnao;->l:Z

    .line 34
    .line 35
    goto :goto_0

    .line 36
    :cond_0
    iget-object v0, p0, Lnao;->e:Ljava/lang/Runnable;

    .line 37
    .line 38
    if-nez v0, :cond_1

    .line 39
    .line 40
    new-instance v0, Lmvn;

    .line 41
    .line 42
    const/16 v1, 0x12

    .line 43
    .line 44
    invoke-direct {v0, p0, v1}, Lmvn;-><init>(Ljava/lang/Object;I)V

    .line 45
    .line 46
    .line 47
    iput-object v0, p0, Lnao;->e:Ljava/lang/Runnable;

    .line 48
    .line 49
    iget-object p0, p0, Lnao;->e:Ljava/lang/Runnable;

    .line 50
    .line 51
    const-wide/16 v0, 0x32

    .line 52
    .line 53
    invoke-static {p0, v0, v1}, Lvmf;->d(Ljava/lang/Runnable;J)V

    .line 54
    .line 55
    .line 56
    :cond_1
    :goto_0
    return-void
.end method

.method protected final e(Landroid/view/View;)V
    .locals 7

    .line 1
    iget-object p0, p0, Lnag;->a:Lnao;

    .line 2
    .line 3
    iget-object v0, p0, Lnao;->c:Landroid/view/View;

    .line 4
    .line 5
    if-eq v0, p1, :cond_9

    .line 6
    .line 7
    invoke-static {}, Lskm;->h()Z

    .line 8
    .line 9
    .line 10
    move-result v0

    .line 11
    iput-boolean v0, p0, Lnao;->k:Z

    .line 12
    .line 13
    iget-object v0, p0, Lnao;->a:Ljava/lang/String;

    .line 14
    .line 15
    iget-object v0, p0, Lnao;->c:Landroid/view/View;

    .line 16
    .line 17
    if-eqz v0, :cond_0

    .line 18
    .line 19
    invoke-virtual {p0, v0}, Lnao;->e(Landroid/view/View;)V

    .line 20
    .line 21
    .line 22
    :cond_0
    iput-object p1, p0, Lnao;->c:Landroid/view/View;

    .line 23
    .line 24
    iget-boolean v0, p0, Lnao;->k:Z

    .line 25
    .line 26
    const v1, 0x7f040002

    .line 27
    .line 28
    .line 29
    const/4 v2, 0x0

    .line 30
    const/4 v3, 0x0

    .line 31
    if-eqz v0, :cond_3

    .line 32
    .line 33
    iget-object v0, p0, Lnao;->j:Lnan;

    .line 34
    .line 35
    if-eqz v0, :cond_1

    .line 36
    .line 37
    iget v0, v0, Lnan;->d:F

    .line 38
    .line 39
    goto :goto_0

    .line 40
    :cond_1
    move v0, v2

    .line 41
    :goto_0
    invoke-static {p1, v0}, Lnao;->h(Landroid/view/View;F)V

    .line 42
    .line 43
    .line 44
    iget-object v0, p0, Lnao;->j:Lnan;

    .line 45
    .line 46
    if-eqz v0, :cond_2

    .line 47
    .line 48
    iget v0, v0, Lnan;->e:I

    .line 49
    .line 50
    goto :goto_1

    .line 51
    :cond_2
    invoke-virtual {p1}, Landroid/view/View;->getContext()Landroid/content/Context;

    .line 52
    .line 53
    .line 54
    move-result-object v0

    .line 55
    invoke-static {v0, v1, v3}, Lslw;->g(Landroid/content/Context;II)I

    .line 56
    .line 57
    .line 58
    move-result v0

    .line 59
    :goto_1
    invoke-static {p1, v0}, Lnao;->i(Landroid/view/View;I)V

    .line 60
    .line 61
    .line 62
    iget-object v0, p0, Lnao;->i:Lnas;

    .line 63
    .line 64
    if-eqz v0, :cond_3

    .line 65
    .line 66
    invoke-virtual {v0, p1}, Lnas;->b(Landroid/view/View;)V

    .line 67
    .line 68
    .line 69
    :cond_3
    iget-boolean v0, p0, Lnao;->m:Z

    .line 70
    .line 71
    if-nez v0, :cond_9

    .line 72
    .line 73
    iget-object v0, p0, Lnao;->e:Ljava/lang/Runnable;

    .line 74
    .line 75
    const/4 v4, 0x0

    .line 76
    if-eqz v0, :cond_4

    .line 77
    .line 78
    invoke-static {v0}, Lvmf;->f(Ljava/lang/Runnable;)V

    .line 79
    .line 80
    .line 81
    iput-object v4, p0, Lnao;->e:Ljava/lang/Runnable;

    .line 82
    .line 83
    :cond_4
    iget-boolean v0, p0, Lnao;->l:Z

    .line 84
    .line 85
    if-nez v0, :cond_8

    .line 86
    .line 87
    const/4 v0, 0x1

    .line 88
    iput-boolean v0, p0, Lnao;->l:Z

    .line 89
    .line 90
    iget-boolean v0, p0, Lnao;->k:Z

    .line 91
    .line 92
    if-eqz v0, :cond_7

    .line 93
    .line 94
    invoke-virtual {p1}, Landroid/view/View;->getContext()Landroid/content/Context;

    .line 95
    .line 96
    .line 97
    move-result-object v0

    .line 98
    invoke-static {v0, v1, v3}, Lslw;->g(Landroid/content/Context;II)I

    .line 99
    .line 100
    .line 101
    move-result v1

    .line 102
    invoke-virtual {v0}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 103
    .line 104
    .line 105
    move-result-object v0

    .line 106
    const v5, 0x7f070055

    .line 107
    .line 108
    .line 109
    invoke-virtual {v0, v5}, Landroid/content/res/Resources;->getDimensionPixelSize(I)I

    .line 110
    .line 111
    .line 112
    move-result v0

    .line 113
    const v5, 0x7f0b05e9

    .line 114
    .line 115
    .line 116
    invoke-virtual {p1, v5}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 117
    .line 118
    .line 119
    move-result-object v5

    .line 120
    instance-of v6, v5, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBarExpandLabelView;

    .line 121
    .line 122
    if-eqz v6, :cond_5

    .line 123
    .line 124
    check-cast v5, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBarExpandLabelView;

    .line 125
    .line 126
    iget v3, v5, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBarExpandLabelView;->b:I

    .line 127
    .line 128
    if-gtz v3, :cond_5

    .line 129
    .line 130
    new-instance v3, Landroid/graphics/Rect;

    .line 131
    .line 132
    invoke-direct {v3}, Landroid/graphics/Rect;-><init>()V

    .line 133
    .line 134
    .line 135
    invoke-static {v3}, Ltsh;->B(Landroid/graphics/Rect;)V

    .line 136
    .line 137
    .line 138
    invoke-static {p1, v3}, Ltrw;->e(Landroid/view/View;Landroid/graphics/Rect;)Landroid/util/Size;

    .line 139
    .line 140
    .line 141
    iget v3, v5, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBarExpandLabelView;->b:I

    .line 142
    .line 143
    :cond_5
    invoke-static {p1, v2}, Lnao;->h(Landroid/view/View;F)V

    .line 144
    .line 145
    .line 146
    invoke-static {p1, v1}, Lnao;->i(Landroid/view/View;I)V

    .line 147
    .line 148
    .line 149
    if-gtz v3, :cond_6

    .line 150
    .line 151
    const/16 v3, 0x64

    .line 152
    .line 153
    :cond_6
    new-instance v2, Lnan;

    .line 154
    .line 155
    invoke-direct {v2, v1, v0, v3}, Lnan;-><init>(III)V

    .line 156
    .line 157
    .line 158
    new-instance v0, Lnas;

    .line 159
    .line 160
    invoke-virtual {p1}, Landroid/view/View;->getContext()Landroid/content/Context;

    .line 161
    .line 162
    .line 163
    move-result-object v1

    .line 164
    invoke-direct {v0, v1}, Lnas;-><init>(Landroid/content/Context;)V

    .line 165
    .line 166
    .line 167
    iput-object v0, p0, Lnao;->i:Lnas;

    .line 168
    .line 169
    iget-object v0, p0, Lnao;->i:Lnas;

    .line 170
    .line 171
    invoke-virtual {v0, p1}, Lnas;->b(Landroid/view/View;)V

    .line 172
    .line 173
    .line 174
    goto :goto_2

    .line 175
    :cond_7
    iput-object v4, p0, Lnao;->i:Lnas;

    .line 176
    .line 177
    move-object v2, v4

    .line 178
    :goto_2
    iput-object v2, p0, Lnao;->j:Lnan;

    .line 179
    .line 180
    new-instance p1, Llxj;

    .line 181
    .line 182
    const/16 v0, 0x12

    .line 183
    .line 184
    invoke-direct {p1, p0, v2, v0, v4}, Llxj;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 185
    .line 186
    .line 187
    iput-object p1, p0, Lnao;->d:Ljava/lang/Runnable;

    .line 188
    .line 189
    iget-object p0, p0, Lnao;->d:Ljava/lang/Runnable;

    .line 190
    .line 191
    const-wide/16 v0, 0xc8

    .line 192
    .line 193
    invoke-static {p0, v0, v1}, Lvmf;->d(Ljava/lang/Runnable;J)V

    .line 194
    .line 195
    .line 196
    goto :goto_3

    .line 197
    :cond_8
    iget-object p0, p0, Lnao;->g:Lbwe;

    .line 198
    .line 199
    if-eqz p0, :cond_9

    .line 200
    .line 201
    invoke-static {p1, v3}, Lnao;->b(Landroid/view/View;Z)V

    .line 202
    .line 203
    .line 204
    :cond_9
    :goto_3
    return-void
.end method
