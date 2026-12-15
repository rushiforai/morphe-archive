.class public final Llxo;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field static final a:Luey;

.field public static final b:Ljava/lang/Object;


# instance fields
.field public final c:Landroid/content/Context;

.field public d:Llxn;

.field public e:Lyce;

.field public f:Luer;

.field public g:Llty;

.field public h:Lmaw;

.field public i:Llug;

.field public j:Luev;

.field private k:Lugo;

.field private l:Llut;

.field private final m:Lkpp;


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    const-string v0, "brella"

    .line 2
    .line 3
    const-string v1, "TrainingJob"

    .line 4
    .line 5
    invoke-static {v0, v1}, Lues;->b(Ljava/lang/String;Ljava/lang/String;)Luey;

    .line 6
    .line 7
    .line 8
    move-result-object v0

    .line 9
    sput-object v0, Llxo;->a:Luey;

    .line 10
    .line 11
    new-instance v0, Ljava/lang/Object;

    .line 12
    .line 13
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 14
    .line 15
    .line 16
    sput-object v0, Llxo;->b:Ljava/lang/Object;

    .line 17
    .line 18
    return-void
.end method

.method public constructor <init>(Lkpp;Lyce;)V
    .locals 1

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    const/4 v0, 0x0

    .line 5
    iput-object v0, p0, Llxo;->d:Llxn;

    .line 6
    .line 7
    :try_start_0
    iput-object p1, p0, Llxo;->m:Lkpp;

    .line 8
    .line 9
    iput-object p2, p0, Llxo;->e:Lyce;

    .line 10
    .line 11
    iget-object p2, p1, Lkpp;->a:Ljava/lang/Object;

    .line 12
    .line 13
    check-cast p2, Landroid/content/Context;

    .line 14
    .line 15
    invoke-virtual {p2}, Landroid/content/Context;->getApplicationContext()Landroid/content/Context;

    .line 16
    .line 17
    .line 18
    move-result-object p2

    .line 19
    iput-object p2, p0, Llxo;->c:Landroid/content/Context;

    .line 20
    .line 21
    invoke-static {p2}, Luer;->b(Landroid/content/Context;)Luer;

    .line 22
    .line 23
    .line 24
    move-result-object p2

    .line 25
    iput-object p2, p0, Llxo;->f:Luer;

    .line 26
    .line 27
    const-class v0, Llty;

    .line 28
    .line 29
    invoke-virtual {p2, v0}, Luer;->c(Ljava/lang/Class;)Ljava/lang/Object;

    .line 30
    .line 31
    .line 32
    move-result-object p2

    .line 33
    check-cast p2, Llty;

    .line 34
    .line 35
    iput-object p2, p0, Llxo;->g:Llty;

    .line 36
    .line 37
    iget-object p2, p0, Llxo;->f:Luer;

    .line 38
    .line 39
    const-class v0, Lugo;

    .line 40
    .line 41
    invoke-virtual {p2, v0}, Luer;->c(Ljava/lang/Class;)Ljava/lang/Object;

    .line 42
    .line 43
    .line 44
    move-result-object p2

    .line 45
    check-cast p2, Lugo;

    .line 46
    .line 47
    iput-object p2, p0, Llxo;->k:Lugo;

    .line 48
    .line 49
    iget-object p2, p0, Llxo;->f:Luer;

    .line 50
    .line 51
    const-class v0, Lmaw;

    .line 52
    .line 53
    invoke-virtual {p2, v0}, Luer;->c(Ljava/lang/Class;)Ljava/lang/Object;

    .line 54
    .line 55
    .line 56
    move-result-object p2

    .line 57
    check-cast p2, Lmaw;

    .line 58
    .line 59
    iput-object p2, p0, Llxo;->h:Lmaw;

    .line 60
    .line 61
    iget-object p2, p0, Llxo;->f:Luer;

    .line 62
    .line 63
    const-class v0, Llug;

    .line 64
    .line 65
    invoke-virtual {p2, v0}, Luer;->c(Ljava/lang/Class;)Ljava/lang/Object;

    .line 66
    .line 67
    .line 68
    move-result-object p2

    .line 69
    check-cast p2, Llug;

    .line 70
    .line 71
    iput-object p2, p0, Llxo;->i:Llug;

    .line 72
    .line 73
    iget-object p2, p0, Llxo;->f:Luer;

    .line 74
    .line 75
    const-class v0, Luev;

    .line 76
    .line 77
    invoke-virtual {p2, v0}, Luer;->c(Ljava/lang/Class;)Ljava/lang/Object;

    .line 78
    .line 79
    .line 80
    move-result-object p2

    .line 81
    check-cast p2, Luev;

    .line 82
    .line 83
    iput-object p2, p0, Llxo;->j:Luev;

    .line 84
    .line 85
    iget-object p2, p0, Llxo;->f:Luer;

    .line 86
    .line 87
    const-class v0, Llut;

    .line 88
    .line 89
    invoke-virtual {p2, v0}, Luer;->c(Ljava/lang/Class;)Ljava/lang/Object;

    .line 90
    .line 91
    .line 92
    move-result-object p2

    .line 93
    check-cast p2, Llut;

    .line 94
    .line 95
    iput-object p2, p0, Llxo;->l:Llut;

    .line 96
    .line 97
    iget-object p2, p0, Llxo;->i:Llug;

    .line 98
    .line 99
    sget-object v0, Lufj;->cb:Lufj;

    .line 100
    .line 101
    invoke-interface {p2, v0}, Llug;->e(Lufj;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 102
    .line 103
    .line 104
    return-void

    .line 105
    :catchall_0
    move-exception p2

    .line 106
    iget-object p0, p0, Llxo;->i:Llug;

    .line 107
    .line 108
    if-eqz p0, :cond_0

    .line 109
    .line 110
    sget-object v0, Lufj;->cc:Lufj;

    .line 111
    .line 112
    invoke-interface {p0, v0}, Llug;->e(Lufj;)V

    .line 113
    .line 114
    .line 115
    :cond_0
    iget-object p0, p1, Lkpp;->a:Ljava/lang/Object;

    .line 116
    .line 117
    check-cast p0, Landroid/content/Context;

    .line 118
    .line 119
    invoke-virtual {p0}, Landroid/content/Context;->getApplicationContext()Landroid/content/Context;

    .line 120
    .line 121
    .line 122
    move-result-object p0

    .line 123
    invoke-static {p0, p2}, Lotv;->w(Landroid/content/Context;Ljava/lang/Throwable;)V

    .line 124
    .line 125
    .line 126
    throw p2
.end method

.method public static a(Lufm;)Llxp;
    .locals 2

    .line 1
    iget v0, p0, Lufm;->c:I

    .line 2
    .line 3
    const/4 v1, 0x4

    .line 4
    if-ne v0, v1, :cond_0

    .line 5
    .line 6
    iget-object p0, p0, Lufm;->d:Ljava/lang/Object;

    .line 7
    .line 8
    check-cast p0, Lufg;

    .line 9
    .line 10
    invoke-static {p0}, Lqua;->t(Lufg;)Llxp;

    .line 11
    .line 12
    .line 13
    move-result-object p0

    .line 14
    goto :goto_1

    .line 15
    :cond_0
    const/16 v1, 0xd

    .line 16
    .line 17
    if-ne v0, v1, :cond_1

    .line 18
    .line 19
    iget-object p0, p0, Lufm;->d:Ljava/lang/Object;

    .line 20
    .line 21
    check-cast p0, Lufi;

    .line 22
    .line 23
    goto :goto_0

    .line 24
    :cond_1
    sget-object p0, Lufi;->a:Lufi;

    .line 25
    .line 26
    :goto_0
    invoke-static {p0}, Lqua;->u(Lufi;)Llxp;

    .line 27
    .line 28
    .line 29
    move-result-object p0

    .line 30
    :goto_1
    return-object p0
.end method

.method public static b(Lycb;Landroid/content/Context;)V
    .locals 2

    .line 1
    :try_start_0
    invoke-static {p0}, Lxku;->as(Ljava/util/concurrent/Future;)Ljava/lang/Object;
    :try_end_0
    .catch Ljava/util/concurrent/CancellationException; {:try_start_0 .. :try_end_0} :catch_1
    .catch Ljava/util/concurrent/ExecutionException; {:try_start_0 .. :try_end_0} :catch_0

    .line 2
    .line 3
    .line 4
    goto :goto_0

    .line 5
    :catch_0
    move-exception p0

    .line 6
    const-string v0, "Training failed"

    .line 7
    .line 8
    sget-object v1, Llxo;->a:Luey;

    .line 9
    .line 10
    invoke-virtual {v1, p0, v0}, Luey;->j(Ljava/lang/Throwable;Ljava/lang/String;)V

    .line 11
    .line 12
    .line 13
    new-instance v0, Lycx;

    .line 14
    .line 15
    invoke-direct {v0, p0}, Lycx;-><init>(Ljava/lang/Throwable;)V

    .line 16
    .line 17
    .line 18
    invoke-static {p1, v0}, Lotv;->w(Landroid/content/Context;Ljava/lang/Throwable;)V

    .line 19
    .line 20
    .line 21
    throw v0

    .line 22
    :catch_1
    :goto_0
    return-void
.end method


# virtual methods
.method public final c(Llxn;)V
    .locals 26

    .line 1
    move-object/from16 v1, p0

    .line 2
    .line 3
    move-object/from16 v7, p1

    .line 4
    .line 5
    iget-object v0, v7, Llxn;->c:Lufm;

    .line 6
    .line 7
    iget-object v9, v0, Lufm;->f:Ljava/lang/String;

    .line 8
    .line 9
    iget v2, v0, Lufm;->c:I

    .line 10
    .line 11
    iget-object v8, v7, Llxn;->e:Llug;

    .line 12
    .line 13
    const/4 v10, 0x0

    .line 14
    const/4 v11, 0x4

    .line 15
    if-ne v2, v11, :cond_0

    .line 16
    .line 17
    iget-object v2, v0, Lufm;->d:Ljava/lang/Object;

    .line 18
    .line 19
    check-cast v2, Lufg;

    .line 20
    .line 21
    iget-object v2, v2, Lufg;->c:Ljava/lang/String;

    .line 22
    .line 23
    move-object v12, v2

    .line 24
    goto :goto_0

    .line 25
    :cond_0
    move-object v12, v10

    .line 26
    :goto_0
    iget-object v2, v1, Llxo;->c:Landroid/content/Context;

    .line 27
    .line 28
    invoke-virtual {v2}, Landroid/content/Context;->getPackageName()Ljava/lang/String;

    .line 29
    .line 30
    .line 31
    move-result-object v2

    .line 32
    new-instance v3, Ljava/lang/StringBuilder;

    .line 33
    .line 34
    invoke-direct {v3}, Ljava/lang/StringBuilder;-><init>()V

    .line 35
    .line 36
    .line 37
    invoke-virtual {v3, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 38
    .line 39
    .line 40
    const/16 v2, 0x2f

    .line 41
    .line 42
    invoke-virtual {v3, v2}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 43
    .line 44
    .line 45
    invoke-virtual {v3, v9}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 46
    .line 47
    .line 48
    invoke-virtual {v3}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 49
    .line 50
    .line 51
    move-result-object v2

    .line 52
    invoke-static {v12}, Lwcs;->bF(Ljava/lang/String;)Ljava/lang/String;

    .line 53
    .line 54
    .line 55
    move-result-object v3

    .line 56
    invoke-static {v2, v3}, Lvki;->G(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 57
    .line 58
    .line 59
    move-result-object v3

    .line 60
    const/4 v13, 0x1

    .line 61
    const/4 v14, 0x0

    .line 62
    :try_start_0
    iget v2, v0, Lufm;->c:I

    .line 63
    .line 64
    if-ne v2, v11, :cond_1

    .line 65
    .line 66
    move v2, v13

    .line 67
    goto :goto_1

    .line 68
    :cond_1
    move v2, v14

    .line 69
    :goto_1
    iget-object v0, v0, Lufm;->n:Lufk;

    .line 70
    .line 71
    if-nez v0, :cond_2

    .line 72
    .line 73
    sget-object v0, Lufk;->a:Lufk;

    .line 74
    .line 75
    :cond_2
    invoke-virtual {v1, v2, v3, v0}, Llxo;->f(ZLjava/lang/String;Lufk;)Z

    .line 76
    .line 77
    .line 78
    move-result v0

    .line 79
    if-nez v0, :cond_3

    .line 80
    .line 81
    sget-object v0, Llxo;->a:Luey;

    .line 82
    .line 83
    const-string v2, "Training conditions not satisfied (before starting training)!"

    .line 84
    .line 85
    invoke-virtual {v0, v2}, Luey;->h(Ljava/lang/String;)V
    :try_end_0
    .catch Ljava/lang/RuntimeException; {:try_start_0 .. :try_end_0} :catch_13
    .catchall {:try_start_0 .. :try_end_0} :catchall_25

    .line 86
    .line 87
    .line 88
    sget-object v0, Lufj;->cl:Lufj;

    .line 89
    .line 90
    check-cast v8, Llul;

    .line 91
    .line 92
    invoke-virtual {v8, v0, v10}, Llul;->g(Lufj;Ljava/lang/String;)V

    .line 93
    .line 94
    .line 95
    sget-object v2, Llxo;->b:Ljava/lang/Object;

    .line 96
    .line 97
    monitor-enter v2

    .line 98
    :try_start_1
    invoke-virtual {v1, v7, v10, v13, v14}, Llxo;->d(Llxn;Lzrn;IZ)V

    .line 99
    .line 100
    .line 101
    monitor-exit v2

    .line 102
    return-void

    .line 103
    :goto_2
    monitor-exit v2
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 104
    throw v0

    .line 105
    :catchall_0
    move-exception v0

    .line 106
    goto :goto_2

    .line 107
    :cond_3
    :try_start_2
    iget-object v0, v1, Llxo;->g:Llty;

    .line 108
    .line 109
    const/16 v15, 0xd

    .line 110
    .line 111
    const-wide/16 v4, 0x0

    .line 112
    .line 113
    if-eqz v12, :cond_4

    .line 114
    .line 115
    invoke-interface {v0}, Llty;->L()J

    .line 116
    .line 117
    .line 118
    move-result-wide v16

    .line 119
    cmp-long v0, v16, v4

    .line 120
    .line 121
    if-lez v0, :cond_6

    .line 122
    .line 123
    iget-object v0, v1, Llxo;->l:Llut;

    .line 124
    .line 125
    iget-object v0, v0, Llut;->a:Ljava/lang/Object;

    .line 126
    .line 127
    check-cast v0, Landroid/content/Context;

    .line 128
    .line 129
    invoke-virtual {v0}, Landroid/content/Context;->getCacheDir()Ljava/io/File;

    .line 130
    .line 131
    .line 132
    move-result-object v0

    .line 133
    invoke-virtual {v0}, Ljava/io/File;->getUsableSpace()J

    .line 134
    .line 135
    .line 136
    move-result-wide v4

    .line 137
    cmp-long v0, v4, v16

    .line 138
    .line 139
    if-gez v0, :cond_6

    .line 140
    .line 141
    sget-object v0, Lufj;->cC:Lufj;

    .line 142
    .line 143
    move-object v2, v8

    .line 144
    check-cast v2, Llul;

    .line 145
    .line 146
    invoke-virtual {v2, v0, v10}, Llul;->g(Lufj;Ljava/lang/String;)V

    .line 147
    .line 148
    .line 149
    sget-object v0, Llxo;->a:Luey;

    .line 150
    .line 151
    const-string v2, "Available disk space is not enough (before starting training)!"

    .line 152
    .line 153
    invoke-virtual {v0, v2}, Luey;->h(Ljava/lang/String;)V
    :try_end_2
    .catch Ljava/lang/RuntimeException; {:try_start_2 .. :try_end_2} :catch_13
    .catchall {:try_start_2 .. :try_end_2} :catchall_25

    .line 154
    .line 155
    .line 156
    sget-object v0, Lufj;->cl:Lufj;

    .line 157
    .line 158
    check-cast v8, Llul;

    .line 159
    .line 160
    invoke-virtual {v8, v0, v10}, Llul;->g(Lufj;Ljava/lang/String;)V

    .line 161
    .line 162
    .line 163
    sget-object v2, Llxo;->b:Ljava/lang/Object;

    .line 164
    .line 165
    monitor-enter v2

    .line 166
    :try_start_3
    invoke-virtual {v1, v7, v10, v13, v14}, Llxo;->d(Llxn;Lzrn;IZ)V

    .line 167
    .line 168
    .line 169
    monitor-exit v2

    .line 170
    return-void

    .line 171
    :goto_3
    monitor-exit v2
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_1

    .line 172
    throw v0

    .line 173
    :catchall_1
    move-exception v0

    .line 174
    goto :goto_3

    .line 175
    :cond_4
    :try_start_4
    invoke-interface {v0}, Llty;->M()J

    .line 176
    .line 177
    .line 178
    move-result-wide v16
    :try_end_4
    .catch Ljava/lang/RuntimeException; {:try_start_4 .. :try_end_4} :catch_13
    .catchall {:try_start_4 .. :try_end_4} :catchall_25

    .line 179
    cmp-long v0, v16, v4

    .line 180
    .line 181
    if-lez v0, :cond_6

    .line 182
    .line 183
    :try_start_5
    iget-object v0, v1, Llxo;->f:Luer;

    .line 184
    .line 185
    invoke-virtual {v0}, Luer;->a()Landroid/content/Context;

    .line 186
    .line 187
    .line 188
    move-result-object v0

    .line 189
    iget-object v2, v7, Llxn;->c:Lufm;

    .line 190
    .line 191
    iget v4, v2, Lufm;->c:I

    .line 192
    .line 193
    if-ne v4, v15, :cond_5

    .line 194
    .line 195
    iget-object v2, v2, Lufm;->d:Ljava/lang/Object;

    .line 196
    .line 197
    check-cast v2, Lufi;

    .line 198
    .line 199
    goto :goto_4

    .line 200
    :cond_5
    sget-object v2, Lufi;->a:Lufi;

    .line 201
    .line 202
    :goto_4
    iget-object v2, v2, Lufi;->e:Ljava/lang/String;

    .line 203
    .line 204
    invoke-static {v2}, Lmbg;->e(Ljava/lang/String;)Ljava/net/URI;

    .line 205
    .line 206
    .line 207
    move-result-object v2

    .line 208
    invoke-static {v0, v2}, Lmbg;->b(Landroid/content/Context;Ljava/net/URI;)Ljava/io/File;

    .line 209
    .line 210
    .line 211
    move-result-object v0

    .line 212
    invoke-virtual {v0}, Ljava/io/File;->getUsableSpace()J

    .line 213
    .line 214
    .line 215
    move-result-wide v4

    .line 216
    cmp-long v0, v4, v16

    .line 217
    .line 218
    if-gez v0, :cond_6

    .line 219
    .line 220
    sget-object v0, Lufj;->cC:Lufj;

    .line 221
    .line 222
    move-object v2, v8

    .line 223
    check-cast v2, Llul;

    .line 224
    .line 225
    invoke-virtual {v2, v0, v10}, Llul;->g(Lufj;Ljava/lang/String;)V

    .line 226
    .line 227
    .line 228
    sget-object v0, Llxo;->a:Luey;

    .line 229
    .line 230
    const-string v2, "Available disk space is not enough (before starting training)!"

    .line 231
    .line 232
    invoke-virtual {v0, v2}, Luey;->h(Ljava/lang/String;)V
    :try_end_5
    .catch Lcom/google/android/libraries/micore/learning/base/ErrorStatusException; {:try_start_5 .. :try_end_5} :catch_0
    .catch Ljava/lang/RuntimeException; {:try_start_5 .. :try_end_5} :catch_13
    .catchall {:try_start_5 .. :try_end_5} :catchall_25

    .line 233
    .line 234
    .line 235
    sget-object v0, Lufj;->cl:Lufj;

    .line 236
    .line 237
    check-cast v8, Llul;

    .line 238
    .line 239
    invoke-virtual {v8, v0, v10}, Llul;->g(Lufj;Ljava/lang/String;)V

    .line 240
    .line 241
    .line 242
    sget-object v2, Llxo;->b:Ljava/lang/Object;

    .line 243
    .line 244
    monitor-enter v2

    .line 245
    :try_start_6
    invoke-virtual {v1, v7, v10, v13, v14}, Llxo;->d(Llxn;Lzrn;IZ)V

    .line 246
    .line 247
    .line 248
    monitor-exit v2

    .line 249
    return-void

    .line 250
    :goto_5
    monitor-exit v2
    :try_end_6
    .catchall {:try_start_6 .. :try_end_6} :catchall_2

    .line 251
    throw v0

    .line 252
    :catchall_2
    move-exception v0

    .line 253
    goto :goto_5

    .line 254
    :catch_0
    move-exception v0

    .line 255
    :try_start_7
    new-instance v2, Ljava/lang/IllegalStateException;

    .line 256
    .line 257
    invoke-direct {v2, v0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/Throwable;)V

    .line 258
    .line 259
    .line 260
    throw v2

    .line 261
    :cond_6
    sget-object v0, Lufj;->ck:Lufj;

    .line 262
    .line 263
    move-object v2, v8

    .line 264
    check-cast v2, Llul;

    .line 265
    .line 266
    invoke-virtual {v2, v0, v10}, Llul;->g(Lufj;Ljava/lang/String;)V

    .line 267
    .line 268
    .line 269
    sget-object v21, Llxo;->b:Ljava/lang/Object;

    .line 270
    .line 271
    monitor-enter v21
    :try_end_7
    .catch Ljava/lang/RuntimeException; {:try_start_7 .. :try_end_7} :catch_13
    .catchall {:try_start_7 .. :try_end_7} :catchall_25

    .line 272
    :try_start_8
    iget-object v0, v1, Llxo;->d:Llxn;

    .line 273
    .line 274
    if-eq v0, v7, :cond_7

    .line 275
    .line 276
    monitor-exit v21
    :try_end_8
    .catchall {:try_start_8 .. :try_end_8} :catchall_22

    .line 277
    sget-object v0, Lufj;->cl:Lufj;

    .line 278
    .line 279
    check-cast v8, Llul;

    .line 280
    .line 281
    invoke-virtual {v8, v0, v10}, Llul;->g(Lufj;Ljava/lang/String;)V

    .line 282
    .line 283
    .line 284
    monitor-enter v21

    .line 285
    :try_start_9
    invoke-virtual {v1, v7, v10, v13, v14}, Llxo;->d(Llxn;Lzrn;IZ)V

    .line 286
    .line 287
    .line 288
    monitor-exit v21

    .line 289
    return-void

    .line 290
    :goto_6
    monitor-exit v21
    :try_end_9
    .catchall {:try_start_9 .. :try_end_9} :catchall_3

    .line 291
    throw v0

    .line 292
    :catchall_3
    move-exception v0

    .line 293
    goto :goto_6

    .line 294
    :cond_7
    :try_start_a
    iget-object v0, v1, Llxo;->m:Lkpp;

    .line 295
    .line 296
    new-instance v2, Landroid/content/Intent;

    .line 297
    .line 298
    const-string v4, "com.google.android.gms.learning.training.START"

    .line 299
    .line 300
    invoke-direct {v2, v4}, Landroid/content/Intent;-><init>(Ljava/lang/String;)V

    .line 301
    .line 302
    .line 303
    iget-object v0, v0, Lkpp;->a:Ljava/lang/Object;

    .line 304
    .line 305
    check-cast v0, Landroid/content/Context;

    .line 306
    .line 307
    invoke-virtual {v0}, Landroid/content/Context;->getApplicationContext()Landroid/content/Context;

    .line 308
    .line 309
    .line 310
    move-result-object v0

    .line 311
    invoke-virtual {v0}, Landroid/content/Context;->getPackageName()Ljava/lang/String;

    .line 312
    .line 313
    .line 314
    move-result-object v0

    .line 315
    invoke-virtual {v2, v0}, Landroid/content/Intent;->setPackage(Ljava/lang/String;)Landroid/content/Intent;

    .line 316
    .line 317
    .line 318
    move-result-object v0

    .line 319
    new-instance v2, Lyco;

    .line 320
    .line 321
    invoke-direct {v2}, Lyco;-><init>()V

    .line 322
    .line 323
    .line 324
    new-instance v4, Llxl;

    .line 325
    .line 326
    invoke-direct {v4, v1, v2}, Llxl;-><init>(Llxo;Lyco;)V

    .line 327
    .line 328
    .line 329
    iput-object v4, v7, Llxn;->g:Landroid/content/ServiceConnection;

    .line 330
    .line 331
    if-nez v12, :cond_8

    .line 332
    .line 333
    const-string v4, ""

    .line 334
    .line 335
    goto :goto_7

    .line 336
    :cond_8
    move-object v4, v12

    .line 337
    :goto_7
    invoke-static {v9, v4}, Lvki;->G(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 338
    .line 339
    .line 340
    move-result-object v4

    .line 341
    iget-object v5, v1, Llxo;->g:Llty;

    .line 342
    .line 343
    invoke-interface {v5, v4}, Llty;->aX(Ljava/lang/String;)Z

    .line 344
    .line 345
    .line 346
    move-result v5

    .line 347
    if-eq v13, v5, :cond_9

    .line 348
    .line 349
    move v5, v13

    .line 350
    goto :goto_8

    .line 351
    :cond_9
    const/16 v5, 0x21

    .line 352
    .line 353
    :goto_8
    iget-object v6, v1, Llxo;->g:Llty;

    .line 354
    .line 355
    invoke-interface {v6, v4}, Llty;->aV(Ljava/lang/String;)Z

    .line 356
    .line 357
    .line 358
    move-result v6

    .line 359
    if-eqz v6, :cond_a

    .line 360
    .line 361
    or-int/lit8 v5, v5, 0x10

    .line 362
    .line 363
    :cond_a
    sget v6, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 364
    .line 365
    or-int/lit8 v16, v5, 0x4

    .line 366
    .line 367
    const/16 v15, 0x1d

    .line 368
    .line 369
    if-lt v6, v15, :cond_b

    .line 370
    .line 371
    iget-object v6, v1, Llxo;->g:Llty;

    .line 372
    .line 373
    invoke-interface {v6, v4}, Llty;->aW(Ljava/lang/String;)Z

    .line 374
    .line 375
    .line 376
    move-result v4

    .line 377
    if-eqz v4, :cond_b

    .line 378
    .line 379
    or-int/lit16 v4, v5, 0x104

    .line 380
    .line 381
    goto :goto_9

    .line 382
    :cond_b
    move/from16 v4, v16

    .line 383
    .line 384
    :goto_9
    iget-object v5, v1, Llxo;->c:Landroid/content/Context;

    .line 385
    .line 386
    iget-object v6, v7, Llxn;->g:Landroid/content/ServiceConnection;

    .line 387
    .line 388
    invoke-virtual {v5, v0, v6, v4}, Landroid/content/Context;->bindService(Landroid/content/Intent;Landroid/content/ServiceConnection;I)Z

    .line 389
    .line 390
    .line 391
    move-result v0

    .line 392
    if-nez v0, :cond_c

    .line 393
    .line 394
    sget-object v0, Llxo;->a:Luey;

    .line 395
    .line 396
    const-string v2, "bindService returned false"

    .line 397
    .line 398
    invoke-virtual {v0, v2}, Luey;->h(Ljava/lang/String;)V

    .line 399
    .line 400
    .line 401
    sget-object v0, Lufj;->cm:Lufj;

    .line 402
    .line 403
    move-object v2, v8

    .line 404
    check-cast v2, Llul;

    .line 405
    .line 406
    invoke-virtual {v2, v0, v10}, Llul;->g(Lufj;Ljava/lang/String;)V

    .line 407
    .line 408
    .line 409
    monitor-exit v21
    :try_end_a
    .catchall {:try_start_a .. :try_end_a} :catchall_22

    .line 410
    sget-object v0, Lufj;->cl:Lufj;

    .line 411
    .line 412
    check-cast v8, Llul;

    .line 413
    .line 414
    invoke-virtual {v8, v0, v10}, Llul;->g(Lufj;Ljava/lang/String;)V

    .line 415
    .line 416
    .line 417
    monitor-enter v21

    .line 418
    :try_start_b
    invoke-virtual {v1, v7, v10, v13, v14}, Llxo;->d(Llxn;Lzrn;IZ)V

    .line 419
    .line 420
    .line 421
    monitor-exit v21

    .line 422
    return-void

    .line 423
    :goto_a
    monitor-exit v21
    :try_end_b
    .catchall {:try_start_b .. :try_end_b} :catchall_4

    .line 424
    throw v0

    .line 425
    :catchall_4
    move-exception v0

    .line 426
    goto :goto_a

    .line 427
    :cond_c
    :try_start_c
    monitor-exit v21
    :try_end_c
    .catchall {:try_start_c .. :try_end_c} :catchall_22

    .line 428
    :try_start_d
    iget-object v0, v1, Llxo;->g:Llty;

    .line 429
    .line 430
    invoke-interface {v0}, Llty;->F()J

    .line 431
    .line 432
    .line 433
    move-result-wide v4

    .line 434
    sget-object v0, Ljava/util/concurrent/TimeUnit;->SECONDS:Ljava/util/concurrent/TimeUnit;

    .line 435
    .line 436
    invoke-virtual {v2, v4, v5, v0}, Lxzq;->s(JLjava/util/concurrent/TimeUnit;)Ljava/lang/Object;

    .line 437
    .line 438
    .line 439
    move-result-object v0

    .line 440
    check-cast v0, Landroid/os/IBinder;
    :try_end_d
    .catch Ljava/lang/InterruptedException; {:try_start_d .. :try_end_d} :catch_11
    .catch Ljava/util/concurrent/TimeoutException; {:try_start_d .. :try_end_d} :catch_10
    .catch Ljava/util/concurrent/ExecutionException; {:try_start_d .. :try_end_d} :catch_f
    .catch Ljava/lang/RuntimeException; {:try_start_d .. :try_end_d} :catch_13
    .catchall {:try_start_d .. :try_end_d} :catchall_25

    .line 441
    .line 442
    :try_start_e
    iget-object v2, v7, Llxn;->c:Lufm;

    .line 443
    .line 444
    iget v4, v2, Lufm;->c:I

    .line 445
    .line 446
    if-ne v4, v11, :cond_d

    .line 447
    .line 448
    move v4, v13

    .line 449
    goto :goto_b

    .line 450
    :cond_d
    move v4, v14

    .line 451
    :goto_b
    iget-object v2, v2, Lufm;->n:Lufk;

    .line 452
    .line 453
    if-nez v2, :cond_e

    .line 454
    .line 455
    sget-object v2, Lufk;->a:Lufk;

    .line 456
    .line 457
    :cond_e
    invoke-virtual {v1, v4, v3, v2}, Llxo;->f(ZLjava/lang/String;Lufk;)Z

    .line 458
    .line 459
    .line 460
    move-result v2

    .line 461
    if-nez v2, :cond_f

    .line 462
    .line 463
    sget-object v0, Llxo;->a:Luey;

    .line 464
    .line 465
    const-string v2, "Training conditions not satisfied (before starting training)!"

    .line 466
    .line 467
    invoke-virtual {v0, v2}, Luey;->h(Ljava/lang/String;)V
    :try_end_e
    .catch Ljava/lang/RuntimeException; {:try_start_e .. :try_end_e} :catch_13
    .catchall {:try_start_e .. :try_end_e} :catchall_25

    .line 468
    .line 469
    .line 470
    sget-object v0, Lufj;->cl:Lufj;

    .line 471
    .line 472
    check-cast v8, Llul;

    .line 473
    .line 474
    invoke-virtual {v8, v0, v10}, Llul;->g(Lufj;Ljava/lang/String;)V

    .line 475
    .line 476
    .line 477
    monitor-enter v21

    .line 478
    :try_start_f
    invoke-virtual {v1, v7, v10, v13, v14}, Llxo;->d(Llxn;Lzrn;IZ)V

    .line 479
    .line 480
    .line 481
    monitor-exit v21

    .line 482
    return-void

    .line 483
    :goto_c
    monitor-exit v21
    :try_end_f
    .catchall {:try_start_f .. :try_end_f} :catchall_5

    .line 484
    throw v0

    .line 485
    :catchall_5
    move-exception v0

    .line 486
    goto :goto_c

    .line 487
    :cond_f
    :try_start_10
    new-instance v2, Lyco;

    .line 488
    .line 489
    invoke-direct {v2}, Lyco;-><init>()V

    .line 490
    .line 491
    .line 492
    monitor-enter v21
    :try_end_10
    .catch Ljava/lang/RuntimeException; {:try_start_10 .. :try_end_10} :catch_13
    .catchall {:try_start_10 .. :try_end_10} :catchall_25

    .line 493
    :try_start_11
    iget-object v4, v1, Llxo;->d:Llxn;

    .line 494
    .line 495
    if-eq v4, v7, :cond_10

    .line 496
    .line 497
    monitor-exit v21
    :try_end_11
    .catchall {:try_start_11 .. :try_end_11} :catchall_1d

    .line 498
    sget-object v0, Lufj;->cl:Lufj;

    .line 499
    .line 500
    check-cast v8, Llul;

    .line 501
    .line 502
    invoke-virtual {v8, v0, v10}, Llul;->g(Lufj;Ljava/lang/String;)V

    .line 503
    .line 504
    .line 505
    monitor-enter v21

    .line 506
    :try_start_12
    invoke-virtual {v1, v7, v10, v13, v14}, Llxo;->d(Llxn;Lzrn;IZ)V

    .line 507
    .line 508
    .line 509
    monitor-exit v21

    .line 510
    return-void

    .line 511
    :goto_d
    monitor-exit v21
    :try_end_12
    .catchall {:try_start_12 .. :try_end_12} :catchall_6

    .line 512
    throw v0

    .line 513
    :catchall_6
    move-exception v0

    .line 514
    goto :goto_d

    .line 515
    :cond_10
    :try_start_13
    new-instance v4, Llxk;

    .line 516
    .line 517
    invoke-direct {v4, v1, v2}, Llxk;-><init>(Llxo;Lyco;)V

    .line 518
    .line 519
    .line 520
    invoke-interface {v0, v4, v14}, Landroid/os/IBinder;->linkToDeath(Landroid/os/IBinder$DeathRecipient;I)V

    .line 521
    .line 522
    .line 523
    new-instance v15, Llxj;

    .line 524
    .line 525
    const/4 v5, 0x2

    .line 526
    invoke-direct {v15, v0, v4, v5, v10}, Llxj;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V
    :try_end_13
    .catch Landroid/os/RemoteException; {:try_start_13 .. :try_end_13} :catch_d
    .catchall {:try_start_13 .. :try_end_13} :catchall_1d

    .line 527
    .line 528
    .line 529
    if-nez v0, :cond_11

    .line 530
    .line 531
    move-object v4, v10

    .line 532
    goto :goto_e

    .line 533
    :cond_11
    :try_start_14
    const-string v4, "com.google.android.gms.learning.dynamite.training.IInAppTrainingController"

    .line 534
    .line 535
    invoke-interface {v0, v4}, Landroid/os/IBinder;->queryLocalInterface(Ljava/lang/String;)Landroid/os/IInterface;

    .line 536
    .line 537
    .line 538
    move-result-object v4

    .line 539
    instance-of v6, v4, Llwu;

    .line 540
    .line 541
    if-eqz v6, :cond_12

    .line 542
    .line 543
    check-cast v4, Llwu;

    .line 544
    .line 545
    goto :goto_e

    .line 546
    :cond_12
    new-instance v4, Llws;

    .line 547
    .line 548
    invoke-direct {v4, v0}, Llws;-><init>(Landroid/os/IBinder;)V

    .line 549
    .line 550
    .line 551
    :goto_e
    iput-object v4, v7, Llxn;->h:Llwu;

    .line 552
    .line 553
    iget-object v0, v1, Llxo;->g:Llty;

    .line 554
    .line 555
    invoke-interface {v0}, Llty;->bc()Z

    .line 556
    .line 557
    .line 558
    move-result v0
    :try_end_14
    .catchall {:try_start_14 .. :try_end_14} :catchall_1a

    .line 559
    if-eqz v0, :cond_13

    .line 560
    .line 561
    :try_start_15
    iget-object v0, v7, Llxn;->h:Llwu;

    .line 562
    .line 563
    invoke-interface {v0}, Llwu;->i()Z

    .line 564
    .line 565
    .line 566
    move-result v0
    :try_end_15
    .catch Landroid/os/RemoteException; {:try_start_15 .. :try_end_15} :catch_2
    .catch Ljava/lang/RuntimeException; {:try_start_15 .. :try_end_15} :catch_1
    .catchall {:try_start_15 .. :try_end_15} :catchall_1a

    .line 567
    if-nez v0, :cond_13

    .line 568
    .line 569
    :try_start_16
    sget-object v0, Llxo;->a:Luey;

    .line 570
    .line 571
    const-string v2, "validateConnection returned false"

    .line 572
    .line 573
    invoke-virtual {v0, v2}, Luey;->h(Ljava/lang/String;)V

    .line 574
    .line 575
    .line 576
    sget-object v0, Lufj;->cr:Lufj;

    .line 577
    .line 578
    move-object v2, v8

    .line 579
    check-cast v2, Llul;

    .line 580
    .line 581
    invoke-virtual {v2, v0, v10}, Llul;->g(Lufj;Ljava/lang/String;)V

    .line 582
    .line 583
    .line 584
    monitor-exit v21
    :try_end_16
    .catchall {:try_start_16 .. :try_end_16} :catchall_1a

    .line 585
    sget-object v0, Lufj;->cl:Lufj;

    .line 586
    .line 587
    check-cast v8, Llul;

    .line 588
    .line 589
    invoke-virtual {v8, v0, v10}, Llul;->g(Lufj;Ljava/lang/String;)V

    .line 590
    .line 591
    .line 592
    invoke-interface {v15}, Ljava/lang/Runnable;->run()V

    .line 593
    .line 594
    .line 595
    monitor-enter v21

    .line 596
    :try_start_17
    invoke-virtual {v1, v7, v10, v13, v14}, Llxo;->d(Llxn;Lzrn;IZ)V

    .line 597
    .line 598
    .line 599
    monitor-exit v21

    .line 600
    return-void

    .line 601
    :goto_f
    monitor-exit v21
    :try_end_17
    .catchall {:try_start_17 .. :try_end_17} :catchall_7

    .line 602
    throw v0

    .line 603
    :catchall_7
    move-exception v0

    .line 604
    goto :goto_f

    .line 605
    :catch_1
    move-exception v0

    .line 606
    :try_start_18
    sget-object v2, Llxo;->a:Luey;

    .line 607
    .line 608
    const-string v3, "RuntimeException returned from validateConnection"

    .line 609
    .line 610
    invoke-virtual {v2, v0, v3}, Luey;->j(Ljava/lang/Throwable;Ljava/lang/String;)V

    .line 611
    .line 612
    .line 613
    sget-object v0, Lufj;->cq:Lufj;

    .line 614
    .line 615
    move-object v2, v8

    .line 616
    check-cast v2, Llul;

    .line 617
    .line 618
    invoke-virtual {v2, v0, v10}, Llul;->g(Lufj;Ljava/lang/String;)V

    .line 619
    .line 620
    .line 621
    monitor-exit v21
    :try_end_18
    .catchall {:try_start_18 .. :try_end_18} :catchall_1a

    .line 622
    sget-object v0, Lufj;->cl:Lufj;

    .line 623
    .line 624
    check-cast v8, Llul;

    .line 625
    .line 626
    invoke-virtual {v8, v0, v10}, Llul;->g(Lufj;Ljava/lang/String;)V

    .line 627
    .line 628
    .line 629
    invoke-interface {v15}, Ljava/lang/Runnable;->run()V

    .line 630
    .line 631
    .line 632
    sget-object v2, Llxo;->b:Ljava/lang/Object;

    .line 633
    .line 634
    monitor-enter v2

    .line 635
    :try_start_19
    invoke-virtual {v1, v7, v10, v13, v14}, Llxo;->d(Llxn;Lzrn;IZ)V

    .line 636
    .line 637
    .line 638
    monitor-exit v2

    .line 639
    return-void

    .line 640
    :goto_10
    monitor-exit v2
    :try_end_19
    .catchall {:try_start_19 .. :try_end_19} :catchall_8

    .line 641
    throw v0

    .line 642
    :catchall_8
    move-exception v0

    .line 643
    goto :goto_10

    .line 644
    :catch_2
    move-exception v0

    .line 645
    :try_start_1a
    sget-object v2, Llxo;->a:Luey;

    .line 646
    .line 647
    const-string v3, "Failed to call validateConnection, process probably already died"

    .line 648
    .line 649
    invoke-virtual {v2, v0, v3}, Luey;->j(Ljava/lang/Throwable;Ljava/lang/String;)V

    .line 650
    .line 651
    .line 652
    sget-object v0, Lufj;->cp:Lufj;

    .line 653
    .line 654
    move-object v2, v8

    .line 655
    check-cast v2, Llul;

    .line 656
    .line 657
    invoke-virtual {v2, v0, v10}, Llul;->g(Lufj;Ljava/lang/String;)V

    .line 658
    .line 659
    .line 660
    monitor-exit v21
    :try_end_1a
    .catchall {:try_start_1a .. :try_end_1a} :catchall_1a

    .line 661
    sget-object v0, Lufj;->cl:Lufj;

    .line 662
    .line 663
    check-cast v8, Llul;

    .line 664
    .line 665
    invoke-virtual {v8, v0, v10}, Llul;->g(Lufj;Ljava/lang/String;)V

    .line 666
    .line 667
    .line 668
    invoke-interface {v15}, Ljava/lang/Runnable;->run()V

    .line 669
    .line 670
    .line 671
    sget-object v2, Llxo;->b:Ljava/lang/Object;

    .line 672
    .line 673
    monitor-enter v2

    .line 674
    :try_start_1b
    invoke-virtual {v1, v7, v10, v13, v14}, Llxo;->d(Llxn;Lzrn;IZ)V

    .line 675
    .line 676
    .line 677
    monitor-exit v2

    .line 678
    return-void

    .line 679
    :goto_11
    monitor-exit v2
    :try_end_1b
    .catchall {:try_start_1b .. :try_end_1b} :catchall_9

    .line 680
    throw v0

    .line 681
    :catchall_9
    move-exception v0

    .line 682
    goto :goto_11

    .line 683
    :cond_13
    :try_start_1c
    iget-object v0, v7, Llxn;->c:Lufm;

    .line 684
    .line 685
    iget-object v4, v0, Lufm;->p:Laawg;

    .line 686
    .line 687
    invoke-virtual {v4}, Laawg;->A()[B

    .line 688
    .line 689
    .line 690
    move-result-object v16

    .line 691
    move v4, v5

    .line 692
    invoke-static {v0}, Llxo;->a(Lufm;)Llxp;

    .line 693
    .line 694
    .line 695
    move-result-object v5

    .line 696
    move-object v6, v0

    .line 697
    new-instance v0, Llxm;

    .line 698
    .line 699
    move-object/from16 v24, v16

    .line 700
    .line 701
    move/from16 v16, v4

    .line 702
    .line 703
    move-object v4, v9

    .line 704
    move-object v9, v6

    .line 705
    move-object/from16 v6, v24

    .line 706
    .line 707
    invoke-direct/range {v0 .. v6}, Llxm;-><init>(Llxo;Lyco;Ljava/lang/String;Ljava/lang/String;Llxp;[B)V

    .line 708
    .line 709
    .line 710
    iget-object v5, v9, Lufm;->n:Lufk;

    .line 711
    .line 712
    if-nez v5, :cond_14

    .line 713
    .line 714
    sget-object v18, Lufk;->a:Lufk;
    :try_end_1c
    .catchall {:try_start_1c .. :try_end_1c} :catchall_1a

    .line 715
    .line 716
    move-object/from16 v10, v18

    .line 717
    .line 718
    goto :goto_12

    .line 719
    :cond_14
    move-object v10, v5

    .line 720
    :goto_12
    :try_start_1d
    iget v10, v10, Lufk;->b:I

    .line 721
    .line 722
    and-int/lit8 v10, v10, 0x2

    .line 723
    .line 724
    if-eqz v10, :cond_17

    .line 725
    .line 726
    if-nez v5, :cond_15

    .line 727
    .line 728
    sget-object v5, Lufk;->a:Lufk;

    .line 729
    .line 730
    :cond_15
    iget-object v5, v5, Lufk;->g:Laavw;

    .line 731
    .line 732
    if-nez v5, :cond_16

    .line 733
    .line 734
    sget-object v5, Laavw;->a:Laavw;

    .line 735
    .line 736
    :cond_16
    iget-boolean v5, v5, Laavw;->b:Z
    :try_end_1d
    .catchall {:try_start_1d .. :try_end_1d} :catchall_19

    .line 737
    .line 738
    if-nez v5, :cond_17

    .line 739
    .line 740
    move v5, v13

    .line 741
    move v13, v14

    .line 742
    goto :goto_13

    .line 743
    :cond_17
    move v5, v13

    .line 744
    :goto_13
    if-eqz v12, :cond_1c

    .line 745
    .line 746
    move-object v10, v8

    .line 747
    :try_start_1e
    iget-object v8, v7, Llxn;->h:Llwu;
    :try_end_1e
    .catch Landroid/os/RemoteException; {:try_start_1e .. :try_end_1e} :catch_5
    .catchall {:try_start_1e .. :try_end_1e} :catchall_c

    .line 748
    .line 749
    :try_start_1f
    iget-object v5, v9, Lufm;->m:Ljava/lang/String;
    :try_end_1f
    .catch Landroid/os/RemoteException; {:try_start_1f .. :try_end_1f} :catch_4
    .catchall {:try_start_1f .. :try_end_1f} :catchall_b

    .line 750
    .line 751
    :try_start_20
    iget v14, v9, Lufm;->c:I

    .line 752
    .line 753
    if-ne v14, v11, :cond_18

    .line 754
    .line 755
    iget-object v11, v9, Lufm;->d:Ljava/lang/Object;

    .line 756
    .line 757
    check-cast v11, Lufg;

    .line 758
    .line 759
    goto :goto_14

    .line 760
    :cond_18
    sget-object v11, Lufg;->a:Lufg;

    .line 761
    .line 762
    :goto_14
    iget v11, v11, Lufg;->d:I

    .line 763
    .line 764
    invoke-static {v11}, Luff;->b(I)Luff;

    .line 765
    .line 766
    .line 767
    move-result-object v11

    .line 768
    if-nez v11, :cond_19

    .line 769
    .line 770
    sget-object v11, Luff;->e:Luff;

    .line 771
    .line 772
    :cond_19
    invoke-virtual {v11}, Luff;->a()I

    .line 773
    .line 774
    .line 775
    move-result v11

    .line 776
    iget-object v14, v9, Lufm;->n:Lufk;

    .line 777
    .line 778
    if-nez v14, :cond_1a

    .line 779
    .line 780
    sget-object v17, Lufk;->a:Lufk;

    .line 781
    .line 782
    move-object/from16 v20, v4

    .line 783
    .line 784
    move-object/from16 v4, v17

    .line 785
    .line 786
    goto :goto_15

    .line 787
    :cond_1a
    move-object/from16 v20, v4

    .line 788
    .line 789
    move-object v4, v14

    .line 790
    :goto_15
    iget-boolean v4, v4, Lufk;->e:Z

    .line 791
    .line 792
    if-nez v14, :cond_1b

    .line 793
    .line 794
    sget-object v14, Lufk;->a:Lufk;

    .line 795
    .line 796
    :cond_1b
    iget-boolean v14, v14, Lufk;->f:Z

    .line 797
    .line 798
    move/from16 v22, v4

    .line 799
    .line 800
    move-object/from16 v17, v5

    .line 801
    .line 802
    iget-wide v4, v7, Llxn;->b:J

    .line 803
    .line 804
    iget-object v9, v9, Lufm;->r:Laawg;

    .line 805
    .line 806
    invoke-virtual {v9}, Laawg;->A()[B

    .line 807
    .line 808
    .line 809
    move-result-object v9
    :try_end_20
    .catch Landroid/os/RemoteException; {:try_start_20 .. :try_end_20} :catch_3
    .catchall {:try_start_20 .. :try_end_20} :catchall_a

    .line 810
    move-object/from16 v16, v20

    .line 811
    .line 812
    move-object/from16 v20, v9

    .line 813
    .line 814
    move-object/from16 v9, v16

    .line 815
    .line 816
    move-wide/from16 v18, v4

    .line 817
    .line 818
    move-object/from16 v16, v6

    .line 819
    .line 820
    move-object/from16 v23, v15

    .line 821
    .line 822
    const/4 v4, 0x0

    .line 823
    const/4 v5, 0x1

    .line 824
    const/4 v6, 0x0

    .line 825
    move v15, v14

    .line 826
    move/from16 v14, v22

    .line 827
    .line 828
    move-object/from16 v22, v10

    .line 829
    .line 830
    move-object v10, v12

    .line 831
    move v12, v11

    .line 832
    move-object/from16 v11, v17

    .line 833
    .line 834
    move-object/from16 v17, v0

    .line 835
    .line 836
    :try_start_21
    invoke-interface/range {v8 .. v20}, Llwu;->f(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;IZZZ[BLlwx;J[B)V

    .line 837
    .line 838
    .line 839
    goto/16 :goto_17

    .line 840
    .line 841
    :catchall_a
    move-exception v0

    .line 842
    move-object/from16 v22, v10

    .line 843
    .line 844
    move-object/from16 v23, v15

    .line 845
    .line 846
    const/4 v4, 0x0

    .line 847
    const/4 v5, 0x1

    .line 848
    const/4 v6, 0x0

    .line 849
    goto/16 :goto_23

    .line 850
    .line 851
    :catch_3
    move-exception v0

    .line 852
    move-object/from16 v22, v10

    .line 853
    .line 854
    move-object/from16 v23, v15

    .line 855
    .line 856
    const/4 v4, 0x0

    .line 857
    const/4 v5, 0x1

    .line 858
    const/4 v6, 0x0

    .line 859
    goto/16 :goto_20

    .line 860
    .line 861
    :catchall_b
    move-exception v0

    .line 862
    move-object/from16 v22, v10

    .line 863
    .line 864
    move v6, v14

    .line 865
    move-object/from16 v23, v15

    .line 866
    .line 867
    const/4 v4, 0x0

    .line 868
    const/4 v5, 0x1

    .line 869
    goto/16 :goto_23

    .line 870
    .line 871
    :catch_4
    move-exception v0

    .line 872
    move-object/from16 v22, v10

    .line 873
    .line 874
    move v6, v14

    .line 875
    move-object/from16 v23, v15

    .line 876
    .line 877
    const/4 v4, 0x0

    .line 878
    const/4 v5, 0x1

    .line 879
    goto/16 :goto_20

    .line 880
    .line 881
    :catchall_c
    move-exception v0

    .line 882
    move-object/from16 v22, v10

    .line 883
    .line 884
    goto/16 :goto_22

    .line 885
    .line 886
    :catch_5
    move-exception v0

    .line 887
    move-object/from16 v22, v10

    .line 888
    .line 889
    move v6, v14

    .line 890
    move-object/from16 v23, v15

    .line 891
    .line 892
    const/4 v4, 0x0

    .line 893
    goto/16 :goto_20

    .line 894
    .line 895
    :cond_1c
    move-object/from16 v20, v4

    .line 896
    .line 897
    move-object/from16 v16, v6

    .line 898
    .line 899
    move-object/from16 v22, v8

    .line 900
    .line 901
    move v11, v13

    .line 902
    move v6, v14

    .line 903
    move-object/from16 v23, v15

    .line 904
    .line 905
    const/4 v4, 0x0

    .line 906
    iget-object v8, v7, Llxn;->h:Llwu;

    .line 907
    .line 908
    iget v10, v9, Lufm;->c:I

    .line 909
    .line 910
    const/16 v12, 0xd

    .line 911
    .line 912
    if-ne v10, v12, :cond_1d

    .line 913
    .line 914
    iget-object v10, v9, Lufm;->d:Ljava/lang/Object;

    .line 915
    .line 916
    check-cast v10, Lufi;

    .line 917
    .line 918
    goto :goto_16

    .line 919
    :cond_1d
    sget-object v10, Lufi;->a:Lufi;

    .line 920
    .line 921
    :goto_16
    invoke-virtual {v10}, Laavp;->j()[B

    .line 922
    .line 923
    .line 924
    move-result-object v10

    .line 925
    iget-object v9, v9, Lufm;->n:Lufk;

    .line 926
    .line 927
    if-nez v9, :cond_1e

    .line 928
    .line 929
    sget-object v9, Lufk;->a:Lufk;

    .line 930
    .line 931
    :cond_1e
    iget-boolean v12, v9, Lufk;->e:Z

    .line 932
    .line 933
    iget-wide v13, v7, Llxn;->b:J

    .line 934
    .line 935
    move-wide/from16 v24, v13

    .line 936
    .line 937
    move-object/from16 v13, v16

    .line 938
    .line 939
    move-wide/from16 v15, v24

    .line 940
    .line 941
    move-object v14, v0

    .line 942
    move-object/from16 v9, v20

    .line 943
    .line 944
    invoke-interface/range {v8 .. v16}, Llwu;->g(Ljava/lang/String;[BZZ[BLlwx;J)V
    :try_end_21
    .catch Landroid/os/RemoteException; {:try_start_21 .. :try_end_21} :catch_c
    .catchall {:try_start_21 .. :try_end_21} :catchall_18

    .line 945
    .line 946
    .line 947
    :goto_17
    :try_start_22
    monitor-exit v21
    :try_end_22
    .catchall {:try_start_22 .. :try_end_22} :catchall_18

    .line 948
    :try_start_23
    iget-object v0, v1, Llxo;->g:Llty;

    .line 949
    .line 950
    invoke-interface {v0, v3}, Llty;->G(Ljava/lang/String;)J

    .line 951
    .line 952
    .line 953
    move-result-wide v8

    .line 954
    sget-object v0, Ljava/util/concurrent/TimeUnit;->SECONDS:Ljava/util/concurrent/TimeUnit;

    .line 955
    .line 956
    invoke-virtual {v2, v8, v9, v0}, Lxzq;->s(JLjava/util/concurrent/TimeUnit;)Ljava/lang/Object;

    .line 957
    .line 958
    .line 959
    move-result-object v0

    .line 960
    check-cast v0, Lwrl;

    .line 961
    .line 962
    iget-object v2, v0, Lwrl;->a:Ljava/lang/Object;

    .line 963
    .line 964
    check-cast v2, [B

    .line 965
    .line 966
    iget-object v0, v0, Lwrl;->b:Ljava/lang/Object;

    .line 967
    .line 968
    check-cast v0, Ljava/lang/Integer;

    .line 969
    .line 970
    invoke-virtual {v0}, Ljava/lang/Integer;->intValue()I

    .line 971
    .line 972
    .line 973
    move-result v0
    :try_end_23
    .catch Ljava/lang/InterruptedException; {:try_start_23 .. :try_end_23} :catch_a
    .catch Ljava/util/concurrent/TimeoutException; {:try_start_23 .. :try_end_23} :catch_9
    .catch Ljava/util/concurrent/ExecutionException; {:try_start_23 .. :try_end_23} :catch_8
    .catch Ljava/lang/RuntimeException; {:try_start_23 .. :try_end_23} :catch_b
    .catchall {:try_start_23 .. :try_end_23} :catchall_16

    .line 974
    :try_start_24
    monitor-enter v21
    :try_end_24
    .catch Ljava/lang/RuntimeException; {:try_start_24 .. :try_end_24} :catch_b
    .catchall {:try_start_24 .. :try_end_24} :catchall_16

    .line 975
    :try_start_25
    iget-object v3, v1, Llxo;->d:Llxn;

    .line 976
    .line 977
    if-eq v3, v7, :cond_1f

    .line 978
    .line 979
    monitor-exit v21
    :try_end_25
    .catchall {:try_start_25 .. :try_end_25} :catchall_11

    .line 980
    sget-object v0, Lufj;->cl:Lufj;

    .line 981
    .line 982
    move-object/from16 v8, v22

    .line 983
    .line 984
    check-cast v8, Llul;

    .line 985
    .line 986
    invoke-virtual {v8, v0, v4}, Llul;->g(Lufj;Ljava/lang/String;)V

    .line 987
    .line 988
    .line 989
    invoke-interface/range {v23 .. v23}, Ljava/lang/Runnable;->run()V

    .line 990
    .line 991
    .line 992
    monitor-enter v21

    .line 993
    :try_start_26
    invoke-virtual {v1, v7, v4, v5, v6}, Llxo;->d(Llxn;Lzrn;IZ)V

    .line 994
    .line 995
    .line 996
    monitor-exit v21

    .line 997
    return-void

    .line 998
    :goto_18
    monitor-exit v21
    :try_end_26
    .catchall {:try_start_26 .. :try_end_26} :catchall_d

    .line 999
    throw v0

    .line 1000
    :catchall_d
    move-exception v0

    .line 1001
    goto :goto_18

    .line 1002
    :cond_1f
    :try_start_27
    iput-object v4, v7, Llxn;->h:Llwu;

    .line 1003
    .line 1004
    if-nez v2, :cond_20

    .line 1005
    .line 1006
    sget-object v0, Lufj;->cw:Lufj;

    .line 1007
    .line 1008
    move-object/from16 v8, v22

    .line 1009
    .line 1010
    check-cast v8, Llul;

    .line 1011
    .line 1012
    invoke-virtual {v8, v0, v4}, Llul;->g(Lufj;Ljava/lang/String;)V

    .line 1013
    .line 1014
    .line 1015
    monitor-exit v21
    :try_end_27
    .catchall {:try_start_27 .. :try_end_27} :catchall_11

    .line 1016
    sget-object v0, Lufj;->cl:Lufj;

    .line 1017
    .line 1018
    move-object/from16 v8, v22

    .line 1019
    .line 1020
    check-cast v8, Llul;

    .line 1021
    .line 1022
    invoke-virtual {v8, v0, v4}, Llul;->g(Lufj;Ljava/lang/String;)V

    .line 1023
    .line 1024
    .line 1025
    invoke-interface/range {v23 .. v23}, Ljava/lang/Runnable;->run()V

    .line 1026
    .line 1027
    .line 1028
    monitor-enter v21

    .line 1029
    :try_start_28
    invoke-virtual {v1, v7, v4, v5, v6}, Llxo;->d(Llxn;Lzrn;IZ)V

    .line 1030
    .line 1031
    .line 1032
    monitor-exit v21

    .line 1033
    return-void

    .line 1034
    :goto_19
    monitor-exit v21
    :try_end_28
    .catchall {:try_start_28 .. :try_end_28} :catchall_e

    .line 1035
    throw v0

    .line 1036
    :catchall_e
    move-exception v0

    .line 1037
    goto :goto_19

    .line 1038
    :cond_20
    :try_start_29
    sget-object v3, Lzrn;->a:Lzrn;

    .line 1039
    .line 1040
    invoke-static {v3, v2}, Laaxe;->u(Laaxe;[B)Laaxe;

    .line 1041
    .line 1042
    .line 1043
    move-result-object v2

    .line 1044
    check-cast v2, Lzrn;
    :try_end_29
    .catch Laaya; {:try_start_29 .. :try_end_29} :catch_6
    .catchall {:try_start_29 .. :try_end_29} :catchall_11

    .line 1045
    .line 1046
    :try_start_2a
    invoke-virtual {v1, v7, v2, v0, v6}, Llxo;->d(Llxn;Lzrn;IZ)V

    .line 1047
    .line 1048
    .line 1049
    sget-object v0, Lufj;->cv:Lufj;

    .line 1050
    .line 1051
    move-object/from16 v8, v22

    .line 1052
    .line 1053
    check-cast v8, Llul;

    .line 1054
    .line 1055
    invoke-virtual {v8, v0, v4}, Llul;->g(Lufj;Ljava/lang/String;)V

    .line 1056
    .line 1057
    .line 1058
    monitor-exit v21
    :try_end_2a
    .catchall {:try_start_2a .. :try_end_2a} :catchall_f

    .line 1059
    sget-object v0, Lufj;->cl:Lufj;

    .line 1060
    .line 1061
    move-object/from16 v8, v22

    .line 1062
    .line 1063
    check-cast v8, Llul;

    .line 1064
    .line 1065
    invoke-virtual {v8, v0, v4}, Llul;->g(Lufj;Ljava/lang/String;)V

    .line 1066
    .line 1067
    .line 1068
    invoke-interface/range {v23 .. v23}, Ljava/lang/Runnable;->run()V

    .line 1069
    .line 1070
    .line 1071
    return-void

    .line 1072
    :catchall_f
    move-exception v0

    .line 1073
    move v13, v5

    .line 1074
    goto :goto_1b

    .line 1075
    :catch_6
    move-exception v0

    .line 1076
    :try_start_2b
    sget-object v2, Llxo;->a:Luey;

    .line 1077
    .line 1078
    const-string v3, "Could not parse TaskRetry result proto"

    .line 1079
    .line 1080
    invoke-virtual {v2, v0, v3}, Luey;->f(Ljava/lang/Throwable;Ljava/lang/String;)V

    .line 1081
    .line 1082
    .line 1083
    sget-object v0, Lufj;->cx:Lufj;

    .line 1084
    .line 1085
    move-object/from16 v8, v22

    .line 1086
    .line 1087
    check-cast v8, Llul;

    .line 1088
    .line 1089
    invoke-virtual {v8, v0, v4}, Llul;->g(Lufj;Ljava/lang/String;)V

    .line 1090
    .line 1091
    .line 1092
    monitor-exit v21
    :try_end_2b
    .catchall {:try_start_2b .. :try_end_2b} :catchall_11

    .line 1093
    sget-object v0, Lufj;->cl:Lufj;

    .line 1094
    .line 1095
    move-object/from16 v8, v22

    .line 1096
    .line 1097
    check-cast v8, Llul;

    .line 1098
    .line 1099
    invoke-virtual {v8, v0, v4}, Llul;->g(Lufj;Ljava/lang/String;)V

    .line 1100
    .line 1101
    .line 1102
    invoke-interface/range {v23 .. v23}, Ljava/lang/Runnable;->run()V

    .line 1103
    .line 1104
    .line 1105
    sget-object v2, Llxo;->b:Ljava/lang/Object;

    .line 1106
    .line 1107
    monitor-enter v2

    .line 1108
    :try_start_2c
    invoke-virtual {v1, v7, v4, v5, v6}, Llxo;->d(Llxn;Lzrn;IZ)V

    .line 1109
    .line 1110
    .line 1111
    monitor-exit v2

    .line 1112
    return-void

    .line 1113
    :goto_1a
    monitor-exit v2
    :try_end_2c
    .catchall {:try_start_2c .. :try_end_2c} :catchall_10

    .line 1114
    throw v0

    .line 1115
    :catchall_10
    move-exception v0

    .line 1116
    goto :goto_1a

    .line 1117
    :catchall_11
    move-exception v0

    .line 1118
    move v13, v6

    .line 1119
    :goto_1b
    :try_start_2d
    monitor-exit v21
    :try_end_2d
    .catchall {:try_start_2d .. :try_end_2d} :catchall_13

    .line 1120
    :try_start_2e
    throw v0
    :try_end_2e
    .catch Ljava/lang/RuntimeException; {:try_start_2e .. :try_end_2e} :catch_7
    .catchall {:try_start_2e .. :try_end_2e} :catchall_12

    .line 1121
    :catchall_12
    move-exception v0

    .line 1122
    move v14, v13

    .line 1123
    goto :goto_1e

    .line 1124
    :catch_7
    move-exception v0

    .line 1125
    move v14, v13

    .line 1126
    goto :goto_1f

    .line 1127
    :catchall_13
    move-exception v0

    .line 1128
    goto :goto_1b

    .line 1129
    :catch_8
    move-exception v0

    .line 1130
    :try_start_2f
    new-instance v2, Lycx;

    .line 1131
    .line 1132
    invoke-direct {v2, v0}, Lycx;-><init>(Ljava/lang/Throwable;)V

    .line 1133
    .line 1134
    .line 1135
    throw v2

    .line 1136
    :catch_9
    move-exception v0

    .line 1137
    sget-object v2, Llxo;->a:Luey;

    .line 1138
    .line 1139
    const-string v3, "Timed out while waiting for result callback"

    .line 1140
    .line 1141
    invoke-virtual {v2, v0, v3}, Luey;->j(Ljava/lang/Throwable;Ljava/lang/String;)V

    .line 1142
    .line 1143
    .line 1144
    sget-object v0, Lufj;->cu:Lufj;

    .line 1145
    .line 1146
    move-object/from16 v8, v22

    .line 1147
    .line 1148
    check-cast v8, Llul;

    .line 1149
    .line 1150
    invoke-virtual {v8, v0, v4}, Llul;->g(Lufj;Ljava/lang/String;)V
    :try_end_2f
    .catch Ljava/lang/RuntimeException; {:try_start_2f .. :try_end_2f} :catch_b
    .catchall {:try_start_2f .. :try_end_2f} :catchall_16

    .line 1151
    .line 1152
    .line 1153
    sget-object v0, Lufj;->cl:Lufj;

    .line 1154
    .line 1155
    move-object/from16 v8, v22

    .line 1156
    .line 1157
    check-cast v8, Llul;

    .line 1158
    .line 1159
    invoke-virtual {v8, v0, v4}, Llul;->g(Lufj;Ljava/lang/String;)V

    .line 1160
    .line 1161
    .line 1162
    invoke-interface/range {v23 .. v23}, Ljava/lang/Runnable;->run()V

    .line 1163
    .line 1164
    .line 1165
    sget-object v2, Llxo;->b:Ljava/lang/Object;

    .line 1166
    .line 1167
    monitor-enter v2

    .line 1168
    :try_start_30
    invoke-virtual {v1, v7, v4, v5, v6}, Llxo;->d(Llxn;Lzrn;IZ)V

    .line 1169
    .line 1170
    .line 1171
    monitor-exit v2

    .line 1172
    return-void

    .line 1173
    :goto_1c
    monitor-exit v2
    :try_end_30
    .catchall {:try_start_30 .. :try_end_30} :catchall_14

    .line 1174
    throw v0

    .line 1175
    :catchall_14
    move-exception v0

    .line 1176
    goto :goto_1c

    .line 1177
    :catch_a
    move-exception v0

    .line 1178
    :try_start_31
    sget-object v2, Llxo;->a:Luey;

    .line 1179
    .line 1180
    const-string v3, "Interrupted while waiting for result callback"

    .line 1181
    .line 1182
    invoke-virtual {v2, v0, v3}, Luey;->j(Ljava/lang/Throwable;Ljava/lang/String;)V

    .line 1183
    .line 1184
    .line 1185
    sget-object v0, Lufj;->ct:Lufj;

    .line 1186
    .line 1187
    move-object/from16 v8, v22

    .line 1188
    .line 1189
    check-cast v8, Llul;

    .line 1190
    .line 1191
    invoke-virtual {v8, v0, v4}, Llul;->g(Lufj;Ljava/lang/String;)V
    :try_end_31
    .catch Ljava/lang/RuntimeException; {:try_start_31 .. :try_end_31} :catch_b
    .catchall {:try_start_31 .. :try_end_31} :catchall_16

    .line 1192
    .line 1193
    .line 1194
    sget-object v0, Lufj;->cl:Lufj;

    .line 1195
    .line 1196
    move-object/from16 v8, v22

    .line 1197
    .line 1198
    check-cast v8, Llul;

    .line 1199
    .line 1200
    invoke-virtual {v8, v0, v4}, Llul;->g(Lufj;Ljava/lang/String;)V

    .line 1201
    .line 1202
    .line 1203
    invoke-interface/range {v23 .. v23}, Ljava/lang/Runnable;->run()V

    .line 1204
    .line 1205
    .line 1206
    sget-object v2, Llxo;->b:Ljava/lang/Object;

    .line 1207
    .line 1208
    monitor-enter v2

    .line 1209
    :try_start_32
    invoke-virtual {v1, v7, v4, v5, v6}, Llxo;->d(Llxn;Lzrn;IZ)V

    .line 1210
    .line 1211
    .line 1212
    monitor-exit v2

    .line 1213
    return-void

    .line 1214
    :goto_1d
    monitor-exit v2
    :try_end_32
    .catchall {:try_start_32 .. :try_end_32} :catchall_15

    .line 1215
    throw v0

    .line 1216
    :catchall_15
    move-exception v0

    .line 1217
    goto :goto_1d

    .line 1218
    :catchall_16
    move-exception v0

    .line 1219
    move v14, v6

    .line 1220
    :goto_1e
    move-object/from16 v10, v23

    .line 1221
    .line 1222
    goto/16 :goto_30

    .line 1223
    .line 1224
    :catch_b
    move-exception v0

    .line 1225
    move v14, v6

    .line 1226
    :goto_1f
    move-object/from16 v10, v23

    .line 1227
    .line 1228
    goto/16 :goto_2f

    .line 1229
    .line 1230
    :catch_c
    move-exception v0

    .line 1231
    :goto_20
    :try_start_33
    sget-object v2, Llxo;->a:Luey;

    .line 1232
    .line 1233
    const-string v3, "Failed to call runTraining, process probably already died"

    .line 1234
    .line 1235
    invoke-virtual {v2, v0, v3}, Luey;->j(Ljava/lang/Throwable;Ljava/lang/String;)V

    .line 1236
    .line 1237
    .line 1238
    sget-object v0, Lufj;->cp:Lufj;

    .line 1239
    .line 1240
    move-object/from16 v8, v22

    .line 1241
    .line 1242
    check-cast v8, Llul;

    .line 1243
    .line 1244
    invoke-virtual {v8, v0, v4}, Llul;->g(Lufj;Ljava/lang/String;)V

    .line 1245
    .line 1246
    .line 1247
    monitor-exit v21
    :try_end_33
    .catchall {:try_start_33 .. :try_end_33} :catchall_18

    .line 1248
    sget-object v0, Lufj;->cl:Lufj;

    .line 1249
    .line 1250
    move-object/from16 v8, v22

    .line 1251
    .line 1252
    check-cast v8, Llul;

    .line 1253
    .line 1254
    invoke-virtual {v8, v0, v4}, Llul;->g(Lufj;Ljava/lang/String;)V

    .line 1255
    .line 1256
    .line 1257
    invoke-interface/range {v23 .. v23}, Ljava/lang/Runnable;->run()V

    .line 1258
    .line 1259
    .line 1260
    sget-object v2, Llxo;->b:Ljava/lang/Object;

    .line 1261
    .line 1262
    monitor-enter v2

    .line 1263
    :try_start_34
    invoke-virtual {v1, v7, v4, v5, v6}, Llxo;->d(Llxn;Lzrn;IZ)V

    .line 1264
    .line 1265
    .line 1266
    monitor-exit v2

    .line 1267
    return-void

    .line 1268
    :goto_21
    monitor-exit v2
    :try_end_34
    .catchall {:try_start_34 .. :try_end_34} :catchall_17

    .line 1269
    throw v0

    .line 1270
    :catchall_17
    move-exception v0

    .line 1271
    goto :goto_21

    .line 1272
    :catchall_18
    move-exception v0

    .line 1273
    goto :goto_23

    .line 1274
    :catchall_19
    move-exception v0

    .line 1275
    move-object/from16 v22, v8

    .line 1276
    .line 1277
    move v5, v13

    .line 1278
    :goto_22
    move v6, v14

    .line 1279
    move-object/from16 v23, v15

    .line 1280
    .line 1281
    const/4 v4, 0x0

    .line 1282
    goto :goto_23

    .line 1283
    :catchall_1a
    move-exception v0

    .line 1284
    move-object/from16 v22, v8

    .line 1285
    .line 1286
    move-object v4, v10

    .line 1287
    move v5, v13

    .line 1288
    move v6, v14

    .line 1289
    move-object/from16 v23, v15

    .line 1290
    .line 1291
    :goto_23
    move-object/from16 v10, v23

    .line 1292
    .line 1293
    goto :goto_26

    .line 1294
    :catch_d
    move-exception v0

    .line 1295
    move-object/from16 v22, v8

    .line 1296
    .line 1297
    move-object v4, v10

    .line 1298
    move v5, v13

    .line 1299
    move v6, v14

    .line 1300
    :try_start_35
    sget-object v2, Llxo;->a:Luey;

    .line 1301
    .line 1302
    const-string v3, "Could not link to death, process probably already died"

    .line 1303
    .line 1304
    invoke-virtual {v2, v0, v3}, Luey;->j(Ljava/lang/Throwable;Ljava/lang/String;)V

    .line 1305
    .line 1306
    .line 1307
    sget-object v0, Lufj;->cp:Lufj;

    .line 1308
    .line 1309
    move-object/from16 v8, v22

    .line 1310
    .line 1311
    check-cast v8, Llul;

    .line 1312
    .line 1313
    invoke-virtual {v8, v0, v4}, Llul;->g(Lufj;Ljava/lang/String;)V

    .line 1314
    .line 1315
    .line 1316
    monitor-exit v21
    :try_end_35
    .catchall {:try_start_35 .. :try_end_35} :catchall_1c

    .line 1317
    sget-object v0, Lufj;->cl:Lufj;

    .line 1318
    .line 1319
    move-object/from16 v8, v22

    .line 1320
    .line 1321
    check-cast v8, Llul;

    .line 1322
    .line 1323
    invoke-virtual {v8, v0, v4}, Llul;->g(Lufj;Ljava/lang/String;)V

    .line 1324
    .line 1325
    .line 1326
    sget-object v2, Llxo;->b:Ljava/lang/Object;

    .line 1327
    .line 1328
    monitor-enter v2

    .line 1329
    :try_start_36
    invoke-virtual {v1, v7, v4, v5, v6}, Llxo;->d(Llxn;Lzrn;IZ)V

    .line 1330
    .line 1331
    .line 1332
    monitor-exit v2

    .line 1333
    goto :goto_28

    .line 1334
    :goto_24
    monitor-exit v2
    :try_end_36
    .catchall {:try_start_36 .. :try_end_36} :catchall_1b

    .line 1335
    throw v0

    .line 1336
    :catchall_1b
    move-exception v0

    .line 1337
    goto :goto_24

    .line 1338
    :catchall_1c
    move-exception v0

    .line 1339
    goto :goto_25

    .line 1340
    :catchall_1d
    move-exception v0

    .line 1341
    move-object/from16 v22, v8

    .line 1342
    .line 1343
    move-object v4, v10

    .line 1344
    move v5, v13

    .line 1345
    move v6, v14

    .line 1346
    :goto_25
    move-object v10, v4

    .line 1347
    :goto_26
    :try_start_37
    monitor-exit v21
    :try_end_37
    .catchall {:try_start_37 .. :try_end_37} :catchall_1f

    .line 1348
    :try_start_38
    throw v0
    :try_end_38
    .catch Ljava/lang/RuntimeException; {:try_start_38 .. :try_end_38} :catch_e
    .catchall {:try_start_38 .. :try_end_38} :catchall_1e

    .line 1349
    :catchall_1e
    move-exception v0

    .line 1350
    goto/16 :goto_2c

    .line 1351
    .line 1352
    :catch_e
    move-exception v0

    .line 1353
    goto/16 :goto_2e

    .line 1354
    .line 1355
    :catchall_1f
    move-exception v0

    .line 1356
    goto :goto_26

    .line 1357
    :catch_f
    move-exception v0

    .line 1358
    move-object/from16 v22, v8

    .line 1359
    .line 1360
    move-object v4, v10

    .line 1361
    move v5, v13

    .line 1362
    move v6, v14

    .line 1363
    :try_start_39
    new-instance v2, Lycx;

    .line 1364
    .line 1365
    invoke-direct {v2, v0}, Lycx;-><init>(Ljava/lang/Throwable;)V

    .line 1366
    .line 1367
    .line 1368
    throw v2

    .line 1369
    :catch_10
    move-exception v0

    .line 1370
    move-object/from16 v22, v8

    .line 1371
    .line 1372
    move-object v4, v10

    .line 1373
    move v5, v13

    .line 1374
    move v6, v14

    .line 1375
    sget-object v2, Lufj;->co:Lufj;

    .line 1376
    .line 1377
    move-object/from16 v8, v22

    .line 1378
    .line 1379
    check-cast v8, Llul;

    .line 1380
    .line 1381
    invoke-virtual {v8, v2, v4}, Llul;->g(Lufj;Ljava/lang/String;)V

    .line 1382
    .line 1383
    .line 1384
    sget-object v2, Llxo;->a:Luey;

    .line 1385
    .line 1386
    const-string v3, "Timed out while waiting for service connection"

    .line 1387
    .line 1388
    invoke-virtual {v2, v0, v3}, Luey;->j(Ljava/lang/Throwable;Ljava/lang/String;)V
    :try_end_39
    .catch Ljava/lang/RuntimeException; {:try_start_39 .. :try_end_39} :catch_12
    .catchall {:try_start_39 .. :try_end_39} :catchall_23

    .line 1389
    .line 1390
    .line 1391
    sget-object v0, Lufj;->cl:Lufj;

    .line 1392
    .line 1393
    move-object/from16 v8, v22

    .line 1394
    .line 1395
    check-cast v8, Llul;

    .line 1396
    .line 1397
    invoke-virtual {v8, v0, v4}, Llul;->g(Lufj;Ljava/lang/String;)V

    .line 1398
    .line 1399
    .line 1400
    sget-object v2, Llxo;->b:Ljava/lang/Object;

    .line 1401
    .line 1402
    monitor-enter v2

    .line 1403
    :try_start_3a
    invoke-virtual {v1, v7, v4, v5, v6}, Llxo;->d(Llxn;Lzrn;IZ)V

    .line 1404
    .line 1405
    .line 1406
    monitor-exit v2

    .line 1407
    goto :goto_28

    .line 1408
    :goto_27
    monitor-exit v2
    :try_end_3a
    .catchall {:try_start_3a .. :try_end_3a} :catchall_20

    .line 1409
    throw v0

    .line 1410
    :catchall_20
    move-exception v0

    .line 1411
    goto :goto_27

    .line 1412
    :catch_11
    move-exception v0

    .line 1413
    move-object/from16 v22, v8

    .line 1414
    .line 1415
    move-object v4, v10

    .line 1416
    move v5, v13

    .line 1417
    move v6, v14

    .line 1418
    :try_start_3b
    sget-object v2, Lufj;->cn:Lufj;

    .line 1419
    .line 1420
    move-object/from16 v8, v22

    .line 1421
    .line 1422
    check-cast v8, Llul;

    .line 1423
    .line 1424
    invoke-virtual {v8, v2, v4}, Llul;->g(Lufj;Ljava/lang/String;)V

    .line 1425
    .line 1426
    .line 1427
    sget-object v2, Llxo;->a:Luey;

    .line 1428
    .line 1429
    const-string v3, "Interrupted while waiting for service connection"

    .line 1430
    .line 1431
    invoke-virtual {v2, v0, v3}, Luey;->j(Ljava/lang/Throwable;Ljava/lang/String;)V
    :try_end_3b
    .catch Ljava/lang/RuntimeException; {:try_start_3b .. :try_end_3b} :catch_12
    .catchall {:try_start_3b .. :try_end_3b} :catchall_23

    .line 1432
    .line 1433
    .line 1434
    sget-object v0, Lufj;->cl:Lufj;

    .line 1435
    .line 1436
    move-object/from16 v8, v22

    .line 1437
    .line 1438
    check-cast v8, Llul;

    .line 1439
    .line 1440
    invoke-virtual {v8, v0, v4}, Llul;->g(Lufj;Ljava/lang/String;)V

    .line 1441
    .line 1442
    .line 1443
    sget-object v2, Llxo;->b:Ljava/lang/Object;

    .line 1444
    .line 1445
    monitor-enter v2

    .line 1446
    :try_start_3c
    invoke-virtual {v1, v7, v4, v5, v6}, Llxo;->d(Llxn;Lzrn;IZ)V

    .line 1447
    .line 1448
    .line 1449
    monitor-exit v2

    .line 1450
    :goto_28
    return-void

    .line 1451
    :goto_29
    monitor-exit v2
    :try_end_3c
    .catchall {:try_start_3c .. :try_end_3c} :catchall_21

    .line 1452
    throw v0

    .line 1453
    :catchall_21
    move-exception v0

    .line 1454
    goto :goto_29

    .line 1455
    :catchall_22
    move-exception v0

    .line 1456
    move-object/from16 v22, v8

    .line 1457
    .line 1458
    move-object v4, v10

    .line 1459
    move v5, v13

    .line 1460
    move v6, v14

    .line 1461
    :goto_2a
    :try_start_3d
    monitor-exit v21
    :try_end_3d
    .catchall {:try_start_3d .. :try_end_3d} :catchall_24

    .line 1462
    :try_start_3e
    throw v0
    :try_end_3e
    .catch Ljava/lang/RuntimeException; {:try_start_3e .. :try_end_3e} :catch_12
    .catchall {:try_start_3e .. :try_end_3e} :catchall_23

    .line 1463
    :catchall_23
    move-exception v0

    .line 1464
    goto :goto_2b

    .line 1465
    :catch_12
    move-exception v0

    .line 1466
    goto :goto_2d

    .line 1467
    :catchall_24
    move-exception v0

    .line 1468
    goto :goto_2a

    .line 1469
    :catchall_25
    move-exception v0

    .line 1470
    move-object/from16 v22, v8

    .line 1471
    .line 1472
    move-object v4, v10

    .line 1473
    move v5, v13

    .line 1474
    move v6, v14

    .line 1475
    :goto_2b
    move-object v10, v4

    .line 1476
    :goto_2c
    move v14, v6

    .line 1477
    goto :goto_30

    .line 1478
    :catch_13
    move-exception v0

    .line 1479
    move-object/from16 v22, v8

    .line 1480
    .line 1481
    move-object v4, v10

    .line 1482
    move v5, v13

    .line 1483
    move v6, v14

    .line 1484
    :goto_2d
    move-object v10, v4

    .line 1485
    :goto_2e
    move v14, v6

    .line 1486
    :goto_2f
    :try_start_3f
    sget-object v2, Lufj;->cy:Lufj;

    .line 1487
    .line 1488
    move-object/from16 v8, v22

    .line 1489
    .line 1490
    check-cast v8, Llul;

    .line 1491
    .line 1492
    invoke-virtual {v8, v2, v4}, Llul;->g(Lufj;Ljava/lang/String;)V

    .line 1493
    .line 1494
    .line 1495
    throw v0
    :try_end_3f
    .catchall {:try_start_3f .. :try_end_3f} :catchall_26

    .line 1496
    :catchall_26
    move-exception v0

    .line 1497
    :goto_30
    sget-object v2, Lufj;->cl:Lufj;

    .line 1498
    .line 1499
    move-object/from16 v8, v22

    .line 1500
    .line 1501
    check-cast v8, Llul;

    .line 1502
    .line 1503
    invoke-virtual {v8, v2, v4}, Llul;->g(Lufj;Ljava/lang/String;)V

    .line 1504
    .line 1505
    .line 1506
    if-eqz v10, :cond_21

    .line 1507
    .line 1508
    invoke-interface {v10}, Ljava/lang/Runnable;->run()V

    .line 1509
    .line 1510
    .line 1511
    :cond_21
    if-nez v14, :cond_22

    .line 1512
    .line 1513
    sget-object v2, Llxo;->b:Ljava/lang/Object;

    .line 1514
    .line 1515
    monitor-enter v2

    .line 1516
    :try_start_40
    invoke-virtual {v1, v7, v4, v5, v6}, Llxo;->d(Llxn;Lzrn;IZ)V

    .line 1517
    .line 1518
    .line 1519
    monitor-exit v2

    .line 1520
    goto :goto_32

    .line 1521
    :goto_31
    monitor-exit v2
    :try_end_40
    .catchall {:try_start_40 .. :try_end_40} :catchall_27

    .line 1522
    throw v0

    .line 1523
    :catchall_27
    move-exception v0

    .line 1524
    goto :goto_31

    .line 1525
    :cond_22
    :goto_32
    throw v0
.end method

.method public final d(Llxn;Lzrn;IZ)V
    .locals 6

    .line 1
    iget-object v0, p0, Llxo;->d:Llxn;

    .line 2
    .line 3
    if-ne v0, p1, :cond_3

    .line 4
    .line 5
    const/4 v0, 0x0

    .line 6
    iput-object v0, p0, Llxo;->d:Llxn;

    .line 7
    .line 8
    if-nez p2, :cond_1

    .line 9
    .line 10
    sget-object v0, Llxo;->a:Luey;

    .line 11
    .line 12
    iget-object v1, p1, Llxn;->h:Llwu;

    .line 13
    .line 14
    invoke-static {v1}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 15
    .line 16
    .line 17
    move-result-object v1

    .line 18
    new-instance v2, Ljava/lang/StringBuilder;

    .line 19
    .line 20
    const-string v3, "Cancelling: "

    .line 21
    .line 22
    invoke-direct {v2, v3}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 23
    .line 24
    .line 25
    invoke-virtual {v2, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 26
    .line 27
    .line 28
    const-string v1, " - "

    .line 29
    .line 30
    invoke-virtual {v2, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 31
    .line 32
    .line 33
    invoke-virtual {v2, p4}, Ljava/lang/StringBuilder;->append(Z)Ljava/lang/StringBuilder;

    .line 34
    .line 35
    .line 36
    invoke-virtual {v2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 37
    .line 38
    .line 39
    move-result-object v1

    .line 40
    invoke-virtual {v0, v1}, Luey;->h(Ljava/lang/String;)V

    .line 41
    .line 42
    .line 43
    iget-object v0, p1, Llxn;->h:Llwu;

    .line 44
    .line 45
    if-eqz v0, :cond_0

    .line 46
    .line 47
    :try_start_0
    iget-wide v1, p1, Llxn;->b:J

    .line 48
    .line 49
    invoke-interface {v0, v1, v2}, Llwu;->e(J)V
    :try_end_0
    .catch Landroid/os/RemoteException; {:try_start_0 .. :try_end_0} :catch_0

    .line 50
    .line 51
    .line 52
    :catch_0
    :cond_0
    if-eqz p4, :cond_1

    .line 53
    .line 54
    iget-object p4, p1, Llxn;->f:Lycb;

    .line 55
    .line 56
    const/4 v0, 0x1

    .line 57
    invoke-interface {p4, v0}, Lycb;->cancel(Z)Z

    .line 58
    .line 59
    .line 60
    :cond_1
    iget-object p4, p1, Llxn;->g:Landroid/content/ServiceConnection;

    .line 61
    .line 62
    if-eqz p4, :cond_2

    .line 63
    .line 64
    :try_start_1
    iget-object v0, p0, Llxo;->c:Landroid/content/Context;

    .line 65
    .line 66
    invoke-virtual {v0, p4}, Landroid/content/Context;->unbindService(Landroid/content/ServiceConnection;)V
    :try_end_1
    .catch Ljava/lang/IllegalArgumentException; {:try_start_1 .. :try_end_1} :catch_1

    .line 67
    .line 68
    .line 69
    goto :goto_0

    .line 70
    :catch_1
    sget-object p4, Lufj;->cs:Lufj;

    .line 71
    .line 72
    invoke-virtual {p0, p4}, Llxo;->e(Lufj;)V

    .line 73
    .line 74
    .line 75
    :cond_2
    :goto_0
    iget-object p4, p1, Llxn;->c:Lufm;

    .line 76
    .line 77
    iget-object v2, p4, Lufm;->f:Ljava/lang/String;

    .line 78
    .line 79
    invoke-static {p4}, Llxo;->a(Lufm;)Llxp;

    .line 80
    .line 81
    .line 82
    move-result-object v3

    .line 83
    iget-object v0, p0, Llxo;->h:Lmaw;

    .line 84
    .line 85
    iget v1, p1, Llxn;->a:I

    .line 86
    .line 87
    move-object v4, p2

    .line 88
    move v5, p3

    .line 89
    invoke-virtual/range {v0 .. v5}, Lmaw;->f(ILjava/lang/String;Llxp;Lzrn;I)Lycb;

    .line 90
    .line 91
    .line 92
    move-result-object p2

    .line 93
    invoke-static {p2}, Lxku;->at(Ljava/util/concurrent/Future;)Ljava/lang/Object;

    .line 94
    .line 95
    .line 96
    iget-object p0, p0, Llxo;->m:Lkpp;

    .line 97
    .line 98
    iget-object p1, p1, Llxn;->d:Ljava/lang/Object;

    .line 99
    .line 100
    iget-object p0, p0, Lkpp;->a:Ljava/lang/Object;

    .line 101
    .line 102
    check-cast p0, Landroid/app/job/JobService;

    .line 103
    .line 104
    check-cast p1, Landroid/app/job/JobParameters;

    .line 105
    .line 106
    const/4 p2, 0x0

    .line 107
    invoke-virtual {p0, p1, p2}, Landroid/app/job/JobService;->jobFinished(Landroid/app/job/JobParameters;Z)V

    .line 108
    .line 109
    .line 110
    :cond_3
    return-void
.end method

.method public final e(Lufj;)V
    .locals 2

    .line 1
    sget-object v0, Llxo;->b:Ljava/lang/Object;

    .line 2
    .line 3
    monitor-enter v0

    .line 4
    :try_start_0
    iget-object v1, p0, Llxo;->d:Llxn;

    .line 5
    .line 6
    if-eqz v1, :cond_0

    .line 7
    .line 8
    iget-object p0, v1, Llxn;->e:Llug;

    .line 9
    .line 10
    check-cast p0, Llul;

    .line 11
    .line 12
    const/4 v1, 0x0

    .line 13
    invoke-virtual {p0, p1, v1}, Llul;->g(Lufj;Ljava/lang/String;)V

    .line 14
    .line 15
    .line 16
    goto :goto_0

    .line 17
    :cond_0
    iget-object p0, p0, Llxo;->i:Llug;

    .line 18
    .line 19
    invoke-interface {p0, p1}, Llug;->e(Lufj;)V

    .line 20
    .line 21
    .line 22
    :goto_0
    monitor-exit v0

    .line 23
    return-void

    .line 24
    :goto_1
    monitor-exit v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 25
    throw p0

    .line 26
    :catchall_0
    move-exception p0

    .line 27
    goto :goto_1
.end method

.method public final f(ZLjava/lang/String;Lufk;)Z
    .locals 1

    .line 1
    iget-object v0, p0, Llxo;->k:Lugo;

    .line 2
    .line 3
    if-eqz p1, :cond_0

    .line 4
    .line 5
    invoke-interface {v0, p3, p2}, Lugo;->a(Lufk;Ljava/lang/String;)Ljava/util/Set;

    .line 6
    .line 7
    .line 8
    move-result-object p1

    .line 9
    goto :goto_0

    .line 10
    :cond_0
    invoke-interface {v0, p3, p2}, Lugo;->b(Lufk;Ljava/lang/String;)Ljava/util/Set;

    .line 11
    .line 12
    .line 13
    move-result-object p1

    .line 14
    :goto_0
    invoke-interface {p1}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 15
    .line 16
    .line 17
    move-result-object p2

    .line 18
    :goto_1
    invoke-interface {p2}, Ljava/util/Iterator;->hasNext()Z

    .line 19
    .line 20
    .line 21
    move-result p3

    .line 22
    if-eqz p3, :cond_5

    .line 23
    .line 24
    invoke-interface {p2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 25
    .line 26
    .line 27
    move-result-object p3

    .line 28
    check-cast p3, Lugn;

    .line 29
    .line 30
    invoke-virtual {p3}, Lugn;->ordinal()I

    .line 31
    .line 32
    .line 33
    move-result p3

    .line 34
    if-eqz p3, :cond_3

    .line 35
    .line 36
    const/4 v0, 0x1

    .line 37
    if-eq p3, v0, :cond_2

    .line 38
    .line 39
    const/4 v0, 0x2

    .line 40
    if-eq p3, v0, :cond_1

    .line 41
    .line 42
    const/4 v0, 0x3

    .line 43
    if-ne p3, v0, :cond_4

    .line 44
    .line 45
    sget-object p3, Lufj;->cB:Lufj;

    .line 46
    .line 47
    invoke-virtual {p0, p3}, Llxo;->e(Lufj;)V

    .line 48
    .line 49
    .line 50
    goto :goto_2

    .line 51
    :cond_1
    sget-object p3, Lufj;->cD:Lufj;

    .line 52
    .line 53
    invoke-virtual {p0, p3}, Llxo;->e(Lufj;)V

    .line 54
    .line 55
    .line 56
    goto :goto_2

    .line 57
    :cond_2
    sget-object p3, Lufj;->cz:Lufj;

    .line 58
    .line 59
    invoke-virtual {p0, p3}, Llxo;->e(Lufj;)V

    .line 60
    .line 61
    .line 62
    goto :goto_2

    .line 63
    :cond_3
    sget-object p3, Lufj;->cA:Lufj;

    .line 64
    .line 65
    invoke-virtual {p0, p3}, Llxo;->e(Lufj;)V

    .line 66
    .line 67
    .line 68
    :cond_4
    :goto_2
    goto :goto_1

    .line 69
    :cond_5
    invoke-interface {p1}, Ljava/util/Set;->isEmpty()Z

    .line 70
    .line 71
    .line 72
    move-result p0

    .line 73
    return p0
.end method

.method public final g(I)V
    .locals 8

    .line 1
    :try_start_0
    iget-object v0, p0, Llxo;->i:Llug;

    .line 2
    .line 3
    sget-object v1, Lufj;->ch:Lufj;

    .line 4
    .line 5
    invoke-interface {v0, v1}, Llug;->e(Lufj;)V

    .line 6
    .line 7
    .line 8
    sget-object v0, Llxo;->b:Ljava/lang/Object;

    .line 9
    .line 10
    monitor-enter v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_1

    .line 11
    :try_start_1
    iget-object v1, p0, Llxo;->d:Llxn;

    .line 12
    .line 13
    if-nez v1, :cond_0

    .line 14
    .line 15
    monitor-exit v0

    .line 16
    goto :goto_2

    .line 17
    :cond_0
    iget-object v1, v1, Llxn;->c:Lufm;

    .line 18
    .line 19
    iget-object v2, v1, Lufm;->f:Ljava/lang/String;

    .line 20
    .line 21
    iget v3, v1, Lufm;->c:I

    .line 22
    .line 23
    const/4 v4, 0x4

    .line 24
    const/4 v5, 0x0

    .line 25
    if-ne v3, v4, :cond_2

    .line 26
    .line 27
    if-ne v3, v4, :cond_1

    .line 28
    .line 29
    iget-object v1, v1, Lufm;->d:Ljava/lang/Object;

    .line 30
    .line 31
    check-cast v1, Lufg;

    .line 32
    .line 33
    goto :goto_0

    .line 34
    :cond_1
    sget-object v1, Lufg;->a:Lufg;

    .line 35
    .line 36
    :goto_0
    iget-object v1, v1, Lufg;->c:Ljava/lang/String;

    .line 37
    .line 38
    goto :goto_1

    .line 39
    :cond_2
    move-object v1, v5

    .line 40
    :goto_1
    iget-object v3, p0, Llxo;->c:Landroid/content/Context;

    .line 41
    .line 42
    invoke-virtual {v3}, Landroid/content/Context;->getPackageName()Ljava/lang/String;

    .line 43
    .line 44
    .line 45
    move-result-object v3

    .line 46
    new-instance v4, Ljava/lang/StringBuilder;

    .line 47
    .line 48
    invoke-direct {v4}, Ljava/lang/StringBuilder;-><init>()V

    .line 49
    .line 50
    .line 51
    invoke-virtual {v4, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 52
    .line 53
    .line 54
    const/16 v3, 0x2f

    .line 55
    .line 56
    invoke-virtual {v4, v3}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 57
    .line 58
    .line 59
    invoke-virtual {v4, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 60
    .line 61
    .line 62
    invoke-virtual {v4}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 63
    .line 64
    .line 65
    move-result-object v2

    .line 66
    invoke-static {v1}, Lwcs;->bF(Ljava/lang/String;)Ljava/lang/String;

    .line 67
    .line 68
    .line 69
    move-result-object v1

    .line 70
    invoke-static {v2, v1}, Lvki;->G(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 71
    .line 72
    .line 73
    move-result-object v1

    .line 74
    iget-object v2, p0, Llxo;->i:Llug;

    .line 75
    .line 76
    iget-object v3, p0, Llxo;->g:Llty;

    .line 77
    .line 78
    iget-object v4, p0, Llxo;->d:Llxn;

    .line 79
    .line 80
    iget-wide v6, v4, Llxn;->b:J

    .line 81
    .line 82
    invoke-static {v2, v3, v1, v6, v7}, Lvki;->F(Llug;Llty;Ljava/lang/String;J)Lxxl;

    .line 83
    .line 84
    .line 85
    move-result-object v1

    .line 86
    int-to-long v3, p1

    .line 87
    const/16 p1, 0x12

    .line 88
    .line 89
    invoke-interface {v2, p1, v1, v3, v4}, Llug;->i(ILxxl;J)V

    .line 90
    .line 91
    .line 92
    iget-object p1, p0, Llxo;->d:Llxn;

    .line 93
    .line 94
    iget-object p1, p1, Llxn;->e:Llug;

    .line 95
    .line 96
    sget-object v1, Lufj;->cj:Lufj;

    .line 97
    .line 98
    check-cast p1, Llul;

    .line 99
    .line 100
    invoke-virtual {p1, v1, v5}, Llul;->g(Lufj;Ljava/lang/String;)V

    .line 101
    .line 102
    .line 103
    iget-object p1, p0, Llxo;->d:Llxn;

    .line 104
    .line 105
    const/4 v1, 0x1

    .line 106
    invoke-virtual {p0, p1, v5, v1, v1}, Llxo;->d(Llxn;Lzrn;IZ)V

    .line 107
    .line 108
    .line 109
    monitor-exit v0

    .line 110
    :goto_2
    return-void

    .line 111
    :goto_3
    monitor-exit v0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 112
    :try_start_2
    throw p1
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_1

    .line 113
    :catchall_0
    move-exception p1

    .line 114
    goto :goto_3

    .line 115
    :catchall_1
    move-exception p1

    .line 116
    iget-object v0, p0, Llxo;->i:Llug;

    .line 117
    .line 118
    sget-object v1, Lufj;->ci:Lufj;

    .line 119
    .line 120
    invoke-interface {v0, v1}, Llug;->e(Lufj;)V

    .line 121
    .line 122
    .line 123
    iget-object p0, p0, Llxo;->c:Landroid/content/Context;

    .line 124
    .line 125
    invoke-static {p0, p1}, Lotv;->w(Landroid/content/Context;Ljava/lang/Throwable;)V

    .line 126
    .line 127
    .line 128
    throw p1
.end method
