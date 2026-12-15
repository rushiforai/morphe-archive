.class public final Lbwl;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Ljava/lang/Object;

.field public static volatile b:Lbwl;


# instance fields
.field public final c:Ljava/util/concurrent/locks/ReadWriteLock;

.field public final d:Ljava/util/Set;

.field public e:I

.field public final f:Landroid/os/Handler;

.field public final g:Lbwh;

.field public final h:Z

.field public final i:Lbwj;

.field final j:Lbws;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    new-instance v0, Ljava/lang/Object;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    sput-object v0, Lbwl;->a:Ljava/lang/Object;

    .line 7
    .line 8
    return-void
.end method

.method public constructor <init>(Lbwi;)V
    .locals 6

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Ljava/util/concurrent/locks/ReentrantReadWriteLock;

    .line 5
    .line 6
    invoke-direct {v0}, Ljava/util/concurrent/locks/ReentrantReadWriteLock;-><init>()V

    .line 7
    .line 8
    .line 9
    iput-object v0, p0, Lbwl;->c:Ljava/util/concurrent/locks/ReadWriteLock;

    .line 10
    .line 11
    const/4 v1, 0x3

    .line 12
    iput v1, p0, Lbwl;->e:I

    .line 13
    .line 14
    iget-boolean v1, p1, Lbwi;->a:Z

    .line 15
    .line 16
    iput-boolean v1, p0, Lbwl;->h:Z

    .line 17
    .line 18
    iget-object v1, p1, Lbwi;->d:Lbws;

    .line 19
    .line 20
    iput-object v1, p0, Lbwl;->j:Lbws;

    .line 21
    .line 22
    iget-object v1, p1, Lbwi;->c:Lbwj;

    .line 23
    .line 24
    iput-object v1, p0, Lbwl;->i:Lbwj;

    .line 25
    .line 26
    new-instance v1, Landroid/os/Handler;

    .line 27
    .line 28
    invoke-static {}, Landroid/os/Looper;->getMainLooper()Landroid/os/Looper;

    .line 29
    .line 30
    .line 31
    move-result-object v2

    .line 32
    invoke-direct {v1, v2}, Landroid/os/Handler;-><init>(Landroid/os/Looper;)V

    .line 33
    .line 34
    .line 35
    iput-object v1, p0, Lbwl;->f:Landroid/os/Handler;

    .line 36
    .line 37
    new-instance v1, Lazq;

    .line 38
    .line 39
    const/4 v2, 0x0

    .line 40
    invoke-direct {v1, v2}, Lazq;-><init>(I)V

    .line 41
    .line 42
    .line 43
    iput-object v1, p0, Lbwl;->d:Ljava/util/Set;

    .line 44
    .line 45
    iget-object p1, p1, Lbwi;->b:Ljava/util/Set;

    .line 46
    .line 47
    if-eqz p1, :cond_0

    .line 48
    .line 49
    invoke-interface {p1}, Ljava/util/Set;->isEmpty()Z

    .line 50
    .line 51
    .line 52
    move-result v3

    .line 53
    if-nez v3, :cond_0

    .line 54
    .line 55
    invoke-interface {v1, p1}, Ljava/util/Set;->addAll(Ljava/util/Collection;)Z

    .line 56
    .line 57
    .line 58
    :cond_0
    new-instance p1, Lbwh;

    .line 59
    .line 60
    invoke-direct {p1, p0}, Lbwh;-><init>(Lbwl;)V

    .line 61
    .line 62
    .line 63
    iput-object p1, p0, Lbwl;->g:Lbwh;

    .line 64
    .line 65
    invoke-interface {v0}, Ljava/util/concurrent/locks/ReadWriteLock;->writeLock()Ljava/util/concurrent/locks/Lock;

    .line 66
    .line 67
    .line 68
    move-result-object v1

    .line 69
    invoke-interface {v1}, Ljava/util/concurrent/locks/Lock;->lock()V

    .line 70
    .line 71
    .line 72
    :try_start_0
    iput v2, p0, Lbwl;->e:I
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_2

    .line 73
    .line 74
    invoke-interface {v0}, Ljava/util/concurrent/locks/ReadWriteLock;->writeLock()Ljava/util/concurrent/locks/Lock;

    .line 75
    .line 76
    .line 77
    move-result-object v0

    .line 78
    invoke-interface {v0}, Ljava/util/concurrent/locks/Lock;->unlock()V

    .line 79
    .line 80
    .line 81
    invoke-virtual {p0}, Lbwl;->a()I

    .line 82
    .line 83
    .line 84
    move-result p0

    .line 85
    if-nez p0, :cond_2

    .line 86
    .line 87
    :try_start_1
    new-instance p0, Ladxy;

    .line 88
    .line 89
    const/4 v0, 0x0

    .line 90
    invoke-direct {p0, p1, v0}, Ladxy;-><init>(Ljava/lang/Object;[B)V

    .line 91
    .line 92
    .line 93
    iget-object v0, p1, Lbwh;->b:Lbwl;

    .line 94
    .line 95
    iget-object v0, v0, Lbwl;->j:Lbws;

    .line 96
    .line 97
    iget-object v1, v0, Lbws;->a:Ljava/lang/Object;

    .line 98
    .line 99
    monitor-enter v1
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_1

    .line 100
    :try_start_2
    iget-object v3, v0, Lbws;->b:Landroid/os/Handler;

    .line 101
    .line 102
    if-nez v3, :cond_1

    .line 103
    .line 104
    new-instance v3, Landroid/os/HandlerThread;

    .line 105
    .line 106
    const-string v4, "emojiCompat"

    .line 107
    .line 108
    const/16 v5, 0xa

    .line 109
    .line 110
    invoke-direct {v3, v4, v5}, Landroid/os/HandlerThread;-><init>(Ljava/lang/String;I)V

    .line 111
    .line 112
    .line 113
    iput-object v3, v0, Lbws;->c:Landroid/os/HandlerThread;

    .line 114
    .line 115
    iget-object v3, v0, Lbws;->c:Landroid/os/HandlerThread;

    .line 116
    .line 117
    invoke-virtual {v3}, Landroid/os/HandlerThread;->start()V

    .line 118
    .line 119
    .line 120
    new-instance v3, Landroid/os/Handler;

    .line 121
    .line 122
    iget-object v4, v0, Lbws;->c:Landroid/os/HandlerThread;

    .line 123
    .line 124
    invoke-virtual {v4}, Landroid/os/HandlerThread;->getLooper()Landroid/os/Looper;

    .line 125
    .line 126
    .line 127
    move-result-object v4

    .line 128
    invoke-direct {v3, v4}, Landroid/os/Handler;-><init>(Landroid/os/Looper;)V

    .line 129
    .line 130
    .line 131
    iput-object v3, v0, Lbws;->b:Landroid/os/Handler;

    .line 132
    .line 133
    :cond_1
    iget-object v3, v0, Lbws;->b:Landroid/os/Handler;

    .line 134
    .line 135
    new-instance v4, Lbwq;

    .line 136
    .line 137
    invoke-direct {v4, v0, p0, v2}, Lbwq;-><init>(Lbws;Ladxy;I)V

    .line 138
    .line 139
    .line 140
    invoke-virtual {v3, v4}, Landroid/os/Handler;->post(Ljava/lang/Runnable;)Z

    .line 141
    .line 142
    .line 143
    monitor-exit v1

    .line 144
    goto :goto_1

    .line 145
    :goto_0
    monitor-exit v1
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 146
    :try_start_3
    throw p0
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_1

    .line 147
    :catchall_0
    move-exception p0

    .line 148
    goto :goto_0

    .line 149
    :catchall_1
    move-exception p0

    .line 150
    iget-object p1, p1, Lbwh;->b:Lbwl;

    .line 151
    .line 152
    invoke-virtual {p1, p0}, Lbwl;->d(Ljava/lang/Throwable;)V

    .line 153
    .line 154
    .line 155
    :cond_2
    :goto_1
    return-void

    .line 156
    :catchall_2
    move-exception p1

    .line 157
    iget-object p0, p0, Lbwl;->c:Ljava/util/concurrent/locks/ReadWriteLock;

    .line 158
    .line 159
    invoke-interface {p0}, Ljava/util/concurrent/locks/ReadWriteLock;->writeLock()Ljava/util/concurrent/locks/Lock;

    .line 160
    .line 161
    .line 162
    move-result-object p0

    .line 163
    invoke-interface {p0}, Ljava/util/concurrent/locks/Lock;->unlock()V

    .line 164
    .line 165
    .line 166
    throw p1
.end method

.method public static b()Lbwl;
    .locals 3

    .line 1
    sget-object v0, Lbwl;->a:Ljava/lang/Object;

    .line 2
    .line 3
    monitor-enter v0

    .line 4
    :try_start_0
    sget-object v1, Lbwl;->b:Lbwl;

    .line 5
    .line 6
    const-string v2, "EmojiCompat is not initialized. Please call EmojiCompat.init() first"

    .line 7
    .line 8
    if-eqz v1, :cond_0

    .line 9
    .line 10
    sget-object v1, Lbwl;->b:Lbwl;

    .line 11
    .line 12
    monitor-exit v0

    .line 13
    return-object v1

    .line 14
    :cond_0
    new-instance v1, Ljava/lang/IllegalStateException;

    .line 15
    .line 16
    invoke-direct {v1, v2}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 17
    .line 18
    .line 19
    throw v1

    .line 20
    :goto_0
    monitor-exit v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 21
    throw v1

    .line 22
    :catchall_0
    move-exception v1

    .line 23
    goto :goto_0
.end method


# virtual methods
.method public final a()I
    .locals 1

    .line 1
    iget-object v0, p0, Lbwl;->c:Ljava/util/concurrent/locks/ReadWriteLock;

    .line 2
    .line 3
    invoke-interface {v0}, Ljava/util/concurrent/locks/ReadWriteLock;->readLock()Ljava/util/concurrent/locks/Lock;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    invoke-interface {v0}, Ljava/util/concurrent/locks/Lock;->lock()V

    .line 8
    .line 9
    .line 10
    :try_start_0
    iget v0, p0, Lbwl;->e:I
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 11
    .line 12
    iget-object p0, p0, Lbwl;->c:Ljava/util/concurrent/locks/ReadWriteLock;

    .line 13
    .line 14
    invoke-interface {p0}, Ljava/util/concurrent/locks/ReadWriteLock;->readLock()Ljava/util/concurrent/locks/Lock;

    .line 15
    .line 16
    .line 17
    move-result-object p0

    .line 18
    invoke-interface {p0}, Ljava/util/concurrent/locks/Lock;->unlock()V

    .line 19
    .line 20
    .line 21
    return v0

    .line 22
    :catchall_0
    move-exception v0

    .line 23
    iget-object p0, p0, Lbwl;->c:Ljava/util/concurrent/locks/ReadWriteLock;

    .line 24
    .line 25
    invoke-interface {p0}, Ljava/util/concurrent/locks/ReadWriteLock;->readLock()Ljava/util/concurrent/locks/Lock;

    .line 26
    .line 27
    .line 28
    move-result-object p0

    .line 29
    invoke-interface {p0}, Ljava/util/concurrent/locks/Lock;->unlock()V

    .line 30
    .line 31
    .line 32
    throw v0
.end method

.method public final c(Ljava/lang/CharSequence;IIII)Ljava/lang/CharSequence;
    .locals 16

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v1, p1

    .line 4
    .line 5
    move/from16 v2, p2

    .line 6
    .line 7
    move/from16 v3, p3

    .line 8
    .line 9
    move/from16 v4, p4

    .line 10
    .line 11
    move/from16 v5, p5

    .line 12
    .line 13
    invoke-virtual {v0}, Lbwl;->e()Z

    .line 14
    .line 15
    .line 16
    move-result v6

    .line 17
    const-string v7, "Not initialized yet"

    .line 18
    .line 19
    invoke-static {v6, v7}, Lbou;->i(ZLjava/lang/String;)V

    .line 20
    .line 21
    .line 22
    const-string v6, "start cannot be negative"

    .line 23
    .line 24
    invoke-static {v2, v6}, Lbou;->l(ILjava/lang/String;)V

    .line 25
    .line 26
    .line 27
    const-string v6, "end cannot be negative"

    .line 28
    .line 29
    invoke-static {v3, v6}, Lbou;->l(ILjava/lang/String;)V

    .line 30
    .line 31
    .line 32
    const-string v6, "maxEmojiCount cannot be negative"

    .line 33
    .line 34
    invoke-static {v4, v6}, Lbou;->l(ILjava/lang/String;)V

    .line 35
    .line 36
    .line 37
    const/4 v6, 0x0

    .line 38
    const/4 v7, 0x1

    .line 39
    if-gt v2, v3, :cond_0

    .line 40
    .line 41
    move v8, v7

    .line 42
    goto :goto_0

    .line 43
    :cond_0
    move v8, v6

    .line 44
    :goto_0
    const-string v9, "start should be <= than end"

    .line 45
    .line 46
    invoke-static {v8, v9}, Lbou;->h(ZLjava/lang/Object;)V

    .line 47
    .line 48
    .line 49
    const/4 v8, 0x0

    .line 50
    if-nez v1, :cond_1

    .line 51
    .line 52
    move-object v1, v8

    .line 53
    return-object v1

    .line 54
    :cond_1
    invoke-interface {v1}, Ljava/lang/CharSequence;->length()I

    .line 55
    .line 56
    .line 57
    move-result v9

    .line 58
    if-gt v2, v9, :cond_2

    .line 59
    .line 60
    move v9, v7

    .line 61
    goto :goto_1

    .line 62
    :cond_2
    move v9, v6

    .line 63
    :goto_1
    const-string v10, "start should be < than charSequence length"

    .line 64
    .line 65
    invoke-static {v9, v10}, Lbou;->h(ZLjava/lang/Object;)V

    .line 66
    .line 67
    .line 68
    invoke-interface {v1}, Ljava/lang/CharSequence;->length()I

    .line 69
    .line 70
    .line 71
    move-result v9

    .line 72
    if-gt v3, v9, :cond_3

    .line 73
    .line 74
    move v9, v7

    .line 75
    goto :goto_2

    .line 76
    :cond_3
    move v9, v6

    .line 77
    :goto_2
    const-string v10, "end should be < than charSequence length"

    .line 78
    .line 79
    invoke-static {v9, v10}, Lbou;->h(ZLjava/lang/Object;)V

    .line 80
    .line 81
    .line 82
    invoke-interface {v1}, Ljava/lang/CharSequence;->length()I

    .line 83
    .line 84
    .line 85
    move-result v9

    .line 86
    if-eqz v9, :cond_1b

    .line 87
    .line 88
    if-eq v2, v3, :cond_1b

    .line 89
    .line 90
    const/4 v9, 0x2

    .line 91
    if-eq v5, v7, :cond_5

    .line 92
    .line 93
    if-eq v5, v9, :cond_4

    .line 94
    .line 95
    iget-boolean v5, v0, Lbwl;->h:Z

    .line 96
    .line 97
    goto :goto_3

    .line 98
    :cond_4
    move v5, v6

    .line 99
    goto :goto_3

    .line 100
    :cond_5
    move v5, v7

    .line 101
    :goto_3
    iget-object v0, v0, Lbwl;->g:Lbwh;

    .line 102
    .line 103
    instance-of v10, v1, Lbxc;

    .line 104
    .line 105
    iget-object v0, v0, Lbwh;->c:Ljcv;

    .line 106
    .line 107
    if-eqz v10, :cond_6

    .line 108
    .line 109
    move-object v8, v1

    .line 110
    check-cast v8, Lbxc;

    .line 111
    .line 112
    invoke-virtual {v8}, Lbxc;->a()V

    .line 113
    .line 114
    .line 115
    goto :goto_4

    .line 116
    :cond_6
    :try_start_0
    instance-of v11, v1, Landroid/text/Spannable;

    .line 117
    .line 118
    if-eqz v11, :cond_7

    .line 119
    .line 120
    :goto_4
    move-object v8, v1

    .line 121
    check-cast v8, Landroid/text/Spannable;

    .line 122
    .line 123
    goto :goto_5

    .line 124
    :cond_7
    instance-of v11, v1, Landroid/text/Spanned;

    .line 125
    .line 126
    if-eqz v11, :cond_8

    .line 127
    .line 128
    move-object v11, v1

    .line 129
    check-cast v11, Landroid/text/Spanned;

    .line 130
    .line 131
    add-int/lit8 v12, v2, -0x1

    .line 132
    .line 133
    add-int/lit8 v13, v3, 0x1

    .line 134
    .line 135
    const-class v14, Lbwp;

    .line 136
    .line 137
    invoke-interface {v11, v12, v13, v14}, Landroid/text/Spanned;->nextSpanTransition(IILjava/lang/Class;)I

    .line 138
    .line 139
    .line 140
    move-result v11

    .line 141
    if-gt v11, v3, :cond_8

    .line 142
    .line 143
    new-instance v8, Landroid/text/SpannableString;

    .line 144
    .line 145
    invoke-direct {v8, v1}, Landroid/text/SpannableString;-><init>(Ljava/lang/CharSequence;)V

    .line 146
    .line 147
    .line 148
    :cond_8
    :goto_5
    if-eqz v8, :cond_a

    .line 149
    .line 150
    const-class v11, Lbwp;

    .line 151
    .line 152
    invoke-interface {v8, v2, v3, v11}, Landroid/text/Spannable;->getSpans(IILjava/lang/Class;)[Ljava/lang/Object;

    .line 153
    .line 154
    .line 155
    move-result-object v11

    .line 156
    check-cast v11, [Lbwp;

    .line 157
    .line 158
    if-eqz v11, :cond_a

    .line 159
    .line 160
    array-length v12, v11

    .line 161
    if-lez v12, :cond_a

    .line 162
    .line 163
    move v13, v6

    .line 164
    :goto_6
    if-ge v13, v12, :cond_a

    .line 165
    .line 166
    aget-object v14, v11, v13

    .line 167
    .line 168
    invoke-interface {v8, v14}, Landroid/text/Spannable;->getSpanStart(Ljava/lang/Object;)I

    .line 169
    .line 170
    .line 171
    move-result v15

    .line 172
    invoke-interface {v8, v14}, Landroid/text/Spannable;->getSpanEnd(Ljava/lang/Object;)I

    .line 173
    .line 174
    .line 175
    move-result v9

    .line 176
    if-eq v15, v3, :cond_9

    .line 177
    .line 178
    invoke-interface {v8, v14}, Landroid/text/Spannable;->removeSpan(Ljava/lang/Object;)V

    .line 179
    .line 180
    .line 181
    :cond_9
    invoke-static {v15, v2}, Ljava/lang/Math;->min(II)I

    .line 182
    .line 183
    .line 184
    move-result v2

    .line 185
    invoke-static {v9, v3}, Ljava/lang/Math;->max(II)I

    .line 186
    .line 187
    .line 188
    move-result v3

    .line 189
    add-int/lit8 v13, v13, 0x1

    .line 190
    .line 191
    goto :goto_6

    .line 192
    :cond_a
    if-eq v2, v3, :cond_19

    .line 193
    .line 194
    invoke-interface {v1}, Ljava/lang/CharSequence;->length()I

    .line 195
    .line 196
    .line 197
    move-result v9

    .line 198
    if-ge v2, v9, :cond_19

    .line 199
    .line 200
    const v9, 0x7fffffff

    .line 201
    .line 202
    .line 203
    if-eq v4, v9, :cond_b

    .line 204
    .line 205
    if-eqz v8, :cond_b

    .line 206
    .line 207
    invoke-interface {v8}, Landroid/text/Spannable;->length()I

    .line 208
    .line 209
    .line 210
    move-result v9

    .line 211
    const-class v11, Lbwp;

    .line 212
    .line 213
    invoke-interface {v8, v6, v9, v11}, Landroid/text/Spannable;->getSpans(IILjava/lang/Class;)[Ljava/lang/Object;

    .line 214
    .line 215
    .line 216
    move-result-object v9

    .line 217
    check-cast v9, [Lbwp;

    .line 218
    .line 219
    array-length v9, v9

    .line 220
    sub-int/2addr v4, v9

    .line 221
    :cond_b
    new-instance v9, Lbwo;

    .line 222
    .line 223
    iget-object v11, v0, Ljcv;->b:Ljava/lang/Object;

    .line 224
    .line 225
    check-cast v11, Lbwv;

    .line 226
    .line 227
    iget-object v11, v11, Lbwv;->b:Ljava/lang/Object;

    .line 228
    .line 229
    check-cast v11, Lgdv;

    .line 230
    .line 231
    invoke-direct {v9, v11}, Lbwo;-><init>(Lgdv;)V

    .line 232
    .line 233
    .line 234
    invoke-static {v1, v2}, Ljava/lang/Character;->codePointAt(Ljava/lang/CharSequence;I)I

    .line 235
    .line 236
    .line 237
    move-result v11

    .line 238
    move v12, v11

    .line 239
    move-object v11, v8

    .line 240
    move v8, v6

    .line 241
    move v6, v2

    .line 242
    :goto_7
    if-ge v2, v3, :cond_13

    .line 243
    .line 244
    if-ge v8, v4, :cond_13

    .line 245
    .line 246
    invoke-virtual {v9, v12}, Lbwo;->a(I)I

    .line 247
    .line 248
    .line 249
    move-result v13

    .line 250
    if-eq v13, v7, :cond_10

    .line 251
    .line 252
    const/4 v14, 0x2

    .line 253
    if-eq v13, v14, :cond_f

    .line 254
    .line 255
    if-nez v5, :cond_c

    .line 256
    .line 257
    invoke-virtual {v9}, Lbwo;->c()Lbwm;

    .line 258
    .line 259
    .line 260
    move-result-object v13

    .line 261
    invoke-virtual {v0, v1, v6, v2, v13}, Ljcv;->j(Ljava/lang/CharSequence;IILbwm;)Z

    .line 262
    .line 263
    .line 264
    move-result v13

    .line 265
    if-nez v13, :cond_e

    .line 266
    .line 267
    :cond_c
    if-nez v11, :cond_d

    .line 268
    .line 269
    new-instance v11, Landroid/text/SpannableString;

    .line 270
    .line 271
    invoke-direct {v11, v1}, Landroid/text/SpannableString;-><init>(Ljava/lang/CharSequence;)V

    .line 272
    .line 273
    .line 274
    :cond_d
    invoke-virtual {v9}, Lbwo;->c()Lbwm;

    .line 275
    .line 276
    .line 277
    move-result-object v13

    .line 278
    invoke-static {v11, v13, v6, v2}, Ljcv;->k(Landroid/text/Spannable;Lbwm;II)V

    .line 279
    .line 280
    .line 281
    add-int/lit8 v8, v8, 0x1

    .line 282
    .line 283
    :cond_e
    move v6, v2

    .line 284
    goto :goto_8

    .line 285
    :cond_f
    invoke-static {v12}, Ljava/lang/Character;->charCount(I)I

    .line 286
    .line 287
    .line 288
    move-result v13

    .line 289
    add-int/2addr v2, v13

    .line 290
    if-ge v2, v3, :cond_12

    .line 291
    .line 292
    invoke-static {v1, v2}, Ljava/lang/Character;->codePointAt(Ljava/lang/CharSequence;I)I

    .line 293
    .line 294
    .line 295
    move-result v12

    .line 296
    goto :goto_8

    .line 297
    :cond_10
    invoke-static {v1, v6}, Ljava/lang/Character;->codePointAt(Ljava/lang/CharSequence;I)I

    .line 298
    .line 299
    .line 300
    move-result v2

    .line 301
    invoke-static {v2}, Ljava/lang/Character;->charCount(I)I

    .line 302
    .line 303
    .line 304
    move-result v2

    .line 305
    add-int/2addr v6, v2

    .line 306
    if-ge v6, v3, :cond_11

    .line 307
    .line 308
    invoke-static {v1, v6}, Ljava/lang/Character;->codePointAt(Ljava/lang/CharSequence;I)I

    .line 309
    .line 310
    .line 311
    move-result v2

    .line 312
    move v12, v2

    .line 313
    :cond_11
    move v2, v6

    .line 314
    :cond_12
    :goto_8
    goto :goto_7

    .line 315
    :cond_13
    invoke-virtual {v9}, Lbwo;->d()Z

    .line 316
    .line 317
    .line 318
    move-result v3

    .line 319
    if-eqz v3, :cond_16

    .line 320
    .line 321
    if-ge v8, v4, :cond_16

    .line 322
    .line 323
    if-nez v5, :cond_14

    .line 324
    .line 325
    invoke-virtual {v9}, Lbwo;->b()Lbwm;

    .line 326
    .line 327
    .line 328
    move-result-object v3

    .line 329
    invoke-virtual {v0, v1, v6, v2, v3}, Ljcv;->j(Ljava/lang/CharSequence;IILbwm;)Z

    .line 330
    .line 331
    .line 332
    move-result v0

    .line 333
    if-nez v0, :cond_16

    .line 334
    .line 335
    :cond_14
    if-nez v11, :cond_15

    .line 336
    .line 337
    new-instance v0, Landroid/text/SpannableString;

    .line 338
    .line 339
    invoke-direct {v0, v1}, Landroid/text/SpannableString;-><init>(Ljava/lang/CharSequence;)V

    .line 340
    .line 341
    .line 342
    move-object v11, v0

    .line 343
    :cond_15
    invoke-virtual {v9}, Lbwo;->b()Lbwm;

    .line 344
    .line 345
    .line 346
    move-result-object v0

    .line 347
    invoke-static {v11, v0, v6, v2}, Ljcv;->k(Landroid/text/Spannable;Lbwm;II)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 348
    .line 349
    .line 350
    :cond_16
    if-nez v11, :cond_17

    .line 351
    .line 352
    move-object v11, v1

    .line 353
    :cond_17
    if-eqz v10, :cond_18

    .line 354
    .line 355
    move-object v0, v1

    .line 356
    check-cast v0, Lbxc;

    .line 357
    .line 358
    invoke-virtual {v0}, Lbxc;->b()V

    .line 359
    .line 360
    .line 361
    :cond_18
    move-object v1, v11

    .line 362
    goto :goto_9

    .line 363
    :cond_19
    if-eqz v10, :cond_1b

    .line 364
    .line 365
    move-object v0, v1

    .line 366
    check-cast v0, Lbxc;

    .line 367
    .line 368
    invoke-virtual {v0}, Lbxc;->b()V

    .line 369
    .line 370
    .line 371
    goto :goto_9

    .line 372
    :catchall_0
    move-exception v0

    .line 373
    if-eqz v10, :cond_1a

    .line 374
    .line 375
    check-cast v1, Lbxc;

    .line 376
    .line 377
    invoke-virtual {v1}, Lbxc;->b()V

    .line 378
    .line 379
    .line 380
    :cond_1a
    throw v0

    .line 381
    :cond_1b
    :goto_9
    return-object v1
.end method

.method final d(Ljava/lang/Throwable;)V
    .locals 3

    .line 1
    new-instance v0, Ljava/util/ArrayList;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    .line 4
    .line 5
    .line 6
    iget-object v1, p0, Lbwl;->c:Ljava/util/concurrent/locks/ReadWriteLock;

    .line 7
    .line 8
    invoke-interface {v1}, Ljava/util/concurrent/locks/ReadWriteLock;->writeLock()Ljava/util/concurrent/locks/Lock;

    .line 9
    .line 10
    .line 11
    move-result-object v1

    .line 12
    invoke-interface {v1}, Ljava/util/concurrent/locks/Lock;->lock()V

    .line 13
    .line 14
    .line 15
    const/4 v1, 0x2

    .line 16
    :try_start_0
    iput v1, p0, Lbwl;->e:I

    .line 17
    .line 18
    iget-object v1, p0, Lbwl;->d:Ljava/util/Set;

    .line 19
    .line 20
    invoke-interface {v0, v1}, Ljava/util/Collection;->addAll(Ljava/util/Collection;)Z

    .line 21
    .line 22
    .line 23
    invoke-interface {v1}, Ljava/util/Set;->clear()V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 24
    .line 25
    .line 26
    iget-object v1, p0, Lbwl;->c:Ljava/util/concurrent/locks/ReadWriteLock;

    .line 27
    .line 28
    invoke-interface {v1}, Ljava/util/concurrent/locks/ReadWriteLock;->writeLock()Ljava/util/concurrent/locks/Lock;

    .line 29
    .line 30
    .line 31
    move-result-object v1

    .line 32
    invoke-interface {v1}, Ljava/util/concurrent/locks/Lock;->unlock()V

    .line 33
    .line 34
    .line 35
    iget-object v1, p0, Lbwl;->f:Landroid/os/Handler;

    .line 36
    .line 37
    new-instance v2, Lbwk;

    .line 38
    .line 39
    iget p0, p0, Lbwl;->e:I

    .line 40
    .line 41
    invoke-direct {v2, v0, p0, p1}, Lbwk;-><init>(Ljava/util/Collection;ILjava/lang/Throwable;)V

    .line 42
    .line 43
    .line 44
    invoke-virtual {v1, v2}, Landroid/os/Handler;->post(Ljava/lang/Runnable;)Z

    .line 45
    .line 46
    .line 47
    return-void

    .line 48
    :catchall_0
    move-exception p1

    .line 49
    iget-object p0, p0, Lbwl;->c:Ljava/util/concurrent/locks/ReadWriteLock;

    .line 50
    .line 51
    invoke-interface {p0}, Ljava/util/concurrent/locks/ReadWriteLock;->writeLock()Ljava/util/concurrent/locks/Lock;

    .line 52
    .line 53
    .line 54
    move-result-object p0

    .line 55
    invoke-interface {p0}, Ljava/util/concurrent/locks/Lock;->unlock()V

    .line 56
    .line 57
    .line 58
    throw p1
.end method

.method public final e()Z
    .locals 1

    .line 1
    invoke-virtual {p0}, Lbwl;->a()I

    .line 2
    .line 3
    .line 4
    move-result p0

    .line 5
    const/4 v0, 0x1

    .line 6
    if-eq p0, v0, :cond_0

    .line 7
    .line 8
    const/4 v0, 0x0

    .line 9
    :cond_0
    return v0
.end method

.method public final f(Lccz;)V
    .locals 5

    .line 1
    const-string v0, "initCallback cannot be null"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lbou;->n(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 4
    .line 5
    .line 6
    iget-object v1, p0, Lbwl;->c:Ljava/util/concurrent/locks/ReadWriteLock;

    .line 7
    .line 8
    invoke-interface {v1}, Ljava/util/concurrent/locks/ReadWriteLock;->writeLock()Ljava/util/concurrent/locks/Lock;

    .line 9
    .line 10
    .line 11
    move-result-object v1

    .line 12
    invoke-interface {v1}, Ljava/util/concurrent/locks/Lock;->lock()V

    .line 13
    .line 14
    .line 15
    :try_start_0
    iget v1, p0, Lbwl;->e:I

    .line 16
    .line 17
    const/4 v2, 0x1

    .line 18
    if-eq v1, v2, :cond_0

    .line 19
    .line 20
    const/4 v3, 0x2

    .line 21
    if-eq v1, v3, :cond_0

    .line 22
    .line 23
    iget-object v0, p0, Lbwl;->d:Ljava/util/Set;

    .line 24
    .line 25
    invoke-interface {v0, p1}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    .line 26
    .line 27
    .line 28
    goto :goto_0

    .line 29
    :cond_0
    iget-object v3, p0, Lbwl;->f:Landroid/os/Handler;

    .line 30
    .line 31
    new-instance v4, Lbwk;

    .line 32
    .line 33
    new-array v2, v2, [Lccz;

    .line 34
    .line 35
    invoke-static {p1, v0}, Lbou;->n(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 36
    .line 37
    .line 38
    const/4 v0, 0x0

    .line 39
    aput-object p1, v2, v0

    .line 40
    .line 41
    invoke-static {v2}, Ljava/util/Arrays;->asList([Ljava/lang/Object;)Ljava/util/List;

    .line 42
    .line 43
    .line 44
    move-result-object p1

    .line 45
    const/4 v0, 0x0

    .line 46
    invoke-direct {v4, p1, v1, v0}, Lbwk;-><init>(Ljava/util/Collection;ILjava/lang/Throwable;)V

    .line 47
    .line 48
    .line 49
    invoke-virtual {v3, v4}, Landroid/os/Handler;->post(Ljava/lang/Runnable;)Z
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 50
    .line 51
    .line 52
    :goto_0
    iget-object p0, p0, Lbwl;->c:Ljava/util/concurrent/locks/ReadWriteLock;

    .line 53
    .line 54
    invoke-interface {p0}, Ljava/util/concurrent/locks/ReadWriteLock;->writeLock()Ljava/util/concurrent/locks/Lock;

    .line 55
    .line 56
    .line 57
    move-result-object p0

    .line 58
    invoke-interface {p0}, Ljava/util/concurrent/locks/Lock;->unlock()V

    .line 59
    .line 60
    .line 61
    return-void

    .line 62
    :catchall_0
    move-exception p1

    .line 63
    iget-object p0, p0, Lbwl;->c:Ljava/util/concurrent/locks/ReadWriteLock;

    .line 64
    .line 65
    invoke-interface {p0}, Ljava/util/concurrent/locks/ReadWriteLock;->writeLock()Ljava/util/concurrent/locks/Lock;

    .line 66
    .line 67
    .line 68
    move-result-object p0

    .line 69
    invoke-interface {p0}, Ljava/util/concurrent/locks/Lock;->unlock()V

    .line 70
    .line 71
    .line 72
    throw p1
.end method
