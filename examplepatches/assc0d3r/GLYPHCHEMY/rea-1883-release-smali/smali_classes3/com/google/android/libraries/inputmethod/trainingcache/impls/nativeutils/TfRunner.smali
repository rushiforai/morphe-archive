.class public final Lcom/google/android/libraries/inputmethod/trainingcache/impls/nativeutils/TfRunner;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/lang/AutoCloseable;


# static fields
.field private static final a:Lxhg;


# instance fields
.field private final b:J


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    const-string v0, "com/google/android/libraries/inputmethod/trainingcache/impls/nativeutils/TfRunner"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lcom/google/android/libraries/inputmethod/trainingcache/impls/nativeutils/TfRunner;->a:Lxhg;

    .line 8
    .line 9
    const-string v0, "tensorflow_jni"

    .line 10
    .line 11
    const/4 v1, 0x1

    .line 12
    invoke-static {v0, v1}, Lcom/google/android/libraries/inputmethod/nativelib/NativeLibHelper;->c(Ljava/lang/String;Z)Z

    .line 13
    .line 14
    .line 15
    return-void
.end method

.method public constructor <init>()V
    .locals 2

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    invoke-static {}, Lcom/google/android/libraries/inputmethod/trainingcache/impls/nativeutils/TfRunner;->createTfRunnerNative()J

    .line 5
    .line 6
    .line 7
    move-result-wide v0

    .line 8
    iput-wide v0, p0, Lcom/google/android/libraries/inputmethod/trainingcache/impls/nativeutils/TfRunner;->b:J

    .line 9
    .line 10
    return-void
.end method

.method private static native createTfRunnerNative()J
.end method

.method private static native deleteTfRunnerNative(J)V
.end method

