.class public final Lnlc;
.super Ljx;
.source "PG"


# instance fields
.field public final a:Lwyx;

.field public final d:Lwyx;

.field public e:Z

.field private final f:Lxaf;

.field private final g:Lpho;

.field private final h:Ljava/lang/Runnable;

.field private final i:Lqhw;

.field private final j:Loki;


# direct methods
.method public constructor <init>(Lqhw;Loki;Lwyx;Lxaf;Lwyx;Lpho;Ljava/lang/Runnable;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljx;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lnlc;->i:Lqhw;

    .line 5
    .line 6
    iput-object p2, p0, Lnlc;->j:Loki;

    .line 7
    .line 8
    iput-object p3, p0, Lnlc;->a:Lwyx;

    .line 9
    .line 10
    iput-object p4, p0, Lnlc;->f:Lxaf;

    .line 11
    .line 12
    iput-object p5, p0, Lnlc;->d:Lwyx;

    .line 13
    .line 14
    iput-object p6, p0, Lnlc;->g:Lpho;

    .line 15
    .line 16
    iput-object p7, p0, Lnlc;->h:Ljava/lang/Runnable;

    .line 17
    .line 18
    return-void
.end method

.method private final y(Lku;I)V
    .locals 10

    .line 1
    if-ltz p2, :cond_7

    .line 2
    .line 3
    iget-object v0, p0, Lnlc;->a:Lwyx;

    .line 4
    .line 5
    invoke-virtual {v0}, Lwyx;->size()I

    .line 6
    .line 7
    .line 8
    move-result v1

    .line 9
    if-ge p2, v1, :cond_7

    .line 10
    .line 11
    invoke-virtual {v0, p2}, Lwyx;->get(I)Ljava/lang/Object;

    .line 12
    .line 13
    .line 14
    move-result-object p2

    .line 15
    check-cast p2, Lmvd;

    .line 16
    .line 17
    check-cast p1, Lnlb;

    .line 18
    .line 19
    iget-object v0, p0, Lnlc;->j:Loki;

    .line 20
    .line 21
    iget-object p0, p0, Lnlc;->f:Lxaf;

    .line 22
    .line 23
    iget-object v1, p2, Lmvd;->b:Ljava/lang/String;

    .line 24
    .line 25
    invoke-virtual {p0, v1}, Lxaf;->contains(Ljava/lang/Object;)Z

    .line 26
    .line 27
    .line 28
    move-result p0

    .line 29
    sget v1, Lnlb;->w:I

    .line 30
    .line 31
    iget-object v1, p1, Lnlb;->a:Landroid/view/View;

    .line 32
    .line 33
    invoke-virtual {v1}, Landroid/view/View;->getContext()Landroid/content/Context;

    .line 34
    .line 35
    .line 36
    move-result-object v2

    .line 37
    iget v3, p2, Lmvd;->c:I

    .line 38
    .line 39
    invoke-virtual {p2, v2}, Lmvd;->b(Landroid/content/Context;)Landroid/graphics/drawable/Drawable;

    .line 40
    .line 41
    .line 42
    move-result-object v4

    .line 43
    invoke-virtual {p1, v3, v4}, Lnlb;->F(ILandroid/graphics/drawable/Drawable;)V

    .line 44
    .line 45
    .line 46
    invoke-virtual {p2, v2}, Lmvd;->h(Landroid/content/Context;)Ljava/lang/String;

    .line 47
    .line 48
    .line 49
    move-result-object v3

    .line 50
    const/4 v4, 0x0

    .line 51
    invoke-virtual {p1, v4, v3, v4}, Lnlb;->G(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)V

    .line 52
    .line 53
    .line 54
    iget-object v3, p1, Lnlb;->t:Landroid/widget/ImageView;

    .line 55
    .line 56
    const/16 v4, 0x8

    .line 57
    .line 58
    invoke-virtual {v3, v4}, Landroid/view/View;->setVisibility(I)V

    .line 59
    .line 60
    .line 61
    if-eqz p0, :cond_0

    .line 62
    .line 63
    invoke-static {p2}, Lmug;->b(Lmvd;)Lwyx;

    .line 64
    .line 65
    .line 66
    move-result-object p0

    .line 67
    goto :goto_0

    .line 68
    :cond_0
    sget-object p0, Lxed;->a:Lwyx;

    .line 69
    .line 70
    :goto_0
    invoke-virtual {p0}, Lwyx;->isEmpty()Z

    .line 71
    .line 72
    .line 73
    move-result v3

    .line 74
    const/4 v5, 0x0

    .line 75
    if-eqz v3, :cond_1

    .line 76
    .line 77
    iget-object p0, p1, Lnlb;->u:Landroid/widget/LinearLayout;

    .line 78
    .line 79
    invoke-virtual {p0, v4}, Landroid/widget/LinearLayout;->setVisibility(I)V

    .line 80
    .line 81
    .line 82
    goto :goto_3

    .line 83
    :cond_1
    iget-object v3, p1, Lnlb;->u:Landroid/widget/LinearLayout;

    .line 84
    .line 85
    invoke-virtual {v3}, Landroid/widget/LinearLayout;->removeAllViews()V

    .line 86
    .line 87
    .line 88
    invoke-virtual {v3, v5}, Landroid/widget/LinearLayout;->setVisibility(I)V

    .line 89
    .line 90
    .line 91
    invoke-virtual {v3}, Landroid/widget/LinearLayout;->getContext()Landroid/content/Context;

    .line 92
    .line 93
    .line 94
    move-result-object v4

    .line 95
    invoke-static {v4}, Landroid/view/LayoutInflater;->from(Landroid/content/Context;)Landroid/view/LayoutInflater;

    .line 96
    .line 97
    .line 98
    move-result-object v4

    .line 99
    move-object v6, p0

    .line 100
    check-cast v6, Lxed;

    .line 101
    .line 102
    iget v6, v6, Lxed;->d:I

    .line 103
    .line 104
    move v7, v5

    .line 105
    :goto_1
    if-ge v7, v6, :cond_3

    .line 106
    .line 107
    invoke-interface {p0, v7}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 108
    .line 109
    .line 110
    move-result-object v8

    .line 111
    check-cast v8, Lqgr;

    .line 112
    .line 113
    iget v9, v8, Lqgr;->f:I

    .line 114
    .line 115
    if-eqz v9, :cond_2

    .line 116
    .line 117
    const v8, 0x7f0e0832

    .line 118
    .line 119
    .line 120
    invoke-virtual {v4, v8, v3, v5}, Landroid/view/LayoutInflater;->inflate(ILandroid/view/ViewGroup;Z)Landroid/view/View;

    .line 121
    .line 122
    .line 123
    move-result-object v8

    .line 124
    check-cast v8, Landroid/widget/ImageView;

    .line 125
    .line 126
    invoke-virtual {v8, v9}, Landroid/widget/ImageView;->setImageResource(I)V

    .line 127
    .line 128
    .line 129
    invoke-virtual {v3, v8}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 130
    .line 131
    .line 132
    goto :goto_2

    .line 133
    :cond_2
    const v9, 0x7f0e0833

    .line 134
    .line 135
    .line 136
    invoke-virtual {v4, v9, v3, v5}, Landroid/view/LayoutInflater;->inflate(ILandroid/view/ViewGroup;Z)Landroid/view/View;

    .line 137
    .line 138
    .line 139
    move-result-object v9

    .line 140
    check-cast v9, Landroid/widget/TextView;

    .line 141
    .line 142
    iget-object v8, v8, Lqgr;->e:Ljava/lang/String;

    .line 143
    .line 144
    invoke-virtual {v9, v8}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V

    .line 145
    .line 146
    .line 147
    invoke-virtual {v3, v9}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 148
    .line 149
    .line 150
    :goto_2
    add-int/lit8 v7, v7, 0x1

    .line 151
    .line 152
    goto :goto_1

    .line 153
    :cond_3
    :goto_3
    iget p0, p2, Lmvd;->g:I

    .line 154
    .line 155
    if-eqz p0, :cond_4

    .line 156
    .line 157
    invoke-virtual {v2, p0}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 158
    .line 159
    .line 160
    move-result-object p0

    .line 161
    goto :goto_4

    .line 162
    :cond_4
    invoke-virtual {p2, v2}, Lmvd;->h(Landroid/content/Context;)Ljava/lang/String;

    .line 163
    .line 164
    .line 165
    move-result-object p0

    .line 166
    :goto_4
    iget v3, p2, Lmvd;->h:I

    .line 167
    .line 168
    if-eqz v3, :cond_5

    .line 169
    .line 170
    invoke-virtual {v2, v3}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 171
    .line 172
    .line 173
    move-result-object v2

    .line 174
    filled-new-array {v2}, [Ljava/lang/String;

    .line 175
    .line 176
    .line 177
    move-result-object v2

    .line 178
    invoke-static {p0, v2}, Lnid;->a(Ljava/lang/String;[Ljava/lang/String;)Ljava/lang/String;

    .line 179
    .line 180
    .line 181
    move-result-object p0

    .line 182
    :cond_5
    invoke-virtual {v1, p0}, Landroid/view/View;->setContentDescription(Ljava/lang/CharSequence;)V

    .line 183
    .line 184
    .line 185
    invoke-virtual {v1, v5}, Landroid/view/View;->setActivated(Z)V

    .line 186
    .line 187
    .line 188
    invoke-virtual {p2}, Lmvd;->p()Z

    .line 189
    .line 190
    .line 191
    move-result p0

    .line 192
    const/4 v2, 0x1

    .line 193
    if-eq v2, p0, :cond_6

    .line 194
    .line 195
    const/high16 p0, 0x3f800000    # 1.0f

    .line 196
    .line 197
    goto :goto_5

    .line 198
    :cond_6
    const p0, 0x3ec28f5c    # 0.38f

    .line 199
    .line 200
    .line 201
    :goto_5
    invoke-virtual {v1, p0}, Landroid/view/View;->setAlpha(F)V

    .line 202
    .line 203
    .line 204
    new-instance p0, Lnkz;

    .line 205
    .line 206
    invoke-direct {p0, p1, p2, v0, v5}, Lnkz;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 207
    .line 208
    .line 209
    invoke-virtual {v1, p0}, Landroid/view/View;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 210
    .line 211
    .line 212
    invoke-virtual {p2}, Lmvd;->p()Z

    .line 213
    .line 214
    .line 215
    move-result p0

    .line 216
    xor-int/2addr p0, v2

    .line 217
    invoke-static {v1, p0}, Lpjh;->bk(Landroid/view/View;Z)V

    .line 218
    .line 219
    .line 220
    sget-object p0, Lmvg;->h:Lmvg;

    .line 221
    .line 222
    invoke-virtual {p2, p0, v1, v2}, Lmvd;->l(Lmvg;Landroid/view/View;Z)V

    .line 223
    .line 224
    .line 225
    :cond_7
    return-void
.end method

.method private final z(Lku;I)V
    .locals 8

    .line 1
    if-ltz p2, :cond_5

    .line 2
    .line 3
    iget-object v0, p0, Lnlc;->d:Lwyx;

    .line 4
    .line 5
    invoke-virtual {v0}, Lwyx;->size()I

    .line 6
    .line 7
    .line 8
    move-result v1

    .line 9
    if-ge p2, v1, :cond_5

    .line 10
    .line 11
    invoke-virtual {v0, p2}, Lwyx;->get(I)Ljava/lang/Object;

    .line 12
    .line 13
    .line 14
    move-result-object p2

    .line 15
    move-object v5, p2

    .line 16
    check-cast v5, Lpho;

    .line 17
    .line 18
    move-object v2, p1

    .line 19
    check-cast v2, Lnlb;

    .line 20
    .line 21
    invoke-interface {v5}, Lpho;->x()Z

    .line 22
    .line 23
    .line 24
    move-result p1

    .line 25
    const/4 p2, 0x1

    .line 26
    const/4 v1, 0x0

    .line 27
    if-nez p1, :cond_0

    .line 28
    .line 29
    invoke-interface {v0}, Ljava/util/List;->size()I

    .line 30
    .line 31
    .line 32
    move-result p1

    .line 33
    move v3, v1

    .line 34
    :goto_0
    if-ge v3, p1, :cond_2

    .line 35
    .line 36
    invoke-interface {v0, v3}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 37
    .line 38
    .line 39
    move-result-object v4

    .line 40
    check-cast v4, Lpho;

    .line 41
    .line 42
    invoke-interface {v4}, Lpho;->i()Lskw;

    .line 43
    .line 44
    .line 45
    move-result-object v6

    .line 46
    invoke-interface {v5}, Lpho;->i()Lskw;

    .line 47
    .line 48
    .line 49
    move-result-object v7

    .line 50
    invoke-virtual {v6, v7}, Lskw;->equals(Ljava/lang/Object;)Z

    .line 51
    .line 52
    .line 53
    move-result v6

    .line 54
    if-eqz v6, :cond_1

    .line 55
    .line 56
    invoke-virtual {v4, v5}, Ljava/lang/Object;->equals(Ljava/lang/Object;)Z

    .line 57
    .line 58
    .line 59
    move-result v4

    .line 60
    if-nez v4, :cond_1

    .line 61
    .line 62
    :cond_0
    move p1, p2

    .line 63
    goto :goto_1

    .line 64
    :cond_1
    add-int/lit8 v3, v3, 0x1

    .line 65
    .line 66
    goto :goto_0

    .line 67
    :cond_2
    move p1, v1

    .line 68
    :goto_1
    iget-object p0, p0, Lnlc;->g:Lpho;

    .line 69
    .line 70
    invoke-virtual {v5, p0}, Ljava/lang/Object;->equals(Ljava/lang/Object;)Z

    .line 71
    .line 72
    .line 73
    move-result v3

    .line 74
    sget p0, Lnlb;->w:I

    .line 75
    .line 76
    const/4 p0, 0x0

    .line 77
    invoke-virtual {v2, v1, p0}, Lnlb;->F(ILandroid/graphics/drawable/Drawable;)V

    .line 78
    .line 79
    .line 80
    invoke-interface {v5}, Lpho;->p()Ljava/lang/String;

    .line 81
    .line 82
    .line 83
    move-result-object v0

    .line 84
    invoke-interface {v5, p2}, Lpho;->n(I)Ljava/lang/CharSequence;

    .line 85
    .line 86
    .line 87
    move-result-object v4

    .line 88
    invoke-interface {v4}, Ljava/lang/CharSequence;->toString()Ljava/lang/String;

    .line 89
    .line 90
    .line 91
    move-result-object v4

    .line 92
    if-eqz p1, :cond_3

    .line 93
    .line 94
    const/4 p0, 0x2

    .line 95
    invoke-interface {v5, p0}, Lpho;->n(I)Ljava/lang/CharSequence;

    .line 96
    .line 97
    .line 98
    move-result-object p0

    .line 99
    invoke-interface {p0}, Ljava/lang/CharSequence;->toString()Ljava/lang/String;

    .line 100
    .line 101
    .line 102
    move-result-object p0

    .line 103
    :cond_3
    invoke-virtual {v2, v0, v4, p0}, Lnlb;->G(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)V

    .line 104
    .line 105
    .line 106
    iget-object p0, v2, Lnlb;->t:Landroid/widget/ImageView;

    .line 107
    .line 108
    const/16 p1, 0x8

    .line 109
    .line 110
    if-eq p2, v3, :cond_4

    .line 111
    .line 112
    move p2, p1

    .line 113
    goto :goto_2

    .line 114
    :cond_4
    move p2, v1

    .line 115
    :goto_2
    invoke-virtual {p0, p2}, Landroid/view/View;->setVisibility(I)V

    .line 116
    .line 117
    .line 118
    iget-object p0, v2, Lnlb;->u:Landroid/widget/LinearLayout;

    .line 119
    .line 120
    invoke-virtual {p0, p1}, Landroid/widget/LinearLayout;->setVisibility(I)V

    .line 121
    .line 122
    .line 123
    iget-object p0, v2, Lnlb;->a:Landroid/view/View;

    .line 124
    .line 125
    invoke-interface {v5, v1}, Lpho;->n(I)Ljava/lang/CharSequence;

    .line 126
    .line 127
    .line 128
    move-result-object p1

    .line 129
    invoke-virtual {p0, p1}, Landroid/view/View;->setContentDescription(Ljava/lang/CharSequence;)V

    .line 130
    .line 131
    .line 132
    invoke-virtual {p0, v3}, Landroid/view/View;->setActivated(Z)V

    .line 133
    .line 134
    .line 135
    const/high16 p1, 0x3f800000    # 1.0f

    .line 136
    .line 137
    invoke-virtual {p0, p1}, Landroid/view/View;->setAlpha(F)V

    .line 138
    .line 139
    .line 140
    invoke-virtual {p0}, Landroid/view/View;->getContext()Landroid/content/Context;

    .line 141
    .line 142
    .line 143
    move-result-object p1

    .line 144
    invoke-static {p1}, Lpiq;->F(Landroid/content/Context;)Lpiq;

    .line 145
    .line 146
    .line 147
    move-result-object v4

    .line 148
    new-instance v1, Lnla;

    .line 149
    .line 150
    const/4 v6, 0x0

    .line 151
    invoke-direct/range {v1 .. v6}, Lnla;-><init>(Lnlb;ZLphq;Lpho;I)V

    .line 152
    .line 153
    .line 154
    invoke-virtual {p0, v1}, Landroid/view/View;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 155
    .line 156
    .line 157
    invoke-static {p0}, Lpjh;->bj(Landroid/view/View;)V

    .line 158
    .line 159
    .line 160
    :cond_5
    return-void
.end method


# virtual methods
.method public final b(I)I
    .locals 1

    .line 1
    iget-boolean v0, p0, Lnlc;->e:Z

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    iget-object p0, p0, Lnlc;->d:Lwyx;

    .line 6
    .line 7
    goto :goto_0

    .line 8
    :cond_0
    iget-object p0, p0, Lnlc;->a:Lwyx;

    .line 9
    .line 10
    :goto_0
    invoke-virtual {p0}, Lwyx;->size()I

    .line 11
    .line 12
    .line 13
    move-result p0

    .line 14
    if-lez p0, :cond_1

    .line 15
    .line 16
    if-ne p1, p0, :cond_1

    .line 17
    .line 18
    const p0, 0x7f0e0829

    .line 19
    .line 20
    .line 21
    goto :goto_1

    .line 22
    :cond_1
    const p0, 0x7f0e0831

    .line 23
    .line 24
    .line 25
    :goto_1
    return p0
.end method

.method public final d(Landroid/view/ViewGroup;I)Lku;
    .locals 4

    .line 1
    invoke-virtual {p1}, Landroid/view/ViewGroup;->getResources()Landroid/content/res/Resources;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    invoke-virtual {v0}, Landroid/content/res/Resources;->getConfiguration()Landroid/content/res/Configuration;

    .line 6
    .line 7
    .line 8
    move-result-object v0

    .line 9
    invoke-virtual {v0}, Landroid/content/res/Configuration;->getLayoutDirection()I

    .line 10
    .line 11
    .line 12
    move-result v0

    .line 13
    invoke-virtual {p1}, Landroid/view/ViewGroup;->getContext()Landroid/content/Context;

    .line 14
    .line 15
    .line 16
    move-result-object v1

    .line 17
    invoke-static {v1}, Landroid/view/LayoutInflater;->from(Landroid/content/Context;)Landroid/view/LayoutInflater;

    .line 18
    .line 19
    .line 20
    move-result-object v1

    .line 21
    const/4 v2, 0x0

    .line 22
    const v3, 0x7f0e0829

    .line 23
    .line 24
    .line 25
    if-ne p2, v3, :cond_0

    .line 26
    .line 27
    invoke-virtual {v1, v3, p1, v2}, Landroid/view/LayoutInflater;->inflate(ILandroid/view/ViewGroup;Z)Landroid/view/View;

    .line 28
    .line 29
    .line 30
    move-result-object p0

    .line 31
    invoke-virtual {p0, v0}, Landroid/view/View;->setLayoutDirection(I)V

    .line 32
    .line 33
    .line 34
    new-instance p1, Lku;

    .line 35
    .line 36
    invoke-direct {p1, p0}, Lku;-><init>(Landroid/view/View;)V

    .line 37
    .line 38
    .line 39
    goto :goto_0

    .line 40
    :cond_0
    const p2, 0x7f0e0831

    .line 41
    .line 42
    .line 43
    invoke-virtual {v1, p2, p1, v2}, Landroid/view/LayoutInflater;->inflate(ILandroid/view/ViewGroup;Z)Landroid/view/View;

    .line 44
    .line 45
    .line 46
    move-result-object p1

    .line 47
    invoke-virtual {p1, v0}, Landroid/view/View;->setLayoutDirection(I)V

    .line 48
    .line 49
    .line 50
    iget-object p2, p0, Lnlc;->i:Lqhw;

    .line 51
    .line 52
    iget-object p0, p0, Lnlc;->h:Ljava/lang/Runnable;

    .line 53
    .line 54
    new-instance v0, Lnlb;

    .line 55
    .line 56
    invoke-direct {v0, p2, p1, p0}, Lnlb;-><init>(Lqhw;Landroid/view/View;Ljava/lang/Runnable;)V

    .line 57
    .line 58
    .line 59
    move-object p1, v0

    .line 60
    :goto_0
    return-object p1
.end method

.method public final gJ()I
    .locals 1

    .line 1
    iget-object v0, p0, Lnlc;->d:Lwyx;

    .line 2
    .line 3
    iget-object p0, p0, Lnlc;->a:Lwyx;

    .line 4
    .line 5
    invoke-virtual {p0}, Lwyx;->size()I

    .line 6
    .line 7
    .line 8
    move-result p0

    .line 9
    invoke-virtual {v0}, Lwyx;->size()I

    .line 10
    .line 11
    .line 12
    move-result v0

    .line 13
    if-lez v0, :cond_1

    .line 14
    .line 15
    if-lez p0, :cond_0

    .line 16
    .line 17
    add-int/lit8 v0, v0, 0x1

    .line 18
    .line 19
    :cond_0
    add-int/2addr p0, v0

    .line 20
    :cond_1
    return p0
.end method

.method public final p(Lku;I)V
    .locals 4

    .line 1
    iget-object v0, p1, Lku;->a:Landroid/view/View;

    .line 2
    .line 3
    invoke-virtual {v0}, Landroid/view/View;->getBackground()Landroid/graphics/drawable/Drawable;

    .line 4
    .line 5
    .line 6
    move-result-object v1

    .line 7
    sget-object v2, Lcom/google/android/material/focus/FocusRingDrawable;->a:[I

    .line 8
    .line 9
    const/4 v2, 0x0

    .line 10
    if-eqz v1, :cond_0

    .line 11
    .line 12
    invoke-static {v1}, Lcom/google/android/material/focus/FocusRingDrawable;->b(Landroid/graphics/drawable/Drawable;)Lcom/google/android/material/focus/FocusRingDrawable;

    .line 13
    .line 14
    .line 15
    move-result-object v3

    .line 16
    if-eqz v3, :cond_0

    .line 17
    .line 18
    invoke-virtual {v1}, Landroid/graphics/drawable/Drawable;->mutate()Landroid/graphics/drawable/Drawable;

    .line 19
    .line 20
    .line 21
    invoke-static {v1}, Lcom/google/android/material/focus/FocusRingDrawable;->b(Landroid/graphics/drawable/Drawable;)Lcom/google/android/material/focus/FocusRingDrawable;

    .line 22
    .line 23
    .line 24
    move-result-object v2

    .line 25
    :cond_0
    if-eqz v2, :cond_3

    .line 26
    .line 27
    invoke-virtual {v0}, Landroid/view/View;->getContext()Landroid/content/Context;

    .line 28
    .line 29
    .line 30
    move-result-object v0

    .line 31
    invoke-virtual {p0}, Lnlc;->gJ()I

    .line 32
    .line 33
    .line 34
    move-result v1

    .line 35
    if-nez p2, :cond_1

    .line 36
    .line 37
    const v1, 0x7f1505b3

    .line 38
    .line 39
    .line 40
    goto :goto_0

    .line 41
    :cond_1
    add-int/lit8 v1, v1, -0x1

    .line 42
    .line 43
    if-ne p2, v1, :cond_2

    .line 44
    .line 45
    const v1, 0x7f1505b4

    .line 46
    .line 47
    .line 48
    goto :goto_0

    .line 49
    :cond_2
    const v1, 0x7f1505b2

    .line 50
    .line 51
    .line 52
    :goto_0
    invoke-virtual {v0}, Landroid/content/Context;->getTheme()Landroid/content/res/Resources$Theme;

    .line 53
    .line 54
    .line 55
    move-result-object v0

    .line 56
    invoke-static {v0, v1}, Lwdf;->g(Landroid/content/res/Resources$Theme;I)Lwde;

    .line 57
    .line 58
    .line 59
    move-result-object v0

    .line 60
    new-instance v1, Lwdf;

    .line 61
    .line 62
    invoke-direct {v1, v0}, Lwdf;-><init>(Lwde;)V

    .line 63
    .line 64
    .line 65
    invoke-virtual {v2, v1}, Lcom/google/android/material/focus/FocusRingDrawable;->e(Lwdd;)V

    .line 66
    .line 67
    .line 68
    invoke-virtual {v2}, Lcom/google/android/material/focus/FocusRingDrawable;->getBounds()Landroid/graphics/Rect;

    .line 69
    .line 70
    .line 71
    move-result-object v0

    .line 72
    const/4 v1, 0x0

    .line 73
    invoke-virtual {v2, v1, v1, v1, v1}, Lcom/google/android/material/focus/FocusRingDrawable;->setBounds(IIII)V

    .line 74
    .line 75
    .line 76
    invoke-virtual {v2, v0}, Lcom/google/android/material/focus/FocusRingDrawable;->setBounds(Landroid/graphics/Rect;)V

    .line 77
    .line 78
    .line 79
    :cond_3
    instance-of v0, p1, Lnlb;

    .line 80
    .line 81
    if-eqz v0, :cond_9

    .line 82
    .line 83
    iget-boolean v0, p0, Lnlc;->e:Z

    .line 84
    .line 85
    if-eqz v0, :cond_6

    .line 86
    .line 87
    iget-object v0, p0, Lnlc;->d:Lwyx;

    .line 88
    .line 89
    invoke-virtual {v0}, Lwyx;->size()I

    .line 90
    .line 91
    .line 92
    move-result v1

    .line 93
    if-ge p2, v1, :cond_4

    .line 94
    .line 95
    invoke-direct {p0, p1, p2}, Lnlc;->z(Lku;I)V

    .line 96
    .line 97
    .line 98
    goto :goto_1

    .line 99
    :cond_4
    invoke-virtual {v0}, Lwyx;->size()I

    .line 100
    .line 101
    .line 102
    move-result v0

    .line 103
    if-lez v0, :cond_5

    .line 104
    .line 105
    add-int/lit8 v0, v0, 0x1

    .line 106
    .line 107
    :cond_5
    sub-int/2addr p2, v0

    .line 108
    invoke-direct {p0, p1, p2}, Lnlc;->y(Lku;I)V

    .line 109
    .line 110
    .line 111
    goto :goto_1

    .line 112
    :cond_6
    iget-object v0, p0, Lnlc;->a:Lwyx;

    .line 113
    .line 114
    invoke-virtual {v0}, Lwyx;->size()I

    .line 115
    .line 116
    .line 117
    move-result v1

    .line 118
    if-ge p2, v1, :cond_7

    .line 119
    .line 120
    invoke-direct {p0, p1, p2}, Lnlc;->y(Lku;I)V

    .line 121
    .line 122
    .line 123
    goto :goto_1

    .line 124
    :cond_7
    invoke-virtual {v0}, Lwyx;->size()I

    .line 125
    .line 126
    .line 127
    move-result v0

    .line 128
    if-lez v0, :cond_8

    .line 129
    .line 130
    add-int/lit8 v0, v0, 0x1

    .line 131
    .line 132
    :cond_8
    sub-int/2addr p2, v0

    .line 133
    invoke-direct {p0, p1, p2}, Lnlc;->z(Lku;I)V

    .line 134
    .line 135
    .line 136
    :cond_9
    :goto_1
    return-void
.end method
