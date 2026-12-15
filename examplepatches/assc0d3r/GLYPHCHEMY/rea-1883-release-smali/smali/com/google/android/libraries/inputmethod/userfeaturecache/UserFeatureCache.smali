.class public Lcom/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/lang/AutoCloseable;
.implements Lsjz;
.implements Lomj;


# static fields
.field public static final a:Lxhg;


# instance fields
.field public volatile b:Lshi;

.field public final c:Lnka;

.field public final d:Ljava/lang/Object;

.field public e:Z

.field public final f:Landroid/content/Context;

.field public final g:Lqhw;

.field private final h:Lj$/util/concurrent/ConcurrentHashMap;

.field private final i:Ljava/util/concurrent/ExecutorService;

.field private final j:Lskc;

.field private final k:Lsjm;

.field private volatile l:Ljava/lang/String;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lcom/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache;->a:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;)V
    .locals 4

    .line 1
    invoke-static {}, Lnqa;->a()Lnqa;

    .line 2
    .line 3
    .line 4
    const-string v0, "UFCache"

    .line 5
    .line 6
    const/16 v1, 0xa

    .line 7
    .line 8
    invoke-static {v0, v1}, Lnqa;->i(Ljava/lang/String;I)Lycf;

    .line 9
    .line 10
    .line 11
    move-result-object v0

    .line 12
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 13
    .line 14
    .line 15
    new-instance v1, Lnka;

    .line 16
    .line 17
    new-instance v2, Lgod;

    .line 18
    .line 19
    const/16 v3, 0x8

    .line 20
    .line 21
    invoke-direct {v2, v3}, Lgod;-><init>(I)V

    .line 22
    .line 23
    .line 24
    invoke-direct {v1, v2}, Lnka;-><init>(Lnjx;)V

    .line 25
    .line 26
    .line 27
    iput-object v1, p0, Lcom/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache;->c:Lnka;

    .line 28
    .line 29
    new-instance v1, Ljava/lang/Object;

    .line 30
    .line 31
    invoke-direct {v1}, Ljava/lang/Object;-><init>()V

    .line 32
    .line 33
    .line 34
    iput-object v1, p0, Lcom/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache;->d:Ljava/lang/Object;

    .line 35
    .line 36
    new-instance v1, Lj$/util/concurrent/ConcurrentHashMap;

    .line 37
    .line 38
    invoke-direct {v1}, Lj$/util/concurrent/ConcurrentHashMap;-><init>()V

    .line 39
    .line 40
    .line 41
    iput-object v1, p0, Lcom/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache;->h:Lj$/util/concurrent/ConcurrentHashMap;

    .line 42
    .line 43
    new-instance v1, Lskc;

    .line 44
    .line 45
    invoke-direct {v1}, Ljava/lang/Object;-><init>()V

    .line 46
    .line 47
    .line 48
    iput-object v1, p0, Lcom/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache;->j:Lskc;

    .line 49
    .line 50
    invoke-static {}, Lqht;->b()Lqhw;

    .line 51
    .line 52
    .line 53
    move-result-object v1

    .line 54
    iput-object v1, p0, Lcom/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache;->g:Lqhw;

    .line 55
    .line 56
    const-string v1, "UNINITIALIZED"

    .line 57
    .line 58
    iput-object v1, p0, Lcom/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache;->l:Ljava/lang/String;

    .line 59
    .line 60
    iput-object p1, p0, Lcom/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache;->f:Landroid/content/Context;

    .line 61
    .line 62
    const/4 p1, 0x0

    .line 63
    iput-object p1, p0, Lcom/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache;->k:Lsjm;

    .line 64
    .line 65
    iput-object v0, p0, Lcom/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache;->i:Ljava/util/concurrent/ExecutorService;

    .line 66
    .line 67
    return-void
.end method

.method private static native nativeCancelUpdate(JJ)V
.end method

.method public static native nativeDestroyUserFeatureCache(J)V
.end method

