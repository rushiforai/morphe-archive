.class public final Liz;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/lang/Runnable;


# static fields
.field public static final a:Ljava/lang/ThreadLocal;

.field static final b:Ljava/util/Comparator;


# instance fields
.field public final c:Ljava/util/ArrayList;

.field d:J

.field public e:J

.field private final f:Ljava/util/ArrayList;


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    new-instance v0, Ljava/lang/ThreadLocal;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/lang/ThreadLocal;-><init>()V

    .line 4
    .line 5
    .line 6
    sput-object v0, Liz;->a:Ljava/lang/ThreadLocal;

    .line 7
    .line 8
    new-instance v0, Lix;

    .line 9
    .line 10
    const/4 v1, 0x0

    .line 11
    invoke-direct {v0, v1}, Lix;-><init>(I)V

    .line 12
    .line 13
    .line 14
    sput-object v0, Liz;->b:Ljava/util/Comparator;

    .line 15
    .line 16
    return-void
.end method

.method public constructor <init>()V
    .locals 1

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
    iput-object v0, p0, Liz;->c:Ljava/util/ArrayList;

    .line 10
    .line 11
    new-instance v0, Ljava/util/ArrayList;

    .line 12
    .line 13
    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    .line 14
    .line 15
    .line 16
    iput-object v0, p0, Liz;->f:Ljava/util/ArrayList;

    .line 17
    .line 18
    return-void
.end method

.method private static final b(Landroid/support/v7/widget/RecyclerView;IJ)Lku;
    .locals 5

    .line 1
    iget-object v0, p0, Landroid/support/v7/widget/RecyclerView;->g:Lid;

    .line 2
    .line 3
    invoke-virtual {v0}, Lid;->b()I

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    const/4 v1, 0x0

    .line 8
    move v2, v1

    .line 9
    :goto_0
    if-ge v2, v0, :cond_1

    .line 10
    .line 11
    iget-object v3, p0, Landroid/support/v7/widget/RecyclerView;->g:Lid;

    .line 12
    .line 13
    invoke-virtual {v3, v2}, Lid;->e(I)Landroid/view/View;

    .line 14
    .line 15
    .line 16
    move-result-object v3

    .line 17
    invoke-static {v3}, Landroid/support/v7/widget/RecyclerView;->io(Landroid/view/View;)Lku;

    .line 18
    .line 19
    .line 20
    move-result-object v3

    .line 21
    iget v4, v3, Lku;->c:I

    .line 22
    .line 23
    if-ne v4, p1, :cond_0

    .line 24
    .line 25
    invoke-virtual {v3}, Lku;->t()Z

    .line 26
    .line 27
    .line 28
    move-result v3

    .line 29
    if-nez v3, :cond_0

    .line 30
    .line 31
    const/4 p0, 0x0

    .line 32
    goto :goto_3

    .line 33
    :cond_0
    add-int/lit8 v2, v2, 0x1

    .line 34
    .line 35
    goto :goto_0

    .line 36
    :cond_1
    iget-object v0, p0, Landroid/support/v7/widget/RecyclerView;->e:Lkj;

    .line 37
    .line 38
    const-wide v2, 0x7fffffffffffffffL

    .line 39
    .line 40
    .line 41
    .line 42
    .line 43
    cmp-long v2, p2, v2

    .line 44
    .line 45
    if-nez v2, :cond_2

    .line 46
    .line 47
    :try_start_0
    invoke-static {}, Lblw;->c()Z

    .line 48
    .line 49
    .line 50
    move-result v2
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 51
    if-eqz v2, :cond_2

    .line 52
    .line 53
    const/4 v2, 0x1

    .line 54
    :try_start_1
    const-string v3, "RV Prefetch forced - needed next frame"

    .line 55
    .line 56
    invoke-static {v3}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 57
    .line 58
    .line 59
    goto :goto_1

    .line 60
    :catchall_0
    move-exception p1

    .line 61
    move v2, v1

    .line 62
    goto :goto_4

    .line 63
    :cond_2
    move v2, v1

    .line 64
    :goto_1
    invoke-virtual {p0}, Landroid/support/v7/widget/RecyclerView;->T()V

    .line 65
    .line 66
    .line 67
    invoke-virtual {v0, p1, p2, p3}, Lkj;->o(IJ)Lku;

    .line 68
    .line 69
    .line 70
    move-result-object p1

    .line 71
    if-eqz p1, :cond_4

    .line 72
    .line 73
    invoke-virtual {p1}, Lku;->s()Z

    .line 74
    .line 75
    .line 76
    move-result p2

    .line 77
    if-eqz p2, :cond_3

    .line 78
    .line 79
    invoke-virtual {p1}, Lku;->t()Z

    .line 80
    .line 81
    .line 82
    move-result p2

    .line 83
    if-nez p2, :cond_3

    .line 84
    .line 85
    iget-object p2, p1, Lku;->a:Landroid/view/View;

    .line 86
    .line 87
    invoke-virtual {v0, p2}, Lkj;->i(Landroid/view/View;)V

    .line 88
    .line 89
    .line 90
    goto :goto_2

    .line 91
    :cond_3
    invoke-virtual {v0, p1, v1}, Lkj;->b(Lku;Z)V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_1

    .line 92
    .line 93
    .line 94
    :cond_4
    :goto_2
    invoke-virtual {p0, v1}, Landroid/support/v7/widget/RecyclerView;->U(Z)V

    .line 95
    .line 96
    .line 97
    if-eqz v2, :cond_5

    .line 98
    .line 99
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 100
    .line 101
    .line 102
    :cond_5
    move-object p0, p1

    .line 103
    :goto_3
    return-object p0

    .line 104
    :catchall_1
    move-exception p1

    .line 105
    :goto_4
    invoke-virtual {p0, v1}, Landroid/support/v7/widget/RecyclerView;->U(Z)V

    .line 106
    .line 107
    .line 108
    if-eqz v2, :cond_6

    .line 109
    .line 110
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 111
    .line 112
    .line 113
    :cond_6
    throw p1