.method private static native initializeTfRunnerNative([B)[B
.end method

.method private static native runTfRunnerNative([B)[B
.end method


# virtual methods
.method public final a(Ljava/util/Map;Ljava/util/Collection;Ljava/util/Collection;)Ljava/util/List;
    .locals 5

    .line 1
    invoke-interface {p1}, Ljava/util/Map;->isEmpty()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-nez v0, :cond_7

    .line 6
    .line 7
    invoke-static {p2}, Lpjh;->aZ(Ljava/util/Collection;)Z

    .line 8
    .line 9
    .line 10
    move-result v0

    .line 11
    if-eqz v0, :cond_0

    .line 12
    .line 13
    invoke-static {p3}, Lpjh;->aZ(Ljava/util/Collection;)Z

    .line 14
    .line 15
    .line 16
    move-result v0

    .line 17
    if-nez v0, :cond_7

    .line 18
    .line 19
    :cond_0
    sget-object v0, Lzpe;->a:Lzpe;

    .line 20
    .line 21
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 22
    .line 23
    .line 24
    move-result-object v0

    .line 25
    iget-wide v1, p0, Lcom/google/android/libraries/inputmethod/trainingcache/impls/nativeutils/TfRunner;->b:J

    .line 26
    .line 27
    invoke-virtual {v0}, Laawz;->O()V

    .line 28
    .line 29
    .line 30
    iget-object p0, v0, Laawz;->b:Laaxe;

    .line 31
    .line 32
    check-cast p0, Lzpe;

    .line 33
    .line 34
    iget v3, p0, Lzpe;->b:I

    .line 35
    .line 36
    or-int/lit8 v3, v3, 0x1

    .line 37
    .line 38
    iput v3, p0, Lzpe;->b:I

    .line 39
    .line 40
    iput-wide v1, p0, Lzpe;->c:J

    .line 41
    .line 42
    check-cast p1, Lxei;

    .line 43
    .line 44
    invoke-virtual {p1}, Lxei;->js()Lxaf;

    .line 45
    .line 46
    .line 47
    move-result-object p0

    .line 48
    check-cast p0, Lxef;

    .line 49
    .line 50
    invoke-virtual {p0}, Lxef;->k()Lxfo;

    .line 51
    .line 52
    .line 53
    move-result-object p0

    .line 54
    :goto_0
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 55
    .line 56
    .line 57
    move-result p1

    .line 58
    if-eqz p1, :cond_2

    .line 59
    .line 60
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 61
    .line 62
    .line 63
    move-result-object p1

    .line 64
    check-cast p1, Ljava/util/Map$Entry;

    .line 65
    .line 66
    invoke-interface {p1}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 67
    .line 68
    .line 69
    move-result-object v1

    .line 70
    check-cast v1, Ljava/lang/String;

    .line 71
    .line 72
    invoke-interface {p1}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 73
    .line 74
    .line 75
    move-result-object p1

    .line 76
    check-cast p1, Laejg;

    .line 77
    .line 78
    invoke-static {v1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 79
    .line 80
    .line 81
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 82
    .line 83
    .line 84
    invoke-virtual {v0}, Laawz;->O()V

    .line 85
    .line 86
    .line 87
    iget-object v2, v0, Laawz;->b:Laaxe;

    .line 88
    .line 89
    check-cast v2, Lzpe;

    .line 90
    .line 91
    iget-object v3, v2, Lzpe;->d:Laayf;

    .line 92
    .line 93
    iget-boolean v4, v3, Laayf;->b:Z

    .line 94
    .line 95
    if-nez v4, :cond_1

    .line 96
    .line 97
    invoke-virtual {v3}, Laayf;->a()Laayf;

    .line 98
    .line 99
    .line 100
    move-result-object v3

    .line 101
    iput-object v3, v2, Lzpe;->d:Laayf;

    .line 102
    .line 103
    :cond_1
    iget-object v2, v2, Lzpe;->d:Laayf;

    .line 104
    .line 105
    invoke-interface {v2, v1, p1}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 106
    .line 107
    .line 108
    goto :goto_0

    .line 109
    :cond_2
    invoke-virtual {v0}, Laawz;->O()V

    .line 110
    .line 111
    .line 112
    iget-object p0, v0, Laawz;->b:Laaxe;

    .line 113
    .line 114
    check-cast p0, Lzpe;

    .line 115
    .line 116
    iget-object p1, p0, Lzpe;->e:Laaxu;

    .line 117
    .line 118
    invoke-interface {p1}, Laaxu;->c()Z

    .line 119
    .line 120
    .line 121
    move-result v1

    .line 122
    if-nez v1, :cond_3

    .line 123
    .line 124
    invoke-static {p1}, Laaxe;->E(Laaxu;)Laaxu;

    .line 125
    .line 126
    .line 127
    move-result-object p1

    .line 128
    iput-object p1, p0, Lzpe;->e:Laaxu;

    .line 129
    .line 130
    :cond_3
    iget-object p0, p0, Lzpe;->e:Laaxu;

    .line 131
    .line 132
    invoke-static {p2, p0}, Laavo;->C(Ljava/lang/Iterable;Ljava/util/List;)V

    .line 133
    .line 134
    .line 135
    invoke-virtual {v0}, Laawz;->O()V

    .line 136
    .line 137
    .line 138
    iget-object p0, v0, Laawz;->b:Laaxe;

    .line 139
    .line 140
    check-cast p0, Lzpe;

    .line 141
    .line 142
    iget-object p1, p0, Lzpe;->f:Laaxu;

    .line 143
    .line 144
    invoke-interface {p1}, Laaxu;->c()Z

    .line 145
    .line 146
    .line 147
    move-result p2

    .line 148
    if-nez p2, :cond_4

    .line 149
    .line 150
    invoke-static {p1}, Laaxe;->E(Laaxu;)Laaxu;

    .line 151
    .line 152
    .line 153
    move-result-object p1

    .line 154
    iput-object p1, p0, Lzpe;->f:Laaxu;

    .line 155
    .line 156
    :cond_4
    iget-object p0, p0, Lzpe;->f:Laaxu;

    .line 157
    .line 158
    invoke-static {p3, p0}, Laavo;->C(Ljava/lang/Iterable;Ljava/util/List;)V

    .line 159
    .line 160
    .line 161
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 162
    .line 163
    .line 164
    move-result-object p0

    .line 165
    check-cast p0, Lzpe;

    .line 166
    .line 167
    invoke-virtual {p0}, Laavp;->j()[B

    .line 168
    .line 169
    .line 170
    move-result-object p0

    .line 171
    invoke-static {p0}, Lcom/google/android/libraries/inputmethod/trainingcache/impls/nativeutils/TfRunner;->runTfRunnerNative([B)[B

    .line 172
    .line 173
    .line 174
    move-result-object p0

    .line 175
    invoke-static {}, Laawt;->a()Laawt;

    .line 176
    .line 177
    .line 178
    move-result-object p1

    .line 179
    sget-object p2, Lzpf;->a:Lzpf;

    .line 180
    .line 181
    invoke-static {p2, p0, p1}, Laaxe;->x(Laaxe;[BLaawt;)Laaxe;

    .line 182
    .line 183
    .line 184
    move-result-object p0

    .line 185
    check-cast p0, Lzpf;

    .line 186
    .line 187
    iget-object p1, p0, Lzpf;->b:Laauw;

    .line 188
    .line 189
    if-nez p1, :cond_5

    .line 190
    .line 191
    sget-object p1, Laauw;->a:Laauw;

    .line 192
    .line 193
    :cond_5
    iget p2, p1, Laauw;->b:I

    .line 194
    .line 195
    if-nez p2, :cond_6

    .line 196
    .line 197
    iget-object p0, p0, Lzpf;->c:Laaxu;

    .line 198
    .line 199
    goto :goto_1

    .line 200
    :cond_6
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 201
    .line 202
    iget-object p1, p1, Laauw;->c:Ljava/lang/String;

    .line 203
    .line 204
    invoke-static {p1}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 205
    .line 206
    .line 207
    move-result-object p1

    .line 208
    const-string p2, "Failed to run the native TF runner: "

    .line 209
    .line 210
    invoke-virtual {p2, p1}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 211
    .line 212
    .line 213
    move-result-object p1

    .line 214
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 215
    .line 216
    .line 217
    throw p0

    .line 218
    :cond_7
    sget-object p0, Lcom/google/android/libraries/inputmethod/trainingcache/impls/nativeutils/TfRunner;->a:Lxhg;

    .line 219
    .line 220
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 221
    .line 222
    .line 223
    move-result-object p0

    .line 224
    check-cast p0, Lxhd;

    .line 225
    .line 226
    const/16 p1, 0x55

    .line 227
    .line 228
    const-string p2, "TfRunner.java"

    .line 229
    .line 230
    const-string p3, "com/google/android/libraries/inputmethod/trainingcache/impls/nativeutils/TfRunner"

    .line 231
    .line 232
    const-string v0, "run"

    .line 233
    .line 234
    invoke-interface {p0, p3, v0, p1, p2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 235
    .line 236
    .line 237
    move-result-object p0

    .line 238
    check-cast p0, Lxhd;

    .line 239
    .line 240
    const-string p1, "Empty inputs or output node names."

    .line 241
    .line 242
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 243
    .line 244
    .line 245
    sget-object p0, Lxed;->a:Lwyx;

    .line 246
    .line 247
    :goto_1
    return-object p0
.end method

.method public final b(Laawg;Laavs;)V
    .locals 4

    .line 1
    sget-object v0, Lzpc;->a:Lzpc;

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
    check-cast v1, Lzpc;

    .line 13
    .line 14
    iget v2, v1, Lzpc;->b:I

    .line 15
    .line 16
    or-int/lit8 v2, v2, 0x1

    .line 17
    .line 18
    iput v2, v1, Lzpc;->b:I

    .line 19
    .line 20
    iget-wide v2, p0, Lcom/google/android/libraries/inputmethod/trainingcache/impls/nativeutils/TfRunner;->b:J

    .line 21
    .line 22
    iput-wide v2, v1, Lzpc;->c:J

    .line 23
    .line 24
    invoke-virtual {v0}, Laawz;->O()V

    .line 25
    .line 26
    .line 27
    iget-object p0, v0, Laawz;->b:Laaxe;

    .line 28
    .line 29
    check-cast p0, Lzpc;

    .line 30
    .line 31
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 32
    .line 33
    .line 34
    iget v1, p0, Lzpc;->b:I

    .line 35
    .line 36
    or-int/lit8 v1, v1, 0x2

    .line 37
    .line 38
    iput v1, p0, Lzpc;->b:I

    .line 39
    .line 40
    iput-object p1, p0, Lzpc;->d:Laawg;

    .line 41
    .line 42
    invoke-virtual {v0}, Laawz;->O()V

    .line 43
    .line 44
    .line 45
    iget-object p0, v0, Laawz;->b:Laaxe;

    .line 46
    .line 47
    check-cast p0, Lzpc;

    .line 48
    .line 49
    invoke-static {p2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 50
    .line 51
    .line 52
    iput-object p2, p0, Lzpc;->e:Laavs;

    .line 53
    .line 54
    iget p1, p0, Lzpc;->b:I

    .line 55
    .line 56
    or-int/lit8 p1, p1, 0x4

    .line 57
    .line 58
    iput p1, p0, Lzpc;->b:I

    .line 59
    .line 60
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 61
    .line 62
    .line 63
    move-result-object p0

    .line 64
    check-cast p0, Lzpc;

    .line 65
    .line 66
    invoke-virtual {p0}, Laavp;->j()[B

    .line 67
    .line 68
    .line 69
    move-result-object p0

    .line 70
    invoke-static {p0}, Lcom/google/android/libraries/inputmethod/trainingcache/impls/nativeutils/TfRunner;->initializeTfRunnerNative([B)[B

    .line 71
    .line 72
    .line 73
    move-result-object p0

    .line 74
    invoke-static {}, Laawt;->a()Laawt;

    .line 75
    .line 76
    .line 77
    move-result-object p1

    .line 78
    sget-object p2, Lzpd;->a:Lzpd;

    .line 79
    .line 80
    invoke-static {p2, p0, p1}, Laaxe;->x(Laaxe;[BLaawt;)Laaxe;

    .line 81
    .line 82
    .line 83
    move-result-object p0

    .line 84
    check-cast p0, Lzpd;

    .line 85
    .line 86
    iget-object p0, p0, Lzpd;->b:Laauw;

    .line 87
    .line 88
    if-nez p0, :cond_0

    .line 89
    .line 90
    sget-object p0, Laauw;->a:Laauw;

    .line 91
    .line 92
    :cond_0
    iget p1, p0, Laauw;->b:I

    .line 93
    .line 94
    if-nez p1, :cond_1

    .line 95
    .line 96
    return-void

    .line 97
    :cond_1
    new-instance p1, Ljava/lang/IllegalStateException;

    .line 98
    .line 99
    iget-object p0, p0, Laauw;->c:Ljava/lang/String;

    .line 100
    .line 101
    invoke-static {p0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 102
    .line 103
    .line 104
    move-result-object p0

    .line 105
    const-string p2, "Failed to initialize the native TF runner: "

    .line 106
    .line 107
    invoke-virtual {p2, p0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 108
    .line 109
    .line 110
    move-result-object p0

    .line 111
    invoke-direct {p1, p0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 112
    .line 113
    .line 114
    throw p1
.end method

.method public final close()V
    .locals 2

    .line 1
    iget-wide v0, p0, Lcom/google/android/libraries/inputmethod/trainingcache/impls/nativeutils/TfRunner;->b:J

    .line 2
    .line 3
    invoke-static {v0, v1}, Lcom/google/android/libraries/inputmethod/trainingcache/impls/nativeutils/TfRunner;->deleteTfRunnerNative(J)V

    .line 4
    .line 5
    .line 6
    return-void
.end method