.method private static native nativeUpdate(J[BJZ)[B
.end method

.method private static native nativeUpdateCachedUserFeature(JJ[B)V
.end method

.method private final u(Lsht;)Lsht;
    .locals 8

    .line 1
    iget-object p0, p0, Lcom/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache;->f:Landroid/content/Context;

    .line 2
    .line 3
    invoke-virtual {p0}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    const v1, 0x7f030024

    .line 8
    .line 9
    .line 10
    invoke-virtual {v0, v1}, Landroid/content/res/Resources;->obtainTypedArray(I)Landroid/content/res/TypedArray;

    .line 11
    .line 12
    .line 13
    move-result-object v0

    .line 14
    invoke-static {p0}, Lpiq;->F(Landroid/content/Context;)Lpiq;

    .line 15
    .line 16
    .line 17
    invoke-static {}, Laakf;->l()Lpho;

    .line 18
    .line 19
    .line 20
    move-result-object p0

    .line 21
    sget-object v1, Lsht;->a:Lsht;

    .line 22
    .line 23
    invoke-virtual {v1}, Laaxe;->n()Laawz;

    .line 24
    .line 25
    .line 26
    move-result-object v1

    .line 27
    const/4 v2, 0x0

    .line 28
    move v3, v2

    .line 29
    :goto_0
    invoke-virtual {v0}, Landroid/content/res/TypedArray;->length()I

    .line 30
    .line 31
    .line 32
    move-result v4

    .line 33
    if-ge v3, v4, :cond_1

    .line 34
    .line 35
    invoke-virtual {v0, v3, v2}, Landroid/content/res/TypedArray;->getResourceId(II)I

    .line 36
    .line 37
    .line 38
    move-result v4

    .line 39
    invoke-virtual {v1}, Laawz;->O()V

    .line 40
    .line 41
    .line 42
    iget-object v5, v1, Laawz;->b:Laaxe;

    .line 43
    .line 44
    check-cast v5, Lsht;

    .line 45
    .line 46
    iget-object v6, v5, Lsht;->c:Laaxl;

    .line 47
    .line 48
    invoke-interface {v6}, Laaxl;->c()Z

    .line 49
    .line 50
    .line 51
    move-result v7

    .line 52
    if-nez v7, :cond_0

    .line 53
    .line 54
    invoke-static {v6}, Laaxe;->C(Laaxl;)Laaxl;

    .line 55
    .line 56
    .line 57
    move-result-object v6

    .line 58
    iput-object v6, v5, Lsht;->c:Laaxl;

    .line 59
    .line 60
    :cond_0
    iget-object v5, v5, Lsht;->c:Laaxl;

    .line 61
    .line 62
    invoke-interface {v5, v4}, Laaxl;->g(I)V

    .line 63
    .line 64
    .line 65
    add-int/lit8 v3, v3, 0x1

    .line 66
    .line 67
    goto :goto_0

    .line 68
    :cond_1
    if-eqz p0, :cond_2

    .line 69
    .line 70
    invoke-interface {p0, v2}, Lpho;->n(I)Ljava/lang/CharSequence;

    .line 71
    .line 72
    .line 73
    move-result-object p0

    .line 74
    invoke-interface {p0}, Ljava/lang/CharSequence;->toString()Ljava/lang/String;

    .line 75
    .line 76
    .line 77
    move-result-object p0

    .line 78
    invoke-virtual {v1}, Laawz;->O()V

    .line 79
    .line 80
    .line 81
    iget-object v2, v1, Laawz;->b:Laaxe;

    .line 82
    .line 83
    check-cast v2, Lsht;

    .line 84
    .line 85
    invoke-static {p0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 86
    .line 87
    .line 88
    iget v3, v2, Lsht;->b:I

    .line 89
    .line 90
    or-int/lit8 v3, v3, 0x8

    .line 91
    .line 92
    iput v3, v2, Lsht;->b:I

    .line 93
    .line 94
    iput-object p0, v2, Lsht;->d:Ljava/lang/String;

    .line 95
    .line 96
    :cond_2
    invoke-virtual {v0}, Landroid/content/res/TypedArray;->recycle()V

    .line 97
    .line 98
    .line 99
    invoke-virtual {v1, p1}, Laawz;->T(Laaxe;)V

    .line 100
    .line 101
    .line 102
    invoke-virtual {v1}, Laawz;->J()Laaxe;

    .line 103
    .line 104
    .line 105
    move-result-object p0

    .line 106
    check-cast p0, Lsht;

    .line 107
    .line 108
    return-object p0
.end method

.method private static v(Lsjq;)Lsjm;
    .locals 7

    .line 1
    invoke-static {p0}, Lcom/google/android/libraries/inputmethod/userfeaturecache/metrics/InputActionsUserFeatureProcessor;->e(Lsjq;)Lsjq;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    new-instance v0, Ljava/util/LinkedHashMap;

    .line 6
    .line 7
    invoke-direct {v0}, Ljava/util/LinkedHashMap;-><init>()V

    .line 8
    .line 9
    .line 10
    new-instance v1, Ljava/util/LinkedHashMap;

    .line 11
    .line 12
    invoke-direct {v1}, Ljava/util/LinkedHashMap;-><init>()V

    .line 13
    .line 14
    .line 15
    iget-object p0, p0, Lsjq;->b:Laaxu;

    .line 16
    .line 17
    invoke-interface {p0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 18
    .line 19
    .line 20
    move-result-object p0

    .line 21
    :goto_0
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 22
    .line 23
    .line 24
    move-result v2

    .line 25
    const-string v3, ""

    .line 26
    .line 27
    if-eqz v2, :cond_3

    .line 28
    .line 29
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 30
    .line 31
    .line 32
    move-result-object v2

    .line 33
    check-cast v2, Lsjp;

    .line 34
    .line 35
    iget-object v4, v2, Lsjp;->g:Laaxu;

    .line 36
    .line 37
    invoke-interface {v4}, Laaxu;->size()I

    .line 38
    .line 39
    .line 40
    move-result v4

    .line 41
    if-eqz v4, :cond_0

    .line 42
    .line 43
    iget-object v3, v2, Lsjp;->g:Laaxu;

    .line 44
    .line 45
    const/4 v4, 0x0

    .line 46
    invoke-interface {v3, v4}, Laaxu;->get(I)Ljava/lang/Object;

    .line 47
    .line 48
    .line 49
    move-result-object v3

    .line 50
    check-cast v3, Ljava/lang/String;

    .line 51
    .line 52
    :cond_0
    iget-object v2, v2, Lsjp;->e:Laaxu;

    .line 53
    .line 54
    invoke-interface {v2}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 55
    .line 56
    .line 57
    move-result-object v2

    .line 58
    :goto_1
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    .line 59
    .line 60
    .line 61
    move-result v4

    .line 62
    if-eqz v4, :cond_2

    .line 63
    .line 64
    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 65
    .line 66
    .line 67
    move-result-object v4

    .line 68
    check-cast v4, Lsjj;

    .line 69
    .line 70
    iget v5, v4, Lsjj;->b:I

    .line 71
    .line 72
    invoke-static {v5}, Lsji;->a(I)Lsji;

    .line 73
    .line 74
    .line 75
    move-result-object v5

    .line 76
    sget-object v6, Lsji;->x:Lsji;

    .line 77
    .line 78
    if-eq v5, v6, :cond_1

    .line 79
    .line 80
    sget-object v6, Lsji;->w:Lsji;

    .line 81
    .line 82
    if-eq v5, v6, :cond_1

    .line 83
    .line 84
    invoke-static {v1, v5, v4}, Lj$/util/Map$-EL;->putIfAbsent(Ljava/util/Map;Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 85
    .line 86
    .line 87
    new-instance v4, Lryb;

    .line 88
    .line 89
    const/4 v6, 0x6

    .line 90
    invoke-direct {v4, v6}, Lryb;-><init>(I)V

    .line 91
    .line 92
    .line 93
    invoke-static {v0, v5, v4}, Lj$/util/Map$-EL;->computeIfAbsent(Ljava/util/Map;Ljava/lang/Object;Ljava/util/function/Function;)Ljava/lang/Object;

    .line 94
    .line 95
    .line 96
    move-result-object v4

    .line 97
    check-cast v4, Ljava/util/Set;

    .line 98
    .line 99
    invoke-interface {v4, v3}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    .line 100
    .line 101
    .line 102
    :cond_1
    goto :goto_1

    .line 103
    :cond_2
    goto :goto_0

    .line 104
    :cond_3
    sget-object p0, Lsjm;->a:Lsjm;

    .line 105
    .line 106
    invoke-virtual {p0}, Laaxe;->n()Laawz;

    .line 107
    .line 108
    .line 109
    move-result-object p0

    .line 110
    invoke-interface {v0}, Ljava/util/Map;->entrySet()Ljava/util/Set;

    .line 111
    .line 112
    .line 113
    move-result-object v0

    .line 114
    invoke-interface {v0}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 115
    .line 116
    .line 117
    move-result-object v0

    .line 118
    :goto_2
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 119
    .line 120
    .line 121
    move-result v2

    .line 122
    if-eqz v2, :cond_8

    .line 123
    .line 124
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 125
    .line 126
    .line 127
    move-result-object v2

    .line 128
    check-cast v2, Ljava/util/Map$Entry;

    .line 129
    .line 130
    invoke-interface {v2}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 131
    .line 132
    .line 133
    move-result-object v4

    .line 134
    invoke-interface {v1, v4}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 135
    .line 136
    .line 137
    move-result-object v4

    .line 138
    check-cast v4, Lsjj;

    .line 139
    .line 140
    if-eqz v4, :cond_7

    .line 141
    .line 142
    sget-object v5, Lsjk;->a:Lsjk;

    .line 143
    .line 144
    invoke-virtual {v5}, Laaxe;->n()Laawz;

    .line 145
    .line 146
    .line 147
    move-result-object v5

    .line 148
    invoke-virtual {v5}, Laawz;->O()V

    .line 149
    .line 150
    .line 151
    iget-object v6, v5, Laawz;->b:Laaxe;

    .line 152
    .line 153
    check-cast v6, Lsjk;

    .line 154
    .line 155
    invoke-static {v4}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 156
    .line 157
    .line 158
    iput-object v4, v6, Lsjk;->c:Lsjj;

    .line 159
    .line 160
    iget v4, v6, Lsjk;->b:I

    .line 161
    .line 162
    or-int/lit8 v4, v4, 0x1

    .line 163
    .line 164
    iput v4, v6, Lsjk;->b:I

    .line 165
    .line 166
    invoke-interface {v2}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 167
    .line 168
    .line 169
    move-result-object v2

    .line 170
    check-cast v2, Ljava/util/Set;

    .line 171
    .line 172
    invoke-interface {v2, v3}, Ljava/util/Set;->contains(Ljava/lang/Object;)Z

    .line 173
    .line 174
    .line 175
    move-result v4

    .line 176
    if-eqz v4, :cond_4

    .line 177
    .line 178
    invoke-virtual {v5, v3}, Laawz;->aQ(Ljava/lang/String;)V

    .line 179
    .line 180
    .line 181
    :cond_4
    invoke-interface {v2}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 182
    .line 183
    .line 184
    move-result-object v2

    .line 185
    :goto_3
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    .line 186
    .line 187
    .line 188
    move-result v4

    .line 189
    if-eqz v4, :cond_6

    .line 190
    .line 191
    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 192
    .line 193
    .line 194
    move-result-object v4

    .line 195
    check-cast v4, Ljava/lang/String;

    .line 196
    .line 197
    invoke-virtual {v4, v3}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 198
    .line 199
    .line 200
    move-result v6

    .line 201
    if-nez v6, :cond_5

    .line 202
    .line 203
    invoke-virtual {v5, v4}, Laawz;->aQ(Ljava/lang/String;)V

    .line 204
    .line 205
    .line 206
    :cond_5
    goto :goto_3

    .line 207
    :cond_6
    invoke-virtual {p0, v5}, Laawz;->bW(Laawz;)V

    .line 208
    .line 209
    .line 210
    :cond_7
    goto :goto_2

    .line 211
    :cond_8
    invoke-virtual {p0}, Laawz;->J()Laaxe;

    .line 212
    .line 213
    .line 214
    move-result-object p0

    .line 215
    check-cast p0, Lsjm;

    .line 216
    .line 217
    return-object p0
.end method

.method private final w()V
    .locals 11

    .line 1
    iget-object v1, p0, Lcom/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache;->d:Ljava/lang/Object;

    .line 2
    .line 3
    monitor-enter v1

    .line 4
    :try_start_0
    iget-boolean v0, p0, Lcom/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache;->e:Z
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 5
    .line 6
    const-string v2, "UserFeatureCache.java"

    .line 7
    .line 8
    if-eqz v0, :cond_0

    .line 9
    .line 10
    :try_start_1
    sget-object p0, Lcom/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache;->a:Lxhg;

    .line 11
    .line 12
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 13
    .line 14
    .line 15
    move-result-object p0

    .line 16
    check-cast p0, Lxhd;

    .line 17
    .line 18
    const-string v0, "com/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache"

    .line 19
    .line 20
    const-string v3, "createUserFeatureCache"

    .line 21
    .line 22
    const/16 v4, 0x1ab

    .line 23
    .line 24
    invoke-interface {p0, v0, v3, v4, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 25
    .line 26
    .line 27
    move-result-object p0

    .line 28
    check-cast p0, Lxhd;

    .line 29
    .line 30
    const-string v0, "Skip creating native user feature cache after close()."

    .line 31
    .line 32
    invoke-interface {p0, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 33
    .line 34
    .line 35
    monitor-exit v1

    .line 36
    return-void

    .line 37
    :cond_0
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache;->b()Lsjm;

    .line 38
    .line 39
    .line 40
    move-result-object v0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 41
    :try_start_2
    iget-object v3, p0, Lcom/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache;->c:Lnka;

    .line 42
    .line 43
    new-instance v4, Lhnm;

    .line 44
    .line 45
    const/16 v5, 0xb

    .line 46
    .line 47
    const/4 v6, 0x0

    .line 48
    invoke-direct {v4, p0, v0, v5, v6}, Lhnm;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 49
    .line 50
    .line 51
    invoke-virtual {v3, v4}, Lnka;->c(Lwsj;)V
    :try_end_2
    .catch Ljava/lang/IllegalStateException; {:try_start_2 .. :try_end_2} :catch_2
    .catch Ljava/lang/UnsatisfiedLinkError; {:try_start_2 .. :try_end_2} :catch_1
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 52
    .line 53
    .line 54
    :try_start_3
    sget-object v0, Lsjn;->d:Lona;

    .line 55
    .line 56
    invoke-virtual {v0}, Lona;->l()Laayi;

    .line 57
    .line 58
    .line 59
    move-result-object v0

    .line 60
    check-cast v0, Lsjq;

    .line 61
    .line 62
    iget-object v2, v0, Lsjq;->b:Laaxu;

    .line 63
    .line 64
    invoke-interface {v2}, Laaxu;->size()I

    .line 65
    .line 66
    .line 67
    move-result v2

    .line 68
    if-lez v2, :cond_1

    .line 69
    .line 70
    iget-object v2, p0, Lcom/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache;->g:Lqhw;

    .line 71
    .line 72
    iget-object v3, p0, Lcom/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache;->f:Landroid/content/Context;

    .line 73
    .line 74
    invoke-virtual {p0, v0}, Lcom/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache;->c(Lsjq;)Lsjq;

    .line 75
    .line 76
    .line 77
    move-result-object p0

    .line 78
    sget-object v0, Lcom/google/android/libraries/inputmethod/userfeaturecache/metrics/InputActionsUserFeatureProcessor;->a:Lxhg;

    .line 79
    .line 80
    const-string v9, "InputActionsUserFeatureProcessor.java"
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_0

    .line 81
    .line 82
    :try_start_4
    new-instance v0, Lcom/google/android/libraries/inputmethod/userfeaturecache/metrics/InputActionsUserFeatureProcessor;

    .line 83
    .line 84
    invoke-direct {v0, v3, p0}, Lcom/google/android/libraries/inputmethod/userfeaturecache/metrics/InputActionsUserFeatureProcessor;-><init>(Landroid/content/Context;Lsjq;)V

    .line 85
    .line 86
    .line 87
    invoke-interface {v2, v0}, Lqhw;->a(Lqhv;)Lqhw;
    :try_end_4
    .catch Ljava/lang/RuntimeException; {:try_start_4 .. :try_end_4} :catch_0
    .catchall {:try_start_4 .. :try_end_4} :catchall_0

    .line 88
    .line 89
    .line 90
    goto :goto_0

    .line 91
    :catch_0
    move-exception v0

    .line 92
    move-object p0, v0

    .line 93
    move-object v10, p0

    .line 94
    :try_start_5
    sget-object p0, Lcom/google/android/libraries/inputmethod/userfeaturecache/metrics/InputActionsUserFeatureProcessor;->a:Lxhg;

    .line 95
    .line 96
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 97
    .line 98
    .line 99
    move-result-object v4

    .line 100
    const-string v6, "com/google/android/libraries/inputmethod/userfeaturecache/metrics/InputActionsUserFeatureProcessor"

    .line 101
    .line 102
    const-string v7, "addToMetricsManager"

    .line 103
    .line 104
    const-string v5, "Failed to create InputActionsUserFeatureProcessor"

    .line 105
    .line 106
    const/16 v8, 0xe5

    .line 107
    .line 108
    invoke-static/range {v4 .. v10}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 109
    .line 110
    .line 111
    goto :goto_0

    .line 112
    :cond_1
    sget-object v0, Lska;->d:Lomh;

    .line 113
    .line 114
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 115
    .line 116
    .line 117
    move-result-object v0

    .line 118
    check-cast v0, Ljava/lang/Boolean;

    .line 119
    .line 120
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 121
    .line 122
    .line 123
    move-result v0

    .line 124
    iget-object v2, p0, Lcom/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache;->g:Lqhw;

    .line 125
    .line 126
    if-eqz v0, :cond_2

    .line 127
    .line 128
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache;->f:Landroid/content/Context;

    .line 129
    .line 130
    sget-object v3, Lska;->c:Lona;

    .line 131
    .line 132
    invoke-virtual {v3}, Lona;->l()Laayi;

    .line 133
    .line 134
    .line 135
    move-result-object v3

    .line 136
    check-cast v3, Lshn;

    .line 137
    .line 138
    sget-object v4, Lska;->a:Lona;

    .line 139
    .line 140
    invoke-virtual {v4}, Lona;->l()Laayi;

    .line 141
    .line 142
    .line 143
    move-result-object v4

    .line 144
    check-cast v4, Labaq;

    .line 145
    .line 146
    iget-object v4, v4, Labaq;->b:Laaxu;

    .line 147
    .line 148
    iget-object p0, p0, Lcom/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache;->b:Lshi;

    .line 149
    .line 150
    invoke-static {v2, v0, v3, v4, p0}, Lcom/google/android/libraries/inputmethod/userfeaturecache/metrics/InputActionsUserFeatureProcessor;->k(Lqhw;Landroid/content/Context;Lshn;Ljava/util/List;Lshi;)V

    .line 151
    .line 152
    .line 153
    goto :goto_0

    .line 154
    :cond_2
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache;->f:Landroid/content/Context;

    .line 155
    .line 156
    sget-object v3, Lska;->a:Lona;

    .line 157
    .line 158
    invoke-virtual {v3}, Lona;->l()Laayi;

    .line 159
    .line 160
    .line 161
    move-result-object v3

    .line 162
    check-cast v3, Labaq;

    .line 163
    .line 164
    iget-object v3, v3, Labaq;->b:Laaxu;

    .line 165
    .line 166
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache;->o()[B

    .line 167
    .line 168
    .line 169
    move-result-object p0

    .line 170
    invoke-static {v2, v0, v3, p0}, Lcom/google/android/libraries/inputmethod/userfeaturecache/metrics/InputActionsUserFeatureProcessor;->j(Lqhw;Landroid/content/Context;Ljava/util/List;[B)V

    .line 171
    .line 172
    .line 173
    :goto_0
    monitor-exit v1

    .line 174
    goto :goto_1

    .line 175
    :catch_1
    move-exception v0

    .line 176
    sget-object v3, Lcom/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache;->a:Lxhg;

    .line 177
    .line 178
    invoke-virtual {v3}, Lxgw;->c()Lxhu;

    .line 179
    .line 180
    .line 181
    move-result-object v3

    .line 182
    check-cast v3, Lxhd;

    .line 183
    .line 184
    invoke-interface {v3, v0}, Lxhd;->i(Ljava/lang/Throwable;)Lxhu;

    .line 185
    .line 186
    .line 187
    move-result-object v0

    .line 188
    check-cast v0, Lxhd;

    .line 189
    .line 190
    const-string v3, "com/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache"

    .line 191
    .line 192
    const-string v4, "createUserFeatureCache"

    .line 193
    .line 194
    const/16 v5, 0x1bc

    .line 195
    .line 196
    invoke-interface {v0, v3, v4, v5, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 197
    .line 198
    .line 199
    move-result-object v0

    .line 200
    check-cast v0, Lxhd;

    .line 201
    .line 202
    const-string v2, "User feature cache shared library not loaded."

    .line 203
    .line 204
    invoke-interface {v0, v2}, Lxhd;->t(Ljava/lang/String;)V

    .line 205
    .line 206
    .line 207
    iget-object p0, p0, Lcom/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache;->g:Lqhw;

    .line 208
    .line 209
    sget-object v0, Lsjo;->a:Lsjo;

    .line 210
    .line 211
    const/4 v2, 0x0

    .line 212
    new-array v2, v2, [Ljava/lang/Object;

    .line 213
    .line 214
    invoke-interface {p0, v0, v2}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 215
    .line 216
    .line 217
    monitor-exit v1

    .line 218
    goto :goto_1

    .line 219
    :catch_2
    sget-object p0, Lcom/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache;->a:Lxhg;

    .line 220
    .line 221
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 222
    .line 223
    .line 224
    move-result-object p0

    .line 225
    check-cast p0, Lxhd;

    .line 226
    .line 227
    const-string v0, "com/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache"

    .line 228
    .line 229
    const-string v3, "createUserFeatureCache"

    .line 230
    .line 231
    const/16 v4, 0x1b9

    .line 232
    .line 233
    invoke-interface {p0, v0, v3, v4, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 234
    .line 235
    .line 236
    move-result-object p0

    .line 237
    check-cast p0, Lxhd;

    .line 238
    .line 239
    const-string v0, "Create native user feature cache failed."

    .line 240
    .line 241
    invoke-interface {p0, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 242
    .line 243
    .line 244
    monitor-exit v1

    .line 245
    :goto_1
    return-void

    .line 246
    :goto_2
    monitor-exit v1
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_0

    .line 247
    throw p0

    .line 248
    :catchall_0
    move-exception v0

    .line 249
    move-object p0, v0

    .line 250
    goto :goto_2
.end method

.method private final x()V
    .locals 4

    .line 1
    const/4 v0, 0x0

    .line 2
    iput-object v0, p0, Lcom/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache;->b:Lshi;

    .line 3
    .line 4
    iget-object v1, p0, Lcom/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache;->h:Lj$/util/concurrent/ConcurrentHashMap;

    .line 5
    .line 6
    invoke-virtual {v1}, Lj$/util/concurrent/ConcurrentHashMap;->clear()V

    .line 7
    .line 8
    .line 9
    const/4 v1, 0x1

    .line 10
    iget-boolean v2, p0, Lcom/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache;->e:Z

    .line 11
    .line 12
    if-eq v1, v2, :cond_0

    .line 13
    .line 14
    const-string v1, "DESTROYED"

    .line 15
    .line 16
    goto :goto_0

    .line 17
    :cond_0
    const-string v1, "CLOSED"

    .line 18
    .line 19
    :goto_0
    iput-object v1, p0, Lcom/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache;->l:Ljava/lang/String;

    .line 20
    .line 21
    new-instance v1, Lnjz;

    .line 22
    .line 23
    iget-object v2, p0, Lcom/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache;->c:Lnka;

    .line 24
    .line 25
    invoke-direct {v1, v2, v0}, Lnjz;-><init>(Lnka;[B)V

    .line 26
    .line 27
    .line 28
    const-wide/16 v2, 0x0

    .line 29
    .line 30
    :try_start_0
    invoke-virtual {v1, v2, v3}, Lnjz;->b(J)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 31
    .line 32
    .line 33
    invoke-virtual {v1}, Lnjz;->close()V

    .line 34
    .line 35
    .line 36
    iget-object p0, p0, Lcom/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache;->g:Lqhw;

    .line 37
    .line 38
    invoke-static {p0}, Lcom/google/android/libraries/inputmethod/userfeaturecache/metrics/InputActionsUserFeatureProcessor;->l(Lqhw;)V

    .line 39
    .line 40
    .line 41
    return-void

    .line 42
    :catchall_0
    move-exception p0

    .line 43
    :try_start_1
    invoke-virtual {v1}, Lnjz;->close()V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_1

    .line 44
    .line 45
    .line 46
    goto :goto_1

    .line 47
    :catchall_1
    move-exception v0

    .line 48
    invoke-virtual {p0, v0}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 49
    .line 50
    .line 51
    :goto_1
    throw p0
.end method

.method private static y(I)Z
    .locals 5

    .line 1
    invoke-static {}, Lsji;->values()[Lsji;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    array-length v0, v0

    .line 6
    if-lt p0, v0, :cond_0

    .line 7
    .line 8
    sget-object v0, Lcom/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache;->a:Lxhg;

    .line 9
    .line 10
    invoke-virtual {v0}, Lxgw;->c()Lxhu;

    .line 11
    .line 12
    .line 13
    move-result-object v0

    .line 14
    check-cast v0, Lxhd;

    .line 15
    .line 16
    const/16 v1, 0x34d

    .line 17
    .line 18
    const-string v2, "UserFeatureCache.java"

    .line 19
    .line 20
    const-string v3, "com/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache"

    .line 21
    .line 22
    const-string v4, "checkFeatureOneofCase"

    .line 23
    .line 24
    invoke-interface {v0, v3, v4, v1, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 25
    .line 26
    .line 27
    move-result-object v0

    .line 28
    check-cast v0, Lxhd;

    .line 29
    .line 30
    const-string v1, "Invalid feature id provided: %d"

    .line 31
    .line 32
    invoke-interface {v0, v1, p0}, Lxhd;->u(Ljava/lang/String;I)V

    .line 33
    .line 34
    .line 35
    const/4 p0, 0x0

    .line 36
    goto :goto_0

    .line 37
    :cond_0
    const/4 p0, 0x1

    .line 38
    :goto_0
    return p0
.end method


# virtual methods
.method public final b()Lsjm;
    .locals 11

    .line 1
    sget-object v0, Lsjm;->a:Lsjm;

    .line 2
    .line 3
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sget-object v1, Lsjn;->d:Lona;

    .line 8
    .line 9
    invoke-virtual {v1}, Lona;->l()Laayi;

    .line 10
    .line 11
    .line 12
    move-result-object v1

    .line 13
    check-cast v1, Lsjq;

    .line 14
    .line 15
    iget-object v2, v1, Lsjq;->b:Laaxu;

    .line 16
    .line 17
    invoke-interface {v2}, Laaxu;->size()I

    .line 18
    .line 19
    .line 20
    move-result v2

    .line 21
    const/16 v3, 0x29

    .line 22
    .line 23
    if-lez v2, :cond_0

    .line 24
    .line 25
    invoke-static {v1}, Lcom/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache;->v(Lsjq;)Lsjm;

    .line 26
    .line 27
    .line 28
    move-result-object v2

    .line 29
    invoke-virtual {v0, v2}, Laawz;->T(Laaxe;)V

    .line 30
    .line 31
    .line 32
    iget-object v1, v1, Lsjq;->b:Laaxu;

    .line 33
    .line 34
    invoke-interface {v1}, Laaxu;->size()I

    .line 35
    .line 36
    .line 37
    move-result v1

    .line 38
    new-instance v2, Ljava/lang/StringBuilder;

    .line 39
    .line 40
    const-string v4, "UserFeatureCacheProcessors (count="

    .line 41
    .line 42
    invoke-direct {v2, v4}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 43
    .line 44
    .line 45
    invoke-virtual {v2, v1}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 46
    .line 47
    .line 48
    invoke-virtual {v2, v3}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 49
    .line 50
    .line 51
    invoke-virtual {v2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 52
    .line 53
    .line 54
    move-result-object v1

    .line 55
    iput-object v1, p0, Lcom/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache;->l:Ljava/lang/String;

    .line 56
    .line 57
    goto/16 :goto_2

    .line 58
    .line 59
    :cond_0
    sget-object v1, Lsjn;->c:Lona;

    .line 60
    .line 61
    invoke-virtual {v1}, Lona;->l()Laayi;

    .line 62
    .line 63
    .line 64
    move-result-object v1

    .line 65
    check-cast v1, Lsjm;

    .line 66
    .line 67
    iget-object v2, v1, Lsjm;->b:Laaxu;

    .line 68
    .line 69
    invoke-interface {v2}, Laaxu;->size()I

    .line 70
    .line 71
    .line 72
    move-result v2

    .line 73
    const-string v4, ""

    .line 74
    .line 75
    if-eqz v2, :cond_4

    .line 76
    .line 77
    iget-object v2, v1, Lsjm;->b:Laaxu;

    .line 78
    .line 79
    invoke-interface {v2}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 80
    .line 81
    .line 82
    move-result-object v2

    .line 83
    :goto_0
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    .line 84
    .line 85
    .line 86
    move-result v5

    .line 87
    if-eqz v5, :cond_3

    .line 88
    .line 89
    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 90
    .line 91
    .line 92
    move-result-object v5

    .line 93
    check-cast v5, Lsjk;

    .line 94
    .line 95
    invoke-virtual {v5}, Laaxe;->q()Laawz;

    .line 96
    .line 97
    .line 98
    move-result-object v5

    .line 99
    iget-object v6, v5, Laawz;->b:Laaxe;

    .line 100
    .line 101
    check-cast v6, Lsjk;

    .line 102
    .line 103
    iget-object v6, v6, Lsjk;->d:Laaxu;

    .line 104
    .line 105
    invoke-interface {v6}, Laaxu;->size()I

    .line 106
    .line 107
    .line 108
    move-result v6

    .line 109
    if-nez v6, :cond_2

    .line 110
    .line 111
    sget-object v6, Lcom/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache;->a:Lxhg;

    .line 112
    .line 113
    invoke-virtual {v6}, Lxgw;->d()Lxhu;

    .line 114
    .line 115
    .line 116
    move-result-object v6

    .line 117
    check-cast v6, Lxhd;

    .line 118
    .line 119
    const/16 v7, 0xf3

    .line 120
    .line 121
    const-string v8, "UserFeatureCache.java"

    .line 122
    .line 123
    const-string v9, "com/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache"

    .line 124
    .line 125
    const-string v10, "addRegisteredDataStores"

    .line 126
    .line 127
    invoke-interface {v6, v9, v10, v7, v8}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 128
    .line 129
    .line 130
    move-result-object v6

    .line 131
    check-cast v6, Lxhd;

    .line 132
    .line 133
    iget-object v7, v5, Laawz;->b:Laaxe;

    .line 134
    .line 135
    check-cast v7, Lsjk;

    .line 136
    .line 137
    iget-object v7, v7, Lsjk;->c:Lsjj;

    .line 138
    .line 139
    if-nez v7, :cond_1

    .line 140
    .line 141
    sget-object v7, Lsjj;->a:Lsjj;

    .line 142
    .line 143
    :cond_1
    iget v7, v7, Lsjj;->b:I

    .line 144
    .line 145
    invoke-static {v7}, Lsji;->a(I)Lsji;

    .line 146
    .line 147
    .line 148
    move-result-object v7

    .line 149
    iget v7, v7, Lsji;->y:I

    .line 150
    .line 151
    add-int/lit8 v7, v7, -0x1

    .line 152
    .line 153
    const-string v8, "Feature misses namespace: id = %d"

    .line 154
    .line 155
    invoke-interface {v6, v8, v7}, Lxhd;->u(Ljava/lang/String;I)V

    .line 156
    .line 157
    .line 158
    invoke-virtual {v5, v4}, Laawz;->aQ(Ljava/lang/String;)V

    .line 159
    .line 160
    .line 161
    :cond_2
    invoke-virtual {v0, v5}, Laawz;->bW(Laawz;)V

    .line 162
    .line 163
    .line 164
    goto :goto_0

    .line 165
    :cond_3
    iget-object v1, v1, Lsjm;->b:Laaxu;

    .line 166
    .line 167
    invoke-interface {v1}, Laaxu;->size()I

    .line 168
    .line 169
    .line 170
    move-result v1

    .line 171
    new-instance v2, Ljava/lang/StringBuilder;

    .line 172
    .line 173
    const-string v4, "FeaturesV2 (count="

    .line 174
    .line 175
    invoke-direct {v2, v4}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 176
    .line 177
    .line 178
    invoke-virtual {v2, v1}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 179
    .line 180
    .line 181
    invoke-virtual {v2, v3}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 182
    .line 183
    .line 184
    invoke-virtual {v2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 185
    .line 186
    .line 187
    move-result-object v1

    .line 188
    iput-object v1, p0, Lcom/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache;->l:Ljava/lang/String;

    .line 189
    .line 190
    goto :goto_2

    .line 191
    :cond_4
    sget-object v1, Lsjn;->b:Lona;

    .line 192
    .line 193
    invoke-virtual {v1}, Lona;->l()Laayi;

    .line 194
    .line 195
    .line 196
    move-result-object v1

    .line 197
    check-cast v1, Lsjl;

    .line 198
    .line 199
    iget-object v2, v1, Lsjl;->b:Laaxu;

    .line 200
    .line 201
    invoke-interface {v2}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 202
    .line 203
    .line 204
    move-result-object v2

    .line 205
    :goto_1
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    .line 206
    .line 207
    .line 208
    move-result v5

    .line 209
    if-eqz v5, :cond_5

    .line 210
    .line 211
    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 212
    .line 213
    .line 214
    move-result-object v5

    .line 215
    check-cast v5, Lsjj;

    .line 216
    .line 217
    sget-object v6, Lsjk;->a:Lsjk;

    .line 218
    .line 219
    invoke-virtual {v6}, Laaxe;->n()Laawz;

    .line 220
    .line 221
    .line 222
    move-result-object v6

    .line 223
    invoke-virtual {v6}, Laawz;->O()V

    .line 224
    .line 225
    .line 226
    iget-object v7, v6, Laawz;->b:Laaxe;

    .line 227
    .line 228
    check-cast v7, Lsjk;

    .line 229
    .line 230
    invoke-static {v5}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 231
    .line 232
    .line 233
    iput-object v5, v7, Lsjk;->c:Lsjj;

    .line 234
    .line 235
    iget v5, v7, Lsjk;->b:I

    .line 236
    .line 237
    or-int/lit8 v5, v5, 0x1

    .line 238
    .line 239
    iput v5, v7, Lsjk;->b:I

    .line 240
    .line 241
    invoke-virtual {v6, v4}, Laawz;->aQ(Ljava/lang/String;)V

    .line 242
    .line 243
    .line 244
    invoke-virtual {v0, v6}, Laawz;->bW(Laawz;)V

    .line 245
    .line 246
    .line 247
    goto :goto_1

    .line 248
    :cond_5
    iget-object v1, v1, Lsjl;->b:Laaxu;

    .line 249
    .line 250
    invoke-interface {v1}, Laaxu;->size()I

    .line 251
    .line 252
    .line 253
    move-result v1

    .line 254
    new-instance v2, Ljava/lang/StringBuilder;

    .line 255
    .line 256
    const-string v4, "FeaturesV1 (count="

    .line 257
    .line 258
    invoke-direct {v2, v4}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 259
    .line 260
    .line 261
    invoke-virtual {v2, v1}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 262
    .line 263
    .line 264
    invoke-virtual {v2, v3}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 265
    .line 266
    .line 267
    invoke-virtual {v2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 268
    .line 269
    .line 270
    move-result-object v1

    .line 271
    iput-object v1, p0, Lcom/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache;->l:Ljava/lang/String;

    .line 272
    .line 273
    :goto_2
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 274
    .line 275
    .line 276
    move-result-object v1

    .line 277
    check-cast v1, Lsjm;

    .line 278
    .line 279
    new-instance v2, Lshi;

    .line 280
    .line 281
    invoke-direct {v2, v1}, Lshi;-><init>(Lsjm;)V

    .line 282
    .line 283
    .line 284
    iput-object v2, p0, Lcom/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache;->b:Lshi;

    .line 285
    .line 286
    iget-object v0, v0, Laawz;->b:Laaxe;

    .line 287
    .line 288
    check-cast v0, Lsjm;

    .line 289
    .line 290
    iget-object v0, v0, Lsjm;->b:Laaxu;

    .line 291
    .line 292
    invoke-static {v0}, Lj$/util/DesugarCollections;->unmodifiableList(Ljava/util/List;)Ljava/util/List;

    .line 293
    .line 294
    .line 295
    move-result-object v0

    .line 296
    invoke-interface {v0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 297
    .line 298
    .line 299
    move-result-object v0

    .line 300
    :goto_3
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 301
    .line 302
    .line 303
    move-result v2

    .line 304
    if-eqz v2, :cond_8

    .line 305
    .line 306
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 307
    .line 308
    .line 309
    move-result-object v2

    .line 310
    check-cast v2, Lsjk;

    .line 311
    .line 312
    iget-object v3, v2, Lsjk;->d:Laaxu;

    .line 313
    .line 314
    invoke-interface {v3}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 315
    .line 316
    .line 317
    move-result-object v3

    .line 318
    :goto_4
    invoke-interface {v3}, Ljava/util/Iterator;->hasNext()Z

    .line 319
    .line 320
    .line 321
    move-result v4

    .line 322
    if-eqz v4, :cond_7

    .line 323
    .line 324
    invoke-interface {v3}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 325
    .line 326
    .line 327
    move-result-object v4

    .line 328
    check-cast v4, Ljava/lang/String;

    .line 329
    .line 330
    iget-object v5, v2, Lsjk;->c:Lsjj;

    .line 331
    .line 332
    if-nez v5, :cond_6

    .line 333
    .line 334
    sget-object v5, Lsjj;->a:Lsjj;

    .line 335
    .line 336
    :cond_6
    iget v5, v5, Lsjj;->b:I

    .line 337
    .line 338
    invoke-static {v5}, Lsji;->a(I)Lsji;

    .line 339
    .line 340
    .line 341
    move-result-object v5

    .line 342
    invoke-virtual {v5}, Lsji;->ordinal()I

    .line 343
    .line 344
    .line 345
    move-result v6

    .line 346
    packed-switch v6, :pswitch_data_0

    .line 347
    .line 348
    .line 349
    sget-object v4, Lskc;->a:Lxhg;

    .line 350
    .line 351
    invoke-virtual {v4}, Lxgw;->c()Lxhu;

    .line 352
    .line 353
    .line 354
    move-result-object v4

    .line 355
    check-cast v4, Lxhd;

    .line 356
    .line 357
    const/16 v6, 0xb0

    .line 358
    .line 359
    const-string v7, "UserFeatureCacheRegisterHelper.java"

    .line 360
    .line 361
    const-string v8, "com/google/android/libraries/inputmethod/userfeaturecache/register/UserFeatureCacheRegisterHelper"

    .line 362
    .line 363
    const-string v9, "registerFeatureOneofCase"

    .line 364
    .line 365
    invoke-interface {v4, v8, v9, v6, v7}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 366
    .line 367
    .line 368
    move-result-object v4

    .line 369
    check-cast v4, Lxhd;

    .line 370
    .line 371
    invoke-virtual {v5}, Lsji;->ordinal()I

    .line 372
    .line 373
    .line 374
    move-result v5

    .line 375
    const-string v6, "Invalid feature: %d"

    .line 376
    .line 377
    invoke-interface {v4, v6, v5}, Lxhd;->u(Ljava/lang/String;I)V

    .line 378
    .line 379
    .line 380
    goto/16 :goto_5

    .line 381
    .line 382
    :pswitch_0
    sget-object v6, Lsjr;->a:Lsjr;

    .line 383
    .line 384
    invoke-virtual {p0, v5, v4, v6}, Lcom/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache;->g(Lsji;Ljava/lang/String;Laayi;)V

    .line 385
    .line 386
    .line 387
    goto/16 :goto_5

    .line 388
    .line 389
    :pswitch_1
    sget-object v6, Lsgz;->a:Lsgz;

    .line 390
    .line 391
    invoke-virtual {p0, v5, v4, v6}, Lcom/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache;->g(Lsji;Ljava/lang/String;Laayi;)V

    .line 392
    .line 393
    .line 394
    goto/16 :goto_5

    .line 395
    .line 396
    :pswitch_2
    sget-object v6, Lsic;->a:Lsic;

    .line 397
    .line 398
    invoke-virtual {p0, v5, v4, v6}, Lcom/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache;->g(Lsji;Ljava/lang/String;Laayi;)V

    .line 399
    .line 400
    .line 401
    goto/16 :goto_5

    .line 402
    .line 403
    :pswitch_3
    sget-object v6, Lsgx;->a:Lsgx;

    .line 404
    .line 405
    invoke-virtual {p0, v5, v4, v6}, Lcom/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache;->g(Lsji;Ljava/lang/String;Laayi;)V

    .line 406
    .line 407
    .line 408
    goto/16 :goto_5

    .line 409
    .line 410
    :pswitch_4
    sget-object v6, Lsjv;->a:Lsjv;

    .line 411
    .line 412
    invoke-virtual {p0, v5, v4, v6}, Lcom/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache;->g(Lsji;Ljava/lang/String;Laayi;)V

    .line 413
    .line 414
    .line 415
    goto/16 :goto_5

    .line 416
    .line 417
    :pswitch_5
    sget-object v6, Lshw;->a:Lshw;

    .line 418
    .line 419
    invoke-virtual {p0, v5, v4, v6}, Lcom/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache;->g(Lsji;Ljava/lang/String;Laayi;)V

    .line 420
    .line 421
    .line 422
    goto/16 :goto_5

    .line 423
    .line 424
    :pswitch_6
    sget-object v6, Lsgu;->a:Lsgu;

    .line 425
    .line 426
    invoke-virtual {p0, v5, v4, v6}, Lcom/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache;->g(Lsji;Ljava/lang/String;Laayi;)V

    .line 427
    .line 428
    .line 429
    goto/16 :goto_5

    .line 430
    .line 431
    :pswitch_7
    sget-object v6, Lsgv;->a:Lsgv;

    .line 432
    .line 433
    invoke-virtual {p0, v5, v4, v6}, Lcom/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache;->g(Lsji;Ljava/lang/String;Laayi;)V

    .line 434
    .line 435
    .line 436
    goto :goto_5

    .line 437
    :pswitch_8
    sget-object v6, Lsii;->a:Lsii;

    .line 438
    .line 439
    invoke-virtual {p0, v5, v4, v6}, Lcom/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache;->g(Lsji;Ljava/lang/String;Laayi;)V

    .line 440
    .line 441
    .line 442
    goto :goto_5

    .line 443
    :pswitch_9
    sget-object v6, Lsiw;->a:Lsiw;

    .line 444
    .line 445
    invoke-virtual {p0, v5, v4, v6}, Lcom/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache;->g(Lsji;Ljava/lang/String;Laayi;)V

    .line 446
    .line 447
    .line 448
    goto :goto_5

    .line 449
    :pswitch_a
    sget-object v6, Lshg;->a:Lshg;

    .line 450
    .line 451
    invoke-virtual {p0, v5, v4, v6}, Lcom/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache;->g(Lsji;Ljava/lang/String;Laayi;)V

    .line 452
    .line 453
    .line 454
    goto :goto_5

    .line 455
    :pswitch_b
    sget-object v6, Lshv;->a:Lshv;

    .line 456
    .line 457
    invoke-virtual {p0, v5, v4, v6}, Lcom/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache;->g(Lsji;Ljava/lang/String;Laayi;)V

    .line 458
    .line 459
    .line 460
    goto :goto_5

    .line 461
    :pswitch_c
    sget-object v6, Lsih;->a:Lsih;

    .line 462
    .line 463
    invoke-virtual {p0, v5, v4, v6}, Lcom/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache;->g(Lsji;Ljava/lang/String;Laayi;)V

    .line 464
    .line 465
    .line 466
    goto :goto_5

    .line 467
    :pswitch_d
    sget-object v6, Lsix;->a:Lsix;

    .line 468
    .line 469
    invoke-virtual {p0, v5, v4, v6}, Lcom/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache;->g(Lsji;Ljava/lang/String;Laayi;)V

    .line 470
    .line 471
    .line 472
    goto :goto_5

    .line 473
    :pswitch_e
    sget-object v6, Lshk;->a:Lshk;

    .line 474
    .line 475
    invoke-virtual {p0, v5, v4, v6}, Lcom/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache;->g(Lsji;Ljava/lang/String;Laayi;)V

    .line 476
    .line 477
    .line 478
    goto :goto_5

    .line 479
    :pswitch_f
    sget-object v6, Lzmf;->a:Lzmf;

    .line 480
    .line 481
    invoke-virtual {p0, v5, v4, v6}, Lcom/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache;->g(Lsji;Ljava/lang/String;Laayi;)V

    .line 482
    .line 483
    .line 484
    goto :goto_5

    .line 485
    :pswitch_10
    sget-object v6, Lsid;->a:Lsid;

    .line 486
    .line 487
    invoke-virtual {p0, v5, v4, v6}, Lcom/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache;->g(Lsji;Ljava/lang/String;Laayi;)V

    .line 488
    .line 489
    .line 490
    goto :goto_5

    .line 491
    :pswitch_11
    sget-object v6, Lsgt;->a:Lsgt;

    .line 492
    .line 493
    invoke-virtual {p0, v5, v4, v6}, Lcom/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache;->g(Lsji;Ljava/lang/String;Laayi;)V

    .line 494
    .line 495
    .line 496
    goto :goto_5

    .line 497
    :pswitch_12
    sget-object v6, Lshj;->a:Lshj;

    .line 498
    .line 499
    invoke-virtual {p0, v5, v4, v6}, Lcom/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache;->g(Lsji;Ljava/lang/String;Laayi;)V

    .line 500
    .line 501
    .line 502
    goto :goto_5

    .line 503
    :pswitch_13
    sget-object v6, Lsie;->a:Lsie;

    .line 504
    .line 505
    invoke-virtual {p0, v5, v4, v6}, Lcom/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache;->g(Lsji;Ljava/lang/String;Laayi;)V

    .line 506
    .line 507
    .line 508
    goto :goto_5

    .line 509
    :pswitch_14
    sget-object v6, Lsjb;->a:Lsjb;

    .line 510
    .line 511
    invoke-virtual {p0, v5, v4, v6}, Lcom/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache;->g(Lsji;Ljava/lang/String;Laayi;)V

    .line 512
    .line 513
    .line 514
    goto :goto_5

    .line 515
    :pswitch_15
    sget-object v6, Lsiv;->a:Lsiv;

    .line 516
    .line 517
    invoke-virtual {p0, v5, v4, v6}, Lcom/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache;->g(Lsji;Ljava/lang/String;Laayi;)V

    .line 518
    .line 519
    .line 520
    goto :goto_5

    .line 521
    :pswitch_16
    sget-object v6, Lsjr;->a:Lsjr;

    .line 522
    .line 523
    invoke-virtual {p0, v5, v4, v6}, Lcom/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache;->g(Lsji;Ljava/lang/String;Laayi;)V

    .line 524
    .line 525
    .line 526
    :goto_5
    goto/16 :goto_4

    .line 527
    .line 528
    :cond_7
    goto/16 :goto_3

    .line 529
    .line 530
    :cond_8
    return-object v1

    .line 531
    :pswitch_data_0
    .packed-switch 0x0
        :pswitch_16
        :pswitch_15
        :pswitch_14
        :pswitch_13
        :pswitch_12
        :pswitch_11
        :pswitch_10
        :pswitch_f
        :pswitch_e
        :pswitch_d
        :pswitch_c
        :pswitch_b
        :pswitch_a
        :pswitch_9
        :pswitch_8
        :pswitch_7
        :pswitch_6
        :pswitch_5
        :pswitch_4
        :pswitch_3
        :pswitch_2
        :pswitch_1
        :pswitch_0
    .end packed-switch
.end method

.method final c(Lsjq;)Lsjq;
    .locals 6

    .line 1
    invoke-static {p1}, Lcom/google/android/libraries/inputmethod/userfeaturecache/metrics/InputActionsUserFeatureProcessor;->e(Lsjq;)Lsjq;

    .line 2
    .line 3
    .line 4
    move-result-object p1

    .line 5
    const/4 v0, 0x0

    .line 6
    const/4 v1, 0x0

    .line 7
    :goto_0
    iget-object v2, p1, Lsjq;->b:Laaxu;

    .line 8
    .line 9
    invoke-interface {v2}, Laaxu;->size()I

    .line 10
    .line 11
    .line 12
    move-result v2

    .line 13
    if-ge v0, v2, :cond_3

    .line 14
    .line 15
    iget-object v2, p1, Lsjq;->b:Laaxu;

    .line 16
    .line 17
    invoke-interface {v2, v0}, Laaxu;->get(I)Ljava/lang/Object;

    .line 18
    .line 19
    .line 20
    move-result-object v2

    .line 21
    check-cast v2, Lsjp;

    .line 22
    .line 23
    iget v3, v2, Lsjp;->d:I

    .line 24
    .line 25
    invoke-static {v3}, Lnrp;->N(I)I

    .line 26
    .line 27
    .line 28
    move-result v3

    .line 29
    if-eqz v3, :cond_2

    .line 30
    .line 31
    const/4 v4, 0x3

    .line 32
    if-ne v3, v4, :cond_2

    .line 33
    .line 34
    iget-boolean v3, v2, Lsjp;->f:Z

    .line 35
    .line 36
    if-nez v3, :cond_2

    .line 37
    .line 38
    if-nez v1, :cond_0

    .line 39
    .line 40
    invoke-virtual {p1}, Laaxe;->q()Laawz;

    .line 41
    .line 42
    .line 43
    move-result-object v1

    .line 44
    :cond_0
    iget v3, v2, Lsjp;->b:I

    .line 45
    .line 46
    const/16 v4, 0xb

    .line 47
    .line 48
    if-ne v3, v4, :cond_1

    .line 49
    .line 50
    iget-object v3, v2, Lsjp;->c:Ljava/lang/Object;

    .line 51
    .line 52
    check-cast v3, Lsht;

    .line 53
    .line 54
    goto :goto_1

    .line 55
    :cond_1
    sget-object v3, Lsht;->a:Lsht;

    .line 56
    .line 57
    :goto_1
    invoke-direct {p0, v3}, Lcom/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache;->u(Lsht;)Lsht;

    .line 58
    .line 59
    .line 60
    move-result-object v3

    .line 61
    invoke-virtual {v2}, Laaxe;->q()Laawz;

    .line 62
    .line 63
    .line 64
    move-result-object v2

    .line 65
    invoke-virtual {v2}, Laawz;->O()V

    .line 66
    .line 67
    .line 68
    iget-object v5, v2, Laawz;->b:Laaxe;

    .line 69
    .line 70
    check-cast v5, Lsjp;

    .line 71
    .line 72
    invoke-static {v3}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 73
    .line 74
    .line 75
    iput-object v3, v5, Lsjp;->c:Ljava/lang/Object;

    .line 76
    .line 77
    iput v4, v5, Lsjp;->b:I

    .line 78
    .line 79
    invoke-virtual {v2}, Laawz;->J()Laaxe;

    .line 80
    .line 81
    .line 82
    move-result-object v2

    .line 83
    check-cast v2, Lsjp;

    .line 84
    .line 85
    invoke-virtual {v1, v0, v2}, Laawz;->aS(ILsjp;)V

    .line 86
    .line 87
    .line 88
    :cond_2
    add-int/lit8 v0, v0, 0x1

    .line 89
    .line 90
    goto :goto_0

    .line 91
    :cond_3
    if-eqz v1, :cond_4

    .line 92
    .line 93
    invoke-virtual {v1}, Laawz;->J()Laaxe;

    .line 94
    .line 95
    .line 96
    move-result-object p0

    .line 97
    move-object p1, p0

    .line 98
    check-cast p1, Lsjq;

    .line 99
    .line 100
    :cond_4
    return-object p1
.end method

.method public final close()V
    .locals 2

    .line 1
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache;->d:Ljava/lang/Object;

    .line 2
    .line 3
    monitor-enter v0

    .line 4
    :try_start_0
    iget-boolean v1, p0, Lcom/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache;->e:Z

    .line 5
    .line 6
    if-eqz v1, :cond_0

    .line 7
    .line 8
    monitor-exit v0

    .line 9
    goto :goto_0

    .line 10
    :cond_0
    const/4 v1, 0x1

    .line 11
    iput-boolean v1, p0, Lcom/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache;->e:Z

    .line 12
    .line 13
    invoke-direct {p0}, Lcom/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache;->x()V

    .line 14
    .line 15
    .line 16
    iget-object p0, p0, Lcom/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache;->c:Lnka;

    .line 17
    .line 18
    invoke-virtual {p0}, Lnka;->close()V

    .line 19
    .line 20
    .line 21
    monitor-exit v0

    .line 22
    :goto_0
    return-void

    .line 23
    :goto_1
    monitor-exit v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 24
    throw p0

    .line 25
    :catchall_0
    move-exception p0

    .line 26
    goto :goto_1
.end method

.method public final d(Lsji;Ljava/lang/Class;)Laayi;
    .locals 4

    .line 1
    invoke-static {p1, p2}, Lskc;->a(Lsji;Ljava/lang/Class;)Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    const/4 v1, 0x0

    .line 6
    if-eqz v0, :cond_1

    .line 7
    .line 8
    invoke-virtual {p0, p1, p2}, Lcom/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache;->s(Lsji;Ljava/lang/Class;)Lsij;

    .line 9
    .line 10
    .line 11
    move-result-object p0

    .line 12
    if-nez p0, :cond_0

    .line 13
    .line 14
    sget-object p0, Lcom/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache;->a:Lxhg;

    .line 15
    .line 16
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 17
    .line 18
    .line 19
    move-result-object p0

    .line 20
    check-cast p0, Lxhd;

    .line 21
    .line 22
    const/16 p2, 0x35e

    .line 23
    .line 24
    const-string v0, "UserFeatureCache.java"

    .line 25
    .line 26
    const-string v2, "com/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache"

    .line 27
    .line 28
    const-string v3, "getProto"

    .line 29
    .line 30
    invoke-interface {p0, v2, v3, p2, v0}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 31
    .line 32
    .line 33
    move-result-object p0

    .line 34
    check-cast p0, Lxhd;

    .line 35
    .line 36
    iget p1, p1, Lsji;->y:I

    .line 37
    .line 38
    add-int/lit8 p1, p1, -0x1

    .line 39
    .line 40
    const-string p2, "Feature not enabled should not called: %d"

    .line 41
    .line 42
    invoke-interface {p0, p2, p1}, Lxhd;->u(Ljava/lang/String;I)V

    .line 43
    .line 44
    .line 45
    goto :goto_0

    .line 46
    :cond_0
    invoke-virtual {p0}, Lsij;->a()Laayi;

    .line 47
    .line 48
    .line 49
    move-result-object v1

    .line 50
    :cond_1
    :goto_0
    return-object v1
.end method

.method public final dump(Landroid/util/Printer;Z)V
    .locals 17

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v1, p1

    .line 4
    .line 5
    iget-object v2, v0, Lcom/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache;->d:Ljava/lang/Object;

    .line 6
    .line 7
    monitor-enter v2

    .line 8
    :try_start_0
    iget-boolean v3, v0, Lcom/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache;->e:Z

    .line 9
    .line 10
    monitor-exit v2
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 11
    new-instance v2, Ljava/lang/StringBuilder;

    .line 12
    .line 13
    const-string v4, "closed: "

    .line 14
    .line 15
    invoke-direct {v2, v4}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 16
    .line 17
    .line 18
    invoke-virtual {v2, v3}, Ljava/lang/StringBuilder;->append(Z)Ljava/lang/StringBuilder;

    .line 19
    .line 20
    .line 21
    invoke-virtual {v2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 22
    .line 23
    .line 24
    move-result-object v2

    .line 25
    invoke-interface {v1, v2}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 26
    .line 27
    .line 28
    iget-object v2, v0, Lcom/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache;->c:Lnka;

    .line 29
    .line 30
    iget-object v2, v2, Lnka;->b:Lnjy;

    .line 31
    .line 32
    invoke-virtual {v2}, Lnjy;->b()J

    .line 33
    .line 34
    .line 35
    move-result-wide v2

    .line 36
    const-wide/16 v4, 0x0

    .line 37
    .line 38
    cmp-long v2, v2, v4

    .line 39
    .line 40
    const/4 v3, 0x0

    .line 41
    const/4 v4, 0x1

    .line 42
    if-eqz v2, :cond_0

    .line 43
    .line 44
    move v2, v4

    .line 45
    goto :goto_0

    .line 46
    :cond_0
    move v2, v3

    .line 47
    :goto_0
    new-instance v5, Ljava/lang/StringBuilder;

    .line 48
    .line 49
    const-string v6, "nativePointerActive: "

    .line 50
    .line 51
    invoke-direct {v5, v6}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 52
    .line 53
    .line 54
    invoke-virtual {v5, v2}, Ljava/lang/StringBuilder;->append(Z)Ljava/lang/StringBuilder;

    .line 55
    .line 56
    .line 57
    invoke-virtual {v5}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 58
    .line 59
    .line 60
    move-result-object v2

    .line 61
    invoke-interface {v1, v2}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 62
    .line 63
    .line 64
    iget-object v2, v0, Lcom/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache;->b:Lshi;

    .line 65
    .line 66
    if-eqz v2, :cond_1

    .line 67
    .line 68
    move v5, v4

    .line 69
    goto :goto_1

    .line 70
    :cond_1
    move v5, v3

    .line 71
    :goto_1
    new-instance v6, Ljava/lang/StringBuilder;

    .line 72
    .line 73
    const-string v7, "featureIdHelperInitialized: "

    .line 74
    .line 75
    invoke-direct {v6, v7}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 76
    .line 77
    .line 78
    invoke-virtual {v6, v5}, Ljava/lang/StringBuilder;->append(Z)Ljava/lang/StringBuilder;

    .line 79
    .line 80
    .line 81
    invoke-virtual {v6}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 82
    .line 83
    .line 84
    move-result-object v5

    .line 85
    invoke-interface {v1, v5}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 86
    .line 87
    .line 88
    iget-object v5, v0, Lcom/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache;->l:Ljava/lang/String;

    .line 89
    .line 90
    invoke-static {v5}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 91
    .line 92
    .line 93
    move-result-object v5

    .line 94
    const-string v6, "activeConfigMode: "

    .line 95
    .line 96
    invoke-virtual {v6, v5}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 97
    .line 98
    .line 99
    move-result-object v5

    .line 100
    invoke-interface {v1, v5}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 101
    .line 102
    .line 103
    iget-object v0, v0, Lcom/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache;->h:Lj$/util/concurrent/ConcurrentHashMap;

    .line 104
    .line 105
    new-instance v5, Ljava/util/ArrayList;

    .line 106
    .line 107
    invoke-virtual {v0}, Lj$/util/concurrent/ConcurrentHashMap;->keySet()Ljava/util/Set;

    .line 108
    .line 109
    .line 110
    move-result-object v6

    .line 111
    invoke-direct {v5, v6}, Ljava/util/ArrayList;-><init>(Ljava/util/Collection;)V

    .line 112
    .line 113
    .line 114
    invoke-static {v5}, Ljava/util/Collections;->sort(Ljava/util/List;)V

    .line 115
    .line 116
    .line 117
    invoke-interface {v5}, Ljava/util/List;->size()I

    .line 118
    .line 119
    .line 120
    move-result v6

    .line 121
    new-instance v7, Ljava/lang/StringBuilder;

    .line 122
    .line 123
    const-string v8, "protoStores size: "

    .line 124
    .line 125
    invoke-direct {v7, v8}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 126
    .line 127
    .line 128
    invoke-virtual {v7, v6}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 129
    .line 130
    .line 131
    invoke-virtual {v7}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 132
    .line 133
    .line 134
    move-result-object v6

    .line 135
    invoke-interface {v1, v6}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 136
    .line 137
    .line 138
    invoke-interface {v5}, Ljava/util/List;->size()I

    .line 139
    .line 140
    .line 141
    move-result v6

    .line 142
    move v7, v3

    .line 143
    :goto_2
    if-ge v7, v6, :cond_6

    .line 144
    .line 145
    invoke-interface {v5, v7}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 146
    .line 147
    .line 148
    move-result-object v8

    .line 149
    check-cast v8, Ljava/lang/Long;

    .line 150
    .line 151
    invoke-virtual {v0, v8}, Lj$/util/concurrent/ConcurrentHashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 152
    .line 153
    .line 154
    move-result-object v9

    .line 155
    check-cast v9, Lsij;

    .line 156
    .line 157
    if-eqz v9, :cond_5

    .line 158
    .line 159
    invoke-virtual {v9}, Lsij;->a()Laayi;

    .line 160
    .line 161
    .line 162
    move-result-object v9

    .line 163
    if-eqz v2, :cond_2

    .line 164
    .line 165
    invoke-virtual {v8}, Ljava/lang/Long;->longValue()J

    .line 166
    .line 167
    .line 168
    move-result-wide v10

    .line 169
    invoke-virtual {v2, v10, v11}, Lshi;->c(J)Lshh;

    .line 170
    .line 171
    .line 172
    move-result-object v10

    .line 173
    iget v10, v10, Lshh;->a:I

    .line 174
    .line 175
    move-object v11, v2

    .line 176
    goto :goto_3

    .line 177
    :cond_2
    invoke-virtual {v8}, Ljava/lang/Long;->longValue()J

    .line 178
    .line 179
    .line 180
    move-result-wide v10

    .line 181
    const-wide v12, 0xffffffffL

    .line 182
    .line 183
    .line 184
    .line 185
    .line 186
    and-long/2addr v10, v12

    .line 187
    long-to-int v10, v10

    .line 188
    const/4 v11, 0x0

    .line 189
    :goto_3
    if-eqz v11, :cond_3

    .line 190
    .line 191
    invoke-virtual {v8}, Ljava/lang/Long;->longValue()J

    .line 192
    .line 193
    .line 194
    move-result-wide v12

    .line 195
    invoke-virtual {v11, v12, v13}, Lshi;->c(J)Lshh;

    .line 196
    .line 197
    .line 198
    move-result-object v11

    .line 199
    iget-object v11, v11, Lshh;->b:Ljava/lang/String;

    .line 200
    .line 201
    goto :goto_4

    .line 202
    :cond_3
    const-string v11, ""

    .line 203
    .line 204
    :goto_4
    add-int/lit8 v12, v10, 0x1

    .line 205
    .line 206
    invoke-static {v12}, Lsji;->a(I)Lsji;

    .line 207
    .line 208
    .line 209
    move-result-object v12

    .line 210
    sget-object v13, Ljava/util/Locale;->US:Ljava/util/Locale;

    .line 211
    .line 212
    invoke-static {v10}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 213
    .line 214
    .line 215
    move-result-object v10

    .line 216
    if-eqz v12, :cond_4

    .line 217
    .line 218
    invoke-virtual {v12}, Lsji;->name()Ljava/lang/String;

    .line 219
    .line 220
    .line 221
    move-result-object v12

    .line 222
    goto :goto_5

    .line 223
    :cond_4
    const-string v12, "UNKNOWN"

    .line 224
    .line 225
    :goto_5
    invoke-virtual {v9}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 226
    .line 227
    .line 228
    move-result-object v14

    .line 229
    invoke-virtual {v14}, Ljava/lang/Class;->getSimpleName()Ljava/lang/String;

    .line 230
    .line 231
    .line 232
    move-result-object v14

    .line 233
    const/4 v15, 0x6

    .line 234
    new-array v15, v15, [Ljava/lang/Object;

    .line 235
    .line 236
    const/16 v16, 0x4

    .line 237
    .line 238
    aput-object v14, v15, v16

    .line 239
    .line 240
    invoke-interface {v9}, Laayi;->m()I

    .line 241
    .line 242
    .line 243
    move-result v9

    .line 244
    invoke-static {v9}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 245
    .line 246
    .line 247
    move-result-object v9

    .line 248
    aput-object v8, v15, v3

    .line 249
    .line 250
    aput-object v10, v15, v4

    .line 251
    .line 252
    const/4 v8, 0x2

    .line 253
    aput-object v12, v15, v8

    .line 254
    .line 255
    const/4 v8, 0x3

    .line 256
    aput-object v11, v15, v8

    .line 257
    .line 258
    const/4 v8, 0x5

    .line 259
    aput-object v9, v15, v8

    .line 260
    .line 261
    const-string v8, "  featureId=%d, protoId=%d, feature=%s, namespace=\"%s\", protoClass=%s, serializedBytes=%d"

    .line 262
    .line 263
    invoke-static {v13, v8, v15}, Ljava/lang/String;->format(Ljava/util/Locale;Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 264
    .line 265
    .line 266
    move-result-object v8

    .line 267
    invoke-interface {v1, v8}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 268
    .line 269
    .line 270
    :cond_5
    add-int/lit8 v7, v7, 0x1

    .line 271
    .line 272
    goto/16 :goto_2

    .line 273
    .line 274
    :cond_6
    return-void

    .line 275
    :goto_6
    :try_start_1
    monitor-exit v2
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 276
    throw v0

    .line 277
    :catchall_0
    move-exception v0

    .line 278
    goto :goto_6
.end method

.method public final synthetic dump(Loby;Landroid/util/Printer;Z)V
    .locals 0

    const/4 p1, 0x0

    .line 279
    invoke-interface {p0, p2, p1}, Lobz;->dump(Landroid/util/Printer;Z)V

    return-void
.end method

.method public final e()Laayi;
    .locals 10

    .line 1
    sget-object v0, Lsjn;->d:Lona;

    .line 2
    .line 3
    invoke-virtual {v0}, Lona;->l()Laayi;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, Lsjq;

    .line 8
    .line 9
    iget-object v1, v0, Lsjq;->b:Laaxu;

    .line 10
    .line 11
    invoke-interface {v1}, Laaxu;->size()I

    .line 12
    .line 13
    .line 14
    move-result v1

    .line 15
    const/4 v2, 0x0

    .line 16
    if-lez v1, :cond_f

    .line 17
    .line 18
    iget-object v1, p0, Lcom/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache;->f:Landroid/content/Context;

    .line 19
    .line 20
    invoke-virtual {p0, v0}, Lcom/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache;->c(Lsjq;)Lsjq;

    .line 21
    .line 22
    .line 23
    move-result-object p0

    .line 24
    invoke-static {v1, p0}, Lcom/google/android/libraries/inputmethod/userfeaturecache/metrics/InputActionsUserFeatureProcessor;->d(Landroid/content/Context;Lsjq;)Lsjq;

    .line 25
    .line 26
    .line 27
    move-result-object p0

    .line 28
    sget-object v0, Lshn;->a:Lshn;

    .line 29
    .line 30
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 31
    .line 32
    .line 33
    move-result-object v0

    .line 34
    iget-object p0, p0, Lsjq;->b:Laaxu;

    .line 35
    .line 36
    invoke-interface {p0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 37
    .line 38
    .line 39
    move-result-object p0

    .line 40
    :goto_0
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 41
    .line 42
    .line 43
    move-result v1

    .line 44
    if-eqz v1, :cond_e

    .line 45
    .line 46
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 47
    .line 48
    .line 49
    move-result-object v1

    .line 50
    check-cast v1, Lsjp;

    .line 51
    .line 52
    iget-boolean v3, v1, Lsjp;->f:Z

    .line 53
    .line 54
    if-nez v3, :cond_d

    .line 55
    .line 56
    iget v3, v1, Lsjp;->d:I

    .line 57
    .line 58
    invoke-static {v3}, Lnrp;->N(I)I

    .line 59
    .line 60
    .line 61
    move-result v4

    .line 62
    const/4 v5, 0x1

    .line 63
    if-nez v4, :cond_0

    .line 64
    .line 65
    move v4, v5

    .line 66
    :cond_0
    const/16 v6, 0xe

    .line 67
    .line 68
    if-eq v4, v6, :cond_d

    .line 69
    .line 70
    invoke-static {v3}, Lnrp;->N(I)I

    .line 71
    .line 72
    .line 73
    move-result v4

    .line 74
    if-nez v4, :cond_1

    .line 75
    .line 76
    move v4, v5

    .line 77
    :cond_1
    add-int/lit8 v4, v4, -0x2

    .line 78
    .line 79
    packed-switch v4, :pswitch_data_0

    .line 80
    .line 81
    .line 82
    move-object v4, v2

    .line 83
    goto :goto_1

    .line 84
    :pswitch_0
    const-string v4, "EditStatsProcessor"

    .line 85
    .line 86
    goto :goto_1

    .line 87
    :pswitch_1
    const-string v4, "MuseStatsProcessor"

    .line 88
    .line 89
    goto :goto_1

    .line 90
    :pswitch_2
    const-string v4, "LocalExpProcessor"

    .line 91
    .line 92
    goto :goto_1

    .line 93
    :pswitch_3
    const-string v4, "PatternsProcessor"

    .line 94
    .line 95
    goto :goto_1

    .line 96
    :pswitch_4
    const-string v4, "TopicsProcessor"

    .line 97
    .line 98
    goto :goto_1

    .line 99
    :pswitch_5
    const-string v4, "ACTThresholdProcessor"

    .line 100
    .line 101
    goto :goto_1

    .line 102
    :pswitch_6
    const-string v4, "LiteralStartPenaltyProcessor"

    .line 103
    .line 104
    goto :goto_1

    .line 105
    :pswitch_7
    const-string v4, "TypoStatsProcessor"

    .line 106
    .line 107
    goto :goto_1

    .line 108
    :pswitch_8
    const-string v4, "AutoCorrectionStatsProcessor"

    .line 109
    .line 110
    goto :goto_1

    .line 111
    :pswitch_9
    const-string v4, "KcThresholdProcessor"

    .line 112
    .line 113
    goto :goto_1

    .line 114
    :pswitch_a
    const-string v4, "SpatialStatsProcessor"

    .line 115
    .line 116
    :goto_1
    if-eqz v4, :cond_d

    .line 117
    .line 118
    invoke-static {v3}, Lnrp;->N(I)I

    .line 119
    .line 120
    .line 121
    move-result v3

    .line 122
    if-nez v3, :cond_2

    .line 123
    .line 124
    move v3, v5

    .line 125
    :cond_2
    add-int/lit8 v3, v3, -0x2

    .line 126
    .line 127
    const/4 v7, -0x1

    .line 128
    packed-switch v3, :pswitch_data_1

    .line 129
    .line 130
    .line 131
    goto :goto_4

    .line 132
    :pswitch_b
    sget-object v3, Lsji;->m:Lsji;

    .line 133
    .line 134
    goto :goto_2

    .line 135
    :pswitch_c
    sget-object v3, Lsji;->u:Lsji;

    .line 136
    .line 137
    goto :goto_2

    .line 138
    :pswitch_d
    sget-object v3, Lsji;->r:Lsji;

    .line 139
    .line 140
    goto :goto_2

    .line 141
    :pswitch_e
    sget-object v3, Lsji;->k:Lsji;

    .line 142
    .line 143
    goto :goto_2

    .line 144
    :pswitch_f
    sget-object v3, Lsji;->j:Lsji;

    .line 145
    .line 146
    goto :goto_2

    .line 147
    :pswitch_10
    sget-object v3, Lsji;->g:Lsji;

    .line 148
    .line 149
    goto :goto_2

    .line 150
    :pswitch_11
    iget-object v3, v1, Lsjp;->e:Laaxu;

    .line 151
    .line 152
    invoke-interface {v3}, Laaxu;->size()I

    .line 153
    .line 154
    .line 155
    move-result v3

    .line 156
    if-lez v3, :cond_3

    .line 157
    .line 158
    iget-object v3, v1, Lsjp;->e:Laaxu;

    .line 159
    .line 160
    const/4 v8, 0x0

    .line 161
    invoke-interface {v3, v8}, Laaxu;->get(I)Ljava/lang/Object;

    .line 162
    .line 163
    .line 164
    move-result-object v3

    .line 165
    check-cast v3, Lsjj;

    .line 166
    .line 167
    iget v3, v3, Lsjj;->b:I

    .line 168
    .line 169
    invoke-static {v3}, Lsji;->a(I)Lsji;

    .line 170
    .line 171
    .line 172
    move-result-object v3

    .line 173
    goto :goto_2

    .line 174
    :pswitch_12
    sget-object v3, Lsji;->c:Lsji;

    .line 175
    .line 176
    goto :goto_2

    .line 177
    :pswitch_13
    sget-object v3, Lsji;->f:Lsji;

    .line 178
    .line 179
    goto :goto_2

    .line 180
    :pswitch_14
    sget-object v3, Lsji;->d:Lsji;

    .line 181
    .line 182
    :goto_2
    iget v3, v3, Lsji;->y:I

    .line 183
    .line 184
    goto :goto_3

    .line 185
    :pswitch_15
    sget-object v3, Lsji;->b:Lsji;

    .line 186
    .line 187
    iget v3, v3, Lsji;->y:I

    .line 188
    .line 189
    :goto_3
    add-int/2addr v7, v3

    .line 190
    :cond_3
    :goto_4
    if-ltz v7, :cond_d

    .line 191
    .line 192
    sget-object v3, Lshl;->a:Lshl;

    .line 193
    .line 194
    invoke-virtual {v3}, Laaxe;->n()Laawz;

    .line 195
    .line 196
    .line 197
    move-result-object v3

    .line 198
    invoke-virtual {v3}, Laawz;->O()V

    .line 199
    .line 200
    .line 201
    iget-object v8, v3, Laawz;->b:Laaxe;

    .line 202
    .line 203
    check-cast v8, Lshl;

    .line 204
    .line 205
    invoke-static {v4}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 206
    .line 207
    .line 208
    iget v9, v8, Lshl;->b:I

    .line 209
    .line 210
    or-int/2addr v9, v5

    .line 211
    iput v9, v8, Lshl;->b:I

    .line 212
    .line 213
    iput-object v4, v8, Lshl;->e:Ljava/lang/String;

    .line 214
    .line 215
    invoke-virtual {v3}, Laawz;->O()V

    .line 216
    .line 217
    .line 218
    iget-object v4, v3, Laawz;->b:Laaxe;

    .line 219
    .line 220
    check-cast v4, Lshl;

    .line 221
    .line 222
    iget v5, v4, Lshl;->b:I

    .line 223
    .line 224
    or-int/lit8 v5, v5, 0x2

    .line 225
    .line 226
    iput v5, v4, Lshl;->b:I

    .line 227
    .line 228
    iput v7, v4, Lshl;->f:I

    .line 229
    .line 230
    iget-object v4, v1, Lsjp;->g:Laaxu;

    .line 231
    .line 232
    invoke-virtual {v3}, Laawz;->O()V

    .line 233
    .line 234
    .line 235
    iget-object v5, v3, Laawz;->b:Laaxe;

    .line 236
    .line 237
    check-cast v5, Lshl;

    .line 238
    .line 239
    invoke-virtual {v5}, Lshl;->b()V

    .line 240
    .line 241
    .line 242
    iget-object v5, v5, Lshl;->g:Laaxu;

    .line 243
    .line 244
    invoke-static {v4, v5}, Laavo;->C(Ljava/lang/Iterable;Ljava/util/List;)V

    .line 245
    .line 246
    .line 247
    iget v4, v1, Lsjp;->b:I

    .line 248
    .line 249
    invoke-static {v4}, Lnrp;->L(I)I

    .line 250
    .line 251
    .line 252
    move-result v5

    .line 253
    add-int/lit8 v7, v5, -0x1

    .line 254
    .line 255
    if-eqz v5, :cond_c

    .line 256
    .line 257
    const/16 v5, 0xd

    .line 258
    .line 259
    const/16 v8, 0xc

    .line 260
    .line 261
    const/16 v9, 0xa

    .line 262
    .line 263
    packed-switch v7, :pswitch_data_2

    .line 264
    .line 265
    .line 266
    goto/16 :goto_d

    .line 267
    .line 268
    :pswitch_16
    const/16 v6, 0x11

    .line 269
    .line 270
    if-ne v4, v6, :cond_4

    .line 271
    .line 272
    iget-object v1, v1, Lsjp;->c:Ljava/lang/Object;

    .line 273
    .line 274
    check-cast v1, Lshr;

    .line 275
    .line 276
    goto :goto_5

    .line 277
    :cond_4
    sget-object v1, Lshr;->a:Lshr;

    .line 278
    .line 279
    :goto_5
    invoke-virtual {v3}, Laawz;->O()V

    .line 280
    .line 281
    .line 282
    iget-object v4, v3, Laawz;->b:Laaxe;

    .line 283
    .line 284
    check-cast v4, Lshl;

    .line 285
    .line 286
    invoke-static {v1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 287
    .line 288
    .line 289
    iput-object v1, v4, Lshl;->d:Ljava/lang/Object;

    .line 290
    .line 291
    iput v5, v4, Lshl;->c:I

    .line 292
    .line 293
    goto/16 :goto_d

    .line 294
    .line 295
    :pswitch_17
    const/16 v5, 0x10

    .line 296
    .line 297
    if-ne v4, v5, :cond_5

    .line 298
    .line 299
    iget-object v1, v1, Lsjp;->c:Ljava/lang/Object;

    .line 300
    .line 301
    check-cast v1, Lshq;

    .line 302
    .line 303
    goto :goto_6

    .line 304
    :cond_5
    sget-object v1, Lshq;->a:Lshq;

    .line 305
    .line 306
    :goto_6
    invoke-virtual {v3}, Laawz;->O()V

    .line 307
    .line 308
    .line 309
    iget-object v4, v3, Laawz;->b:Laaxe;

    .line 310
    .line 311
    check-cast v4, Lshl;

    .line 312
    .line 313
    invoke-static {v1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 314
    .line 315
    .line 316
    iput-object v1, v4, Lshl;->d:Ljava/lang/Object;

    .line 317
    .line 318
    iput v8, v4, Lshl;->c:I

    .line 319
    .line 320
    goto/16 :goto_d

    .line 321
    .line 322
    :pswitch_18
    const/16 v5, 0xf

    .line 323
    .line 324
    if-ne v4, v5, :cond_6

    .line 325
    .line 326
    iget-object v1, v1, Lsjp;->c:Ljava/lang/Object;

    .line 327
    .line 328
    check-cast v1, Lshs;

    .line 329
    .line 330
    goto :goto_7

    .line 331
    :cond_6
    sget-object v1, Lshs;->a:Lshs;

    .line 332
    .line 333
    :goto_7
    invoke-virtual {v3}, Laawz;->O()V

    .line 334
    .line 335
    .line 336
    iget-object v4, v3, Laawz;->b:Laaxe;

    .line 337
    .line 338
    check-cast v4, Lshl;

    .line 339
    .line 340
    invoke-static {v1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 341
    .line 342
    .line 343
    iput-object v1, v4, Lshl;->d:Ljava/lang/Object;

    .line 344
    .line 345
    iput v9, v4, Lshl;->c:I

    .line 346
    .line 347
    goto/16 :goto_d

    .line 348
    .line 349
    :pswitch_19
    if-ne v4, v6, :cond_7

    .line 350
    .line 351
    iget-object v1, v1, Lsjp;->c:Ljava/lang/Object;

    .line 352
    .line 353
    check-cast v1, Lshu;

    .line 354
    .line 355
    goto :goto_8

    .line 356
    :cond_7
    sget-object v1, Lshu;->a:Lshu;

    .line 357
    .line 358
    :goto_8
    invoke-virtual {v3}, Laawz;->O()V

    .line 359
    .line 360
    .line 361
    iget-object v4, v3, Laawz;->b:Laaxe;

    .line 362
    .line 363
    check-cast v4, Lshl;

    .line 364
    .line 365
    invoke-static {v1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 366
    .line 367
    .line 368
    iput-object v1, v4, Lshl;->d:Ljava/lang/Object;

    .line 369
    .line 370
    const/16 v1, 0x9

    .line 371
    .line 372
    iput v1, v4, Lshl;->c:I

    .line 373
    .line 374
    goto :goto_d

    .line 375
    :pswitch_1a
    if-ne v4, v5, :cond_8

    .line 376
    .line 377
    iget-object v1, v1, Lsjp;->c:Ljava/lang/Object;

    .line 378
    .line 379
    check-cast v1, Lqsn;

    .line 380
    .line 381
    goto :goto_9

    .line 382
    :cond_8
    sget-object v1, Lqsn;->a:Lqsn;

    .line 383
    .line 384
    :goto_9
    invoke-virtual {v3}, Laawz;->O()V

    .line 385
    .line 386
    .line 387
    iget-object v4, v3, Laawz;->b:Laaxe;

    .line 388
    .line 389
    check-cast v4, Lshl;

    .line 390
    .line 391
    invoke-static {v1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 392
    .line 393
    .line 394
    iput-object v1, v4, Lshl;->d:Ljava/lang/Object;

    .line 395
    .line 396
    const/16 v1, 0x8

    .line 397
    .line 398
    iput v1, v4, Lshl;->c:I

    .line 399
    .line 400
    goto :goto_d

    .line 401
    :pswitch_1b
    if-ne v4, v8, :cond_9

    .line 402
    .line 403
    iget-object v1, v1, Lsjp;->c:Ljava/lang/Object;

    .line 404
    .line 405
    check-cast v1, Lshp;

    .line 406
    .line 407
    goto :goto_a

    .line 408
    :cond_9
    sget-object v1, Lshp;->a:Lshp;

    .line 409
    .line 410
    :goto_a
    invoke-virtual {v3}, Laawz;->O()V

    .line 411
    .line 412
    .line 413
    iget-object v4, v3, Laawz;->b:Laaxe;

    .line 414
    .line 415
    check-cast v4, Lshl;

    .line 416
    .line 417
    invoke-static {v1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 418
    .line 419
    .line 420
    iput-object v1, v4, Lshl;->d:Ljava/lang/Object;

    .line 421
    .line 422
    const/4 v1, 0x7

    .line 423
    iput v1, v4, Lshl;->c:I

    .line 424
    .line 425
    goto :goto_d

    .line 426
    :pswitch_1c
    const/16 v5, 0xb

    .line 427
    .line 428
    if-ne v4, v5, :cond_a

    .line 429
    .line 430
    iget-object v1, v1, Lsjp;->c:Ljava/lang/Object;

    .line 431
    .line 432
    check-cast v1, Lsht;

    .line 433
    .line 434
    goto :goto_b

    .line 435
    :cond_a
    sget-object v1, Lsht;->a:Lsht;

    .line 436
    .line 437
    :goto_b
    invoke-virtual {v3}, Laawz;->O()V

    .line 438
    .line 439
    .line 440
    iget-object v4, v3, Laawz;->b:Laaxe;

    .line 441
    .line 442
    check-cast v4, Lshl;

    .line 443
    .line 444
    invoke-static {v1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 445
    .line 446
    .line 447
    iput-object v1, v4, Lshl;->d:Ljava/lang/Object;

    .line 448
    .line 449
    const/4 v1, 0x6

    .line 450
    iput v1, v4, Lshl;->c:I

    .line 451
    .line 452
    goto :goto_d

    .line 453
    :pswitch_1d
    if-ne v4, v9, :cond_b

    .line 454
    .line 455
    iget-object v1, v1, Lsjp;->c:Ljava/lang/Object;

    .line 456
    .line 457
    check-cast v1, Lsho;

    .line 458
    .line 459
    goto :goto_c

    .line 460
    :cond_b
    sget-object v1, Lsho;->a:Lsho;

    .line 461
    .line 462
    :goto_c
    invoke-virtual {v3}, Laawz;->O()V

    .line 463
    .line 464
    .line 465
    iget-object v4, v3, Laawz;->b:Laaxe;

    .line 466
    .line 467
    check-cast v4, Lshl;

    .line 468
    .line 469
    invoke-static {v1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 470
    .line 471
    .line 472
    iput-object v1, v4, Lshl;->d:Ljava/lang/Object;

    .line 473
    .line 474
    const/4 v1, 0x5

    .line 475
    iput v1, v4, Lshl;->c:I

    .line 476
    .line 477
    :goto_d
    invoke-virtual {v3}, Laawz;->J()Laaxe;

    .line 478
    .line 479
    .line 480
    move-result-object v1

    .line 481
    check-cast v1, Lshl;

    .line 482
    .line 483
    invoke-virtual {v0, v1}, Laawz;->aM(Lshl;)V

    .line 484
    .line 485
    .line 486
    goto :goto_e

    .line 487
    :cond_c
    throw v2

    .line 488
    :cond_d
    :goto_e
    goto/16 :goto_0

    .line 489
    .line 490
    :cond_e
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 491
    .line 492
    .line 493
    move-result-object p0

    .line 494
    move-object v2, p0

    .line 495
    check-cast v2, Lshn;

    .line 496
    .line 497
    goto :goto_f

    .line 498
    :cond_f
    sget-object v0, Lska;->d:Lomh;

    .line 499
    .line 500
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 501
    .line 502
    .line 503
    move-result-object v0

    .line 504
    check-cast v0, Ljava/lang/Boolean;

    .line 505
    .line 506
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 507
    .line 508
    .line 509
    move-result v0

    .line 510
    if-eqz v0, :cond_10

    .line 511
    .line 512
    sget-object p0, Lska;->c:Lona;

    .line 513
    .line 514
    invoke-virtual {p0}, Lona;->l()Laayi;

    .line 515
    .line 516
    .line 517
    move-result-object v2

    .line 518
    goto :goto_f

    .line 519
    :cond_10
    :try_start_0
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache;->o()[B

    .line 520
    .line 521
    .line 522
    move-result-object v0

    .line 523
    invoke-static {}, Laawt;->a()Laawt;

    .line 524
    .line 525
    .line 526
    move-result-object v1

    .line 527
    sget-object v3, Lshm;->a:Lshm;

    .line 528
    .line 529
    invoke-static {v3, v0, v1}, Laaxe;->x(Laaxe;[BLaawt;)Laaxe;

    .line 530
    .line 531
    .line 532
    move-result-object v0

    .line 533
    check-cast v0, Lshm;

    .line 534
    .line 535
    sget-object v1, Lska;->a:Lona;

    .line 536
    .line 537
    invoke-virtual {v1}, Lona;->l()Laayi;

    .line 538
    .line 539
    .line 540
    move-result-object v1

    .line 541
    check-cast v1, Labaq;

    .line 542
    .line 543
    iget-object v1, v1, Labaq;->b:Laaxu;

    .line 544
    .line 545
    iget-object p0, p0, Lcom/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache;->f:Landroid/content/Context;

    .line 546
    .line 547
    invoke-static {p0, v0, v1}, Lcom/google/android/libraries/inputmethod/userfeaturecache/metrics/InputActionsUserFeatureProcessor;->c(Landroid/content/Context;Lshm;Ljava/util/List;)Lshn;

    .line 548
    .line 549
    .line 550
    move-result-object v2
    :try_end_0
    .catch Laaya; {:try_start_0 .. :try_end_0} :catch_0

    .line 551
    goto :goto_f

    .line 552
    :catch_0
    move-exception v0

    .line 553
    move-object p0, v0

    .line 554
    move-object v9, p0

    .line 555
    sget-object p0, Lcom/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache;->a:Lxhg;

    .line 556
    .line 557
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 558
    .line 559
    .line 560
    move-result-object v3

    .line 561
    const/16 v7, 0x43b

    .line 562
    .line 563
    const-string v8, "UserFeatureCache.java"

    .line 564
    .line 565
    const-string v4, "Failed to parse V1 params for conversion"

    .line 566
    .line 567
    const-string v5, "com/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache"

    .line 568
    .line 569
    const-string v6, "getUfcProcessorParams"

    .line 570
    .line 571
    invoke-static/range {v3 .. v9}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 572
    .line 573
    .line 574
    :goto_f
    return-object v2

    .line 575
    :pswitch_data_0
    .packed-switch 0x1
        :pswitch_a
        :pswitch_9
        :pswitch_8
        :pswitch_7
        :pswitch_6
        :pswitch_5
        :pswitch_4
        :pswitch_3
        :pswitch_2
        :pswitch_1
        :pswitch_0
    .end packed-switch

    .line 576
    .line 577
    .line 578
    .line 579
    .line 580
    .line 581
    .line 582
    .line 583
    .line 584
    .line 585
    .line 586
    .line 587
    .line 588
    .line 589
    .line 590
    .line 591
    .line 592
    .line 593
    .line 594
    .line 595
    .line 596
    .line 597
    .line 598
    .line 599
    .line 600
    .line 601
    :pswitch_data_1
    .packed-switch 0x1
        :pswitch_15
        :pswitch_14
        :pswitch_13
        :pswitch_12
        :pswitch_11
        :pswitch_10
        :pswitch_f
        :pswitch_e
        :pswitch_d
        :pswitch_c
        :pswitch_b
    .end packed-switch

    .line 602
    .line 603
    .line 604
    .line 605
    .line 606
    .line 607
    .line 608
    .line 609
    .line 610
    .line 611
    .line 612
    .line 613
    .line 614
    .line 615
    .line 616
    .line 617
    .line 618
    .line 619
    .line 620
    .line 621
    .line 622
    .line 623
    .line 624
    .line 625
    .line 626
    .line 627
    :pswitch_data_2
    .packed-switch 0x0
        :pswitch_1d
        :pswitch_1c
        :pswitch_1b
        :pswitch_1a
        :pswitch_19
        :pswitch_18
        :pswitch_17
        :pswitch_16
    .end packed-switch
.end method

.method public final g(Lsji;Ljava/lang/String;Laayi;)V
    .locals 7

    .line 1
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache;->b:Lshi;

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    sget-object p0, Lcom/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache;->a:Lxhg;

    .line 6
    .line 7
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    check-cast p0, Lxhd;

    .line 12
    .line 13
    const-string p1, "com/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache"

    .line 14
    .line 15
    const-string p2, "addProtoDataStore"

    .line 16
    .line 17
    const/16 p3, 0x135

    .line 18
    .line 19
    const-string v0, "UserFeatureCache.java"

    .line 20
    .line 21
    invoke-interface {p0, p1, p2, p3, v0}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 22
    .line 23
    .line 24
    move-result-object p0

    .line 25
    check-cast p0, Lxhd;

    .line 26
    .line 27
    const-string p1, "featureIdHelper is not initialized."

    .line 28
    .line 29
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 30
    .line 31
    .line 32
    goto :goto_1

    .line 33
    :cond_0
    invoke-virtual {v0, p1, p2}, Lshi;->b(Lsji;Ljava/lang/String;)J

    .line 34
    .line 35
    .line 36
    move-result-wide p1

    .line 37
    iget-object v1, p0, Lcom/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache;->h:Lj$/util/concurrent/ConcurrentHashMap;

    .line 38
    .line 39
    monitor-enter v1

    .line 40
    :try_start_0
    invoke-static {p1, p2}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 41
    .line 42
    .line 43
    move-result-object v2

    .line 44
    invoke-virtual {v1, v2}, Lj$/util/concurrent/ConcurrentHashMap;->containsKey(Ljava/lang/Object;)Z

    .line 45
    .line 46
    .line 47
    move-result v3

    .line 48
    if-eqz v3, :cond_1

    .line 49
    .line 50
    monitor-exit v1

    .line 51
    goto :goto_1

    .line 52
    :cond_1
    invoke-virtual {v0, p1, p2}, Lshi;->c(J)Lshh;

    .line 53
    .line 54
    .line 55
    move-result-object p1

    .line 56
    iget-object p2, p1, Lshh;->b:Ljava/lang/String;

    .line 57
    .line 58
    const-string v0, ""

    .line 59
    .line 60
    invoke-virtual {p2, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 61
    .line 62
    .line 63
    move-result v0

    .line 64
    const/4 v3, 0x0

    .line 65
    const/4 v4, 0x1

    .line 66
    if-eqz v0, :cond_2

    .line 67
    .line 68
    sget-object p2, Ljava/util/Locale;->ENGLISH:Ljava/util/Locale;

    .line 69
    .line 70
    const-string v0, "%d"

    .line 71
    .line 72
    iget p1, p1, Lshh;->a:I

    .line 73
    .line 74
    invoke-static {p1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 75
    .line 76
    .line 77
    move-result-object p1

    .line 78
    new-array v5, v4, [Ljava/lang/Object;

    .line 79
    .line 80
    aput-object p1, v5, v3

    .line 81
    .line 82
    invoke-static {p2, v0, v5}, Ljava/lang/String;->format(Ljava/util/Locale;Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 83
    .line 84
    .line 85
    move-result-object p1

    .line 86
    goto :goto_0

    .line 87
    :cond_2
    sget-object v0, Ljava/util/Locale;->ENGLISH:Ljava/util/Locale;

    .line 88
    .line 89
    const-string v5, "%s_%d"

    .line 90
    .line 91
    iget p1, p1, Lshh;->a:I

    .line 92
    .line 93
    invoke-static {p1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 94
    .line 95
    .line 96
    move-result-object p1

    .line 97
    const/4 v6, 0x2

    .line 98
    new-array v6, v6, [Ljava/lang/Object;

    .line 99
    .line 100
    aput-object p2, v6, v3

    .line 101
    .line 102
    aput-object p1, v6, v4

    .line 103
    .line 104
    invoke-static {v0, v5, v6}, Ljava/lang/String;->format(Ljava/util/Locale;Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 105
    .line 106
    .line 107
    move-result-object p1

    .line 108
    :goto_0
    iget-object p2, p0, Lcom/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache;->f:Landroid/content/Context;

    .line 109
    .line 110
    invoke-virtual {p2}, Landroid/content/Context;->getApplicationContext()Landroid/content/Context;

    .line 111
    .line 112
    .line 113
    move-result-object p2

    .line 114
    const-string v0, "common/shared"

    .line 115
    .line 116
    sget-object v5, Ljava/util/Locale;->US:Ljava/util/Locale;

    .line 117
    .line 118
    const-string v6, "ufc_%s.pb"

    .line 119
    .line 120
    new-array v4, v4, [Ljava/lang/Object;

    .line 121
    .line 122
    aput-object p1, v4, v3

    .line 123
    .line 124
    invoke-static {v5, v6, v4}, Ljava/lang/String;->format(Ljava/util/Locale;Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 125
    .line 126
    .line 127
    move-result-object p1

    .line 128
    iget-object v3, p0, Lcom/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache;->i:Ljava/util/concurrent/ExecutorService;

    .line 129
    .line 130
    sget-object v4, Lnzx;->a:Lxhg;

    .line 131
    .line 132
    new-instance v4, Lnzv;

    .line 133
    .line 134
    invoke-direct {v4, p2, v0, p1, p3}, Lnzv;-><init>(Landroid/content/Context;Ljava/lang/String;Ljava/lang/String;Laayi;)V

    .line 135
    .line 136
    .line 137
    invoke-virtual {v4, v3}, Lnzv;->b(Ljava/util/concurrent/Executor;)V

    .line 138
    .line 139
    .line 140
    invoke-virtual {v4}, Lnzv;->c()Lluk;

    .line 141
    .line 142
    .line 143
    move-result-object p1

    .line 144
    new-instance p2, Lacjv;

    .line 145
    .line 146
    invoke-direct {p2, p0, p1}, Lacjv;-><init>(Lcom/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache;Lluk;)V

    .line 147
    .line 148
    .line 149
    new-instance p0, Lsij;

    .line 150
    .line 151
    invoke-direct {p0, v3, p3, p2}, Lsij;-><init>(Ljava/util/concurrent/ExecutorService;Laayi;Lacjv;)V

    .line 152
    .line 153
    .line 154
    invoke-virtual {v1, v2, p0}, Lj$/util/concurrent/ConcurrentHashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 155
    .line 156
    .line 157
    monitor-exit v1

    .line 158
    :goto_1
    return-void

    .line 159
    :goto_2
    monitor-exit v1
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 160
    throw p0

    .line 161
    :catchall_0
    move-exception p0

    .line 162
    goto :goto_2
.end method

.method public final gI(Ljava/util/Set;)V
    .locals 3

    .line 1
    sget-object v0, Lsjn;->b:Lona;

    .line 2
    .line 3
    invoke-interface {p1, v0}, Ljava/util/Set;->contains(Ljava/lang/Object;)Z

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    if-nez v0, :cond_0

    .line 8
    .line 9
    sget-object v0, Lsjn;->c:Lona;

    .line 10
    .line 11
    invoke-interface {p1, v0}, Ljava/util/Set;->contains(Ljava/lang/Object;)Z

    .line 12
    .line 13
    .line 14
    move-result v0

    .line 15
    if-nez v0, :cond_0

    .line 16
    .line 17
    sget-object v0, Lsjn;->d:Lona;

    .line 18
    .line 19
    invoke-interface {p1, v0}, Ljava/util/Set;->contains(Ljava/lang/Object;)Z

    .line 20
    .line 21
    .line 22
    move-result v0

    .line 23
    if-eqz v0, :cond_1

    .line 24
    .line 25
    :cond_0
    new-instance v0, Lsbh;

    .line 26
    .line 27
    const/4 v1, 0x5

    .line 28
    invoke-direct {v0, p0, v1}, Lsbh;-><init>(Ljava/lang/Object;I)V

    .line 29
    .line 30
    .line 31
    iget-object v1, p0, Lcom/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache;->i:Ljava/util/concurrent/ExecutorService;

    .line 32
    .line 33
    invoke-static {v0, v1}, Lxku;->al(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)Lycb;

    .line 34
    .line 35
    .line 36
    move-result-object v0

    .line 37
    new-instance v1, Lryy;

    .line 38
    .line 39
    const/16 v2, 0xa

    .line 40
    .line 41
    invoke-direct {v1, p0, v2}, Lryy;-><init>(Lcom/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache;I)V

    .line 42
    .line 43
    .line 44
    sget-object v2, Lyav;->a:Lyav;

    .line 45
    .line 46
    invoke-static {v0, v1, v2}, Lxku;->au(Lycb;Lybn;Ljava/util/concurrent/Executor;)V

    .line 47
    .line 48
    .line 49
    :cond_1
    sget-object v0, Lska;->a:Lona;

    .line 50
    .line 51
    invoke-interface {p1, v0}, Ljava/util/Set;->contains(Ljava/lang/Object;)Z

    .line 52
    .line 53
    .line 54
    move-result v0

    .line 55
    if-nez v0, :cond_2

    .line 56
    .line 57
    sget-object v0, Lska;->b:Lona;

    .line 58
    .line 59
    invoke-interface {p1, v0}, Ljava/util/Set;->contains(Ljava/lang/Object;)Z

    .line 60
    .line 61
    .line 62
    move-result v0

    .line 63
    if-nez v0, :cond_2

    .line 64
    .line 65
    sget-object v0, Lska;->c:Lona;

    .line 66
    .line 67
    invoke-interface {p1, v0}, Ljava/util/Set;->contains(Ljava/lang/Object;)Z

    .line 68
    .line 69
    .line 70
    move-result v0

    .line 71
    if-nez v0, :cond_2

    .line 72
    .line 73
    sget-object v0, Lska;->d:Lomh;

    .line 74
    .line 75
    invoke-interface {p1, v0}, Ljava/util/Set;->contains(Ljava/lang/Object;)Z

    .line 76
    .line 77
    .line 78
    move-result p1

    .line 79
    if-eqz p1, :cond_3

    .line 80
    .line 81
    :cond_2
    new-instance p1, Lsbh;

    .line 82
    .line 83
    const/4 v0, 0x6

    .line 84
    invoke-direct {p1, p0, v0}, Lsbh;-><init>(Ljava/lang/Object;I)V

    .line 85
    .line 86
    .line 87
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache;->i:Ljava/util/concurrent/ExecutorService;

    .line 88
    .line 89
    invoke-static {p1, v0}, Lxku;->al(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)Lycb;

    .line 90
    .line 91
    .line 92
    move-result-object p1

    .line 93
    new-instance v0, Lryy;

    .line 94
    .line 95
    const/16 v1, 0xb

    .line 96
    .line 97
    const/4 v2, 0x0

    .line 98
    invoke-direct {v0, p0, v1, v2}, Lryy;-><init>(Lcom/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache;I[B)V

    .line 99
    .line 100
    .line 101
    sget-object p0, Lyav;->a:Lyav;

    .line 102
    .line 103
    invoke-static {p1, v0, p0}, Lxku;->au(Lycb;Lybn;Ljava/util/concurrent/Executor;)V

    .line 104
    .line 105
    .line 106
    :cond_3
    return-void
.end method

.method public final gb(Landroid/content/Context;Lqkv;)V
    .locals 3

    .line 1
    const-string p1, "UserFeatureCache.onCreate"

    .line 2
    .line 3
    invoke-static {p1}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    const-string p1, "UserFeatureCache.java"

    .line 7
    .line 8
    :try_start_0
    sget-object p2, Lcom/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache;->a:Lxhg;

    .line 9
    .line 10
    invoke-virtual {p2}, Lxgw;->b()Lxhu;

    .line 11
    .line 12
    .line 13
    move-result-object p2

    .line 14
    check-cast p2, Lxhd;

    .line 15
    .line 16
    const-string v0, "com/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache"

    .line 17
    .line 18
    const-string v1, "onCreate"

    .line 19
    .line 20
    const/16 v2, 0x1f9

    .line 21
    .line 22
    invoke-interface {p2, v0, v1, v2, p1}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 23
    .line 24
    .line 25
    move-result-object p1

    .line 26
    check-cast p1, Lxhd;

    .line 27
    .line 28
    const-string p2, "onCreate()"

    .line 29
    .line 30
    invoke-interface {p1, p2}, Lxhd;->t(Ljava/lang/String;)V

    .line 31
    .line 32
    .line 33
    const-string p1, "jni_delight5decoder"

    .line 34
    .line 35
    const/4 p2, 0x0

    .line 36
    invoke-static {p1, p2}, Lcom/google/android/libraries/inputmethod/nativelib/NativeLibHelper;->c(Ljava/lang/String;Z)Z

    .line 37
    .line 38
    .line 39
    invoke-direct {p0}, Lcom/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache;->w()V

    .line 40
    .line 41
    .line 42
    const/4 p1, 0x7

    .line 43
    new-array p1, p1, [Lomh;

    .line 44
    .line 45
    sget-object v0, Lska;->a:Lona;

    .line 46
    .line 47
    aput-object v0, p1, p2

    .line 48
    .line 49
    sget-object p2, Lska;->b:Lona;

    .line 50
    .line 51
    const/4 v0, 0x1

    .line 52
    aput-object p2, p1, v0

    .line 53
    .line 54
    sget-object p2, Lska;->c:Lona;

    .line 55
    .line 56
    const/4 v0, 0x2

    .line 57
    aput-object p2, p1, v0

    .line 58
    .line 59
    sget-object p2, Lska;->d:Lomh;

    .line 60
    .line 61
    const/4 v0, 0x3

    .line 62
    aput-object p2, p1, v0

    .line 63
    .line 64
    sget-object p2, Lsjn;->b:Lona;

    .line 65
    .line 66
    const/4 v0, 0x4

    .line 67
    aput-object p2, p1, v0

    .line 68
    .line 69
    sget-object p2, Lsjn;->c:Lona;

    .line 70
    .line 71
    const/4 v0, 0x5

    .line 72
    aput-object p2, p1, v0

    .line 73
    .line 74
    sget-object p2, Lsjn;->d:Lona;

    .line 75
    .line 76
    const/4 v0, 0x6

    .line 77
    aput-object p2, p1, v0

    .line 78
    .line 79
    invoke-static {p0, p1}, Lomk;->k(Lomj;[Lomh;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 80
    .line 81
    .line 82
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 83
    .line 84
    .line 85
    return-void

    .line 86
    :catchall_0
    move-exception p0

    .line 87
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 88
    .line 89
    .line 90
    throw p0
.end method

.method public final gc()V
    .locals 5

    .line 1
    const-string v0, "UserFeatureCache.onDestroy"

    .line 2
    .line 3
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    const-string v0, "UserFeatureCache.java"

    .line 7
    .line 8
    :try_start_0
    sget-object v1, Lcom/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache;->a:Lxhg;

    .line 9
    .line 10
    invoke-virtual {v1}, Lxgw;->b()Lxhu;

    .line 11
    .line 12
    .line 13
    move-result-object v1

    .line 14
    check-cast v1, Lxhd;

    .line 15
    .line 16
    const-string v2, "com/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache"

    .line 17
    .line 18
    const-string v3, "onDestroy"

    .line 19
    .line 20
    const/16 v4, 0x20c

    .line 21
    .line 22
    invoke-interface {v1, v2, v3, v4, v0}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 23
    .line 24
    .line 25
    move-result-object v0

    .line 26
    check-cast v0, Lxhd;

    .line 27
    .line 28
    const-string v1, "onDestroy()"

    .line 29
    .line 30
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 31
    .line 32
    .line 33
    invoke-static {p0}, Lomk;->l(Lomj;)V

    .line 34
    .line 35
    .line 36
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache;->close()V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 37
    .line 38
    .line 39
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 40
    .line 41
    .line 42
    return-void

    .line 43
    :catchall_0
    move-exception p0

    .line 44
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 45
    .line 46
    .line 47
    throw p0
.end method

.method public final getDumpableTag()Ljava/lang/String;
    .locals 0

    .line 1
    const-string p0, "UserFeatureCache"

    .line 2
    .line 3
    return-object p0
.end method

.method public getSerializedData(J)[B
    .locals 9

    .line 1
    iget-object p0, p0, Lcom/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache;->h:Lj$/util/concurrent/ConcurrentHashMap;

    .line 2
    .line 3
    invoke-static {p1, p2}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    invoke-virtual {p0, v0}, Lj$/util/concurrent/ConcurrentHashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    check-cast p0, Lsij;

    .line 12
    .line 13
    const/4 v1, 0x0

    .line 14
    const-string v7, "UserFeatureCache.java"

    .line 15
    .line 16
    if-nez p0, :cond_0

    .line 17
    .line 18
    sget-object p0, Lcom/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache;->a:Lxhg;

    .line 19
    .line 20
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 21
    .line 22
    .line 23
    move-result-object p0

    .line 24
    check-cast p0, Lxhd;

    .line 25
    .line 26
    const-string v0, "getSerializedData"

    .line 27
    .line 28
    const/16 v2, 0x253

    .line 29
    .line 30
    const-string v3, "com/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache"

    .line 31
    .line 32
    invoke-interface {p0, v3, v0, v2, v7}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 33
    .line 34
    .line 35
    move-result-object p0

    .line 36
    check-cast p0, Lxhd;

    .line 37
    .line 38
    const-string v0, "Feature not enabled should not called: %d"

    .line 39
    .line 40
    invoke-interface {p0, v0, p1, p2}, Lxhd;->v(Ljava/lang/String;J)V

    .line 41
    .line 42
    .line 43
    goto :goto_0

    .line 44
    :cond_0
    :try_start_0
    invoke-virtual {p0}, Lsij;->a()Laayi;

    .line 45
    .line 46
    .line 47
    move-result-object p0

    .line 48
    invoke-interface {p0}, Laayi;->j()[B

    .line 49
    .line 50
    .line 51
    move-result-object p0
    :try_end_0
    .catch Ljava/lang/RuntimeException; {:try_start_0 .. :try_end_0} :catch_0

    .line 52
    return-object p0

    .line 53
    :catch_0
    move-exception v0

    .line 54
    move-object p0, v0

    .line 55
    move-object v8, p0

    .line 56
    sget-object p0, Lcom/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache;->a:Lxhg;

    .line 57
    .line 58
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 59
    .line 60
    .line 61
    move-result-object v2

    .line 62
    const-string v5, "getSerializedData"

    .line 63
    .line 64
    const/16 v6, 0x259

    .line 65
    .line 66
    const-string v3, "Protobuf is invalid"

    .line 67
    .line 68
    const-string v4, "com/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache"

    .line 69
    .line 70
    invoke-static/range {v2 .. v8}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 71
    .line 72
    .line 73
    :goto_0
    return-object v1
.end method

.method public final h(Lzbk;)V
    .locals 13

    .line 1
    sget-object v0, Lsjn;->e:Lomh;

    .line 2
    .line 3
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, Ljava/lang/Boolean;

    .line 8
    .line 9
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 10
    .line 11
    .line 12
    move-result v0

    .line 13
    if-eqz v0, :cond_e

    .line 14
    .line 15
    sget-object v0, Lsjn;->d:Lona;

    .line 16
    .line 17
    invoke-virtual {v0}, Lona;->l()Laayi;

    .line 18
    .line 19
    .line 20
    move-result-object v0

    .line 21
    check-cast v0, Lsjq;

    .line 22
    .line 23
    iget-object v1, v0, Lsjq;->b:Laaxu;

    .line 24
    .line 25
    invoke-interface {v1}, Laaxu;->size()I

    .line 26
    .line 27
    .line 28
    move-result v1

    .line 29
    const/4 v2, 0x1

    .line 30
    if-lez v1, :cond_0

    .line 31
    .line 32
    move v1, v2

    .line 33
    goto :goto_0

    .line 34
    :cond_0
    const/4 v1, 0x0

    .line 35
    :goto_0
    if-eqz v1, :cond_1

    .line 36
    .line 37
    invoke-static {v0}, Lcom/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache;->v(Lsjq;)Lsjm;

    .line 38
    .line 39
    .line 40
    move-result-object v0

    .line 41
    goto :goto_1

    .line 42
    :cond_1
    sget-object v0, Lsjn;->c:Lona;

    .line 43
    .line 44
    invoke-virtual {v0}, Lona;->l()Laayi;

    .line 45
    .line 46
    .line 47
    move-result-object v0

    .line 48
    check-cast v0, Lsjm;

    .line 49
    .line 50
    :goto_1
    iget-object v3, v0, Lsjm;->b:Laaxu;

    .line 51
    .line 52
    invoke-interface {v3}, Laaxu;->size()I

    .line 53
    .line 54
    .line 55
    move-result v3

    .line 56
    if-nez v3, :cond_5

    .line 57
    .line 58
    if-nez v1, :cond_d

    .line 59
    .line 60
    sget-object v0, Lsjn;->b:Lona;

    .line 61
    .line 62
    invoke-virtual {v0}, Lona;->l()Laayi;

    .line 63
    .line 64
    .line 65
    move-result-object v0

    .line 66
    check-cast v0, Lsjl;

    .line 67
    .line 68
    iget-object v1, v0, Lsjl;->b:Laaxu;

    .line 69
    .line 70
    invoke-interface {v1}, Laaxu;->size()I

    .line 71
    .line 72
    .line 73
    move-result v1

    .line 74
    if-eqz v1, :cond_d

    .line 75
    .line 76
    sget-object v1, Lsjl;->a:Lsjl;

    .line 77
    .line 78
    invoke-virtual {v1}, Laaxe;->n()Laawz;

    .line 79
    .line 80
    .line 81
    move-result-object v1

    .line 82
    iget-object v0, v0, Lsjl;->b:Laaxu;

    .line 83
    .line 84
    invoke-interface {v0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 85
    .line 86
    .line 87
    move-result-object v2

    .line 88
    :goto_2
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    .line 89
    .line 90
    .line 91
    move-result v0

    .line 92
    if-eqz v0, :cond_4

    .line 93
    .line 94
    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 95
    .line 96
    .line 97
    move-result-object v0

    .line 98
    check-cast v0, Lsjj;

    .line 99
    .line 100
    iget v0, v0, Lsjj;->b:I

    .line 101
    .line 102
    invoke-static {v0}, Lsji;->a(I)Lsji;

    .line 103
    .line 104
    .line 105
    move-result-object v0

    .line 106
    sget-object v3, Lsji;->o:Lsji;

    .line 107
    .line 108
    if-ne v0, v3, :cond_2

    .line 109
    .line 110
    sget-object v3, Lsjn;->f:Lomh;

    .line 111
    .line 112
    invoke-interface {v3}, Lomh;->g()Ljava/lang/Object;

    .line 113
    .line 114
    .line 115
    move-result-object v3

    .line 116
    check-cast v3, Ljava/lang/Boolean;

    .line 117
    .line 118
    invoke-virtual {v3}, Ljava/lang/Boolean;->booleanValue()Z

    .line 119
    .line 120
    .line 121
    move-result v3

    .line 122
    if-eqz v3, :cond_3

    .line 123
    .line 124
    :cond_2
    invoke-virtual {p0, v0}, Lcom/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache;->p(Lsji;)[B

    .line 125
    .line 126
    .line 127
    move-result-object v3

    .line 128
    if-eqz v3, :cond_3

    .line 129
    .line 130
    :try_start_0
    invoke-static {v0, v3}, Lswa;->p(Lsji;[B)Lsjj;

    .line 131
    .line 132
    .line 133
    move-result-object v0

    .line 134
    invoke-virtual {v1}, Laawz;->O()V

    .line 135
    .line 136
    .line 137
    iget-object v3, v1, Laawz;->b:Laaxe;

    .line 138
    .line 139
    check-cast v3, Lsjl;

    .line 140
    .line 141
    invoke-static {v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 142
    .line 143
    .line 144
    invoke-virtual {v3}, Lsjl;->b()V

    .line 145
    .line 146
    .line 147
    iget-object v3, v3, Lsjl;->b:Laaxu;

    .line 148
    .line 149
    invoke-interface {v3, v0}, Laaxu;->add(Ljava/lang/Object;)Z
    :try_end_0
    .catch Ljava/io/IOException; {:try_start_0 .. :try_end_0} :catch_0

    .line 150
    .line 151
    .line 152
    goto :goto_3

    .line 153
    :catch_0
    move-exception v0

    .line 154
    move-object v9, v0

    .line 155
    sget-object v0, Lcom/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache;->a:Lxhg;

    .line 156
    .line 157
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 158
    .line 159
    .line 160
    move-result-object v3

    .line 161
    const/16 v7, 0x488

    .line 162
    .line 163
    const-string v8, "UserFeatureCache.java"

    .line 164
    .line 165
    const-string v4, "Ignores feature due to parse error."

    .line 166
    .line 167
    const-string v5, "com/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache"

    .line 168
    .line 169
    const-string v6, "exportUfcFeaturesV1"

    .line 170
    .line 171
    invoke-static/range {v3 .. v9}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 172
    .line 173
    .line 174
    :cond_3
    :goto_3
    goto :goto_2

    .line 175
    :cond_4
    invoke-virtual {p1}, Laawz;->O()V

    .line 176
    .line 177
    .line 178
    iget-object v0, p1, Lzbk;->b:Laaxe;

    .line 179
    .line 180
    check-cast v0, Lzbl;

    .line 181
    .line 182
    invoke-virtual {v1}, Laawz;->J()Laaxe;

    .line 183
    .line 184
    .line 185
    move-result-object v1

    .line 186
    check-cast v1, Lsjl;

    .line 187
    .line 188
    sget-object v2, Lzbl;->a:Lzbl;

    .line 189
    .line 190
    invoke-static {v1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 191
    .line 192
    .line 193
    iput-object v1, v0, Lzbl;->d:Ljava/lang/Object;

    .line 194
    .line 195
    const/16 v1, 0x12

    .line 196
    .line 197
    iput v1, v0, Lzbl;->c:I

    .line 198
    .line 199
    goto/16 :goto_9

    .line 200
    .line 201
    :cond_5
    sget-object v1, Lsjm;->a:Lsjm;

    .line 202
    .line 203
    invoke-virtual {v1}, Laaxe;->n()Laawz;

    .line 204
    .line 205
    .line 206
    move-result-object v1

    .line 207
    iget-object v0, v0, Lsjm;->b:Laaxu;

    .line 208
    .line 209
    invoke-interface {v0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 210
    .line 211
    .line 212
    move-result-object v3

    .line 213
    :goto_4
    invoke-interface {v3}, Ljava/util/Iterator;->hasNext()Z

    .line 214
    .line 215
    .line 216
    move-result v0

    .line 217
    if-eqz v0, :cond_c

    .line 218
    .line 219
    invoke-interface {v3}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 220
    .line 221
    .line 222
    move-result-object v0

    .line 223
    check-cast v0, Lsjk;

    .line 224
    .line 225
    iget-object v4, v0, Lsjk;->c:Lsjj;

    .line 226
    .line 227
    if-nez v4, :cond_6

    .line 228
    .line 229
    sget-object v4, Lsjj;->a:Lsjj;

    .line 230
    .line 231
    :cond_6
    iget v4, v4, Lsjj;->b:I

    .line 232
    .line 233
    invoke-static {v4}, Lsji;->a(I)Lsji;

    .line 234
    .line 235
    .line 236
    move-result-object v4

    .line 237
    sget-object v5, Lsji;->o:Lsji;

    .line 238
    .line 239
    if-ne v4, v5, :cond_7

    .line 240
    .line 241
    sget-object v5, Lsjn;->f:Lomh;

    .line 242
    .line 243
    invoke-interface {v5}, Lomh;->g()Ljava/lang/Object;

    .line 244
    .line 245
    .line 246
    move-result-object v5

    .line 247
    check-cast v5, Ljava/lang/Boolean;

    .line 248
    .line 249
    invoke-virtual {v5}, Ljava/lang/Boolean;->booleanValue()Z

    .line 250
    .line 251
    .line 252
    move-result v5

    .line 253
    if-eqz v5, :cond_b

    .line 254
    .line 255
    :cond_7
    iget-object v5, v0, Lsjk;->d:Laaxu;

    .line 256
    .line 257
    invoke-interface {v5}, Laaxu;->size()I

    .line 258
    .line 259
    .line 260
    move-result v5

    .line 261
    const-string v11, "UserFeatureCache.java"

    .line 262
    .line 263
    if-lez v5, :cond_a

    .line 264
    .line 265
    iget-object v0, v0, Lsjk;->d:Laaxu;

    .line 266
    .line 267
    invoke-interface {v0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 268
    .line 269
    .line 270
    move-result-object v5

    .line 271
    :goto_5
    invoke-interface {v5}, Ljava/util/Iterator;->hasNext()Z

    .line 272
    .line 273
    .line 274
    move-result v0

    .line 275
    if-eqz v0, :cond_b

    .line 276
    .line 277
    invoke-interface {v5}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 278
    .line 279
    .line 280
    move-result-object v0

    .line 281
    check-cast v0, Ljava/lang/String;

    .line 282
    .line 283
    iget-object v6, p0, Lcom/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache;->b:Lshi;

    .line 284
    .line 285
    if-nez v6, :cond_8

    .line 286
    .line 287
    sget-object v6, Lcom/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache;->a:Lxhg;

    .line 288
    .line 289
    invoke-virtual {v6}, Lxgw;->c()Lxhu;

    .line 290
    .line 291
    .line 292
    move-result-object v6

    .line 293
    check-cast v6, Lxhd;

    .line 294
    .line 295
    const/16 v7, 0x26d

    .line 296
    .line 297
    const-string v8, "UserFeatureCache.java"

    .line 298
    .line 299
    const-string v9, "com/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache"

    .line 300
    .line 301
    const-string v10, "getSerializedData"

    .line 302
    .line 303
    invoke-interface {v6, v9, v10, v7, v8}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 304
    .line 305
    .line 306
    move-result-object v6

    .line 307
    check-cast v6, Lxhd;

    .line 308
    .line 309
    const-string v7, "featureIdHelper not initialized."

    .line 310
    .line 311
    invoke-interface {v6, v7}, Lxhd;->t(Ljava/lang/String;)V

    .line 312
    .line 313
    .line 314
    const/4 v6, 0x0

    .line 315
    goto :goto_6

    .line 316
    :cond_8
    invoke-virtual {v6, v4, v0}, Lshi;->b(Lsji;Ljava/lang/String;)J

    .line 317
    .line 318
    .line 319
    move-result-wide v6

    .line 320
    invoke-virtual {p0, v6, v7}, Lcom/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache;->getSerializedData(J)[B

    .line 321
    .line 322
    .line 323
    move-result-object v6

    .line 324
    :goto_6
    if-eqz v6, :cond_9

    .line 325
    .line 326
    :try_start_1
    sget-object v7, Lsjk;->a:Lsjk;

    .line 327
    .line 328
    invoke-virtual {v7}, Laaxe;->n()Laawz;

    .line 329
    .line 330
    .line 331
    move-result-object v7

    .line 332
    invoke-virtual {v7, v0}, Laawz;->aQ(Ljava/lang/String;)V

    .line 333
    .line 334
    .line 335
    invoke-static {v4, v6}, Lswa;->p(Lsji;[B)Lsjj;

    .line 336
    .line 337
    .line 338
    move-result-object v0

    .line 339
    invoke-virtual {v7}, Laawz;->O()V

    .line 340
    .line 341
    .line 342
    iget-object v6, v7, Laawz;->b:Laaxe;

    .line 343
    .line 344
    check-cast v6, Lsjk;

    .line 345
    .line 346
    invoke-static {v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 347
    .line 348
    .line 349
    iput-object v0, v6, Lsjk;->c:Lsjj;

    .line 350
    .line 351
    iget v0, v6, Lsjk;->b:I

    .line 352
    .line 353
    or-int/2addr v0, v2

    .line 354
    iput v0, v6, Lsjk;->b:I

    .line 355
    .line 356
    invoke-virtual {v1, v7}, Laawz;->bW(Laawz;)V
    :try_end_1
    .catch Ljava/io/IOException; {:try_start_1 .. :try_end_1} :catch_1

    .line 357
    .line 358
    .line 359
    goto :goto_7

    .line 360
    :catch_1
    move-exception v0

    .line 361
    move-object v12, v0

    .line 362
    sget-object v0, Lcom/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache;->a:Lxhg;

    .line 363
    .line 364
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 365
    .line 366
    .line 367
    move-result-object v6

    .line 368
    const-string v9, "exportUfcFeaturesV2"

    .line 369
    .line 370
    const/16 v10, 0x45f

    .line 371
    .line 372
    const-string v7, "Ignores feature due to parse error."

    .line 373
    .line 374
    const-string v8, "com/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache"

    .line 375
    .line 376
    invoke-static/range {v6 .. v12}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 377
    .line 378
    .line 379
    :cond_9
    :goto_7
    goto :goto_5

    .line 380
    :cond_a
    invoke-virtual {p0, v4}, Lcom/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache;->p(Lsji;)[B

    .line 381
    .line 382
    .line 383
    move-result-object v0

    .line 384
    if-eqz v0, :cond_b

    .line 385
    .line 386
    :try_start_2
    sget-object v5, Lsjk;->a:Lsjk;

    .line 387
    .line 388
    invoke-virtual {v5}, Laaxe;->n()Laawz;

    .line 389
    .line 390
    .line 391
    move-result-object v5

    .line 392
    invoke-static {v4, v0}, Lswa;->p(Lsji;[B)Lsjj;

    .line 393
    .line 394
    .line 395
    move-result-object v0

    .line 396
    invoke-virtual {v5}, Laawz;->O()V

    .line 397
    .line 398
    .line 399
    iget-object v4, v5, Laawz;->b:Laaxe;

    .line 400
    .line 401
    check-cast v4, Lsjk;

    .line 402
    .line 403
    invoke-static {v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 404
    .line 405
    .line 406
    iput-object v0, v4, Lsjk;->c:Lsjj;

    .line 407
    .line 408
    iget v0, v4, Lsjk;->b:I

    .line 409
    .line 410
    or-int/2addr v0, v2

    .line 411
    iput v0, v4, Lsjk;->b:I

    .line 412
    .line 413
    invoke-virtual {v1, v5}, Laawz;->bW(Laawz;)V
    :try_end_2
    .catch Ljava/io/IOException; {:try_start_2 .. :try_end_2} :catch_2

    .line 414
    .line 415
    .line 416
    goto :goto_8

    .line 417
    :catch_2
    move-exception v0

    .line 418
    move-object v12, v0

    .line 419
    sget-object v0, Lcom/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache;->a:Lxhg;

    .line 420
    .line 421
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 422
    .line 423
    .line 424
    move-result-object v6

    .line 425
    const-string v9, "exportUfcFeaturesV2"

    .line 426
    .line 427
    const/16 v10, 0x46c

    .line 428
    .line 429
    const-string v7, "Ignores feature due to parse error."

    .line 430
    .line 431
    const-string v8, "com/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache"

    .line 432
    .line 433
    invoke-static/range {v6 .. v12}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 434
    .line 435
    .line 436
    :cond_b
    :goto_8
    goto/16 :goto_4

    .line 437
    .line 438
    :cond_c
    invoke-virtual {p1}, Laawz;->O()V

    .line 439
    .line 440
    .line 441
    iget-object v0, p1, Lzbk;->b:Laaxe;

    .line 442
    .line 443
    check-cast v0, Lzbl;

    .line 444
    .line 445
    invoke-virtual {v1}, Laawz;->J()Laaxe;

    .line 446
    .line 447
    .line 448
    move-result-object v1

    .line 449
    check-cast v1, Lsjm;

    .line 450
    .line 451
    sget-object v2, Lzbl;->a:Lzbl;

    .line 452
    .line 453
    invoke-static {v1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 454
    .line 455
    .line 456
    iput-object v1, v0, Lzbl;->d:Ljava/lang/Object;

    .line 457
    .line 458
    const/16 v1, 0x13

    .line 459
    .line 460
    iput v1, v0, Lzbl;->c:I

    .line 461
    .line 462
    :cond_d
    :goto_9
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache;->e()Laayi;

    .line 463
    .line 464
    .line 465
    move-result-object p0

    .line 466
    instance-of v0, p0, Lshn;

    .line 467
    .line 468
    if-eqz v0, :cond_e

    .line 469
    .line 470
    check-cast p0, Lshn;

    .line 471
    .line 472
    invoke-virtual {p1}, Laawz;->O()V

    .line 473
    .line 474
    .line 475
    iget-object p1, p1, Lzbk;->b:Laaxe;

    .line 476
    .line 477
    check-cast p1, Lzbl;

    .line 478
    .line 479
    sget-object v0, Lzbl;->a:Lzbl;

    .line 480
    .line 481
    invoke-static {p0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 482
    .line 483
    .line 484
    iput-object p0, p1, Lzbl;->k:Lshn;

    .line 485
    .line 486
    iget p0, p1, Lzbl;->b:I

    .line 487
    .line 488
    or-int/lit16 p0, p0, 0x400

    .line 489
    .line 490
    iput p0, p1, Lzbl;->b:I

    .line 491
    .line 492
    :cond_e
    return-void
.end method

.method public final synthetic j(J[BJ)V
    .locals 7

    .line 1
    :try_start_0
    invoke-static {p4, p5, p1, p2, p3}, Lcom/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache;->nativeUpdateCachedUserFeature(JJ[B)V
    :try_end_0
    .catch Ljava/lang/UnsatisfiedLinkError; {:try_start_0 .. :try_end_0} :catch_0

    .line 2
    .line 3
    .line 4
    goto :goto_0

    .line 5
    :catch_0
    move-exception v0

    .line 6
    move-object v6, v0

    .line 7
    sget-object p1, Lcom/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache;->a:Lxhg;

    .line 8
    .line 9
    invoke-virtual {p1}, Lxgw;->c()Lxhu;

    .line 10
    .line 11
    .line 12
    move-result-object v0

    .line 13
    const/16 v4, 0x344

    .line 14
    .line 15
    const-string v5, "UserFeatureCache.java"

    .line 16
    .line 17
    const-string v1, "Shared library not loaded."

    .line 18
    .line 19
    const-string v2, "com/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache"

    .line 20
    .line 21
    const-string v3, "maybeUpdateCachedUserFeature"

    .line 22
    .line 23
    invoke-static/range {v0 .. v6}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 24
    .line 25
    .line 26
    iget-object p0, p0, Lcom/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache;->g:Lqhw;

    .line 27
    .line 28
    sget-object p1, Lsjo;->a:Lsjo;

    .line 29
    .line 30
    const/4 p2, 0x0

    .line 31
    new-array p2, p2, [Ljava/lang/Object;

    .line 32
    .line 33
    invoke-interface {p0, p1, p2}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 34
    .line 35
    .line 36
    :goto_0
    return-void
.end method

.method public final synthetic k(JJ)V
    .locals 8

    .line 1
    const-wide/16 v0, 0x0

    .line 2
    .line 3
    cmp-long v0, p3, v0

    .line 4
    .line 5
    const-string v6, "UserFeatureCache.java"

    .line 6
    .line 7
    if-eqz v0, :cond_0

    .line 8
    .line 9
    :try_start_0
    invoke-static {p3, p4, p1, p2}, Lcom/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache;->nativeCancelUpdate(JJ)V
    :try_end_0
    .catch Ljava/lang/UnsatisfiedLinkError; {:try_start_0 .. :try_end_0} :catch_0

    .line 10
    .line 11
    .line 12
    goto :goto_0

    .line 13
    :catch_0
    move-exception v0

    .line 14
    move-object v7, v0

    .line 15
    sget-object p1, Lcom/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache;->a:Lxhg;

    .line 16
    .line 17
    invoke-virtual {p1}, Lxgw;->c()Lxhu;

    .line 18
    .line 19
    .line 20
    move-result-object v1

    .line 21
    const-string v4, "updateSerializedDataAsync"

    .line 22
    .line 23
    const/16 v5, 0x2c0

    .line 24
    .line 25
    const-string v2, "Shared library not loaded."

    .line 26
    .line 27
    const-string v3, "com/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache"

    .line 28
    .line 29
    invoke-static/range {v1 .. v7}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 30
    .line 31
    .line 32
    iget-object p0, p0, Lcom/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache;->g:Lqhw;

    .line 33
    .line 34
    sget-object p1, Lsjo;->a:Lsjo;

    .line 35
    .line 36
    const/4 p2, 0x0

    .line 37
    new-array p2, p2, [Ljava/lang/Object;

    .line 38
    .line 39
    invoke-interface {p0, p1, p2}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 40
    .line 41
    .line 42
    goto :goto_0

    .line 43
    :cond_0
    sget-object p0, Lcom/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache;->a:Lxhg;

    .line 44
    .line 45
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 46
    .line 47
    .line 48
    move-result-object p0

    .line 49
    check-cast p0, Lxhd;

    .line 50
    .line 51
    const-string p1, "updateSerializedDataAsync"

    .line 52
    .line 53
    const/16 p2, 0x2c4

    .line 54
    .line 55
    const-string p3, "com/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache"

    .line 56
    .line 57
    invoke-interface {p0, p3, p1, p2, v6}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 58
    .line 59
    .line 60
    move-result-object p0

    .line 61
    check-cast p0, Lxhd;

    .line 62
    .line 63
    const-string p1, "Should not call this method from non-native environment."

    .line 64
    .line 65
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 66
    .line 67
    .line 68
    :goto_0
    return-void
.end method

.method public final l(J[B)V
    .locals 1

    .line 1
    new-instance v0, Lsje;

    .line 2
    .line 3
    invoke-direct {v0, p0, p1, p2, p3}, Lsje;-><init>(Lcom/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache;J[B)V

    .line 4
    .line 5
    .line 6
    iget-object p0, p0, Lcom/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache;->c:Lnka;

    .line 7
    .line 8
    invoke-virtual {p0, v0}, Lnka;->b(Lnju;)V

    .line 9
    .line 10
    .line 11
    return-void
.end method

.method public final m()V
    .locals 5

    .line 1
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache;->d:Ljava/lang/Object;

    .line 2
    .line 3
    const-string v1, "UserFeatureCache.java"

    .line 4
    .line 5
    monitor-enter v0

    .line 6
    :try_start_0
    iget-boolean v2, p0, Lcom/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache;->e:Z

    .line 7
    .line 8
    if-eqz v2, :cond_0

    .line 9
    .line 10
    sget-object p0, Lcom/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache;->a:Lxhg;

    .line 11
    .line 12
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 13
    .line 14
    .line 15
    move-result-object p0

    .line 16
    check-cast p0, Lxhd;

    .line 17
    .line 18
    const-string v2, "com/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache"

    .line 19
    .line 20
    const-string v3, "recreateUserFeatureCache"

    .line 21
    .line 22
    const/16 v4, 0x1e2

    .line 23
    .line 24
    invoke-interface {p0, v2, v3, v4, v1}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 25
    .line 26
    .line 27
    move-result-object p0

    .line 28
    check-cast p0, Lxhd;

    .line 29
    .line 30
    const-string v1, "Skip recreating native user feature cache after close()."

    .line 31
    .line 32
    invoke-interface {p0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 33
    .line 34
    .line 35
    monitor-exit v0

    .line 36
    goto :goto_0

    .line 37
    :cond_0
    invoke-direct {p0}, Lcom/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache;->x()V

    .line 38
    .line 39
    .line 40
    invoke-direct {p0}, Lcom/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache;->w()V

    .line 41
    .line 42
    .line 43
    monitor-exit v0

    .line 44
    :goto_0
    return-void

    .line 45
    :goto_1
    monitor-exit v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 46
    throw p0

    .line 47
    :catchall_0
    move-exception p0

    .line 48
    goto :goto_1
.end method

.method public final n(Lsji;Ljava/lang/Class;Lwqz;)V
    .locals 0

    .line 1
    invoke-virtual {p0, p1, p2, p3}, Lcom/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache;->t(Lsji;Ljava/lang/Class;Lwqz;)V

    .line 2
    .line 3
    .line 4
    return-void
.end method

.method public native nativeCreateUserFeatureCacheV2([B)J
.end method

.method public final o()[B
    .locals 2

    .line 1
    sget-object v0, Lska;->b:Lona;

    .line 2
    .line 3
    invoke-virtual {v0}, Lona;->l()Laayi;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, Lshm;

    .line 8
    .line 9
    invoke-virtual {v0}, Laaxe;->q()Laawz;

    .line 10
    .line 11
    .line 12
    move-result-object v0

    .line 13
    iget-object v1, v0, Laawz;->b:Laaxe;

    .line 14
    .line 15
    check-cast v1, Lshm;

    .line 16
    .line 17
    iget-object v1, v1, Lshm;->d:Lsht;

    .line 18
    .line 19
    if-nez v1, :cond_0

    .line 20
    .line 21
    sget-object v1, Lsht;->a:Lsht;

    .line 22
    .line 23
    :cond_0
    invoke-direct {p0, v1}, Lcom/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache;->u(Lsht;)Lsht;

    .line 24
    .line 25
    .line 26
    move-result-object p0

    .line 27
    invoke-virtual {v0}, Laawz;->O()V

    .line 28
    .line 29
    .line 30
    iget-object v1, v0, Laawz;->b:Laaxe;

    .line 31
    .line 32
    check-cast v1, Lshm;

    .line 33
    .line 34
    invoke-static {p0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 35
    .line 36
    .line 37
    iput-object p0, v1, Lshm;->d:Lsht;

    .line 38
    .line 39
    iget p0, v1, Lshm;->b:I

    .line 40
    .line 41
    or-int/lit8 p0, p0, 0x2

    .line 42
    .line 43
    iput p0, v1, Lshm;->b:I

    .line 44
    .line 45
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 46
    .line 47
    .line 48
    move-result-object p0

    .line 49
    check-cast p0, Lshm;

    .line 50
    .line 51
    invoke-virtual {p0}, Laavp;->j()[B

    .line 52
    .line 53
    .line 54
    move-result-object p0

    .line 55
    return-object p0
.end method

.method public final p(Lsji;)[B
    .locals 3

    .line 1
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache;->b:Lshi;

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    sget-object p0, Lcom/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache;->a:Lxhg;

    .line 6
    .line 7
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    check-cast p0, Lxhd;

    .line 12
    .line 13
    const/16 p1, 0x262

    .line 14
    .line 15
    const-string v0, "UserFeatureCache.java"

    .line 16
    .line 17
    const-string v1, "com/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache"

    .line 18
    .line 19
    const-string v2, "getSerializedData"

    .line 20
    .line 21
    invoke-interface {p0, v1, v2, p1, v0}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 22
    .line 23
    .line 24
    move-result-object p0

    .line 25
    check-cast p0, Lxhd;

    .line 26
    .line 27
    const-string p1, "featureIdHelper not initialized."

    .line 28
    .line 29
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 30
    .line 31
    .line 32
    const/4 p0, 0x0

    .line 33
    return-object p0

    .line 34
    :cond_0
    const-string v1, ""

    .line 35
    .line 36
    invoke-virtual {v0, p1, v1}, Lshi;->b(Lsji;Ljava/lang/String;)J

    .line 37
    .line 38
    .line 39
    move-result-wide v0

    .line 40
    invoke-virtual {p0, v0, v1}, Lcom/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache;->getSerializedData(J)[B

    .line 41
    .line 42
    .line 43
    move-result-object p0

    .line 44
    return-object p0
.end method

.method public putSerializedData(J[B)Z
    .locals 16

    .line 1
    new-instance v4, Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 2
    .line 3
    const/4 v7, 0x0

    .line 4
    invoke-direct {v4, v7}, Ljava/util/concurrent/atomic/AtomicBoolean;-><init>(Z)V

    .line 5
    .line 6
    .line 7
    new-instance v5, Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 8
    .line 9
    invoke-direct {v5, v7}, Ljava/util/concurrent/atomic/AtomicBoolean;-><init>(Z)V

    .line 10
    .line 11
    .line 12
    move-object/from16 v1, p0

    .line 13
    .line 14
    iget-object v0, v1, Lcom/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache;->h:Lj$/util/concurrent/ConcurrentHashMap;

    .line 15
    .line 16
    invoke-static/range {p1 .. p2}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 17
    .line 18
    .line 19
    move-result-object v2

    .line 20
    invoke-virtual {v0, v2}, Lj$/util/concurrent/ConcurrentHashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 21
    .line 22
    .line 23
    move-result-object v0

    .line 24
    move-object v8, v0

    .line 25
    check-cast v8, Lsij;

    .line 26
    .line 27
    const-string v14, "UserFeatureCache.java"

    .line 28
    .line 29
    if-nez v8, :cond_0

    .line 30
    .line 31
    sget-object v0, Lcom/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache;->a:Lxhg;

    .line 32
    .line 33
    invoke-virtual {v0}, Lxgw;->c()Lxhu;

    .line 34
    .line 35
    .line 36
    move-result-object v0

    .line 37
    check-cast v0, Lxhd;

    .line 38
    .line 39
    const-string v1, "com/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache"

    .line 40
    .line 41
    const-string v2, "putSerializedData"

    .line 42
    .line 43
    const/16 v3, 0x27d

    .line 44
    .line 45
    invoke-interface {v0, v1, v2, v3, v14}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 46
    .line 47
    .line 48
    move-result-object v0

    .line 49
    check-cast v0, Lxhd;

    .line 50
    .line 51
    const-string v1, "Feature not enabled should not called: %d"

    .line 52
    .line 53
    move-wide/from16 v2, p1

    .line 54
    .line 55
    invoke-interface {v0, v1, v2, v3}, Lxhd;->v(Ljava/lang/String;J)V

    .line 56
    .line 57
    .line 58
    return v7

    .line 59
    :cond_0
    move-wide/from16 v2, p1

    .line 60
    .line 61
    new-instance v9, Lreg;

    .line 62
    .line 63
    const/16 v0, 0xc

    .line 64
    .line 65
    move-object/from16 v6, p3

    .line 66
    .line 67
    invoke-direct {v9, v6, v0}, Lreg;-><init>(Ljava/lang/Object;I)V

    .line 68
    .line 69
    .line 70
    new-instance v0, Lrxw;

    .line 71
    .line 72
    const/4 v6, 0x2

    .line 73
    invoke-direct/range {v0 .. v6}, Lrxw;-><init>(Lcom/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache;JLjava/util/concurrent/atomic/AtomicBoolean;Ljava/util/concurrent/atomic/AtomicBoolean;I)V

    .line 74
    .line 75
    .line 76
    invoke-virtual {v8, v9, v0}, Lsij;->c(Lwqz;Lybn;)V

    .line 77
    .line 78
    .line 79
    move v0, v7

    .line 80
    :goto_0
    const/4 v1, 0x3

    .line 81
    if-ge v0, v1, :cond_2

    .line 82
    .line 83
    invoke-virtual {v5}, Ljava/util/concurrent/atomic/AtomicBoolean;->get()Z

    .line 84
    .line 85
    .line 86
    move-result v1

    .line 87
    if-eqz v1, :cond_1

    .line 88
    .line 89
    sget-object v0, Lcom/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache;->a:Lxhg;

    .line 90
    .line 91
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 92
    .line 93
    .line 94
    move-result-object v0

    .line 95
    check-cast v0, Lxhd;

    .line 96
    .line 97
    const-string v1, "com/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache"

    .line 98
    .line 99
    const-string v2, "putSerializedData"

    .line 100
    .line 101
    const/16 v3, 0x29a

    .line 102
    .line 103
    invoke-interface {v0, v1, v2, v3, v14}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 104
    .line 105
    .line 106
    move-result-object v0

    .line 107
    check-cast v0, Lxhd;

    .line 108
    .line 109
    invoke-virtual {v4}, Ljava/util/concurrent/atomic/AtomicBoolean;->get()Z

    .line 110
    .line 111
    .line 112
    move-result v1

    .line 113
    invoke-static {v1}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 114
    .line 115
    .line 116
    move-result-object v1

    .line 117
    const-string v2, "completed with %s"

    .line 118
    .line 119
    invoke-interface {v0, v2, v1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 120
    .line 121
    .line 122
    invoke-virtual {v4}, Ljava/util/concurrent/atomic/AtomicBoolean;->get()Z

    .line 123
    .line 124
    .line 125
    move-result v7

    .line 126
    goto :goto_2

    .line 127
    :cond_1
    :try_start_0
    monitor-enter v5
    :try_end_0
    .catch Ljava/lang/InterruptedException; {:try_start_0 .. :try_end_0} :catch_0

    .line 128
    const-wide/16 v1, 0x3e8

    .line 129
    .line 130
    :try_start_1
    invoke-virtual {v5, v1, v2}, Ljava/lang/Object;->wait(J)V

    .line 131
    .line 132
    .line 133
    monitor-exit v5

    .line 134
    add-int/lit8 v0, v0, 0x1

    .line 135
    .line 136
    goto :goto_0

    .line 137
    :goto_1
    monitor-exit v5
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 138
    :try_start_2
    throw v0
    :try_end_2
    .catch Ljava/lang/InterruptedException; {:try_start_2 .. :try_end_2} :catch_0

    .line 139
    :catchall_0
    move-exception v0

    .line 140
    goto :goto_1

    .line 141
    :catch_0
    move-exception v0

    .line 142
    move-object v15, v0

    .line 143
    sget-object v0, Lcom/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache;->a:Lxhg;

    .line 144
    .line 145
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 146
    .line 147
    .line 148
    move-result-object v9

    .line 149
    const-string v10, "Interrupted when calling updateSerializedProto."

    .line 150
    .line 151
    const-string v11, "com/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache"

    .line 152
    .line 153
    const-string v12, "putSerializedData"

    .line 154
    .line 155
    const/16 v13, 0x2a2

    .line 156
    .line 157
    invoke-static/range {v9 .. v15}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 158
    .line 159
    .line 160
    goto :goto_2

    .line 161
    :cond_2
    sget-object v0, Lcom/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache;->a:Lxhg;

    .line 162
    .line 163
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 164
    .line 165
    .line 166
    move-result-object v0

    .line 167
    check-cast v0, Lxhd;

    .line 168
    .line 169
    const-string v1, "com/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache"

    .line 170
    .line 171
    const-string v2, "putSerializedData"

    .line 172
    .line 173
    const/16 v3, 0x2a6

    .line 174
    .line 175
    invoke-interface {v0, v1, v2, v3, v14}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 176
    .line 177
    .line 178
    move-result-object v0

    .line 179
    check-cast v0, Lxhd;

    .line 180
    .line 181
    invoke-virtual {v4}, Ljava/util/concurrent/atomic/AtomicBoolean;->get()Z

    .line 182
    .line 183
    .line 184
    move-result v1

    .line 185
    invoke-static {v1}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 186
    .line 187
    .line 188
    move-result-object v1

    .line 189
    const-string v2, "Return with %s"

    .line 190
    .line 191
    invoke-interface {v0, v2, v1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 192
    .line 193
    .line 194
    invoke-virtual {v4}, Ljava/util/concurrent/atomic/AtomicBoolean;->get()Z

    .line 195
    .line 196
    .line 197
    move-result v7

    .line 198
    :goto_2
    return v7
.end method

.method public putSerializedDataAsync(J[B)Z
    .locals 6

    .line 1
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache;->h:Lj$/util/concurrent/ConcurrentHashMap;

    .line 2
    .line 3
    invoke-static {p1, p2}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 4
    .line 5
    .line 6
    move-result-object v1

    .line 7
    invoke-virtual {v0, v1}, Lj$/util/concurrent/ConcurrentHashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    check-cast v0, Lsij;

    .line 12
    .line 13
    const-string v1, "putSerializedDataAsync"

    .line 14
    .line 15
    const-string v2, "com/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache"

    .line 16
    .line 17
    const/4 v3, 0x0

    .line 18
    const-string v4, "UserFeatureCache.java"

    .line 19
    .line 20
    if-nez v0, :cond_0

    .line 21
    .line 22
    sget-object p0, Lcom/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache;->a:Lxhg;

    .line 23
    .line 24
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 25
    .line 26
    .line 27
    move-result-object p0

    .line 28
    check-cast p0, Lxhd;

    .line 29
    .line 30
    const/16 p3, 0x2eb

    .line 31
    .line 32
    invoke-interface {p0, v2, v1, p3, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 33
    .line 34
    .line 35
    move-result-object p0

    .line 36
    check-cast p0, Lxhd;

    .line 37
    .line 38
    const-string p3, "Feature not enabled should not called: %d"

    .line 39
    .line 40
    invoke-interface {p0, p3, p1, p2}, Lxhd;->v(Ljava/lang/String;J)V

    .line 41
    .line 42
    .line 43
    goto :goto_0

    .line 44
    :cond_0
    iget-object v5, p0, Lcom/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache;->b:Lshi;

    .line 45
    .line 46
    if-nez v5, :cond_1

    .line 47
    .line 48
    sget-object p0, Lcom/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache;->a:Lxhg;

    .line 49
    .line 50
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 51
    .line 52
    .line 53
    move-result-object p0

    .line 54
    check-cast p0, Lxhd;

    .line 55
    .line 56
    const/16 p1, 0x2f1

    .line 57
    .line 58
    invoke-interface {p0, v2, v1, p1, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 59
    .line 60
    .line 61
    move-result-object p0

    .line 62
    check-cast p0, Lxhd;

    .line 63
    .line 64
    const-string p1, "featureIdHelper not initialized."

    .line 65
    .line 66
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 67
    .line 68
    .line 69
    goto :goto_0

    .line 70
    :cond_1
    invoke-virtual {v5, p1, p2}, Lshi;->c(J)Lshh;

    .line 71
    .line 72
    .line 73
    move-result-object v5

    .line 74
    iget v5, v5, Lshh;->a:I

    .line 75
    .line 76
    invoke-static {v5}, Lcom/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache;->y(I)Z

    .line 77
    .line 78
    .line 79
    move-result v5

    .line 80
    if-nez v5, :cond_2

    .line 81
    .line 82
    sget-object p0, Lcom/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache;->a:Lxhg;

    .line 83
    .line 84
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 85
    .line 86
    .line 87
    move-result-object p0

    .line 88
    check-cast p0, Lxhd;

    .line 89
    .line 90
    const/16 p3, 0x2f6

    .line 91
    .line 92
    invoke-interface {p0, v2, v1, p3, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 93
    .line 94
    .line 95
    move-result-object p0

    .line 96
    check-cast p0, Lxhd;

    .line 97
    .line 98
    const-string p3, "Invalid feature id: %s"

    .line 99
    .line 100
    invoke-interface {p0, p3, p1, p2}, Lxhd;->v(Ljava/lang/String;J)V

    .line 101
    .line 102
    .line 103
    goto :goto_0

    .line 104
    :cond_2
    new-instance v1, Lreg;

    .line 105
    .line 106
    const/16 v2, 0xd

    .line 107
    .line 108
    invoke-direct {v1, p3, v2}, Lreg;-><init>(Ljava/lang/Object;I)V

    .line 109
    .line 110
    .line 111
    new-instance p3, Lsjh;

    .line 112
    .line 113
    invoke-direct {p3, p0, p1, p2, v3}, Lsjh;-><init>(Lcom/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache;JI)V

    .line 114
    .line 115
    .line 116
    invoke-virtual {v0, v1, p3}, Lsij;->c(Lwqz;Lybn;)V

    .line 117
    .line 118
    .line 119
    const/4 v3, 0x1

    .line 120
    :goto_0
    return v3
.end method

.method public final synthetic q([BJJ)[B
    .locals 7

    .line 1
    const/4 v5, 0x0

    .line 2
    move-object v2, p1

    .line 3
    move-wide v3, p2

    .line 4
    move-wide v0, p4

    .line 5
    :try_start_0
    invoke-static/range {v0 .. v5}, Lcom/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache;->nativeUpdate(J[BJZ)[B

    .line 6
    .line 7
    .line 8
    move-result-object p0
    :try_end_0
    .catch Ljava/lang/UnsatisfiedLinkError; {:try_start_0 .. :try_end_0} :catch_0

    .line 9
    return-object p0

    .line 10
    :catch_0
    move-exception v0

    .line 11
    move-object v6, v0

    .line 12
    sget-object p1, Lcom/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache;->a:Lxhg;

    .line 13
    .line 14
    invoke-virtual {p1}, Lxgw;->c()Lxhu;

    .line 15
    .line 16
    .line 17
    move-result-object v0

    .line 18
    const/16 v4, 0x2d2

    .line 19
    .line 20
    const-string v5, "UserFeatureCache.java"

    .line 21
    .line 22
    const-string v1, "Shared library not loaded."

    .line 23
    .line 24
    const-string v2, "com/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache"

    .line 25
    .line 26
    const-string v3, "updateSerializedDataAsync"

    .line 27
    .line 28
    invoke-static/range {v0 .. v6}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 29
    .line 30
    .line 31
    iget-object p0, p0, Lcom/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache;->g:Lqhw;

    .line 32
    .line 33
    sget-object p1, Lsjo;->a:Lsjo;

    .line 34
    .line 35
    const/4 p2, 0x0

    .line 36
    new-array p3, p2, [Ljava/lang/Object;

    .line 37
    .line 38
    invoke-interface {p0, p1, p3}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 39
    .line 40
    .line 41
    new-array p0, p2, [B

    .line 42
    .line 43
    return-object p0
.end method

.method public final r()V
    .locals 8

    .line 1
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache;->m()V

    .line 2
    .line 3
    .line 4
    sget-object v0, Lcom/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache;->a:Lxhg;

    .line 5
    .line 6
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 7
    .line 8
    .line 9
    move-result-object v1

    .line 10
    check-cast v1, Lxhd;

    .line 11
    .line 12
    const/16 v2, 0x97

    .line 13
    .line 14
    const-string v3, "com/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache"

    .line 15
    .line 16
    const-string v4, "cleanUp"

    .line 17
    .line 18
    const-string v5, "UserFeatureCache.java"

    .line 19
    .line 20
    invoke-interface {v1, v3, v4, v2, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 21
    .line 22
    .line 23
    move-result-object v1

    .line 24
    check-cast v1, Lxhd;

    .line 25
    .line 26
    const-string v2, "cleanUp synchronously."

    .line 27
    .line 28
    invoke-interface {v1, v2}, Lxhd;->t(Ljava/lang/String;)V

    .line 29
    .line 30
    .line 31
    iget-object v1, p0, Lcom/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache;->h:Lj$/util/concurrent/ConcurrentHashMap;

    .line 32
    .line 33
    invoke-virtual {v1}, Lj$/util/concurrent/ConcurrentHashMap;->keySet()Ljava/util/Set;

    .line 34
    .line 35
    .line 36
    move-result-object v1

    .line 37
    invoke-interface {v1}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 38
    .line 39
    .line 40
    move-result-object v1

    .line 41
    :goto_0
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    .line 42
    .line 43
    .line 44
    move-result v2

    .line 45
    if-eqz v2, :cond_0

    .line 46
    .line 47
    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 48
    .line 49
    .line 50
    move-result-object v2

    .line 51
    check-cast v2, Ljava/lang/Long;

    .line 52
    .line 53
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 54
    .line 55
    .line 56
    move-result-object v6

    .line 57
    check-cast v6, Lxhd;

    .line 58
    .line 59
    const/16 v7, 0x99

    .line 60
    .line 61
    invoke-interface {v6, v3, v4, v7, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 62
    .line 63
    .line 64
    move-result-object v6

    .line 65
    check-cast v6, Lxhd;

    .line 66
    .line 67
    const-string v7, "cleanUp feature id: %d"

    .line 68
    .line 69
    invoke-interface {v6, v7, v2}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 70
    .line 71
    .line 72
    invoke-virtual {v2}, Ljava/lang/Long;->longValue()J

    .line 73
    .line 74
    .line 75
    move-result-wide v6

    .line 76
    sget-object v2, Lnih;->a:[B

    .line 77
    .line 78
    invoke-virtual {p0, v6, v7, v2}, Lcom/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache;->putSerializedData(J[B)Z

    .line 79
    .line 80
    .line 81
    goto :goto_0

    .line 82
    :cond_0
    return-void
.end method

.method final s(Lsji;Ljava/lang/Class;)Lsij;
    .locals 7

    .line 1
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache;->b:Lshi;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    const-string v2, "getStore"

    .line 5
    .line 6
    const-string v3, "com/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache"

    .line 7
    .line 8
    const-string v4, "UserFeatureCache.java"

    .line 9
    .line 10
    if-nez v0, :cond_0

    .line 11
    .line 12
    sget-object p0, Lcom/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache;->a:Lxhg;

    .line 13
    .line 14
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 15
    .line 16
    .line 17
    move-result-object p0

    .line 18
    check-cast p0, Lxhd;

    .line 19
    .line 20
    const/16 p1, 0x3a6

    .line 21
    .line 22
    invoke-interface {p0, v3, v2, p1, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 23
    .line 24
    .line 25
    move-result-object p0

    .line 26
    check-cast p0, Lxhd;

    .line 27
    .line 28
    const-string p1, "featureIdHelper not initialized."

    .line 29
    .line 30
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 31
    .line 32
    .line 33
    goto :goto_0

    .line 34
    :cond_0
    const-string v5, ""

    .line 35
    .line 36
    invoke-virtual {v0, p1, v5}, Lshi;->b(Lsji;Ljava/lang/String;)J

    .line 37
    .line 38
    .line 39
    move-result-wide v5

    .line 40
    iget-object p0, p0, Lcom/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache;->h:Lj$/util/concurrent/ConcurrentHashMap;

    .line 41
    .line 42
    invoke-static {v5, v6}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 43
    .line 44
    .line 45
    move-result-object p1

    .line 46
    invoke-virtual {p0, p1}, Lj$/util/concurrent/ConcurrentHashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 47
    .line 48
    .line 49
    move-result-object p0

    .line 50
    check-cast p0, Lsij;

    .line 51
    .line 52
    if-eqz p0, :cond_1

    .line 53
    .line 54
    invoke-virtual {p0}, Lsij;->a()Laayi;

    .line 55
    .line 56
    .line 57
    move-result-object p1

    .line 58
    invoke-virtual {p1}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 59
    .line 60
    .line 61
    move-result-object p1

    .line 62
    invoke-virtual {p2, p1}, Ljava/lang/Object;->equals(Ljava/lang/Object;)Z

    .line 63
    .line 64
    .line 65
    move-result p1

    .line 66
    if-eqz p1, :cond_1

    .line 67
    .line 68
    move-object v1, p0

    .line 69
    goto :goto_0

    .line 70
    :cond_1
    sget-object p0, Lcom/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache;->a:Lxhg;

    .line 71
    .line 72
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 73
    .line 74
    .line 75
    move-result-object p0

    .line 76
    check-cast p0, Lxhd;

    .line 77
    .line 78
    const/16 p1, 0x3ac

    .line 79
    .line 80
    invoke-interface {p0, v3, v2, p1, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 81
    .line 82
    .line 83
    move-result-object p0

    .line 84
    check-cast p0, Lxhd;

    .line 85
    .line 86
    invoke-virtual {p2}, Ljava/lang/Class;->getCanonicalName()Ljava/lang/String;

    .line 87
    .line 88
    .line 89
    move-result-object p1

    .line 90
    const-string p2, "Wrong feature id provided %s for protobuf %s."

    .line 91
    .line 92
    invoke-interface {p0, p2, v5, v6, p1}, Lxhd;->E(Ljava/lang/String;JLjava/lang/Object;)V

    .line 93
    .line 94
    .line 95
    :goto_0
    return-object v1
.end method

.method public final synthetic supportDumpOnWorkerThread()Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return p0
.end method

.method public final t(Lsji;Ljava/lang/Class;Lwqz;)V
    .locals 6

    .line 1
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache;->b:Lshi;

    .line 2
    .line 3
    const-string v1, "updateProto"

    .line 4
    .line 5
    const-string v2, "com/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache"

    .line 6
    .line 7
    const-string v3, "UserFeatureCache.java"

    .line 8
    .line 9
    if-nez v0, :cond_0

    .line 10
    .line 11
    sget-object p0, Lcom/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache;->a:Lxhg;

    .line 12
    .line 13
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 14
    .line 15
    .line 16
    move-result-object p0

    .line 17
    check-cast p0, Lxhd;

    .line 18
    .line 19
    const/16 p1, 0x376

    .line 20
    .line 21
    invoke-interface {p0, v2, v1, p1, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 22
    .line 23
    .line 24
    move-result-object p0

    .line 25
    check-cast p0, Lxhd;

    .line 26
    .line 27
    const-string p1, "featureIdHelper not initialized."

    .line 28
    .line 29
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 30
    .line 31
    .line 32
    goto :goto_0

    .line 33
    :cond_0
    const-string v4, ""

    .line 34
    .line 35
    invoke-virtual {v0, p1, v4}, Lshi;->b(Lsji;Ljava/lang/String;)J

    .line 36
    .line 37
    .line 38
    move-result-wide v4

    .line 39
    invoke-static {p1, p2}, Lskc;->a(Lsji;Ljava/lang/Class;)Z

    .line 40
    .line 41
    .line 42
    move-result v0

    .line 43
    if-eqz v0, :cond_2

    .line 44
    .line 45
    invoke-virtual {p0, p1, p2}, Lcom/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache;->s(Lsji;Ljava/lang/Class;)Lsij;

    .line 46
    .line 47
    .line 48
    move-result-object p0

    .line 49
    if-nez p0, :cond_1

    .line 50
    .line 51
    sget-object p0, Lcom/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache;->a:Lxhg;

    .line 52
    .line 53
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 54
    .line 55
    .line 56
    move-result-object p0

    .line 57
    check-cast p0, Lxhd;

    .line 58
    .line 59
    const/16 p1, 0x381

    .line 60
    .line 61
    invoke-interface {p0, v2, v1, p1, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 62
    .line 63
    .line 64
    move-result-object p0

    .line 65
    check-cast p0, Lxhd;

    .line 66
    .line 67
    const-string p1, "Feature not enabled should not called: %d"

    .line 68
    .line 69
    invoke-interface {p0, p1, v4, v5}, Lxhd;->v(Ljava/lang/String;J)V

    .line 70
    .line 71
    .line 72
    goto :goto_0

    .line 73
    :cond_1
    const/4 p1, 0x0

    .line 74
    invoke-virtual {p0, p3, p1}, Lsij;->b(Lwqz;Lybn;)V

    .line 75
    .line 76
    .line 77
    :cond_2
    :goto_0
    return-void
.end method

.method public updateSerializedDataAsync(JJ)V
    .locals 8

    .line 1
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache;->h:Lj$/util/concurrent/ConcurrentHashMap;

    .line 2
    .line 3
    invoke-static {p1, p2}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 4
    .line 5
    .line 6
    move-result-object v1

    .line 7
    invoke-virtual {v0, v1}, Lj$/util/concurrent/ConcurrentHashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    check-cast v0, Lsij;

    .line 12
    .line 13
    const-string v1, "updateSerializedDataAsync"

    .line 14
    .line 15
    const-string v2, "com/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache"

    .line 16
    .line 17
    const-string v3, "UserFeatureCache.java"

    .line 18
    .line 19
    if-nez v0, :cond_0

    .line 20
    .line 21
    sget-object p0, Lcom/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache;->a:Lxhg;

    .line 22
    .line 23
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 24
    .line 25
    .line 26
    move-result-object p0

    .line 27
    check-cast p0, Lxhd;

    .line 28
    .line 29
    const/16 p3, 0x2af

    .line 30
    .line 31
    invoke-interface {p0, v2, v1, p3, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 32
    .line 33
    .line 34
    move-result-object p0

    .line 35
    check-cast p0, Lxhd;

    .line 36
    .line 37
    const-string p3, "Feature not enabled should not called: %d"

    .line 38
    .line 39
    invoke-interface {p0, p3, p1, p2}, Lxhd;->v(Ljava/lang/String;J)V

    .line 40
    .line 41
    .line 42
    goto :goto_0

    .line 43
    :cond_0
    iget-object v4, p0, Lcom/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache;->b:Lshi;

    .line 44
    .line 45
    if-nez v4, :cond_1

    .line 46
    .line 47
    sget-object p0, Lcom/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache;->a:Lxhg;

    .line 48
    .line 49
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 50
    .line 51
    .line 52
    move-result-object p0

    .line 53
    check-cast p0, Lxhd;

    .line 54
    .line 55
    const/16 p1, 0x2b5

    .line 56
    .line 57
    invoke-interface {p0, v2, v1, p1, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 58
    .line 59
    .line 60
    move-result-object p0

    .line 61
    check-cast p0, Lxhd;

    .line 62
    .line 63
    const-string p1, "featureIdHelper not initialized."

    .line 64
    .line 65
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 66
    .line 67
    .line 68
    goto :goto_0

    .line 69
    :cond_1
    invoke-virtual {v4, p1, p2}, Lshi;->c(J)Lshh;

    .line 70
    .line 71
    .line 72
    move-result-object v4

    .line 73
    iget v4, v4, Lshh;->a:I

    .line 74
    .line 75
    invoke-static {v4}, Lcom/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache;->y(I)Z

    .line 76
    .line 77
    .line 78
    move-result v4

    .line 79
    if-nez v4, :cond_2

    .line 80
    .line 81
    sget-object v0, Lcom/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache;->a:Lxhg;

    .line 82
    .line 83
    invoke-virtual {v0}, Lxgw;->c()Lxhu;

    .line 84
    .line 85
    .line 86
    move-result-object v0

    .line 87
    check-cast v0, Lxhd;

    .line 88
    .line 89
    const/16 v4, 0x2b9

    .line 90
    .line 91
    invoke-interface {v0, v2, v1, v4, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 92
    .line 93
    .line 94
    move-result-object v0

    .line 95
    check-cast v0, Lxhd;

    .line 96
    .line 97
    const-string v1, "Invalid feature id: %s"

    .line 98
    .line 99
    invoke-interface {v0, v1, p1, p2}, Lxhd;->v(Ljava/lang/String;J)V

    .line 100
    .line 101
    .line 102
    iget-object p1, p0, Lcom/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache;->c:Lnka;

    .line 103
    .line 104
    new-instance p2, Lsjf;

    .line 105
    .line 106
    invoke-direct {p2, p0, p3, p4}, Lsjf;-><init>(Lcom/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache;J)V

    .line 107
    .line 108
    .line 109
    invoke-virtual {p1, p2}, Lnka;->b(Lnju;)V

    .line 110
    .line 111
    .line 112
    goto :goto_0

    .line 113
    :cond_2
    new-instance v1, Lhzg;

    .line 114
    .line 115
    const/4 v2, 0x4

    .line 116
    invoke-direct {v1, p0, p3, p4, v2}, Lhzg;-><init>(Ljava/lang/Object;JI)V

    .line 117
    .line 118
    .line 119
    new-instance v2, Lsjh;

    .line 120
    .line 121
    const/4 v6, 0x1

    .line 122
    const/4 v7, 0x0

    .line 123
    move-object v3, p0

    .line 124
    move-wide v4, p1

    .line 125
    invoke-direct/range {v2 .. v7}, Lsjh;-><init>(Lcom/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache;JI[B)V

    .line 126
    .line 127
    .line 128
    invoke-virtual {v0, v1, v2}, Lsij;->c(Lwqz;Lybn;)V

    .line 129
    .line 130
    .line 131
    :goto_0
    return-void
.end method
