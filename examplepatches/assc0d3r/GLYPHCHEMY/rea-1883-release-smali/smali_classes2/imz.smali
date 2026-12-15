.class public final Limz;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Lxhg;

.field static b:Limz;

.field public static final c:Lmln;

.field public static final d:Lmln;

.field static volatile e:Landroid/os/HandlerThread;


# instance fields
.field f:Landroid/os/Handler;

.field g:Limx;

.field private final h:Limv;

.field private final i:Ljava/util/List;

.field private j:Lmly;

.field private final k:Lqhw;

.field private final l:Limu;


# direct methods
.method static constructor <clinit>()V
    .locals 8

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/mozc/session/SessionExecutor"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Limz;->a:Lxhg;

    .line 8
    .line 9
    sget-object v0, Lmln;->a:Lmln;

    .line 10
    .line 11
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    invoke-virtual {v0}, Laawz;->O()V

    .line 16
    .line 17
    .line 18
    iget-object v1, v0, Laawz;->b:Laaxe;

    .line 19
    .line 20
    check-cast v1, Lmln;

    .line 21
    .line 22
    iget v2, v1, Lmln;->b:I

    .line 23
    .line 24
    or-int/lit16 v2, v2, 0x100

    .line 25
    .line 26
    iput v2, v1, Lmln;->b:I

    .line 27
    .line 28
    const/4 v2, 0x7

    .line 29
    iput v2, v1, Lmln;->k:I

    .line 30
    .line 31
    invoke-virtual {v0}, Laawz;->O()V

    .line 32
    .line 33
    .line 34
    iget-object v1, v0, Laawz;->b:Laaxe;

    .line 35
    .line 36
    check-cast v1, Lmln;

    .line 37
    .line 38
    iget v3, v1, Lmln;->b:I

    .line 39
    .line 40
    or-int/lit8 v3, v3, 0x2

    .line 41
    .line 42
    iput v3, v1, Lmln;->b:I

    .line 43
    .line 44
    const/4 v3, 0x1

    .line 45
    iput-boolean v3, v1, Lmln;->d:Z

    .line 46
    .line 47
    invoke-virtual {v0}, Laawz;->O()V

    .line 48
    .line 49
    .line 50
    iget-object v1, v0, Laawz;->b:Laaxe;

    .line 51
    .line 52
    check-cast v1, Lmln;

    .line 53
    .line 54
    iget v4, v1, Lmln;->b:I

    .line 55
    .line 56
    or-int/2addr v4, v3

    .line 57
    iput v4, v1, Lmln;->b:I

    .line 58
    .line 59
    iput-boolean v3, v1, Lmln;->c:Z

    .line 60
    .line 61
    invoke-virtual {v0}, Laawz;->O()V

    .line 62
    .line 63
    .line 64
    iget-object v1, v0, Laawz;->b:Laaxe;

    .line 65
    .line 66
    check-cast v1, Lmln;

    .line 67
    .line 68
    iget v4, v1, Lmln;->b:I

    .line 69
    .line 70
    or-int/lit8 v4, v4, 0x20

    .line 71
    .line 72
    iput v4, v1, Lmln;->b:I

    .line 73
    .line 74
    const/4 v4, 0x0

    .line 75
    iput-boolean v4, v1, Lmln;->h:Z

    .line 76
    .line 77
    invoke-virtual {v0}, Laawz;->O()V

    .line 78
    .line 79
    .line 80
    iget-object v1, v0, Laawz;->b:Laaxe;

    .line 81
    .line 82
    check-cast v1, Lmln;

    .line 83
    .line 84
    iget v5, v1, Lmln;->b:I

    .line 85
    .line 86
    or-int/lit16 v5, v5, 0x80

    .line 87
    .line 88
    iput v5, v1, Lmln;->b:I

    .line 89
    .line 90
    iput-boolean v3, v1, Lmln;->j:Z

    .line 91
    .line 92
    invoke-virtual {v0}, Laawz;->O()V

    .line 93
    .line 94
    .line 95
    iget-object v1, v0, Laawz;->b:Laaxe;

    .line 96
    .line 97
    check-cast v1, Lmln;

    .line 98
    .line 99
    iget v5, v1, Lmln;->b:I

    .line 100
    .line 101
    const v6, 0x8000

    .line 102
    .line 103
    .line 104
    or-int/2addr v5, v6

    .line 105
    iput v5, v1, Lmln;->b:I

    .line 106
    .line 107
    iput-boolean v3, v1, Lmln;->q:Z

    .line 108
    .line 109
    invoke-virtual {v0}, Laawz;->O()V

    .line 110
    .line 111
    .line 112
    iget-object v1, v0, Laawz;->b:Laaxe;

    .line 113
    .line 114
    check-cast v1, Lmln;

    .line 115
    .line 116
    iput v3, v1, Lmln;->u:I

    .line 117
    .line 118
    iget v5, v1, Lmln;->b:I

    .line 119
    .line 120
    const/high16 v7, 0x80000

    .line 121
    .line 122
    or-int/2addr v5, v7

    .line 123
    iput v5, v1, Lmln;->b:I

    .line 124
    .line 125
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 126
    .line 127
    .line 128
    move-result-object v0

    .line 129
    check-cast v0, Lmln;

    .line 130
    .line 131
    sput-object v0, Limz;->c:Lmln;

    .line 132
    .line 133
    sget-object v0, Lmln;->a:Lmln;

    .line 134
    .line 135
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 136
    .line 137
    .line 138
    move-result-object v0

    .line 139
    invoke-virtual {v0}, Laawz;->O()V

    .line 140
    .line 141
    .line 142
    iget-object v1, v0, Laawz;->b:Laaxe;

    .line 143
    .line 144
    check-cast v1, Lmln;

    .line 145
    .line 146
    iget v5, v1, Lmln;->b:I

    .line 147
    .line 148
    or-int/lit16 v5, v5, 0x100

    .line 149
    .line 150
    iput v5, v1, Lmln;->b:I

    .line 151
    .line 152
    iput v2, v1, Lmln;->k:I

    .line 153
    .line 154
    invoke-virtual {v0}, Laawz;->O()V

    .line 155
    .line 156
    .line 157
    iget-object v1, v0, Laawz;->b:Laaxe;

    .line 158
    .line 159
    check-cast v1, Lmln;

    .line 160
    .line 161
    iget v2, v1, Lmln;->b:I

    .line 162
    .line 163
    or-int/lit8 v2, v2, 0x2

    .line 164
    .line 165
    iput v2, v1, Lmln;->b:I

    .line 166
    .line 167
    iput-boolean v3, v1, Lmln;->d:Z

    .line 168
    .line 169
    invoke-virtual {v0}, Laawz;->O()V

    .line 170
    .line 171
    .line 172
    iget-object v1, v0, Laawz;->b:Laaxe;

    .line 173
    .line 174
    check-cast v1, Lmln;

    .line 175
    .line 176
    iget v2, v1, Lmln;->b:I

    .line 177
    .line 178
    or-int/2addr v2, v3

    .line 179
    iput v2, v1, Lmln;->b:I

    .line 180
    .line 181
    iput-boolean v3, v1, Lmln;->c:Z

    .line 182
    .line 183
    invoke-virtual {v0}, Laawz;->O()V

    .line 184
    .line 185
    .line 186
    iget-object v1, v0, Laawz;->b:Laaxe;

    .line 187
    .line 188
    check-cast v1, Lmln;

    .line 189
    .line 190
    iget v2, v1, Lmln;->b:I

    .line 191
    .line 192
    or-int/lit8 v2, v2, 0x20

    .line 193
    .line 194
    iput v2, v1, Lmln;->b:I

    .line 195
    .line 196
    iput-boolean v4, v1, Lmln;->h:Z

    .line 197
    .line 198
    invoke-virtual {v0}, Laawz;->O()V

    .line 199
    .line 200
    .line 201
    iget-object v1, v0, Laawz;->b:Laaxe;

    .line 202
    .line 203
    check-cast v1, Lmln;

    .line 204
    .line 205
    iget v2, v1, Lmln;->b:I

    .line 206
    .line 207
    or-int/lit16 v2, v2, 0x80

    .line 208
    .line 209
    iput v2, v1, Lmln;->b:I

    .line 210
    .line 211
    iput-boolean v4, v1, Lmln;->j:Z

    .line 212
    .line 213
    invoke-virtual {v0}, Laawz;->O()V

    .line 214
    .line 215
    .line 216
    iget-object v1, v0, Laawz;->b:Laaxe;

    .line 217
    .line 218
    check-cast v1, Lmln;

    .line 219
    .line 220
    iget v2, v1, Lmln;->b:I

    .line 221
    .line 222
    or-int/lit8 v2, v2, 0x40

    .line 223
    .line 224
    iput v2, v1, Lmln;->b:I

    .line 225
    .line 226
    iput-boolean v4, v1, Lmln;->i:Z

    .line 227
    .line 228
    invoke-virtual {v0}, Laawz;->O()V

    .line 229
    .line 230
    .line 231
    iget-object v1, v0, Laawz;->b:Laaxe;

    .line 232
    .line 233
    check-cast v1, Lmln;

    .line 234
    .line 235
    iget v2, v1, Lmln;->b:I

    .line 236
    .line 237
    or-int/2addr v2, v6

    .line 238
    iput v2, v1, Lmln;->b:I

    .line 239
    .line 240
    iput-boolean v3, v1, Lmln;->q:Z

    .line 241
    .line 242
    invoke-virtual {v0}, Laawz;->O()V

    .line 243
    .line 244
    .line 245
    iget-object v1, v0, Laawz;->b:Laaxe;

    .line 246
    .line 247
    check-cast v1, Lmln;

    .line 248
    .line 249
    iget v2, v1, Lmln;->b:I

    .line 250
    .line 251
    const/high16 v4, 0x20000

    .line 252
    .line 253
    or-int/2addr v2, v4

    .line 254
    iput v2, v1, Lmln;->b:I

    .line 255
    .line 256
    iput-boolean v3, v1, Lmln;->t:Z

    .line 257
    .line 258
    invoke-virtual {v0}, Laawz;->O()V

    .line 259
    .line 260
    .line 261
    iget-object v1, v0, Laawz;->b:Laaxe;

    .line 262
    .line 263
    check-cast v1, Lmln;

    .line 264
    .line 265
    iput v3, v1, Lmln;->u:I

    .line 266
    .line 267
    iget v2, v1, Lmln;->b:I

    .line 268
    .line 269
    or-int/2addr v2, v7

    .line 270
    iput v2, v1, Lmln;->b:I

    .line 271
    .line 272
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 273
    .line 274
    .line 275
    move-result-object v0

    .line 276
    check-cast v0, Lmln;

    .line 277
    .line 278
    sput-object v0, Limz;->d:Lmln;

    .line 279
    .line 280
    return-void
