.class public final Lhhi;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lhhs;


# instance fields
.field public final a:Ljava/util/ArrayList;

.field public final b:Ljava/util/ArrayList;

.field public c:J

.field public d:J

.field public e:J

.field public f:I

.field public g:J

.field public final h:Lmqo;

.field public final i:Lcom/google/android/apps/inputmethod/libs/handwriting/keyboard/HandwritingOverlayView;

.field public j:Ljava/lang/Runnable;

.field public final k:Lmrd;

.field private final l:Ljava/util/ArrayList;

.field private m:I

.field private final n:Landroid/os/Handler;

.field private final o:Ljava/lang/Runnable;


# direct methods
.method public constructor <init>(Lmrd;Lmqo;Lcom/google/android/apps/inputmethod/libs/handwriting/keyboard/HandwritingOverlayView;)V
    .locals 3

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Ljava/util/ArrayList;

    .line 5
    .line 6
    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    .line 7
    .line 8
    .line 9
    iput-object v0, p0, Lhhi;->a:Ljava/util/ArrayList;

    .line 10
    .line 11
    new-instance v0, Ljava/util/ArrayList;

    .line 12
    .line 13
    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    .line 14
    .line 15
    .line 16
    iput-object v0, p0, Lhhi;->l:Ljava/util/ArrayList;

    .line 17
    .line 18
    new-instance v0, Ljava/util/ArrayList;

    .line 19
    .line 20
    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    .line 21
    .line 22
    .line 23
    iput-object v0, p0, Lhhi;->b:Ljava/util/ArrayList;

    .line 24
    .line 25
    const/16 v0, 0x1f4

    .line 26
    .line 27
    iput v0, p0, Lhhi;->m:I

    .line 28
    .line 29
    const-wide/16 v0, 0x1f4

    .line 30
    .line 31
    iput-wide v0, p0, Lhhi;->c:J

    .line 32
    .line 33
    const-wide/16 v0, 0x0

    .line 34
    .line 35
    iput-wide v0, p0, Lhhi;->d:J

    .line 36
    .line 37
    iput-wide v0, p0, Lhhi;->e:J

    .line 38
    .line 39
    const/4 v2, 0x0

    .line 40
    iput v2, p0, Lhhi;->f:I

    .line 41
    .line 42
    iput-wide v0, p0, Lhhi;->g:J

    .line 43
    .line 44
    new-instance v0, Landroid/os/Handler;

    .line 45
    .line 46
    invoke-direct {v0}, Landroid/os/Handler;-><init>()V

    .line 47
    .line 48
    .line 49
    iput-object v0, p0, Lhhi;->n:Landroid/os/Handler;

    .line 50
    .line 51
    new-instance v0, Lhex;

    .line 52
    .line 53
    const/4 v1, 0x7

    .line 54
    invoke-direct {v0, p0, v1}, Lhex;-><init>(Ljava/lang/Object;I)V

    .line 55
    .line 56
    .line 57
    iput-object v0, p0, Lhhi;->o:Ljava/lang/Runnable;

    .line 58
    .line 59
    iput-object p1, p0, Lhhi;->k:Lmrd;

    .line 60
    .line 61
    iput-object p2, p0, Lhhi;->h:Lmqo;

    .line 62
    .line 63
    iput-object p3, p0, Lhhi;->i:Lcom/google/android/apps/inputmethod/libs/handwriting/keyboard/HandwritingOverlayView;

    .line 64
    .line 65
    return-void
.end method

.method private final m()V
    .locals 2

    .line 1
    iget-object v0, p0, Lhhi;->n:Landroid/os/Handler;

    .line 2
    .line 3
    iget-object v1, p0, Lhhi;->o:Ljava/lang/Runnable;

    .line 4
    .line 5
    invoke-virtual {v0, v1}, Landroid/os/Handler;->removeCallbacks(Ljava/lang/Runnable;)V

    .line 6
    .line 7
    .line 8
    const-wide/16 v0, 0x0

    .line 9
    .line 10
    iput-wide v0, p0, Lhhi;->d:J

    .line 11
    .line 12
    iput-wide v0, p0, Lhhi;->e:J

    .line 13
    .line 14
    return-void
.end method

