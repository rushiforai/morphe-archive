.class public final Loaz;
.super Lojv;
.source "PG"

# interfaces
.implements Lojl;


# instance fields
.field public final a:Lqhw;

.field final b:Landroid/util/LruCache;

.field public c:Loaw;

.field d:Ljava/util/Map;

.field public e:Ljava/lang/String;

.field public f:Lycb;

.field public g:Lycb;

.field private final h:Lpgl;

.field private i:Z


# direct methods
.method public constructor <init>(Lqhw;)V
    .locals 2

    .line 1
    invoke-direct {p0}, Lojv;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Loay;

    .line 5
    .line 6
    invoke-direct {v0, p0}, Loay;-><init>(Loaz;)V

    .line 7
    .line 8
    .line 9
    iput-object v0, p0, Loaz;->h:Lpgl;

    .line 10
    .line 11
    new-instance v0, Landroid/util/LruCache;

    .line 12
    .line 13
    const/16 v1, 0xa

    .line 14
    .line 15
    invoke-direct {v0, v1}, Landroid/util/LruCache;-><init>(I)V

    .line 16
    .line 17
    .line 18
    iput-object v0, p0, Loaz;->b:Landroid/util/LruCache;

    .line 19
    .line 20
    const/4 v0, 0x0

    .line 21
    iput-boolean v0, p0, Loaz;->i:Z

    .line 22
    .line 23
    iput-object p1, p0, Loaz;->a:Lqhw;

    .line 24
    .line 25
    return-void
.end method

.method private final u()V
    .locals 2

    .line 1
    iget-object v0, p0, Loaz;->f:Lycb;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    const/4 v1, 0x0

    .line 6
    invoke-interface {v0, v1}, Lycb;->cancel(Z)Z

    .line 7
    .line 8
    .line 9
    const/4 v0, 0x0

    .line 10
    iput-object v0, p0, Loaz;->f:Lycb;

    .line 11
    .line 12
    :cond_0
    return-void
.end method


# virtual methods
.method public final c()V
    .locals 3

    .line 1
    invoke-virtual {p0}, Loaz;->t()V

    .line 2
    .line 3
    .line 4
    iget-object v0, p0, Loaz;->g:Lycb;

    .line 5
    .line 6
    const/4 v1, 0x0

    .line 7
    if-eqz v0, :cond_0

    .line 8
    .line 9
    const/4 v2, 0x0

    .line 10
    invoke-interface {v0, v2}, Lycb;->cancel(Z)Z

    .line 11
    .line 12
    .line 13
    iput-object v1, p0, Loaz;->g:Lycb;

    .line 14
    .line 15
    :cond_0
    iput-object v1, p0, Loaz;->c:Loaw;

    .line 16
    .line 17
    return-void
.end method

