.class public final Ljgd;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljfv;
.implements Ljwt;


# static fields
.field public static final a:Lxhg;


# instance fields
.field public final b:Lmph;

.field public final c:Lj$/util/Optional;

.field public final d:Ljava/util/Map;

.field public final e:Lqhw;

.field public volatile f:Lorm;

.field public final g:Ljfy;

.field private final h:Lycf;

.field private final i:Lqco;

.field private j:Lorm;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/search/emoji/search/embedding/impl/EmojiEmbeddingIndexModuleImpl"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Ljgd;->a:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Lycf;Lmph;Lqhw;Lj$/util/Optional;Ljfy;)V
    .locals 2

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Ljgc;

    .line 5
    .line 6
    invoke-direct {v0, p0}, Ljgc;-><init>(Ljgd;)V

    .line 7
    .line 8
    .line 9
    iput-object v0, p0, Ljgd;->i:Lqco;

    .line 10
    .line 11
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 12
    .line 13
    const-string v1, "Not initialized"

    .line 14
    .line 15
    invoke-direct {v0, v1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 16
    .line 17
    .line 18
    invoke-static {v0}, Lorm;->k(Ljava/lang/Throwable;)Lorm;

    .line 19
    .line 20
    .line 21
    move-result-object v0

    .line 22
    iput-object v0, p0, Ljgd;->f:Lorm;

    .line 23
    .line 24
    iput-object p1, p0, Ljgd;->h:Lycf;

    .line 25
    .line 26
    iput-object p2, p0, Ljgd;->b:Lmph;

    .line 27
    .line 28
    iput-object p3, p0, Ljgd;->e:Lqhw;

    .line 29
    .line 30
    iput-object p4, p0, Ljgd;->c:Lj$/util/Optional;

    .line 31
    .line 32
    iput-object p5, p0, Ljgd;->g:Ljfy;

    .line 33
    .line 34
    new-instance p1, Lskn;

    .line 35
    .line 36
    invoke-direct {p1}, Lskn;-><init>()V

    .line 37
    .line 38
    .line 39
    sget-object p2, Ljfz;->d:Lomh;

    .line 40
    .line 41
    invoke-interface {p2}, Lomh;->g()Ljava/lang/Object;

    .line 42
    .line 43
    .line 44
    move-result-object p2

    .line 45
    check-cast p2, Ljava/lang/Long;

    .line 46
    .line 47
    invoke-virtual {p2}, Ljava/lang/Long;->intValue()I

    .line 48
    .line 49
    .line 50
    move-result p2

    .line 51
    iput p2, p1, Lskn;->a:I

    .line 52
    .line 53
    invoke-virtual {p1}, Lskn;->b()V

    .line 54
    .line 55
    .line 56
    invoke-virtual {p1}, Lskn;->c()V

    .line 57
    .line 58
    .line 59
    invoke-virtual {p1}, Lskn;->a()Lsko;

    .line 60
    .line 61
    .line 62
    move-result-object p1

    .line 63
    invoke-static {p1}, Lj$/util/DesugarCollections;->synchronizedMap(Ljava/util/Map;)Ljava/util/Map;

    .line 64
    .line 65
    .line 66
    move-result-object p1

    .line 67
    iput-object p1, p0, Ljgd;->d:Ljava/util/Map;

    .line 68
    .line 69
    return-void
.end method

.method private final declared-synchronized e(Lyxa;)V
    .locals 8

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    iget-object v0, p0, Ljgd;->e:Lqhw;

    .line 3
    .line 4
    const-string v1, "EmojiEmbeddingIndex.Initialize"

    .line 5
    .line 6
    invoke-static {v1}, Lrxk;->a(Ljava/lang/String;)I

    .line 7
    .line 8
    .line 9
    move-result v1

    .line 10
    sget-object v2, Lgyr;->ab:Lgyr;

    .line 11
    .line 12
    invoke-interface {v0, v2}, Lqhw;->e(Lqif;)Lqib;

    .line 13
    .line 14
    .line 15
    move-result-object v0

    .line 16
    sget-object v2, Ljgd;->a:Lxhg;

    .line 17
    .line 18
    invoke-virtual {v2}, Lxgw;->b()Lxhu;

    .line 19
    .line 20
    .line 21
    move-result-object v3

    .line 22
    check-cast v3, Lxhd;

    .line 23
    .line 24
    const-string v4, "com/google/android/apps/inputmethod/libs/search/emoji/search/embedding/impl/EmojiEmbeddingIndexModuleImpl"

    .line 25
    .line 26
    const-string v5, "initializeInternal"

    .line 27
    .line 28
    const-string v6, "EmojiEmbeddingIndexModuleImpl.java"

    .line 29
    .line 30
    const/16 v7, 0x6b

    .line 31
    .line 32
    invoke-interface {v3, v4, v5, v7, v6}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 33
    .line 34
    .line 35
    move-result-object v3

    .line 36
    check-cast v3, Lxhd;

    .line 37
    .line 38
    iget-object v4, p1, Lyxa;->b:Laayf;

    .line 39
    .line 40
    invoke-static {v4}, Lj$/util/DesugarCollections;->unmodifiableMap(Ljava/util/Map;)Ljava/util/Map;

    .line 41
    .line 42
    .line 43
    move-result-object v4

    .line 44
    invoke-interface {v4}, Ljava/util/Map;->size()I

    .line 45
    .line 46
    .line 47
    move-result v4

    .line 48
    const-string v5, "%s: Initializing with %d embeddings"

    .line 49
    .line 50
    const-string v6, "EmojiEmbeddingIndexModuleImpl"

    .line 51
    .line 52
    invoke-interface {v3, v5, v6, v4}, Lxhd;->G(Ljava/lang/String;Ljava/lang/Object;I)V

    .line 53
    .line 54
    .line 55
    iget-object v3, p0, Ljgd;->d:Ljava/util/Map;

    .line 56
    .line 57
    invoke-interface {v3}, Ljava/util/Map;->clear()V

    .line 58
    .line 59
    .line 60
    invoke-virtual {v2}, Lxgw;->b()Lxhu;

    .line 61
    .line 62
    .line 63
    move-result-object v2

    .line 64
    check-cast v2, Lxhd;

    .line 65
    .line 66
    const-string v3, "com/google/android/apps/inputmethod/libs/search/emoji/search/embedding/impl/EmojiEmbeddingIndexModuleImpl"

    .line 67
    .line 68
    const-string v4, "parseTextEmbeddingMap"

    .line 69
    .line 70
    const-string v5, "EmojiEmbeddingIndexModuleImpl.java"

    .line 71
    .line 72
    const/16 v6, 0xb9

    .line 73
    .line 74
    invoke-interface {v2, v3, v4, v6, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 75
    .line 76
    .line 77
    move-result-object v2

    .line 78
    check-cast v2, Lxhd;

    .line 79
    .line 80
    iget-object v3, p1, Lyxa;->b:Laayf;

    .line 81
    .line 82
    invoke-static {v3}, Lj$/util/DesugarCollections;->unmodifiableMap(Ljava/util/Map;)Ljava/util/Map;

    .line 83
    .line 84
    .line 85
    move-result-object v3

    .line 86
    invoke-interface {v3}, Ljava/util/Map;->size()I

    .line 87
    .line 88
    .line 89
    move-result v3

    .line 90
    const-string v4, "%s: Parsing text embedding map with %d embeddings"

    .line 91
    .line 92
    const-string v5, "EmojiEmbeddingIndexModuleImpl"

    .line 93
    .line 94
    invoke-interface {v2, v4, v5, v3}, Lxhd;->G(Ljava/lang/String;Ljava/lang/Object;I)V

    .line 95
    .line 96
    .line 97
    new-instance v2, Ljava/util/ArrayList;

    .line 98
    .line 99
    invoke-direct {v2}, Ljava/util/ArrayList;-><init>()V

    .line 100
    .line 101
    .line 102
    iget-object p1, p1, Lyxa;->b:Laayf;

    .line 103
    .line 104
    invoke-static {p1}, Lj$/util/DesugarCollections;->unmodifiableMap(Ljava/util/Map;)Ljava/util/Map;

    .line 105
    .line 106
    .line 107
    move-result-object p1

    .line 108
    invoke-interface {p1}, Ljava/util/Map;->entrySet()Ljava/util/Set;

    .line 109
    .line 110
    .line 111
    move-result-object p1

    .line 112
    invoke-interface {p1}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 113
    .line 114
    .line 115
    move-result-object p1

    .line 116
    :goto_0
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 117
    .line 118
    .line 119
    move-result v3

    .line 120
    if-eqz v3, :cond_0

    .line 121
    .line 122
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 123
    .line 124
    .line 125
    move-result-object v3

    .line 126
    check-cast v3, Ljava/util/Map$Entry;

    .line 127
    .line 128
    new-instance v4, Ljfw;

    .line 129
    .line 130
    invoke-interface {v3}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 131
    .line 132
    .line 133
    move-result-object v5

    .line 134
    check-cast v5, Ljava/lang/String;

    .line 135
    .line 136
    invoke-interface {v3}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 137
    .line 138
    .line 139
    move-result-object v3

    .line 140
    check-cast v3, Lywz;

    .line 141
    .line 142
    iget-object v3, v3, Lywz;->b:Laaxk;

    .line 143
    .line 144
    invoke-static {v3}, Lswv;->g(Ljava/util/Collection;)[F

    .line 145
    .line 146
    .line 147
    move-result-object v3

    .line 148
    invoke-direct {v4, v5, v3}, Ljfw;-><init>(Ljava/lang/String;[F)V

    .line 149
    .line 150
    .line 151
    invoke-interface {v2, v4}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 152
    .line 153
    .line 154
    goto :goto_0

    .line 155
    :cond_0
    invoke-static {v2}, Lwyx;->n(Ljava/util/Collection;)Lwyx;

    .line 156
    .line 157
    .line 158
    move-result-object p1

    .line 159
    invoke-interface {v0}, Lqib;->b()V

    .line 160
    .line 161
    .line 162
    invoke-static {p1}, Lorm;->l(Ljava/lang/Object;)Lorm;

    .line 163
    .line 164
    .line 165
    move-result-object p1

    .line 166
    iput-object p1, p0, Ljgd;->f:Lorm;

    .line 167
    .line 168
    const-string p1, "EmojiEmbeddingIndex.Initialize"

    .line 169
    .line 170
    invoke-static {p1, v1}, Lrxk;->c(Ljava/lang/String;I)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 171
    .line 172
    .line 173
    monitor-exit p0

    .line 174
    return-void

    .line 175
    :goto_1
    :try_start_1
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 176
    throw p1

    .line 177
    :catchall_0
    move-exception p1

    .line 178
    goto :goto_1
.end method


# virtual methods
.method public final a([FIF)Lorm;
    .locals 10

    .line 1
    iget-object v5, p0, Ljgd;->f:Lorm;

    .line 2
    .line 3
    if-nez v5, :cond_0

    .line 4
    .line 5
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 6
    .line 7
    const-string p1, "Emoji embedding index is not ready."

    .line 8
    .line 9
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 10
    .line 11
    .line 12
    invoke-static {p0}, Lorm;->k(Ljava/lang/Throwable;)Lorm;

    .line 13
    .line 14
    .line 15
    move-result-object p0

    .line 16
    goto :goto_0

    .line 17
    :cond_0
    new-instance v6, Ljwk;

    .line 18
    .line 19
    const/4 v7, 0x0

    .line 20
    invoke-direct {v6, p1, p2, p3, v7}, Ljwm;-><init>([FIFI)V

    .line 21
    .line 22
    .line 23
    iget-object v0, p0, Ljgd;->d:Ljava/util/Map;

    .line 24
    .line 25
    invoke-interface {v0, v6}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 26
    .line 27
    .line 28
    move-result-object v0

    .line 29
    check-cast v0, Lwyx;

    .line 30
    .line 31
    iget-object v1, p0, Ljgd;->e:Lqhw;

    .line 32
    .line 33
    const/4 v8, 0x1

    .line 34
    if-eqz v0, :cond_1

    .line 35
    .line 36
    sget-object p0, Lgyq;->v:Lgyq;

    .line 37
    .line 38
    new-array p1, v8, [Ljava/lang/Object;

    .line 39
    .line 40
    sget-object p2, Lgyd;->a:Lgyd;

    .line 41
    .line 42
    aput-object p2, p1, v7

    .line 43
    .line 44
    invoke-interface {v1, p0, p1}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 45
    .line 46
    .line 47
    invoke-static {v0}, Lorm;->l(Ljava/lang/Object;)Lorm;

    .line 48
    .line 49
    .line 50
    move-result-object p0

    .line 51
    goto :goto_0

    .line 52
    :cond_1
    sget-object v0, Lgyq;->w:Lgyq;

    .line 53
    .line 54
    new-array v2, v8, [Ljava/lang/Object;

    .line 55
    .line 56
    sget-object v3, Lgyd;->a:Lgyd;

    .line 57
    .line 58
    aput-object v3, v2, v7

    .line 59
    .line 60
    invoke-interface {v1, v0, v2}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 61
    .line 62
    .line 63
    const-string v0, "EmojiEmbeddingIndex.FindNearestNeighbors"

    .line 64
    .line 65
    invoke-static {v0}, Lrxk;->a(Ljava/lang/String;)I

    .line 66
    .line 67
    .line 68
    move-result v9

    .line 69
    new-instance v0, Ljga;

    .line 70
    .line 71
    move-object v1, p0

    .line 72
    move-object v2, p1

    .line 73
    move v3, p2

    .line 74
    move v4, p3

    .line 75
    invoke-direct/range {v0 .. v6}, Ljga;-><init>(Ljgd;[FIFLorm;Ljwm;)V

    .line 76
    .line 77
    .line 78
    iget-object p0, v1, Ljgd;->h:Lycf;

    .line 79
    .line 80
    invoke-virtual {v5, v0, p0}, Lorm;->s(Lwqz;Ljava/util/concurrent/Executor;)Lorm;

    .line 81
    .line 82
    .line 83
    move-result-object p0

    .line 84
    new-instance p1, Ljgb;

    .line 85
    .line 86
    invoke-direct {p1, v9, v8}, Ljgb;-><init>(II)V

    .line 87
    .line 88
    .line 89
    new-instance p2, Ljgb;

    .line 90
    .line 91
    invoke-direct {p2, v9, v7}, Ljgb;-><init>(II)V

    .line 92
    .line 93
    .line 94
    sget-object p3, Lyav;->a:Lyav;

    .line 95
    .line 96
    invoke-virtual {p0, p1, p2, p3}, Lorm;->G(Ljava/util/function/Consumer;Ljava/util/function/Consumer;Ljava/util/concurrent/Executor;)V

    .line 97
    .line 98
    .line 99
    :goto_0
    return-object p0
.end method

.method public final b()Z
    .locals 1

    .line 1
    iget-object p0, p0, Ljgd;->f:Lorm;

    .line 2
    .line 3
    invoke-static {p0}, Lory;->e(Ljava/util/concurrent/Future;)Z

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    if-eqz v0, :cond_0

    .line 8
    .line 9
    sget-object v0, Lxed;->a:Lwyx;

    .line 10
    .line 11
    invoke-virtual {p0, v0}, Lorm;->z(Ljava/lang/Object;)Ljava/lang/Object;

    .line 12
    .line 13
    .line 14
    move-result-object p0

    .line 15
    check-cast p0, Lwyx;

    .line 16
    .line 17
    invoke-virtual {p0}, Lwyx;->isEmpty()Z

    .line 18
    .line 19
    .line 20
    move-result p0

    .line 21
    if-nez p0, :cond_0

    .line 22
    .line 23
    const/4 p0, 0x1

    .line 24
    goto :goto_0

    .line 25
    :cond_0
    const/4 p0, 0x0

    .line 26
    :goto_0
    return p0
.end method

.method public final c(Lyxa;)V
    .locals 5

    .line 1
    sget-object v0, Ljgd;->a:Lxhg;

    .line 2
    .line 3
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, Lxhd;

    .line 8
    .line 9
    const/16 v1, 0xe2

    .line 10
    .line 11
    const-string v2, "EmojiEmbeddingIndexModuleImpl.java"

    .line 12
    .line 13
    const-string v3, "com/google/android/apps/inputmethod/libs/search/emoji/search/embedding/impl/EmojiEmbeddingIndexModuleImpl"

    .line 14
    .line 15
    const-string v4, "onIndexDataAvailable"

    .line 16
    .line 17
    invoke-interface {v0, v3, v4, v1, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 18
    .line 19
    .line 20
    move-result-object v0

    .line 21
    check-cast v0, Lxhd;

    .line 22
    .line 23
    const-string v1, "%s: onIndexDataAvailable, start initializing"

    .line 24
    .line 25
    const-string v2, "EmojiEmbeddingIndexModuleImpl"

    .line 26
    .line 27
    invoke-interface {v0, v1, v2}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 28
    .line 29
    .line 30
    invoke-direct {p0, p1}, Ljgd;->e(Lyxa;)V

    .line 31
    .line 32
    .line 33
    return-void
.end method

.method public final bridge synthetic d(Ljava/lang/Object;)V
    .locals 0

    .line 1
    check-cast p1, Lyxa;

    .line 2
    .line 3
    invoke-virtual {p0, p1}, Ljgd;->c(Lyxa;)V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final synthetic dump(Landroid/util/Printer;Z)V
    .locals 0

    .line 1
    return-void
.end method

.method public final synthetic dump(Loby;Landroid/util/Printer;Z)V
    .locals 0

    .line 2
    return-void
.end method

.method public final gb(Landroid/content/Context;Lqkv;)V
    .locals 3

    .line 1
    const-string p1, "EmojiEmbeddingIndexModuleImpl.onCreate"

    .line 2
    .line 3
    invoke-static {p1}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    const-string p1, "EmojiEmbeddingIndexModuleImpl.java"

    .line 7
    .line 8
    :try_start_0
    sget-object p2, Ljgd;->a:Lxhg;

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
    const-string v0, "com/google/android/apps/inputmethod/libs/search/emoji/search/embedding/impl/EmojiEmbeddingIndexModuleImpl"

    .line 17
    .line 18
    const-string v1, "onCreate"

    .line 19
    .line 20
    const/16 v2, 0xc9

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
    const-string p2, "%s: onCreate"

    .line 29
    .line 30
    const-string v0, "EmojiEmbeddingIndexModuleImpl"

    .line 31
    .line 32
    invoke-interface {p1, p2, v0}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 33
    .line 34
    .line 35
    iget-object p1, p0, Ljgd;->i:Lqco;

    .line 36
    .line 37
    iget-object p2, p0, Ljgd;->h:Lycf;

    .line 38
    .line 39
    invoke-virtual {p1, p2}, Lqco;->d(Ljava/util/concurrent/Executor;)V

    .line 40
    .line 41
    .line 42
    sget-object p1, Ljfz;->e:Lomh;

    .line 43
    .line 44
    invoke-interface {p1}, Lomh;->g()Ljava/lang/Object;

    .line 45
    .line 46
    .line 47
    move-result-object p1

    .line 48
    check-cast p1, Ljava/lang/Long;

    .line 49
    .line 50
    invoke-virtual {p1}, Ljava/lang/Long;->longValue()J

    .line 51
    .line 52
    .line 53
    move-result-wide v0

    .line 54
    new-instance p1, Liup;

    .line 55
    .line 56
    const/16 v2, 0xf

    .line 57
    .line 58
    invoke-direct {p1, p0, v2}, Liup;-><init>(Ljava/lang/Object;I)V

    .line 59
    .line 60
    .line 61
    sget-object v2, Ljava/util/concurrent/TimeUnit;->MILLISECONDS:Ljava/util/concurrent/TimeUnit;

    .line 62
    .line 63
    invoke-interface {p2, p1, v0, v1, v2}, Lycf;->a(Ljava/lang/Runnable;JLjava/util/concurrent/TimeUnit;)Lycd;

    .line 64
    .line 65
    .line 66
    move-result-object p1

    .line 67
    invoke-static {p1}, Lorm;->i(Lycb;)Lorm;

    .line 68
    .line 69
    .line 70
    move-result-object p1

    .line 71
    invoke-virtual {p1}, Lorm;->r()Lorm;

    .line 72
    .line 73
    .line 74
    move-result-object p1

    .line 75
    iput-object p1, p0, Ljgd;->j:Lorm;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 76
    .line 77
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 78
    .line 79
    .line 80
    return-void

    .line 81
    :catchall_0
    move-exception p0

    .line 82
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 83
    .line 84
    .line 85
    throw p0
.end method

.method public final gc()V
    .locals 2

    .line 1
    const-string v0, "EmojiEmbeddingIndexModuleImpl.onDestroy"

    .line 2
    .line 3
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    :try_start_0
    iget-object v0, p0, Ljgd;->d:Ljava/util/Map;

    .line 7
    .line 8
    invoke-interface {v0}, Ljava/util/Map;->clear()V

    .line 9
    .line 10
    .line 11
    iget-object v0, p0, Ljgd;->j:Lorm;

    .line 12
    .line 13
    invoke-static {v0}, Lory;->f(Ljava/util/concurrent/Future;)V

    .line 14
    .line 15
    .line 16
    const/4 v0, 0x0

    .line 17
    iput-object v0, p0, Ljgd;->j:Lorm;

    .line 18
    .line 19
    iget-object v1, p0, Ljgd;->f:Lorm;

    .line 20
    .line 21
    invoke-static {v1}, Lory;->f(Ljava/util/concurrent/Future;)V

    .line 22
    .line 23
    .line 24
    iput-object v0, p0, Ljgd;->f:Lorm;

    .line 25
    .line 26
    iget-object v0, p0, Ljgd;->g:Ljfy;

    .line 27
    .line 28
    invoke-virtual {v0}, Ljfy;->close()V

    .line 29
    .line 30
    .line 31
    iget-object p0, p0, Ljgd;->i:Lqco;

    .line 32
    .line 33
    invoke-virtual {p0}, Lqco;->e()V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 34
    .line 35
    .line 36
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 37
    .line 38
    .line 39
    return-void

    .line 40
    :catchall_0
    move-exception p0

    .line 41
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 42
    .line 43
    .line 44
    throw p0
.end method

.method public final synthetic getDumpableTag()Ljava/lang/String;
    .locals 0

    .line 1
    invoke-static {p0}, Lrfl;->B(Lobz;)Ljava/lang/String;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method

.method public final synthetic supportDumpOnWorkerThread()Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return p0
.end method
