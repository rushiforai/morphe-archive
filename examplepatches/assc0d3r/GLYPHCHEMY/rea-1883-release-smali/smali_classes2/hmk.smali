.class public abstract Lhmk;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/lang/AutoCloseable;


# instance fields
.field public a:Lcom/google/android/apps/inputmethod/libs/hmmgesture/HmmGestureDecoder;

.field public b:Lhlg;

.field protected c:Z

.field public final d:Landroid/content/Context;

.field protected final e:Lqzm;

.field protected final f:Lpae;

.field private g:Z

.field private h:Z

.field private i:Z

.field private j:Lzdi;


# direct methods
.method public constructor <init>(Landroid/content/Context;Lpae;Lqzm;)V
    .locals 1

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    const/4 v0, 0x1

    .line 5
    iput-boolean v0, p0, Lhmk;->h:Z

    .line 6
    .line 7
    const/4 v0, 0x0

    .line 8
    iput-object v0, p0, Lhmk;->j:Lzdi;

    .line 9
    .line 10
    iput-object p1, p0, Lhmk;->d:Landroid/content/Context;

    .line 11
    .line 12
    iput-object p2, p0, Lhmk;->f:Lpae;

    .line 13
    .line 14
    iput-object p3, p0, Lhmk;->e:Lqzm;

    .line 15
    .line 16
    return-void
.end method


# virtual methods
.method protected abstract a(Lqhw;)Lcom/google/android/apps/inputmethod/libs/hmmgesture/HmmGestureDecoder;
.end method

.method public final b()V
    .locals 1

    .line 1
    iget-object v0, p0, Lhmk;->a:Lcom/google/android/apps/inputmethod/libs/hmmgesture/HmmGestureDecoder;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-virtual {v0}, Lcom/google/android/apps/inputmethod/libs/hmmgesture/HmmGestureDecoder;->close()V

    .line 6
    .line 7
    .line 8
    const/4 v0, 0x0

    .line 9
    iput-object v0, p0, Lhmk;->a:Lcom/google/android/apps/inputmethod/libs/hmmgesture/HmmGestureDecoder;

    .line 10
    .line 11
    :cond_0
    return-void
.end method

.method public c()V
    .locals 3

    .line 1
    iget-object v0, p0, Lhmk;->e:Lqzm;

    .line 2
    .line 3
    invoke-virtual {p0, v0}, Lhmk;->j(Lqzm;)Z

    .line 4
    .line 5
    .line 6
    move-result v1

    .line 7
    iput-boolean v1, p0, Lhmk;->c:Z

    .line 8
    .line 9
    invoke-virtual {p0, v0}, Lhmk;->i(Lqzm;)Z

    .line 10
    .line 11
    .line 12
    move-result v1

    .line 13
    iput-boolean v1, p0, Lhmk;->i:Z

    .line 14
    .line 15
    invoke-virtual {p0}, Lhmk;->b()V

    .line 16
    .line 17
    .line 18
    const v1, 0x7f140946

    .line 19
    .line 20
    .line 21
    const/4 v2, 0x0

    .line 22
    invoke-virtual {v0, v1, v2}, Lcgm;->x(IZ)Z

    .line 23
    .line 24
    .line 25
    move-result v0

    .line 26
    if-eqz v0, :cond_0

    .line 27
    .line 28
    sget-object v0, Lqlr;->a:Lomh;

    .line 29
    .line 30
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 31
    .line 32
    .line 33
    move-result-object v0

    .line 34
    check-cast v0, Ljava/lang/Boolean;

    .line 35
    .line 36
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 37
    .line 38
    .line 39
    move-result v0

    .line 40
    if-eqz v0, :cond_0

    .line 41
    .line 42
    iget-object v0, p0, Lhmk;->f:Lpae;

    .line 43
    .line 44
    invoke-interface {v0}, Lpae;->an()Lqhw;

    .line 45
    .line 46
    .line 47
    move-result-object v0

    .line 48
    invoke-virtual {p0, v0}, Lhmk;->a(Lqhw;)Lcom/google/android/apps/inputmethod/libs/hmmgesture/HmmGestureDecoder;

    .line 49
    .line 50
    .line 51
    move-result-object v0

    .line 52
    iput-object v0, p0, Lhmk;->a:Lcom/google/android/apps/inputmethod/libs/hmmgesture/HmmGestureDecoder;

    .line 53
    .line 54
    iget-object p0, p0, Lhmk;->j:Lzdi;

    .line 55
    .line 56
    if-eqz p0, :cond_0

    .line 57
    .line 58
    const/16 v1, 0x1a

    .line 59
    .line 60
    invoke-virtual {v0, v1, p0}, Lcom/google/android/apps/inputmethod/libs/hmmgesture/HmmGestureDecoder;->b(ILzdi;)V

    .line 61
    .line 62
    .line 63
    :cond_0
    return-void