.end method

.method public constructor <init>()V
    .locals 2

    .line 1
    invoke-static {}, Lqht;->b()Lqhw;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 6
    .line 7
    .line 8
    new-instance v1, Lims;

    .line 9
    .line 10
    invoke-direct {v1}, Ljava/lang/Object;-><init>()V

    .line 11
    .line 12
    .line 13
    iput-object v1, p0, Limz;->h:Limv;

    .line 14
    .line 15
    new-instance v1, Ljava/util/ArrayList;

    .line 16
    .line 17
    invoke-direct {v1}, Ljava/util/ArrayList;-><init>()V

    .line 18
    .line 19
    .line 20
    iput-object v1, p0, Limz;->i:Ljava/util/List;

    .line 21
    .line 22
    iput-object v0, p0, Limz;->k:Lqhw;

    .line 23
    .line 24
    new-instance v0, Limu;

    .line 25
    .line 26
    invoke-static {}, Landroid/os/Looper;->getMainLooper()Landroid/os/Looper;

    .line 27
    .line 28
    .line 29
    move-result-object v1

    .line 30
    invoke-direct {v0, v1}, Limu;-><init>(Landroid/os/Looper;)V

    .line 31
    .line 32
    .line 33
    iput-object v0, p0, Limz;->l:Limu;

    .line 34
    .line 35
    return-void
.end method

.method public static a()Limz;
    .locals 2

    .line 1
    const-class v0, Limz;

    .line 2
    .line 3
    monitor-enter v0

    .line 4
    :try_start_0
    sget-object v1, Limz;->b:Limz;

    .line 5
    .line 6
    if-nez v1, :cond_0

    .line 7
    .line 8
    new-instance v1, Limz;

    .line 9
    .line 10
    invoke-direct {v1}, Limz;-><init>()V

    .line 11
    .line 12
    .line 13
    sput-object v1, Limz;->b:Limz;

    .line 14
    .line 15
    :cond_0
    monitor-exit v0

    .line 16
    return-object v1

    .line 17
    :goto_0
    monitor-exit v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 18
    throw v1

    .line 19
    :catchall_0
    move-exception v1

    .line 20
    goto :goto_0
.end method