.method private static n(Lmqd;)Z
    .locals 2

    .line 1
    invoke-virtual {p0}, Lmqd;->f()F

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    invoke-virtual {p0}, Lmqd;->a()F

    .line 6
    .line 7
    .line 8
    move-result v1

    .line 9
    cmpl-float v0, v0, v1

    .line 10
    .line 11
    if-gez v0, :cond_0

    .line 12
    .line 13
    invoke-virtual {p0}, Lmqd;->d()F

    .line 14
    .line 15
    .line 16
    move-result v0

    .line 17
    invoke-virtual {p0}, Lmqd;->e()F

    .line 18
    .line 19
    .line 20
    move-result p0

    .line 21
    cmpl-float p0, v0, p0

    .line 22
    .line 23
    if-gez p0, :cond_0

    .line 24
    .line 25
    const/4 p0, 0x0

    .line 26
    goto :goto_0

    .line 27
    :cond_0
    const/4 p0, 0x1

    .line 28
    :goto_0
    return p0
.end method


# virtual methods
.method public final a()V
    .locals 1

    .line 1
    invoke-direct {p0}, Lhhi;->m()V

    .line 2
    .line 3
    .line 4
    iget-object v0, p0, Lhhi;->a:Ljava/util/ArrayList;

    .line 5
    .line 6
    invoke-virtual {v0}, Ljava/util/ArrayList;->clear()V

    .line 7
    .line 8
    .line 9
    iget-object v0, p0, Lhhi;->l:Ljava/util/ArrayList;

    .line 10
    .line 11
    invoke-virtual {v0}, Ljava/util/ArrayList;->clear()V

    .line 12
    .line 13
    .line 14
    iget-object p0, p0, Lhhi;->b:Ljava/util/ArrayList;

    .line 15
    .line 16
    invoke-virtual {p0}, Ljava/util/ArrayList;->clear()V

    .line 17
    .line 18
    .line 19
    return-void
.end method

.method public final b()V
    .locals 0

    .line 1
    invoke-direct {p0}, Lhhi;->m()V

    .line 2
    .line 3
    .line 4
    return-void
.end method