.end method

.method public final close()V
    .locals 0

    .line 1
    invoke-virtual {p0}, Lhmk;->b()V

    .line 2
    .line 3
    .line 4
    return-void
.end method

.method protected d(Z)V
    .locals 0

    .line 1
    return-void
.end method

.method protected e()V
    .locals 0

    .line 1
    return-void
.end method

.method public f()V
    .locals 1

    .line 1
    const/4 v0, 0x0

    .line 2
    iput-boolean v0, p0, Lhmk;->g:Z

    .line 3
    .line 4
    iget-object p0, p0, Lhmk;->a:Lcom/google/android/apps/inputmethod/libs/hmmgesture/HmmGestureDecoder;

    .line 5
    .line 6
    if-eqz p0, :cond_0

    .line 7
    .line 8
    invoke-virtual {p0}, Lcom/google/android/apps/inputmethod/libs/hmmgesture/HmmGestureDecoder;->a()V

    .line 9
    .line 10
    .line 11
    :cond_0
    return-void
.end method

.method protected g(Lcom/google/android/apps/inputmethod/libs/hmmgesture/HmmGestureDecoder;Lzdi;)V
    .locals 0

    .line 1
    const/16 p0, 0x1a

    .line 2
    .line 3
    invoke-virtual {p1, p0, p2}, Lcom/google/android/apps/inputmethod/libs/hmmgesture/HmmGestureDecoder;->b(ILzdi;)V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final h(Lojj;)Z
    .locals 17

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v1, p1

    .line 4
    .line 5
    iget-object v2, v1, Lojj;->b:[Lqey;

    .line 6
    .line 7
    const/4 v3, 0x0

    .line 8
    aget-object v4, v2, v3

    .line 9
    .line 10
    iget v5, v4, Lqey;->c:I

    .line 11
    .line 12
    const/4 v6, 0x1

    .line 13
    const/16 v7, -0x273c

    .line 14
    .line 15
    if-ne v5, v7, :cond_0

    .line 16
    .line 17
    iget-object v1, v4, Lqey;->e:Ljava/lang/Object;

    .line 18
    .line 19
    check-cast v1, Lzdi;

    .line 20
    .line 21
    iput-object v1, v0, Lhmk;->j:Lzdi;

    .line 22
    .line 23
    iget-object v2, v0, Lhmk;->a:Lcom/google/android/apps/inputmethod/libs/hmmgesture/HmmGestureDecoder;

    .line 24
    .line 25
    if-eqz v2, :cond_e

    .line 26
    .line 27
    invoke-virtual {v0, v2, v1}, Lhmk;->g(Lcom/google/android/apps/inputmethod/libs/hmmgesture/HmmGestureDecoder;Lzdi;)V

    .line 28
    .line 29
    .line 30
    goto/16 :goto_4

    .line 31
    .line 32
    :cond_0
    iget-object v4, v0, Lhmk;->a:Lcom/google/android/apps/inputmethod/libs/hmmgesture/HmmGestureDecoder;

    .line 33
    .line 34
    if-eqz v4, :cond_f

    .line 35
    .line 36
    array-length v2, v2

    .line 37
    if-ne v2, v6, :cond_f

    .line 38
    .line 39
    const/16 v2, -0x272c

    .line 40
    .line 41
    const/16 v4, -0x272d

    .line 42
    .line 43
    if-eq v5, v2, :cond_1

    .line 44
    .line 45
    if-eq v5, v4, :cond_1

    .line 46
    .line 47
    if-ne v5, v7, :cond_f

    .line 48
    .line 49
    :cond_1
    iget-object v2, v0, Lhmk;->f:Lpae;

    .line 50
    .line 51
    invoke-interface {v2}, Lpae;->Q()Z

    .line 52
    .line 53
    .line 54
    move-result v5

    .line 55
    if-eqz v5, :cond_e

    .line 56
    .line 57
    iget-boolean v5, v0, Lhmk;->i:Z

    .line 58
    .line 59
    if-eqz v5, :cond_2

    .line 60
    .line 61
    iget-object v5, v0, Lhmk;->b:Lhlg;

    .line 62
    .line 63
    check-cast v5, Lhko;

    .line 64
    .line 65
    iget-boolean v5, v5, Lhko;->g:Z

    .line 66
    .line 67
    if-eqz v5, :cond_2

    .line 68
    .line 69
    iget-boolean v5, v0, Lhmk;->g:Z

    .line 70
    .line 71
    if-nez v5, :cond_2

    .line 72
    .line 73
    invoke-interface {v2}, Lpae;->ah()V

    .line 74
    .line 75
    .line 76
    :cond_2
    iget-boolean v5, v0, Lhmk;->h:Z

    .line 77
    .line 78
    if-eqz v5, :cond_3

    .line 79
    .line 80
    iget-object v5, v0, Lhmk;->a:Lcom/google/android/apps/inputmethod/libs/hmmgesture/HmmGestureDecoder;

    .line 81
    .line 82
    invoke-virtual {v5}, Lcom/google/android/apps/inputmethod/libs/hmmgesture/HmmGestureDecoder;->a()V

    .line 83
    .line 84
    .line 85
    iput-boolean v3, v0, Lhmk;->h:Z

    .line 86
    .line 87
    :cond_3
    iget-object v5, v0, Lhmk;->a:Lcom/google/android/apps/inputmethod/libs/hmmgesture/HmmGestureDecoder;

    .line 88
    .line 89
    iget-object v7, v1, Lojj;->b:[Lqey;

    .line 90
    .line 91
    aget-object v7, v7, v3

    .line 92
    .line 93
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtime()J

    .line 94
    .line 95
    .line 96
    move-result-wide v8

    .line 97
    iget-object v7, v7, Lqey;->e:Ljava/lang/Object;

    .line 98
    .line 99
    check-cast v7, Lzjy;

    .line 100
    .line 101
    sget-boolean v10, Lcom/google/android/apps/inputmethod/libs/hmmgesture/JniUtil;->a:Z

    .line 102
    .line 103
    const-wide/16 v11, 0x0

    .line 104
    .line 105
    if-eqz v10, :cond_4

    .line 106
    .line 107
    iget-object v10, v5, Lcom/google/android/apps/inputmethod/libs/hmmgesture/HmmGestureDecoder;->a:Lnjw;

    .line 108
    .line 109
    invoke-virtual {v10}, Lnjw;->a()J

    .line 110
    .line 111
    .line 112
    move-result-wide v13

    .line 113
    invoke-virtual {v7}, Laavp;->j()[B

    .line 114
    .line 115
    .line 116
    move-result-object v7

    .line 117
    invoke-static {v13, v14, v7}, Lcom/google/android/apps/inputmethod/libs/hmmgesture/HmmGestureDecoder;->nativeDecode(J[B)J

    .line 118
    .line 119
    .line 120
    move-result-wide v13

    .line 121
    goto :goto_0

    .line 122
    :cond_4
    move-wide v13, v11

    .line 123
    :goto_0
    iget-object v5, v5, Lcom/google/android/apps/inputmethod/libs/hmmgesture/HmmGestureDecoder;->b:Lqhw;

    .line 124
    .line 125
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtime()J

    .line 126
    .line 127
    .line 128
    move-result-wide v15

    .line 129
    sub-long v8, v15, v8

    .line 130
    .line 131
    sget-object v7, Lhlc;->b:Lhlc;

    .line 132
    .line 133
    invoke-interface {v5, v7, v8, v9}, Lqhw;->p(Lqif;J)V

    .line 134
    .line 135
    .line 136
    iget-object v5, v1, Lojj;->b:[Lqey;

    .line 137
    .line 138
    aget-object v5, v5, v3

    .line 139
    .line 140
    iget v5, v5, Lqey;->c:I

    .line 141
    .line 142
    if-ne v5, v4, :cond_5

    .line 143
    .line 144
    move v4, v6

    .line 145
    goto :goto_1

    .line 146
    :cond_5
    move v4, v3

    .line 147
    :goto_1
    iget-boolean v5, v0, Lhmk;->g:Z

    .line 148
    .line 149
    if-eqz v5, :cond_6

    .line 150
    .line 151
    sget-object v5, Lhlf;->b:Lhlf;

    .line 152
    .line 153
    goto :goto_2

    .line 154
    :cond_6
    sget-object v5, Lhlf;->a:Lhlf;

    .line 155
    .line 156
    :goto_2
    cmp-long v8, v13, v11

    .line 157
    .line 158
    if-eqz v8, :cond_9

    .line 159
    .line 160
    sget-object v8, Lhlf;->a:Lhlf;

    .line 161
    .line 162
    if-ne v5, v8, :cond_7

    .line 163
    .line 164
    invoke-virtual {v0}, Lhmk;->e()V

    .line 165
    .line 166
    .line 167
    :cond_7
    iget-object v8, v0, Lhmk;->b:Lhlg;

    .line 168
    .line 169
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtime()J

    .line 170
    .line 171
    .line 172
    move-result-wide v9

    .line 173
    check-cast v8, Lhko;

    .line 174
    .line 175
    invoke-virtual {v8, v13, v14, v5}, Lhko;->c(JLhlf;)Lcom/google/android/apps/inputmethod/libs/hmm/Range;

    .line 176
    .line 177
    .line 178
    move-result-object v5

    .line 179
    if-eqz v5, :cond_8

    .line 180
    .line 181
    iput-object v5, v8, Lhko;->h:Lcom/google/android/apps/inputmethod/libs/hmm/Range;

    .line 182
    .line 183
    invoke-virtual {v8}, Lhko;->x()V

    .line 184
    .line 185
    .line 186
    iget-object v11, v8, Lhko;->j:Lhlh;

    .line 187
    .line 188
    if-eqz v11, :cond_8

    .line 189
    .line 190
    iget v12, v5, Lcom/google/android/apps/inputmethod/libs/hmm/Range;->startVertexIndex:I

    .line 191
    .line 192
    invoke-interface {v11, v6, v12}, Lhlh;->I(II)V

    .line 193
    .line 194
    .line 195
    :cond_8
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtime()J

    .line 196
    .line 197
    .line 198
    move-result-wide v11

    .line 199
    sub-long/2addr v11, v9

    .line 200
    invoke-virtual {v8, v7, v11, v12}, Lhko;->r(Lqif;J)V

    .line 201
    .line 202
    .line 203
    if-eqz v5, :cond_9

    .line 204
    .line 205
    iput-boolean v6, v0, Lhmk;->g:Z

    .line 206
    .line 207
    move v5, v6

    .line 208
    goto :goto_3

    .line 209
    :cond_9
    move v5, v3

    .line 210
    :goto_3
    if-eqz v5, :cond_a

    .line 211
    .line 212
    iget-boolean v7, v0, Lhmk;->c:Z

    .line 213
    .line 214
    if-nez v7, :cond_b

    .line 215
    .line 216
    :cond_a
    if-eqz v4, :cond_c

    .line 217
    .line 218
    :cond_b
    iget-wide v7, v1, Lojj;->j:J

    .line 219
    .line 220
    invoke-interface {v2, v7, v8}, Lpae;->P(J)V

    .line 221
    .line 222
    .line 223
    :cond_c
    if-eqz v4, :cond_d

    .line 224
    .line 225
    iput-boolean v3, v0, Lhmk;->g:Z

    .line 226
    .line 227
    iput-boolean v6, v0, Lhmk;->h:Z

    .line 228
    .line 229
    :cond_d
    if-eqz v5, :cond_e

    .line 230
    .line 231
    invoke-virtual {v0, v4}, Lhmk;->d(Z)V

    .line 232
    .line 233
    .line 234
    :cond_e
    :goto_4
    move v3, v6

    .line 235
    :cond_f
    return v3
.end method

.method protected i(Lqzm;)Z
    .locals 1

    .line 1
    const p0, 0x7f140944

    .line 2
    .line 3
    .line 4
    const/4 v0, 0x0

    .line 5
    invoke-virtual {p1, p0, v0}, Lcgm;->x(IZ)Z

    .line 6
    .line 7
    .line 8
    move-result p0

    .line 9
    return p0
.end method

.method protected j(Lqzm;)Z
    .locals 1

    .line 1
    const p0, 0x7f140951

    .line 2
    .line 3
    .line 4
    const/4 v0, 0x0

    .line 5
    invoke-virtual {p1, p0, v0}, Lcgm;->x(IZ)Z

    .line 6
    .line 7
    .line 8
    move-result p0

    .line 9
    return p0
.end method