.method public static w(ZLjava/lang/String;Ljava/lang/String;)Laawz;
    .locals 3

    .line 1
    sget-object v0, Lmkv;->a:Lmkv;

    .line 2
    .line 3
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    const/4 v1, 0x1

    .line 8
    if-nez p0, :cond_0

    .line 9
    .line 10
    invoke-virtual {v0}, Laawz;->O()V

    .line 11
    .line 12
    .line 13
    iget-object p0, v0, Laawz;->b:Laaxe;

    .line 14
    .line 15
    check-cast p0, Lmkv;

    .line 16
    .line 17
    iget v2, p0, Lmkv;->b:I

    .line 18
    .line 19
    or-int/lit8 v2, v2, 0x4

    .line 20
    .line 21
    iput v2, p0, Lmkv;->b:I

    .line 22
    .line 23
    iput-boolean v1, p0, Lmkv;->e:Z

    .line 24
    .line 25
    :cond_0
    if-eqz p1, :cond_1

    .line 26
    .line 27
    invoke-virtual {v0}, Laawz;->O()V

    .line 28
    .line 29
    .line 30
    iget-object p0, v0, Laawz;->b:Laaxe;

    .line 31
    .line 32
    check-cast p0, Lmkv;

    .line 33
    .line 34
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 35
    .line 36
    .line 37
    iget v2, p0, Lmkv;->b:I

    .line 38
    .line 39
    or-int/2addr v2, v1

    .line 40
    iput v2, p0, Lmkv;->b:I

    .line 41
    .line 42
    iput-object p1, p0, Lmkv;->c:Ljava/lang/String;

    .line 43
    .line 44
    :cond_1
    if-eqz p2, :cond_2

    .line 45
    .line 46
    invoke-virtual {v0}, Laawz;->O()V

    .line 47
    .line 48
    .line 49
    iget-object p0, v0, Laawz;->b:Laaxe;

    .line 50
    .line 51
    check-cast p0, Lmkv;

    .line 52
    .line 53
    invoke-static {p2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 54
    .line 55
    .line 56
    iget p1, p0, Lmkv;->b:I

    .line 57
    .line 58
    or-int/lit8 p1, p1, 0x2

    .line 59
    .line 60
    iput p1, p0, Lmkv;->b:I

    .line 61
    .line 62
    iput-object p2, p0, Lmkv;->d:Ljava/lang/String;

    .line 63
    .line 64
    :cond_2
    return-object v0
.end method


# virtual methods
.method public final declared-synchronized b()V
    .locals 5

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    iget-object v0, p0, Limz;->f:Landroid/os/Handler;

    .line 3
    .line 4
    if-nez v0, :cond_0

    .line 5
    .line 6
    sget-object v0, Limz;->a:Lxhg;

    .line 7
    .line 8
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 9
    .line 10
    .line 11
    move-result-object v0

    .line 12
    check-cast v0, Lxhd;

    .line 13
    .line 14
    const-string v1, "com/google/android/apps/inputmethod/libs/mozc/session/SessionExecutor"

    .line 15
    .line 16
    const-string v2, "createSession"

    .line 17
    .line 18
    const-string v3, "SessionExecutor.java"

    .line 19
    .line 20
    const/16 v4, 0x336

    .line 21
    .line 22
    invoke-interface {v0, v1, v2, v4, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 23
    .line 24
    .line 25
    move-result-object v0

    .line 26
    check-cast v0, Lxhd;

    .line 27
    .line 28
    const-string v1, "handler is null."

    .line 29
    .line 30
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 31
    .line 32
    .line 33
    monitor-exit p0

    .line 34
    goto :goto_0

    .line 35
    :cond_0
    :try_start_1
    sget-object v0, Lmla;->a:Lmla;

    .line 36
    .line 37
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 38
    .line 39
    .line 40
    move-result-object v0

    .line 41
    invoke-virtual {v0}, Laawz;->O()V

    .line 42
    .line 43
    .line 44
    iget-object v1, v0, Laawz;->b:Laaxe;

    .line 45
    .line 46
    check-cast v1, Lmla;

    .line 47
    .line 48
    const/4 v2, 0x5

    .line 49
    iput v2, v1, Lmla;->c:I

    .line 50
    .line 51
    iget v2, v1, Lmla;->b:I

    .line 52
    .line 53
    or-int/lit8 v2, v2, 0x1

    .line 54
    .line 55
    iput v2, v1, Lmla;->b:I

    .line 56
    .line 57
    sget-object v1, Lmlr;->a:Lmlr;

    .line 58
    .line 59
    invoke-virtual {v1}, Laaxe;->n()Laawz;

    .line 60
    .line 61
    .line 62
    move-result-object v1

    .line 63
    sget-object v2, Lmlp;->a:Lmlp;

    .line 64
    .line 65
    invoke-virtual {v1}, Laawz;->O()V

    .line 66
    .line 67
    .line 68
    iget-object v3, v1, Laawz;->b:Laaxe;

    .line 69
    .line 70
    check-cast v3, Lmlr;

    .line 71
    .line 72
    iget v2, v2, Lmlp;->x:I

    .line 73
    .line 74
    iput v2, v3, Lmlr;->c:I

    .line 75
    .line 76
    iget v2, v3, Lmlr;->b:I

    .line 77
    .line 78
    or-int/lit8 v2, v2, 0x1

    .line 79
    .line 80
    iput v2, v3, Lmlr;->b:I

    .line 81
    .line 82
    invoke-virtual {v0}, Laawz;->O()V

    .line 83
    .line 84
    .line 85
    iget-object v2, v0, Laawz;->b:Laaxe;

    .line 86
    .line 87
    check-cast v2, Lmla;

    .line 88
    .line 89
    invoke-virtual {v1}, Laawz;->J()Laaxe;

    .line 90
    .line 91
    .line 92
    move-result-object v1

    .line 93
    check-cast v1, Lmlr;

    .line 94
    .line 95
    invoke-static {v1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 96
    .line 97
    .line 98
    iput-object v1, v2, Lmla;->f:Lmlr;

    .line 99
    .line 100
    iget v1, v2, Lmla;->b:I

    .line 101
    .line 102
    or-int/lit8 v1, v1, 0x8

    .line 103
    .line 104
    iput v1, v2, Lmla;->b:I

    .line 105
    .line 106
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 107
    .line 108
    .line 109
    move-result-object v0

    .line 110
    check-cast v0, Lmla;

    .line 111
    .line 112
    const/4 v1, 0x0

    .line 113
    invoke-virtual {p0, v0, v1, v1}, Limz;->e(Lmla;Lojj;Limv;)V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 114
    .line 115
    .line 116
    monitor-exit p0

    .line 117
    :goto_0
    return-void

    .line 118
    :goto_1
    :try_start_2
    monitor-exit p0
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 119
    throw v0

    .line 120
    :catchall_0
    move-exception v0

    .line 121
    goto :goto_1
.end method

.method public final declared-synchronized c()V
    .locals 5

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    iget-object v0, p0, Limz;->f:Landroid/os/Handler;

    .line 3
    .line 4
    if-nez v0, :cond_0

    .line 5
    .line 6
    sget-object v0, Limz;->a:Lxhg;

    .line 7
    .line 8
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 9
    .line 10
    .line 11
    move-result-object v0

    .line 12
    check-cast v0, Lxhd;

    .line 13
    .line 14
    const-string v1, "com/google/android/apps/inputmethod/libs/mozc/session/SessionExecutor"

    .line 15
    .line 16
    const-string v2, "deleteSession"

    .line 17
    .line 18
    const-string v3, "SessionExecutor.java"

    .line 19
    .line 20
    const/16 v4, 0x327

    .line 21
    .line 22
    invoke-interface {v0, v1, v2, v4, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 23
    .line 24
    .line 25
    move-result-object v0

    .line 26
    check-cast v0, Lxhd;

    .line 27
    .line 28
    const-string v1, "handler is null."

    .line 29
    .line 30
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 31
    .line 32
    .line 33
    monitor-exit p0

    .line 34
    goto :goto_0

    .line 35
    :cond_0
    const/4 v1, 0x1

    .line 36
    :try_start_1
    invoke-virtual {v0, v1}, Landroid/os/Handler;->obtainMessage(I)Landroid/os/Message;

    .line 37
    .line 38
    .line 39
    move-result-object v1

    .line 40
    invoke-virtual {v0, v1}, Landroid/os/Handler;->sendMessage(Landroid/os/Message;)Z
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 41
    .line 42
    .line 43
    monitor-exit p0

    .line 44
    :goto_0
    return-void

    .line 45
    :goto_1
    :try_start_2
    monitor-exit p0
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 46
    throw v0

    .line 47
    :catchall_0
    move-exception v0

    .line 48
    goto :goto_1
.end method

.method public final declared-synchronized d(Ljava/lang/Runnable;)V
    .locals 4

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    iget-object v0, p0, Limz;->f:Landroid/os/Handler;

    .line 3
    .line 4
    if-nez v0, :cond_0

    .line 5
    .line 6
    sget-object p1, Limz;->a:Lxhg;

    .line 7
    .line 8
    sget-object v0, Lood;->a:Lood;

    .line 9
    .line 10
    invoke-virtual {p1, v0}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 11
    .line 12
    .line 13
    move-result-object p1

    .line 14
    const-string v0, "com/google/android/apps/inputmethod/libs/mozc/session/SessionExecutor"

    .line 15
    .line 16
    const-string v1, "enqueueRunnable"

    .line 17
    .line 18
    const-string v2, "SessionExecutor.java"

    .line 19
    .line 20
    const/16 v3, 0x51a

    .line 21
    .line 22
    invoke-interface {p1, v0, v1, v3, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 23
    .line 24
    .line 25
    move-result-object p1

    .line 26
    check-cast p1, Lxhd;

    .line 27
    .line 28
    const-string v0, "handler is null."

    .line 29
    .line 30
    invoke-interface {p1, v0}, Lxhd;->t(Ljava/lang/String;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 31
    .line 32
    .line 33
    monitor-exit p0

    .line 34
    goto :goto_0

    .line 35
    :cond_0
    :try_start_1
    new-instance v0, Limy;

    .line 36
    .line 37
    new-instance v1, Lilj;

    .line 38
    .line 39
    const/4 v2, 0x7

    .line 40
    invoke-direct {v1, p1, v2}, Lilj;-><init>(Ljava/lang/Object;I)V

    .line 41
    .line 42
    .line 43
    iget-object p1, p0, Limz;->l:Limu;

    .line 44
    .line 45
    const/4 v3, 0x0

    .line 46
    invoke-direct {v0, v3, v1, p1}, Limy;-><init>(Lojj;Limv;Landroid/os/Handler;)V

    .line 47
    .line 48
    .line 49
    iget-object p1, p0, Limz;->f:Landroid/os/Handler;

    .line 50
    .line 51
    invoke-virtual {p1, v2, v0}, Landroid/os/Handler;->obtainMessage(ILjava/lang/Object;)Landroid/os/Message;

    .line 52
    .line 53
    .line 54
    move-result-object v0

    .line 55
    invoke-virtual {p1, v0}, Landroid/os/Handler;->sendMessage(Landroid/os/Message;)Z
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 56
    .line 57
    .line 58
    monitor-exit p0

    .line 59
    :goto_0
    return-void

    .line 60
    :goto_1
    :try_start_2
    monitor-exit p0
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 61
    throw p1

    .line 62
    :catchall_0
    move-exception p1

    .line 63
    goto :goto_1
.end method

.method public final e(Lmla;Lojj;Limv;)V
    .locals 6

    .line 1
    if-eqz p2, :cond_0

    .line 2
    .line 3
    const/4 v0, 0x3

    .line 4
    move v2, v0

    .line 5
    goto :goto_0

    .line 6
    :cond_0
    iget v0, p1, Lmla;->c:I

    .line 7
    .line 8
    invoke-static {v0}, Lkwf;->m(I)I

    .line 9
    .line 10
    .line 11
    move-result v1

    .line 12
    const/16 v2, 0x8

    .line 13
    .line 14
    if-eqz v1, :cond_1

    .line 15
    .line 16
    const/16 v3, 0x1c

    .line 17
    .line 18
    if-eq v1, v3, :cond_3

    .line 19
    .line 20
    :cond_1
    invoke-static {v0}, Lkwf;->m(I)I

    .line 21
    .line 22
    .line 23
    move-result v0

    .line 24
    const/4 v1, 0x2

    .line 25
    if-eqz v0, :cond_2

    .line 26
    .line 27
    const/16 v3, 0x1f

    .line 28
    .line 29
    if-eq v0, v3, :cond_3

    .line 30
    .line 31
    :cond_2
    move v2, v1

    .line 32
    :cond_3
    :goto_0
    sget-object v5, Lj$/time/Duration;->ZERO:Lj$/time/Duration;

    .line 33
    .line 34
    move-object v0, p0

    .line 35
    move-object v1, p1

    .line 36
    move-object v3, p2

    .line 37
    move-object v4, p3

    .line 38
    invoke-virtual/range {v0 .. v5}, Limz;->f(Lmla;ILojj;Limv;Lj$/time/Duration;)V

    .line 39
    .line 40
    .line 41
    return-void
.end method

.method public final declared-synchronized f(Lmla;ILojj;Limv;Lj$/time/Duration;)V
    .locals 7

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    iget-object v0, p0, Limz;->f:Landroid/os/Handler;

    .line 3
    .line 4
    if-nez v0, :cond_6

    .line 5
    .line 6
    iget p2, p1, Lmla;->c:I

    .line 7
    .line 8
    invoke-static {p2}, Lkwf;->m(I)I

    .line 9
    .line 10
    .line 11
    move-result p2

    .line 12
    if-nez p2, :cond_0

    .line 13
    .line 14
    const/4 p2, 0x1

    .line 15
    :cond_0
    add-int/lit8 p2, p2, -0x1

    .line 16
    .line 17
    const/16 p3, 0xa

    .line 18
    .line 19
    if-eq p2, p3, :cond_5

    .line 20
    .line 21
    const/16 p3, 0x1b

    .line 22
    .line 23
    if-eq p2, p3, :cond_3

    .line 24
    .line 25
    const/16 p3, 0x1e

    .line 26
    .line 27
    if-eq p2, p3, :cond_1

    .line 28
    .line 29
    sget-object p1, Limz;->a:Lxhg;

    .line 30
    .line 31
    sget-object p2, Lood;->a:Lood;

    .line 32
    .line 33
    invoke-virtual {p1, p2}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 34
    .line 35
    .line 36
    move-result-object p1

    .line 37
    const-string p2, "com/google/android/apps/inputmethod/libs/mozc/session/SessionExecutor"

    .line 38
    .line 39
    const-string p3, "evaluateAsynchronouslyDelayed"

    .line 40
    .line 41
    const-string p4, "SessionExecutor.java"

    .line 42
    .line 43
    const/16 p5, 0x381

    .line 44
    .line 45
    invoke-interface {p1, p2, p3, p5, p4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 46
    .line 47
    .line 48
    move-result-object p1

    .line 49
    check-cast p1, Lxhd;

    .line 50
    .line 51
    const-string p2, "handler is null."

    .line 52
    .line 53
    invoke-interface {p1, p2}, Lxhd;->t(Ljava/lang/String;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 54
    .line 55
    .line 56
    monitor-exit p0

    .line 57
    goto :goto_1

    .line 58
    :cond_1
    :try_start_1
    iget-object p1, p1, Lmla;->m:Lmly;

    .line 59
    .line 60
    if-nez p1, :cond_2

    .line 61
    .line 62
    sget-object p1, Lmly;->a:Lmly;

    .line 63
    .line 64
    :cond_2
    iput-object p1, p0, Limz;->j:Lmly;
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 65
    .line 66
    monitor-exit p0

    .line 67
    goto :goto_1

    .line 68
    :cond_3
    :try_start_2
    iget-object p2, p0, Limz;->i:Ljava/util/List;

    .line 69
    .line 70
    iget-object p1, p1, Lmla;->m:Lmly;

    .line 71
    .line 72
    if-nez p1, :cond_4

    .line 73
    .line 74
    sget-object p1, Lmly;->a:Lmly;

    .line 75
    .line 76
    :cond_4
    invoke-interface {p2, p1}, Ljava/util/List;->add(Ljava/lang/Object;)Z
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 77
    .line 78
    .line 79
    :cond_5
    monitor-exit p0

    .line 80
    goto :goto_1

    .line 81
    :cond_6
    :try_start_3
    new-instance v0, Limt;

    .line 82
    .line 83
    invoke-static {}, Ljava/lang/System;->nanoTime()J

    .line 84
    .line 85
    .line 86
    move-result-wide v1

    .line 87
    if-eqz p4, :cond_7

    .line 88
    .line 89
    iget-object v3, p0, Limz;->l:Limu;

    .line 90
    .line 91
    goto :goto_0

    .line 92
    :cond_7
    const/4 v3, 0x0

    .line 93
    :goto_0
    move-object v4, p3

    .line 94
    move-object v5, p4

    .line 95
    move-object v6, v3

    .line 96
    move-object v3, p1

    .line 97
    invoke-direct/range {v0 .. v6}, Limt;-><init>(JLmla;Lojj;Limv;Landroid/os/Handler;)V

    .line 98
    .line 99
    .line 100
    invoke-virtual {p5}, Lj$/time/Duration;->isZero()Z

    .line 101
    .line 102
    .line 103
    move-result p1

    .line 104
    if-nez p1, :cond_8

    .line 105
    .line 106
    invoke-virtual {p5}, Lj$/time/Duration;->isNegative()Z

    .line 107
    .line 108
    .line 109
    move-result p1

    .line 110
    if-nez p1, :cond_8

    .line 111
    .line 112
    iget-object p1, p0, Limz;->f:Landroid/os/Handler;

    .line 113
    .line 114
    invoke-virtual {p1, p2, v0}, Landroid/os/Handler;->obtainMessage(ILjava/lang/Object;)Landroid/os/Message;

    .line 115
    .line 116
    .line 117
    move-result-object p2

    .line 118
    invoke-virtual {p5}, Lj$/time/Duration;->toMillis()J

    .line 119
    .line 120
    .line 121
    move-result-wide p3

    .line 122
    invoke-virtual {p1, p2, p3, p4}, Landroid/os/Handler;->sendMessageDelayed(Landroid/os/Message;J)Z
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_0

    .line 123
    .line 124
    .line 125
    monitor-exit p0

    .line 126
    goto :goto_1

    .line 127
    :cond_8
    :try_start_4
    iget-object p1, p0, Limz;->f:Landroid/os/Handler;

    .line 128
    .line 129
    invoke-virtual {p1, p2, v0}, Landroid/os/Handler;->obtainMessage(ILjava/lang/Object;)Landroid/os/Message;

    .line 130
    .line 131
    .line 132
    move-result-object p2

    .line 133
    invoke-virtual {p1, p2}, Landroid/os/Handler;->sendMessage(Landroid/os/Message;)Z
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_0

    .line 134
    .line 135
    .line 136
    monitor-exit p0

    .line 137
    :goto_1
    return-void

    .line 138
    :goto_2
    :try_start_5
    monitor-exit p0
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_0

    .line 139
    throw p1

    .line 140
    :catchall_0
    move-exception v0

    .line 141
    move-object p1, v0

    .line 142
    goto :goto_2
.end method

.method public final declared-synchronized g(Landroid/content/Context;)V
    .locals 4

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    invoke-virtual {p0}, Limz;->t()Z

    .line 3
    .line 4
    .line 5
    move-result v0

    .line 6
    if-nez v0, :cond_3

    .line 7
    .line 8
    invoke-virtual {p1}, Landroid/content/Context;->getApplicationContext()Landroid/content/Context;

    .line 9
    .line 10
    .line 11
    move-result-object p1

    .line 12
    invoke-static {p1}, La$$ExternalSyntheticApiModelOutline1;->m(Landroid/content/Context;)Z

    .line 13
    .line 14
    .line 15
    move-result v0

    .line 16
    if-nez v0, :cond_4

    .line 17
    .line 18
    sget-object v0, Limz;->e:Landroid/os/HandlerThread;

    .line 19
    .line 20
    if-nez v0, :cond_1

    .line 21
    .line 22
    const-class v0, Limz;

    .line 23
    .line 24
    monitor-enter v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_1

    .line 25
    :try_start_1
    sget-object v1, Limz;->e:Landroid/os/HandlerThread;

    .line 26
    .line 27
    if-nez v1, :cond_0

    .line 28
    .line 29
    new-instance v1, Landroid/os/HandlerThread;

    .line 30
    .line 31
    const-string v2, "MozcWorker"

    .line 32
    .line 33
    invoke-direct {v1, v2}, Landroid/os/HandlerThread;-><init>(Ljava/lang/String;)V

    .line 34
    .line 35
    .line 36
    const/4 v2, 0x1

    .line 37
    invoke-virtual {v1, v2}, Landroid/os/HandlerThread;->setDaemon(Z)V

    .line 38
    .line 39
    .line 40
    invoke-virtual {v1}, Landroid/os/HandlerThread;->start()V

    .line 41
    .line 42
    .line 43
    sput-object v1, Limz;->e:Landroid/os/HandlerThread;

    .line 44
    .line 45
    :cond_0
    monitor-exit v0

    .line 46
    move-object v0, v1

    .line 47
    goto :goto_1

    .line 48
    :goto_0
    monitor-exit v0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 49
    :try_start_2
    throw p1

    .line 50
    :catchall_0
    move-exception p1

    .line 51
    goto :goto_0

    .line 52
    :cond_1
    :goto_1
    new-instance v1, Limx;

    .line 53
    .line 54
    new-instance v2, Limo;

    .line 55
    .line 56
    invoke-direct {v2}, Ljava/lang/Object;-><init>()V

    .line 57
    .line 58
    .line 59
    iget-object v3, p0, Limz;->k:Lqhw;

    .line 60
    .line 61
    invoke-direct {v1, v2, v3}, Limx;-><init>(Limo;Lqhw;)V

    .line 62
    .line 63
    .line 64
    iput-object v1, p0, Limz;->g:Limx;

    .line 65
    .line 66
    new-instance v2, Landroid/os/Handler;

    .line 67
    .line 68
    invoke-virtual {v0}, Landroid/os/HandlerThread;->getLooper()Landroid/os/Looper;

    .line 69
    .line 70
    .line 71
    move-result-object v0

    .line 72
    invoke-direct {v2, v0, v1}, Landroid/os/Handler;-><init>(Landroid/os/Looper;Landroid/os/Handler$Callback;)V

    .line 73
    .line 74
    .line 75
    iput-object v2, p0, Limz;->f:Landroid/os/Handler;

    .line 76
    .line 77
    const/4 v0, 0x0

    .line 78
    invoke-virtual {v2, v0, p1}, Landroid/os/Handler;->obtainMessage(ILjava/lang/Object;)Landroid/os/Message;

    .line 79
    .line 80
    .line 81
    move-result-object p1

    .line 82
    invoke-virtual {v2, p1}, Landroid/os/Handler;->sendMessage(Landroid/os/Message;)Z

    .line 83
    .line 84
    .line 85
    sget-object p1, Limz;->c:Lmln;

    .line 86
    .line 87
    sget-object v0, Lxed;->a:Lwyx;

    .line 88
    .line 89
    invoke-virtual {p0, p1, v0}, Limz;->r(Lmln;Ljava/util/List;)V

    .line 90
    .line 91
    .line 92
    iget-object p1, p0, Limz;->i:Ljava/util/List;

    .line 93
    .line 94
    invoke-interface {p1}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 95
    .line 96
    .line 97
    move-result-object v0

    .line 98
    :goto_2
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 99
    .line 100
    .line 101
    move-result v1

    .line 102
    if-eqz v1, :cond_2

    .line 103
    .line 104
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 105
    .line 106
    .line 107
    move-result-object v1

    .line 108
    check-cast v1, Lmly;

    .line 109
    .line 110
    invoke-virtual {p0, v1}, Limz;->l(Lmly;)V

    .line 111
    .line 112
    .line 113
    goto :goto_2

    .line 114
    :cond_2
    invoke-interface {p1}, Ljava/util/List;->clear()V

    .line 115
    .line 116
    .line 117
    iget-object p1, p0, Limz;->j:Lmly;

    .line 118
    .line 119
    if-eqz p1, :cond_3

    .line 120
    .line 121
    invoke-virtual {p0, p1}, Limz;->o(Lmly;)V

    .line 122
    .line 123
    .line 124
    const/4 p1, 0x0

    .line 125
    iput-object p1, p0, Limz;->j:Lmly;
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_1

    .line 126
    .line 127
    monitor-exit p0

    .line 128
    goto :goto_3

    .line 129
    :cond_3
    monitor-exit p0

    .line 130
    goto :goto_3

    .line 131
    :cond_4
    :try_start_3
    sget-object p1, Limz;->a:Lxhg;

    .line 132
    .line 133
    sget-object v0, Lood;->a:Lood;

    .line 134
    .line 135
    invoke-virtual {p1, v0}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 136
    .line 137
    .line 138
    move-result-object p1

    .line 139
    const-string v0, "com/google/android/apps/inputmethod/libs/mozc/session/SessionExecutor"

    .line 140
    .line 141
    const-string v1, "initializeIfNeeded"

    .line 142
    .line 143
    const-string v2, "SessionExecutor.java"

    .line 144
    .line 145
    const/16 v3, 0x2e0

    .line 146
    .line 147
    invoke-interface {p1, v0, v1, v3, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 148
    .line 149
    .line 150
    move-result-object p1

    .line 151
    check-cast p1, Lxhd;

    .line 152
    .line 153
    const-string v0, "Device protected context is denied."

    .line 154
    .line 155
    invoke-interface {p1, v0}, Lxhd;->t(Ljava/lang/String;)V
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_1

    .line 156
    .line 157
    .line 158
    monitor-exit p0

    .line 159
    :goto_3
    return-void

    .line 160
    :goto_4
    :try_start_4
    monitor-exit p0
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_1

    .line 161
    throw p1

    .line 162
    :catchall_1
    move-exception p1

    .line 163
    goto :goto_4
.end method

.method public final h()V
    .locals 3

    .line 1
    sget-object v0, Lmla;->a:Lmla;

    .line 2
    .line 3
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    invoke-virtual {v0}, Laawz;->O()V

    .line 8
    .line 9
    .line 10
    iget-object v1, v0, Laawz;->b:Laaxe;

    .line 11
    .line 12
    check-cast v1, Lmla;

    .line 13
    .line 14
    const/16 v2, 0xa

    .line 15
    .line 16
    iput v2, v1, Lmla;->c:I

    .line 17
    .line 18
    iget v2, v1, Lmla;->b:I

    .line 19
    .line 20
    or-int/lit8 v2, v2, 0x1

    .line 21
    .line 22
    iput v2, v1, Lmla;->b:I

    .line 23
    .line 24
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 25
    .line 26
    .line 27
    move-result-object v0

    .line 28
    check-cast v0, Lmla;

    .line 29
    .line 30
    const/4 v1, 0x0

    .line 31
    invoke-virtual {p0, v0, v1, v1}, Limz;->e(Lmla;Lojj;Limv;)V

    .line 32
    .line 33
    .line 34
    return-void
.end method

.method public final declared-synchronized i()V
    .locals 3

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    iget-object v0, p0, Limz;->l:Limu;

    .line 3
    .line 4
    invoke-static {}, Ljava/lang/System;->nanoTime()J

    .line 5
    .line 6
    .line 7
    move-result-wide v1

    .line 8
    iput-wide v1, v0, Limu;->a:J

    .line 9
    .line 10
    iget-object v1, p0, Limz;->f:Landroid/os/Handler;

    .line 11
    .line 12
    if-eqz v1, :cond_0

    .line 13
    .line 14
    const/4 v2, 0x2

    .line 15
    invoke-virtual {v1, v2}, Landroid/os/Handler;->removeMessages(I)V

    .line 16
    .line 17
    .line 18
    iget-object v1, p0, Limz;->f:Landroid/os/Handler;

    .line 19
    .line 20
    const/4 v2, 0x3

    .line 21
    invoke-virtual {v1, v2}, Landroid/os/Handler;->removeMessages(I)V

    .line 22
    .line 23
    .line 24
    iget-object v1, p0, Limz;->f:Landroid/os/Handler;

    .line 25
    .line 26
    const/4 v2, 0x4

    .line 27
    invoke-virtual {v1, v2}, Landroid/os/Handler;->removeMessages(I)V

    .line 28
    .line 29
    .line 30
    iget-object v1, p0, Limz;->f:Landroid/os/Handler;

    .line 31
    .line 32
    const/16 v2, 0x9

    .line 33
    .line 34
    invoke-virtual {v1, v2}, Landroid/os/Handler;->removeMessages(I)V

    .line 35
    .line 36
    .line 37
    iget-object v1, p0, Limz;->f:Landroid/os/Handler;

    .line 38
    .line 39
    const/16 v2, 0xa

    .line 40
    .line 41
    invoke-virtual {v1, v2}, Landroid/os/Handler;->removeMessages(I)V

    .line 42
    .line 43
    .line 44
    :cond_0
    const/4 v1, 0x0

    .line 45
    invoke-virtual {v0, v1}, Limu;->removeMessages(I)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 46
    .line 47
    .line 48
    monitor-exit p0

    .line 49
    return-void

    .line 50
    :goto_0
    :try_start_1
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 51
    throw v0

    .line 52
    :catchall_0
    move-exception v0

    .line 53
    goto :goto_0
.end method

.method public final declared-synchronized j()V
    .locals 2

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    iget-object v0, p0, Limz;->f:Landroid/os/Handler;

    .line 3
    .line 4
    if-eqz v0, :cond_0

    .line 5
    .line 6
    const/16 v1, 0x9

    .line 7
    .line 8
    invoke-virtual {v0, v1}, Landroid/os/Handler;->removeMessages(I)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 9
    .line 10
    .line 11
    :cond_0
    monitor-exit p0

    .line 12
    return-void

    .line 13
    :goto_0
    :try_start_1
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 14
    throw v0

    .line 15
    :catchall_0
    move-exception v0

    .line 16
    goto :goto_0
.end method

.method public final k()V
    .locals 4

    .line 1
    sget-object v0, Lmla;->a:Lmla;

    .line 2
    .line 3
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    invoke-virtual {v0}, Laawz;->O()V

    .line 8
    .line 9
    .line 10
    iget-object v1, v0, Laawz;->b:Laaxe;

    .line 11
    .line 12
    check-cast v1, Lmla;

    .line 13
    .line 14
    const/4 v2, 0x5

    .line 15
    iput v2, v1, Lmla;->c:I

    .line 16
    .line 17
    iget v2, v1, Lmla;->b:I

    .line 18
    .line 19
    or-int/lit8 v2, v2, 0x1

    .line 20
    .line 21
    iput v2, v1, Lmla;->b:I

    .line 22
    .line 23
    sget-object v1, Lmlr;->a:Lmlr;

    .line 24
    .line 25
    invoke-virtual {v1}, Laaxe;->n()Laawz;

    .line 26
    .line 27
    .line 28
    move-result-object v1

    .line 29
    sget-object v2, Lmlp;->k:Lmlp;

    .line 30
    .line 31
    invoke-virtual {v1}, Laawz;->O()V

    .line 32
    .line 33
    .line 34
    iget-object v3, v1, Laawz;->b:Laaxe;

    .line 35
    .line 36
    check-cast v3, Lmlr;

    .line 37
    .line 38
    iget v2, v2, Lmlp;->x:I

    .line 39
    .line 40
    iput v2, v3, Lmlr;->c:I

    .line 41
    .line 42
    iget v2, v3, Lmlr;->b:I

    .line 43
    .line 44
    or-int/lit8 v2, v2, 0x1

    .line 45
    .line 46
    iput v2, v3, Lmlr;->b:I

    .line 47
    .line 48
    invoke-virtual {v0}, Laawz;->O()V

    .line 49
    .line 50
    .line 51
    iget-object v2, v0, Laawz;->b:Laaxe;

    .line 52
    .line 53
    check-cast v2, Lmla;

    .line 54
    .line 55
    invoke-virtual {v1}, Laawz;->J()Laaxe;

    .line 56
    .line 57
    .line 58
    move-result-object v1

    .line 59
    check-cast v1, Lmlr;

    .line 60
    .line 61
    invoke-static {v1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 62
    .line 63
    .line 64
    iput-object v1, v2, Lmla;->f:Lmlr;

    .line 65
    .line 66
    iget v1, v2, Lmla;->b:I

    .line 67
    .line 68
    or-int/lit8 v1, v1, 0x8

    .line 69
    .line 70
    iput v1, v2, Lmla;->b:I

    .line 71
    .line 72
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 73
    .line 74
    .line 75
    move-result-object v0

    .line 76
    check-cast v0, Lmla;

    .line 77
    .line 78
    const/4 v1, 0x0

    .line 79
    invoke-virtual {p0, v0, v1, v1}, Limz;->e(Lmla;Lojj;Limv;)V

    .line 80
    .line 81
    .line 82
    return-void
.end method

.method public final l(Lmly;)V
    .locals 6

    .line 1
    sget-object v0, Lmla;->a:Lmla;

    .line 2
    .line 3
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    invoke-virtual {v0}, Laawz;->O()V

    .line 8
    .line 9
    .line 10
    iget-object v1, v0, Laawz;->b:Laaxe;

    .line 11
    .line 12
    check-cast v1, Lmla;

    .line 13
    .line 14
    const/16 v2, 0x1b

    .line 15
    .line 16
    iput v2, v1, Lmla;->c:I

    .line 17
    .line 18
    iget v2, v1, Lmla;->b:I

    .line 19
    .line 20
    or-int/lit8 v2, v2, 0x1

    .line 21
    .line 22
    iput v2, v1, Lmla;->b:I

    .line 23
    .line 24
    invoke-virtual {v0}, Laawz;->O()V

    .line 25
    .line 26
    .line 27
    iget-object v1, v0, Laawz;->b:Laaxe;

    .line 28
    .line 29
    check-cast v1, Lmla;

    .line 30
    .line 31
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 32
    .line 33
    .line 34
    iput-object p1, v1, Lmla;->m:Lmly;

    .line 35
    .line 36
    iget v2, v1, Lmla;->b:I

    .line 37
    .line 38
    or-int/lit16 v2, v2, 0x400

    .line 39
    .line 40
    iput v2, v1, Lmla;->b:I

    .line 41
    .line 42
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 43
    .line 44
    .line 45
    move-result-object v0

    .line 46
    check-cast v0, Lmla;

    .line 47
    .line 48
    sget-object v1, Limz;->a:Lxhg;

    .line 49
    .line 50
    invoke-virtual {v1}, Lxgw;->b()Lxhu;

    .line 51
    .line 52
    .line 53
    move-result-object v1

    .line 54
    check-cast v1, Lxhd;

    .line 55
    .line 56
    const/16 v2, 0x550

    .line 57
    .line 58
    const-string v3, "SessionExecutor.java"

    .line 59
    .line 60
    const-string v4, "com/google/android/apps/inputmethod/libs/mozc/session/SessionExecutor"

    .line 61
    .line 62
    const-string v5, "sendEngineReloadRequest"

    .line 63
    .line 64
    invoke-interface {v1, v4, v5, v2, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 65
    .line 66
    .line 67
    move-result-object v1

    .line 68
    check-cast v1, Lxhd;

    .line 69
    .line 70
    iget-object v2, p1, Lmly;->c:Ljava/lang/String;

    .line 71
    .line 72
    iget p1, p1, Lmly;->d:I

    .line 73
    .line 74
    const-string v3, "Reloading Mozc LM %s (pri:%s)"

    .line 75
    .line 76
    invoke-interface {v1, v3, v2, p1}, Lxhd;->G(Ljava/lang/String;Ljava/lang/Object;I)V

    .line 77
    .line 78
    .line 79
    const/4 p1, 0x0

    .line 80
    iget-object v1, p0, Limz;->h:Limv;

    .line 81
    .line 82
    invoke-virtual {p0, v0, p1, v1}, Limz;->e(Lmla;Lojj;Limv;)V

    .line 83
    .line 84
    .line 85
    return-void
.end method

.method public final m(Lmle;Lojj;Ljava/util/List;Ljava/lang/String;Ljava/lang/String;Limv;)V
    .locals 4

    .line 1
    sget-object v0, Lmla;->a:Lmla;

    .line 2
    .line 3
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    invoke-virtual {v0}, Laawz;->O()V

    .line 8
    .line 9
    .line 10
    iget-object v1, v0, Laawz;->b:Laaxe;

    .line 11
    .line 12
    check-cast v1, Lmla;

    .line 13
    .line 14
    const/4 v2, 0x3

    .line 15
    iput v2, v1, Lmla;->c:I

    .line 16
    .line 17
    iget v2, v1, Lmla;->b:I

    .line 18
    .line 19
    const/4 v3, 0x1

    .line 20
    or-int/2addr v2, v3

    .line 21
    iput v2, v1, Lmla;->b:I

    .line 22
    .line 23
    invoke-virtual {v0}, Laawz;->O()V

    .line 24
    .line 25
    .line 26
    iget-object v1, v0, Laawz;->b:Laaxe;

    .line 27
    .line 28
    check-cast v1, Lmla;

    .line 29
    .line 30
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 31
    .line 32
    .line 33
    iput-object p1, v1, Lmla;->e:Lmle;

    .line 34
    .line 35
    iget p1, v1, Lmla;->b:I

    .line 36
    .line 37
    or-int/lit8 p1, p1, 0x4

    .line 38
    .line 39
    iput p1, v1, Lmla;->b:I

    .line 40
    .line 41
    invoke-virtual {v0, p3}, Laawz;->aq(Ljava/lang/Iterable;)V

    .line 42
    .line 43
    .line 44
    invoke-static {v3, p4, p5}, Limz;->w(ZLjava/lang/String;Ljava/lang/String;)Laawz;

    .line 45
    .line 46
    .line 47
    move-result-object p1

    .line 48
    invoke-virtual {v0}, Laawz;->O()V

    .line 49
    .line 50
    .line 51
    iget-object p3, v0, Laawz;->b:Laaxe;

    .line 52
    .line 53
    check-cast p3, Lmla;

    .line 54
    .line 55
    invoke-virtual {p1}, Laawz;->J()Laaxe;

    .line 56
    .line 57
    .line 58
    move-result-object p1

    .line 59
    check-cast p1, Lmkv;

    .line 60
    .line 61
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 62
    .line 63
    .line 64
    iput-object p1, p3, Lmla;->h:Lmkv;

    .line 65
    .line 66
    iget p1, p3, Lmla;->b:I

    .line 67
    .line 68
    or-int/lit8 p1, p1, 0x20

    .line 69
    .line 70
    iput p1, p3, Lmla;->b:I

    .line 71
    .line 72
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 73
    .line 74
    .line 75
    move-result-object p1

    .line 76
    check-cast p1, Lmla;

    .line 77
    .line 78
    invoke-virtual {p0, p1, p2, p6}, Limz;->e(Lmla;Lojj;Limv;)V

    .line 79
    .line 80
    .line 81
    return-void
.end method

.method public final declared-synchronized n(Lojj;Limv;)V
    .locals 3

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    iget-object v0, p0, Limz;->f:Landroid/os/Handler;

    .line 3
    .line 4
    if-nez v0, :cond_0

    .line 5
    .line 6
    sget-object p1, Limz;->a:Lxhg;

    .line 7
    .line 8
    sget-object p2, Lood;->a:Lood;

    .line 9
    .line 10
    invoke-virtual {p1, p2}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 11
    .line 12
    .line 13
    move-result-object p1

    .line 14
    const-string p2, "com/google/android/apps/inputmethod/libs/mozc/session/SessionExecutor"

    .line 15
    .line 16
    const-string v0, "sendKeyEvent"

    .line 17
    .line 18
    const-string v1, "SessionExecutor.java"

    .line 19
    .line 20
    const/16 v2, 0x504

    .line 21
    .line 22
    invoke-interface {p1, p2, v0, v2, v1}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 23
    .line 24
    .line 25
    move-result-object p1

    .line 26
    check-cast p1, Lxhd;

    .line 27
    .line 28
    const-string p2, "handler is null."

    .line 29
    .line 30
    invoke-interface {p1, p2}, Lxhd;->t(Ljava/lang/String;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 31
    .line 32
    .line 33
    monitor-exit p0

    .line 34
    goto :goto_0

    .line 35
    :cond_0
    :try_start_1
    iget-object v1, p0, Limz;->l:Limu;

    .line 36
    .line 37
    new-instance v2, Limy;

    .line 38
    .line 39
    invoke-direct {v2, p1, p2, v1}, Limy;-><init>(Lojj;Limv;Landroid/os/Handler;)V

    .line 40
    .line 41
    .line 42
    const/4 p1, 0x6

    .line 43
    invoke-virtual {v0, p1, v2}, Landroid/os/Handler;->obtainMessage(ILjava/lang/Object;)Landroid/os/Message;

    .line 44
    .line 45
    .line 46
    move-result-object p1

    .line 47
    invoke-virtual {v0, p1}, Landroid/os/Handler;->sendMessage(Landroid/os/Message;)Z
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 48
    .line 49
    .line 50
    monitor-exit p0

    .line 51
    :goto_0
    return-void

    .line 52
    :goto_1
    :try_start_2
    monitor-exit p0
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 53
    throw p1

    .line 54
    :catchall_0
    move-exception p1

    .line 55
    goto :goto_1
.end method

.method public final o(Lmly;)V
    .locals 3

    .line 1
    sget-object v0, Lmla;->a:Lmla;

    .line 2
    .line 3
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    invoke-virtual {v0}, Laawz;->O()V

    .line 8
    .line 9
    .line 10
    iget-object v1, v0, Laawz;->b:Laaxe;

    .line 11
    .line 12
    check-cast v1, Lmla;

    .line 13
    .line 14
    const/16 v2, 0x1e

    .line 15
    .line 16
    iput v2, v1, Lmla;->c:I

    .line 17
    .line 18
    iget v2, v1, Lmla;->b:I

    .line 19
    .line 20
    or-int/lit8 v2, v2, 0x1

    .line 21
    .line 22
    iput v2, v1, Lmla;->b:I

    .line 23
    .line 24
    invoke-virtual {v0}, Laawz;->O()V

    .line 25
    .line 26
    .line 27
    iget-object v1, v0, Laawz;->b:Laaxe;

    .line 28
    .line 29
    check-cast v1, Lmla;

    .line 30
    .line 31
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 32
    .line 33
    .line 34
    iput-object p1, v1, Lmla;->m:Lmly;

    .line 35
    .line 36
    iget p1, v1, Lmla;->b:I

    .line 37
    .line 38
    or-int/lit16 p1, p1, 0x400

    .line 39
    .line 40
    iput p1, v1, Lmla;->b:I

    .line 41
    .line 42
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 43
    .line 44
    .line 45
    move-result-object p1

    .line 46
    check-cast p1, Lmla;

    .line 47
    .line 48
    const/4 v0, 0x0

    .line 49
    invoke-virtual {p0, p1, v0, v0}, Limz;->e(Lmla;Lojj;Limv;)V

    .line 50
    .line 51
    .line 52
    return-void
.end method

.method public final p(Lmlw;)V
    .locals 3

    .line 1
    sget-object v0, Lmla;->a:Lmla;

    .line 2
    .line 3
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    invoke-virtual {v0}, Laawz;->O()V

    .line 8
    .line 9
    .line 10
    iget-object v1, v0, Laawz;->b:Laaxe;

    .line 11
    .line 12
    check-cast v1, Lmla;

    .line 13
    .line 14
    const/4 v2, 0x7

    .line 15
    iput v2, v1, Lmla;->c:I

    .line 16
    .line 17
    iget v2, v1, Lmla;->b:I

    .line 18
    .line 19
    or-int/lit8 v2, v2, 0x1

    .line 20
    .line 21
    iput v2, v1, Lmla;->b:I

    .line 22
    .line 23
    invoke-virtual {v0}, Laawz;->O()V

    .line 24
    .line 25
    .line 26
    iget-object v1, v0, Laawz;->b:Laaxe;

    .line 27
    .line 28
    check-cast v1, Lmla;

    .line 29
    .line 30
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 31
    .line 32
    .line 33
    iput-object p1, v1, Lmla;->g:Lmlw;

    .line 34
    .line 35
    iget p1, v1, Lmla;->b:I

    .line 36
    .line 37
    or-int/lit8 p1, p1, 0x10

    .line 38
    .line 39
    iput p1, v1, Lmla;->b:I

    .line 40
    .line 41
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 42
    .line 43
    .line 44
    move-result-object p1

    .line 45
    check-cast p1, Lmla;

    .line 46
    .line 47
    const/4 v0, 0x0

    .line 48
    invoke-virtual {p0, p1, v0, v0}, Limz;->e(Lmla;Lojj;Limv;)V

    .line 49
    .line 50
    .line 51
    return-void
.end method

.method public final declared-synchronized q(Lpab;)V
    .locals 1

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    iget-object v0, p0, Limz;->g:Limx;

    .line 3
    .line 4
    if-eqz v0, :cond_0

    .line 5
    .line 6
    iput-object p1, v0, Limx;->b:Lpab;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 7
    .line 8
    :cond_0
    monitor-exit p0

    .line 9
    return-void

    .line 10
    :goto_0
    :try_start_1
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 11
    throw p1

    .line 12
    :catchall_0
    move-exception p1

    .line 13
    goto :goto_0
.end method

.method public final declared-synchronized r(Lmln;Ljava/util/List;)V
    .locals 3

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    iget-object v0, p0, Limz;->f:Landroid/os/Handler;

    .line 3
    .line 4
    if-nez v0, :cond_0

    .line 5
    .line 6
    sget-object p1, Limz;->a:Lxhg;

    .line 7
    .line 8
    sget-object p2, Lood;->a:Lood;

    .line 9
    .line 10
    invoke-virtual {p1, p2}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 11
    .line 12
    .line 13
    move-result-object p1

    .line 14
    const-string p2, "com/google/android/apps/inputmethod/libs/mozc/session/SessionExecutor"

    .line 15
    .line 16
    const-string v0, "setRequest"

    .line 17
    .line 18
    const-string v1, "SessionExecutor.java"

    .line 19
    .line 20
    const/16 v2, 0x4f6

    .line 21
    .line 22
    invoke-interface {p1, p2, v0, v2, v1}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 23
    .line 24
    .line 25
    move-result-object p1

    .line 26
    check-cast p1, Lxhd;

    .line 27
    .line 28
    const-string p2, "handler is null."

    .line 29
    .line 30
    invoke-interface {p1, p2}, Lxhd;->t(Ljava/lang/String;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 31
    .line 32
    .line 33
    monitor-exit p0

    .line 34
    goto :goto_0

    .line 35
    :cond_0
    :try_start_1
    sget-object v0, Lmla;->a:Lmla;

    .line 36
    .line 37
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 38
    .line 39
    .line 40
    move-result-object v0

    .line 41
    invoke-virtual {v0}, Laawz;->O()V

    .line 42
    .line 43
    .line 44
    iget-object v1, v0, Laawz;->b:Laaxe;

    .line 45
    .line 46
    check-cast v1, Lmla;

    .line 47
    .line 48
    const/16 v2, 0x11

    .line 49
    .line 50
    iput v2, v1, Lmla;->c:I

    .line 51
    .line 52
    iget v2, v1, Lmla;->b:I

    .line 53
    .line 54
    or-int/lit8 v2, v2, 0x1

    .line 55
    .line 56
    iput v2, v1, Lmla;->b:I

    .line 57
    .line 58
    invoke-virtual {v0}, Laawz;->O()V

    .line 59
    .line 60
    .line 61
    iget-object v1, v0, Laawz;->b:Laaxe;

    .line 62
    .line 63
    check-cast v1, Lmla;

    .line 64
    .line 65
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 66
    .line 67
    .line 68
    iput-object p1, v1, Lmla;->j:Lmln;

    .line 69
    .line 70
    iget p1, v1, Lmla;->b:I

    .line 71
    .line 72
    or-int/lit16 p1, p1, 0x100

    .line 73
    .line 74
    iput p1, v1, Lmla;->b:I

    .line 75
    .line 76
    invoke-virtual {v0, p2}, Laawz;->aq(Ljava/lang/Iterable;)V

    .line 77
    .line 78
    .line 79
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 80
    .line 81
    .line 82
    move-result-object p1

    .line 83
    check-cast p1, Lmla;

    .line 84
    .line 85
    iget-object p2, p0, Limz;->f:Landroid/os/Handler;

    .line 86
    .line 87
    const/4 v0, 0x5

    .line 88
    invoke-virtual {p2, v0, p1}, Landroid/os/Handler;->obtainMessage(ILjava/lang/Object;)Landroid/os/Message;

    .line 89
    .line 90
    .line 91
    move-result-object p1

    .line 92
    invoke-virtual {p2, p1}, Landroid/os/Handler;->sendMessage(Landroid/os/Message;)Z
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 93
    .line 94
    .line 95
    monitor-exit p0

    .line 96
    :goto_0
    return-void

    .line 97
    :goto_1
    :try_start_2
    monitor-exit p0
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 98
    throw p1

    .line 99
    :catchall_0
    move-exception p1

    .line 100
    goto :goto_1
.end method

.method public final s(Lojj;ZLjava/lang/String;Ljava/lang/String;Limv;)V
    .locals 4

    .line 1
    sget-object v0, Lmla;->a:Lmla;

    .line 2
    .line 3
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    invoke-virtual {v0}, Laawz;->O()V

    .line 8
    .line 9
    .line 10
    iget-object v1, v0, Laawz;->b:Laaxe;

    .line 11
    .line 12
    check-cast v1, Lmla;

    .line 13
    .line 14
    const/4 v2, 0x5

    .line 15
    iput v2, v1, Lmla;->c:I

    .line 16
    .line 17
    iget v2, v1, Lmla;->b:I

    .line 18
    .line 19
    or-int/lit8 v2, v2, 0x1

    .line 20
    .line 21
    iput v2, v1, Lmla;->b:I

    .line 22
    .line 23
    sget-object v1, Lmlr;->a:Lmlr;

    .line 24
    .line 25
    invoke-virtual {v1}, Laaxe;->n()Laawz;

    .line 26
    .line 27
    .line 28
    move-result-object v1

    .line 29
    sget-object v2, Lmlp;->c:Lmlp;

    .line 30
    .line 31
    invoke-virtual {v1}, Laawz;->O()V

    .line 32
    .line 33
    .line 34
    iget-object v3, v1, Laawz;->b:Laaxe;

    .line 35
    .line 36
    check-cast v3, Lmlr;

    .line 37
    .line 38
    iget v2, v2, Lmlp;->x:I

    .line 39
    .line 40
    iput v2, v3, Lmlr;->c:I

    .line 41
    .line 42
    iget v2, v3, Lmlr;->b:I

    .line 43
    .line 44
    or-int/lit8 v2, v2, 0x1

    .line 45
    .line 46
    iput v2, v3, Lmlr;->b:I

    .line 47
    .line 48
    invoke-virtual {v0}, Laawz;->O()V

    .line 49
    .line 50
    .line 51
    iget-object v2, v0, Laawz;->b:Laaxe;

    .line 52
    .line 53
    check-cast v2, Lmla;

    .line 54
    .line 55
    invoke-virtual {v1}, Laawz;->J()Laaxe;

    .line 56
    .line 57
    .line 58
    move-result-object v1

    .line 59
    check-cast v1, Lmlr;

    .line 60
    .line 61
    invoke-static {v1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 62
    .line 63
    .line 64
    iput-object v1, v2, Lmla;->f:Lmlr;

    .line 65
    .line 66
    iget v1, v2, Lmla;->b:I

    .line 67
    .line 68
    or-int/lit8 v1, v1, 0x8

    .line 69
    .line 70
    iput v1, v2, Lmla;->b:I

    .line 71
    .line 72
    invoke-static {p2, p3, p4}, Limz;->w(ZLjava/lang/String;Ljava/lang/String;)Laawz;

    .line 73
    .line 74
    .line 75
    move-result-object p2

    .line 76
    invoke-virtual {v0}, Laawz;->O()V

    .line 77
    .line 78
    .line 79
    iget-object p3, v0, Laawz;->b:Laaxe;

    .line 80
    .line 81
    check-cast p3, Lmla;

    .line 82
    .line 83
    invoke-virtual {p2}, Laawz;->J()Laaxe;

    .line 84
    .line 85
    .line 86
    move-result-object p2

    .line 87
    check-cast p2, Lmkv;

    .line 88
    .line 89
    invoke-static {p2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 90
    .line 91
    .line 92
    iput-object p2, p3, Lmla;->h:Lmkv;

    .line 93
    .line 94
    iget p2, p3, Lmla;->b:I

    .line 95
    .line 96
    or-int/lit8 p2, p2, 0x20

    .line 97
    .line 98
    iput p2, p3, Lmla;->b:I

    .line 99
    .line 100
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 101
    .line 102
    .line 103
    move-result-object p2

    .line 104
    check-cast p2, Lmla;

    .line 105
    .line 106
    invoke-virtual {p0, p2, p1, p5}, Limz;->e(Lmla;Lojj;Limv;)V

    .line 107
    .line 108
    .line 109
    return-void
.end method

.method public final declared-synchronized t()Z
    .locals 1

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    iget-object v0, p0, Limz;->f:Landroid/os/Handler;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 3
    .line 4
    monitor-exit p0

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    const/4 p0, 0x1

    .line 8
    goto :goto_0

    .line 9
    :cond_0
    const/4 p0, 0x0

    .line 10
    :goto_0
    return p0

    .line 11
    :goto_1
    :try_start_1
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 12
    throw v0

    .line 13
    :catchall_0
    move-exception v0

    .line 14
    goto :goto_1
.end method

.method public final declared-synchronized u(Lmla;)V
    .locals 8

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    const-string v5, "SessionExecutor.java"

    .line 3
    .line 4
    iget-object v0, p0, Limz;->f:Landroid/os/Handler;

    .line 5
    .line 6
    if-nez v0, :cond_0

    .line 7
    .line 8
    sget-object p1, Limz;->a:Lxhg;

    .line 9
    .line 10
    sget-object v0, Lood;->a:Lood;

    .line 11
    .line 12
    invoke-virtual {p1, v0}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 13
    .line 14
    .line 15
    move-result-object p1

    .line 16
    const-string v0, "com/google/android/apps/inputmethod/libs/mozc/session/SessionExecutor"

    .line 17
    .line 18
    const-string v1, "evaluateSynchronously"

    .line 19
    .line 20
    const/16 v2, 0x49e

    .line 21
    .line 22
    invoke-interface {p1, v0, v1, v2, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 23
    .line 24
    .line 25
    move-result-object p1

    .line 26
    check-cast p1, Lxhd;

    .line 27
    .line 28
    const-string v0, "handler is not initialized"

    .line 29
    .line 30
    invoke-interface {p1, v0}, Lxhd;->t(Ljava/lang/String;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 31
    .line 32
    .line 33
    monitor-exit p0

    .line 34
    goto :goto_1

    .line 35
    :cond_0
    :try_start_1
    new-instance v0, Ljava/util/concurrent/CountDownLatch;

    .line 36
    .line 37
    const/4 v1, 0x1

    .line 38
    invoke-direct {v0, v1}, Ljava/util/concurrent/CountDownLatch;-><init>(I)V

    .line 39
    .line 40
    .line 41
    new-instance v7, Lacbx;

    .line 42
    .line 43
    invoke-direct {v7, p1, v0}, Lacbx;-><init>(Lmla;Ljava/util/concurrent/CountDownLatch;)V

    .line 44
    .line 45
    .line 46
    iget-object p1, p0, Limz;->f:Landroid/os/Handler;

    .line 47
    .line 48
    const/4 v1, 0x4

    .line 49
    invoke-virtual {p1, v1, v7}, Landroid/os/Handler;->obtainMessage(ILjava/lang/Object;)Landroid/os/Message;

    .line 50
    .line 51
    .line 52
    move-result-object v1

    .line 53
    invoke-virtual {p1, v1}, Landroid/os/Handler;->sendMessage(Landroid/os/Message;)Z
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 54
    .line 55
    .line 56
    :try_start_2
    invoke-virtual {v0}, Ljava/util/concurrent/CountDownLatch;->await()V
    :try_end_2
    .catch Ljava/lang/InterruptedException; {:try_start_2 .. :try_end_2} :catch_0
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 57
    .line 58
    .line 59
    goto :goto_0

    .line 60
    :catch_0
    move-exception v0

    .line 61
    move-object v6, v0

    .line 62
    :try_start_3
    sget-object p1, Limz;->a:Lxhg;

    .line 63
    .line 64
    invoke-virtual {p1}, Lxgw;->d()Lxhu;

    .line 65
    .line 66
    .line 67
    move-result-object v0

    .line 68
    const-string v1, "Session thread is interrupted during evaluation."

    .line 69
    .line 70
    const-string v2, "com/google/android/apps/inputmethod/libs/mozc/session/SessionExecutor"

    .line 71
    .line 72
    const-string v3, "evaluateSynchronously"

    .line 73
    .line 74
    const/16 v4, 0x4aa

    .line 75
    .line 76
    invoke-static/range {v0 .. v6}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 77
    .line 78
    .line 79
    :goto_0
    iget-object p1, v7, Lacbx;->c:Ljava/lang/Object;

    .line 80
    .line 81
    if-eqz p1, :cond_1

    .line 82
    .line 83
    iget-object p1, v7, Lacbx;->c:Ljava/lang/Object;

    .line 84
    .line 85
    check-cast p1, Lmkt;

    .line 86
    .line 87
    iget-object p1, p1, Lmkt;->d:Lmli;

    .line 88
    .line 89
    if-nez p1, :cond_1

    .line 90
    .line 91
    sget-object p1, Lmli;->a:Lmli;
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_0

    .line 92
    .line 93
    monitor-exit p0

    .line 94
    goto :goto_1

    .line 95
    :cond_1
    monitor-exit p0

    .line 96
    :goto_1
    return-void

    .line 97
    :goto_2
    :try_start_4
    monitor-exit p0
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_0

    .line 98
    throw p1

    .line 99
    :catchall_0
    move-exception v0

    .line 100
    move-object p1, v0

    .line 101
    goto :goto_2
.end method

.method public final v(ILjava/lang/String;Ljava/lang/String;Limv;)V
    .locals 5

    .line 1
    sget-object v0, Lmla;->a:Lmla;

    .line 2
    .line 3
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    invoke-virtual {v0}, Laawz;->O()V

    .line 8
    .line 9
    .line 10
    iget-object v1, v0, Laawz;->b:Laaxe;

    .line 11
    .line 12
    check-cast v1, Lmla;

    .line 13
    .line 14
    const/4 v2, 0x5

    .line 15
    iput v2, v1, Lmla;->c:I

    .line 16
    .line 17
    iget v2, v1, Lmla;->b:I

    .line 18
    .line 19
    const/4 v3, 0x1

    .line 20
    or-int/2addr v2, v3

    .line 21
    iput v2, v1, Lmla;->b:I

    .line 22
    .line 23
    sget-object v1, Lmlr;->a:Lmlr;

    .line 24
    .line 25
    invoke-virtual {v1}, Laaxe;->n()Laawz;

    .line 26
    .line 27
    .line 28
    move-result-object v1

    .line 29
    sget-object v2, Lmlp;->h:Lmlp;

    .line 30
    .line 31
    invoke-virtual {v1}, Laawz;->O()V

    .line 32
    .line 33
    .line 34
    iget-object v4, v1, Laawz;->b:Laaxe;

    .line 35
    .line 36
    check-cast v4, Lmlr;

    .line 37
    .line 38
    iget v2, v2, Lmlp;->x:I

    .line 39
    .line 40
    iput v2, v4, Lmlr;->c:I

    .line 41
    .line 42
    iget v2, v4, Lmlr;->b:I

    .line 43
    .line 44
    or-int/2addr v2, v3

    .line 45
    iput v2, v4, Lmlr;->b:I

    .line 46
    .line 47
    invoke-virtual {v1}, Laawz;->O()V

    .line 48
    .line 49
    .line 50
    iget-object v2, v1, Laawz;->b:Laaxe;

    .line 51
    .line 52
    check-cast v2, Lmlr;

    .line 53
    .line 54
    iget v4, v2, Lmlr;->b:I

    .line 55
    .line 56
    or-int/lit8 v4, v4, 0x2

    .line 57
    .line 58
    iput v4, v2, Lmlr;->b:I

    .line 59
    .line 60
    iput p1, v2, Lmlr;->d:I

    .line 61
    .line 62
    invoke-virtual {v0}, Laawz;->O()V

    .line 63
    .line 64
    .line 65
    iget-object p1, v0, Laawz;->b:Laaxe;

    .line 66
    .line 67
    check-cast p1, Lmla;

    .line 68
    .line 69
    invoke-virtual {v1}, Laawz;->J()Laaxe;

    .line 70
    .line 71
    .line 72
    move-result-object v1

    .line 73
    check-cast v1, Lmlr;

    .line 74
    .line 75
    invoke-static {v1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 76
    .line 77
    .line 78
    iput-object v1, p1, Lmla;->f:Lmlr;

    .line 79
    .line 80
    iget v1, p1, Lmla;->b:I

    .line 81
    .line 82
    or-int/lit8 v1, v1, 0x8

    .line 83
    .line 84
    iput v1, p1, Lmla;->b:I

    .line 85
    .line 86
    invoke-static {v3, p2, p3}, Limz;->w(ZLjava/lang/String;Ljava/lang/String;)Laawz;

    .line 87
    .line 88
    .line 89
    move-result-object p1

    .line 90
    invoke-virtual {v0}, Laawz;->O()V

    .line 91
    .line 92
    .line 93
    iget-object p2, v0, Laawz;->b:Laaxe;

    .line 94
    .line 95
    check-cast p2, Lmla;

    .line 96
    .line 97
    invoke-virtual {p1}, Laawz;->J()Laaxe;

    .line 98
    .line 99
    .line 100
    move-result-object p1

    .line 101
    check-cast p1, Lmkv;

    .line 102
    .line 103
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 104
    .line 105
    .line 106
    iput-object p1, p2, Lmla;->h:Lmkv;

    .line 107
    .line 108
    iget p1, p2, Lmla;->b:I

    .line 109
    .line 110
    or-int/lit8 p1, p1, 0x20

    .line 111
    .line 112
    iput p1, p2, Lmla;->b:I

    .line 113
    .line 114
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 115
    .line 116
    .line 117
    move-result-object p1

    .line 118
    check-cast p1, Lmla;

    .line 119
    .line 120
    const/4 p2, 0x0

    .line 121
    invoke-virtual {p0, p1, p2, p4}, Limz;->e(Lmla;Lojj;Limv;)V

    .line 122
    .line 123
    .line 124
    return-void
.end method