.method public final c(Lmqo;)V
    .locals 4

    .line 1
    iget-object v0, p0, Lhhi;->a:Ljava/util/ArrayList;

    .line 2
    .line 3
    const/16 v1, 0xff

    .line 4
    .line 5
    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 6
    .line 7
    .line 8
    move-result-object v1

    .line 9
    invoke-virtual {v0, v1}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 10
    .line 11
    .line 12
    invoke-static {}, Ljava/lang/System;->currentTimeMillis()J

    .line 13
    .line 14
    .line 15
    move-result-wide v1

    .line 16
    iput-wide v1, p0, Lhhi;->d:J

    .line 17
    .line 18
    invoke-static {}, Ljava/lang/System;->currentTimeMillis()J

    .line 19
    .line 20
    .line 21
    const-wide/16 v1, 0x0

    .line 22
    .line 23
    iput-wide v1, p0, Lhhi;->e:J

    .line 24
    .line 25
    invoke-virtual {p0, v1, v2}, Lhhi;->h(J)V

    .line 26
    .line 27
    .line 28
    invoke-static {}, Ljava/lang/System;->currentTimeMillis()J

    .line 29
    .line 30
    .line 31
    move-result-wide v1

    .line 32
    iput-wide v1, p0, Lhhi;->g:J

    .line 33
    .line 34
    invoke-virtual {p1}, Lmqo;->size()I

    .line 35
    .line 36
    .line 37
    move-result v1

    .line 38
    const/4 v2, 0x1

    .line 39
    if-le v1, v2, :cond_1

    .line 40
    .line 41
    invoke-virtual {v0}, Ljava/util/ArrayList;->size()I

    .line 42
    .line 43
    .line 44
    move-result v1

    .line 45
    add-int/lit8 v1, v1, -0x2

    .line 46
    .line 47
    invoke-virtual {v0}, Ljava/util/ArrayList;->size()I

    .line 48
    .line 49
    .line 50
    move-result v0

    .line 51
    const/4 v2, -0x1

    .line 52
    add-int/2addr v0, v2

    .line 53
    invoke-virtual {p1, v1}, Lmqo;->get(I)Ljava/lang/Object;

    .line 54
    .line 55
    .line 56
    move-result-object v3

    .line 57
    check-cast v3, Lmqn;

    .line 58
    .line 59
    invoke-virtual {v3}, Lmqn;->a()I

    .line 60
    .line 61
    .line 62
    move-result v3

    .line 63
    if-eqz v3, :cond_0

    .line 64
    .line 65
    invoke-virtual {p1, v0}, Lmqo;->get(I)Ljava/lang/Object;

    .line 66
    .line 67
    .line 68
    move-result-object v3

    .line 69
    check-cast v3, Lmqn;

    .line 70
    .line 71
    invoke-virtual {v3}, Lmqn;->a()I

    .line 72
    .line 73
    .line 74
    move-result v3

    .line 75
    if-eqz v3, :cond_0

    .line 76
    .line 77
    invoke-virtual {p1, v0}, Lmqo;->get(I)Ljava/lang/Object;

    .line 78
    .line 79
    .line 80
    move-result-object v0

    .line 81
    check-cast v0, Lmqn;

    .line 82
    .line 83
    invoke-virtual {v0}, Lmqn;->c()Lmqm;

    .line 84
    .line 85
    .line 86
    move-result-object v0

    .line 87
    iget-wide v2, v0, Lmqm;->c:J

    .line 88
    .line 89
    invoke-virtual {p1, v1}, Lmqo;->get(I)Ljava/lang/Object;

    .line 90
    .line 91
    .line 92
    move-result-object p1

    .line 93
    check-cast p1, Lmqn;

    .line 94
    .line 95
    invoke-virtual {p1}, Lmqn;->d()Lmqm;

    .line 96
    .line 97
    .line 98
    move-result-object p1

    .line 99
    iget-wide v0, p1, Lmqm;->c:J

    .line 100
    .line 101
    sub-long/2addr v2, v0

    .line 102
    long-to-int v2, v2

    .line 103
    :cond_0
    iget p1, p0, Lhhi;->m:I

    .line 104
    .line 105
    mul-int/lit8 v0, p1, 0x3

    .line 106
    .line 107
    if-gt v2, v0, :cond_1

    .line 108
    .line 109
    int-to-float p1, p1

    .line 110
    int-to-float v0, v2

    .line 111
    const v1, 0x3f333333    # 0.7f

    .line 112
    .line 113
    .line 114
    mul-float/2addr p1, v1

    .line 115
    const v1, 0x3e99999a    # 0.3f

    .line 116
    .line 117
    .line 118
    mul-float/2addr v0, v1

    .line 119
    add-float/2addr p1, v0

    .line 120
    float-to-int p1, p1

    .line 121
    iput p1, p0, Lhhi;->m:I

    .line 122
    .line 123
    :cond_1
    return-void
.end method

.method public final d(I)V
    .locals 2

    .line 1
    int-to-long v0, p1

    .line 2
    iput-wide v0, p0, Lhhi;->c:J

    .line 3
    .line 4
    return-void
.end method

.method public final e(Ljava/lang/Runnable;)V
    .locals 0

    .line 1
    iput-object p1, p0, Lhhi;->j:Ljava/lang/Runnable;

    .line 2
    .line 3
    return-void
.end method

.method public final synthetic f(I)V
    .locals 0

    .line 1
    return-void
.end method

.method public final synthetic g(Landroid/graphics/Point;)V
    .locals 0

    .line 1
    return-void
.end method

.method public final h(J)V
    .locals 1

    .line 1
    iget-object v0, p0, Lhhi;->n:Landroid/os/Handler;

    .line 2
    .line 3
    iget-object p0, p0, Lhhi;->o:Ljava/lang/Runnable;

    .line 4
    .line 5
    invoke-virtual {v0, p0, p1, p2}, Landroid/os/Handler;->postDelayed(Ljava/lang/Runnable;J)Z

    .line 6
    .line 7
    .line 8
    return-void
.end method

.method public final synthetic i(Z)V
    .locals 0

    .line 1
    return-void
.end method