.end method


# virtual methods
.method public final a(Landroid/support/v7/widget/RecyclerView;II)V
    .locals 4

    .line 1
    iget-boolean v0, p1, Landroid/support/v7/widget/RecyclerView;->o:Z

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    iget-wide v0, p0, Liz;->d:J

    .line 6
    .line 7
    const-wide/16 v2, 0x0

    .line 8
    .line 9
    cmp-long v0, v0, v2

    .line 10
    .line 11
    if-nez v0, :cond_0

    .line 12
    .line 13
    invoke-static {}, Ljava/lang/System;->nanoTime()J

    .line 14
    .line 15
    .line 16
    move-result-wide v0

    .line 17
    iput-wide v0, p0, Liz;->d:J

    .line 18
    .line 19
    invoke-virtual {p1, p0}, Landroid/support/v7/widget/RecyclerView;->post(Ljava/lang/Runnable;)Z

    .line 20
    .line 21
    .line 22
    :cond_0
    iget-object p0, p1, Landroid/support/v7/widget/RecyclerView;->K:Liy;

    .line 23
    .line 24
    iput p2, p0, Liy;->a:I

    .line 25
    .line 26
    iput p3, p0, Liy;->b:I

    .line 27
    .line 28
    return-void
.end method

.method public final run()V
    .locals 17

    .line 1
    move-object/from16 v1, p0

    .line 2
    .line 3
    const-wide/16 v2, 0x0

    .line 4
    .line 5
    :try_start_0
    const-string v0, "RV Prefetch"

    .line 6
    .line 7
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 8
    .line 9
    .line 10
    iget-object v0, v1, Liz;->c:Ljava/util/ArrayList;

    .line 11
    .line 12
    invoke-virtual {v0}, Ljava/util/ArrayList;->isEmpty()Z

    .line 13
    .line 14
    .line 15
    move-result v4
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_2

    .line 16
    if-nez v4, :cond_e

    .line 17
    .line 18
    :try_start_1
    invoke-virtual {v0}, Ljava/util/ArrayList;->size()I

    .line 19
    .line 20
    .line 21
    move-result v4
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_1

    .line 22
    const/4 v5, 0x0

    .line 23
    move-wide v7, v2

    .line 24
    move v6, v5

    .line 25
    :goto_0
    if-ge v6, v4, :cond_1

    .line 26
    .line 27
    :try_start_2
    invoke-virtual {v0, v6}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 28
    .line 29
    .line 30
    move-result-object v9

    .line 31
    check-cast v9, Landroid/support/v7/widget/RecyclerView;

    .line 32
    .line 33
    invoke-virtual {v9}, Landroid/support/v7/widget/RecyclerView;->getWindowVisibility()I

    .line 34
    .line 35
    .line 36
    move-result v10

    .line 37
    if-nez v10, :cond_0

    .line 38
    .line 39
    invoke-virtual {v9}, Landroid/support/v7/widget/RecyclerView;->getDrawingTime()J

    .line 40
    .line 41
    .line 42
    move-result-wide v9

    .line 43
    invoke-static {v9, v10, v7, v8}, Ljava/lang/Math;->max(JJ)J

    .line 44
    .line 45
    .line 46
    move-result-wide v7
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_2

    .line 47
    :cond_0
    add-int/lit8 v6, v6, 0x1

    .line 48
    .line 49
    goto :goto_0

    .line 50
    :cond_1
    cmp-long v4, v7, v2

    .line 51
    .line 52
    if-eqz v4, :cond_e

    .line 53
    .line 54
    :try_start_3
    sget-object v4, Ljava/util/concurrent/TimeUnit;->MILLISECONDS:Ljava/util/concurrent/TimeUnit;

    .line 55
    .line 56
    invoke-virtual {v4, v7, v8}, Ljava/util/concurrent/TimeUnit;->toNanos(J)J

    .line 57
    .line 58
    .line 59
    move-result-wide v6

    .line 60
    invoke-static {}, Ljava/lang/System;->nanoTime()J

    .line 61
    .line 62
    .line 63
    move-result-wide v8

    .line 64
    invoke-static {v6, v7, v8, v9}, Ljava/lang/Math;->min(JJ)J

    .line 65
    .line 66
    .line 67
    move-result-wide v6

    .line 68
    iget-wide v8, v1, Liz;->e:J

    .line 69
    .line 70
    add-long/2addr v6, v8

    .line 71
    invoke-virtual {v0}, Ljava/util/ArrayList;->size()I

    .line 72
    .line 73
    .line 74
    move-result v4
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_1

    .line 75
    move v8, v5

    .line 76
    move v9, v8

    .line 77
    :goto_1
    if-ge v8, v4, :cond_3

    .line 78
    .line 79
    :try_start_4
    invoke-virtual {v0, v8}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 80
    .line 81
    .line 82
    move-result-object v10

    .line 83
    check-cast v10, Landroid/support/v7/widget/RecyclerView;

    .line 84
    .line 85
    invoke-virtual {v10}, Landroid/support/v7/widget/RecyclerView;->getWindowVisibility()I

    .line 86
    .line 87
    .line 88
    move-result v11

    .line 89
    if-nez v11, :cond_2

    .line 90
    .line 91
    iget-object v11, v10, Landroid/support/v7/widget/RecyclerView;->K:Liy;

    .line 92
    .line 93
    invoke-virtual {v11, v10, v5}, Liy;->c(Landroid/support/v7/widget/RecyclerView;Z)V

    .line 94
    .line 95
    .line 96
    iget-object v10, v10, Landroid/support/v7/widget/RecyclerView;->K:Liy;

    .line 97
    .line 98
    iget v10, v10, Liy;->d:I
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_2

    .line 99
    .line 100
    add-int/2addr v9, v10

    .line 101
    :cond_2
    add-int/lit8 v8, v8, 0x1

    .line 102
    .line 103
    goto :goto_1

    .line 104
    :cond_3
    :try_start_5
    iget-object v8, v1, Liz;->f:Ljava/util/ArrayList;

    .line 105
    .line 106
    invoke-virtual {v8, v9}, Ljava/util/ArrayList;->ensureCapacity(I)V

    .line 107
    .line 108
    .line 109
    move v9, v5

    .line 110
    move v10, v9

    .line 111
    :goto_2
    const/4 v11, 0x1

    .line 112
    if-ge v9, v4, :cond_7

    .line 113
    .line 114
    invoke-virtual {v0, v9}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 115
    .line 116
    .line 117
    move-result-object v12

    .line 118
    check-cast v12, Landroid/support/v7/widget/RecyclerView;

    .line 119
    .line 120
    invoke-virtual {v12}, Landroid/support/v7/widget/RecyclerView;->getWindowVisibility()I

    .line 121
    .line 122
    .line 123
    move-result v13

    .line 124
    if-nez v13, :cond_6

    .line 125
    .line 126
    iget-object v13, v12, Landroid/support/v7/widget/RecyclerView;->K:Liy;

    .line 127
    .line 128
    iget v14, v13, Liy;->a:I

    .line 129
    .line 130
    invoke-static {v14}, Ljava/lang/Math;->abs(I)I

    .line 131
    .line 132
    .line 133
    move-result v14

    .line 134
    iget v15, v13, Liy;->b:I

    .line 135
    .line 136
    invoke-static {v15}, Ljava/lang/Math;->abs(I)I

    .line 137
    .line 138
    .line 139
    move-result v15

    .line 140
    add-int/2addr v14, v15

    .line 141
    move v15, v5

    .line 142
    :goto_3
    iget v2, v13, Liy;->d:I

    .line 143
    .line 144
    shl-int/2addr v2, v11

    .line 145
    if-ge v15, v2, :cond_6

    .line 146
    .line 147
    invoke-virtual {v8}, Ljava/util/ArrayList;->size()I

    .line 148
    .line 149
    .line 150
    move-result v2

    .line 151
    if-lt v10, v2, :cond_4

    .line 152
    .line 153
    new-instance v2, Laave;

    .line 154
    .line 155
    invoke-direct {v2}, Ljava/lang/Object;-><init>()V

    .line 156
    .line 157
    .line 158
    invoke-virtual {v8, v2}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 159
    .line 160
    .line 161
    goto :goto_4

    .line 162
    :cond_4
    invoke-virtual {v8, v10}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 163
    .line 164
    .line 165
    move-result-object v2

    .line 166
    check-cast v2, Laave;

    .line 167
    .line 168
    :goto_4
    iget-object v3, v13, Liy;->c:[I

    .line 169
    .line 170
    add-int/lit8 v16, v15, 0x1

    .line 171
    .line 172
    aget v5, v3, v16

    .line 173
    .line 174
    if-le v5, v14, :cond_5

    .line 175
    .line 176
    const/4 v11, 0x0

    .line 177
    :cond_5
    iput-boolean v11, v2, Laave;->d:Z

    .line 178
    .line 179
    iput v14, v2, Laave;->b:I

    .line 180
    .line 181
    iput v5, v2, Laave;->a:I

    .line 182
    .line 183
    iput-object v12, v2, Laave;->e:Ljava/lang/Object;

    .line 184
    .line 185
    aget v3, v3, v15

    .line 186
    .line 187
    iput v3, v2, Laave;->c:I

    .line 188
    .line 189
    add-int/lit8 v10, v10, 0x1

    .line 190
    .line 191
    add-int/lit8 v15, v15, 0x2

    .line 192
    .line 193
    const/4 v11, 0x1

    .line 194
    goto :goto_3

    .line 195
    :cond_6
    add-int/lit8 v9, v9, 0x1

    .line 196
    .line 197
    const/4 v5, 0x0

    .line 198
    goto :goto_2

    .line 199
    :cond_7
    sget-object v0, Liz;->b:Ljava/util/Comparator;

    .line 200
    .line 201
    invoke-static {v8, v0}, Ljava/util/Collections;->sort(Ljava/util/List;Ljava/util/Comparator;)V

    .line 202
    .line 203
    .line 204
    const/4 v0, 0x0

    .line 205
    :goto_5
    invoke-virtual {v8}, Ljava/util/ArrayList;->size()I

    .line 206
    .line 207
    .line 208
    move-result v2

    .line 209
    if-ge v0, v2, :cond_d

    .line 210
    .line 211
    invoke-virtual {v8, v0}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 212
    .line 213
    .line 214
    move-result-object v2

    .line 215
    check-cast v2, Laave;

    .line 216
    .line 217
    iget-object v3, v2, Laave;->e:Ljava/lang/Object;

    .line 218
    .line 219
    if-eqz v3, :cond_d

    .line 220
    .line 221
    iget-boolean v4, v2, Laave;->d:Z

    .line 222
    .line 223
    const-wide v9, 0x7fffffffffffffffL

    .line 224
    .line 225
    .line 226
    .line 227
    .line 228
    const/4 v5, 0x1

    .line 229
    if-eq v5, v4, :cond_8

    .line 230
    .line 231
    move-wide v4, v6

    .line 232
    goto :goto_6

    .line 233
    :cond_8
    move-wide v4, v9

    .line 234
    :goto_6
    iget v11, v2, Laave;->c:I

    .line 235
    .line 236
    check-cast v3, Landroid/support/v7/widget/RecyclerView;

    .line 237
    .line 238
    invoke-static {v3, v11, v4, v5}, Liz;->b(Landroid/support/v7/widget/RecyclerView;IJ)Lku;

    .line 239
    .line 240
    .line 241
    move-result-object v3

    .line 242
    if-eqz v3, :cond_c

    .line 243
    .line 244
    iget-object v4, v3, Lku;->b:Ljava/lang/ref/WeakReference;

    .line 245
    .line 246
    if-eqz v4, :cond_c

    .line 247
    .line 248
    invoke-virtual {v3}, Lku;->s()Z

    .line 249
    .line 250
    .line 251
    move-result v5

    .line 252
    if-eqz v5, :cond_c

    .line 253
    .line 254
    invoke-virtual {v3}, Lku;->t()Z

    .line 255
    .line 256
    .line 257
    move-result v3

    .line 258
    if-nez v3, :cond_c

    .line 259
    .line 260
    invoke-virtual {v4}, Ljava/lang/ref/WeakReference;->get()Ljava/lang/Object;

    .line 261
    .line 262
    .line 263
    move-result-object v3

    .line 264
    check-cast v3, Landroid/support/v7/widget/RecyclerView;

    .line 265
    .line 266
    if-eqz v3, :cond_c

    .line 267
    .line 268
    iget-boolean v4, v3, Landroid/support/v7/widget/RecyclerView;->v:Z

    .line 269
    .line 270
    if-eqz v4, :cond_9

    .line 271
    .line 272
    iget-object v4, v3, Landroid/support/v7/widget/RecyclerView;->g:Lid;

    .line 273
    .line 274
    invoke-virtual {v4}, Lid;->b()I

    .line 275
    .line 276
    .line 277
    move-result v4

    .line 278
    if-eqz v4, :cond_9

    .line 279
    .line 280
    invoke-virtual {v3}, Landroid/support/v7/widget/RecyclerView;->Y()V

    .line 281
    .line 282
    .line 283
    :cond_9
    iget-object v4, v3, Landroid/support/v7/widget/RecyclerView;->K:Liy;

    .line 284
    .line 285
    const/4 v5, 0x1

    .line 286
    invoke-virtual {v4, v3, v5}, Liy;->c(Landroid/support/v7/widget/RecyclerView;Z)V

    .line 287
    .line 288
    .line 289
    iget v5, v4, Liy;->d:I
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_1

    .line 290
    .line 291
    if-eqz v5, :cond_c

    .line 292
    .line 293
    cmp-long v5, v6, v9

    .line 294
    .line 295
    if-nez v5, :cond_a

    .line 296
    .line 297
    :try_start_6
    const-string v5, "RV Nested Prefetch"

    .line 298
    .line 299
    goto :goto_7

    .line 300
    :cond_a
    const-string v5, "RV Nested Prefetch forced - needed next frame"

    .line 301
    .line 302
    :goto_7
    invoke-static {v5}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 303
    .line 304
    .line 305
    iget-object v5, v3, Landroid/support/v7/widget/RecyclerView;->L:Lkr;

    .line 306
    .line 307
    iget-object v9, v3, Landroid/support/v7/widget/RecyclerView;->k:Ljx;

    .line 308
    .line 309
    const/4 v10, 0x1

    .line 310
    iput v10, v5, Lkr;->d:I

    .line 311
    .line 312
    invoke-virtual {v9}, Ljx;->gJ()I

    .line 313
    .line 314
    .line 315
    move-result v9

    .line 316
    iput v9, v5, Lkr;->e:I

    .line 317
    .line 318
    const/4 v9, 0x0

    .line 319
    iput-boolean v9, v5, Lkr;->g:Z

    .line 320
    .line 321
    iput-boolean v9, v5, Lkr;->h:Z

    .line 322
    .line 323
    iput-boolean v9, v5, Lkr;->i:Z

    .line 324
    .line 325
    const/4 v9, 0x0

    .line 326
    :goto_8
    iget v5, v4, Liy;->d:I

    .line 327
    .line 328
    const/16 v16, 0x1

    .line 329
    .line 330
    shl-int/lit8 v5, v5, 0x1

    .line 331
    .line 332
    if-ge v9, v5, :cond_b

    .line 333
    .line 334
    iget-object v5, v4, Liy;->c:[I

    .line 335
    .line 336
    aget v5, v5, v9

    .line 337
    .line 338
    invoke-static {v3, v5, v6, v7}, Liz;->b(Landroid/support/v7/widget/RecyclerView;IJ)Lku;
    :try_end_6
    .catchall {:try_start_6 .. :try_end_6} :catchall_0

    .line 339
    .line 340
    .line 341
    add-int/lit8 v9, v9, 0x2

    .line 342
    .line 343
    goto :goto_8

    .line 344
    :cond_b
    :try_start_7
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 345
    .line 346
    .line 347
    goto :goto_9

    .line 348
    :catchall_0
    move-exception v0

    .line 349
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 350
    .line 351
    .line 352
    throw v0

    .line 353
    :cond_c
    :goto_9
    const/4 v9, 0x0

    .line 354
    iput-boolean v9, v2, Laave;->d:Z

    .line 355
    .line 356
    iput v9, v2, Laave;->b:I

    .line 357
    .line 358
    iput v9, v2, Laave;->a:I

    .line 359
    .line 360
    const/4 v3, 0x0

    .line 361
    iput-object v3, v2, Laave;->e:Ljava/lang/Object;

    .line 362
    .line 363
    iput v9, v2, Laave;->c:I
    :try_end_7
    .catchall {:try_start_7 .. :try_end_7} :catchall_1

    .line 364
    .line 365
    add-int/lit8 v0, v0, 0x1

    .line 366
    .line 367
    goto/16 :goto_5

    .line 368
    .line 369
    :cond_d
    const-wide/16 v2, 0x0

    .line 370
    .line 371
    goto :goto_a

    .line 372
    :catchall_1
    move-exception v0

    .line 373
    const-wide/16 v2, 0x0

    .line 374
    .line 375
    goto :goto_b

    .line 376
    :cond_e
    :goto_a
    iput-wide v2, v1, Liz;->d:J

    .line 377
    .line 378
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 379
    .line 380
    .line 381
    return-void

    .line 382
    :catchall_2
    move-exception v0

    .line 383
    :goto_b
    iput-wide v2, v1, Liz;->d:J

    .line 384
    .line 385
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 386
    .line 387
    .line 388
    throw v0
.end method
