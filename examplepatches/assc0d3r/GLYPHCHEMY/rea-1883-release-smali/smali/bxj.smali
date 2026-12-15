.class public final Lbxj;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Ljava/lang/Object;

.field public static volatile b:Lbxj;


# instance fields
.field public final c:Ljava/util/concurrent/locks/ReadWriteLock;

.field public final d:Ljava/util/Set;

.field public final e:Lbxf;

.field public final f:Z

.field final g:Z

.field public final h:Lbxh;

.field final i:Lbxq;

.field private volatile j:I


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
    sput-object v0, Lbxj;->a:Ljava/lang/Object;

    .line 7
    .line 8
    return-void
.end method

.method public constructor <init>(Lbxg;)V
    .locals 4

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
    iput-object v0, p0, Lbxj;->c:Ljava/util/concurrent/locks/ReadWriteLock;

    .line 10
    .line 11
    const/4 v1, 0x3

    .line 12
    iput v1, p0, Lbxj;->j:I

    .line 13
    .line 14
    iget-boolean v1, p1, Lbxg;->a:Z

    .line 15
    .line 16
    iput-boolean v1, p0, Lbxj;->f:Z

    .line 17
    .line 18
    iget-boolean v1, p1, Lbxg;->d:Z

    .line 19
    .line 20
    iput-boolean v1, p0, Lbxj;->g:Z

    .line 21
    .line 22
    iget-object v1, p1, Lbxg;->e:Lbxq;

    .line 23
    .line 24
    iput-object v1, p0, Lbxj;->i:Lbxq;

    .line 25
    .line 26
    iget-object v1, p1, Lbxg;->c:Lbxh;

    .line 27
    .line 28
    iput-object v1, p0, Lbxj;->h:Lbxh;

    .line 29
    .line 30
    new-instance v1, Lazq;

    .line 31
    .line 32
    const/4 v2, 0x0

    .line 33
    invoke-direct {v1, v2}, Lazq;-><init>(I)V

    .line 34
    .line 35
    .line 36
    iput-object v1, p0, Lbxj;->d:Ljava/util/Set;

    .line 37
    .line 38
    iget-object p1, p1, Lbxg;->b:Ljava/util/Set;

    .line 39
    .line 40
    if-eqz p1, :cond_0

    .line 41
    .line 42
    invoke-interface {p1}, Ljava/util/Set;->isEmpty()Z

    .line 43
    .line 44
    .line 45
    move-result v3

    .line 46
    if-nez v3, :cond_0

    .line 47
    .line 48
    invoke-interface {v1, p1}, Ljava/util/Set;->addAll(Ljava/util/Collection;)Z

    .line 49
    .line 50
    .line 51
    :cond_0
    new-instance p1, Lbxf;

    .line 52
    .line 53
    invoke-direct {p1, p0}, Lbxf;-><init>(Lbxj;)V

    .line 54
    .line 55
    .line 56
    iput-object p1, p0, Lbxj;->e:Lbxf;

    .line 57
    .line 58
    invoke-interface {v0}, Ljava/util/concurrent/locks/ReadWriteLock;->writeLock()Ljava/util/concurrent/locks/Lock;

    .line 59
    .line 60
    .line 61
    move-result-object v1

    .line 62
    invoke-interface {v1}, Ljava/util/concurrent/locks/Lock;->lock()V

    .line 63
    .line 64
    .line 65
    :try_start_0
    iput v2, p0, Lbxj;->j:I
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_2

    .line 66
    .line 67
    invoke-interface {v0}, Ljava/util/concurrent/locks/ReadWriteLock;->writeLock()Ljava/util/concurrent/locks/Lock;

    .line 68
    .line 69
    .line 70
    move-result-object v0

    .line 71
    invoke-interface {v0}, Ljava/util/concurrent/locks/Lock;->unlock()V

    .line 72
    .line 73
    .line 74
    invoke-virtual {p0}, Lbxj;->a()I

    .line 75
    .line 76
    .line 77
    move-result p0

    .line 78
    if-nez p0, :cond_2

    .line 79
    .line 80
    iget-boolean p0, p1, Lbxf;->d:Z

    .line 81
    .line 82
    if-nez p0, :cond_1

    .line 83
    .line 84
    :try_start_1
    new-instance p0, Lacjv;

    .line 85
    .line 86
    const/4 v0, 0x0

    .line 87
    invoke-direct {p0, p1, v0}, Lacjv;-><init>(Ljava/lang/Object;[B)V

    .line 88
    .line 89
    .line 90
    iget-object v0, p1, Lbxf;->c:Lbxj;

    .line 91
    .line 92
    iget-object v0, v0, Lbxj;->i:Lbxq;

    .line 93
    .line 94
    iget-object v1, v0, Lbxq;->c:Ljava/lang/Object;

    .line 95
    .line 96
    monitor-enter v1
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_1

    .line 97
    :try_start_2
    iput-object p0, v0, Lbxq;->i:Lacjv;

    .line 98
    .line 99
    monitor-exit v1
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 100
    :try_start_3
    invoke-virtual {v0}, Lbxq;->b()V
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_1

    .line 101
    .line 102
    .line 103
    goto :goto_1

    .line 104
    :goto_0
    :try_start_4
    monitor-exit v1
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_0

    .line 105
    :try_start_5
    throw p0
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_1

    .line 106
    :catchall_0
    move-exception p0

    .line 107
    goto :goto_0

    .line 108
    :catchall_1
    move-exception p0

    .line 109
    iget-object p1, p1, Lbxf;->c:Lbxj;

    .line 110
    .line 111
    invoke-virtual {p1, p0}, Lbxj;->e(Ljava/lang/Throwable;)V

    .line 112
    .line 113
    .line 114
    goto :goto_1

    .line 115
    :cond_1
    iget-object p0, p1, Lbxf;->c:Lbxj;

    .line 116
    .line 117
    invoke-virtual {p0}, Lbxj;->f()V

    .line 118
    .line 119
    .line 120
    :cond_2
    :goto_1
    return-void

    .line 121
    :catchall_2
    move-exception p1

    .line 122
    iget-object p0, p0, Lbxj;->c:Ljava/util/concurrent/locks/ReadWriteLock;

    .line 123
    .line 124
    invoke-interface {p0}, Ljava/util/concurrent/locks/ReadWriteLock;->writeLock()Ljava/util/concurrent/locks/Lock;

    .line 125
    .line 126
    .line 127
    move-result-object p0

    .line 128
    invoke-interface {p0}, Ljava/util/concurrent/locks/Lock;->unlock()V

    .line 129
    .line 130
    .line 131
    throw p1
.end method

.method public static b()Lbxj;
    .locals 4

    .line 1
    sget-object v0, Lbxj;->a:Ljava/lang/Object;

    .line 2
    .line 3
    monitor-enter v0

    .line 4
    :try_start_0
    sget-object v1, Lbxj;->b:Lbxj;

    .line 5
    .line 6
    if-eqz v1, :cond_0

    .line 7
    .line 8
    const/4 v2, 0x1

    .line 9
    goto :goto_0

    .line 10
    :cond_0
    const/4 v2, 0x0

    .line 11
    :goto_0
    const-string v3, "EmojiCompat is not initialized.\n\nYou must initialize EmojiCompat prior to referencing the EmojiCompat instance.\n\nThe most likely cause of this error is disabling the EmojiCompatInitializer\neither explicitly in AndroidManifest.xml, or by including\nandroidx.emoji2:emoji2-bundled.\n\nAutomatic initialization is typically performed by EmojiCompatInitializer. If\nyou are not expecting to initialize EmojiCompat manually in your application,\nplease check to ensure it has not been removed from your APK\'s manifest. You can\ndo this in Android Studio using Build > Analyze APK.\n\nIn the APK Analyzer, ensure that the startup entry for\nEmojiCompatInitializer and InitializationProvider is present in\n AndroidManifest.xml. If it is missing or contains tools:node=\"remove\", and you\nintend to use automatic configuration, verify:\n\n  1. Your application does not include emoji2-bundled\n  2. All modules do not contain an exclusion manifest rule for\n     EmojiCompatInitializer or InitializationProvider. For more information\n     about manifest exclusions see the documentation for the androidx startup\n     library.\n\nIf you intend to use emoji2-bundled, please call EmojiCompat.init. You can\nlearn more in the documentation for BundledEmojiCompatConfig.\n\nIf you intended to perform manual configuration, it is recommended that you call\nEmojiCompat.init immediately on application startup.\n\nIf you still cannot resolve this issue, please open a bug with your specific\nconfiguration to help improve error message."

    .line 12
    .line 13
    invoke-static {v2, v3}, Lbou;->i(ZLjava/lang/String;)V

    .line 14
    .line 15
    .line 16
    monitor-exit v0

    .line 17
    return-object v1

    .line 18
    :goto_1
    monitor-exit v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 19
    throw v1

    .line 20
    :catchall_0
    move-exception v1

    .line 21
    goto :goto_1
.end method

.method public static g()Z
    .locals 1

    .line 1
    sget-object v0, Lbxj;->b:Lbxj;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    const/4 v0, 0x1

    .line 6
    goto :goto_0

    .line 7
    :cond_0
    const/4 v0, 0x0

    .line 8
    :goto_0
    return v0
.end method


# virtual methods
.method public final a()I
    .locals 1

    .line 1
    iget-object v0, p0, Lbxj;->c:Ljava/util/concurrent/locks/ReadWriteLock;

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
    iget v0, p0, Lbxj;->j:I
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 11
    .line 12
    iget-object p0, p0, Lbxj;->c:Ljava/util/concurrent/locks/ReadWriteLock;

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
    iget-object p0, p0, Lbxj;->c:Ljava/util/concurrent/locks/ReadWriteLock;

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

.method public final c(Ljava/lang/CharSequence;)Ljava/lang/CharSequence;
    .locals 6

    .line 1
    if-nez p1, :cond_0

    .line 2
    .line 3
    const/4 v0, 0x0

    .line 4
    goto :goto_0

    .line 5
    :cond_0
    invoke-interface {p1}, Ljava/lang/CharSequence;->length()I

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    :goto_0
    move v3, v0

    .line 10
    const v4, 0x7fffffff

    .line 11
    .line 12
    .line 13
    const/4 v5, 0x0

    .line 14
    const/4 v2, 0x0

    .line 15
    move-object v0, p0

    .line 16
    move-object v1, p1

    .line 17
    invoke-virtual/range {v0 .. v5}, Lbxj;->d(Ljava/lang/CharSequence;IIII)Ljava/lang/CharSequence;

    .line 18
    .line 19
    .line 20
    move-result-object p0

    .line 21
    return-object p0
.end method

.method public final d(Ljava/lang/CharSequence;IIII)Ljava/lang/CharSequence;
    .locals 15

    .line 1
    move-object/from16 v1, p1

    .line 2
    .line 3
    move/from16 v0, p2

    .line 4
    .line 5
    move/from16 v2, p3

    .line 6
    .line 7
    move/from16 v3, p4

    .line 8
    .line 9
    move/from16 v4, p5

    .line 10
    .line 11
    invoke-virtual {p0}, Lbxj;->i()Z

    .line 12
    .line 13
    .line 14
    move-result v5

    .line 15
    const-string v6, "Not initialized yet"

    .line 16
    .line 17
    invoke-static {v5, v6}, Lbou;->i(ZLjava/lang/String;)V

    .line 18
    .line 19
    .line 20
    const-string v5, "start cannot be negative"

    .line 21
    .line 22
    invoke-static {v0, v5}, Lbou;->l(ILjava/lang/String;)V

    .line 23
    .line 24
    .line 25
    const-string v5, "end cannot be negative"

    .line 26
    .line 27
    invoke-static {v2, v5}, Lbou;->l(ILjava/lang/String;)V

    .line 28
    .line 29
    .line 30
    const-string v5, "maxEmojiCount cannot be negative"

    .line 31
    .line 32
    invoke-static {v3, v5}, Lbou;->l(ILjava/lang/String;)V

    .line 33
    .line 34
    .line 35
    const/4 v5, 0x0

    .line 36
    const/4 v6, 0x1

    .line 37
    if-gt v0, v2, :cond_0

    .line 38
    .line 39
    move v7, v6

    .line 40
    goto :goto_0

    .line 41
    :cond_0
    move v7, v5

    .line 42
    :goto_0
    const-string v8, "start should be <= than end"

    .line 43
    .line 44
    invoke-static {v7, v8}, Lbou;->h(ZLjava/lang/Object;)V

    .line 45
    .line 46
    .line 47
    const/4 v7, 0x0

    .line 48
    if-nez v1, :cond_1

    .line 49
    .line 50
    move-object p0, v7

    .line 51
    return-object p0

    .line 52
    :cond_1
    invoke-interface {v1}, Ljava/lang/CharSequence;->length()I

    .line 53
    .line 54
    .line 55
    move-result v8

    .line 56
    if-gt v0, v8, :cond_2

    .line 57
    .line 58
    move v8, v6

    .line 59
    goto :goto_1

    .line 60
    :cond_2
    move v8, v5

    .line 61
    :goto_1
    const-string v9, "start should be < than charSequence length"

    .line 62
    .line 63
    invoke-static {v8, v9}, Lbou;->h(ZLjava/lang/Object;)V

    .line 64
    .line 65
    .line 66
    invoke-interface {v1}, Ljava/lang/CharSequence;->length()I

    .line 67
    .line 68
    .line 69
    move-result v8

    .line 70
    if-gt v2, v8, :cond_3

    .line 71
    .line 72
    move v8, v6

    .line 73
    goto :goto_2

    .line 74
    :cond_3
    move v8, v5

    .line 75
    :goto_2
    const-string v9, "end should be < than charSequence length"

    .line 76
    .line 77
    invoke-static {v8, v9}, Lbou;->h(ZLjava/lang/Object;)V

    .line 78
    .line 79
    .line 80
    invoke-interface {v1}, Ljava/lang/CharSequence;->length()I

    .line 81
    .line 82
    .line 83
    move-result v8

    .line 84
    if-eqz v8, :cond_10

    .line 85
    .line 86
    if-eq v0, v2, :cond_6

    .line 87
    .line 88
    if-eq v4, v6, :cond_5

    .line 89
    .line 90
    const/4 v6, 0x2

    .line 91
    if-eq v4, v6, :cond_4

    .line 92
    .line 93
    iget-boolean v6, p0, Lbxj;->f:Z

    .line 94
    .line 95
    goto :goto_3

    .line 96
    :cond_4
    move v6, v5

    .line 97
    :cond_5
    :goto_3
    iget-object p0, p0, Lbxj;->e:Lbxf;

    .line 98
    .line 99
    iget-boolean v4, p0, Lbxf;->d:Z

    .line 100
    .line 101
    if-eqz v4, :cond_7

    .line 102
    .line 103
    :cond_6
    move-object p0, v1

    .line 104
    return-object p0

    .line 105
    :cond_7
    iget-object p0, p0, Lbxf;->a:Lbxl;

    .line 106
    .line 107
    instance-of v9, v1, Lbxv;

    .line 108
    .line 109
    if-eqz v9, :cond_8

    .line 110
    .line 111
    move-object v4, v1

    .line 112
    check-cast v4, Lbxv;

    .line 113
    .line 114
    invoke-virtual {v4}, Lbxv;->a()V

    .line 115
    .line 116
    .line 117
    goto :goto_4

    .line 118
    :cond_8
    :try_start_0
    instance-of v4, v1, Landroid/text/Spannable;

    .line 119
    .line 120
    if-eqz v4, :cond_9

    .line 121
    .line 122
    :goto_4
    new-instance v7, Lbxy;

    .line 123
    .line 124
    move-object v4, v1

    .line 125
    check-cast v4, Landroid/text/Spannable;

    .line 126
    .line 127
    invoke-direct {v7, v4}, Lbxy;-><init>(Landroid/text/Spannable;)V

    .line 128
    .line 129
    .line 130
    goto :goto_5

    .line 131
    :cond_9
    instance-of v4, v1, Landroid/text/Spanned;

    .line 132
    .line 133
    if-eqz v4, :cond_a

    .line 134
    .line 135
    move-object v4, v1

    .line 136
    check-cast v4, Landroid/text/Spanned;

    .line 137
    .line 138
    add-int/lit8 v8, v0, -0x1

    .line 139
    .line 140
    add-int/lit8 v10, v2, 0x1

    .line 141
    .line 142
    const-class v11, Lbxm;

    .line 143
    .line 144
    invoke-interface {v4, v8, v10, v11}, Landroid/text/Spanned;->nextSpanTransition(IILjava/lang/Class;)I

    .line 145
    .line 146
    .line 147
    move-result v4

    .line 148
    if-gt v4, v2, :cond_a

    .line 149
    .line 150
    new-instance v7, Lbxy;

    .line 151
    .line 152
    invoke-direct {v7, v1}, Lbxy;-><init>(Ljava/lang/CharSequence;)V

    .line 153
    .line 154
    .line 155
    :cond_a
    :goto_5
    move-object v8, v7

    .line 156
    if-eqz v8, :cond_c

    .line 157
    .line 158
    const-class v4, Lbxm;

    .line 159
    .line 160
    invoke-virtual {v8, v0, v2, v4}, Lbxy;->getSpans(IILjava/lang/Class;)[Ljava/lang/Object;

    .line 161
    .line 162
    .line 163
    move-result-object v4

    .line 164
    check-cast v4, [Lbxm;

    .line 165
    .line 166
    if-eqz v4, :cond_c

    .line 167
    .line 168
    array-length v7, v4

    .line 169
    if-lez v7, :cond_c

    .line 170
    .line 171
    move v10, v5

    .line 172
    :goto_6
    if-ge v10, v7, :cond_c

    .line 173
    .line 174
    aget-object v11, v4, v10

    .line 175
    .line 176
    invoke-virtual {v8, v11}, Lbxy;->getSpanStart(Ljava/lang/Object;)I

    .line 177
    .line 178
    .line 179
    move-result v12

    .line 180
    invoke-virtual {v8, v11}, Lbxy;->getSpanEnd(Ljava/lang/Object;)I

    .line 181
    .line 182
    .line 183
    move-result v13

    .line 184
    if-eq v12, v2, :cond_b

    .line 185
    .line 186
    invoke-virtual {v8, v11}, Lbxy;->removeSpan(Ljava/lang/Object;)V

    .line 187
    .line 188
    .line 189
    :cond_b
    invoke-static {v12, v0}, Ljava/lang/Math;->min(II)I

    .line 190
    .line 191
    .line 192
    move-result v0

    .line 193
    invoke-static {v13, v2}, Ljava/lang/Math;->max(II)I

    .line 194
    .line 195
    .line 196
    move-result v2

    .line 197
    add-int/lit8 v10, v10, 0x1

    .line 198
    .line 199
    goto :goto_6

    .line 200
    :cond_c
    move v14, v2

    .line 201
    move v2, v0

    .line 202
    move v0, v14

    .line 203
    if-eq v2, v0, :cond_e

    .line 204
    .line 205
    invoke-interface {v1}, Ljava/lang/CharSequence;->length()I

    .line 206
    .line 207
    .line 208
    move-result v4

    .line 209
    if-ge v2, v4, :cond_e

    .line 210
    .line 211
    const v4, 0x7fffffff

    .line 212
    .line 213
    .line 214
    if-eq v3, v4, :cond_d

    .line 215
    .line 216
    if-eqz v8, :cond_d

    .line 217
    .line 218
    invoke-virtual {v8}, Lbxy;->length()I

    .line 219
    .line 220
    .line 221
    move-result v4

    .line 222
    const-class v7, Lbxm;

    .line 223
    .line 224
    invoke-virtual {v8, v5, v4, v7}, Lbxy;->getSpans(IILjava/lang/Class;)[Ljava/lang/Object;

    .line 225
    .line 226
    .line 227
    move-result-object v4

    .line 228
    check-cast v4, [Lbxm;

    .line 229
    .line 230
    array-length v4, v4

    .line 231
    sub-int/2addr v3, v4

    .line 232
    :cond_d
    move v4, v3

    .line 233
    move v5, v6

    .line 234
    const/4 v6, 0x0

    .line 235
    const/4 v7, 0x0

    .line 236
    move v3, v0

    .line 237
    move-object v0, p0

    .line 238
    invoke-virtual/range {v0 .. v8}, Lbxl;->c(Ljava/lang/CharSequence;IIIZILjava/lang/String;Lbxy;)Ljava/lang/Object;

    .line 239
    .line 240
    .line 241
    move-result-object p0

    .line 242
    check-cast p0, Lbxy;

    .line 243
    .line 244
    if-eqz p0, :cond_e

    .line 245
    .line 246
    iget-object p0, p0, Lbxy;->a:Landroid/text/Spannable;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 247
    .line 248
    if-eqz v9, :cond_11

    .line 249
    .line 250
    move-object/from16 v0, p1

    .line 251
    .line 252
    check-cast v0, Lbxv;

    .line 253
    .line 254
    invoke-virtual {v0}, Lbxv;->b()V

    .line 255
    .line 256
    .line 257
    goto :goto_8

    .line 258
    :cond_e
    if-eqz v9, :cond_10

    .line 259
    .line 260
    move-object/from16 p0, p1

    .line 261
    .line 262
    check-cast p0, Lbxv;

    .line 263
    .line 264
    invoke-virtual {p0}, Lbxv;->b()V

    .line 265
    .line 266
    .line 267
    goto :goto_7

    .line 268
    :catchall_0
    move-exception v0

    .line 269
    move-object p0, v0

    .line 270
    if-eqz v9, :cond_f

    .line 271
    .line 272
    move-object/from16 v0, p1

    .line 273
    .line 274
    check-cast v0, Lbxv;

    .line 275
    .line 276
    invoke-virtual {v0}, Lbxv;->b()V

    .line 277
    .line 278
    .line 279
    :cond_f
    throw p0

    .line 280
    :cond_10
    :goto_7
    move-object/from16 p0, p1

    .line 281
    .line 282
    :cond_11
    :goto_8
    return-object p0
.end method

.method final e(Ljava/lang/Throwable;)V
    .locals 3

    .line 1
    new-instance v0, Ljava/util/ArrayList;

    .line 2
    .line 3
    iget-object v1, p0, Lbxj;->d:Ljava/util/Set;

    .line 4
    .line 5
    move-object v2, v1

    .line 6
    check-cast v2, Lazq;

    .line 7
    .line 8
    iget v2, v2, Lazq;->c:I

    .line 9
    .line 10
    invoke-direct {v0, v2}, Ljava/util/ArrayList;-><init>(I)V

    .line 11
    .line 12
    .line 13
    iget-object v2, p0, Lbxj;->c:Ljava/util/concurrent/locks/ReadWriteLock;

    .line 14
    .line 15
    invoke-interface {v2}, Ljava/util/concurrent/locks/ReadWriteLock;->writeLock()Ljava/util/concurrent/locks/Lock;

    .line 16
    .line 17
    .line 18
    move-result-object v2

    .line 19
    invoke-interface {v2}, Ljava/util/concurrent/locks/Lock;->lock()V

    .line 20
    .line 21
    .line 22
    const/4 v2, 0x2

    .line 23
    :try_start_0
    iput v2, p0, Lbxj;->j:I

    .line 24
    .line 25
    invoke-virtual {v0, v1}, Ljava/util/ArrayList;->addAll(Ljava/util/Collection;)Z

    .line 26
    .line 27
    .line 28
    invoke-interface {v1}, Ljava/util/Set;->clear()V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 29
    .line 30
    .line 31
    iget-object p0, p0, Lbxj;->c:Ljava/util/concurrent/locks/ReadWriteLock;

    .line 32
    .line 33
    invoke-interface {p0}, Ljava/util/concurrent/locks/ReadWriteLock;->writeLock()Ljava/util/concurrent/locks/Lock;

    .line 34
    .line 35
    .line 36
    move-result-object p0

    .line 37
    invoke-interface {p0}, Ljava/util/concurrent/locks/Lock;->unlock()V

    .line 38
    .line 39
    .line 40
    const/4 p0, 0x0

    .line 41
    :goto_0
    invoke-virtual {v0}, Ljava/util/ArrayList;->size()I

    .line 42
    .line 43
    .line 44
    move-result v1

    .line 45
    if-ge p0, v1, :cond_0

    .line 46
    .line 47
    invoke-virtual {v0, p0}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 48
    .line 49
    .line 50
    move-result-object v1

    .line 51
    check-cast v1, Lbxi;

    .line 52
    .line 53
    invoke-virtual {v1, p1}, Lbxi;->a(Ljava/lang/Throwable;)V

    .line 54
    .line 55
    .line 56
    add-int/lit8 p0, p0, 0x1

    .line 57
    .line 58
    goto :goto_0

    .line 59
    :cond_0
    return-void

    .line 60
    :catchall_0
    move-exception p1

    .line 61
    iget-object p0, p0, Lbxj;->c:Ljava/util/concurrent/locks/ReadWriteLock;

    .line 62
    .line 63
    invoke-interface {p0}, Ljava/util/concurrent/locks/ReadWriteLock;->writeLock()Ljava/util/concurrent/locks/Lock;

    .line 64
    .line 65
    .line 66
    move-result-object p0

    .line 67
    invoke-interface {p0}, Ljava/util/concurrent/locks/Lock;->unlock()V

    .line 68
    .line 69
    .line 70
    throw p1
.end method

.method final f()V
    .locals 3

    .line 1
    new-instance v0, Ljava/util/ArrayList;

    .line 2
    .line 3
    iget-object v1, p0, Lbxj;->d:Ljava/util/Set;

    .line 4
    .line 5
    move-object v2, v1

    .line 6
    check-cast v2, Lazq;

    .line 7
    .line 8
    iget v2, v2, Lazq;->c:I

    .line 9
    .line 10
    invoke-direct {v0, v2}, Ljava/util/ArrayList;-><init>(I)V

    .line 11
    .line 12
    .line 13
    iget-object v2, p0, Lbxj;->c:Ljava/util/concurrent/locks/ReadWriteLock;

    .line 14
    .line 15
    invoke-interface {v2}, Ljava/util/concurrent/locks/ReadWriteLock;->writeLock()Ljava/util/concurrent/locks/Lock;

    .line 16
    .line 17
    .line 18
    move-result-object v2

    .line 19
    invoke-interface {v2}, Ljava/util/concurrent/locks/Lock;->lock()V

    .line 20
    .line 21
    .line 22
    const/4 v2, 0x1

    .line 23
    :try_start_0
    iput v2, p0, Lbxj;->j:I

    .line 24
    .line 25
    invoke-virtual {v0, v1}, Ljava/util/ArrayList;->addAll(Ljava/util/Collection;)Z

    .line 26
    .line 27
    .line 28
    invoke-interface {v1}, Ljava/util/Set;->clear()V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 29
    .line 30
    .line 31
    iget-object p0, p0, Lbxj;->c:Ljava/util/concurrent/locks/ReadWriteLock;

    .line 32
    .line 33
    invoke-interface {p0}, Ljava/util/concurrent/locks/ReadWriteLock;->writeLock()Ljava/util/concurrent/locks/Lock;

    .line 34
    .line 35
    .line 36
    move-result-object p0

    .line 37
    invoke-interface {p0}, Ljava/util/concurrent/locks/Lock;->unlock()V

    .line 38
    .line 39
    .line 40
    const/4 p0, 0x0

    .line 41
    :goto_0
    invoke-virtual {v0}, Ljava/util/ArrayList;->size()I

    .line 42
    .line 43
    .line 44
    move-result v1

    .line 45
    if-ge p0, v1, :cond_0

    .line 46
    .line 47
    invoke-virtual {v0, p0}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 48
    .line 49
    .line 50
    move-result-object v1

    .line 51
    check-cast v1, Lbxi;

    .line 52
    .line 53
    invoke-virtual {v1}, Lbxi;->b()V

    .line 54
    .line 55
    .line 56
    add-int/lit8 p0, p0, 0x1

    .line 57
    .line 58
    goto :goto_0

    .line 59
    :cond_0
    return-void

    .line 60
    :catchall_0
    move-exception v0

    .line 61
    iget-object p0, p0, Lbxj;->c:Ljava/util/concurrent/locks/ReadWriteLock;

    .line 62
    .line 63
    invoke-interface {p0}, Ljava/util/concurrent/locks/ReadWriteLock;->writeLock()Ljava/util/concurrent/locks/Lock;

    .line 64
    .line 65
    .line 66
    move-result-object p0

    .line 67
    invoke-interface {p0}, Ljava/util/concurrent/locks/Lock;->unlock()V

    .line 68
    .line 69
    .line 70
    throw v0
.end method

.method public final h()Z
    .locals 0

    .line 1
    iget-object p0, p0, Lbxj;->e:Lbxf;

    .line 2
    .line 3
    iget-boolean p0, p0, Lbxf;->d:Z

    .line 4
    .line 5
    return p0
.end method

.method public final i()Z
    .locals 1

    .line 1
    invoke-virtual {p0}, Lbxj;->a()I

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

.method public final j(Lbor;)V
    .locals 2

    .line 1
    invoke-static {}, Lbor;->f()Ljava/util/concurrent/Executor;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    const-string v1, "initCallback cannot be null"

    .line 6
    .line 7
    invoke-static {p1, v1}, Lbou;->n(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 8
    .line 9
    .line 10
    new-instance v1, Lbxi;

    .line 11
    .line 12
    invoke-direct {v1, v0, p1}, Lbxi;-><init>(Ljava/util/concurrent/Executor;Lbor;)V

    .line 13
    .line 14
    .line 15
    iget-object p1, p0, Lbxj;->c:Ljava/util/concurrent/locks/ReadWriteLock;

    .line 16
    .line 17
    invoke-interface {p1}, Ljava/util/concurrent/locks/ReadWriteLock;->writeLock()Ljava/util/concurrent/locks/Lock;

    .line 18
    .line 19
    .line 20
    move-result-object p1

    .line 21
    invoke-interface {p1}, Ljava/util/concurrent/locks/Lock;->lock()V

    .line 22
    .line 23
    .line 24
    :try_start_0
    iget p1, p0, Lbxj;->j:I

    .line 25
    .line 26
    const/4 v0, 0x1

    .line 27
    if-ne p1, v0, :cond_0

    .line 28
    .line 29
    invoke-virtual {v1}, Lbxi;->b()V

    .line 30
    .line 31
    .line 32
    goto :goto_0

    .line 33
    :cond_0
    iget p1, p0, Lbxj;->j:I

    .line 34
    .line 35
    const/4 v0, 0x2

    .line 36
    if-ne p1, v0, :cond_1

    .line 37
    .line 38
    new-instance p1, Ljava/lang/IllegalStateException;

    .line 39
    .line 40
    const-string v0, "Initialization failed prior to registering this callback, please add an initialization callback to the EmojiCompat.Config instead to see the cause."

    .line 41
    .line 42
    invoke-direct {p1, v0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 43
    .line 44
    .line 45
    invoke-virtual {v1, p1}, Lbxi;->a(Ljava/lang/Throwable;)V

    .line 46
    .line 47
    .line 48
    goto :goto_0

    .line 49
    :cond_1
    iget-object p1, p0, Lbxj;->d:Ljava/util/Set;

    .line 50
    .line 51
    invoke-interface {p1, v1}, Ljava/util/Set;->add(Ljava/lang/Object;)Z
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 52
    .line 53
    .line 54
    :goto_0
    iget-object p0, p0, Lbxj;->c:Ljava/util/concurrent/locks/ReadWriteLock;

    .line 55
    .line 56
    invoke-interface {p0}, Ljava/util/concurrent/locks/ReadWriteLock;->writeLock()Ljava/util/concurrent/locks/Lock;

    .line 57
    .line 58
    .line 59
    move-result-object p0

    .line 60
    invoke-interface {p0}, Ljava/util/concurrent/locks/Lock;->unlock()V

    .line 61
    .line 62
    .line 63
    return-void

    .line 64
    :catchall_0
    move-exception p1

    .line 65
    iget-object p0, p0, Lbxj;->c:Ljava/util/concurrent/locks/ReadWriteLock;

    .line 66
    .line 67
    invoke-interface {p0}, Ljava/util/concurrent/locks/ReadWriteLock;->writeLock()Ljava/util/concurrent/locks/Lock;

    .line 68
    .line 69
    .line 70
    move-result-object p0

    .line 71
    invoke-interface {p0}, Ljava/util/concurrent/locks/Lock;->unlock()V

    .line 72
    .line 73
    .line 74
    throw p1
.end method