.method public final j([ILmqo;Lwyx;)V
    .locals 6

    .line 1
    if-eqz p1, :cond_10

    .line 2
    .line 3
    iget-object v0, p0, Lhhi;->l:Ljava/util/ArrayList;

    .line 4
    .line 5
    invoke-virtual {v0}, Ljava/util/ArrayList;->clear()V

    .line 6
    .line 7
    .line 8
    const/4 v1, 0x0

    .line 9
    move v2, v1

    .line 10
    :goto_0
    array-length v3, p1

    .line 11
    if-ge v2, v3, :cond_0

    .line 12
    .line 13
    aget v3, p1, v2

    .line 14
    .line 15
    if-lez v3, :cond_0

    .line 16
    .line 17
    invoke-static {v3}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 18
    .line 19
    .line 20
    move-result-object v3

    .line 21
    invoke-virtual {v0, v3}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 22
    .line 23
    .line 24
    add-int/lit8 v2, v2, 0x1

    .line 25
    .line 26
    goto :goto_0

    .line 27
    :cond_0
    invoke-virtual {v0}, Ljava/util/ArrayList;->isEmpty()Z

    .line 28
    .line 29
    .line 30
    move-result p1

    .line 31
    if-eqz p1, :cond_1

    .line 32
    .line 33
    invoke-virtual {p2}, Lmqo;->size()I

    .line 34
    .line 35
    .line 36
    move-result p1

    .line 37
    invoke-static {p1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 38
    .line 39
    .line 40
    move-result-object p1

    .line 41
    invoke-virtual {v0, p1}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 42
    .line 43
    .line 44
    :cond_1
    invoke-virtual {v0}, Ljava/util/ArrayList;->isEmpty()Z

    .line 45
    .line 46
    .line 47
    move-result p1

    .line 48
    if-nez p1, :cond_2

    .line 49
    .line 50
    invoke-virtual {v0}, Ljava/util/ArrayList;->size()I

    .line 51
    .line 52
    .line 53
    move-result p1

    .line 54
    add-int/lit8 p1, p1, -0x1

    .line 55
    .line 56
    invoke-virtual {v0, p1}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 57
    .line 58
    .line 59
    move-result-object p1

    .line 60
    check-cast p1, Ljava/lang/Integer;

    .line 61
    .line 62
    invoke-virtual {p1}, Ljava/lang/Integer;->intValue()I

    .line 63
    .line 64
    .line 65
    move-result p1

    .line 66
    invoke-virtual {p2}, Lmqo;->size()I

    .line 67
    .line 68
    .line 69
    move-result v2

    .line 70
    if-le p1, v2, :cond_2

    .line 71
    .line 72
    invoke-virtual {v0}, Ljava/util/ArrayList;->clear()V

    .line 73
    .line 74
    .line 75
    invoke-virtual {p2}, Lmqo;->size()I

    .line 76
    .line 77
    .line 78
    move-result p1

    .line 79
    invoke-static {p1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 80
    .line 81
    .line 82
    move-result-object p1

    .line 83
    invoke-virtual {v0, p1}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 84
    .line 85
    .line 86
    :cond_2
    invoke-virtual {v0}, Ljava/util/ArrayList;->size()I

    .line 87
    .line 88
    .line 89
    move-result p1

    .line 90
    iget-object p0, p0, Lhhi;->b:Ljava/util/ArrayList;

    .line 91
    .line 92
    const/4 v2, 0x1

    .line 93
    if-eq p1, v2, :cond_f

    .line 94
    .line 95
    invoke-virtual {p0}, Ljava/util/ArrayList;->clear()V

    .line 96
    .line 97
    .line 98
    new-instance p1, Ljava/util/ArrayList;

    .line 99
    .line 100
    invoke-direct {p1}, Ljava/util/ArrayList;-><init>()V

    .line 101
    .line 102
    .line 103
    move p2, v1

    .line 104
    :goto_1
    invoke-virtual {v0}, Ljava/util/ArrayList;->size()I

    .line 105
    .line 106
    .line 107
    move-result v2

    .line 108
    if-ge p2, v2, :cond_6

    .line 109
    .line 110
    if-nez p2, :cond_3

    .line 111
    .line 112
    move v2, v1

    .line 113
    goto :goto_2

    .line 114
    :cond_3
    add-int/lit8 v2, p2, -0x1

    .line 115
    .line 116
    invoke-virtual {v0, v2}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 117
    .line 118
    .line 119
    move-result-object v2

    .line 120
    check-cast v2, Ljava/lang/Integer;

    .line 121
    .line 122
    invoke-virtual {v2}, Ljava/lang/Integer;->intValue()I

    .line 123
    .line 124
    .line 125
    move-result v2

    .line 126
    :goto_2
    invoke-virtual {v0, p2}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 127
    .line 128
    .line 129
    move-result-object v3

    .line 130
    check-cast v3, Ljava/lang/Integer;

    .line 131
    .line 132
    invoke-virtual {v3}, Ljava/lang/Integer;->intValue()I

    .line 133
    .line 134
    .line 135
    move-result v3

    .line 136
    invoke-virtual {p3}, Lwyx;->size()I

    .line 137
    .line 138
    .line 139
    move-result v4

    .line 140
    invoke-static {v2, v1, v4}, Lbou;->r(III)I

    .line 141
    .line 142
    .line 143
    move-result v2

    .line 144
    invoke-virtual {p3}, Lwyx;->size()I

    .line 145
    .line 146
    .line 147
    move-result v4

    .line 148
    invoke-static {v3, v1, v4}, Lbou;->r(III)I

    .line 149
    .line 150
    .line 151
    move-result v3

    .line 152
    new-instance v4, Lmqd;

    .line 153
    .line 154
    invoke-direct {v4}, Lmqd;-><init>()V

    .line 155
    .line 156
    .line 157
    :goto_3
    if-ge v2, v3, :cond_5

    .line 158
    .line 159
    invoke-static {v4}, Lhhi;->n(Lmqd;)Z

    .line 160
    .line 161
    .line 162
    move-result v5

    .line 163
    if-eqz v5, :cond_4

    .line 164
    .line 165
    invoke-virtual {p3, v2}, Lwyx;->get(I)Ljava/lang/Object;

    .line 166
    .line 167
    .line 168
    move-result-object v4

    .line 169
    check-cast v4, Lmqd;

    .line 170
    .line 171
    goto :goto_4

    .line 172
    :cond_4
    invoke-virtual {p3, v2}, Lwyx;->get(I)Ljava/lang/Object;

    .line 173
    .line 174
    .line 175
    move-result-object v5

    .line 176
    check-cast v5, Lmqd;

    .line 177
    .line 178
    invoke-virtual {v4, v5}, Lmqd;->g(Lmqd;)Lmqd;

    .line 179
    .line 180
    .line 181
    move-result-object v4

    .line 182
    :goto_4
    add-int/lit8 v2, v2, 0x1

    .line 183
    .line 184
    goto :goto_3

    .line 185
    :cond_5
    invoke-virtual {p1, v4}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 186
    .line 187
    .line 188
    add-int/lit8 p2, p2, 0x1

    .line 189
    .line 190
    goto :goto_1

    .line 191
    :cond_6
    new-instance p2, Lmqd;

    .line 192
    .line 193
    invoke-direct {p2}, Lmqd;-><init>()V

    .line 194
    .line 195
    .line 196
    invoke-virtual {p1}, Ljava/util/ArrayList;->size()I

    .line 197
    .line 198
    .line 199
    move-result p3

    .line 200
    :goto_5
    if-ge v1, p3, :cond_e

    .line 201
    .line 202
    invoke-virtual {p1, v1}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 203
    .line 204
    .line 205
    move-result-object v2

    .line 206
    check-cast v2, Lmqd;

    .line 207
    .line 208
    invoke-static {p2}, Lhhi;->n(Lmqd;)Z

    .line 209
    .line 210
    .line 211
    move-result v3

    .line 212
    if-nez v3, :cond_d

    .line 213
    .line 214
    invoke-virtual {v2}, Lmqd;->f()F

    .line 215
    .line 216
    .line 217
    move-result v3

    .line 218
    invoke-virtual {p2}, Lmqd;->a()F

    .line 219
    .line 220
    .line 221
    move-result v4

    .line 222
    cmpl-float v3, v3, v4

    .line 223
    .line 224
    if-gtz v3, :cond_a

    .line 225
    .line 226
    invoke-virtual {v2}, Lmqd;->a()F

    .line 227
    .line 228
    .line 229
    move-result v3

    .line 230
    invoke-virtual {p2}, Lmqd;->f()F

    .line 231
    .line 232
    .line 233
    move-result v4

    .line 234
    cmpg-float v3, v3, v4

    .line 235
    .line 236
    if-ltz v3, :cond_a

    .line 237
    .line 238
    invoke-virtual {v2}, Lmqd;->d()F

    .line 239
    .line 240
    .line 241
    move-result v3

    .line 242
    invoke-virtual {p2}, Lmqd;->e()F

    .line 243
    .line 244
    .line 245
    move-result v4

    .line 246
    cmpl-float v3, v3, v4

    .line 247
    .line 248
    if-gtz v3, :cond_a

    .line 249
    .line 250
    invoke-virtual {v2}, Lmqd;->e()F

    .line 251
    .line 252
    .line 253
    move-result v3

    .line 254
    invoke-virtual {p2}, Lmqd;->d()F

    .line 255
    .line 256
    .line 257
    move-result v4

    .line 258
    cmpg-float v3, v3, v4

    .line 259
    .line 260
    if-ltz v3, :cond_a

    .line 261
    .line 262
    iget-object v3, v2, Lmqd;->a:[F

    .line 263
    .line 264
    new-instance v4, Lmqd;

    .line 265
    .line 266
    invoke-direct {v4, v3}, Lmqd;-><init>([F)V

    .line 267
    .line 268
    .line 269
    invoke-virtual {p2}, Lmqd;->f()F

    .line 270
    .line 271
    .line 272
    move-result v3

    .line 273
    invoke-virtual {v4}, Lmqd;->f()F

    .line 274
    .line 275
    .line 276
    move-result v5

    .line 277
    cmpl-float v3, v3, v5

    .line 278
    .line 279
    if-lez v3, :cond_7

    .line 280
    .line 281
    invoke-virtual {p2}, Lmqd;->f()F

    .line 282
    .line 283
    .line 284
    move-result v3

    .line 285
    invoke-virtual {v4, v3}, Lmqd;->l(F)V

    .line 286
    .line 287
    .line 288
    :cond_7
    invoke-virtual {p2}, Lmqd;->a()F

    .line 289
    .line 290
    .line 291
    move-result v3

    .line 292
    invoke-virtual {v4}, Lmqd;->a()F

    .line 293
    .line 294
    .line 295
    move-result v5

    .line 296
    cmpg-float v3, v3, v5

    .line 297
    .line 298
    if-gez v3, :cond_8

    .line 299
    .line 300
    invoke-virtual {p2}, Lmqd;->a()F

    .line 301
    .line 302
    .line 303
    move-result v3

    .line 304
    invoke-virtual {v4, v3}, Lmqd;->i(F)V

    .line 305
    .line 306
    .line 307
    :cond_8
    invoke-virtual {p2}, Lmqd;->d()F

    .line 308
    .line 309
    .line 310
    move-result v3

    .line 311
    invoke-virtual {v4}, Lmqd;->d()F

    .line 312
    .line 313
    .line 314
    move-result v5

    .line 315
    cmpl-float v3, v3, v5

    .line 316
    .line 317
    if-lez v3, :cond_9

    .line 318
    .line 319
    invoke-virtual {p2}, Lmqd;->d()F

    .line 320
    .line 321
    .line 322
    move-result v3

    .line 323
    invoke-virtual {v4, v3}, Lmqd;->j(F)V

    .line 324
    .line 325
    .line 326
    :cond_9
    invoke-virtual {p2}, Lmqd;->e()F

    .line 327
    .line 328
    .line 329
    move-result v3

    .line 330
    invoke-virtual {v4}, Lmqd;->e()F

    .line 331
    .line 332
    .line 333
    move-result v5

    .line 334
    cmpg-float v3, v3, v5

    .line 335
    .line 336
    if-gez v3, :cond_b

    .line 337
    .line 338
    invoke-virtual {p2}, Lmqd;->e()F

    .line 339
    .line 340
    .line 341
    move-result v3

    .line 342
    invoke-virtual {v4, v3}, Lmqd;->k(F)V

    .line 343
    .line 344
    .line 345
    goto :goto_6

    .line 346
    :cond_a
    new-instance v4, Lmqd;

    .line 347
    .line 348
    const/4 v3, 0x4

    .line 349
    new-array v3, v3, [F

    .line 350
    .line 351
    fill-array-data v3, :array_0

    .line 352
    .line 353
    .line 354
    invoke-direct {v4, v3}, Lmqd;-><init>([F)V

    .line 355
    .line 356
    .line 357
    :cond_b
    :goto_6
    invoke-static {v4}, Lhhi;->n(Lmqd;)Z

    .line 358
    .line 359
    .line 360
    move-result v3

    .line 361
    if-eqz v3, :cond_c

    .line 362
    .line 363
    invoke-virtual {p2, v2}, Lmqd;->g(Lmqd;)Lmqd;

    .line 364
    .line 365
    .line 366
    move-result-object p2

    .line 367
    goto :goto_7

    .line 368
    :cond_c
    add-int/lit8 p2, v1, -0x1

    .line 369
    .line 370
    invoke-virtual {v0, p2}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 371
    .line 372
    .line 373
    move-result-object p2

    .line 374
    check-cast p2, Ljava/lang/Integer;

    .line 375
    .line 376
    invoke-virtual {p0, p2}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 377
    .line 378
    .line 379
    :cond_d
    move-object p2, v2

    .line 380
    :goto_7
    add-int/lit8 v1, v1, 0x1

    .line 381
    .line 382
    goto/16 :goto_5

    .line 383
    .line 384
    :cond_e
    invoke-virtual {v0}, Ljava/util/ArrayList;->size()I

    .line 385
    .line 386
    .line 387
    move-result p1

    .line 388
    add-int/lit8 p1, p1, -0x1

    .line 389
    .line 390
    invoke-virtual {v0, p1}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 391
    .line 392
    .line 393
    move-result-object p1

    .line 394
    check-cast p1, Ljava/lang/Integer;

    .line 395
    .line 396
    invoke-virtual {p0, p1}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 397
    .line 398
    .line 399
    goto :goto_8

    .line 400
    :cond_f
    invoke-virtual {p0}, Ljava/util/ArrayList;->clear()V

    .line 401
    .line 402
    .line 403
    invoke-virtual {p2}, Lmqo;->size()I

    .line 404
    .line 405
    .line 406
    move-result p1

    .line 407
    invoke-static {p1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 408
    .line 409
    .line 410
    move-result-object p1

    .line 411
    invoke-virtual {p0, p1}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 412
    .line 413
    .line 414
    :cond_10
    :goto_8
    return-void

    .line 415
    :array_0
    .array-data 4
        0x0
        0x0
        0x0
        0x0
    .end array-data
.end method

.method public final k()Z
    .locals 2

    .line 1
    iget-object p0, p0, Lhhi;->a:Ljava/util/ArrayList;

    .line 2
    .line 3
    invoke-virtual {p0}, Ljava/util/ArrayList;->isEmpty()Z

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    const/4 v1, 0x0

    .line 8
    if-nez v0, :cond_0

    .line 9
    .line 10
    invoke-virtual {p0}, Ljava/util/ArrayList;->size()I

    .line 11
    .line 12
    .line 13
    move-result v0

    .line 14
    add-int/lit8 v0, v0, -0x1

    .line 15
    .line 16
    invoke-virtual {p0, v0}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 17
    .line 18
    .line 19
    move-result-object p0

    .line 20
    check-cast p0, Ljava/lang/Integer;

    .line 21
    .line 22
    invoke-virtual {p0}, Ljava/lang/Integer;->intValue()I

    .line 23
    .line 24
    .line 25
    move-result p0

    .line 26
    if-lez p0, :cond_0

    .line 27
    .line 28
    const/4 v1, 0x1

    .line 29
    :cond_0
    return v1
.end method

.method public final l()Z
    .locals 0

    .line 1
    invoke-virtual {p0}, Lhhi;->k()Z

    .line 2
    .line 3
    .line 4
    move-result p0

    .line 5
    return p0
.end method

.method public final synthetic onAccessibilityStateChanged(Z)V
    .locals 0

    .line 1
    return-void
.end method