.method public final e(Ljava/lang/String;)Lwyx;
    .locals 1

    .line 1
    if-eqz p1, :cond_0

    .line 2
    .line 3
    iget-object p0, p0, Loaz;->d:Ljava/util/Map;

    .line 4
    .line 5
    if-eqz p0, :cond_0

    .line 6
    .line 7
    sget-object v0, Lxed;->a:Lwyx;

    .line 8
    .line 9
    invoke-static {p0, p1, v0}, Lj$/util/Map$-EL;->getOrDefault(Ljava/util/Map;Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    check-cast p0, Lwyx;

    .line 14
    .line 15
    goto :goto_0

    .line 16
    :cond_0
    sget-object p0, Lxed;->a:Lwyx;

    .line 17
    .line 18
    :goto_0
    return-object p0
.end method

.method public final fH(Lpho;Landroid/view/inputmethod/EditorInfo;ZLjava/util/Map;Lojw;)Z
    .locals 2

    .line 1
    invoke-super/range {p0 .. p5}, Lojv;->fH(Lpho;Landroid/view/inputmethod/EditorInfo;ZLjava/util/Map;Lojw;)Z

    .line 2
    .line 3
    .line 4
    invoke-static {p2}, Lodi;->F(Landroid/view/inputmethod/EditorInfo;)Z

    .line 5
    .line 6
    .line 7
    move-result p3

    .line 8
    if-nez p3, :cond_3

    .line 9
    .line 10
    invoke-static {p2}, Lodi;->N(Landroid/view/inputmethod/EditorInfo;)Z

    .line 11
    .line 12
    .line 13
    move-result p3

    .line 14
    if-nez p3, :cond_3

    .line 15
    .line 16
    invoke-static {p2}, Lodi;->D(Landroid/view/inputmethod/EditorInfo;)Z

    .line 17
    .line 18
    .line 19
    move-result p3

    .line 20
    if-nez p3, :cond_3

    .line 21
    .line 22
    invoke-static {p2}, Lodi;->S(Landroid/view/inputmethod/EditorInfo;)Z

    .line 23
    .line 24
    .line 25
    move-result p2

    .line 26
    if-nez p2, :cond_3

    .line 27
    .line 28
    invoke-interface {p1}, Lpho;->i()Lskw;

    .line 29
    .line 30
    .line 31
    move-result-object p2

    .line 32
    iget-object p3, p0, Loaz;->b:Landroid/util/LruCache;

    .line 33
    .line 34
    invoke-virtual {p3, p2}, Landroid/util/LruCache;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 35
    .line 36
    .line 37
    move-result-object p3

    .line 38
    check-cast p3, Ljava/util/Map;

    .line 39
    .line 40
    const/4 p4, 0x1

    .line 41
    if-eqz p3, :cond_0

    .line 42
    .line 43
    iput-object p3, p0, Loaz;->d:Ljava/util/Map;

    .line 44
    .line 45
    goto :goto_0

    .line 46
    :cond_0
    invoke-virtual {p0}, Lojv;->ai()Z

    .line 47
    .line 48
    .line 49
    move-result p3

    .line 50
    if-eqz p3, :cond_1

    .line 51
    .line 52
    new-instance p3, Loax;

    .line 53
    .line 54
    invoke-direct {p3, p0, p2}, Loax;-><init>(Loaz;Lskw;)V

    .line 55
    .line 56
    .line 57
    sget-object p2, Lnqi;->b:Lnqi;

    .line 58
    .line 59
    new-instance p5, Logt;

    .line 60
    .line 61
    const/4 v0, 0x0

    .line 62
    invoke-direct {p5, p0, p3, p4, v0}, Logt;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 63
    .line 64
    .line 65
    invoke-interface {p2, p5}, Lycf;->hV(Ljava/lang/Runnable;)Lycb;

    .line 66
    .line 67
    .line 68
    move-result-object p2

    .line 69
    iput-object p2, p0, Loaz;->g:Lycb;

    .line 70
    .line 71
    :cond_1
    :goto_0
    invoke-virtual {p0}, Lojv;->aj()Loki;

    .line 72
    .line 73
    .line 74
    move-result-object p2

    .line 75
    iget-object p3, p0, Loaz;->c:Loaw;

    .line 76
    .line 77
    if-nez p3, :cond_2

    .line 78
    .line 79
    new-instance p3, Loaw;

    .line 80
    .line 81
    invoke-virtual {p2}, Loki;->E()Lqxf;

    .line 82
    .line 83
    .line 84
    move-result-object p5

    .line 85
    invoke-interface {p1}, Lpho;->a()Landroid/content/Context;

    .line 86
    .line 87
    .line 88
    move-result-object v0

    .line 89
    iget-object v1, p0, Loaz;->a:Lqhw;

    .line 90
    .line 91
    invoke-direct {p3, p5, v0, p2, v1}, Loaw;-><init>(Lqxf;Landroid/content/Context;Loki;Lqhw;)V

    .line 92
    .line 93
    .line 94
    iput-object p3, p0, Loaz;->c:Loaw;

    .line 95
    .line 96
    :cond_2
    invoke-virtual {p2, p3}, Loki;->b(Lnzf;)V

    .line 97
    .line 98
    .line 99
    iget-object p2, p0, Loaz;->c:Loaw;

    .line 100
    .line 101
    invoke-interface {p1}, Lpho;->a()Landroid/content/Context;

    .line 102
    .line 103
    .line 104
    move-result-object p1

    .line 105
    iget-object p3, p2, Loaw;->e:Landroid/widget/FrameLayout;

    .line 106
    .line 107
    const p5, 0x7f080296

    .line 108
    .line 109
    .line 110
    invoke-virtual {p1, p5}, Landroid/content/Context;->getDrawable(I)Landroid/graphics/drawable/Drawable;

    .line 111
    .line 112
    .line 113
    move-result-object p5

    .line 114
    invoke-virtual {p3, p5}, Landroid/widget/FrameLayout;->setBackground(Landroid/graphics/drawable/Drawable;)V

    .line 115
    .line 116
    .line 117
    iget-object p3, p2, Loaw;->f:Lcom/google/android/libraries/inputmethod/keyboard/widget/ScrollableCandidatesHolderView;

    .line 118
    .line 119
    const p5, 0x7f080295

    .line 120
    .line 121
    .line 122
    invoke-virtual {p1, p5}, Landroid/content/Context;->getDrawable(I)Landroid/graphics/drawable/Drawable;

    .line 123
    .line 124
    .line 125
    move-result-object p1

    .line 126
    invoke-virtual {p3, p1}, Lcom/google/android/libraries/inputmethod/keyboard/widget/ScrollableCandidatesHolderView;->setBackground(Landroid/graphics/drawable/Drawable;)V

    .line 127
    .line 128
    .line 129
    invoke-virtual {p3}, Lcom/google/android/libraries/inputmethod/keyboard/widget/ScrollableCandidatesHolderView;->removeAllViews()V

    .line 130
    .line 131
    .line 132
    invoke-virtual {p3}, Landroid/support/v7/widget/RecyclerView;->aH()Lywd;

    .line 133
    .line 134
    .line 135
    move-result-object p1

    .line 136
    invoke-virtual {p1}, Lywd;->l()V

    .line 137
    .line 138
    .line 139
    iput-boolean p4, p2, Loaw;->b:Z

    .line 140
    .line 141
    invoke-virtual {p0}, Lojv;->aj()Loki;

    .line 142
    .line 143
    .line 144
    move-result-object p1

    .line 145
    const/16 p2, 0x64

    .line 146
    .line 147
    invoke-virtual {p1, p0, p2}, Loki;->Y(Lojl;I)V

    .line 148
    .line 149
    .line 150
    iget-object p0, p0, Loaz;->h:Lpgl;

    .line 151
    .line 152
    sget-object p1, Lnqi;->a:Lnqi;

    .line 153
    .line 154
    invoke-virtual {p0, p1}, Lpgl;->h(Ljava/util/concurrent/Executor;)V

    .line 155
    .line 156
    .line 157
    goto :goto_1

    .line 158
    :cond_3
    const/4 p4, 0x0

    .line 159
    :goto_1
    return p4
.end method

.method public final hp()V
    .locals 3

    .line 1
    invoke-virtual {p0}, Lojv;->aj()Loki;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    invoke-virtual {v0, p0}, Loki;->ak(Lojl;)V

    .line 6
    .line 7
    .line 8
    invoke-virtual {p0}, Lojv;->aj()Loki;

    .line 9
    .line 10
    .line 11
    move-result-object v0

    .line 12
    iget-object v1, p0, Loaz;->c:Loaw;

    .line 13
    .line 14
    const/4 v2, 0x0

    .line 15
    if-eqz v1, :cond_0

    .line 16
    .line 17
    invoke-virtual {v0, v1}, Loki;->d(Lnzf;)V

    .line 18
    .line 19
    .line 20
    iget-object v0, p0, Loaz;->c:Loaw;

    .line 21
    .line 22
    iput-boolean v2, v0, Loaw;->b:Z

    .line 23
    .line 24
    iget-object v1, v0, Loaw;->c:Lycb;

    .line 25
    .line 26
    invoke-interface {v1, v2}, Lycb;->cancel(Z)Z

    .line 27
    .line 28
    .line 29
    invoke-virtual {v0}, Loaw;->k()Z

    .line 30
    .line 31
    .line 32
    :cond_0
    invoke-virtual {p0}, Loaz;->t()V

    .line 33
    .line 34
    .line 35
    const/4 v0, 0x0

    .line 36
    iput-object v0, p0, Loaz;->d:Ljava/util/Map;

    .line 37
    .line 38
    iget-object v0, p0, Loaz;->h:Lpgl;

    .line 39
    .line 40
    invoke-virtual {v0}, Lpgl;->j()V

    .line 41
    .line 42
    .line 43
    iput-boolean v2, p0, Loaz;->i:Z

    .line 44
    .line 45
    invoke-super {p0}, Lojv;->hp()V

    .line 46
    .line 47
    .line 48
    return-void
.end method

.method public final m(Lojj;)Z
    .locals 6

    .line 1
    iget-object v0, p1, Lojj;->a:Lqdz;

    .line 2
    .line 3
    invoke-virtual {p1}, Lojj;->g()Lqey;

    .line 4
    .line 5
    .line 6
    iget-object v0, p0, Loaz;->d:Ljava/util/Map;

    .line 7
    .line 8
    const/4 v1, 0x0

    .line 9
    if-eqz v0, :cond_a

    .line 10
    .line 11
    invoke-interface {v0}, Ljava/util/Map;->isEmpty()Z

    .line 12
    .line 13
    .line 14
    move-result v0

    .line 15
    if-nez v0, :cond_a

    .line 16
    .line 17
    invoke-virtual {p0}, Lojv;->ai()Z

    .line 18
    .line 19
    .line 20
    move-result v0

    .line 21
    if-eqz v0, :cond_a

    .line 22
    .line 23
    iget-object v0, p0, Loaz;->c:Loaw;

    .line 24
    .line 25
    if-eqz v0, :cond_a

    .line 26
    .line 27
    invoke-virtual {p1}, Lojj;->a()I

    .line 28
    .line 29
    .line 30
    move-result v0

    .line 31
    const/16 v2, -0x27e5

    .line 32
    .line 33
    if-ne v0, v2, :cond_0

    .line 34
    .line 35
    invoke-virtual {p1}, Lojj;->g()Lqey;

    .line 36
    .line 37
    .line 38
    move-result-object v0

    .line 39
    if-eqz v0, :cond_0

    .line 40
    .line 41
    invoke-virtual {p1}, Lojj;->g()Lqey;

    .line 42
    .line 43
    .line 44
    move-result-object v0

    .line 45
    iget-object v0, v0, Lqey;->e:Ljava/lang/Object;

    .line 46
    .line 47
    instance-of v2, v0, Ljava/lang/Boolean;

    .line 48
    .line 49
    if-eqz v2, :cond_0

    .line 50
    .line 51
    check-cast v0, Ljava/lang/Boolean;

    .line 52
    .line 53
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 54
    .line 55
    .line 56
    move-result p1

    .line 57
    iput-boolean p1, p0, Loaz;->i:Z

    .line 58
    .line 59
    return v1

    .line 60
    :cond_0
    invoke-virtual {p1}, Lojj;->k()Z

    .line 61
    .line 62
    .line 63
    move-result v0

    .line 64
    if-nez v0, :cond_1

    .line 65
    .line 66
    iget-object v0, p0, Loaz;->c:Loaw;

    .line 67
    .line 68
    invoke-virtual {v0}, Loaw;->b()Z

    .line 69
    .line 70
    .line 71
    move-result v0

    .line 72
    if-eqz v0, :cond_a

    .line 73
    .line 74
    iget-wide v2, p1, Lojj;->j:J

    .line 75
    .line 76
    const-wide/16 v4, 0x0

    .line 77
    .line 78
    cmp-long p1, v2, v4

    .line 79
    .line 80
    if-lez p1, :cond_a

    .line 81
    .line 82
    invoke-virtual {p0}, Loaz;->t()V

    .line 83
    .line 84
    .line 85
    return v1

    .line 86
    :cond_1
    invoke-virtual {p1}, Lojj;->g()Lqey;

    .line 87
    .line 88
    .line 89
    move-result-object v0

    .line 90
    if-eqz v0, :cond_a

    .line 91
    .line 92
    invoke-virtual {p1}, Lojj;->a()I

    .line 93
    .line 94
    .line 95
    move-result v0

    .line 96
    sget-object v2, Lqfa;->a:Lqez;

    .line 97
    .line 98
    invoke-static {v0}, Lqez;->d(I)Z

    .line 99
    .line 100
    .line 101
    move-result v0

    .line 102
    if-nez v0, :cond_a

    .line 103
    .line 104
    iget-object v0, p1, Lojj;->a:Lqdz;

    .line 105
    .line 106
    invoke-virtual {p1}, Lojj;->g()Lqey;

    .line 107
    .line 108
    .line 109
    move-result-object v2

    .line 110
    iget-object v2, v2, Lqey;->e:Ljava/lang/Object;

    .line 111
    .line 112
    check-cast v2, Ljava/lang/String;

    .line 113
    .line 114
    sget-object v3, Lqdz;->a:Lqdz;

    .line 115
    .line 116
    const/4 v4, 0x0

    .line 117
    if-ne v0, v3, :cond_8

    .line 118
    .line 119
    iget-object v0, p0, Loaz;->e:Ljava/lang/String;

    .line 120
    .line 121
    if-eqz v0, :cond_3

    .line 122
    .line 123
    invoke-virtual {v0, v2}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 124
    .line 125
    .line 126
    move-result v0

    .line 127
    if-eqz v0, :cond_3

    .line 128
    .line 129
    iget-object p1, p0, Loaz;->f:Lycb;

    .line 130
    .line 131
    if-nez p1, :cond_2

    .line 132
    .line 133
    iget-object p1, p0, Loaz;->c:Loaw;

    .line 134
    .line 135
    invoke-virtual {p1}, Loaw;->b()Z

    .line 136
    .line 137
    .line 138
    move-result p1

    .line 139
    if-nez p1, :cond_2

    .line 140
    .line 141
    iget-boolean p1, p0, Loaz;->i:Z

    .line 142
    .line 143
    if-nez p1, :cond_2

    .line 144
    .line 145
    sget-object p1, Lnqi;->a:Lnqi;

    .line 146
    .line 147
    new-instance v0, Lnme;

    .line 148
    .line 149
    const/16 v1, 0xd

    .line 150
    .line 151
    invoke-direct {v0, p0, v1}, Lnme;-><init>(Ljava/lang/Object;I)V

    .line 152
    .line 153
    .line 154
    const-wide/16 v1, 0x12c

    .line 155
    .line 156
    sget-object v3, Ljava/util/concurrent/TimeUnit;->MILLISECONDS:Ljava/util/concurrent/TimeUnit;

    .line 157
    .line 158
    invoke-interface {p1, v0, v1, v2, v3}, Lycf;->a(Ljava/lang/Runnable;JLjava/util/concurrent/TimeUnit;)Lycd;

    .line 159
    .line 160
    .line 161
    move-result-object p1

    .line 162
    iput-object p1, p0, Loaz;->f:Lycb;

    .line 163
    .line 164
    :cond_2
    const/4 v1, 0x1

    .line 165
    goto :goto_2

    .line 166
    :cond_3
    iget-object v0, p0, Loaz;->c:Loaw;

    .line 167
    .line 168
    invoke-virtual {v0}, Loaw;->b()Z

    .line 169
    .line 170
    .line 171
    move-result v0

    .line 172
    if-eqz v0, :cond_5

    .line 173
    .line 174
    iget-object v0, p0, Loaz;->c:Loaw;

    .line 175
    .line 176
    iget-object v3, v0, Loaw;->f:Lcom/google/android/libraries/inputmethod/keyboard/widget/ScrollableCandidatesHolderView;

    .line 177
    .line 178
    invoke-virtual {v3}, Lcom/google/android/libraries/inputmethod/keyboard/widget/ScrollableCandidatesHolderView;->a()I

    .line 179
    .line 180
    .line 181
    move-result v3

    .line 182
    if-eqz v3, :cond_4

    .line 183
    .line 184
    invoke-virtual {p1}, Lojj;->g()Lqey;

    .line 185
    .line 186
    .line 187
    move-result-object v3

    .line 188
    if-eqz v3, :cond_4

    .line 189
    .line 190
    iget-object v3, v0, Loaw;->c:Lycb;

    .line 191
    .line 192
    invoke-interface {v3}, Lycb;->isDone()Z

    .line 193
    .line 194
    .line 195
    move-result v3

    .line 196
    if-eqz v3, :cond_4

    .line 197
    .line 198
    iget-object v0, v0, Loaw;->d:Lpqb;

    .line 199
    .line 200
    invoke-virtual {p1}, Lojj;->g()Lqey;

    .line 201
    .line 202
    .line 203
    move-result-object v3

    .line 204
    iget p1, p1, Lojj;->h:I

    .line 205
    .line 206
    and-int/lit16 p1, p1, -0xc2

    .line 207
    .line 208
    invoke-virtual {v0, v3, p1}, Lpqb;->a(Lqey;I)Z

    .line 209
    .line 210
    .line 211
    move-result p1

    .line 212
    goto :goto_0

    .line 213
    :cond_4
    move p1, v1

    .line 214
    :goto_0
    if-nez p1, :cond_6

    .line 215
    .line 216
    invoke-virtual {p0}, Loaz;->t()V

    .line 217
    .line 218
    .line 219
    goto :goto_1

    .line 220
    :cond_5
    move p1, v1

    .line 221
    :cond_6
    :goto_1
    if-nez p1, :cond_7

    .line 222
    .line 223
    invoke-direct {p0}, Loaz;->u()V

    .line 224
    .line 225
    .line 226
    iput-object v4, p0, Loaz;->e:Ljava/lang/String;

    .line 227
    .line 228
    invoke-static {v2}, Lobb;->a(Ljava/lang/Object;)Z

    .line 229
    .line 230
    .line 231
    move-result v0

    .line 232
    if-eqz v0, :cond_7

    .line 233
    .line 234
    invoke-virtual {p0, v2}, Loaz;->e(Ljava/lang/String;)Lwyx;

    .line 235
    .line 236
    .line 237
    move-result-object v0

    .line 238
    invoke-virtual {v0}, Lwyx;->isEmpty()Z

    .line 239
    .line 240
    .line 241
    move-result v0

    .line 242
    if-nez v0, :cond_7

    .line 243
    .line 244
    iput-object v2, p0, Loaz;->e:Ljava/lang/String;

    .line 245
    .line 246
    goto :goto_2

    .line 247
    :cond_7
    move v1, p1

    .line 248
    goto :goto_2

    .line 249
    :cond_8
    sget-object p1, Lqdz;->i:Lqdz;

    .line 250
    .line 251
    if-ne v0, p1, :cond_9

    .line 252
    .line 253
    iget-object p1, p0, Loaz;->e:Ljava/lang/String;

    .line 254
    .line 255
    if-eqz p1, :cond_a

    .line 256
    .line 257
    invoke-virtual {p1, v2}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 258
    .line 259
    .line 260
    move-result p1

    .line 261
    if-eqz p1, :cond_a

    .line 262
    .line 263
    iput-object v4, p0, Loaz;->e:Ljava/lang/String;

    .line 264
    .line 265
    invoke-direct {p0}, Loaz;->u()V

    .line 266
    .line 267
    .line 268
    goto :goto_2

    .line 269
    :cond_9
    invoke-virtual {v0}, Lqdz;->name()Ljava/lang/String;

    .line 270
    .line 271
    .line 272
    invoke-virtual {p0}, Loaz;->t()V

    .line 273
    .line 274
    .line 275
    :cond_a
    :goto_2
    return v1
.end method

.method public final n()Z
    .locals 0

    .line 1
    const/4 p0, 0x1

    .line 2
    return p0
.end method

.method public final t()V
    .locals 1

    .line 1
    invoke-direct {p0}, Loaz;->u()V

    .line 2
    .line 3
    .line 4
    iget-object v0, p0, Loaz;->c:Loaw;

    .line 5
    .line 6
    if-eqz v0, :cond_0

    .line 7
    .line 8
    invoke-virtual {v0}, Loaw;->k()Z

    .line 9
    .line 10
    .line 11
    :cond_0
    const/4 v0, 0x0

    .line 12
    iput-object v0, p0, Loaz;->e:Ljava/lang/String;

    .line 13
    .line 14
    return-void
.end method
